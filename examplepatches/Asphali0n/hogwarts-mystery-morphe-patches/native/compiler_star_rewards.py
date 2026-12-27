#!/usr/bin/env python3
"""Recompile native/star_rewards.c pour Hogwarts Mystery 7.4.2 et met a jour l'hexadecimal du patch.

A placer dans le dossier native/ du depot. Il faut clang, lld et llvm :
    Termux : pkg install python clang lld llvm        Arch : pacman -S python clang lld llvm

    python native/compiler_star_rewards.py            verifie que le code compile, sans rien changer
    python native/compiler_star_rewards.py --write    met a jour HogwartsStarRewards.kt
"""
import re, shutil, struct, subprocess, sys, tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
KOTLIN = HERE.parent / "patches/src/main/kotlin/app/template/patches/hogwartsmystery/HogwartsStarRewards.kt"

# Adresses dans libpotter.so 7.4.2, une colonne par architecture.
# Toute fonction ou variable "extern" de star_rewards.c doit avoir sa ligne ici.
SYMBOLS = {
    #                         ARM64      x86-64
    "addRewardInfo":          (0x38a2d40, 0x38c9170),
    "multiplyRewardsUniform": (0x3899410, 0x38bd750),
    "getRequirements":        (0x3897f7c, 0x38bc190),
    "copyRewardInfo":         (0x242de04, 0x22ee0d0),
    "destroyRewardInfo":      (0x238ec40, 0x22414f0),
    "findReward":             (0x388ca70, 0x38ae940),
    "makeReward":             (0x27764f8, 0x2673580),
    "rewardForId":            (0x38a269c, 0x38c8a30),
    "CREATURE_GRANT":         (0x2865d14, 0x2779414),
    "MAIL_GRANT":             (0x353d1bc, 0x35185d9),
    "MAIL_SHOW":              (0x353d1a8, 0x35185c6),
}

# nom, cible clang, emplacement du code
ABIS = [
    ("arm64", "aarch64-linux-android28", 0x46cd130),
    ("x64", "x86_64-linux-android28", 0x47f8b40),
]

# Appels du jeu detournes (ARM64, x86-64), et la fonction de star_rewards.c vers laquelle ils vont.
CALLS = [
    (0x3428f50, 0x33eb54e, "award"),
    (0x2324e78, 0x21d565d, "shown"),
    (0x2865608, 0x2778d42, "shown"),
    (0x39ba12c, 0x39f2b62, "shown"),
    (0x3526d04, 0x34ffd42, "shownFromStub"),
    (0x31ea60c, 0x319a5b8, "pickedFromStub"),
    (0x3525fa8, 0x34feefe, "pickedFromStub"),
    (0x3622490, 0x3612ec7, "pickedStub"),
    (0x3622970, 0x3613317, "pickedStub"),
    (0x399b428, 0x39d2d9e, "pickedStub"),
]

