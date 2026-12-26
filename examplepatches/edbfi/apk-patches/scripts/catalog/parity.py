# SPDX-License-Identifier: AGPL-3.0-or-later
"""Check one ecosystem's built bundle, and the README's column for it, against catalog/.

    parity.py morphe ecosystems/morphe/patches/build/catalog/morphe.json   # written by Morphe's CatalogExportTest
    parity.py reseam ecosystems/reseam/build/reseam/unsigned/edbfi-patches.reseam

Only patches users see count: Morphe's named patches and Reseam's patches that aren't hidden.
"""

import json
import re
import sys
import tomllib
from pathlib import Path
from zipfile import BadZipFile, ZipFile

from catalog import LABELS, ROOT, CatalogError, apps, require


def bundle_option(title, description, default, kind="string", required=True):
    """An option's facts. The catalog's options are all required strings."""
    return {"title": title, "description": description, "default": default, "type": kind, "required": required}


def bundle_patch(name, description, default, options, versions, codes=frozenset(), app=None):
    return {"name": name, "description": description, "default": default, "options": options,
            "versions": versions, "codes": codes, "app": app}


def morphe(export: Path) -> dict[str, dict[str, dict]]:
    """Patches by package, then by name, the key Morphe Manager stores selections under."""
    by_package: dict[str, dict[str, dict]] = {}
    for patch in json.loads(export.read_text())["patches"]:
        options = {
            option["key"]: bundle_option(option["title"] or option["key"], option["description"], option["default"],
                                         "string" if option["type"] == "kotlin.String" else option["type"],
                                         option["required"])
            for option in patch["options"]
        }
        require(bool(patch["compatibility"]), f'Morphe patch {patch["name"]!r} names no app; the catalog lists patches per app')
        for app in patch["compatibility"]:
            patches = by_package.setdefault(app["package"], {})
            require(patch["name"] not in patches, f'{app["package"]}: two patches named {patch["name"]!r}')
            patches[patch["name"]] = bundle_patch(patch["name"], patch["description"], patch["default"], options,
                                                  set(app["versions"]), app=app["app"])
    return by_package


def reseam(bundle: Path) -> dict[str, dict[str, dict]]:
    """Patches by package, then by manifest id, which forms the patch's reference."""
    with ZipFile(bundle) as archive:
        manifest = tomllib.loads(archive.read("manifest.toml").decode())
    by_package: dict[str, dict[str, dict]] = {}
    for patch in manifest["patches"]:
        if patch["hidden"]:
            continue
        compatibility = patch["compatibility"]
        require(compatibility["kind"] == "packages", f'{patch["id"]}: declare app compatibility')
        options = {}
        for option in patch["options"]:
            default = option.get("default_value")
            options[option["key"]] = bundle_option(option["title"], option["description"],
                                                   None if default is None else default["value"],
                                                   option["option_type"], option["required"])
        for target in compatibility["packages"]:
            by_package.setdefault(target["package"], {})[patch["id"]] = bundle_patch(
                patch["name"], patch["description"], patch["enabled_by_default"], options, set(target["versions"]),
                set(target.get("version_codes", [])))
    return by_package


def compare(ecosystem: str, bundle: dict[str, dict[str, dict]]) -> dict[str, int]:
    """Fail on the first fact the bundle and catalog disagree on. Returns each app's patch count."""
    counts = {}
    catalog = [app for app in apps() if ecosystem in app.ecosystems()]
    require(set(bundle) == {app.package for app in catalog},
            f"{LABELS[ecosystem]} patches apps {sorted(bundle)}, the catalog lists {sorted(a.package for a in catalog)}")
    for app in catalog:
        found = bundle[app.package]
        expected = app.view(ecosystem)
        key = (lambda patch: patch.name) if ecosystem == "morphe" else (lambda patch: patch.reseam_id)
        require(set(found) == {key(patch) for patch in expected},
                f"{app.name}: {LABELS[ecosystem]} patches differ from the catalog: "
                f"{sorted(set(found) ^ {key(patch) for patch in expected})}")
        compatibility = app.compatibility(ecosystem)
        versions, codes = set(compatibility["versions"]), set(compatibility.get("codes", []))
        for patch in expected:
            actual = found[key(patch)]
            where = f"{app.name}: {LABELS[ecosystem]} patch {patch.name!r}"
            for field in ("name", "description", "default"):
                require(actual[field] == getattr(patch, field),
                        f"{where}: {field} is {actual[field]!r} in the bundle, {getattr(patch, field)!r} in the catalog")
            require(actual["versions"] == versions, f"{where}: versions {sorted(actual['versions'])}, catalog {sorted(versions)}")
            require(actual["codes"] == codes, f"{where}: version codes {sorted(actual['codes'])}, catalog {sorted(codes)}")
            # Reseam's manifest names no app; Morphe's Compatibility must name it as the catalog does.
            require(ecosystem == "reseam" or actual["app"] == app.name,
                    f"{where}: its compatibility names the app {actual['app']!r}, not {app.name!r}")
            options = {option.key: option for option in patch.options}
            require(set(actual["options"]) == set(options),
                    f"{where}: options {sorted(actual['options'])}, catalog {sorted(options)}")
            for option_key, option in options.items():
                got = actual["options"][option_key]
                for field, value in bundle_option(option.title, option.description, option.default).items():
                    require(got[field] == value,
                            f"{where}: option {option_key!r} {field} is {got[field]!r} in the bundle, {value!r} in the catalog")
        counts[app.package] = len(expected)
    return counts


