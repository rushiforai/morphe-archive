"""A patch's settings, drawn from docs/settings-list.json for the site.

A patch's page names what it covers in its front matter, by screen or by key, and adds what the
app's own words leave unsaid:

    settings:
      - screen: Glass                   # every row on that screen, in the app's order
        where: Settings > Style > Glass
      - key: sync_up_style              # one row
        where: Settings > Style
    notes:
      sync_up_look_media_panes: >-
        Solid hides the picture behind the panes; Buttons only has no pane at all.
    defaults:                           # where the app works a default out rather than
      sync_up_look_wash_amount: 30%     # writing it in the XML
    shots:                              # a picture per option, from docs/site/shots/;
      sync_up_look_feed:                # tapping an option shows its own
        On: glass-feed-on.webp
        Off: glass-feed-off.webp
    screens:                            # whole screens, in a strip swiped sideways
      sync_up_style:
        - {shot: style-stock.webp, caption: Stock}

A picture that does not exist yet is left out, so shots can be named before they are taken.

The title, the kind of row, its choices, its default, and the words under it come from the APK,
so they are exactly what the reader sees, and the version a row arrived in is read from git.
"""

from __future__ import annotations

import html
import json
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LIST = ROOT / "docs" / "settings-list.json"
CACHE = ROOT / "docs" / "site" / "build" / "settings-history.json"
REPOSITORY = "https://github.com/RashKash103/sync-up"

def icon(name: str) -> str:
    """A Material Design icon from docs/site/icons/, inline, drawn in the text's own color."""
    svg = (ROOT / "docs" / "site" / "icons" / f"{name}.svg").read_text(encoding="utf-8").strip()
    return svg.replace("<svg ", '<svg class="su-icon" fill="currentColor" aria-hidden="true" ', 1)


KINDS = {"switch": "Switch", "list": "Choice", "row": "Row", "slider": "Slider"}

#: What a plain row does, which the settings XML cannot say, read from its key. First match wins;
#: a page can still say otherwise with `kinds:`.
ROW_KINDS = [
    (r"^sync_up_theme_|_wash$", "Color"),
    (r"_wash_amount$", "Slider"),
    (r"certificate$|_cert$", "File or text"),
    (r"(password|passphrase|secret_key|access_key|_api_key|_key|_account|client_id|_pin)$",
     "Secret input"),
    (r"(_row|_address|_endpoint|_region|_bucket|_folder|_user|redirect_uri|user_agent|"
     r"_instructions)$", "Text input"),
    (r"(_try|_test|_now|_restore|_start|_clear|_animations|_taps|report_problem|"
     r"mature_content)$", "Action"),
    (r"(_order|_rows|_buttons|_show_order|_icon_set|_font|_nav_rail)$", "Picker"),
    (r"(_help|_note|_selfhost|_json|_signin|_project|_credit|_kofi|mtls_note|_repository|"
     r"_version)$", "Information"),
    (r"(_usage|_last|_published)$", "Status"),
    (r"(_painted|_tagged|_feeds|_instances|_last)$", "Opens a page"),
    (r"(_path_style|_view_editing|_view_default|_view_feed)$", "Choice"),
]


def kind_of(row: dict, kinds: dict | None = None) -> str:
    """The label for what a row is: a switch, a choice, text to type, a secret, and so on."""
    if kinds and row["key"] in kinds:
        return kinds[row["key"]]
    if row["kind"] != "row":
        return KINDS.get(row["kind"], "Row")
    for pattern, kind in ROW_KINDS:
        if re.search(pattern, row["key"]):
            return kind
    return "Row"



def all_settings() -> list[dict]:
    return json.loads(LIST.read_text(encoding="utf-8")) if LIST.exists() else []


def _git(*args: str) -> str:
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True).stdout


