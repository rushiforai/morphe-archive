from pathlib import Path
import json,sys,tempfile
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/'porting/revisions'/('v'+owner)))
from reproduce import *

def registry_audit(source,candidate,cache,area,root_pair):
    reg=module('strict274',DEV3/'registry_current.py')
    p,old_p=plan();new=set(p['helper_add'])|set(old_p['helper_add'])
    a,b=[(tree/(reg.REG+'.smali')).read_text() for tree in root_pair]
    original,op=reg.extract(a);final,fp=reg.extract(b)
    need(len(original)==1829 and op==563 and reg.hashset(original)==reg.SET and final==original|new and fp==op+len(new),'new helper registry mismatch')
    marker='    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L'+reg.REG+';->ADDED221:Ljava/util/Set;'
    insert=''.join('    const-string v3, "'+n+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for n in sorted(new))
    need(a.count(marker)==1 and a.replace(marker,insert+marker)==b,'unexpected Manager registry edit')
    asm=module('asm_audit273',REV/'v2.6.4-dev.20/registry_asm.py')
    tool=area/'registry-audit';tool.mkdir()
    cp=asm.compile_tool(REV/'v2.6.4-dev.9/qa/JvmRegistryAudit.java',cache,tool,lambda *args:run('java',*args))
    old=tool/'old.class';after=tool/'candidate.class';items=tool/'additions.txt'
    old.write_bytes(source.read(reg.REG+'.class'));after.write_bytes(candidate.read(reg.REG+'.class'));items.write_text('\n'.join(sorted(new))+'\n')
    run('java','-Xmx240m','-cp',cp,'JvmRegistryAudit',old,after,items)
    print('PASS both exact helper registries, native donor types excluded')
def main(parent,cache,candidate,lock_path=None):
    need(parent.stat().st_size==BYTES and sha(parent)==BASE,'public parent')
    lock=json.loads((lock_path or HERE/'candidate.json').read_text());need(sha(candidate)==lock['mpp'],'candidate SHA')
    verify_members(parent,candidate,lock['members'])
    cp=prior.ensure(cache,full=False)
    with tempfile.TemporaryDirectory(dir=candidate.parent) as t:
        area=Path(t);a=area/'before';b=area/'after';a.mkdir();b.mkdir()
        before=inputs(parent,a,cp);after={}
        with ZipFile(parent) as source, ZipFile(candidate) as z:
            for key,n in sorted(KEYS.items()):
                d=b/(key+'.dex');d.write_bytes(z.read(n));tree=b/key;after[key]=tree
                magic=d.read_bytes()[:8];api={'035':'23','037':'24','038':'26','039':'28'}[magic[4:7].decode()]
                run('java','-Xmx600m','-cp',cp,BAK,'d','-a',api,'-j','3',d,'-o',tree)
                old_c=census(before[key][0]);new_c=census(tree)
                delta={n:{'before':old_c.get(n),'after':new_c[n]} for n in new_c if new_c[n]!=old_c.get(n)}
                need(not set(old_c)-set(new_c) and delta==lock['owners'].get(key,{}),'actual owner scope '+key)
                raw=d.read_bytes();need(magic==before[key][1].read_bytes()[:8] and all(int.from_bytes(raw[i:i+4],'little')<=65536-8192 for i in (64,80,88)),'DEX reference capacity '+key)
            pin=base2.material_pins();pin.verify_candidate(z,area,cp,run,HERE/'material-lock.json')
            root_pair=[]
            for i,archive in enumerate((source,z)):
                d=area/('root-'+str(i)+'.dex');tree=area/('root-'+str(i))
                d.write_bytes(archive.read('classes.dex'))
                run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1',d,'-o',tree);root_pair.append(tree)
            ca,cb=map(census,root_pair)
            need(ca.keys()==cb.keys() and {k for k in ca if ca[k]!=cb[k]}=={pin.TYPE,'Lapp/nicoid/patches/LegacyOkHttpPrune262;'},'unrelated Manager loader changes')
            registry_audit(source,z,cache,area,root_pair)
        c=area/'comments';c.mkdir()
        run(sys.executable,'-B',DEV2/'verify_previous_comments.py',candidate,cache,c,after['helper'])
        for folder in (DEV2/'tests',DEV3/'tests',DEV4/'tests',DEV5/'tests',DEV6/'tests',DEV7/'tests',DEV8/'tests',PREV/'tests',HERE/'tests'):
            for check in sorted(folder.glob('verify_*.py')):
                # The source-pinned extension replays the entire accepted
                # motion suite plus the new checks exactly once.
                if check==DEV2/'tests/verify_motion.py':continue
                # The SHA-pinned replay advances only the three intentionally
                # corrected scoped social/icon-factory owners and preserves every other gate.
                if check==DEV6/'tests/verify_shorts_playback.py':continue
                # Re-run all of the prior feed checks using the source-pinned
                # updated 100/5 fixture and exact structural threshold gates.
                if check.parent==DEV7/'tests' and check.name in ('verify_feed.py','verify_feed_host.py','verify_shorts_followup.py'):continue
                run(sys.executable,'-B',check,parent,candidate,cache,after['helper'],after['material'],after['native'])
    print('PASS integrated FPS and Shorts 100-item prefetch/feed/list/playback, shared motion, app-bar and inherited actual MPP behavior')
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
