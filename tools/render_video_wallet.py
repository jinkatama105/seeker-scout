#!/usr/bin/env python3
"""Build the Seeker Scout 56s demo video with the wallet flow shown.

Reuses tools/render_video.py plumbing; the scene timing becomes:
 0-3 hook | 3-6.5 problem | 6.5-10 hero | 10-13.5 tap | 13.5-17 results
 17-20.5 traceable | 20.5-23.5 steps | 23.5-29.5 wallet flow (connect→sign)
 29.5-33 FAQ | 33-37 architecture | 37-42 close
"""
import os, math, subprocess, shutil
from PIL import Image, ImageDraw, ImageFont

W, H, FPS, DUR = 1080, 1920, 30, 42.0
NF = int(DUR * FPS)
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "docs", "video")
FR = os.path.join(OUT, "frames2")

BG = (247, 246, 251); WHITE = (255, 255, 255); INK = (23, 23, 43); SLATE = (75, 85, 99)
FAINT = (93, 101, 112); ACCENT = (124, 58, 237); DEEP = (100, 48, 196); TINT = (237, 233, 254)
LINE = (231, 228, 242); PINK_T = (251, 207, 232); PINK_I = (157, 23, 77)
GREEN_T = (220, 252, 231); GREEN_I = (21, 128, 61); RED_T = (254, 226, 226); RED_I = (185, 28, 28)


def f(size, bold=True):
    p = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold else "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
    try: return ImageFont.truetype(p, size)
    except Exception: return ImageFont.load_default()


def rgb(c, a=255): return (c[0], c[1], c[2], int(a))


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


def rr(d, box, r, fill, outline=None, width=1):
    d.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)


def wrap(d, s, font, maxw):
    out, cur = [], ""
    for w0 in s.split():
        if d.textlength((cur + " " + w0).strip(), font=font) > maxw:
            out.append(cur); cur = w0
        else:
            cur = (cur + " " + w0).strip()
    if cur: out.append(cur)
    return out


