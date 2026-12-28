"""Read the canonical digest for current/future emittable MPPs, not a generic Gradle output."""
import json
import re
import sys
from pathlib import Path
from canary import digest, require, version


def pin(revision, name):
    v = version(name)
    match = re.fullmatch(r'(\d+)\.(\d+)\.(\d+)-(?:dev|rc)\.\d+', v)
    if not match or tuple(map(int, match.groups())) < (2, 6, 5): return ''
    # Accept a new generator only when it supplies an unambiguous canonical pin.
    pins = set()
    jsonlock = revision/'candidate.json'
    if jsonlock.is_file():
        pins.add(digest(json.loads(jsonlock.read_text())['mpp']))
    textlock = revision/'candidate.sha256'
    if textlock.is_file():
        rows = [x.split() for x in textlock.read_text().splitlines() if x.strip()]
        require(len(rows) == 1 and len(rows[0]) in (1,2), 'ambiguous candidate.sha256')
        pins.add(digest(rows[0][0]))
    require(len(pins) == 1, f'missing or conflicting canonical MPP digest for {name}')
    return pins.pop()


if __name__ == '__main__':
    name = sys.argv[1]
    version(name)
    print(pin(Path('porting/revisions')/('v'+name), name))
