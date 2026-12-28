"""Build a Cast donor from both *effective* MPP representations; never regenerate unrelated overlays."""
from pathlib import Path
import hashlib, os, shutil, subprocess as S
from zipfile import ZipFile
SRC=Path(__file__).resolve().parent
MAIN='app/nicoid/patches/NicoidModPatchKt'
ROUTE='app/nicoid/patches/CastRoute265'
ADD={ROUTE+x for x in ('','$1','$1$1','$2','$Part')}|{'app/nicoid/patches/CastClosure265','app/nicoid/patches/CastObserver265','app/nicoid/patches/CastMembers265'}
PINS={'deps/ecj.jar':'3f3b20eb897228435ed74d7f15de7a2ca637af3156a46e1000a61230bde70562','deps/r8.jar':'1b6a1ae2e088c7821256c71e1e5df7b0d0b1e4ed397bede779bfe116754895ac','deps/api28.jar':'cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32','deps/morphe.jar':'75553a93e8fe8e12032a0e0ce1129191a8acd6e8198362e43dc2611214e5ead0'}
BASE='d4d7e799cda55788c8fd52a1340c7db7e59939d7911f6ef9951ef3eec555e1c9'
def require(ok,msg):
    if not ok:raise ValueError(msg)
def run(*args):
    S.run(list(map(str,args)),check=True)
def stage(base,work,cache):
    base,work,cache=map(lambda a:Path(a).resolve(),(base,work,cache))
    require(hashlib.sha256(base.read_bytes()).hexdigest()==BASE,'Cast: unexpected official input')
    src=work/'cast';src.mkdir(parents=True,exist_ok=False)
    def lookup(k):
        if k=='deps/morphe.jar' and os.environ.get('NICOID_CAST_BUILD_MORPHE'):return Path(os.environ['NICOID_CAST_BUILD_MORPHE'])
        return cache/k
    for k,h in PINS.items():
        require(hashlib.sha256(lookup(k).read_bytes()).hexdigest()==h,'Cast: unexpected build tool '+k)
    with ZipFile(base) as z:
        (src/'before.class').write_bytes(z.read(MAIN+'.class'))
        (src/'outer.dex').write_bytes(z.read('classes.dex'))
    # ECJ requires the conventional suffix to resolve the fixed MPP as a classpath archive.
    basejar=src/'base.jar';shutil.copyfile(base,basejar)
    cp=os.pathsep.join((str(lookup('deps/morphe.jar')),str(basejar)))
    classes=src/'classes';classes.mkdir()
    run('java','-jar',lookup('deps/ecj.jar'),'-8','-proc:none','-g:none','-nowarn','-cp',cp,'-d',classes,SRC/'CastRoute265.java',SRC/'CastClosure265.java',SRC/'CastObserver265.java',SRC/'CastMembers265.java')
    files=sorted(classes.rglob('*.class'));jvm={f.relative_to(classes).as_posix():f.read_bytes() for f in files}
    require(set(jvm)=={n+'.class' for n in ADD},'Cast helper output changed')
    run('java','--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED',SRC/'RewireCast.java',src/'before.class',src/'after.class')
    jvm[MAIN+'.class']=(src/'after.class').read_bytes()
    dex=src/'dex';dex.mkdir()
    run('java','-Xmx512m','-cp',lookup('deps/r8.jar'),'com.android.tools.r8.D8','--release','--min-api','26','--no-desugaring','--lib',lookup('deps/api28.jar'),'--classpath',lookup('deps/morphe.jar'),'--classpath',basejar,'--output',dex,*files)
    cp=str(cache/'new'/'*'); bak='com.android.tools.smali.baksmali.Main';smali='com.android.tools.smali.smali.Main'
    sm=src/'smali'
    run('java','-Xmx384m','-cp',cp,bak,'disassemble','-a','26',dex/'classes.dex','-o',sm)
    require({f.relative_to(sm).as_posix()[:-6] for f in sm.rglob('*.smali')}==ADD,'D8 synthetic inventory changed')
    run('java','-Xmx384m','-cp',cp,bak,'disassemble','-a','26','--classes','L'+MAIN+';',src/'outer.dex','-o',sm)
    target=sm/(MAIN+'.smali');text=target.read_text()
    for a,b,sig in [('Lapp/morphe/patcher/patch/PatchKt;->bytecodePatch','declare','(Ljava/lang/String;Ljava/lang/String;ZLkotlin/jvm/functions/Function1;)Lapp/morphe/patcher/patch/BytecodePatch;'),('Lapp/nicoid/patches/LateCastIntegrationKt;->installCastSdk','install','(Lapp/morphe/patcher/patch/BytecodePatchContext;Ljava/io/InputStream;)V'),('Lapp/nicoid/patches/LegacyCommonsClosure8;->apply','finishLegacy','(Ljava/lang/Object;)V')]:
        require(text.count(a+sig)==1,'Cast: outer DEX call anchor '+a);text=text.replace(a+sig,'L'+ROUTE+';->'+b+sig)
    target.write_text(text)
    out=src/'donor.dex'
    run('java','-Xmx384m','-cp',cp,smali,'assemble','-a','26','-j','1','-o',out,sm)
    defs={'L'+n+';':'add' for n in sorted(ADD)};defs['L'+MAIN+';']='replace'
    return jvm,out,defs
