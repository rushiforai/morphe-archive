"""Trace release-candidate production and audit Java (without publishing/re-running R8)."""
import argparse,hashlib,json,os,subprocess,sys,zipfile
from pathlib import Path as P
HERE=P(__file__).resolve().parent;D8=HERE.parent/'v2.6.3-dev.8'
p=argparse.ArgumentParser();p.add_argument('cache',type=P);p.add_argument('output',type=P);p.add_argument('--javac',required=True);p.add_argument('--java21-home',required=True,type=P);a=p.parse_args()
cache=a.cache.resolve();out=a.output.resolve();out.mkdir(parents=True,exist_ok=True)
subprocess.run([sys.executable,str(D8/'trace_sources.py'),str(cache),str(out/'dev8'),'--javac',a.javac,'--java21-home',str(a.java21_home)],check=True)
# Obtain the official platform archive, not a made-up Apache API stub.
sys.path.insert(0,str(D8));from fetch_material_inputs import acquire
lock=json.loads((D8/'sdk-lock.json').read_text());archive=cache/'material-sdk37/platform-37.2_r02.zip';acquire(archive,lock)
with zipfile.ZipFile(archive) as z:b=z.read('android-37.2/optional/org.apache.http.legacy.jar')
if len(b)!=304659 or hashlib.sha256(b).hexdigest()!='778c2174e5b734900d096da3609b7eefe688e45e9748afa05c4158ee5f6b6e58':raise ValueError('wrong Apache optional platform API')
jar=out/'apache-legacy.jar';jar.write_bytes(b)
d=out/'relay';d.mkdir()
subprocess.run([a.javac,'-proc:none','--release','8','-classpath',str(jar),'-d',str(d),str(HERE/'security/LegacyRelay9.java'),str(HERE/'security/RelayGateTest.java')],check=True)
cp=os.pathsep.join(str(x) for x in sorted((cache/'new').glob('*.jar'))+[out/'dev8/stock8'])
exp=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
src=[HERE/'OverlayDex9.java',HERE/'Registry9.java',HERE/'api/ApiGuardDexGate.java',*sorted((HERE/'audit').glob('*.java')),*[HERE/'security'/s for s in ('O2References.java','PortReferences.java','SecurityBoundaryAudit.java')]]
d=out/'audits';d.mkdir()
subprocess.run([a.javac,'-proc:none','-source','21','-target','21','--system',str(a.java21_home),*exp,'-classpath',cp,'-d',str(d),*map(str,src)],check=True)
print('PASS: final audit relay runtime, exact dual-runtime registry and DEX overlay/audit compilation',flush=True)
