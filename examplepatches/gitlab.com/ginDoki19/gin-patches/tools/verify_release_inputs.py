#!/usr/bin/env python3
"""Verify prepared release inputs without modifying files or publishing."""
import argparse
import hashlib
import json
import re
import sys
from pathlib import Path
from zipfile import BadZipFile, ZipFile
from prepare_release_metadata import bundle_version

STABLE = re.compile(r'(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\Z')
PROPERTY = re.compile(r'^\s*version\s*=\s*([^\s#]+)\s*(?:#.*)?$', re.MULTILINE)


def version_tuple(value, label):
    if not isinstance(value, str) or not STABLE.fullmatch(value):
        raise ValueError(f'{label} must be a stable MAJOR.MINOR.PATCH version')
    return tuple(map(int, value.split('.')))


def read_json(path):
    def unique(pairs):
        out = {}
        for k, v in pairs:
            if k in out:
                raise ValueError('Patch list contains duplicate key: ' + k)
            out[k] = v
        return out
    result = json.loads(Path(path).read_text(encoding='utf-8'), object_pairs_hook=unique)
    if not isinstance(result, dict) or not isinstance(result.get('patches'), list):
        raise ValueError('Patch list must be an object containing a patches array')
    if not result['patches']:
        raise ValueError('Patch list must not be empty')
    return result


def read_version(path):
    matches = PROPERTY.findall(Path(path).read_text(encoding='utf-8'))
    if len(matches) != 1:
        raise ValueError('gradle.properties must contain exactly one version')
    version_tuple(matches[0], 'gradle.properties version')
    return matches[0]


def verify(target, baseline_properties, baseline_list, release_properties, release_list, bundle):
    next_version = version_tuple(target, 'target version')
    old_version = read_version(baseline_properties)
    source_version = read_version(release_properties)
    old = read_json(baseline_list)
    new = read_json(release_list)
    if old.get('version') != old_version:
        raise ValueError('Baseline version differs between Gradle and patch list')
    if source_version != target or new.get('version') != target:
        raise ValueError('Prepared source or patch-list version does not match target')
    if next_version <= version_tuple(old_version, 'baseline version'):
        raise ValueError('Target version must be newer than baseline')
    old_patches = dict(old)
    new_patches = dict(new)
    old_patches.pop('version')
    new_patches.pop('version')
    if old_patches != new_patches:
        raise ValueError('Generated patch-list content changed beyond version; investigate before release')
    path = Path(bundle)
    if path.name != f'patches-{target}.mpp':
        raise ValueError('Bundle filename does not match target')
    if bundle_version(path) != target:
        raise ValueError('Bundle manifest version does not match target')
    with ZipFile(path) as z:
        if z.testzip() is not None:
            raise ValueError('Bundle ZIP integrity check failed')
    return {'mode': 'read-only verification', 'baseline_version': old_version,
            'release_version': target, 'patch_count': len(new['patches']),
            'bundle_sha256': hashlib.sha256(path.read_bytes()).hexdigest(),
            'notice': 'Files were not modified; no tag, release, upload or push occurred.'}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--version', required=True)
    p.add_argument('--baseline-properties', required=True)
    p.add_argument('--baseline-list', required=True)
    p.add_argument('--release-properties', required=True)
    p.add_argument('--release-list', required=True)
    p.add_argument('--bundle', required=True)
    a = p.parse_args()
    try:
        print(json.dumps(verify(a.version, a.baseline_properties, a.baseline_list,
                                a.release_properties, a.release_list, a.bundle), indent=2))
        return 0
    except (ValueError, OSError, KeyError, BadZipFile) as exc:
        print('Release input verification failed: ' + str(exc), file=sys.stderr)
        return 1


if __name__ == '__main__':
    sys.exit(main())
