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
    "getAmount":              (0x3e92458, 0x3f05030),
    "setAmount":              (0x3e91680, 0x3f04230),
    "STAR_CALLBACK_VTABLE":   (0x497dd30, 0x4ab2780),
}

# nom, cible clang, emplacement du code, appels detournes (vers award, vers shown_stub)
ABIS = [
    ("arm64", "aarch64-linux-android28", 0x46cd4a8, 0x3428f50, 0x2324e78),
    ("x64", "x86_64-linux-android28", 0x47f8f50, 0x33eb54e, 0x21d565d),
]

# Octets d'origine du jeu a cet emplacement : le patch les verifie avant de les remplacer.
ORIGINAL = {
    "arm64": (
        "001100b4ff0303d1ed33036deb2b046de923056dfd7b06a9fc6f07a9fa6708a9f85f09a9f6570aa9f44f0ba9fd8301910800"
        "40f90940201e00102e1ef50301aa370040b941008052081140f92840201ef40302aaf30300aa00013fd6a80a40b9f87a1f53"
        "f71300f91f050071f81f00b96b0f0054ff0a00716d0d0054f9031f2afa031faae80a00d1dc008052e80300f909000014fae7"
        "40a9a80a80b9f81f40b9f71340f95a0700913903180b5f0308eb6a0d0054a81640f900697a38a80e40f91ffc0071e81700f9"
        "80000054c00000351600a8520700001416009852f61fa87204000014e11f805234f50594f603002a287f7f93e91740f9187f"
        "1a1bfae700a9f90340f92801088b1b11009177034079e8ff9f52ff0208ebe0fbff54e81740f9a90a40f9e00313aa850a40bd"
        "7ae35f78e103162a08d978781f2003d50825bc9b090540790001407d0109407d2805001100d8217e23d8217e0201221e8112"
        "402d680240f90004091f081940f94110081f6214091f00013fd6a80a40f9850a40bde00313aa4823bc9be103162a09054079"
        "0001407d0109407d2805001100d8217e23d8217e0201221e8112402d680240f90004091f081940f94110081f6214091f0001"
        "3fd6a80a40f9850a40bde00313aae822bc9be103162a090540790001407d0109407d2805001100d8217e23d8217e0201221e"
        "8112402d680240f90004091f081940f94110081f6214091f00013fd6390700f17b0b0091a1f7ff549effff17c0035fd6f603"
        "1faa04000014d6060091dfc228eb4a010054a91640f92069763860ffff341ffc007120ffff54e11f8052daf40594a80a40b9"
        "f5ffff17680240f9e00313aa082540f900013fd6680240f900102f1ee00313aa21008052081140f9"
    ),
    "x64": (
        "554889e54157415641554154534881ec880000004885ff0f84780200004989f54889fb48899578fffffff30f1145d4f30f11"
        "4dd08b06488945b0488b07f30f1005cb6609fdbe02000000ff5020418b450885c04c896db80f8e80020000488b4db083f902"
        "0f8e3d020000448d340989c8488945904531ff4531e4448975cceb234c8b65a049ffc44c8b6db849634508448b75cc4c8b7d"
        "984501f74939c40f8d3a020000498b4518488945a8498b4528420fb63c2083ff3f741785ff7523c745c000000040eb27662e"
        "0f1f840000000000c745c000c0ff40eb140f1f8000000000beff000000e8d65e18008945c04c897d984d63c74d01c04489f0"
        "4c8965a0410fafc44898488945884c0345a841bd020000004c894580662e0f1f840000000000470fb73c684981ffffff0000"
        "0f844effffff488b45a8488b4d880fb70448488b4db8488b491001c08d04400fb714010f57c0f30f2ac2f30f104dd4f30f59"
        "c10f28d94c8bb578fffffff3410f58060fb7540102ffc20f57c9f30f2aca4989dc430fb75c68fef30f594dd0f3410f584e04"
        "0fb74401040f57d2f30f2ad0f30f59d3f3410f585608498b04244c89e78b75c0ff5030488b45b8488b401001db8d0c5b4c89"
        "e30fb714080f57c0f30f2ac2f30f105dd4f30f59c3f3410f58060fb7540802ffc20f57c9f30f2acaf30f594dd0f3410f584e"
        "040fb74408040f57d2f30f2ad0f30f59d3f3410f585608498b04244c89e7448b65c04489e6ff5030488b45b8488b40104501"
        "ff438d0c7f0fb714080f57c0f30f2ac2f30f105dd4f30f59c3f3410f58060fb7540802ffc20f57c9f30f2acaf30f594dd0f3"
        "410f584e040fb74408040f57d2f30f2ad0f30f59d3f3410f585608488b034889df4489e6ff50304c"
    ),
}


def tool(*names):
    for n in names:
        if shutil.which(n):
            return n
    sys.exit("Outil manquant : " + names[0])


def compile_abi(index, tmp):
    name, target, host, call_award, call_shown = ABIS[index]
    obj, elf, raw, script = (tmp / f"{name}.{e}" for e in ("o", "elf", "bin", "ld"))
    subprocess.run([tool("clang"), "-target", target, "-Os", "-fPIC", "-ffreestanding", "-fno-stack-protector",
                    "-fno-asynchronous-unwind-tables", "-fno-unwind-tables", "-fomit-frame-pointer",
                    "-Werror=implicit-function-declaration", "-c", str(HERE / "star_rewards.c"), "-o", str(obj)], check=True)
    script.write_text("SECTIONS { . = %#x; .text : SUBALIGN(4) { *(.text.a) *(.text.b) *(.text.c) *(.text .text.unlikely*) "
                      "*(.rodata*) *(.text.z) } /DISCARD/ : { *(.comment) *(.note*) *(.eh_frame*) } }\n" % host)
    defs = [f"--defsym={k}={v[index]:#x}" for k, v in SYMBOLS.items()]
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

    calls = [(call_award, call(call_award, address["award"])), (call_shown, call(call_shown, address["shown_stub"]))]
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
