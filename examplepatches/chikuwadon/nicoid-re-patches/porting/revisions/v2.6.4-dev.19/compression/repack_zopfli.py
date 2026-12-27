"""Lossless, fail-closed classic ZIP repack for fixed nicoid MPP inputs.

Only compressed encodings change. Preserve local and central metadata exactly,
except CRC/sizes for the recursively repacked cast-sdk.zip and compressed sizes
and local offsets for the archive. Never changes resources.zip, DEX contents,
licenses/notices, archive names, modes, timestamps, flags or order. No app runtime
dependency. Build tool: the SHA-256-pinned official py-zopfli 0.4.3 wheel.
"""
from __future__ import annotations
import argparse, hashlib, importlib.metadata, io, json, pathlib, struct, time, zipfile, zlib
import zopfli.zlib

VERSION='0.4.3'
CAST='nicoid/cast-sdk.zip'
CAST_MEMBERS=('entrypoints.dex','sdk-1.dex','sdk-2.dex','sdk-3.dex')
LOCAL=struct.Struct('<4s5H3L2H')
CENTRAL=struct.Struct('<4s6H3L5H2L')
EOCD=struct.Struct('<4s4H2LH')
def need(ok,msg):
    if not ok: raise ValueError(msg)
def sha(data): return hashlib.sha256(data).hexdigest()
def write_at(data,off,fmt,*values):
    out=bytearray(data);struct.pack_into(fmt,out,off,*values);return bytes(out)
def deflate(data):
    # All options defining the result are explicit. Zlib's wrapper is stripped
    # only after verifying a complete standard stream and Adler checksum.
    encoded=zopfli.zlib.compress(data,numiterations=1,blocksplitting=1,blocksplittingmax=15)
    need(zlib.decompress(encoded)==data,'Zopfli zlib round trip')
    raw=encoded[2:-4]
    check=zlib.decompressobj(-15)
    result=check.decompress(raw)+check.flush()
    need(check.eof and not check.unused_data and not check.unconsumed_tail and result==data,'DEFLATE round trip')
    return raw
def safe_path(name):
    return bool(name) and '\\' not in name and not any(x in ('','.','..') for x in name.split('/'))
