// Run with node --test patches/src/test/js/aethric-xpregion.test.cjs
// XP Region: Auto Battle farms inside a chosen region (or the best one for the hero's tier).
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element, avalonSource, runInNewContext, plain } = require('./aethric-quest-harness.cjs');

// Hero tier 2 at (0, 0). Regions: low (T1) at 0..20, lagoon (T2) at 100..140, bridge (T2) at 300..340,
// cradle (T3) at 500..540; all y 0..20.
function xpGame(opts = {}) {
    const g = questGame(opts.storage);
    const { window, api } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.teleportToMobs = false; // these cases check the walking behavior
    window.autoBattleQuestOnly = false;
    window.currentUser.tier = 2;
    const regions = {
        low: { uuid: 'low', name: 'Low Fields', tier: 1, b: { left: 0, right: 20, top: 0, bottom: 20 } },
        lagoon: { uuid: 'lagoon', name: 'Fen Lagoon', tier: 2, b: { left: 100, right: 140, top: 0, bottom: 20 } },
        bridge: { uuid: 'bridge', name: 'The Great Bridge', tier: 2, b: { left: 300, right: 340, top: 0, bottom: 20 } },
        cradle: { uuid: 'cradle', name: "Valhalla's Cradle", tier: 3, b: { left: 500, right: 540, top: 0, bottom: 20 } }
    };
    g.regions = regions;
    api.regions = () => Object.values(regions).map(r => ({ uuid: r.uuid, name: r.name, tier: r.tier }));
    api.regionBounds = uuid => (regions[uuid] ? [Object.assign({}, regions[uuid].b)] : []);
    api.regionCenter = uuid => (regions[uuid] ? { x: (regions[uuid].b.left + regions[uuid].b.right) / 2, y: 10 } : null);
    let mobs = [];
    g.setMobs = next => {
        mobs = next;
        g.bar.replaceChildren();
        for (const m of next) g.bar.appendChild(Object.assign(element(), { id: m.id }));
    };
    api.mobs = () => mobs;
    api.mob = id => { const m = mobs.find(x => x.id === id); return m ? { x: m.x, y: m.y } : null; };
    api.engage = (id, ok, fail) => { g.calls.push(['engage', id]); api.lastEngage = { id, ok, fail }; };
    g.battle = async (ticks, step = 1000) => {
        for (let i = 0; i < ticks; i++) { g.clock.now += step; window.battleTick(); await g.flush(); }
    };
    g.engaged = () => g.calls.filter(c => c[0] === 'engage').map(c => c[1]);
    g.teleports = () => g.calls.filter(c => c[0] === 'tp').map(c => [c[1], c[2]]);
    g.walks = () => g.calls.filter(c => c[0] === 'walk').map(c => [c[1], c[2]]);
    return g;
}

const mob = (id, x, y) => ({ id, x, y, type_id: 'm-' + id, name: 'Mob ' + id });

test('xp region: the hero outside it goes there and fights only mobs inside it', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    g.setMobs([mob('near', 1, 0)]);
    await g.battle(2);
    assert.deepEqual(g.engaged(), [], 'the mob next to him is outside the region');
    assert.deepEqual(g.teleports()[0], [120, 10]);
    g.setMobs([mob('out', 99, 10), mob('in', 121, 10)]);
    await g.battle(3);
    assert.deepEqual(g.engaged(), ['in']);
});

test('xp region: with nothing to fight inside it, the hero patrols the region and rescans', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    await g.battle(2);
    await g.battle(20);
    const walks = g.walks();
    assert.ok(walks.length >= 2, walks.length + ' patrol walks');
    for (const [x, y] of walks) assert.ok(x >= 100 && x <= 140 && y >= 0 && y <= 20, 'inside: ' + x + ',' + y);
    assert.ok(g.calls.some(c => c[0] === 'scan'), 'rescans while patrolling');
});

test('xp region: Teleport off walks to the region instead', async () => {
    const g = xpGame();
    g.window.autoQuestTeleport = false;
    g.window.xpRegion = 'lagoon';
    await g.battle(3);
    assert.deepEqual(g.teleports(), []);
    assert.ok(g.walks().length >= 1);
});

test('best for my tier picks the nearest region of the hero tier and moves up with it', async () => {
    const g = xpGame();
    g.window.xpRegion = 'auto';
    await g.battle(2);
    assert.deepEqual(g.teleports()[0], [120, 10], 'lagoon: tier 2 and nearer than the bridge');
    g.window.currentUser.tier = 3;
    g.moveHero(120, 10);
    await g.battle(3);
    assert.deepEqual(g.teleports().pop(), [520, 10], 'cradle once he is tier 3');
    g.window.currentUser.tier = 9;
    await g.battle(3);
    assert.deepEqual(g.teleports().pop(), [520, 10], 'highest tier below his when none matches');
});