def _spellings(key: str, constants: set[tuple[str, str]]) -> list[str]:
    """How a key can be written in the source, best first: whole, as a constant and the rest of
    it, and failing those, the longest quoted beginning a key built from pieces starts with."""
    found = [f'"{key}"']
    for name, value in constants:
        if key.startswith(value) and key != value:
            rest = key[len(value):]
            found += [f'"${{{name}}}{rest}"', f'"${name}{rest}"', f'{name} + "{rest}"']
    parts = key.split("_")
    # sync_up_theme_glass_dark_text: "sync_up_theme_glass_dark_, then "sync_up_theme_glass_ ...
    for end in range(len(parts) - 1, 2, -1):
        found.append('"' + "_".join(parts[:end]) + "_")
    return found


def _stable_tags() -> list[str]:
    tags = _git("for-each-ref", "--sort=creatordate", "--format=%(refname:short)",
                "refs/tags/v*").split()
    return [t for t in tags if "-" not in t]


def history() -> dict[str, str | None]:
    """The first stable release carrying each setting, or None for one only in prereleases.

    A key counts from the first commit that wrote it into the patches or the extension. One pass
    over the history answers every key, and the answer is kept beside the build until HEAD or
    the list of settings changes.
    """
    keys = sorted(row["key"] for row in all_settings())
    head = _git("rev-parse", "HEAD").strip()
    cached = json.loads(CACHE.read_text()) if CACHE.exists() else {}
    if cached.get("head") == head and sorted(cached.get("keys", {})) == keys:
        return cached["keys"]

    source = "\n".join(p.read_text(encoding="utf-8", errors="replace")
                       for folder in ("patches/src", "extensions")
                       for p in (ROOT / folder).rglob("*") if p.suffix in (".kt", ".java"))
    # Names repeat across files (KEY, PREFIX), so every pair is kept.
    constants = set((m.group(1), m.group(2)) for m in re.finditer(
        r'(?:const val|static final String) (\w+)\s*=\s*"(sync_up_\w*)"', source))
    spellings = {key: _spellings(key, constants) for key in keys}
    every = {s for found in spellings.values() for s in found}
    pattern = re.compile("|".join(re.escape(s) for s in sorted(every, key=len, reverse=True)))

    first_commit: dict[str, str] = {}
    log = subprocess.Popen(["git", "log", "--reverse", "--format=@@commit %H", "-p", "-U0",
                            "--", "patches/src", "extensions"], cwd=ROOT,
                           stdout=subprocess.PIPE, text=True, errors="replace")
    commit = ""
    for line in log.stdout:
        if line.startswith("@@commit "):
            commit = line[9:].strip()
        elif line.startswith("+") and not line.startswith("+++"):
            for match in pattern.finditer(line):
                first_commit.setdefault(match.group(0), commit)
    log.wait()

    stable = _stable_tags()
    release_of: dict[str, str | None] = {}
    answer: dict[str, str | None] = {}
    for key in keys:
        commit = next((first_commit[s] for s in spellings[key] if s in first_commit), None)
        if commit and commit not in release_of:
            containing = set(_git("tag", "--contains", commit).split())
            release_of[commit] = next((t for t in stable if t in containing), None)
        answer[key] = release_of.get(commit) if commit else None
    CACHE.parent.mkdir(parents=True, exist_ok=True)
    CACHE.write_text(json.dumps({"head": head, "keys": answer}))
    return answer


_PRIVATE: list[str] | None = None


def kept_out_of_backups(key: str) -> bool:
    """Whether Sync's backups leave this setting out: every key registered in PrivateSettings,
    read by the same code test/check_private_settings.py checks the registry with."""
    global _PRIVATE
    if _PRIVATE is None:
        import importlib.util

        spec = importlib.util.spec_from_file_location(
            "check_private_settings", ROOT / "test" / "check_private_settings.py")
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        _PRIVATE = module.registered()
    return any(key.startswith(r) if r.endswith("|") else key == r for r in _PRIVATE)


def _version(tag: str | None) -> tuple[int, ...]:
    return tuple(int(n) for n in re.findall(r"\d+", tag or "")) or (0,)


def _chip(css: str, words: str, link: str | None = None) -> str:
    words = html.escape(words)
    if link:
        return f'<a class="su-badge {css}" href="{link}">{words}</a>'
    return f'<span class="su-badge {css}">{words}</span>'


