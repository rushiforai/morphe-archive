#!/usr/bin/env python3
"""Read-only, single observation. Only an explicit live project gate can exit zero."""
import argparse
import hashlib
import json
import os
import re
import subprocess
from pathlib import Path
from urllib.parse import urlencode
from urllib.request import Request, urlopen

REPO = 'chikuwadon/nicoid-re-patches'
# Project acceptance scope for pushes to dev, not an assertion about organization rules.
PRIVATE, CODEQL, DEPENDENCIES = 370733704, 418768717, 419166642
DEV = {
    PRIVATE: ('private-build.yml', ('Validate lockfile and release tooling without publishing',
        'Validate v2 live source changes (no APK)', 'Verify GitHub official workflow lockfile',
        'Build cumulative hotfix candidate (no publication)', 'verify-v243-candidate', 'dev-mpp')),
    CODEQL: ('codeql-advanced.yml', ('Analyze Java/Kotlin', 'Analyze python',
                                     'Analyze javascript-typescript', 'Analyze actions')),
    DEPENDENCIES: ('dependency-submission.yml', ('Generate and submit Gradle dependency graph',)),
}


def check(ok, message):
    if not ok:
        raise ValueError(message)


def green(item):
    return item.get('status') == 'completed' and item.get('conclusion') == 'success'


def summarize(runs, sha):
    """Old gh run-list snapshots lack workflow IDs, events, attempts and job evidence."""
    check(isinstance(runs, list) and all(isinstance(r, dict) for r in runs),
          'expected a JSON array of run objects')
    check(all(r.get('headSha') == sha for r in runs), 'unexpected head SHA')
    return {'sha': sha, 'runs': [{k: r.get(k) for k in ('databaseId', 'name', 'status',
            'conclusion', 'url')} for r in runs], 'all_returned_success': bool(runs)
            and all(map(green, runs)), 'required_checks_verified': False,
            'project_checks_verified': False, 'historical_snapshot': True,
            'possibly_truncated': len(runs) >= 100}


def items(api, endpoint, key, params=None):
    """Detect pagination gaps, duplicate IDs, shifting total_count and API search caps."""
    seen = {}
    total = None
    for page in range(1, 10001):
        obj = api(endpoint + '?' + urlencode({**(params or {}), 'per_page': 100, 'page': page}))
        rows, n = obj[key], obj['total_count']
        check(type(n) is int and n >= 0 and (total is None or n == total), 'unstable API count')
        total = n
        check(isinstance(rows, list) and len(rows) <= 100, 'invalid API page')
        for row in rows:
            ident = row['id']
            check(type(ident) is int and ident > 0 and ident not in seen, 'invalid/duplicate API ID')
            seen[ident] = row
        check(len(seen) <= total, 'API count mismatch')
        if len(seen) == total:
            # Run search with filters has a 1,000 result ceiling, even when total_count is capped.
            check(not(key == 'workflow_runs' and len(seen) >= 1000), 'workflow run search cap')
            return list(seen.values())
        check(len(rows) == 100, 'incomplete API page')
    raise ValueError('API pagination limit')


def live(api, sha, dependencies=True):
    runs = items(api, 'actions/runs', 'workflow_runs', {'head_sha': sha, 'event': 'push', 'branch': 'dev'})
    newest, sequences = {}, set()
    for r in runs:
        check(r['head_sha'] == sha and r['event'] == 'push' and r['head_branch'] == 'dev',
              'unexpected run SHA/event/branch')
        wid, num, attempt = r['workflow_id'], r['run_number'], r['run_attempt']
        check(all(type(i) is int and i > 0 for i in (wid, num, attempt)), 'invalid run identity')
        check((wid, num) not in sequences, 'ambiguous run sequence')
        sequences.add((wid, num))
        if wid not in newest or num > newest[wid]['run_number']:
            newest[wid] = r
    required = {PRIVATE, CODEQL}
    if dependencies or DEPENDENCIES in newest:
        required.add(DEPENDENCIES)
    missing = sorted(required - newest.keys())
    summary, ok = [], not missing
    for wid, r in sorted(newest.items()):
        rid, attempt = r['id'], r['run_attempt']
        row = {k: r[k] for k in ('id', 'run_attempt', 'workflow_id', 'name', 'path', 'status',
                                  'conclusion', 'html_url', 'event', 'head_sha')}
        ok &= green(r)
        if wid in required:
            filename, expected = DEV[wid]
            check(r['path'] == '.github/workflows/' + filename, 'workflow ID/path mismatch')
            jobs = {}
            # Failed-job-only reruns inherit previous successes from this SAME run.
            # Walk backwards only while required rows are missing. Never cherry-pick an
            # older success for a newer skipped, failing or in-progress execution.
            for att in range(attempt, 0, -1):
                current = set()
                page = items(api, f'actions/runs/{rid}/attempts/{att}/jobs', 'jobs')
                if green(r):
                    check(page, 'completed run attempt returned no job evidence')
                for j in page:
                    check(j['run_id'] == rid and j['head_sha'] == sha and j['run_attempt'] == att,
                          'job run/SHA/attempt mismatch')
                    name = j['name']
                    if name not in expected:
                        continue
                    check(name not in current, 'ambiguous job name in attempt')
                    current.add(name)
                    jobs.setdefault(name, {k: j[k] for k in ('id', 'run_attempt', 'status', 'conclusion')})
                if set(jobs) == set(expected):
                    break
            row['jobs'] = jobs
            row['missing_jobs'] = sorted(set(expected) - jobs.keys())
            ok &= not row['missing_jobs'] and all(map(green, jobs.values()))
            # Refuse a stale success if a rerun started while the job pages were read.
            last = api(f'actions/runs/{rid}')
            check(all(last[k] == r[k] for k in ('workflow_id', 'id', 'head_sha', 'event', 'head_branch',
                         'run_attempt', 'status', 'conclusion')), 'run changed during observation')
        summary.append(row)
    return {'sha': sha, 'branch': 'dev', 'event': 'push', 'historical_snapshot': False,
            'required_project_workflows': sorted(required), 'missing_workflows': missing,
            'project_checks_verified': bool(ok), 'required_checks_verified': False,
            'scope': 'repository dev push policy; external and branch-protection requirements not asserted',
            'runs': summary}


