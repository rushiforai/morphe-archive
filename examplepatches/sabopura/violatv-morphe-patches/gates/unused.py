"""Gate G5 (E2): the extension holds no class, method or field that Twitch's code cannot reach.

The entries are the extension methods the patched app calls (written by gate G4's tool). R8 traces
from them through the extension's classes, and its -printusage lists what it would remove. What the
Java compiler or the build makes on its own is not a finding:
  * constant fields (static final primitives and strings): javac copies their values into the code that
    reads them, so R8 sees no read,
  * the private empty constructor of a class that is never instantiated,
  * an enum's values() and valueOf(String), which javac writes into every enum.

usage: python -I gates/unused.py <entries.txt> <classes-dir> <out-dir> [<patched.apk>]
With the patched app, the ViolaTV classes its manifest names (the settings screen) and its layouts name (the
player's danmaku button) are entries too.
"""
import os
import pathlib
import re
import subprocess
import sys
import zipfile

SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
D8_JAR = SDK / "build-tools" / "37.0.0" / "lib" / "d8.jar"
ANDROID_JAR = SDK / "platforms" / "android-37.0" / "android.jar"
JAVA = pathlib.Path(os.environ.get("JAVA_HOME", r"C:\Program Files\Android\Android Studio\jbr")) / "bin" / "java"
PRIMITIVES = {"V": "void", "Z": "boolean", "B": "byte", "C": "char", "S": "short", "I": "int", "J": "long",
              "F": "float", "D": "double"}
CONSTANT = re.compile(r"\bstatic final (boolean|byte|char|short|int|long|float|double|java\.lang\.String) \w+$")
PRIVATE_EMPTY_CONSTRUCTOR = re.compile(r"^private void <init>\(\)$")


def java_type(descriptor):
    dims = len(descriptor) - len(descriptor.lstrip("["))
    base = descriptor[dims:]
    return (PRIMITIVES.get(base) or base[1:-1].replace("/", ".")) + "[]" * dims


def keep_rule(entry):
    """`Lpkg/Cls;->name(Ljava/lang/Object;)Z` becomes `-keep class pkg.Cls { boolean name(java.lang.Object); }`."""
    owner, rest = entry.split("->")
    name, signature = rest.split("(", 1)
    params, returns = signature.split(")")
    params = ",".join(java_type(p) for p in re.findall(r"\[*(?:[VZBCSIJFD]|L[^;]+;)", params))
    return f"-keep class {java_type(owner)} {{ {java_type(returns)} {name}({params}); }}"


def findings(usage):
    """Unused classes and members from R8's -printusage output, minus what the compiler makes on its own."""
    found, owner = [], None
    for line in usage.splitlines():
        if not line.strip():
            continue
        if not line.startswith(" "):
            owner = line.rstrip(":")
            if not line.endswith(":"):
                found.append(f"class {owner}")
            continue
        member = line.strip()
        if CONSTANT.search(member) or PRIVATE_EMPTY_CONSTRUCTOR.match(member):
            continue
        found.append(f"{owner}: {member}")
    return found


def manifest_classes(apk):
    """ViolaTV's classes the patched manifest names (activities and the like): Android starts those itself."""
    aapt2 = SDK / "build-tools" / "37.0.0" / ("aapt2.exe" if os.name == "nt" else "aapt2")
    tree = subprocess.run([str(aapt2), "dump", "xmltree", str(apk), "--file", "AndroidManifest.xml"],
                          capture_output=True, text=True, check=True).stdout
    return sorted(set(re.findall(r':name\(0x01010003\)="(io\.github\.sabopura\.violatv\.[\w.$]+)"', tree)))


def layout_classes(apk):
    """ViolaTV's views the patched layouts name: Android's layout inflater makes those itself, by name, with the
    (Context, AttributeSet) constructor. A compiled layout keeps the name in its string pool, as UTF-8 or UTF-16."""
    names = set()
    pattern = re.compile(r"io\.github\.sabopura\.violatv\.[\w.$]+")
    with zipfile.ZipFile(apk) as z:
        for name in z.namelist():
            if re.match(r"res/layout[^/]*/.+\.xml$", name):
                data = z.read(name)
                for text in (data.decode("latin-1"), data.decode("utf-16-le", "replace"), data[1:].decode("utf-16-le", "replace")):
                    names.update(pattern.findall(text))
    return sorted(names)


def implementing_classes(apk):
    """ViolaTV classes a patch made implement one of the app's interfaces (ledger entries "Implements
    <class> <interface>"): the app calls their methods through that interface, which javac never saw."""
    with zipfile.ZipFile(apk) as z:
        for name in z.namelist():
            if re.fullmatch(r"classes\d*\.dex", name):
                dex = z.read(name)
                start = dex.find(b'{"twitch":')
                if start >= 0:
                    ledger = dex[start:dex.index(b"\0", start)].decode("utf-8")
                    return sorted(set(java_type(t) for t in re.findall(r'"Implements (L[^ ;]+;) ', ledger)))
    return []


def main(argv):
    if len(argv) not in (4, 5):
        sys.exit(__doc__)
    entries, classes, out = pathlib.Path(argv[1]), pathlib.Path(argv[2]), pathlib.Path(argv[3])
    out.mkdir(parents=True, exist_ok=True)
    rules = [keep_rule(e) for e in entries.read_text().split() if e]
    class_files = list(classes.rglob("*.class"))
    if not rules or not class_files:
        print(f"G5: nothing to check ({len(rules)} entry methods, {len(class_files)} class files)")
        return 2
    # A class Android starts from the manifest is live with its constructor; R8 then keeps the
    # framework methods it overrides (onCreate and the like).
    rules += [f"-keep class {name} {{ <init>(); }}" for name in (manifest_classes(argv[4]) if len(argv) == 5 else [])]
    rules += [f"-keep class {name} {{ <init>(android.content.Context, android.util.AttributeSet); }}"
              for name in (layout_classes(argv[4]) if len(argv) == 5 else [])]
    rules += ["-keepclassmembers enum * { public static **[] values(); public static ** valueOf(java.lang.String); }"]
    rules += [f"-keep class {name} {{ public <methods>; }}" for name in (implementing_classes(argv[4]) if len(argv) == 5 else [])]
    usage_file = out / "usage.txt"
    rules += ["-dontobfuscate", "-dontoptimize", "-ignorewarnings", "-dontwarn **",
              f"-printusage {usage_file.resolve().as_posix()}"]
    (out / "rules.pro").write_text("\n".join(rules) + "\n", encoding="utf-8")
    program = out / "program.jar"
    with zipfile.ZipFile(program, "w") as z:
        for f in classes.rglob("*.class"):
            z.write(f, f.relative_to(classes).as_posix())
    (out / "r8").mkdir(exist_ok=True)
    result = subprocess.run([str(JAVA), "-cp", str(D8_JAR), "com.android.tools.r8.R8", "--release", "--min-api", "26",
                             "--output", str(out / "r8"), "--pg-conf", str(out / "rules.pro"), "--lib", str(ANDROID_JAR),
                             str(program)], capture_output=True, text=True)
    if result.returncode != 0:
        sys.exit(f"R8 failed:\n{result.stdout[-1500:]}{result.stderr[-1500:]}")
    found = findings(usage_file.read_text(encoding="utf-8") if usage_file.exists() else "")
    print(f"entries: {len(rules) - 5} (methods Twitch calls, classes the manifest and layouts name, classes that took on an app interface)")
    for f in found:
        print(f"  UNUSED {f}")
    print("G5", "FAIL" if found else "PASS", len(found))
    return 1 if found else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