test('one tier up picks the nearest region one tier above the hero and moves up with him', async () => {
    const g = xpGame();
    g.window.xpRegion = 'up';
    g.window.currentUser.tier = 1;
    await g.battle(2);
    assert.deepEqual(g.teleports()[0], [120, 10], 'lagoon: tier 2 and nearer than the bridge');
    g.window.currentUser.tier = 2;
    g.moveHero(120, 10);
    await g.battle(3);
    assert.deepEqual(g.teleports().pop(), [520, 10], 'cradle (T3) once he is tier 2');
    g.window.currentUser.tier = 3;
    g.moveHero(0, 0);
    await g.battle(3);
    assert.deepEqual(g.teleports().pop(), [520, 10], 'no tier 4 region: the highest there is');
});

test('one tier up farms the hero\'s own tier for 30 minutes when most mobs there were fled from', async () => {
    const g = xpGame();
    g.window.xpRegion = 'up';
    await g.battle(2);
    assert.deepEqual(g.teleports()[0], [520, 10], 'cradle (T3) for a tier 2 hero');
    g.setMobs([mob('a', 510, 5), mob('b', 515, 6), mob('c', 525, 7), mob('d', 530, 8)]);
    g.bar.replaceChildren();
    g.window.battleToIgnore = ['a', 'b', 'c', 'd'].map(uuid => ({ uuid, timestamp: g.clock.now }));
    await g.battle(70);
    assert.match(g.toast.textContent, /^XP Region: fled from most fights in Valhalla's Cradle; farming tier 2 for 30 minutes/);
    assert.ok(g.teleports().some(([x]) => x === 120 || x === 320), 'moved to a tier 2 region');
    assert.ok(!g.teleports().some(([x]) => x === 10), 'not two tiers down');
});

test('one tier up is saved with the profile', () => {
    const storage = {};
    const g = xpGame({ storage });
    g.window.xpRegion = 'up';
    g.window.saveProfile();
    assert.equal(xpGame({ storage }).window.xpRegion, 'up');
});

test('an unreachable region is skipped for a while with a message', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    g.api.teleportTo = loc => { g.calls.push(['tp-refused', loc.x, loc.y]); return false; };
    await g.battle(5);
    assert.match(g.toast.textContent, /^XP Region: cannot reach Fen Lagoon/);
    const tries = g.calls.filter(c => c[0] === 'tp-refused').length;
    await g.battle(60);
    assert.equal(g.calls.filter(c => c[0] === 'tp-refused').length, tries, 'no retry storm');
});

test('target mobs win over the xp region', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    g.window.autoBattleTargets = [{ typeId: 'm-near', name: 'Mob near' }];
    g.setMobs([mob('near', 1, 0)]);
    await g.battle(2);
    assert.deepEqual(g.engaged(), ['near']);
    assert.deepEqual(g.teleports(), []);
});

test('a mob the game refuses a path to is skipped at once, not after the 30 s walk timeout', async () => {
    const g = xpGame();
    g.setMobs([mob('water', 5, 0), mob('land', 8, 0)]);
    g.api.walkResult = loc => loc.x !== 5;
    await g.battle(3);
    assert.ok(g.walks().some(([x]) => x === 8), 'went for the reachable mob within seconds');
});

test('a walk the game accepts but never starts: fight from close by, skip a far mob', async () => {
    const g = xpGame();
    g.api.walkInstant = false; // accepted, but the hero stays put (mob on a blocked tile)
    g.setMobs([mob('close', 3, 0)]);
    await g.battle(4);
    assert.deepEqual(g.engaged(), ['close'], 'within 4 tiles: engage from here, the server allows it');
    const h = xpGame();
    h.api.walkInstant = false;
    h.setMobs([mob('far', 10, 0), mob('next', 12, 2)]);
    await h.battle(6);
    assert.ok(h.walks().some(([x]) => x === 12), 'the far mob was given up within seconds');
    assert.deepEqual(h.engaged(), []);
});

test('xp region setting is saved, and the Automation tab lists enterable regions by tier', () => {
    const storage = {};
    const g = xpGame({ storage });
    const tab = g.window.__qm.buildAutomationTab();
    const row = tab.children.find(r => r.children && r.children[0] && r.children[0].children &&
        r.children[0].children[0] && r.children[0].children[0].textContent === 'XP Region');
    assert.ok(row, 'XP Region row');
    const btn = row.children[1];
    const seen = [btn.textContent];
    for (let i = 0; i < 7; i++) { btn.click(); seen.push(btn.textContent); }
    assert.deepEqual(seen.slice(0, 6), ['Off', 'Best for my tier', 'One tier up', 'Fen Lagoon (T2)', 'The Great Bridge (T2)', 'Low Fields (T1)']);
    assert.equal(seen[6], 'Off', 'tier 3 region not offered to a tier 2 hero by name');
    assert.equal(seen[7], 'Best for my tier');
    assert.equal(g.window.xpRegion, 'auto');
    const next = xpGame({ storage });
    assert.equal(next.window.xpRegion, 'auto');
});

