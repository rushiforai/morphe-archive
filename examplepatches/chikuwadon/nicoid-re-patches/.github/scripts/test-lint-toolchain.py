"""Exercise the actual AGP-selected host lint runtime, without publishing.

The positive fixture must detect two known issues; the clean negative
fixture must detect none. A startup-only pass is not sufficient.
"""
import json
import os
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

classpath = json.loads(Path(sys.argv[1]).read_text())
assert classpath and all(Path(p).is_file() for p in classpath)
java = str(Path(os.environ["JAVA_HOME"]) / "bin/java")
command = [
    java, "-Xmx256m", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=2",
    "-Djava.awt.headless=true", "-cp", os.pathsep.join(classpath),
    "com.android.tools.lint.Main",
]


def run(args):
    result = subprocess.run(command + args, capture_output=True, text=True, timeout=120)
    if result.returncode:
        raise RuntimeError(f"Lint CLI failed ({result.returncode}): {result.stderr[-1500:]}")
    return result.stdout


def project(base, dirty):
    (base / "res/layout").mkdir(parents=True)
    (base / "res/values").mkdir(parents=True)
    (base / "AndroidManifest.xml").write_text(
        '<manifest xmlns:android="http://schemas.android.com/apk/res/android" '
        'package="app.nicoid.lintfixture"><uses-sdk android:minSdkVersion="23" '
        'android:targetSdkVersion="35"/><application android:label="@string/label"/></manifest>',
        encoding="utf-8",
    )
    (base / "res/values/strings.xml").write_text(
        '<resources><string name="label">Sample label</string></resources>', encoding="utf-8",
    )
    label = "Hardcoded label" if dirty else "@string/label"
    description = "" if dirty else ' android:contentDescription="@string/label"'
    (base / "res/layout/main.xml").write_text(
        '<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android" '
        'android:layout_width="match_parent" android:layout_height="match_parent">'
        '<TextView android:layout_width="wrap_content" android:layout_height="wrap_content" '
        f'android:text="{label}"/><ImageView android:layout_width="24dp" android:layout_height="24dp"'
        f'{description} android:src="@android:drawable/ic_menu_info_details"/></LinearLayout>',
        encoding="utf-8",
    )


version = run(["--version"]).strip()
assert "lint: version" in version, version
with tempfile.TemporaryDirectory(prefix="nicoid-lint-compat-") as directory:
    root = Path(directory)
    for name, dirty, expected in (
        ("warnings", True, ["ContentDescription", "HardcodedText"]),
        ("clean", False, []),
    ):
        source = root / name
        report = root / (name + ".xml")
        project(source, dirty)
        run(["--check", "HardcodedText,ContentDescription", "--xml", str(report), str(source)])
        issues = sorted(x.attrib["id"] for x in ET.parse(report).getroot().findall("issue"))
        assert issues == expected, (name, issues, expected)
print(f"PASS: {version}; exact positive (2 issues) and negative (0 issues) from actual Gradle-selected lint classpath")
