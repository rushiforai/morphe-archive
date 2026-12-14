"""Independent delivery gate for the dual-runtime MPP audit profile.

A changed class inventory or executable requires an explicit new review profile.
Do not infer the expected values from the candidate being checked.
"""
from hashlib import sha256
from io import BytesIO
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


# ECJ and Kotlin host classes and the independently checked Android rebuild for dev.4.
EXECUTABLES_242_DEV4 = {
    'classes.dex': '1ed6ed31ef80f74ae1ff24d8c3c526d07a14712fc91ec849a9dfb5daa8386ea5',
    'app/nicoid/patches/LegacyOkHttpPrune262.class': '9b96ceb80f393555ec82c5f598f38ec5c9b2112b39e28b6da411f84e113d2dd8',
    'app/nicoid/patches/LateCastIntegrationKt.class': '82bfe7ea42eeec18f7a2a1ffbd18436e88eb0dcc644921e765fc0f65c02f7edf',
}

EXECUTABLES_242_DEV5 = {
    'classes.dex': 'dacd1cd37e1f4667f5984ea1cf86ceb0c1ca78835dfb6d97770ec23c83ac8657',
    'app/nicoid/patches/LegacyOkHttpPrune262.class': '85ebbfb6e57bcfe7484dec6406a5017d66720dbe284f7e26ee6244184d6c108e',
    'app/nicoid/patches/LateCastIntegrationKt.class': 'c4a05aad0d29c8cf7b4b1e7ce34c598326ee6a592045d888b43811265e63254b',
}

EXECUTABLES_242_DEV9 = {
    'classes.dex': '1e39771dbb85a68cfbc706c3e0d546380d5d56e77948cc1938afcfc802ceaa6d',
    'app/nicoid/patches/LegacyOkHttpPrune262.class': 'eb9d2079cd85fe716f186ea488a5b1a3feefe479178ba3c12088cec041ba3ecd',
    'app/nicoid/patches/LateCastIntegrationKt.class': 'c3d2b09f34e0d84f6b845b795dabd0eace697ee0bb20fafce9f612d4caa8864e',
}


def require(ok, message):
    if not ok:
        raise ValueError(message)


def digest(data):
    return sha256(data).hexdigest()


def requires_profile(version):
    if version in {'2.4.3-dev.1', '2.4.3-dev.2', '2.4.3'}:
        return True
    m = re.fullmatch(r'2\.3\.3-dev\.(\d+)', version)
    return version in {'2.4.1-dev.1', '2.4.1-dev.2', '2.4.1-dev.3', '2.4.1-dev.4', '2.4.1-dev.5', '2.4.1-dev.6', '2.4.1-dev.7', '2.4.1-dev.8', '2.4.1-dev.9', '2.4.1-dev.10', '2.4.1', '2.4.2-dev.1', '2.4.2-dev.2', '2.4.2-dev.3', '2.4.2-dev.4', '2.4.2-dev.5', '2.4.2-dev.6', '2.4.2-dev.7', '2.4.2-dev.8', '2.4.2-dev.9', '2.4.2'} or (m is not None and int(m[1]) >= 13) or version == '2.3.3' or version.startswith('2.3.3-rc.') or version.startswith('2.4.0-rc.') or version == '2.4.0'


def dex_inventory(data, *, forbid_unrelocated_cast_types=False, forbid_test_classes=False):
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
    def read_type(t):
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
        return data[p:end].decode('ascii')

    if forbid_unrelocated_cast_types:
        prefixes = ('Landroidx/', 'Landroid/support/', 'Lkotlin/', 'Lkotlinx/')
        for t in range(nt):
            descriptor = read_type(t).lstrip('[')
            require(not descriptor.startswith(prefixes), 'Unrelocated Cast SDK type: ' + descriptor)
    names = []
    for i in range(nc):
        descriptor = read_type(u32(classes+i*32))
        require(descriptor.startswith('L') and descriptor.endswith(';'), 'Invalid class descriptor')
        if forbid_test_classes:
            require(not descriptor.startswith(('Ljunit/', 'Lorg/junit/', 'Lorg/opentest4j/', 'Lorg/apiguardian/')), 'Test library class in delivery: ' + descriptor)
        names.append(descriptor)
    require(len(set(names)) == nc, 'Duplicate DEX class descriptor')
    return nc, digest(('\n'.join(sorted(names))+'\n').encode('ascii'))


