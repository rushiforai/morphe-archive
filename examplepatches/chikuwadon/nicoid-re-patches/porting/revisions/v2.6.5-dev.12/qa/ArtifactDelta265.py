"""Physical ZIP, DEX header, class inventory and structural comparison; not ART/runtime."""
import hashlib, re,struct,sys,zlib
from collections import Counter
from pathlib import Path
from zipfile import ZipFile
def sha(v):return hashlib.sha256(v).hexdigest()
def u32(v,a):return struct.unpack_from('<I',v,a)[0]
def dsize(v,x):
    i=x
    while v[i]&128:i+=1
    i+=1
    return v[i:v.index(b'\0',i)].decode('utf8','backslashreplace')
def read(path):
 p=Path(path);bag={};members={};classes=Counter();stringversion=[]; headroom={};guard=[]
 with ZipFile(p) as z:
    names=z.namelist();assert len(names)==len(set(names)), 'duplicate ZIP member'
    for f in names:
        b=z.read(f); members[f]=sha(b);
        if not b.startswith(b'dex\n'):continue
        assert b[:8] in (b'dex\n035\0',b'dex\n037\0',b'dex\n038\0',b'dex\n039\0',b'dex\n040\0'),(f,b[:8])
        assert len(b)==u32(b,32) and u32(b,36)==112 and u32(b,40)==0x12345678,(f,'header')
        assert hashlib.sha1(b[32:]).digest()==b[12:32] and zlib.adler32(b[12:])==u32(b,8),(f,'DEX integrity')
        ns,so,nt,to,np,po,nf,fo,nm,mo,nc,co=struct.unpack_from('<12I',b,56);
        assert ns<=0xffffffff and max(nt,np,nf,nm,nc)<=65536 and all(o+(n*sz)<=len(b) for n,o,sz in ((ns,so,4),(nt,to,4),(np,po,12),(nf,fo,8),(nm,mo,8),(nc,co,32))),(f,'capacity')
        def t(i):return dsize(b,u32(b,so+4*u32(b,to+4*i)))
        defs=[t(u32(b,co+i*32)) for i in range(nc)]
        if 'Le/e/a/PatchVersion237;' in defs:
            stringversion+=[(f,dsize(b,u32(b,so+4*j))) for j in range(ns) if re.fullmatch(r'2\.6\.5-dev\.\d+',dsize(b,u32(b,so+4*j)))]
        assert len(defs)==len(set(defs)),(f,'duplicates in DEX')
        headroom[f]={'ins':len(b),'classes':nc,'methods':nm,'freeMethods':65536-nm,'types':nt,'fields':nf,'fmt':b[4:7].decode()}; classes.update(defs)
        if f=='classes.dex' and path.endswith('.mpp'):guard.append((f,nc))
 return {'name':p.name,'size':p.stat().st_size,'sha':sha(p.read_bytes()),'list':members,'classes':classes,'dex':headroom,'version_candidates':stringversion}
def run(a,b):
 old,new=read(a),read(b);ml=sorted(k for k in old['list']|new['list'] if old['list'].get(k)!=new['list'].get(k)); add=new['classes'].keys()-old['classes'].keys();del_=old['classes'].keys()-new['classes'].keys()
 print(old['name'],old['size'],old['sha'],'->',new['name'],new['size'],new['sha'],'delta',new['size']-old['size']); print('Changed members:',ml);print('unique class defs',len(old['classes']),len(new['classes']),'added',sorted(add),'removed',sorted(del_));print('format/classes/method/type/field counts',new['dex']);print('version strings in display owner DEX',new['version_candidates'])
 if b.endswith('.apk'):assert not del_ and all(v==1 for v in new['classes'].values()) and all(re.fullmatch(r'classes\d*\.dex',x) for x in ml), ml
 return new
if __name__=='__main__':run(*sys.argv[1:])
