"""Build a private test bundle from public, hash-pinned inputs. No publication or APK download."""
import argparse, concurrent.futures, hashlib, json, os, shutil, subprocess, sys, tempfile, urllib.request
from pathlib import Path
HERE=Path(__file__).resolve().parent
ROOT=HERE.parents[2]
D2=HERE.parent/"v2.6.3-dev.2"
D3=HERE.parent/"v2.6.3-dev.3"
D4=HERE.parent/"v2.6.3-dev.4"
V262="18094909059a124aa9300ac52cf8079b94f8024337b7fbb8c1b59f5f7baa5cfd"
DEV4="057bf59fdee438afd920f3336e682b88a4d22f9f97542464c87fb7f74520f59b"
def digest(path):
    with path.open("rb") as f:return hashlib.file_digest(f,"sha256").hexdigest()
def fetch(item):
    dest, spec=item
    if dest.is_file():
        if digest(dest)!=spec["sha256"]: raise ValueError("cached input hash mismatch: "+dest.name)
        return
    dest.parent.mkdir(parents=True,exist_ok=True)
    url=spec["url"]
    urls=[url]
    central="https://repo.maven.apache.org/maven2/"
    if url.startswith(central):
        urls.append("https://maven-central.storage-download.googleapis.com/maven2/"+url[len(central):])
    errors=[]
    for u in urls:
        try:
            with tempfile.NamedTemporaryFile(dir=dest.parent,delete=False) as temp:
                tmp=Path(temp.name)
                try:
                    with urllib.request.urlopen(u,timeout=90) as resp:shutil.copyfileobj(resp,temp)
                except BaseException:
                    tmp.unlink(missing_ok=True);raise
            if digest(tmp)!=spec["sha256"]:
                tmp.unlink()
                raise ValueError("remote input hash mismatch: "+dest.name)
            os.replace(tmp,dest);return
        except OSError as e:errors.append(str(e))
    raise RuntimeError("input download failed for "+dest.name+": "+"; ".join(errors))
def check(p,d):
    if digest(p)!=d:raise ValueError("candidate checksum mismatch: "+p.name)
def run(*args):subprocess.run([str(s) for s in args],check=True)
def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--cache",type=Path,required=True,help="pinned inputs, never the source directory")
    parser.add_argument("--output",type=Path,required=True,help="private dev.5 MPP")
    args=parser.parse_args()
    store=args.cache.resolve(); out=args.output.resolve()
    modern=json.loads((D4/"inputs.json").read_text())
    specs={store/key:spec for key,spec in modern.items()}
    legacy=store/"legacy"
    for spec in json.loads((D2/"inputs.json").read_text()):
        specs[legacy/Path(spec["path"]).name]=spec
    official=store/"official-v262.mpp"
    specs[official]={"url":"https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.6.2/patches-2.6.2.mpp","sha256":V262}
    with concurrent.futures.ThreadPoolExecutor(5) as pool:list(pool.map(fetch,specs.items()))
    out.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory() as d:
        t=Path(d);v2=t/"dev2.mpp";v3=t/"dev3.mpp";v4=t/"dev4.mpp";ui=t/"ui.mpp"
        run(sys.executable,D2/"build.py",official,legacy,v2)
        run(sys.executable,D3/"build.py",v2,legacy,v3)
        run(sys.executable,D4/"build.py",v3,store,v4);check(v4,DEV4)
        run(sys.executable,HERE/"build.py",v4,store,ui)
        # Final candidate integration; no release workflow or APK is invoked here.
        cast=HERE/"cast"
        cast_cache=store/"cast"
        run(sys.executable,cast/"fetch_locked.py",cast/"selected.json",cast_cache)
        run(sys.executable,cast/"build_overlay.py",ui,ROOT,store,cast/"selected.json",cast_cache,out)
        run(sys.executable,HERE/"verify_candidate.py",v4,out)
        check(out,(HERE/"candidate.sha256").read_text().split()[0])
        print("PASS byte-pinned private dev.5",digest(out),flush=True)
if __name__=="__main__":main()
