from pathlib import Path
import sys
HERE=Path(__file__).resolve().parent
ROOT=HERE.parents[2]
sys.path.insert(0,str(ROOT/'porting/revisions/v2.7.1-release'))
sys.path.insert(0,str(ROOT/'porting/source-ownership'))
from reproduce import build
from owner import load
if __name__=='__main__':build(*map(Path,sys.argv[1:]),source_ownership=load(ROOT,HERE))
