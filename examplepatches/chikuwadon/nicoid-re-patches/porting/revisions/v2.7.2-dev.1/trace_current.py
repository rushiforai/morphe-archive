"""Keep the existing canonical Java trace unchanged; the import fix is Smali-only."""
from pathlib import Path
import subprocess,sys
PREV=Path(__file__).resolve().parent.parent/'v2.7.1-dev.10'
if __name__=='__main__':subprocess.run([sys.executable,'-B',PREV/'trace_current.py',*sys.argv[1:]],check=True)
