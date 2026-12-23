"""Run the pinned Desktop engine against a user-supplied stock APK, never a decode."""
from concurrent.futures import ThreadPoolExecutor
import hashlib
import itertools
import os
from pathlib import Path
import re
import shutil
import struct
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from zipfile import ZipFile, ZIP_STORED

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "out"
STOCK = ROOT / "SofaBaton.apk"
SHA256 = "c4db3231ce855fd86a1d77f8249720574de1ae5837e9c66155c1203a0601ca9c"
STRINGS = ROOT / "patches/src/main/resources/addresources"
FEATURES = {
    "updates": "Manual updates",
    "catalogues": "IR & Bluetooth catalogues",
    "lighting": "Lighting integrations",
    "backup": "Encrypted local backup & restore",
    "account": "Account-free setup",
}
BASE = "Privacy baseline"
# Groups that install the shared preferences implementation and own x2_* strings.
# Account-free setup is compile-time only and installs neither.
PREFERENCES_GROUPS = ("updates", "catalogues", "lighting", "backup")
LOCALES = ("", "en-rUS", "de", "fr", "ja-rJP", "zh-rCN", "zh-rTW")
# (stock, account-free) values per locale; "" is the default locale.
ACCOUNT_STRINGS = {
    "error_prov_step_4": {
        "": ("Failed to configure node Association",
             "Cloud account access skipped (expected without account)"),
        "en-rUS": ("Failed to configure node Association",
                   "Cloud account access skipped (expected without account)"),
        "de": ("Konfiguration des Knotens Association fehlgeschlagen.",
               "Cloud-Kontozugriff übersprungen (ohne Konto erwartet)"),
        "fr": ("Échec de la configuration de l’association du noeud.",
               "Accès au compte cloud ignoré (normal sans compte)"),
        "ja-rJP": ("ノード関連付けの設定に失敗しました",
                   "クラウドアカウント接続をスキップしました（アカウントなしでは想定内です）"),
        "zh-rCN": ("配置节点关联失败", "已跳过云账户连接（无账户属预期）"),
        "zh-rTW": ("配置節點關聯失敗", "已略過雲端帳戶連線（無帳戶屬預期）"),
    },
    "error_prov_step_5": {
        "": ("Failed to confirm node Association",
             "Node association skipped (expected without account)"),
        "en-rUS": ("Failed to confirm node Association",
                   "Node association skipped (expected without account)"),
        "de": ("Fehler beim Bestätigen der Knotenverbindung.",
               "Knotenzuordnung übersprungen (ohne Konto erwartet)"),
        "fr": ("Échec de la confirmation de l’association du nœud",
               "Association du nœud ignorée (normal sans compte)"),
        "ja-rJP": ("ノード関連の確認に失敗しました",
                   "ノード関連付けをスキップしました（アカウントなしでは想定内です）"),
        "zh-rCN": ("确认节点关联失败", "已跳过节点关联（无账户属预期）"),
        "zh-rTW": ("確認節點關聯失敗", "已略過節點關聯（無帳戶屬預期）"),
    },
    "error_provisioning": {
        "": ("Configuration failed, please reconfigure",
             "Cloud link skipped - this is expected without an account. Tap OK to finish local setup."),
        "en-rUS": ("Configuration failed, please reconfigure",
                   "Cloud link skipped - this is expected without an account. Tap OK to finish local setup."),
        "de": ("Konfiguration fehlgeschlagen, bitte erneut konfigurieren",
               "Cloud-Verknüpfung übersprungen - ohne Konto erwartet. Zum Abschluss OK tippen."),
        "fr": ("Configuration failed, please reconfigure",
               "Liaison cloud ignorée - normal sans compte. Appuyez sur OK pour terminer la configuration locale."),
        "ja-rJP": ("構成に失敗しました。再構成してください",
                   "クラウド連携をスキップしました。アカウントなしでは想定内です。OKを押してローカル設定を完了してください。"),
        "zh-rCN": ("配置失败，请重新配置", "已跳过云端绑定，无账户时属预期。请点击确定完成本地配置。"),
        "zh-rTW": ("配置失敗，請重新配置", "已略過雲端綁定，無帳戶時屬預期。請按確定完成本機設定。"),
    },
}


def require(ok, message):
    if not ok:
        raise ValueError(message)


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def check_input(path):
    require(path.is_file() and digest(path) == SHA256,
            f"Provide original SofaBaton 4.1.6 (167) at {path}, SHA-256 {SHA256}")


