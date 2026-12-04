"""Independent delivery gate for the dual-runtime MPP audit profile.

A changed class inventory or executable requires an explicit new review profile.
Do not infer the expected values from the candidate being checked.
"""
from hashlib import sha256
from struct import unpack_from
from zipfile import ZipFile
import re

# Exact device-reviewed dev.13 executables (not generated expectations).
EXECUTABLES = {
    'classes.dex': '89bae97e8e3b45439e7c888253ef3817bfdb70f83b6ae87eb0b9d39f684a9894',
    'app/nicoid/patches/LegacyOkHttpPrune262.class': '2da906ccc063e15bb22df1c3d0d35caa5cc697d755913f3cb6cda251e9fc45ca',
    'app/nicoid/patches/LateCastIntegrationKt.class': 'c874bf122f408137099be87bec7e01ec69cb8beb28003eabb44c876ef72825ff',
}
INVENTORIES = {
    'classes.dex': (29, '14a535ec69b721b3344c6e4cc142476301466d009b3b8af051801901347fec75'),
    'nicoid/helpers.mpe': (8909, 'a05fc9e5e6429ee9bc51a4612922b57525966e432599135eb12e054aba245461'),
    'nicoid/method-delta.dex': (248, '9e8f3bf6099587a31f32aad59827baa1826dc6f4ec46ce76d2ea695c152265a2'),
}
PROFILE_VERSIONS = {'2.3.3-dev.13', '2.3.3-dev.14', '2.3.3-dev.15', '2.3.3-dev.16', '2.3.3-dev.17', '2.3.3-dev.18', '2.3.3-dev.19', '2.3.3-dev.20', '2.3.3-dev.21', '2.3.3-dev.22', '2.3.3-dev.23', '2.3.3-dev.24', '2.3.3-dev.25', '2.3.3-dev.26'}


# CI 47130192392, user-confirmed on Manager 2.10.2 / Patcher 2.8.2.
EXECUTABLES_27 = dict(EXECUTABLES, **{
    'classes.dex': '0bbbd86d79877a6d90d1930793601a13ef6393745c10ea71e16bc27ce10a6413',
    'app/nicoid/patches/LegacyOkHttpPrune262.class': 'b96894e2498a485edfa824072f8325e4c613a6e305e6f382823f281ccaaa7d74',
})

# Device-accepted dev.29 host policy, also unchanged in dev.30 UI-only candidate.
EXECUTABLES_29 = dict(EXECUTABLES, **{
    'classes.dex': '18a44059ed27d09745e1a2bad3423493b8eff7e2f405b9dfb50844238a474d07',
    'app/nicoid/patches/LegacyOkHttpPrune262.class': '3a620143f5f18c1b5defcfa93a2f16fac4b80df0648b9703166782440874be8c',
})
# Independently computed from exact dev.45 host inputs and bounded branch edits.
EXECUTABLES_46 = dict(EXECUTABLES_29, **{
    'classes.dex': 'd0e16ad8fbd2d18757aad25f641f37eb0134cda8dba90be0b64be507a425c754',
    'app/nicoid/patches/LegacyOkHttpPrune262.class': '4a0151ae41558016c571e7e65ce06e5e2345c367db46fe533acf175271ec5dac',
})

def require(ok, message):
    if not ok:
        raise ValueError(message)


def digest(data):
    return sha256(data).hexdigest()


def requires_profile(version):
    m = re.fullmatch(r'2\.3\.3-dev\.(\d+)', version)
    return (m is not None and int(m[1]) >= 13) or version == '2.3.3' or version.startswith('2.3.3-rc.') or version.startswith('2.4.0-rc.') or version == '2.4.0'


def dex_inventory(data):
    require(len(data) >= 112 and data[:4] == b'dex\n' and data[7] == 0, 'Invalid DEX')
    def u32(offset):
        require(0 <= offset <= len(data)-4, 'DEX offset outside file')
        return unpack_from('<I', data, offset)[0]
    require(u32(32) == len(data) and u32(40) == 0x12345678, 'Invalid DEX size/endianness')
    def table(header, width):
        count, offset = u32(header), u32(header+4)
        require(0 < count and 112 <= offset and offset + count*width <= len(data), 'Invalid DEX table')
        return count, offset
    ns, strings = table(56, 4)
    nt, types = table(64, 4)
    nc, classes = table(96, 32)
    names = []
    for i in range(nc):
        t = u32(classes+i*32)
        require(t < nt, 'Invalid DEX class type')
        s = u32(types+t*4)
        require(s < ns, 'Invalid DEX type string')
        p = u32(strings+s*4)
        require(112 <= p < len(data), 'Invalid DEX string offset')
        for _ in range(5):
            require(p < len(data), 'Truncated DEX string length')
            v = data[p]; p += 1
            if v < 128:
                break
        else:
            raise ValueError('Invalid DEX string length')
        end = data.find(b'\0', p)
        require(end >= p, 'Unterminated DEX string')
        descriptor = data[p:end].decode('ascii')
        require(descriptor.startswith('L') and descriptor.endswith(';'), 'Invalid class descriptor')
        names.append(descriptor)
    require(len(set(names)) == nc, 'Duplicate DEX class descriptor')
    return nc, digest(('\n'.join(sorted(names))+'\n').encode('ascii'))


