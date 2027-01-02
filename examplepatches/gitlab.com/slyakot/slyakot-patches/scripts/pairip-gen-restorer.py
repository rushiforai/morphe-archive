#!/usr/bin/env python3
"""Generate and verify PairipStringsData*.java (and optional PairipRestorer*.java).

Encodes a PairIP hidden-string capture JSON (produced by scripts/pairip-capture.py)
into the exact gzip + Base64 big-endian DataInputStream format read by
PairipRestorer*.java, and round-trip validates the generated Java source before
writing it.

Examples:
  # Generate PairipStringsDataV8.java from a capture JSON:
  scripts/pairip-gen-restorer.py \\
      --input dist/tunein/43.0.1-capture/fields_tunein43.json \\
      --package io.github.slyakotdev.extension.tunein \\
      --data-out extensions/extension/src/main/java/io/github/slyakotdev/extension/tunein/PairipStringsDataV8.java \\
      --app-label "TuneIn Radio 43.0.1"

  # Also scaffold PairipRestorerV8.java:
  scripts/pairip-gen-restorer.py \\
      --input dist/myapp/1.0-capture/fields.json \\
      --package io.github.slyakotdev.extension.myapp \\
      --data-out .../PairipStringsData.java \\
      --restorer-out .../PairipRestorer.java \\
      --log-tag SlyakotPairip

  # Verify an existing PairipStringsData*.java (optionally against a capture JSON):
  scripts/pairip-gen-restorer.py \\
      --verify extensions/extension/src/main/java/io/github/slyakotdev/extension/tunein/PairipStringsDataV8.java \\
      --compare-json dist/tunein/43.0.1-capture/fields_tunein43.json
"""

from __future__ import annotations

import argparse
import base64
import gzip
import io
import json
import re
import struct
import sys
from pathlib import Path

_CHUNK_STR_RE = re.compile(r'"([A-Za-z0-9+/=\s]+)"')
_MAX_STRING_LEN = 1_000_000


def load_capture_map(path: Path, skip_nulls: bool = False) -> dict[str, dict[str, str]]:
    """Load fields.json into {className: {fieldName: value}}."""
    raw = json.loads(path.read_text(encoding="utf-8"))
    if not isinstance(raw, dict):
        raise ValueError(f"{path}: expected top-level JSON object")

    result: dict[str, dict[str, str]] = {}
    null_entries: list[str] = []
    for cls_name in sorted(raw.keys()):
        entry = raw[cls_name]
        if isinstance(entry, dict) and "fields" in entry and isinstance(entry["fields"], dict):
            fields_obj = entry["fields"]
        elif isinstance(entry, dict):
            fields_obj = entry
        else:
            raise ValueError(f"{path}: unexpected value for class {cls_name!r}")

        cls_fields: dict[str, str] = {}
        for field_name in sorted(fields_obj.keys()):
            val = fields_obj[field_name]
            if val is None:
                if skip_nulls:
                    continue
                null_entries.append(f"{cls_name}.{field_name}")
                continue
            if not isinstance(val, str):
                raise ValueError(
                    f"{path}: {cls_name}.{field_name} expected string or null, got {type(val).__name__}"
                )
            cls_fields[field_name] = val
        if cls_fields:
            result[cls_name] = cls_fields

    if null_entries:
        sample = ", ".join(null_entries[:5])
        more = f" (+{len(null_entries) - 5} more)" if len(null_entries) > 5 else ""
        raise ValueError(
            f"{path}: found {len(null_entries)} null field(s): {sample}{more}. "
            "Re-capture with a longer --wait, or pass --skip-nulls to omit them."
        )
    if not result:
        raise ValueError(f"{path}: no non-null fields found")
    return result


def _write_string(buf: io.BytesIO, value: str) -> None:
    encoded = value.encode("utf-8")
    if len(encoded) > _MAX_STRING_LEN:
        raise ValueError(f"String exceeds {_MAX_STRING_LEN} bytes ({len(encoded)})")
    buf.write(struct.pack(">I", len(encoded)))
    buf.write(encoded)


