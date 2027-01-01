window.removeInteraction = true
window.removeAnimations = true
window.removeTurul = true
window.removeFishing = true
window.removeRenderingRange = true
window.alwaysAllowFlee = true
window.citiesRangeAndSpeed = true

window.isMobileDevice = false
window.shouldPartyBattle = false
window.partyBattleType = 0

window.activateAutoBattle = false
window.autoGather = false
window.autoFisher = false
window.autoQuest = false
window.autoQuestAccept = false
window.autoBattle = false
window.autoContinue = false
window.autoRefresh = false
window.autoWalk = 0
window.autoRaid = true
window.walkFrequency = 0
window.allowWalk = false
window.autoAttack = false
window.autoArena = false
window.hideMobs = false
window.runOutOfMana = true
window.alwaysTeleport = false
window.forceExitBattle = false
window.battleAttack = true
window.showImmuneMobs = false
window.autoExit = true
window.updateActive = false
window.onlyAttack = false
window.refreshLastWalk = false
window.onlyQuest = 0
window.onlyBosses = 0
window.totalExperience = 0
window.totalGold = 0
window.totalOrns = 0
window.ignoreBerserk = true
window.inBattle = false
window.allowNextTarget = true
window.currentUser = null
window.battleUser = null
window.battleEnemy = null
window.lastBattleResult = null
window.startBattleHpPercent = 0
window.attackThisBattle = 0
window.uneffectiveBattleAttempts = 0
window.currentZoom = 1.0
window.startPosition = null
window.partyBattleMob = null
window.raidsList = null
window.currentBotVersion = 2
window.mouseTimer = null
window.battleClicked = Date.now()
window.sessionStarted = Date.now()
window.lastWarning = Date.now()
window.lastWalk = Date.now()
window.lastBattle = Date.now()
window.battleInstanceTimestamp = Date.now()
window.lastAttackBattleInstance = window.battleInstanceTimestamp
window.walkDelay = 10000
window.attackOrder = ["Volley"]
window.spellToUse = ["summon chimera", "summon garm", "summon warg"]
window.availableSpells = null
window.minBelow = 0
window.maxAbove = 0
window.battleToIgnore = []
window.currentShopItems = []
window.purchaseList = []
window.codexMobList = ["Tower Guardian"]
window.blackMobList = []
window.immuneMobs = [
    "Greater Demon",
    "Lost Pharaoh",
    "Lizarr Lord",
    "Ghost",
    "Gheist",
    "Ghost",
    "Spooky Ghost",
    "Ancient Mimic",
    "Orichalcum Golem",
    "Terrifying Ghost",
    "Knight Sirus",
    "Mighty Mimic",
    "Arisen Great Gazer"
]
window.mobsToIgnore = window.immuneMobs
window.mouseUpEvent = document.createEvent("MouseEvents")
window.mouseUpEvent.initEvent("mouseup", true, true)
window.mouseDownEvent = document.createEvent("MouseEvents")
window.mouseDownEvent.initEvent("mousedown", true, true)
window.expBar = document.getElementById("expbar")

function randomIntFromInterval(min, max) {
    return Math.floor(Math.random() * (max - min + 1) + min)
}

// Reapply the injected profile after the defaults above. Do not replace its
// save/load functions with a second schema that drops Auto Battle settings.
window.loadProfile();
window.mobsToIgnore = window.showImmuneMobs ? [] : window.immuneMobs;

window.purchaseCart = function purchaseCart() {
    var curPurchase = window.purchaseList.pop(0);
    if (curPurchase === undefined || curPurchase === null) return
    if (curPurchase.buyItent != null) {
        curPurchase.buyItent()
    } else if (curPurchase.buyAll != null) {
        curPurchase.buyAll()
    }
    setTimeout(() => {
        document.getElementsByClassName("buttons-flex")[0].children[1].click()
    }, 250)
    setTimeout(window.purchaseCart, window.randomIntFromInterval(1200, 2100))
};

window.randomIntFromInterval = function randomIntFromInterval(min, max) {
    return Math.floor(Math.random() * (max - min + 1) + min)
};

//GIGA: END OF GLOBALS

import {
    aq as fa,
    ar as Be,
    an as z,
    as as Aa,
    at as Lt,
    au as Ee,
    av as Ct,
    $ as d,
    Y as ha,
    aw as _a,
    ax as Ze,
    ay as i,
    g as ba,
    _ as kt,
    c as M,
    b as We,
    r as $e,
    w as ya,
    T as va,
    o as k,
    f as Ia,
    d as Ut,
    B as Ea,
    ag as we,
    m as Vt,
    C as Sa,
    a as P,
    p as oe,
    v as et,
    az as tt,
    F as at,
    h as st,
    t as ne,
    aA as xt,
    aB as wa,
    aC as Ta,
    aD as Ra,
    a0 as Pa,
    q as Nt,
    a4 as Mt
} from "./vendor-Em-S4C9I.js";
(function() {
    try {
        var t = typeof window < "u" ? window : typeof global < "u" ? global : typeof globalThis < "u" ? globalThis : typeof self < "u" ? self : {};
        t.SENTRY_RELEASE = {
            id: "e7a89f8562fd90de33e32889d1bee56355e48c87"
        }
    } catch {}
})();
try {
    (function() {
        var t = typeof window < "u" ? window : typeof global < "u" ? global : typeof globalThis < "u" ? globalThis : typeof self < "u" ? self : {},
            e = new t.Error().stack;
        e && (t._sentryDebugIds = t._sentryDebugIds || {}, t._sentryDebugIds[e] = "ad480ba1-d13b-4026-8459-6eafc27de2b1", t._sentryDebugIdIdentifier = "sentry-dbid-ad480ba1-d13b-4026-8459-6eafc27de2b1")
    })()
} catch {}
const b = fa(),
    ho = "quest_accepted",
    _o = "quest_monster_killed",
    Oa = "quests_updated",
    bo = "refresh_monster_quest_status",
    Da = "quest_notifications_requested",
    La = "guidance_found",
    jt = "area_updated",
    yo = "hometown_updated",
    vo = "expand_areas",
    Io = "location_updated",
    Ca = "location_found",
    Eo = "last_location_needed",
    So = "world_entity_defeated",
    wo = "hunting_site_cleared",
    To = "memory_completed",
    ka = "cloud_save_loaded",
    ot = "partyable_battle",
    Ro = "clan_updated",
    Po = "player_character_defeated",
    Oo = "player_properties_updated",
    Ua = "building_updated",
    Do = "context_updated",
    Lo = "leave_town_intent",
    Co = "leave_deep_dungeon_intent",
    ko = "auto_heal_intent",
    Uo = "use_item_intent",
    Vo = "runeshop_intent",
    Ge = "player_updated",
    xo = "chat_reset",
    No = "chat_spoken",
    Mo = "chat_reacted",
    Bt = "player_inventory_updated",
    jo = "player_inventory_dirtied",
    Va = "language_changed",
    xa = "game_resumed",
    Na = "runeshop_purchase",
    Bo = "player_levelled_up",
    Go = "scene_character_moved",
    zo = "scene_camera_panned",
    Ho = "scene_camera_reset",
    Qo = "scene_camera_drawn",
    Fo = "mitt_playerbar_opened",
    qo = "open_skills",
    ge = window.REALM,
    Ma = "6ccf8d44e64ef9519c93cc24ddd23258",
    ja = 200,
    Ba = 10,
    Ga = 200;
let Ue, Ve, xe, Ne, Me, je;
const za = "https://play.google.com/store/apps/details?id=com.playorna.codex",
    Ha = "https://apps.apple.com/us/app/the-codex-official-orna-guide/id6814525200";
if (ge === "gps") Ue = "https://fc5965df166fc16b1cced24bc4179f64@o4509798329024512.ingest.us.sentry.io/4509798345801728", Ve = "https://play.google.com/store/apps/details?id=playorna.com.orna", xe = "market://details?id=playorna.com.orna", Ne = "https://apps.apple.com/us/app/orna-a-geo-rpg/id1451775309", Me = "https://discord.gg/orna", je = "Orna: The GPS RPG";
else if (ge === "avalon") Ue = "https://63b8ab225882e762b8a8421939942b31@o4509798329024512.ingest.us.sentry.io/4509798340165632", Ve = "https://play.google.com/store/apps/details?id=com.avalon.rpg", xe = "market://details?id=com.avalon.rpg", Ne = "https://apps.apple.com/us/app/hero-of-aethric-classic-rpg/id1645196122", Me = "https://discord.gg/XfCq8waEgf", je = "Hero of Aethric: Orna RPG";
else throw new Error(`Unknown realm: ${ge}`);
const Gt = [{
        name: "English (US)",
        key: "en",
        meta: "American English",
        icon: "img/flags/us.png",
        enabled: !0
    }, {
        name: "English (UK)",
        key: "en_GB",
        meta: "British English",
        icon: "img/flags/uk.png",
        enabled: !0
    }, {
        name: "English (CA)",
        key: "en_CA",
        meta: "Canadian English",
        icon: "img/flags/canada.png",
        enabled: !0
    }, {
        name: "English (AU)",
        key: "en_AU",
        meta: "Australian English",
        icon: "img/flags/australia.png",
        enabled: !0
    }, {
        name: "Français",
        key: "fr",
        meta: "Traduit par la communauté",
        icon: "img/flags/france.png",
        enabled: !0
    }, {
        name: "Español",
        key: "es",
        meta: "Traducido por la comunidad",
        icon: "img/flags/spain.png",
        enabled: !0
    }, {
        name: "Русский",
        key: "ru",
        meta: "Перевод от сообщества",
        icon: "img/flags/russia.png",
        enabled: !0
    }, {
        name: "Українська мова",
        key: "uk",
        meta: "Переклад громади",
        icon: "img/flags/ukraine.png",
        enabled: !0
    }, {
        name: "Deutsch",
        key: "de",
        meta: "Übersetzt von der Spielergemeinde",
        icon: "img/flags/germany.png",
        enabled: !0
    }, {
        name: "Italiano",
        key: "it",
        meta: "Tradotto dalla comunità",
        icon: "img/flags/italy.png",
        enabled: !0
    }, {
        name: "Português do Brasil",
        key: "pt_BR",
        meta: "Traduzido pela comunidade",
        icon: "img/flags/brasil.png",
        enabled: !0
    }, {
        name: "Čeština",
        key: "cs",
        meta: "Přeloženo komunitou",
        icon: "img/flags/czech.png",
        enabled: !0
    }, {
        name: "Polski",
        key: "pl",
        meta: "Przetłumaczone przez społeczność",
        icon: "img/flags/poland.png",
        enabled: !0
    }, {
        name: "日本語",
        key: "ja",
        meta: "コミュニティによる翻訳",
        icon: "img/flags/japan.png",
        enabled: !0
    }, {
        name: "Tiếng Việt",
        key: "vi",
        meta: "Do cộng đồng dịch",
        icon: "img/flags/vietnam.png",
        enabled: !0
    }, {
        name: "Bahasa Indonesia",
        key: "id",
        meta: "Diterjemahkan oleh komunitas",
        icon: "img/flags/indonesia.png",
        enabled: !0
    }, {
        name: "繁體中文",
        key: "zh_Hant",
        meta: "由社區翻譯",
        icon: "img/flags/taiwan.png",
        enabled: !0
    }, {
        name: "简体中文",
        key: "zh_Hans",
        meta: "由社区翻译",
        icon: "img/flags/china.png",
        enabled: !0
    }, {
        name: "한국어",
        key: "ko",
        meta: "커뮤니티에서 번역",
        icon: "img/flags/korea.png",
        enabled: !0
    }, {
        name: "Nederlands",
        key: "nl",
        meta: "Vertaald door de gemeenschap",
        icon: "img/flags/netherlands.png",
        enabled: !0
    }, {
        name: "Norsk bokmål",
        key: "nb_NO",
        meta: "Oversatt av samfunnet",
        icon: "img/flags/norway.png",
        enabled: !0
    }, {
        name: "Română",
        key: "ro",
        meta: "Tradus de comunitate",
        icon: "img/flags/romania.png",
        enabled: !1
    }, {
        name: "Magyar",
        key: "hu",
        meta: "Fordította a közösség",
        icon: "img/flags/hungary.png",
        enabled: !0
    }],
    Qa = window.STATIC_URL,
    Fa = window.SERVER_URI,
    qa = window.CHAT_URI,
    Xa = Gt.map(t => t.key),
    Ja = "2e6/AJ,kr85%{qE)ZQL%,a;=dte}Ga:5",
    zt = window.DEBUG || !1,
    Ht = window.SANDBOX || !1,
    Ya = !1,
    Qt = Object.freeze(Object.defineProperty({
        __proto__: null,
        get APP_NAME() {
            return je
        },
        get APP_STORE_URI() {
            return Ne
        },
        CHAT_URI: qa,
        CODEX_APP_STORE_URI: Ha,
        CODEX_GOOGLE_PLAY_URI: za,
        DEBUG: zt,
        get DEEP_GOOGLE_PLAY_URI() {
            return xe
        },
        get DISCORD_URI() {
            return Me
        },
        EARLY_ACCESS: Ya,
        get GOOGLE_PLAY_URI() {
            return Ve
        },
        KINGDOM_CREATE_LEVEL: ja,
        KINGDOM_JOIN_LEVEL: Ba,
        KINGDOM_MAX_MINIMUM_LEVEL: Ga,
        LANGUAGES: Xa,
        LANGUAGES_EXPANDED: Gt,
        MIXPANEL_TOKEN: Ma,
        REALM: ge,
        S: Ja,
        SANDBOX: Ht,
        get SENTRY_DSN() {
            return Ue
        },
        SERVER_URI: Fa,
        STATIC_URL: Qa
    }, Symbol.toStringTag, {
        value: "Module"
    })),
    l = Qt,
    Ft = t => l.STATIC_URL + t,
    Ka = t => {
        if (!t) return null;
        try {
            const e = JSON.parse(t);
            return e && typeof e == "object" ? e : null
        } catch {
            return null
        }
    },
    Za = t => t ? t.manufacturer && /mediatek/i.test(t.manufacturer) ? !0 : [t.model, t.hardware].some(e => !!e && /^mt\d/i.test(e)) : !1,
    o = l.SERVER_URI,
    Xo = `${o}/api/server/`,
    Wa = `${o}/api/player/`,
    Jo = `${o}/api/follower/`,
    Yo = `${o}/api/rewards/`,
    Ko = `${o}/api/notifications/`,
    Zo = `${o}/api/daily/`,
    $a = `${o}/api/news/`,
    Wo = `${o}/api/messages/`,
    $o = `${o}/api/properties/`,
    en = `${o}/api/me/job/`,
    tn = `${o}/api/me/subjob/`,
    an = `${o}/api/me/job/celestial/`,
    sn = `${o}/api/me/appearance/`,
    on = `${o}/api/me/loadout/`,
    nn = `${o}/api/me/stats/`,
    es = `${o}/api/companions/`,
    rn = `${o}/api/signin/`,
    ln = `${o}/api/signup/`,
    ts = `${o}/api/signout/`,
    cn = `${o}/api/validate/`,
    un = `${o}/api/logincode/request/`,
    dn = `${o}/api/logincode/consume/`,
    as = `${o}/api/delete/`,
    pn = `${o}/api/unflag/`,
    mn = `${o}/api/inventory/`,
    gn = `${o}/api/item/`,
    ss = `${o}/api/itembasket/`,
    fn = `${o}/api/monsters/`,
    An = `${o}/api/area/`,
    hn = `${o}/api/arena/`,
    _n = `${o}/api/shops/`,
    bn = `${o}/api/shops/arrange/`,
    yn = `${o}/api/pois/`,
    vn = `${o}/api/chat/`,
    In = `${o}/api/help/`,
    qt = `${o}/api/shopkeeper/`,
    En = `${o}/api/block/`,
    Sn = `${o}/api/runeshop/v2/`,
    wn = `${o}/api/runeshop/tokens/`,
    os = `${o}/api/chest/`,
    Tn = `${o}/api/clans/`,
    Rn = `${o}/api/clans/quests/`,
    Pn = `${o}/api/clans/crusades/`,
    On = `${o}/api/clans/members/`,
    Dn = `${o}/api/clans/options/`,
    Ln = `${o}/api/clans/permissions/`,
    Cn = `${o}/api/clans/research/`,
    kn = `${o}/api/clans/leaderboard/`,
    Un = `${o}/api/clans/profile/`,
    Vn = `${o}/api/clans/runeshop/`,
    xn = `${o}/api/clans/activity/`,
    Nn = `${o}/api/clans/war/replay/`,
    Mn = `${o}/api/raids/`,
    jn = `${o}/api/raids/options/`,
    Bn = `${o}/api/activity/`,
    Gn = `${o}/api/party/`,
    zn = `${o}/api/party/member/`,
    Hn = `${o}/api/party/invite/`,
    Qn = `${o}/api/friends/`,
    Fn = `${o}/api/friends/invite/`,
    Xt = `${o}/api/token/`,
    Jt = `${o}/api/purchase/`,
    qn = `${o}/api/profile/`,
    Xn = `${o}/api/hometown/`,
    Jn = `${o}/api/build/`,
    Yn = `${o}/api/leaderboard/`,
    Kn = `${o}/api/leaderboard/regional/`,
    Zn = `${o}/api/leaderboard/pvp/`,
    Wn = `${o}/api/leaderboard/guild/`,
    $n = `${o}/api/eventhub/`,
    ei = `${o}/api/archpaths/`,
    ti = `${o}/api/settlement/`,
    ai = `${o}/api/settlement/plunders/`,
    si = `${o}/api/settlement/soapstone/`,
    oi = `${o}/api/invasions/`,
    ni = `${o}/api/compass/`,
    ii = `${o}/api/codex/v2/`,
    ns = `${o}/api/codex/completed/`,
    ri = `${o}/api/worldraid/`,
    li = `${o}/api/otherrealms/`,
    ci = `${o}/api/othersouls/`,
    ui = `${o}/api/othersoul/`,
    di = `${o}/api/terra/`,
    pi = `${o}/api/story/`,
    mi = `${o}/api/fishing/`,
    gi = `${o}/api/memoryhunt/`,
    fi = `${o}/api/towers/`,
    Ai = `${o}/api/towersession/`,
    hi = `${o}/api/monuments/`,
    _i = `${o}/api/monumentsession/`,
    bi = `${o}/api/deep_dungeons_session/`,
    yi = `${o}/api/guildtrials/`,
    vi = `${o}/api/adventurer/`,
    Ii = `${o}/api/traveler/`,
    Ei = `${o}/api/context/`,
    Si = `${o}/api/world/`,
    wi = `${o}/api/riftbreaks/`,
    Ti = `${o}/api/anguish/`,
    Ri = `${o}/api/dungeon/`,
    Pi = `${o}/api/coliseum/`,
    Oi = `${o}/api/equip/`,
    Di = `${o}/api/equipset/`,
    Li = `${o}/api/unequip/`,
    Ci = `${o}/api/spells/equip/`,
    ki = `${o}/api/goals/`,
    Ui = `${o}/api/quests/`,
    Vi = `${o}/api/quests/tracker/`,
    xi = `${o}/api/astraltree/`,
    Ni = `${o}/api/quests/npc/`,
    Mi = `${o}/api/quests/shop/`,
    ji = `${o}/api/quests/story/`,
    Bi = `${o}/api/quests/daily/`,
    Gi = `${o}/api/quests/clan/`,
    zi = `${o}/api/quests/guild/`,
    Hi = `${o}/api/quests/discovery/`,
    Qi = `${o}/api/map/`,
    Fi = `${o}/api/region/`,
    qi = `${o}/api/towns/`,
    Xi = `${o}/api/towns/tracker/`,
    Ji = `${o}/api/towns/arrange/`,
    Yi = `${o}/api/towns/rename/`,
    Ki = t => Array.from(Array(t).keys()),
    U = function(t, e) {
        return parseFloat((Math.random() * (e - t) + t).toFixed(10))
    },
    Zi = function(t, e) {
        return Math.floor(Math.random() * (e - t)) + t
    },
    Wi = function(t) {
        return t[Math.floor(Math.random() * t.length)]
    },
    Te = () => {
        const t = Math.random,
            e = [t().toString(36), t().toString(36), t().toString(36)];
        return e[0] + e[1] + e[2]
    },
    $i = () => {
        const t = He,
            e = [t().toString(36), t().toString(36), t().toString(36)];
        return e[0] + e[1] + e[2]
    },
    er = function(t) {
        return {
            latitude: U(parseFloat(t.latitude.toString()) - 2e-4, parseFloat(t.latitude.toString()) + 2e-4),
            longitude: U(parseFloat(t.longitude.toString()) - 2e-4, parseFloat(t.longitude.toString()) + 2e-4)
        }
    },
    tr = function(t) {
        return {
            latitude: U(parseFloat(t.latitude.toString()) - 5e-4, parseFloat(t.latitude.toString()) + 5e-4),
            longitude: U(parseFloat(t.longitude.toString()) - 5e-4, parseFloat(t.longitude.toString()) + 5e-4)
        }
    },
    ar = function(t) {
        return {
            latitude: U(parseFloat(t.latitude.toString()) - .001, parseFloat(t.latitude.toString()) + .001),
            longitude: U(parseFloat(t.longitude.toString()) - .001, parseFloat(t.longitude.toString()) + .001)
        }
    },
    sr = function(t) {
        return {
            latitude: U(parseFloat(t.latitude.toString()) - 1e-4, parseFloat(t.latitude.toString()) + 1e-4),
            longitude: U(parseFloat(t.longitude.toString()) - 1e-4, parseFloat(t.longitude.toString()) + 1e-4)
        }
    },
    is = (t, e = 0, a = 9999999) => Math.min(Math.max(t, e), a),
    ze = (t, e) => ({
        x: e.x - t.x,
        y: e.y - t.y
    }),
    Yt = (t, e) => {
        const a = ze(t, e);
        return Math.hypot(a.x, a.y)
    },
    rs = (t, e) => {
        const a = ze(t, e);
        return a.x * a.x + a.y * a.y
    };
