#!/usr/bin/env python3
"""Independently verify an emitted Twitch Hermes bundle and its runtime edit manifest.

Usage (with hermes-dec installed in this Python environment):
    python tests/twitch/test_privacy_hermes.py stock.bundle patched.apk
    python tests/twitch/test_privacy_hermes.py stock.bundle patched.bundle manifest.json
bin/test-twitch-structure runs it.

This reads artifacts only. It validates bytecode structure and reversible toggles;
it does not execute React Native or replace device playback tests.
"""
import argparse
from hashlib import sha1, sha256
from io import BytesIO
import json
from pathlib import Path
import re
import struct
import sys
from zipfile import is_zipfile, ZipFile

sys.path.insert(0, str(Path(__file__).resolve().parent))

from hermes_dec.parsers.hbc_bytecode_parser import parse_hbc_bytecode
from hermes_dec.parsers.hbc_file_parser import HBCReader

# The supported version's stock bundle, as pinned in the patch sources (bin/hermes-pin rewrites it there).
STOCK_SHA256 = re.search(r'SOURCE_SHA256 = "([0-9a-f]{64})"', (Path(__file__).resolve().parents[2] /
    "patches/src/main/kotlin/io/github/jordanwoodson/patches/twitch/shared/Hermes.kt").read_text()).group(1)


def footer(data):
    return bytes(data[:-20]) + sha1(data[:-20]).digest()


def decoded(reader, header, data):
    reader.file_buffer = BytesIO(data)
    instructions = list(parse_hbc_bytecode(header, reader))
    assert instructions and instructions[-1].next_pos == header.bytecodeSizeInBytes, "Truncated instruction"
    boundaries = {instruction.original_pos for instruction in instructions}
    for instruction in instructions:
        for index, operand in enumerate(instruction.inst.operands, start=1):
            if operand.operand_type.name in ("Addr8", "Addr32"):
                target = instruction.original_pos + getattr(instruction, f"arg{index}")
                assert target in boundaries, f"Branch target {target:#x} is not an instruction boundary"
        if getattr(instruction, "switch_jump_table", None):
            assert set(instruction.switch_jump_table) <= boundaries, "Invalid switch target"
    return instructions


def written(edit, value):
    """The bytes the loader writes for a setting value: "true"/"false" for a switch, the number for a choice."""
    if "values" in edit:
        return bytes.fromhex(edit["values"].get(value, edit["original"]))
    return bytes.fromhex(edit["replacement"] if value == "true" else edit["original"])


