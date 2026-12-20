#!/usr/bin/env python3
"""Side-by-side identity rename for Rambler Bangla (AXML, ARSC, dex strings, aligned ZIP). GPL-3.0."""
import argparse, binascii, hashlib, json, os, re, shutil, struct, subprocess, sys, zipfile, zlib

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from axml_pool import StringPool, rewrite_arsc, rewrite_axml  # noqa: E402

OLD_PACKAGE, OLD_LABEL = 'com.akshaykadam.pixelboard', 'PixelBoard'
SMALI_STRING_RE = re.compile(r'"((?:[^"\\]|\\.)*)"')
SIG_DROP_RE = re.compile(r'^META-INF/(MANIFEST\.MF|[^/]+\.(SF|RSA|DSA|EC))$', re.IGNORECASE)
REPO_ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
_SMALI_ESC = {'n': '\n', 'r': '\r', 't': '\t', 'b': '\b', 'f': '\f', '\\': '\\', '"': '"', "'": "'"}

def check_workdir(workdir):
    wd = os.path.realpath(workdir); prefix = wd.rstrip(os.sep) + os.sep
    for label, path in (('current directory', os.getcwd()), ('repository root', REPO_ROOT), ('home directory', os.path.expanduser('~'))):
        real = os.path.realpath(path)
        if real == wd or real.startswith(prefix): raise RuntimeError('--workdir %s is or contains the %s (%s)' % (workdir, label, real))

def smali_unescape(s):
    out, i = [], 0
    while i < len(s):
        if s[i] != '\\': out.append(s[i]); i += 1; continue
        e = s[i + 1]; i += 2
        if e == 'u': out.append(chr(int(s[i:i + 4], 16))); i += 4
        else: out.append(_SMALI_ESC[e])
    return ''.join(out)

def smali_escape(s):
    return s.replace('\\', '\\\\').replace('"', '\\"').replace('\n', '\\n').replace('\t', '\\t').replace('\r', '\\r')

def manifest_rules(old, new, new_label):
    return lambda v: new_label if v == OLD_LABEL else (v.replace(old, new) if old in v and not v.startswith(old + '.extension.') else None)

def res_rules(old, new):
    return lambda v: v.replace(old, new) if old in v and not v.startswith(old + '.extension.') else None

def build_rules_from_pool(data, make_rule):
    return {s: r for s in StringPool(data, 8).strings if (r := make_rule(s))}

def run(cmd):
    p = subprocess.run(cmd, capture_output=True, text=True)
    if p.returncode != 0: raise RuntimeError('failed: %s\n%s%s' % (' '.join(cmd), p.stdout, p.stderr))

def rewrite_dex_strings(dex_path, out_path, exact_rules, workdir, smali_cp):
    java = os.path.join(os.environ['JAVA_HOME'], 'bin', 'java') if os.environ.get('JAVA_HOME') else 'java'
    src = os.path.join(workdir, 'smali')
    if os.path.isdir(src): shutil.rmtree(src)
    run([java, '-cp', smali_cp, 'org.jf.baksmali.Main', 'd', dex_path, '-o', src])
    applied = {k: 0 for k in exact_rules}
    def sub(m):
        value = smali_unescape(m.group(1))
        if value not in exact_rules: return m.group(0)
        applied[value] += 1; return '"%s"' % smali_escape(exact_rules[value])
    for root, _d, files in os.walk(src):
        for fn in files:
            if not fn.endswith('.smali'): continue
            path = os.path.join(root, fn)
            with open(path, encoding='utf-8') as fh: lines = fh.read().splitlines()
            new_lines = [SMALI_STRING_RE.sub(sub, line) for line in lines]
            if new_lines != lines:
                with open(path, 'w', encoding='utf-8') as fh: fh.write('\n'.join(new_lines) + '\n')
    run([java, '-cp', smali_cp, 'org.jf.smali.Main', 'a', src, '-o', out_path])
    return applied

