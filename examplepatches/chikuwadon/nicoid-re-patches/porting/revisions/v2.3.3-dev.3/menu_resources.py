#!/usr/bin/env python3
"""Bounded compiled resource update: retain the app's existing resource IDs."""
import copy, hashlib, io, re, struct, subprocess, sys
from zipfile import ZipFile
from pathlib import Path
P=lambda *v:struct.pack("<"+"I"*len(v),*v)
H=lambda *v:struct.pack("<"+"H"*len(v),*v)
u=lambda d,p:struct.unpack_from("<I",d,p)[0]
h=lambda d,p:struct.unpack_from("<H",d,p)[0]
sha=lambda d:hashlib.sha256(d).hexdigest()
BASE="fa0105bcb7534cddec40913b0b0e0b5b463b094eef17dc8342b1afc318f83138"
TABLE="8eb2ed255402be4d52809efe560f4341f5bd411cd5407aa396e778633b6a0a6e"
DRAWABLE=0x7f070217
DRAWABLE_INDEX=535
GLOBAL_INDEX=12276
KEY_INDEX=3189
SURFACE=0x7f030197
PATH="res/drawable/nicoid_popup233.xml"
POPUP=0x01010176
ANIM=0x010100ae
ELEV=0x0101048c
WIDGETS={0x88,0x89,0x8b,0x8f,0x90,0x91,0x180,0x185}
THEMES={0xa2,0xa3,0x17c,0x17d,0x17e,0x17f,0x181,0x182,0x183,0x184}
DIALOG_SURFACES={0x181:0xff101010,0x182:0xff101010,0x183:0xff303238,0x184:0xfff5f5f5}
ENTER="res/anim/abc_grow_fade_in_from_bottom.xml"
EXIT="res/anim/abc_shrink_fade_out_from_bottom.xml"
def require(ok,msg):
    if not ok:raise ValueError(msg)
def chunk(kind,header,body):
    return H(kind,8+len(header))+P(8+len(header)+len(body))+header+body
def chunks(data,offset):
    while offset<len(data):
        k,head,size=struct.unpack_from("<HHI",data,offset)
        require(head>=8 and size>=head and offset+size<=len(data),"Invalid resource chunk")
        yield offset,k,head,data[offset:offset+size]
        offset+=size
    require(offset==len(data),"Resource chunk boundary")
def val(t,v):return H(8)+bytes([0,t])+P(v)
def value_map(k,t,v):return P(k)+val(t,v)
def attr_ids(android):
    out=subprocess.check_output(["javap","-classpath",str(android),"-constants","android.R$attr"],text=True)
    ids=dict((name,int(n)) for name,n in re.findall(r"public static final int (\w+) = (\d+);",out))
    return {name:ids[name] for name in ("popupMenuStyle","listPopupWindowStyle","popupWindowStyle")}
def string_pool(strings):
    data=bytearray();offsets=[]
    for st in strings:
        enc=st.encode("utf-8")
        require(len(enc)<128 and len(st)<128,"Long XML string")
        offsets.append(len(data));data+=bytes([len(st),len(enc)])+enc+b"\0"
    data+=b"\0"*((-len(data))%4)
    return chunk(1,P(len(strings),0,0x100,28+4*len(strings),0),P(*offsets)+data)
def shape_xml():
    strings=["color","radius","left","top","right","bottom","android","http://schemas.android.com/apk/res/android","shape","solid","corners","padding"]
    ids=[0x010101a5,0x010101a8,0x010101ad,0x010101ae,0x010101af,0x010101b0]
    ns=7;none=0xffffffff
    def node(k,body):return chunk(k,P(1,none),body)
    def start(name,attrs):
        return node(0x102,P(none,name)+H(20,20,len(attrs),0,0,0)+b"".join(P(ns,i,none)+val(t,v) for i,t,v in attrs))
    def end(name):return node(0x103,P(none,name))
    body=string_pool(strings)+chunk(0x180,b"",P(*ids))
    body+=node(0x100,P(6,7))+start(8,[])
    for name,attrs in [(9,[(0,2,SURFACE)]),(10,[(1,5,0xc01)]),(11,[(2,5,1),(3,5,0x401),(4,5,1),(5,5,0x401)])]:
        body+=start(name,attrs)+end(name)
    return chunk(3,b"",body+end(8)+node(0x101,P(6,7)))
