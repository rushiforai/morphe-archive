# SPDX-License-Identifier: AGPL-3.0-or-later
"""Write each app's page and both editions' patch texts from catalog/<app>.toml, or with --check fail when a committed
file differs. See outputs() for the files.

The top of a page holds what every ecosystem shares. A value an ecosystem changes is marked † there, and each
ecosystem's own differences, options text, notes and known issues go in a collapsed block of their own.
"""

import re
import sys
from pathlib import Path

from catalog import ECOSYSTEMS, LABELS, ROOT, App, CatalogError, apps, resolve

DOCS = ROOT / "docs"
MORPHE = ROOT / "ecosystems/morphe/patches/src/main/kotlin/app/edbfi/patches"
RESEAM = ROOT / "ecosystems/reseam/apps"
INSTALL = {
    "morphe": "[Morphe Manager](install/morphe.md#morphe-manager), [Morphe CLI](install/morphe.md#morphe-cli)",
    "reseam": "[Reseam preview](install/reseam.md)",
}


# Character references keep literal data out of both the table and inline Markdown parsers.
CELL_ESCAPES = {ord(c): f"&#{ord(c)};" for c in "\\|`*_[]<>&~#"}


def cell(text: str) -> str:
    text = " ".join(text.split()).translate(CELL_ESCAPES)
    # GFM recognizes emails after decoding entities. A comment splits the inline text without adding a glyph.
    text = text.replace("@", "@<!-- -->").replace("://", "&#58;//")
    return re.sub(r"(www)\.", r"\1&#46;", text, flags=re.IGNORECASE)


def code_span(value) -> str:
    text = " ".join(str(value).split())
    if not text or any(c in text for c in "`|\\"):
        return f"<code>{cell(text)}</code>"
    return f"`{text}`"


def on(default: bool) -> str:
    return "On" if default else "Off"


def code(values) -> str:
    return ", ".join(code_span(value) for value in values)


def describe(value) -> str:
    if value is None:
        return "none"
    if isinstance(value, bool):
        return on(value)
    return code_span(value)


def table(header: list[str], rows: list[list[str]]) -> list[str]:
    return [
        "| " + " | ".join(header) + " |",
        "| " + " | ".join("---" for _ in header) + " |",
        *("| " + " | ".join(row) + " |" for row in rows),
    ]


def issues(entries: list[dict]) -> list[str]:
    return [f'- **{cell(entry["symptom"])}** {entry["cause"]}' for entry in entries]


def differences(app: App, ecosystem: str) -> list[list[str]]:
    rows = []
    for patch in app.patches:
        if ecosystem not in patch["ecosystems"]:
            continue
        own = resolve(patch, ecosystem)
        for difference in patch.get("difference", []):
            if difference["ecosystem"] != ecosystem:
                continue
            if "option" in difference:
                option = next(o for o in own.options if o.id == difference["option"])
                what = f'Option {code_span(option.title)} ({code_span(option.key)}): {difference["field"]}'
                value = getattr(option, difference["field"])
            else:
                what = {"name": "Name", "description": "What it does", "default": "Default"}[difference["field"]]
                value = getattr(own, difference["field"])
            if difference["field"] == "required":
                shown = "yes" if value else "no"
            elif difference["field"] in ("name", "description"):
                shown = cell(value)
            else:
                shown = describe(value)
            rows.append([cell(patch["name"]), what, shown])
    return rows


