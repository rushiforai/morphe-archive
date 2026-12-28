"""CodeQL compiles the actual newly changed Java; reuse verified adjacent inputs."""
import hashlib,json,os,subprocess,sys
from pathlib import Path
from zipfile import ZipFile
import codeql_seed as seed
HERE=Path(__file__).resolve().parent;ROOT=HERE.parents[2]
def main():
 work,android,adjacent,tools=map(Path,sys.argv[1:5]);javac=sys.argv[5:];work.mkdir(parents=True,exist_ok=False)
 if hashlib.sha256(android.read_bytes()).hexdigest()!='cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32':raise ValueError('unverified Android compiler input')
 seed.stage(seed.SEED,work/'abi');abi=work/'compiler-only.jar'
 subprocess.run([sys.executable,'-B',str(HERE.parent/'v2.6.5-dev.12/compile_abi.py'),str(ROOT/'porting/tools/helper_compile_stubs.py'),str(work/'abi'),str(abi)],check=True)
 aar=adjacent/'media3-common.aar';media=adjacent/'media3-common.jar'
 if hashlib.sha256(aar.read_bytes()).hexdigest()!='0a0a63a7b8a04373dcec765d9172c3b5013f3945ffe5dc98192bbadc4f9f6d8e':raise ValueError('unverified Media3 compiler input')
 with ZipFile(aar) as z:
  if z.read('classes.jar')!=media.read_bytes():raise ValueError('unverified Media3 classes')
 cfg=json.loads((HERE/'candidate.json').read_text())
 actual=sorted((HERE/'java/e/e/a').glob('*.java'))
 if [p.stem for p in actual]!=sorted(cfg['families']):raise ValueError('unreviewed current Java source set')
 out=work/'classes';out.mkdir()
 cp=os.pathsep.join(map(str,(abi,android,media)))
 subprocess.run([*javac,'-source','8','-target','8','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(out),*map(str,actual)],check=True)
 pins=json.loads((HERE.parent/'v2.6.3-dev.4/inputs.json').read_text())
 resolved=[]
 for k in sorted(pins):
  if k.startswith('new/'):
   f=tools/k
   if hashlib.sha256(f.read_bytes()).hexdigest()!=pins[k]['sha256']:raise ValueError('unverified QA compiler input '+k)
   resolved.append(f)
 qa=sorted((HERE/'qa').glob('*.java'))
 if not qa:raise ValueError('missing current independent QA source')
 if 'version = 2.6.5' in (ROOT/'gradle.properties').read_text().splitlines():
  release=HERE.parent/'v2.6.5-release/ReleaseParity265.java'
  if not release.is_file():raise ValueError('missing immutable stable release parity source')
  qa.append(release)
 qaout=work/'qa';qaout.mkdir()
 predecessor=HERE.parent/'v2.6.5-dev.16/qa/Effective16.java'
 subprocess.run([*javac,'-source','17','-target','17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,resolved)),'-d',str(qaout),str(predecessor),*map(str,qa)],check=True)
 print('PASS traced',len(actual),'current app Java and',len(qa),'applied QA Java source files; no extra MPP rebuild')
if __name__=='__main__':main()
