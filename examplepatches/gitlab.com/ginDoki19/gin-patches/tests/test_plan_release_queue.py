import importlib.util
from pathlib import Path
import unittest
ROOT=Path(__file__).resolve().parents[1]
spec=importlib.util.spec_from_file_location('plan_release_queue',ROOT/'tools'/'plan_release_queue.py')
m=importlib.util.module_from_spec(spec); spec.loader.exec_module(m)

def event(i, state='pending', version=None):
    x={'iid': i, 'sequence': i, 'merge_commit': format(i,'040x'), 'eligible': True, 'state':state}
    if state != 'pending': x.update(version=version or '0.1.'+str(i), bundle_sha256=format(i,'064x'), prepared_commit=format(i+100,'040x'))
    return x

def snap(*events): return {'evidence_complete':True,'events':list(events)}

class QueueTests(unittest.TestCase):
    def test_empty(self): self.assertEqual(m.plan(snap())['action'],'nothing_pending')
    def test_oldest_pending_first(self):
        r=m.plan(snap(event(1),event(2))); self.assertEqual((r['merge_request_iid'],r['blocked_later_events']),(1,1))
    def test_complete_then_pending(self):
        self.assertEqual(m.plan(snap(event(1,'complete'),event(2)))['merge_request_iid'],2)
    def test_partial_must_reconcile(self):
        self.assertEqual(m.plan(snap(event(1,'partial'),event(2)))['action'],'reconcile_existing_release_before_resuming')
    def test_prepared_must_verify(self):
        self.assertEqual(m.plan(snap(event(1,'prepared')))['action'],'verify_preserved_candidate_before_resuming')
    def test_conflict_stops(self):
        self.assertEqual(m.plan(snap(event(1,'conflict'),event(2)))['action'],'stop_for_manual_investigation')
    def test_later_started_rejected(self):
        with self.assertRaisesRegex(ValueError,'later release'): m.plan(snap(event(1,'partial'),event(2,'complete')))
    def test_duplicate_or_unsorted(self):
        for events in ((event(1),event(1)),(event(2),event(1))):
            with self.assertRaises(ValueError): m.plan(snap(*events))
    def test_duplicate_sha(self):
        a,b=event(1),event(2);b['merge_commit']=a['merge_commit']
        with self.assertRaisesRegex(ValueError,'merge commit'): m.plan(snap(a,b))
    def test_incomplete_evidence(self):
        with self.assertRaisesRegex(ValueError,'evidence'): m.plan({'evidence_complete':False,'events':[]})
    def test_ineligible_rejected(self):
        e=event(1); e['eligible']=False
        with self.assertRaisesRegex(ValueError,'eligible'): m.plan(snap(e))
    def test_missing_preserved_artifacts(self):
        for key in ('bundle_sha256','prepared_commit'):
            e=event(1,'partial');e.pop(key)
            with self.assertRaises(ValueError):m.plan(snap(e))
    def test_version_order(self):
        with self.assertRaisesRegex(ValueError,'versions must increase'):
            m.plan(snap(event(1,'complete','0.1.2'),event(2,'complete','0.1.1')))
    def test_pending_with_hash_rejected(self):
        e=event(1);e['bundle_sha256']='a'*64
        with self.assertRaisesRegex(ValueError,'pending event'):m.plan(snap(e))
    def test_output_is_not_authorization(self):
        self.assertIn('not independently verified',m.plan(snap(event(1)))['notice'])

if __name__=='__main__':unittest.main()
