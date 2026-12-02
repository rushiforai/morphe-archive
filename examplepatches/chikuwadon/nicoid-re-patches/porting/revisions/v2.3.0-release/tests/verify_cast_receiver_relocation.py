"""Compare receiver-protocol bytecode before and after extracting it from the old SDK."""
from pathlib import Path
import re
import sys

before, after = map(Path, sys.argv[1:])
dispatcher = "e/d/b/b/d/f/q.smali"
receiver = "com/sauzask/nicoid/NicoidChormecastSenderService$a.smali"

def read(directory, path):
    entry, = directory.glob(f"*/{path}")
    return entry.read_text()

def handler_body(text):
    start = text.index("    const/4 v3, 0x0")
    end = text.index("    return-void", start) + len("    return-void")
    return text[start:end]

def normalize(text):
    labels = {}
    text = re.sub(
        r":(goto|cond|try_start|try_end|catch)_\w+",
        lambda match: labels.setdefault(match[0], f":L{len(labels)}"),
        text,
    )
    return [line.strip().replace("const-string/jumbo", "const-string")
            for line in text.splitlines() if line.strip() and not line.strip().startswith((".", "#"))]

old_protocol = handler_body(read(before, dispatcher))
new_receiver = read(after, receiver)
new_protocol = handler_body(new_receiver.split("onReceiverMessage(Ljava/lang/String;)V", 1)[1])
assert normalize(old_protocol) == normalize(new_protocol)
new_dispatch = read(after, dispatcher)
assert new_dispatch.count("->onReceiverMessage(Ljava/lang/String;)V") == 1
assert "Lorg/json/JSONObject;" not in new_dispatch
assert re.search(r'->c:Ljava/lang/String;.*?\n\s+check-cast v1,.*?\n\s+invoke-virtual \{v1, v2\}, .*?->onReceiverMessage\(Ljava/lang/String;\)V', new_dispatch, re.S)
print("PASS bytecode protocol, register dispatch and ownership validated against applied dev.29")
