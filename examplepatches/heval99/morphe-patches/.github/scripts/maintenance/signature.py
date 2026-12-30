"""Change signature: what a patch run changed in the app's bytecode, independent of R8 renaming.

Input: the stock-vs-patched method dump rows (`{"sig", "side": "before"|"after", "body": {"insns": [...]}}` plus
change rows `{"sig", ...}`), as written by the local DexMethodDump @diff helper. Obfuscated app class and member
names, registers, offsets and branch targets are dropped; opcodes, literals, strings, framework references and our
own extension classes are kept. Two versions of an app whose patch run produces the same signature received
mechanically the same change. That is not semantic or runtime proof; a different signature means "review".
"""
import difflib
import hashlib
import json
import re

KEEP_PREFIXES = ("Lapp/template/", "Ljava/", "Ljavax/", "Lkotlin/", "Landroid/", "Landroidx/", "Ldalvik/",
                 "Lcom/google/android/material/")
OWN_CODE = ("Lapp/template/", "Lapp/morphe/")  # extension code: compared through the bundle
CLASS_RE = re.compile(r"L[^;\s()\[]+;")
SHORT = re.compile(r"^[a-z0-9_]{1,3}$")


def _obfuscated_class(desc):
    if desc.startswith(KEEP_PREFIXES):
        return False
    simple = desc[1:-1].rsplit("/", 1)[-1]
    head = simple.split("$", 1)[0]
    return len(head) <= 4 and head.islower() or head.isdigit()


def normalize_ref(ref):
    if not ref:
        return ref
    text = CLASS_RE.sub(lambda m: "L?;" if _obfuscated_class(m.group(0)) else m.group(0), str(ref))
    # Member names of obfuscated owners are R8 names too.
    return re.sub(r"(L\?;->)([A-Za-z0-9_$]+)", lambda m: m.group(1) + ("?" if SHORT.match(m.group(2)) else m.group(2)),
                  text)


def normalize_insn(ins):
    return (ins.get("op"), normalize_ref(ins.get("ref")), ins.get("lit"))


def method_changes(before, after):
    a = [normalize_insn(i) for i in (before or {}).get("insns", [])]
    b = [normalize_insn(i) for i in (after or {}).get("insns", [])]
    ops = []
    for tag, i1, i2, j1, j2 in difflib.SequenceMatcher(a=a, b=b, autojunk=False).get_opcodes():
        if tag != "equal":
            ops.append([tag, [list(x) for x in a[i1:i2]], [list(x) for x in b[j1:j2]]])
    return ops


def compute(rows):
    """{"digest", "items": [...], "methods": n, "without_code": n}. Items are sorted so method order and R8 names do not
    matter. `without_code` counts app methods known to be changed or added whose code is not in the rows (the dump gives the
    code of 50 changed methods): equal digests say nothing about those."""
    bodies, changed, without_code = {}, {}, 0
    for row in rows:
        if "side" in row:
            bodies.setdefault(row["body"].get("sig") or row.get("sig"), {})[row["side"]] = row["body"]
        elif row.get("sig"):
            changed[row["sig"]] = row.get("change") or "touched"
    items = []
    for sig in sorted(set(changed) | set(bodies)):
        pair = bodies.get(sig, {})
        key = normalize_ref(sig)
        if "before" in pair and "after" in pair:
            ops = method_changes(pair["before"], pair["after"])
            if ops:
                items.append(["changed", key, ops])
        elif "after" in pair:
            items.append(["added", key, len(pair["after"].get("insns", []))])
        elif "before" in pair:
            items.append(["removed", key])
        else:
            items.append([changed[sig], key])
            without_code += "(" in sig and changed[sig] != "removed" and not sig.startswith(OWN_CODE)
    items.sort(key=lambda x: json.dumps(x, sort_keys=True))
    digest = hashlib.sha256(json.dumps(items, sort_keys=True, separators=(",", ":")).encode()).hexdigest()
    return {"digest": digest, "methods": len(items), "items": items, "without_code": without_code}


def from_comparison(doc, patches=()):
    """Signature from a stock-vs-patched comparison receipt (`methods[{sig, change, window: [before, after]}]`,
    `fields[{sig, change}]`, `resources[...]`, `manifest_unchanged`). Windows are local excerpts around the first
    difference; their equal parts cancel out in the diff, so the result depends only on what was changed.
    The lists are cut (50 methods, 3 instructions each), so the receipt's `code` (compute() over the whole dump) is part of
    the signature, and `complete` says whether that covers every change. Without it equal digests are no proof."""
    code = doc.get("code") or {}
    items = []
    for m in doc.get("methods") or []:
        key = normalize_ref(m.get("sig"))
        win = m.get("window") or [[], []]
        if m.get("change") == "changed" and len(win) == 2:
            items.append(["changed", key, method_changes({"insns": win[0]}, {"insns": win[1]})])
        else:
            items.append([m.get("change") or "touched", key])
    for f in doc.get("fields") or []:
        items.append(["field-" + (f.get("change") or "touched"), normalize_ref(f.get("sig"))])
    for r in doc.get("resources") or []:
        items.append(["resource", r if isinstance(r, str) else json.dumps(r, sort_keys=True)])
    items.append(["manifest_unchanged", bool(doc.get("manifest_unchanged"))])
    items.append(["patches", sorted(patches)])
    items.append(["code", code.get("digest")])
    # Receipts from different comparison helpers are not comparable (the format and windows change).
    items.append(["helper", (doc.get("helper") or {}).get("sha256")])
    items.sort(key=lambda x: json.dumps(x, sort_keys=True))
    digest = hashlib.sha256(json.dumps(items, sort_keys=True, separators=(",", ":")).encode()).hexdigest()
    return {"digest": digest, "methods": len(doc.get("methods") or []), "items": items,
            "complete": bool(code.get("digest")) and code.get("without_code") == 0}


def explain(old, new, limit=10):
    """Human-readable differences between two signatures (for the diagnosis bundle)."""
    a = {json.dumps(x, sort_keys=True) for x in old.get("items", [])}
    b = {json.dumps(x, sort_keys=True) for x in new.get("items", [])}
    gone = [json.loads(x)[:2] for x in sorted(a - b)][:limit]
    came = [json.loads(x)[:2] for x in sorted(b - a)][:limit]
    return {"same": a == b, "only_before": gone, "only_after": came}
