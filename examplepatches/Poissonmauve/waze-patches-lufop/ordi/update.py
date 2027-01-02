#!/usr/bin/env python3
"""Updates Waze, Google Maps and Lufop on the phone plugged into this Mac, without Claude. See README.md.

For each app: the newest tested patches from GitHub, the same original file and the same patches as on the phone, signed
with Morphe Manager's own key, installed over the app so that its data stays. Nothing is ever uninstalled.
"""
import hashlib, json, pathlib, re, shutil, subprocess, sys, time, zipfile

HOME = pathlib.Path.home()
HERE = HOME / "Library/Application Support/Patchs"  # key, list of patches, downloads: never in the repo
DOWNLOADS = HOME / "Downloads"
RAW = "https://raw.githubusercontent.com/Poissonmauve/waze-patches-lufop/main/"
RELEASES = "https://github.com/Poissonmauve/waze-patches-lufop/releases/download/"
LUFOP_PAGE = "https://lufop.net/telechargement-radars-asc-csv/"
LUFOP_OLD_DAYS = 35
KEY_PASSWORD = "Morphe"  # the one Morphe Manager gives every key it makes: it protects nothing, the file itself is the secret

# name, where the newest version is announced, the original app, and the names it can have on the phone
APPS = [
    ("Waze", "patches-bundle.json", "com.waze", r"com\.waze"),
    ("Google Maps", "maps/patches-bundle.json", "com.google.android.apps.maps", r"org\.ungoogled\.android\.apps\.maps"),
]


class Stop(Exception):
    """What the person has to know or do, in their words."""


def run(*args, timeout=120):
    done = subprocess.run([str(a) for a in args], capture_output=True, text=True, errors="replace", timeout=timeout)
    return done.returncode, done.stdout + done.stderr


def find(name, *places):
    found = shutil.which(name) or next((str(p) for p in places if p.exists()), None)
    if not found:
        raise Stop(f"Il manque « {name} » sur ce Mac.")
    return found


def fetch(url):
    """With curl, which knows the Mac's certificates; not every Python does."""
    return subprocess.run(["curl", "-fsSL", "--retry", "2", url], check=True, capture_output=True, timeout=300).stdout


def phones(listing):
    """Serials of the phones that answer, from "adb devices"."""
    lines = [l.split("\t") for l in listing.splitlines() if "\t" in l]
    if any(state.startswith("unauthorized") for _, state in lines):
        raise Stop("Sur le téléphone, accepte « Autoriser le débogage USB », puis recommence.")
    ready = [serial for serial, state in lines if state.startswith("device")]
    if not ready:
        raise Stop("Aucun téléphone trouvé. Branche-le, déverrouille-le et active le débogage USB, puis recommence.")
    return ready


def installed(packages, pattern):
    """The one patched app on the phone, or None. Several: none is touched."""
    found = [p for p in re.findall(r"^package:(\S+)", packages, re.M) if re.fullmatch(pattern, p)]
    return found[0] if len(found) == 1 else None


def original(package, versions, folder):
    """The newest untouched file for one of these versions, by the name APKMirror gives it."""
    files = [f for f in folder.iterdir() if f.suffix in (".apkm", ".apk", ".apks", ".xapk")
             and any(re.match(re.escape(f"{package}_{v}") + r"[-_.]", f.name) for v in versions)] if folder.is_dir() else []
    return max(files, key=lambda f: f.stat().st_mtime, default=None)


def selection(exported, pointer, package):
    """Patches and options chosen in Morphe Manager, from its "Patch selections" or settings export. None: not there."""
    exported = exported.get("selections") or exported
    for bundle in exported.get("bundles", [exported]):
        source = (bundle.get("bundleSource") or "").lower()
        names = (bundle.get("selections") or {}).get(package)
        if names and "waze-patches-lufop" in source and ("/maps/" in source) == pointer.startswith("maps/"):
            return names, ((bundle.get("options") or {}).get(package) or {})
    return None


def patch_flags(names, options):
    flags = ["--exclusive"]
    for name in names:
        flags += ["-e", name]
        flags += [f"-O{key}={value}" for key, value in options.get(name, {}).items()]
    return flags


def install_problem(output):
    """Why Android refused, in plain words. Nothing has changed on the phone."""
    if "UPDATE_INCOMPATIBLE" in output or "signatures do not match" in output:
        return "la clé de signature n'est pas celle du téléphone. Exporte-la de nouveau depuis Morphe."
    if "VERSION_DOWNGRADE" in output:
        return "la version du téléphone est plus récente."
    if "USER_RESTRICTED" in output or "VERIFICATION" in output or "no_install" in output:
        return "Android bloque l'installation. Mets la Protection avancée en pause, puis recommence."
    return output.strip().splitlines()[-1] if output.strip() else "raison inconnue."


