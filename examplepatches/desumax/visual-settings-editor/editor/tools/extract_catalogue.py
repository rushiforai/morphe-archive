#!/usr/bin/env python3
"""
Extracts a machine-readable catalogue of every YouTube preference that
Morphe patches expose, by statically reading a checkout of morphe-patches:

  * extensions/**/Settings*.java      -> key, type, default, reboot, parents
  * patches/**/*.kt                   -> which patch adds it, preference widget,
                                         settings screen / sub-screen
  * addresources/values/**/strings.xml -> titles, summaries, list entries

Usage: extract_catalogue.py <morphe-patches checkout> <out.json> [<last reviewed catalogue.json>]

With a third argument, the settings and list values that catalogue did not have are written as
"newSince": the editor tags them "New" and answers a press with "Preview unsupported yet" until
they get previews (Max, Dec 2). Pass the catalogue the previews were last reviewed against, every
time: a run without it drops the list.

Nothing here modifies Morphe. The output is the single source of truth the
visual editor reads; anything the editor has no adapter for falls back to
the "Misc" list automatically.
"""
import json, re, sys, subprocess, xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(sys.argv[1]).resolve()
OUT = Path(sys.argv[2])
SINCE = Path(sys.argv[3]) if len(sys.argv) > 3 else None

# --------------------------------------------------------------- strings
# Android string resources escape @ ? ' " with a backslash, and write \n \t \uXXXX: the escapes are not part of the text
# (Max, Dec 8: Channel name format showed "\@handle (Channel name)"). Array items too, which kept every escape.
def android_unescape(v):
    v = v.strip()
    if len(v) > 1 and v[0] == '"' and v[-1] == '"': v = v[1:-1]
    return re.sub(r'\\(u[0-9a-fA-F]{4}|.)', lambda m: chr(int(m.group(1)[1:], 16)) if m.group(1)[0] == "u" and len(m.group(1)) == 5
                  else {"n": "\n", "t": "\t"}.get(m.group(1), m.group(1)), v)

def load_strings():
    strings, arrays = {}, {}
    base = ROOT / "patches/src/main/resources/addresources/values"
    for sub in ("shared", "shared-youtube", "youtube", "sponsorblock"):
        for f in ("strings.xml", "arrays.xml"):
            p = base / sub / f
            if not p.exists():
                continue
            tree = ET.parse(p)
            for el in tree.getroot().iter():
                name = el.get("name")
                if not name:
                    continue
                if el.tag == "string":
                    v = "".join(el.itertext()).strip()
                    if len(v) > 1 and v[0] == '"' and v[-1] == '"': v = v[1:-1]
                    strings[name] = android_unescape(v)
                elif el.tag == "string-array":
                    arrays[name] = [android_unescape("".join(i.itertext()).strip()) for i in el.findall("item")]
    return strings, arrays

STRINGS, ARRAYS = load_strings()

# strings of YouTube's own app that Morphe's resources point at (they are not in Morphe's strings): App name's first
# choice is "@string/application_name", the app's own name (Max, Dec 2: the preview showed that reference as text)
YOUTUBE_OWN = {"application_name": "YouTube"}
def res(s):
    if s and s.startswith("@string/"):
        return STRINGS.get(s[8:]) or YOUTUBE_OWN.get(s[8:], s)
    return s

# --------------------------------------------------------------- java settings
# (a declaration ends at ");" or, with a body of its own, at ") {": Morphe 2.7's CAPTION_RECENT_LANGUAGES overrides a
# method there, and read up to the next ");" it swallowed the setting declared after it, Show more languages, Dec 19)
SETTING_RE = re.compile(
    r'public\s+static\s+final\s+(\w+)(?:<[^>]*>)?\s+(\w+)\s*=\s*new\s+(\w+)(?:<[^>]*>)?\(\s*"([^"]+)"\s*,(.*?)\)(?:;|\s*\{)\s*$',
    re.S | re.M)

def split_top(s):
    out, depth, cur, q = [], 0, "", None
    for ch in s:
        if q:
            cur += ch
            if ch == q: q = None
            continue
        if ch in "\"'": q = ch
        elif ch in "([{<": depth += 1
        elif ch in ")]}>": depth -= 1
        if ch == "," and depth == 0:
            out.append(cur.strip()); cur = ""
        else:
            cur += ch
    if cur.strip(): out.append(cur.strip())
    return out

class Computed(str):
    """A default Morphe works out while it runs (a method call, a device check): there is no value to
    copy, so the catalogue records the expression apart from the default and leaves the default empty."""

# Named number constants the defaults use (NICONICO_COMMENTS_MAX_LENGTH_NO_LIMIT = 0), by name.
def load_constants():
    consts = {}
    for f in (ROOT / "extensions").rglob("*.java"):
        if not any(part in ("shared", "shared-youtube", "youtube") for part in f.relative_to(ROOT / "extensions").parts[:1]): continue
        for m in re.finditer(r'static\s+final\s+(?:int|long|float|double)\s+(\w+)\s*=\s*(-?[\d_.]+)[LlFfDd]?\s*;', f.read_text(encoding="utf-8", errors="ignore")):
            consts.setdefault(m.group(1), m.group(2).replace("_", ""))
    return consts

CONSTS = load_constants()

# Named String constants the availability rules compare with (TranscriptTranslator.TRANSLATION_SERVICE_OPENROUTER =
# "openrouter"), by name; a name two classes give different values is left out. Before, the rule compared the
# setting with the constant's NAME, so OpenRouter API key stayed locked whatever provider was picked (Dec 7).
def load_string_constants():
    seen = {}
    for f in (ROOT / "extensions").rglob("*.java"):
        if not any(part in ("shared", "shared-youtube", "youtube") for part in f.relative_to(ROOT / "extensions").parts[:1]): continue
        for m in re.finditer(r'static\s+final\s+String\s+([A-Z][A-Z0-9_]+)\s*=\s*"([^"\\]*)"\s*;', f.read_text(encoding="utf-8", errors="ignore")):
            seen.setdefault(m.group(1), set()).add(m.group(2))
    return {k: next(iter(v)) for k, v in seen.items() if len(v) == 1}

STRING_CONSTS = load_string_constants()

def strip_comments(raw):
    # comments go, string literals stay whole ("https://..." is not a comment)
    return re.sub(r'("(?:\\.|[^"\\])*")|/\*.*?\*/|//[^\n]*', lambda m: m.group(1) or '', raw, flags=re.S).strip()

def norm_default(t, raw):
    raw = strip_comments(raw)
    if raw in ("TRUE", "true", "Boolean.TRUE"): return True
    if raw in ("FALSE", "false", "Boolean.FALSE"): return False
    if t in ("IntegerSetting", "LongSetting", "FloatSetting"):
        num = CONSTS.get(raw.split(".")[-1], raw) if re.fullmatch(r'[\w.]*[A-Z_][A-Z0-9_]*', raw) else raw
        try: return float(num.rstrip("fFdD")) if t == "FloatSetting" else int(num.rstrip("lL").replace("_", ""))
        except ValueError: return Computed(raw)
    if t == "StringSetting":
        m = re.fullmatch(r'"(.*)"', raw, re.S)
        return bytes(m.group(1), "utf-8").decode("unicode_escape") if m else Computed(raw)
    if t == "EnumSetting":
        m = re.fullmatch(r'[\w.]*?\b([A-Z][A-Z0-9_]*)', raw)
        return m.group(1) if m else Computed(raw)
    return Computed(raw)

def load_settings():
    files = [
        "extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/SharedSettings.java",
        "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/settings/SharedYouTubeSettings.java",
        "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/Settings.java",
    ]
    # Morphe has moved its declarations between files before (BaseSettings became SharedSettings, the
    # shared YouTube file was split off): a file that is gone is skipped with a warning, and any other
    # file of the YouTube extensions that declares "morphe_" settings is read too, so a move or a new
    # file changes nothing here.
    missing = [f for f in files if not (ROOT / f).exists()]
    for f in missing: print("warning: settings file not found, skipped:", f, file=sys.stderr)
    files = [f for f in files if f not in missing]
    for sub in ("shared", "shared-youtube", "youtube"):
        for jf in sorted((ROOT / "extensions" / sub).rglob("*.java")):
            rel = jf.relative_to(ROOT).as_posix()
            if rel in files or "/settings/" not in rel: continue
            if re.search(r'public\s+static\s+final\s+\w+Setting(?:<[^>]*>)?\s+\w+\s*=\s*new\s+\w+Setting(?:<[^>]*>)?\(\s*"morphe_', jf.read_text(encoding="utf-8", errors="ignore")):
                print("note: settings also declared in", rel, file=sys.stderr); files.append(rel)
    if not files: sys.exit("no settings declarations found under " + str(ROOT / "extensions"))
    settings, field_to_key, renames = {}, {}, {}
    texts = []
    for f in files:
        text = (ROOT / f).read_text(encoding="utf-8")
        texts.append(text)
        # remember the "// Section" comment that precedes each declaration
        sections = [(m.start(), m.group(1).strip()) for m in re.finditer(r'^\s*//\s*([A-Z][^\n]{0,40})$', text, re.M)]
        for m in SETTING_RE.finditer(text):
            decl_t, field, cls, key, rest = m.groups()
            args = split_top(rest)
            default = norm_default(cls, args[0]) if args else None
            # settings shared with YouTube Music (Discord Rich Presence): this catalogue is YouTube's, so its default
            # is the YouTube side of IS_YOUTUBE_MUSIC ? music : youtube
            ym = re.match(r'IS_YOUTUBE_MUSIC\s*\?\s*(.+?)\s*:\s*(.+)$', strip_comments(args[0])) if args else None
            if ym: default = norm_default(cls, ym.group(2))
            vd = re.match(r'(?:VersionCheckPatch\.)?IS_(\d+)_(\d+)_OR_GREATER\s*\?\s*(.+?)\s*:\s*(.+)$', strip_comments(args[0])) if args else None
            version_default = {"when": "V(%d,%d)" % (int(vd.group(1)), int(vd.group(2))), "then": norm_default(cls, vd.group(3)), "else": norm_default(cls, vd.group(4))} if vd else None
            if version_default and any(isinstance(version_default[x], Computed) for x in ("then", "else")): version_default = None
            computed = None
            if version_default: default = version_default["else"] # the value on the oldest supported version
            elif isinstance(default, Computed): computed, default = str(default), None
            flags = [a for a in args[1:] if a in ("true", "false", "TRUE", "FALSE")]
            dialog = next((a.strip('"') for a in args[1:] if a.startswith('"')), None)
            avail = next((a for a in args[1:] if "parent" in a or "Availability" in a or ".availability(" in a), None)
            sec = None
            for pos, name in sections:
                if pos < m.start(): sec = name
            settings[key] = {
                "key": key, "field": field,
                "type": cls.replace("Setting", "").lower(),
                "default": default,
                "rebootApp": flags[0].lower() == "true" if flags else False,
                "includeWithImport": (flags[1].lower() == "true") if len(flags) > 1 else True,
                "dialog": res("@string/" + dialog) if dialog else None,
                "availability": avail,
                "versionDefault": version_default,
                "computedDefault": computed,
                "sourceSection": sec,
                "sourceFile": f.split("/")[-1],
            }
            field_to_key[field] = key
    # Renamed settings: Morphe keeps the old key as a DEPRECATED_ field and copies its value over with
    # migrateOldSettingToNew(OLD, NEW). The map (old key -> new key) lets the editor serve a build of
    # Morphe from before a rename, and lets check_drift.py name the replacement of a stale hint.
    any_key = {}
    for text in texts:
        for m in re.finditer(r'static\s+final\s+\w+(?:<[^>]*>)?\s+(\w+)\s*=\s*new\s+\w+(?:<[^>]*>)?\(\s*"([^"]+)"', text): any_key.setdefault(m.group(1), m.group(2))
    for text in texts:
        for m in re.finditer(r'migrateOldSettingToNew\(\s*(\w+)\s*,\s*(\w+)\s*\)', text):
            a, b = any_key.get(m.group(1)), any_key.get(m.group(2))
            if a and b and a != b: renames[a] = b
    # resolve parent(FIELD) references into keys
    for s in settings.values():
        a = s.get("availability")
        if not a: continue
        # one source for both apps (`IS_YOUTUBE_MUSIC ? parent(COMMENT_TRANSLATE) : null`): YouTube's side is the rule
        a = re.sub(r'\bIS_YOUTUBE_MUSIC\s*\?.*?\s:\s', '', a, flags=re.S)
        # parentNot(LIST, Enum.A): any choice but A. Read as "LIST is off", which a list never is, it locked the row for good
        # (Morphe 2.9 made lists of switches: Avoid the display cutout under Hide status bar, Dec 27)
        not_value = r'parentNot\(\s*([A-Z][A-Z0-9_]+)\s*,\s*(?:\w+\.)*(\w+)\s*\)'
        rules = []
        def take(m):
            found = [(field_to_key[f], v) for f, v in re.findall(not_value, m.group(0)) if f in field_to_key]
            if found: rules.append({"js": " || ".join('S("%s") !== "%s"' % x for x in found), "parents": [k for k, _ in found]})
            return "()"
        a = re.sub(r'parentsAny\(\s*%s(?:\s*,\s*%s)*\s*\)' % (not_value, not_value), take, a)
        a = re.sub(not_value, take, a)
        deps = []
        for kind, inner in re.findall(r'(parentsAll|parentsAny|parentNot|parent)\(([^()]*(?:\([^()]*\))?[^()]*)\)', a):
            for tok in re.findall(r'\b[A-Z][A-Z0-9_]+\b', inner):
                if tok in field_to_key:
                    deps.append({"key": field_to_key[tok], "mode": "not" if kind == "parentNot" else ("any" if kind == "parentsAny" else "all")})
        s["parents"] = deps
        # SETTING.availability(Enum.A, Enum.B): available while that list setting holds one of those values
        # (Custom font file needs Font set to "Custom font file"; the download menus need a download mode)
        s["valueRules"] = rules + [{"js": " || ".join('S("%s") === "%s"' % (field_to_key[f], v.split(".")[-1]) for v in re.findall(r'[\w.]+', vals)), "parents": [field_to_key[f]]}
                           for f, vals in re.findall(r'\b([A-Z][A-Z0-9_]+)\.availability\(([^()]*)\)', a) if f in field_to_key]
        s["lambdas"] = [x.strip().split("->", 1)[1].strip() for part in re.findall(r'parentsAll\((.*)\)\s*$', strip_comments(s["availability"]), re.S)
                        for x in (y.replace("\u2192", "->") for y in split_top(part.replace("->", "\u2192"))) if re.match(r'\(\)\s*->', x.strip())]
        s["customAvailability"] = re.findall(r'new (?:\w+\.)*(\w+Availability)', a)
        s["availabilityArgs"] = {m.group(1): m.group(2).split(".")[-1] for m in re.finditer(r'new (?:\w+\.)*(\w+Availability)\(\s*([\w.]+)\s*\)', a)}
    return settings, field_to_key, renames

