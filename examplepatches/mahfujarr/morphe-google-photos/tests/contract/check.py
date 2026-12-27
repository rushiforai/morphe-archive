"""Verifies that compiled extension classes satisfy every reference in patches/.

Checks:
1. Direct Dalvik method calls: Lapp/morphe/extension/...;->method(params)ret
2. Constant-interpolated calls: $CLASS_CONST->method(params)ret
3. setExtensionIsPatchIncluded("Lapp/morphe/extension/...") -> isPatchIncluded()Z
4. Fingerprint(...) targeting extension classes (name, accessFlags, returnType, parameters)
5. Method/field name == "..." lookups inside extension classDefBy(...) blocks
6. ToolkitBindingsPatch bind("getterName", ...) targets existing ToolkitBindings methods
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

CLASS_RE = r"Lapp/morphe/extension/[\w/$]+;"
CALL_RE = re.compile(r"(" + CLASS_RE + r")->([\w<>]+)\(([^)\"]*)\)([\w/$;\[]+?)(?=[\s\"',`)]|$)")
CONST_RE = re.compile(r"(?:const\s+)?val\s+(\w+)\s*=\s*\"(" + CLASS_RE + r")\"")
VIA_CONST_RE = re.compile(r"\$\{?(\w+)\}?->([\w<>]+)\(([^)\"]*)\)([\w/$;\[]+?)(?=[\s\"',`)]|$)")
INCLUDED_RE = re.compile(r"setExtensionIsPatchIncluded\(\s*\"(" + CLASS_RE + r")\"")
LOOKUP_RE = re.compile(r"\bname\s*==\s*\"([\w$]+)\"")
CLASS_DEF_RE = r"(?:mutableClassDefBy|classDefBy|mutableClassDefByOrNull|classDefByOrNull)"
CLASS_ARG_RE = r"\(\s*(?:\"(" + CLASS_RE + r")\"|(\w+))\s*\)"
FINGERPRINT_RE = re.compile(r"\bFingerprint\s*\(")
BIND_CALL_RE = re.compile(r"\bbind\w*\(\s*\"([\w$]+)\"")
MAP_VAL_RE = re.compile(r"\"[A-Z0-9_]+\"\s+to\s+\"(\w+)\"")
DESCRIPTOR_TYPE_RE = re.compile(r"\[*(?:L[^;]+;|[ZBCSIJFDV])")
MODIFIERS = {"public", "private", "protected", "static", "final", "synchronized", "native", "abstract"}
JAVA_NAME = re.compile(r"^[A-Za-z_$\d.<>\[\]]+$")


def skip_string(text: str, i: int) -> int:
    if text.startswith('"""', i):
        end = text.find('"""', i + 3)
        return len(text) if end == -1 else end + 3
    i += 1
    while i < len(text) and text[i] != '"':
        i += 2 if text[i] == "\\" else 1
    return min(len(text), i + 1)


def enclosed(text: str, open_at: int, opener: str, closer: str) -> str:
    depth, i = 0, open_at
    while i < len(text):
        c = text[i]
        if c == '"':
            i = skip_string(text, i)
            continue
        if c == opener:
            depth += 1
        elif c == closer:
            depth -= 1
            if depth == 0:
                return text[open_at : i + 1]
        i += 1
    return text[open_at:]


def block(text: str, start: int) -> str:
    idx = text.find("{", start)
    return "" if idx == -1 else enclosed(text, idx, "{", "}")


def resolve_cls(literal, var_name, visible, bound):
    return literal or visible.get(var_name) or bound.get(var_name)


def split_descriptor(desc: str):
    if not desc.startswith("(") or ")" not in desc:
        return None
    params_part, ret = desc[1:].split(")", 1)
    return DESCRIPTOR_TYPE_RE.findall(params_part), ret


def collect_constants():
    by_pkg = {}
    by_file = {}
    for kt in PATCHES.rglob("*.kt"):
        text = kt.read_text(encoding="utf-8")
        pkg_m = re.search(r"^\s*package\s+([\w.]+)", text, re.M)
        pkg = pkg_m.group(1) if pkg_m else ""
        consts = dict(CONST_RE.findall(text))
        by_file[kt] = (pkg, consts, text)
        by_pkg.setdefault(pkg, {}).update(consts)
    return by_pkg, by_file


def visible_constants(pkg, consts, text, by_pkg):
    vis = dict(by_pkg.get(pkg, {}))
    for imp in re.findall(r"^\s*import\s+([\w.*]+)", text, re.M):
        if imp.endswith(".*"):
            vis.update(by_pkg.get(imp[:-2], {}))
        elif "." in imp:
            imp_pkg, sym = imp.rsplit(".", 1)
            if sym in by_pkg.get(imp_pkg, {}):
                vis[sym] = by_pkg[imp_pkg][sym]
    vis.update(consts)
    return vis


