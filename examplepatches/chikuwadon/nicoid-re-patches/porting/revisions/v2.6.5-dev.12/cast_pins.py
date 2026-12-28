"""Change just the reviewed late Cast app-entrypoint pin in both frozen loaders.
All SDK member pins and all guards remain untouched. No class is recompiled.
"""
import hashlib, io, os
from zipfile import ZipFile

OWNER='app/nicoid/patches/CastRoute265'
HOST_BASE='cc37de93dfc418f39114c9851eeab66cefbd0a82b95df824b4320df68fb32375'
DEX_OWNER_BASE='004853117b67f353887a0d92005b35a9df60503fd5c2e5b4553ac75928a39155'
OLD_LENGTH=14804
NEW_LENGTH=15276
OLD_DIGEST='7818cb2eb5908e923908263b6c114585a56deea57be5d14f3e2c146ce0dfcf9f'
NEW_DIGEST='819b81bbd7519c00ec9d5e2c4a3fc01381c6e8b7fe2547ae0cb33d31d9032197'
PARTS=('entrypoints.dex','sdk-1.dex','sdk-2.dex','sdk-3.dex')
SDK_SIZES=(4308152,4897892,3337348)
SDK_SHA=('e7e03e25730466da29dd873432709accc72226a924cc199bd09097e8a7a8c329',
         'c597f2ba6c1b6dff524eb25c172287efc57780e3e75b0d190457fa66d807644e',
         '567800b3b7f95c121d75a5cbeb14a9a86f6cfa35f2cb120413f74491aa85fe56')
CAST='nicoid/cast-sdk.zip'

def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(data):return hashlib.sha256(data).hexdigest()

def u(data,pos,n):return int.from_bytes(data[pos:pos+n],'big')

def host_patch(data):
    """Preserve the complete classfile including all attributes and frame tables.
    The SHA-locked input uses sipush for [0] and a dedicated CP String for [0].
    Locate actual Code/UTF8 payloads, replace these equal-width operands, and
    demonstrate an exact reverse transform (no serialization of unrelated code).
    """
    need(sha(data)==HOST_BASE and data[:4]==b'\xca\xfe\xba\xbe','unexpected Cast host class')
    # Constant pool indices and member attributes use big-endian classfile layout.
    cp=[None];p=10;count=u(data,8,2)
    while len(cp)<count:
        tag=data[p];p+=1
        if tag==1:n=u(data,p,2);p+=2
        elif tag in (3,4,9,10,11,12,17,18):n=4
        elif tag in (5,6):n=8
        elif tag in (7,8,16,19,20):n=2
        elif tag==15:n=3
        else:raise ValueError('unknown classfile CP tag')
        cp.append((tag,p,data[p:p+n]));p+=n
        if tag in (5,6):cp.append(None)
    def value(i,tag):
        need(cp[i][0]==tag,'unexpected Cast constant type');return cp[i][2]
    def field(index,name,desc):
        ref=value(index,9);owner=value(u(ref,0,2),7);pair=value(u(ref,2,2),12)
        need(value(u(owner,0,2),1)==OWNER.encode() and value(u(pair,0,2),1)==name and value(u(pair,2,2),1)==desc,'unexpected Cast target field')
    field(74,b'LENGTH',b'[I');field(84,b'DIGEST',b'[Ljava/lang/String;')
    need(value(76,8)==b'\x00M' and value(77,1)==OLD_DIGEST.encode(),'unexpected old Cast digest literal')
    need(sum(c is not None and c[0]==8 and c[2]==b'\x00M' for c in cp)==1,'shared digest CP reference')
    # Validate the *method* ownership; never search/replace an arbitrary magic byte.
    p+=6;interfaces=u(data,p,2);p+=2+2*interfaces
    def members(pos):
        count=u(data,pos,2);pos+=2;out=[]
        for _ in range(count):
            _,name,desc,n=(u(data,pos+i,2) for i in (0,2,4,6));pos+=8
            attrs=[]
            for _ in range(n):
                size=u(data,pos+2,4);attrs.append((u(data,pos,2),pos+6,size));pos+=size+6
            out.append((value(name,1),value(desc,1),attrs))
        return pos,out
    p,_=members(p);p,methods=members(p)
    code=[]
    for name,desc,attrs in methods:
        for a,q,n in attrs:
            if value(a,1)!=b'Code':continue
            length=u(data,q+4,4);need(length+8<=n,'invalid Code length')
            code.append((name,desc,q+8,data[q+8:q+8+length]))
    matches=[(q,b) for name,desc,q,b in code if (name,desc)==(b'<clinit>',b'()V')]
    need(len(matches)==1,'missing Cast static initializer');offset,body=matches[0]
    # JVM anchors encode the four original values and store to the exact field.
    # LENGTH: iconst_4,newarray int,dup,iconst_0,sipush(old),iastore,...,putstatic #74
    plen=bytes.fromhex('07bc0a59031139d44f590412474f590512484f590612494fb3004a')
    # DIGEST: four distinct ldc constants; [0] uses CP #76, putstatic #84.
    pdig=bytes.fromhex('07bd00255903124c535904124e5359051250535906125253b30054')
    need(body.count(plen)==body.count(pdig)==1 and body.index(pdig)==body.index(plen)+len(plen),'unexpected Cast initializer array anchors')
    old=OLD_LENGTH.to_bytes(2,'big');new=NEW_LENGTH.to_bytes(2,'big')
    pos=offset+body.index(plen)+len(bytes.fromhex('07bc0a590311'));cpos=cp[77][1]
    need(data[pos:pos+2]==old and data[cpos:cpos+64]==OLD_DIGEST.encode(),'wrong exact byte offsets')
    b=bytearray(data);b[pos:pos+2]=new;b[cpos:cpos+64]=NEW_DIGEST.encode()
    restored=bytearray(b);restored[pos:pos+2]=old;restored[cpos:cpos+64]=OLD_DIGEST.encode()
    need(restored==data and len(b)==len(data),'host Cast reverse proof failed')
    return bytes(b)

