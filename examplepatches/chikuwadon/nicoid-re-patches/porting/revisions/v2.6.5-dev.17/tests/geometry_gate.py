"""Compare actual normalized geometry to conservative dev17 acceptance thresholds.
This is path/clock sampling, not physical pixels, GPU or FPS.
"""
import csv,io,math,re,subprocess,sys
from pathlib import Path
HERE=Path(__file__).resolve().parent
compiled,ecj,glyph=map(Path,sys.argv[1:4])
proc=subprocess.run([sys.executable,'-B',str(HERE/'geometry_motion17.py'),str(compiled),str(ecj),str(glyph),str(HERE/'motion_menu.py'),'--strict'],text=True,capture_output=True,check=True)
raw=proc.stdout
if len(sys.argv)>4:
 out=Path(sys.argv[4]);out.write_text(raw);out.with_suffix('.stress.log').write_text(proc.stderr)
print(proc.stderr,end='')
reverse=re.findall(r'^REVERSE role=(\d+) cases=(\d+) maxJumpP95=([0-9.]+) at=',proc.stderr,re.M)
assert len(reverse)==9 and {int(r[0]) for r in reverse}=={2,4,15,16,17,18,19,20,22},reverse
assert all(int(c)==19 and float(j)<.001 for _,c,j in reverse),reverse
a=list(csv.DictReader(io.StringIO(raw)))
assert len(a)==55, len(a)
rows={(int(r['role']),int(r['event']),int(r['dir'])):r for r in a}
assert len(rows)==55
for r in a:
 for k in ('peak','activeMillis','jumpStart','jumpEnd','clipFraction'):assert math.isfinite(float(r[k])) and float(r[k])>=0,(r,k)
 assert float(r["strokeOverflow"])<.00001 and float(r['clipFraction'])==0 and float(r['jumpStart'])<.16 and float(r['jumpEnd'])<.16,r
 if int(r['event'])==0:assert 250<=int(r['duration'])<=310,r
# Distinct two-direction state feedback, p95 normalized deviation and visible time.
limits={2:(2.5,140),4:(3.2,120),15:(2.35,100),16:(1.8,210),17:(2.8,145),18:(1.85,100),19:(3.1,270),20:(2.45,100)}
for role,(peak,dwell) in limits.items():
 pair=[rows[(role,1,d)] for d in (1,-1)]
 minpeak=min(float(r['peak']) for r in pair);mindwell=min(float(r['activeMillis']) for r in pair)
 assert minpeak>=peak and mindwell>=dwell,(role,minpeak,mindwell)
 print('Motion role',role,'both directions p95 peak>=',round(minpeak,3),'1unit visible ms>=',round(mindwell,2))
assert float(rows[(5,0,1)]['peak'])>=.60
print('PASS actual old glyph shape + new bounded motion, 55 cases x 40 time points, no sampled stroke/centerline clipping, 171 exact reversal samples; not screen/frame-rate data.')
