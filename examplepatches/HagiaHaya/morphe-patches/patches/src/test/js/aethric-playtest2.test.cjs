// Run with node --test patches/src/test/js/aethric-playtest2.test.cjs
// Second play test: Auto Quests left the hero idle (no XP) when it had nothing to do, and Auto
// Class Upgrade asked the server for a class it could not pay (red "Insufficient orns" every hour).
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element } = require('./aethric-quest-harness.cjs');

function idleQuestGame() {
    const g = questGame();
    const { window, api } = g;
    window.autoQuest = true;
    window.autoQuestTour = false;
    window.activateAutoBattle = true;
    window.autoBattleQuestOnly = false;
    window.xpRegion = 'off';
    const bar = g.document.getElementById('giga-right-bar');
    bar.replaceChildren();
    bar.appendChild(Object.assign(element(), { id: 'm1' }));
    api.mob = () => ({ x: 2, y: 0 });
    g.setMobs([{ id: 'm1', name: 'Drake', type_id: 'drake', x: 2, y: 0, location: [0, 2] }]);
    api.engage = id => g.calls.push(['engage', id]);
    api.fightRange = () => 23;
    g.engaged = () => g.calls.filter(c => c[0] === 'engage').map(c => c[1]);
    return g;
}

test('with Auto Quests on but no quest objective left, Auto Battle fights instead of idling', async () => {
    const g = idleQuestGame();
    await g.run(5);
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['m1']);
});

test('Auto Battle still yields while Auto Quests works on an objective', async () => {
    const g = idleQuestGame();
    g.store.metaHints = [{ req_key: 'meet_npc', hint_text: 'Meet Asmund in Svarga.', town_hint: { town_id: 'loton' },
        questgiver_hint: { questgiver_uuid: 'qg1' } }];
    g.store.questgivers = { qg1: { uuid: 'qg1', name: 'Asmund', questgiver_ref_id: 'loton' } };
    await g.run(5);
    g.window.battleTick();
    assert.deepEqual(g.engaged().filter(id => id === 'm1'), []);
});

test('the idle hand-over ends when Auto Quests stops ticking (stale idle state is not trusted)', async () => {
    const g = idleQuestGame();
    await g.run(5);
    g.clock.now += 60000; // Auto Quests did not tick for a minute
    g.window.battleTick();
    assert.deepEqual(g.engaged(), []);
});

function jobGame(orns, cost) {
    const g = questGame();
    const { window, responses } = g;
    window.autoQuest = false;
    window.SERVER_URI = 'https://srv';
    Object.assign(window.currentUser, { job: 'Templar', level: 151, orns });
    responses['GET https://srv/api/me/job/'] = () => ({ success: true, jobs: [{ id: 7, name: 'Paladin', tier: 7, owned: false, available: true,
        required_level: 150, required_classes: 'Templar', cost }] });
    g.jobPosts = () => g.calls.filter(c => c[0] === 'post' && /me\/job/.test(c[1]));
    g.tick = async (n, step = 1000) => { for (let i = 0; i < n; i++) { g.clock.now += step; g.window.upkeepTick(); await g.flush(); } };
    window.autoClassUpgrade = true;
    window.syncUpkeep();
    return g;
}

test('Auto Class Upgrade does not ask for a class the hero cannot pay, and says what it waits for once', async () => {
    const g = jobGame(549591, 2000000);
    await g.tick(5);
    assert.equal(g.jobPosts().length, 0);
    assert.match(g.toast.textContent, /Paladin.*2,000,000 orns/);
    g.toast.textContent = '';
    await g.tick(12, 60000); // the next check 10 minutes later
    assert.equal(g.jobPosts().length, 0);
    assert.equal(g.toast.textContent, '', 'the same wait is not announced again');
});

test('Auto Class Upgrade buys the class once the orns are there', async () => {
    const g = jobGame(2500000, 2000000);
    await g.tick(5);
    assert.equal(g.jobPosts().length, 1);
});

const sync = quests => ({ success: true, result: { quests: [{ heading: 'Guild', quests: quests.map(q => ({ type: 'quest', quest: q })) }] } });

test('with Auto Battle on, tracked (guild) kill quests are left to Auto Battle: no region search, it fights', async () => {
    const g = idleQuestGame();
    g.responses['POST tracker sync'] = sync([{ uuid: 'q1', type_id: 'guild', name: 'Rare', can_complete: true,
        tasks: [{ key: 'monsters', subject_id: 'gheist', progress: [0, 5] }] }]);
    g.responses['GET codex'] = { success: true, result: [{ uuid: 'gheist', seeds_on: 'Region One' }] };
    for (let i = 0; i < 20; i++) { g.clock.now += 1500; g.window.questTick(); await g.flush(); }
    assert.equal(g.calls.filter(c => c[0] === 'tp').length, 0, 'no codex region search');
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['m1']);
});

function searchGame() {
    const g = idleQuestGame();
    g.window.activateAutoBattle = false; // Auto Quests hunts tracked kills itself
    g.responses['POST tracker sync'] = sync([{ uuid: 'q1', type_id: 'guild', name: 'Rare', can_complete: true,
        tasks: [{ key: 'monsters', subject_id: 'gheist', progress: [0, 5] }] }]);
    g.responses['GET codex'] = { success: true, result: [{ uuid: 'gheist', seeds_on: 'Region One' }] };
    g.moves = () => g.calls.filter(c => c[0] === 'tp' || c[0] === 'walk').length;
    return g;
}

test('without Auto Battle, a tracked kill objective searched everywhere in vain rests 30 minutes', async () => {
    const g = searchGame();
    for (let i = 0; i < 40; i++) { g.clock.now += 1500; g.window.questTick(); await g.flush(); }
    assert.ok(g.calls.filter(c => c[0] === 'tp').length >= 1, 'searched the codex region');
    const before = g.moves();
    for (let i = 0; i < 60; i++) { g.clock.now += 2000; g.window.questTick(); await g.flush(); } // two more minutes
    assert.equal(g.moves(), before, 'no new search within the rest');
});

test('without Auto Battle, a tracked kill search that meets no target for 3 minutes rests before its patrol is over', async () => {
    const g = searchGame();
    g.api.regionBounds = () => [{ left: 0, right: 400, top: 0, bottom: 400 }]; // a long serpentine patrol
    g.api.walkInstant = false;
    g.api.moving = () => true;
    for (let i = 0; i < 100; i++) { g.clock.now += 1000; g.window.questTick(); await g.flush(); }
    assert.ok(g.calls.filter(c => c[0] === 'walk').length >= 1, 'patrolling');
    for (let i = 0; i < 100; i++) { g.clock.now += 1000; g.window.questTick(); await g.flush(); } // 200 s in total
    const before = g.moves();
    for (let i = 0; i < 60; i++) { g.clock.now += 1000; g.window.questTick(); await g.flush(); }
    assert.equal(g.moves(), before, 'resting: no more patrol walks');
});
