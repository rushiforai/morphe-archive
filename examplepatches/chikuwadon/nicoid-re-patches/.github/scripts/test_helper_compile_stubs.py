"""Membership and emitted order of InnerClasses, including synthetic and nested names."""
import io
from pathlib import Path
import struct
import subprocess
import sys
import tempfile
import unittest
import zipfile

ROOT = Path(__file__).resolve().parents[2]

def inner_classes(blob):
    stream = io.BytesIO(blob)
    def u2():
        return struct.unpack('>H', stream.read(2))[0]
    def u4():
        return struct.unpack('>I', stream.read(4))[0]
    assert u4() == 0xcafebabe
    u2(); u2()
    pool = [None]
    for _ in range(u2() - 1):
        kind = stream.read(1)
        if kind == b'\1':
            pool.append(stream.read(u2()).decode())
        elif kind == b'\7':
            pool.append(u2())
        else:
            raise AssertionError(('unexpected symbolic stub constant type', kind))
    u2(); u2(); u2()
    for _ in range(u2()):
        u2()
    for _ in range(2):
        for _ in range(u2()):
            u2(); u2(); u2()
            for _ in range(u2()):
                u2(); stream.seek(u4(), 1)
    entries = []
    for _ in range(u2()):
        name, n = pool[u2()], u4()
        if name != 'InnerClasses':
            stream.seek(n, 1); continue
        for _ in range(u2()):
            child, outer, simple, flags = u2(), u2(), u2(), u2()
            entries.append((pool[pool[child]], pool[pool[outer]], pool[simple], flags))
    return entries

def exercise(emitter, wrapper):
    # Keep every historic verifiable invocation, including the literal interface flag fix.
    declared = ['O', 'O$Child', 'O$1', 'O$Child$Nested', 'O$NestedInterface',
                'O$Child$1', 'O$17$Inner', 'Foreign$MissingOuter', 'Plain',
                'O$日本語']
    with tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp); smali = root / 'smali'; smali.mkdir()
        for name in declared:
            flags = ' public interface abstract' if name.endswith('Interface') else ' public'
            (smali / (name + '.smali')).write_text('.class' + flags + ' Lfixture/' + name + ';\n.super Ljava/lang/Object;\n')
        for legacy in (False, True):
            target = root / f'{legacy}.jar'
            command = [sys.executable, '-B', str(emitter), str(smali), str(target)]
            if legacy:
                command.insert(2, str(wrapper))
            subprocess.run(command, check=True, stdout=subprocess.DEVNULL)
            with zipfile.ZipFile(target) as jar:
                if jar.testzip() is not None:
                    raise AssertionError('invalid stub jar')
                actual = [name[:-6] for name in jar.namelist()]
                assert {n for n in actual} == {'fixture/' + n for n in declared}
                for parent in actual:
                    expected = []
                    # This reference deliberately retains the old complete scan over
                    # input order. The implementation uses the new owner→entries index.
                    for child in actual:
                        outer, sep, simple = child.rpartition('$')
                        if sep and simple.isidentifier() and (child == parent or outer == parent):
                            flags = 9 | (0x600 if legacy and child.endswith('Interface') else 0)
                            expected.append((child, outer, simple, flags))
                    assert inner_classes(jar.read(parent + '.class')) == expected, (legacy, parent)

class StubCompatibilityTest(unittest.TestCase):
    def test_inner_class_owner_order_and_flags(self):
        exercise(ROOT / 'porting/tools/helper_compile_stubs.py',
                 ROOT / 'porting/revisions/v2.6.5-dev.12/compile_abi.py')

if __name__ == '__main__':
    unittest.main()
