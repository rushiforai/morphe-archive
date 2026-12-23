#!/usr/bin/env python3
"""The register checks patches use before they overwrite a register (patches/shared/RegisterFlow.kt), on small methods.

Compiles the production file with RegisterFlowProbe.kt against Morphe's patcher, taken from the Morphe Desktop jar that
bin/bootstrap downloads, with the Kotlin compiler of the Gradle build. Exits 77 where either is missing (CI's host checks).
"""
import os
import subprocess
import sys
import tempfile
from pathlib import Path

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tests/kick'))
from kotlin_probe import morphe_desktop  # noqa: E402

SHARED = ROOT / 'patches/src/main/kotlin/io/github/jordanwoodson/patches/shared'
SOURCES = ['RegisterFlow.kt', 'Registers.kt', 'Smali.kt', 'Locators.kt', 'settings/Settings.kt', 'compose/AppCode.kt']


def main():
    compilers = sorted((Path.home() / '.gradle/wrapper/dists').glob('gradle-*/**/lib/kotlin-compiler-embeddable-*.jar'))
    desktop = morphe_desktop()
    if not compilers or not desktop:
        print('SKIP: needs the Gradle wrapper\'s Kotlin compiler and Morphe Desktop (bin/bootstrap)')
        return 77
    kotlin = os.pathsep.join(map(str, compilers[-1].parent.glob('*.jar')))
    classpath = kotlin + os.pathsep + str(desktop)
    with tempfile.TemporaryDirectory(prefix='lurk-registers-') as scratch:
        output = Path(scratch) / 'probe.jar'
        sources = [SHARED / name for name in SOURCES] + [Path(__file__).with_name('RegisterFlowProbe.kt')]
        subprocess.run(['java', '-cp', kotlin, 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler', '-no-stdlib', '-no-reflect',
                        '-nowarn', '-classpath', classpath, '-d', str(output), *map(str, sources)], check=True)
        return subprocess.run(['java', '-cp', str(output) + os.pathsep + classpath,
                               'io.github.jordanwoodson.patches.shared.RegisterFlowProbeKt']).returncode


if __name__ == '__main__':
    raise SystemExit(main())
