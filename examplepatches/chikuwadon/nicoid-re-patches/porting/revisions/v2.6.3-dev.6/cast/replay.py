"""Reproducible stock-free three-stage Cast runtime build, markers handled after separate resource stage."""
import pathlib as P,sys,subprocess,tempfile
root=P.Path(__file__).resolve().parent
mpp,repo,tools,out=map(P.Path,sys.argv[1:5]);cache=list(map(P.Path,sys.argv[5:]));assert cache
with tempfile.TemporaryDirectory(dir=out.parent) as d:
 for i,lock in enumerate(sorted((root/'locks').glob('0[123]-*.json'))):
  dest=out if i==2 else P.Path(d)/f'{i}.mpp'
  subprocess.run([sys.executable,str(root/'build_overlay.py'),str(mpp),str(repo),str(tools),str(lock),*map(str,cache),'--out',str(dest)],check=True);mpp=dest
