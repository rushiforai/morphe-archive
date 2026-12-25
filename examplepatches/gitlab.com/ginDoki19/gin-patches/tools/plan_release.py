#!/usr/bin/env python3
"""Preview a stable release version. Read-only: never tag, push, build or publish."""
import argparse
import json
import re
import subprocess
import sys

STABLE_TAG = re.compile(r"v(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)\Z")
CONVENTIONAL = re.compile(r"^(feat|fix|perf)(?:\([^\r\n()]+\))?(!)?:", re.IGNORECASE)
BREAKING_HEADER = re.compile(r"^[a-z][a-z0-9-]*(?:\([^\r\n()]+\))?!:", re.IGNORECASE)
BREAKING_FOOTER = re.compile(r"^BREAKING[ -]CHANGE:\s*\S", re.IGNORECASE | re.MULTILINE)


def git(*args, check=True):
    result = subprocess.run(['git', *args], stdout=subprocess.PIPE, stderr=subprocess.PIPE,
                            text=True, encoding='utf-8', errors='replace', check=False)
    if check and result.returncode:
        raise ValueError(result.stderr.strip() or 'git command failed')
    return result


def severity(message):
    subject = message.splitlines()[0] if message.splitlines() else ''
    if BREAKING_HEADER.match(subject) or BREAKING_FOOTER.search(message):
        return 3
    match = CONVENTIONAL.match(subject)
    if match and match.group(1).lower() == 'feat':
        return 2
    if match and match.group(1).lower() in ('fix', 'perf'):
        return 1
    return 0


def decide(version, messages):
    """Any nonempty change range releases; other commit types get a patch fallback."""
    if not messages:
        return None, 'no commits since the release tag'
    level = max((severity(m) for m in messages), default=0)
    major, minor, patch = version
    if level == 3:
        return (major + 1, 0, 0), 'breaking change'
    if level == 2:
        return (major, minor + 1, 0), 'feature'
    if level == 1:
        return (major, minor, patch + 1), 'fix or performance improvement'
    return (major, minor, patch + 1), 'patch fallback for other changes'


def make_plan(ref):
    if git('rev-parse', '--is-shallow-repository').stdout.strip() == 'true':
        raise ValueError('Shallow repository: fetch complete history and tags before planning.')
    head = git('rev-parse', '--verify', ref + '^{commit}').stdout.strip()
    tags = []
    for tag in git('tag', '--list', 'v*').stdout.splitlines():
        match = STABLE_TAG.fullmatch(tag)
        if match:
            ancestor = git('merge-base', '--is-ancestor', tag + '^{commit}', head, check=False)
            if ancestor.returncode == 0:
                tags.append((tuple(map(int, match.groups())), tag))
            elif ancestor.returncode != 1:
                raise ValueError('Could not check tag ancestry: ' + tag)
    if not tags:
        raise ValueError('No reachable stable vMAJOR.MINOR.PATCH tag found; refusing to guess.')
    version, tag = max(tags)
    ids = git('rev-list', '--reverse', f'{tag}..{head}').stdout.splitlines()
    messages = [git('show', '-s', '--format=%B', commit).stdout for commit in ids]
    next_version, reason = decide(version, messages)
    next_text = '.'.join(map(str, next_version)) if next_version is not None else None
    # Even an unrelated existing tag can block creating the planned tag.
    target_tag = 'v' + next_text if next_text else None
    conflict = bool(target_tag and git('show-ref', '--verify', '--quiet',
                                      'refs/tags/' + target_tag, check=False).returncode == 0)
    return {'mode': 'dry-run', 'head': head, 'base_tag': tag,
            'commits_since_tag': len(ids), 'reason': reason,
            'next_version': next_text, 'next_tag': target_tag,
            'tag_already_exists': conflict,
            'subjects': [m.splitlines()[0] if m.splitlines() else '' for m in messages],
            'notice': 'Preview only. No build, tag, release, upload or push was performed.'}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--ref', default='HEAD', help='Commit or branch to inspect (default: HEAD)')
    args = parser.parse_args()
    try:
        plan = make_plan(args.ref)
        print(json.dumps(plan, ensure_ascii=False, indent=2))
        return 2 if plan['tag_already_exists'] else 0
    except (ValueError, OSError) as exc:
        print('Error: ' + str(exc), file=sys.stderr)
        return 1


if __name__ == '__main__':
    sys.exit(main())
