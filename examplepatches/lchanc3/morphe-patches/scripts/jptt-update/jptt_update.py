#!/usr/bin/env python3
"""Move the JPTT patches to a new JPTT release.

Does the mechanical half of the job and prints only what needs a decision:

    all <file>                 everything below, for a freshly downloaded release
    extract <file>             .apks / .xapk / .apk -> JPTT_<version>.apk in the repo root
    decode <version>           apktool -> .work/smali<digits> (smali only, no resources)
    diff <old> <new>           what changed in the app's own code, and whether
                               its libraries are obfuscated
    verify <version>           build the bundle, apply it, summarise what broke
    disasm <version> <class> [<method> ...] [--orig]
                               smali of a class (or some of its methods) as patched
                               by the last verify, or as shipped with --orig
    map <old> <new> [<filter>] what each library class and member the app uses is
                               called in <new>, found by lining up the app's own
                               code in both; the whole table goes to .work/

APKs and everything decoded stay out of the repository (.work/ and *.apk are
ignored). Needs Java, apktool (.work/tools/apktool*.jar or $APKTOOL_JAR) and,
for extract, aapt2 from the Android SDK named in local.properties.
"""

from __future__ import annotations

import argparse
import collections
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
WORK = ROOT / ".work"
VERIFY_DIR = ROOT / "patches" / "build" / "verify"
VERIFY_STAMP = VERIFY_DIR / "apk-version.txt"
PACKAGE = "com.joshua.jptt"
APP_PREFIX = "com/joshua/jptt/"
EXTENSION_PREFIX = "Lapp/lchanc3/extension/"

# Members and classes the compiler makes up, whose names say nothing about the
# app and change whenever R8 is configured differently.
SYNTHETIC_MEMBER = re.compile(r"lambda\$|\$\$Nest\$|^access\$|\$r8\$|^-\$\$")
SYNTHETIC_CLASS = re.compile(r"\$\$ExternalSynthetic|\$\$Lambda|-IA$|-CC$")
# What R8 renames things to: a, B, ab, tj4, zz4 ... A real name that short is
# rare enough to give up for not having 400 accessors listed as changes.
OBFUSCATED_NAME = re.compile(r"^(?:[a-zA-Z]{1,2}\d{0,2}|[a-z]{3}\d{1,2})$")


def main() -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")

    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest="command", required=True)

    command = commands.add_parser("all")
    command.add_argument("file")
    command = commands.add_parser("extract")
    command.add_argument("file")
    command = commands.add_parser("decode")
    command.add_argument("version")
    command.add_argument("--force", action="store_true")
    command = commands.add_parser("diff")
    command.add_argument("old")
    command.add_argument("new")
    command = commands.add_parser("verify")
    command.add_argument("version")
    command.add_argument("--full", action="store_true", help="print the whole Gradle output")
    command = commands.add_parser("disasm")
    command.add_argument("version")
    command.add_argument("cls")
    command.add_argument("methods", nargs="*")
    command.add_argument("--orig", action="store_true", help="the class as JPTT ships it")
    command = commands.add_parser("map")
    command.add_argument("old")
    command.add_argument("new")
    command.add_argument("filter", nargs="?", help="only entries containing this, e.g. facebook")

    args = parser.parse_args()
    try:
        if args.command == "all":
            return run_all(Path(args.file))
        if args.command == "extract":
            extract(Path(args.file))
        elif args.command == "decode":
            decode(args.version, force=args.force)
        elif args.command == "diff":
            diff(args.old, args.new)
        elif args.command == "verify":
            return verify(args.version, full=args.full)
        elif args.command == "disasm":
            disasm(args.version, args.cls, args.methods, original=args.orig)
        elif args.command == "map":
            name_map(args.old, args.new, args.filter)
        return 0
    except Failure as failure:
        print(f"error: {failure}", file=sys.stderr)
        return 1


class Failure(Exception):
    pass


# ---------------------------------------------------------------- all