test('the map bridge lists regions with their tier and localized name', () => {
    const bridge = avalonSource.match(/    const gigaNode = id =>[\s\S]*?window\.gigaSceneApi = \{[\s\S]*?\n            \};/)[0];
    const T = {
        lagoon: { type: 'region', name: 'Fen Lagoon', tier: 2, bounds: [{ left: 1, right: 2, top: 1, bottom: 2 }] },
        nob: { type: 'region', name: 'Dungeons' },
        loton: { type: 'town', name: 'Loton', tier: 1, worldmap_tile: { x: 1, y: 1 } }
    };
    const context = { window: { app: { $t: k => (k === 'Fen Lagoon' ? 'Laguna' : k) } }, gigaSelf: { populations: {} }, T,
        W: { metaHints: [] }, xi: () => true, Ks: () => {}, j: {}, se: () => 0, pt: () => false, si: () => false, vh: 10 };
    runInNewContext(bridge, context);
    assert.deepEqual(plain(context.window.gigaSceneApi.regions()), [{ uuid: 'lagoon', name: 'Laguna', tier: 2 }]);
});

// ---- Fight range: the game's own tap range (interactionrange + view_distance / 50) ----------

test('auto battle fights a mob inside the game tap range from where it stands', async () => {
    const g = xpGame();
    g.api.fightRange = () => 23;
    g.setMobs([mob('far', 15, 0)]);
    await g.battle(2);
    assert.deepEqual(g.engaged(), ['far']);
    assert.deepEqual(g.walks(), [], 'no walking needed within 23 tiles');
});

test('outside the tap range (or without it) the hero walks up first', async () => {
    const g = xpGame();
    g.api.fightRange = () => 23;
    g.api.walkInstant = false;
    g.setMobs([mob('distant', 30, 0)]);
    await g.battle(1);
    assert.deepEqual(g.engaged(), []);
    assert.deepEqual(g.walks()[0], [30, 0]);
    const h = xpGame();
    h.api.walkInstant = false;
    h.setMobs([mob('m', 15, 0)]);
    await h.battle(1);
    assert.deepEqual(h.engaged(), [], 'no fightRange from the map: old walk-up behaviour');
});

test('region hunts and Auto Quests engage from the tap range too', async () => {
    const g = xpGame();
    g.api.fightRange = () => 23;
    g.window.autoBattleTargets = [{ typeId: 'm-w', name: 'Wolf' }];
    g.responses['GET codex'] = () => ({ success: true, result: [{ seeds_on: '' }] });
    g.setMobs([mob('w', 18, 0)]);
    await g.battle(3);
    assert.deepEqual(g.engaged(), ['w']);
    assert.deepEqual(g.walks(), []);
});

test('the map bridge reports each mob marker tap range', () => {
    const bridge = avalonSource.match(/    const gigaNode = id =>[\s\S]*?window\.gigaSceneApi = \{[\s\S]*?\n            \};/)[0];
    const node = { entity: { battlespec: 'monster', location: [0, 0] }, getInteractionRange: () => 23 };
    const context = { window: { app: { $t: k => k } }, gigaSelf: { populations: { monsters: { nodes: { m1: node } }, bosses: { nodes: {} } } },
        T: {}, W: { metaHints: [] }, xi: () => true, Ks: () => {}, j: {}, se: () => 0, pt: () => false, si: () => false, vh: 10 };
    runInNewContext(bridge, context);
    assert.equal(context.window.gigaSceneApi.fightRange('m1'), 23);
    assert.equal(context.window.gigaSceneApi.fightRange('gone'), 0);
});

test('a teleport the game ignores once (leaving a town) is retried before the region is skipped', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    const tp = g.api.teleportTo;
    let ignored = 0;
    g.api.teleportTo = loc => {
        if (ignored < 2) { ignored++; g.calls.push(['tp-ignored', loc.x, loc.y]); return true; } // accepted, hero not moved
        return tp(loc);
    };
    await g.battle(25);
    assert.equal(ignored, 2);
    assert.deepEqual(g.teleports()[0], [120, 10], 'third try moved him');
    assert.ok(!/cannot reach/.test(g.toast.textContent), 'not skipped');
});

test('xp region waits while the hero is inside a town', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    g.window.gigaTownApi = { uuid: () => 'loton', loaded: () => true, shops: () => [], leave() {} };
    await g.battle(10);
    assert.deepEqual(g.teleports(), []);
    g.window.gigaTownApi = null;
    await g.battle(2);
    assert.deepEqual(g.teleports()[0], [120, 10]);
});

test('teleports the game undoes: XP Region walks there instead of skipping the region', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    g.api.teleportTo = loc => { g.calls.push(['tp-undone', loc.x, loc.y]); return true; }; // accepted, hero stays put
    await g.battle(30);
    assert.ok(g.walks().some(([x]) => x >= 100), 'walked towards the region');
    assert.ok(!/cannot reach/.test(g.toast.textContent), 'region not skipped');
    assert.ok(g.calls.filter(c => c[0] === 'tp-undone').length <= 3, 'no more teleports once walking');
});

