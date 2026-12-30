#!/usr/bin/env bash
# Apply the Dart AOT hex patches to libapp.so (versioned tables, all-or-nothing).
# Usage: ./scripts/patch-calistree.sh <libapp.so path>
set -e
SO="${1:-lib/arm64-v8a/libapp.so}"
python3 << PYEOF
data = bytearray(open("$SO","rb").read())
tables = {
    "5.8.5": {
        0x20aa36c: ("e00302aa", "60830091"),  # updateState setHasProAccess param → true
        0x20aa398: ("a2035ff8", "62830091"),  # updateState state= → true
        0x20aa414: ("c0c20091", "c0820091"),  # hasProAccess default → true
        0x20aa41c: ("e00301aa", "c0820091"),  # hasProAccess cached → true
        0x20a9b28: ("e20303aa", "e2830091"),  # init() setHasProAccess → true
        0x29f5360: ("c0c20091", "c0820091"),  # Promotional check → true
        0x22d6914: ("40000054", "10000014"),  # Plan limit null gate → skip
        0x20a98bc: ("01012037", "1f2003d5"),  # backup skip gate → NOP
        0x20a9860: ("e20316aa", "c2820091"),  # StateNotifier init → true
        0x22d6960: ("8b040054", "24000014"),  # Plan limits → unlimited
    },
    "5.9.1": {
        0x22cc468: ("e00302aa", "60830091"),
        0x22cc494: ("a2035ff8", "62830091"),
        0x22cc510: ("c0c20091", "c0820091"),
        0x22cc518: ("e00301aa", "c0820091"),
        0x22cbc24: ("e20303aa", "e2830091"),
        0x2c3c9f4: ("c0c20091", "c0820091"),
        0x252a8fc: ("40000054", "10000014"),
        0x22cb9b8: ("01012037", "1f2003d5"),
        0x22cb95c: ("e20316aa", "c2820091"),
        0x252a948: ("8b040054", "24000014"),
    },
    "5.10.3": {
        0x2471250: ("e00302aa", "60830091"),
        0x247127c: ("a2035ff8", "62830091"),
        0x23f15ac: ("c0c20091", "c0820091"),
        0x23f15b4: ("e00301aa", "c0820091"),
        0x254caf8: ("e20303aa", "e2830091"),
        0x2f1ce50: ("c0c20091", "c0820091"),
        0x27bb2b0: ("40000054", "10000014"),
        0x254c8a4: ("01012037", "1f2003d5"),
        0x254c848: ("e20316aa", "c2820091"),
        0x27bb2fc: ("8b040054", "24000014"),
    },
    # 6.1.5: Flutter 3.47.9 / Dart 3.13.7 unified snapshot; fresh offsets from blutter.
    # NULL reg = x22; true = c0820091, false = c0c20091; branch words jump to LeaveFrame.
    "6.1.5": {
        0x17a8aec: ("e00302aa", "c0820091"),  # updateState value -> true
        0x17a8af4: ("a2031ff8", "a0031ff8"),  # updateState store true into state slot
        0x17aca44: ("207040b8", "c0820091"),  # LocalPreferences.hasProAccess -> true
        0x17aca48: ("00801c8b", "13000014"),  # hasProAccess branch to LeaveFrame
        0x19dc758: ("403f40f9", "c0c20091"),  # hasReachedPlanLimit -> false
        0x19dc75c: ("008052f9", "1b000014"),  # hasReachedPlanLimit branch to LeaveFrame
        0x1d85d08: ("210080d2", "c0c20091"),  # CustomExercisesNotifier.isBlocked -> false
        0x1d85d0c: ("6b571e94", "10000014"),  # isBlocked branch to LeaveFrame
        0x1d85e60: ("210080d2", "c0c20091"),  # CustomFlowsNotifier.isBlocked -> false
        0x1d85e64: ("15571e94", "10000014"),  # isBlocked branch to LeaveFrame
    },
    # 6.1.6: same engine as 6.1.5 (Dart 3.13.7), fresh build, gates recompiled to new offsets.
    "6.1.6": {
        0x1796da0: ("e00302aa", "c0820091"),  # updateState value -> true
        0x1796da8: ("a2031ff8", "a0031ff8"),  # updateState store true into state slot
        0x179ba80: ("207040b8", "c0820091"),  # LocalPreferences.hasProAccess -> true
        0x179ba84: ("00801c8b", "13000014"),  # hasProAccess branch to LeaveFrame
        0x19e0a4c: ("403f40f9", "c0c20091"),  # hasReachedPlanLimit -> false
        0x19e0a50: ("008052f9", "1b000014"),  # hasReachedPlanLimit branch to LeaveFrame
        0x1d7919c: ("210080d2", "c0c20091"),  # CustomExercisesNotifier.isBlocked -> false
        0x1d791a0: ("2a881e94", "10000014"),  # isBlocked branch to LeaveFrame
        0x1d792f4: ("210080d2", "c0c20091"),  # CustomFlowsNotifier.isBlocked -> false
        0x1d792f8: ("d4871e94", "10000014"),  # isBlocked branch to LeaveFrame
    },
    # 6.1.7: same engine (Dart 3.13.7), larger build, gates relocated (hasReachedPlanLimit +1 insn).
    "6.1.7": {
        0x185f230: ("e00302aa", "c0820091"),  # updateState value -> true
        0x185f238: ("a2031ff8", "a0031ff8"),  # updateState store true into state slot
        0x186317c: ("207040b8", "c0820091"),  # LocalPreferences.hasProAccess -> true
        0x1863180: ("00801c8b", "13000014"),  # hasProAccess branch to LeaveFrame
        0x1a40204: ("403f40f9", "c0c20091"),  # hasReachedPlanLimit -> false
        0x1a40208: ("009052f9", "1b000014"),  # hasReachedPlanLimit branch to LeaveFrame
        0x1e14620: ("210080d2", "c0c20091"),  # CustomExercisesNotifier.isBlocked -> false
        0x1e14624: ("d31f1e94", "10000014"),  # isBlocked branch to LeaveFrame
        0x1e14778: ("210080d2", "c0c20091"),  # CustomFlowsNotifier.isBlocked -> false
        0x1e1477c: ("7d1f1e94", "10000014"),  # isBlocked branch to LeaveFrame
    },
    # 6.2.4: same engine (Dart 3.13.7), libapp.so 42.66 MB, gates relocated. Fresh blutter dump.
    "6.2.4": {
        0x19c033c: ("e00302aa", "c0820091"),  # updateState value -> true
        0x19c0344: ("a2031ff8", "a0031ff8"),  # updateState store true into state slot
        0x19c428c: ("207040b8", "c0820091"),  # LocalPreferences.hasProAccess -> true
        0x19c4290: ("00801c8b", "13000014"),  # hasProAccess branch to LeaveFrame
        0x1d63d9c: ("403f40f9", "c0c20091"),  # hasReachedPlanLimit -> false
        0x1d63da0: ("00a053f9", "1b000014"),  # hasReachedPlanLimit branch to LeaveFrame
        0x204d7dc: ("210080d2", "c0c20091"),  # CustomExercisesNotifier.isBlocked -> false
        0x204d7e0: ("a26a2194", "10000014"),  # isBlocked branch to LeaveFrame
        0x204d934: ("210080d2", "c0c20091"),  # CustomFlowsNotifier.isBlocked -> false
        0x204d938: ("4c6a2194", "10000014"),  # isBlocked branch to LeaveFrame
    },
    "6.2.5": {
        0x19f92d0: ("e00302aa", "c0820091"),  # updateState value -> true
        0x19f92d8: ("a2031ff8", "a0031ff8"),  # updateState store true into state slot
        0x19fce8c: ("207040b8", "c0820091"),  # LocalPreferences.hasProAccess -> true
        0x19fce90: ("00801c8b", "13000014"),  # hasProAccess branch to LeaveFrame
        0x1d6ab34: ("403f40f9", "c0c20091"),  # hasReachedPlanLimit -> false
        0x1d6ab38: ("00a853f9", "1b000014"),  # hasReachedPlanLimit branch to LeaveFrame
        0x2071704: ("210080d2", "c0c20091"),  # CustomExercisesNotifier.isBlocked -> false
        0x2071708: ("0d982194", "10000014"),  # isBlocked branch to LeaveFrame
        0x207185c: ("210080d2", "c0c20091"),  # CustomFlowsNotifier.isBlocked -> false
        0x2071860: ("b7972194", "10000014"),  # isBlocked branch to LeaveFrame
    },
}
matched = None
for ver, table in tables.items():
    if all(data[o:o+4].hex() == exp for o, (exp, _) in table.items()):
        matched = ver
        break
if matched is None:
    print(f"libapp.so matches NO known version table ({list(tables)}) - aborting, nothing written")
    raise SystemExit(1)
for off, (exp, new) in tables[matched].items():
    old = data[off:off+4]
    data[off:off+4] = bytes.fromhex(new)
    print(f"0x{off:x}: {old.hex()} -> {new}")
open("$SO","wb").write(data)
print(f"\nMatched {matched} table - {len(tables[matched])} hex patches applied")
PYEOF
