"""Apply only the reviewed dev.7 UI/route changes to the exact dev.6 MPP."""
import argparse,copy,hashlib,json,pathlib as P,subprocess,sys,tempfile,zipfile
HERE=P.Path(__file__).resolve().parent
BASE='ed2380daca25a5e2bafd15de7d39e25764bfdfafbe5753ab1ca950b1431d2e45'
HELPER='nicoid/helpers.mpe';MF='META-INF/MANIFEST.MF'
def must(ok,msg):
 if not ok:raise ValueError(msg)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def once(s,a,b):must(s.count(a)==1,'unexpected source anchor');return s.replace(a,b)
def main():
 p=argparse.ArgumentParser(description=__doc__)
 for n in ('base','tools','output'):p.add_argument(n,type=P.Path)
 p.add_argument('--lane',type=P.Path,default=HERE,help='Isolated review input; final replay uses this checked-in lane')
 a=p.parse_args();base,tools,out,lane=[v.resolve() for v in vars(a).values()]
 must(sha(base)==BASE,'wrong dev.6')
 pins=json.loads((HERE.parents[1]/'v2.6.3-dev.4/inputs.json').read_text())
 for k,x in pins.items():must(sha(tools/k)==x['sha256'],'tool SHA mismatch '+k)
 cp=':'.join(str(tools/k) for k in pins if k.startswith('new/'))
 def sm(w,*args):subprocess.run(['java','-XX:ActiveProcessorCount=2','-XX:+UseSerialGC','-Xmx450m','-cp',cp,'com.android.tools.smali.'+w+'.Main',*map(str,args)],check=True)
 with tempfile.TemporaryDirectory(dir=out.parent) as work,zipfile.ZipFile(base) as z:
  t=P.Path(work);helper=t/'helpers.dex';s=t/'smali';helper.write_bytes(z.read(HELPER))
  sm('baksmali','d','-a','28','-j','2',helper,'-o',s)
  files={q.relative_to(s):sha(q) for q in s.rglob('*.smali')}
  subprocess.run([sys.executable,str(lane/'apply.py'),str(s)],check=True)
  ver=s/'e/e/a/PatchVersion237.smali';ver.write_text(once(ver.read_text(),'"2.6.3-dev.6"','"2.6.3-dev.7"'))
  result={q.relative_to(s):sha(q) for q in s.rglob('*.smali')}
  must(files.keys()==result.keys(),'helper ABI inventory changed')
  changed={q.as_posix() for q in files if files[q]!=result[q]}
  must(changed=={f'e/e/a/{x}.smali' for x in ('UiDialogs','CreatorChildTabs268','SavedTabs227$Tab','MultiTabs227$Host','PlaylistGlassD4','PatchVersion237')},'unexpected changed helper '+str(changed))
  sm('smali','a','-a','28','-j','1',s,'-o',helper);b=helper.read_bytes()
  must(b[:8]==b'dex\n039\0' and int.from_bytes(b[88:92],'little')<=65536-8192,'helper DEX cap')
  m=lambda v:('Version: 2.6.3-dev.'+str(v)+'\r\n').encode()
  mods={HELPER:b,MF:once(z.read(MF),m(6),m(7))}
  with zipfile.ZipFile(out,'w') as w:
   for e in z.infolist():w.writestr(copy.copy(e),mods.get(e.filename,z.read(e)),compresslevel=9)
 print('UI dev.7',sha(out),'helper types unchanged; helper method IDs free',65536-int.from_bytes(b[88:92],'little'),flush=True)
if __name__=='__main__':main()
