"""Check the Botslab profiles. Optionally supply original 2.31.2 / 2.32.0 / 3.0.0 XAPKs.
Run python3 tests/test_botslab.py [Botslab.xapk ...] from the repository root.
No Android SDK or application binaries are included.
"""
from io import BytesIO
from itertools import product, permutations
import shutil
import subprocess
from tempfile import TemporaryDirectory
from pathlib import Path
import re
import sys
from zipfile import ZipFile

source = Path("patches/src/main/kotlin/cv/nguoiquanli/nqlpatches/patches/botslab/BotslabUi.kt")
text = source.read_text()
profiles = {}
for version, blob in re.findall(r"private val v(\d+) = mapOf\((.*?)\n    \)", text, re.S):
    profiles[version] = {
        feature: [tuple(int(n, 16) for n in row.split()) for row in lines.strip().splitlines()]
        for feature, lines in re.findall(r'"(\w+)" to """(.*?)"""', blob, re.S)
    }


def signed(value, bits):
    sign = 1 << (bits - 1)
    return (value & (sign - 1)) - (value & sign)


def drawer(table, enabled, entry, name, pool, compact=False):
    # Interpret the small leaf predicate, using synthetic heap addresses and pool
    # offsets obtained independently from _DrawerIcon. Unexpected loads are errors.
    code = {pc: op for key in ["ROW_LOOP", *enabled] for pc, _, op in table[key]}
    registers = [0] * 32
    registers[0], registers[27], registers[28], registers[29] = 101, 0, 1, 201
    key = name.encode("ascii")
    model_id = (1 << 32) + 301
    memory = {128: 301, 185: 7}
    if compact:
        registers[3], registers[2], memory[169] = 101, 7, 101
    for addr, data in [(model_id, key), (401, b"my_order"), (501, b"activity_service"),
                       (601, b"terms_agreements"), (701, b"about_app")]:
        memory[addr + 7] = len(data) * 2
        for i in range(len(data)):
            memory[addr + 15 + i] = int.from_bytes(data[i:i + 8], "little")
    memory[pool[0]], memory[pool[1]] = 401, 501
    memory[0xa3778],memory[0xa3310]=601,701
    pc = entry
    equal = None
    for _ in range(48):
        op = code[pc]
        base, dest = (op >> 5) & 31, op & 31
        imm = (op >> 10) & 4095
        target = pc + 4
        if op >> 26 in (5, 37):
            if op >> 26 == 37:
                registers[30] = target
            target = pc + 4 * signed(op, 26)
        elif op >> 24 == 0x54:
            assert dest in (0, 1) and equal is not None
            if equal == (dest == 0):
                target = pc + 4 * signed(op >> 5, 19)
        elif op in (0xd65f03c0,0xd61f03c0):
            if compact:
                assert registers[30] in (entry + 4, entry - 64)
                skip = registers[30] == entry - 64
                if skip:
                    assert registers[2] == 8 and registers[0] == 101
                else:
                    assert memory[185] == 101
                return skip
            assert memory[169] == 101 and registers[30] in (entry + 4, entry + 160)
            skip = registers[30] == entry + 160
            assert not skip or registers[4] == 7
            return skip
        elif op == 0xf81f03a3:
            memory[registers[29] - 16] = registers[3]
        elif op == 0xd10113de:
            registers[30] -= imm
        elif op in (0x8b420421,0x8b420610):
            registers[dest]=registers[base]+(registers[2]>>1)
        elif op == 0xeb05009f:
            equal = registers[4] == registers[5]
        elif op == 0xf81e03a0:
            memory[registers[29] - 32] = registers[0]
        elif op >> 21 in (0xf8400000 >> 21, 0xb8400000 >> 21):
            registers[dest] = memory[registers[base] + signed(op >> 12, 9)]
        elif op >> 22 == 0xf9400000 >> 22:
            registers[dest] = memory[registers[base] + 8 * imm]
        elif op == 0x8b1c8021:
            registers[1] += registers[28] << 32
        elif op >> 23 == 0x91000000 >> 23:
            registers[dest] = registers[base] + (imm << (12 if op & (1 << 22) else 0))
        elif op >> 22 == 0xf1000000 >> 22:
            equal = registers[base] == imm
        elif op == 0xeb04007f:
            equal = registers[3] == registers[4]
        else:
            assert op == 0xd503201f, hex(op)
        pc = target
    raise AssertionError("Drawer predicate did not terminate")