def lufop_zip(folder):
    """The Lufop zip with the newest data there, and its date: its files are named like FRFixeFR50.asc."""
    best = None, None
    for f in folder.glob("*.zip"):
        try:
            with zipfile.ZipFile(f) as z:
                made = max((i.date_time for i in z.infolist() if re.search(r"(^|/)[A-Z]{2}[A-Z][^/]*\.asc$", i.filename, re.I)), default=None)
            if made and (best[1] is None or made > best[1]):
                best = f, made
        except (zipfile.BadZipFile, OSError):
            pass
    return best


def take(name, what):
    """A file exported from Morphe: kept here, or just arrived in Downloads, on the Mac or on the phone."""
    kept = HERE / name
    arrived = max(DOWNLOADS.glob(what), key=lambda f: f.stat().st_mtime, default=None)
    if arrived and (not kept.exists() or arrived.stat().st_mtime > kept.stat().st_mtime):
        shutil.move(arrived, kept)
        kept.chmod(0o600)
    return kept if kept.exists() else None


class Phone:
    def __init__(self, adb, serial, state):
        self.adb, self.serial, self.state = adb, serial, state.setdefault(serial, {})
        self.name = self.shell("getprop ro.product.model").strip() or serial
        self.packages = self.shell("pm list packages")

    def shell(self, command):
        return run(self.adb, "-s", self.serial, "shell", command)[1]

    def pull_exports(self):
        """Morphe writes its exports in the phone's Download folder."""
        for line in self.shell("ls /sdcard/Download/").splitlines():
            if re.fullmatch(r"Morphe[\w .()-]*\.p12|morphe_[\w .()-]*\.json", line.strip()):
                target = DOWNLOADS / line.strip()
                if not target.exists() and not (HERE / ("Morphe.p12" if target.suffix == ".p12" else "selection.json")).exists():
                    run(self.adb, "-s", self.serial, "pull", "/sdcard/Download/" + line.strip(), target)
                    if target.suffix == ".p12" and target.exists():
                        print("La clé est copiée sur ce Mac : supprime maintenant celle du dossier Download du téléphone.", flush=True)

    def pull_lufop(self):
        """A Lufop zip downloaded on the phone counts as well."""
        names = [l.strip() for l in self.shell("ls -t /sdcard/Download/").splitlines()
                 if re.fullmatch(r"Lufop[\w .()-]*\.zip", l.strip(), re.I)]
        if names:
            run(self.adb, "-s", self.serial, "pull", "/sdcard/Download/" + names[0], HERE / f"lufop-{re.sub(r'[^A-Za-z0-9]', '_', self.serial)}.zip")

    def update(self, app, pointer, package, pattern, morphe):
        on_phone = installed(self.packages, pattern)
        if not on_phone:
            return None
        newest = json.loads(fetch(RAW + pointer))
        version, url = newest["version"], newest["download_url"]
        if self.state.get(package) == version:
            return f"{app} : déjà à jour ({version})"
        if not url.startswith(RELEASES):
            raise Stop("adresse de téléchargement inattendue, rien n'a été fait.")
        bundle = HERE / url.rsplit("/", 1)[1]
        if not bundle.exists():
            partial = bundle.with_suffix(".part")
            partial.write_bytes(fetch(url))
            partial.rename(bundle)

        listed = run(morphe, "list-versions", "--patches", bundle, "-f", package)[1]
        versions = re.findall(r"(\d+(?:\.\d+){2,})[^\n]*\(\d+ patch", listed)
        source = original(package, versions, DOWNLOADS) or original(package, versions, HERE)
        if not source:
            wanted = versions[0] if versions else "?"
            run("open", f"https://www.apkmirror.com/?post_type=app_release&searchtype=apk&s={package}+{wanted}")
            raise Stop(f"il faut le fichier d'origine {wanted}. La page de téléchargement s'est ouverte : "
                       "laisse le fichier dans Téléchargements, puis recommence.")
        key = take("Morphe.p12", "Morphe*.p12")
        if not key:
            raise Stop("il manque la clé. Dans Morphe : Paramètres → Clé de signature → Exporter, dans le dossier "
                       "Download du téléphone. Puis recommence (une seule fois).")
        chosen = take("selection.json", "morphe_*.json")
        chosen = chosen and selection(json.loads(chosen.read_text()), pointer, package)
        print(f"{app} : " + (f"tes {len(chosen[0])} patchs" if chosen else "les patchs conseillés"), flush=True)

        print(f"{app} : préparation de la {version}, quelques minutes…", flush=True)
        made = HERE / f"{package}-{version}.apk"
        code, log = run(morphe, "patch", "-p", bundle, *(patch_flags(*chosen) if chosen else ()), "--keystore", key, "--keystore-password", KEY_PASSWORD, "-o", made, source, timeout=1800)
        (HERE / "journal.txt").write_text(log)
        if code or not made.exists():
            raise Stop("la préparation a échoué, le téléphone n'a pas été touché. Détails dans journal.txt (dossier Patchs).")
        code, log = run(self.adb, "-s", self.serial, "install", "-r", made, timeout=600)
        made.unlink()
        if code or "Success" not in log:
            raise Stop("pas installé : " + install_problem(log))
        self.state[package] = version
        bundle.unlink()
        return f"{app} : mis à jour en {version}"

    def lufop(self, file):
        """Leaves the zip where both apps look for it when they start; they delete it once read."""
        mark = hashlib.sha256(file.read_bytes()).hexdigest()
        for app, _, package, pattern in APPS:
            on_phone = installed(self.packages, pattern)
            if not on_phone or self.state.get("lufop " + package) == mark:
                continue
            folder = f"/sdcard/Android/data/{on_phone}/files"
            if run(self.adb, "-s", self.serial, "push", file, folder + "/lufop.zip")[0]:
                yield f"Lufop dans {app} : pas copié. Ouvre {app} une fois, puis recommence."
                continue
            self.shell(f"am force-stop {on_phone}; monkey -p {on_phone} -c android.intent.category.LAUNCHER 1")
            for _ in range(20):
                time.sleep(2)
                if "lufop.zip" not in self.shell(f"ls {folder}"):
                    self.state["lufop " + package] = mark
                    yield f"Lufop dans {app} : zones à jour"
                    break
            else:
                self.shell(f"rm -f {folder}/lufop.zip")
                yield f"Lufop dans {app} : pas importé. Cette version de {app} est trop ancienne, mets-la à jour d'abord."