def render(app: App) -> str:
    ecosystems = app.ecosystems()
    shared = [patch for patch in app.patches if set(patch["ecosystems"]) == set(ecosystems)]
    lines = [f"# {cell(app.name)}", ""]
    install = " or ".join(INSTALL[ecosystem] for ecosystem in ecosystems)
    lines += [
        f"Patches for {cell(app.name)}, package `{app.package}`, for use with "
        + " and ".join(LABELS[ecosystem] for ecosystem in ecosystems) + f". To install them, see {install}.",
        "",
        "## App versions",
        "",
    ]
    lines += table(
        ["Edition", "Versions"],
        [[LABELS[e], f'{app.compatibility(e)["label"]}: ' + code(
            [*app.compatibility(e)["versions"], *app.compatibility(e).get("codes", [])])] for e in ecosystems],
    )
    lines += ["", "## Patches", ""]
    marked = False
    rows = []
    for patch in shared:
        fields = {d["field"] for d in patch.get("difference", []) if "option" not in d}
        # An edition that differs only in an option still gets a mark, on the name.
        if any("option" in d for d in patch.get("difference", [])) and not fields:
            fields = {"name"}
        mark = {name: " †" if name in fields else "" for name in ("name", "description", "default")}
        marked |= bool(fields)
        rows.append([cell(patch["name"]) + mark["name"], cell(patch["description"]) + mark["description"],
                     on(patch["default"]) + mark["default"]])
    lines += table(["Patch", "What it does", "Default"], rows)
    if marked:
        lines += ["", "† Differs in an edition. Its section below says how."]
    texts = [patch for patch in shared if "all" in patch.get("options_text", {})]
    if texts:
        lines += ["", "## Options"]
        for patch in texts:
            lines += ["", f'### {cell(patch["name"])}', "", patch["options_text"]["all"].strip()]
    for note in app.data.get("note", []):
        if set(note["ecosystems"]) == set(ecosystems):
            lines += ["", f'## {cell(note["title"])}', "", note["text"].strip()]
    common = [entry for entry in app.data.get("known_issue", []) if set(entry["ecosystems"]) == set(ecosystems)]
    if common:
        lines += ["", "## Known issues", "", *issues(common)]
    for ecosystem in ecosystems:
        lines += block(app, ecosystem)
    return "\n".join(lines) + "\n"


def block(app: App, ecosystem: str) -> list[str]:
    ecosystems = app.ecosystems()
    body = []
    rows = differences(app, ecosystem)
    if rows:
        body += ["### Differences", "", *table(["Patch", "What differs", f"In {LABELS[ecosystem]}"], rows), ""]
    only = [patch for patch in app.patches if patch["ecosystems"] == [ecosystem] and len(ecosystems) > 1]
    if only:
        body += [f"### Only in {LABELS[ecosystem]}", "",
                 *table(["Patch", "What it does", "Default"],
                        [[cell(p["name"]), cell(p["description"]), on(p["default"])] for p in only]), ""]
    texts = [patch for patch in app.patches if ecosystem in patch.get("options_text", {})]
    if texts:
        body += ["### Options", ""]
        for patch in texts:
            name = resolve(patch, ecosystem).name
            body += [f"#### {cell(name)}", "", patch["options_text"][ecosystem].strip(), ""]
    for note in app.data.get("note", []):
        if ecosystem in note["ecosystems"] and set(note["ecosystems"]) != set(ecosystems):
            body += [f'### {cell(note["title"])}', "", note["text"].strip(), ""]
    own = [entry for entry in app.data.get("known_issue", []) if ecosystem in entry["ecosystems"]
           and set(entry["ecosystems"]) != set(ecosystems)]
    if own:
        body += ["### Known issues", "", *issues(own), ""]
    if not body:
        return []
    while body[-1] == "":
        body.pop()
    # GitHub renders Markdown inside <details> only after a blank line.
    return ["", "<details>", f"<summary>{LABELS[ecosystem]}</summary>", "", *body, "", "</details>"]


def generated(app: App) -> str:
    return f"Generated by scripts/catalog/render.py from catalog/{app.id}.toml. Don't edit it."


# The catalog keeps these texts on one line, so neither form needs escapes for whitespace.
KOTLIN_ESCAPES = str.maketrans({"\\": "\\\\", '"': '\\"', "$": "\\$"})
ANDROID_ESCAPES = str.maketrans({"\\": "\\\\", '"': '\\"', "'": "\\'", "&": "&amp;", "<": "&lt;", ">": "&gt;"})


