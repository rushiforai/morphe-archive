# /// script
# requires-python = ">=3.10"
# dependencies = ["pyyaml"]
# ///
"""Writes the documentation site's pages from what the repository already holds.

Nothing here is a second copy of anything. The patches, their descriptions, defaults and
options come from `patches-list.json`, which each release generates from the bundle. What each
patch does in detail comes from its own page in `docs/patches/` where it has one, and from the
README's "What the patches do" section where it does not yet; the help pages are `docs/help/` as
they are. This script only arranges them into pages, so the site cannot say
something the README does not.

    uv run docs/site/generate.py            # writes docs/site/build/
    uv run --with zensical zensical serve -f docs/site/build/mkdocs.yml

Every patch has a page of its own, under its category's page. Patches that belong together can
be gathered under a group of their own with `docs/patches/groups.yml`; the group's page sits in
the category, and its patches' pages beneath it.
"""

from __future__ import annotations

import json
import os
import re
import shutil
import subprocess
import sys

from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import settings_section  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
BUILD = ROOT / "docs" / "site" / "build"
OUT = BUILD / "src"
REPOSITORY = "https://github.com/RashKash103/sync-up"

#: Category as `patches-list.json` writes it -> (page, the README's heading for it).
CATEGORIES: dict[str, tuple[str, str]] = {}


def slug(text: str) -> str:
    """The anchor the README gives a patch: its name, lower case, words joined by hyphens."""
    return re.sub(r"[^a-z0-9]+", "-", re.sub(r"['’]", "", text.lower())).strip("-")


def readme_sections(readme: str) -> dict[str, str]:
    """`## ` headings of the README, each to its body, keyed by the heading without emoji."""
    sections: dict[str, str] = {}
    current, lines = None, []
    for line in readme.splitlines():
        heading = re.match(r"^## (.*)$", line)
        if heading:
            if current is not None:
                sections[current] = "\n".join(lines).strip("\n")
            current = re.sub(r"^[^\w]+", "", heading.group(1)).strip()
            lines = []
        elif current is not None:
            lines.append(line)
    if current is not None:
        sections[current] = "\n".join(lines).strip("\n")
    return sections


def detailed_entries(readme: str) -> tuple[str, dict[str, str], dict[str, str], dict[str, str]]:
    """The "What the patches do" section, split up.

    Returns its introduction, each category's introduction (by heading), each patch's text (by
    anchor), and each patch's category heading (by anchor).
    """
    start = readme.index("### What the patches do")
    end = readme.index("\n## ", start)
    section = readme[start:end].splitlines()[1:]

    intro: list[str] = []
    category_intros: dict[str, list[str]] = {}
    entries: dict[str, list[str]] = {}
    category_of: dict[str, str] = {}
    category, entry = None, None
    for line in section:
        heading = re.match(r"^#### (.*)$", line)
        if heading:
            category, entry = heading.group(1).strip(), None
            category_intros[category] = []
            continue
        start_of_entry = re.match(r'^- <a name="([^"]+)"></a>(.*)$', line)
        if start_of_entry:
            entry = start_of_entry.group(1)
            entries[entry] = [start_of_entry.group(2)]
            category_of[entry] = category
            continue
        if entry is not None and (line.startswith("  ") or not line.strip()):
            entries[entry].append(line[2:] if line.startswith("  ") else line)
            continue
        entry = None
        if category is None:
            intro.append(line)
        else:
            category_intros[category].append(line)

    def tidy(lines: list[str]) -> str:
        return "\n".join(lines).strip("\n")

    texts = {}
    for anchor, lines in entries.items():
        first = lines[0]
        # "**Name** — what it does" loses the name, which the page heads the entry with.
        # The name, and what follows it in brackets: a note, or the link to this very page.
        first = re.sub(r"^\*\*[^*]+\*\*\s*(\((?:\[[^\]]*\]\([^)]*\)|[^)])*\)\s*)?[—-]\s*", "",
                       first)
        texts[anchor] = tidy([first] + lines[1:])
    return (
        tidy(intro),
        {name: tidy(lines) for name, lines in category_intros.items()},
        texts,
        category_of,
    )


