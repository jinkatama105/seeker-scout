#!/usr/bin/env node
/**
 * CoinGecko proxy for Seeker Scout (runs local, exposed via Cloudflare Tunnel).
 *
 * Keeps the CoinGecko key off the APK. The phone calls this proxy; the proxy
 * adds the API key from the environment and forwards to CoinGecko.
 *
 *   COINGECKO_KEY=... COINGECKO_PRO=1 node server.js
 *
 * Routes (GET only):
 *   /health
 *   /onchain/networks/solana/new_pools?...
 *   /onchain/networks/solana/tokens/{mint}/info
 */
import http from 'node:http';

const PORT = Number(process.env.PORT ?? 8788);
const UPSTREAM = process.env.COINGECKO_PRO === '1'
  ? 'https://pro-api.coingecko.com/api/v3'
  : 'https://api.coingecko.com/api/v3';
const KEY = process.env.COINGECKO_KEY ?? '';

const ALLOWED = [
  /^\/onchain\/networks\/solana\/new_pools(\?.*)?$/,
  /^\/onchain\/networks\/solana\/tokens\/[A-Za-z0-9]{32,44}\/info(\?.*)?$/,
];

function send(res, status, body, headers = {}) {
  res.writeHead(status, {
    'content-type': 'application/json',
    'cache-control': 'no-store',
    'access-control-allow-origin': '*',
    ...headers,
  });
  res.end(body);
}

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url, 'http://localhost');

  if (req.method !== 'GET') return send(res, 405, JSON.stringify({ error: 'method_not_allowed' }));
  if (url.pathname === '/health') return send(res, 200, JSON.stringify({ ok: true, pro: process.env.COINGECKO_PRO === '1', has_key: KEY.length > 0 }));
  if (!ALLOWED.some((re) => re.test(url.pathname + url.search))) {
    return send(res, 403, JSON.stringify({ error: 'path_not_allowed' }));
  }
  if (!KEY) return send(res, 500, JSON.stringify({ error: 'proxy_misconfigured' }));

  try {
    const upstream = await fetch(UPSTREAM + url.pathname + url.search, {
      headers: {
        accept: 'application/json',
        ...(process.env.COINGECKO_PRO === '1'
          ? { 'x-cg-pro-api-key': KEY }
          : { 'x-cg-demo-api-key': KEY }),
      },
    });
    const body = await upstream.text();
    send(res, upstream.status, body);
  } catch (e) {
    send(res, 502, JSON.stringify({ error: 'upstream_failed', detail: String(e.message) }));
  }
});

server.listen(PORT, '127.0.0.1', () => {
  console.log(`scout proxy on http://127.0.0.1:${PORT} -> ${UPSTREAM} (key ${KEY ? 'set' : 'MISSING'})`);
});
