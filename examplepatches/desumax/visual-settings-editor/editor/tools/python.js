// The Python 3 the tools run app/build_app_view.py and the other helpers with. On Windows "python3" can be the
// Microsoft Store stub, which prints nothing and fails (Max's PC, Dec 1). The first command that really runs
// Python 3 is used: "python" first there, then "py -3" (the version flag makes the launcher ignore the scripts'
// "#!/usr/bin/env python3" line, which would find the stub again).
//   cp.execFileSync(...python([script, arg]), opts)
"use strict";
const cp = require("child_process");
let found = null;
function python(args = []) {
  if (!found) {
    const tries = process.platform === "win32" ? [["python"], ["py", "-3"], ["python3"]] : [["python3"], ["python"]];
    for (const [c, ...pre] of tries) {
      const r = cp.spawnSync(c, [...pre, "-c", "import sys; print(sys.version_info[0])"], { encoding: "utf8" });
      if (!r.error && r.status === 0 && r.stdout.trim() === "3") { found = [c, pre]; break; }
    }
    if (!found) throw new Error("no Python 3 found (tried " + tries.map(t => t.join(" ")).join(", ") + ")");
  }
  return [found[0], [...found[1], ...args]];
}
module.exports = { python };
