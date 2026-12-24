"""Generate a BOM-free Morphe source manifest only for an already verified HTTPS asset."""
import argparse
import datetime as dt
import hashlib
import json
import sys
from pathlib import Path
from urllib.parse import urlsplit
from urllib.request import HTTPRedirectHandler, Request, build_opener

from check_release import check


class TlsOnly(HTTPRedirectHandler):
    def redirect_request(self, request, fp, code, message, headers, newurl):
        if urlsplit(newurl).scheme != "https":
            raise ValueError("insecure asset redirect")
        return super().redirect_request(request, fp, code, message, headers, newurl)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("bundle", type=Path)
    ap.add_argument("destination", type=Path)
    ap.add_argument("--url", required=True, help="Public HTTPS asset URL the Manager can download directly")
    ap.add_argument("--created-at", required=True, help="Actual release timestamp, ISO 8601 with time zone")
    ap.add_argument("--version", required=True)
    ap.add_argument("--local-blocklist", type=Path)
    args = ap.parse_args()
    if args.destination.exists():
        sys.exit("destination exists; review before replacing")
    u = urlsplit(args.url)
    if u.scheme != "https" or not u.hostname or u.username or u.password or u.query or u.fragment:
        sys.exit("expected a fixed credential-free HTTPS artifact URL without query or fragment")
    when = dt.datetime.fromisoformat(args.created_at.replace("Z", "+00:00"))
    if when.tzinfo is None or not args.version.strip():
        sys.exit("release time needs a time zone, and version may not be empty")
    blocked = [] if args.local_blocklist is None else args.local_blocklist.read_text(encoding="utf-8").splitlines()
    expected = args.bundle.read_bytes()
    info = {"version": args.version, "description": "書き込み・返信マークの帯を太くする",
            "created_at": when.astimezone(dt.timezone.utc).isoformat().replace("+00:00", "Z"), "download_url": args.url}
    content = (json.dumps(info, ensure_ascii=False, indent=2) + "\n").encode("utf-8")
    if any(w.casefold() in content.decode("utf-8").casefold() for w in blocked if w):
        sys.exit("manifest matched the private exclusion list")
    check(args.bundle, block_terms=blocked)
    req = Request(args.url, headers={"Accept": "application/json", "User-Agent": "Morphe-compatible release check"})
    with build_opener(TlsOnly()).open(req, timeout=20) as f:
        received = f.read(len(expected) + 1)
    if received != expected:
        sys.exit("the public response was not the identical bundle; manifest not written")
    with args.destination.open("xb") as f:
        f.write(content)
    check(args.bundle, hashlib.sha256(expected).hexdigest(), args.destination, blocked)


if __name__ == "__main__":
    main()
