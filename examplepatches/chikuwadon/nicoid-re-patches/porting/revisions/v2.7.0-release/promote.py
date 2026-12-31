"""Independent exact approved-candidate promotion for release parity. Does not publish."""
from reproduce import *
DEV='2.6.8-dev.15'
APPROVED='0bd7bdf2e6d63b2715bd80c5a7adaa56c85b2c868ec32edb08c9f47f2b4acb93'
H='nicoid/helpers.mpe'
TYPE='Le/e/a/PatchVersion237;'
import reproduce as r
def raw_local(cache,approved,work,out):
    need(sha(approved)==APPROVED,'unverified accepted MPP')
    cp=r.ensure(cache);tool=work/'tool';tool.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',tool,
        REV/'v2.6.3-dev.9/OverlayDex9.java')
    with ZipFile(approved) as z:
        need(len(z.namelist())==156==len(set(z.namelist())) and z.testzip() is None,'approved archive structure')
        h=work/'helper.dex';h.write_bytes(z.read(H))
        need(h.read_bytes()[:8]==b'dex\n039\0','helper format')
        old=work/'old'
        run('java','-Xmx600m','-cp',cp,r.BAK,'d','-a','28','-j','3',h,'-o',old)
        rel=Path(TYPE[1:-1]+'.smali');src=old/rel
        need(sha(src)==json.loads((r.HERE/'final-owners.json').read_text())['helper'][TYPE],'accepted display type drift')
        text=src.read_text(encoding='utf-8')
        needle='"'+DEV+'"'
        need(text.count(needle)==1,'ambiguous display version')
        target=work/'donor'/rel;target.parent.mkdir(parents=True)
        target.write_text(text.replace(needle,'"'+VERSION+'"'),encoding='utf-8')
        expected=sha(target)
        area=work/'overlay';area.mkdir()
        helper=r.prior.engine.dex_set(h,old,area,work/'donor',{TYPE},set(),cp,tool)
        need(sha(area/'after'/rel)==expected,'promotion not literal-only')
        need(int.from_bytes(helper[88:92],'little')<=65536-8192,'helper method reserve')
        manifest=z.read(M);a=('\r\nVersion: '+DEV+'\r\n').encode()
        need(manifest.count(a)==1,'wrong accepted manifest version')
        changes={H:helper,M:manifest.replace(a,('\r\nVersion: '+VERSION+'\r\n').encode())}
        with ZipFile(out,'x') as result:
            result.comment=z.comment
            for i in z.infolist():
                result.writestr(copy.copy(i),changes[i.filename] if i.filename in changes else z.read(i),compresslevel=9)
        with ZipFile(out) as result:
            need(z.namelist()==result.namelist() and result.testzip() is None and
                 {n for n in z.namelist() if z.read(n)!=result.read(n)}=={H,M},'nonversion promotion change')
    print('STABLE DISPLAY SHA',expected,flush=True)
    return expected

if __name__=='__main__':
    cache,approved,output,work=map(Path,sys.argv[1:])
    work.mkdir()
    raw_local(cache,approved,work,output)
    print('PROMOTED RAW',sha(output),flush=True)
