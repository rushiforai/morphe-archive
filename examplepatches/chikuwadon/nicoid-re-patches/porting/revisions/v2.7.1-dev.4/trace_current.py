from pathlib import Path
import os,sys
from reproduce import ROOT,DEV2,DEV3,run,inputs,prepare_sources,base2,prior,module,plan,shorts_overlays,abi_roots
def main(work,android,previous,cache,javac):
    work.mkdir(parents=True,exist_ok=False)
    run(sys.executable,'-B',DEV3/'trace_current.py',work/'accepted',android,previous,cache,javac)
    ci=module('canonical_trace274',ROOT/'porting/patcher-compat/ci/current_build.py')
    contract,_,_=ci.load(ROOT);parent=ci.fetch(cache,{"version":"2.7.0","bytes":11681223,"sha256":"50c7e03741af8ee0f913411c3b568aa4e8e040c969a681be8ca60a278a9410e7"})
    area=work/'shorts';area.mkdir();cp=prior.ensure(cache,full=False);roots=inputs(parent,area,cp)
    p,_=plan();trees={k:area/('donor-'+k) for k in roots}
    for t in trees.values():t.mkdir()
    shorts_overlays(roots,trees,area,p)
    # Keep earlier Java extraction and compile only actual new/replaced
    # sources. Reuse the already traced current helper classpath.
    current=work/'accepted'/'current'/'compiled'
    path=prior.make_abi(abi_roots(roots,trees,area),area)
    new_sources=sorted(x for x in (Path(__file__).resolve().parent/'java').rglob('*.java'))
    new_stubs=sorted(x for x in (Path(__file__).resolve().parent/'compile-only').rglob('*.java'))
    sup=area/'supplemental';sup.mkdir();out=area/'compiled';out.mkdir()
    prefix=[javac,'-source','8','-target','8','-g:none','-encoding','UTF-8','-proc:none']
    deps=[current,path,cache/'deps/api28.jar']
    if new_stubs:run(*prefix,'-cp',os.pathsep.join(map(str,deps)),'-d',sup,*new_stubs)
    if new_sources:run(*prefix,'-cp',os.pathsep.join(map(str,[sup,*deps])),'-d',out,*new_sources)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
