"""Fetch the exact six comparison modules from Google Maven and check their digests."""
from concurrent.futures import ThreadPoolExecutor
from hashlib import sha256
from pathlib import Path
import re
import sys
from urllib.request import urlopen

directory = Path(sys.argv[1])
directory.mkdir(parents=True, exist_ok=True)
sha_file = Path(__file__).with_name("official-inputs.sha256")


def fetch(line):
    digest, path = line.split()
    filename = Path(path).name
    artifact, version = re.fullmatch(r"(play-services-[a-z-]+)-(\d+\.\d+\.\d+)\.(?:aar|pom)",
                                     filename).groups()
    destination = directory / filename
    if destination.is_file():
        data = destination.read_bytes()
    else:
        url = f"https://dl.google.com/dl/android/maven2/com/google/android/gms/{artifact}/{version}/{filename}"
        with urlopen(url, timeout=35) as response:
            data = response.read()
    if sha256(data).hexdigest() != digest:
        raise ValueError(f"Digest mismatch: {filename}")
    if not destination.exists():
        destination.write_bytes(data)
    print(f"Verified {filename}")


with ThreadPoolExecutor(max_workers=6) as pool:
    list(pool.map(fetch, sha_file.read_text().splitlines()))
