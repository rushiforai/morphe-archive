#!/usr/bin/env python3
"""Does the editor's compiled extension still link against Morphe's extension library?

The editor is one build for every Morphe version. Its classes call Morphe's own (Setting, Utils,
Logger), which come from whichever Morphe Patches the app was patched with. When Morphe changes a
constructor or a field, the editor still compiles against the library version it pins and then
fails on the phone (Dec 16: no entry in Morphe settings on Morphe patches 2.7.0-dev.4, whose
library 2.5.0-dev.3 changed the Setting constructors). This reads every Morphe class, method and
field the compiled classes name and looks each one up in the library of the Morphe releases in use.

    python scripts/check_morphe_api.py [<library version> ...]

With no version: the library of the latest Morphe Patches release and of the latest pre-release.
Needs a JDK (javap) and the compiled classes:
    ./gradlew :extensions:visualeditor:compileReleaseJavaWithJavac
Names looked up by reflection (Class.forName, getField) are strings, which this does not see:
list them in BY_NAME.
"""
import glob, io, json, os, re, subprocess, sys, urllib.request, zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
UPSTREAM = "MorpheApp/morphe-patches"
LIBRARY = "https://repo1.maven.org/maven2/io/github/morpheapp/morphe-extensions-library/{v}/morphe-extensions-library-{v}.aar"
MORPHE = "app/morphe/extension/"
OWN = "app/morphe/extension/youtube/visualeditor/"
OBJECT = {("getClass", "()Ljava/lang/Class;"), ("hashCode", "()I"), ("toString", "()Ljava/lang/String;"),
          ("equals", "(Ljava/lang/Object;)Z")}
# Members the editor reaches by name, with a fallback: a missing one costs a feature, not the editor.
# LiveSettings.blockedBy reads a locked setting's rule to name the settings that hold it locked.
# SettingsBridge.saveAll sets many values without a write of the settings file for each.
BY_NAME = {("app/morphe/extension/shared/settings/Setting", "availability",
            "Lapp/morphe/extension/shared/settings/Setting$Availability;"),
           ("app/morphe/extension/shared/settings/Setting", "setValueFromString", "(Ljava/lang/String;)V")}


def fetch(url):
    request = urllib.request.Request(url, headers={"User-Agent": "check-morphe-api"})
    token = os.environ.get("GH_TOKEN") or os.environ.get("GITHUB_TOKEN")
    if token and url.startswith("https://api.github.com/"):
        request.add_header("Authorization", "Bearer " + token)
    with urllib.request.urlopen(request, timeout=60) as response:
        return response.read()


def javap(*args):
    return subprocess.run(["javap", *args], capture_output=True, text=True, encoding="utf-8", errors="replace").stdout


def versions_in_use():
    """{library version: the Morphe release that uses it}, for the latest release and the latest pre-release."""
    releases = json.loads(fetch(f"https://api.github.com/repos/{UPSTREAM}/releases?per_page=50"))
    tags = [releases[0]["tag_name"]] + [r["tag_name"] for r in releases if not r["prerelease"]][:1]
    found = {}
    for tag in tags:
        toml = fetch(f"https://raw.githubusercontent.com/{UPSTREAM}/{tag}/gradle/libs.versions.toml").decode()
        found.setdefault(re.search(r'^morphe-patches-library\s*=\s*"([^"]+)"', toml, re.M).group(1), tag)
    return found


def references(classes):
    """The Morphe classes and members the editor's class files name: {(owner, name, descriptor)}; a class alone has name None."""
    files = glob.glob(os.path.join(classes, "**", "*.class"), recursive=True)
    refs = set()
    for line in javap("-v", "-p", *files).splitlines():
        m = re.search(r"= (Class|Methodref|InterfaceMethodref|Fieldref)\s+\S+\s+// +(\S+)$", line)
        if not m:
            continue
        kind, text = m.groups()
        text = text.strip('"')
        if kind == "Class":
            owner, name, desc = re.sub(r"^\[+L(.*);$", r"\1", text), None, None
        else:
            owner, rest = text.split(".", 1)
            name, desc = rest.split(":", 1)
            name = name.strip('"')
        if owner.startswith(MORPHE) and not owner.startswith(OWN):
            refs.add((owner, name, desc))
    return files, refs


class Library:
    def __init__(self, version):
        aar = zipfile.ZipFile(io.BytesIO(fetch(LIBRARY.format(v=version))))
        self.jar = os.path.join(ROOT, "build", "morphe-api", version + ".jar")
        os.makedirs(os.path.dirname(self.jar), exist_ok=True)
        with open(self.jar, "wb") as f:
            f.write(aar.read("classes.jar"))
        self.names = set(zipfile.ZipFile(self.jar).namelist())
        self.seen = {}

    def members(self, owner):
        """(members declared in the class, its parents), or None for a class the library does not hold."""
        if owner not in self.seen:
            self.seen[owner] = None
            if owner + ".class" in self.names:
                out = javap("-p", "-s", "-cp", self.jar, owner.replace("/", "."))
                declared, last = set(), None
                header = next((l for l in out.splitlines() if re.search(r"\b(class|interface|enum) ", l)), "")
                header = re.sub(r"<[^{]*?>(?=[ ,{])", "", header)  # generic arguments
                parents = [p.replace(".", "/") for part in re.findall(r"(?:extends|implements) ([\w.$, ]+)", header)
                           for p in part.replace(" ", "").split(",")]
                for line in out.splitlines():
                    line = line.strip()
                    if line.startswith("descriptor: ") and last:
                        declared.add((last, line[len("descriptor: "):]))
                    elif line.endswith(";"):
                        head = line.split("(")[0].split()[-1].rstrip(";")
                        last = "<init>" if "(" in line and head == owner.replace("/", ".") else head
                self.seen[owner] = (declared, parents)
        return self.seen[owner]

    def has(self, owner, name, desc):
        """True, False, or None when the member would come from a class outside the library (Enum, Android)."""
        known = self.members(owner)
        if known is None:
            return False if owner.startswith(MORPHE) else None
        if name is None or (name, desc) in known[0]:
            return True
        if (name, desc) in OBJECT:
            return None  # javac names the interface as the owner of getClass() called on one
        answers = [self.has(parent, name, desc) for parent in known[1] if parent != "java/lang/Object"]
        return True if True in answers else None if None in answers else False


def main():
    found = glob.glob(os.path.join(ROOT, "extensions", "visualeditor", "build", "intermediates", "javac", "*", "*", "classes"))
    if not found:
        sys.exit("No compiled classes: run ./gradlew :extensions:visualeditor:compileReleaseJavaWithJavac first.")
    files, refs = references(found[0])
    if not refs:
        sys.exit(f"No Morphe class named in {len(files)} class files: javap missing, or its output changed.")
    refs |= BY_NAME
    versions = {v: "asked for" for v in sys.argv[1:]} or versions_in_use()
    failed = False
    for version, release in versions.items():
        library = Library(version)
        missing = sorted(r for r in refs if library.has(*r) is False)
        failed |= bool(missing)
        print(f"Morphe library {version} ({release}): {len(refs)} classes and members named, {len(missing)} missing")
        for owner, name, desc in missing:
            print("  missing: " + owner.replace("/", ".") + (f".{name} {desc}" if name else " (class)"))
    if failed:
        print("The editor would fail on that Morphe version: reach what changed in a way that works on both\n"
              "(see VisualEditorSettings.ENABLED and WebEditorDialog.exported for two ways).")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
