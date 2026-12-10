"use strict";
// What the node tools share: their command-line options, the served site (web/ plus the App view build,
// as the preview is published) and its small file server.
const { python } = require("./python.js");
const http = require("http"), fs = require("fs"), path = require("path"), os = require("os"), cp = require("child_process");

const VE = path.resolve(__dirname, "..");
// --name value, or true for a bare --name, or d when it is not given
const arg = (n, d) => { const i = process.argv.indexOf("--" + n); return i < 0 ? d : (process.argv[i + 1] && !process.argv[i + 1].startsWith("--") ? process.argv[i + 1] : true); };

function buildSite(prefix = "regress-") {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), prefix));
  fs.cpSync(path.join(VE, "web"), dir, { recursive: true });
  const av = dir + ".av";
  cp.execFileSync(...python([path.join(VE, "app", "build_app_view.py"), av]), { stdio: "ignore" });
  fs.copyFileSync(path.join(av, "appview.html"), path.join(dir, "appview.html"));
  fs.cpSync(path.join(av, "app"), path.join(dir, "app"), { recursive: true });
  return dir;
}
const types = { ".html": "text/html", ".js": "text/javascript", ".json": "application/json", ".css": "text/css", ".png": "image/png", ".svg": "image/svg+xml" };
function serve(dir) {
  return new Promise(res => {
    const srv = http.createServer((q, r) => {
      const u = decodeURIComponent(q.url.split("?")[0]), f = path.join(dir, u === "/" ? "index.html" : u);
      fs.readFile(f, (e, d) => { if (e) { r.writeHead(404); r.end(); return; } r.writeHead(200, { "Content-Type": (types[path.extname(f)] || "application/octet-stream") + "; charset=utf-8" }); r.end(d); });
    });
    srv.listen(0, () => res(srv));
  });
}

// ---- the virtual-clock page driver shared by animcheck, equiv/capture and glassperf ---------------------
const CHROME_FLAGS = ["--enable-begin-frame-control", "--run-all-compositor-stages-before-draw", "--disable-threaded-animation", "--disable-threaded-scrolling", "--disable-checker-imaging", "--disable-new-content-rendering-timeout", "--disable-image-animation-resync"];
const hr = () => Number(process.hrtime.bigint() / 1000000n);
// The page's errors: page errors and console errors (a failed resource load is not one). Returns the live array.
function captureErrors(page) {
  const errors = []; page.on("pageerror", e => errors.push(e.message)); page.on("console", m => { if (m.type() === "error" && !/Failed to load resource|net::ERR/.test(m.text())) errors.push(m.text()); });
  return errors;
}
// frame()/grant()/step() on the virtual clock of a CDP session. `ticks` is the frame time to start from (each tool
// has its own: animcheck follows the real clock while the page loads and moves clk.ticks itself, the others start
// an hour ahead of hr()); it lives on the returned object as `clk.ticks`. `stall` is how long a granted budget may
// take in real time before the run gives up (animcheck and capture 20 s, glassperf 30 s). `clk.pause()` sends
// the "pause" policy: each tool calls it at its own point of the start-up, as before.
function vclock(cdp, { ticks, stall = 20000 }) {
  const clk = { ticks };
  clk.frame = (interval, shot) => cdp.send("HeadlessExperimental.beginFrame", { frameTimeTicks: clk.ticks, interval, noDisplayUpdates: !shot, ...(shot ? { screenshot: { format: "png" } } : {}) });
  clk.pause = () => cdp.send("Emulation.setVirtualTimePolicy", { policy: "pause" });
  clk.grant = ms => new Promise((res, rej) => {
    const to = setTimeout(() => rej(new Error("virtual time stalled")), stall);
    cdp.once("Emulation.virtualTimeBudgetExpired", () => { clearTimeout(to); res(); });
    cdp.send("Emulation.setVirtualTimePolicy", { policy: "pauseIfNetworkFetchesPending", budget: ms }).catch(rej);
  });
  // one step of `ms`; with shot, returns the frame as a PNG buffer
  clk.step = async (ms, shot) => { await clk.grant(ms); clk.ticks += ms; const r = await clk.frame(ms, shot); return shot && r.screenshotData ? Buffer.from(r.screenshotData, "base64") : null; };
  return clk;
}

module.exports = { CHROME_FLAGS, hr, captureErrors, vclock, VE, arg, buildSite, types, serve };
