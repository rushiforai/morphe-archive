import assert from "node:assert/strict";
import { execFileSync, spawn, type ChildProcess } from "node:child_process";
import { mkdtempSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { registerHooks } from "node:module";
import { after, before, test } from "node:test";
import { contact, today } from "../src/check.ts";
import { plain, toBytes, toText } from "../src/photo.ts";
import { human } from "../src/human.ts";

// So that index.ts can also be loaded here, outside of Cloudflare.
registerHooks({ resolve: (what, context, next) => what === "cloudflare:workers" ? { url: "data:text/javascript,export class DurableObject {}", shortCircuit: true } : next(what, context) });

// The real Worker with a database of its own, once as on this computer and once as it is without a sign-in.
const root = join(import.meta.dirname, ".."), wrangler = join(root, "node_modules/wrangler/bin/wrangler.js"), kept = mkdtempSync(join(tmpdir(), "reports-"));
const at = "http://127.0.0.1:8798", shut = "http://127.0.0.1:8795", running: ChildProcess[] = [];
const run = (...args: string[]) => execFileSync(process.execPath, [wrangler, ...args, "--persist-to", kept], { cwd: root, stdio: "pipe", env: { ...process.env, CI: "1", WRANGLER_SEND_METRICS: "false" } });

before(async () => {
  run("d1", "migrations", "apply", "DB", "--local");
  run("d1", "execute", "DB", "--local", "--command", `INSERT INTO points VALUES ('tw-aaaa', 25, 121.5, '{"id":"tw-aaaa","lat":25,"lng":121.5,"limit":50}'), ('tw-bbbb', 25.0005, 121.5, '{"id":"tw-bbbb","lat":25.0005,"lng":121.5}'), ('tw-cccc', 25.1, 121.5, '{"id":"tw-cccc","lat":25.1,"lng":121.5}')`);
  for (const [port, admin] of [["8798", "yes"], ["8795", "no"]]) {
    running.push(spawn(process.execPath, [wrangler, "dev", "--local", "--port", port, "--inspector-port", `${+port + 100}`, "--persist-to", admin === "yes" ? kept : join(kept, "shut"), "--var", `LOCAL_ADMIN:${admin}`, "--var", `TURNSTILE_SECRET:${admin === "yes" ? "1x0000000000000000000000000000000AA" : ""}`], { cwd: root, stdio: "ignore", env: { ...process.env, CI: "1", WRANGLER_SEND_METRICS: "false" } }));
  }
  for (const address of [at, shut]) for (let i = 0; ; i++) {
    try { await fetch(address); break; } catch (e) { if (i > 150) throw e; await new Promise(r => setTimeout(r, 200)); }
  }
});
after(async () => {
  for (const p of running) if (process.platform === "win32") execFileSync("taskkill", ["/pid", `${p.pid}`, "/t", "/f"], { stdio: "ignore" }); else p.kill();
  await new Promise(r => setTimeout(r, 500));
  try { rmSync(kept, { recursive: true, force: true }); } catch { /* Windows may still hold it. */ }
});

const report = (more: object = {}) => ({ id: crypto.randomUUID(), point: "tw-aaaa", type: "limit", limit: 60, limit_slow: 40, seen: today(), app: "3.0.0", token: "XXXX.DUMMY.TOKEN.XXXX", ...more });
const send = (body: unknown) => fetch(`${at}/v1/reports`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });
const act = (id: string, action: string, body: object = {}, origin = at) => fetch(`${at}/admin/api/reports/${id}/${action}`, { method: "POST", headers: { "Content-Type": "application/json", Origin: origin }, body: JSON.stringify(body) });
const get = async (path: string) => (await fetch(at + path)).json() as Promise<any>;

test("from sending to the export", async () => {
  const one = report();
  assert.equal((await send(one)).status, 201);
  assert.equal((await send(one)).status, 200, "sent again it is the same one");
  assert.equal((await get("/admin/api/reports")).reports.length, 1);
  const seen = await get(`/admin/api/reports/${one.id}`);
  assert.equal(seen.point.limit, 50); assert.deepEqual(seen.near.map((p: any) => p.id), ["tw-bbbb"]);
  assert.equal((await act(one.id, "approve", {}, "https://evil.example")).status, 403);
  // The reviewer may change all of the point, not only what the report was about.
  const all = { address: "  忠孝西路一段 ", items: ["speed", "red"], limit: 55, limit_slow: null, lane: null, to: [90], lat: 25.0001, lng: 121.5, level: "elevated", gone: false };
  for (const bad of [{ limit: 57 }, { items: [] }, { lat: null }, { address: " " }, { to: [0, 90, 180] }, { limit_slow: 60 }, { level: "tunnel" }]) assert.equal((await act(one.id, "approve", { changed: { ...all, ...bad } })).status, 400, JSON.stringify(bad));
  assert.equal((await act(one.id, "approve", { changed: { ...all, extra: 1 } })).status, 200);
  assert.equal((await act(one.id, "approve")).status, 409, "only once");
  const [out] = (await get("/admin/api/export")).reports;
  assert.equal(out.limit, 60, "what was reported stays to be seen");
  assert.deepEqual(out.whole, { ...all, address: "忠孝西路一段" });
  assert.equal((await get(`/v1/reports/${one.id}`)).status, "approved");
  assert.equal((await fetch(`${at}/v1/reports/${one.id}`, { method: "DELETE" })).status, 409, "what was approved stays");
  assert.equal((await act(one.id, "undo")).status, 200);
  assert.deepEqual((await get("/admin/api/export")).reports, []);
  assert.equal((await act(one.id, "reject")).status, 400, "with a reason");
  assert.equal((await act(one.id, "reject", { reason: "看錯了" })).status, 200);
  assert.equal((await get(`/v1/reports/${one.id}`)).reason, "看錯了");
  assert.deepEqual((await get(`/admin/api/reports/${one.id}`)).reviews.map((r: any) => r.action), ["approve", "undo", "reject"]);
});

