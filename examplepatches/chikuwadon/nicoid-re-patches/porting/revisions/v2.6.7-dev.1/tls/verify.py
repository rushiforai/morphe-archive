"""Verify read-only TLS diagnostic changes in the actual integrated MPP."""
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile
from zipfile import ZipFile

HERE=Path(__file__).resolve().parent
ROOT=HERE.parents[3]
sys.path.insert(0,str(ROOT/'porting/tests'))
import current_runtime_regression as shared
import change

MEMBER='nicoid/material-slider.mpe'
UNTOUCHED=('MyPageSite299','MyPageSite299$Guard','MyPageWebPolicy299',
           'MyPageBrowse266','WebResourcePolicy265','WebTls265$State',
           'WebTls265$Event','WebTls265$Record')
OWNER='WebTls265'
ADDED='WebTlsDevice267'


def need(ok,message):
    if not ok: raise ValueError(message)


def methods(text):
    return {row.splitlines()[0]:row.split('.end method')[0].strip()
            for row in text.split('.method ')[1:]}


def run(*args):
    subprocess.run([str(x) for x in args],check=True,timeout=60)


def main():
    if len(sys.argv)!=4: raise SystemExit('usage: verify.py BASE CANDIDATE CACHE')
    base,candidate,cache=[Path(x).resolve() for x in sys.argv[1:]]
    need(base!=candidate and not candidate.is_relative_to(cache),
         'keep private candidate outside public input cache')
    # The source build legitimately stores its *public* verified parent in the
    # input cache. Require exact published bytes even when invoked alone.
    need(base.is_file() and base.stat().st_size==11512850 and
         hashlib.file_digest(base.open('rb'),'sha256').hexdigest()==
         'e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063',
         'unverified public parent')
    manifest=json.loads(shared.CACHE_MANIFEST.read_text())
    projector=shared.test_inputs(cache,manifest)
    sys.path.insert(0,str(projector))
    from enjarify.parsedex import DexFile
    from enjarify.mutf8 import decode
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    jars=os.pathsep.join(str(cache/k) for k in sorted(shared.SIZES) if k.startswith('new/'))
    with tempfile.TemporaryDirectory() as d:
        w=Path(d);dirs=[]
        for subject,names,side in ((base,UNTOUCHED+(OWNER,), 'base'),
                                  (candidate,UNTOUCHED+(OWNER,ADDED), 'candidate')):
            with ZipFile(subject) as z: data=z.read(MEMBER)
            inp=w/(side+'.dex');inp.write_bytes(data)
            folder=w/side;dirs.append(folder)
            run('java','-cp',jars,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1',
                '--classes',','.join('Le/e/a/'+x+';' for x in names),'-o',folder,inp)
            for name in names:
                need((folder/'e/e/a'/(name+'.smali')).is_file(),'missing '+name)
        old,new=dirs
        def read(folder,name):return (folder/'e/e/a'/(name+'.smali')).read_text(encoding='utf8')
        for name in UNTOUCHED:
            need(read(old,name)==read(new,name),'unexpected trust/navigation owner delta '+name)
        a,b=read(old,OWNER),read(new,OWNER)
        am,bm=methods(a),methods(b)
        need(am.keys()==bm.keys(),'TLS helper method declaration drift')
        delta={k.split('(')[0].rsplit(' ',1)[-1] for k in am if am[k]!=bm[k]}
        need(delta=={'certificate','details'},'unexpected TLS diagnostic delta')
        cert=change.get_method(b,'certificate');details=change.get_method(b,'details')
        need(cert.count('WebTlsDevice267;->eventClock()')==1,'time sample not wired')
        need(details.count('WebTlsDevice267;->details()')==1
             and re.search(r'if-eqz p1, (:\w+)\s+invoke-static \{\}, Le/e/a/WebTlsDevice267;->details\(\)Ljava/lang/String;\s+move-result-object v0\s+invoke-virtual \{v1, v0\}, Ljava/lang/StringBuilder;->append\(Ljava/lang/String;\)Ljava/lang/StringBuilder;\s+\1\b',details),
             'public CA diagnostic must stay detailed-mode-only')
        guard=change.get_method(read(new,'MyPageSite299$Guard'),'onReceivedSslError')
        first=re.search(r'(?m)^\s*invoke-[^\n]+',guard)
        need(first is not None and 'SslErrorHandler;->cancel()V' in first.group()
             and guard.count('SslErrorHandler;->cancel()V')==1
             and 'SslErrorHandler;->proceed(' not in guard,'SSL refusal not first or missing')
        added=read(new,ADDED)
        bad=('SslErrorHandler;->proceed','setHostnameVerifier','setDefaultHostnameVerifier',
            'setSSLSocketFactory','SSLContext;->init','TrustManagerFactory;->init',
            'X509TrustManager;->checkServerTrusted','KeyStore;->setCertificateEntry',
            'KeyStore;->setKeyEntry','KeyStore;->deleteEntry','KeyStore;->store',
            'KeyStore;->aliases','Ljava/net/','Landroid/webkit/CookieManager;')
        need(not any(x in added for x in bad),'diagnostic code alters trust, network or account scope')
        need('AndroidCAStore' in added and 'KeyStore;->getCertificate(' in added
             and 'system:' in added,'public system-root lookup missing')
        out=w/'projected';target=out/'e/e/a'/(ADDED+'.class');target.parent.mkdir(parents=True)
        found=[c for c in DexFile((w/'candidate.dex').read_bytes()).classes
               if decode(c.name)=='e/e/a/'+ADDED]
        need(len(found)==1,'duplicate diagnostic helper or missing actual owner')
        target.write_bytes(writeclass.toClassFile(found[0],options.NONE))
        # Execute the same 14 boundary assertions on the actual candidate DEX
        # projected to JVM, not a source-built substitute.
        fixtures=w/'fixtures';fixtures.mkdir()
        cp=os.pathsep.join((str(out),str(cache/'deps/api28.jar')))
        run('java','-jar',cache/'deps/ecj.jar','-8','-nowarn','-proc:none','-cp',cp,
            '-d',fixtures,*sorted((HERE/'tests').rglob('*.java')))
        run('java','-Xverify:all','-cp',os.pathsep.join((str(fixtures),cp)),
            'e.e.a.WebTlsDeviceTest')
    print('PASS actual material DEX; unchanged SSL refusal, WebView navigation and credential/policy owners')


if __name__=='__main__':
    main()
