from pathlib import Path
import subprocess,sys
ROOT=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(ROOT/'porting/revisions/v2.7.1-release'))
from verify import main
if __name__=='__main__':
    main(*map(Path,sys.argv[1:]))
    subprocess.run([sys.executable,'-B',ROOT/'porting/source-ownership/test_owner.py'],check=True)