def _read_string(buf: io.BytesIO) -> str:
    raw_len = buf.read(4)
    if len(raw_len) != 4:
        raise ValueError("Unexpected EOF reading string length")
    (length,) = struct.unpack(">I", raw_len)
    if length > _MAX_STRING_LEN:
        raise ValueError(f"Bad PairIP string length: {length}")
    raw = buf.read(length)
    if len(raw) != length:
        raise ValueError(f"Unexpected EOF reading string bytes (wanted {length}, got {len(raw)})")
    return raw.decode("utf-8")


def encode_payload(mapping: dict[str, dict[str, str]]) -> tuple[bytes, bytes, str]:
    """Return (raw_bytes, gzipped_bytes, base64_ascii)."""
    buf = io.BytesIO()
    classes = sorted(mapping.keys())
    buf.write(struct.pack(">I", len(classes)))
    for cls_name in classes:
        fields = mapping[cls_name]
        field_names = sorted(fields.keys())
        _write_string(buf, cls_name)
        buf.write(struct.pack(">I", len(field_names)))
        for field_name in field_names:
            _write_string(buf, field_name)
            _write_string(buf, fields[field_name])
    raw = buf.getvalue()
    compressed = gzip.compress(raw, compresslevel=9, mtime=0)
    b64 = base64.b64encode(compressed).decode("ascii")
    return raw, compressed, b64


def decode_payload(b64_text: str) -> tuple[dict[str, dict[str, str]], int, int]:
    """Decode Base64 -> gzip -> big-endian map. Returns (mapping, raw_len, gz_len)."""
    compressed = base64.b64decode(b64_text)
    raw = gzip.decompress(compressed)
    buf = io.BytesIO(raw)
    hdr = buf.read(4)
    if len(hdr) != 4:
        raise ValueError("Unexpected EOF reading classCount")
    (class_count,) = struct.unpack(">I", hdr)
    mapping: dict[str, dict[str, str]] = {}
    for _ in range(class_count):
        cls_name = _read_string(buf)
        cnt_raw = buf.read(4)
        if len(cnt_raw) != 4:
            raise ValueError(f"Unexpected EOF reading fieldCount for {cls_name}")
        (field_count,) = struct.unpack(">I", cnt_raw)
        fields: dict[str, str] = {}
        for _ in range(field_count):
            field_name = _read_string(buf)
            value = _read_string(buf)
            fields[field_name] = value
        mapping[cls_name] = fields
    trailing = buf.read()
    if trailing:
        raise ValueError(f"Found {len(trailing)} unexpected trailing byte(s)")
    return mapping, len(raw), len(compressed)


def decode_java_source(java_text: str) -> tuple[dict[str, dict[str, str]], int, int, list[int]]:
    """Extract CHUNKS from PairipStringsData*.java and decode the payload."""
    m = re.search(r"CHUNKS\s*=\s*\{(.*?)\};", java_text, re.S)
    if not m:
        raise ValueError("Could not find `CHUNKS = { ... };` array in Java source")
    chunks = ["".join(c.split()) for c in _CHUNK_STR_RE.findall(m.group(1))]
    if not chunks:
        raise ValueError("No string literals found inside CHUNKS")
    mapping, raw_len, gz_len = decode_payload("".join(chunks))
    return mapping, raw_len, gz_len, [len(c) for c in chunks]


def render_data_java(
    package: str,
    class_name: str,
    b64: str,
    class_count: int,
    field_count: int,
    app_label: str,
    chunk_size: int,
) -> str:
    if chunk_size <= 0 or chunk_size > 65000:
        raise ValueError("--chunk-size must be in 1..65000 (Java UTF-8 constant limit is 65535)")
    chunks = [b64[i : i + chunk_size] for i in range(0, len(b64), chunk_size)]
    chunk_lines = "\n".join(f'        "{c}",' for c in chunks)
    desc = f"the\n * {app_label} build" if app_label else "the target app"
    return (
        f"package {package};\n"
        "\n"
        "/**\n"
        f" * Gzipped, Base64-encoded map of the PairIP-hidden static String fields of {desc},\n"
        " * recovered from the running original app.\n"
        f" * Generated data: {class_count} holder classes, {field_count} fields (big-endian length prefixes).\n"
        " */\n"
        f"final class {class_name} {{\n"
        f"    private {class_name}() {{}}\n"
        "\n"
        "    static final String[] CHUNKS = {\n"
        f"{chunk_lines}\n"
        "    };\n"
        "\n"
        "    static String encoded() {\n"
        "        StringBuilder sb = new StringBuilder();\n"
        "        for (String chunk : CHUNKS) sb.append(chunk);\n"
        "        return sb.toString();\n"
        "    }\n"
        "}\n"
    )


