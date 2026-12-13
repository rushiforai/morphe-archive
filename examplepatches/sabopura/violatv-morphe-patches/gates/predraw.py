"""Finds a listener before each frame (ViewTreeObserver.OnPreDrawListener) that may skip the frame.

An OnPreDrawListener that returns false cancels the whole window's frame. The video's SurfaceView draws on by itself,
so for that frame the picture moves on while the rest of the window stays a frame behind: over the player that shows
as a dark band for a moment (2026-12-01, Q12-band). Each such listener in the extension returns true, and does what it
changes before the frame (a change that needs a new layout shows on the next frame).

This reads the extension's sources and reports each listener whose body may return anything but `true`: a method
`boolean onPreDraw()` (a class or an anonymous class), a lambda or a method reference typed as the listener or passed to
`addOnPreDrawListener`. For a method reference it reads the method of that name in the same file. Comments and the text
of string literals are left out. It reads text, not the program: a `return` of another lambda written inside the
listener's body counts as the listener's (write such code in a method of its own).

usage: predraw.py <java source root>
"""
import pathlib
import re
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from retry import closing, strip  # noqa: E402

# A lambda or method reference typed as the listener (a field or a variable), or handed to addOnPreDrawListener.
TYPED = re.compile(r'OnPreDrawListener\s+\w+\s*=\s*')
ADDED = re.compile(r'addOnPreDrawListener\s*\(\s*')
METHOD = re.compile(r'\bboolean\s+onPreDraw\s*\(\s*\)\s*\{')
REFERENCE = re.compile(r'(?:\w+|this)\s*::\s*(\w+)')
LAMBDA = re.compile(r'\(\s*\)\s*->\s*')
RETURN = re.compile(r'\breturn\b([^;]*);')


def returns(s, open_brace):
    """What each return in the block opening at [open_brace] returns (trimmed)."""
    return [value.strip() for value in RETURN.findall(s, open_brace, closing(s, open_brace))]


def body(s, start):
    """What the lambda or method reference at [start] returns: a list of returned texts, or None when it is neither."""
    lam = LAMBDA.match(s, start)
    if lam:
        at = lam.end()
        if s[at] == '{':
            return returns(s, at)
        depth, k = 0, at
        while k < len(s):
            if s[k] in '([{':
                depth += 1
            elif s[k] in ')]}':
                if depth == 0:
                    break
                depth -= 1
            elif s[k] in ';,' and depth == 0:
                break
            k += 1
        return [s[at:k].strip()]
    ref = REFERENCE.match(s, start)
    if ref:
        method = re.search(r'\bboolean\s+' + re.escape(ref.group(1)) + r'\s*\([^)]*\)\s*\{', s)
        return returns(s, method.end() - 1) if method else ['(no boolean ' + ref.group(1) + ' in this file)']
    return None


def skipping(src):
    """(line, returned) for each listener in [src] that may return something other than true."""
    _, s = strip(src)
    problems = []

    def check(at, values):
        for value in values or ():
            if value != 'true':
                problems.append((s.count('\n', 0, at) + 1, value))

    for m in METHOD.finditer(s):
        check(m.start(), returns(s, m.end() - 1))
    for pattern in (TYPED, ADDED):
        for m in pattern.finditer(s):
            check(m.start(), body(s, m.end()))
    return sorted(set(problems))


def findings(root):
    """'path:line: returns <value>' for each listener under [root] that may skip a frame."""
    root = pathlib.Path(root)
    return [f'{path.relative_to(root).as_posix()}:{line}: returns {value}'
            for path in sorted(root.rglob('*.java'))
            for line, value in skipping(path.read_text(encoding='utf-8'))]


def main(argv=None):
    argv = sys.argv if argv is None else argv
    if len(argv) != 2:
        print(__doc__)
        return 2
    files = sorted(pathlib.Path(argv[1]).rglob('*.java'))
    if not files:
        print(f'predraw: no Java sources in {argv[1]}, so nothing was checked')
        return 2
    found = findings(argv[1])
    for problem in found:
        print('  MAY SKIP A FRAME', problem)
    print('predraw', 'FAIL' if found else 'PASS', len(found))
    return 1 if found else 0


if __name__ == '__main__':
    sys.exit(main())
