"""Reproduce the private application revision from the exact previous candidate.

No CI, Gradle speed-up implementation, release, stock code or private binary is
stored here. The official integrated lineage is the parent revision's recipe.
"""
import copy
import hashlib
import io
from zipfile import ZipFile
import importlib.util
import json
import os
import re
import sys
import tempfile
from pathlib import Path
from types import SimpleNamespace

HERE = Path(__file__).resolve().parent
PREVIOUS = HERE.parent / "v2.6.4-dev.20"
COMPRESSION = HERE.parent / "v2.6.4-dev.19"
BASE = HERE.parent / "v2.6.4-dev.10"
OLD = "2.6.4-dev.20"
VERSION = "2.6.4-dev.21"
PARENT = "c5a4a0d9893681193d43ac546c6222e7b74268c4d61392856b560a49c4dfae41"
H, D = "nicoid/helpers.mpe", "nicoid/method-delta.dex"
C, I, Z = "nicoid/cast-sdk.zip","sdk-1.dex","nicoid/resources.zip"
K = C+"!"+I
SCOPE = {K: {"Lapp/nicoid/castmigration/NicoidCastSession;"}, H: {"Le/e/a/SharedThumbnail319;"}, D: {"Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;", "Lcom/sauzask/nicoid/NicoidVideoInfoFragment;"}}

def load(name, directory):
    spec = importlib.util.spec_from_file_location(name, directory / "reproduce.py")
    module = importlib.util.module_from_spec(spec)
    sys.path.insert(0, str(directory))
    try:
        spec.loader.exec_module(module)
    finally:
        sys.path.pop(0)
    return module

def engine():
    b = load("runtime321", BASE)
    b.need(b.VERSION == "2.6.4-dev.10", "wrong shared assembler")
    b.prev = SimpleNamespace(VERSION=OLD, prev=b.prev.prev)
    b.HERE, b.VERSION, b.PARENT = HERE, VERSION, PARENT
    def overlays():
        rows = json.loads((HERE / "overlays.json").read_text())
        expected = {(p, t) for p, ts in SCOPE.items() for t in ts}
        b.need(len(rows) == len(expected) and {(r["payload"],r["type"]) for r in rows} == expected, "unreviewed runtime scope")
        for r in rows:
            path = "overlays/" + r["type"][1:-1] + ".json"
            b.need(r["kind"] == "replace" and r["path"] == path and b.sha(HERE / path) == r["sha256"], "unreviewed runtime splice")
            b.need(all(re.fullmatch("[a-f0-9]{64}",r[k]) for k in ("parent_sha256","definition_sha256")), "missing parent or candidate type pin")
        b.need({str(f.relative_to(HERE)) for f in (HERE/"overlays").rglob("*") if f.is_file()} == {r["path"] for r in rows},"unused runtime splice")
        return sorted(rows,key=lambda r:r["type"])
    b.overlay_plan = overlays
    def native(src, material, additions, cache, tmp, cp, classes, java):
        b.need(not additions and material == src.read(b.M), "unexpected registry or material mutation")
        native_dir = tmp / "native"
        native_dir.mkdir()
        changed = {D: b.payload(src,[r for r in overlays() if r["payload"] == D],D,cp,classes,native_dir)}
        cast_dir = tmp / "cast"; cast_dir.mkdir()
        with ZipFile(io.BytesIO(src.read(C))) as before:
            b.need(before.namelist() == ["entrypoints.dex",I,"sdk-2.dex","sdk-3.dex"] and before.testzip() is None, "Cast SDK layout")
            old = before.read(I)
            b.need(hashlib.sha256(old).hexdigest() == "afefb17921a36fcab4d33f68486e19ab694eea6e7ce8edd55fd8796bb72318b1", "unreviewed Cast input")
            blob = b.payload(SimpleNamespace(read=lambda _:old),[r for r in overlays() if r["payload"]==K],K,cp,classes,cast_dir)
            buf = io.BytesIO()
            with ZipFile(buf,"w") as out:
                for meta in before.infolist():
                    out.writestr(copy.copy(meta),blob if meta.filename==I else before.read(meta),compresslevel=9)
            changed[C] = buf.getvalue()
        resource_spec = importlib.util.spec_from_file_location("resources321",HERE/"resource_order.py")
        resource_order = importlib.util.module_from_spec(resource_spec)
        resource_spec.loader.exec_module(resource_order)
        changed[Z] = resource_order.reorder(src.read(Z))
        return changed
    b.build_registry = native
    base_assemble = b.assemble
    compress = load("fixed319", COMPRESSION).pack
    def assemble(parent,cache,tmp,out):
        raw = tmp/"uncompressed.mpp"
        base_assemble(parent,cache,tmp,raw)
        sha = (HERE/"uncompressed-source.sha256").read_text().split()[0]
        b.need(b.sha(raw) == sha, "raw source replay mismatch")
        compress(COMPRESSION,cache,raw,sha,out,parent=parent,parent_sha=PARENT,
                 output_sha=(HERE/"candidate.sha256").read_text().split()[0])
    b.assemble = assemble
    def verified_parent(cache):
        cache.mkdir(parents=True,exist_ok=True)
        dest = cache / ("verified-"+OLD+".mpp")
        if not dest.is_file() or b.sha(dest) != PARENT:
            with tempfile.TemporaryDirectory(dir=cache) as t:
                out = Path(t)/"parent.mpp"
                b.run(sys.executable,"-B",PREVIOUS/"reproduce.py","--output",out,"--cache",cache)
                b.need(b.sha(out) == PARENT, "parent reproduction")
                os.replace(out,dest)
        return dest
    b.verified_parent = verified_parent
    return b

if __name__ == "__main__":
    engine().main()
