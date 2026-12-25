#!/usr/bin/env python3
"""Read-only first-parent MR order preview. Not a durable queue or authorization."""
import argparse
import json
import os
import re
import subprocess
import sys
from pathlib import Path
from urllib.error import HTTPError, URLError
from check_merge_eligibility import check
from inspect_merge_requests import get_page, API

SHA = re.compile(r'[a-f0-9]{40}\Z')


def git(repo, *args):
    r = subprocess.run(['git', '-C', str(repo), *args], stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    if r.returncode: raise ValueError('git history inspection failed')
    return r.stdout.decode('ascii').strip()


def order(repo, baseline, head, project, records):
    if not SHA.fullmatch(baseline) or not SHA.fullmatch(head): raise ValueError('baseline and head must be full commit SHAs')
    if type(project) is not int or project < 1 or not isinstance(records, list): raise ValueError('invalid evidence')
    if git(repo, 'rev-parse', '--is-shallow-repository') != 'false': raise ValueError('shallow history is not supported')
    if git(repo, 'rev-parse', '--verify', baseline + '^{commit}') != baseline: raise ValueError('invalid baseline')
    if git(repo, 'rev-parse', '--verify', head + '^{commit}') != head: raise ValueError('invalid head')
    chain = git(repo, 'rev-list', '--first-parent', head).splitlines()
    if baseline not in chain: raise ValueError('baseline is not on the first-parent chain')
    commits = list(reversed(chain[:chain.index(baseline)]))
    events, unmatched = [], []
    for sha in commits:
        found = []
        for mr in records:
            try: result = check(project, sha, [mr])
            except ValueError as exc:
                if str(exc) != 'expected exactly one matching merged dev-to-main merge request': raise
                continue
            found.append(result['merge_request_iid'])
        if len(found) > 1: raise ValueError('ambiguous matching merge requests')
        if found:
            events.append({'sequence': len(events)+1, 'iid': found[0], 'merge_commit': sha,
                           'eligible': True, 'state': 'pending'})
        else: unmatched.append(sha)
    if len({e['iid'] for e in events}) != len(events): raise ValueError('duplicate MR in first-parent history')
    return {'mode':'read-only merge order preview', 'baseline':baseline, 'head':head,
            'eligible_merges':events, 'unmatched_first_parent_commits':unmatched,
            'notice':'Point-in-time preview only. Unmatched commits are not proven direct pushes or bot commits. Pipeline status, durable cursor, concurrent changes and completeness of MR evidence are not verified. No publication or authorization.'}


def fetch_records(project, token):
    result=[]
    for page in range(1,101):
        records, nxt = get_page(project, page, token)
        if not isinstance(records,list) or len(records)>100 or any(not isinstance(x,dict) for x in records): raise ValueError('invalid MR response')
        result.extend(records)
        if nxt == '': return result
        if nxt != str(page+1): raise ValueError('unexpected pagination')
    raise ValueError('pagination limit exceeded')


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--repo', default='.')
    p.add_argument('--baseline',required=True)
    p.add_argument('--head',required=True)
    p.add_argument('--project-id',type=int,default=None)
    p.add_argument('--anonymous',action='store_true')
    a=p.parse_args()
    try:
        project=a.project_id if a.project_id is not None else int(os.environ['CI_PROJECT_ID'])
        if type(project) is not int or project < 1: raise ValueError('invalid project ID')
        if not SHA.fullmatch(a.head) or not SHA.fullmatch(a.baseline): raise ValueError('invalid commit')
        token=None if a.anonymous else os.environ.get('CI_JOB_TOKEN')
        if not a.anonymous and (not token or os.environ.get('CI_API_V4_URL') != API): raise ValueError('job token or trusted API URL missing')
        result=order(a.repo,a.baseline,a.head,project,fetch_records(project,token))
        print(json.dumps(result,indent=2));return 0
    except (ValueError,OSError,KeyError,UnicodeError,HTTPError,URLError) as exc:
        print('Merge order inspection failed: '+type(exc).__name__,file=sys.stderr);return 1

if __name__=='__main__':sys.exit(main())
