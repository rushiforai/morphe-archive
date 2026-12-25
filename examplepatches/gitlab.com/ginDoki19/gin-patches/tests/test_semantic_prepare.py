import importlib.util
import json
import os
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'tools'))
spec=importlib.util.spec_from_file_location('semantic_prepare',ROOT/'tools'/'semantic_prepare.py');m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)

class PrepareTests(unittest.TestCase):
    def setUp(self):
        self.env_patch=patch.dict(os.environ, {'CI_COMMIT_BRANCH':'main'});self.env_patch.start()
        self.tmp=tempfile.TemporaryDirectory();self.previous=os.getcwd();os.chdir(self.tmp.name)
        Path('gradle.properties').write_text('version = 0.1.1\n',encoding='utf8')
    def tearDown(self):os.chdir(self.previous);self.tmp.cleanup();self.env_patch.stop()
    def fake_build(self,*args,**kwargs):
        p=Path('patches/build/libs/patches-0.1.2.mpp');p.parent.mkdir(parents=True)
        with ZipFile(p,'w') as z:z.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\nVersion: 0.1.2\n\n')
        Path('patches-list.json').write_text(json.dumps({'version':'0.1.2','patches':[{'name':'Example'}]}),encoding='utf8')
    def test_prepare_version_and_metadata(self):
        with patch.object(sys,'argv',['semantic_prepare.py','0.1.2']),patch.object(m.subprocess,'run',self.fake_build),patch.object(m,'refresh_readme') as refresh:m.main()
        refresh.assert_called_once()
        data=json.loads(Path('patches-bundle.json').read_text(encoding='utf8'))
        self.assertEqual(data['version'],'0.1.2');self.assertIn('/0.1.2/patches-0.1.2.mpp',data['download_url'])
    def test_invalid_version_rejected_before_writes(self):
        with patch.object(sys,'argv',['semantic_prepare.py','0.1.2-dev.1']):
            with self.assertRaises(ValueError):m.main()
        self.assertEqual(Path('gradle.properties').read_text(encoding='utf8'),'version = 0.1.1\n')

if __name__=='__main__':unittest.main()
