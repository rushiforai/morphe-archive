"""Version comparison against a verified target (same rules as the local Update Scout)."""
import re

from .targets import top_code

# Wear OS builds share the phone package (FotMob: "236.253021660w..."); never an update for the phone app.
WEAR_RE = re.compile(r"(?i)\dw(?=[\d._\-]|$)|wear")
SCHEME_RATIO = 3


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
    vk = cmp(version_key(version), version_key(target["version"]))
    tcode = top_code(target)
    vc = None
    if code is not None and tcode is not None and abs(len(str(code)) - len(str(tcode))) <= 1:
        vc = 0 if code in (target.get("versionCodes") or {}).values() else cmp(code, tcode)
    if vc is not None:
        if vc != 0 and vk != 0 and vc != vk:
            return "AMBIGUOUS", f"version ({version}) and versionCode ({code}) disagree with the target"
        result = vc
    else:
        result = vk
    return ("CURRENT", "") if result == 0 else ("NEWER", "") if result > 0 else ("OLDER-ON-PLAY", "")


def newest_version(listed):
    """Newest entry of a mirror version list. Mirror lists are not in release order, so every entry is parsed and
    the maximum reported, with ordering_confident False when the list is unsorted or mixes version schemes."""
    keyed = [(v, version_key(v)) for v in listed]
    parsed = [(v, k) for v, k in keyed if k]
    ignored = [v for v, k in keyed if not k]
    notes = []
    confident = bool(parsed)
    if ignored:
        notes.append(f"ignored non-numeric entries: {ignored}")
    if [k for _, k in parsed] != sorted(k for _, k in parsed):
        confident = False
        notes.append("list is not sorted ascending by version")
    majors = [k[0] for _, k in parsed]
    if majors and max(majors) >= SCHEME_RATIO * max(min(majors), 1):
        confident = False
        notes.append("entries look like different version schemes: " +
                     ", ".join(sorted({v for v, k in parsed if k[0] in (min(majors), max(majors))})))
    latest = max(parsed, key=lambda p: p[1])[0] if parsed else None
    return {"latest": latest, "versions": list(listed), "ordering_confident": confident, "ordering_notes": notes}
