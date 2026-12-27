#!/usr/bin/env python3
"""Independent dev14 gate for the exact fixed-input MPP and stock-applied APK.
Review lock is created separately, from explicit reviewed scopes; gate is fail-closed.
Command line paths keep device files outside repository. No network/publication."""
import argparse, hashlib, importlib.util, io, json, os, re, subprocess, tempfile, zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent
PAYLOADS={'nicoid/helpers.mpe':'mpp','nicoid/method-delta.dex':'method','nicoid/material-slider.mpe':'material','classes.dex':'root','nicoid/helpers-media3.mpe':'media','nicoid/cast-sdk.zip!sdk-3.dex':'cast-sdk3','nicoid/cast-sdk.zip!entrypoints.dex':'cast-entry'}
BASE_MPP='b38febaa9dec333c40d988fc9caacbcc33336f86f0112c3673d94d762cda5782'
BASE_APK='c26e400cbb838b22e689a639d5f14ae81a087d38dbb42cbcb2430a31983c134b'
M='META-INF/MANIFEST.MF'
def load(p):
 s=importlib.util.spec_from_file_location(p.stem,p);m=importlib.util.module_from_spec(s);s.loader.exec_module(m);return m
def same_scope(old,new,scope,need):
 need(not old.keys()-new.keys(),'removed definition')
 need({'changed':{k:new[k] for k in old if new[k]!=old[k]},'added':{k:new[k] for k in new.keys()-old.keys()}}==scope,'unreviewed class scope or digest')
def canonical(asset,mode,repo,cache,save=None):
 if mode in ('cast-sdk3','cast-entry'):
  with tempfile.TemporaryDirectory() as t,zipfile.ZipFile(asset) as outer:
   with zipfile.ZipFile(io.BytesIO(outer.read('nicoid/cast-sdk.zip'))) as nested:
    dex=nested.read('sdk-3.dex' if mode=='cast-sdk3' else 'entrypoints.dex')
   fake=Path(t)/'nested.dex.zip'
   with zipfile.ZipFile(fake,'w') as z:z.writestr('nicoid/helpers.mpe',dex)
   return canonical(fake,'mpp',repo,cache,save)
 source=(repo/'porting/revisions/v2.6.4-dev.6/qa/DexParity.java').read_text()
 old='Set.of("mpp", "material", "root", "apk")';new='Set.of("mpp", "material", "method", "media", "root", "apk")'
 assert source.count(old)==1
 source=source.replace(old,new)
 old='args[1].equals("material") ? "nicoid/material-slider.mpe" : "nicoid/helpers.mpe"'
 new='args[1].equals("material") ? "nicoid/material-slider.mpe" : args[1].equals("method") ? "nicoid/method-delta.dex" : args[1].equals("media") ? "nicoid/helpers-media3.mpe" : "nicoid/helpers.mpe"'
 assert source.count(old)==1
 source=source.replace(old,new)
 with tempfile.TemporaryDirectory() as t:
  work=Path(t);(work/'DexParity.java').write_text(source)
  vm=['java','-XX:ActiveProcessorCount=1','-XX:-UsePerfData','-XX:+UseSerialGC','-Xmx512m'];cp=os.pathsep.join(str(p) for p in sorted((cache/'new').glob('*.jar')))
  subprocess.run(vm+['-jar',str(cache/'deps/ecj.jar'),'-17','-proc:none','-nowarn','-cp',cp,'-d',t,str(work/'DexParity.java')],check=True)
  ans=subprocess.run(vm+['-cp',t+os.pathsep+cp,'DexParity',str(asset),mode],stdout=subprocess.PIPE,stderr=subprocess.PIPE,check=True,text=True)
  if save:Path(save).write_text(ans.stdout)
  print(ans.stderr.strip())
  return dict(row.split('\t') for row in ans.stdout.splitlines())
def qhash(q,b):return q.sha(b)
def manifest(a,b,need):
 old=b'\r\nVersion: 2.6.4-dev.13\r\n'
 need(a.count(old)==1 and a.replace(old,b'\r\nVersion: 2.6.4-dev.14\r\n')==b,'manifest mutation')
