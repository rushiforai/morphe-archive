import { today } from "./check.ts";
import { count, COUNTS, type Facts, type Suggestion, type Tap } from "./taps.ts";

/** The second one for when Cloudflare takes the first one away, as it does after some months. Free up to 10,000 neurons a day, and this takes about 20. On the free plan it stops there and costs nothing. */
const MODELS = ["@cf/aisingapore/gemma-sea-lion-v4-27b-it", "@cf/meta/llama-3.3-70b-instruct-fp8-fast"];
/** So many are told to the AI. */
const TOLD = 40;

export interface Mind { run(model: string, ask: object): Promise<unknown> }

/** Every second night. Returns whether it was time. */
export async function due(db: D1Database, now = Date.now()): Promise<boolean> {
  const was = await db.prepare("SELECT day FROM digests ORDER BY n DESC LIMIT 1").first<{ day: string }>();
  return !was || was.day <= today(now - 2 * 86400_000);
}

/** Counts what came in, puts the open suggestions down anew and has the AI say in words what is in them. */
export async function digest(db: D1Database, ai: Mind | undefined, now = Date.now()): Promise<void> {
  const from = today(now - COUNTS * 86400_000), day = today(now);
  await db.batch([
    db.prepare("UPDATE taps SET part = NULL WHERE part IN (SELECT n FROM suggestions WHERE status = 'open')"),
    db.prepare("DELETE FROM suggestions WHERE status = 'open'"),
    db.prepare("DELETE FROM taps WHERE day < ?").bind(from),
    // The words of long ago help nobody.
    db.prepare("DELETE FROM digests WHERE day < ?").bind(from),
  ]);
  // What was already applied is not asked again.
  const { results } = await db.prepare("SELECT * FROM taps WHERE part IS NULL AND (point IS NULL OR point NOT IN (SELECT point FROM suggestions WHERE status = 'applied' AND point IS NOT NULL)) ORDER BY day, rowid").all<Tap>();
  const found = count(results), next = ((await db.prepare("SELECT seq AS n FROM sqlite_sequence WHERE name = 'suggestions'").first<{ n: number }>())?.n ?? 0) + 1;
  const facts = { taps: results.length, still: results.filter(t => t.answer === "still").length, points: new Set(results.filter(t => t.point).map(t => t.point)).size };
  // As JSON, so that it is one statement however many there are: only 50 are free at a time.
  await db.batch([
    db.prepare("INSERT INTO suggestions (n, what, point, facts) SELECT value ->> 0, value ->> 1, value ->> 2, value ->> 3 FROM json_each(?)").bind(JSON.stringify(found.map((s, i) => [next + i, s.what, s.point, JSON.stringify(s.facts)]))),
    db.prepare("UPDATE taps SET part = j.value ->> 1 FROM json_each(?) AS j WHERE taps.id = j.value ->> 0").bind(JSON.stringify(found.flatMap((s, i) => s.taps.map(t => [t, next + i])))),
    db.prepare("INSERT INTO digests (day, facts) VALUES (?, ?)").bind(day, JSON.stringify(facts)),
  ]);
  if (!found.length || !ai) return;
  const names = new Map((await db.prepare("SELECT id, json FROM points WHERE id IN (SELECT value FROM json_each(?))").bind(JSON.stringify(found.map(s => s.point).filter(Boolean))).all<{ id: string; json: string }>()).results.map(p => [p.id, JSON.parse(p.json).address as string]));
  const said = await words(ai, found.slice(0, TOLD).map(s => ({ ...s, address: names.get(s.point ?? "") })));
  if (said) await db.prepare("UPDATE digests SET words = ? WHERE n = (SELECT max(n) FROM digests)").bind(said).run();
}

type Named = Suggestion & { address?: string };
const line = (s: Named) => (s.what === "gone" ? `${s.address ?? "地址不明"}：${s.facts.yes} 次說不在了，${s.facts.no} 次說還在，分布 ${s.facts.days} 天` : `新的執法點：${s.facts.yes} 次回報，分布 ${s.facts.days} 天`)
  + `（${s.facts.sure ? "次數足夠" : s.facts.mixed ? "說法不一" : "次數還少"}）`;

/** Null when the AI does not answer or says a number that nobody told it: the list is complete without it. */
export async function words(ai: Mind, all: Named[]): Promise<string | null> {
  for (const model of MODELS) {
    const said = await from(model, ai, all);
    if (said) return said;
  }
  return null;
}

