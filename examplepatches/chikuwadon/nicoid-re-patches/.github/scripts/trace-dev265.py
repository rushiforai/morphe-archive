"""Trace actual dev.12 runtime Java and compatibility QA sources, not a second MPP.
The small reviewed ABI declaration seed is independently matched to canonical
post-hook bytecode by reproduce.py. All stubs remain transient compiler inputs.
"""
import hashlib,importlib.util,os,shutil,subprocess,sys
from pathlib import Path
from zipfile import ZipFile

ROOT=Path(__file__).resolve().parents[2]
REV=ROOT/'porting/revisions/v2.6.5-dev.12'
SOURCES=('CastQueue265','DestinationIndex265','PlayingRows265','QueueDialog265','QueueSession265','Registration265','SessionOrder265')
MEDIA_URL='https://dl.google.com/dl/android/maven2/androidx/media3/media3-common/1.11.2/media3-common-1.11.2.aar'
MEDIA_SHA='0a0a63a7b8a04373dcec765d9172c3b5013f3945ffe5dc98192bbadc4f9f6d8e'
ANDROID_SHA='cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32'

def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m

def trace(work,android,tools,javac,*,extra_qa_sources=()):
    work.mkdir(parents=True,exist_ok=False)
    need(sha(android)==ANDROID_SHA,'unverified Android compiler dependency')
    seed=module('codeql_seed265',REV/'codeql_seed.py')
    seed.stage(seed.SEED,work/'abi')
    abi=work/'compiler-only.jar'
    subprocess.run([sys.executable,'-B',str(REV/'compile_abi.py'),str(ROOT/'porting/tools/helper_compile_stubs.py'),str(work/'abi'),str(abi)],check=True)
    # Media3 is already embedded at this exact version. javac needs its real
    # Player.Listener parent; this pinned AAR is trace-only, never a new runtime dependency.
    aar=work/'media3-common.aar'
    if shared:=os.environ.get('NICOID_TRACE_MEDIA_AAR'):
        shutil.copyfile(shared,aar)
    else:
        subprocess.run(['curl','--disable','--proto','=https','--proto-redir','=https','--fail','--silent','--show-error','--location','--retry','2','--connect-timeout','10','--max-time','90','--max-filesize','3000000',MEDIA_URL,'-o',str(aar)],check=True)
    need(sha(aar)==MEDIA_SHA,'unverified Media3 compiler dependency')
    media=work/'media3-common.jar'
    with ZipFile(aar) as z:
        need(z.namelist().count('classes.jar')==1 and z.testzip() is None,'invalid Media3 AAR');media.write_bytes(z.read('classes.jar'))
    with ZipFile(media) as z:
        need(z.testzip() is None and {'androidx/media3/common/Player.class','androidx/media3/common/Player$Listener.class'}.issubset(z.namelist()),'invalid Media3 compiler classes')
    actual=sorted((REV/'java/e/e/a').glob('*.java'))
    need(tuple(p.stem for p in actual)==SOURCES,'unreviewed production Java source set')
    out=work/'classes';out.mkdir()
    cp=os.pathsep.join(map(str,(abi,android,media)))
    subprocess.run([*javac,'-source','8','-target','8','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(out),*map(str,actual)],check=True)
    qa=work/'qa';qa.mkdir()
    # Reuse the exact verified tool jars acquired by the existing adjacent
    # trace-private-build-tools.py step. Fail if any is missing or different.
    import json
    pins=json.loads((ROOT/'porting/revisions/v2.6.3-dev.4/inputs.json').read_text());paths=[tools/name for name in sorted(pins) if name.startswith('new/')]
    for name,artifact in zip([n for n in sorted(pins) if n.startswith('new/')],paths):need(sha(artifact)==pins[name]['sha256'],'unverified QA dependency '+name)
    qafiles=[REV/'qa'/name for name in ('CastFlow265.java','CheckBridgeTypes265.java','DexAudit265.java','DexEdges265.java')]
    qafiles.append(ROOT/'porting/patcher-compat/ci/AppOnlyProjection.java')
    # All additional sources have the same flags and exact independently
    # verified tool classpath. Reject duplicate names before combining.
    extra=list(extra_qa_sources)
    need(len({p.name for p in qafiles+extra})==len(qafiles)+len(extra),
         'conflicting compatibility QA source name')
    need(all(p.is_file() and p.resolve()==p for p in extra),'missing/unsafe QA input')
    qafiles.extend(extra)
    subprocess.run([*javac,'-source','17','-target','17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,paths)),'-d',str(qa),*map(str,qafiles)],check=True)
    test=[REV/'tests'/name for name in ('SessionOrder265Test.java','DestinationIndex265Test.java')]+[REV/'qa/IndependentSession265.java']
    subprocess.run([*javac,'-source','8','-target','8','-proc:none','-encoding','UTF-8','-cp',str(out),'-d',str(qa),*map(str,test)],check=True)
    print('PASS traced',len(actual),'real app Java,',len(qafiles)+len(test),'QA Java sources; no MPP rebuild')

if __name__=='__main__':
    if len(sys.argv)<5:raise SystemExit('usage: trace-dev265.py work verified-android.jar existing-tool-cache javac [compiler args]')
    trace(*map(Path,sys.argv[1:4]),sys.argv[4:])
