// Headless bot verification harness (dev tool, not shipped in the patch):
// runs the game's own player.js simulation + bot.js planner on real level data
// extracted from YOUR copy of Vector 3.2.0.
//
// Usage:
//   1. unzip base.apk from the .apks bundle and copy assets/www to ./www
//      (only the .js/.json level + clip-pack files are needed), or pass --www=<dir>
//   2. node run.mjs [--preset=pro|shipped] [--tries=N --depth=N --budget=N ...] [--revive] LEVEL...
//      e.g. node run.mjs DOWNTOWN_STORY_01 DOWNTOWN_BONUS_01
//
// Output is one JSON line per level: win/deaths, cubes/tricks/coins collected,
// bot stats (rewinds must stay 0 for first-try play).
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const wwwArg = process.argv.find((a) => a.startsWith('--www='));
const www = wwwArg ? path.resolve(wwwArg.slice(6)) : path.join(here, 'www');
const readJson = (p) => JSON.parse(fs.readFileSync(p, 'utf8'));

// --- seed animation clips from packs (same index seedClips expects) ---
const { seedClips, placeClips, makeWorld, makePlayer, spawnPose, NODE } = await import(path.join(www, 'player.js'));
const { makeBot } = await import(path.join(www, 'bot.js'));

const clipIndex = readJson(path.join(www, 'clips/all.json'));
const packCount = clipIndex.parts;
const { gunzipSync } = await import('node:zlib');
const packs = [];
for (let i = 0; i < packCount; i++) {
  const buf = fs.readFileSync(path.join(www, `clips/pack-${i}.bin`));
  const raw = buf[0] === 31 && buf[1] === 139 ? gunzipSync(buf) : buf;
  packs.push(raw.buffer.slice(raw.byteOffset, raw.byteOffset + raw.byteLength));
}
seedClips(clipIndex.at, packs);

const moves = readJson(path.join(www, 'moves.json'));
const templates = readJson(path.join(www, 'templates.json'));
const { makePrims, seedModels } = await import(path.join(www, 'prims.js'));
{
  const models = {};
  for (const f of fs.readdirSync(path.join(www, 'models'))) {
    if (f.endsWith('.json')) models[f.replace(/\.json$/, '')] = readJson(path.join(www, 'models', f));
  }
  seedModels(models);
}
const placed = placeClips(moves);
await new Promise((r) => setTimeout(r, 50));
const animTotal = Object.values(moves.anims).length;
const animReady = Object.values(moves.anims).filter((a) => a.clip).length;
console.log(`clips: placed=${placed}/${animTotal} ready=${animReady}`);

const levelIndex = new Map(readJson(path.join(www, 'levels/index.json')).map((l) => [l.name, l]));

function buildLevel(name) {
  const raw = readJson(path.join(www, `levels/${name}.json`));
  const main = raw.layers.find((l) => l.factor === 1) || raw.layers[raw.layers.length - 1];
  const idx = levelIndex.get(name) || {};
  const m = {
    main: { items: main.items },
    models: raw.models,
    movers: raw.movers || [],
    tricks: raw.tricks || [],
    info: { mode: idx.mode || 'STORY', stat: idx.stat || {} },
    name: raw.name,
  };
  return { m, raw };
}

