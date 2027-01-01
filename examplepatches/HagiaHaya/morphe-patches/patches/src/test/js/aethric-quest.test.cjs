// Run with node --test patches/src/test/js/aethric-quest.test.cjs
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const { join } = require('node:path');
const { runInNewContext } = require('node:vm');

// Exercise the shipped map classes and Auto Battle bridge without starting the WebView.
const { readdirSync } = require('node:fs');
const bdir = join(__dirname, '../../main/resources/aethric/bundles');
const source = readFileSync(join(bdir, readdirSync(bdir).find(f => f.startsWith('avalon-') && f.endsWith('.js'))), 'utf8');
const classes = source.match(/    class Et \{[\s\S]*?    class ie \{[\s\S]*?\n    \}/)[0];
const bridge = source.match(/    const gigaNode = id =>[\s\S]*?window\.gigaSceneApi = \{[\s\S]*?\n            \};/)[0];
const amount = n => ({ thing: 'goblin', num_acquired: n, num_required: 5 });

function scene(quests, hints = [], layer = 'monsters') {
    const entity = { type_id: 'goblin', is_quest: true, quests, battlespec: 'monster', uuid: 'mob' };
    const populations = { monsters: { nodes: {} }, bosses: { nodes: {} } };
    const battles = [];
    const window = { autoBattleQuestOnly: true };
    const W = { metaHints: hints.map(n => ({ req_key: 'monsters', req_meta_hint: { cls_key: 'monsters', amount: amount(n) } })) };
    const gigaSelf = { populations, populate: done => done() };
    const [marker, population] = runInNewContext(`${classes}\n${bridge}\n[Object.create(Et.prototype), Object.create(ie.prototype)]`, {
        gigaSelf, window, W, xi: a => a.num_acquired >= a.num_required, Ks: request => battles.push(request.uuid), setTimeout: () => {}
    });
    Object.assign(marker, { entity, caption: {}, config: { layer } });
    population.nodes = { mob: marker };
    populations[layer] = population;
    marker.setCaption();
    const api = window.gigaSceneApi;
    function check(needed) {
        assert.deepEqual([marker.caption.innerText, api.questNeeds('mob')], [needed ? '!' : '', needed]);
    }
    return { marker, population, api, check, gigaSelf, window, battles };
}

test('Goblin Wojownik: both guild objectives complete, no hints', () => {
    scene(['Gildia Poszukiwaczy Przygód Svarga: Zadanie #89627 (5/5)', 'Zadanie #70279 (2/2)']).check(false);
});

test('one outstanding objective keeps the marker and target even with a completed hint', () => {
    scene(['First (5/5)', 'Second ( 2 / 10 )'], [5, 2], 'bosses').check(true);
    scene(['First (5/5), Second (0/2)'], [5]).check(true);
});

test('no caption or stale caption cannot override explicit progress', () => {
    const { marker, api } = scene(['Hunt (12/10)']);
    marker.caption.innerText = '!';
    assert.equal(api.questNeeds('mob'), false);
    marker.caption = null;
    assert.equal(api.questNeeds('mob'), false);
});

test('unreadable counters fall back to matching hints or the quest flag', () => {
    scene(['Zadanie #1'], [5]).check(false);
    scene([null, 'Hunt (0/0)'], [2]).check(true);
    scene(undefined).check(true);
    scene([], [5, 2]).check(true);
});

test('reusing a marker refreshes both directions and clears a removed quest', () => {
    const { marker, check } = scene(['Hunt (4/5)']);
    check(true);
    marker.update({ ...marker.entity, quests: ['Hunt (5/5)'] });
    check(false);
    marker.update({ ...marker.entity, quests: ['Next (0/5)'] });
    check(true);
    marker.update({ ...marker.entity, is_quest: false });
    check(false);
});

test('a completion event must not hide another open objective', () => {
    const { population, check } = scene(['First (5/5)', 'Second (1/3)'], [5]);
    population.onRefreshMonsterQuestStatus({ amount: amount(5) });
    check(true);
});

test('a shared kill goal does not identify which of two quests completed', () => {
    const { population, check } = scene(['First (5/5)', 'Second (4/5)'], [5, 4]);
    population.onRefreshMonsterQuestStatus({ amount: amount(5) });
    check(true);
});

test('a live completion clears a stale last-kill snapshot until the next population', () => {
    const { population, check, marker } = scene(['Hunt (4/5)'], [5]);
    check(true);
    population.onRefreshMonsterQuestStatus({ amount: amount(5) });
    check(false);
    marker.update({ ...marker.entity, quests: ['Next (4/5)'] });
    check(true);
});

test('quest giver captions are not monster progress indicators', () => {
    const { marker } = scene(['Hunt (5/5)']);
    marker.entity.has_active_quests = true;
    marker.setCaption();
    assert.equal(marker.caption.innerText, '?');
    marker.entity.has_active_quests = false;
    marker.entity.has_new_quests = true;
    marker.setCaption();
    assert.equal(marker.caption.innerText, '!');
});

test('recheck progress after the pre-battle population, but only in quest-only mode', () => {
    const { marker, api, gigaSelf, window, battles } = scene(['Hunt (4/5)']);
    gigaSelf.populate = done => {
        marker.update({ ...marker.entity, quests: ['Hunt (5/5)'] });
        done();
    };
    api.engage('mob');
    assert.deepEqual(battles, []);
    window.autoBattleQuestOnly = false;
    api.engage('mob');
    assert.deepEqual(battles, ['mob']);
});
