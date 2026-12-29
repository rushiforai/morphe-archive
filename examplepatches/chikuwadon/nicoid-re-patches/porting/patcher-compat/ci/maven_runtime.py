"""Resolve a published Morphe engine from its official Maven JVM runtime variant.

A separate official runtime only when a verified Desktop has not been published;
no old-host substitutions, dependency version overrides, or synthesized fat JAR.
The canary must still exercise the MPP, compatibility fixture and stock gates.
"""
from __future__ import annotations

import concurrent.futures
import hashlib
import json
import os
import re
import subprocess
import tempfile
from dataclasses import dataclass
from pathlib import Path
from urllib.parse import urlsplit
from zipfile import ZipFile

ROOT=Path(__file__).resolve().parents[3]
ENGINE=('io.github.morpheapp','morphe-patcher')
REPOS={'central':'https://repo.maven.apache.org/maven2',
       'google':'https://dl.google.com/dl/android/maven2',
       'jitpack':'https://jitpack.io'}
PART=re.compile(r'[A-Za-z0-9][A-Za-z0-9_.-]{0,159}\Z')
VERSION=re.compile(r'(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)(?:-[0-9A-Za-z]+(?:\.[0-9A-Za-z]+)*)?\Z')
MAX_JAR=64<<20
MAX_METADATA=4<<20
MAX_ARTIFACTS=128
MAX_METADATA_FILES=256

class UnverifiedRuntime(ValueError):
    """An incomplete/unverified dependency graph must never execute."""

def need(cond,why):
    if not cond:
        raise UnverifiedRuntime('UNTESTED: official Maven runtime: '+why)

def coord(g,a,v):
    for x in (g,a,v):
        need(isinstance(x,str) and PART.fullmatch(x) and '..' not in x,'unsafe coordinate')
    need(all(p for p in g.split('.')) and 'SNAPSHOT' not in v.upper() and not v.lower().startswith('latest'),
         'unfixed coordinate')
    return g,a,v

def repo_for(g):
    if g=='com.github.MorpheApp' or g.startswith('com.github.MorpheApp.'):return 'jitpack'
    if g=='com.android' or g.startswith('com.android.') or g=='androidx' or g.startswith('androidx.'):return 'google'
    return 'central'

def relative(c,name):
    g,a,v=coord(*c)
    need(name in {a+'-'+v+x for x in ('.pom','.module','.jar','.pom.sha1','.module.sha1','.jar.sha1')},'noncanonical artifact')
    return '/'.join([g.replace('.','/'),a,v,name])

def sha(path,kind='sha256'):
    with path.open('rb') as f:return hashlib.file_digest(f,kind).hexdigest()

def clean_env(home):
    # No auth tokens, Gradle init scripts, Java agents, or project properties
    # inherited by the independent dependency resolver. System paths/JDK and
    # ordinary trust/proxy configuration only; no private stock or MPP here.
    allow=('PATH','JAVA_HOME','LANG','LC_ALL','LC_CTYPE','TZ','SYSTEMROOT','WINDIR',
           'HTTPS_PROXY','HTTP_PROXY','NO_PROXY','https_proxy','http_proxy','no_proxy',
           'SSL_CERT_FILE','SSL_CERT_DIR')
    env={k:os.environ[k] for k in allow if k in os.environ}
    # Repository-specific credentials must never be forwarded; do not accept
    # proxy URL userinfo from inherited context.
    for key in tuple(env):
        if key.lower().endswith('_proxy') and key.lower()!='no_proxy':
            p=urlsplit(env[key]);need(not p.username and not p.password,'proxy credentials not supported')
    env.update(HOME=str(home),USERPROFILE=str(home),GRADLE_USER_HOME=str(home/'gradle'))
    return env

