"""Integrate independently reviewed Material donor and obsolete stock Commons closure.
Only the exact dev.7 MPP is accepted; original stock app is not a build input.
"""
import argparse,copy,hashlib,json,struct,subprocess,sys,tempfile,zipfile,zlib
from pathlib import Path as P
from rebind_material import apply as rebind,Dex
HERE=P(__file__).resolve().parent
BASE='6c86b8dee0656030134743b9abd3438dca41f9ba844ba1d8182d087a3625743d'
HELP='nicoid/helpers.mpe';MAT='nicoid/material-slider.mpe';MF='META-INF/MANIFEST.MF'
ROOT='app/nicoid/patches/'
def sha(b):return hashlib.sha256(b).hexdigest()
def must(ok,why):
 if not ok:raise ValueError(why)
def once(s,a,b):must(s.count(a)==1,'unexpected source anchor');return s.replace(a,b)
def run(*a):subprocess.run([str(x) for x in a],check=True)
def files(d):return {p.relative_to(d).as_posix():sha(p.read_bytes()) for p in d.rglob('*.smali')}
def version_dex(b):
 # Same-length ASCII string-data replacement. No instruction, class definition,
 # offsets, allocation, code item or DEX ID table changes. Verify the real
 # string_ids order and new full checksum after editing.
 d=Dex(b);old="2.6.3-dev.7";new="2.6.3-dev.8"
 must(d.strings.count(old)==1 and new not in d.strings,'helper version string uniqueness')
 i=d.strings.index(old)
 must(0<i<len(d.strings)-1 and d.strings[i-1]<new<d.strings[i+1],'DEX string_ids order would change')
 off=d.u32(d.u32(60)+4*i);l,start=d.uleb(off)
 must(l==len(old)==len(new) and b[start:start+l+1]==old.encode()+b"\0",'version string-data format')
 out=bytearray(b);out[start:start+l]=new.encode();out[12:32]=hashlib.sha1(out[32:]).digest();struct.pack_into("<I",out,8,zlib.adler32(out[12:]))
 actual=Dex(bytes(out));expected=d.strings.copy();expected[i]=new
 must(actual.strings==expected and actual.classes==d.classes and len(out)==len(b),'helper DEX unexpected mutation')
 must(all(x==y for n,(x,y) in enumerate(zip(b,out)) if not (8<=n<32 or start<=n<start+l)),'helper mutation outside checksums/version')
 return bytes(out)
def build(base,tools,out,material,plan,notices):
 must(sha(base.read_bytes())==BASE,'wrong dev.7 base')
 pins=json.loads((HERE.parent/'v2.6.3-dev.4/inputs.json').read_text())
 for k,v in pins.items():must(sha((tools/k).read_bytes())==v['sha256'],'wrong fixed tool '+k)
 cp=':'.join(str(tools/k) for k in pins if k.startswith('new/'))
 out.parent.mkdir(exist_ok=True,parents=True)
 def sm(w,*a):run('java','-XX:ActiveProcessorCount=2','-XX:+UseSerialGC','-Xmx450m','-cp',cp,'com.android.tools.smali.'+w+'.Main',*a)
 with tempfile.TemporaryDirectory(dir=out.parent) as d,zipfile.ZipFile(base) as z:
  t=P(d);r=t/'root.dex';root=t/'root';jvm=t/'desktop';jvm.mkdir();payload=t/'payload'
  r.write_bytes(z.read('classes.dex'))
  sm('baksmali','d','-a','26','-j','2',r,'-o',root)
  orr=files(root);hb=version_dex(z.read(HELP))
  must(hb[:8]==b'dex\n039\0' and int.from_bytes(hb[88:92],'little')<=65536-8192,'helper envelope')
  rebind(base,material,root,tools,jvm,plan)
  run(sys.executable,HERE/'stock/apply.py',base,root,tools,jvm,payload)
  rr=files(root);allowed={ROOT+x+'.smali' for x in ('LegacyOkHttpPrune262','MaterialPilotExtension','NicoidModPatchKt','LegacyCommonsClosure8')}
  must(set(rr)==set(orr)|{ROOT+'LegacyCommonsClosure8.smali'},'unexpected root class inventory')
  must({n for n in rr if n not in orr or rr[n]!=orr[n]}==allowed,'unexpected root changed files')
  sm('smali','a','-a','26','-j','1',root,'-o',r);rb=r.read_bytes()
  must(rb[:8]==b'dex\n038\0','Manager DEX038')
  mf=once(z.read(MF),b'Version: 2.6.3-dev.7\r\n',b'Version: 2.6.3-dev.8\r\n')
  mods={HELP:hb,MAT:material.read_bytes(),'classes.dex':rb,MF:mf}
  for n in ('LegacyOkHttpPrune262','MaterialPilotExtension','NicoidModPatchKt','LegacyCommonsClosure8'):
   q=ROOT+n+'.class';mods[q]=(jvm/q).read_bytes()
  must(not any(p.is_file() for p in payload.rglob('*')),'unexpected stock app payload')
  extra={p.relative_to(notices).as_posix():p.read_bytes() for p in notices.rglob('*') if p.is_file()}
  intended=json.loads(plan.read_text()).get('notice_sha256',{})
  must({n:sha(b) for n,b in extra.items()}==intended,'exact reviewed notice manifest mismatch')
  must(all(n.startswith('META-INF/nicoid-material8/') and n not in z.namelist() and not n.endswith(('.class','.apk','.mpp','.dex','.jar','.aar')) for n in extra),'notice archive scope')
  mods.update(extra)
  with zipfile.ZipFile(out,'w') as w:
   for e in z.infolist():w.writestr(copy.copy(e),mods.pop(e.filename,z.read(e)),compresslevel=9)
   for n,b in sorted(mods.items()):
    e=zipfile.ZipInfo(n,(1980,1,1,0,0,0));e.compress_type=zipfile.ZIP_DEFLATED;w.writestr(e,b,compresslevel=9)
 print('Integrated dev.8',sha(out.read_bytes()),'helper free refs',65536-int.from_bytes(hb[88:92],'little'),flush=True)
if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__)
 for n in ('base','tools','output','material','plan','notices'):p.add_argument(n,type=P)
 build(*[x.resolve() for x in vars(p.parse_args()).values()])
