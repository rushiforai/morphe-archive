"""Promote dev.5 with the Cast playback dispatch fix."""
from copy import copy
from io import BytesIO
from pathlib import Path
import runpy
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
prev = runpy.run_path(str(HERE.parent / "v2.4.4-dev.5/build_candidate.py"))
api, assemble, replace, method = (prev[key] for key in ("api", "assemble", "replace", "method"))
BASE_SHA = "28088501ea8e9e79344d49d68506fc6e9eb64f05578e0051ebafe43f10e60e91"
VERSION = "2.4.4-dev.6"
SERVER = "Le/e/a/o2;"
DISPATCH = "Le/e/a/CastPlaybackStart244;"
SENDER = "Lcom/sauzask/nicoid/NicoidChormecastSenderService;"
CONNECTION = "Lapp/nicoid/castmigration/NicoidCastServiceConnection;"
SEND = "send(Ljava/lang/String;Ljava/lang/String;)V"
TRY_SEND = "trySend(Ljava/lang/String;Ljava/lang/String;)Z"


def patch_server(raw):
    body = method(raw, "run()V")
    old = """    new-instance v0, Ljava/lang/Thread;

    new-instance v1, Le/e/a/o2$a;

    invoke-direct {v1, p0}, Le/e/a/o2$a;-><init>(Le/e/a/o2;)V

    invoke-direct {v0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    invoke-virtual {v0}, Ljava/lang/Thread;->start()V"""
    new = f"""    invoke-static {{p0}}, {DISPATCH}->post({SERVER})Z
    move-result v0
    if-nez v0, :cast_dispatched

{old}

    :cast_dispatched"""
    return replace(raw, body, replace(body, old, new))


def patch_sender(raw):
    body = method(raw, "e()V")
    old = f"    invoke-virtual {{v4, v5, v0}}, {CONNECTION}->{SEND}"
    new = f"""    if-eqz v4, :playback_aborted

    invoke-virtual {{v4, v5, v0}}, {CONNECTION}->{TRY_SEND}
    move-result v4
    if-eqz v4, :playback_aborted

    const-string v4, "NicoidCast"
    const-string v5, "Playback load submitted"
    invoke-static {{v4, v5}}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I"""
    body_updated = replace(body, old, new)
    assert body_updated.endswith(".end method\n")
    body_updated = body_updated.removesuffix(".end method\n") + """    :playback_aborted
    return-void
.end method
"""
    return replace(raw, body, body_updated)


def patch_connection(raw):
    body = method(raw, SEND)
    wrapper = f""".method public {SEND}
    .registers 3
    invoke-virtual {{p0, p1, p2}}, {CONNECTION}->{TRY_SEND}
    return-void
.end method
"""
    return replace(raw, body, wrapper).rstrip() + "\n\n" + (HERE / "CastSend.smali").read_text()


def edit_dex(data, directory, cp, edits, additions=None):
    classes = api.disassemble(data, directory, cp)
    return assemble(classes, directory, cp, {owner: edit(classes[owner][1]) for owner, edit in edits.items()},
                    additions or {})


def edit_sdk(data, work, cp):
    out = BytesIO()
    with ZipFile(BytesIO(data)) as original, ZipFile(out, "w") as sdk:
        for item in original.infolist():
            member = original.read(item)
            if item.filename == "entrypoints.dex":
                member = edit_dex(member, work / "entrypoints", cp, {SENDER: patch_sender})
            if item.filename == "sdk-3.dex":
                source = HERE / "CastPlaybackStart244.smali"
                standalone = work / "dispatch.dex"
                subprocess.run(["java", "-cp", cp, "org.jf.smali.Main", "assemble", "-a", "28",
                                "-o", str(standalone), str(source)], check=True, timeout=30)
                _, canonical = api.disassemble(standalone.read_bytes(), work / "dispatch", cp)[DISPATCH]
                member = edit_dex(member, work / "sdk3", cp, {CONNECTION: patch_connection},
                                  {DISPATCH: (work / "new-helpers/e/e/a" / source.name, canonical)})
            sdk.writestr(copy(item), member, compresslevel=9)
    return out.getvalue()


def build(base, tools, output):
    api.require(api.sha(base.read_bytes()) == BASE_SHA, "Expected the verified dev.5")
    cp = ":".join(str(p.resolve()) for p in sorted(tools.rglob("*.jar")))
    api.require(bool(cp), "Missing pinned smali")
    with TemporaryDirectory() as tmp, ZipFile(base) as original:
        work = Path(tmp)
        helpers = "nicoid/helpers.mpe"
        classes = api.disassemble(original.read(helpers), work / "helpers", cp)
        versions = {"Le/e/a/ModernShorts;", "Le/e/a/PatchVersion237;"}
        changes = {}
        for owner in versions:
            raw = classes[owner][1]
            api.require(prev["NEW"] in raw, "Missing previous version in " + owner)
            changes[owner] = raw.replace(prev["NEW"], VERSION)
        delta, sdk, manifest = "nicoid/method-delta.dex", "nicoid/cast-sdk.zip", "META-INF/MANIFEST.MF"
        updates = {
            helpers: assemble(classes, work / "helpers", cp, changes),
            delta: edit_dex(original.read(delta), work / "delta", cp, {SERVER: patch_server}),
            sdk: edit_sdk(original.read(sdk), work, cp),
            manifest: replace(original.read(manifest), b"Version: 2.4.4-dev.5\r\n",
                              b"Version: 2.4.4-dev.6\r\n"),
        }
        with ZipFile(output, "x") as candidate:
            for item in original.infolist():
                data = updates[item.filename] if item.filename in updates else original.read(item)
                candidate.writestr(copy(item), data, compresslevel=9)
        with ZipFile(output) as candidate:
            api.require(candidate.testzip() is None and candidate.namelist() == original.namelist(),
                        "Invalid candidate archive")
    print(VERSION, api.sha(output.read_bytes()))


if __name__ == "__main__":
    build(*map(Path, sys.argv[1:]))