def verify_members(old,new):
    with ZipFile(io.BytesIO(old)) as a,ZipFile(io.BytesIO(new)) as b:
        need(tuple(a.namelist())==tuple(b.namelist())==PARTS and a.testzip() is None and b.testzip() is None,'Cast payload integrity')
        x=a.read(PARTS[0]);y=b.read(PARTS[0])
        need(len(x)==OLD_LENGTH and sha(x)==OLD_DIGEST and len(y)==NEW_LENGTH and sha(y)==NEW_DIGEST,'Cast entrypoint pin does not match actual payload')
        for key,size,digest in zip(PARTS[1:],SDK_SIZES,SDK_SHA):
            x=a.read(key);y=b.read(key)
            need(x==y and len(y)==size and sha(y)==digest,'changed or invalid Cast SDK member '+key)

def pins(z,changes,length,digest,cache,work,cp,cls,run):
    need((length,digest)==(NEW_LENGTH,NEW_DIGEST),'unreviewed Cast entrypoint pin')
    verify_members(z.read(CAST),changes[CAST])
    host=host_patch(z.read(OWNER+'.class'))
    # The immediately preceding reviewed registry overlay is the base for this
    # edit; all 42 other root ClassDefs must remain identical, including registry.
    area=work/'cast-pin-work';area.mkdir();before=area/'before';donor=area/'donor';after=area/'after'
    src=area/'base.dex';src.write_bytes(changes['classes.dex']);dst=area/'result.dex'
    BAK='com.android.tools.smali.baksmali.Main';SM='com.android.tools.smali.smali.Main'
    def parse(dex,path):run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','2',dex,'-o',path)
    def census(path):return {f.relative_to(path).as_posix():sha(f.read_bytes()) for f in path.rglob('*.smali')}
    need(src.read_bytes()[:8]==b'dex\n038\0','unexpected staged root format')
    parse(src,before);old_census=census(before);key=OWNER+'.smali'
    need(len(old_census)==43 and old_census.get(key)==DEX_OWNER_BASE,'unknown Cast root owner or root census')
    s=(before/key).read_text();i=s.index('.method static constructor <clinit>()V\n');j=s.index('.end method',i)
    body=s[i:j]
    # The precise register ordering binds each edited literal to [0], not an
    # SDK array member or any audit/capability/security check in other methods.
    ol='    const/16 v7, 0x39d4\n\n    const v8, 0x41bcb8\n\n    filled-new-array {v7, v8, v1, v2}, [I'
    od='    const-string v2, "'+OLD_DIGEST+'"\n\n    aput-object v2, v1, v3'
    nl=ol.replace('0x39d4',hex(NEW_LENGTH));nd=od.replace(OLD_DIGEST,NEW_DIGEST)
    need(s.count(ol)==s.count(od)==body.count(ol)==body.count(od)==1,'ambiguous Cast DEX pin')
    revised=s[:i]+body.replace(ol,nl).replace(od,nd)+s[j:]
    need(revised.count(nl)==revised.count(nd)==1 and revised.replace(nl,ol).replace(nd,od)==s,'Cast DEX reverse proof failed')
    f=donor/key;f.parent.mkdir(parents=True);f.write_text(revised)
    dd=area/'donor.dex';plan=area/'plan.tsv';plan.write_text('L'+OWNER+';\treplace\n')
    run('java','-Xmx240m','-cp',cp,SM,'a','-a','26','-j','1',donor,'-o',dd)
    run('java','-Xmx384m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','26',src,dd,plan,dst)
    parse(dst,after);new_census=census(after)
    need(new_census.keys()==old_census.keys() and {k for k in old_census if old_census[k]!=new_census[k]}=={key},'unreviewed Cast root delta')
    need((after/key).read_text()==revised and dst.read_bytes()[:8]==b'dex\n038\0','unexpected Cast root roundtrip')
    changes[OWNER+'.class']=host;changes['classes.dex']=dst.read_bytes()
    print('Cast pin audit: 3 SDK donors unchanged; exact JVM reverse; 42/43 root types unchanged, only two static initializer literals updated.')
