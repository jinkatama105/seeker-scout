# Seeker Scout — 40s Demo Video Script (Shot List)

**Format:** 1080×1920 portrait (Seeker is a phone) · 30 fps · 40 s · burn-in captions
**Style:** mytips.fun palette — `#F7F6FB` bg, `#7C3AED` violet accent, white cards, ink `#17172B` headings
**Tone:** calm, confident, no hype. "Scan. Score. Decide."

## Global look
- Page background `#F7F6FB`, white rounded cards (r=20), 1px `#E7E4F2` border, soft shadow.
- Top-left wordmark `Seeker Scout` (bold ink); top-right tiny violet pill `LIVE · SOLANA`.
- Bottom caption bar: dark `#17172B` 90% opacity, white 16px text, 2 lines max, centered.
- Transitions: 200ms crossfade or 12px upward slide. Nothing bouncy.

## Timeline

| t | Scene | Visual | Caption / VO |
|---|---|---|---|
| **0.0–3.0** | **Hook** | Pale bg. Wordmark slides in `Seeker Scout`. Big ink headline 3 lines: "Scan first. / Score it. / Don't get rugged." — the last line slides up with a pink `#FBCFE8` highlight behind it. | "Every hour, hundreds of new tokens launch on Solana." |
| **3.0–6.5** | **Problem** | Three ghost cards stack quickly: `LAUNCH · 0/100 · REJECT`, `LAUNCH · 7/100 · REJECT`, `LAUNCH · 0/100 · REJECT` — each fades as the next lands. Red-tinted chips. | "Most are noise. Some will take your money." |
| **6.5–10.0** | **Hero card** | Real app hero: label `SOLANA · ONCHAIN`, big headline, sub `New Solana pools, risk-screened from live onchain data.` A single solid-violet CTA button appears below: `Scout new pools`. A small candy token illustration floats gently to the right. | "Seeker Scout does the screening for you." |
| **10.0–13.5** | **Tap** | Finger / tap ripple on `Scout new pools`. Button label flips to `Scouting new pools…` with a soft pulse. Three dotted lines travel from the hero token down to the list area. | "One tap." |
| **13.5–17.0** | **Results cascade** | Cards slide up one by one (staggered 120ms): `Warren · 48/100 · WATCH` (pink chip), `PARTY · 10/100 · REJECT` (red chip), `Decel · 2/100 · REJECT` (red chip). Each shows the reason line: `mint authority revoked · thin liquidity $3 · top-10 holders 46% · pool <1h old`. | "Ten live pools, scored before you can squint at a chart." |
| **17.0–20.5** | **Why trust the number** | Slow push-in on one card. The score `48/100` pulses once, then the reason list underlines each phrase in turn: `mint authority revoked` ✓, `thin liquidity $3` ✗, `top-10 holders 46%` ✗. | "Every point is traceable. No black-box AI." |
| **20.5–24.0** | **Steps** | The "How it works" stack from the app, one row highlighted at a time: 1 Connect → 2 Scout → 3 Read the brief → 4 Verify. | "Connect. Scout. Read the brief. Verify." |
| **24.0–27.5** | **Wallet (no custody)** | `Connect with Seeker` button. After tap: `Connected · Ho5v…bjfU`. Ghost row: `No custody. Scout never signs a transaction or moves funds.` | "No custody. It never signs, never sends." |
| **27.5–31.0** | **FAQ (straight answers)** | FAQ rows from the app; the first opens: `Does Scout hold my funds?` → `No. It never signs, never sends, never custodies.` | "Straight answers, on screen." |
| **31.0–35.0** | **Architecture** | Simple line diagram: phone icon → violet border box `scout.squeekimpact.my.id` (Worker) → CoinGecko logo text. Tiny label under Worker: `key injected server-side`. | "The API key never ships in the app." |
| **35.0–40.0** | **Close** | Full hero card again, CTA visible. End card: `Seeker Scout` + `github.com/jinkatama105/seeker-scout` + `Data by CoinGecko API`. | "Seeker Scout. Scan first. Score it. Don't get rugged." |

## Audio
- Soft minimal beat (no vocals), 85–95 BPM, low volume under VO.
- Optional VO (single calm male/female voice) reads the caption column in order.
- One soft "tick" at 13.5 (cards landing) and a soft "chime" at 35.0 (close). Nothing else.

## Deliverables
- `SeekerScout-Demo-40s.mp4` — 1080×1920, H.264, AAC, 40.0 s, faststart.
- `SeekerScout-Demo-40s.srt` — captions.
- Thumbnail: `docs/screenshots/05-worker-results.png` (cropped 1080×1920).

## Guardrails
- Never show a real wallet address, real key, or real balance.
- Use `DEMO` / `sample` data for anything that looks like personal info.
- No claims about performance, returns, or "safe" — only "no red flags found".
