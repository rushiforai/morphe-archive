import sys,unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'tools'))
from eligible_merge import matches,PROJECT
class Eligible(unittest.TestCase):
 def setUp(self):self.sha='a'*40;self.mr={'iid':3,'state':'merged','source_branch':'dev','target_branch':'main','source_project_id':PROJECT,'target_project_id':PROJECT,'merge_commit_sha':self.sha}
 def check(self,items):return matches(items,self.sha,'dev','main')
 def test_match(self):self.assertEqual(self.check([self.mr]),3)
 def test_no_mr(self):self.assertIsNone(self.check([]))
 def test_fork_excluded(self):self.mr['source_project_id']=1;self.assertIsNone(self.check([self.mr]))
 def test_squash(self):self.mr['merge_commit_sha']=None;self.mr['squash_commit_sha']=self.sha;self.assertEqual(self.check([self.mr]),3)
 def test_duplicates_rejected(self):
  with self.assertRaises(ValueError):self.check([self.mr,self.mr])
if __name__=='__main__':unittest.main()
