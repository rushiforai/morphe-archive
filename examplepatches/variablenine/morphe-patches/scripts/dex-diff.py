#!/usr/bin/env python3
"""
Reports what other patches did to this bundle's own classes inside a patched app.

    dex-diff.py <dexdump> <our extension dex> <patched apk> [label]

The official patches rewrite certain calls in every class of an app, ours included
(for example the YouTube theme patch wraps every text colour that is set). That is
expected and harmless as long as it is understood, so this prints each change for a
person or an agent to judge. It only fails when one of our classes is missing.

    dex-diff.py --calls <dexdump> <patched apk> <class> <method> [label]

Checks that the code of a class of the patched app still calls a method, both written
as dexdump writes them: 'Lokhttp3/OkHttpClient$Builder;' and
'Lapp/variablenine/archive/net/ClientHook;.onClientBuild'.

    dex-diff.py --keeper <dexdump> <patched apk> [label]

Checks the other place where the Profile archive changes the app's own code: the object
that keeps the account's settings has to hand itself to the extension when it is made,
together with the name of its method that says whether mature content is shown. That
class has another name in every version of Reddit, so it is found by who calls the
extension. Says as well whether another patch has changed the method that is asked,
which is expected of a patch that switches mature content off.

    dex-diff.py --preview <dexdump> <patched apk> [label]

Checks the places where the Markdown preview changes the app's own code: one constructor
hands the text it is about to store to the extension and stores what comes back, and the
app's code for writing a comment tells the extension which text is its own. The classes
of the first have another name in every version of Reddit, so all of it is found by who
calls the extension.
"""
import difflib
import os
import re
import subprocess
import sys
import tempfile
import zipfile


def classes(dexdump, path):
    out = subprocess.run([dexdump, "-d", path], capture_output=True, text=True, errors="replace").stdout
    result, current, lines = {}, None, []
    for line in out.split("\n"):
        start = re.match(r"\s+Class descriptor\s+: '(L[^']+;)'", line)
        if start:
            if current:
                result[current] = lines
            current, lines = start.group(1), []
            continue
        if current is None:
            continue
        if "|" in line and re.match(r"^[0-9a-f]{6}:", line):
            code = line.split("|", 1)[1]
            if code.startswith("["):
                # Method header: keep the name, drop the address.
                code = re.sub(r"^\[[0-9a-f]+\] ", "", code)
            code = re.sub(r"^[0-9a-f]{4}: ", "", code)
            code = re.sub(r" // (method|field|string|type|class|proto|call_site|method_handle)@[0-9a-f]+", "", code)
            code = re.sub(r" // [+-][0-9a-f]+", "", code)
            lines.append(code)
    if current:
        result[current] = lines
    return result


def dex_files(apk):
    """Yields the path of a copy of each dex file of an app."""
    with zipfile.ZipFile(apk) as archive:
        for name in archive.namelist():
            if not re.match(r"classes\d*\.dex$", name):
                continue
            with tempfile.NamedTemporaryFile(suffix=".dex", delete=False) as tmp:
                tmp.write(archive.read(name))
            try:
                yield tmp.name
            finally:
                os.unlink(tmp.name)


def calls():
    dexdump, apk, owner, method = sys.argv[2:6]
    label = sys.argv[6] if len(sys.argv) > 6 else "app"
    found = False
    for path in dex_files(apk):
        body = classes(dexdump, path).get(owner)
        if body is None:
            continue
        found = True
        if any("invoke" in line and method in line for line in body):
            print(f"{label}: {owner} calls {method}")
            return 0
    if not found:
        print(f"PROBLEM: {label}: {owner} is not in the patched app")
    else:
        print(f"PROBLEM: {label}: {owner} does not call {method} in the patched app")
    return 1


REPORT = "Lapp/variablenine/archive/core/Viewer;.keeper:(Ljava/lang/Object;Ljava/lang/String;)V"
STORED_AS = '"nsfw_over18_enabled"'
PREFERENCE = "Lcom/reddit/domain/model/AccountPreferences;.getOver18:()Z"


def methods(dexdump, path):
    """Yields (class, method name, method type, instructions) for every method with code."""
    out = subprocess.run([dexdump, "-d", path], capture_output=True, text=True, errors="replace").stdout
    owner = name = kind = None
    code = []
    for line in out.split("\n"):
        start = re.match(r"\s+Class descriptor\s+: '(L[^']+;)'", line)
        if start:
            if name is not None:
                yield owner, name, kind, code
            owner, name, kind, code = start.group(1), None, None, []
            continue
        header = re.match(r"^\s+name\s+: '([^']+)'$", line)
        if header:
            if name is not None:
                yield owner, name, kind, code
            name, kind, code = header.group(1), None, []
            continue
        if name is None:
            continue
        signature = re.match(r"^\s+type\s+: '([^']+)'$", line)
        if signature and kind is None:
            kind = signature.group(1)
            continue
        instruction = re.match(r"^[0-9a-f]{6}:[^|]*\|[0-9a-f]{4}: (.*)$", line)
        if instruction:
            code.append(instruction.group(1))
    if name is not None:
        yield owner, name, kind, code


