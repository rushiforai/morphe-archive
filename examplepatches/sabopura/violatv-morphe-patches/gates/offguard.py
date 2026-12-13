"""Gate OFFGUARD: static mechanical check that every Twitch hook entry and every AppStart screen-watcher
checks ViolaTV's settings (so turning a switch off cannot silently keep modifying Twitch or making requests).

Walks the Java call graph from:
  1. Every ViolaTV method Twitch calls (entries.txt from G4 entryContract), and
  2. Every AppStart.STARTERS entry (AppStart.java).
Each entry must reach a Settings.* guard (enabled/paused/checked/choice/list) or NamedViews, either directly
or through helper methods/method references in the extension sources, unless listed in ALLOWED_UNCONDITIONAL
with a documented reason. Fails on any unguarded entry or stale allowlist item; exits 2 on empty input.

usage: python -I gates/offguard.py <entries.txt> <extension-sources-dir>
"""
import pathlib
import re
import sys

GATES = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(GATES))
import retry  # noqa: E402

# Hook entries that intentionally wrap Twitch's own call without modifying behavior while off (only setting
# a thread-local / private flag that a companion Settings-guarded hook reads).
ALLOWED_UNCONDITIONAL = {
    "Lio/github/sabopura/violatv/chat/KeepKeyboard;->sent(Ljava/lang/Object;Z)V":
        "only brackets Twitch's reset() with a boolean read by KeepKeyboard.hide(), which checks Settings.enabled",
}

METHOD_DECL = re.compile(r"\b([A-Za-z_]\w*)\s*\([^;{}]*\)\s*(?:throws\s+[\w.,\s]+)?\{")
SKIP_NAMES = frozenset({"if", "for", "while", "switch", "catch", "synchronized", "try", "else"})
DIRECT_GUARD = re.compile(r"\bSettings\.(enabled|paused|checked|choice|list)\s*\(|\bNamedViews\b")
LOCAL_CALL = re.compile(r"(?<![.\w])([A-Za-z_]\w*)\s*\(")
QUALIFIED_CALL = re.compile(r"\b([A-Z][A-Za-z0-9_]*)\s*(?:\.|::)\s*([A-Za-z_]\w*)")
NEW_OBJ = re.compile(r"\bnew\s+([A-Z][A-Za-z0-9_]*)\s*\(")
CALLBACK_METHODS = ("look", "run", "onActivityCreated", "onActivityResumed", "onActivityStarted", "onGlobalLayout")
STARTER_REF = re.compile(r"\b([A-Z][A-Za-z0-9_]*)::start\b")


def extract_methods(source):
    """{method_name: [blanked_body, ...]} from one Java source file (comments and string literals blanked)."""
    _, blanked = retry.strip(source)
    methods, n = {}, len(blanked)
    for match in METHOD_DECL.finditer(blanked):
        name = match.group(1)
        if name in SKIP_NAMES:
            continue
        brace = match.end() - 1
        depth, j = 1, brace + 1
        while j < n and depth > 0:
            if blanked[j] == "{":
                depth += 1
            elif blanked[j] == "}":
                depth -= 1
            j += 1
        methods.setdefault(name, []).append(blanked[brace:j])
    return methods


def load_index(sources_dir):
    """(class_methods, class_by_simple) indexed from all .java files under [sources_dir]."""
    root = pathlib.Path(sources_dir)
    class_methods, class_by_simple = {}, {}
    for path in sorted(root.rglob("*.java")):
        rel = path.relative_to(root).with_suffix("").as_posix()
        desc = f"L{rel};"
        class_methods[desc] = extract_methods(path.read_text(encoding="utf-8"))
        class_by_simple.setdefault(path.stem, []).append(desc)
    return class_methods, class_by_simple


def reaches_guard(desc, method_name, class_methods, class_by_simple, seen=None):
    """True when [desc]->[method_name] reaches a Settings.* or NamedViews guard along its Java call graph."""
    if seen is None:
        seen = set()
    key = (desc, method_name)
    if key in seen:
        return False
    seen.add(key)
    for body in class_methods.get(desc, {}).get(method_name, ()):
        if DIRECT_GUARD.search(body):
            return True
        for call in LOCAL_CALL.findall(body):
            if call in class_methods.get(desc, {}) and reaches_guard(desc, call, class_methods, class_by_simple, seen):
                return True
        for owner, call in QUALIFIED_CALL.findall(body):
            if owner == "Settings" and call in ("enabled", "paused", "checked", "choice", "list"):
                return True
            for target_desc in class_by_simple.get(owner, ()):
                if reaches_guard(target_desc, call, class_methods, class_by_simple, seen):
                    return True
        for ctor in NEW_OBJ.findall(body):
            # Inner callback classes (e.g. ScreenWatch.Look) live inside the same source file.
            for cb in CALLBACK_METHODS:
                if cb in class_methods.get(desc, {}) and reaches_guard(desc, cb, class_methods, class_by_simple, seen):
                    return True
            for target_desc in class_by_simple.get(ctor, ()):
                for cb in CALLBACK_METHODS:
                    if cb in class_methods.get(target_desc, {}) and reaches_guard(target_desc, cb, class_methods, class_by_simple, seen):
                        return True
    return False


def app_starters(sources_dir, class_by_simple):
    """[(desc, 'start')] for every starter listed in AppStart.java."""
    found = []
    for path in pathlib.Path(sources_dir).rglob("AppStart.java"):
        _, blanked = retry.strip(path.read_text(encoding="utf-8"))
        for simple in STARTER_REF.findall(blanked):
            for desc in class_by_simple.get(simple, ()):
                found.append((desc, "start"))
    return found


def check(entries, sources_dir, allowed=ALLOWED_UNCONDITIONAL):
    """Returns list of problem strings (unguarded hook entries, unguarded AppStart starters, stale allowlist)."""
    class_methods, class_by_simple = load_index(sources_dir)
    problems = []
    entry_set = set(entries)
    for entry in sorted(entries):
        if entry in allowed:
            continue
        cls, _, rest = entry.partition("->")
        method = rest.split("(", 1)[0]
        if cls not in class_methods:
            problems.append(f"{entry}: source class not found under {sources_dir}")
        elif not reaches_guard(cls, method, class_methods, class_by_simple):
            problems.append(f"{entry}: reaches no Settings.* guard")
    for allowed_entry in sorted(allowed):
        if allowed_entry not in entry_set:
            problems.append(f"stale allowlist entry (no longer in entries.txt): {allowed_entry}")
    for desc, method in app_starters(sources_dir, class_by_simple):
        if not reaches_guard(desc, method, class_methods, class_by_simple):
            problems.append(f"{desc}->{method}(Application)V: AppStart starter reaches no Settings.* guard")
    return problems


def main(argv):
    if len(argv) != 3:
        print(__doc__)
        return 2
    entries_path, sources_dir = pathlib.Path(argv[1]), pathlib.Path(argv[2])
    if not entries_path.is_file() or not sources_dir.is_dir():
        print(f"OFFGUARD: missing input ({entries_path}, {sources_dir})")
        return 2
    entries = [line.strip() for line in entries_path.read_text(encoding="utf-8").splitlines() if line.strip()]
    java_files = list(sources_dir.rglob("*.java"))
    if not entries or not java_files:
        print(f"OFFGUARD: nothing to check ({len(entries)} entries, {len(java_files)} Java files)")
        return 2
    problems = check(entries, sources_dir)
    for p in problems:
        print(f"  OFFGUARD {p}")
    print(f"OFFGUARD: {len(entries)} entries checked -> {'FAIL' if problems else 'PASS'} {len(problems)}")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
