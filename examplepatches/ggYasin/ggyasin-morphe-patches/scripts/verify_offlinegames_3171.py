"""Independent 3.17.1 (3483) ARM64 verifier; called by verify_offlinegames.py.

The native-only entry point accepts extracted REAL libraries, never a synthetic
APK. Full verification additionally requires the rebuilt APK's strict loader,
DEX hooks, metadata identity, and final manifest. Engine/JNI calls are stubbed.
"""
import argparse
import hashlib
from pathlib import Path
import struct
import zipfile

from androguard.core.dex import DEX
from unicorn import Uc, UC_ARCH_ARM64, UC_MODE_ARM, UC_HOOK_CODE
from unicorn import arm64_const as reg
from offlinegames_il2cpp import Elf64, map_methods
from verify_offlinegames import check, original_library, MANIFEST

LIBRARY = 'lib/arm64-v8a/libil2cpp.so'
METADATA = 'assets/bin/Data/Managed/Metadata/global-metadata.dat'
HASH = '73e7217167fc1c192d47c8d358f25bc673dedfc2b8295fa7f1af8c7b17dfe836'
METADATA_HASH = '8b5c345f41a7b5be20bb332a463e9d00f0068dbef8a44b17fd28903491628ed1'
UNITY_HASH = '8314309e83b5fbe1deb3c5baea12c6c42099e8eed77ceb22006a9de30590a7b2'
# Independent verifier expectations, not parsed from the Kotlin source.
EDITS = {
    0x1B353A8: ('00010036', '40000014'),
    0x1622610: ('fe57bea9', 'c0035fd6'),
    0x192A90C: ('e1d79f1a', 'e1031f2a'),
    0x192A928: ('e1179f1a', '21008052'),
    0x192B128: ('081040b9', 'e8031f2a'),
    0x192B03C: ('fe0f1ef8', 'eeffff17'),
}
STARTUP = {
    0x1608C9C: ('0a010054', '08000014'),
    0x16095D8: ('60260036', '33010014'),
    0x1609DB8: ('75090036', '1f2003d5'),
    0x1625D14: ('fe0f1ff8e0031faa96e90f94', '200080d200f0e7f2c0035fd6'),
}
SAVE_ME = {
    0x18EA660: ('a8010034', '0d000014'),
    0x1A91730: ('606a41f9', '16000014'),
    0x1A91A14: ('006841f9', '0f000014'),
}


def validate_native(original, patched, startup, ad_edits=True, save_me=False):
    check(len(original) == 67_416_280 and hashlib.sha256(original).hexdigest() == HASH,
          '3.17.1 original native identity')
    expected = bytearray(original)
    selected = (EDITS if ad_edits else {}) | (STARTUP if startup else {}) | (SAVE_ME if save_me else {})
    for offset, (stock, replacement) in (EDITS | STARTUP | SAVE_ME).items():
        end = offset + len(bytes.fromhex(stock))
        check(original[offset:end] == bytes.fromhex(stock), f'3.17.1 original instruction {offset:#x}')
        if offset in selected:
            expected[offset:end] = bytes.fromhex(replacement)
    check(patched == bytes(expected), '3.17.1 entire native image equals exactly selected edits')
    check(patched[0x192AFF4:0x192B03C] == original[0x192AFF4:0x192B03C],
          '3.17.1 ClosePressed reward callback byte-identical')
    # showHouseAd, cb and ShowRV closures are all outside the edit sites.
    check(patched[0x1C02E80:0x1C0306C + 0x200] == original[0x1C02E80:0x1C0306C + 0x200],
          '3.17.1 existing house/reward closures remain byte-identical')
    return selected


