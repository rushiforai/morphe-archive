from pathlib import Path
import sys
from reproduce import ROOT,REV,run,inputs,compile_sources,compile_search,prior,module
def main(work,android,previous,cache,javac):
    work.mkdir(parents=True,exist_ok=False)
    run(sys.executable,'-B',REV/'v2.7.1-dev.1/trace_current.py',work/'accepted',android,previous,cache,javac)
    ci=module('build_contract',ROOT/'porting/patcher-compat/ci/current_build.py')
    contract,_,_=ci.load(ROOT)
    parent=ci.fetch(cache,contract['public_parent'])
    area=work/'current-abi';area.mkdir();cp=prior.ensure(cache,full=False)
    roots=inputs(parent,area,cp)
    compile_sources(roots,cache,area,javac=javac)
    search=work/'search-current';search.mkdir();compile_search(cache,search,javac=javac)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