let W = 123456789,
    $ = 987654321;
const _e = 4294967295,
    or = t => {
        W = 123456789 + t & _e, $ = 987654321 - t & _e
    },
    He = () => {
        $ = 36969 * ($ & 65535) + ($ >> 16) & _e, W = 18e3 * (W & 65535) + (W >> 16) & _e;
        let t = ($ << 16) + (W & 65535) >>> 0;
        return t /= 4294967296, t
    },
    nr = function(t, e) {
        return Math.floor(He() * (e - t)) + t
    },
    ls = function(t) {
        for (let e = t.length - 1; e > 0; e--) {
            const a = Math.floor(He() * (e + 1)),
                s = t[e];
            t[e] = t[a], t[a] = s
        }
        return t
    },
    ir = function(t) {
        const e = [...t];
        return ls(e)[0]
    },
    rr = t => 2.70158 * t * t * t - 1.70158 * t * t,
    lr = t => 1 - Math.pow(1 - t, 5),
    cr = t => t,
    ur = t => t.split("").reduce((e, a) => (e << 5) - e + a.charCodeAt(0) | 0, 0),
    dr = (t, e, a) => t * (1 - a) + e * a,
    pr = (t, e, a) => {
        const s = is((a - t) / (e - t), 0, 1);
        return s * s * (3 - 2 * s)
    },
    cs = t => t.reduce((e, a) => e.concat(Array.isArray(a) ? cs(a) : a), []),
    mr = t => t.reduce((e, a) => e.concat(a), []),
    gr = t => t.reduce((e, a) => e + a, 0),
    us = t => JSON.stringify(t, null, 2);

function ds(t) {
    if (window.DEBUG) throw new Error(`Didn't expect to get here, but got
${us(t)}`)
}
const fr = (t, e) => {
        const a = e.x - t.x,
            s = e.y - t.y;
        if (a === 0 && s > 0) return "down";
        if (a === 0 && s < 0) return "up";
        if (a > 0 && s === 0) return "right";
        if (a < 0 && s === 0) return "left";
        if (a > 0 && s > 0) return "down-right";
        if (a > 0 && s < 0) return "up-right";
        if (a < 0 && s > 0) return "down-left";
        if (a < 0 && s < 0) return "up-left";
        throw new Error("Invalid direction")
    },
    Ar = t => {
        switch (t) {
            case "up":
                return 0;
            case "down":
                return Math.PI;
            case "left":
                return -Math.PI / 2;
            case "right":
                return Math.PI / 2;
            case "up-left":
                return -Math.PI / 4;
            case "up-right":
                return Math.PI / 4;
            case "down-left":
                return -Math.PI / 4 * 3;
            case "down-right":
                return Math.PI / 4 * 3;
            default:
                return ds(t), 0
        }
    },
    Kt = t => t - Math.floor(t),
    hr = (t, e, a, s, n) => {
        const r = (t * a + s) % n;
        return Kt(r / e) - .5
    },
    _r = (t, e, a, s) => {
        const n = (t * e + a) % s;
        return Kt(n)
    },
    ps = Date.now.bind(Date),
    Zt = Qt,
    ms = Zt.SERVER_URI.replace("http://", "ws://").replace("https://", "wss://"),
    gs = `${ms}/socket/`,
    fe = new Be({
        max: 25
    }),
    fs = new Be({
        max: 5
    });
class As {
    constructor() {
        this._socket = null, this.scopeListeners = {}, this.openListeners = [], this.lastMessage = null, this.validateTimeout = null, this.heartbeatInterval = null, this.draining = !1, this.messageQueue = [], this.openCallbacks = [], this.callbacks = new Be({
            max: 100
        })
    }
    disconnected() {
        return !this._socket || this._socket.readyState != z.OPEN
    }
    send(e, a, s, n) {
        n && (this.errorCallback = n), this.connect(() => {
            const r = R.get();
            if (this._socket && this._socket.readyState === z.OPEN) {
                const c = {
                    method: a,
                    data: s,
                    scope: e
                };
                r && (c.sid = r), this._socket.send(JSON.stringify(c))
            } else n == null || n()
        })
    }
    ping() {
        var e;
        this._socket && ((e = this._socket) == null || e.send(JSON.stringify({
            method: "ping",
            scope: "ping"
        })))
    }
    registerScope(e, a) {
        this.callbacks.set(e, a)
    }
    clearScope(e) {
        this.callbacks.del(e)
    }
    listen(e, a) {
        this.scopeListeners[e] = a
    }
    onOpen(e) {
        this.openListeners.push(e)
    }
    handleMessage(e) {
        this.lastMessage = ps(), this.validateTimeout && window.clearTimeout(this.validateTimeout), this.messageQueue.push(e), this.drain()
    }
    drain() {
        if (!this.draining) {
            this.draining = !0;
            const e = this.messageQueue.shift();
            if (e) try {
                this.processMessage(e, () => {
                    this.draining = !1, this.drain()
                })
            } catch (a) {
                console.error("error in socket handling, continuing.", a), this.draining = !1, this.drain()
            } else this.draining = !1
        }
    }
    processMessage(e, a) {
        var n, r;
        const s = JSON.parse(e.data);
        if (!s.success) s.message && (Je(s.message), s.scope == "lobby" && (Q.lobby = null)), (n = this.errorCallback) == null || n.call(this);
        else if (s.scope && s.scope != "ping") {
            if (s.scope == "partybattle") {
                const c = s.result;
                for (const [g, E] of Object.entries(c)) {
                    const Se = ((r = A.battle) == null ? void 0 : r.uuid) == (E == null ? void 0 : E.uuid);
                    if (E == null && (fe.del(g), Se)) {
                        window.partyBattleMob = g; //GIGA: Add party battle monster to variable for quick access
                        b.emit(ot, [g, E]), _.groupVersion++;
                        continue
                    }
                    Se || (E && fe.set(g, E), window.partyBattleMob = g, b.emit(ot, [g, E]), _.groupVersion++)
                }
            } else if (s.scope == "lobby") Q.lobby = s.result;
            else if (s.scope == "partyinvite") Q.partyInvite = s.result;
            else if (s.scope == "battle") {
                const c = s.result;
                c != null && (qe(c, () => {
                    A.battle = null
                }), c.is_active || fe.del(c.entity_uuid)), setTimeout(() => {
                    a()
                }, 100);
                return
            } else if (s.scope in this.scopeListeners) this.scopeListeners[s.scope](s.result);
            else if (this.callbacks.has(s.scope)) {
                const c = this.callbacks.get(s.scope);
                c == null || c(s.success, s.result)
            }
        }
        a()
    }
    connect(e) {
        if (this._socket && this._socket.readyState == z.OPEN) {
            e == null || e();
            return
        }
        if (e && this.openCallbacks.push(e), this._socket && this._socket.readyState != z.CONNECTING) {
            console.log("reconnecting socket"), this._socket.reconnect();
            return
        }
        if (!this._socket) {
            this._socket = new z(gs, void 0, {
                minReconnectionDelay: 1e3,
                maxReconnectionDelay: 1e4,
                reconnectionDelayGrowFactor: 1.3
            });
            const a = this._socket;
            this._socket.onmessage = s => {
                this.handleMessage(s)
            }, this._socket.onopen = () => {
                var s, n;
                console.info("socket connected"), this.getstate(), (s = this.connectCallback) == null || s.call(this);
                for (const r of this.openListeners) r();
                for (; this.openCallbacks.length;)(n = this.openCallbacks.shift()) == null || n()
            }, this._socket.onerror = s => {
                console.error("Socket error, reconnecting", s), a.reconnect(), this.errorCallback && (this.errorCallback(), this.errorCallback = null)
            }, this.heartbeatInterval = window.setInterval(() => {
                this.ping()
            }, Zt.DEBUG ? 2e3 : 6e4)
        }
    }
    disconnect() {
        var e;
        (e = this._socket) == null || e.close()
    }
    reconnect() {
        var e;
        this._socket && this._socket.readyState == z.OPEN && ((e = this._socket) == null || e.reconnect())
    }
    getstate() {
        this.send("getstate", "getstate", {})
    }
    touch(e, a) {
        this.send("touch", "touch", {
            uuid: e,
            state_id: a
        }, null)
    }
    joinBattle(e, a, s) {
        const n = Te();
        this.registerScope(n, a), this.send(n, "join", {
            uuid: e
        }, s)
    }
    requestLobby(e, a) {
        const s = Te();
        this.registerScope(s, (n, r) => {
            n && r && (Q.lobby = r, fs.set(r.uuid, a))
        }), this.send(s, "lobby", e)
    }
    joinLobby(e) {
        this.send("joinlobby", "joinlobby", {
            uuid: e
        })
    }
    leaveLobby(e) {
        this.send("leavelobby", "leavelobby", {
            uuid: e
        })
    }
    requestBattle(e, a, s) {
        const n = Te();
        this.registerScope(n, a), this.send(n, "battle", e, s)
    }
}
const J = new As;
window.socket = J;
const nt = 100;
class hs {
    constructor(e) {
        this.intent = e, this.count = 1, this.refreshTimestamp()
    }
    refreshTimestamp() {
        this.lastTimestamp = Date.now()
    }
}
class _s {
    constructor() {
        this._dataStore = []
    }
    _createIntent(e) {
        this._dataStore.push(new hs(e))
    }
    pushIntent(e) {
        try {
            if (this._dataStore.length == 0) {
                this._createIntent(e);
                return
            }
            const a = this._dataStore[this._dataStore.length - 1];
            a.intent === e ? (a.count++, a.refreshTimestamp()) : this._createIntent(e), this._dataStore.length > nt && this.trimDataStore()
        } catch {}
    }
    trimDataStore() {
        this._dataStore = this._dataStore.reverse().slice(0, nt).reverse()
    }
    renderToString() {
        try {
            const e = Date.now(),
                a = r => {
                    const c = e - r;
                    return c < 1e3 ? `${c}ms` : c < 6e4 ? `${(c/1e3).toFixed(3)}s` : c < 36e5 ? `${(c/6e4).toFixed(3)}m` : "Too Long"
                },
                s = (r, c) => `${r},${c.intent}(x${c.count} @${a(c.lastTimestamp)})`;
            return this._dataStore.reduceRight(s, "").replace(/^,/, "").slice(0, 1e3)
        } catch {
            return ""
        }
    }
}
const bs = new _s,
    Y = new Aa.UAParser(window.navigator.userAgent).getResult();
let u = null,
    m = null,
    it = l.GOOGLE_PLAY_URI;
var Pt, Ot;
Y.os.name === "Android" && window.Android ? (u = window.Android, it = l.DEEP_GOOGLE_PLAY_URI) : (Y.os.name === "iOS" || (Pt = Y.os.name) != null && Pt.includes("Mac OS")) && ((Ot = Y.browser.name) != null && Ot.includes("Safari") || Y.browser.name === "WebKit") && (m = window.webkit ?? null, it = l.APP_STORE_URI);
var Dt;
const br = Za(Ka((Dt = u == null ? void 0 : u.getSocInfo) == null ? void 0 : Dt.call(u))),
    ys = (t, e) => {
        switch (t) {
            case "sign_up":
                return ["fb_mobile_complete_registration", {}];
            case "level_up":
                return ["fb_mobile_level_achieved", {
                    fb_level: String(e.level)
                }];
            case "user_activated":
                return ["user_activated", {}];
            default:
                return null
        }
    },
    vs = (t, e) => {
        u != null && u.logMetaEvent && u.logMetaEvent(t, JSON.stringify(e)), m && m.messageHandlers.jsinterface.postMessage({
            method: "logMetaEvent",
            name: t,
            params: e
        })
    },
    yr = (t, e) => {
        try {
            e = e || {}, console.log(t, e), u && u.logEvent(t, JSON.stringify(e));
            const a = ys(t, e);
            a && vs(...a)
        } catch {}
    },
    vr = t => {
        if (u) {
            const e = u.getIDToken();
            t && e && e != t.token && x(Xt, {
                token: e
            }).then(() => {
                t.token = e
            })
        }
    },
    Ir = (t, e) => {
        u && u.setIdentity(t, JSON.stringify(e))
    },
    Er = t => {
        u && u.setSessionId(t), m && m.messageHandlers.jsinterface.postMessage({
            method: "setSessionId",
            sessionid: t
        })
    },
    Sr = t => {
        u && u.setReportingMetadata && u.setReportingMetadata(JSON.stringify({
            scene: _.scene,
            location: Ae.location ? `${Ae.location.x}:${Ae.location.y}` : "",
            inbattle: !!A.battle,
            inmap: _.overviewMapOpen || _.townMapOpen,
            intentlog: bs.renderToString(),
            ...t
        }))
    },
    wr = t => u != null && u.share ? (u.share(t), Promise.resolve(!0)) : m ? (m.messageHandlers.jsinterface.postMessage({
        method: "share",
        text: t
    }), Promise.resolve(!0)) : navigator.share ? navigator.share({
        text: t
    }).then(() => !0, e => (e == null ? void 0 : e.name) === "AbortError") : Promise.resolve(!1),
    Tr = () => {
        var t;
        if (u) u.openReview();
        else if (m)(t = m.messageHandlers) == null || t.jsinterface.postMessage({
            method: "openReview"
        });
        else return;
        localStorage.setItem("review_prompted", "1")
    };
class Is {
    constructor() {
        this.onLocationUpdate = (e, a) => {
            b.emit(Ca, {
                latitude: e,
                longitude: a
            })
        }
    }
    setReferrer(e) {
        p.referrer = e
    }
    consumePurchase(e) {
        const a = () => {
            const s = p.pendingOrder;
            s != null && V(Jt, {
                uuid: e,
                item_id: s.itemId,
                for: s.for,
                kingdom: s.kingdom ?? "",
                source: s.source
            }).then(n => {
                n.data.success && (n.data.result && (n.data.result.gifted = s.for != "", Xe.stack.push(n.data.result)), p.pendingOrder = null, b.emit(Ge), b.emit(Bt), b.emit(Na), b.emit(jt), p.blocked = !1)
            }).catch(() => {
                setTimeout(() => {
                    a()
                }, 2e3)
            })
        };
        a()
    }
    onTokenUpdate(e) {
        x(Xt, {
            token: e
        }).then(() => {})
    }
    grantPermission(e) {
        Ls[e] = !0
    }
    unblockUI() {
        p.blocked = !1, p.blockedMessage = ""
    }
    pause() {
        p.paused = !0
    }
    resume() {
        p.paused = !1, b.emit(xa), J.reconnect()
    }
    googleGamesConnected() {
        p.googleGamesConnected = !0
    }
    addSkuDetails(e, a) {
        Ts.details[e] = a
    }
    loadExternalDataFromAndroid(e) {
        e && R.loadExternalDataFromAndroid(e)
    }
}
const Rr = window.appinterface = new Is,
    rt = t => {
        var e, a;
        (a = (e = m == null ? void 0 : m.messageHandlers) == null ? void 0 : e.jsinterface) == null || a.postMessage(t)
    },
    lt = {
        get supported() {
            return !!(u || m)
        },
        connect() {
            u ? u.connectGame() : rt({
                method: "connectGame"
            })
        },
        sync(t, e) {
            u ? u.sync(t, e) : rt({
                method: "sync",
                data: t,
                snapshot: e
            })
        }
    },
    K = "s",
    ie = "d",
    S = "m",
    ct = "t",
    Wt = "fav_chars";
let ut = !1;
const R = {
        get() {
            return localStorage.getItem(K)
        },
        put(t) {
            t !== localStorage.getItem(K) && (localStorage.setItem(K, t), R.sync({}, !0))
        },
        clear() {
            localStorage.removeItem(K)
        },
        getDeviceId() {
            const t = localStorage.getItem(ie);
            if (t) return t;
            const e = Math.random().toString(36) + Math.random().toString(36) + Math.random().toString(36);
            return localStorage.setItem(ie, e), e
        },
        getTokens() {
            const t = localStorage.getItem(S);
            if (t) try {
                return JSON.parse(t)
            } catch {
                return null
            }
            return null
        },
        hasToken(t) {
            const e = localStorage.getItem(S);
            if (e) try {
                return t.uuid in JSON.parse(e)
            } catch {
                return !1
            }
            return !1
        },
        putPlayerWithToken(t) {
            let e = null;
            try {
                e = JSON.parse(localStorage.getItem(S) || "{}")
            } catch {}
            e = e || {}, e[t.uuid] = t, localStorage.setItem(S, JSON.stringify(e)), R.sync({}, !0)
        },
        updatePlayerToken(t) {
            let e = null;
            try {
                e = JSON.parse(localStorage.getItem(S) || "{}")
            } catch {}
            e = e || {}, t.uuid in e && (e[t.uuid].username = t.username, e[t.uuid].email = t.email, e[t.uuid].sprite = t.sprite, e[t.uuid].level = t.level, e[t.uuid].job = t.job, localStorage.setItem(S, JSON.stringify(e)), R.sync())
        },
        forgetPlayerToken(t) {
            let e = null;
            try {
                e = JSON.parse(localStorage.getItem(S) || "{}")
            } catch {}
            e = e || {}, t.uuid in e && (delete e[t.uuid], localStorage.setItem(S, JSON.stringify(e)), R.sync({}, !0))
        },
        loadExternalDataFromAndroid(t) {
            const e = localStorage.getItem(ct);
            if (!(e != null && t.t && t.t <= parseInt(e, 10)) && !ut && t.m && t.d) {
                const a = localStorage.getItem(S),
                    s = a ? JSON.parse(a) : {},
                    n = t.m ? JSON.parse(t.m) : {},
                    r = {
                        ...s,
                        ...n
                    };
                localStorage.setItem(S, JSON.stringify(r)), localStorage.setItem(ie, t.d), ut = !0, b.emit(ka)
            }
        },
        sync(t, e = !1) {
            if (lt.supported) {
                const a = Date.now();
                t = t || {}, t.s = localStorage.getItem(K), t.d = localStorage.getItem(ie), t.m = localStorage.getItem(S), t.t = a, lt.sync(JSON.stringify(t), e), localStorage.setItem(ct, a.toString())
            }
        }
    },
    Qe = () => {
        const t = localStorage.getItem(Wt);
        return t ? JSON.parse(t) : []
    },
    Fe = t => {
        localStorage.setItem(Wt, JSON.stringify(t))
    },
    Es = t => {
        const e = Qe();
        e.includes(t) || (e.push(t), Fe(e))
    },
    Ss = t => {
        const e = Qe();
        e.includes(t) && (e.splice(e.indexOf(t), 1), Fe(e))
    },
    Pr = {
        get: Qe,
        set: Fe,
        add: Es,
        remove: Ss
    };
