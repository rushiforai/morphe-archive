"""Relocate the 13 pre-existing live intent filters. No domain/permission expansion."""
import hashlib, importlib.util, struct, zlib
from pathlib import Path
A='e.e.a.NicoliveActivity'
ENTRY='e.e.a.LiveLinkEntry268'
OLD='7ab4de0a0fd61f4b675ada39cacc67d8046272827e49922a7cf19d9f9eed5848'
def need(b,s):
    if not b: raise ValueError(s)
def parser():
    rev=Path(__file__).resolve().parent.parent
    p=rev/'v2.6.3-dev.7/resource/merge_manifest.py'
    spec=importlib.util.spec_from_file_location('manifest_merge263',p)
    m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
def edit_manifest(data):
    need(hashlib.sha256(data).hexdigest()==OLD,'unexpected live manifest parent')
    m=parser()
    ss,raw,flags,ids,rows=m.parse(data)
    enc=ENTRY.encode('utf-16le')
    need(ENTRY not in ss,'duplicate entry')
    entry=len(ss)
    if flags&256:
        u=ENTRY.encode();raw.append(m.put_len(len(enc)//2,1)+m.put_len(len(u),1)+u+b'\0')
    else:raw.append(m.put_len(len(enc)//2,2)+enc+b'\0\0')
    def tag(b):return ss[m.U32(b,20)]
    def attrs(b):
        return [(ss[m.U32(b,40+i*20)],36+i*20) for i in range(m.U16(b,28))]
    def name(b):
        x=dict(attrs(b)).get('name')
        return ss[m.U32(b,x+16)] if x is not None else ''
    idx=[i for i,(t,b) in enumerate(rows) if t==0x102 and tag(b)=='activity' and name(b)==A]
    need(len(idx)==1,'one native live activity');i=idx[0]
    j=next(k for k in range(i+1,len(rows)) if rows[k][0]==0x103 and tag(rows[k][1])=='activity')
    inner=rows[i+1:j];need(sum(t==0x102 and tag(b)=='intent-filter' for t,b in inner)==13,'live filters changed')
    orig=rows[i][1];end=rows[j][1]
    native=bytearray(orig);exp=dict(attrs(orig))['exported']
    # Original UI remains reachable to the app and its own PendingIntents,
    # not by arbitrary Android intents injecting extras. Only relay exported.
    need(orig[exp+15]==0x12 and m.U32(orig,exp+16)!=0,'export precondition')
    struct.pack_into('<I',native,exp+16,0)
    relay=bytearray(orig);off=dict(attrs(orig))['name']
    struct.pack_into('<I',relay,off+16,entry)
    if m.U32(relay,off+8)!=0xffffffff:struct.pack_into('<I',relay,off+8,entry)
    chunks=list(m.chunks(data,8))
    # No new attribute names/resources; keep original resource map byte-for-byte.
    body=m.packpool(raw,flags)+chunks[1][1]+b''.join(b for _,b in rows[:i])+native+end+relay+b''.join(b for _,b in inner)+end+b''.join(b for _,b in rows[j+1:])
    return struct.pack('<HHI',3,8,8+len(body))+body
def edit(resource_bytes):
    # Reuse the existing fail-closed binary ZIP parser. Do not inflate/deflate
    # the 1,775 untouched entries, including pinned NSC/CA resources.
    p=Path(__file__).resolve().parent.parent/'v2.6.7-dev.3/tls/change.py'
    spec=importlib.util.spec_from_file_location('live_zip_records267',p)
    arc=importlib.util.module_from_spec(spec);spec.loader.exec_module(arc)
    archive,rows,end=arc.archive_records(resource_bytes)
    with archive:
        need(archive.namelist().count('AndroidManifest.xml')==1,'manifest count')
        new=edit_manifest(archive.read('AndroidManifest.xml'))
    local,central=bytearray(),bytearray()
    for info,h,comp,c in rows:
        if info.filename=='AndroidManifest.xml':
            need(info.compress_type==8,'unexpected AndroidManifest compression')
            enc=zlib.compressobj(9,zlib.DEFLATED,-15)
            comp=enc.compress(new)+enc.flush()
            sizes=(zlib.crc32(new)&0xffffffff,len(comp),len(new))
            h=arc.rewrite_at(h,14,'<III',*sizes);c=arc.rewrite_at(c,16,'<III',*sizes)
        central.extend(arc.rewrite_at(c,42,'<I',len(local)))
        local.extend(h);local.extend(comp)
    return bytes(local+central+arc.rewrite_at(end,12,'<II',len(central),len(local)))
