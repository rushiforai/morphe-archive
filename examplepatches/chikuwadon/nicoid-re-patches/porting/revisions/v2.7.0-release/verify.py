"""Independent final-candidate ownership, previous regressions and actual new rules."""
from pathlib import Path
from zipfile import ZipFile
import sys,json,os,tempfile,io
from reproduce import *
sys.path.insert(0,str(HERE))
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST

def new_rules(candidate,cache,work,projector):
    sys.path.insert(0,str(projector))
    from enjarify.parsedex import DexFile
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    from enjarify import dalvikformats
    old_decode=dalvikformats.decode
    def signed(shorts,pos,opcode):
        end,args=old_decode(shorts,pos,opcode)
        if opcode==0x17 and args[-1]>=1<<31:args[-1]-=1<<32
        return end,args
    dalvikformats.decode=signed
    out=work/'actual-rules';out.mkdir()
    with ZipFile(candidate) as z:
        for c in DexFile(z.read(KEYS['helper'])).classes:
            name=c.name.decode('ascii')
            if name.startswith(('e/e/a/LocalNgRules268','e/e/a/CommentSearch268','e/e/a/LiveLinkUri268','com/google/re2j/')):
                f=out/(name+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
    dalvikformats.decode=old_decode
    tests=work/'test-classes';tests.mkdir()
    pure=[HERE/'java/e/e/a'/(n+'.java') for n in ('LocalNgRules268','CommentSearch268','LiveLinkUri268')]
    run('java','-jar',cache/'deps/ecj.jar','-8','-nowarn','-proc:none','-cp',cache/'deps/re2j.jar','-d',tests,*pure,*sorted((HERE/'tests').glob('*.java')))
    for name in ('LocalNgRules268','CommentSearch268','LiveLinkUri268'):
        for f in (tests/'e/e/a').glob(name+'*.class'):
            if not f.name.startswith(name+'Test'):f.unlink()
    for name in ('LocalNgRules268Test','CommentSearch268Test','LiveLinkUri268Test'):
        run('java','-Xverify:all','-cp',os.pathsep.join(map(str,(out,tests))),'e.e.a.'+name)

def no_experimental_ledger(archive):
    # Check actual emitted code, both registries and nested asset archives, not just source filenames.
    forbidden=(b"watchstats",b"watchtime268",b"settingsstatsbackup268",b"nicoid_watch_stats",
               b"nicoid_stats_",b"show_watch_stats_menu",b"statsproperties268",b"viewing statistics",
               "視聴統計".encode(),"觀看統計".encode())
    def scan(z,depth=0):
        need(depth<=3,"nested archive depth")
        for name in z.namelist():
            data=z.read(name);lower=data.lower()
            need(not any(t in lower or t in name.lower().encode() for t in forbidden),"removed ledger symbol in "+name)
            if data[:4]==b"PK\x03\x04":
                with ZipFile(io.BytesIO(data)) as inner:scan(inner,depth+1)
    scan(archive)
    print("PASS experimental viewing ledger absent from both loaders, helper DEX, native payload and nested assets",flush=True)

def main(base,cache,candidate,*,raw=False):
    contract=json.loads((RELEASE/'candidate.json').read_text()) if not raw else None
    reviewed=json.loads((RELEASE/'final-owners.json').read_text())
    restored=json.loads((HERE/'restored-owners.json').read_text())
    need(sha(base)==BASE and (raw or sha(candidate)==contract['mpp']),'candidate identity')
    cp=ensure(cache)
    projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
    with tempfile.TemporaryDirectory() as t:
        work=Path(t);roots={}
        with ZipFile(base) as a,ZipFile(candidate) as b:
            need(a.testzip() is None and b.testzip() is None,'ZIP CRC')
            no_experimental_ledger(b)
            additions=set(b.namelist())-set(a.namelist())
            need(additions=={'nicoid/licenses/local-ng268/'+p.name for p in (HERE/'licenses').glob('*.txt')},'unexpected archive entries')
            delta={n for n in a.namelist() if a.read(n)!=b.read(n)}|additions
            need(delta=={'META-INF/MANIFEST.MF','app/nicoid/patches/LegacyOkHttpPrune262.class','classes.dex',KEYS['helper'],KEYS['native'],'nicoid/resources.zip'}|additions,'unowned archive mutation')
            if contract:need(sorted(delta)==contract['changed_members'],'manifest delta')
            for n in additions:need(b.read(n)==(HERE/'licenses'/n.split('/')[-1]).read_bytes(),'license integrity')
            need(b.read(M)==a.read(M).replace(b'\r\nVersion: 2.6.7\r\n',b'\r\nVersion: 2.7.0\r\n'),'version')
            for key,rows in reviewed.items():
                old,new=map(prior.class_types,(a.read(KEYS[key]),b.read(KEYS[key])))
                expected=set(rows)-old
                need(new-old==expected and not old-new,'class inventory drift '+key)
                dex=work/(key+'.dex');dex.write_bytes(b.read(KEYS[key]));tree=work/key
                need(set(restored[key]).isdisjoint(rows),'restored owner overlap')
                selected=set(rows)|set(restored[key])
                if key=='helper': selected.update('Le/e/a/'+n+';' for n in ('VideoDetails','SeriesMetadata215','VideoLinks267','Dev113','VideoMenu274','VideoInfoMenus267','UiDialogs'))
                if key=='native': selected.update('Lcom/sauzask/nicoid/'+n+';' for n in ('NicoidVideoInfoActivity','NicoidActivity','NicoidVideoPlayerMenuFragment','NicoidVideoFragment','NicoidVideoPlayerMenuFragment$b','NicoidVideoPlayerMenuFragment$c','NicoidVideoPlayerMenuFragment$k'))
                selected&=new
                api={'035':'23','037':'24','038':'26','039':'28'}[dex.read_bytes()[4:7].decode()]
                run('java','-Xmx600m','-cp',cp,BAK,'d','-a',api,'-j','3','--classes',','.join(sorted(selected)),dex,'-o',tree)
                actual=census(tree)
                need(set(actual)==selected and all(actual[k]==v for k,v in rows.items()),'final definition drift '+key)
                need(all(actual[k]==v for k,v in restored[key].items()),'stock owner restoration drift '+key)
                roots[key]=tree
            # Prior TLS policy, certificate and both Material payloads are byte-identical to authenticated stable.
            for n in ('nicoid/material-slider.mpe','nicoid/material-stable.mpe'):need(a.read(n)==b.read(n),'TLS/Material drift')
            import verify_live268
            verify_live268.audit_resources(a.read('nicoid/resources.zip'),b.read('nicoid/resources.zip'),ROOT)
            verify_live268.audit_dex(roots['helper'],roots['native'])
            # Only AndroidManifest.xml may differ in the nested resource archive; every other resource
            # includes the unchanged R46 certificate and exact original verification policies.
            with ZipFile(io.BytesIO(a.read('nicoid/resources.zip'))) as za, ZipFile(io.BytesIO(b.read('nicoid/resources.zip'))) as zb:
                need(za.namelist()==zb.namelist() and [n for n in za.namelist() if za.read(n)!=zb.read(n)]==['AndroidManifest.xml'],'live manifest scope')
                need(zb.read('AndroidManifest.xml')==module('live_manifest',HERE/'live_manifest.py').edit_manifest(za.read('AndroidManifest.xml')),'live filter delta')
            # Check the old exact versioned TLS chain again on the preserved resource.
            with ZipFile(io.BytesIO(b.read('nicoid/resources.zip'))) as z:
                certs=[n for n in z.namelist() if 'r46' in n.lower()]
                need(len(certs)==1,'missing pinned R46 cert');cert=work/'r46.der';cert.write_bytes(z.read(certs[0]))
            tls=REV/'v2.6.7-dev.3/tls'
            run(sys.executable,'-I','-B','-c','import sys,pathlib;sys.path.insert(0,sys.argv[1]);import verify;verify.verify_chain(pathlib.Path(sys.argv[2]).read_bytes())',tls,cert)
        from decoder_audit import audit_decoder
        audit_decoder(roots['helper'])
        from ui_contract import audit,geometry
        audit(roots["helper"]);geometry()
        from feature_contract import audit_features
        audit_features(roots["helper"],roots["native"])
        new_rules(candidate,cache,work,projector)
        run(sys.executable,'-B',HERE/'playlist-qa/check.py',candidate,cache)
        # Previous series/menu regressions run against actual bytes, not the Java donor.
        run(sys.executable,'-B',REV/'v2.6.7-dev.1/series/test_series.py','--smali',roots['helper'],'--mpp',candidate,'--cache',cache)
        run(sys.executable,'-B',REV/'v2.6.7-dev.1/menu/test_menu.py','--ecj',cache/'deps/ecj.jar','--candidate-helper',roots['helper'],'--candidate-native',roots['native'],'--tool-cache',cache,'--enjarify',projector)
    # The actual public v2.6.7 Entry is pinned and identical to the previously accepted current class.
    run(sys.executable,'-B',HERE/'comment_current.py',base,candidate,cache,'--summary-no-period')
    print('PASS final owner hashes, complete archive scope, TLS, actual matcher/search, playlist, retained series/menu/comment regressions',flush=True)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
