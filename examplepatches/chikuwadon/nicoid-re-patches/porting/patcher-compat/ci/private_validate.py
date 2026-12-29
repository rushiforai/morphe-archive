"""Run current source/actual-regression and full Patcher matrix with safe I/O overlap.

Only official public dependency preparation overlaps the source build. The
Patcher JVM cannot consume the not-yet-verified private candidate; its marker
is created after the actual candidate regression. No private output leaves
this runner. Every failure propagates to the required aggregate.
"""
from pathlib import Path
import argparse
import os
import signal
import subprocess
import sys
import time
import current_build as current

HERE=Path(__file__).resolve().parent
ROOT=HERE.parents[2]
PY=[sys.executable,'-B']

def invoke(runner):
    contract,_,_=current.load(ROOT)
    version=contract['version'];pin=contract['sha256']
    candidate=ROOT/'patches/build/libs'/('patches-'+version+'.mpp')
    cache=runner/'patcher-candidate-inputs'
    marker=runner/'current-candidate.ready'
    receipt=runner/'verified-canonical-compat.sha256'
    log=runner/'patcher-canary.log'
    work=runner/'patcher-canary'
    current.need(runner.resolve()==runner and runner.is_dir() and
                 all(p.resolve()==p and not p.exists() for p in (candidate,marker,receipt,log,work)),
                 'private validation needs fresh runner-local outputs')
    base_env=os.environ.copy()
    # The ephemeral metadata credential is for the official read-only
    # compatibility resolver, not the build/test child processes.
    token=base_env.pop('NICOID_PATCHER_METADATA_TOKEN',None)
    java=Path(base_env['JAVA_HOME_21_X64']).resolve()
    current.need((java/'bin/java').is_file(),'missing verified JDK21 recipe tooling')
    recipe_env=dict(base_env,JAVA_HOME=str(java),PATH=str(java/'bin')+os.pathsep+base_env['PATH'])
    def timed(name,command,env):
        start=time.monotonic()
        subprocess.run(command,cwd=ROOT,env=env,check=True)
        print(f'{name} {time.monotonic()-start:.3f}s',flush=True)
    child=None
    private=contract['published_output_bytes'] is None
    start=time.monotonic()
    try:
        if private:
            host_env=dict(base_env)
            if token is not None:host_env['NICOID_PATCHER_METADATA_TOKEN']=token
            with log.open('xb') as stream:
                child=subprocess.Popen(PY+[str(HERE/'canary.py'),'--mode','full','--mpp',str(candidate),
                    '--sha256',pin,'--ready-file',str(marker),'--cache',str(runner/'patcher-hosts'),
                    '--work',str(work)],cwd=ROOT,env=host_env,stdout=stream,stderr=subprocess.STDOUT,
                    start_new_session=True)
        timed('CURRENT SOURCE AND OWNER VERIFICATION',PY+[str(HERE/'current_build.py'),'--build',str(cache)],recipe_env)
        timed('CURRENT GENERIC RUNTIME',PY+[str(ROOT/'porting/tests/current_runtime_regression.py'),
              '--mpp',str(candidate),'--cache',str(cache)],base_env)
        current.need(current.digest(candidate)==pin,'current candidate mutated during actual runtime regression')
        if private:
            # Atomic readiness marker after authoritative build+all actual
            # regressions, not the appearance of a partially written MPP.
            tmp=marker.with_suffix('.new')
            with tmp.open('x',encoding='ascii') as out:out.write(pin+'\n')
            os.replace(tmp,marker)
            current.need(child.wait(timeout=900)==0,'full verified Patcher-host matrix failed')
            current.need(current.digest(candidate)==pin,'candidate changed during full matrix')
            with receipt.open('x') as out:out.write(f'{pin}  {candidate.relative_to(ROOT)}\n')
            if summary:=base_env.get('GITHUB_STEP_SUMMARY'):
                with open(summary,'a') as out:
                    out.write(f'Private MPP {pin}: full verified Patcher loader+fixture gate passed; authorized stock apply is separately verified.\n')
        print(f'CURRENT LOCAL VALIDATION {time.monotonic()-start:.3f}s',flush=True)
    finally:
        if child is not None:
            if child.poll() is None:
                os.killpg(child.pid,signal.SIGTERM)
                try:child.wait(timeout=5)
                except subprocess.TimeoutExpired:
                    os.killpg(child.pid,signal.SIGKILL);child.wait()
            # No artifacts or private byte payloads; this is the existing
            # public official-tool and small synthetic fixture log.
            print(log.read_text(errors='replace'),end='',flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('runner',type=Path)
    invoke(p.parse_args().runner.absolute())
