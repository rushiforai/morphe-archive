"""Exact Android/JVM mandatory registry and material contract update."""
import hashlib,struct,re
from pathlib import Path
ROOT="classes.dex"
OWNER="app/nicoid/patches/LegacyOkHttpPrune262"
MATOWNER="app/nicoid/patches/MaterialPilotExtension"
MAT="nicoid/material-slider.mpe"
BASE={
 ROOT:"6c646d390abe0fe5d4de0b04a4ed229de84f58a2180326cf01ead05bfe054c4e",
 OWNER+".class":"9d485c38e05cf869b6a75e3f10b8b703b738fe9c14e311e3b40fde4aa77da77a",
 MATOWNER+".class":"f287d55496ab83f1391c21d00e41b8b6ba7b754d9ca7068f1787a3a8128252f9",
 MAT:"d0983771d2a03f2b439ed656ecd2cc0ac582387fd71890140a01c54558db4fae"
}
REG="f907f170e5183651f9a6791a84a45210a19d0c4e9b9b9e3ab245557ca9081640"
EXPORTS=["--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED",
         "--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"]
HERE=Path(__file__).resolve().parent

def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(b):return hashlib.sha256(b).hexdigest()
def once(s,a,b):
    need(s.count(a)==1,"unexpected loader anchor "+a)
    return s.replace(a,b)
def names_sha(names):return sha(("\n".join(sorted(names))+"\n").encode())
def registry(text,add):
    start=text.index(".method static constructor <clinit>()V")
    end=text.index("->ADDED221:Ljava/util/Set;",start)
    split=text.index("invoke-direct {v0, v2}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V",start,end)
    array=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v\d+, "(L[^;]+;)"',text[start:split])
    need(len(array)==len(set(array))==1362,"old registry array")
    names=set(array)
    delta=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->(add|remove)\(Ljava/lang/Object;\)Z',text[split:end])
    need(len(delta)==91,"old registry delta")
    for name,op in delta:
        if op=="add":
            need(name not in names,"historical duplicate");names.add(name)
        else:
            need(name in names,"historical absent");names.remove(name)
    need(len(names)==1357 and names_sha(names)==REG,"old exact registered type set")
    need(add and len(add)==len(set(add)) and not names.intersection(add),"unexpected new descriptors")
    anchor="    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L"+OWNER+";->ADDED221:Ljava/util/Set;"
    insert="".join(f'    const-string v3, "{n}"\n\n    invoke-virtual {{v0, v3}}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for n in sorted(add))
    return once(text,anchor,insert+anchor),names_sha(names.union(add))

def desktop(b,old,new,oldcap,newcap):
    # Exact constant-pool entries only; unchanged class version and executable methods.
    b=bytearray(b);need(b[:4]==bytes.fromhex("cafebabe"),"not Java class")
    n=struct.unpack_from(">H",b,8)[0];i=1;p=10;nh=nc=0
    while i<n:
        k=b[p];p+=1
        if k==1:
            l=struct.unpack_from(">H",b,p)[0];p+=2
            if b[p:p+l]==old.encode():
                need(len(new)==len(old)==l==64,"invalid digest length");b[p:p+l]=new.encode();nh+=1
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
    need((nh,nc)==(1,1),"unexpected desktop hash/cap constants")
    return bytes(b)

def build(src,material,additions,cache,tmp,cp,classes,java):
    """Both root classes in a single DEX overlay; unchanged bytes outside reviewed members."""
    import os
    root=src.read(ROOT);host=src.read(OWNER+".class");mat_host=src.read(MATOWNER+".class");oldmat=src.read(MAT)
    need({ROOT:sha(root),OWNER+".class":sha(host),MATOWNER+".class":sha(mat_host),MAT:sha(oldmat)}==BASE,"unreviewed root input")
    edit_mat=material!=oldmat
    if not additions and not edit_mat:return {}
    add=sorted(additions)
    types=set()
    if add:types.add("L"+OWNER+";")
    if edit_mat:types.add("L"+MATOWNER+";")
    original=tmp/"root-before.dex";original.write_bytes(root);tree=tmp/"loader-tree"
    java(240,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","26","-j","1","--classes",",".join(sorted(types)),original,"-o",tree)
    need({p.relative_to(tree).as_posix() for p in tree.rglob("*.smali")}=={s[1:-1]+".smali" for s in types},"root type scope")
    changed={}
    if add:
        f=tree/(OWNER+".smali");s,digest=registry(f.read_text(),add);f.write_text(s)
        names=tmp/"registry-add.txt";names.write_text("\n".join(add)+"\n")
        before,after=tmp/"legacy-before.class",tmp/"legacy-after.class";before.write_bytes(host)
        java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none",*EXPORTS,"-cp",cp,"-d",classes,HERE/"Registry309.java")
        java(250,*EXPORTS,"-cp",classes,"Registry309",before,after,names,digest)
        changed[OWNER+".class"]=after.read_bytes()
    if edit_mat:
        f=tree/(MATOWNER+".smali");oldsha=sha(oldmat);newsha=sha(material)
        oldcap=len(oldmat)+1;newcap=len(material)+1
        need(0<newcap<2**31 and newsha!=oldsha,"material contract")
        s=once(f.read_text(),'const-string v0, "'+oldsha+'"','const-string v0, "'+newsha+'"')
        s=once(s,"const v8, "+hex(oldcap),"const v8, "+hex(newcap));f.write_text(s)
        changed[MATOWNER+".class"]=desktop(mat_host,oldsha,newsha,oldcap,newcap)
    donor,after,plan=tmp/"root-donor.dex",tmp/"root-after.dex",tmp/"root-plan.tsv"
    java(240,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","26","-j","1",tree,"-o",donor)
    plan.write_text("".join(t+"\treplace\n" for t in sorted(types)))
    java(320,"-cp",str(classes)+os.pathsep+cp,"OverlayDex9","26",original,donor,plan,after)
    result=after.read_bytes()
    need(result[:8]==b"dex\n038\0" and int.from_bytes(result[96:100],"little")==31,"root DEX structure")
    changed[ROOT]=result
    return changed
