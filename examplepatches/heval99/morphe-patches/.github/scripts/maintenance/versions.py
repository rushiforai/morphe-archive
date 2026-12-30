"""The one version comparison of this repository: everything that compares versions uses it."""
import re

from .targets import top_code

# Wear OS builds share the phone package (FotMob: "236.253021660w..."); never an update for the phone app.
WEAR_RE = re.compile(r"(?i)\dw(?=[\d._\-]|$)|wear")
SCHEME_RATIO = 3
_NAME_RE = re.compile(r"\D*?(\d+(?:\.\d+)*)(.*)", re.S)
# Words of a build that comes before the release of the same number, lowest first where an order is known.
_PRE_RE = re.compile(r"(?i)(?<![a-z])(alpha|beta|rc|preview|pre|nightly|canary|dev|snapshot|eap)(?![a-z])")
_PRE_RANK = {"alpha": 0, "beta": 1, "rc": 2}
# A release title that is nothing but a pre-release version ("Firefox 150.0 beta 3"); a sentence that says "beta" is not.
_PRE_TITLE_RE = re.compile(r"(?i)\D*\d+(?:\.\d+)*[-_. (]*(?:alpha|beta|rc|preview|pre|nightly|canary|dev|snapshot|eap)[-_. ]*\d*\)?\s*")
_PLAIN_RE = re.compile(r"(?i)release|stable|final|build|[^a-z]")  # says nothing about which build is newer


def version_key(text):
    """Numeric components (split on non-digits) with trailing zeros dropped, or None when there are no digits."""
    if text is None:
        return None
    nums = [int(p) for p in re.findall(r"\d+", str(text))]
    if not nums:
        return None
    while len(nums) > 1 and nums[-1] == 0:
        nums.pop()
    return tuple(nums)


def is_prerelease(text):
    return bool(_PRE_RE.search(str(text or "")))


def names_prerelease(title):
    """The title of a release is itself the name of a pre-release."""
    return bool(_PRE_TITLE_RE.fullmatch(str(title or "")))


def _letters(text):
    """What the rest of a name says besides numbers: "2.0a" -> "a", "2.0-hotfix" -> "hotfix", "2.0 (build 7)" -> ""."""
    m = _NAME_RE.match(str(text))
    return _PLAIN_RE.sub("", _PRE_RE.sub("", m.group(2))).lower() if m else ""


def parse(text):
    """(dotted number without trailing zeros, pre-release word or None, numbers of the rest), or None without digits:
    "2.0-beta1" -> ((2,), "beta", (1,)); "2.0.1v242" -> ((2, 0, 1), None, (242,))."""
    m = _NAME_RE.match(str(text)) if text is not None else None
    if not m:
        return None
    pre = _PRE_RE.search(str(text))
    return version_key(m.group(1)), pre.group(1).lower() if pre else None, tuple(int(n) for n in re.findall(r"\d+", m.group(2)))


def sort_key(text):
    """For picking the newest of a list: a pre-release sorts below its release. () without digits, below all."""
    p = parse(text)
    return (p[0], 0 if p[1] else 1, _PRE_RANK.get(p[1], -1), p[2], _letters(text)) if p else ()


def order(a, b):
    """-1/0/1 comparing version NAMES, None when the names do not say. A pre-release comes before its release. The same
    number with a suffix on one side only ("2.0 (build 7)" and "2.0", "2.0-hotfix" and "2.0") may be the same build or another one: None. One letter
    counts on: "2.0a", "2.0b"."""
    pa, pb = parse(a), parse(b)
    if pa is None or pb is None or bool(WEAR_RE.search(str(a))) != bool(WEAR_RE.search(str(b))):
        return None
    if pa[0] != pb[0]:
        return cmp(pa[0], pb[0])
    if bool(pa[1]) != bool(pb[1]):
        return -1 if pa[1] else 1
    if pa[1] != pb[1]:
        ranks = _PRE_RANK.get(pa[1]), _PRE_RANK.get(pb[1])
        return None if None in ranks else cmp(*ranks)
    if bool(pa[2]) != bool(pb[2]):
        return None
    if pa[2] != pb[2]:
        return cmp(pa[2], pb[2])
    la, lb = _letters(a), _letters(b)
    return 0 if la == lb else cmp(la, lb) if len(la) == len(lb) == 1 else None


def same_scale(a, b):
    """versionCodes of one numbering: one number may have a digit more, not two."""
    return a is not None and b is not None and abs(len(str(a)) - len(str(b))) <= 1


def relation(a_name, a_code, b_name, b_code):
    """-1/0/1/None comparing build a with build b: by versionCode where both are known, else by name."""
    return cmp(a_code, b_code) if same_scale(a_code, b_code) else order(a_name, b_name)


def cmp(a, b):
    return (a > b) - (a < b)


def scheme_mismatch(a, b):
    ka, kb = version_key(a), version_key(b)
    if not ka or not kb:
        return False
    hi, lo = max(ka[0], kb[0]), max(min(ka[0], kb[0]), 1)
    return hi >= SCHEME_RATIO * lo


def compare(target, version, code, secondary):
    """(status, note) of an observed version against the verified target:
    CURRENT, NEWER, OLDER-ON-PLAY, AMBIGUOUS, UNKNOWN or ANY-VERSION."""
    if target["any_version"]:
        return "ANY-VERSION", "target is version = null"
    if not target["known"] or version_key(target["version"]) is None:
        return "UNKNOWN", "no usable verified target"
    if version is None or version_key(version) is None:
        return "UNKNOWN", f"unparsable observed version {version!r}"
    if WEAR_RE.search(str(version)):
        return "AMBIGUOUS", f"{version} looks like a Wear OS build"
    if secondary and scheme_mismatch(target["version"], version):
        return "AMBIGUOUS", f"{version} uses a different version scheme than the target {target['version']}"
    vk = order(version, target["version"])
    tcode = top_code(target)
    vc = None
    if same_scale(code, tcode):
        vc = 0 if code in (target.get("versionCodes") or {}).values() else cmp(code, tcode)
    if vc is not None:
        if vc != 0 and vk and vc != vk:
            return "AMBIGUOUS", f"version ({version}) and versionCode ({code}) disagree with the target"
        result = vc
    elif vk is None:
        return "AMBIGUOUS", f"{version} and the target {target['version']} have the same number: the names do not say which is newer"
    else:
        result = vk
    return ("CURRENT", "") if result == 0 else ("NEWER", "") if result > 0 else ("OLDER-ON-PLAY", "")


def newest_version(listed):
    """Newest entry of a mirror version list. Mirror lists are not in release order, so every entry is parsed and
    the maximum reported, with ordering_confident False when the list is unsorted or mixes version schemes."""
    keyed = [(v, sort_key(v)) for v in listed]
    parsed = [(v, k) for v, k in keyed if k]
    ignored = [v for v, k in keyed if not k]
    notes = []
    confident = bool(parsed)
    if ignored:
        notes.append(f"ignored non-numeric entries: {ignored}")
    if [k for _, k in parsed] != sorted(k for _, k in parsed):
        confident = False
        notes.append("list is not sorted ascending by version")
    majors = [k[0][0] for _, k in parsed]
    if majors and max(majors) >= SCHEME_RATIO * max(min(majors), 1):
        confident = False
        notes.append("entries look like different version schemes: " +
                     ", ".join(sorted({v for v, k in parsed if k[0][0] in (min(majors), max(majors))})))
    latest = max(parsed, key=lambda p: p[1])[0] if parsed else None
    return {"latest": latest, "versions": list(listed), "ordering_confident": confident, "ordering_notes": notes}