def run_all(file: Path) -> int:
    version = extract(file)
    previous = previous_version(version)
    decode(version)
    if previous:
        decode(previous)
        print()
        diff(previous, version)
        name_map(previous, version, None)
    else:
        print("\n(no older JPTT_<version>.apk in the repo root to compare with)")
    print()
    return verify(version)


def previous_version(version: str) -> str | None:
    older = [v for v in local_versions() if version_key(v) < version_key(version)]
    return max(older, key=version_key) if older else None


def local_versions() -> list[str]:
    found = []
    for path in ROOT.glob("JPTT_*.apk"):
        match = re.fullmatch(r"JPTT_(\d+(?:\.\d+)*)\.apk", path.name)
        if match:
            found.append(match.group(1))
    return found


def version_key(version: str) -> tuple[int, ...]:
    return tuple(int(part) for part in version.split("."))


# ---------------------------------------------------------------- extract


def extract(file: Path) -> str:
    """Puts the base.apk of a download in the repo root as JPTT_<version>.apk."""
    if not file.is_file():
        raise Failure(f"{file} does not exist")

    WORK.mkdir(exist_ok=True)
    staged = WORK / "extract-base.apk"
    with zipfile.ZipFile(file) as archive:
        names = set(archive.namelist())
        if "AndroidManifest.xml" in names:
            shutil.copyfile(file, staged)
        else:
            # .apks (SAI, bundletool) call it base.apk; APKPure's .xapk names it
            # after the package. Either way the other splits are only native
            # libraries, densities and languages, which no patch touches.
            member = next((n for n in ("base.apk", f"{PACKAGE}.apk") if n in names), None)
            if member is None:
                raise Failure(f"no base.apk or {PACKAGE}.apk in {file.name}")
            with archive.open(member) as source, open(staged, "wb") as target:
                shutil.copyfileobj(source, target)

    package, version = badging(staged)
    if package != PACKAGE:
        staged.unlink()
        raise Failure(f"{file.name} is {package}, not {PACKAGE}")

    target = ROOT / f"JPTT_{version}.apk"
    staged.replace(target)
    print(f"extracted: {target.name}  {package} {version}  sha256 {sha256(target)}")
    return version


def badging(apk: Path) -> tuple[str, str]:
    output = run([str(aapt2()), "dump", "badging", str(apk)], capture=True)
    match = re.search(r"package: name='([^']+)'.*?versionName='([^']+)'", output)
    if not match:
        raise Failure(f"aapt2 could not read the package of {apk.name}")
    return match.group(1), match.group(2)


def aapt2() -> Path:
    sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    properties = ROOT / "local.properties"
    if not sdk and properties.is_file():
        for line in properties.read_text(encoding="utf-8").splitlines():
            if line.startswith("sdk.dir="):
                sdk = line.split("=", 1)[1].replace("\\:", ":").replace("\\\\", "\\")
    if not sdk:
        raise Failure("no Android SDK: set sdk.dir in local.properties or $ANDROID_HOME")
    candidates = sorted(
        Path(sdk, "build-tools").glob("*/aapt2*"),
        key=lambda p: version_key(p.parent.name) if re.fullmatch(r"[\d.]+", p.parent.name) else (0,),
    )
    if not candidates:
        raise Failure(f"no aapt2 under {sdk}/build-tools")
    return candidates[-1]


# ---------------------------------------------------------------- decode


def smali_dir(version: str) -> Path:
    return WORK / f"smali{version.replace('.', '')}"


def decode(version: str, force: bool = False) -> Path:
    apk = apk_path(version)
    out = smali_dir(version)
    if (out / "apktool.yml").is_file() and not force:
        print(f"decoded:   {out.relative_to(ROOT)} (already there)")
        return out
    # -r: resources stay binary, which is much faster and all a patch needs.
    run(["java", "-jar", str(apktool()), "d", "-f", "-r", "-o", str(out), str(apk)], capture=True)
    print(f"decoded:   {out.relative_to(ROOT)}")
    return out


