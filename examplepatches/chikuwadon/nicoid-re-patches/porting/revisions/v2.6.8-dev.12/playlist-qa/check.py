"""Run small fixtures on actual MPP model classes. --source used ONLY for local preintegration."""
from pathlib import Path
import sys,os,subprocess,json,tempfile,argparse
from zipfile import ZipFile
here=Path(__file__).resolve().parent
root=here.parents[3]
sys.path.insert(0,str(root/'porting/tests'))
from current_runtime_regression import PROJECTOR,ENJARIFY,ZIP_SHA,SIZES,CACHE_MANIFEST,check_input
def run(candidate,cache,source):
    manifest=json.loads(CACHE_MANIFEST.read_text());tool=cache/PROJECTOR
    check_input(tool,ZIP_SHA,376107)
    for k in ('deps/api28.jar','deps/ecj.jar'):check_input(cache/k,manifest[k]['sha256'],SIZES[k])
    sys.path.insert(0,str(tool/('enjarify-'+ENJARIFY)))
    from enjarify.parsedex import DexFile
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    from enjarify import dalvikformats
    orig=dalvikformats.decode
    def signed(shorts,pos,op):
        end,args=orig(shorts,pos,op)
        if op==0x17 and args[-1]>=1<<31:args[-1]-=1<<32
        return end,args
    dalvikformats.decode=signed
    # Keep the actual methods under test; do not introduce dummy Android or network services.
    subset={'LocalPlaylistData':{'<init>','array','object','required','hasFolder','folder','delete','toString'},
            'HistoryRules':{'id','videoIdAt'},'PlaylistSummary262':{'index','seconds'},
            'ContentFilterId193':{'<clinit>','rules','blocked'},
            'ContentFilterId193$1':{'<init>','removeEldestEntry'}}
    whole={'ContentFilterId193$Rule','ContentFilterRules','ContentFilterRules$Rule'}
    models={'PlaylistRepair268','PlaylistRepair268$Store','PlaylistRepair268$Plan'}
    owners=set(subset)|whole|(set() if source else models)
    ecj=cache/'deps/ecj.jar';android=cache/'deps/api28.jar'
    with tempfile.TemporaryDirectory() as d:
        d=Path(d); seen=set()
        with ZipFile(candidate) as z:
            for c in DexFile(z.read('nicoid/helpers.mpe')).classes:
                n=c.name.decode('ascii')
                if not n.startswith('e/e/a/'):continue
                owner=n[6:]
                if owner not in owners:continue
                if owner in subset:
                    c.parseData();c.data.methods=[m for m in c.data.methods if m.id.name.decode() in subset[owner]]
                    if {m.id.name.decode() for m in c.data.methods}!=subset[owner]:raise ValueError(owner+' changed')
                o=d/(n+'.class');o.parent.mkdir(parents=True,exist_ok=True);o.write_bytes(writeclass.toClassFile(c,options.NONE));seen.add(owner)
        if owners!=seen:raise ValueError('missing '+str(owners-seen))
        cp=os.pathsep.join(map(str,(d,android)))
        # DEX projection omits the Java InnerClasses metadata. Compile the test using
        # the donor solely for signature resolution, then remove ALL donor model
        # classes when the test must exercise the actual emitted DEX.
        tc=d/'test-classes';tc.mkdir()
        cmd=['java','-jar',ecj,'-8','-proc:none','-g:none','-nowarn','-encoding','UTF-8','-cp',cp,'-d',tc]
        cmd.append(here.parent/'java/e/e/a/PlaylistRepair268.java')
        subprocess.run(cmd+[here/'PlaylistRepair268Test.java'],check=True)
        if not source:
            compiled=list((tc/'e/e/a').glob('PlaylistRepair268*.class'))
            for f in compiled:
                if not f.name.startswith('PlaylistRepair268Test'):
                    f.unlink()
            assert not any(not f.name.startswith('PlaylistRepair268Test') for f in (tc/'e/e/a').glob('PlaylistRepair268*.class'))
        subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join(map(str,(tc,d,android))),'e.e.a.PlaylistRepair268Test'],check=True)
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('candidate',type=Path);p.add_argument('cache',type=Path);p.add_argument('--source',action='store_true');a=p.parse_args();run(a.candidate,a.cache.resolve(),a.source)
