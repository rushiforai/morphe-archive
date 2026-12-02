"""Compare SDK helpers and their callers before and after relocation."""
from collections import Counter
import json
from pathlib import Path
import re
import sys


def inventory(directory):
    files = {}
    for path in sorted(directory.rglob("*.smali")):
        source = path.read_text()
        owner = source.splitlines()[0].split()[-1]
        assert owner not in files
        files[owner] = source
    return files


before = inventory(Path(sys.argv[1]))
after = inventory(Path(sys.argv[2]))
previous = json.loads(Path(sys.argv[3]).read_text())
new_owner = "Le/d/b/b/e/n/r/b;"
names = (
    "validateObjectHeader", "requireParcelFieldSize", "completeStatusTask",
    "requireParcelValueSize", "newToStringHelper", "ensureAtParcelEnd", "readParcelBoolean",
    "readParcelDouble", "readParcelFloat", "readParcelInt", "readParcelInteger",
    "readParcelLong", "readObjectWrapperAndRecycle",
)
assert len(previous) == len(names)
mapping = {
    old: new_owner + "->" + new + "(" + old.split("(", 1)[1]
    for old, new in zip(previous, names)
}
reverse = {new: old for old, new in mapping.items()}


def method(classes, descriptor):
    owner, signature = descriptor.split("->")
    return re.search(r"(?m)^\.method ([^\n]+) " + re.escape(signature)
                     + r"\n([\s\S]*?)^\.end method", classes[owner])


def normalize(body, relocated):
    if relocated:
        for new, old in reverse.items():
            body = body.replace(new, old)
    labels = {}

    def label_match(match):
        key = match[0]
        return labels.setdefault(key, f":label{len(labels)}")

    body = re.sub(r":(?:cond|goto|try_start|try_end|catch|catchall)_\w+", label_match, body)
    body = body.replace("const-string/jumbo", "const-string")
    return [line.strip() for line in body.splitlines()
            if line.strip() and not line.strip().startswith((".line", "#"))]


for old, new in mapping.items():
    former, current = method(before, old), method(after, new)
    assert former and current and former[1] == current[1], old
    assert method(after, old) is None, old
    assert normalize(former[2], False) == normalize(current[2], True), old

project_types = ("Le/d/b/b/", "Lcom/google/android/gms/")
moved = Counter()
ref = re.compile(r"(?m)^\s*invoke-static(?:/range)? .*?, (L\S+;->\S+)$")
for owner, source in after.items():
    for descriptor in ref.findall(source):
        assert descriptor not in mapping, (owner, descriptor)
        if descriptor in reverse:
            assert owner.startswith(project_types), (owner, descriptor)
            moved[descriptor] += 1
assert moved == {mapping[old]: len(callers) for old, callers in previous.items()}, moved
for owner in ("Landroidx/appcompat/app/AppCompatDelegateImpl$j;", "Le/b/a/a/a;"):
    assert not any(prefix in after[owner] for prefix in project_types), owner
print(f"PASS {len(mapping)} SDK methods retain their bodies and flags, {sum(moved.values())} call sites relocated")
