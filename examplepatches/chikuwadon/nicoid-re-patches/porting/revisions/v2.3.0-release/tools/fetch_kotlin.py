"""Fetch exact locked Kotlin compiler inputs through redundant Maven endpoints."""
from concurrent.futures import ThreadPoolExecutor
from hashlib import sha256
import json
from pathlib import Path
import subprocess
import sys
import tempfile

CENTRAL="https://repo.maven.apache.org/maven2/"
MIRRORS=(CENTRAL,"https://repo1.maven.org/maven2/",
         "https://maven-central.storage-download.googleapis.com/maven2/")

def fetch(row,out):
    url=row["url"]
    if not url.startswith(CENTRAL):
        raise ValueError("Unexpected Kotlin input origin: "+url)
    suffix=url[len(CENTRAL):]
    dest=out/suffix.rsplit("/",1)[-1]
    if not dest.is_file():
        with tempfile.TemporaryDirectory(dir=out) as tmp:
            part=Path(tmp)/"download.jar"
            for mirror in MIRRORS:
                source=mirror+suffix
                part.unlink(missing_ok=True)
                result=subprocess.run(["curl","--proto","=https","--proto-redir","=https",
                    "-fLsS","--retry","2","--max-time","180",source,"-o",str(part)],check=False)
                if result.returncode:
                    print("Kotlin download failed:",source,flush=True)
                    continue
                if sha256(part.read_bytes()).hexdigest()!=row["sha256"]:
                    raise ValueError("Kotlin input digest mismatch: "+source)
                part.replace(dest)
                break
            else:
                raise RuntimeError("All pinned Kotlin download sources failed: "+suffix)
    if sha256(dest.read_bytes()).hexdigest()!=row["sha256"]:
        raise ValueError("Kotlin input digest mismatch: "+str(dest))
    print("PASS Kotlin input:",dest.name,flush=True)

def main():
    out=Path(sys.argv[1])
    out.mkdir(parents=True,exist_ok=True)
    rows=json.loads(Path(__file__).with_name("kotlin-lock.json").read_text())
    with ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(lambda row:fetch(row,out),rows))
if __name__=="__main__":
    main()
