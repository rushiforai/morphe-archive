import importlib.util
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'tools'))
spec = importlib.util.spec_from_file_location('inspect_merge_requests', ROOT / 'tools' / 'inspect_merge_requests.py')
m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m)
SHA='a'*40
MR={'iid': 1, 'state': 'merged', 'source_branch':'dev', 'target_branch':'main',
    'source_project_id':10, 'target_project_id':10, 'merge_commit_sha':SHA, 'squash_commit_sha':None}

class InspectionTests(unittest.TestCase):
    def test_eligible(self):
        x=m.inspect(10,SHA,'secret',lambda *args: ([MR],''))
        self.assertTrue(x['candidate_eligible_by_identity']); self.assertEqual(x['matching_merge_request_iid'],1)
        self.assertNotIn('secret',str(x))
    def test_no_match_is_not_eligible(self):
        self.assertFalse(m.inspect(10,SHA,None,lambda *args:([],''))['candidate_eligible_by_identity'])
    def test_pagination(self):
        def fetch(project,page,token): return ([], '2') if page==1 else ([MR], '')
        self.assertTrue(m.inspect(10,SHA,None,fetch)['candidate_eligible_by_identity'])
    def test_invalid_pagination_rejected(self):
        for val in (None, '3', 'https://evil.example'):
            with self.assertRaises(ValueError): m.inspect(10,SHA,None,lambda *args:([],val))
    def test_pagination_limit_rejected(self):
        with self.assertRaisesRegex(ValueError,'limit'):
            m.inspect(10,SHA,None,lambda project,page,token:([],str(page+1)))
    def test_ambiguous_rejected(self):
        with self.assertRaisesRegex(ValueError,'ambiguous'):
            m.inspect(10,SHA,None,lambda *args:([MR,dict(MR,iid=2)],''))
    def test_malformed_match_rejected(self):
        with self.assertRaisesRegex(ValueError,'IID'):
            m.inspect(10,SHA,None,lambda *args:([dict(MR,iid=None)],''))
    def test_bad_records_rejected(self):
        for records in ({}, [None]):
            with self.assertRaises(ValueError): m.inspect(10,SHA,None,lambda *args:(records,''))
    def test_invalid_input(self):
        with self.assertRaises(ValueError): m.inspect(10,'abc',None,lambda *args:([],''))
        with self.assertRaises(ValueError): m.inspect(0,SHA,None,lambda *args:([],''))

if __name__=='__main__': unittest.main()
