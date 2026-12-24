"""Checks that the App dropdowns in the issue forms and the Patches discussion form
list every app the patches support, and that docs/apps.md and the README's app
counts match those apps. Also checks each form's description against GitHub's
limit: GitHub hides a form whose description is longer than 200 characters,
without any warning.

This compares them with the Compatibility names in the patches, leaving out the
apps build.gradle.kts excludes from the bundle, and with each other.

With --patches-list, it also checks each app's row in docs/apps.md against a
patches-list.json from ./gradlew :patches:generatePatchesList:

- Tested version lists every target, newest first, and marks the experimental
  ones. Text after the version, such as a build number, is kept.
- Patches lists every patch made for that app alone. Patches shared with other
  apps, such as Hide device identifiers, are listed only where a row already
  has them. A row that names a patch the app no longer has is reported.

With --fix, it makes the changes it can instead of reporting them: it adds and
removes app names in the dropdowns, fills in the README's counts, rewrites the
Tested version and Patches cells, and adds a row for a new app under
"## Unsorted", which is reported until the row is moved to its section. A row it
changes gets today's date. The Pull request docs workflow runs it on every pull
request to dev and commits what it changes.

Run from the repository root: python3 .github/scripts/check_issue_forms.py
[--patches-list patches-list.json] [--fix]
"""

import argparse
import datetime
import fnmatch
import json
import re
import sys
from pathlib import Path

FORMS = [Path(".github/ISSUE_TEMPLATE/0-version-or-build.yml"), Path(".github/ISSUE_TEMPLATE/1-bug-report.yml"),
         Path(".github/DISCUSSION_TEMPLATE/patches.yml")]


def excluded_globs():
    text = Path("patches/build.gradle.kts").read_text()
    block = re.search(r"kotlin\.exclude\((.*?)\)", text, re.S)
    return re.findall(r'"([^"]+)"', block.group(1)) if block else []


def patched_apps():
    """The apps this source patches. Android TV apps, named "... (Android TV)",
    are in tv-stream-patches."""
    globs = excluded_globs()
    names = set()
    for path in Path("patches/src/main/kotlin").rglob("*.kt"):
        if any(fnmatch.fnmatch(path.as_posix(), glob) for glob in globs):
            continue
        names.update(re.findall(r'Compatibility\(\s*name\s*=\s*"([^"]+)"', path.read_text()))
    return {name for name in names if not name.endswith("(Android TV)")}


def form_apps(form):
    text = form.read_text()
    block = re.search(r"id: app\n(.*?)(?=\n  - type:)", text, re.S)
    if not block:
        return None
    return [o for o in re.findall(r'^\s+- "([^"]+)"', block.group(1), re.M) if not o.startswith("Other")]


def description_problems():
    """GitHub accepts a form description of 3 to 200 characters and hides the form otherwise."""
    problems = []
    for form in sorted(Path(".github/ISSUE_TEMPLATE").glob("*.yml")):
        if form.name == "config.yml":
            continue
        line = re.search(r"^description: (.*)$", form.read_text(), re.M)
        if not line:
            problems.append(f"{form}: no description")
            continue
        text = line.group(1).strip()
        if len(text) >= 2 and text[0] == text[-1] and text[0] in "\"'":
            text = text[1:-1]
        if not 3 <= len(text) <= 200:
            problems.append(f"{form}: the description is {len(text)} characters; GitHub hides a form "
                            "unless it has 3 to 200")
    return problems


def apps_md_rows():
    """{section: [app names]} from the tables in docs/apps.md."""
    sections, section = {}, None
    for line in Path("docs/apps.md").read_text().splitlines():
        heading = re.match(r"## (\S.*)$", line)
        if heading:
            section = heading.group(1)
            sections[section] = []
            continue
        row = re.match(r"\| ([^|]+?) \|", line)
        if section and row and not line.startswith(("| App |", "|---")):
            # "Disney+ (also on Android TV)" is the Disney+ app.
            sections[section].append(re.sub(r" \(also on Android TV\)$", "", row.group(1)))
    return sections


