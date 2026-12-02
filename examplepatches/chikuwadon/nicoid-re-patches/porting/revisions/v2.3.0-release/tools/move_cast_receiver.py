"""Restore the existing receiver protocol to its application callback."""
from pathlib import Path
import sys
from zipfile import ZipFile, ZIP_DEFLATED

source, baseline, output = map(Path, sys.argv[1:])
name = "com/sauzask/nicoid/NicoidChormecastSenderService$a"
callback = f"L{name};"
dispatcher = "method-delta/e/d/b/b/d/f/q.smali"

with ZipFile(source) as archive:
    entries = {entry: archive.read(entry) for entry in archive.namelist()}

dispatch = entries[dispatcher].decode()
start = dispatch.index("    iget-object v2, p0, Le/d/b/b/d/f/q;->a:")
end = dispatch.index("    .line 8\n    :cond_8b", start)
body_start = dispatch.index("    const/4 v3, 0x0", start, end)
body = dispatch[body_start:end]
assert body.endswith("    return-void\n\n")
assert "Le/d/b/b/" not in body
assert all(f'"{key}"' in body for key in ("type", "mpduration", "mpposition", "mpisplay", "iscomment"))

replacement = f"""    iget-object v2, p0, Le/d/b/b/d/f/q;->c:Ljava/lang/String;

    check-cast v1, {callback}

    invoke-virtual {{v1, v2}}, {callback}->onReceiverMessage(Ljava/lang/String;)V

    return-void

"""
entries[dispatcher] = (dispatch[:start] + replacement + dispatch[end:]).encode()

matches = list(baseline.glob(f"*/{name}.smali"))
assert len(matches) == 1
original_callback = matches[0].read_text()
assert original_callback.count(".method ") == 1
receiver = """
# The Cast transport dispatches this callback on its handler's thread.
.method public final onReceiverMessage(Ljava/lang/String;)V
    .registers 7

    move-object v1, p0

    move-object v2, p1

    const/4 v0, 0x1

""" + body.rstrip() + "\n.end method\n"
entries[f"method-delta/{name}.smali"] = (original_callback + receiver).encode()

with ZipFile(output, "x", ZIP_DEFLATED) as archive:
    for entry, data in sorted(entries.items()):
        archive.writestr(entry, data)