SETTINGS, FIELD_TO_KEY, RENAMES = load_settings()

# Sliders: Morphe registers each one's range with SeekBarPreference.register(new SeekBarConfig(SETTING,
# min, max, step, unit[, divisor[, labels]])), and clampToRange keeps every read inside it. The editor's
# wheel and every preview that reads the value use this range, so they move the way Morphe does. A label takes
# the number's place at that end ("No limit", list-controls.js rangeLabel).
def load_seekbars():
    out = {}
    for f in (ROOT / "extensions").rglob("*.java"):
        if f.relative_to(ROOT / "extensions").parts[0] not in ("shared", "shared-youtube", "youtube"): continue
        text = f.read_text(encoding="utf-8", errors="ignore")
        if "SeekBarConfig(" not in text: continue
        for m in re.finditer(r'new\s+SeekBarConfig\(((?:[^()]|\([^()]*\))*)\)', strip_comments(text)):
            args = split_top(m.group(1))
            if len(args) < 5: continue
            field, unit, labels = args[0].split(".")[-1], args[4].strip('"'), args[6:]
            vals = []
            for n in args[1:4] + (args[5:6] or ["1"]):
                n = CONSTS.get(n.split(".")[-1], n)
                try: vals.append(int(str(n).rstrip("lL").replace("_", "")))
                except ValueError: vals.append(None)
            key = FIELD_TO_KEY.get(field)
            if not key or None in vals[:3]: continue
            r = {"min": vals[0], "max": vals[1], "step": vals[2] or 1, "unit": unit}
            if vals[3] and vals[3] != 1: r["divisor"] = vals[3]
            for end, label in zip(("maxLabel", "minLabel"), reversed(labels)): # (..., maxLabel) or (..., minLabel, maxLabel)
                sf = re.search(r'\bsf\(\s*"(\w+)"', label)
                if sf and STRINGS.get(sf.group(1)): r[end] = STRINGS[sf.group(1)]
            out[key] = r
    return out

SEEKBARS = load_seekbars()

# --------------------------------------------------------------- availability rules
# Setting.Availability classes decide when Morphe greys a preference out. Their isAvailable()
# bodies are translated into small JS expressions over S("key") (current value) and V(maj, min)
# (YouTube version check), so the editor follows the same rules. Anything that depends on the
# device or on code the translator does not understand becomes "true" and is listed in "unknown".
def _block(text, open_idx):
    d, i = 0, open_idx
    while i < len(text):
        if text[i] == "{": d += 1
        elif text[i] == "}":
            d -= 1
            if d == 0: return text[open_idx + 1:i]
        i += 1
    return text[open_idx + 1:]

def _java_expr_to_js(expr, locals_, helpers, unknown):
    e = re.sub(r'\s+', ' ', expr).strip()
    for name, val in locals_.items():
        e = re.sub(r'\b%s\b(?!\s*\()' % re.escape(name), "(" + val + ")", e)
    # String.equals("X") -> === "X"
    e = re.sub(r'\.equals\(([^()]*)\)', r' == \1', e)
    def setting(m):
        k = FIELD_TO_KEY.get(m.group(1))
        if k: return 'S("%s")' % k
        unknown.append(m.group(1)); return "null"
    # Settings.X.isSetToDefault() -> D("key") (the editor compares the value with its default); without
    # this the setting's name was lost and the rule could never pass
    def is_default(m):
        k = FIELD_TO_KEY.get(m.group(1))
        if k: return 'D("%s")' % k
        unknown.append(m.group(1)); return "true"
    e = re.sub(r'\b(?:Settings|SharedYouTubeSettings|SharedSettings|BaseSettings)\.([A-Z0-9_]+)\.isSetToDefault\(\)', is_default, e)
    e = re.sub(r'\b(?:Settings|SharedYouTubeSettings|SharedSettings|BaseSettings)\.([A-Z0-9_]+)\.get\(\)', setting, e)
    # enum helper methods on a setting value, e.g. type.isModern()
    e = re.sub(r'(S\("[^"]+"\)|\(S\("[^"]+"\)\))\.(\w+)\(\)', lambda m: ENUM_METHODS[m.group(2)].replace("X", m.group(1)) if m.group(2) in ENUM_METHODS else (unknown.append(m.group(0)) or 'U("%s")' % m.group(2)), e)
    def helper(m):
        nm = m.group(1)
        if nm in ("S", "V", "U", "D"): return m.group(0)
        if nm == "isPatchIncluded": return "true" # false in the source, true once the patch is in (a rule with it could never pass)
        if nm in helpers and not m.group(2).strip(): return "(" + helpers[nm] + ")"
        unknown.append(nm + "()"); return 'U("%s")' % nm
    e = re.sub(r'\b(?:[A-Za-z]\w*\.)*(\w+)\(((?:[^()]|"[^"]*")*)\)', helper, e)
    e = re.sub(r'\bVersionCheckPatch\.IS_(\d+)_(\d+)_OR_GREATER\b', r'V(\1,\2)', e)
    # the Android version (Glass menus: Build.VERSION.SDK_INT >= Build.VERSION_CODES.S): U("sdkInt") is the device's API
    # level (the phone's in the app, a current Android in the preview) and each code name its number; before, both
    # became quoted words and the rule was always false, so the preview locked Glass menus for good (Dec 7)
    e = re.sub(r'\b(?:android\.os\.)?(?:Build\.)?VERSION\.SDK_INT\b|(?<![\w."])SDK_INT\b', 'U("sdkInt")', e)
    if 'U("sdkInt")' in e:
        def api(m):
            n = ANDROID_API.get(m.group(1))
            if n is None: unknown.append(m.group(0)); return "999"
            return str(n)
        e = re.sub(r'\b(?:android\.os\.)?(?:Build\.)?VERSION_CODES\.([A-Z][A-Z0-9_]*)\b', api, e)
        e = re.sub(r'(?<![\w."])(%s)\b(?![\w"(])' % "|".join(sorted(ANDROID_API, key=len, reverse=True)), api, e)
    # a String constant compared with: its value (Class.NAME or a static import's bare NAME, right of == / !=)
    e = re.sub(r'(={2,3}|!==?)\s*(?:[A-Z]\w*\.)*([A-Z][A-Z0-9_]+)\b(?![\w"(.])', lambda m: '%s "%s"' % (m.group(1), STRING_CONSTS[m.group(2)]) if m.group(2) in STRING_CONSTS else m.group(0), e)
    e = re.sub(r'\b(?:[A-Z]\w*\.)+([A-Z][A-Z0-9_]+)\b', r'"\1"', e)  # Enum.VALUE
    e = re.sub(r'(?<![\w"])([A-Z][A-Z0-9_]{2,})(?![\w"(])', r'"\1"', e)  # bare enum constant
    e = e.replace("==", "===").replace("!===", "!==")
    e = re.sub(r'(S\("[^"]+"\))\.\w+', lambda m: (unknown.append(m.group(0)) or "true"), e)  # field access on a value
    if re.search(r'\b[a-z_]\w*\.[a-z]', re.sub(r'"[^"]*"', '""', e)):
        unknown.append(e); return "true"
    return e

# android.os.Build.VERSION_CODES: code name -> API level
ANDROID_API = {"M": 23, "N": 24, "N_MR1": 25, "O": 26, "O_MR1": 27, "P": 28, "Q": 29, "R": 30, "S": 31, "S_V2": 32,
               "TIRAMISU": 33, "UPSIDE_DOWN_CAKE": 34, "VANILLA_ICE_CREAM": 35, "BAKLAVA": 36}

ENUM_METHODS = {
    # MiniplayerPatch.MiniplayerType.isModern(): types with a modernPlayerType
    "isModern": '["MODERN_1","MODERN_2","MODERN_3","MODERN_4","MODERN_5","MINIMAL_BAR","MINIMAL_BAR_2"].includes(X)',
    # ThemeColorPatch.ThemeColor.isCustom(): kind() == Kind.CUSTOM, only the CUSTOM value of either theme
    "isCustom": '(X == "CUSTOM")',
}

def _availability_source(text, consts):
    """Rules written once and reused (Morphe 2.8's miniplayer), spelled out in each class that uses them: a base class
    given its values (`extends MiniplayerTypeAvailability { super(MODERN_1); }`), another rule asked by name
    (`MODERN.isAvailable()`) and a constant worked out elsewhere (SpoofAppVersionPatch.HAS_EXPERIMENTAL_ICONS)."""
    body_of = lambda name: next((_block(text, m.end() - 1) for m in re.finditer(r'class %s\s[^{]*\{' % name, text)), "")
    says = lambda body, method: (re.search(r'%s\(\)\s*\{\s*(?://[^\n]*\s*)*return ([^;]+);\s*\}' % method, body) or [None, None])[1]
    for m in list(re.finditer(r'class (\w+Availability) extends (\w+Availability)\s*\{', text)):
        own, base = _block(text, m.end() - 1), body_of(m.group(2))
        of, args = re.match(r'\w+\.contains\((.+)\)$', says(base, "isAvailable") or ""), re.search(r'super\(([^)]*)\)', own)
        if not of or not args: continue
        is_one = "(%s)" % " || ".join("%s == %s" % (of.group(1), v.strip()) for v in args.group(1).split(","))
        text += "\nclass %s implements Setting.Availability { boolean isAvailable() { return %s; } List getParentSettings() { return %s; } }" % (
            m.group(1), (says(own, "isAvailable") or "super.isAvailable()").replace("super.isAvailable()", is_one),
            says(own, "getParentSettings") or says(base, "getParentSettings"))
    for m in list(re.finditer(r'Setting\.Availability (\w+) = new (\w+)\(\);', text)):
        rule, parents = says(body_of(m.group(2)), "isAvailable"), says(body_of(m.group(2)), "getParentSettings")
        if rule: text = re.sub(r'\b%s\.isAvailable\(\)' % m.group(1), lambda _: "(%s)" % rule, text)
        if parents: text = re.sub(r'\b%s\.getParentSettings\(\)' % m.group(1), lambda _: parents, text)
    return re.sub(r'\b[A-Z]\w+\.[A-Z][A-Z0-9_]+\b(?!\s*\()', lambda m: "(%s)" % consts[m.group(0)] if m.group(0) in consts else m.group(0), text)