Ct.polyfill();

function V(t, e) {
    e = e || {};
    const a = {
            "Cache-Control": "no-cache"
        },
        s = R.get();
    return s && (a["X-ORNA-SID"] = s), a["X-ORNA-VERSION"] = window.CONTENT_VERSION, e.x = Date.now().toString(), e.lang = p.language, Ee.get(t, {
        params: e,
        headers: a
    })
}

function x(t, e) {
    const a = {
        "Cache-Control": "no-cache"
    };
    e = e || {}, e.lang = p.language, e = Lt.stringify(e);
    const s = R.get();
    return s && (a["X-ORNA-SID"] = s), a["X-ORNA-VERSION"] = window.CONTENT_VERSION, Ee.post(t + "?x=" + Date.now().toString(), e, {
        headers: a
    })
}

function ws(t, e) {
    const a = {
        "Cache-Control": "no-cache"
    };
    e = e || {}, e.lang = p.language, e = Lt.stringify(e);
    const s = R.get();
    return s && (a["X-ORNA-SID"] = s), a["X-ORNA-VERSION"] = window.CONTENT_VERSION, Ee.patch(t + "?x=" + Date.now().toString(), e, {
        headers: a
    })
}
Ee.interceptors.response.use(t => ("success" in t.data && !t.data.success && t.data.message && t.data.message && Je(t.data.message), "online" in t.data && !t.data.online && (_.errorState = "offline"), "multi_device_error" in t.data && t.data.multi_device_error && (_.errorState = "multidevice"), "needs_area_refresh" in t.data && t.data.needs_area_refresh && b.emit(jt), "needs_quest_refresh" in t.data && t.data.needs_quest_refresh && b.emit(Oa), t), t => Ct.reject(t));
const Or = {
    get: V,
    post: x,
    patch: ws
};
class ee {
    constructor(e, a) {
        this.specState = null, this.callback = a, this.itemsEnabled = !0, this.loadout = e.loadout, this.scene = e.scene, this.greaterContext = e.greater_context, this.isArenaBattle = e.is_arena, this.isRaid = e.is_raid, this.isGauntlet = e.is_gauntlet, this.isBoss = e.is_boss, this.isSuperboss = e.is_superboss, this.isWorld = e.is_world, this.isFriendly = e.is_friendly, this.hasRematch = e.has_rematch, this.isLive = e.is_live, this.isActive = e.is_active, this.title = e.title, this.uuid = e.uuid, this.entityId = e.entity_uuid, this.stateId = e.state_id, this.battleType = e.battle_type, this.turn = e.turn, this.turnQueue = e.turn_queue, this.itemsEnabled = e.items_enabled, this.fleeEnabled = e.flee_enabled, this.anguish = e.anguish, this.anguishLevel = e.anguish_level, this.ascension_disabled = e.ascension_disabled, this.ascension_gate_level = e.ascension_gate_level, this.party = e.party, this.opponents = e.opponents, this.challenge = e.challenge, this.gauntlet = e.gauntlet, this.specState = e.spec_state || null, this.controllers = e.controllers, this.area = e.area, this.ranked = e.ranked || !1, this.totalDamage = 0, this.showTotalDamage = e.show_total_damage, this.rage = 0
    }
}
const Dr = (t, e, a, s) => {
        A.battle = null, J.requestBattle(t, (n, r) => {
            n ? (e(r), qe(r, s)) : a == null || a()
        }, () => {
            a == null || a()
        })
    },
    Lr = (t, e, a, s) => {
        J.joinBattle(t, (n, r) => {
            n ? (e == null || e(r), A.battle ? (A.battle = null, setTimeout(() => {
                A.battle = new ee(r, s)
            }, 200)) : A.battle = new ee(r, s)) : a == null || a()
        }, () => {
            a == null || a()
        })
    },
    $t = {
        get(t) {
            const e = localStorage.getItem(t);
            return e === null ? null : JSON.parse(e)
        },
        put(t, e) {
            localStorage.setItem(t, JSON.stringify(e))
        },
        buildPerUserKey(t, e) {
            return `${e}__${t.id}`
        },
        perUserGet(t, e, a) {
            const s = localStorage.getItem(this.buildPerUserKey(t, e));
            return s === null ? a : JSON.parse(s)
        },
        perUserPut(t, e, a) {
            localStorage.setItem(this.buildPerUserKey(t, e), JSON.stringify(a))
        }
    },
    p = d({
        ready: !1,
        oldVersion: !1,
        googleGamesConnected: !1,
        referrer: "",
        battleLoading: !1,
        blocked: !1,
        blockedMessage: "",
        language: "en",
        pendingOrder: null,
        paused: !1,
        firstOpen: !1
    }),
    dt = new Date().getHours(),
    I = d({
        weather: null,
        hometown: !1,
        nighttime: dt < 6 || dt >= 20,
        time: null
    }),
    F = d({
        message: null,
        type: "message"
    }),
    A = d({
        battle: null,
        replay: null,
        spellMemory: {},
        itemMemory: null
    }),
    qe = (t, e) => {
        A.replay = null, A.battle ? (A.battle = null, setTimeout(() => {
            A.battle = new ee(t, e)
        }, 200)) : A.battle = new ee(t, e)
    },
    pt = t => JSON.parse(JSON.stringify(t)),
    Cr = t => {
        const e = () => {
            A.replay = {
                data: ha(t),
                battle: new ee(pt(t.battle)),
                steps: pt(t.steps)
            }
        };
        A.replay ? (A.replay = null, setTimeout(e, 200)) : e()
    },
    kr = () => {
        A.replay = null
    },
    Ur = d({
        raid: null,
        monster: null,
        memory: null,
        tower: null,
        monument: null,
        npc: null,
        adventurer: null,
        settlement: null,
        soapstone: null,
        huntingSite: null
    }),
    _ = d({
        groupVersion: 1,
        scene: "",
        lastScene: "",
        unloading: !1,
        areasExpanded: !1,
        quickhealOpen: !1,
        quickhacksOpen: !1, //GIGA: Add quick hacks as a variable
        buildOpen: !1,
        statusOpen: !1,
        initialCharMenuTab: null,
        clanOpen: !1,
        towerStatusOpen: !1,
        dungeonMapOpen: !1,
        messageCenterOpen: !1,
        eventHubOpen: !1,
        questLogOpen: !1,
        codex: {
            open: !1,
            entry: null
        },
        friendsOpen: !1,
        guildOpen: !1,
        chatOpen: !1,
        overviewMapOpen: !1,
        townMapOpen: !1,
        cameraOffset: !1,
        playerProfile: null,
        clanProfile: null,
        flags: null,
        errorState: null,
        clientDebug: !1,
        loadStack: [],
        realmOpen: !1
    }),
    Vr = d({
        otherrealms: null,
        tracked_quest: null,
        tutorial_state: null,
        story_state: null,
        primary_event: null,
        gift_available: !1,
        hour: 0,
        wayvessel: null,
        archpaths: [],
        archpaths_v2: !1,
        orbs: [],
        inbox: 0,
        goals_satisfied: 0,
        conquerors_version: 0,
        treatments: {},
        instrumented_tours: [],
        instrumented_conversations: [],
        favorstones: 0
    }),
    mt = d({
        session: null
    }),
    xr = t => {
        _.unloading = !0, setTimeout(() => {
            _.scene = t, _.unloading = !1
        }, window.DEBUG ? 0 : 500)
    },
    Ae = d({
        location: null
    }),
    Q = d({
        lobby: null,
        partyInvite: null
    }),
    Nr = "kingdom",
    Mr = d({
        chatOpen: !1,
        scope: null,
        hub: null,
        unreads: {}
    }),
    Ts = d({
        details: {}
    }),
    jr = d({
        messages: 0,
        online: 0
    }),
    T = d({
        intent: null,
        shop: null,
        reopenTab: null
    }),
    Xe = d({
        stack: [],
        class: null
    }),
    Rs = {
        tutorial: 10,
        award: 20,
        consumed: 30,
        progression: 40,
        promotional: 90
    },
    Ps = 200,
    h = d({
        queue: [],
        settling: !1,
        suppressed: 0,
        seen: {},
        generation: 0
    });
let Os = 0;
const ea = () => {
        h.queue.sort((t, e) => Number(e.pinned) - Number(t.pinned) || t.priority - e.priority || t.seq - e.seq)
    },
    Br = () => !p.ready || p.blocked || h.suppressed > 0 || _.unloading || !!_.errorState || A.battle != null || A.replay != null || Q.lobby != null || Q.partyInvite != null,
    Gr = (t, e) => {
        const a = h.queue.find(s => s.key == t);
        if (a) {
            a.holders++;
            return
        }
        h.queue.push({
            key: t,
            kind: e,
            priority: Rs[e],
            seq: Os++,
            pinned: !1,
            holders: 1
        }), ea()
    },
    zr = t => {
        const e = h.queue.findIndex(s => s.key == t);
        if (e < 0) return;
        const a = h.queue[e];
        a.holders--, !(a.holders > 0) && (h.queue.splice(e, 1), a.pinned && (h.settling = !0, window.setTimeout(() => {
            h.settling = !1
        }, Ps)))
    },
    Hr = t => {
        const e = h.queue.find(a => a.key == t);
        e && !e.pinned && (e.pinned = !0, h.seen[t] = !0, ea())
    },
    Qr = t => h.seen[t] === !0,
    Fr = () => {
        h.suppressed++
    },
    qr = () => {
        h.suppressed = Math.max(0, h.suppressed - 1)
    },
    Xr = () => h.queue.length == 0,
    Jr = () => {
        h.queue = [], h.settling = !1, h.suppressed = 0, h.seen = {}, h.generation++
    },
    Yr = t => {
        T.intent = t, T.reopenTab = null, setTimeout(() => {
            V(qt, {
                uuid: t.uuid
            }).then(e => {
                T.intent = null, e.data.success && (T.shop = e.data.result)
            }).catch(() => {
                T.intent = null
            })
        }, 50)
    },
    Kr = t => {
        T.shop && V(qt, {
            uuid: T.shop.uuid
        }).then(e => {
            e.data.success && T.shop && (T.shop = e.data.result, t == null || t(), console.log("emitting a building_updated"), b.emit(Ua))
        })
    },
    Zr = d({
        value: null
    }),
    Wr = d({
        value: {}
    }),
    be = d({
        value: null
    }),
    ta = d({
        value: {}
    }),
    $r = t => {
        const e = `quick:${t.uuid}`;
        localStorage.setItem(e, JSON.stringify(ta.value))
    },
    el = t => {
        const e = `quick:${t.uuid}`;
        ta.value = JSON.parse(localStorage.getItem(e) || "{}")
    },
    tl = {
        min: 100,
        max: 120,
        step: 5
    };
let D = {};
try {
    const t = localStorage.getItem("preferences");
    t != null && (D = JSON.parse(t) || {})
} catch {}
const Ds = d({
        movement: D.movement ?? "classic",
        hints: D.hints ?? "on",
        unassisted_camera: D.unassisted_camera ?? "off",
        battle_effects: D.battle_effects ?? "on",
        battle_animations: D.battle_animations ?? "on",
        graphics_mode: D.graphics_mode ?? "default",
        text_size: D.text_size ?? (D.large_text == "on" ? 110 : 100),
        fps: D.fps ?? !1
    }),
    al = () => {
        localStorage.setItem("preferences", JSON.stringify(Ds))
    },
    sl = t => {
        const e = be.value;
        e != null && (be.value = e.concat(t.filter(a => !e.includes(a))))
    },
    ol = () => {
        be.value == null && V(ns).then(t => {
            be.value = t.data.result
        })
    },
    nl = t => t.num_acquired >= t.num_required,
    Re = d({
        questgivers: {},
        hints: [],
        metaHints: [],
        focusedQuestgiver: null,
        conversationOpen: !1
    }),
    il = t => {
        window.DEBUG && t == null && console.error("questgiverId is required"), Re.focusedQuestgiver = Re.questgivers[t], Re.conversationOpen = !0
    },
    N = d({
        lastcheck: null,
        events: [],
        news: [],
        release_notes: []
    }),
    rl = t => {
        N.lastcheck != new Date().getHours() ? V($a).then(e => {
            N.lastcheck = new Date().getHours(), N.events = e.data.events, N.news = e.data.news, N.release_notes = e.data.release_notes, t(N)
        }) : t(N)
    },
    aa = t => `layerstate:${t.id}`,
    sa = {
        player: "visible",
        monsters: "visible",
        bosses: "visible",
        buildings: "visible",
        dungeons: "visible",
        items: "visible",
        events: "visible",
        npcs: "visible",
        settlement: "visible",
        compass: "visible",
        towers: "visible"
    },
    ll = t => {
        const e = localStorage.getItem(aa(t));
        if (e) {
            const a = JSON.parse(e);
            ye.value = {
                player: a.player ?? "visible",
                monsters: a.monsters ?? "visible",
                bosses: a.bosses ?? "visible",
                buildings: a.buildings ?? "visible",
                dungeons: a.dungeons ?? "visible",
                items: a.items ?? "visible",
                events: a.events ?? "visible",
                npcs: a.npcs ?? "visible",
                settlement: a.settlement ?? "visible",
                compass: a.compass ?? "visible",
                towers: a.towers ?? "visible"
            }
        } else ye.value = {
            ...sa
        }
    },
    Ls = d({
        activity: !1,
        location: !!window.webkit
    }),
    ye = d({
        value: {
            ...sa
        }
    });
//GIGA: Auto Quests bridge: quest stores, story reload, and the game's request helpers
window.gigaQuestBridge = {
    storyStore: Re,
    gameContext: Vr,
    openQuestgiver: il,
    endpoints: {
        tracker: Vi,
        npc: Ni,
        storyList: ji,
        story: pi,
        map: Qi,
        towns: qi,
        codex: ii,
        shopkeeper: qt,
        guild: zi
    },
    get: (url, params) => V(url, params).then(r => r.data),
    post: (url, params) => x(url, params).then(r => r.data),
    //GIGA: Auto Equip: the equipment screen's Optimize (server picks the best gear), then the
    //GIGA: same player refresh the screen sends
    optimizeEquipment: () => x(Oi, {
        place: "optimize",
        type: "world"
    }).then(r => {
        r.data && r.data.success && b.emit(Ge);
        return r.data;
    }),
    //GIGA: Upgrade Planner: after its own equip request, the player refresh the equip screen sends
    //GIGA: (fresh totals in currentUser before the next decision)
    refreshPlayer: () => {
        b.emit(Ge);
        return true;
    },
    //GIGA: Auto World Raid: the raid preflight's details (can_battle, cooldown, damage limit) and
    //GIGA: its solo "Hold to battle" (startRaid without a lobby), opening the battle on success
    raidInfo: (uuid, context) => V(ri, {
        uuid: uuid,
        context: context
    }).then(r => r.data && r.data.success ? r.data.result : null),
    startRaid: (raid, ok, fail) => {
        J.requestBattle({
            type: raid.context,
            uuid: raid.uuid
        }, (n, r) => {
            n ? (qe(r), ok && ok(!0)) : fail && fail()
        }, () => {
            fail && fail()
        })
    },
    refreshStory: () => V(pi).then(r => {
        const d = r.data;
        if (!d || !d.success) return d;
        Re.questgivers = {};
        for (const g of d.result || []) Re.questgivers[g.uuid] = g;
        Re.hints = d.hints;
        Re.metaHints = d.hints_meta ?? [];
        return d;
    })
};
let Pe = null;
const Cs = () => {
        Pe && (ye.value = {
            ...Pe
        }), Pe = null
    },
    cl = t => {
        localStorage.setItem(aa(t), JSON.stringify({
            ...ye.value
        }))
    },
    j = d({
        jobs: [null, null, null, null, null]
    }),
    ul = (t, e) => {
        const a = [...j.jobs],
            s = a.indexOf(e);
        if (s > -1) a[s] = null;
        else {
            const n = a.indexOf(null);
            n > -1 && (a[n] = e)
        }
        j.jobs = [...a], $t.perUserPut(t, "favorited_jobs", a)
    },
    dl = t => {
        if (j.jobs = [...$t.perUserGet(t, "favorited_jobs", [null, null, null, null, null])], j.jobs.length < 5) {
            const e = j.jobs.length;
            j.jobs = [...j.jobs, ...Array(5 - e).fill(null)]
        }
    };
let q = null;
const he = (t, e = 4e3) => {
        q && window.clearTimeout(q), F.type = "message", F.message = t, q = window.setTimeout(() => {
            F.message = null
        }, e)
    },
    Je = t => {
        q && window.clearTimeout(q), F.type = "error", F.message = t, q = window.setTimeout(() => {
            F.message = null
        }, 7e3)
    },
    pl = {
        install(t) {
            t.config.globalProperties.showMessage = he, t.config.globalProperties.showError = Je
        }
    },
    oa = l.LANGUAGES,
    ks = l.REALM,
    Us = t => {
        const e = {};
        for (const [a, s] of Object.entries(t)) s && s.length > 0 && (e[a] = s.toString());
        return e
    },
    Vs = () => {
        let t;
        try {
            t = navigator.languages && navigator.languages.length ? navigator.languages[0] : navigator.language || "en"
        } catch {
            return "en"
        }
        return t && oa.indexOf(t) !== -1 ? t : "en"
    },
    gt = ["en"];
