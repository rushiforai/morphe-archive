"""Build the next test MPP from pinned inputs and the dev.3 transformations."""
from pathlib import Path
from hashlib import sha1, sha256
from subprocess import run
import struct
from zlib import adler32
import re
import sys

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent/'v2.4.6-dev.3'))
import runpy
prior = runpy.run_path(str(HERE.parent/"v2.4.6-dev.3"/"build.py"))
build, build_login, frames, livedraw, platform246, sdk = (prior[name] for name in (
    "build", "build_login", "frames", "livedraw", "platform246", "sdk"))
normalized = runpy.run_path(str(HERE.parent/"v2.4.6-dev.3"/"verify.py"))["normalized"]
import live
import jumbo
import settings

ROOT_CLASS = 'app/nicoid/patches/LegacyGoogleServicesKt'


def equivalent(before, after):
    def canonical(text):
        # DEX string numbers may cross the 16-bit limit after a new class.
        return normalized(re.sub(r'(?m)^( +const-string)/jumbo ',r'\1 ',text))
    return canonical(before) == canonical(after)


def checked_bundle(old, root, java, inputs):
    updates = sdk(old, root, java)
    jvm = ROOT_CLASS + '.class'
    code = old.read(jvm)
    signature = bytes.fromhex('b8022aba022f0000b202355fb6023ab1')
    if code.count(signature) != 1:
        raise ValueError('Unexpected JVM relocation diagnostic')
    # Keep the stack and code offsets intact. Drop the receiver and String.
    updates[jvm] = code.replace(signature, signature[:-4] + bytes.fromhex('580000b1'))
    dex = old.read('classes.dex')
    def identifiers(header, fmt):
        count, offset = struct.unpack_from('<II', dex, header)
        return struct.iter_unpack(fmt, dex[offset:offset + count * struct.calcsize(fmt)])
    strings = []
    for (offset,) in identifiers(56, '<I'):
        while dex[offset] & 0x80:
            offset += 1
        end = dex.index(0, offset + 1)
        strings.append(dex[offset + 1:end])
    types = [strings[n] for (n,) in identifiers(64, '<I')]
    out, = (i for i,(owner,kind,name) in enumerate(identifiers(80, '<HHI'))
            if (types[owner], types[kind], strings[name]) ==
            (b'Ljava/lang/System;', b'Ljava/io/PrintStream;', b'out'))
    println, = (i for i,(owner,proto,name) in enumerate(identifiers(88, '<HHI'))
                if (types[owner], strings[name]) == (b'Ljava/io/PrintStream;', b'println'))
    diagnostic = struct.pack('<6H', 0x0162, out, 0x206e, println, 1, 0x000e)
    if dex.count(diagnostic) != 1:
        raise ValueError('Unexpected DEX relocation diagnostic')
    body = dex[32:].replace(diagnostic, bytes(10) + diagnostic[-2:])
    signed = sha1(body).digest() + body
    patcher_dex = dex[:8] + struct.pack('<I', adler32(signed)) + signed
    updates.update(audit_classes(old, root, java, inputs, patcher_dex))
    return updates


def audit_classes(old, root, java, inputs, dex):
    host = inputs/'morphe-desktop-2.6.3-all.jar'
    ecj = inputs/'ecj.jar'
    r8 = inputs/'r8.jar'
    for path, expected in (
        (host, '21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628'),
        (ecj, '01f5a92ac19bb2b3bf85e295a68f2c73c264369109158b566ce9b490af982948'),
        (r8, 'f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3'),
    ):
        if sha256(path.read_bytes()).hexdigest() != expected:
            raise ValueError(path.name)
    base_source = HERE.parents[2]/'patches/src/main/java/app/nicoid/patches/LegacyOkHttpPrune262.java'
    source = root/base_source.name
    source.write_text(settings.audit_source(base_source.read_text()))
    classes = root/'audit-classes'
    run(['java','-jar',str(ecj),'-8','-proc:none','-nowarn','-cp',str(host),'-d',str(classes),str(source)],
        check=True)
    files = sorted(classes.rglob('*.class'))
    updated = {p.relative_to(classes).as_posix():p.read_bytes() for p in files}
    existing = {n for n in old.namelist() if re.fullmatch(r'app/nicoid/patches/LegacyOkHttpPrune262(?:\$[^/]+)?\.class',n)}
    if updated.keys() != existing:
        raise ValueError(f'Unexpected Java class inventory {updated.keys() ^ existing}')
    output = root/'audit-dex'
    output.mkdir()
    run(['java','-cp',str(r8),'com.android.tools.r8.D8','--min-api','26','--classpath',str(host),
         '--output',str(output),*map(str,files)],check=True)
    base = root/'root.dex'
    base.write_bytes(dex)
    original, replacement = root/'root-src',root/'audit-src'
    def decode(dex_file, directory):
        run(java+['org.jf.baksmali.Main','d','-a','28','-j','2','-o',str(directory),str(dex_file)],check=True)
        return {p.relative_to(directory):p.read_text() for p in directory.rglob('*.smali')}
    baseline = decode(base,original)
    rebuilt = decode(output/'classes.dex',replacement)
    expected = {Path(n.removesuffix('.class')+'.smali') for n in existing}
    if rebuilt.keys() != expected or not expected <= baseline.keys():
        raise ValueError(f'Unexpected DEX audit classes {rebuilt.keys() ^ expected}')
    for path, text in rebuilt.items():
        (original/path).write_text(text)
    assembled = root/'result.dex'
    run(java+['org.jf.smali.Main','a','-a','28','-j','1','-o',str(assembled),str(original)],check=True)
    final = decode(assembled,root/'root-verify')
    if baseline.keys()!=final.keys() or any(
            not equivalent(baseline[p],final[p]) for p in baseline.keys()-expected):
        raise ValueError('Unrelated patch loader DEX change')
    return {**updated, 'classes.dex':assembled.read_bytes()}


if __name__ == '__main__':
    additions = frozenset(p.relative_to(HERE/'smali') for p in (HERE/'smali').rglob('*.smali'))
    tools, output, inputs = map(lambda p: Path(p).resolve(),sys.argv[1:])
    build(tools, output, version='2.4.6-dev.4',
          extra=(build_login,frames,livedraw,platform246,live,jumbo,settings),
          bundle_step=lambda old, root, java: checked_bundle(old, root, java, inputs), additions=additions, equivalent=equivalent)
