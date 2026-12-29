"""Fail-closed Material loader pin editor.

Read an independent reviewed contract; never produce/update it from the bytes
being authenticated. JVM and Manager use the same measured, verified pair.
The unchanged path verifies both embedded pin sets without any DEX rewrite.
"""
from pathlib import Path
import hashlib
import json
import os
import re
import zlib

HERE=Path(__file__).resolve().parent
OWNER='app/nicoid/patches/MaterialPilotExtension'
CLASS=OWNER+'.class'
TYPE='L'+OWNER+';'
SMALI=OWNER+'.smali'
TARGET='nicoid/material-slider.mpe'
STABLE='nicoid/material-stable.mpe'
BAK='com.android.tools.smali.baksmali.Main'
SM='com.android.tools.smali.smali.Main'


def need(ok,msg):
    if not ok:raise ValueError(msg)


def sha(data):
    return hashlib.sha256(data).hexdigest()


def unique(pairs):
    result={}
    for k,v in pairs:
        need(k not in result,'duplicate lock field: '+k)
        result[k]=v
    return result


def fields(data,names):
    need(type(data) is dict and set(data)==set(names),'unknown or missing Material lock field')


def digest(value):
    need(type(value) is str and re.fullmatch('[0-9a-f]{64}',value) is not None,'invalid independent digest')
    return value


def integer(value,upper=2**31-1):
    need(type(value) is int and 0<value<=upper,'invalid independent size/count')
    return value


def asset(value):
    fields(value,('bytes','sha256'))
    integer(value['bytes']);digest(value['sha256'])
    return value


def load_contract(path):
    obj=json.loads(Path(path).read_text(encoding='utf8'),object_pairs_hook=unique)
    fields(obj,('schema','baseline','expected'))
    need(type(obj['schema']) is int and obj['schema']==1,'unknown Material lock schema')
    old=obj['baseline'];new=obj['expected']
    fields(old,('slider','stable','jvm','root','manager_owner_sha256','root_types'))
    fields(new,('slider','stable'))
    for k in ('slider','stable','jvm','root'):asset(old[k])
    for k in ('slider','stable'):asset(new[k])
    digest(old['manager_owner_sha256']);integer(old['root_types'],65536)
    need(old['stable']==new['stable'],'stable Material payload must stay immutable')
    need(old['slider']!=old['stable'] and new['slider']!=new['stable'],'Material payload roles are not interchangeable')
    return old,new


def verified(data,pin,label):
    need(type(data) is bytes and len(data)==pin['bytes'],'unverified Material '+label)
    actual=sha(data)
    need(actual==pin['sha256'],'unverified Material '+label)
    return (len(data),actual)


def dex(data,magic):
    need(len(data)>=112 and data[:8]==magic and int.from_bytes(data[32:36],'little')==len(data),
         'wrong Material DEX format/size')
    need(int.from_bytes(data[36:40],'little')==112 and int.from_bytes(data[40:44],'little')==0x12345678,
         'wrong DEX header')
    need(hashlib.sha1(data[32:]).digest()==data[12:32] and zlib.adler32(data[12:])==int.from_bytes(data[8:12],'little'),
         'invalid DEX checksums/signature')


def members(z):
    names=z.namelist()
    need(len(names)==len(set(names)) and all(k in names for k in ('classes.dex',CLASS,TARGET,STABLE)),
         'duplicate/missing Material archive entry')