def render_restorer_java(
    package: str,
    restorer_class: str,
    data_class: str,
    log_tag: str,
) -> str:
    return (
        f"package {package};\n"
        "\n"
        "import android.util.Base64;\n"
        "import android.util.Log;\n"
        "\n"
        "import java.io.ByteArrayInputStream;\n"
        "import java.io.DataInputStream;\n"
        "import java.io.IOException;\n"
        "import java.lang.reflect.Field;\n"
        "import java.nio.charset.StandardCharsets;\n"
        "import java.util.zip.GZIPInputStream;\n"
        "\n"
        "/**\n"
        " * Restores the static String fields that PairIP's VM startup program normally\n"
        " * fills at launch. Called once from StartupLauncher.launch; the PairIP VM and\n"
        " * libpairipcore have been stripped from the patched app.\n"
        " */\n"
        '@SuppressWarnings("unused")\n'
        f"public final class {restorer_class} {{\n"
        f'    private static final String TAG = "{log_tag}";\n'
        "    private static boolean restored;\n"
        "\n"
        f"    private {restorer_class}() {{\n"
        "    }\n"
        "\n"
        "    public static synchronized void restore() {\n"
        "        if (restored) {\n"
        "            return;\n"
        "        }\n"
        "        restored = true;\n"
        "        try {\n"
        f"            byte[] compressed = Base64.decode({data_class}.encoded(), Base64.DEFAULT);\n"
        "            try (DataInputStream in = new DataInputStream(\n"
        "                    new GZIPInputStream(new ByteArrayInputStream(compressed)))) {\n"
        "                int classCount = in.readInt();\n"
        f"                ClassLoader loader = {restorer_class}.class.getClassLoader();\n"
        "                int fieldsSet = 0;\n"
        "                for (int i = 0; i < classCount; i++) {\n"
        "                    String className = readString(in);\n"
        "                    int fieldCount = in.readInt();\n"
        "                    Class<?> type = Class.forName(className, false, loader);\n"
        "                    for (int j = 0; j < fieldCount; j++) {\n"
        "                        String fieldName = readString(in);\n"
        "                        String value = readString(in);\n"
        "                        try {\n"
        "                            Field field = type.getDeclaredField(fieldName);\n"
        "                            field.setAccessible(true);\n"
        "                            field.set(null, value);\n"
        "                            fieldsSet++;\n"
        "                        } catch (Throwable t) {\n"
        '                            Log.e(TAG, "Could not set " + className + "." + fieldName, t);\n'
        "                        }\n"
        "                    }\n"
        "                }\n"
        '                Log.i(TAG, "Restored " + fieldsSet + " PairIP strings");\n'
        "            }\n"
        "        } catch (Throwable t) {\n"
        '            Log.e(TAG, "Failed to restore PairIP strings", t);\n'
        "        }\n"
        "    }\n"
        "\n"
        "    private static String readString(DataInputStream in) throws IOException {\n"
        "        int length = in.readInt();\n"
        "        if (length < 0 || length > 1_000_000) {\n"
        '            throw new IOException("Bad PairIP string length: " + length);\n'
        "        }\n"
        "        byte[] bytes = new byte[length];\n"
        "        in.readFully(bytes);\n"
        "        return new String(bytes, StandardCharsets.UTF_8);\n"
        "    }\n"
        "}\n"
    )