def extension_lookups(text: str, visible: dict) -> dict:
    found = {}

    def add(cls, names):
        if cls and names:
            found.setdefault(cls, set()).update(names)

    bound = {}
    for m in re.finditer(r"val\s+(\w+)\s*(?::\s*[\w.<>?]+\s*)?=\s*" + CLASS_DEF_RE + CLASS_ARG_RE, text):
        cls = resolve_cls(m.group(2), m.group(3), visible, bound)
        if cls:
            bound[m.group(1)] = cls
    for m in re.finditer(CLASS_DEF_RE + CLASS_ARG_RE + r"\s*\.apply", text):
        add(resolve_cls(m.group(1), m.group(2), visible, bound), LOOKUP_RE.findall(block(text, m.end())))
    for m in re.finditer(CLASS_DEF_RE + CLASS_ARG_RE + r"\s*\??\.(?:methods|fields)", text):
        add(resolve_cls(m.group(1), m.group(2), visible, bound), LOOKUP_RE.findall(block(text, m.end())))
    for var, cls in bound.items():
        member_access = re.compile(r"\b" + re.escape(var) + r"\??\.(?:methods|fields)")
        for m in member_access.finditer(text):
            add(cls, LOOKUP_RE.findall(block(text, m.end())))
        for helper in re.finditer(r"fun\s+(\w+)\(\s*(\w+)\s*:\s*String\b", text):
            body = block(text, helper.end())
            if member_access.search(body) and re.search(r"\bname\s*==\s*" + re.escape(helper.group(2)) + r"\b", body):
                calls = re.compile(r"\b" + re.escape(helper.group(1)) + r"\(\s*\"([\w$]+)\"")
                add(cls, calls.findall(text))
    return found


def parse_fingerprints(text: str, visible: dict):
    found = []
    for m in FINGERPRINT_RE.finditer(text):
        args = enclosed(text, m.end() - 1, "(", ")")
        cls = re.search(r"definingClass\s*=\s*(?:\"(" + CLASS_RE + r")\"|(\w+))", args)
        name = re.search(r"\bname\s*=\s*\"([\w$<>]+)\"", args)
        target = cls and resolve_cls(cls.group(1), cls.group(2), visible, {})
        if not (target and name):
            continue
        flags_m = re.search(r"accessFlags\s*=\s*listOf\(([^)]*)\)", args)
        wanted_flags = (
            frozenset(f.split(".")[-1].strip().lower() for f in flags_m.group(1).split(",") if f.strip())
            if flags_m
            else None
        )
        ret_m = re.search(r"returnType\s*=\s*\"([^\"]+)\"", args)
        params_m = re.search(r"parameters\s*=\s*listOf\(([^)]*)\)", args)
        params = (
            [p.strip().strip('"') for p in params_m.group(1).split(",") if p.strip()]
            if params_m
            else None
        )
        found.append((target, name.group(1), wanted_flags, ret_m.group(1) if ret_m else None, params))
    return found


def find_class_files(descriptors):
    mapping = {}
    for desc in descriptors:
        rel = desc[1:-1] + ".class"
        for root in CLASS_DIRS:
            cand = root / rel
            if cand.is_file():
                mapping[desc] = cand
                break
    return mapping


def inspect_classes(class_files):
    if not class_files:
        return {}
    cmd = ["javap", "-p", "-s", *[str(p) for p in class_files.values()]]
    out = subprocess.check_output(cmd, text=True)
    by_desc = {}
    cur_desc = None
    cur_member = None
    for line in out.splitlines():
        cls_m = re.match(r"^(?:public |private |protected |abstract |final |static )*(?:class|interface|enum) ([\w.$]+)", line)
        if cls_m:
            cur_desc = "L" + cls_m.group(1).replace(".", "/") + ";"
            by_desc.setdefault(cur_desc, {"methods": {}, "members": set()})
            cur_member = None
            continue
        if cur_desc is None:
            continue
        desc_m = re.match(r"^\s+descriptor:\s*(\S+)\s*$", line)
        if desc_m and cur_member is not None:
            m_name, flags, is_method = cur_member
            by_desc[cur_desc]["members"].add(m_name)
            if is_method:
                by_desc[cur_desc]["methods"].setdefault(m_name, []).append((desc_m.group(1), flags))
            cur_member = None
            continue
        mem_m = re.match(r"^\s+(.*?)\s*([\w$<>]+)(\([^)]*\))?(?:\s+throws\s+.*)?;?\s*$", line)
        if mem_m and "{" not in line and "}" not in line:
            prefix = mem_m.group(1).split()
            flags = frozenset(tok for tok in prefix if tok in MODIFIERS)
            name = mem_m.group(2)
            # Constructors appear as full class name without separate return type
            is_method = mem_m.group(3) is not None
            if is_method and "." in name:
                name = "<init>"
            elif line.strip().startswith("static {}"):
                continue
            cur_member = (name, flags, is_method)
    return by_desc


