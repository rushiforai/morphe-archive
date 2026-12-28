"""Source-only fixtures: no network, real engine or private stock required."""
import hashlib
import json
import os
import pathlib
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile
import maven_runtime as m

TARGET='9.8.7-dev.3'
ROOT=(*m.ENGINE,TARGET)
DEP=('example.fixture','dependency','1.2.3')

def digest(data,kind):
    return hashlib.new(kind,data).hexdigest()

class Fixture:
    def __init__(self,base):
        self.base=base
        self.repos={k:base/k for k in m.REPOS}
        for p in self.repos.values():p.mkdir()
        self.cache=base/'work'
        self.jar={}
        for c in (ROOT,DEP):
            g,a,v=c
            jar=self.file(c,'.jar')
            with ZipFile(jar,'w') as z:
                z.writestr('app/morphe/patcher/version.properties' if c==ROOT else 'fixture/Other.class',
                           'version='+TARGET+'\n' if c==ROOT else b'fake class, never executed')
            self.pin(jar)
            self.jar[c]=jar
            pom=self.file(c,'.pom')
            deps=(f'<dependencies><dependency><groupId>{DEP[0]}</groupId><artifactId>{DEP[1]}</artifactId>'
                  f'<version>{DEP[2]}</version><scope>runtime</scope></dependency></dependencies>' if c==ROOT else '')
            pom.write_text(f'<project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion>'
                           f'<groupId>{g}</groupId><artifactId>{a}</artifactId><version>{v}</version>{deps}</project>')
            self.pin(pom)
        self.module(ROOT)
    def file(self,c,ext):
        p=self.repos[m.repo_for(c[0])]/m.relative(c,c[1]+'-'+c[2]+ext)
        p.parent.mkdir(parents=True,exist_ok=True);return p
    def pin(self,p):
        p.with_name(p.name+'.sha1').write_text(digest(p.read_bytes(),'sha1'))
    def module(self,c,*,component=None,variant_hash=None,weak=False):
        jar=self.jar[c];b=jar.read_bytes();g,a,v=component or c
        d={'name':jar.name,'url':jar.name,'size':len(b),'sha1':digest(b,'sha1')}
        if not weak:d['sha256']=variant_hash or digest(b,'sha256')
        variants=[{'name':'runtimeElements','attributes':{'org.gradle.category':'library','org.gradle.usage':'java-runtime',
                   'org.gradle.jvm.version':11,'org.gradle.libraryelements':'jar'},'files':[d]}]
        if c==ROOT:
            variants[0]['dependencies']=[{'group':DEP[0],'module':DEP[1],'version':{'requires':DEP[2]}}]
        # Real JitPack docs may advertise same filename but different bytes.
        variants.append({'name':'javadocElements','attributes':{'org.gradle.category':'documentation'},
                         'files':[dict(d,size=1,sha256='0'*64)]})
        p=self.file(c,'.module');p.write_text(json.dumps({'formatVersion':'1.1','component':{'group':g,'module':a,'version':v},
                                                         'variants':variants}));self.pin(p);return p
    def graph(self):
        return dict(nodes=[dict(group=g,artifact=a,version=v) for g,a,v in self.jar],
             artifacts=[dict(group=g,artifact=a,version=v,path=str(p)) for (g,a,v),p in self.jar.items()],
             edges=[dict(from_='root',group=ROOT[0],artifact=ROOT[1],requested=TARGET,selected=':'.join(ROOT),variant='runtimeElements'),
                    dict(from_=':'.join(ROOT),group=DEP[0],artifact=DEP[1],requested=DEP[2],selected=':'.join(DEP),variant='runtime')])
    def resolved(self,graph=None):
        # Mock only the Gradle result boundary to exercise the entire strict
        # graph/bytes/metadata/version/receipt transaction with synthetic files.
        def fake(cmd,**kwargs):
            pathlib.Path(kwargs['cwd'],'graph.json').write_text(json.dumps(graph if graph is not None else self.graph()))
        with patch.object(m.subprocess,'run',side_effect=fake):
            return m.resolve(TARGET,self.cache,repositories=self.repos)

