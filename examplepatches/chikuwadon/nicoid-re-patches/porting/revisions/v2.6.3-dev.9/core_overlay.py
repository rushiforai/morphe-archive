"""Exact reviewed app-state, playback-clock and parsing edits for dev.9."""
from pathlib import Path as P
import hashlib,subprocess,sys,tempfile
HERE=P(__file__).resolve().parent
BASE='046cba1119e05232b5b8cc5f01dacab36a1e6d46f3a36bdfc84aa0b8d7f185bf'
NAMES=('BulkSelection','LocalPlaylistData','CommentClock','Media3VideoPlayer','HistoryRules','VideoInfoCounts','VideoCountRules','PatchVersion237')
def sha(b):return hashlib.sha256(b).hexdigest()
def run(*a):subprocess.run([str(x) for x in a],check=True)
def must(x,m):
 if not x:raise ValueError(m)
def patch(tree):
 run(sys.executable,HERE/'ui/apply.py',tree)
 run(sys.executable,HERE/'ui/apply_move.py',tree)
 run(sys.executable,HERE/'playback/apply.py',tree)
 app=tree/'e/e/a'
 with tempfile.TemporaryDirectory(dir=tree.parent) as wd:
  t=P(wd);run(sys.executable,HERE/'qa/patch_history_url.py',app/'HistoryRules.smali',t/'HistoryRules.smali')
  run(sys.executable,HERE/'qa/patch_counts.py',app,t)
  for n in ('HistoryRules','VideoInfoCounts','VideoCountRules'):(app/(n+'.smali')).write_bytes((t/(n+'.smali')).read_bytes())
 v=app/'PatchVersion237.smali';s=v.read_text();must(s.count('"2.6.3-dev.8"')==1,'version anchor');v.write_text(s.replace('"2.6.3-dev.8"','"2.6.3-dev.9"'))
