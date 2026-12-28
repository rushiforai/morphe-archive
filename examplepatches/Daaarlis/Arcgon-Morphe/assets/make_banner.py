#!/usr/bin/env python3
"""Arcgon README banner — minimal, creamy, Arc style.

Flat cream background, the variant-7 logo centred with no tile/stroke
box around it, and a small "Arcgon" wordmark below. Nothing else:
no stars, no gradient blobs, no feature list, no pill.
Logo fills are re-segmented from the adaptive foreground layer using
the same method as morphe/logo/variants/generate_variants.py.
"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFont
from scipy import ndimage

HERE = os.path.dirname(os.path.abspath(__file__))
LOGO_SRC = os.path.expanduser(
    '~/workspace/projects/arc-search-patch/morphe/logo/'
    'ic_launcher_foreground_arcgon.webp')
CREAM = (246, 239, 227)          # #F6EFE3
INK = (56, 80, 106)              # #38506A (palette deep)
PALETTE = {'tan': '#C99379', 'slate': '#4B545E', 'steel': '#7991A8',
           'mauve': '#7D7585', 'deep': '#38506A'}
S, N = 4, 324                    # render logo at 1296px, then downscale

def hx(h):
    return np.array([int(h[i:i + 2], 16) for i in (1, 3, 5)], dtype=float)
PAL = {k: hx(v) for k, v in PALETTE.items()}

# ---- segment source foreground (same as generate_variants.py) -------------
im = np.array(Image.open(LOGO_SRC).convert('RGBA')).astype(float)
rgb, alpha = im[:, :, :3], im[:, :, 3]
protos = {'A': (252, 74, 93), 'swoosh': (2, 36, 207),
          'tail': (255, 159, 153), 'line': (255, 255, 255)}
keys = list(protos)
D = np.stack([((rgb - np.array(protos[k])) ** 2).sum(2) for k in keys])
idx = D.argmin(0)
hard = {k: (idx == i) & (alpha > 128) for i, k in enumerate(keys)}
# drop speckled semi-transparent edge pixels classified as white line:
# keep only line pixels close to a real fill
fill_hard = hard['A'] | hard['swoosh'] | hard['tail']
dist_fill = ndimage.distance_transform_edt(~fill_hard)
hard['line'] &= dist_fill <= 7
# remove dashed halo speckles: tiny disconnected components in any mask
for k in keys:
    lab, n = ndimage.label(hard[k])
    if n:
        sizes = ndimage.sum_labels(hard[k], lab, range(1, n + 1))
        keep = np.zeros(n + 1, bool)
        keep[1:] = sizes >= 60
        hard[k] &= keep[lab]
soft = {k: ndimage.gaussian_filter(hard[k].astype(np.float32), 0.7)
        for k in keys}

def upscale(mask):
    img = Image.fromarray((np.clip(mask, 0, 1) * 255).astype(np.uint8))
    img = img.resize((N * S, N * S), Image.LANCZOS)
    return np.clip(np.array(img).astype(float) / 255.0, 0, 1)

soft_big = {k: upscale(v) for k, v in soft.items()}

yy, xx = np.mgrid[0:N * S, 0:N * S]
tx = np.clip((xx / S - 80) / 164.0, 0, 1)
ty = np.clip((yy / S - 95) / 134.0, 0, 1)
FIELDS = {'x': tx, 'y': ty, 'diag': (tx + ty) / 2}

def colour_field(spec):
    if isinstance(spec, str):
        return np.broadcast_to(PAL[spec], (N * S, N * S, 3)).copy()
    c1, c2, axis = spec
    t = FIELDS[axis][:, :, None]
    return PAL[c1] * (1 - t) + PAL[c2] * t

# variant 7: A tan->steel diag, swoosh mauve->deep x, tail mauve.
# White outline lines become cream so they read as negative space
# on the cream background instead of a stroke box.
weights = {k: soft_big[k] for k in ('A', 'swoosh', 'tail')}
total = sum(weights.values())
fg = np.zeros((N * S, N * S, 3))
for k, spec in (('A', ('tan', 'steel', 'diag')),
                ('swoosh', ('mauve', 'deep', 'x')),
                ('tail', 'mauve')):
    fg += colour_field(spec) * weights[k][:, :, None]
fg /= np.maximum(total, 1e-6)[:, :, None]
w = np.clip(total, 0, 1)[:, :, None]
canvas = np.broadcast_to(np.array(CREAM, float), fg.shape).copy()
canvas = canvas * (1 - w) + fg * w
lw = soft_big['line'][:, :, None]
canvas = canvas * (1 - lw) + np.array(CREAM, float) * lw
logo = Image.fromarray(np.clip(canvas, 0, 255).astype(np.uint8))
logo = logo.crop(logo.getbbox()) if False else logo
# crop to glyph: non-cream pixels
arr = np.array(logo).astype(int)
mask = np.abs(arr - np.array(CREAM)).sum(2) > 24
ys, xs = np.where(mask)
logo = logo.crop((xs.min(), ys.min(), xs.max() + 1, ys.max() + 1))
print('glyph', logo.size)

# ---- compose banner --------------------------------------------------------
W, H = 1600, 640
banner = Image.new('RGB', (W, H), CREAM)
target_h = 330
scale = target_h / logo.height
logo_small = logo.resize((round(logo.width * scale), target_h),
                         Image.LANCZOS)
# group: logo + gap + wordmark, centred as one block
font = ImageFont.truetype('/usr/share/fonts/truetype/noto/NotoSans-Medium.ttf', 46)
word = 'Arcgon'
d = ImageDraw.Draw(banner)
tb = d.textbbox((0, 0), word, font=font)
word_h = tb[3] - tb[1]
gap = 44
group_h = target_h + gap + word_h
top = (H - group_h) // 2
banner.paste(logo_small, ((W - logo_small.width) // 2, top))
d.text(((W - (tb[2] - tb[0])) / 2 - tb[0], top + target_h + gap - tb[1]),
       word, font=font, fill=INK)
out = os.path.join(HERE, 'banner.png')
banner.save(out, optimize=True)
print(out, banner.size, os.path.getsize(out), 'bytes')
