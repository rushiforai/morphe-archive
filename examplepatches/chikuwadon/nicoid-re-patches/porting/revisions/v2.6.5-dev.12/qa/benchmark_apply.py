"""Isolated whole-patch host timing only. No device/ART/FPS claims and no network.
Uses one runtime, stock, cold JVM, heap settings and warm filesystem. Three alternating pairs.
"""
import argparse,hashlib,json,os,statistics,subprocess,tempfile,time
from pathlib import Path
d=Path(__file__).resolve().parent.parent
def sha(p):
 with p.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def main():
 ap=argparse.ArgumentParser(description=__doc__)
 for k in ('stock','base','candidate','jar','cache','work','report'):ap.add_argument('--'+k,type=Path,required=True)
 a=ap.parse_args();root=d.parents[2];hostpins=json.loads((root/'porting/patcher-compat/ci/hosts.json').read_text())
 assert sha(a.stock)=='17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce' and sha(a.base)=='010953182d70835ac669013870832b8ef6ed765f3456d806a398425686e0dae4' and sha(a.candidate)==json.loads((d/'candidate.json').read_text())['mpp'] and sha(a.jar)==hostpins['2.9.1'][1]
 a.work.mkdir(exist_ok=True,parents=True);rt=a.jar.resolve();stock=a.stock.resolve();ecj=a.cache.resolve()/'deps/ecj.jar';classes=a.work/'host';classes.mkdir(exist_ok=True)
 pins=json.loads((d.parent/'v2.6.3-dev.4/inputs.json').read_text());assert sha(ecj)==pins['deps/ecj.jar']['sha256']
 subprocess.run(['java','-jar',str(ecj),'-8','-proc:none','-nowarn','-cp',str(rt),'-d',str(classes),str(root/'porting/patcher-compat/fixture/Host.java')],check=True)
 data=[];env=dict(os.environ);env.pop('JAVA_TOOL_OPTIONS',None)
 for idx,mode in enumerate(('before','after','after','before','before','after')):
  mpp=a.base if mode=='before' else a.candidate
  with tempfile.TemporaryDirectory(dir=a.work) as t, (a.work/(str(idx)+'.log')).open('w') as out:
   tmp=Path(t);cmd=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=3','-XX:+UseSerialGC','-Xmx1200m','-cp',os.pathsep.join(map(str,(classes,rt))),'Host',str(mpp.resolve()),str(stock),str(tmp/'engine'),str(tmp/'out.apk'),'nicoid Re']
   start=time.monotonic();p=subprocess.Popen(cmd,stdout=out,stderr=subprocess.STDOUT,env=env);pid,status,u=os.wait4(p.pid,0);p.returncode=os.waitstatus_to_exitcode(status)
   if p.returncode: raise RuntimeError(f'patch run {idx} failed: see log')
   data.append(dict(mode=mode,wall_s=round(time.monotonic()-start,3),cpu_s=round(u.ru_utime+u.ru_stime,3),peak_rss_kib=u.ru_maxrss,apk=sha(tmp/'out.apk')))
  print(idx,data[-1],flush=True)
 for mode in ('before','after'):
  values=[v for v in data if v['mode']==mode];assert len({v['apk'] for v in values})==1
  print(mode,{m:statistics.median(v[m] for v in values) for m in ('wall_s','cpu_s','peak_rss_kib')})
 a.report.write_text(json.dumps(data,indent=2)+'\n')
if __name__=='__main__':main()
