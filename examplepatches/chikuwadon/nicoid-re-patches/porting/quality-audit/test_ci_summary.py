import copy
import hashlib
import io
import json
import tempfile
from contextlib import redirect_stdout, redirect_stderr
from pathlib import Path
from unittest.mock import patch
import unittest
from urllib.parse import parse_qs, urlsplit
from ci_summary import CODEQL, DEPENDENCIES, DEV, PRIVATE, items, live, main

SHA = 'b' * 40


class Api:
    def __init__(self):
        self.runs, self.jobs = [], {}
        for n, w in enumerate((PRIVATE, CODEQL), 1):
            self.add(n, w)

    def add(self, n, w):
        filename, names = DEV[w]
        r = dict(id=n, run_attempt=1, workflow_id=w, name=filename,
                 path='.github/workflows/'+filename, status='completed', conclusion='success',
                 html_url='https://github.com/example/actions/runs/'+str(n), event='push',
                 head_sha=SHA, head_branch='dev', run_number=n)
        self.runs.append(r)
        self.jobs[n, 1] = [dict(id=n*100+i, run_id=n, run_attempt=1, head_sha=SHA,
                         name=name, status='completed', conclusion='success')
                         for i, name in enumerate(names)]
        return r

    def __call__(self, url):
        addr = urlsplit(url)
        parts = addr.path.split('/')
        if addr.query:
            page = int(parse_qs(addr.query)['page'][0])
            if len(parts) == 2:
                key, rows = 'workflow_runs', self.runs
            else:
                key, rows = 'jobs', self.jobs[int(parts[2]), int(parts[4])]
            return {key: rows[100*(page-1):100*page], 'total_count': len(rows)}
        return next(r for r in self.runs if r['id'] == int(parts[2]))


class Status(unittest.TestCase):
    def test_live_scope(self):
        api = Api()
        self.assertTrue(live(api, SHA, False)['project_checks_verified'])
        self.assertFalse(live(api, SHA, False)['required_checks_verified'])
        self.assertFalse(live(api, SHA)['project_checks_verified'])
        api.add(3, DEPENDENCIES)
        self.assertTrue(live(api, SHA)['project_checks_verified'])
        api.jobs[3, 1] = []
        with self.assertRaisesRegex(ValueError, 'no job evidence'):
            live(api, SHA)
        api.runs.clear()
        self.assertEqual(live(api, SHA, False)['missing_workflows'], sorted((PRIVATE, CODEQL)))

    def test_pagination_latest_run_and_scope(self):
        api = Api()
        for i in range(3, 105):
            api.add(i, CODEQL)
        api.runs[1]['conclusion'] = 'failure'
        r = live(api, SHA, False)
        self.assertTrue(r['project_checks_verified'])
        self.assertEqual(r['runs'][-1]['id'], 104)
        for state, result in [('queued', None), ('in_progress', None), ('completed', 'failure'),
                              ('completed', 'cancelled'), ('completed', 'skipped')]:
            api.runs[-1].update(status=state, conclusion=result)
            self.assertFalse(live(api, SHA, False)['project_checks_verified'])

    def test_partial_attempt(self):
        api = Api()
        old = api.jobs[1, 1][0]
        api.runs[0]['run_attempt'] = 2
        new = dict(old, run_attempt=2, id=9999)
        api.jobs[1, 2] = [new]
        old['conclusion'] = 'failure'
        self.assertTrue(live(api, SHA, False)['project_checks_verified'])
        old['conclusion'] = 'success'
        for state in ['failure', 'skipped', 'cancelled']:
            new['conclusion'] = state
            self.assertFalse(live(api, SHA, False)['project_checks_verified'])
        api.jobs[1, 1].pop()
        self.assertTrue(live(api, SHA, False)['runs'][0]['missing_jobs'])

    def test_job_and_run_binding(self):
        for where, field, value in [('job', 'run_id', 22), ('job', 'run_attempt', 2),
                ('job', 'head_sha', 'x'), ('run', 'head_sha', 'x'), ('run', 'event', 'schedule'),
                ('run', 'head_branch', 'another'), ('run', 'path', 'substitute')]:
            api = Api()
            (api.runs[0] if where == 'run' else api.jobs[1, 1][0])[field] = value
            with self.subTest(field=field), self.assertRaises(ValueError):
                live(api, SHA, False)
        api = Api()
        api.jobs[1, 1].append(dict(api.jobs[1, 1][0], id=777))
        with self.assertRaisesRegex(ValueError, 'ambiguous job'):
            live(api, SHA, False)

    def test_denial_gap_and_changed_observation(self):
        def denied(_):
            raise PermissionError('403')
        with self.assertRaises(PermissionError):
            live(denied, SHA)
        with self.assertRaises(ValueError):
            items(lambda _: {'total_count': 101, 'jobs': []}, 'jobs', 'jobs')
        api = Api()
        def moving(url):
            result = copy.deepcopy(api(url))
            if '?' not in url:
                result['run_attempt'] += 1
            return result
        with self.assertRaisesRegex(ValueError, 'changed'):
            live(moving, SHA)


