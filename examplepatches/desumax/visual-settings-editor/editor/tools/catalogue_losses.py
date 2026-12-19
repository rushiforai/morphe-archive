#!/usr/bin/env python3
"""What a fresh catalogue lost against the one it replaces, as Markdown for the watcher's pull request.

Usage: catalogue_losses.py <before.json> <after.json>     (or --self-test)

Exits 1 when a loss looks like a misread by extract_catalogue.py and not like a change in Morphe, so the watcher marks
its pull request "needs a look". Morphe 2.7.0-dev.6 (Dec 19) moved its caption dialogs behind a helper and a group of
switches into a dialog: the extractor read neither, four pick lists and four rows left the catalogue with no word
said, and the editor's checks failed on the merge. The signs of a misread:

- a row is gone while Morphe still declares its setting (the row is likely drawn by something the extractor can't read),
- a pick list or every choice of a list is gone while the row is still there,
- a row lost its type,
- more than MANY rows left in one release.
"""
import json, sys

MANY = 10

def losses(a, b):
    """(looks like a misread, the Markdown report) for the catalogue a replaced by b."""
    A, B = ({p["key"]: p for p in c["preferences"]} for c in (a, b))
    declared, renames = set(b.get("internalSettings") or []), b.get("renames") or {}
    name = lambda k: "`%s` (%s)" % (k, (B.get(k) or A[k]).get("title") or "no title")
    gone = [k for k in A if not A[k].get("removedIn") and (k not in B or B[k].get("removedIn")) and k not in renames]
    kept = [k for k in A if k in B and not B[k].get("removedIn")]
    choices = lambda p: sum(not e.get("removedIn") for e in p.get("entries") or []) + sum(len(v["entries"]) for v in p.get("entryVariants") or [])
    signs = [
        ("Rows gone, but Morphe still declares the setting", [k for k in gone if k in declared]),
        ("Pick lists gone", [k for k in kept if A[k].get("pick") and not B[k].get("pick")]),
        ("Lists left with no choices", [k for k in kept if choices(A[k]) and not choices(B[k])]),
        ("Rows that lost their type", [k for k in kept if A[k].get("type") and not B[k].get("type")]),
    ]
    notes = [
        ("Rows Morphe removed (kept in the catalogue, marked removedIn)", [k for k in gone if k not in declared]),
        ("Renamed", [k for k in A if k in renames and not A[k].get("removedIn") and (k not in B or B[k].get("removedIn"))]),
        ("Lists with fewer choices (the choices are kept, marked removedIn)", [k for k in kept if choices(B[k]) and choices(B[k]) < choices(A[k])]),
        ("Rows drawn by another widget", [k for k in kept if A[k].get("widget") != B[k].get("widget")]),
    ]
    flagged = any(ks for _, ks in signs) or len(gone) > MANY
    out = ["### Needs a look: this may be a misread, not a change in Morphe" if flagged else "### Nothing looks misread"]
    if len(gone) > MANY: out.append("\n%d rows left in one release (more than %d)." % (len(gone), MANY))
    for title, ks in signs + notes:
        if ks: out.append("\n**%s (%d)**\n\n%s" % (title, len(ks), "\n".join("- " + name(k) + (" → `%s`" % renames[k] if title == "Renamed" else "") for k in sorted(ks))))
    return flagged, "\n".join(out)

def self_test():
    row = lambda k, **f: dict({"key": k, "title": k, "type": "boolean", "widget": "SwitchPreference"}, **f)
    cat = lambda rows, **f: dict({"preferences": rows, "internalSettings": [], "renames": {}}, **f)
    old = cat([row("a"), row("lang", pick={"choices": [1]}), row("logo", entries=[{"value": 1}]), row("b"), row("c")])
    same, text = losses(old, old)
    assert not same and "Nothing" in text, text
    # Morphe took a row and its setting out: said, not flagged
    flagged, text = losses(old, cat([row("a", removedIn="x")] + old["preferences"][1:]))
    assert not flagged and "Rows Morphe removed" in text, text
    # the Dec 19 misreads, one at a time: each is flagged and named
    for new, word in ((cat([row("a", removedIn="x")] + old["preferences"][1:], internalSettings=["a"]), "still declares"),
                      (cat([row("a"), row("lang"), row("logo", entries=[{"value": 1}]), row("b"), row("c")]), "Pick lists gone"),
                      (cat([row("a"), row("lang", pick={"choices": [1]}), row("logo"), row("b"), row("c")]), "no choices"),
                      (cat([row("a", type=None)] + old["preferences"][1:]), "lost their type")):
        flagged, text = losses(old, new)
        assert flagged and word in text, (word, text)
    many = cat([row("k%d" % i) for i in range(MANY + 1)])
    assert losses(many, cat([]))[0]
    print("catalogue_losses: self-test passed")

if __name__ == "__main__":
    if sys.argv[1:] == ["--self-test"]: self_test(); sys.exit(0)
    flagged, text = losses(*(json.load(open(p, encoding="utf-8")) for p in sys.argv[1:3]))
    sys.stdout.reconfigure(encoding="utf-8"); print(text); sys.exit(1 if flagged else 0)
