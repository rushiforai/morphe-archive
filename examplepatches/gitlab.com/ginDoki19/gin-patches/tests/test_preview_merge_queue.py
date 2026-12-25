import importlib.util
from pathlib import Path
import sys
import unittest
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'tools'))
spec=importlib.util.spec_from_file_location('preview_merge_queue',ROOT/'tools'/'preview_merge_queue.py');m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)

class PreviewTests(unittest.TestCase):
    def test_oldest_selected(self):
        events=[{'sequence':i,'iid':i,'merge_commit':format(i,'040x'),'eligible':True,'state':'pending'} for i in (1,2)]
        r=m.preview({'mode':'read-only merge order preview','eligible_merges':events,'unmatched_first_parent_commits':[]})
        self.assertEqual(r['simulation']['merge_request_iid'],1);self.assertIn('Hypothetical',r['notice'])
    def test_no_events(self):
        self.assertEqual(m.preview({'mode':'read-only merge order preview','eligible_merges':[]})['simulation']['action'],'nothing_pending')
    def test_wrong_report_rejected(self):
        with self.assertRaises(ValueError):m.preview({'eligible_merges':[]})
    def test_started_event_rejected(self):
        with self.assertRaises(ValueError):m.preview({'mode':'read-only merge order preview','eligible_merges':[{'sequence':1,'iid':1,'merge_commit':'a'*40,'eligible':True,'state':'complete'}]})

if __name__=='__main__':unittest.main()
