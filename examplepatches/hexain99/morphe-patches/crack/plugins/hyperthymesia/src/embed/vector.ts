// How a vector is stored: scaled to signed bytes, in base64, since the database's binding takes
// text. Read back, it is at unit length, so the dot product of two is their cosine.
import { fromBytes } from '../../../lib/binary.ts';

const ALPHABET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/';

/** The vector at unit length, or null when it has no direction. */
export function unit(values: ArrayLike<number>): Float32Array | null {
  let sum = 0;
  for (let i = 0; i < values.length; i++) {
    sum += values[i] * values[i];
  }
  const length = Math.sqrt(sum);
  if (!Number.isFinite(length) || length === 0) {
    return null;
  }
  const out = new Float32Array(values.length);
  for (let i = 0; i < values.length; i++) {
    out[i] = values[i] / length;
  }
  return out;
}

export function pack(vector: ArrayLike<number>): string {
  let most = 0;
  for (let i = 0; i < vector.length; i++) {
    most = Math.max(most, Math.abs(vector[i]));
  }
  const bytes: Array<number> = [];
  for (let i = 0; i < vector.length; i++) {
    bytes.push(Math.round((vector[i] / (most || 1)) * 127) & 255);
  }
  let text = '';
  for (let i = 0; i < bytes.length; i += 3) {
    const group = (bytes[i] << 16) | ((bytes[i + 1] || 0) << 8) | (bytes[i + 2] || 0);
    text +=
      ALPHABET[group >> 18] +
      ALPHABET[(group >> 12) & 63] +
      (i + 1 < bytes.length ? ALPHABET[(group >> 6) & 63] : '=') +
      (i + 2 < bytes.length ? ALPHABET[group & 63] : '=');
  }
  return text;
}

/** Null for text that is no stored vector. */
export function unpack(text: string): Float32Array | null {
  const clean = text.replace(/=+$/, '');
  const values: Array<number> = [];
  for (let i = 0; i < clean.length; i += 4) {
    const digits = [0, 1, 2, 3].map((at) =>
      i + at < clean.length ? ALPHABET.indexOf(clean[i + at]) : 0,
    );
    if (digits.some((digit) => digit < 0)) {
      return null;
    }
    const group = (digits[0] << 18) | (digits[1] << 12) | (digits[2] << 6) | digits[3];
    const count = Math.min(3, Math.floor(((clean.length - i) * 3) / 4));
    for (let at = 0; at < count; at++) {
      const byte = (group >> (16 - 8 * at)) & 255;
      values.push(byte > 127 ? byte - 256 : byte);
    }
  }
  return unit(values);
}

export function dot(a: Float32Array, b: Float32Array): number {
  let sum = 0;
  for (let i = 0; i < a.length; i++) {
    sum += a[i] * b[i];
  }
  return sum;
}

/** The SHA-256 of a text's UTF-16 code units, in base64: what its vector is kept by. */
export function digest(sha256: (bytes: Uint8Array) => Uint8Array, text: string): string {
  const bytes = new Uint8Array(text.length * 2);
  for (let at = 0; at < text.length; at++) {
    const unit = text.charCodeAt(at);
    bytes[at * 2] = unit >> 8;
    bytes[at * 2 + 1] = unit & 255;
  }
  return fromBytes(sha256(bytes));
}