def check_strings(root=STRINGS):
    groups = {}
    for locale in ("values", "values-de", "values-en-rUS", "values-fr", "values-ja-rJP",
                   "values-zh-rCN", "values-zh-rTW"):
        current = {}
        seen = set()
        for group in ["preferences", *PREFERENCES_GROUPS]:
            resources = ET.parse(root / locale / group / "strings.xml").getroot()
            current[group] = {}
            for node in resources:
                name = node.attrib["name"]
                value = "".join(node.itertext()).strip()
                require(node.tag == "string" and name.startswith("x2_") and name not in seen and value,
                        f"{locale}/{group}: duplicate or invalid {name}")
                seen.add(name)
                current[group][name] = sorted(re.findall(r"%(?:\d+\$)?[a-zA-Z%]", value))
        require(not groups or current == groups, f"String keys or format mismatch in {locale}")
        groups = current
    defined = set().union(*groups.values())
    for module in ("sofabaton", "catalogues", "backup"):
        for source in (ROOT / "extensions" / module / "src/main/java").rglob("*.java"):
            keys = set(re.findall(r'"(x2_[a-z0-9_]+)"', source.read_text()))
            require(keys <= defined, f"{source.name}: missing resources {sorted(keys - defined)}")
    return groups


def dump(kind, apk, *args):
    return subprocess.check_output(["aapt2", "dump", kind, apk, *args], text=True)


def ids(path):
    return parse_ids(dump("resources", path))


def parse_ids(table):
    return {name: number for number, name in re.findall(
        r"^    resource (0x[0-9a-f]+) (\S+)", table, re.M)}


def verify_ids(original, result):
    changes = []
    for key, number in original.items():
        if result.get(key) == number:
            continue
        # ARSCLib aliases 38 long and two non-ASCII identifiers in this stock
        # table. Accept only the exact generated alias at the same numeric ID.
        kind, name = key.split("/", 1)
        if (kind == "string" and (len(name) > 100 or not name.isascii())
                and key not in result and result.get(f"string/string_{number}") == number):
            continue
        changes.append(key)
    require(not changes, f"Changed stock resource identifiers: {changes[:5]}")


def string_values(table, names):
    values = {name: {} for name in names}
    entries = rf"^    resource 0x[0-9a-f]+ string/({'|'.join(names)})\n((?:      \([^\n]+\n)+)"
    for match in re.finditer(entries, table, re.M):
        for locale, value in re.findall(r'^      \(([^)]*)\) "(.*)"$', match[2], re.M):
            values[match[1]][locale] = value
    return values


def check_resources(path, selected, original, strings):
    prefs = any(group in selected for group in PREFERENCES_GROUPS)
    with ZipFile(path) as archive:
        require(archive.testzip() is None and len(archive.namelist()) == len(set(archive.namelist())),
                "Duplicate or corrupt APK entry")
        for item in archive.infolist():
            native = item.filename.startswith("lib/") and item.filename.endswith(".so")
            if native or item.filename == "resources.arsc":
                archive.fp.seek(item.header_offset + 26)
                start = item.header_offset + 30 + sum(struct.unpack("<HH", archive.fp.read(4)))
                require(item.compress_type == ZIP_STORED and start % (16384 if native else 4) == 0,
                        f"Misaligned or compressed {item.filename}")
    require("package: name='www.romateck.com.u1' versionCode='167' versionName='4.1.6'"
            in dump("badging", path), "Incorrect package/version")
    table = dump("resources", path)
    result = parse_ids(table)
    verify_ids(original, result)
    for group, values in strings.items():
        wanted = prefs if group == "preferences" else group in selected
        for key in values:
            require((f"string/{key}" in result) == wanted, f"Unexpected resource availability: {key}")
    account = "account" in selected
    values = string_values(table, ACCOUNT_STRINGS)
    for name, locales in ACCOUNT_STRINGS.items():
        require(set(values[name]) == set(LOCALES),
                f"string/{name}: unexpected locales {sorted(values[name])}")
        for locale in LOCALES:
            require(values[name][locale] == locales[locale][account],
                    f"string/{name} ({locale or 'default'}): wrong {'account-free' if account else 'stock'} text")
    manifest = dump("xmltree", path, "--file", "AndroidManifest.xml")
    for forbidden in ("firebase", "appmeasurement", "easemob", "hyphenate"):
        require(forbidden not in manifest.lower(), f"Manifest contains {forbidden}")
    activities = re.split(r"(?m)^\s*E: ", manifest)
    for name, required in (("PreferencesActivity", prefs), ("BackupActivity", "backup" in selected)):
        matches = [s for s in activities if f'"org.local.x2.{name}"' in s]
        require(len(matches) == int(required) and all(re.search(r":exported\(\w+\)=false", s) for s in matches),
                f"Unexpected or exported {name}")
    for layout in ("activity_choose_product", "x_activity_x2_setting"):
        # The stock APK shortens resource paths (e.g. res/4n.xml).
        file = re.search(rf" layout/{layout}\n\s+\(\) \(file\) (\S+)", table)
        require(file, f"Missing layout/{layout}")
        xml = dump("xmltree", path, "--file", file[1])
        require(len(re.findall(r':tag\(\w+\)="x2.preferences"', xml)) == int(prefs),
                f"{layout}: wrong number of preferences actions")