class ClassFile:
    """Bounds-checked constant and method reader; only named get() is edited."""
    def __init__(self,data):
        self.b=data;self.p=0;self.cp=[None]
        need(self.take(4)==b'\xca\xfe\xba\xbe','wrong JVM loader magic')
        self.take(4)
        count=self.num(2);need(count>1,'invalid constant pool count')
        while len(self.cp)<count:
            tag=self.num(1)
            if tag==1:length=self.num(2)
            elif tag in (3,4,9,10,11,12,17,18):length=4
            elif tag in (5,6):length=8
            elif tag in (7,8,16,19,20):length=2
            elif tag==15:length=3
            else:raise ValueError('unknown class constant type')
            at=self.p;raw=self.take(length);self.cp.append((tag,at,raw))
            if tag in (5,6):self.cp.append(None)
        need(len(self.cp)==count,'invalid double-slot constant')
        self.num(2);this=self.num(2);self.num(2)
        need(self.utf(self.ref(this,7))==OWNER.encode(),'wrong JVM Material owner')
        self.take(2*self.num(2))
        self.code=[]
        for section in ('fields','methods'):
            for _ in range(self.num(2)):
                self.num(2);name=self.utf(self.num(2));desc=self.utf(self.num(2))
                for _ in range(self.num(2)):
                    a=self.utf(self.num(2));size=self.num(4);raw=self.take(size)
                    if section=='methods' and name==b'get' and desc==b'()Ljava/io/InputStream;' and a==b'Code':
                        need(len(raw)>=8,'invalid JVM Code attribute')
                        n=int.from_bytes(raw[4:8],'big')
                        need(0<n<=len(raw)-8,'invalid JVM Code length')
                        self.code.append(raw[8:8+n])
        for _ in range(self.num(2)):
            self.utf(self.num(2));self.take(self.num(4))
        need(self.p==len(data) and len(self.code)==1,'invalid/trailing JVM loader or ambiguous get()')

    def take(self,n):
        need(type(n) is int and n>=0 and self.p+n<=len(self.b),'truncated JVM class')
        x=self.b[self.p:self.p+n];self.p+=n;return x

    def num(self,n):return int.from_bytes(self.take(n),'big')
    def entry(self,i,t):
        need(type(i) is int and 0<i<len(self.cp) and self.cp[i] is not None and self.cp[i][0]==t,
             'unexpected Material constant type')
        return self.cp[i]
    def raw(self,i,t):return self.entry(i,t)[2]
    def ref(self,i,t):return int.from_bytes(self.raw(i,t),'big')
    def utf(self,i):return self.raw(i,1)
    def field(self,i):
        raw=self.raw(i,9)
        owner=int.from_bytes(raw[:2],'big');desc=int.from_bytes(raw[2:],'big')
        name=self.utf(self.ref(owner,7));pair=self.raw(desc,12)
        return name,self.utf(int.from_bytes(pair[:2],'big')),self.utf(int.from_bytes(pair[2:],'big'))


def jvm_offsets(data,old,stable):
    cf=ClassFile(data);code=cf.code[0];pos=0
    def pop(n):
        nonlocal pos
        need(pos+n<=len(code),'truncated JVM selector')
        raw=code[pos:pos+n];pos+=n;return raw
    def op(expected):need(pop(1)==bytes([expected]),'unknown JVM Material selector instruction')
    def num(n,signed=False):return int.from_bytes(pop(n),'big',signed=signed)
    def ldc():
        opcode=num(1)
        need(opcode in (0x12,0x13),'unknown JVM Material constant load')
        return num(1 if opcode==0x12 else 2)
    def pair(store):
        nonlocal pos
        op(0x2a);op(0xb4);field=num(2)
        need(cf.field(field)==(OWNER.encode(),b'stable',b'Z'),'wrong stable/volatile selector')
        branch=pos;op(0x99);otherwise=branch+num(2,True)
        first=ldc()
        jump=pos;op(0xa7);join=jump+num(2,True)
        need(pos==otherwise,'wrong conditional branch target')
        second=ldc()
        need(pos==join,'wrong Material join target');op(store)
        return first,second
    sizes=pair(0x3c);paths=pair(0x4d);digests=pair(0x4e)
    for i,n in zip(sizes,(stable[0],old[0])):
        need(cf.raw(i,3)==n.to_bytes(4,'big'),'JVM loader size mismatch')
    for i,name in zip(paths,(STABLE,TARGET)):
        need(cf.utf(cf.ref(i,8))==('/'+name).encode(),'JVM loader resource mismatch')
    for i,pin in zip(digests,(stable[1],old[1])):
        need(cf.utf(cf.ref(i,8))==pin.encode(),'JVM loader digest mismatch')
    size_entry=cf.entry(sizes[1],3)
    hash_entry=cf.entry(cf.ref(digests[1],8),1)
    need(sizes[0]!=sizes[1] and cf.ref(digests[0],8)!=cf.ref(digests[1],8),
         'aliased stable and volatile constants cannot be edited')
    return size_entry[1],hash_entry[1]