let te = localStorage.getItem("lang") || Vs();
oa.indexOf(te) === -1 && (te = "en");
const Oe = t => {
        var e;
        return console.log(t), B.global.locale = t, (e = document == null ? void 0 : document.querySelector("html")) == null || e.setAttribute("lang", t), p.language = t, b.emit(Va), t
    },
    ft = {
        en_AU: "en_GB"
    },
    ml = () => ["en", "en_GB", "en_CA", "en_AU"].includes(p.language),
    xs = t => {
        if (B.global.locale === t || gt.includes(t)) return Promise.resolve(Oe(t));
        const e = t in ft ? ft[t] : t;
        return Promise.all([Ze(Object.assign({
            "../locale/common/cs.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.c), [], import.meta.url),
            "../locale/common/de.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.d), [], import.meta.url),
            "../locale/common/en_CA.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.e), [], import.meta.url),
            "../locale/common/en_GB.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.a), [], import.meta.url),
            "../locale/common/es.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.b), [], import.meta.url),
            "../locale/common/fr.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.f), [], import.meta.url),
            "../locale/common/hu.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.h), [], import.meta.url),
            "../locale/common/id.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.i), [], import.meta.url),
            "../locale/common/it.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.g), [], import.meta.url),
            "../locale/common/ja.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.j), [], import.meta.url),
            "../locale/common/ko.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.k), [], import.meta.url),
            "../locale/common/nb_NO.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.n), [], import.meta.url),
            "../locale/common/nl.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.l), [], import.meta.url),
            "../locale/common/pl.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.p), [], import.meta.url),
            "../locale/common/pt_BR.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.m), [], import.meta.url),
            "../locale/common/ro.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.r), [], import.meta.url),
            "../locale/common/ru.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.o), [], import.meta.url),
            "../locale/common/tr.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.t), [], import.meta.url),
            "../locale/common/uk.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.u), [], import.meta.url),
            "../locale/common/vi.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.v), [], import.meta.url),
            "../locale/common/zh_Hans.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.z), [], import.meta.url),
            "../locale/common/zh_Hant.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.q), [], import.meta.url)
        }), `../locale/common/${e}.json`, 4), Ze(Object.assign({
            "../locale/avalon/cs.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.c), [], import.meta.url),
            "../locale/avalon/de.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.d), [], import.meta.url),
            "../locale/avalon/en_CA.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.e), [], import.meta.url),
            "../locale/avalon/en_GB.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.a), [], import.meta.url),
            "../locale/avalon/es.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.b), [], import.meta.url),
            "../locale/avalon/fr.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.f), [], import.meta.url),
            "../locale/avalon/hu.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.h), [], import.meta.url),
            "../locale/avalon/id.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.i), [], import.meta.url),
            "../locale/avalon/it.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.g), [], import.meta.url),
            "../locale/avalon/ja.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.j), [], import.meta.url),
            "../locale/avalon/ko.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.k), [], import.meta.url),
            "../locale/avalon/nb_NO.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.n), [], import.meta.url),
            "../locale/avalon/nl.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.l), [], import.meta.url),
            "../locale/avalon/pl.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.p), [], import.meta.url),
            "../locale/avalon/pt_BR.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.m), [], import.meta.url),
            "../locale/avalon/ro.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.r), [], import.meta.url),
            "../locale/avalon/ru.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.o), [], import.meta.url),
            "../locale/avalon/tr.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.t), [], import.meta.url),
            "../locale/avalon/uk.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.u), [], import.meta.url),
            "../locale/avalon/vi.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.v), [], import.meta.url),
            "../locale/avalon/zh_Hans.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.z), [], import.meta.url),
            "../locale/avalon/zh_Hant.json": () => i(() => import("./game-lang-avalon-DSwf0iJD.js").then(a => a.q), [], import.meta.url),
            "../locale/common/cs.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.c), [], import.meta.url),
            "../locale/common/de.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.d), [], import.meta.url),
            "../locale/common/en_CA.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.e), [], import.meta.url),
            "../locale/common/en_GB.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.a), [], import.meta.url),
            "../locale/common/es.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.b), [], import.meta.url),
            "../locale/common/fr.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.f), [], import.meta.url),
            "../locale/common/hu.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.h), [], import.meta.url),
            "../locale/common/id.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.i), [], import.meta.url),
            "../locale/common/it.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.g), [], import.meta.url),
            "../locale/common/ja.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.j), [], import.meta.url),
            "../locale/common/ko.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.k), [], import.meta.url),
            "../locale/common/nb_NO.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.n), [], import.meta.url),
            "../locale/common/nl.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.l), [], import.meta.url),
            "../locale/common/pl.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.p), [], import.meta.url),
            "../locale/common/pt_BR.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.m), [], import.meta.url),
            "../locale/common/ro.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.r), [], import.meta.url),
            "../locale/common/ru.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.o), [], import.meta.url),
            "../locale/common/tr.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.t), [], import.meta.url),
            "../locale/common/uk.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.u), [], import.meta.url),
            "../locale/common/vi.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.v), [], import.meta.url),
            "../locale/common/zh_Hans.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.z), [], import.meta.url),
            "../locale/common/zh_Hant.json": () => i(() => import("./lang-common-VOOx_r6r.js").then(a => a.q), [], import.meta.url),
            "../locale/gps/cs.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.c), [], import.meta.url),
            "../locale/gps/de.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.d), [], import.meta.url),
            "../locale/gps/en_CA.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.e), [], import.meta.url),
            "../locale/gps/en_GB.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.a), [], import.meta.url),
            "../locale/gps/es.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.b), [], import.meta.url),
            "../locale/gps/fr.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.f), [], import.meta.url),
            "../locale/gps/hu.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.h), [], import.meta.url),
            "../locale/gps/id.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.i), [], import.meta.url),
            "../locale/gps/it.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.g), [], import.meta.url),
            "../locale/gps/ja.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.j), [], import.meta.url),
            "../locale/gps/ko.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.k), [], import.meta.url),
            "../locale/gps/nb_NO.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.n), [], import.meta.url),
            "../locale/gps/nl.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.l), [], import.meta.url),
            "../locale/gps/pl.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.p), [], import.meta.url),
            "../locale/gps/pt_BR.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.m), [], import.meta.url),
            "../locale/gps/ro.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.r), [], import.meta.url),
            "../locale/gps/ru.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.o), [], import.meta.url),
            "../locale/gps/tr.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.t), [], import.meta.url),
            "../locale/gps/uk.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.u), [], import.meta.url),
            "../locale/gps/vi.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.v), [], import.meta.url),
            "../locale/gps/zh_Hans.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.z), [], import.meta.url),
            "../locale/gps/zh_Hant.json": () => i(() => import("./game-lang-gps-B22VEAcZ.js").then(a => a.q), [], import.meta.url)
        }), `../locale/${ks}/${e}.json`, 4)]).then(([a, s]) => (Object.assign(a.default, s.default), B.global.setLocaleMessage(t, Us(a.default)), gt.push(t), Oe(t)))
    },
    B = _a({
        locale: "en",
        fallbackLocale: "en",
        globalInjection: !0,
        formatFallbackMessages: !0,
        silentTranslationWarn: !0,
        silentFallbackWarn: !0,
        fallbackWarn: te !== "en",
        messages: {}
    }),
    Ns = {
        install(t) {
            t.config.globalProperties.$i18n = B.global, t.config.globalProperties.$t = B.global.t
        }
    };
te !== "en" && setTimeout(() => {
    try {
        xs(te)
    } catch {}
}, 1);
const Ms = ba({
    data: function() {
        return {
            get appState() {
                return p
            },
            get CONFIG() {
                return l
            },
            get DEBUG() {
                return window.DEBUG
            }
        }
    },
    methods: {
        publishUrl: Ft
    }
});