# Derived from the published 2.4.0 Cast parts and the four reviewed player helpers.
LATE_CAST_241 = {
    'entrypoints.dex': (3, '7b89910a5f7f93dc247ac8b529d59c621370cd2f656ec6161305f897732add7a'),
    'sdk-1.dex': (2430, '8347c18cfcc7f13b2d8198125750b87163f3423a1d7dfec66e1c011cab5e2433'),
    'sdk-2.dex': (2451, '5634bca406e77bdfa6967816e1d903d069f16262bc80a543ea0a5c402c01b287'),
    'sdk-3.dex': (2433, 'b44ee77446d5889f78e52db3025d6d9d8ffa840f02946c0c764cd47298f6017c'),
}


def verify_payloads(read, version):
    candidate = version if version in {'2.4.3-dev.1', '2.4.3-dev.2', '2.4.3'} else None
    swipe_cast_candidate = candidate is not None
    if swipe_cast_candidate:
        version = '2.4.2'
    if version in {'2.4.1-dev.1', '2.4.1-dev.2', '2.4.1-dev.3', '2.4.1-dev.4', '2.4.1-dev.5', '2.4.1-dev.6', '2.4.1-dev.7', '2.4.1-dev.8', '2.4.1-dev.9', '2.4.1-dev.10', '2.4.1', '2.4.2-dev.1', '2.4.2-dev.2', '2.4.2-dev.3', '2.4.2-dev.4', '2.4.2-dev.5', '2.4.2-dev.6', '2.4.2-dev.7', '2.4.2-dev.8', '2.4.2-dev.9', '2.4.2'}:
        inventories = dict(INVENTORIES)
        if swipe_cast_candidate:
            inventories['nicoid/method-delta.dex'] = (249, '4ef4b3745352454f16c387bca44873e49a78a0100a14fbc63aba2a3bd7476495')
        if version == '2.4.1-dev.1':
            inventories['nicoid/helpers.mpe'] = (8913, '3dc34c069356ed642e8eb5407c86592fcb29fbcac4b938a3ba497926e6257925')
        executables = {
            "2.4.2-dev.4": EXECUTABLES_242_DEV4,
            "2.4.2-dev.5": EXECUTABLES_242_DEV5,
            "2.4.2-dev.6": EXECUTABLES_242_DEV5,
            "2.4.2-dev.7": EXECUTABLES_242_DEV5,
            "2.4.2-dev.8": EXECUTABLES_242_DEV5,
            "2.4.2-dev.9": EXECUTABLES_242_DEV9,
            "2.4.2": EXECUTABLES_242_DEV9,
        }.get(version, EXECUTABLES_46)
        for name, expected in executables.items():
            require(digest(read(name)) == expected, 'Unreviewed or stale executable: ' + name)
        for name, expected in inventories.items():
            require(dex_inventory(read(name)) == expected, 'Unreviewed class inventory: ' + name)
        if version == '2.4.2-dev.6':
            require(digest(read('nicoid/helpers.mpe')) == '3a9a8b62046b24ff72a75b912782fba90c82e09f6b8fb6e677467315858e27cc', 'Unreviewed dev.6 helper code')
        helper_hash = {
            '2.4.2-dev.7': '776e75301e5775612a66f46f2faff6f7aad98a13b8b63a3456c0216c0b720796',
            '2.4.2-dev.8': '8e0c1cac4c3825c7154447761a9e5c2a6361d5e7db3510f47eb429d1e29c0e0b',
        }.get(version)
        if helper_hash:
            require(digest(read('nicoid/helpers.mpe')) == helper_hash, f'Unreviewed {version} helper code')
            require(digest(read('nicoid/method-delta.dex')) == 'bf3e54780409006830f0d7025843ef600bf2f11fc8528e5004841dc9dfc1d1d1', 'Unreviewed dev.7 patched methods')
        if version in {'2.4.2-dev.9', '2.4.2'}:
            helpers_hash = {'2.4.2-dev.9': 'a7adacf48559a07b459542a1c4afe88320a9a4bf316db22a943a501c73c58dbf', '2.4.2': '360f42298d6c212d107728a29d6c9d4dc985220f2fa66ff0dadff2a002f0fa59'}[version]
            delta_hash = '38a9a0fb89f67f7234a5e856e0d0416df29440a1dce3d45eb39619958b63a91b'
            if swipe_cast_candidate:
                helpers_hash = 'd08a311c55db9164d429b1184ed70a5c8d80376ecc958adce5bb0ba335df56dd'
                delta_hash = '6dc723d1e0453d5e801e92260b9fd5f38d63de3a82f8e859d6a1ccdb5a963e6e'
            if candidate in {'2.4.3-dev.2', '2.4.3'}:
                helpers_hash = '3ca69e84ff6aa9806f2866d5a35f2df0a2e17a2cac04bdf890b3fd308a013d52'
                delta_hash = '55b5d86a5456d2c6350b6c3d9afc42be2eac6dab56c9acc4b1894f6cc91bda2e'
                require(digest(read('nicoid/resources.zip')) == '85ba6eff1d11d447251a7a783e763f9cb4370913628106cbeaf678e3c8357dc7', 'Unreviewed player Back manifest')
            if candidate == '2.4.3':
                helpers_hash = '27f8c65471c13f9a1913e969d7e85fd7a5c983d02f1e369900c47bf21400c9a3'
            require(digest(read('nicoid/helpers.mpe')) == helpers_hash, 'Unreviewed helper code')
            require(digest(read('nicoid/method-delta.dex')) == delta_hash, 'Unreviewed patched methods')
        late_parts = 0
        if version in {'2.4.1-dev.2', '2.4.1-dev.3', '2.4.1-dev.4', '2.4.1-dev.5', '2.4.1-dev.6', '2.4.1-dev.7', '2.4.1-dev.8', '2.4.1-dev.9', '2.4.1-dev.10', '2.4.1', '2.4.2-dev.1', '2.4.2-dev.2', '2.4.2-dev.3', '2.4.2-dev.4', '2.4.2-dev.5', '2.4.2-dev.6', '2.4.2-dev.7', '2.4.2-dev.8', '2.4.2-dev.9', '2.4.2'}:
            with ZipFile(BytesIO(read('nicoid/cast-sdk.zip'))) as late:
                require(late.namelist() == list(LATE_CAST_241), 'Invalid late DEX layout')
                for name, expected in LATE_CAST_241.items():
                    if version == '2.4.1-dev.5' and name == 'sdk-3.dex':
                        expected = (2433, '60c6a4e372cc91a0be24b2a2b2c5e4e9a94608253c30c19c95890d29d0f75885')
                    if version in {'2.4.1-dev.6', '2.4.1-dev.7', '2.4.1-dev.8', '2.4.1-dev.9', '2.4.1-dev.10', '2.4.1', '2.4.2-dev.1', '2.4.2-dev.2', '2.4.2-dev.3', '2.4.2-dev.4', '2.4.2-dev.5', '2.4.2-dev.6', '2.4.2-dev.7', '2.4.2-dev.8', '2.4.2-dev.9', '2.4.2'} and name == 'sdk-3.dex':
                        expected = (2434, '058be9e2bf94cf256049b2e3620cc271ef088ac1044150a8f5b84b98b837f6a5')
                    if version in {'2.4.1-dev.8', '2.4.1-dev.9', '2.4.1-dev.10', '2.4.1', '2.4.2-dev.1', '2.4.2-dev.2', '2.4.2-dev.3', '2.4.2-dev.4', '2.4.2-dev.5', '2.4.2-dev.6', '2.4.2-dev.7', '2.4.2-dev.8', '2.4.2-dev.9', '2.4.2'} and name == 'sdk-3.dex':
                        expected = (2437, '273053584042d4f1238a1e5561c91eb3f9a3bab5e55158ac21be947c4dd79455')
                    if version in {'2.4.2-dev.1', '2.4.2-dev.2', '2.4.2-dev.3', '2.4.2-dev.4', '2.4.2-dev.5', '2.4.2-dev.6', '2.4.2-dev.7', '2.4.2-dev.8', '2.4.2-dev.9', '2.4.2'} and name == 'sdk-3.dex':
                        expected = (2439, '6fe75e77d9ef3bba3d3df51eefe5c8a90423585e0f6ce8e349dd6d1729ffe11d')
                    if version == '2.4.2-dev.6' and name == 'sdk-3.dex':
                        expected = (2442, '9b15203ae534e77f57242580c746b77b075e96ef14597a96e1be13dc329afc89')
                        require(digest(late.read(name)) == '3e1ac494242d85e189f964b3b0f36049c821a50eba0b6307d80fc9cf95d72d08', 'Unreviewed dev.6 Cast code')
                    if version in {'2.4.2-dev.7', '2.4.2-dev.8'}:
                        if name == 'entrypoints.dex':
                            require(digest(late.read(name)) == 'fa5a169b23daf4119c4823dbf8fb0750f54062a4a7349fe1f77058d6f2625b77', 'Unreviewed dev.7 Cast entrypoints')
                        if name == 'sdk-3.dex':
                            expected = (2444, '8474979900ab9c97ff1675e503334df874fd3d60e4d8eca9715970a24118eaef')
                            sdk_hash = {
                                '2.4.2-dev.7': 'f91f2a8066e5fb01d228df83f820fcfea5fc407272069e49eeff9fe94c74f71f',
                                '2.4.2-dev.8': '72a6eba176c420ebc49626bc14b729b89ae7f17dbc67cca1f66531f1023c1edd',
                            }[version]
                            require(digest(late.read(name)) == sdk_hash, f'Unreviewed {version} Cast code')
                    if version in {'2.4.2-dev.9', '2.4.2'}:
                        if swipe_cast_candidate and name == 'sdk-1.dex':
                            require(digest(late.read(name)) == '0903c755491fbb96da5d3372f203c097be360391f1d089f22eadf930e89467af', 'Unreviewed Cast options code')
                        if name == 'entrypoints.dex':
                            require(digest(late.read(name)) == '47b20dccb15d9ab3237ba33d3eb6a6d3f2e71ad804c56b064c51231e30ad509e', 'Unreviewed dev.9 Cast entrypoints')
                        if name == 'sdk-3.dex':
                            expected = (2446, '34418656680fec23127bf9bde4b9f0b0f2cdac4bfbfc17e21b703ffab1eea290')
                            expected_hash = '59ffbc569c20b450ebfc1588f3349dbec7501df813709fd43ca597f35b42442e'
                            if candidate in {'2.4.3-dev.2', '2.4.3'}:
                                expected = (2447, 'e379f50f68d33a387b0712fa8b3e32cce47aaf96caa6ba49ecaef26cf92359f0')
                                expected_hash = 'af5a0f225c23407a48e59231acbde279459076de89c487f00311f9de28810627'
                            require(digest(late.read(name)) == expected_hash, 'Unreviewed SDK payload')
                    check_types = version in {'2.4.1-dev.3', '2.4.1-dev.4', '2.4.1-dev.5', '2.4.1-dev.6', '2.4.1-dev.7', '2.4.1-dev.8', '2.4.1-dev.9', '2.4.1-dev.10', '2.4.1', '2.4.2-dev.1', '2.4.2-dev.2', '2.4.2-dev.3', '2.4.2-dev.4', '2.4.2-dev.5', '2.4.2-dev.6', '2.4.2-dev.7', '2.4.2-dev.8', '2.4.2-dev.9', '2.4.2'} and name != 'entrypoints.dex'
                    require(dex_inventory(late.read(name), forbid_unrelocated_cast_types=check_types) == expected,
                            'Unreviewed late class inventory: ' + name)
                late_parts = len(LATE_CAST_241)
        return {'profile': candidate or version, 'executables': len(executables), 'inventories': len(inventories) + late_parts}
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
