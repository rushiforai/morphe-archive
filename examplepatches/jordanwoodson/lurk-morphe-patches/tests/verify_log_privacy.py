#!/usr/bin/env python3
"""Every log line the extension writes with Debug logging off is on a reviewed list.

    python3 tests/verify_log_privacy.py            # check
    python3 tests/verify_log_privacy.py --update   # rewrite tests/always-on-logs.txt after a review

Logger.d only writes while Lurk settings > Advanced > Debug logging is on, because its lines can name the
channels and videos someone opens. Logger.i, Logger.w and Logger.blocked, and android.util.Log called directly,
always write, and logcat is what a bug report carries. An always-on line may hold fixed text, counts, the names
of exceptions and classes, a service's or tracker's host and the state of Lurk itself. It must never hold what is
being watched or who is watching: a channel, a video or its position and length, a chatter, an account, a token,
a cookie or a signed URL. Those go in a Logger.d line next to it.

tests/always-on-logs.txt lists every always-on call in the extension as "<file>: <call and its argument>", without
line numbers. A new or changed call fails this check until someone has read it against the rule above and run
--update. Calls whose argument is only a string literal are listed too, so the list is the whole picture.
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCES = ROOT / 'extensions'
LIST = Path(__file__).resolve().with_name('always-on-logs.txt')
CALL = re.compile(r'\b(Logger\.(?:i|w|blocked)|Log\.(?:v|d|i|w|e|wtf))\s*\(')
# What must not appear outside a string literal in an always-on call: the names this code uses for what is
# being watched. The list is the review; this catches the plain cases even when someone updates it in haste.
FORBIDDEN = re.compile(r'\b(channel\w*|login\w*|username\w*|displayName\w*|userId\w*|token\w*|cookie\w*|url\w*|'
                       r'position\w*|seconds|duration\w*|title\w*|slug\w*|videoId\w*|vodId\w*)\b', re.IGNORECASE)


def argument(text, start):
    """The text between the parenthesis at start - 1 and its match, skipping strings and chars."""
    depth, i, quote = 1, start, None
    while i < len(text):
        c = text[i]
        if quote:
            if c == '\\':
                i += 1
            elif c == quote:
                quote = None
        elif c in '"\'':
            quote = c
        elif c == '(':
            depth += 1
        elif c == ')':
            depth -= 1
            if depth == 0:
                return text[start:i]
        i += 1
    raise AssertionError('unbalanced call')


def without_strings(code):
    return re.sub(r'"(?:\\.|[^"\\])*"', '""', code)


def calls():
    found = []
    for path in sorted(SOURCES.rglob('*.java')):
        name = path.as_posix().split('/extension/shared/')[-1]
        if name == 'Logger.java':
            continue
        text = re.sub(r'/\*.*?\*/', lambda m: re.sub(r'[^\n]', ' ', m.group()), path.read_text(), flags=re.S)
        text = '\n'.join(re.sub(r'(?<![:"])//.*', '', line) for line in text.split('\n'))
        for match in CALL.finditer(text):
            body = re.sub(r'\s+', ' ', argument(text, match.end())).strip()
            body = re.sub(r'"\s*\+\s*"', '', body)
            found.append((name, f'{match.group(1)}({body})'))
    return found


def main(argv):
    found = calls()
    lines = sorted(f'{name}: {call}' for name, call in found)
    if argv[:1] == ['--update']:
        LIST.write_text('\n'.join(lines) + '\n', encoding='utf-8')
        print(f'wrote {LIST.relative_to(ROOT)} ({len(lines)} always-on log calls)')
        return
    failures = []
    for name, call in found:
        code = without_strings(call)
        # reason(e, channel) removes the channel from an exception's text; the name there is the point.
        code = re.sub(r'\breason\([^)]*\)', 'reason()', code)
        bad = sorted(set(FORBIDDEN.findall(code)))
        if bad:
            failures.append(f'{name}: {call}\n    names {", ".join(bad)}: what is watched belongs in Logger.d')
    reviewed = set(LIST.read_text(encoding='utf-8').splitlines()) if LIST.exists() else set()
    for line in lines:
        if line not in reviewed:
            failures.append(f'{line}\n    not on the reviewed list: read it against the rule in this file, then --update')
    for line in sorted(reviewed - set(lines)):
        failures.append(f'{line}\n    on the list but no longer in the code: --update')
    if failures:
        print('FAIL: always-on log calls\n  ' + '\n  '.join(failures))
        sys.exit(1)
    print(f'PASS: {len(lines)} always-on log calls, all reviewed, none names what is watched')


if __name__ == '__main__':
    main(sys.argv[1:])