def official_sha1(c,name,env,mirror=None):
    repo=repo_for(c[0]); rel=relative(c,name+'.sha1')
    if mirror is not None:
        file=Path(mirror[repo])/rel
        need(file.is_file(),'missing published checksum: '+':'.join(c)+' '+name)
        need(file.stat().st_size<=256,'invalid checksum length')
        data=file.read_bytes()
    else:
        url=REPOS[repo]+'/'+rel
        # No dependency-supplied URLs, auth or curl configuration. Checksum
        # responses are tiny; only fixed official repository TLS endpoints.
        cmd=['curl','--disable','--fail','--silent','--show-error','--location',
             '--proto','=https','--proto-redir','=https','--max-redirs','3',
             '--connect-timeout','8','--max-time','20','--max-filesize','256',
             '--write-out','\n%{url_effective}',url]
        try:
            data,actual=subprocess.check_output(cmd,env=env,timeout=25).rsplit(b'\n',1)
        except (ValueError,subprocess.SubprocessError,OSError) as e:
            raise UnverifiedRuntime('UNTESTED: official checksum unavailable: '+':'.join(c)+' '+name) from e
        target=urlsplit(actual.decode())
        need(target.scheme=='https' and target.hostname==urlsplit(REPOS[repo]).hostname and
             not target.username and not target.password and target.port in (None,443),
             'checksum redirect left publisher repository')
    m=re.fullmatch(rb'\s*([0-9A-Fa-f]{40})\s*(?:\s+\*?[^\r\n]+)?\s*',data)
    need(m is not None,'malformed published SHA-1')
    return m[1].decode().lower()

def validate_bytes(c,path,expected):
    name=path.name
    relative(c,name)
    n=path.stat().st_size
    need(0<n<=(MAX_JAR if name.endswith('.jar') else MAX_METADATA),'artifact size limit')
    need(sha(path,'sha1')==expected,'publisher checksum mismatch: '+':'.join(c)+' '+name)
    return {'coordinate':':'.join(c),'file':name,'bytes':n,
            'sha1_published':expected,'sha256':sha(path)}

def verify_module(c,jar,module,receipt,root=False,metadata_files=None):
    if module is None:
        need(not root,'publisher runtime module metadata absent')
        return
    metadata=json.loads(module.read_text(encoding='utf-8'))
    component=metadata.get('component',{})
    published=(component.get('group'),component.get('module'),component.get('version'))
    # JitPack's documented multi-module coordinate is com.github.User.Repo:Module:Tag.
    # Actual Smali publication's component names the umbrella repository.
    # Permit only the same MorpheApp repository/commit mapping with exact binary
    # hash below; never accept unrelated coordinates or another version.
    jitpack_module=(repo_for(c[0])=='jitpack' and published[0]=='com.github.MorpheApp'
                    and isinstance(published[1],str) and PART.fullmatch(published[1])
                    and c[0]==published[0]+'.'+published[1] and c[2]==published[2])
    # Kotlin multiplatform publishes target modules whose component names the
    # common umbrella. Accept only a *verified* same group/version parent
    # module with an explicit exact JVM runtime available-at relationship.
    kmp=False
    if metadata_files and None not in published and published[0]==c[0] and published[2]==c[2]:
        parent=metadata_files.get((published,'.module'))
        if parent:
            obj=json.loads(parent.read_text(encoding='utf-8'))
            identifier=obj.get('component',{})
            for variant in obj.get('variants',[]):
                attrs=variant.get('attributes',{});at=variant.get('available-at',{})
                kmp=kmp or ((identifier.get('group'),identifier.get('module'),identifier.get('version'))==published
                    and attrs.get('org.gradle.category')=='library' and attrs.get('org.gradle.usage')=='java-runtime'
                    and attrs.get('org.jetbrains.kotlin.platform.type')=='jvm'
                    and (at.get('group'),at.get('module'),at.get('version'))==c
                    and at.get('url')=='../../'+c[1]+'/'+c[2]+'/'+c[1]+'-'+c[2]+'.module')
    need(published==c or jitpack_module or kmp,'module coordinate mismatch')
    # JitPack documentation variants may reuse binary basenames but represent
    # different bytes. They are not on the selected runtime classpath.
    files=[x for variant in metadata.get('variants',[])
           if variant.get('attributes',{}).get('org.gradle.category')!='documentation'
           and (not root or variant.get('attributes',{}).get('org.gradle.usage')=='java-runtime')
           for x in variant.get('files',[])
           if x.get('name')==jar.name and x.get('url')==jar.name]
    need(bool(files),'selected binary missing from publisher metadata: '+':'.join(c))
    checks={}
    for item in files:
        # Some publisher modules (e.g. Guava variants) intentionally contain
        # only the file name/URL. The independently acquired jar sidecar is
        # still mandatory; reject every size/hash that *is* supplied.
        if 'size' in item:need(item['size']==receipt['bytes'],'publisher binary size mismatch')
        for kind in ('sha512','sha256','sha1'):
            if kind in item:
                need(item[kind]==sha(jar,kind),'publisher binary module hash mismatch: '+':'.join(c))
                checks[kind]=item[kind]
    need(not root or 'sha256' in checks or 'sha512' in checks,'engine has no strong published runtime digest')
    receipt['module_hashes']=checks