test('when neither teleport nor walking moves the hero, XP Region says so once and pauses', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    g.api.teleportTo = loc => { g.calls.push(['tp-undone', loc.x, loc.y]); return true; };
    g.api.walkInstant = false; // walks accepted but the hero never moves
    await g.battle(60);
    assert.match(g.toast.textContent, /^Movement seems stuck/);
    const actions = g.calls.length;
    await g.battle(120);
    assert.ok(g.calls.filter((c, i) => i >= actions && (c[0] === 'walk' || c[0] === 'tp-undone')).length <= 3, 'paused, no storm');
});

// ---- Regions the hero cannot reach (seen live: Forgotten Isle, an island the server refuses) -----

// The fen lagoon refuses the hero: teleports there are undone and there is no walking path (a walk
// anywhere far is refused, as across water); short steps around the hero still work.
function refuseLagoon(g) {
    const inLagoon = loc => loc.x >= 100 && loc.x <= 140;
    const tp = g.api.teleportTo, walk = g.api.walkTo;
    g.api.teleportTo = loc => (inLagoon(loc) ? (g.calls.push(['tp-undone', loc.x, loc.y]), true) : tp(loc));
    g.api.walkTo = loc => {
        const me = g.api.origin();
        if (Math.hypot(loc.x - me.x, loc.y - me.y) > 10) { g.calls.push(['walk-refused', loc.x, loc.y]); return false; }
        return walk(loc);
    };
}

test('a region with no way in is skipped as unreachable, not as a stuck map, and Best for my tier goes elsewhere', async () => {
    const g = xpGame();
    g.window.xpRegion = 'auto';
    refuseLagoon(g);
    await g.battle(40);
    assert.ok(!/Movement seems stuck/.test(g.toast.textContent), g.toast.textContent);
    assert.ok(g.teleports().some(([x]) => x === 320), 'went to The Great Bridge (the other tier 2 region)');
});

test('an unreachable region is remembered after a reload: an hour, then 3 days after a second failure', async () => {
    const storage = {};
    const g = xpGame({ storage });
    g.window.xpRegion = 'auto';
    refuseLagoon(g);
    await g.battle(40);
    const next = xpGame({ storage });
    next.window.xpRegion = 'auto';
    await next.battle(2);
    assert.deepEqual(next.teleports()[0], [320, 10], 'straight to the bridge after the reload');
    // An hour later the lagoon is tried again and fails again: now it is skipped for 3 days.
    const later = xpGame({ storage });
    later.clock.now = next.clock.now + 61 * 60000;
    later.window.xpRegion = 'auto';
    refuseLagoon(later);
    await later.battle(40);
    assert.match(later.toast.textContent + ' ' + later.calls.filter(c => c[0] === 'toast').map(c => c[1]).join(' '), /3 days|Great Bridge|cannot reach/);
    const stored = JSON.parse(storage.gigaXpUnreachable).lagoon;
    assert.equal(stored.n, 2);
    assert.ok(stored.until - later.clock.now > 2 * 24 * 3600000, 'skipped for days');
});

test('a region the hero reaches is no longer remembered as unreachable', async () => {
    const storage = { gigaXpUnreachable: JSON.stringify({ lagoon: { n: 1, at: 1, until: 2 } }) };
    const g = xpGame({ storage });
    g.window.xpRegion = 'lagoon';
    await g.battle(4);
    assert.ok(!JSON.parse(storage.gigaXpUnreachable || '{}').lagoon);
});

// Seen live (Northern Reaches): Teleport To Mobs left the hero just outside the region he was
// fighting in, every teleport back was followed by the next fight near the same spot (so it looked
// undone), and walking stalled there: the region was marked unreachable for an hour, then 3 days.
test('a region the hero was just inside is never marked unreachable: a failed trip back only skips it for 5 minutes', async () => {
    const storage = {};
    const g = xpGame({ storage });
    g.window.xpRegion = 'lagoon';
    g.moveHero(120, 10);
    await g.battle(4); // patrolling inside
    g.moveHero(145, 25); // a fight left him just outside
    refuseLagoon(g);
    await g.battle(60);
    assert.ok(!JSON.parse(storage.gigaXpUnreachable || '{}').lagoon, 'not stored: ' + storage.gigaXpUnreachable);
    assert.doesNotMatch(g.toast.textContent, /an hour|3 days/);
    // A reload: still not remembered, the lagoon is tried again at once.
    const next = xpGame({ storage });
    next.window.xpRegion = 'lagoon';
    await next.battle(2);
    assert.deepEqual(next.teleports()[0], [120, 10]);
});

test('a region reached within the last 6 hours stays reachable after a reload', async () => {
    const storage = {};
    const g = xpGame({ storage });
    g.window.xpRegion = 'lagoon';
    g.moveHero(120, 10);
    await g.battle(4);
    const next = xpGame({ storage });
    next.clock.now = g.clock.now + 2 * 3600000;
    next.window.xpRegion = 'lagoon';
    next.moveHero(0, 0);
    refuseLagoon(next);
    await next.battle(60);
    assert.ok(!JSON.parse(storage.gigaXpUnreachable || '{}').lagoon, 'not stored: ' + storage.gigaXpUnreachable);
});

