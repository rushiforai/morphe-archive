#!/usr/bin/env python3
"""Official MorpheSig1 Ed25519 bundle signer and verifier (zero external deps, uses Node.js crypto)."""
import argparse
import base64
import hashlib
import os
import struct
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

EOCD_SIG = b"PK\x05\x06"
DOMAIN = b"MorpheSig1"
DEFAULT_LOCAL_KEY = Path.home() / ".fifix-signing" / "fifix-signing.key"
ROOT = Path(__file__).resolve().parents[1]
DEFAULT_PUB = ROOT / "morphe-signing.pub"

_NODE_CRYPTO_SCRIPT = r"""
const crypto = require('node:crypto');
const PKCS8_PREFIX = Buffer.from('302e020100300506032b657004220420', 'hex');
const SPKI_PREFIX  = Buffer.from('302a300506032b6570032100', 'hex');

const input = JSON.parse(require('node:fs').readFileSync(0, 'utf8'));
const cmd = input.cmd;

if (cmd === 'keygen') {
    const { publicKey, privateKey } = crypto.generateKeyPairSync('ed25519');
    const privDer = privateKey.export({ format: 'der', type: 'pkcs8' });
    const pubDer = publicKey.export({ format: 'der', type: 'spki' });
    const privRaw = privDer.subarray(privDer.length - 32);
    const pubRaw = pubDer.subarray(pubDer.length - 32);
    process.stdout.write(JSON.stringify({
        priv: privRaw.toString('base64'),
        pub: pubRaw.toString('base64'),
    }));
} else if (cmd === 'pub_from_priv') {
    const privRaw = Buffer.from(input.priv, 'base64');
    if (privRaw.length !== 32) throw new Error('Expected 32-byte raw Ed25519 private key');
    const privKey = crypto.createPrivateKey({
        key: Buffer.concat([PKCS8_PREFIX, privRaw]),
        format: 'der',
        type: 'pkcs8',
    });
    const pubDer = crypto.createPublicKey(privKey).export({ format: 'der', type: 'spki' });
    const pubRaw = pubDer.subarray(pubDer.length - 32);
    process.stdout.write(JSON.stringify({ pub: pubRaw.toString('base64') }));
} else if (cmd === 'sign') {
    const privRaw = Buffer.from(input.priv, 'base64');
    if (privRaw.length !== 32) throw new Error('Expected 32-byte raw Ed25519 private key');
    const msg = Buffer.from(input.msg, 'base64');
    const privKey = crypto.createPrivateKey({
        key: Buffer.concat([PKCS8_PREFIX, privRaw]),
        format: 'der',
        type: 'pkcs8',
    });
    const pubDer = crypto.createPublicKey(privKey).export({ format: 'der', type: 'spki' });
    const pubRaw = pubDer.subarray(pubDer.length - 32);
    const sig = crypto.sign(null, msg, privKey);
    process.stdout.write(JSON.stringify({
        pub: pubRaw.toString('base64'),
        sig: sig.toString('base64'),
    }));
} else if (cmd === 'verify') {
    const pubRaw = Buffer.from(input.pub, 'base64');
    if (pubRaw.length !== 32) throw new Error('Expected 32-byte raw Ed25519 public key');
    const msg = Buffer.from(input.msg, 'base64');
    const sig = Buffer.from(input.sig, 'base64');
    const pubKey = crypto.createPublicKey({
        key: Buffer.concat([SPKI_PREFIX, pubRaw]),
        format: 'der',
        type: 'spki',
    });
    const ok = crypto.verify(null, msg, pubKey, sig);
    process.stdout.write(JSON.stringify({ ok }));
} else {
    throw new Error('Unknown command: ' + cmd);
}
"""


def _node_crypto(payload: dict) -> dict:
    import json
    proc = subprocess.run(
        ["node", "-e", _NODE_CRYPTO_SCRIPT],
        input=json.dumps(payload),
        capture_output=True,
        text=True,
        check=True,
    )
    return json.loads(proc.stdout)


def fingerprint_from_pub_b64(pub_b64: str) -> str:
    raw = base64.b64decode(pub_b64.strip())
    if len(raw) != 32:
        raise ValueError(f"Expected 32-byte Ed25519 public key, got {len(raw)}")
    digest = hashlib.sha256(raw).digest()[:8].hex()
    return " ".join(digest[i:i + 4] for i in range(0, 16, 4))


