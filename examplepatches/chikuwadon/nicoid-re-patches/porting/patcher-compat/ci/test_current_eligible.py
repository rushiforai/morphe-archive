import hashlib, json, os, subprocess, tempfile, unittest
from pathlib import Path
from unittest.mock import patch
from zipfile import ZipFile
import current_eligible as scope

class ScopeTests(unittest.TestCase):
    def test_exact_byte_scope(self):
        oldcwd=os.getcwd()
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp); repo=root/'repo'; repo.mkdir(); cache=root/'cache';cache.mkdir()
            old='13.4.203-dev.11';new='13.4.203-dev.12'
            oldm=cache/('verified-'+old+'.mpp');newm=root/'new.mpp'
            def make(p,v,**overrides):
                vals={'META-INF/MANIFEST.MF':('Manifest-Version: 1.0\r\nVersion: '+v+'\r\nPatcher-Version: 2.5.0\r\n').encode(),
                      'classes.dex':b'engine','nicoid/helpers.mpe':b'helper','nicoid/cast-sdk.zip':b'sdk'}
                with ZipFile(p,'w') as z:
                    for k,v in (vals|overrides).items(): z.writestr(k,v)
            def git(*args):return subprocess.check_output(['git',*args],stderr=subprocess.DEVNULL).decode().strip()
            def put(p,s):
                p=Path(p);p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s)
            def commit():
                git('add','.');git('commit','--allow-empty','-m','fixture');return git('rev-parse','HEAD')
            def pin(v,f):
                put('porting/revisions/v'+v+'/candidate.json',json.dumps({'mpp':scope.sha(f)}))
            try:
                os.chdir(repo);git('init');git('config','user.name','Test');git('config','user.email','test@example.invalid')
                make(oldm,old);pin(old,oldm);put('gradle.properties','version = '+old+'\nother = a\n');a=commit()
                put('gradle.properties','version = '+new+'\nother = a\n')
                put('porting/revisions/v'+new+'/reproduce.py','# fixture')
                make(newm,new);pin(new,newm);b=commit()
                self.assertFalse(scope.eligible(a,b,new)) # No byte proof => full
                self.assertTrue(scope.eligible(a,b,new,newm,cache))
                self.assertFalse(scope.eligible(b,b,new,newm,cache))
                # Actual current Patcher and third-party bits override an innocuous path.
                for n in ('classes.dex','nicoid/cast-sdk.zip','rogue-extension.mpe'):
                    make(newm,new,**{n:b'changed'});pin(new,newm);c=commit()
                    self.assertFalse(scope.eligible(a,c,new,newm,cache),n)
                with patch.object(scope,'protected_helpers',return_value=False) as chk:
                    make(newm,new,**{'nicoid/helpers.mpe':b'new DEX'});pin(new,newm);c=commit()
                    self.assertFalse(scope.eligible(a,c,new,newm,cache))
                    chk.assert_called_once()
                make(newm,new);pin(new,newm);put('patches/src/main/x.kt','changed');c=commit()
                self.assertFalse(scope.eligible(a,c,new,newm,cache))
                self.assertFalse(scope.eligible('bad',c,new,newm,cache))
                make(oldm,old,**{'classes.dex':b'changed'})
                self.assertFalse(scope.eligible(a,b,new,newm,cache)) # parent pin binds SHA
            finally:os.chdir(oldcwd)

if __name__=='__main__':unittest.main()
