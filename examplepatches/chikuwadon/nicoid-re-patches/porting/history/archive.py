#!/usr/bin/env python3
"""Restore exact archived inputs on demand; never publish or mutate release refs."""
import argparse
from contextlib import contextmanager
import hashlib
import json
import os
from pathlib import Path, PurePosixPath
import re
import subprocess
import stat
import tarfile
import tempfile

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = Path(__file__).with_name("archive.json")
URL = "https://github.com/chikuwadon/nicoid-re-patches.git"
OID = re.compile(r"[0-9a-f]{40}", re.ASCII)
SHA256 = re.compile(r"[0-9a-f]{64}", re.ASCII)


def need(ok, why):
    if not ok:
        raise ValueError(why)


def unique(pairs):
    result = dict(pairs)
    need(len(result) == len(pairs), "duplicate archive field")
    return result


def safe_path(name):
    need(type(name) is str and name and not name.startswith("/") and "\\" not in name
         and not any(c in name for c in ("\0", "\r", "\n", "\t"))
         and name == PurePosixPath(name).as_posix()
         and all(p not in ("", ".", "..") for p in name.split("/")), "unsafe archive path")
    return name


def load():
    d = json.loads(MANIFEST.read_text(encoding="utf-8"), object_pairs_hook=unique)
    need(set(d) == {"schema", "commit", "tree", "entries"} and type(d["schema"]) is int
         and d["schema"] == 1 and OID.fullmatch(d["commit"]) and OID.fullmatch(d["tree"]),
         "invalid archive contract")
    entries = d["entries"]
    need(type(entries) is dict and entries, "empty archive")
    seen = set()
    for key in sorted(entries):
        safe_path(key)
        need(key.startswith(("porting/revisions/", "porting/canonical/")), "archive outside historical sources")
        need(not any(str(p) in seen for p in PurePosixPath(key).parents), "overlapping archive entries")
        seen.add(key)
        row = entries[key]
        need(row["kind"] in ("tree", "blob") and
             set(row) == ({"kind","object","files","bytes"} | ({"sha256"} if row["kind"]=="blob" else set()))
             and OID.fullmatch(row["object"]) and type(row["files"]) is int and row["files"] > 0
             and type(row["bytes"]) is int and row["bytes"] >= 0, "invalid archive entry: "+key)
        if row["kind"] == "blob":
            need(row["files"] == 1 and SHA256.fullmatch(row["sha256"]), "invalid blob entry")
    return d


def git(*args):
    return subprocess.check_output(["git", "--no-replace-objects", "-C", str(ROOT), *args])


def snapshot(d):
    try:
        tree = git("rev-parse", "--verify", d["commit"]+"^{tree}").decode().strip()
    except subprocess.CalledProcessError as e:
        raise ValueError("Archived Git snapshot unavailable. Run 'python3 porting/history/archive.py fetch' "
                         "once with network access, or use the original checkout/tag.") from e
    need(tree == d["tree"], "archived commit tree mismatch")


def checked_entry(d, name, kind):
    row = d["entries"].get(safe_path(name))
    need(row is not None and row["kind"] == kind, "unlisted archive input: "+name)
    snapshot(d)
    meta, path = git("ls-tree", d["commit"], name).decode().rstrip("\n").split("\t")
    mode, found, oid = meta.split()
    need(path == name and found == kind and oid == row["object"] and
         mode in ("040000","100644","100755"), "archive tree entry mismatch")
    return row


def verify_blob(data, row):
    need(len(data) == row["bytes"] and hashlib.sha256(data).hexdigest() == row["sha256"]
         and hashlib.sha1(("blob "+str(len(data))+"\0").encode()+data).hexdigest()==row["object"],
         "archived blob mismatch")


def destination(path):
    p = Path(path).absolute()
    need(p.parent.is_dir() and p.parent.resolve() == p.parent and not p.exists() and not p.is_symlink(),
         "archive destination must be a new path with an existing real parent")
    need(not p.is_relative_to(ROOT), "keep restored history outside the active checkout")
    return p


def restore_file(name, output, source=None):
    d = load()
    row = d["entries"].get(safe_path(name))
    need(row is not None and row["kind"] == "blob", "unlisted archived file")
    output = destination(output)
    cache = os.environ.get("NICOID_HISTORY_INPUT_DIR")
    if source is None and cache:
        source = Path(cache)/name
    if source is not None:
        source = Path(source).absolute()
        need(source.resolve() == source, "unsafe local input")
        # Check the opened file (not a race-prone path test), then read only
        # the declared length; reject devices, FIFOs, links and oversized copies.
        fd = os.open(source, os.O_RDONLY | getattr(os, "O_NOFOLLOW", 0) |
                     getattr(os, "O_NONBLOCK", 0) | getattr(os, "O_BINARY", 0))
        with os.fdopen(fd, "rb") as f:
            info = os.fstat(f.fileno())
            need(stat.S_ISREG(info.st_mode) and info.st_size == row["bytes"], "unsafe local input or wrong size")
            data = f.read(row["bytes"]+1)
    else:
        checked_entry(d, name, "blob")
        data = git("cat-file", "blob", row["object"])
    verify_blob(data, row)
    # Never overwrite an existing destination.
    with output.open("xb") as f:
        f.write(data)
    return output