def validate_mapping(metadata, original):
    check(hashlib.sha256(metadata).hexdigest() == METADATA_HASH, '3.17.1 metadata identity')
    mapped = map_methods(metadata, original)
    check(mapped['method_count'] == 40581 and len(mapped['methods']) == 40581,
          'Assembly-CSharp independently mapped all 40581 method-token RIDs')
    expected = {
        '0x06000abd': ('HouseAdPopupView', 'Open', 0x192E788),
        '0x06000ac3': ('HouseAdPopupView', 'ClosePressed', 0x192EFF4),
        '0x06000ac4': ('HouseAdPopupView', 'OpenStorePage', 0x192F03C),
        '0x06000ac9': ('HouseAdPopupView/<>c__DisplayClass14_0', '<Open>b__0', 0x192F114),
        '0x06000acc': ('HouseAdPopupView/<CountDownCo>d__19', 'MoveNext', 0x192F15C),
        '0x0600115b': ('GameViewExt', 'ShowRewardedAd', 0x1B391D8),
        '0x06001180': ('GameViewExt/<>c__DisplayClass198_0', '<ShowRewardedAd>g__showHouseAd|3', 0x1C0706C),
        '0x06002507': ('LoaderView/<InitializeFirebaseCo>d__48', 'MoveNext', 0x160CA04),
        '0x0600250d': ('LoaderView/<LoadCo>d__45', 'MoveNext', 0x160CDC8),
        '0x0600273e': ('UMPManager', 'get_consentInformationUpdateTimeoutSeconds', 0x1629D14),
        '0x0600274b': ('UMPManager/<>c__DisplayClass21_1', '<ShowOnStartCo>b__4', 0x162A6D4),
        '0x0600274e': ('UMPManager/<ShowOnStartCo>d__21', 'MoveNext', 0x162A73C),
        '0x0600540f': ('JumpController', 'SubmitGameOver', 0x18EE61C),
        '0x06006b05': ('MatchingNumbersController', 'CanShowSaveMePopup', 0x1A95700),
        '0x06006b0a': ('MatchingNumbersController', 'CompleteSaveMeRescue', 0x1A95A0C),
        '0x06002700': ('ApplovinRewardedAd', 'LoadMaxSdkAd', 0x1626610),
    }
    rows = {r['token']: r for r in mapped['methods']}
    for token, (owner, name, address) in expected.items():
        row = rows[token]
        check(row['type'].endswith('.' + owner) and row['method'] == name and row['va'] == address
              and row['offset'] == address - 0x4000, f'3.17.1 mapped {owner}.{name} {token}')
    return mapped


def emulator(data):
    elf = Elf64(data)
    u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
    end = max(va + mem for typ, _, _, va, _, _, mem, _ in elf.segments if typ == 1)
    u.mem_map(0, (end + 0xfff) & ~0xfff)
    for typ, _, off, va, _, size, _, _ in elf.segments:
        if typ == 1:
            u.mem_write(va, data[off:off + size])
    for address, addend in elf.relocations.items():
        u.mem_write(address, struct.pack('<Q', addend))
    u.mem_map(0x10000000, 0x10000)
    u.reg_write(reg.UC_ARM64_REG_SP, 0x10007000)
    return u


def verify_consent_timeout(u):
    # Exercise the nullable ABI at the call site and the real WaitUntil predicate.
    outer, inner, delegate = 0x10001000, 0x10001100, 0x10001200
    u.reg_write(reg.UC_ARM64_REG_X19, outer)
    u.emu_start(0x162A9CC, 0x162A9E0, count=10)
    value = u.mem_read(outer + 0x38, 8)
    check(u.reg_read(reg.UC_ARM64_REG_PC) == 0x162A9E0 and
          struct.unpack('<If', value) == (1, 1.0), 'UMP selects the one-second timeout, never unbounded WaitUntil')
    u.mem_write(outer + 0x10, bytes(value[4:]))
    u.mem_write(outer + 0x18, struct.pack('<Q', inner))
    u.mem_write(inner + 0x18, struct.pack('<Qf', delegate, 4.0))
    u.mem_write(delegate + 0x18, struct.pack('<Q', 0x162A624))  # actual result != pending predicate
    u.mem_write(delegate + 0x40, struct.pack('<Q', inner))

    def clock(uc, address, size, _):
        uc.reg_write(reg.UC_ARM64_REG_S0, struct.unpack('<I', struct.pack('<f', now))[0])
        uc.reg_write(reg.UC_ARM64_REG_PC, uc.reg_read(reg.UC_ARM64_REG_LR))

    handle = u.hook_add(UC_HOOK_CODE, clock, begin=0x3A0C418, end=0x3A0C418)
    for result, now, done in ((0, 4.9, 0), (0, 5.0, 1), (0, 60., 1), (1, 4.1, 1), (2, 4.1, 1)):
        u.mem_write(inner + 0x10, struct.pack('<I', result))
        u.reg_write(reg.UC_ARM64_REG_LR, 0x10008000)
        u.reg_write(reg.UC_ARM64_REG_X0, outer)
        u.emu_start(0x162A6D4, 0x10008000, count=50)
        check(u.reg_read(reg.UC_ARM64_REG_PC) == 0x10008000 and
              u.reg_read(reg.UC_ARM64_REG_X0) == done, f'UMP result={result}, time={now}, done={done}')
    u.hook_del(handle)


