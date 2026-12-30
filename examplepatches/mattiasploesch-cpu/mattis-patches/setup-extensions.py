#!/usr/bin/env python3
"""
Legt in einem Morphe-Patches-Projekt ein Extension-Modul an, aus dem
extensions/<name>.mpe gebaut wird. Braucht nur Python 3.8 oder neuer.

Aufruf im Projektordner (dort liegt settings.gradle.kts):

    python setup_extension.py
    python setup_extension.py --package at.libmatti.extension --name extension
    python setup_extension.py --build

Vorhandene Dateien werden nie überschrieben.
"""
import argparse
import os
import re
import subprocess
import sys
from pathlib import Path

JAVA = """package {package};

import android.util.Log;

/** Dein Java-Code, der in die App eingebaut wird. Methoden: public static. */
public class {cls} {{

    // runBefore(fingerprint, "{package}.{cls}", "onAppStart")
    public static void onAppStart() {{
        Log.i("MeinPatch", "App gestartet");
    }}

    // replaceWithJava: zuerst das Objekt, dann die Originalparameter
    public static String greeting(Object self, String name) {{
        return "Servus, " + name + "!";
    }}

    // changeResult: altes Ergebnis rein, neues raus
    public static int limitColumns(int original) {{
        return Math.min(original, 3);
    }}
}}
"""

GRADLE = """extension {{
    name = "extensions/{name}.mpe"
}}

android {{
    namespace = "{package}"
}}
"""


def create(path, content):
    if path.exists():
        print(f"  vorhanden, bleibt wie es ist: {path}")
        return
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8")
    print(f"  angelegt: {path}")


def add_keep_rule(path, package):
    rule = f"-keep class {package}.** {{ *; }}"
    old = path.read_text(encoding="utf-8") if path.exists() else ""
    if rule in old:
        print(f"  Regel schon vorhanden: {path}")
        return
    if old and not old.endswith("\n"):
        old += "\n"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(old + rule + "\n", encoding="utf-8")
    print(f"  Regel eingetragen: {path}")


def has_github_login():
    if os.environ.get("GITHUB_ACTOR") and os.environ.get("GITHUB_TOKEN"):
        return True
    home = Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle"))
    props = home / "gradle.properties"
    text = props.read_text(encoding="utf-8", errors="ignore") if props.exists() else ""
    return all(re.search(rf"^\s*{key}\s*=", text, re.M) for key in ("gpr.user", "gpr.key"))


def main():
    parser = argparse.ArgumentParser(description="Morphe-Extension einrichten")
    parser.add_argument("project", nargs="?", default=".", help="Projektordner")
    parser.add_argument("--package", default="at.libmatti.extension")
    parser.add_argument("--name", default="extension", help="ergibt <name>.mpe")
    parser.add_argument("--class", dest="cls", default="ExamplePatches")
    parser.add_argument("--build", action="store_true", help="danach bauen")
    args = parser.parse_args()

    if not re.fullmatch(r"[a-z]\w*(\.[a-z]\w*)+", args.package):
        sys.exit("Ungültiges Paket, Beispiel: at.libmatti.extension")
    if not re.fullmatch(r"[A-Za-z][\w-]*", args.name):
        sys.exit("Ungültiger Name: nur Buchstaben, Zahlen, - und _")
    if not re.fullmatch(r"[A-Z]\w*", args.cls):
        sys.exit("Ungültiger Klassenname, Beispiel: ExamplePatches")

    root = Path(args.project).resolve()
    settings = root / "settings.gradle.kts"
    if not settings.exists() or "morphe.patches" not in settings.read_text(encoding="utf-8"):
        sys.exit(
            f"Kein Morphe-Patches-Projekt in {root}.\n"
            "Erstelle zuerst eines aus der Vorlage: "
            "https://github.com/MorpheApp/morphe-patches-template"
        )

    print("Richte Extension ein ...")
    module = root / "extensions" / args.name
    create(module / "build.gradle.kts", GRADLE.format(name=args.name, package=args.package))
    create(module / "src/main/AndroidManifest.xml", "<manifest />\n")
    create(
        module / "src/main/java" / Path(*args.package.split(".")) / f"{args.cls}.java",
        JAVA.format(package=args.package, cls=args.cls),
    )
    add_keep_rule(root / "extensions/proguard-rules.pro", args.package)

    print(f'\nIm Patch eintragen:  extendWith("extensions/{args.name}.mpe")')
    print(f'Klassenname:         "{args.package}.{args.cls}"')

    if "proguardFiles" not in settings.read_text(encoding="utf-8"):
        print(
            "\nHinweis: Damit die Regel wirkt, in settings.gradle.kts ergänzen:\n"
            "settings {\n    extensions {\n"
            '        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())\n'
            "    }\n}"
        )
    if not has_github_login():
        print(
            "\nHinweis: Gradle braucht eine GitHub-Anmeldung. In ~/.gradle/gradle.properties:\n"
            "gpr.user=DEIN_GITHUB_NAME\n"
            "gpr.key=DEIN_TOKEN   (Token mit dem Recht read:packages)"
        )

    if args.build:
        wrapper = root / ("gradlew.bat" if os.name == "nt" else "gradlew")
        if not wrapper.exists():
            sys.exit(f"Nicht gefunden: {wrapper}")
        command = [str(wrapper)] if os.name == "nt" else ["sh", str(wrapper)]
        sys.exit(subprocess.call(command + [":patches:buildAndroid"], cwd=root))


if __name__ == "__main__":
    main()