def jvm_patch(data,old,new,stable):
    i,j=jvm_offsets(data,old,stable)
    if old==new:return data
    work=bytearray(data)
    work[i:i+4]=new[0].to_bytes(4,'big');work[j:j+64]=new[1].encode()
    result=bytes(work)
    need(jvm_offsets(result,new,stable)==(i,j),'JVM replacement selector drift')
    work[i:i+4]=old[0].to_bytes(4,'big');work[j:j+64]=old[1].encode()
    need(bytes(work)==data and len(result)==len(data),'JVM reverse proof failed')
    return result


# Parse the reviewed selector and its exact conditional operand flow. Labels
# are matched by reference, not by hardcoded offsets. Code after allocations
# (length, EOF and digest verification) is pinned by owner digest and untouched.
MANAGER=re.compile(
    r'^\.method public get\(\)Ljava/io/InputStream;\n'
    r'    \.registers \d+\n\s*    :\w+\n'
    r'    iget-boolean p0, p0, '+re.escape(TYPE)+r'->stable:Z\n\n'
    r'    if-eqz p0, (?P<els1>:\w+)\n\n'
    r'    const v0, (?P<stable_size>0x[0-9a-f]+)\n\n'
    r'    goto (?P<join1>:\w+)\n\n'
    r'    (?P=els1)\n    const v0, (?P<old_size>0x[0-9a-f]+)\n\n'
    r'    (?P=join1)\n    if-eqz p0, (?P<els2>:\w+)\n\n'
    r'    const-string v1, "/'+re.escape(STABLE)+r'"\n\n'
    r'    goto (?P<join2>:\w+)\n\n'
    r'    (?P=els2)\n    const-string v1, "/'+re.escape(TARGET)+r'"\n\n'
    r'    (?P=join2)\n    if-eqz p0, (?P<els3>:\w+)\n\n'
    r'    const-string p0, "(?P<stable_sha>[0-9a-f]{64})"\n\n'
    r'    goto (?P<join3>:\w+)\n\n'
    r'    (?P=els3)\n    const-string p0, "(?P<old_sha>[0-9a-f]{64})"\n\n'
    r'    (?P=join3)\n    new-array v2, v0, \[B\n',re.M)


def manager_match(text,old,stable):
    matches=list(MANAGER.finditer(text))
    need(len(matches)==1,'unknown/ambiguous Manager Material selector')
    m=matches[0]
    need(int(m['stable_size'],16)==stable[0] and m['stable_sha']==stable[1] and
         int(m['old_size'],16)==old[0] and m['old_sha']==old[1],
         'Manager loader pin mismatch')
    return m


def manager_patch(text,old,new,stable):
    m=manager_match(text,old,stable)
    if old==new:return text
    a,b=m.span('old_size');c,d=m.span('old_sha')
    result=text[:a]+hex(new[0])+text[b:c]+new[1]+text[d:]
    rebound=manager_match(result,new,stable)
    aa,bb=rebound.span('old_size');cc,dd=rebound.span('old_sha')
    need(result[:aa]+m['old_size']+result[bb:cc]+m['old_sha']+result[dd:]==text,
         'Manager reverse proof failed')
    return result


def census(tree):
    return {p.relative_to(tree).as_posix():sha(p.read_bytes()) for p in tree.rglob('*.smali')}


