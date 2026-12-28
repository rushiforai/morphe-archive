import subprocess, pathlib, concurrent.futures, json, argparse
parser=argparse.ArgumentParser()
parser.add_argument("desktop",type=pathlib.Path)
parser.add_argument("apk",type=pathlib.Path)
parser.add_argument("output",type=pathlib.Path, help="Private output directory; contains patched APKs. Do not publish.")
a=parser.parse_args()
root=pathlib.Path(__file__).resolve().parents[1]
jar=a.desktop.resolve()
mpp=root/'build/StressFreeX-v1.0.2.mpp'
apk=a.apk.resolve()
output=a.output.resolve()
output.mkdir(exist_ok=True,parents=True)
names=['Hide own follower count','Hide own following count','Hide Follows you indicator']
def test(mask):
 d=output/str(mask); d.mkdir(exist_ok=True)
 args=['java','-Xmx2500m','-jar',str(jar),'patch','--unsigned','--exclusive','-p',str(mpp)]
 for i,n in enumerate(names):
  if mask & 1<<i:args.extend(['-e',n])
 args.extend(['-o',str(d/'out.apk'),'-r',str(d/'result.json'),'-t',str(d/'temp'),str(apk)])
 with (d/'log.txt').open('w') as f:r=subprocess.run(args,stdout=f,stderr=subprocess.STDOUT)
 out=d/'out.apk'
 print(mask,r.returncode,out.exists(),flush=True)
 if r.returncode or not out.exists():print((d/'log.txt').read_text()[-5000:],flush=True)
 return mask,r.returncode,out.exists()
with concurrent.futures.ThreadPoolExecutor(max_workers=2) as ex:
 results=list(ex.map(test,[7,1,2,4,5,3,6]))
print(results)
assert all(code==0 and exists for _,code,exists in results)
