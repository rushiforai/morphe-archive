"""Check actual packaged DEX, including an independently reproduced dev.1 reference."""
import argparse
import hashlib
import os
from pathlib import Path
import re
import struct
import tempfile
from zipfile import ZipFile
import zlib
from reproduce import REV, compat, HERE, H, M, PARENT, VERSION, engine, json, need, run, sha, tools


def reference(data):
    # Independently reconstruct the field-tested dev.1 register edits on the pinned input.
    buf = bytearray(data)
    for offset, old, new in [(0xb4, 0x0653, 0x0153), (0xba, 0x3769, 0x3219), (0xbb, 0x0610, 0x0110)]:
        pos = 2181100 + 16 + 2 * offset
        need(struct.unpack_from('<H', buf, pos)[0] == old, 'dev.1 operand drift')
        struct.pack_into('<H', buf, pos, new)
    buf[12:32] = hashlib.sha1(buf[32:]).digest()
    struct.pack_into('<I', buf, 8, zlib.adler32(buf[12:]))
    need(hashlib.sha256(buf).hexdigest() == '2a7c063ae3d5c648fe273589e127e4221277c53b900a28778484eabb267c6dda',
         'field-tested helper mismatch')
    return buf


def verify(base, candidate, cache, work):
    lock = json.loads((HERE/'candidate.json').read_text())
    need(sha(base) == PARENT and sha(candidate) == lock['mpp'], 'artifact identity')
    with ZipFile(base) as a, ZipFile(candidate) as b:
        need(a.namelist() == b.namelist() and len(set(b.namelist())) == 154 and b.testzip() is None,
             'archive layout or CRC')
        need({k for k in a.namelist() if a.read(k) != b.read(k)} == {H, M, 'classes.dex', compat.CLASS}, 'unexpected payload')
        need(b.read(M) == a.read(M).replace(b'\r\nVersion: 2.6.5\r\n',
             ('\r\nVersion: '+VERSION+'\r\n').encode()), 'manifest')
        need(b.read(compat.CLASS) == compat.jvm(a.read(compat.CLASS)), 'JVM relocation')
        old, new = reference(a.read(H)), b.read(H)
        need(old[:8] == new[:8] and int.from_bytes(new[88:92], 'little') <= 65536-8192, 'format or capacity')
    cp = tools(cache)
    for name, blob in [('reference', old), ('candidate', new)]:
        dex = work/(name+'.dex')
        dex.write_bytes(blob)
        run('java', '-Xmx600m', '-cp', cp, engine.BAK, 'd', '-a', '28', '-j', '3', dex, '-o', work/name)
    path = 'e/e/a/PatchVersion237.smali'
    display = work/'reference'/path
    display.write_text(display.read_text().replace('"2.6.5"', '"'+VERSION+'"'))
    need(engine.census(work/'reference') == engine.census(work/'candidate'), 'non-display drift from dev.1')
    ctrl = (work/'candidate/e/e/a/CacheControl110.smali').read_text()
    flow = ctrl.split('"Content-Range"')[1].split('->mp4Response(')[0]
    need(re.search(r'getFirstHeader.*?move-result-object v2\s+if-eqz v2, (:\w+)\s+'
                   r'invoke-interface \{v2\}, .*?getValue\(\)Ljava/lang/String;\s+move-result-object v2\s+'
                   r'goto (:\w+)\s+\1\s+const/4 v2, 0x0\s+\2\s+'
                   r'invoke-static \{v0, v1, v2, p1, p2\}, Le/e/a/CacheResult265;$', flow, re.S),
         'unsafe nullable Content-Range merge')
    run('java', '-jar', cache/'deps/ecj.jar', '-17', '-nowarn', '-proc:none',
        '-cp', cp, '-d', work, REV/'v2.6.6-dev.2/WideGuard.java')
    for mode, artifact in [('parent', base), ('candidate', candidate)]:
        run('java', '-Xmx1g', '-cp', str(work)+os.pathsep+cp, 'WideGuard', mode, artifact)
    print('PASS exact runtime parity with dev.1 except PatchVersion237, nullable header and wide flow')


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    for flag in ('base', 'candidate', 'cache'):
        parser.add_argument('--'+flag, required=True, type=Path)
    args = parser.parse_args()
    with tempfile.TemporaryDirectory() as folder:
        verify(args.base.resolve(), args.candidate.resolve(), args.cache.resolve(), Path(folder))
