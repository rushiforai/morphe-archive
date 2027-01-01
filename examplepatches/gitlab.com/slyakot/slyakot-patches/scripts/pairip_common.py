#!/usr/bin/env python3
"""Shared helpers for PairIP triage and hidden-string capture.

The "strict holder" heuristic below is the one that matched the recovered
Weather Network and TuneIn maps: PairIP holder classes declare many static
String fields, have no methods, and never assign those fields themselves
(PairIP's native VM fills them at startup).  Dumping extra app classes is
harmless, but missing a holder loses strings, so keep the heuristic explicit.
"""

from __future__ import annotations

import os
import re
import shutil
import subprocess
from pathlib import Path

_FIELD_RE = re.compile(
    r"^\.field\s+(?:public\s+)?static\s+(?:final\s+)?(\w+):Ljava/lang/String;(.*)$"
)
_CLASS_RE = re.compile(r"^\.class\s+.*?(L[^;\s]+;)", re.MULTILINE)


def find_smali_dirs(apktool_dir: str | os.PathLike[str]) -> list[Path]:
    """Return the smali* directories of an apktool output tree."""
    root = Path(apktool_dir)
    if (root / "apktool").is_dir():
        root = root / "apktool"
    if not root.is_dir():
        return []
    return sorted(
        p
        for p in root.iterdir()
        if p.is_dir() and (p.name == "smali" or p.name.startswith("smali_classes"))
    )


def find_holder_classes(
    apktool_dir: str | os.PathLike[str], min_fields: int = 5
) -> dict[str, list[str]]:
    """Find PairIP hidden-string holder classes in a decompiled apktool tree.

    Returns a dict of ``L...;`` descriptors -> static String field names, sorted
    by descriptor.  Only classes with no methods and no ``sput`` assignments are
    returned; compile-time constant interfaces/classes are excluded by requiring
    that the String fields have no initializer.
    """
    holders: dict[str, list[str]] = {}
    for smali_dir in find_smali_dirs(apktool_dir):
        candidates: list[str]
        rg = shutil.which("rg")
        if rg:
            try:
                proc = subprocess.run(
                    [
                        rg,
                        "-l",
                        "--glob",
                        "*.smali",
                        r"^\.field\s+(public\s+)?static\s+.*:Ljava/lang/String;",
                        str(smali_dir),
                    ],
                    capture_output=True,
                    text=True,
                    timeout=60,
                    check=False,
                )
                if proc.returncode in (0, 1):
                    candidates = [line for line in proc.stdout.splitlines() if line]
                else:
                    candidates = []
            except (OSError, subprocess.TimeoutExpired):
                candidates = []
            if not candidates:
                candidates = []
                for dirpath, _dirnames, filenames in os.walk(smali_dir):
                    for filename in filenames:
                        if filename.endswith(".smali"):
                            candidates.append(os.path.join(dirpath, filename))
        else:
            candidates = []
            for dirpath, _dirnames, filenames in os.walk(smali_dir):
                for filename in filenames:
                    if filename.endswith(".smali"):
                        candidates.append(os.path.join(dirpath, filename))
        for path in candidates:
            try:
                with open(path, encoding="utf-8", errors="ignore") as fh:
                    text = fh.read()
            except OSError:
                continue
            if ".method" in text or "sput" in text:
                continue
            fields: list[str] = []
            for line in text.splitlines():
                if not line.startswith(".field "):
                    continue
                match = _FIELD_RE.match(line)
                if match and " = " not in line:
                    fields.append(match.group(1))
            if len(fields) < min_fields:
                continue
            class_match = _CLASS_RE.search(text)
            if class_match:
                descriptor = class_match.group(1)
            else:
                rel = os.path.relpath(path, smali_dir)
                descriptor = "L" + rel[: -len(".smali")].replace(os.sep, "/") + ";"
            holders[descriptor] = fields
    return dict(sorted(holders.items()))


def descriptor_to_name(descriptor: str) -> str:
    """``Lcom/example/Foo;`` -> ``com.example.Foo``."""
    value = descriptor.strip()
    if value.startswith("L") and value.endswith(";"):
        return value[1:-1].replace("/", ".")
    return value


def dotted_to_descriptor(name: str) -> str:
    """``com.example.Foo`` -> ``Lcom/example/Foo;`` (leaves descriptors alone)."""
    value = name.strip()
    if value.startswith("L") and value.endswith(";"):
        return value
    return "L" + value.replace(".", "/") + ";"


def read_class_spec(path: str | os.PathLike[str]) -> list[str]:
    """Read holder class descriptors from a JSON file (dict or list)."""
    import json

    data = json.loads(Path(path).read_text(encoding="utf-8"))
    if isinstance(data, dict):
        # holders_candidates.json style: {descriptor: [field names]}
        keys = list(data.keys())
    elif isinstance(data, list):
        keys = [str(item) for item in data]
    else:
        raise ValueError(f"{path}: expected a JSON object or array")
    result = []
    for key in keys:
        key = key.strip()
        if not key:
            continue
        result.append(key if key.startswith("L") and key.endswith(";") else dotted_to_descriptor(key))
    return sorted(set(result))