def apk_path(version: str) -> Path:
    apk = ROOT / f"JPTT_{version}.apk"
    if not apk.is_file():
        raise Failure(f"{apk.name} is not in the repo root; run extract first")
    return apk


def apktool() -> Path:
    if os.environ.get("APKTOOL_JAR"):
        return Path(os.environ["APKTOOL_JAR"])
    jars = sorted((WORK / "tools").glob("apktool*.jar"))
    if not jars:
        raise Failure("no apktool: put apktool_<version>.jar in .work/tools/ or set $APKTOOL_JAR")
    return jars[-1]


# ---------------------------------------------------------------- diff


class Snapshot:
    """What diff compares, read straight from the smali files."""

    def __init__(self, root: Path):
        self.app_classes: set[str] = set()
        self.members: dict[str, set[str]] = collections.defaultdict(set)
        self.strings: set[str] = set()
        self.library_classes = 0
        self.obfuscated_library_classes = 0

        for path in root.glob("smali*/**/*.smali"):
            relative = path.relative_to(root).as_posix().split("/", 1)[1][: -len(".smali")]
            simple = relative.rsplit("/", 1)[-1].split("$")[-1]
            if not relative.startswith(APP_PREFIX):
                self.library_classes += 1
                if OBFUSCATED_NAME.match(simple) or "/" not in relative:
                    self.obfuscated_library_classes += 1
                continue
            if SYNTHETIC_CLASS.search(relative):
                continue
            self.app_classes.add(relative)
            for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
                stripped = line.strip()
                if stripped.startswith((".method ", ".field ")):
                    name = member_name(stripped)
                    if name and not SYNTHETIC_MEMBER.search(name):
                        self.members[relative].add(name)
                elif stripped.startswith("const-string"):
                    quote = stripped.find('"')
                    if quote >= 0:
                        self.strings.add(stripped[quote:])


def member_name(declaration: str) -> str | None:
    # A field may carry its initial value: .field static final X:I = 0x13b
    words = declaration.split(" = ", 1)[0].split()
    if not words:
        return None
    last = words[-1]
    if declaration.startswith(".method "):
        return last.split("(", 1)[0]
    return last.split(":", 1)[0]


def unescape(smali_string: str) -> str:
    try:
        return json.loads(smali_string.replace("\\'", "'"))
    except ValueError:
        return smali_string


def diff(old: str, new: str) -> None:
    before = Snapshot(decode_quietly(old))
    after = Snapshot(decode_quietly(new))

    print(f"== JPTT {old} -> {new}")

    changelog = [unescape(s) for s in after.strings - before.strings if unescape(s).startswith(f"v{new}")]
    for entry in changelog:
        print("in-app changelog:")
        for line in entry.splitlines():
            print(f"  {line}")

    def share(snapshot: Snapshot) -> str:
        if not snapshot.library_classes:
            return "0%"
        return f"{100 * snapshot.obfuscated_library_classes / snapshot.library_classes:.0f}%"

    print(f"library classes with R8-style names: {share(before)} -> {share(after)}"
          f"  ({before.obfuscated_library_classes}/{before.library_classes} -> "
          f"{after.obfuscated_library_classes}/{after.library_classes})")

    added = sorted(after.app_classes - before.app_classes)
    removed = sorted(before.app_classes - after.app_classes)
    obfuscated_added = [c for c in added if OBFUSCATED_NAME.match(c.rsplit("/", 1)[-1].split("$")[-1])]
    print_list("app classes added", [c for c in added if c not in obfuscated_added])
    print_list("app classes removed", removed)
    if obfuscated_added:
        print(f"app classes added with R8 names: {len(obfuscated_added)} (merged lambdas and the like)")

    renamed_away = 0
    member_changes = []
    for cls in sorted(before.app_classes & after.app_classes):
        gone = before.members[cls] - after.members[cls]
        new_names = after.members[cls] - before.members[cls]
        short_new = {n for n in new_names if OBFUSCATED_NAME.match(n)}
        renamed_away += len(short_new)
        new_names -= short_new
        if gone or new_names:
            member_changes.append(
                f"{cls.removeprefix(APP_PREFIX)}: "
                + " ".join([f"+{n}" for n in sorted(new_names)] + [f"-{n}" for n in sorted(gone)])
            )
    print_list("app members changed", member_changes)
    if renamed_away:
        print(f"app members added with R8 names: {renamed_away} (synthetic accessors and the like)")

    print_list("app strings added", [unescape(s) for s in sorted(after.strings - before.strings)
                                     if unescape(s) not in changelog], limit=30)
    print_list("app strings removed", [unescape(s) for s in sorted(before.strings - after.strings)
                                       if not unescape(s).startswith(f"v{old}")], limit=30)