def repackage(source,*,cast=False):
    """Return classic ZIP bytes; fixed layout and no ZIP64, duplicate or hidden members."""
    local_data=bytearray(); central_data=bytearray(); changed=[]; expected={}
    with zipfile.ZipFile(io.BytesIO(source)) as z:
        infos=z.infolist()
        need(z.testzip() is None,'input CRC')
        need(len(infos)==len({i.filename for i in infos}), 'duplicate input path')
        need(not cast or set(z.namelist())==set(CAST_MEMBERS), 'Cast closure entry set')
        # Exact, contiguous local headers and central records. No prepended data,
        # data descriptors, unknown flags, encryption or unsupported compression.
        pos=0; cpos=z.start_dir
        for i in infos:
            need(safe_path(i.filename) and i.flag_bits==0 and i.compress_type==zipfile.ZIP_DEFLATED and not i.is_dir(),
                 'unsupported entry '+i.filename)
            need(pos==i.header_offset,'unexpected local offset')
            need(pos+LOCAL.size<=cpos,'truncated local header')
            h=LOCAL.unpack_from(source,pos)
            need(h[0]==b'PK\x03\x04' and h[1:4]==(i.extract_version,0,zipfile.ZIP_DEFLATED),
                 'local header flags/method')
            need(h[6:9]==(i.CRC,i.compress_size,i.file_size),'local CRC/size mismatch')
            datapos=pos+LOCAL.size+h[9]+h[10]; end=datapos+i.compress_size
            header=source[pos:datapos]
            name=source[pos+LOCAL.size:pos+LOCAL.size+h[9]]
            need(name==i.filename.encode('ascii') and end<=z.start_dir,'local name/length')
            comp=source[datapos:end];pos=end
            need(cpos+CENTRAL.size<=len(source),'truncated central header')
            ch=CENTRAL.unpack_from(source,cpos)
            need(ch[0]==b'PK\x01\x02' and ch[2:5]==(i.extract_version,0,zipfile.ZIP_DEFLATED),
                 'central header flags/method')
            need(ch[7:10]==(i.CRC,i.compress_size,i.file_size) and ch[16]==i.header_offset,
                 'central CRC/size/local offset mismatch')
            cend=cpos+CENTRAL.size+ch[10]+ch[11]+ch[12]
            c_header=source[cpos:cend]
            need(source[cpos+CENTRAL.size:cpos+CENTRAL.size+ch[10]]==name,'central name mismatch')
            cpos=cend
            plain=z.read(i)
            newplain=plain
            if not cast and i.filename==CAST:
                newplain,nested=repackage(plain,cast=True)
                changed.extend((CAST+'!'+n,a,b) for n,a,b in nested)
                newcomp=deflate(newplain)
            elif len(plain)>=4096:
                newcomp=min((comp,deflate(plain)),key=len)
            else:
                newcomp=comp
            want_crc=zlib.crc32(newplain)&0xffffffff
            sizes=(want_crc,len(newcomp),len(newplain))
            newpos=len(local_data)
            local_data.extend(write_at(header,14,'<III',*sizes))
            local_data.extend(newcomp)
            central_data.extend(write_at(write_at(c_header,16,'<III',*sizes),42,'<I',newpos))
            expected[i.filename]=sha(newplain)
            if newcomp!=comp: changed.append((i.filename,len(comp),len(newcomp)))
        need(pos==z.start_dir,'local archive has trailing/hidden data')
        e=EOCD.unpack_from(source,cpos)
        need(e[0]==b'PK\x05\x06' and e[1:5]==(0,0,len(infos),len(infos)) and
             e[5]==cpos-z.start_dir and e[6]==z.start_dir and cpos+EOCD.size+e[7]==len(source),
             'unsupported end records / ZIP64 / hidden data')
        end=source[cpos:]
        result=bytes(local_data+central_data+write_at(end,12,'<II',len(central_data),len(local_data)))
        # Check every field via independent stdlib parser (not only our offsets).
        fields=('filename','date_time','compress_type','comment','extra','create_system',
                'create_version','extract_version','reserved','flag_bits','volume','internal_attr','external_attr')
        with zipfile.ZipFile(io.BytesIO(result)) as out:
            need(out.testzip() is None and out.namelist()==z.namelist() and out.comment==z.comment,'output inventory/CRC')
            for i,j in zip(infos,out.infolist()):
                need(all(getattr(i,k)==getattr(j,k) for k in fields),'changed ZIP metadata '+i.filename)
                need(sha(out.read(j))==expected[i.filename],'changed payload '+i.filename)
                if cast or i.filename!=CAST:
                    need(i.file_size==j.file_size and i.CRC==j.CRC and sha(z.read(i))==sha(out.read(j)),
                         'unexpected payload change '+i.filename)
            need(len(result)<=len(source),'repack larger')
        return result,changed
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('source',type=pathlib.Path);p.add_argument('output',type=pathlib.Path)
    p.add_argument('--expected-source-sha',required=True);p.add_argument('--expected-output-sha');p.add_argument('--report',type=pathlib.Path)
    a=p.parse_args()
    need(importlib.metadata.version('zopfli')==VERSION,'unreviewed compressor version')
    need(a.source.resolve()!=a.output.resolve(),'would overwrite source')
    source=a.source.read_bytes();need(sha(source)==a.expected_source_sha,'unreviewed source MPP')
    t=time.perf_counter();data,rows=repackage(source)
    if a.expected_output_sha:need(sha(data)==a.expected_output_sha,'non-reproducible repack')
    a.output.write_bytes(data)
    elapsed=round(time.perf_counter()-t,3)
    print('REPACK',len(source),'->',len(data),'bytes',sha(data),'seconds',elapsed,'changed encodings',len(rows))
    if a.report:
        a.report.write_text(json.dumps({'source_sha256':sha(source),'result_sha256':sha(data),'source_bytes':len(source),'result_bytes':len(data),'seconds':elapsed,'encodings':[{'name':name,'before':old,'after':new} for name,old,new in rows]},indent=2)+'\n',encoding='utf-8')
if __name__=='__main__': main()
