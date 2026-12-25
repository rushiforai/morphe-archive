"""Populate the historical live compiler cache without changing either lock."""
import concurrent.futures
import hashlib
import json
from pathlib import Path
import subprocess
import sys
from tempfile import TemporaryDirectory

from fetch_ci_test_jar import MIRRORS


def fetch(entry):
    path, url, digest = entry
    if path.is_file() and hashlib.sha256(path.read_bytes()).hexdigest() == digest:
        return
    path.parent.mkdir(parents=True, exist_ok=True)
    with TemporaryDirectory(dir=path.parent) as tmp:
        part = Path(tmp) / "download"
        for base in reversed(MIRRORS):
            result = subprocess.run(["curl", "--proto", "=https", "--proto-redir", "=https",
                                     "-fsSL", "--max-time", "180", "--retry", "1",
                                     base + url.removeprefix(MIRRORS[0]), "-o", str(part)], check=False)
            if result.returncode == 0 and hashlib.sha256(part.read_bytes()).hexdigest() == digest:
                part.replace(path)
                return
    raise RuntimeError(f"No verified download for {path.name}")


if __name__ == "__main__":
    root = Path(sys.argv[1])
    entries = []
    for lock in ("tool", "media"):
        for item in json.loads((root / f"{lock}-dependencies.lock.json").read_text()):
            if item["url"].startswith(MIRRORS[0]):
                name = item["path"] if lock == "tool" else "deps/{artifact}-{version}.{type}".format(**item)
                path = (root / name).resolve()
                if not path.is_relative_to(root.resolve()):
                    raise ValueError(name)
                entries.append((path, item["url"], item["sha256"]))
    with concurrent.futures.ThreadPoolExecutor(max_workers=3) as pool:
        list(pool.map(fetch, entries))
