"""Replace only the reviewed volatile Material payload size and SHA pins.
Stable Material bytes, loader code, and all other definitions stay identical.
"""
import hashlib,os
OWNER='app/nicoid/patches/MaterialPilotExtension'
BASE_ROOT='bf9c3758a098859d9805ee2fecf12fbd7039b4e4113cd85a7d0c9b4d4a9a3660'
BASE_HOST='9fae8598016a227453288e64554d19366cf6d26f34279d533631e4c6f582762c'
BASE_DEX_OWNER='1d42218767c9c3fed082ffb0a970943152317133ced8d7b05e186ce13c881808'
OLD_SIZE=321004
NEW_SIZE=332664
OLD_SHA='ad78254263f33512cffb3e4e3ef56a6a6a21231b0340996d9ba971a0caae27d5'
NEW_SHA='71d23ecf5081b88a7da486b02550cbb0736c8cfee5f1e703a106786028c6388f'
STABLE_SIZE=603600
STABLE_SHA='26339d4a040e49b547708d63956ffdbdac09889c1c6beda4e1dd345c8d028766'
TARGET='nicoid/material-slider.mpe';STABLE='nicoid/material-stable.mpe'

def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(b):return hashlib.sha256(b).hexdigest()
def u(b,p,n):return int.from_bytes(b[p:p+n],'big')

def host_patch(data):
    need(len(data)==2801 and sha(data)==BASE_HOST and data[:4]==b'\xca\xfe\xba\xbe','unknown Material loader class')
    cp=[None];p=10;count=u(data,8,2)
    while len(cp)<count:
        tag=data[p];p+=1
        if tag==1:n=u(data,p,2);p+=2
        elif tag in (3,4,9,10,11,12,17,18):n=4
        elif tag in (5,6):n=8
        elif tag in (7,8,16,19,20):n=2
        elif tag==15:n=3
        else:raise ValueError('unexpected class constant tag')
        cp.append((tag,p,data[p:p+n]));p+=n
        if tag in (5,6):cp.append(None)
    def v(i,tag):need(cp[i][0]==tag,'unexpected Material constant type');return cp[i][2]
    old=OLD_SIZE.to_bytes(4,'big');new=NEW_SIZE.to_bytes(4,'big')
    need(v(29,3)==STABLE_SIZE.to_bytes(4,'big') and v(30,3)==old,'invalid alternate size pins')
    need(v(31,8)==b'\x00\x20' and v(32,1)==b'/'+STABLE.encode() and v(33,8)==b'\x00\x22' and v(34,1)==b'/'+TARGET.encode(),'invalid stable/volatile resource constants')
    need(v(35,8)==b'\x00\x24' and v(36,1)==STABLE_SHA.encode() and v(37,8)==b'\x00\x26' and v(38,1)==OLD_SHA.encode(),'invalid alternate hash pins')
    # Verify the conditional method loads exactly these six constant pool
    # entries, selected by the original stable field; do not change operands.
    stable_field=v(15,9);owner=v(u(stable_field,0,2),7);desc=v(u(stable_field,2,2),12)
    need(v(u(owner,0,2),1)==OWNER.encode() and v(u(desc,0,2),1)==b'stable' and v(u(desc,2,2),1)==b'Z','unexpected loader selector')
    p+=6;interfaces=u(data,p,2);p+=2+2*interfaces;methods=[]
    for section in ('fields','methods'):
        n=u(data,p,2);p+=2
        for _ in range(n):
            _,name,descriptor,attrs=(u(data,p+i,2) for i in (0,2,4,6));p+=8
            for _ in range(attrs):
                a=u(data,p,2);size=u(data,p+2,4);p+=6
                if section=='methods' and v(name,1)==b'get' and v(descriptor,1)==b'()Ljava/io/InputStream;' and v(a,1)==b'Code':
                    ncode=u(data,p+4,4);need(ncode+8<=size,'invalid loader Code length');methods.append(data[p+8:p+8+ncode])
                p+=size
    ternary=bytes.fromhex('2ab4000f990008121da70005121e3c2ab4000f990008121fa7000512214d2ab4000f9900081223a7000512254e')
    need(len(methods)==1 and methods[0].startswith(ternary),'unrecognized Material selector branches')
    at=cp[30][1];d=cp[38][1];out=bytearray(data);out[at:at+4]=new;out[d:d+64]=NEW_SHA.encode()
    inverse=bytearray(out);inverse[at:at+4]=old;inverse[d:d+64]=OLD_SHA.encode()
    need(inverse==data and len(out)==len(data),'Material JVM reverse proof failed')
    return bytes(out)