def pin_material(z,changes,cache,work,cp,cls,run,lock_path=HERE/'material-lock.json'):
    """Verify both embedded pins; rewrite only the volatile pair when approved."""
    oldpin,newpin=load_contract(lock_path)
    members(z)
    parent_root=z.read('classes.dex')
    parent_host=z.read(CLASS)
    old_data=z.read(TARGET)
    baseline=verified(old_data,oldpin['slider'],'baseline slider')
    stable_data=z.read(STABLE)
    stable=verified(stable_data,oldpin['stable'],'baseline stable')
    candidate_data=changes.get(TARGET,old_data)
    candidate=verified(candidate_data,newpin['slider'],'expected candidate slider')
    need(changes.get(STABLE,stable_data)==stable_data,'changed immutable stable material')
    verified(stable_data,newpin['stable'],'expected stable')
    verified(parent_root,oldpin['root'],'baseline root')
    verified(parent_host,oldpin['jvm'],'baseline JVM owner')
    need(changes.get(CLASS,parent_host)==parent_host,'unreviewed JVM Material mutation')
    for buf,magic in ((old_data,b'dex\n039\0'),(candidate_data,b'dex\n039\0'),
                      (stable_data,b'dex\n039\0'),(parent_root,b'dex\n038\0')):
        dex(buf,magic)
    host=jvm_patch(parent_host,baseline,candidate,stable)
    staged=changes.get('classes.dex',parent_root)
    dex(staged,b'dex\n038\0')
    count=oldpin['root_types']
    need(int.from_bytes(parent_root[96:100],'little')==count==int.from_bytes(staged[96:100],'little'),
         'Manager root type count mismatch')
    area=Path(work)/'material-pin-work';area.mkdir()
    src=area/'base.dex';src.write_bytes(staged)
    before=area/'before'
    def decode(path,tree,selected=False):
        options=['--classes',TYPE] if selected else []
        run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','2',*options,path,'-o',tree)
    same=baseline==candidate
    decode(src,before,selected=same)
    a=census(before)
    need(a.get(SMALI)==oldpin['manager_owner_sha256'],'wrong baseline Manager owner')
    original=(before/SMALI).read_text(encoding='utf8')
    rewritten=manager_patch(original,baseline,candidate,stable)
    if same:
        need(host==parent_host and rewritten==original,'unchanged Material generated a mutation')
        print('Material pins: independently verified unchanged JVM and Manager inputs (no rewrite).',flush=True)
        return
    need(len(a)==count,'wrong staged Manager census')
    donor=area/'donor';target=donor/SMALI;target.parent.mkdir(parents=True)
    target.write_text(rewritten,encoding='utf8')
    dd=area/'donor.dex';dst=area/'result.dex';plan=area/'plan.tsv'
    plan.write_text(TYPE+'\treplace\n',encoding='utf8')
    run('java','-Xmx240m','-cp',cp,SM,'a','-a','26','-j','1',donor,'-o',dd)
    run('java','-Xmx384m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','26',src,dd,plan,dst)
    after=area/'after';decode(dst,after)
    b=census(after)
    need(a.keys()==b.keys() and {k for k in a if a[k]!=b[k]}=={SMALI},
         'non-Material Manager class changed')
    need((after/SMALI).read_text(encoding='utf8')==rewritten,'Manager emitted owner differs')
    root=dst.read_bytes();dex(root,b'dex\n038\0')
    changes[CLASS]=host
    changes['classes.dex']=root
    print('Material pins: verified inputs, exact inverse JVM/Manager edit, all other Manager classes unchanged.',flush=True)


# Generic integration name; preserve consistent positional contract.
pins=pin_material


def verify_candidate(z,work,cp,run,lock_path=HERE/'material-lock.json'):
    """Verify the emitted candidate, including exact inverse loader identities.

    This is not a new trust source: inverse edits must hash to the independently
    reviewed parent owners even when other legitimate root classes changed.
    """
    oldpin,newpin=load_contract(lock_path)
    members(z)
    slider=z.read(TARGET);stable_data=z.read(STABLE);root=z.read('classes.dex')
    measured=verified(slider,newpin['slider'],'final slider')
    stable=verified(stable_data,newpin['stable'],'final stable')
    baseline=(oldpin['slider']['bytes'],oldpin['slider']['sha256'])
    for buf,magic in ((slider,b'dex\n039\0'),(stable_data,b'dex\n039\0'),(root,b'dex\n038\0')):dex(buf,magic)
    need(int.from_bytes(root[96:100],'little')==oldpin['root_types'],'final Manager root count mismatch')
    inverse_host=jvm_patch(z.read(CLASS),measured,baseline,stable)
    verified(inverse_host,oldpin['jvm'],'inverse final JVM owner')
    area=Path(work)/'material-pin-verify';area.mkdir()
    source=area/'root.dex';source.write_bytes(root)
    tree=area/'owner'
    run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1','--classes',TYPE,source,'-o',tree)
    need(set(census(tree))=={SMALI},'unexpected final Manager owner selection')
    body=(tree/SMALI).read_text(encoding='utf8')
    inverse=manager_patch(body,measured,baseline,stable)
    need(sha(inverse.encode())==oldpin['manager_owner_sha256'],'inverse final Manager owner mismatch')
    print('Material final candidate: both inverse loader identities and both independent payload pins verified.',flush=True)
