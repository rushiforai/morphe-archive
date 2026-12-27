"""Independent comparison of pixels vs a naive clamp-edge reference on actual MPP or patched APK blur DEX code. Android UI/GPU not exercised."""
import pathlib,sys,zipfile,tempfile,subprocess,re,hashlib
from types import SimpleNamespace
asset,enc,ecj=map(pathlib.Path,sys.argv[1:4])
sys.path.insert(0,str(enc))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
from enjarify.mutf8 import decode
here=pathlib.Path(__file__).resolve().parent
z=zipfile.ZipFile(asset)
members=['nicoid/helpers.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [n for n in z.namelist() if re.fullmatch(r'classes(?:\d+)?\.dex',n)]
matches=[(m,c) for m in members for c in DexFile(z.read(m)).classes if c.name==b'e/e/a/PageGlass257']; assert len(matches)==1,matches
m,c=matches[0];c.parseData()
# Keep the executed integer-array implementation(s); platform classes aren't needed for this entry point.
c.data.methods=[v for v in c.data.methods if v.id.name==b'blur' or v.id.name.startswith(b'blur') and b'L' not in v.id.desc]
assert any(v.id.name==b'blur' and v.id.desc==b'([I[IIII)V' for v in c.data.methods),[v.id.name for v in c.data.methods]
c.data.fields=[]
with tempfile.TemporaryDirectory() as t:
 cp=pathlib.Path(t);d=cp/'e/e/a';d.mkdir(parents=True)
 (d/'PageGlass257.class').write_bytes(writeclass.toClassFile(c,options.NONE))
 java=['java','-XX:-UsePerfData','-Xmx384m']
 subprocess.run(java+['-jar',str(ecj),'-17','-nowarn','-proc:none','-cp',str(cp),'-d',str(cp),str(here/'BlurParity7.java')],check=True)
 subprocess.run(java+['-Xverify:all','-cp',str(cp),'e.e.a.BlurParity7'],check=True)
print("asset="+asset.name+" sha256="+hashlib.sha256(asset.read_bytes()).hexdigest()+" DEX="+m)
