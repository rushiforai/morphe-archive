// Run with node --test patches/src/test/js/aethric-upkeep.test.cjs
// Daily upkeep: Astral Tree, Claim Rewards, Auto Class Upgrade.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, plain } = require('./aethric-quest-harness.cjs');

const SEED = 'seed-uuid', CSEED = 'cseed-uuid';
const node = (uuid, title, dist, extra) => Object.assign({ uuid, title, name: uuid, dist, available: false, unlocked: false,
    cost_item: { uuid: SEED, name: 'Astralseed' }, cost_item_amount: 1 }, extra);
function tree() {
    return { origin: node('origin', 'Origin', 0, { unlocked: true }),
        w1: node('w1', 'Constellation of Wealth', 1, { available: true }),
        p1: node('p1', 'Constellation of Power', 1, { available: true }),
        p2: node('p2', 'Constellation of Power', 2),
        wf: node('wf', 'Constellation of Wealth', 7, { available: true, is_final: true, cost_item: { uuid: CSEED, name: 'Constellationseed' } }) };
}

test('astral tree picks an unlockable node of the chosen branch it can pay for', () => {
    const { window } = questGame();
    const pick = window.__qm.pickAstralNode;
    assert.equal(pick(tree(), { [SEED]: 2 }, 'Constellation of Power').uuid, 'p1');
    assert.equal(pick(tree(), { [SEED]: 2 }, 'any').uuid, 'w1', 'any: nearest first');
    assert.equal(pick(tree(), { [SEED]: 0, [CSEED]: 1 }, 'Constellation of Wealth').uuid, 'wf', 'final node with a Constellationseed');
    assert.equal(pick(tree(), {}, 'any'), null, 'no seeds');
    assert.equal(pick(tree(), { [SEED]: 5 }, 'Constellation of the Rabbit'), null, 'chosen branch only');
});

const jobs = [
    { id: 0, name: 'Warrior', tier: 1, owned: true, available: false, required_level: 0, required_classes: '' },
    { id: 24, name: 'Lancer', tier: 4, owned: true, available: false, required_level: 75, required_classes: 'Squire or Phalanx' },
    { id: 94, name: 'Cavalry', tier: 5, owned: false, available: true, required_level: 100, required_classes: 'Lancer, Gladiator, or Spellsword' },
    { id: 95, name: 'Templar', tier: 6, owned: false, available: false, required_level: 125, required_classes: 'Cavalry' },
    { id: 87, name: 'Druid', tier: 5, owned: false, available: true, required_level: 100, required_classes: 'Archmage' }
];

test('class upgrade picks the next class the current one leads to', () => {
    const { window } = questGame();
    const pick = window.__qm.pickNextJob;
    assert.equal(pick(jobs, { job: 'Lancer', level: 106 }).name, 'Cavalry');
    assert.equal(pick(jobs, { job: 'Lancer', level: 99 }), null, 'level too low');
    assert.equal(pick(jobs, { job: 'Cavalry', level: 130 }), null, 'Templar not available yet');
});

function upkeepGame() {
    const g = questGame();
    const { window, responses } = g;
    window.autoQuest = false;
    window.SERVER_URI = 'https://srv';
    window.currentUser.job = 'Lancer';
    window.currentUser.level = 106;
    const S = 'https://srv/api/';
    let t = tree();
    responses['GET ' + S + 'astraltree/'] = () => ({ success: true, result: { nodes: t } });
    responses['GET ' + S + 'inventory/'] = () => ({ success: true, result: [{ id: SEED, type: 'currency', name: 'Astralseed', count: g.seeds }] });
    g.seeds = 2;
    g.unlocked = [];
    responses['POST ' + S + 'astraltree/ unlock'] = p => { g.unlocked.push(p.uuid); g.seeds--; t[p.uuid].unlocked = true; t[p.uuid].available = false; if (p.uuid === 'p1') t.p2.available = true; return { success: true, result: { name: 'Gold' } }; };
    responses['GET ' + S + 'eventhub/'] = () => ({ success: true, result: { primary_events: [{ uuid: 'ev1', name: 'Frostfallen',
        rank: { rewards: [{ id: 'ev1:0', available: true, unlocked: false, name: 'Mnemonic' }, { id: 'ev1:1', available: false, unlocked: false }] },
        loot_bag: { can_open: true, full: true, treats: 100, max_treats: 100 } }], events: [] } });
    responses['GET ' + S + 'quests/discovery/'] = () => ({ success: true, result: { can_claim_reward_for_tiers: { 1: false, 2: true } } });
    responses['GET ' + S + 'context/'] = () => ({ success: true, result: { archpaths: ['ap1'] } });
    responses['GET ' + S + 'archpaths/'] = () => ({ success: true, result: { path: { is_complete: true, is_finished: false },
        steps: [{ uuid: 's1', type: 'reward', enabled: true, completed: false }, { uuid: 's2', type: 'quest', enabled: true, completed: false }] } });
    responses['GET ' + S + 'me/job/'] = () => ({ success: true, jobs });
    g.posts = () => g.calls.filter(c => c[0] === 'post').map(c => c[1].replace(S, '') + ' ' + JSON.stringify(c[2]));
    g.tick = async (n, step = 1000) => { for (let i = 0; i < n; i++) { g.clock.now += step; window.upkeepTick(); await g.flush(); } };
    return g;
}