def verify_archive(args,d,q):
 need=q.need
 need(q.file_sha(args.baseline)==BASE_MPP and q.file_sha(args.candidate)==d['mpp'],'unreviewed MPP hash')
 with zipfile.ZipFile(args.baseline) as old,zipfile.ZipFile(args.candidate) as new:
  q.same_layout(old.namelist(),new.namelist());need(len(old.namelist())==140 and old.comment==new.comment and new.testzip() is None,'MPP layout')
  modified=set();count=0
  for name in old.namelist():
   a,b=old.read(name),new.read(name)
   if a!=b:modified.add(name)
   if name==M:manifest(a,b,need)
   if name in d['changed_entries']:need(q.sha(b)==d['changed_entries'][name],'reviewed entry digest '+name)
   if name.endswith(('.dex','.mpe')):
    magic=b'dex\n038\0' if name=='classes.dex' else a[:8];x,s=q.dex_stats(a,magic);y,t=q.dex_stats(b,magic);count+=1
    if name in d['payloads']:
     scope=d['payloads'][name]
     need(not scope['added'].keys()&x and y==x|scope['added'].keys() and scope['changed'].keys()<=x,'payload type inventory '+name)
     if name=='nicoid/helpers.mpe':need(t['methods']<=65536-8192,'helper reserve')
     print(name,'type counts',s['classes'],t['classes'],'method refs',s['methods'],t['methods'])
    else:need(x==y and a==b,'unexpected DEX mutation')
   elif name.endswith('.zip'):
    with zipfile.ZipFile(io.BytesIO(a)) as oz,zipfile.ZipFile(io.BytesIO(b)) as z:
     q.same_layout(oz.namelist(),z.namelist());need(z.testzip() is None,'nested CRC')
     edits=set()
     for path in z.namelist():
      x,y=oz.read(path),z.read(path)
      if x!=y:edits.add(path)
      if path.endswith(('.dex','.mpe')):
       xd,st=q.dex_stats(x,x[:8]);yd,nt=q.dex_stats(y,x[:8]);count+=1
       key=name+'!'+path
       if key in d['payloads']:
        scope=d['payloads'][key];need(not scope['added'].keys()&xd and yd==xd|scope['added'].keys() and scope['changed'].keys()<=xd,'nested DEX scope '+path)
        need(q.sha(y)==d['changed_entries'][key],'nested DEX lock')
        print(key,'types',st['classes'],nt['classes'],'refs',st['methods'],nt['methods'])
       else:need(x==y and xd==yd,'unrelated nested DEX change')
      else:need(x==y,'unrelated nested member change')
     expect={p.split('!',1)[1] for p in d['payloads'] if p.startswith(name+'!')}
     need(edits==expect and (not edits or name=='nicoid/cast-sdk.zip'),'unexpected nested member changes')
     if not edits:need(a==b,'unexpected nested archive rewrite')
  need(count==9 and modified=={n for n in d['changed_entries'] if '!' not in n}|{M},'out-of-scope archive changes')
 print('PASS MPP: all 140 entries/9 DEX; locked changed entries and unchanged nested payloads')
