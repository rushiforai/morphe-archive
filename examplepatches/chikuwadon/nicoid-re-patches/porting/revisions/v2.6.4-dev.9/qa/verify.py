#!/usr/bin/env python3
"""Offline, exact-byte and independent class-level review gate; never publishes.
The lock records manually reviewed definitions, independently of the assembler.
--cache compares every definition; --applied compares two identical stock input applications.
Without a tool cache, the reviewed byte lock and archive boundaries remain mandatory."""
import argparse,importlib.util,io,json,re,zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent
spec=importlib.util.spec_from_file_location('qa6',HERE.parents[1]/'v2.6.4-dev.6/qa/verify.py')
q=importlib.util.module_from_spec(spec);spec.loader.exec_module(q)
need=q.need
BASE='bd6338dec934ae885a9b3e2ccca6f0e5bfd13aaa1bfea5f87a95a80f76270282'
BASE_APK='0c98b07b21b09f655eff502bad24c55cbbb9e7efff48666a5f1587651471eb25'
H='nicoid/helpers.mpe';M='META-INF/MANIFEST.MF';S='nicoid/material-slider.mpe'
ROOT='classes.dex';REG='app/nicoid/patches/LegacyOkHttpPrune262.class';OWNER='Lapp/nicoid/patches/LegacyOkHttpPrune262;'
MREG='app/nicoid/patches/MaterialPilotExtension.class';MOWNER='Lapp/nicoid/patches/MaterialPilotExtension;'
def reviewed():
    d=json.loads((HERE/'reviewed.json').read_text())
    need(set(d)=={'mpp','apk','payloads','apk_scope','root','registries','root_types','applied_encoding'},'review lock schema')
    need(H in d['payloads'] and set(d['payloads'])<={H,S},'unexpected payload scope')
    dig=lambda x:isinstance(x,str) and re.fullmatch('[a-f0-9]{64}',x)
    for n,v in d['payloads'].items():
        need(set(v)=={'sha256','changed','added'},'payload review schema')
        need(dig(v['sha256']), 'invalid payload digest')
        scope(v)
        need(set(v['changed']) or set(v['added']),'empty payload change')
    need(all(dig(d[k]) for k in ('mpp','apk','root')), 'review lock digest')
    expected_reg={REG}|({MREG} if S in d['payloads'] else set())
    expected_types={OWNER}|({MOWNER} if S in d['payloads'] else set())
    need(set(d['registries'])==expected_reg and set(d['root_types'])==expected_types,'registry review scope')
    need(all(dig(v) for v in [*d['registries'].values(),*d['root_types'].values()]),'registry review digests')
    scope(d['apk_scope'])
    # Re-pooling may remove one unreachable alignment nop in this pre-existing
    # packed-switch method. Lock the exact two entire type hashes; no generic nop masking.
    enc=d['applied_encoding']
    need(set(enc)=={'Le/e/a/MyPageSite299;'} and enc.keys().isdisjoint(d['apk_scope']['changed']),'applied encoding scope')
    need(all(set(values)=={'old','new'} and all(dig(v) for v in values.values()) for values in enc.values()),'encoding review hash')
    need('Le/e/a/PatchVersion237;' in d['payloads'][H]['changed'],'required version adjustment')
    for key in ('changed','added'):
        types=set().union(*(v[key].keys() for v in d['payloads'].values()))
        need(set(d['apk_scope'][key])==types, 'applied scope differs from reviewed payloads')
    return d
def scope(v):
    need(all(isinstance(v[k],dict) and all(re.fullmatch(r'L[\w/$]+;',n) and re.fullmatch('[a-f0-9]{64}',h) for n,h in v[k].items()) for k in ('changed','added')),'invalid reviewed type')
    need(not set(v['changed']) & set(v['added']),'overlapping replacements and additions')
def changed(a,b,count,s):
    need(len(a)==count and b.keys()==a.keys()|s['added'].keys(),'definition inventory')
    need({k:b[k] for k in a if a[k]!=b[k]}==s['changed'],'unreviewed definition diff')
    need(all(b[k]==h for k,h in s['added'].items()),'unreviewed added definition')
def version(a,b):
    o=b'\r\nVersion: 2.6.4-dev.8\r\n'
    need(a.count(o)==1 and b==a.replace(o,b'\r\nVersion: 2.6.4-dev.9\r\n'),'version manifest')
