"""Recreate only the three new Smali from their readable Java, using pinned external tools.
Release build consumes the checked-in Smali; never modifies them or downloads any inputs."""
from pathlib import Path
import argparse, tempfile, subprocess, hashlib, os
HERE=Path(__file__).resolve().parent
def run(*args):subprocess.run(list(map(str,args)),check=True)
def pin(f,h):
 if hashlib.sha256(f.read_bytes()).hexdigest()!=h:raise ValueError('incorrect input: '+f.name)
def main():
 p=argparse.ArgumentParser(description=__doc__)
 for n in ('ecj','r8','android','smali_libs'):p.add_argument(n,type=Path)
 a=p.parse_args()
 pin(a.ecj,'3f3b20eb897228435ed74d7f15de7a2ca637af3156a46e1000a61230bde70562')
 pin(a.r8,'f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3')
 pin(a.android,'cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32')
 pin(a.smali_libs/'smali-baksmali.jar','7d6578dfe5c44f1984b64268e91834432b0942d49e08186a501039dd92b58213')
 with tempfile.TemporaryDirectory() as wd:
  w=Path(wd);c=w/'classes';out=w/'dex';s=w/'smali'
  c.mkdir();out.mkdir()
  stub=w/'FlatUi191.java'
  stub.write_text('package e.e.a; import android.app.Dialog; public class FlatUi191 { public static void dialog233(Dialog d){} public static void dialogExit240(Dialog d){} }')
  run('java','-jar',a.ecj,'-1.8','-g:none','-proc:none','-nowarn','-cp',a.android,'-d',c,HERE/'ExpressiveMotion264.java')
  run('java','-jar',a.ecj,'-1.8','-g:none','-proc:none','-nowarn','-cp',str(a.android)+os.pathsep+str(c),'-d',c,HERE/'DialogEntrance264.java',stub)
  names=[x[1:-1] for x in (HERE/'additions.txt').read_text().splitlines()]
  run('java','-cp',a.r8,'com.android.tools.r8.D8','--release','--no-desugaring','--min-api','21','--lib',a.android,'--classpath',c,'--output',out,*[c/(x+'.class') for x in names])
  run('java','-Xmx160m','-cp',str(a.smali_libs/'*'),'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1',out/'classes.dex','-o',s)
  produced={x.relative_to(s) for x in s.rglob('*.smali')}
  if produced!={Path(x+'.smali') for x in names}:raise ValueError('unexpected donor types')
  for k in produced:
   if (s/k).read_bytes()!=(HERE/'smali'/k).read_bytes():raise ValueError('donor differs: '+str(k))
 print('Java -> Smali match: 3/3')
if __name__=='__main__':main()
