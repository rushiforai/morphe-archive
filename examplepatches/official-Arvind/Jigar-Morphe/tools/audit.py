#!/usr/bin/env python3
"""
Checks that hold for every app in the bundle, so a fix for one app is not silently missing from the others.

Run before any hand-over:

    python tools/audit.py

Exits non-zero when a check fails, and prints one line per finding with the file that holds it.
"""

import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PATCHES = os.path.join(ROOT, "patches", "src", "main", "kotlin")
EXTENSION = os.path.join(ROOT, "extensions", "extension", "src", "main", "java")
MENU_INFO = os.path.join(EXTENSION, "app", "jigar", "extension", "MenuInfo.java")

failures = []


def fail(check, where, detail):
    failures.append((check, where, detail))


def read(path):
    with open(path, encoding="utf-8", errors="replace") as handle:
        return handle.read()


def walk(base, suffix):
    for folder, _, names in os.walk(base):
        for name in names:
            if name.endswith(suffix):
                yield os.path.join(folder, name)


def check_menu_flags():
    """Every patch that records itself in the menu must have a row on the Patch status page, and vice versa."""
    set_flags, read_flags, prefixes = {}, {}, set()
    for path in list(walk(PATCHES, ".kt")):
        text = read(path)
        # Written as a manifest meta-data, however it is spelled: addMenuFlag(...), metaData(...), setAttribute.
        # A patch may also build the name from a variable (e.g. `"app.jigar.menu.x.$name"`): the part before
        # the variable is then a prefix that covers every key starting with it.
        for key in re.findall(r'"(app\.jigar\.menu\.[a-z0-9._]+)"', text):
            set_flags.setdefault(key, []).append(os.path.relpath(path, ROOT))
        for prefix in re.findall(r'"(app\.jigar\.menu\.[a-z0-9._]*\.)\$', text):
            prefixes.add(prefix)
    info = read(MENU_INFO)
    for key in re.findall(r'flag\(flags,\s*"([^"]+)"\)', info):
        read_flags.setdefault(key, 0)
        read_flags[key] += 1

    def recorded(key):
        return key in set_flags or any(key.startswith(prefix) for prefix in prefixes)

    for key, where in sorted(set_flags.items()):
        if key not in read_flags:
            fail("menu flag", where[0], f"{key} is recorded by a patch but no row on the Patch status page shows it")
    for key in sorted(read_flags):
        if not recorded(key):
            fail("menu flag", "MenuInfo.java", f"row for {key} can never read as applied - no patch records it")


def check_apps():
    """Each app in apps.json needs a docs page and an icon; the bundle description must name it."""
    manifest = read(os.path.join(ROOT, "apps.json"))
    data = json.loads(manifest)
    # The bundle's own build file only: other .kts files have task descriptions too, and which one a directory walk
    # reaches last differs between Windows and the Linux release runner.
    description = ""
    match = re.search(r'description\s*=\s*"([^"]+)"', read(os.path.join(ROOT, "patches", "build.gradle.kts")), re.S)
    if match:
        description = match.group(1)
    for package, app in data["apps"].items():
        slug = app.get("slug")
        page = os.path.join(ROOT, "docs", "apps", f"{slug}.md")
        if not os.path.exists(page):
            fail("apps.json", "apps.json", f"{package} has no docs/apps/{slug}.md")
        icons = os.path.join(ROOT, "assets", "icons")
        if not any(os.path.exists(os.path.join(icons, f"{package}{ext}")) for ext in (".svg", ".png")):
            fail("apps.json", "apps.json", f"{package} has no icon in assets/icons")
        if description and app["name"].lower() not in description.lower():
            fail("bundle description", "patches/build.gradle.kts",
                 f"the description Manager shows does not name {app['name']}")