def load_availability():
    rules, sources = {}, {f: f.read_text(encoding="utf-8") for f in (ROOT / "extensions").rglob("*.java")}
    consts = {"%s.%s" % (f.stem, m.group(1)): m.group(2) for f, x in sources.items()
              for m in re.finditer(r'public static final boolean (HAS_\w+)\s*=\s*([^;]+);', x)}
    for f, text in sources.items():
        if "Setting.Availability" not in text: continue
        text = _availability_source(text, consts)
        helpers = {}
        for m in re.finditer(r'(?:private|public)?\s*static boolean (\w+)\(\)\s*\{', text):
            body = _block(text, m.end() - 1)
            loc = {lm.group(1): lm.group(2) for lm in re.finditer(r'\w+ (\w+) = ([^;]+);', body)}
            r = re.search(r'return ([^;]+);', body)
            if r and body.count("return") == 1:
                helpers[m.group(1)] = _java_expr_to_js(r.group(1), loc, {}, [])
        for m in re.finditer(r'class (\w+Availability)\s+implements Setting\.Availability\s*\{', text):
            body = _block(text, m.end() - 1)
            im = re.search(r'boolean isAvailable\(\)\s*\{', body)
            if not im: continue
            ib = _block(body, im.end() - 1)
            loc = {lm.group(1): lm.group(2) for lm in re.finditer(r'\w+ (\w+) = ([^;]+);', ib)}
            r = re.search(r'return ([^;]+);', ib)
            unknown = []
            cm = re.search(r'%s\(\s*[\w<>?,. ]+ (\w+)\s*\)' % m.group(1), body)
            fm = re.search(r'this\.(\w+)\s*=\s*%s' % cm.group(1), body) if cm else None
            param = fm.group(1) if fm else (cm.group(1) if cm else None)
            src = r.group(1) if r else ""
            # a setting handed to the class (ThemeColorCustomAvailability(THEME_COLOR_DARK)): param.get() is that
            # setting's value, bound per setting in bind() below (it used to become U("get"), always true)
            if param: src = re.sub(r'\b(?:this\.)?%s\.get\(\)' % re.escape(param), 'S("@param@")', src)
            # a rule kept in a field, `downloadMode = Settings.DOWNLOAD_MODE.availability(DownloadMode.EXTERNAL, ...)`: one of those values
            for name, of, values in re.findall(r'Setting\.Availability (\w+)\s*=\s*(Settings\.[A-Z0-9_]+)\.availability\(([^()]*)\)', body):
                src = re.sub(r'\b%s\.isAvailable\(\)' % name, lambda _: "(%s)" % " || ".join("%s.get() == %s" % (of, v.strip()) for v in values.split(",")), src)
            js = _java_expr_to_js(src, loc, helpers, unknown) if r and ib.count("return") == 1 else "true"
            pm = re.search(r'getParentSettings\(\)\s*\{([^}]*)\}', body)
            parents = [FIELD_TO_KEY[t] for t in re.findall(r'\.([A-Z0-9_]+)\b', pm.group(1)) if t in FIELD_TO_KEY] if pm else []
            if pm and param and re.search(r'\b%s\b' % re.escape(param), pm.group(1)): parents.append("@param@")
            rules[m.group(1)] = {"js": js, "parents": parents, "unknown": unknown, "param": param}
    return rules

AVAILABILITY = load_availability()

# A rule written in place, in a parentsAll(..., () -> !LiquidGlassSettings.isNavbarActive()): Match glass player controls edge
# stayed open while Liquid glass draws the bar, and changed nothing (Max, Dec 27). A method asked by name is read from its
# class: what it returns, with the fields it loaded from settings (enabled = Settings.LIQUID_GLASS.get()) spelled out.
def lambda_rule(expr):
    def method(m):
        text = next((f.read_text(encoding="utf-8") for f in (ROOT / "extensions").rglob(m.group(1) + ".java")), "")
        r = re.search(r'static boolean %s\(\)\s*\{\s*return ([^;]+);\s*\}' % m.group(2), text)
        if not r: return m.group(0)
        body = r.group(1)
        # (a helper of the same class handed the setting: `isActive(Settings.LIQUID_GLASS_NAVIGATION_BAR)`, Morphe 2.9)
        def handed(c):
            h = re.search(r'static boolean %s\(\w+ (\w+)\)\s*\{\s*return ([^;]+);\s*\}' % c.group(1), text)
            return "(" + re.sub(r'\b%s\b' % h.group(1), lambda _: c.group(2), h.group(2)) + ")" if h else c.group(0)
        body = re.sub(r'\b(\w+)\((Settings\.[A-Z0-9_]+)\)', handed, body)
        loaded = dict(re.findall(r'\b(\w+) = (Settings\.[A-Z0-9_]+\.get\(\));', text))
        return "(" + re.sub(r'\b[a-z]\w*\b(?!\()', lambda w: loaded.get(w.group(0), w.group(0)), body) + ")"
    e = re.sub(r'\b([A-Z]\w+)\.(is\w+)\(\)', method, expr)
    e = re.sub(r'(!?)("[^"]*")\.equals\(((?:\w+\.)*[A-Z0-9_]+\.get\(\))\)', lambda m: "%s %s %s" % (m.group(3), "!=" if m.group(1) else "==", m.group(2)), e)
    unknown = []
    js = _java_expr_to_js(e, {}, {}, unknown)
    return {"js": "true" if unknown else js.replace("true && ", ""), "parents": re.findall(r'S\("([^"]+)"\)', js), "unknown": unknown, "param": None}

# --------------------------------------------------------------- version guards in patches
# A preference registered inside `if (is_21_29_or_greater) { ... }` (or its else branch) only
# exists on those YouTube versions. guard_at() returns that condition as a JS expression over V().
def brace_map(text):
    pairs, stack, i, n = {}, [], 0, len(text)
    while i < n:
        c = text[i]
        if text.startswith("//", i):
            i = text.find("\n", i); i = n if i < 0 else i; continue
        if text.startswith("/*", i):
            i = text.find("*/", i); i = n if i < 0 else i + 2; continue
        if c == '"':
            j = i + 1
            while j < n and text[j] != '"': j += 2 if text[j] == "\\" else 1
            i = j + 1; continue
        if c == "{": stack.append(i)
        elif c == "}" and stack: pairs[stack.pop()] = i
        i += 1
    return pairs

def _cond_js(cond):
    c = re.sub(r'\bis_(\d+)_(\d+)_or_greater\b', r'V(\1,\2)', cond)
    rest = re.sub(r'V\(\d+,\d+\)|&&|\|\||!|\(|\)|\s', '', c)
    return c.strip() if not rest and "V(" in c else None

def expand_version_vals(text):
    """A version check given a name first, `val castWithoutAds = is_21_23_or_greater`, is written out where an `if` asks for it."""
    for m in re.finditer(r'\bval (\w+) = ([^\n"]*\bis_\d+_\d+_or_greater\b[^\n"]*)\n', text):
        if _cond_js(m.group(2)): text = re.sub(r'(\bif\s*\((?:[^()\n]|\([^()\n]*\))*?)\b%s\b' % m.group(1), lambda c: c.group(1) + ("(%s)" % m.group(2) if " " in m.group(2) else m.group(2)), text)
    return text

def _header_conds(text, open_idx, close_of):
    start = max(0, open_idx - 300)
    head = text[start:open_idx].rstrip()
    m = re.search(r'(else\s+)?if\s*\(((?:[^()]|\([^()]*\))*)\)$', head)
    conds = []
    if m:
        js = _cond_js(m.group(2))
        if js: conds.append("(" + js + ")")
        if m.group(1):
            conds += _else_conds(text, start + m.start(), close_of)
        return conds
    if re.search(r'\belse$', head):
        return _else_conds(text, start + head.rfind("else"), close_of)
    return conds

def _else_conds(text, else_idx, close_of):
    before = text[:else_idx].rstrip()
    if not before.endswith("}"): return []
    close = len(before) - 1
    opener = next((o for o, cl in close_of.items() if cl == close), None)
    if opener is None: return []
    prev = _header_conds(text, opener, close_of)
    if not prev: return []
    # prev[0] is the if's own condition; the rest are conditions of earlier branches in the chain
    return ["!" + prev[0]] + prev[1:]

def guard_at(text, pos, close_of):
    conds = []
    for o, cl in close_of.items():
        if o < pos < cl: conds += _header_conds(text, o, close_of)
    # an earlier `if (cond) { ... return@execute }` in the same block: what comes after it runs only when cond does not
    # hold (Wide search bar: legacy targets register their own list and return, 20.31+ the full one after it; the full
    # list was read as the legacy one's, so Wide was missing on Max's phone, Dec 9)
    inner = min((o for o, cl in close_of.items() if o < pos < cl), key=lambda o: close_of[o] - o, default=None)
    for o, cl in close_of.items():
        if not (cl < pos and (inner is None or inner < o)): continue
        if any(o2 < o < cl2 and cl2 < pos for o2, cl2 in close_of.items() if o2 != o and (inner is None or inner < o2)): continue # (only blocks directly in the same block)
        body = text[o + 1:cl].rstrip()
        if not re.search(r'\breturn(?:@\w+)?\s*$', body): continue
        hc = _header_conds(text, o, close_of)
        if hc and not re.search(r'\belse\s+if\s*\((?:[^()]|\([^()]*\))*\)$', text[max(0, o - 300):o].rstrip()): conds.append("!" + hc[0])
    line = text[text.rfind("\n", 0, pos) + 1:pos]
    m = re.search(r'if\s*\(((?:[^()]|\([^()]*\))*)\)\s*(?:preferences|\w+)?\s*(?:\+=|\.add)?', line)
    if m and _cond_js(m.group(1)): conds.append("(" + _cond_js(m.group(1)) + ")")
    return " && ".join(conds) or None

# --------------------------------------------------------------- kotlin prefs
PREF_TYPES = {"SwitchPreference", "ListPreference", "TextPreference", "NonInteractivePreference",
              "IntentPreference", "PreferenceScreenPreference", "PreferenceCategory"}
SCREEN_HELPERS = {
    "addPlayerOverlayPreferences": ("PLAYER", "morphe_overlay_buttons_screen"),
    "addPlayerOverlayAppearancePreferences": ("PLAYER", "morphe_overlay_buttons_screen"),
    "addPlayerFlyoutMenuPreferences": ("PLAYER", "morphe_hide_player_flyout"),
    "addShortsPlayerPreferences": ("SHORTS", "morphe_shorts_player_screen"),
}

def scan_calls(text):
    """Return list of (callee, open_idx, close_idx) for every call, ignoring strings/comments."""
    calls, stack = [], []
    i, n = 0, len(text)
    while i < n:
        c = text[i]
        if text.startswith("//", i):
            i = text.find("\n", i); i = n if i < 0 else i; continue
        if text.startswith("/*", i):
            i = text.find("*/", i); i = n if i < 0 else i + 2; continue
        if text.startswith('"""', i):
            j = text.find('"""', i + 3); i = n if j < 0 else j + 3; continue
        if c == '"':
            j = i + 1
            while j < n and text[j] != '"':
                j += 2 if text[j] == "\\" else 1
            i = j + 1; continue
        if c == "(":
            m = re.search(r'([\w.]+)\s*(?:<[\w<>, ?]*>)?\s*$', text[max(0, i - 120):i])
            stack.append([m.group(1) if m else "", i, None])
        elif c == ")" and stack:
            e = stack.pop(); e[2] = i; calls.append(tuple(e))
        i += 1
    return calls

def first_string_arg(text, open_idx, close_idx):
    body = text[open_idx + 1:close_idx]
    m = re.match(r'\s*"([^"]+)"', body)
    if m: return m.group(1)
    m = re.search(r'\bkey\s*=\s*"([^"]+)"', body)
    return m.group(1) if m else None

CATEGORY_TITLE_KEY = {}  # category key -> the titleKey its PreferenceCategory names
def category_title_key(cat): return CATEGORY_TITLE_KEY.get(cat) or cat + "_title"

def named_arg(body, name):
    # Only the preference's own arguments: stop before nested child preferences.
    body = re.split(r'\bpreferences\s*=|\b[A-Z]\w*Preference(?:Category)?\s*\(', body, maxsplit=1)[0]
    m = re.search(r'\b%s\s*=\s*"([^"]+)"' % name, body)
    return m.group(1) if m else None

# a Kotlin description written as "..." + "..." literals, with their escapes (\" inside cut the description short)
def kotlin_text(src):
    if not src: return ""
    lits = re.findall(r'"((?:[^"\\]|\\.)*)"', src)
    return re.sub(r'\\(.)', lambda m: {"n": "\n", "t": "\t"}.get(m.group(1), m.group(1)), "".join(lits)).strip()
PATCH_NAME_RE = re.compile(r'(?:val\s+(\w+)\s*=\s*)?(?:bytecodePatch|resourcePatch|patch)\s*\(\s*name\s*=\s*"([^"]+)"(?:\s*,\s*description\s*=\s*((?:"(?:[^"\\]|\\.)*"\s*\+?\s*)+))?', re.S)

SCREEN_REF = re.compile(r'\bPreferenceScreen\.([A-Z][A-Z_]+)\b')

