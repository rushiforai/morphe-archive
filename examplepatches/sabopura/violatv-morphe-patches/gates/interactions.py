"""Where ViolaTV's switches can affect each other, found in the code, for gate G8's settings (gates/pairwise.py).

Every pair of switches is tried in all four on/off combinations (pairwise). A fault that needs three switches at
once is missed by that unless the three share something one of them changes and another reads. This lists those
shared things, by kind, from the patched app's ledger and the extension's sources:

  method   a Twitch method two features hook (G8 fails on one that is not two calls replaced side by side);
  class    a Twitch class whose methods several features hook (one screen part, changed by each);
  hooks    a hook layer features share (the ledger's "UsesSharedHooks": the player's events, React Native's
           answers, the settings rows, the ad requests);
  player   a property of the player a feature writes (speed, volume, latency, pause, retry), and those that
           read it;
  code     an extension class that reads more than one feature's switch (its static state and its settings);
  resource a Twitch resource (a view's id, a layout, a string) the code of more than one feature looks up by name.
Listed but not grouped: "dispatch" (a shared hook or watcher that hands each feature the same event; each reads its
own switch and fails alone) and "preview" (ViolaTV's settings pages drawing a sample from several switches).

A thing shared by three switches or more is a group: gate G8 tries every combination of its switches
(gates/pairwise.py, covering()). pairwise-rationale.md (violatv-tools/board/QA-1.1.0) says what this still misses.

usage: python -I gates/interactions.py <patched-with-every-patch.apk> <out.json> [--twitch <base.apk>]
"""
import argparse
import json
import pathlib
import re
import subprocess
import sys

GATES = pathlib.Path(__file__).resolve().parent
ROOT = GATES.parent
sys.path.insert(0, str(GATES))
import smoke  # noqa: E402

SOURCES = ROOT / "extensions" / "extension" / "src" / "main" / "java"
FEATURES = ROOT / "registry" / "build" / "generated" / "extension" / "io" / "github" / "sabopura" / "violatv" / "core" / "Features.java"
INJECTION = re.compile(r"^(SkipIf|ReplaceReturn|ReplaceResult|ReplaceCalls) (L[^;]+;)->([^ (]+\([^ ]*)")
PLAYER_WRITES = ("setSpeed", "setRate", "setVolume", "setLowLatency", "retry", "pause")
PLAYER_READS = ("rateOf", "volumeOf", "latencyOf", "stateOf", "positionOf")
# Code that passes the same event to each feature in turn, each reading its own switch and failing alone (the
# player's shared hooks, the start of the app's screen watchers, the settings rows): sharing it is not an effect of one
# feature on another; what the features then change (the player's properties, its views, its menu) is listed by itself.
DISPATCH_CODE = {"AppStart", "PlayerEvents", "OnScreen"}
DISPATCH_HOOKS = {"core.player_hooks", "core.settings"}
# ViolaTV's settings screen draws previews that read many switches (the tour checks those pages); they don't change Twitch.
PREVIEW = re.compile(r"(Preview|Sample)$")
# Names too common to say two features touch the same thing (a resource name that is also an English word the
# code uses for something else).
COMMON = {"id", "string", "layout", "drawable", "color", "dimen", "style", "attr", "menu", "raw", "font", "anim",
          "text", "title", "name", "value", "type", "icon", "image", "small", "large", "default", "none", "on", "off"}


def constants():
    """{constant name: key} for every feature, from the generated Features.java."""
    text = FEATURES.read_text(encoding="utf-8")
    keys = re.findall(r'"([a-z]+\.[a-z0-9_]+)"', re.search(r"KEYS = \{(.*?)\};", text, re.S).group(1))
    found = {}
    for name, value in re.findall(r"public static final int ([A-Z0-9_]+) = (\d+);", text):
        if name != "COUNT" and int(value) < len(keys) and keys[int(value)].upper().replace(".", "_") == name:
            found[name] = keys[int(value)]
    return found


def owner(constant, features):
    """The feature a Features constant belongs to: itself, or for CHECK_/CHOICE_/LIST_ ones the feature whose
    name starts it (the longest)."""
    if constant in features:
        return features[constant]
    bare = re.sub(r"^(CHECK|CHOICE|LIST|NUMBER|TEXT)_", "", constant)
    best = max((name for name in features if bare.startswith(name + "_")), key=len, default=None)
    return features[best] if best else None


def code_things(sources, features):
    """[(kind, name, {feature: role})] from the extension's sources: the classes that read several features'
    switches, the player properties written and read, and the string literals each class uses (for resources)."""
    things, literals = [], {}
    for path in sorted(pathlib.Path(sources).rglob("*.java")):
        text = path.read_text(encoding="utf-8")
        name = path.stem
        used = {owner(c, features) for c in re.findall(r"Features\.([A-Z0-9_]+)", text)} - {None}
        if len(used) > 1 and name not in DISPATCH_CODE:
            kind = "preview" if PREVIEW.search(name) or path.parent.name == "ui" else "code"
            things.append((kind, name, {f: "reads" for f in used}))
        for call in PLAYER_WRITES + PLAYER_READS:
            if re.search(rf"PlayerEvents\.{call}\(", text) and used:
                prop = {"setSpeed": "rate", "setRate": "rate", "rateOf": "rate", "setVolume": "volume", "volumeOf": "volume",
                        "setLowLatency": "latency", "latencyOf": "latency", "retry": "state", "pause": "state",
                        "stateOf": "state", "positionOf": "position"}[call]
                role = "writes" if call in PLAYER_WRITES else "reads"
                things.append(("player", prop, {f: role for f in used}))
        if used and not PREVIEW.search(name) and path.parent.name != "ui":
            # A resource's own name: with an underscore (a single word such as "live" or "data" is anything's).
            literals[name] = (set(re.findall(r'"([a-z][a-z0-9]*_[a-z0-9_]+)"', text)), used)
    return things, literals