def keeper():
    dexdump, apk = sys.argv[2:4]
    label = sys.argv[4] if len(sys.argv) > 4 else "app"
    callers, asked = [], {}
    for path in dex_files(apk):
        for owner, name, kind, code in methods(dexdump, path):
            if owner.startswith("Lapp/variablenine/"):
                continue
            if kind == "()Z" and any(STORED_AS in line for line in code) and any(PREFERENCE in line for line in code):
                asked.setdefault(owner, []).append((name, code))
            for i, line in enumerate(code):
                if line.startswith("invoke-static") and REPORT in line:
                    told = re.match(r'const-string(?:/jumbo)? v\d+, "([^"]*)"', code[i - 1]) if i else None
                    leaves = code[i + 1].startswith("return-void") if i + 1 < len(code) else False
                    callers.append((owner, name, told.group(1) if told else None, leaves))
    if not callers:
        print(f"PROBLEM: {label}: nothing in the patched app reports to the Profile archive's Viewer. "
              f"It cannot ask whether mature content is shown, and shows none.")
        return 1
    ok = True
    for owner, name, told, leaves in callers:
        readable = owner[1:-1].replace("/", ".")
        if name != "<init>" or told is None or not leaves:
            print(f"PROBLEM: {label}: the report to the Profile archive in {readable}.{name} is not as the patch wrote it")
            ok = False
            continue
        getters = [code for getter, code in asked.get(owner, []) if getter == told]
        if len(asked.get(owner, [])) != 1 or not getters:
            print(f"PROBLEM: {label}: {readable} reports {told}() as its setting for mature content, and that is "
                  f"not the one method there that reads the setting")
            ok = False
            continue
        print(f"{label}: {readable} reports to the Profile archive when it is made; mature content is asked of {told}()")
        others = sorted({re.search(r"(L[^;]+;)\.", line).group(1)[1:-1].replace("/", ".")
                         for line in getters[0]
                         if line.startswith("invoke-static") and re.search(r" Lapp/(?!variablenine/)", line)})
        for other in others:
            print(f"{label}:   another patch has its say in {told}(): {other}")
    return 0 if ok else 1


PREVIEW = "Lapp/variablenine/archive/editor/Preview;."


def preview():
    dexdump, apk = sys.argv[2:4]
    label = sys.argv[4] if len(sys.argv) > 4 else "app"
    styled, told = [], []
    for path in dex_files(apk):
        for owner, name, kind, code in methods(dexdump, path):
            if owner.startswith("Lapp/variablenine/"):
                continue
            for i, line in enumerate(code):
                if not line.startswith("invoke-static") or PREVIEW not in line:
                    continue
                readable = owner[1:-1].replace("/", ".")
                if PREVIEW + "styled:" in line:
                    stored = (i + 2 < len(code) and code[i + 1].startswith("move-result-object")
                              and code[i + 2].startswith("iput-object"))
                    styled.append((readable, name, stored))
                else:
                    told.append((owner, readable, name, "value" if PREVIEW + "value:" in line else "state"))
    ok = True
    if len(styled) != 1:
        print(f"PROBLEM: {label}: {len(styled)} places in the patched app hand a text to the Markdown preview "
              f"before it is laid out. There is to be exactly one. {styled}")
        ok = False
    for readable, name, stored in styled:
        if name != "<init>" or not stored:
            print(f"PROBLEM: {label}: the call to the Markdown preview in {readable}.{name} is not as the patch wrote it")
            ok = False
        else:
            print(f"{label}: {readable} hands the text it is about to lay out to the Markdown preview")
    if not told:
        print(f"PROBLEM: {label}: nothing in the patched app tells the Markdown preview which text is being "
              f"written. It draws nothing differently.")
        ok = False
    for owner, readable, name, what in told:
        if not owner.startswith("Lcom/reddit/reply/"):
            print(f"PROBLEM: {label}: {readable}.{name} tells the Markdown preview its text and is not part of "
                  f"the app's code for writing a comment")
            ok = False
        else:
            print(f"{label}: {readable}.{name} tells the Markdown preview its text (as a {what})")
    return 0 if ok else 1


def main():
    if len(sys.argv) > 1 and sys.argv[1] == "--calls":
        return calls()
    if len(sys.argv) > 1 and sys.argv[1] == "--preview":
        return preview()
    if len(sys.argv) > 1 and sys.argv[1] == "--keeper":
        return keeper()
    dexdump, ours_path, apk = sys.argv[1:4]
    label = sys.argv[4] if len(sys.argv) > 4 else "app"
    ours = classes(dexdump, ours_path)
    found = {}
    for path in dex_files(apk):
        for descriptor, body in classes(dexdump, path).items():
            if descriptor in ours:
                found[descriptor] = body
    missing = sorted(set(ours) - set(found))
    changed = sorted(d for d in ours if d in found and found[d] != ours[d])
    print(f"{label}: {len(found)} of {len(ours)} of our classes are in the patched app, "
          f"{len(changed)} rewritten by other patches")
    for descriptor in changed:
        diff = [line for line in difflib.unified_diff(ours[descriptor], found[descriptor], lineterm="", n=0)
                if not line.startswith(("---", "+++", "@@"))]
        print(f"  {descriptor}")
        for line in diff[:12]:
            print(f"      {line[:160]}")
    if missing:
        print(f"PROBLEM: {label}: classes missing from the patched app: {', '.join(missing[:10])}")
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
