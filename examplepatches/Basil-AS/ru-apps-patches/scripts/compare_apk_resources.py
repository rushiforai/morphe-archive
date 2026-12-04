#!/usr/bin/env python3
"""Compare resolved resource values in source split APKs and one output APK.

Read-only audit, tested with androguard==4.1.4. This reports differences; it does
not declare them safe or establish whether an application starts on Android.
The output can contain application strings, so review it before publishing.
"""

from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import zipfile


def _pool_length(buffer: bytes, offset: int, width: int) -> tuple[int, int]:
    """Read an Android StringPool length, retaining bounds on both encodings."""
    if offset < 0 or offset + width > len(buffer):
        raise ValueError("Truncated StringPool length")
    first = int.from_bytes(buffer[offset : offset + width], "little")
    offset += width
    high_bit = 1 << (width * 8 - 1)
    if first & high_bit:
        if offset + width > len(buffer):
            raise ValueError("Truncated extended StringPool length")
        second = int.from_bytes(buffer[offset : offset + width], "little")
        return ((first & (high_bit - 1)) << (width * 8)) | second, offset + width
    return first, offset


def decode_android_pool_string(buffer: bytes, offset: int, *, utf8: bool) -> str:
    """Decode one length-prefixed Android resource string without replacement.

    UTF-8 pools occur with standard four-byte supplementary characters or a
    paired CESU-8 representation of the same UTF-16 code units. Decode both to
    those code units, validate the declared unit count, then require well-formed
    UTF-16. No Unicode normalization is applied. This is not DEX modified UTF-8:
    overlong encodings, including C0 80 for NUL, remain errors.

    Unpaired surrogates are rejected as unsupported by this Unicode-scalar audit,
    not silently replaced or declared equivalent to another resource value.
    """
    units, start = _pool_length(buffer, offset, 1 if utf8 else 2)
    if utf8:
        byte_count, start = _pool_length(buffer, start, 1)
        terminator = b"\0"
    else:
        byte_count = units * 2
        terminator = b"\0\0"
    end = start + byte_count
    if end + len(terminator) > len(buffer):
        raise ValueError("StringPool string extends beyond the available bytes")
    if buffer[end : end + len(terminator)] != terminator:
        raise ValueError("StringPool string has no required NUL terminator")
    data = buffer[start:end]
    if utf8:
        # surrogatepass admits only the surrogate code points needed for CESU-8;
        # Python still rejects overlong forms, bad continuations and truncation.
        code_units = data.decode("utf-8", "surrogatepass").encode("utf-16-le", "surrogatepass")
    else:
        code_units = data
    if len(code_units) // 2 != units:
        raise ValueError("StringPool UTF-16 code-unit count differs from its prefix")
    return code_units.decode("utf-16-le", "strict")


def preserve_android_string_values() -> None:
    """Install the strict entry decoder before androguard populates its cache."""
    from androguard.core.axml import StringBlock

    def decode8(pool, offset):
        return decode_android_pool_string(pool.m_charbuff, offset, utf8=True)

    def decode16(pool, offset):
        return decode_android_pool_string(pool.m_charbuff, offset, utf8=False)

    StringBlock._decode8 = decode8
    StringBlock._decode16 = decode16


def preserve_full_configuration_identity() -> None:
    """Prevent androguard from merging script/variant-distinct resource values.

    In androguard 4.1.4, the parser's resource_values dictionary relies on a
    configuration equality tuple that omits localeScript, localeVariant and
    extension bytes. Adding those fields only after parsing is too late: entries
    have already overwritten one another. Apply this process-local change first.
    Trailing zero extension bytes carry no additional configuration value.
    """
    from androguard.core.axml import ARSCResTableConfig

    original_tuple = ARSCResTableConfig._get_tuple
    if getattr(original_tuple, "_ru_apps_full_configuration_identity", False):
        return

    def full_tuple(config):
        return original_tuple(config) + tuple(
            getattr(config, field, b"").rstrip(b"\0")
            for field in ("localeScript", "localeVariant", "padding")
        )

    full_tuple._ru_apps_full_configuration_identity = True
    ARSCResTableConfig._get_tuple = full_tuple


def typed_value(reference) -> list:
    value_type = reference.get_data_type()
    # String-pool indexes change during a merge; compare the actual string.
    value = reference.get_data_value() if value_type == 3 else reference.get_data()
    return [value_type, value]


def resource_entries(path: Path) -> dict:
    # Keep module import and decoder fixtures stdlib-only; APK analysis remains
    # pinned to androguard==4.1.4 in requirements-analysis.txt.
    from loguru import logger

    logger.disable("androguard")
    from androguard.core.axml import ARSCParser

    preserve_full_configuration_identity()
    preserve_android_string_values()
    with zipfile.ZipFile(path) as archive:
        if "resources.arsc" not in archive.namelist():
            return {}
        table = ARSCParser(archive.read("resources.arsc"))
    table._analyse()

    entries = {}
    for resource_id, configurations in table.resource_values.items():
        for config, entry in configurations.items():
            if entry.is_complex():
                value = [
                    "bag",
                    entry.item.id_parent,
                    [[key, typed_value(item)] for key, item in entry.item.items],
                ]
            elif entry.is_compact():
                scalar = (
                    entry.parent.stringpool_main.getString(entry.data)
                    if entry.datatype == 3
                    else entry.data
                )
                value = ["scalar", entry.datatype, scalar]
            else:
                value = ["scalar", *typed_value(entry.key)]

            key = (
                f"{resource_id:08x}|{config.get_qualifier()}|"
                f"{config._get_tuple()!r}"
            )
            entries[key] = {"name": entry.get_value(), "value": value}
    return entries


def identity(path: Path) -> dict:
    with path.open("rb") as source:
        digest = hashlib.file_digest(source, "sha256").hexdigest()
    return {"file": path.name, "sha256": digest, "size_bytes": path.stat().st_size}


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--original", type=Path, nargs="+", required=True)
    parser.add_argument("--patched", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    original = {}
    conflicts = []
    for source in args.original:
        for key, value in resource_entries(source).items():
            if key in original and original[key] != value:
                conflicts.append(key)
            original[key] = value
    patched = resource_entries(args.patched)
    missing = sorted(original.keys() - patched.keys())
    added = sorted(patched.keys() - original.keys())
    changed = [
        {"key": key, "before": original[key], "after": patched[key]}
        for key in sorted(original.keys() & patched.keys())
        if original[key] != patched[key]
    ]
    result = {
        "schema_version": 1,
        "original_inputs": [identity(path) for path in args.original],
        "patched_input": identity(args.patched),
        "original_configuration_count": len(original),
        "patched_configuration_count": len(patched),
        "source_conflicts": conflicts,
        "missing": [{"key": key, "entry": original[key]} for key in missing],
        "added": [{"key": key, "entry": patched[key]} for key in added],
        "changed": changed,
    }
    args.output.write_text(
        json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    print(json.dumps({
        key: len(value) if isinstance(value, list) else value
        for key, value in result.items()
        if key not in {"original_inputs", "patched_input"}
    }))


if __name__ == "__main__":
    main()
