// equiv/png: PNG decoding (zlib only) and the small pictures compare.js checks within a tolerance.
"use strict";
const zlib = require("zlib");
function decode(buf) {
  let p = 8, w = 0, h = 0, ct = 0; const idat = [];
  while (p < buf.length) {
    const len = buf.readUInt32BE(p), type = buf.toString("ascii", p + 4, p + 8), data = buf.subarray(p + 8, p + 8 + len);
    if (type === "IHDR") { w = data.readUInt32BE(0); h = data.readUInt32BE(4); ct = data[9]; if (data[8] !== 8) throw new Error("only 8-bit PNGs"); }
    else if (type === "IDAT") idat.push(data); else if (type === "IEND") break;
    p += 12 + len;
  }
  const bpp = ct === 6 ? 4 : ct === 2 ? 3 : ct === 0 ? 1 : ct === 4 ? 2 : 0; if (!bpp) throw new Error("PNG colour type " + ct);
  const raw = zlib.inflateSync(Buffer.concat(idat)), stride = w * bpp, out = Buffer.alloc(h * stride);
  for (let y = 0; y < h; y++) {
    const f = raw[y * (stride + 1)], src = raw.subarray(y * (stride + 1) + 1, (y + 1) * (stride + 1)), row = y * stride;
    for (let x = 0; x < stride; x++) {
      const a = x >= bpp ? out[row + x - bpp] : 0, b = y ? out[row - stride + x] : 0, c = x >= bpp && y ? out[row - stride + x - bpp] : 0;
      let v = src[x];
      if (f === 1) v += a; else if (f === 2) v += b; else if (f === 3) v += (a + b) >> 1;
      else if (f === 4) { const pp = a + b - c, pa = Math.abs(pp - a), pb = Math.abs(pp - b), pc = Math.abs(pp - c); v += pa <= pb && pa <= pc ? a : pb <= pc ? b : c; }
      out[row + x] = v & 255;
    }
  }
  return { w, h, bpp, px: out };
}
// The small picture: the screenshot averaged over 4x4 blocks, RGB, with a 4-byte width and height header.
// A sub-pixel shift of moving text or a rasterizer's off-by-a-few-levels pixel averages out; a real
// change (one pixel of padding, a colour, a missing part) moves whole edges and stays well visible.
const K = 4;
function small(pngBuf) {
  const { w, h, bpp, px } = decode(pngBuf), W = Math.floor(w / K), H = Math.floor(h / K), out = Buffer.alloc(4 + W * H * 3);
  out.writeUInt16BE(W, 0); out.writeUInt16BE(H, 2);
  for (let Y = 0; Y < H; Y++) for (let X = 0; X < W; X++) for (let c = 0; c < 3; c++) {
    let s = 0; for (let dy = 0; dy < K; dy++) for (let dx = 0; dx < K; dx++) s += px[((Y * K + dy) * w + X * K + dx) * bpp + Math.min(c, bpp - 1)];
    out[4 + (Y * W + X) * 3 + c] = Math.round(s / (K * K));
  }
  return zlib.deflateSync(out);
}
// Differences between two small pictures: the largest block difference and how many blocks differ by more
// than TOL levels. Measured Nov 30: the same code differs by at most 16 (moving Niconico text), a 1 px padding change by 48 on 200 to 350 blocks.
const TOL = 24;
function smallDiff(a, b) {
  a = zlib.inflateSync(a); b = zlib.inflateSync(b);
  if (a.length !== b.length || a.readUInt32BE(0) !== b.readUInt32BE(0)) return { max: 255, over: Infinity };
  let max = 0, over = 0;
  for (let i = 4; i < a.length; i += 3) {
    const d = Math.max(Math.abs(a[i] - b[i]), Math.abs(a[i + 1] - b[i + 1]), Math.abs(a[i + 2] - b[i + 2]));
    if (d > max) max = d; if (d > TOL) over++;
  }
  return { max, over };
}
module.exports = { decode, small, smallDiff, TOL };
