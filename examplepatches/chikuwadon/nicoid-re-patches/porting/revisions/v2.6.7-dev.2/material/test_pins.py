"""Offline lock rejection and reviewed real loader transition tests.

Without arguments, synthetic contract/parser failure tests require no JDK.
The optional historical transition compares exact emitted loader bytes.
"""
import argparse
from pathlib import Path
import hashlib
import json
import os
import subprocess
import tempfile
import time
import unittest
from zipfile import ZipFile
import pins as m

HERE=Path(__file__).resolve().parent


class LockTests(unittest.TestCase):
    def altered(self,fn):
        p=HERE/'material-lock.json'
        x=json.loads(p.read_text())
        fn(x)
        with tempfile.TemporaryDirectory() as d:
            q=Path(d)/'lock.json';q.write_text(json.dumps(x))
            with self.assertRaises(ValueError):m.load_contract(q)

    def test_independent_schema(self):
        m.load_contract(HERE/'material-lock.json')
        self.altered(lambda x:x.update(schema=True))
        self.altered(lambda x:x['expected']['slider'].update(bytes=True))
        self.altered(lambda x:x['expected']['slider'].update(bytes=0))
        self.altered(lambda x:x['expected']['slider'].update(sha256='xyz'))
        self.altered(lambda x:x['expected']['slider'].update(sha256='A'*64))
        self.altered(lambda x:x['expected']['slider'].update(unreviewed=True))
        self.altered(lambda x:x['baseline'].pop('root'))
        self.altered(lambda x:x['expected'].update(stable={'bytes':1,'sha256':'1'*64}))
        self.altered(lambda x:x['expected'].update(slider=x['expected']['stable']))

    def test_duplicate_lock_keys(self):
        with tempfile.TemporaryDirectory() as d:
            q=Path(d)/'lock.json';q.write_text('{"schema":1,"schema":1}')
            with self.assertRaisesRegex(ValueError,'duplicate'):m.load_contract(q)

    def test_verified_not_self_approved(self):
        real=b'known';expected={'bytes':len(real),'sha256':hashlib.sha256(real).hexdigest()}
        self.assertEqual(m.verified(real,expected,'fixture'),(len(real),expected['sha256']))
        with self.assertRaises(ValueError):m.verified(b'other',expected,'modified')
        with self.assertRaises(ValueError):m.verified(b'known!',expected,'larger')

    def test_truncated_or_wrong_loader_types(self):
        for data in (b'',b'\xca\xfe\xba\xbe',b'\xca\xfe\xba\xbe\x00\x00\x00\x34\x00\x02\xff'):
            with self.assertRaises(ValueError):m.ClassFile(data)
        with self.assertRaises(ValueError):m.manager_match('garbage',(1,'1'*64),(2,'2'*64))

    def test_bad_dex(self):
        with self.assertRaises(ValueError):m.dex(b'dex\n039\0'+bytes(120),b'dex\n039\0')
        with self.assertRaises(ValueError):m.dex(bytes(256),b'dex\n039\0')


def run(*args):
    subprocess.run(list(map(str,args)),check=True)