# Octets d'origine du jeu a cet emplacement : le patch les verifie avant de les remplacer.
ORIGINAL = {
    "arm64": (
        "ff0303d1ef3b026ded33036deb2b046de923056dfd7b06a9fc6f07a9fa6708a9f85f09a9f6570aa9f44f0ba9fd8301910800"
        "40f90940201e0010201ef50301aa210080522840201e081140f9f40302aaf30300aa00013fd6a80240b9f50700f91f050071"
        "2b0e005400102c1ef6031faaf9018052fa99feb05a430591e81300bd2009201ee01f00bd06000014f50740f9d6060091a802"
        "80b9df0208eb6a0c005409038052e003162ae11f8052a80640f91f2003d5db22099b1ef60594680340b91f0500714bfeff54"
        "c9020012f703002afc031faaf8031faa350500110f00001406e4002f8041201ee71f40bde141201e4241201ee00313aa6341"
        "201ea441201ec541201e1ff60594680380b99c1300911f0308ebcafbff5418070091861e402d090fc81ae103172a28e1081b"
        "690740f92a011c8b08751e534001403d4309403d2801088b4905403900d8217e0b0540390101403d0209403da802090b70d8"
        "217ea9020b0b21d8217e0401221e2501221e42d8217e0c18091f800a40bd480d40392b18091f8f1c081f3f03286aad1c081f"
        "0a02091f4e00091f40faff542900805280292b1e41292e1e090d1f33080d1f5305102c1ee6292d1ee00313aae13f0832485b"
        "68b8495b69b80008251e2208251e08791f5329791f53c808251e0101221e2401221e680240f9081940f92300091f8108091f"
        "e387022d0141201e00013fd6680240f90141201ee21b40bde803422de00313aa081940f9e13f083200013fd601e0af12afff"
        "ff17680240f9e00313aa082540f900013fd6680240f90010221ee00313aae1031f2a081140f900013fd6a80240b91f050071"
        "0b070054f7ef8f52f6031faaf83f0832f70fa07204000014d6060091dfc228eb0a0600540a038052a90640f91f2003d5d926"
        "0a9b290340b93f050071ebfeff54c8020012fa031faafb031faa1c050011280740f949777e92e003162ae11f80521501098b"
        "9df50594a8064039a002403d0b1c0812a10a403d850a40bda90ec0398803080b00d8217e6a0240f90201221e23d8217ee806"
        "400a8112402d3f01007108010b2a491940f9e00313aa01a1981a0004091f4110081f6214091f20013fd6280380b97b070091"
        "5a1300917f0308eb0bfcff54f50740f9a80240b9cfffff17680240f9012540f9e00313aaf44f4ba9f6574aa9f85f49a9fa67"
        "48a9fc6f47a9fd7b46a9e923456deb2b446ded33436def3b426dff03039120001fd6c0035fd6"
    ),
    "x64": (
        "554889e54157415641554154534883ec684885ff0f84d80300004989f648899578fffffff30f1145d4f30f114dcc488b07f3"
        "0f1005276d09fd48897db8be01000000ff502041833e004c8975880f8e52020000f30f1005d96c09fdf30f5945d4f30f1145"
        "d031ffeb1e0f1f8000000000488b7d8048ffc74c8b75884963064839c70f8d1e020000498b5e084c8d347f48897d80beff00"
        "0000e8336318008945c0428b34f385f67ec84e8d24f3488b45804189c54183e50141ffc54531ffeb25900f57f64889df410f"
        "28c0410f28c90f28d7f30f107dd0e845631800496334244939f77d8c4c89f949ffc74489f899f7fe498b4424080fb6348845"
        "0f57c0f3440f2ac6c1e202f30f1075d4f3440f59c6488bbd78fffffff30f100ff30f104704f3440f58c10fb67488014401ee"
        "450f57c9f3440f2acef30f1055ccf3440f59ca0fb67488020f57fff30f2afe0fb634100f57dbf30f2adef3440f58c8f30f59"
        "def30f58d90fb67410014401ee0f57e4f30f2ae6f30f104f08f30f59fef30f59e2f30f58e00fb65410020f57edf30f2aeaf3"
        "0f58f9f30f59eef30f58e90fb644880389c1f6d18b75c0f6c10f488b5db80f840cffffff410f28c0f30f58c3f30f1035706b"
        "09fdf30f59c6410f28d1f30f58d4f30f59d60f28caf30f1155b40f28d7f30f58d501c083e01e488d1531f41efd8b0c8201c9"
        "f3440f2ad1f30f59d6f30f1075d4f3440f59d60fb6c08b44820401c0f3440f2ad8f3440f58d0f3440f1155acf3440f59def3"
        "440f58daf3440f115db0488b034889dfbeff0000fff3440f114594f3440f114d98f30f117d9cf30f115da0f30f1165a4f30f"
        "116da8ff5030488b034889dff30f1045acf30f104db4f30f1055b0beff0000ffff5030f30f106da8f30f1065a4f30f105da0"
        "f30f107d9cf3440f104d98f3440f104594beffffff80e91bfeffff488b5db8488b034889dfff5048488b03f30f10058b6b09"
        "fd4889df31f6ff5020418b0685c00f8e0b0100004531edeb1a66662e0f1f84000000000049ffc54863c84939cd0f8dec0000"
        "00498b4e084a8d146d000000004c01ea833cd1007edc488d04d1488945c04489e883e001ffc08945d04531f64531e40f1f00"
        "488b45c0488b58084589f74183e7fc4489efbeff000000e89460180089c6d1ee81e67f7f7f0025000000ff09c642807c3b03"
        "00b8ff0000ff0f48f0420fb6043b0f57c0f30f2ac0f30f105dd4f30f59c3488b8d78fffffff30f5801420fb6443b010345d0"
        "0f57c9f30f2ac8f30f594dccf30f584904420fb6443b02488b5db80f57d2f30f2ad0f30f59d3f30f585108488b034889dfff"
        "503049ffc4488b45c04863004983c6044939c40f8c51ffffff4c8b7588418b06e905ffffff488b034889df4883c4685b415c"
        "415d415e415f5dff60484883c4685b415c415d415e415f5dc3"
    ),
}


