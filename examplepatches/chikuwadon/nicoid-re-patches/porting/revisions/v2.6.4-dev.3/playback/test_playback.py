"""Run the real projected clock DEX on the established stock/provider/decoder boundary.

python3 test_playback.py BASE_APK NEW_APK_OR_3CLASS_DEX TOOLS ENJARIFY OUT [--benchmark]
Requires sibling v2.6.3-dev.9 playback test sources, enjarify 1.0.0
(a06efe50551b0b413880f20feb8887bcf3e8878c) and deps/{api28,ecj}.jar.
"""
import argparse, hashlib, json, os, re, shutil, statistics, subprocess, sys
from pathlib import Path
HERE=Path(__file__).resolve().parent
def main():
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('baseline','candidate','tools','enjarify','out'):p.add_argument(name,type=Path)
    p.add_argument('--benchmark',action='store_true')
    p.add_argument('--reference-dir',type=Path,default=HERE.parents[1]/'v2.6.3-dev.9/playback')
    a=p.parse_args()
    out=a.out.resolve(); out.mkdir(exist_ok=True,parents=True)
    ref=a.reference_dir
    # Reuse the unchanged stock/provider projection and all 1,924 legacy checks.
    # Both sides are after dev.9; do not expect pre-dev.9 regressions on the baseline.
    script=(ref/'test_clock.py').read_text()
    mark="'e.e.a.ClockProbe',name]"
    if script.count(mark)!=1:raise ValueError('old QA runner contract changed')
    script=script.replace(mark,"'e.e.a.ClockProbe','new']")
    (out/'project_clock.py').write_text(script)
    shutil.copyfile(ref/'ClockProbe.java',out/'ClockProbe.java')
    subprocess.run([sys.executable,'-B',str(out/'project_clock.py'),a.baseline.resolve(),a.candidate.resolve(),
                    a.tools.resolve(),a.enjarify.resolve(),out],check=True)
    opts=['java','-ea','-Xverify:all','-Xms64m','-Xmx192m','-XX:+UseSerialGC','-XX:ActiveProcessorCount=1']
    def probe(side,arg):
        q=subprocess.check_output(opts+['-cp',str(out/side/'classes'),'e.e.a.ClockResume264',arg],text=True)
        print(side,q.strip(),flush=True);return q
    digests=lambda p:hashlib.file_digest(p.open('rb'),'sha256').hexdigest()
    report={'scope':'projected DEX on JVM; not Android/device/FPS or whole-player speed','base_sha256':digests(a.baseline),'candidate_sha256':digests(a.candidate),'regression':{}}
    for side in ('old','new'):
        cls=out/side/'classes'
        subprocess.run(['java','-jar',a.tools/'deps/ecj.jar','-nowarn','-proc:none','-1.8','-cp',str(cls)+':'+str(a.tools/'deps/api28.jar'),'-d',cls,HERE/'ClockResume264.java'],check=True)
        res=re.search(r'checks=(\d+) staleResume=(\d+)',probe(side,side))
        if not res or int(res[1])!=2404 or int(res[2])!=(400 if side=='old' else 0):raise AssertionError(res)
        report['regression'][side]={'checks':int(res[1]),'stale_resume_frames':int(res[2])}
    if a.benchmark:
        metrics={k:{'old':[],'new':[]} for k in ('wall_ns','thread_cpu_ns','thread_allocated_bytes')}; digests=set()
        for i in range(8):
            for side in (('old','new') if i%2==0 else ('new','old')):
                m=re.search(r'nsPerCapture=([.\d]+) cpuNsPerCapture=([.\d]+) bytesPerCapture=([.\d]+) digest=(-?\d+)',probe(side,'bench'))
                for j,metric in enumerate(metrics):metrics[metric][side].append(float(m[j+1]))
                digests.add(m[4])
        if len(digests)!=1:raise AssertionError(digests)
        report['bench']={'per_capture':metrics,'median':{k:{s:statistics.median(xs) for s,xs in trials.items()} for k,trials in metrics.items()},'digest':sorted(digests),'sample_unit':'one warmed JVM process, 1,000,000 calls; 300,000 warm-up; alternating AB/BA'}
    print(json.dumps(report,indent=2))
    (out/'clock-results.json').write_text(json.dumps(report,indent=2)+'\n')
if __name__=='__main__':main()
