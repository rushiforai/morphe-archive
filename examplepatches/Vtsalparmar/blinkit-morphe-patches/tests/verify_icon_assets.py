import glob, hashlib, zipfile
from pathlib import Path
EXPECTED = {
    "midnight": "fff30415037f515feac13da9b007403d34ca2e22",
    "grocery": "59f55ebfaf22426e83aae902d6fb9d861449a55f",
    "rose": "d74c7bfef5fe6ceb74119754ea9229c5182fda8d",
    "festive": "4721d4d87b60064172798b63afb6cae9a5dd61ea",
}
ADAPTIVE = {
    "midnight": "ad7dc4cc5c8c07641863460875f8affc0df7899d",
    "grocery": "f4316a3c3bc6644fb2819cedb8e319dd66e2ab1c",
    "rose": "50f5710526efd6bca7ab306677fd1f0bea05d71e",
    "festive": "7b4d86b7725bc2983a184d90c9ac1675d149b0d6",
}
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
        print("Verified approved artwork:", name, len(data), actual)
    for name, expected in ADAPTIVE.items():
        path = f"blinkit/adaptive/{name}.webp"
        data = z.read(path)
        assert data[:4] == b"RIFF" and data[8:12] == b"WEBP", path
        actual = hashlib.sha1(f"blob {len(data)}\0".encode() + data).hexdigest()
        assert actual == expected, (path, actual)
        assert data == Path("patches/src/main/resources", path).read_bytes(), path
        print("Verified optimized adaptive artwork:", name, len(data), actual)