async function runLevel(name, botOpts, { maxFrames = 60 * 180, reviveOnDeath = false, startDelayBot = 0 } = {}) {
  const { m, raw } = buildLevel(name);
  const world = makeWorld(m);
  world.prims = await makePrims(raw, () => moves);
  const bonusTotal = world.items.filter((i) => i.type === 0).length;
  const coinTotal = world.items.filter((i) => i.type === 1).length;
  const trickTotal = world.areas.filter((a) => a.type === 'Trick' && a.on).length;
  const goalX = world.finish.length ? Math.min(...world.finish.map((t) => t.x + (t.w || 0) / 2)) : world.box.x1;

  const player = makePlayer(moves, world, { name: 'Player', ai: 0, trick: true, templates });
  const cands = world.candidates();
  const spawn = cands.find((c) => c.birth) || cands[0];
  if (!spawn) return { name, error: 'no spawn' };
  const pose = spawnPose(spawn);
  player.setSpawn(spawn.x, spawn.y, !!spawn.birth);
  if (!player.play(pose.name, pose.first, pose.sign)) return { name, error: `play failed ${pose.name}` };

  const bot = makeBot(player, world, {
    goalX,
    snapshot: () => player.snapshot(),
    restore: (s) => player.restore(s),
    ...botOpts,
  });

  let deaths = 0;
  let firstDeathAt = null;
  let frames = 0;
  const t0 = Date.now();
  for (; frames < maxFrames; frames++) {
    bot.step();
    try { world.prims.step(); } catch {}
    const st = player.st;
    if (st.win) { frames++; break; }
    if (st.dead && st.deadIn <= 0) {
      deaths++;
      if (firstDeathAt === null) firstDeathAt = { frame: frames, x: Math.round(player.node(NODE.com)[0]), anim: st.name, reason: st.deathReason };
      if (!reviveOnDeath) { frames++; break; }
      // revive at last checkpoint spawn like the live game respawn (approx: nearest spawn behind)
      const behind = [...world.spawns].filter((s) => s.x <= player.node(NODE.com)[0] + 400).pop() || spawn;
      const p2 = spawnPose(behind);
      bot.reset();
      player.revive(behind.x, behind.y, p2.name, p2.first, p2.sign, true);
      bot.milestone();
    }
  }
  const st = player.st;
  return {
    name,
    win: !!st.win,
    deadStopped: deaths > 0 && !reviveOnDeath,
    deaths,
    firstDeathAt,
    frames,
    seconds: +(frames / 60).toFixed(1),
    bonus: `${st.bonus.size}/${bonusTotal}`,
    missedBonus: world.items.filter((i) => i.type === 0 && !st.bonus.has(i)).map((i) => [Math.round(i.x), Math.round(i.y)]),
    missedTricks: world.areas.filter((a) => a.type === 'Trick' && a.on && !st.tricks.has(a)).map((a) => [Math.round(a.x + a.w / 2), Math.round(a.y + a.h / 2)]),
    tricks: `${st.tricks.size}/${trickTotal}`,
    coins: `${st.coins.size}/${coinTotal}`,
    stats: bot.stats,
    ms: Date.now() - t0,
  };
}

// Mirrors the menu's "Legit Pro" preset (see vector-bot-menu.js PRESETS.pro).
const LEGIT_PRO = { budget: 0, aim: true, ride: true, detour: true, tries: 20, depth: 26, commit: 5, chaseCap: 5400, retries: 8, patience: 900 };
const SHIPPED_LIVE = { tries: 14, depth: 22, commit: 5 }; // defaults: budget 400, aim/ride/detour off

const args = process.argv.slice(2);
const presetName = args.find((a) => a.startsWith('--preset='))?.slice(9) || 'pro';
const preset = presetName === 'shipped' ? SHIPPED_LIVE : LEGIT_PRO;
const revive = args.includes('--revive');
let levels = args.filter((a) => !a.startsWith('--'));
if (!levels.length) levels = ['DOWNTOWN_STORY_01', 'DOWNTOWN_STORY_02', 'DOWNTOWN_STORY_03'];
try { presetName; } catch {}
const opts = { ...preset };
for (const a of args) {
  const mm = a.match(/^--(tries|depth|commit|grain|budget|retries|chaseCap|mark|keep|patience)=(\d+)$/);
  if (mm) opts[mm[1]] = +mm[2];
  if (a === '--no-aim') opts.aim = false;
  if (a === '--no-detour') opts.detour = false;
  if (a === '--no-ride') opts.ride = false;
}
console.log('preset', presetName, opts, 'reviveOnDeath=', revive);
for (const lv of levels) {
  try {
    const r = await runLevel(lv, opts, { reviveOnDeath: revive });
    console.log(JSON.stringify(r));
  } catch (e) {
    console.log(JSON.stringify({ name: lv, error: String(e && e.stack || e).slice(0, 500) }));
  }
}