def verify_payloads(read, version):
    require(version in {'2.3.3-dev.46','2.3.3-dev.47','2.3.3-dev.48','2.3.3-dev.49','2.3.3-dev.50','2.3.3-dev.51','2.3.3-dev.52','2.3.3-dev.53','2.4.0-rc.1','2.4.0'} or version in PROFILE_VERSIONS or version in {'2.3.3-dev.27','2.3.3-dev.29','2.3.3-dev.30','2.3.3-dev.31','2.3.3-dev.32','2.3.3-dev.33','2.3.3-dev.34','2.3.3-dev.35','2.3.3-dev.36','2.3.3-dev.37','2.3.3-dev.38','2.3.3-dev.39','2.3.3-dev.40','2.3.3-dev.41','2.3.3-dev.42','2.3.3-dev.43','2.3.3-dev.44','2.3.3-dev.45'}, 'No reviewed dual-runtime inventory profile for '+version)
    executables = EXECUTABLES_46 if version in {'2.3.3-dev.46','2.3.3-dev.47','2.3.3-dev.48','2.3.3-dev.49','2.3.3-dev.50','2.3.3-dev.51','2.3.3-dev.52','2.3.3-dev.53','2.4.0-rc.1','2.4.0'} else EXECUTABLES_29 if version in {'2.3.3-dev.29','2.3.3-dev.30','2.3.3-dev.31','2.3.3-dev.32','2.3.3-dev.33','2.3.3-dev.34','2.3.3-dev.35','2.3.3-dev.36','2.3.3-dev.37','2.3.3-dev.38','2.3.3-dev.39','2.3.3-dev.40','2.3.3-dev.41','2.3.3-dev.42','2.3.3-dev.43','2.3.3-dev.44','2.3.3-dev.45'} else EXECUTABLES_27 if version == '2.3.3-dev.27' else EXECUTABLES
    for name, expected in executables.items():
        require(digest(read(name)) == expected, 'Unreviewed or stale executable: '+name)
    for name, expected in INVENTORIES.items():
        require(dex_inventory(read(name)) == expected, 'Unreviewed class inventory: '+name)
    return {'profile': 'metadata-compatible-dev.46' if version in {'2.3.3-dev.46','2.3.3-dev.47','2.3.3-dev.48','2.3.3-dev.49','2.3.3-dev.50','2.3.3-dev.51','2.3.3-dev.52','2.3.3-dev.53','2.4.0-rc.1','2.4.0'} else 'device-reviewed-dev.29' if version in {'2.3.3-dev.29','2.3.3-dev.30','2.3.3-dev.31','2.3.3-dev.32','2.3.3-dev.33','2.3.3-dev.34','2.3.3-dev.35','2.3.3-dev.36','2.3.3-dev.37','2.3.3-dev.38','2.3.3-dev.39','2.3.3-dev.40','2.3.3-dev.41','2.3.3-dev.42','2.3.3-dev.43','2.3.3-dev.44','2.3.3-dev.45'} else 'device-reviewed-dev.27' if version == '2.3.3-dev.27' else 'device-reviewed-dev.13', 'executables': len(executables), 'inventories': len(INVENTORIES)}


def verify_bundle(bundle, version):
    names = bundle.namelist()
    require(len(names) == len(set(names)), 'Duplicate MPP members')
    return verify_payloads(bundle.read, version)


def regression(bundle, version):
    """Negative controls using the actual generated MPP, not fabricated DEX tables."""
    verify_bundle(bundle, version)
    for name in EXECUTABLES:
        data = bundle.read(name)
        def read(n):
            return data[:-1] + bytes([data[-1]^1]) if n == name else bundle.read(n)
        try:
            verify_payloads(read, version)
        except ValueError as e:
            require(str(e) == 'Unreviewed or stale executable: '+name, 'Wrong rejection: '+str(e))
        else:
            raise AssertionError('Modified executable accepted: '+name)
    try:
        verify_payloads(lambda n: bundle.read('nicoid/method-delta.dex') if n == 'nicoid/helpers.mpe' else bundle.read(n), version)
    except ValueError as e:
        require(str(e) == 'Unreviewed class inventory: nicoid/helpers.mpe', 'Wrong inventory rejection')
    else:
        raise AssertionError('Wrong helper inventory accepted')
    try:
        verify_payloads(bundle.read, '2.3.3-dev.999')
    except ValueError as e:
        require(str(e).startswith('No reviewed dual-runtime inventory profile'), 'Wrong profile rejection')
    else:
        raise AssertionError('Unknown profile accepted')
    return 5


if __name__ == '__main__':
    import sys
    with ZipFile(sys.argv[1]) as bundle:
        print('PASS dual-runtime delivery gate', verify_bundle(bundle, sys.argv[2]))
        print('PASS negative controls:', regression(bundle, sys.argv[2]))
