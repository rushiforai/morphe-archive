// Run with node --test patches/src/test/js/aethric-story-dismantle.test.cjs
// Auto Quests: the story step "Dismantle items (N)" is done by dismantling the weakest spare gear.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame } = require('./aethric-quest-harness.cjs');

const gear = (uuid, tier, quality, extra) => Object.assign({ uuid, name: uuid, type: 'weapon', tier, quality, level: 1 }, extra);
const BAG = [gear('worn', 7, 'superior'), gear('old1', 1, 'poor'), gear('old2', 2, 'standard'), gear('old3', 3, 'standard'),
    gear('locked', 1, 'poor', { locked: true }), gear('fancy', 1, 'ornate'), { uuid: 'pot', name: 'Potion', type: 'useable', tier: 1 }];

function dismantleGame(hints, bag = BAG) {
    const g = questGame();
    const { window, responses, store } = g;
    window.SERVER_URI = 'https://srv';
    window.currentUser.tier = 7;
    window.currentUser.equipment = { weapon: { uuid: 'worn' } };
    g.bridge.storyStore.metaHints = hints;
    responses['GET https://srv/api/inventory/'] = () => ({ success: true, result: bag });
    g.dismantled = () => g.calls.filter(c => c[0] === 'post' && c[2] && c[2].action === 'dismantle').map(c => c[2].uuid);
    g.run = async () => { window.__qm.performStoryDismantle(g.bridge, g.bridge.storyStore, g.clock.now); for (let i = 0; i < 4; i++) await g.flush(); };
    return g;
}

const HINT = [{ quest_id: 'q', req_key: 'dismantleitems', hint_text: 'Dismantle items (2)', req_meta_hint: 2 }];

test('the story step "Dismantle items (2)" dismantles the two weakest unprotected spares', async () => {
    const g = dismantleGame(HINT);
    await g.run();
    assert.deepEqual(g.dismantled(), ['old1', 'old2']);
    assert.match(g.toast.textContent, /dismantled 2/);
    assert.ok(g.calls.some(c => c[0] === 'story'), 'the story is refreshed so the next step shows');
});

test('equipped, locked and ornate gear is never dismantled for the story', async () => {
    const g = dismantleGame([Object.assign({}, HINT[0], { req_meta_hint: 9 })]);
    await g.run();
    assert.deepEqual(g.dismantled().sort(), ['old1', 'old2', 'old3']);
});

test('no dismantle step: nothing is dismantled', async () => {
    const g = dismantleGame([{ req_key: 'meet_npc', hint_text: 'Meet Asmund' }]);
    await g.run();
    assert.deepEqual(g.dismantled(), []);
});

test('a dismantle step is not repeated for 10 minutes (the story may need a moment to update)', async () => {
    const g = dismantleGame(HINT);
    await g.run();
    g.clock.now += 5 * 60000;
    await g.run();
    assert.equal(g.dismantled().length, 2);
    g.clock.now += 6 * 60000;
    await g.run();
    assert.equal(g.dismantled().length, 4);
});

test('no spare gear to dismantle: a toast, no requests', async () => {
    const g = dismantleGame(HINT, [gear('worn', 7, 'superior')]);
    await g.run();
    assert.deepEqual(g.dismantled(), []);
    assert.match(g.toast.textContent, /no spare gear/);
});

test('Auto Quests runs the dismantle step from its tick', async () => {
    const g = dismantleGame(HINT);
    g.window.autoQuest = true;
    g.window.questTick();
    for (let i = 0; i < 4; i++) await g.flush();
    assert.deepEqual(g.dismantled(), ['old1', 'old2']);
});
