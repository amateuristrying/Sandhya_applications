"""Builds the Google Play graphics for Sandhya from the raw emulator captures in raw/.

    python3 play-listing/make_graphics.py      (run from the "Sandhya app" folder, needs Pillow)

Writes icon-512.png, feature-graphic.png and screenshots/*.png next to this script. Fonts are the
app's own (Cormorant Garamond and Outfit from android-app/app/src/main/res/font).
"""
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

HERE = Path(__file__).resolve().parent
RES = HERE.parent / "android-app/app/src/main/res"
FONT = RES / "font"
RAW = HERE / "raw"
OUT = HERE / "screenshots"

PAPER = (243, 236, 223)
PAPER_DEEP = (234, 224, 206)
INK = (59, 36, 24)
INK_SOFT = (110, 88, 72)
SINDOOR = (162, 57, 42)

SHOTS = [  # file, eyebrow, headline, fit whole phone (else it bleeds off the bottom)
    ("welcome", "SANDHYA", "Find peace.\nWithin you.", True),
    ("home", "PANCHANG", "Every tithi,\nevery day", False),
    ("panchang", "FOR YOUR CITY", "Sunrise, muhurta\nand Rahu kaal", False),
    ("fasting", "FASTING TRACKER", "Keep your vrats\nwith intention", False),
    ("astro", "ASTRO PLANNING", "Colour, seva and\nmantra for today", False),
    ("ai", "SANDHYA AI", "Ask about any\npuja or mantra", False),
    ("alarms", "ALARMS", "Wake for\nBrahma muhurta", False),
]


def font(name, size):
    return ImageFont.truetype(str(FONT / f"{name}.ttf"), size)


def paper(w, h):
    """Warm paper with a soft vertical fall-off, like the app's background."""
    top, bottom = Image.new("RGB", (w, h), PAPER), Image.new("RGB", (w, h), PAPER_DEEP)
    mask = Image.linear_gradient("L").resize((w, h))
    return Image.composite(bottom, top, mask)


def spaced(draw, xy, text, fnt, fill, tracking, anchor_center=True):
    """Draws letter-spaced text (Pillow has no tracking), centred on x when asked."""
    widths = [draw.textlength(c, font=fnt) for c in text]
    total = sum(widths) + tracking * (len(text) - 1)
    x, y = xy
    if anchor_center:
        x -= total / 2
    for c, w in zip(text, widths):
        draw.text((x, y), c, font=fnt, fill=fill)
        x += w + tracking


def rounded(img, radius):
    mask = Image.new("L", img.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, img.width - 1, img.height - 1), radius, fill=255)
    out = img.convert("RGBA")
    out.putalpha(mask)
    return out


def phone(screen, width):
    """The capture inside a slim dark bezel with rounded corners, plus its drop shadow."""
    bezel = max(10, width // 70)
    scr_w = width - 2 * bezel
    scr = screen.resize((scr_w, round(screen.height * scr_w / screen.width)), Image.LANCZOS)
    radius = width // 11
    body = Image.new("RGBA", (width, scr.height + 2 * bezel), (0, 0, 0, 0))
    ImageDraw.Draw(body).rounded_rectangle((0, 0, body.width - 1, body.height - 1), radius, fill=(30, 22, 17, 255))
    body.alpha_composite(rounded(scr, radius - bezel), (bezel, bezel))
    shadow = Image.new("RGBA", (body.width + 160, body.height + 160), (0, 0, 0, 0))
    sil = Image.new("RGBA", body.size, (59, 36, 24, 70))
    sil.putalpha(ImageChops.multiply(body.getchannel("A"), Image.new("L", body.size, 70)))
    shadow.alpha_composite(sil, (80, 100))
    return body, shadow.filter(ImageFilter.GaussianBlur(34))


def screenshot(name, eyebrow, headline, fit):
    W, H = 1080, 1920
    canvas = paper(W, H).convert("RGBA")
    d = ImageDraw.Draw(canvas)
    spaced(d, (W / 2, 120), eyebrow, font("outfit_medium", 30), SINDOOR, 7)
    head = font("cormorant_medium", 92)
    y = 178
    for line in headline.split("\n"):
        d.text((W / 2, y), line, font=head, fill=INK, anchor="ma")
        y += 98
    screen = Image.open(RAW / f"{name}.png").convert("RGB")
    if name == "alarms":  # end the frame above the small print under the list, which the canvas would cut mid-line
        screen = screen.crop((0, 0, screen.width, 1790))
    top = 430
    if fit:
        width = round((H - top - 70) * screen.width / screen.height)
    else:
        width = 900
    body, shadow = phone(screen, width)
    x = (W - body.width) // 2
    canvas.alpha_composite(shadow, (x - 80, top - 80))
    canvas.alpha_composite(body, (x, top))
    return canvas.convert("RGB")


def icon():
    S = 512
    canvas = Image.new("RGBA", (S, S), PAPER + (255,))
    emblem = Image.open(HERE.parent.parent / "Sandhya site/sandhya-emblem.webp").convert("RGBA")
    h = 360
    emblem = emblem.resize((round(emblem.width * h / emblem.height), h), Image.LANCZOS)
    canvas.alpha_composite(emblem, ((S - emblem.width) // 2, (S - h) // 2 + 4))
    return canvas  # Play asks for a 32-bit PNG for the icon; the other graphics must have no alpha


def feature_graphic():
    W, H = 1024, 500
    canvas = paper(W, H).convert("RGBA")
    # The goddess from the welcome screen, faded into the paper on the right.
    welcome = Image.open(RAW / "welcome.png").convert("RGB")
    goddess = welcome.crop((40, 330, 1040, 1480))
    gh = 470
    goddess = goddess.resize((round(goddess.width * gh / goddess.height), gh), Image.LANCZOS)
    # Horizontal ramp: transparent at the left edge, fully drawn from a third of the way in.
    fade = Image.linear_gradient("L").rotate(90).resize(goddess.size).point(lambda v: min(255, v * 3))
    goddess = goddess.convert("RGBA")
    goddess.putalpha(fade)
    canvas.alpha_composite(goddess, (W - goddess.width - 10, (H - gh) // 2 + 8))

    emblem = Image.open(HERE.parent.parent / "Sandhya site/sandhya-emblem.webp").convert("RGBA")
    eh = 150
    emblem = emblem.resize((round(emblem.width * eh / emblem.height), eh), Image.LANCZOS)
    canvas.alpha_composite(emblem, (84, 92))
    d = ImageDraw.Draw(canvas)
    d.text((80, 250), "Sandhya", font=font("cormorant_medium", 112), fill=INK)
    d.text((84, 378), "Panchang · Festivals · Vrats", font=font("outfit_regular", 30), fill=INK_SOFT)
    return canvas.convert("RGB")


if __name__ == "__main__":
    OUT.mkdir(exist_ok=True)
    icon().save(HERE / "icon-512.png", optimize=True)
    feature_graphic().save(HERE / "feature-graphic.png", optimize=True)
    for i, (name, eyebrow, headline, fit) in enumerate(SHOTS, 1):
        screenshot(name, eyebrow, headline, fit).save(OUT / f"{i:02d}-{name}.png", optimize=True)
    print("done")