def rows_for(front: dict, settings: list[dict]) -> list[tuple[str, list[dict]]]:
    """The rows a page covers, as (where, rows) in the order the page names them."""
    by_screen: dict[str, list[dict]] = {}
    for row in settings:
        by_screen.setdefault(row["screen"], []).append(row)
    by_key = {row["key"]: row for row in settings}
    groups = []
    for entry in front.get("settings") or []:
        if "screen" in entry:
            rows = by_screen.get(entry["screen"], [])
            where = entry.get("where") or entry["screen"]
        else:
            rows = [by_key[entry["key"]]] if entry["key"] in by_key else []
            where = entry.get("where") or (by_key.get(entry["key"], {}).get("screen", ""))
        if rows and groups and groups[-1][0] == where:
            groups[-1] = (where, groups[-1][1] + rows)
        elif rows:
            groups.append((where, rows))
    return groups


def covered_keys(front: dict, settings: list[dict]) -> set[str]:
    return {row["key"] for _, rows in rows_for(front, settings) for row in rows}


def section(front: dict, patch_stable: str | None) -> str:
    """The Settings section of a page, or nothing where the page names no settings."""
    settings = all_settings()
    groups = rows_for(front, settings)
    if not groups:
        return ""
    notes = front.get("notes") or {}
    defaults = front.get("defaults") or {}
    added = history()
    # Rows reached through Settings, then rows reached from anywhere else in the app, such as
    # the Change view sheet or the setup, which are not presented as settings.
    out: list[str] = []
    inside = [g for g in groups if g[0].startswith("Settings")]
    elsewhere = [g for g in groups if not g[0].startswith("Settings")]
    paths = [where for where, _ in groups]
    # Which row opens which page: a page whose path is another's plus one more step is opened
    # from the row of that name on it.
    opens = {}
    for where in paths:
        parent, _, last = where.rpartition(" > ")
        if parent in paths:
            opens[(parent, last)] = where
    titles = {row["title"]: row["key"] for _, rows in groups for row in rows}
    for heading, chosen in (("Settings", inside), ("Elsewhere in Sync", elsewhere)):
        if not chosen:
            continue
        out += [f"## {heading}", ""]
        base = min(where.count(" > ") for where, _ in chosen)
        for where, rows in chosen:
            parent, _, name = where.rpartition(" > ")
            depth = where.count(" > ") - base
            # A page inside another of the same page's pages is drawn inside a rail, and says
            # which it is inside, so nesting cannot be missed.
            inner = parent in paths
            out += [f'<div class="su-group su-depth-{min(depth, 3)}{" su-inner" if inner else ""}"'
                    f' markdown>', ""]
            crumb = " › ".join(html.escape(p) for p in parent.split(" > ")) if parent else ""
            if crumb:
                inside_of = (f'<span class="su-inside">Inside <a href="#{_anchor(parent)}">'
                             f"{html.escape(parent.rpartition(' > ')[2])}</a></span>"
                             if inner else "")
                out += [f'<p class="su-crumb">{crumb} ›{inside_of}</p>', ""]
            out += [f"### {name} {{ #{_anchor(where)} }}", ""]
            category = None
            for row in rows:
                # A category is said where it adds to the path above it.
                if (row.get("category") and row["category"] != category and len(rows) > 1
                        and not where.endswith(row["category"])):
                    category = row["category"]
                    out += [f'<p class="su-category">{html.escape(category)}</p>', ""]
                if row["key"] in defaults:
                    row = {**row, "default": str(defaults[row["key"]])}
                opened = opens.get((where, row["title"]))
                out += _row(row, notes.get(row["key"]), added.get(row["key"]), patch_stable,
                            (front.get("shots") or {}).get(row["key"])
                            or compared(row, front.get("compare") or {}),
                            (front.get("screens") or {}).get(row["key"]),
                            front.get("kinds"), opened, titles)
            out += ["</div>", ""]
    return "\n".join(out)


SHOTS = ROOT / "docs" / "site" / "shots"


