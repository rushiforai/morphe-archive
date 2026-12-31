"""Current build adapter; only the pinned public parent plus reviewed source."""
from pathlib import Path
import sys
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/'porting/revisions'/('v'+owner)))
from reproduce import build
if __name__=='__main__':build(*map(Path,sys.argv[1:]))