def verify_apk(args,d,q):
 need=q.need;oldpath,newpath=args.applied
 need(q.file_sha(oldpath)==BASE_APK and q.file_sha(newpath)==d['apk'],'applied APK hash')
 with zipfile.ZipFile(oldpath) as old,zipfile.ZipFile(newpath) as new:
  # Partitioning may add DEX entries. Preserve all prior non-DEX order/bytes.
  def assets(z):return [n for n in z.namelist() if not re.fullmatch(r'classes\d*\.dex',n)]
  q.same_layout(assets(old),assets(new));need(len(assets(old))==2866 and new.testzip() is None,'APK inactive payload layout')
  need(all(old.read(n)==new.read(n) for n in assets(old)),'non-DEX resource change')
  for z in (old,new):
   types=set();ns=[];count=0
   for n in z.namelist():
    if re.fullmatch(r'classes\d*\.dex',n):
     x,s=q.dex_stats(z.read(n),b'dex\n035\0');need(not types&x,'duplicate cross-DEX type');types|=x;ns.append(n)
     print(n,'classes',s['classes'],'refs',s['methods'],'method headroom',65536-s['methods'])
   need(len(ns)==len(set(ns)) and set(ns)=={f'classes{i if i>1 else ""}.dex' for i in range(1,len(ns)+1)},'incomplete DEX sequence')
 old,new=canonical(oldpath,'apk',args.repo,args.cache),canonical(newpath,'apk',args.repo,args.cache)
 scope=d['apk_scope'];encoded=d['encoding']
 need(old.keys()>=encoded.keys() and all(old[n]==v['old'] and new[n]==v['new'] for n,v in encoded.items()),'reviewed encoding mutation')
 same_scope(old,new,{'changed':scope['changed']|{n:v['new'] for n,v in encoded.items()},'added':scope['added']},need)
 print('PASS stock APK all',len(old),'->',len(new),'definitions and 2866 resources')
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path);p.add_argument('--repo',type=Path,default=HERE.parents[3] if len(HERE.parents)>3 else None);p.add_argument('--cache',type=Path);p.add_argument('--lock',type=Path,default=HERE/'reviewed.json');p.add_argument('--applied',nargs=2,type=Path)
 a=p.parse_args();q=load(a.repo/'porting/revisions/v2.6.4-dev.6/qa/verify.py');v9=load(a.repo/'porting/revisions/v2.6.4-dev.9/qa/verify.py')
 d=json.loads(a.lock.read_text());q.need(set(d)=={'mpp','apk','payloads','changed_entries','apk_scope','encoding'},'review lock schema')
 approved=json.loads((HERE/'approved.json').read_text())
 q.need(set(d['payloads'])==set(approved['payloads']) and {n for n in d['changed_entries'] if '!' not in n}==set(approved['outer']),'unexpected payload/outer scope')
 for p0, sc in d['payloads'].items():
  q.need(all(set(sc[k])==set(approved['payloads'][p0][k]) for k in ('changed','added')),'unexpected approved types '+p0)
 q.need(all(set(d['apk_scope'][k])==set(approved['apk_scope'][k]) for k in ('changed','added')) and d['encoding']==approved.get('encoding',{}),'unexpected applied scope')
 q.need(all(re.fullmatch('[a-f0-9]{64}',h) for h in [d['mpp'],d['apk'],*d['changed_entries'].values()]),'invalid lock hash')
 q.need(set(d['payloads'])<=PAYLOADS.keys() and set(d['payloads'])<=d['changed_entries'].keys(),'unexpected payload gate')
 for scope in list(d['payloads'].values())+[d['apk_scope']]:v9.scope(scope)
 verify_archive(a,d,q)
 if a.cache:
  for name,scope in d['payloads'].items():
   old=canonical(a.baseline,PAYLOADS[name],a.repo,a.cache);new=canonical(a.candidate,PAYLOADS[name],a.repo,a.cache)
   same_scope(old,new,scope,q.need);print('PASS canonical',name,len(old),len(new),len(scope['changed']),len(scope['added']))
  prev=a.repo/'porting/revisions/v2.6.4-dev.9/qa'
  registry=load(HERE/'root_review14.py')
  registry.review_root(a.baseline,a.candidate,a.cache,{'added':set(d['payloads']['nicoid/helpers.mpe']['added'])},prev,approved['root_fingerprints'])
  mat=a.repo/'porting/revisions/v2.6.4-dev.6/qa'
  load(mat/'loader_review.py').verify_loader(a.baseline,a.candidate,a.cache,mat)
 if a.applied:
  q.need(a.cache is not None,'--applied requires pinned --cache');verify_apk(a,d,q)
 v9.negatives()
 def reject(f):
  try:f()
  except ValueError:return
  raise AssertionError('expected rejection')
 old=b'\r\nVersion: 2.6.4-dev.13\r\n';new=old.replace(b'.13',b'.14')
 reject(lambda:manifest(old+old,new+new,q.need))
 reject(lambda:manifest(old,new+b'x',q.need))
 print('PASS dev14 manifest mutation negatives')
if __name__=='__main__':main()
