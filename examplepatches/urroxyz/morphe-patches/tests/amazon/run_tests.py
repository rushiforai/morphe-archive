#!/usr/bin/env python3
"""Host-only test; no APK, Android device, account or credentials required."""
from pathlib import Path
import subprocess, urllib.request
here = Path(__file__).resolve().parent
root = here.parents[1]
out = root / 'build/amazon-tests'
out.mkdir(parents=True, exist_ok=True)
jar = out / 'json-20250517.jar'
if not jar.exists():
    jar.write_bytes(urllib.request.urlopen('https://repo.maven.apache.org/maven2/org/json/json/20250517/json-20250517.jar', timeout=30).read())
# The patch fills in the original package name; the test does the same to the source.
source = (root / 'extensions/amazon/src/main/java/xyz/urro/amazon/SignIn.java').read_text()
assert source.count('return "";') == 1
patched = out / 'src/xyz/urro/amazon/SignIn.java'
patched.parent.mkdir(parents=True, exist_ok=True)
patched.write_text(source.replace('return "";', 'return "shop.original";'))
sources = [patched, here / 'SignInTest.java', *sorted((here / 'stubs').rglob('*.java'))]
subprocess.run(['javac', '-cp', str(jar), '-d', str(out / 'classes'), *map(str, sources)], check=True)
subprocess.run(['java', '-cp', f"{out / 'classes'}:{jar}", 'SignInTest'], check=True)