def pins(z,changes,cache,tmp,cp,cls,run):
    need(sha(z.read('classes.dex'))==BASE_ROOT,'wrong base Material root')
    old=z.read(TARGET);new=changes[TARGET];stable=z.read(STABLE)
    need(len(old)==OLD_SIZE and sha(old)==OLD_SHA and len(new)==NEW_SIZE and sha(new)==NEW_SHA and old[:8]==new[:8]==b'dex\n039\0','unknown Material payload')
    need(len(stable)==STABLE_SIZE and sha(stable)==STABLE_SHA and changes.get(STABLE,stable)==stable,'changed stable Material payload')
    host=host_patch(z.read(OWNER+'.class'))
    # Root from the already-verified registry editor. All other definitions
    # (including the new mandatory registry and previously fixed Cast pins)
    # must survive this targeted replacement exactly.
    area=tmp/'material-pin-work';area.mkdir();before=area/'before';donor=area/'donor';after=area/'after';src=area/'base.dex';src.write_bytes(changes['classes.dex']);dst=area/'result.dex'
    BAK='com.android.tools.smali.baksmali.Main';SM='com.android.tools.smali.smali.Main'
    def parse(dex,tree):run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','2',dex,'-o',tree)
    def census(tree):return {f.relative_to(tree).as_posix():sha(f.read_bytes()) for f in tree.rglob('*.smali')}
    need(src.read_bytes()[:8]==b'dex\n038\0','wrong staged root format')
    parse(src,before);a=census(before);key=OWNER+'.smali';need(len(a)==43 and a.get(key)==BASE_DEX_OWNER,'unknown Material root owner')
    s=(before/key).read_text();i=s.index('.method public get()Ljava/io/InputStream;');j=s.index('.end method',i);body=s[i:j]
    ol='    :cond_8\n    const v0, '+hex(OLD_SIZE)+'\n\n    :goto_b';nl=ol.replace(hex(OLD_SIZE),hex(NEW_SIZE))
    od='    :cond_17\n    const-string p0, "'+OLD_SHA+'"\n\n    :goto_19';nd=od.replace(OLD_SHA,NEW_SHA)
    need(s.count(ol)==s.count(od)==body.count(ol)==body.count(od)==1,'ambiguous Material DEX branch')
    rewritten=s[:i]+body.replace(ol,nl).replace(od,nd)+s[j:]
    need(rewritten.count(nl)==rewritten.count(nd)==1 and rewritten.replace(nl,ol).replace(nd,od)==s,'Material DEX reverse proof failed')
    f=donor/key;f.parent.mkdir(parents=True);f.write_text(rewritten)
    dd=area/'donor.dex';plan=area/'plan.tsv';plan.write_text('L'+OWNER+';\treplace\n')
    run('java','-Xmx240m','-cp',cp,SM,'a','-a','26','-j','1',donor,'-o',dd)
    run('java','-Xmx384m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','26',src,dd,plan,dst)
    parse(dst,after);b=census(after)
    need(b.keys()==a.keys() and {k for k in a if a[k]!=b[k]}=={key},'unexpected Material root type change')
    need((after/key).read_text()==rewritten and dst.read_bytes()[:8]==b'dex\n038\0','Material root roundtrip mismatch')
    changes[OWNER+'.class']=host;changes['classes.dex']=dst.read_bytes()
    print('Material pin proof: stable payload unchanged; exact JVM reverse; 42/43 root types unchanged, only two volatile constants replaced.')