def proof(old_path,new_path,cp,tool):
    """Use only approved public v2.6.6 and privately verified dev.1 bytes."""
    with ZipFile(old_path) as old,ZipFile(new_path) as new,tempfile.TemporaryDirectory() as directory:
        tmp=Path(directory)
        # Negative controls must fail before invoking JVM tools/writing output.
        def forbidden(*_):raise AssertionError('unverified bytes reached compiler')
        target=new.read(m.TARGET)
        changed=bytearray(target);changed[-1]^=1
        wrong=[{m.TARGET:bytes(changed)},{m.TARGET:new.read(m.STABLE)},{m.CLASS:bytes(2801)},
               {m.STABLE:new.read(m.TARGET)}]
        for changes in wrong:
            before=dict(changes)
            try:m.pins(new,changes,None,tmp,cp,tool,forbidden)
            except ValueError:assert changes==before
            else:raise AssertionError('tampered input accepted')
        # Unknown/incorrect candidate target lock may not silently accept an
        # otherwise valid but unreviewed alternate payload.
        try:m.pins(old,{m.TARGET:new.read(m.TARGET)},None,tmp,cp,tool,forbidden)
        except ValueError:pass
        else:raise AssertionError('wrong baseline accepted')
        # Recreate the historical registry-updated stage from the approved
        # final root via inverse Material edit, preserving all other types.
        root=tmp/'dev1.dex';root.write_bytes(new.read('classes.dex'))
        owner_dir=tmp/'new-owner'
        run('java','-cp',cp,m.BAK,'d','-a','26','-j','1','--classes',m.TYPE,root,'-o',owner_dir)
        new_owner=(owner_dir/m.SMALI).read_text(encoding='utf8')
        bp,np=m.load_contract(HERE/'transition-dev1.json')
        a=(bp['slider']['bytes'],bp['slider']['sha256'])
        b=(np['slider']['bytes'],np['slider']['sha256'])
        stable=(bp['stable']['bytes'],bp['stable']['sha256'])
        reverted=m.manager_patch(new_owner,b,a,stable)
        assert m.sha(reverted.encode())==bp['manager_owner_sha256']
        donor=tmp/'inverse';path=donor/m.SMALI;path.parent.mkdir(parents=True)
        path.write_text(reverted,encoding='utf8')
        dd=tmp/'inverse.dex';plan=tmp/'inverse.tsv';stage=tmp/'registry-stage.dex'
        plan.write_text(m.TYPE+'\treplace\n')
        run('java','-cp',cp,m.SM,'a','-a','26','-j','1',donor,'-o',dd)
        run('java','-cp',str(tool)+os.pathsep+cp,'OverlayDex9','26',root,dd,plan,stage)
        # No direct comparison against another generated value without the
        # candidate's separately pinned/approved expected Material SHA.
        t=time.perf_counter()
        changes={m.TARGET:target,'classes.dex':stage.read_bytes()}
        folder=tmp/'new-path';folder.mkdir()
        m.pins(old,changes,None,folder,cp,tool,run,HERE/'transition-dev1.json')
        elapsed=time.perf_counter()-t
        assert changes[m.CLASS]==new.read(m.CLASS)
        assert changes['classes.dex']==new.read('classes.dex')
        # Validate actual new bytes through the reverse identity gate too.
        m.verify_candidate(new,tmp,cp,run,HERE/'transition-dev1.json')
        # Shallow candidate that has both independent payloads but the old
        # JVM pins cannot claim success.
        class Mismatch:
            def namelist(self):return new.namelist()
            def read(self,key):return old.read(key) if key==m.CLASS else new.read(key)
        try:m.verify_candidate(Mismatch(),tmp,cp,forbidden,HERE/'transition-dev1.json')
        except ValueError:pass
        else:raise AssertionError('mixed JVM and Manager owner accepted')
        # The no-change case must leave caller-owned changes completely
        # untouched and use only a single selected owner decode.
        calls=[]
        def observe(*args):calls.append(args);run(*args)
        folder=tmp/'unchanged';folder.mkdir()
        changes={}
        t=time.perf_counter()
        m.pin_material(new,changes,None,folder,cp,tool,observe)
        unchanged_time=time.perf_counter()-t
        assert changes=={} and len(calls)==1 and '--classes' in calls[0]
        print('PASS reviewed transition: exact JVM and complete Manager root byte equality, '
              f'{elapsed:.3f}s; unchanged verification only {unchanged_time:.3f}s')
        # Low-level explicit wrong type test, independent of digest mismatch.
        host=old.read(m.CLASS)
        i,_=m.jvm_offsets(host,a,stable)
        altered=bytearray(host);altered[i-1]=4 # Float, formerly Integer
        try:m.jvm_offsets(bytes(altered),a,stable)
        except ValueError:pass
        else:raise AssertionError('wrong constant type accepted')
        for wrong_manager in (reverted.replace(a[1],'0'*64),reverted.replace('/'+m.TARGET,'/other.mpe')):
            try:m.manager_match(wrong_manager,a,stable)
            except ValueError:pass
            else:raise AssertionError('wrong Manager pin or resource accepted')


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--old',type=Path)
    p.add_argument('--new',type=Path)
    p.add_argument('--classpath')
    p.add_argument('--overlay-tool',type=Path)
    a=p.parse_args()
    result=unittest.TextTestRunner().run(unittest.defaultTestLoader.loadTestsFromTestCase(LockTests))
    if not result.wasSuccessful():raise SystemExit(1)
    if a.old or a.new:
        if not all((a.old,a.new,a.classpath,a.overlay_tool)):p.error('all proof inputs required')
        proof(a.old,a.new,a.classpath,a.overlay_tool)
