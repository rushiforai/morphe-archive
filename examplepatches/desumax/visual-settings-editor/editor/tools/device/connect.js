"use strict";
// Finds the editor open on a device and talks to its page over DevTools: ev(code) runs code in it, send(method, params) is
// DevTools' own, on[event] hears it. The WebView has to be open to DevTools (an emulator always, a phone in a debug run).
const cp = require("child_process");
const sleep = ms => new Promise(r => setTimeout(r, ms));
module.exports = async serial => {
  const adb = (...a) => cp.execFileSync("adb", ["-s", serial, ...a], { maxBuffer: 1 << 28 }).toString();
  for (const s of new Set([...adb("shell", "cat /proc/net/unix").matchAll(/@(webview_devtools_remote_\d+)/g)].map(m => m[1]))) {
    const port = adb("forward", "tcp:0", "localabstract:" + s).trim();
    const list = await fetch(`http://127.0.0.1:${port}/json`, { signal: AbortSignal.timeout(2000) }).then(r => r.json()).catch(() => []);
    for (const t of list.filter(t => t.type === "page")) {
      const ws = new WebSocket(t.webSocketDebuggerUrl); await new Promise((y, n) => { ws.onopen = y; ws.onerror = n; });
      let id = 0; const waits = new Map(), on = {};
      ws.onmessage = e => { const m = JSON.parse(e.data); if (m.method) on[m.method]?.(m.params); else { waits.get(m.id)?.(m); waits.delete(m.id); } };
      const send = (method, params = {}) => new Promise(y => { const n = ++id; waits.set(n, y); ws.send(JSON.stringify({ id: n, method, params })); });
      const ev = async code => { const m = await Promise.race([send("Runtime.evaluate", { expression: code, returnByValue: true, awaitPromise: true }), sleep(6000)]); if (!m) throw new Error("no answer to: " + code.slice(0, 80)); // (a page that is just being replaced never answers)
      if (m.result?.exceptionDetails) throw new Error(m.result.exceptionDetails.exception?.description); return m.result?.result?.value; };
      if (await ev("typeof quickSection") === "function") return { ev, send, on, close: () => { ws.close(); adb("forward", "--remove", "tcp:" + port); } };
      ws.close();
    }
    adb("forward", "--remove", "tcp:" + port);
  }
  throw new Error("the editor is not open on " + serial);
};
