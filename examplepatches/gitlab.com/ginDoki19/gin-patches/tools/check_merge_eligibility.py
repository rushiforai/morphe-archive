#!/usr/bin/env python3
"""Check supplied GitLab MR evidence; offline preview, not publication authorization."""
import argparse
import json
import re
import sys
from pathlib import Path

SHA = re.compile(r'[0-9a-f]{40}\Z')


def check(project_id, main_commit, records):
    if type(project_id) is not int or project_id < 1:
        raise ValueError('project ID must be a positive integer')
    if not isinstance(main_commit, str) or not SHA.fullmatch(main_commit):
        raise ValueError('main commit must be a full lowercase SHA-1')
    if not isinstance(records, list):
        raise ValueError('merge request evidence must be a list')
    matches = []
    for mr in records:
        if not isinstance(mr, dict):
            raise ValueError('invalid merge request record')
        # Source and target project must both be this project: forks are excluded.
        if (mr.get('state') != 'merged' or mr.get('source_branch') != 'dev'
                or mr.get('target_branch') != 'main'
                or type(mr.get('source_project_id')) is not int
                or type(mr.get('target_project_id')) is not int
                or mr['source_project_id'] != project_id or mr['target_project_id'] != project_id):
            continue
        # GitLab merge commit, or squash commit for fast-forward squash merges.
        merge_sha = mr.get('merge_commit_sha')
        squash_sha = mr.get('squash_commit_sha')
        # When a merge commit exists it is the target-branch result; a squash
        # commit may instead be its parent and must not qualify on its own.
        if merge_sha is not None:
            if merge_sha != main_commit:
                continue
        elif squash_sha != main_commit:
            continue
        iid = mr.get('iid')
        if type(iid) is not int or iid < 1:
            raise ValueError('matching merge request is missing a valid IID')
        matches.append(iid)
    if len(matches) != 1:
        raise ValueError('expected exactly one matching merged dev-to-main merge request')
    return {'mode': 'offline eligibility preview', 'project_id': project_id,
            'main_commit': main_commit, 'merge_request_iid': matches[0],
            'notice': 'Supplied evidence is not authenticated or checked for completeness; this is not publication authorization.'}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--project-id', type=int, required=True)
    p.add_argument('--main-commit', required=True)
    p.add_argument('--evidence', type=Path, required=True)
    a = p.parse_args()
    try:
        data = json.loads(a.evidence.read_text(encoding='utf-8'))
        print(json.dumps(check(a.project_id, a.main_commit, data), indent=2))
        return 0
    except (ValueError, OSError, UnicodeError) as exc:
        print('Merge eligibility check failed: ' + str(exc), file=sys.stderr)
        return 1

if __name__ == '__main__':
    sys.exit(main())