function js(t, e, a, s, n, r) {
    const c = $e("game"),
        g = $e("block-loader");
    return k(), M("div", null, [We(c), We(va, {
        name: "quick-fade"
    }, {
        default: ya(() => [t.appState.blocked ? (k(), Ia(g, {
            key: 0,
            message: t.appState.blockedMessage
        }, null, 8, ["message"])) : Ut("", !0)]),
        _: 1
    })])
}
const Bs = kt(Ms, [
        ["render", js]
    ]),
    re = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAIAAADajyQQAAAACXBIWXMAAA7EAAAOxAGVKw4bAAAFFmlUWHRYTUw6Y29tLmFkb2JlLnhtcAAAAAAAPD94cGFja2V0IGJlZ2luPSLvu78iIGlkPSJXNU0wTXBDZWhpSHpyZVN6TlRjemtjOWQiPz4gPHg6eG1wbWV0YSB4bWxuczp4PSJhZG9iZTpuczptZXRhLyIgeDp4bXB0az0iQWRvYmUgWE1QIENvcmUgNS42LWMxNDggNzkuMTY0MDM2LCAyMDE5LzA4LzEzLTAxOjA2OjU3ICAgICAgICAiPiA8cmRmOlJERiB4bWxuczpyZGY9Imh0dHA6Ly93d3cudzMub3JnLzE5OTkvMDIvMjItcmRmLXN5bnRheC1ucyMiPiA8cmRmOkRlc2NyaXB0aW9uIHJkZjphYm91dD0iIiB4bWxuczp4bXA9Imh0dHA6Ly9ucy5hZG9iZS5jb20veGFwLzEuMC8iIHhtbG5zOmRjPSJodHRwOi8vcHVybC5vcmcvZGMvZWxlbWVudHMvMS4xLyIgeG1sbnM6cGhvdG9zaG9wPSJodHRwOi8vbnMuYWRvYmUuY29tL3Bob3Rvc2hvcC8xLjAvIiB4bWxuczp4bXBNTT0iaHR0cDovL25zLmFkb2JlLmNvbS94YXAvMS4wL21tLyIgeG1sbnM6c3RFdnQ9Imh0dHA6Ly9ucy5hZG9iZS5jb20veGFwLzEuMC9zVHlwZS9SZXNvdXJjZUV2ZW50IyIgeG1wOkNyZWF0b3JUb29sPSJBZG9iZSBQaG90b3Nob3AgMjEuMCAoV2luZG93cykiIHhtcDpDcmVhdGVEYXRlPSIyMDIwLTA4LTEwVDE1OjQxOjI5LTA0OjAwIiB4bXA6TW9kaWZ5RGF0ZT0iMjAyMC0wOC0xMFQxNTo0MzozOC0wNDowMCIgeG1wOk1ldGFkYXRhRGF0ZT0iMjAyMC0wOC0xMFQxNTo0MzozOC0wNDowMCIgZGM6Zm9ybWF0PSJpbWFnZS9wbmciIHBob3Rvc2hvcDpDb2xvck1vZGU9IjMiIHBob3Rvc2hvcDpJQ0NQcm9maWxlPSJzUkdCIElFQzYxOTY2LTIuMSIgeG1wTU06SW5zdGFuY2VJRD0ieG1wLmlpZDowMThlM2MxNS1jYmUzLWVmNDQtYTgwMi0xNjk5Y2JjMWY3NGUiIHhtcE1NOkRvY3VtZW50SUQ9InhtcC5kaWQ6MDE4ZTNjMTUtY2JlMy1lZjQ0LWE4MDItMTY5OWNiYzFmNzRlIiB4bXBNTTpPcmlnaW5hbERvY3VtZW50SUQ9InhtcC5kaWQ6MDE4ZTNjMTUtY2JlMy1lZjQ0LWE4MDItMTY5OWNiYzFmNzRlIj4gPHhtcE1NOkhpc3Rvcnk+IDxyZGY6U2VxPiA8cmRmOmxpIHN0RXZ0OmFjdGlvbj0iY3JlYXRlZCIgc3RFdnQ6aW5zdGFuY2VJRD0ieG1wLmlpZDowMThlM2MxNS1jYmUzLWVmNDQtYTgwMi0xNjk5Y2JjMWY3NGUiIHN0RXZ0OndoZW49IjIwMjAtMDgtMTBUMTU6NDE6MjktMDQ6MDAiIHN0RXZ0OnNvZnR3YXJlQWdlbnQ9IkFkb2JlIFBob3Rvc2hvcCAyMS4wIChXaW5kb3dzKSIvPiA8L3JkZjpTZXE+IDwveG1wTU06SGlzdG9yeT4gPC9yZGY6RGVzY3JpcHRpb24+IDwvcmRmOlJERj4gPC94OnhtcG1ldGE+IDw/eHBhY2tldCBlbmQ9InIiPz5DO81VAAABm0lEQVRo3u2YS2pDMQxF7+5Kt1A666B0E11DltwHD4yRrtRMgjU4EML72MfBkS356PP34/3r7freP/eT9fzn8R1erYf37X49hKPr6v6sprabHWC/ncZRfhFwtrN9O4qjvcWaqrvdar3+5b2N7TiHo9w0B8D+qvn3R3GUl2nuYynXd7XWJ3Bkd6SqZ4gNO8wQjqp9yW5QNuJzgwkcZVaesLzhhoi3W/BZjvJKtSGR126TXidwZDs3EfxMep3AUU4IfSrsf9Mcjppk3wzZlw4TOKpSXl6gVRXXp85THOU4tiOFidxZeXYncGQTXGD9e2qoEuVBjqo8WJ2LwgChbJ3DUVVT2sLZFtd9bXqKo6ambvbT5iw0hKNqa7pxue5uqtJRHD1zSrWFdoiQaZy4xmzWq05HVeEzgaPshpqapTos5Yk8zlGV7+x11ayKmYMc4RXxinhFvCJeEa+IV8Qr4hXxinhFvCJeEa+IV8Qr4hXxinhFvCJeEa+IV8Qr4hXxinhFvCJeEa+IV8Qr4hXxinhFvCJeEa+IV8QrvpjzBxWEzH58BQHbAAAAAElFTkSuQmCC",
    O = "data:image/png;base64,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",
    w = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACAAAAAgCAYAAABzenr0AAAAAXNSR0IArs4c6QAAAFZJREFUWIVj1Evp+88wgIBpIC0fdcDgdQC3sxvdHMCCzeKve3ehsGkJGEez4agDRh0w6gBaGUxsacpCWAl5FhNbmo6WhKMOGHXAqANGHTDqgFEHDLgDAM6DE8f3H8U4AAAAAElFTkSuQmCC",
    De = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAYAAABV7bNHAAAACXBIWXMAAA7EAAAOxAGVKw4bAAABbUlEQVR4nO3bsVHDMBhAYYUZqCmZIcmmbENlewZKWtgBmtzBXWweWBLSr7xvACX3zpYUhA5vz08fSZvuWn+B3hkIYKBlnqp+gd7HPzgH/cxXDKwGun94rPqhkca/CrTMU3p/fak2N0Qbf3UOWuYpHU/nIh+wJtL4TtLASRoYCBgIGAgUC9T7T4a947uKgewnKNKueM/4q4F++zjv3bVGGj/7FYu0K94zvnMQcJkHBgIGAgYCBgIGAgYCwwfK/ZE7fKDcXfjwgXINGajquVh0pc/Fhgt0PJ2L/gVguEAp5U/M3w0ZqCQDAQMBAwEDXWxtCwx0sbXy3XygXedi0XV1LhYd7bqHfIL+gnbdNx+IGAgYCBgIGAgYCBgINL8v1jsMVPO/uyLwFQNN7otF8u/3xaK5ClT6XCm61VfMOF+cpIGBgIGAgUCY+2KtFAs06srX/X2x1prcF4uk+/tirWW/YiPHScllHhkIGAgYCHwC+mSyMEArtwQAAAAASUVORK5CYII=",
    le = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAFAAAABQCAYAAACOEfKtAAAAAXNSR0IArs4c6QAAAltJREFUeJztnMkWgjAMRStb+v8/Cqx1pccBOmV6ib1bz0F626YhBm/btt3TZJjF+gZ6yTlb38IHZIHaA9r3XfX7apAFtgwIbdVwskgPLucMt2reoY5/kR7cyPW1VizH5MIdIporluN74ARyy6Ou5uM4ip/DCazRK4Q6Ieu6Fj93JRDxQFIXSNlSaPJSMhCIKIGCqy1szdnuYRfImcNx54OU613F3xtnNQYxyD+RujdWgf/IjIFEXKUxiIhXY75BjZFPen00VWOirZoSvRNc3cLIJ2tKv5OrPdlVgd7qedqTLZJIe6rnUWEXiFbPkwY+jUFYZSVUBaIfSCN0C4xWz6OQc57PwlTmszCRH4FR63lSfAjkDvKc17I4gFombMZAIjMGErkUiBhvrCi5uBSInLMh1TBdbmGkGqaaQM1Vo3liqwjUTkE0a5gqApHjaUq0CWYTKN2HJwllgtnSGOk+PEu605iIdbtRai5OBUaTJ1nDdJkH9iK5ICAFenqMXFLCqtuNxF/LGiZ7OUv7ALI+8GY9kAhkDPTEXwiUPJTMBGqetCHTmCjJerNA6z48JN7H3iQQoQ+vhlVPYog0xjIXfK1Az1vSsifxJRBtS3IiWdsMnwdKb28XApF7El0IRA4vLgQic/mbiFe0a5unDZaIfXitaPckhkikLXEZA5FCDItApHYzbVgEIrWbaROyO6sXyuTCdmd5+Qs8yEPE0yuzkALRXpkttd5BCqyB1HrnTiDagWQiELk81YuJQDQJFNxtYWu+d4/IPxdFfWX2LP66b2/rQeLeZjmLyIyBRB5rmidNiD9T6AAAAABJRU5ErkJggg==",
    C = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAIAAADajyQQAAAAAXNSR0IArs4c6QAAA6pJREFUaIHtW72OgzAMTttsSFSqxMDsN+Al7v0fgI2NAYkhEtsN7vmikB8nBAhVv+HE5b44SUlsf8711nWd+ETcE/o0TVMgHwAAgH69r5uCY4zjGDWnY/jzPM/zjAsRuDCjSbfiGcM66ol8Wh4+3NdNBlW3ax2sHP44jsS5rZ3HtV6Ui29Z2GcgxSteAt+FXQ3vhcXGxFgcb/8u4t1O7EhM+548IcH+fxzzdKYhAcA6KgV3/KsxUtA+PrjyBCs/aP/Rtq3LkFKqaRqllJRyWZa2bY0gDgCv12uaJimlUgq70M8gyD71qqpqWRbXB2Hw/fAtTJ8oDmlMmhY8DAMA0PL4MPjBSfPtpwdo3DPzPBvt2Y9rGqLdPW10PBJ1XWOGVtd17rltwtsrMtn6qaXUuWkaAMBXZ31dp+i3wFbcIxJssc/n+7Ziwqh8cpp9Pv9uhMWi9NUW/u3n50cIUdc1xajS9FUs0P7j+XwaYXFjLMrOF1omgAGaY1+KYiKPB+hyyfdycA3Z4qrKeJC4sKhMPAv0Qg0HiXosmIkbOD5Gc/WY0TNqb8Taz8J/tG3r8jPkgqw9rZm41X3F2s/CZ+kxvoMmIbMsC9Mv6w9rbw4A0zQlzCfgPGIjQYL7culibDFOMt9sEQVT61b3JFMcxMmW9ZBb+NSO89bfDACQ0guOaP2rz3kI26YX3pwoil9VlVJqXTgR2lmdpgkLE23bSimxC8d+ZtkSxTfutcZxNKpglEBhji5i9qS5sCNliPjbcuJPiePs9Q+IKnOx9k++RsJ51HXd973Q0twteflbtqzj2JGyhQp7eHik/Fcb+nHlqBXDfhHu3gMAwJcZuy+KkC16Cd14IP8RuzkDleBjoJfQh2EQOWrMibIlL99IxFyuMsp+imzJy0emriM5NeagfZ/zoA7MgxvLt84Mn2ne1tDMsZ+5Emzloxvo+z5obTuBwLpGWk/UVQyz8vkijS/hgkhx97EFjwSRth0psiVholE1piwu13cH7RnDNdEsc4qdj5V/pmzZ97Zl3Zmei7o9EZrQ9tRqqdH0ilQJWvdxNR7M9/tY4t+6ruPHmUJAyYqHI0XSXca54Hz6vv8wvTTezsPqvo+/UskIn2zxZBjBpXqutjnY97bFtUU5Psb4UI6XRTlrHsYAQd+1qyw6Qracwi+9SpWMIqpUe+DM25Zd+SmypUy+5dtIHiuFeAIO3/JtJKMzPZcpW1x8I+p+4Jd2EF93fzV8F3Y1FHHbsgf/F0IEN8LonOVWAAAAAElFTkSuQmCC",
    At = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAYAAABV7bNHAAAACXBIWXMAAA7EAAAOxAGVKw4bAAABY0lEQVR4nO3bMW7CQBBAUZOOIk2KHIADRDlF7pEbcwIOQOHGhctQJ5h82ax3Zlf/NUgUC3zhZYzlw/fH18+gh16i30B2BgIGAukCjfOUav10gd6Or3fPfb6ffj3WXP/Qyq/YOE+LH27v9dN9gx7ZM85/6zcTKIqBgIGAgYCBQPVAJWeaGuuHzEFRM80WIYdY1EyzhXsQMBBIHyj67D59oOj9Kn2gaAYCBgIGAgYCBgIGAgYCqwNFT7a1rQ6U7brV3or9H9TSfzxrFNuDos+Z9uImDQwEDAQMBAwE7gK1dt1qb4tzUK8zzRaLh1ivM80W7kHAQODpQL2f3T8dqPf9ykMMGAgYCBgIGAgYCBgIGAikCxQ9Of+VLlC262LpAi05Xy/DOE/D+Xqp/tpNBBoGr4ulZSBgIGAgYCDQ3f1ipVUPFDnTbNHl/WIluQcBA4H0gaLP7tMHit6v0geKZiBgIGAgcANUTVlwgMam3gAAAABJRU5ErkJggg==",
    ht = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAIAAADajyQQAAAAAXNSR0IArs4c6QAABUtJREFUaIHVW82K4zAMbtINbGDASyglzLXXnOYR5hF66iPsG+wDzaVPMa+wlzxE6amFQii0sAdlVa9/ZEl2GfZjGDyOI0uOLX+WPNXHZrPgYZymoW3tmsGY8XwmGnwhavrxOE1YcJQep2l/OAzGYE3MKhTChK79YAwoA3/WfpWNoW3n1zyroLA/HJIdE58xaIOu/f5wsAd6ue26z9NpvFzeV6vxclk3DYqAMvwejDler7MgY4aXl8X9vm6a4+12vN3wLRH4U9dWBssO1k2zbprj9QpPa9tivxv8mPaXsccGXhmMGafJGc7g6NqVsVng/OnYz5zwFe08oPWu78fzeTAGjEcRaBWYzR9+nY9hei/4TRnmf6u5/l/bgouwFNCYoPfCQfdfpAxz3pR+mVIIfmFiSgOW266LSQTfMF4u4B4+TyeUYq/g2GrORKb3SuxjQ9vCD5axHueqPTNjKgbLHKi9V53sD0X7BeyMmCo6n+bvTkPbgva2eVDY9b2/RqqPzYZ2U7jScD8IusrY67YcKSPL8V4Jd2/bZk+/YGeEMXyfZlub473S+xitULIzqU9z2se+jN0s2EX6i/kisLPg5A52Zn+HmZeez85cUADF+raxpmJQV7oBlNEG55H9zcdpIgbIHgi/QKhE7WMOkpuV3QDKSK8X9/tgzOfpBDvPYrFAwv2+WtGTGYXsD4fF/R4T67yV9oo2YgsgOOQFGZnCe4mdBx9FGJnae1HMQ2qVs8niDgv1dvd8LuLQGlQJxBKDVf1+e6MXYtKxqkH4tCBE3mv5o6qI47MjK+Y/CB48GLP+/v14vfoFXPRMDs30XqDM8ud6DRQ+aABB4W26TZzYdT4tNjqckwQ0SJzHdIc8X46OkfndMXmp0ismD3nE62pXKeUoYcMKEiIdI8sHdR7LCVE9hHgeFQ+v4/lsH15zzqN+++W26/wJU5AQOTI5DTje34lNCNi9jhBx6KmtXMw55bePGqZb5Qr3FVQdoc57pMNv0kOe1H2V2lQEhtGQEiICmZtKEPUzQlSEisz0ymDMru/RZ/LDe4jltusIfyUlRDbJzGGb2AtkT4632/tq9Xk6BWOjQZmsmEcmIUI5/JRCZt4jfR5zAsCwO+Mk2fV90piYVURC1A+QBK2i01QCrqgjRIrwWybJSqeRkvoRDdRsM+j9FY43kZR4aJaSG4ucSdnmg8RYqzqZ9/AhCL+JoGabcH5Vn7IR+g06iZzwmy7vYWM2TBGQYu7LijOlYlPx9alFWsakhPXTht84m0pSH2XMg27PRJBtcjaVrGOLTtdY8k6aUsjXJ+EVg76ICIb57YuE32h9gtB4RelpshTbFGGOeYh2CbwmwYxMwA/UwOfa9T1cZoAItGKb8ntxKuukGw3W28yYaK9LKRAkg39bjuUVmUjePpBGIHP0cbki/3Zasr0DQppPPsLM8+8qjd2utCtdwwi6GeuMT0/zb7X4Fy5j+lQfm03OxsIBIVYXb+Oc2erkGBRH/j3jmOuy8SDBT0oOBPGMeJuDOihIeqpjwg/R4CNRvI2DR7ZFtJqTHaPvIh7lJHFiiiHcfaxU9JyY20XuGbPuUhVMySYPF5nHanG2pdRq5tCLnFstymzLk+6o+crNXQhv6okQ3aCld9RKoVQSp865d5ujfX4SBxH0nPOVo1L/NSDymYp7xoR8Z95Vv15fS/3XgGjyKI7VokvZs7tHQdLVLCK4sXp1vptIaKRjHsnVnBlsetKtltmwskEyPqRJHD7m8FvZIBkfonvGIjym4pcEyZ6Hb/i5baXBJH81/0eodUGy/Etcz27/B7lqVOsu1gSAAAAAAElFTkSuQmCC",
    Le = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACAAAAAgCAYAAABzenr0AAAAAXNSR0IArs4c6QAAAVZJREFUWIXtlrGOgzAMhv+gqsqEMvcFeAak25oHubmv1ddAurHPwHpD16JOqEtuAKfGCaoUD7ckCyjkM7bzx7F5nG3AOp73I9rTC66bl4neL8/bgGm0eN6PALBZM40WGt6ECwI35Lp58y5/wufRe+A2QMM35KXr5uVD7zcgweR9Ep2S32RAehwXr2NvXsMb0gDtXy5NAGKqpSEeYQl/4N6QkU26CGT7Tet41KW8CVcfyEMulpyYAOD3p40qnkYL9/0FDR81QKnh+8iN8JE7BaW8CReExNMPhmVUGr7hBSLC7BlhcdzoiGl5wyvhXmRJdEBSgEp58zjbIKFPx0uu0fBvEYqymqvbu1Ep+AOHCWxPr+i1TJ3DkCpbwSeXUS6luTl585Xy2VIcVZspn3ujlG/ohZdQAAvc+7dq15/wMsujKuVrP1D7gdoP1H6g9gO1H6j9wL/3A38IJhH1vML8AAAAAABJRU5ErkJggg==",
    Gs = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACAAAAAgCAYAAABzenr0AAAACXBIWXMAAAsTAAALEwEAmpwYAAAAYklEQVRYhWOMcdb7zzCAgGkgLR91wOB1gKKwGN0cwILN4vtvX6Gw6eYAZMtobTEMDM40MOqAUQeMOoAagNjSlIWwEvIsJrY0pboDSC1Nh28aGHXAqANGHTDqgFEHjDqAWAAAz2IZgAXsdNkAAAAASUVORK5CYIJnf6qsI5i0l9Zp+eHz4/VOi6Vb6ZvG0X8Nb2sNXZ7YO8c9AVrekOt8cNlNad3yoiVFLCnmjYqwYrWGt2UiZgtkMM3TiCU9Aurr+6ea1/I5BrhF/J2n2Z57aeNW3tBiDvNI5k95hiRcwxteIAjmT9pYphsJ1fIWKAXioVntUvm/PvNSgFp5y93ENebp5YOrqptco+FzEPKAOqrb3CopuJW3HCbQB3dQ94sFfGh4C5Tb6rnG5WzJtYDLOd7KD3Qdk+ak9V6OPxutvKEXXkoB5PIpSyi/1bilrXzvB3o/0PuB3g/0fqD3A70f+Pd+4Bdw/UWlynwKlAAAAABJRU5ErkJggg==",
    zs = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACAAAAAgCAIAAAD8GO2jAAAAAXNSR0IArs4c6QAAALxJREFUSIntlTEOgzAMRW2PjJmaY/QGPUNvyBm4QMU1OACdWFIylg5GEaLgJFI91VtiPX1ZL4o+tv3ifJzGBgCcjwDA53TlSWJ4Xs6TajoAkGq685EO6dvlXZUu8NgNs9Lu6xvo7b4q2tGPJ1WlZ3lSTZ/GBvkf/Nb7licN71seQwgaZtKcBPp+fX2bqeUlmrMKzZzx2A1zCS2/qsBj2y9Zj3K6zNOOPvQo7y7zaH2Q460PrA+sD6wP/qIPPhYcZja0cagWAAAAAElFTkSuQmCC",
    ce = "data:image/png;base64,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",
    v = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAKAAAACgCAYAAACLz2ctAAAAAXNSR0IArs4c6QAABBtJREFUeJzt3MFqXVUcRvF/NELBmVURwaIInQhSEcSRDuwTONCJr+ID+RidOtE3UCKIKHUmFETi4PYkdMdrmoFd1PNbo9ybu1kZ7P2du8/Z+U6+/uL++czMDw9/nZmZb396NDMzH71164nXb7wyMzPz8LffZ2bmzxcPb3x578780/iX/nryczcdz78P/wsDhJx+8/3ZzFzO0GOsM3dbIcfGf/D2mzNzuSLW8dvn+fftl4BIOd1++OUwQS9m9tkf63eBf18iNx1/5+Vbj8c94t+xXwIi5eSrz94/n7m6e7n92mHGXrfreef26zNz+V3guvHbiljh36dfAiLl5JOP757PXF6Tj93HWWf+yrGVsM787bvB5ltf8+/LLwGRcpGA67V6Zb22ryvopuNX+Pfpl4BIOd1m7nbner2WX177DzP+ux9/fjz0yV3OTcevuyT+ffolIFIu7gOu1/LPP7w3M1ef9W3X/m0mbzN/3d2sK+Fpx/Pvyy8BkXJy9+5hF7zuUrZne8fu51x3B3x9NrieM3va8fz/b78ERMrRZ8HrjF9Pxm4zfH190/Hr7/n35ZeASDld3zj27G6dyRvrubKbjufft18CIuXiO+Dzfq6M//n0S0CknKz/F/ysz5VtPv59+iUgUi4S8MHZYcY/63Nln945rAj+ffolIFJO15n/rM+VPXj8h/Dv0y8BkXLy3ruvns9cPde1Patbdy3rbue/OpfGvw+/BETKlfuAe+un49cPiB2jH5A/9UtApOgH5E/9EhAp+gH5U78ERIp+QP7ULwGRoh+QP/VLQKToB+RP/RIQKfoB+VO/BESKfkD+1C8BkaIfkD/1S0Ck6AfkT/0SECn6AflTvwREin5A/tQvAZGiH5A/9UtApOgH5E/9EhAp+gH5U78ERIp+QP7ULwGRoh+QP/VLQKToB+RP/RIQKfoB+VO/BESKfkD+1C8BkaIfkD/1S0Ck6AfkT/0SECn6AflTvwREin5A/tQvAZGiH5A/9UtApOgH5E/9EhAp+gH5U78ERIp+QP7ULwGRoh+QP/VLQKToB+RP/RIQKfoB+VO/BESKfkD+1C8BkaIfkD/1S0Ck6AfkT/0SECn6AflTvwREin5A/tQvAZGiH5A/9UtApOgH5E/9EhAp+gH5U78ERIp+QP7ULwGRoh+QP/VLQKToB+RP/RIQKfoB+VO/BESKfkD+1C8BkaIfkD/1S0Ck6AfkT/0SECn6AflTvwREin5A/tQvAZGiH5A/9UtApOgH5E/9EhAp+gH5U78ERIp+QP7ULwGRoh+QP/VLQKToB+RP/RIQKfoB+VO/BESKfkD+1C8BkaIfkD/1S0Ck6AfkT/0SECn6AflTvwREin5A/tQvAZGiH5A/9UtApOgH5E/9EhAp+gH5U78ERMrfN1a+jC3M/68AAAAASUVORK5CYII=",
    ue = "data:image/png;base64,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",
    _t = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAIAAADajyQQAAAAAXNSR0IArs4c6QAAAflJREFUaIHtl7FOwzAQhi+J1USglC0TI/AADCDEGyAWnoMn4JU7MKQCxZETMRy9Xh2G3FBbSH8n2/36N47Ptr7i4+2ZiHoftrUj9el96NpmGIN0NZCet+aUf/6YG0z3PvCINHLxppzi/eVR0G3teMY6q2sb/vHyD7LwK3Nc1za7/cCju/2g34SgdFhiXvcsvDXHcV9qVLjdfogKV1dzet6ac9xjsu2GMQzjyULL0uvcxLw151isctpIe1nc3M3CW5/TaS6atxQ3HTZldCIn5k05Tl5Ss3F02JeajspAQrPw63N+T8Vm4/QWFCIalP2anrc+Z/V0d1278vN7rF1JRLUr/TR3bXNZu6qg3ofalby4fpqrgsI0Z+GHMZhySj11fZfzO5C15jNU2ul5a06p96VcAnRa7qSKOCNvyqkebq/9NBORn2ZuVAXxWvP68lc8KGR6Xrorc6rX+5uqIKnXrzH4aRYuipOaTs9fXWxMOcdDRhrLs5Uvh+hITc+bcmJtkbuciPhsXc48F2/KgY/Bx+Bj8DH4mM6Bjy1C4WPwMfjYmhz4GHwMPgYfg4/pHPgYfOxMPHwMPgYfS8HDx+BjPXwMPgYfg4/Bx+BjKfmVOfAx+NiZeGsOfAw+Bh+z8fAx+Bh8DD4GH4t4Uw58DD4GH4OPwcfgY//Zx34Az+LpUuMUFkYAAAAASUVORK5CYII=",
    de = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAKAAAACgCAYAAACLz2ctAAAAAXNSR0IArs4c6QAABDxJREFUeJzt3LGLXGUYhfFzdUWw2ijBIBZiJVipaKOChYVFVNBORFIkrRC0s7CyU/IHaCEidgZEC4sUqRW1FkEsRCLBsLAYCKJjod+Oc9dZkolyivk91Q7Ms2/z7vm4l2/PtL+/v8g/OPv2T0mSc6/fs/L5s29OJ0mu/XIlSfLi0+dXvsfnb+LfEqDIztjQ51++98gvrtt8Pv9mfAmIKjvjh08+/DHJcpMvXsrK5+T8kb+Iz9/El4CoMo2n4HGWf3zhhSTJB+9/kSR55dRjSdY/9Qz4/E18CYgq06ff/bryHnCc5WOTx+bOn3KeOvFHkuTipdUd5vNvxJeAqDKdeO7JRbJ8T3P88m//+sXLx29Lktx+151Jknff+TxJcua1Z8Lnb+pLQFSZjj3+4CJZPrWMs3k81Xy9OJskubp3a5Lk56++T7Lc5LH5fP4mvgRElemBV59dJMneD3tJlmfzfJPHbYbd+3aTJF++9VGS5NE3Xgqfv6kvAVFlOv3mt4tk+d5mnM0nH3ovyeFbD+vuf/H5m/gSEFV2lhv51xvrscnrGG++xxtvPv9mfAmIKoduwwzW3XAdmzuYn/F8/o34EhBVpnX/FTe/zTD/fL33wvj8o3wJiCoHCdi+F8bfTl8CosrBjej2vTD+dvoSEFUO3Yi++5H7kyR37P6eJHl4Opdk+dQyzvrx307/9b0y87drvgRElYOn4Pm9rvlthrH546z/v++Vmb8d8yUgqhx0w4xNnt/bmm/uOOuf+PsvZJ2/bvOv1zd/O+ZLQFTRD8iv+hIQVfQD8qu+BEQV/YD8qi8BUUU/IL/qS0BU0Q/Ir/oSEFX0A/KrvgREFf2A/KovAVFFPyC/6ktAVNEPyK/6EhBV9APyq74ERBX9gPyqLwFRRT8gv+pLQFTRD8iv+hIQVfQDml+dLwFRRT+g+dX5EhBV9AOaX50vAVFFPyC/6ktAVNEPyK/6EhBV9APyq74ERBX9gPyqLwFRRT8gv+pLQFTRD8iv+hIQVfQD8qu+BEQV/YD8qi8BUUU/IL/qS0BU0Q/Ir/oSEFX0A/KrvgREFf2A/KovAVFFPyC/6ktAVNEPaH51vgREFf2A5lfnS0BU0Q9ofnW+BEQV/YD8qi8BUUU/IL/qS0BU0Q/Ir/oSEFX0A/KrvgREFf2A/KovAVFFPyC/6ktAVNEPyK/6EhBV9APyq74ERBX9gPyqLwFRRT8gv+pLQFTRD8iv+hIQVfQD8qu+BEQV/YD8qi8BUUU/oPnV+RIQVfQDml+dLwFRRT+g+dX5EhBV9APyq74ERBX9gPyqLwFRRT8gv+pLQFTRD8iv+hIQVfQD8qu+BEQV/YD8qi8BUUU/IL/qS0BU0Q/Ir/oSEFX0A/KrvgREFf2A/KovAVFFPyC/6ktAVNEPyK/6EhBV9APyq74ERBX9gOZX50tAVNEPaH51vgRElT8BmTaxbuPOZxQAAAAASUVORK5CYII=",
    bt = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAFAAAABQCAYAAACOEfKtAAAAAXNSR0IArs4c6QAABKxJREFUeJztnE9PE0EYh38VWExJlCoR/0SCJC6HgtI1wUQTExMvnjwpMfHihU/gwaMfoDduPZsYOZB41RgPRpNyqBLsAUzAoESDEJAosUVTDzDLzG63W3zXvjs7zoXtMs/M9M3szsyTF1LI52vOQCcAoLRQgVUso16pXszCGehEaaECUV8wJvMpZ2qiVlqoKJW9jVQvZt1r0UjQZ9P4FPL5WiM4qKGgYhqfQj5fqwcN3XaUz+8elZSGrGLZbdBkPmXdvKvMwKBnHWj8jjCVPxAGi+dd3Gv0GJjIu4uIiKy3QqOXrJjmJvOpoG2M3JB8Tzz7MmMyr2xjRLTDVqKgaW4i785AeZp6p7jopNlpbhKv7APlCs2sRN6BmMg3vY3hPjLFlfdtY0QFGQTUaR60HTCRb/e1sltkoF70rSDQMD7lTE3Uwo453iPPfo9JSeZTztREDYjnMUkH/kDYeyGsc514q1j2BYraf2x8YKMVMogPO020YvzsPlAOYNj2Qq4f1I6RPlAUZ6DTreflAQTOHPnlLoJojA8UgxHXcgmand4VUm4ztP8X00C6K7Lxs/tAeUDi2iqWYRcK7oC9A7eKZaVus/0PH9pCNWdHOn52H/j9/gQ+nL/s+zL9M6/q3he/k4u3Xt2X/sbGzo3u7mT6QG8gRZDq3QOA0dMHMf3xp/LF5LpK/y+md+7lbFhzy8n1gXahgA/nL6N/5hXGRvoAAItrK5g8csENnjdwo6cPAoB7b358fK//rR9q5+muZPtAu1AAAIyN9GFxbcU3w+QiB9g3E8+OAAAGbwy592Y308n2gXah4AbuzNFj7s/Hb5cUvpnAVXM2hvsszC5VMdxnoaMn88/GHw8fuPuo9b9/6wZJBK7z3h0AQCX/MDDAInBK8DbTLRl/W1s290CGAeDz+m8AwIlMO0oLFZzItPuuP3UdQdvyV1/n++al99TKtStYy2bx5flrzN+6hZPXc5hdqqL3cBvaL53DzNRLLG/+wtDxw3g6v4byl2++4KG7GyuVjpaNX5mBzZ4Zw45b++KlAMp7NPEI1vtsT04qgXP5q6MtHz+7D9xeXcfck3d7fM6G9WbeDab3GlAXBwCYe7bINn52H7i9uo6Onkxz/OApZXEA4C4QxvrA2c1087zTu7M4OL3o6Mm4gW/V+OsdK2PjA6k8l09k94FUntsnxsIH6uwT2X0glef2iew+kMpz+0R2H0jluX1ibHwglefyibHygTr6xFj5QCrP4RNj4wOpPJdPjIcPpPKMPpHfB1J5Zp/I7wOpPLNPZPeBVJ7bJ7L7QCrP7RPZfSDVx3H7xMh8IJeP4/aRZB/I7eO8pdV8JD5QFA4fJ/N/O34KT/aB3D7OW1q90JF9ILePo46fypN9ILePE1+Oy0dG5gN1ze+j8pH6QB3z+6h8pD5Qx/w+Kh+ZD9Q1v4/KR+MDNc7vo/J0H6h5fh+Vp/tAzfP7qDzZB3L7OEDzvxfm9nGicPFkH8jt47j5xOQHcvHa5wdy84nID9TaB3qLabz2+YHcvPb5gdx8YvIDufhE5Qdq7wNN5BOTH8jFJyM/kJH///8Difz//x9I5LXPD+Tmtc8P5Ob/ABYanuSEuH3aAAAAAElFTkSuQmCC",
    na = "https://playorna.com/planet_osm_polygon.json",
    yt = t => ["case", ["==", ["get", "amenity"], "place_of_worship"], "#9a8552", t];