def compose(t):
    img = Image.new("RGBA", (W, H), rgb(BG)); d = ImageDraw.Draw(img)
    # header
    d.text((60, 84), "Seeker Scout", font=f(32), fill=rgb(INK))
    rr(d, (W - 320, 78, W - 60, 134), 28, rgb(WHITE), rgb(LINE), 2)
    d.text((W - 296, 92), "LIVE", font=f(20), fill=rgb(ACCENT))
    d.ellipse((W - 128, 98, W - 112, 114), fill=rgb(GREEN_I))
    d.text((W - 104, 92), "SOLANA", font=f(20, False), fill=rgb(SLATE))
    d.line((60, 168, W - 60, 168), fill=rgb(LINE), width=2)

    if t < 3.2:  # hook
        a = seg(t, 0, 0.5); y = 320 + (1 - a) * 40
        d.text((72, y), "Scan first.", font=f(84), fill=rgb(INK, a * 255))
        d.text((72, y + 110), "Score it.", font=f(84), fill=rgb(INK, a * 255))
        hi = seg(t, 1.0, 1.7)
        if hi > 0:
            tw = text_w(d, "Don't get rugged.", f(84))
            rr(d, (60, y + 226, 60 + tw + 26, y + 340), 14, rgb(PINK_T, 255 * hi))
            d.text((72, y + 230), "Don't get rugged.", font=f(84), fill=rgb(INK, a * 255))
        d.line((72, y + 392, 72 + 240 * seg(t, 1.4, 2.2), y + 392), fill=rgb(ACCENT), width=8)

    if 3.0 <= t < 6.9:  # problem
        for i, (sym, sc, v) in enumerate([("LAUNCH", "0/100", "REJECT"), ("LAUNCH", "7/100", "REJECT"), ("LAUNCH", "0/100", "REJECT")]):
            st = 3.0 + i * 0.55; a = seg(t, st, st + 0.4)
            if a <= 0: continue
            yy = 430 + i * 250 - (1 - a) * 60
            rr(d, (72, yy, W - 72, yy + 200), 28, rgb(WHITE, 235), rgb(LINE), 2)
            d.text((112, yy + 44), sym, font=f(40), fill=rgb(INK))
            d.text((112, yy + 104), sc, font=f(30, False), fill=rgb(SLATE))
            tw = d.textlength(v, font=f(24))
            rr(d, (W - 112 - tw - 32, yy + 48, W - 112, yy + 92), 22, rgb(RED_T))
            d.text((W - 112 - tw - 16, yy + 56), v, font=f(24), fill=rgb(RED_I))

    if 6.5 <= t < 10.2:  # hero
        a = seg(t, 6.5, 7.0); y = 280 + (1 - a) * 30
        rr(d, (60, y, W - 60, y + 760), 36, rgb(WHITE), rgb(LINE), 2)
        text_sp(d, 108, y + 52, "SOLANA · ONCHAIN", f(22), rgb(ACCENT), 3)
        d.text((108, y + 104), "Scan first.", font=f(60), fill=rgb(INK))
        d.text((108, y + 176), "Score it.", font=f(60), fill=rgb(INK))
        rr(d, (100, y + 250, 100 + text_w(d, "Don't get rugged.", f(60)) + 22, y + 340), 12, rgb(PINK_T))
        d.text((108, y + 254), "Don't get rugged.", font=f(60), fill=rgb(INK))
        d.text((108, y + 380), "New Solana pools, risk-screened", font=f(28, False), fill=rgb(SLATE))
        d.text((108, y + 420), "from live onchain data.", font=f(28, False), fill=rgb(SLATE))
        p = seg(t, 7.4, 8.2)
        rr(d, (108, y + 480, W - 108, y + 580), 18, rgb(ACCENT, 230 * p + 25))
        tw = d.textlength("Scout new pools", font=f(32))
        d.text(((W - tw) / 2, y + 508), "Scout new pools", font=f(32), fill=rgb(WHITE))
        cx, cy = W - 250, y + 660; bob = math.sin(t * 2.4) * 8
        d.ellipse((cx - 70, cy - 70 + bob, cx + 70, cy + 70 + bob), fill=rgb(INK))
        d.ellipse((cx - 50, cy - 50 + bob, cx + 50, cy + 50 + bob), outline=rgb((116, 204, 255)), width=10)

    if 10.0 <= t < 13.6:  # tap
        y = 280
        rr(d, (60, y, W - 60, y + 520), 36, rgb(WHITE), rgb(LINE), 2)
        text_sp(d, 108, y + 52, "SOLANA · ONCHAIN", f(22), rgb(ACCENT), 3)
        d.text((108, y + 104), "Scan first.", font=f(60), fill=rgb(INK))
        d.text((108, y + 176), "Score it.", font=f(60), fill=rgb(INK))
        rr(d, (100, y + 250, 100 + text_w(d, "Don't get rugged.", f(60)) + 22, y + 340), 12, rgb(PINK_T))
        d.text((108, y + 254), "Don't get rugged.", font=f(60), fill=rgb(INK))
        pressed = 10.8 <= t < 11.2
        cy1, cy2 = y + 400, y + 492
        rr(d, (108, cy1, W - 108, cy2), 16, rgb(DEEP if pressed else ACCENT))
        lbl = "Scouting new pools…" if t >= 11.2 else "Scout new pools"
        tw = d.textlength(lbl, font=f(30))
        d.text(((W - tw) / 2, cy1 + 24), lbl, font=f(30), fill=rgb(WHITE))
        if 10.8 <= t < 11.6:
            rt = (t - 10.8) / 0.8; rad = 30 + rt * 120; rc = W / 2
            d.ellipse((rc - rad, (cy1 + cy2) / 2 - rad, rc + rad, (cy1 + cy2) / 2 + rad),
                      outline=rgb(ACCENT, 200 * (1 - rt)), width=6)
        for i in range(3):
            tt = seg(t, 11.4 + i * 0.15, 11.9 + i * 0.15)
            if tt > 0:
                d.ellipse((W / 2 - 8, y + 560 + tt * 420 + i * 30, W / 2 + 8, y + 576 + tt * 420 + i * 30),
                          fill=rgb(ACCENT, 220 * tt))

    if 13.4 <= t < 17.1:  # results
        cards = [
            ("Warren", "48/100", "WATCH", PINK_T, PINK_I, "mint authority revoked · thin liquidity $3 · top-10 holders 46%"),
            ("PARTY", "10/100", "REJECT", RED_T, RED_I, "mint authority still live · freeze authority still live · low liquidity $8501"),
            ("Decel", "2/100", "REJECT", RED_T, RED_I, "mint authority still live · freeze authority still live · thin liquidity $1893"),
        ]
        for i, (sym, sc, v, bg, ik, why) in enumerate(cards):
            st = 13.4 + i * 0.42; a = seg(t, st, st + 0.42)
            if a <= 0: continue
            yy = 300 + i * 360 + (1 - a) * 70
            rr(d, (60, yy, W - 60, yy + 300), 32, rgb(WHITE), rgb(LINE), 2)
            d.text((100, yy + 44), sym, font=f(42), fill=rgb(INK))
            d.text((100, yy + 108), sc, font=f(30, False), fill=rgb(SLATE))
            tw = d.textlength(v, font=f(24))
            rr(d, (W - 100 - tw - 32, yy + 46, W - 100, yy + 94), 24, rgb(bg))
            d.text((W - 100 - tw - 16, yy + 54), v, font=f(24), fill=rgb(ik))
            for j, ln in enumerate(wrap(d, why, f(22, False), W - 240)[:3]):
                d.text((100, yy + 160 + j * 34), ln, font=f(22, False), fill=rgb(SLATE))
            d.text((100, yy + 262), "Data by CoinGecko API", font=f(18, False), fill=rgb(FAINT))

    if 17.0 <= t < 20.6:  # traceable
        yy = 330
        rr(d, (60, yy, W - 60, yy + 640), 32, rgb(WHITE), rgb(LINE), 2)
        d.text((100, yy + 50), "Warren", font=f(48), fill=rgb(INK))
        pulse = 1 + 0.06 * math.sin((t - 17.0) * 6) * seg(t, 17.0, 17.4)
        d.text((100, yy + 130), "48/100", font=f(int(56 * pulse)), fill=rgb(ACCENT))
        tw = d.textlength("WATCH", font=f(24))
        rr(d, (W - 100 - tw - 32, yy + 52, W - 100, yy + 100), 24, rgb(PINK_T))
        d.text((W - 100 - tw - 16, yy + 60), "WATCH", font=f(24), fill=rgb(PINK_I))
        items = ["mint authority revoked", "thin liquidity $3", "top-10 holders 46%", "pool <1h old"]
        marks = ["✓", "✗", "✗", "✗"]
        for j, (it, mk) in enumerate(zip(items, marks)):
            st = 17.6 + j * 0.45; a = seg(t, st, st + 0.3)
            if a <= 0: continue
            y2 = yy + 250 + j * 80
            d.text((100, y2), mk, font=f(34), fill=rgb(GREEN_I if mk == "✓" else RED_I))
            d.text((150, y2 + 4), it, font=f(30, False), fill=rgb(INK, 255 * a))
            d.line((150, y2 + 46, 150 + (W - 320) * a, y2 + 46), fill=rgb(LINE), width=2)

    if 20.4 <= t < 23.6:  # steps
        text_sp(d, 72, 250, "HOW IT WORKS", f(22), rgb(ACCENT), 3)
        d.text((72, 296), "From a fresh pool to a verdict in one tap.", font=f(38), fill=rgb(INK))
        steps = [("1", "Connect", "Link a wallet with Seeker Connect — or skip it."),
                 ("2", "Scout", "Pull the newest Solana pools from live data."),
                 ("3", "Read the brief", "Score out of 100, a verdict, and the reasons."),
                 ("4", "Verify", "Every point maps to a field you can check.")]
        for i, (n, title, desc) in enumerate(steps):
            y = 410 + i * 190; hl = 20.8 + i * 0.55; act = seg(t, hl, hl + 0.3)
            rr(d, (60, y, W - 60, y + 165), 26, rgb(WHITE), rgb(ACCENT if act > 0.5 else LINE), 3 if act > 0.5 else 2)
            rr(d, (96, y + 42, 176, y + 122), 18, rgb(TINT))
            d.text((126, y + 60), n, font=f(38), fill=rgb(ACCENT))
            d.text((210, y + 44), title, font=f(40), fill=rgb(INK))
            d.text((210, y + 100), desc, font=f(24, False), fill=rgb(SLATE))

    if 23.4 <= t < 29.7:  # wallet flow: connect -> connected -> sign -> verified
        # Step 1: connect button (23.4-25.4), tap ripple at 24.6
        rr(d, (60, 300, W - 60, 820), 32, rgb(WHITE), rgb(LINE), 2)
        text_sp(d, 100, 350, "WALLET FLOW", f(22), rgb(ACCENT), 3)
        d.text((100, 400), "Seeker Connect", font=f(46), fill=rgb(INK))
        if t < 25.6:
            pressed = 24.6 <= t < 25.0
            rr(d, (100, 520, W - 100, 640), 22, rgb(DEEP if pressed else INK))
            d.ellipse((140, 560, 200, 620), fill=rgb(WHITE))
            d.text((146, 574), "S", font=f(34), fill=rgb(INK))
            d.text((230, 568), "Connect with Seeker", font=f(36), fill=rgb(WHITE))
            if 24.6 <= t < 25.4:
                rt = (t - 24.6) / 0.8; rad = 40 + rt * 200
                d.ellipse((W / 2 - rad, 580 - rad, W / 2 + rad, 580 + rad), outline=rgb(ACCENT, 180 * (1 - rt)), width=8)
        else:
            # connected state
            a = seg(t, 25.6, 26.0)
            d.text((100, 520), "Connected", font=f(34), fill=rgb(GREEN_I))
            d.text((100, 570), "GHc8…ihwL", font=f(40), fill=rgb(INK))
            d.text((100, 640), "No custody · revocable", font=f(24, False), fill=rgb(SLATE))
        # Step 2: sign message (26.0-28.0)
        if t >= 26.0:
            a = seg(t, 26.0, 26.4)
            rr(d, (100, 700, W - 100, 790), 20, rgb(ACCENT))
            lbl = "Sign message" if t < 27.0 else "Signing…"
            tw = d.textlength(lbl, font=f(32))
            d.text(((W - tw) / 2, 725), lbl, font=f(32), fill=rgb(WHITE))
        # Step 3: signature shown (28.0+)
        if t >= 28.0:
            a = seg(t, 28.0, 28.4)
            rr(d, (60, 860, W - 60, 1290), 28, rgb(TINT), rgb(ACCENT), 3)
            d.text((100, 900), "Signature verified ✓", font=f(34), fill=rgb(GREEN_I))
            d.text((100, 960), "anFPVjVMSAUoJZyf5MVCzKYEz3pvAWJ6y", font=f(24, False), fill=rgb(SLATE))
            d.text((100, 1000), "cZUrJ2RW4jqCikhgWLECebNVipHBos46v", font=f(24, False), fill=rgb(SLATE))
            d.text((100, 1040), "Bb8KiLLkLvNdRuN3dww2zafnexB1WC2", font=f(24, False), fill=rgb(SLATE))
            d.text((100, 1100), "Wallet proves identity. Scout never moves funds.", font=f(24, False), fill=rgb(SLATE))

    if 29.6 <= t < 33.0:  # FAQ
        text_sp(d, 72, 250, "FAQ", f(22), rgb(ACCENT), 3)
        d.text((72, 296), "Straight answers.", font=f(46), fill=rgb(INK))
        qs = [("Does Scout hold my funds?", "No. It never signs, never sends, never custodies."),
              ("Where does the score come from?", "Deterministic rules over CoinGecko fields."),
              ("Do I need an API key?", "No. The proxy injects it server-side.")]
        for i, (q, a) in enumerate(qs):
            y = 420 + i * 220
            rr(d, (60, y, W - 60, y + 190), 26, rgb(WHITE), rgb(LINE), 2)
            d.text((100, y + 40), q, font=f(34), fill=rgb(INK))
            if i == 0 and t > 30.4:
                d.text((100, y + 110), a, font=f(24, False), fill=rgb(SLATE))
            else:
                tw = d.textlength("+", font=f(44))
                d.text((W - 100 - tw, y + 30), "+", font=f(44), fill=rgb(INK))

    if 33.0 <= t < 37.2:  # architecture
        y = 480
        rr(d, (90, y, 330, y + 420), 30, rgb(WHITE), rgb(LINE), 2)
        d.text((130, y + 180), "APK", font=f(40), fill=rgb(INK))
        d.text((130, y + 240), "no key", font=f(24, False), fill=rgb(SLATE))
        d.line((360, y + 210, 520, y + 210), fill=rgb(ACCENT), width=8)
        d.polygon([(520, y + 190), (560, y + 210), (520, y + 230)], fill=rgb(ACCENT))
        rr(d, (580, y, 990, y + 420), 30, rgb(TINT), rgb(ACCENT), 4)
        d.text((620, y + 120), "Worker", font=f(44), fill=rgb(INK))
        d.text((620, y + 180), "squeekimpact", font=f(26, False), fill=rgb(SLATE))
        d.text((620, y + 220), "key server-side", font=f(24, False), fill=rgb(ACCENT))
        d.line((810, y + 430, 810, y + 520), fill=rgb(ACCENT), width=8)
        d.polygon([(790, y + 520), (810, y + 560), (830, y + 520)], fill=rgb(ACCENT))
        d.text((700, y + 580), "CoinGecko API", font=f(34, False), fill=rgb(SLATE))
        d.text((72, 1120), "The API key never ships in the app.", font=f(44), fill=rgb(INK))

    if t >= 37.0:  # close
        a = seg(t, 37.0, 37.6); y = 330 + (1 - a) * 40
        rr(d, (60, y, W - 60, y + 560), 36, rgb(WHITE), rgb(LINE), 2)
        text_sp(d, 108, y + 56, "SOLANA · ONCHAIN", f(22), rgb(ACCENT), 3)
        d.text((108, y + 110), "Scan first.", font=f(64), fill=rgb(INK))
        d.text((108, y + 190), "Score it.", font=f(64), fill=rgb(INK))
        rr(d, (100, y + 270, 100 + text_w(d, "Don't get rugged.", f(64)) + 22, y + 368), 12, rgb(PINK_T))
        d.text((108, y + 276), "Don't get rugged.", font=f(64), fill=rgb(INK))
        d.text((108, y + 410), "Seeker Scout", font=f(34), fill=rgb(ACCENT))
        d.text((108, y + 462), "github.com/jinkatama105/seeker-scout", font=f(22, False), fill=rgb(SLATE))
        d.text((108, y + 510), "Data by CoinGecko API", font=f(18, False), fill=rgb(FAINT))

    # captions
    caps = [(0, 3, "Every hour, hundreds of new tokens launch on Solana."),
            (3, 6.5, "Most are noise. Some will take your money."),
            (6.5, 10, "Seeker Scout does the screening for you."),
            (10, 13.5, "One tap."),
            (13.5, 17, "Ten live pools, scored before you can squint at a chart."),
            (17, 20.5, "Every point is traceable. No black-box AI."),
            (20.5, 23.5, "Connect. Scout. Read the brief. Verify."),
            (23.5, 26.0, "Connect with Seeker — one tap."),
            (26.0, 29.5, "Sign to prove identity. No transaction, no custody."),
            (29.5, 33, "Straight answers, on screen."),
            (33, 37, "The API key never ships in the app."),
            (37, 42.1, "Seeker Scout. Scan first. Score it. Don't get rugged.")]
    for a, b, cap in caps:
        if a <= t < b:
            lines = wrap(d, cap, f(30, False), W - 180)
            bh = 30 + len(lines) * 44
            d.rounded_rectangle((60, H - 130 - bh, W - 60, H - 110), radius=18, fill=(23, 23, 43, 235))
            for j, ln in enumerate(lines):
                tw = d.textlength(ln, font=f(30, False))
                d.text(((W - tw) / 2, H - 118 - bh + j * 44), ln, font=f(30, False), fill=rgb(WHITE))
            break
    return img.convert("RGB")


def main():
    os.makedirs(FR, exist_ok=True)
    for i in range(NF):
        compose(i / FPS).save(os.path.join(FR, f"{i:05d}.jpg"), quality=88)
        if i % 150 == 0: print("frame", i, "/", NF, flush=True)
    mp4 = os.path.join(OUT, "SeekerScout-Demo-42s-wallet.mp4")
    subprocess.run(["ffmpeg", "-y", "-v", "error", "-framerate", "30",
                    "-i", os.path.join(FR, "%05d.jpg"),
                    "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "20",
                    "-movflags", "+faststart", mp4], check=True)
    print("WROTE", mp4)


if __name__ == "__main__":
    main()
