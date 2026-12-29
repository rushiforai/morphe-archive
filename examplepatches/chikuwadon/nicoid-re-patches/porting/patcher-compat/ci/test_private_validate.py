"""The required private matrix cannot pass a failed or unfinished source gate."""
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest.mock import patch, MagicMock
from types import SimpleNamespace
import os
import unittest
import private_validate as v
import canary

class ValidateTests(unittest.TestCase):
    def exercise(self,stage):
        with TemporaryDirectory() as t:
            root=Path(t);tmp=root/'runner';tmp.mkdir()
            java=root/'jdk';(java/'bin').mkdir(parents=True);(java/'bin/java').touch()
            cand=root/'patches/build/libs/patches-9.8.7-dev.1.mpp';cand.parent.mkdir(parents=True)
            pin=v.current.hashlib.sha256(b'test MPP').hexdigest()
            c={'version':'9.8.7-dev.1','sha256':pin,'published_output_bytes':None}
            receipt=tmp/'verified-canonical-compat.sha256';ready=tmp/'current-candidate.ready'
            fake=MagicMock();fake.pid=123;fake.poll.return_value=None
            def wait(**kw):
                self.assertEqual(ready.read_text(),pin+'\n')
                fake.poll.return_value=0
                return int(stage=='hosts')
            fake.wait.side_effect=wait
            def run(argv,**k):
                self.assertNotIn('NICOID_PATCHER_METADATA_TOKEN',k['env'])
                self.assertFalse(ready.exists());self.assertFalse(receipt.exists())
                if '--build' in argv:
                    self.assertEqual(k['env']['JAVA_HOME'],str(java))
                    if stage=='source':raise RuntimeError('source failed')
                    cand.write_bytes(b'test MPP')
                elif stage=='runtime':raise RuntimeError('runtime failed')
            def popen(argv,**k):
                self.assertIn('--ready-file',argv);self.assertIn('--mode',argv)
                self.assertIn('full',argv);self.assertFalse(cand.exists())
                self.assertEqual(k['env']['NICOID_PATCHER_METADATA_TOKEN'],'fixture')
                return fake
            def kill(*args):fake.poll.return_value=-15;fake.wait.side_effect=None
            with patch.object(v,'ROOT',root),patch.object(v.current,'load',return_value=(c,None,None)), \
                 patch.object(v.subprocess,'run',side_effect=run),patch.object(v.subprocess,'Popen',side_effect=popen), \
                 patch.object(v.os,'killpg',side_effect=kill),patch.dict(os.environ,{'JAVA_HOME_21_X64':str(java),'NICOID_PATCHER_METADATA_TOKEN':'fixture'}):
                if stage:
                    with self.assertRaises((RuntimeError,ValueError)):v.invoke(tmp)
                    self.assertFalse(receipt.exists())
                else:
                    v.invoke(tmp);self.assertTrue(receipt.read_text().startswith(pin+'  patches/'))
            if stage in ('source','runtime'):self.assertFalse(ready.exists())
    def test_success_after_regressions(self):self.exercise(None)
    def test_source_failure(self):self.exercise('source')
    def test_actual_regression_failure(self):self.exercise('runtime')
    def test_host_failure(self):self.exercise('hosts')

    def test_readiness_identity(self):
        with TemporaryDirectory() as t:
            path=Path(t)/'ready';pin='a'*64
            with self.assertRaisesRegex(ValueError,'timed out'):canary.await_ready(path,pin,timeout=0)
            path.write_text(pin+'\n');canary.await_ready(path,pin,timeout=0)
            path.write_text('b'*64+'\n')
            with self.assertRaisesRegex(ValueError,'invalid private'):canary.await_ready(path,pin,timeout=0)
            link=Path(t)/'link';link.symlink_to(path)
            with self.assertRaisesRegex(ValueError,'unsafe'):canary.await_ready(link,pin,timeout=0)

if __name__=='__main__':unittest.main()
