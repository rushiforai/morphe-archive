"""Opt in only the settings Activity; no changes to legacy Back handlers."""
import struct
from hashlib import sha256,sha1
from zlib import adler32
from zipfile import ZipFile
from io import BytesIO
import copy
BASE="188df7af2f8c422fac6e5f519f29c2ac4783930f082698d47dfa06d865371758"
MANIFEST="531abcdb4115273a96dc0b1e150d18435c5187e370fb194e70ba2940a2dddafe"
RESOURCE="eb54b010ad5b8422cde58c801ccff17a8ecb3fadb051d6c3fe5b596fc5ef3626"
ATTR="enableOnBackInvokedCallback"
ATTR_ID=0x0101066c
ACTIVITY="com.sauzask.nicoid.NicoidSetting"
ANDROID="http://schemas.android.com/apk/res/android"
OLD="2.3.3-dev.24"; NEW="2.3.3-dev.25"
def require(ok,message):
    if not ok:raise ValueError(message)
def u32(data,p):return struct.unpack_from("<I",data,p)[0]
def chunks(data):
    require(len(data)>=8 and struct.unpack_from("<HHI",data)==(3,8,len(data)),"Invalid binary XML")
    p=8;out=[]
    while p<len(data):
        typ,head,size=struct.unpack_from("<HHI",data,p)
        require(8<=head<=size and size%4==0 and p+size<=len(data),"Invalid chunk")
        out.append((typ,data[p:p+size]));p+=size
    return out
def strings(pool):
    typ,head,size,count,styles,flags,start,style_start=struct.unpack_from("<HHIIIIII",pool)
    require((typ,head,size,styles,flags,style_start)==(1,28,len(pool),0,0,0),"Unexpected UTF-16 pool")
    require(start==28+4*count,"Unexpected pool offsets")
    offsets=struct.unpack_from("<"+"I"*count,pool,28)
    values=[]
    for offset in offsets:
        p=start+offset;n=struct.unpack_from("<H",pool,p)[0]
        require(n<0x8000 and p+2+n*2+2<=len(pool),"Unexpected string length")
        require(pool[p+2+n*2:p+4+n*2]==b"\0\0","Unterminated UTF-16")
        values.append(pool[p+2:p+2+n*2].decode("utf-16le"))
    return values,offsets,start
