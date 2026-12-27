"""Add only registered helper descriptors to both executable registries in a fixed parent."""
from pathlib import Path
import os,hashlib,re,struct

OWNER="app/nicoid/patches/LegacyOkHttpPrune262"
MATERIAL_OWNER="app/nicoid/patches/MaterialPilotExtension"
MATERIAL_HOST="6a1334d24eca1c0625065179c8966b340dab5d4a390ee4aac9e783ca8fcd16df"
OLD_MATERIAL="396581fdf8064716c675500df84fd66d041669846cd2b681043615968e5581c3"
REG="d71706dd8a703699397db2876c1c034e0a0c08af0ad7868f2e3f8aa87bf43e00"
BASE_ROOT="2a929a9d82e1b769a7696844cc7837882d1a0aea86786c77166f1eb56d6a06c1"
BASE_HOST="6b557f638875b14129b2a4a553e94669238b9fdb25dc344c2273a9acea973f6b"
# The existing cleanup still requires exact fingerprints. Only the four legitimately edited
# methods change: PlaybackRequest auth guards and three native loading hooks.
FP={
    "0b4f5166c06b98fa91a13ca43e47386ccde36620e06f1cab2b6ebc5de715c0b9":"127edf767e42e88457b25c557255b762edf6658b5ab12c20f3ab7daeda993496",
    "7dae0a82f618d79610c0af6f46c13ebec31534e07bf6637d0743cda898731453":"a26add74d8f8829b4f4195f698671c64a251ad04de837ed98232f3d28c675076",
    "ba4de9edd126231b00c1ba39c43f91df00b60434358b310282ef8dad3aa5a7fe":"bdc8ebdd963fe425e88d52fa24e0ff4277aba3916d4b216965315249cdb9fffc",
    "84d9946b6017caa0709ff694f9fcb3281edd9b072a861d419c15b51bc3ae797c":"e709b9638f7e088e2a9fc142ef446c29ad0ec432bbf4704b5f61c99971bafbe4"
}
HERE=Path(__file__).resolve().parent
def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(data):return hashlib.sha256(data).hexdigest()
def names_sha(names):return sha(("\n".join(sorted(names))+"\n").encode())
def material_desktop(b,old,new,oldcap,newcap):
    b=bytearray(b);need(b[:4]==bytes.fromhex("cafebabe"),"not Java class")
    n=struct.unpack_from(">H",b,8)[0];i=1;p=10;nh=nc=0
    while i<n:
        k=b[p];p+=1
        if k==1:
            l=struct.unpack_from(">H",b,p)[0];p+=2
            if b[p:p+l]==old.encode():
                need(len(new)==len(old)==l==64,"digest length");b[p:p+l]=new.encode();nh+=1
            p+=l
        elif k in (3,4,9,10,11,12,17,18):
            if k==3 and struct.unpack_from(">i",b,p)[0]==oldcap:
                struct.pack_into(">i",b,p,newcap);nc+=1
            p+=4
        elif k in (5,6):p+=8;i+=1
        elif k in (7,8,16,19,20):p+=2
        elif k==15:p+=3
        else:raise ValueError("unexpected class constant "+str(k))
        i+=1
    need((nh,nc)==(1,1),"unexpected desktop material digest/cap constants")
    return bytes(b)
def fingerprints_desktop(blob):
    # Replace only the four exact 64-byte digest strings within verified UTF8 constants.
    b=bytearray(blob);need(b[:4]==bytes.fromhex("cafebabe"),"not class")
    n=struct.unpack_from(">H",b,8)[0];i=1;p=10;seen={k:0 for k in FP}
    while i<n:
        k=b[p];p+=1
        if k==1:
            l=struct.unpack_from(">H",b,p)[0];p+=2
            v=bytes(b[p:p+l])
            for old,new in FP.items():
                if old.encode() in v:
                    need(v.count(old.encode())==1,"duplicate old fingerprint")
                    v=v.replace(old.encode(),new.encode());seen[old]+=1
            need(len(v)==l,"constant length changed");b[p:p+l]=v;p+=l
        elif k in (3,4,9,10,11,12,17,18):p+=4
        elif k in (5,6):p+=8;i+=1
        elif k in (7,8,16,19,20):p+=2
        elif k==15:p+=3
        else:raise ValueError("bad class constant")
        i+=1
    need(all(v==1 for v in seen.values()),"fingerprint constants")
    return bytes(b)
