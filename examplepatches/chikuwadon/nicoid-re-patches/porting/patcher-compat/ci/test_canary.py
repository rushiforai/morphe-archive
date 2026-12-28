import json
import hashlib
import os
import tempfile
import unittest
from types import SimpleNamespace
from pathlib import Path
from unittest.mock import patch
from zipfile import ZipFile
import canary as c
from candidate_pin import pin
from import_parent import import_parent
import compact_dev10_11


def mock_runtime(engine, dependencies, version):
    jars=(engine,*dependencies)
    rows=[dict(coordinate='test:'+p.stem+':'+version,file=p.name,bytes=p.stat().st_size,sha256=c.sha(p)) for p in jars]
    ident=dict(engine=version,nodes=[x['coordinate'] for x in rows],edges=[],classpath=rows,metadata=[])
    h=hashlib.sha256(json.dumps(ident,sort_keys=True,separators=(',', ':')).encode()).hexdigest()
    return SimpleNamespace(engine_jar=engine,jars=jars,graph_sha256=h,
        artifact_hashes={x['coordinate']:x['sha256'] for x in rows},
        receipt=dict(ident,root_sha256=rows[0]['sha256'],graph_sha256=h,source='official Maven'))


class MatrixTests(unittest.TestCase):
    def test_future_candidate_identity_cannot_be_skipped(self):
        with tempfile.TemporaryDirectory() as tmp:
            r=Path(tmp); h='b'*64
            self.assertEqual(pin(r,'2.6.4-dev.21'),'')
            self.assertEqual(pin(r,'2.7.0'),'')
            with self.assertRaises(ValueError): pin(r,'2.7.0-dev.2')
            (r/'candidate.json').write_text(json.dumps({'mpp':h}))
            self.assertEqual(pin(r,'2.6.5-rc.1'),h)
            (r/'candidate.sha256').write_text(h+'  patches-2.7.0-dev.2.mpp')
            self.assertEqual(pin(r,'2.7.0-dev.2'),h)
            (r/'candidate.sha256').write_text('c'*64)
            with self.assertRaises(ValueError): pin(r,'2.7.0-dev.2')

    def test_local_verified_parent_rejects_unknown_bytes_and_hosted_reuse(self):
        previous=os.getcwd()
        with tempfile.TemporaryDirectory() as tmp, patch.dict(os.environ,{'GITHUB_ACTIONS':'false'}):
            try:
                os.chdir(tmp);v='2.6.5-dev.11';r=Path('porting/revisions/v'+v);r.mkdir(parents=True)
                a=Path('patches-'+v+'.mpp');b=Path('verified-'+v+'.mpp');a.write_bytes(b'canonical')
                (r/'candidate.json').write_text(json.dumps({'mpp':hashlib.sha256(a.read_bytes()).hexdigest()}))
                import_parent(a,b,v); self.assertEqual(b.read_bytes(),a.read_bytes())
                a.write_bytes(b'incorrect')
                with self.assertRaisesRegex(ValueError,'does not match'): import_parent(a,b,v)
                self.assertEqual(b.read_bytes(),b'canonical')
                os.environ['GITHUB_ACTIONS']='true'
                with self.assertRaisesRegex(ValueError,'disabled on hosted CI'):import_parent(a,b,v)
            finally:os.chdir(previous)

    def test_compact_history_is_frozen_or_sequential(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp)
            # Missing history (e.g. sparse local checkout) is never fast-path eligible.
            self.assertFalse(compact_dev10_11.eligible(root))
            if not compact_dev10_11.eligible():
                return  # an intentional edit selects sequential history
            for n in (10,11):
                v='v2.6.5-dev.'+str(n);(root/v).mkdir()
                for k in ('change.py','reproduce.py','test_changes.py','candidate.json'):
                    (root/v/k).write_bytes((compact_dev10_11.REV/v/k).read_bytes())
            self.assertTrue(compact_dev10_11.eligible(root))
            p=root/v/'change.py';p.write_bytes(p.read_bytes()+b'\n')
            self.assertFalse(compact_dev10_11.eligible(root))

    def test_fixed_inputs(self):
        self.assertEqual(set(c.PINS), {'2.5.0','2.8.2','2.9.0','2.9.1','2.9.2-dev.3'})
        for engine, (desktop, digest) in c.PINS.items():
            c.version(engine); c.version(desktop); c.digest(digest)

    def test_channels_select_published_not_history(self):
        def rel(v, t, pre=True, draft=False):
            return {'tag_name': 'v'+v, 'published_at': t, 'prerelease': pre, 'draft': draft}
        stable = rel('2.9.1','2026-12-20',False)
        rows = [rel('2.9.3-dev.4','2026-12-30',True,True), rel('2.9.1-dev.2','2026-12-29'),
                rel('2.9.2-dev.2','2026-12-23'), rel('2.9.2-dev.3','2026-12-24')]
        with patch.object(c, 'metadata', side_effect=[stable,rows]): self.assertEqual(c.channels(c.PATCH), [stable,rows[-1]])
        with patch.object(c, 'metadata', side_effect=[stable,[stable]]): self.assertEqual(c.channels(c.PATCH), [stable])

    def test_current_targets_follow_official_channels(self):
        def release(v, pre=False, draft=False):
            return dict(tag_name='v'+v, published_at='2026-12-25', prerelease=pre, draft=draft)
        for stable, previous, preview in [('2.9.1','2.9.0','2.9.2-dev.3'), ('2.10.1','2.10.0','2.11.0-dev.1')]:
            rows=[release('2.5.0'),release(stable),release(previous),release(preview,True),release('9.0.0',draft=True)]
            with patch.object(c,'channels',return_value=[release(stable),release(preview,True)]), patch.object(c,'metadata',return_value=rows):
                self.assertEqual(c.current_targets(),[stable,previous,preview])
        with patch.object(c,'channels',return_value=[release('2.9.1')]), patch.object(c,'metadata',return_value=[]):
            with self.assertRaisesRegex(ValueError,'UNTESTED'): c.current_targets()

    def test_future_full_contains_dynamic_current(self):
        new=['2.10.1','2.10.0','2.11.0-dev.1']
        with patch.object(c,'current_targets',return_value=new):
            self.assertEqual(c.targets_for('current'),new)
            self.assertEqual(c.targets_for('full'),list(c.PINS)+new)
            self.assertEqual(c.targets_for('baseline'),[c.PIN_STABLE])

    def test_matching_historical_desktop(self):
        def rel(v):
            return dict(tag_name='v'+v,published_at='2026-12-27',draft=False,prerelease=False,
                        assets=[dict(name='morphe-desktop-'+v+'-all.jar',state='uploaded',digest='sha256:'+'a'*64,
                        browser_download_url='https://github.com/'+c.DESK+'/releases/download/v'+v+'/morphe-desktop-'+v+'-all.jar')])
        active,older=rel('3.4.1'),rel('3.4.0')
        with patch.object(c,'channels',return_value=[active]),patch.object(c,'metadata',return_value=[active,older]), \
             patch.object(c,'fetch',side_effect=lambda ca,n,*x:Path(n)),patch.object(c,'host_version',side_effect=['3.1.1','3.1.0']),\
             patch.object(c,'resolve_maven',side_effect=AssertionError('matching verified Desktop must take precedence')):
            self.assertEqual(c.hosts(Path('.'),['3.1.1','3.1.0'])['3.1.0'],Path('morphe-desktop-3.4.0-all.jar'))

    def test_untrusted_inputs(self):
        for bad in ('2.0.0;date','/tmp/2.0.0','1.0','v2.5.0','../../escape','01.0.0'):
            with self.subTest(bad=bad), self.assertRaises(ValueError): c.version(bad)
        url = 'https://github.com/MorpheApp/morphe-desktop/releases/download/v2.5.0/example.jar'
        a = dict(name='example.jar', state='uploaded', browser_download_url=url, digest='sha256:'+'a'*64)
        r = dict(tag_name='v2.5.0',assets=[a])
        self.assertEqual(c.asset(r,c.DESK,'example.jar'), (url,'a'*64))
        for k,v in [('digest',None),('digest','sha1:'+'0'*40),('browser_download_url','https://other.com/a'),('state','open')]:
            with self.subTest(k=k), self.assertRaises(ValueError): c.asset(dict(r,assets=[dict(a,**{k:v})]),c.DESK,'example.jar')
        with self.assertRaises(ValueError): c.asset(dict(r,assets=[a,a]),c.DESK,'example.jar')

    def test_cache_metadata_and_digest(self):
        with tempfile.TemporaryDirectory() as tmp:
            p=Path(tmp)/'x.jar'
            with ZipFile(p,'w') as z:
                z.writestr('app/morphe/patcher/version.properties','version=2.9.2-dev.3\r\n')
                z.writestr('META-INF/MANIFEST.MF','Version: 2.6.4\r\nPatcher-Version: 2.5.0\r\n')
            self.assertEqual(c.host_version(p),'2.9.2-dev.3')
            self.assertEqual(c.manifest(p),('2.6.4','2.5.0'))
            with patch.object(c.subprocess,'run',side_effect=AssertionError('network must not run')):
                self.assertEqual(c.fetch(p.parent,p.name,'url',c.sha(p),10000),p)
                with self.assertRaises(ValueError): c.fetch(p.parent,p.name,'url','b'*64,10000)
                with self.assertRaises(ValueError): c.fetch(p.parent,'../file','url',c.sha(p),10000)
            with ZipFile(p,'w') as z:
                z.writestr('app/morphe/patcher/version.properties','version=1.0.0\nversion=1.0.1\n')
                z.writestr('META-INF/MANIFEST.MF','Version: 2.6.4\nVersion: 2.1.0\n')
            with self.assertRaises(ValueError): c.host_version(p)
            with self.assertRaises(ValueError): c.manifest(p)

    def test_witness_only_exact_complete_tuple(self):
        m='a'*64; e=c.PIN_STABLE
        with tempfile.TemporaryDirectory() as tmp:
            p=Path(tmp)/'witness.json'
            self.assertFalse(c.witnessed(p,m,[e]))
            row=dict(stock_apply='pass',applied_sha256='a'*64,host_jar_sha256=c.PINS[e][1])
            obj=dict(mpp_sha256=m,stock_sha256=c.STOCK,hosts={e:row})
            p.write_text(json.dumps(obj)); self.assertTrue(c.witnessed(p,m,[e]))
            self.assertFalse(c.witnessed(p,'b'*64,[e])); self.assertFalse(c.witnessed(p,m,[e,'3.0.0']))
            for k in row:
                p.write_text(json.dumps(dict(obj,hosts={e:dict(row,**{k:'unknown'})})))
                self.assertFalse(c.witnessed(p,m,[e]))

    def test_metadata_http_rejection_has_safe_exact_api_fallback(self):
        refused=SimpleNamespace(returncode=22,stdout=b'\n403')
        ok=SimpleNamespace(returncode=0,stdout=b'[]\n200')
        missing=SimpleNamespace(returncode=22,stdout=b'\n404')
        token='ghs_fixture_only_123456789012345'
        with patch.object(c,'_METADATA_TOKEN',token),patch.dict(os.environ,{'NICOID_PATCHER_METADATA_TOKEN':token}), \
             patch.object(c.subprocess,'run',side_effect=[refused,ok]) as run:
            self.assertEqual(c.metadata(c.PATCH,'?per_page=100'),[])
            self.assertEqual(run.call_count,2)
            for call in run.call_args_list:
                self.assertNotIn('--location',call.args[0])
                self.assertNotIn(token,' '.join(call.args[0]))
                self.assertNotIn('NICOID_PATCHER_METADATA_TOKEN', call.kwargs['env'])
                self.assertTrue(call.args[0][-1].startswith('https://api.github.com/repos/MorpheApp/morphe-patcher/releases'))
            self.assertIsNone(run.call_args_list[0].kwargs['input'])
            self.assertEqual(run.call_args_list[1].kwargs['input'],('Authorization: Bearer '+token+'\n').encode())
            self.assertIn('@-',run.call_args_list[1].args[0])
        for answer in (missing,SimpleNamespace(returncode=0,stdout=b'[]\n302')):
            with patch.object(c,'_METADATA_TOKEN',token),patch.object(c.subprocess,'run',return_value=answer) as run:
                with self.assertRaisesRegex(ValueError,'UNTESTED.*HTTP'): c.metadata(c.PATCH,'?per_page=100')
                self.assertEqual(run.call_count,1)
        with patch.object(c,'_METADATA_TOKEN','bad\r\nheader'),patch.object(c.subprocess,'run',return_value=refused) as run:
            with self.assertRaisesRegex(ValueError,'invalid ephemeral'): c.metadata(c.PATCH,'latest')
            self.assertEqual(run.call_count,1)
        with patch.object(c.subprocess,'run',side_effect=AssertionError('must not call unknown host')):
            with self.assertRaisesRegex(ValueError,'invalid endpoint'): c.metadata('other/repo','latest')

    def test_absent_new_engine_never_alias(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(c,'channels',return_value=[]), patch.object(c,'metadata',return_value=[]), \
             patch.object(c,'resolve_maven',side_effect=ValueError('no official published variant')) as resolve:
            with self.assertRaisesRegex(ValueError,'UNTESTED.*3.0.0'): c.hosts(Path(tmp),['3.0.0'])
            resolve.assert_called_once_with('3.0.0',Path(tmp))

    def test_verified_exact_maven_alternative_only_when_no_desktop(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(c,'channels',return_value=[]), patch.object(c,'metadata',return_value=[]):
            r=Path(tmp); eng=r/'engine.jar'; dep=r/'dependency.jar'
            with ZipFile(eng,'w') as z: z.writestr('app/morphe/patcher/version.properties','version=3.1.0-dev.1\n')
            with ZipFile(dep,'w'): pass
            rt=mock_runtime(eng,(dep,),'3.1.0-dev.1')
            with patch.object(c,'resolve_maven',return_value=rt) as resolve:
                self.assertIs(c.hosts(r,['3.1.0-dev.1'])['3.1.0-dev.1'],rt)
                resolve.assert_called_once_with('3.1.0-dev.1',r)
                with self.assertRaisesRegex(ValueError,'UNTESTED.*version mismatch'): c.hosts(r,['3.2.0-dev.1'])
                for jars in ((),(dep,eng),(eng,eng)):
                    rt.jars=jars
                    with self.assertRaisesRegex(ValueError,'UNTESTED.*classpath'): c.hosts(r,['3.1.0-dev.1'])
                rt.jars=(eng,dep)
                original=dep.read_bytes();dep.write_bytes(original+b'changed')
                with self.assertRaisesRegex(ValueError,'UNTESTED.*runtime changed'): c.hosts(r,['3.1.0-dev.1'])
                dep.write_bytes(original)
                rt.receipt['metadata'].append({'unexpected':True})
                with self.assertRaisesRegex(ValueError,'UNTESTED.*graph identity'): c.hosts(r,['3.1.0-dev.1'])
                rt.receipt['metadata'].clear()
                rt.receipt['source']='local mirror test'
                with self.assertRaisesRegex(ValueError,'UNTESTED.*publisher-verified'): c.hosts(r,['3.1.0-dev.1'])

    def test_advertised_desktop_integrity_failure_never_falls_back(self):
        row=dict(tag_name='v3.0.0', published_at='2026-12-27', draft=False, prerelease=False,assets=[dict(name='morphe-desktop-3.0.0-all.jar')])
        with tempfile.TemporaryDirectory() as tmp, patch.object(c,'channels',return_value=[row]),patch.object(c,'metadata',return_value=[row]), \
             patch.object(c,'asset',return_value=('official','a'*64)),patch.object(c,'fetch',side_effect=ValueError('unverified asset')), \
             patch.object(c,'resolve_maven',side_effect=AssertionError('must not hide corrupt Desktop asset')):
            with self.assertRaisesRegex(ValueError,'unverified asset'): c.hosts(Path(tmp),['3.0.0'])

    def test_maven_runtime_reuses_identical_mpp_and_fixture_and_art_gates(self):
        with tempfile.TemporaryDirectory() as tmp:
            r=Path(tmp); eng=r/'engine.jar'; dep=r/'support.jar'; mpp=r/'candidate.mpp'; prepared=r/'prepared'; prepared.mkdir()
            with ZipFile(eng,'w') as z: z.writestr('app/morphe/patcher/version.properties','version=3.0.0\n')
            with ZipFile(dep,'w'): pass
            with ZipFile(mpp,'w') as z: z.writestr('META-INF/MANIFEST.MF','Version: 2.6.5\nPatcher-Version: 2.5.0\n')
            rt=mock_runtime(eng,(dep,),'3.0.0')
            work=r/'work';work.mkdir()
            result=SimpleNamespace(stdout=json.dumps({'route':'modern'})+'\n')
            with patch.object(c.subprocess,'run',return_value=result) as run:
                row=c.run_host(mpp,None,rt,work,prepared,None,'3.0.0',True)
            calls=[x.args[0] for x in run.call_args_list]
            self.assertEqual(len(calls),4) # compile, actual MPP loader, six scenarios, valid/malformed ART
            cp=os.pathsep.join(map(str,(eng,dep)))
            self.assertEqual(calls[0][calls[0].index('-cp')+1],cp)
            self.assertTrue(calls[1][calls[1].index('-cp')+1].endswith(os.pathsep+cp))
            self.assertIn(str(mpp),calls[1])
            for cmd in calls[2:]:
                self.assertEqual(cmd[cmd.index('--runtime')+1],str(eng))
                self.assertEqual(cmd[cmd.index('--dependency')+1],str(dep))
                self.assertEqual(cmd[cmd.index('--prepared')+1],str(prepared))
            self.assertEqual(row['art_profile_fixture'],'pass')
            self.assertEqual(row['stock_apply'],'not run: no private stock supplied')
            self.assertEqual(row['observed_fixture_route'],'modern')


if __name__=='__main__': unittest.main()
