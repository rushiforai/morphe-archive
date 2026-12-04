"""Check real compiled Android resources, not assumed preference values."""
import io,struct,sys
from zipfile import ZipFile

def u16(b,p):return struct.unpack_from("<H",b,p)[0]
def u32(b,p):return struct.unpack_from("<I",b,p)[0]
def chunks(b,start,end):
    while start<end:
        t,h,n=struct.unpack_from("<HHI",b,start)
        if h<8 or n<h or start+n>end:raise ValueError("Invalid resource chunk")
        yield start,t,h,n
        start+=n
    if start!=end:raise ValueError("Invalid resource boundary")
def pool(b,p):
    if u16(b,p)!=1:raise ValueError("Expected string pool")
    count,flags,start=u32(b,p+8),u32(b,p+16),u32(b,p+20)
    result=[]
    for i in range(count):
        q=p+start+u32(b,p+u16(b,p+2)+i*4)
        if flags&256:
            def length(q):
                return (((b[q]&127)<<8|b[q+1],q+2) if b[q]&128 else (b[q],q+1))
            _,q=length(q);n,q=length(q)
            result.append(b[q:q+n].decode("utf-8"))
        else:
            n=u16(b,q);q+=2
            if n&0x8000:n=((n&0x7fff)<<16)|u16(b,q);q+=2
            result.append(b[q:q+2*n].decode("utf-16-le"))
    return result
def quality_pref(xml):
    strings=pool(xml,8)
    for p,t,h,n in chunks(xml,8,len(xml)):
        if t!=0x102:continue
        start,size,count=struct.unpack_from("<HHH",xml,p+24)
        attrs={}
        for i in range(count):
            q=p+16+start+i*size
            key=strings[u32(xml,q+4)];raw=u32(xml,q+8)
            typ=xml[q+15];val=u32(xml,q+16)
            attrs[key]=strings[raw] if raw!=0xffffffff else ("ref",val) if typ==1 else strings[val] if typ==3 else val
        if attrs.get("key")=="quality_mode":return attrs
    raise ValueError("No normal quality preference")
def array(table,rid):
    glob=pool(table,12);matches=[]
    for p,t,h,n in chunks(table,12,len(table)):
        if t!=0x200 or u32(table,p+8)!=rid>>24:continue
        for q,tt,hh,nn in chunks(table,p+h,p+n):
            if tt!=0x201 or table[q+8]!=(rid>>16)&255:continue
            if table[q+9]:raise ValueError("Unexpected sparse quality array")
            count,start=u32(table,q+12),u32(table,q+16);index=rid&65535
            if index>=count:continue
            off=u32(table,q+hh+index*4)
            if off==0xffffffff:continue
            a=q+start+off;size,flags=struct.unpack_from("<HH",table,a)
            if not flags&1:raise ValueError("Not a resource array")
            vals=[]
            for i in range(u32(table,a+12)):
                v=a+size+i*12
                if table[v+7]!=3:raise ValueError("Expected string array")
                vals.append(glob[u32(table,v+8)])
            matches.append(vals)
    if not matches or any(v!=matches[0] for v in matches):raise ValueError("Missing or inconsistent quality array")
    return matches[0]
def check(path):
    with ZipFile(path) as m,ZipFile(io.BytesIO(m.read("nicoid/resources.zip"))) as r:
        attrs=quality_pref(r.read("res/xml/pref.xml"))
        typ,rid=attrs["entryValues"]
        if typ!="ref":raise ValueError("Quality entry values are not resource-backed")
        values=array(r.read("resources.arsc"),rid)
    if values!=["0","5","3","4"] or str(attrs["defaultValue"])!="0":
        raise ValueError("Quality preference ABI changed: "+repr(values))
    auto="6"
    if auto in values or len(set(values))!=len(values):raise ValueError("Quality value collision")
    print("PASS real resource quality values "+repr(values)+" default=0; Auto="+auto)
if __name__=="__main__":check(sys.argv[1])
