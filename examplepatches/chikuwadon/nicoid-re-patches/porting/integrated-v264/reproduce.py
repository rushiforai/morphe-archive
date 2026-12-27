#!/usr/bin/env python3
"""One-shot reviewed source overlays from the official 2.6.3 to private dev.19."""
from concurrent.futures import ThreadPoolExecutor
from copy import copy
import argparse
import hashlib
import importlib.util
import io
import json
import os
import re
from pathlib import Path
import subprocess
import sys
import tempfile
import time
from zipfile import ZipFile
from scope import reviewed_types

HERE = Path(__file__).resolve().parent
REV = HERE.parent / 'revisions'
BASE = '1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69'
V = '2.6.4-dev.19'
H = 'nicoid/helpers.mpe'
M = 'nicoid/material-slider.mpe'
CAST = 'nicoid/cast-sdk.zip'
OWNER = 'app/nicoid/patches/LegacyOkHttpPrune262.class'
MATOWNER = 'app/nicoid/patches/MaterialPilotExtension.class'
MANIFEST = 'META-INF/MANIFEST.MF'


def load(path, name):
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


old = load(REV / 'v2.6.4-dev.3/reproduce.py', 'base263')
registry = load(REV / 'v2.6.4-dev.14/registry314.py', 'registry314')
fingerprint = load(REV / 'v2.6.4-dev.15/registry315.py', 'registry315')
resources = load(REV / 'v2.6.4-dev.7/package_resources.py', 'resources307')
need = old.require
java = old.java


def sha(data):
    return hashlib.sha256(data).hexdigest()


def check(data, want, label):
    need(sha(data) == want, 'unexpected ' + label + ': ' + sha(data))


def splice(before, edits):
    lines = before.decode().splitlines(keepends=True)
    cursor = 0
    result = []
    for start, stop, replacement in edits:
        need(type(start) is int and type(stop) is int and
             cursor <= start <= stop <= len(lines) and
             isinstance(replacement, list) and all(isinstance(x, str) for x in replacement),
             'invalid source splice')
        result.extend(lines[cursor:start])
        result.extend(replacement)
        cursor = stop
    return ''.join(result + lines[cursor:]).encode()


def archive_bytes(src, changes):
    buf = io.BytesIO()
    with ZipFile(buf, 'w') as dest:
        for entry in src.infolist():
            dest.writestr(copy(entry), changes.get(entry.filename, src.read(entry)), compresslevel=9)
    return buf.getvalue()


def validate_plan(plans):
    scope = reviewed_types()
    need(set(plans)==set(scope),'unexpected payload set')
    listed = set()
    for n,(name,plan) in enumerate(sorted(plans.items())):
        need(set(plan)=={'parent_sha256','result_sha256','types'},'payload schema')
        need(all(re.fullmatch('[0-9a-f]{64}',plan[key]) for key in ('parent_sha256','result_sha256')),'payload pin')
        seen = set()
        for row in plan['types']:
            need(set(row)=={'type','kind','path','sha256','parent_sha256','definition_sha256'},'splice schema')
            typ = row['type']
            need(re.fullmatch(r'L(?:[A-Za-z0-9_$]+/)+[A-Za-z0-9_$]+;',typ)
                 and typ not in seen and scope[name].get(typ)==row['kind'],'unreviewed class scope')
            path = f'delta/{n}/{typ[1:-1]}.json'
            need(row['path']==path and path not in listed,'unreviewed path')
            need(all(re.fullmatch('[0-9a-f]{64}',row[k]) for k in ('sha256','parent_sha256','definition_sha256')),'definition pin')
            check((HERE/path).read_bytes(),row['sha256'],path)
            listed.add(path)
            seen.add(typ)
        need(all(typ in seen for typ,kind in scope[name].items() if kind=='add'),'missing registered addition')
    need(listed=={str(f.relative_to(HERE)) for f in (HERE/'delta').rglob('*') if f.is_file()},'unlisted source delta')