def build_indirections(files, texts):
    """Preference groups (global mutable sets) and shared factories that receive a screen."""
    groups, factories = {}, {}
    for f in files:
        text = texts[f]
        for g in re.findall(r'(?:internal|private)?\s*val\s+(\w+)\s*=\s*mutable(?:Set|List)Of<BasePreference>\(\)', text):
            groups[g] = f
        if "/shared/" in f.as_posix() and re.search(r'preferenceScreen\s*:\s*BasePreferenceScreen\.(?:Screen|PreferenceContainer)\b', text):
            for fn in re.findall(r'fun\s+(\w+)\s*\(', text):
                factories[fn] = f
    factory_screen = {}
    for fn, sf in factories.items():
        for f in files:
            if "/youtube/" not in f.as_posix(): continue
            t = texts[f]
            m = re.search(r'\b%s\s*\((.*?)\n\)' % fn, t, re.S)
            if m:
                sm = re.search(r'preferenceScreen\s*=\s*PreferenceScreen\.([A-Z][A-Z_]+)', m.group(1)) or SCREEN_REF.search(m.group(1))
                if sm: factory_screen.setdefault(sf, sm.group(1))
    return groups, factory_screen

def resolve_var(var, f, texts, calls_cache, groups):
    """Find where a preference collection variable is handed to a settings screen."""
    search = [f] + ([groups[var]] if var in groups and groups[var] != f else [])
    for sf in search:
        text = texts[sf]
        calls = calls_cache.setdefault(sf, scan_calls(text))
        for m in re.finditer(r'\b%s\b' % re.escape(var), text):
            enc = sorted([e for e in calls if e[1] < m.start() < e[2]], key=lambda e: -e[1])
            screen = sub = None
            for cal, eo, ec in enc:
                cb = cal.split(".")[-1]
                if cb == "PreferenceScreenPreference" and not sub:
                    sub = first_string_arg(text, eo, ec)
                mm = re.match(r'PreferenceScreen\.([A-Z_]+)\.addPreferences', cal)
                if mm: screen = mm.group(1); break
                if cb in SCREEN_HELPERS:
                    screen, hs = SCREEN_HELPERS[cb]; sub = sub or hs; break
            if screen: return screen, sub
    # Group consumed indirectly (e.g. captions split the group into categories):
    # fall back to the single sub-screen its defining file adds.
    if var in groups:
        m = re.findall(r'PreferenceScreen\.([A-Z][A-Z_]+)\.addPreferences\(\s*PreferenceScreenPreference\(\s*key\s*=\s*"([^"]+)"', texts[groups[var]])
        if len(m) == 1: return m[0]
        # Morphe 2.5 (dev.10) gave captions a screen of their own: the file adds its categories straight to it
        m = set(re.findall(r'PreferenceScreen\.([A-Z][A-Z_]+)\.addPreferences\(', texts[groups[var]]))
        if len(m) == 1: return m.pop(), None
    return None

def expand_ranges(text):
    """Kotlin builds a few preferences in a loop, `*(1..5).map { slot -> ListPreference(key = "x_$slot", ...) }`
    (Hold gesture's launcher actions): written out once per number, as if listed by hand, so each one is a setting of
    its own with its own title (the loop left one setting keyed "..._$slot" with no title, Dec 9)."""
    out, pos = [], 0
    for m in re.finditer(r'\*\((\d+)\.\.(\d+)\)\.map\s*\{\s*(\w+)\s*->', text):
        if m.start() < pos: continue
        depth, i = 1, m.end()
        while i < len(text) and depth:
            depth += {"{": 1, "}": -1}.get(text[i], 0); i += 1
        body, end = text[m.end():i - 1].strip(), i
        tail = re.match(r'\s*\.toTypedArray\(\)', text[end:])
        if tail: end += tail.end()
        v = m.group(3)
        copies = [re.sub(r'\$\{' + v + r'\}|\$' + v + r'\b', str(n), body) for n in range(int(m.group(1)), int(m.group(2)) + 1)]
        out.append(text[pos:m.start()]); out.append(",\n".join(copies)); pos = end
    out.append(text[pos:])
    return "".join(out)

_KT_STR = re.compile(r'"(?:[^"\\]|\\.)*"')
def _paren_end(text, open_idx):
    """Index of the ")" closing the "(" at open_idx (strings skipped)."""
    d, i, n = 0, open_idx, len(text)
    while i < n:
        c = text[i]
        if c == '"':
            m = _KT_STR.match(text, i); i = m.end() if m else i + 1; continue
        if c == "(": d += 1
        elif c == ")":
            d -= 1
            if d == 0: return i
        i += 1
    return n - 1
def helper_defs(text):
    """The small functions of a file that make one row: name -> (widget, its arguments, its parameters)."""
    # one that picks a name first (iconStylePreference: `val prefix = if (hasCustomIcons) "${key}_custom" else key`, then
    # `return ListPreference(...)`) is read with the name an ordinary build has, the else
    def plain(m):
        body = m.group(3)
        for v in re.finditer(r'\bval (\w+) = if \([^)]*\) "[^"]*" else (\w+)\n', body): body = body.replace("${%s}" % v.group(1), "${%s}" % v.group(2))
        return "fun %s(%s) = %s\n}" % (m.group(1), m.group(2), body[body.rindex("return ") + 7:])
    text = re.sub(r'\bfun (\w+)\(([^()]*)\): \w*Preference \{\n((?:(?!\n\}).)*?\n    return \w*Preference\((?:(?!\n\}).)*)\n\}', plain, text, flags=re.S)
    defs = {}
    for m in re.finditer(r'\bfun\s+(\w+)\s*\(([^()]*)\)\s*=\s*(\w*Preference)\s*\(', text):
        params = []
        for prm in split_top(m.group(2)):
            pm = re.match(r'(?:vararg\s+)?(\w+)\s*:\s*[\w.<>?, ]+?(?:\s*=\s*(.+))?$', prm.strip(), re.S)
            if not pm: break
            params.append((pm.group(1), pm.group(2)))
        else:
            o = m.end() - 1
            defs[m.group(1)] = (m.group(3), text[o + 1:_paren_end(text, o)], params)
    return defs
def expand_helpers(text, shared={}):
    """Kotlin builds some rows through a small function of its own file, `fun custom(key: String, className: String,
    summary: Boolean = false) = NonInteractivePreference(key = key, tag = "...captions.$className", ...)` (Captions:
    Caption language order, Translation menu; PiP actions; DeArrow thumbnails). Each call is written out as the row it
    makes, so its key, tag and keys read as if listed by hand (the rows were missing from the catalogue, Dec 10).
    shared: the ones another file declares for all (seekBarPreference, bulletPointPreference, Morphe 2.8: 39 sliders and
    notes were missing, Dec 25)."""
    defs = {**shared, **helper_defs(text)}
    if not defs: return text
    out, pos = [], 0
    calls = sorted((cm.start(), cm.end() - 1, name) for name in defs for cm in re.finditer(r'(?<![\w.])%s\s*\(' % name, text)
                   if not re.search(r'\bfun\s+$', text[max(0, cm.start() - 8):cm.start()]))
    for st, o, name in calls:
        if st < pos: continue
        widget, body, params = defs[name]
        c = _paren_end(text, o)
        vals, i = {}, 0
        for a in split_top(text[o + 1:c]):
            nm = re.match(r'(\w+)\s*=(?!=)\s*(.+)$', a, re.S)
            if nm and any(p == nm.group(1) for p, _ in params): vals[nm.group(1)] = nm.group(2).strip()
            elif i < len(params): vals[params[i][0]] = a.strip(); i += 1
        for p, d in params:
            if p not in vals and d is not None: vals[p] = re.sub(r'\$\{(\w+)\}', lambda x: vals[x.group(1)][1:-1] if re.fullmatch(r'"[^"$]*"', vals.get(x.group(1), "")) else x.group(0), d.strip())
        b = body
        lit = {p: v[1:-1] for p, v in vals.items() if re.fullmatch(r'"[^"$]*"', v)}
        for p, v in vals.items():  # inside strings: "${key}_summary", "...$className"
            if p in lit: b = re.sub(r'\$\{%s\}|\$%s\b' % (p, p), lambda _m, v=lit[p]: v, b)
        for p, v in vals.items():  # bare uses outside strings, not a named argument's label
            parts, last = [], 0
            for sm in _KT_STR.finditer(b):
                parts.append(re.sub(r'(?<![\w$.])%s\b(?!\s*=(?!=))' % p, lambda _m, v=v: v, b[last:sm.start()])); parts.append(sm.group(0)); last = sm.end()
            parts.append(re.sub(r'(?<![\w$.])%s\b(?!\s*=(?!=))' % p, lambda _m, v=v: v, b[last:])); b = "".join(parts)
        b = re.sub(r'\bif\s*\(\s*true\s*\)\s*("(?:[^"\\]|\\.)*"|\w+)\s*else\s*("(?:[^"\\]|\\.)*"|\w+)', r'\1', b)
        b = re.sub(r'\bif\s*\(\s*false\s*\)\s*("(?:[^"\\]|\\.)*"|\w+)\s*else\s*("(?:[^"\\]|\\.)*"|\w+)', r'\2', b)
        out.append(text[pos:st]); out.append("%s(%s)" % (widget, b)); pos = c + 1
    out.append(text[pos:])
    return "".join(out)

def load_prefs():
    prefs = {}
    kt_root = ROOT / "patches/src/main/kotlin/app/morphe/patches"
    # (in a fixed order, the same catalogue on every system; DeArrow last: the user ID it shares with SponsorBlock is SponsorBlock's row)
    files = [f for d in ("youtube", "shared") for f in sorted((kt_root / d).rglob("*.kt"), key=lambda f: (f.parent.name == "dearrow", f))]
    raw = {f: expand_ranges(f.read_text(encoding="utf-8")) for f in files}
    helpers = {k: v for x in raw.values() for k, v in helper_defs(x).items() if re.search(r'\binternal fun %s\(' % k, x)}
    texts = {f: expand_version_vals(expand_helpers(x, helpers)) for f, x in raw.items()}
    # Morphe 2.7 opens a group of switches in a dialog (switchesDialogPreference(key, preferences = ...), a helper in
    # another file) where 2.6 opened a sub-screen: its row and its switches are read as that sub-screen. Unread, the row
    # of Disable fullscreen gestures, Disable haptic feedback, Filter bar and Community posts left the catalogue (Dec 19)
    for x in texts.values(): SWITCH_DIALOGS.update(re.findall(r'(?<!fun )\bswitchesDialogPreference\(\s*(?:key\s*=\s*)?"([^"]+)"', x))
    texts = {f: re.sub(r'(?<!fun )\bswitchesDialogPreference\(', 'PreferenceScreenPreference(', x) for f, x in texts.items()}
    GROUPS, FACTORY_SCREEN = build_indirections(files, texts)
    calls_cache = {}
    for f in files:
        text = texts[f]
        rel = f.relative_to(ROOT).as_posix()
        calls = calls_cache.setdefault(f, scan_calls(text))
        close_of = brace_map(text)
        patch_names = [(m.start(), m.group(2), kotlin_text(m.group(3))) for m in PATCH_NAME_RE.finditer(text)]
        file_screens = sorted(set(SCREEN_REF.findall(text)) - {"SHORTS_PLAYER"})
        file_helpers = [h for h in SCREEN_HELPERS if re.search(r'\b%s\(' % h, text)]
        for callee, o, c in calls:
            base = callee.split(".")[-1]
            if base not in PREF_TYPES: continue
            key = first_string_arg(text, o, c)
            body = text[o + 1:c]
            # a row with no stored setting (key = null: Import / export, SponsorBlock import / export)
            # still shows in Morphe's screen; it is named after its title string, minus "_title"
            if not key and re.match(r'\s*key\s*=\s*null\b', body):
                tk = named_arg(body, "titleKey")
                key = re.sub(r'_title$', '', tk) if tk else None
            if not key: continue
            # enclosing calls (innermost first)
            enclosing = sorted([e for e in calls if e[1] < o and e[2] > c], key=lambda e: -e[1])
            screen = sub = category = None
            for cal, eo, ec in enclosing:
                cb = cal.split(".")[-1]
                mm = re.match(r'PreferenceScreen\.([A-Z_]+)\.addPreferences', cal)
                if mm and not screen: screen = mm.group(1)
                if cb in SCREEN_HELPERS and not screen:
                    screen, hs = SCREEN_HELPERS[cb]; sub = sub or hs
                if cb == "PreferenceScreenPreference" and not sub:
                    sub = first_string_arg(text, eo, ec)
                if cb == "PreferenceCategory" and not category:
                    category = first_string_arg(text, eo, ec)
                    # its heading's string, when the category names one (DeArrow's titles category draws
                    # "morphe_dearrow_titles_title", not "<category>_title": its places "Home tab" lost their heading)
                    ctk = named_arg(text[eo + 1:ec], "titleKey")
                    if category and ctk: CATEGORY_TITLE_KEY.setdefault(category, ctk)
            confidence = "exact" if screen else None
            if not screen:
                var = None
                for cal, eo, ec in enclosing:
                    head = cal.split(".")[0]
                    if head in GROUPS or (cal.endswith((".add", ".addAll")) and head):
                        var = head; break
                colls = [e for e in enclosing if e[0].split(".")[-1] in ("mutableSetOf", "setOf", "arrayOf", "listOf", "mutableListOf")]
                if not var and colls:
                    outer = colls[-1]
                    vm = re.findall(r'\bval\s+(\w+)\s*=', text[max(0, outer[1] - 300):outer[1]])
                    if vm: var = vm[-1]
                    # (a set added to a group: `navigationBarGlassPreferences += setOf(...)`, the glass navigation bar in Morphe 2.8)
                    gm = re.search(r'(\w+)\s*\+=\s*[\w.]+(?:<\w+>)?\s*$', text[max(0, outer[1] - 200):outer[1]])
                    if gm: var = gm.group(1)
                # (a whole screen added to a group: `navigationBarGlassPreferences += PreferenceScreenPreference(...)`, Liquid glass in Morphe 2.9)
                if not var and enclosing:
                    out = min(enclosing, key=lambda e: e[1])
                    gm = re.search(r'(\w+)\s*\+=\s*[\w.]+\s*$', text[max(0, out[1] - 200):out[1]])
                    if gm: var = gm.group(1)
                if not var:
                    gm = re.search(r'(\w+)\s*(?:\+=|\.add)\s*\(?\s*$', text[max(0, o - 200):o].rsplit(base, 1)[0])
                    if gm: var = gm.group(1)
                # the settings' own top-level list (SettingsPatch: `private val preferences = mutableSetOf<BasePreference>()`,
                # handed to the root screen): "About" sits above every screen, in none of them. The name matched
                # a Shorts parameter of the same name further down, which filed About under Shorts (Max, Nov 25)
                if var and re.search(r'^private val %s\s*=\s*mutableSetOf<BasePreference>\(\)' % re.escape(var), text, re.M):
                    confidence = "root"; var = None
                if var:
                    r = resolve_var(var, f, texts, calls_cache, GROUPS)
                    if r:
                        screen, vs = r; sub = sub or vs; confidence = "variable"
            if confidence == "root": pass
            elif not screen and f in FACTORY_SCREEN:
                screen = FACTORY_SCREEN[f]; confidence = "factory"
            if not screen and confidence != "root" and file_helpers:
                screen, hs = SCREEN_HELPERS[file_helpers[0]]; sub = sub or hs; confidence = "file-helper"
            if not screen and confidence != "root" and len(file_screens) == 1:
                screen = file_screens[0]; confidence = "file-screen"
            pname = pdesc = None
            for pos, nm, ds in patch_names:
                if pos < o or pname is None: pname, pdesc = nm, ds
                if pos > o: break
            entry = prefs.setdefault(key, {"key": key, "widget": base, "occurrences": []})
            entry["occurrences"].append({
                "file": rel, "screen": screen, "subScreen": sub if sub != key else None,
                "category": category, "confidence": confidence or "unresolved",
                "patch": pname, "patchDescription": pdesc,
                "summary": "summary = false" not in body,
                "entriesKey": named_arg(body, "entriesKey"),
                "entryValuesKey": named_arg(body, "entryValuesKey"),
                "tag": named_arg(body, "tag"),
                "titleKey": named_arg(body, "titleKey"),
                "summaryKey": named_arg(body, "summaryKey"),
                "dependency": named_arg(body, "dependency"),
                "multiLine": base == "TextPreference" and "InputType.TEXT_MULTI_LINE" in body,
                "when": guard_at(text, o, close_of),
            })
    return prefs

