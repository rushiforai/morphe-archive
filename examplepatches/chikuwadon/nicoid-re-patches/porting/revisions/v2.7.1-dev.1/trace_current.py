from pathlib import Path
import sys
from reproduce import REV,run,compile_sources
def main(work,android,previous,cache,javac):
    work.mkdir(parents=True,exist_ok=False)
    run(sys.executable,'-B',REV/'v2.6.8-dev.15/trace_current.py',work/'accepted',android,previous,cache,javac)
    compile_sources(cache,work,javac=javac)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
