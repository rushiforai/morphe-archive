"""Run the actual current candidate scheduler/preferences/controller QA."""
from pathlib import Path
import subprocess,sys
parent,candidate,cache,*_=map(Path,sys.argv[1:])
root=Path(__file__).resolve().parent/'fps'
subprocess.run([sys.executable,'-B',str(root/'host.py'),str(candidate),str(cache)],check=True)
