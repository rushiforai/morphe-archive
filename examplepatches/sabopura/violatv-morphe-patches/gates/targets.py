"""Gates T1 and T2: a target Twitch no longer has leaves out only the features that look for it, and a released
feature takes no new target (AGENTS.md: a target that misses in a newer Twitch takes its whole feature out with it,
so what worked before stops too; N1 and N3 did that, 2026-11-28).

T1, the sources: in each bytecode patch's own execute and finalize blocks, every statement is a feature
(applyFeature(Registry.x) { }), a part several features share (val x = shared { }, its type given or not), or a
constant string, and nothing more (a call after the braces, or after a semicolon, is a statement of its own; a string's template is code). Anything
else runs outside every feature, and a target it looks for that misses stops the whole patch, every feature in it
(Q4-2: the chat line builder's three targets). Sources with no bytecode patch check nothing.

T2, a patching run: the gates-only patch "ViolaTV gates: write the targets each feature finds" writes the targets each
feature looked for (with the shared parts it used; a part it works without counts apart as "<feature>.<part>").
None may be looked for outside a feature, and a feature in the newest release's record (gates/targets/<version>.json)
may look only for the targets it looked for there, through shared parts too; a new target belongs in a new feature
or a part it works without, which may take new ones, recorded or not (the feature works without it). Every released feature is in the run: a target or a feature that was only renamed is
renamed in that record in the same commit. A record lists no target outside its features (1.0.0's three are counted
for the features that used them in v1.0.0's Chat.kt; its "note" says which). An empty run or record checks nothing.

  python -I gates/targets.py sources <patches/src/main/kotlin>        T1
  python -I gates/targets.py check <twitch.apkm> <out-dir>              T2 against the newest record
  python -I gates/targets.py record <version> <twitch.apkm> <out-dir>   at a release: writes gates/targets/<version>.json

Exit 0 pass, 1 fail, 2 nothing was checked.
"""
import json
import os
import pathlib
import re
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "gates"))
RECORDS = ROOT / "gates" / "targets"
TOOL_CLASSES = ROOT / "patches" / "build" / "classes" / "kotlin" / "tools"
RECORD_PATCH = "ViolaTV gates: write the targets each feature finds"
OUTSIDE = "(outside any feature)"
BACKSLASH = chr(92)

# region T1: the sources

# A statement that opens a block with one of these is allowed when the block ends the statement.
BLOCKS = [
    re.compile(r"applyFeature\s*\(\s*Registry\.\w+\s*\)\s*\{"),
    # A shared part, with its type or without ("val x: Shared<T> = shared<T> {").
    re.compile(r"val\s+\w+\s*(?::\s*[\w.<>, ?]+?\s*)?=\s*shared\s*(?:<[\w.<>, ?]*>\s*)?\{"),
]
WHOLE = [
    re.compile(r'val \w+ = "[^"$]*"$'),
    # The ledger's own patch starts a fresh ledger and at the end writes it into the extension: it looks for nothing.
    re.compile(r"Ledger\.reset\(\)$"),
    re.compile(r"writeApplied\(Ledger\.json\(packageMetadata\.versionName\)\)$"),
]


def allowed(statement):
    """[statement] (code only) is a feature, a shared part or a constant, with nothing after it."""
    for rule in BLOCKS:
        match = rule.match(statement)
        if match and _closing(statement, match.end() - 1) == len(statement) - 1:
            return True
    return any(rule.match(statement) for rule in WHOLE)


def _skip_string(src, i, templates=None):
    """[i] is a string's opening quote; the index after its closing one (templates and raw strings included). Each
    template's span ("${...}") is added to [templates]."""
    raw = src.startswith('"""', i)
    j = i + (3 if raw else 1)
    while True:
        if raw and src.startswith('"""', j):
            j += 3
            while j < len(src) and src[j] == '"':
                j += 1
            return j
        c = src[j]
        if not raw and c == BACKSLASH:
            j += 2
        elif not raw and c == '"':
            return j + 1
        elif src.startswith("${", j):
            end = _skip_template(src, j + 2)
            if templates is not None:
                templates.append((j, end))
            j = end
        else:
            j += 1


def _skip_template(src, j):
    depth = 0
    while True:
        c = src[j]
        if c == '"':
            j = _skip_string(src, j)
            continue
        if c == "{":
            depth += 1
        elif c == "}":
            if depth == 0:
                return j + 1
            depth -= 1
        j += 1


