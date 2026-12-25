#!/usr/bin/env python3
"""Simulate release safety checks from a fixture; never accesses a network or publishes."""
import argparse
import json
import re
import sys
from pathlib import Path

VERSION = re.compile(r'(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\Z')
SHA256 = re.compile(r'[0-9a-f]{64}\Z')
GIT_SHA = re.compile(r'[0-9a-f]{40}\Z')


def require(condition, message):
    if not condition:
        raise ValueError(message)


def parse_version(value, label):
    require(isinstance(value, str) and VERSION.fullmatch(value) is not None,
            f'{label} must be a stable MAJOR.MINOR.PATCH version')
    return tuple(map(int, value.split('.')))


def obj(parent, key):
    value = parent.get(key)
    require(isinstance(value, dict), f'{key} observation is required')
    require(value.get('status') in ('absent', 'present'),
            f'{key} status must be explicitly present or absent')
    return value


def simulate(data):
    require(isinstance(data, dict), 'scenario must be a JSON object')
    version = data.get('version')
    target = parse_version(version, 'version')
    sha = data.get('commit')
    head = data.get('main_head')
    digest = data.get('bundle_sha256')
    require(isinstance(sha, str) and GIT_SHA.fullmatch(sha) is not None, 'commit must be a full lowercase Git SHA')
    require(isinstance(head, str) and GIT_SHA.fullmatch(head) is not None, 'main_head must be a full lowercase Git SHA')
    require(head == sha, 'main has moved; replan rather than publish an old commit')
    require(isinstance(digest, str) and SHA256.fullmatch(digest) is not None, 'bundle_sha256 must be a lowercase SHA-256')
    require(data.get('pipeline_succeeded') is True, 'successful build and checks are required')
    require(data.get('release_trigger_approved') is True, 'a valid release trigger must be established')
    url = data.get('package_url')
    require(isinstance(url, str) and url.startswith('https://gitlab.com/api/v4/projects/') and
            url.endswith(f'/packages/generic/gin-patches/{version}/patches-{version}.mpp') and
            '?' not in url and '#' not in url, 'package URL must match this GitLab package and version')

    package = obj(data, 'package')
    tag = obj(data, 'tag')
    release = obj(data, 'release')
    metadata = obj(data, 'metadata')
    actions = []

    if package['status'] == 'present':
        require(package.get('sha256') == digest, 'existing package differs or its hash is unknown; stop')
        actions.append('reuse matching package')
    else:
        actions.append('upload package without overwriting')

    if tag['status'] == 'present':
        require(tag.get('commit') == sha, 'existing tag points to another or unknown commit; stop')
        actions.append('reuse matching tag')
    else:
        actions.append('create version tag at verified commit')

    if release['status'] == 'present':
        require(tag['status'] == 'present', 'release exists but matching tag has not been verified')
        require(release.get('commit') == sha and release.get('package_url') == url,
                'existing release differs or cannot be verified; stop')
        actions.append('reuse matching release')
    else:
        actions.append('create release with verified package link')

    if metadata['status'] == 'present':
        existing = parse_version(metadata.get('version'), 'metadata version')
        require(existing <= target, 'metadata is newer; refusing to roll it back')
        if existing == target:
            require(metadata.get('package_url') == url, 'metadata URL disagrees for this version; stop')
            require(package['status'] == 'present' and tag['status'] == 'present' and release['status'] == 'present',
                    'metadata already advertises this version but release resources are incomplete; stop')
            actions.append('metadata already advertises the verified release')
        else:
            actions.append('update metadata last, after verifying public package and release')
    else:
        actions.append('create metadata last, after verifying public package and release')

    return {'mode': 'simulation', 'version': version, 'actions': actions,
            'notice': 'Fixture-based preview only; no GitLab access, build, upload, tag, release or push.'}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('scenario', type=Path, help='Path to a local JSON fixture')
    args = p.parse_args()
    try:
        data = json.loads(args.scenario.read_text(encoding='utf-8'))
        print(json.dumps(simulate(data), indent=2))
    except (OSError, ValueError, json.JSONDecodeError) as exc:
        print('Simulation stopped: ' + str(exc), file=sys.stderr)
        return 1
    return 0


if __name__ == '__main__':
    sys.exit(main())