def resource_things(literals, names):
    """A Twitch resource name ([names]) that the code of more than one feature uses."""
    by_name = {}
    for _, (words, used) in literals.items():
        for word in words & names:
            by_name.setdefault(word, set()).update(used)
    return [("resource", word, {f: "looks up" for f in used}) for word, used in sorted(by_name.items()) if len(used) > 1]


def ledger_things(ledger):
    things, methods, classes, shared = [], {}, {}, {}
    for feature, entries in ledger.get("applied", {}).items():
        for entry in entries:
            match = INJECTION.match(entry)
            if match:
                methods.setdefault(f"{match.group(2)}->{match.group(3)}", set()).add(feature)
                classes.setdefault(match.group(2), set()).add(feature)
            elif entry.startswith("UsesSharedHooks "):
                host = entry.split(" ", 1)[1]
                shared.setdefault(host, {host}).add(feature)
    things += [("method", m, {f: "hooks" for f in fs}) for m, fs in methods.items() if len(fs) > 1]
    things += [("class", c, {f: "hooks" for f in fs}) for c, fs in classes.items() if len(fs) > 1]
    things += [("hooks" if h not in DISPATCH_HOOKS else "dispatch", h, {f: "uses" for f in fs}) for h, fs in shared.items() if len(fs) > 1]
    return things


def twitch_resources(apk):
    aapt2 = smoke.AAPT2
    dump = subprocess.run([str(aapt2), "dump", "resources", str(apk)], capture_output=True, text=True, encoding="utf-8",
                          errors="replace").stdout
    return set(re.findall(r"^\s+resource 0x[0-9a-f]+ [a-z]+/([A-Za-z0-9_]+)", dump, re.M))


def merged(things, switches):
    """Things narrowed to switches (a feature without one is always on), the same set of switches once per kind+name."""
    out, player = [], {}
    for kind, name, roles in things:
        roles = {f: r for f, r in roles.items() if f in switches}
        if kind == "player":
            # One per property, every feature that writes or reads it (each class names its own), kept when one writes.
            entry = player.setdefault(name, {"kind": "player", "name": name, "roles": {}})
            for f, r in roles.items():
                entry["roles"][f] = "writes" if "writes" in (r, entry["roles"].get(f)) else r
        elif len(roles) > 1:
            out.append({"kind": kind, "name": name, "features": sorted(roles), "roles": roles})
    for entry in player.values():
        if "writes" in entry["roles"].values() and len(entry["roles"]) > 1:
            entry["features"] = sorted(entry["roles"])
            out.append(entry)
    return out


def groups(things, full=6):
    """The distinct sets of three switches or more that share a thing, each with what they share."""
    found = {}
    for t in things:
        if len(t["features"]) >= 3 and t["kind"] not in ("preview", "dispatch"):
            found.setdefault(tuple(t["features"]), []).append(f"{t['kind']} {t['name']}")
    # A set inside a bigger one is tried with it only if the bigger one gives at least as strong coverage
    # (never absorb a 4..full group needing all 2^n combinations into a >full group that only gets 3-wise).
    sets = sorted(found, key=len, reverse=True)
    kept = {}
    for s in sets:
        bigger = next((k for k in kept if set(s) <= set(k) and (len(k) <= full or len(s) <= 3 or len(s) > full)), None)
        if bigger:
            kept[bigger] += found[s]
        else:
            kept[s] = list(found[s])
    return [{"features": list(s), "shared": sorted(set(v))} for s, v in kept.items()]


def find(apk, twitch=None, switches=None):
    import pairwise
    switches = set(switches or pairwise.switches())
    features = constants()
    things = ledger_things(smoke.ledger(apk))
    code, literals = code_things(SOURCES, features)
    things += code
    if twitch:
        things += resource_things(literals, twitch_resources(twitch))
    things = merged(things, switches)
    return {"things": things, "groups": groups(things)}


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("apk")
    parser.add_argument("out")
    parser.add_argument("--twitch")
    a = parser.parse_args(argv[1:])
    result = find(a.apk, a.twitch)
    pathlib.Path(a.out).write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    kinds = {}
    for t in result["things"]:
        kinds[t["kind"]] = kinds.get(t["kind"], 0) + 1
    print("things shared by two switches or more: " + ", ".join(f"{k} {v}" for k, v in sorted(kinds.items())))
    for g in result["groups"]:
        print(f"  group of {len(g['features'])}: {', '.join(g['features'])}  <- {'; '.join(g['shared'][:4])}"
              f"{' ...' if len(g['shared']) > 4 else ''}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
