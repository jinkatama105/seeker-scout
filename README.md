# Seeker Scout Agent

A native Android agent for the Solana Seeker that watches new Solana token
pools, screens them for rug risk, and sends a short brief to your phone:
what passed, what was rejected, and exactly why. Built for the
CoinGecko × Superteam **Long Tail** hackathon, Seeker Mobile Apps track
(1–15 Dec 2026). New project built during the hackathon window.

Data by CoinGecko API.

## What it does

1. Tap **Scout new pools**. The agent fetches the newest Solana DEX pools.
2. Each pool's base token is enriched with security/holder data.
3. A deterministic risk screen scores every candidate 0–100. Every point
   is traceable to a CoinGecko field; unknown fields cost points instead
   of being assumed safe.
4. Briefs are ranked PASS / WATCH / REJECT with plain-language reasons
   (thin liquidity, mint authority still live, top-10 holders 82%, …).
5. The best PASS brief also arrives as an Android notification.
6. Connect your wallet with **Seeker Connect** (Seed Vault on Seeker,
   Mobile Wallet Adapter elsewhere) and sign a message to prove ownership.

This is a risk screen, not financial advice. It never trades for you.

## How CoinGecko API is used

Network id `solana`. The APK calls **our own proxy**, which adds the API key
server-side — **no CoinGecko key ships in the APK**. The proxy is
`proxy/server.js` (plain Node, ~90 lines) behind a Cloudflare Tunnel at
`https://scout.squeekimpact.my.id`. It forwards only the two read-only
onchain paths the app needs to
`https://api.coingecko.com/api/v3` (Demo) or
`https://pro-api.coingecko.com/api/v3` (Analyst/Pro, `COINGECKO_PRO=1`).

| Endpoint | Used for |
|---|---|
| `GET /onchain/networks/solana/new_pools?include=base_token,dex` | Newest Solana pools: reserve/liquidity, FDV, 24h volume, buys/sells, pool age |
| `GET /onchain/networks/solana/tokens/{address}/info` | Mint/freeze authority, honeypot flag, GT score, holder count, top-10 holder distribution |

Build for judges with the proxy baked in (this is the default build):

```bash
COINGECKO_PROXY='https://scout.squeekimpact.my.id' ./gradlew assembleDebug
```

`COINGECKO_PROXY` is not a secret — it's just a URL. `COINGECKO_API_KEY` is
never set for distributed builds. For local dev you can run the proxy with
`cd proxy && COINGECKO_PRO=true COINGECKO_KEY=... node server.js`.

Scoring rules live in `app/src/main/java/com/seeker_scout/agent/ScoutScoring.kt`
and are unit-tested (`ScoutScoringTest.kt`). A JS mirror with a
shape-faithful fixture runs without the Android SDK:

```bash
node tools/test-scoring.mjs
# SAFE 100/100 PASS … RUG 0/100 REJECT … ALL SCORING TESTS PASS
```

## How Solana is used

- All market data is Solana onchain data (SPL tokens and DEX pools such as
  Raydium/Orca/Meteora/PumpSwap) via CoinGecko's `solana` network.
- Wallet sign-in uses **Seeker Connect** from the official Solana Mobile
  template (`npx solana-mobile@latest create -t kotlin-compose-minimal`),
  which talks to the Seeker Seed Vault wallet on device and to Mobile
  Wallet Adapter wallets (Phantom, Solflare, Fake Wallet) elsewhere.
- No Seeker phone is required to build or test: any Android device or
  emulator plus the Solana Fake Wallet exercises the full connect/sign flow.

## Setup

Build with JDK 21 (Java source target 17), Android SDK Platform 37.0 and
the pinned Gradle 9.7.1 wrapper.

```bash
./gradlew assembleDebug testDebugUnitTest
node tools/test-scoring.mjs
# APK: app/build/outputs/apk/debug/app-debug.apk
```

The debug APK accepts a CoinGecko Demo API key at runtime. It is held in
Compose state only. Re-enter it if the activity restarts. Leave
`COINGECKO_API_KEY` unset when distributing builds because build-time values
are embedded in the APK. The project does not automatically load .env.

- **Try sample pools · offline** runs the real scoring code on three labeled
  fixtures without using a wallet or network. Allow notifications to see the
  example PASS alert. This button is debug-only.
- **Scout new pools** uses the live CoinGecko API and requires a key.
- Test connect and message signing with Solana Fake Wallet on devnet.
  Replace the placeholder identity domain before publishing.

## Screenshots

<!-- TODO before submit: 2-4 real screenshots/GIFs in docs/screenshots/ -->
- `docs/screenshots/briefs.png` — ranked PASS/WATCH/REJECT briefs (pending device capture)
- `docs/screenshots/notification.png` — PASS notification (pending)
- `docs/screenshots/wallet.png` — Seeker Connect sign-in (pending)

## Demo video

Up to 3 minutes, link added here before submission (pending).

## Attribution

Market and onchain data powered by CoinGecko API. Scores and verdicts are
Seeker Scout's own computation, not CoinGecko fields.
