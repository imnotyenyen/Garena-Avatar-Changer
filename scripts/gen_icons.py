"""Generate the adaptive launcher foreground from docs/app-avatar.jpg.

Requires Pillow (only needed when changing the artwork or icon layout).
The generated PNG is committed; the Android build itself does not need Python.
"""

from pathlib import Path

from PIL import Image, ImageDraw


ROOT = Path(__file__).resolve().parents[1]
ART = ROOT / "docs" / "app-avatar.jpg"
FOREGROUND = (
    ROOT / "android" / "app" / "src" / "main" / "res" / "drawable-xxxhdpi"
    / "ic_launcher_foreground.png"
)
ICON_BACKGROUND = (231, 221, 247, 255)  # #E8894A
BACKDROP = (200, 181, 234, 255)  # slightly darker orange


def main() -> None:
    source = Image.open(ART).convert("RGB")
    # Canvas: 108dp adaptive icon foreground at xxxhdpi (4 px/dp).
    canvas = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
    draw = ImageDraw.Draw(canvas)
    draw.ellipse((48, 58, 384, 394), fill=BACKDROP)

    # A slightly off-centre crop keeps the face and eyes inside the circle.
    crop = source.crop((24, 50, 627, 653)).resize((264, 264), Image.Resampling.LANCZOS)
    mask = Image.new("L", (264, 264), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, 263, 263), fill=255)
    canvas.paste(crop, (84, 84), mask)
    draw.ellipse((81, 81, 350, 350), outline="white", width=6)

    FOREGROUND.parent.mkdir(parents=True, exist_ok=True)
    canvas.save(FOREGROUND, optimize=True)


if __name__ == "__main__":
    main()

