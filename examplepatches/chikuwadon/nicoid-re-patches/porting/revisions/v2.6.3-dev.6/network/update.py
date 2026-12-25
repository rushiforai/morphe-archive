"""Update the isolated networking runtime using a complete official D8 donor.
The closure retains all previous class names + any newly referenced donor type.
No existing OkHttp, Okio, TLS policy or app code is replaced."""
from pathlib import Path
import argparse,copy,hashlib,json,re,shutil,subprocess,tempfile,zipfile
HERE=Path(__file__).resolve().parent
REV=HERE.parents[1]
BASE='a740b684544ae3952b006d40e7a5ccf987b3e38fc180187b4704655f8d96165c'
HELPER='nicoid/helpers.mpe'
INDEX='app/nicoid/patches/LegacyOkHttpPrune262.class'
MF='META-INF/MANIFEST.MF'
NOTICE='nicoid/licenses/network238/NOTICE.txt'
NS='nicoid/network238/'
def must(ok,why):
 if not ok: raise ValueError(why)
def hashfile(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def once(s,a,b):
 must(s.count(a)==1,'unexpected source anchor');return s.replace(a,b)
def tool(*a):subprocess.run([str(k) for k in a],check=True)
def build(base,tools,cache,out):
 must(hashfile(base)==BASE,'wrong input MPP')
 lock=json.loads((HERE/'inputs.json').read_text())
 pins=json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
 for k,p in pins.items():must(hashfile(tools/k)==p['sha256'],'wrong tool '+k)
 jars={}
 for row in lock:
  p=cache/(row['sha256']+'.jar');must(p.stat().st_size==row['bytes'] and hashfile(p)==row['sha256'],'wrong official artifact');jars[row['module']]=p
 cp=':'.join(str(tools/k) for k in pins if k.startswith('new/'))
 java=Path(shutil.which('java')).resolve();jh=java.parent.parent
 def sm(w,*a):tool(java,'-XX:ActiveProcessorCount=2','-Xmx480m','-cp',cp,'com.android.tools.smali.'+w+'.Main',*a)
 def dis(path,tree,api):sm('baksmali','d','-a',str(api),'-j','2',path,'-o',tree)
 def asm(tree,path,api):sm('smali','a','-a',str(api),'-j','1',tree,'-o',path)
 with tempfile.TemporaryDirectory(dir=out.parent) as d,zipfile.ZipFile(base) as z:
  t=Path(d); ui=t/'ui';lib=t/'lib';root=t/'root'; h=t/'helper.dex';manager=t/'manager.dex';h.write_bytes(z.read(HELPER));manager.write_bytes(z.read('classes.dex'))
  dis(h,ui,28);dis(manager,root,26)
  program=[jars['kotlin-stdlib'],jars['annotation-jvm']]
  tool(java,'-XX:ActiveProcessorCount=2','-Xmx512m','-cp',tools/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--lib',tools/'deps/api28.jar','--lib',jh,'--output',t,*program)
  dis(t/'classes.dex',lib,28)
  oldtree=ui/NS
  ns=('kotlin','androidx')
  donor={f.relative_to(lib).as_posix()[:-6]:f for f in lib.rglob('*.smali')}
  must(all(k.startswith(('kotlin/','androidx/')) for k in donor),'unexpected donor namespace')
  old={f.relative_to(oldtree).as_posix()[:-6]:f for n in ns for f in (oldtree/n).rglob('*.smali')}
  must(len(old)==366 and old.keys()<=donor.keys(),'old class ABI lost')
  # Form the transitive type closure from every retained ABI root. Strings in
  # metadata may name Kotlin aliases (e.g. kotlin/Int); don't count alias text
  # as a definition; external instruction linkage is audited after assembly.
  live=set(old);todo=list(sorted(live))
  ref=lambda s:set(re.findall(r'L((?:kotlin|androidx)/[^;\s\"]+);',s)) | {n.replace('.','/') for n in re.findall(r'"((?:kotlin|androidx)\.[A-Za-z0-9_.$]+)"',s)}
  while todo:
   n=todo.pop()
   add=(ref(donor[n].read_text())&donor.keys())-live
   live.update(add);todo.extend(sorted(add))
  def reloc(s):return re.sub(r'"((?:kotlin|androidx)\.[A-Za-z0-9_.$]+)"',r'"nicoid.network238.\1"',re.sub(r'L(kotlin|androidx)/',r'Lnicoid/network238/\1/',s))
  for n in sorted(live):
   f=oldtree/(n+'.smali');f.parent.mkdir(parents=True,exist_ok=True);f.write_text(reloc(donor[n].read_text()))
  added=sorted('L'+NS+n+';' for n in live-old.keys());must(added and all(n.startswith('L'+NS+'kotlin/') for n in added),'unexpected new root')
  (t/'added').write_text('\n'.join(added)+'\n')
  ver=ui/'e/e/a/PatchVersion237.smali';ver.write_text(once(ver.read_text(),'"2.6.3-dev.5"','"2.6.3-dev.6"'))
  asm(ui,h,28);hb=h.read_bytes()
  must(hb[:8]==b'dex\n039\0' and int.from_bytes(hb[88:92],'little')<=65536-8192,'helper method-id headroom would fall below 8192')
  # Add exact, complete newly introduced descriptors to the existing reviewed
  # required-class list, so stock pruning continues to use its original
  # hashes with only these new extension types removed in baseNames.
  f=root/(INDEX[:-6]+'.smali');s=f.read_text()
  start=0x349;holder='const/16 v1, 0x349\n\n    new-array v2, v1, [Ljava/lang/String;'
  s=once(s,holder,holder.replace('0x349',hex(start+len(added))))
  tail='const-string v3, "Le/e/a/MiniPolicy263;"\n\n    const/16 v25, 0x348\n\n    aput-object v3, v2, v25'
  ext=''.join(f'\n\n    const-string v3, "{n}"\n\n    const/16 v25, {hex(start+i)}\n\n    aput-object v3, v2, v25' for i,n in enumerate(added))
  f.write_text(once(s,tail,tail+ext));asm(root,manager,26)
  managerBytes=manager.read_bytes();must(managerBytes[:8]==b'dex\n038\0','outer DEX')
  src=(REV/'v2.6.2-release/Inventory262.java').read_text()
  src=once(once(once(src,'0x2e3','0x349'),'Le/e/a/PlayerPanel311;','Le/e/a/MiniPolicy263;'),'s.startsWith("Le/e/a/")','s.startsWith("Lnicoid/network238/kotlin/")')
  (t/'Inventory262.java').write_text(src);(t/'input.class').write_bytes(z.read(INDEX))
  exp=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
  tool(java,'-jar',tools/'deps/ecj.jar','-17','-nowarn',*exp,'-d',t,t/'Inventory262.java')
  tool(java,*exp,'-cp',t,'Inventory262',t/'input.class',t/'out.class',t/'added')
  desktop=(t/'out.class').read_bytes();must(all(n.encode() in q for n in added for q in (desktop,managerBytes,hb)),'registry mismatch')
  mf=once(z.read(MF),b'Version: 2.6.3-dev.5\r\n',b'Version: 2.6.3-dev.6\r\n')
  note=z.read(NOTICE).decode();note=once(once(note,'Kotlin stdlib 2.1.21','Kotlin stdlib 2.5.0'),'AndroidX Annotation JVM 1.10.0','AndroidX Annotation JVM 1.11.0')
  note+='\nDev.6: updated the isolated Kotlin and annotation donor; preserved old ABI roots and the transitive donor class closure. No change to OkHttp/Okio or TLS trust policy.\n'
  repl={MF:mf,HELPER:hb,'classes.dex':managerBytes,INDEX:desktop,NOTICE:note.encode()}
  with zipfile.ZipFile(out,'w') as w:
   for item in z.infolist():w.writestr(copy.copy(item),repl.get(item.filename,z.read(item)),compresslevel=9)
  print('network donor closure',len(old),'->',len(live),'new types',len(added),'helper refs',int.from_bytes(hb[88:92],'little'),'free',65536-int.from_bytes(hb[88:92],'little'),'SHA',hashfile(out),flush=True)
if __name__=='__main__':
 p=argparse.ArgumentParser()
 for n in ('base','tools','cache','output'):p.add_argument(n,type=Path)
 a=p.parse_args();build(*[v.resolve() for v in vars(a).values()])
