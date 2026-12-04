#!/usr/bin/env python3
"""Inspect packaged native ELF identity/alignment without loading native code.

Only lib/*/*.so ZIP entries are inspected. An ELF alignment result is structural
evidence, not a guarantee of correct runtime code or of a device's page size.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import struct
import zipfile


def sha256(path: Path) -> str:
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def elf_info(data: bytes) -> dict:
    if data[:4] != b"\x7fELF":
        return {"elf": False, "magic_hex": data[:4].hex()}
    if len(data) < 52 or data[4] not in (1, 2) or data[5] not in (1, 2):
        raise ValueError("Unsupported or truncated ELF header")
    is_64 = data[4] == 2
    endian = "<" if data[5] == 1 else ">"

    def unpack(fmt: str, offset: int) -> tuple:
        return struct.unpack_from(endian + fmt, data, offset)

    machine = unpack("H", 18)[0]
    phoff = unpack("Q" if is_64 else "I", 32 if is_64 else 28)[0]
    phentsize, phnum = unpack("HH", 54 if is_64 else 42)
    expected_size = 56 if is_64 else 32
    if phnum == 0xFFFF or phentsize < expected_size or phoff + phentsize * phnum > len(data):
        raise ValueError("Unsupported or truncated ELF program header table")
    segments = []
    for index in range(phnum):
        raw = unpack("IIQQQQQQ" if is_64 else "IIIIIIII", phoff + index * phentsize)
        if is_64:
            kind, flags, offset, vaddr, _, filesz, memsz, align = raw
        else:
            kind, offset, vaddr, _, filesz, memsz, flags, align = raw
        if offset + filesz > len(data):
            raise ValueError("ELF program segment extends beyond the file")
        segments.append({"type": kind, "flags": flags, "offset": offset,
                         "virtual_address": vaddr, "file_size": filesz,
                         "memory_size": memsz, "alignment": align})

    build_ids = set()
    for segment in segments:
        if segment["type"] != 4:  # PT_NOTE
            continue
        cursor, end = segment["offset"], segment["offset"] + segment["file_size"]
        while cursor + 12 <= end:
            name_size, desc_size, note_type = unpack("III", cursor)
            cursor += 12
            desc_start = cursor + ((name_size + 3) & ~3)
            next_note = desc_start + ((desc_size + 3) & ~3)
            if next_note > end:
                raise ValueError("ELF note extends beyond its segment")
            name = data[cursor:cursor + name_size].rstrip(b"\0")
            if name == b"GNU" and note_type == 3:
                build_ids.add(data[desc_start:desc_start + desc_size].hex())
            cursor = next_note

    load = [segment for segment in segments if segment["type"] == 1]
    return {
        "elf": True, "bits": 64 if is_64 else 32,
        "byte_order": "little" if endian == "<" else "big",
        "machine": machine, "machine_name": {183: "AArch64", 40: "ARM", 62: "x86_64", 3: "x86"}.get(machine),
        "gnu_build_ids": sorted(build_ids), "load_segments": load,
        "load_segments_16k_aligned": bool(load) and all(
            segment["alignment"] >= 16384
            and segment["virtual_address"] % 16384 == segment["offset"] % 16384
            for segment in load
        ),
    }


def inspect(apk: Path) -> dict:
    entries = []
    with zipfile.ZipFile(apk) as archive:
        names = [name for name in archive.namelist() if name.startswith("lib/") and name.endswith(".so")]
        if len(set(names)) != len(names):
            raise ValueError("Duplicate native ZIP entry names")
        for name in sorted(names):
            data = archive.read(name)
            info = archive.getinfo(name)
            entries.append({"path": name, "size": len(data), "sha256": hashlib.sha256(data).hexdigest(),
                            "zip_compression": info.compress_type, **elf_info(data)})
    return {"file": apk.name, "sha256": sha256(apk), "entries": entries}


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path)
    parser.add_argument("--compare", type=Path)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    result = {"schema_version": 1, "scope": "lib/*/*.so only; no native code executed",
              "source": inspect(args.source), "runtime_crash_cause_confirmed": False}
    if args.compare:
        result["candidate"] = inspect(args.compare)
        before = {entry["path"]: entry["sha256"] for entry in result["source"]["entries"]}
        after = {entry["path"]: entry["sha256"] for entry in result["candidate"]["entries"]}
        result["comparison"] = {
            "missing": sorted(before.keys() - after.keys()),
            "extra": sorted(after.keys() - before.keys()),
            "changed": sorted(name for name in before.keys() & after.keys() if before[name] != after[name]),
        }
    args.output.write_text(json.dumps(result, indent=2) + "\n")
    elf_entries = [entry for entry in result["source"]["entries"] if entry["elf"]]
    print(json.dumps({"entries": len(result["source"]["entries"]), "elf_entries": len(elf_entries),
                      "all_elf_16k_aligned": all(entry["load_segments_16k_aligned"] for entry in elf_entries),
                      "comparison": result.get("comparison"), "output": str(args.output)}, indent=2))


if __name__ == "__main__":
    main()
