"use strict";
// Puts a built page folder (app/build_app_web.py) into the editor that is open on a device, over DevTools. The app answers
// every request of its editor itself (WebEditorDialog.serve), so DevTools' own request interception never sees one: a page
// "replaced" that way was the installed page again. Here an empty document of the app's own address is opened and the page
// written into it, its modules as blobs under an import map.
// send(method, params) and ev(code) talk to the page.
const fs = require("fs"), path = require("path");
module.exports = async (send, ev, dir) => {
  const mods = {}, walk = d => fs.readdirSync(path.join(dir, d), { withFileTypes: true }).forEach(e => {
    const f = d + "/" + e.name; if (e.isDirectory()) return walk(f); if (!f.endsWith(".js")) return;
    mods["m/" + f] = fs.readFileSync(path.join(dir, f), "utf8").replace(/((?:from|import)\s*\(?\s*")(\.{1,2}\/[^"]+)"/g, (_, a, to) => `${a}m/${path.posix.join(path.posix.dirname(f), to)}"`);
  });
  walk("js");
  const html = fs.readFileSync(path.join(dir, "index.html"), "utf8").replace(/<link rel="modulepreload"[^>]*>/g, "")
    .replace('<link rel="stylesheet" href="app.css">', () => `<style>${fs.readFileSync(path.join(dir, "app.css"), "utf8")}</style>`)
    .replace(/<script type="module" src="([^"]+)"><\/script>/g, (_, s) => `<script type="module">import "m/${s}";</script>`);
  await send("Page.navigate", { url: "https://visual-editor.morphe.local/catalogue.json" }); await new Promise(r => setTimeout(r, 700));
  await ev(`(() => { const mods = ${JSON.stringify(mods)}, imports = {}; for (const k in mods) imports[k] = URL.createObjectURL(new Blob([mods[k]], { type: "text/javascript" }));
    window.__page = ${JSON.stringify(path.basename(dir))}; document.open(); document.write(${JSON.stringify(html)}.replace("<script", () => '<script type="importmap">' + JSON.stringify({ imports }) + "<" + "/script><script")); document.close(); })()`);
};