def compared(row: dict, compare: dict) -> dict | None:
    """The pictures `compare:` took of a row's options, by the option's label, named as
    docs/sample-data/capture.py names them."""
    if row["key"] not in compare:
        return None
    if row["kind"] == "switch":
        pairs = [("On", "on"), ("Off", "off")]
    else:
        pairs = list(zip(row.get("choices") or [], row.get("values") or []))
    stem = row["key"].removeprefix("sync_up_").replace("_", "-")
    named = {label: f"{stem}-{str(value).replace('_', '-')}" for label, value in pairs}
    # A recorded option is a video; anything else is a picture.
    return {label: name + (".mp4" if (SHOTS / f"{name}.mp4").is_file() else ".webp")
            for label, name in named.items()}


def shot_exists(name: str) -> bool:
    return (SHOTS / name).is_file()


def _picker(row: dict, options: list[str], default: str | None, shots: dict, split: bool) -> str:
    """The options as one joined block, the default in green. Where the page names a picture
    for the options, tapping one shows its picture underneath; it starts on the default.

    No script: each option is a hidden radio input ahead of the block, and the stylesheet shows
    the picture whose place matches the checked input's.
    """
    # YAML reads a bare On and Off as true and false.
    shots = {("On" if k is True else "Off" if k is False else str(k)): v for k, v in shots.items()}
    pictures = {o: shots[o] for o in options if o in shots and shot_exists(shots[o])}
    css = "su-choices su-split" if split else "su-choices"
    if not pictures:
        return f'<div class="{css}">' + "".join(
            f'<div class="su-choice su-chosen">{html.escape(o)}<small>Default</small></div>'
            if o == default else f'<div class="su-choice">{html.escape(o)}</div>'
            for o in options) + "</div>"
    name = f'shot-{row["key"]}'
    start = default if default in pictures else next(iter(pictures))
    inputs = "".join(
        f'<input type="radio" class="su-pick" name="{name}" id="{name}-{i}"'
        f'{" checked" if o == start else ""}>' for i, o in enumerate(options))
    labels = "".join(
        f'<label for="{name}-{i}" class="su-choice{" su-chosen" if o == default else ""}'
        f'{"" if o in pictures else " su-nopic"}">{html.escape(o)}'
        f'{"<small>Default</small>" if o == default else ""}</label>'
        for i, o in enumerate(options))
    images = "".join(
        f'<figure class="su-pic">' + (
            f'<img src="/shots/{pictures[o]}" alt="{html.escape(row["title"])}: {html.escape(o)}"'
            f' loading="lazy">' if not pictures[o].endswith(".mp4") else
            f'<video src="/shots/{pictures[o]}" autoplay muted loop playsinline></video>')
        + f'<figcaption>Showing: {html.escape(o)}</figcaption></figure>' if o in pictures
        else '<figure class="su-pic"></figure>'
        for o in options)
    return (f'<div class="su-picker">{inputs}<div class="{css}">{labels}</div>'
            f'<div class="su-pics">{images}</div></div>')


def _screens(row: dict, screens: list) -> str:
    """Whole screens, as phone-sized pictures in a strip swiped sideways."""
    shown = [s for s in screens if shot_exists(s["shot"])]
    if not shown:
        return ""
    return '<div class="su-strip">' + "".join(
        f'<figure><img src="/shots/{s["shot"]}" alt="{html.escape(s.get("caption", ""))}"'
        f' loading="lazy"><figcaption>{html.escape(s.get("caption", ""))}</figcaption></figure>'
        for s in shown) + "</div>"


def _anchor(where: str) -> str:
    return "at-" + re.sub(r"[^a-z0-9]+", "-", where.lower()).strip("-")