def main():
    HERE.mkdir(parents=True, exist_ok=True)
    HERE.chmod(0o700)
    memory = HERE / "state.json"
    state = json.loads(memory.read_text()) if memory.exists() else {}
    said = []

    def say(line):
        if line:
            said.append(line)
            print(line, flush=True)

    try:
        adb = find("adb", HOME / "Library/Android/sdk/platform-tools/adb", pathlib.Path("/opt/homebrew/bin/adb"))
        serials = phones(run(adb, "devices")[1])
        if not (shutil.which("morphe") or pathlib.Path("/opt/homebrew/bin/morphe").exists()):
            print("Installation de Morphe sur ce Mac (une seule fois)…", flush=True)
            run(find("brew", pathlib.Path("/opt/homebrew/bin/brew")), "install", "morphe", timeout=1800)
        morphe = find("morphe", pathlib.Path("/opt/homebrew/bin/morphe"))
        everyone = [Phone(adb, serial, state) for serial in serials]
        for phone in everyone:
            phone.pull_lufop()
        file, made = max((lufop_zip(DOWNLOADS), lufop_zip(HERE)), key=lambda found: found[1] or ())
        for phone in everyone:
            print(f"— {phone.name}", flush=True)
            phone.pull_exports()
            for app, pointer, package, pattern in APPS:
                try:
                    say(phone.update(app, pointer, package, pattern, morphe))
                except Stop as e:
                    say(f"{app} : {e}")
                except (OSError, ValueError, KeyError, subprocess.SubprocessError) as e:
                    say(f"{app} : pas de réponse ou réponse inattendue ({type(e).__name__}). Recommence plus tard.")
                memory.write_text(json.dumps(state, indent=1))
            for line in phone.lufop(file) if file else ():
                say(line)
                memory.write_text(json.dumps(state, indent=1))
        if not file or time.time() - time.mktime(made + (0, 0, -1)) > LUFOP_OLD_DAYS * 86400:
            run("open", LUFOP_PAGE)
            say(f"Lufop : {'tes zones datent du %02d/%02d/%d' % made[2::-1] if file else 'aucun fichier'}. La page s'est ouverte : télécharge "
                "« Zones de danger Europe ASC » s'il est plus récent, puis recommence.")
    except Stop as e:
        say(str(e))
    return said


if __name__ == "__main__":
    print("Mise à jour de Waze, Google Maps et Lufop\n")
    if not main():
        print("Rien à faire.")
    if sys.stdin.isatty():
        input("\nTerminé. Entrée pour fermer.")
