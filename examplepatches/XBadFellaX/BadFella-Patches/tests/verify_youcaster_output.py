"""Verify YouCaster stock XAPK against real Morphe output."""
import argparse
import io
import os
from pathlib import Path
import re
import subprocess
import tempfile
import zipfile


def run(*args):
    result = subprocess.run(list(map(str, args)), text=True, encoding='utf-8',
                            stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    if result.returncode:
        raise RuntimeError(result.stdout)
    return result.stdout


def verify(args):
    root = Path(__file__).resolve().parents[1]
    with zipfile.ZipFile(args.stock) as bundle, zipfile.ZipFile(args.output) as output:
        assert len(output.namelist()) == len(set(output.namelist())), 'Duplicate ZIP entries'
        apks = [zipfile.ZipFile(io.BytesIO(bundle.read(n)))
                for n in bundle.namelist() if n.endswith('.apk')]
        bases = [apk for apk in apks if 'classes.dex' in apk.namelist()]
        assert len(bases) == 1, 'Ambiguous base APK'
        base = bases[0]
        dex = {n for n in base.namelist() if re.fullmatch(r'classes\d*\.dex', n)}
        assert dex == {n for n in output.namelist() if re.fullmatch(r'classes\d*\.dex', n)}
        for apk in apks:
            for name in apk.namelist():
                if name.startswith(('assets/', 'lib/')) and not name.endswith('/'):
                    assert apk.read(name) == output.read(name), 'Unrelated payload changed: ' + name
        with tempfile.TemporaryDirectory(prefix='youcaster-check-') as directory:
            work = Path(directory)
            stock_apk = work / 'stock.apk'
            stock_apk.write_bytes(next(
                bundle.read(n) for n in bundle.namelist()
                if n.endswith('.apk') and 'classes.dex' in zipfile.ZipFile(io.BytesIO(bundle.read(n))).namelist()
            ))
            java_bin = Path(args.java).parent
            cp = f"{work}{os.pathsep}{args.dexlib_jar}"
            run(java_bin / ('javac.exe' if os.name == 'nt' else 'javac'),
                '-cp', args.dexlib_jar, '-d', work,
                root / 'tests/YouCasterDexCheck.java')
            print(run(args.java, '-cp', cp, 'YouCasterDexCheck', stock_apk, args.output).strip())


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('stock', type=Path)
    parser.add_argument('output', type=Path)
    parser.add_argument('--java', required=True)
    parser.add_argument('--dexlib-jar', required=True)
    parser.add_argument('--aapt2', required=False)
    verify(parser.parse_args())


if __name__ == '__main__':
    main()
