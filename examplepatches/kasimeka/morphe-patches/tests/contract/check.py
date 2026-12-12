"""Checks that the compiled extension still offers everything the patches reach into by name.

The patches call extension methods by exact JVM signature, look members up by name to rewrite their
bodies, match extension methods with fingerprints, and replace each patch's isPatchIncluded(). A port
that renames, un-statics or mangles one of these still compiles, so this reads the patches and
compares them with javap's view of the classes.
"""

import pathlib
import re
import subprocess
import sys

REPO = pathlib.Path(__file__).resolve().parents[2]
PATCHES = REPO / "patches/src/main/kotlin"
BUILD = REPO / "extensions/shared/library/build/intermediates"
CLASS_DIRS = [
    BUILD / "javac/debug/compileDebugJavaWithJavac/classes",
    BUILD / "built_in_kotlinc/debug/compileDebugKotlin/classes",
]

CLASS = r"Lapp/morphe/extension/[\w/$]+;"
CALL = re.compile(r"(" + CLASS + r")->([\w$<>]+)\(([^)\"]*)\)([\w/$;\[]+?)(?=[\s\"',`)]|$)")
CONST = re.compile(r"(?:const\s+)?val\s+(\w+)\s*=\s*\"(" + CLASS + r")\"")
VIA_CONST = re.compile(r"\$\{?(\w+)\}?->([\w$<>]+)\(([^)\"]*)\)([\w/$;\[]+?)(?=[\s\"',`)]|$)")
INCLUDED = re.compile(r"setExtensionIsPatchIncluded\(\s*\"(" + CLASS + r")\"")
LOOKUP = re.compile(r"\bname\s*==\s*\"([\w$]+)\"")
CLASS_DEF = r"(?:mutableClassDefBy|classDefBy|mutableClassDefByOrNull|classDefByOrNull)"
CLASS_ARG = r"\(\s*(?:\"(" + CLASS + r")\"|(\w+))\s*\)"
MEMBER = re.compile(r"^\s+(.*?)\b([\w$<>]+)(\(.*\))?;$")
FINGERPRINT = re.compile(r"\bFingerprint\s*\(")
MODIFIERS = {"public", "private", "protected", "static", "final", "synchronized", "native", "abstract"}
DESCRIPTOR_TYPE = re.compile(r"\[*(?:L[^;]+;|[ZBCSIJFDV])")


def skip_string(text, i):
    # The index just past the Kotlin string literal that starts at i.
    if text.startswith('"""', i):
        return text.index('"""', i + 3) + 3
    i += 1
    while text[i] != '"':
        i += 2 if text[i] == "\\" else 1
    return i + 1


def enclosed(text, open_at, opener, closer):
    # The text from the bracket at open_at to its match, with string literals skipped.
    depth, i = 0, open_at
    while i < len(text):
        c = text[i]
        if c == '"':
            i = skip_string(text, i)
            continue
        depth += 1 if c == opener else -1 if c == closer else 0
        if depth == 0:
            return text[open_at : i + 1]
        i += 1
    return text[open_at:]


def block(text, start):
    # The brace block that opens at or after start.
    return enclosed(text, text.index("{", start), "{", "}")


def resolve(literal, name, visible, bound):
    return literal or visible.get(name) or bound.get(name)


def extension_lookups(text, visible):
    # Member names looked up on extension classes, by class. Other lookups in the same file target
    # Photos' own classes, so only these shapes count: a class def's apply block, a chain straight
    # off a class def, a variable bound to a class def, and a local helper that looks up its String
    # parameter on such a variable.
    found = {}

    def add(cls, names):
        if cls and names:
            found.setdefault(cls, set()).update(names)

    bound = {}
    for m in re.finditer(r"val\s+(\w+)\s*(?::\s*[\w.<>?]+\s*)?=\s*" + CLASS_DEF + CLASS_ARG, text):
        cls = resolve(m.group(2), m.group(3), visible, bound)
        if cls:
            bound[m.group(1)] = cls
    for m in re.finditer(CLASS_DEF + CLASS_ARG + r"\s*\.apply", text):
        add(resolve(m.group(1), m.group(2), visible, bound), LOOKUP.findall(block(text, m.end())))
    for m in re.finditer(CLASS_DEF + CLASS_ARG + r"\s*\??\.(?:methods|fields)", text):
        add(resolve(m.group(1), m.group(2), visible, bound), LOOKUP.findall(block(text, m.end())))
    for var, cls in bound.items():
        member_access = re.compile(r"\b" + var + r"\??\.(?:methods|fields)")
        for m in member_access.finditer(text):
            add(cls, LOOKUP.findall(block(text, m.end())))
        for helper in re.finditer(r"fun\s+(\w+)\(\s*(\w+)\s*:\s*String\b", text):
            body = block(text, helper.end())
            if member_access.search(body) and re.search(r"\bname\s*==\s*" + helper.group(2) + r"\b", body):
                calls = re.compile(r"\b" + helper.group(1) + r"\(\s*\"([\w$]+)\"")
                add(cls, calls.findall(text))
    return found


def kotlin_strings(text):
    return re.findall(r"\"((?:[^\"\\]|\\.)*)\"", text)