def code_only(src):
    """[src] with comments blanked and strings emptied to their quotes but for their templates ("${...}"), which are
    code; the same length and lines."""
    out, i, n = [], 0, len(src)
    while i < n:
        if src.startswith("//", i):
            j = src.find("\n", i)
            j = n if j < 0 else j
        elif src.startswith("/*", i):
            j = src.find("*/", i) + 2
        elif src[i] == '"':
            templates = []
            j = _skip_string(src, i, templates)
            piece = list('"' + re.sub(r"[^\n]", " ", src[i + 1:j - 1]) + '"')
            for start, end in templates:
                piece[start - i:end - i] = code_only(src[start:end])
            out.append("".join(piece))
            i = j
            continue
        elif src[i] == "'":
            j = src.index("'", i + (2 if src[i + 1] == BACKSLASH else 1)) + 1
            out.append("'" + " " * (j - i - 2) + "'")
            i = j
            continue
        else:
            out.append(src[i])
            i += 1
            continue
        out.append(re.sub(r"[^\n]", " ", src[i:j]))
        i = j
    return "".join(out)


def _closing(code, at):
    """The index of the bracket that closes the one at [at]."""
    pairs = {"(": ")", "{": "}", "[": "]"}
    stack = []
    for j in range(at, len(code)):
        if code[j] in pairs:
            stack.append(pairs[code[j]])
        elif code[j] in ")}]":
            if not stack or stack.pop() != code[j]:
                raise ValueError(f"unbalanced brackets at {j}")
            if not stack:
                return j
    raise ValueError("unbalanced brackets")


def _statements(code, start, stop):
    """The top-level statements between the braces at [start] and [stop], each ended by a line or a semicolon:
    (offset, text) pairs. A line that ends in "=", or is followed by one that opens a block, goes on (Kotlin reads
    "shared" and a "{" on the next line as one call)."""
    depth, begin, found = 0, start + 1, []
    for j in range(start + 1, stop + 1):
        c = code[j]
        if c in "([{":
            depth += 1
        elif c in ")]}" and j != stop:
            depth -= 1
        if c == "\n" and depth == 0 and j != stop and _goes_on(code[begin:j], code[j:stop]):
            continue
        if (c in "\n;" and depth == 0) or j == stop:
            text = code[begin:j]
            if text.strip():
                found.append((begin + len(text) - len(text.lstrip()), text.strip()))
            begin = j + 1
    return found


def _goes_on(line, rest):
    """Whether the statement whose line so far is [line] goes on past its line break, [rest] following."""
    return line.rstrip().endswith("=") or rest.lstrip().startswith("{")


def blocks(code):
    """The execute and finalize blocks of [code]'s bytecode patches: (opening brace, closing brace) pairs. Only the
    patch's own, its statements: a call named so inside a feature or a shared part is theirs (Q11c-4)."""
    found = []
    for patch in re.finditer(r"(?<![.\w])bytecodePatch\s*(?=[({])", code):
        at = patch.end()
        if code[at] == "(":
            at = _closing(code, at) + 1
        body = code.index("{", at)
        for offset, statement in _statements(code, body, _closing(code, body)):
            block = re.match(r"(?:execute|finalize)\s*\{", statement)
            if block:
                start = offset + block.end() - 1
                found.append((start, _closing(code, start)))
    return found


def outside(source):
    """The statements of [source]'s bytecode patches' execute and finalize blocks that are not a feature, a shared
    part or a constant: (line, first line of the statement) pairs."""
    code = code_only(source)
    found = []
    for start, stop in blocks(code):
        for offset, statement in _statements(code, start, stop):
            if not allowed(statement):
                found.append((source.count("\n", 0, offset) + 1, source[offset:].splitlines()[0].strip().rstrip(";").strip()))
    return found


def sources(folder):
    folder = pathlib.Path(folder)
    files = sorted(folder.rglob("*.kt"))
    if not files:
        print(f"T1: no Kotlin sources in {folder}")
        return 2
    sources = {f: f.read_text(encoding="utf-8") for f in files}
    patches = sum(len(blocks(code_only(text))) for text in sources.values())
    if not patches:
        print(f"T1: no bytecode patch's execute block in {len(files)} files")
        return 2
    problems = [f"{f.relative_to(folder).as_posix()}:{line}: {text}" for f, source in sources.items()
                for line, text in outside(source)]
    for problem in problems:
        print("T1 runs outside every feature (a missing target would stop the whole patch; put it in applyFeature or shared):", problem)
    print(f"T1: {len(files)} files, {patches} blocks, {len(problems)} statements outside the features")
    return 1 if problems else 0

# endregion

# region T2: a patching run


def version_key(name):
    return tuple(int(part) for part in re.findall(r"\d+", name))


