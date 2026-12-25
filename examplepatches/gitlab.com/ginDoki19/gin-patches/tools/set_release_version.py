#!/usr/bin/env python3
"""Set a newer stable version in a specified isolated gradle.properties file."""
import argparse
import re
import sys
from pathlib import Path

STABLE = re.compile(r'(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\Z')
PROP = re.compile(r'^([ \t]*version[ \t]*=[ \t]*)([^\s#]+)([ \t]*(?:\#[^\r\n]*)?)(\r?)(?=\n|\Z)', re.MULTILINE)


def version_number(value):
    if not STABLE.fullmatch(value):
        raise ValueError('Versions must be stable MAJOR.MINOR.PATCH')
    return tuple(map(int, value.split('.')))


def replace_version(text, target):
    new = version_number(target)
    matches = list(PROP.finditer(text))
    if len(matches) != 1:
        raise ValueError('Expected exactly one Gradle version property')
    match = matches[0]
    if new <= version_number(match.group(2)):
        raise ValueError('Release version must be newer than the source version')
    return text[:match.start(2)] + target + text[match.end(2):]


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--properties', required=True, type=Path)
    p.add_argument('--version', required=True)
    a = p.parse_args()
    try:
        with a.properties.open('r', encoding='utf-8', newline='') as f:
            original = f.read()
        updated = replace_version(original, a.version)
        with a.properties.open('w', encoding='utf-8', newline='') as f:
            f.write(updated)
        print('Prepared version ' + a.version + ' in the supplied file.')
        return 0
    except (ValueError, OSError, UnicodeError) as exc:
        print('Version preparation failed: ' + str(exc), file=sys.stderr)
        return 1


if __name__ == '__main__':
    sys.exit(main())