def verify_save_me(u, patched):
    player, settings, board = 0x10002000, 0x10002400, 0x10002500
    pc, x0, x19 = reg.UC_ARM64_REG_PC, reg.UC_ARM64_REG_X0, reg.UC_ARM64_REG_X19
    for mode, count in ((0, 0), (1, 0), (1, 1), (1, 20), (2, 20)):
        u.mem_write(player + 0x264, struct.pack('<II', mode, count))
        u.reg_write(x19, player)
        offer = mode == 2 or (mode == 1 and (patched or not count))
        target = 0x18EE694 if offer else 0x18EE664
        u.emu_start(0x18EE648, target, count=7)
        check(u.reg_read(pc) == target, f'Jump patched={patched}, mode={mode}, count={count}, offer={offer}')

    # Stub only configuration getters and board-specific legality tests.
    def stub(uc, address, size, _):
        uc.reg_write(x0, {0x1A8F9EC: mode, 0x1A8FA38: rescue_type}.get(address, legal))
        uc.reg_write(pc, uc.reg_read(reg.UC_ARM64_REG_LR))

    handles = [u.hook_add(UC_HOOK_CODE, stub, begin=a, end=a)
               for a in (0x1A8F9EC, 0x1A8FA38, 0x1A89AF0, 0x1A8C750)]
    u.mem_write(player + 0x2d0, struct.pack('<Q', settings))
    u.mem_write(player + 0x250, struct.pack('<Q', board))
    for mode, loss, legal, stage, session in (
            (5, 3, 1, 0, 0), (5, 3, 1, 0, 3), (6, 3, 1, 1, 0), (5, 3, 1, 3, 15),
            (5, 3, 0, 0, 0), (5, 2, 1, 0, 0), (4, 3, 1, 0, 0)):
        rescue_type = 3 if mode == 6 else 1
        u.mem_write(board + 0xb0, struct.pack('<I', loss))
        counts = struct.pack('<II', stage, session)
        u.mem_write(player + 0x2c8, counts)
        u.reg_write(x0, player)
        u.reg_write(reg.UC_ARM64_REG_LR, 0x10008000)
        u.emu_start(0x1A95700, 0x10008000, count=160)
        offer = mode >= 5 and loss == 3 and legal and (patched or (stage == 0 and session < 3))
        check(u.reg_read(pc) == 0x10008000 and u.reg_read(x0) == offer,
              f'Matching Numbers patched={patched}, mode={mode}, loss={loss}, legal={legal}, '
              f'counts={stage}/{session}, offer={bool(offer)}')
        if patched and offer:
            u.reg_write(x19, player)
            u.emu_start(0x1A95A14, 0x1A95A50, count=1)
            check(u.reg_read(pc) == 0x1A95A50 and u.mem_read(player + 0x2c8, 8) == counts,
                  'Common rescue cleanup reached without overflowing packed counts')
    for handle in handles:
        u.hook_del(handle)