def alerts(markdown: str) -> str:
    """GitHub's `> [!NOTE]` alerts as the site's admonitions."""
    out, lines, i = [], markdown.splitlines(), 0
    while i < len(lines):
        alert = re.match(r"^> \[!(NOTE|TIP|IMPORTANT|WARNING|CAUTION)\]\s*$", lines[i])
        if not alert:
            out.append(lines[i])
            i += 1
            continue
        kind = {"IMPORTANT": "info", "CAUTION": "danger"}.get(alert.group(1),
                                                              alert.group(1).lower())
        out.append(f"!!! {kind}")
        out.append("")
        i += 1
        while i < len(lines) and lines[i].startswith(">"):
            out.append("    " + lines[i][1:].lstrip())
            i += 1
    return "\n".join(out)


def links(markdown: str, anchors: dict[str, str], page: str) -> str:
    """Rewrites the README's own links for the page at `page` (a path under the site's root).

    `anchors` maps an anchor the README links to onto the Markdown file, and the place in it,
    where that now lives; links are written relative to the page, which the site resolves.
    """
    here = os.path.dirname(page)

    def to(target: str) -> str:
        path, _, fragment = target.partition("#")
        relative = os.path.relpath(path, here or ".") if path else ""
        return relative + ("#" + fragment if fragment else "")

    def fix(match: re.Match) -> str:
        text, target = match.group(1), match.group(2)
        if target.startswith("#"):
            name = target[1:]
            if name in anchors:
                return f"[{text}]({to(anchors[name])})"
            return match.group(0)
        if target.startswith("docs/help/") and target.endswith(".md"):
            return f"[{text}]({to('help/' + Path(target).name)})"
        # A file of the repository's own, such as LICENSE, is shown on GitHub. A link between
        # the site's own pages looks the same, so only a file that exists here is sent there.
        if (re.match(r"^[\w./-]+$", target) and not target.startswith("http")
                and (ROOT / target).is_file()):
            return f"[{text}]({REPOSITORY}/blob/dev/{target})"
        return match.group(0)

    return re.sub(r"(?<!!)\[([^\]]+)\]\(([^)\s]+)\)", fix, markdown)


def split_front(text: str) -> tuple[dict, str]:
    """A page's front matter and its body."""
    import yaml

    front: dict = {}
    if text.startswith("---"):
        _, matter, text = text.split("---", 2)
        front = yaml.safe_load(matter) or {}
    return front, text.strip()


def own_page(anchor: str) -> tuple[dict, str] | None:
    """A patch's own page in docs/patches/, as its front matter and its body, or None where it
    has none yet."""
    import yaml

    page = ROOT / "docs" / "patches" / f"{anchor}.md"
    if not page.exists():
        return None
    text = page.read_text(encoding="utf-8")
    front: dict = {}
    if text.startswith("---"):
        _, matter, text = text.split("---", 2)
        front = yaml.safe_load(matter) or {}
    return front, text.strip()


def options_table(options: list[dict]) -> str:
    if not options:
        return ""
    rows = ["| Option | What it does | Default |", "| --- | --- | --- |"]
    for option in options:
        title = option.get("title") or option.get("key", "")
        description = (option.get("description") or "").replace("\n", " ").replace("|", "\\|")
        default = option.get("default")
        shown = "—" if default in (None, "") else f"`{default}`"
        rows.append(f"| {title} | {description} | {shown} |")
    return "\n".join(rows)


def release_history() -> dict[str, tuple[str, str | None]]:
    """For each patch, by name: the first release to carry it, and the first stable one.

    Read from `patches-list.json` as each release tag holds it, oldest first, which is what the
    release itself wrote. A patch that was renamed is dated from its current name.
    """
    tags = subprocess.run(
        ["git", "for-each-ref", "--sort=creatordate", "--format=%(refname:short)",
         "refs/tags/v*"], cwd=ROOT, capture_output=True, text=True).stdout.split()
    first: dict[str, str] = {}
    stable: dict[str, str] = {}
    for tag in tags:
        shown = subprocess.run(["git", "show", f"{tag}:patches-list.json"], cwd=ROOT,
                               capture_output=True, text=True)
        if shown.returncode != 0:
            continue
        try:
            names = [p["name"] for p in json.loads(shown.stdout).get("patches", [])]
        except ValueError:
            continue
        for name in names:
            first.setdefault(name, tag)
            if "-" not in tag:
                stable.setdefault(name, tag)
    return {name: (tag, stable.get(name)) for name, tag in first.items()}


HISTORY: dict[str, tuple[str, str | None]] = {}


