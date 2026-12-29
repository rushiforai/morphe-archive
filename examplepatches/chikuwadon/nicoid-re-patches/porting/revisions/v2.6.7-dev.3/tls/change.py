"""Source-only exact-domain legacy NSC candidate, using official pinned ARSCLib.

The certificate is a public CA certificate, not a private MPP/artifact.
Only three new qualified resources and the one resource table entry set change.
Retain original archive records and compression streams of every other member.
"""
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_STORED, ZIP_DEFLATED
from io import BytesIO
import base64
import hashlib
import json
import os
import struct
import subprocess
import sys
import tempfile
import time
import zlib

HERE=Path(__file__).resolve().parent
MEMBER='nicoid/resources.zip'
OLD='3b4d0b821f8a92e11cc6fefbc70d74e73006e351f8a1e7b850ceab6d7beac14d'
NEW='05b9d862d7612ba26c60a4b86ec3bc81c9d2f4b042e03ad14ffa3d432dda4f06'
TABLE='resources.arsc'
DEFAULT='res/xml/network_security_config.xml'
V26='res/xml-v26/network_security_config.xml'
V34='res/xml-v34/network_security_config.xml'
CERT='res/raw-v26/nicoid_tls_r46_legacy.der'
OLD_TABLE='778dfc14fd04253aeb1f0afb432bc5dca8a6884ef274c275b6ebf2b8b55718c9'
OLD_XML='5324375f6cfebe5ea1cab0bccc896164e76879c03b8b474ee1019d9c38b3f2f6'
NEW_TABLE='f28f0a463871f843030366c2f99dbf5f4d463c0457d023a1b266cb804270db4b'
NEW_XML='90c6f93868ce9b175d2fc09e324d16151f784cadd3d56dbd122c923eae1a3fde'
CERT_SHA='4fa3126d8d3a11d1c4855a4f807cbad6cf919d3a5a88b03bea2c6372d93c40c9'
JAR='arsclib-07bc67108b.jar'
JAR_URL='https://jitpack.io/com/github/MorpheApp/ARSCLib/07bc67108b/ARSCLib-07bc67108b.jar'
JAR_SHA='db14df4fecb70fc260de7c266fd9761f12b97a308366ffa6b681628648158cc0'
JAR_LEN=5384438
# Existing repo compression library is only used in a freshly extracted,
# verified build-only wheel, under its isolated subprocess.
COMPRESSOR=HERE.parents[1]/'v2.6.4-dev.19'/'compression'
LOCAL=struct.Struct('<4s5H3L2H')
CENTRAL=struct.Struct('<4s6H3L5H2L')
EOCD=struct.Struct('<4s4H2LH')


def need(ok,message):
    if not ok:raise ValueError(message)


def sha(b):return hashlib.sha256(b).hexdigest()


def cert_bytes():
    lock=json.loads((HERE/'root-r46.json').read_text(encoding='utf-8'))
    cert=base64.b64decode(lock['der_base64'],validate=True)
    need(len(cert)==1374 and lock['der_sha256']==CERT_SHA and sha(cert)==CERT_SHA,
         'unapproved official R46 certificate')
    return cert


def ensure_jar(cache):
    cache=Path(cache)
    need(cache.resolve()==cache,'unsafe public tool cache')
    dst=cache/'deps'/JAR
    need(dst.resolve()==dst and not dst.is_symlink(),'unsafe public tool path')
    if not dst.is_file():
        # Fixed official coordinate and hash, not a mutable upstream version.
        # Only this public build tool may enter the input cache.
        dst.parent.mkdir(parents=True,exist_ok=True)
        need(dst.parent.resolve()==dst.parent,'unsafe public tool directory')
        with tempfile.NamedTemporaryFile(dir=dst.parent,delete=False) as tmp:
            temp=Path(tmp.name)
        try:
            subprocess.run(['curl','--disable','--fail','--silent','--show-error','--location',
                            '--proto','=https','--proto-redir','=https',
                            '--connect-timeout','15','--max-time','50','--retry','2',
                            '--retry-delay','1','--max-filesize',str(JAR_LEN),
                            '--output',str(temp),JAR_URL],check=True,timeout=180)
            need(temp.stat().st_size==JAR_LEN and sha(temp.read_bytes())==JAR_SHA,
                 'official ARSCLib artifact hash')
            need(dst.resolve()==dst and not dst.is_symlink(),'unsafe public tool placement')
            os.replace(temp,dst)
        finally:
            temp.unlink(missing_ok=True)
    need(dst.is_file() and dst.stat().st_size==JAR_LEN and sha(dst.read_bytes())==JAR_SHA,
         'cached ARSCLib artifact hash')
    return dst