def append_string(pool,value):
    names,offsets,start=strings(pool)
    require(value not in names,"Attribute already exists")
    raw=pool[start:];encoded=value.encode("utf-16le")
    data=raw+struct.pack("<H",len(encoded)//2)+encoded+b"\0\0"
    data+=b"\0"*((-len(data))%4)
    new_start=start+4
    return struct.pack("<HHIIIIII",1,28,new_start+len(data),len(names)+1,0,0,new_start,0)+struct.pack("<"+"I"*(len(names)+1),*offsets,len(raw))+data
def element(chunk,names):
    require(struct.unpack_from("<HH",chunk)==(0x102,16),"Unexpected start element")
    ns,key,offset,width,count,id_idx,class_idx,style_idx=struct.unpack_from("<IIHHHHHH",chunk,16)
    require(offset==20 and width==20 and len(chunk)==36+20*count,"Unexpected attribute layout")
    attrs=[struct.unpack_from("<IIIHBBI",chunk,36+20*i) for i in range(count)]
    return names[key],attrs,(id_idx,class_idx,style_idx)
def patch_manifest(data):
    require(sha256(data).hexdigest()==MANIFEST,"Not exact reviewed dev.24 manifest")
    original=chunks(data);pool=next(b for t,b in original if t==1);names,_,_=strings(pool)
    require(names.count(ANDROID)==1 and ATTR not in names,"Unexpected attribute namespace")
    i=len(names);ns=names.index(ANDROID)
    out=[];found=0
    for t,b in original:
        if t==1:b=append_string(b,ATTR)
        elif t==0x180:
            require(len(b)==8+4*i and ATTR_ID not in struct.unpack_from("<"+"I"*i,b,8),"Unexpected resource map")
            b=b[:4]+struct.pack("<I",len(b)+4)+b[8:]+struct.pack("<I",ATTR_ID)
        elif t==0x102:
            tag,attrs,indexes=element(b,names)
            if tag=="activity" and any(names[a[1]]=="name" and a[5]==3 and names[a[6]]==ACTIVITY for a in attrs):
                require(all(a[1]!=i for a in attrs),"Duplicate activity attribute")
                require(all(x<=len(attrs) for x in indexes),"Invalid special indices")
                # New framework ID is higher than all existing attributes of
                # this activity; append without shifting any special index.
                b=bytearray(b)
                struct.pack_into("<I",b,4,len(b)+20)
                struct.pack_into("<H",b,28,len(attrs)+1)
                b=bytes(b)+struct.pack("<IIIHBBI",ns,i,0xffffffff,8,0,0x12,0xffffffff)
                found+=1
        out.append(b)
    require(found==1,"Settings activity not unique")
    body=b"".join(out);result=struct.pack("<HHI",3,8,8+len(body))+body
    verify_manifest(data,result)
    return result
def verify_manifest(before,after):
    a=chunks(before);b=chunks(after)
    require([x[0] for x in a]==[x[0] for x in b],"Chunk inventory changed")
    old=next(x for t,x in a if t==1);new=next(x for t,x in b if t==1)
    names,offsets,_=strings(old);names2,offsets2,_=strings(new)
    require(names2==names+[ATTR] and offsets2[:-1]==offsets,"Existing string indexes changed")
    changed=0
    for (t,x),(_,y) in zip(a,b):
        if t==1:continue
        if t==0x180:
            require(y[8:-4]==x[8:] and u32(y,len(y)-4)==ATTR_ID,"Resource IDs changed")
        elif t==0x102:
            tag,attrs,indexes=element(x,names)
            tag2,attrs2,indexes2=element(y,names2)
            if tag=="activity" and any(names[v[1]]=="name" and v[5]==3 and names[v[6]]==ACTIVITY for v in attrs):
                require(tag2==tag and indexes2==indexes and attrs2[:-1]==attrs and len(attrs2)==len(attrs)+1,"Existing settings attrs changed")
                require(attrs2[-1]==(names.index(ANDROID),len(names),0xffffffff,8,0,0x12,0xffffffff),"Incorrect opt-in")
                require(x[:4]==y[:4] and x[8:28]==y[8:28] and x[30:]==y[30:-20],"Other settings bytes changed")
                changed+=1
            else:require(x==y,"Unrelated XML element changed")
        else:require(x==y,"Unrelated XML chunk changed")
    require(changed==1,"Settings opt-in not unique")
def version_dex(data):
    require(data[:4]==b"dex\n" and u32(data,32)==len(data),"Invalid DEX")
    require(data[12:32]==sha1(data[32:]).digest() and u32(data,8)==adler32(data[12:]),"Invalid input DEX integrity")
    count,table=struct.unpack_from("<II",data,56)
    pairs={OLD.encode():NEW.encode(),("v"+OLD+" @chikuwadon").encode():("v"+NEW+" @chikuwadon").encode()}
    records=[]
    for i in range(count):
        p=u32(data,table+i*4);q=p
        while data[q]&128:q+=1
        q+=1
        end=data.index(0,q)
        records.append((q,end,data[q:end]))
    out=bytearray(data);seen=set()
    for i,(start,end,value) in enumerate(records):
        if value not in pairs:continue
        replacement=pairs[value]
        require(value not in seen and len(value)==len(replacement),"Duplicate/version length")
        require(i>0 and i+1<count and records[i-1][2]<replacement<records[i+1][2],"DEX string order would change")
        require(replacement not in [r[2] for r in records],"New version already exists")
        out[start:end]=replacement;seen.add(value)
    require(seen==set(pairs),"Version strings missing")
    out[12:32]=sha1(out[32:]).digest();struct.pack_into("<I",out,8,adler32(out[12:]))
    require(len(out)==len(data) and out[32:]!=data[32:],"Invalid version edit")
    require(out.count(NEW.encode())==2 and OLD.encode() not in out,"Unexpected version occurrences")
    return bytes(out)
def resource_zip(data):
    require(sha256(data).hexdigest()==RESOURCE,"Unexpected resource archive")
    dest=BytesIO()
    with ZipFile(BytesIO(data)) as a,ZipFile(dest,"w") as b:
        names=a.namelist();require(a.testzip() is None and len(names)==len(set(names))==1503,"Resource inventory")
        new=patch_manifest(a.read("AndroidManifest.xml"))
        for info in a.infolist():b.writestr(copy.copy(info),new if info.filename=="AndroidManifest.xml" else a.read(info.filename),compresslevel=9)
    out=dest.getvalue()
    with ZipFile(BytesIO(data)) as a,ZipFile(BytesIO(out)) as b:
        require(b.testzip() is None and a.namelist()==b.namelist(),"Resource inventory changed")
        for name in a.namelist():
            if name=="AndroidManifest.xml":verify_manifest(a.read(name),b.read(name))
            else:require(a.read(name)==b.read(name),"Unrelated resource changed: "+name)
    return out