def verify(stock, embedded, manifest):
    assert sha256(stock).hexdigest() == STOCK_SHA256, "Unexpected stock asset"
    assert manifest["format"] == 2 and manifest["version"] == 99, "Unexpected manifest format"
    assert manifest["sourceSha256"] == STOCK_SHA256, "Manifest source differs"
    assert sha256(embedded).hexdigest() == manifest["embeddedSha256"], "Embedded hash differs"
    append = manifest.get("append")
    if append:
        from verify_delayed_hermes import verify as verify_append
        verify_append(stock, embedded, manifest)
    else:
        assert len(embedded) == len(stock), "Bundle length changed without append manifest"
    assert footer(embedded) == embedded, "Invalid embedded SHA-1 footer"
    edits = manifest["edits"]
    assert edits, "No registered edits"
    expected = bytearray(stock)
    previous_end = 0
    for edit in edits:
        assert re.fullmatch(r"[a-z][a-z0-9_]*", edit["key"]), "Invalid setting key"
        candidates = [edit["original"]] + (list(edit["values"].values()) if "values" in edit else [edit["replacement"]])
        assert all(re.fullmatch(r"(?:[0-9a-f]{2})+", text) for text in candidates), "Invalid lowercase byte encoding"
        original = bytes.fromhex(edit["original"])
        offset = edit["offset"]
        assert len({len(text) for text in candidates}) == 1, "Relocating edit"
        assert previous_end <= offset and offset + len(original) <= len(stock) - 20, "Overlapping or unbounded edits"
        previous_end = offset + len(original)
        assert stock[offset:previous_end] == original, "Original bytes differ"
        if "values" in edit:
            assert all(re.fullmatch(r"-?[0-9]+", value) for value in [*edit["values"], edit["default"]]), "Choice is not a number"
            expected[offset:previous_end] = written(edit, edit["default"])
        else:
            assert type(edit["default"]) is bool, "Default is not a boolean"
            expected[offset:previous_end] = written(edit, "true" if edit["default"] else "false")
    if append:
        expected = expected[:-20] + bytes.fromhex(append["tail"]) + bytes(20)
        expected[append["headerOffset"]:append["headerOffset"]+12] = bytes.fromhex(append["replacementHeader"])
        struct.pack_into('<I',expected,32,len(expected))
    assert footer(expected) == embedded, "Embedded content differs outside declared edits"

    reader = HBCReader()
    reader.read_whole_file(BytesIO(stock))
    assert reader.header.version == 99
    affected = set()
    for edit in edits:
        owners = [index for index, header in enumerate(reader.function_headers)
                  if header.offset <= edit["offset"] and
                  edit["offset"] + len(bytes.fromhex(edit["original"])) <= header.offset + header.bytecodeSizeInBytes]
        assert len(owners) == 1, "Edit is not contained in one unique function"
        affected.add(owners[0])

    keys = sorted({edit["key"] for edit in edits})
    if append and append["key"] not in keys:
        keys.append(append["key"])
    # All off, all on (with each value of the choices), and each setting alone must remain valid independently.
    choices = {edit["key"]: sorted(edit["values"]) for edit in edits if "values" in edit}
    values = {key: choices.get(key, ["true"]) for key in keys}
    states = [{}] + [{key: values[key][min(turn, len(values[key]) - 1)] for key in keys}
                     for turn in range(max(map(len, values.values())))]
    states += [{key: value} for key in keys for value in values[key]]
    for enabled in states:
        selected = bytearray(embedded)
        for edit in edits:
            value = written(edit, enabled.get(edit["key"]))
            selected[edit["offset"]:edit["offset"] + len(value)] = value
        if append and append["key"] not in enabled:
            selected = selected[:append["originalLength"]]
            selected[append["headerOffset"]:append["headerOffset"]+12] = bytes.fromhex(append["originalHeader"])
            struct.pack_into('<I',selected,32,len(selected))
        selected = footer(selected)
        if not enabled:
            assert selected == stock, "All-off failed to restore stock byte for byte"
        for index in affected:
            header = reader.function_headers[index]
            decoded(reader, header, selected)

    privacy = [edit for edit in edits if edit["key"] == "disable_analytics"]
    assert len(privacy) == 2, "Both enqueue and flush need guards"
    names = set()
    for edit in privacy:
        header = next(h for h in reader.function_headers if h.offset == edit["offset"])
        names.add(reader.strings[header.functionName])
        instructions = decoded(reader, header, embedded)
        assert [i.inst.name for i in instructions[:2]] == ["LoadConstUndefined", "Ret"]
        assert instructions[0].arg1 == instructions[1].arg1
        assert all(i.inst.name == "Unreachable" for i in instructions[2:] if i.original_pos < len(bytes.fromhex(edit["replacement"])))
    assert names == {"enqueue", "flush"}

    print(f"PASS: {len(edits)} edits in {len(affected)} functions; {len(keys)} independent settings; "
          "all-off exact restoration, declared layout, valid instruction boundaries and branches")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("stock", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("manifest", nargs="?", type=Path)
    args = parser.parse_args()
    if is_zipfile(args.patched):
        with ZipFile(args.patched) as apk:
            embedded = apk.read("assets/index.android.bundle")
            manifest = json.loads(apk.read("assets/lurk-hermes.json"))
    else:
        if args.manifest is None:
            parser.error("manifest is required for a raw bytecode file")
        embedded = args.patched.read_bytes()
        manifest = json.loads(args.manifest.read_text())
    verify(args.stock.read_bytes(), embedded, manifest)