SWITCH_DIALOGS = set()  # rows that open a dialog of switches (load_prefs)
PREFS = load_prefs()

# --------------------------------------------------------------- effects that live in another patch
def load_also_in():
    """Settings whose hiding is partly done by another patch the user picks separately.

    Max, Dec 3: "Hide movies section" was On but movies stayed on Home. The row comes from "Hide layout
    components", while most of its hiding runs in the ads filter, which only "Hide ads" installs. A build
    without that patch shows the switch and saves it, and the switch then does only part of its job.
    For each setting this finds the extension code that does its hiding (a litho filter group enabled by it,
    a view hidden under it, or a read of it inside a litho filter outside its availability classes) and the
    patches that install that code. Code installed by the setting's own patch or by anything that patch
    depends on is left out. The result per key is a list of groups: any one patch of a group is enough.
    """
    kts = sorted((ROOT / "patches/src/main/kotlin/app/morphe/patches/youtube").rglob("*.kt"))
    ktxt = {f: expand_ranges(f.read_text(encoding="utf-8", errors="ignore")) for f in kts}
    pv = {}  # patch val -> (file, name or None, deps)
    for f, t in ktxt.items():
        for m in re.finditer(r'\bval\s+(\w+)\s*=\s*(?:bytecodePatch|resourcePatch|patch)\s*\(', t):
            head = t[m.end():m.end() + 400]
            nm = re.match(r'\s*name\s*=\s*"([^"]+)"', head)
            dm = re.search(r'dependsOn\(([^)]*)\)', t[m.end():m.end() + 6000])
            pv[m.group(1)] = (f, nm.group(1) if nm else None, re.findall(r'\b(\w+Patch)\b', dm.group(1)) if dm else [])
    vals_of = {}
    for v, (f, _, _) in pv.items(): vals_of.setdefault(f, []).append(v)
    def closure(vs):
        seen, st = set(), list(vs)
        while st:
            v = st.pop()
            if v in seen or v not in pv: continue
            seen.add(v); st += pv[v][2]
        return seen
    users = {}  # patch val -> named patches that bring it in
    for v, (_, nm, _) in pv.items():
        if nm:
            for d in closure([v]): users.setdefault(d, set()).add(nm)
    name_vals = {}
    for v, (_, nm, _) in pv.items():
        if nm: name_vals.setdefault(nm, []).append(v)
    out = {}
    for jf in sorted((ROOT / "extensions/youtube/src/main/java").rglob("*.java")):
        t = jf.read_text(encoding="utf-8", errors="ignore")
        cls = jf.relative_to(ROOT / "extensions/youtube/src/main/java").as_posix()[:-5]
        desc = "L" + cls + ";"
        installers = {v for f, kt in ktxt.items() if desc in kt for v in vals_of.get(f, [])}
        if not installers: continue
        is_filter = re.search(r'\bextends\s+Filter\b', t)
        # the availability classes only say when a row is greyed out; they hide nothing
        quiet = []
        for m in re.finditer(r'class\s+\w+\s+implements\s+Setting\.Availability', t):
            o = t.index("{", m.end()); quiet.append((m.start(), o + len(_block(t, o)) + 1))
        hits = set(re.findall(r'FilterGroup\(\s*Settings\.([A-Z0-9_]+)', t)) | set(re.findall(r'UnderCondition\(\s*Settings\.([A-Z0-9_]+)', t))
        if is_filter:
            for m in re.finditer(r'Settings\.([A-Z0-9_]+)\.get\(\)', t):
                if not any(a <= m.start() <= b for a, b in quiet): hits.add(m.group(1))
        for field in hits:
            key = FIELD_TO_KEY.get(field)
            if key: out.setdefault(key, []).append(installers)
    result = {}
    for key, groups in out.items():
        pref = PREFS.get(key)
        if not pref or not pref.get("occurrences"): continue
        own_names = {x.get("patch") for x in pref["occurrences"] if x.get("patch")}
        # a row declared by a patch without a name (Custom playback speed) is there whenever a patch that brings
        # that one in is: those count as its own
        decl = [v for x in pref["occurrences"] for v in vals_of.get(ROOT / x["file"], []) if not pv[v][1]]
        own_names |= {n for v in decl for n in users.get(v, set())}
        own = closure([v for n in own_names for v in name_vals.get(n, [])] + decl)
        need = []
        for inst in groups:
            if inst & own: continue
            names = sorted({n for v in inst for n in ([pv[v][1]] if pv[v][1] else users.get(v, set()))})
            if names and not set(names) & own_names and names not in need: need.append(names)
        if need: result[key] = need
    return result
ALSO_IN = load_also_in()

# --------------------------------------------------------------- messages Morphe's own row shows on a change
_JAVA_BY_NAME = {}
for _sub in ("shared", "shared-youtube", "youtube"):
    for _jf in (ROOT / "extensions" / _sub).rglob("*.java"): _JAVA_BY_NAME.setdefault(_jf.stem, _jf)
def change_messages(occs):
    """The toasts and snackbars the setting's own row class shows when its value is changed or refused there.

    Max, Dec 3: "All toasts morphe settings natively shows should show in our redesign menus too". A row drawn by its
    own class (the preference's tag, e.g. DeArrowTimeStepPreference) checks a new value and says why it refused it
    ("Must be a positive number") or that it took it ("API URL changed"). Returns {"check": class, "messages":
    {string key: English text}}; the editor ports each class's check (core.js CHANGE_CHECKS) and check_drift.py
    names a class with messages and no port.
    """
    for o in occs:
        tag = o.get("tag")
        if not tag: continue
        cls = tag.strip('"').split(".")[-1]
        jf = _JAVA_BY_NAME.get(cls)
        if not jf: continue
        t = jf.read_text(encoding="utf-8")
        # (what it shares with a neighbour sits in their base class, in the same folder: ConsentSwitchPreference, Morphe 2.8)
        base = re.search(r'\bclass %s extends (\w+)' % cls, t)
        if base and (jf.parent / (base.group(1) + ".java")).exists() and "/series/" in jf.as_posix(): t += (jf.parent / (base.group(1) + ".java")).read_text(encoding="utf-8")
        keys = re.findall(r'show(?:Toast|Snackbar)\w*\(\s*str\(\s*"([a-z0-9_]+)"', t)
        keys += re.findall(r'return\s+str\(\s*"([a-z0-9_]+_invalid)"', t)  # a message handed back by a getter
        keys += re.findall(r'importPickedFile\([^;]*?,\s*str\(\s*"([a-z0-9_]+_invalid)"', re.sub(r';(?=[^;]*\n {20})', '', t))  # or to the file picker
        msgs = {k: STRINGS[k] for k in dict.fromkeys(keys) if STRINGS.get(k)}
        if msgs: return {"check": cls, "messages": msgs}
    return None

# --------------------------------------------------------------- Morphe's pick lists (MultiChoiceDialog)
# Morphe 2.6 opens a row's list through its shared MultiChoiceDialog (Known languages, Preferred languages, Auto-translate
# menu, Secondary language). The web preview has no Morphe code to run, so the dialog is read from the row's class here,
# as data: the editor opens its own choices dialog from it (list-dialogs.js choicesDialog), and the app shows Morphe's own
# dialog in the same design (NativeDialogMirror). Max, Dec 10: "The patch must automatically adapt them to our designs".
_JAVA_ALL = {jf: None for sub in ("shared", "shared-youtube", "youtube") for jf in (ROOT / "extensions" / sub).rglob("*.java")}
def _jtext(jf):
    if _JAVA_ALL.get(jf) is None: _JAVA_ALL[jf] = strip_comments(jf.read_text(encoding="utf-8", errors="ignore"))
    return _JAVA_ALL[jf]
def _method(t, name):
    m = re.search(r'\b%s\s*\([^)]*\)\s*(?:throws[\w\s,.]+)?\{' % name, t)
    return _block(t, m.end() - 1) if m else ""
_PICK_HELPERS = None
def _pick_helpers():
    """static MultiChoiceDialog.Builder name(...) helpers anywhere in the extensions: {name: (class text, body)}."""
    global _PICK_HELPERS
    if _PICK_HELPERS is None:
        _PICK_HELPERS = {}
        for jf in _JAVA_ALL:
            t = _jtext(jf)
            for m in re.finditer(r'static\s+MultiChoiceDialog\.Builder\s+(\w+)\s*\(', t):
                b = re.search(r'\{', t[m.end():]); _PICK_HELPERS[m.group(1)] = (t, _block(t, m.end() + b.start()))
    return _PICK_HELPERS
def _jstr(expr, local):
    """A Java text argument: str("key"[, number]) or a local String set to one, in English."""
    expr = (expr or "").strip()
    if re.fullmatch(r'\w+', expr) and expr in local: expr = local[expr]
    m = re.fullmatch(r'str\(\s*"(\w+)"\s*(?:,\s*([\w.]+))?\s*\)', expr)
    if not m: return None
    t = STRINGS.get(m.group(1))
    if t and m.group(2):
        n = CONSTS.get(m.group(2).split(".")[-1], m.group(2))
        t = re.sub(r'%(\d\$)?[sd]', str(n), t, count=1)
    return t
def _caption_languages(t, concrete):
    """The languages CaptionLanguagePreference.choices lists: App language and the video's language unless only real
    languages are asked for, then every language YouTube translates to (AutoTranslateCaptionsPatch), by name."""
    # (an array in AutoTranslateCaptionsPatch up to Morphe 2.6, a List.of(...) in CaptionLanguage from 2.7)
    m = next((m for jf in _JAVA_ALL if jf.stem in ("AutoTranslateCaptionsPatch", "CaptionLanguage")
              for m in [re.search(r'TRANSLATION_LANGUAGES\s*=\s*(?:\{|List\.of\()([^})]*)[})]', _jtext(jf))] if m), None)
    out = [] if concrete else [{"value": "default", "label": STRINGS.get("morphe_caption_language_app") or "App language"},
                               {"value": STRING_CONSTS.get("VIDEO_LANGUAGE", "video"), "label": STRINGS.get("morphe_caption_original_language") or "Video language"}]
    return out + [{"value": c, "lang": True} for c in re.findall(r'"([\w-]+)"', m.group(1) if m else "")]
