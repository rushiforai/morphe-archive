#!/usr/bin/env python3
"""Private dev.7 differential gate; offline, no installation, signing or publication.
--cache adds canonical bytecode verification. --applied takes two stock-6.49
patch outputs from the same Patcher 2.9.1, not an APK rebuilt by this test."""
import argparse, importlib.util, json, re, zipfile
from pathlib import Path
from verify_resources import verify as verify_resources

HERE=Path(__file__).resolve().parent
spec=importlib.util.spec_from_file_location('qa6', HERE.parents[1]/'v2.6.4-dev.6/qa/verify.py')
q=importlib.util.module_from_spec(spec); spec.loader.exec_module(q)
need=q.need
BASE='357b93e19893b4297fed7555ef5da51c54df3fa20529d9808b597e4aaf63d9d3'
BASE_APK='7f4a908c018afef2fbebfbd5f316959f91d7a4377a3bd7e5d26ac5a1e1ec0aaf'
H='nicoid/helpers.mpe'; M='META-INF/MANIFEST.MF'; R='nicoid/resources.zip'
TYPES={'Le/e/a/PageGlass257;', 'Le/e/a/PatchVersion237;'}
def reviewed():
    d=json.loads((HERE/'reviewed.json').read_text())
    need(set(d)=={'mpp','apk','helper','helper_types','apk_types'} and all(set(d[k])==TYPES for k in ('helper_types','apk_types')), 'review lock schema')
    need(all(isinstance(v,str) and re.fullmatch('[a-f0-9]{64}',v) for v in [d['mpp'],d['apk'],d['helper'],*d['helper_types'].values(),*d['apk_types'].values()]),'invalid review lock')
    return d
def changed(a,b,count,expected):
    need(len(a)==count and a.keys()==b.keys(),'definition inventory')
    need({k:b[k] for k in b if a[k]!=b[k]}==expected,'unreviewed definition diff')
def version(a,b):
    o=b'\r\nVersion: 2.6.4-dev.6\r\n'
    need(a.count(o)==1 and b==a.replace(o,b'\r\nVersion: 2.6.4-dev.7\r\n'),'version manifest')
def compare(base,candidate,d):
    need(q.file_sha(base)==BASE and q.file_sha(candidate)==d['mpp'],'unreviewed MPP SHA')
    with zipfile.ZipFile(base) as a, zipfile.ZipFile(candidate) as b:
        q.same_layout(a.namelist(),b.namelist());need(len(a.infolist())==140 and a.comment==b.comment,'MPP inventory')
        modified=set(); count=0
        for n in a.namelist():
            x,y=a.read(n),b.read(n)
            if x!=y: modified.add(n)
            if n==M:version(x,y)
            if n.endswith(('.dex','.mpe')):
                magic=b'dex\n038\0' if n=='classes.dex' else x[:8]
                before,s=q.dex_stats(x,magic); after,t=q.dex_stats(y,magic)
                need(before==after and s==t,'DEX table inventory/capacity: '+n);count+=1
                if n==H:need(len(after)==6902 and TYPES<=after and q.sha(y)==d['helper'] and t['methods']<=65536-8192,'effective helper')
            if n=='nicoid/cast-sdk.zip':
                import io
                with zipfile.ZipFile(io.BytesIO(x)) as z:
                    for entry in z.namelist():
                        if entry.endswith(('.dex','.mpe')):
                            payload=z.read(entry);q.dex_stats(payload,payload[:8]);count+=1
        need(modified=={M,H,R} and count==9,'unreviewed outer change or DEX count')
    verify_resources(base,candidate)
    print('PASS 140 outer files, 9 DEX checksums and table counts, unchanged unrelated bytecode/resources/libraries')
def applied(a,b,cache,d):
    need(q.file_sha(a)==BASE_APK and q.file_sha(b)==d['apk'],'unreviewed applied APK')
    with zipfile.ZipFile(a) as za,zipfile.ZipFile(b) as zb:
        q.same_layout(za.namelist(),zb.namelist());counts=[]; untouched=0
        for n in za.namelist():
            x,y=za.read(n),zb.read(n)
            if re.fullmatch(r'classes(?:[2-9][0-9]*|1[0-9]+)?\.dex',n):
                _,s=q.dex_stats(x,b'dex\n035\0');_,t=q.dex_stats(y,b'dex\n035\0')
                need(s==t,'applied DEX table totals: '+n);counts.append(t['methods'])
            else:need(x==y,'applied payload change: '+n);untouched+=1
        need(len(counts)==4 and untouched==2866,'applied APK inventory')
    old,new=q.canonical(a,b,cache,'apk');changed(old,new,21235,d['apk_types'])
    print(f'PASS APK: {untouched} non-DEX payloads equal; 21,235 definitions, only blur/version changed; methods {counts}')
def negatives():
    def reject(fn):
        try:fn()
        except ValueError:return
        raise AssertionError('accepted invalid mutation')
    reject(lambda:q.same_layout(['a','b'],['b','a']))
    reject(lambda:q.same_layout(['a','b'],['a','a']))
    reject(lambda:version(b'\r\nVersion: 2.6.4-dev.6\r\n',b'\r\nVersion: 2.6.4-dev.7\r\nx'))
    reject(lambda:changed({'a':'old','b':'old'},{'a':'new','b':'changed'},2,{'a':'new'}))
    reject(lambda:changed({'a':'old'},{'a':'new','b':'x'},1,{'a':'new'}))
    reject(lambda:changed({'a':'old'},{'a':'new'},1,{'a':'wrong'}))
    print('PASS 6 negative scope/order/version checks')
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path)
    p.add_argument('--cache',type=Path)
    p.add_argument('--applied',nargs=2,type=Path,metavar=('DEV6_APK','DEV7_APK'))
    a=p.parse_args();d=reviewed();compare(a.baseline,a.candidate,d);negatives()
    if a.cache:
        cache=a.cache.resolve();old,new=q.canonical(a.baseline,a.candidate,cache,'mpp')
        changed(old,new,6902,d['helper_types']);print('PASS 6,902 canonical helper type hashes, changed 2')
    if a.applied:
        need(a.cache is not None,'applied requires pinned --cache');applied(*a.applied,cache,d)
if __name__=='__main__':main()