async function from(model: string, ai: Mind, all: Named[]): Promise<string | null> {
  const told = all.map(line).join("\n");
  try {
    const answer = await ai.run(model, {
      messages: [
        { role: "system", content: "你整理台灣執法點（測速照相、科技執法）的回報統計，寫給審核的人看。用台灣的繁體中文寫兩到三句短句，語氣平實。先說哪些次數足夠、可以處理，再說哪些說法不一、要先確認，次數還少的一句帶過。寫出路名。每一行括號裡的判斷已經是對的，照著用，不要自己判斷、推測原因或計算。不要標題、條列、粗體和表情符號。" },
        { role: "user", content: told },
      ],
      max_tokens: 400, temperature: 0.2,
    }) as { response?: unknown; choices?: { message?: { content?: unknown } }[] } | null;
    const said = answer?.response ?? answer?.choices?.[0]?.message?.content;
    if (typeof said !== "string" || !said.trim()) return null;
    const known = new Set(told.match(/\d+/g)), text = said.trim().replace(/\s*\n\s*/g, "");
    return text.length <= 500 && (text.match(/\d+/g) ?? []).every(n => known.has(n)) ? text : null;
  } catch (e) {
    console.error("no words", e instanceof Error ? e.message : e);
    return null;
  }
}

type Row = { n: number; what: "gone" | "new"; point: string | null; facts: string; now: string | null; near: string | null };

/** What the reviewer sees: all that is open, and with a new one the points that are there already. */
export async function open(db: D1Database) {
  const [all, told] = await db.batch([
    db.prepare(`SELECT s.n, s.what, s.point, s.facts, points.json AS now, CASE s.what WHEN 'new' THEN (SELECT json_group_array(json(p.json)) FROM points AS p
      WHERE p.lat BETWEEN (s.facts ->> 'lat') - 0.0015 AND (s.facts ->> 'lat') + 0.0015 AND p.lng BETWEEN (s.facts ->> 'lng') - 0.0016 AND (s.facts ->> 'lng') + 0.0016) END AS near
      FROM suggestions AS s LEFT JOIN points ON points.id = s.point WHERE s.status = 'open' ORDER BY s.n`),
    db.prepare("SELECT n, day, facts, words FROM digests ORDER BY n DESC LIMIT 1"),
  ]) as [D1Result<Row>, D1Result<{ n: number; day: string; facts: string; words: string | null }>];
  const last = told.results[0];
  return {
    suggestions: all.results.map(s => ({ ...s, facts: JSON.parse(s.facts) as Facts, now: s.now && JSON.parse(s.now), near: s.near ? JSON.parse(s.near) : [] })),
    digest: last ? { ...last, facts: JSON.parse(last.facts) } : null,
  };
}

/** One press for all of them. False if the list has been made anew since it was looked at. */
export async function decide(db: D1Database, said: { digest?: unknown; apply?: unknown; drop?: unknown }): Promise<boolean> {
  const list = (v: unknown) => JSON.stringify(Array.isArray(v) ? v.filter(Number.isInteger) : []), at = new Date().toISOString();
  const now = await db.prepare("SELECT max(n) AS n FROM digests").first<{ n: number | null }>();
  if (!Number.isInteger(said.digest) || now!.n !== said.digest) return false;
  await db.batch((["apply", "drop"] as const).map(k => db.prepare("UPDATE suggestions SET status = ?, at = ? WHERE status = 'open' AND n IN (SELECT value FROM json_each(?)) AND (SELECT max(n) FROM digests) = ?")
    .bind(k === "apply" ? "applied" : "dropped", at, list(said[k]), said.digest)));
  return true;
}

/** Back to the open ones. */
export async function undo(db: D1Database, all: unknown): Promise<void> {
  await db.prepare("UPDATE suggestions SET status = 'open', at = NULL WHERE n IN (SELECT value FROM json_each(?))").bind(JSON.stringify(Array.isArray(all) ? all.filter(Number.isInteger) : [])).run();
}

export async function applied(db: D1Database) {
  const { results } = await db.prepare("SELECT what, point, facts, at FROM suggestions WHERE status = 'applied' ORDER BY n").all<{ what: string; point: string | null; facts: string; at: string }>();
  return results.map(s => ({ ...s, facts: JSON.parse(s.facts) as Facts }));
}