def rewrite_at(data,offset,fmt,*args):
    d=bytearray(data);struct.pack_into(fmt,d,offset,*args);return bytes(d)


def archive_records(data):
    """Return exact local/central records from the already SHA-pinned classic ZIP."""
    z=ZipFile(BytesIO(data));infos=z.infolist()
    need(z.testzip() is None and len({i.filename for i in infos})==len(infos),'archive CRC/duplicates')
    rows=[];pos=0;cpos=z.start_dir
    for info in infos:
        need(info.flag_bits==0 and info.compress_type in (ZIP_STORED,ZIP_DEFLATED) and not info.is_dir()
             and info.header_offset==pos and not info.comment and not info.extra,'unsupported resource entry')
        h=LOCAL.unpack_from(data,pos);c=CENTRAL.unpack_from(data,cpos)
        need(h[0]==b'PK\x03\x04' and c[0]==b'PK\x01\x02' and
             h[1:4]==(info.extract_version,0,info.compress_type) and
             c[2:5]==(info.extract_version,0,info.compress_type) and
             h[6:9]==c[7:10]==(info.CRC,info.compress_size,info.file_size) and
             c[16]==pos,'invalid resource ZIP header')
        datapos=pos+LOCAL.size+h[9]+h[10];end=datapos+info.compress_size
        cend=cpos+CENTRAL.size+c[10]+c[11]+c[12]
        name=info.filename.encode('ascii');need(
            data[pos+LOCAL.size:pos+LOCAL.size+h[9]]==name==data[cpos+CENTRAL.size:cpos+CENTRAL.size+c[10]]
            and end<=z.start_dir and h[10]==0 and c[11]==c[12]==0,'resource ZIP name/length')
        rows.append((info,data[pos:datapos],data[datapos:end],data[cpos:cend]))
        pos=end;cpos=cend
    e=EOCD.unpack_from(data,cpos)
    need(pos==z.start_dir and e[0]==b'PK\x05\x06' and e[1:5]==(0,0,len(infos),len(infos))
         and e[5]==cpos-z.start_dir and e[6]==z.start_dir and e[7]==0
         and len(data)==cpos+EOCD.size,'unexpected ZIP layout')
    return z,rows,data[cpos:]


def new_archive_bytes(old,table,legacy_xml,compressed_table):
    before,rows,end=archive_records(old)
    need(sha(old)==OLD and sha(before.read(TABLE))==OLD_TABLE and
         sha(before.read(DEFAULT))==OLD_XML,'unreviewed parent resources')
    need(sha(table)==NEW_TABLE and sha(legacy_xml)==NEW_XML,'unreviewed compiled resource output')
    check=zlib.decompressobj(-15);plain=check.decompress(compressed_table)+check.flush()
    need(check.eof and not check.unused_data and not check.unconsumed_tail and plain==table,
         'new ARSC compression integrity')
    # All new records are small STORED values, independent of ambient zlib.
    donor=BytesIO()
    with ZipFile(donor,'w',allowZip64=False) as out:
        for name,value in sorted({V26:legacy_xml,V34:before.read(DEFAULT),CERT:cert_bytes()}.items()):
            need(name not in before.namelist(),'existing qualified resource collision')
            i=ZipInfo(name,date_time=(2026,11,27,0,0,0));i.create_system=3
            i.external_attr=0o100644<<16;i.compress_type=ZIP_STORED
            out.writestr(i,value)
    _,new_rows,_=archive_records(donor.getvalue())
    local,central=bytearray(),bytearray()
    for i,h,comp,c in rows+new_rows:
        if i.filename==TABLE:
            crc=zlib.crc32(table)&0xffffffff;sizes=(crc,len(compressed_table),len(table))
            h=rewrite_at(h,14,'<III',*sizes);c=rewrite_at(c,16,'<III',*sizes);comp=compressed_table
        central.extend(rewrite_at(c,42,'<I',len(local)));local.extend(h);local.extend(comp)
    count=len(rows)+len(new_rows)
    end=rewrite_at(rewrite_at(end,8,'<HH',count,count),12,'<II',len(central),len(local))
    result=bytes(local+central+end)
    verify_archive(old,result)
    return result