def dex_overlay(data, name, plan, cp, classes, work):
    check(data, plan['parent_sha256'], name + ' input')
    rows = plan['types']
    types = {r['type'] for r in rows if r['kind'] == 'replace'}
    need(len(rows) == len({r['type'] for r in rows}), 'duplicate class')
    api = '26' if name == 'classes.dex' else '28'
    work.mkdir()
    source = work / 'before.dex'
    source.write_bytes(data)
    tree = work / 'tree'
    java(420, '-cp', cp, 'com.android.tools.smali.baksmali.Main', 'd', '-a', api,
         '-j', '1', '--classes', ','.join(sorted(types)), source, '-o', tree)
    need({p.relative_to(tree).as_posix() for p in tree.rglob('*.smali')} ==
         {t[1:-1]+'.smali' for t in types}, 'original scope')
    for r in rows:
        t = r['type']
        path = tree / (t[1:-1] + '.smali')
        before = path.read_bytes() if r['kind'] == 'replace' else b''
        need(r['kind'] in ('replace','add') and (r['kind']=='replace' or not path.exists()), 'addition collision')
        check(before, r['parent_sha256'], t+' parent')
        delta = (HERE / r['path']).read_bytes()
        check(delta, r['sha256'], t+' splice')
        after = splice(before, json.loads(delta))
        check(after, r['definition_sha256'], t+' result')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(after)
    donor, result, tsv = [work / f for f in ('donor.dex','result.dex','plan.tsv')]
    tsv.write_text(''.join(r['type']+'\t'+r['kind']+'\n' for r in rows))
    java(420, '-cp', cp, 'com.android.tools.smali.smali.Main', 'a', '-a', api,
         '-j', '1', tree, '-o', donor)
    java(600, '-cp', str(classes)+os.pathsep+cp, 'OverlayDex9', api, source, donor, tsv, result)
    output = result.read_bytes()
    check(output, plan['result_sha256'], name+' output')
    need(output[:8] == data[:8] and int.from_bytes(output[88:92],'little') <= 65536-(8192 if name==H else 0), 'DEX format/reserve')
    return output


