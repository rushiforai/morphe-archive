"""Archive metadata equivalence and fail-closed intermediate lifecycle."""
import tempfile
from pathlib import Path
from types import SimpleNamespace
import unittest
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED, ZIP_STORED

from staged_entries import EntryStage, compose_raw


class IntermediateTest(unittest.TestCase):
    def test_exact_archive(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp)
            base = work/'base.mpp'
            intermediate = work/'cache.mpp'
            def copy_archive(factory, old, new, changes):
                with factory(old) as src, factory(new, 'x') as dst:
                    dst.comment = src.comment
                    for info in src.infolist():
                        data = changes.get(info.filename)
                        dst.writestr(info, src.read(info) if data is None else data, compresslevel=9)
            with ZipFile(base, 'x') as z:
                z.comment = b'locked comment'
                for name, compression in (('stored',ZIP_STORED), ('compressed',ZIP_DEFLATED), ('日本語',ZIP_DEFLATED)):
                    i = ZipInfo(name, (2020,1,1,0,0,0))
                    i.compress_type = compression
                    i.comment = b'entry comment'
                    i.extra = b'\xfe\xca\x00\x00'
                    i.external_attr = 0o600 << 16
                    z.writestr(i,b'payload' * 4)
            parent = SimpleNamespace(ZipFile=ZipFile)
            recipe = SimpleNamespace(ZipFile=ZipFile, prior=parent)
            recipe.raw = lambda cache, base, work, out: (
                copy_archive(parent.ZipFile,base,intermediate,{'stored':b'change one'}),
                copy_archive(recipe.ZipFile,intermediate,out,{'compressed':b'change two'}))
            expected = work/'expected.mpp'
            actual = work/'actual.mpp'
            recipe.raw(work,base,work,expected)
            intermediate.unlink()
            compose_raw(recipe,work,base,work,actual)
            self.assertEqual(expected.read_bytes(),actual.read_bytes())
            self.assertFalse(intermediate.exists())
            self.assertIs(recipe.ZipFile,ZipFile)
            self.assertIs(parent.ZipFile,ZipFile)

    def test_invalid_operation(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp)/'cache.mpp'
            stage=EntryStage(path)
            with self.assertRaises(ValueError):
                stage.open(path)
            with stage.open(path,'x'):
                stage.writestr(ZipInfo('a'),b'data',compresslevel=9)
                with self.assertRaises(ValueError):
                    stage.writestr(ZipInfo('a'),b'duplicate',compresslevel=9)
            with stage.open(path):
                self.assertEqual(stage.read('a'),b'data')
            with self.assertRaises(ValueError):
                stage.open(path)
            self.assertFalse(path.exists())

    def test_restore_on_error(self):
        with tempfile.TemporaryDirectory() as tmp:
            prior=SimpleNamespace(ZipFile=ZipFile)
            def fail(*_):
                raise RuntimeError('mutation failed')
            recipe=SimpleNamespace(ZipFile=ZipFile,prior=prior,raw=fail)
            with self.assertRaises(RuntimeError):
                compose_raw(recipe,Path(tmp),None,Path(tmp),None)
            self.assertIs(recipe.ZipFile,ZipFile)
            self.assertIs(prior.ZipFile,ZipFile)


if __name__ == '__main__':
    unittest.main()
