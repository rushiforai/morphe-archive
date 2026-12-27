from pathlib import Path
import sys,zipfile,re,subprocess,hashlib
sys.path.insert(0,sys.argv[3])
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
before,after=map(Path,sys.argv[1:3]);cache=Path(sys.argv[4]);w=Path('/tmp/tab-qa14/stage-delta');w.mkdir(exist_ok=True)
wanted={'e/e/a/VideoDetails','com/sauzask/nicoid/NicoidChromecastReceiverSelect'}
cmd=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx400m','-cp',str(cache/'new/*'),'com.android.tools.smali.baksmali.Main','d','-a','26','-j','1']
for label,p in [('old',before),('new',after)]:
 remaining=set(wanted)
 with zipfile.ZipFile(p) as z:
  for n in z.namelist():
   if not re.fullmatch(r'classes\d*\.dex',n):continue
   b=z.read(n);found={decode(c.name) for c in DexFile(b).classes}&remaining
   if not found:continue
   f=w/('temp-'+label+'-'+n);f.write_bytes(b)
   subprocess.run(cmd+['--classes',','.join('L'+t+';' for t in sorted(found)),str(f),'-o',str(w/label)],check=True)
   remaining-=found
 assert not remaining,remaining
for t in wanted:
 a=(w/'old'/(t+'.smali')).read_text();b=(w/'new'/(t+'.smali')).read_text()
 if t.endswith('VideoDetails'):
  old='\n.method static clearSessionDetails314()V\n';new='\n.method public static clearSessionDetails314()V\n'
  assert a.count(old)==1 and b.count(new)==1
  # Re-pooling can change const-string opcode width, not strings or control flow.
  normalize=lambda x:re.sub(r'(?m)^([ \t]+const-string)/jumbo(?= [vp]\d+, )',r'\1',x)
  assert normalize(a)==normalize(b.replace(new,old)),'VideoDetails extra drift'
  print('PASS actual Web login cache-clear method now public; all other code unchanged from stage4')
 else:
  pat=r'(?m)^\s*invoke-static(?:/range)? \{v0(?: \.\. v0)?\}, Le/e/a/LoadingMotion314;->nativeRole\(Landroid/view/View;\)V\n'
  assert not re.search(pat,a) and len(re.findall(pat,b))==1
  # Verify actual role call belongs to the status method, directly after the exact ID/ProgressBar cast, not overwritten onCreate.
  m=re.search(r'^\.method public a\(Ljava/lang/String;Ljava/lang/Boolean;\)V\n.*?^\.end method$',b,re.M|re.S);assert m and re.search(pat,m.group()) and 'const v2, 0x7f080160' in m.group()
  def norm(x):return '\n'.join(z.strip().replace('const-string/jumbo','const-string') for z in x.splitlines() if z.strip())
  # Remove the single verified new hook, compare all methods/fields with stable labels (label offsets may change within method).
  x=re.sub(pat,'',b)
  # No branch target change, canonicalize symbolic offsets only by sequential first occurrence.
  def labels(s):
   mapping={}
   return re.sub(r':(?:cond|goto|try_start|try_end|catch(?:all)?|pswitch|sswitch|array)_\w+',lambda m:mapping.setdefault(m[0],f':label{len(mapping)}'),s)
  assert labels(norm(a))==labels(norm(x)),'receiver extra drift'
  print('PASS actual Cast receiver app progress status method includes precisely nativeRole hook, other code unchanged')
