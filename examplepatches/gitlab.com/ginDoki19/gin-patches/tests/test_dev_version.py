import sys,unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'tools'))
from semantic_prepare import replace_version
class DevVersion(unittest.TestCase):
 def test_first_dev(self):self.assertEqual(replace_version('version = 0.1.2\n','0.1.3-dev.1'),'version = 0.1.3-dev.1\n')
 def test_next_dev(self):self.assertEqual(replace_version('version=0.1.3-dev.1\n','0.1.3-dev.2'),'version=0.1.3-dev.2\n')
 def test_stable_promotion(self):self.assertEqual(replace_version('version=0.1.3-dev.2\n','0.1.3'),'version=0.1.3\n')
 def test_older_rejected(self):
  with self.assertRaises(ValueError):replace_version('version=0.1.3\n','0.1.3-dev.2')
if __name__=='__main__':unittest.main()
