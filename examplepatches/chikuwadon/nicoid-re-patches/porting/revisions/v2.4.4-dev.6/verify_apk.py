"""Verify the Cast dispatch and failure paths in the patched APK."""
from pathlib import Path
import re
import runpy
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

method = runpy.run_path(str(Path(__file__).with_name("build_candidate.py")))["method"]
apk, tools = map(Path, sys.argv[1:])
cp = ":".join(str(p.resolve()) for p in sorted(tools.rglob("*.jar")))
owners = {
    "server": "e/e/a/o2",
    "worker": "e/e/a/o2$a",
    "stream": "e/e/a/p",
    "dispatch": "e/e/a/CastPlaybackStart244",
    "sender": "com/sauzask/nicoid/NicoidChormecastSenderService",
    "connection": "app/nicoid/castmigration/NicoidCastServiceConnection",
    "session": "app/nicoid/castmigration/NicoidCastSession",
    "options": "app/nicoid/castmigration/NicoidCastOptionsProvider",
}
with TemporaryDirectory() as tmp, ZipFile(apk) as archive:
    work = Path(tmp)
    for name in archive.namelist():
        if not re.fullmatch(r"classes\d*\.dex", name):
            continue
        dex = work / name
        dex.write_bytes(archive.read(name))
        subprocess.run(
            ["java", "-cp", cp, "org.jf.baksmali.Main", "disassemble", "-j", "1",
             "--sequential-labels", "-a", "28", "--classes", ",".join(f"L{x};" for x in owners.values()),
             "-o", str(work), str(dex)], check=True, timeout=60,
        )
    code = {k: (work / (name + ".smali")).read_text() for k, name in owners.items()}

server = method(code["server"], "run()V")
assert re.search(r"CastPlaybackStart244;->post\(Le/e/a/o2;\)Z\s+move-result v0\s+if-nez v0, (:\w+)\s+new-instance v0, Ljava/lang/Thread;[\s\S]*?o2\$a;-><init>", server)
assert "l3/m;->e()V" in method(code["worker"], "run()V")
assert "o2;->n:Le/e/a/l3/m;" in code["stream"]
post = method(code["dispatch"], "post(Le/e/a/o2;)Z")
assert "instance-of v1, v0, Lcom/sauzask/nicoid/NicoidChormecastSenderService;" in post
assert post.index("->getMainLooper()") < post.index("Handler;-><init>(Landroid/os/Looper;)") < post.index("Handler;->post(")
run = method(code["dispatch"], "run()V")
branches = re.findall(r"\bif-\w+ [^\n]+, (:\w+)", run)
assert len(branches) == 5 and len(set(branches)) == 1
assert run.index("->n:Le/e/a/o2;") < run.index("->b:Ljava/lang/String;") < run.index("->t:Ljava/lang/String;")
assert run.index("->c:Lapp/nicoid/castmigration/") < run.index("->d:Lcom/google/android/gms/cast/") < run.index("->e()V")
assert run.index("->e()V") < run.index("\n    " + branches[0] + "\n")

send = method(code["sender"], "e()V")
guard = re.search(r"if-eqz v4, (:\w+)\s+invoke-virtual .*->trySend\([^\n]+\)Z\s+move-result v4\s+if-eqz v4, \1", send)
assert guard and send.index("->trySend(") < send.index("Playback load submitted") < send.index("Landroid/app/PendingIntent;->getActivity")
assert re.search(r"\n    " + re.escape(guard[1]) + r"\s+return-void\s+\.end method", send)
try_send = method(code["connection"], "trySend(Ljava/lang/String;Ljava/lang/String;)Z")
assert "NicoidCastSession;->send(Ljava/lang/String;)Z" in try_send
assert ".catch Ljava/lang/RuntimeException;" in try_send and "Cast command not sent" in try_send
assert "->trySend(" in method(code["connection"], "send(Ljava/lang/String;Ljava/lang/String;)V")
assert "->requireMainThread()V" in method(code["session"], "send(Ljava/lang/String;)Z")
assert "->setMessageReceivedCallbacks(" in code["session"]
assert '"FAB5A9D8"' in code["options"] and "->setSupportedNamespaces(" not in code["options"]
print("PASS: actual APK Cast main-thread handoff, stale source guards, send failure handling, receiver wiring")
