"""CI hash, pinned test JAR and mirror/cache behavior without external access."""
import contextlib,hashlib,io,shutil,tempfile,unittest
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import patch
import zipfile
import ci_file_hash as hashes
import fetch_ci_test_jar as jars
import prefetch_live_tools as live


class Inputs(unittest.TestCase):
    def test_stream_sizes(self):
        with tempfile.TemporaryDirectory() as d:
            f=Path(d)/"bytes"
            for size in (0,1,262143,262144,262145,786440):
                data=bytes(range(250))*(size//250)+bytes(range(size%250))
                f.write_bytes(data)
                self.assertEqual(hashes.sha256_path(f),hashlib.sha256(data).hexdigest())

    def test_fixture_integrity_and_atomic_verified_copy(self):
        with tempfile.TemporaryDirectory() as d:
            root=Path(d); src=root/"fixture.jar"; rel="test/fixture-1.jar"; entry="test/Member"; dest=root/"target.jar"
            with zipfile.ZipFile(src,"w") as z: z.writestr(entry,b"functional test data")
            pin=hashes.sha256_path(src)
            self.assertTrue(jars.valid(src,entry,pin))
            self.assertFalse(jars.valid(src,entry,"0"*64))
            self.assertFalse(jars.valid(src,"missing",pin))
            self.assertFalse(jars.valid(root/"not-a-file",entry,pin))
            calls=[]
            def curl(args,**kwargs):
                calls.append(args[-3]);shutil.copyfile(src,Path(args[-1]));return SimpleNamespace(returncode=0)
            with patch.dict(jars.ARTIFACTS,{rel:(entry,pin)}),patch.object(jars.tempfile,"gettempdir",return_value=str(root)),patch.object(jars.subprocess,"run",side_effect=curl),contextlib.redirect_stdout(io.StringIO()):
                jars.fetch(rel,dest);jars.fetch(rel,dest)
                self.assertEqual(dest.read_bytes(),src.read_bytes())
                self.assertEqual(len(calls),1)
            with patch.dict(jars.ARTIFACTS,{rel:(entry,"0"*64)}),patch.object(jars.tempfile,"gettempdir",return_value=str(root)),patch.object(jars.subprocess,"run",side_effect=curl),contextlib.redirect_stdout(io.StringIO()):
                with self.assertRaises(SystemExit):jars.fetch(rel,dest)
            self.assertEqual(dest.read_bytes(),src.read_bytes())

    def test_pinned_tool_read(self):
        with tempfile.TemporaryDirectory() as d:
            f=Path(d)/"cached";f.write_bytes(b"known tool");pin=hashes.sha256_path(f)
            with patch.object(live.subprocess,"run",side_effect=AssertionError("network on cache hit")):
                live.fetch((f,live.MIRRORS[0]+"x",pin))

if __name__=="__main__":unittest.main()
