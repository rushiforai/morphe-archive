"""Source-only hook for Commons 3.22.0 closure retirement. Leaves the existing vendor actual method bodies untouched."""
import hashlib,sys,subprocess as S,shutil,zipfile as Z,re,tempfile,pathlib as P
base,root,tools,outj,outp=map(lambda x:P.Path(x).resolve(),sys.argv[1:]);here=P.Path(__file__).resolve().parent
CL='app/nicoid/patches/';ENTRY=CL+'NicoidModPatchKt.class';HELPER=CL+'LegacyCommonsClosure8.class';EXPECTED_ENTRY='7f634012be180cdb64314a899cc6d4234cf93f81bb7001dde93f5d7a9306bfb3'
def need(c,m):
 if not c:raise ValueError(m)
def sha(b):return hashlib.sha256(b).hexdigest()
def run(*x):S.run(list(map(str,x)),check=True)
cp=':'.join(map(str,sorted((tools/'new').glob('*.jar'))));java=P.Path(shutil.which('java')).resolve();jdk=java.parent.parent
outj.mkdir(parents=True,exist_ok=True);outp.mkdir(parents=True,exist_ok=True);dest=outj/ENTRY;dest.parent.mkdir(parents=True,exist_ok=True)
with tempfile.TemporaryDirectory(dir=outj.parent) as name,Z.ZipFile(base) as z:
 t=P.Path(name);pc=t/'pc';n=CL+'LegacyOkHttpPrune262.class';(pc/n).parent.mkdir(parents=True);(pc/n).write_bytes(z.read(n));
 src=z.read(ENTRY);need(sha(src)==EXPECTED_ENTRY,'Unexpected desktop root class');inp=t/'input.class';inp.write_bytes(src)
 run(java,'-XX:ActiveProcessorCount=2','-Xmx190m','-jar',tools/'deps/ecj.jar','-8','-nowarn','-proc:none','-cp',cp+':'+str(pc),'-d',outj,here/'LegacyCommonsClosure8.java')
 opts=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED'];run(java,'-XX:ActiveProcessorCount=2','-Xmx150m','-jar',tools/'deps/ecj.jar','-17','-nowarn','-proc:none',*opts,'-d',t,here/'HookCommons8.java');run(java,'-XX:ActiveProcessorCount=2','-Xmx150m',*opts,'-cp',t,'HookCommons8',inp,dest)
 dexdir=t/'d';dexdir.mkdir();run(java,'-XX:ActiveProcessorCount=2','-XX:+UseSerialGC','-Xmx250m','-cp',tools/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--thread-count','2','--lib',jdk,'--lib',tools/'deps/api28.jar','--classpath',pc,'--classpath',tools/'new/smali-dexlib2.jar','--output',dexdir,outj/HELPER)
 run(java,'-XX:ActiveProcessorCount=2','-Xmx180m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','26',dexdir/'classes.dex','-o',t/'smali');new=list((t/'smali').rglob('*.smali'));need(len(new)==1 and new[0].name=='LegacyCommonsClosure8.smali','Unexpected helper DEX types')
 target=root/(HELPER[:-6]+'.smali');need(not target.exists(),'Unexpected existing hook helper');shutil.copyfile(new[0],target)
 entry=root/(ENTRY[:-6]+'.smali');text=entry.read_text();pat=r'(?m)^([ \t]*)invoke-static \{([vp]\d+), ([vp]\d+)\}, Lapp/nicoid/patches/LateCastIntegrationKt;->installCastSdk\(Lapp/morphe/patcher/patch/BytecodePatchContext;Ljava/io/InputStream;\)V$';m=list(re.finditer(pat,text));need(len(m)==1,'Unexpected Manager Cast install anchor');x=m[0];ctx=x[2];s=x[0]+f'\n\n{x[1]}invoke-static/range {{{ctx} .. {ctx}}}, Lapp/nicoid/patches/LegacyCommonsClosure8;->apply(Ljava/lang/Object;)V';entry.write_text(text[:x.start()]+s+text[x.end():])
 print('Commons closure source-only hook: two outer classes changed/new, no app dex donor; old stock redundant 44 types removed at late runtime gate.',flush=True)
 print('Desktop hook',sha(dest.read_bytes()),'new helper',sha((outj/HELPER).read_bytes()),flush=True)
