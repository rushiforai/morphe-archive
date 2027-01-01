// Run with node --test patches/src/test/js/aethric-targetmobs.test.cjs
// Target Mobs filter and region hunts for Auto Battle (Target Mobs and Quest Kills Only).
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, trackerSync, plain } = require('./aethric-quest-harness.cjs');

// Auto Battle on, Auto Quests off, hero at (0, 0) on the world map.
function huntGame(opts = {}) {
    const g = questGame(opts.storage);
    const { window, api, responses } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.autoBattleQuestOnly = false;
    let mobs = opts.mobs || [];
    g.setMobs = next => { mobs = next; };
    api.mobs = () => mobs;
    api.mob = id => { const m = mobs.find(x => x.id === id); return m ? { x: m.x, y: m.y } : null; };
    api.questNeeds = id => { const m = mobs.find(x => x.id === id); return !!(m && m.needsQuest); };
    api.engage = (id, ok, fail) => { g.calls.push(['engage', id]); api.lastEngage = { id, ok, fail }; };
    // Codex "Found in": wolves live in Region One (reg1, centre 15,35), rats in Region Two (reg2).
    responses['GET codex'] = params => ({ success: true, result: [{ uuid: params.entry,
        seeds_on: ({ wolf: 'Region One', rat: 'Region Two' })[params.entry] || '' }] });
    g.battle = async (ticks, step = 1000) => {
        for (let i = 0; i < ticks; i++) { g.clock.now += step; window.battleTick(); await g.flush(); }
    };
    g.engaged = () => g.calls.filter(c => c[0] === 'engage').map(c => c[1]);
    g.teleports = () => g.calls.filter(c => c[0] === 'tp').map(c => [c[1], c[2]]);
    return g;
}

const wolf = (id, x, y, extra) => Object.assign({ id, x, y, type_id: 'wolf', name: 'Wolf' }, extra);
const rat = (id, x, y, extra) => Object.assign({ id, x, y, type_id: 'rat', name: 'Rat' }, extra);

test('target mobs: Auto Battle fights only the selected monster type nearby', async () => {
    const g = huntGame({ mobs: [rat('r1', 1, 0), wolf('w1', 2, 0)] });
    g.window.autoBattleTargets = [{ typeId: 'wolf', name: 'Wolf' }];
    await g.battle(3);
    assert.deepEqual(g.engaged(), ['w1']);
});

test('target mobs: with none nearby the hunt goes to the codex regions and fights it there', async () => {
    const g = huntGame({ mobs: [rat('r1', 1, 0, { needsQuest: true })] });
    g.window.autoBattleTargets = [{ typeId: 'wolf', name: 'Wolf' }];
    await g.battle(4);
    assert.deepEqual(g.teleports()[0], [15, 35]);
    assert.deepEqual(g.engaged(), [], 'never the quest rat while targeting wolves');
    g.setMobs([rat('r2', 15, 36, { needsQuest: true }), wolf('w9', 16, 35)]);
    await g.battle(6);
    // Unanswered requests are retried after 5 s: only the wolf is ever asked for.
    assert.deepEqual([...new Set(g.engaged())], ['w9']);
});

test('target mobs: after the hunt fight it searches on, and clearing the list ends the hunt', async () => {
    const g = huntGame();
    const { window, api } = g;
    window.autoBattleTargets = [{ typeId: 'wolf', name: 'Wolf' }];
    await g.battle(4);
    g.setMobs([wolf('w9', 16, 35)]);
    await g.battle(3);
    assert.deepEqual(g.engaged(), ['w9']);
    api.lastEngage.ok();
    window.inBattle = true;
    await g.battle(2);
    window.inBattle = false;
    g.setMobs([]);
    await g.battle(3);
    window.autoBattleTargets = [];
    const before = g.calls.length;
    await g.battle(20);
    assert.equal(g.calls.filter((c, i) => i >= before && (c[0] === 'tp' || c[0] === 'walk' || c[0] === 'engage')).length, 0);
});

test('quest kills only hunts the quest monster in its regions', async () => {
    const g = huntGame();
    const { window, responses } = g;
    window.autoBattleQuestOnly = true;
    responses['POST tracker sync'] = trackerSync([{ uuid: 'q1', type_id: 'guild', name: 'Rat trouble',
        tasks: [{ key: 'monsters', subject_id: 'rat', progress: [1, 5], label: 'Kill: Rat' }] }]);
    await g.battle(6);
    assert.deepEqual(g.teleports()[0], [50, 60], 'Region Two centre');
    g.setMobs([wolf('w1', 50, 61), rat('r1', 51, 60)]);
    await g.battle(3);
    assert.deepEqual(g.engaged(), ['r1']);
});

test('quest kills only with no quest kills left waits and says so once', async () => {
    const g = huntGame();
    const { window, responses, toast } = g;
    window.autoBattleQuestOnly = true;
    responses['POST tracker sync'] = trackerSync([]);
    await g.battle(10);
    assert.equal(toast.textContent, 'No quest kills left');
    assert.deepEqual(g.teleports(), []);
});

test('a hunt that finds nothing in any region pauses with a message, then searches again', async () => {
    const g = huntGame();
    const { window, toast } = g;
    window.autoBattleTargets = [{ typeId: 'wolf', name: 'Wolf' }];
    await g.battle(15);
    assert.match(toast.textContent, /^No Wolf found in its regions/);
    const searched = g.teleports().length;
    assert.ok(searched >= 1);
    await g.battle(20);
    assert.equal(g.teleports().length, searched, 'paused');
    await g.battle(60);
    assert.ok(g.teleports().length > searched, 'searching again after the pause');
});

test('target list is saved and comes back after a reload', () => {
    const storage = {};
    const g = huntGame({ storage });
    g.window.autoBattleTargets = [{ typeId: 'wolf', name: 'Wolf' }];
    g.window.saveProfile();
    const next = huntGame({ storage });
    assert.deepEqual(plain(next.window.autoBattleTargets), [{ typeId: 'wolf', name: 'Wolf' }]);
});

const rowByLabel = (tab, label) => tab.children.find(row => row.children && row.children[0] && row.children[0].children &&
    row.children[0].children[0] && row.children[0].children[0].textContent === label);

test('filters tab lists the monsters on the map as targets and Clear empties the list', () => {
    const g = huntGame({ mobs: [rat('r1', 1, 0), rat('r2', 2, 0), wolf('w1', 3, 0)] });
    const { window, storage } = g;
    let tab = window.filtersTab();
    const ratRow = rowByLabel(tab, 'Rat');
    assert.ok(ratRow && rowByLabel(tab, 'Wolf'), 'one row per monster type');
    const input = ratRow.children[1].children[0];
    input.checked = true;
    input.change();
    assert.deepEqual(plain(window.autoBattleTargets), [{ typeId: 'rat', name: 'Rat' }]);
    assert.ok(JSON.parse(storage.gigaConfig).autoBattleTargets.length === 1, 'saved');
    tab = window.filtersTab();
    assert.ok(tab.children.some(c => c.textContent === 'Targeting: Rat'));
    const clear = tab.children.find(c => c.textContent === 'Clear Targets');
    clear.click();
    assert.deepEqual(plain(window.autoBattleTargets), []);
});