@contextmanager
def archived_file(name):
    """Provide a caller-owned temporary, checked blob. No auto-fetch or cache."""
    with tempfile.TemporaryDirectory() as temp:
        yield restore_file(name, Path(temp)/PurePosixPath(name).name)


def members(tree):
    out = {}
    for item in git("ls-tree", "-rlz", tree).split(b"\0"):
        if not item:
            continue
        meta, path = item.split(b"\t",1)
        mode, kind, oid, length = meta.decode("ascii").split()
        name = safe_path(path.decode("utf-8"))
        need(mode in ("100644","100755") and kind=="blob" and name not in out,
             "unsupported archived member")
        out[name] = (mode, oid, int(length))
    return out


def restore_tree(name, output):
    d = load()
    row = checked_entry(d, name, "tree")
    output = destination(output)
    expected = members(row["object"])
    need(len(expected)==row["files"] and sum(x[2] for x in expected.values())==row["bytes"],
         "archived tree size/count mismatch")
    # Build a new sibling tree, validate each file as an exact Git blob, and
    # publish locally only after the complete archive has been checked.
    with tempfile.TemporaryDirectory(dir=output.parent) as tmp:
        work = Path(tmp)/"tree"
        work.mkdir()
        proc = subprocess.Popen(["git","--no-replace-objects","-C",str(ROOT),"archive","--format=tar",row["object"]],
                                stdout=subprocess.PIPE)
        seen=set()
        try:
            with proc.stdout, tarfile.open(fileobj=proc.stdout, mode="r|") as tar:
                for item in tar:
                    name_in_tree=safe_path(item.name.rstrip("/"))
                    target=work/name_in_tree
                    if item.isdir():
                        target.mkdir(parents=True,exist_ok=True)
                        continue
                    need(item.isfile() and name_in_tree in expected and name_in_tree not in seen,
                         "unexpected or unsafe member: "+name_in_tree)
                    mode,oid,length=expected[name_in_tree]
                    need(item.size==length, "archived member size mismatch")
                    raw=tar.extractfile(item).read()
                    need(len(raw)==length and hashlib.sha1(("blob "+str(length)+"\0").encode()+raw).hexdigest()==oid,
                         "archived member content mismatch")
                    target.parent.mkdir(parents=True,exist_ok=True)
                    with target.open("xb") as f:f.write(raw)
                    target.chmod(0o755 if mode=="100755" else 0o644)
                    seen.add(name_in_tree)
            need(proc.wait()==0 and seen==set(expected), "incomplete archived tree")
        finally:
            if proc.poll() is None:
                proc.kill();proc.wait()
        need(not output.exists() and not output.is_symlink(), "destination appeared during restore")
        work.rename(output)
    return output


def verify():
    d = load()
    snapshot(d)
    for name,row in d["entries"].items():
        checked_entry(d,name,row["kind"])
        if row["kind"]=="blob":
            verify_blob(git("cat-file","blob",row["object"]),row)
        else:
            actual=members(row["object"])
            need(len(actual)==row["files"] and sum(x[2] for x in actual.values())==row["bytes"],
                 "archived inventory mismatch: "+name)
    print("PASS", len(d["entries"]), "archive entries;",
          sum(r["files"] for r in d["entries"].values()), "files;",
          sum(r["bytes"] for r in d["entries"].values()), "bytes")


def main():
    p=argparse.ArgumentParser(description=__doc__)
    sub=p.add_subparsers(dest="cmd",required=True)
    sub.add_parser("verify")
    sub.add_parser("fetch",help="explicitly fetch the exact public snapshot; no tags or branch updates")
    co=sub.add_parser("checkout",help="make a separate detached historical worktree (offline)")
    co.add_argument("output",type=Path)
    for k in ("file","tree"):
        a=sub.add_parser(k,help="materialize an exact historical input to a new external path (offline)")
        a.add_argument("name")
        a.add_argument("output",type=Path)
        if k=="file":a.add_argument("--source",type=Path,help="explicit verified local copy instead of Git objects")
    a=p.parse_args()
    if a.cmd=="verify":
        verify()
    elif a.cmd=="fetch":
        d=load()
        # No moving tags/branches, no arbitrary URL; normal TLS validation.
        if subprocess.run(["git","--no-replace-objects","-C",str(ROOT),"cat-file","-e",
                           d["commit"]+"^{commit}"],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL).returncode:
            subprocess.run(["git","--no-replace-objects","-C",str(ROOT),"fetch","--no-tags","--depth=1",URL,d["commit"]],check=True)
        snapshot(d)
    elif a.cmd=="checkout":
        d=load();snapshot(d)
        output=destination(a.output)
        subprocess.run(["git","--no-replace-objects","-C",str(ROOT),"worktree","add","--detach",str(output),d["commit"]],check=True)
        need(subprocess.check_output(["git","--no-replace-objects","-C",str(output),"rev-parse","HEAD"]).decode().strip()==d["commit"],
             "history checkout not pinned")
    elif a.cmd=="tree":
        restore_tree(a.name,a.output)
    else:
        restore_file(a.name,a.output,a.source)


if __name__=="__main__":
    main()