test('a walk towards the region that gets part of the way and stalls is not proof it is unreachable', async () => {
    const storage = {};
    const g = xpGame({ storage });
    g.window.xpRegion = 'lagoon';
    g.window.autoQuestTeleport = false;
    const walk = g.api.walkTo;
    g.api.walkTo = loc => (g.api.origin().x >= 60 ? false : walk({ x: Math.min(loc.x, 60), y: loc.y })); // stops at 60
    await g.battle(60);
    assert.ok(!JSON.parse(storage.gigaXpUnreachable || '{}').lagoon, 'not stored: ' + storage.gigaXpUnreachable);
    assert.match(g.toast.textContent, /5 minutes/);
});

// ---- Best for my tier steps down when Auto Exit has fled from most mobs there ----------------

test('best for my tier drops a tier when most mobs there were fled from and nothing is left to fight', async () => {
    const g = xpGame();
    g.window.xpRegion = 'auto';
    g.window.currentUser.tier = 3;
    await g.battle(2);
    assert.deepEqual(g.teleports()[0], [520, 10], 'cradle (T3) first');
    // Every mob in the cradle is on Auto Exit's ignore list: the right bar stays empty.
    g.setMobs([mob('a', 510, 5), mob('b', 515, 6), mob('c', 525, 7), mob('d', 530, 8)]);
    g.bar.replaceChildren();
    g.window.battleToIgnore = ['a', 'b', 'c', 'd'].map(uuid => ({ uuid, timestamp: g.clock.now }));
    await g.battle(70);
    assert.match(g.toast.textContent, /^XP Region: fled from most fights in Valhalla's Cradle; farming tier 2 for 30 minutes/);
    assert.ok(g.teleports().some(([x]) => x === 120 || x === 320), 'moved to a tier 2 region');
    // After 30 minutes it tries its own tier again.
    g.teleports().length = 0;
    const before = g.calls.length;
    g.moveHero(120, 10);
    g.window.battleToIgnore = [];
    await g.battle(31 * 60, 1000);
    assert.ok(g.calls.slice(before).some(c => c[0] === 'tp' && c[1] === 520), 'back to tier 3 later');
});

test('a region with only one mob fled from does not step down a tier, and a chosen region is never left', async () => {
    const g = xpGame();
    g.window.xpRegion = 'auto';
    g.window.currentUser.tier = 3;
    await g.battle(2);
    g.setMobs([mob('a', 510, 5), mob('b', 515, 6), mob('c', 525, 7)]);
    g.bar.replaceChildren();
    g.window.battleToIgnore = [{ uuid: 'a', timestamp: g.clock.now }];
    await g.battle(70);
    assert.doesNotMatch(g.toast.textContent, /fled from most fights/, 'only one of three was fled from');

    const h = xpGame();
    h.window.xpRegion = 'cradle';
    h.window.currentUser.tier = 3;
    await h.battle(2);
    h.setMobs([mob('a', 510, 5), mob('b', 515, 6), mob('c', 525, 7)]);
    h.bar.replaceChildren();
    h.window.battleToIgnore = ['a', 'b', 'c'].map(uuid => ({ uuid, timestamp: h.clock.now }));
    await h.battle(70);
    assert.ok(!h.teleports().some(([x]) => x !== 520), 'stays in the region the player chose');
});

test('best for my tier leaves a region with no monsters for another one of the same tier', async () => {
    const g = xpGame();
    g.window.xpRegion = 'auto';
    await g.battle(2);
    assert.deepEqual(g.teleports()[0], [120, 10], 'lagoon first');
    g.setMobs([]); // nothing spawns there
    await g.battle(75);
    assert.match(g.toast.textContent, /^XP Region: no monsters in Fen Lagoon; trying another region/);
    assert.ok(g.teleports().some(([x]) => x === 320), 'moved to the bridge (also T2)');
});

test('teleports that work but are followed by refill trips never count as unreachable', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    for (let trip = 0; trip < 4; trip++) {
        await g.battle(2);                       // teleported into the lagoon
        g.moveHero(0, 0);                        // a refill trip takes him home
        g.window.gigaRefillActive = true;
        await g.battle(3);
        g.window.gigaRefillActive = false;
        await g.battle(8);
    }
    assert.doesNotMatch(g.toast.textContent || '', /cannot reach|Movement seems stuck/);
    assert.equal(g.walks().filter(([x]) => x < 100).length, 0, 'never fell back to walking across the map');
    assert.ok(g.teleports().filter(([x]) => x === 120).length >= 4);
});