def append_pool(data,name,expected):
    # Preserve the original string indices, string offsets, spans and style offsets.
    head=h(data,2);count=u(data,8);style_count=u(data,12)
    require(head==28 and u(data,16)==0x100 and count==expected,"Unexpected string pool")
    start=u(data,20);styles=u(data,24);end=styles or len(data)
    require(start==head+4*(count+style_count) and start<=end,"Unexpected string pool layout")
    raw=name.encode("utf8")
    require(len(raw)<128 and len(name)<128,"New string too long")
    added=bytes([len(name),len(raw)])+raw+b"\0"
    added+=b"\0"*((-len(added))%4)
    new_start=start+4;new_styles=styles+4+len(added) if styles else 0
    new=H(1,28)+P(len(data)+4+len(added),count+1,style_count,0x100,new_start,new_styles)
    new+=data[head:head+count*4]+P(end-start)+data[head+count*4:start]
    new+=data[start:end]+added+data[end:]
    require(len(new)==u(new,4),"New pool length")
    return new
def drawable_chunk(c,k):
    require(c[8]==7 and c[9]==0 and u(c,12)==DRAWABLE_INDEX,"Unexpected drawable type")
    head=h(c,2)
    if k==0x202:
        require(head==16 and len(c)==head+4*DRAWABLE_INDEX,"Unexpected drawable type spec")
        new=c[:12]+P(DRAWABLE_INDEX+1)+c[16:]+P(0)
    else:
        start=u(c,16)
        require(start==head+DRAWABLE_INDEX*4,"Unexpected drawable offsets")
        default=not any(c[24:head])
        entry=H(8,0)+P(KEY_INDEX)+val(3,GLOBAL_INDEX) if default else b""
        offset=len(c)-start if default else 0xffffffff
        new=c[:12]+P(DRAWABLE_INDEX+1,start+4)+c[20:head]+c[head:start]+P(offset)+c[start:]+entry
    return new[:4]+P(len(new))+new[8:]
def style_chunk(data,ids,report):
    head=h(data,2);count=u(data,12);start=u(data,16)
    require(data[9]==0 and start==head+count*4,"Unexpected style encoding")
    offsets=[u(data,head+i*4) for i in range(count)]
    present=sorted((off,i) for i,off in enumerate(offsets) if off!=0xffffffff)
    require(len(set(off for off,i in present))==len(present),"Duplicate style offsets")
    body=bytearray();new_offsets=list(offsets)
    for j,(off,i) in enumerate(present):
        end=present[j+1][0] if j+1<len(present) else len(data)-start
        raw=data[start+off:start+end]
        new_offsets[i]=len(body)
        if i in WIDGETS|THEMES:
            require(h(raw,0)==16 and h(raw,2)&1 and len(raw)==16+12*u(raw,12),"Unexpected complex style entry")
            entries={u(raw,q):raw[q:q+12] for q in range(16,len(raw),12)}
            before=dict(entries)
            if i in WIDGETS:
                for k,t,v in [(POPUP,1,DRAWABLE),(ANIM,1,0x7f100003),(ELEV,5,1)]:
                    entries[k]=value_map(k,t,v)
            else:
                for k,v in [(ids["popupMenuStyle"],0x7f100163),(ids["listPopupWindowStyle"],0x7f10015f),(ids["popupWindowStyle"],0x7f100165)]:
                    entries[k]=value_map(k,1,v)
                if i in DIALOG_SURFACES:entries[SURFACE]=value_map(SURFACE,0x1c,DIALOG_SURFACES[i])
            raw=raw[:12]+P(len(entries))+b"".join(entries[k] for k in sorted(entries))
            report.append({"style":hex(0x7f100000|i),"config":data[20:head].hex(),"changed_attrs":[hex(k) for k in entries if before.get(k)!=entries[k]]})
        body+=raw
    new=data[:head]+P(*new_offsets)+body
    return new[:4]+P(len(new))+new[8:]
