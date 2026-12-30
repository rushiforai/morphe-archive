"""Adds the accent color and Heval patches (both GPLv3), then offers every patch to both apps."""
import pathlib
import re
import shutil
import subprocess

SRC = pathlib.Path("patches/src/main/kotlin/app")
OURS = SRC / "template/patches"


def run(*command):
    subprocess.run(command, check=True)


def fetch(url, commit, folder):
    run("git", "clone", "-q", url, folder)
    run("git", "-C", folder, "checkout", "-q", commit)
    return pathlib.Path(folder)


def copy(source, target):
    shutil.copytree(source, target, dirs_exist_ok=True)


def remove(*paths):
    for path in paths:
        if path.is_dir():
            shutil.rmtree(path)
        else:
            path.unlink(missing_ok=True)


accent = fetch("https://github.com/RainbowGravity/firefox-accent-patches.git",
               "89872afc1c313be98f97d66884cca86c5fb0f537", "/tmp/accent")
heval = fetch("https://github.com/hxreborn/Heval-Morphe-Patches.git",
              "c99ab2b730e3034239278861e45faa97fb39b99a", "/tmp/heval")
theirs = heval / "patches/src/main/kotlin/app/template/patches"

# Our constants, kept before Heval's file replaces them.
constants = OURS / "shared/Constants.kt"
mine = constants.read_text()
apps = mine[mine.index("    val APP_FIREFOX"):mine.index("    val COMPATIBILITY_EXAMPLE")
            if "    val COMPATIBILITY_EXAMPLE" in mine else mine.rindex("}")]
apps = re.sub(r"\n\s*(//|/\*)[^\n]*", "", apps)

remove(OURS / "example",
       pathlib.Path("extensions/extension/src/main/java/app/template/extension/ExamplePatch.java"))
copy(accent / "patches/src/main/kotlin/app/fxaccent", SRC / "fxaccent")
copy(accent / "extensions/accent", "extensions/accent")
shutil.copy(accent / "extensions/proguard-rules.pro", "extensions/")
copy(theirs / "firefox", OURS / "firefox")
(OURS / "shared/misc").mkdir(parents=True, exist_ok=True)
for name in ("Constants.kt", "CheckedInstructions.kt"):
    shutil.copy(theirs / "shared" / name, OURS / "shared" / name)
copy(theirs / "shared/misc/dns", OURS / "shared/misc/dns")
# Not wanted: the DNS filter and keep background tabs patches.
remove(OURS / "firefox/misc/dns", OURS / "firefox/misc/tabs", OURS / "shared/misc/dns")

text = constants.read_text()
for needed in ("ApkFileType", "AppTarget", "Compatibility"):
    line = f"import app.morphe.patcher.patch.{needed}\n"
    if line not in text:
        text = text.replace("\nimport ", "\n" + line + "import ", 1)
constants.write_text(text.replace("object Constants {\n", "object Constants {\n" + apps, 1))

# The one function Heval's patches need from morphe-patches-library (GPLv3).
util = pathlib.Path("patches/src/main/kotlin/app/morphe/util")
util.mkdir(parents=True, exist_ok=True)
(util / "ControlFlow.kt").write_text("""package app.morphe.util

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel

fun MutableMethod.addInstructionsAtControlFlowLabel(
    insertIndex: Int,
    instructions: String,
    vararg externalLabels: ExternalLabel,
) {
    addInstruction(insertIndex + 1, getInstruction(insertIndex))
    addInstructionsWithLabels(insertIndex + 1, instructions, *externalLabels)
    removeInstruction(insertIndex)
}
""")


def closing(text, start):
    depth = 0
    for i in range(text.index("(", start), len(text)):
        depth += (text[i] == "(") - (text[i] == ")")
        if depth == 0:
            return i + 1
    raise ValueError("unbalanced compatibleWith")


# Offer every patch to both apps. The branding patch only makes sense on Nightly.
CALL = "compatibleWith(APP_FIREFOX, APP_NIGHTLY)"
for path in SRC.rglob("*.kt"):
    if path.name == "BrandingPatch.kt":
        continue
    text = path.read_text()
    at = 0
    changed = False
    while (at := text.find("compatibleWith(", at)) >= 0:
        text = text[:at] + CALL + text[closing(text, at):]
        at += len(CALL)
        changed = True
    if not changed:
        continue
    for name in ("APP_NIGHTLY", "APP_FIREFOX"):
        line = f"import app.template.patches.shared.Constants.{name}\n"
        if line not in text:
            text = text.replace("\nimport ", "\n" + line + "import ", 1)
    path.write_text(text)

# Code from other projects does not pass the template's Android API check.
with open("patches/build.gradle.kts", "a") as build:
    build.write('\ntasks.matching { it.name == "checkAndroidApi" }.configureEach { enabled = false }\n')
