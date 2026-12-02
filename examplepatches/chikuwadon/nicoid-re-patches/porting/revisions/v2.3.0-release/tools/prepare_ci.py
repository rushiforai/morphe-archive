#!/usr/bin/env python3
import argparse, hashlib, json, shutil, subprocess, tempfile
from pathlib import Path
from urllib.parse import urlsplit
p=argparse.ArgumentParser(); p.add_argument('workspace',type=Path);p.add_argument('--smali-only',action='store_true');p.add_argument('--android-jar',type=Path);a=p.parse_args()
for r in json.loads(Path(__file__).with_name('ci-inputs.json').read_text()):
    if a.smali_only and not r['path'].startswith('smali/'): continue
    dest=a.workspace/r['path'];dest.parent.mkdir(parents=True,exist_ok=True)
    if not dest.is_file():
        with tempfile.TemporaryDirectory(dir=dest.parent) as tmp:
            f=Path(tmp)/'input'
            if r['url'] is None:
                if not a.android_jar or not a.android_jar.is_file():raise SystemExit('Exact Android SDK 37.2 android.jar required')
                shutil.copyfile(a.android_jar,f)
            else:
                assert urlsplit(r['url']).scheme=='https'
                subprocess.run(['curl','--proto','=https','--proto-redir','=https','--fail','--silent','--show-error','--location','--retry','2','--max-time','300','-o',str(f),r['url']],check=True)
            if hashlib.sha256(f.read_bytes()).hexdigest()!=r['sha256']:raise SystemExit('Input digest mismatch: '+r['path'])
            f.replace(dest)
    if hashlib.sha256(dest.read_bytes()).hexdigest()!=r['sha256']:raise SystemExit('Input digest mismatch: '+r['path'])
    print('PASS',r['path'],flush=True)