def self_updating(occs):
    """An action row whose class greys it out with a switch and writes its own description (Yandex account:
    setEnabled(Settings.VOT_ENABLED.get()), setSummary(getAccountSummary())): (parents, the description it starts with)."""
    tags = [o.get("tag") for o in occs if o.get("tag")]
    jf = _JAVA_BY_NAME.get(tags[0].strip('"').split(".")[-1]) if tags else None
    if not jf: return [], None
    t = _jtext(jf); up = _method(t, "updateUI")
    if not up or not _method(t, "onClick"): return [], None
    en = re.search(r'\bsetEnabled\(\s*Settings\.(\w+)\.get\(\)\s*\)', up); su = re.search(r'\bsetSummary\(\s*(\w+)\(\)\s*\)', up)
    first = re.search(r'return\s+str\(\s*"(\w+)"\s*\)', _method(t, su.group(1))) if su else None
    k = FIELD_TO_KEY.get(en.group(1)) if en else None
    return [{"key": k, "mode": "all"}] if k else [], STRINGS.get(first.group(1)) if first else None

def pick_dialog(key, occs):
    tags = [o.get("tag") for o in occs if o.get("tag")]
    if not tags: return None
    cls = tags[0].strip('"').split(".")[-1]; jf = _JAVA_BY_NAME.get(cls)
    if not jf: return None
    t = _jtext(jf); helpers = _pick_helpers()
    body = _method(t, "onClick") or _method(t, "showDialog")
    if not body or not ("MultiChoiceDialog" in body or any(re.search(r'\b%s\s*\(' % h, body) for h in helpers)): return None
    local = dict(re.findall(r'\bString\s+(\w+)\s*=\s*(str\([^;]*\))\s*;', body))
    # a class that serves several rows tells them apart by key: boolean menu = isAutoTranslateMenu() -> "k".equals(getKey())
    bools = {}
    for v, meth in re.findall(r'\bboolean\s+(\w+)\s*=\s*(\w+)\(\)\s*;', body):
        mm = re.search(r'return\s+"(\w+)"\.equals\(getKey\(\)\)', _method(t, meth))
        if mm: bools[v] = mm.group(1) == key
    # (Morphe 2.7 hands the builder to a helper, CaptionDialogs.show(dialog.setOrdered(...)); read as only
    # builder.show(), all four caption pick lists left the catalogue, Dec 19)
    ends = sorted([m.end() for m in re.finditer(r'\.show\(\)\s*;', body)]
                  + [_paren_end(body, m.end() - 1) + 1 for m in re.finditer(r'\b[A-Z]\w*\.show\((?!\))', body)])
    regions = [body[(ends[i - 1] if i else 0):e] for i, e in enumerate(ends)]
    if not regions: return None
    def saves(r): return [FIELD_TO_KEY.get(f) for f in re.findall(r'Settings\.(\w+)\.save\(String\.join\(', r)]
    own = [r for r in regions if key in saves(r)]
    others = [r for r in regions if not any(k and k != key and k in PREFS for k in saves(r))]
    reg = (own or others or regions)[0]
    def arg_bool(a):
        a = a.strip(); return True if a == "true" else False if a == "false" else bools.get(a.lstrip("!"), False) != a.startswith("!")
    out = {}
    hm = next(((h, m) for h in helpers for m in [re.search(r'\b%s\s*\(' % h, body)] if m), None)
    full = body + "\n" + (helpers[hm[0]][1] if hm else "")
    if hm:
        args = split_top(body[hm[1].end():_paren_end(body, hm[1].end() - 1)])
        ht, hb = helpers[hm[0]]
        if re.search(r'\bchoices\s*\(\s*context\s*,\s*selected\s*,\s*concreteOnly', hb) and len(args) >= 4:
            out["choices"] = _caption_languages(ht, arg_bool(args[3]))
    elif "setSingleChoice" in reg and re.search(r'new\s+Choice\(\s*"(\w+)"', t) and re.search(r'\bchoices\s*\(\s*context', t):
        # Secondary language: Off, then the caption languages (CaptionLanguagePreference's own constructor)
        off = re.search(r'new\s+Choice\(\s*"(\w+)"\s*,\s*str\(\s*"(\w+)"\s*\)\s*\)', t)
        conc = re.search(r'choices\s*\(\s*context\s*,[^;]*,\s*(true|false)\s*\)\s*\)', t)
        out["choices"] = ([{"value": off.group(1), "label": STRINGS.get(off.group(2), off.group(1))}] if off else []) + _caption_languages(t, conc and conc.group(1) == "true")
    # the constants of an enum, each with its own title: for (LauncherAction a : LauncherAction.values()) new Choice(a.name(), a.title())
    em = re.search(r'for\s*\(\s*(\w+)\s+(\w+)\s*:\s*\1\.values\(\)\s*\)', body)
    if "choices" not in out and em and re.search(r'new\s+Choice\(\s*%s\.name\(\)\s*,\s*%s\.title\(\)' % (em.group(2), em.group(2)), body) and _JAVA_BY_NAME.get(em.group(1)):
        titles = dict(re.findall(r'\bcase\s+(\w+)\s*->\s*"(\w+)"', _method(_jtext(_JAVA_BY_NAME[em.group(1)]), "title")))
        if titles: out["choices"] = [{"value": v, "label": STRINGS.get(t, v)} for v, t in titles.items()]
    if "choices" not in out: return None
    if "setSingleChoice" in reg: out["single"] = True
    sm = re.search(r'\.setSearch\(\s*(str\([^()]*\))\s*,\s*(str\([^()]*\))\s*\)', full)
    if sm: out["searchHint"], out["noMatches"] = _jstr(sm.group(1), local), _jstr(sm.group(2), local)
    # (a message set under a condition is not the dialog's own: 2.7's "Turning off recent languages clears your history"
    # shows only with a history to clear)
    own = re.sub(r'\bif\s*\([^{}]*\)\s*\{\s*\w+\.setMessage\([^;]*\)\s*;\s*\}', '', reg)
    mm = re.search(r'\.setMessage\(\s*([^;]*?\))\s*\)\s*(?:\.|;)', own) or re.search(r'\.setMessage\(\s*(str\([^()]*\))\s*\)', own)
    if mm and _jstr(mm.group(1), local): out["message"] = _jstr(mm.group(1), local)
    om = re.search(r'\.setOrdered\(', reg)
    if om:
        a = split_top(reg[om.end():_paren_end(reg, om.end() - 1)])
        if len(a) >= 5:
            out["ordered"] = True
            n = CONSTS.get(a[0].strip().split(".")[-1], a[0].strip())
            if str(n).isdigit(): out["limit"] = int(n)
            for name, x in zip(("limitMessage", "pickedTitle", "availableTitle", "emptyMessage"), a[1:5]):
                if _jstr(x, local): out[name] = _jstr(x, local)
        elif len(a) == 3: # (no limit: the list's title, the title of the others, what an empty list means)
            out["ordered"] = True
            for name, x in zip(("availableTitle", "emptyMessage"), a[1:]):
                if _jstr(x, local): out[name] = _jstr(x, local)
    jm = re.search(r'Settings\.(\w+)\.save\(String\.join\(\s*"([^"]*)"', reg)
    if jm: out["save"] = FIELD_TO_KEY.get(jm.group(1)); out["join"] = jm.group(2)
    elif out.get("single"): out["save"] = key
    # switches Morphe adds above the list: Switch recent = menuSwitch("label key", Settings.FIELD), saved from isChecked()
    ex = []
    for v in re.findall(r'\.addContent\(\s*(\w+)\s*\)', reg):
        dm = re.search(r'\b%s\s*=\s*\w+\(\s*"(\w+)"\s*,\s*Settings\.(\w+)\s*\)' % v, body)
        if dm and FIELD_TO_KEY.get(dm.group(2)): ex.append({"label": STRINGS.get(dm.group(1), dm.group(1)), "key": FIELD_TO_KEY[dm.group(2)]})
    for e in ex: e["default"] = (SETTINGS.get(e["key"]) or {}).get("default")
    if ex: out["extras"] = ex
    if out.get("save") and out["save"] != key: out["saveDefault"] = (SETTINGS.get(out["save"]) or {}).get("default")
    return out

# --------------------------------------------------------------- Morphe's screens
def load_screen_defs():
    """The screens of Morphe's settings, as its PreferenceScreen object declares them.

    Morphe 2.5 (dev.10, "Group the settings into sections") made new root screens (Comments, Gestures, Captions,
    Appearance, Navigation, Privacy...), moved Seekbar and Swipe controls under other screens, and split Player, Feed
    and Video into categories (PLAYER_AUTOPLAY is a category of Player). A preference added to a category is in its
    screen, under that category. Returns {name: {"key", "title", "parent", "category"}} ("category" only for one).
    """
    f = ROOT / "patches/src/main/kotlin/app/morphe/patches/youtube/misc/settings/SettingsPatch.kt"
    if not f.exists(): return {}
    t = f.read_text(encoding="utf-8", errors="ignore")
    m = re.search(r'object\s+PreferenceScreen\b', t)
    if not m: return {}
    t = t[m.end():]
    defs = {}
    for d in re.finditer(r'\bval\s+([A-Z][A-Z_]*)\s*=\s*(?:(rootScreen|Screen)|([A-Z][A-Z_]*)\.Category)\s*\(', t):
        o = d.end() - 1; body = t[o + 1:o + 1 + len(_block(t.replace("(", "{").replace(")", "}"), o))]
        key = re.search(r'key\s*=\s*"([^"]+)"', body)
        tk = re.search(r'titleKey\s*=\s*"([^"]+)"', body)
        par = re.search(r'parent\s*=\s*([A-Z][A-Z_]*)', body)
        key = key.group(1) if key else None
        title = STRINGS.get(tk.group(1) if tk else (key or "") + "_title")
        if d.group(3): defs[d.group(1)] = {"key": key, "title": title, "parent": d.group(3), "category": key}
        else: defs[d.group(1)] = {"key": key, "title": title, "parent": par.group(1) if par else None}
    return defs
SCREEN_DEFS = load_screen_defs()

# --------------------------------------------------------------- merge
SCREEN_TITLES = {
    "ADS": "Ads", "DEARROW": "DeArrow", "FEED": "Feed", "GENERAL": "General", "MISC": "Miscellaneous",
    "PLAYER": "Player", "RETURN_YOUTUBE_DISLIKE": "Return YouTube Dislike", "SEEKBAR": "Seekbar",
    "SHORTS": "Shorts", "SPONSORBLOCK": "SponsorBlock", "SWIPE_CONTROLS": "Swipe controls", "VIDEO": "Video",
}

def best_occ(occs):
    order = {"exact": 0, "root": 0, "variable": 1, "factory": 1, "file-helper": 2, "file-screen": 3, "unresolved": 4}
    return sorted(occs, key=lambda o: order[o["confidence"]])[0]

# a sub-screen's title: the titleKey its screen row names (Morphe 2.5 moved "Flyout menu" to morphe_flyout_menu_screen_title),
# else its key + "_title"
SUB_TITLE = {k: STRINGS.get(best_occ(v["occurrences"])["titleKey"] or "") for k, v in PREFS.items() if v["widget"] == "PreferenceScreenPreference"}
# A default the extension leaves blank ("return ...; // Modified during patching.") is set by the patch that adds the
# setting, from a lambda its call passes (Spoof app version target: baseSpoofAppVersionPatch(defaultTargetString =
# { "20.13.41" }) returns that string early from getDefaultSpoofAppVersionTarget()). The YouTube patch file that names
# the key and passes a `default...= { "value" }` lambda gives it (Max, Dec 2: the target opened on its newest choice).
YT_KT = list((ROOT / "patches/src/main/kotlin/app/morphe/patches/youtube").rglob("*.kt"))
def patched_default(key):
    for f in YT_KT:
        t = f.read_text(encoding="utf-8", errors="ignore")
        if '"%s"' % key not in t: continue
        m = re.search(r'\bdefault\w*\s*=\s*\{\s*"([^"]*)"\s*\}', t)
        if m: return m.group(1)
    return None
for _k, _s in SETTINGS.items():
    if _s.get("computedDefault") and _s.get("default") is None and re.fullmatch(r"get\w+\(\)", _s["computedDefault"]):
        _d = patched_default(_k)
        if _d is not None: _s["default"], _s["computedDefault"] = _d, None

