#!/usr/bin/env python3
"""Download fixed-version CI-only test jars, using alternate Central endpoints."""
import hashlib
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile, BadZipFile

ARTIFACTS={
    "org/json/json/20260814/json-20260814.jar":"org/json/JSONObject.class",
    "junit/junit/4.13.2/junit-4.13.2.jar":"org/junit/runner/JUnitCore.class",
    "org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar":"org/hamcrest/Matcher.class",
    "com/squareup/okhttp3/okhttp/3.14.9/okhttp-3.14.9.jar":"okhttp3/OkHttpClient.class",
    "com/squareup/okio/okio/1.17.2/okio-1.17.2.jar":"okio/Buffer.class",
}
MIRRORS=("https://repo.maven.apache.org/maven2/",
         "https://repo1.maven.org/maven2/",
         "https://maven-central.storage-download.googleapis.com/maven2/")

def valid(path, entry):
    try:
        with ZipFile(path) as z:
            return entry in z.namelist() and len(z.namelist())==len(set(z.namelist())) and z.testzip() is None
    except (OSError,BadZipFile):
        return False

def fetch(relative,dest):
    entry=ARTIFACTS[relative]
    dest.parent.mkdir(parents=True,exist_ok=True)
    # Reuse downloads within the same trusted CI job.
    cache=Path(tempfile.gettempdir())/"nicoid-ci-test-maven"/relative
    cache.parent.mkdir(parents=True,exist_ok=True)
    if not valid(cache,entry):
        with tempfile.TemporaryDirectory(dir=cache.parent) as tmp:
            part=Path(tmp)/"download.jar"
            for base in MIRRORS:
                url=base+relative
                part.unlink(missing_ok=True)
                proc=subprocess.run(["curl","--proto","=https","--proto-redir","=https",
                    "-fLsS","--retry","2","--max-time","90",url,"-o",str(part)],check=False)
                if proc.returncode==0 and valid(part,entry):
                    part.replace(cache)
                    break
                print("Retrying fixed test dependency:",url,flush=True)
            else:
                raise SystemExit("All Maven Central sources failed: "+relative)
    shutil.copyfile(cache,dest)
    print("PASS test JAR",relative,hashlib.sha256(dest.read_bytes()).hexdigest(),flush=True)

if __name__=="__main__":
    if len(sys.argv)!=3 or sys.argv[1] not in ARTIFACTS:
        raise SystemExit("Usage: fetch_ci_test_jar.py <approved Maven path> <output>")
    fetch(sys.argv[1],Path(sys.argv[2]))
