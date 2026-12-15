/**
 * CoinGecko proxy for Seeker Scout.
 *
 * The APK never sees the API key. It calls this Worker, and the Worker
 * forwards to CoinGecko with the key from the Worker secret
 * (`COINGECKO_KEY`). The secret is set with `wrangler secret put` and never
 * lives in the repo or the APK.
 *
 *   GET /onchain/networks/solana/new_pools?include=base_token,dex
 *     -> GET https://api.coingecko.com/api/v3/onchain/networks/solana/new_pools?...
 *
 * Only GET, only the onchain read paths the app needs. No key echo in
 * responses, no arbitrary hosts.
 */

const UPSTREAM = 'https://api.coingecko.com/api/v3';

// Read-only paths the app is allowed to hit through the proxy.
const ALLOWED = [
  /^\/onchain\/networks\/solana\/new_pools(\?.*)?$/,
  /^\/onchain\/networks\/solana\/tokens\/[A-Za-z0-9]{32,44}\/info(\?.*)?$/,
];

export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (request.method !== 'GET') {
      return json({ error: 'method_not_allowed' }, 405);
    }

    if (url.pathname === '/health') {
      return json({ ok: true });
    }

    const path = url.pathname + url.search;
    if (!ALLOWED.some((re) => re.test(path))) {
      return json({ error: 'path_not_allowed' }, 403);
    }

    const key = env.COINGECKO_KEY;
    if (!key) {
      return json({ error: 'proxy_misconfigured' }, 500);
    }

    const upstream = await fetch(UPSTREAM + path, {
      method: 'GET',
      headers: {
        accept: 'application/json',
        // Analyst/Pro key uses the pro header + pro host. Demo uses demo
        // header + api host. COINGECKO_PRO=1 switches to the pro API.
        ...(env.COINGECKO_PRO === '1'
          ? { 'x-cg-pro-api-key': key }
          : { 'x-cg-demo-api-key': key }),
      },
    });

    // Pass the status and JSON through unchanged; never include our headers.
    const body = await upstream.text();
    return new Response(body, {
      status: upstream.status,
      headers: {
        'content-type': upstream.headers.get('content-type') ?? 'application/json',
        'cache-control': 'no-store',
        'access-control-allow-origin': '*',
      },
    });
  },
};

function json(obj, status = 200) {
  return new Response(JSON.stringify(obj), {
    status,
    headers: { 'content-type': 'application/json' },
  });
}