class BriefReceipt(unittest.TestCase):
    def invoke(self, api, *opts):
        calls, stdout, stderr = [], io.StringIO(), io.StringIO()
        def gh(args, **kwargs):
            self.assertEqual(args[:6], ['gh', 'api', '--hostname', 'github.com', '--method', 'GET'])
            endpoint = args[6].split('/nicoid-re-patches/', 1)[1]
            calls.append(endpoint)
            return json.dumps(api(endpoint))
        with patch('sys.argv', ['ci_summary.py', SHA, *opts]), patch('subprocess.check_output', gh), \
             redirect_stdout(stdout), redirect_stderr(stderr):
            try:
                rc = main()
            except SystemExit as exc:
                rc = exc.code
        return rc, stdout.getvalue(), calls

    def test_exact_receipt_same_fetches_and_exit(self):
        with tempfile.TemporaryDirectory() as tmp:
            for case in ('ok', 'missing_flow', 'missing_job', 'fail', 'queued', 'inherited', 'unknown'):
                with self.subTest(case=case):
                    api = Api()
                    if case != 'missing_flow':
                        api.add(3, DEPENDENCIES)
                    if case == 'missing_job':
                        api.jobs[1, 1].pop()
                    if case == 'fail':
                        api.jobs[1, 1][0]['conclusion'] = 'failure'
                    if case == 'queued':
                        api.runs[0].update(status='in_progress', conclusion=None)
                    if case == 'inherited':
                        api.runs[0]['run_attempt'] = 2
                        api.jobs[1, 2] = [dict(api.jobs[1, 1][0], run_attempt=2, id=42)]
                    if case == 'unknown':
                        api.runs.append(dict(api.runs[0], id=23, workflow_id=777, conclusion='failure'))
                    a, detail, calls = self.invoke(api, '--project-gate')
                    dest = Path(tmp)/case
                    b, display, news = self.invoke(api, '--project-gate', '--brief-receipt', str(dest))
                    self.assertEqual(a, int(case not in ('ok', 'inherited')))
                    self.assertEqual((a, calls, detail.encode()), (b, news, dest.read_bytes()))
                    short, full = json.loads(display), json.loads(detail)
                    self.assertFalse(short['required_checks_verified'])
                    self.assertEqual(short['project_checks_verified'], full['project_checks_verified'])
                    self.assertEqual(short['receipt_sha256'], hashlib.sha256(detail.encode()).hexdigest())
                    self.assertEqual(short['missing_workflows'], full['missing_workflows'])
                    self.assertEqual(len(short['runs']), len(full['runs']))
                    for x, y in zip(short['runs'], full['runs']):
                        for k in ('id', 'run_attempt', 'workflow_id', 'status', 'conclusion'):
                            self.assertEqual(x[k], y[k])
                        if 'jobs' not in y:
                            self.assertNotIn('jobs_ok', x)
                            continue
                        bad = {k:j for k,j in y['jobs'].items() if j['conclusion'] != 'success'}
                        self.assertEqual(x.get('jobs_not_green', {}), bad)
                        self.assertEqual(x.get('missing_jobs', []), y['missing_jobs'])
                        self.assertEqual(x['jobs_expected'], len(DEV[x['workflow_id']][1]))
                        self.assertEqual(x['jobs_ok'], len(y['jobs']) - len(bad))
                    if case == 'inherited':
                        self.assertEqual(short['runs'][0]['jobs_inherited'], 5)

    def test_no_historical_or_incomplete_gate(self):
        with tempfile.TemporaryDirectory() as tmp:
            dest = Path(tmp)/'one.json'
            for opts in ((), ('--input-json', 'unused', '--project-gate')):
                self.assertEqual(self.invoke(Api(), '--brief-receipt', str(dest), *opts), (2, '', []))
            api = Api()
            api.jobs[1, 1] = []
            rc, msg, _ = self.invoke(api, '--project-gate', '--brief-receipt', str(dest))
            self.assertEqual((rc, msg, dest.exists()), (2, '', False))
            dest.write_bytes(b'existing')
            self.assertEqual(self.invoke(Api(), '--project-gate', '--brief-receipt', str(dest)), (2, '', []))
            self.assertEqual(dest.read_bytes(), b'existing')


if __name__ == '__main__':
    unittest.main()
