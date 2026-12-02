#!/usr/bin/env python3
import hashlib,struct,zipfile,zlib,re,argparse,json
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('apk',type=Path);p.add_argument('mpp',type=Path);p.add_argument('source',type=Path);p.add_argument('added',type=Path);p.add_argument('--output-apk',type=Path);a=p.parse_args()
sha=lambda b:hashlib.sha256(b).hexdigest()
nh=lambda names:sha(''.join(x+'\n' for x in sorted(names)).encode())
assert sha(a.apk.read_bytes())=='17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce'
assert sha(a.mpp.read_bytes()) in {'a67fdd065cd55738bb9a411902e4d5c0f8edc4f02ca6c35eb71cba812ad86bf3','fff6d1e2babdd3d1fd8a962d73715ebbd9be4ef8aa8535d409f1cc6fc61c6a58','d492026849ca6b077f1bc319cb80913811043c3b34f6167a332c794c5943376f'}
raw=a.source.read_bytes();assert hashlib.sha1(b'blob '+str(len(raw)).encode()+b'\0'+raw).hexdigest()=='f1ebe6ab33cb63a31b5ad1b0b4df448cad0b3c20'
s=raw.decode();added=set(a.added.read_text().splitlines());retired=set(json.loads((Path(__file__).parent/'retired.json').read_text()));assert len(added)==28 and len(retired)==19

def dex(b,label):
 u=lambda o:struct.unpack_from('<I',b,o)[0]
 assert b[:4]==b'dex\n' and u(32)==len(b) and zlib.adler32(b[12:])==u(8),label
 if label=='stock':
  assert sha(b)=='0424f25b75e2857b7db7318aa268da57c85454a42ecbe67f113743d117af6cff'
  print('Stock DEX SHA-1 header matches:',hashlib.sha1(b[32:]).digest()==b[12:32], '(original locked SHA256 matches; not altered)')
 else: assert hashlib.sha1(b[32:]).digest()==b[12:32],label
 ns,so,nt,to=u(56),u(60),u(64),u(68)
 def string(i):
  o=u(so+4*i)
  while b[o]&128:o+=1
  o+=1
  return b[o:b.index(0,o)].decode('utf-8',errors='surrogateescape')
 types=[string(u(to+4*i)) for i in range(nt)]
 nc,co=u(96),u(100); classes={types[u(co+32*i)] for i in range(nc)};assert len(classes)==nc
 print(label,'classes',nc,'sha256',sha(b));return classes,types
with zipfile.ZipFile(a.apk) as z,zipfile.ZipFile(a.mpp) as m:
 assert z.testzip() is None and m.testzip() is None
 for line in m.read('nicoid/input-hashes.txt').decode().splitlines():
  h,n=line.split();assert sha(z.read(n))==h,n
 stock,_=dex(z.read('classes.dex'),'stock');helper,types=dex(m.read('nicoid/helpers.mpe'),'helper');delta,_=dex(m.read('nicoid/method-delta.dex'),'native delta');dex(m.read('classes.dex'),'patch implementation DEX')
 assert not stock&helper,stock&helper
 assert delta<=stock,delta-stock
 assert added<=helper and not added&stock
 print('PASS no helper/stock collision, all native delta owners exist in stock, all 28 additions are helper-only')
 names=stock|helper; assert len(names)==16923 and not names&retired
 def guard(n,count,h):
  assert len(n)==count+28-19 and added<=n and not n&retired and nh((n-added)|retired)==h,(len(n),nh((n-added)|retired))
  print('PASS inventory',count,'+28-19 =',len(n),h)
 guard(names,16914,'cf64dc9dd7c8905151b5848afa06b1310c3d3096ae4ea4170974a07b63b72928')
 def arr(key):
  match=re.search(r'\b'+key+r'\s*=\s*(\{.*?\}|"[^"]*")\s*;',s,re.S);assert match,key
  return set(' '.join(re.findall(r'"([^"]*)"',match[1])).split())
 removed=set()
 def stage(t,count,h=None):
  global names,removed
  assert t<=names and not t&added and not t&removed
  if h:assert nh(t)==h,(count,nh(t))
  assert len(t)==count,(count,len(t));names-=t;removed|=t;print('PASS deletion set',count,'remaining',len(names))
 stage({n for n in names if n.startswith('Lokhttp3/')},264,'bbf3d4692e624a89e46f1f168bfce3da029d0699ed17f0bba2bb71f13a68bd92')
 stage({n for n in names if n.startswith('Li/')},38,'0d492122879532123c17e8f6708a5e834cb4403193385efdb607376607fa8aa2')
 guard(names,16612,'e768fe480512e492a3743270a73e09f5e83d39a96024f566da14c5b708234f5b')
 stage(arr('AD_TARGETS'),608);guard(names,16004,'08d9db9858a43a4d192e0315f401f1fd0ec0caf3cb35c5236cdfb8d6dd85084d')
 stage(arr('GOOGLE91_TARGETS'),3458,'fa3e97f90398af9cd2c0a066be12cfac3301c5e6dd674285e9f7315d030d70a9')
 assert nh((names-added)|retired)=='f4ddb33f03c23388121e06c5e198fc0c7afc048bc51a42ccfa53d6a9c33b7350'
 stage(arr('AX93_TARGETS'),56,'56dcfd8678e003572c674be0078c3d3ce4a605dea84d6bf65601e7b1a584f736');guard(names,12490,'8cb28fb61fb2889f0c62d6bcae38f776c192e7dda2f1cbb2f4d7f64d57212983')
 stage(arr('EXTRA94_TARGETS'),682,'40a4e012e27222855dac5364f97728fcf9cc2711112a2490a32d64c723bf224a');guard(names,11808,'2c07f2a2a8510ade00db3c1c5b8cf224331c110ea55973f40bc36f8ec8958b28')
 stage(arr('EXTRA95_TARGETS'),312,'d165676aa8ea48dc09862230eded880d7056a8097f5cb321e2fa8be13d629146');guard(names,11496,'872648bf724fe1ebce0bf543ebf1841328ae7780def72ed8be2ae95ee2baaa14')
 stage({n for n in names if n.startswith(('Lnicoid/network238/androidx/annotation/','Lorg/apache/commons/lang3/reflect/'))},82,'3cc08048081ec2d4b05e283d9df876742e54fb3e756c61c45319658c54c34b9a');guard(names,11414,'c742b7dcfcf77adc9ebb807dd810cdab8bf2533e88369879e20caf539646cba9')
 assert len(removed)==5500
 # A full helper type table is a stronger conservative screen than checking just changed classes.
 # Types defined by removed helper classes themselves may occur; do not claim reference reachability.
 print('helper type table mentions removed types (including their own definitions):',len(set(types)&removed))
 print('PASS 5500 exact target classes, 28 additions retained. Static inventory only, not runtime reference/DEX output verification.')

if a.output_apk:
 with zipfile.ZipFile(a.output_apk) as z:
  assert z.testzip() is None
  actual=set();actual_types=set()
  for n in z.namelist():
   if re.fullmatch(r'classes(?:[0-9]+)?\.dex',n):
    c,t=dex(z.read(n),n);assert not actual&c;actual|=c;actual_types.update(t)
  assert actual==names,(len(actual),len(actual-names),len(names-actual))
  assert not actual_types&(removed|retired),actual_types&(removed|retired)
  print('PASS actual output class set exact:',len(actual),'all additions retained, no removed type IDs')
  print('Output APK SHA256:',sha(a.output_apk.read_bytes()))
