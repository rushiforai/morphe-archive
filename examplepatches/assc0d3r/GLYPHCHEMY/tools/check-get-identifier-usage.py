#!/usr/bin/env python3
"""Fails when extension code calls getIdentifier outside the two sites allowed to.

``getIdentifier``'s package argument is matched against the *resource table's* package name, not
the manifest's, and the two differ on a build made with Change package name: that patch rewrites
AndroidManifest.xml while resources.arsc stays ``com.google.android.inputmethod.latin``. A lookup
that passes the app's own package name therefore gets 0 back — a hotkey icon, notification tile or
toolbar icon that resolves to nothing on exactly the installs that renamed Gboard to sit beside the
stock copy. That bug shipped twice (the hotkey icon pack and the LAN FTP status tile).

The rule lives in ``core/GboardResourceIds.byName``, which asks the app's name first and the
table's name second. So this is an allowlist: two files may call ``getIdentifier`` directly, each
checked by presence alone.

* ``core/GboardResourceIds.java`` **is** the fallback. Every call it makes is checked on its own:
  it may ask exactly the package name it was handed or the table's, nothing else.
* ``clipboard/header/GboardClipboardHeaderLayout.java`` starts from an id it has already resolved
  and takes the package off the table with ``getResourcePackageName``. Every call it makes is
  checked on its own: its package argument must be one of those table-derived names.

Every other file must call ``GboardResourceIds.byName(context, type, name)``, so the guarantee is
per call: a second lookup added next to a good one is checked too, never riding along on its file.

Calls are read as the text up to the closing paren, so a call has to fit on one line; one that does
not is reported instead of silently skipped. Comments are stripped first, because this code
discusses getIdentifier in prose.
"""

from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
EXTENSION_PACKAGE = Path(
    "extension/extensions/extension/src/main/java/dev/jason/gboardpatches/extension"
)

STOCK_PACKAGE_LITERAL = "com.google.android.inputmethod.latin"
# Package arguments that ask the resource table rather than the manifest. Compared against the
# call's final argument, so a lookup has to pass one of these verbatim.
TABLE_PACKAGE_FINAL_ARGS = {
    "GboardPackageIdentity.OFFICIAL_PACKAGE",
    f'"{STOCK_PACKAGE_LITERAL}"',
}

HELPER_FILE = "core/GboardResourceIds.java"
CLIPBOARD_HEADER_FILE = "clipboard/header/GboardClipboardHeaderLayout.java"

# One call, its arguments read up to the closing paren.
CALL = re.compile(r"getIdentifier\(([^;\n]*)\)")
BLOCK_COMMENT = re.compile(r"/\*.*?\*/", re.DOTALL)
LINE_COMMENT = re.compile(r"//[^\n]*")


def read(path: Path) -> str:
    return path.read_text(encoding="utf-8", errors="replace")


def code_only(text: str) -> str:
    """The file without comments: this code talks about getIdentifier in prose, which is not a
    call, and a call's arguments are never written around one."""
    return LINE_COMMENT.sub("", BLOCK_COMMENT.sub("", text))


def unreadable_calls(path_name: str, text: str) -> list[str]:
    count = CALL.sub("", text).count("getIdentifier")
    if not count:
        return []
    return [
        f"{path_name} has {count} getIdentifier call(s) this check cannot read; keep each call "
        "on one line"
    ]


def _package_argument(flat: str) -> str:
    """The final argument of a single-line call, or the whole text when there is no comma."""
    return flat.rsplit(",", 1)[-1].strip() if "," in flat else flat


def check_helper(text: str) -> list[str]:
    problems = unreadable_calls(HELPER_FILE, text)
    calls = CALL.findall(text)
    for arguments in calls:
        flat = arguments.strip()
        if flat.count("(") != flat.count(")"):
            problems.append(
                f"{HELPER_FILE} calls getIdentifier({flat}) with a nested call in its arguments; "
                "keep each lookup's arguments simple enough to check"
            )
            continue
        package_argument = _package_argument(flat)
        if "getPackageName(" in flat:
            problems.append(
                f"{HELPER_FILE} calls getIdentifier({flat}), asking the app's own package name "
                "outright; it must ask the name it was handed, or the table's"
            )
        elif package_argument in TABLE_PACKAGE_FINAL_ARGS:
            continue
        elif package_argument == "packageName":
            continue
        else:
            problems.append(
                f"{HELPER_FILE} calls getIdentifier({flat}), which asks neither the package name "
                "it was handed nor the table's"
            )
    if not any(
        _package_argument(arguments.strip()) in TABLE_PACKAGE_FINAL_ARGS
        for arguments in calls
        if arguments.strip().count("(") == arguments.strip().count(")")
    ):
        problems.append(
            f"{HELPER_FILE} never asks GboardPackageIdentity.OFFICIAL_PACKAGE, so its fallback "
            "is gone and every lookup is back to the app's own package name"
        )
    return problems