def _row(row: dict, note: str | None, added: str | None, patch_stable: str | None,
         shots: dict | None = None, screens: list | None = None,
         kinds: dict | None = None, opens: str | None = None,
         titles: dict | None = None) -> list[str]:
    kind = "Opens a page" if opens else kind_of(row, kinds)
    css = {"Secret input": "su-kind su-secret", "File or text": "su-kind su-file"}
    chips = [_chip(css.get(kind, "su-kind"), kind)]
    # A row of Sync's own that the patch lets a reader reach.
    if row.get("sync"):
        chips.append(_chip("su-sync", "Sync's own"))
    # A row that only works with another on: "Needs Loading indicator".
    needs = re.search(r"Needs ([^.]+?)\.?$", row.get("summary") or "")
    if needs:
        target = (titles or {}).get(needs.group(1))
        chips.append(_chip("su-needs", f"Needs: {needs.group(1)}",
                           f"#{target}" if target else None))
    if opens:
        chips.append(_chip("su-opens", f"↓ {opens.rpartition(' > ')[2]}", f"#{_anchor(opens)}"))
    if kept_out_of_backups(row["key"]):
        chips.append('<span class="su-badge su-private" title="Kept on the phone: Sync\'s '
                     'backups leave it out, so a restored copy asks for it again">'
                     f'{icon("lock-outline")}Not in backups</span>')
    default = row.get("default")
    if default is None and row["key"].startswith("sync_up_theme_"):
        default = "Auto"
    options = row.get("choices") or (["On", "Off"] if row["kind"] == "switch" else None)
    # Choices and switches mark their default among their options; anything else in a badge.
    if default and not options:
        chips.append(_chip("su-default", f"Default: {default}"))
    # A row newer than its patch says when it came; one as old as the patch says nothing.
    if added and _version(added) > _version(patch_stable):
        chips.append(_chip("su-version", f"Added in {added}",
                           f"{REPOSITORY}/releases/tag/{added}"))
    elif not added and patch_stable:
        chips.append(_chip("su-pre", "Prerelease"))
    # Sync's own link into its settings: opens the row's screen, scrolled to it, on a phone
    # with the app. A computer has nothing to open it with, so the stylesheet hides it there.
    link = (f'<a class="su-open" href="{row["link"]}" title="Open this setting in Sync" '
            f'aria-label="Open {html.escape(row["title"])} in Sync">{icon("open-in-new")}</a>'
            ) if row.get("link") else ""
    lines = [f'<div class="su-setting" id="{row["key"]}" markdown>',
             f'<div class="su-setting-head"><span class="su-setting-title">'
             f'{html.escape(row["title"])}</span><span class="su-badges">{"".join(chips)}'
             f"</span>{link}</div>", ""]
    if options:
        lines += [_picker(row, options, default, shots or {}, row["kind"] == "switch"), ""]
    if screens:
        lines += [_screens(row, screens), ""]
    # A summary the app finishes while it runs ("Offer %s") reads as nothing here. One the app
    # begins with the choice ("%s, where media is drawn the same width") is left starting with
    # its comma, which reads as the rest of a sentence, so it is given a start of its own.
    summary = (row.get("summary") or "").strip().lstrip(",;: ").strip()
    if summary and len(summary.split()) > 2:
        summary = summary[0].upper() + summary[1:]
        lines += [html.escape(summary.rstrip(".")) + ".", ""]
    if note:
        lines += [note.strip(), ""]
    return lines + ["</div>", ""]


def pictures(front: dict) -> str:
    """A page's own pictures, for a patch with nothing to set: `pictures:` in its front matter,
    each `{shot, caption}`, one shown whole or several in a strip swiped sideways."""
    shown = [p for p in front.get("pictures") or [] if shot_exists(p["shot"])]
    if not shown:
        return ""
    def figure(p: dict) -> str:
        name = p["shot"]
        media = (f'<video src="/shots/{name}" autoplay muted loop playsinline></video>'
                 if name.endswith(".mp4") else
                 f'<img src="/shots/{name}" alt="{html.escape(p.get("caption", ""))}" loading="lazy">')
        caption = p.get("caption")
        return (f'<figure class="su-pic su-page-pic">{media}'
                + (f"<figcaption>{html.escape(caption)}</figcaption>" if caption else "")
                + "</figure>")
    if len(shown) == 1:
        return figure(shown[0])
    return '<div class="su-strip su-page-strip">' + "".join(figure(p) for p in shown) + "</div>"
