#!/usr/bin/env python3
"""Compare the web editor's preview hints with a Morphe release.

Usage: check_drift.py <catalogue.json> [<the catalogue before it>]     (or --self-test)
With the catalogue before it, only what the new one adds is printed (the release watcher).

Make the catalogue from the release first: extract_catalogue.py <morphe-patches checkout> <catalogue.json>.
The web editor names settings in its scenes, animations and placement rules (web/js/*.js). This
prints every setting it names that the release no longer has (renamed or removed upstream), and
every name prefix ("morphe_swipe_") that no longer matches any setting, and every list value it
compares against ("MODERN_4") that no list of the release offers any more. For a renamed setting it
names the new key (Morphe keeps the old one as a DEPRECATED_ field; the catalogue records the pairs).
None of this breaks the editor: a hint for a missing setting is never drawn, a value without a story
is shown plainly, and settings without hints are plain rows.
The report only says which hints to update. Exits with 1 when something is out of date.
"""
import json
import re
import sys
from pathlib import Path

WEB_JS = Path(__file__).resolve().parent.parent / "web" / "js"

SRC = [(f.name, f.read_text(encoding="utf-8")) for f in sorted(WEB_JS.rglob("*.js"))] # (two folders can hold the same name)
source = lambda name: next(src for f, src in SRC if f == name)
# Rows the editor adds itself (boot.js): SponsorBlock's segment categories, built by Morphe in code.
m = re.search(r"const SB_CATS = (\[.*?\]);", source("sponsorblock.js"))
SB_KEYS = {"morphe_sb_" + c[0] for c in json.loads(m.group(1))} if m else set()
# Named on purpose though the catalogue has none of them: the ids of the buttons whose order can be set (btnorder.js,
# built by Morphe in code; those of the navigation bar look like keys), a setting only older Morphe versions have, and a
# screen no row of the catalogue is on
BUTTON_IDS = set(re.findall(r'\["([A-Z_]+)", "', source("btnorder.js")))
OWN_KEYS = {"morphe_watch_later", "morphe_downloads", "morphe_history", "morphe_search", "morphe_settings",
            "morphe_disable_icon_only_navigation_buttons", "morphe_external_downloader_screen"} | SB_KEYS
# Words of the editor's own, not list values: drawn in the preview, Material You's palettes, the example values of two
# number and file settings (stories/section-order.js), a Unicode form and an HTML tag
OWN_WORDS = {"HDR", "SDR", "FHD", "SELECT", "PREMIERE", "NEUTRAL", "PRIMARY", "SECONDARY", "TERTIARY", "MOVED", "PHOTO", "NFD", "WBR"} | BUTTON_IDS
# Rows Morphe runs itself, their messages included: accounts, file pickers, and the consent switches that refuse in incognito
OWN_CHECKS = {"BackupPreference", "DiscordAccountPreference", "MusicPlaylistsPreference", "RecordingPreference", "ShortsLikePhotoPreference",
              "SyncPreference", "VoiceOverTranslationYandexAccountPreference"}

named, prefixes, literals = {}, {}, {}
for f, src in SRC:
    for k in re.findall(r"""["'`](morphe_[a-z0-9_]+)["'`]""", src):
        (prefixes if k.endswith("_") else named).setdefault(k, set()).add(f)
    if f == "iconstyles.js": continue
    for v in re.findall(r"""["'`]([A-Z][A-Z0-9]*(?:_[A-Z0-9]+)*)["'`]""", src):
        if len(v) > 2: literals.setdefault(v, set()).add(f)