def host_registry(src, material, cp, classes, work, cache):
    # Keep historical append order, so the JVM constant pool remains byte-exact.
    additions = ['Le/e/a/'+n+';' for n in ('DialogEntrance264','ExpressiveControl264',
        'ExpressiveMotion264$Track','ExpressiveMotion264','MorphCommand264')]
    for number in (8,9,10,12,14):
        rows = json.loads((REV / f'v2.6.4-dev.{number}/overlays.json').read_text())
        additions.extend(sorted(r['type'] for r in rows if r['kind']=='add'))
    need(len(additions)==len(set(additions))==20, 'registry additions')
    work.mkdir()
    before, after, names = [work / f for f in ('before.class','after.class','add.txt')]
    before.write_bytes(src.read(OWNER))
    names.write_text('\n'.join(additions)+'\n')
    exports = ['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED',
               '--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
    java(170, '-jar', cache/'deps/ecj.jar', '-17','-nowarn','-proc:none',*exports,
         '-d', classes, REV/'v2.6.4-dev.10/RegistryEditor.java')
    java(250, *exports, '-cp', classes, 'RegistryEditor', before, after, names,
         'b4d140bd5e2f6a6443fa1308761691bbb7aaa50f5101d516e13bcda18ad64d82',
         '1347','81','3aa32037ebf2ed98a6bb194e1292cb4640436fa9e7306c9257d2a139e782e4d1')
    host = registry.fingerprints_desktop(after.read_bytes())
    registry.FP = {fingerprint.OLD:fingerprint.NEW}
    try:
        host = registry.fingerprints_desktop(host)
    finally:
        registry.FP = FP
    check(host,'c6295dbe6b60dd515d8502e332009568458bbc6e0ab888913a0c241d4a4c7a0e','JVM registry')
    original = src.read(M)
    mat = registry.material_desktop(src.read(MATOWNER),sha(original),sha(material),len(original)+1,len(material)+1)
    check(mat,'307405f4882dae577ded90cc76578bbbc6b7adfe4b0e27d6650d613c4122c289','JVM material guard')
    return {OWNER:host,MATOWNER:mat}


FP = registry.FP.copy()


def build(cache, base, output, workers=3):
    start = time.monotonic()
    check(base.read_bytes(), BASE, 'official baseline')
    plans = json.loads((HERE/'plan.json').read_text())
    validate_plan(plans)
    pins = json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
    pins = {k:v for k,v in pins.items() if k.startswith('new/') or k=='deps/ecj.jar'}
    with ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(old.fetch, [(cache/k,v) for k,v in pins.items()]))
    cp = os.pathsep.join(str(cache/k) for k in pins if k.startswith('new/'))
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=output.parent) as temp, ZipFile(base) as src:
        work = Path(temp)
        classes = work/'classes'
        classes.mkdir()
        java(170,'-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',classes,REV/'v2.6.3-dev.9/OverlayDex9.java')
        changes = {}
        with ZipFile(io.BytesIO(src.read(CAST))) as nested:
            # Read the ZIP on the coordinator; workers share only read-only tools.
            # Preserve plan order irrespective of completion order.
            with ThreadPoolExecutor(max_workers=workers) as pool:
                jobs = {}
                for n,(name,plan) in enumerate(plans.items()):
                    data = nested.read(name.split('!')[1]) if '!' in name else src.read(name)
                    jobs[name] = pool.submit(dex_overlay,data,name,plan,cp,classes,work/str(n))
                changes.update((name,job.result()) for name,job in jobs.items())
            cast_changes = {k.split('!')[1]:changes.pop(k) for k in list(changes) if '!' in k}
            changes[CAST] = archive_bytes(nested,cast_changes)
        changes.update(host_registry(src,changes[M],cp,classes,work/'host',cache))
        changes['nicoid/resources.zip'] = resources.repack(src.read('nicoid/resources.zip'))
        manifest = src.read(MANIFEST)
        need(manifest.count(b'\r\nVersion: 2.6.3\r\n')==1,'manifest version')
        changes[MANIFEST] = manifest.replace(b'\r\nVersion: 2.6.3\r\n',b'\r\nVersion: '+V.encode()+b'\r\n')
        raw = work/'raw.mpp'
        raw.write_bytes(archive_bytes(src,changes))
        pin = (REV/'v2.6.4-dev.19/uncompressed-source.sha256').read_text().split()[0]
        check(raw.read_bytes(),pin,'uncompressed MPP')
        print(f'Integrated uncompressed {time.monotonic()-start:.3f}s',flush=True)
        candidate = work/'candidate.mpp'
        expected = (REV/'v2.6.4-dev.19/candidate.sha256').read_text().split()[0]
        folder = REV/'v2.6.4-dev.19/compression'
        with tempfile.TemporaryDirectory(dir=work) as ext:
            subprocess.run([sys.executable,'-I','-B',str(folder/'prepare_compressor.py'),
                            '--cache',str(cache/'compressor'),'--extract',ext],check=True)
            launcher = "import sys,runpy;sys.path.insert(0,sys.argv.pop(1));runpy.run_path(sys.argv.pop(1),run_name='__main__')"
            subprocess.run([sys.executable,'-I','-B','-c',launcher,ext,str(HERE/'parallel_pack.py'),
                            str(raw),str(candidate),'--expected-source-sha',pin,
                            '--expected-output-sha',expected],check=True)
        check(candidate.read_bytes(),(REV/'v2.6.4-dev.19/candidate.sha256').read_text().split()[0],'final MPP')
        os.replace(candidate,output)
    print(f'Integrated {V}: {time.monotonic()-start:.3f}s',flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--cache',type=Path,required=True)
    parser.add_argument('--output',type=Path,required=True)
    parser.add_argument('--base',type=Path)
    parser.add_argument('--workers',type=int,choices=(1,2,3),default=3,
                        help='Independent DEX workers (1 for serial comparison)')
    a = parser.parse_args()
    cache = a.cache.resolve()
    base = a.base.resolve() if a.base else cache/'official-v263.mpp'
    if not a.base:
        old.fetch((base,{'url':old.OFFICIAL,'sha256':BASE}))
    need(base != a.output.resolve(),'no overwrite')
    build(cache,base,a.output.resolve(),a.workers)


if __name__=='__main__':
    main()
