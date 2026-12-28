"""Apply this lane's three scoped class changes to the official JVM/Manager bundle (no SDK jars bundled)."""
from pathlib import Path
import hashlib,subprocess as sp,os,sys,zipfile,re,importlib.util
HERE=Path(__file__).resolve().parent
NS='app/nicoid/patches/'
def dep(name,path):
 s=importlib.util.spec_from_file_location(name,path);m=importlib.util.module_from_spec(s);s.loader.exec_module(m);return m
def stage(base,work,cache):
 base=Path(base).resolve();work=Path(work).resolve()/'prune';cache=Path(cache).resolve()
 need=lambda c,s:None if c else (_ for _ in ()).throw(ValueError(s))
 def run(*args):sp.run(list(map(str,args)),check=True)
 def sha(data):return hashlib.sha256(data).hexdigest()
 asm=dep('prune_registry_tools',HERE.parents[1]/'v2.6.4-dev.20/registry_asm.py')
 jars=os.pathsep.join(str(asm.jar(cache,x)) for x in ('asm','asm-tree'))
 cp=os.pathsep.join(map(str,sorted((cache/'new').glob('*.jar'))));ecj=cache/'deps/ecj.jar'
 old='LegacyOkHttpPrune262';common='LegacyCommonsClosure8';pr='PublicPrune265'
 def cl(n):return NS+n+'.class'
 for d in ('tools','host','sources','classes','abi','legacy','tree','donors','newdex'):
  (work/d).mkdir(parents=True,exist_ok=True)
 oldclass=work/'host'/cl(old);oldclass.parent.mkdir(parents=True,exist_ok=True)
 with zipfile.ZipFile(base) as z:
  need(sha(z.read(cl(old)))=='59963e40f72c44305ac31cfb613f69c628af3b06d27a747172424bb8fe7f3c3b','wrong stock prune')
  need(sha(z.read(cl(common)))=='fc61bf0ff0c580a229cfdda9b3859598df8455045683620a838efdf83e97a945','wrong stock Commons')
  (work/'legacy/old.class').write_bytes(z.read(cl(old)));(work/'legacy/root.dex').write_bytes(z.read('classes.dex'))
 def java(*args):run('java','-XX:ActiveProcessorCount=2','-Xmx400m',*args)
 def compile(f,cp,d,v='-8'):java('-jar',ecj,v,'-g:none','-nowarn','-proc:none','-cp',cp,'-d',d,*f)
 compile([HERE/'LaneBridge.java'],jars,work/'tools')
 java('-cp',str(work/'tools')+os.pathsep+jars,'LaneBridge',work/'legacy/old.class',oldclass)
 # Compile-only ABI of sibling Cast lane (not packaged); combined build verifies exactly one definition.
 stub=work/'sources/CastRoute265.java';stub.write_text('package app.nicoid.patches; public final class CastRoute265{public static boolean publicRoute(){throw new AssertionError();}}')
 compile([stub],cp,work/'abi')
 commons=work/'sources'/f'{common}.java';dep('commons265',HERE/'commons.py').make(commons)
 compile([HERE/(pr+'.java'),commons],os.pathsep.join((str(work/'abi'),str(work/'host'),cp)),work/'classes')
 new=sorted((work/'classes').rglob('*.class'))
 # JVM output retains all original Legacy helper method implementations. For DEX use the
 # existing Manager methods (whose delta may differ from the JVM) instead of regenerating them.
 classes={p.relative_to(work/'classes').as_posix():p.read_bytes() for p in new}
 classes[cl(old)]=oldclass.read_bytes()
 java('-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--thread-count','1','--lib',cache/'deps/api28.jar','--classpath',work/'host','--classpath',work/'abi','--classpath',cache/'new/smali-dexlib2.jar','--output',work/'newdex',*new)
 def sm(n,*args):java('-cp',cp,'com.android.tools.smali.'+n+'.Main',*args)
 sm('baksmali','d','-a','26','-j','1',work/'newdex/classes.dex','-o',work/'donors')
 sm('baksmali','d','-a','26','-j','1','--classes','L'+NS+old+';',work/'legacy/root.dex','-o',work/'tree')
 d=work/'tree'/(NS+old+'.smali');s=d.read_text();need(sha(d.read_bytes())=='42b78e96296a6caf0b1f5786d63384c024ccbbb25f3a801b3bf9a48b4dacc76e','wrong stock Manager implementation')
 for name in ('baseCount','baseHash','namesHash','auditLegacyNetwork','pruneIo','pruneMutations','pruneAds','pruneGoogle91','pruneResidual111','isCastInventory'):
  before='.method private static '+name+'(';need(s.count(before)==1,'unexpected access/overload: '+name);s=s.replace(before,'.method static '+name+'(')
 entry='.method public static runAudited(Ljava/lang/Object;)V';need(s.count(entry)==1,'unexpected entry')
 s=s.replace(entry,entry.replace('runAudited','legacyRunAudited'))
 s+='\n'+entry+'\n    .registers 1\n    invoke-static {p0}, L'+NS+pr+';->runAudited(Ljava/lang/Object;)V\n    return-void\n.end method\n'
 (work/'donors'/(NS+old+'.smali')).write_text(s)
 dex=work/'prune.dex';sm('smali','a','-a','26','-j','1',work/'donors','-o',dex)
 expected={'L'+p[:-6]+';':('replace' if p in (cl(common),cl(old)) else 'add') for p in classes}
 actual={'L'+p.relative_to(work/'donors').as_posix()[:-6]+';' for p in (work/'donors').rglob('*.smali')}
 # D8 may generate only this lane's lambda implementation. No artificial dependency type permitted.
 for name in actual-set(expected):
  need(name.startswith('L'+NS+pr+'$') and '$$ExternalSyntheticLambda' in name,'unexpected synthetic '+name);expected[name]='add'
 need(set(expected)==actual,'JVM / Manager owner mismatch')
 return classes,dex,expected
