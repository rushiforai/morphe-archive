"""Require every TickTick patch to reject a stock split set missing native libraries."""
import argparse
import json
from pathlib import Path
import subprocess
from zipfile import ZipFile, ZIP_STORED


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--bundle', type=Path, required=True)
    parser.add_argument('--stock', type=Path, required=True)
    parser.add_argument('--java', required=True)
    parser.add_argument('--morphe', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=False)
    incomplete = args.output / 'missing-native.apks'
    with ZipFile(args.stock) as stock, ZipFile(incomplete, 'x', ZIP_STORED) as output:
        removed = 0
        for name in stock.namelist():
            if name.endswith('.apk') and any(abi in name for abi in ('arm64_v8a', 'armeabi_v7a', 'x86')):
                removed += 1
                continue
            output.writestr(name, stock.read(name))
        assert removed, 'The test fixture must contain a separate native-library split'
    for index, patch in enumerate(('TickTick Premium', 'Restore notifications',
                                   'Restore reminder alarms', 'Disable analytics collection')):
        result_path = args.output / f'{index}.json'
        output_path = args.output / f'{index}.apk'
        result = subprocess.run([
            args.java, '-Xmx3g', '-jar', str(args.morphe), 'patch',
            '-p', str(args.bundle), '--exclusive', '--enable', patch,
            '--validate', '--unsigned', '-o', str(output_path), '-r', str(result_path),
            str(incomplete),
        ], capture_output=True, text=True, encoding='utf-8', errors='replace', timeout=300)
        log = result.stdout + result.stderr
        (args.output / f'{index}.log').write_text(log, encoding='utf-8')
        report = json.loads(result_path.read_text())
        assert not report['success'], f'{patch} accepted an incomplete input'
        assert not output_path.exists(), f'{patch} produced an unusable APK'
        assert 'missing libmmkv.so' in log and 'complete stock' in log, log[-3000:]
        print(f'PASS: {patch} rejects missing native libraries')


if __name__ == '__main__':
    main()
