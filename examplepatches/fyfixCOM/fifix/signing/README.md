# Signing key (private, local only)

`fifix-signing.key` is the Ed25519 private key behind `../morphe-signing.pub`
(fingerprint **9883 30ac d9ef 7cf8**). `scripts/build.py` signs every bundle with it through
`MORPHE_SIGNING_KEY`, and Morphe Manager only updates a bundle whose signature matches the public
key it trusted the first time.

* **Never commit this file or its contents.** `signing/` is in `.gitignore`; keep it that way.
* It lived at `~/.fifix-signing/fifix-signing.key` before, but a sandbox reset deletes the home
  directory and that is exactly how a release ended up unsigned next to a signed public key. The
  copy here survives a reset because the workspace does.
* Moving it to a fresh machine: copy this file to `~/.fifix-signing/fifix-signing.key` (or export
  `MORPHE_SIGNING_KEY="$(cat signing/fifix-signing.key)"`), then `python3 scripts/build.py` prints
  `Signature: MorpheSig1 verified (fingerprint: 9883 30ac d9ef 7cf8)`. If it prints `unsigned`,
  stop: the bundle would break every phone that already trusted the key.
* One key, forever. Replacing it means every user sees "Percayai kunci baru?" once.