def _find_eocd(data: bytes) -> tuple[int, int]:
    """Return (eocd_offset, comment_length) for a valid ZIP file."""
    min_start = max(0, len(data) - 22 - 0xFFFF)
    pos = data.rfind(EOCD_SIG, min_start)
    while pos != -1:
        if pos + 22 <= len(data):
            comment_len = struct.unpack_from("<H", data, pos + 20)[0]
            if pos + 22 + comment_len == len(data):
                return pos, comment_len
        pos = data.rfind(EOCD_SIG, min_start, pos)
    raise ValueError("Invalid ZIP archive: End of Central Directory record not found")


def resolve_private_key(explicit_path: str | None = None) -> str | None:
    """Resolve Base64 raw 32-byte Ed25519 private key without ever logging it."""
    env_key = os.environ.get("MORPHE_SIGNING_KEY", "").strip()
    if env_key:
        return env_key
    candidates = []
    if explicit_path:
        candidates.append(Path(explicit_path))
    # signing/fifix-signing.key is where the repository keeps the key it publishes the public half of (it is
    # gitignored, see signing/README.md). It was accepted by the build's own message but never looked up, so a
    # restored checkout failed with "Bundle is unsigned" while the key sat right there.
    candidates.extend([ROOT / "morphe-signing.key", ROOT / "signing" / "fifix-signing.key", DEFAULT_LOCAL_KEY])
    for candidate in candidates:
        if candidate.is_file():
            val = candidate.read_text(encoding="utf-8").strip()
            if val:
                return val
    return None


def sign_mpp(mpp_path: Path, priv_b64: str, expected_pub_b64: str | None = None) -> tuple[str, str]:
    """Sign an .mpp ZIP archive in place with MorpheSig1 ZIP comment."""
    data = mpp_path.read_bytes()
    eocd, comment_len = _find_eocd(data)
    if comment_len != 0:
        # Strip any prior comment so re-signing is deterministic on the canonical unsigned archive.
        unsigned = data[:eocd + 20] + b"\x00\x00"
    else:
        unsigned = data

    sha256_bytes = hashlib.sha256(unsigned).digest()
    message = DOMAIN + sha256_bytes
    res = _node_crypto({
        "cmd": "sign",
        "priv": priv_b64.strip(),
        "msg": base64.b64encode(message).decode("ascii"),
    })
    pub_b64 = res["pub"]
    sig_b64 = res["sig"]

    if expected_pub_b64 and pub_b64 != expected_pub_b64.strip():
        raise ValueError("Signing private key does not match morphe-signing.pub!")

    comment = f"MorpheSig1 {pub_b64} {sig_b64}".encode("ascii")
    if len(comment) > 0xFFFF:
        raise ValueError("Signature comment exceeds ZIP comment limit")

    signed = unsigned[:-2] + struct.pack("<H", len(comment)) + comment
    mpp_path.write_bytes(signed)
    # Immediately self-verify the written file.
    verify_mpp(mpp_path, expected_pub_b64=pub_b64)
    return pub_b64, fingerprint_from_pub_b64(pub_b64)


def verify_mpp(mpp_path: Path, expected_pub_b64: str | None = None) -> tuple[str, str]:
    """Verify a MorpheSig1-signed .mpp ZIP archive. Returns (pub_b64, fingerprint)."""
    data = mpp_path.read_bytes()
    eocd, comment_len = _find_eocd(data)
    if comment_len == 0:
        raise ValueError(f"{mpp_path.name} is not signed (empty ZIP comment)")
    comment = data[eocd + 22:].decode("ascii")
    parts = comment.split(" ")
    if len(parts) != 3 or parts[0] != "MorpheSig1":
        raise ValueError(f"{mpp_path.name} has invalid signature comment header")
    _, pub_b64, sig_b64 = parts

    if expected_pub_b64 and pub_b64 != expected_pub_b64.strip():
        raise ValueError(f"{mpp_path.name} public key mismatch against expected key")

    unsigned = data[:eocd + 20] + b"\x00\x00"
    sha256_bytes = hashlib.sha256(unsigned).digest()
    message = DOMAIN + sha256_bytes
    res = _node_crypto({
        "cmd": "verify",
        "pub": pub_b64,
        "msg": base64.b64encode(message).decode("ascii"),
        "sig": sig_b64,
    })
    if not res.get("ok"):
        raise ValueError(f"{mpp_path.name} Ed25519 signature verification FAILED")
    return pub_b64, fingerprint_from_pub_b64(pub_b64)