class ia {
    constructor(e) {
        this.extrude = e.extrude
    }
}
class Hs extends ia {
    preload(e) {
        this.loadedImages = {}, this._map = e, this._map.on("load", () => {
            this.loadAndApplyImage("water", w, "fill-pattern", ["water"]), this.loadAndApplyImage("forest", O, "fill-extrusion-pattern", ["woods"], () => {
                this.loadAndApplyImage("forest", O, "fill-pattern", ["trees"])
            }), this.loadAndApplyImage("dirt", De, "line-pattern", ["roads"]), this.loadAndApplyImage("grass", re, "background-pattern", ["background_"], () => {
                this.loadAndApplyImage("grass", re, "fill-pattern", ["land"])
            })
        })
    }
    loadAndApplyImage(e, a, s, n, r) {
        const c = () => {
            if (n)
                for (const g of n) this._map.setPaintProperty(g, s, e);
            r != null && r()
        };
        e in this.loadedImages ? c() : this._map.loadImage(a, (g, E) => {
            if (!g) try {
                this._map.addImage(e, E), this.loadedImages[e] = !0, c()
            } catch {}
        })
    }
    getStyles() {
        const e = ["get", "feature"],
            a = ["highway_motorway", "highway_trunk", "highway_primary"],
            s = ["highway_secondary", "highway_tertiary"],
            n = ["highway_footway", "highway_path", "highway_pedestrian", "highway_cycleway", "highway_steps", "highway_bridleway", "highway_track"],
            r = g => ["interpolate", ["exponential", 1.6],
                ["zoom"], 15, ["match", e, a, 7 + g, s, 5.5 + g, 4 + g], 19, ["match", e, a, 34 + g * 3, s, 26 + g * 3, 18 + g * 3]
            ],
            c = ["case", ["==", ["get", "amenity"], "place_of_worship"], 7, ["match", ["get", "building"],
                ["house", "detached", "garage", "shed", "hut"], 1.5, ["residential", "retail", "terrace"], 2.5, ["commercial", "school", "hospital", "university"], 3.5, ["apartments", "office", "hotel"], 4.5, ["church", "chapel", "cathedral", "castle", "tower"], 8, 2.5
            ]];
        return {
            version: 8,
            name: "t-rex",
            metadata: {
                "mapbox:autocomposite": !1,
                "maputnik:renderer": "mbgljs"
            },
            sources: {
                planet_osm_polygon: {
                    type: "vector",
                    url: na
                }
            },
            transition: {
                duration: 0,
                delay: 0
            },
            light: {
                anchor: "viewport",
                color: "#fff6e8",
                intensity: .45,
                position: [1.2, 210, 35]
            },
            layers: [{
                id: "background_",
                type: "background",
                paint: {
                    "background-color": "#4c5f46"
                },
                interactive: !1
            }, {
                id: "land",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "land",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#4c5f46"
                },
                interactive: !1
            }, {
                id: "leisure",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "leisure",
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "rgba(150, 200, 105, 0.18)"
                },
                interactive: !1
            }, {
                id: "cliffs",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "cliffs",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "rgba(125, 125, 125, 1)"
                },
                interactive: !1
            }, {
                id: "water",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "water",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#2e648e"
                },
                interactive: !1
            }, {
                id: "water_lines",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "water_lines",
                filter: ["!=", ["get", "int_tunnel"], "yes"],
                paint: {
                    "line-color": "#2e648e",
                    "line-width": ["interpolate", ["exponential", 1.5],
                        ["zoom"], 14, ["match", ["get", "waterway"],
                            ["river", "canal"], 8, 3
                        ], 19, ["match", ["get", "waterway"],
                            ["river", "canal"], 48, 14
                        ]
                    ]
                },
                layout: {
                    "line-cap": "round",
                    "line-join": "round"
                },
                interactive: !1
            }, {
                id: "ocean",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "ocean",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#2e648e"
                },
                interactive: !1
            }, {
                id: "buildings_shadow",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "buildings",
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "rgba(0, 0, 0, 0.3)",
                    "fill-translate": ["interpolate", ["linear"],
                        ["zoom"], 15, ["literal", [1, 1]], 19, ["literal", [5, 5]]
                    ],
                    "fill-translate-anchor": "viewport"
                },
                interactive: !1
            }, {
                id: "buildings",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "buildings",
                layout: {},
                paint: {
                    "fill-color": "rgba(67, 87, 62, 1)",
                    "fill-outline-color": "rgba(20, 25, 18, 0.6)"
                },
                interactive: !1
            }, {
                id: "woods",
                type: "fill-extrusion",
                source: "planet_osm_polygon",
                "source-layer": "woods",
                layout: {},
                paint: {
                    "fill-extrusion-color": "#286e4d",
                    "fill-extrusion-height": this.extrude ? ["interpolate", ["linear"],
                        ["zoom"], 14, 2, 17, 6
                    ] : 0,
                    "fill-extrusion-vertical-gradient": !0
                },
                interactive: !1
            }, {
                id: "paths",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "roads",
                minzoom: 15,
                filter: ["match", e, n, !0, !1],
                paint: {
                    "line-color": "rgba(222, 202, 160, 0.85)",
                    "line-width": ["interpolate", ["linear"],
                        ["zoom"], 15, 1.25, 19, 4
                    ],
                    "line-dasharray": [1, 1.5]
                },
                interactive: !1
            }, {
                id: "roads_casing",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "roads",
                filter: ["match", e, n, !1, !0],
                paint: {
                    "line-color": "rgba(28, 22, 14, 0.45)",
                    "line-width": r(3),
                    "line-blur": 1
                },
                layout: {
                    "line-cap": "round",
                    "line-join": "round"
                },
                interactive: !1
            }, {
                id: "roads",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "roads",
                filter: ["match", e, n, !1, !0],
                paint: {
                    "line-color": "#9e8966",
                    "line-blur": .5,
                    "line-width": r(0)
                },
                layout: {
                    "line-cap": "round",
                    "line-join": "round"
                },
                interactive: !1
            }, {
                id: "railway_ties",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "railways",
                minzoom: 15,
                paint: {
                    "line-color": "#6b5a45",
                    "line-width": ["interpolate", ["linear"],
                        ["zoom"], 15, 6, 19, 14
                    ],
                    "line-dasharray": [.2, .8]
                },
                interactive: !1
            }, {
                id: "railways",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "railways",
                paint: {
                    "line-color": "#3a3632",
                    "line-width": ["interpolate", ["linear"],
                        ["zoom"], 15, 2, 19, 4
                    ]
                },
                interactive: !1
            }, {
                id: "bridges_casing",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "bridges",
                paint: {
                    "line-color": "rgba(20, 15, 10, 0.6)",
                    "line-width": ["interpolate", ["linear"],
                        ["zoom"], 15, 11, 19, 30
                    ]
                },
                interactive: !1
            }, {
                id: "bridges",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "bridges",
                paint: {
                    "line-color": "#b39a72",
                    "line-opacity": 1,
                    "line-width": ["interpolate", ["linear"],
                        ["zoom"], 15, 7, 19, 24
                    ]
                },
                interactive: !1
            }, {
                id: "tunnels",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "tunnels",
                paint: {
                    "line-color": "#9e8966",
                    "line-opacity": .35,
                    "line-width": ["interpolate", ["linear"],
                        ["zoom"], 15, 2, 19, 6
                    ],
                    "line-dasharray": [1.5, 1.5]
                },
                interactive: !1
            }, {
                id: "trees_shadow",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "trees",
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "rgba(0, 0, 0, 0.25)",
                    "fill-translate": ["interpolate", ["linear"],
                        ["zoom"], 15, ["literal", [1, 2]], 19, ["literal", [4, 6]]
                    ],
                    "fill-translate-anchor": "viewport"
                },
                interactive: !1
            }, {
                id: "trees",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "trees",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#286e4d"
                },
                interactive: !1
            }, ...this.extrude ? [{
                id: "buildings_3d",
                type: "fill-extrusion",
                source: "planet_osm_polygon",
                "source-layer": "buildings",
                minzoom: 15,
                paint: {
                    "fill-extrusion-color": yt("#55664d"),
                    "fill-extrusion-height": ["interpolate", ["linear"],
                        ["zoom"], 15, 0, 16.5, c
                    ],
                    "fill-extrusion-opacity": .92,
                    "fill-extrusion-vertical-gradient": !0
                },
                interactive: !1
            }] : [], {
                id: "springs",
                type: "circle",
                source: "planet_osm_polygon",
                "source-layer": "springs",
                minzoom: 15,
                paint: {
                    "circle-color": "#7fd3ff",
                    "circle-radius": ["interpolate", ["linear"],
                        ["zoom"], 15, 2, 19, 6
                    ],
                    "circle-stroke-color": "rgba(255, 255, 255, 0.8)",
                    "circle-stroke-width": 1,
                    "circle-blur": .3
                },
                interactive: !1
            }, {
                id: "restricted",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "restricted",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "rgba(255, 0, 0, 1)",
                    "fill-opacity": .12
                },
                interactive: !1
            }]
        }
    }
    setBuildingColor(e) {
        this._map.setPaintProperty("buildings", "fill-color", e), this._map.getLayer("buildings_3d") && this._map.setPaintProperty("buildings_3d", "fill-extrusion-color", yt(e))
    }
    applyLight(e) {
        const a = {
                night: ["#e6e9f0", .3],
                moon: ["#eceaf0", .3],
                chaos: ["#f0eaf0", .4],
                crimson_chaos: ["#f6e8e4", .45],
                snow: ["#f2f6fa", .5],
                rain: ["#e9edef", .35]
            },
            [s, n] = a[e] || ["#fff6e8", .45];
        this._map.setLight({
            anchor: "viewport",
            color: s,
            intensity: n,
            position: [1.2, 210, 35]
        })
    }
    applyContext(e, a) {
        const s = e + "_" + a;
        this.styleContext != s && (this.styleContext = s, this.applyLight(e == "vessel" ? a : e), e == "vessel" ? a == "balor" ? (this.loadAndApplyImage("night", C, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("night", C, "fill-pattern", ["land"])
        }), this.setBuildingColor("rgba(80,80,80,1)"), this.loadAndApplyImage("forest", O, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest", O, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("lava", Le, "fill-pattern", ["water"])) : a == "lyonesse" ? (this.loadAndApplyImage("snow", le, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("snow", le, "fill-pattern", ["land"])
        }), this.setBuildingColor("rgba(170,170,170,1)"), this.loadAndApplyImage("forest_snow", de, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest_snow", de, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("ice", zs, "fill-pattern", ["water"])) : a == "svarga" ? (this.loadAndApplyImage("grass_rain", ue, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("grass_rain", ue, "fill-pattern", ["land"])
        }), this.loadAndApplyImage("forest_brown", v, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest_brown", v, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])) : a == "lythryn" ? (this.loadAndApplyImage("grass_enchanted", _t, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("grass_enchanted", _t, "fill-pattern", ["land"])
        }), this.loadAndApplyImage("forest_enchanted", bt, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest_enchanted", bt, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])) : a == "jotunheim" ? (this.loadAndApplyImage("dirt", De, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("dirt", De, "fill-pattern", ["land"])
        }), this.loadAndApplyImage("forest_brown", v, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest_brown", v, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])) : a == "nothren" ? (this.loadAndApplyImage("night", C, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("night", C, "fill-pattern", ["land"])
        }), this.loadAndApplyImage("forest_brown", v, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest_brown", v, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])) : a == "gloom" && (this.loadAndApplyImage("grass_brown", ce, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("grass_brown", ce, "fill-pattern", ["land"])
        }), this.setBuildingColor("rgba(80,50,50,1)"), this.loadAndApplyImage("forest_brown", v, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest_brown", v, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("muk", Gs, "fill-pattern", ["water"])) : e == "sun" ? (this.loadAndApplyImage("grass_brown", ce, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("grass_brown", ce, "fill-pattern", ["land"])
        }), this.loadAndApplyImage("forest_brown", v, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest_brown", v, "fill-extrusion-pattern", ["woods"])
        }), this.setBuildingColor("#3c2a1f"), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])) : e == "rain" ? (this.loadAndApplyImage("grass_rain", ue, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("grass_rain", ue, "fill-pattern", ["land"])
        }), this.setBuildingColor("rgba(26,71,39,1)"), this.loadAndApplyImage("forest", O, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest", O, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])) : e == "snow" ? (this.loadAndApplyImage("snow", le, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("snow", le, "fill-pattern", ["land"])
        }), this.setBuildingColor("rgba(85,85,85,1)"), this.loadAndApplyImage("forest_snow", de, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest_snow", de, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])) : e == "moon" ? (this.loadAndApplyImage("night", C, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("night", C, "fill-pattern", ["land"])
        }), this.setBuildingColor("rgba(90,50,50,1)"), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])) : e == "chaos" ? (this.loadAndApplyImage("chaos", At, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("chaos", At, "fill-pattern", ["land"])
        }), this.setBuildingColor("rgba(50,20,50,1)"), this.loadAndApplyImage("lava", Le, "fill-pattern", ["water"])) : e == "crimson_chaos" ? (this.loadAndApplyImage("crimson_chaos", ht, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("crimson_chaos", ht, "fill-pattern", ["land"])
        }), this.loadAndApplyImage("forest_brown", v, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest_brown", v, "fill-extrusion-pattern", ["woods"])
        }), this.setBuildingColor("rgba(100,0,0,1)"), this.loadAndApplyImage("lava", Le, "fill-pattern", ["water"])) : e == "night" ? (this.loadAndApplyImage("night", C, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("night", C, "fill-pattern", ["land"])
        }), this.setBuildingColor("rgba(80,80,80,1)"), this.loadAndApplyImage("forest", O, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest", O, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])) : (this.loadAndApplyImage("grass", re, "background-pattern", ["background_"], () => {
            this.loadAndApplyImage("grass", re, "fill-pattern", ["land"])
        }), this.setBuildingColor("#424c3f"), this.loadAndApplyImage("forest", O, "fill-pattern", ["trees"], () => {
            this.loadAndApplyImage("forest", O, "fill-extrusion-pattern", ["woods"])
        }), this.loadAndApplyImage("water", w, "fill-pattern", ["water"])))
    }
    applyStyles(e) {
        var a, s;
        try {
            (s = (a = e.vessel) == null ? void 0 : a.config) != null && s.style ? this.styleContext != "vessel" && (this.styleContext = "vessel", this.applyContext("vessel", e.vessel.config.style)) : I.weather == 0 ? this.applyContext("sun", "sun") : I.weather == 1 ? this.applyContext("rain", "rain") : I.weather == 2 ? this.applyContext("snow", "snow") : I.weather == 9 ? this.applyContext("moon", "moon") : I.weather == 10 ? this.applyContext("chaos", "chaos") : I.weather == 11 ? this.applyContext("crimson_chaos", "crimson_chaos") : I.nighttime ? this.applyContext("night", "night") : this.applyContext("", "")
        } catch {}
    }
}
class gl extends ia {
    preload(e) {
        this._map = e
    }
    getStyles() {
        return {
            version: 8,
            name: "t-rex",
            metadata: {
                "mapbox:autocomposite": !1,
                "maputnik:renderer": "mbgljs"
            },
            sources: {
                planet_osm_polygon: {
                    type: "vector",
                    url: na
                }
            },
            transition: {
                duration: 0,
                delay: 0
            },
            layers: [{
                id: "background_",
                type: "background",
                paint: {
                    "background-color": "#4c5f46"
                },
                interactive: !1
            }, {
                id: "land",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "land",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#4c5f46"
                },
                interactive: !1
            }, {
                id: "water",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "water",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#2e648e"
                },
                interactive: !1
            }, {
                id: "water_lines",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "water_lines",
                paint: {
                    "line-color": "#2e648e",
                    "line-width": 2
                },
                interactive: !1
            }, {
                id: "ocean",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "ocean",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#2e648e"
                },
                interactive: !1
            }, {
                id: "buildings",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "buildings",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#424c3f"
                },
                interactive: !1
            }, {
                id: "woods",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "woods",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#286e4d"
                },
                interactive: !1
            }, {
                id: "trees",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "trees",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#286e4d"
                },
                interactive: !1
            }, {
                id: "roads",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "roads",
                paint: {
                    "line-color": "#9e8966",
                    "line-width": 15
                },
                layout: {},
                interactive: !1
            }, {
                id: "bridges",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "bridges",
                paint: {
                    "line-color": "#9e8966",
                    "line-opacity": 1,
                    "line-width": 12
                },
                interactive: !1
            }, {
                id: "tunnels",
                type: "line",
                source: "planet_osm_polygon",
                "source-layer": "tunnels",
                paint: {
                    "line-color": "#9e8966",
                    "line-opacity": .5
                },
                interactive: !1
            }, {
                id: "cliffs",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "cliffs",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "rgba(125, 125, 125, 1)"
                },
                interactive: !1
            }, {
                id: "springs",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "springs",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "#378fd0"
                },
                interactive: !1
            }, {
                id: "restricted",
                type: "fill",
                source: "planet_osm_polygon",
                "source-layer": "restricted",
                layout: {},
                paint: {
                    "fill-antialias": !1,
                    "fill-color": "rgba(255, 0, 0, 1)",
                    "fill-opacity": .5
                },
                interactive: !1
            }]
        }
    }
    applyStyles(e) {
        var a, s;
        (s = (a = e.vessel) == null ? void 0 : a.config) != null && s.style ? this.styleContext != "vessel" && (this.styleContext = "vessel", e.vessel.config.style == "balor" ? (this._map.setPaintProperty("background_", "background-color", "rgba(50,50,50,1)"), this._map.setPaintProperty("land", "fill-color", "rgba(50,50,50,1)"), this._map.setPaintProperty("roads", "line-color", "rgba(150,150,150,1)")) : e.vessel.config.style == "lyonesse" && (this._map.setPaintProperty("background_", "background-color", "rgba(250,250,250,1)"), this._map.setPaintProperty("land", "fill-color", "rgba(250,250,250,1)"), this._map.setPaintProperty("roads", "line-color", "rgba(150,150,150,1)"))) : I.weather == 0 ? this.styleContext != "sun" && (this.styleContext = "sun", this._map.setPaintProperty("background_", "background-color", "rgba(145, 133, 94,1)"), this._map.setPaintProperty("land", "fill-color", "rgba(145, 133, 94,1)")) : I.weather == 2 ? this.styleContext != "snow" && (this.styleContext = "snow", this._map.setPaintProperty("background_", "background-color", "rgba(250,250,250,1)"), this._map.setPaintProperty("land", "fill-color", "rgba(250,250,250,1)"), this._map.setPaintProperty("roads", "line-color", "rgba(150,150,150,1)")) : I.weather == 9 ? this.styleContext != "moon" && (this.styleContext = "moon", this._map.setPaintProperty("background_", "background-color", "rgba(50,50,50,1)"), this._map.setPaintProperty("land", "fill-color", "rgba(50,50,50,1)"), this._map.setPaintProperty("roads", "line-color", "rgba(190,150,150,1)")) : I.weather == 10 ? this.styleContext != "chaos" && (this.styleContext = "chaos", this._map.setPaintProperty("background_", "background-color", "rgba(100,50,100,1)"), this._map.setPaintProperty("land", "fill-color", "rgba(100,50,100,1)"), this._map.setPaintProperty("roads", "line-color", "rgba(190,150,150,1)")) : I.nighttime ? this.styleContext != "night" && (this.styleContext = "night", this._map.setPaintProperty("background_", "background-color", "rgba(50,50,50,1)"), this._map.setPaintProperty("land", "fill-color", "rgba(50,50,50,1)"), this._map.setPaintProperty("roads", "line-color", "rgba(150,150,150,1)")) : this.styleContext != "" && (this.styleContext = "", this._map.setPaintProperty("background_", "background-color", "#4c5f46"), this._map.setPaintProperty("land", "fill-color", "#4c5f46"), this._map.setPaintProperty("roads", "line-color", "#9e8966"))
    }
}
var Qs = Object.defineProperty,
    Fs = Object.getOwnPropertyDescriptor,
    Ye = (t, e, a, s) => {
        for (var n = s > 1 ? void 0 : s ? Fs(e, a) : e, r = t.length - 1, c; r >= 0; r--)(c = t[r]) && (n = (s ? c(e, a, n) : c(n)) || n);
        return s && n && Qs(e, a, n), n
    };