test("taking back, and what is refused", async () => {
  const one = report();
  assert.equal((await send(one)).status, 201);
  assert.equal((await fetch(`${at}/v1/reports/${one.id}`, { method: "DELETE" })).status, 200);
  assert.equal((await fetch(`${at}/v1/reports/${one.id}`)).status, 404);
  assert.equal((await send(report({ point: "tw-zzzz" }))).status, 400);
  assert.equal((await send(report({ note: "x".repeat(9000) }))).status, 400);
  assert.equal((await fetch(`${at}/v1/reports`)).status, 405);
});

test("only a person gets a report in", async () => {
  const one = report({ token: undefined });
  assert.equal((await send(one)).status, 403);
  assert.equal((await fetch(`${at}/v1/reports/${one.id}`)).status, 404);
  assert.ok(!JSON.stringify(await get("/admin/api/reports?status=rejected")).includes("DUMMY"), "the token is not kept");

  const said = (answer: object) => (async () => Response.json(answer)) as unknown as typeof fetch;
  assert.equal(await human("a", "s", null, said({ success: true })), "yes");
  assert.equal(await human("a", "s", null, said({ success: false, "error-codes": ["timeout-or-duplicate"] })), "no");
  assert.equal(await human("a", "s", null, said({ success: false, "error-codes": ["invalid-input-secret"] })), "unsure");
  assert.equal(await human("a", "s", null, (async () => { throw new TypeError("offline"); }) as unknown as typeof fetch), "unsure");
  assert.equal(await human("a", undefined, null, said({ success: true })), "unsure", "no secret, nobody gets in");
  for (const token of ["", 7, null, "x".repeat(3000)]) assert.equal(await human(token, "s", null, said({ success: true })), "no");
});

// A JPEG as far as its parts go: header, where it was taken, a comment, the picture.
const jpeg = Uint8Array.from([0xff, 0xd8, 0xff, 0xe0, 0, 4, 1, 2, 0xff, 0xe1, 0, 8, 71, 80, 83, 71, 80, 83, 0xff, 0xfe, 0, 4, 71, 80, 0xff, 0xda, 0, 4, 9, 9, 7, 7, 0xff, 0xd9]);
const post = (body: object, photos: Uint8Array[]) => { const form = new FormData(); form.append("report", JSON.stringify(body)); for (const p of photos) form.append("photo", new Blob([p as BlobPart]), "a.jpg"); return fetch(`${at}/v1/reports`, { method: "POST", body: form, headers: { "CF-Connecting-IP": "203.0.113.9" } }); };

test("photos and an address are only for the reviewer", async () => {
  const one = report({ contact: " someone@example.com " });
  assert.equal((await post(one, [jpeg, jpeg])).status, 201);
  const row = (await get("/admin/api/reports")).reports.find((r: any) => r.id === one.id);
  assert.deepEqual([row.contact, row.photos], ["someone@example.com", 2]);
  const photo = await fetch(`${at}/admin/api/reports/${one.id}/photos/1`), bytes = new Uint8Array(await photo.arrayBuffer());
  assert.equal(photo.headers.get("Content-Type"), "image/jpeg"); assert.deepEqual(bytes, plain(jpeg)); assert.ok(!Buffer.from(bytes).includes("GPS"));
  assert.equal((await fetch(`${shut}/admin/api/reports/${one.id}/photos/1`)).status, 403);
  assert.ok(!JSON.stringify(await get(`/v1/reports/${one.id}`)).includes("example"));
  await act(one.id, "approve"); assert.ok(!JSON.stringify(await get("/admin/api/export")).includes("example.com"));
  await act(one.id, "undo"); assert.equal((await fetch(`${at}/v1/reports/${one.id}`, { method: "DELETE" })).status, 200);
  assert.equal((await fetch(`${at}/admin/api/reports/${one.id}/photos/1`)).status, 404, "taken back with the report");

  assert.equal((await post(report(), [jpeg, jpeg, jpeg, jpeg])).status, 400); assert.equal((await post(report(), [new Uint8Array(600_000)])).status, 400);
  assert.equal((await post(report(), [new TextEncoder().encode("<script>")])).status, 400); assert.equal((await post(report({ contact: "nobody" }), [])).status, 400);
  assert.equal(plain(jpeg.subarray(0, 20)), null); const big = crypto.getRandomValues(new Uint8Array(60_000)); assert.deepEqual(toBytes(toText(big)), big);
  assert.equal(contact(""), null); for (const bad of ["a@b", "a b@c.tw", 'x"@c.tw', "a@c.tw\nBcc: d@e.tw", "a@c.tw?bcc=d"]) assert.throws(() => contact(bad), undefined, bad);
});

