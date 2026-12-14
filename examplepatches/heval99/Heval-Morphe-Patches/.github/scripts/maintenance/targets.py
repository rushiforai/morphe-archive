"""Supported app targets read from Constants.kt (one newest verified AppTarget per COMPATIBILITY_* entry)."""
import re
from pathlib import Path

CONSTANTS = Path("patches/src/main/kotlin/app/template/patches/shared/Constants.kt")


def strip_comments(text):
    """Blank out // and /* */ comments (string-aware) so history notes mentioning AppTarget(...) do not count."""
    out = []
    i, n = 0, len(text)
    while i < n:
        c = text[i]
        if text.startswith('"""', i):
            j = text.find('"""', i + 3)
            j = n if j < 0 else j + 3
            out.append(text[i:j])
            i = j
        elif c == '"':
            j = i + 1
            while j < n and text[j] != '"':
                j += 2 if text[j] == "\\" else 1
            out.append(text[i:j + 1])
            i = j + 1
        elif text.startswith("//", i):
            j = text.find("\n", i)
            j = n if j < 0 else j
            out.append(" " * (j - i))
            i = j
        elif text.startswith("/*", i):
            j = text.find("*/", i + 2)
            j = n if j < 0 else j + 2
            out.append(re.sub(r"[^\n]", " ", text[i:j]))
            i = j
        else:
            out.append(c)
            i += 1
    return "".join(out)


def matching_paren(text, open_idx):
    """Index of the ')' closing the '(' at open_idx, skipping string literals."""
    depth, i, n = 0, open_idx, len(text)
    while i < n:
        c = text[i]
        if c == '"':
            i += 1
            while i < n and text[i] != '"':
                i += 2 if text[i] == "\\" else 1
        elif c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
            if depth == 0:
                return i
        i += 1
    raise ValueError("unbalanced parenthesis in Constants.kt")


def _int(s):
    return int(s.replace("_", ""))


def parse_app_target(body):
    m = re.search(r'\bversion\s*=\s*(?:"([^"]*)"|(null))', body)
    version = m.group(1) if m else None
    code = re.search(r"\bversionCode\s*=\s*(\d[\d_]*)", body)
    codes = None
    cm = re.search(r"\bversionCodes\s*=\s*mapOf\s*\(([^)]*)\)", body)
    if cm:
        codes = {}
        for abi, num in re.findall(r"(?:SupportedAbi\.)?(\w+)\s+to\s+(\d[\d_]*)", cm.group(1)):
            codes[abi] = _int(num)
    sdk = re.search(r"\bminSdk\s*=\s*(\d+)", body)
    return {"version": version, "versionCode": _int(code.group(1)) if code else None,
            "versionCodes": codes or None, "minSdk": int(sdk.group(1)) if sdk else None}


def parse_constants(path=None, text=None):
    """Every `val COMPATIBILITY_* = Compatibility(...)`: constant, name, packageName, signer pins and targets."""
    if text is None:
        text = Path(path or CONSTANTS).read_text(encoding="utf-8")
    text = strip_comments(text)
    entries = []
    for m in re.finditer(r"\bval\s+(COMPATIBILITY_\w+)\s*=\s*Compatibility\s*\(", text):
        end = matching_paren(text, m.end() - 1)
        block = text[m.end():end]
        name = re.search(r'\bname\s*=\s*"([^"]*)"', block)
        pkg = re.search(r'\bpackageName\s*=\s*"([^"]+)"', block)
        targets = []
        tm = re.search(r"\btargets\s*=\s*listOf\s*\(", block)
        if tm:
            tend = matching_paren(block, tm.end() - 1)
            inner = block[tm.end():tend]
            for am in re.finditer(r"\bAppTarget\s*\(", inner):
                aend = matching_paren(inner, am.end() - 1)
                targets.append(parse_app_target(inner[am.end():aend]))
        signers = []
        sm = re.search(r"\bsignatures\s*=\s*setOf\s*\(", block)
        if sm:
            send = matching_paren(block, sm.end() - 1)
            signers = [s.lower() for s in re.findall(r'"([0-9a-fA-F]{64})"', block[sm.end():send])]
        form = re.search(r"\bformFactor\s*=\s*FormFactor\.(\w+)", block)
        abis = sorted({a for t in targets for a in (t.get("versionCodes") or {})})
        entries.append({"constant": m.group(1), "name": name.group(1) if name else m.group(1),
                        "package": pkg.group(1) if pkg else None, "targets": targets, "signers": signers,
                        "formFactor": form.group(1) if form else "MOBILE", "abis": abis})
    return entries


def artifact_key(entry):
    """Entries with the same key are built from the same APK (twins such as X and X_EXPERIMENTAL). A different form
    factor (TV, Wear) or per-ABI versionCodes mean a different build that must be acquired and verified on its own."""
    return entry["package"], entry.get("formFactor") or "MOBILE", tuple(entry.get("abis") or ())


def top_code(target):
    codes = target.get("versionCodes")
    if codes:
        return max(codes.values())
    return target.get("versionCode")


def verified_target(entry):
    """The highest target (numeric version key, then highest versionCode). any_version for `version = null`."""
    from .versions import version_key
    targets = entry["targets"]
    if not targets:
        return {"version": None, "versionCode": None, "any_version": False, "known": False}
    best = max(targets, key=lambda t: (version_key(t["version"]) or (), top_code(t) or 0))
    code = top_code(best)
    return {"version": best["version"], "versionCode": code, "any_version": best["version"] is None,
            "known": True, "versionCodes": best["versionCodes"]}
