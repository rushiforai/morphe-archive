#!/usr/bin/env python3
"""Offline dev.10 review gate. Hashes reflect independent review, not installer output.
No network, release, credentials, emulator, or personal data is used."""
import argparse, hashlib, importlib.util, io, json, re, zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
PREV = HERE.parents[1] / 'v2.6.4-dev.9/qa'
def load(path):
    s = importlib.util.spec_from_file_location(path.stem, path)
    m = importlib.util.module_from_spec(s); s.loader.exec_module(m); return m
v9 = load(PREV / 'verify.py')
q = v9.q
need = q.need
H, ROOT, M, REG, OWNER = v9.H, v9.ROOT, v9.M, v9.REG, v9.OWNER
BASE = '5010f35e7e1586908086b49f05f95a980c726b1c031bec5b110587ced78d7fc7'
REPLACED = {'Le/e/a/'+c+';' for c in ('MultiTabs227','SavedTabs227','VideoTabInlineController248','PatchVersion237','TabPager233','TabPager233$Drag','TabPager233$1','TabPreview309','TabPreview309$Entry')}
ADDED = {'Le/e/a/TabSwipe310;'}
BASE_APK = 'bcb55816ebfb5d5e28e7060cb2bf7b3f6771f337368bb73ec00ee275eb969acf'
def manifest(a, b):
    old = b'\r\nVersion: 2.6.4-dev.9\r\n'
    need(a.count(old)==1 and a.replace(old,b'\r\nVersion: 2.6.4-dev.10\r\n')==b, 'unexpected manifest')
def version_scope(d):
    need(set(d)=={'mpp','apk','root','registry','root_type','helper','helper_scope','apk_scope','encoding'}, 'review schema')
    need(all(re.fullmatch('[0-9a-f]{64}',d[n]) for n in ('mpp','apk','root','registry','root_type','helper')),'invalid digest')
    for k in ('helper_scope','apk_scope'):
        v9.scope(d[k])
        need(d[k]['changed'].keys()==REPLACED and d[k]['added'].keys()==ADDED, 'unexpected functional type')
    for k in ('added','changed'):
        need(d['helper_scope'][k].keys()==d['apk_scope'][k].keys(),'unapplied helper scope')
    need('Le/e/a/PatchVersion237;' in d['helper_scope']['changed'],'required version type')
    need(not d['encoding'],'no applied-Dex encoding exemptions were reviewed for this stage')
    for t,v in d['encoding'].items():
        need(t not in d['apk_scope']['changed'] and set(v)=={'old','new'} and all(re.fullmatch('[a-f0-9]{64}',h) for h in v.values()),'encoding allowance')
def compare(a,b,d):
    need(q.file_sha(a)==BASE and q.file_sha(b)==d['mpp'],'MPP SHA')
    n=0; different=set()
    with zipfile.ZipFile(a) as old, zipfile.ZipFile(b) as new:
        q.same_layout(old.namelist(),new.namelist()); need(len(old.namelist())==140 and old.comment==new.comment,'MPP layout')
        for name in old.namelist():
            x,y=old.read(name),new.read(name)
            if x!=y:different.add(name)
            if name==M:manifest(x,y)
            if name in (H,ROOT,REG):need(q.sha(y)==d[{H:'helper',ROOT:'root',REG:'registry'}[name]],'unexpected reviewed payload')
            if name.endswith(('.dex','.mpe')):
                magic=b'dex\n038\0' if name==ROOT else x[:8]
                xd,s=q.dex_stats(x,magic);yd,t=q.dex_stats(y,magic);n+=1
                if name==H:
                    need(len(xd)==6913 and yd==xd|d['helper_scope']['added'].keys() and not (xd & d['helper_scope']['added'].keys()) and d['helper_scope']['changed'].keys()<=xd and t['methods'] <= 65536-8192,'helper count/reserve')
                    print('helper classes/method refs:',s['classes'],t['classes'],s['methods'],t['methods'])
                if name==ROOT:need(xd==yd and OWNER in yd and len(yd)==31,'root DEX scope')
            if name.endswith('.zip'):
                need(x==y,'nested archive changed')
                with zipfile.ZipFile(io.BytesIO(y)) as z:
                    q.same_layout(z.namelist(),z.namelist());need(z.testzip() is None,'nested CRC')
                    for path in z.namelist():
                        if path.endswith(('.dex','.mpe')):
                            data=z.read(path);q.dex_stats(data,data[:8]);n+=1
    expected={M,H}|({ROOT,REG} if d['helper_scope']['added'] else set())
    need(different==expected and n==9,'MPP diff outside planned scope')
    print('PASS: MPP archive 140/140 entries; 9 DEX; dependencies/resources unchanged')
def applied(a,b,cache,d):
    need(q.file_sha(a)==BASE_APK and q.file_sha(b)==d['apk'],'applied APK SHA')
    non=0; refs=[]
    with zipfile.ZipFile(a) as old,zipfile.ZipFile(b) as new:
        q.same_layout(old.namelist(),new.namelist())
        for n in old.namelist():
            x,y=old.read(n),new.read(n)
            if re.fullmatch(r'classes(?:[2-9]|[1-9][0-9]+)?\.dex',n):
                _,s=q.dex_stats(x,b'dex\n035\0');_,t=q.dex_stats(y,b'dex\n035\0');refs.append((s['methods'],t['methods']))
            else:need(x==y,'non-DEX APK diff: '+n);non+=1
    need(non==2866 and len(refs)==4,'APK layout')
    x,y=q.canonical(a,b,cache,'apk');e=d['encoding']
    need(all(x[t]==p['old'] and y[t]==p['new'] for t,p in e.items()),'unreviewed alignment drift')
    v9.changed(x,y,21246,{'changed':d['apk_scope']['changed']|{t:p['new'] for t,p in e.items()},'added':d['apk_scope']['added']})
    print('PASS: non-DEX 2866 unchanged; APK canonical',len(x),len(y),'methods by DEX',refs)
def negatives():
    def reject(f):
        try:f()
        except ValueError:return
        raise AssertionError('expected rejection')
    a=b'\r\nVersion: 2.6.4-dev.9\r\n';b=a.replace(b'.9',b'.10')
    reject(lambda:manifest(a,b+b'x'))
    reject(lambda:manifest(a+a,b+b))
    v9.negatives()
    print('PASS: dev.10 manifest suffix and duplicate rejected')
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path)
    p.add_argument('--cache',type=Path)
    p.add_argument('--applied',nargs=2,type=Path,metavar=('BASE_APK','CANDIDATE_APK'))
    args=p.parse_args();d=json.loads((HERE/'reviewed.json').read_text())
    version_scope(d);compare(args.baseline,args.candidate,d);negatives()
    if args.cache:
        cache=args.cache.resolve()
        x,y=q.canonical(args.baseline,args.candidate,cache,'mpp');v9.changed(x,y,6913,d['helper_scope'])
        x,y=q.canonical(args.baseline,args.candidate,cache,'root')
        added=set(d['helper_scope']['added'])
        v9.changed(x,y,31,{'changed':{OWNER:d['root_type']} if added else {},'added':{}})
        if added:load(PREV/'root_review.py').review_root(args.baseline,args.candidate,cache,{'added':added},PREV)
        print('PASS: all MPP helpers and Manager patch roots reviewed')
    if args.applied:
        need(args.cache is not None,'--applied requires pinned --cache');applied(*args.applied,args.cache.resolve(),d)
if __name__=='__main__':main()