def decode_quietly(version: str) -> Path:
    out = smali_dir(version)
    return out if (out / "apktool.yml").is_file() else decode(version)


def print_list(title: str, items: list[str], limit: int = 40) -> None:
    if not items:
        print(f"{title}: none")
        return
    print(f"{title}: {len(items)}")
    for item in items[:limit]:
        print(f"  {item!r}" if "\n" in item or item != item.strip() else f"  {item}")
    if len(items) > limit:
        print(f"  ... {len(items) - limit} more")


# ---------------------------------------------------------------- verify

KEEP = re.compile(
    r"^(bundle|apk|app|note):|^  (ok|FAILED|skip) |call\(s\) to a method|problem\(s\) the Android"
    r"|^  L|patch\(es\) failed|^all patches applied|^e: |error:|BUILD (FAILED|SUCCESSFUL)"
)
FINGERPRINT_FAILURE = re.compile(
    r"app\.morphe\.patcher\.patch\.PatchException: Failed to match the fingerprint: "
    r"app\.lchanc3\.patches\.\w+\.([\w.$]+?)(?:Kt\$\w+\$\d+)?@[0-9a-f]+"
)
UNRESOLVED = re.compile(r"^  L(?P<caller>[^;]+);->(?P<method>[^(]+)\(\) calls L(?P<callee>[^;]+);->(?P<target>.+)$")


def verify(version: str, full: bool = False) -> int:
    apk = apk_path(version)
    gradlew = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    result = subprocess.run(
        [str(gradlew), "verifyAgainstApk", f"-Papk={apk.name}"],
        cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace",
    )
    output = (result.stdout + result.stderr).splitlines()
    VERIFY_DIR.mkdir(parents=True, exist_ok=True)
    VERIFY_STAMP.write_text(version, encoding="utf-8")

    if full:
        print("\n".join(output))
        return result.returncode

    unresolved: dict[str, collections.Counter] = collections.defaultdict(collections.Counter)
    for line in output:
        match = UNRESOLVED.match(line)
        if match:
            caller = match["caller"].removeprefix(EXTENSION_PREFIX[1:]).split("$")[0]
            unresolved[caller][match["callee"].split("$")[0]] += 1
            continue
        if KEEP.search(line) and not line.startswith("  ok "):
            print(FINGERPRINT_FAILURE.sub(r"no match for \1", line))

    ok = sum(1 for line in output if line.startswith("  ok "))
    print(f"({ok} patch(es) ok)")
    if unresolved:
        print("unresolved calls by extension class:")
        for caller, callees in sorted(unresolved.items()):
            listed = ", ".join(f"{callee.rsplit('/', 1)[-1]}×{n}" for callee, n in callees.most_common())
            print(f"  {caller.rsplit('/', 1)[-1]}: {listed}")
    if result.returncode != 0 and not any(KEEP.search(line) for line in output):
        print("\n".join(output[-40:]))
    return result.returncode


# ---------------------------------------------------------------- map