def brief(report, digest):
    """Project only. Derive display from the full gate result, never a separate verdict."""
    rows = []
    for r in report['runs']:
        row = {k: r[k] for k in ('id', 'run_attempt', 'workflow_id', 'status', 'conclusion')}
        if 'jobs' in r:
            jobs = r['jobs']
            row['jobs_ok'] = sum(green(j) for j in jobs.values())
            row['jobs_expected'] = len(jobs) + len(r['missing_jobs'])
            inherited = sum(j['run_attempt'] != r['run_attempt'] for j in jobs.values())
            if inherited:
                row['jobs_inherited'] = inherited
            problems = {name: j for name, j in jobs.items() if not green(j)}
            if problems:
                row['jobs_not_green'] = problems
            if r['missing_jobs']:
                row['missing_jobs'] = r['missing_jobs']
        rows.append(row)
    return {**{k: report[k] for k in ('sha', 'branch', 'event', 'historical_snapshot',
                'project_checks_verified', 'required_checks_verified',
                'required_project_workflows', 'missing_workflows')},
            'receipt_sha256': digest, 'runs': rows}


def output(report, receipt):
    full = json.dumps(report, indent=2)
    if receipt is None:
        return full
    data = (full + '\n').encode('utf-8')
    # Exclusive creation: never overwrite an old receipt or the target of a symlink.
    # The path is local and private; the brief appears only after a successful close.
    fd = os.open(receipt, os.O_WRONLY | os.O_CREAT | os.O_EXCL | getattr(os, 'O_BINARY', 0), 0o600)
    with os.fdopen(fd, 'wb') as stream:
        stream.write(data)
    return json.dumps(brief(report, hashlib.sha256(data).hexdigest()), separators=(',', ':'))



def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('sha')
    p.add_argument('--repo', default=REPO)
    p.add_argument('--input-json', type=Path, help='historical gh run list JSON; never a gate')
    p.add_argument('--project-gate', action='store_true', help='exit zero only for complete live dev policy')
    p.add_argument('--brief-receipt', metavar='NEW_FILE', type=Path,
                   help='live project gate only: save full result once and print compact verdict/evidence')
    dep = p.add_mutually_exclusive_group()
    dep.add_argument('--require-dependency-submission', dest='dependencies', action='store_true',
                     help='require the path-filtered Gradle job (safe default)')
    dep.add_argument('--dependency-paths-unchanged', dest='dependencies', action='store_false',
                     help='caller verified the entire pushed range does not match dependency-submission paths')
    p.set_defaults(dependencies=True)
    p.add_argument('--public-api', action='store_true', help='use unauthenticated GitHub REST GET instead of gh')
    a = p.parse_args()
    if not re.fullmatch(r'[0-9a-f]{40}', a.sha):
        p.error('full SHA required')
    if a.brief_receipt and (not a.project_gate or a.input_json):
        p.error('--brief-receipt requires a live --project-gate')
    try:
        if a.brief_receipt and os.path.lexists(a.brief_receipt):
            raise FileExistsError('receipt already exists; choose a new path')
        if a.input_json:
            report = summarize(json.loads(a.input_json.read_text(encoding='utf-8')), a.sha)
        else:
            check(re.fullmatch(r'[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+', a.repo)
                  and all(x not in {'.', '..'} for x in a.repo.split('/')), 'invalid repository')
            if a.project_gate:
                check(a.repo == REPO, 'dev workflow IDs belong to ' + REPO)
            def get(endpoint):
                path = 'repos/' + a.repo + '/' + endpoint
                if a.public_api:
                    req = Request('https://api.github.com/' + path, headers={'User-Agent': 'nicoid-ci-readonly'})
                    with urlopen(req, timeout=30) as f:
                        return json.load(f)
                return json.loads(subprocess.check_output(['gh', 'api', '--hostname', 'github.com',
                    '--method', 'GET', path], text=True, timeout=60))
            if a.project_gate:
                report = live(get, a.sha, a.dependencies)
            else:
                # Preserve arbitrary repository/branch/event inspection, but not an
                # implicit pass inferred from whatever happened to appear in a list.
                runs = items(get, 'actions/runs', 'workflow_runs', {'head_sha': a.sha})
                check(all(r['head_sha'] == a.sha for r in runs), 'unexpected head SHA')
                report = {'sha': a.sha, 'historical_snapshot': False, 'project_checks_verified': False,
                          'required_checks_verified': False, 'all_returned_success': bool(runs) and all(map(green, runs)),
                          'runs': [{k:r[k] for k in ('id', 'workflow_id', 'name', 'run_attempt',
                              'head_branch', 'event', 'status', 'conclusion', 'html_url')} for r in runs]}
        rendered = output(report, a.brief_receipt)
    except (KeyError, TypeError, OSError, ValueError, subprocess.SubprocessError) as exc:
        p.exit(2, f'CI summary unavailable: {exc}\n')
    print(rendered)
    return 0 if a.project_gate and report['project_checks_verified'] else 1


if __name__ == '__main__':
    raise SystemExit(main())
