"""Build or dry-run a named selection of local Opera OFA lists."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import zlib

from custom_ofa import overlay_many, write_overlay


def unique_fields(pairs):
    result = dict(pairs)
    if len(result) != len(pairs):
        raise ValueError("Duplicate profile field")
    return result


def build(manifest, profile, output=None):
    rows = json.loads(profile.read_text(encoding="utf-8"), object_pairs_hook=unique_fields)
    if not isinstance(rows, list) or not 1 <= len(rows) <= 64:
        raise ValueError("Expected 1 to 64 profile entries")
    seen, titles, payloads = set(), [], []
    root = profile.resolve().parent
    for row in rows:
        if not isinstance(row, dict) or set(row) != {"name", "file", "enabled", "sha256"}:
            raise ValueError("Each entry requires name, file, enabled and sha256")
        title, path = row["name"], row["file"]
        if not isinstance(title, str) or not re.fullmatch(r"[ -~]{1,60}", title) or not title.strip():
            raise ValueError("Use a printable ASCII name up to 60 characters")
        if title.strip().casefold() in seen:
            raise ValueError("Duplicate list name")
        seen.add(title.strip().casefold())
        if not isinstance(path, str) or not path or Path(path).is_absolute() or ".." in Path(path).parts:
            raise ValueError("Expected a relative file name")
        if type(row["enabled"]) is not bool or not isinstance(row["sha256"], str) or not re.fullmatch("[0-9a-f]{64}", row["sha256"]):
            raise ValueError("Expected a Boolean enabled value and lowercase SHA-256")
        if not row["enabled"]:
            continue
        if len(payloads) >= 8:
            raise ValueError("Enable at most eight lists")
        source = (root / path).resolve()
        if not source.is_relative_to(root) or not source.is_file():
            raise ValueError("Expected a regular file inside the profile directory")
        with source.open("rb") as stream:
            data = stream.read(4_000_001)
        if hashlib.sha256(data).hexdigest() != row["sha256"]:
            raise ValueError(f"Checksum mismatch for {title}")
        payloads.append(data)
        titles.append(title.strip())
    data, names = overlay_many(manifest.read_bytes(), payloads, titles)
    if output is not None:
        write_overlay(output, data, names, payloads)
    return dict(zip(titles, names))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("manifest", type=Path)
    parser.add_argument("profile", type=Path)
    parser.add_argument("--output", type=Path, help="Omit to validate without writing")
    args = parser.parse_args()
    try:
        print(json.dumps(build(args.manifest, args.profile, args.output), indent=2))
    except (ValueError, OSError, EOFError, zlib.error) as error:
        parser.error(str(error))