def embedded_engine(jar,target):
    with ZipFile(jar) as z:
        name='app/morphe/patcher/version.properties'
        need(z.namelist().count(name)==1 and z.getinfo(name).file_size<4096,'ambiguous embedded engine version')
        versions=re.findall(r'^version=([^\r\n]+)$',z.read(name).decode().replace('\r\n','\n'),re.M)
        need(versions==[target],'embedded engine version mismatch')

@dataclass(frozen=True)
class MavenRuntime:
    engine_jar: Path
    jars: tuple[Path,...]
    graph_sha256: str
    artifact_hashes: dict
    receipt: dict
    @property
    def classpath(self):return os.pathsep.join(map(str,self.jars))

# Generated project uses only Gradle's built-in Java schema. A custom resolvable
# configuration avoids invoking an ambient Java compiler or project build.
SCRIPT=r"""
plugins { id 'java-base' }
repositories {
    exclusiveContent {
        forRepository { maven { url = uri(REPO_JITPACK) } }
        filter { includeGroupByRegex('com\\.github\\.MorpheApp(\\..*)?') }
    }
    exclusiveContent {
        forRepository { maven { url = uri(REPO_GOOGLE) } }
        filter { includeGroupByRegex('com\\.android(\\..*)?'); includeGroupByRegex('androidx(\\..*)?') }
    }
    maven { url = uri(REPO_CENTRAL) }
}
configurations {
    runtimeClosure {
        canBeResolved = true
        canBeConsumed = false
        attributes {
            attribute(org.gradle.api.attributes.Usage.USAGE_ATTRIBUTE, objects.named(org.gradle.api.attributes.Usage, 'java-runtime'))
            attribute(org.gradle.api.attributes.Category.CATEGORY_ATTRIBUTE, objects.named(org.gradle.api.attributes.Category, 'library'))
            attribute(org.gradle.api.attributes.LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(org.gradle.api.attributes.LibraryElements, 'jar'))
            attribute(org.gradle.api.attributes.Bundling.BUNDLING_ATTRIBUTE, objects.named(org.gradle.api.attributes.Bundling, 'external'))
            attribute(org.gradle.api.attributes.java.TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 21)
            attribute(org.gradle.api.attributes.java.TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE, objects.named(org.gradle.api.attributes.java.TargetJvmEnvironment, 'standard-jvm'))
            attribute(org.gradle.api.attributes.Attribute.of('org.jetbrains.kotlin.platform.type', String), 'jvm')
        }
    }
}
dependencies { runtimeClosure 'io.github.morpheapp:morphe-patcher:ENGINE_TARGET' }
tasks.register('resolveRuntime') {
    doLast {
        def cfg = configurations.runtimeClosure
        def result = cfg.incoming.resolutionResult
        def components = result.allComponents.findAll { it.id != result.root.id }
        def edges = result.allDependencies.collect { d ->
            if (!(d instanceof org.gradle.api.artifacts.result.ResolvedDependencyResult) ||
                !(d.requested instanceof org.gradle.api.artifacts.component.ModuleComponentSelector) ||
                !(d.selected.id instanceof org.gradle.api.artifacts.component.ModuleComponentIdentifier))
                throw new GradleException('Unresolved or substituted module')
            [from:d.from.id.displayName, group:d.requested.group, artifact:d.requested.module,
             requested:d.requested.version, selected:d.selected.id.displayName,
             variant:d.resolvedVariant.displayName]
        }
        def nodes = components.collect { c ->
            if (!(c.id instanceof org.gradle.api.artifacts.component.ModuleComponentIdentifier))
                throw new GradleException('Non-module in runtime graph')
            [group:c.id.group, artifact:c.id.module, version:c.id.version]
        }
        def artifacts = cfg.resolvedConfiguration.resolvedArtifacts.collect { a ->
            def id=a.moduleVersion.id
            if(a.extension!='jar' || a.classifier!=null || a.name!=id.name ||
                a.file.name!=id.name+'-'+id.version+'.jar')
                throw new GradleException('Unexpected runtime binary variant')
            [group:id.group, artifact:id.name, version:id.version, path:a.file.absolutePath]
        }
        if (artifacts.size()==0 || artifacts.size()>128)
            throw new GradleException('Runtime artifact count outside bounded scope')
        file('graph.json').text=groovy.json.JsonOutput.toJson([nodes:nodes, edges:edges, artifacts:artifacts])
    }
}
"""