def check_clipboard_header(text: str) -> list[str]:
    problems = unreadable_calls(CLIPBOARD_HEADER_FILE, text)
    # Every package this file takes off the resource table, e.g. `String owner = resources
    # .getResourcePackageName(id)`. A call may only pass one of these.
    derived = set(
        re.findall(r"([A-Za-z_][A-Za-z0-9_]*)\s*=\s*[^;\n]*getResourcePackageName\s*\(", text)
    )
    if not derived:
        problems.append(
            f"{CLIPBOARD_HEADER_FILE} no longer reads a package with "
            "resources.getResourcePackageName(...), so it assumes a package again"
        )
    for arguments in CALL.findall(text):
        flat = arguments.strip()
        if flat.count("(") != flat.count(")"):
            problems.append(
                f"{CLIPBOARD_HEADER_FILE} calls getIdentifier({flat}) with a nested call in its "
                "arguments; keep each lookup's arguments simple enough to check"
            )
        elif "getPackageName(" in flat:
            problems.append(
                f"{CLIPBOARD_HEADER_FILE} calls getIdentifier({flat}), asking the app's own "
                "package name instead of the table's"
            )
        elif not any(re.search(rf"\b{re.escape(name)}\b", flat) for name in derived):
            problems.append(
                f"{CLIPBOARD_HEADER_FILE} calls getIdentifier({flat}), whose package is not one "
                "it took off the resource table"
            )
    return problems


def main() -> int:
    source_dir = ROOT / EXTENSION_PACKAGE
    if not source_dir.is_dir():
        print(f"error: extension sources not found at {EXTENSION_PACKAGE}", file=sys.stderr)
        return 1

    checks = {
        HELPER_FILE: check_helper,
        CLIPBOARD_HEADER_FILE: check_clipboard_header,
    }

    offenders: list[str] = []
    violations: list[str] = []
    allowed_seen: list[str] = []

    for path in sorted(source_dir.rglob("*.java")):
        text = code_only(read(path))
        if "getIdentifier" not in text:
            continue
        relative = path.relative_to(source_dir).as_posix()
        if relative not in checks:
            lines = [
                str(number)
                for number, line in enumerate(text.splitlines(), 1)
                if "getIdentifier" in line
            ]
            offenders.append(f"{path.relative_to(ROOT).as_posix()}:{', '.join(lines)}")
            continue
        allowed_seen.append(relative)
        violations.extend(checks[relative](text))

    if offenders:
        print(
            "error: extension code calls getIdentifier directly instead of "
            "GboardResourceIds.byName:",
            file=sys.stderr,
        )
        for offender in offenders:
            print(f"  {offender}", file=sys.stderr)
        print(
            "error: only two files may call it — core/GboardResourceIds.java (which is the",
            file=sys.stderr,
        )
        print(
            "error: package-rename fallback) and clipboard/header/GboardClipboardHeaderLayout.java",
            file=sys.stderr,
        )
        print(
            "error: (which takes the package off the table itself). Call the helper instead:",
            file=sys.stderr,
        )
        print("error: GboardResourceIds.byName(context, \"drawable\", name).", file=sys.stderr)
    for violation in violations:
        print(f"error: {violation}", file=sys.stderr)

    if offenders or violations:
        return 1

    missing = sorted(set(checks) - set(allowed_seen))
    if missing:
        # Not a failure: a site may have gone with the code it served. Say so, so the allowlist
        # shrinks instead of quietly covering a file nobody reviews again.
        print(
            "note: allowed site(s) no longer call getIdentifier, prune "
            f"tools/check-get-identifier-usage.py: {', '.join(missing)}"
        )

    print(
        "ok: getIdentifier is called only by the shared helper and the clipboard header "
        f"({len(allowed_seen)} of {len(checks)} allowed files active)"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