let ae = class extends Ea {
    constructor() {
        super(...arguments), this.coordinates = {
            lng: -75.695,
            lat: 45.424721
        }, this.selectedLocation = null, this.selectedStyle = null, this.showTools = !0, this.map = null
    }
    mounted() {
        this.style = new Hs({
            extrude: !0
        }), console.log(this.style.getStyles()), this.map = new we.Map({
            container: "debugmapbox",
            style: this.style.getStyles(),
            bearing: 45,
            minZoom: 16,
            maxZoom: 18.5,
            zoom: 17,
            center: new we.LngLat(this.coordinates.lng, this.coordinates.lat)
        }), this.style.preload(this.map)
    }
    get presetPositions() {
        return [{
            name: "Toronto",
            lat: 43.65107,
            lng: -79.347015
        }, {
            name: "New York",
            lat: 40.712776,
            lng: -74.005974
        }, {
            name: "London",
            lat: 51.507351,
            lng: -.127758
        }, {
            name: "Tokyo",
            lat: 35.689487,
            lng: 139.691711
        }, {
            name: "Sydney",
            lat: -33.86882,
            lng: 151.20929
        }]
    }
    onSelectedStyle() {
        var t;
        console.log("selected style", this.selectedStyle), this.selectedStyle && ((t = this.style) == null || t.applyContext(this.selectedStyle.context, this.selectedStyle.style))
    }
    get presetStyles() {
        return [{
            name: "Vessel: Balor",
            style: "balor",
            context: "vessel"
        }, {
            name: "Vessel: Lyonesse",
            style: "lyonesse",
            context: "vessel"
        }, {
            name: "Vessel: Svarga",
            style: "svarga",
            context: "vessel"
        }, {
            name: "Vessel: Lythryn",
            style: "lythryn",
            context: "vessel"
        }, {
            name: "Vessel: Jotunheim",
            style: "jotunheim",
            context: "vessel"
        }, {
            name: "Vessel: Nothren",
            style: "nothren",
            context: "vessel"
        }, {
            name: "Vessel: Gloom",
            style: "gloom",
            context: "vessel"
        }, {
            name: "Sun",
            style: "sun",
            context: "sun"
        }, {
            name: "Rain",
            style: "rain",
            context: "rain"
        }, {
            name: "Snow",
            style: "snow",
            context: "snow"
        }, {
            name: "Moon",
            style: "moon",
            context: "moon"
        }, {
            name: "Chaos",
            style: "chaos",
            context: "chaos"
        }, {
            name: "Night",
            style: "night",
            context: "night"
        }]
    }
    goTo() {
        var t;
        (t = this.map) == null || t.setCenter(new we.LngLat(this.coordinates.lng, this.coordinates.lat))
    }
    onSelectedLocation() {
        console.log("selected location", this.selectedLocation), this.selectedLocation && (this.coordinates.lat = this.selectedLocation.lat, this.coordinates.lng = this.selectedLocation.lng, this.goTo())
    }
};
Ye([Vt("selectedStyle")], ae.prototype, "onSelectedStyle", 1);
Ye([Vt("selectedLocation")], ae.prototype, "onSelectedLocation", 1);
ae = Ye([Sa], ae);
const qs = {
        key: 0
    },
    Xs = ["value"],
    Js = ["value"];

function Ys(t, e, a, s, n, r) {
    return k(), M("div", null, [t.showTools ? (k(), M("div", qs, [oe(P("input", {
        type: "number",
        "onUpdate:modelValue": e[0] || (e[0] = c => t.coordinates.lat = c),
        step: "any",
        placeholder: "Enter latitude"
    }, null, 512), [
        [et, t.coordinates.lat]
    ]), oe(P("input", {
        type: "number",
        "onUpdate:modelValue": e[1] || (e[1] = c => t.coordinates.lng = c),
        step: "any",
        placeholder: "Enter longitude"
    }, null, 512), [
        [et, t.coordinates.lng]
    ]), P("button", {
        onClick: e[2] || (e[2] = (...c) => t.goTo && t.goTo(...c))
    }, "Go to"), oe(P("select", {
        "onUpdate:modelValue": e[3] || (e[3] = c => t.selectedLocation = c)
    }, [e[6] || (e[6] = P("option", {
        value: null
    }, "--- Select a location ---", -1)), (k(!0), M(at, null, st(t.presetPositions, (c, g) => (k(), M("option", {
        key: g,
        value: c
    }, ne(c.name) + " (" + ne(c.lat) + ", " + ne(c.lng) + ")", 9, Xs))), 128))], 512), [
        [tt, t.selectedLocation]
    ]), oe(P("select", {
        "onUpdate:modelValue": e[4] || (e[4] = c => t.selectedStyle = c)
    }, [e[7] || (e[7] = P("option", {
        value: null
    }, "--- Select a style ---", -1)), (k(!0), M(at, null, st(t.presetStyles, (c, g) => (k(), M("option", {
        key: g,
        value: c
    }, ne(c.name), 9, Js))), 128))], 512), [
        [tt, t.selectedStyle]
    ]), P("button", {
        onClick: e[5] || (e[5] = c => t.showTools = !1)
    }, "Hide tools (refresh to show again)")])) : Ut("", !0), e[8] || (e[8] = P("div", null, [P("div", {
        id: "debugmapbox"
    })], -1))])
}
const Ks = kt(ae, [
        ["render", Ys]
    ]),
    G = xt(Bs);
G.use(B);
G.use(Ns);
G.use(wa);
G.use(Ta, {
    zoomFrequency: 1,
    zoomDistance: 1
});
Ra({
    app: G,
    dsn: l.SENTRY_DSN,
    sendDefaultPii: !1,
    environment: window.DEBUG ? "development" : "production",
    enabled: !window.DEBUG,
    release: window.APP_VERSION,
    integrations: [],
    ignoreErrors: ["Network Error", "Request failed", "timeout of ", "Request failed with status code 404"]
});
Pa("Loading", {});
Nt.init(l.MIXPANEL_TOKEN, {
    debug: l.DEBUG,
    ignore_dnt: l.DEBUG
});
G.use(t => {
    t.config.globalProperties.CONFIG = l, t.config.globalProperties.DEBUG = window.DEBUG, t.config.globalProperties.publishUrl = Ft
});
window.app = {
    $t: B.global.t
};
window.onload = () => {
    const t = document.getElementById("app"),
        e = new URLSearchParams(window.location.search);
    t ? G.mount("#app") : e.get("viewer") == "1" && (document.getElementById("debugmap"), xt(Ks).mount("#debugmap"))
};
const ra = "audioconfig",
    vt = {
        music: !0,
        battleMusic: !0,
        sfx: !0,
        musicVolume: 100,
        sfxVolume: 100,
        vibration: "all",
        origintown: "town"
    },
    ve = localStorage.getItem(ra),
    f = ve != null ? {
        ...vt,
        ...JSON.parse(ve)
    } : {
        ...vt
    };
ve != null && JSON.parse(ve).musicVolume === void 0 && (f.musicVolume = f.music ? 100 : 0, f.sfxVolume = f.sfx ? 100 : 0);
const Zs = () => {
        localStorage.setItem(ra, JSON.stringify(f))
    },
    la = () => {
        const t = f.musicVolume / 100,
            e = f.sfxVolume / 100;
        u && typeof u.setAudioVolume == "function" ? u.setAudioVolume(t, e) : m && m.messageHandlers.jsinterface.postMessage({
            method: "setAudioVolume",
            music: t,
            sfx: e
        })
    },
    fl = (t, e) => {
        f.musicVolume = Math.max(0, Math.min(100, Math.round(t))), f.sfxVolume = Math.max(0, Math.min(100, Math.round(e))), f.music = f.musicVolume > 0, f.sfx = f.sfxVolume > 0, Zs(), la()
    };
la();
const pe = {
        start: "audio/start.mp3",
        click: "audio/click.mp3",
        equip: "audio/equip.mp3",
        spell_equip: "audio/spell_equip.mp3",
        gauntlet: "audio/gauntlet.mp3",
        battle: "audio/battle.mp3",
        boss: "audio/boss.mp3",
        flee: "audio/flee.mp3",
        shop: "audio/shop.mp3",
        blacksmith: "audio/blacksmith.mp3",
        bestiary: "audio/bestiary.mp3",
        dungeon: "audio/dungeon.mp3",
        keep: "audio/keep.mp3",
        alchemist: "audio/alchemist.mp3",
        arena: "audio/arena.mp3",
        heartbeat: "audio/heartbeat.mp3",
        level_up: "audio/level_up.mp3",
        award_item: "audio/award_item.mp3",
        buy: "audio/fx/win.mp3",
        win: "audio/fx/win.mp3",
        lose: "audio/fx/lose.mp3",
        defeat: "audio/defeat.mp3",
        astraltree: "audio/fx/astraltree.mp3",
        miss: "audio/fx/miss.mp3",
        ice: "audio/fx/ice.mp3",
        arrow: "audio/fx/arrow.mp3",
        spark: "audio/fx/spark.mp3",
        storm: "audio/fx/storm.mp3",
        attack: "audio/fx/attack.mp3",
        magic: "audio/fx/magic.mp3",
        blunt: "audio/fx/blunt.mp3",
        heal: "audio/fx/heal.mp3",
        dark: "audio/fx/dark.mp3",
        multi_attack: "audio/fx/multi_attack.mp3",
        quake: "audio/fx/quake.mp3",
        explode: "audio/fx/explode.mp3",
        flame: "audio/fx/flame.mp3",
        meteor: "audio/fx/meteor.mp3",
        buff: "audio/fx/buff.mp3",
        dog1: "audio/fx/dog1.mp3",
        dog2: "audio/fx/dog2.mp3",
        dog3: "audio/fx/dog3.mp3",
        step1: "audio/fx/step1.mp3",
        step2: "audio/fx/step2.mp3",
        step3: "audio/fx/step3.mp3",
        step4: "audio/fx/step1.mp3",
        chest_open_start1: "audio/animated_chest/zapsplat/UI_Build Up.mp3",
        chest_open_start2: "audio/animated_chest/zapsplat/zapsplat_cartoon_orchestra_ascend_climb_fast_107255.mp3",
        chest_open_finish: "audio/animated_chest/zapsplat/open_finish.mp3",
        chest_open_crinkle: "audio/animated_chest/zapsplat/crinkle.mp3"
    },
    It = .3,
    H = {},
    Ws = t => {
        if (!p.paused) {
            if (t == "buzz") u && f.vibration == "all" && u.smallBuzz();
            else if (t == "long_buzz") u && f.vibration != "none" && u.longBuzz();
            else if (t in pe && f.sfx)
                if (u) u.playSound(pe[t]);
                else if (m) m.messageHandlers.jsinterface.postMessage({
                method: "playSound",
                key: pe[t]
            });
            else if (t in H) try {
                H[t].volume = It * f.sfxVolume / 100, H[t].play()
            } catch {} else {
                H[t] = new Audio(l.STATIC_URL + pe[t]), H[t].volume = It * f.sfxVolume / 100;
                try {
                    const e = H[t].play();
                    e && e.then(function() {
                        return !0
                    }).catch(function() {
                        return !0
                    })
                } catch (e) {
                    console.log(e)
                }
            }
        }
    },
    Et = {
        play: Ws
    },
    me = d({
        counts: {}
    });
class $s {
    constructor() {
        this.ihash = null, this.lastCount = 0, this.cache = {}
    }
    clear() {
        this.cache = {}, this.ihash = null
    }
    getStacks(e, a, s = !1) {
        if (s && "stacks" in this.cache) {
            const n = this.cache.stacks[1];
            a == null || a(n)
        } else this.get("stacks", n => {
            const r = {};
            for (const c of n) c.count !== void 0 && (r[c.id] = c.count);
            me.counts = r, a == null || a(n)
        })
    }
    consume(e, a, s = 1) {
        if ("stacks" in this.cache) {
            for (const n of this.cache.stacks[1])
                if (n.id == a) {
                    const r = (n.count ?? 0) - s;
                    return r > 0 ? (n.count = r, me.counts[a] = r, n) : (delete n.count, delete me.counts[a], null)
                }
        }
        return null
    }
    add(e, a, s = 1) {
        if ("stacks" in this.cache) {
            for (const n of this.cache.stacks[1])
                if (n.id == a) {
                    const r = (n.count ?? 0) + s;
                    n.count = r, me.counts[a] = r;
                    break
                }
        }
    }
    get(e, a, s = 1) {
        let n;
        e in this.cache && (n = this.cache[e][0]), V(ss, {
            basket_id: e,
            ihash: n
        }).catch(() => {
            setTimeout(() => {
                this.get(e, a, s + 1)
            }, 2e3 * s)
        }).then(r => {
            if (r) {
                if (r.data.hashvalid) {
                    a(this.cache[e][1], this.cache[e][2]);
                    return
                }
                this.cache[e] = [r.data.ihash, r.data.result ?? [], r.data.secondary ?? []], this.ihash = r.data.ihash, this.lastCount = r.data.count, a(this.cache[e][1], this.cache[e][2])
            }
        })
    }
}
const eo = new $s,
    X = d({
        state: null
    });
let Z = null,
    Ie = 0;
