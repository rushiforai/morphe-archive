package app.hagiahaya.patches.aethric

import app.hagiahaya.patches.shared.Constants
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.util.logging.Logger

private object GigaAethricResources

/**
 * GigaAethric: a mod overlay
 * and gameplay modifications. Works by injecting JavaScript into the game's WebView assets.
 *
 * The game is a Vite-built Vue 3 app served from `assets/bundle.idx` (HTML entry point) with
 * ES module JS files. This patch:
 * 1. Injects `giga-globals.js` (mod state, helper functions) and `giga-quickhacks.js` (UI)
 *    as script tags in bundle.idx.
 * 2. Applies targeted text replacements to the game's JS modules for inline behavior hooks
 *    (speed hack, animation removal, flee override, battle tracking, etc.).
 */
@Suppress("unused")
val gigaAethricPatch = patch(
    name = "GigaAethric",
    description = "Adds Quick Hacks UI with teleport, automation, and gameplay mods.",
) {
    compatibleWith(Constants.COMPATIBILITY_AETHRIC)

    execute {
        val logger = Logger.getLogger("GigaAethric")

        // --- Step 1: Write the mod JS files to assets ---

        // Write giga-globals.js (mod state variables and helper functions)
        val globalsJs = resourceFile("assets/giga-globals.js", copy = false)
        globalsJs.parentFile.mkdirs()
        globalsJs.writeText(GIGA_GLOBALS_JS)
        logger.info("Wrote giga-globals.js (${GIGA_GLOBALS_JS.length} chars)")

        // Write giga-quickhacks.js (the Quick Hacks UI)
        val quickhacksResource = GigaAethricResources::class.java.getResourceAsStream("/aethric/giga-quickhacks.js")
        if (quickhacksResource != null) {
            val quickhacksJs = resourceFile("assets/giga-quickhacks.js", copy = false)
            quickhacksJs.writeBytes(quickhacksResource.readBytes())
            logger.info("Wrote giga-quickhacks.js from patch resources")
        } else {
            logger.warning("giga-quickhacks.js not found in patch resources, skipping Quick Hacks UI")
        }

        // --- Step 2: Inject the GIGA scripts into the game's bundle.idx ---
        // The patch targets the 4.0.12 APK, whose bundle.idx already points at the 4.0.12 chunk
        // names, so the globals and Quick Hacks scripts are injected before the first module.
        val bundleIdx = resourceFile("assets/bundle.idx")
        var html = bundleIdx.readText()
        val firstModuleScript = """<script type="module" crossorigin="" src="./common-"""
        if (html.contains(firstModuleScript)) {
            html = html.replace(
                firstModuleScript,
                """<script src="./giga-globals.js"></script>
	<script src="./giga-quickhacks.js" defer></script>
	<script type="module" crossorigin="" src="./common-"""
            )
            bundleIdx.writeText(html)
            logger.info("Injected GIGA script tags into bundle.idx")
        } else {
            error("Could not find module script insertion point in bundle.idx")
        }

        // --- Step 3: Replace the four GIGA-modded game chunks with the verified port ---
        // The APK ships minified Vite chunks; the repository ships the four pretty-printed chunks
        // carrying all 54 mapped modifications (//GIGA: markers) for the pinned 4.0.12 build. The
        // chunks the mod does not touch stay as the game shipped them in the APK. Re-verify the
        // hashes and contents against the APK before supporting a new game version.
        GIGA_BUNDLE_FILES.forEach { fileName ->
            val source = GigaAethricResources::class.java.getResourceAsStream("/aethric/bundles/$fileName")
                ?: error("Missing bundled GIGA asset: $fileName")
            source.use {
                val target = resourceFile("assets/$fileName", copy = false)
                target.writeBytes(it.readBytes())
            }
            logger.info("Replaced $fileName with the verified GIGA chunk")
        }

        logger.info("GigaAethric patch applied successfully")
    }
}

// --- Inline JS content ---

/**
 * The four GIGA-modded Vite chunks for the pinned game version, pretty-printed with //GIGA:
 * markers. Every chunk whose minified contents the mod rewrites is listed here; chunks the mod
 * does not touch stay as the game shipped them in the APK. Re-derive the names and contents when
 * moving to a new game version.
 */
