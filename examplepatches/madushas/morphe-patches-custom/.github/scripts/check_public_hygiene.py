#!/usr/bin/env python3
"""Fail on forbidden public artifacts and high-confidence sensitive-data patterns.

Findings intentionally print only file, line, and category; matched values are never logged.
"""
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[2]
PACKAGE_SUFFIXES = {'.apk', '.apkm', '.apks', '.xapk', '.aab'}
FORBIDDEN_PARTS = {'work', 'fixtures', 'tools', 'node_modules', '.superpowers'}
FORBIDDEN_NAMES = {
    'SESSION-LOG.md', 'task.md', 'patches-options.json', 'morphe-signing.key',
    'gh_token.txt', 'local.properties',
}
TEXT_PATTERNS = {
    'private-key': re.compile(r'BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY'),
    'github-token': re.compile(r'(?:ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|gho_[A-Za-z0-9]{20,})'),
    'google-api-key': re.compile(r'AIza[0-9A-Za-z_\-]{35}'),
    'bearer-token': re.compile(r'(?i)bearer\s+[A-Za-z0-9._~+/-]{24,}'),
    'email-address': re.compile(r'(?i)(?<![\w.+-])[a-z0-9.!#$%&\'*+/=?^_`{|}~-]+@[a-z0-9.-]+\.[a-z]{2,}(?![\w.-])'),
    # An absolute path starts at a boundary (quote, whitespace, markdown backtick, line
    # start); the lookbehind keeps class descriptors such as business/home/impl/ from
    # looking like a developer home directory.
    'home-or-user-path': re.compile(r'(?<![\w-])(?:/home/[^/\s]+/|/Users/[^/\s]+/|[A-Za-z]:\\Users\\[^\s]+)'),
    'private-network-address': re.compile(r'(?<![\d.])(?:10(?:\.\d{1,3}){3}|192\.168(?:\.\d{1,3}){2}|172\.(?:1[6-9]|2\d|3[01])(?:\.\d{1,3}){2})(?![\d.])'),
}
ALLOWED_TEXT_SUFFIXES = {'.md', '.kt', '.java', '.kts', '.json', '.toml', '.properties', '.py', '.yml', '.yaml', '.xml', '.txt', '.pro', '.editorconfig', '.gitignore', '.gitattributes'}


def fail(path: str, category: str, line: int | None = None) -> None:
    location = f'{path}:{line}' if line is not None else path
    print(f'FORBIDDEN {location}: {category}', file=sys.stderr)


def main() -> int:
    names = subprocess.check_output(['git', '-C', str(ROOT), 'ls-files', '-z']).decode().split('\0')
    failures = 0
    for name in filter(None, names):
        path = ROOT / name
        parts = set(Path(name).parts)
        suffix = path.suffix.lower()
        if suffix in PACKAGE_SUFFIXES:
            fail(name, 'app package or bundle')
            failures += 1
            continue
        if parts & FORBIDDEN_PARTS or path.name in FORBIDDEN_NAMES or 'DEVLOG' in path.name:
            fail(name, 'private/local-only path')
            failures += 1
            continue
        if suffix not in ALLOWED_TEXT_SUFFIXES and path.name not in ALLOWED_TEXT_SUFFIXES:
            continue
        if name == '.github/scripts/check_public_hygiene.py':
            continue
        try:
            text = path.read_text(errors='replace')
        except OSError:
            continue
        for line_number, line in enumerate(text.splitlines(), 1):
            for category, pattern in TEXT_PATTERNS.items():
                if name == 'package-lock.json' and category == 'email-address':
                    continue
                if pattern.search(line):
                    fail(name, category, line_number)
                    failures += 1
    if failures:
        print(f'Public hygiene check failed with {failures} finding(s).', file=sys.stderr)
        return 1
    print(f'Public hygiene check passed for {len(names) - 1} tracked files.')
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
