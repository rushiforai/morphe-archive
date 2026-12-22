// Bytes, hashing, encryption, and gzip. Hermes has no TextDecoder, WebCrypto, or compression
// streams, so the work is done in Java, through palace.native. The plugins store and send bytes as
// text, so they are base64 strings everywhere in them. Tests pass an implementation on Node.js (test/binary.ts).

/** Bytes as standard base64. */
export type Base64 = string;

export interface Binary {
  utf8Encode(text: string): Promise<Base64>;
  utf8Decode(bytes: Base64): Promise<string>;
  randomBytes(count: number): Promise<Base64>;
  sha256(bytes: Base64): Promise<Base64>;
  /** The hash, at once: for small inputs, since the JavaScript thread waits for it. */
  sha256Sync: (bytes: Uint8Array) => Uint8Array;
  /** HMAC-SHA256, at once: for small inputs. */
  hmacSha256Sync: (key: Uint8Array, data: Uint8Array) => Uint8Array;
  pbkdf2Sha256(
    password: Base64,
    salt: Base64,
    iterations: number,
    keyBytes: number,
  ): Promise<Base64>;
  /** The result is the ciphertext followed by the 16-byte tag, as WebCrypto returns it. */
  aesGcmEncrypt(key: Base64, iv: Base64, data: Base64): Promise<Base64>;
  aesGcmDecrypt(key: Base64, iv: Base64, data: Base64): Promise<Base64>;
  /** scrypt with cost `n`, a power of two. It takes 128 * n * r bytes of memory, and is refused over 64 MiB. */
  scrypt(
    password: Base64,
    salt: Base64,
    n: number,
    r: number,
    p: number,
    keyBytes: number,
  ): Promise<Base64>;
  /** ChaCha20-Poly1305 with a 12-byte nonce and no associated data. The 16-byte tag follows the ciphertext. */
  chaCha20Poly1305Encrypt(key: Base64, nonce: Base64, data: Base64): Promise<Base64>;
  /** Rejects when the key is another or the data changed. */
  chaCha20Poly1305Decrypt(key: Base64, nonce: Base64, data: Base64): Promise<Base64>;
  gzip(bytes: Base64): Promise<Base64>;
  gunzip(bytes: Base64): Promise<Base64>;
}

/** Standard base64 to the URL-safe form without padding. */
export function toBase64Url(bytes: Base64): string {
  return bytes.replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/g, '');
}

export function fromBase64Url(text: string): Base64 {
  let base64 = text.replace(/-/g, '+').replace(/_/g, '/');
  while (base64.length % 4) base64 += '=';
  return base64;
}

export function toBytes(base64: Base64): Uint8Array {
  const binary = atob(base64);
  const bytes = new Uint8Array(binary.length);
  for (let at = 0; at < binary.length; at++) bytes[at] = binary.charCodeAt(at);
  return bytes;
}

export function fromBytes(bytes: Uint8Array): Base64 {
  let binary = '';
  for (let at = 0; at < bytes.length; at += 0x8000)
    binary += String.fromCharCode(...bytes.subarray(at, at + 0x8000));
  return btoa(binary);
}

/** The plugins keep bytes as base64; the bridge takes ArrayBuffers. */
export function nativeBinary(): Binary {
  const encode = (bytes: Promise<ArrayBuffer>) =>
    bytes.then((buffer) => palace.native.base64Encode(buffer));
  const decode = (bytes: Base64) => palace.native.base64Decode(bytes);
  /** The array's own bytes, which may be part of a larger buffer. */
  const buffer = (bytes: Uint8Array) =>
    bytes.buffer.slice(bytes.byteOffset, bytes.byteOffset + bytes.byteLength) as ArrayBuffer;
  return {
    utf8Encode: (text) => encode(palace.native.utf8Encode(text)),
    utf8Decode: async (bytes) => palace.native.utf8Decode(decode(bytes)),
    randomBytes: (count) => encode(palace.native.randomBytes(count)),
    sha256: async (bytes) => encode(palace.native.sha256(decode(bytes))),
    sha256Sync: (bytes) => new Uint8Array(palace.native.sha256Sync(buffer(bytes))),
    hmacSha256Sync: (key, data) =>
      new Uint8Array(palace.native.hmacSha256Sync(buffer(key), buffer(data))),
    pbkdf2Sha256: async (password, salt, iterations, keyBytes) =>
      encode(palace.native.pbkdf2Sha256(decode(password), decode(salt), iterations, keyBytes)),
    aesGcmEncrypt: async (key, iv, data) =>
      encode(palace.native.aesGcmEncrypt(decode(key), decode(iv), decode(data))),
    aesGcmDecrypt: async (key, iv, data) =>
      encode(palace.native.aesGcmDecrypt(decode(key), decode(iv), decode(data))),
    scrypt: async (password, salt, n, r, p, keyBytes) =>
      encode(palace.native.scrypt(decode(password), decode(salt), n, r, p, keyBytes)),
    chaCha20Poly1305Encrypt: async (key, nonce, data) =>
      encode(palace.native.chaCha20Poly1305Encrypt(decode(key), decode(nonce), decode(data))),
    chaCha20Poly1305Decrypt: async (key, nonce, data) =>
      encode(palace.native.chaCha20Poly1305Decrypt(decode(key), decode(nonce), decode(data))),
    gzip: async (bytes) => encode(palace.native.gzip(decode(bytes))),
    gunzip: async (bytes) => encode(palace.native.gunzip(decode(bytes))),
  };
}
