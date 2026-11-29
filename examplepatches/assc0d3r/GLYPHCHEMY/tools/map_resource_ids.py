#!/usr/bin/env python3
"""Generates a `gboard-ios-layouts/ids/<version>.txt` table for a Gboard build.

The bundled iOS layout XML addresses Gboard resources by the ids of **18.5.4**, because Gboard
obfuscates resource names and the decoded names differ between tools. A build only accepts its
table, so every release the patches support needs its own file: lines of

    <id in 18.5.4> <id in that build>

Ids shift between builds, so the mapping is made by *name*, not by arithmetic. Names are read from
each APK's `resources.arsc`, which holds them regardless of obfuscation, and the existing 18.6.3
table supplies the 18.5.4 -> 18.6.3 half of the chain. That means no 18.5.4 APK is needed:

    18.5.4 id  --(table)-->  18.6.3 id  --(arsc)-->  name  --(arsc)-->  id in the target build

Usage:

    python tools/map_resource_ids.py dist/gboard-18.6.3-1040.apk "<target>.apk" -o out.txt
    python tools/map_resource_ids.py --check out.txt "<target>.apk"

The second form re-checks a table that is already checked in: every line must still resolve to the
same name in the APK it was generated for, which is how a table goes stale.

`--table` overrides the pivot table (default: the 18.6.3 one). Exit status is 0 when every requested
id mapped, 1 when something did not, 2 on a read error, so an incomplete run is never mistaken for a
good one.
"""

from __future__ import annotations

import argparse
import struct
import sys
import zipfile
from pathlib import Path

# Chunk types from androidfw/ResourceTypes.h.
RES_STRING_POOL_TYPE = 0x0001
RES_TABLE_TYPE = 0x0002
RES_TABLE_PACKAGE_TYPE = 0x0200
RES_TABLE_TYPE_TYPE = 0x0201
RES_TABLE_TYPE_SPEC_TYPE = 0x0202

# ResTable_type.flags
FLAG_SPARSE = 0x01
FLAG_OFFSET16 = 0x02

UTF8_FLAG = 0x100

# Res_value.dataType for a reference into the global string pool. File-backed resources (layout,
# xml, drawable, raw, ...) carry their `res/...` path this way, which survives obfuscation.
TYPE_STRING = 0x03

# ResTable_entry.flags: the value is a map of child entries instead of a single Res_value.
FLAG_COMPLEX = 0x0001

DEFAULT_PIVOT_TABLE = Path(
    "src/main/resources/gboard-ios-layouts/ids/18.6.3.1002251336-release.txt"
)


class ArscError(Exception):
    """The APK's resource table could not be read the way this tool expects."""


def _chunks(data: bytes, start: int, end: int):
    """Yields (type, chunk_start, header_size, size) for each chunk in [start, end)."""
    offset = start
    while offset + 8 <= end:
        chunk_type, header_size, size = struct.unpack_from("<HHI", data, offset)
        if size < 8 or offset + size > end:
            break
        yield chunk_type, offset, header_size, size
        offset += size


def _string_at(pool: bytes, index: int) -> str:
    """Decodes one string from a ResStringPool chunk (UTF-8 or UTF-16, per its flags)."""
    # ResStringPool: uint16 type, uint16 headerSize, uint32 size, then the counts and offsets.
    (header_size,) = struct.unpack_from("<H", pool, 2)
    string_count, _style_count, flags, strings_start, _styles_start = struct.unpack_from(
        "<IIIII", pool, 8
    )
    if index >= string_count:
        return ""
    (string_offset,) = struct.unpack_from("<I", pool, header_size + index * 4)
    cursor = strings_start + string_offset
    if flags & UTF8_FLAG:
        # Two lengths: UTF-16 units first, then the byte count this decoder needs.
        _units, cursor = _read_utf8_length(pool, cursor)
        length, cursor = _read_utf8_length(pool, cursor)
        return pool[cursor : cursor + length].decode("utf-8", "replace")
    length = struct.unpack_from("<H", pool, cursor)[0]
    cursor += 2
    if length & 0x8000:
        low = struct.unpack_from("<H", pool, cursor)[0]
        cursor += 2
        length = ((length & 0x7FFF) << 16) | low
    return pool[cursor : cursor + length * 2].decode("utf-16-le", "replace")


def _read_utf8_length(pool: bytes, cursor: int) -> tuple[int, int]:
    first = pool[cursor]
    if first & 0x80:
        return ((first & 0x7F) << 8) | pool[cursor + 1], cursor + 2
    return first, cursor + 1


class ResourceTable:
    """What a build's arsc tells us: entry names, and the file path of file-backed resources.

    `names` is unusable across releases because Gboard obfuscates entry names, but `files` is not:
    a layout or xml entry carries its `res/...` path as a string value, and those paths are the same
    in every build, so they identify a resource even when nothing else does.
    """

    def __init__(
        self,
        names: dict[int, tuple[str, str]],
        files: dict[int, str],
    ) -> None:
        self.names = names
        self.files = files


