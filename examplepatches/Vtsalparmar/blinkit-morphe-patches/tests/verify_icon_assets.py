import glob, hashlib, zipfile
from pathlib import Path
EXPECTED = {
    "midnight": "fff30415037f515feac13da9b007403d34ca2e22",
    "grocery": "59f55ebfaf22426e83aae902d6fb9d861449a55f",
    "rose": "d74c7bfef5fe6ceb74119754ea9229c5182fda8d",
    "festive": "4721d4d87b60064172798b63afb6cae9a5dd61ea",
    "emerald_speed": "3fb9274636cabdbd16a3bae56e604ca705556f40",
    "electric_black": "2396c3e3401ae7f519249169bbc6eb26df9c4df5",
    "winking_b": "9db538e819652378d6d3b6dea7c73b254a9a2fef",
    "wordmark_3d": "45608b79517751dd1faf0d0bcd6349730a536e91",
    "emerald_glow": "c9d2a48e677d4afee657547208b9b590e982620d",
}
ADAPTIVE = {
    "midnight": "ad7dc4cc5c8c07641863460875f8affc0df7899d",
    "grocery": "f4316a3c3bc6644fb2819cedb8e319dd66e2ab1c",
    "rose": "50f5710526efd6bca7ab306677fd1f0bea05d71e",
    "festive": "7b4d86b7725bc2983a184d90c9ac1675d149b0d6",
    "emerald_speed": "8cab881f2bb717d3f93a710085b0f9aba0c835eb",
    "electric_black": "ffece708c3341aa56db574ed231be9c1a01d1e34",
    "winking_b": "042d3184e41a2e89fd6682fbffd221df4c449b5d",
    "wordmark_3d": "89235c251e83d1b3bcb5598594c121478e32f6b2",
    "emerald_glow": "a6455fbebd5c76a4b021b023d443e91d3479d5b4",
}
# Lossless WebP container: the new assets are prepared at fixed launcher sizes.
NEW = ["emerald_speed","electric_black","winking_b","wordmark_3d","emerald_glow"]
def verify_new_size(data, width, height, alpha):
    assert data[12:16] == b"VP8L" and data[20] == 0x2f
    bits = int.from_bytes(data[21:25], "little")
    assert ((bits & 0x3fff) + 1, ((bits >> 14) & 0x3fff) + 1) == (width, height)
    assert bool(bits & (1 << 28)) == alpha
assert EXPECTED.keys() == ADAPTIVE.keys() and len(EXPECTED) == 9
# Ensure the two picker lists and native launcher registrations agree.
import re
for variant in ("blinkit", "blinkitlit"):
    picker = Path(f"extensions/extension/src/main/java/dev/vtsal/{variant}/extension/ProfileIconPicker.java").read_text()
    patch = Path(f"patches/src/main/kotlin/dev/vtsal/{variant}/patches/ExperiencePatches.kt").read_text()
    alias_names = re.findall(r'"PATCH_([A-Z0-9_]+)"', re.search(r'\bCOMMUNITY=\{([^}]+)\}', picker).group(1))
    labels = re.findall(r'"[^"]+"', re.search(r'\bCOMMUNITY_LABEL=\{([^}]+)\}', picker).group(1))
    gallery = re.findall(r'"([a-z0-9_]+)"', re.search(r'val names = listOf\(([^)]+)\)', patch).group(1))
    assert gallery == list(EXPECTED) and [x.lower() for x in alias_names] == gallery
    assert len(labels) == len(gallery)
files = glob.glob("patches/build/libs/*.mpp")
assert len(files) == 1, files
with zipfile.ZipFile(files[0]) as z:
    assert z.testzip() is None
    for name, expected in EXPECTED.items():
        path = f"blinkit/icons/{name}.webp"
        data = z.read(path)
        assert data[:4] == b"RIFF" and data[8:12] == b"WEBP", path
        actual = hashlib.sha1(f"blob {len(data)}\0".encode() + data).hexdigest()
        assert actual == expected, (path, actual)
        assert data == Path("patches/src/main/resources", path).read_bytes(), path
        if name in NEW: verify_new_size(data, 128, 128, True)
        print("Verified approved artwork:", name, len(data), actual)
    for name, expected in ADAPTIVE.items():
        path = f"blinkit/adaptive/{name}.webp"
        data = z.read(path)
        assert data[:4] == b"RIFF" and data[8:12] == b"WEBP", path
        actual = hashlib.sha1(f"blob {len(data)}\0".encode() + data).hexdigest()
        assert actual == expected, (path, actual)
        assert data == Path("patches/src/main/resources", path).read_bytes(), path
        if name in NEW: verify_new_size(data, 216, 216, False)
        print("Verified optimized adaptive artwork:", name, len(data), actual)
