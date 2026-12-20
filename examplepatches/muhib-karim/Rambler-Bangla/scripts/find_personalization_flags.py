#!/usr/bin/env python3
"""Locate Rambler personalization settings evidence inside a Gboard APK (analysis aid only)."""
from __future__ import annotations

import hashlib, json, struct, sys, zipfile

UI_TERMS = ["Remember corrected words", "Contact names", "Voice correction list", "Clear all collected words",
            "Learn and use words you've corrected when voice typing with Rambler"]
KEY_HINTS = ["voice_correction", "corrected_words", "correction_list", "contact_names",
             "collected_words", "rambler_learn", "learn_corrected", "voice_typing_correction"]
_DEX_MAGICS = (b"dex\n035\0", b"dex\n037\0", b"dex\n038\0", b"dex\n039\0", b"dex\n040\0")

def _uleb128(data: bytes, off: int) -> tuple[int, int]:
    value = shift = 0
    for idx in range(5):
        if off >= len(data): raise ValueError("uleb128 overruns buffer")
        byte = data[off]; off += 1; value |= (byte & 0x7F) << shift
        if idx == 4 and byte > 0x0F: raise ValueError("uleb128 exceeds 32 bits")
        if not (byte & 0x80): return value, off
        shift += 7
    raise ValueError("uleb128 too long")

def parse_dex_strings(blob: bytes) -> list[str]:
    if len(blob) < 0x70 or blob[:8] not in _DEX_MAGICS: raise ValueError("not a DEX image")
    file_size, header_size, endian = struct.unpack_from("<III", blob, 0x20)
    if file_size != len(blob) or header_size != 0x70 or endian != 0x12345678: raise ValueError("unsupported or inconsistent DEX header")
    string_ids_size, string_ids_off = struct.unpack_from("<II", blob, 0x38)
    if string_ids_size > 1_000_000: raise ValueError("implausible string table size")
    if string_ids_size and (string_ids_off < 0x70 or string_ids_off % 4): raise ValueError("invalid string_ids offset")
    if (data_start := string_ids_off + 4 * string_ids_size) > len(blob): raise ValueError("string_ids array overruns buffer")
    strings: list[str] = []
    for i in range(string_ids_size):
        (data_off,) = struct.unpack_from("<I", blob, string_ids_off + 4 * i)
        if not (data_start <= data_off < len(blob)): raise ValueError("string data offset overruns buffer")
        _, pos = _uleb128(blob, data_off)
        if (end := blob.find(b"\x00", pos)) == -1: raise ValueError("unterminated string data")
        strings.append(blob[pos:end].decode("utf-8", errors="replace"))
    return strings

def scan_dex(name: str, blob: bytes) -> dict:
    strings, ui_hits, key_candidates = parse_dex_strings(blob), [], []
    for idx, val in enumerate(strings):
        ui_hits.extend({"string_index": idx, "term": t, "value": val} for t in UI_TERMS if t in val)
        if (hint := next((h for h in KEY_HINTS if h in val.lower()), None)) is not None: key_candidates.append({"string_index": idx, "hint": hint, "value": val})
    return {"dex": name, "string_count": len(strings), "ui_hits": ui_hits, "key_candidates": key_candidates}

def scan_apk(apk_path: str) -> dict:
    try: archive = zipfile.ZipFile(apk_path)
    except (OSError, zipfile.BadZipFile) as exc: raise ValueError(f"cannot open APK: {exc}") from exc
    with archive:
        names = archive.namelist()
        if len(set(names)) != len(names): raise ValueError("duplicate ZIP member names")
        if not (dex_names := sorted(n for n in names if n == "classes.dex" or (n.startswith("classes") and n.endswith(".dex") and n[7:-4].isdigit()))):
            raise LookupError("no classes*.dex in APK; supply an APK, not an APKM bundle")
        try:
            results = [scan_dex(name, archive.read(name)) for name in dex_names]
            resource_hits = [{"term": term, "encoding": enc, "byte_offset": off}
                             for data in ([archive.read("resources.arsc")] if "resources.arsc" in names else [])
                             for term in UI_TERMS for enc in ("utf-8", "utf-16le") if (off := data.find(term.encode(enc))) >= 0]
        except (OSError, zipfile.BadZipFile, RuntimeError) as exc: raise ValueError(f"cannot read APK members: {exc}") from exc
    with open(apk_path, "rb") as src: digest = hashlib.file_digest(src, "sha256").hexdigest()
    return {"apk": apk_path, "apk_sha256": digest, "dex_scanned": dex_names, "results": results, "resource_ui_hits": resource_hits,
            "note": "Analysis aid only. Hits do not prove a gate or working feature. No hits do not prove absence. No patch is produced."}

def main(argv: list[str]) -> int:
    if len(argv) != 2: print("usage: find_personalization_flags.py <gboard.apk>", file=sys.stderr); return 2
    try: report = scan_apk(argv[1])
    except ValueError as exc: print(f"FAIL-CLOSED ABORT: {exc}", file=sys.stderr); return 2
    except LookupError as exc: print(f"FAIL-CLOSED ABORT: {exc}", file=sys.stderr); return 3
    json.dump(report, sys.stdout, indent=2); print(); return 0

if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
