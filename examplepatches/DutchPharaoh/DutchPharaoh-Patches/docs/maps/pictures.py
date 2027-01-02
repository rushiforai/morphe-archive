"""Builds globe.pack from NASA's Blue Marble tiles (npm @freetiler/nasa-bluemarble, level 7):
5460 little-endian (start, length) pairs for levels 1 to 6, row by row, and then the WebP pictures."""
import io, struct, sys
from multiprocessing import Pool
import numpy as np
from PIL import Image
T, OUT = sys.argv[1], sys.argv[2]
LIFT = np.clip((np.arange(256) / 255) ** 0.87 * 255 + .5, 0, 255).astype(np.uint8)  # dark forests are hard to see on a phone
def enc(a, l):
    b = io.BytesIO(); Image.fromarray(LIFT[np.clip(a + .5, 0, 255).astype(np.uint8)]).save(b, 'WEBP', quality=80, method=5); return b.getvalue()
def half(a): return a.reshape(a.shape[0] // 2, 2, a.shape[1] // 2, 2, 3).mean((1, 3), dtype=np.float32)
def block(p):
    """One level 3 tile with all below it, and itself as pixels."""
    X, Y = p; a = np.zeros((4096, 4096, 3), np.uint8)
    for x in range(16):
        for y in range(16):
            a[y * 256:y * 256 + 256, x * 256:x * 256 + 256] = np.asarray(Image.open(f'{T}/7/{X * 16 + x}/{Y * 16 + y}.jpeg').convert('RGB'))
    out = {}; l = 6; a = half(a)
    while True:
        n = 1 << (l - 3)
        for x in range(n):
            for y in range(n): out[l, Y * n + y, X * n + x] = enc(a[y * 256:y * 256 + 256, x * 256:x * 256 + 256], l)
        if l == 3: return X, Y, a, out
        a = half(a); l -= 1
if __name__ == '__main__':
    all_ = {}; w = np.zeros((2048, 2048, 3), np.float32)
    with Pool() as pool:
        for X, Y, a, o in pool.imap_unordered(block, [(x, y) for x in range(8) for y in range(8)]):
            all_.update(o); w[Y * 256:Y * 256 + 256, X * 256:X * 256 + 256] = a
    for l in (2, 1):
        w = half(w)
        for y in range(1 << l):
            for x in range(1 << l): all_[l, y, x] = enc(w[y * 256:y * 256 + 256, x * 256:x * 256 + 256], l)
    keys = sorted(all_); assert len(keys) == 5460
    at = 8 * len(keys); head = b''
    for k in keys: head += struct.pack('<ii', at, len(all_[k])); at += len(all_[k])
    with open(OUT, 'wb') as f:
        f.write(head)
        for k in keys: f.write(all_[k])
    print(at, {l: sum(len(v) for k, v in all_.items() if k[0] == l) for l in range(1, 7)})
