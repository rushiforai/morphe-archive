"""Compile the distinct cumulative build/QA Java tools under CodeQL's tracer.

MPP production and all runtime checks stay in the canonical private build.
Use javac for extraction, not previous compiled classes or MPP bytes.
"""
from collections import Counter
import concurrent.futures
import importlib.util
import json
import os
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[2]
REV = ROOT / "porting/revisions"


def source_groups(rev):
    groups = [[rev / "v2.6.3-dev.9/OverlayDex9.java"]]
    for name in ("DexParity.java", "JvmRegistryAudit.java", "JvmRegistryAudit14.java",
                 "Registry308.java", "Registry309.java", "RegistryEditor.java", "PlaybackRegisterGate.java"):
        groups.extend([[p] for p in sorted(rev.glob(f"v2.6.4-dev.*/**/{name}"))])
    groups.append([rev / "v2.6.4-dev.18/qa" / name for name in ("CacheReg.java", "Callers.java")])
    return groups


def compilation_batches(groups):
    # Do not deduplicate by content: even identical tools from separate source
    # paths must be visible to CodeQL. These tools declare their own named class
    # and share the same compiler flags/classpath. Keep same-name revisions in
    # distinct javac invocations and keep jointly compiled sources together.
    frequencies = Counter(p.name for group in groups for p in group)
    batches = [[] for _ in range(max(frequencies.values(), default=0))]
    occupied = [set() for _ in batches]
    for group in groups:
        names = {p.name for p in group}
        if len(names) != len(group):
            raise ValueError("conflicting tool names in original compilation group")
        available = (i for i, used in enumerate(occupied) if used.isdisjoint(names))
        i = min(available, key=lambda j: len(batches[j]), default=len(batches))
        if i == len(batches):
            batches.append([])
            occupied.append(set())
        batches[i].extend(group)
        occupied[i].update(names)
    return batches


def main(cache):
    spec = importlib.util.spec_from_file_location("locked_inputs", REV / "v2.6.4-dev.3/reproduce.py")
    locked = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(locked)
    pins = json.loads((REV / "v2.6.3-dev.4/inputs.json").read_text())
    pins = {name: pin for name, pin in pins.items() if name.startswith("new/")}
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(locked.fetch, [(cache / name, pin) for name, pin in pins.items()]))
    cp = os.pathsep.join(str(cache / name) for name in sorted(pins))
    javac = Path(os.environ["JAVA_HOME_21_X64"]) / "bin/javac"
    exports = [f"--add-exports=java.base/jdk.internal.org.objectweb.asm{suffix}=ALL-UNNAMED"
               for suffix in ("", ".tree")]
    groups = source_groups(REV)
    batches = compilation_batches(groups)

    def compile_batch(item):
        i, sources = item
        out = cache / "trace-classes" / str(i)
        out.mkdir(parents=True, exist_ok=True)
        subprocess.run([str(javac), "-source", "17", "-target", "17", "-proc:none",
                        *exports, "-cp", cp, "-d", str(out), *map(str, sources)], check=True)

    # All sources are still compiled under the tracer on every run. No output
    # directory is on another batch's classpath. Bound CPU use on hosted runners.
    with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
        list(pool.map(compile_batch, enumerate(batches)))
    print(f"PASS: traced {sum(map(len, groups))} private build/QA sources in {len(batches)} javac batches")


if __name__ == "__main__":
    main(Path(sys.argv[1]).resolve())