# Model only the non-allocating AArch64 instructions in the two local helpers.
def run_leaf(words, pc, regs, mem):
    eq = None
    for _ in range(2000):
        if pc not in words: return pc
        ins = words[pc]
        nxt = pc+4
        dest,src,other = ins&31,(ins>>5)&31,(ins>>16)&31
        def signed(x,bits):
            return ((x+(1<<(bits-1)))&((1<<bits)-1))-(1<<(bits-1))
        if ins>>26 in (5,37):
            if ins>>26==37: regs[30]=nxt
            nxt=pc+4*signed(ins,26)
        elif ins==0xd65f03c0: nxt=regs[30]
        elif ins==0xd503201f: pass
        elif ins>>24 in (0x34,0x35,0xb5):
            if bool(regs[dest])==bool(ins>>24&1): nxt=pc+4*signed(ins>>5,19)
        elif ins&0xff00001f==0x5400000b:
            if less: nxt=pc+4*signed(ins>>5,19)
        elif ins>>23==0xd2800000>>23: regs[dest]=(ins>>5)&65535
        elif ins==0xaa0303e0: regs[0]=regs[3]
        elif ins==0x9a8d004d: regs[13]=regs[2] if eq else regs[13]
        elif ins>>22==0xf9400000>>22:
            regs[dest]=mem[regs[src]+8*((ins>>10)&4095)]
        elif ins>>24==0x54 and ins&31 in (0,1):
            assert eq is not None
            if eq!=(ins&1): nxt=pc+4*signed(ins>>5,19)
        elif ins>>24 in (0x91,0xd1):
            regs[dest]=regs[src]+(1 if ins>>24==0x91 else -1)*((ins>>10)&4095)*(4096 if ins&(1<<22) else 1)
        elif ins>>24==0x8b:regs[dest]=regs[src]+(regs[other]<<((ins>>10)&63))
        elif ins>>24 in (0xeb,0x6b):
            mask=0xffffffff if ins>>24==0x6b else 0xffffffffffffffff
            eq=(regs[src]&mask)==(regs[other]&mask)
            less=(regs[src]&mask)<(regs[other]&mask)
        elif ins>>22==0xb8000000>>22:mem[regs[src]+signed(ins>>12,9)]=regs[dest]&0xffffffff
        elif ins>>22==0xb9000000>>22:mem[regs[src]+4*((ins>>10)&4095)]=regs[dest]
        elif ins>>22 in (0xb8400000>>22,0xf8400000>>22):
            regs[dest]=mem[regs[src]+signed(ins>>12,9)]
        elif ins>>22==0xf8000000>>22:mem[regs[src]+signed(ins>>12,9)]=regs[dest]
        else:raise AssertionError(hex(ins))
        pc=nxt
    raise AssertionError("helper never returned")

def test_300_helpers():
    profile = Path("patches/src/main/java/cv/nguoiquanli/nqlpatches/patches/botslab/Botslab300.java").read_text()

    def words(key):
        lines = profile.split('plan.put("' + key + '",')[1].split(');')[0]
        return {int(x,16): int(y,16) for x,y in re.findall(r'"([0-9a-f]+) [0-9a-f]+ ([0-9a-f]+)',lines)}

    menu=words('SETTINGS')
    for base in (0x3bc8598,0x3bee61c):
        for n in range(128):
            arr={0x1010+4*i:i for i in range(n)}
            reg={1:0x1001,2:n}
            assert run_leaf(menu,base,reg,arr)==base+8
            arr[reg[25]]=999
            assert [arr[0x1010+4*i]for i in range(n+1)]==[999]+list(range(n))
    print('Both menu builders preserve 0–127 original rows in order')
    ads=words('MARKETING')
    # Synthetic null/true/false pointers have the same relative offsets as Dart's x22.
    for marker,local,remote in product([1,33,49],repeat=3):
        m={-16:marker};r={0:remote,2:local,22:1,29:0}
        assert run_leaf(ads,0x36e6974,r,m)==0x36e6978
        assert r[2]==(49 if marker==1 else local)
        pc=run_leaf(ads,0x36e69b8,r,m)
        if marker!=1:
            assert pc==0x36e69bc and m[-48]==remote and r[0]==remote
        else:
            assert pc==0x36e69d0 and r[5]==49 and (m[-48]==1)==(remote!=49)
    print('27 cached/remote preference cases OK, other callbacks preserved')


