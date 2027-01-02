import { allowed } from "./access.ts";
import { type Gate, household } from "./gate.ts";
import { human } from "./human.ts";
import { applied, decide, digest, due, open as suggestions, undo, type Mind } from "./digest.ts";
import { COUNTS, taps } from "./taps.ts";
import { MAX_PHOTO, MOST_PHOTOS, plain, toBytes, toText } from "./photo.ts";
import { check, contact, MAX_BODY, today, whole, Wrong, type Report } from "./check.ts";

export { Gate } from "./gate.ts";

interface Env {
  DB: D1Database;
  ASSETS: Fetcher;
  /** Exact, for sending. */
  GATE: DurableObjectNamespace<Gate>;
  /** Only about right, but free: for sending, and for everything else. */
  LIMIT: RateLimit;
  LOOK: RateLimit;
  /** Kept at Cloudflare: npx wrangler secret put TURNSTILE_SECRET. Without it nothing can be sent. */
  TURNSTILE_SECRET?: string;
  /** Only to put into words what was counted. Not there on this computer. */
  AI?: Mind;
  ACCESS_TEAM: string;
  ACCESS_AUD: string;
  /** Only in .dev.vars, which is never deployed. */
  LOCAL_ADMIN?: string;
}

/** So many may wait before nobody can add more. Nobody could look through more anyway. */
const MOST_WAITING = 3000;
/** So many photos fit into the database. */
const MOST_KEPT = 500;
/** So many answers from Google Maps are kept. They are gone after 60 days. */
const MOST_TAPS = 20_000;
/** Days after the decision that photos and addresses are kept, as the privacy page says. */
const KEEP = 30;
const HERE = ["localhost", "127.0.0.1"];
/** Where the form is on the website, whose other pages are not from here. */
const FORM = "/report";

const say = (body: unknown, status = 200) => Response.json(body, { status, headers: { "Cache-Control": "no-store", "X-Content-Type-Options": "nosniff" } });
const no = (status: number, error: string, message: string) => say({ error, message }, status);

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);
    // Without it a phone gives no position, and what is sent could be read on the way.
    if (url.protocol === "http:" && !HERE.includes(url.hostname)) return Response.redirect(`https://${url.host}${url.pathname}${url.search}`, 308);
    if (url.pathname === FORM) return Response.redirect(`${url.origin}${FORM}/${url.search}`, 308);
    const inside = url.pathname.startsWith(`${FORM}/`);
    if (inside) url.pathname = url.pathname.slice(FORM.length);
    try {
      if (!inside && (url.pathname === "/admin" || url.pathname.startsWith("/admin/"))) return await admin(request, env, url);
      if (url.pathname.startsWith("/v1/")) return await open(request, env, url);
      // The review page is only at its own address, where one has to sign in.
      if (/^\/+admin/i.test(decodeURIComponent(url.pathname))) return no(404, "address", "沒有這個網址");
      const page = await env.ASSETS.fetch(new Request(url, request)), to = page.headers.get("Location");
      if (!inside || !to?.startsWith("/")) return page;
      const answer = new Response(page.body, page);
      answer.headers.set("Location", FORM + to);
      return answer;
    } catch (e) {
      if (e instanceof Wrong) return no(400, e.code, e.message);
      console.error(e);
      return no(500, "server", "伺服器出了問題，請稍後再試");
    }
  },
  /** Every night. */
  async scheduled(_: ScheduledController, env: Env): Promise<void> {
    const old = "SELECT id FROM reports WHERE status <> 'pending' AND (SELECT max(at) FROM reviews WHERE report = reports.id) < ?", before = new Date(Date.now() - KEEP * 86400_000).toISOString();
    await env.DB.batch([
      env.DB.prepare(`DELETE FROM photos WHERE report IN (${old})`).bind(before),
      env.DB.prepare(`UPDATE reports SET contact = NULL WHERE contact IS NOT NULL AND id IN (${old})`).bind(before),
    ]);
    // The privacy page promises it, so not only in the nights when there is a digest.
    await env.DB.prepare("DELETE FROM taps WHERE day <= ?").bind(today(Date.now() - COUNTS * 86400_000)).run();
    if (await due(env.DB)) await digest(env.DB, env.AI);
  },
} satisfies ExportedHandler<Env>;

async function read(request: Request): Promise<unknown> {
  if (!request.headers.get("Content-Type")?.startsWith("application/json")) throw new Wrong("form", "要用 JSON 送出");
  if (Number(request.headers.get("Content-Length") ?? 0) > MAX_BODY) throw new Wrong("size", "內容太長");
  const text = await request.text();
  if (text.length > MAX_BODY) throw new Wrong("size", "內容太長");
  try { return JSON.parse(text); } catch { throw new Wrong("form", "內容不是 JSON"); }
}