def resolve(target,cache,*,gradle=None,repositories=None):
    """The optional local mirror/Gradle parameters are test-only injections.

    Production canary calls resolve(target,cache) exclusively. A repository
    directory is never taken from an environment variable, CLI or upstream.
    """
    need(isinstance(target,str) and VERSION.fullmatch(target),'invalid engine version')
    cache=Path(cache).resolve();cache.mkdir(parents=True,exist_ok=True)
    work=Path(tempfile.mkdtemp(prefix='morphe-maven-'+target+'-',dir=cache))
    home=work/'home';home.mkdir();env=clean_env(home)
    mirror=None if repositories is None else {k:Path(repositories[k]).resolve() for k in REPOS}
    if mirror:need(all(p.is_dir() for p in mirror.values()),'invalid test mirror')
    origins=REPOS if mirror is None else {k:v.as_uri() for k,v in mirror.items()}
    script=SCRIPT.replace('ENGINE_TARGET',target)
    for k,u in origins.items():
        script=script.replace('REPO_'+k.upper(),json.dumps(u))
    (work/'settings.gradle').write_text("rootProject.name = 'morphe-official-runtime'\n")
    (work/'build.gradle').write_text(script)
    # Wrapper JAR and distribution SHA-256 are the already reviewed project's
    # exact toolchain inputs. No plugin resolution through the project itself.
    executable=Path(gradle).resolve() if gradle is not None else ROOT/'gradlew'
    cmd=[str(executable),'--project-dir',str(work),'--no-daemon','--console=plain','--max-workers','4',
         '-Dorg.gradle.internal.http.connectionTimeout=10000','-Dorg.gradle.internal.http.socketTimeout=20000','resolveRuntime']
    if mirror:cmd.insert(1,'--offline')
    try:
        with (work/'resolution.log').open('wb') as out:
            subprocess.run(cmd,cwd=work,env=env,stdout=out,stderr=subprocess.STDOUT,check=True,timeout=240)
    except (subprocess.SubprocessError,OSError) as e:
        # Expose bounded resolver diagnostics without dumping environment or credentials.
        log = work/'resolution.log'
        if log.is_file():
            for line in log.read_text(errors='replace').splitlines()[-80:]:
                if any(marker in line.lower() for marker in ('token', 'password', 'authorization', 'credential', 'https://', 'http://')):
                    continue
                print(line, flush=True)
        raise UnverifiedRuntime('UNTESTED: Gradle could not resolve published runtime graph') from e
    graph=json.loads((work/'graph.json').read_text())
    nodes={coord(n['group'],n['artifact'],n['version']) for n in graph['nodes']}
    root=(*ENGINE,target)
    need(root in nodes and len(nodes)<=MAX_ARTIFACTS+16,'engine coordinate not selected')
    node_names={':'.join(c) for c in nodes}
    for e in graph['edges']:
        need(e['selected'] in node_names,'unresolved graph edge')
        if e['requested']:coord(e['group'],e['artifact'],e['requested'])
    artifacts={}
    for a in graph['artifacts']:
        c=coord(a['group'],a['artifact'],a['version'])
        path=Path(a['path']).resolve()
        base=mirror[repo_for(c[0])] if mirror else home/'gradle/caches/modules-2/files-2.1'
        need(path.is_relative_to(base) and c in nodes and c not in artifacts and
             path.name==c[1]+'-'+c[2]+'.jar' and path.is_file(),'unexpected resolved artifact identity')
        artifacts[c]=path
    need(root in artifacts and 0<len(artifacts)<=MAX_ARTIFACTS,'missing engine artifact')
    need(sum(p.stat().st_size for p in artifacts.values())<=256<<20,'aggregate runtime size limit')
    # Verify actual raw metadata used by the isolated resolver, including
    # conflict candidates, parents/BOMs. For local fixtures use mirror data.
    metadata={}
    roots=[(repo,p) for repo,p in mirror.items()] if mirror else [(None,home/'gradle/caches/modules-2/files-2.1')]
    for repo,base in roots:
        for path in base.rglob('*'):
            if path.suffix not in ('.pom','.module') or not path.is_file():continue
            parts=path.relative_to(base).parts
            c=coord('.'.join(parts[:-3]),parts[-3],parts[-2]) if mirror else coord(parts[0],parts[1],parts[2])
            need(repo is None or repo_for(c[0])==repo,'metadata repository mismatch')
            relative(c,path.name)
            key=(c,path.suffix)
            need(key not in metadata,'ambiguous metadata bytes')
            metadata[key]=path
    need(len(metadata)<=MAX_METADATA_FILES and all(any((c,s) in metadata for s in ('.pom','.module')) for c in nodes),
         'missing resolved metadata')
    # This never derives approval from a locally generated digest; every used
    # jar/metadata file has its publisher sidecar, and modules additionally
    # bind selected actual runtime binary hashes. All before engine execution.
    entries=[(c,p) for c,p in artifacts.items()]+[(c,p) for (c,_),p in metadata.items()]
    def checked(item):
        c,p=item
        return validate_bytes(c,p,official_sha1(c,p.name,env,mirror))
    pool=concurrent.futures.ThreadPoolExecutor(max_workers=8)
    pending=[pool.submit(checked,e) for e in entries]
    try:
        records=[f.result() for f in concurrent.futures.as_completed(pending,timeout=150)]
    except concurrent.futures.TimeoutError as e:
        raise UnverifiedRuntime('UNTESTED: publisher hash checking exceeded time bound') from e
    finally:
        pool.shutdown(wait=True,cancel_futures=True)
    index={(r['coordinate'],r['file']):r for r in records}
    classes=set()
    for c,jar in artifacts.items():
        with ZipFile(jar) as z:
            need(z.testzip() is None,'corrupt runtime JAR')
            classnames=[n for n in z.namelist() if n.endswith('.class') and not n.startswith('META-INF/') and n!='module-info.class']
            need(len(classnames)==len(set(classnames)) and not classes.intersection(classnames),'ambiguous runtime class definition')
            need(c==root or not any(n.startswith('app/morphe/patcher/') for n in classnames),'unexpected engine classes in dependency')
            classes.update(classnames)
        record=index[(':'.join(c),jar.name)]
        verify_module(c,jar,metadata.get((c,'.module')),record,c==root,metadata)
        if c!=root:
            with ZipFile(jar) as z:
                need('app/morphe/patcher/version.properties' not in z.namelist(),'duplicate engine in dependency')
    embedded_engine(artifacts[root],target)
    ordered=[root]+sorted(c for c in artifacts if c!=root)
    closure=[index[(':'.join(c),artifacts[c].name)] for c in ordered]
    identity={'engine':target,'nodes':sorted(node_names),'edges':sorted(graph['edges'],key=lambda e:json.dumps(e,sort_keys=True)),
              'classpath':closure,'metadata':sorted([r for r in records if not r['file'].endswith('.jar')],key=lambda r:(r['coordinate'],r['file']))}
    digest=hashlib.sha256(json.dumps(identity,sort_keys=True,separators=(',',':')).encode()).hexdigest()
    receipt=dict(identity,graph_sha256=digest,root_sha256=closure[0]['sha256'],source='official Maven' if not mirror else 'local mirror test')
    (work/'receipt.json').write_text(json.dumps(receipt,indent=2,sort_keys=True)+'\n')
    return MavenRuntime(artifacts[root],tuple(artifacts[c] for c in ordered),digest,
                        {r['coordinate']:r['sha256'] for r in closure},receipt)