def self_test():
    """Verify exact compatibility against Morphe PatchBundleSignatureTest.kt test vector."""
    test_priv = base64.b64encode(bytes(range(32))).decode("ascii")
    pub_b64 = _node_crypto({"cmd": "pub_from_priv", "priv": test_priv})["pub"]
    fp = fingerprint_from_pub_b64(pub_b64)
    expected_fp = "5647 5aa7 5463 474c"
    if fp != expected_fp:
        raise SystemExit(f"MorpheSig1 test vector FAILED: got {fp!r}, expected {expected_fp!r}")

    with tempfile.TemporaryDirectory() as tmp:
        sample = Path(tmp) / "sample.mpp"
        with zipfile.ZipFile(sample, "w", zipfile.ZIP_DEFLATED) as zf:
            zf.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\r\n")
            zf.writestr("classes.dex", b"dex\n039\x00" + b"\x00" * 32)
        sign_mpp(sample, test_priv, expected_pub_b64=pub_b64)
        v_pub, v_fp = verify_mpp(sample, expected_pub_b64=pub_b64)
        assert v_pub == pub_b64 and v_fp == expected_fp
        # Verify ZipFile still opens cleanly after signing
        with zipfile.ZipFile(sample, "r") as zf:
            assert zf.comment.startswith(b"MorpheSig1 ")
            assert "classes.dex" in zf.namelist()
        # Verify tamper detection
        tampered = bytearray(sample.read_bytes())
        tampered[10] ^= 0xFF
        sample.write_bytes(bytes(tampered))
        try:
            verify_mpp(sample, expected_pub_b64=pub_b64)
            raise SystemExit("Tamper detection FAILED: modified archive passed verification!")
        except ValueError:
            pass
    print(f"MorpheSig1 self-test PASS (vector fingerprint: {fp})")


def keygen(pub_path: Path, key_path: Path, force: bool = False):
    if not force and (pub_path.exists() or key_path.exists()):
        raise SystemExit(f"Key file already exists ({pub_path} or {key_path}); pass --force to overwrite.")
    res = _node_crypto({"cmd": "keygen"})
    key_path.parent.mkdir(parents=True, exist_ok=True)
    key_path.write_text(res["priv"] + "\n", encoding="utf-8")
    try:
        os.chmod(key_path, 0o600)
    except OSError:
        pass
    pub_path.parent.mkdir(parents=True, exist_ok=True)
    pub_path.write_text(res["pub"] + "\n", encoding="utf-8")
    fp = fingerprint_from_pub_b64(res["pub"])
    print(f"Generated MorpheSig1 Ed25519 keypair.")
    print(f"Public key written to: {pub_path}")
    print(f"Private key saved outside repo to: {key_path}")
    print(f"Public key fingerprint: {fp}")


def main():
    parser = argparse.ArgumentParser(description="MorpheSig1 Ed25519 bundle signer and verifier")
    parser.add_argument("--self-test", action="store_true", help="Run Morphe official test vector self-test")
    parser.add_argument("--keygen", action="store_true", help="Generate a new Ed25519 signing keypair")
    parser.add_argument("--force", action="store_true", help="Allow overwriting existing keys with --keygen")
    parser.add_argument("--sign", type=Path, help="Sign an .mpp bundle in place")
    parser.add_argument("--verify", type=Path, help="Verify a signed .mpp bundle")
    parser.add_argument("--key", type=str, default=None, help="Path to private key file (default: MORPHE_SIGNING_KEY env or ~/.fifix-signing/fifix-signing.key)")
    parser.add_argument("--pub", type=Path, default=DEFAULT_PUB, help="Path to public key file (default: morphe-signing.pub)")
    args = parser.parse_args()

    if args.self_test:
        self_test()
    elif args.keygen:
        key_out = Path(args.key) if args.key else DEFAULT_LOCAL_KEY
        keygen(args.pub, key_out, force=args.force)
    elif args.sign:
        priv = resolve_private_key(args.key)
        if not priv:
            raise SystemExit("No signing key found (set MORPHE_SIGNING_KEY or provide --key)")
        expected_pub = args.pub.read_text(encoding="utf-8").strip() if args.pub.is_file() else None
        _, fp = sign_mpp(args.sign, priv, expected_pub_b64=expected_pub)
        print(f"Signed {args.sign.name} with MorpheSig1 (fingerprint: {fp})")
    elif args.verify:
        expected_pub = args.pub.read_text(encoding="utf-8").strip() if args.pub.is_file() else None
        _, fp = verify_mpp(args.verify, expected_pub_b64=expected_pub)
        print(f"Verified {args.verify.name} MorpheSig1 signature (fingerprint: {fp})")
    else:
        parser.print_help()
        sys.exit(1)


if __name__ == "__main__":
    main()
