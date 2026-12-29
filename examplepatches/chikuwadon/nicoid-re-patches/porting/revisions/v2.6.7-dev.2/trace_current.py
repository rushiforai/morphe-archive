"""Trace actual cumulative Java source without building an intermediate MPP."""
from pathlib import Path
import sys
from reproduce import PREV,run,source_files,compile_sources,need
work,android,previous,cache,javac=map(Path,sys.argv[1:])
work.mkdir(parents=True,exist_ok=False)
trace=work/'previous'
run(sys.executable,'-B',PREV/'trace_current.py',trace,android,previous,cache,javac)
if source_files():
    # Preceding trace reconstructs the exact public ABI and compiles dev.1
    # production source. Reuse those same job-local inputs rather than
    # rebuilding D8/Smali or acquiring a preceding private MPP.
    abi=trace/'compiler-only.jar'
    need(abi.is_file(),'preceding public ABI unavailable')
    target=work/'current-java';target.mkdir()
    compile_sources(target,cache,abi,javac=javac,prior_classes=trace/'compiled')