private val GIGA_BUNDLE_FILES = listOf(
    "itemids-Dv7CypPg.js",
    "common-CYDrXlBW.js",
    "touch-manager-B3kKWPpQ.js",
    "avalon-XcJQ-eLl.js",
)

private const val GIGA_GLOBALS_JS = """
// GigaAethric globals - mod state variables and helper functions
// Loaded before the game's ES modules, so window.* is available to all.

window.removeInteraction = true;
window.removeAnimations = true;
window.removeTurul = true;
window.removeFishing = true;
window.removeRenderingRange = true;
window.alwaysAllowFlee = true;
window.citiesRangeAndSpeed = true;

window.isMobileDevice = false;
window.shouldPartyBattle = false;
window.partyBattleType = 0;

window.activateAutoBattle = false;
window.autoGather = false;
window.autoFisher = false;
window.autoQuest = false;
window.autoQuestAccept = false;
window.autoQuestTeleport = true;
window.autoQuestBuy = true;
window.autoQuestTour = true;
window.autoPotionRefill = false;
window.potionRefillHealth = "off";
window.potionRefillHealthLow = 10;
window.potionRefillHealthKeep = 20;
window.potionRefillMana = "off";
window.potionRefillManaLow = 10;
window.potionRefillManaKeep = 20;
window.autoBattle = false;
window.autoContinue = false;
window.autoRefresh = false;
window.autoExpPotion = false;
window.skipLosingMobs = true;
window.autoEquip = false;
window.autoJunk = false;
window.astralBranch = "off";
window.autoClaimRewards = false;
window.autoClassUpgrade = false;
window.autoBuildHome = false;
window.autoDevelopHome = false;
window.autoEventHouses = true;
window.autoDungeon = false;
window.recordBattles = true;
window.healBeforeFights = true;
window.preferLevelMatched = true;
window.teleportToMobs = true;
window.showWinChance = true;
window.trustWinChance = true;
window.battleCopyWhat = 'new';
window.battleCopyAs = 'gz';
window.battleCopySize = 18000;
window.winChanceKeep = 0.75;
window.skipArisenMobs = true;
window.raidRange = 40;
window.raidEvery = 0;
window.autoBattleWatchNames = [];
window.homeGoldReserve = 10000000;
window.autoWorldRaid = false;
window.autoGuildQuests = false;
window.preferBestMobs = false;
window.edgeFights = false;
window.autoUpgrade = false;
window.upgradeDailyBudget = 5000000;
window.upgradeCheckHours = 6;
window.upgradeKeepStones = 0;
window.upgradePerSlot = 1;
window.autoDismantle = true;
window.xpDeeperWaves = true;
window.battleLogServer = "";
window.autoRecover = false;
window.xpRegion = "off";
window.autoWalk = 0;
window.autoRaid = true;
window.walkFrequency = 0;
window.allowWalk = false;
window.autoAttack = false;
window.autoArena = false;
window.hideMobs = false;
window.runOutOfMana = true;
window.alwaysTeleport = false;
window.forceExitBattle = false;
window.battleAttack = true;
window.showImmuneMobs = false;
window.autoExit = true;
window.updateActive = false;
window.onlyAttack = false;
window.refreshLastWalk = false;
window.onlyQuest = 0;
window.onlyBosses = 0;
window.totalExperience = 0;
window.totalGold = 0;
window.totalOrns = 0;
window.ignoreBerserk = true;
window.inBattle = false;
window.allowNextTarget = true;
window.currentUser = null;
window.battleUser = null;
window.battleEnemy = null;
window.lastBattleResult = null;
window.startBattleHpPercent = 0;
window.attackThisBattle = 0;
window.uneffectiveBattleAttempts = 0;
window.currentZoom = 1.0;
window.startPosition = null;
window.partyBattleMob = null;
window.raidsList = null;
window.currentBotVersion = 2;
window.mouseTimer = null;
window.battleClicked = Date.now();
window.sessionStarted = Date.now();
window.lastWarning = Date.now();
window.lastWalk = Date.now();
window.lastBattle = Date.now();
window.battleInstanceTimestamp = Date.now();
window.lastAttackBattleInstance = window.battleInstanceTimestamp;
window.walkDelay = 10000;
window.attackOrder = ["Volley"];
window.spellToUse = ["summon chimera", "summon garm", "summon warg"];
window.availableSpells = null;
window.minBelow = 0;
window.maxAbove = 0;
window.battleToIgnore = [];
window.currentShopItems = [];
window.purchaseList = [];
window.codexMobList = ["Tower Guardian"];
window.blackMobList = [];
window.immuneMobs = [
    "Greater Demon", "Lost Pharaoh", "Lizarr Lord", "Ghost", "Gheist",
    "Spooky Ghost", "Ancient Mimic", "Orichalcum Golem", "Terrifying Ghost",
    "Knight Sirus", "Mighty Mimic", "Arisen Great Gazer"
];
window.mobsToIgnore = window.immuneMobs;
window.mouseUpEvent = document.createEvent("MouseEvents");
window.mouseUpEvent.initEvent("mouseup", true, true);
window.mouseDownEvent = document.createEvent("MouseEvents");
window.mouseDownEvent.initEvent("mousedown", true, true);
window.expBar = document.getElementById("expbar");

window.randomIntFromInterval = function(min, max) {
    return Math.floor(Math.random() * (max - min + 1) + min);
};

window.saveProfile = function() {
    localStorage.setItem('gigaConfig', JSON.stringify({
        alwaysTeleport: window.alwaysTeleport,
        removeInteraction: window.removeInteraction,
        removeAnimations: window.removeAnimations,
        removeTurul: window.removeTurul,
        removeFishing: window.removeFishing,
        removeRenderingRange: window.removeRenderingRange,
        citiesRangeAndSpeed: window.citiesRangeAndSpeed,
        autoExit: window.autoExit,
        runOutOfMana: window.runOutOfMana,
        battleAttack: window.battleAttack,
        maxAbove: window.maxAbove,
        minBelow: window.minBelow,
        showImmuneMobs: window.showImmuneMobs,
        ignoreBerserk: window.ignoreBerserk,
        onlyQuest: window.onlyQuest,
        onlyBosses: window.onlyBosses,
        autoBattleMinHpPercent: window.autoBattleMinHpPercent,
        autoBattleMinManaPercent: window.autoBattleMinManaPercent,
        inBattlePotions: window.inBattlePotions,
        autoBattleMaxDistance: window.autoBattleMaxDistance,
        autoBattleQuestOnly: window.autoBattleQuestOnly,
        autoBattleTargets: window.autoBattleTargets,
        autoEquip: window.autoEquip,
        autoJunk: window.autoJunk,
        astralBranch: window.astralBranch,
        autoClaimRewards: window.autoClaimRewards,
        autoClassUpgrade: window.autoClassUpgrade,
        autoBuildHome: window.autoBuildHome,
        autoDevelopHome: window.autoDevelopHome,
        autoEventHouses: window.autoEventHouses,
        autoDungeon: window.autoDungeon,
        recordBattles: window.recordBattles,
        healBeforeFights: window.healBeforeFights,
        preferLevelMatched: window.preferLevelMatched,
        teleportToMobs: window.teleportToMobs,
        showWinChance: window.showWinChance,
        trustWinChance: window.trustWinChance,
        battleCopyWhat: window.battleCopyWhat,
        battleCopyAs: window.battleCopyAs,
        battleCopySize: window.battleCopySize,
        winChanceKeep: window.winChanceKeep,
        skipArisenMobs: window.skipArisenMobs,
        raidRange: window.raidRange,
        raidEvery: window.raidEvery,
        autoBattleWatchNames: window.autoBattleWatchNames,
        homeGoldReserve: window.homeGoldReserve,
        autoWorldRaid: window.autoWorldRaid,
        autoGuildQuests: window.autoGuildQuests,
        preferBestMobs: window.preferBestMobs,
        edgeFights: window.edgeFights,
        autoUpgrade: window.autoUpgrade,
        upgradeDailyBudget: window.upgradeDailyBudget,
        upgradeCheckHours: window.upgradeCheckHours,
        upgradeKeepStones: window.upgradeKeepStones,
        upgradePerSlot: window.upgradePerSlot,
        autoDismantle: window.autoDismantle,
        xpDeeperWaves: window.xpDeeperWaves,
        battleLogServer: window.battleLogServer,
        autoRecover: window.autoRecover,
        xpRegion: window.xpRegion,
        autoFisher: window.autoFisher,
        autoQuest: window.autoQuest,
        autoQuestAccept: window.autoQuestAccept,
        autoQuestTeleport: window.autoQuestTeleport,
        autoQuestBuy: window.autoQuestBuy,
        autoQuestTour: window.autoQuestTour,
        autoPotionRefill: window.autoPotionRefill,
        potionRefillHealth: window.potionRefillHealth,
        potionRefillHealthLow: window.potionRefillHealthLow,
        potionRefillHealthKeep: window.potionRefillHealthKeep,
        potionRefillMana: window.potionRefillMana,
        potionRefillManaLow: window.potionRefillManaLow,
        potionRefillManaKeep: window.potionRefillManaKeep,
        alwaysAllowFlee: window.alwaysAllowFlee,
        activateAutoBattle: window.activateAutoBattle,
        autoContinue: window.autoContinue,
        autoRefresh: window.autoRefresh,
        autoExpPotion: window.autoExpPotion,
        skipLosingMobs: window.skipLosingMobs,
        autoGather: window.autoGather,
        autoArena: window.autoArena,
        autoWalk: window.autoWalk,
        walkFrequency: window.walkFrequency,
        walkDelay: window.walkDelay,
        partyBattleType: window.partyBattleType,
        shouldPartyBattle: window.shouldPartyBattle,
        hideMobs: window.hideMobs,
        currentZoom: window.currentZoom
    }));
};

window.loadProfile = function() {
    var config = localStorage.getItem('gigaConfig');
    if (config != null) {
        config = JSON.parse(config);
        window.alwaysTeleport = config.alwaysTeleport;
        window.removeInteraction = config.removeInteraction;
        window.removeAnimations = config.removeAnimations;
        window.removeTurul = config.removeTurul;
        window.removeFishing = config.removeFishing;
        window.removeRenderingRange = config.removeRenderingRange;
        window.citiesRangeAndSpeed = config.citiesRangeAndSpeed;
        window.autoExit = config.autoExit;
        window.runOutOfMana = config.runOutOfMana;
        if (config.battleAttack != null) window.battleAttack = config.battleAttack;
        window.maxAbove = config.maxAbove;
        window.minBelow = config.minBelow;
        window.showImmuneMobs = config.showImmuneMobs;
        window.ignoreBerserk = config.ignoreBerserk;
        window.onlyQuest = config.onlyQuest;
        window.onlyBosses = config.onlyBosses;
        if (config.autoBattleMinHpPercent != null) window.autoBattleMinHpPercent = config.autoBattleMinHpPercent;
        if (config.autoBattleMinManaPercent != null) window.autoBattleMinManaPercent = config.autoBattleMinManaPercent;
        if (config.inBattlePotions != null) window.inBattlePotions = config.inBattlePotions;
        if (config.autoBattleMaxDistance != null) window.autoBattleMaxDistance = config.autoBattleMaxDistance;
        if (config.autoBattleQuestOnly != null) window.autoBattleQuestOnly = config.autoBattleQuestOnly;
        if (Array.isArray(config.autoBattleTargets)) window.autoBattleTargets = config.autoBattleTargets;
        if (config.autoEquip != null) window.autoEquip = config.autoEquip;
        if (config.autoJunk != null) window.autoJunk = config.autoJunk;
        if (typeof config.astralBranch === "string") window.astralBranch = config.astralBranch;
        if (config.autoClaimRewards != null) window.autoClaimRewards = config.autoClaimRewards;
        if (config.autoClassUpgrade != null) window.autoClassUpgrade = config.autoClassUpgrade;
        if (config.autoBuildHome != null) window.autoBuildHome = config.autoBuildHome;
        if (config.autoDevelopHome != null) window.autoDevelopHome = config.autoDevelopHome;
        if (config.autoEventHouses != null) window.autoEventHouses = config.autoEventHouses;
        if (config.autoDungeon != null) window.autoDungeon = config.autoDungeon;
        if (config.recordBattles != null) window.recordBattles = config.recordBattles;
        if (config.healBeforeFights != null) window.healBeforeFights = config.healBeforeFights;
        ['preferLevelMatched', 'teleportToMobs', 'showWinChance', 'trustWinChance', 'winChanceKeep', 'battleCopyWhat', 'battleCopyAs', 'battleCopySize', 'skipArisenMobs', 'raidRange', 'raidEvery', 'edgeFights', 'battleLogServer', 'autoUpgrade', 'upgradeDailyBudget', 'upgradeCheckHours', 'upgradeKeepStones', 'upgradePerSlot', 'autoDismantle', 'xpDeeperWaves'].forEach(function (k) {
            if (config[k] != null) window[k] = config[k];
        });
        if (Array.isArray(config.autoBattleWatchNames)) window.autoBattleWatchNames = config.autoBattleWatchNames;
        if (config.homeGoldReserve != null) window.homeGoldReserve = config.homeGoldReserve;
        if (config.autoWorldRaid != null) window.autoWorldRaid = config.autoWorldRaid;
        if (config.autoGuildQuests != null) window.autoGuildQuests = config.autoGuildQuests;
        if (config.preferBestMobs != null) window.preferBestMobs = config.preferBestMobs;
        if (config.autoRecover != null) window.autoRecover = config.autoRecover;
        if (typeof config.xpRegion === "string") window.xpRegion = config.xpRegion;
        if (config.autoFisher != null) window.autoFisher = config.autoFisher;
        if (config.autoQuest != null) window.autoQuest = config.autoQuest;
        if (config.autoQuestAccept != null) window.autoQuestAccept = config.autoQuestAccept;
        if (config.autoQuestTeleport != null) window.autoQuestTeleport = config.autoQuestTeleport;
        if (config.autoQuestBuy != null) window.autoQuestBuy = config.autoQuestBuy;
        if (config.autoQuestTour != null) window.autoQuestTour = config.autoQuestTour;
        if (config.autoPotionRefill != null) window.autoPotionRefill = config.autoPotionRefill;
        if (config.potionRefillHealth != null) window.potionRefillHealth = config.potionRefillHealth;
        if (config.potionRefillHealthLow != null) window.potionRefillHealthLow = config.potionRefillHealthLow;
        if (config.potionRefillHealthKeep != null) window.potionRefillHealthKeep = config.potionRefillHealthKeep;
        if (config.potionRefillMana != null) window.potionRefillMana = config.potionRefillMana;
        if (config.potionRefillManaLow != null) window.potionRefillManaLow = config.potionRefillManaLow;
        if (config.potionRefillManaKeep != null) window.potionRefillManaKeep = config.potionRefillManaKeep;
        window.alwaysAllowFlee = config.alwaysAllowFlee;
        // Loops and display settings (older profiles lack them: the defaults stay).
        if (config.activateAutoBattle != null) { window.activateAutoBattle = config.activateAutoBattle; window.autoBattle = config.activateAutoBattle; }
        ['autoContinue', 'autoRefresh', 'autoExpPotion', 'skipLosingMobs', 'autoGather', 'autoArena', 'autoWalk', 'walkFrequency', 'walkDelay',
            'partyBattleType', 'shouldPartyBattle', 'hideMobs', 'currentZoom'].forEach(function (k) {
            if (config[k] != null) window[k] = config[k];
        });
    }
};

window.purchaseCart = function() {
    var curPurchase = window.purchaseList.pop(0);
    if (curPurchase === undefined || curPurchase === null) return;
    if (curPurchase.buyItent != null) curPurchase.buyItent();
    else if (curPurchase.buyAll != null) curPurchase.buyAll();
    setTimeout(function(){ document.getElementsByClassName("buttons-flex")[0].children[1].click() }, 250);
    setTimeout(window.purchaseCart, window.randomIntFromInterval(1200, 2100));
};

window.loadProfile();
console.log("[GigaAethric] Globals loaded, profile restored");
"""