def doc_problems(apps):
    """docs/apps.md has a row for every app, and the README's counts match it."""
    problems = []
    sections = apps_md_rows()
    rows = [name for names in sections.values() for name in names]
    for name in sorted(apps - set(rows), key=str.lower):
        problems.append(f"docs/apps.md: no row for \"{name}\"")
    readme = Path("README.md").read_text()
    badge = re.search(r"badge/apps-(\d+)-", readme)
    if not badge or int(badge.group(1)) != len(apps):
        problems.append(f"README.md: the apps badge should say {len(apps)}")
    for section, names in sections.items():
        if section == UNSORTED:
            continue
        count = re.search(rf"\| \[{re.escape(section)}\]\(docs/apps\.md#[^)]+\) \| (\d+) \|", readme)
        if not count:
            problems.append(f"README.md: the Apps table has no {section} row")
        elif int(count.group(1)) != len(names):
            problems.append(f"README.md: {section} should say {len(names)}, as docs/apps.md lists")
    return problems


def form_problems(apps):
    problems = []
    for form in FORMS:
        options = form_apps(form)
        if options is None:
            problems.append(f"{form}: no App dropdown found")
            continue
        for name in sorted(apps - set(options), key=str.lower):
            problems.append(f"{form}: missing \"{name}\"")
        for name in sorted(set(options) - apps, key=str.lower):
            problems.append(f"{form}: lists \"{name}\", which no patch supports")
        if options != sorted(options, key=str.lower):
            problems.append(f"{form}: the App options are not in alphabetical order")
    return problems


# ---------------------------------------------------------------------------
# docs/apps.md against patches-list.json

UNSORTED = "Unsorted"
ANDROID_TV_ROW = " (also on Android TV)"
# A note after a patch or version: "(experimental)", "(off by default)",
# "(experimental, off by default)", or "(1.8.62.1 only)".
NOTE = re.compile(r"\s*\(((?:experimental|off by default|[\w.]+ only)(?:, (?:experimental|off by default|[\w.]+ only))*)\)$")


def version_key(version):
    """Sorts 10.48.0 above 10.9.0, and 5.25.0-1326 by its numbers."""
    return [(0, int(part), "") if part.isdigit() else (1, 0, part) for part in re.split(r"[.\-+ ]", version)]


def load_patch_list(path):
    """{app name: {"targets": {version: experimental}, "any": bool,
    "apk": "APKM" or "APK", "patches": {patch name: (default, shared, experimental)}}}
    for the phone apps, plus the set of patches that work on any app."""
    patches = json.loads(Path(path).read_text())["patches"]
    apps, universal = {}, set()
    for patch in patches:
        compatible = [c for c in (patch.get("compatiblePackages") or []) if not c["name"].endswith("(Android TV)")]
        if patch.get("compatiblePackages") is None:
            universal.add(patch_name(patch["name"]))
        names = {c["name"] for c in compatible}
        for c in compatible:
            app = apps.setdefault(c["name"], {"targets": {}, "any": False, "apk": c.get("apkFileType"), "patches": {}})
            if not c.get("targets"):
                app["any"] = True
            for target in c.get("targets") or []:
                version = target["version"]
                if version is None:
                    app["any"] = True
                    continue
                app["targets"][version] = app["targets"].get(version, False) or bool(target.get("isExperimental"))
            # "Skip ads (experimental)" in the code is "Skip ads" with a note in the docs.
            experimental = "experimental" in (NOTE.search(patch["name"]) or [None, ""])[1]
            app["patches"][patch_name(patch["name"])] = (patch.get("default", True), len(names) > 1, experimental)
    return apps, universal


def patch_entry(name, default, experimental):
    """A patch as the Patches cell lists it, such as
    "Auto-skip (experimental, off by default)"."""
    notes = (["experimental"] if experimental else []) + ([] if default else ["off by default"])
    return name + (f" ({', '.join(notes)})" if notes else "")


def split_cell(cell):
    return [entry.strip() for entry in cell.split("<br>") if entry.strip()]


def patch_name(entry):
    return NOTE.sub("", entry).strip()