def drift(cat):
    """[(heading, [line, ...]), ...]: what the editor names that this catalogue does not have."""
    prefs = cat["preferences"]
    keys = {p["key"] for p in prefs}
    # a setting without a row of its own, the messages of a row, and the names of screens and categories count too
    known = keys | OWN_KEYS | set(cat.get("internalSettings") or []) | {x.get(f) for p in prefs for x in (p, p.get("morpheScreen") or {}) for f in ("subScreen", "category")}
    known |= {k for p in prefs for k in (p.get("onChange") or {}).get("messages") or {}}
    captions = (cat.get("captionEditor") or {}).get("settings") or {}
    known |= {x["key"] for x in captions.values()}
    renames = cat.get("renames") or {}
    def now_called(k):
        seen = set()
        while k in renames and k not in seen: seen.add(k); k = renames[k]
        return k
    where = lambda names: " (" + ", ".join(sorted(names)) + ")"
    gone = [k + where(named[k]) + (f"  now {now_called(k)}" if now_called(k) != k and now_called(k) in keys else "") for k in sorted(named) if k not in known]
    dead = [p + "*" + where(prefixes[p]) for p in sorted(prefixes) if not any(k.startswith(p) for k in keys | SB_KEYS)]
    # List values the hints compare against: every one must still be a value of some list in the release
    # (Morphe renames them: LIVESTREAMS_... became LIVE_STREAMS_..., the client types changed five times).
    values = OWN_WORDS | set(cat.get("screens") or {}) | {p.get(f) for p in prefs for f in ("screen", "subScreen")} | set(captions)
    for p in prefs:
        lists = [p.get("entries") or [], (p.get("pick") or {}).get("choices") or []] + [v["entries"] for v in p.get("entryVariants") or []]
        values |= {str(e["value"]) for l in lists for e in l}
        if isinstance(p.get("default"), str): values.add(p["default"])
    stale = [v + where(literals[v]) for v in sorted(literals) if v not in values]
    # Morphe's rows that check a changed value and say so (catalogue "onChange"): each row class needs its check ported to
    # the editor (select.js CHANGE_CHECKS) or to be listed as run by Morphe itself (CHANGE_NATIVE), else the redesign
    # saves what Morphe would refuse and stays silent (Max, Dec 3)
    sel = source("select.js")
    ported = OWN_CHECKS | set(re.findall(r'^\s+(\w+Preference): \{', sel, re.M)) | set(re.findall(r'"(\w+Preference)"', sel.split("CHANGE_NATIVE", 1)[1].split("\n", 1)[0] if "CHANGE_NATIVE" in sel else ""))
    rows = {}
    for p in prefs:
        if p.get("onChange"): rows.setdefault(p["onChange"]["check"], []).append(p["key"])
    unported = [c + where(ks) for c, ks in sorted(rows.items()) if c not in ported]
    return [("Named by the editor but gone upstream", gone), ("Name prefixes that match nothing", dead),
            ("List values the hints compare against that no list has", stale), ("Morphe row checks with messages the editor doesn't port", unported)]

def report(cat, before=None):
    """(anything out of date, the text). With the catalogue before it, only what this one adds."""
    was = [set(lines) for _, lines in drift(before)] if before else [set()] * 4
    parts = [(head, [l for l in lines if l not in w]) for (head, lines), w in zip(drift(cat), was)]
    out = [f"{len(cat['preferences'])} settings in the release, {len(named)} named by the web editor, {len(prefixes)} name prefixes, {len(literals)} list values"]
    if before: out.append("Only what this release adds.")
    for head, lines in parts: out += [f"\n{head} ({len(lines)}):"] + ["  - " + l for l in lines]
    return any(lines for _, lines in parts), "\n".join(out)

def self_test():
    cat = json.loads((WEB_JS.parent / "catalogue.json").read_text(encoding="utf-8"))
    # (a new release's catalogue can be out of date for real, that is no failure here: only what is no drift is looked for)
    gone, _, stale, _ = [{l.split(" (")[0] for l in lines} for _, lines in drift(cat)]
    known = set(cat["internalSettings"]) | {k for p in cat["preferences"] for k in (p.get("onChange") or {}).get("messages") or {}}
    assert not gone & (known | OWN_KEYS), gone & (known | OWN_KEYS)
    assert not stale & (OWN_WORDS | set(cat["captionEditor"]["settings"])), stale
    # a renamed setting is said with its new name, on its own and against the catalogue before it; a new row check too
    new = json.loads(json.dumps(cat))
    row = next(p for p in new["preferences"] if p["key"] in named and p["key"] not in (cat.get("renames") or {}))
    k = row["key"]; row["key"] = "morphe_made_up"; row["onChange"] = {"check": "MadeUpPreference", "messages": {}}
    new["renames"] = {**(cat.get("renames") or {}), k: "morphe_made_up"}
    for before in (None, cat):
        bad, text = report(new, before)
        assert bad and f"- {k} (" in text and "now morphe_made_up" in text and "- MadeUpPreference (" in text, text
    # what was out of date already is not said again
    bad, text = report(new, new)
    assert not bad and k not in text, text
    print("check_drift: self-test passed")

if __name__ == "__main__":
    if sys.argv[1:] == ["--self-test"]: self_test(); sys.exit(0)
    cats = [json.loads(Path(a).read_text(encoding="utf-8")) for a in sys.argv[1:3]]
    bad, text = report(*cats)
    print(text)
    sys.exit(1 if bad else 0)
