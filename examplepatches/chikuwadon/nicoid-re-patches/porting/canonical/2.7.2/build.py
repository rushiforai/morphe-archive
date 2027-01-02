from pathlib import Path
import subprocess,sys
if __name__=='__main__':subprocess.run([sys.executable,'-B',Path(__file__).resolve().parents[2]/'revisions/v2.7.2-release/reproduce.py',*sys.argv[1:]],check=True)