VERSION_ENTRY = re.compile(r"`([^`]+)`((?:\s*\([^)]*\))?)")


def sync_versions(cell, targets):
    """The Tested version cell for these targets, newest first. A version that
    is still a target keeps its text and notes, such as Netflix's build numbers
    or "(beta)". Targets match on their first word, so "6.33" in the docs is
    the target "6.33 PROD"."""
    by_word = {}
    for version, experimental in targets.items():
        word = version.split()[0]
        by_word[word] = (by_word.get(word, (version,))[0], experimental or by_word.get(word, (0, False))[1])
    kept = {}
    for text, note in VERSION_ENTRY.findall(cell):
        word = text.split()[0]
        if word in by_word:
            kept[word] = (text, [n for n in re.findall(r"\(([^)]*)\)", note) if n != "experimental"])
    entries = []
    for word in sorted(by_word, key=version_key, reverse=True):
        version, experimental = by_word[word]
        text, notes = kept.get(word, (version, []))
        notes = notes + (["experimental"] if experimental else [])
        entries.append(f"`{text}`" + "".join(f" ({note})" for note in notes))
    return "<br>".join(entries)


def sync_patches(cell, patches, universal):
    """(new cell, problems). Adds the app's own patches that the cell lacks,
    each among the patches that are on or off by default like it, in
    alphabetical order. Reports an entry that is not one of the app's patches."""
    entries = split_cell(cell)
    names = [patch_name(entry) for entry in entries]
    problems = []
    for i, (entry, name) in enumerate(zip(entries, names)):
        if name not in patches and name not in universal:
            problems.append(f"lists \"{name}\", which is not one of its patches")
        elif name in patches and patches[name][0] == ("off by default" in entry):
            state = "is on by default" if patches[name][0] else "is off by default"
            problems.append(f"\"{name}\" {state}, which the row does not say")
        if name in patches and patches[name][2] and "experimental" not in entry[len(name):]:
            problems.append(f"\"{name}\" is experimental, which the row does not say")
            note = NOTE.search(entry)
            entries[i] = name + f" (experimental{', ' + note.group(1) if note else ''})"
    for name in sorted((n for n, (default, shared, _) in patches.items() if not shared and n not in names), key=str.lower):
        default, _, experimental = patches[name]
        off = not default
        entry = patch_entry(name, default, experimental)
        group = [i for i, e in enumerate(entries) if ("off by default" in e) == off]
        later = [i for i in group if patch_name(entries[i]).lower() > name.lower()]
        if later:
            at = later[0]
        elif group:
            at = group[-1] + 1
        else:
            at = len(entries) if off else 0
        entries.insert(at, entry)
        names.insert(at, name)
    return "<br>".join(entries), problems


def new_row(name, app):
    own = {n: p for n, p in app["patches"].items() if not p[1]}
    patches = [patch_entry(n, True, own[n][2]) for n in sorted((n for n in own if own[n][0]), key=str.lower)]
    patches += [patch_entry(n, False, own[n][2]) for n in sorted((n for n in own if not own[n][0]), key=str.lower)]
    versions = sync_versions("", app["targets"]) if app["targets"] else "Any"
    source = "Any" if app["apk"] == "APK" else "Google Play, or a full bundle"
    return f"| {name} | {'<br>'.join(patches)} | {versions} | {source} | {today()} |"


def today():
    return datetime.date.today().strftime("%m/%d/%y")


