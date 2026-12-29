"""Trace every new actual Java source with the same app-owner ABI as the build."""
from pathlib import Path
import sys
from reproduce import REV,ROOT,ensure,inputs,compile_sources,module,KEYS,source_files,run
work,android,previous,cache,javac=map(Path,sys.argv[1:])
work.mkdir(parents=True,exist_ok=False)
# Preserve the preceding release's independently traced tool sources.
run(sys.executable,'-B',REV/'v2.6.6-dev.3/trace_current.py',work/'previous-tools',android,previous,cache,javac)
if source_files():
    ci=module('current_contract',ROOT/'porting/patcher-compat/ci/current_build.py')
    contract,_,_=ci.load(ROOT)
    base=ci.fetch(cache,contract['public_parent'])
    cp=ensure(cache,full=False)
    roots=inputs(base,work,cp,tuple(KEYS))
    compile_sources(roots,work,cache,javac=javac)
