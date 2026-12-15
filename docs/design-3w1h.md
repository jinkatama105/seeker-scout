# Seeker Scout — Design Brief (3W + 1H)

**Method: 3W + 1H** — every screen decision is justified by *Who*, *What*, *Why*, and *How*.
**Style reference: mytips.fun** — airy white space, one confident accent color, punchy copy,
numbered steps, straight-answer FAQ, a single primary CTA per screen.

---

## 1. WHO — who is this for, and what state are they in?

| Persona | State | Job to be done |
|---|---|---|
| **Alex, 26, degen on Solana (Seeker phone)** | Opens the app for 20 seconds while a pool is fresh. Phone in one hand. One eye on Telegram. | "Is this new pool a rug or not? Tell me in one glance, then let me verify." |
| **Maya, 31, cautious newcomer** | Saw a pool on X, doesn't read bytecode, doesn't trust screenshots | "Explain *why* it's risky in plain words, not just a score." |
| **Judge / reviewer (hackathon)** | Reviews 20+ submissions in an afternoon, opens README first | "Show me a real product in 30 seconds: wallet, live data, honest judgment." |

**Who it is NOT:** a trader terminal, a sniper bot, a wallet. No custody, no signup, no key in the app.

Design consequence → *one thumb-reachable primary action*, *big legible verdict*, *no config maze*.

---

## 2. WHAT — what does the screen do, concretely?

Three jobs on one screen, top to bottom:

1. **Scan** — "Scout new pools": pull the 20 newest Solana pools, risk-screen them, rank.
2. **Read** — each pool is a **brief**: `SYMBOL · score/100 · VERDICT` + the reason chain + verdict chip.
3. **Trust** — wallet screen (Seeker Connect) proves identity without custody; explain how it works straight.

Screen map:
- **Hero** (punchy one-liner + status) → **primary CTA** (Scout new pools) → **blueprint: steps** → **results** → **straight answers (FAQ)**.
- Wallet: compact `Connect with Seeker` row, not a wall of buttons.

---

## 3. WHY — why each design choice (the rationale)

| Choice | Why (the job it does) |
|---|---|
| **Punchy hero line: "Scan first. Score it. Don't get rugged."** | Same rhythm as mytips.fun's "Send a gift. Make it remembered." — one breath, memorable, states the promise. Three short sentences = scannable at thumb speed. |
| **Violet `#7C3AED` on near-white `#F7F6FB`** | mytips.fun's exact pairing: calm background, single saturated accent = "trustworthy tool", not "casino". No red/green screaming. |
| **Verdict chip colored, body text plain** | Degen reads the chip in 0.3 s; the cautious reader reads the reason line. Both supported by one card. |
| **Score as `48/100` big, verdict as text** | Score is the sortable, shareable number; verdict is the human label. Never color-only (accessibility). |
| **Reason chain on every card ("mint authority revoked · thin liquidity $3 · …")** | Trust: every point is traceable to a CoinGecko field. No black-box AI judgment. |
| **FAQs answered straight ("Is Scout a wallet? No —")** | mytips.fun does this; removes the biggest risk objection (custody) before it's asked. |
| **One accent CTA per view, secondary actions ghost** | mytips.fun button system: solid violet = primary, ghost = secondary. |
| **Steps 1-2-3-4 block** | Tells a first-time user the whole loop without opening docs; mirrors "How it works" section. |
| **No API key field in the UI** | The key never ships in the APK; the Worker injects it server-side. Showing the field would invite the user to paste a secret into a public demo. (Field stays only for local dev builds.) |

---

## 4. HOW — how it's built (executable spec)

### Tokens (from mytips.fun)
```
bg        #F7F6FB       surface/white   #FFFFFF
ink       #17172B       slate           #4B5563       faint #5D6570
accent    #7C3AED       accent-deep     #6430C4
tint      #EDE9FE       line            #E7E4F2
green     #DCFCE7 / #15803D
pink      #FBCFE8 / #9D174D   (highlight behind a word)
shadow-1  0 1px 2px  #17172B0D
shadow-2  0 2px 6px  #17172B0F
shadow-3  0 8px 24px #7C3AED1A
radius    12dp cards, 10dp buttons, 999dp pills
type      Geist (fallback: Roboto/system sans) — bold 700 headings, 15sp body
spacing   page padding 20dp, card gap 12-16dp, generous vertical rhythm
```

### Component rules
1. **Hero card** — tint background, uppercase label `SOLANA · ONCHAIN`, 2-line headline in 700 weight with one word highlighted (pink tint), caption line.
2. **Primary button** — solid violet, white bold 600, height 52dp, rounded 10dp, shadow-2 → shadow-3 on press (scale .98).
3. **Verdict chip** — PASS `#15803D` on `#DCFCE7`; WATCH `#9D174D` on `#FBCFE8`; REJECT `#B91C1C` on `#FEE2E2`.
4. **Brief card** — white card, 1px `#E7E4F2` border, soft shadow, padding 14dp. Row 1: symbol (bold 16) + score `48/100` (mono/muted) + chip. Row 2: reason chain, 12sp slate. Row 3: attribution `Data by CoinGecko API` 10sp faint.
5. **Step cards (1-4)** — white card, small lavender icon tile, step number top-right, bold title, one-line description.
6. **FAQ** — white rounded rows with a `+`, question bold; answer plain slate.
7. **Motion** — pool cards slide/fade in staggered 420ms; hero object floats slowly. Respect `animate` but never block reading.

### Accessibility
- Text contrast ≥ 4.5:1 on all body text (slate on white, white on violet).
- Verdict is *never* color-only: the word PASS/WATCH/REJECT always present.
- Touch targets ≥ 48dp; primary CTA in thumb zone.

### Content (copy bank)
- Label: `SOLANA · ONCHAIN`
- Hero: `Scan first. Score it. Don't get rugged.` (highlight "Don't get rugged.")
- Sub: `New Solana pools, risk-screened from live onchain data. No wallet required.`
- CTA: `Scout new pools` / scanning: `Scouting…`
- Secondary: `Try sample pools · offline` (debug only)
- Steps: `1 Connect` → `2 Scout` → `3 Read the brief` → `4 Verify`
- FAQ questions:
  - `Does Scout hold my funds?` → No. It never signs, never sends, never custodies.
  - `Where does the risk score come from?` → Deterministic rules over CoinGecko fields; unknown fields cost points.
  - `Can I trust a PASS?` → A PASS means "no red flags found", not "guaranteed safe".
  - `Do I need an API key?` → No. The proxy injects it server-side.