def execute(original, patched, startup, ad_edits=True, save_me=False):
    u = emulator(patched)
    base, wrapper, button, callback, state = [0x10000000 + i * 0x100 for i in range(5)]
    calls, logs, rewards, closes = [], [], [], []

    def word(address, value):
        u.mem_write(address, struct.pack('<I', value))

    def pointer(address, value):
        u.mem_write(address, struct.pack('<Q', value))

    def hook(uc, address, size, _):
        if address == 0x3A07018:
            calls.append((uc.reg_read(reg.UC_ARM64_REG_X0), uc.reg_read(reg.UC_ARM64_REG_X1)))
        elif address == 0x160A698:
            logs.append(address)
        elif address == 0x10009000:
            rewards.append((uc.reg_read(reg.UC_ARM64_REG_X0), uc.reg_read(reg.UC_ARM64_REG_X1)))
        elif address == 0x15E5AB0:
            closes.append(uc.reg_read(reg.UC_ARM64_REG_X0))
        elif address == 0x3AB5B9C:
            uc.reg_write(reg.UC_ARM64_REG_X0, 0x12345678)
        elif address == 0x13DC660:
            raise AssertionError('Unexpected null-reference path')
        else:
            return
        uc.reg_write(reg.UC_ARM64_REG_PC, uc.reg_read(reg.UC_ARM64_REG_LR))

    u.hook_add(UC_HOOK_CODE, hook)
    pointer(base + 0x70, wrapper)
    pointer(base + 0x80, button)
    if ad_edits:
        for counter in (0, 1, 3, 15, 60):
            word(base + 0x98, counter)
            u.reg_write(reg.UC_ARM64_REG_X19, base)
            calls.clear()
            u.emu_start(0x192E8F8, 0x192E930, count=100)
            check(calls == [(wrapper, 0), (button, 1)], f'3.17.1 Open counter={counter}: timer hidden and close visible')
        word(callback + 0x10, 15)
        u.reg_write(reg.UC_ARM64_REG_X0, callback)
        u.emu_start(0x192F128, 0x192F12C, count=1)
        u.reg_write(reg.UC_ARM64_REG_X19, base + 0xa0)
        u.emu_start(0x192F138, 0x192F13C, count=1)
        check(struct.unpack('<I', u.mem_read(base + 0x98, 4))[0] == 0, '3.17.1 real counter store writes zero')
        word(state + 0x10, 0)
        pointer(state + 0x20, base)
        u.reg_write(reg.UC_ARM64_REG_X19, state)
        u.emu_start(0x192F188, 0x192F244, count=40)
        check(u.reg_read(reg.UC_ARM64_REG_PC) == 0x192F244, '3.17.1 countdown reaches normal completed block')
        u.reg_write(reg.UC_ARM64_REG_LR, 0x10008000)
        u.emu_start(0x1626610, 0x10008000, count=1)
        check(u.reg_read(reg.UC_ARM64_REG_PC) == 0x10008000, 'Rewarded download adapter returns')
        for decision in (0, 1):
            u.reg_write(reg.UC_ARM64_REG_X0, decision)
            u.reg_write(reg.UC_ARM64_REG_X20, callback)
            u.emu_start(0x1B393A8, 0x1C0706C, count=8)
            check(u.reg_read(reg.UC_ARM64_REG_PC) == 0x1C0706C
                  and u.reg_read(reg.UC_ARM64_REG_X0) == callback
                  and u.reg_read(reg.UC_ARM64_REG_X1) == 0,
                  f'3.17.1 decision={decision} calls existing showHouseAd with original closure')
        # Execute the entire unchanged ClosePressed with a real delegate layout.
        pointer(base + 0xb0, state)
        pointer(base + 0xa0, callback)
        pointer(callback + 0x18, 0x10009000)
        pointer(callback + 0x40, 0x10000a00)
        pointer(callback + 0x28, 0x10000b00)
        u.reg_write(reg.UC_ARM64_REG_X0, base)
        u.reg_write(reg.UC_ARM64_REG_LR, 0x10008000)
        u.emu_start(0x192F03C, 0x10008000, count=80)
        check(rewards == [(0x10000a00, 0x10000b00)] and closes == [base],
              '3.17.1 ad tap through ClosePressed invokes reward delegate exactly once then normal Close')
        check(struct.unpack('<Q', u.mem_read(base + 0xa8, 8))[0] == 0x12345678,
              '3.17.1 ClosePressed preserves its timestamp update')
    if startup:
        verify_consent_timeout(u)
        for flags in range(16):
            u.reg_write(reg.UC_ARM64_REG_NZCV, flags << 28)
            u.emu_start(0x160CC9C, 0x160CCBC, count=1)
            check(u.reg_read(reg.UC_ARM64_REG_PC) == 0x160CCBC, f'3.17.1 Firebase continuation NZCV={flags:x}')
        for missing in (0, 1):
            u.reg_write(reg.UC_ARM64_REG_X0, missing)
            u.emu_start(0x160D5D8, 0x160DAA4, count=1)
            check(u.reg_read(reg.UC_ARM64_REG_PC) == 0x160DAA4, f'3.17.1 country pending={missing} skips wait')
        u.reg_write(reg.UC_ARM64_REG_X24, base)
        u.emu_start(0x160CCBC, 0x160CC08, count=40)
        check(u.reg_read(reg.UC_ARM64_REG_PC) == 0x160CC08 and
              u.reg_read(reg.UC_ARM64_REG_X0) == 0 and len(logs) == 1,
              '3.17.1 real Firebase timeout logs then completes without yielding')
        for sequential in (0, 1):
            u.reg_write(reg.UC_ARM64_REG_X21, sequential)
            u.reg_write(reg.UC_ARM64_REG_X20, base)
            u.reg_write(reg.UC_ARM64_REG_X1, state)
            u.emu_start(0x160DDB8, 0x3A080C8, count=10)
            check(u.reg_read(reg.UC_ARM64_REG_PC) == 0x3A080C8 and
                  u.reg_read(reg.UC_ARM64_REG_X0) == base and
                  u.reg_read(reg.UC_ARM64_REG_X1) == state,
                  f'3.17.1 existing parallel StartCoroutine preserves arguments ({sequential})')
    # Contrast actual stock decisions so a wrong PC/check cannot pass trivially.
    stock = emulator(original)
    if save_me:
        verify_save_me(stock, False)
        verify_save_me(u, True)
    if ad_edits:
        for decision, target in ((0, 0x1B393C8), (1, 0x1B393AC)):
            stock.reg_write(reg.UC_ARM64_REG_X0, decision)
            stock.emu_start(0x1B393A8, target, count=1)
            check(stock.reg_read(reg.UC_ARM64_REG_PC) == target, f'3.17.1 stock decision contrast ({decision})')
    if startup:
        stock.reg_write(reg.UC_ARM64_REG_NZCV, 0x80000000)
        stock.emu_start(0x160CC9C, 0x160CCA0, count=1)
        check(stock.reg_read(reg.UC_ARM64_REG_PC) == 0x160CCA0, '3.17.1 stock Firebase can block')
        stock.reg_write(reg.UC_ARM64_REG_X0, 1)
        stock.emu_start(0x160D5D8, 0x160D5DC, count=1)
        check(stock.reg_read(reg.UC_ARM64_REG_PC) == 0x160D5DC, '3.17.1 stock country lookup can block')
        stock.reg_write(reg.UC_ARM64_REG_X21, 0)
        stock.emu_start(0x160DDB8, 0x160DEE4, count=1)
        check(stock.reg_read(reg.UC_ARM64_REG_PC) == 0x160DEE4, '3.17.1 stock ads can run sequentially')