test('a teleport from the Teleport tab (or a tap on the map) holds XP Region for 10 minutes', async () => {
    // Seen live: a Teleport tab jump was undone within seconds by XP Region travelling back.
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    g.window.gigaManualMoveAt = g.clock.now; // what the Teleport tab and the map tap set
    g.setMobs([mob('near', 1, 0)]);
    await g.battle(3);
    assert.deepEqual(g.teleports(), [], 'stays where the player went');
    assert.deepEqual(g.engaged(), ['near'], 'and fights there');
    g.clock.now += 10 * 60000;
    g.setMobs([]);
    await g.battle(3);
    assert.deepEqual(g.teleports()[0], [120, 10], 'back to the region afterwards');
});

test('the Teleport tab and the map tap mark a manual move', () => {
    const { quick, avalonSource } = require('./aethric-quest-harness.cjs');
    const tab = quick.split('function buildTeleportTab(')[1].split('\n    function ')[0];
    assert.match(tab, /noteManualMove\(\)/);
    assert.match(quick, /function noteManualMove\(\) \{ window\.gigaManualMoveAt = Date\.now\(\); \}/);
    assert.match(avalonSource, /mapClicked\(e, t = !1\) \{[\s\S]{0,400}gigaManualMoveAt = Date\.now\(\)/);
});

test('the manual-move hold also stops hunts (Target Mobs, guild hunt) from teleporting the hero away', async () => {
    const g = xpGame();
    g.window.autoBattleTargets = [{ typeId: 'm-far', name: 'Far Mob' }];
    g.api.questCodexLocations = null;
    g.responses['GET codex'] = { success: true, result: [{ uuid: 'm-far', seeds_on: 'Fen Lagoon' }] };
    g.api.regionsNamed = names => (names || []).map(n => ({ 'Fen Lagoon': 'lagoon' })[n]).filter(Boolean);
    g.window.gigaManualMoveAt = g.clock.now;
    g.setMobs([mob('near', 1, 0)]);
    await g.battle(8);
    assert.deepEqual(g.teleports(), [], 'no hunt travel during the hold');
});

// Seen live (and in every play test today): Best for my tier kept going back to Myrkheim Descent,
// a region with no monsters at all, patrolling it empty for a minute each time: its 30-minute skip
// lived in memory only, so a reload forgot it.
test('a region found empty stays skipped after a reload; found empty twice, for a day', async () => {
    const storage = {};
    const g = xpGame({ storage });
    g.window.xpRegion = 'auto';
    await g.battle(2);
    assert.deepEqual(g.teleports()[0], [120, 10], 'lagoon first');
    g.setMobs([]);
    await g.battle(75);
    assert.match(g.toast.textContent, /no monsters in Fen Lagoon/);
    const t1 = g.clock.now;

    const h = xpGame({ storage }); // reload
    h.clock.now = t1 + 60000;
    h.window.xpRegion = 'auto';
    await h.battle(2);
    assert.deepEqual(h.teleports()[0], [320, 10], 'the bridge: the lagoon is still skipped');

    const k = xpGame({ storage }); // much later: the lagoon gets another chance, and is empty again
    k.clock.now = t1 + 31 * 60000;
    k.window.xpRegion = 'auto';
    await k.battle(2);
    assert.deepEqual(k.teleports()[0], [120, 10]);
    k.setMobs([]);
    await k.battle(75);
    assert.match(k.toast.textContent, /no monsters in Fen Lagoon again; skipping it for a day/);

    const m = xpGame({ storage });
    m.clock.now = k.clock.now + 12 * 3600000;
    m.window.xpRegion = 'auto';
    await m.battle(2);
    assert.deepEqual(m.teleports()[0], [320, 10], 'still skipped 12 h later');
});

test('a remembered region that has monsters again is forgotten as empty', async () => {
    const storage = { gigaXpEmpty: JSON.stringify({ lagoon: { n: 1, at: 0, until: 0 } }) };
    const g = xpGame({ storage });
    g.window.xpRegion = 'auto';
    g.clock.now = 40 * 60000;
    await g.battle(2);
    g.setMobs([mob('a', 110, 5), mob('b', 115, 6), mob('c', 125, 7)]);
    await g.battle(3);
    assert.equal(JSON.parse(storage.gigaXpEmpty).lagoon, undefined);
});

// Seen live (tier 7, Valhalla Bay): five monsters there and every one filtered out (two Arisen, a
// losing kind, one on Auto Exit's list, one below the level window). Nobody killed them, so the
// server kept sending the same five and the hero walked between two tiles for 10+ minutes.
test('best for my tier leaves a region whose monsters are all filtered out', async () => {
    const g = xpGame();
    g.window.xpRegion = 'auto';
    g.window.skipArisenMobs = true;
    await g.battle(2);
    assert.deepEqual(g.teleports()[0], [120, 10], 'lagoon first');
    g.setMobs(['a', 'b', 'c'].map((id, i) => Object.assign(mob(id, 110 + i, 5), { is_arisen: true })));
    await g.battle(75);
    assert.deepEqual(g.engaged(), []);
    assert.match(g.toast.textContent, /^XP Region: nothing to fight in Fen Lagoon; trying another region/);
    assert.ok(g.teleports().some(([x]) => x === 320), 'moved to the bridge (also T2)');
});

test('a region with a fight in the last minute is kept even when the mobs left were just fought', async () => {
    const g = xpGame();
    g.window.xpRegion = 'auto';
    g.api.fightRange = () => 23;
    await g.battle(2);
    for (let i = 0; i < 6; i++) { // a fight every 15 s for 90 s
        g.setMobs([mob('m' + i, g.hero().x, g.hero().y)]);
        await g.battle(1);
        assert.equal(g.engaged().pop(), 'm' + i);
        g.api.lastEngage.ok();
        await g.battle(14); // the fought mob stays on the map until it respawns
    }
    assert.doesNotMatch(g.toast.textContent || '', /nothing to fight|no monsters/);
    assert.ok(!g.teleports().some(([x]) => x !== 120), 'stays in the lagoon');
});

// Seen live: in the hold after a manual move (XP Region off works the same way) Auto Battle had
// nothing to fight and nothing refreshed the map (one populate a minute, from the game's own step
// throttle), so monsters that spawned around the hero never showed up.
test('with nothing to fight and no region to travel, auto battle keeps asking the map for monsters', async () => {
    const g = xpGame();
    g.window.xpRegion = 'off';
    await g.battle(30);
    const scans = g.calls.filter(c => c[0] === 'scan').length;
    assert.ok(scans >= 4 && scans <= 8, scans + ' scans in 30 s');
    assert.deepEqual(g.walks(), []);
    assert.deepEqual(g.teleports(), []);
    g.setMobs([mob('new', 1, 0)]);
    await g.battle(2);
    assert.deepEqual(g.engaged(), ['new']);
});

test('the manual-move hold keeps asking the map for monsters too', async () => {
    const g = xpGame();
    g.window.xpRegion = 'lagoon';
    g.window.gigaManualMoveAt = g.clock.now;
    await g.battle(30);
    assert.ok(g.calls.filter(c => c[0] === 'scan').length >= 4);
    assert.deepEqual(g.teleports(), []);
});


// ---- Region hops (2026-12-30, the player's mage on the bed) ----------------------------------
// Seen live: in Suddun Dunes the patrol's walks ended on the nearest walkable tile, just outside
// the region, and back inside: every re-entry restarted "a minute without a fight", so the hero
// patrolled an empty region for 20+ minutes (and very likely all night: no fight 00:42-07:02).
test('a patrol that keeps stepping just outside the region still leaves an empty region after a minute', async () => {
    const g = xpGame();
    g.window.xpRegion = 'auto';
    await g.battle(2);
    assert.deepEqual(g.teleports()[0], [120, 10], 'lagoon first');
    g.setMobs([]);
    let n = 0;
    const walk = g.api.walkTo;
    g.api.walkTo = loc => { n++; const r = walk(loc); if (n % 2) g.moveHero(141, 10); return r; }; // every other walk ends outside
    await g.battle(75);
    assert.match(g.toast.textContent, /no monsters in Fen Lagoon/);
});

// Seen live: with its own tier and the one below cleared, Best for my tier went down to tier 5
// (Suddun Dunes), where nothing passes a level-171 hero's level filter.
function tier3(storage) {
    const g = xpGame({ storage });
    g.window.currentUser.tier = 3;
    g.window.xpRegion = 'auto';
    return g;
}

test('best for my tier goes at most one tier down; with those cleared it waits where monsters come back first', async () => {
    const g = tier3({});
    const now = g.clock.now;
    g.storage.gigaXpEmpty = JSON.stringify({
        cradle: { n: 1, at: now - 20 * 60000, until: now + 10 * 60000 },
        lagoon: { n: 1, at: now - 25 * 60000, until: now + 5 * 60000 },
        bridge: { n: 1, at: now - 10 * 60000, until: now + 20 * 60000 }
    });
    g.setMobs([]);
    await g.battle(90);
    assert.ok(!g.teleports().some(([x]) => x <= 20), 'never to the tier-1 region: ' + JSON.stringify(g.teleports()));
    assert.deepEqual(g.teleports()[0], [120, 10], 'waits in the lagoon, the first to come back');
    assert.match(g.toast.textContent, /waiting in Fen Lagoon/);
    assert.ok(!/no monsters in Fen Lagoon/.test(g.toast.textContent));
    g.setMobs([mob('back', 110, 5)]);
    await g.battle(3);
    assert.deepEqual(g.engaged(), ['back'], 'fights as soon as they come back');
});

test('while waiting, a region that comes free is farmed at once', async () => {
    const g = tier3({});
    const now = g.clock.now;
    g.storage.gigaXpEmpty = JSON.stringify({
        cradle: { n: 1, at: now - 29 * 60000, until: now + 60000 },
        lagoon: { n: 1, at: now - 25 * 60000, until: now + 5 * 60000 },
        bridge: { n: 1, at: now - 10 * 60000, until: now + 20 * 60000 }
    });
    g.setMobs([]);
    await g.battle(10);
    assert.deepEqual(g.teleports()[0], [520, 10], 'waits in the cradle (comes back first)');
    await g.battle(60);
    assert.ok(g.teleports().filter(([x]) => x === 520).length >= 1);
    assert.ok(!g.teleports().some(([x]) => x <= 20));
});

// A farming region cleared twice within 3 days is not a region that never spawns: only regions
// never fought in lately get the day-long skip (Myrkheim Descent: no fight ever).
test('a region fought in lately is never skipped for a day for being found empty', async () => {
    const storage = {};
    const g = xpGame({ storage });
    g.window.xpRegion = 'auto';
    await g.battle(2);
    g.setMobs([mob('a', 110, 5)]);
    await g.battle(2);
    g.api.lastEngage.ok();
    await g.battle(2);
    g.setMobs([]);
    await g.battle(75);
    assert.match(g.toast.textContent, /no monsters in Fen Lagoon/);
    const k = xpGame({ storage });
    k.clock.now = g.clock.now + 31 * 60000;
    k.window.xpRegion = 'auto';
    await k.battle(2);
    k.setMobs([]);
    await k.battle(75);
    assert.match(k.toast.textContent, /no monsters in Fen Lagoon; trying another region/);
    assert.ok(JSON.parse(storage.gigaXpEmpty).lagoon.until - k.clock.now <= 30 * 60000, 'half an hour, not a day');
});

// ---- Deeper waves (the player's idea, 2026-12-30) -------------------------------------------
// With the level filter on, every tier 6-7 region kept getting cleared and the hero waited.
// When everything is cleared down to the filter, the next wave also fights monsters 20 levels
// further below (highest first); a new wave starts at the normal filter when regions refill.
function waveGame(opts = {}) {
    const g = xpGame(opts);
    g.window.xpRegion = 'auto';
    g.window.currentUser.level = 171;
    g.window.minBelow = 40;
    let all = [];
    const show = () => {
        const floor = 171 - (typeof g.window.gigaMinBelowNow === 'function' ? g.window.gigaMinBelowNow() : 40);
        g.bar.replaceChildren();
        for (const m of all) if (m.level >= floor) g.bar.appendChild(Object.assign(element(), { id: m.id }));
    };
    g.window.gigaScene = { refreshMobBar: show };
    g.setMapMobs = list => {
        all = list;
        g.api.mobs = () => all;
        g.api.mob = id => { const m = all.find(x => x.id === id); return m ? { x: m.x, y: m.y } : null; };
        show();
    };
    return g;
}
const lv = (id, x, level) => Object.assign(mob(id, x, 5), { level });

test('everything cleared down to the filter: the next wave fights 20 levels further down, highest first', async () => {
    const g = waveGame();
    g.setMapMobs([lv('a', 110, 125), lv('b', 115, 100), lv('c', 310, 120)]);
    await g.battle(400);
    assert.equal(g.window.gigaMinBelowNow(), 60, 'one step deeper');
    assert.equal(g.engaged()[0], 'a', 'the level-125 monster (46 below) first, not the 100 (71 below)');
    assert.ok(!g.engaged().includes('b'), 'the 71-below one is not in this wave');
});

test('a new wave starts at the normal filter when the first region refills', async () => {
    const g = waveGame();
    g.setMapMobs([lv('a', 110, 125), lv('c', 310, 120)]);
    await g.battle(400);
    assert.equal(g.window.gigaMinBelowNow(), 60);
    g.clock.now += 31 * 60000;
    await g.battle(5);
    assert.equal(g.window.gigaMinBelowNow(), 40, 'back to the normal filter');
    assert.match(g.toast.textContent, /new wave/i);
});

test('waves go at most 60 levels deeper than the filter, then wait', async () => {
    const g = waveGame();
    g.setMapMobs([lv('z', 110, 20)]); // 151 below: never in a wave
    await g.battle(900);
    assert.ok(g.window.gigaMinBelowNow() <= 100);
    assert.deepEqual(g.engaged(), []);
    assert.match(g.toast.textContent, /waiting in/);
});

test('Deeper Waves off: waits at the normal filter as before', async () => {
    const g = waveGame();
    g.window.xpDeeperWaves = false;
    g.setMapMobs([lv('a', 110, 125), lv('c', 310, 120)]);
    await g.battle(400);
    assert.equal(g.window.gigaMinBelowNow(), 40);
    assert.deepEqual(g.engaged(), []);
    assert.match(g.toast.textContent, /waiting in/);
});

test('the monster bar uses the wave floor, and Deeper Waves is saved with the profile', () => {
    assert.match(avalonSource, /gigaMinBelowNow/);
    const storage = {};
    const g = questGame(storage);
    assert.equal(g.window.xpDeeperWaves, true, 'on by default');
    g.window.xpDeeperWaves = false;
    g.window.saveProfile();
    assert.equal(questGame(storage).window.xpDeeperWaves, false);
});
