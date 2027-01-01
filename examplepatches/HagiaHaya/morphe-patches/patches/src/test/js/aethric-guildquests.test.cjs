// Run with node --test patches/src/test/js/aethric-guildquests.test.cjs
// Guild Quests: take kill quests from Adventurer's Guild boards, turn in finished ones, drop stale ones.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element, plain } = require('./aethric-quest-harness.cjs');

const gq = (uuid, tasks, extra) => Object.assign({ uuid, name: 'Guild Quest ' + uuid, can_take: true, can_complete: true, tier: 5,
    tasks: tasks.map(([key, label, p]) => ({ key, label, progress: p })) }, extra);

test('pick: kill quests only, up to the free slots', () => {
    const { window } = questGame();
    const board = [gq('a', [['monsters', 'Defeat Drake', [0, 10]]]), gq('b', [['dungeon', 'Clear a dungeon', [0, 1]]]),
        gq('c', [['monsters', 'Defeat Orc', [0, 5]]]), gq('d', [['monsters', 'Defeat Elf', [0, 5]]], { can_take: false })];
    assert.deepEqual(plain(window.__qm.pickGuildAccepts(board, 5, 2)).map(q => q.uuid), ['a', 'c']);
    assert.deepEqual(plain(window.__qm.pickGuildAccepts(board, 5, 1)).map(q => q.uuid), ['a']);
});

function guildGame(storage) {
    const g = questGame(storage);
    const { window, responses } = g;
    window.autoQuest = false;
    window.currentUser.tier = 5;
    let tracked = [];
    g.setTracked = t => { tracked = t; };
    responses['POST tracker sync'] = () => ({ success: true, result: { quests: [{ heading: "Adventurer's Guild", quests: tracked.map(q => ({ type: 'quest', quest: q })) }] } });
    responses['GET guild'] = params => ({ success: true, result: params.tier === '5'
        ? [gq('n1', [['monsters', 'Defeat Drake', [0, 10]]]), gq('n2', [['monsters', 'Defeat Orc', [0, 10]]])]
        : [gq('n3', [['monsters', 'Defeat Rat', [0, 10]]])] });
    g.posts = () => g.calls.filter(c => c[0] === 'post' && !(c[2] && c[2].action === 'sync')).map(c => c[1] + ' ' + JSON.stringify(c[2]));
    g.tick = async (n, step = 1000) => { for (let i = 0; i < n; i++) { g.clock.now += step; window.upkeepTick(); await g.flush(); } };
    return g;
}

test('turns in finished guild quests and takes new kill quests from the hero tier and the tier below', async () => {
    const g = guildGame();
    g.setTracked([gq('done', [['monsters', 'Defeat Bat', [3, 3]]], { type_id: 'guild' }), gq('open', [['monsters', 'Defeat Cat', [1, 3]]], { type_id: 'guild' })]);
    g.window.autoGuildQuests = true;
    g.window.syncUpkeep();
    await g.tick(10);
    const p = g.posts();
    assert.ok(p.includes('tracker {"action":"complete","uuid":"done","type_id":"guild"}'), p.join('\n'));
    assert.ok(!p.some(x => x.includes('"uuid":"open"')));
    for (const u of ['n1', 'n2', 'n3']) assert.ok(p.some(x => x.startsWith('guild ') && x.includes('"action":"accept"') && x.includes('"quest_uuid":"' + u + '"')), u);
    assert.match(g.toast.textContent, /Guild: took 3 quests, turned in 1/);
});

test('a guild quest with no progress for 12 hours is abandoned to free its slot', async () => {
    const g = guildGame();
    g.setTracked([gq('stuck', [['monsters', 'Defeat Demon Prince', [0, 10]]], { type_id: 'guild' })]);
    g.window.autoGuildQuests = true;
    g.window.syncUpkeep();
    await g.tick(5);
    assert.ok(!g.posts().some(x => x.includes('abandon')));
    await g.tick(13 * 6, 600000); // 13 hours, a check every 10 min
    assert.ok(g.posts().includes('tracker {"action":"abandon","uuid":"stuck"}'), g.posts().join('\n'));
});

test('Auto Battle prefers a quest mob over a nearer mob nobody needs', () => {
    const g = questGame();
    const { window, api } = g;
    const bar = g.document.getElementById('giga-right-bar');
    bar.replaceChildren();
    for (const id of ['plain', 'quest']) bar.appendChild(Object.assign(element(), { id }));
    const pos = { plain: { x: 2, y: 0 }, quest: { x: 9, y: 0 } };
    api.mob = id => pos[id];
    api.questNeeds = id => id === 'quest';
    window.activateAutoBattle = true;
    window.autoQuest = false; // Auto Battle yields to Auto Quests
    window.autoBattleQuestOnly = false;
    api.engage = id => g.calls.push(['engage', id]);
    api.fightRange = () => 23;
    window.battleTick();
    assert.deepEqual(g.calls.filter(c => c[0] === 'engage').map(c => c[1]), ['quest']);
});

test('guild quests setting is saved and on the Automation tab', () => {
    const storage = {};
    const g = questGame(storage);
    const tab = g.window.__qm.buildAutomationTab();
    assert.ok(tab.children.some(r => r.children && r.children[0] && r.children[0].children && r.children[0].children[0] && r.children[0].children[0].textContent === 'Guild Quests'));
    g.window.autoGuildQuests = true; g.window.saveProfile();
    assert.equal(questGame(storage).window.autoGuildQuests, true);
});

