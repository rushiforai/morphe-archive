/*
 * Copyright (C) 2026 Nityanantan (https://github.com/nityanantan23/nity-mods)
 * Copyright (C) 2026 toidicakhia
 * Modified 2026-12-20 by toidicakhia (https://github.com/toidicakhia/morphe-app-patches): adapted for Shopee VN (com.shopee.vn), in-app Farm & daily check-in scope, bilingual VI+EN Egret controls.
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
'use strict';

const vm = require('node:vm');
const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');

const source = fs.readFileSync(
    path.join(__dirname, '../../main/resources/shopee/shopee-farm-runner.js'),
    'utf8'
);

let checks = 0;

function fixture() {
    const stage = { visible: true, $children: [] };
    stage.stage = stage;
    function node(props = {}, parent = stage) {
        const n = {
            visible: true,
            alpha: 1,
            stage,
            parent,
            $children: [],
            enabled: true,
            touchEnabled: true,
            width: 100,
            height: 40,
            localToGlobal: () => ({ x: 50, y: 20 }),
            ...props
        };
        parent.$children.push(n);
        return n;
    }
    const main = node();
    const pop = node({ name: 'popLayer' });
    main.HarvestBtn = node({ label: 'Harvest Now', visible: false }, main);
    main.PlantBtn = node({ label: 'Pick New Seed', visible: false }, main);
    main.WaterNumber = node({ text: '20' }, main);
    const kettle = node({ name: 'kettle' });
    const water = node({ KettleWaters: {}, WaterNumber: { text: '4' } });
    const events = [];
    const c = {
        location: { origin: 'https://games.shopee.vn', pathname: '/farm/' },
        document: { visibilityState: 'visible' },
        egret_stages: [stage],
        egret: {
            TouchEvent: {
                TOUCH_TAP: 'touchTap',
                dispatchTouchEvent: (n) => {
                    events.push(n);
                    return true;
                }
            }
        },
        options: { session: 'test', farm: true },
        Date,
        console
    };
    c.window = c;
    function run(options = {}) {
        c.options = { ...c.options, ...options };
        return JSON.parse(JSON.stringify(vm.runInNewContext(source.replace('__FARM_OPTIONS__', 'options'), c)));
    }
    return { c, node, main, pop, kettle, water, events, run };
}

function test(name, fn) {
    fn();
    checks++;
    console.log('PASS', name);
}

function seedPicker(f, label = 'Choose') {
    const p = f.node({ ItemListBox: {} }, f.pop);
    p.ChooseBtn = f.node({ label }, p);
    return p;
}

function seed(f, parent, text, state = 'normal', paid = false) {
    const s = f.node({ name: 'cropItem', currentState: state }, parent);
    const label = typeof text === 'number' ? `${text} Coins` : text;
    f.node({ name: 'cropItemName', text: label }, s);
    s.SeedPriceBox = f.node({ visible: paid }, s);
    s.RemindBtn = f.node({ visible: false }, s);
    return s;
}

// --- 18 ported upstream tests ---

test('wrong origin cannot dispatch', () => {
    const f = fixture();
    f.c.location.origin = 'https://other.example';
    assert.equal(f.run().status, 'wrong_origin');
    assert.equal(f.events.length, 0);
});

test('hidden document cannot dispatch', () => {
    const f = fixture();
    f.c.document.visibilityState = 'hidden';
    assert.equal(f.run().status, 'not_visible');
    assert.equal(f.events.length, 0);
});

test('omitted capability cannot dispatch', () => {
    const f = fixture();
    assert.equal(f.run({ farm: false }).status, 'disabled');
    assert.equal(f.events.length, 0);
});

test('unknown dialog blocks even a ready harvest', () => {
    const f = fixture();
    f.main.HarvestBtn.visible = true;
    f.node({}, f.pop);
    assert.equal(f.run().status, 'unknown_dialog');
    assert.equal(f.events.length, 0);
});

test('harvest dispatches once across repeated evaluations', () => {
    const f = fixture();
    f.main.HarvestBtn.visible = true;
    assert.equal(f.run().action, 'harvest');
    assert.equal(f.run().status, 'waiting_for_reward');
    assert.equal(f.events.length, 1);
});

test('hidden parent blocks its harvest', () => {
    const f = fixture();
    f.main.visible = false;
    f.main.HarvestBtn.visible = true;
    assert.notEqual(f.run().action, 'harvest');
});

test('dry run plans without dispatch', () => {
    const f = fixture();
    f.main.HarvestBtn.visible = true;
    assert.equal(f.run({ dryRun: true }).status, 'planned');
    assert.equal(f.events.length, 0);
});

test('reward confirmation ends before action', () => {
    const f = fixture();
    f.node({ text: '5 Coins' });
    f.node({ text: 'See My Coins' });
    assert.equal(f.run().status, 'reward_confirmation');
    assert.equal(f.events.length, 0);
});

test('watering waits for confirmed state change', () => {
    const f = fixture();
    assert.equal(f.run().action, 'water');
    assert.equal(f.run().status, 'waiting_for_water');
    assert.equal(f.events.length, 1);
    assert.equal(f.events[0], f.water);
});

test('watering cannot exceed three actions', () => {
    const f = fixture();
    for (let i = 0; i < 3; i++) {
        assert.equal(f.run().action, 'water');
        f.water.WaterNumber.text = String(3 - i);
        f.main.WaterNumber.text = String(19 - i);
    }
    assert.equal(f.run().status, 'watering_complete');
    assert.equal(f.events.length, 3);
});

test('empty water does not invoke a purchase prompt', () => {
    const f = fixture();
    f.water.WaterNumber.text = '0';
    assert.equal(f.run().status, 'no_water');
    assert.equal(f.events.length, 0);
});

test('ambiguous harvest scene is rejected', () => {
    const f = fixture();
    f.node({ HarvestBtn: f.main.HarvestBtn, PlantBtn: f.main.PlantBtn });
    assert.equal(f.run().status, 'unknown_scene');
    assert.equal(f.events.length, 0);
});

test('highest free available coin seed wins over low rewards, paid and sold-out seeds', () => {
    const f = fixture();
    const p = seedPicker(f);
    seed(f, p, 5);
    const best = seed(f, p, 100);
    seed(f, p, 1000, 'runout');
    seed(f, p, 500, 'normal', true);
    assert.equal(f.run().action, 'select_highest_free_coin_seed');
    assert.equal(f.events[0], best);
});

test('selection must visibly become chosen before planting', () => {
    const f = fixture();
    const p = seedPicker(f);
    const s = seed(f, p, 10);
    assert.equal(f.run().action, 'select_highest_free_coin_seed');
    assert.equal(f.run().status, 'selection_unconfirmed');
    assert.equal(f.events.length, 1);
    s.currentState = 'chosen';
    assert.equal(f.run().action, 'plant_highest_free_coin_seed');
    assert.equal(f.events[1], p.ChooseBtn);
});

test('sold-out and locked seeds cannot be selected', () => {
    const f = fixture();
    const p = seedPicker(f);
    seed(f, p, 100, 'runout');
    seed(f, p, 1000, 'lock');
    assert.equal(f.run().status, 'seed_unavailable');
    assert.equal(f.events.length, 0);
});

test('changing eligibility does not choose an unconfirmed replacement seed', () => {
    const f = fixture();
    const p = seedPicker(f);
    const first = seed(f, p, 100);
    seed(f, p, 10);
    f.run();
    first.currentState = 'runout';
    assert.equal(f.run().status, 'selection_unconfirmed');
    assert.equal(f.events.length, 1);
});

test('available 1 Coin OR item seed is selected when higher seeds are sold out', () => {
    const f = fixture();
    const p = seedPicker(f);
    const one = seed(f, p, '1 Coin OR 1 Shed Item');
    seed(f, p, 100, 'runout');
    assert.equal(f.run().action, 'select_highest_free_coin_seed');
    assert.equal(f.events[0], one);
    one.currentState = 'chosen';
    assert.equal(f.run().action, 'plant_highest_free_coin_seed');
});

test('higher available coin seed outranks mixed 1 coin option', () => {
    const f = fixture();
    const p = seedPicker(f);
    seed(f, p, '1 Coin OR 1 Shopee Candy Item');
    const best = seed(f, p, 10);
    assert.equal(f.run().action, 'select_highest_free_coin_seed');
    assert.equal(f.events[0], best);
});

// --- 8 VN-specific tests ---

test('wrong origin rejects com.shopee.my and spoofed vn subdomains', () => {
    for (const badOrigin of ['https://games.shopee.com.my', 'https://games.shopee.vn.evil.com']) {
        const f = fixture();
        f.c.location.origin = badOrigin;
        f.main.HarvestBtn.visible = true;
        assert.equal(f.run().status, 'wrong_origin', `expected wrong_origin for ${badOrigin}`);
        assert.equal(f.events.length, 0);
    }
});

test('pathname accepts /farm/ and /farm and rejects /farm/other', () => {
    for (const okPath of ['/farm/', '/farm']) {
        const f = fixture();
        f.c.location.pathname = okPath;
        f.main.HarvestBtn.visible = true;
        assert.equal(f.run().action, 'harvest', `expected harvest on ${okPath}`);
        assert.equal(f.events.length, 1);
    }
    const fBad = fixture();
    fBad.c.location.pathname = '/farm/other';
    fBad.main.HarvestBtn.visible = true;
    assert.equal(fBad.run().status, 'wrong_origin');
    assert.equal(fBad.events.length, 0);
});

test('unusual activity Vietnamese and English banners trigger needs_attention before any action', () => {
    for (const banner of ['Phát hiện hoạt động bất thường', 'Access restricted due to unusual activity']) {
        const f = fixture();
        f.main.HarvestBtn.visible = true;
        f.node({ text: banner });
        assert.equal(f.run().status, 'needs_attention', `expected needs_attention for "${banner}"`);
        assert.equal(f.events.length, 0);
    }
});

test('Vietnamese reward confirmation ends before action', () => {
    const cases = [
        { reward: '5 Xu', button: 'Xem Xu của tôi' },
        { reward: '100 Shopee Xu', button: 'Xem Shopee Xu' }
    ];
    for (const tc of cases) {
        const f = fixture();
        f.main.HarvestBtn.visible = true;
        f.node({ text: tc.reward });
        f.node({ text: tc.button });
        const r = f.run();
        assert.equal(r.status, 'reward_confirmation');
        assert.equal(r.reward, tc.reward);
        assert.equal(f.events.length, 0);
    }
});

test('Vietnamese harvest button dispatches harvest once', () => {
    for (const label of ['Thu hoạch ngay', 'Thu hoạch']) {
        const f = fixture();
        f.main.HarvestBtn.label = label;
        f.main.HarvestBtn.visible = true;
        assert.equal(f.run().action, 'harvest', `expected harvest for "${label}"`);
        assert.equal(f.run().status, 'waiting_for_reward');
        assert.equal(f.events.length, 1);
        assert.equal(f.events[0], f.main.HarvestBtn);
    }
});

test('Vietnamese plant button opens seed picker', () => {
    for (const label of ['Trồng cây mới!', 'Chọn hạt giống']) {
        const f = fixture();
        f.main.PlantBtn.label = label;
        f.main.PlantBtn.visible = true;
        assert.equal(f.run().action, 'open_seed_picker', `expected open_seed_picker for "${label}"`);
        assert.equal(f.run().status, 'waiting_for_picker');
        assert.equal(f.events.length, 1);
        assert.equal(f.events[0], f.main.PlantBtn);
    }
});

test('Vietnamese seed picker selects highest free Xu seed including thousand separators and mixed OR seeds', () => {
    const f = fixture();
    const p = seedPicker(f, 'Chọn');
    seed(f, p, '5 Xu');
    const best = seed(f, p, '1.000 Xu');
    seed(f, p, '1 Xu HOẶC 1 Vật phẩm');
    seed(f, p, '5.000 Xu', 'normal', true);
    seed(f, p, '10.000 Xu', 'runout');
    assert.equal(f.run().action, 'select_highest_free_coin_seed');
    assert.equal(f.events[0], best);
    best.currentState = 'chosen';
    assert.equal(f.run().action, 'plant_highest_free_coin_seed');
    assert.equal(f.events[1], p.ChooseBtn);
});

test('paid currency label on ChooseBtn is rejected', () => {
    for (const label of ['Mua 5.000₫', '5.000đ']) {
        const f = fixture();
        const p = seedPicker(f, label);
        seed(f, p, '100 Xu');
        assert.equal(f.run().status, 'unknown_dialog', `expected unknown_dialog for "${label}"`);
        assert.equal(f.events.length, 0);
    }
});

// --- Stage 1: HeavyRain (free rainwater) & Ask4WaterScene (visible game friends) ---

function heavyRainPopup(f) {
    const hr = f.node({ data: { collectIsLoading: false } }, f.pop);
    hr.CollectBtnWrap = f.node({ visible: true }, hr);
    hr.CollectNowBtn = f.node({ label: 'Collect Now', loading: false }, hr.CollectBtnWrap);
    hr.WaterAniWrap = f.node({ visible: false }, hr);
    hr.SkipButWrap = f.node({ visible: true, touchEnabled: true }, hr.WaterAniWrap);
    hr.CollectedResultWrap = f.node({ visible: false, alpha: 1 }, hr);
    hr.CollectedResultImageWrap = f.node({ visible: true }, hr.CollectedResultWrap);
    hr.RemindButton = f.node({ label: 'Remind me', visible: true }, hr.CollectedResultWrap);
    return hr;
}

function heavyRainIcon(f, state = 'raining', parent = f.main) {
    const icon = f.node({ currentState: state, isLoading: false }, parent);
    icon.HeavyRainIcon = {};
    icon.HeavyRainMvCtn = {};
    icon.CountDownWrap = {};
    icon.Wrap = f.node({ visible: true }, icon);
    return icon;
}

function friendsSceneFixture(f, opts = {}) {
    f.main.visible = false;
    const scene = f.node({}, f.c.egret_stages[0]);
    scene.PanelWrapper = f.node({}, scene);
    scene.Scroller = f.node({
        height: 400,
        localToGlobal: (x, y) => ({ x, y: 100 + y })
    }, scene.PanelWrapper);
    scene.VirtualList = f.node({}, scene.Scroller);
    const backLayer = f.node({ name: 'backLayer' });
    const backBtn = f.node({ visible: true }, backLayer);
    const monsterLayer = f.node({ name: 'monsterLayer' });
    if (opts.hiddenBack) backBtn.visible = false;
    return { scene, backLayer, backBtn, monsterLayer };
}

function friendRow(f, list, id, opts = {}) {
    const y = opts.y ?? 200;
    const row = f.node({
        loadingMutex: opts.loadingMutex || false,
        isPlayingAnimation: opts.isPlayingAnimation || false,
        friendData: {
            id,
            virtualListItemType: opts.type,
            interactData: {
                gaveWater: opts.gaveWater || false,
                isFriendHelpLimit: opts.isFriendHelpLimit || false,
                temporarilyForbiddenHelp: opts.temporarilyForbiddenHelp || false
            }
        }
    }, list);
    const item = f.node({}, row);
    const ask = f.node({
        visible: opts.askVisible ?? true,
        touchEnabled: opts.askTouchEnabled ?? true,
        height: 40,
        width: 100,
        localToGlobal: (x, dy) => ({ x: 50 + x, y: y + dy }),
        getChildByName: (name) => (name === 'Ask4HelpLoading' && opts.loadingChild ? {} : null)
    }, item);
    const visit = f.node({ visible: opts.visitVisible ?? false }, item);
    item.Ask4Help = ask;
    item.visitBtn = visit;
    row.FriendItem = item;
    return { row, item, ask, visit };
}

test('HeavyRain auto-popup collects, skips animation, and dismisses result without tapping RemindButton', () => {
    const f = fixture();
    const hr = heavyRainPopup(f);

    const r1 = f.run({ rain: true });
    assert.equal(r1.status, 'action');
    assert.equal(r1.action, 'collect_rainwater');
    assert.equal(f.events[0], hr.CollectNowBtn);

    // Duplicate poll while still showing CollectNowBtn waits instead of double-tapping.
    assert.equal(f.run({ rain: true }).status, 'waiting_for_rain');
    assert.equal(f.events.length, 1);

    // Transition to animation state -> skip.
    hr.CollectBtnWrap.visible = false;
    hr.WaterAniWrap.visible = true;
    const r2 = f.run({ rain: true });
    assert.equal(r2.status, 'action');
    assert.equal(r2.action, 'skip_rain_animation');
    assert.equal(f.events[1], hr.SkipButWrap);

    // Already skipped -> waits.
    assert.equal(f.run({ rain: true }).status, 'waiting_for_rain');
    assert.equal(f.events.length, 2);

    // Transition to result screen -> dismiss image wrap, NEVER RemindButton.
    hr.WaterAniWrap.visible = false;
    hr.CollectedResultWrap.visible = true;
    hr.CollectedResultWrap.alpha = 1;
    const r3 = f.run({ rain: true });
    assert.equal(r3.status, 'action');
    assert.equal(r3.action, 'dismiss_rain_result');
    assert.equal(f.events[2], hr.CollectedResultImageWrap);
    assert.equal(f.events.includes(hr.RemindButton), false);
});

test('HeavyRain result waits while alpha < 1 before dismissing', () => {
    const f = fixture();
    const hr = heavyRainPopup(f);
    hr.CollectBtnWrap.visible = false;
    hr.WaterAniWrap.visible = false;
    hr.CollectedResultWrap.visible = true;
    hr.CollectedResultWrap.alpha = 0.5;

    assert.equal(f.run({ rain: true }).status, 'waiting_for_rain');
    assert.equal(f.events.length, 0);

    hr.CollectedResultWrap.alpha = 1;
    const r = f.run({ rain: true });
    assert.equal(r.action, 'dismiss_rain_result');
    assert.equal(f.events[0], hr.CollectedResultImageWrap);
    assert.equal(f.events.includes(hr.RemindButton), false);
});

test('HeavyRain collect guard blocks loading and paid labels', () => {
    const f = fixture();
    const hr = heavyRainPopup(f);
    hr.data.collectIsLoading = true;
    assert.equal(f.run({ rain: true }).status, 'waiting_for_rain');
    assert.equal(f.events.length, 0);

    hr.data.collectIsLoading = false;
    hr.CollectNowBtn.loading = true;
    assert.equal(f.run({ rain: true }).status, 'waiting_for_rain');
    assert.equal(f.events.length, 0);

    hr.CollectNowBtn.loading = false;
    hr.CollectNowBtn.label = 'Mua 5.000₫';
    assert.equal(f.run({ rain: true }).status, 'unknown_dialog');
    assert.equal(f.events.length, 0);
});

test('HeavyRainIcon taps Wrap only when raining, never when waiting, and expands collapsed RightIcons first', () => {
    const f = fixture();
    const wrapRef = f.node({ visible: true }, f.main);
    const expandBtn = f.node({ visible: true }, f.main);
    f.main.RightIcons = {
        currentState: 'collapsed',
        HeavyRainIconWrap: wrapRef,
        iconLists: [{ wrap: wrapRef, exist: true }],
        ExpandBtn: expandBtn
    };
    const icon = heavyRainIcon(f, 'raining', wrapRef);

    const r1 = f.run({ rain: true });
    assert.equal(r1.action, 'expand_right_icons');
    assert.equal(f.events[0], expandBtn);

    f.main.RightIcons.currentState = 'expanded';
    const r2 = f.run({ rain: true });
    assert.equal(r2.action, 'open_rainwater');
    assert.equal(f.events[1], icon.Wrap);

    // Waiting state is never tapped.
    const fWait = fixture();
    heavyRainIcon(fWait, 'waiting');
    const rw = fWait.run({ rain: true });
    assert.equal(rw.action, 'water');
    assert.equal(fWait.events[0], fWait.water);
});

test('HeavyRainIcon ignores loading state', () => {
    const f = fixture();
    const icon = heavyRainIcon(f, 'raining');
    icon.isLoading = true;
    const r = f.run({ rain: true });
    assert.equal(r.action, 'water');
    assert.equal(f.events.includes(icon.Wrap), false);
});

test('HeavyRainRemindPopup taps CloseIcon and never taps RemindBtn', () => {
    const f = fixture();
    const remind = f.node({}, f.pop);
    remind.RemindBtn = f.node({ label: 'Remind me' }, remind);
    remind.CloseIcon = f.node({}, remind);
    remind.Modal = {};

    const r = f.run({ rain: true });
    assert.equal(r.status, 'action');
    assert.equal(r.action, 'dismiss_rain_remind');
    assert.equal(f.events[0], remind.CloseIcon);
    assert.equal(f.events.includes(remind.RemindBtn), false);
});

test('options.rain false ignores HeavyRainIcon and treats HeavyRain popup as unknown_dialog', () => {
    const fIcon = fixture();
    const icon = heavyRainIcon(fIcon, 'raining');
    assert.equal(fIcon.run({ rain: false }).action, 'water');
    assert.equal(fIcon.events.includes(icon.Wrap), false);

    const fPop = fixture();
    heavyRainPopup(fPop);
    assert.equal(fPop.run({ rain: false }).status, 'unknown_dialog');
    assert.equal(fPop.events.length, 0);
});

test('Ask4WaterBtn opens friends list once and KOLPopup taps ReceiveBtn', () => {
    const f = fixture();
    const entry = f.node({ name: 'friendListEntry' }, f.main);
    const friendBtn = f.node({ ask4WaterImg: {} }, entry);

    const r1 = f.run({ friends: true });
    assert.equal(r1.status, 'action');
    assert.equal(r1.action, 'open_friends_list');
    assert.equal(f.events[0], friendBtn);

    // Next call does not re-open friend list.
    assert.equal(f.run({ friends: true }).action, 'water');
    assert.equal(f.events[1], f.water);

    // On Ask4WaterScene with KOLPopup visible, taps ReceiveBtn (and waits when loading).
    const fKol = fixture();
    friendsSceneFixture(fKol);
    const kol = fKol.node({ isLoading: true }, fKol.pop);
    kol.GiveWaterText = {};
    kol.ReceiveBtn = fKol.node({ label: 'Receive', loading: false }, kol);
    kol.Modal = {};

    assert.equal(fKol.run({ friends: true }).status, 'waiting_for_friends');
    assert.equal(fKol.events.length, 0);

    kol.isLoading = false;
    const rk = fKol.run({ friends: true });
    assert.equal(rk.action, 'collect_kol_water');
    assert.equal(fKol.events[0], kol.ReceiveBtn);
});

test('KOLPopup dispatches collect_kol_water at most once per session', () => {
    const fKol = fixture();
    friendsSceneFixture(fKol);
    const kol = fKol.node({ isLoading: false }, fKol.pop);
    kol.GiveWaterText = {};
    kol.ReceiveBtn = fKol.node({ label: 'Receive', loading: false }, kol);
    kol.Modal = {};

    const r1 = fKol.run({ friends: true });
    assert.equal(r1.status, 'action');
    assert.equal(r1.action, 'collect_kol_water');
    assert.equal(fKol.events.length, 1);

    // Subsequent ticks must not re-dispatch even if loading flags remain false.
    const r2 = fKol.run({ friends: true });
    assert.equal(r2.status, 'waiting_for_friends');
    assert.equal(fKol.events.length, 1);

    const r3 = fKol.run({ friends: true });
    assert.equal(r3.status, 'waiting_for_friends');
    assert.equal(fKol.events.length, 1);
});

test('non-friend rows, visitBtn, negative IDs, already-watered, loading, and offscreen rows are never tapped', () => {
    const f = fixture();
    const { scene, backBtn } = friendsSceneFixture(f);
    const list = scene.VirtualList;

    // syncTask and share non-friend rows
    const syncRow = f.node({ friendData: { id: 1, virtualListItemType: 'syncTask' } }, list);
    f.node({ name: 'friendSyncContactButton' }, syncRow);
    const shareRow = f.node({ friendData: { id: 2, virtualListItemType: 'share' } }, list);
    f.node({ name: 'friendInviteButton' }, shareRow);

    // Ineligible friend rows
    const kolRow = friendRow(f, list, -9999);
    const visitRow = friendRow(f, list, 10, { askVisible: false, visitVisible: true });
    const gaveRow = friendRow(f, list, 11, { gaveWater: true });
    const limitRow = friendRow(f, list, 12, { isFriendHelpLimit: true });
    const forbiddenRow = friendRow(f, list, 13, { temporarilyForbiddenHelp: true });
    const loadingRow = friendRow(f, list, 14, { loadingMutex: true });
    const animRow = friendRow(f, list, 15, { isPlayingAnimation: true });
    const spinnerRow = friendRow(f, list, 16, { loadingChild: true });
    const offscreenTop = friendRow(f, list, 17, { y: 10 }); // center y=30 < sTop=100
    const offscreenBottom = friendRow(f, list, 18, { y: 500 }); // center y=520 > sBottom=500

    const r = f.run({ friends: true });
    assert.equal(r.action, 'close_friends_list');
    assert.deepEqual(f.events, [backBtn]);
    for (const bad of [syncRow, shareRow, kolRow.ask, visitRow.visit, gaveRow.ask, limitRow.ask,
        forbiddenRow.ask, loadingRow.ask, animRow.ask, spinnerRow.ask, offscreenTop.ask, offscreenBottom.ask]) {
        assert.equal(f.events.includes(bad), false);
    }
});

test('eligible visible friend rows tap Ask4Help up to max 5 without re-tapping same ID', () => {
    const f = fixture();
    const { scene, backBtn } = friendsSceneFixture(f);
    const list = scene.VirtualList;
    const rows = [101, 102, 103, 104, 105, 106].map((id, i) => friendRow(f, list, id, { y: 120 + i * 50 }));

    for (let i = 0; i < 5; i++) {
        const r = f.run({ friends: true });
        assert.equal(r.action, 'water_friend');
        assert.equal(f.events[i], rows[i].ask);
    }

    // Cap of 5 reached: row 106 is NOT tapped, friends list closes.
    const closeRes = f.run({ friends: true });
    assert.equal(closeRes.action, 'close_friends_list');
    assert.equal(f.events[5], backBtn);
    assert.equal(f.events.includes(rows[5].ask), false);
});

test('AlertSkin noCancel taps OkBtn and marks friendsDone; alert with cancel returns unknown_dialog', () => {
    const f = fixture();
    const { backBtn, monsterLayer } = friendsSceneFixture(f);
    const alert = f.node({ currentState: 'noCancel' }, monsterLayer);
    alert.Title = {};
    alert.Content = { text: 'Daily limit reached' };
    alert.OkBtn = f.node({ label: 'OK' }, alert);
    alert.Modal = {};

    const r1 = f.run({ friends: true });
    assert.equal(r1.action, 'dismiss_friend_alert');
    assert.equal(f.events[0], alert.OkBtn);

    // After alert dismissed, closes friends list without trying to water rows.
    alert.visible = false;
    friendRow(f, f.c.egret_stages[0].$children.find((n) => n.PanelWrapper).VirtualList, 200);
    const r2 = f.run({ friends: true });
    assert.equal(r2.action, 'close_friends_list');
    assert.equal(f.events[1], backBtn);

    // Alert with cancel button returns unknown_dialog without tapping OkBtn.
    const fCancel = fixture();
    const { monsterLayer: mCancel } = friendsSceneFixture(fCancel);
    const cancelAlert = fCancel.node({ currentState: 'normal' }, mCancel);
    cancelAlert.Title = {};
    cancelAlert.Content = { text: 'Are you sure?' };
    cancelAlert.OkBtn = fCancel.node({ label: 'OK' }, cancelAlert);
    cancelAlert.Modal = {};
    assert.equal(fCancel.run({ friends: true }).status, 'unknown_dialog');
    assert.equal(fCancel.events.length, 0);
});

test('backLayer closes friends list only when Ask4WaterScene is visible and main is hidden', () => {
    const f = fixture();
    const { backBtn } = friendsSceneFixture(f);
    // Force main visible alongside Ask4WaterScene -> must NOT tap backLayer!
    f.main.visible = true;
    const r = f.run({ friends: true });
    assert.notEqual(r.action, 'close_friends_list');
    assert.equal(f.events.includes(backBtn), false);

    // Hide main and wait past 8s empty-list timeout -> closes via backLayer.
    f.main.visible = false;
    assert.equal(f.run({ friends: true }).status, 'waiting_for_friends');
    f.c.window.__shopeeFarmRunner.friendsWaitingAt = Date.now() - 9000;
    const rClose = f.run({ friends: true });
    assert.equal(rClose.action, 'close_friends_list');
    assert.equal(f.events[f.events.length - 1], backBtn);
});

test('options.friends false never opens friends list and rejects Ask4WaterScene', () => {
    const f = fixture();
    const entry = f.node({ name: 'friendListEntry' }, f.main);
    const friendBtn = f.node({ ask4WaterImg: {} }, entry);
    assert.equal(f.run({ friends: false }).action, 'water');
    assert.equal(f.events.includes(friendBtn), false);

    const fScene = fixture();
    friendsSceneFixture(fScene);
    assert.equal(fScene.run({ friends: false }).status, 'unknown_scene');
    assert.equal(fScene.events.length, 0);
});

test('dryRun plans rain and friend actions without dispatching or mutating state', () => {
    const f = fixture();
    heavyRainPopup(f);
    const r1 = f.run({ rain: true, dryRun: true });
    assert.equal(r1.status, 'planned');
    assert.equal(r1.action, 'collect_rainwater');
    assert.equal(f.events.length, 0);
    assert.equal(f.c.window.__shopeeFarmRunner.rainCollected, false);
    assert.equal(f.c.window.__shopeeFarmRunner.rainAttempted, false);

    const f2 = fixture();
    const { scene } = friendsSceneFixture(f2);
    friendRow(f2, scene.VirtualList, 301);
    const r2 = f2.run({ friends: true, dryRun: true });
    assert.equal(r2.status, 'planned');
    assert.equal(r2.action, 'water_friend');
    assert.equal(f2.events.length, 0);
    assert.equal(f2.c.window.__shopeeFarmRunner.friendsWatered, 0);
});

console.log(`${checks} state-transition and capability checks passed`);