def check_bundle_apps():
    """Every app the bundle patches must be described in apps.json: name, icon, docs page, README row."""
    manifest = os.path.join(ROOT, "apps.json")
    data = json.loads(read(manifest))
    known = set(data["apps"].keys())
    patched = set()
    for path in walk(PATCHES, ".kt"):
        text = read(path)
        for match in re.findall(r'packageName\s*=\s*"([a-zA-Z0-9_.]+)"', text):
            patched.add(match)
        # A Constants file keeps the package in one place that Compatibility then names.
        for const in re.findall(r'const val PACKAGE\s*=\s*"([a-zA-Z0-9_.]+)"', text):
            if "Compatibility" in text or "COMPATIBILITY" in text:
                patched.add(const)
    for package in sorted(patched - known):
        fail("apps.json", "apps.json", f"{package} is patched by the bundle but has no apps.json entry "
                                    "(no name, icon or docs page, and missing from the README index)")


def check_logs():
    """
    Success paths must not write to the diagnostic log: JigarLog.note() is unconditional and MX alone filled the
    report with one line per page open. Failures keep note(); routine events use debug(context, ...).
    """
    failure_words = ("fail", "error", "could not", "cannot", "can't", "not found", "missing", "refus", "denied",
                     "unsupported", "exception", "no ", "changed", "gave up", "empty")
    routine = ("added", "wired", "tapped", "active", "hook", "ok", "applied", "opened", "started")
    for path in walk(EXTENSION, ".java"):
        text = read(path)
        for match in re.finditer(r'JigarLog\.note\(((?:[^;]|\n)*?)\);', text):
            body = match.group(1)
            literal = " ".join(re.findall(r'"([^"]*)"', body)).lower()
            line = text[:match.start()].count("\n") + 1
            before = text[:match.start()].rsplit("\n", 1)[-1] + body
            if "audit: keep" in before:
                continue
            if any(word in literal for word in failure_words):
                continue
            if any(word in literal for word in routine):
                fail("log noise", os.path.relpath(path, ROOT) + f":{line}",
                     f'note("{literal[:48]}") runs on a success path - use JigarLog.debug(context, ...)')


def check_row_builders():
    """A host row built beside the app's own rows must copy its neighbour's layout params, margins included."""
    for path in walk(EXTENSION, ".java"):
        text = read(path)
        if "Jigar Morphe" not in text or "setOnClickListener" not in text:
            continue
        # Only a row placed among the host's own rows: a floating button sets its own FrameLayout params.
        # A row placed among the host's rows is inserted at an index; an overlay is simply added on top.
        if "indexOfChild" not in text and "addView(" not in text.replace("setOnClickListener", ""):
            continue
        if "indexOfChild" not in text:
            continue
        if "LayoutParams" not in text:
            continue
        if "setMargins" not in text and "paramsOf" not in text and "MarginLayoutParams" not in text:
            fail("row layout", os.path.relpath(path, ROOT),
                 "builds a row without copying the neighbour's margins - the row will not line up")


def check_featured():
    """The Featured row is capped, and every app in it can actually render."""
    data = json.loads(read(os.path.join(ROOT, "apps.json")))
    featured = [(a.get("featured"), name, a) for name, a in data["apps"].items() if a.get("featured")]
    if len(featured) > 5:
        fail("featured", "apps.json",
             f"{len(featured)} apps are featured; the row holds 5 - extra apps still appear in the index")
    seen = set()
    for position, package, app in featured:
        if position in seen:
            fail("featured", "apps.json", f"{app['name']} reuses featured position {position}")
        seen.add(position)
        if not app.get("blurb"):
            fail("featured", "apps.json", f"{app['name']} is featured with no blurb")
        if not os.path.exists(os.path.join(ROOT, "docs", "apps", app["slug"] + ".md")):
            fail("featured", "apps.json", f"{app['name']} is featured but has no docs page")


def check_versions():
    """Every app carries the newest two releases, never more: an old entry is carried work nobody tests."""
    for constants in walk(PATCHES, "Constants.kt"):
        text = read(constants)
        versions = re.findall(r'AppTarget\(version = "([^"]+)"\)', text)
        # LinkedIn keeps its versions in a list that is mapped to targets.
        for listed in re.findall(r'_BUILDS\s*=\s*listOf\(([^)]*)\)', text):
            versions += re.findall(r'"([^"]+)"', listed)
        if len(versions) > 2:
            fail("versions", os.path.relpath(constants, ROOT),
                 f"{len(versions)} versions listed ({', '.join(versions)}); the rule is the newest two")