def read_resource_table(apk: Path) -> ResourceTable:
    """Reads entry names and file paths out of the APK's resource table."""
    with zipfile.ZipFile(apk) as archive:
        try:
            data = archive.read("resources.arsc")
        except KeyError as error:
            raise ArscError(f"{apk} has no resources.arsc") from error

    table_type, _header_size, table_size = struct.unpack_from("<HHI", data, 0)
    if table_type != RES_TABLE_TYPE:
        raise ArscError(f"{apk}: resources.arsc does not start with a table header")

    # Simple string values are indexes into the table-wide pool, which precedes the packages.
    global_pool = b""
    for chunk_type, chunk_start, _header_size, chunk_size in _chunks(
        data, 12, min(table_size, len(data))
    ):
        if chunk_type == RES_STRING_POOL_TYPE:
            global_pool = data[chunk_start : chunk_start + chunk_size]
            break

    resources: dict[int, tuple[str, str]] = {}
    files: dict[int, str] = {}
    for chunk_type, package_start, package_header_size, package_size in _chunks(
        data, 12, min(table_size, len(data))
    ):
        if chunk_type != RES_TABLE_PACKAGE_TYPE:
            continue
        (package_id,) = struct.unpack_from("<I", data, package_start + 8)
        type_strings, _last_public_type, key_strings, _last_public_key = struct.unpack_from(
            "<IIII", data, package_start + 268
        )
        # Trailing field on newer tables; a shared library offsets its type ids by it.
        type_id_offset = 0
        if package_header_size >= 288:
            (type_id_offset,) = struct.unpack_from("<I", data, package_start + 284)

        type_pool = (
            data[package_start + type_strings : package_start + package_size]
            if type_strings
            else b""
        )
        key_pool = (
            data[package_start + key_strings : package_start + package_size]
            if key_strings
            else b""
        )

        for sub_type, sub_start, sub_header_size, sub_size in _chunks(
            data, package_start + package_header_size, package_start + package_size
        ):
            if sub_type != RES_TABLE_TYPE_TYPE:
                continue
            type_id, flags = struct.unpack_from("<BB", data, sub_start + 8)
            (entry_count,) = struct.unpack_from("<I", data, sub_start + 12)
            (entries_start,) = struct.unpack_from("<I", data, sub_start + 16)
            type_name = _string_at(type_pool, type_id - 1) if type_pool else ""

            offsets_at = sub_start + sub_header_size
            for index in range(entry_count):
                if flags & FLAG_SPARSE:
                    sparse_index, sparse_offset = struct.unpack_from(
                        "<HH", data, offsets_at + index * 4
                    )
                    entry_index, entry_offset = sparse_index, sparse_offset * 4
                    absent = sparse_offset == 0
                elif flags & FLAG_OFFSET16:
                    (offset16,) = struct.unpack_from("<H", data, offsets_at + index * 2)
                    entry_index, entry_offset = index, offset16 * 4
                    absent = offset16 == 0xFFFF
                else:
                    (offset,) = struct.unpack_from("<I", data, offsets_at + index * 4)
                    entry_index, entry_offset = index, offset
                    absent = offset == 0xFFFFFFFF
                if absent:
                    continue
                entry_at = sub_start + entries_start + entry_offset
                if entry_at + 8 > sub_start + sub_size:
                    continue
                (entry_size, entry_flags, key_index) = struct.unpack_from("<HHI", data, entry_at)
                entry_name = _string_at(key_pool, key_index) if key_pool else ""
                resource_id = (
                    (package_id << 24) | ((type_id + type_id_offset) << 16) | entry_index
                )
                resources[resource_id] = (type_name, entry_name)
                if not entry_flags & FLAG_COMPLEX:
                    value_at = entry_at + entry_size
                    if value_at + 8 <= sub_start + sub_size:
                        _value_size, _res0, data_type, value_data = struct.unpack_from(
                            "<HBBI", data, value_at
                        )
                        if data_type == TYPE_STRING and global_pool:
                            path = _string_at(global_pool, value_data)
                            if path.startswith("res/"):
                                files[resource_id] = path
    return ResourceTable(resources, files)


def read_table(path: Path) -> list[tuple[int, int]]:
    """Reads a `ids/*.txt` table: (reference id, id in the build) pairs."""
    pairs: list[tuple[int, int]] = []
    for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
        content = line.split("#", 1)[0].strip()
        if not content:
            continue
        fields = content.split()
        if len(fields) != 2:
            raise ArscError(f"{path}:{number}: expected two ids, found {content!r}")
        reference, actual = (int(field, 16) for field in fields)
        pairs.append((reference, actual))
    return pairs


