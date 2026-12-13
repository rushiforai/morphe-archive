"""The places in the extension's code where an unwritten assumption lives, found by their shape (QA 1.1.0, Q6).

Each kind of place carries an assumption that the code doesn't state and the compiler doesn't check:
  static     a static field that is not a final constant: shared by every screen and thread of the process (C, D)
  view-ref   a static field holding a View, Activity, Context or Fragment without a WeakReference: it outlives its
             screen (D)
  thread     a thread, an executor or a Handler post: work that lands later, maybe after its screen is gone (B, C)
  network    a connection to a server: it may not answer, answer slowly, or answer too much (E); each is listed with
             whether it sets both timeouts and reads through a size limit
  json       JSON read from an answer or a file: it may be malformed, null or of another type (E, I)
  lookup     a resource looked up by name: another Twitch version may not have it (A, F)
  stored     a file of stored values: an older version may have written it (I)
assumptions.md judges each place; this tool finds them, so a new one shows up in the next run.

usage: python -I gates/sites.py <out.md>
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
SOURCE = ROOT / "extensions" / "extension" / "src" / "main" / "java"
STATIC = re.compile(r"^\s*(?:private |public |protected )?static (?!final [A-Z0-9_]+ ?=)(?!final (?:int|long|float|double|boolean|String|char|byte|short|Pattern)\b)(?!class |interface |enum |[\w<>\[\], ?]+\()([\w<>\[\], ?.]+) (\w+)\s*[=;]")
VIEW_REF = re.compile(r"\bstatic (?!final [A-Z0-9_]+ ?=)(?:volatile )?(?:final )?(?:\w+\.)*(View|ViewGroup|Activity|Context|Fragment|TextView|ImageView|FrameLayout|LinearLayout|RecyclerView|Window|Dialog)\s+\w+\s*[;=]")
THREAD = re.compile(r"new Thread\(|Executors\.|\.execute\(|\.submit\(|\.post\(|\.postDelayed\(|\.postAtTime\(|new Timer\(|\.schedule\(|runOnUiThread\(")
NETWORK = re.compile(r"openConnection\(")
JSON = re.compile(r"new JSON(?:Object|Array)\(")
LOOKUP = re.compile(r"getIdentifier\(")
STORED = re.compile(r"getSharedPreferences\(|openFileOutput\(|openFileInput\(|getFilesDir\(|getCacheDir\(")
FINDERS = {"view-ref": VIEW_REF, "thread": THREAD, "network": NETWORK, "json": JSON, "lookup": LOOKUP, "stored": STORED}


def network_note(lines, index):
    """Whether the connection opened at lines[index] sets both timeouts within 15 lines and reads its answer through a
    limit (a bounded read helper or a byte cap named near it)."""
    near = "\n".join(lines[index:index + 40])
    timeouts = "setConnectTimeout" in near and "setReadTimeout" in near
    limited = re.search(r"MAX_\w*BYTES|LIMIT\w*|\bmax\w*Bytes|readLimited|readAtMost|bounded|\bcap\b", near, re.I) is not None
    return f"timeouts {'yes' if timeouts else 'NO'}, size limit {'yes' if limited else 'not seen here'}"


def static_note(line):
    if "WeakReference" in line:
        return "weak reference"
    for word, note in (("volatile", "volatile"), ("Atomic", "atomic"), ("Concurrent", "concurrent collection"),
                       ("synchronized", "synchronized collection"), ("ThreadLocal", "per thread")):
        if word in line:
            return note
    return "plain"


def sites(source=SOURCE):
    """[(kind, "path:line", code, note)] of every place in [source]."""
    found = []
    for path in sorted(source.rglob("*.java")):
        lines = path.read_text(encoding="utf-8").splitlines()
        where = path.relative_to(ROOT).as_posix()
        for i, line in enumerate(lines):
            code = line.strip()
            if code.startswith(("//", "*", "/*")):
                continue
            if STATIC.match(line):
                found.append(("static", f"{where}:{i + 1}", code, static_note(line)))
            for kind, pattern in FINDERS.items():
                if pattern.search(line):
                    found.append((kind, f"{where}:{i + 1}", code, network_note(lines, i) if kind == "network" else ""))
    return found


def table(found):
    kinds = sorted({k for k, *_ in found})
    rows = ["| kind | places |", "|---|---|"] + [f"| {k} | {sum(1 for f in found if f[0] == k)} |" for k in kinds]
    for kind in kinds:
        rows += ["", f"## {kind}", "", "| place | code | note |", "|---|---|---|"]
        rows += [f"| {where} | `{code[:120].replace('|', '/')}` | {note} |" for k, where, code, note in found if k == kind]
    return "\n".join(rows) + "\n"


LEAKY_VIEW_REF = re.compile(
    r"\bstatic (?!final [A-Z0-9_]+ ?=)(?:volatile )?(?:final )?(?:\w+\.)*"
    r"(View|ViewGroup|Activity|Fragment|TextView|ImageView|FrameLayout|LinearLayout|RecyclerView|Window|Dialog)\s+\w+\s*[;=]"
)


def check_problems(source=SOURCE):
    """Static safety invariants enforced by SITES check:
    1. No static field holding a View/Activity/Fragment/Window/Dialog (non-Context leak).
    2. Every openConnection() sets both connect and read timeouts."""
    found = []
    for path in sorted(pathlib.Path(source).rglob("*.java")):
        lines = path.read_text(encoding="utf-8").splitlines()
        try:
            where = path.relative_to(ROOT).as_posix()
        except ValueError:
            where = path.name
        for i, line in enumerate(lines):
            code = line.strip()
            if code.startswith(("//", "*", "/*")):
                continue
            if LEAKY_VIEW_REF.search(line):
                found.append(f"{where}:{i + 1}: static view/activity reference ({code[:100]})")
            if NETWORK.search(line):
                note = network_note(lines, i)
                if "timeouts NO" in note:
                    found.append(f"{where}:{i + 1}: openConnection without both connect and read timeouts")
    return found


def main(argv):
    if len(argv) == 2 and argv[1] == "--check":
        if not list(SOURCE.rglob("*.java")):
            print("SITES: no Java sources found")
            return 2
        problems = check_problems(SOURCE)
        for p in problems:
            print(f"  SITES {p}")
        print(f"SITES: {'FAIL' if problems else 'PASS'} {len(problems)}")
        return 1 if problems else 0
    if len(argv) != 2:
        sys.exit(__doc__)
    found = sites()
    out = pathlib.Path(argv[1])
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(table(found), encoding="utf-8")
    print(table(found).split("\n\n")[0])
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