/** A report as JSON, or a form with the same JSON as "report" and up to three times "photo". */
async function parts(request: Request): Promise<[unknown, Uint8Array[]]> {
  if (!request.headers.get("Content-Type")?.startsWith("multipart/form-data")) return [await read(request), []];
  // Without a length nobody knows how much is coming.
  if (!(Number(request.headers.get("Content-Length") ?? Infinity) <= MOST_PHOTOS * MAX_PHOTO + 20_000)) throw new Wrong("size", "照片太大");
  let form: FormData;
  try { form = await request.formData(); } catch { throw new Wrong("form", "內容格式不對"); }
  const text = form.get("report"), files = form.getAll("photo") as unknown[];
  if (typeof text !== "string" || text.length > MAX_BODY) throw new Wrong("form", "內容格式不對");
  if (files.length > MOST_PHOTOS) throw new Wrong("photo", `照片最多 ${MOST_PHOTOS} 張`);
  const photos = await Promise.all(files.map(async f => {
    if (!(f instanceof File) || f.size > MAX_PHOTO) throw new Wrong("photo", "照片太大");
    return plain(new Uint8Array(await f.arrayBuffer())) ?? (() => { throw new Wrong("photo", "照片要是 JPEG"); })();
  }));
  try { return [JSON.parse(text), photos]; } catch { throw new Wrong("form", "內容不是 JSON"); }
}

/** For everybody. The id of a report is a secret of the phone that made it: who knows it may look at it and take it back. */
async function open(request: Request, env: Env, url: URL): Promise<Response> {
  const [, , what, id, more] = url.pathname.split("/");
  if (more !== undefined) return no(404, "address", "沒有這個網址");
  const address = request.headers.get("CF-Connecting-IP");
  if (!(await (request.method === "POST" ? env.LIMIT : env.LOOK).limit({ key: address ?? "unknown" })).success)
    return no(429, "often", "送得太頻繁，請過一分鐘再試");

  if (what === "points" && id && request.method === "GET") {
    const point = await env.DB.prepare("SELECT json FROM points WHERE id = ?").bind(id).first<{ json: string }>();
    return point ? say(JSON.parse(point.json)) : no(404, "point", "沒有這個執法點");
  }
  // No bot check, as there is nowhere to show one inside of Google Maps. So nothing follows from them until the reviewer says so.
  if (what === "taps" && !id && request.method === "POST") {
    const all = taps(await read(request));
    if (!(await env.GATE.get(env.GATE.idFromName(household(address))).take())) return no(429, "often", "送得太頻繁，請過一分鐘再試");
    if ((await env.DB.prepare("SELECT count(*) AS n FROM taps").first<{ n: number }>())!.n >= MOST_TAPS) return no(503, "full", "資料太多，請過幾天再試");
    // Those about a point that is not there any more are left out.
    const done = await env.DB.prepare(`INSERT INTO taps (id, answer, point, lat, lng, heading, kind, day, app)
      SELECT value ->> 'id', value ->> 'answer', value ->> 'point', value ->> 'lat', value ->> 'lng', value ->> 'heading', value ->> 'kind', value ->> 'day', value ->> 'app' FROM json_each(?)
      WHERE value ->> 'point' IS NULL OR value ->> 'point' IN (SELECT id FROM points) ON CONFLICT DO NOTHING`).bind(JSON.stringify(all)).run();
    return say({ kept: done.meta.changes }, 201);
  }
  if (what !== "reports") return no(404, "address", "沒有這個網址");

  if (!id && request.method === "POST") {
    const [said, photos] = await parts(request), report = check(said), mail = contact((said as { contact?: unknown }).contact);
    const there = await env.DB.prepare("SELECT status FROM reports WHERE id = ?").bind(report.id).first<{ status: string }>();
    // Sent again because the answer got lost.
    if (there) return say({ id: report.id, status: there.status });
    if (report.point && !(await env.DB.prepare("SELECT 1 FROM points WHERE id = ?").bind(report.point).first())) return no(400, "point", "沒有這個執法點");
    const waiting = await env.DB.prepare("SELECT count(*) AS n FROM reports WHERE status = 'pending'").first<{ n: number }>();
    if (waiting!.n >= MOST_WAITING) return no(503, "full", "待審的回報太多，請過幾天再試");
    if (photos.length && (await env.DB.prepare("SELECT count(*) AS n FROM photos").first<{ n: number }>())!.n + photos.length > MOST_KEPT) return no(503, "photos", "照片暫時收不下，請拿掉照片再送出");
    if (!(await env.GATE.get(env.GATE.idFromName(household(address))).take())) return no(429, "often", "送得太頻繁，請過一分鐘再試");
    // Last, as a token is good only once.
    const person = await human((said as { token?: unknown }).token, env.TURNSTILE_SECRET, address);
    if (person === "no") return no(403, "robot", "沒有通過機器人檢查，請再送出一次");
    if (person === "unsure") return no(503, "check", "機器人檢查暫時不能用，請稍後再試");
    await env.DB.batch([
      env.DB.prepare("INSERT INTO reports (id, point, type, received, body, contact) VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT DO NOTHING").bind(report.id, report.point, report.type, today(), JSON.stringify(report), mail),
      ...photos.map((p, n) => env.DB.prepare("INSERT INTO photos (report, n, jpeg) VALUES (?, ?, ?) ON CONFLICT DO NOTHING").bind(report.id, n, toText(p))),
    ]);
    return say({ id: report.id, status: "pending" }, 201);
  }
  if (id && request.method === "GET") {
    const row = await env.DB.prepare("SELECT status, (SELECT reason FROM reviews WHERE report = reports.id ORDER BY n DESC LIMIT 1) AS reason FROM reports WHERE id = ?")
      .bind(id).first<{ status: string; reason: string | null }>();
    return row ? say({ id, ...row }) : no(404, "report", "沒有這筆回報");
  }
  if (id && request.method === "DELETE") {
    const done = await env.DB.batch([
      env.DB.prepare("DELETE FROM photos WHERE report IN (SELECT id FROM reports WHERE id = ? AND status IN ('pending', 'rejected'))").bind(id),
      env.DB.prepare("DELETE FROM reviews WHERE report IN (SELECT id FROM reports WHERE id = ? AND status IN ('pending', 'rejected'))").bind(id),
      env.DB.prepare("DELETE FROM reports WHERE id = ? AND status IN ('pending', 'rejected')").bind(id),
    ]);
    return done[2].meta.changes ? say({ id, status: "deleted" }) : no(409, "report", "沒有這筆回報，或已經核准");
  }
  return no(405, "method", "不能這樣用");
}