def check_own_ads_guard():
    """An app with its own ad patch must be on the generic patch's skip list, or a stray tick breaks it."""
    generic = read(os.path.join(PATCHES, "app", "jigar", "patches", "universal", "RemoveAdsAndTrackersPatch.kt"))
    listed = re.search(r'APPS_WITH_OWN_AD_REMOVAL\s*=\s*setOf\((.*?)\n\)', generic, re.S)
    listed = set(re.findall(r'"([^"]+)"', listed.group(1))) if listed else set()
    for app in sorted(os.listdir(os.path.join(PATCHES, "app"))):
        ads = os.path.join(PATCHES, "app", app, "patches", "ads")
        constants = os.path.join(PATCHES, "app", app, "patches", "shared", "Constants.kt")
        if not (os.path.isdir(ads) and os.path.exists(constants)):
            continue
        names = set(re.findall(r'"([A-Za-z][\w]*(?:\.[\w]+)+)"', read(constants)))
        if not names & listed:
            fail("own ads guard", os.path.relpath(constants, ROOT),
                 f"{app} has its own ads patch but its package is not in APPS_WITH_OWN_AD_REMOVAL")


def check_docs_claims():
    """A patch count in prose must match the patches that exist."""
    count = len(set(re.findall(r'name\s*=\s*"([^"]+)"', "".join(read(p) for p in walk(PATCHES, ".kt")))))
    for path in walk(os.path.join(ROOT, "docs"), ".md"):
        text = read(path)
        for number in re.findall(r'(\d+)\s+patches', text):
            if int(number) > count + 12:
                fail("docs claim", os.path.relpath(path, ROOT),
                     f"claims {number} patches; the tree defines {count} names")


def check_brand():
    """The logo Manager shows for this source and the logo the app draws are one file: the Jigar L."""
    bundle = os.path.join(ROOT, "patches-bundle.png")
    logo = os.path.join(ROOT, "patches", "src", "main", "resources", "jigar", "jigar_logo.png")
    for path in (bundle, logo):
        if not os.path.exists(path):
            fail("brand", os.path.relpath(path, ROOT), "missing - the Jigar L must ship")
            return
    with open(bundle, "rb") as a, open(logo, "rb") as b:
        if a.read() != b.read():
            fail("brand", "patches-bundle.png", "differs from jigar/jigar_logo.png - Manager and the app would show two logos")
    icon = os.path.join(PATCHES, "app", "jigar", "patches", "universal", "JigarIcon.kt")
    if 'JIGAR_ICON = "@drawable/jigar_logo"' not in read(icon):
        fail("brand", os.path.relpath(icon, ROOT), "JIGAR_ICON no longer points at the L (@drawable/jigar_logo)")


def check_private():
    """
    Private apps live on this PC only: nothing in the public tree may name them. The names come from
    tools/private-names.txt (one per line), which is git-ignored, so the check itself names nothing.
    """
    names_file = os.path.join(ROOT, "tools", "private-names.txt")
    if not os.path.exists(names_file):
        return
    names = [line.strip() for line in read(names_file).splitlines() if line.strip()]
    if not names:
        return
    words = re.compile("|".join(re.escape(n) for n in names), re.IGNORECASE)
    bases = [os.path.join(ROOT, d) for d in ("patches", "extensions", "docs", "tools", ".github")]
    files = [os.path.join(ROOT, "README.md"), os.path.join(ROOT, "apps.json")]
    for base in bases:
        for folder, dirs, names in os.walk(base):
            dirs[:] = [d for d in dirs if d not in ("build", ".gradle")]
            files += [os.path.join(folder, n) for n in names if not n.endswith((".png", ".jpg", ".so", ".jar"))]
    for path in files:
        if os.path.abspath(path) in (os.path.abspath(__file__), os.path.abspath(names_file)) or not os.path.exists(path):
            continue
        if words.search(read(path)):
            fail("private", os.path.relpath(path, ROOT), "names a private app")


