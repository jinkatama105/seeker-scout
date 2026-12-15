#!/usr/bin/env python3
"""Render the Seeker Scout 40s demo video (1080x1920, 30fps) with PIL -> ffmpeg.

my-tips.fun-inspired palette: near-white bg #F7F6FB, violet #7C3AED, white cards.
Captions burned in via ffmpeg subtitles (kept simple here as drawn bars).
"""
import os, math, subprocess, shutil
from PIL import Image, ImageDraw, ImageFont

W, H, FPS, DUR = 1080, 1920, 30, 40.0
NF = int(DUR * FPS)
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "docs", "video")
FR = os.path.join(OUT, "frames")

BG = (247, 246, 251)
WHITE = (255, 255, 255)
INK = (23, 23, 43)
SLATE = (75, 85, 99)
FAINT = (93, 101, 112)
ACCENT = (124, 58, 237)
DEEP = (100, 48, 196)
TINT = (237, 233, 254)
LINE = (231, 228, 242)
PINK_T = (251, 207, 232)
PINK_I = (157, 23, 77)
GREEN_T = (220, 252, 231)
GREEN_I = (21, 128, 61)
RED_T = (254, 226, 226)
RED_I = (185, 28, 28)

def f(size, bold=True):
    p = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold else "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
    try: return ImageFont.truetype(p, size)
    except Exception: return ImageFont.load_default()

def rgb(c, a=255): return (c[0], c[1], c[2], int(a))

def rr(d, box, r, fill, outline=None, width=1):
    d.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)

def text_w(d, s, font, spacing=0):
    if spacing:
        return sum(d.textlength(ch, font=font) + spacing for ch in s) - spacing
    return d.textlength(s, font=font)

def text_sp(d, x, y, s, font, fill, spacing=0):
    if not spacing:
        d.text((x, y), s, font=font, fill=fill); return
    for ch in s:
        d.text((x, y), ch, font=font, fill=fill)
        x += d.textlength(ch, font=font) + spacing

def ease(t):
    t = max(0.0, min(1.0, t))
    return t * t * (3 - 2 * t)

def seg(t, a, b):
    return ease((t - a) / (b - a)) if b > a else (1.0 if t >= b else 0.0)