# Instructions that name a class or member, which is what is lined up.
REFERENCING = re.compile(
    r"^(invoke-[\w/-]+|[is](?:get|put)[\w-]*|new-instance|check-cast|const-class|instance-of"
    r"|new-array|filled-new-array[\w/-]*)\s"
)
TYPE = re.compile(r"\[*(?:L[^;]+;|[ZBSCIJFDV])")
PLATFORM = ("Ljava/", "Ljavax/", "Landroid/", "Ldalvik/", "Lorg/json/", "Lorg/xml/", "Lorg/w3c/")
APP_TYPE = "L" + APP_PREFIX


def name_map(old: str, new: str, filter_text: str | None) -> None:
    """Pairs up what the app's own code references in two releases.

    JPTT's own classes and members keep their names, and most of their code
    stays the same from one release to the next, so the n-th call in a method
    of 3.9.6 is usually the n-th call of the same method in 3.9.8. Where the
    library it calls has been renamed, the pair says what it is called now. A
    member the app only overrides keeps its name (R8 cannot rename what kept
    code overrides); one it only calls gets a new one.
    """
    import difflib

    before = method_bodies(decode_quietly(old))
    after = method_bodies(decode_quietly(new))

    classes: dict[str, collections.Counter] = collections.defaultdict(collections.Counter)
    members: dict[str, collections.Counter] = collections.defaultdict(collections.Counter)
    lined_up = 0

    for key in before.keys() & after.keys():
        a, b = before[key], after[key]
        matcher = difflib.SequenceMatcher(None, [op for op, _ in a], [op for op, _ in b], autojunk=False)
        for block in matcher.get_matching_blocks():
            for offset in range(block.size):
                pair_references(a[block.a + offset][1], b[block.b + offset][1], classes, members)
        lined_up += 1

    def library(name: str) -> bool:
        return not name.startswith(PLATFORM) and not name.startswith(APP_TYPE)

    lines = []
    conflicts = 0
    for title, table in (("class", classes), ("member", members)):
        for source in sorted(table):
            if not library(source):
                continue
            counts = table[source]
            target, seen = counts.most_common(1)[0]
            flag = ""
            if len(counts) > 1:
                conflicts += 1
                flag = "   ?? also " + ", ".join(f"{t} ×{n}" for t, n in counts.most_common()[1:])
            if target != source or flag:
                lines.append(f"{title}  {source}  ->  {target}  ×{seen}{flag}")

    out = WORK / f"map-{old}-{new}.txt"
    out.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"{lined_up} app method(s) lined up; {len(lines)} renamed library name(s), "
          f"{conflicts} with more than one candidate (marked ??); table in {out.relative_to(ROOT)}")
    if filter_text:
        for line in lines:
            if filter_text in line:
                print(line)


def method_bodies(root: Path) -> dict[tuple[str, str, int], list[tuple[str, str]]]:
    """The referencing instructions of each method of the app's own classes.

    Keyed by class, name and parameter count: the types in a signature are
    renamed along with everything else, the rest is not.
    """
    bodies: dict[tuple[str, str, int], list[tuple[str, str]]] = {}
    for path in root.glob(f"smali*/{APP_PREFIX}**/*.smali"):
        relative = path.relative_to(root).as_posix().split("/", 1)[1][: -len(".smali")]
        if SYNTHETIC_CLASS.search(relative):
            continue
        current: tuple[str, str, int] | None = None
        body: list[tuple[str, str]] = []
        for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
            stripped = line.strip()
            if stripped.startswith(".method "):
                declaration = stripped.split()[-1]
                name = declaration.split("(", 1)[0]
                parameters = declaration[declaration.index("(") + 1: declaration.index(")")]
                current = (relative, name, len(TYPE.findall(parameters)))
                body = []
            elif stripped.startswith(".end method") and current:
                if SYNTHETIC_MEMBER.search(current[1]) is None and not OBFUSCATED_NAME.match(current[1]):
                    bodies[current] = body
                current = None
            elif current and REFERENCING.match(stripped):
                opcode = stripped.split()[0]
                body.append((opcode, stripped.rsplit(", ", 1)[-1]))
    return bodies


