from pathlib import Path
import sys
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/'porting/revisions/v2.7.1-release'))
from verify import main
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