def suffix_variants(ek, evk, rel):
    """[{when, entries}] for an array key with a ${name} suffix template, read from the lambda that gives the suffix."""
    m = re.search(r'\$\{(\w+)\}', ek)
    if not m: return None
    var = m.group(1)
    src = (ROOT / rel).read_text(encoding="utf-8", errors="ignore") if (ROOT / rel).exists() else ""
    fn = re.search(r'val\s+%s\s*=\s*(\w+)\(\)' % var, src)
    lam = fn.group(1) if fn else var
    # (or the suffix picked right there: `val arrayKeySuffix = when { is_21_39_or_greater -> "_21_39" ... }`, Startup
    # animation, whose 21.30+ and 21.39+ styles were missing, Dec 9)
    inline = re.search(r'val\s+%s\s*=\s*when\s*\{(.*?)\}' % var, src, re.S)
    for f in ([None] if inline else []) + YT_KT:
        t = src if f is None else f.read_text(encoding="utf-8", errors="ignore")
        b = inline if f is None else re.search(r'\b%s\s*=\s*\{\s*when\s*\{(.*?)\}\s*\}' % lam, t, re.S)
        if not b: continue
        arms = re.findall(r'is_(\d+)_(\d+)_or_greater\s*->\s*"([^"]*)"', b.group(1))
        other = re.search(r'else\s*->\s*"([^"]*)"', b.group(1))
        out, newer = [], []
        for a, c, suf in arms + ([(None, None, other.group(1))] if other else []):
            cond = ("V(%s,%s)" % (a, c)) if a else None
            when = " && ".join(([cond] if cond else []) + ["!(%s)" % n for n in newer]) or "true"
            el = [res(e) for e in ARRAYS.get(ek.replace("${%s}" % var, suf), [])]
            vl = ARRAYS.get((evk or "").replace("${%s}" % var, suf), [])
            if el: out.append({"when": when, "entries": [{"label": l, "value": v} for l, v in zip(el, vl or el)]})
            if cond: newer.append(cond)
        return out or None
    return None

_SRC = {}
def local_strings(x, rel):
    """A "${name}" filled from the row's own file: `val name = if (...) "a" else "b"` reads as its first text (the header
    logo's arrays in Morphe 2.7, "${entries}_entries": unread, the list was left with no choices, Dec 19)."""
    if not x or "${" not in x: return x
    if rel not in _SRC: _SRC[rel] = (ROOT / rel).read_text(encoding="utf-8", errors="ignore") if (ROOT / rel).exists() else ""
    def one(m):
        v = re.search(r'\bval\s+%s\s*=\s*(?:if\s*\([^)]*\)\s*)?"([^"$]*)"' % m.group(1), _SRC[rel])
        return v.group(1) if v else m.group(0)
    return re.sub(r'\$\{(\w+)\}', one, x)

catalogue = []
for key, p in PREFS.items():
    if p["widget"] in ("PreferenceCategory",):
        continue
    o = best_occ(p["occurrences"])
    s = SETTINGS.get(key, {})
    # a Kotlin template (e.g. "${arrayKeySuffix}") picks a version-specific array; fall back to the shared one
    tmpl = lambda x: re.sub(r'\$\{[^}]*\}|\$[A-Za-z_]\w*', '', x) if x else x
    ek = tmpl(local_strings(o["entriesKey"], o["file"])) or (key + "_entries")
    evk = tmpl(local_strings(o["entryValuesKey"], o["file"])) or (key + "_entry_values")
    entries = [res(x) for x in ARRAYS.get(ek, [])]
    values = ARRAYS.get(evk, [])
    item = {
        "key": key,
        "title": STRINGS.get(o["titleKey"] or "") or STRINGS.get(key + "_title") or STRINGS.get(key),
        "summary": STRINGS.get(o["summaryKey"] or "") or STRINGS.get(key + "_summary") or (self_updating(p["occurrences"])[1] if not s else None),
        "summaryOn": STRINGS.get(key + "_summary_on"),
        "summaryOff": STRINGS.get(key + "_summary_off"),
        "widget": p["widget"],
        "type": s.get("type") or ("screen" if p["widget"] == "PreferenceScreenPreference" else None),
        "default": s.get("default"),
        "rebootApp": s.get("rebootApp", False),
        "dialog": s.get("dialog"),
        # a row with no setting of its own can still hang on one: the preference's `dependency` (Android greys it out
        # while that switch is off; Series Tracker's Backup and restore and Mark episodes watched, Max, Dec 2)
        "parents": s.get("parents") or ([{"key": o["dependency"], "mode": "all"}] if o.get("dependency") else self_updating(p["occurrences"])[0] if not s else []),
        "customAvailability": s.get("customAvailability", []),
        **({"versionDefault": s["versionDefault"]} if s.get("versionDefault") else {}),
        **({"computedDefault": s["computedDefault"]} if s.get("computedDefault") else {}),
        "screen": o["screen"],
        "screenTitle": SCREEN_TITLES.get(o["screen"]),
        "subScreen": o["subScreen"],
        "subScreenTitle": SUB_TITLE.get(o["subScreen"] or "") or STRINGS.get((o["subScreen"] or "") + "_title"),
        "category": o["category"],
        # the heading Morphe draws over a category ("Blocklist: High confidence"): rows of two categories with
        # the same title ("Hide videos in Home") are told apart by it
        **({"categoryTitle": STRINGS[category_title_key(o["category"])]} if o["category"] and STRINGS.get(category_title_key(o["category"])) else {}),
        "patch": o["patch"],
        "patchDescription": o["patchDescription"],
        **({"alsoIn": ALSO_IN[key]} if key in ALSO_IN else {}),
        **({"onChange": change_messages(p["occurrences"])} if change_messages(p["occurrences"]) else {}),
        **({"pick": pick_dialog(key, p["occurrences"])} if pick_dialog(key, p["occurrences"]) else {}),
        **({"multiLine": True} if o.get("multiLine") else {}),  # its text may have line breaks
        "sourceFile": o["file"],
        "locationConfidence": o["confidence"],
    }
    if entries:
        item["entries"] = [{"label": l, "value": v} for l, v in zip(entries, values or entries)]
    if key in SEEKBARS: item["range"] = SEEKBARS[key]
    # version guards: the preference exists when any of its registrations' guards holds
    whens = [x["when"] for x in p["occurrences"]]
    if any(whens):
        item["when"] = None if not all(whens) else " || ".join("(" + w + ")" for w in dict.fromkeys(whens))
        variants = []
        for x in p["occurrences"]:
            if not x["when"]: continue
            vl = ARRAYS.get(x["entryValuesKey"] or (key + "_entry_values"), [])
            el = [res(e) for e in ARRAYS.get(x["entriesKey"] or (key + "_entries"), [])]
            if el: variants.append({"when": x["when"], "entries": [{"label": l, "value": v} for l, v in zip(el, vl or el)]})
        if variants: item["entryVariants"] = variants
    # a list whose arrays are picked by a version suffix template ("morphe_custom_branding_icon${arrayKeySuffix}_entries",
    # the suffix from CustomBrandingPatch's iconArrayKeySuffix: "_21_47" on 21.47+, "_21_41" on 21.41+, else none):
    # one variant per suffix (Max, Dec 2: App icon showed 7 icons, his phone many more)
    if not item.get("entryVariants") and o["entriesKey"] and "${" in o["entriesKey"]:
        sv = suffix_variants(o["entriesKey"], o.get("entryValuesKey"), o["file"])
        if sv:
            item["entryVariants"] = sv
            item["when"] = item.get("when") or " || ".join("(" + v["when"] + ")" for v in sv)
    rules = [(a, AVAILABILITY[a]) for a in s.get("customAvailability", []) if a in AVAILABILITY]
    for vr in s.get("valueRules", []):
        rules.append((None, {**vr, "unknown": [], "param": None}))
    rules += [(None, lambda_rule(x)) for x in s.get("lambdas", [])]
    def bind(a, r):
        js, arg = r["js"], s.get("availabilityArgs", {}).get(a)
        # (a number handed over stays a number: LauncherSlotAvailability(3) compares the action count with 3)
        if r.get("param") and arg: js = re.sub(r'\b%s\b' % r["param"], arg if re.fullmatch(r'-?\d+', arg) else '"%s"' % arg, js)
        if "@param@" in js: js = js.replace("@param@", FIELD_TO_KEY.get(arg, "")) if arg in FIELD_TO_KEY else "true"
        return js
    if rules:
        item["availability"] = " && ".join("(" + bind(a, r) + ")" for a, r in rules)
        args = s.get("availabilityArgs", {})
        item["availabilityParents"] = sorted({(FIELD_TO_KEY.get(args.get(a), "") if k == "@param@" else k) for a, r in rules for k in r["parents"]} - {""})
        rules = [r for _, r in rules]
        unk = [u for r in rules for u in r["unknown"]]
        if unk: item["availabilityUnknown"] = unk
    catalogue.append(item)

# Settings that one row of Morphe edits together in a pop-up of its own ("via" that row): the editor shows each as a card,
# with the pop-up's words (Max, Dec 25: "bypass the official one and use our live previews"). Morphe gives them no row and
# mostly no rule; `needs` is what the pop-up's note says ("Turn those on in their own settings"). LiveSettings.java
# (IN_POPUP) sends the same ones from the app.
LG, NB = "morphe_liquid_glass", "morphe_navigation_bar_glass"
LG_ROW, SIZE_ROW = LG + "_settings", NB + "_height"
IN_POPUP = [  # key, the row, title, summary, parents, needs, range
    (LG, LG_ROW, LG + "_studio_title", LG + "_studio_enabled_summary", [], None, None),
    (LG + "_tint_opacity", LG_ROW, LG + "_studio_tint_title", LG + "_studio_tint_summary", [LG], None, (0, 60, 1, "%")),
    (LG + "_navigation_bar", LG_ROW, LG + "_navigation_bar_title", LG + "_navigation_bar_summary", [LG], NB, None),
    (LG + "_detached_search", LG_ROW, LG + "_studio_detached_search_title", LG + "_studio_detached_search_summary", [LG, LG + "_navigation_bar"], NB, None),
    (LG + "_hold_drag_tabs", LG_ROW, LG + "_studio_hold_drag_title", LG + "_studio_hold_drag_summary", [LG, LG + "_navigation_bar"], NB, None),
    (LG + "_miniplayer", LG_ROW, LG + "_miniplayer_title", LG + "_miniplayer_summary", [LG], "morphe_miniplayer_glass", None),
    (LG + "_menus", LG_ROW, LG + "_menus_title", LG + "_menus_summary", [LG], "morphe_glass_menus", None),
    (LG + "_badges", LG_ROW, LG + "_badges_title", LG + "_badges_summary", [LG], "morphe_feed_glass_badges", None),
    (LG + "_player_buttons", LG_ROW, LG + "_player_buttons_title", LG + "_player_buttons_summary", [LG], "morphe_glass_player_control_buttons", None),
    (NB + "_width", SIZE_ROW, NB + "_size_width", None, None, None, (50, 100, 5, "%")),
    (NB + "_button_spacing", SIZE_ROW, NB + "_size_button_spacing", None, None, None, (8, 96, 4, "dp")),
]
_by = {c["key"]: c for c in catalogue}
for key, row, tk, sk, parents, needs, rng in IN_POPUP:
    o, s = _by.get(row), SETTINGS.get(key)
    if not o or not s or key in _by: continue
    item = {**o, "key": key, "title": STRINGS.get(tk), "summary": STRINGS.get(sk or ""), "summaryOn": None, "summaryOff": None,
            "widget": "SwitchPreference" if s.get("type") == "boolean" else "NonInteractivePreference",
            "type": s.get("type"), "default": s.get("default"), "rebootApp": s.get("rebootApp", False), "via": row}
    if parents is not None: item["parents"] = [{"key": x, "mode": "all"} for x in parents]
    if needs: item.update(availability='(S("%s"))' % needs, availabilityParents=[needs])
    if rng: item["range"] = dict(zip(("min", "max", "step", "unit"), rng))
    catalogue.append(item)
    if row == SIZE_ROW: o.update(title=STRINGS.get(NB + "_size_height"), summary=None)  # (the row's own words name all three)

# a category of a screen (PLAYER_AUTOPLAY) is that screen, under that category; titles of the screens Morphe declares
for name, d in SCREEN_DEFS.items():
    if not d.get("category") and d["title"]: SCREEN_TITLES.setdefault(name, d["title"])
for item in catalogue:
    d = SCREEN_DEFS.get(item["screen"] or "")
    if d and d.get("category"):
        item["screen"] = d["parent"]; item["screenTitle"] = SCREEN_TITLES.get(d["parent"])
        if not item["category"]: item["category"] = d["category"]
        if not item.get("categoryTitle") and STRINGS.get(category_title_key(d["category"])): item["categoryTitle"] = STRINGS[category_title_key(d["category"])]
    elif item["screen"] and not item["screenTitle"]:
        item["screenTitle"] = SCREEN_TITLES.get(item["screen"])