def tests():
    test_300_helpers()
    assert set(profiles) == {"232", "300"}
    assert set(profiles["232"]) | {"TERMS","ABOUT"} == set(profiles["300"])
    for version, table in profiles.items():
        sites = {}
        for key, edits in table.items():
            for at, before, after in edits:
                assert at % 4 == 0 and before != after
                if at in sites:
                    assert key in ("ORDERS", "OFFERS", "TERMS", "ABOUT") and sites[at] == before == 0xd503201f
                sites[at] = after
        # Both list lengths are tagged Smis. Every retained sliver gets its own slot.
        moves = [op for _, _, op in table["BANNERS"]]
        assert moves[0] == 0xd2800182 and moves[-1] == 0xd2800180
        assert [(op >> 12) & 511 for op in moves[2:-1]] == [23, 27, 31, 35]
        entries = [pc for pc, _, op in table["ROW_LOOP"] if op >> 26 == 37]
        assert len(entries) == 3
        pool = {"232": (0x1eb50, 0x23e5b0), "300": (0x1ed98, 0x2478e0)}[version]
        labels={"my_order":"ORDERS","activity_service":"OFFERS","terms_agreements":"TERMS","about_app":"ABOUT"}
        keys=[k for k in labels.values() if k in table]
        for values in product([False, True], repeat=len(keys)):
            flags=[k for k,v in zip(keys,values) if v]
            for entry in entries:
                for key in (*labels,"device_share","other_settings","my_order_more","my_order_extra__",
                            "activity_foobarX","12345678_service","help_feedback","message_setting",
                            "my_other","terms_agreementx","xerms_agreements","about_apx","xbout_app",""):
                    assert drawer(table,flags,entry,key,pool)==(labels.get(key) in flags), (entry,key,flags)
        print(version, "independent drawer flags and packed slivers OK")


def compact_drawer(folder):
    table = {}
    for key in ("ROW_LOOP", "ORDERS", "OFFERS", "BANNERS"):
        table[key] = [tuple(int(n, 16) for n in row.split())
                      for row in (folder / key).read_text().splitlines()]
    moves = [op for _, _, op in table["BANNERS"]]
    assert moves[0] == 0xd28001c2 and moves[2] == 0xd28001c0
    assert [(op >> 12) & 511 for op in moves[3:]] == [19, 23, 27, 31, 35, 39]
    entries = [pc for pc, _, op in table["ROW_LOOP"] if op >> 26 == 37]
    assert len(entries) == 2
    for orders, offers in product([False, True], repeat=2):
        flags = (["ORDERS"] if orders else []) + (["OFFERS"] if offers else [])
        for entry in entries:
            for name in ("my_order", "activity_service", "device_share", "about_app", "",
                         "my_order_extra__", "activity_foobarX", "12345678_service", "settings"):
                expected = (orders and name == "my_order") or (offers and name == "activity_service")
                assert drawer(table, flags, entry, name, (0x17b00, 0x219838), compact=True) == expected
    print("Two-list drawer and packed slivers OK")


def recipes(folder, key):
    return {int(pc,16):int(new,16) for pc,old,new in
            (line.split() for line in (folder/key).read_text().splitlines())}


def camera_filters(folder):
    # Exercise the exact generated code with tagged lengths, compressed references,
    # every device capability subset, every order and each initial selection.
    heap=1<<32
    types={1:101,2:201,4:301}
    for mask in range(1,7):
        words=recipes(folder,"TABS_"+str(mask))
        for entry,n,requested in product((0x446c5ac,0x4be5348),range(4),types):
            for order in permutations(types,n):
                regs={1:9,2:heap+types[requested],3:501,4:77,27:0,28:1}
                mem={0x23c70:heap+101,0x17d40:heap+201,0x137c8:heap+301,512:n*2,516:701}
                for i,key in enumerate(order):
                    mem[heap+716+4*i]=801+key*16
                    mem[heap+808+key*16]=types[key]
                assert run_leaf(words,entry,regs,mem)==entry+4
                kept=[key for key in order if not (key&mask)] or list(order[:1])
                assert mem[512]==2*len(kept)
                assert [mem[heap+716+4*i] for i in range(len(kept))]==[801+k*16 for k in kept]
                selected=requested if requested in kept or not kept else kept[0]
                assert [regs[i] for i in range(5)]==[501,9,heap+types[selected],501,77]
    assert not set(recipes(folder,"TABS_7")) & set(words)
    print("576 camera list and selection cases OK")