def build_registry(src,material,additions,cache,tmp,cp,classes,java):
    if not additions:return {}
    add=sorted(additions);need(len(add)==len(set(add)) and all(re.fullmatch(r"Le/e/a/[A-Za-z0-9_$]+;",k) for k in add),"unexpected registration")
    root=src.read("classes.dex");host=src.read(OWNER+".class")
    need((sha(root),sha(host))==(BASE_ROOT,BASE_HOST),"unreviewed loader baseline")
    typ="L"+OWNER+";"; mattyp="L"+MATERIAL_OWNER+";"; original=tmp/"root-before.dex";original.write_bytes(root);tree=tmp/"loader-tree"
    java(240,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","26","-j","1","--classes",",".join(sorted([typ,mattyp])),original,"-o",tree)
    f=tree/(OWNER+".smali");s=f.read_text();start=s.index(".method static constructor <clinit>()V")
    end=s.index("->ADDED221:Ljava/util/Set;",start);split=s.index("invoke-direct {v0, v2}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V",start,end)
    array=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v\d+, "(L[^;]+;)"',s[start:split])
    names=set(array);need(len(array)==len(names)==1362,"unexpected original registry")
    delta=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->(add|remove)\(Ljava/lang/Object;\)Z',s[split:end])
    need(len(delta)==99,"unexpected previous edit count")
    for n,op in delta:
        need((n not in names) if op=="add" else (n in names),"unexpected old descriptor edit")
        getattr(names,op)(n)
    need(len(names)==1365 and names_sha(names)==REG and not names.intersection(add),"old registry scope")
    wrap="    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L"+OWNER+";->ADDED221:Ljava/util/Set;"
    need(s.count(wrap)==1,"unexpected registry anchor")
    for old,new in FP.items():
        need(s.count(old)==1,"Manager method fingerprint")
        s=s.replace(old,new)
    f.write_text(s.replace(wrap,"".join('    const-string v3, "'+n+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for n in add)+wrap))
    oldmat=src.read("nicoid/material-slider.mpe")
    mdhost=src.read(MATERIAL_OWNER+".class")
    need(sha(oldmat)==OLD_MATERIAL and sha(mdhost)==MATERIAL_HOST,"material baseline bytes")
    oldsha=sha(oldmat);newsha=sha(material);oldcap=len(oldmat)+1;newcap=len(material)+1
    need(oldsha!=newsha and 0<newcap<2**31,"material payload contract")
    mat=tree/(MATERIAL_OWNER+".smali");m=mat.read_text()
    before='const-string v0, "'+oldsha+'"';after='const-string v0, "'+newsha+'"'
    need(m.count(before)==1,"Manager digest constant");m=m.replace(before,after)
    before="const v8, "+hex(oldcap);after="const v8, "+hex(newcap)
    need(m.count(before)==1,"Manager cap constant");mat.write_text(m.replace(before,after))
    newmdhost=material_desktop(mdhost,oldsha,newsha,oldcap,newcap)
    source=HERE.parent/"v2.6.4-dev.10"/"RegistryEditor.java"
    exports=["--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED","--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"]
    java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none",*exports,"-cp",cp,"-d",classes,source)
    before=tmp/"before.class";after=tmp/"after.class";before.write_bytes(host);items=tmp/"registry-add.txt";items.write_text("\n".join(add)+"\n")
    java(250,*exports,"-cp",classes,"RegistryEditor",before,after,items,names_sha(names.union(add)),"1365","99",REG)
    donor=tmp/"loader-donor.dex";out=tmp/"loader-after.dex";plan=tmp/"loader.tsv";plan.write_text("".join(t+"\treplace\n" for t in sorted([typ,mattyp])))
    java(240,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","26","-j","1",tree,"-o",donor)
    java(320,"-cp",str(classes)+os.pathsep+cp,"OverlayDex9","26",original,donor,plan,out)
    data=out.read_bytes();need(data[:8]==b"dex\n038\0" and int.from_bytes(data[96:100],"little")==31,"root types/format")
    return {"classes.dex":data,OWNER+".class":fingerprints_desktop(after.read_bytes()),MATERIAL_OWNER+".class":newmdhost}