const to = t => {
        Ie++, X.state = t, t.milestones.some(e => e.claimable) && b.emit(Da)
    },
    ao = () => {
        if (!Z) {
            const t = Ie;
            Z = V(es).then(e => (Z = null, e.data.success && Ie == t && to(e.data.result), X.state)).catch(() => (Z = null, X.state))
        }
        return Z
    },
    Al = () => X.state ? Promise.resolve(X.state) : ao(),
    so = () => {
        Ie++, X.state = null
    },
    ca = () => {
        p.ready = !1, Ae.location = null, _.statusOpen = !1, _.errorState = "", _.areasExpanded = !1, Nt.reset(), R.clear(), Cs(), A.itemMemory = null, A.spellMemory = {}, T.intent = null, T.shop = null, J.disconnect(), fe.reset(), eo.clear(), so(), b.emit(Ge), _.scene = "loader"
    },
    hl = t => {
        x(as).then(e => {
            e.data.success && (R.forgetPlayerToken(t), ca())
        })
    },
    _l = () => {
        x(ts).then(t => {
            t.data.success && ca()
        })
    },
    bl = (t, e, a, s, n) => {
        p.blockedMessage = window.app.$t("Processing purchase.") + '<span class="warning"> ' + window.app.$t("Please do not close the game.") + "</span>", p.blocked = !0, l.REALM != "gps" && !e.startsWith(l.REALM + ".") && (e = `${l.REALM}.${e}`), p.pendingOrder = {
            itemId: e,
            for: "",
            kingdom: n,
            source: s
        };
        const r = {
            id: e,
            sku_id: a
        };
        zt || Ht ? x(Jt, {
            token: "__debug__",
            order_id: "__debug__",
            sku_id: r.sku_id,
            user_id: t.uuid,
            source: "google",
            receipt: "__debug__",
            signature: "__debug__"
        }).then(c => {
            window.appinterface.consumePurchase(c.data.uuid)
        }) : u ? u.openPayment(JSON.stringify(t), JSON.stringify(r)) : m && m.messageHandlers.jsinterface.postMessage({
            method: "openPayment",
            userId: t.uuid,
            item: r
        })
    },
    yl = (t, e, a, s) => {
        const n = {
            type_id: t.id,
            action: "item"
        };
        e && Object.assign(n, e), x(Wa, n).then(r => {
            if (r.data.success) {
                if (r.data.start_fishing) {
                    if (!r.data.uuid) {
                        Mt("No fishing uuid");
                        return
                    }
                    mt.session = {
                        fishing: {
                            uuid: r.data.uuid,
                            strength: r.data.strength
                        }
                    }, _.statusOpen = !1, _.scene = "fishing"
                }
                r.data.start_turul && (mt.session = {
                    turul: {
                        open: !0
                    }
                }, _.statusOpen = !1), r.data.hint && b.emit(La, r.data.hint), r.data.awarded && Xe.stack.push(r.data.awarded), a(r)
            } else s()
        }).catch(() => {
            s()
        })
    },
    vl = (t, e) => {
        x(os, {
            uuid: t
        }).then(a => {
            if (a.data.success) {
                if (a.data.battle) he(window.app.$t("Surprise!")), J.requestBattle({
                    type: "mimic",
                    uuid: a.data.battle
                }, (s, n) => {
                    s && qe(n), e()
                }, () => {
                    e()
                });
                else if (a.data.needs_inventory_refresh ? b.emit(Bt) : b.emit(Ge), a.data.fountain) Et.play("heal"), he(window.app.$t("The fountain recovered your HP and Mana."));
                else if (a.data.small) {
                    Et.play("award_item");
                    const s = a.data.result;
                    he(window.app.$t("You found: ") + ((s == null ? void 0 : s.name) || ""))
                } else {
                    const s = a.data.result;
                    s == null ? Mt("No item in chest") : (Xe.stack.push(s), /*GIGA: Auto Equip sees chest loot*/ typeof window.gigaNoteLoot === "function" && window.gigaNoteLoot([s]))
                }
                e()
            }
        }).catch(a => {
            console.error(a)
        })
    },
    Il = {
        gold: {
            itemId: null,
            icon: l.STATIC_URL + "img/items/gold.png"
        },
        orns: {
            itemId: null,
            icon: l.STATIC_URL + "img/items/orns.png"
        },
        aurum: {
            itemId: null,
            icon: l.STATIC_URL + "img/items/aurum.png"
        },
        knowledge: {
            itemId: null,
            icon: l.STATIC_URL + "img/items/knowledge.png"
        },
        scrolls: {
            itemId: null,
            icon: l.STATIC_URL + "img/useables/summoning_scroll.png"
        },
        florens: {
            itemId: null,
            icon: l.STATIC_URL + "img/items/florens.png"
        },
        shards: {
            itemId: "76db8e0a-3093-4d89-972a-6bbe3ae3e6c8",
            icon: l.STATIC_URL + "img/useables/tower_fragment.png"
        },
        skyshards: {
            itemId: "f3f12d67-4bda-4173-98e2-f64bdd0bfc2d",
            icon: l.STATIC_URL + "img/materials/skyshard.png"
        },
        proof_anguish: {
            itemId: "f5d2cced-a199-435a-827f-d3bf4716d8e2",
            icon: l.STATIC_URL + "img/useables/proof_anguish.png"
        },
        proof_agony: {
            itemId: "457e6cd3-e44c-4982-b1fa-daa72d9773ef",
            icon: l.STATIC_URL + "img/useables/proof_agony.png"
        },
        proof_despair: {
            itemId: "7235266a-9d74-4668-87db-b5ccb9011927",
            icon: l.STATIC_URL + "img/useables/proof_despair.png"
        },
        proof_melancholy: {
            itemId: "183c1aa7-7422-42c7-9616-c787cdf150ed",
            icon: l.STATIC_URL + "img/useables/proof_melancholy.png"
        },
        proof_torment: {
            itemId: "7fdcfe27-19d2-4ccd-b9ac-f0e30ec466cd",
            icon: l.STATIC_URL + "img/useables/proof_torment.png"
        },
        proof_adventure1: {
            itemId: "680afbfe-4d00-408c-8960-43c9193c6338",
            icon: l.STATIC_URL + "img/useables/proof_adventure1.png"
        },
        proof_adventure2: {
            itemId: "75ebf5fb-60e4-4641-97e5-579c86e424c9",
            icon: l.STATIC_URL + "img/useables/proof_adventure2.png"
        },
        proof_adventure3: {
            itemId: "c4e01961-05c2-4261-a3f7-94588683a3ab",
            icon: l.STATIC_URL + "img/useables/proof_adventure3.png"
        },
        proof_spelunking: {
            itemId: "ef985b4c-c403-419c-a59f-9244bef335ae",
            icon: l.STATIC_URL + "img/useables/proof_spelunking.png"
        },
        keys: {
            itemId: "1d3e2ed5-e9ef-4585-85d7-2df94492b32c",
            icon: l.STATIC_URL + "img/useables/gauntlet_key.png"
        },
        towerkeys: {
            itemId: "3305443d-6dcd-4aef-a752-3bff7bf4cbdc",
            icon: l.STATIC_URL + "img/useables/tower_key.png"
        },
        cores: {
            itemId: "6f89459a-7172-4b9e-8f74-07ba81d1db36",
            icon: l.STATIC_URL + "img/useables/tower_core.png"
        },
        planes: {
            itemId: "d448935d-1662-434d-9424-1eb9a23e3976",
            icon: l.STATIC_URL + "img/useables/tower_plane.png"
        },
        tokens: {
            itemId: "608f8193-cbf4-4f2b-a936-50ececc12830",
            icon: l.STATIC_URL + "img/useables/arena_token.png"
        },
        coral: {
            itemId: "a197b22b-a792-46d7-9ab0-cdf65bb3f60c",
            icon: l.STATIC_URL + "img/items/coral.png"
        },
        wood: {
            itemId: "b09f6f73-9ec8-41db-b352-0270f06ba6ae",
            icon: l.STATIC_URL + "img/materials/wood.png"
        },
        time: {
            itemId: null,
            icon: l.STATIC_URL + "img/clock.png"
        },
        stone: {
            itemId: "d4a75056-e6cc-4aa4-97f5-fa39e4ecbd86",
            icon: l.STATIC_URL + "img/materials/stone.png"
        },
        runestone: {
            itemId: "a6b21959-8f46-4af9-9e39-1251d91258e1",
            icon: l.STATIC_URL + "img/materials/runestone.png"
        },
        decor: {
            itemId: "efeb9758-0269-49e6-aa7e-e776cf68cba1",
            icon: l.STATIC_URL + "img/useables/decor_token.png"
        },
        hide: {
            itemId: "25d3fc1d-4e3f-4ab3-a156-bf61399ece84",
            icon: l.STATIC_URL + "img/materials/hide.png"
        },
        galar_hammer: {
            itemId: "df443454-d8b0-487f-882c-ccd6bff01742",
            icon: l.STATIC_URL + "img/useables/hammer.png"
        },
        proof_distance: {
            itemId: "145c24f3-ef64-4a1b-a80d-8b844ae0075c",
            icon: l.STATIC_URL + "img/useables/proof_traveler1.png"
        },
        proof_conquering: {
            itemId: "93330524-5914-4c65-8a8e-8a33310cf397",
            icon: l.STATIC_URL + "img/useables/proof_conquering1.png"
        },
        proof_crownship: {
            itemId: "f03e409f-e594-4cd8-9376-14a7b7210c9b",
            icon: l.STATIC_URL + "img/useables/proof_conquering2.png"
        },
        proof_trials: {
            itemId: "0572dfb3-a58e-49f5-901e-9a0af65a350a",
            icon: l.STATIC_URL + "img/useables/proof_trials1.png"
        },
        proof_blades: {
            itemId: "a69b1ab5-1541-44b6-9c70-d8dd586308fc",
            icon: l.STATIC_URL + "img/useables/proof_blades1.png"
        },
        proof_memory: {
            itemId: "06b2fd4a-ad70-4ece-b8e1-8f131246bacb",
            icon: l.STATIC_URL + "img/useables/proof_memory1.png"
        },
        proof_monument: {
            itemId: "ba5ff2ca-b640-4632-a2f2-c179e00b8eb0",
            icon: l.STATIC_URL + "img/useables/proof_monument1.png"
        },
        proof_beast: {
            itemId: "0e9ad64b-785b-4bc6-ae6e-3d8a46c621ea",
            icon: l.STATIC_URL + "img/useables/proof_guard1.png"
        },
        proof_arisen: {
            itemId: "93ac28d1-62d3-4d05-a15a-ddc35f355e4a",
            icon: l.STATIC_URL + "img/useables/proof_guard2.png"
        },
        proof_rarity: {
            itemId: "8b60f06a-4fec-4186-a6f3-6d61e0be2d65",
            icon: l.STATIC_URL + "img/useables/proof_guard3.png"
        },
        proof_felling: {
            itemId: "2f4b60c3-82f7-45c2-833b-13d608324d47",
            icon: l.STATIC_URL + "img/useables/proof_monument2.png"
        },
        proof_acquisition: {
            itemId: "10900aa5-57f4-4d55-b7ad-266173d9c796",
            icon: l.STATIC_URL + "img/useables/proof_monument3.png"
        },
        deepshards: {
            itemId: "9ad4a8b2-ecec-4085-9939-4dac9b84af0b",
            icon: l.STATIC_URL + "img/items/dungeon_shard.png"
        },
        apple: {
            itemId: "b4c59f38-ac4c-4b05-8968-ae77689818a5",
            icon: l.STATIC_URL + "img/useables/apple.png"
        },
        nature: {
            itemId: "3e97de49-66a9-45eb-9600-c70288a5fe5d",
            icon: l.STATIC_URL + "img/useables/nurtured_nature.png"
        },
        elm_essence: {
            itemId: "bbbe10e6-73f1-4a22-8863-882d09356330",
            icon: l.STATIC_URL + "img/useables/dark_essence.png"
        },
        purify_stone: {
            itemId: "949a85ea-0238-4201-b053-83c324a4cf8b",
            icon: l.STATIC_URL + "img/useables/purification_stone.png"
        },
        soapstone: {
            itemId: "22158ce5-0a94-455b-83c0-8bb67df02b4a",
            icon: l.STATIC_URL + "img/useables/soapstone.png"
        },
        favorstone: {
            itemId: "e5210197-ff2c-4a1e-955f-4a7f7e677cb3",
            icon: l.STATIC_URL + "img/useables/favorstone.png"
        },
        greatfavorstone: {
            itemId: "60ca69c2-0d4e-4aad-8f37-0f54d106617d",
            icon: l.STATIC_URL + "img/useables/favorstone2.png"
        },
        melody1: {
            itemId: "802cfda4-3d48-485a-a1f4-0b9c8e8c6e24",
            icon: l.STATIC_URL + "img/useables/music1.png"
        },
        melody2: {
            itemId: "1f4b1efd-83d7-41a4-92c1-2dcae792da5a",
            icon: l.STATIC_URL + "img/useables/music2.png"
        },
        melody3: {
            itemId: "3b08c9a2-39ef-4a58-9326-088035f5233e",
            icon: l.STATIC_URL + "img/useables/music3.png"
        },
        runeshoptokens: {
            itemId: "4746869b-954e-470a-8c65-e420127d1e20",
            icon: l.STATIC_URL + "img/useables/runeshop_token.png"
        }
    },
    St = Yt,
    El = rs,
    oo = ze,
    no = (t, e) => t.x == e.x && t.y == e.y,
    wt = (t, e = 2) => t == null ? "null" : t == null ? "undefined" : `x: ${t.x.toFixed(e)}, y: ${t.y.toFixed(e)}`,
    Tt = (t, e = null) => {
        e != null ? console.log(e, wt(t)) : console.log(wt(t))
    },
    ua = t => {
        const e = Yt({
            x: 0,
            y: 0
        }, t);
        return Ke(t, 1 / e)
    },
    io = (t, e) => Ke(ua(t), e),
    Ke = (t, e) => ({
        x: t.x * e,
        y: t.y * e
    }),
    Ce = ({
        x: t,
        y: e
    }, {
        x: a,
        y: s
    }) => ({
        x: t + a,
        y: e + s
    }),
    ro = ({
        x: t,
        y: e
    }, {
        x: a,
        y: s
    }) => ({
        x: t - a,
        y: e - s
    }),
    lo = ({
        x: t,
        y: e
    }, {
        x: a,
        y: s
    }) => ({
        x: t * a,
        y: e * s
    }),
    Sl = ({
        x: t,
        y: e
    }, a) => ({
        x: a(t),
        y: a(e)
    }),
    se = ([t, e]) => ({
        x: t,
        y: e
    }),
    co = [0, 0];
se(co);
const da = [-1, 0];
se(da);
const pa = [0, -1];
se(pa);
const ma = [1, 0];
se(ma);
const ga = [0, 1];
se(ga);
const uo = [da, pa, ma, ga],
    wl = ({
        x: t,
        y: e
    }) => uo.map(([a, s]) => ({
        x: a + t,
        y: s + e
    })),
    Tl = ({
        x: t,
        y: e
    }, a) => !(t < 0 || t >= a.width || e < 0 || e >= a.height),
    Rl = (t, e) => ({
        x: t,
        y: e
    }),
    Pl = t => ({
        x: t,
        y: t
    }),
    po = t => {
        const [e, a] = t.split(":"), s = {
            x: parseInt(e),
            y: parseInt(a)
        };
        return window.DEBUG && (console.assert(s.x !== void 0, `collisionsstring ${t} is not valid!`), console.assert(s.y !== void 0, `collisionsstring ${t} is not valid!`)), s
    },
    mo = ({
        x: t,
        y: e
    }) => `${t}:${e}`,
    Ol = ({
        x: t,
        y: e
    }) => Math.atan2(e, t) * (180 / Math.PI);
class y {
    constructor({
        x: e,
        y: a
    }) {
        this.x = e, this.y = a
    }
    static create(e, a) {
        return a != null && typeof e == "number" ? new y({
            x: e,
            y: a
        }) : typeof e == "number" ? new y({
            x: e,
            y: e
        }) : new y(e)
    }
    equal(e) {
        return no(this, e)
    }
    diff(e) {
        return y.create(oo(this, e))
    }
    dist(e) {
        return St(this, e)
    }
    mag() {
        return St(this, {
            x: 0,
            y: 0
        })
    }
    norm() {
        return y.create(ua(this))
    }
    rescale(e) {
        return y.create(io(this, e))
    }
    scale(e) {
        return y.create(Ke(this, e))
    }
    add(e) {
        return y.create(Ce(this, e))
    }
    addX(e) {
        return y.create(Ce(this, {
            x: e,
            y: 0
        }))
    }
    addY(e) {
        return y.create(Ce(this, {
            x: 0,
            y: e
        }))
    }
    sub(e) {
        return y.create(ro(this, e))
    }
    mult(e) {
        return y.create(lo(this, e))
    }
    isBetween(e, a) {
        const s = y.create(this),
            n = this.add(e),
            r = a.x >= s.x && a.x <= n.x,
            c = a.y >= s.y && a.y <= n.y;
        return r && c
    }
    map(e) {
        return y.create(e(this.x), e(this.y))
    }
    log(e) {
        Tt(this, e)
    }
    clog(e, a) {
        e && Tt(this, a)
    }
    toTilePos() {
        return {
            x: this.x,
            y: this.y
        }
    }
    toTuple() {
        return [this.x, this.y]
    }
    static fromTuple([e, a]) {
        return y.create({
            x: e,
            y: a
        })
    }
    toCollisionString() {
        return mo(this)
    }
    static fromCollisionString(e) {
        return y.create(po(e))
    }
    isAdjacent(e) {
        const a = this.diff(e).map(Math.abs);
        return a.x <= 1 && a.y <= 1
    }
}
const go = l.STATIC_URL;
class fo {
    constructor() {
        this.nowPlaying = null, this.currentHint = null, this.lastHint = null, this.resetTimeout = null, this.cache = {}
    }
    _pauseMusic() {
        this.nowPlaying && this.nowPlaying.pause()
    }
    _playMusic(e, a = !1) {
        var n;
        let s = null;
        if (e != this.currentHint) {
            if (e == "current") {
                this.applyVolume(), (n = this.nowPlaying) == null || n.play();
                return
            } else e in this.cache ? s = this.cache[e] : (s = new Audio(`${go}audio/music/${e}.mp3`), s.loop = !0, this.cache[e] = s);
            this.nowPlaying && this.nowPlaying.pause(), this.nowPlaying = s, a && (this.nowPlaying.currentTime = 0), this.applyVolume(), this.nowPlaying.play()
        }
    }
    applyVolume() {
        this.nowPlaying && (this.nowPlaying.volume = f.musicVolume / 100)
    }
    play(e, a, s = !1) {
        if (f.music) {
            if (s)
                if (this.resetTimeout) {
                    window.clearTimeout(this.resetTimeout), this.resetTimeout = null;
                    return
                } else this.lastHint = this.currentHint;
            u ? u.playMusic(e, a ? "reset" : "") : m ? m.messageHandlers.jsinterface.postMessage({
                method: "playMusic",
                realm: e,
                reset: a
            }) : this._playMusic(e, a), this.currentHint = e
        }
    }
    delayResume() {
        this.resetTimeout && window.clearTimeout(this.resetTimeout), this.resetTimeout = window.setTimeout(() => {
            this.lastHint && (this.play(this.lastHint, !1), this.lastHint = null, this.resetTimeout = null)
        }, 4e3)
    }
    resume() {
        this.play("current", !1)
    }
    pause() {
        u ? u.pauseMusic() : m ? m.messageHandlers.jsinterface.postMessage({
            method: "pauseMusic"
        }) : this._pauseMusic()
    }
    toggle() {
        p.paused || (f.music ? this.play("current", !0) : this.pause())
    }
}
const Dl = new fo,
    L = {},
    ke = l.STATIC_URL,
    Rt = `${l.SERVER_URI}/static/`,
    Ll = {
        get(t, e) {
            if (t in L) {
                e(L[t].src, L[t].image);
                return
            }
            const a = new Image;
            let s = ke + t;
            a.onerror = () => {
                s = Rt + t, a.src = s
            }, a.onload = () => {
                L[t] = {
                    src: s,
                    image: a
                }, e(s, a)
            }, a.src = s
        },
        getCached(t) {
            return L[t] ? L[t].src : ke + t
        },
        resolve(t) {
            return new Promise(e => {
                if (t in L) return e(L[t].src);
                const a = new Image;
                let s = ke + t;
                a.onerror = () => {
                    s = Rt + t, a.src = s
                }, a.onload = () => (L[t] = {
                    src: s,
                    image: a
                }, e(s)), a.src = s
            })
        }
    },
    Cl = "608f8193-cbf4-4f2b-a936-50ececc12830",
    kl = "3305443d-6dcd-4aef-a752-3bff7bf4cbdc",
    Ul = "a197b22b-a792-46d7-9ab0-cdf65bb3f60c",
    Vl = "1d3e2ed5-e9ef-4585-85d7-2df94492b32c",
    xl = "f3f12d67-4bda-4173-98e2-f64bdd0bfc2d",
    Nl = "76db8e0a-3093-4d89-972a-6bbe3ae3e6c8",
    Ml = "d9f2f9c3-f354-4401-b5c7-064b9f5b93aa",
    jl = "140ffec1-0b91-49a0-8438-72d82be29a7c",
    Bl = "4746869b-954e-470a-8c65-e420127d1e20";
export {
    oo as $, l as A, zr as B, Il as C, me as D, ml as E, $t as F, Xr as G, Fr as H, Bt as I, qr as J, I as K, Gt as L, be as M, fe as N, qo as O, Ge as P, Da as Q, ge as R, Et as S, ol as T, Lr as U, La as V, F as W, Ds as X, is as Y, St as Z, Ol as _, G as a, jn as a$, pr as a0, Q as a1, A as a2, Mr as a3, br as a4, it as a5, u as a6, Y as a7, xa as a8, Oo as a9, nn as aA, Jo as aB, zn as aC, en as aD, ul as aE, j as aF, tn as aG, Na as aH, Ts as aI, sn as aJ, on as aK, Ci as aL, fs as aM, Dn as aN, Nr as aO, Ro as aP, Rn as aQ, Tn as aR, qe as aS, On as aT, ur as aU, Yt as aV, Ba as aW, Ga as aX, Nn as aY, Cr as aZ, Mn as a_, Va as aa, Xo as ab, Wr as ac, $o as ad, Ir as ae, Dl as af, yr as ag, Tr as ah, Bo as ai, xo as aj, Jr as ak, Er as al, Rr as am, J as an, ll as ao, vr as ap, m as aq, _l as ar, Sr as as, qn as at, Gn as au, En as av, jt as aw, vn as ax, Qn as ay, Un as az, Qa as b, Zs as b$, Ll as b0, Vn as b1, xn as b2, Cn as b3, Pn as b4, Ln as b5, kn as b6, he as b7, ri as b8, Ur as b9, Uo as bA, Io as bB, qt as bC, gi as bD, To as bE, bs as bF, jr as bG, Yo as bH, Yn as bI, Kn as bJ, Zn as bK, ii as bL, sl as bM, $n as bN, ls as bO, Re as bP, ho as bQ, _o as bR, Ua as bS, yo as bT, bo as bU, Vo as bV, Zo as bW, f as bX, tl as bY, fl as bZ, al as b_, Dr as ba, wo as bb, In as bc, Mo as bd, No as be, Do as bf, Oi as bg, Li as bh, eo as bi, Di as bj, zi as bk, Zr as bl, Ni as bm, Mi as bn, ji as bo, Bi as bp, Gi as bq, pi as br, Qr as bs, Vi as bt, Ui as bu, So as bv, mt as bw, hn as bx, Cl as by, li as bz, p as c, mi as c$, hl as c0, ao as c1, X as c2, es as c3, to as c4, wr as c5, Al as c6, an as c7, Or as c8, Bn as c9, mn as cA, _n as cB, Ri as cC, jl as cD, Nl as cE, xl as cF, Pi as cG, fi as cH, Wn as cI, Ul as cJ, vi as cK, Ti as cL, Je as cM, si as cN, ti as cO, ai as cP, _i as cQ, Ai as cR, ir as cS, or as cT, kl as cU, Vl as cV, hi as cW, Sn as cX, wn as cY, Jt as cZ, Bl as c_, xr as ca, il as cb, yi as cc, T as cd, ko as ce, Ei as cf, Hi as cg, wi as ch, rl as ci, Ml as cj, ei as ck, di as cl, Kr as cm, Zi as cn, ee as co, jo as cp, kr as cq, Po as cr, ci as cs, ui as ct, gn as cu, $r as cv, el as cw, ta as cx, yl as cy, ss as cz, Wi as d, Ke as d$, y as d0, bi as d1, cs as d2, Co as d3, ws as d4, gr as d5, dr as d6, xi as d7, ze as d8, He as d9, Ae as dA, ar as dB, Ls as dC, cl as dD, bn as dE, Ii as dF, fn as dG, ot as dH, Yr as dI, sr as dJ, yn as dK, vl as dL, Ks as dM, Fo as dN, Lo as dO, mr as dP, Qi as dQ, zo as dR, Qo as dS, nr as dT, Xi as dU, qi as dV, ds as dW, Yi as dX, Sl as dY, Ce as dZ, nl as d_, ki as da, dl as db, pl as dc, Eo as dd, pn as de, Ca as df, vo as dg, cn as dh, Pr as di, ka as dj, lt as dk, rn as dl, ln as dm, un as dn, dn as dp, Xn as dq, Jn as dr, An as ds, tr as dt, ye as du, oi as dv, U as dw, gl as dx, Hs as dy, er as dz, b as e, rr as e0, Si as e1, no as e2, Fi as e3, Ji as e4, ro as e5, Rl as e6, fr as e7, Ar as e8, El as e9, _r as ea, hr as eb, qa as ec, cr as ed, wl as ee, io as ef, $i as eg, Tl as eh, lr as ei, Ki as ej, Pl as ek, lo as el, Go as em, Ho as en, Vr as f, V as g, x as h, ni as i, Hn as j, Fn as k, xs as l, Wo as m, Ko as n, Oa as o, Ft as p, R as q, Te as r, bl as s, Xe as t, Wa as u, _ as v, h as w, Br as x, Gr as y, Hr as z
};
//# sourceMappingURL=itemids-Dv7CypPg.js.map