def compare(base,candidate,d):
    need(q.file_sha(base)==BASE and q.file_sha(candidate)==d['mpp'],'unreviewed MPP SHA')
    with zipfile.ZipFile(base) as a,zipfile.ZipFile(candidate) as b:
        q.same_layout(a.namelist(),b.namelist());need(len(a.infolist())==140 and a.comment==b.comment,'MPP inventory')
        modified=set();count=0
        for n in a.namelist():
            x,y=a.read(n),b.read(n)
            if x!=y:modified.add(n)
            if n==M:version(x,y)
            if n in d['registries']:need(q.sha(y)==d['registries'][n],'desktop registry changed')
            if n.endswith(('.dex','.mpe')):
                magic=b'dex\n038\0' if n=='classes.dex' else x[:8]
                before,s=q.dex_stats(x,magic);after,t=q.dex_stats(y,magic);count+=1
                if n in d['payloads']:
                    v=d['payloads'][n]
                    need(q.sha(y)==v['sha256'], 'unreviewed payload')
                    need(set(v['changed'])<=before and not set(v['added'])&before and after==before|set(v['added']),'payload class inventory')
                    need(t['methods']<=65536-8192 if n==H else t['methods']<=65536,'payload method reserve')
                    print(n, 'class/method refs',s['classes'],t['classes'],s['methods'],t['methods'])
                elif n==ROOT:need(q.sha(y)==d['root'] and before==after and len(after)==31 and OWNER in after,'manager registry root scope')
                else:need(x==y,'unrelated DEX changed')
            elif n.endswith('.zip'):
                need(x==y,'resource/SDK ZIP changed')
                with zipfile.ZipFile(io.BytesIO(x)) as z:
                    q.same_layout(z.namelist(),z.namelist());need(z.testzip() is None,'nested ZIP')
                    for entry in z.namelist():
                        if entry.endswith(('.dex','.mpe')):
                            payload=z.read(entry);q.dex_stats(payload,payload[:8]);count+=1
        need(modified=={M,ROOT}|d['registries'].keys()|d['payloads'].keys() and count==9,'unreviewed outer change or DEX count')
    print('PASS 140 MPP entries, 9 DEX checksums/table bounds, all unchanged resources/libraries')
def applied(a,b,cache,d):
    need(q.file_sha(a)==BASE_APK and q.file_sha(b)==d['apk'],'unreviewed applied APK')
    with zipfile.ZipFile(a) as za,zipfile.ZipFile(b) as zb:
        q.same_layout(za.namelist(),zb.namelist());counts=[];untouched=0
        for n in za.namelist():
            x,y=za.read(n),zb.read(n)
            if re.fullmatch(r'classes(?:[2-9][0-9]*|1[0-9]+)?\.dex',n):
                _,s=q.dex_stats(x,b'dex\n035\0');_,t=q.dex_stats(y,b'dex\n035\0')
                counts.append((s['methods'],t['methods']))
            else:need(x==y,'applied payload change: '+n);untouched+=1
        need(len(counts)==4 and untouched==2866,'applied APK inventory')
    old,new=q.canonical(a,b,cache,'apk')
    enc=d['applied_encoding']
    need(all(old[n]==values['old'] and new[n]==values['new'] for n,values in enc.items()),'applied alignment drift')
    reviewed_scope={'changed':d['apk_scope']['changed']|{n:v['new'] for n,v in enc.items()},'added':d['apk_scope']['added']}
    changed(old,new,21240,reviewed_scope)
    print(f'PASS APK: {untouched} non-DEX payloads equal; {len(old)}->{len(new)} canonical definitions; methods {counts}')
def negatives():
    def reject(fn):
        try:fn()
        except ValueError:return
        raise AssertionError('accepted invalid mutation')
    reject(lambda:q.same_layout(['a','b'],['b','a']))
    reject(lambda:q.same_layout(['a','b'],['a','a']))
    reject(lambda:version(b'\r\nVersion: 2.6.4-dev.8\r\n',b'\r\nVersion: 2.6.4-dev.9\r\nx'))
    reject(lambda:changed({'a':'old','b':'old'},{'a':'new','b':'changed'},2,{'changed':{'a':'new'},'added':{}}))
    reject(lambda:changed({'a':'old'},{'a':'new','b':'x'},1,{'changed':{'a':'new'},'added':{}}))
    reject(lambda:changed({'a':'old'},{'a':'new'},1,{'changed':{'a':'wrong'},'added':{}}))
    print('PASS 6 negative scope/order/version checks')
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path)
    p.add_argument('--cache',type=Path)
    p.add_argument('--applied',nargs=2,type=Path,metavar=('DEV8_APK','DEV9_APK'))
    a=p.parse_args();d=reviewed();compare(a.baseline,a.candidate,d);negatives()
    if a.cache:
        cache=a.cache.resolve()
        for n,v in d['payloads'].items():
            old,new=q.canonical(a.baseline,a.candidate,cache,'mpp' if n==H else 'material')
            changed(old,new,6907 if n==H else 659,v)
            print('PASS canonical payload types:', n,len(old),len(new),len(v['changed']),len(v['added']))
        old,new=q.canonical(a.baseline,a.candidate,cache,'root')
        changed(old,new,31,{'changed':d['root_types'],'added':{}})
        from root_review import review_root
        review_root(a.baseline,a.candidate,cache,{'added':set().union(*(v['added'].keys() for v in d['payloads'].values()))},HERE)
        if S in d['payloads']:
            # Independent pre-existing exact-delta Material loader audit.
            loader_spec=importlib.util.spec_from_file_location('material_review',HERE.parents[1]/'v2.6.4-dev.6/qa/loader_review.py')
            material_review=importlib.util.module_from_spec(loader_spec);loader_spec.loader.exec_module(material_review)
            material_review.verify_loader(a.baseline,a.candidate,cache,HERE)
    if a.applied:
        need(a.cache is not None,'applied requires pinned --cache');applied(*a.applied,cache,d)
if __name__=='__main__':main()