def main() -> int:
    existing_dirs = [d for d in CLASS_DIRS if d.is_dir()]
    if not existing_dirs:
        print("ERROR: No compiled extension classes found under:", file=sys.stderr)
        for d in CLASS_DIRS:
            print(f"  {d}", file=sys.stderr)
        print("Run ./gradlew :extensions:shared:library:compileDebugJavaWithJavac first.", file=sys.stderr)
        return 2

    by_pkg, by_file = collect_constants()
    needed_classes = set()
    calls = []
    included = []
    fps = []
    lookups = {}
    toolkit_binds = []

    for kt, (pkg, consts, text) in sorted(by_file.items()):
        rel = kt.relative_to(REPO)
        vis = visible_constants(pkg, consts, text, by_pkg)

        for cls, m_name, params, ret in CALL_RE.findall(text):
            calls.append((rel, cls, m_name, f"({params}){ret}"))
            needed_classes.add(cls)

        for var, m_name, params, ret in VIA_CONST_RE.findall(text):
            cls = vis.get(var)
            if cls:
                calls.append((rel, cls, m_name, f"({params}){ret}"))
                needed_classes.add(cls)

        for cls in INCLUDED_RE.findall(text):
            included.append((rel, cls))
            needed_classes.add(cls)

        for fp in parse_fingerprints(text, vis):
            fps.append((rel, *fp))
            needed_classes.add(fp[0])

        for cls, names in extension_lookups(text, vis).items():
            needed_classes.add(cls)
            for n in names:
                lookups.setdefault((cls, n), []).append(rel)

        if kt.name == "BaseSpoofBuildInfoPatch.kt":
            spoof_cls = "Lapp/morphe/extension/shared/patches/DeviceSpoofHelper;"
            needed_classes.add(spoof_cls)
            for getter in MAP_VAL_RE.findall(text):
                calls.append((rel, spoof_cls, getter, "()Ljava/lang/String;"))

        for m in re.finditer(r"val\s+\w+\s*=\s*" + CLASS_DEF_RE + CLASS_ARG_RE, text):
            cls = resolve_cls(m.group(1), m.group(2), vis, {})
            if cls:
                # Track bind*(...) calls on patches that resolve a helper class variable
                for getter in BIND_CALL_RE.findall(text):
                    if kt.name == "ToolkitBindingsPatch.kt":
                        toolkit_binds.append((rel, "Lapp/morphe/extension/shared/patches/toolkit/ToolkitBindings;", getter))
                    elif kt.name == "GmsCoreBackup.kt":
                        toolkit_binds.append((rel, "Lapp/morphe/extension/shared/patches/backup/PhotosBackupHelper;", getter))

    class_files = find_class_files(sorted(needed_classes))
    inspected = inspect_classes(class_files)

    errors = []
    checks = 0

    for cls in sorted(needed_classes):
        checks += 1
        if cls not in inspected:
            errors.append(f"Missing extension class {cls}")

    for rel, cls, m_name, desc in calls:
        checks += 1
        info = inspected.get(cls)
        if not info:
            continue
        variants = info["methods"].get(m_name, [])
        if not any(d == desc for d, _ in variants):
            found = [d for d, _ in variants]
            errors.append(f"{rel}: missing method {cls}->{m_name}{desc} (found: {found})")

    for rel, cls in included:
        checks += 1
        info = inspected.get(cls)
        if not info:
            continue
        variants = info["methods"].get("isPatchIncluded", [])
        if not any(d == "()Z" and "static" in flags for d, flags in variants):
            errors.append(f"{rel}: missing static isPatchIncluded()Z on {cls}")

    for rel, cls, m_name, wanted_flags, ret_prefix, param_prefixes in fps:
        checks += 1
        info = inspected.get(cls)
        if not info:
            continue
        variants = info["methods"].get(m_name, [])
        if not variants:
            errors.append(f"{rel}: Fingerprint target {cls}->{m_name} not found")
            continue
        matched = False
        for d, flags in variants:
            if wanted_flags is not None and flags != wanted_flags:
                continue
            parsed = split_descriptor(d)
            if not parsed:
                continue
            actual_params, actual_ret = parsed
            if ret_prefix is not None and not actual_ret.startswith(ret_prefix):
                continue
            if param_prefixes is not None:
                if len(actual_params) != len(param_prefixes):
                    continue
                if not all(ap.startswith(pp) for ap, pp in zip(actual_params, param_prefixes)):
                    continue
            matched = True
            break
        if not matched:
            errors.append(
                f"{rel}: Fingerprint mismatch on {cls}->{m_name} "
                f"(wanted flags={wanted_flags}, ret={ret_prefix}, params={param_prefixes}; found={variants})"
            )

    for (cls, member), rels in sorted(lookups.items()):
        checks += 1
        info = inspected.get(cls)
        if info and member not in info["members"]:
            errors.append(f"{rels[0]}: member '{member}' not found on {cls}")

    for rel, cls, getter in toolkit_binds:
        checks += 1
        info = inspected.get(cls)
        if info and getter not in info["methods"]:
            errors.append(f"{rel}: ToolkitBindings missing bound getter '{getter}'")

    print(f"Checked {checks} patch-to-extension contract references across {len(inspected)} classes.")
    if errors:
        print(f"CONTRACT CHECK DETECTED {len(errors)} MISMATCH(ES):", file=sys.stderr)
        for err in errors:
            print(f"  - {err}", file=sys.stderr)
        return 1
    print("Passed patch-to-extension contract check.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
