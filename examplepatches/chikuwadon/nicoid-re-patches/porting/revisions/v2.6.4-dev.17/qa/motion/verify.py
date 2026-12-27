"""Project final MPP's actual changed methods to the host, reusing dev.9 and dev.12 fixtures."""
import os,shutil,subprocess,sys,tempfile
from pathlib import Path
def main():
 if len(sys.argv)!=5:raise SystemExit("verify.py MPP_OR_HELPER_DEX REPOSITORY ECJ_JAR SMALI_CLASSPATH (set PYTHONPATH to enjarify)")
 pkg,repo,ecj=map(lambda s:Path(s).resolve(),sys.argv[1:4]);cp=sys.argv[4]
 here=Path(__file__).resolve().parent; rev=repo/'porting/revisions'
 with tempfile.TemporaryDirectory() as td:
  q=Path(td)/'qa';q.mkdir()
  for name in ['Probe.java','AdvancedProbe.java','probe.py']:
   shutil.copyfile(rev/'v2.6.4-dev.12/swipe/qa'/name,q/name)
  subprocess.run([sys.executable,'-B',str(here/'addqa.py')],cwd=td,check=True)
  subprocess.run([sys.executable,'-B',str(q/'probe.py'),str(pkg),str(rev/'v2.6.4-dev.9/advanced/qa/test_advanced.py'),str(ecj),cp],check=True)
if __name__=='__main__':main()