def compare_maps(
    expected: dict[str, dict[str, str]], actual: dict[str, dict[str, str]]
) -> list[str]:
    diffs: list[str] = []
    exp_classes = set(expected.keys())
    act_classes = set(actual.keys())
    for c in sorted(exp_classes - act_classes):
        diffs.append(f"missing class: {c}")
    for c in sorted(act_classes - exp_classes):
        diffs.append(f"extra class: {c}")
    for c in sorted(exp_classes & act_classes):
        ef, af = expected[c], actual[c]
        for k in sorted(set(ef) - set(af)):
            diffs.append(f"missing field: {c}.{k}")
        for k in sorted(set(af) - set(ef)):
            diffs.append(f"extra field: {c}.{k}")
        for k in sorted(set(ef) & set(af)):
            if ef[k] != af[k]:
                diffs.append(f"value mismatch: {c}.{k}")
    return diffs


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Generate or verify PairipStringsData*.java from a PairIP capture JSON."
    )
    parser.add_argument("--input", help="Input capture JSON (fields*.json)")
    parser.add_argument("--package", help="Java package (e.g. io.github.slyakotdev.extension.tunein)")
    parser.add_argument("--data-out", help="Output path for PairipStringsData*.java")
    parser.add_argument("--data-class", help="Java data class name (default: stem of --data-out)")
    parser.add_argument("--restorer-out", help="Optional output path to scaffold PairipRestorer*.java")
    parser.add_argument("--restorer-class", help="Java restorer class name (default: stem of --restorer-out)")
    parser.add_argument("--log-tag", default="SlyakotPairip", help="Android Log tag for PairipRestorer")
    parser.add_argument("--app-label", default="", help="App/version label for the Javadoc header")
    parser.add_argument("--chunk-size", type=int, default=30000, help="Base64 chars per CHUNKS entry (default 30000)")
    parser.add_argument("--skip-nulls", action="store_true", help="omit null fields instead of failing")
    parser.add_argument("--verify", help="Verify/decode an existing PairipStringsData*.java file")
    parser.add_argument("--compare-json", help="With --verify, assert decoded map equals this capture JSON")
    args = parser.parse_args()

    try:
        if args.verify:
            java_path = Path(args.verify).expanduser()
            mapping, raw_len, gz_len, chunk_lens = decode_java_source(
                java_path.read_text(encoding="utf-8")
            )
            n_fields = sum(len(v) for v in mapping.values())
            print(
                f"OK {java_path}: {len(mapping)} classes, {n_fields} fields, "
                f"raw={raw_len}B, gzip={gz_len}B, chunks={len(chunk_lens)} (max {max(chunk_lens)} chars)"
            )
            if args.compare_json:
                expected = load_capture_map(Path(args.compare_json).expanduser(), skip_nulls=args.skip_nulls)
                diffs = compare_maps(expected, mapping)
                if diffs:
                    print(f"MISMATCH ({len(diffs)} differences):", file=sys.stderr)
                    for d in diffs[:20]:
                        print(f"  - {d}", file=sys.stderr)
                    return 1
                print(f"MATCH: exact 1:1 match with {args.compare_json}")
            return 0

        if not args.input or not args.package or not args.data_out:
            parser.error("Provide --input, --package, and --data-out (or use --verify)")

        input_path = Path(args.input).expanduser()
        data_out = Path(args.data_out).expanduser()
        data_class = args.data_class or data_out.stem

        mapping = load_capture_map(input_path, skip_nulls=args.skip_nulls)
        n_classes = len(mapping)
        n_fields = sum(len(v) for v in mapping.values())
        raw, compressed, b64 = encode_payload(mapping)

        java_src = render_data_java(
            package=args.package,
            class_name=data_class,
            b64=b64,
            class_count=n_classes,
            field_count=n_fields,
            app_label=args.app_label,
            chunk_size=args.chunk_size,
        )

        # Round-trip self-test before writing.
        decoded, dec_raw_len, dec_gz_len, chunk_lens = decode_java_source(java_src)
        diffs = compare_maps(mapping, decoded)
        if diffs or dec_raw_len != len(raw) or dec_gz_len != len(compressed):
            raise RuntimeError(f"Round-trip validation failed ({len(diffs)} diffs)")

        data_out.parent.mkdir(parents=True, exist_ok=True)
        data_out.write_text(java_src, encoding="utf-8")
        print(
            f"==> wrote {data_out} ({n_classes} classes, {n_fields} fields, "
            f"raw={len(raw)}B, gzip={len(compressed)}B, chunks={len(chunk_lens)}; round-trip OK)"
        )

        if args.restorer_out:
            restorer_out = Path(args.restorer_out).expanduser()
            restorer_class = args.restorer_class or restorer_out.stem
            restorer_src = render_restorer_java(
                package=args.package,
                restorer_class=restorer_class,
                data_class=data_class,
                log_tag=args.log_tag,
            )
            restorer_out.parent.mkdir(parents=True, exist_ok=True)
            restorer_out.write_text(restorer_src, encoding="utf-8")
            print(f"==> wrote {restorer_out} (uses {data_class}, tag={args.log_tag})")

        return 0
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