type Row = { id: string; point: string | null; status: string; received: string; body: string; contact: string | null };

async function admin(request: Request, env: Env, url: URL): Promise<Response> {
  const here = env.LOCAL_ADMIN === "yes" && HERE.includes(url.hostname);
  if (!here && !(await allowed(request, env.ACCESS_TEAM, env.ACCESS_AUD))) return no(403, "access", "沒有權限");
  if (!url.pathname.startsWith("/admin/api/")) {
    const page = await env.ASSETS.fetch(request), answer = new Response(page.body, page);
    answer.headers.set("Content-Security-Policy", "default-src 'self'; img-src 'self' data: https://tile.openstreetmap.org; style-src 'self' 'unsafe-inline'; frame-src https://www.google.com https://maps.google.com; frame-ancestors 'none'; base-uri 'none'; form-action 'none'");
    answer.headers.set("Cache-Control", "no-store");
    return answer;
  }
  const [, , , what, id, action, more] = url.pathname.split("/");

  if (what === "taps") {
    if (request.method === "GET" && !id) return say(await suggestions(env.DB));
    if (request.method !== "POST") return no(405, "method", "不能這樣用");
    if (request.headers.get("Origin") !== url.origin) return no(403, "origin", "只能從審核頁操作");
    const said = await read(request) as { digest?: unknown; apply?: unknown; drop?: unknown; undo?: unknown };
    if (id === "decide") return await decide(env.DB, said) ? say({}) : no(409, "digest", "清單已經重新整理過，請再看一次");
    if (id === "undo") { await undo(env.DB, said.undo); return say({}); }
    if (id === "digest") { await digest(env.DB, env.AI); return say({}); }
    return no(404, "address", "沒有這個網址");
  }
  if (request.method === "GET" && what === "reports" && !id) {
    const status = url.searchParams.get("status") ?? "pending";
    const { results } = await env.DB.prepare("SELECT reports.*, points.json AS now, (SELECT count(*) FROM photos WHERE report = reports.id) AS photos FROM reports LEFT JOIN points ON points.id = reports.point WHERE status = ? ORDER BY received, reports.rowid LIMIT 200").bind(status).all<Row & { now: string | null; photos: number }>();
    const counts = await env.DB.prepare("SELECT status, count(*) AS n FROM reports GROUP BY status UNION ALL SELECT 'taps', count(*) FROM suggestions WHERE status = 'open'").all<{ status: string; n: number }>();
    return say({ reports: results.map(r => ({ ...JSON.parse(r.body), status: r.status, received: r.received, contact: r.contact, photos: r.photos, now: r.now && JSON.parse(r.now) })), counts: Object.fromEntries(counts.results.map(c => [c.status, c.n])) });
  }
  if (request.method === "GET" && what === "reports" && id && !action) {
    const row = await env.DB.prepare("SELECT * FROM reports WHERE id = ?").bind(id).first<Row>();
    if (!row) return no(404, "report", "沒有這筆回報");
    const report: Report = JSON.parse(row.body);
    const point = row.point ? await env.DB.prepare("SELECT json FROM points WHERE id = ?").bind(row.point).first<{ json: string }>() : null;
    const now = point && JSON.parse(point.json), lat = report.lat ?? now?.lat, lng = report.lng ?? now?.lng;
    const near = lat == null ? [] : (await env.DB.prepare("SELECT json FROM points WHERE lat BETWEEN ? AND ? AND lng BETWEEN ? AND ?")
      .bind(lat - 0.002, lat + 0.002, lng - 0.0022, lng + 0.0022).all<{ json: string }>()).results.map(p => JSON.parse(p.json)).filter(p => p.id !== row.point);
    const same = row.point ? (await env.DB.prepare("SELECT body, status, received FROM reports WHERE point = ? AND id <> ? ORDER BY received DESC LIMIT 20").bind(row.point, id).all<Row>()).results : [];
    const reviews = (await env.DB.prepare("SELECT action, changed, reason, at FROM reviews WHERE report = ? ORDER BY n").bind(id).all<{ action: string; changed: string | null; reason: string | null; at: string }>()).results;
    return say({
      report, status: row.status, received: row.received, point: now, near, reviews: reviews.map(v => ({ ...v, changed: v.changed && JSON.parse(v.changed) })),
      same: same.map(s => ({ ...JSON.parse(s.body), status: s.status, received: s.received })),
    });
  }
  if (request.method === "GET" && what === "reports" && action === "photos") {
    const photo = await env.DB.prepare("SELECT jpeg FROM photos WHERE report = ? AND n = ?").bind(id, Number(more)).first<{ jpeg: string }>();
    return photo ? new Response(toBytes(photo.jpeg), { headers: { "Content-Type": "image/jpeg", "Cache-Control": "private, max-age=3600", "X-Content-Type-Options": "nosniff", "Content-Security-Policy": "default-src 'none'" } }) : no(404, "photo", "沒有這張照片");
  }
  // Where "whole" is given, that is the point; otherwise only what the report says changes.
  if (request.method === "GET" && what === "export") {
    const { results } = await env.DB.prepare(
      "SELECT body, received, (SELECT changed FROM reviews WHERE report = reports.id AND action = 'approve' ORDER BY n DESC LIMIT 1) AS changed FROM reports WHERE status = 'approved' ORDER BY received, id",
    ).all<{ body: string; received: string; changed: string | null }>();
    return say({ reports: results.map(r => ({ ...JSON.parse(r.body), received: r.received, whole: r.changed && JSON.parse(r.changed) })), taps: await applied(env.DB) });
  }
  if (request.method === "POST" && what === "reports" && id && action) {
    // Another site must not be able to press the buttons of somebody who is signed in.
    if (request.headers.get("Origin") !== url.origin) return no(403, "origin", "只能從審核頁操作");
    const said = await read(request) as { changed?: object; reason?: string };
    const row = await env.DB.prepare("SELECT * FROM reports WHERE id = ?").bind(id).first<Row>();
    if (!row) return no(404, "report", "沒有這筆回報");
    const [from, to] = action === "approve" ? ["pending", "approved"] : action === "reject" ? ["pending", "rejected"] : action === "undo" ? [row.status === "approved" ? "approved" : "rejected", "pending"] : ["", ""];
    if (!to) return no(404, "address", "沒有這個網址");
    const reason = typeof said.reason === "string" ? said.reason.trim().slice(0, 200) : "";
    if (action === "reject" && !reason) return no(400, "reason", "要寫退回的原因");
    const old: Report = JSON.parse(row.body);
    const changed = action === "approve" && said.changed ? JSON.stringify(whole(said.changed, old, Date.parse(row.received))) : null;
    // Both or neither, and only if nobody was faster.
    const done = await env.DB.batch([
      env.DB.prepare("INSERT INTO reviews (report, action, changed, reason, at) SELECT id, ?, ?, ?, ? FROM reports WHERE id = ? AND status = ?").bind(action, changed, reason || null, new Date().toISOString(), id, from),
      env.DB.prepare("UPDATE reports SET status = ? WHERE id = ? AND status = ?").bind(to, id, from),
    ]);
    return done[1].meta.changes ? say({ id, status: to }) : no(409, "status", "這筆已經處理過了");
  }
  return no(404, "address", "沒有這個網址");
}