def badges(patch: dict, compact: bool = False) -> str:
    """Chips for a patch: on or off by default, when it arrived, and what else is worth a glance."""
    chips = []
    if patch.get("default"):
        chips.append('<span class="su-badge su-on">Applied by default</span>')
    else:
        chips.append('<span class="su-badge su-off">Not applied by default</span>')
    # Stable releases only: a version a reader can actually be on. A patch only in
    # prereleases so far is marked as such, with no version.
    _, stable = HISTORY.get(patch["name"], (None, None))
    if stable:
        chips.append(f'<a class="su-badge su-version" href="{REPOSITORY}/releases/tag/{stable}">'
                     f'Added in {stable}</a>')
    else:
        chips.append('<span class="su-badge su-pre">Prerelease</span>')
    if "experimental" in patch["name"].lower():
        chips.append('<span class="su-badge su-experimental">Experimental</span>')
    options = len(patch.get("options") or [])
    if options and not compact:
        chips.append(f'<span class="su-badge su-options">Patch options: {options}</span>')
    # Inline in a card, where a block of HTML would end the card's Markdown; a block on a page.
    tag = "span" if compact else "div"
    return f'<{tag} class="su-badges">' + "".join(chips) + f"</{tag}>"


def load_groups(patches: list[dict]) -> list[dict]:
    """docs/patches/groups.yml: patches gathered under a page of their own in their category."""
    import yaml

    file = ROOT / "docs" / "patches" / "groups.yml"
    if not file.exists():
        return []
    known = {p["name"]: p for p in patches}
    groups = []
    for name, group in (yaml.safe_load(file.read_text(encoding="utf-8")) or {}).items():
        members = [m for m in group.get("patches", []) if m in known]
        if not members:
            continue
        category = known[members[0]].get("category") or "9. Other"
        groups.append({"name": name, "intro": group.get("intro", "").strip(),
                       "patches": members, "category": category})
    return groups


def patch_page(patch: dict, texts: dict[str, str]) -> str:
    """A patch's own page: its own file where it has one, the README's entry where not."""
    anchor = slug(patch["name"])
    own = own_page(anchor)
    table = options_table(patch.get("options") or [])
    lines = [f"# {patch['name']}", "", badges(patch), ""]
    if own is not None:
        front, body = own
        # The settings go where the page says, or in front of its limits, or at its end.
        settings = settings_section.section(front, HISTORY.get(patch["name"], (None, None))[1])
        # The page's own pictures go under its opening words, or where it says.
        shown = settings_section.pictures(front)
        if "<!-- pictures -->" in body:
            body = body.replace("<!-- pictures -->", shown)
        elif shown and "\n## " in body:
            body = body.replace("\n## ", "\n" + shown + "\n\n## ", 1)
        if "<!-- settings -->" in body:
            body = body.replace("<!-- settings -->", settings)
        elif settings and "\n## Limits" in body:
            body = body.replace("\n## Limits", "\n" + settings + "\n\n## Limits", 1)
        elif settings:
            body += "\n\n" + settings
        lines += [body, ""]
        if table:
            lines += ["## Patch options", "", "Set in Morphe Manager when patching.", "",
                      table, ""]
    else:
        lines += [patch.get("description") or "", ""]
        if table:
            lines += [table, ""]
        if anchor in texts:
            lines += [texts[anchor], ""]
        else:
            lines += ["!!! note", "", "    No detailed notes for this patch yet.", ""]
    return "\n".join(lines)


def write_config(nav_patches: list) -> None:
    """The site's configuration: docs/site/mkdocs.yml with the navigation filled in."""
    import yaml

    base = yaml.safe_load((ROOT / "docs" / "site" / "mkdocs.yml").read_text(encoding="utf-8"))
    base["docs_dir"] = "src"
    base["extra_css"] = ["assets/extra.css"]
    base["site_dir"] = "site"
    base["nav"] = [
        {"Home": "index.md"},
        {"Getting started": "getting-started.md"},
        {"Patches": nav_patches},
        {"Help": [{"Filtering": "help/filtering.md"},
                  {"Record a problem": "help/record-a-problem.md"},
                  {"Backups in S3": "help/s3-backups.md"}]},
        {"Development": "development.md"},
        {"About": "about.md"},
    ]
    # Material's icons, as :material-name: in a page. The extension is named by a Python tag,
    # which safe_dump cannot write, so it is added as text.
    icons = (
        "- pymdownx.emoji:\n"
        "    emoji_index: !!python/name:zensical.extensions.emoji.twemoji\n"
        "    emoji_generator: !!python/name:zensical.extensions.emoji.to_svg\n")
    text = yaml.safe_dump(base, sort_keys=False, allow_unicode=True)
    text = text.replace("markdown_extensions:\n", "markdown_extensions:\n" + icons, 1)
    (BUILD / "mkdocs.yml").write_text(
        "# Written by docs/site/generate.py from docs/site/mkdocs.yml. Do not edit.\n" + text,
        encoding="utf-8")


