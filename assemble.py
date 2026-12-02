from pathlib import Path
import hashlib
import shutil
import cairosvg

root = Path(__file__).resolve().parent
parts = sorted((root / "release-parts").glob("*.part"))
assert len(parts) == 21, "Missing release parts"
html = b"".join(p.read_bytes() for p in parts)
assert hashlib.sha256(html).hexdigest() == "a37fc2f1c781f94712244be7878d693e7666ec1d5011152b010db515065f0b29", "Original game checksum mismatch"
(root / "index.html").write_bytes(html)
for n in (192, 512):
    cairosvg.svg2png(url=str(root / "assets/icon.svg"), write_to=str(root / f"assets/icon-{n}.png"), output_width=n, output_height=n)
dst = root / "android/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png"
dst.parent.mkdir(parents=True, exist_ok=True)
shutil.copyfile(root / "assets/icon-192.png", dst)
dist = root / "dist"
(dist / "assets").mkdir(parents=True, exist_ok=True)
for path in ("index.html", "manifest.webmanifest", "sw.js", ".nojekyll", "assets/icon.svg", "assets/icon-192.png", "assets/icon-512.png"):
    shutil.copyfile(root / path, dist / path)
print("Original 4.0 game verified and assembled:", len(html), "bytes")
