#!/usr/bin/env python3
"""Fails when a patch emits code that reaches ImeService without depending on the capture patch.

The toolbar buttons and the hotkeys act on Gboard's InputMethodService, which the extension only
holds because ``gboardImeServiceCapturePatch`` splices ``setService``/``clearService`` into
Gboard's IME service. A bytecode patch that emits those classes without that dependency builds,
packages and installs cleanly, and then every tap is a silent no-op: the extension finds no
service and returns without doing anything. That shipped once (Toolbar Text Action Buttons, whose
actions call ``TextAction`` -> ``ImeService.connection()``); this check makes the next one a red
build instead of a bug report.

"Touches ImeService" is transitive: an emitted class counts when its own source names
``ImeService``, and so does a class that names something which does. The closure is computed over
the extension's Java sources by simple class name, then matched back to the patch's class
descriptors *exactly* (descriptor -> source path), so two homonymous classes in different
packages cannot be confused for one another.

A patch's descriptors are not necessarily in its own file: the bytecode patch carries the
``dependsOn`` list and an ``execute`` block that calls a sibling emission helper
(``ToolbarHotkeys.kt``, ``ToolbarButtons.kt``). So the scan starts at the patch file and expands
across the top-level declarations it names, inside its own package directory, to a fixed point.
"""

from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

EXT_SRC = Path("extension/extensions/extension/src/main/java")
EXT_PACKAGE_DIR = EXT_SRC / "dev/jason/gboardpatches/extension"

DEPENDENCY = "gboardImeServiceCapturePatch"
DEPENDENCY_FILE = Path(
    "src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/toolbar/"
    "GboardImeServiceCapturePatch.kt"
)

IDENTIFIER = re.compile(r"[A-Za-z_][A-Za-z0-9_]*")
# Top-level declarations, as the name another file would use to reach them. Functions include an
# optional receiver (`fun BytecodePatchContext.emitNativeHotkeys(`), which is how the toolbar
# emission helpers are declared; without it the index holds the receiver's type, never the name.
DECLARATION = re.compile(
    r"^(?:internal |private |public )?(?:const )?val `?([A-Za-z_][A-Za-z0-9_]*)"
    r"|^(?:internal |private |public )?(?:inline |operator |suspend |infix |tailrec )*fun "
    r"(?:[^(\n]*\.)?`?([A-Za-z_][A-Za-z0-9_]*)`?\s*[(<]",
    re.MULTILINE,
)
DESCRIPTOR = re.compile(r"Ldev/jason/gboardpatches/extension/[A-Za-z0-9_/$]+;")
DEPENDS_ON = re.compile(r"dependsOn\(\s*" + DEPENDENCY + r"\s*\)")
# A budget, not a design limit: declaration chains in a feature package are one or two hops.
MAX_EXPANSION_ROUNDS = 10


def read(path: Path) -> str:
    return path.read_text(encoding="utf-8", errors="replace")


def fail(message: str) -> int:
    print(f"error: {message}", file=sys.stderr)
    return 1


def main() -> int:
    extension_dir = ROOT / EXT_PACKAGE_DIR
    if not extension_dir.is_dir():
        return fail(f"extension sources not found at {EXT_PACKAGE_DIR}")
    dependency_file = ROOT / DEPENDENCY_FILE
    if not dependency_file.is_file():
        return fail(
            f"the capture patch is missing: {DEPENDENCY_FILE}\n"
            "error: every patch that reaches ImeService names it; rename it here too."
        )

    identifier_cache: dict[Path, set[str]] = {}

    def identifiers_of(path: Path) -> set[str]:
        cached = identifier_cache.get(path)
        if cached is None:
            cached = set(IDENTIFIER.findall(read(path)))
            identifier_cache[path] = cached
        return cached

    # --- Which extension classes reach ImeService ------------------------------------------
    # The seed is the class itself, so a patch that emits an ImeService call directly is caught.
    java_sources = sorted(extension_dir.rglob("*.java"))
    reached: set[Path] = set()
    names = {"ImeService"}
    frontier = set(names)
    while frontier:
        hits = {path for path in java_sources if identifiers_of(path) & frontier}
        reached |= hits
        # A hit file's own class joins the search, which is what makes the closure transitive.
        new_names = {path.stem for path in hits} - names
        names |= new_names
        frontier = new_names

    # --- The files one patch's emitted code can come from ----------------------------------
    declaration_cache: dict[Path, dict[str, Path]] = {}

    def declarations_of(directory: Path) -> dict[str, Path]:
        index = declaration_cache.get(directory)
        if index is None:
            index = {}
            for path in sorted(directory.glob("*.kt")):
                text = read(path)
                # Another patch's declarations name *its* emission, not this one's, and pulling
                # them in would attribute a dependency's descriptors to its dependants. Only
                # helper files (emission builders, constants) are followed.
                if "bytecodePatch(" in text or "resourcePatch(" in text:
                    continue
                for groups in DECLARATION.findall(text):
                    # Alternation: exactly one of the two capture groups is filled per match.
                    name = groups[0] or groups[1]
                    if name:
                        index.setdefault(name, path)
            declaration_cache[directory] = index
        return index

    def sources_of(patch: Path) -> list[Path]:
        index = declarations_of(patch.parent)
        collected = [patch]
        seen = {patch}
        frontier = [patch]
        for _ in range(MAX_EXPANSION_ROUNDS):
            if not frontier:
                break
            next_frontier = []
            for path in frontier:
                for name in identifiers_of(path):
                    target = index.get(name)
                    if target is not None and target not in seen:
                        seen.add(target)
                        next_frontier.append(target)
            collected.extend(next_frontier)
            frontier = next_frontier
        return collected

    # --- Which patches emit those classes ---------------------------------------------------
    patch_files = [
        path
        for path in sorted((ROOT / "src/main/kotlin").rglob("*.kt"))
        if "bytecodePatch(" in read(path)
    ]
    if not patch_files:
        return fail("no bytecode patches found under src/main/kotlin")

    offenders: list[str] = []
    scanned = 0
    for patch in patch_files:
        if patch.resolve() == dependency_file.resolve():
            continue
        scanned += 1

        descriptors: set[str] = set()
        for source in sources_of(patch):
            for match in DESCRIPTOR.findall(read(source)):
                # Strip the descriptor wrapper and any nested-class suffix.
                descriptors.add(match[1:-1].split("$", 1)[0])

        for descriptor in sorted(descriptors):
            class_source = ROOT / EXT_SRC / f"{descriptor}.java"
            # Generated and nested classes (R, anonymous helpers) have no source of their own.
            if not class_source.is_file() or class_source not in reached:
                continue
            if not DEPENDS_ON.search(read(patch)):
                relative = descriptor.split("dev/jason/gboardpatches/extension/", 1)[-1]
                offenders.append(
                    f"{patch.relative_to(ROOT).as_posix()}: emits {relative}, "
                    "which reaches ImeService"
                )
            break

    if offenders:
        print(
            f"error: patches that reach ImeService without depending on {DEPENDENCY}:",
            file=sys.stderr,
        )
        for offender in offenders:
            print(f"  {offender}", file=sys.stderr)
        print(
            f"error: add `dependsOn({DEPENDENCY})` to each; without it the taps build,",
            file=sys.stderr,
        )
        print(
            "error: install, and then do nothing, because no InputMethodService was ever captured.",
            file=sys.stderr,
        )
        return 1

    print(
        f"ok: every patch that reaches ImeService depends on {DEPENDENCY} "
        f"({scanned} patches scanned)"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
