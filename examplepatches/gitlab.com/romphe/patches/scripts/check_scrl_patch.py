#!/usr/bin/env python3
"""Verify the SCRL premium-state combiner mutation."""

from pathlib import Path
import re
import sys
import zipfile

TARGETS = ("Lcz0;", "Ltz0;")
CLASS_DECLARATION = re.compile(r"(?m)^\.class\s+(?:.*\s+)?(L[^;]+;)\s*$")
METHOD = ".method public final invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"
INSERTION = (
    "    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;\n"
    "\n"
    "    return-object v0\n"
)


def fail(message: str) -> None:
    raise SystemExit(f"FAIL: {message}")


def smali_files(root: Path) -> dict[str, str]:
    classes = {}
    for path in root.rglob("*.smali"):
        text = path.read_text()
        match = CLASS_DECLARATION.search(text)
        if not match:
            fail(f"missing class declaration: {path}")
        descriptor = match.group(1)
        if descriptor in classes:
            fail(f"duplicate class descriptor: {descriptor}")
        classes[descriptor] = text
    return classes


def method_text(class_text: str) -> str:
    start = class_text.find(METHOD)
    if start < 0:
        fail(f"missing premium combiner: {METHOD}")
    end = class_text.find(".end method", start)
    if end < 0:
        fail("unterminated premium combiner")
    return class_text[start:end + len(".end method")]


def main() -> None:
    if len(sys.argv) != 4:
        fail("usage: check_scrl_patch.py ORIGINAL_SMALI PATCHED_SMALI PATCHED_APK")

    original_root, patched_root, patched_apk = map(Path, sys.argv[1:])
    if not zipfile.is_zipfile(patched_apk):
        fail(f"not a valid APK/ZIP: {patched_apk}")

    original_files = smali_files(original_root)
    patched_files = smali_files(patched_root)
    if original_files.keys() != patched_files.keys():
        fail("class inventory changed")

    candidates = [
        target for target in TARGETS
        if target in original_files
        and ".field public synthetic r:Ljava/lang/Boolean;" in original_files[target]
        and ".field public synthetic s:Z" in original_files[target]
        and ".field public synthetic t:Z" in original_files[target]
    ]
    if len(candidates) != 1:
        fail(f"expected one known SCRL combiner target in original smali; found={candidates}")
    target = candidates[0]

    changed = [
        path for path in original_files
        if original_files[path] != patched_files[path]
    ]
    if changed != [target]:
        fail(f"premium combiner was not patched in isolation; changed={changed}")

    original_text = original_files[target]
    patched_text = patched_files[target]
    for marker in (
        ".field public synthetic r:Ljava/lang/Boolean;",
        ".field public synthetic s:Z",
        ".field public synthetic t:Z",
        f"iget-object v0, p0, {target}->r:Ljava/lang/Boolean;",
        f"iget-boolean v1, p0, {target}->s:Z",
        f"iget-boolean p0, p0, {target}->t:Z",
        "invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;",
    ):
        if marker not in original_text:
            fail(f"unexpected original SCRL combiner {target}; missing: {marker}")

    original_method = method_text(original_text)
    patched_method = method_text(patched_text)
    original_after_locals = original_method.split("    .locals 3\n", 1)
    patched_after_locals = patched_method.split("    .locals 3\n", 1)
    if len(original_after_locals) != 2 or len(patched_after_locals) != 2:
        fail("unexpected premium combiner register declaration")

    def strip_debug(text: str) -> str:
        return "\n".join(
            line for line in text.splitlines()
            if line.strip() and not line.strip().startswith((".line", ".local", ".param", ".prologue", ".end local", ".restart local"))
        )

    expected = strip_debug(INSERTION + original_after_locals[1])
    actual = strip_debug(patched_after_locals[1])
    if actual != expected:
        offset = next(
            (index for index, (left, right) in enumerate(zip(actual, expected)) if left != right),
            min(len(actual), len(expected)),
        )
        fail(
            "premium combiner does not contain only the expected Boolean.TRUE insertion; "
            f"offset={offset}, actual={actual[offset:offset + 60]!r}, "
            f"expected={expected[offset:offset + 60]!r}"
        )

    print(f"PASS: SCRL premium combiner {target} returns Boolean.TRUE; all other classes unchanged")


if __name__ == "__main__":
    main()
