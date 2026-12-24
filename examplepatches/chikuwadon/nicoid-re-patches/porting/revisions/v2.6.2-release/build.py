"""Private reproducible source overlay, no network or Git writes. Usage: python3 build.py original.mpp /smali/jars candidate.mpp"""
from pathlib import Path
from zipfile import ZipFile
from tempfile import TemporaryDirectory
from hashlib import sha256 as S
import subprocess as sp,sys,shutil,struct,copy,json
base,tools,out=map(lambda p:Path(p).resolve(),sys.argv[1:4]); here=Path(__file__).resolve().parent
assert S(base.read_bytes()).hexdigest()=='dc93be4ee4562886a41cc256eb482ece869b0099dbae184781d5788555f2adfd'
version=(here/'version.txt').read_text().strip();watches=json.loads((here/'changes.json').read_text())
raw={'helpers':'nicoid/helpers.mpe','delta':'nicoid/method-delta.dex'}
def H(x):return S(x).hexdigest()
# Exact tools (names may differ between local capsules).
pins={'136c5c4653d6531bd7b6f10f35f8691cb96432e727d30b4d5579826ee01e9419','1ed236266d7dc4907aade0b19a34f77efac25342b63c8ace52e579039941b389'}
assert pins<={H(f.read_bytes()) for f in tools.glob('*.jar') if 'smali' in f.name.lower()}
def dex(command,*args):
 sp.run(['java','-Xmx1300m','-cp',str(tools/'*'),'org.jf.'+command+'.Main',*map(str,args)],check=True)
with TemporaryDirectory(dir=out.parent) as td,ZipFile(base)as z:
 t=Path(td); repl={}; records=[]
 for kind,entry in raw.items():
  slab=t/(kind+'.dex');slab.write_bytes(z.read(entry)); tree=t/kind
  dex('baksmali','d','-a','28','-j','4',slab,'-o',tree)
  for f in sorted((here/'overlay'/kind).rglob('*.smali')):
   rel=f.relative_to(here/'overlay'/kind); dst=tree/rel;record=watches[kind+'/'+rel.as_posix()]
   assert (H(dst.read_bytes()) if dst.exists() else None)==record[0],rel
   assert H(f.read_bytes())==record[1],rel
   dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(f,dst);records.append(kind+'/'+str(rel))
  dex('smali','a','-a','28','-j','1',tree,'-o',slab)
  repl[entry]=slab.read_bytes()
  refs=struct.unpack_from('<I',repl[entry],88)[0]
  if kind=='helpers': assert 65536-refs>=8192,refs
  print(kind,refs,'method refs,',65536-refs,'remaining')
 assert sorted(records)==sorted(watches.keys())
 # Both Java Desktop and Android Manager use the same exact mandatory inventory.
 names=sorted('L'+k[len('helpers/'):-6]+';' for k,(old,new) in watches.items() if old is None and k.startswith('helpers/'))
 assert names and len(set(names))==len(names)
 jname='app/nicoid/patches/LegacyOkHttpPrune262.class';root='classes.dex';oj=t/'old.class';nj=t/'new.class';oj.write_bytes(z.read(jname));nfile=t/'names.txt';nfile.write_text('\n'.join(names)+'\n')
 ecj=Path(sys.argv[4]).resolve();exp=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
 sp.run(['java','-jar',str(ecj),'-17','-nowarn',*exp,'-d',str(t),str(here/'Inventory262.java')],check=True)
 sp.run(['java',*exp,'-cp',str(t),'Inventory262',str(oj),str(nj),str(nfile)],check=True)
 repl[jname]=nj.read_bytes()
 slab=t/'root.dex';slab.write_bytes(z.read(root));tree=t/'root';dex('baksmali','d','-a','28','-j','4',slab,'-o',tree)
 pin=tree/(jname[:-6]+'.smali');src=pin.read_text();a='    const/16 v1, 0x2e3\n\n    new-array v2, v1, [Ljava/lang/String;'
 b='    const-string v3, "Le/e/a/PlayerPanel311;"\n\n    const/16 v25, 0x2e2\n\n    aput-object v3, v2, v25'
 assert src.count(a)==src.count(b)==1
 pin.write_text(src.replace(a,a.replace('0x2e3',hex(739+len(names)))).replace(b,b+''.join(f'\n    const-string v3, "{n}"\n    const/16 v25, {hex(739+i)}\n    aput-object v3, v2, v25\n' for i,n in enumerate(names))))
 # Manager loads the outer DEX on ART, including Android 8 (API 26/27).
 dex('smali','a','-a','26','-j','1',tree,'-o',slab);repl[root]=slab.read_bytes()
 print('Added reviewed mandatory class owners:',len(names));
 manifest='META-INF/MANIFEST.MF';m=z.read(manifest);assert m.count(b'\r\nVersion: 2.6.1\r\n')==1
 repl[manifest]=m.replace(b'\r\nVersion: 2.6.1\r\n',b'\r\nVersion: '+version.encode()+b'\r\n')
 with ZipFile(out,'w',compresslevel=9) as b:
  for info in z.infolist():b.writestr(copy.copy(info),repl.get(info.filename,z.read(info.filename)),compresslevel=9)
 with ZipFile(out)as b:
  assert b.testzip() is None and z.namelist()==b.namelist() and {n for n in z.namelist() if z.read(n)!=b.read(n)}==set(repl)
 print(out.name,out.stat().st_size,H(out.read_bytes()))
