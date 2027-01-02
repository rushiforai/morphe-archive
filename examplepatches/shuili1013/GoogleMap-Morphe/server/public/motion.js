/* What is new fades in, what is gone fades out, and nothing else moves. What carries data-k is known again by it when a page is written anew. */
export const calm = matchMedia("(prefers-reduced-motion: reduce)");
const IN = 200, OUT = 120;

const places = root => new Map([...root.querySelectorAll("[data-k]")].map(e => [e.dataset.k, { e, r: e.getBoundingClientRect(), up: e.parentElement.closest("[data-k]")?.dataset.k }]));

/** Lets [write] change what is in [root]. */
export function fade(root, write) {
  if (calm.matches) return write();
  const old = places(root);
  write();
  const now = places(root);
  // What came or went with its parent fades with it.
  for (const [k, { e, up }] of now) if (!old.has(k) && (up === undefined || old.has(up))) e.animate({ opacity: [0, 1] }, { duration: IN, easing: "ease-out" });
  for (const [k, { e, r, up }] of old) if (!now.has(k) && (up === undefined || now.has(up)) && r.width) leave(root, e, r);
}

/** What is gone stays where it was for as long as it takes to fade. */
function leave(root, e, r) {
  // Not to be found, pressed or counted as an answer any more.
  for (const i of [e, ...e.querySelectorAll("[data-k], [name], [id]")]) { i.removeAttribute("data-k"); i.removeAttribute("name"); i.removeAttribute("id"); }
  e.inert = true; e.setAttribute("aria-hidden", "true");
  Object.assign(e.style, { position: "fixed", left: `${r.left}px`, top: `${r.top}px`, width: `${r.width}px`, height: `${r.height}px`, margin: 0, pointerEvents: "none", zIndex: 1 });
  root.append(e);
  for (const a of e.getAnimations({ subtree: true })) try { a.finish(); } catch { /* one without an end */ }
  e.animate({ opacity: [1, 0] }, { duration: OUT, fill: "forwards" }).finished.then(() => e.remove(), () => e.remove());
}

/** All words fade out, [write] puts others there, and they fade in. A map between them stays. */
export async function reword(root, button, write) {
  if (calm.matches) return write();
  const words = () => [button, ...root.querySelectorAll("h1, h2, h3, p, .chips, .link, .tick, .main, textarea")].filter(e => !e.closest("[inert]") && !e.parentElement.closest("p"));
  const gone = words().map(e => e.animate({ opacity: 0 }, { duration: OUT, fill: "forwards" }));
  await new Promise(done => setTimeout(done, OUT));
  write();
  for (const a of gone) a.cancel();
  for (const e of words()) e.animate([{ opacity: 0 }, {}], { duration: IN, easing: "ease-out" });
}
