// The checks draw the editor in Roboto, the phone's font, on every machine (regress, animcheck). Google
// Fonts is not fetched: the font files come from the pinned @fontsource/roboto package when it is
// installed (GitHub Actions installs it), else the request fails and the browser's own sans-serif is used.
// Before Nov 30 every machine used its own fallback (Inter here, DejaVu Sans on GitHub's runners), so
// width checks passed on one and failed on the other.
const fs = require("fs"), path = require("path");
let dir = null;
try { dir = path.join(path.dirname(require.resolve("@fontsource/roboto/package.json")), "files"); } catch (e) { dir = null; }
const WEIGHTS = [400, 500, 600, 700];
const file = w => path.join(dir, `roboto-latin-${w === 600 ? 500 : w}-normal.woff2`); /* the package has no 600: Chrome's Roboto 600 looks like 500 */
const css = WEIGHTS.map(w => `@font-face{font-family:"Roboto";font-style:normal;font-weight:${w};font-display:block;src:url(https://fonts.gstatic.com/roboto-${w}.woff2) format("woff2");}`).join("\n");
async function routeFonts(page) {
  await page.route(/fonts\.(googleapis|gstatic)\.com/, r => {
    const u = r.request().url();
    if (!dir) return r.abort();
    if (/fonts\.googleapis\.com/.test(u)) return r.fulfill({ status: 200, contentType: "text/css", body: /family=Roboto[:&]/.test(u) ? css : "" });
    const m = /roboto-(\d+)\.woff2/.exec(u);
    return m ? r.fulfill({ status: 200, contentType: "font/woff2", body: fs.readFileSync(file(+m[1])) }) : r.abort();
  });
}
module.exports = { routeFonts, robotoFound: () => !!dir };
