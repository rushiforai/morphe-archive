#!/usr/bin/env python3
"""Dev.4: add a dedicated popup color attribute without recoloring other UI."""
import copy, hashlib, importlib.util, io, struct
from pathlib import Path
from zipfile import ZipFile
# Load the historical utility by its exact path; do not reorder sys.path.
_resource_path=Path(__file__).resolve().parents[1]/"v2.3.3-dev.3"/"menu_resources.py"
_resource_spec=importlib.util.spec_from_file_location("nicoid_dev3_menu_resources",_resource_path)
_resources=importlib.util.module_from_spec(_resource_spec)
_resource_spec.loader.exec_module(_resources)
P,H,u,h,chunks,append_pool,val,value_map,require=(
    _resources.P,_resources.H,_resources.u,_resources.h,_resources.chunks,
    _resources.append_pool,_resources.val,_resources.value_map,_resources.require
)
BASE="d2165be057b493bf3e756c8eddcaa1f576b6c3d18968530466087d5116adf365"
TABLE="ce919a00183ec84b31cf4cea245aa0a6d83b404c14c3ed7540c5cd2369257400"
OLD=0x7f030197
ATTR=0x7f0301cf
KEY=3190
DARK=0xff222428
OLD_DARK=0xff303238
PATH="res/drawable/nicoid_popup233.xml"
THEMES={0xa2,0x17c,0x17d,0x17e,0x17f,0x181,0x182,0x183,0x184}

def sha(d):return hashlib.sha256(d).hexdigest()
def sized(c):return c[:4]+P(len(c))+c[8:]
def attr_chunk(c,k,head):
    require(c[8]==3 and c[9]==0 and u(c,12)==463,"Unexpected attr inventory")
    if k==0x202:
        require(head==16 and len(c)==16+463*4,"Unexpected attr spec")
        return sized(c[:12]+P(464)+c[16:]+P(0))
    start=u(c,16);require(start==head+463*4 and not any(c[24:head]),"Unexpected attr configuration")
    pos=start+u(c,head+0x197*4)
    old=c[pos:pos+16+12*u(c,pos+12)]
    require(old.hex()=="10000300ea0800000000000001000000000000010800001010000000","Unexpected original color attr")
    entry=H(16,1)+P(KEY)+old[8:]
    return sized(c[:12]+P(464,start+4)+c[20:head]+c[head:start]+P(len(c)-start)+c[start:]+entry)

def style_chunk(c,head,report):
    count=u(c,12);start=u(c,16)
    require(c[9]==0 and start==head+count*4,"Unexpected style layout")
    offsets=[u(c,head+4*i) for i in range(count)]
    present=sorted((off,i) for i,off in enumerate(offsets) if off!=0xffffffff)
    body=bytearray();new_offsets=list(offsets)
    for j,(off,i) in enumerate(present):
        end=present[j+1][0] if j+1<len(present) else len(c)-start
        raw=c[start+off:start+end];new_offsets[i]=len(body)
        if i in THEMES:
            require(h(raw,0)==16 and h(raw,2)&1 and len(raw)==16+12*u(raw,12),"Unexpected style bag")
            values={u(raw,q):raw[q:q+12] for q in range(16,len(raw),12)}
            require(ATTR not in values,"Popup color already defined")
            if OLD in values:
                entry=values[OLD];require(entry[7]==0x1c,"Unexpected theme color type")
                old=u(entry,8);color=DARK if old==OLD_DARK else old
                values[ATTR]=value_map(ATTR,0x1c,color)
                raw=raw[:12]+P(len(values))+b"".join(values[k] for k in sorted(values))
                report.append({"style":hex(0x7f100000|i),"original_surface":hex(old),"popup_surface":hex(color)})
        body+=raw
    return sized(c[:head]+P(*new_offsets)+body)

def table(data):
    require(sha(data)==TABLE,"Unexpected dev.3 resource table")
    out=[];report=[];nattr=0;nkey=0
    for _,kind,head,c in chunks(data,h(data,2)):
        if kind==0x200:
            require(u(c,8)==127 and head==288,"Unexpected package")
            parts=[]
            for off,k,hd,d in chunks(c,head):
                if k==1 and off==u(c,276):
                    d=append_pool(d,"nicoidPopupSurface234",KEY);nkey+=1
                elif k in (0x201,0x202) and d[8]==3:
                    d=attr_chunk(d,k,hd);nattr+=1
                elif k==0x201 and d[8]==16:
                    d=style_chunk(d,hd,report)
                parts.append(d)
            c=sized(c[:head]+b"".join(parts))
        out.append(c)
    require(nattr==2 and nkey==1 and len(report)==9,"Unexpected dedicated popup attribute inventory")
    require(sum(x["popup_surface"]==hex(DARK) for x in report)==3,"Unexpected dark theme inventory")
    return sized(data[:h(data,2)]+b"".join(out)),report

def drawable(data):
    old=val(2,OLD);new=val(2,ATTR)
    require(data.count(old)==1,"Unexpected popup drawable color")
    return data.replace(old,new,1)

def update(data):
    require(sha(data)==BASE,"Unexpected dev.3 resource archive")
    out=io.BytesIO()
    with ZipFile(io.BytesIO(data)) as a:
        require(a.testzip() is None and len(a.namelist())==len(set(a.namelist())),"Invalid resource archive")
        compiled,report=table(a.read("resources.arsc"))
        edits={"resources.arsc":compiled,PATH:drawable(a.read(PATH))}
        with ZipFile(out,"w") as z:
            for info in a.infolist():z.writestr(copy.copy(info),edits.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(io.BytesIO(out.getvalue())) as z:
            require(z.testzip() is None and z.namelist()==a.namelist(),"Changed resource member inventory")
            for name in z.namelist():require(z.read(name)==edits.get(name,a.read(name)),"Unexpected resource change "+name)
    return out.getvalue(),report
