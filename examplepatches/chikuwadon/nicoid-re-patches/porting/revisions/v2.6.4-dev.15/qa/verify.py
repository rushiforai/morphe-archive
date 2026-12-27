#!/usr/bin/env python3
"""Exact-byte, class parity and DEX register-flow gate for the private candidate."""
import argparse, importlib.util, json, os, re, subprocess, tempfile, zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent
REPO=HERE.parents[3]
def load(p):
    spec=importlib.util.spec_from_file_location(p.stem,p);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
v14=load(HERE.parents[1]/'v2.6.4-dev.14/qa/verify.py')
q=load(HERE.parents[1]/'v2.6.4-dev.6/qa/verify.py');need=q.need
v9=load(HERE.parents[1]/'v2.6.4-dev.9/qa/verify.py')
reg=load(HERE.parent/'registry315.py');OWNER='L'+reg.OWNER+';';H='nicoid/helpers.mpe'
v14.BASE_MPP='8e9213f5b40a15ec24f7309e529d6acbc5f021f86692cec5d0f283b7ba7363aa'
v14.BASE_APK='e3ea898cb28da910900aea80d1f639e236f300d50ccdc49b932fbedcea27c1b0'
def manifest(a,b,need):
    old=b'\r\nVersion: 2.6.4-dev.14\r\n';need(a.count(old)==1 and a.replace(old,b'\r\nVersion: 2.6.4-dev.15\r\n')==b,'manifest version mutation')
v14.manifest=manifest
REPLACED={'Le/e/a/PlaybackRequest217;','Le/e/a/PatchVersion237;'}
def reviewed():
    d=json.loads((HERE/'reviewed.json').read_text());need(set(d)=={'mpp','apk','payloads','changed_entries','apk_scope','encoding'},'review schema')
    need(set(d['payloads'])=={H,'classes.dex'} and set(d['changed_entries'])=={H,'classes.dex',reg.OWNER+'.class'},'archive mutation scope')
    for key,types in [(H,REPLACED),('classes.dex',{OWNER})]:
        sc=d['payloads'][key];v9.scope(sc);need(not sc['added'] and set(sc['changed'])==types,'payload scope '+key)
    v9.scope(d['apk_scope']);need(not d['apk_scope']['added'] and set(d['apk_scope']['changed'])==REPLACED and not d['encoding'],'APK type scope')
    need(all(re.fullmatch('[a-f0-9]{64}',h) for h in [d['mpp'],d['apk'],*d['changed_entries'].values()]),'invalid hashes')
    need(d['mpp']==(HERE.parent/'candidate.sha256').read_text().split()[0],'MPP lock disagreement')
    return d
def pin_tools(cache):
    pins=json.loads((HERE.parents[1]/'v2.6.3-dev.4/inputs.json').read_text())
    names=sorted(k for k in pins if k.startswith('new/') or k=='deps/ecj.jar')
    for k in names:need(q.file_sha(cache/k)==pins[k]['sha256'],'tool digest '+k)
    return os.pathsep.join(str(cache/k) for k in names if k.startswith('new/'))
def register_gate(a,cp,cache):
    java=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx320m']
    with tempfile.TemporaryDirectory() as t:
        subprocess.run(java+['-jar',str(cache/'deps/ecj.jar'),'-17','-proc:none','-nowarn','-cp',cp,'-d',t,str(HERE/'PlaybackRegisterGate.java')],check=True)
        cmd=java+['-cp',t+os.pathsep+cp,'PlaybackRegisterGate']
        # Known broken dev.14 must fail at the same bytecode offset reported by ART.
        old=subprocess.run(cmd+[str(a.baseline)],capture_output=True,text=True)
        need(old.returncode!=0 and re.search(r'@0x189 v8=\(LongHi\).*FAIL',old.stdout) and old.stdout.count('FAIL')==1 and 'invalid DEX register state at 1 Watch guard(s)' in old.stderr,'negative fixture did not reproduce reported verifier failure')
        print('PASS: dev.14 negative register check reproduces ART offset 0x189 and LongHi')
        subprocess.run(cmd+[str(a.candidate)],check=True)
        if a.applied:subprocess.run(cmd+[str(a.applied[1])],check=True)
def registry_gate(a,cp,cache):
    with tempfile.TemporaryDirectory() as t:
        tmp=Path(t)
        with zipfile.ZipFile(a.baseline) as old,zipfile.ZipFile(a.candidate) as new:
            host=old.read(reg.OWNER+'.class');changed=new.read(reg.OWNER+'.class')
            need(host.count(reg.OLD.encode())==1 and changed.count(reg.NEW.encode())==1 and changed.replace(reg.NEW.encode(),reg.OLD.encode())==host,'JVM fingerprint-only mutation')
            for z,label in [(old,'old'),(new,'new')]:
                dex=tmp/(label+'.dex');dex.write_bytes(z.read('classes.dex'))
                subprocess.run(['java','-XX:-UsePerfData','-Xmx280m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','26','-j','1','--classes',OWNER,str(dex),'-o',str(tmp/label)],check=True)
        s=(tmp/'old'/(reg.OWNER+'.smali')).read_text();n=(tmp/'new'/(reg.OWNER+'.smali')).read_text()
        need(s.count('"'+reg.OLD+'"')==1 and n.count('"'+reg.NEW+'"')==1 and n.replace('"'+reg.NEW+'"','"'+reg.OLD+'"')==s,'Android fingerprint-only mutation')
    print('PASS: both executable cleanup guards identical except one exact fingerprint')
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path);p.add_argument('--cache',type=Path);p.add_argument('--applied',nargs=2,type=Path);a=p.parse_args();a.repo=REPO
    a.cache=(a.cache or a.baseline.parent).resolve();a.baseline=a.baseline.resolve();a.candidate=a.candidate.resolve()
    if a.applied:a.applied=[x.resolve() for x in a.applied]
    d=reviewed();cp=pin_tools(a.cache);v14.verify_archive(a,d,q)
    register_gate(a,cp,a.cache);registry_gate(a,cp,a.cache)
    for entry,scope in d['payloads'].items():
        mode=v14.PAYLOADS[entry];x=v14.canonical(a.baseline,mode,REPO,a.cache);y=v14.canonical(a.candidate,mode,REPO,a.cache);v14.same_scope(x,y,scope,need);print('PASS canonical',entry,len(x),len(y))
    if a.applied:
        v14.verify_apk(a,d,q)
        for path in a.applied:
            with zipfile.ZipFile(path) as z:need(len([n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)])==4,'expected four DEX')
    v9.negatives()
if __name__=='__main__':main()
