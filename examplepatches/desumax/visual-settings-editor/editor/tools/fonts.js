// The checks draw the editor in Roboto, the phone's font, on every machine (regress, animcheck). Google
// Fonts is not fetched: the font files come from the pinned @fontsource/roboto package when it is
// installed (GitHub Actions installs it), else the request fails and the browser's own sans-serif is used.
// Before Nov 30 every machine used its own fallback (Inter here, DejaVu Sans on GitHub's runners), so
// width checks passed on one and failed on the other; the App view did until Dec 8.
const fs = require("fs"), path = require("path");
let dir = null;
try { dir = path.join(path.dirname(require.resolve("@fontsource/roboto/package.json")), "files"); } catch (e) { dir = null; }
const WEIGHTS = [400, 500, 600, 700];
const file = w => path.join(dir, `roboto-latin-${w === 600 ? 500 : w}-normal.woff2`); /* the package has no 600: Chrome's Roboto 600 looks like 500 */
const css = WEIGHTS.map(w => `@font-face{font-family:"Roboto";font-style:normal;font-weight:${w};font-display:block;src:url(https://fonts.gstatic.com/roboto-${w}.woff2) format("woff2");}`).join("\n");
async function routeFonts(page) {
  // The in-app page has no Google Fonts link (app/build_app_web.py drops it: the phone has Roboto), so the
  // same faces are declared in every page and frame too; without them the App view fell back to each
  // machine's own sans-serif (DejaVu Sans on GitHub's runners), and its rows came out wider than on the phone.
  if (dir) await page.addInitScript(faces => {
    const add = () => { const s = document.createElement("style"); s.textContent = faces; document.head.appendChild(s); };
    if (document.head) add(); else document.addEventListener("DOMContentLoaded", add, { once: true });
  }, css);
  await page.route(/fonts\.(googleapis|gstatic)\.com/, r => {
    const u = r.request().url();
    if (!dir) return r.abort();
    if (/fonts\.googleapis\.com/.test(u)) return r.fulfill({ status: 200, contentType: "text/css", body: /family=Roboto[:&]/.test(u) ? css : "" });
    const m = /roboto-(\d+)\.woff2/.exec(u);
    return m ? r.fulfill({ status: 200, contentType: "font/woff2", body: fs.readFileSync(file(+m[1])) }) : r.abort();
  });
}
// Text is drawn with grey edges, as on the phone (Android never uses coloured LCD edges). GitHub's runners drew
// LCD text, so text that came off its own layer at the end of a glide changed its edges in one frame and
// toggle-glides-land-without-a-jump failed there only.
const PHONE_TEXT = ["--disable-lcd-text"];
module.exports = { routeFonts, robotoFound: () => !!dir, PHONE_TEXT };