test("thirty days after the decision photos and addresses are gone", async () => {
  const { default: worker } = await import("../src/index.ts"), asked: [string, string][] = [];
  const DB = { prepare: (sql: string) => ({ bind: (day: string) => { asked.push([sql, day]); return { run: async () => ({}) }; }, first: async () => ({ day: today() }) }), batch: async () => [] };
  await worker.scheduled({} as any, { DB } as any);
  assert.deepEqual(asked.map(a => a[0].split(" ").slice(0, 2).join(" ")), ["DELETE FROM", "UPDATE reports", "DELETE FROM"]);
  // Answers from inside of Maps: at most 60 days, as the privacy page says, also in the nights without a digest.
  const [sql, from] = asked.pop()!; assert.match(sql, /^DELETE FROM taps WHERE day <= \?$/); assert.equal(from, today(Date.now() - 60 * 86400e3));
  for (const [, day] of asked) assert.ok(Math.abs(Date.now() - Date.parse(day) - 30 * 86400e3) < 60e3);
});

test("without a sign-in nothing of the review page is given out", async () => {
  for (const path of ["/admin", "/admin/", "/admin/index.html", "/admin/admin.js", "/admin/api/reports", "/admin/api/export"]) assert.equal((await fetch(shut + path)).status, 403, path);
  assert.equal((await fetch(shut + "/")).status, 200);
});

test("on the website the form is below /report, and the review page is not", async () => {
  const get = (path: string) => fetch(at + path, { redirect: "manual" });
  assert.equal((await get("/report?point=tw-aaaa")).headers.get("Location"), `${at}/report/?point=tw-aaaa`);
  assert.equal(await (await get("/report/")).text(), await (await get("/")).text());
  for (const path of ["/report/style.css", "/report/privacy", "/report/v1/points/tw-aaaa"]) assert.equal((await get(path)).status, 200, path);
  assert.equal((await get("/report/privacy.html")).headers.get("Location"), "/report/privacy");
  for (const path of ["/report/admin", "/report/admin/", "/report/admin/admin.js", "/report//admin/", "/report/%61dmin/", "/report/admin/api/reports"]) assert.equal((await fetch(shut + path)).status, 404, path);
});

test("six in a minute get through, however they are sent", async () => {
  const mine = { "CF-Connecting-IP": "203.0.113.7" }, answers: number[] = [];
  for (let i = 0; i < 9; i++) answers.push((await fetch(`${at}/v1/reports`, { method: "POST", headers: { "Content-Type": "application/json", ...mine }, body: JSON.stringify(report()) })).status);
  assert.deepEqual([answers.filter(s => s === 201).length, answers.filter(s => s === 429).length], [6, 3]);
  const { household } = await import("../src/gate.ts");
  assert.equal(household("2001:db8:0:1:aaaa::1"), household("2001:db8::1:bbbb:0:0:2")); assert.notEqual(household("2001:db8:0:1::1"), household("2001:db8:0:2::1"));
  assert.equal(household("203.0.113.7"), "203.0.113.7"); assert.equal(household(null), "unknown");
});

test("too many in a minute are stopped", async () => {
  const answers = await Promise.all(Array.from({ length: 30 }, () => send({})));
  assert.ok(answers.some(a => a.status === 429)); assert.ok(answers.every(a => a.status === 429 || a.status === 400));
});

test("an address without encryption leads to the encrypted one", async () => {
  const { default: worker } = await import("../src/index.ts"), env = { ASSETS: { fetch: async () => new Response("page") } } as any;
  const away = await worker.fetch(new Request("http://reports.example/?point=tw-aaaa"), env);
  assert.equal(away.status, 308); assert.equal(away.headers.get("Location"), "https://reports.example/?point=tw-aaaa");
  for (const address of ["https://reports.example/", "http://127.0.0.1:8787/"]) assert.equal((await worker.fetch(new Request(address), env)).status, 200);
});