def check_output(path, selected, original, strings, verifier):
    check_resources(path, selected, original, strings)
    subprocess.run(["java", "-cp", f"{verifier}{os.pathsep}{os.environ['MORPHE_CLI']}",
                    "VerifyDex", STOCK, path, *selected], check=True)


def check_reuse(artifact, directory, original, strings):
    cp = os.pathsep.join([str(directory), os.environ["MORPHE_CLI"], str(artifact)])
    subprocess.run(["javac", "-cp", cp, "-d", directory, ROOT / "tools/morphe/RepeatPatch.java"], check=True)
    subprocess.run(["java", "-Xmx4g", "-cp", cp, "RepeatPatch", STOCK, directory], check=True)
    for name, selected in (("full", list(FEATURES)), ("reduced", ["updates"])):
        check_output(directory / f"{name}.apk", selected, original, strings, directory)


def bundle(project=ROOT):
    version = re.search(r"^version=(\S+)$", (project / "gradle.properties").read_text(), re.M)[1]
    return project / f"patches/build/libs/patches-{version}.mpp"


def check_bundle(path):
    with ZipFile(path) as z:
        require(z.testzip() is None, "Corrupt bundle")
        require(len(z.namelist()) == len(set(z.namelist())), "Duplicate bundle entries")
        for name in z.namelist():
            require(not name.lower().endswith((".apk", ".keystore", ".jks", ".key", ".x2backup", ".patch", ".smali")),
                    f"Unexpected artifact in bundle: {name}")
        payloads = {f"extensions/{ext}.mpe" for ext in ("sofabaton", "catalogues", "backup")}
        require({n for n in z.namelist() if n.endswith(".mpe")} == payloads, "Wrong extension set")
        for name in ("classes.dex", *sorted(payloads)):
            require(name in z.namelist(), f"Missing {name}")
            dex = z.read(name)
            require(len(dex) >= 112 and re.match(rb"dex\n\d{3}\x00", dex) and
                    struct.unpack_from("<I", dex, 32)[0] == len(dex), f"Invalid DEX in {name}")
        require(b"sofabaton.FeaturesKt" in z.read("META-INF/morphe/patch-classes"), "Missing feature index")
        for name in ("LICENSE", "NOTICE"):
            require(z.read(f"META-INF/{name}") == (ROOT / name).read_bytes(), f"Missing or stale {name}")
        require(b"License: GNU General Public License v3.0" in z.read("META-INF/MANIFEST.MF"),
                "Wrong bundle license")


def patch(path, directory, selected, defaults=False):
    apk = directory / "patched.apk"
    cmd = ["java", "-Xmx3g", "-jar", os.environ["MORPHE_CLI"], "patch",
           "--patches", path, "--validate", "--unsigned", "--save-original=OFF", "-o", apk]
    if not defaults:
        cmd += ["--exclusive"]
        # Require actual transitive selection when baseline isn't explicitly enabled.
        for name in [FEATURES[key] for key in selected] or [BASE]:
            cmd.extend(["--enable", name])
    subprocess.run([*cmd, STOCK], env={**os.environ, "MORPHE_DATA_DIR": str(directory / "data")}, check=True)
    return apk


def test_keystore():
    keystore = OUT / "test.keystore"
    if not keystore.exists():
        subprocess.run(["keytool", "-genkeypair", "-keystore", keystore, "-alias", "sofabaton-test",
                        "-keyalg", "RSA", "-keysize", "4096", "-validity", "10000",
                        "-storepass", "sofabaton-test", "-keypass", "sofabaton-test",
                        "-dname", "CN=SofaBaton Test,O=Local,C=US"], check=True)
    return keystore