test('with guild quests open, Best for my tier farms a region where their monsters live', async () => {
    const g = guildGame();
    const { window, api, responses } = g;
    window.currentUser.tier = 2;
    window.activateAutoBattle = true;
    window.xpRegion = 'auto';
    const regions = { lagoon: { tier: 2, b: { left: 100, right: 140, top: 0, bottom: 20 }, name: 'Fen Lagoon' },
        bridge: { tier: 2, b: { left: 300, right: 340, top: 0, bottom: 20 }, name: 'The Great Bridge' } };
    api.regions = () => Object.entries(regions).map(([uuid, r]) => ({ uuid, name: r.name, tier: r.tier }));
    api.regionBounds = u => (regions[u] ? [regions[u].b] : []);
    api.regionCenter = u => (regions[u] ? { x: (regions[u].b.left + regions[u].b.right) / 2, y: 10 } : null);
    api.regionsNamed = names => (names || []).map(n => ({ 'The Great Bridge': 'bridge' })[n]).filter(Boolean);
    api.mobs = () => [];
    responses['GET codex'] = p => ({ success: true, result: [{ seeds_on: p.entry === 'drake' ? 'The Great Bridge' : '' }] });
    g.setTracked([gq('q1', [['monsters', 'Defeat Drake', [0, 10]]], { type_id: 'guild', tasks: [{ key: 'monsters', subject_id: 'drake', label: 'Defeat Drake', progress: [0, 10] }] })]);
    window.autoGuildQuests = true;
    window.syncUpkeep();
    await g.tick(5);
    g.clock.now += 11 * 60000; // next guild check reads the codex answer
    await g.tick(5);
    for (let i = 0; i < 4; i++) { g.clock.now += 1000; window.battleTick(); await g.flush(); }
    assert.deepEqual(g.calls.filter(c => c[0] === 'tp').map(c => [c[1], c[2]])[0], [320, 10], 'the bridge, not the nearer lagoon');
});

test('the hourly guild hunt goes for the quests closest to done, at most 6 monster kinds', async () => {
    // Seen live: 18 open guild quests, 0 finished, and a hunt for 27 kinds at once.
    const g = guildGame();
    const task = (id, done, total) => ({ key: 'monsters', subject_id: id, label: 'Defeat ' + id, progress: [done, total] });
    g.setTracked([
        gq('big', [], { type_id: 'guild', tasks: ['a', 'b', 'c', 'd', 'e'].map(id => task(id, 0, 10)) }),
        gq('almost', [], { type_id: 'guild', tasks: [task('lich', 1, 1), task('yeti', 0, 1)] }),
        gq('mid', [], { type_id: 'guild', tasks: [task('orc', 2, 5), task('troll', 3, 5)] })
    ]);
    g.window.autoGuildQuests = true;
    g.window.syncUpkeep();
    await g.tick(10);
    const m = /Guild hunt: (.*) \(10 min\)/.exec(g.toast.textContent) || /Guild hunt: (.*) \(10 min\)/.exec(g.calls.map(String).join(' '));
    const toasts = g.window.__toasts || [];
    assert.ok(m, g.toast.textContent);
    const kinds = m[1].split(', ');
    assert.equal(kinds[0], 'yeti', 'the quest one kill from done first');
    assert.deepEqual(kinds.slice(1, 3).sort(), ['orc', 'troll']);
    assert.ok(kinds.length <= 6, kinds.join(','));
});

test('a reload does not start another guild hunt within the hour', async () => {
    const storage = {};
    const task = (id, done, total) => ({ key: 'monsters', subject_id: id, label: 'Defeat ' + id, progress: [done, total] });
    const quests = [gq('q', [], { type_id: 'guild', tasks: [task('yeti', 0, 1)] })];
    const first = guildGame(storage);
    first.setTracked(quests);
    first.window.autoGuildQuests = true;
    first.window.syncUpkeep();
    await first.tick(10);
    assert.match(first.toast.textContent, /Guild hunt/);
    const again = guildGame(storage); // the page reloaded a few minutes later
    again.clock.now = first.clock.now + 5 * 60000;
    again.setTracked(quests);
    again.window.autoGuildQuests = true;
    again.window.syncUpkeep();
    await again.tick(10);
    assert.doesNotMatch(again.toast.textContent, /Guild hunt/);
});

test('the guild hunt leaves out monsters of a tier 2+ below the hero (their regions hold only weak monsters)', async () => {
    // Seen live: a hunt for a Drake (lv 100, hero 156) took the hero to a region of lv 8-40 monsters
    // for 10 minutes at a tenth of the usual XP.
    const g = guildGame();
    Object.assign(g.window.currentUser, { level: 156, tier: 7 });
    g.responses['GET codex'] = p => ({ success: true, result: [p.entry === 'drake' ? { uuid: 'drake', tier: 4, level_range: ['75', '100'] }
        : { uuid: p.entry, tier: 7, level_range: ['150', '175'] }] });
    const task = (id, done, total) => ({ key: 'monsters', subject_id: id, label: 'Defeat ' + id, progress: [done, total] });
    g.setTracked([gq('d', [], { type_id: 'guild', tasks: [task('drake', 8, 10)] }), gq('y', [], { type_id: 'guild', tasks: [task('yeti', 0, 5)] })]);
    g.window.autoGuildQuests = true;
    g.window.syncUpkeep();
    await g.tick(10);
    assert.match(g.toast.textContent, /Guild hunt: yeti \(10 min\)/);
});
