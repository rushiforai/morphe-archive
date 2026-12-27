// How a vector is stored: scaled to signed bytes, in base64, since the database's binding takes
// text. Read back, it is at unit length, so the dot product of two is their cosine.
import { fromBytes, toBytes } from '../../../lib/binary.ts';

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
  return fromBytes(Uint8Array.from(vector, (value) => Math.round((value / (most || 1)) * 127)));
}

/** Null for a vector without a direction. */
export const unpack = (text: string): Float32Array | null =>
  unit(new Int8Array(toBytes(text).buffer));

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
