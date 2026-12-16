"""Keep regular Blinkit runtime identical to the published v0.0.5, except version label."""
import subprocess
from pathlib import Path
base="e517fb0f3f5191b236887f1044785c2ef4c0d328"
prefixes=["patches/src/main/kotlin/dev/vtsal/blinkit/","extensions/extension/src/main/java/dev/vtsal/blinkit/","patches/src/main/resources/blinkit/"]
for prefix in prefixes:
    for p in subprocess.check_output(["git","ls-tree","-r","--name-only",base,prefix],text=True).splitlines():
        original=subprocess.check_output(["git","show",base+":"+p])
        if p.endswith("/PatchSettingsActivity.java"):
            original=original.replace(b"morphe blinkit 0.0.5",b"morphe blinkit 0.0.6")
        assert Path(p).read_bytes()==original,p
assert len(list(Path("patches/src/main/kotlin/dev/vtsal/blinkitlit/patches").glob("*.kt")))==12
assert len(list(Path("extensions/extension/src/main/java/dev/vtsal/blinkitlit/extension").glob("*.java")))==38
print("Regular Blinkit stable code preserved; Lit namespace present.")