def verify_archive(old,new):
    before,old_records,_=archive_records(old);after,new_records,_=archive_records(new)
    need(sha(old)==OLD and after.namelist()==before.namelist()+sorted((V26,V34,CERT)),'resource inventory')
    need([n for n in before.namelist() if before.read(n)!=after.read(n)]==[TABLE],'unowned resource change')
    for (a,h,comp,c),(b,h2,comp2,c2) in zip(old_records,new_records):
        if a.filename==TABLE:continue
        need(a.filename==b.filename and h==h2 and comp==comp2 and
             c[:42]+c[46:]==c2[:42]+c2[46:],'old resource encoded stream/metadata changed')
    need(sha(after.read(TABLE))==NEW_TABLE and sha(after.read(V26))==NEW_XML and
         after.read(V34)==after.read(DEFAULT)==before.read(DEFAULT) and
         after.read(CERT)==cert_bytes(),'qualified resource/CA/modern NSC bytes')


def expected_xml(old,new):
    """Check the decoded binary XML rather than a text-only source model."""
    def attr(name,typ,value):return {'name':name,'id':0,'data_type':typ,'data':value}
    def el(name,attrs=None,nodes=None):
        o={'node_type':'element','name':name,'line':0}
        if attrs:o['attributes']=attrs
        if nodes:o['nodes']=nodes
        return o
    node=el('domain-config',[attr('cleartextTrafficPermitted','BOOLEAN',False)], [
        el('domain',[attr('includeSubdomains','BOOLEAN',False)],[{'node_type':'text','line':0,'value':'blog.nicovideo.jp'}]),
        el('trust-anchors',nodes=[
            el('certificates',[attr('overridePins','BOOLEAN',False),attr('src','STRING','system')]),
            el('certificates',[attr('overridePins','BOOLEAN',False),attr('src','REFERENCE',0x7f0e0001)])])])
    want=json.loads(json.dumps(old));want['nodes'][0]['nodes'].append(node)
    need(want==new,'compiled XML changed other rules or did not contain exact-domain-only trust')


def generate(old,cache,work,run):
    need(sha(old)==OLD,'unreviewed parent resource member')
    work=Path(work)/'tls-resources';work.mkdir()
    with ZipFile(BytesIO(old)) as z:
        (work/'old.arsc').write_bytes(z.read(TABLE));(work/'old.xml').write_bytes(z.read(DEFAULT))
    jar=ensure_jar(cache);classes=work/'classes';classes.mkdir()
    run('java','-jar',Path(cache)/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',jar,
        '-d',classes,HERE/'ResourceTool.java')
    cp=os.pathsep.join((str(classes),str(jar)))
    args=[work/'old.arsc',work/'old.xml',work/'new.arsc',work/'new.xml']
    run('java','-Xmx256m','-cp',cp,'ResourceTool','make',*args)
    output=subprocess.check_output(['java','-Xmx384m','-cp',cp,'ResourceTool','verify',*map(str,args)],text=True,timeout=60)
    lines=output.splitlines();expected_xml(json.loads(next(x[4:] for x in lines if x.startswith('OLD '))),
                                          json.loads(next(x[4:] for x in lines if x.startswith('NEW '))))
    print(lines[-1],flush=True)
    # Use the exact same independently verified compressor already present in
    # the cumulative build. Avoid host zlib variation in the expected bytes.
    tool=work/'compressor';tool.mkdir()
    run(sys.executable,'-I','-B',COMPRESSOR/'prepare_compressor.py','--cache',Path(cache)/'compressor','--extract',tool)
    code=('import sys,runpy,pathlib;sys.path.insert(0,sys.argv[1]);'
          'm=runpy.run_path(sys.argv[2]);'
          'pathlib.Path(sys.argv[4]).write_bytes(m["deflate"](pathlib.Path(sys.argv[3]).read_bytes()))')
    started=time.monotonic()
    run(sys.executable,'-I','-B','-c',code,tool,COMPRESSOR/'repack_zopfli.py',args[2],work/'table.deflate')
    print(f'TLS ARSC compression {time.monotonic()-started:.3f}s',flush=True)
    result=new_archive_bytes(old,args[2].read_bytes(),args[3].read_bytes(),(work/'table.deflate').read_bytes())
    need(sha(result)==NEW,'reviewed resource archive output SHA mismatch: '+sha(result))
    return result


def apply(z,changes,cache,work,run):
    need(MEMBER not in changes,'another owner already changed TLS resources')
    return {MEMBER:generate(z.read(MEMBER),cache,work,run)}