def build_aligned_zip(entries, out_path):
    """Write manual ZIP aligning .so to 16 KiB and other stored entries to 4 bytes, dropping stale v1 sigs."""
    body, central = bytearray(), []
    for name, data, ctype in entries:
        if SIG_DROP_RE.match(name): continue
        name_b, crc = name.encode('utf-8'), binascii.crc32(data) & 0xFFFFFFFF
        cdata = (lambda co: co.compress(data) + co.flush())(zlib.compressobj(9, zlib.DEFLATED, -15)) if ctype == zipfile.ZIP_DEFLATED else data
        extra = b''
        if ctype == zipfile.ZIP_STORED:
            align = 16384 if name.endswith('.so') else 4
            pad = (align - ((len(body) + 30 + len(name_b)) % align)) % align
            if 0 < pad < 4: pad += align
            if pad: extra = struct.pack('<HH', 0xFFFF, pad - 4) + b'\x00' * (pad - 4)
        lho = len(body)
        body += struct.pack('<IHHHHHIIIHH', 0x04034b50, 20, 0x0800, ctype, 0, 0, crc, len(cdata), len(data), len(name_b), len(extra)) + name_b + extra + cdata
        central.append((name_b, crc, cdata, data, ctype, lho))
    cd_start = len(body)
    for name_b, crc, cdata, data, ctype, lho in central:
        body += struct.pack('<IHHHHHHIIIHHHHHII', 0x02014b50, 20, 20, 0x0800, ctype, 0, 0, crc, len(cdata), len(data), len(name_b), 0, 0, 0, 0, 0, lho) + name_b
    body += struct.pack('<IHHHHIIH', 0x06054b50, 0, 0, len(central), len(central), len(body) - cd_start, cd_start, 0)
    with open(out_path, 'wb') as fh: fh.write(body)

def main():
    ap = argparse.ArgumentParser()
    for arg in ('--in-apk', '--out-apk', '--new-package', '--new-label', '--workdir', '--report'): ap.add_argument(arg, required=True)
    ap.add_argument('--smali-cp', default=os.environ.get('SMALI_CP', ''))
    args = ap.parse_args()
    old, new = OLD_PACKAGE, args.new_package
    report = {'in': args.in_apk, 'out': args.out_apk, 'new_package': new, 'new_label': args.new_label, 'steps': {}}
    check_workdir(args.workdir)
    if os.path.isdir(args.workdir): shutil.rmtree(args.workdir)
    os.makedirs(args.workdir)
    with zipfile.ZipFile(args.in_apk) as zf: entries = [(i.filename, zf.read(i.filename), i.compress_type) for i in zf.infolist()]
    dex_rules = {
        old: new, old + '.feature.advanced_voice_typing': new + '.feature.advanced_voice_typing',
        old + '.feature.ai_writing_tools': new + '.feature.ai_writing_tools', OLD_LABEL: args.new_label,
        ('The current Gboard package is %1$s. PixelBoard Patches supports only the official package com.google.android.inputmethod.latin and '
         + old + '. Mixing Gboard builds from multiple sources may cause instability.'):
        ('The current Gboard package is %1$s. Rambler Bangla patches support only the official package com.google.android.inputmethod.latin and '
         + new + '. Mixing Gboard builds from multiple sources may cause instability.'),
    }
    out_entries = []
    for name, data, ctype in entries:
        if name == 'AndroidManifest.xml':
            data, report['steps']['manifest'] = rewrite_axml(data, build_rules_from_pool(data, manifest_rules(old, new, args.new_label)))
        elif name in ('res/B_o.xml', 'res/IeH.xml'):
            data, report['steps'][name] = rewrite_axml(data, build_rules_from_pool(data, res_rules(old, new)))
        elif name == 'resources.arsc':
            data, changed = rewrite_arsc(data, old, new); report['steps']['resources.arsc'] = {'package_name_fields': changed}
        elif name == 'classes.dex':
            tmp_in, tmp_out = os.path.join(args.workdir, 'classes-in.dex'), os.path.join(args.workdir, 'classes-out.dex')
            with open(tmp_in, 'wb') as fh: fh.write(data)
            report['steps']['classes.dex'] = rewrite_dex_strings(tmp_in, tmp_out, dex_rules, os.path.join(args.workdir, 'dex'), args.smali_cp)
            with open(tmp_out, 'rb') as fh: data = fh.read()
        out_entries.append((name, data, ctype))
    unsigned = os.path.join(args.workdir, 'unsigned.apk')
    build_aligned_zip(out_entries, unsigned); shutil.copyfile(unsigned, args.out_apk)
    with open(args.out_apk, 'rb') as fh: report['sha256_unsigned'] = hashlib.sha256(fh.read()).hexdigest()
    with open(args.report, 'w', encoding='utf-8') as fh: json.dump(report, fh, indent=2)
    print(json.dumps(report['steps'], indent=2)[:3000])

if __name__ == '__main__':
    main()