def has_loader_class(dex):
    # References to UnityPlayer occur across several large SDK DEX files.
    # Parse only DEXes defining the classes under test, including duplicate definitions.
    strings = struct.unpack_from('<I', dex, 60)[0]
    types = struct.unpack_from('<I', dex, 68)[0]
    count, classes = struct.unpack_from('<II', dex, 96)
    for i in range(count):
        type_id = struct.unpack_from('<I', dex, classes + 32 * i)[0]
        descriptor = struct.unpack_from('<I', dex, types + 4 * type_id)[0]
        pos = struct.unpack_from('<I', dex, strings + 4 * descriptor)[0]
        while dex[pos] & 0x80:
            pos += 1
        if dex.startswith((b'Lcom/unity3d/player/UnityPlayer;', b'Lapp/patchlab/extension/offlinegames/'), pos + 1):
            return True
    return False


def verify(args):
    original = original_library(args.original, LIBRARY, HASH)
    with zipfile.ZipFile(args.patched) as apk:
        data = apk.read(LIBRARY)
        manifest = dict(s.split('=', 1) for s in apk.read(MANIFEST).decode().splitlines() if '=' in s)
        check(manifest.get('format') == '1' and manifest.get('abi') == 'arm64-v8a'
              and manifest.get('version') == '3.17.1' and manifest.get('loader') == 'strict-v2',
              '3.17.1 strict-v2 ARM64 versioned manifest')
        for name in ('libmain.so', 'libunity.so', 'libil2cpp.so'):
            check(hashlib.sha256(apk.read('lib/arm64-v8a/' + name)).hexdigest() == manifest[name],
                  '3.17.1 final manifest matches ' + name)
        check(manifest['libunity.so'] == UNITY_HASH, '3.17.1 Unity engine remains stock')
        validate_native(original, data, args.fast_startup, save_me=args.unlimited_save_me)
        validate_mapping(apk.read(METADATA), original)
        from verify_strict_loader import verify as verify_loader, verify_dex, verify_extension
        verify_loader(apk.read('lib/arm64-v8a/libmain.so'), 'arm64-v8a')
        classes = {}
        for entry in apk.namelist():
            if not (entry.startswith('classes') and entry.endswith('.dex')):
                continue
            dex = apk.read(entry)
            if not has_loader_class(dex):
                continue
            for cls in DEX(dex).get_classes():
                name = cls.get_name()
                if name.startswith(('Lcom/unity3d/player/UnityPlayer;', 'Lapp/patchlab/extension/offlinegames/')):
                    check(name not in classes, 'No duplicate ' + name)
                    classes[name] = cls
        player = classes['Lcom/unity3d/player/UnityPlayer;']
        resolver = next(m for m in player.get_methods() if m.get_name() == 'getUnityNativeLibraryPath')
        ins = list(resolver.get_instructions())
        check([i.get_name() for i in ins] == ['invoke-static', 'move-result-object', 'return-object']
              and '/strictv2/NativeLibraries;->directory' in ins[0].get_output(),
              '3.17.1 resolver points to strict-v2 staged directory')
        verify_dex(player)
        verify_extension(classes)
    execute(original, data, args.fast_startup, save_me=args.unlimited_save_me)
    print('OUTPUT SHA-256', hashlib.sha256(data).hexdigest())
    print('Verified rebuilt APK and isolated ARM64 blocks; Android linker/device behavior remains unverified.')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('original', help='Extracted original libil2cpp.so')
    parser.add_argument('patched', help='Extracted patched libil2cpp.so')
    parser.add_argument('--metadata', help='Extracted original global-metadata.dat')
    parser.add_argument('--fast-startup', action='store_true')
    parser.add_argument('--unlimited-save-me', action='store_true')
    parser.add_argument('--startup-only', action='store_true')
    args = parser.parse_args()
    if args.startup_only and not args.fast_startup:
        parser.error('--startup-only requires --fast-startup')
    original, patched = Path(args.original).read_bytes(), Path(args.patched).read_bytes()
    validate_native(original, patched, args.fast_startup, not args.startup_only, args.unlimited_save_me)
    if args.metadata:
        validate_mapping(Path(args.metadata).read_bytes(), original)
    execute(original, patched, args.fast_startup, not args.startup_only, args.unlimited_save_me)
    print('OUTPUT SHA-256', hashlib.sha256(patched).hexdigest())
    print('NATIVE-ONLY verification; no rebuilt APK, manifest, or DEX was tested by this entry point.')


if __name__ == '__main__':
    main()
