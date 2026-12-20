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
import os
import pathlib
import re
import sys

GATES = pathlib.Path(__file__).resolve().parent
if str(GATES) not in sys.path:
    sys.path.insert(0, str(GATES))
import retry

ROOT = pathlib.Path(os.environ.get("VIOLATV_REPO") or GATES.parents[0])
SOURCE = ROOT / "extensions" / "extension" / "src" / "main" / "java"
STATIC = re.compile(r"^\s*(?:private |public |protected )?static (?!final [A-Z0-9_]+ ?=)(?!final (?:int|long|float|double|boolean|String|char|byte|short|Pattern)\b)(?!class |interface |enum |[\w<>\[\], ?]+\()([\w<>\[\], ?.]+) (\w+)\s*[=;]")
VIEW_REF = re.compile(r"\bstatic (?!final [A-Z0-9_]+ ?=)(?:volatile )?(?:final )?(?:\w+\.)*(View|ViewGroup|Activity|Context|Fragment|TextView|ImageView|FrameLayout|LinearLayout|RecyclerView|Window|Dialog)\s+\w+\s*[;=]")
LEAKY_VIEW_REF = re.compile(
    r"\bstatic (?!final [A-Z0-9_]+ ?=)(?:volatile )?(?:final )?(?:\w+\.)*"
    r"(View|ViewGroup|Activity|Fragment|TextView|ImageView|FrameLayout|LinearLayout|RecyclerView|Window|Dialog)\s+\w+\s*[;=]"
)
THREAD = re.compile(r"new Thread\(|Executors\.|\.execute\(|\.submit\(|\.post\(|\.postDelayed\(|\.postAtTime\(|new Timer\(|\.schedule\(|runOnUiThread\(")
OPEN_CONNECTION = re.compile(r"\.openConnection\s*\(")
TLS_SOCKET = re.compile(r"createSocket\(|new\s+SSLSocket\b|\(\s*SSLSocket\s*\)")
NETWORK = re.compile(f"{OPEN_CONNECTION.pattern}|{TLS_SOCKET.pattern}")
HTTPS_ENDPOINT_ID = re.compile(r'setEndpointIdentificationAlgorithm\(\s*"HTTPS"\s*\)')
SET_SSL_PARAMETERS = re.compile(r"\bsetSSLParameters\s*\(")
SIZE_LIMIT = re.compile(r"MAX_\w*BYTES|LIMIT\w*|\bmax\w*Bytes|readLimited|readAtMost|bounded|\bcap\b|\bMOST\b", re.I)
JSON = re.compile(r"new JSON(?:Object|Array)\(")
LOOKUP = re.compile(r"getIdentifier\(")
STORED = re.compile(r"getSharedPreferences\(|openFileOutput\(|openFileInput\(|getFilesDir\(|getCacheDir\(")
FINDERS = {"view-ref": VIEW_REF, "thread": THREAD, "network": NETWORK, "json": JSON, "lookup": LOOKUP, "stored": STORED}
CONTROL_KEYWORDS = frozenset({"if", "for", "while", "switch", "catch", "synchronized", "try", "else"})
METHOD_OPEN = re.compile(
    r"(?:\b([A-Za-z_]\w*)\s*\([^()]*(?:\([^()]*\)[^()]*)*\)\s*(?:throws\s+[A-Za-z_][\w.,\s]*)?|\b(static)\s*)\{"
)
ANON_NEW_PREFIX = re.compile(r"\bnew\s+[A-Za-z_][\w.]*(?:\s*<[^;{}()]*>)?\s*$")


def method_spans(blanked):
    """[(name, brace_start, brace_end)] for every method, constructor, or static initializer in blanked Java."""
    spans = []
    for match in METHOD_OPEN.finditer(blanked):
        name = match.group(1)
        if name is not None:
            if name in CONTROL_KEYWORDS:
                continue
            prefix = blanked[max(0, match.start() - 120):match.start()]
            if ANON_NEW_PREFIX.search(prefix):
                continue
        brace = match.end() - 1
        try:
            end = retry.closing(blanked, brace)
        except ValueError:
            continue
        spans.append((name or "", brace, end))
    return spans


def enclosing_method(spans, offset, kept, blanked):
    """(method_kept, method_blanked, callees_kept, callees_blanked) for the innermost method containing [offset]."""
    best = None
    for name, start, end in spans:
        if start <= offset <= end:
            if best is None or (end - start) < (best[2] - best[1]):
                best = (name, start, end)
    if best is None:
        return "", "", "", ""
    mk = kept[best[1]:best[2] + 1]
    mb = blanked[best[1]:best[2] + 1]
    extra_k = [mk]
    extra_b = [mb]
    for callee, s, e in spans:
        if callee and (s, e) != (best[1], best[2]) and re.search(rf"\b{re.escape(callee)}\s*\(", mb):
            extra_k.append(kept[s:e + 1])
            extra_b.append(blanked[s:e + 1])
    return mk, mb, "\n".join(extra_k), "\n".join(extra_b)