def table(data,ids):
    require(sha(data)==TABLE,"Unexpected resources.arsc baseline")
    out=[];report=[]
    for pos,k,head,raw in chunks(data,h(data,2)):
        if k==1:raw=append_pool(raw,PATH,GLOBAL_INDEX)
        elif k==0x200:
            require(u(raw,8)==127 and head==288,"Unexpected app package")
            parts=[]
            default_drawable=0;specs=0
            for offset,kk,hh,c in chunks(raw,head):
                if kk==1 and offset==u(raw,276):
                    c=append_pool(c,"nicoid_popup233",KEY_INDEX)
                elif kk in (0x201,0x202) and c[8]==7:
                    if kk==0x202:specs+=1
                    elif not any(c[24:hh]):default_drawable+=1
                    c=drawable_chunk(c,kk)
                elif kk==0x201 and c[8]==16:c=style_chunk(c,ids,report)
                parts.append(c)
            require(default_drawable==1 and specs==1,"Incomplete drawable type inventory")
            raw=raw[:head]+b"".join(parts)
            raw=raw[:4]+P(len(raw))+raw[8:]
        else:raise ValueError("Unexpected top-level table chunk")
        out.append(raw)
    new=data[:h(data,2)]+b"".join(out)
    require(len(report)>=18,"Popup theme inventory incomplete")
    return new[:4]+P(len(new))+new[8:],report
def anim_xml(data,enter):
    b=bytearray(data);ids=[];counts={}
    for pos,k,head,raw in chunks(data,8):
        if k==0x180:ids=[u(raw,q) for q in range(head,len(raw),4)]
        if k!=0x102:continue
        start=16+h(raw,24);count=h(raw,28)
        for n in range(count):
            q=start+n*20;idx=u(raw,q+4);aid=ids[idx] if idx<len(ids) else 0
            if aid==0x01010198:t,v=0x10,150 if enter else 100
            elif aid in (0x010101c2,0x010101c4) and enter:t,v=4,0x3f7ae148
            elif aid in (0x010101c3,0x010101c5) and not enter:t,v=4,0x3f800000
            else:continue
            b[pos+q+12:pos+q+20]=val(t,v)
            counts[aid]=counts.get(aid,0)+1
    require(counts.get(0x01010198)==2 and len(counts)==3,"Unexpected animation attributes")
    return bytes(b)
def update(data,ids):
    require(sha(data)==BASE,"Unexpected resource archive baseline")
    out=io.BytesIO()
    with ZipFile(io.BytesIO(data)) as a:
        require(a.testzip() is None and len(a.namelist())==len(set(a.namelist())) and PATH not in a.namelist(),"Invalid resource input")
        compiled,report=table(a.read("resources.arsc"),ids)
        edits={"resources.arsc":compiled,ENTER:anim_xml(a.read(ENTER),True),EXIT:anim_xml(a.read(EXIT),False),PATH:shape_xml()}
        with ZipFile(out,"w") as z:
            for info in a.infolist():z.writestr(copy.copy(info),edits.get(info.filename,a.read(info.filename)),compresslevel=9)
            template=copy.copy(a.getinfo("res/drawable/userinfo_background.xml"));template.filename=PATH;template.orig_filename=PATH
            z.writestr(template,edits[PATH],compresslevel=9)
        with ZipFile(io.BytesIO(out.getvalue())) as z:
            require(z.testzip() is None and set(z.namelist())==set(a.namelist())|{PATH},"Resource archive inventory")
            for name in z.namelist():
                require(z.read(name)==(edits[name] if name in edits else a.read(name)),"Unexpected resource change: "+name)
    return out.getvalue(),{"style_edits":report,"resource_members_changed":sorted(edits),"corner_dp":12,"border":False,"shadow":False}
if __name__=="__main__":
    data,report=update(Path(sys.argv[1]).read_bytes(),attr_ids(Path(sys.argv[2])))
    Path(sys.argv[3]).write_bytes(data)
    print(report)