def readme(ecosystem: str, counts: dict[str, int]) -> None:
    """The README's Supported apps column for this ecosystem links each app's page with its patch count."""
    lines = (ROOT / "README.md").read_text().splitlines()
    require("## Supported apps" in lines, "README: missing ## Supported apps heading")
    start = lines.index("## Supported apps") + 1
    while start < len(lines) and not lines[start].startswith("|"):
        start += 1
    table = []
    for line in lines[start:]:
        if not line.startswith("|"):
            break
        cells = re.split(r"(?<!\\)\|", line.rstrip()[1:])
        if cells[-1] == "":
            cells.pop()
        table.append([cell.strip() for cell in cells])
    require(len(table) >= 2, "README: Supported apps has no complete table")
    header, separator, body = table[0], table[1], table[2:]
    require(all(len(row) == len(header) for row in table), "README: Supported apps rows differ in width")
    require(all(header) and len(set(header)) == len(header), "README: Supported apps header cells must be unique and non-empty")
    require(all(re.fullmatch(r":?-{3,}:?", cell) for cell in separator),
            "README: Supported apps needs a valid separator row")
    columns = [i for i, name in enumerate(header) if name.split()[0] == LABELS[ecosystem]]
    require(header[:2] == ["App", "Package"] and len(columns) == 1,
            f"README: header must start with App, Package and include exactly one {LABELS[ecosystem]} column")
    column = columns[0]
    catalog = {app.package: app for app in apps()}
    linked = {}
    seen = set()
    for row in body:
        match = re.fullmatch(r"`([^`]+)`", row[1])
        require(match is not None, f"README: {row[0]}'s Package must be one `package`")
        package = match.group(1)
        require(package not in seen, f"README: {package} is listed twice")
        seen.add(package)
        if row[column] == "—":
            continue
        match = re.fullmatch(r"\[(\d+) (patch|patches)\]\(docs/([a-z0-9]+)\.md\)", row[column])
        require(match is not None, f"README: {row[0]}'s {LABELS[ecosystem]} cell must be — or [N patches](docs/<app>.md)")
        count, noun, page = match.groups()
        require(package in catalog and catalog[package].id == page and catalog[package].name == row[0],
                f"README: {row[0]} links docs/{page}.md, not its catalog page")
        require((noun == "patch") == (count == "1"), f"README: {row[0]} says {count} {noun}")
        linked[package] = int(count)
    require(linked == counts, f"README: {LABELS[ecosystem]} column counts {linked}, the bundle has {counts}")


def main() -> None:
    if len(sys.argv) != 3 or sys.argv[1] not in ("morphe", "reseam"):
        sys.exit(__doc__)
    ecosystem, path = sys.argv[1], Path(sys.argv[2])
    try:
        bundle = morphe(path) if ecosystem == "morphe" else reseam(path)
        readme(ecosystem, compare(ecosystem, bundle))
    except (BadZipFile, CatalogError, KeyError, OSError, ValueError) as error:
        sys.exit(f"{LABELS[ecosystem]} catalog check failed: {error}")
    print(f"{LABELS[ecosystem]} bundle matches the catalog and the README.")


if __name__ == "__main__":
    main()
