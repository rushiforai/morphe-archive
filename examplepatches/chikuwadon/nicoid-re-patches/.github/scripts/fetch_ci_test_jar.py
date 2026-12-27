#!/usr/bin/env python3
"""Download fixed-version CI-only test jars, using alternate Central endpoints."""
from ci_file_hash import sha256_path
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile, BadZipFile

ARTIFACTS={
    "org/json/json/20260814/json-20260814.jar":("org/json/JSONObject.class","7dd2de1533e766e2b6c07d8194da85145ad313a167a4760050f5c9b6839604fe"),
    "junit/junit/4.13.2/junit-4.13.2.jar":("org/junit/runner/JUnitCore.class","8e495b634469d64fb8acfa3495a065cbacc8a0fff55ce1e31007be4c16dc57d3"),
    "org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar":("org/hamcrest/Matcher.class","66fdef91e9739348df7a096aa384a5685f4e875584cce89386a7a47251c4d8e9"),
    "com/squareup/okhttp3/okhttp/3.14.9/okhttp-3.14.9.jar":("okhttp3/OkHttpClient.class","2570fab55515cbf881d7a4ceef49fc515490bc027057e666776a2832465aeca0"),
    "com/squareup/okio/okio/1.17.2/okio-1.17.2.jar":("okio/Buffer.class","f80ce42d2ffac47ad4c47e1d6f980d604d247ceb1a886705cf4581ab0c9fe2b8"),
}
MIRRORS=("https://repo.maven.apache.org/maven2/",
         "https://repo1.maven.org/maven2/",
         "https://maven-central.storage-download.googleapis.com/maven2/")

def valid(path, entry, expected):
    try:
        if sha256_path(path) != expected:
            return False
        with ZipFile(path) as z:
            names=z.namelist()
            return entry in names and len(names)==len(set(names)) and z.testzip() is None
    except (OSError,BadZipFile):
        return False

def fetch(relative,dest):
    entry,digest=ARTIFACTS[relative]
    dest.parent.mkdir(parents=True,exist_ok=True)
    # Reuse downloads within the same trusted CI job.
    cache=Path(tempfile.gettempdir())/"nicoid-ci-test-maven"/relative
    cache.parent.mkdir(parents=True,exist_ok=True)
    if not valid(cache,entry,digest):
        with tempfile.TemporaryDirectory(dir=cache.parent) as tmp:
            part=Path(tmp)/"download.jar"
            for base in MIRRORS:
                url=base+relative
                part.unlink(missing_ok=True)
                proc=subprocess.run(["curl","--proto","=https","--proto-redir","=https",
                    "-fLsS","--retry","2","--max-time","90",url,"-o",str(part)],check=False)
                if proc.returncode==0 and valid(part,entry,digest):
                    part.replace(cache)
                    break
                print("Retrying fixed test dependency:",url,flush=True)
            else:
                raise SystemExit("All Maven Central sources failed: "+relative)
    with tempfile.TemporaryDirectory(dir=dest.parent) as tmp:
        out=Path(tmp)/"verified.jar"
        shutil.copyfile(cache,out)
        if sha256_path(out) != digest:
            raise ValueError("Copied test archive differs from pinned bytes: "+relative)
        out.replace(dest)
    print("PASS test JAR",relative,digest,flush=True)

if __name__=="__main__":
    if len(sys.argv)!=3 or sys.argv[1] not in ARTIFACTS:
        raise SystemExit("Usage: fetch_ci_test_jar.py <approved Maven path> <output>")
    fetch(sys.argv[1],Path(sys.argv[2]))
