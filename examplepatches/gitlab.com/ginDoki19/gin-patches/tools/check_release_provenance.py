#!/usr/bin/env python3
"""Check a proposed release commit and bundle. Read-only; no tag or publication."""
import argparse
import json
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import BadZipFile
from verify_release_inputs import verify

FILES = ('gradle.properties', 'patches-list.json')


def git(repo, *args):
    r = subprocess.run(['git', '-C', str(repo), *args], stdout=subprocess.PIPE,
                       stderr=subprocess.PIPE, check=False)
    if r.returncode:
        raise ValueError('Git command failed: ' + r.stderr.decode('utf-8', 'replace').strip())
    return r.stdout


def commit_id(repo, rev):
    if not rev or rev.startswith('-'):
        raise ValueError('Invalid commit reference')
    return git(repo, 'rev-parse', '--verify', rev + '^{commit}').decode('ascii').strip()


def check(repo, baseline, prepared, version, bundle):
    repo = Path(repo)
    base = commit_id(repo, baseline)
    release = commit_id(repo, prepared)
    parents = git(repo, 'rev-list', '--parents', '-n', '1', release).decode('ascii').split()
    if len(parents) != 2 or parents[1] != base:
        raise ValueError('Prepared commit must have exactly the baseline commit as its sole parent')
    changes = git(repo, 'diff-tree', '--no-commit-id', '--name-status', '-r', '-z', '--no-renames', base, release).split(b'\0')
    if changes[-1] == b'':
        changes.pop()
    if len(changes) != 4:
        raise ValueError('Prepared commit must modify exactly the two release version files')
    changed = set()
    for status, name in zip(changes[0::2], changes[1::2]):
        if status != b'M':
            raise ValueError('Release files must be modified, not added or deleted')
        changed.add(name.decode('utf-8'))
    if changed != set(FILES):
        raise ValueError('Prepared commit must modify exactly the two release version files')
    for name in FILES:
        before_mode = git(repo, 'ls-tree', base, '--', name).split(b' ', 1)[0]
        after_mode = git(repo, 'ls-tree', release, '--', name).split(b' ', 1)[0]
        if before_mode != b'100644' or after_mode != before_mode:
            raise ValueError('Release files must remain regular non-executable files')
    with tempfile.TemporaryDirectory(prefix='gin-provenance-') as directory:
        root = Path(directory)
        paths = {}
        for label, sha in [('baseline', base), ('prepared', release)]:
            for name in FILES:
                content = git(repo, 'show', sha + ':' + name)
                path = root / (label + '-' + name)
                path.write_bytes(content)
                paths[(label, name)] = path
        result = verify(version, paths[('baseline', FILES[0])], paths[('baseline', FILES[1])],
                        paths[('prepared', FILES[0])], paths[('prepared', FILES[1])], Path(bundle))
        oldprops = paths[('baseline', FILES[0])].read_bytes()
        newprops = paths[('prepared', FILES[0])].read_bytes()
        # Ensure the only property-file change is the version value, including line endings.
        import re
        pattern = re.compile(rb'(?m)^([ \t]*version[ \t]*=[ \t]*)([^\s#]+)')
        if pattern.sub(rb'\g<1>__VERSION__', oldprops) != pattern.sub(rb'\g<1>__VERSION__', newprops):
            raise ValueError('gradle.properties changed beyond the version value')
    return {'mode': 'read-only provenance check', 'baseline_commit': base,
            'prepared_commit': release, 'prepared_tree': git(repo, 'rev-parse', release + '^{tree}').decode('ascii').strip(),
            'version': version, 'bundle_sha256': result['bundle_sha256'],
            'patch_count': result['patch_count'],
            'limitation': 'This checks source and bundle version consistency, not that this bundle was built from this commit.',
            'notice': 'No tag, release, upload or push was performed.'}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--repo', default='.')
    p.add_argument('--baseline', required=True)
    p.add_argument('--prepared', required=True)
    p.add_argument('--version', required=True)
    p.add_argument('--bundle', required=True)
    a = p.parse_args()
    try:
        print(json.dumps(check(a.repo, a.baseline, a.prepared, a.version, a.bundle), indent=2))
        return 0
    except (ValueError, OSError, KeyError, UnicodeError, BadZipFile) as exc:
        print('Release provenance check failed: ' + str(exc), file=sys.stderr)
        return 1


if __name__ == '__main__':
    sys.exit(main())