def by_name(resources: dict[int, tuple[str, str]]) -> dict[tuple[str, str], int]:
    """Maps (type, entry name) to its id, keeping the lowest id if a name repeats."""
    names: dict[tuple[str, str], int] = {}
    for resource_id, name in sorted(resources.items()):
        names.setdefault(name, resource_id)
    return names


def generate(pivot_apk: Path, target_apk: Path, table: Path) -> tuple[list[tuple[int, int]], list[str]]:
    if not table.is_file():
        raise ArscError(f"pivot id table not found: {table}")
    pivot = read_resource_table(pivot_apk)
    target = read_resource_table(target_apk)
    target_by_name = by_name(target.names)
    target_by_file: dict[str, int] = {}
    for target_id, path in sorted(target.files.items()):
        target_by_file.setdefault(path, target_id)

    generated: list[tuple[int, int]] = []
    problems: list[str] = []
    for reference, pivot_id in read_table(table):
        name = pivot.names.get(pivot_id)
        if name is None:
            problems.append(f"0x{reference:08x}: 0x{pivot_id:08x} is not in {pivot_apk.name}")
            continue
        # Names are the first key, but Gboard obfuscates them differently in every release, so a
        # file-backed resource is matched by the `res/...` path it points at instead.
        target_id = target_by_name.get(name)
        if target_id is None and pivot_id in pivot.files:
            target_id = target_by_file.get(pivot.files[pivot_id])
        if target_id is None:
            problems.append(
                f"0x{reference:08x} ({name[0]}/{name[1]}): no match in {target_apk.name}"
            )
            continue
        generated.append((reference, target_id))
    return generated, problems


def check(table_path: Path, target_apk: Path, pivot_apk: Path, pivot_table: Path) -> int:
    """Verifies that every line of a checked-in table still names the same resource."""
    pivot_resources = read_resource_table(pivot_apk).names
    target_resources = read_resource_table(target_apk).names
    expected = dict(read_table(pivot_table))

    mismatches = 0
    for reference, actual in read_table(table_path):
        wanted = pivot_resources.get(expected.get(reference, -1))
        got = target_resources.get(actual)
        if wanted is None:
            print(f"0x{reference:08x}: no pivot resource, cannot check", file=sys.stderr)
            mismatches += 1
        elif got != wanted:
            print(
                f"0x{reference:08x}: table points at {got} but should be {wanted}",
                file=sys.stderr,
            )
            mismatches += 1
    if mismatches:
        print(f"{table_path}: {mismatches} line(s) no longer match", file=sys.stderr)
        return 1
    print(f"{table_path}: {len(read_table(table_path))} lines match {target_apk.name}")
    return 0


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Generate or verify a Gboard iOS layout resource-id table.",
    )
    parser.add_argument("pivot_apk", nargs="?", type=Path, help="the build the pivot table describes")
    parser.add_argument("target_apk", nargs="?", type=Path, help="the build to generate a table for")
    parser.add_argument(
        "-o",
        "--output",
        type=Path,
        help="write the table here instead of stdout",
    )
    parser.add_argument(
        "--table",
        type=Path,
        default=DEFAULT_PIVOT_TABLE,
        help=f"pivot table of 18.5.4 -> pivot ids (default: {DEFAULT_PIVOT_TABLE})",
    )
    parser.add_argument(
        "--check",
        type=Path,
        metavar="TABLE",
        help="verify an existing table against target_apk instead of generating one",
    )
    args = parser.parse_args(argv)

    try:
        if args.check:
            if not args.target_apk:
                parser.error("--check needs the target APK as its second argument")
            return check(args.check, args.target_apk, args.pivot_apk, args.table)
        if not args.pivot_apk or not args.target_apk:
            parser.error("generating a table needs the pivot APK and the target APK")
        generated, problems = generate(args.pivot_apk, args.target_apk, args.table)
    except (ArscError, OSError, zipfile.BadZipFile) as error:
        print(f"error: {error}", file=sys.stderr)
        return 2

    # An incomplete table is worse than none: GboardLayoutResourceIds accepts every line it is
    # given, so a partial file would silently leave some placeholders resolving to the wrong
    # resource. Nothing is written unless all of them resolved.
    if problems:
        print(f"{len(problems)} id(s) could not be mapped, nothing written:", file=sys.stderr)
        for problem in problems:
            print(f"  {problem}", file=sys.stderr)
        return 1

    lines = [
        "# Resource ids of this Gboard build for the ids of 18.5.4 used by the patches.",
        "# Generated by tools/map_resource_ids.py.",
    ]
    lines += [f"0x{reference:08x} 0x{actual:08x}" for reference, actual in sorted(generated)]
    text = "\n".join(lines) + "\n"
    if args.output:
        args.output.write_text(text, encoding="utf-8")
        print(f"wrote {len(generated)} ids to {args.output}", file=sys.stderr)
    else:
        sys.stdout.write(text)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
