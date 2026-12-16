import importlib.util,os,unittest
os.environ.setdefault("PUBLIC_REPO","owner/repo")
os.environ.setdefault("PRIVATE_REPO","owner/private")
os.environ.setdefault("GITHUB_TOKEN","test")
os.environ.setdefault("PRIVATE_TOKEN","test")
s=importlib.util.spec_from_file_location("checker",".github/scripts/check_updates.py")
m=importlib.util.module_from_spec(s);s.loader.exec_module(m)
class Tests(unittest.TestCase):
 def test_patch_change(self):self.assertEqual(m.compare("1.2.3","1.2.4"),1)
 def test_downgrade(self):self.assertEqual(m.compare("2.0","1.9"),-1)
 def test_build_number(self):self.assertEqual(m.compare("build-1031","build-1032"),1)
 def test_date_version(self):self.assertEqual(m.compare("20261201","20261202"),1)
 def test_equal_padding(self):self.assertEqual(m.compare("4.2","4.2.0"),0)
if __name__=="__main__":unittest.main()