def main() -> int:
    readme = (ROOT / "README.md").read_text(encoding="utf-8")
    listing = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
    patches = sorted(listing["patches"], key=lambda p: (p.get("category") or "", p["name"]))
    sections = readme_sections(readme)
    intro, category_intros, texts, category_of = detailed_entries(readme)

    # Where everything lives. A patch's page is in its category's folder, or in its group's.
    for patch in patches:
        category = patch.get("category") or "9. Other"
        name = re.sub(r"^\d+\.\s*", "", category)
        CATEGORIES.setdefault(category, (slug(name), name))
    groups = load_groups(patches)
    HISTORY.update(release_history())
    group_of = {member: group for group in groups for member in group["patches"]}

    def page_of(patch: dict) -> str:
        folder, _ = CATEGORIES[patch.get("category") or "9. Other"]
        group = group_of.get(patch["name"])
        if group:
            return f"patches/{folder}/{slug(group['name'])}/{slug(patch['name'])}.md"
        return f"patches/{folder}/{slug(patch['name'])}.md"

    anchors: dict[str, str] = {}
    for patch in patches:
        anchors[slug(patch["name"])] = page_of(patch)
    for heading in ("Getting started", "Uploading pictures", "What if I don't have a client ID?",
                    "Resolving login problems"):
        anchors[slug(heading)] = f"getting-started.md#{slug(heading)}"
        anchors["-" + slug(heading)] = f"getting-started.md#{slug(heading)}"
    for heading in ("Building locally", "Testing against a real APK", "Development",
                    "Contributing"):
        anchors[slug(heading)] = f"development.md#{slug(heading)}"
        anchors["-" + slug(heading)] = f"development.md#{slug(heading)}"
    for heading in ("License", "Credits", "Support"):
        anchors[slug(heading)] = f"about.md#{slug(heading)}"
        anchors["-" + slug(heading)] = f"about.md#{slug(heading)}"

    # Only the pages: the built site and its configuration stay, so a server watching them
    # carries on.
    if OUT.exists():
        shutil.rmtree(OUT)
    (OUT / "patches").mkdir(parents=True)

    def write(path: str, text: str) -> None:
        target = OUT / path
        target.parent.mkdir(parents=True, exist_ok=True)
        # Pictures are written from the site's root; each page reaches them from where it is.
        text = text.replace('src="/shots/', 'src="' + os.path.relpath("shots", os.path.dirname(path)
                                                                  or ".") + "/")
        target.write_text(alerts(links(text, anchors, path)).rstrip() + "\n", encoding="utf-8")

    # Home: docs/site/home.md, with the number of patches and a card for each category.
    def first_sentence(text: str) -> str:
        text = re.sub(r"\s+", " ", text or "").strip()
        match = re.match(r"(.+?[.!?])(\s|$)", text)
        return match.group(1) if match else text

    import yaml

    about = yaml.safe_load((ROOT / "docs" / "categories" / "categories.yml")
                           .read_text(encoding="utf-8")) or {}
    cards = ['<div class="grid cards" markdown>', ""]
    for category, (folder, name) in sorted(CATEGORIES.items()):
        count = sum(1 for p in patches if (p.get("category") or "9. Other") == category)
        blurb = (about.get(name) or {}).get("summary") or first_sentence(
            category_intros.get(name, ""))
        mark = (f":material-{about[name]['icon']}:{{ .lg .middle }} "
                if (about.get(name) or {}).get("icon") else "")
        cards += [f"-   {mark}**[{name}](patches/{folder}/index.md)** · {count} "
                  f"patch{'es' if count != 1 else ''}", "", f"    {blurb}", ""]
    cards.append("</div>")
    home = (ROOT / "docs" / "site" / "home.md").read_text(encoding="utf-8")
    write("index.md", home.replace("{{count}}", str(len(patches)))
          .replace("{{categories}}", "\n".join(cards)))

    def section(heading: str) -> str:
        return f"## {heading}\n\n{sections.get(heading, '')}"

    getting = readme[readme.index("## 🚀 Getting started"):readme.index("## 🛠️ Building locally")]
    getting = re.sub(r"^## 🚀 ", "# ", getting)
    write("getting-started.md", re.sub(r"^### ", "## ", getting, flags=re.M))

    building = readme[readme.index("## 🛠️ Building locally"):readme.index("## ☕ Support")]
    building = re.sub(r"^## [^\w\s]+\s*", "## ", building, flags=re.M)
    building = re.sub(r"^### [^\w\s]+\s*", "### ", building, flags=re.M)
    write("development.md", "# Development\n\n" + building)

    write("about.md", "# About\n\n" + "\n\n".join(
        section(h) for h in ("Support", "License", "Credits")))

    def summary(patch: dict) -> str:
        return (patch.get("description") or "").replace("|", "\\|")

    def listing_of(members: list[dict], here: str) -> list[str]:
        """The patches as cards: name, badges, and what each does. Cards stack on a phone,
        where a table of three columns was too narrow to read."""
        cards = ['<div class="grid cards" markdown>', ""]
        for patch in members:
            link = os.path.relpath(page_of(patch), os.path.dirname(here))
            cards += [f"-   [**{patch['name']}**]({link})", "",
                      f"    {badges(patch, compact=True)}", "",
                      f"    {(patch.get('description') or '').strip()}", ""]
        return cards + ["</div>"]

    # Patches: an overview of them all, a page per category, per group, and per patch.
    write("patches/index.md", "\n".join(["# Patches", "", intro, ""]
                                         + listing_of(patches, "patches/index.md")))

    nav_patches: list = [{"Overview": "patches/index.md"}]
    for category, (folder, name) in sorted(CATEGORIES.items()):
        members = [p for p in patches if (p.get("category") or "9. Other") == category]
        here = f"patches/{folder}/index.md"
        lines = [f"# {name}", ""]
        own_category = ROOT / "docs" / "categories" / f"{folder}.md"
        if own_category.exists():
            # docs/categories/<category>.md: words, and settings, that belong to no one patch.
            front, body = split_front(own_category.read_text(encoding="utf-8"))
            # Rows as old as the category's oldest patch say nothing about when they came.
            oldest = min((HISTORY.get(p["name"], (None, None))[1] for p in members
                          if HISTORY.get(p["name"], (None, None))[1]),
                         key=settings_section._version, default=None)
            settings = settings_section.section(front, oldest)
            body = body.replace("<!-- settings -->", settings) if "<!-- settings -->" in body \
                else body + ("\n\n" + settings if settings else "")
            lines += [body, ""]
        elif (about.get(name) or {}).get("summary") or category_intros.get(name):
            lines += [(about.get(name) or {}).get("summary") or category_intros[name], ""]
        nav_category: list = [here]
        for group in [g for g in groups if g["category"] == category]:
            group_page = f"patches/{folder}/{slug(group['name'])}/index.md"
            inside = [p for p in members if group_of.get(p["name"]) is group]
            lines += [f"## [{group['name']}]({os.path.relpath(group_page, os.path.dirname(here))})",
                      "", group.get("intro", ""), ""] + listing_of(inside, here) + [""]
            write(group_page, "\n".join([f"# {group['name']}", "", group.get("intro", ""), ""]
                                        + listing_of(inside, group_page)))
            nav_category.append({group["name"]: [group_page] + [page_of(p) for p in inside]})
        loose = [p for p in members if p["name"] not in group_of]
        if loose:
            if any(g["category"] == category for g in groups):
                lines += ["## Other patches", ""]
            lines += listing_of(loose, here)
        nav_category += [page_of(p) for p in loose]
        write(here, "\n".join(lines))
        nav_patches.append({name: nav_category})

        for patch in members:
            write(page_of(patch), patch_page(patch, texts))

    shutil.copytree(ROOT / "docs" / "site" / "assets", OUT / "assets")
    if settings_section.SHOTS.is_dir():
        shutil.copytree(settings_section.SHOTS, OUT / "shots")
    write_config(nav_patches)

    # Help pages, as they are; the app reads the same files.
    for page in sorted((ROOT / "docs" / "help").glob("*.md")):
        write(f"help/{page.name}", page.read_text(encoding="utf-8"))

    print(f"wrote {sum(1 for _ in OUT.rglob('*.md'))} pages to {OUT.relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