def compose(t):
    img = Image.new("RGBA", (W, H), rgb(BG))
    d = ImageDraw.Draw(img)

    # ---- top bar ---------------------------------------------------------
    d.text((60, 84), "Seeker Scout", font=f(32), fill=rgb(INK))
    # live pill
    pill = (W - 320, 78, W - 60, 134)
    rr(d, pill, 28, rgb(WHITE), rgb(LINE), 2)
    d.text((W - 296, 92), "LIVE", font=f(20), fill=rgb(ACCENT))
    d.ellipse((W - 128, 98, W - 112, 114), fill=rgb(GREEN_I))
    d.text((W - 104, 92), "SOLANA", font=f(20, False), fill=rgb(SLATE))
    d.line((60, 168, W - 60, 168), fill=rgb(LINE), width=2)

    # ---- scene 1: hook (0..3) -------------------------------------------
    if t < 3.2:
        a = seg(t, 0, 0.5)
        y = 320 + (1 - a) * 40
        d.text((72, y), "Scan first.", font=f(84), fill=rgb(INK, int(a * 255)))
        d.text((72, y + 110), "Score it.", font=f(84), fill=rgb(INK, int(a * 255)))
        # highlighted phrase
        hi = seg(t, 1.0, 1.7)
        if hi > 0:
            tw = text_w(d, "Don't get rugged.", f(84))
            rr(d, (60, y + 226, 60 + tw + 26, y + 340), 14, rgb(PINK_T, int(255 * hi)))
            d.text((72, y + 230), "Don't get rugged.", font=f(84), fill=rgb(INK, int(a * 255)))
        d.line((72, y + 392, 72 + 240 * seg(t, 1.4, 2.2), y + 392), fill=rgb(ACCENT), width=8)

    # ---- scene 2: problem (3..6.5) --------------------------------------
    if 3.0 <= t < 6.9:
        labels = [("LAUNCH", "0/100", "REJECT", RED_T, RED_I),
                  ("LAUNCH", "7/100", "REJECT", RED_T, RED_I),
                  ("LAUNCH", "0/100", "REJECT", RED_T, RED_I)]
        for i, (sym, sc, v, bg, ik) in enumerate(labels):
            st = 3.0 + i * 0.55
            a = seg(t, st, st + 0.4)
            if a <= 0: continue
            off = (1 - a) * 60
            yy = 430 + i * 250 - off
            d.rounded_rectangle((72, yy, W - 72, yy + 200), radius=28, fill=rgb(WHITE, 235), outline=rgb(LINE), width=2)
            d.text((112, yy + 44), sym, font=f(40), fill=rgb(INK))
            d.text((112, yy + 104), sc, font=f(30, False), fill=rgb(SLATE))
            tw = d.textlength(v, font=f(24))
            rr(d, (W - 112 - tw - 32, yy + 48, W - 112, yy + 92), 22, rgb(bg))
            d.text((W - 112 - tw - 16, yy + 56), v, font=f(24), fill=rgb(ik))

    # ---- scene 3: hero card (6.5..10) -----------------------------------
    if 6.5 <= t < 10.2:
        a = seg(t, 6.5, 7.0)
        y = 280 + (1 - a) * 30
        d.rounded_rectangle((60, y, W - 60, y + 760), radius=36, fill=rgb(WHITE), outline=rgb(LINE), width=2)
        text_sp(d, 108, y + 52, "SOLANA · ONCHAIN", f(22), rgb(ACCENT), 3)
        d.text((108, y + 104), "Scan first.", font=f(60), fill=rgb(INK))
        d.text((108, y + 176), "Score it.", font=f(60), fill=rgb(INK))
        rr(d, (100, y + 250, 100 + text_w(d, "Don't get rugged.", f(60)) + 22, y + 340), 12, rgb(PINK_T))
        d.text((108, y + 254), "Don't get rugged.", font=f(60), fill=rgb(INK))
        d.text((108, y + 380), "New Solana pools, risk-screened", font=f(28, False), fill=rgb(SLATE))
        d.text((108, y + 420), "from live onchain data.", font=f(28, False), fill=rgb(SLATE))
        # CTA
        p = seg(t, 7.4, 8.2)
        rr(d, (108, y + 480, W - 108, y + 580), 18, rgb(ACCENT, int(230 * p + 25)))
        tw = d.textlength("Scout new pools", font=f(32))
        d.text(((W - tw) / 2, y + 508), "Scout new pools", font=f(32), fill=rgb(WHITE))
        # token circle
        cx, cy = W - 250, y + 660
        if cy > y + 560:
            pass
        bob = math.sin(t * 2.4) * 8
        d.ellipse((cx - 70, cy - 70 + bob, cx + 70, cy + 70 + bob), fill=rgb(INK))
        d.ellipse((cx - 50, cy - 50 + bob, cx + 50, cy + 50 + bob), outline=rgb((116, 204, 255)), width=10)

    # ---- scene 4: tap (10..13.5) ----------------------------------------
    if 10.0 <= t < 13.6:
        a = seg(t, 10.0, 10.3)
        y = 280
        d.rounded_rectangle((60, y, W - 60, y + 520), radius=36, fill=rgb(WHITE), outline=rgb(LINE), width=2)
        text_sp(d, 108, y + 52, "SOLANA · ONCHAIN", f(22), rgb(ACCENT), 3)
        d.text((108, y + 104), "Scan first.", font=f(60), fill=rgb(INK))
        d.text((108, y + 176), "Score it.", font=f(60), fill=rgb(INK))
        rr(d, (100, y + 250, 100 + text_w(d, "Don't get rugged.", f(60)) + 22, y + 340), 12, rgb(PINK_T))
        d.text((108, y + 254), "Don't get rugged.", font=f(60), fill=rgb(INK))
        # pressed CTA
        pressed = 10.8 <= t < 11.2
        cy1, cy2 = y + 400, y + 492
        rr(d, (108, cy1, W - 108, cy2), 16, rgb(DEEP if pressed else ACCENT))
        lbl = "Scouting new pools…" if t >= 11.2 else "Scout new pools"
        tw = d.textlength(lbl, font=f(30))
        d.text(((W - tw) / 2, cy1 + 24), lbl, font=f(30), fill=rgb(WHITE))
        # ripple
        if 10.8 <= t < 11.6:
            rt = (t - 10.8) / 0.8
            rc = W / 2
            rad = 30 + rt * 120
            d.ellipse((rc - rad, (cy1 + cy2) / 2 - rad, rc + rad, (cy1 + cy2) / 2 + rad),
                      outline=rgb(ACCENT, int(200 * (1 - rt))), width=6)
        # dotted travel
        for i in range(3):
            tt = seg(t, 11.4 + i * 0.15, 11.9 + i * 0.15)
            if tt <= 0: continue
            yy = y + 560 + tt * 420 + i * 30
            d.ellipse((W / 2 - 8, yy, W / 2 + 8, yy + 16), fill=rgb(ACCENT, int(220 * tt)))

    # ---- scene 5: results cascade (13.5..17) ----------------------------
    if 13.4 <= t < 17.1:
        cards = [
            ("Warren", "48/100", "WATCH", PINK_T, PINK_I,
             "mint authority revoked · thin liquidity $3 · top-10 holders 46%"),
            ("PARTY", "10/100", "REJECT", RED_T, RED_I,
             "mint authority still live · freeze authority still live · low liquidity $8501"),
            ("Decel", "2/100", "REJECT", RED_T, RED_I,
             "mint authority still live · freeze authority still live · thin liquidity $1893"),
        ]
        for i, (sym, sc, v, bg, ik, why) in enumerate(cards):
            st = 13.4 + i * 0.42
            a = seg(t, st, st + 0.42)
            if a <= 0: continue
            yy = 300 + i * 360 + (1 - a) * 70
            d.rounded_rectangle((60, yy, W - 60, yy + 300), radius=32, fill=rgb(WHITE), outline=rgb(LINE), width=2)
            d.text((100, yy + 44), sym, font=f(42), fill=rgb(INK))
            d.text((100, yy + 108), sc, font=f(30, False), fill=rgb(SLATE))
            tw = d.textlength(v, font=f(24))
            rr(d, (W - 100 - tw - 32, yy + 46, W - 100, yy + 94), 24, rgb(bg))
            d.text((W - 100 - tw - 16, yy + 54), v, font=f(24), fill=rgb(ik))
            # wrap reason
            words = why.split(" ")
            lines, cur = [], ""
            for w0 in words:
                if d.textlength(cur + " " + w0, font=f(22, False)) > W - 240:
                    lines.append(cur); cur = w0
                else:
                    cur = (cur + " " + w0).strip()
            if cur: lines.append(cur)
            for j, ln in enumerate(lines[:3]):
                d.text((100, yy + 160 + j * 34), ln, font=f(22, False), fill=rgb(SLATE))
            d.text((100, yy + 262), "Data by CoinGecko API", font=f(18, False), fill=rgb(FAINT))

    # ---- scene 6: trust the score (17..20.5) ----------------------------
    if 17.0 <= t < 20.6:
        yy = 330
        d.rounded_rectangle((60, yy, W - 60, yy + 640), radius=32, fill=rgb(WHITE), outline=rgb(LINE), width=2)
        d.text((100, yy + 50), "Warren", font=f(48), fill=rgb(INK))
        pulse = 1 + 0.06 * math.sin((t - 17.0) * 6) * seg(t, 17.0, 17.4)
        d.text((100, yy + 130), "48/100", font=f(int(56 * pulse)), fill=rgb(ACCENT))
        tw = d.textlength("WATCH", font=f(24))
        rr(d, (W - 100 - tw - 32, yy + 52, W - 100, yy + 100), 24, rgb(PINK_T))
        d.text((W - 100 - tw - 16, yy + 60), "WATCH", font=f(24), fill=rgb(PINK_I))
        items = ["mint authority revoked", "thin liquidity $3", "top-10 holders 46%", "pool <1h old"]
        marks = ["✓", "✗", "✗", "✗"]
        for j, (it, mk) in enumerate(zip(items, marks)):
            st = 17.6 + j * 0.45
            a = seg(t, st, st + 0.3)
            if a <= 0: continue
            y2 = yy + 250 + j * 80
            col = (GREEN_I if mk == "✓" else RED_I)
            d.text((100, y2), mk, font=f(34), fill=rgb(col))
            d.text((150, y2 + 4), it, font=f(30, False), fill=rgb(INK, int(255 * a)))
            d.line((150, y2 + 46, 150 + (W - 320) * a, y2 + 46), fill=rgb(LINE), width=2)

    # ---- scene 7: steps (20.5..24) --------------------------------------
    if 20.4 <= t < 24.1:
        text_sp(d, 72, 250, "HOW IT WORKS", f(22), rgb(ACCENT), 3)
        d.text((72, 296), "From a fresh pool to a verdict in one tap.", font=f(38), fill=rgb(INK))
        steps = [("1", "Connect", "Link a wallet with Seeker Connect — or skip it."),
                 ("2", "Scout", "Pull the newest Solana pools from live data."),
                 ("3", "Read the brief", "Score out of 100, a verdict, and the reasons."),
                 ("4", "Verify", "Every point maps to a field you can check.")]
        for i, (n, title, desc) in enumerate(steps):
            y = 410 + i * 200
            hl = 20.8 + i * 0.62
            act = seg(t, hl, hl + 0.3)
            d.rounded_rectangle((60, y, W - 60, y + 170), radius=26,
                                fill=rgb(WHITE), outline=rgb(ACCENT if act > 0.5 else LINE), width=3 if act > 0.5 else 2)
            d.rounded_rectangle((96, y + 44, 176, y + 124), radius=18, fill=rgb(TINT))
            d.text((126, y + 62), n, font=f(38), fill=rgb(ACCENT))
            d.text((210, y + 46), title, font=f(40), fill=rgb(INK))
            d.text((210, y + 102), desc, font=f(24, False), fill=rgb(SLATE))

    # ---- scene 8: wallet (24..27.5) -------------------------------------
    if 24.0 <= t < 27.6:
        y = 420
        d.rounded_rectangle((60, y, W - 60, y + 460), radius=32, fill=rgb(WHITE), outline=rgb(LINE), width=2)
        d.text((100, y + 50), "Connect with Seeker", font=f(42), fill=rgb(INK))
        after = t > 25.2
        rr(d, (100, y + 140, W - 100, y + 240), 18, rgb(TINT if not after else WHITE), rgb(LINE), 2)
        lbl = "Connected · Ho5v…bjfU" if after else "Connect with Seeker"
        d.text((140, y + 170), lbl, font=f(30), fill=rgb(INK if after else ACCENT))
        d.text((100, y + 300), "No custody.", font=f(32), fill=rgb(INK))
        d.text((100, y + 350), "Scout never signs a transaction or moves funds.", font=f(24, False), fill=rgb(SLATE))

    # ---- scene 9: FAQ (27.5..31) ----------------------------------------
    if 27.5 <= t < 31.1:
        text_sp(d, 72, 250, "FAQ", f(22), rgb(ACCENT), 3)
        d.text((72, 296), "Straight answers.", font=f(46), fill=rgb(INK))
        qs = [("Does Scout hold my funds?", "No. It never signs, never sends, never custodies."),
              ("Where does the score come from?", "Deterministic rules over CoinGecko fields."),
              ("Do I need an API key?", "No. The proxy injects it server-side.")]
        for i, (q, a) in enumerate(qs):
            y = 420 + i * 220
            d.rounded_rectangle((60, y, W - 60, y + 190), radius=26, fill=rgb(WHITE), outline=rgb(LINE), width=2)
            d.text((100, y + 40), q, font=f(34), fill=rgb(INK))
            if i == 0 and t > 28.4:
                d.text((100, y + 110), a, font=f(24, False), fill=rgb(SLATE))
            else:
                tw = d.textlength("+", font=f(44))
                d.text((W - 100 - tw, y + 30), "+", font=f(44), fill=rgb(INK))

    # ---- scene 10: architecture (31..35) --------------------------------
    if 31.0 <= t < 35.1:
        y = 480
        # phone box
        d.rounded_rectangle((90, y, 330, y + 420), radius=30, fill=rgb(WHITE), outline=rgb(LINE), width=2)
        d.text((130, y + 180), "APK", font=f(40), fill=rgb(INK))
        d.text((130, y + 240), "no key", font=f(24, False), fill=rgb(SLATE))
        # arrow
        d.line((360, y + 210, 520, y + 210), fill=rgb(ACCENT), width=8)
        d.polygon([(520, y + 190), (560, y + 210), (520, y + 230)], fill=rgb(ACCENT))
        # worker box
        d.rounded_rectangle((580, y, 990, y + 420), radius=30, fill=rgb(TINT), outline=rgb(ACCENT), width=4)
        d.text((620, y + 120), "Worker", font=f(44), fill=rgb(INK))
        d.text((620, y + 180), "squeekimpact", font=f(26, False), fill=rgb(SLATE))
        d.text((620, y + 220), "key server-side", font=f(24, False), fill=rgb(ACCENT))
        # upstream
        d.line((810, y + 430, 810, y + 520), fill=rgb(ACCENT), width=8)
        d.polygon([(790, y + 520), (810, y + 560), (830, y + 520)], fill=rgb(ACCENT))
        d.text((700, y + 580), "CoinGecko API", font=f(34, False), fill=rgb(SLATE))
        d.text((72, 1000), "The API key never ships in the app.", font=f(44), fill=rgb(INK))

    # ---- scene 11: close (35..40) ---------------------------------------
    if t >= 35.0:
        a = seg(t, 35.0, 35.6)
        y = 330 + (1 - a) * 40
        d.rounded_rectangle((60, y, W - 60, y + 560), radius=36, fill=rgb(WHITE), outline=rgb(LINE), width=2)
        text_sp(d, 108, y + 56, "SOLANA · ONCHAIN", f(22), rgb(ACCENT), 3)
        d.text((108, y + 110), "Scan first.", font=f(64), fill=rgb(INK))
        d.text((108, y + 190), "Score it.", font=f(64), fill=rgb(INK))
        rr(d, (100, y + 270, 100 + text_w(d, "Don't get rugged.", f(64)) + 22, y + 368), 12, rgb(PINK_T))
        d.text((108, y + 276), "Don't get rugged.", font=f(64), fill=rgb(INK))
        d.text((108, y + 410), "Seeker Scout", font=f(34), fill=rgb(ACCENT))
        d.text((108, y + 462), "github.com/jinkatama105/seeker-scout", font=f(22, False), fill=rgb(SLATE))
        d.text((108, y + 510), "Data by CoinGecko API", font=f(18, False), fill=rgb(FAINT))

    # ---- caption bar ----------------------------------------------------
    caps = [(0, 3, "Every hour, hundreds of new tokens launch on Solana."),
            (3, 6.5, "Most are noise. Some will take your money."),
            (6.5, 10, "Seeker Scout does the screening for you."),
            (10, 13.5, "One tap."),
            (13.5, 17, "Ten live pools, scored before you can squint at a chart."),
            (17, 20.5, "Every point is traceable. No black-box AI."),
            (20.5, 24, "Connect. Scout. Read the brief. Verify."),
            (24, 27.5, "No custody. It never signs, never sends."),
            (27.5, 31, "Straight answers, on screen."),
            (31, 35, "The API key never ships in the app."),
            (35, 40.1, "Seeker Scout. Scan first. Score it. Don't get rugged.")]
    for a, b, cap in caps:
        if a <= t < b:
            # wrap to 2 lines
            words, lines, cur = cap.split(), [], ""
            for w0 in words:
                if d.textlength(cur + " " + w0, font=f(30, False)) > W - 180:
                    lines.append(cur); cur = w0
                else:
                    cur = (cur + " " + w0).strip()
            if cur: lines.append(cur)
            bh = 30 + len(lines) * 44
            d.rounded_rectangle((60, H - 130 - bh, W - 60, H - 110), radius=18, fill=(23, 23, 43, 235))
            for j, ln in enumerate(lines):
                tw = d.textlength(ln, font=f(30, False))
                d.text(((W - tw) / 2, H - 118 - bh + j * 44), ln, font=f(30, False), fill=rgb(WHITE))
            break

    return img.convert("RGB")


def main():
    os.makedirs(FR, exist_ok=True)
    if os.path.isdir(FR):
        shutil.rmtree(FR)
    os.makedirs(FR, exist_ok=True)
    # only render every frame that differs by >= 1/15s? Just render all at 30fps.
    for i in range(NF):
        img = compose(i / FPS)
        img.save(os.path.join(FR, f"{i:05d}.jpg"), quality=88)
        if i % 150 == 0:
            print("frame", i, "/", NF, flush=True)
    mp4 = os.path.join(OUT, "SeekerScout-Demo-40s.mp4")
    subprocess.run(["ffmpeg", "-y", "-v", "error", "-framerate", "30",
                    "-i", os.path.join(FR, "%05d.jpg"),
                    "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "20",
                    "-movflags", "+faststart", mp4], check=True)
    print("WROTE", mp4)

if __name__ == "__main__":
    main()
