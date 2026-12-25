#!/usr/bin/env python3
"""Fetch GitLab MR evidence read-only for a candidate commit; never publish."""
import argparse
import json
import os
import re
import sys
from urllib.error import HTTPError, URLError
from urllib.request import HTTPRedirectHandler, Request, build_opener
from check_merge_eligibility import check

API = 'https://gitlab.com/api/v4'
SHA = re.compile(r'[0-9a-f]{40}\Z')


class RejectRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        raise ValueError('GitLab redirected the API request; refusing to follow')


def get_page(project_id, page, token):
    # All URL components below are validated numeric constants; credentials are header-only.
    url = (f'{API}/projects/{project_id}/merge_requests?state=merged&scope=all'
           f'&source_branch=dev&target_branch=main&per_page=100&page={page}')
    headers = {'Accept': 'application/json', 'User-Agent': 'gin-release-read-only-preview/1'}
    if token:
        headers['JOB-TOKEN'] = token
    req = Request(url, headers=headers, method='GET')
    with build_opener(RejectRedirect()).open(req, timeout=30) as response:
        if response.status != 200:
            raise ValueError('GitLab API returned a non-200 response')
        raw = response.read(2_000_001)
        if len(raw) > 2_000_000:
            raise ValueError('GitLab API page exceeds size limit')
        records = json.loads(raw.decode('utf-8'))
        # Do not silently treat missing pagination headers as proof of completeness.
        next_page = response.headers.get('X-Next-Page')
        if next_page is None:
            raise ValueError('GitLab pagination header missing')
        return records, next_page


def inspect(project_id, sha, token=None, fetch=get_page):
    if type(project_id) is not int or project_id < 1:
        raise ValueError('invalid project ID')
    if not isinstance(sha, str) or not SHA.fullmatch(sha):
        raise ValueError('candidate must be a full lowercase commit SHA')
    all_records = []
    for page in range(1, 101):
        records, next_page = fetch(project_id, page, token)
        if not isinstance(records, list) or len(records) > 100 or any(not isinstance(x, dict) for x in records):
            raise ValueError('invalid GitLab merge request response')
        if not isinstance(next_page, str):
            raise ValueError('invalid pagination header')
        all_records.extend(records)
        if next_page == '':
            break
        if next_page != str(page + 1):
            raise ValueError('unexpected pagination sequence')
    else:
        raise ValueError('pagination limit exceeded; inspection incomplete')
    # Only the expected no-match result is reported as ineligible. Malformed matching records fail.
    try:
        result = check(project_id, sha, all_records)
    except ValueError as exc:
        if str(exc) != 'expected exactly one matching merged dev-to-main merge request':
            raise
        # Distinguish no candidate from ambiguous matching candidates.
        matches = []
        for record in all_records:
            try:
                if check(project_id, sha, [record]): matches.append(record)
            except ValueError as inner:
                if str(inner) != 'expected exactly one matching merged dev-to-main merge request':
                    raise
        if matches:
            raise ValueError('ambiguous merge request evidence')
        result = None
    return {'mode': 'live read-only inspection', 'candidate_commit': sha,
            'project_id': project_id, 'matching_merge_request_iid': result['merge_request_iid'] if result else None,
            'candidate_eligible_by_identity': bool(result), 'records_examined': len(all_records),
            'authentication': 'job token' if token else 'anonymous public access',
            'notice': 'Point-in-time preview only. No pipeline success, live branch head, race, or publication authorization checked. No writes performed.'}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--candidate', required=True)
    p.add_argument('--project-id', type=int, default=None)
    p.add_argument('--anonymous', action='store_true', help='public read-only testing only')
    a = p.parse_args()
    try:
        project_id = a.project_id if a.project_id is not None else int(os.environ['CI_PROJECT_ID'])
        token = None if a.anonymous else os.environ.get('CI_JOB_TOKEN')
        if not a.anonymous and not token:
            raise ValueError('CI_JOB_TOKEN is required unless --anonymous is specified')
        if not a.anonymous and os.environ.get('CI_API_V4_URL') != API:
            raise ValueError('unexpected CI API URL')
        print(json.dumps(inspect(project_id, a.candidate, token), indent=2))
        return 0
    except (ValueError, OSError, KeyError, UnicodeError, HTTPError, URLError) as exc:
        # Never print token, response bodies, or raw request URL from exceptions.
        print('Read-only MR inspection failed: ' + type(exc).__name__, file=sys.stderr)
        return 1

if __name__ == '__main__': sys.exit(main())
