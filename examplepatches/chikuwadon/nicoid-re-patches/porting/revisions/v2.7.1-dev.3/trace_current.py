from pathlib import Path
import sys,os
from reproduce import REV,PREV,ROOT,run,inputs,prepare_sources,prior272,prior,module
def main(work,android,previous,cache,javac):
    work.mkdir(parents=True,exist_ok=False)
    run(sys.executable,'-B',PREV/'trace_current.py',work/'accepted',android,previous,cache,javac)
    ci=module('build_contract',ROOT/'porting/patcher-compat/ci/current_build.py')
    contract,_,_=ci.load(ROOT)
    parent=ci.fetch(cache,{"version":"2.7.0","bytes":11681223,"sha256":"50c7e03741af8ee0f913411c3b568aa4e8e040c969a681be8ca60a278a9410e7"})
    area=work/'current';area.mkdir();cp=prior.ensure(cache,full=False);roots=inputs(parent,area,cp)
    # Public ABI includes the installed original core; the current helper
    # uses the reviewed dev.2 source calls, already traced above.
    prior272.HERE=prepare_sources(area)
    prior272.compile_sources(roots,cache,area,javac=javac)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
