import assert from "node:assert/strict";
import { test } from "node:test";
import { allowed } from "../src/access.ts";
import { check, today, Wrong } from "../src/check.ts";

const now = Date.parse("2026-12-30T12:00:00Z");
const base = { id: "3f0f6f0a-7a52-4a57-9a3c-2f1f0f9f1a11", point: "tw-27q2c4ae", type: "ok", seen: "2026-12-30", app: "3.0.0" };
const code = (r: object) => { try { check({ ...base, ...r }, now); return null; } catch (e) { return (e as Wrong).code; } };

test("each kind of report needs its own answer", () => {
  assert.equal(code({}), null);
  assert.equal(code({ type: "limit" }), "limit"); assert.equal(code({ type: "limit", limit: 60, limit_slow: 40 }), null);
  assert.equal(code({ type: "direction" }), "to"); assert.equal(code({ type: "direction", to: [90, 270] }), null);
  assert.equal(code({ type: "kind" }), "items"); assert.equal(code({ type: "kind", items: ["speed", "red"] }), null);
  assert.equal(code({ type: "position" }), "place"); assert.equal(code({ type: "position", lat: 25, lng: 121.5 }), null);
  assert.equal(code({ type: "missing", lat: 25, lng: 121.5 }), "items"); assert.equal(code({ type: "missing", point: null, lat: 25, lng: 121.5, items: ["speed"] }), null);
  assert.equal(code({ point: null }), "point"); assert.equal(code({ type: "other" }), "type");
});

test("what cannot be is refused", () => {
  assert.equal(code({ type: "position", lat: 35.6, lng: 139.7 }), "lat");
  for (const limit of [5, 125, 52, "60", NaN]) assert.equal(code({ type: "limit", limit }), "limit");
  assert.equal(code({ type: "limit", limit: 40, limit_slow: 60 }), "limit_slow"); assert.equal(code({ type: "limit", limit: 60, limit_slow: 40, lane: "slow" }), "lane");
  assert.equal(code({ type: "direction", to: [360] }), "to"); assert.equal(code({ type: "direction", to: [0, 90, 180] }), "to"); assert.equal(code({ type: "kind", items: ["x"] }), "items");
  assert.equal(code({ id: "1" }), "id"); assert.equal(code({ point: "x' OR 1" }), "point");
  assert.equal(code({ seen: "2026-12-31" }), "seen"); assert.equal(code({ seen: "2025-01-01" }), "seen"); assert.equal(code({ seen: "2026-13-01" }), "seen");
  assert.throws(() => check([], now), Wrong); assert.throws(() => check(null, now), Wrong);
});

test("nothing is kept that the report does not need", () => {
  const r = check({ ...base, type: "limit", limit: 50, lat: 25, lng: 121.5, accuracy: 5, at_pole: true, to: [90], items: ["speed"], email: "x@example.com", note: "  a\u202eb\u0000 " + "x".repeat(300) }, now);
  assert.deepEqual([r.lat, r.lng, r.accuracy, r.at_pole, r.to, r.items], [null, null, null, false, [], []]);
  assert.ok(!("email" in r)); assert.equal(r.note.length, 200); assert.ok(r.note.startsWith("abx") || r.note.startsWith("ab x"));
});

test("the day is that of Taiwan", () => assert.equal(today(Date.parse("2026-12-30T17:00:00Z")), "2026-12-31"));

test("only what Cloudflare Access signed for this page gets in", async () => {
  const rsa = { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" };
  const pair = await crypto.subtle.generateKey({ ...rsa, modulusLength: 2048, publicExponent: new Uint8Array([1, 0, 1]) }, true, ["sign", "verify"]) as CryptoKeyPair;
  const other = await crypto.subtle.generateKey({ ...rsa, modulusLength: 2048, publicExponent: new Uint8Array([1, 0, 1]) }, true, ["sign", "verify"]) as CryptoKeyPair;
  const load = (async () => Response.json({ keys: [{ ...await crypto.subtle.exportKey("jwk", pair.publicKey), kid: "k" }] })) as unknown as typeof fetch;
  const part = (o: object) => Buffer.from(JSON.stringify(o)).toString("base64url");
  const enter = async (claims: object, key = pair.privateKey, head: object = { alg: "RS256", kid: "k" }) => {
    const body = `${part(head)}.${part({ iss: "https://team.cloudflareaccess.com", aud: ["page"], exp: now / 1000 + 60, ...claims })}`;
    const signed = Buffer.from(await crypto.subtle.sign(rsa, key, new TextEncoder().encode(body))).toString("base64url");
    return allowed(new Request("https://x/admin", { headers: { "Cf-Access-Jwt-Assertion": `${body}.${signed}` } }), "team", "page", load, now);
  };
  assert.equal(await enter({}), true);
  assert.equal(await enter({ exp: now / 1000 - 1 }), false); assert.equal(await enter({ aud: ["another"] }), false); assert.equal(await enter({ iss: "https://evil.cloudflareaccess.com" }), false);
  assert.equal(await enter({}, other.privateKey), false); assert.equal(await enter({}, pair.privateKey, { alg: "none", kid: "k" }), false);
  assert.equal(await allowed(new Request("https://x/admin"), "team", "page", load, now), false);
  assert.equal(await allowed(new Request("https://x/admin", { headers: { "Cf-Access-Jwt-Assertion": "a.b.c" } }), "", "", load, now), false);
});
