#!/usr/bin/env python3
"""Writes the *Script.java files from the .js files (item-numbers.js, fast-item.js, fast-search.js).

The extension has no assets, so the script that runs in the app's web views is kept as a Java
string. Edit the .js file, then run this from the repository root:

    python3 scripts/embed_js.py
"""

from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JS = ROOT / "extensions/homedepot/src/main/js"
JAVA = ROOT / "extensions/homedepot/src/main/java/hdgenie/extension/homedepot"
SCRIPTS = [("item-numbers.js", "WebItemPageScript"), ("fast-item.js", "FastItemPageScript"),
           ("fast-search.js", "FastSearchPageScript")]


def embed(source: Path, name: str) -> None:
    lines = []
    for line in source.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        # Only whole-line comments are dropped, so "//" inside a string or URL is safe.
        if line and not line.startswith("//"):
            lines.append(line)

    literals = []
    for line in lines:
        escaped = line.replace("\\", "\\\\").replace('"', '\\"')
        literals.append(f'            + "{escaped}\\n"')

    target = JAVA / f"{name}.java"
    target.write_text(
        "package hdgenie.extension.homedepot;\n"
        "\n"
        f"/** Generated from src/main/js/{source.name} by scripts/embed_js.py. Do not edit. */\n"
        f"final class {name} {{\n"
        '    static final String SCRIPT = ""\n'
        + "\n".join(literals)
        + ";\n"
        "\n"
        f"    private {name}() {{\n"
        "    }\n"
        "}\n",
        encoding="utf-8",
    )
    print(f"Wrote {target.relative_to(ROOT)} ({len(lines)} lines)")


def main() -> None:
    for source, name in SCRIPTS:
        embed(JS / source, name)


if __name__ == "__main__":
    main()
