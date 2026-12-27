#!/usr/bin/env python3
"""Independent fast gate for the 2.6.4-dev.3 MPP. No network, original APK, or private material.
With --cache, also re-run a symbolic per-type comparison using the checked build's pinned tools.
"""
import argparse,hashlib,io,json,os,re,struct,subprocess,tempfile,zipfile,zlib
from pathlib import Path
H='nicoid/helpers.mpe';M='META-INF/MANIFEST.MF'
A='1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69'
B='800dc7b2afba1991e844eeb8de6a51fc27600a25a2e5aa954b0ffb9c24b7e2b1'
REVIEWED_HELPER='ab91def1d7c8ab2230b8b8cf7bd5421fc3043fa00f8e75ad50065871ec43c310'
ALLOWED={'Le/e/a/'+x+';' for x in ['CommentClock','CommentClock$State','CommentClockRules','PatchVersion237','SelectionSurface263']}
def need(v,why):
    if not v:raise ValueError(why)
def sha(b):return hashlib.sha256(b).hexdigest()
def same_layout(a,b):
    need(len(b)==len(set(b)) and a==b,'missing, reordered or duplicate ZIP member')
def u32(b,p):return struct.unpack_from('<I',b,p)[0]
def types(b,magic):
    need(len(b)>=112 and b[:8]==magic and u32(b,32)==len(b) and u32(b,40)==0x12345678,'DEX header/format')
    need(hashlib.sha1(b[32:]).digest()==b[12:32] and zlib.adler32(b[12:])==u32(b,8),'DEX checksum/signature')
    need(u32(b,64)<=65535 and u32(b,72)<=65535 and all(u32(b,p)<=65536 for p in (80,88)),'DEX reference capacity')
    out=set();strings,typs,classes=(u32(b,p) for p in (60,68,100))
    for i in range(u32(b,96)):
        ti=u32(b,classes+32*i);need(ti<u32(b,64),'bad type index');si=u32(b,typs+4*ti);need(si<u32(b,56),'bad name index')
        st=u32(b,strings+4*si)
        while b[st]&128:st+=1
        st+=1;end=b.index(0,st);out.add(b[st:end])
    need(len(out)==u32(b,96),'duplicate class');return out
def manifest(b):
    old=b'\r\nVersion: 2.6.3\r\n';need(b.count(old)==1,'baseline version field');return b.replace(old,b'\r\nVersion: 2.6.4-dev.3\r\n')
def member(n,a,b):
    if n==M:need(b==manifest(a),'version manifest only')
    elif n==H:need(sha(b)==REVIEWED_HELPER,'unreviewed helper semantic inventory')
    else:need(a==b,'unrelated change: '+n)
def compare(base,candidate):
    count=0
    def walk(za,zb,top=False):
        nonlocal count
        same_layout(za.namelist(),zb.namelist())
        for n in za.namelist():
            a,b=za.read(n),zb.read(n)
            if top:member(n,a,b)
            else:need(a==b,'changed nested member: '+n)
            if n.endswith(('.dex','.mpe')):
                magic=b'dex\n038\0' if top and n=='classes.dex' else a[:8]
                need(magic.startswith(b'dex\n') and types(a,magic)==types(b,magic),'class inventory')
                if n==H:need(u32(b,88)<=65536-8192,'helper method reserve')
                count+=1
            elif n.endswith('.zip'):
                with zipfile.ZipFile(io.BytesIO(a)) as ia,zipfile.ZipFile(io.BytesIO(b)) as ib:walk(ia,ib)
    with zipfile.ZipFile(base) as a,zipfile.ZipFile(candidate) as b:
        need(len(a.namelist())==140,'base root member count');walk(a,b,True)
    need(count==9,'DEX count');print('PASS: 140 ordered unique entries, 9 DEX inventories/checksums, root 038, frozen reviewed five-type helper, exact notice/resource/Cast members')
def negatives(path):
    with zipfile.ZipFile(path) as z:root=z.read('classes.dex'); mf=z.read(M);hp=z.read(H)
    def fail(fn):
        try:fn()
        except ValueError:return
        raise AssertionError('expected rejection')
    newer=root[:4]+b'039'+root[7:] # header version precedes both digest input ranges
    fail(lambda:types(newer,b'dex\n038\0'));fail(lambda:types(root[:-1],root[:8]))
    fail(lambda:types(root[:12]+bytes([root[12]^1])+root[13:],root[:8]))
    fail(lambda:types(root[:8]+bytes([root[8]^1])+root[9:],root[:8]))
    fail(lambda:same_layout(['a','b'],['a','a']));fail(lambda:same_layout(['a','b'],['a']))
    fail(lambda:member('META-INF/LICENSE',b'old',b'new'));fail(lambda:member(M,mf,manifest(mf)+b'x'))
    fail(lambda:member(H,hp,hp));print('PASS: 9 independent rejection probes (038/039, truncation, both DEX integrity fields, layout, license, manifest, helper)')
def full(base,candidate,cache):
    here=Path(__file__).resolve().parent
    locks=json.loads((here.parents[1]/'v2.6.3-dev.4/inputs.json').read_text())
    pins=[k for k in sorted(locks) if k.startswith('new/') or k=='deps/ecj.jar']
    for k in pins:need(sha((cache/k).read_bytes())==locks[k]['sha256'],'wrong cached tool: '+k)
    cp=os.pathsep.join(str(cache/k) for k in pins if k.startswith('new/'))
    with tempfile.TemporaryDirectory()as t:
        common=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-XX:+UseSerialGC','-Xmx384m']
        subprocess.run(common+['-jar',str(cache/'deps/ecj.jar'),'-17','-nowarn','-proc:none','-cp',cp,'-d',t,str(here/'DexParity.java')],check=True)
        def run(p):
            r=subprocess.run(common+['-cp',os.pathsep.join((t,cp)),'DexParity',str(p)],capture_output=True,text=True,check=True)
            return dict(l.split('\t') for l in r.stdout.splitlines())
        old,new=run(base),run(candidate)
        need(len(old)==6897 and old.keys()==new.keys(),'helper type set')
        need({k for k in old if old[k]!=new[k]}==ALLOWED,'helper method/field/annotation/debug symbolic drift')
        print('PASS: 6,897 symbolic class hashes, exactly five reviewed changes')
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path);p.add_argument('--cache',type=Path)
    a=p.parse_args();need(sha(a.baseline.read_bytes())==A and sha(a.candidate.read_bytes())==B,'unrecognized input/output bytes');compare(a.baseline,a.candidate);negatives(a.baseline)
    if a.cache:full(a.baseline,a.candidate,a.cache.resolve())
if __name__=='__main__':main()
