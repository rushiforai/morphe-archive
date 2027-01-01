#!/usr/bin/env python3
"""Compile OpenBangla GPL-3.0 avrophonetic.json and autocorrect.json into deterministic .bin.gz assets.

Sources (GPL-3.0, credited in ATTRIBUTION.md and THIRD-PARTY-NOTICES.md):
  - OpenBangla/OpenBangla-Keyboard data/avrophonetic.json
  - OpenBangla/OpenBangla-Keyboard data/autocorrect.json

Usage:
  python3 scripts/build_avro_data.py --src-dir /tmp/openbangla-src
"""
from __future__ import annotations

import argparse
import gzip
import hashlib
import io
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS_DIR = ROOT / "extensions/rambler-enhancements/src/main/resources/rambler_ml"
MANIFEST_PATH = ROOT / "tests/fixtures/rambler_ml_manifest.json"


def _gzip_deterministic(raw: bytes) -> bytes:
    buf = io.BytesIO()
    with gzip.GzipFile(filename="", mode="wb", fileobj=buf, compresslevel=9, mtime=0) as gz:
        gz.write(raw)
    return buf.getvalue()


def _escape(s: str) -> str:
    return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r")


def compile_phonetic(src: Path) -> bytes:
    data = json.loads(src.read_text(encoding="utf-8"))
    layout = data["layout"]
    lines = [
        "AVRO_PHONETIC_V1",
        f"V\t{_escape(layout['vowel'])}",
        f"C\t{_escape(layout['consonant'])}",
        f"S\t{_escape(layout['casesensitive'])}",
        f"N\t{_escape(layout['number'])}",
    ]
    for pat in layout["patterns"]:
        find = pat["find"]
        rep = pat["replace"]
        lines.append(f"P\t{_escape(find)}\t{_escape(rep)}")
        for rule in pat.get("rules", []):
            r_rep = rule["replace"]
            lines.append(f"R\t{_escape(r_rep)}")
            for m in rule.get("matches", []):
                m_type = m["type"]
                m_scope = m["scope"]
                m_val = m.get("value", "")
                lines.append(f"M\t{_escape(m_type)}\t{_escape(m_scope)}\t{_escape(m_val)}")
    return ("\n".join(lines) + "\n").encode("utf-8")


def compile_autocorrect(src: Path) -> bytes:
    data = json.loads(src.read_text(encoding="utf-8"))
    entries: dict[str, str] = {}
    for k, v in data.items():
        if not isinstance(k, str) or not isinstance(v, str):
            continue
        k = k.strip()
        v = v.strip()
        if not k or not v or k == v:
            continue
        # Keep only word-like ASCII triggers containing at least one letter.
        if not any("a" <= ch.lower() <= "z" for ch in k):
            continue
        if not all(("a" <= ch.lower() <= "z") or ch in "`^:'" for ch in k):
            continue
        kl = k.lower()
        # Preserve exact-case key when lowercase collides only if lowercase not already present.
        if kl not in entries or k == kl:
            entries[kl] = v
    lines = ["AVRO_AC_V1"]
    for k in sorted(entries):
        lines.append(f"{_escape(k)}\t{_escape(entries[k])}")
    return ("\n".join(lines) + "\n").encode("utf-8")


def _stats(raw: bytes, gz: bytes) -> dict:
    return {
        "gz_bytes": len(gz),
        "gz_sha256": hashlib.sha256(gz).hexdigest(),
        "raw_bytes": len(raw),
        "raw_sha256": hashlib.sha256(raw).hexdigest(),
    }


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--src-dir", type=Path, required=True, help="Directory holding avrophonetic.json and autocorrect.json")
    ap.add_argument("--update-manifest", action="store_true", help="Update tests/fixtures/rambler_ml_manifest.json")
    args = ap.parse_args()

    ASSETS_DIR.mkdir(parents=True, exist_ok=True)
    phon_raw = compile_phonetic(args.src_dir / "avrophonetic.json")
    phon_gz = _gzip_deterministic(phon_raw)
    (ASSETS_DIR / "avro_phonetic.bin.gz").write_bytes(phon_gz)

    ac_raw = compile_autocorrect(args.src_dir / "autocorrect.json")
    ac_gz = _gzip_deterministic(ac_raw)
    (ASSETS_DIR / "avro_autocorrect.bin.gz").write_bytes(ac_gz)

    phon_st = _stats(phon_raw, phon_gz)
    ac_st = _stats(ac_raw, ac_gz)
    ac_count = ac_raw.decode("utf-8").count("\n") - 1
    print(f"avro_phonetic.bin.gz: {phon_st}")
    print(f"avro_autocorrect.bin.gz ({ac_count} entries): {ac_st}")

    if args.update_manifest:
        manifest = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))
        by_name = {e["asset_name"]: e for e in manifest["assets"]}
        by_name["avro_phonetic.bin.gz"] = {
            "asset_name": "avro_phonetic.bin.gz",
            "java_class": "GboardRamblerAvroData",
            "java_asset_field": "PHONETIC_ASSET_NAME",
            "java_sha256_field": "PHONETIC_ASSET_SHA256",
            **phon_st,
        }
        by_name["avro_autocorrect.bin.gz"] = {
            "asset_name": "avro_autocorrect.bin.gz",
            "java_class": "GboardRamblerAvroData",
            "java_asset_field": "AUTOCORRECT_ASSET_NAME",
            "java_sha256_field": "AUTOCORRECT_ASSET_SHA256",
            **ac_st,
        }
        manifest["assets"] = [by_name[k] for k in sorted(by_name)]
        MANIFEST_PATH.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