def sign(apk, directory, keystore):
    signed = directory / "signed.apk"
    subprocess.run(["apksigner", "sign", "--ks", keystore, "--ks-key-alias", "sofabaton-test",
                    "--ks-pass", "pass:sofabaton-test", "--key-pass", "pass:sofabaton-test",
                    "--out", signed, apk], check=True)
    subprocess.run(["apksigner", "verify", "--print-certs", signed], check=True)
    return signed


def reproduce():
    results = []
    for _ in range(2):
        with tempfile.TemporaryDirectory(dir=OUT) as tmp:
            project = Path(tmp)
            for name in ("gradle", "gradlew", "gradle.properties", "build.gradle.kts", "settings.gradle.kts",
                         "settings-gradle.lockfile", "LICENSE", "NOTICE", "patches", "extensions", "tests/fixtures"):
                src = ROOT / name
                if src.is_dir():
                    shutil.copytree(src, project / name, ignore=shutil.ignore_patterns("build", "*.patch", ".gradle"))
                else:
                    shutil.copy2(src, project / name)
            for target in (":patches:generatePatchesList", ":patches:buildAndroid"):
                subprocess.run(["./gradlew", "--no-build-cache", target], cwd=project, check=True)
            artifact = bundle(project)
            check_bundle(artifact)
            apk = patch(artifact, project, list(FEATURES), True)
            results.append((digest(artifact), digest(apk)))
            print("Unsigned bundle and APK SHA-256:", *results[-1], flush=True)
    require(results[0] == results[1], "Independent builds differ")


def main(mode):
    strings = check_strings()
    if mode == "strings":
        return
    OUT.mkdir(exist_ok=True)
    if mode == "bundle":
        check_bundle(bundle())
        return
    check_input(STOCK)
    if mode == "reproduce":
        require(not os.getenv("MORPHE_SIGNING_KEY"), "Reproduction is unsigned")
        return reproduce()
    if mode not in ("matrix", "verify"):
        raise ValueError(f"Unknown target {mode}")
    artifact = Path(os.getenv("BUNDLE") or bundle()).resolve()
    check_bundle(artifact)
    expected = digest(artifact)
    original = ids(STOCK)
    require(len(original) == 11455, "Unexpected stock resource count")
    # verify patches with the client defaults: every default-selected feature,
    # which excludes the opt-in account-free setup.
    selections = [tuple(group for group in FEATURES if group != "account")]
    if mode == "matrix":
        selections = [s for n in range(6) for s in itertools.combinations(FEATURES, n)]
        # Exercise the full explicit selection in reverse declaration order;
        # verify uses the implicit default order with the same expected output.
        selections[-1] = selections[-1][::-1]
    with tempfile.TemporaryDirectory(dir=OUT) as work:
        # Gradle's JVM test task can replace its own output with a non-DEX jar.
        # Never let clients load different entries from a changing archive.
        candidate = Path(work) / "candidate.mpp"
        shutil.copyfile(artifact, candidate)
        require(digest(candidate) == expected, "Bundle changed before validation")
        subprocess.run(["javac", "-cp", os.environ["MORPHE_CLI"], "-d", work,
                        ROOT / "tools/morphe/VerifyDex.java"], check=True)
        keystore = test_keystore()

        def verify_selection(item):
            i, selected = item
            with tempfile.TemporaryDirectory(dir=work) as tmp:
                print(f"[{i}/{len(selections)}] baseline + {selected}", flush=True)
                directory = Path(tmp)
                apk = patch(candidate, directory, selected, defaults=mode == "verify")
                check_output(apk, selected, original, strings, work)
                signed = sign(apk, directory, keystore)
                require(digest(candidate) == expected, "Bundle changed during validation")
                if mode == "verify":
                    apk.replace(OUT / "SofaBaton-unsigned.apk")
                    signed.replace(OUT / "SofaBaton-signed.apk")
                print(f"Passed [{i}/{len(selections)}] baseline + {selected}", flush=True)

        workers = int(os.getenv("MATRIX_JOBS", "1"))
        require(1 <= workers <= 4, "MATRIX_JOBS must be 1–4")
        with ThreadPoolExecutor(max_workers=workers) as pool:
            jobs = [pool.submit(verify_selection, item) for item in enumerate(selections, 1)]
            try:
                for job in jobs:
                    job.result()
            finally:
                for job in jobs:
                    job.cancel()
        if mode == "matrix":
            check_reuse(candidate, Path(work), original, strings)
        require(digest(candidate) == digest(artifact) == expected, "Bundle changed during validation")
    print(f"{mode} passed, bundle SHA-256: {expected}")


if __name__ == "__main__":
    main(sys.argv[1])