def kotlin_string(text: str) -> str:
    return f'"{text.translate(KOTLIN_ESCAPES)}"'


def android_string(text: str) -> str:
    # Android reads a leading @ or ? as a reference to a resource or theme attribute.
    return ("\\" if text.startswith(("@", "?")) else "") + text.translate(ANDROID_ESCAPES)


def morphe_texts(app: App) -> str:
    """Kotlin constants named after the catalog's ids: <PATCH>, and <PATCH>_<OPTION> for its options."""
    entries, classes = [], set()
    for patch in app.view("morphe"):
        values = [(patch.id, "CatalogPatch", {"name": kotlin_string(patch.name),
                                              "description": kotlin_string(patch.description),
                                              "default": str(patch.default).lower()})]
        values += [(f"{patch.id}_{option.id}", "CatalogOption", {"key": kotlin_string(option.key),
                                                               "description": kotlin_string(option.description)})
                   for option in patch.options]
        for name, kind, fields in values:
            classes.add(kind)
            entries.append("\n".join([f"    val {name.upper()} =", f"        {kind}(",
                                      *(f"            {field} = {value}," for field, value in fields.items()),
                                      "        )"]))
    return "\n".join([
        "// SPDX-License-Identifier: AGPL-3.0-or-later",
        f"// {generated(app)}",
        f"package app.edbfi.patches.{app.id}",
        "",
        *(f"import app.edbfi.patches.shared.{name}" for name in sorted(classes)),
        "",
        "internal object Catalog {",
        "\n\n".join(entries),
        "}",
    ]) + "\n"


def reseam_texts(app: App) -> str:
    """String resources named after the catalog's ids: <patch>, <patch>_<option>, and each with _description."""
    lines = []
    for patch in app.view("reseam"):
        texts = [(patch.id, patch.name, patch.description)]
        texts += [(f"{patch.id}_{option.id}", option.title, option.description) for option in patch.options]
        for name, title, description in texts:
            lines += [f'    <string name="{name}">{android_string(title)}</string>',
                      f'    <string name="{name}_description">{android_string(description)}</string>']
    return "\n".join([
        '<?xml version="1.0" encoding="utf-8"?>',
        "<!-- SPDX-License-Identifier: AGPL-3.0-or-later -->",
        f"<!-- {generated(app)} -->",
        "<resources>",
        *lines,
        "</resources>",
    ]) + "\n"


def outputs(app: App) -> dict[Path, str]:
    """Every file generated from the app's catalog, with its text."""
    files = {DOCS / f"{app.id}.md": render(app)}
    if "morphe" in app.ecosystems():
        files[MORPHE / app.id / "Catalog.kt"] = morphe_texts(app)
    if "reseam" in app.ecosystems():
        files[RESEAM / app.id / "patch/src/main/strings/values/strings.xml"] = reseam_texts(app)
    return files


def main() -> None:
    check = sys.argv[1:] == ["--check"]
    if sys.argv[1:] not in ([], ["--check"]):
        sys.exit("Usage: render.py [--check]")
    try:
        catalog = apps()
    except (CatalogError, OSError, KeyError, ValueError) as error:
        sys.exit(f"Catalog check failed: {error}")
    stale = []
    for app in catalog:
        for path, text in outputs(app).items():
            if not check:
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(text)
            elif not path.is_file() or path.read_text() != text:
                stale.append(path.relative_to(ROOT))
    pages = {path.stem for path in DOCS.glob("*.md")}
    extra = pages - {app.id for app in catalog}
    if extra:
        sys.exit(f"Delete docs/ pages without a catalog, or add one: {sorted(extra)}")
    if stale:
        sys.exit(f"Run python3 scripts/catalog/render.py to update {sorted(map(str, stale))}")
    if check:
        print("The files generated from the catalog are up to date.")


if __name__ == "__main__":
    main()
