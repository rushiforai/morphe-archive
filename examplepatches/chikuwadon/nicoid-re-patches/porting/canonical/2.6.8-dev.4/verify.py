"""Verify the exact integrated candidate against its public parent."""
from pathlib import Path
import sys
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/'porting/revisions'/('v'+owner)))
from verify import main
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
