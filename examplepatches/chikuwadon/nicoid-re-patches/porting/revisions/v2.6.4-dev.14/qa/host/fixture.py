"""Merge the previous fixture source list with this revision's ABI overrides (without copying either)."""
from pathlib import Path
HERE=Path(__file__).resolve().parent
PREV=HERE.parents[2]/'v2.6.4-dev.13/qa/host'
def view_files():
 dirs=[PREV/'pending-fixture',HERE/'view-overrides']
 files={}
 for root in dirs:
  assert root.is_dir(),root
  files.update({p.relative_to(root):p for p in root.rglob('*.java')})
 return list(files.values())
def helper_stubs():return list((PREV/'helper-stub').rglob('*.java'))
