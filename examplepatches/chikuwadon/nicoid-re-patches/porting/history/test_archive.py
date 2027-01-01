"""Offline regression tests, including a shallow/absent or tampered historical input."""
import hashlib
import json
import os
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

import archive

A="porting/revisions/v0.0.1/pin.mpp"
B="porting/revisions/v0.0.1/overlays"
ORIGINAL=b"approved bytes\0"
TREE_DATA=b"locked source\n"


def git(root,*args):
    return subprocess.check_output(["git","-C",str(root),*args],stderr=subprocess.PIPE).decode().strip()


class RestoreTest(unittest.TestCase):
    def setUp(self):
        self.work=tempfile.TemporaryDirectory()
        self.addCleanup(self.work.cleanup)
        self.root=Path(self.work.name)/"repo";self.root.mkdir()
        git(self.root,"init","-q")
        git(self.root,"config","user.email","fixture@example.invalid")
        git(self.root,"config","user.name","Archive fixture")
        (self.root/A).parent.mkdir(parents=True)
        (self.root/A).write_bytes(ORIGINAL)
        (self.root/B/"nested").mkdir(parents=True)
        (self.root/B/"nested/overlay.smali").write_bytes(TREE_DATA)
        (self.root/B/"script").write_bytes(b"run")
        (self.root/B/"script").chmod(0o755)
        git(self.root,"add",".");git(self.root,"commit","-qm","fixture archived snapshot")
        self.pin=git(self.root,"rev-parse","HEAD")
        self.manifest=Path(self.work.name)/"archive.json"
        self.data={"schema":1,"commit":self.pin,"tree":git(self.root,"rev-parse","HEAD^{tree}"),"entries":{
            A:{"kind":"blob","object":git(self.root,"rev-parse",self.pin+":"+A),"files":1,"bytes":len(ORIGINAL),
               "sha256":hashlib.sha256(ORIGINAL).hexdigest()},
            B:{"kind":"tree","object":git(self.root,"rev-parse",self.pin+":"+B),"files":2,"bytes":len(TREE_DATA)+3},
        }}
        self.manifest.write_text(json.dumps(self.data))
        git(self.root,"rm","-qr","porting")
        git(self.root,"commit","-qm","archive sources")
        self.addCleanup(patch.stopall)
        patch.object(archive,"ROOT",self.root).start()
        patch.object(archive,"MANIFEST",self.manifest).start()
        patch.dict(os.environ).start()
        os.environ.pop("NICOID_HISTORY_INPUT_DIR",None)

    def out(self,name): return Path(self.work.name)/name

    def test_exact_offline_files_and_tree(self):
        self.assertEqual(archive.restore_file(A,self.out("mpp")).read_bytes(),ORIGINAL)
        folder=archive.restore_tree(B,self.out("tree"))
        self.assertEqual((folder/"nested/overlay.smali").read_bytes(),TREE_DATA)
        self.assertEqual((folder/"script").stat().st_mode&0o777,0o755)
        with archive.archived_file(A) as f:
            self.assertEqual(f.read_bytes(),ORIGINAL)
        self.assertFalse(f.exists())
        archive.verify()

    def test_explicit_local_input_even_without_snapshot(self):
        self.data["commit"]="1"*40
        self.manifest.write_text(json.dumps(self.data))
        local=self.out("local");local.write_bytes(ORIGINAL)
        self.assertEqual(archive.restore_file(A,self.out("copy"),local).read_bytes(),ORIGINAL)
        local.write_bytes(b"bad data")
        with self.assertRaises(ValueError):archive.restore_file(A,self.out("bad"),local)
        self.assertFalse(self.out("bad").exists())
        with self.assertRaisesRegex(ValueError,"snapshot unavailable"):archive.restore_file(A,self.out("missing"))
        self.assertFalse(self.out("missing").exists())

        cache=self.out("cached")
        (cache/A).parent.mkdir(parents=True)
        (cache/A).write_bytes(ORIGINAL)
        with patch.dict(os.environ,{"NICOID_HISTORY_INPUT_DIR":str(cache)}):
            with archive.archived_file(A) as f:
                self.assertEqual(f.read_bytes(),ORIGINAL)
            (cache/A).write_bytes(ORIGINAL*100)
            with self.assertRaisesRegex(ValueError,"wrong size"):
                archive.restore_file(A,self.out("oversize"))
        self.assertFalse(self.out("oversize").exists())

    def test_fail_closed_on_bad_path_or_existing_output(self):
        existing=self.out("exists");existing.write_bytes(b"keep")
        for src,dst in [(A,existing),("../bad",self.out("bad")), (A,self.root/"new")]:
            with self.assertRaises(ValueError):archive.restore_file(src,dst)
        self.assertEqual(existing.read_bytes(),b"keep")
        link=self.out("link");link.symlink_to(existing)
        with self.assertRaises(ValueError):archive.restore_file(A,link)
        self.assertEqual(existing.read_bytes(),b"keep")

    def test_duplicate_or_tampered_manifest(self):
        self.manifest.write_text('{"schema":1,"schema":2}')
        with self.assertRaisesRegex(ValueError,"duplicate"):archive.load()
        self.data["entries"][B]["object"]="2"*40
        self.manifest.write_text(json.dumps(self.data))
        with self.assertRaisesRegex(ValueError,"mismatch"):archive.restore_tree(B,self.out("bad"))
        self.assertFalse(self.out("bad").exists())

    def test_real_shallow_checkout_requires_explicit_fetch(self):
        shallow=self.out("shallow")
        git(Path(self.work.name),"clone","-q","--depth=1",self.root.as_uri(),str(shallow))
        self.assertEqual(git(shallow,"rev-parse","--is-shallow-repository"),"true")
        refs=git(shallow,"show-ref","--heads","--tags")
        with patch.object(archive,"ROOT",shallow):
            with self.assertRaisesRegex(ValueError,"snapshot unavailable"):
                archive.restore_file(A,self.out("absent"))
            # Local file transport is deliberately used in this fixture; never
            # contact an external server in CI.
            with patch.object(archive,"URL",self.root.as_uri()), patch("sys.argv",["archive.py","fetch"]):
                archive.main()
            self.assertEqual(archive.restore_file(A,self.out("restored")).read_bytes(),ORIGINAL)
            tree=archive.restore_tree(B,self.out("older-tree"))
            self.assertEqual((tree/"nested/overlay.smali").read_bytes(),TREE_DATA)
        self.assertEqual(git(shallow,"show-ref","--heads","--tags"),refs)

    def test_git_replacement_is_ignored(self):
        blob=self.data["entries"][A]["object"]
        p=self.out("evil");p.write_bytes(b"tampered bytes")
        replacement=git(self.root,"hash-object","-w",str(p))
        git(self.root,"replace",blob,replacement)
        self.assertEqual(archive.restore_file(A,self.out("copy")).read_bytes(),ORIGINAL)


class ProjectManifest(unittest.TestCase):
    def test_manifest_current_route_and_not_materialized(self):
        d=archive.load()
        current=json.loads((archive.ROOT/"porting/current-build.json").read_text())
        current_paths=("porting/canonical/"+current["version"],
                       "porting/revisions/v"+current["source_owner"])
        for path in current_paths:
            self.assertTrue((archive.ROOT/path).is_dir())
            self.assertFalse(any(path==x or path.startswith(x+"/") for x in d["entries"]))
        # A normal shallow checkout must not contain duplicate archived files.
        self.assertTrue(all(not (archive.ROOT/name).exists() and not (archive.ROOT/name).is_symlink() for name in d["entries"]))


if __name__=="__main__":
    unittest.main()
