"""Import an explicitly supplied local predecessor into private job-local storage only."""
import hashlib
import os
import shutil
import sys
import tempfile
from pathlib import Path
from candidate_pin import pin

def import_parent(source,destination,name):
    if os.environ.get("GITHUB_ACTIONS")=="true":
        raise ValueError("external private parent disabled on hosted CI")
    wanted=pin(Path("porting/revisions")/("v"+name),name)
    if not wanted or source.name!="patches-"+name+".mpp" or destination.name!="verified-"+name+".mpp":
        raise ValueError("expected an exact, pinned predecessor")
    if not (0<source.stat().st_size<=48000000):
        raise ValueError("unexpected input size")
    with tempfile.TemporaryDirectory(dir=destination.parent) as temp:
        copy=Path(temp)/"input.mpp"
        with source.open("rb") as src, copy.open("xb") as out:
            shutil.copyfileobj(src,out,length=1<<20)
        with copy.open("rb") as f:
            if hashlib.file_digest(f,"sha256").hexdigest()!=wanted:
                raise ValueError("provided parent does not match its canonical candidate SHA-256")
        os.replace(copy,destination)
    print("Verified local canonical predecessor: "+name+"; full hosted replay remains mandatory")
if __name__=="__main__":import_parent(Path(sys.argv[1]),Path(sys.argv[2]),sys.argv[3])