def pair_references(a: str, b: str, classes, members) -> None:
    if "->" in a and "->" in b:
        owner_a, member_a = a.split("->", 1)
        owner_b, member_b = b.split("->", 1)
        classes[owner_a][owner_b] += 1
        types_a, types_b = TYPE.findall(member_a.split(":", 1)[-1] if ":" in member_a else member_a[member_a.find("("):]), \
            TYPE.findall(member_b.split(":", 1)[-1] if ":" in member_b else member_b[member_b.find("("):])
        if len(types_a) == len(types_b):
            for type_a, type_b in zip(types_a, types_b):
                if type_a.lstrip("[").startswith("L"):
                    classes[type_a.lstrip("[")][type_b.lstrip("[")] += 1
        members[a][b] += 1
    elif a.startswith(("L", "[")) and b.startswith(("L", "[")):
        classes[a.lstrip("[")][b.lstrip("[")] += 1


# ---------------------------------------------------------------- disasm


def disasm(version: str, cls: str, methods: list[str], original: bool = False) -> None:
    if original:
        root = decode_quietly(version)
    else:
        root = patched_smali(version)

    relative = cls.strip()
    if relative.startswith("L") and relative.endswith(";"):
        relative = relative[1:-1]
    relative = relative.replace(".", "/") if "/" not in relative else relative
    files = list(root.glob(f"smali*/{relative}.smali"))
    if not files:
        raise Failure(f"{relative} is not in {root.relative_to(ROOT)}")

    lines = [l for l in files[0].read_text(encoding="utf-8").splitlines()
             if l.strip() and not l.strip().startswith(".line")]
    if not methods:
        print("\n".join(lines))
        return
    printing = False
    for line in lines:
        if line.startswith(".method "):
            printing = member_name(line) in methods
        if printing:
            print(line)
        if line.startswith(".end method"):
            printing = False


def patched_smali(version: str) -> Path:
    stamp = VERIFY_STAMP.read_text(encoding="utf-8").strip() if VERIFY_STAMP.is_file() else None
    if stamp != version:
        raise Failure(f"the last verify was for {stamp or 'nothing'}; run verify {version} first")

    out = WORK / f"patched{version.replace('.', '')}"
    dexes = sorted(VERIFY_DIR.glob("classes*.dex"))
    newest = max(p.stat().st_mtime for p in dexes)
    if (out / "apktool.yml").is_file() and (out / "apktool.yml").stat().st_mtime > newest:
        return out

    # apktool reads APKs, not bare dex: swap the patched dex into the original.
    repacked = WORK / f"patched{version.replace('.', '')}.apk"
    with zipfile.ZipFile(apk_path(version)) as source, \
            zipfile.ZipFile(repacked, "w", zipfile.ZIP_DEFLATED) as target:
        for info in source.infolist():
            if re.fullmatch(r"classes\d*\.dex", info.filename):
                continue
            target.writestr(info, source.read(info.filename))
        for dex in dexes:
            target.write(dex, dex.name)
    run(["java", "-jar", str(apktool()), "d", "-f", "-r", "-o", str(out), str(repacked)], capture=True)
    repacked.unlink()
    return out


# ---------------------------------------------------------------- helpers


def run(command: list[str], capture: bool = False) -> str:
    result = subprocess.run(command, cwd=ROOT, capture_output=True, text=True,
                            encoding="utf-8", errors="replace")
    if result.returncode != 0:
        raise Failure(f"{Path(command[0]).name} failed:\n{result.stdout}{result.stderr}")
    return result.stdout if capture else ""


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with open(path, "rb") as stream:
        for chunk in iter(lambda: stream.read(1 << 20), b""):
            digest.update(chunk)
    return digest.hexdigest()


if __name__ == "__main__":
    sys.exit(main())
