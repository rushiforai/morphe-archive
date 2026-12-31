// SPDX-License-Identifier: GPL-3.0-only
// Verify Morphe's embedded Ed25519 signature using Node's built-in crypto.
import { createHash, createPublicKey, verify } from 'node:crypto'
import { readFileSync } from 'node:fs'
import assert from 'node:assert/strict'

const bundle = readFileSync(process.argv[2])
const key = readFileSync('morphe-signing.pub', 'utf8').trim()
assert.match(key, /^[A-Za-z0-9+/]{43}=$/)
const tag = Buffer.from('MorpheSig1 ')
const start = bundle.lastIndexOf(tag)
assert.ok(start >= 22, 'Missing bundle signature')
assert.equal(bundle.readUInt32LE(start - 22), 0x06054b50)
assert.equal(bundle.readUInt16LE(start - 2), bundle.length - start)
const fields = bundle.subarray(start).toString('utf8').split(' ')
assert.equal(fields.length, 3)
assert.equal(fields[1], key, 'Unexpected bundle signer')
const signature = Buffer.from(fields[2], 'base64')
assert.equal(signature.length, 64)
assert.equal(signature.toString('base64'), fields[2])
const publicKey = createPublicKey({
  key: { kty: 'OKP', crv: 'Ed25519', x: Buffer.from(key, 'base64').toString('base64url') },
  format: 'jwk'
})
// The original ZIP had an empty comment.
const hash = createHash('sha256').update(bundle.subarray(0, start - 2)).update(Buffer.alloc(2)).digest()
assert.ok(verify(null, Buffer.concat([Buffer.from('MorpheSig1'), hash]), publicKey, signature),
          'Invalid Morphe signature')
if (process.argv[3]) {
  const feed = JSON.parse(readFileSync(process.argv[3], 'utf8'))
  assert.equal(feed.public_key, key, 'Feed key must match the bundle signer')
}
console.log('Verified MorpheSig1 signature and expected signer')
