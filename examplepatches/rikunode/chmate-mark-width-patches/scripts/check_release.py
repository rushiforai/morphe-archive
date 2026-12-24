"""Verify a shipped UI patch bundle. Never fetch or package an Android app."""
import argparse
import hashlib
import io
import json
import sys
import zipfile
from pathlib import Path
from urllib.parse import urlsplit


def check(bundle, expected_hash=None, manifest=None, block_terms=()):
    raw = bundle.read_bytes()
    sha = hashlib.sha256(raw).hexdigest()
    if expected_hash is not None and sha.lower() != expected_hash.lower():
        raise ValueError("bundle digest differs from the expected SHA-256")
    terms = [term.encode(enc) for term in block_terms for enc in ("utf-8", "utf-16-le", "utf-16-be") if term]

    def scan(data):
        if any(term.lower() in data.lower() for term in terms):
            raise ValueError("blocked text found; not suitable for publication")

    with zipfile.ZipFile(io.BytesIO(raw)) as archive:
        if archive.testzip() is not None:
            raise ValueError("broken archive member")
        if not archive.read("classes.dex").startswith(b"dex\n"):
            raise ValueError("missing compiled patch DEX")
        if not archive.read("extensions/markerwidth.mpe").startswith(b"dex\n"):
            raise ValueError("missing runtime helper DEX")
        names = archive.namelist()
        if any(name.startswith(("/", "\\")) or ".." in Path(name).parts or name.lower().endswith((".apk", ".keystore", ".jks", ".p12")) for name in names):
            raise ValueError("unexpected member in release")
        for name in names:
            scan(name.encode("utf-8"))
            if not name.endswith("/"):
                scan(archive.read(name))
    if manifest is not None:
        data = manifest.read_bytes()
        if data.startswith(b"\xef\xbb\xbf"):
            raise ValueError("manifest contains a UTF-8 BOM")
        scan(data)
        info = json.loads(data.decode("utf-8"))
        if not isinstance(info, dict) or not all(isinstance(info.get(k), str) and info[k].strip() for k in ("version", "description", "created_at", "download_url")):
            raise ValueError("incomplete release manifest")
        u = urlsplit(info["download_url"])
        if u.scheme != "https" or not u.hostname or u.username or u.password:
            raise ValueError("download_url must be an absolute HTTPS URL without credentials")
    print(f"{bundle.name}: {len(raw)} bytes; classes.dex present; SHA-256 {sha}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("bundle", type=Path)
    parser.add_argument("--sha256")
    parser.add_argument("--manifest", type=Path)
    parser.add_argument("--local-blocklist", type=Path, help="Private UTF-8 list of strings, kept outside version control; never printed")
    args = parser.parse_args()
    terms = () if args.local_blocklist is None else args.local_blocklist.read_text(encoding="utf-8").splitlines()
    try:
        check(args.bundle, args.sha256, args.manifest, terms)
    except (OSError, KeyError, ValueError, zipfile.BadZipFile) as error:
        sys.exit(str(error))


if __name__ == "__main__":
    main()