test('astral tree spends every seed on the chosen branch, re-reading the tree after each unlock', async () => {
    const g = upkeepGame();
    g.window.astralBranch = 'Constellation of Power';
    g.window.syncUpkeep();
    await g.tick(15);
    assert.deepEqual(g.unlocked, ['p1', 'p2']);
    assert.match(g.toast.textContent, /Astral Tree: unlocked/);
});

test('claim rewards takes event rank rewards, the loot bag, discovery tiers and archpath rewards', async () => {
    const g = upkeepGame();
    g.window.autoClaimRewards = true;
    g.window.syncUpkeep();
    await g.tick(15);
    const p = g.posts();
    assert.ok(p.includes('eventhub/ {"action":"event-reward","uuid":"ev1","reward":"ev1:0"}'), p.join('\n'));
    assert.ok(!p.some(x => x.includes('ev1:1')), 'not the locked reward');
    assert.ok(p.includes('eventhub/ {"action":"open-loot-bag","uuid":"ev1"}'));
    assert.ok(p.includes('quests/discovery/ {"action":"claim","tier":2}'));
    assert.ok(p.includes('archpaths/ {"action":"reward","uuid":"ap1","quest_id":"s1"}'));
    assert.ok(p.includes('archpaths/ {"action":"finalreward","uuid":"ap1"}'));
    assert.ok(!p.some(x => x.includes('"quest_id":"s2"')), 'quest steps are not claimed');
    assert.ok(p.includes('goals/ {}'), 'goals rewards come with the Goals POST');
});

test('class upgrade buys the next class, and backs off when the server refuses (orns)', async () => {
    const g = upkeepGame();
    g.responses['POST https://srv/api/me/job/ undefined'] = () => ({ success: false, message: 'Insufficient orns' });
    g.window.autoClassUpgrade = true;
    g.window.syncUpkeep();
    await g.tick(15);
    const tries = g.calls.filter(c => c[0] === 'post' && /me\/job/.test(c[1]));
    assert.equal(tries.length, 1);
    assert.deepEqual(plain(tries[0][2]), { job_id: 94 });
    assert.match(g.toast.textContent, /Cavalry: Insufficient orns/);
    await g.tick(30 * 60, 1000);
    assert.equal(g.calls.filter(c => c[0] === 'post' && /me\/job/.test(c[1])).length, 1, 'no retry within the hour');
});

test('upkeep settings are saved and on the Automation tab', () => {
    const storage = {};
    const g = questGame(storage);
    const tab = g.window.__qm.buildAutomationTab();
    const label = r => r.children && r.children[0] && r.children[0].children && r.children[0].children[0] && r.children[0].children[0].textContent;
    for (const l of ['Astral Tree', 'Claim Rewards', 'Auto Class Upgrade']) assert.ok(tab.children.some(r => label(r) === l), l);
    g.window.astralBranch = 'any'; g.window.autoClaimRewards = true; g.window.autoClassUpgrade = true;
    g.window.saveProfile();
    const w = questGame(storage).window;
    assert.deepEqual([w.astralBranch, w.autoClaimRewards, w.autoClassUpgrade], ['any', true, true]);
});

test('cycling the Astral Tree button spends only on the branch it ends on', async () => {
    const g = upkeepGame();
    const tab = g.window.__qm.buildAutomationTab();
    const row = tab.children.find(r => r.children && r.children[0] && r.children[0].children && r.children[0].children[0] &&
        r.children[0].children[0].textContent === 'Astral Tree');
    const btn = row.children[1];
    btn.click(); // Any branch
    await g.tick(1);
    btn.click(); btn.click(); btn.click(); // Wealth, Avarice, Power
    assert.equal(btn.textContent, 'Power');
    await g.tick(30);
    assert.deepEqual(g.unlocked, ['p1', 'p2']);
});

test('a request that never answers does not stop the daily upkeep for good', async () => {
    const g = upkeepGame();
    g.responses['GET https://srv/api/astraltree/'] = () => new Promise(() => {}); // hangs forever
    g.window.astralBranch = 'any';
    g.window.autoClassUpgrade = true;
    g.window.syncUpkeep();
    await g.tick(20);
    assert.equal(g.calls.filter(c => c[0] === 'post' && /me\/job/.test(c[1])).length, 0, 'still waiting on the tree');
    await g.tick(30, 5000); // 2.5 minutes
    assert.equal(g.calls.filter(c => c[0] === 'post' && /me\/job/.test(c[1])).length, 1, 'class upgrade ran after the timeout');
});
