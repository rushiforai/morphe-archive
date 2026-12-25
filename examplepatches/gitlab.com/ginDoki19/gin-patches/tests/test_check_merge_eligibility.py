import importlib.util
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('check_merge_eligibility', ROOT / 'tools' / 'check_merge_eligibility.py')
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
SHA = 'a' * 40

class EligibilityTests(unittest.TestCase):
    def setUp(self):
        self.mr = {'iid': 4, 'state': 'merged', 'source_branch': 'dev', 'target_branch': 'main',
                   'source_project_id': 10, 'target_project_id': 10,
                   'merge_commit_sha': SHA, 'squash_commit_sha': None}
    def run_check(self, records=None):
        return m.check(10, SHA, [self.mr] if records is None else records)
    def test_merged_request(self):
        self.assertEqual(self.run_check()['merge_request_iid'], 4)
    def test_squash(self):
        self.mr.update(merge_commit_sha=None, squash_commit_sha=SHA)
        self.assertEqual(self.run_check()['merge_request_iid'], 4)
    def test_wrong_state_or_branch_or_project_rejected(self):
        for k, v in [('state', 'opened'), ('source_branch', 'other'), ('target_branch', 'dev'),
                     ('source_project_id', 11), ('target_project_id', 11), ('merge_commit_sha', 'b'*40)]:
            original = self.mr[k]; self.mr[k] = v
            with self.assertRaisesRegex(ValueError, 'exactly one'): self.run_check()
            self.mr[k] = original
    def test_squash_parent_not_merge_result(self):
        self.mr.update(merge_commit_sha="b" * 40, squash_commit_sha=SHA)
        with self.assertRaisesRegex(ValueError, "exactly one"): self.run_check()
    def test_duplicate_match_rejected(self):
        with self.assertRaisesRegex(ValueError, 'exactly one'): self.run_check([self.mr, dict(self.mr, iid=5)])
    def test_direct_push_no_mr(self):
        with self.assertRaisesRegex(ValueError, 'exactly one'): self.run_check([])
    def test_bad_iid(self):
        self.mr['iid'] = True
        with self.assertRaisesRegex(ValueError, 'IID'): self.run_check()
    def test_invalid_sha(self):
        with self.assertRaisesRegex(ValueError, 'full lowercase'): m.check(10, 'abc', [self.mr])
    def test_invalid_input(self):
        with self.assertRaises(ValueError): m.check(10, SHA, {})
        with self.assertRaises(ValueError): m.check(True, SHA, [self.mr])
    def test_output_is_not_authorization(self):
        self.assertIn('not publication authorization', self.run_check()['notice'])

if __name__ == '__main__': unittest.main()
