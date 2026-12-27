"""Compile the distinct cumulative build/QA Java tools under CodeQL's tracer.

MPP production and all runtime checks stay in the canonical private build.
Use javac for extraction, not previous compiled classes or MPP bytes.
"""
import concurrent.futures
import importlib.util
import json
import os
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[2]
REV = ROOT / "porting/revisions"
CACHE = Path(sys.argv[1]).resolve()
spec = importlib.util.spec_from_file_location("locked_inputs", REV / "v2.6.4-dev.3/reproduce.py")
locked = importlib.util.module_from_spec(spec)
spec.loader.exec_module(locked)
pins = json.loads((REV / "v2.6.3-dev.4/inputs.json").read_text())
pins = {name: pin for name, pin in pins.items() if name.startswith("new/")}
with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
    list(pool.map(locked.fetch, [(CACHE / name, pin) for name, pin in pins.items()]))
cp = os.pathsep.join(str(CACHE / name) for name in sorted(pins))
javac = Path(os.environ["JAVA_HOME_21_X64"]) / "bin/javac"
exports = [f"--add-exports=java.base/jdk.internal.org.objectweb.asm{suffix}=ALL-UNNAMED"
           for suffix in ("", ".tree")]
groups = [[REV / "v2.6.3-dev.9/OverlayDex9.java"]]
for name in ("DexParity.java", "JvmRegistryAudit.java", "JvmRegistryAudit14.java",
             "Registry308.java", "Registry309.java", "RegistryEditor.java", "PlaybackRegisterGate.java"):
    groups.extend([[p] for p in sorted(REV.glob(f"v2.6.4-dev.*/**/{name}"))])
groups.append([REV / "v2.6.4-dev.18/qa" / name for name in ("CacheReg.java", "Callers.java")])
def compile_group(item):
    i, sources = item
    out = CACHE / "trace-classes" / str(i)
    out.mkdir(parents=True, exist_ok=True)
    subprocess.run([str(javac), "-source", "17", "-target", "17", "-proc:none",
                    *exports, "-cp", cp, "-d", str(out), *map(str, sources)], check=True)
# Each invocation has an isolated destination and is traced, never served from
# a compiled class cache. Two workers avoid overloading the standard runner.
with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
    list(pool.map(compile_group, enumerate(groups)))
print(f"PASS: traced {len(groups)} private build/QA tool compilation groups")