def fingerprints(text, visible):
    # Fingerprints that name an extension method: (class, name, access flags or None, return type or
    # None, parameters or None). The patcher compares flags exactly and matches the return type and
    # each parameter as a prefix.
    found = []
    for m in FINGERPRINT.finditer(text):
        args = enclosed(text, m.end() - 1, "(", ")")
        cls = re.search(r"definingClass\s*=\s*(?:\"(" + CLASS + r")\"|(\w+))", args)
        name = re.search(r"\bname\s*=\s*\"([\w$<>]+)\"", args)
        target = cls and resolve(cls.group(1), cls.group(2), visible, {})
        if not (target and name):
            continue
        flags = re.search(r"accessFlags\s*=\s*listOf\(([^)]*)\)", args)
        wanted = flags and frozenset(
            f.split(".")[-1].strip().lower() for f in flags.group(1).split(",") if f.strip()
        )
        returns = re.search(r"returnType\s*=\s*\"([^\"]*)\"", args)
        params = re.search(r"parameters\s*=\s*listOf\(([^)]*)\)", args)
        found.append(
            (
                target,
                name.group(1),
                wanted,
                returns and returns.group(1),
                params and tuple(kotlin_strings(params.group(1))),
            )
        )
    return found


def required():
    calls, lookups, prints = set(), {}, set()
    # Constants are resolved within their package directory: several packages reuse a name such as
    # EXTENSION_CLASS_DESCRIPTOR for different classes.
    package_consts = {}
    for path in PATCHES.rglob("*.kt"):
        package_consts.setdefault(path.parent, {}).update(CONST.findall(path.read_text()))
    for path in PATCHES.rglob("*.kt"):
        text = path.read_text()
        rel = str(path.relative_to(REPO))
        visible = dict(package_consts[path.parent])
        for package, name in re.findall(r"^import\s+([\w.]+)\.(\w+)\s*$", text, re.M):
            imported = package_consts.get(PATCHES / package.replace(".", "/"), {})
            if name in imported:
                visible[name] = imported[name]
        prints.update((rel,) + f for f in fingerprints(text, visible))
        if not re.search(CLASS, text) and not any(c in text for c in visible):
            continue
        consts = dict(CONST.findall(text))
        calls.update(CALL.findall(text))
        for name, method, args, ret in VIA_CONST.findall(text):
            if name in consts:
                calls.add((consts[name], method, args, ret))
        calls.update((cls, "isPatchIncluded", "", "Z") for cls in INCLUDED.findall(text))
        for cls, names in extension_lookups(text, visible).items():
            lookups.setdefault((rel, cls), set()).update(names)
    calls = {c for c in calls if not c[1].startswith("$")}
    return calls, lookups, prints


def members(classes):
    # javap -s prints each member's declaration line followed by its descriptor line.
    out = subprocess.run(
        ["javap", "-p", "-s", "-cp", ":".join(map(str, CLASS_DIRS))]
        + [c[1:-1].replace("/", ".") for c in sorted(classes)],
        capture_output=True,
        text=True,
    )
    found, current, pending = {}, None, None
    for line in out.stdout.splitlines():
        header = re.match(r"^(?:public |final |abstract |\w+ )*(?:class|interface|enum) ([\w.$]+)", line)
        if header:
            current = "L" + header.group(1).replace(".", "/") + ";"
            found[current] = []
            continue
        if line.strip().startswith("descriptor:") and pending:
            found[current].append((pending[0], pending[1], line.split(":", 1)[1].strip(), pending[2]))
            pending = None
            continue
        member = MEMBER.match(line)
        if current and member:
            words = set(member.group(1).split())
            pending = (member.group(2), "static" in words, frozenset(words & MODIFIERS))
    return found


def fingerprint_matches(member, wanted, returns, params):
    _, _, desc, mods = member
    if not desc.startswith("("):
        return False
    args, ret = desc[1:].split(")", 1)
    types = DESCRIPTOR_TYPE.findall(args)
    return (
        (wanted is None or mods == wanted)
        and (returns is None or ret.startswith(returns))
        and (params is None or (len(types) == len(params) and all(t.startswith(p) for t, p in zip(types, params))))
    )


def describe(member):
    _, _, desc, mods = member
    return " ".join(sorted(mods)) + " " + desc


def check_fingerprints(prints, found):
    failures = []
    for path, cls, name, wanted, returns, params in sorted(prints, key=lambda p: (p[1], p[2], p[0])):
        have = found.get(cls)
        if have is None:
            failures.append(f"{path}: fingerprint class {cls} is missing")
            continue
        named = [m for m in have if m[0] == name]
        if not any(fingerprint_matches(m, wanted, returns, params) for m in named):
            want = " ".join(sorted(wanted or ())) + f" ({','.join(params or ('*',))}){returns or '*'}"
            shown = " or ".join(map(describe, named)) or "no such method"
            failures.append(f"{path}: fingerprint wants {cls}->{name} {want}, found {shown}")
    return failures


def main():
    calls, lookups, prints = required()
    classes = {c[0] for c in calls} | {cls for _, cls in lookups} | {p[1] for p in prints}
    found = members(classes)
    failures = []
    for cls, name, args, ret in sorted(calls):
        desc = f"({args}){ret}"
        have = found.get(cls)
        if have is None:
            failures.append(f"{cls} is missing")
        elif not any(n == name and d == desc and static for n, static, d, _ in have):
            failures.append(f"{cls}->{name}{desc} is missing or not static")
    for (path, cls), names in sorted(lookups.items()):
        if cls not in found:
            failures.append(f"{path} looks up members of {cls}, which is missing")
            continue
        declared = {n for n, _, _, _ in found[cls]}
        failures += [f"{path} looks up {cls} '{n}', which it does not declare" for n in sorted(names - declared)]
    failures += check_fingerprints(prints, found)
    for failure in failures:
        print("FAILED:", failure)
    print(
        f"Checked {len(calls)} patch calls, {sum(len(n) for n in lookups.values())} name lookups "
        f"and {len(prints)} fingerprints."
    )
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
