from pathlib import Path
import json,sys,tempfile
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/'porting/revisions'/('v'+owner)))
from reproduce import *
def main(parent,cache,candidate):
    need(parent.stat().st_size==BYTES and sha(parent)==BASE,'wrong public parent')
    lock=json.loads((HERE/'candidate.json').read_text())
    need(sha(candidate)==lock['mpp'],'candidate SHA mismatch')
    verify_members(parent,candidate,lock['members'])
    cp=prior.ensure(cache,full=False)
    with tempfile.TemporaryDirectory(dir=candidate.parent) as t:
        area=Path(t);before_area=area/'before';after_area=area/'after'
        before_area.mkdir();after_area.mkdir()
        before=inputs(parent,before_area,cp);after={}
        with ZipFile(candidate) as z:
            for k,n in sorted(KEYS.items()):
                dex=after_area/(k+'.dex');dex.write_bytes(z.read(n));tree=after_area/k
                api={'035':'23','037':'24','038':'26','039':'28'}[dex.read_bytes()[4:7].decode()]
                run('java','-Xmx600m','-cp',cp,BAK,'d','-a',api,'-j','3',dex,'-o',tree)
                after[k]=tree
                prior_c=census(before[k][0]);new_c=census(tree)
                delta={o:{'before':prior_c.get(o),'after':new_c[o]} for o in new_c if new_c[o]!=prior_c.get(o)}
                need(not set(prior_c)-set(new_c) and delta==lock['owners'].get(k,{}),'candidate DEX scope '+k)
                raw=dex.read_bytes();need(raw[:8]==before[k][1].read_bytes()[:8],'candidate dex format '+k)
                need(all(int.from_bytes(raw[i:i+4],'little')<=65536-8192 for i in (64,80,88)),'candidate DEX references '+k)
        pin=material_pins()
        with ZipFile(parent) as source, ZipFile(candidate) as z:
            pin.verify_candidate(z,area,cp,run,HERE/'material-lock.json')
            compare=[]
            for i,archive in enumerate((source,z)):
                root_dex=area/('loader-'+str(i)+'.dex');root_tree=area/('loader-'+str(i))
                root_dex.write_bytes(archive.read('classes.dex'))
                run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1',root_dex,'-o',root_tree)
                compare.append(census(root_tree))
            need(compare[0].keys()==compare[1].keys() and {k for k in compare[0] if compare[0][k]!=compare[1][k]}=={pin.TYPE},'unrelated Manager loader mutation')
        comments=area/'comments';comments.mkdir()
        run(sys.executable,'-B',HERE/'verify_previous_comments.py',candidate,cache,comments,after['helper'])
        # Each feature test receives exact assembled owner trees; no compiled
        # historical source is used as a substitute for the candidate.
        for check in sorted((HERE/'tests').glob('verify_*.py')):
            run(sys.executable,'-B',check,parent,candidate,cache,after['helper'],after['material'],after['native'])
    print('PASS exact integrated DEX ownership, reference limits, original comment regressions and new feature tests')
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
