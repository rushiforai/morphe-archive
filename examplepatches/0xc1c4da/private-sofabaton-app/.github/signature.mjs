import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { mkdtempSync, readFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

// Sign the final, already Morphe-signed bytes. Never use the runner's keyring.
export function detachedSignature(file, { sign = false, fingerprint = process.env.GPG_FINGERPRINT,
  publicKey = 'release-signing.asc' } = {}) {
  assert.match(fingerprint, /^[A-F0-9]{40}$/i, 'expected primary OpenPGP fingerprint');
  const home = mkdtempSync(join(tmpdir(), 'morphe-gpg-'));
  const env = { GNUPGHOME: home, PATH: process.env.PATH };
  const gpg = (args, input) => execFileSync('gpg', ['--no-options', '--batch', '--no-tty',
    '--no-auto-key-retrieve', '--no-auto-key-import', ...args],
    { env, input, stdio: ['pipe', 'ignore', 'pipe'] });
  try {
    const certificate = readFileSync(publicKey, 'utf8');
    assert(certificate.startsWith('-----BEGIN PGP PUBLIC KEY BLOCK-----'));
    gpg(['--import'], certificate);
    if (sign) {
      const { GPG_PRIVATE_KEY: secret, GPG_PASSPHRASE: passphrase } = process.env;
      assert(secret && passphrase, 'missing protected GPG secrets');
      gpg(['--import'], secret);
      gpg(['--pinentry-mode', 'loopback', '--passphrase-fd', '0', '--local-user', fingerprint,
        '--armor', '--detach-sign', '--output', `${file}.asc`, file], `${passphrase}\n`);
    } else {
      gpg(['--assert-signer', fingerprint, '--verify', `${file}.asc`, file]);
    }
  } finally {
    try {
      execFileSync('gpgconf', ['--kill', 'gpg-agent'], { env, stdio: 'ignore' });
    } finally {
      rmSync(home, { recursive: true, force: true });
    }
  }
  // Check against the published certificate alone, without the private key's keyring.
  if (sign) detachedSignature(file, { publicKey, fingerprint });
}

if (import.meta.main) {
  const [, , operation, file] = process.argv;
  assert(process.argv.length === 4 && ['sign', 'verify'].includes(operation),
    'usage: node .github/signature.mjs sign|verify <bundle.mpp>');
  detachedSignature(file, { sign: operation === 'sign' });
}
