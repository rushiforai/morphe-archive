#!/usr/bin/env python3
"""MorpheSig1 ZIP comment signing, compatible with Morphe Patcher.
Uses OpenSSL 3 Ed25519; no package download and no private key in argv.
Protocol reference: https://github.com/MorpheApp/morphe-patcher/blob/main/src/main/kotlin/app/morphe/patcher/patch/PatchBundleSignature.kt
"""
import argparse
import base64
import hashlib
import json
import os
from pathlib import Path
import struct
import subprocess
import tempfile
import zipfile

MAGIC = b"MorpheSig1"
PRIVATE_PREFIX = bytes.fromhex("302e020100300506032b657004220420")
PUBLIC_PREFIX = bytes.fromhex("302a300506032b6570032100")


def b64(data):
    return base64.b64encode(data).decode("ascii")


def decode(value, length):
    data = base64.b64decode(value, validate=True)
    if len(data) != length:
        raise ValueError("Invalid Ed25519 material length")
    return data


def comment_start(data):
    # Same EOCD search as Morphe Patcher; reject trailing garbage.
    for i in range(len(data)-22, max(-1, len(data)-22-65535-1), -1):
        if data[i:i+4] == b"PK\x05\x06" and i+22+struct.unpack_from("<H",data,i+20)[0] == len(data):
            return i+22
    raise ValueError("Not a complete ZIP archive")


def message(data, start):
    return MAGIC + hashlib.sha256(data[:start-2]+b"\0\0").digest()


def openssl(*args):
    return subprocess.run(["openssl", *map(str,args)], check=True,
                          stdout=subprocess.PIPE, stderr=subprocess.PIPE).stdout


def verify(path, expected=None):
    data = path.read_bytes()
    offset = comment_start(data)
    parts = data[offset:].split(b" ")
    if len(parts) != 3 or parts[0] != MAGIC:
        raise ValueError("MPP does not have a MorpheSig1 signature")
    key, sig = decode(parts[1],32), decode(parts[2],64)
    public = b64(key)
    if expected and public != expected:
        raise ValueError("MPP signer does not match pinned public key")
    with tempfile.TemporaryDirectory() as directory:
        d = Path(directory)
        (d/"public.der").write_bytes(PUBLIC_PREFIX+key)
        (d/"message").write_bytes(message(data,offset))
        (d/"signature").write_bytes(sig)
        openssl("pkeyutl","-verify","-rawin","-pubin","-keyform","DER",
                "-inkey",d/"public.der","-in",d/"message","-sigfile",d/"signature")
    with zipfile.ZipFile(path) as z:
        if z.testzip() is not None:
            raise ValueError("MPP ZIP CRC mismatch")
    return public


def sign(path, seed, pinned):
    data = path.read_bytes()
    offset = comment_start(data)
    if offset != len(data):
        raise ValueError("MPP already has a ZIP comment; refusing to overwrite")
    with tempfile.TemporaryDirectory() as directory:
        d = Path(directory)
        key_file = d/"private.der"
        fd = os.open(key_file, os.O_WRONLY|os.O_CREAT|os.O_EXCL, 0o600)
        with os.fdopen(fd,"wb") as key:
            key.write(PRIVATE_PREFIX+seed)
        der = openssl("pkey","-inform","DER","-in",key_file,"-pubout","-outform","DER")
        if not der.startswith(PUBLIC_PREFIX) or len(der) != len(PUBLIC_PREFIX)+32:
            raise ValueError("Unexpected Ed25519 public key format")
        public = b64(der[len(PUBLIC_PREFIX):])
        if any(key != public for key in pinned):
            raise ValueError("Signing key differs from a published channel key; restore the original secret")
        (d/"message").write_bytes(message(data,offset))
        openssl("pkeyutl","-sign","-rawin","-keyform","DER","-inkey",key_file,
                "-in",d/"message","-out",d/"signature")
        sig = (d/"signature").read_bytes()
        if len(sig) != 64:
            raise ValueError("Unexpected signature size")
    comment = MAGIC+b" "+public.encode()+b" "+b64(sig).encode()
    signed = data[:-2]+struct.pack("<H",len(comment))+comment
    temp = path.with_name(path.name+".signing")
    try:
        temp.write_bytes(signed)
        verify(temp,public)
        temp.replace(path)
    finally:
        temp.unlink(missing_ok=True)
    return public


def selftest():
    # RFC 8032 public test vector only; NEVER use this seed for real releases.
    seed = bytes.fromhex("9d61b19deffd5a60ba844af492ec2cc44449c5697b326919703bac031cae7f60")
    expected = b64(bytes.fromhex("d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a"))
    with tempfile.TemporaryDirectory() as directory:
        p = Path(directory)/"test.mpp"
        with zipfile.ZipFile(p,"w") as z:
            z.writestr("classes.dex",b"test")
        original = p.read_bytes()
        assert sign(p,seed,[expected]) == expected
        assert verify(p,expected) == expected
        signed = p.read_bytes()
        assert signed[:len(original)-2] == original[:-2]
        changed = bytearray(signed)
        changed[30] ^= 1
        p.write_bytes(changed)
        try:
            verify(p,expected)
        except (ValueError,subprocess.CalledProcessError):
            pass
        else:
            raise AssertionError("Tampered MPP accepted")
    print("MorpheSig1 signing and tamper rejection self-test passed")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("mode",choices=["sign","verify","selftest"])
    parser.add_argument("mpp",type=Path,nargs="?")
    parser.add_argument("--key-out",type=Path)
    parser.add_argument("--pin-manifest",type=Path,action="append",default=[])
    parser.add_argument("--expected")
    args = parser.parse_args()
    if args.mode == "selftest":
        selftest()
        return
    if args.mpp is None:
        parser.error("MPP is required")
    if args.mode == "verify":
        public = verify(args.mpp,args.expected)
    else:
        raw = os.environ.pop("MORPHE_SIGNING_KEY","").strip()
        if not raw:
            raise SystemExit("Missing MORPHE_SIGNING_KEY Actions secret; no release will be published")
        pinned = [json.loads(p.read_text())["public_key"] for p in args.pin_manifest
                  if p.exists() and json.loads(p.read_text()).get("public_key")]
        public = sign(args.mpp,decode(raw,32),pinned)
    if args.key_out:
        args.key_out.write_text(public+"\n")
    print("Signer fingerprint:", " ".join(hashlib.sha256(decode(public,32)).hexdigest()[:16][i:i+4] for i in range(0,16,4)))


if __name__ == "__main__":
    main()
