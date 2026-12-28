#!/usr/bin/env python3
"""Exercise real public removal + extension on ART v010 profiles in a synthetic APK."""
import argparse
import json
import os
from pathlib import Path
import struct
import subprocess
from zipfile import ZIP_DEFLATED, ZipFile
import zlib
from run import runtime_classpath


def require(ok, message):
    if not ok:
        raise ValueError(message)


def uint(d, off):
    return struct.unpack_from('<I', d, off)[0]


def descriptor(d, type_id):
    # Only ASCII descriptors occur in the synthetic fixture.
    si = uint(d, uint(d, 68) + 4 * type_id)
    at = uint(d, uint(d, 60) + 4 * si)
    while d[at] & 128:
        at += 1
    return d[at + 1:d.index(b'\0', at + 1)].decode('ascii')


def profile_input(dex):
    ids = sorted(uint(dex, uint(dex, 100) + i * 32) for i in range(uint(dex, 96)))
    require([descriptor(dex, i) for i in ids] == ['Lfixture/A;', 'Lfixture/B;'], 'not the tiny fixture')
    key = b'classes.dex'
    raw = struct.pack('<HHIII', len(key), len(ids), 0, zlib.crc32(dex), uint(dex, 88))
    raw += key + struct.pack('<HH', ids[0], ids[1] - ids[0])
    packed = zlib.compress(raw)
    return b'pro\0' + b'010\0' + struct.pack('<BII', 1, len(raw), len(packed)) + packed


def check_profile(z):
    data = z.read('assets/dexopt/baseline.prof')
    require(data[:8] == b'pro\0' + b'010\0', 'unexpected output profile version')
    count, raw_bytes, packed_bytes = struct.unpack_from('<BII', data, 8)
    raw = zlib.decompress(data[17:])
    require(len(raw) == raw_bytes and packed_bytes == len(data) - 17, 'incorrect profile lengths')
    h = struct.Struct('<HHIII')
    pos = 0
    heads = []
    for _ in range(count):
        keylen, nclasses, hot, crc, methods = h.unpack_from(raw, pos)
        pos += h.size
        key = raw[pos:pos + keylen].decode('ascii')
        pos += keylen
        require(z.getinfo(key).CRC == crc, 'profile references a stale DEX CRC')
        heads.append((key, nclasses, hot, methods))
    old = []
    for key, nclasses, hot, methods in heads:
        pos += hot
        d = z.read(key)
        idx = 0
        for j in range(nclasses):
            idx += struct.unpack_from('<H', raw, pos + 2 * j)[0]
            old.append(descriptor(d, idx))
        pos += nclasses * 2 + (methods * 2 + 7) // 8
    require(pos == len(raw) and sorted(old) == ['Lfixture/A;', 'Lfixture/B;'], 'wrong profile classes')
    return dict(dex=[x[0] for x in heads], classes=sorted(old))


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--prepared', type=Path, required=True, help='fixture build directory produced by run.py')
    p.add_argument('--work', type=Path, required=True, help='fresh output directory')
    p.add_argument('--runtime', type=Path, required=True, help='verified official Patcher engine/desktop JAR')
    p.add_argument('--dependency', type=Path, action='append', default=[], help='verified official runtime dependency JAR, in classpath order')
    a = p.parse_args()
    work = a.work.resolve()
    work.mkdir(parents=True, exist_ok=False)
    src = a.prepared.resolve()
    runtime = runtime_classpath(a.runtime, a.dependency)
    valid = profile_input((src / 'original.dex').read_bytes())
    result = {}
    for case, profile in [('valid', valid), ('malformed', b'truncated')]:
        seed = work / (case + '.apk')
        out = work / (case + '-output.apk')
        with ZipFile(seed, 'x', ZIP_DEFLATED) as z, ZipFile(src / 'original.apk') as orig:
            for n in orig.namelist():
                z.writestr(n, orig.read(n))
            z.writestr('assets/dexopt/baseline.prof', profile)
        cmd = ['java', '-Xmx512m', '-XX:ActiveProcessorCount=2', '-Djava.io.tmpdir=' + str(work),
               '-cp', os.pathsep.join(map(str, [src / 'host', runtime])), 'Host', str(src / 'fixture.mpp'),
               str(seed), str(work / ('patch-' + case)), str(out), 'Fixture']
        with (work / (case + '.log')).open('xb') as log:
            subprocess.run(cmd, stdout=log, stderr=subprocess.STDOUT, check=True)
        with ZipFile(out) as z:
            if case == 'valid':
                result[case] = check_profile(z)
                require(result[case]['dex'] == ['classes.dex', 'classes2.dex'], 'expected an actual class move')
            else:
                require(not any('baseline.pro' in n for n in z.namelist()), 'unsafe stale profile survived')
                result[case] = 'omitted'
    print(json.dumps(result))


if __name__ == '__main__':
    main()
