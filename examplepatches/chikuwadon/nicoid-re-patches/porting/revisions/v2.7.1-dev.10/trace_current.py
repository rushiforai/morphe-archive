"""Only existing Smali control owners changed; retain the complete Java trace."""
from pathlib import Path
import sys
from reproduce import PREV,reviewed,run
def main(work,android,previous,cache,javac):
    reviewed()
    run(sys.executable,'-B',PREV/'trace_current.py',work,android,previous,cache,javac)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
