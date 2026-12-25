import importlib.util
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'tools'))
spec=importlib.util.spec_from_file_location('inspect_merge_order',ROOT/'tools'/'inspect_merge_order.py');m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)

class HistoryTests(unittest.TestCase):
    def git(self,*args): return subprocess.check_output(['git','-C',str(self.repo),*args],stderr=subprocess.PIPE).decode().strip()
    def commit(self,name):
        (self.repo/'file').write_text(name,encoding='utf8');self.git('add','file');self.git('commit','-qm',name);return self.git('rev-parse','HEAD')
    def setUp(self):
        self.tmp=tempfile.TemporaryDirectory(); self.repo=Path(self.tmp.name); self.git('init','-q');self.git('config','user.name','Test');self.git('config','user.email','test@example.invalid')
        self.base=self.commit('base');self.one=self.commit('first');self.two=self.commit('second')
    def tearDown(self):self.tmp.cleanup()
    def mr(self,i,sha):return {'iid':i,'state':'merged','source_branch':'dev','target_branch':'main','source_project_id':10,'target_project_id':10,'merge_commit_sha':sha,'squash_commit_sha':None}
    def test_history_order_not_iid_order(self):
        r=m.order(self.repo,self.base,self.two,10,[self.mr(2,self.one),self.mr(1,self.two)])
        self.assertEqual([x['iid'] for x in r['eligible_merges']],[2,1])
    def test_unmatched_reported(self):
        r=m.order(self.repo,self.base,self.two,10,[self.mr(1,self.two)])
        self.assertEqual(r['unmatched_first_parent_commits'],[self.one])
    def test_empty(self):self.assertEqual(m.order(self.repo,self.two,self.two,10,[])['eligible_merges'],[])
    def test_baseline_not_first_parent(self):
        self.git('checkout','-qb','other',self.base);(self.repo/'side').write_text('side',encoding='utf8');self.git('add','side');self.git('commit','-qm','side');side=self.git('rev-parse','HEAD');self.git('checkout','-q','-');
        self.git('merge','--no-ff','-qm','merge','other');head=self.git('rev-parse','HEAD')
        with self.assertRaisesRegex(ValueError,'first-parent'):m.order(self.repo,side,head,10,[])
    def test_ambiguous(self):
        with self.assertRaisesRegex(ValueError,'ambiguous'):m.order(self.repo,self.base,self.two,10,[self.mr(1,self.one),self.mr(2,self.one)])
    def test_invalid_sha(self):
        with self.assertRaisesRegex(ValueError,'full commit'):m.order(self.repo,'abc',self.two,10,[])
    def test_shallow_fails(self):
        (self.repo/'.git'/'shallow').write_text(self.base+'\n',encoding='ascii')
        with self.assertRaisesRegex(ValueError,'shallow'):m.order(self.repo,self.base,self.two,10,[])
    def test_fetch_pages(self):
        old=m.get_page
        try:
            m.get_page=lambda project,page,token: ([self.mr(page,self.one)],'2' if page==1 else '')
            self.assertEqual(len(m.fetch_records(10,'secret')),2)
        finally:m.get_page=old
    def test_bad_pagination(self):
        old=m.get_page
        try:
            m.get_page=lambda *args:([], '3')
            with self.assertRaisesRegex(ValueError,'pagination'):m.fetch_records(10,None)
        finally:m.get_page=old

if __name__=='__main__':unittest.main()
