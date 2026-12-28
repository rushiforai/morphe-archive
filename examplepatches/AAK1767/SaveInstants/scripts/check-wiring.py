#!/usr/bin/env python3
"""
Checks the seam between the Kotlin patch and the Java extension, which no compiler sees.

The patch finds the extension's methods by NAME inside the patched app, as strings in smali. Rename a
method on one side only and everything still compiles, the bundle still builds, and the patch then
fails (or, worse, silently does nothing) on the phone. This catches that in a second, offline.

    python scripts/check-wiring.py          # exit 0 = wired, 1 = broken

Checks:
  1. every Bridge("name", ...) in MediaBridges.kt has a `public static ... name(Object)` stub in InstagramMedia.java,
     and every VIEWER_STUB_* in ViewerButton.kt has its stub in Viewer.java
  2. every extension method the patch calls by descriptor (invoke-static ... Lapp/saveinstants/extension/X;->m(sig)ret)
     exists in X.java with that exact name, parameter types and return type
  3. every InstagramMedia stub the extension code uses has a Bridge, so no capture reads a stub left returning null
"""
import re
import sys
import pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
KT = ROOT / "patches/src/main/kotlin/app/morphe/patches/instagram"
EXT = ROOT / "extensions/instagram/src/main/java/app/saveinstants/extension"

JAVA_TYPES = {
    "V": "void", "Z": "boolean", "I": "int", "J": "long", "Ljava/lang/Object;": "Object",
    "Landroid/content/Context;": "Context", "Landroid/os/Bundle;": "Bundle", "Landroid/view/View;": "View",
    "Ljava/lang/String;": "String", "Ljava/util/List;": "List<?>",
    "Ljava/io/File;": "File",
    "Lapp/saveinstants/extension/CameraGallery$VideoReplacement;": "VideoReplacement",
}

failures = []


def fail(message):
    failures.append(message)


def split_descriptor(params):
    out, i = [], 0
    while i < len(params):
        if params[i] == "L":
            j = params.index(";", i) + 1
            out.append(params[i:j]); i = j
        else:
            out.append(params[i]); i += 1
    return out


def java_methods(path):
    """name -> list of (returnType, [paramTypes]) for static and instance methods."""
    text = path.read_text(encoding="utf-8")
    found = {}
    for m in re.finditer(r"^\s*(?:public |private |protected )?(static )?(?:final |synchronized )?([\w<>?\[\], .]+?)\s+(\w+)\(([^)]*)\)\s*\{", text, re.M):
        static, ret, name, params = m.group(1), m.group(2).strip(), m.group(3), m.group(4).strip()
        types = [p.strip().rsplit(" ", 1)[0].strip() for p in params.split(",")] if params else []
        found.setdefault(name, []).append((ret, types, bool(static)))
    return found


media = java_methods(EXT / "InstagramMedia.java")

# 1. bridges -> stubs
bridges = set(re.findall(r'Bridge\("(\w+)"', (KT / "saveinstants/MediaBridges.kt").read_text(encoding="utf-8")))
for name in sorted(bridges):
    sigs = media.get(name, [])
    if not any(static and types == ["Object"] for _, types, static in sigs):
        fail("MediaBridges.kt bridges '%s' but InstagramMedia.java has no `static ... %s(Object)` for it" % (name, name))

# 1b. the viewer button's stubs, which the patch rewrites by name (ViewerButton.kt: VIEWER_STUB_*)
viewer = java_methods(EXT / "Viewer.java")
viewer_shapes = {"currentItem": ["Object"], "available": [], "mediaClass": []}
viewer_kt = (KT / "saveinstants/ViewerButton.kt").read_text(encoding="utf-8")
viewer_stubs = re.findall(r'const val VIEWER_STUB_\w+ = "(\w+)"', viewer_kt)
if not viewer_stubs:
    fail("ViewerButton.kt declares no VIEWER_STUB_* constants")
for name in viewer_stubs:
    want = viewer_shapes.get(name)
    if want is None:
        fail("ViewerButton.kt rewrites a Viewer stub '%s' that check-wiring.py does not know the shape of" % name); continue
    if not any(static and types == want for _, types, static in viewer.get(name, [])):
        fail("ViewerButton.kt rewrites Viewer.%s but Viewer.java has no `static ... %s(%s)`" % (name, name, ", ".join(want)))
# 2. descriptors the patch calls
text = "\n".join(p.read_text(encoding="utf-8") for p in KT.rglob("saveinstants/*.kt"))
text = text.replace("$CONTROLS->", "Lapp/saveinstants/extension/InstantsControls;->")
text = text.replace("$GALLERY->", "Lapp/saveinstants/extension/CameraGallery;->")
text = text.replace("$REPLACEMENT", "Lapp/saveinstants/extension/CameraGallery$VideoReplacement;")
for m in re.finditer(r'(?:\$EXTENSION_PACKAGE|Lapp/saveinstants/extension)/([\w$]+);->(\w+)\(([^)]*)\)(\S+)', text):
    cls, method, params, ret = m.group(1), m.group(2), m.group(3), m.group(4).rstrip('",)')
    java = EXT / (cls.split("$", 1)[0] + ".java")
    if not java.exists():
        fail("the patch calls %s.%s but %s does not exist" % (cls, method, java.name)); continue
    want_params = [JAVA_TYPES.get(p, p) for p in split_descriptor(params)]
    want_ret = JAVA_TYPES.get(ret, ret)
    sigs = java_methods(java).get(method, [])
    if not any(r == want_ret and t == want_params for r, t, _ in sigs):
        fail("the patch calls %s.%s(%s)%s; %s has %s" % (cls, method, ",".join(want_params), want_ret, java.name,
             sigs or "no such method"))

# Instants' fragment and toolbar call these entry points from a different package.
control_java = (EXT / "InstantsControls.java").read_text(encoding="utf-8")
for name in ("bind", "compose"):
    if not re.search(r"^\s*public static void " + name + r"\(", control_java, re.M):
        fail("InstantsControls.%s must be public for calls from Instagram" % name)

# 3. stubs the extension uses -> bridges
used = set()
for java in EXT.glob("*.java"):
    if java.name == "InstagramMedia.java":
        continue
    used |= set(re.findall(r"InstagramMedia\.(\w+)\(", java.read_text(encoding="utf-8")))
for name in sorted(used - bridges):
    fail("the extension calls InstagramMedia.%s but no Bridge writes it, so it would always answer null" % name)

if failures:
    print("WIRING BROKEN:")
    for f in failures:
        print("  - " + f)
    sys.exit(1)
print("wiring ok: %d bridges, %d stubs used by the extension, patch descriptors all resolve" % (len(bridges), len(used)))
