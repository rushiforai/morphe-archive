#!/usr/bin/env node
/*
 * Signs a Morphe patch bundle (.mpp) the same way the Morphe Gradle plugin does:
 * an Ed25519 signature in the zip archive comment, "MorpheSig1 <publicKey> <signature>".
 * The signature covers "MorpheSig1" + SHA-256 of the archive with the EOCD comment
 * length field zeroed (i.e. the bundle as it was before signing).
 *
 * Usage: node scripts/sign-bundle.mpp.js <bundle.mpp> [private-key-file]
 * Private key file defaults to morphe-signing.key (Base64 raw Ed25519 seed, gitignored).
 * Prints the Base64 public key to put in patches-bundle.json.
 */
'use strict';
const fs = require('fs');
const crypto = require('crypto');

const MAGIC = 'MorpheSig1';

const [, , bundlePath, keyPath = 'morphe-signing.key'] = process.argv;
if (!bundlePath) {
  console.error('Usage: node scripts/sign-bundle.mpp.js <bundle.mpp> [private-key-file]');
  process.exit(1);
}

const seedB64 = fs.readFileSync(keyPath, 'utf8').trim();
const seed = Buffer.from(seedB64, 'base64');
if (seed.length !== 32) {
  console.error(`${keyPath}: expected a 32-byte Base64 Ed25519 seed`);
  process.exit(1);
}
const pkcs8 = Buffer.concat([Buffer.from('302e020100300506032b657004220420', 'hex'), seed]);
const privateKey = crypto.createPrivateKey({ key: pkcs8, format: 'der', type: 'pkcs8' });
const publicKeyB64 = crypto
  .createPublicKey(privateKey)
  .export({ format: 'der', type: 'spki' })
  .slice(12)
  .toString('base64');

// Locate the EOCD comment offset, mirroring PatchBundleSignature.commentOffset
function commentOffset(buf) {
  const EOCD_SIG = 0x06054b50;
  const EOCD_SIZE = 22;
  const MAX_COMMENT = 0xffff;
  if (buf.length < EOCD_SIZE) return null;
  const tailSize = Math.min(buf.length, EOCD_SIZE + MAX_COMMENT);
  const tail = buf.subarray(buf.length - tailSize);
  const u16 = (b, i) => b[i] | (b[i + 1] << 8);
  const u32 = (b, i) => (b[i] | (b[i + 1] << 8) | (b[i + 2] << 16) | (b[i + 3] << 24)) >>> 0;
  for (let start = tailSize - EOCD_SIZE; start >= 0; start--) {
    if (u32(tail, start) === EOCD_SIG && u16(tail, start + EOCD_SIZE - 2) === tailSize - start - EOCD_SIZE) {
      return buf.length - tailSize + start + EOCD_SIZE;
    }
  }
  return null;
}

const buf = fs.readFileSync(bundlePath);
const offset = commentOffset(buf);
if (offset === null || offset !== buf.length) {
  console.error(`${bundlePath} is already signed or not a zip archive`);
  process.exit(1);
}

// Digest of the archive as it was before signing: everything up to the 2-byte
// comment length field, with that field zeroed.
const digest = crypto.createHash('sha256').update(buf.subarray(0, offset - 2)).update(Buffer.alloc(2)).digest();
const signature = crypto.sign(null, Buffer.concat([Buffer.from(MAGIC, 'ascii'), digest]), privateKey);

const comment = `${MAGIC} ${publicKeyB64} ${signature.toString('base64')}`.replace(/./gs, (c) => c); // ascii-safe
const commentBuf = Buffer.from(comment, 'ascii');
if (commentBuf.length > MAX_COMMENT_LEN(buf)) {
  console.error('comment too large');
  process.exit(1);
}

const out = Buffer.from(buf);
out.writeUInt16LE(commentBuf.length, offset - 2);
fs.writeFileSync(bundlePath, Buffer.concat([out, commentBuf]));
console.log(publicKeyB64);

function MAX_COMMENT_LEN() {
  return 0xffff;
}