class RuntimeTest(unittest.TestCase):
    def setUp(self):
        self.temp=tempfile.TemporaryDirectory();self.addCleanup(self.temp.cleanup)
        self.f=Fixture(pathlib.Path(self.temp.name))
    def reject(self,pattern,func=None):
        with self.assertRaisesRegex(m.UnverifiedRuntime,pattern):
            (func or self.f.resolved)()
    def test_complete_graph(self):
        one=self.f.resolved();two=self.f.resolved()
        self.assertEqual(one.engine_jar,self.f.jar[ROOT])
        self.assertEqual(one.jars,(self.f.jar[ROOT],self.f.jar[DEP]))
        self.assertEqual(one.classpath,os.pathsep.join(map(str,one.jars)))
        self.assertEqual(one.graph_sha256,two.graph_sha256)
        self.assertEqual(one.receipt['source'],'local mirror test')
        self.assertEqual(len(one.artifact_hashes),2)
        self.assertEqual(len(one.receipt['metadata']),3)
        self.assertEqual(one.receipt['root_sha256'],digest(self.f.jar[ROOT].read_bytes(),'sha256'))
    def test_unresolved_graph(self):
        graph=self.f.graph();graph['edges'][1]['selected']='NOT FOUND'
        self.reject('unresolved graph edge',lambda:self.f.resolved(graph))
    def test_version_range(self):
        graph=self.f.graph();graph['edges'][1]['requested']='[1.0,2.0)'
        self.reject('unsafe coordinate',lambda:self.f.resolved(graph))
    def test_absent_transitive_checksum(self):
        p=self.f.jar[DEP];p.with_name(p.name+'.sha1').unlink()
        self.reject('missing published checksum')
    def test_absent_pom_checksum(self):
        p=self.f.file(DEP,'.pom');p.with_name(p.name+'.sha1').unlink()
        self.reject('missing published checksum')
    def test_metadata_rewrite(self):
        self.f.file(DEP,'.pom').write_text('not the publisher bytes')
        self.reject('publisher checksum mismatch')
    def test_tampered_jar(self):
        with self.f.jar[DEP].open('ab') as out:out.write(b'changed')
        self.reject('publisher checksum mismatch')
    def test_module_binary_hash(self):
        self.f.module(ROOT,variant_hash='a'*64)
        self.reject('publisher binary module hash mismatch')
    def test_dependency_module_without_hash_uses_publisher_sidecar(self):
        # Published Guava metadata names binary variants but omits hashes/size.
        p=self.f.module(DEP)
        j=json.loads(p.read_text())
        j['variants'][0]['files']=[{'name':self.f.jar[DEP].name,'url':self.f.jar[DEP].name}]
        p.write_text(json.dumps(j));self.f.pin(p)
        self.assertEqual(len(self.f.resolved().jars),2)
        q=self.f.jar[DEP];q.with_name(q.name+'.sha1').unlink()
        self.reject('missing published checksum')
    def test_root_module_absent(self):
        p=self.f.file(ROOT,'.module');p.unlink()
        self.reject('publisher runtime module metadata absent')
    def test_root_requires_strong_hash(self):
        self.f.module(ROOT,weak=True)
        self.reject('engine has no strong published runtime digest')
    def test_target_version_mismatch(self):
        p=self.f.jar[ROOT]
        with ZipFile(p,'w') as z:z.writestr('app/morphe/patcher/version.properties','version=2.9.1\n')
        self.f.pin(p);self.f.module(ROOT)
        self.reject('embedded engine version mismatch')
    def test_wrong_module_coordinate(self):
        self.f.module(ROOT,component=(*m.ENGINE,'9.8.6'))
        self.reject('module coordinate mismatch')
    def test_wrong_runtime_path(self):
        graph=self.f.graph();graph['artifacts'][1]['path']='/some/other/official-desktop.jar'
        self.reject('unexpected resolved artifact identity',lambda:self.f.resolved(graph))
    def test_duplicate_engine_dependency(self):
        p=self.f.jar[DEP]
        with ZipFile(p,'w') as z:z.writestr('app/morphe/patcher/version.properties','version=2.9.1\n')
        self.f.pin(p)
        self.reject('duplicate engine in dependency')
    def test_duplicate_class(self):
        for p in self.f.jar.values():
            with ZipFile(p,'a') as z:z.writestr('fixture/Duplicate.class',b'test')
            self.f.pin(p)
        self.f.module(ROOT)
        self.reject('ambiguous runtime class definition')
    def test_invalid_version_target(self):
        self.reject('invalid engine version',lambda:m.resolve('../../x',self.f.cache,repositories=self.f.repos))
    def test_publisher_repo_and_coordinate(self):
        self.assertEqual(m.repo_for('com.github.MorpheApp.smali'),'jitpack')
        self.assertEqual(m.repo_for('com.github.MorpheApp.evil'),'jitpack') # still exact publisher org
        self.assertEqual(m.repo_for('com.github.MorpheAppX'),'central')
        self.assertEqual(m.repo_for('com.android.tools.build'),'google')
        for g,a,v in [('bad/path','x','1'),('x','..','1'),('x','x','1-SNAPSHOT'),('x','x','latest.release')]:
            with self.assertRaises(m.UnverifiedRuntime):m.coord(g,a,v)
    def test_jitpack_multi_module_exact_repo_commit(self):
        c=('com.github.MorpheApp.smali','smali-util','abcdef1234')
        p=self.f.file(c,'.jar')
        p.write_bytes(b'synthetic jar bytes')
        self.f.jar[c]=p
        rec={'bytes':p.stat().st_size}
        module=self.f.module(c,component=('com.github.MorpheApp','smali',c[2]))
        m.verify_module(c,p,module,rec)
        self.assertIn('sha256',rec['module_hashes'])
        p2=self.f.module(c,component=('com.github.Other','smali',c[2]))
        self.reject('module coordinate mismatch',lambda:m.verify_module(c,p,p2,{'bytes':p.stat().st_size}))
    def test_kotlin_runtime_redirect_requires_verified_parent(self):
        parent=('org.example','common','1.2.3')
        c=('org.example','common-jvm','1.2.3')
        jar=self.f.file(c,'.jar');jar.write_bytes(b'synthetic jar bytes')
        self.f.jar[c]=jar
        mod=self.f.module(c,component=parent)
        rec={'bytes':jar.stat().st_size}
        self.reject('module coordinate mismatch',lambda:m.verify_module(c,jar,mod,rec))
        p=self.f.file(parent,'.module')
        p.write_text(json.dumps({'component':{'group':parent[0],'module':parent[1],'version':parent[2]},
            'variants':[{'attributes':{'org.gradle.category':'library','org.gradle.usage':'java-runtime',
                                'org.jetbrains.kotlin.platform.type':'jvm'},'available-at':{
                'group':c[0],'module':c[1],'version':c[2],'url':'../../common-jvm/1.2.3/common-jvm-1.2.3.module'}}]}))
        m.verify_module(c,jar,mod,rec,metadata_files={(parent,'.module'):p})
        self.assertIn('sha256',rec['module_hashes'])
        p.write_text(p.read_text().replace('../../common-jvm/1.2.3/','https://untrusted.test/'))
        self.reject('module coordinate mismatch',lambda:m.verify_module(c,jar,mod,rec,metadata_files={(parent,'.module'):p}))
    def test_no_inherited_credentials_or_java_agents(self):
        with patch.dict(os.environ,{'GITHUB_TOKEN':'secret','GRADLE_OPTS':'-javaagent:wrong.jar',
                                   'ORG_GRADLE_PROJECT_password':'secret','JAVA_TOOL_OPTIONS':'wrong'},clear=True):
            env=m.clean_env(self.f.base)
        self.assertFalse(any(k in env for k in ('GITHUB_TOKEN','GRADLE_OPTS','ORG_GRADLE_PROJECT_password','JAVA_TOOL_OPTIONS')))

if __name__=='__main__':unittest.main()
