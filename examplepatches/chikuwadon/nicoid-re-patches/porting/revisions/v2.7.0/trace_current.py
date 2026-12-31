"""Trace the exact approved production sources, preserving the version-family guard."""
import sys,runpy
from pathlib import Path
accepted=Path(__file__).resolve().parent.parent/'v2.6.8-dev.15'
sys.path.insert(0,str(accepted))
runpy.run_path(str(accepted/'trace_current.py'),run_name='__main__')
