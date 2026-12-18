#!/usr/bin/env python3
"""Compact a copy of bootstrap.js that exposes top-level names as globalThis.__venusDbg() (for scripts/hbc/probe.sh).

The hook goes at the top of activatePlugins, which runs as soon as any hooked Metro module loads, because the
compactor rebuilds the runtime's footer and moves the rest into a lazily evaluated core. Only a copy is changed, so a
probe build can never be packaged. Needs the tools from ./gradlew devTools.
"""
import pathlib, subprocess, sys
ROOT = pathlib.Path(__file__).resolve().parents[2]
TOOLS = ROOT / "work/tools"
names = [n for n in sys.argv[1].split(",") if n]
out = pathlib.Path(sys.argv[2])
orig = (ROOT / "patches/src/main/resources/venus/bootstrap.js").read_text(encoding="utf-8")
hook = "    function activatePlugins(id, exports) {\n"
assert orig.count(hook) == 1, "activatePlugins moved; update probe_runtime.py"
body = ",".join('%s:typeof %s!=="undefined"?%s:null' % (n, n, n) for n in names)
source = out.with_name(out.stem + ".source.js")
source.write_text(orig.replace(hook, hook + "        if (!global.__venusDbg) global.__venusDbg = () => ({%s});\n" % body),
                  encoding="utf-8")
with out.open("wb") as compact:
    subprocess.run(["node", ROOT / "scripts/compact_runtime.cjs", TOOLS / "terser.js", TOOLS / "acorn.js", source],
                   stdout=compact, check=True)
