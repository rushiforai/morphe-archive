"""Stable promotion of the exact reviewed source from its public parent."""
from pathlib import Path
import sys
ROOT=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(ROOT/'porting/revisions/v2.7.0-release'))
from verify import main
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
