"""Exercise the actual contract/input/staging/cleanup paths without downloading a private MPP."""
import copy
import hashlib
import json
import os
import subprocess
import textwrap
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import current_build as ci


class Contract(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.cache = self.root / 'cache'
        self.cache.mkdir()
        self.base = b'public parent fixture'
        self.target = b'current bytes'
        self.pin = lambda b: hashlib.sha256(b).hexdigest()
        self.v, self.owner = '17.19.23', '17.19.23-dev.42'
        self.data = dict(schema=1, version=self.v, source_owner=self.owner, sha256=self.pin(self.target),
            public_parent=dict(version='12.4.8', bytes=len(self.base), sha256=self.pin(self.base)),
            published_output_bytes=len(self.target))
        self.contract = self.root/'porting/current-build.json'
        self.recipe = self.root/'porting/canonical'/self.v
        self.owned = self.root/'porting/revisions'/('v'+self.owner)
        for d, files in ((self.recipe, ('build.py','verify.py')), (self.owned, ('trace_current.py','test_current.sh'))):
            d.mkdir(parents=True)
            for f in files: (d/f).touch()
        (self.recipe/'source-owner.txt').write_text(self.owner+'\n')
        self.save()
        (self.root/'gradle.properties').write_text('version = '+self.v+'\n')
        (self.cache/'patches-12.4.8.mpp').write_bytes(self.base)

    def save(self, data=None):
        self.contract.write_text(json.dumps(self.data if data is None else data))

    def test_real_current_and_new_fixture(self):
        for project in (ci.ROOT, self.root):
            c,r,o=ci.load(project)
            self.assertEqual(r.name,c['version'])
            self.assertEqual(o.name,'v'+c['source_owner'])

    def test_stable_promotion_and_absence_are_fail_closed(self):
        import current_stable as stable
        with self.assertRaises(ValueError):
            stable.layout(self.root)
        rel=self.root/'porting/revisions'/('v'+self.v+'-release')
        rel.mkdir()
        for f in ('verify.py','reproduce.py','online-metadata.py'):
            (rel/f).write_text('pass')
        scr=self.root/'.github/scripts'/('prepare-v'+self.v+'-mpp.sh')
        scr.parent.mkdir(parents=True)
        scr.write_text('exit 0')
        name='patches-'+self.v+'.mpp'
        pin=rel/'stable.sha256'
        pin.write_text(self.data['sha256']+'  '+name+'\n')
        stable.run(self.root,'lint',{})
        with self.assertRaises(ValueError):
            stable.run(self.root,'prepare',{'GITHUB_ACTIONS':'true','GITHUB_REF':'refs/heads/dev'})
        with self.assertRaises(ValueError):
            stable.run(self.root,'check',{})
        pin.write_text(self.data['public_parent']['sha256']+'  '+name+'\n')
        with self.assertRaises(ValueError):
            stable.layout(self.root)

    def test_reject_invalid_schema_identity_and_pins(self):
        for path, val in [('schema', True),('version','../17.19.23'),('version','17.19.23-rc.1'),('sha256',self.pin(self.base)),
                          ('sha256','z'*64),('source_owner','3.0.0'),('source_owner','17.19.23;id'),
                          ('published_output_bytes',False),('public_parent.version','17.19.24'),('public_parent.bytes',0),
                          ('public_parent.url','https://invalid.example'),('public_parent.sha256','F'*64)]:
            with self.subTest(path=path,val=val):
                d=copy.deepcopy(self.data)
                if '.' in path:
                    a,b=path.split('.'); d[a][b]=val
                else: d[path]=val
                self.save(d)
                with self.assertRaises(ValueError): ci.load(self.root)
        self.contract.write_text('{"schema":1,'+json.dumps(self.data)[1:])
        with self.assertRaisesRegex(ValueError,'duplicate'): ci.load(self.root)

    def test_different_same_family_owner_fails_before_trace(self):
        other='17.19.23-dev.41'; otherdir=self.owned.with_name('v'+other);otherdir.mkdir()
        for f in ('trace_current.py','test_current.sh'):(otherdir/f).touch()
        self.save(self.data|{'source_owner':other})
        with self.assertRaisesRegex(ValueError,'source owner'):ci.load(self.root)

    def test_missing_and_symlink_inputs(self):
        p=self.owned/'test_current.sh';p.unlink()
        with self.assertRaises(ValueError):ci.load(self.root)
        p.symlink_to(self.owned/'trace_current.py')
        with self.assertRaises(ValueError):ci.load(self.root)
        link=self.root/'cache-link';link.symlink_to(self.cache,target_is_directory=True)
        with self.assertRaisesRegex(ValueError,'symlink'):ci.fetch(link,self.data['public_parent'])
        with self.assertRaisesRegex(ValueError,'refuse previous'):ci.build(ci.ROOT,self.cache,link/'candidate.mpp')

    def meta(self):
        filename='patches-'+self.v+'.mpp'
        return dict(draft=False,prerelease=False,tag_name='v'+self.v,published_at='time',
            assets=[dict(state='uploaded',name=filename,digest='sha256:'+self.data['sha256'],
                    browser_download_url=f'{ci.REPO}/v{self.v}/{filename}',size=len(self.target))])

    def test_publisher(self):
        m=self.meta()
        self.assertEqual(ci.published_input(self.data,lambda _:m)['sha256'],self.data['sha256'])
        for key,val in [('draft',True),('prerelease',True),('tag_name','v3'),('published_at',None),('assets',[])]:
            with self.assertRaises(ValueError): ci.published_input(self.data,lambda _:m|{key:val})
        for key,val in [('digest','sha256:'+'a'*64),('state','open'),('name','wrong'),('size',0),
                         ('browser_download_url','https://invalid.example')]:
            with self.assertRaises(ValueError):
                ci.published_input(self.data,lambda _:m|{'assets':[m['assets'][0]|{key:val}]})
        with self.assertRaises(ValueError): ci.published_input(self.data|{'published_output_bytes':None},lambda _:self.fail('private read'))

    def test_exact_required_status_join(self):
        workflow=(ci.ROOT/'.github/workflows/private-build.yml').read_text().split('  dev-mpp:',1)[1]
        shell=textwrap.dedent(workflow.split('        run: |\n',1)[1])
        pin='2'*64
        public=dict(VALIDATION='success', COMPILE='success', HOSTS='success', LOCAL_PIN=pin,
                    HOST_PIN=pin, HOST_MODE='public')
        local=public|dict(HOST_MODE='local',HOST_PIN='verified-in-source-job')
        def rc(env):
            return subprocess.run(['bash','-euc',shell],env=os.environ|env).returncode
        self.assertEqual(rc(public),0);self.assertEqual(rc(local),0)
        for key in ('VALIDATION','COMPILE','HOSTS'):
            for status in ('skipped','cancelled','failure',''):
                self.assertNotEqual(rc(public|{key:status}),0)
        for x in (public|dict(LOCAL_PIN='',HOST_PIN=''), public|dict(HOST_PIN='0'*64),
                  public|dict(HOST_PIN=local['HOST_PIN']), local|dict(HOST_PIN=pin),
                  local|dict(HOST_MODE=''), local|dict(LOCAL_PIN='')):
            self.assertNotEqual(rc(x),0)

    def test_release_workflow_preflight_is_read_only_and_strict(self):
        workflow=(ci.ROOT/'.github/workflows/release.yml').read_text()
        self.assertNotIn('publish-fixed-v265:',workflow)
        fragment=workflow.split("python3 - <<'PYVERSION'\n",1)[1].split('          PYVERSION\n',1)[0]
        code=textwrap.dedent(fragment)
        props=self.root/'gradle.properties'
        def run(version):
            props.write_text(version+'\n')
            return subprocess.run([ci.sys.executable,'-B','-c',code],cwd=self.root,
                capture_output=True).returncode
        published = json.loads((ci.ROOT/'patches-bundle.json').read_text())['version']
        # Published versions remain forbidden even if this isolated fixture has
        # no corresponding tags. A synthetic far-future stable tests the
        # generic preflight independently of the fixed current release gate.
        future = f"{int(published.split('.')[0])+10}.0.0"
        candidate = 'version = '+future
        for invalid in ('version = 2.5.3','version = 2.6.6','version = 2.6.7-dev.1',
                         'version = '+published, candidate+'\nversion = '+published):
            self.assertNotEqual(run(invalid),0)
        self.assertNotEqual(run(candidate),0)  # not a git repository
        def git(*args):
            subprocess.run(['git','-c','user.name=fixture','-c','user.email=fixture@invalid.example',*args],
                           cwd=self.root,check=True,capture_output=True)
        git('init','-q');git('commit','--allow-empty','-qm','fixture')
        self.assertNotEqual(run('version = '+published),0)
        self.assertEqual(run(candidate),0)
        git('tag','v'+future)
        self.assertNotEqual(run(candidate),0)

    def test_release_requires_every_latest_same_head_main_push(self):
        import runpy
        gate=runpy.run_path(str(ci.ROOT/'.github/scripts/require-current-main-ci.py'))
        sha='1'*40
        env={'GITHUB_REF':'refs/heads/main','GITHUB_SHA':sha,'GITHUB_EVENT_NAME':'workflow_dispatch','GITHUB_REPOSITORY':gate['REPOSITORY']}
        row={'head_sha':sha,'head_branch':'main','event':'push','status':'completed','conclusion':'success'}
        called=[]
        def respond(path):
            called.append(path)
            return {'workflow_runs':[row]}
        gate['verify'](env,respond)
        self.assertEqual(len(set(called)),4)
        for url in called:
            self.assertNotIn('status=success',url)
        for rows in ([],[row|{'head_sha':'2'*40}],[row|{'event':'workflow_dispatch'}],[row|{'conclusion':'failure'}],[row|{'status':'queued'}]):
            with self.assertRaises(ValueError):
                gate['verify'](env,lambda p: {'workflow_runs':rows if 'codeql' in p else [row]})
        for k,v in [('GITHUB_REF','refs/heads/dev'),('GITHUB_EVENT_NAME','push'),('GITHUB_REPOSITORY','other/fork')]:
            with self.assertRaises(ValueError):gate['verify'](env|{k:v},respond)

    def test_transactions(self):
        out=self.root/'dist/actual.mpp'
        def response(args, **opts):
            if self.recipe/'build.py' in args: Path(args[-1]).write_bytes(self.target)
        with patch.object(ci.subprocess,'run', side_effect=response) as called:
            ci.build(self.root,self.cache,out)
            self.assertEqual(out.read_bytes(),self.target)
            self.assertTrue(any(self.owned/'test_current.sh' in c.args[0] for c in called.call_args_list))
            with self.assertRaisesRegex(ValueError,'previous'):ci.build(self.root,self.cache,out)
        out.unlink()
        def broken(args, **opts):
            response(args,**opts)
            if self.recipe/'verify.py' in args: Path(args[-1]).write_bytes(b'tampered')
        with patch.object(ci.subprocess,'run', side_effect=broken):
            with self.assertRaisesRegex(ValueError,'reproduction mismatch'):ci.build(self.root,self.cache,out)
        self.assertFalse(out.exists())
        (self.cache/'patches-12.4.8.mpp').write_bytes(b'invalid')
        with patch.object(ci.subprocess,'run', side_effect=AssertionError('stale cache must not be used')):
            with self.assertRaisesRegex(ValueError,'size/digest'):ci.build(self.root,self.cache,out)
        self.assertFalse(out.exists())


if __name__=='__main__':unittest.main()