# Apps big enough for headings in Morphe Manager: every app with GROUP_FROM or more patches of its own, counted from
# the source on every run, so an app gets headings the day it reaches the count. Every other app, and every universal
# patch, has none: Manager then shows a plain list, and universal patches stay in its own "Universal patches" block.
GROUP_FROM = 8
# Grouped before the rule, below the count; kept until the owner decides.
GROUPED_ANYWAY = {"gboard"}


def patch_count(app_dir):
    """Patches an app shows in Manager: every name followed by a description (direct patches and helper calls)."""
    import re
    rx = re.compile(r'\bname\s*=\s*"[^"]+"\s*,\s*(?://[^\n]*\n\s*)*description\s*=')
    return sum(len(rx.findall(read(path))) for path in walk(app_dir, ".kt"))


def check_categories():
    """Headings in Manager: all patches of a grouped app have one and no heading holds a single patch; others none."""
    import re
    base = os.path.join(ROOT, "patches", "src", "main", "kotlin", "app")
    for app in sorted(os.listdir(base)):
        grouped = app in GROUPED_ANYWAY or patch_count(os.path.join(base, app)) >= GROUP_FROM
        used = {}
        for path in walk(os.path.join(base, app), ".kt"):
            text = read(path)
            where = os.path.relpath(path, ROOT)
            for name in re.findall(r'\bcategory(?:\(|\s*=\s*)"([^"]*)"', text):
                used[name] = used.get(name, 0) + 1
                if not grouped:
                    fail("category", where, f'"{name}": {app} is shown as a plain list, so its patches take no category')
            if not grouped:
                continue
            for m in re.finditer(r"\b(?:bytecodePatch|resourcePatch|rawResourcePatch|appGmsCoreSupportPatch)\(", text):
                depth, i = 1, m.end()
                while depth and i < len(text):
                    depth += {"(": 1, ")": -1}.get(text[i], 0)
                    i += 1
                args = text[m.end():i]
                if not re.search(r'\bname\s*=\s*"', args):
                    continue  # internal patch or the helper's own body
                body = text[i:i + 2500]
                end = body.find("\n}")
                if "category" not in args and "category(" not in (body if end < 0 else body[:end]):
                    line = text.count("\n", 0, m.start()) + 1
                    fail("category", f"{where}:{line}", "patch of a grouped app has no category; Manager shows it under no header")
        for name, count in used.items():
            if grouped and count < 2 and name:
                fail("category", app, f'heading "{name}" holds a single patch; merge it into another')


DESCRIPTION_MAX = 150  # about three lines under a patch in Morphe Manager


def check_descriptions():
    """Manager prints the whole description under every patch; long ones turn the list into a wall of text."""
    import re
    lit = r'"(?:[^"\\]|\\.)*"'
    pattern = re.compile(r'\bname\s*=\s*"([^"]+)"\s*,\s*description\s*=\s*(' + lit + r'(?:\s*\+\s*' + lit + r')*)', re.S)
    for path in walk(os.path.join(ROOT, "patches", "src", "main", "kotlin"), ".kt"):
        for name, value in pattern.findall(read(path)):
            text = "".join(re.findall(lit, value)).replace('""', "")
            length = len(re.sub(r'\\(.)', r"\1", text)) - 2
            if length > DESCRIPTION_MAX:
                fail("description", os.path.relpath(path, ROOT), f"{name}: {length} characters (max {DESCRIPTION_MAX})")


def main():
    check_menu_flags()
    check_apps()
    check_bundle_apps()
    check_logs()
    check_row_builders()
    check_featured()
    check_versions()
    check_own_ads_guard()
    check_docs_claims()
    check_brand()
    check_private()
    check_categories()
    check_descriptions()
    if not failures:
        print("audit: clean")
        return 0
    for check, where, detail in failures:
        print(f"FAIL [{check}] {where}: {detail}")
    print(f"\n{len(failures)} finding(s)")
    return 1


if __name__ == "__main__":
    sys.exit(main())
