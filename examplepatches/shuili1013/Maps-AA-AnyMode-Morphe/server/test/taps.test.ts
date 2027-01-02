import assert from "node:assert/strict";
import { execFileSync, spawn, type ChildProcess } from "node:child_process";
import { mkdtempSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { after, before, test } from "node:test";
import { today } from "../src/check.ts";
import { words } from "../src/digest.ts";
import { count, taps, type Tap } from "../src/taps.ts";

const root = join(import.meta.dirname, ".."), wrangler = join(root, "node_modules/wrangler/bin/wrangler.js"), kept = mkdtempSync(join(tmpdir(), "taps-")), at = "http://127.0.0.1:8796";
let running: ChildProcess;
const run = (...args: string[]) => execFileSync(process.execPath, [wrangler, ...args, "--persist-to", kept], { cwd: root, stdio: "pipe", env: { ...process.env, CI: "1", WRANGLER_SEND_METRICS: "false" } });
before(async () => {
  run("d1", "migrations", "apply", "DB", "--local");
  run("d1", "execute", "DB", "--local", "--command", `INSERT INTO points VALUES ('tw-aaaa', 25, 121.5, '{"id":"tw-aaaa","lat":25,"lng":121.5,"address":"甲路"}'), ('tw-bbbb', 25.01, 121.5, '{"id":"tw-bbbb","lat":25.01,"lng":121.5,"address":"乙路"}')`);
  running = spawn(process.execPath, [wrangler, "dev", "--local", "--port", "8796", "--inspector-port", "8896", "--persist-to", kept, "--var", "LOCAL_ADMIN:yes"], { cwd: root, stdio: "ignore", env: { ...process.env, CI: "1", WRANGLER_SEND_METRICS: "false" } });
  for (let i = 0; ; i++) try { await fetch(at); break; } catch (e) { if (i > 150) throw e; await new Promise(r => setTimeout(r, 200)); }
});
after(async () => {
  if (process.platform === "win32") execFileSync("taskkill", ["/pid", `${running.pid}`, "/t", "/f"], { stdio: "ignore" }); else running.kill();
  await new Promise(r => setTimeout(r, 500));
  try { rmSync(kept, { recursive: true, force: true }); } catch { /* Windows may still hold it. */ }
});

const tap = (more: object) => ({ id: crypto.randomUUID(), app: "2.1.0", ...more });
const made = (answer: Tap["answer"], day: string, more: Partial<Tap> = {}): Tap => ({ id: crypto.randomUUID(), answer, point: answer === "new" ? null : "tw-aaaa", lat: null, lng: null, heading: null, kind: null, day, app: "2.1.0", ...more });
let from = 0;
const send = (all: object[], ip = `198.51.100.${++from}`) => fetch(`${at}/v1/taps`, { method: "POST", headers: { "Content-Type": "application/json", "CF-Connecting-IP": ip }, body: JSON.stringify({ taps: all }) });
const get = async () => (await fetch(`${at}/admin/api/taps`)).json() as Promise<any>;
const press = (what: string, body: object, origin = at) => fetch(`${at}/admin/api/taps/${what}`, { method: "POST", headers: { "Content-Type": "application/json", Origin: origin }, body: JSON.stringify(body) });

test("what a tap may say", () => {
  const good = { answer: "new", lat: 25.0123456, lng: 121.5, heading: 359.7, kind: "speed" };
  assert.deepEqual({ ...taps({ taps: [tap(good)] })[0], id: "" }, { id: "", answer: "new", point: null, lat: 25.01235, lng: 121.5, heading: 0, kind: "speed", day: today(), app: "2.1.0" });
  // Where somebody was is not kept with a point that is known.
  assert.equal(taps({ taps: [tap({ answer: "gone", point: "tw-aaaa", lat: 25, lng: 121 })] })[0].lat, null);
  for (const bad of [{ ...good, lat: 0 }, { ...good, heading: null }, { ...good, kind: "x" }, { answer: "gone" }, { answer: "gone", point: "a'b" }, { answer: "x", point: "tw-aaaa" }, { ...good, app: "<b>" }, { ...good, id: "1" }]) assert.throws(() => taps({ taps: [{ ...tap({}), ...bad }] }), undefined, JSON.stringify(bad));
  for (const bad of [null, {}, { taps: [] }, { taps: Array(11).fill(tap(good)) }, { taps: [null] }]) assert.throws(() => taps(bad));
});

test("counting", () => {
  const gone = (...days: string[]) => days.map(d => made("gone", d));
  assert.equal(count([made("still", "2026-12-01")]).length, 0, "nothing to decide");
  assert.equal(count(gone("2026-12-01", "2026-12-01", "2026-12-01"))[0].facts.sure, false, "on one day only");
  assert.equal(count(gone("2026-12-01", "2026-12-02"))[0].facts.sure, false, "two are not enough");
  assert.deepEqual(count(gone("2026-12-01", "2026-12-02", "2026-12-02"))[0].facts, { yes: 3, no: 0, days: 2, last: "2026-12-02", sure: true, mixed: false });
  const both = count([...gone("2026-12-01", "2026-12-02", "2026-12-03"), made("still", "2026-12-03"), made("still", "2026-12-04")])[0];
  assert.deepEqual([both.facts.sure, both.facts.mixed, both.facts.no, both.taps.length], [false, true, 2, 5]);
  // 30 metres apart and both to the north is one, the other way is another one.
  const north = { lat: 25, lng: 121.5, heading: 355, kind: "speed" as const }, there = [made("new", "2026-12-01", north), made("new", "2026-12-02", { ...north, lat: 25.00027, heading: 5, kind: "both" }), made("new", "2026-12-02", { ...north, heading: 180 }), made("new", "2026-12-02", { ...north, lat: 25.001 })];
  const found = count(there);
  assert.deepEqual(found.map(f => f.facts.yes), [2, 1, 1]); assert.equal(found[0].facts.heading, 0); assert.deepEqual(found[0].facts.kinds, { speed: 1, both: 1 });
});

test("from the phone to one press for all of them", async () => {
  const twice = tap({ answer: "gone", point: "tw-aaaa" });
  assert.deepEqual(await (await send([twice, tap({ answer: "gone", point: "tw-zzzz" })])).json(), { kept: 1 }, "a point that is not there is left out");
  assert.deepEqual(await (await send([twice])).json(), { kept: 0 }, "sent again it does not count again");
  await send([tap({ answer: "gone", point: "tw-aaaa" }), tap({ answer: "still", point: "tw-bbbb" }), tap({ answer: "new", lat: 25.0003, lng: 121.5, heading: 90, kind: "red" })]);
  assert.deepEqual(await get(), { suggestions: [], digest: null });
  assert.equal((await press("digest", {}, "https://evil.example")).status, 403);
  assert.equal((await press("digest", {})).status, 200);
  const one = await get();
  assert.deepEqual(one.suggestions.map((s: any) => [s.what, s.facts.yes, s.now?.address ?? null, s.near.map((p: any) => p.id)]), [["gone", 2, "甲路", []], ["new", 1, null, ["tw-aaaa"]]]);
  assert.deepEqual([one.digest.words, one.digest.facts], [null, { taps: 4, still: 1, points: 2 }], "without an AI all of it is there but the words");
  // Made anew, the numbers stay, and the page from before cannot decide any more.
  await press("digest", {});
  const two = await get(), [gone, fresh] = two.suggestions.map((s: any) => s.n);
  assert.deepEqual(two.suggestions.map((s: any) => s.facts), one.suggestions.map((s: any) => s.facts));
  assert.equal((await press("decide", { digest: one.digest.n, apply: [gone] })).status, 409);
  assert.equal((await press("decide", { digest: two.digest.n, apply: [gone], drop: [fresh] })).status, 200);
  assert.deepEqual((await get()).suggestions, []);
  assert.deepEqual((await (await fetch(`${at}/admin/api/export`)).json() as any).taps.map((t: any) => [t.what, t.point, t.facts.yes]), [["gone", "tw-aaaa", 2]]);
  assert.equal((await (await fetch(`${at}/admin/api/reports`)).json() as any).reports.length, 0, "nothing among what people wrote");
  // Decided is decided.
  await send([tap({ answer: "gone", point: "tw-aaaa" })]); await press("digest", {});
  assert.deepEqual((await get()).suggestions, []);
  await press("undo", { undo: [gone] });
  assert.deepEqual((await get()).suggestions.map((s: any) => s.n), [gone]);
  await press("digest", {});
  assert.equal((await get()).suggestions[0].facts.yes, 3, "taken back, the new one counts with them");
});

test("one address cannot fill it", async () => {
  const answers: number[] = [];
  for (let i = 0; i < 9; i++) answers.push((await send([tap({ answer: "still", point: "tw-bbbb" })], "203.0.113.9")).status);
  assert.deepEqual([answers.filter(s => s === 201).length, answers.filter(s => s === 429).length], [6, 3]);
});

test("the AI only words it", async () => {
  const all = [{ address: "甲路", ...count([made("gone", "2026-12-01"), made("gone", "2026-12-02")])[0] }], says = (response: unknown) => ({ run: async () => ({ response }) });
  assert.equal(await words(says(" 甲路有 2 次說不在了，\n次數還少。 "), all), "甲路有 2 次說不在了，次數還少。");
  assert.equal(await words({ run: async () => ({ choices: [{ message: { content: "好" } }] }) }, all), "好");
  assert.equal(await words(says("甲路有 12 次說不在了。"), all), null, "a number that nobody told it");
  for (const bad of ["", " ", null, { summary: "好" }, "長".repeat(600)]) assert.equal(await words(says(bad), all), null);
  assert.equal(await words({ run: async () => { throw new Error("used up"); } }, all), null);
  let asked = 0;
  assert.equal(await words({ run: async () => { if (!asked++) throw new Error("deprecated"); return { response: "好" }; } }, all), "好", "the second one");
});
