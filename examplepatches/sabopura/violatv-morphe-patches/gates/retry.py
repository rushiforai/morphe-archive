"""Finds hook code that calls Twitch's code again after it failed.

A hook that calls Twitch's code (a bridge the patch fills, or a method of an object Twitch handed over) calls it
once: an error of Twitch's code goes on to Twitch as it would without ViolaTV, and only an error of ViolaTV's own
work is caught and stops the feature (gate G4's rule). Calling it again after a failure runs Twitch's work twice,
and a second error escapes the hook.

This reads the extension's sources and reports each try whose catch, or the code after it in the same block, makes
a call the try makes too: the same method, on the same receiver, with the same arguments. A call counts as Twitch's
when it is made on a variable (`view.setPadding(...)`) or to a bridge of the same class (a method whose body is
empty or only returns a constant). Calls to ViolaTV's own methods, static calls on a class, and calls with other
arguments (a fallback with Twitch's own input) are not reported, nor are comments and the text of string literals.
A try with only a finally counts too (the finally runs after the failure).

It reads text, not the program: a retry through another method of ViolaTV's (the catch calls a helper that calls
Twitch's code again) is not seen, and a call written in a lambda inside the catch counts though it may never run.
The review of each change stays the check for those.

usage: retry.py <java source root>
"""
import pathlib
import re
import sys

CALL = re.compile(r'(?<![\w.])((?:([A-Za-z_]\w*)\s*\.\s*)?([a-z]\w*))\s*\(')
KEYWORDS = {'if', 'for', 'while', 'switch', 'catch', 'synchronized', 'return', 'new', 'throw', 'super', 'this'}
BRIDGE = re.compile(r'\b(?:static\s+)?[\w<>\[\],.? ]+?\s(\w+)\s*\([^)]*\)\s*\{\s*(?:return\s+[^;{}]*;\s*)?\}')


def strip(src):
    """[src] with comments blanked, and the same with string literals blanked too (offsets and newlines kept)."""
    out = list(src)
    literals = []
    i, n = 0, len(src)
    while i < n:
        if src.startswith('//', i):
            j = src.find('\n', i)
            j = n if j < 0 else j
            for k in range(i, j):
                out[k] = ' '
            i = j
        elif src.startswith('/*', i):
            j = src.find('*/', i + 2) + 2
            for k in range(i, j):
                if out[k] not in '\r\n':
                    out[k] = ' '
            i = j
        elif src[i] in '"\'':
            j = i + 1
            while src[j] != src[i]:
                j += 2 if src[j] == '\\' else 1
            literals.append((i + 1, j))
            i = j + 1
        else:
            i += 1
    kept = ''.join(out)
    for start, end in literals:
        for k in range(start, end):
            out[k] = ' '
    return kept, ''.join(out)


def closing(s, at):
    """The index of the brace that closes the one at [at]."""
    depth = 0
    for k in range(at, len(s)):
        if s[k] == '{':
            depth += 1
        elif s[k] == '}':
            depth -= 1
            if depth == 0:
                return k
    raise ValueError('unbalanced braces')


def calls(kept, s, start, end):
    """The calls in [s] between [start] and [end]: (whole call text from [kept], without spaces; receiver; name)."""
    found = []
    for m in CALL.finditer(s, start, end):
        receiver, name = m.group(2), m.group(3)
        if name in KEYWORDS or receiver in KEYWORDS:
            continue
        depth, k = 0, m.end() - 1
        while k < end:
            if s[k] == '(':
                depth += 1
            elif s[k] == ')':
                depth -= 1
                if depth == 0:
                    break
            k += 1
        found.append((re.sub(r'\s+', '', kept[m.start():k + 1]), receiver, name))
    return found


def retried(src):
    """(line, call) for each call of Twitch's code that [src] makes again after it failed."""
    kept, s = strip(src)
    bridges = set(BRIDGE.findall(s))
    problems = []
    for m in re.finditer(r'\btry\s*\{', s):
        try_open = m.end() - 1
        try_close = closing(s, try_open)
        catch = re.match(r'\s*(?:catch\s*\([^)]*\)|finally)\s*\{', s[try_close + 1:])
        if not catch:
            continue
        # The catches, and what follows them up to the end of the block that holds the try.
        depth, end = 0, len(s)
        for k in range(try_close + 1, len(s)):
            if s[k] == '{':
                depth += 1
            elif s[k] == '}':
                if depth == 0:
                    end = k
                    break
                depth -= 1
        again = {text for text, _, _ in calls(kept, s, try_close + 1, end)}
        for text, receiver, name in calls(kept, s, try_open, try_close):
            twitchs = (receiver is not None and receiver[0].islower()) or (receiver is None and name in bridges)
            if twitchs and text in again:
                problems.append((s.count('\n', 0, m.start()) + 1, text))
    return problems


def findings(root):
    """'path:line: call' for each retried call under [root]."""
    root = pathlib.Path(root)
    return [f'{path.relative_to(root).as_posix()}:{line}: {text}'
            for path in sorted(root.rglob('*.java'))
            for line, text in retried(path.read_text(encoding='utf-8'))]


# Retries that another piece of work, made at the same time, removes (the player's events, P23). Whichever lands
# second empties this: a pending retry that is no longer found fails the gate too, so it is not forgotten.
# Each is a file and a call, without the line, which other work moves.
PENDING = set()


def problems(found, pending=frozenset()):
    """The retries [found] ('path:line: call') that are not [pending] ('path: call'), then the pending ones not found any more."""
    unlined = {re.sub(r':\d+: ', ': ', problem) for problem in found}
    return ([f'CALLED AGAIN {problem}' for problem in found if re.sub(r':\d+: ', ': ', problem) not in pending]
            + [f'NO LONGER FOUND (remove it from PENDING) {problem}' for problem in sorted(pending - unlined)])


def main(argv=None):
    argv = sys.argv if argv is None else argv
    if len(argv) != 2:
        print(__doc__)
        return 2
    files = sorted(pathlib.Path(argv[1]).rglob('*.java'))
    if not files:
        print(f'retry: no Java sources in {argv[1]}, so nothing was checked')
        return 2
    found = problems(findings(argv[1]), PENDING)
    for problem in found:
        print(' ', problem)
    print('retry', 'FAIL' if found else 'PASS', len(found))
    return 1 if found else 0


if __name__ == '__main__':
    sys.exit(main())