def tool(*names):
    for n in names:
        if shutil.which(n):
            return n
    sys.exit("Outil manquant : " + names[0])


def compile_abi(index, tmp):
    name, target, host = ABIS[index]
    obj, elf, raw, script = (tmp / f"{name}.{e}" for e in ("o", "elf", "bin", "ld"))
    subprocess.run([tool("clang"), "-target", target, "-Os", "-fPIC", "-ffreestanding", "-fno-stack-protector",
                    "-fno-asynchronous-unwind-tables", "-fno-unwind-tables", "-fomit-frame-pointer",
                    "-Werror=implicit-function-declaration", "-c", str(HERE / "star_rewards.c"), "-o", str(obj)], check=True)
    script.write_text("SECTIONS { . = %#x; .text : SUBALIGN(4) { *(.text.a) *(.text .text.unlikely*) "
                      "*(.rodata*) *(.text.z) } /DISCARD/ : { *(.comment) *(.note*) *(.eh_frame*) } }\n" % host)
    # Sur ARM64, rewardForId rend son resultat par x8 : star_rewards.c l'appelle a travers un relais.
    symbols = {("gameRewardForId" if name == "arm64" and k == "rewardForId" else k): v[index] for k, v in SYMBOLS.items()}
    defs = [f"--defsym={k}={v:#x}" for k, v in symbols.items()]
    subprocess.run([tool("ld.lld"), "-static", "-T", str(script), "-e", "award", *defs, str(obj), "-o", str(elf)], check=True)
    subprocess.run([tool("llvm-objcopy", "objcopy"), "-O", "binary", str(elf), str(raw)], check=True)
    code = raw.read_bytes()
    if code[-4:] != struct.pack("<f", 10.0):
        sys.exit("MULTIPLIER n'est plus a la fin du code.")
    original = bytes.fromhex(ORIGINAL[name])
    if len(code) > len(original):
        sys.exit(f"{name} : code trop long ({len(code)} octets, maximum {len(original)}).")
    nm = subprocess.run([tool("llvm-nm", "nm"), str(elf)], check=True, capture_output=True, text=True).stdout
    address = {l.split()[2]: int(l.split()[0], 16) for l in nm.splitlines()}

    def call(at, to):
        if name == "arm64":
            return struct.pack("<I", 0x94000000 | (((to - at) >> 2) & 0x3FFFFFF)).hex()
        return (b"\xe8" + struct.pack("<i", to - at - 5)).hex()

    calls = [(site[index], call(site[index], address[site[2]])) for site in CALLS]
    return host, original[:len(code)].hex(), code[:-4].hex(), calls


def literal(h):
    return (" +\n" + " " * 24).join(f'"{h[i:i + 80]}"' for i in range(0, len(h), 80))


def replace(pattern, new, text):
    text, n = re.subn(pattern, lambda m: new, text, flags=re.S)
    if n != 1:
        sys.exit("HogwartsStarRewards.kt n'a pas la forme attendue.")
    return text


def main():
    kotlin = KOTLIN.read_text()
    updated = kotlin
    with tempfile.TemporaryDirectory() as d:
        for i, abi in enumerate(ABIS):
            host, old, new, calls = compile_abi(i, Path(d))
            print(f"{abi[0]} : compile, {len(new) // 2 + 4} octets")
            pad = " " * 20
            block = (f"PotterEdit(\n{pad}0x{host:08x},\n{pad}{literal(old)},\n{pad}{literal(new)} +\n"
                     f"{' ' * 24}multiplierBytes,\n{' ' * 16}),")
            updated = replace(rf"PotterEdit\(\s*0x{host:08x},.*?multiplierBytes,\s*\),", block, updated)
            for at, code in calls:
                before = re.search(rf'PotterEdit\(0x{at:08x}, "([0-9a-f]+)"', updated).group(1)
                updated = replace(rf'PotterEdit\(0x{at:08x}, "[0-9a-f]+", "[0-9a-f]+"\)',
                                  f'PotterEdit(0x{at:08x}, "{before}", "{code}")', updated)
    if updated == kotlin:
        print("L'hexadecimal du patch correspond deja a star_rewards.c.")
    elif "--write" in sys.argv:
        KOTLIN.write_text(updated)
        print("HogwartsStarRewards.kt mis a jour.")
    else:
        print("L'hexadecimal du patch est different : relance avec --write pour le mettre a jour.")


main()