def theme_checks(folder, original):
    for key,bg,card in (("BLACK",0x18250,0x20dbc8),("GRAY",0x20dbc8,0x1f1280)):
        words=recipes(folder,key)
        def check(at,target,gap=4):
            # A pool load may keep one of the two original instructions.
            def patched(pc):
                return words.get(pc, int.from_bytes(original[pc:pc+4],"little"))
            assert at in words or at+gap in words
            first,second=patched(at),patched(at+gap)
            assert first&0xffc003e0==0x91400360
            assert second&0xffc003ff==0xf9400000|(first&31)*33
            assert ((first>>10&4095)<<12)+8*(second>>10&4095)==target
        for pc in (0x3b41fc0,0x49fb224,0x47de97c,0x3bc85fc,0x3bed130,0x44f1960,0x3bd2800,0x47e5cfc,
                   0x38c1788,0x4403b88,0x42ca064,0x42c9b30,0x49fa304,0x3719c48,0x44147bc,0x44147f8):
            check(pc,bg)
        for pc in (0x3c44f48,0x44d3710,0x44d5260,0x44d6268,0x44e8808,0x445db64,0x445dc4c,0x3bc61c4,0x3bd2618,
                   0x44e9e60,0x44ef8d8,0x44f23c0,0x38c110c,0x437dfc8,0x4513304,0x4514574,0x4575fdc,0x4972ad0,0x49f961c,0x49f9748,0x42c3840):
            check(pc,card)
        for pc in (0x3c435b0,0x3c44300):
            check(pc,card,8)
        for pc in (0x47dfbe8,0x3c4368c,0x3c443dc,0x3c451a0,0x445bbfc,0x445e178,0x4461c24,
                   0x45ce9e8,0x45d02a4,0x45d0df8,0x462dd64):
            check(pc,0x18308)
        for pc,dest in ((0x3b41fbc,0x3b42094),(0x4798df0,0x3b41fc0),
                        (0x3b41fd0,0x4798df4),(0x3bc860c,0x3bee6a4),(0x42ca074,0x3bee6a4)):
            assert words[pc]>>26==5 and pc+4*signed(words[pc],26)==dest
        for pc in (0x4268e98,0x426904c):
            check(pc,0x106b58 if key=="BLACK" else 0x26fd40)
        check(0x42c35f0,0x20e0c0 if key=="BLACK" else 0x2099a8)
        assert all(words[pc]==0xd503201f for pc in (0x4263524,0x426b21c,0x426d500,0x4268e94,0x4269048))
        assert words[0x47e0c18]==0xb8013016
        assert words[0x12dc3cc]==0x81ef432b
        assert not set(words)&set(recipes(folder,"TABS_7"))
    print("Home, drawer, settings, camera and PTZ color loads OK")


def check_binaries(paths):
    with TemporaryDirectory() as directory:
        files = []
        original = None
        for i, path in enumerate(paths):
            with ZipFile(path) as package:
                with ZipFile(BytesIO(package.read("config.arm64_v8a.apk"))) as split:
                    target = Path(directory) / f"app{i}.so"
                    target.write_bytes(split.read("lib/arm64-v8a/libapp.so"))
                    if target.stat().st_size==82052000: original=target.read_bytes()
                    files.append(str(target))
        compiler = ["javac"] if shutil.which("javac") else ["java", "-m", "jdk.compiler/com.sun.tools.javac.Main"]
        subprocess.run(compiler + ["-d", directory,
            "patches/src/main/java/cv/nguoiquanli/nqlpatches/patches/botslab/Botslab300.java",
            "patches/src/main/java/cv/nguoiquanli/nqlpatches/patches/botslab/BotslabResolver.java",
            "patches/src/main/java/cv/nguoiquanli/nqlpatches/patches/botslab/DartIndex.java",
            "patches/src/main/java/cv/nguoiquanli/nqlpatches/patches/botslab/FlutterFeatures.java",
            "extensions/extension/src/main/java/cv/nguoiquanli/nqlpatches/extension/botslab/Choices.java",
            "tests/BotslabSettingsTest.java"], check=True)
        subprocess.run(["java", "-Dbotslab.test.dir=" + directory, "-cp", directory,
            "cv.nguoiquanli.nqlpatches.extension.botslab.BotslabSettingsTest", *files], check=True)
        camera_filters(Path(directory))
        if original is not None: theme_checks(Path(directory), original)
        if (Path(directory) / "ROW_LOOP").exists():
            compact_drawer(Path(directory))


if __name__ == "__main__":
    tests()
    check_binaries(sys.argv[1:])
