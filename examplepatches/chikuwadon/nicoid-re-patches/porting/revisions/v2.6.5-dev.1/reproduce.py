#!/usr/bin/env python3
"""Build the private patcher-compatibility candidate from the official v2.6.4 bundle.

The stock app is a test input, never copied here. Payload and tool hashes pin
build inputs, not the installed Patcher implementation.
"""
from __future__ import annotations
import argparse, copy, hashlib, importlib.util, json, os, re, sys, tempfile
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[2]
REV = HERE.parent
BASE_SHA = 'd4d7e799cda55788c8fd52a1340c7db7e59939d7911f6ef9951ef3eec555e1c9'
BASE_VERSION = '2.6.4'
VERSION = '2.6.5-dev.1'
MANIFEST = 'META-INF/MANIFEST.MF'
HELPER = 'nicoid/helpers.mpe'
DEX = 'classes.dex'
PKG = 'app/nicoid/patches/'
LANES = ('cast', 'prune')


def need(test, why):
    if not test:
        raise ValueError(why)


def sha(path):
    with path.open('rb') as f:
        return hashlib.file_digest(f, 'sha256').hexdigest()


def load(name, path):
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    sys.path.insert(0, str(path.parent))
    try:
        spec.loader.exec_module(mod)
    finally:
        sys.path.pop(0)
    return mod


def version_assets(base, cache, work):
    """Use the existing guarded one-literal helper-DEX assembler unchanged."""
    release = load('compat_release264', REV/'v2.6.4-release/reproduce.py')
    b = release.engine(REPO)
    b.HERE, b.VERSION, b.PARENT, b.prev.VERSION = HERE, VERSION, BASE_SHA, BASE_VERSION
    pins = json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
    # Compile the adapters against a known public Patcher surface. This hash is
    # a build classpath input; runtime routes never hash or whitelist a compiler.
    desktop = [r for r in json.loads((REV/'v2.6.3-dev.6/resource/tools-lock.json').read_text())
               if r['name'] == 'morphe-desktop']
    need(len(desktop) == 1, 'missing build-only Patcher API classpath')
    pins['deps/morphe.jar'] = desktop[0]
    keys = [k for k in pins if k.startswith('new/') or k in
            ('deps/ecj.jar', 'deps/r8.jar', 'deps/api28.jar', 'deps/morphe.jar')]
    for k in keys:
        b.tools.previous.fetch((cache/k, pins[k]))
    cp = os.pathsep.join(str(cache/k) for k in keys if k.startswith('new/'))
    classes = work/'overlay-tool'; classes.mkdir()
    b.java(170, '-jar', cache/'deps/ecj.jar', '-17', '-nowarn', '-proc:none', '-cp', cp,
           '-d', classes, REV/'v2.6.3-dev.9/OverlayDex9.java')
    with ZipFile(base) as src:
        need(src.testzip() is None and len(src.infolist()) == len(set(src.namelist())) == 140, 'official archive inventory')
        m = src.read(MANIFEST)
        old = ('\r\nVersion: '+BASE_VERSION+'\r\n').encode()
        new = ('\r\nVersion: '+VERSION+'\r\n').encode()
        need(m.count(old) == 1 and m.count(b'Patcher-Version: 2.5.0\r\n') == 1, 'manifest baseline')
        changed = {MANIFEST:m.replace(old, new), HELPER:b.payload(src, [], HELPER, cp, classes, work)}
    return b, cp, classes, changed