def evaluate_network(line_blanked, method_kept, method_blanked, conn_kept=None, conn_blanked=None):
    """Returns [(note, problem_or_None)] for network operations on [line_blanked] within the enclosing method."""
    results = []
    ck = method_kept if conn_kept is None else conn_kept
    cb = method_blanked if conn_blanked is None else conn_blanked
    if OPEN_CONNECTION.search(line_blanked):
        timeouts = "setConnectTimeout" in cb and "setReadTimeout" in cb
        limited = SIZE_LIMIT.search(ck) is not None
        note = f"timeouts {'yes' if timeouts else 'NO'}, size limit {'yes' if limited else 'not seen here'}"
        problem = None if timeouts else "openConnection without both connect and read timeouts"
        results.append((note, problem))
    if TLS_SOCKET.search(line_blanked):
        timeouts = "setSoTimeout" in method_blanked
        verified = (
            HTTPS_ENDPOINT_ID.search(method_kept) is not None
            and SET_SSL_PARAMETERS.search(method_blanked) is not None
        )
        note = f"timeouts {'yes' if timeouts else 'NO'}, hostname verification {'yes' if verified else 'NO'}"
        problem = (
            None
            if verified
            else 'SSLSocket/createSocket without setEndpointIdentificationAlgorithm("HTTPS") and setSSLParameters'
        )
        results.append((note, problem))
    return results


def static_note(line):
    if "WeakReference" in line:
        return "weak reference"
    for word, note in (("volatile", "volatile"), ("Atomic", "atomic"), ("Concurrent", "concurrent collection"),
                       ("synchronized", "synchronized collection"), ("ThreadLocal", "per thread")):
        if word in line:
            return note
    return "plain"


def _scan_java(source):
    """Yields (where, line_no, raw_code, line_kept, line_blanked, mk, mb, ck, cb) for active code lines."""
    for path in sorted(pathlib.Path(source).rglob("*.java")):
        text = path.read_text(encoding="utf-8")
        kept, blanked = retry.strip(text)
        raw_lines = text.splitlines(keepends=True)
        kept_lines = kept.splitlines()
        blanked_lines = blanked.splitlines()
        spans = method_spans(blanked)
        try:
            where = path.relative_to(ROOT).as_posix()
        except ValueError:
            where = path.name
        offset = 0
        for i, raw in enumerate(raw_lines):
            line_kept = kept_lines[i] if i < len(kept_lines) else ""
            line_blanked = blanked_lines[i] if i < len(blanked_lines) else ""
            stripped_blanked = line_blanked.strip()
            if stripped_blanked and not stripped_blanked.startswith("import "):
                probe = offset + max(0, len(raw.rstrip("\r\n")) - 1)
                mk, mb, ck, cb = enclosing_method(spans, probe, kept, blanked)
                yield where, i + 1, raw.strip(), line_kept, line_blanked, mk, mb, ck, cb
            offset += len(raw)


def sites(source=SOURCE):
    """[(kind, "path:line", code, note)] of every place in [source]."""
    found = []
    for where, line_no, code, line_kept, line_blanked, mk, mb, ck, cb in _scan_java(source):
        place = f"{where}:{line_no}"
        if STATIC.match(line_kept):
            found.append(("static", place, code, static_note(line_kept)))
        for kind, pattern in FINDERS.items():
            target = line_kept if kind == "json" else line_blanked
            if pattern.search(target):
                if kind == "network":
                    notes = [note for note, _ in evaluate_network(line_blanked, mk, mb, ck, cb)]
                    found.append((kind, place, code, "; ".join(notes)))
                else:
                    found.append((kind, place, code, ""))
    return found


def table(found):
    kinds = sorted({k for k, *_ in found})
    rows = ["| kind | places |", "|---|---|"] + [f"| {k} | {sum(1 for f in found if f[0] == k)} |" for k in kinds]
    for kind in kinds:
        rows += ["", f"## {kind}", "", "| place | code | note |", "|---|---|---|"]
        rows += [f"| {where} | `{code[:120].replace('|', '/')}` | {note} |" for k, where, code, note in found if k == kind]
    return "\n".join(rows) + "\n"


def check_problems(source=SOURCE):
    """Static safety invariants enforced by SITES check:
    1. No static field holding a View/Activity/Fragment/Window/Dialog (non-Context leak).
    2. Every openConnection() sets both connect and read timeouts in its enclosing method (or direct helper).
    3. Every SSLSocket/createSocket configures HTTPS endpoint identification and setSSLParameters in its method."""
    found = []
    for where, line_no, code, line, line_blanked, mk, mb, ck, cb in _scan_java(source):
        if line:
            if LEAKY_VIEW_REF.search(line):
                found.append(f"{where}:{line_no}: static view/activity reference ({code[:100]})")
        for _, problem in evaluate_network(line_blanked, mk, mb, ck, cb):
            if problem is not None:
                found.append(f"{where}:{line_no}: {problem}")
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