def newest_record(folder=RECORDS):
    records = sorted(folder.glob("*.json"), key=lambda p: version_key(p.stem))
    return records[-1] if records else None


def _part(feature, features):
    """Whether [feature] is a part ("<feature>.<part>") of one of [features]."""
    return any(feature.startswith(other + ".") for other in features)


def compare(found, record):
    """The problems of one run's targets ([found], feature to targets) against a release's [record]."""
    problems = [f"{target} is looked for outside every feature" for target in sorted(found.get(OUTSIDE, []))]
    released = record["features"]
    if released.get(OUTSIDE):
        # Any released feature could take those (Q11b-1): the record names the features that used them instead.
        problems.append(f"the {record['release']} record lists targets outside every feature ({', '.join(released[OUTSIDE])}): "
                        "list each under the features that used it")
    for feature, targets in sorted(found.items()):
        # A part works without its targets: one it takes later never leaves its feature out (Q11c-5).
        if feature == OUTSIDE or feature not in released or _part(feature, released):
            continue
        new = sorted(set(targets) - set(released[feature]))
        if new:
            problems.append(f"{feature}, released in {record['release']}, now also looks for {', '.join(new)}: "
                            "a new target belongs in a new feature (or a part it works without)")
    for feature in sorted(released):
        # A part ("<feature>.<part>") may go or be renamed; it takes any target anyway.
        if feature != OUTSIDE and feature not in found and not _part(feature, released):
            problems.append(f"{feature}, released in {record['release']}, is not in this run: rename it in the record with the feature")
    return problems


def record_mpp(out):
    """The newest patches file with the gates-only record patch added (the tools' classes, never shipped)."""
    import patch
    source, target = patch.newest_mpp(), out / "targets.mpp"
    classes = list(TOOL_CLASSES.rglob("TargetsRecord*.class"))
    if not classes:
        sys.exit("T2: build the tools first: gradlew :patches:toolsClasses")
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as dst:
        for item in src.infolist():
            dst.writestr(item, src.read(item.filename))
        for f in classes:
            dst.write(f, f.relative_to(TOOL_CLASSES).as_posix())
    return target


def found_in_run(apkm, out):
    """Patches [apkm] with the record patch and returns what each feature looked for."""
    import patch
    out.mkdir(parents=True, exist_ok=True)
    written = out / "targets-found.json"
    written.unlink(missing_ok=True)
    os.environ["VIOLATV_MPP"] = str(record_mpp(out))
    os.environ["VIOLATV_TARGETS_OUT"] = str(written)
    if patch.main(["patch.py", str(apkm), str(out / "patched"), "-e", RECORD_PATCH]) != 0 or not written.exists():
        return None
    return json.loads(written.read_text(encoding="utf-8"))


def check(apkm, out):
    record_file = newest_record()
    if record_file is None:
        print("T2: no release record in gates/targets")
        return 2
    record = json.loads(record_file.read_text(encoding="utf-8"))
    if not record.get("features"):
        print(f"T2: the {record_file.name} record lists no feature")
        return 2
    found = found_in_run(apkm, pathlib.Path(out))
    if not found:
        print("T2: the patching run wrote no targets")
        return 2
    problems = compare(found, record)
    for problem in problems:
        print("T2:", problem)
    print(f"T2: {len(found)} features against the {record['release']} record, {len(problems)} problems")
    return 1 if problems else 0


def record(version, apkm, out):
    found = found_in_run(apkm, pathlib.Path(out))
    if not found:
        print("T2: the patching run wrote no targets")
        return 2
    if found.get(OUTSIDE):
        print("T2: not recorded: targets are looked for outside every feature:", ", ".join(found[OUTSIDE]))
        return 1
    twitch = re.search(r"(\d+\.\d+\.\d+)", pathlib.Path(apkm).name)
    data = {"release": version, "twitch": twitch.group(1) if twitch else "?", "features": found}
    RECORDS.mkdir(parents=True, exist_ok=True)
    (RECORDS / f"{version}.json").write_text(json.dumps(data, indent=1, sort_keys=True) + "\n", encoding="utf-8")
    print(f"T2: recorded {len(found)} features for {version}")
    return 0

# endregion


def main(argv):
    if len(argv) >= 3 and argv[1] == "sources":
        return sources(argv[2])
    if len(argv) == 4 and argv[1] == "check":
        return check(argv[2], argv[3])
    if len(argv) == 5 and argv[1] == "record":
        return record(argv[2], argv[3], argv[4])
    print(__doc__)
    return 2


if __name__ == "__main__":
    sys.exit(main(sys.argv))