def assemble(base, cache, work, raw):
    need(sha(base) == BASE_SHA, 'incorrect public v2.6.4 input')
    b, cp, tool, changed = version_assets(base, cache, work)
    old_types = set()
    with ZipFile(base) as src:
        original = work/'outer.dex'; original.write_bytes(src.read(DEX))
        need(original.read_bytes()[:8] == b'dex\n038\0', 'old Manager DEX not 038')
        for lane in LANES:
            staging = work/lane; staging.mkdir()
            members, donor, ops = load('compat_'+lane, HERE/lane/'stage.py').stage(base, staging, cache)
            # The source lane owns only its patch implementation classes. The
            # reviewable manifest forbids a hidden full DEX or app asset swap.
            need(members and isinstance(ops, dict) and ops, 'empty code stage '+lane)
            newtypes = set()
            for name, data in members.items():
                need(re.fullmatch(r'app/nicoid/patches/[A-Za-z0-9_$]+\.class', name)
                     and data.startswith(b'\xca\xfe\xba\xbe') and name not in changed,
                     'unexpected/overlapping member '+name)
                if name in src.namelist():
                    need(src.read(name) != data, 'no-op JVM replacement '+name)
                changed[name] = data
                newtypes.add('L'+name[:-6]+';')
            need(newtypes == set(ops) and not newtypes.intersection(old_types),
                 'JVM/DEX donor ownership mismatch '+lane)
            old_types.update(newtypes)
            for d, kind in ops.items():
                need(kind in ('add', 'replace') and (kind == 'add') == (d[1:-1]+'.class' not in src.namelist()), 'invalid JVM plan '+d)
            plan = staging/'exact-outer.tsv'
            plan.write_text(''.join(d+'\t'+ops[d]+'\n' for d in sorted(ops)))
            updated = staging/'merged-outer.dex'
            b.java(360,'-cp',str(tool)+os.pathsep+cp,'OverlayDex9','26',original,donor,plan,updated)
            original = updated
        changed[DEX] = original.read_bytes()
        need(changed[DEX][:8] == b'dex\n038\0', 'incorrect Manager DEX format')
        with ZipFile(raw, 'w') as dest:
            dest.comment = src.comment
            for entry in src.infolist():
                dest.writestr(copy.copy(entry), changed.get(entry.filename, b'') if entry.filename in changed else src.read(entry), compresslevel=9)
            for name in sorted(changed.keys()-set(src.namelist())):
                entry = ZipInfo(name, (1980, 1, 1, 0, 0, 0)); entry.compress_type = ZIP_DEFLATED
                entry.external_attr = 0o100644 << 16; entry.create_system = 3
                dest.writestr(entry, changed[name], compresslevel=9)
        with ZipFile(raw) as out:
            need(out.testzip() is None and len(out.namelist()) == len(set(out.namelist())), 'CRC or duplicate name')
            actual = {n for n in out.namelist() if n not in src.namelist() or out.read(n) != src.read(n)}
            need(actual == set(changed) and set(src.namelist()) <= set(out.namelist()), 'unexpected member delta')
    return sorted(changed)


def reproduce(base, cache, output):
    need(not output.exists() and output != base, 'refusing to overwrite input/output')
    cache.mkdir(parents=True, exist_ok=True); output.parent.mkdir(parents=True, exist_ok=True)
    lock = json.loads((HERE/'candidate.json').read_text())
    with tempfile.TemporaryDirectory(dir=output.parent) as td:
        td = Path(td); raw = td/'raw.mpp'; final = td/'candidate.mpp'
        changed = assemble(base,cache,td,raw)
        need(changed == lock['changed'] and sha(raw) == lock['raw'], 'changed build inputs/output')
        packer = load('compat_pack', REV/'v2.6.4-dev.19/reproduce.py')
        packer.pack(REV/'v2.6.4-dev.19', cache,raw,lock['raw'],final,
                    parent=base,parent_sha=BASE_SHA,output_sha=lock['mpp'])
        need(sha(final) == lock['mpp'], 'private verification MPP mismatch')
        os.replace(final,output)
    print(f'{VERSION}  {lock["mpp"]}  {output.stat().st_size} B')


if __name__ == '__main__':
    ap = argparse.ArgumentParser(description=__doc__)
    for n in ('base','cache','output'):
        ap.add_argument('--'+n,type=Path,required=True)
    args = ap.parse_args()
    reproduce(args.base.resolve(),args.cache.resolve(),args.output.resolve())
