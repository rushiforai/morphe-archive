"""Keeps blitzer.txt in step with v1rtu0s/morphe-googlemaps-blitzer (argument: its MobileSpeedCameras.java).

The address and the two headers are taken over as they are, if they still look like Blitzer.de's. The way
that project reads the answer cannot be copied automatically: only its fingerprint is kept, and "format
changed" is printed when it moves, so that someone looks at BlitzerLive.parse(). Any doubt: no change.
"""
import hashlib, pathlib, re, sys

FILE = pathlib.Path(__file__).parent / "blitzer.txt"
HOST = r"https://(?:[a-z0-9-]+\.)*(?:blitzer\.de|atudo\.net|atudo\.de)/[\w./-]*"
VALID = {"api": HOST, "agent": r"[\w .;:/(),+-]{10,250}", "referer": HOST, "format": r"[0-9a-f]{12}"}


def read():
    return dict(line.split("=", 1) for line in FILE.read_text().splitlines() if "=" in line and line[0] != "#")


def extract(java):
    def one(pattern):
        m = re.search(pattern, java, re.S)
        return m.group(1) if m else ""

    def body(name):
        return re.sub(r"//[^\n]*|\s+", "", one(r"\n    (?:private )?static \w+ " + name + r"\((.*?)\n    }"))

    readers = body("parseAtudoResponse"), body("buildMobileTypeQuery")
    return {
        "api": one(r'BLITZER_BASE = "([^"]*)"') + one(r'BLITZER_BASE \+ "([^"?]*)\?type="'),
        "agent": one(r'\bUSER_AGENT =\s*"([^"]*)";'),
        "referer": one(r'\bREFERER = "([^"]*)"'),
        "format": hashlib.sha1("".join(readers).encode()).hexdigest()[:12] if all(readers) else "",
    }


if __name__ == "__main__":
    try:
        new = extract(pathlib.Path(sys.argv[1]).read_text(encoding="utf-8"))
    except OSError:
        sys.exit("blitzer: other repo not readable, keeping blitzer.txt")
    bad = [k for k, v in new.items() if not re.fullmatch(VALID[k], v)]
    if bad:
        sys.exit("blitzer: not recognised in the other repo: " + ", ".join(bad) + "; keeping blitzer.txt")
    old = read() if FILE.exists() else {}
    if new == old:
        print("blitzer: up to date")
    else:
        FILE.write_text("# Written by blitzer.py from github.com/v1rtu0s/morphe-googlemaps-blitzer\n"
                        + "".join(f"{k}={v}\n" for k, v in new.items()))
        print("blitzer: updated " + ", ".join(k for k in new if new[k] != old.get(k)))
        if old and new["format"] != old.get("format"):
            print("format changed")