# Where the editor shows a setting stays where it was reviewed (Max, Dec 3: Morphe 2.5 regrouped its settings, and
# 393 of them changed screen; the editor's screens and tabs are placed by these fields). A setting the catalogue being
# replaced already had keeps its place there; Morphe's own place is kept beside it ("morpheScreen") when it differs.
# A new setting goes where the settings that share its place in Morphe went (most of them), else Morphe's place.
PLACE = ("screen", "screenTitle", "subScreen", "subScreenTitle", "category", "categoryTitle")
def _morphe_loc(it): return (it["screen"], it["subScreen"], it["category"])
prev = {}
if OUT.exists():
    try: prev = {p["key"]: p for p in json.loads(OUT.read_text(encoding="utf-8")).get("preferences", [])}
    except Exception as e: print("warning: previous catalogue unreadable, places not kept:", e, file=sys.stderr)
if prev:
    votes = {}
    for item in catalogue:
        old = prev.get(item["key"])
        if old and old.get("screen"):
            was = {f: old.get(f) for f in PLACE}
            votes.setdefault(_morphe_loc(item), []).append(was)
    def _take(item, was):
        mine = {"screen": item["screen"], "subScreen": item["subScreen"], "category": item["category"]}
        if any(mine[f] != was.get(f) for f in mine): item["morpheScreen"] = mine
        for f in PLACE:
            if was.get(f) is not None: item[f] = was[f]
            else: item.pop(f, None) if f == "categoryTitle" else item.__setitem__(f, None)
    for item in catalogue:
        old = prev.get(item["key"])
        if old and old.get("screen"): _take(item, {f: old.get(f) for f in PLACE})
        else:
            v = votes.get(_morphe_loc(item)) or votes.get((item["screen"], item["subScreen"], None)) if item["screen"] else None
            if v:
                best = max(({json.dumps(x, sort_keys=True) for x in v}), key=lambda j: sum(json.dumps(x, sort_keys=True) == j for x in v))
                _take(item, json.loads(best))

# A dialog Morphe wrapped around switches the editor already shows elsewhere would open on nothing there (2.7's
# "Where to hide" of keywords, views and duration): it is listed when a row is placed under it.
_under = {c["subScreen"] for c in catalogue}
catalogue = [c for c in catalogue if c["key"] not in SWITCH_DIALOGS or c["key"] in _under]
rev = subprocess.run(["git", "-C", str(ROOT), "log", "-1", "--format=%h %cs"], capture_output=True, encoding="utf-8").stdout.strip()
# A row this Morphe no longer has stays, as the catalogue being replaced had it, with "removedIn" (this checkout). One
# editor build runs on every Morphe version, and the stable Morphe keeps such rows for weeks after a dev release drops
# them: without them their stories and places were gone for those users too (Morphe 2.7.0-dev.6 dropped 22, Dec 19). In
# the app a row the installed Morphe lacks is never shown (docs/COMPATIBILITY.md, rule 2). tools/catalogue_losses.py
# lists them for the watcher's pull request; delete one here by hand once no supported Morphe has it.
# A renamed row is not kept (the app shows the new row under the old key there, app-pre.js bridgeRenames), unless
# Morphe merged several into one: the app cannot tell which of them the new row is, so each stays as a removed row.
_have = {c["key"] for c in catalogue}
_merged = {o for o, nk in RENAMES.items() if sum(x == nk for x in RENAMES.values()) > 1}
catalogue += [dict(old, removedIn=old.get("removedIn") or rev) for k, old in prev.items() if k not in _have and (k not in RENAMES or k in _merged)]
# The same for a choice a list no longer offers (Feed card layout lost four of its six in 2.7): the app lists the
# choices the installed Morphe has, and one the catalogue does not know says "Preview unsupported yet" there.
for c in catalogue:
    was = (prev.get(c["key"]) or {}).get("entries")
    if was and c.get("entries") and not c.get("removedIn"):
        has = {str(e["value"]) for e in c["entries"] + [e for v in c.get("entryVariants") or [] for e in v["entries"]]}
        c["entries"] = c["entries"] + [dict(e, removedIn=e.get("removedIn") or rev) for e in was if str(e["value"]) not in has]
catalogue.sort(key=lambda x: (x["screen"] or "~", x["subScreen"] or "", x["key"]))
internal = sorted(k for k in SETTINGS if k not in PREFS and k not in {c["key"] for c in catalogue})
consts = (ROOT / "patches/src/main/kotlin/app/morphe/patches/youtube/shared/Constants.kt").read_text(encoding="utf-8")
yt_versions = [{"version": m.group(1), "experimental": "isExperimental = true" in m.group(0)}
               for m in re.finditer(r'AppTarget\(\s*version\s*=\s*"([^"]+)"[^)]*\)', consts)]
# Video effects (VideoEffectsPatch): the shader functions every effect can use and the default effects, as Morphe's own text,
# so the editor draws the Video effect story through the real shader code (Max, Dec 4: "Run Morphe's real shaders").
def java_text_block(text, name):
    m = re.search(r'\b' + name + r'\s*=\s*"""\n(.*?)"""', text, re.S)
    if not m: return None
    lines = m.group(1).split("\n")
    ind = min((len(l) - len(l.lstrip(" ")) for l in lines if l.strip()), default=0)
    return "\n".join(l[ind:] for l in lines).rstrip() + "\n"
def load_video_effects():
    base = ROOT / "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches"
    try: patch, presets = (base / "VideoEffectsPatch.java").read_text(encoding="utf-8"), (base / "VideoEffectPresets.java").read_text(encoding="utf-8")
    except OSError: return None
    fns, dflt = java_text_block(patch, "FRAGMENT_SHADER_FUNCTIONS"), java_text_block(presets, "DEFAULT_CUSTOM_EFFECTS")
    if not fns or not dflt: return None
    # the shared functions from PI on: the lines above are the Android video texture and its HDR conversions
    i = fns.find("const float PI")
    return {"functions": fns[i:] if i >= 0 else fns, "presets": dflt}

out = {
    "source": "MorpheApp/morphe-patches@" + rev,
    "youtubeVersions": yt_versions,
    "generatedBy": "editor/tools/extract_catalogue.py",
    "counts": {
        "preferences": len(catalogue),
        "removed": sum(1 for c in catalogue if c.get("removedIn")),
        "settingsDeclared": len(SETTINGS),
        "internalOnly": len(internal),
        "unresolvedScreen": sum(1 for c in catalogue if not c["screen"]),
    },
    "screens": SCREEN_TITLES,
    "preferences": catalogue,
    "internalSettings": internal,
    "renames": dict(sorted(RENAMES.items())),
}
if (vfx := load_video_effects()): out["videoEffects"] = vfx
# Customize captions (CaptionAppearanceEditor, Morphe 2.6): a screen Morphe draws by hand, redrawn by the editor
# (list-captions.js). Its words and the settings it writes come from Morphe, so a renamed label or a new default follows.
CAP_FIELDS = ["CAPTION_SCALE", "BILINGUAL_CAPTION_SCALE", "CAPTION_WIDTH", "BILINGUAL_CAPTION_WIDTH", "CAPTION_WIDTH_MODE",
              "BILINGUAL_CAPTION_WIDTH_MODE", "CAPTION_POSITION", "BILINGUAL_CAPTION_POSITION", "CAPTION_STYLE", "BILINGUAL_CAPTION_STYLE",
              "BILINGUAL_CAPTION_INDEPENDENT", "BILINGUAL_SECONDARY_CAPTION_STYLE", "BILINGUAL_SECONDARY_CAPTION_SCALE",
              "BILINGUAL_CAPTION_GAP", "BILINGUAL_PRIMARY_BELOW"]
CAP_NEWER = ["USE_ANDROID_CAPTION_STYLE", "OVERRIDE_PUBLISHER_CAPTION_STYLES"] # (an older Morphe has the editor without them)
if all(FIELD_TO_KEY.get(f) for f in CAP_FIELDS):
    out["captionEditor"] = {
        "settings": {f: {"key": FIELD_TO_KEY[f], "default": (SETTINGS.get(FIELD_TO_KEY[f]) or {}).get("default")} for f in CAP_FIELDS + [f for f in CAP_NEWER if FIELD_TO_KEY.get(f)]},
        "strings": {k[len("morphe_caption_appearance_"):]: v for k, v in sorted(STRINGS.items()) if k.startswith("morphe_caption_appearance_")},
        "titles": {n: STRINGS.get("morphe_caption_%s" % t) for n, t in (("size", "size_slider_title"), ("width", "width_title"), ("position", "position_slider_title"))},
        "preview": [STRINGS.get("morphe_caption_preview_primary"), STRINGS.get("morphe_caption_preview_secondary")],
    }
if SINCE:
    # what is new since the reviewed catalogue: a setting it did not have (a renamed one is not new: the
    # rename pairs say what it was called), and a list value its setting did not offer
    old = json.loads(SINCE.read_text(encoding="utf-8"))
    was = {p["key"]: p for p in old["preferences"]}
    renamed_from = {}
    for a, b in out["renames"].items():
        if a in was: renamed_from.setdefault(b, a)
    vals = lambda p: {str(e["value"]) for e in (p.get("entries") or []) + [e for v in (p.get("entryVariants") or []) for e in v["entries"]]}
    new_keys, new_vals = [], {}
    for p in catalogue:
        before = was.get(p["key"]) or was.get(renamed_from.get(p["key"], ""))
        if not before: new_keys.append(p["key"]); continue
        if vals(before):
            # (every version's list counts: Wide search bar and the 21.30+ startup animations were only in a version's
            # list, so they were never tagged New, Dec 9)
            added = list(dict.fromkeys(v for v in sorted(vals(p), key=lambda v: [str(e["value"]) for e in (p.get("entries") or []) + [e for x in (p.get("entryVariants") or []) for e in x["entries"]]].index(v)) if v not in vals(before)))
            if added: new_vals[p["key"]] = added
    # what the catalogue being replaced still had waiting for review stays New, whatever baseline was found
    # (the watcher's baseline search can miss the reviewed version: the New list must never shrink by itself)
    pn = (json.loads(OUT.read_text(encoding="utf-8")).get("newSince") if OUT.exists() else None) or {}
    here = {p["key"]: p for p in catalogue}
    for k in pn.get("keys", []):
        if k in here and k not in new_keys: new_keys.append(k)
    for k, vs in (pn.get("values") or {}).items():
        if k in here:
            have = vals(here[k]); keep = [v for v in vs if v in have and v not in new_vals.get(k, [])]
            if keep: new_vals[k] = new_vals.get(k, []) + keep
    # settings whose previews Max approved since that review stay reviewed: the baseline is older than the approvals, so
    # without this list a fresh extraction would tag them New again (Max, Dec 3: approved New tab stories lose the tag)
    reviewed = sorted(k for k in pn.get("reviewed", []) if k in here)
    new_keys = [k for k in new_keys if k not in reviewed]
    # (its choices too, but not one Morphe added since: Custom of Discord's Activity name came after the review and was never New)
    for k in reviewed:
        fresh = [v for v in new_vals.pop(k, []) if k not in prev or v not in vals(prev[k]) or v in (pn.get("values") or {}).get(k, [])]
        if fresh: new_vals[k] = fresh
    # The day Morphe added each one (Max, Dec 10: "settings that get listed in New have a time limit. Everything that was
    # added in the last week of patches stays there, then quietly starts leaving" in the release build; the editor drops
    # it from New after NEW_DAYS, core.js): the day of the first Morphe commit since the review that has the key (or the
    # value) in it, else the day it was first listed here, else this checkout's day.
    base_src = pn["source"] if pn.get("keys") and pn.get("source") else old["source"]
    base = (re.search(r"@([0-9a-f]{7,})", base_src or "") or [None, None])[1]
    today = out["source"].split()[-1]
    had_k, had_v = pn.get("added") or {}, pn.get("addedValues") or {}
    def first_day(text):
        if not base: return None
        try:
            r = subprocess.run(["git", "-C", str(ROOT), "log", "--reverse", "--format=%cs", "-S" + text, base + "..HEAD", "--",
                                "extensions", "patches/src/main"], capture_output=True, encoding="utf-8", timeout=120)
            days = r.stdout.split(); return days[0] if days else None
        except Exception: return None
    # (approved ones keep their day: a release still lists them until their week is over, core.js newSince)
    added = {k: had_k[k] for k in reviewed if k in had_k} | {k: had_k.get(k) or first_day('"%s"' % k) or first_day('"%s"' % k[len("morphe_"):]) or first_day('name="%s_' % k) or today for k in sorted(new_keys)}
    added_vals = {k: {v: (had_v.get(k) or {}).get(v) or first_day(v) or today for v in vs} for k, vs in sorted(new_vals.items())}
    out["newSince"] = {"source": base_src, "keys": sorted(new_keys), "values": dict(sorted(new_vals.items())), "reviewed": reviewed,
                       "added": added, "addedValues": added_vals}
# (whole or not at all: a run that failed while writing left an empty catalogue behind)
_tmp = OUT.with_name(OUT.name + ".tmp")
_tmp.write_text(json.dumps(out, indent=1, ensure_ascii=False), encoding="utf-8")
_tmp.replace(OUT)
print(json.dumps(out["counts"]))
