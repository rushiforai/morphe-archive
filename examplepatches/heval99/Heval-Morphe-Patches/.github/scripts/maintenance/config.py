"""The one source map (config.json): which developer channel, download link or exclusion belongs to which app."""
import json
import re
from pathlib import Path

PATH = Path(__file__).resolve().parent / "config.json"
OLDER_NAMES = {"packages": "github", "ignored_packages": "excluded"}  # accepted in an older map
OBJECTS = ("github", "excluded", "direct_links", "play_country")


def load(path=None):
    """The checked map. Raises ValueError with the reason: going on without it would ask for excluded apps and forget
    the developers' channels."""
    try:
        doc = json.loads(Path(path or PATH).read_text(encoding="utf-8"))
    except (OSError, ValueError) as e:
        raise ValueError(f"unreadable ({type(e).__name__})") from None
    if not isinstance(doc, dict):
        raise ValueError("expected an object")
    doc = {OLDER_NAMES.get(k, k): v for k, v in doc.items()}
    for section in OBJECTS:
        if not isinstance(doc.setdefault(section, {}), dict):
            raise ValueError(f"{section} is not an object")
    bad = [k for section in ("github", "direct_links") for k, v in doc[section].items() if not isinstance(v, dict)]
    bad += [k for k, v in doc["direct_links"].items() if isinstance(v, dict) and not v.get("url")]
    bad += [k for k, v in doc["play_country"].items() if not isinstance(v, str) or not re.fullmatch("[a-z]{2}", v)]
    if bad:
        raise ValueError(f"unusable entries: {', '.join(map(str, bad[:5]))}")
    return doc
