/* Cloudflare Turnstile. It is asked when a report is sent, and shows itself only to those it is not sure about. */
const HERE = ["localhost", "127.0.0.1"].includes(location.hostname);
// The first is Cloudflare's own for tests, which lets everybody through.
const KEY = HERE ? "1x00000000000000000000AA" : "0x4AAAAAAHJMVO3Wt4ONElZP";
let script = null;

const ready = () => script ??= new Promise((done, failed) => {
  const e = document.createElement("script");
  e.src = "https://challenges.cloudflare.com/turnstile/v0/api.js?render=explicit";
  e.onload = done; e.onerror = () => { script = null; e.remove(); failed(new Error("blocked")); };
  document.head.append(e);
});

/** A token that is good for one report, or null. [shown] is told when there is something to press, and when no more. */
export async function human(place, language, shown = () => {}) {
  try { await ready(); } catch { return null; }
  place.replaceChildren(document.createElement("div"));
  return new Promise(done => {
    let widget = null, failures = 0, waiting = setTimeout(() => end(null), 30_000);
    const end = token => { clearTimeout(waiting); shown(false); done(token); if (widget !== null) setTimeout(() => window.turnstile.remove(widget)); };
    widget = window.turnstile.render(place.firstChild, {
      sitekey: KEY, action: "report", language, appearance: "interaction-only", theme: "auto",
      callback: end, "timeout-callback": () => end(null),
      "error-callback": () => { if (++failures > 1) end(null); return true; },
      // A person may take a while.
      "before-interactive-callback": () => { clearTimeout(waiting); waiting = setTimeout(() => end(null), 180_000); shown(true); },
    });
  });
}
