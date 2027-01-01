from pathlib import Path
import sys,json,tempfile
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/'porting/revisions'/('v'+owner)))
from reproduce import *
def actual_comment_tests(candidate,cache,area,tree,cp):
    sys.path.insert(0,str(ROOT/'porting/tests'))
    from current_runtime_regression import test_inputs,CACHE_MANIFEST
    projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
    sys.path.insert(0,str(projector))
    from enjarify.parsedex import DexFile
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    actual=area/'actual';actual.mkdir()
    wanted={OWNER[1:-1],NESTED[1:-1]}
    with ZipFile(candidate) as archive:
        for c in DexFile(archive.read(H)).classes:
            name=c.name.decode('ascii')
            if name in wanted:
                dst=actual/(name+'.class');dst.parent.mkdir(parents=True,exist_ok=True)
                dst.write_bytes(writeclass.toClassFile(c,options.NONE));wanted.remove(name)
    need(not wanted,'missing packaged comment search')
    # Project only the three original static normalization methods; all method
    # code is copied verbatim from the exact candidate's disassembled owner.
    import re
    fold=(tree/'e/e/a/FeedLocalSearch259.smali').read_text()
    header='\n'.join(line for line in fold.splitlines() if line.startswith(('.class ','.super ')))+'\n'
    methods=re.findall(r'^\.method [^\n]+\n.*?^\.end method$',fold,re.M|re.S)
    selected=[m for m in methods if re.search(r' (foldSettings|searchKey|settingsWidth)\(',m.splitlines()[0])]
    need(len(selected)==3,'shared normalizer method projection')
    projection=area/'normalizer';projection.mkdir()
    (projection/'FeedLocalSearch259.smali').write_text(header+'\n\n'.join(selected)+'\n')
    normalizer=area/'normalizer.dex'
    run('java','-cp',cp,prior.SM,'a','-a','26','-j','1',projection,'-o',normalizer)
    for c in DexFile(normalizer.read_bytes()).classes:
        name=c.name.decode('ascii')
        need(name=='e/e/a/FeedLocalSearch259','unexpected normalization projection')
        dst=actual/(name+'.class')
        dst.write_bytes(writeclass.toClassFile(c,options.NONE))
    tests=area/'test-classes';tests.mkdir()
    sources=sorted(p for p in (HERE/'tests').glob('*.java') if p.name!='FeedLocalSearch259.java')
    run('java','-jar',cache/'deps/ecj.jar','-8','-nowarn','-proc:none','-cp',os.pathsep.join(map(str,(actual,cache/'deps/api28.jar'))),'-d',tests,HERE/'java/e/e/a/CommentSearch268.java',*sources)
    for name in ('CommentSearch268.class','CommentSearch268$TextOf.class'):
        (tests/'e/e/a'/name).unlink()
    need(not list(tests.rglob('CommentSearch268*.class')),'actual production type shadowed')
    for test in sources:
        if test.name.endswith('Test.java'):
            run('java','-Xverify:all','-cp',os.pathsep.join(map(str,(actual,tests,cache/'deps/api28.jar'))),'e.e.a.'+test.stem)
    from verify_entry import run_entry
    run_entry(candidate,cache,area,tree,cp,actual)
def main(base,cache,candidate):
    need(base.stat().st_size==BYTES and sha(base)==BASE,'public parent mismatch')
    verify_members(base,candidate)
    lock=json.loads((HERE/'candidate.json').read_text())
    need(sha(candidate)==lock['mpp'],'candidate mismatch')
    cp=prior.ensure(cache,full=False)
    with tempfile.TemporaryDirectory(dir=candidate.parent) as t:
        area=Path(t); a=area/'parent';b=area/'candidate';a.mkdir();b.mkdir()
        pa,_=read_helper(base,a,cp);pb,_=read_helper(candidate,b,cp)
        before,after=census(pa),census(pb)
        need(set(before)==set(after) and {k for k in before if before[k]!=after[k]}==OWNERS,'owner scope')
        need({o:{'before':before[o],'after':after[o]} for o in OWNERS}==lock['owners'],'owner digest')
        ui=UI[1:-1]+'.smali'
        need((pa/ui).read_text().replace('CommentSearch268;->ranges(', 'CommentSearch268;->commentRanges(')==(pb/ui).read_text(),'unexpected UI change')
        need('FeedLocalSearch259;->foldSettings(' in (pb/(OWNER[1:-1]+'.smali')).read_text(),'shared Settings normalizer absent')
        actual_comment_tests(candidate,cache,area,pb,cp)
    print('PASS exact comment search ownership and highlight call route; packaged comment search tests')
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
