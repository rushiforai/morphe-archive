"""Exercise the actual CLI on a small archive made with the candidate's real manager DEX."""
import subprocess
import sys
import tempfile
import warnings
from pathlib import Path
from zipfile import ZipFile, ZIP_STORED

ROOT = Path(__file__).resolve().parents[2]
VERIFY = ROOT / '.github/scripts/verify_android_mpp.py'


def main(candidate, version):
    with ZipFile(candidate) as source:
        dex = source.read('classes.dex')
    manifest = ('Manifest-Version: 1.0\r\nVersion: '+version+'\r\n').encode('ascii')
    rows = [('classes.dex', dex), ('nicoid/helpers.mpe', dex), ('nicoid/method-delta.dex', dex),
            ('probe.data', b'probe-for-crc-check'), ('META-INF/MANIFEST.MF', manifest)]
    with tempfile.TemporaryDirectory() as tmp:
        p = Path(tmp)/'probe.mpp'
        def run(replace=None, remove=None, append=None, corrupt=False, error=None):
            with warnings.catch_warnings(), ZipFile(p, 'w', compression=ZIP_STORED) as z:
                warnings.simplefilter('ignore', UserWarning)
                for n, data in rows:
                    if n != remove:
                        z.writestr(n, (replace or {}).get(n, data))
                if append:
                    z.writestr(*append)
            if corrupt:
                b = p.read_bytes()
                assert b.count(b'probe-for-crc-check') == 1
                p.write_bytes(b.replace(b'probe-for-crc-check', b'Probe-for-crc-check'))
            cp = subprocess.run([sys.executable, str(VERIFY), str(p), version],
                                stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
            if error is None:
                assert cp.returncode == 0, cp.stderr
            else:
                assert cp.returncode != 0 and error in cp.stderr, (error, cp.stderr)
        run()
        run(remove='nicoid/method-delta.dex', error='Missing native method')
        run(append=rows[1], error='Duplicate')
        run(corrupt=True, error='Invalid MPP ZIP')
        for n in ('classes.dex', 'nicoid/helpers.mpe'):
            for index, err in ((8, 'checksum'), (-1, 'signature')):
                b = bytearray(dex); b[index] ^= 1
                run(replace={n:b}, error=err)
        run(replace={'classes.dex': b'dex\n039\x00'+dex[8:]}, error='DEX 038')
        for bad in (manifest.replace(b'Version: '+version.encode('ascii'), b'Patcher-Version: '+version.encode('ascii')),
                    manifest.rstrip()+b'1\r\n', manifest + b'Version: '+version.encode()+b'\n'):
            run(replace={rows[-1][0]: bad}, error='manifest version')
    print('PASS: private MPP exact manifest, omitted/duplicate entries, ZIP CRC, DEX checksum/signature and 038 controls')


if __name__ == '__main__':
    main(Path(sys.argv[1]), sys.argv[2])