def apps_md_against(apps, universal, fix):
    """Problems in docs/apps.md's rows, and the file rewritten when fix is set."""
    path = Path("docs/apps.md")
    lines = path.read_text().split("\n")
    problems, seen = [], set()
    for i, line in enumerate(lines):
        if not line.startswith("| ") or line.startswith(("| App |", "|---")):
            continue
        cells = line.split("|")
        if len(cells) < 7:
            continue
        name = cells[1].strip()
        app_name = name[:-len(ANDROID_TV_ROW)] if name.endswith(ANDROID_TV_ROW) else name
        app = apps.get(app_name)
        if app is None:
            continue
        seen.add(app_name)
        changed = False
        if app["targets"] and not app["any"]:
            versions = sync_versions(cells[3], app["targets"])
            if versions != cells[3].strip():
                problems.append(f"docs/apps.md: \"{app_name}\" should list {versions.replace('<br>', ', ')}")
                cells[3] = f" {versions} "
                changed = True
        patches, issues = sync_patches(cells[2], app["patches"], universal)
        problems += [f"docs/apps.md: \"{app_name}\" {issue}" for issue in issues]
        if patches != cells[2].strip():
            listed = {patch_name(entry) for entry in split_cell(cells[2])}
            added = sorted(e for e in split_cell(patches) if patch_name(e) not in listed)
            if added:
                problems.append(f"docs/apps.md: \"{app_name}\" does not list {', '.join(added)}")
            cells[2] = f" {patches} "
            changed = True
        if changed:
            cells[-2] = f" {today()} "
            lines[i] = "|".join(cells)
    missing = sorted(set(apps) - seen, key=str.lower)
    if missing and fix:
        while lines and lines[-1] == "":
            lines.pop()
        if f"## {UNSORTED}" not in lines:
            lines += ["", f"## {UNSORTED}", "", "| App | Patches | Tested version | Get it from | Last updated |",
                      "|-----|---------|----------------|-------------|--------------|"]
        # The Unsorted table is last, so new rows go at the end of the file.
        lines += [new_row(name, apps[name]) for name in missing]
        lines.append("")
    if fix:
        path.write_text("\n".join(lines))
    return problems


def fix_forms(apps):
    for form in FORMS:
        text = form.read_text()
        # The options end at an "Other" option, the dropdown's validations, or the
        # next field. The Patches discussion form has no "Other" option, so its
        # validations must stop the match too, or the rewrite would drop them.
        block = re.search(r"(id: app\n.*?options:\n)(.*?)(?=\n\s+- \"Other|\n    validations:|\n  - type:)",
                          text, re.S)
        if not block:
            continue
        indent = re.match(r"(\s+)- ", block.group(2)).group(1)
        options = "\n".join(f'{indent}- "{name}"' for name in sorted(apps, key=str.lower))
        form.write_text(text[:block.start(2)] + options + text[block.end(2):])


def fix_readme(apps):
    path = Path("README.md")
    readme = path.read_text()
    readme = re.sub(r"\[!\[\d+ supported apps\]\(https://img\.shields\.io/badge/apps-\d+-",
                    f"[![{len(apps)} supported apps](https://img.shields.io/badge/apps-{len(apps)}-", readme)
    for section, names in apps_md_rows().items():
        readme = re.sub(rf"(\| \[{re.escape(section)}\]\(docs/apps\.md#[^)]+\) \| )\d+( \|)",
                        rf"\g<1>{len(names)}\g<2>", readme)
    path.write_text(readme)


def main():
    parser = argparse.ArgumentParser(description="Checks the issue forms, docs/apps.md, and the README.")
    parser.add_argument("--patches-list", help="a patches-list.json to check docs/apps.md's rows against")
    parser.add_argument("--fix", action="store_true", help="make the changes instead of reporting them")
    args = parser.parse_args()
    apps = patched_apps()
    if args.patches_list:
        listed, universal = load_patch_list(args.patches_list)
        listed = {name: app for name, app in listed.items() if name in apps}
        found = apps_md_against(listed, universal, args.fix)
        problems_from_list = apps_md_against(listed, universal, False) if args.fix else found
        if args.fix:
            for problem in found:
                if problem not in problems_from_list:
                    print(f"fixed: {problem}")
    else:
        problems_from_list = []
    if args.fix:
        fix_forms(apps)
        fix_readme(apps)
    problems = doc_problems(apps) + description_problems() + form_problems(apps) + problems_from_list
    if UNSORTED in apps_md_rows():
        problems.append(f"docs/apps.md: move the apps under \"## {UNSORTED}\" into their sections, "
                        "and fill in their Get it from")
    for problem in problems:
        print(problem)
    if problems:
        sys.exit(1)
    print(f"The issue forms, docs/apps.md, and the README list all {len(apps)} apps.")


if __name__ == "__main__":
    main()
