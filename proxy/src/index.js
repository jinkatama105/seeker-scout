/**
 * CoinGecko proxy for Seeker Scout (Cloudflare Worker).
 *
 * The APK never sees the API key. It calls this Worker, and the Worker
 * forwards to CoinGecko with the key from the Worker secret
 * (`COINGECKO_KEY`). The secret is set with `wrangler secret put` or the
 * Cloudflare API and never lives in the repo or the APK.
 *
 *   GET /health
 *     -> { ok: true, pro: <bool>, has_key: <bool> }
 *
 *   GET /onchain/networks/solana/new_pools?include=base_token,dex
 *     -> https://pro-api.coingecko.com/api/v3/onchain/... (Analyst/Pro key)
 *     -> https://api.coingecko.com/api/v3/onchain/...     (Demo key)
 *
 * Only GET, only the onchain read paths the app needs. No key echo in
 * responses, no arbitrary hosts.
 */

const USER_AGENT = 'SeekerScout/0.1 (+https://github.com/jinkatama105/seeker-scout)';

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

    const pro = env.COINGECKO_PRO === '1';
    const key = env.COINGECKO_KEY;

    // Digital Asset Links: lets wallets verify our app identity (MWA).
    // Served from the same origin as DappIdentity(host) so `Status: Verified`
    // shows up in the wallet prompt.
    if (url.pathname === '/.well-known/assetlinks.json') {
      const links = [{
        relation: ['delegate_permission/common.handle_all_urls'],
        target: {
          namespace: 'android_app',
          package_name: 'com.seeker_scout',
          sha256_cert_fingerprints: [colonFingerprint(env.ANDROID_CERT_SHA256 || '')],
        },
      }];
      return new Response(JSON.stringify(links), {
        status: 200,
        headers: { 'content-type': 'application/json', 'cache-control': 'no-store' },
      });
    }

    if (url.pathname === '/health') {
      return json({ ok: true, pro, has_key: Boolean(key) });
    }

    const path = url.pathname + url.search;
    if (!ALLOWED.some((re) => re.test(path))) {
      return json({ error: 'path_not_allowed' }, 403);
    }

    if (!key) {
      return json({ error: 'proxy_misconfigured' }, 500);
    }

    const base = pro
      ? 'https://pro-api.coingecko.com/api/v3'
      : 'https://api.coingecko.com/api/v3';

    const upstream = await fetch(base + path, {
      method: 'GET',
      headers: {
        accept: 'application/json',
        'user-agent': USER_AGENT,
        ...(pro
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

// Android Digital Asset Links expects AA:BB:CC:... (32 colon-separated bytes).
// A bare hex digest makes the parser fail and the wallet shows
// "Verification failed" even though the JSON looks right.
function colonFingerprint(hex) {
  const clean = String(hex).replace(/[^0-9a-fA-F]/g, '').toUpperCase();
  return (clean.match(/.{1,2}/g) || []).join(':');
}

function json(obj, status = 200) {
  return new Response(JSON.stringify(obj), {
    status,
    headers: { 'content-type': 'application/json' },
  });
}
