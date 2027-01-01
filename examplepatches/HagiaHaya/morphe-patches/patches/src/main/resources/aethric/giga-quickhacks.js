/*!
 * GigaAethric - Quick Hacks UI (standalone, Vue-free)
 * -----------------------------------------------------------------------
 * Pure DOM + CSS with zero framework dependency. Loaded before the game's
 * ES modules; opens from the floating side button or window.openGigaQuickHacks().
 * -----------------------------------------------------------------------
 */
(function () {
    'use strict';

    if (window.__gigaQuickHacksLoaded) return;
    window.__gigaQuickHacksLoaded = true;

    function ensureGlobal(name, def) {
        if (typeof window[name] === 'undefined') window[name] = def;
    }

    // Hacks
    ensureGlobal('alwaysTeleport', false);
    ensureGlobal('removeInteraction', true);
    ensureGlobal('removeAnimations', true);
    ensureGlobal('removeTurul', true);
    ensureGlobal('removeFishing', true);
    ensureGlobal('removeRenderingRange', true);
    ensureGlobal('citiesRangeAndSpeed', true);
    ensureGlobal('alwaysAllowFlee', true);

    // Automation and automation configuration
    ensureGlobal('autoGather', false);
    ensureGlobal('autoFisher', false);
    ensureGlobal('autoQuest', false);
    ensureGlobal('autoQuestAccept', false);
    ensureGlobal('autoQuestTeleport', true);
    ensureGlobal('autoQuestBuy', true);
    ensureGlobal('autoQuestTour', true);
    ensureGlobal('autoPotionRefill', false);
    ensureGlobal('potionRefillHealth', 'off');
    ensureGlobal('potionRefillHealthLow', 10);
    ensureGlobal('potionRefillHealthKeep', 20);
    ensureGlobal('potionRefillMana', 'off');
    ensureGlobal('potionRefillManaLow', 10);
    ensureGlobal('potionRefillManaKeep', 20);
    ensureGlobal('autoArena', false);
    ensureGlobal('autoContinue', false);
    ensureGlobal('autoRefresh', false);
    ensureGlobal('autoWalk', 0);
    ensureGlobal('walkFrequency', 0);
    ensureGlobal('walkDelay', 10000);
    ensureGlobal('allowWalk', false);
    ensureGlobal('activateAutoBattle', false);
    ensureGlobal('autoBattle', false);
    ensureGlobal('battleAttack', true);
    ensureGlobal('inBattle', false);
    ensureGlobal('autoExit', true);
    ensureGlobal('runOutOfMana', true);
    ensureGlobal('forceExitBattle', false);
    ensureGlobal('shouldPartyBattle', false);
    ensureGlobal('partyBattleType', 0);
    ensureGlobal('partyBattleMob', null);
    ensureGlobal('autoBattleMinHpPercent', 20);
    ensureGlobal('autoBattleMinManaPercent', 0);
    ensureGlobal('inBattlePotions', false);
    ensureGlobal('autoExpPotion', false);
    ensureGlobal('skipLosingMobs', true);
    ensureGlobal('autoDevelopHome', false);
    ensureGlobal('autoEventHouses', true);
    ensureGlobal('autoDungeon', false);
    ensureGlobal('recordBattles', true);
    ensureGlobal('healBeforeFights', true);
    ensureGlobal('preferLevelMatched', true);
    ensureGlobal('teleportToMobs', true);
    ensureGlobal('showWinChance', true);
    ensureGlobal('trustWinChance', true);
    ensureGlobal('battleCopyWhat', 'new');
    ensureGlobal('battleCopyAs', 'gz');
    ensureGlobal('battleCopySize', 18000);
    ensureGlobal('winChanceKeep', 0.75);
    ensureGlobal('skipArisenMobs', true);
    ensureGlobal('raidRange', 40);
    ensureGlobal('raidEvery', 0);
    ensureGlobal('autoBattleWatchNames', []);
    ensureGlobal('homeGoldReserve', 10000000);
    ensureGlobal('autoBattleMaxDistance', 0);
    ensureGlobal('autoBattleQuestOnly', false);
    ensureGlobal('autoBattleTargets', []);
    ensureGlobal('autoEquip', false);
    ensureGlobal('autoJunk', false);
    ensureGlobal('astralBranch', 'off');
    ensureGlobal('autoClaimRewards', false);
    ensureGlobal('autoClassUpgrade', false);
    ensureGlobal('autoBuildHome', false);
    ensureGlobal('autoWorldRaid', false);
    ensureGlobal('autoGuildQuests', false);
    ensureGlobal('preferBestMobs', false);
    ensureGlobal('edgeFights', false);
    ensureGlobal('autoUpgrade', false);
    ensureGlobal('upgradeDailyBudget', 5000000);
    ensureGlobal('upgradeCheckHours', 6);
    ensureGlobal('upgradeKeepStones', 0);
    ensureGlobal('upgradePerSlot', 1);
    ensureGlobal('autoDismantle', true);
    ensureGlobal('xpDeeperWaves', true);
    ensureGlobal('battleLogServer', '');
    ensureGlobal('autoRecover', false);
    ensureGlobal('xpRegion', 'off');
    ensureGlobal('lastWalk', Date.now());
    ensureGlobal('refreshLastWalk', false);
    ensureGlobal('battleToIgnore', []);

    // Filters and misc
    ensureGlobal('hideMobs', false);
    ensureGlobal('showImmuneMobs', false);
    ensureGlobal('ignoreBerserk', true);
    ensureGlobal('onlyQuest', 0);
    ensureGlobal('onlyBosses', 0);
    ensureGlobal('minBelow', 0);
    ensureGlobal('maxAbove', 0);
    ensureGlobal('immuneMobs', [
        'Greater Demon', 'Lost Pharaoh', 'Lizarr Lord', 'Ghost', 'Gheist',
        'Spooky Ghost', 'Ancient Mimic', 'Orichalcum Golem', 'Terrifying Ghost',
        'Knight Sirus', 'Mighty Mimic', 'Arisen Great Gazer'
    ]);
    ensureGlobal('mobsToIgnore', window.immuneMobs);
    ensureGlobal('codexMobList', ['Tower Guardian']);
    ensureGlobal('blackMobList', []);
    ensureGlobal('currentUser', null);
    ensureGlobal('totalExperience', 0);
    ensureGlobal('totalGold', 0);
    ensureGlobal('totalOrns', 0);
    ensureGlobal('sessionStarted', Date.now());
    ensureGlobal('currentZoom', 1.0);
    ensureGlobal('startPosition', null);
    ensureGlobal('attackOrder', ['Volley']);
    ensureGlobal('spellToUse', ['summon chimera', 'summon garm', 'summon warg']);
    ensureGlobal('availableSpells', null);

    // Menu state
    ensureGlobal('gigaQuickhacksOpen', false);

    if (typeof window.saveProfile !== 'function') {
        window.saveProfile = function () {};
    }

    function randomIntFromInterval(min, max) {
        return Math.floor(Math.random() * (max - min + 1) + min);
    }

    /* ======================================================================
     * 1b. Auto Quests objective parsing
     * ==================================================================== */
    function parseStoryObjectives(metaHints) {
        var out = [];
        if (!Array.isArray(metaHints)) return out;
        for (var i = 0; i < metaHints.length; i++) {
            var hint = metaHints[i];
            if (!hint) continue;
            if (hint.req_key === 'monsters') {
                var meta = hint.req_meta_hint;
                var amount = meta && meta.amount;
                if (!amount || !(Number(amount.num_acquired) < Number(amount.num_required)) || !amount.thing) continue;
                var locations = [];
                var regions = Array.isArray(meta.monster_regions) ? meta.monster_regions : [];
                for (var j = 0; j < regions.length; j++) {
                    var entry = regions[j];
                    if (!entry) continue;
                    var pair = entry[1];
                    if (Array.isArray(pair) && typeof pair[0] === 'number' && typeof pair[1] === 'number') {
                        var spot = { x: pair[0], y: pair[1] };
                        if (typeof entry[0] === 'string') spot.region = entry[0];
                        locations.push(spot);
                    } else if (typeof entry[0] === 'string') {
                        locations.push({ region: entry[0] });
                    }
                }
                out.push({
                    kind: 'kill', source: 'story', key: 'story:kill:' + amount.thing,
                    typeId: amount.thing, remaining: Number(amount.num_required) - Number(amount.num_acquired),
                    locations: locations, label: hint.hint_text || amount.monster_name || amount.thing
                });
            } else if (hint.req_key === 'dungeon') {
                out.push({ kind: 'dungeon', source: 'story', key: 'story:dungeon:' + (hint.quest_id || ''), label: hint.hint_text || 'Enter a dungeon' });
            } else if (hint.req_key === 'meet_npc') {
                var town = hint.town_hint && hint.town_hint.town_id;
                var giver = hint.questgiver_hint && hint.questgiver_hint.questgiver_uuid;
                if (!town || !giver) continue;
                out.push({ kind: 'talk', source: 'story', key: 'story:talk:' + giver, town: town, giver: giver, label: hint.hint_text || giver });
            }
        }
        return out;
    }

    function trackerQuestList(trackerSync) {
        var list = [];
        var groups = trackerSync && trackerSync.result && trackerSync.result.quests;
        if (!Array.isArray(groups)) return list;
        for (var i = 0; i < groups.length; i++) {
            var items = groups[i] && Array.isArray(groups[i].quests) ? groups[i].quests : [];
            for (var j = 0; j < items.length; j++) {
                if (items[j] && items[j].type === 'quest' && items[j].quest) list.push(items[j].quest);
            }
        }
        return list;
    }

    function parseTrackedQuests(trackerSync, trackedQuest) {
        var quests = trackerQuestList(trackerSync);
        if (trackedQuest && trackedQuest.uuid) {
            var exists = false;
            for (var e = 0; e < quests.length; e++) if (quests[e].uuid === trackedQuest.uuid) exists = true;
            if (!exists) quests.push(trackedQuest);
        }
        var out = [];
        for (var q = 0; q < quests.length; q++) {
            var quest = quests[q] || {};
            var rawTasks = Array.isArray(quest.tasks) ? quest.tasks : [];
            var tasks = [];
            var allComplete = rawTasks.length > 0;
            for (var t = 0; t < rawTasks.length; t++) {
                var task = rawTasks[t] || {};
                var progress = Array.isArray(task.progress) ? task.progress : [0, 1];
                var done = Number(progress[0]) || 0;
                var total = Number(progress[1]) || 0;
                tasks.push({ key: task.key, subjectId: task.subject_id || null, done: done, total: total, label: task.label });
                if (done < total) allComplete = false;
            }
            out.push({
                uuid: quest.uuid, typeId: quest.type_id != null ? quest.type_id : null, name: quest.name,
                canComplete: quest.can_complete === true, tasks: tasks, allComplete: allComplete
            });
        }
        return out;
    }

    function questMonitorRegions(mapData) {
        var out = [];
        var targets = mapData && mapData.result && mapData.result.quest_targets;
        if (!Array.isArray(targets)) return out;
        for (var i = 0; i < targets.length; i++) {
            var regions = targets[i] && targets[i].regions;
            if (!Array.isArray(regions)) continue;
            for (var j = 0; j < regions.length; j++) {
                if (typeof regions[j] === 'string' && out.indexOf(regions[j]) === -1) out.push(regions[j]);
            }
        }
        return out;
    }

    function parseTrackedObjectives(quests, mapData) {
        var out = [];
        var regionLocations = [];
        var regions = questMonitorRegions(mapData);
        for (var r = 0; r < regions.length; r++) regionLocations.push({ region: regions[r] });
        var list = Array.isArray(quests) ? quests : [];
        for (var c = 0; c < list.length; c++) {
            var cq = list[c];
            if (cq && cq.allComplete && cq.canComplete) {
                out.push({ kind: 'complete', source: 'tracked', key: 'complete:' + cq.uuid, questUuid: cq.uuid, typeId: cq.typeId, label: cq.name });
            }
        }
        for (var q = 0; q < list.length; q++) {
            var quest = list[q];
            if (!quest || quest.allComplete) continue;
            var tasks = Array.isArray(quest.tasks) ? quest.tasks : [];
            for (var t = 0; t < tasks.length; t++) {
                var task = tasks[t];
                if (!task || !(task.done < task.total)) continue;
                if (task.key === 'monsters' && task.subjectId) {
                    out.push({ kind: 'kill', source: 'tracked', key: 'tracked:kill:' + quest.uuid + ':' + task.subjectId + ':' + t,
                        typeId: task.subjectId, remaining: task.total - task.done, locations: regionLocations.slice(), label: quest.name });
                } else if (task.key === 'monsterslayer') {
                    out.push({ kind: 'kill', source: 'tracked', key: 'tracked:kill:' + quest.uuid + ':*:' + t,
                        typeId: null, remaining: task.total - task.done, locations: regionLocations.slice(), label: quest.name });
                } else if (task.key === 'gauntlet') {
                    // "Complete dungeons": Battle Dungeons runs the easiest one (see dungeonTasksOpen).
                    out.push({ kind: 'dungeon', source: 'tracked', key: 'tracked:dungeon:' + quest.uuid + ':' + t, label: quest.name });
                }
            }
        }
        return out;
    }

    function parseAcceptObjectives(questgivers, skip) {
        var out = [];
        if (!questgivers) return out;
        var keys = Object.keys(questgivers);
        for (var i = 0; i < keys.length; i++) {
            var g = questgivers[keys[i]];
            if (!g || !g.has_new_quests || !g.questgiver_ref_id) continue;
            var key = 'accept:' + g.uuid;
            if (skip && skip(key)) continue;
            out.push({ kind: 'talk', source: 'accept', key: key, town: g.questgiver_ref_id, giver: g.uuid, label: g.name || g.uuid });
        }
        return out;
    }

    // "Zdobądź przedmiot: Zielony Kryształ" -> "Zielony Kryształ" (the task label ends with the item name).
    function itemTaskName(label) {
        var text = String(label == null ? '' : label);
        var at = text.lastIndexOf(': ');
        return (at >= 0 ? text.slice(at + 2) : text).trim();
    }

    function normItemName(name) {
        return String(name == null ? '' : name).trim().toLowerCase();
    }

    function spriteFile(path) {
        var m = /([^\/?#]+)(?:[?#].*)?$/.exec(String(path || ''));
        return m ? m[1].toLowerCase() : '';
    }

    // Does a shop entry or a codex drop {id, uuid, name, icon|sprite} stand for the quest item?
    function itemMatches(entry, item) {
        if (!entry || !item) return false;
        if (item.itemId != null && (entry.id === item.itemId || entry.uuid === item.itemId)) return true;
        if (item.name && normItemName(entry.name) === normItemName(item.name)) return true;
        var sprite = spriteFile(item.sprite);
        return !!sprite && spriteFile(entry.icon || entry.sprite) === sprite;
    }

    // Items still to collect: story hints (cls_key items) and tracked quest tasks with key "items".
    function parseItemObjectives(metaHints, trackedQuests) {
        var out = [];
        var hints = Array.isArray(metaHints) ? metaHints : [];
        for (var i = 0; i < hints.length; i++) {
            var hint = hints[i];
            var meta = hint && hint.req_meta_hint;
            var amount = meta && meta.amount;
            if (!meta || meta.cls_key !== 'items' || !amount) continue;
            var left = Number(amount.num_required) - Number(amount.num_acquired);
            if (!(left > 0)) continue;
            var name = meta.item_name || amount.item_name || amount.name || itemTaskName(hint.hint_text);
            out.push({ kind: 'item', source: 'story', key: 'story:item:' + (amount.thing || name), itemId: amount.thing || null,
                name: name, sprite: meta.item_sprite || null, remaining: left,
                town: (hint.town_hint && hint.town_hint.town_id) || null, label: hint.hint_text || name });
        }
        var quests = Array.isArray(trackedQuests) ? trackedQuests : [];
        for (var q = 0; q < quests.length; q++) {
            var quest = quests[q];
            if (!quest || quest.allComplete) continue;
            var tasks = Array.isArray(quest.tasks) ? quest.tasks : [];
            for (var t = 0; t < tasks.length; t++) {
                var task = tasks[t];
                if (!task || task.key !== 'items' || !(task.done < task.total)) continue;
                out.push({ kind: 'item', source: 'tracked', key: 'tracked:item:' + quest.uuid + ':' + task.subjectId + ':' + t,
                    itemId: task.subjectId || null, name: itemTaskName(task.label), sprite: null,
                    remaining: task.total - task.done, town: null, label: task.label || quest.name });
            }
        }
        return out;
    }

    function chooseQuestObjective(data) {
        data = data || {};
        var skipped = function (objective) {
            if (!objective) return true;
            if (data.skipTried && data.skipTried.has(objective.key)) return true;
            return objective.kind === 'complete' && data.completeTried && data.completeTried.has(objective.key);
        };
        var story = parseStoryObjectives(data.metaHints);
        for (var s = 0; s < story.length; s++) if (!skipped(story[s])) return story[s];
        var tracked = parseTrackedObjectives(data.trackedQuests || [], data.mapData);
        for (var t = 0; t < tracked.length; t++) {
            // With Auto Battle on, tracked (guild, shop) kills are left to it: it prefers quest
            // monsters in reach and Guild Quests hunts them hourly, while a region search for rare
            // monsters left the hero patrolling without a fight (0 XP for minutes, seen live).
            if (data.trackedKillsByBattle && tracked[t].kind === 'kill') continue;
            if (!skipped(tracked[t])) return tracked[t];
        }
        var items = parseItemObjectives(data.metaHints, data.trackedQuests || []);
        for (var it = 0; it < items.length; it++) if (!skipped(items[it])) return items[it];
        if (data.autoQuestAccept) {
            var accept = parseAcceptObjectives(data.questgivers, function (key) {
                return (data.acceptTried && data.acceptTried(key)) || (data.skipTried && data.skipTried.has(key));
            });
            if (accept.length) return accept[0];
        }
        return null;
    }

    function chooseQuestMob(mobs, typeId, origin) {
        if (!Array.isArray(mobs) || !mobs.length) return null;
        var candidates = [];
        for (var i = 0; i < mobs.length; i++) {
            var m = mobs[i];
            if (!m || !m.id || typeof m.x !== 'number' || typeof m.y !== 'number') continue;
            if (typeId !== null && typeId !== undefined && m.type_id !== typeId) continue;
            candidates.push(m);
        }
        if (!candidates.length) return null;
        var preferred = [];
        for (var p = 0; p < candidates.length; p++) {
            if (candidates[p].needsQuest || candidates[p].is_quest) preferred.push(candidates[p]);
        }
        var pool = preferred.length ? preferred : candidates;
        var best = pool[0], bestDist = Infinity;
        if (origin && typeof origin.x === 'number' && typeof origin.y === 'number') {
            for (var k = 0; k < pool.length; k++) {
                var d = Math.sqrt((pool[k].x - origin.x) * (pool[k].x - origin.x) + (pool[k].y - origin.y) * (pool[k].y - origin.y));
                if (d < bestDist) { bestDist = d; best = pool[k]; }
            }
        }
        return best;
    }

    // Mob types any open kill objective still needs (story hints and tracked quests).
    function questNeededTypes(data) {
        var out = {};
        var lists = [parseStoryObjectives(data && data.metaHints),
            parseTrackedObjectives((data && data.trackedQuests) || [], data && data.mapData)];
        for (var l = 0; l < lists.length; l++) {
            for (var i = 0; i < lists[l].length; i++) {
                var o = lists[l][i];
                if (o && o.kind === 'kill' && o.typeId) out[o.typeId] = true;
            }
        }
        return out;
    }

    // Nearest mob that some quest still needs: the game marks it, or its type is an open objective.
    function nearestNeededMob(mobs, neededTypes, origin) {
        if (!Array.isArray(mobs)) return null;
        var pool = [];
        for (var i = 0; i < mobs.length; i++) {
            var m = mobs[i];
            if (m && (m.needsQuest || (neededTypes && m.type_id && neededTypes[m.type_id]))) pool.push(m);
        }
        return pool.length ? chooseQuestMob(pool.map(function (m) {
            return { id: m.id, x: m.x, y: m.y, type_id: m.type_id };
        }), null, origin) : null;
    }

    function npcQuestsToAccept(quests, heroTier) {
        var out = [];
        if (!Array.isArray(quests)) return out;
        for (var i = 0; i < quests.length; i++) {
            var q = quests[i];
            if (!q || !q.uuid || !q.can_take || q.completed || q.accepted) continue;
            if (q.tier != null && !(heroTier >= q.tier)) continue;
            out.push(q);
        }
        return out;
    }

    // What to do with an NPC's quest list: accept what can be taken, turn in accepted quests
    // whose tasks are all done (the NPC card shows Complete for them).
    function npcQuestActions(quests, heroTier) {
        var out = [];
        if (!Array.isArray(quests)) return out;
        var accept = npcQuestsToAccept(quests, heroTier);
        for (var i = 0; i < quests.length; i++) {
            var q = quests[i];
            if (!q || !q.uuid || q.completed) continue;
            if (accept.indexOf(q) !== -1) { out.push({ action: 'accept', quest: q }); continue; }
            if (!q.accepted) continue;
            var tasks = Array.isArray(q.tasks) ? q.tasks : [];
            var done = tasks.length > 0;
            for (var t = 0; t < tasks.length; t++) {
                var p = tasks[t] && tasks[t].progress;
                if (!Array.isArray(p) || !(Number(p[0]) >= Number(p[1]))) done = false;
            }
            if (done) out.push({ action: 'complete', quest: q });
        }
        return out;
    }

    var CITIES = [
        { name: 'Origin Town', x: 184, y: 249, img: 'img/npcs/townfolk/loton/girl2.png' },
        { name: 'Loton', x: 194, y: 260, img: 'img/npcs/townfolk/loton/mayor1.png' },
        { name: 'Svarga', x: 254, y: 259, img: 'img/npcs/townfolk/svarga/svargan1.png' },
        { name: 'Vinland', x: 201, y: 142, img: 'img/npcs/townfolk/loton/man1.png' },
        { name: 'Lythryn', x: 254, y: 142, img: 'img/npcs/townfolk/lythryn/elf1.png' },
        { name: 'Athantia', x: 359, y: 161, img: 'img/npcs/townfolk/athantia/athantian1.png' },
        { name: 'Avalon', x: 505, y: 400, img: 'img/npcs/townfolk/avalon/avalon1.png' },
        { name: 'Suddun', x: 314, y: 465, img: 'img/npcs/townfolk/suddun/suddun1.png' },
        { name: 'Jotunheim', x: 178, y: 82, img: 'img/npcs/townfolk/jotunheim/jotunheim1.png' },
        { name: 'Nothren', x: 246, y: 289, img: 'img/npcs/townfolk/nothren/nothren1.png' },
        { name: 'Myrkheim', x: 34, y: 319, img: 'img/npcs/dwarf.png' },
        { name: 'Lyonesse', x: 72, y: 101, img: 'img/npcs/townfolk/lyonesse/lyonesse1.png' },
        { name: 'Balor', x: 28, y: 415, img: 'img/npcs/townfolk/balor/memory1.png' },
        { name: 'T10 Area', x: 142, y: 185, img: 'img/bosses/odin.png' },
        { name: 'Olympia', x: 535, y: 27, img: 'img/bosses/zeus.png' },
        { name: 'Fishing Hut', x: 280, y: 268, img: 'img/packs/community/fish_f.png' },
        { name: 'Tower of Oceanus', x: 496, y: 513, img: 'img/bosses/titan_oceanus.png' },
        { name: 'Tower of Eos', x: 117, y: 17, img: 'img/bosses/titan_eos.png' },
        { name: 'Tower of Prometheus', x: 21, y: 538, img: 'img/bosses/titan_prometheus.png' },
        { name: 'Tower of Selene', x: 382, y: 357, img: 'img/bosses/titan_selene.png' },
        { name: 'Tower of Themis', x: 18, y: 118, img: 'img/bosses/titan_themis.png' }
    ];

    var HACKS = [
        { key: 'alwaysTeleport', label: 'Teleport Hack', desc: 'Instantly move to any tapped tile instead of walking' },
        { key: 'removeInteraction', label: 'Interaction Range', desc: 'Interact with anything regardless of distance' },
        { key: 'removeAnimations', label: 'Battle Animations', desc: 'Skip battle animations' },
        { key: 'removeTurul', label: 'Bird Collision', desc: 'Disable collision in the Turul mini-game' },
        { key: 'removeFishing', label: 'Fishing Hack', desc: 'Catch fish without using the rod' },
        { key: 'removeRenderingRange', label: 'Render Distance', desc: 'Render every mob in the area, regardless of distance' },
        { key: 'citiesRangeAndSpeed', label: 'Cities Speedhack', desc: 'Faster movement and larger range in cities and towers' },
        { key: 'alwaysAllowFlee', label: 'Always Flee', desc: 'Allow the Flee option in every battle' }
    ];

    /* ======================================================================
     * 1. Toasts and Vue helpers
     * ==================================================================== */
    var toastTimer = null;

    function notify(message) {
        injectStyles();
        var el = document.getElementById('giga-qh-toast');
        if (!el) {
            el = document.createElement('div');
            el.id = 'giga-qh-toast';
            el.className = 'giga-qh-toast';
            document.body.appendChild(el);
        }
        el.textContent = message;
        el.classList.add('show');
        if (toastTimer) clearTimeout(toastTimer);
        toastTimer = setTimeout(function () { el.classList.remove('show'); }, 2000);
    }

    function findGameScene() {
        var gs = window.gigaScene;
        if (gs && typeof gs.mapClicked === 'function' &&
            (typeof gs.forceLocation === 'function' || typeof gs.setDestination === 'function')) {
            return gs;
        }
        var app = document.getElementById('app');
        if (!app) return null;
        var seen = typeof Set !== 'undefined' ? new Set() : null;
        var nodes = app.querySelectorAll('*');
        for (var i = 0; i < nodes.length; i++) {
            var comp = nodes[i].__vueParentComponent;
            while (comp) {
                var proxy = comp.proxy || comp.ctx || comp;
                if (proxy && !(seen && seen.has(proxy))) {
                    if (seen) seen.add(proxy);
                    if (typeof proxy.mapClicked === 'function' &&
                        (typeof proxy.forceLocation === 'function' || typeof proxy.setDestination === 'function')) {
                        return proxy;
                    }
                }
                comp = comp.parent;
            }
        }
        return null;
    }

    var componentCache = {};

    function findVueComponentWithMethod(methodName) {
        var cached = componentCache[methodName];
        if (cached && typeof cached[methodName] === 'function') return cached;
        var exposed = [window.gigaPlayer, window.gigaScene];
        for (var k = 0; k < exposed.length; k++) {
            if (exposed[k] && typeof exposed[k][methodName] === 'function') {
                return exposed[k];
            }
        }
        var app = document.getElementById('app');
        if (!app) return null;
        var nodes = app.querySelectorAll('*');
        for (var i = 0; i < nodes.length; i++) {
            var comp = nodes[i].__vueParentComponent;
            while (comp) {
                var proxy = comp.proxy || comp.ctx || comp;
                if (proxy && typeof proxy[methodName] === 'function') {
                    componentCache[methodName] = proxy;
                    return proxy;
                }
                comp = comp.parent;
            }
        }
        return null;
    }

    function teleportTo(x, y) {
        var scene = findGameScene();
        if (!scene) {
            notify('Open the world map first.');
            return false;
        }
        var location = { x: x, y: y };
        try {
            if (typeof scene.forceLocation === 'function') {
                scene.forceLocation(location);
            } else if (typeof scene.setDestination === 'function') {
                scene.setDestination(location, true);
            }
            if (typeof scene.populate === 'function') scene.populate();
            if (typeof scene.findPlace === 'function') scene.findPlace();
            return true;
        } catch (e) {
            console.warn('[GigaQuickHacks] Teleport failed:', e);
            notify('Teleport failed.');
            return false;
        }
    }

    /* ======================================================================
     * 2. Automation helpers
     * ==================================================================== */
    function getAttackButton() {
        return document.querySelector('.orna-arena-command-menu-attack');
    }

    // First button of the row that holds Attack: the default spell when the hero has one
    // ("Slot 1"), otherwise Attack itself.
    function getSlotOneButton() {
        var atk = getAttackButton();
        if (!atk || !atk.parentElement) return null;
        return atk.parentElement.querySelector('.button') || atk;
    }

    // Disabled game buttons (spells without mana) keep their click handler, so a click on
    // one only shows "Not enough mana" and never ends the turn.
    function isDisabledButton(el) {
        return !el || (el.classList && (el.classList.contains('button-disabled') ||
            el.classList.contains('orna-ui-unavailable')));
    }

    // The command menu is greyed out while a turn is in flight, during the enemy turn
    // and after the battle is over.
    function isBattleBusy() {
        var menu = document.querySelector('.orna-arena-command-menu');
        return !menu || menu.classList.contains('orna-arena-command-menu-loading');
    }

    // Usable weapon ability (e.g. "Volley") or quick-action spell matching one of the texts.
    function findBattleAction(texts) {
        if (!texts || !texts.length) return null;
        var nodes = document.querySelectorAll('.orna-arena-command-menu-quick-actions .button, .orna-arena-command-menu-defend');
        for (var i = 0; i < nodes.length; i++) {
            var el = nodes[i];
            if (!isUsableElement(el) || isDisabledButton(el)) continue;
            var content = (el.textContent || '').trim().toLowerCase();
            for (var j = 0; j < texts.length; j++) {
                if (content.indexOf(String(texts[j]).toLowerCase()) !== -1) return el;
            }
        }
        return null;
    }

    function getRightBar() {
        return document.getElementById('giga-right-bar') || document.getElementById('mega-right-bar');
    }

    function isUsableElement(el) {
        if (!el || el.disabled) return false;
        if (el.closest && el.closest('#giga-quickhacks-overlay, #giga-fab')) return false;
        if (!el.getClientRects || el.getClientRects().length === 0) return false;
        return true;
    }

    // within / outside: optional selectors the button must (not) sit in.
    function findClickableByText(text, within, outside) {
        var candidates = document.querySelectorAll('a, button, .button, [class*="button"]');
        text = text.toLowerCase();
        for (var i = 0; i < candidates.length; i++) {
            var el = candidates[i];
            if (!isUsableElement(el)) continue;
            if (within && !(el.closest && el.closest(within))) continue;
            if (outside && el.closest && el.closest(outside)) continue;
            // A wrapper such as the game cards' .orna-card-buttons matches [class*="button"] and
            // carries its button's text; clicking it does nothing, so take the button inside.
            if (el.querySelector && el.querySelector('a, button, .button')) continue;
            var content = (el.textContent || '').trim().toLowerCase();
            if (content === text || content.indexOf(text) !== -1) return el;
        }
        return null;
    }

    function liveHero() {
        // The map's own hero object is updated after every fight; currentUser is the session copy.
        var api = window.gigaSceneApi;
        return (api && typeof api.hero === 'function' && api.hero()) || window.currentUser;
    }

    function belowMinimum(u, hp, mana) {
        return u && (u.current_hp * 100 < u.hp * hp || u.current_mana * 100 < u.mana * mana);
    }

    // From the Battle Log (317 fights, hero level ~153): monsters 0-30 levels below or up to 29
    // above paid 8-11M XP per minute of fighting, ones 60+ below at most 3.4M (under 1M at 100+
    // below), and none 40+ above was beaten; Arisen ones never (0 of 9).
    var LEVEL_LOW_GAP = -60;
    var LEVEL_HIGH_GAP = 40;

    function levelMatchedMobs(mobs) {
        var api = window.gigaSceneApi;
        var known = api && typeof api.mobs === 'function' ? api.mobs() || [] : [];
        var byId = {};
        for (var i = 0; i < known.length; i++) if (known[i] && known[i].id) byId[known[i].id] = known[i];
        var hero = Number((window.currentUser || {}).level) || 0;
        var keep = mobs.filter(function (el) {
            var m = byId[el.getAttribute('id')];
            if (!m) return true;
            if (window.skipArisenMobs && m.is_arisen) return false;
            if (window.preferLevelMatched && hero && typeof m.level === 'number' && m.level - hero >= LEVEL_HIGH_GAP) return false;
            return true;
        });
        if (!window.preferLevelMatched || !hero) return keep;
        // Deeper waves: the shallowest level band first (the most XP per fight).
        var below = Number(window.minBelow) || 0;
        if (xpDepth > 0 && below > 0) {
            var band = function (el) {
                var m = byId[el.getAttribute('id')];
                if (!m || typeof m.level !== 'number') return 0;
                return Math.max(0, Math.ceil((hero - m.level - below) / XP_DEPTH_STEP));
            };
            var top = Infinity;
            for (var b = 0; b < keep.length; b++) top = Math.min(top, band(keep[b]));
            keep = keep.filter(function (el) { return band(el) === top; });
        }
        var matched = keep.filter(function (el) {
            var m = byId[el.getAttribute('id')];
            return !m || typeof m.level !== 'number' || m.level - hero > LEVEL_LOW_GAP;
        });
        return matched.length ? matched : keep;
    }

    // accept(id) optionally limits which mobs may be picked (Quest Kills Only).
    function pickMobElement(accept) {
        var bar = getRightBar();
        if (!bar) return null;
        var mobs = Array.prototype.slice.call(bar.children).filter(function (el) {
            var id = el.getAttribute('id');
            return !isMobSkipped(id) && (!accept || accept(id));
        });
        if (!mobs.length) return null;
        // Edge Fights: monsters the Win Chance model rates 35-85% before the fight go first, even
        // kinds Skip Losing or the level filters would pass over (they are the point).
        var edge = window.edgeFights ? edgeMobs(mobs) : [];
        if (edge.length) {
            mobs = edge;
        } else {
            var losing = losingNameSet();
            if (losing) {
                var barApi = window.gigaSceneApi;
                var known = barApi && typeof barApi.mobs === 'function' ? barApi.mobs() || [] : [];
                var nameById = {};
                for (var n = 0; n < known.length; n++) if (known[n] && known[n].id) nameById[known[n].id] = known[n].name;
                mobs = mobs.filter(function (el) { return !losing[nameById[el.getAttribute('id')]]; });
                if (!mobs.length) return null;
            }
            mobs = levelMatchedMobs(mobs);
            if (!mobs.length) return null;
        }
        // Keep walking to the mob we already chose.
        if (walkTarget) {
            for (var w = 0; w < mobs.length; w++) {
                if (mobs[w].getAttribute('id') === walkTarget) return mobs[w];
            }
        }
        if (window.shouldPartyBattle && window.partyBattleMob) {
            for (var i = 0; i < mobs.length; i++) {
                if (mobs[i].getAttribute('id') == window.partyBattleMob) {
                    window.partyBattleMob = null;
                    return mobs[i];
                }
            }
            if (window.partyBattleType == 2) return null;
        }
        if (window.partyBattleType == 2) return null;
        // Prefer the nearest mob (live map positions, else the distance stored when the bar was
        // filled); honor an optional max-distance cap.
        var api = window.gigaSceneApi;
        var me = api ? api.origin() : null;
        var maxDist = typeof window.autoBattleMaxDistance === 'number' ? window.autoBattleMaxDistance : 0;
        var nearest = null, nearestDist = Infinity, haveDist = false;
        // A mob a quest still needs goes first (guild and story kills on the way).
        if (api && typeof api.questNeeds === 'function') {
            var needed = mobs.filter(function (el) { return api.questNeeds(el.getAttribute('id')); });
            if (needed.length && needed.length < mobs.length) mobs = needed;
        }
        if (window.preferBestMobs && !edge.length && api && me) {
            var preferred = bestMobs(mobs, api);
            if (preferred.length) mobs = preferred;
        }
        for (var k = 0; k < mobs.length; k++) {
            var d = NaN;
            var pos = me ? api.mob(mobs[k].getAttribute('id')) : null;
            if (pos) d = Math.sqrt((pos.x - me.x) * (pos.x - me.x) + (pos.y - me.y) * (pos.y - me.y));
            else d = parseFloat(mobs[k].getAttribute('data-dist'));
            if (isNaN(d)) continue;
            haveDist = true;
            if (maxDist > 0 && d > maxDist) continue;
            if (d < nearestDist) { nearestDist = d; nearest = mobs[k]; }
        }
        if (nearest) return nearest;
        // No mob within range (or no distance data). If a max distance is set and we had
        // distances, skip this tick rather than fighting a far-away mob.
        if (haveDist && maxDist > 0) return null;
        return mobs[randomIntFromInterval(0, mobs.length - 1)];
    }

    var gatherTimer = null;
    var fisherTimer = null;
    var questTimer = null;
    var arenaTimer = null;
    var battleTimer = null;
    var continueTimer = null;
    var healTimer = null;
    var walkTimer = null;
    var battleReadyAt = 0;
    var lastHealAt = 0;
    var emptyBagNotified = false;
    var lastFishCastAt = 0;
    var noLinesNotified = false;

    /* ---- Walking to a map target (shared by Auto Gather and Auto Battle) - */
    // The server only lets the hero fight a mob or open a chest right next to it, judged from
    // the last position the map sent. So walk (or teleport, with the Teleport Hack) up to the
    // target first, and give up on one that cannot be reached in WALK_TIMEOUT_MS.
    var WALK_TIMEOUT_MS = 30000;
    var ARRIVE_RANGE = 1.5;
    // A walk the game accepted but the hero never started (target on a blocked tile).
    var WALK_STALL_MS = 2000;
    var BATTLE_NEAR_RANGE = 4;

    function tileDistance(a, b) {
        return Math.sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y));
    }

    function makeWalker() {
        return { target: null, dest: null, startedAt: 0, walkAt: 0, from: null };
    }

    // How far away a mob may be fought from where the hero stands: the game's own tap range for
    // that marker (interactionrange + view_distance / 50, e.g. 23 tiles for monsters at 180).
    // The server accepts fights from there once the map has sent the hero's current position.
    function fightReach(api, id) {
        var r = typeof api.fightRange === 'function' ? Number(api.fightRange(id)) : 0;
        return r > ARRIVE_RANGE ? r : ARRIVE_RANGE;
    }

    // Returns 'arrived', 'walking', 'timeout' or 'unreachable'. nearRange (optional): when the hero
    // stalls within this many tiles, count it as arrived (the server allows fights from there).
    // teleport (optional): jump next to the target instead of walking (Teleport to Monsters).
    function walkTowards(walker, api, id, pos, now, nearRange, teleport) {
        var me = api.origin();
        if (me && tileDistance(me, pos) <= ARRIVE_RANGE) {
            walker.target = null;
            walker.dest = null;
            return 'arrived';
        }
        if (walker.target !== id) {
            walker.target = id;
            walker.startedAt = now;
            walker.dest = null;
        } else if (now - walker.startedAt > WALK_TIMEOUT_MS) {
            walker.target = null;
            walker.dest = null;
            return 'timeout';
        }
        if (walker.dest && walker.walkAt && me && walker.from && typeof api.moving === 'function' &&
            !api.moving() && now - walker.walkAt >= WALK_STALL_MS) {
            if (tileDistance(me, walker.from) < 0.5) {
                // Accepted but never started: fight from here when close, else give up now.
                walker.target = null;
                walker.dest = null;
                return nearRange && tileDistance(me, pos) <= nearRange ? 'arrived' : 'unreachable';
            }
            walker.dest = null; // walked but stopped short: ask for a path again
        }
        // Re-path only when the target moved away from where we are heading.
        if (!walker.dest || Math.abs(walker.dest.x - pos.x) + Math.abs(walker.dest.y - pos.y) > 1) {
            walker.dest = { x: pos.x, y: pos.y };
            walker.walkAt = now;
            walker.from = me ? { x: me.x, y: me.y } : null;
            if (window.alwaysTeleport || teleport) api.teleportTo(pos);
            else if (api.walkTo(pos) === false) {
                // The game refuses a path there (water, cliffs): give up now, not after the timeout.
                walker.target = null;
                walker.dest = null;
                return 'unreachable';
            }
        }
        return 'walking';
    }

    function makeSkipList(skipMs) {
        var until = {};
        return {
            has: function (id) {
                if (!until[id]) return false;
                if (Date.now() < until[id]) return true;
                delete until[id];
                return false;
            },
            add: function (id) { until[id] = Date.now() + skipMs; }
        };
    }

    /* ---- Auto Gather -------------------------------------------------- */
    // Opens nearby chests: walks to the nearest one and opens it like a tap would. A chest that
    // is still there after GATHER_MAX_FAILS tries is skipped for a while.
    var GATHER_MAX_FAILS = 3;
    var GATHER_RETRY_MS = 4000;
    var gatherWalker = makeWalker();
    var skippedChests = makeSkipList(300000);
    var chestTries = {};
    var pendingChest = null;
    var pendingChestAt = 0;

    function gatherableChests(api) {
        if (!api || typeof api.chests !== 'function') return [];
        return api.chests().filter(function (c) { return !skippedChests.has(c.id); });
    }

    function gatherHasWork() {
        return !!window.autoGather && gatherableChests(window.gigaSceneApi).length > 0;
    }

    function performGather() {
        if (window.inBattle || window.gigaRefillActive || window.gigaTourActive || window.autoQuest || window.gigaDungeonActive) return;
        var api = window.gigaSceneApi;
        if (!api || typeof api.chests !== 'function') return; // only on the world map
        var now = Date.now();
        if (pendingChest) {
            if (now - pendingChestAt < GATHER_RETRY_MS) return;
            if (api.hasChest(pendingChest)) {
                chestTries[pendingChest] = (chestTries[pendingChest] || 0) + 1;
                if (chestTries[pendingChest] >= GATHER_MAX_FAILS) {
                    skippedChests.add(pendingChest);
                    delete chestTries[pendingChest];
                }
            } else {
                delete chestTries[pendingChest];
            }
            pendingChest = null;
        }
        var me = api.origin();
        var chests = gatherableChests(api);
        if (!me || !chests.length) { gatherWalker.target = null; return; }
        var target = null;
        for (var i = 0; i < chests.length; i++) {
            if (chests[i].id === gatherWalker.target) { target = chests[i]; break; }
        }
        if (!target) {
            var best = Infinity;
            chests.forEach(function (c) {
                var d = tileDistance(me, c);
                if (d < best) { best = d; target = c; }
            });
        }
        var state = walkTowards(gatherWalker, api, target.id, target, now);
        if (state === 'timeout' || state === 'unreachable') { skippedChests.add(target.id); return; }
        if (state !== 'arrived') return;
        pendingChest = target.id;
        pendingChestAt = now;
        api.openChest(target.id);
    }

    function autoGatherTick() {
        if (!window.autoGather) { gatherTimer = null; return; }
        try { performGather(); } catch (e) { console.warn('[GigaQuickHacks] autoGather error:', e); }
        gatherTimer = setTimeout(autoGatherTick, 1000);
    }

    function syncAutoGather() {
        if (window.autoGather && !gatherTimer) autoGatherTick();
        if (!window.autoGather && gatherTimer) { clearTimeout(gatherTimer); gatherTimer = null; }
    }

    /* ---- Auto Rematch (arena) ------------------------------------------ */
    // The result card's Rematch, or the Arena of Blades' Hold to Battle once back on the guild
    // screen (after Exit, a fled fight, or the first fight). Both are marked by the bundle.
    function performArena() {
        try {
            var rematch = document.querySelector('.giga-arena-rematch') || findClickableByText('Rematch');
            if (rematch) {
                // Disabled while the game is already matching: a second click starts a second
                // matchmaking and leaks its poll timer.
                if (isUsableElement(rematch) && !isDisabledButton(rematch)) rematch.click();
                return;
            }
            // The guild screen stays mounted under the battle.
            if (window.inBattle) return;
            var hold = document.querySelector('.giga-arena-battle');
            if (!hold || !isUsableElement(hold) || isDisabledButton(hold)) return; // no tokens or matching
            pressHold(hold);
        } catch (e) {
            console.warn('[GigaQuickHacks] autoArena error:', e);
        }
    }

    // A hold button fires after its hold time from mousedown; mouseup or mouseout before that
    // cancels it, so press without releasing.
    function pressHold(el) {
        var ev;
        if (typeof MouseEvent === 'function') ev = new MouseEvent('mousedown', { bubbles: true, cancelable: true });
        else { ev = document.createEvent('MouseEvents'); ev.initEvent('mousedown', true, true); }
        el.dispatchEvent(ev);
    }

    function autoArenaTick() {
        if (!window.autoArena) { arenaTimer = null; return; }
        performArena();
        arenaTimer = setTimeout(autoArenaTick, randomIntFromInterval(1500, 2800));
    }

    function syncAutoArena() {
        if (window.autoArena && !arenaTimer) autoArenaTick();
        if (!window.autoArena && arenaTimer) { clearTimeout(arenaTimer); arenaTimer = null; }
    }

    /* ---- Auto Continue -------------------------------------------------- */
    function performContinue() {
        // Achievement/reward notifications carry Open (expands them into Codex/Quest windows that
        // then cover the map) and Next/Dismiss: dismiss those, press Open only elsewhere.
        var btn = findClickableByText('Continue') || findClickableByText('Next') ||
            findClickableByText('Dismiss', '.notification') || findClickableByText('Open', null, '.notification');
        if (btn) btn.click();
    }

    function autoContinueTick() {
        if (!window.autoContinue) { continueTimer = null; return; }
        try { performContinue(); } catch (e) { console.warn('[GigaQuickHacks] autoContinue error:', e); }
        continueTimer = setTimeout(autoContinueTick, 350);
    }

    function syncAutoContinue() {
        if (window.autoContinue && !continueTimer) autoContinueTick();
        if (!window.autoContinue && continueTimer) { clearTimeout(continueTimer); continueTimer = null; }
    }

    /* ---- Auto Heal ------------------------------------------------------ */
    // An autoheal the server answered without using anything ("There is no need to heal"): not
    // asked again until HP or mana fell below what it left, or HEAL_NOOP_HOLD_MS passed.
    var HEAL_NOOP_HOLD_MS = 300000;
    var healNoop = null;
    // An Elixir use the server never answered is retried after this long.
    var ELIXIR_PENDING_MS = 60000;
    var elixirPendingAt = -Infinity;

    function isManaPotion(item) {
        return /mana_potion\.png$/.test(String((item && item.icon) || ''));
    }

    function performAutoHeal() {
        if (window.gigaRefillActive || window.inBattle || Date.now() - lastHealAt < 2500) return;
        var hero = liveHero();
        if (!belowMinimum(hero, 90, 90)) return;
        var proxy = window.gigaPlayer || findVueComponentWithMethod('autoHeal');
        if (!proxy || proxy.loading || typeof proxy.autoHeal !== 'function') return;
        var items = proxy.useableHealItems;
        if (!items || !items.length) {
            // The bag is empty while it (re)loads, e.g. on every town change: only a loaded bag
            // without a healing item is worth a toast.
            var bag = proxy.inventory;
            if (!emptyBagNotified && bag && bag.length) {
                notify('No healing items left');
                emptyBagNotified = true;
            }
            return;
        }
        emptyBagNotified = false;
        // The server refills mana from mana potions only (never an Elixir for mana alone), so low
        // mana with full HP and no mana potion is not sent to the server's autoheal.
        var hpLow = hero.current_hp * 100 < hero.hp * 90;
        if (!hpLow && !items.some(isManaPotion)) {
            // Low mana, full HP, no mana potion: drink an Elixir directly (one at a time).
            var elixir = chooseElixir(items, 'mana', hero.mana - hero.current_mana, true);
            if (!elixir || typeof proxy.useItem !== 'function') return;
            if (Date.now() - elixirPendingAt < ELIXIR_PENDING_MS) return;
            lastHealAt = Date.now();
            elixirPendingAt = lastHealAt;
            proxy.useItem(elixir, function () { elixirPendingAt = -Infinity; });
            return;
        }
        if (healNoop && Date.now() - healNoop.at < HEAL_NOOP_HOLD_MS &&
            hero.current_hp >= healNoop.hp && hero.current_mana >= healNoop.mana) return;
        lastHealAt = Date.now();
        var before = { hp: hero.current_hp, mana: hero.current_mana };
        proxy.autoHeal(function () {
            var after = proxy.user || liveHero();
            healNoop = after && after.current_hp <= before.hp && after.current_mana <= before.mana ?
                { hp: after.current_hp, mana: after.current_mana, at: Date.now() } : null;
        });
    }

    /* ---- Use EXP Potions ------------------------------------------------ */
    // A used EXP potion shows in the hero's active_items with its own exp_bonus (2 or 4) and
    // `expires` in seconds (verified live); event bonuses (1.05) do not count. The hero object is
    // not always refreshed, so a boost also ends at first-seen time + expires.
    var EXP_POTION_RETRY_MS = 60000;
    var expPotionAt = -Infinity;
    var expBoostSeen = {};

    function expBoostActive(hero, now) {
        var list = (hero && hero.active_items) || [];
        for (var i = 0; i < list.length; i++) {
            var a = list[i];
            if (!a || !(Number(a.exp_bonus) >= 2)) continue;
            if (a.expires == null) return true;
            var key = a.id + '|' + a.expires;
            if (!(key in expBoostSeen)) expBoostSeen[key] = now;
            if (expBoostSeen[key] + Number(a.expires) * 1000 > now) return true;
        }
        return false;
    }

    function performExpPotion(now) {
        if (!window.autoExpPotion || window.inBattle || !(window.activateAutoBattle || window.autoQuest)) return;
        if (now - expPotionAt < EXP_POTION_RETRY_MS) return;
        var hero = liveHero();
        if (!hero || expBoostActive(hero, now)) return;
        var proxy = window.gigaPlayer;
        if (!proxy || proxy.loading || typeof proxy.useItem !== 'function') return;
        var bag = proxy.inventory || [], best = null;
        for (var i = 0; i < bag.length; i++) {
            var it = bag[i];
            if (!it || !(it.count > 0) || !(Number(it.exp_bonus) > 1) ||
                !/(?:^|\/)[a-z_]*exp_potion\.png(?:[?#].*)?$/i.test(String(it.icon || ''))) continue;
            if (!best || Number(it.exp_bonus) > Number(best.exp_bonus)) best = it;
        }
        if (!best) return;
        // Not reset on success: the hero's active_items can lag the drink by a few seconds.
        expPotionAt = now;
        proxy.useItem(best);
    }

    function autoHealTick() {
        if (!window.autoRefresh) { healTimer = null; return; }
        try { performAutoHeal(); } catch (e) { console.warn('[GigaQuickHacks] autoRefresh error:', e); }
        healTimer = setTimeout(autoHealTick, 1200);
    }

    function syncAutoHeal() {
        if (window.autoRefresh && !healTimer) autoHealTick();
        if (!window.autoRefresh && healTimer) { clearTimeout(healTimer); healTimer = null; }
    }

    /* ---- Auto Equip ----------------------------------------------------- */
    // The equipment screen's Optimize (the server puts on the best gear it has for the hero's
    // class), run when switched on and after new gear arrives: won fights, chests, Auto Quests
    // shop buys. At most once per AUTO_EQUIP_GAP_MS, never during a fight.
    var AUTO_EQUIP_GAP_MS = 30000;
    var AUTO_EQUIP_TICK_MS = 2000;
    var AUTO_EQUIP_TIMEOUT_MS = 30000;
    var equipTimer = null;
    var equipDue = false;
    var equipLastAt = -Infinity;
    var equipPending = null;

    function isGearItem(item) {
        if (!item) return false;
        if (item.is_stackable === true) return false;
        return item.is_stackable === false || item.type === 'weapon' || item.type === 'armor';
    }

    function requestAutoEquip() {
        if (window.autoEquip) equipDue = true;
    }

    // Called by the game bundles with the items a fight or a chest gave.
    window.gigaNoteLoot = function (items) {
        if (!window.autoEquip || !Array.isArray(items)) return;
        for (var i = 0; i < items.length; i++) if (isGearItem(items[i])) { requestAutoEquip(); return; }
    };

    function performAutoEquip(now) {
        if (equipPending) {
            if (now - equipPending.at < AUTO_EQUIP_TIMEOUT_MS) return;
            equipPending = null; // unanswered: the next drop may try again
        }
        if (!equipDue || window.inBattle || now - equipLastAt < AUTO_EQUIP_GAP_MS) return;
        var bridge = window.gigaQuestBridge;
        if (!bridge || typeof bridge.optimizeEquipment !== 'function') return;
        equipDue = false;
        equipLastAt = now;
        var pending = equipPending = { at: now };
        var done = function () { if (equipPending === pending) equipPending = null; };
        try {
            var request = bridge.optimizeEquipment();
            if (request && typeof request.then === 'function') request.then(done, done);
            else done();
        } catch (e) {
            done();
        }
    }

    function autoEquipTick() {
        if (!window.autoEquip) { equipTimer = null; return; }
        try { performAutoEquip(Date.now()); } catch (e) { console.warn('[GigaQuickHacks] autoEquip error:', e); }
        equipTimer = setTimeout(autoEquipTick, AUTO_EQUIP_TICK_MS);
    }

    function syncAutoEquip() {
        if (window.autoEquip && !equipTimer) {
            equipDue = true; // switched on (or the game started with it on): optimize once
            autoEquipTick();
        }
        if (!window.autoEquip) {
            if (equipTimer) { clearTimeout(equipTimer); equipTimer = null; }
            equipDue = false;
        }
    }

    /* ---- Quick Upgrade (Blacksmith) ------------------------------------- */
    // At a Blacksmith: upgrade an equipped item one level with one click. Missing upgrade material
    // comes from dismantling weaker spare items, which dismantle into their own upgrade material
    // (checked on every result). One confirmation shows exactly what is dismantled and spent.
    var DISMANTLE_YIELDS_KEY = 'gigaDismantleYields';
    var QUALITY_RANK = { broken: 0, poor: 1, standard: 2, superior: 3, famed: 4, legendary: 5, ornate: 6, masterforged: 7, demonforged: 8, godforged: 9 };
    var UPGRADE_STAT_LABELS = { attack_bonus: 'attack', defense_bonus: 'defense', hp_bonus: 'HP', mana_bonus: 'mana',
        magic_bonus: 'magic', magic_defense_bonus: 'magic defense', dex_bonus: 'dexterity', ward_bonus: 'ward', crit_bonus: 'crit', foresight_bonus: 'foresight' };
    var MAX_ITEM_LEVEL = 10;
    var upgradePanel = null;
    var upgradeBusy = false;

    function qualityRank(item) {
        // quality_id is the game's id (ornate, legendary ...); quality is display text in the
        // player's language (Polish: "ornamentowej jakości"), so it is only a fallback.
        var r = QUALITY_RANK[String(item && (item.quality_id || item.quality) || 'standard').toLowerCase()];
        return typeof r === 'number' ? r : 2;
    }

    function protectedUuids(equipment) {
        var out = {};
        var add = function (slots) {
            var keys = Object.keys(slots || {});
            for (var i = 0; i < keys.length; i++) { var it = slots[keys[i]]; if (it && it.uuid) out[it.uuid] = true; }
        };
        add(equipment);
        var hero = window.currentUser || {};
        var loadouts = hero.loadouts || {};
        var names = Object.keys(loadouts);
        for (var l = 0; l < names.length; l++) add(loadouts[names[l]]);
        // Items on the Upgrade Planner's plan: never junked, sold or dismantled.
        var plan = planProtected || readStored(PLAN_PROTECTED_KEY) || {};
        for (var p in plan) if (Object.prototype.hasOwnProperty.call(plan, p)) out[p] = true;
        return out;
    }
    var PLAN_PROTECTED_KEY = 'gigaPlanProtected';
    var planProtected = null;

    function materialCount(inventory, matId) {
        var n = 0;
        for (var i = 0; i < inventory.length; i++) {
            var it = inventory[i];
            if (it && it.type === 'material' && it.id === matId) n += Number(it.count) || 0;
        }
        return n;
    }

    // Which spares to dismantle for one upgrade of `item`. yields: learned results by base name,
    // { <name>: { <materialId>: count } | { broken: true } }.
    function planUpgrade(item, inventory, equipment, yields) {
        var req = item && Array.isArray(item.upgrade_materials) ? item.upgrade_materials : [];
        var keep = protectedUuids(equipment);
        var plan = { dismantle: [], missing: [], have: 0, need: 0, gained: {} };
        var used = {};
        for (var r = 0; r < req.length; r++) {
            var mat = req[r] && req[r].material;
            if (!mat || !mat.id) continue;
            var need = Number(req[r].amount) || 0;
            var have = materialCount(inventory, mat.id);
            if (r === 0) { plan.have = have; plan.need = need; }
            var short = need - have;
            if (short <= 0) continue;
            var sources = inventory.filter(function (s) {
                if (!s || s.uuid === item.uuid || keep[s.uuid] || s.locked || used[s.uuid]) return false;
                if (s.type !== 'weapon' && s.type !== 'armor') return false;
                var own = Array.isArray(s.upgrade_materials) && s.upgrade_materials[0] && s.upgrade_materials[0].material;
                if (!own || own.id !== mat.id) return false;
                var learned = yields && yields[s.base_name || s.name];
                if (learned && learned.broken) return false;
                var weaker = (s.tier || 0) < (item.tier || 0) ||
                    ((s.tier || 0) === (item.tier || 0) && qualityRank(s) < qualityRank(item) && (s.level || 0) <= (item.level || 0));
                return weaker;
            });
            sources.sort(function (a, b) { return (a.tier - b.tier) || (qualityRank(a) - qualityRank(b)) || (a.level - b.level); });
            for (var k = 0; k < sources.length && short > 0; k++) {
                var learnedYield = yields && yields[sources[k].base_name || sources[k].name];
                var gives = learnedYield && Number(learnedYield[mat.id]) > 0 ? Number(learnedYield[mat.id]) : 1;
                used[sources[k].uuid] = true;
                plan.dismantle.push(sources[k]);
                plan.gained[mat.id] = (plan.gained[mat.id] || 0) + gives;
                short -= gives;
            }
            if (short > 0) plan.missing.push({ id: mat.id, name: mat.name, count: short });
        }
        return plan;
    }

    function upgradeGain(item) {
        var parts = [];
        var stats = item && item.upgrade_stats || {};
        var keys = Object.keys(UPGRADE_STAT_LABELS);
        for (var i = 0; i < keys.length; i++) if (Number(stats[keys[i]]) > 0) parts.push('+' + stats[keys[i]] + ' ' + UPGRADE_STAT_LABELS[keys[i]]);
        return parts.join(', ');
    }

    function upgradeCostText(item) {
        var parts = [(Number(item.upgrade_cost_gold) || 0) + ' gold'];
        if (Number(item.upgrade_cost_orns) > 0) parts.push(item.upgrade_cost_orns + ' orns');
        var text = parts.join(', ');
        // upgrade_cost_time is in minutes (the game's timeFormat filter).
        var mins = Math.floor(Number(item.upgrade_cost_time) || 0);
        if (mins > 0) {
            var d = Math.floor(mins / 1440), h = Math.floor((mins % 1440) / 60), m = mins % 60;
            var span = d ? d + ' d' + (h ? ' ' + h + ' h' : '') : h ? h + ' h' + (m ? ' ' + m + ' min' : '') : m + ' min';
            text += ' (ready in ' + span + '; collect at any Blacksmith)';
        }
        return text;
    }

    function fetchInventory() {
        var bridge = window.gigaQuestBridge;
        if (!bridge || typeof bridge.get !== 'function') return Promise.resolve(null);
        return bridge.get(String(window.SERVER_URI || '') + '/api/inventory/', {}).then(function (r) {
            return r && Array.isArray(r.result) ? r.result : null;
        }, function () { return null; });
    }

    function upgradeEl(tag, text, cls) {
        var el = document.createElement(tag);
        if (text != null) el.textContent = text;
        if (cls) el.className = cls;
        return el;
    }

    function upgradeButton(text, onClick) {
        var b = document.createElement('button');
        b.type = 'button';
        b.className = 'giga-qh-cycle';
        b.textContent = text;
        b.addEventListener('click', onClick);
        return b;
    }

    function ensureUpgradePanel() {
        if (upgradePanel && (upgradePanel.isConnected === undefined || upgradePanel.isConnected)) return upgradePanel;
        injectStyles();
        upgradePanel = document.createElement('div');
        upgradePanel.id = 'giga-upgrade-panel';
        upgradePanel.className = 'giga-up-panel';
        document.body.appendChild(upgradePanel);
        return upgradePanel;
    }

    function closeUpgradePanel() {
        if (upgradePanel) upgradePanel.style.display = 'none';
    }

    function renderUpgradeList(inventory) {
        var panel = ensureUpgradePanel();
        panel.style.display = 'block';
        panel.replaceChildren();
        panel.appendChild(upgradeEl('div', 'Quick Upgrade', 'giga-qh-section-title'));
        // The Upgrade Planner's top rows (spares included), filled in when the plan is ready.
        var planBox = upgradeEl('div', null, 'giga-up-plan');
        panel.appendChild(planBox);
        loadUpgradePlan().then(function (data) {
            if (!data) return;
            var top = data.rows.filter(function (r) { return r.steps.length; }).slice(0, 3);
            for (var p = 0; p < top.length; p++) planBox.appendChild(planRowElement(top[p], 'Plan #' + (p + 1) + ': ', data, window.gigaOpenQuickUpgrade));
        }).catch(function () { /* the worn list below still works */ });
        var equipment = (window.currentUser && window.currentUser.equipment) || {};
        var smith = window.gigaSmith;
        var ongoing = (smith && (smith.ongoingUpgrades || (smith.shop && smith.shop.ongoing))) || [];
        var slots = ['weapon', 'head', 'torso', 'legs', 'acc', 'acc2', 'ward'];
        var others = Object.keys(equipment).filter(function (s) { return slots.indexOf(s) === -1; });
        slots = slots.concat(others);
        var shown = 0;
        for (var i = 0; i < slots.length; i++) {
            var worn = equipment[slots[i]];
            if (!worn || !worn.uuid) continue;
            var item = null;
            for (var j = 0; j < inventory.length; j++) if (inventory[j] && inventory[j].uuid === worn.uuid) { item = inventory[j]; break; }
            if (!item) continue;
            shown++;
            var row = upgradeEl('div', null, 'giga-up-row');
            row.appendChild(upgradeEl('strong', item.name));
            var info;
            var right = null;
            var isOngoing = ongoing.some(function (o) { return o && (o.uuid === item.uuid || o === item.uuid); });
            if (!item.upgradable) info = 'Cannot be upgraded';
            else if ((item.level || 0) >= MAX_ITEM_LEVEL) info = 'L' + item.level + ' (max level)';
            else if (isOngoing) info = 'Upgrade in progress';
            else {
                var req = item.upgrade_materials && item.upgrade_materials[0];
                var mat = req && req.material;
                info = 'L' + item.level + ' → L' + (item.level + 1) + ' · ' + upgradeGain(item) + ' · ' + upgradeCostText(item) +
                    (mat ? ' · ' + mat.name + ' ' + materialCount(inventory, mat.id) + '/' + req.amount : '');
                right = upgradeButton('Upgrade', (function (target) { return function () { showUpgradePlan(target, inventory); }; })(item));
            }
            row.appendChild(upgradeEl('span', info, 'giga-up-info'));
            if (right) row.appendChild(right);
            panel.appendChild(row);
        }
        if (!shown) panel.appendChild(upgradeEl('p', 'Nothing equipped to upgrade.', 'giga-qh-hint'));
        panel.appendChild(upgradeButton('Close', closeUpgradePanel));
    }

    function showUpgradePlan(item, inventory) {
        var panel = ensureUpgradePanel();
        var yields = readStored(DISMANTLE_YIELDS_KEY) || {};
        var plan = planUpgrade(item, inventory, (window.currentUser && window.currentUser.equipment) || {}, yields);
        panel.replaceChildren();
        panel.appendChild(upgradeEl('div', 'Upgrade ' + item.name, 'giga-qh-section-title'));
        var gold = Number(window.currentUser && window.currentUser.gold);
        var orns = Number(window.currentUser && window.currentUser.orns);
        var cantPay = (Number(item.upgrade_cost_gold) > 0 && gold < Number(item.upgrade_cost_gold)) ||
            (Number(item.upgrade_cost_orns) > 0 && !isNaN(orns) && orns < Number(item.upgrade_cost_orns));
        if (plan.missing.length || cantPay) {
            for (var m = 0; m < plan.missing.length; m++) {
                var miss = plan.missing[m];
                panel.appendChild(upgradeEl('p', 'Missing ' + miss.count + ' ' + miss.name + ' (no weaker spare item gives it).', 'giga-up-warn'));
                var rows = findItemSources(readStored(QUEST_SHOPS_KEY), readStored(QUEST_DROPS_KEY), miss.name).slice(0, 6);
                var now = Date.now();
                for (var s = 0; s < rows.length; s++) panel.appendChild(upgradeEl('div', itemSourceLine(rows[s], now), 'giga-qh-results'));
            }
            if (cantPay) panel.appendChild(upgradeEl('p', 'Not enough gold or orns: ' + upgradeCostText(item), 'giga-up-warn'));
            panel.appendChild(upgradeButton('Back', function () { renderUpgradeList(inventory); }));
            return;
        }
        var lines = [];
        if (plan.dismantle.length) {
            var gainedText = [];
            var req = item.upgrade_materials || [];
            for (var r = 0; r < req.length; r++) {
                var mat = req[r] && req[r].material;
                if (mat && plan.gained[mat.id]) gainedText.push(plan.gained[mat.id] + ' ' + mat.name);
            }
            lines.push('Dismantle ' + plan.dismantle.length + ': ' + plan.dismantle.map(function (d) { return d.name + ' (T' + d.tier + ')'; }).join(', ') +
                ' → ' + gainedText.join(', ') + '.');
        }
        lines.push((plan.dismantle.length ? 'Then upgrade ' : 'Upgrade ') + item.name + ' to L' + (item.level + 1) + ' for ' + upgradeCostText(item) + '.');
        for (var i = 0; i < lines.length; i++) panel.appendChild(upgradeEl('p', lines[i], 'giga-up-info'));
        var buttons = upgradeEl('div', null, 'giga-up-buttons');
        buttons.appendChild(upgradeButton('Confirm', function () { runUpgrade(item, plan); }));
        buttons.appendChild(upgradeButton('Cancel', function () { renderUpgradeList(inventory); }));
        panel.appendChild(buttons);
    }

    function runUpgrade(item, plan) {
        if (upgradeBusy) return;
        var bridge = window.gigaQuestBridge;
        var smith = window.gigaSmith;
        if (!bridge || !smith || typeof smith.gigaUpgrade !== 'function') { notify('Open the Blacksmith first'); return; }
        upgradeBusy = true;
        var panel = ensureUpgradePanel();
        panel.replaceChildren();
        panel.appendChild(upgradeEl('p', 'Working…', 'giga-up-info'));
        var mat = item.upgrade_materials[0].material;
        var queue = plan.dismantle.slice();
        var finish = function (message) {
            upgradeBusy = false;
            if (message) notify(message);
            fetchInventory().then(function (inv) { if (inv) renderUpgradeList(inv); });
        };
        var next = function () {
            if (!queue.length) return doUpgrade();
            var spare = queue.shift();
            bridge.post(String(window.SERVER_URI || '') + '/api/inventory/', { uuid: spare.uuid, quantity: 1, action: 'dismantle' }).then(function (res) {
                // One item dismantles into one result object (the bulk endpoint answers a list).
                var raw = res && res.success ? res.result : null;
                var got = Array.isArray(raw) ? raw : (raw && typeof raw === 'object' ? [raw] : null);
                if (!got) { finish('Could not dismantle ' + spare.name + '; stopped'); return; }
                var count = 0;
                for (var gi = 0; gi < got.length; gi++) if (got[gi] && got[gi].name === mat.name) count += Number(got[gi].count) > 0 ? Number(got[gi].count) : 1;
                var yields = readStored(DISMANTLE_YIELDS_KEY) || {};
                var key = spare.base_name || spare.name;
                if (!count) {
                    yields[key] = { broken: true };
                    writeStored(DISMANTLE_YIELDS_KEY, yields);
                    finish(spare.name + ' gave ' + (got.map(function (g) { return g && g.name; }).join(', ') || 'nothing') + ', not ' + mat.name + '; stopped');
                    return;
                }
                var learned = yields[key] || {};
                learned[mat.id] = count;
                yields[key] = learned;
                writeStored(DISMANTLE_YIELDS_KEY, yields);
                next();
            }, function () { finish('Could not dismantle ' + spare.name + '; stopped'); });
        };
        var doUpgrade = function () {
            fetchInventory().then(function (inv) {
                var need = Number(item.upgrade_materials[0].amount) || 0;
                if (inv && materialCount(inv, mat.id) < need) { finish('Still short of ' + mat.name + ' (' + materialCount(inv, mat.id) + '/' + need + '); not upgraded'); return; }
                smith.gigaUpgrade(item.uuid, function (ok, data) {
                    finish(ok ? 'Upgrading ' + item.name + ' to L' + (item.level + 1) + (Number(item.upgrade_cost_time) > 0 ? ' (' + upgradeCostText(item).split('(')[1].replace(')', '') + ')' : '')
                        : 'Upgrade refused' + (data && data.message ? ': ' + data.message : ''));
                });
            });
        };
        next();
    }

    window.gigaOpenQuickUpgrade = function () {
        fetchInventory().then(function (inv) {
            if (!inv) { notify('Could not read the inventory'); return; }
            renderUpgradeList(inv);
        });
    };

    // A Quick Upgrade button while a Blacksmith is open.
    var upgradeFab = null;
    function syncUpgradeFab() {
        var show = !!window.gigaSmith;
        if (show && !upgradeFab) {
            injectStyles();
            upgradeFab = document.createElement('button');
            upgradeFab.type = 'button';
            upgradeFab.id = 'giga-upgrade-fab';
            upgradeFab.className = 'giga-up-fab';
            upgradeFab.textContent = 'Quick Upgrade';
            upgradeFab.addEventListener('click', function () { window.gigaOpenQuickUpgrade(); });
            document.body.appendChild(upgradeFab);
        }
        if (upgradeFab) upgradeFab.style.display = show ? 'block' : 'none';
        if (show) { try { noteSmithState(window.gigaSmith, Date.now()); } catch (e) { /* ignore */ } }
        if (!show) closeUpgradePanel();
    }
    if (typeof setInterval === 'function') setInterval(function () { try { syncUpgradeFab(); } catch (e) { /* ignore */ } }, 1000);

    /* ---- Upgrade Planner ------------------------------------------------ */
    // Ranks gear upgrade paths per slot, the worn item or a spare, by gain per gold (design:
    // docs/superpowers/specs/2026-12-29-aethric-auto-upgrade-design.md). The game lists only an
    // item's NEXT step exactly (upgrade_stats, upgrade_cost_*); later steps are projected from the
    // rules seen on the player's mage: gold = base x level, materials = 3 x level, the first step
    // adds the most and later ones about half of it each (from +2 on, the listed gain repeats).
    var PLAN_SLOTS = ['weapon', 'ward', 'head', 'torso', 'legs'];
    var WHETSTONE_FOR = { 1: 'upgrade_weapon_2', 2: 'upgrade_weapon_3' };
    var WHETSTONE_GOLD = { upgrade_weapon_2: 10000, upgrade_weapon_3: 50000 };

    function bonusGains(stats) {
        var out = {};
        var keys = Object.keys(stats || {});
        for (var i = 0; i < keys.length; i++) {
            var v = Number(stats[keys[i]]) || 0;
            if (v) out[keys[i].replace(/_bonus$/, '')] = v;
        }
        return out;
    }

    // Steps from the item's level (or opts.fromLevel, a running upgrade's target) up to toLevel.
    function upgradePath(item, toLevel, opts) {
        var steps = [];
        if (!item) return steps;
        var now = Number(item.level) || 1;
        var from = opts && Number(opts.fromLevel) > now ? Number(opts.fromLevel) : now;
        var to = Math.min(Number(toLevel) || 0, MAX_ITEM_LEVEL);
        var next = bonusGains(item.upgrade_stats);
        var base = (Number(item.upgrade_cost_gold) || 0) / now;
        var mats = Array.isArray(item.upgrade_materials) ? item.upgrade_materials : [];
        for (var L = from; L < to; L++) {
            var exact = L === now;
            var gain = {};
            var keys = Object.keys(next);
            for (var k = 0; k < keys.length; k++) gain[keys[k]] = exact || now > 1 ? next[keys[k]] : Math.round(next[keys[k]] / 2);
            var need = {};
            for (var m = 0; m < mats.length; m++) {
                var id = mats[m] && mats[m].material && mats[m].material.id;
                if (id) need[id] = (need[id] || 0) + (exact ? Number(mats[m].amount) || 0 : 3 * L);
            }
            steps.push({
                from: L, to: L + 1, gain: gain, gold: exact ? Number(item.upgrade_cost_gold) || 0 : Math.round(base * L), mats: need,
                minutes: exact ? Number(item.upgrade_cost_time) || 0 : null, orns: exact ? Number(item.upgrade_cost_orns) || 0 : null,
                exact: exact, whetstone: item.type === 'weapon' && WHETSTONE_FOR[L] ? WHETSTONE_FOR[L] : null
            });
        }
        return steps;
    }

    function usableBy(item, hero) {
        return !!item && Array.isArray(item.useable_by) && hero && item.useable_by.indexOf(hero.job_id) !== -1;
    }

    // Per upgradable slot: the worn item and the spares the hero can use and the plan may upgrade.
    function upgradeCandidates(inventory, equipment, hero) {
        var eq = equipment || {};
        var wornIds = {};
        var out = {};
        for (var s = 0; s < PLAN_SLOTS.length; s++) {
            var w = eq[PLAN_SLOTS[s]] || null;
            if (w && w.uuid) wornIds[w.uuid] = true;
            out[PLAN_SLOTS[s]] = { worn: w, spares: [] };
        }
        var list = inventory || [];
        for (var i = 0; i < list.length; i++) {
            var it = list[i];
            if (!it || wornIds[it.uuid] || !out[it.place] || it.locked || !it.upgradable || !usableBy(it, hero)) continue;
            if (it.type !== 'weapon' && it.type !== 'armor') continue;
            out[it.place].spares.push(it);
        }
        return out;
    }

    // How much a stat is worth: starting values from the gear tests on the player's mage.
    // speed_exp: +4.5% magic gave -3.3% fight time (tier 7, 2026-12-29), and -5.7% magic gave
    // +5.4% (tier 8, 2026-12-30). hp_lost_exp 2.5 fits all three tests within their ranges: +136
    // resistance (+4% ward) gave HP lost 0.71 at tier 7 (model 0.83); at tier 8 a weapon with +44
    // resistance and less magic lost more HP (1.13, range 0.88-1.43; model 1.00), and swapping 549
    // resistance for 483 defense changed nothing (0.90, range 0.68-1.32). 5.1 (the tier-7 value
    // alone) rated that weaker weapon 4.6% better. A death costs the lost fight plus 18 s.
    // estimate_p_next: the mage's first tier-8 run on the bed (Lakes of Lyonesse, 2026-12-29,
    // 481 fights) won 76.5% (lost 7%, fled 17%). Phase 3 trains these on the box.
    // GEAR_MODEL:BEGIN (hand-set; tools/aethric-gear-model will generate it)
    var GEAR_MODEL = {"speed_exp": 0.76, "hp_lost_exp": 2.5, "loss_from_hp": 1, "death_seconds": 18,
        "estimate_p_now": 0.98, "estimate_p_next": 0.77, "estimate_seconds": 2, "estimate_xp": 80000,
        "min_fights": 30, "blend_levels": 10, "tier_levels": {"8": 175}};
    // GEAR_MODEL:END

    // Battle Log rows of the last `days` days, newest first, without loading the whole log.
    function battleLogRecent(days) {
        var since = Date.now() - days * 86400000;
        return battleLogDb().then(function (db) {
            if (!db) {
                return (readStored(BATTLE_LOG_LS_KEY) || []).filter(function (r) { return r && r.ts >= since; })
                    .sort(function (a, b) { return b.ts - a.ts; });
            }
            return new Promise(function (resolve) {
                var out = [];
                try {
                    var cur = db.transaction(BATTLE_LOG_STORE, 'readonly').objectStore(BATTLE_LOG_STORE).openCursor(null, 'prev');
                    cur.onsuccess = function () {
                        var c = cur.result;
                        if (!c || !c.value || c.value.ts < since) { resolve(out); return; }
                        out.push(c.value);
                        c.continue();
                    };
                    cur.onerror = function () { resolve(out); };
                } catch (e) { resolve(out); }
            });
        });
    }

    function regionTierAt(regions, x, y) {
        if (x == null || y == null) return null;
        for (var i = 0; i < regions.length; i++) {
            var b = regions[i].bounds || [];
            for (var j = 0; j < b.length; j++) {
                if (x >= b[j].left && x <= b[j].right && y >= b[j].top && y <= b[j].bottom) return regions[i].tier;
            }
        }
        return null;
    }

    // Win rate, seconds per fight and XP per won fight in the regions of the hero's tier (now)
    // and of the next tier (next; null at the top tier). Under min_fights: estimated.
    function regionStats(rows, regions, heroTier) {
        var acc = {};
        var list = rows || [];
        for (var i = 0; i < list.length; i++) {
            var r = list[i];
            if (!r || (r.outcome !== 'won' && r.outcome !== 'lost' && r.outcome !== 'fled')) continue;
            var t = regionTierAt(regions || [], r.x, r.y);
            if (t == null) continue;
            var a = acc[t] || (acc[t] = { fights: 0, won: 0, ms: 0, xp: 0 });
            a.fights++;
            a.ms += Number(r.ms) || 0;
            if (r.outcome === 'won') { a.won++; a.xp += Number(r.exp) || 0; }
        }
        var hasTier = function (t) { return (regions || []).some(function (g) { return g.tier === t; }); };
        var make = function (t, fallback, estimateP) {
            var a = acc[t];
            var s = {
                fights: a ? a.fights : 0,
                p: a && a.fights ? a.won / a.fights : estimateP,
                seconds: a && a.fights ? a.ms / a.fights / 1000 : (fallback ? fallback.seconds : GEAR_MODEL.estimate_seconds),
                xp: a && a.won ? a.xp / a.won : (fallback ? fallback.xp : GEAR_MODEL.estimate_xp),
                estimated: !a || a.fights < GEAR_MODEL.min_fights
            };
            if (s.estimated) s.p = estimateP;
            return s;
        };
        var now = make(heroTier, null, GEAR_MODEL.estimate_p_now);
        return { now: now, next: hasTier(heroTier + 1) ? make(heroTier + 1, now, GEAR_MODEL.estimate_p_next) : null };
    }

    // Hero totals with `item` in `slot` instead of `worn`. Gear bonuses are treated as additive;
    // an item's ward bonus is a percentage of max HP. A two-handed weapon also empties the
    // off-hand.
    var HERO_STAT_BONUS = { magic: 'magic_bonus', attack: 'attack_bonus', defense: 'defense_bonus', magic_defense: 'magic_defense_bonus',
        hp: 'hp_bonus', mana: 'mana_bonus', dexterity: 'dex_bonus' };

    function heroStatsWith(hero, worn, item, slot, equipment) {
        var out = {};
        var off = [worn];
        if (slot === 'weapon' && item && item.is_double_handed && equipment && equipment.ward) off.push(equipment.ward);
        var keys = Object.keys(HERO_STAT_BONUS);
        for (var k = 0; k < keys.length; k++) {
            var f = HERO_STAT_BONUS[keys[k]];
            var v = Number(hero && hero[keys[k]]) || 0;
            for (var o = 0; o < off.length; o++) if (off[o]) v -= Number(off[o][f]) || 0;
            if (item) v += Number(item[f]) || 0;
            out[keys[k]] = v;
        }
        var wardPct = 0;
        for (var w = 0; w < off.length; w++) if (off[w]) wardPct -= Number(off[w].ward_bonus) || 0;
        if (item) wardPct += Number(item.ward_bonus) || 0;
        out.ward = Math.round((Number(hero && hero.ward) || 0) + wardPct / 100 * out.hp);
        return out;
    }

    // Relative change of XP per hour of fighting, E = p x xp / (seconds + (1 - p) x death_seconds),
    // when the hero's stats go from `before` to `after` against region stats S.
    function gearGain(before, after, S) {
        if (!S || !before || !after) return 0;
        var m = GEAR_MODEL;
        var pow = Math.max(Number(before.attack) || 0, Number(before.magic) || 0);
        var pow2 = Math.max(Number(after.attack) || 0, Number(after.magic) || 0);
        var guard = (Number(before.defense) || 0) + (Number(before.magic_defense) || 0);
        var guard2 = (Number(after.defense) || 0) + (Number(after.magic_defense) || 0);
        var life = (Number(before.hp) || 0) + (Number(before.ward) || 0);
        var life2 = (Number(after.hp) || 0) + (Number(after.ward) || 0);
        if (!(pow > 0 && pow2 > 0 && guard > 0 && guard2 > 0 && life > 0 && life2 > 0)) return 0;
        var seconds2 = S.seconds * Math.pow(pow2 / pow, -m.speed_exp);
        // HP lost per fight: per-turn damage (defense, resistance) times the fight's length (a
        // slower kill gives the monster more turns), against the hero's HP + ward.
        var hpRatio = Math.pow(guard2 / guard, -m.hp_lost_exp) * life / life2 * seconds2 / S.seconds;
        var p2 = Math.max(0, Math.min(1, 1 - (1 - S.p) * Math.pow(hpRatio, m.loss_from_hp)));
        var e = S.p * S.xp / (S.seconds + (1 - S.p) * m.death_seconds);
        var e2 = p2 * S.xp / (seconds2 + (1 - p2) * m.death_seconds);
        return e > 0 ? e2 / e - 1 : 0;
    }

    // How much the next tier counts in the ranking: 0 blend_levels or more before the tier-up,
    // 1 at it; 0.5 when the tier-up level is unknown.
    function blendWeight(level, tier) {
        var up = GEAR_MODEL.tier_levels && GEAR_MODEL.tier_levels[String((Number(tier) || 0) + 1)];
        if (!up) return 0.5;
        return Math.max(0, Math.min(1, 1 - (up - (Number(level) || 0)) / GEAR_MODEL.blend_levels));
    }

    // The item with the stats it would have at level T (gains from its level up to T).
    function itemAtLevel(item, T) {
        var copy = {};
        var k;
        for (k in item) if (Object.prototype.hasOwnProperty.call(item, k)) copy[k] = item[k];
        var steps = upgradePath(item, T);
        for (var i = 0; i < steps.length; i++) {
            var g = steps[i].gain;
            for (k in g) if (Object.prototype.hasOwnProperty.call(g, k)) copy[k + '_bonus'] = (Number(copy[k + '_bonus']) || 0) + g[k];
        }
        copy.level = Math.max(Number(item.level) || 1, Math.min(T, MAX_ITEM_LEVEL));
        return copy;
    }

    var PLAN_BLOCK_ORDER = { material: 1, gold: 1, running: 2, tier: 2, max: 3 };

    // Ranked upgrade rows: per slot, the worn item and each usable spare on its best path
    // (the target level with the best blended gain per gold); see the design's "Choosing".
    function planUpgrades(inventory, equipment, hero, stats, ongoing, opts) {
        var inv = inventory || [];
        var eq = equipment || {};
        var run = ongoing || {};
        var reserve = Number(opts && opts.reserve) || 0;
        var spendable = (Number(hero && hero.gold) || 0) - reserve;
        var w = stats && stats.next ? blendWeight(hero.level, hero.tier) : 0;
        var have = {}, stones = {};
        for (var i = 0; i < inv.length; i++) {
            var it = inv[i];
            if (!it) continue;
            if (it.type === 'material' && it.id) have[it.id] = (have[it.id] || 0) + (Number(it.count) || 0);
            if (it.action_key && WHETSTONE_GOLD[it.action_key]) stones[it.action_key] = (stones[it.action_key] || 0) + (Number(it.count) || 0);
        }
        var cands = upgradeCandidates(inv, eq, hero);
        var rows = [];
        for (var s = 0; s < PLAN_SLOTS.length; s++) {
            var slot = PLAN_SLOTS[s];
            if (slot === 'ward' && eq.weapon && eq.weapon.is_double_handed) continue;
            var worn = cands[slot].worn;
            var wornEff = worn && run[worn.uuid] ? itemAtLevel(worn, run[worn.uuid].to) : worn;
            var base = heroStatsWith(hero, worn, wornEff, slot, eq);
            var list = (worn ? [worn] : []).concat(cands[slot].spares);
            var slotRows = [];
            for (var c = 0; c < list.length; c++) {
                var row = planCandidate(list[c], list[c] === worn, slot, worn, base, hero, eq, stats, w, run, have, stones, spendable);
                if (row) slotRows.push(row);
            }
            slotRows.sort(planOrder);
            markOvertakes(slotRows, worn, run, slot, hero, eq, stats);
            // The best two spares, and the worn item's own row (what to do with it, or why not).
            var wornRow = null, keep = [];
            for (var r = 0; r < slotRows.length; r++) {
                if (worn && slotRows[r].item === worn) wornRow = slotRows[r];
                else if (keep.length < (worn ? 2 : 3)) keep.push(slotRows[r]);
            }
            if (wornRow) keep.push(wornRow);
            else if (slotRows.length > keep.length) keep = slotRows.slice(0, 3);
            rows = rows.concat(keep.sort(planOrder));
        }
        rows.sort(planOrder);
        return rows;
    }

    // The player's rule: a spare is worth upgrading only if it overtakes the worn item at the level
    // the plan takes THAT item to (the worn item keeps climbing too; with Paths Per Slot both
    // upgrade at once), by UPGRADE_WEAR_MARGIN for farming now and for the next tier as a swap
    // needs, while the spare is still at a LOWER level: then it is the better item. Overtaking only
    // at the same or a higher level costs more than taking the worn item there. Sets row.wornTo,
    // row.beatsWornAt (the level, or null: never) and row.spareWorthIt.
    function markOvertakes(slotRows, worn, run, slot, hero, eq, stats) {
        if (!worn) return;
        var wornTo = Number(worn.level) || 1;
        if (run[worn.uuid]) wornTo = Math.max(wornTo, Number(run[worn.uuid].to) || 0);
        for (var w = 0; w < slotRows.length; w++) if (slotRows[w].item === worn) wornTo = Math.max(wornTo, Number(slotRows[w].to) || 0);
        wornTo = Math.min(wornTo, MAX_ITEM_LEVEL);
        var baseT = heroStatsWith(hero, worn, itemAtLevel(worn, wornTo), slot, eq);
        for (var i = 0; i < slotRows.length; i++) {
            var row = slotRows[i];
            if (row.item === worn) continue;
            row.wornTo = wornTo;
            row.beatsWornAt = null;
            for (var L = Number(row.item.level) || 1; L <= MAX_ITEM_LEVEL; L++) {
                var after = heroStatsWith(hero, worn, itemAtLevel(row.item, L), slot, eq);
                var gNow = gearGain(baseT, after, stats && stats.now);
                var gNext = stats && stats.next ? gearGain(baseT, after, stats.next) : gNow;
                if (gNow >= UPGRADE_WEAR_MARGIN && gNext >= UPGRADE_WEAR_MARGIN) { row.beatsWornAt = L; break; }
            }
            row.spareWorthIt = row.beatsWornAt != null && row.beatsWornAt < wornTo;
        }
    }

    function planOrder(a, b) {
        var ka = a.blocked ? PLAN_BLOCK_ORDER[a.blocked.reason] || 3 : 0;
        var kb = b.blocked ? PLAN_BLOCK_ORDER[b.blocked.reason] || 3 : 0;
        return (ka - kb) || (b.ratio - a.ratio);
    }

    function matName(item, id) {
        var mats = item.upgrade_materials || [];
        for (var i = 0; i < mats.length; i++) if (mats[i] && mats[i].material && mats[i].material.id === id) return mats[i].material.name || id;
        return id;
    }

    function planCandidate(item, isWorn, slot, worn, base, hero, eq, stats, w, run, have, stones, spendable) {
        var running = run[item.uuid];
        var from = running ? Number(running.to) || item.level : Number(item.level) || 1;
        var gainAt = function (T) {
            var after = heroStatsWith(hero, worn, itemAtLevel(item, T), slot, eq);
            var now = gearGain(base, after, stats && stats.now);
            var next = gearGain(base, after, stats && stats.next);
            return { now: now, next: next, gain: (1 - w) * now + w * next };
        };
        var overtakesAt = null;
        if (!isWorn) {
            for (var t0 = Number(item.level) || 1; t0 <= MAX_ITEM_LEVEL && overtakesAt == null; t0++) if (gainAt(t0).gain > 0) overtakesAt = t0;
        }
        var row = { slot: slot, item: item, worn: worn, from: from, to: from, steps: [], gold: 0, gainNow: 0, gainNext: 0, gain: 0, ratio: 0,
            wear: false, overtakesAt: overtakesAt, exact: true, blocked: null, note: null, wearNow: null, wearNext: null };
        if (!isWorn) {
            // Gains of wearing it as it is now (Auto Upgrade swaps only if both are positive).
            var cur = gainAt(Number(item.level) || 1);
            row.wearNow = cur.now;
            row.wearNext = stats && stats.next ? cur.next : cur.now;
        }
        if (Number(item.tier) > Number(hero.tier)) row.blocked = { reason: 'tier', text: 'after tier ' + item.tier };
        else if (running) row.blocked = { reason: 'running', text: 'upgrading to +' + running.to };
        else if (from >= MAX_ITEM_LEVEL) row.blocked = { reason: 'max', text: 'at +' + MAX_ITEM_LEVEL };
        if (row.blocked && row.blocked.reason !== 'tier') return isWorn || overtakesAt != null ? row : null;
        var best = null;
        var path = upgradePath(item, MAX_ITEM_LEVEL, { fromLevel: from });
        var cost = 0, gold = 0, used = {};
        for (var p = 0; p < path.length; p++) {
            var st = path[p];
            var stone = st.whetstone && (stones[st.whetstone] || 0) - (used[st.whetstone] || 0) > 0 ? st.whetstone : null;
            st.whetstone = stone;
            if (stone) { used[stone] = (used[stone] || 0) + 1; cost += WHETSTONE_GOLD[stone]; } else { cost += st.gold; gold += st.gold; }
            var g = gainAt(st.to);
            if (g.gain > 0 && (!best || g.gain / Math.max(cost, 1) > best.ratio)) {
                best = { to: st.to, steps: path.slice(0, p + 1), gold: gold, g: g, ratio: g.gain / Math.max(cost, 1) };
            }
        }
        if (!best) return row.blocked ? row : null;
        row.to = best.to; row.steps = best.steps; row.gold = best.gold; row.ratio = best.ratio;
        row.gainNow = best.g.now; row.gainNext = best.g.next; row.gain = best.g.gain;
        row.wear = !isWorn && best.g.gain > 0;
        row.exact = best.steps.every(function (x) { return x.exact; });
        if (row.blocked) return row;
        var first = best.steps[0];
        if (!first.whetstone) {
            var short = Object.keys(first.mats).filter(function (id) { return (have[id] || 0) < first.mats[id]; });
            if (short.length) {
                row.blocked = { reason: 'material', text: 'needs ' + short.map(function (id) { return first.mats[id] + ' ' + matName(item, id) + ' (have ' + (have[id] || 0) + ')'; }).join(', ') };
            } else if (first.gold > spendable) {
                row.blocked = { reason: 'gold', text: 'below the gold reserve (' + formatNumber(first.gold) + ' gold needed)' };
            }
        }
        var need = {};
        best.steps.forEach(function (x) { if (!x.whetstone) Object.keys(x.mats).forEach(function (id) { need[id] = (need[id] || 0) + x.mats[id]; }); });
        var later = Object.keys(need).filter(function (id) { return (have[id] || 0) < need[id]; });
        if (later.length && !row.blocked) row.note = 'later steps need ' + later.map(function (id) { return (need[id] - (have[id] || 0)) + ' more ' + matName(item, id); }).join(', ');
        return row;
    }

    // Running upgrades as last seen at a Blacksmith (opening one collects finished upgrades):
    // { <uuid>: {to, from, readyAt, before: {<bonus>: n}, gold, orns, minutes, name, place, shop} }.
    var UPGRADES_ONGOING_KEY = 'gigaUpgradesOngoing';
    var upgradePlanCache = null;

    function bonusSnapshot(item) {
        var out = {};
        for (var k in item) if (Object.prototype.hasOwnProperty.call(item, k) && /_bonus$/.test(k) && typeof item[k] === 'number') out[k] = item[k];
        return out;
    }

    function upgradeLogRow(name, place, from, to, gain, gold, orns, minutes, via, now) {
        battleLogAdd({ type: 'upgrade', ts: now, name: name, place: place, from: from, to: to, gain: gain, gold: gold, orns: orns, minutes: minutes, via: via });
    }

    function noteSmithState(smith, now) {
        if (!smith) return;
        var known = readStored(UPGRADES_ONGOING_KEY) || {};
        var changed = false;
        var shop = smith.shop && smith.shop.uuid || null;
        var finished = Array.isArray(smith.finishedUpgrades) ? smith.finishedUpgrades : [];
        var done = {};
        for (var f = 0; f < finished.length; f++) {
            var fit = finished[f] && (finished[f].item || finished[f]);
            var k = fit && known[fit.uuid];
            if (!k) continue;
            // The card stays until dismissed: once this step's next one is running, the old card
            // (a lower level) must not be taken for it.
            var flevel = Number(finished[f].level) || Number(fit.level) || 0;
            if (k.to && flevel && flevel !== Number(k.to)) continue;
            done[fit.uuid] = true;
            var after = bonusSnapshot(fit), gain = {};
            var keys = Object.keys(after).concat(Object.keys(k.before || {}));
            for (var j = 0; j < keys.length; j++) {
                var d = (after[keys[j]] || 0) - ((k.before || {})[keys[j]] || 0);
                if (d) gain[keys[j].replace(/_bonus$/, '')] = d;
            }
            upgradeLogRow(fit.name, fit.place || k.place, k.from, Number(finished[f].level) || k.to, gain, k.gold, k.orns, k.minutes, 'blacksmith', now);
            delete known[fit.uuid];
            changed = true;
        }
        var ongoing = smith.ongoingUpgrades;
        if (Array.isArray(ongoing)) {
            var seen = {};
            for (var o = 0; o < ongoing.length; o++) {
                var it = ongoing[o] && (ongoing[o].item || ongoing[o]);
                if (!it || !it.uuid) continue;
                seen[it.uuid] = true;
                var to = Number(ongoing[o].level) || (Number(it.level) || 0) + 1;
                var ready = now + (Number(ongoing[o].time_left) || 0) * 60000;
                var have = known[it.uuid];
                if (!have || have.to !== to) {
                    var lvl = Number(it.level) || to - 1;
                    known[it.uuid] = { to: to, from: lvl < to ? lvl : to - 1, readyAt: ready, before: bonusSnapshot(it), gold: Number(it.upgrade_cost_gold) || null,
                        orns: Number(it.upgrade_cost_orns) || null, minutes: Number(it.upgrade_cost_time) || null, name: it.name, place: it.place, shop: shop };
                    changed = true;
                } else if (Math.abs((have.readyAt || 0) - ready) > 120000) {
                    have.readyAt = ready;
                    changed = true;
                }
            }
            // Gone from this Blacksmith without finishing here: collected elsewhere or cancelled.
            for (var u in known) {
                if (Object.prototype.hasOwnProperty.call(known, u) && known[u].shop === shop && shop && !seen[u] && !done[u]) { delete known[u]; changed = true; }
            }
        }
        if (changed) { writeStored(UPGRADES_ONGOING_KEY, known); upgradePlanCache = null; }
    }

    // The first step of a plan row: a whetstone (anywhere) or a Blacksmith step (one must be open).
    function doUpgradeStep(row) {
        var done = function (ok, message) { return Promise.resolve({ ok: ok, message: message }); };
        if (!row || row.blocked) return done(false, row && row.blocked ? row.blocked.text : 'Nothing to do');
        var step = row.steps && row.steps[0];
        var item = row.item;
        if (!step || !item) return done(false, 'Nothing to do');
        if (step.whetstone) {
            var bridge = window.gigaQuestBridge;
            if (!bridge || typeof bridge.post !== 'function') return done(false, 'The game is not ready yet');
            return fetchInventory().then(function (inv) {
                var stone = (inv || []).filter(function (x) { return x && x.action_key === step.whetstone && Number(x.count) > 0; })[0];
                if (!stone) return { ok: false, message: 'No whetstone left' };
                return bridge.post(String(window.SERVER_URI || '') + '/api/player/', { type_id: stone.id, action: 'item', target_uuid: item.uuid }).then(function (res) {
                    if (!res || res.success === false) return { ok: false, message: (res && res.message) || 'The game refused the whetstone' };
                    upgradeLogRow(item.name, item.place, step.from, step.to, step.gain, 0, 0, 0, 'whetstone', Date.now());
                    upgradePlanCache = null;
                    return { ok: true, message: item.name + ' → +' + step.to + ' (whetstone)' };
                }, function () { return { ok: false, message: 'Request failed' }; });
            });
        }
        var smith = window.gigaSmith;
        if (!smith || typeof smith.gigaUpgrade !== 'function') return done(false, 'Open a Blacksmith for this step');
        try {
            if (typeof smith.canUpgrade === 'function' && smith.canUpgrade(item) === false) return done(false, 'The Blacksmith cannot upgrade it now');
        } catch (e) { /* the game's check failed: let the server decide */ }
        return new Promise(function (resolve) {
            smith.gigaUpgrade(item.uuid, function (ok, data) {
                if (!ok) { resolve({ ok: false, message: (data && data.message) || 'The game refused the upgrade' }); return; }
                var known = readStored(UPGRADES_ONGOING_KEY) || {};
                known[item.uuid] = { to: step.to, from: step.from, readyAt: Date.now() + (Number(step.minutes) || 0) * 60000, before: bonusSnapshot(item),
                    gold: step.gold, orns: step.orns, minutes: step.minutes, name: item.name, place: item.place, shop: smith.shop && smith.shop.uuid || null };
                writeStored(UPGRADES_ONGOING_KEY, known);
                upgradePlanCache = null;
                resolve({ ok: true, message: item.name + ' → +' + step.to + ' started' });
            });
        });
    }

    // Everything the plan needs, read fresh at most once a minute.
    // In town the map (and its regions) is gone: use the regions last seen on the map, so trips
    // judge gear by the hero's real fights, not the "no data" estimate (seen live: swaps for magic).
    var planRegionsSeen = null;
    var PLAN_REGIONS_KEY = 'gigaPlanRegions';
    function loadUpgradePlan() {
        if (upgradePlanCache && Date.now() - upgradePlanCache.at < 60000) return Promise.resolve(upgradePlanCache.data);
        var api = window.gigaSceneApi;
        var regions = [];
        try {
            if (api && typeof api.regions === 'function') {
                regions = (api.regions() || []).map(function (r) {
                    return { uuid: r.uuid, tier: r.tier, bounds: typeof api.regionBounds === 'function' ? api.regionBounds(r.uuid) || [] : [] };
                });
            }
        } catch (e) { regions = []; }
        if (regions.length) {
            if (!planRegionsSeen || planRegionsSeen.length !== regions.length) writeStored(PLAN_REGIONS_KEY, regions);
            planRegionsSeen = regions;
        } else {
            regions = planRegionsSeen || readStored(PLAN_REGIONS_KEY) || [];
        }
        return Promise.all([fetchInventory(), battleLogRecent(7)]).then(function (got) {
            var inv = got[0];
            if (!inv) return null;
            var hero = {};
            var src = [window.currentUser || {}, liveHero() || {}];
            for (var s = 0; s < src.length; s++) for (var k in src[s]) if (Object.prototype.hasOwnProperty.call(src[s], k) && src[s][k] != null) hero[k] = src[s][k];
            var worn = hero.equipment || {};
            var eq = {};
            for (var slot in worn) {
                if (!Object.prototype.hasOwnProperty.call(worn, slot) || !worn[slot]) continue;
                var full = null;
                for (var i = 0; i < inv.length && !full; i++) if (inv[i] && inv[i].uuid === worn[slot].uuid) full = inv[i];
                eq[slot] = full || worn[slot];
            }
            var ongoing = readStored(UPGRADES_ONGOING_KEY) || {};
            var stats = regionStats(got[1], regions, Number(hero.tier) || 0);
            var data = { rows: planUpgrades(inv, eq, hero, stats, ongoing, { reserve: Number(window.homeGoldReserve) || 0 }),
                stats: stats, ongoing: ongoing, tier: Number(hero.tier) || 0, checkedAt: Date.now(), inventory: inv, equipment: eq, hero: hero };
            upgradePlanCache = { at: Date.now(), data: data };
            notePlanProtected(data.rows);
            return data;
        });
    }

    var PLAN_SLOT_NAMES = { weapon: 'Weapon', ward: 'Off-hand', head: 'Head', torso: 'Body', legs: 'Legs' };

    function shortGold(v) {
        v = Number(v) || 0;
        if (v >= 1e6) return (Math.round(v / 1e4) / 100) + 'M';
        if (v >= 1e3) return Math.round(v / 1e3) + 'k';
        return String(v);
    }

    function planPct(g) {
        return (g >= 0 ? '+' : '') + (Math.round(g * 1000) / 10).toFixed(1) + '%';
    }

    function planTime(steps) {
        var mins = 0;
        for (var i = 0; i < steps.length; i++) {
            if (steps[i].whetstone) continue;
            if (steps[i].minutes == null) return 'time unknown';
            mins += steps[i].minutes;
        }
        if (!mins) return 'instant';
        return mins < 60 ? mins + ' min' : Math.round(mins / 6) / 10 + ' h';
    }

    function planHeadline(row) {
        if (!row.steps.length) return PLAN_SLOT_NAMES[row.slot] + ': ' + row.item.name + ' +' + row.from;
        return PLAN_SLOT_NAMES[row.slot] + ': ' + row.item.name + ' +' + row.from + ' → +' + row.to + (row.wear ? ', then wear it' : '') +
            ' · ' + shortGold(row.gold) + ' gold · ' + planTime(row.steps);
    }

    function planDetail(row, tier, next) {
        if (!row.steps.length) return '';
        var parts = [];
        if (row.worn && row.wornTo != null) {
            var vs = 'worn ' + row.worn.name + ' +' + row.wornTo;
            parts.push(row.beatsWornAt == null ? 'never overtakes ' + vs + ': not upgraded automatically'
                : row.beatsWornAt < row.wornTo ? 'overtakes ' + vs + ' at +' + row.beatsWornAt
                    : 'overtakes ' + vs + ' only at +' + row.beatsWornAt + ': not upgraded automatically');
        } else if (row.wear && row.overtakesAt && row.worn) parts.push('overtakes worn ' + row.worn.name + ' at +' + row.overtakesAt);
        var gains = 'now ' + planPct(row.gainNow) + (next ? ', tier ' + (tier + 1) + ' ' + planPct(row.gainNext) + (next.estimated ? ' (estimated)' : '') : '');
        parts.push(gains + ' · ' + (row.exact ? 'exact' : 'projected') + (row.note ? ' · ' + row.note : ''));
        return parts.join('; ');
    }

    function planDetailText(row, tier, next) { return planDetail(row, tier, next); }

    function planRowElement(row, label, data, rerender) {
        var el = upgradeEl('div', null, 'giga-up-row');
        el.appendChild(upgradeEl('strong', label + planHeadline(row)));
        var detail = planDetail(row, data.tier, data.stats.next);
        if (detail) el.appendChild(upgradeEl('span', detail, 'giga-up-info'));
        if (row.blocked) el.appendChild(upgradeEl('span', row.blocked.text, 'giga-up-info'));
        else {
            el.appendChild(upgradeButton('Do next step', function () {
                doUpgradeStep(row).then(function (res) {
                    notify(res.message);
                    upgradePlanCache = null;
                    if (rerender) rerender();
                });
            }));
        }
        return el;
    }

    // "HH:MM" of a timestamp; empty where Date cannot be constructed (the test harness).
    function clockTime(ms) {
        try {
            var d = new Date(ms);
            return ('0' + d.getHours()).slice(-2) + ':' + ('0' + d.getMinutes()).slice(-2);
        } catch (e) { return ''; }
    }

    function planRunningText(ongoing) {
        var list = [];
        for (var u in ongoing) {
            if (!Object.prototype.hasOwnProperty.call(ongoing, u)) continue;
            var o = ongoing[u];
            var left = (Number(o.readyAt) || 0) - Date.now();
            list.push((o.name || u) + ' → +' + o.to + ' (' + (left > 0 ? Math.max(1, Math.round(left / 3600000)) + ' h' : 'ready, open a Blacksmith') + ')');
        }
        return list.length ? 'Running at the Blacksmith: ' + list.join(', ') : 'Running upgrades: none known (updated at each Blacksmith visit)';
    }

    // The Upgrades section: the ranked plan with a Do next step button per row.
    function renderUpgradePlan(box) {
        box.replaceChildren();
        box.appendChild(upgradeEl('p', 'Planning...', 'giga-qh-hint'));
        loadUpgradePlan().then(function (data) {
            box.replaceChildren();
            if (!data) { box.appendChild(upgradeEl('p', 'Could not read the inventory', 'giga-qh-hint')); return; }
            if (!data.rows.length) box.appendChild(upgradeEl('p', 'No upgrade worth it right now.', 'giga-qh-hint'));
            for (var i = 0; i < data.rows.length; i++) box.appendChild(planRowElement(data.rows[i], (i + 1) + '. ', data, function () { renderUpgradePlan(box); }));
            box.appendChild(upgradeEl('p', planRunningText(data.ongoing), 'giga-qh-hint'));
            box.appendChild(upgradeEl('p', 'Checked ' + clockTime(data.checkedAt) +
                (data.stats.now.estimated ? ' · few fights logged here yet: gains are estimated' : ''), 'giga-qh-hint'));
        }).catch(function () {
            box.replaceChildren();
            box.appendChild(upgradeEl('p', 'Could not plan upgrades', 'giga-qh-hint'));
        });
    }

    /* ---- Auto Upgrade --------------------------------------------------- */
    // Carries out the Upgrade Planner's plan within the player's rules (design phase 2):
    // whetstones anywhere, Blacksmith trips for the rest, dismantling spares for a missing
    // material, and wearing an upgraded spare once it beats the worn item.
    var UPGRADE_MIN_VALUE = 0.002;       // blended gain per 1M gold of cost
    var UPGRADE_WEAR_MARGIN = 0.01;      // a swap must gain 1% (now and next tier)
    var UPGRADE_SWAP_COOLDOWN_MS = 6 * 3600000;
    var UPGRADE_SWAPS_KEY = 'gigaUpgradeSwaps';
    var DISMANTLE_DAY_MAX = 20;
    var UPGRADE_SPEND_KEY = 'gigaUpgradeSpend';

    function planCost(row) {
        var c = 0;
        for (var i = 0; i < row.steps.length; i++) c += row.steps[i].whetstone ? WHETSTONE_GOLD[row.steps[i].whetstone] || 0 : Number(row.steps[i].gold) || 0;
        return c;
    }

    function planValue(row, extraCost) {
        return (Number(row.gain) || 0) / Math.max(1, planCost(row) + (Number(extraCost) || 0)) * 1e6;
    }

    // What to do now with the plan's rows: whetstone steps (keeping the last few stones),
    // Blacksmith steps within the daily budget and above the gold reserve, rows short only of a
    // material (to dismantle for), and spares that already beat the worn item (to wear).
    function chooseUpgradeActions(rows, ctx) {
        var out = { stones: [], smith: [], dismantleFor: [], equip: [] };
        var spent = 0;
        // At most ctx.perSlot paths per slot (Paths Per Slot, default 1: only the best; rows come
        // best first), counting spares already upgrading there: a running row ranks low, so the
        // next-best item of the same slot would otherwise be started too (seen live: two hoods,
        // two robes). The worn item upgrading does not count.
        var perSlot = Math.max(1, Math.floor(Number(ctx.perSlot) || 1));
        var taken = {};
        var busy = ctx.busySlots || {};
        for (var bs in busy) if (Object.prototype.hasOwnProperty.call(busy, bs) && busy[bs]) taken[bs] = Number(busy[bs]) || 1;
        var runningRows = {};
        for (var b = 0; b < (rows || []).length; b++) {
            var rb = rows[b];
            if (rb && rb.blocked && rb.blocked.reason === 'running' && !(rb.worn && rb.item && rb.item.uuid === rb.worn.uuid)) runningRows[rb.slot] = (runningRows[rb.slot] || 0) + 1;
        }
        for (var rs in runningRows) if (Object.prototype.hasOwnProperty.call(runningRows, rs)) taken[rs] = Math.max(taken[rs] || 0, runningRows[rs]);
        var slotFull = function (slot) { return (taken[slot] || 0) >= perSlot; };
        var take = function (slot) { taken[slot] = (taken[slot] || 0) + 1; };
        var stonesLeft = {};
        var worn = {}; // at most one spare worn per slot: the best (rows come best first)
        var matLeft = {}; // material stock left after the steps picked so far
        var keys = Object.keys(ctx.stones || {});
        for (var k = 0; k < keys.length; k++) stonesLeft[keys[k]] = ctx.stones[keys[k]];
        for (var i = 0; i < (rows || []).length; i++) {
            var r = rows[i];
            // Wear a spare only when it already beats the worn item for farming now AND for the
            // next tier by at least UPGRADE_WEAR_MARGIN (the blend alone could swap a stronger
            // weapon for a weaker one on the strength of an estimate), never on guessed fight data,
            // at most one swap per check (the totals are stale until the player refreshes) and
            // not in a slot swapped in the last UPGRADE_SWAP_COOLDOWN_MS (no flip-flopping).
            var swapped = ctx.swappedAt && Number(ctx.swappedAt[r.slot]) || 0;
            if (r.wear && r.overtakesAt != null && r.overtakesAt <= (Number(r.item.level) || 1) && r.from === (Number(r.item.level) || 1) &&
                r.wearNow != null && r.wearNow >= UPGRADE_WEAR_MARGIN && r.wearNext >= UPGRADE_WEAR_MARGIN && !worn[r.slot] && !out.equip.length &&
                !ctx.estimated && !(swapped && (Number(ctx.now) || 0) - swapped < UPGRADE_SWAP_COOLDOWN_MS) &&
                (!r.blocked || r.blocked.reason !== 'running') && !(r.blocked && r.blocked.reason === 'tier')) { out.equip.push(r); worn[r.slot] = true; }
            if (!r.steps || !r.steps.length || planValue(r) < UPGRADE_MIN_VALUE || slotFull(r.slot)) continue;
            // A spare that does not overtake the worn item (at its planned level) while still below
            // that level is not upgraded (false: checked and not; undefined: no worn item to beat).
            if (r.spareWorthIt === false && r.worn && r.item && r.item.uuid !== r.worn.uuid) continue;
            var first = r.steps[0];
            if (r.blocked) {
                if (r.blocked.reason === 'material' && (ctx.gold - spent - first.gold >= ctx.reserve) && spent + first.gold <= ctx.budgetLeft) {
                    out.dismantleFor.push(r);
                    take(r.slot);
                }
                continue;
            }
            if (first.whetstone) {
                if ((stonesLeft[first.whetstone] || 0) > (Number(ctx.keepStones) || 0)) {
                    stonesLeft[first.whetstone]--;
                    out.stones.push(r);
                    take(r.slot);
                }
                continue;
            }
            if (spent + first.gold > ctx.budgetLeft || ctx.gold - spent - first.gold < ctx.reserve) continue;
            // Materials: one stock for every step of this trip, and a spare never digs into what
            // the worn items' next steps need (the worn item itself may use its own reserve).
            if (ctx.materials) {
                var isWorn = !!(r.worn && r.item && r.worn.uuid === r.item.uuid);
                var needs = first.mats || {}, fits = true;
                for (var mid in needs) {
                    if (!Object.prototype.hasOwnProperty.call(needs, mid)) continue;
                    var keepFor = isWorn ? 0 : Number((ctx.wornNeeds || {})[mid]) || 0;
                    if ((matLeft[mid] != null ? matLeft[mid] : Number(ctx.materials[mid]) || 0) - needs[mid] < keepFor) fits = false;
                }
                if (!fits) continue;
                for (var mu in needs) {
                    if (!Object.prototype.hasOwnProperty.call(needs, mu)) continue;
                    matLeft[mu] = (matLeft[mu] != null ? matLeft[mu] : Number(ctx.materials[mu]) || 0) - needs[mu];
                }
            }
            spent += first.gold;
            out.smith.push(r);
            take(r.slot);
        }
        return out;
    }

    function notePlanProtected(rows) {
        var p = {};
        for (var i = 0; i < (rows || []).length; i++) if (rows[i] && rows[i].item && rows[i].item.uuid) p[rows[i].item.uuid] = true;
        var before = JSON.stringify(planProtected || readStored(PLAN_PROTECTED_KEY) || {});
        planProtected = p;
        if (JSON.stringify(p) !== before) writeStored(PLAN_PROTECTED_KEY, p);
        return p;
    }

    function saleValue(item) {
        return Math.floor((Number(item && item.price_gold) || 0) / 4);
    }

    function weakerThan(s, item) {
        return (s.tier || 0) < (item.tier || 0) ||
            ((s.tier || 0) === (item.tier || 0) && qualityRank(s) < qualityRank(item) && (s.level || 0) <= (item.level || 0));
    }

    // Spares to dismantle for the first step of `row` (short of one material). The items' sale
    // value counts as part of the step's cost; a kind never dismantled goes one item at a time.
    function pickDismantle(inventory, row, protect, yields, ctx) {
        var first = row.steps[0];
        var item = row.item;
        var inv = inventory || [];
        var res = { items: [], gives: 0, saleValue: 0, ok: false, reason: '' };
        var have = {};
        for (var h = 0; h < inv.length; h++) if (inv[h] && inv[h].type === 'material' && inv[h].id) have[inv[h].id] = (have[inv[h].id] || 0) + (Number(inv[h].count) || 0);
        var shortId = null, short = 0;
        var need = first.mats || {};
        for (var id in need) {
            if (!Object.prototype.hasOwnProperty.call(need, id)) continue;
            var miss = need[id] - (have[id] || 0);
            if (miss > 0) { if (shortId) { res.reason = 'short of more than one material'; return res; } shortId = id; short = miss; }
        }
        if (!shortId) { res.ok = true; return res; }
        var keep = protect || {};
        var sources = inv.filter(function (s) {
            if (!s || s.uuid === item.uuid || keep[s.uuid] || s.locked || (s.type !== 'weapon' && s.type !== 'armor')) return false;
            if (qualityRank(s) >= QUALITY_RANK.ornate || !weakerThan(s, item)) return false;
            var own = Array.isArray(s.upgrade_materials) && s.upgrade_materials[0] && s.upgrade_materials[0].material;
            if (!own || own.id !== shortId) return false;
            var learned = yields && yields[s.base_name || s.name];
            return !(learned && learned.broken);
        });
        sources.sort(function (a, b) { return ((a.tier || 0) - (b.tier || 0)) || (qualityRank(a) - qualityRank(b)) || ((a.level || 0) - (b.level || 0)) || (saleValue(a) - saleValue(b)); });
        for (var i = 0; i < sources.length && res.gives < short; i++) {
            var learnedYield = yields && yields[sources[i].base_name || sources[i].name];
            if (!learnedYield || !(Number(learnedYield[shortId]) > 0)) {
                // A kind never dismantled: learn what it gives from one item first.
                res.items = [sources[i]];
                res.gives = 0;
                res.saleValue = saleValue(sources[i]);
                res.reason = 'learning what ' + (sources[i].base_name || sources[i].name) + ' gives';
                return res;
            }
            res.items.push(sources[i]);
            res.gives += Number(learnedYield[shortId]);
            res.saleValue += saleValue(sources[i]);
        }
        if (res.gives < short) { res.reason = 'not enough spares'; return res; }
        if ((Number(ctx && ctx.dismantledToday) || 0) + res.items.length > DISMANTLE_DAY_MAX) { res.reason = 'daily limit'; return res; }
        // Destroying items is spending: their sale value counts against the value rule and the
        // daily budget together with the step's gold.
        var budget = ctx && ctx.budgetLeft != null ? Number(ctx.budgetLeft) : Infinity;
        if (planValue(row, res.saleValue) < UPGRADE_MIN_VALUE || first.gold + res.saleValue > budget) {
            res.reason = 'the spares are worth ' + shortGold(res.saleValue) + ' gold sold';
            return res;
        }
        res.ok = true;
        return res;
    }

    // Dismantles the items one by one, checking the material count after each; learns yields
    // and logs each as a Battle Log row. Stops at the first surprise.
    function dismantleItems(items, materialId) {
        var bridge = window.gigaQuestBridge;
        var gained = 0;
        if (!bridge || typeof bridge.post !== 'function') return Promise.resolve({ gained: 0, stopped: 'no bridge' });
        var count = function () { return fetchInventory().then(function (inv) { return inv ? materialCount(inv, materialId) : null; }); };
        var chain = count();
        var stopped = null;
        items.forEach(function (it) {
            chain = chain.then(function (before) {
                if (stopped || before == null) { stopped = stopped || 'inventory unreadable'; return before; }
                return bridge.post(String(window.SERVER_URI || '') + '/api/inventory/', { uuid: it.uuid, quantity: 1, action: 'dismantle' }).then(function (res) {
                    if (!res || res.success === false) { stopped = 'the game refused to dismantle ' + it.name; return before; }
                    return count().then(function (after) {
                        var got = after == null ? 0 : after - before;
                        var yields = readStored(DISMANTLE_YIELDS_KEY) || {};
                        var key = it.base_name || it.name;
                        if (got > 0) {
                            var learned = yields[key] || {};
                            learned[materialId] = got;
                            yields[key] = learned;
                            gained += got;
                        } else {
                            yields[key] = { broken: true };
                            stopped = it.name + ' gave none of the material';
                        }
                        writeStored(DISMANTLE_YIELDS_KEY, yields);
                        battleLogAdd({ type: 'dismantle', ts: Date.now(), name: it.name, place: it.place, tier: it.tier, quality: it.quality_id,
                            level: it.level, sale: saleValue(it), material: materialId, gave: got });
                        return after;
                    });
                }, function () { stopped = 'request failed'; return before; });
            });
        });
        return chain.then(function () { upgradePlanCache = null; return { gained: gained, stopped: stopped }; });
    }

    // ---- the check and the trip ----
    var UPGRADE_TRIP_PHASE_MS = 60000;
    var UPGRADE_TICK_MS = 5000;
    var upgradeState = { lastCheck: 0, lastLevel: null, lastTier: null, failedTrips: 0, halted: false, busy: false, trip: null, tripDue: false, last: '' };
    var upgradeTimer = null;

    function autoUpgradeState() { return upgradeState; }

    function upgradeSpend(now) {
        var day = Math.floor(now / 86400000);
        var s = readStored(UPGRADE_SPEND_KEY);
        if (!s || s.day !== day) s = { day: day, gold: 0, dismantled: 0 };
        return s;
    }

    function addUpgradeSpend(now, gold, dismantled) {
        var s = upgradeSpend(now);
        s.gold += Number(gold) || 0;
        s.dismantled += Number(dismantled) || 0;
        writeStored(UPGRADE_SPEND_KEY, s);
    }

    function upgradeContext(data, now) {
        var stones = {};
        var inv = data.inventory || [];
        for (var i = 0; i < inv.length; i++) if (inv[i] && inv[i].action_key && WHETSTONE_GOLD[inv[i].action_key]) stones[inv[i].action_key] = (stones[inv[i].action_key] || 0) + (Number(inv[i].count) || 0);
        // Materials held, and what each worn item's next step needs (kept for it: design rule).
        var materials = {}, wornNeeds = {};
        for (var mi = 0; mi < inv.length; mi++) if (inv[mi] && inv[mi].type === 'material' && inv[mi].id) materials[inv[mi].id] = (materials[inv[mi].id] || 0) + (Number(inv[mi].count) || 0);
        var eqw = data.equipment || {};
        for (var ws = 0; ws < PLAN_SLOTS.length; ws++) {
            var wit = eqw[PLAN_SLOTS[ws]];
            var wmats = wit && Array.isArray(wit.upgrade_materials) ? wit.upgrade_materials : [];
            if (!wit || !wit.upgradable || (Number(wit.level) || 0) >= MAX_ITEM_LEVEL) continue;
            for (var wm = 0; wm < wmats.length; wm++) {
                var wid = wmats[wm] && wmats[wm].material && wmats[wm].material.id;
                if (wid) wornNeeds[wid] = (wornNeeds[wid] || 0) + (Number(wmats[wm].amount) || 0);
            }
        }
        var spend = upgradeSpend(now);
        // Slots with a spare (not the worn item) upgrading: the plan is mid-path there.
        var busySlots = {};
        var ongoing = data.ongoing || {};
        for (var u in ongoing) {
            if (!Object.prototype.hasOwnProperty.call(ongoing, u) || !ongoing[u] || !ongoing[u].place) continue;
            var wornThere = (data.equipment || {})[ongoing[u].place];
            if (!(wornThere && wornThere.uuid === u)) busySlots[ongoing[u].place] = (busySlots[ongoing[u].place] || 0) + 1;
        }
        return { gold: Number(data.hero.gold) || 0, reserve: Number(window.homeGoldReserve) || 0, budgetLeft: Math.max(0, (Number(window.upgradeDailyBudget) || 0) - spend.gold),
            stones: stones, keepStones: Number(window.upgradeKeepStones) || 0, now: now, dismantledToday: spend.dismantled, busySlots: busySlots,
            swappedAt: readStored(UPGRADE_SWAPS_KEY) || {}, estimated: !!(data.stats && data.stats.now && data.stats.now.estimated),
            materials: materials, wornNeeds: wornNeeds, perSlot: Number(window.upgradePerSlot) || 1 };
    }
    function upgradeContextFor(data, now) { return upgradeContext(data, now); }

    // Wear `item` in `place` with the equip screen's request; the local copies follow, the game is
    // asked to refresh the player (fresh totals), and the swap is remembered and logged with why.
    function equipItem(place, item, row) {
        var bridge = window.gigaQuestBridge;
        if (!bridge || typeof bridge.post !== 'function') return Promise.resolve(false);
        return bridge.post(String(window.SERVER_URI || '') + '/api/equip/', { place: place, item_id: item.uuid, type: 'world' }).then(function (res) {
            if (!res || res.success === false) return false;
            var heroes = [window.currentUser, liveHero()];
            for (var i = 0; i < heroes.length; i++) if (heroes[i] && heroes[i].equipment) heroes[i].equipment[place] = item;
            var swaps = readStored(UPGRADE_SWAPS_KEY) || {};
            swaps[place] = Date.now();
            writeStored(UPGRADE_SWAPS_KEY, swaps);
            battleLogAdd({ type: 'equip', ts: Date.now(), place: place, name: item.name, level: item.level, via: 'auto-upgrade',
                replaces: row && row.worn ? row.worn.name : null, replaces_level: row && row.worn ? row.worn.level : null,
                gain_now: row ? row.wearNow : null, gain_next: row ? row.wearNext : null });
            try { if (typeof bridge.refreshPlayer === 'function') bridge.refreshPlayer(); } catch (e) { /* ignore */ }
            upgradePlanCache = null;
            return true;
        }, function () { return false; });
    }

    function runSequential(list, fn) {
        var chain = Promise.resolve();
        var out = [];
        list.forEach(function (x) { chain = chain.then(function () { return fn(x); }).then(function (r) { if (r) out.push(r); }); });
        return chain.then(function () { return out; });
    }

    function readyUpgrades(now) {
        var ongoing = readStored(UPGRADES_ONGOING_KEY) || {};
        for (var u in ongoing) if (Object.prototype.hasOwnProperty.call(ongoing, u) && Number(ongoing[u].readyAt) <= now) return true;
        return false;
    }

    // One check: whetstones, dismantling and wearing better gear at once; says whether a
    // Blacksmith trip is due (steps to start, or finished upgrades to collect).
    function upgradeCheck(now) {
        upgradePlanCache = null;
        return loadUpgradePlan().then(function (data) {
            if (!data) return { did: [], trip: false, notReady: true };
            var ctx = upgradeContext(data, now);
            var acts = chooseUpgradeActions(data.rows, ctx);
            var did = [];
            return runSequential(acts.stones, function (row) {
                return doUpgradeStep(row).then(function (r) { return r.ok ? r.message : null; });
            }).then(function (msgs) {
                did = did.concat(msgs);
                if (!window.autoDismantle || !acts.dismantleFor.length) return null;
                var yields = readStored(DISMANTLE_YIELDS_KEY) || {};
                var protect = protectedUuids(data.equipment);
                var row = acts.dismantleFor[0];
                var pick = pickDismantle(data.inventory, row, protect, yields, ctx);
                var learning = !pick.ok && pick.items.length === 1 && /^learning/.test(pick.reason);
                if (!pick.ok && !learning) { upgradeState.last = row.item.name + ': not dismantling (' + pick.reason + ')'; return null; }
                if (!pick.items.length) return null;
                var matId = pick.items[0].upgrade_materials[0].material.id;
                return dismantleItems(pick.items, matId).then(function (r) {
                    addUpgradeSpend(now, pick.saleValue, pick.items.length);
                    did.push('Dismantled ' + pick.items.length + ' spare' + (pick.items.length === 1 ? '' : 's') + ' → ' + r.gained + ' ' +
                        pick.items[0].upgrade_materials[0].material.name + ' for ' + row.item.name + (r.stopped ? ' (stopped: ' + r.stopped + ')' : ''));
                });
            }).then(function () {
                if (window.autoEquip || !acts.equip.length) return [];
                return runSequential(acts.equip, function (row) {
                    return equipItem(row.slot, row.item, row).then(function (ok) {
                        return ok ? 'Wearing ' + row.item.name + (row.worn ? ' (beats ' + row.worn.name + ')' : '') : null;
                    });
                });
            }).then(function (worn) {
                did = did.concat(worn || []);
                for (var i = 0; i < did.length; i++) notify(did[i]);
                // Smith steps decided on this plan; the trip re-plans at the Blacksmith.
                var again = acts.smith.length > 0 || readyUpgrades(now);
                if (!again && acts.dismantleFor.length && did.some(function (d) { return /^Dismantled/.test(d); })) again = true;
                return { did: did, trip: again };
            });
        });
    }

    function upgradeNextCheckAt() {
        var hero = window.currentUser || {};
        if (!upgradeState.lastCheck) return 0; // first check right after switching it on or a reload
        if (upgradeState.lastLevel != null && (hero.level !== upgradeState.lastLevel || hero.tier !== upgradeState.lastTier)) return 0;
        var next = upgradeState.lastCheck + Math.max(1, Number(window.upgradeCheckHours) || 6) * 3600000;
        var ongoing = readStored(UPGRADES_ONGOING_KEY) || {};
        var ready = [];
        for (var u in ongoing) {
            if (!Object.prototype.hasOwnProperty.call(ongoing, u)) continue;
            var at = Number(ongoing[u].readyAt) || 0;
            if (at > upgradeState.lastCheck) ready.push(at);
        }
        ready.sort(function (a, b) { return a - b; });
        if (ready.length) {
            // Upgrades finishing close together are collected on one trip: wait for the last
            // one that finishes within 10 minutes of the one before it.
            var at2 = ready[0];
            for (var k = 1; k < ready.length && ready[k] - at2 <= 10 * 60000; k++) at2 = ready[k];
            if (at2 < next) next = at2;
        }
        return next;
    }

    function upgradeTripCanStart(now) {
        return !window.inBattle && !window.gigaRefillActive && !window.gigaTourActive && !window.gigaDungeonActive &&
            !(window.autoQuest && !questIsIdle(now)) && !isFishingScene();
    }

    function startUpgradeTrip(now) {
        upgradeState.trip = { phase: 'start', at: now, entered: false, busy: false };
        window.gigaRefillActive = true;
        notify('Upgrade trip to the Blacksmith');
    }

    function setTripPhase(phase, now) {
        upgradeState.trip.phase = phase;
        upgradeState.trip.at = now;
    }

    function endUpgradeTrip(failed, message) {
        var trip = upgradeState.trip;
        upgradeState.trip = null;
        window.gigaRefillActive = false;
        if (trip && trip.entered && window.gigaTownApi && typeof window.gigaTownApi.leave === 'function') {
            try { window.gigaTownApi.leave(); } catch (e) { /* ignore */ }
        }
        if (failed) {
            upgradeState.failedTrips += 1;
            if (upgradeState.failedTrips >= 2) {
                upgradeState.halted = true;
                notify('Auto Upgrade stopped after two failed trips; switch it off and on to retry');
                return;
            }
        } else {
            upgradeState.failedTrips = 0;
        }
        if (message) notify(message);
    }

    function advanceUpgradeTrip(now) {
        var trip = upgradeState.trip;
        if (!trip || trip.busy) return;
        if (now - trip.at > UPGRADE_TRIP_PHASE_MS) { endUpgradeTrip(true, 'Upgrade trip timed out'); return; }
        var townApi = window.gigaTownApi;
        var scene = window.gigaSceneApi;
        switch (trip.phase) {
            case 'start':
                if (townApi) {
                    if (townApi.uuid && townApi.uuid() === 'home') { setTripPhase('wait-town', now); break; }
                    if (typeof townApi.leave === 'function') townApi.leave();
                    break;
                }
                if (!scene || typeof scene.enterTown !== 'function') { endUpgradeTrip(true, 'Upgrade trip: the map is not ready'); break; }
                var ok = false;
                try { ok = scene.enterTown('home') !== false; } catch (e) { ok = false; }
                if (!ok) { endUpgradeTrip(true, 'Upgrade trip: could not enter the home town'); break; }
                trip.entered = true;
                setTripPhase('wait-town', now);
                break;
            case 'wait-town':
                if (townApi && townApi.uuid && townApi.uuid() === 'home' && (!townApi.loaded || townApi.loaded())) setTripPhase('open-smith', now);
                break;
            case 'open-smith': {
                var shops = (townApi && townApi.shops && townApi.shops()) || [];
                var smith = shops.filter(function (s) { return s && s.shop_type === 1; })[0];
                if (!smith || typeof townApi.openShop !== 'function') { endUpgradeTrip(true, 'Upgrade trip: no Blacksmith in the home town'); break; }
                try { townApi.openShop(smith); } catch (e) { endUpgradeTrip(true, 'Upgrade trip: could not open the Blacksmith'); break; }
                setTripPhase('wait-smith', now);
                break;
            }
            case 'wait-smith':
                if (window.gigaSmith && typeof window.gigaSmith.gigaUpgrade === 'function') setTripPhase('work', now);
                break;
            case 'work':
                trip.busy = true;
                upgradeState.last = '';
                try { noteSmithState(window.gigaSmith, now); } catch (e) { /* ignore */ }
                upgradePlanCache = null;
                loadUpgradePlan().then(function (data) {
                    if (!data) return [];
                    var acts = chooseUpgradeActions(data.rows, upgradeContext(data, now));
                    var refused = [];
                    return runSequential(acts.smith, function (row) {
                        return doUpgradeStep(row).then(function (r) {
                            if (r.ok) addUpgradeSpend(now, row.steps[0].gold, 0);
                            else refused.push(row.item.name + ': ' + r.message);
                            return r.ok ? r.message : null;
                        });
                    }).then(function (msgs) {
                        if (refused.length) {
                            upgradeState.last = 'refused at the Blacksmith: ' + refused.join('; ');
                            battleLogAdd({ type: 'upgrade-refused', ts: Date.now(), items: refused });
                        }
                        if (window.autoEquip || !acts.equip.length) return msgs;
                        return runSequential(acts.equip, function (row) {
                            return equipItem(row.slot, row.item, row).then(function (ok) { return ok ? 'Wearing ' + row.item.name : null; });
                        }).then(function (w) { return msgs.concat(w); });
                    });
                }).then(function (msgs) {
                    for (var i = 0; i < msgs.length; i++) notify(msgs[i]);
                    if (!/^refused/.test(upgradeState.last || '')) upgradeState.last = msgs.length ? 'trip: ' + msgs.length + ' step' + (msgs.length === 1 ? '' : 's') + ' started' : 'trip: nothing started';
                    trip.busy = false;
                    setTripPhase('leave', Date.now());
                }, function () {
                    trip.busy = false;
                    endUpgradeTrip(true, 'Upgrade trip: planning at the Blacksmith failed');
                });
                break;
            case 'leave':
                if (window.gigaTownApi && typeof window.gigaTownApi.leave === 'function') window.gigaTownApi.leave();
                trip.entered = false;
                setTripPhase('wait-world', now);
                break;
            case 'wait-world':
                if (!window.gigaTownApi) endUpgradeTrip(false, null);
                break;
            default:
                endUpgradeTrip(true, 'Upgrade trip failed');
        }
    }

    // One tick: advance a running trip, or run the check when it is due.
    function performAutoUpgrade(now) {
        if (!window.autoUpgrade || upgradeState.halted) return;
        if (upgradeState.trip) { advanceUpgradeTrip(now); return; }
        // A trip found due while a fight (or other work) was running: start it once that ends.
        if (upgradeState.tripDue) {
            if (upgradeTripCanStart(now)) { upgradeState.tripDue = false; startUpgradeTrip(now); }
            return;
        }
        if (upgradeState.busy || now < upgradeNextCheckAt() || now < (upgradeState.retryAt || 0)) return;
        if (!upgradeTripCanStart(now)) return;
        var hero = window.currentUser || {};
        upgradeState.busy = true;
        upgradeState.lastCheck = now;
        upgradeState.lastLevel = hero.level;
        upgradeState.lastTier = hero.tier;
        upgradeCheck(now).then(function (res) {
            upgradeState.busy = false;
            if (res.notReady) {
                // The game could not answer yet (just after a reload): not a check; try again soon.
                upgradeState.lastCheck = 0;
                upgradeState.retryAt = now + 30000;
                return;
            }
            upgradeState.last = res.did.length ? res.did[res.did.length - 1] : (res.trip ? 'Blacksmith steps due' : 'nothing worth it');
            if (res.trip) {
                if (upgradeTripCanStart(Date.now())) startUpgradeTrip(Date.now());
                else upgradeState.tripDue = true;
            }
        }, function () { upgradeState.busy = false; upgradeState.lastCheck = 0; upgradeState.retryAt = now + 30000; });
    }

    function autoUpgradeTick() {
        if (!window.autoUpgrade) { upgradeTimer = null; return; }
        try { performAutoUpgrade(Date.now()); } catch (e) { console.warn('[GigaQuickHacks] autoUpgrade error:', e); }
        upgradeTimer = setTimeout(autoUpgradeTick, UPGRADE_TICK_MS);
    }

    function autoUpgradeStatusText(now) {
        var spend = upgradeSpend(now);
        var money = 'spent today ' + shortGold(spend.gold) + ' of ' + shortGold(window.upgradeDailyBudget) + (spend.dismantled ? ', ' + spend.dismantled + ' dismantled' : '');
        if (!window.autoUpgrade) return 'Auto Upgrade: off · ' + money;
        if (upgradeState.halted) return 'Auto Upgrade: stopped after two failed trips (switch it off and on) · ' + money;
        if (upgradeState.trip) return 'Auto Upgrade: on a Blacksmith trip · ' + money;
        if (upgradeState.busy) return 'Auto Upgrade: checking · ' + money;
        var next = upgradeNextCheckAt();
        return 'Auto Upgrade: next check ' + (next <= now ? 'now' : clockTime(next)) + ' · ' + money + (upgradeState.last ? ' · last: ' + upgradeState.last : '');
    }

    function syncAutoUpgrade() {
        if (window.autoUpgrade && !upgradeTimer) {
            upgradeState.halted = false;
            upgradeState.failedTrips = 0;
            autoUpgradeTick();
        }
        if (!window.autoUpgrade) {
            if (upgradeTimer) { clearTimeout(upgradeTimer); upgradeTimer = null; }
            upgradeState.tripDue = false;
            if (upgradeState.trip) endUpgradeTrip(false, null);
        }
    }

    /* ---- Auto Junk ------------------------------------------------------ */
    // Marks weak spare gear as junk with the game's bulk "junk" request, and sells all junk with
    // the shop's own "Sell junk" whenever a shop is open (potion refill trips, tours, the player).
    // Kept: equipped/loadout/locked items, ornate or better, gear only one tier below the hero
    // unless it is poor, and a few spares per upgrade material an equipped item needs (Quick Upgrade).
    var AUTO_JUNK_TICK_MS = 5000;
    var AUTO_JUNK_SCAN_MS = 5 * 60000;
    var AUTO_JUNK_BATCH = 50;
    var JUNK_KEEP_SOURCES = 6;
    var junkTimer = null;
    var junkScanAt = -Infinity;
    var junkBusy = false;
    var junkMarkedSinceSale = 1; // junk may be left from an earlier session: sell at the first shop
    var junkSoldShop = null;

    function chooseJunk(inventory, equipment, heroTier) {
        var keep = protectedUuids(equipment);
        var needed = {};
        var worn = [];
        for (var i = 0; i < inventory.length; i++) if (inventory[i] && keep[inventory[i].uuid]) worn.push(inventory[i]);
        for (var w = 0; w < worn.length; w++) {
            var req = worn[w].upgrade_materials && worn[w].upgrade_materials[0];
            if (req && req.material && req.material.id) needed[req.material.id] = JUNK_KEEP_SOURCES;
        }
        var spares = inventory.filter(function (it) {
            return it && (it.type === 'weapon' || it.type === 'armor') && !keep[it.uuid] && !it.locked && !it.junk;
        });
        // Keep the strongest spares that dismantle into a needed upgrade material.
        spares.sort(function (a, b) { return (b.tier - a.tier) || (qualityRank(b) - qualityRank(a)) || ((b.level || 0) - (a.level || 0)); });
        var out = [];
        for (var s = 0; s < spares.length; s++) {
            var it = spares[s];
            var own = it.upgrade_materials && it.upgrade_materials[0] && it.upgrade_materials[0].material;
            if (own && needed[own.id] > 0) { needed[own.id]--; continue; }
            if (qualityRank(it) >= QUALITY_RANK.ornate) continue;
            var tier = Number(it.tier) || 0;
            var weak = tier <= heroTier - 2 || (tier < heroTier && qualityRank(it) < QUALITY_RANK.standard);
            if (weak) out.push(it);
        }
        return out;
    }

    function performAutoJunk(now) {
        if (junkBusy) return;
        var bridge = window.gigaQuestBridge;
        if (!bridge || typeof bridge.post !== 'function') return;
        // Sell first: a shop is open and junk was marked since the last sale (or never sold here).
        var market = window.gigaMarket;
        var shopUuid = market && market.shop && market.shop.uuid;
        if (!shopUuid) junkSoldShop = null;
        else if (junkSoldShop !== shopUuid && junkMarkedSinceSale > 0 && !market.loading && bridge.endpoints && bridge.endpoints.shopkeeper) {
            junkSoldShop = shopUuid;
            junkBusy = true;
            bridge.post(bridge.endpoints.shopkeeper, { action: 'sell-junk', uuid: shopUuid }).then(function (res) {
                junkBusy = false;
                if (res && res.success) {
                    junkMarkedSinceSale = 0;
                    notify(res.message || 'Sold junk');
                }
            }, function () { junkBusy = false; });
            return;
        }
        if (window.inBattle || now - junkScanAt < AUTO_JUNK_SCAN_MS) return;
        junkScanAt = now;
        junkBusy = true;
        fetchInventory().then(function (inventory) {
            var picks = inventory ? chooseJunk(inventory, (window.currentUser && window.currentUser.equipment) || {}, questHeroTier()) : [];
            if (!picks.length) { junkBusy = false; return; }
            var batch = picks.slice(0, AUTO_JUNK_BATCH).map(function (p) { return { uuid: p.uuid }; });
            bridge.post(String(window.SERVER_URI || '') + '/api/item/', { action: 'junk', data: JSON.stringify(batch) }).then(function (res) {
                junkBusy = false;
                if (res && res.success) {
                    junkMarkedSinceSale += batch.length;
                    junkSoldShop = null;
                    if (picks.length > batch.length) junkScanAt = -Infinity; // more next tick
                }
            }, function () { junkBusy = false; });
        }, function () { junkBusy = false; });
    }

    function autoJunkTick() {
        if (!window.autoJunk) { junkTimer = null; return; }
        try { performAutoJunk(Date.now()); } catch (e) { console.warn('[GigaQuickHacks] autoJunk error:', e); }
        junkTimer = setTimeout(autoJunkTick, AUTO_JUNK_TICK_MS);
    }

    function syncAutoJunk() {
        if (window.autoJunk && !junkTimer) { junkScanAt = -Infinity; autoJunkTick(); }
        if (!window.autoJunk && junkTimer) { clearTimeout(junkTimer); junkTimer = null; }
    }

    /* ---- Daily upkeep: Astral Tree, Claim Rewards, Auto Class Upgrade --- */
    // One slow loop for things the game offers in menus: spend Astralseeds on a chosen Astral Tree
    // branch, claim finished rewards (event ranks and loot bags, discovery tiers, archpath rewards),
    // and buy the next class once the hero qualifies. Each part runs every UPKEEP_EVERY_MS at most.
    var UPKEEP_TICK_MS = 5000;
    var UPKEEP_EVERY_MS = 10 * 60000;
    var LOOT_BAG_LAST_CALL_S = 2 * 3600; // event loot bags: open what is there this close to the end
    var UPKEEP_REFUSED_MS = 60 * 60000;
    var UPKEEP_MAX_UNLOCKS = 20;
    var UPKEEP_JOB_TIMEOUT_MS = 2 * 60000;
    var ASTRAL_SETTLE_MS = 15000;
    var upkeepTimer = null;
    var upkeepBusy = false;
    var upkeepNext = { astral: 0, claim: 0, job: 0, build: 0, guild: 0, houses: 0 };

    function apiUrl(path) { return String(window.SERVER_URI || '') + '/api/' + path; }

    function pickAstralNode(nodes, counts, branch) {
        var best = null;
        var keys = Object.keys(nodes || {});
        for (var i = 0; i < keys.length; i++) {
            var n = nodes[keys[i]];
            if (!n || !n.available || n.unlocked || !n.cost_item) continue;
            if ((counts[n.cost_item.uuid] || 0) < (Number(n.cost_item_amount) || 1)) continue;
            if (branch !== 'any' && n.title !== branch) continue;
            if (!best || (n.dist || 0) < (best.dist || 0)) best = n;
        }
        return best;
    }

    function pickNextJob(jobs, hero) {
        var best = null;
        var current = String(hero && hero.job || '');
        for (var i = 0; i < (jobs || []).length; i++) {
            var j = jobs[i];
            if (!j || j.owned || !j.available || !current) continue;
            if ((Number(j.required_level) || 0) > (Number(hero.level) || 0)) continue;
            var req = String(j.required_classes || '').split(/,\s*|\s+or\s+/).map(function (s) { return s.replace(/^or\s+/, '').trim(); });
            if (req.indexOf(current) === -1) continue;
            if (!best || (j.tier || 0) > (best.tier || 0)) best = j;
        }
        return best;
    }

    function upkeepAstral(bridge, now) {
        upkeepNext.astral = now + UPKEEP_EVERY_MS;
        var branch = window.astralBranch;
        var unlocked = [];
        var step = function (left) {
            return Promise.all([bridge.get(apiUrl('astraltree/'), {}), fetchInventory()]).then(function (got) {
                var nodes = got[0] && got[0].result && got[0].result.nodes;
                var counts = {};
                (got[1] || []).forEach(function (it) { if (it && it.id) counts[it.id] = (counts[it.id] || 0) + (Number(it.count) || 0); });
                var pick = left > 0 && nodes ? pickAstralNode(nodes, counts, branch) : null;
                if (!pick) return;
                return bridge.post(apiUrl('astraltree/'), { uuid: pick.uuid, action: 'unlock' }).then(function (res) {
                    if (!res || !res.success) return;
                    unlocked.push(pick.name || pick.uuid);
                    return step(left - 1);
                });
            });
        };
        return step(UPKEEP_MAX_UNLOCKS).then(function () {
            if (unlocked.length) notify('Astral Tree: unlocked ' + unlocked.join(', '));
        });
    }

    function upkeepClaim(bridge, now) {
        upkeepNext.claim = now + UPKEEP_EVERY_MS;
        var claimed = 0;
        var post = function (path, params) {
            return bridge.post(apiUrl(path), params).then(function (r) { if (r && r.success) claimed++; }, function () {});
        };
        var chain = Promise.resolve();
        var add = function (fn) { chain = chain.then(fn, fn); };
        // Goals: the Goals screen loads with a POST, and that request is what hands out the rewards
        // of satisfied goals ("completed" in the answer).
        add(function () {
            return bridge.post(apiUrl('goals/'), {}).then(function (r) {
                var done = (r && r.result && r.result.completed) || [];
                claimed += Array.isArray(done) ? done.length : 0;
            }, function () {});
        });
        add(function () {
            return bridge.get(apiUrl('eventhub/'), {}).then(function (r) {
                var res = (r && r.result) || {};
                var events = [].concat(res.primary_events || [], res.nonprimary_events || [], res.events || []);
                var seen = {};
                var jobs = Promise.resolve();
                events.forEach(function (ev) {
                    if (!ev || !ev.uuid || seen[ev.uuid] || ev.is_active === false) return;
                    seen[ev.uuid] = true;
                    var rewards = ev.rank && Array.isArray(ev.rank.rewards) ? ev.rank.rewards : [];
                    rewards.forEach(function (rw) {
                        if (rw && rw.id && rw.available && !rw.unlocked) jobs = jobs.then(function () { return post('eventhub/', { action: 'event-reward', uuid: ev.uuid, reward: rw.id }); });
                    });
                    // The bag opens from 5% on ("A Little Joy") but pays more the fuller it is: open it
                    // full, or with whatever it holds in the event's last LOOT_BAG_LAST_CALL_S.
                    var bag = ev.loot_bag;
                    var bagReady = bag && bag.can_open && (bag.full || (bag.max_treats > 0 && bag.treats >= bag.max_treats) ||
                        (Number(ev.expires) > 0 && Number(ev.expires) < LOOT_BAG_LAST_CALL_S));
                    if (bagReady) jobs = jobs.then(function () { return post('eventhub/', { action: 'open-loot-bag', uuid: ev.uuid }); });
                });
                return jobs;
            });
        });
        add(function () {
            return bridge.get(apiUrl('quests/discovery/'), {}).then(function (r) {
                var tiers = (r && r.result && r.result.can_claim_reward_for_tiers) || {};
                var jobs = Promise.resolve();
                Object.keys(tiers).forEach(function (t) {
                    if (tiers[t] === true) jobs = jobs.then(function () { return post('quests/discovery/', { action: 'claim', tier: Number(t) }); });
                });
                return jobs;
            });
        });
        add(function () {
            return bridge.get(apiUrl('context/'), {}).then(function (r) {
                var paths = (r && r.result && r.result.archpaths) || [];
                var jobs = Promise.resolve();
                // The Citadel's offering: the Citadel screen shows Claim while its inventory holds
                // the offering (context gift_available is something else, the client never reads it).
                if (bridge.endpoints && bridge.endpoints.shopkeeper) {
                    jobs = jobs.then(function () {
                        return homeBuildings(bridge).then(function (list) {
                            var citadel = (list || []).filter(function (bd) { return bd && bd.shop_type === 16; })[0];
                            if (!citadel) return;
                            return bridge.get(bridge.endpoints.shopkeeper, { uuid: citadel.uuid }).then(function (c) {
                                var offer = c && c.result && c.result.inventory;
                                if (!Array.isArray(offer) || !offer.length) return;
                                return bridge.post(bridge.endpoints.shopkeeper, { action: 'claim-gift', uuid: citadel.uuid }).then(function (g) { if (g && g.success) claimed++; }, function () {});
                            });
                        });
                    }, function () {});
                }
                paths.forEach(function (uuid) {
                    jobs = jobs.then(function () {
                        return bridge.get(apiUrl('archpaths/'), { uuid: uuid }).then(function (a) {
                            var res = (a && a.result) || {};
                            var inner = Promise.resolve();
                            (res.steps || []).forEach(function (s) {
                                if (s && s.type === 'reward' && s.enabled && !s.completed) inner = inner.then(function () { return post('archpaths/', { action: 'reward', uuid: uuid, quest_id: s.uuid }); });
                            });
                            if (res.path && res.path.is_complete && !res.path.is_finished) inner = inner.then(function () { return post('archpaths/', { action: 'finalreward', uuid: uuid }); });
                            return inner;
                        });
                    });
                });
                return jobs;
            });
        });
        return chain.then(function () { if (claimed) notify('Claimed ' + claimed + ' reward' + (claimed === 1 ? '' : 's')); });
    }

    var jobWaitNotified = null;

    function upkeepJob(bridge, now) {
        upkeepNext.job = now + UPKEEP_EVERY_MS;
        return bridge.get(apiUrl('me/job/'), {}).then(function (r) {
            var hero = window.currentUser || {};
            var next = pickNextJob(r && r.jobs, hero);
            if (!next) return;
            // Classes cost orns: asking without them only earns a red "Insufficient orns".
            var cost = Number(next.cost);
            if (cost > 0 && typeof hero.orns === 'number' && hero.orns < cost) {
                if (jobWaitNotified !== next.id) {
                    jobWaitNotified = next.id;
                    notify('Next class ' + next.name + ' at ' + formatNumber(cost) + ' orns (' + formatNumber(hero.orns) + ' now)');
                }
                return;
            }
            return bridge.post(apiUrl('me/job/'), { job_id: next.id }).then(function (res) {
                if (res && res.success) {
                    notify('Class upgraded to ' + next.name);
                    if (typeof bridge.optimizeEquipment === 'function') bridge.optimizeEquipment();
                } else {
                    upkeepNext.job = Date.now() + UPKEEP_REFUSED_MS;
                    notify(next.name + ': ' + ((res && res.message) || 'not bought'));
                }
            });
        });
    }

    // Origin Town builder: the building a story "build" hint wants (any affordable price), else a
    // building that costs nothing. One trip: teleport into Origin Town, build, leave again.
    // Develop Origin Town (opts.develop) also builds the next useful building not built yet
    // (DEVELOP_ORDER) whose gold price leaves the gold reserve untouched, and with nothing to
    // build upgrades the buildings (UPGRADE_ORDER first) from anywhere on the map.
    var BUILD_TRIP_TIMEOUT_MS = 20000;
    var buildTrip = null; // { item, phase: 'enter'|'build'|'leave', at, entered }
    // Citadel, Residence, Town Hall, Blacksmith, Bestiary, Herbalist, Grand Market, Trading Post,
    // Jeweller, Refinery, Appraiser, Spelunking Guild, Wayvessel, Blades of Finesse.
    var DEVELOP_ORDER = [16, 20, 15, 1, 2, 17, 40, 24, 11, 13, 22, 33, 18, 32];
    // Citadel (offering chance), Residence (quests, income), Shop (stock), Town Hall; then the rest,
    // the Home (keep_type 23) last.
    var UPGRADE_ORDER = [16, 20, 0, 15];
    var DEVELOP_MAX_UPGRADES = 10;
    var DEVELOP_REFUSED_MS = 24 * 3600000;
    var buildRefused = {}; // shop_type -> when the town refused to build it

    // Gold, orns and the building materials held (inventory stacks by icon; names are localized).
    function homeWallet(hero, bag) {
        var w = { gold: Number(hero && hero.gold) || 0, orns: Number(hero && hero.orns) || 0, wood: 0, stone: 0, hide: 0, runestone: 0 };
        (bag || []).forEach(function (it) {
            var m = it && /(?:^|\/)materials\/(wood|stone|hide|runestone)\.png$/.exec(String(it.icon || ''));
            if (m) w[m[1]] += Number(it.count) || 0;
        });
        return w;
    }

    // The reserve is a fixed amount of gold (a share of the current gold would shrink after every
    // purchase and let a long run spend nearly everything).
    function spendableGold(gold, reserve) {
        return (Number(gold) || 0) - Math.max(0, Number(reserve) || 0);
    }

    function pickBuildable(catalog, metaHints, wallet, opts) {
        opts = opts || {};
        var wanted = {};
        (metaHints || []).forEach(function (h) {
            var m = h && h.req_key === 'build' && h.req_meta_hint;
            var a = m && m.cls_key === 'build' && m.amount;
            if (a && !(Number(a.num_acquired) >= Number(a.num_required))) wanted[a.thing] = true;
        });
        var affordable = function (b, goldCap) {
            var price = b.price || {};
            return Object.keys(price).every(function (k) {
                var have = k === 'gold' && goldCap != null ? goldCap : Number(wallet[k]);
                return !(Number(price[k]) > 0) || have >= Number(price[k]);
            });
        };
        var free = function (b) {
            var price = b.price || {};
            return Object.keys(price).every(function (k) { return !(Number(price[k]) > 0); });
        };
        var list = (catalog || []).filter(function (b) { return b && b.id && affordable(b); });
        for (var i = 0; i < list.length; i++) if (wanted[list[i].shop_type]) return list[i];
        for (var j = 0; j < list.length; j++) if (free(list[j])) return list[j];
        if (!opts.develop) return null;
        var cap = spendableGold(wallet.gold, opts.reserve);
        var built = opts.built || {}, refused = opts.refused || {};
        for (var o = 0; o < DEVELOP_ORDER.length; o++) {
            var type = DEVELOP_ORDER[o];
            if (built[type] || refused[type]) continue;
            for (var c = 0; c < list.length; c++) {
                if (list[c].type === 'building' && list[c].shop_type === type && affordable(list[c], cap)) return list[c];
            }
        }
        return null;
    }

    // Origin Town's buildings (townState), readable from anywhere: [{uuid, shop_type | keep_type}].
    function homeBuildings(bridge) {
        if (!bridge.endpoints || !bridge.endpoints.towns || typeof bridge.post !== 'function') return Promise.resolve(null);
        return bridge.post(bridge.endpoints.towns, { town_uuid: 'home' }).then(function (r) {
            return r && r.result && Array.isArray(r.result.buildings) ? r.result.buildings : null;
        }, function () { return null; });
    }

    function upgradeRank(bd) {
        var t = bd.shop_type != null ? bd.shop_type : bd.keep_type;
        var i = UPGRADE_ORDER.indexOf(t);
        return i !== -1 ? i : (t === 23 ? 999 : 100);
    }

    // Which building gets the next level: UPGRADE_ORDER buildings below level 10 first, then every
    // other building below 10, lowest level first (the Home last), and only then levels past 10
    // (the Grand Market goes to 100 at 100k x level: seen live, it took 10 -> 46 while six buildings
    // sat at level 1). info: {uuid: {level, max, cost}}.
    function nextHomeUpgrade(buildings, info) {
        var best = null, bestKey = null;
        for (var i = 0; i < buildings.length; i++) {
            var bd = buildings[i], s = bd && info[bd.uuid];
            if (!s || !(s.level < s.max) || !(s.cost > 0)) continue;
            var rank = upgradeRank(bd);
            var key = [s.level >= 10 ? 2 : (rank < 100 ? 0 : rank === 999 ? 1.5 : 1), s.level >= 10 || rank >= 100 ? s.level : 0, rank, s.cost];
            var better = !bestKey;
            for (var k = 0; !better && k < key.length; k++) {
                if (key[k] !== bestKey[k]) { better = key[k] < bestKey[k]; break; }
            }
            if (better) { best = bd; bestKey = key; }
        }
        return best;
    }

    // One level at a time (nextHomeUpgrade), at most DEVELOP_MAX_UPGRADES per run; a next level that
    // would cut into the gold reserve stops the run (it saves for it).
    function upgradeHomeBuildings(bridge, buildings) {
        var list = buildings.filter(function (bd) { return bd && bd.uuid; });
        var info = {};
        var done = {};
        var read = function (bd) {
            return bridge.get(bridge.endpoints.shopkeeper, { uuid: bd.uuid }).then(function (r) {
                var s = r && r.result;
                info[bd.uuid] = s && s.upgradable ? { level: Number(s.level) || 0, max: Number(s.maximum_level || 10), cost: Number(s.upgrade_cost), name: String(s.name || bd.name || bd.uuid).replace(/^.*'s /, '') } : null;
            }, function () { info[bd.uuid] = null; });
        };
        var chain = Promise.resolve();
        list.forEach(function (bd) { chain = chain.then(function () { return read(bd); }); });
        var step = function (left) {
            if (left <= 0) return Promise.resolve();
            var bd = nextHomeUpgrade(list, info);
            if (!bd) return Promise.resolve();
            var s = info[bd.uuid];
            var hero = window.currentUser || {};
            if (s.cost > spendableGold(hero.gold, window.homeGoldReserve)) return Promise.resolve();
            return bridge.post(apiUrl('shops/'), { uuid: bd.uuid, action: 'upgrade' }).then(function (res) {
                if (!res || res.success === false) { info[bd.uuid] = null; return step(left); }
                // The game's own upgrade button lowers the hero's gold the same way.
                hero.gold = (Number(hero.gold) || 0) - s.cost;
                var live = liveHero();
                if (live && live !== hero) live.gold = (Number(live.gold) || 0) - s.cost;
                done[s.name] = s.level + 1;
                return read(bd).then(function () { return step(left - 1); });
            }, function () { info[bd.uuid] = null; return step(left); });
        };
        return chain.then(function () { return step(DEVELOP_MAX_UPGRADES); }).then(function () {
            var names = Object.keys(done);
            if (names.length) notify('Origin Town: upgraded ' + names.map(function (n) { return n + ' to ' + done[n]; }).join(', '));
        });
    }

    function upkeepBuild(bridge, now) {
        upkeepNext.build = now + UPKEEP_EVERY_MS;
        if (window.gigaRefillActive || window.gigaTourActive) { upkeepNext.build = now + 60000; return Promise.resolve(); }
        var develop = !!window.autoDevelopHome;
        return Promise.all([bridge.get(apiUrl('build/'), {}), fetchInventory(), develop ? homeBuildings(bridge) : null]).then(function (got) {
            var hero = window.currentUser || {};
            var store = bridge.storyStore || {};
            var buildings = got[2];
            var built = {};
            (buildings || []).forEach(function (bd) { if (bd && bd.shop_type != null) built[bd.shop_type] = true; });
            var refused = {};
            Object.keys(buildRefused).forEach(function (k) { if (Date.now() - buildRefused[k] < DEVELOP_REFUSED_MS) refused[k] = true; });
            var item = pickBuildable(got[0] && got[0].result, store.metaHints, homeWallet(hero, got[1]),
                { develop: develop && !!buildings, built: built, refused: refused, reserve: window.homeGoldReserve });
            if (item) { buildTrip = { item: item, phase: 'enter', at: Date.now(), entered: false }; return; }
            if (develop && buildings) return upgradeHomeBuildings(bridge, buildings);
        });
    }

    function performBuildTrip(now) {
        var trip = buildTrip;
        var townApi = window.gigaTownApi;
        var inHome = townApi && typeof townApi.uuid === 'function' && townApi.uuid() === 'home' &&
            (typeof townApi.loaded !== 'function' || townApi.loaded());
        if (trip.phase === 'enter') {
            if (inHome) { trip.phase = 'build'; trip.at = now; return; }
            if (window.inBattle || window.gigaRefillActive || window.gigaTourActive) { trip.at = now; return; }
            if (now - trip.at > BUILD_TRIP_TIMEOUT_MS) { buildTrip = null; notify('Origin Town did not open; building later'); return; }
            if (!trip.entered && !townApi && window.gigaSceneApi && typeof window.gigaSceneApi.enterTown === 'function') {
                trip.entered = true;
                window.gigaSceneApi.enterTown('home');
            }
            return;
        }
        if (trip.phase === 'build') {
            if (!inHome || typeof townApi.build !== 'function') { buildTrip = null; return; }
            trip.phase = 'wait';
            trip.at = now;
            townApi.build(trip.item.id, trip.item.type, function (ok, data) {
                notify(ok ? 'Built ' + trip.item.name + ' in Origin Town' : 'Could not build ' + trip.item.name + ((data && data.message) ? ': ' + data.message : ''));
                if (!ok) {
                    upkeepNext.build = Date.now() + (window.autoDevelopHome ? 60000 : UPKEEP_REFUSED_MS);
                    buildRefused[trip.item.shop_type] = Date.now(); // Develop tries the next building
                }
                trip.ok = ok;
                trip.phase = 'leave';
                trip.at = Date.now();
            });
            return;
        }
        if (trip.phase === 'wait' && now - trip.at > BUILD_TRIP_TIMEOUT_MS) trip.phase = 'leave'; // no answer
        if (trip.phase === 'leave') {
            if (trip.entered && townApi && typeof townApi.leave === 'function') townApi.leave();
            buildTrip = null;
            // Develop builds the next one soon after a success instead of in 10 minutes.
            upkeepNext.build = trip.ok && window.autoDevelopHome ? now + 60000 : Math.max(upkeepNext.build, now + 5000);
        }
    }

    // Guild Quests: Adventurer's Guild kill quests of the hero's tier and the tier below are taken
    // from the boards (the board answers from anywhere), finished ones are turned in, and one with
    // no progress for GUILD_STALE_MS is abandoned so its slot can take a doable quest.
    var GUILD_MAX_QUESTS = 8;
    var GUILD_STALE_MS = 12 * 3600000;
    var GUILD_PROGRESS_KEY = 'gigaGuildProgress';
    var guildQuestRegions = {}; // region uuid -> open guild quest kill tasks living there
    var GUILD_HUNT_EVERY_MS = 60 * 60000;
    var GUILD_HUNT_MS = 10 * 60000;
    var GUILD_HUNT_MAX_KINDS = 6;
    var guildHunt = null;   // { until, types: {typeId: name} }
    var guildHuntNext = 0;
    var GUILD_HUNT_NEXT_KEY = 'gigaGuildHuntNext';
    var bossCache = {};     // monster type -> true/false (codex is_boss)

    var levelCache = {};   // monster type -> highest level it spawns at (codex level_range)
    var tierCache = {};    // monster type -> codex tier

    function monsterIsBoss(bridge, typeId) {
        if (bossCache[typeId] != null) return Promise.resolve(bossCache[typeId]);
        if (!bridge.endpoints.codex) return Promise.resolve(false);
        return bridge.get(bridge.endpoints.codex, { entry: typeId }).then(function (r) {
            var e = r && Array.isArray(r.result) ? r.result[0] : null;
            bossCache[typeId] = !!(e && (e.is_boss || e.superboss));
            var range = e && Array.isArray(e.level_range) ? e.level_range.map(Number).filter(function (n) { return n > 0; }) : [];
            if (range.length) levelCache[typeId] = Math.max.apply(null, range);
            if (e && typeof e.tier === 'number') tierCache[typeId] = e.tier;
            return bossCache[typeId];
        }, function () { return false; });
    }

    // A monster of a tier 2+ below the hero's, or spawning only 60+ levels below him: hunting it
    // means its regions, full of weak monsters (seen live: a hunt for a T4 Drake took the tier-7
    // hero to lv 8-40 monsters for 10 minutes at a tenth of the usual XP).
    function monsterTooLow(typeId) {
        var u = window.currentUser || {};
        var hero = Number(u.level) || 0, heroTier = Number(u.tier) || 0;
        if (heroTier && typeof tierCache[typeId] === 'number' && tierCache[typeId] < heroTier - 1) return true;
        var top = levelCache[typeId];
        return !!(hero && top && top - hero <= LEVEL_LOW_GAP);
    }

    function questHasBoss(bridge, quest) {
        var ids = (quest.tasks || []).filter(function (t) { return t && t.key === 'monsters' && t.subject_id; }).map(function (t) { return t.subject_id; });
        return Promise.all(ids.map(function (id) { return monsterIsBoss(bridge, id); })).then(function (flags) { return flags.indexOf(true) !== -1; });
    }

    function pickGuildAccepts(board, heroTier, slots) {
        if (!(slots > 0)) return [];
        var losing = losingNameSet() || {};
        return guildQuestActions(board, heroTier).filter(function (a) {
            return a.action === 'accept' && !(a.quest.tasks || []).some(function (t) {
                return t && t.key === 'monsters' && losing[killTaskMonster(t)];
            });
        }).map(function (a) { return a.quest; }).slice(0, slots);
    }

    function questProgressSum(q) {
        var sum = 0;
        (q.tasks || []).forEach(function (t) { sum += Number(t.done != null ? t.done : (t.progress || [])[0]) || 0; });
        return sum;
    }

    function upkeepGuild(bridge, now) {
        upkeepNext.guild = now + UPKEEP_EVERY_MS;
        if (!bridge.endpoints || !bridge.endpoints.guild || !bridge.endpoints.tracker) return Promise.resolve();
        var took = 0, turned = 0, dropped = 0;
        var huntMsg = '';
        var tier = questHeroTier();
        return bridge.post(bridge.endpoints.tracker, { action: 'sync' }).then(function (sync) {
            var quests = parseTrackedQuests(sync, null).filter(function (q) { return /guild/i.test(String(q.typeId || '')) || /Adventurer's Guild/.test(String(q.name || '')); });
            var seen = readStored(GUILD_PROGRESS_KEY) || {};
            var next = {};
            var chain = Promise.resolve();
            var open = 0;
            quests.forEach(function (q) {
                if (q.allComplete && q.canComplete) {
                    chain = chain.then(function () {
                        return bridge.post(bridge.endpoints.tracker, { action: 'complete', uuid: q.uuid, type_id: q.typeId }).then(function (r) { if (r && r.success !== false) { turned++; window.gigaSessionStats.quests++; } });
                    });
                    return;
                }
                var sum = questProgressSum(q);
                var was = seen[q.uuid];
                var since = was && was.sum === sum ? was.at : now;
                next[q.uuid] = { sum: sum, at: since };
                if (now - since >= GUILD_STALE_MS) {
                    chain = chain.then(function () {
                        return bridge.post(bridge.endpoints.tracker, { action: 'abandon', uuid: q.uuid }).then(function (r) { if (r && r.success !== false) dropped++; });
                    });
                    delete next[q.uuid];
                    return;
                }
                open++;
            });
            writeStored(GUILD_PROGRESS_KEY, next);
            // Where the monsters of open guild quests live (codex "Found in"), for XP Region: the
            // codex lookups start now and are read once the board work below is done.
            var killTypes = [];
            quests.forEach(function (q) {
                if (q.allComplete) return;
                (q.tasks || []).forEach(function (t) {
                    if (t && t.key === 'monsters' && t.subjectId && t.done < t.total) { killTypes.push(t.subjectId); questCodexLocations(t.subjectId, now); }
                });
            });
            // Once an hour a 10-minute guild hunt for the open quests' (non-boss) monsters.
            chain = chain.then(function () {
                if (now < guildHuntNext || now < (Number(readStored(GUILD_HUNT_NEXT_KEY)) || 0)) return;
                var names = {};
                var losingKinds = losingNameSet() || {};
                // The quests closest to done first (fewest kills left), at most GUILD_HUNT_MAX_KINDS
                // monster kinds: a hunt for every open quest at once (27 kinds, seen live) finished none.
                var huntQuests = quests.filter(function (q) { return !q.allComplete; }).map(function (q) {
                    var left = 0, kinds = [];
                    (q.tasks || []).forEach(function (t) {
                        if (t && t.key === 'monsters' && t.subjectId && t.done < t.total && !losingKinds[killTaskMonster(t)]) {
                            left += t.total - t.done;
                            kinds.push(t);
                        }
                    });
                    return { left: left, kinds: kinds };
                }).filter(function (q) { return q.kinds.length; });
                huntQuests.sort(function (a, b) { return a.left - b.left; });
                for (var qi = 0; qi < huntQuests.length && Object.keys(names).length < GUILD_HUNT_MAX_KINDS; qi++) {
                    huntQuests[qi].kinds.forEach(function (t) {
                        if (Object.keys(names).length < GUILD_HUNT_MAX_KINDS) names[t.subjectId] = killTaskMonster(t);
                    });
                }
                var ids = Object.keys(names);
                var keep = {};
                var checks = ids.map(function (id) {
                    return monsterIsBoss(bridge, id).then(function (boss) { if (!boss && !monsterTooLow(id)) keep[id] = names[id]; });
                });
                return Promise.all(checks).then(function () {
                    var kept = Object.keys(keep);
                    if (!kept.length) return;
                    guildHuntNext = now + GUILD_HUNT_EVERY_MS;
                    writeStored(GUILD_HUNT_NEXT_KEY, guildHuntNext); // a reload must not start the next hunt at once
                    guildHunt = { until: now + GUILD_HUNT_MS, types: keep };
                    huntMsg = 'Guild hunt: ' + kept.map(function (k) { return keep[k]; }).join(', ') + ' (10 min)';
                });
            });
            chain = chain.then(function () {
                var regionsWanted = {};
                killTypes.forEach(function (type) {
                    (questCodexLocations(type, Date.now()) || []).forEach(function (l) {
                        if (l && l.region) regionsWanted[l.region] = (regionsWanted[l.region] || 0) + 1;
                    });
                });
                guildQuestRegions = regionsWanted;
                xpAutoPick = null;
            });
            [tier, tier - 1].forEach(function (t) {
                if (t < 1) return;
                chain = chain.then(function () {
                    var slots = GUILD_MAX_QUESTS - open - took;
                    if (slots <= 0) return;
                    return bridge.get(bridge.endpoints.guild, { tier: String(t) }).then(function (r) {
                        var picks = pickGuildAccepts(r && r.result, tier, 99);
                        var inner = Promise.resolve();
                        picks.forEach(function (q) {
                            inner = inner.then(function () {
                                if (GUILD_MAX_QUESTS - open - took <= 0) return;
                                // A quest after a boss is rarely finished: leave it on the board.
                                return questHasBoss(bridge, q).then(function (boss) {
                                    if (boss) return;
                                    return bridge.post(bridge.endpoints.guild, { tier: String(t), action: 'accept', quest_uuid: q.uuid }).then(function (res) { if (res && res.success) took++; });
                                });
                            });
                        });
                        return inner;
                    });
                });
            });
            return chain;
        }).then(function () {
            var parts = [];
            if (took || turned || dropped) {
                questData.needRefresh = true;
                parts.push('Guild: took ' + took + ' quest' + (took === 1 ? '' : 's') + ', turned in ' + turned + (dropped ? ', dropped ' + dropped + ' stale' : ''));
            }
            if (huntMsg) parts.push(huntMsg);
            if (parts.length) notify(parts.join(' · '));
        });
    }

    /* ---- Event Houses --------------------------------------------------- */
    // Seasonal houses in the map's ephemeral shop layer (Frostfallen "Fill Stocking", Halloween
    // trick-or-treat: shop type 36, `trick_or_treat`) add a treat to the event loot bag per visit.
    // Verified live: the visit works from any distance, each house then cools for 2 hours, and Claim
    // Rewards opens the full loot bag. Shops that are no event house (traders) are not asked again.
    var HOUSE_EVERY_MS = 5 * 60000;
    var HOUSE_VISIT_MS = 2 * 3600000;
    var HOUSE_MAX_PER_RUN = 30;
    var houseNext = {}; // shop uuid -> earliest next look (Infinity: not an event house)

    function upkeepHouses(bridge, now) {
        upkeepNext.houses = now + HOUSE_EVERY_MS;
        var api = window.gigaSceneApi;
        var shopUrl = bridge.endpoints && bridge.endpoints.shopkeeper;
        if (!api || typeof api.traders !== 'function' || !shopUrl) return Promise.resolve();
        var list = (api.traders() || []).filter(function (t) { return t && t.id && !(houseNext[t.id] > now); }).slice(0, HOUSE_MAX_PER_RUN);
        var added = 0, treats = null, max = null;
        var chain = Promise.resolve();
        list.forEach(function (t) {
            chain = chain.then(function () {
                return bridge.get(shopUrl, { uuid: t.id }).then(function (r) {
                    var s = r && r.result;
                    if (!s) return;
                    if (!s.trick_or_treat) { houseNext[t.id] = Infinity; return; }
                    var cooling = Number(s.trick_or_treat_cooldown);
                    if (cooling > 0) { houseNext[t.id] = Date.now() + cooling * 1000; return; }
                    houseNext[t.id] = Date.now() + HOUSE_VISIT_MS;
                    return bridge.post(shopUrl, { action: 'trickortreat', uuid: t.id }).then(function (res) {
                        if (!res || !res.success) return;
                        added += Number(res.treats_added) || 1;
                        if (res.treats != null) { treats = res.treats; max = res.max_treats; }
                    }, function () {});
                }, function () {});
            });
        });
        return chain.then(function () {
            if (added) notify('Event houses: +' + added + (treats != null ? ' (' + treats + '/' + max + ')' : ''));
        });
    }

    function upkeepTick() {
        upkeepTimer = null;
        var astral = window.astralBranch && window.astralBranch !== 'off';
        if (!astral && !window.autoClaimRewards && !window.autoClassUpgrade && !window.autoBuildHome && !window.autoDevelopHome && !window.autoGuildQuests && !window.autoEventHouses) return;
        var bridge = window.gigaQuestBridge;
        var now = Date.now();
        // A request that never answered (seen live: upkeep stood still for hours) is given up.
        if (upkeepBusy && now - upkeepBusy.at > UPKEEP_JOB_TIMEOUT_MS) upkeepBusy = false;
        if (buildTrip) performBuildTrip(now);
        else if (!upkeepBusy && bridge && typeof bridge.get === 'function' && !window.inBattle) {
            var job = null;
            if (astral && now >= upkeepNext.astral) job = upkeepAstral;
            else if (window.autoClaimRewards && now >= upkeepNext.claim) job = upkeepClaim;
            else if (window.autoClassUpgrade && now >= upkeepNext.job) job = upkeepJob;
            else if ((window.autoBuildHome || window.autoDevelopHome) && now >= upkeepNext.build) job = upkeepBuild;
            else if (window.autoGuildQuests && now >= upkeepNext.guild) job = upkeepGuild;
            else if (window.autoEventHouses && now >= upkeepNext.houses) job = upkeepHouses;
            if (job) {
                var run = upkeepBusy = { at: now };
                // Only this run may clear the flag: a late answer after the timeout changes nothing.
                var done = function () { if (upkeepBusy === run) upkeepBusy = false; };
                try { job(bridge, now).then(done, done); } catch (e) { done(); console.warn('[GigaQuickHacks] upkeep error:', e); }
            }
        }
        upkeepTimer = setTimeout(upkeepTick, UPKEEP_TICK_MS);
    }

    function syncUpkeep() {
        var on = (window.astralBranch && window.astralBranch !== 'off') || window.autoClaimRewards || window.autoClassUpgrade || window.autoBuildHome || window.autoDevelopHome || window.autoGuildQuests || window.autoEventHouses;
        if (on && !upkeepTimer) upkeepTick();
        if (!on && upkeepTimer) { clearTimeout(upkeepTimer); upkeepTimer = null; }
    }

    /* ---- Fight learning, session stats, freeze guard -------------------- */
    // Every fight is recorded per monster name (XP, time, won / fled / lost) in localStorage, so
    // Auto Battle can prefer the monsters that pay best ("Prefer Best Monsters"), and the session
    // panel can show rates. A fight with no result when it closes was fled (Auto Exit, flee).
    var MOB_STATS_KEY = 'gigaMobStats';
    var MOB_STATS_MAX = 300;
    var currentFight = null; // { uuid, name, at, result }
    window.gigaSessionStats = window.gigaSessionStats || { fights: 0, wins: 0, flees: 0, losses: 0, refills: 0, quests: 0 };

    // The battle view's finish() hands over each result. A 1-turn fight can finish before the 1 s
    // tracker first sees it (seen live: 129 of 171 "flees" were such wins), so the result starts
    // the fight's record itself when needed.
    // The battle view reports its start (created): the record is made from the hero and foes as the
    // fight opens. Before, a quick fight first seen at its result was snapshotted after the fight
    // (a player's log had lost fights whose hero "started" at 0 HP).
    window.gigaNoteBattleStart = function (view) {
        ensureFight(view, Date.now());
    };

    // The fight on record matches this battle view: same battle and the same foes (a dungeon run
    // keeps its battle id, a new foe is a new fight). Otherwise the last one is finished first.
    function ensureFight(view, now) {
        var gb = view && view.battle;
        if (!gb || !gb.uuid) return;
        if (currentFight && currentFight.uuid === gb.uuid && currentFight.foes === foeKey(gb)) return;
        if (currentFight) finishFight(currentFight, now);
        currentFight = startFight(gb, now, view);
    }

    // Every hit of a fight, reported by the battle view as it applies each action (common-*.js,
    // next to the game's own damageList): who hit (me; ally = our party, followers; foe = a hit on
    // me), the damage, ward damage, crit/miss, element (weak/strong/immune), healing and the
    // action's name. A hit on a dungeon run's next foe starts that foe's fight first, so it never
    // lands in the last foe's row. Never throws into the battle view.
    var FIGHT_HITS_MAX = 80;

    window.gigaNoteHit = function (p, S, view) {
        try {
            if (!window.recordBattles || !S || !view || view.replay || !view.battle || !view.user) return;
            var me = view.user.uuid, party = view.battle.party || {};
            var actor = S.actor && S.actor.uuid, target = S.target && S.target.uuid;
            if (!actor || !target) return;
            var inParty = function (id) { return Object.prototype.hasOwnProperty.call(party, id); };
            var by = actor === me ? 'me' : inParty(actor) ? 'ally' : target === me ? 'foe' : null;
            if (!by) return;
            var foeId = by === 'foe' ? actor : inParty(target) || target === me ? null : target;
            ensureFight(view, Date.now());
            var fight = currentFight;
            if (!fight || fight.uuid !== view.battle.uuid || !fight.hits || fight.hits.length >= FIGHT_HITS_MAX) return;
            if (foeId && String(fight.foes).split(',').indexOf(foeId) < 0) return;
            var dmg = 0, d = S.damage;
            if (Array.isArray(d)) for (var i = 0; i < d.length; i++) dmg += Number(d[i]) || 0;
            else dmg = Number(d) || 0;
            var h = { by: by, dmg: dmg };
            if (Number(S.ward_damage)) h.ward = Number(S.ward_damage);
            if (S.is_crit) h.crit = true;
            if (S.is_miss) h.miss = true;
            if (S.is_weak) h.weak = true;
            if (S.is_strong) h.strong = true;
            if (S.is_immune) h.immune = true;
            if (Number(S.hp_healed)) h.heal = Number(S.hp_healed);
            if (p && p.action_name) h.act = String(p.action_name).slice(0, 40);
            fight.hits.push(h);
        } catch (e) { /* a hit that cannot be read is skipped */ }
    };

    window.gigaNoteBattleEnd = function (result) {
        var gb = window.gigaBattle && window.gigaBattle.battle;
        if (result && gb && gb.uuid && (!currentFight || currentFight.uuid !== gb.uuid || currentFight.foes !== foeKey(gb))) {
            if (currentFight) finishFight(currentFight, Date.now());
            currentFight = startFight(gb, Date.now());
        }
        if (currentFight && result) currentFight.result = result;
        // Battle Dungeons counts every result of its run (fights are ~1 s, shorter than its tick).
        if (dungeonRun && dungeonRun.phase === 'run' && result) (dungeonRun.results = dungeonRun.results || []).push(!!result.won);
    };

    /* ---- Battle Log ---------------------------------------------------- */
    // Every fight with a timestamp, the hero's stats then, each monster's stats, how it went
    // (outcome, turns, hits) and what it paid (XP, gold, orns, drops), for training a fight model.
    // Kept in IndexedDB (BATTLE_LOG_MAX newest fights); without it in localStorage (fewer).
    // Never the e-mail, tokens or other account data.
    var BATTLE_LOG_DB = 'gigaBattleLog';
    var BATTLE_LOG_STORE = 'battles';
    var BATTLE_LOG_MAX = 20000;
    var BATTLE_LOG_LS_KEY = 'gigaBattleLogLite';
    var BATTLE_LOG_LS_MAX = 500;
    var HERO_LOG_FIELDS = ['level', 'tier', 'job', 'subjob', 'ascension_level', 'attack', 'magic', 'defense', 'magic_defense',
        'dexterity', 'foresight', 'crit_chance', 'astraltree_level', 'dual_wield_factor'];
    var FOE_LOG_FIELDS = ['name', 'type_id', 'level', 'hp', 'total_hp', 'current_ward', 'total_ward', 'ward_factor', 'is_boss',
        'is_superboss', 'is_berserk', 'is_gleaming', 'is_arisen', 'is_flying', 'is_raid', 'event_name'];
    var battleLogDbPromise = null;

    function battleLogDb() {
        if (battleLogDbPromise) return battleLogDbPromise;
        battleLogDbPromise = new Promise(function (resolve) {
            try {
                if (typeof indexedDB === 'undefined' || !indexedDB) { resolve(null); return; }
                var req = indexedDB.open(BATTLE_LOG_DB, 1);
                req.onupgradeneeded = function () { req.result.createObjectStore(BATTLE_LOG_STORE, { keyPath: 'id', autoIncrement: true }); };
                req.onsuccess = function () { resolve(req.result); };
                req.onerror = function () { resolve(null); };
            } catch (e) { resolve(null); }
        });
        return battleLogDbPromise;
    }

    function battleLogAdd(row) {
        return battleLogDb().then(function (db) {
            if (!db) {
                var list = readStored(BATTLE_LOG_LS_KEY) || [];
                list.push(row);
                writeStored(BATTLE_LOG_LS_KEY, list.slice(-BATTLE_LOG_LS_MAX));
                return;
            }
            return new Promise(function (resolve) {
                try {
                    var tx = db.transaction(BATTLE_LOG_STORE, 'readwrite');
                    var store = tx.objectStore(BATTLE_LOG_STORE);
                    store.add(row);
                    var count = store.count();
                    count.onsuccess = function () {
                        var extra = count.result - BATTLE_LOG_MAX;
                        if (extra <= 0) return;
                        var cur = store.openCursor();
                        cur.onsuccess = function () {
                            var c = cur.result;
                            if (!c || extra <= 0) return;
                            c.delete();
                            extra--;
                            c.continue();
                        };
                    };
                    tx.oncomplete = tx.onerror = tx.onabort = function () { resolve(); };
                } catch (e) { resolve(); }
            });
        });
    }

    // The newest `limit` fights (all without a limit), oldest first.
    function battleLogAll(limit) {
        return battleLogDb().then(function (db) {
            var cut = function (list) { return limit > 0 ? list.slice(-limit) : list; };
            if (!db) return cut(readStored(BATTLE_LOG_LS_KEY) || []);
            return new Promise(function (resolve) {
                try {
                    var req = db.transaction(BATTLE_LOG_STORE, 'readonly').objectStore(BATTLE_LOG_STORE).getAll();
                    req.onsuccess = function () { resolve(cut(req.result || [])); };
                    req.onerror = function () { resolve([]); };
                } catch (e) { resolve([]); }
            });
        });
    }

    // How many fights are logged and when the first was, without loading every row (a full log
    // is 20,000 rows of a few KB each, and the Filters tab shows this on every open).
    function battleLogSummary() {
        return battleLogDb().then(function (db) {
            if (!db) {
                var list = readStored(BATTLE_LOG_LS_KEY) || [];
                return { count: list.length, first: list.length ? list[0].ts : null };
            }
            return new Promise(function (resolve) {
                var out = { count: 0, first: null };
                try {
                    var tx = db.transaction(BATTLE_LOG_STORE, 'readonly');
                    var store = tx.objectStore(BATTLE_LOG_STORE);
                    var count = store.count();
                    count.onsuccess = function () { out.count = Number(count.result) || 0; };
                    var cur = store.openCursor();
                    cur.onsuccess = function () { if (cur.result && cur.result.value) out.first = cur.result.value.ts; };
                    tx.oncomplete = tx.onerror = tx.onabort = function () { resolve(out); };
                } catch (e) { resolve(out); }
            });
        });
    }

    function battleLogClear() {
        return battleLogDb().then(function (db) {
            if (!db) { writeStored(BATTLE_LOG_LS_KEY, []); return; }
            return new Promise(function (resolve) {
                try {
                    var tx = db.transaction(BATTLE_LOG_STORE, 'readwrite');
                    tx.objectStore(BATTLE_LOG_STORE).clear();
                    tx.oncomplete = tx.onerror = function () { resolve(); };
                } catch (e) { resolve(); }
            });
        });
    }

    // The hero's battle entity: the battle's `actor` is whoever's turn it is (the foe on its turn;
    // seen in a player's log as hero stats equal to the monster's), so look the hero up in the party.
    function battleHero(view) {
        if (!view) return null;
        var me = view.user && view.user.uuid;
        var party = view.battle && view.battle.party;
        if (me && party && party[me]) return party[me];
        return view.actor && (!me || view.actor.uuid === me) ? view.actor : null;
    }

    function heroLogSnapshot(actor) {
        var u = window.currentUser || {};
        var out = {};
        for (var i = 0; i < HERO_LOG_FIELDS.length; i++) out[HERO_LOG_FIELDS[i]] = u[HERO_LOG_FIELDS[i]] != null ? u[HERO_LOG_FIELDS[i]] : null;
        out.hp = actor && actor.hp != null ? actor.hp : u.current_hp;
        out.total_hp = actor && actor.total_hp != null ? actor.total_hp : u.hp;
        out.mana = actor && actor.mana != null ? actor.mana : u.current_mana;
        out.total_mana = actor && actor.total_mana != null ? actor.total_mana : u.mana;
        out.ward = actor && actor.current_ward != null ? actor.current_ward : u.ward;
        out.total_ward = actor && actor.total_ward != null ? actor.total_ward : u.ward;
        var bonus = 1;
        var act = (liveHero() || u).active_items || [];
        for (var a = 0; a < act.length; a++) if (act[a] && Number(act[a].exp_bonus) > 0) bonus *= Number(act[a].exp_bonus);
        out.exp_bonus = Math.round(bonus * 1000) / 1000;
        return out;
    }

    function foeLogSnapshot(o) {
        var out = {};
        for (var i = 0; i < FOE_LOG_FIELDS.length; i++) out[FOE_LOG_FIELDS[i]] = o[FOE_LOG_FIELDS[i]] != null ? o[FOE_LOG_FIELDS[i]] : null;
        return out;
    }

    // The gear worn as the fight opens, per slot: the item's id, name, quality, level, element and
    // its non-zero power and bonuses (attack_bonus -> attack). From the map's hero, which is
    // refreshed after every fight; currentUser is the session copy.
    var GEAR_BONUS_FIELDS = ['attack', 'magic', 'defense', 'magic_defense', 'hp', 'mana', 'ward', 'dex', 'crit', 'foresight'];
    var GEAR_CSV_SLOTS = ['weapon', 'ward', 'head', 'torso', 'legs', 'acc', 'acc2'];

    function gearLogSnapshot() {
        var live = liveHero();
        var eq = (live && live.equipment) || (window.currentUser && window.currentUser.equipment);
        if (!eq || typeof eq !== 'object') return null;
        var out = {};
        for (var slot in eq) {
            if (!Object.prototype.hasOwnProperty.call(eq, slot)) continue;
            var it = eq[slot];
            if (!it || typeof it !== 'object') { out[slot] = null; continue; }
            var g = { id: it.id != null ? it.id : null, name: it.name || null, quality: it.quality || null,
                level: it.level != null ? it.level : null, element: it.element || null };
            if (Number(it.power)) g.power = Number(it.power);
            for (var i = 0; i < GEAR_BONUS_FIELDS.length; i++) {
                var v = Number(it[GEAR_BONUS_FIELDS[i] + '_bonus']);
                if (v) g[GEAR_BONUS_FIELDS[i]] = v;
            }
            out[slot] = g;
        }
        return out;
    }

    function battleOpponents(gb) {
        var opp = (gb && gb.opponents) || {};
        var list = [];
        for (var k in opp) if (Object.prototype.hasOwnProperty.call(opp, k) && opp[k]) list.push(opp[k]);
        return list;
    }

    function roundChance(p) { return p == null ? null : Math.round(p * 1000) / 1000; }

    function battleLogStart(gb, now, startView) {
        var view = startView || window.gigaBattle;
        var api = window.gigaSceneApi;
        var at = api && typeof api.origin === 'function' ? api.origin() : null;
        return {
            ts: now, type: gb.battleType || null, boss: !!gb.isBoss, gauntlet: !!gb.isGauntlet, raid: !!gb.isRaid, arena: !!gb.isArenaBattle,
            x: at ? at.x : null, y: at ? at.y : null, action: window.battleAttack ? 'attack' : 'slot1', potions_on: !!window.inBattlePotions,
            hero: heroLogSnapshot(battleHero(view)), gear: gearLogSnapshot(), foes: battleOpponents(gb).map(foeLogSnapshot),
            win_chance: view && view.battle === gb ? roundChance(winChance(view)) : null,
            edge: !!(window.edgeFights && isEdgeFight(gb))
        };
    }

    function battleLogFinish(fight, kind, r, now) {
        var log = fight.log;
        if (!log) return;
        var mem = fightMemory && fightMemory.uuid === fight.uuid && (!fight.foes || fightMemory.foes === fight.foes) ? fightMemory : null;
        log.end = now;
        log.ms = Math.max(0, now - fight.at);
        // A world raid fight ends at its damage limit without a result: not a flee.
        log.outcome = kind === 'wins' ? 'won' : kind === 'losses' ? 'lost' : log.type === 'worldraid' || log.raid ? 'raid' : 'fled';
        log.turns = mem ? mem.turns || 0 : null;
        log.potions = mem ? mem.potions || 0 : null;
        log.max_hit = mem ? mem.maxHit || null : null;
        log.min_dealt = mem ? mem.minDealt || null : null;
        log.hero_hp_end = fight.lastHeroHp != null ? fight.lastHeroHp : null;
        log.hero_mana_end = fight.lastHeroMana != null ? fight.lastHeroMana : null;
        log.foes_hp_end = fight.lastFoesHp || null;
        log.hits = fight.hits || [];
        log.exp = r ? Number(r.exp) || 0 : 0;
        log.gold = r ? Number(r.gold) || 0 : 0;
        log.orns = r ? Number(r.orns) || 0 : 0;
        log.items = (r && Array.isArray(r.items) ? r.items : []).map(function (it) {
            var n = Number(it && (it.count != null ? it.count : it.quantity)) || 1;
            return String(it && it.name || '?') + (n > 1 ? ' x' + n : '');
        });
        battleLogAdd(log);
    }

    var BATTLE_CSV_COLUMNS = ['time', 'outcome', 'type', 'boss', 'gauntlet', 'raid', 'arena', 'ms', 'turns', 'potions', 'max_hit', 'min_dealt',
        'action', 'potions_on', 'x', 'y']
        .concat(HERO_LOG_FIELDS.concat(['hp', 'total_hp', 'mana', 'total_mana', 'ward', 'total_ward', 'exp_bonus']).map(function (f) { return 'hero_' + f; }))
        .concat(['hero_hp_end', 'hero_mana_end', 'foe_count'])
        .concat(FOE_LOG_FIELDS.map(function (f) { return 'foe1_' + f; }))
        .concat(['foe1_hp_end', 'exp', 'gold', 'orns', 'items', 'title', 'subtitle'])
        .concat(GEAR_CSV_SLOTS.map(function (s) { return 'gear_' + s; })).concat(['hits', 'edge']);

    function csvCell(v) {
        if (v == null) return '';
        var t = String(v);
        return /[",\n;]/.test(t) ? '"' + t.replace(/"/g, '""') + '"' : t;
    }

    // "Ornate Snowy Great Orcish Axe +3 [water]"
    function gearCsvCell(g) {
        if (!g) return null;
        return (g.name || '?') + (Number(g.level) > 1 ? ' +' + g.level : '') + (g.element ? ' [' + g.element + ']' : '');
    }

    // "me:626cw/100 foe:238 me:0m": who:damage, then c crit, m miss, w weak, s strong, i immune,
    // hN healed N, /N ward damage.
    function hitsCsvCell(hits) {
        if (!Array.isArray(hits)) return null;
        return hits.map(function (h) {
            return h.by + ':' + h.dmg + (h.crit ? 'c' : '') + (h.miss ? 'm' : '') + (h.weak ? 'w' : '') + (h.strong ? 's' : '') +
                (h.immune ? 'i' : '') + (h.heal ? 'h' + h.heal : '') + (h.ward ? '/' + h.ward : '');
        }).join(' ');
    }

    function battleCsvLine(r) {
        var f1 = (r.foes && r.foes[0]) || {};
        var get = function (c) {
            if (c === 'time') { try { return new Date(r.ts).toISOString(); } catch (e) { return r.ts; } }
            if (c === 'foe_count') return (r.foes || []).length;
            if (c === 'items') return (r.items || []).join('; ');
            if (c === 'foe1_hp_end') return r.foes_hp_end ? r.foes_hp_end[0] : null;
            if (c === 'hits') return hitsCsvCell(r.hits);
            if (c.indexOf('gear_') === 0) return gearCsvCell((r.gear || {})[c.slice(5)]);
            if (c.indexOf('hero_') === 0 && !(c in r)) return (r.hero || {})[c.slice(5)];
            if (c.indexOf('foe1_') === 0) return f1[c.slice(5)];
            return r[c];
        };
        return BATTLE_CSV_COLUMNS.map(function (c) { return csvCell(get(c)); }).join(',');
    }

    function battleLogCsv() {
        return battleLogAll().then(function (rows) {
            return [BATTLE_CSV_COLUMNS.join(',')].concat(rows.map(battleCsvLine)).join('\n') + '\n';
        });
    }

    /* ---- Battle Log copy in parts ----------------------------------------- */
    // The app's WebView cannot download files and a long paste into a chat gets cut off, so the
    // log is copied in parts of at most `size` characters: CSV (each part with its header), JSON
    // (each part an array) or compressed (gzip + base64 of the JSON, lines "GIGALOG1 k/n set data";
    // tools/aethric-fight-model/train.py reads all three, also pasted together into one file).
    // "New since last copy" copies only fights after the last fully copied set.
    var BATTLE_COPIED_KEY = 'gigaBattleCopied';

    function battleRowKey(r) { return Number(r && (r.id != null ? r.id : r.ts)) || 0; }

    function battlesToCopy(rows, what) {
        if (what !== 'new') return rows.slice();
        var last = Number((readStored(BATTLE_COPIED_KEY) || {}).last) || 0;
        return rows.filter(function (r) { return battleRowKey(r) > last; });
    }

    function markBattlesCopied(rows) {
        var last = Number((readStored(BATTLE_COPIED_KEY) || {}).last) || 0;
        for (var i = 0; i < rows.length; i++) last = Math.max(last, battleRowKey(rows[i]));
        writeStored(BATTLE_COPIED_KEY, { last: last, at: Date.now() });
    }

    function webApi(name) {
        try { if (typeof globalThis !== 'undefined' && globalThis[name]) return globalThis[name]; } catch (e) { /* ignore */ }
        return window[name];
    }

    function gzipBase64(text) {
        var CS = webApi('CompressionStream'), B = webApi('Blob'), R = webApi('Response'), b64 = webApi('btoa');
        if (!CS || !B || !R || !b64) return Promise.reject(new Error('compression is not available here'));
        var stream = new B([text]).stream().pipeThrough(new CS('gzip'));
        return new R(stream).arrayBuffer().then(function (buf) {
            var bytes = new Uint8Array(buf), bin = '';
            for (var i = 0; i < bytes.length; i += 0x8000) bin += String.fromCharCode.apply(null, bytes.subarray(i, i + 0x8000));
            return b64(bin);
        });
    }

    // Splits into chunks each made of whole rows (rendered by `render(list)`) of at most `size`.
    function packRows(rows, size, render) {
        var parts = [], cur = [];
        for (var i = 0; i < rows.length; i++) {
            cur.push(rows[i]);
            if (cur.length > 1 && render(cur).length > size) {
                cur.pop();
                parts.push(render(cur));
                cur = [rows[i]];
            }
        }
        if (cur.length) parts.push(render(cur));
        return parts;
    }

    function battleExportParts(rows, format, size) {
        size = Math.max(1000, Number(size) || 18000);
        if (format === 'csv') {
            var head = BATTLE_CSV_COLUMNS.join(',');
            return Promise.resolve(packRows(rows, size, function (list) { return head + '\n' + list.map(battleCsvLine).join('\n') + '\n'; }));
        }
        if (format === 'json') return Promise.resolve(packRows(rows, size, function (list) { return JSON.stringify(list); }));
        return gzipBase64(JSON.stringify(rows)).then(function (data) {
            var set = Math.random().toString(36).slice(2, 8) || 'set';
            var room = size - 40;
            var n = Math.max(1, Math.ceil(data.length / room));
            var parts = [];
            for (var k = 0; k < n; k++) parts.push('GIGALOG1 ' + (k + 1) + '/' + n + ' ' + set + ' ' + data.slice(k * room, (k + 1) * room));
            return parts;
        });
    }

    /* ---- Send To Server: the Battle Log to the player's own receiver ----- */
    // tools/aethric-log-server on the home network (Filters > Battle Log > Send To Server). New
    // rows go out every LOG_SEND_EVERY_MS in batches of LOG_BATCH (a full batch is followed by the
    // next at once) as text/plain JSON, so the file:// page needs no CORS preflight. A row counts
    // as sent only once the receiver says ok; a new address sends the whole log again (the
    // receiver skips rows it has). The phone key is random, made here, and only sent there.
    var LOG_SENT_KEY = 'gigaBattleSent';
    var LOG_DEVICE_KEY = 'gigaLogKey';
    var LOG_BATCH = 500;
    var LOG_SEND_EVERY_MS = 5 * 60000;
    var LOG_RETRY_MS = 10 * 60000;
    var logSend = { busy: false, nextAt: 0, status: '' };

    function logDeviceKey() {
        var k = null;
        try { k = localStorage.getItem(LOG_DEVICE_KEY); } catch (e) { k = null; }
        if (k && /^[A-Za-z0-9_-]{32}$/.test(k)) return k;
        var chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_';
        var c = webApi('crypto'), buf = null, out = '';
        try { if (c && typeof c.getRandomValues === 'function') { buf = new Uint8Array(32); c.getRandomValues(buf); } } catch (e) { buf = null; }
        for (var i = 0; i < 32; i++) out += chars.charAt((buf ? buf[i] : Math.floor(Math.random() * 256)) % 64);
        try { localStorage.setItem(LOG_DEVICE_KEY, out); } catch (e) { /* ignore */ }
        return out;
    }

    // Up to `max` rows logged after the row key `last`, oldest first, without loading the log.
    function battleLogSince(last, max) {
        return battleLogDb().then(function (db) {
            if (!db) return (readStored(BATTLE_LOG_LS_KEY) || []).filter(function (r) { return battleRowKey(r) > last; }).slice(0, max);
            return new Promise(function (resolve) {
                var out = [];
                try {
                    var KR = webApi('IDBKeyRange');
                    var range = KR && last > 0 ? KR.lowerBound(last, true) : null;
                    var cur = db.transaction(BATTLE_LOG_STORE, 'readonly').objectStore(BATTLE_LOG_STORE).openCursor(range);
                    cur.onsuccess = function () {
                        var c = cur.result;
                        if (!c || out.length >= max) { resolve(out); return; }
                        out.push(c.value);
                        c.continue();
                    };
                    cur.onerror = function () { resolve(out); };
                } catch (e) { resolve(out); }
            });
        });
    }

    function logServerUrl() {
        var u = String(window.battleLogServer || '').trim();
        if (!/^https?:\/\/[^\s\/]+/i.test(u)) return '';
        u = u.replace(/\/+$/, '');
        return /\/upload$/.test(u) ? u : u + '/upload';
    }

    function logPayload(rows) {
        var u = window.currentUser || {};
        var body = { v: 1, key: logDeviceKey(), hero: { uuid: u.uuid || null, name: u.username || null } };
        return gzipBase64(JSON.stringify(rows)).then(function (gz) {
            body.rows_gz = gz;
            return JSON.stringify(body);
        }, function () {
            body.rows = rows;
            return JSON.stringify(body);
        });
    }

    function sendBattleLog(now) {
        var url = logServerUrl();
        var f = webApi('fetch');
        if (!url || typeof f !== 'function' || logSend.busy || now < logSend.nextAt) return;
        logSend.busy = true;
        var last = Number((readStored(LOG_SENT_KEY) || {}).last) || 0;
        var batch = [];
        battleLogSince(last, LOG_BATCH).then(function (rows) {
            batch = rows;
            if (!rows.length) {
                logSend.nextAt = now + LOG_SEND_EVERY_MS;
                if (!logSend.status) logSend.status = 'Up to date';
                return;
            }
            return logPayload(rows).then(function (body) {
                return f.call(window, url, { method: 'POST', headers: { 'Content-Type': 'text/plain' }, body: body });
            }).then(function (res) {
                return res.json().then(function (j) { return { res: res, j: j }; }, function () { return { res: res, j: null }; });
            }).then(function (out) {
                if (out.res.ok && out.j && out.j.ok) {
                    var top = last;
                    for (var i = 0; i < batch.length; i++) top = Math.max(top, battleRowKey(batch[i]));
                    writeStored(LOG_SENT_KEY, { last: top, at: Date.now() });
                    logSend.status = 'Sent ' + batch.length + ' fight' + (batch.length === 1 ? '' : 's');
                    if (batch.length >= LOG_BATCH) {
                        logSend.nextAt = 0;
                        setTimeout(function () { sendBattleLog(Date.now()); }, 2000);
                    } else logSend.nextAt = now + LOG_SEND_EVERY_MS;
                } else {
                    logSend.status = 'Server said: ' + ((out.j && out.j.error) || 'HTTP ' + out.res.status) + '; trying again in 10 min';
                    logSend.nextAt = now + LOG_RETRY_MS;
                }
            });
        }).catch(function () {
            logSend.status = 'Server not reachable (away from home Wi-Fi?); trying again in 10 min';
            logSend.nextAt = now + LOG_RETRY_MS;
        }).then(function () { logSend.busy = false; });
    }

    function battleLogServerChanged() {
        writeStored(LOG_SENT_KEY, { last: 0, at: 0 });
        logSend.nextAt = 0;
        logSend.status = '';
    }

    function battleLogSendStatus() {
        if (!logServerUrl()) return window.battleLogServer ? 'Not an https:// address' : 'Off';
        var sent = readStored(LOG_SENT_KEY) || {};
        var ago = sent.at ? Math.round((Date.now() - sent.at) / 60000) : null;
        return (logSend.status || 'Waiting to send') + (ago != null ? '; last sent ' + (ago < 1 ? 'just now' : ago + ' min ago') : '');
    }

    function copyText(text, done, failed) {
        var fallback = function () {
            var t = document.createElement('textarea');
            t.value = text;
            document.body.appendChild(t);
            t.select();
            var ok = false;
            try { ok = document.execCommand('copy'); } catch (e) { /* ignore */ }
            t.remove();
            if (ok) done(); else failed();
        };
        if (navigator.clipboard && navigator.clipboard.writeText) navigator.clipboard.writeText(text).then(done, fallback);
        else fallback();
    }

    // Reward notifications (World Raid Complete, achievements, ...) carry what a raid or goal paid;
    // raid fights themselves pay nothing, so these rows are how raid value can be measured.
    window.gigaNoteNotifications = function (list) {
        if (!window.recordBattles || !Array.isArray(list)) return;
        var now = Date.now();
        list.forEach(function (n) {
            if (!n) return;
            var gold = Number(n.gold) || 0, orns = Number(n.orns) || 0, exp = Number(n.exp) || 0;
            var items = Array.isArray(n.items) ? n.items : [];
            if (!gold && !orns && !exp && !items.length) return;
            battleLogAdd({ ts: now, type: 'reward', title: n.title || null, subtitle: n.subtitle || null, gold: gold, orns: orns, exp: exp,
                items: items.map(function (it) { return String(it && it.name || '?'); }) });
        });
    };

    /* ---- Monster search and watched names ------------------------------- */
    // The Codex answers a name search (GET codex {q}) for monsters the hero has met; a name it does
    // not know yet goes on the watch list, and the first monster on the map with that name becomes a
    // Target Mobs entry (whose hunt then uses the Codex regions).
    function monsterSearch(query) {
        var bridge = window.gigaQuestBridge;
        var q = String(query || '').trim();
        if (q.length < 2 || !bridge || !bridge.endpoints || !bridge.endpoints.codex) return Promise.resolve([]);
        return bridge.get(bridge.endpoints.codex, { q: q }).then(function (r) {
            var low = q.toLowerCase();
            var list = (r && Array.isArray(r.result) ? r.result : []).filter(function (m) { return m && m.uuid && m.name && m.name !== '???'; })
                .map(function (m) { return { typeId: m.uuid, name: m.name, tier: m.tier, boss: !!(m.is_boss || m.superboss) }; });
            list.sort(function (a, b) {
                return (b.name.toLowerCase().indexOf(low) !== -1) - (a.name.toLowerCase().indexOf(low) !== -1) || a.name.localeCompare(b.name);
            });
            return list;
        }, function () { return []; });
    }

    function watchNameScan(api) {
        var names = Array.isArray(window.autoBattleWatchNames) ? window.autoBattleWatchNames : [];
        if (!names.length || !api || typeof api.mobs !== 'function') return;
        var mobs = api.mobs() || [];
        var left = names.slice();
        for (var i = 0; i < mobs.length; i++) {
            var m = mobs[i];
            if (!m || !m.name || !m.type_id) continue;
            var n = m.name.toLowerCase();
            for (var j = 0; j < left.length; j++) {
                if (n.indexOf(String(left[j]).toLowerCase().trim()) === -1) continue;
                setBattleTarget(m.type_id, m.name, true);
                notify('Found ' + m.name + ': Auto Battle targets it now');
                left.splice(j, 1);
                break;
            }
        }
        if (left.length !== names.length) { window.autoBattleWatchNames = left; saveSettings(); }
    }

    /* ---- Win Chance ----------------------------------------------------- */
    // A logistic model trained on the Battle Log (tools/aethric-fight-model/train.py --write
    // rewrites the block below). Its features are computed from the live battle numbers, so the
    // chance moves every turn. Single-foe world, boss and dungeon fights only (what it was trained on).
    // FIGHT_MODEL:BEGIN (generated by tools/aethric-fight-model/train.py)
    var FIGHT_MODEL = {"version": 1, "trained_on": 47798, "intercept": -4.8385, "features": ["level_gap", "hits_to_kill", "foe_vs_hero_hp", "hero_hp_frac", "hero_ward_frac", "hero_mana_frac", "kind_win_rate", "kind_known", "is_boss", "is_berserk", "is_arisen", "is_gleaming", "dungeon", "kind_hit_frac"], "weights": [-1.7827, -0.4583, 0.0, 2.5177, 0.0, 0.6523, 6.318, 0.3477, 0.0646, -4.4401, -0.7193, -0.5854, 0.4269, -2.7687], "prior": [4.0, 5.0]};
    // FIGHT_MODEL:END

    function setFightModel(m) { FIGHT_MODEL = m; }

    function clamp01(v) { return v > 1 ? 1 : v > 0 ? v : 0; }

    function fightFeatures(view) {
        var battle = view && view.battle;
        var h = battleHero(view);
        if (!battle || !h) return null;
        if (battle.battleType && !/^(world:monster|world:boss|gauntlet)$/.test(battle.battleType)) return null;
        if (battle.isArenaBattle || battle.isRaid) return null;
        var foes = battleOpponents(battle).filter(function (o) { return o && o.hp > 0; });
        if (foes.length !== 1) return null;
        var f = view.target && view.target.uuid === foes[0].uuid ? view.target : foes[0];
        var u = window.currentUser || {};
        // Attack or magic, whichever the hero hits with (mages: magic).
        var attack = Math.max(1, Number(u.attack) || 1, Number(u.magic) || 1);
        var stats = (readStored(MOB_STATS_KEY) || {})[f.name] || {};
        var prior = (FIGHT_MODEL && FIGHT_MODEL.prior) || [4, 5];
        var kn = Number(stats.fights) || 0, kw = Number(stats.wins) || 0;
        var heroTot = (Number(h.total_hp) || 1) + (Number(h.total_ward) || 0);
        var foeTot = (Number(f.total_hp) || 1) + (Number(f.total_ward) || 0);
        var ratio = function (a, b) { return b ? clamp01(Number(a) / Number(b)) : 1; };
        return {
            level_gap: ((Number(f.level) || 0) - (Number(u.level) || 0)) / 50,
            hits_to_kill: Math.log(1 + ((Number(f.hp) || 0) + (Number(f.current_ward) || 0)) / attack),
            foe_vs_hero_hp: Math.log(Math.max(1, foeTot) / Math.max(1, heroTot)),
            hero_hp_frac: ratio(h.hp, h.total_hp),
            hero_ward_frac: ratio(h.current_ward, h.total_ward),
            hero_mana_frac: ratio(h.mana, h.total_mana),
            kind_win_rate: (kw + prior[0]) / (kn + prior[1]),
            kind_known: Math.log(1 + kn),
            is_boss: f.is_boss || battle.isBoss ? 1 : 0,
            is_berserk: f.is_berserk ? 1 : 0,
            is_arisen: f.is_arisen ? 1 : 0,
            is_gleaming: f.is_gleaming ? 1 : 0,
            dungeon: battle.battleType === 'gauntlet' || battle.isGauntlet ? 1 : 0,
            // The hardest hit this kind dealt in an earlier fight, against what the hero has.
            kind_hit_frac: (Number(f.type_id && (readStored(FOE_HITS_KEY) || {})[f.type_id]) || 0) / Math.max(1, heroTot)
        };
    }

    // The chance (0..1) to win this fight from here, or null when the model does not apply.
    function winChance(view) {
        return modelChance(fightFeatures(view));
    }

    function modelChance(x) {
        var m = FIGHT_MODEL;
        if (!m || !Array.isArray(m.features) || !x) return null;
        var z = Number(m.intercept) || 0;
        for (var i = 0; i < m.features.length; i++) z += (Number(m.weights[i]) || 0) * (Number(x[m.features[i]]) || 0);
        return 1 / (1 + Math.exp(-z));
    }

    // A monster's HP + ward before the fight (the map shows only its level and flags). Within a
    // kind it grows as level^0.94 (168 kinds in the test hero's Battle Log), so a kind met before
    // is scaled from its last fight (90% of 4,358 fights within 2%). A new kind comes from a fit
    // on 4,590 logged fights (typically 9% off, 90% within x1.8). Arisen and berserk monsters are
    // bigger than their kind, so they are kept apart.
    var FOE_SIZE_KEY = 'gigaFoeSize';
    var FOE_SIZE_MAX = 400;
    var FOE_SIZE_LEVEL_EXP = 0.94;
    var FOE_SIZE_FIT = { intercept: 1.488, logLevel: 1.211, boss: 1.465, arisen: 0.574, berserk: 0.818 };

    function foeSizeKey(o) {
        return o && o.type_id ? o.type_id + (o.is_arisen ? ':a' : '') + (o.is_berserk ? ':b' : '') : null;
    }

    function noteFoeSizes(gb) {
        var foes = battleOpponents(gb).filter(function (o) { return foeSizeKey(o) && Number(o.level) > 0 && Number(o.total_hp) > 0; });
        if (!foes.length) return;
        var all = readStored(FOE_SIZE_KEY) || {};
        for (var i = 0; i < foes.length; i++) {
            var k = foeSizeKey(foes[i]);
            delete all[k]; // newest last, so the oldest go first when full
            all[k] = [Number(foes[i].level), Number(foes[i].total_hp) + (Number(foes[i].total_ward) || 0)];
        }
        var keys = Object.keys(all);
        for (var j = 0; j < keys.length - FOE_SIZE_MAX; j++) delete all[keys[j]];
        writeStored(FOE_SIZE_KEY, all);
    }

    function foeSizeEstimate(m) {
        var level = Number(m && m.level) || 0;
        if (level <= 0) return null;
        var seen = (readStored(FOE_SIZE_KEY) || {})[foeSizeKey(m)];
        if (seen && seen[0] > 0 && seen[1] > 0) return seen[1] * Math.pow(level / seen[0], FOE_SIZE_LEVEL_EXP);
        var f = FOE_SIZE_FIT;
        return Math.exp(f.intercept + f.logLevel * Math.log(level) + (m.is_boss ? f.boss : 0) + (m.is_arisen ? f.arisen : 0) + (m.is_berserk ? f.berserk : 0));
    }

    // Win Chance before a fight, for a monster on the map: the same features as in the fight, with
    // the foe at full HP + ward (estimated). HP is taken as full: Heal Before Fights, potions and the
    // town after a defeat restore it (rating at 1 HP right after a defeat picked easy monsters at
    // 0.79 that opened at 0.98). Mana is taken as it is: nothing refills it between fights (the
    // test warrior opened 23 of 30 fights at 6-14% mana, rated 0.35+ on a full-mana guess, opened
    // at 0.20 and won 7%). Gleaming is not shown on the map.
    function mapMobChance(m) {
        var size = foeSizeEstimate(m);
        if (!size) return null;
        var u = window.currentUser || {};
        var h = liveHero() || u;
        var attack = Math.max(1, Number(u.attack) || 1, Number(u.magic) || 1);
        var heroTot = (Number(u.hp) || 1) + (Number(u.ward) || 0);
        var stats = (readStored(MOB_STATS_KEY) || {})[m.name] || {};
        var prior = (FIGHT_MODEL && FIGHT_MODEL.prior) || [4, 5];
        var kn = Number(stats.fights) || 0, kw = Number(stats.wins) || 0;
        var mana = h.current_mana != null ? h.current_mana : u.current_mana;
        var maxMana = Number(h.mana || u.mana) || 0;
        return modelChance({
            level_gap: ((Number(m.level) || 0) - (Number(u.level) || 0)) / 50,
            hits_to_kill: Math.log(1 + size / attack),
            foe_vs_hero_hp: Math.log(Math.max(1, size) / Math.max(1, heroTot)),
            hero_hp_frac: 1,
            hero_ward_frac: 1,
            hero_mana_frac: maxMana > 0 && mana != null ? clamp01(Number(mana) / maxMana) : 1,
            kind_win_rate: (kw + prior[0]) / (kn + prior[1]),
            kind_known: Math.log(1 + kn),
            is_boss: m.is_boss ? 1 : 0,
            is_berserk: m.is_berserk ? 1 : 0,
            is_arisen: m.is_arisen ? 1 : 0,
            is_gleaming: 0,
            dungeon: 0,
            kind_hit_frac: (Number(m.type_id && (readStored(FOE_HITS_KEY) || {})[m.type_id]) || 0) / Math.max(1, heroTot)
        });
    }

    // Edge Fights (for a test hero): right-bar monsters the model rates EDGE_MIN..EDGE_MAX before
    // the fight. Those fights teach the model most (the log had ~4% losses, most of them flees),
    // so they are fought to the end. Each pick is remembered by map id (= the battle's entityId).
    // 35%, not 50%: after the retrain (17,819 fights) the test warrior's tier-8 map held 9 of 91
    // monsters in 50-85%, and edge picks fell from ~8 a minute to 4 in 9 minutes.
    var EDGE_MIN = 0.35;
    var EDGE_MAX = 0.85;
    var EDGE_PICK_MS = 10 * 60000;
    var edgePicks = {};

    function edgeMobs(els) {
        var api = window.gigaSceneApi;
        var known = api && typeof api.mobs === 'function' ? api.mobs() || [] : [];
        var byId = {};
        for (var i = 0; i < known.length; i++) if (known[i] && known[i].id) byId[known[i].id] = known[i];
        var now = Date.now();
        for (var old in edgePicks) if (now - edgePicks[old] > EDGE_PICK_MS) delete edgePicks[old];
        return els.filter(function (el) {
            var id = el.getAttribute('id');
            var p = byId[id] ? mapMobChance(byId[id]) : null;
            if (p == null || p < EDGE_MIN || p > EDGE_MAX) return false;
            edgePicks[id] = now;
            return true;
        });
    }

    function isEdgeFight(battle) {
        var id = battle && battle.entityId;
        return !!(id && edgePicks[id] && Date.now() - edgePicks[id] <= EDGE_PICK_MS);
    }

    // Trust Win Chance: Auto Exit (in the battle view) asks before it leaves a fight; while the
    // live chance is at least winChanceKeep the hero fights on. One toast per fight. Edge Fights:
    // an edge fight is always fought to the end, so the log gets its real result.
    var keepToldFor = null;
    window.gigaKeepFighting = function (view) {
        var key = view && view.battle ? view.battle.uuid + ':' + foeKey(view.battle) : null;
        if (window.edgeFights && view && isEdgeFight(view.battle)) {
            if (key !== keepToldFor) {
                keepToldFor = key;
                notify('Edge fight: fighting to the end (Auto Exit would have fled)');
            }
            return true;
        }
        if (!window.trustWinChance) return false;
        var p = winChance(view);
        var keep = Number(window.winChanceKeep) || 0.75;
        if (p == null || p < keep) return false;
        if (key !== keepToldFor) {
            keepToldFor = key;
            notify('Win ' + Math.round(p * 100) + '%: fighting on (Auto Exit would have fled)');
        }
        return true;
    };

    function updateWinChance() {
        var el = document.getElementById('giga-win-chance');
        var view = window.inBattle ? window.gigaBattle : null;
        var p = window.showWinChance && view ? winChance(view) : null;
        if (p == null) { if (el) el.style.display = 'none'; return; }
        if (!el) {
            el = document.createElement('div');
            el.id = 'giga-win-chance';
            el.className = 'giga-win-chance';
            document.body.appendChild(el);
        }
        var pct = Math.round(p * 100);
        el.textContent = 'Win ' + pct + '%';
        el.style.display = '';
        el.style.background = pct >= 85 ? 'rgba(46,125,50,.88)' : pct >= 60 ? 'rgba(180,130,20,.9)' : 'rgba(183,28,28,.9)';
        el.title = 'Model trained on ' + (FIGHT_MODEL.trained_on || '?') + ' logged fights';
    }

    // Session XP from the hero's own total (fights, quests and rewards alike); gold and orns from fights.
    var sessionXpStart = null;
    function heroXpKnown() {
        return window.currentUser && typeof window.currentUser.experience === 'number';
    }
    function sessionXp() {
        if (!heroXpKnown()) return Number(window.totalExperience) || 0;
        if (sessionXpStart === null) sessionXpStart = window.currentUser.experience - (Number(window.totalExperience) || 0);
        return Math.max(0, window.currentUser.experience - sessionXpStart);
    }

    function mobScore(s) {
        return s && s.ms > 0 ? Math.round(s.xp / s.ms * 60000) : 0;
    }

    // Safety net: a battle view on screen, not finished or closed, while inBattle is false means
    // nothing plays its turns (seen live twice in dungeons). After 3 s it counts as a fight again.
    var BATTLE_ORPHAN_MS = 3000;
    var battleOrphanSince = 0;

    function healOrphanBattle(now) {
        var v = window.gigaBattle;
        var orphan = v && v.battle && !v.finished && !v.gigaClosed && !v.replay && !window.inBattle;
        if (!orphan) { battleOrphanSince = 0; return; }
        if (!battleOrphanSince) { battleOrphanSince = now; return; }
        if (now - battleOrphanSince < BATTLE_ORPHAN_MS) return;
        battleOrphanSince = 0;
        window.inBattle = true;
    }

    function trackFights(now) {
        healOrphanBattle(now);
        sessionXp(); // starts the session XP count at page load, not when the Filters tab opens
        var gb = window.inBattle && window.gigaBattle && window.gigaBattle.battle;
        if (gb && gb.uuid) {
            if (!currentFight || currentFight.uuid !== gb.uuid || currentFight.foes !== foeKey(gb)) {
                // A new fight right after the last one (within one tick): finish that one first.
                if (currentFight) finishFight(currentFight, now);
                currentFight = startFight(gb, now);
            }
            noteFightState(currentFight, gb);
            return;
        }
        if (window.inBattle || !currentFight) return;
        var fight = currentFight;
        currentFight = null;
        finishFight(fight, now);
    }

    function startFight(gb, now, view) {
        var foe = null;
        var opp = gb.opponents || {};
        for (var k in opp) if (Object.prototype.hasOwnProperty.call(opp, k) && opp[k] && opp[k].name) { foe = opp[k].name; break; }
        // World raids end without a kill by design and arena foes are other players: their
        // fights count in the stats but never for Skip Losing Monsters.
        var special = gb.battleType === 'worldraid' || gb.battleType === 'arena' || !!gb.isArenaBattle;
        var fight = { uuid: gb.uuid, foes: foeKey(gb), name: foe, at: now, result: null, special: special,
            log: window.recordBattles ? battleLogStart(gb, now, view) : null, hits: window.recordBattles ? [] : null };
        noteFoeSizes(gb);
        noteFightState(fight, gb);
        return fight;
    }

    // What both sides had at the last look (the battle object is gone when it closes).
    function noteFightState(fight, gb) {
        var gv = window.gigaBattle;
        var heroNow = battleHero(gv);
        if (heroNow) { fight.lastHeroHp = heroNow.hp; fight.lastHeroMana = heroNow.mana; }
        fight.lastFoesHp = battleOpponents(gb).map(function (o) { return o.hp; });
    }

    // A flee in which nobody dealt damage or broke ward (out of mana, Auto Exit at once) says
    // nothing about the monster: it is not a result for Skip Losing Monsters. Known only when the
    // hits are recorded (Record Battles).
    function noContactFlee(fight, kind) {
        if (kind !== 'flees' || !Array.isArray(fight.hits)) return false;
        for (var i = 0; i < fight.hits.length; i++) {
            var h = fight.hits[i];
            if (h && ((Number(h.dmg) || 0) > 0 || (Number(h.ward) || 0) > 0)) return false;
        }
        return true;
    }

    function finishFight(fight, now) {
        if (currentFight === fight) currentFight = null;
        var session = window.gigaSessionStats;
        var r = fight.result;
        var kind = !r ? 'flees' : r.won ? 'wins' : 'losses';
        session.fights++;
        session[kind]++;
        if (window.recordBattles) battleLogFinish(fight, kind, r, now);
        if (r && r.won) {
            window.totalGold = (Number(window.totalGold) || 0) + (Number(r.gold) || 0);
            window.totalOrns = (Number(window.totalOrns) || 0) + (Number(r.orns) || 0);
            if (!heroXpKnown()) window.totalExperience = (Number(window.totalExperience) || 0) + (Number(r.exp) || 0);
        }
        if (!fight.name) return;
        var all = readStored(MOB_STATS_KEY) || {};
        var s = all[fight.name] || { fights: 0, wins: 0, flees: 0, losses: 0, xp: 0, ms: 0 };
        s.fights++;
        s[kind]++;
        if (!fight.special && !noContactFlee(fight, kind)) {
            var tierNow = questHeroTier();
            if (s.rt !== tierNow) s.r = '';
            s.r = ((s.r || '') + (kind === 'wins' ? 'w' : kind === 'flees' ? 'f' : 'l')).slice(-LOSING_MOB_RECENT);
            s.rt = tierNow;
        }
        s.xp += r && r.won ? Number(r.exp) || 0 : 0;
        s.ms += Math.max(0, now - fight.at);
        all[fight.name] = s;
        var names = Object.keys(all);
        if (names.length > MOB_STATS_MAX) {
            names.sort(function (a, b) { return all[a].fights - all[b].fights; });
            for (var i = 0; i < names.length - MOB_STATS_MAX; i++) delete all[names[i]];
        }
        writeStored(MOB_STATS_KEY, all);
    }

    // Skip Losing Monsters: a kind whose last LOSING_MOB_MIN_FIGHTS+ fights at the hero's current
    // tier were won under LOSING_MOB_MAX_WIN of the time (fled from or lost to the rest) is not
    // fought, hunted or taken as a guild quest any more. Only the last LOSING_MOB_RECENT results
    // count (`r`, reset when the hero's tier changes: `rt`), so old fights from weaker days do not,
    // and a tier-up gives every kind another chance. Filters > Retry forgets one kind's record.
    var LOSING_MOB_MIN_FIGHTS = 5;
    var LOSING_MOB_MAX_WIN = 0.2;
    var LOSING_MOB_RECENT = 10;

    function isLosingRecord(s, tier) {
        var r = s && typeof s.r === 'string' ? s.r : '';
        if (r.length < LOSING_MOB_MIN_FIGHTS) return false;
        if (s.rt != null && tier > s.rt) return false;
        return r.split('w').length - 1 < r.length * LOSING_MOB_MAX_WIN;
    }

    function losingMobs() {
        var all = readStored(MOB_STATS_KEY) || {};
        var tier = questHeroTier();
        return Object.keys(all).filter(function (n) { return isLosingRecord(all[n], tier); }).sort()
            .map(function (n) {
                var r = all[n].r;
                var count = function (c) { return r.split(c).length - 1; };
                return { name: n, recent: r.length, wins: count('w'), flees: count('f'), losses: count('l') };
            });
    }

    // {name: true} of the kinds to skip, or null when the switch is off or none qualify.
    function losingNameSet() {
        if (!window.skipLosingMobs) return null;
        var list = losingMobs();
        if (!list.length) return null;
        var out = {};
        for (var i = 0; i < list.length; i++) out[list[i].name] = true;
        return out;
    }

    // Retry: forget the recent results only (the XP record stays for Prefer Best Monsters).
    function forgetMobStats(name) {
        var all = readStored(MOB_STATS_KEY) || {};
        if (!all[name]) return;
        all[name].r = '';
        writeStored(MOB_STATS_KEY, all);
    }

    // The monster a guild/tracker kill task names ("Defeat Gheist" -> "Gheist").
    function killTaskMonster(t) {
        return String((t && (t.label || t.subjectId || t.subject_id)) || '').replace(/^Defeat\s+/, '').trim();
    }

    // Among the mobs in reach, the name with the most XP per minute; monsters fought 3+ times and
    // won less than half of the time are left out; never-fought ones get the best known score so
    // they are tried.
    function bestMobs(mobs, api) {
        var stats = readStored(MOB_STATS_KEY) || {};
        var me = api.origin();
        var list = typeof api.mobs === 'function' ? api.mobs() || [] : [];
        var nameOf = {};
        for (var i = 0; i < list.length; i++) if (list[i] && list[i].id) nameOf[list[i].id] = list[i].name;
        var top = 0;
        for (var n in stats) if (Object.prototype.hasOwnProperty.call(stats, n)) top = Math.max(top, mobScore(stats[n]));
        var best = [], bestScore = -1;
        for (var m = 0; m < mobs.length; m++) {
            var id = mobs[m].getAttribute('id');
            var pos = api.mob(id);
            if (!me || !pos || tileDistance(me, pos) > fightReach(api, id)) continue;
            var s = stats[nameOf[id]];
            if (s && s.fights >= 3 && s.wins / s.fights < 0.5) continue;
            var score = s && s.fights >= 2 ? mobScore(s) : top;
            if (score > bestScore) { best = [mobs[m]]; bestScore = score; }
            else if (score === bestScore) best.push(mobs[m]);
        }
        return best;
    }

    // Freeze guard: with automation on, no hero movement and no XP for 10 minutes means the game
    // is stuck (a card left open, a map that stopped answering). Close cards first; still stuck two
    // minutes later, reload the game (at most every 20 minutes).
    var FREEZE_STUCK_MS = 10 * 60000;
    var FREEZE_RELOAD_AFTER_MS = 2 * 60000;
    var FREEZE_RELOAD_GAP_MS = 20 * 60000;
    var FREEZE_KEY = 'gigaLastRecover';
    var freezeState = { key: null, since: 0, cleared: false };

    function freezeGuardCheck(now) {
        var active = window.autoRecover && (window.activateAutoBattle || window.autoQuest || window.autoFisher);
        if (!active) { freezeState = { key: null, since: now, cleared: false }; return; }
        var api = window.gigaSceneApi;
        var pos = api && typeof api.origin === 'function' ? api.origin() : null;
        var hero = window.currentUser || {};
        var town = window.gigaTownApi && typeof window.gigaTownApi.uuid === 'function' ? window.gigaTownApi.uuid() : '';
        var key = (pos ? pos.x + ',' + pos.y : 'town:' + town) + '|' + hero.experience + '|' + (window.inBattle ? 'b' : '');
        if (key !== freezeState.key) { freezeState = { key: key, since: now, cleared: false }; return; }
        var idle = now - freezeState.since;
        if (idle < FREEZE_STUCK_MS) return;
        if (!freezeState.cleared) {
            freezeState.cleared = true;
            var btn = findClickableByText('Continue') || findClickableByText('Choose later');
            if (btn) { try { btn.click(); } catch (e) { /* ignore */ } }
            return;
        }
        if (idle < FREEZE_STUCK_MS + FREEZE_RELOAD_AFTER_MS) return;
        var last = Number(readStored(FREEZE_KEY));
        if (last && now - last < FREEZE_RELOAD_GAP_MS) return;
        writeStored(FREEZE_KEY, now);
        freezeState = { key: null, since: now, cleared: false };
        notify('No movement or XP for 12 minutes: reloading the game');
        try { if (window.location && typeof window.location.reload === 'function') window.location.reload(); } catch (e) { /* ignore */ }
    }

    if (typeof setInterval === 'function') {
        setInterval(function () { try { trackFights(Date.now()); } catch (e) { /* ignore */ } }, 1000);
        setInterval(function () { try { updateWinChance(); } catch (e) { /* ignore */ } }, 400);
        setInterval(function () { try { performExpPotion(Date.now()); } catch (e) { /* ignore */ } }, 1000);
        setInterval(function () { try { freezeGuardCheck(Date.now()); } catch (e) { /* ignore */ } }, 30000);
        setInterval(function () { try { sendBattleLog(Date.now()); } catch (e) { /* ignore */ } }, 60000);
    }

    /* ---- Auto Fisher ---------------------------------------------------- */
    // Uses a Fishing Line from the bag, lets the fishing hook catch each polled interaction,
    // fights fish battles, and recasts until turned off or out of lines.
    var FISH_CAST_INTERVAL_MS = 2500;

    function isFishingScene() {
        return !!(document.getElementById('fishing-elm-node') || document.querySelector('.fishing'));
    }

    function fishingLineItem(player) {
        var items = player && player.inventory;
        if (!items || !items.length) return null;
        for (var i = 0; i < items.length; i++) {
            var item = items[i];
            if (!item || !item.id) continue;
            if (typeof item.action_key !== 'string' || item.action_key.indexOf('fish_') !== 0) continue;
            if (item.count !== undefined && !(item.count > 0)) continue;
            return item;
        }
        return null;
    }

    // The fishing scene records the uuid of each battle a catch starts (common bundle).
    function isFishingBattle(view) {
        var uuid = view && view.battle && view.battle.uuid;
        return !!uuid && uuid === window.gigaFishingBattle;
    }

    function performAutoFish() {
        if (!window.autoFisher || window.gigaRefillActive || window.autoQuest || window.gigaDungeonActive) return;
        // Fishing battles use the same turn automation; Auto Battle fights them when it is on.
        // Any other fight (one the player started, a monster ambush) is left to the player.
        if (window.inBattle) {
            if (!window.activateAutoBattle && isFishingBattle(window.gigaBattle)) doBattleTurn();
            return;
        }
        if (window.gigaTourActive) return; // a town tour owns the map: cast no new line
        if (isFishingScene()) return;
        if (!window.gigaSceneApi) return; // wait until the world map is back
        var now = Date.now();
        if (now - lastFishCastAt < FISH_CAST_INTERVAL_MS) return;
        var player = window.gigaPlayer;
        if (!player || player.loading || typeof player.useItem !== 'function') return;
        var line = fishingLineItem(player);
        if (!line) {
            if (!noLinesNotified) {
                notify('No fishing lines left');
                noLinesNotified = true;
            }
            return;
        }
        noLinesNotified = false;
        lastFishCastAt = now;
        player.useItem(line);
    }

    function autoFisherTick() {
        if (!window.autoFisher) { fisherTimer = null; return; }
        try { performAutoFish(); } catch (e) { console.warn('[GigaQuickHacks] autoFisher error:', e); }
        fisherTimer = setTimeout(autoFisherTick, 1000);
    }

    function syncAutoFisher() {
        if (window.autoFisher && !fisherTimer) { lastFishCastAt = 0; noLinesNotified = false; autoFisherTick(); }
        if (!window.autoFisher && fisherTimer) { clearTimeout(fisherTimer); fisherTimer = null; }
    }

    /* ---- Potion Refill -------------------------------------------------- */
    // Buys chosen Health/Mana potions at the Origin Town Market when stock runs low.
    var REFILL_TIER_LABELS = { small: 'Small', large: 'Large', greater: 'Greater', super: 'Super', x: 'X' };
    var REFILL_TICK_MS = 1000;
    var REFILL_PHASE_TIMEOUT_MS = 20000;
    var REFILL_RETRY_MS = 300000;
    var refillTimer = null;
    var refill = null;
    var refillNextAt = 0;
    window.gigaRefillActive = false;

    function potionIconKey(icon) {
        var m = /(?:^|\/)(small|large|greater|super|x)_(health|mana)_potion\.png(?:[?#].*)?$/i.exec(String(icon || ''));
        return m ? (m[1].toLowerCase() + '_' + m[2].toLowerCase()) : null;
    }

    function heldPotionCount(inventory, key) {
        if (!inventory || !inventory.length) return 0;
        var total = 0;
        for (var i = 0; i < inventory.length; i++) {
            var item = inventory[i];
            if (!item || potionIconKey(item.icon) !== key) continue;
            var count = Number(item.count);
            if (!(count > 0)) continue;
            total += count;
        }
        return total;
    }

    function refillGoal(kind, tier, low, keep) {
        if (!tier || tier === 'off' || !REFILL_TIER_LABELS[tier]) return null;
        low = Number(low) || 0;
        keep = Number(keep) || 0;
        if (low <= 0 || keep <= 0) return null;
        return {
            key: tier + '_' + kind,
            name: REFILL_TIER_LABELS[tier] + ' ' + (kind === 'health' ? 'Health' : 'Mana') + ' Potion',
            low: low,
            keep: Math.max(low, keep)
        };
    }

    function activePotionRefillGoals() {
        var goals = [];
        var health = refillGoal('health', window.potionRefillHealth, window.potionRefillHealthLow, window.potionRefillHealthKeep);
        if (health) goals.push(health);
        var mana = refillGoal('mana', window.potionRefillMana, window.potionRefillManaLow, window.potionRefillManaKeep);
        if (mana) goals.push(mana);
        return goals;
    }

    function purchaseQuantity(need, item, gold) {
        if (!item || !(need > 0)) return 0;
        if (item.quantity != null && !(item.quantity > 0)) return 0;
        var price = Number(item.price);
        if (!(price > 0)) return 0;
        var affordable = Math.floor((Number(gold) || 0) / price);
        var stock = item.quantity != null ? Number(item.quantity) : need;
        var qty = Math.min(need, affordable, stock);
        return qty > 0 ? qty : 0;
    }

    function potionInventory() {
        var player = window.gigaPlayer;
        return (player && player.inventory) || null;
    }

    function potionGold() {
        var market = window.gigaMarket;
        if (market && market.user && typeof market.user.gold === 'number') return market.user.gold;
        var player = window.gigaPlayer;
        if (player && player.user && typeof player.user.gold === 'number') return player.user.gold;
        var hero = liveHero();
        if (hero && typeof hero.gold === 'number') return hero.gold;
        return 0;
    }

    function marketPotionItem(inventory, key) {
        if (!inventory || !inventory.length) return null;
        for (var i = 0; i < inventory.length; i++) {
            var item = inventory[i];
            if (!item || item.type !== 'useable') continue;
            if (potionIconKey(item.icon) !== key) continue;
            if (item.quantity != null && !(item.quantity > 0)) continue;
            return item;
        }
        return null;
    }

    // Potions are sold by the Shop (type 0): the player's Shop building in Origin Town
    // (`shop_type`) or a static town shop (numeric `type`). Type 40 is the Market modal.
    function isPotionShop(shop) {
        if (!shop) return false;
        var kind = shop.shop_type != null ? shop.shop_type : (typeof shop.type === 'number' ? shop.type : null);
        if (kind === null || kind === '') return false;
        kind = Number(kind);
        return kind === 0 || kind === 40;
    }

    function setRefillPhase(phase) {
        if (!refill) return;
        refill.phase = phase;
        refill.phaseAt = Date.now();
    }

    function startRefillTrip(goals) {
        var held = potionInventory() || [];
        var queue = [];
        var heldAtStart = {};
        for (var i = 0; i < goals.length; i++) {
            var goal = goals[i];
            var count = heldPotionCount(held, goal.key);
            heldAtStart[goal.key] = count;
            if (count < goal.keep) {
                queue.push({ key: goal.key, name: goal.name, keep: goal.keep });
            }
        }
        refill = {
            phase: 'start',
            phaseAt: Date.now(),
            heldAtStart: heldAtStart,
            queue: queue,
            index: 0,
            bought: [],
            short: [],
            waiting: false,
            shopUuid: null,
            startedInHome: false,
            enteredTown: false,
            town: 'home',
            townName: 'Origin Town',
            fallbackUsed: false
        };
        window.gigaRefillActive = true;
    }

    // Origin Town has no potion shop, cannot be entered or never opens: go to the nearest town
    // shop the shop catalog (Tour All Towns, Auto Quests) knows sells a potion on the trip's list.
    // Shop (0) and Market (40) only: their components carry the buy bridge. Once per trip.
    function refillFallbackShop() {
        var shops = (readStored(QUEST_SHOPS_KEY) || {}).shops || {};
        var wanted = {};
        for (var q = 0; q < refill.queue.length; q++) wanted[refill.queue[q].key] = true;
        var api = window.gigaSceneApi;
        var me = api && typeof api.origin === 'function' ? api.origin() : null;
        var best = null, bestD = Infinity;
        var keys = Object.keys(shops);
        for (var i = 0; i < keys.length; i++) {
            var s = shops[keys[i]];
            if (!s || !s.town || s.town === 'home' || s.trader || (s.type !== 0 && s.type !== 40) || !Array.isArray(s.items)) continue;
            var sells = false;
            for (var j = 0; j < s.items.length && !sells; j++) {
                var it = s.items[j];
                if (it && wanted[potionIconKey(it.icon)] && !(it.quantity != null && !(Number(it.quantity) > 0))) sells = true;
            }
            if (!sells) continue;
            var tile = api && typeof api.townTile === 'function' ? api.townTile(s.town) : null;
            var d = me && tile ? tileDistance(me, tile) : 1e9;
            if (d < bestD) { best = { town: s.town, townName: s.townName || s.town, shopUuid: keys[i] }; bestD = d; }
        }
        return best;
    }

    function tryRefillFallback(reason) {
        if (!refill || refill.fallbackUsed) return false;
        var fb = refillFallbackShop();
        if (!fb) return false;
        refill.fallbackUsed = true;
        refill.town = fb.town;
        refill.townName = fb.townName;
        refill.shopUuid = fb.shopUuid;
        refill.enteredTown = false;
        refill.startedInHome = false;
        notify(reason + '; buying at ' + fb.townName + ' instead');
        try {
            if (window.gigaMarket && window.gigaMarket.shop && typeof window.gigaMarket.closeShop === 'function') window.gigaMarket.closeShop();
        } catch (e) { /* ignore */ }
        var townApi = window.gigaTownApi;
        if (townApi && typeof townApi.leave === 'function') {
            try { townApi.leave(); } catch (e) { /* ignore */ }
            setRefillPhase('wait-world');
        } else {
            setRefillPhase('start');
        }
        return true;
    }

    function finalizeRefill(failMessage) {
        if (!refill) {
            window.gigaRefillActive = false;
            return;
        }
        if (refill.bought.length && window.gigaSessionStats) window.gigaSessionStats.refills++;
        var boughtTotals = {};
        for (var i = 0; i < refill.bought.length; i++) {
            var bought = refill.bought[i];
            boughtTotals[bought.key] = (boughtTotals[bought.key] || 0) + bought.qty;
        }
        var stillShort = [];
        for (var q = 0; q < refill.queue.length; q++) {
            var goal = refill.queue[q];
            var after = (refill.heldAtStart[goal.key] || 0) + (boughtTotals[goal.key] || 0);
            if (after < goal.keep) {
                stillShort.push({ key: goal.key, name: goal.name, missing: goal.keep - after });
            }
        }
        var message = '';
        if (refill.bought.length) {
            var boughtParts = [];
            for (var b = 0; b < refill.bought.length; b++) {
                boughtParts.push(refill.bought[b].qty + ' ' + refill.bought[b].name);
            }
            message = 'Refilled ' + boughtParts.join(', ');
        }
        if (failMessage) {
            message = message ? message + '; ' + failMessage : failMessage;
        } else if (stillShort.length) {
            var shortParts = [];
            for (var s = 0; s < stillShort.length; s++) {
                shortParts.push(stillShort[s].name + ' (' + stillShort[s].missing + ' short)');
            }
            var shortText = 'Short on ' + shortParts.join(', ');
            message = message ? message + '; ' + shortText : shortText;
        }
        if (message) notify(message);
        refillNextAt = stillShort.length ? Date.now() + REFILL_RETRY_MS : 0;
        refill = null;
        window.gigaRefillActive = false;
    }

    function abortRefill(message) {
        if (refill) {
            try {
                if (window.gigaMarket && typeof window.gigaMarket.closeShop === 'function') window.gigaMarket.closeShop();
            } catch (e) { /* ignore */ }
            if (refill.enteredTown && window.gigaTownApi && typeof window.gigaTownApi.leave === 'function') {
                try { window.gigaTownApi.leave(); } catch (e) { /* ignore */ }
            }
        }
        finalizeRefill(message);
    }

    function advanceRefillTrip(now) {
        if (!refill) return;
        if (now - refill.phaseAt > REFILL_PHASE_TIMEOUT_MS) {
            if (refill.phase !== 'close' && refill.phase !== 'wait-world-exit' &&
                tryRefillFallback(refill.townName + ' did not open')) return;
            abortRefill('Potion refill timed out');
            return;
        }
        var townApi = window.gigaTownApi;
        var sceneApi = window.gigaSceneApi;
        switch (refill.phase) {
            case 'start':
                if (townApi) {
                    if (townApi.uuid && townApi.uuid() === refill.town) {
                        refill.startedInHome = true;
                        setRefillPhase('wait-town');
                    } else {
                        if (typeof townApi.leave === 'function') townApi.leave();
                        setRefillPhase('wait-world');
                    }
                } else if (sceneApi && typeof sceneApi.enterTown === 'function') {
                    // The map bridge's entry (teleport to the gate and enter), the same one the town
                    // tour uses: goToTown waits for a map refresh callback that does not always come
                    // (Origin Town 'did not open' on the test account). enter-town waits for the mount.
                    setRefillPhase('enter-town');
                    var entered = false;
                    try { entered = sceneApi.enterTown(refill.town) !== false; } catch (e) { entered = false; }
                    if (!entered) {
                        var cannot = 'Could not enter ' + refill.townName;
                        if (!tryRefillFallback(cannot)) finalizeRefill(cannot);
                    }
                } else if (sceneApi && typeof sceneApi.goToTown === 'function') {
                    setRefillPhase('enter-town');
                    var failEnter = function () {
                        if (!refill) return;
                        var why = 'Could not enter ' + refill.townName;
                        if (!tryRefillFallback(why)) finalizeRefill(why);
                    };
                    try {
                        var tripTown = refill.town;
                        sceneApi.goToTown(tripTown, function () {
                            if (!refill || refill.town !== tripTown) return;
                            refill.enteredTown = true;
                            setRefillPhase('wait-town');
                        }, function () {
                            if (!refill || refill.town !== tripTown) return;
                            failEnter();
                        });
                    } catch (e) {
                        failEnter();
                    }
                } else {
                    finalizeRefill('Potion refill failed');
                }
                break;
            case 'wait-world':
                if (!window.gigaTownApi && window.gigaSceneApi && typeof window.gigaSceneApi.goToTown === 'function') {
                    setRefillPhase('start');
                }
                break;
            case 'enter-town':
                if (townApi && townApi.uuid && townApi.uuid() === refill.town &&
                    (!townApi.loaded || townApi.loaded())) {
                    refill.enteredTown = true;
                    setRefillPhase('wait-town');
                }
                break;
            case 'wait-town':
                if (townApi && townApi.uuid && townApi.uuid() === refill.town &&
                    (!townApi.loaded || townApi.loaded())) {
                    setRefillPhase('find-market');
                }
                break;
            case 'find-market': {
                var shops = (townApi && townApi.shops && townApi.shops()) || [];
                var market = null;
                for (var i = 0; i < shops.length; i++) {
                    if (shops[i] && refill.shopUuid && shops[i].uuid === refill.shopUuid) { market = shops[i]; break; }
                }
                for (var k = 0; !market && k < shops.length; k++) {
                    if (isPotionShop(shops[k])) market = shops[k];
                }
                if (!market) {
                    var noMarket = 'No Market in ' + refill.townName;
                    if (tryRefillFallback(noMarket)) break;
                    if (refill.enteredTown && townApi && typeof townApi.leave === 'function') {
                        try { townApi.leave(); } catch (e) { /* ignore */ }
                    }
                    finalizeRefill(noMarket);
                    break;
                }
                refill.shopUuid = market.uuid;
                try {
                    townApi.openShop(market);
                } catch (e) {
                    finalizeRefill('Could not open the Market');
                    break;
                }
                setRefillPhase('wait-shop');
                break;
            }
            case 'wait-shop': {
                var mkt = window.gigaMarket;
                if (mkt && mkt.shop && (!refill.shopUuid || mkt.shop.uuid === refill.shopUuid) && !mkt.loading) {
                    setRefillPhase('buy');
                }
                break;
            }
            case 'buy':
                if (refill.waiting) break;
                if (!window.gigaMarket) { finalizeRefill('Market closed'); break; }
                if (window.gigaMarket.loading) break;
                if (refill.index >= refill.queue.length) { setRefillPhase('close'); break; }
                {
                    var goal = refill.queue[refill.index];
                    var held = heldPotionCount(potionInventory(), goal.key);
                    var need = goal.keep - held;
                    if (need <= 0) { refill.index += 1; break; }
                    var inventory = (window.gigaMarket.shop && window.gigaMarket.shop.inventory) || [];
                    var item = marketPotionItem(inventory, goal.key);
                    // This shop does not sell it at all (a new Origin Town shop sells little): buy at
                    // the nearest known shop that does, once per trip, if nothing was bought here yet.
                    if (!item && !refill.bought.length && tryRefillFallback(refill.townName + ' does not sell ' + goal.name)) break;
                    var qty = purchaseQuantity(need, item, potionGold());
                    if (!qty) {
                        refill.short.push({ key: goal.key, name: goal.name, want: need });
                        refill.index += 1;
                        break;
                    }
                    if (typeof window.gigaMarket.gigaBuy !== 'function') {
                        finalizeRefill('Market unavailable');
                        break;
                    }
                    refill.waiting = true;
                    (function (buyGoal, buyQty, buyNeed, buyItem, indexAtBuy) {
                        var finish = function (ok) {
                            if (!refill || refill.index !== indexAtBuy) return;
                            refill.waiting = false;
                            if (ok) {
                                refill.bought.push({ key: buyGoal.key, name: buyGoal.name, qty: buyQty });
                                if (buyItem.quantity != null) {
                                    buyItem.quantity = Math.max(0, Number(buyItem.quantity) - buyQty);
                                }
                            } else if (!refill.retried) {
                                // One refusal can be the shop busy with another request (seen live:
                                // Auto Junk's sale at the same shop a moment earlier): try once more.
                                refill.retried = true;
                                return;
                            } else {
                                refill.short.push({ key: buyGoal.key, name: buyGoal.name, want: buyNeed });
                            }
                            refill.index += 1;
                        };
                        try {
                            window.gigaMarket.gigaBuy(buyItem, buyQty, finish);
                        } catch (e) {
                            finish(false);
                        }
                    })(goal, qty, need, item, refill.index);
                }
                break;
            case 'close':
                if (window.gigaMarket && typeof window.gigaMarket.closeShop === 'function') {
                    try { window.gigaMarket.closeShop(); } catch (e) { /* ignore */ }
                }
                if (refill.enteredTown && window.gigaTownApi && typeof window.gigaTownApi.leave === 'function') {
                    try { window.gigaTownApi.leave(); } catch (e) { /* ignore */ }
                    setRefillPhase('wait-world-exit');
                } else {
                    finalizeRefill();
                }
                break;
            case 'wait-world-exit':
                if (!window.gigaTownApi && window.gigaSceneApi) {
                    finalizeRefill();
                }
                break;
            default:
                finalizeRefill('Potion refill failed');
        }
    }

    function performPotionRefill() {
        if (!window.autoPotionRefill) return;
        var now = Date.now();
        if (refill) {
            advanceRefillTrip(now);
            return;
        }
        if (window.gigaRefillActive) return; // another town trip (Auto Upgrade) is under way
        if (now < refillNextAt) return;
        if (window.inBattle || isFishingScene()) return;
        var inventory = potionInventory();
        if (!inventory) return;
        var goals = activePotionRefillGoals();
        if (!goals.length) return;
        var low = false;
        for (var i = 0; i < goals.length; i++) {
            if (heldPotionCount(inventory, goals[i].key) < goals[i].low) {
                low = true;
                break;
            }
        }
        if (!low) return;
        startRefillTrip(goals);
        advanceRefillTrip(now);
    }

    function autoRefillTick() {
        if (!window.autoPotionRefill) { refillTimer = null; return; }
        try { performPotionRefill(); } catch (e) { console.warn('[GigaQuickHacks] potionRefill error:', e); }
        if (window.autoPotionRefill) refillTimer = setTimeout(autoRefillTick, REFILL_TICK_MS);
        else refillTimer = null;
    }

    function syncAutoRefill() {
        if (window.autoPotionRefill && !refillTimer) {
            refillNextAt = 0;
            autoRefillTick();
        }
        if (!window.autoPotionRefill) {
            if (refillTimer) { clearTimeout(refillTimer); refillTimer = null; }
            if (refill) { refill = null; window.gigaRefillActive = false; }
            refillNextAt = 0;
        }
    }

    /* ---- Auto Quests ---------------------------------------------------- */
    var QUEST_TICK_MS = 1000;
    var QUEST_REFRESH_MS = 10000;
    var QUEST_TELEPORT_SETTLE_MS = 1500;
    var QUEST_EMPTY_LOCATION_WAIT_MS = 4000;
    var QUEST_CODEX_TTL_MS = 600000;
    var QUEST_ENGAGE_TIMEOUT_MS = 8000;
    var QUEST_DIALOG_CLICK_MS = 600;
    var QUEST_TALK_TRIED_MS = 120000;
    var QUEST_COMPLETE_TRIED_MS = 60000;
    var QUEST_ACTION_PACE_MS = 700;
    var QUEST_TOWN_ENTER_TIMEOUT_MS = 10000;
    var QUEST_CONVERSATION_TIMEOUT_MS = 10000;
    var QUEST_REFRESH_TIMEOUT_MS = 15000;
    // Inside a quest region the hero walks a sweep of its rectangles (lanes QUEST_PATROL_LANE tiles
    // apart, a point every QUEST_PATROL_STEP tiles) and asks the server for the mobs around it every
    // QUEST_PATROL_SCAN_MS: the server only reports mobs near the position the map last sent.
    var QUEST_PATROL_LANE = 12;
    var QUEST_PATROL_STEP = 12;
    var QUEST_PATROL_SCAN_MS = 4000;
    var QUEST_PATROL_JUMP = 60; // farther than this (a far-off rectangle, after a defeat): teleport
    var QUEST_POINT_ARRIVE = 2;
    var QUEST_POINT_TIMEOUT_MS = 30000;
    var QUEST_STOPPED_MS = 2500;
    var QUEST_APPROACH_TIMEOUT_MS = 30000;
    // Walking instead of teleporting (Teleport off): a walk ends when the hero stops getting closer
    // for QUEST_TRAVEL_STALL_MS; a path the game refuses is tried again in shorter hops.
    var QUEST_TRAVEL_STALL_MS = 15000;
    var QUEST_TRAVEL_REPATH_MS = 1500;
    var QUEST_TRAVEL_MIN_HOP = 8;
    var QUEST_TRAVEL_ARRIVE = 3;

    var questData = { trackerSync: null, mapData: null, refreshedAt: 0, loading: false, needRefresh: false, hasLoaded: false };
    var questWasInBattle = false;
    var questAcceptTried = makeSkipList(QUEST_TALK_TRIED_MS);
    var questCompleteTried = makeSkipList(QUEST_COMPLETE_TRIED_MS);
    var questSkipTried = makeSkipList(60000);
    var QUEST_TRACKED_REST_MS = 30 * 60000;
    var QUEST_TRACKED_SEARCH_MS = 3 * 60000;
    var questTrackedRest = makeSkipList(QUEST_TRACKED_REST_MS);
    // What chooseQuestObjective skips: either list.
    var questSkipAny = { has: function (key) { return questSkipTried.has(key) || questTrackedRest.has(key); } };
    var questSkippedMobs = makeSkipList(60000);
    var questCodexCache = {};
    var questNeeded = {};
    var questPendingEngage = null;
    var questSearch = null;
    var questTalkTarget = null;
    var questTownLeaving = null;
    var questNpcJob = null;
    var QUEST_NPC_RETRY_MS = 600000;
    var QUEST_NPC_RANGE = 60;
    var QUEST_NPC_JOB_TIMEOUT_MS = 15000;
    var QUEST_NPC_VISIT_TIMEOUT_MS = 30000;
    var questNpcTried = makeSkipList(QUEST_NPC_RETRY_MS);
    var questNpcVisit = null;
    var questIdleNotified = false;
    var questLowNotified = false;
    var lastQuestActionAt = 0;
    var lastConversationClickAt = 0;
    var questConversationStartedAt = 0;
    var questWasEnabled = false;
    var questRunId = 0;
    var questTownTravel = null;

    function questTeleports() {
        return window.autoQuestTeleport !== false;
    }

    function makeQuestTravel(dest, range) {
        return { dest: { x: dest.x, y: dest.y }, range: range || QUEST_TRAVEL_ARRIVE, startedAt: 0, progressAt: 0, best: Infinity, walkAt: 0 };
    }

    // A fight or a pause is not a stall: count the stall time again from now.
    function restartQuestTravel(travel, now) {
        if (!travel) return;
        travel.progressAt = now;
        travel.best = Infinity;
        travel.walkAt = 0;
    }

    // Another flow (NPC detour, potion refill, HP wait, a conversation) owns this tick: the walks
    // Auto Quests was on are paused, not stalled.
    function holdQuestTravel(now) {
        if (questSearch && questSearch.travel) restartQuestTravel(questSearch.travel, now);
        if (questTownTravel) restartQuestTravel(questTownTravel.travel, now);
    }

    // One step of a walk to travel.dest: 'arrived', 'travelling' or 'failed'. Paths are asked for
    // again whenever the hero has stopped (the game walks one path at a time); when the whole way
    // is refused, half and then a quarter of it along the straight line.
    function questTravelStep(api, travel, now) {
        if (!travel.startedAt) {
            travel.startedAt = now;
            travel.progressAt = now;
        }
        if (!travel.snapped) {
            travel.snapped = true;
            // Head for land: a region centre or gate tile in water could never be "arrived" at.
            var land = typeof api.nearestWalkable === 'function' ? api.nearestWalkable(travel.dest) : null;
            if (land && typeof land.x === 'number' && typeof land.y === 'number') travel.dest = { x: land.x, y: land.y };
        }
        var me = api.origin();
        if (!me || typeof me.x !== 'number' || typeof me.y !== 'number') {
            return now - travel.progressAt > QUEST_TRAVEL_STALL_MS ? 'failed' : 'travelling';
        }
        var d = tileDistance(me, travel.dest);
        if (d <= travel.range) return 'arrived';
        if (d < travel.best - 0.5) { travel.best = d; travel.progressAt = now; }
        if (now - travel.progressAt > QUEST_TRAVEL_STALL_MS) return 'failed';
        var moving = typeof api.moving === 'function' && api.moving();
        if (travel.walkAt && (moving || now - travel.walkAt < QUEST_TRAVEL_REPATH_MS)) return 'travelling';
        var fractions = [1, 0.5, 0.25];
        for (var i = 0; i < fractions.length; i++) {
            var f = fractions[i];
            var hop = f === 1 ? travel.dest : { x: Math.round(me.x + (travel.dest.x - me.x) * f), y: Math.round(me.y + (travel.dest.y - me.y) * f) };
            if (f < 1 && tileDistance(me, hop) < QUEST_TRAVEL_MIN_HOP) break;
            if (api.walkTo({ x: hop.x, y: hop.y }) !== false) {
                travel.walkAt = now;
                return 'travelling';
            }
        }
        return 'failed';
    }

    // Getting into a town: a teleport into it, or (Teleport off) a walk to its gate first.
    // Returns 'entered', 'travelling' or 'failed'.
    function questTownStep(api, town, key, now) {
        if (questTeleports()) return typeof api.enterTown === 'function' && api.enterTown(town) ? 'entered' : 'failed';
        if (!questTownTravel || questTownTravel.key !== key) {
            var tile = typeof api.townTile === 'function' ? api.townTile(town) : null;
            if (!tile) return 'failed';
            questTownTravel = { key: key, travel: makeQuestTravel(tile, QUEST_TRAVEL_ARRIVE), scanAt: now };
        }
        // Ask for the surroundings now and then on the way: NPCs met en route get visited.
        if (now - questTownTravel.scanAt >= QUEST_PATROL_SCAN_MS && typeof api.scan === 'function') {
            questTownTravel.scanAt = now;
            api.scan();
        }
        var result = questTravelStep(api, questTownTravel.travel, now);
        if (result === 'travelling') return result;
        questTownTravel = null;
        if (result === 'failed') return 'failed';
        return api.enterTown(town, true) ? 'entered' : 'failed';
    }

    function resetAutoQuestState() {
        questRunId++;
        questTownTravel = null;
        if (questPendingEngage) questPendingEngage.cancelled = true;
        questPendingEngage = null;
        questSearch = null;
        questTalkTarget = null;
        questTownLeaving = null;
        questNpcJob = null;
        questNpcVisit = null;
        questDropBuild = null;
        questShopWork = null;
        questTownVisit = null;
        questConversationStartedAt = 0;
        questWasInBattle = false;
        questIdleNotified = false;
        lastQuestActionAt = 0;
        lastConversationClickAt = 0;
        questData.needRefresh = true;
        questData.hasLoaded = false;
    }

    function syncAutoQuests() {
        if (!window.autoQuest) {
            if (questWasEnabled || questTimer) resetAutoQuestState();
            questWasEnabled = false;
            if (questTimer) { clearTimeout(questTimer); questTimer = null; }
            return;
        }
        if (!questWasEnabled) {
            resetAutoQuestState();
            questWasEnabled = true;
        }
        if (!questTimer) autoQuestTick();
    }

    function autoQuestTick() {
        if (!window.autoQuest) { questTimer = null; return; }
        try { performAutoQuest(); } catch (e) { console.warn('[GigaQuickHacks] autoQuest error:', e); }
        if (window.autoQuest) questTimer = setTimeout(autoQuestTick, QUEST_TICK_MS);
        else questTimer = null;
    }

    function refreshQuestData() {
        var bridge = window.gigaQuestBridge;
        if (!bridge || questData.loading) return;
        questData.loading = true;
        var requests = [
            bridge.post(bridge.endpoints.tracker, { action: 'sync' }),
            bridge.get(bridge.endpoints.map),
            typeof bridge.refreshStory === 'function' ? bridge.refreshStory() : null
        ];
        var timedOut = false;
        var timeout = setTimeout(function () {
            timedOut = true;
            questData.loading = false;
            questData.needRefresh = true;
            questData.hasLoaded = true;
            questData.refreshedAt = Date.now();
        }, QUEST_REFRESH_TIMEOUT_MS);
        Promise.all(requests).then(function (results) {
            if (timedOut) return;
            clearTimeout(timeout);
            questData.trackerSync = results[0] || null;
            questData.mapData = results[1] || null;
            questData.refreshedAt = Date.now();
            questData.loading = false;
            questData.needRefresh = false;
            questData.hasLoaded = true;
        }, function () {
            if (timedOut) return;
            clearTimeout(timeout);
            questData.loading = false;
            questData.needRefresh = false;
            questData.hasLoaded = true;
            questData.refreshedAt = Date.now() + 2000;
        });
    }

    function resolveQuestLocations(objective, api) {
        var out = [];
        var seen = {};
        var push = function (x, y, region) {
            var key = x + ',' + y;
            if (seen[key]) return;
            seen[key] = true;
            var spot = { x: x, y: y };
            if (region) spot.region = region;
            out.push(spot);
        };
        var locations = (Array.isArray(objective.codexLocations) ? objective.codexLocations : [])
            .concat(Array.isArray(objective.locations) ? objective.locations : []);
        for (var i = 0; i < locations.length; i++) {
            var loc = locations[i];
            if (!loc) continue;
            if (typeof loc.x === 'number' && typeof loc.y === 'number') {
                push(loc.x, loc.y, loc.region);
            } else if (loc.region && api && typeof api.regionCenter === 'function') {
                var center = api.regionCenter(loc.region);
                if (center) push(center.x, center.y, loc.region);
            }
        }
        return out;
    }

    // One rectangle cut into cells of about QUEST_PATROL_LANE x QUEST_PATROL_STEP tiles, visited
    // through their centres lane by lane (a serpentine), so the hero passes near every tile.
    function patrolLanes(rect) {
        var w = rect.right - rect.left, h = rect.bottom - rect.top;
        var cols = Math.max(1, Math.round(w / QUEST_PATROL_STEP));
        var rows = Math.max(1, Math.round(h / QUEST_PATROL_LANE));
        var out = [];
        for (var r = 0; r < rows; r++) {
            var y = Math.round(rect.top + h * (r + 0.5) / rows);
            for (var c = 0; c < cols; c++) {
                var col = r % 2 ? cols - 1 - c : c;
                out.push({ x: Math.round(rect.left + w * (col + 0.5) / cols), y: y });
            }
        }
        return out;
    }

    // Walking route over every rectangle of a region: the nearest rectangle first, each one swept
    // from the corner nearest to where the hero is, then the one nearest to where that sweep ended.
    function questPatrolPoints(bounds, start) {
        var rects = [];
        var list = Array.isArray(bounds) ? bounds : [];
        for (var i = 0; i < list.length; i++) {
            var b = list[i];
            if (b && typeof b.left === 'number' && typeof b.right === 'number' &&
                typeof b.top === 'number' && typeof b.bottom === 'number' && b.right >= b.left && b.bottom >= b.top) rects.push(b);
        }
        var out = [];
        var at = start && typeof start.x === 'number' && typeof start.y === 'number' ? start : null;
        var rectDistance = function (rect) {
            if (!at) return 0;
            var dx = Math.max(rect.left - at.x, 0, at.x - rect.right);
            var dy = Math.max(rect.top - at.y, 0, at.y - rect.bottom);
            return dx * dx + dy * dy;
        };
        while (rects.length) {
            var best = 0;
            for (var k = 1; k < rects.length; k++) if (rectDistance(rects[k]) < rectDistance(rects[best])) best = k;
            var rect = rects.splice(best, 1)[0];
            var points = patrolLanes(rect);
            // Mirror the sweep so it starts at the corner nearest to the hero.
            var route = points, routeDist = Infinity;
            for (var flip = 0; flip < 4; flip++) {
                var mirrored = points.map(function (p) {
                    return { x: flip & 1 ? rect.left + rect.right - p.x : p.x, y: flip & 2 ? rect.top + rect.bottom - p.y : p.y };
                });
                var d = at ? tileDistance(at, mirrored[0]) : 0;
                if (d < routeDist) { routeDist = d; route = mirrored; }
            }
            out = out.concat(route);
            at = route[route.length - 1];
        }
        return out;
    }

    // Tracked quests name only the monster type: its codex entry lists the regions it spawns in
    // ("Found in:"), as localized names the map bridge turns into region uuids.
    function codexSeedNames(response) {
        var list = response && response.result;
        var entry = Array.isArray(list) ? list[0] : null;
        var text = entry && typeof entry.seeds_on === 'string' ? entry.seeds_on : '';
        var out = [];
        var parts = text.split(',');
        for (var i = 0; i < parts.length; i++) {
            var name = parts[i].trim();
            if (name) out.push(name);
        }
        return out;
    }

    // Region locations for a monster type, or null while the codex lookup is in flight.
    function questCodexLocations(typeId, now) {
        var cached = questCodexCache[typeId];
        if (cached && cached.loading) {
            if (now - cached.at < QUEST_REFRESH_TIMEOUT_MS) return null;
            cached.loading = false;
            cached.regions = [];
            cached.at = now;
        }
        if (cached && now - cached.at < QUEST_CODEX_TTL_MS) {
            var out = [];
            for (var i = 0; i < cached.regions.length; i++) out.push({ region: cached.regions[i] });
            return out;
        }
        var bridge = window.gigaQuestBridge;
        if (!bridge || !bridge.endpoints || !bridge.endpoints.codex || typeof bridge.get !== 'function') return [];
        var entry = { loading: true, at: now, regions: [] };
        questCodexCache[typeId] = entry;
        var done = function (regions) {
            if (questCodexCache[typeId] !== entry) return;
            entry.loading = false;
            entry.regions = regions;
            entry.at = Date.now();
        };
        try {
            bridge.get(bridge.endpoints.codex, { entry: typeId }).then(function (res) {
                var api = window.gigaSceneApi;
                var names = codexSeedNames(res);
                var regions = api && typeof api.regionsNamed === 'function' ? api.regionsNamed(names) : [];
                done(Array.isArray(regions) ? regions : []);
            }, function () { done([]); });
        } catch (e) {
            done([]);
            return [];
        }
        return null;
    }

    // A full pass over every location found nothing: rest this objective so the others get a turn.
    // Tracked (guild, shop) kill quests are often for rare monsters: they rest QUEST_TRACKED_REST_MS,
    // so with all of them resting Auto Quests goes idle and Auto Battle fights instead of the hero
    // patrolling empty regions for hours (seen live: 0 XP for 4 minutes and counting).
    function restQuestObjective(objective) {
        questSkipTried.add(objective.key);
        if (objective.source === 'tracked') questTrackedRest.add(objective.key);
        questSearch = null;
        questData.needRefresh = true;
    }

    // Back to looking around where the hero is (after a fight, a refused or lost target): a fresh
    // scan once the map has settled, then the patrol carries on from the point it was walking to.
    // fought: the hero just came out of a battle, which is not a stalled walk.
    function resumeQuestSearch(search, now, fought) {
        if (fought) search.contactAt = now;
        search.mobId = null;
        search.mobDest = null;
        if (search.travel) {
            // Still on the way (walking): carry on walking there.
            search.phase = 'travel';
            if (fought) restartQuestTravel(search.travel, now);
            else search.travel.walkAt = 0;
            return;
        }
        search.phase = 'waitScan';
        search.teleportAt = now;
        search.waypointAt = 0;
        search.mobId = null;
        search.mobDest = null;
    }

    function pickQuestTarget(api, search, objective) {
        var allMobs = typeof api.mobs === 'function' ? api.mobs() : [];
        var losing = losingNameSet() || {};
        var mobs = [];
        for (var m = 0; m < allMobs.length; m++) {
            var candidate = allMobs[m];
            if (!candidate || questSkippedMobs.has(candidate.id) || losing[candidate.name]) continue;
            if ((search.fails[candidate.id] || 0) >= 3) continue;
            mobs.push(candidate);
        }
        if (Array.isArray(objective.typeIds)) {
            // Item hunts: only the monsters that drop it, or ones another quest still needs.
            var wanted = mobs.filter(function (m) { return objective.typeIds.indexOf(m.type_id) !== -1; });
            // Target Mobs hunts fight their targets only, never other quest mobs met on the way.
            if (objective.strict) return chooseQuestMob(wanted, null, api.origin());
            return chooseQuestMob(wanted, null, api.origin()) || nearestNeededMob(mobs, questNeeded, api.origin());
        }
        return chooseQuestMob(mobs, objective.typeId, api.origin()) ||
            nearestNeededMob(mobs, questNeeded, api.origin());
    }

    function startQuestEngage(api, search, id, now) {
        search.phase = 'wait';
        var pending = { id: id, at: now, runId: questRunId, cancelled: false };
        questPendingEngage = pending;
        api.engage(id, function () {
            if (pending.cancelled || pending.runId !== questRunId) return;
            questSkippedMobs.add(id);
        }, function () {
            if (pending.cancelled || pending.runId !== questRunId || questPendingEngage !== pending) return;
            search.fails[id] = (search.fails[id] || 0) + 1;
            if (search.fails[id] >= 3) questSkippedMobs.add(id);
            questPendingEngage = null;
            resumeQuestSearch(search, Date.now());
        });
    }

    // Walk up to the target (the server only starts a fight right next to it), following it when
    // the server has it somewhere else; a target that cannot be reached is left alone for a while.
    function approachQuestMob(api, search, now) {
        var id = search.mobId;
        var all = typeof api.mobs === 'function' ? api.mobs() : [];
        var mob = null;
        for (var i = 0; i < all.length; i++) if (all[i] && all[i].id === id) { mob = all[i]; break; }
        if (!mob || questSkippedMobs.has(id)) {
            resumeQuestSearch(search, now);
            return;
        }
        var me = api.origin();
        if (me && tileDistance(me, mob) <= fightReach(api, id)) {
            startQuestEngage(api, search, id, now);
            return;
        }
        if (now - search.mobAt > QUEST_APPROACH_TIMEOUT_MS) {
            questSkippedMobs.add(id);
            resumeQuestSearch(search, now);
            return;
        }
        if (!search.mobDest || Math.abs(search.mobDest.x - mob.x) + Math.abs(search.mobDest.y - mob.y) > 1) {
            search.mobDest = { x: mob.x, y: mob.y };
            if (api.walkTo({ x: mob.x, y: mob.y }) === false) {
                questSkippedMobs.add(id);
                resumeQuestSearch(search, now);
            }
        }
    }

    function startQuestApproach(api, search, mob, now) {
        search.contactAt = now;
        search.phase = 'approach';
        search.mobId = mob.id;
        search.mobAt = now;
        search.mobDest = null;
        approachQuestMob(api, search, now);
    }

    // One step of the walk through the region: rescan now and then, go for a target as soon as one
    // shows up, otherwise head for the next patrol point (skipping ones the hero cannot get to).
    function patrolQuestRegion(api, search, objective, now) {
        if (now - search.scanAt >= QUEST_PATROL_SCAN_MS && typeof api.scan === 'function') {
            search.scanAt = now;
            api.scan();
        }
        var mob = pickQuestTarget(api, search, objective);
        if (mob) {
            startQuestApproach(api, search, mob, now);
            return;
        }
        var next = function () { search.patrolIndex++; search.waypointAt = 0; };
        for (var guard = 0; guard <= search.patrol.length; guard++) {
            var point = search.patrol[search.patrolIndex];
            if (!point) {
                search.locationIndex++;
                search.patrol = null;
                search.phase = 'teleport';
                return;
            }
            var me = api.origin();
            if (!me || typeof me.x !== 'number' || typeof me.y !== 'number') return;
            if (tileDistance(me, point) <= QUEST_POINT_ARRIVE) { next(); continue; }
            if (!search.waypointAt) {
                if (tileDistance(me, point) > QUEST_PATROL_JUMP) {
                    if (questTeleports()) {
                        if (api.teleportTo({ x: point.x, y: point.y }) === false) { next(); continue; }
                        search.phase = 'waitScan';
                        search.teleportAt = now;
                    } else {
                        search.travel = makeQuestTravel(point, QUEST_POINT_ARRIVE);
                        search.phase = 'travel';
                        questSearchTravel(api, search, null, now);
                    }
                    search.scanAt = now;
                    return;
                }
                if (api.walkTo({ x: point.x, y: point.y }) === false) { next(); continue; }
                search.waypointAt = now;
                return;
            }
            if (now - search.waypointAt > QUEST_POINT_TIMEOUT_MS) { next(); continue; }
            if (typeof api.moving === 'function' && !api.moving() && now - search.waypointAt > QUEST_STOPPED_MS) { next(); continue; }
            return;
        }
    }

    // Walking to a quest location or a far patrol point: rescan now and then and fight a needed mob
    // met on the way; on arrival look around as after a teleport, a walk that stalls skips the place.
    function questSearchTravel(api, search, objective, now) {
        // Stalled (also after chasing mobs that could not be reached): this place is skipped below.
        if (!search.travel.startedAt) { search.travel.startedAt = now; search.travel.progressAt = now; }
        var stalled = now - search.travel.progressAt > QUEST_TRAVEL_STALL_MS;
        if (objective && !stalled) {
            if (now - search.scanAt >= QUEST_PATROL_SCAN_MS && typeof api.scan === 'function') {
                search.scanAt = now;
                api.scan();
            }
            var mob = pickQuestTarget(api, search, objective);
            if (mob) {
                startQuestApproach(api, search, mob, now);
                return;
            }
        }
        var result = questTravelStep(api, search.travel, now);
        if (result === 'travelling') return;
        search.travel = null;
        if (result === 'arrived') {
            search.phase = 'waitScan';
            search.teleportAt = now;
            search.waypointAt = 0;
            if (typeof api.scan === 'function') api.scan();
            search.scanAt = now;
            return;
        }
        if (search.patrol) {
            search.patrolIndex++;
            search.waypointAt = 0;
            search.phase = 'patrol';
            return;
        }
        search.locationIndex++;
        search.phase = 'teleport';
    }

    function performQuestKill(api, objective, now) {
        if (!questSearch || questSearch.key !== objective.key) {
            questSearch = { key: objective.key, locationIndex: 0, phase: 'teleport', teleportAt: 0, mobId: null, mobAt: 0,
                mobDest: null, fails: {}, region: null, patrol: null, patrolIndex: 0, waypointAt: 0, scanAt: 0, travel: null,
                contactAt: now };
        }
        var search = questSearch;
        if (questPendingEngage) return;
        // A tracked (guild, shop) kill search that has met no target for a while gives up early:
        // codex regions of common monsters are many and wide, and one full sweep took 10+ minutes.
        if (objective.source === 'tracked' && search.phase !== 'approach' && now - (search.contactAt || now) > QUEST_TRACKED_SEARCH_MS) {
            restQuestObjective(objective);
            return;
        }
        if (search.phase === 'approach') {
            approachQuestMob(api, search, now);
            return;
        }
        if (search.phase === 'patrol') {
            patrolQuestRegion(api, search, objective, now);
            return;
        }
        if (search.phase === 'travel') {
            questSearchTravel(api, search, objective, now);
            return;
        }
        if (search.phase === 'waitScan') {
            if (now - search.teleportAt < QUEST_TELEPORT_SETTLE_MS) return;
            var mob = pickQuestTarget(api, search, objective);
            if (mob) {
                startQuestApproach(api, search, mob, now);
                return;
            }
            if (!search.patrol) {
                var bounds = search.region && typeof api.regionBounds === 'function' ? api.regionBounds(search.region) : [];
                search.patrol = questPatrolPoints(bounds, api.origin());
                search.patrolIndex = 0;
                search.waypointAt = 0;
            }
            if (search.patrol.length) {
                search.phase = 'patrol';
                patrolQuestRegion(api, search, objective, now);
            } else {
                search.phase = 'waitEmpty';
            }
            return;
        }
        if (search.phase === 'waitEmpty') {
            if (now - search.teleportAt < QUEST_TELEPORT_SETTLE_MS + QUEST_EMPTY_LOCATION_WAIT_MS) return;
            search.locationIndex++;
            search.patrol = null;
            search.phase = 'teleport';
            return;
        }
        // Reaching a quest location is a teleport; inside it the hero walks (patrolQuestRegion).
        var locations = resolveQuestLocations(objective, api);
        if (!locations.length) locations = [{ current: true }];
        if (search.locationIndex >= locations.length) {
            restQuestObjective(objective);
            return;
        }
        var loc = locations[search.locationIndex];
        search.region = loc.region || null;
        search.patrol = null;
        if (loc.current) {
            var current = api.origin();
            if (!current || typeof current.x !== 'number' || typeof current.y !== 'number') {
                search.phase = 'waitEmpty';
                search.teleportAt = now;
                return;
            }
            if (questTeleports()) api.teleportTo(current);
            else if (typeof api.scan === 'function') api.scan();
        } else if (questTeleports()) {
            if (api.teleportTo({ x: loc.x, y: loc.y }) === false) {
                search.locationIndex++;
                return;
            }
        } else {
            search.travel = makeQuestTravel(loc, QUEST_TRAVEL_ARRIVE);
            search.phase = 'travel';
            search.scanAt = now;
            questSearchTravel(api, search, objective, now);
            return;
        }
        search.patrol = null;
        search.phase = 'waitScan';
        search.teleportAt = now;
        search.scanAt = now;
    }

    function findConversationButton() {
        var nodes = document.querySelectorAll('.conversation-window-button');
        var usable = [];
        for (var i = 0; i < nodes.length; i++) {
            var el = nodes[i];
            if (!el) continue;
            var cls = String(el.className || '');
            if (cls.indexOf('conversation-window-button-disabled') !== -1) continue;
            if (el.getClientRects && el.getClientRects().length === 0) continue;
            usable.push(el);
        }
        if (!usable.length) return null;
        for (var j = 0; j < usable.length; j++) {
            var text = String(usable[j].textContent || '').trim().toLowerCase();
            if (text === 'continue' || text === 'next') return usable[j];
        }
        return usable[usable.length - 1];
    }

    function advanceQuestConversation(now) {
        if (now - lastConversationClickAt < QUEST_DIALOG_CLICK_MS) return false;
        var button = findConversationButton();
        if (!button) return false;
        lastConversationClickAt = now;
        button.click();
        return true;
    }

    function abandonQuestTalkTarget() {
        if (!questTalkTarget) return;
        questSkipTried.add(questTalkTarget.key);
        if (questTalkTarget.source === 'accept') questAcceptTried.add(questTalkTarget.key);
        questTalkTarget = null;
        questConversationStartedAt = 0;
        questData.needRefresh = true;
    }

    function questHeroTier() {
        var hero = window.currentUser || liveHero();
        return hero && typeof hero.tier === 'number' ? hero.tier : 0;
    }

    // Ask an NPC for its quests, then accept / turn in one per request. The answer is checked
    // against the run it was asked for, so a late reply after Auto Quests was switched off does nothing.
    // Quest requests of a quest holder: NPCs use /api/quests/npc/ ({npc_uuid}); travelers the
    // Adventurer's Guild card's /api/quests/guild/ ({quest_uuid: traveler}, then {quest_uuid: quest});
    // a town's Adventurer's Guild hall (shop type 29) the same endpoint by board tier ({tier}).
    function npcTriedKey(kind, uuid) {
        return (kind === 'adventurer' ? 'adventurer:' : kind === 'guild' ? 'guild:' : 'npc:') + uuid;
    }

    function npcQuestRequest(bridge, job, action, questUuid) {
        if (job.kind === 'guild') {
            return action ? [bridge.endpoints.guild, { tier: job.tier, action: action, quest_uuid: questUuid }] : [bridge.endpoints.guild, { tier: job.tier }];
        }
        if (job.kind === 'adventurer') {
            return action ? [bridge.endpoints.guild, { quest_uuid: questUuid, action: action }] : [bridge.endpoints.guild, { quest_uuid: job.npc }];
        }
        return action ? [bridge.endpoints.npc, { npc_uuid: job.npc, action: action, quest_uuid: questUuid }] : [bridge.endpoints.npc, { npc_uuid: job.npc }];
    }

    // Task kinds Auto Quests finishes by itself; guild quests with others (dungeons, fishing)
    // would only fill the quest log.
    var QUEST_DOABLE_TASKS = ['monsters', 'monsterslayer', 'items'];

    function questIsDoable(quest) {
        var tasks = quest && Array.isArray(quest.tasks) ? quest.tasks : [];
        if (!tasks.length) return false;
        for (var i = 0; i < tasks.length; i++) if (!tasks[i] || QUEST_DOABLE_TASKS.indexOf(tasks[i].key) === -1) return false;
        return true;
    }

    // Guild quests (travelers and halls): an Accept button for every quest not yet taken (a
    // traveler's card has no can_take flag), but only quests Auto Quests can do are taken.
    function guildQuestActions(quests, heroTier) {
        if (!Array.isArray(quests)) return [];
        var list = quests.map(function (q) {
            if (!q || q.can_take != null) return q;
            var copy = {};
            for (var k in q) if (Object.prototype.hasOwnProperty.call(q, k)) copy[k] = q[k];
            copy.can_take = true;
            return copy;
        });
        return npcQuestActions(list, heroTier).filter(function (a) { return a.action !== 'accept' || questIsDoable(a.quest); });
    }

    function startNpcJob(bridge, npcUuid, now, inTown, kind, tier) {
        kind = kind === 'adventurer' || kind === 'guild' ? kind : 'npc';
        questNpcTried.add(npcTriedKey(kind, npcUuid));
        var job = { npc: npcUuid, kind: kind, tier: tier != null ? String(tier) : null, actions: null, index: 0, at: now, runId: questRunId, town: !!inTown };
        questNpcJob = job;
        try {
            var ask = npcQuestRequest(bridge, job);
            if (!ask[0]) { questNpcJob = null; return job; }
            bridge.get(ask[0], ask[1]).then(function (res) {
                if (questNpcJob !== job || job.runId !== questRunId) return;
                var quests = res && res.result;
                job.actions = kind === 'npc' ? npcQuestActions(quests, questHeroTier()) : guildQuestActions(quests, questHeroTier());
                job.at = Date.now();
                if (!job.actions.length) questNpcJob = null;
            }, function () {
                if (questNpcJob !== job) return;
                questNpcJob = null;
                questData.needRefresh = true;
            });
        } catch (e) {
            questNpcJob = null;
        }
        return job;
    }

    function advanceNpcJob(bridge, now) {
        var job = questNpcJob;
        if (!job) return;
        if (!job.actions) {
            if (now - job.at > QUEST_NPC_JOB_TIMEOUT_MS) questNpcJob = null;
            return;
        }
        if (now - job.at < 600) return;
        if (job.index >= job.actions.length) {
            questNpcJob = null;
            questData.needRefresh = true;
            return;
        }
        var step = job.actions[job.index++];
        job.at = now;
        var send = npcQuestRequest(bridge, job, step.action, step.quest.uuid);
        bridge.post(send[0], send[1]);
    }

    // On the world map (always while Auto Quests is on, whatever Accept New Quests says): walk (or
    // teleport) up to the nearest NPC showing a quest mark within QUEST_NPC_RANGE tiles, send the
    // position, then work through its quests. NPCs met on the way to a quest place count the same.
    // Returns true while it owns this tick.
    function performNpcPickup(api, bridge, now) {
        if (questNpcJob) { advanceNpcJob(bridge, now); return true; }
        var me = api.origin();
        if (!me || typeof me.x !== 'number' || typeof me.y !== 'number') return false;
        var npcs = typeof api.npcs === 'function' ? api.npcs() : [];
        if (questNpcVisit) {
            var target = null;
            for (var v = 0; v < npcs.length; v++) if (npcs[v] && npcs[v].id === questNpcVisit.id) target = npcs[v];
            if (!target || now - questNpcVisit.at > QUEST_NPC_VISIT_TIMEOUT_MS) { questNpcVisit = null; return false; }
            if (tileDistance(me, target) <= ARRIVE_RANGE) {
                var visit = questNpcVisit;
                questNpcVisit = null;
                var runId = questRunId;
                var started = false;
                var begin = function () {
                    if (started || runId !== questRunId) return;
                    started = true;
                    startNpcJob(bridge, visit.uuid, Date.now(), false, visit.kind);
                };
                if (typeof api.refresh === 'function') api.refresh(begin); else begin();
                if (!started) questNpcJob = { npc: visit.uuid, kind: visit.kind, actions: null, index: 0, at: now, runId: runId, waiting: true };
                return true;
            }
            if (!questNpcVisit.dest || Math.abs(questNpcVisit.dest.x - target.x) + Math.abs(questNpcVisit.dest.y - target.y) > 1) {
                questNpcVisit.dest = { x: target.x, y: target.y };
                var moved = questTeleports() ? api.teleportTo({ x: target.x, y: target.y }) : api.walkTo({ x: target.x, y: target.y });
                if (moved === false) { questNpcVisit = null; return false; }
            }
            return true;
        }
        var best = null, bestD = Infinity;
        for (var i = 0; i < npcs.length; i++) {
            var npc = npcs[i];
            if (!npc || !(npc.hasNew || npc.hasActive) || typeof npc.x !== 'number' || typeof npc.y !== 'number') continue;
            if (questNpcTried.has(npcTriedKey(npc.kind, npc.uuid))) continue;
            var d = tileDistance(me, npc);
            if (d <= QUEST_NPC_RANGE && d < bestD) { best = npc; bestD = d; }
        }
        if (!best) return false;
        questNpcTried.add(npcTriedKey(best.kind, best.uuid));
        questNpcVisit = { id: best.id, uuid: best.uuid, kind: best.kind, at: now, dest: null };
        return performNpcPickup(api, bridge, now);
    }

    function performTownStep(bridge, now) {
        var town = window.gigaTown;
        var state = town && town.townState;
        if (!state) return;
        if (questTownLeaving === town) return;
        // A world-map NPC job cannot go on in a town, and town NPCs need Accept New Quests.
        if (questNpcJob && (!questNpcJob.town || !window.autoQuestAccept)) questNpcJob = null;
        questNpcVisit = null;
        var townUuid = town.town && town.town.uuid;
        if (questTalkTarget && questTalkTarget.town !== townUuid) {
            questTalkTarget = null;
            questConversationStartedAt = 0;
            town.leave();
            questTownLeaving = town;
            return;
        }
        var store = bridge.storyStore || {};
        if (questTalkTarget && !questTalkTarget.opened) {
            var giver = store.questgivers && store.questgivers[questTalkTarget.giver];
            if (giver && typeof bridge.openQuestgiver === 'function') {
                bridge.openQuestgiver(questTalkTarget.giver);
                questTalkTarget.opened = true;
                questConversationStartedAt = now;
                return;
            }
            abandonQuestTalkTarget();
        }
        if (questTalkTarget && questTalkTarget.opened && !store.conversationOpen) {
            abandonQuestTalkTarget();
        }
        if (window.autoQuestAccept) {
            if (questNpcJob) {
                advanceNpcJob(bridge, now);
                if (questNpcJob) return;
            }
            var npcs = Array.isArray(state.npcs) ? state.npcs : [];
            for (var i = 0; i < npcs.length; i++) {
                var npc = npcs[i];
                if (!npc || !npc.uuid || !(npc.has_new_quests || npc.has_active_quests)) continue;
                if (questNpcTried.has('npc:' + npc.uuid)) continue;
                startNpcJob(bridge, npc.uuid, now, true);
                return;
            }
            // Travelers resting in town (always "!" over their heads) offer guild quests too.
            var travelers = Array.isArray(state.adventurers) ? state.adventurers : [];
            for (var a = 0; a < travelers.length; a++) {
                var traveler = travelers[a];
                if (!traveler || !traveler.uuid || traveler.is_author) continue;
                if (questNpcTried.has(npcTriedKey('adventurer', traveler.uuid))) continue;
                startNpcJob(bridge, traveler.uuid, now, true, 'adventurer');
                return;
            }
            // The town's Adventurer's Guild hall: its quest board, by the hall's level (tier).
            var halls = window.gigaTownApi && typeof window.gigaTownApi.shops === 'function' ? window.gigaTownApi.shops() || [] : [];
            for (var hIdx = 0; hIdx < halls.length; hIdx++) {
                var hall = halls[hIdx];
                if (!hall || !hall.uuid || shopKind(hall) !== 29 || typeof hall.level !== 'number') continue;
                if (questNpcTried.has(npcTriedKey('guild', hall.uuid))) continue;
                startNpcJob(bridge, hall.uuid, now, true, 'guild', hall.level);
                return;
            }
            if (!questNpcJob && !questTalkTarget && !store.conversationOpen) {
                var allGivers = store.questgivers || {};
                var keys = Object.keys(allGivers);
                for (var g = 0; g < keys.length; g++) {
                    var item = allGivers[keys[g]];
                    if (!item || !item.has_new_quests || item.questgiver_ref_id !== townUuid) continue;
                    if (questAcceptTried.has('accept:' + item.uuid)) continue;
                    bridge.openQuestgiver(item.uuid);
                    questTalkTarget = { key: 'accept:' + item.uuid, town: townUuid, giver: item.uuid,
                        source: 'accept', opened: true, enteredAt: now, runId: questRunId };
                    questConversationStartedAt = now;
                    return;
                }
            }
        }
        if (!questTalkTarget && !questNpcJob && !store.conversationOpen) {
            if (performShopWork(bridge, townUuid, now)) return;
            questShopWork = null;
            if (questTownVisit && questTownVisit.town === townUuid) finishTownVisit();
        }
        if (!questTalkTarget && !questNpcJob) {
            town.leave();
            questTownLeaving = town;
        }
    }

    /* ---- Auto Quests: quest items, shops and town tours ----------------- */
    // Where items come from: the Monster/Boss codex lists each met monster's drops and "Found in"
    // regions; shops are only known by opening them, so every town Auto Quests enters has its shop
    // stock noted. Both are kept in localStorage.
    var QUEST_DROPS_KEY = 'gigaQuestDrops';
    var QUEST_SHOPS_KEY = 'gigaQuestShops';
    var QUEST_DROPS_TTL_MS = 12 * 3600000;
    var QUEST_DROPS_MAX_PAGES = 60;
    var QUEST_SHOP_RESCAN_MS = 6 * 3600000;
    var QUEST_SHOP_TYPES = [0, 10, 11, 40];
    var HERBALIST_TYPE = 17;
    var QUEST_SHOP_PACE_MS = 700;
    var QUEST_SHOP_REQUEST_TIMEOUT_MS = 15000;
    var QUEST_BUY_RETRY_MS = 600000;
    var QUEST_TOUR_REVISIT_MS = 30 * 60000;
    var QUEST_BAZAAR_MAX_UNITS = 10;
    var questDropBuild = null;
    var questDropFailedAt = 0;
    var QUEST_DROPS_RETRY_MS = 120000;
    var questDropMissRun = -1;
    var questShopWork = null;
    var questTownVisit = null;
    var questTourVisited = {};
    var questBuyTried = makeSkipList(QUEST_BUY_RETRY_MS);
    var QUEST_SESSION_TAG = Date.now() + ':' + Math.random();

    function questRunTag() {
        return QUEST_SESSION_TAG + ':' + questRunId;
    }

    function readStored(key) {
        try {
            var raw = localStorage.getItem(key);
            return raw ? JSON.parse(raw) : null;
        } catch (e) { return null; }
    }

    function writeStored(key, value) {
        try { localStorage.setItem(key, JSON.stringify(value)); } catch (e) { /* storage full or blocked */ }
    }

    function shopKind(shop) {
        if (!shop) return null;
        var kind = shop.shop_type != null ? shop.shop_type : (typeof shop.type === 'number' ? shop.type : null);
        if (kind === null || kind === '') return null;
        kind = Number(kind);
        return isNaN(kind) ? null : kind;
    }

    function shopPrice(entry) {
        var price = Number(entry && (entry.price != null ? entry.price : entry.price_gold));
        return price > 0 ? price : 0;
    }

    // Purchase requests as each shop's own Buy button sends them: Shop and Market take an
    // item id and a quantity, Bazaar and Jeweller one item (by uuid) per request.
    function shopBuyRequest(shopType, item, qty, shopUuid) {
        var out = [];
        if (!item || !(qty > 0)) return out;
        if (shopType === 0 || shopType === 40) {
            if (item.id != null) out.push({ item_id: item.id, action: 'buy', quantity: qty, uuid: shopUuid });
        } else if (shopType === 10 || shopType === 11) {
            if (item.uuid == null) return out;
            for (var i = 0; i < Math.min(qty, QUEST_BAZAAR_MAX_UNITS); i++) out.push({ item_id: item.uuid, action: 'buy', uuid: shopUuid });
        }
        return out;
    }

    // Cheapest known town shop selling the item (from the remembered catalog). Traveling
    // traders move on, so their stock is only listed by the Item Finder, never bought from.
    function findShopOffer(catalog, item) {
        var shops = catalog && catalog.shops;
        if (!shops) return null;
        var best = null;
        var keys = Object.keys(shops);
        for (var i = 0; i < keys.length; i++) {
            var shop = shops[keys[i]];
            if (!shop || !shop.town || QUEST_SHOP_TYPES.indexOf(shop.type) === -1 || !Array.isArray(shop.items)) continue;
            for (var j = 0; j < shop.items.length; j++) {
                var entry = shop.items[j];
                if (!itemMatches(entry, item)) continue;
                if (entry.quantity != null && !(Number(entry.quantity) > 0)) continue;
                var price = shopPrice(entry);
                if (!price) continue;
                if (!best || price < best.price) best = { town: shop.town, shopUuid: keys[i], shopType: shop.type, item: entry, price: price };
            }
        }
        return best;
    }

    // extra (optional): townName, and trader/x/y for a traveling trader met on the world map.
    function rememberShop(town, shop, kind, inventory, extra) {
        var catalog = readStored(QUEST_SHOPS_KEY) || {};
        if (!catalog.shops) catalog.shops = {};
        var items = [];
        var recipes = [];
        var list = Array.isArray(inventory) ? inventory : [];
        for (var i = 0; i < list.length; i++) {
            var e = list[i];
            if (!e) continue;
            // Herbalist entries are recipes: what it makes and from which ingredients.
            if (kind === HERBALIST_TYPE && e.makes) {
                var requires = [];
                var needs = Array.isArray(e.requires) ? e.requires : [];
                for (var r = 0; r < needs.length; r++) {
                    var need = needs[r];
                    var part = need && need.item;
                    if (!part) continue;
                    requires.push({ uuid: part.uuid, name: part.name, icon: part.icon, amount: need.amount });
                }
                recipes.push({ makes: { id: e.makes.id, name: e.makes.name, icon: e.makes.icon, tier: e.makes.tier }, requires: requires });
                continue;
            }
            if (!shopPrice(e)) continue;
            items.push({ id: e.id, uuid: e.uuid, name: e.name, icon: e.icon, price: shopPrice(e), quantity: e.quantity });
        }
        var entry = { town: town, name: shop.name, type: kind, at: Date.now(), items: items };
        if (recipes.length) entry.recipes = recipes;
        if (extra) for (var k in extra) if (Object.prototype.hasOwnProperty.call(extra, k) && extra[k] != null) entry[k] = extra[k];
        // Auto Quests' own re-reads know no town name: keep the one a tour noted.
        var before = catalog.shops[shop.uuid];
        if (entry.townName == null && before && before.townName && before.town === town) entry.townName = before.townName;
        catalog.shops[shop.uuid] = entry;
        pruneTraders(catalog.shops, entry.at);
        writeStored(QUEST_SHOPS_KEY, catalog);
    }

    // Traveling traders move on: forget them after a day and keep only the newest few.
    var TRADER_TTL_MS = 24 * 3600000;
    var TRADER_MAX = 50;

    function pruneTraders(shops, now) {
        var traders = [];
        var keys = Object.keys(shops);
        for (var i = 0; i < keys.length; i++) {
            var s = shops[keys[i]];
            if (!s || !s.trader) continue;
            if (now - (s.at || 0) > TRADER_TTL_MS) delete shops[keys[i]];
            else traders.push(keys[i]);
        }
        traders.sort(function (a, b) { return (shops[b].at || 0) - (shops[a].at || 0); });
        for (var j = TRADER_MAX; j < traders.length; j++) delete shops[traders[j]];
    }

    // Item Finder: every known place an item comes from, matched by name (case-insensitive
    // substring). Shops and traders cheapest first, then Herbalist recipes, then monster drops.
    var ITEM_FINDER_MAX = 30;
    var ITEM_FINDER_OTHERS = 10;

    function findItemSources(catalog, drops, query) {
        var q = String(query || '').trim().toLowerCase();
        // An empty query lists everything known (the finder's default view); one letter is too vague.
        if (q.length === 1) return [];
        var has = function (name) { return typeof name === 'string' && name.toLowerCase().indexOf(q) !== -1; };
        var sold = [], crafted = [], dropped = [];
        var shops = (catalog && catalog.shops) || {};
        var keys = Object.keys(shops);
        for (var i = 0; i < keys.length; i++) {
            var shop = shops[keys[i]];
            if (!shop) continue;
            var items = Array.isArray(shop.items) ? shop.items : [];
            for (var j = 0; j < items.length; j++) {
                if (!items[j] || !has(items[j].name)) continue;
                sold.push({ kind: shop.trader ? 'trader' : 'sold', item: items[j].name, price: items[j].price,
                    quantity: items[j].quantity, shop: shop.name, town: shop.town, townName: shop.townName,
                    at: shop.at, x: shop.x, y: shop.y });
            }
            var recipes = Array.isArray(shop.recipes) ? shop.recipes : [];
            for (var r = 0; r < recipes.length; r++) {
                var makes = recipes[r] && recipes[r].makes;
                if (!makes || !has(makes.name)) continue;
                crafted.push({ kind: 'recipe', item: makes.name, shop: shop.name, town: shop.town,
                    townName: shop.townName, at: shop.at, requires: recipes[r].requires || [] });
            }
        }
        sold.sort(function (a, b) { return (a.price || 0) - (b.price || 0); });
        var entries = (drops && drops.entries) || {};
        var monsters = Object.keys(entries);
        for (var m = 0; m < monsters.length; m++) {
            var mob = entries[monsters[m]];
            var list = mob && Array.isArray(mob.drops) ? mob.drops : [];
            for (var d = 0; d < list.length; d++) {
                if (!list[d] || !has(list[d].name)) continue;
                dropped.push({ kind: 'drop', item: list[d].name, monster: mob.name, seeds: mob.seeds || '' });
            }
        }
        // Shops get most rows, but a long price list never hides recipes and drops.
        var others = crafted.concat(dropped);
        var out = sold.slice(0, ITEM_FINDER_MAX - Math.min(others.length, ITEM_FINDER_OTHERS));
        return out.concat(others.slice(0, ITEM_FINDER_MAX - out.length));
    }

    // What the database holds, as one line for the Item Finder.
    function catalogSummary(catalog, drops) {
        var shops = (catalog && catalog.shops) || {};
        var names = {}, towns = {};
        var shopCount = 0, recipes = 0, traders = 0, dropCount = 0;
        var keys = Object.keys(shops);
        for (var i = 0; i < keys.length; i++) {
            var shop = shops[keys[i]];
            if (!shop) continue;
            if (shop.trader) traders++;
            else {
                shopCount++;
                if (shop.town) towns[shop.town] = true;
            }
            var items = Array.isArray(shop.items) ? shop.items : [];
            for (var j = 0; j < items.length; j++) if (items[j] && items[j].name) names[String(items[j].name).toLowerCase()] = true;
            recipes += Array.isArray(shop.recipes) ? shop.recipes.length : 0;
        }
        var entries = (drops && drops.entries) || {};
        var monsters = Object.keys(entries);
        for (var m = 0; m < monsters.length; m++) dropCount += entries[monsters[m]] && Array.isArray(entries[monsters[m]].drops) ? entries[monsters[m]].drops.length : 0;
        var itemCount = Object.keys(names).length;
        if (!itemCount && !recipes && !dropCount) return 'Stored: nothing yet. Run Tour All Towns to fill the database.';
        var plural = function (n, word) { return n + ' ' + word + (n === 1 ? '' : 's'); };
        return 'Stored: ' + plural(itemCount, 'item') + ' in ' + plural(shopCount, 'shop') + ' (' + plural(Object.keys(towns).length, 'town') + '), ' +
            plural(recipes, 'recipe') + ', ' + plural(traders, 'trader') + ', ' + plural(dropCount, 'monster drop');
    }

    // Monsters (codex uuid = map type_id) whose drops list the item, with their "Found in" names.
    function dropSources(index, item) {
        var out = [];
        var entries = index && index.entries;
        if (!entries) return out;
        var keys = Object.keys(entries);
        for (var i = 0; i < keys.length; i++) {
            var e = entries[keys[i]];
            var drops = e && Array.isArray(e.drops) ? e.drops : [];
            for (var j = 0; j < drops.length; j++) {
                if (itemMatches(drops[j], item)) { out.push({ typeId: keys[i], seeds: e.seeds || '' }); break; }
            }
        }
        return out;
    }

    // One codex page per call while the drop index is being built; returns the finished index or
    // null while it is still being read.
    function questDropIndex(bridge, now, wantFresh) {
        var stored = readStored(QUEST_DROPS_KEY);
        var fresh = stored && stored.entries && now - (stored.at || 0) < QUEST_DROPS_TTL_MS;
        if (!questDropBuild && fresh && !(wantFresh && stored.runTag !== questRunTag())) return stored;
        if (!bridge || !bridge.endpoints || !bridge.endpoints.codex) return stored || { entries: {} };
        // The codex failed lately: use what is known (not marked as read this run) and try later.
        if (!questDropBuild && questDropFailedAt && now - questDropFailedAt < QUEST_DROPS_RETRY_MS) return stored || { entries: {} };
        if (!questDropBuild) questDropBuild = { category: 'monster', page: 1, entries: {}, pending: false, at: 0, runId: questRunId, runTag: questRunTag(), errors: 0, retryAt: 0 };
        var build = questDropBuild;
        if (build.pending) {
            if (now - build.at > QUEST_SHOP_REQUEST_TIMEOUT_MS) build.pending = false; else return null;
        }
        if (now < build.retryAt) return null;
        var finish = function () {
            var index = { at: Date.now(), runTag: build.runTag, entries: build.entries };
            writeStored(QUEST_DROPS_KEY, index);
            if (questDropBuild === build) questDropBuild = null;
        };
        // Answers are matched to the page they were for: a late answer after a timeout is dropped.
        var asked = build.seq = (build.seq || 0) + 1;
        build.pending = true;
        build.at = now;
        try {
            bridge.get(bridge.endpoints.codex, { category: build.category, page: build.page, q: '', t: 'all' }).then(function (res) {
                if (questDropBuild !== build || build.runId !== questRunId || asked !== build.seq) return;
                build.pending = false;
                build.errors = 0;
                var topics = res && Array.isArray(res.result) ? res.result : [];
                for (var i = 0; i < topics.length; i++) {
                    var topic = topics[i];
                    if (!topic || !topic.uuid || !Array.isArray(topic.drops) || !topic.drops.length) continue;
                    build.entries[topic.uuid] = { name: topic.name, seeds: topic.seeds_on || '',
                        drops: topic.drops.map(function (d) { return { name: d && d.name, sprite: d && d.sprite }; }) };
                }
                if (res && res.has_next && build.page < QUEST_DROPS_MAX_PAGES) { build.page++; return; }
                if (build.category === 'monster') { build.category = 'boss'; build.page = 1; return; }
                finish();
            }, function () {
                if (questDropBuild !== build || asked !== build.seq) return;
                build.pending = false;
                build.errors++;
                if (build.errors < 3) {
                    build.retryAt = Date.now() + 5000 * build.errors;
                    return;
                }
                // Give up for now without saving a partial list as if it were complete.
                questDropBuild = null;
                questDropFailedAt = Date.now();
            });
        } catch (e) {
            questDropBuild = null;
            questDropFailedAt = now;
        }
        return null;
    }

    function questGold() {
        var hero = window.currentUser;
        if (hero && typeof hero.gold === 'number') return hero.gold;
        return potionGold();
    }

    function startTownVisit(town, reason, extra) {
        questTownVisit = { key: reason + ':' + town, town: town, reason: reason, entered: false, enteredAt: 0, runId: questRunId };
        if (extra) for (var k in extra) if (Object.prototype.hasOwnProperty.call(extra, k)) questTownVisit[k] = extra[k];
        return questTownVisit;
    }

    function finishTownVisit() {
        if (questTownVisit && questTownVisit.reason === 'tour') questTourVisited[questTownVisit.town] = Date.now();
        // A buy visit is tried once per QUEST_BUY_RETRY_MS whatever happened (bought, refused, shop
        // unreadable or gone), so an offer that cannot be bought never sends the hero back at once.
        if (questTownVisit && questTownVisit.reason === 'buy' && questTownVisit.objectiveKey) questBuyTried.add(questTownVisit.objectiveKey);
        questTownVisit = null;
    }

    function forgetShop(shopUuid) {
        var catalog = readStored(QUEST_SHOPS_KEY);
        if (!catalog || !catalog.shops || !catalog.shops[shopUuid]) return;
        delete catalog.shops[shopUuid];
        writeStored(QUEST_SHOPS_KEY, catalog);
    }

    // Shops of this town the catalog remembers but the (fully loaded) town no longer has.
    function forgetVanishedShops(townApi, townUuid, shops) {
        if (typeof townApi.loaded !== 'function' || !townApi.loaded()) return;
        var known = (readStored(QUEST_SHOPS_KEY) || {}).shops || {};
        var present = {};
        for (var s = 0; s < shops.length; s++) if (shops[s] && shops[s].uuid) present[shops[s].uuid] = true;
        var keys = Object.keys(known);
        for (var k = 0; k < keys.length; k++) {
            if (known[keys[k]] && known[keys[k]].town === townUuid && !present[keys[k]]) forgetShop(keys[k]);
        }
    }

    // On the world map: get into the visit's town (teleport or walk), then the town step takes over.
    function performTownVisit(api, now) {
        var visit = questTownVisit;
        if (visit.entered) {
            if (now - visit.enteredAt > QUEST_TOWN_ENTER_TIMEOUT_MS) finishTownVisit();
            return;
        }
        var result = questTownStep(api, visit.town, visit.key, now);
        if (result === 'travelling') return;
        if (result === 'entered') {
            visit.entered = true;
            visit.enteredAt = now;
            return;
        }
        if (visit.reason === 'buy' && visit.objectiveKey) questBuyTried.add(visit.objectiveKey);
        finishTownVisit();
    }

    // Idle: the nearest town the hero may enter that was not toured lately.
    function startTownTour(api, now) {
        if (!window.autoQuestTour || !(window.autoQuestAccept || window.autoQuestBuy)) return false;
        if (typeof api.towns !== 'function') return false;
        var me = api.origin();
        if (!me || typeof me.x !== 'number' || typeof me.y !== 'number') return false;
        var tier = questHeroTier();
        var towns = api.towns() || [];
        var best = null, bestD = Infinity;
        for (var i = 0; i < towns.length; i++) {
            var town = towns[i];
            if (!town || !town.uuid || typeof town.x !== 'number' || typeof town.y !== 'number') continue;
            if (typeof town.tier === 'number' && town.tier > tier) continue;
            if (questTourVisited[town.uuid] && now - questTourVisited[town.uuid] < QUEST_TOUR_REVISIT_MS) continue;
            var d = tileDistance(me, town);
            if (d < bestD) { best = town; bestD = d; }
        }
        if (!best) return false;
        startTownVisit(best.uuid, 'tour');
        performTownVisit(api, now);
        return true;
    }

    // In a town: note what its shops sell (stale entries only) and, on a buy visit, buy the item.
    // Returns true while there is shop work left.
    function performShopWork(bridge, townUuid, now) {
        if (!window.autoQuestBuy) return false;
        var townApi = window.gigaTownApi;
        if (!townApi || typeof townApi.shops !== 'function' || !bridge.endpoints || !bridge.endpoints.shopkeeper) return false;
        var visit = questTownVisit && questTownVisit.town === townUuid ? questTownVisit : null;
        var work = questShopWork;
        if (!work || work.town !== townUuid || work.runId !== questRunId) {
            var catalog = readStored(QUEST_SHOPS_KEY) || {};
            var known = catalog.shops || {};
            var queue = [];
            var shops = townApi.shops() || [];
            forgetVanishedShops(townApi, townUuid, shops);
            for (var i = 0; i < shops.length; i++) {
                var shop = shops[i];
                var kind = shopKind(shop);
                if (!shop || !shop.uuid || QUEST_SHOP_TYPES.indexOf(kind) === -1) continue;
                var isOffer = visit && visit.reason === 'buy' && visit.offer && visit.offer.shopUuid === shop.uuid;
                if (!isOffer && known[shop.uuid] && now - (known[shop.uuid].at || 0) < QUEST_SHOP_RESCAN_MS) continue;
                queue.push({ uuid: shop.uuid, name: shop.name, kind: kind, offer: !!isOffer });
            }
            work = questShopWork = { town: townUuid, queue: queue, buys: [], pending: false, at: 0, runId: questRunId };
        }
        if (work.pending) {
            if (now - work.at < QUEST_SHOP_REQUEST_TIMEOUT_MS) return true;
            work.pending = false;
            work.buys = [];
        }
        if (now - work.at < QUEST_SHOP_PACE_MS) return true;
        if (work.buys.length) {
            var params = work.buys.shift();
            work.pending = true;
            work.at = now;
            var objectiveKey = work.objectiveKey;
            bridge.post(bridge.endpoints.shopkeeper, params).then(function (res) {
                if (questShopWork !== work || work.runId !== questRunId) return;
                work.pending = false;
                if (!res || !res.success) work.buys = [];
                else if (isGearItem(work.buyItem)) requestAutoEquip();
                if (!work.buys.length) {
                    if (objectiveKey) questBuyTried.add(objectiveKey);
                    questData.needRefresh = true;
                }
            }, function () {
                if (questShopWork !== work) return;
                work.pending = false;
                work.buys = [];
                if (objectiveKey) questBuyTried.add(objectiveKey);
            });
            return true;
        }
        if (work.queue.length) {
            var next = work.queue.shift();
            work.pending = true;
            work.at = now;
            bridge.get(bridge.endpoints.shopkeeper, { uuid: next.uuid }).then(function (res) {
                if (questShopWork !== work || work.runId !== questRunId) return;
                work.pending = false;
                var inventory = res && res.result && Array.isArray(res.result.inventory) ? res.result.inventory : null;
                if (!inventory) return;
                rememberShop(townUuid, next, next.kind, inventory);
                var buyVisit = questTownVisit;
                if (!next.offer || !buyVisit || buyVisit.reason !== 'buy' || !buyVisit.item) return;
                var entry = null;
                for (var i = 0; i < inventory.length; i++) if (itemMatches(inventory[i], buyVisit.item)) { entry = inventory[i]; break; }
                var price = shopPrice(entry);
                if (!entry || !price) { questBuyTried.add(buyVisit.objectiveKey); return; }
                var stock = entry.quantity != null ? Number(entry.quantity) : buyVisit.item.remaining;
                var qty = Math.min(buyVisit.item.remaining, stock, Math.floor(questGold() / price));
                work.buys = shopBuyRequest(next.kind, entry, qty, next.uuid);
                work.buyItem = entry;
                work.objectiveKey = buyVisit.objectiveKey;
                if (!work.buys.length) questBuyTried.add(buyVisit.objectiveKey);
            }, function () {
                if (questShopWork !== work) return;
                work.pending = false;
            });
            return true;
        }
        return false;
    }

    /* ---- Tour All Towns ------------------------------------------------- */
    // On request: visit every town the hero may enter (nearest first, Teleport setting decides
    // teleport or walk) and note what its item buildings sell or craft, plus traveling traders
    // met on the map, in the shop catalog Auto Quests buys from. Never buys and never fights;
    // while it runs the other map automation starts nothing new (window.gigaTourActive).
    var TOUR_TICK_MS = 1000;
    var TOUR_SHOP_TYPES = [0, 10, 11, HERBALIST_TYPE, 40];
    var TOUR_TRADER_RANGE = 15;
    var TOUR_MAX_RETRIES = 1;
    var TOUR_MAX_TRADERS = 20;
    var TOUR_MAX_LEAVES = 3;
    var townTour = null;
    var tourTimer = null;
    var tourLastSummary = '';
    window.gigaTourActive = false;

    function startAllTownsTour() {
        if (townTour) return false;
        var bridge = window.gigaQuestBridge;
        if (!bridge || typeof bridge.get !== 'function' || !bridge.endpoints || !bridge.endpoints.shopkeeper) {
            notify('Town tour: the game is not ready yet');
            return false;
        }
        townTour = { phase: 'plan', phaseAt: Date.now(), queue: [], index: 0, retries: 0, travel: null,
            shops: [], pending: null, seq: 0, readAt: 0, leaveAsked: false, leaveTries: 0, traders: {}, traderReads: 0,
            readShops: {}, held: false,
            towns: 0, shopsRead: 0, recipes: 0, tradersRead: 0, failed: 0 };
        window.gigaTourActive = true;
        notify('Town tour started');
        if (!tourTimer) allTownsTourTick();
        return true;
    }

    function stopAllTownsTour(message) {
        townTour = null;
        window.gigaTourActive = false;
        if (tourTimer) { clearTimeout(tourTimer); tourTimer = null; }
        if (message) {
            tourLastSummary = message;
            notify(message);
        }
        refreshTourControls();
    }

    function allTownsTourStatus() {
        var tour = townTour;
        if (!tour) return tourLastSummary || 'Not running';
        var town = tour.queue[tour.index];
        if (tour.phase === 'plan' || !town) return 'Planning the tour';
        return 'Tour ' + (tour.index + 1) + '/' + tour.queue.length + ': ' + (town.name || town.uuid);
    }

    function allTownsTourTick() {
        tourTimer = null;
        if (!townTour) return;
        try { performAllTownsTour(Date.now()); } catch (e) { console.warn('[GigaQuickHacks] townTour error:', e); }
        if (townTour) tourTimer = setTimeout(allTownsTourTick, TOUR_TICK_MS);
    }

    // Towns the hero may enter, nearest first from where he stands (then from each town).
    function planTourTowns(api) {
        var me = api.origin();
        if (!me || typeof me.x !== 'number' || typeof me.y !== 'number') return null;
        var tier = questHeroTier();
        var left = [];
        var all = typeof api.towns === 'function' ? api.towns() || [] : [];
        for (var i = 0; i < all.length; i++) {
            var t = all[i];
            if (!t || !t.uuid || typeof t.x !== 'number' || typeof t.y !== 'number') continue;
            if (typeof t.tier === 'number' && t.tier > tier) continue;
            left.push(t);
        }
        var order = [];
        var from = { x: me.x, y: me.y };
        while (left.length) {
            var best = 0;
            for (var j = 1; j < left.length; j++) if (tileDistance(from, left[j]) < tileDistance(from, left[best])) best = j;
            var next = left.splice(best, 1)[0];
            order.push({ uuid: next.uuid, name: next.name });
            from = next;
        }
        return order;
    }

    function setTourPhase(tour, phase, now) {
        tour.phase = phase;
        tour.phaseAt = now;
        tour.leaveAsked = false;
    }

    function startTourTown(tour, index, now) {
        tour.index = index;
        tour.retries = 0;
        tour.travel = null;
        tour.shops = [];
        tour.readShops = {};
        tour.leaveTries = 0;
        if (index >= tour.queue.length) {
            var plural = function (n, word) { return n + ' ' + word + (n === 1 ? '' : 's'); };
            var summary = 'Town tour done: ' + plural(tour.towns, 'town') + ', ' + plural(tour.shopsRead, 'shop') + ', ' + plural(tour.recipes, 'recipe');
            if (tour.tradersRead) summary += ', ' + plural(tour.tradersRead, 'trader');
            if (tour.failed) summary += ' (' + plural(tour.failed, 'town') + ' failed)';
            stopAllTownsTour(summary);
            return;
        }
        setTourPhase(tour, 'travel', now);
        notify(allTownsTourStatus());
    }

    // Success or failure, a town ends through 'leave': out of the town, then the next one.
    function failTourTown(tour, now) {
        tour.failed++;
        setTourPhase(tour, 'leave', now);
    }

    // The tour lost its town (a refill trip, the player left): go back once.
    function lostTourTown(tour, now) {
        if (tour.retries >= TOUR_MAX_RETRIES) { failTourTown(tour, now); return; }
        tour.retries++;
        tour.travel = null;
        tour.shops = [];
        setTourPhase(tour, 'travel', now);
    }

    // One shopkeeper read at a time; a late answer for an older request is dropped.
    function sendTourRead(tour, shopUuid, now, onInventory) {
        var bridge = window.gigaQuestBridge;
        var asked = ++tour.seq;
        tour.pending = { seq: asked, at: now };
        tour.readAt = now;
        var current = function () { return townTour === tour && tour.pending && tour.pending.seq === asked; };
        try {
            bridge.get(bridge.endpoints.shopkeeper, { uuid: shopUuid }).then(function (res) {
                if (!current()) return;
                tour.pending = null;
                var result = res && res.result;
                if (result && Array.isArray(result.inventory)) onInventory(result.inventory, result);
            }, function () {
                if (current()) tour.pending = null;
            });
        } catch (e) {
            tour.pending = null;
        }
    }

    function startTourRead(tour, townApi, town, now) {
        var shops = townApi.shops() || [];
        forgetVanishedShops(townApi, town.uuid, shops);
        var seen = {};
        tour.shops = [];
        for (var i = 0; i < shops.length; i++) {
            var shop = shops[i];
            var kind = shopKind(shop);
            if (!shop || !shop.uuid || seen[shop.uuid] || tour.readShops[shop.uuid] || TOUR_SHOP_TYPES.indexOf(kind) === -1) continue;
            seen[shop.uuid] = true;
            tour.shops.push({ uuid: shop.uuid, name: shop.name, kind: kind });
        }
        setTourPhase(tour, 'read', now);
        tour.readAt = 0;
        tourReadStep(tour, town, now);
    }

    function tourReadStep(tour, town, now) {
        if (now - tour.readAt < QUEST_SHOP_PACE_MS) return;
        if (!tour.shops.length) {
            tour.towns++;
            // Auto Quests' idle tour need not visit it again right away.
            questTourVisited[town.uuid] = now;
            setTourPhase(tour, 'leave', now);
            return;
        }
        var shop = tour.shops.shift();
        sendTourRead(tour, shop.uuid, now, function (inventory) {
            rememberShop(town.uuid, shop, shop.kind, inventory, { townName: town.name });
            if (tour.readShops[shop.uuid]) return;
            tour.readShops[shop.uuid] = true;
            tour.shopsRead++;
            if (shop.kind === HERBALIST_TYPE) {
                for (var i = 0; i < inventory.length; i++) if (inventory[i] && inventory[i].makes) tour.recipes++;
            }
        });
    }

    // Traveling traders close to the hero on the world map: read each once per tour.
    function noteTourTraders(tour, api, now) {
        if (typeof api.traders !== 'function' || now - tour.readAt < QUEST_SHOP_PACE_MS) return false;
        if (tour.traderReads >= TOUR_MAX_TRADERS) return false;
        var me = api.origin();
        if (!me || typeof me.x !== 'number') return false;
        var traders = api.traders() || [];
        for (var i = 0; i < traders.length; i++) {
            var t = traders[i];
            if (!t || !t.id || tour.traders[t.id] || typeof t.x !== 'number') continue;
            if (tileDistance(me, t) > TOUR_TRADER_RANGE) continue;
            tour.traders[t.id] = true;
            tour.traderReads++;
            if (tour.travel) restartQuestTravel(tour.travel, now);
            sendTourRead(tour, t.id, now, function (inventory, result) {
                var kind = typeof result.type === 'number' ? result.type : 0;
                rememberShop(null, { uuid: t.id, name: t.name || result.name }, kind, inventory, { trader: true, x: t.x, y: t.y });
                tour.tradersRead++;
            });
            return true;
        }
        return false;
    }

    function performAllTownsTour(now) {
        var tour = townTour;
        var api = window.gigaSceneApi;
        var townApi = window.gigaTownApi;
        // A fight or a potion refill trip goes first; the tour's clocks wait with it.
        if (window.inBattle || window.gigaRefillActive) {
            // A town still mounting when the pause began may be gone after it: enter it again.
            if (!tour.held && tour.phase === 'enter') lostTourTown(tour, now);
            tour.held = true;
            tour.phaseAt = now;
            if (tour.travel) restartQuestTravel(tour.travel, now);
            return;
        }
        tour.held = false;
        if (tour.pending) {
            if (now - tour.pending.at < QUEST_SHOP_REQUEST_TIMEOUT_MS) return;
            tour.pending = null; // unanswered: skip that shop
        }
        if (tour.phase === 'plan') {
            if (townApi) {
                if (!tour.leaveAsked) {
                    tour.leaveAsked = true;
                    tour.phaseAt = now;
                    if (typeof townApi.leave === 'function') townApi.leave();
                } else if (now - tour.phaseAt > QUEST_TOWN_ENTER_TIMEOUT_MS) stopAllTownsTour('Town tour: could not leave the town');
                return;
            }
            if (!api) {
                if (now - tour.phaseAt > QUEST_TOWN_ENTER_TIMEOUT_MS) stopAllTownsTour('Town tour: open the world map first');
                return;
            }
            var hero = window.currentUser || liveHero();
            if (!hero || typeof hero.tier !== 'number') { stopAllTownsTour('Town tour: hero tier unknown'); return; }
            var queue = planTourTowns(api);
            if (!queue) { stopAllTownsTour('Town tour: hero position unknown'); return; }
            if (!queue.length) { stopAllTownsTour('Town tour: no towns to visit'); return; }
            tour.queue = queue;
            startTourTown(tour, 0, now);
            return;
        }
        var town = tour.queue[tour.index];
        var inTown = !!townApi && typeof townApi.uuid === 'function' && (typeof townApi.loaded !== 'function' || townApi.loaded());
        if (api && !townApi && noteTourTraders(tour, api, now)) return;
        switch (tour.phase) {
            case 'travel':
                if (townApi) {
                    // Already inside: the right town is read, any other one is left first.
                    if (inTown && townApi.uuid() === town.uuid) startTourRead(tour, townApi, town, now);
                    else if (!tour.leaveAsked && typeof townApi.leave === 'function') { tour.leaveAsked = true; tour.phaseAt = now; townApi.leave(); }
                    else if (tour.leaveAsked && now - tour.phaseAt > QUEST_TOWN_ENTER_TIMEOUT_MS) failTourTown(tour, now);
                    return;
                }
                if (!api) {
                    if (now - tour.phaseAt > QUEST_TOWN_ENTER_TIMEOUT_MS) failTourTown(tour, now);
                    return;
                }
                if (questTeleports()) {
                    if (typeof api.enterTown === 'function' && api.enterTown(town.uuid)) setTourPhase(tour, 'enter', now);
                    else failTourTown(tour, now);
                    return;
                }
                if (!tour.travel) {
                    var tile = typeof api.townTile === 'function' ? api.townTile(town.uuid) : null;
                    if (!tile) { failTourTown(tour, now); return; }
                    tour.travel = makeQuestTravel(tile, QUEST_TRAVEL_ARRIVE);
                }
                var step = questTravelStep(api, tour.travel, now);
                if (step === 'travelling') return;
                tour.travel = null;
                if (step === 'arrived' && api.enterTown(town.uuid, true)) setTourPhase(tour, 'enter', now);
                else failTourTown(tour, now);
                return;
            case 'enter':
                if (inTown) {
                    if (townApi.uuid() === town.uuid) startTourRead(tour, townApi, town, now);
                    else failTourTown(tour, now);
                    return;
                }
                if (now - tour.phaseAt > QUEST_TOWN_ENTER_TIMEOUT_MS) failTourTown(tour, now);
                return;
            case 'read':
                if (!inTown || townApi.uuid() !== town.uuid) { lostTourTown(tour, now); return; }
                tourReadStep(tour, town, now);
                return;
            case 'leave':
                if (!townApi) {
                    if (api) startTourTown(tour, tour.index + 1, now);
                    else if (now - tour.phaseAt > QUEST_TOWN_ENTER_TIMEOUT_MS) stopAllTownsTour('Town tour: the world map did not come back');
                    return;
                }
                if (!tour.leaveAsked || now - tour.phaseAt > QUEST_TOWN_ENTER_TIMEOUT_MS) {
                    if (tour.leaveTries >= TOUR_MAX_LEAVES) {
                        stopAllTownsTour('Town tour: could not leave ' + (town.name || town.uuid));
                        return;
                    }
                    tour.leaveTries++;
                    tour.leaveAsked = true;
                    tour.phaseAt = now;
                    if (typeof townApi.leave === 'function') townApi.leave();
                }
                return;
        }
    }

    // An item objective: buy it where a known shop sells it, else hunt the monsters that drop it.
    function performQuestItem(api, bridge, objective, now) {
        if (window.autoQuestBuy && !questBuyTried.has(objective.key)) {
            var offer = findShopOffer(readStored(QUEST_SHOPS_KEY), objective);
            if (offer && questGold() >= offer.price && offer.town) {
                startTownVisit(offer.town, 'buy', { offer: offer, item: objective, objectiveKey: objective.key });
                performTownVisit(api, now);
                return;
            }
        }
        var index = questDropIndex(bridge, now, questDropMissRun === questRunId);
        if (!index) return;
        var sources = dropSources(index, objective);
        if (!sources.length) {
            if (questDropMissRun !== questRunId && index.runTag !== questRunTag()) {
                // Met new monsters since the index was read? Read the codex again once per run.
                questDropMissRun = questRunId;
                return;
            }
            restQuestObjective(objective);
            return;
        }
        var typeIds = [], names = [];
        for (var i = 0; i < sources.length; i++) {
            typeIds.push(sources[i].typeId);
            var parts = String(sources[i].seeds || '').split(',');
            for (var p = 0; p < parts.length; p++) if (parts[p].trim()) names.push(parts[p].trim());
        }
        var regions = typeof api.regionsNamed === 'function' ? api.regionsNamed(names) : [];
        var locations = [];
        for (var r = 0; r < (regions || []).length; r++) locations.push({ region: regions[r] });
        performQuestKill(api, { kind: 'kill', source: 'item', key: objective.key, typeId: null, typeIds: typeIds,
            locations: locations, label: objective.label }, now);
    }

    /* ---- Auto Quests: story "Dismantle items (N)" ---------------------- */
    // The story metaHint {req_key: 'dismantleitems', req_meta_hint: N} (verified live) is done by
    // dismantling the N weakest spares Auto Junk would sell anyway (or ones already marked junk):
    // never equipped, loadout, locked or ornate+ gear. Once per STORY_DISMANTLE_GAP_MS.
    var STORY_DISMANTLE_GAP_MS = 10 * 60000;
    var STORY_DISMANTLE_MAX = 10;
    var storyDismantleAt = -Infinity;
    var storyDismantleBusy = 0;

    function storyDismantleCount(metaHints) {
        for (var i = 0; i < (metaHints || []).length; i++) {
            var h = metaHints[i];
            if (!h || h.req_key !== 'dismantleitems') continue;
            var m = h.req_meta_hint;
            var n = m && typeof m === 'object' && m.amount ? Number(m.amount.num_required) - Number(m.amount.num_acquired) : Number(m);
            return Math.min(STORY_DISMANTLE_MAX, n > 0 ? n : 1);
        }
        return 0;
    }

    function pickStoryDismantle(inventory, equipment, heroTier, n) {
        var keep = protectedUuids(equipment);
        var seen = {};
        var list = chooseJunk(inventory, equipment, heroTier).concat(inventory.filter(function (it) {
            return it && it.junk && !it.locked && (it.type === 'weapon' || it.type === 'armor') && !keep[it.uuid] &&
                qualityRank(it) < QUALITY_RANK.ornate;
        })).filter(function (it) { if (seen[it.uuid]) return false; seen[it.uuid] = true; return true; });
        list.sort(function (a, b) { return ((a.tier || 0) - (b.tier || 0)) || (qualityRank(a) - qualityRank(b)) || ((a.level || 0) - (b.level || 0)); });
        return list.slice(0, n);
    }

    function performStoryDismantle(bridge, store, now) {
        var n = storyDismantleCount(store && store.metaHints);
        if (!n || now - storyDismantleAt < STORY_DISMANTLE_GAP_MS) return;
        if (storyDismantleBusy && now - storyDismantleBusy < UPKEEP_JOB_TIMEOUT_MS) return;
        storyDismantleAt = now;
        var run = storyDismantleBusy = now;
        var free = function () { if (storyDismantleBusy === run) storyDismantleBusy = 0; };
        fetchInventory().then(function (inventory) {
            var picks = inventory ? pickStoryDismantle(inventory, (window.currentUser && window.currentUser.equipment) || {}, questHeroTier(), n) : [];
            if (!picks.length) {
                free();
                if (inventory) notify('The story wants items dismantled, but no spare gear is weak enough');
                return;
            }
            var done = 0;
            var chain = Promise.resolve();
            picks.forEach(function (it) {
                chain = chain.then(function () {
                    return bridge.post(String(window.SERVER_URI || '') + '/api/inventory/', { uuid: it.uuid, quantity: 1, action: 'dismantle' })
                        .then(function (r) { if (r && r.success !== false) done++; }, function () {});
                });
            });
            return chain.then(function () {
                free();
                if (!done) return;
                notify('Story: dismantled ' + done + ' spare item' + (done === 1 ? '' : 's'));
                questData.needRefresh = true;
                if (typeof bridge.refreshStory === 'function') bridge.refreshStory();
            });
        }, free);
    }

    // Auto Quests is idle (no objective it can work on, no town tour) as of its last tick: Auto
    // Battle fights meanwhile instead of leaving the hero standing (0 XP while Auto Quests is on).
    // The state is trusted only while Auto Quests keeps ticking.
    var QUEST_IDLE_FRESH_MS = 10000;
    var questIdleSeenAt = 0;

    function questIsIdle(now) {
        return !!window.autoQuest && questIdleSeenAt > 0 && now - questIdleSeenAt <= QUEST_IDLE_FRESH_MS;
    }

    function performAutoQuest() {
        if (!window.autoQuest) return;
        // Any tick that does not end in the idle branch below ends the hand-over (in-battle ticks
        // keep it: Auto Battle's own fight is running).
        if (!window.inBattle) questIdleSeenAt = 0;
        if (window.inBattle) {
            questWasInBattle = true;
            if (!window.activateAutoBattle) doBattleTurn();
            return;
        }
        if (questWasInBattle) {
            questWasInBattle = false;
            if (questPendingEngage) questPendingEngage.cancelled = true;
            questPendingEngage = null;
            // Keep the search: the patrol (or the walk) goes on from where the fight caught the hero.
            if (questSearch) resumeQuestSearch(questSearch, Date.now(), true);
            if (questTownTravel) restartQuestTravel(questTownTravel.travel, Date.now());
            questData.needRefresh = true;
            return;
        }
        var now = Date.now();
        // A potion refill trip, a town tour or a dungeon run owns the map.
        if (window.gigaRefillActive || window.gigaTourActive || window.gigaDungeonActive) { holdQuestTravel(now); return; }
        if (questPendingEngage) {
            if (now - questPendingEngage.at <= QUEST_ENGAGE_TIMEOUT_MS) return;
            questPendingEngage.cancelled = true;
            if (questSearch && questPendingEngage.id) {
                questSearch.fails[questPendingEngage.id] = (questSearch.fails[questPendingEngage.id] || 0) + 1;
                resumeQuestSearch(questSearch, now);
            }
            questPendingEngage = null;
        }
        var bridge = window.gigaQuestBridge;
        if (!bridge) return;
        var store = bridge.storyStore || {};
        if (store.conversationOpen) {
            holdQuestTravel(now);
            if (questTalkTarget && questConversationStartedAt && now - questConversationStartedAt > QUEST_CONVERSATION_TIMEOUT_MS) {
                store.conversationOpen = false;
                store.focusedQuestgiver = null;
                abandonQuestTalkTarget();
                return;
            }
            advanceQuestConversation(now);
            return;
        }
        // Needs no map or town: runs beside whatever the quest loop does next.
        performStoryDismantle(bridge, store, now);
        if (belowMinimum(liveHero(), window.autoBattleMinHpPercent, window.autoBattleMinManaPercent)) {
            holdQuestTravel(now);
            if (!questLowNotified) {
                questLowNotified = true;
                notify('Auto Quests is waiting for HP/mana above the Auto Battle minimum');
            }
            return;
        }
        questLowNotified = false;
        if (!questData.hasLoaded || questData.needRefresh || now - questData.refreshedAt >= QUEST_REFRESH_MS) {
            if (!questData.loading) refreshQuestData();
            if (!questData.hasLoaded || questData.loading || questData.needRefresh) return;
        }
        if (window.gigaTown) {
            performTownStep(bridge, now);
            return;
        }
        questTownLeaving = null;
        if (questTalkTarget && now - questTalkTarget.enteredAt > QUEST_TOWN_ENTER_TIMEOUT_MS) abandonQuestTalkTarget();
        var api = window.gigaSceneApi;
        if (!api) return;
        if (performNpcPickup(api, bridge, now)) { holdQuestTravel(now); return; }
        if (questTownVisit) {
            performTownVisit(api, now);
            return;
        }
        var choice = {
            metaHints: store.metaHints,
            trackedQuests: parseTrackedQuests(questData.trackerSync, bridge.gameContext && bridge.gameContext.tracked_quest),
            mapData: questData.mapData,
            questgivers: store.questgivers,
            autoQuestAccept: window.autoQuestAccept,
            trackedKillsByBattle: !!window.activateAutoBattle,
            skipTried: questSkipAny,
            completeTried: questCompleteTried,
            acceptTried: function (key) { return questAcceptTried.has(key); }
        };
        questNeeded = questNeededTypes(choice);
        var objective = chooseQuestObjective(choice);
        if (!objective) {
            if (startTownTour(api, now)) return;
            // Nothing Auto Quests can do: Auto Battle may fight meanwhile (see questIsIdle).
            questIdleSeenAt = now;
            if (!questIdleNotified) {
                questIdleNotified = true;
                choice.skipTried = null;
                notify(window.activateAutoBattle ? 'No quest step to do right now; Auto Battle fights meanwhile'
                    : chooseQuestObjective(choice) ? 'No quest targets found nearby; retrying in a minute'
                    : 'No automatic quest objectives left');
            }
            return;
        }
        questIdleNotified = false;
        if (objective.kind === 'complete') {
            lastQuestActionAt = now;
            questCompleteTried.add(objective.key);
            var request = bridge.post(bridge.endpoints.tracker, { action: 'complete', uuid: objective.questUuid, type_id: objective.typeId });
            if (request && typeof request.then === 'function') {
                request.then(function () { questData.needRefresh = true; }, function () { questData.needRefresh = true; });
            } else {
                questData.needRefresh = true;
            }
            return;
        }
        if (objective.kind === 'talk') {
            if (questTalkTarget && questTalkTarget.key === objective.key) return;
            if (now - lastQuestActionAt < QUEST_ACTION_PACE_MS) return;
            var entering = questTownStep(api, objective.town, objective.key, now);
            if (entering === 'travelling') return;
            lastQuestActionAt = now;
            if (entering !== 'entered') {
                questSkipTried.add(objective.key);
                return;
            }
            questTalkTarget = { key: objective.key, town: objective.town, giver: objective.giver,
                source: objective.source, opened: false, enteredAt: now, runId: questRunId };
            return;
        }
        if (objective.kind === 'item') {
            performQuestItem(api, bridge, objective, now);
            return;
        }
        if (objective.kind === 'dungeon') {
            performStoryDungeon(objective, now);
            return;
        }
        if (objective.kind === 'kill') {
            if (objective.typeId && (objective.source === 'tracked' || !objective.locations || !objective.locations.length)) {
                var codexLocations = questCodexLocations(objective.typeId, now);
                if (codexLocations === null) return;
                objective.codexLocations = codexLocations;
            }
            performQuestKill(api, objective, now);
        }
    }

    /* ---- Auto Walk ------------------------------------------------------ */
    function ensureStartPosition() {
        if (window.startPosition != null) return true;
        var u = window.currentUser;
        if (u && u.location) {
            window.startPosition = [u.location.longitude, u.location.latitude];
            return true;
        }
        return false;
    }

    function performWalk() {
        if (!window.autoWalk || window.gigaRefillActive || window.gigaTourActive || window.autoQuest || window.gigaDungeonActive) return;
        if (!ensureStartPosition()) return;
        var scene = findGameScene();
        if (!scene || typeof scene.setDestination !== 'function') return;
        var bar = getRightBar();
        window.allowWalk = !bar || bar.children.length === 0;
        var now = Date.now();
        if (window.autoWalk == 3) {
            if ((window.refreshLastWalk && now > window.lastWalk + window.walkDelay / 2 && window.walkFrequency < 1) ||
                (window.walkFrequency > 1 && window.allowWalk)) {
                window.lastWalk = now;
                window.refreshLastWalk = false;
                scene.setDestination({ x: window.startPosition[0], y: window.startPosition[1] });
            }
        } else if (!window.inBattle && now > window.lastWalk + window.walkDelay) {
            if (window.walkFrequency < 1 || (window.walkFrequency > 1 && window.allowWalk)) {
                window.lastWalk = now;
                var range = window.autoWalk == 1 ? 5 : 8;
                var walkTo = {
                    x: window.startPosition[0] + randomIntFromInterval(-range, range),
                    y: window.startPosition[1] + randomIntFromInterval(-range, range)
                };
                scene.setDestination(walkTo);
            }
        }
    }

    function autoWalkTick() {
        if (!window.autoWalk) { walkTimer = null; return; }
        try { performWalk(); } catch (e) { console.warn('[GigaQuickHacks] autoWalk error:', e); }
        walkTimer = setTimeout(autoWalkTick, 250);
    }

    function syncAutoWalk() {
        if (window.autoWalk && !walkTimer) autoWalkTick();
        if (!window.autoWalk && walkTimer) { clearTimeout(walkTimer); walkTimer = null; }
    }

    /* ---- Battle Dungeons ------------------------------------------------ */
    // Gauntlet dungeons (world-map points of interest with dungeon_mode "gauntlet") are a chain of
    // fights the game runs by itself once started: its gauntlet scene asks for the next battle after
    // each one won and goes back to the map when the chain ends. Auto Battle plays the turns, Auto
    // Continue closes the results. Verified live: GET /api/dungeon/ {shop_uuid} answers available /
    // dungeon_mode from anywhere; the dungeon screen opens with the map's openPoi
    // (gigaSceneApi.enterPoi) after a teleport to the dungeon, and its own startGauntlet() starts the
    // run (one Skeleton Key). Deep dungeons (exploration floors) are left alone.
    var DUNGEON_TICK_MS = 2000;
    var DUNGEON_INFO_MS = 60000;      // availability answers are reused this long
    var DUNGEON_REST_MS = 10 * 60000; // a dungeon that refused or failed is left alone this long
    var DUNGEON_STEP_MS = 30000;      // opening the screen, starting the run
    var DUNGEON_WALK_MS = 5 * 60000;  // walking there (Teleport off)
    var DUNGEON_RUN_MS = 20 * 60000;  // a whole run
    var DUNGEON_QUIET_MS = 15000;     // the dungeon scene with no fight this long is stuck
    var DUNGEON_HARD_MS = 6 * 3600000; // a dungeon lost in its first fight is left alone this long
    var DUNGEON_TASKS_MS = 5 * 60000;  // how often the quest tracker is read for dungeon tasks
    var dungeonHard = {};              // uuid -> until (XP runs only: lost in the first fight)
    var dungeonTasks = null;           // {at, loading, open}: open "Complete dungeons" quest tasks
    var DUNGEON_STORY_WAIT_MS = 60000;
    var dungeonTimer = null;
    var dungeonRun = null;            // {uuid, name, story, phase: travel|open|run, at, opened, sawScene, dest}
    var dungeonInfo = {};             // uuid -> {at, loading, available, mode, tokens}
    var dungeonRest = {};             // uuid -> time it may be tried again
    var dungeonStoryWanted = 0;       // when Auto Quests asked for the story dungeon
    window.gigaDungeonActive = false;

    function dungeonPois(api) {
        var tier = questHeroTier();
        var list = typeof api.pois === 'function' ? api.pois() || [] : [];
        return list.filter(function (p) {
            if (!p || p.poi_type !== 'dungeon' || !(Number(p.tier) <= tier)) return false;
            var info = dungeonInfo[p.uuid];
            var mode = (info && info.mode) || p.mode;
            return !mode || mode === 'gauntlet';
        });
    }

    // The cached availability of one dungeon, or null while it is being asked.
    function dungeonInfoFor(uuid, now) {
        var info = dungeonInfo[uuid];
        if (info && (info.loading ? now - info.at < DUNGEON_STEP_MS : now - info.at < DUNGEON_INFO_MS)) return info.loading ? null : info;
        var bridge = window.gigaQuestBridge;
        if (!bridge || typeof bridge.get !== 'function') return null;
        var entry = dungeonInfo[uuid] = { at: now, loading: true };
        bridge.get(apiUrl('dungeon/'), { mode: 'default', tier: questHeroTier(), shop_uuid: uuid, events_enabled: true, events_selected: '' }).then(function (r) {
            if (dungeonInfo[uuid] !== entry) return;
            entry.loading = false;
            entry.at = Date.now();
            entry.available = !!(r && r.success !== false && r.available);
            // A run left between floors ("Continue Floor 3") goes on with the same button.
            entry.cont = !!(r && r.success !== false && r.continue_available);
            entry.contCost = Number(r && r.cost_to_continue) || 0;
            entry.mode = (r && r.dungeon_mode) || null;
            entry.tokens = r && typeof r.tokens_available === 'number' ? r.tokens_available : null;
        }, function () {
            if (dungeonInfo[uuid] !== entry) return;
            entry.loading = false;
            entry.at = Date.now();
            entry.available = false;
        });
        return null;
    }

    // Open quest tasks "Complete dungeons" (tracker task key gauntlet), read every DUNGEON_TASKS_MS;
    // null while the first answer is pending.
    function dungeonTasksOpen(now) {
        if (dungeonTasks && (dungeonTasks.loading ? now - dungeonTasks.at < DUNGEON_STEP_MS : now - dungeonTasks.at < DUNGEON_TASKS_MS)) {
            return dungeonTasks.open;
        }
        var bridge = window.gigaQuestBridge;
        if (!bridge || !bridge.endpoints || !bridge.endpoints.tracker || typeof bridge.post !== 'function') return 0;
        var prev = dungeonTasks;
        var entry = dungeonTasks = { at: now, loading: true, open: prev ? prev.open : null };
        bridge.post(bridge.endpoints.tracker, { action: 'sync' }).then(function (sync) {
            if (dungeonTasks !== entry) return;
            var open = 0;
            parseTrackedQuests(sync, null).forEach(function (q) {
                (q.tasks || []).forEach(function (t) { if (t && t.key === 'gauntlet' && t.done < t.total) open += t.total - t.done; });
            });
            entry.loading = false;
            entry.at = Date.now();
            entry.open = open;
        }, function () {
            if (dungeonTasks !== entry) return;
            entry.loading = false;
            entry.at = Date.now();
            entry.open = entry.open || 0;
        });
        return entry.open;
    }

    // A dungeon whose screen offers a Tier choice (no fixed dungeon_info): an easy run takes tier 1.
    function dungeonTierChoice(p) {
        return p.fixed === false || (p.fixed == null && !p.mode);
    }

    // Easy runs (quest tasks, the story) take the lowest dungeon (tier 1 where it can be chosen),
    // the nearest among equals; XP runs the highest tier, nearest among equals.
    function pickDungeon(api, now, easy, story) {
        var me = api.origin();
        // Easy runs: only tier-1 runs (a Tier choice) or fixed dungeons 2+ tiers below the hero; a
        // fixed one near his tier was lost at once every time (Beast Den T6 for a T7 hero, live).
        var heroTierNow = questHeroTier();
        var list = dungeonPois(api).filter(function (p) {
            if (dungeonRest[p.uuid] > now || (!easy && dungeonHard[p.uuid] > now)) return false;
            // The story only asks to enter one: any dungeon will do.
            return !easy || story || dungeonTierChoice(p) || p.tier <= heroTierNow - 2;
        });
        // A run left between floors goes on at the tier it started at (assumed the hero's).
        var heroTier = questHeroTier();
        var low = function (p) {
            var info = dungeonInfo[p.uuid];
            if (info && !info.loading && info.cont && !info.available) return Math.max(p.tier, heroTier);
            return dungeonTierChoice(p) ? 1 : p.tier;
        };
        list.sort(function (a, b) {
            var da = me ? tileDistance(me, a) : 0, db = me ? tileDistance(me, b) : 0;
            return easy ? (low(a) - low(b)) || (da - db) : (b.tier - a.tier) || (da - db);
        });
        for (var i = 0; i < list.length; i++) {
            var info = dungeonInfoFor(list[i].uuid, now);
            if (!info) return null; // wait for the answer before passing over a better dungeon
            var usable = info.available || (info.cont && !(info.contCost > 0 && info.tokens != null && info.tokens < info.contCost));
            if (usable && (!info.mode || info.mode === 'gauntlet') && info.tokens !== 0) return list[i];
        }
        return null;
    }

    function finishDungeon(message, rest) {
        var run = dungeonRun;
        dungeonRun = null;
        window.gigaDungeonActive = false;
        if (run) {
            if (rest) dungeonRest[run.uuid] = Date.now() + DUNGEON_REST_MS;
            delete dungeonInfo[run.uuid];
            if (run.story) { dungeonStoryWanted = 0; questData.needRefresh = true; }
            if (run.easy) { dungeonTasks = null; questData.needRefresh = true; }
            var screen = window.gigaDungeon;
            if (screen && typeof screen.closeDungeon === 'function') {
                try { screen.closeDungeon(); } catch (e) { /* ignore */ }
            }
        }
        if (message) notify(message);
    }

    function startDungeonRun(api, p, story, now, easy) {
        dungeonRun = { uuid: p.uuid, name: p.name, story: !!story, easy: !!easy, phase: 'open', at: now, opened: false, sawScene: false, dest: null };
        window.gigaDungeonActive = true;
        xpState = null;
        var to = (typeof api.nearestWalkable === 'function' && api.nearestWalkable({ x: p.x, y: p.y }, 6)) || { x: p.x, y: p.y };
        if (questTeleports()) {
            api.teleportTo(to);
        } else {
            dungeonRun.phase = 'travel';
            dungeonRun.dest = to;
            dungeonRun.walkAt = now;
            if (api.walkTo(to) === false) { finishDungeon('No path to ' + p.name, true); return; }
        }
        notify('Dungeon: ' + p.name + (easy ? ' (easiest, for quests)' : ''));
    }

    function advanceDungeon(api, now) {
        var run = dungeonRun;
        if (run.phase === 'run') {
            // Without Auto Battle (and no other loop playing turns) the run plays its own fights.
            if (window.inBattle && !window.activateAutoBattle && !window.autoQuest && !window.autoFisher) doBattleTurn();
            var fight = window.gigaBattle && window.gigaBattle.battle;
            if (fight && fight.uuid && run.lastBattle !== fight.uuid) { run.lastBattle = fight.uuid; run.battles = (run.battles || 0) + 1; }
            if (window.gigaGauntletScene || window.inBattle) {
                run.sawScene = true;
                if (now - run.at > DUNGEON_RUN_MS) finishDungeon(run.name + ': the run took too long; stopped watching it', true);
                // The scene with no fight for a while is stuck (seen live: an empty black screen after
                // a lost fight): leave it the way the game itself does.
                var fighting = window.inBattle || !!(window.gigaBattle && window.gigaBattle.battle);
                if (fighting) run.quietAt = 0;
                else if (!run.quietAt) run.quietAt = now;
                else if (now - run.quietAt > DUNGEON_QUIET_MS && window.gigaGauntletScene && typeof window.gigaGauntletScene.unload === 'function') {
                    run.quietAt = 0;
                    try { window.gigaGauntletScene.unload(); } catch (e) { /* ignore */ }
                }
                return;
            }
            // A fight already seen means it started (a quick loss can end it between two ticks).
            if (!run.sawScene && !run.battles) {
                if (now - run.at > DUNGEON_STEP_MS) finishDungeon(run.name + ' did not start; trying later', true);
                return;
            }
            if (!api) return; // the map is still coming back
            var results = run.results || [];
            if (results.length && results[results.length - 1]) {
                // Every fight won and the run stopped: a floor break ("Continue Floor N"). Not too
                // hard; the same dungeon goes on at the next tick (its answer is asked afresh).
                var won = results.filter(Boolean).length;
                finishDungeon(run.name + ': ' + won + ' fights won; next floor', false);
                return;
            }
            // Over in its first fight (lost or fled): too hard at this tier, try a lower one.
            if (results.length ? results.length <= 1 : (run.battles || 0) <= 1) {
                finishDungeon(run.name + ' is too hard for now (lost the first fight); trying an easier one', false);
                if (run.easy) dungeonRest[run.uuid] = Date.now() + DUNGEON_REST_MS;
                else dungeonHard[run.uuid] = Date.now() + DUNGEON_HARD_MS;
                return;
            }
            finishDungeon(run.name + ': dungeon run over after ' + (results.length || run.battles) + ' fights', false);
            return;
        }
        // Someone else started it (Auto Continue presses the screen's "Continue Floor N"): follow it.
        if (run.opened && window.gigaGauntletScene) { run.phase = 'run'; run.at = now; run.sawScene = true; return; }
        var limit = run.phase === 'travel' ? DUNGEON_WALK_MS : DUNGEON_STEP_MS;
        if (now - run.at > limit) { finishDungeon(run.name + ' did not open; trying later', true); return; }
        if (!api || window.inBattle) return;
        if (run.phase === 'travel') {
            var me = api.origin();
            if (me && tileDistance(me, run.dest) <= 3) { run.phase = 'open'; run.at = now; return; }
            if (now - run.walkAt > 10000 && !(typeof api.moving === 'function' && api.moving())) {
                run.walkAt = now;
                if (api.walkTo(run.dest) === false) finishDungeon('No path to ' + run.name, true);
            }
            return;
        }
        if (!run.opened) {
            if (now - run.at < 1500) return; // let the teleport settle
            run.opened = true;
            run.at = now;
            if (typeof api.enterPoi !== 'function' || api.enterPoi(run.uuid) === false) finishDungeon(run.name + ' cannot be opened', true);
            return;
        }
        var screen = window.gigaDungeon;
        if (!screen || screen.scope !== run.uuid || screen.loading || !screen.modes_available || !screen.modes_available.length) return;
        if (!screen.gauntletAvailable && !screen.continueAvailable) { finishDungeon(run.name + ' is not available right now', true); return; }
        // Dungeons without a fixed tier offer a Tier choice (the screen's own rule): tier 1 for an
        // easy run, the hero's tier otherwise (the screen keeps the last choice between runs).
        var heroTier = screen.user && Number(screen.user.tier) || questHeroTier();
        if (!screen.continueAvailable && heroTier > 3 && !screen.partyEnabled && !screen.dungeon_info && screen.mode && screen.mode.tier_enabled &&
            typeof screen.tierChanged === 'function') {
            var wantTier = run.easy ? 1 : heroTier;
            if (Number(screen.tierValue) !== wantTier) screen.tierChanged(wantTier);
        }
        run.phase = 'run';
        run.at = now;
        screen.startGauntlet();
    }

    function performDungeon(now) {
        var api = window.gigaSceneApi;
        if (dungeonRun) { advanceDungeon(api, now); return; }
        var story = dungeonStoryWanted > 0 && now - dungeonStoryWanted < DUNGEON_STORY_WAIT_MS;
        if (!window.autoDungeon && !story) return;
        var tasks = window.autoDungeon ? dungeonTasksOpen(now) : 0;
        if (tasks === null) return; // the quest tracker answers first
        if (!api || window.inBattle || window.gigaRefillActive || window.gigaTourActive || window.gigaTownApi || window.autoFisher) return;
        // Auto Quests owns the map while it works; the story dungeon is its own request.
        if (!story && window.autoQuest && !questIsIdle(now)) return;
        if (!story && manualMoveHeld(now)) return; // the player just moved the hero somewhere
        if (belowMinimum(liveHero(), window.autoBattleMinHpPercent, window.autoBattleMinManaPercent)) return;
        var easy = story || tasks > 0;
        var p = pickDungeon(api, now, easy, story);
        if (p) startDungeonRun(api, p, story, now, easy);
    }

    function dungeonTick() {
        dungeonTimer = null;
        try { performDungeon(Date.now()); } catch (e) { console.warn('[GigaQuickHacks] dungeon error:', e); }
        if (window.autoDungeon || dungeonRun || dungeonStoryWanted) dungeonTimer = setTimeout(dungeonTick, DUNGEON_TICK_MS);
    }

    function syncDungeon() {
        if ((window.autoDungeon || dungeonRun || dungeonStoryWanted) && !dungeonTimer) dungeonTick();
    }

    // Auto Quests: the story step "Enter a dungeon (N)" runs a battle dungeon (the nearest one).
    function performStoryDungeon(objective, now) {
        if (dungeonRun) return;
        if (!dungeonStoryWanted) {
            dungeonStoryWanted = now;
            syncDungeon();
        } else if (now - dungeonStoryWanted > DUNGEON_STORY_WAIT_MS) {
            dungeonStoryWanted = 0;
            questSkipTried.add(objective.key);
            notify('No battle dungeon available for the story right now; trying again later');
        }
    }

    /* ---- Auto Battle ---------------------------------------------------- */
    // Leave the battle the way the Flee button does; Exit if the battle component is gone.
    var BATTLE_STALL_MS = 10000;
    var lastBattleProgress = 0;
    var battleStallSince = 0;

    function leaveBattle() {
        var battle = window.gigaBattle;
        if (battle && typeof battle.queueFlee === 'function') {
            try { battle.queueFlee(); return; } catch (e) { console.warn('[GigaQuickHacks] flee failed:', e); }
        }
        if (battle && typeof battle.closeBattle === 'function') {
            try { battle.closeBattle(); return; } catch (e) { console.warn('[GigaQuickHacks] exit failed:', e); }
        }
        window.forceExitBattle = true;
    }

    // A mob that refuses ENGAGE_MAX_FAILS fights in a row, or cannot be reached, is skipped
    // for a while.
    var ENGAGE_MAX_FAILS = 3;
    var battleWalker = makeWalker();
    var skippedMobList = makeSkipList(120000);
    var engageFails = {};
    var walkTarget = null; // mob Auto Battle is walking to (kept while it stays in the bar)
    var questDoneNotified = false;
    // Nothing to fight and no region to patrol: ask the map for its surroundings this often.
    var BATTLE_IDLE_SCAN_MS = 5000;
    var battleIdleScanAt = 0;

    function isMobSkipped(id) {
        return skippedMobList.has(id);
    }

    function skipMob(id) {
        skippedMobList.add(id);
        delete engageFails[id];
        if (walkTarget === id) walkTarget = null;
    }

    // Quest Kills Only: which mob ids may be picked, or null when the filter is off.
    function questFilter(api) {
        if (!window.autoBattleQuestOnly || !api || typeof api.questNeeds !== 'function') return null;
        return function (id) { return !!api.questNeeds(id); };
    }

    function noteQuestMobs(found) {
        if (!window.autoBattleQuestOnly) { questDoneNotified = false; return; }
        if (found) { questDoneNotified = false; return; }
        if (questDoneNotified) return;
        questDoneNotified = true;
        if (window.onlyBosses == 1) notify('No quest bosses nearby. Check Filters > Bosses.');
        else notify('No quest mobs nearby');
    }

    /* ---- Auto Battle: Target Mobs and region hunts ----------------------- */
    // With Target Mobs picked (or Quest Kills Only on) and none of them near, Auto Battle hunts:
    // the Auto Quests kill search goes to the regions the Codex lists for them and patrols there.
    // Auto Battle yields to Auto Quests, so the two never share that search at the same time.
    var battleHunt = null; // { key, fought }
    var huntNotice = '';

    function battleTargets() {
        var list = Array.isArray(window.autoBattleTargets) ? window.autoBattleTargets : [];
        return list.filter(function (t) { return t && t.typeId; });
    }

    function setBattleTarget(typeId, name, on) {
        var list = battleTargets().filter(function (t) { return t.typeId !== typeId; });
        if (on) list.push({ typeId: typeId, name: name || typeId });
        window.autoBattleTargets = list;
        endBattleHunt();
    }

    function huntNotify(message) {
        if (huntNotice === message) return;
        huntNotice = message;
        notify(message);
    }

    // Monster types Auto Battle wants ({typeId: name}), null when it fights anything, undefined
    // while Quest Kills Only's quest data first loads (same data Auto Quests reads).
    function battleWantedTypes(now) {
        var targets = battleTargets();
        var out = {};
        if (targets.length) {
            for (var i = 0; i < targets.length; i++) out[targets[i].typeId] = targets[i].name || targets[i].typeId;
            return out;
        }
        if (!window.autoBattleQuestOnly && window.autoGuildQuests && guildHunt && now < guildHunt.until) {
            for (var g in guildHunt.types) if (Object.prototype.hasOwnProperty.call(guildHunt.types, g)) out[g] = guildHunt.types[g];
            return out;
        }
        if (!window.autoBattleQuestOnly) return null;
        var bridge = window.gigaQuestBridge;
        if (!bridge || !bridge.endpoints) return null; // no quest data: wait for quest mobs nearby
        if (!questData.hasLoaded || questData.needRefresh || now - questData.refreshedAt >= QUEST_REFRESH_MS) {
            if (!questData.loading) refreshQuestData();
            if (!questData.hasLoaded) return undefined;
        }
        var store = bridge.storyStore || {};
        var types = questNeededTypes({ metaHints: store.metaHints, mapData: questData.mapData,
            trackedQuests: parseTrackedQuests(questData.trackerSync, bridge.gameContext && bridge.gameContext.tracked_quest) });
        for (var k in types) if (Object.prototype.hasOwnProperty.call(types, k)) out[k] = k;
        return out;
    }

    // The nearest live map mob of a wanted type (the hidden right bar's filters do not apply).
    function pickTargetMobId(api, wanted) {
        var mobs = typeof api.mobs === 'function' ? api.mobs() || [] : [];
        var me = api.origin();
        var maxDist = typeof window.autoBattleMaxDistance === 'number' ? window.autoBattleMaxDistance : 0;
        var best = null, bestD = Infinity;
        for (var i = 0; i < mobs.length; i++) {
            var m = mobs[i];
            if (!m || !m.id || !wanted[m.type_id] || isMobSkipped(m.id) || typeof m.x !== 'number') continue;
            var d = me ? tileDistance(me, m) : 0;
            if (maxDist > 0 && d > maxDist) continue;
            if (d < bestD) { best = m; bestD = d; }
        }
        return best ? best.id : null;
    }

    function endBattleHunt() {
        if (!battleHunt) return;
        battleHunt = null;
        huntNotice = '';
        if (questPendingEngage) questPendingEngage.cancelled = true;
        questPendingEngage = null;
        questSearch = null;
    }

    // The hunt's own engage is in flight or under way: leave the map to it.
    function battleHuntBusy() {
        return !!battleHunt && (!!questPendingEngage || !!(questSearch && (questSearch.phase === 'approach' || questSearch.phase === 'wait')));
    }

    function performBattleHunt(api, wanted, now) {
        if (wanted === undefined) return;
        var typeIds = Object.keys(wanted).sort();
        if (!typeIds.length) {
            endBattleHunt();
            huntNotify('No quest kills left');
            return;
        }
        var key = 'hunt:' + typeIds.join(',');
        if (battleHunt && battleHunt.key !== key) endBattleHunt();
        if (!battleHunt) battleHunt = { key: key, fought: false };
        var hunt = battleHunt;
        if (hunt.fought) {
            // Back from a fight: the patrol (or the trip) goes on from where it was.
            hunt.fought = false;
            if (questPendingEngage) questPendingEngage.cancelled = true;
            questPendingEngage = null;
            if (questSearch) resumeQuestSearch(questSearch, now, true);
            return;
        }
        if (questPendingEngage) {
            if (now - questPendingEngage.at <= QUEST_ENGAGE_TIMEOUT_MS) return;
            questPendingEngage.cancelled = true;
            if (questSearch && questPendingEngage.id) {
                questSearch.fails[questPendingEngage.id] = (questSearch.fails[questPendingEngage.id] || 0) + 1;
                resumeQuestSearch(questSearch, now);
            }
            questPendingEngage = null;
        }
        var names = typeIds.map(function (t) { return wanted[t]; }).join(', ');
        if (questSkipTried.has(key)) {
            huntNotify('No ' + names + ' found in its regions; searching again in a minute');
            return;
        }
        var locations = [];
        var loading = false;
        for (var i = 0; i < typeIds.length; i++) {
            var found = questCodexLocations(typeIds[i], now);
            if (found === null) loading = true;
            else locations = locations.concat(found);
        }
        if (loading) return;
        huntNotify('Hunting ' + names);
        var strict = battleTargets().length > 0;
        if (!strict) {
            questNeeded = {};
            for (var q = 0; q < typeIds.length; q++) questNeeded[typeIds[q]] = true;
        }
        performQuestKill(api, { kind: 'kill', source: 'hunt', key: key, typeId: null, typeIds: typeIds, strict: strict,
            codexLocations: locations, locations: [], label: names }, now);
    }

    /* ---- Auto Battle: XP Region ----------------------------------------- */
    // Keep Auto Battle inside one region (or the best one for the hero's tier): travel there,
    // patrol it lane by lane with rescans, and fight only mobs inside it (Filters still apply).
    var XP_REGION_RETRY_MS = 300000;
    var XP_REGION_ARRIVE_MS = 6000;
    var XP_REGION_TELEPORT_TRIES = 3;
    var xpState = null;   // { uuid, phase: 'travel'|'patrol', travel, tpAt, patrol, index, scanAt }
    var xpSkipped = {};   // region uuid -> time it may be tried again
    var xpSkipReason = {}; // region uuid -> 'reach' when skipped for being out of reach
    var xpAutoPick = null; // { tier, uuid }
    var xpStuckUntil = 0;  // map not moving the hero at all: XP Region pauses until then
    var xpHardTier = null; // { tier, until }: Best for my tier farms below this tier until then
    var XP_REGION_HARD_MS = 30 * 60000;
    var XP_REGION_HARD_IDLE_MS = 60000;
    var XP_REGION_HARD_MIN_MOBS = 3;
    // Regions found without monsters are remembered on the device (a reload forgot them and Best
    // for my tier went back to an empty Myrkheim Descent every time): 30 minutes after the first
    // empty patrol, a day after a second one within 3 days.
    var XP_EMPTY_KEY = 'gigaXpEmpty';
    var xpEmptyForgetFor = null;
    var XP_EMPTY_DAY_MS = 24 * 3600000;
    var XP_EMPTY_WINDOW_MS = 3 * 24 * 3600000;

    function xpEmptySkipped(uuid, now) {
        var e = (readStored(XP_EMPTY_KEY) || {})[uuid];
        return !!(e && Number(e.until) > now);
    }

    // Returns true when this was the second empty patrol (skipped for a day). A region the hero
    // fought in within the window is a farming region that was simply cleared (monsters come back
    // within half an hour): it never gets the day.
    function noteXpEmpty(uuid, now) {
        var all = readStored(XP_EMPTY_KEY) || {};
        var e = all[uuid];
        var n = e && now - (Number(e.at) || 0) < XP_EMPTY_WINDOW_MS ? (Number(e.n) || 0) + 1 : 1;
        var day = n >= 2 && !xpFoughtLately(uuid, now);
        var until = now + (day ? XP_EMPTY_DAY_MS : XP_REGION_HARD_MS);
        all[uuid] = { n: n, at: now, until: until };
        writeStored(XP_EMPTY_KEY, all);
        xpSkipped[uuid] = until;
        xpSkipReason[uuid] = 'empty';
        return day;
    }

    var XP_FOUGHT_KEY = 'gigaXpFought';

    function noteXpFought(uuid, now) {
        if (!uuid) return;
        var all = readStored(XP_FOUGHT_KEY) || {};
        var at = Number(all[uuid]) || 0;
        if (at > 0 && now - at < 60000) return;
        all[uuid] = now;
        writeStored(XP_FOUGHT_KEY, all);
    }

    function xpFoughtLately(uuid, now) {
        var at = Number((readStored(XP_FOUGHT_KEY) || {})[uuid]) || 0;
        return at > 0 && now - at < XP_EMPTY_WINDOW_MS;
    }

    function forgetXpEmpty(uuid) {
        var all = readStored(XP_EMPTY_KEY);
        if (!all || !all[uuid]) return;
        delete all[uuid];
        writeStored(XP_EMPTY_KEY, all);
    }

    // Regions the hero cannot get into are remembered on the device too: the server refuses some
    // (seen live: Forgotten Isle, tier 8; teleports there were undone and no walk led there), and
    // a reload sent Best for my tier / One tier up straight back each time. An hour after the
    // first failure, 3 days after a second one within 3 days; forgotten once the hero gets in.
    var XP_UNREACH_KEY = 'gigaXpUnreachable';
    var XP_UNREACH_FIRST_MS = 60 * 60000;
    var XP_UNREACH_LONG_MS = 3 * 24 * 3600000;

    function xpUnreachableSkipped(uuid, now) {
        var e = (readStored(XP_UNREACH_KEY) || {})[uuid];
        return !!(e && Number(e.until) > now);
    }

    // Returns how long the region is skipped (ms).
    function noteXpUnreachable(uuid, now) {
        var all = readStored(XP_UNREACH_KEY) || {};
        var e = all[uuid];
        var n = e && now - (Number(e.at) || 0) < XP_UNREACH_LONG_MS ? (Number(e.n) || 0) + 1 : 1;
        var ms = n >= 2 ? XP_UNREACH_LONG_MS : XP_UNREACH_FIRST_MS;
        all[uuid] = { n: n, at: now, until: now + ms };
        writeStored(XP_UNREACH_KEY, all);
        xpSkipped[uuid] = now + ms;
        return ms;
    }

    function forgetXpUnreachable(uuid) {
        var all = readStored(XP_UNREACH_KEY);
        if (!all || !all[uuid]) return;
        delete all[uuid];
        writeStored(XP_UNREACH_KEY, all);
    }

    // Regions the hero was inside lately are reachable by definition: a failed trip back (seen
    // live: Teleport To Mobs left him just outside Northern Reaches, each teleport back was followed
    // by the next fight near the same spot, and walking stalled there) only skips them for
    // XP_REGION_RETRY_MS. Remembered on the device for XP_REACHED_MS.
    var XP_REACHED_KEY = 'gigaXpReached';
    var XP_REACHED_MS = 6 * 3600000;

    function noteXpReached(uuid, now) {
        var all = readStored(XP_REACHED_KEY) || {};
        var at = Number(all[uuid]) || 0;
        if (at > 0 && now - at < 60000) return;
        all[uuid] = now;
        writeStored(XP_REACHED_KEY, all);
    }

    function xpReachedLately(uuid, now) {
        var at = Number((readStored(XP_REACHED_KEY) || {})[uuid]) || 0;
        return at > 0 && now - at < XP_REACHED_MS;
    }

    function xpRegionOut(uuid, now) {
        return xpSkipped[uuid] > now || xpEmptySkipped(uuid, now) || xpUnreachableSkipped(uuid, now);
    }

    function xpRegions(api) {
        return api && typeof api.regions === 'function' ? (api.regions() || []).filter(function (r) { return r && r.uuid; }) : [];
    }

    function xpRegionName(api, uuid) {
        var all = xpRegions(api);
        for (var i = 0; i < all.length; i++) if (all[i].uuid === uuid) return all[i].name || uuid;
        return uuid;
    }

    function inRegionBounds(api, uuid, pos) {
        if (!pos || typeof pos.x !== 'number' || typeof pos.y !== 'number' || typeof api.regionBounds !== 'function') return false;
        var bounds = api.regionBounds(uuid) || [];
        for (var i = 0; i < bounds.length; i++) {
            var b = bounds[i];
            if (b && pos.x >= b.left && pos.x <= b.right && pos.y >= b.top && pos.y <= b.bottom) return true;
        }
        return false;
    }

    // Best for my tier: the nearest region of the hero's tier (the highest one below it when none).
    // One tier up: the same one tier higher (harder monsters: Edge Fights finds its 35-85% fights
    // there; at the top tier, the highest region there is).
    // After a tier-up the hero may still lose to his own tier: a tier he keeps fleeing in is left
    // for XP_REGION_HARD_MS (xpHardTier) and the tier below is farmed instead.
    function xpAutoChoice(choice) { return choice === 'auto' || choice === 'up'; }

    function chooseXpRegion(api, now) {
        xpWaveReset(now);
        var tier = questHeroTier() + (window.xpRegion === 'up' ? 1 : 0);
        var cap = xpHardTier && now < xpHardTier.until && xpHardTier.tier <= tier ? xpHardTier.tier - 1 : tier;
        if (xpHardTier && now >= xpHardTier.until) { xpHardTier = null; xpAutoPick = null; }
        if (xpAutoPick && xpAutoPick.tier === tier && xpAutoPick.cap === cap && !xpRegionOut(xpAutoPick.uuid, now)) return xpAutoPick.uuid;
        var me = api.origin();
        var best = null, bestTier = -1, bestD = Infinity;
        var all = xpRegions(api);
        // At most one tier below the cap: lower regions' monsters are far under the hero's level
        // (seen live: tier 5 Suddun Dunes for a level-171 tier-7 hero, nothing in his level filter).
        // Only when the map has no region that high does the old "highest below" fallback apply.
        var floor = cap - 1;
        var anyAtFloor = false;
        for (var f = 0; f < all.length; f++) if (typeof all[f].tier === 'number' && all[f].tier >= floor && all[f].tier <= cap) anyAtFloor = true;
        if (!anyAtFloor) floor = -Infinity;
        for (var i = 0; i < all.length; i++) {
            var r = all[i];
            var rt = typeof r.tier === 'number' ? r.tier : 0;
            if (rt > cap || rt < floor || xpRegionOut(r.uuid, now)) continue;
            var c = typeof api.regionCenter === 'function' ? api.regionCenter(r.uuid) : null;
            if (!c) continue;
            var d = me ? tileDistance(me, c) : 0;
            if (rt > bestTier || (rt === bestTier && d < bestD)) { best = r.uuid; bestTier = rt; bestD = d; }
        }
        // Guild Quests: a region of the same tier (or one below) where quest monsters live wins.
        if (window.autoGuildQuests && best) {
            var questBest = null, questScore = -1, questD = Infinity;
            for (var q = 0; q < all.length; q++) {
                var qr = all[q], qt = typeof qr.tier === 'number' ? qr.tier : 0;
                var score = guildQuestRegions[qr.uuid] || 0;
                if (!score || qt > cap || qt < bestTier - 1 || xpRegionOut(qr.uuid, now)) continue;
                var qc = typeof api.regionCenter === 'function' ? api.regionCenter(qr.uuid) : null;
                if (!qc) continue;
                var qd = me ? tileDistance(me, qc) : 0;
                if (score > questScore || (score === questScore && qd < questD)) { questBest = qr.uuid; questScore = score; questD = qd; }
            }
            if (questBest) best = questBest;
        }
        if (!best && floor > -Infinity && xpDeepen(api, all, floor, cap, now)) return chooseXpRegion(api, now);
        if (!best && floor > -Infinity) return xpWaitRegion(api, all, floor, cap, now);
        if (xpWaiting) xpWaiting = null;
        xpAutoPick = best ? { tier: tier, cap: cap, uuid: best } : null;
        return best;
    }

    // Deeper waves: when every region the hero may farm is cleared down to the level filter
    // (Show Below Level), the next wave also fights monsters XP_DEPTH_STEP levels further below,
    // up to XP_DEPTH_MAX steps; within a wave the shallowest monsters go first (levelMatchedMobs).
    // Killing the low ones also frees their spawn slots. A new wave starts at the normal filter
    // when the first region's skip ends (its monsters have had time to come back).
    var XP_DEPTH_STEP = 20;
    var XP_DEPTH_MAX = 3;
    var xpDepth = 0;
    var xpWaveUntil = 0;

    window.gigaMinBelowNow = function () {
        var b = Number(window.minBelow) || 0;
        return b > 0 ? b + XP_DEPTH_STEP * xpDepth : b;
    };

    function refreshMobBarNow() {
        var scene = window.gigaScene;
        try { if (scene && typeof scene.refreshMobBar === 'function') scene.refreshMobBar(); } catch (e) { /* ignore */ }
    }

    function setXpDepth(depth) {
        if (depth === xpDepth) return;
        xpDepth = depth;
        xpAutoPick = null;
        refreshMobBarNow();
    }

    function xpWaveReset(now) {
        if (xpDepth > 0 && now >= xpWaveUntil) {
            setXpDepth(0);
            notify('XP Region: new wave: back to monsters down to ' + (Number(window.minBelow) || 0) + ' levels below');
        }
    }

    function xpDeepen(api, all, floor, cap, now) {
        if (!window.xpDeeperWaves || !(Number(window.minBelow) > 0) || xpDepth >= XP_DEPTH_MAX) return false;
        // Only regions skipped because every monster there was filtered out can gain monsters.
        var freed = [], firstBack = Infinity;
        for (var i = 0; i < all.length; i++) {
            var rt = typeof all[i].tier === 'number' ? all[i].tier : 0;
            if (rt > cap || rt < floor) continue;
            var u = all[i].uuid;
            if (xpSkipReason[u] === 'filtered' && xpSkipped[u] > now) freed.push(u);
            var until = Math.max(Number(xpSkipped[u]) || 0, Number(((readStored(XP_EMPTY_KEY) || {})[u] || {}).until) || 0);
            if (until > now && until <= now + XP_REGION_HARD_MS && xpSkipReason[u] !== 'reach') firstBack = Math.min(firstBack, until);
        }
        if (!freed.length) return false;
        if (xpDepth === 0) xpWaveUntil = firstBack < Infinity ? firstBack : now + XP_REGION_HARD_MS;
        for (var f = 0; f < freed.length; f++) { delete xpSkipped[freed[f]]; delete xpSkipReason[freed[f]]; }
        var was = Number(window.minBelow) + XP_DEPTH_STEP * xpDepth;
        setXpDepth(xpDepth + 1);
        notify('XP Region: tier ' + (cap > floor ? floor + '-' + cap : cap) + ' cleared down to ' + was + ' levels below; next wave: down to ' + window.gigaMinBelowNow());
        return true;
    }

    // Every region the hero may farm is skipped as cleared (or all filtered out): instead of going
    // further down, wait in the one whose skip ends first; it refills soonest (regions refill on
    // a ~30-minute cycle). Regions skipped for being out of reach are not waited in.
    var xpWaiting = null; // { uuid, until }
    function xpWaitRegion(api, all, floor, cap, now) {
        var emptyAll = readStored(XP_EMPTY_KEY) || {};
        var pick = null, pickUntil = Infinity, pickTier = -1;
        for (var i = 0; i < all.length; i++) {
            var r = all[i];
            var rt = typeof r.tier === 'number' ? r.tier : 0;
            if (rt > cap || rt < floor || xpUnreachableSkipped(r.uuid, now) || xpSkipReason[r.uuid] === 'reach') continue;
            if (typeof api.regionCenter === 'function' && !api.regionCenter(r.uuid)) continue;
            var e = emptyAll[r.uuid];
            var until = Math.max(Number(xpSkipped[r.uuid]) || 0, e ? Number(e.until) || 0 : 0);
            if (until > now + XP_REGION_HARD_MS) continue; // a day-long skip: a region that never spawns
            if (until < pickUntil || (until === pickUntil && rt > pickTier)) { pick = r.uuid; pickUntil = until; pickTier = rt; }
        }
        xpAutoPick = null;
        if (!pick) { xpWaiting = null; return null; }
        if (!xpWaiting || xpWaiting.uuid !== pick) {
            xpWaiting = { uuid: pick, until: pickUntil };
            notify('XP Region: every region of tier ' + (cap > floor ? floor + '-' + cap : cap) + ' is cleared; waiting in ' + xpRegionName(api, pick) + ' for its monsters to come back');
        }
        return pick;
    }

    function xpRegionMobCount(api, uuid) {
        var mobs = typeof api.mobs === 'function' ? api.mobs() || [] : [];
        var n = 0;
        for (var m = 0; m < mobs.length; m++) if (mobs[m] && inRegionBounds(api, uuid, mobs[m])) n++;
        return n;
    }

    // Auto Exit flees from enemies that hurt more than they get hurt and ignores them for an hour
    // (and Skip Losing Monsters never fights some kinds at all):
    // when most mobs in the region are on that list and nothing else is left, the tier is too hard.
    function xpRegionTooHard(api, uuid, now) {
        var ignored = {};
        var list = Array.isArray(window.battleToIgnore) ? window.battleToIgnore : [];
        for (var i = 0; i < list.length; i++) {
            var e = list[i];
            if (e && e.uuid && now - (Number(e.timestamp) || 0) < 3600000) ignored[e.uuid] = true;
        }
        var mobs = typeof api.mobs === 'function' ? api.mobs() || [] : [];
        var losing = losingNameSet() || {};
        var inside = 0, fled = 0;
        for (var m = 0; m < mobs.length; m++) {
            if (!mobs[m] || !inRegionBounds(api, uuid, mobs[m])) continue;
            inside++;
            if (ignored[mobs[m].id] || losing[mobs[m].name]) fled++;
        }
        return inside >= XP_REGION_HARD_MIN_MOBS && fled * 2 >= inside;
    }

    // A move the player made (Teleport tab, a tap on the map) holds XP Region this long: Auto Battle
    // fights where the hero went instead of travelling straight back (seen live: a Teleport tab
    // jump undone within seconds).
    var MANUAL_MOVE_HOLD_MS = 10 * 60000;

    function noteManualMove() { window.gigaManualMoveAt = Date.now(); }

    // After a defeat the game moves the hero to the town he visited last. That is not the player's
    // move: it ends any manual-move hold, and Auto Battle goes back to where he fell (XP Region,
    // when on, takes him to its region instead). Seen live: the hero stood in Origin Town.
    var DEFEAT_RETURN_MS = 30 * 60000;
    var DEFEAT_SETTLE_MS = 4000;  // the map comes back with the server's position (the town) first
    var DEFEAT_TRIES = 4;
    var defeatReturn = null; // { spot, at, tries, tpAt }
    window.gigaNoteDefeat = function (spot) {
        window.gigaManualMoveAt = 0;
        xpState = null;
        defeatReturn = spot && typeof spot.x === 'number' ? { spot: { x: spot.x, y: spot.y }, at: Date.now(), tries: 0, tpAt: 0 } : null;
    };

    // Seen live: a teleport right after the defeat was undone when the map came back from the
    // battle, so it waits a moment, checks that the hero got there, and tries again.
    function performDefeatReturn(api, now) {
        var back = defeatReturn;
        if (!back) return false;
        if (now - back.at > DEFEAT_RETURN_MS || (window.xpRegion && window.xpRegion !== 'off') || back.tries >= DEFEAT_TRIES) {
            defeatReturn = null;
            return false;
        }
        var me = api.origin();
        if (back.tpAt && me && tileDistance(me, back.spot) <= 8) {
            defeatReturn = null;
            notify('Back to where you fought before the defeat');
            return false;
        }
        if (now - back.at < DEFEAT_SETTLE_MS || (back.tpAt && now - back.tpAt < 3000)) return true;
        back.tries++;
        back.tpAt = now;
        var to = (typeof api.nearestWalkable === 'function' && api.nearestWalkable(back.spot, 6)) || back.spot;
        if (questTeleports() || window.teleportToMobs) api.teleportTo(to);
        else api.walkTo(to);
        return true;
    }

    function manualMoveHeld(now) {
        return window.gigaManualMoveAt > 0 && now - window.gigaManualMoveAt < MANUAL_MOVE_HOLD_MS;
    }

    function activeXpRegion(api, now) {
        var choice = window.xpRegion;
        if (!choice || choice === 'off') return null;
        if (manualMoveHeld(now)) return null;
        if (xpAutoChoice(choice)) return chooseXpRegion(api, now);
        return xpSkipped[choice] > now || xpUnreachableSkipped(choice, now) ? null : choice;
    }

    function regionAccept(api, uuid) {
        return function (id) { return inRegionBounds(api, uuid, api.mob(id)); };
    }

    // `proof`: the region itself refuses the hero (no land at its centre, or he can move but gets no
    // nearer). Only then, and only if he was not inside it lately, is it remembered as unreachable;
    // otherwise it is skipped for XP_REGION_RETRY_MS (a walk that stalled, a fight in the way).
    function skipXpRegion(api, uuid, now, proof) {
        xpState = null;
        xpAutoPick = null; // Best for my tier / One tier up: the next nearest region at once
        var also = xpAutoChoice(window.xpRegion) ? ', trying another region' : '';
        if (!proof || xpReachedLately(uuid, now)) {
            xpSkipped[uuid] = now + XP_REGION_RETRY_MS;
            xpSkipReason[uuid] = 'reach';
            notify('XP Region: cannot reach ' + xpRegionName(api, uuid) + ' right now; trying again in 5 minutes' + also);
            return;
        }
        var ms = noteXpUnreachable(uuid, now);
        notify('XP Region: cannot reach ' + xpRegionName(api, uuid) + '; skipping it for ' + (ms >= XP_UNREACH_LONG_MS ? '3 days' : 'an hour') + also);
    }

    // Teleports undone and no walk moved the hero: either the game's map is stuck (an open card)
    // or only this region refuses him. A short step decides: if he can move at all, the region
    // is unreachable; if not, the map is stuck. Returns true while the step is under way.
    var XP_PROBE_MS = 4000;

    function xpProbeStep(api, xp, uuid, now) {
        var me = api.origin();
        if (!xp.probe) {
            var started = false;
            var steps = [[3, 0], [-3, 0], [0, 3], [0, -3]];
            for (var i = 0; i < steps.length && !started; i++) {
                var to = { x: me.x + steps[i][0], y: me.y + steps[i][1] };
                var land = typeof api.nearestWalkable === 'function' ? api.nearestWalkable(to, 3) : null;
                started = api.walkTo(land && typeof land.x === 'number' ? land : to) !== false;
            }
            xp.probe = { at: now, from: { x: me.x, y: me.y }, started: started };
            if (started) return true;
        }
        if (xp.probe.started && me && tileDistance(me, xp.probe.from) >= 1) {
            xp.probe = null;
            skipXpRegion(api, uuid, now, true);
            return false;
        }
        if (xp.probe.started && now - xp.probe.at < XP_PROBE_MS) return true;
        xp.probe = null;
        xpStuckUntil = now + XP_REGION_RETRY_MS;
        xpState = null;
        notify('Movement seems stuck: the game does not move the hero. Reopen the game if it lasts');
        return false;
    }

    function performXpRegion(api, uuid, now) {
        // Inside a town (a refill trip closing, the player shopping) the map cannot be moved.
        if (window.gigaTownApi) return;
        if (now < xpStuckUntil) return;
        if (!xpState || xpState.uuid !== uuid) xpState = { uuid: uuid, phase: 'travel', travel: null, tpAt: 0, patrol: null, index: 0, scanAt: 0 };
        var xp = xpState;
        var me = api.origin();
        if (!me) return;
        if (!inRegionBounds(api, uuid, me)) {
            if (xp.phase !== 'travel') { xp.phase = 'travel'; xp.travel = null; xp.tpAt = 0; xp.tpTries = 0; xp.walk = false; xp.from = null; }
            if (!xp.from) xp.from = { x: me.x, y: me.y };
            var center = typeof api.regionCenter === 'function' ? api.regionCenter(uuid) : null;
            if (!center) { skipXpRegion(api, uuid, now, true); return; }
            if (questTeleports() && !xp.walk) {
                if (xp.tpAt && now - xp.tpAt < XP_REGION_ARRIVE_MS) return;
                // Only a teleport the game undid (the hero is back where he teleported from) counts;
                // one that worked but was followed by a fight or a trip elsewhere is simply repeated.
                if (xp.tpAt && xp.tpFrom && tileDistance(me, xp.tpFrom) < 1.5) xp.tpTries = (xp.tpTries || 0) + 1;
                if ((xp.tpTries || 0) >= XP_REGION_TELEPORT_TRIES) { xp.walk = true; xp.travel = null; xp.from = { x: me.x, y: me.y }; return; }
                var land = typeof api.nearestWalkable === 'function' ? api.nearestWalkable(center) : null;
                xp.tpAt = now;
                xp.tpFrom = { x: me.x, y: me.y };
                if (api.teleportTo(land && typeof land.x === 'number' ? land : center) === false) skipXpRegion(api, uuid, now, true);
                return;
            }
            if (!xp.travel) xp.travel = makeQuestTravel(center, QUEST_TRAVEL_ARRIVE);
            if (now - xp.scanAt >= QUEST_PATROL_SCAN_MS && typeof api.scan === 'function') { xp.scanAt = now; api.scan(); }
            if (xp.probe) { xpProbeStep(api, xp, uuid, now); return; }
            if (questTravelStep(api, xp.travel, now) === 'failed') {
                if (tileDistance(api.origin() || me, xp.from) < 1) xpProbeStep(api, xp, uuid, now);
                else skipXpRegion(api, uuid, now, false); // he moved: a stalled walk, not a refusal
            }
            return;
        }
        // Inside: walk the region lane by lane, asking for the surroundings every few seconds.
        if (xp.phase !== 'patrol') {
            xp.phase = 'patrol';
            xp.patrol = null;
            xp.travel = null;
            // A walk that ends on the nearest walkable tile just outside and back is not a new
            // arrival: keep counting the minute (seen live: Suddun Dunes, 20+ minutes empty).
            if (!xp.idleSince) xp.idleSince = now;
            forgetXpUnreachable(uuid);
        }
        noteXpReached(uuid, now);
        // Every region the hero may farm is cleared: wait here for its monsters to come back.
        if (xpWaiting && xpWaiting.uuid === uuid) {
            if (xp.idleSince && now - xp.idleSince >= XP_REGION_HARD_IDLE_MS) xp.idleSince = now;
        } else
        // A minute without a fight (counted from the last one): find out why and move on.
        if (xpAutoChoice(window.xpRegion) && xp.idleSince && now - xp.idleSince >= XP_REGION_HARD_IDLE_MS) {
            xp.idleSince = now;
            if (!xpRegionMobCount(api, uuid)) {
                // A patrol found no monsters at all (some regions barely spawn): try another region.
                var forADay = noteXpEmpty(uuid, now);
                xpAutoPick = null;
                xpState = null;
                notify('XP Region: no monsters in ' + xpRegionName(api, uuid) + (forADay ? ' again; skipping it for a day' : '; trying another region'));
                return;
            }
            if (xpRegionTooHard(api, uuid, now)) {
                var hardTier = questHeroTier();
                for (var hr = xpRegions(api), hi = 0; hi < hr.length; hi++) if (hr[hi].uuid === uuid && typeof hr[hi].tier === 'number') hardTier = hr[hi].tier;
                xpHardTier = { tier: hardTier, until: now + XP_REGION_HARD_MS };
                xpAutoPick = null;
                xpState = null;
                notify('XP Region: fled from most fights in ' + xpRegionName(api, uuid) + '; farming tier ' + (hardTier - 1) + ' for 30 minutes');
                return;
            }
            // Monsters, but a minute without a fight: every one is filtered out (Arisen, level
            // window, losing kind, fled from). Nobody kills them, so the server keeps sending the
            // same ones (seen live in Valhalla Bay for 10+ minutes): farm another region a while.
            xpSkipped[uuid] = now + XP_REGION_HARD_MS;
            xpSkipReason[uuid] = 'filtered';
            xpAutoPick = null;
            xpState = null;
            notify('XP Region: nothing to fight in ' + xpRegionName(api, uuid) + '; trying another region');
            return;
        }
        if (now - xp.scanAt >= QUEST_PATROL_SCAN_MS && typeof api.scan === 'function') { xp.scanAt = now; api.scan(); }
        if (!xp.patrol || !xp.patrol.length || xp.index >= xp.patrol.length) {
            xp.patrol = questPatrolPoints(api.regionBounds(uuid), me);
            xp.index = 0;
            xp.travel = null;
            if (!xp.patrol.length) return;
        }
        if (!xp.travel) xp.travel = makeQuestTravel(xp.patrol[xp.index], QUEST_TRAVEL_ARRIVE);
        var step = questTravelStep(api, xp.travel, now);
        if (step === 'travelling') return;
        xp.index++;
        xp.travel = null;
    }

    /* ---- Auto World Raid ------------------------------------------------ */
    // World raids on the map: within 40 tiles, not above the hero's tier and not berserk. The
    // raid's preflight (can_battle, cooldown) is asked first; then the solo battle the preflight's
    // "Hold to battle" starts. Auto Battle plays the turns like any other fight.
    var RAID_RETRY_MS = 10 * 60000;
    var RAID_SEEK_RANGE = 40;
    var raidJoinedAt = -Infinity;

    // Raid Range: how far (tiles) Auto Battle goes for a world raid. The Battle Log showed a 128 s
    // walk to a raid and raids halving XP per minute.
    function raidRange() {
        var r = Number(window.raidRange);
        return r > 0 ? r : RAID_SEEK_RANGE;
    }
    var raidNextTry = {};
    var raidPending = null;
    var raidWalker = makeWalker();

    function tryWorldRaid(api, now) {
        if (!window.autoWorldRaid || typeof api.raids !== 'function') return false;
        var bridge = window.gigaQuestBridge;
        if (!bridge || typeof bridge.raidInfo !== 'function' || typeof bridge.startRaid !== 'function') return false;
        if (raidPending) {
            if (now - raidPending.at < 15000) return true;
            raidPending = null;
        }
        var me = api.origin();
        if (!me) return false;
        var tier = questHeroTier();
        var best = null, bestD = Infinity;
        var raids = api.raids() || [];
        for (var i = 0; i < raids.length; i++) {
            var r = raids[i];
            if (!r || !r.uuid || raidNextTry[r.uuid] > now || r.is_berserk || (Number(r.tier) || 0) > tier || typeof r.x !== 'number') continue;
            var d = tileDistance(me, r);
            if (d <= raidRange() && d < bestD) { best = r; bestD = d; }
        }
        if (!best) return false;
        // Raids Every: the next raid waits this many minutes after the last one was joined.
        var every = Number(window.raidEvery) || 0;
        if (every > 0 && now - raidJoinedAt < every * 60000) return false;
        if (bestD > (Number(best.range) || 15)) {
            var state = walkTowards(raidWalker, api, 'raid:' + best.uuid, best, now, null, !!window.teleportToMobs);
            if (state === 'timeout' || state === 'unreachable') raidNextTry[best.uuid] = now + RAID_RETRY_MS;
            return state === 'walking';
        }
        var raid = best;
        raidNextTry[raid.uuid] = now + RAID_RETRY_MS;
        var pending = raidPending = { at: now };
        var clear = function () { if (raidPending === pending) raidPending = null; };
        bridge.raidInfo(raid.uuid, raid.context).then(function (info) {
            if (!info || !info.can_battle) {
                if (info && Number(info.cooldown) > 0) raidNextTry[raid.uuid] = Date.now() + Number(info.cooldown) * 60000;
                clear();
                return;
            }
            bridge.startRaid(raid, function () {
                clear();
                raidJoinedAt = Date.now();
                notify('Raid: fighting ' + (raid.name || 'world raid'));
            }, clear);
        }, clear);
        return true;
    }

    // Heal Before Fights: with Auto Heal on and something in the bag that helps, a fight waits (at
    // most READY_WAIT_MS) while HP is under READY_HP_PCT or, with a skill as the battle action, mana
    // under READY_MANA_PCT. Battle Log on the test hero: fights started under 50 mana were won 59% of
    // the time in 2.7 turns, with mana 83% in 1.8; the next fight began 1 s after the last.
    var READY_WAIT_MS = 20000;
    var READY_HP_PCT = 60;
    var READY_MANA_PCT = 40;
    var readyWaitSince = 0;

    function waitForHeal(now) {
        if (!window.healBeforeFights || !window.autoRefresh) { readyWaitSince = 0; return false; }
        var u = liveHero();
        if (!u) return false;
        var hpLow = u.hp > 0 && u.current_hp * 100 < u.hp * READY_HP_PCT;
        var manaLow = !window.battleAttack && u.mana > 0 && u.current_mana * 100 < u.mana * READY_MANA_PCT;
        var items = (window.gigaPlayer && window.gigaPlayer.useableHealItems) || [];
        var canHp = hpLow && items.length > 0;
        var canMana = manaLow && items.some(function (it) { return isManaPotion(it) || elixirAmount(it, 'mana') > 0; });
        if (!canHp && !canMana) { readyWaitSince = 0; return false; }
        if (!readyWaitSince) readyWaitSince = now;
        if (now - readyWaitSince < READY_WAIT_MS) return true;
        return false; // waited long enough: fight (the wait starts again once HP/mana were fine)
    }

    // The battle action is a spell, Run When Out Of Mana would flee at once, mana is below one cast
    // and nothing in the bag restores mana: a fight now only flees (seen live: 654 such flees in a
    // night after the mana potions ran out, and XP Region read them as "too hard"). Auto Battle waits.
    var outOfManaNotified = false;
    function outOfManaForBattle(u) {
        if (window.battleAttack || !window.runOutOfMana || !u) return false;
        var spells = Array.isArray(u.equipped_spells) ? u.equipped_spells : [];
        var first = null;
        for (var i = 0; i < spells.length && !first; i++) if (spells[i] && Number(spells[i].mana_cost) > 0) first = spells[i];
        if (!first || Number(u.current_mana) >= Number(first.mana_cost)) return false;
        var items = (window.gigaPlayer && window.gigaPlayer.useableHealItems) || [];
        return !items.some(function (it) { return isManaPotion(it) || elixirAmount(it, 'mana') > 0; });
    }

    function doStartBattle() {
        if (window.inBattle) return;
        // A refill trip or tour moves the hero: XP Region starts its travel afresh afterwards.
        if (window.gigaRefillActive || window.gigaTourActive) { xpState = null; return; }
        var api = window.gigaSceneApi;
        if (!api) return; // only on the world map
        var now = Date.now();
        if (now < battleReadyAt) return;
        if (window.autoFisher) return; // Auto Fisher owns the map while it is on
        if (window.autoQuest && !questIsIdle(now)) return; // Auto Quests owns the map while it works
        if (window.gigaDungeonActive) return; // a dungeon run owns the hero
        if (gatherHasWork()) return; // Auto Gather goes first; both would steer the hero
        if (window.gigaPlayer && window.gigaPlayer.loading) return;
        if (belowMinimum(liveHero(), window.autoBattleMinHpPercent, window.autoBattleMinManaPercent)) return;
        if (waitForHeal(now)) return;
        if (outOfManaForBattle(liveHero())) {
            if (!outOfManaNotified) {
                outOfManaNotified = true;
                notify('Out of mana and mana potions: Auto Battle waits (Potion Refill > Mana Potion buys more)');
            }
            battleReadyAt = now + 10000;
            return;
        }
        outOfManaNotified = false;
        if (performDefeatReturn(api, now)) { battleReadyAt = now + 1500; return; }
        watchNameScan(api);
        if (!battleTargets().length && tryWorldRaid(api, now)) return; // raids before mobs
        var wanted = battleWantedTypes(now);
        if (wanted === null) endBattleHunt();
        // The player moved the hero (Teleport tab, map tap): fight around there, no travel.
        var hold = manualMoveHeld(now);
        if (battleHuntBusy() && !hold) { performBattleHunt(api, wanted, now); return; }
        var id = null;
        var xpUuid = wanted === null ? activeXpRegion(api, now) : null;
        if (!xpUuid) xpState = null;
        if (battleTargets().length) id = pickTargetMobId(api, wanted);
        else {
            var target = pickMobElement(xpUuid ? regionAccept(api, xpUuid) : questFilter(api));
            id = target ? target.getAttribute('id') : null;
            // A monster to fight in the region: it is not empty (any more).
            if (id && xpUuid && xpEmptyForgetFor !== xpUuid) { xpEmptyForgetFor = xpUuid; forgetXpEmpty(xpUuid); delete xpSkipped[xpUuid]; delete xpSkipReason[xpUuid]; }
            if (wanted === null) noteQuestMobs(!!target);
            // Quest Kills Only: a wanted type on the live map counts even if the bar hides it.
            else if (!id && wanted) id = pickTargetMobId(api, wanted);
        }
        if (!id) {
            walkTarget = null;
            // Standing with nothing to fight: the game refreshes the map only when the hero takes
            // steps, so monsters spawning around him never show up. Region travel and hunts scan
            // as they go; here Auto Battle asks itself.
            if (hold || (wanted === null && !xpUuid)) {
                if (now - battleIdleScanAt >= BATTLE_IDLE_SCAN_MS && typeof api.scan === 'function') {
                    battleIdleScanAt = now;
                    api.scan();
                }
                return;
            }
            if (wanted !== null) performBattleHunt(api, wanted, now);
            else performXpRegion(api, xpUuid, now);
            return;
        }
        var mob = api.mob(id);
        if (!api.origin() || !mob) { skipMob(id); return; }
        walkTarget = id;
        var here = api.origin();
        var state = here && tileDistance(here, mob) <= fightReach(api, id) ? 'arrived'
            : walkTowards(battleWalker, api, id, mob, now, BATTLE_NEAR_RANGE, !!window.teleportToMobs);
        if (state === 'timeout' || state === 'unreachable') { skipMob(id); return; }
        // A teleport put the hero in reach: fight now (the engage sends the new position first).
        if (state === 'walking' && window.teleportToMobs) {
            var there = api.origin();
            if (there && tileDistance(there, mob) <= fightReach(api, id)) state = 'arrived';
        }
        if (state === 'walking') { battleReadyAt = now + 1000; return; }
        walkTarget = null;
        battleReadyAt = now + 5000;
        api.engage(id, function () {
            // Fought (won or fled): the server refuses it again until it respawns, and the map
            // only drops it a little later, so do not pick it again.
            skipMob(id);
            // XP Region's "a minute with nothing to fight" counts from the last fight.
            if (xpState) xpState.idleSince = Date.now();
            // A fight inside an XP region: it is a farming region (no day-long "empty" skip).
            if (xpUuid && mob && inRegionBounds(api, xpUuid, mob)) noteXpFought(xpUuid, Date.now());
        }, function () {
            engageFails[id] = (engageFails[id] || 0) + 1;
            if (engageFails[id] >= ENGAGE_MAX_FAILS) skipMob(id);
            battleReadyAt = Date.now() + 1500;
        });
    }

    // The battle inventory uses localized names. Only match the game's standard potion icons.
    function choosePotion(items, kind, missing) {
        var enough = null, largest = null;
        for (var i = 0; i < items.length; i++) {
            var item = items[i];
            var icon = /(?:^|\/)(?:small|large|greater|super|x)_(health|mana)_potion\.png(?:[?#].*)?$/i.exec(item.icon);
            if (!icon || icon[1].toLowerCase() !== kind || !item.id || !(item.count > 0)) continue;
            var power = Number(item.power);
            if (!Number.isFinite(power) || power <= 0) continue;
            if (power >= missing && (!enough || power < enough.power)) enough = item;
            if (!largest || power > largest.power) largest = item;
        }
        return enough || largest;
    }

    // Elixirs restore HP and mana together; the amounts by icon ([hp, mana]), names are localized.
    // Panacea (no fixed amount, rare) is never picked.
    var ELIXIR_AMOUNTS = { small: [100, 100], large: [250, 250], greater: [500, 500], 'super': [2500, 1000] };

    function elixirAmount(item, kind) {
        var m = /(?:^|\/)(small|large|greater|super)_elixir\.png(?:[?#].*)?$/i.exec(String((item && item.icon) || ''));
        if (!m || !item.id || !(item.count > 0)) return 0;
        return ELIXIR_AMOUNTS[m[1].toLowerCase()][kind === 'health' ? 0 : 1];
    }

    // In battle (a turn per drink): the smallest that covers the gap, else the largest. Outside
    // battle (noWaste): the largest that does not overflow, else the smallest.
    function chooseElixir(items, kind, missing, noWaste) {
        var cover = null, coverAmt = Infinity, largest = null, largestAmt = 0;
        var fit = null, fitAmt = 0, smallest = null, smallestAmt = Infinity;
        for (var i = 0; i < (items || []).length; i++) {
            var a = elixirAmount(items[i], kind);
            if (!a) continue;
            if (a >= missing && a < coverAmt) { cover = items[i]; coverAmt = a; }
            if (a > largestAmt) { largest = items[i]; largestAmt = a; }
            if (a <= missing && a > fitAmt) { fit = items[i]; fitAmt = a; }
            if (a < smallestAmt) { smallest = items[i]; smallestAmt = a; }
        }
        return noWaste ? (fit || smallest) : (cover || largest);
    }

    var lastPotionBattle = null, lastPotionState = null;

    // Fight memory for In-Battle Potions, one opponent at a time: on each of our turns the HP+ward
    // both sides lost since our last turn. maxHit = the hardest the foe hit us, minDealt = our
    // smallest hit on it. What a monster kind hits for is kept for later fights (FOE_HITS_KEY).
    var FOE_HITS_KEY = 'gigaFoeHits';
    var FOE_HITS_MAX = 300;
    var fightMemory = null; // {uuid, last: {state, mine, foe, potion}, maxHit, minDealt, typeId, told}

    function soleFoe(view) {
        var opp = (view.battle && view.battle.opponents) || {};
        var alive = [];
        for (var k in opp) if (Object.prototype.hasOwnProperty.call(opp, k) && opp[k] && opp[k].hp > 0) alive.push(opp[k]);
        if (alive.length !== 1) return null;
        var t = view.target;
        return t && t.uuid === alive[0].uuid ? t : alive[0];
    }

    // The opponents of a fight (their ids): fights of one dungeon run share the battle id.
    function foeKey(battle) {
        return Object.keys((battle && battle.opponents) || {}).sort().join(',');
    }

    function noteBattleTurn(view) {
        var battle = view && view.battle;
        var actor = view && view.actor;
        if (!battle || !actor || !view.user || battle.turn !== view.user.uuid) return;
        // A dungeon run keeps one battle id for all its fights: a new foe is a new fight.
        if (!fightMemory || fightMemory.uuid !== battle.uuid || fightMemory.foes !== foeKey(battle)) {
            fightMemory = { uuid: battle.uuid, foes: foeKey(battle), last: null, maxHit: 0, minDealt: 0, turns: 0, potions: 0 };
        }
        var mem = fightMemory;
        if (mem.turnState !== battle.stateId) { mem.turnState = battle.stateId; mem.turns++; }
        var foe = soleFoe(view);
        if (!foe) { mem.last = null; return; }
        if (mem.last && mem.last.state === battle.stateId) return;
        var mine = (Number(actor.hp) || 0) + (Number(actor.current_ward) || 0);
        var theirs = (Number(foe.hp) || 0) + (Number(foe.current_ward) || 0);
        if (mem.last && mem.last.foeId === foe.uuid) {
            var taken = mem.last.mine - mine;
            if (!mem.last.potion && taken > mem.maxHit) {
                mem.maxHit = taken;
                var hits = readStored(FOE_HITS_KEY) || {};
                if (foe.type_id) {
                    hits[foe.type_id] = taken;
                    var keys = Object.keys(hits);
                    if (keys.length > FOE_HITS_MAX) delete hits[keys[0]];
                    writeStored(FOE_HITS_KEY, hits);
                }
            }
            var dealt = mem.last.foe - theirs;
            if (!mem.last.potion && dealt > 0 && (!mem.minDealt || dealt < mem.minDealt)) mem.minDealt = dealt;
        }
        mem.typeId = foe.type_id || null;
        mem.last = { state: battle.stateId, mine: mine, foe: theirs, foeId: foe.uuid, potion: false };
    }

    // Why a health potion is pointless now, or null: our smallest hit kills the foe first (it is
    // our move), or HP + ward + the potion still do not outlast its hardest hit.
    function potionPointless(view, heal) {
        var mem = fightMemory;
        var foe = soleFoe(view);
        if (!mem || !foe || mem.uuid !== (view.battle && view.battle.uuid) || mem.foes !== foeKey(view.battle)) return null;
        var theirs = (Number(foe.hp) || 0) + (Number(foe.current_ward) || 0);
        if (mem.minDealt > 0 && mem.minDealt >= theirs) return 'kill';
        var hit = mem.maxHit || (foe.type_id && (readStored(FOE_HITS_KEY) || {})[foe.type_id]) || 0;
        var actor = view.actor;
        var after = (Number(actor.hp) || 0) + (Number(actor.current_ward) || 0) + (Number(heal) || 0);
        if (hit > 0 && after <= hit) return 'futile';
        return null;
    }

    function tryBattlePotion(view) {
        var battle = view.battle;
        if (!battle || !view.user || battle.turn !== view.user.uuid || !battle.itemsEnabled ||
            !view.target || !view.hasUseables || typeof view.queueItem !== 'function') return false;
        // Actors are replaced after each result. Read the current hero, never the map copy.
        var actor = view.actor;
        if (!actor || !(actor.hp > 0)) return false;
        var hpLow = actor.hp * 100 < actor.total_hp * window.autoBattleMinHpPercent;
        var manaLow = actor.has_mana && actor.mana * 100 < actor.total_mana * window.autoBattleMinManaPercent;
        if (!hpLow && !manaLow) return false;
        var items = view.availableItems;
        var missingHp = actor.total_hp - actor.hp, missingMana = actor.total_mana - actor.mana;
        // Elixirs (HP and mana together) only when no potion of that kind is in the bag.
        var potion = hpLow && (choosePotion(items, 'health', missingHp) || chooseElixir(items, 'health', missingHp, false));
        if (potion) {
            var heal = elixirAmount(potion, 'health') || Number(potion.power) || 0;
            var why = potionPointless(view, heal);
            if (why) {
                // Attack instead: the hit either wins the fight or is the only chance left.
                if (fightMemory && fightMemory.told !== battle.uuid) {
                    fightMemory.told = battle.uuid;
                    notify(why === 'kill' ? 'No potion: our next hit kills it first' : 'No potion: it could not outlast the next hit; attacking');
                }
                return false;
            }
        }
        if (!potion && manaLow) potion = choosePotion(items, 'mana', missingMana) || chooseElixir(items, 'mana', missingMana, false);
        if (!potion) return false;
        if (fightMemory && fightMemory.last) fightMemory.last.potion = true;
        if (fightMemory && fightMemory.uuid === battle.uuid) fightMemory.potions = (fightMemory.potions || 0) + 1;
        view.queueItem(potion);
        lastPotionBattle = battle.uuid;
        lastPotionState = battle.stateId;
        return true;
    }

    function doBattleTurn() {
        if (window.forceExitBattle) return;
        if (isBattleBusy()) return;
        var view = window.gigaBattle;
        if (view && (view.replay || view.finished || view.loading || view.draining ||
            view.callbackLoading || view.reconnectLoading || !view.ourTurn)) return;
        // The game updates battleInstanceTimestamp on every turn result. A turn that stays
        // open while we keep clicking means the clicks do not reach the server.
        if (window.battleInstanceTimestamp !== lastBattleProgress) {
            lastBattleProgress = window.battleInstanceTimestamp;
            battleStallSince = 0;
        }
        if (!battleStallSince) {
            battleStallSince = Date.now();
        } else if (Date.now() - battleStallSince > BATTLE_STALL_MS) {
            battleStallSince = 0;
            leaveBattle();
            return;
        }
        // A potion is the entire turn, including ticks while waiting for the next state.
        if (view && view.battle && view.battle.stateId != null &&
            lastPotionBattle === view.battle.uuid && lastPotionState === view.battle.stateId) return;
        if (view) noteBattleTurn(view);
        if (window.inBattlePotions && view && tryBattlePotion(view)) return;
        var action = findBattleAction(window.attackOrder) || findBattleAction(window.spellToUse);
        if (!action) {
            if (window.battleAttack) {
                action = getAttackButton();
            } else {
                action = getSlotOneButton();
                if (isDisabledButton(action)) {
                    // Slot 1 is a spell without mana left.
                    if (window.runOutOfMana) { leaveBattle(); return; }
                    action = getAttackButton();
                }
            }
        }
        if (isUsableElement(action) && !isDisabledButton(action)) action.click();
    }

    function autoBattleTick() {
        if (!window.activateAutoBattle) { battleTimer = null; return; }
        try {
            if (!window.inBattle) doStartBattle();
            else {
                // The 5s deadline is a watchdog for an unanswered engage request, not a
                // cooldown between fights. Once combat opens, do not make a short fight
                // wait out the remainder before walking to or engaging the next mob.
                battleReadyAt = 0;
                if (battleHunt) battleHunt.fought = true;
                if (xpState && xpState.travel) restartQuestTravel(xpState.travel, Date.now());
                if (xpState && xpState.idleSince) xpState.idleSince = Date.now(); // fighting: not idle
                doBattleTurn();
            }
        } catch (e) {
            console.warn('[GigaQuickHacks] autoBattle error:', e);
        }
        if (window.activateAutoBattle) battleTimer = setTimeout(autoBattleTick, randomIntFromInterval(500, 800));
        else battleTimer = null;
    }

    function syncAutoBattle() {
        if (window.activateAutoBattle && !battleTimer) autoBattleTick();
        if (!window.activateAutoBattle && battleTimer) { clearTimeout(battleTimer); battleTimer = null; }
    }

    function setAutoBattle(active) {
        window.activateAutoBattle = !!active;
        window.autoBattle = !!active;
        if (!active) endBattleHunt();
        syncAutoBattle();
    }

    function applySavedZoom() {
        var z = Number(window.currentZoom);
        if (z && z !== 1 && document.body) document.body.style.zoom = z;
    }

    function syncAllLoops() {
        applySavedZoom();
        syncAutoGather();
        syncAutoFisher();
        syncAutoQuests();
        syncAutoRefill();
        syncAutoArena();
        syncAutoContinue();
        syncAutoHeal();
        syncAutoWalk();
        syncAutoEquip();
        syncAutoJunk();
        syncAutoUpgrade();
        syncUpkeep();
        syncDungeon();
        syncAutoBattle();
    }

    function saveSettings() {
        try { window.saveProfile(); } catch (e) { console.warn('[GigaQuickHacks] saveProfile failed:', e); }
    }

    /* ======================================================================
     * 3. Styles
     * ==================================================================== */
    function injectStyles() {
        if (document.getElementById('giga-quickhacks-style')) return;
        var style = document.createElement('style');
        style.id = 'giga-quickhacks-style';
        style.textContent =
            '.giga-qh-outer{position:fixed;inset:0;z-index:99999;overflow:hidden;' +
            'background:rgba(8,7,12,.88);display:flex;align-items:center;justify-content:center;' +
            'padding:1rem;font-family:Merriweather,Inter,Arial,Helvetica,sans-serif;}' +
            '.giga-qh-inner{width:min(660px,96vw);max-height:88vh;display:flex;flex-direction:column;' +
            'background:linear-gradient(160deg,#20203a,#121122);border:2px solid rgba(255,196,97,.6);' +
            'border-radius:10px;box-shadow:0 10px 34px #000c;color:#f1e6d8;overflow:hidden;}' +
            '.giga-qh-heading{display:flex;align-items:center;justify-content:space-between;padding:1rem 1.2rem;' +
            'border-bottom:1px solid rgba(255,196,97,.35);background:#1a1a2e;flex:0 0 auto;gap:.75rem;}' +
            '.giga-qh-heading h2{margin:0;color:#f6c453;letter-spacing:.05em;text-transform:uppercase;font-size:1.05rem;}' +
            '.giga-qh-close{cursor:pointer;color:#f6c453;border:1px solid #f6c453;border-radius:50%;width:2rem;height:2rem;' +
            'display:flex;align-items:center;justify-content:center;font-size:1.05rem;line-height:1;background:transparent;' +
            'transition:background .15s,color .15s;flex:0 0 auto;}' +
            '.giga-qh-close:hover{background:#f6c453;color:#1a1a2e;}' +
            '.giga-qh-tabs{display:flex;border-bottom:1px solid rgba(255,196,97,.25);background:#161628;flex:0 0 auto;}' +
            '.giga-qh-tab{flex:1;background:transparent;border:none;border-bottom:2px solid transparent;color:#9e9488;' +
            'padding:.7rem .15rem;font-size:.66rem;letter-spacing:.03em;text-transform:uppercase;cursor:pointer;' +
            'min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}' +
            '.giga-qh-tab.active{color:#f6c453;border-bottom-color:#f6c453;background:rgba(246,196,83,.08);}' +
            '.giga-qh-body{padding:1rem 1.2rem 1.4rem;overflow-y:auto;flex:1 1 auto;}' +
            '.giga-qh-section-title{color:#f6c453;text-transform:uppercase;font-size:.8rem;letter-spacing:.08em;' +
            'margin:1.15rem 0 .55rem;border-bottom:1px solid rgba(255,196,97,.25);padding-bottom:.3rem;}' +
            '.giga-qh-section-title:first-child{margin-top:0;}' +
            '.giga-qh-city-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(84px,1fr));gap:.5rem;}' +
            '.giga-qh-city{display:flex;flex-direction:column;align-items:center;justify-content:flex-start;gap:.3rem;' +
            'padding:.5rem .3rem;border:1px solid rgba(255,196,97,.3);border-radius:6px;background:rgba(255,255,255,.03);' +
            'cursor:pointer;color:#e8ddcf;text-align:center;font-size:.72rem;transition:background .15s,border-color .15s;}' +
            '.giga-qh-city:hover{background:rgba(246,196,83,.15);border-color:#f6c453;}' +
            '.giga-qh-city img{width:32px;height:32px;object-fit:contain;image-rendering:pixelated;' +
            'border-radius:4px;background:rgba(0,0,0,.35);}' +
            '.giga-qh-row{display:flex;align-items:center;justify-content:space-between;gap:1rem;' +
            'padding:.6rem .15rem;border-bottom:1px solid rgba(255,255,255,.07);}' +
            '.giga-qh-row:last-child{border-bottom:none;}' +
            '.giga-qh-label{display:flex;flex-direction:column;min-width:0;}' +
            '.giga-qh-label strong{color:#f1e6d8;font-size:.84rem;font-weight:600;}' +
            '.giga-qh-label span{color:#a99d8c;font-size:.7rem;line-height:1.3;}' +
            '.giga-qh-switch{position:relative;display:inline-block;width:44px;height:24px;flex:0 0 auto;}' +
            '.giga-qh-switch input{opacity:0;width:0;height:0;}' +
            '.giga-qh-slider{position:absolute;inset:0;cursor:pointer;background:#45405a;border-radius:24px;' +
            'transition:background .15s;border:1px solid rgba(255,196,97,.3);}' +
            '.giga-qh-slider:before{content:"";position:absolute;height:16px;width:16px;left:3px;top:3px;' +
            'background:#cabfb6;border-radius:50%;transition:transform .15s,background .15s;}' +
            '.giga-qh-switch input:checked + .giga-qh-slider{background:#8a5a1f;}' +
            '.giga-qh-switch input:checked + .giga-qh-slider:before{transform:translateX(20px);background:#f6c453;}' +
            '.giga-qh-seg{display:flex;border:1px solid rgba(255,196,97,.4);border-radius:6px;overflow:hidden;flex:0 0 auto;}' +
            '.giga-qh-seg button{padding:.42rem .65rem;background:transparent;color:#cabfb6;border:none;' +
            'cursor:pointer;font-size:.72rem;text-transform:uppercase;letter-spacing:.03em;}' +
            '.giga-qh-seg button.active{background:#f6c453;color:#1a1a2e;font-weight:bold;}' +
            '.giga-qh-cycle{border:1px solid rgba(255,196,97,.5);border-radius:6px;background:rgba(246,196,83,.1);' +
            'color:#f6c453;padding:.42rem .65rem;font-size:.72rem;cursor:pointer;text-align:center;' +
            'min-width:5.2rem;max-width:11rem;}' +
            '.giga-qh-cycle:active{transform:translateY(1px);}' +
            '.giga-qh-stepper{display:flex;align-items:center;gap:.35rem;flex:0 0 auto;}' +
            '.giga-qh-step-btn{width:28px;height:28px;border:1px solid rgba(255,196,97,.5);border-radius:50%;' +
            'background:rgba(246,196,83,.1);color:#f6c453;font-size:1rem;line-height:1;cursor:pointer;}' +
            '.giga-qh-step-btn:disabled{opacity:.35;cursor:default;}' +
            '.giga-qh-step-val{min-width:2.8rem;text-align:center;color:#f1e6d8;font-size:.76rem;}' +
            '.giga-qh-stat-grid{display:grid;grid-template-columns:1fr 1fr;gap:.5rem;margin:.5rem 0 .8rem;}' +
            '.giga-qh-stat{background:rgba(0,0,0,.25);border:1px solid rgba(255,196,97,.2);border-radius:6px;padding:.55rem .65rem;}' +
            '.giga-qh-stat span{display:block;color:#a99d8c;font-size:.66rem;text-transform:uppercase;letter-spacing:.05em;}' +
            '.giga-qh-stat strong{display:block;color:#f6c453;font-size:.86rem;margin-top:.15rem;}' +
            '.giga-qh-reset{width:100%;border:1px solid rgba(255,196,97,.5);border-radius:6px;background:rgba(246,196,83,.1);' +
            'color:#f6c453;padding:.55rem .7rem;font-size:.74rem;cursor:pointer;margin-top:.5rem;}' +
            '.giga-qh-hint{color:#8e8478;font-size:.68rem;line-height:1.35;margin:.5rem 0 0;}' +
            '.giga-up-panel{position:fixed;left:4%;right:4%;top:8%;max-height:80vh;overflow:auto;z-index:110000;display:none;' +
            'background:linear-gradient(150deg,#262442,#151425);border:1px solid rgba(255,196,97,.6);border-radius:10px;' +
            'padding:.8rem;color:#f3e6cf;font-size:.76rem;box-shadow:0 6px 24px #000c;}' +
            '.giga-up-row{display:flex;flex-direction:column;gap:.25rem;padding:.5rem 0;border-bottom:1px solid rgba(255,196,97,.15);}' +
            '.giga-up-info{color:#e6d8bf;line-height:1.4;}' +
            '.giga-up-warn{color:#ff9e80;line-height:1.4;margin:.3rem 0;}' +
            '.giga-up-buttons{display:flex;gap:.6rem;margin-top:.6rem;}' +
            '.giga-up-fab{position:fixed;right:.6rem;bottom:6.5rem;z-index:109000;border:1px solid rgba(255,196,97,.7);' +
            'border-radius:8px;background:linear-gradient(150deg,#262442,#151425);color:#f6c453;padding:.5rem .8rem;font-size:.8rem;}' +
            '.giga-qh-input{width:9rem;padding:.3rem .45rem;border:1px solid rgba(255,196,97,.5);border-radius:6px;' +
            'background:rgba(0,0,0,.35);color:#f3e6cf;font-size:.75rem;}' +
            '.giga-qh-results{font-size:.7rem;line-height:1.45;color:#e6d8bf;margin:.25rem 0 .5rem;}' +
            '.giga-qh-fab{position:fixed;left:0;top:40%;z-index:9000;width:46px;height:54px;' +
            'border:1px solid rgba(255,196,97,.7);border-left:none;border-radius:0 27px 27px 0;' +
            'background:linear-gradient(150deg,#262442,#151425);box-shadow:0 4px 14px #000b;' +
            'display:flex;align-items:center;justify-content:center;cursor:pointer;padding:0 2px 0 1px;' +
            'transition:transform .15s,filter .15s;}' +
            '.giga-qh-fab:active{transform:translateX(2px);filter:brightness(1.3);}' +
            '.giga-qh-fab img{width:30px;height:30px;object-fit:contain;pointer-events:none;}' +
            '.giga-qh-fab.giga-qh-fab-hidden{display:none;}' +
            '.giga-qh-toast{position:fixed;left:50%;bottom:8rem;transform:translate(-50%,10px);z-index:120000;' +
            'background:#1b1a30;border:1px solid #f6c453;color:#f6c453;padding:.55rem .9rem;border-radius:6px;' +
            'font-size:.78rem;opacity:0;pointer-events:none;transition:opacity .2s,transform .2s;}' +
            '.giga-qh-toast.show{opacity:1;transform:translate(-50%,0);}' +
            '.giga-win-chance{position:fixed;left:50%;top:calc(env(safe-area-inset-top,0px) + 118px);transform:translateX(-50%);' +
            'z-index:119000;padding:.25rem .7rem;border-radius:999px;color:#fff;font:700 .95rem/1.2 sans-serif;' +
            'box-shadow:0 2px 8px rgba(0,0,0,.45);pointer-events:none;letter-spacing:.02em;}';
        document.head.appendChild(style);
    }

    /* ======================================================================
     * 4. Floating button
     * ==================================================================== */
    var fabEl = null;
    var fabVisibilityTimer = null;

    function ensureFab() {
        injectStyles();
        if (!fabEl || !fabEl.isConnected) {
            fabEl = document.createElement('div');
            fabEl.id = 'giga-fab';
            fabEl.className = 'giga-qh-fab';
            fabEl.title = 'Quick Hacks';
            var img = document.createElement('img');
            img.src = 'img/npcs/wise_man1.png';
            img.alt = 'Quick Hacks';
            fabEl.appendChild(img);
            fabEl.addEventListener('click', function () { window.openGigaQuickHacks(); });
            document.body.appendChild(fabEl);
        }
        if (!fabVisibilityTimer) {
            fabVisibilityTimer = setInterval(function () {
                if (!fabEl) return;
                var inGame = !!document.querySelector('.playerbar');
                fabEl.classList.toggle('giga-qh-fab-hidden', !inGame);
            }, 1000);
        }
    }

    /* ======================================================================
     * 5. UI construction
     * ==================================================================== */
    var rootEl = null;
    var bodyEl = null;
    var tabsEl = null;
    var currentTab = 'hacks';
    var statsTimer = null;

    function makeRow(label, desc, rightEl) {
        var row = document.createElement('div');
        row.className = 'giga-qh-row';
        var labelWrap = document.createElement('div');
        labelWrap.className = 'giga-qh-label';
        var strong = document.createElement('strong');
        strong.textContent = label;
        labelWrap.appendChild(strong);
        if (desc) {
            var span = document.createElement('span');
            span.textContent = desc;
            labelWrap.appendChild(span);
        }
        row.appendChild(labelWrap);
        if (rightEl) row.appendChild(rightEl);
        return row;
    }

    function makeToggle(label, desc, checked, onChange) {
        var switchLabel = document.createElement('label');
        switchLabel.className = 'giga-qh-switch';
        var input = document.createElement('input');
        input.type = 'checkbox';
        input.checked = !!checked;
        var slider = document.createElement('span');
        slider.className = 'giga-qh-slider';
        switchLabel.appendChild(input);
        switchLabel.appendChild(slider);
        input.addEventListener('change', function () { onChange(input.checked); });
        return makeRow(label, desc, switchLabel);
    }

    function makeCycle(label, desc, options, getValue, setValue) {
        var btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'giga-qh-cycle';
        function currentIndex() {
            var value = getValue();
            for (var i = 0; i < options.length; i++) {
                if (options[i].value === value) return i;
            }
            return 0;
        }
        function refresh() {
            btn.textContent = options[currentIndex()].label;
        }
        btn.addEventListener('click', function () {
            var index = (currentIndex() + 1) % options.length;
            setValue(options[index].value);
            refresh();
            saveSettings();
        });
        refresh();
        return makeRow(label, desc, btn);
    }

    function makeStepper(label, desc, getValue, setValue, step, min, max, formatter) {
        var wrap = document.createElement('div');
        wrap.className = 'giga-qh-stepper';
        var minus = document.createElement('button');
        minus.type = 'button';
        minus.className = 'giga-qh-step-btn';
        minus.textContent = '-';
        var val = document.createElement('div');
        val.className = 'giga-qh-step-val';
        var plus = document.createElement('button');
        plus.type = 'button';
        plus.className = 'giga-qh-step-btn';
        plus.textContent = '+';
        function refresh() {
            var v = getValue();
            if (typeof v !== 'number' || isNaN(v)) v = min;
            val.textContent = formatter ? formatter(v) : String(v);
            minus.disabled = v <= min;
            plus.disabled = v >= max;
        }
        minus.addEventListener('click', function () {
            var v = Math.max(min, getValue() - step);
            setValue(v);
            refresh();
            saveSettings();
        });
        plus.addEventListener('click', function () {
            var v = Math.min(max, getValue() + step);
            setValue(v);
            refresh();
            saveSettings();
        });
        refresh();
        wrap.appendChild(minus);
        wrap.appendChild(val);
        wrap.appendChild(plus);
        return makeRow(label, desc, wrap);
    }

    function makeSegmented(label, desc, options, getValue, setValue) {
        var seg = document.createElement('div');
        seg.className = 'giga-qh-seg';
        var buttons = [];
        function refresh() {
            var v = getValue();
            buttons.forEach(function (b) { b.classList.toggle('active', b._value === v); });
        }
        options.forEach(function (opt) {
            var b = document.createElement('button');
            b.type = 'button';
            b.textContent = opt.label;
            b._value = opt.value;
            b.addEventListener('click', function () {
                setValue(opt.value);
                refresh();
                saveSettings();
            });
            buttons.push(b);
            seg.appendChild(b);
        });
        refresh();
        return makeRow(label, desc, seg);
    }

    function sectionTitle(text) {
        var el = document.createElement('div');
        el.className = 'giga-qh-section-title';
        el.textContent = text;
        return el;
    }

    function buildTeleportTab() {
        var wrap = document.createElement('div');
        wrap.appendChild(sectionTitle('Instant Teleport'));
        var grid = document.createElement('div');
        grid.className = 'giga-qh-city-grid';
        CITIES.forEach(function (city) {
            var btn = document.createElement('div');
            btn.className = 'giga-qh-city';
            btn.title = city.name + ' (' + city.x + ', ' + city.y + ')';
            var img = document.createElement('img');
            img.src = city.img;
            img.alt = city.name;
            img.loading = 'lazy';
            var name = document.createElement('div');
            name.textContent = city.name;
            btn.appendChild(img);
            btn.appendChild(name);
            btn.addEventListener('click', function () {
                noteManualMove(); // XP Region stays put for a while instead of taking the hero back
                if (teleportTo(city.x, city.y)) window.gigaQuickhacksOpen = false;
            });
            grid.appendChild(btn);
        });
        wrap.appendChild(grid);
        var hint = document.createElement('p');
        hint.className = 'giga-qh-hint';
        hint.textContent = 'Teleport closes the menu and moves you to the chosen place. Open the world map first.';
        wrap.appendChild(hint);
        return wrap;
    }

    function buildHacksTab() {
        var wrap = document.createElement('div');
        wrap.appendChild(sectionTitle('Hacks'));
        HACKS.forEach(function (hack) {
            wrap.appendChild(makeToggle(hack.label, hack.desc, window[hack.key], function (checked) {
                window[hack.key] = checked;
                saveSettings();
            }));
        });
        return wrap;
    }

    function buildAutomationTab() {
        var wrap = document.createElement('div');
        wrap.appendChild(sectionTitle('Battle'));

        wrap.appendChild(makeToggle('Auto Battle', 'Find and fight mobs automatically', window.activateAutoBattle, function (checked) {
            setAutoBattle(checked);
            saveSettings();
        }));
        wrap.appendChild(makeSegmented('Battle Action', 'Default action for every turn', [
            { label: 'Attack', value: true },
            { label: 'Slot 1', value: false }
        ], function () { return !!window.battleAttack; }, function (value) { window.battleAttack = value; }));
        wrap.appendChild(makeStepper('Minimum HP', 'Stop starting fights below this HP', function () {
            return window.autoBattleMinHpPercent;
        }, function (v) { window.autoBattleMinHpPercent = v; saveSettings(); }, 5, 0, 100, function (v) { return v + '%'; }));
        wrap.appendChild(makeStepper('Minimum Mana', 'Stop starting fights below this mana', function () {
            return window.autoBattleMinManaPercent;
        }, function (v) { window.autoBattleMinManaPercent = v; saveSettings(); }, 5, 0, 100, function (v) { return v + '%'; }));
        wrap.appendChild(makeToggle('In-Battle Potions', 'Spend a turn on a potion below Minimum HP or Mana. HP first. A 0% minimum disables that trigger.', window.inBattlePotions, function (checked) {
            window.inBattlePotions = checked;
            saveSettings();
        }));
        wrap.appendChild(makeStepper('Max Distance', 'Only fight mobs within this many tiles (0 = anywhere, nearest first)', function () {
            return window.autoBattleMaxDistance;
        }, function (v) { window.autoBattleMaxDistance = v; }, 1, 0, 50, function (v) { return v === 0 ? 'Any' : v + ' tiles'; }));
        wrap.appendChild(makeToggle('Quest Kills Only', 'Only fight mobs your quests still need; wait when none are near', window.autoBattleQuestOnly, function (checked) {
            window.autoBattleQuestOnly = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Auto World Raid', 'Auto Battle joins world raids on the map (your tier or lower, not berserk) when the game allows a battle; respects raid cooldowns', window.autoWorldRaid, function (checked) {
            window.autoWorldRaid = checked;
            saveSettings();
        }));
        wrap.appendChild(makeCycle('Raid Range', 'How far Auto Battle goes for a world raid (raid fights pay at raid completion; see Battle Log reward rows)', [
            { label: '15 tiles', value: 15 }, { label: '40 tiles', value: 40 }, { label: '80 tiles', value: 80 }, { label: '150 tiles', value: 150 }
        ], function () { return Number(window.raidRange) || 40; }, function (v) { window.raidRange = v; }));
        wrap.appendChild(makeCycle('Raids Every', 'Join a new world raid at most this often', [
            { label: 'Always', value: 0 }, { label: '10 min', value: 10 }, { label: '20 min', value: 20 }, { label: '30 min', value: 30 }, { label: '60 min', value: 60 }
        ], function () { return Number(window.raidEvery) || 0; }, function (v) { window.raidEvery = v; }));
        var xpOptions = [{ label: 'Off', value: 'off' }, { label: 'Best for my tier', value: 'auto' }, { label: 'One tier up', value: 'up' }];
        var heroTier = questHeroTier();
        var enterable = xpRegions(window.gigaSceneApi).filter(function (r) { return (typeof r.tier === 'number' ? r.tier : 0) <= heroTier; });
        enterable.sort(function (a, b) { return (b.tier || 0) - (a.tier || 0) || String(a.name).localeCompare(String(b.name)); });
        for (var xr = 0; xr < enterable.length; xr++) xpOptions.push({ label: enterable[xr].name + ' (T' + (enterable[xr].tier || 0) + ')', value: enterable[xr].uuid });
        var savedXp = window.xpRegion;
        if (savedXp && !xpOptions.some(function (o) { return o.value === savedXp; })) xpOptions.push({ label: String(savedXp), value: savedXp });
        wrap.appendChild(makeCycle('XP Region', 'Farm inside one region: travel there, patrol it, fight only mobs in it. Best for my tier follows the hero up; One tier up farms the tier above his (harder monsters, for Edge Fights)', xpOptions,
            function () { return window.xpRegion || 'off'; },
            function (v) { window.xpRegion = v; xpState = null; xpAutoPick = null; }));
        wrap.appendChild(makeToggle('Auto Exit', 'Flee and ignore enemies that hurt you more than you hurt them (not in arena PvP)', window.autoExit, function (checked) {
            window.autoExit = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Trust Win Chance', 'Auto Exit does not flee while the Win Chance model gives you at least the chance below (Battle Log: it fled from 15 of 664 fights the model rated 90%+)', window.trustWinChance, function (checked) {
            window.trustWinChance = checked;
            saveSettings();
        }));
        wrap.appendChild(makeCycle('Keep Fighting From', 'Win chance from which Trust Win Chance keeps fighting', [
            { label: '60%', value: 0.6 }, { label: '70%', value: 0.7 }, { label: '75%', value: 0.75 }, { label: '80%', value: 0.8 }, { label: '90%', value: 0.9 }
        ], function () { return Number(window.winChanceKeep) || 0.75; }, function (v) { window.winChanceKeep = v; }));
        wrap.appendChild(makeToggle('Run When Out Of Mana', 'Flee when the Slot 1 spell runs out of mana (off: attack instead)', window.runOutOfMana, function (checked) {
            window.runOutOfMana = checked;
            saveSettings();
        }));

        wrap.appendChild(sectionTitle('Automation'));
        wrap.appendChild(makeToggle('Auto Gather', 'Walk to nearby chests and open them (before Auto Battle)', window.autoGather, function (checked) {
            window.autoGather = checked;
            syncAutoGather();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Auto Fisher', 'Use Fishing Lines near water and catch fish until turned off', window.autoFisher, function (checked) {
            window.autoFisher = checked;
            syncAutoFisher();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Auto Rematch', 'Rematch in the Arena, or hold Hold to Battle again at the Arena of Blades', window.autoArena, function (checked) {
            window.autoArena = checked;
            syncAutoArena();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Auto Continue', 'Click Continue, Next and Open prompts and dismiss reward notifications', window.autoContinue, function (checked) {
            window.autoContinue = checked;
            syncAutoContinue();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Auto Heal', 'Refill HP and mana below 90% outside battle (Elixirs for mana when no mana potion is left)', window.autoRefresh, function (checked) {
            window.autoRefresh = checked;
            syncAutoHeal();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Heal Before Fights', 'With Auto Heal on, wait up to 20 s before the next fight while HP is under 60% or (skill as battle action) mana under 40%, so Auto Heal can drink first', window.healBeforeFights, function (checked) {
            window.healBeforeFights = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Use EXP Potions', 'While Auto Battle or Auto Quests runs, drink the strongest EXP potion held whenever no EXP potion boost is active', window.autoExpPotion, function (checked) {
            window.autoExpPotion = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Auto Junk', 'Mark weak spare gear as junk and sell all junk whenever a shop is open (keeps locked, equipped, ornate+, and spares for Quick Upgrade)', window.autoJunk, function (checked) {
            window.autoJunk = checked;
            syncAutoJunk();
            saveSettings();
        }));
        wrap.appendChild(makeCycle('Astral Tree', 'Spend Astralseeds on this Astral Tree branch (Any: nearest nodes first). The tree resets weekly', [
            { label: 'Off', value: 'off' },
            { label: 'Any branch', value: 'any' },
            { label: 'Wealth', value: 'Constellation of Wealth' },
            { label: 'Avarice', value: 'Constellation of Avarice' },
            { label: 'Power', value: 'Constellation of Power' },
            { label: 'Ascension', value: 'Constellation of Ascension' },
            { label: 'Rabbit', value: 'Constellation of the Rabbit' }
        ], function () { return window.astralBranch || 'off'; }, function (v) {
            // Spend only once the button has settled: cycling passes through other branches.
            window.astralBranch = v; upkeepNext.astral = Date.now() + ASTRAL_SETTLE_MS; syncUpkeep();
        }));
        wrap.appendChild(makeToggle('Claim Rewards', 'Claim finished goals, event rank rewards and full loot bags, discovery tier rewards and archpath rewards every 10 minutes', window.autoClaimRewards, function (checked) {
            window.autoClaimRewards = checked;
            upkeepNext.claim = 0;
            syncUpkeep();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Auto Class Upgrade', 'Buy the next class your current class leads to as soon as level and orns allow (then re-optimize gear)', window.autoClassUpgrade, function (checked) {
            window.autoClassUpgrade = checked;
            upkeepNext.job = 0;
            syncUpkeep();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Teleport to Monsters', 'Auto Battle teleports next to a monster or world raid out of reach instead of walking there (walking took half the time on the test hero)', window.teleportToMobs, function (checked) {
            window.teleportToMobs = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Prefer Level-Matched Monsters', 'Never fight monsters 40+ levels above you, and pass over ones 60+ levels below while a closer level is in reach (Battle Log: they paid a fraction of the XP per minute)', window.preferLevelMatched, function (checked) {
            window.preferLevelMatched = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Prefer Best Monsters', 'Among monsters in reach, fight the kinds that gave the most XP per minute so far, and avoid ones you lose to or flee from', window.preferBestMobs, function (checked) {
            window.preferBestMobs = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Recover When Stuck', 'With automation on and no movement or XP for 10 minutes: close game cards, and reload the game if still stuck 2 minutes later (at most every 20 minutes)', window.autoRecover, function (checked) {
            window.autoRecover = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Guild Quests', 'Take Adventurer\'s Guild kill quests of your tier and the tier below (not boss quests), turn in finished ones, drop ones stuck for 12 h; Auto Battle prefers their monsters and hunts them 10 minutes every hour', window.autoGuildQuests, function (checked) {
            window.autoGuildQuests = checked;
            upkeepNext.guild = 0;
            syncUpkeep();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Origin Town Builder', 'Build what the story asks for in your Origin Town (and free buildings): teleports there, builds, leaves. Gives Potion Refill its shop', window.autoBuildHome, function (checked) {
            window.autoBuildHome = checked;
            upkeepNext.build = 0;
            syncUpkeep();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Battle Dungeons', 'Run the highest-tier battle dungeon at or below your tier whenever one is available (one Skeleton Key each): teleports there, starts it, Auto Battle plays the fights. Waits while Auto Quests works. Auto Quests also does the story step Enter a dungeon', window.autoDungeon, function (checked) {
            window.autoDungeon = checked;
            syncDungeon();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Event Houses', 'During events, fill the stocking (or trick-or-treat) at every event house in view, once per house every 2 hours. Claim Rewards opens the full loot bag', window.autoEventHouses, function (checked) {
            window.autoEventHouses = checked;
            upkeepNext.houses = 0;
            syncUpkeep();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Develop Origin Town', 'Also build every useful building you can pay (gold, wood, stone, hide, runestone), Citadel first, then upgrade them (Citadel, Residence, Shop first), never spending the Gold Reserve. Claim Rewards takes the Citadel offering', window.autoDevelopHome, function (checked) {
            window.autoDevelopHome = checked;
            upkeepNext.build = 0;
            syncUpkeep();
            saveSettings();
        }));
        wrap.appendChild(makeCycle('Gold Reserve', 'Gold Develop Origin Town never spends', [
            { label: '0', value: 0 }, { label: '1M', value: 1000000 }, { label: '5M', value: 5000000 },
            { label: '10M', value: 10000000 }, { label: '25M', value: 25000000 }, { label: '50M', value: 50000000 },
            { label: '100M', value: 100000000 }
        ], function () { return Number(window.homeGoldReserve) || 0; }, function (v) { window.homeGoldReserve = v; }));
        wrap.appendChild(makeToggle('Auto Equip Best Gear', 'Press the game\'s Optimize after new gear from fights, chests and quest shop buys (at most every 30 s)', window.autoEquip, function (checked) {
            window.autoEquip = checked;
            syncAutoEquip();
            saveSettings();
        }));
        wrap.appendChild(sectionTitle('Upgrades'));
        wrap.appendChild(makeToggle('Auto Upgrade', 'Do the plan\'s steps by itself: whetstones, Blacksmith trips, wearing better gear; never below the gold reserve', window.autoUpgrade, function (checked) {
            window.autoUpgrade = checked;
            syncAutoUpgrade();
            saveSettings();
        }));
        wrap.appendChild(makeCycle('Daily Budget', 'Most gold Auto Upgrade spends in a day (dismantled spares count at their sale value)', [
            { label: '1M', value: 1000000 }, { label: '2M', value: 2000000 }, { label: '5M', value: 5000000 },
            { label: '10M', value: 10000000 }, { label: '25M', value: 25000000 }, { label: '50M', value: 50000000 },
            { label: '100M', value: 100000000 }
        ], function () { return Number(window.upgradeDailyBudget) || 0; }, function (v) { window.upgradeDailyBudget = v; }));
        wrap.appendChild(makeCycle('Check Every', 'How often Auto Upgrade looks at the plan (also after a level-up and when an upgrade is ready)', [
            { label: '1 h', value: 1 }, { label: '3 h', value: 3 }, { label: '6 h', value: 6 }, { label: '12 h', value: 12 }, { label: '24 h', value: 24 }
        ], function () { return Number(window.upgradeCheckHours) || 6; }, function (v) { window.upgradeCheckHours = v; }));
        wrap.appendChild(makeCycle('Paths Per Slot', 'How many items per slot Auto Upgrade upgrades at the same time (more spends the budget faster; each step must still be worth its cost)', [
            { label: '1', value: 1 }, { label: '2', value: 2 }, { label: '3', value: 3 }
        ], function () { return Number(window.upgradePerSlot) || 1; }, function (v) { window.upgradePerSlot = v; }));
        wrap.appendChild(makeCycle('Keep Whetstones', 'Whetstones of each kind Auto Upgrade leaves unused (0: use them all)', [
            { label: '0', value: 0 }, { label: '5', value: 5 }, { label: '10', value: 10 }, { label: '20', value: 20 }
        ], function () { return Number(window.upgradeKeepStones) || 0; }, function (v) { window.upgradeKeepStones = v; }));
        wrap.appendChild(makeToggle('Auto Dismantle', 'Dismantle weak spares for a planned step\'s missing material (never plan items, worn, locked or ornate+; at most ' + DISMANTLE_DAY_MAX + ' a day)', window.autoDismantle, function (checked) {
            window.autoDismantle = checked;
            saveSettings();
        }));
        wrap.appendChild(upgradeEl('p', autoUpgradeStatusText(Date.now()), 'giga-qh-hint'));
        var planBox = document.createElement('div');
        wrap.appendChild(planBox);
        renderUpgradePlan(planBox);
        wrap.appendChild(makeCycle('Auto Walk', 'Walk around the current position when idle', [
            { label: 'OFF', value: 0 },
            { label: '5sq radius', value: 1 },
            { label: '8sq radius', value: 2 },
            { label: 'Refresh pos', value: 3 }
        ], function () { return Number(window.autoWalk) || 0; }, function (v) {
            window.autoWalk = v;
            if (v !== 0 && ensureStartPosition()) notify('Auto Walk starting');
            syncAutoWalk();
        }));
        wrap.appendChild(makeCycle('Walk Frequency', 'How often Auto Walk moves you', [
            { label: '10s', value: 0 },
            { label: '20s', value: 1 },
            { label: 'After mobs', value: 2 }
        ], function () { return Number(window.walkFrequency) || 0; }, function (v) {
            window.walkFrequency = v;
            window.walkDelay = v === 1 ? 20000 : 10000;
            window.allowWalk = false;
        }));
        wrap.appendChild(makeCycle('Party Battle', 'When Auto Battle should start a party battle', [
            { label: 'Never', value: 0 },
            { label: 'Always', value: 1 },
            { label: 'Only', value: 2 }
        ], function () { return Number(window.partyBattleType) || 0; }, function (v) {
            window.partyBattleType = v;
            window.shouldPartyBattle = v > 0;
        }));
        return wrap;
    }

    function buildQuestsTab() {
        var wrap = document.createElement('div');
        wrap.appendChild(sectionTitle('Auto Quests'));
        wrap.appendChild(makeToggle('Auto Quests', 'Travel to quest regions and find and kill required mobs, collect quest items, talk to quest NPCs, take quests from NPCs met on the map, then turn in finished quests', window.autoQuest, function (checked) {
            window.autoQuest = checked;
            syncAutoQuests();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Teleport', 'Teleport between quest places (off: walk everywhere)', window.autoQuestTeleport, function (checked) {
            window.autoQuestTeleport = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Accept New Quests', 'In towns, take and turn in NPC quests and visit quest givers with new quests (NPCs met on the map are always visited)', window.autoQuestAccept, function (checked) {
            window.autoQuestAccept = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Buy Quest Items', 'Buy items a quest needs from a town shop that sells them (only the missing count)', window.autoQuestBuy, function (checked) {
            window.autoQuestBuy = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Town Tour When Idle', 'With nothing else to do, visit unlocked towns to find quests and note what their shops sell', window.autoQuestTour, function (checked) {
            window.autoQuestTour = checked;
            saveSettings();
        }));
        buildTownTourRows(wrap);
        return wrap;
    }

    function formatAge(at, now) {
        var hours = Math.floor((now - (at || 0)) / 3600000);
        if (hours < 1) return '<1h ago';
        if (hours < 48) return hours + 'h ago';
        return Math.floor(hours / 24) + 'd ago';
    }

    // One Item Finder row as text.
    function itemSourceLine(row, now) {
        var place = (row.shop || 'Shop') + ', ' + (row.townName || row.town || '?');
        if (row.kind === 'drop') return row.item + ' - dropped by ' + row.monster + (row.seeds ? ' (' + row.seeds + ')' : '');
        if (row.kind === 'recipe') {
            var needs = (row.requires || []).map(function (r) { return r.amount + ' ' + r.name; }).join(', ');
            return row.item + ' - ' + place + (needs ? ': needs ' + needs : '');
        }
        var where = row.kind === 'trader' ? 'trader near ' + row.x + ',' + row.y : place;
        return row.item + ' - ' + row.price + ' gold - ' + where + ' (' + formatAge(row.at, now) + ')';
    }

    var tourButtonEl = null, tourStatusEl = null;

    function refreshTourControls() {
        if (tourButtonEl) tourButtonEl.textContent = townTour ? 'Stop' : 'Start';
        if (tourStatusEl) tourStatusEl.textContent = allTownsTourStatus();
    }

    function buildTownTourRows(wrap) {
        wrap.appendChild(sectionTitle('Town Tour'));
        var btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'giga-qh-cycle';
        btn.addEventListener('click', function () {
            if (townTour) stopAllTownsTour('Town tour stopped');
            else startAllTownsTour();
            refreshTourControls();
        });
        wrap.appendChild(makeRow('Tour All Towns', 'Visit every town you can enter and note what its shops, Herbalist and traveling traders sell. Buys nothing.', btn));
        var status = document.createElement('p');
        status.className = 'giga-qh-hint';
        wrap.appendChild(status);
        tourButtonEl = btn;
        tourStatusEl = status;
        refreshTourControls();

        wrap.appendChild(sectionTitle('Item Finder'));
        var input = document.createElement('input');
        input.type = 'text';
        input.className = 'giga-qh-input';
        input.placeholder = 'Item name';
        // Typing must not reach the game's own keyboard controls.
        ['keydown', 'keyup', 'keypress'].forEach(function (ev) {
            input.addEventListener(ev, function (e) { e.stopPropagation(); });
        });
        wrap.appendChild(makeRow('Item Finder', 'Where an item is sold, crafted or dropped (from tours and the Codex)', input));
        var results = document.createElement('div');
        results.className = 'giga-qh-results';
        wrap.appendChild(results);
        var ITEM_FINDER_PREVIEW = 20;
        var render = function () {
            results.replaceChildren();
            var query = String(input.value || '').trim();
            var catalog = readStored(QUEST_SHOPS_KEY);
            var drops = readStored(QUEST_DROPS_KEY);
            var now = Date.now();
            var lines;
            if (query.length < 2) {
                // Before (or instead of) a search: what the database holds and a sample of it.
                lines = [catalogSummary(catalog, drops)];
                var sample = findItemSources(catalog, drops, '').slice(0, ITEM_FINDER_PREVIEW);
                for (var s = 0; s < sample.length; s++) lines.push(itemSourceLine(sample[s], now));
            } else {
                var rows = findItemSources(catalog, drops, query);
                lines = rows.length ? rows.map(function (r) { return itemSourceLine(r, now); })
                    : [catalog && catalog.shops && Object.keys(catalog.shops).length ? 'No known source for that item.' : 'Nothing known yet. Run Tour All Towns first.'];
            }
            for (var i = 0; i < lines.length; i++) {
                var line = document.createElement('div');
                line.textContent = lines[i];
                results.appendChild(line);
            }
        };
        input.addEventListener('input', render);
        render();
    }

    var REFILL_TIER_OPTIONS = [
        { label: 'OFF', value: 'off' },
        { label: 'Small', value: 'small' },
        { label: 'Large', value: 'large' },
        { label: 'Greater', value: 'greater' },
        { label: 'Super', value: 'super' },
        { label: 'X', value: 'x' }
    ];

    function buildRefillTab() {
        var wrap = document.createElement('div');
        wrap.appendChild(sectionTitle('Potion Refill'));
        wrap.appendChild(makeToggle('Auto Potion Refill', 'Buy chosen potions at the Origin Town Market when stock runs low (else at the nearest shop Tour All Towns found)', window.autoPotionRefill, function (checked) {
            window.autoPotionRefill = checked;
            syncAutoRefill();
            saveSettings();
        }));
        wrap.appendChild(sectionTitle('Health Potion'));
        wrap.appendChild(makeCycle('Health Potion', 'Tier to keep in stock', REFILL_TIER_OPTIONS, function () {
            return window.potionRefillHealth || 'off';
        }, function (v) { window.potionRefillHealth = v; }));
        wrap.appendChild(makeStepper('Health Refill Below', 'Refill when Health Potions fall below this count', function () {
            return Number(window.potionRefillHealthLow) || 0;
        }, function (v) { window.potionRefillHealthLow = v; }, 1, 1, 999, function (v) { return String(v); }));
        wrap.appendChild(makeStepper('Health Keep At', 'Buy up to this many Health Potions', function () {
            return Number(window.potionRefillHealthKeep) || 0;
        }, function (v) { window.potionRefillHealthKeep = v; }, 1, 1, 999, function (v) { return String(v); }));
        wrap.appendChild(sectionTitle('Mana Potion'));
        wrap.appendChild(makeCycle('Mana Potion', 'Tier to keep in stock', REFILL_TIER_OPTIONS, function () {
            return window.potionRefillMana || 'off';
        }, function (v) { window.potionRefillMana = v; }));
        wrap.appendChild(makeStepper('Mana Refill Below', 'Refill when Mana Potions fall below this count', function () {
            return Number(window.potionRefillManaLow) || 0;
        }, function (v) { window.potionRefillManaLow = v; }, 1, 1, 999, function (v) { return String(v); }));
        wrap.appendChild(makeStepper('Mana Keep At', 'Buy up to this many Mana Potions', function () {
            return Number(window.potionRefillManaKeep) || 0;
        }, function (v) { window.potionRefillManaKeep = v; }, 1, 1, 999, function (v) { return String(v); }));
        var hint = document.createElement('p');
        hint.className = 'giga-qh-hint';
        hint.textContent = 'Refill Below is the low-water mark that starts a trip; Keep At is the amount bought up to, limited by the Market stock and gold. If Keep At is lower than Refill Below, Refill Below becomes the target.';
        wrap.appendChild(hint);
        return wrap;
    }

    function buildFiltersTab() {
        var wrap = document.createElement('div');
        function refreshMobs() {
            questDoneNotified = false;
            var scene = window.gigaScene;
            if (scene && typeof scene.refreshMobBar === 'function') scene.refreshMobBar();
        }
        wrap.appendChild(sectionTitle('Monster Filters'));

        wrap.appendChild(makeCycle('Bosses', 'Only bosses excludes regular enemies from Auto Battle, even quest mobs', [
            { label: 'Show bosses', value: 0 },
            { label: 'Only bosses', value: 1 },
            { label: 'Hide bosses', value: 2 },
            { label: 'Always show', value: 3 }
        ], function () { return Number(window.onlyBosses) || 0; }, function (v) { window.onlyBosses = v; refreshMobs(); }));

        wrap.appendChild(makeCycle('Quest Mobs', 'How quest monsters are shown', [
            { label: 'Show all mobs', value: 0 },
            { label: 'Only quest', value: 1 },
            { label: 'Hide quest', value: 2 },
            { label: 'Always show', value: 3 }
        ], function () { return Number(window.onlyQuest) || 0; }, function (v) { window.onlyQuest = v; refreshMobs(); }));

        wrap.appendChild(makeToggle('Hide Berserk Mobs', 'Ignore berserk monsters in the mob bar', window.ignoreBerserk, function (checked) {
            window.ignoreBerserk = checked;
            refreshMobs();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Skip Arisen Mobs', 'Auto Battle never picks Arisen monsters (Battle Log: 0 of 9 beaten)', window.skipArisenMobs, function (checked) {
            window.skipArisenMobs = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Show Immune Mobs', 'Show monsters that are immune to melee', window.showImmuneMobs, function (checked) {
            window.showImmuneMobs = checked;
            window.mobsToIgnore = checked ? [] : (window.immuneMobs || []);
            refreshMobs();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Hide Mob Bar', 'Hide the right-side monster list completely', window.hideMobs, function (checked) {
            window.hideMobs = checked;
            refreshMobs();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Skip Losing Monsters', 'Never fight, hunt or take guild quests for a monster kind won under 20% of its last 5-10 fights at your tier (fled or lost); a tier-up or Retry gives it another chance', window.skipLosingMobs, function (checked) {
            window.skipLosingMobs = checked;
            saveSettings();
            renderTab();
        }));
        var losingList = losingMobs();
        if (window.skipLosingMobs && losingList.length) {
            losingList.forEach(function (m) {
                var row = document.createElement('div');
                row.className = 'giga-qh-results';
                row.textContent = m.name + ': won ' + m.wins + ' of last ' + m.recent + ' (' + m.flees + ' fled, ' + m.losses + ' lost) ';
                var retry = document.createElement('button');
                retry.type = 'button';
                retry.className = 'giga-qh-reset';
                retry.style.cssText = 'display:inline-block;width:auto;margin:0 0 0 .4rem;padding:.1rem .6rem;font-size:.65rem;';
                retry.textContent = 'Retry';
                retry.addEventListener('click', function () {
                    forgetMobStats(m.name);
                    notify(m.name + ' will be fought again');
                    renderTab();
                });
                row.appendChild(retry);
                wrap.appendChild(row);
            });
        }

        wrap.appendChild(makeStepper('Show Below Level', 'Include monsters this many levels below you', function () {
            return Number(window.minBelow) || 0;
        }, function (v) { window.minBelow = v; refreshMobs(); }, 5, 0, 100, function (v) { return v + ' lv'; }));
        wrap.appendChild(makeToggle('Deeper Waves', 'When XP Region (Best for my tier, One tier up) has cleared every region down to Show Below Level, the next wave also fights monsters ' +
            XP_DEPTH_STEP + ' levels further below (up to ' + XP_DEPTH_STEP * XP_DEPTH_MAX + ' more), highest first; back to the normal filter when regions refill', window.xpDeeperWaves, function (checked) {
            window.xpDeeperWaves = checked;
            if (!checked) setXpDepth(0);
            saveSettings();
        }));
        wrap.appendChild(makeStepper('Show Above Level', 'Include monsters this many levels above you', function () {
            return Number(window.maxAbove) || 0;
        }, function (v) { window.maxAbove = v; refreshMobs(); }, 5, 0, 100, function (v) { return v + ' lv'; }));

        var resetFilters = document.createElement('button');
        resetFilters.type = 'button';
        resetFilters.className = 'giga-qh-reset';
        resetFilters.textContent = 'Reset Filters';
        resetFilters.addEventListener('click', function () {
            window.minBelow = 0;
            window.maxAbove = 0;
            window.ignoreBerserk = true;
            window.mobsToIgnore = window.immuneMobs || [];
            window.showImmuneMobs = false;
            window.onlyBosses = 0;
            window.onlyQuest = 0;
            if (window.hideMobs) window.hideMobs = false;
            refreshMobs();
            saveSettings();
            renderTab();
            notify('Filters reset');
        });
        wrap.appendChild(resetFilters);

        wrap.appendChild(sectionTitle('Target Mobs'));
        var targets = battleTargets();
        var targetHint = document.createElement('p');
        targetHint.className = 'giga-qh-hint';
        var showTargetHint = function () {
            var now = battleTargets();
            var watch = Array.isArray(window.autoBattleWatchNames) ? window.autoBattleWatchNames : [];
            targetHint.textContent = (now.length
                ? 'Targeting: ' + now.map(function (t) { return t.name; }).join(', ')
                : 'Pick monsters for Auto Battle to fight. Only those are fought; when none are near it searches the regions they live in.') +
                (watch.length ? ' Watching for: ' + watch.join(', ') + '.' : '');
        };
        showTargetHint();
        wrap.appendChild(targetHint);
        // Search any monster: Codex matches to target, or a name to watch for until it shows up.
        var search = document.createElement('input');
        search.type = 'text';
        search.className = 'giga-qh-input';
        search.placeholder = 'Search any monster';
        ['keydown', 'keyup', 'keypress'].forEach(function (ev) {
            search.addEventListener(ev, function (e) { e.stopPropagation(); });
        });
        wrap.appendChild(makeRow('Find Monster', 'Type a name: target a Codex match, or watch for one you have not met yet', search));
        var found = document.createElement('div');
        wrap.appendChild(found);
        var searchTimer = null, searchRun = 0;
        var showFound = function (q, list) {
            found.replaceChildren();
            list.slice(0, 12).forEach(function (m) {
                var on = battleTargets().some(function (t) { return t.typeId === m.typeId; });
                found.appendChild(makeToggle(m.name, 'Codex: tier ' + (m.tier || '?') + (m.boss ? ', boss' : ''), on, function (checked) {
                    setBattleTarget(m.typeId, m.name, checked);
                    saveSettings();
                    showTargetHint();
                }));
            });
            var watch = document.createElement('button');
            watch.type = 'button';
            watch.className = 'giga-qh-reset';
            watch.textContent = 'Watch for "' + q + '"';
            watch.addEventListener('click', function () {
                var names = Array.isArray(window.autoBattleWatchNames) ? window.autoBattleWatchNames.slice() : [];
                if (names.map(function (n) { return n.toLowerCase(); }).indexOf(q.toLowerCase()) === -1) names.push(q);
                window.autoBattleWatchNames = names;
                saveSettings();
                showTargetHint();
                notify('Watching for ' + q + ': targeted as soon as it is on the map');
            });
            if (!list.length) {
                var none = document.createElement('p');
                none.className = 'giga-qh-hint';
                none.textContent = 'Not in your Codex (not met yet). Watch for it to fight it when it shows up.';
                found.appendChild(none);
            }
            found.appendChild(watch);
        };
        search.addEventListener('input', function () {
            if (searchTimer) clearTimeout(searchTimer);
            var q = String(search.value || '').trim();
            if (q.length < 2) { found.replaceChildren(); return; }
            searchTimer = setTimeout(function () {
                var run = ++searchRun;
                monsterSearch(q).then(function (list) { if (run === searchRun) showFound(q, list); });
            }, 400);
        });
        if (Array.isArray(window.autoBattleWatchNames) && window.autoBattleWatchNames.length) {
            var stopWatch = document.createElement('button');
            stopWatch.type = 'button';
            stopWatch.className = 'giga-qh-reset';
            stopWatch.textContent = 'Stop Watching';
            stopWatch.addEventListener('click', function () {
                window.autoBattleWatchNames = [];
                saveSettings();
                renderTab();
            });
            wrap.appendChild(stopWatch);
        }
        var listed = {};
        var addTargetRow = function (typeId, name, selected) {
            if (!typeId || listed[typeId]) return;
            listed[typeId] = true;
            wrap.appendChild(makeToggle(name || typeId, selected ? 'Targeted' : 'On the map now', selected, function (checked) {
                setBattleTarget(typeId, name, checked);
                saveSettings();
                renderTab();
            }));
        };
        for (var ti = 0; ti < targets.length; ti++) addTargetRow(targets[ti].typeId, targets[ti].name, true);
        var mapApi = window.gigaSceneApi;
        var mapMobs = mapApi && typeof mapApi.mobs === 'function' ? (mapApi.mobs() || []).slice() : [];
        mapMobs.sort(function (a, b) { return String(a && a.name).localeCompare(String(b && b.name)); });
        for (var mi = 0; mi < mapMobs.length; mi++) if (mapMobs[mi]) addTargetRow(mapMobs[mi].type_id, mapMobs[mi].name, false);
        var clearTargets = document.createElement('button');
        clearTargets.type = 'button';
        clearTargets.className = 'giga-qh-reset';
        clearTargets.textContent = 'Clear Targets';
        clearTargets.addEventListener('click', function () {
            window.autoBattleTargets = [];
            endBattleHunt();
            saveSettings();
            renderTab();
            notify('Targets cleared');
        });
        wrap.appendChild(clearTargets);

        wrap.appendChild(sectionTitle('Display'));
        wrap.appendChild(makeStepper('Zoom', 'Scale the game interface', function () {
            return Number(window.currentZoom) || 1;
        }, function (v) {
            window.currentZoom = v;
            if (document.body) document.body.style.zoom = v;
        }, 0.1, 0.6, 1.4, function (v) { return Math.round(v * 100) + '%'; }));

        wrap.appendChild(sectionTitle('Session'));
        var stats = document.createElement('div');
        stats.className = 'giga-qh-stat-grid';
        stats.innerHTML =
            '<div class="giga-qh-stat"><span>Experience</span><strong id="giga-stat-exp">0</strong></div>' +
            '<div class="giga-qh-stat"><span>Gold</span><strong id="giga-stat-gold">0</strong></div>' +
            '<div class="giga-qh-stat"><span>Orns</span><strong id="giga-stat-orns">0</strong></div>' +
            '<div class="giga-qh-stat"><span>Session</span><strong id="giga-stat-time">0m</strong></div>' +
            '<div class="giga-qh-stat"><span>XP / hour</span><strong id="giga-stat-xph">0</strong></div>' +
            '<div class="giga-qh-stat"><span>Gold / hour</span><strong id="giga-stat-goldh">0</strong></div>' +
            '<div class="giga-qh-stat"><span>Orns / hour</span><strong id="giga-stat-ornsh">0</strong></div>' +
            '<div class="giga-qh-stat"><span>Refill trips</span><strong id="giga-stat-refills">0</strong></div>' +
            '<div class="giga-qh-stat"><span>Fights</span><strong id="giga-stat-fights">0</strong></div>' +
            '<div class="giga-qh-stat"><span>Guild quests done</span><strong id="giga-stat-quests">0</strong></div>';
        wrap.appendChild(stats);
        var best = document.createElement('div');
        best.className = 'giga-qh-results';
        best.id = 'giga-stat-best';
        wrap.appendChild(best);
        updateStats();
        var resetStats = document.createElement('button');
        resetStats.type = 'button';
        resetStats.className = 'giga-qh-reset';
        resetStats.textContent = 'Reset Statistics';
        resetStats.addEventListener('click', function () {
            window.totalExperience = 0;
            window.totalGold = 0;
            window.totalOrns = 0;
            window.sessionStarted = Date.now();
            window.gigaSessionStats = { fights: 0, wins: 0, flees: 0, losses: 0, refills: 0, quests: 0 };
            sessionXpStart = null;
            updateStats();
        });
        wrap.appendChild(resetStats);

        wrap.appendChild(sectionTitle('Battle Log'));
        wrap.appendChild(makeToggle('Show Win Chance', 'During a fight, show the chance to win from here (a model trained on ' + ((FIGHT_MODEL && FIGHT_MODEL.trained_on) || 0) + ' logged fights; one foe, not raids or arena)', window.showWinChance, function (checked) {
            window.showWinChance = checked;
            updateWinChance();
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Record Battles', 'Note every fight: time, your stats and gear, each monster\'s stats, every hit, turns, outcome, XP, gold, orns and drops (on this device only)', window.recordBattles, function (checked) {
            window.recordBattles = checked;
            saveSettings();
        }));
        wrap.appendChild(makeToggle('Edge Fights', 'For a test hero: Auto Battle picks monsters Win Chance rates 35-85% before the fight and fights them to the end (no Auto Exit), so the Battle Log gets the close fights and losses the model learns most from. Costs deaths and XP: keep it off on your main hero', window.edgeFights, function (checked) {
            window.edgeFights = checked;
            saveSettings();
        }));
        var logInfo = document.createElement('p');
        logInfo.className = 'giga-qh-hint';
        logInfo.textContent = 'Counting...';
        wrap.appendChild(logInfo);
        battleLogSummary().then(function (s) {
            logInfo.textContent = s.count + ' fights logged' + (s.count && s.first != null ? ', the first ' + Math.round((Date.now() - s.first) / 3600000) + ' h ago' : '');
        });
        var logButton = function (label, fn) {
            var b = document.createElement('button');
            b.type = 'button';
            b.className = 'giga-qh-reset';
            b.textContent = label;
            b.addEventListener('click', fn);
            wrap.appendChild(b);
            return b;
        };
        // Send To Server: the player's own receiver (tools/aethric-log-server) on the home network.
        var serverInput = document.createElement('input');
        serverInput.type = 'text';
        serverInput.className = 'giga-qh-input';
        serverInput.placeholder = 'https://your-server/aethric-log/';
        serverInput.value = window.battleLogServer || '';
        ['keydown', 'keyup', 'keypress'].forEach(function (ev) {
            serverInput.addEventListener(ev, function (e) { e.stopPropagation(); });
        });
        var sendInfo = document.createElement('p');
        sendInfo.className = 'giga-qh-hint';
        sendInfo.textContent = battleLogSendStatus();
        var sendNow = function () {
            logSend.nextAt = 0;
            sendBattleLog(Date.now());
            setTimeout(function () { sendInfo.textContent = battleLogSendStatus(); }, 3000);
        };
        serverInput.addEventListener('change', function () {
            window.battleLogServer = String(serverInput.value || '').trim();
            saveSettings();
            battleLogServerChanged();
            sendInfo.textContent = battleLogSendStatus();
            sendNow();
        });
        wrap.appendChild(makeRow('Send To Server', 'Send new fights every 5 minutes to your own receiver on the home network (the whole log the first time). Empty: off. Only fight rows are sent, never your login', serverInput));
        wrap.appendChild(sendInfo);
        logButton('Send Now', sendNow);
        var download = function (name, text, mime) {
            try {
                var url = URL.createObjectURL(new Blob([text], { type: mime }));
                var a = document.createElement('a');
                a.href = url;
                a.download = name;
                document.body.appendChild(a);
                a.click();
                a.remove();
                setTimeout(function () { URL.revokeObjectURL(url); }, 10000);
            } catch (e) { notify('Download failed: ' + e.message); }
        };
        // Copy in parts (the phone app cannot download files; long pastes get cut off).
        wrap.appendChild(makeCycle('Copy What', 'New since last copy: only fights not copied before', [
            { label: 'New since last copy', value: 'new' }, { label: 'Everything', value: 'all' }
        ], function () { return window.battleCopyWhat; }, function (v) { window.battleCopyWhat = v; resetCopy(); }));
        wrap.appendChild(makeCycle('Copy As', 'Compressed is about 10x smaller (paste it as it is; the training script unpacks it)', [
            { label: 'Compressed', value: 'gz' }, { label: 'CSV', value: 'csv' }, { label: 'JSON', value: 'json' }
        ], function () { return window.battleCopyAs; }, function (v) { window.battleCopyAs = v; resetCopy(); }));
        wrap.appendChild(makeCycle('Part Size', 'Characters per copied part (a chat message holds about 18,000)', [
            { label: '18,000 (chat)', value: 18000 }, { label: '100,000', value: 100000 }, { label: 'Everything at once', value: 1e9 }
        ], function () { return Number(window.battleCopySize) || 18000; }, function (v) { window.battleCopySize = v; resetCopy(); }));
        var copyInfo = document.createElement('p');
        copyInfo.className = 'giga-qh-hint';
        var copyState = null; // { parts, rows, next }
        var copyBtn = logButton('Prepare Copy', function () {
            if (!copyState) {
                copyBtn.textContent = 'Preparing...';
                battleLogAll().then(function (all) {
                    var rows = battlesToCopy(all, window.battleCopyWhat);
                    if (!rows.length) { copyBtn.textContent = 'Prepare Copy'; copyInfo.textContent = 'No new fights since the last copy.'; return; }
                    return battleExportParts(rows, window.battleCopyAs, window.battleCopySize).then(function (parts) {
                        copyState = { parts: parts, rows: rows, next: 0 };
                        copyInfo.textContent = rows.length + ' fights in ' + parts.length + ' part' + (parts.length === 1 ? '' : 's') + '. Copy each part and paste it before copying the next.';
                        copyBtn.textContent = 'Copy part 1 of ' + parts.length;
                    });
                }).catch(function (e) { resetCopy(); notify('Copy failed: ' + (e && e.message)); });
                return;
            }
            var k = copyState.next;
            copyText(copyState.parts[k], function () {
                copyState.next++;
                if (copyState.next >= copyState.parts.length) {
                    if (window.battleCopyWhat === 'new') markBattlesCopied(copyState.rows);
                    notify('Copied the last part (' + copyState.parts.length + ' of ' + copyState.parts.length + ')');
                    copyInfo.textContent = copyState.rows.length + ' fights copied.';
                    copyState = null;
                    copyBtn.textContent = 'Prepare Copy';
                    return;
                }
                notify('Copied part ' + (k + 1) + ' of ' + copyState.parts.length);
                copyBtn.textContent = 'Copy part ' + (copyState.next + 1) + ' of ' + copyState.parts.length;
            }, function () { notify('Copy is not allowed here'); });
        });
        wrap.appendChild(copyInfo);
        function resetCopy() { copyState = null; copyBtn.textContent = 'Prepare Copy'; copyInfo.textContent = ''; }
        logButton('Download CSV', function () { battleLogCsv().then(function (csv) { download('aethric-battles.csv', csv, 'text/csv'); }); });
        logButton('Download JSON', function () {
            battleLogAll().then(function (rows) { download('aethric-battles.json', JSON.stringify(rows), 'application/json'); });
        });
        var clearArmed = false;
        var clearBtn = logButton('Clear Battle Log', function () {
            if (!clearArmed) { clearArmed = true; clearBtn.textContent = 'Tap again to delete the log'; return; }
            battleLogClear().then(function () { notify('Battle log cleared'); renderTab(); });
        });
        return wrap;
    }

    function formatNumber(v) {
        v = Number(v) || 0;
        try { return v.toLocaleString(); } catch (e) { return String(v); }
    }

    function updateStats() {
        var expEl = document.getElementById('giga-stat-exp');
        if (!expEl) return;
        var gold = document.getElementById('giga-stat-gold');
        var orns = document.getElementById('giga-stat-orns');
        var time = document.getElementById('giga-stat-time');
        window.totalExperience = sessionXp();
        if (expEl) expEl.textContent = formatNumber(window.totalExperience);
        if (gold) gold.textContent = formatNumber(window.totalGold);
        if (orns) orns.textContent = formatNumber(window.totalOrns);
        if (time) {
            var seconds = Math.max(0, Math.floor((Date.now() - (window.sessionStarted || Date.now())) / 1000));
            var hours = Math.floor(seconds / 3600);
            var minutes = Math.floor((seconds % 3600) / 60);
            time.textContent = hours > 0 ? hours + 'h ' + minutes + 'm' : minutes + 'm';
        }
        var hoursRun = Math.max(1 / 60, (Date.now() - (window.sessionStarted || Date.now())) / 3600000);
        var set = function (id, v) { var el = document.getElementById(id); if (el) el.textContent = v; };
        set('giga-stat-xph', formatNumber(Math.round((Number(window.totalExperience) || 0) / hoursRun)));
        set('giga-stat-goldh', formatNumber(Math.round((Number(window.totalGold) || 0) / hoursRun)));
        set('giga-stat-ornsh', formatNumber(Math.round((Number(window.totalOrns) || 0) / hoursRun)));
        var ss = window.gigaSessionStats || {};
        set('giga-stat-refills', formatNumber(ss.refills || 0));
        set('giga-stat-quests', formatNumber(ss.quests || 0));
        set('giga-stat-fights', (ss.fights || 0) + ' (' + (ss.wins || 0) + ' won, ' + (ss.flees || 0) + ' fled, ' + (ss.losses || 0) + ' lost)');
        var bestEl = document.getElementById('giga-stat-best');
        if (bestEl) {
            var all = readStored(MOB_STATS_KEY) || {};
            var rows = Object.keys(all).filter(function (n) { return all[n].fights >= 1; })
                .sort(function (a, b) { return mobScore(all[b]) - mobScore(all[a]); }).slice(0, 5)
                .map(function (n) { return n + ': ' + formatNumber(mobScore(all[n])) + ' XP/min of fighting, ' + Math.round(100 * all[n].wins / all[n].fights) + '% won'; });
            bestEl.textContent = rows.length ? 'Best monsters: ' + rows.join(' · ') : '';
        }
    }

    function renderTab() {
        if (!bodyEl) return;
        bodyEl.replaceChildren();
        var content;
        if (currentTab === 'teleport') content = buildTeleportTab();
        else if (currentTab === 'automation') content = buildAutomationTab();
        else if (currentTab === 'quests') content = buildQuestsTab();
        else if (currentTab === 'refill') content = buildRefillTab();
        else if (currentTab === 'filters') content = buildFiltersTab();
        else content = buildHacksTab();
        bodyEl.appendChild(content);
        if (tabsEl) {
            Array.prototype.forEach.call(tabsEl.children, function (btn) {
                btn.classList.toggle('active', btn._tab === currentTab);
            });
        }
        if (currentTab === 'filters') updateStats();
    }

    function buildUI() {
        injectStyles();
        var outer = document.createElement('div');
        outer.className = 'itembag-outer inventory giga-qh-outer';
        outer.id = 'giga-quickhacks-overlay';

        var inner = document.createElement('div');
        inner.className = 'itembag-inner giga-qh-inner';

        var heading = document.createElement('div');
        heading.className = 'itembag-heading giga-qh-heading';
        var h2 = document.createElement('h2');
        h2.textContent = 'Quick Hacks';
        var closeBtn = document.createElement('div');
        closeBtn.className = 'giga-qh-close';
        closeBtn.textContent = '\u2715';
        closeBtn.addEventListener('click', function () { window.gigaQuickhacksOpen = false; });
        heading.appendChild(h2);
        heading.appendChild(closeBtn);

        tabsEl = document.createElement('div');
        tabsEl.className = 'giga-qh-tabs';
        [['teleport', 'Teleport'], ['hacks', 'Hacks'], ['automation', 'Automation'], ['quests', 'Quests'], ['refill', 'Refill'], ['filters', 'Filters']].forEach(function (entry) {
            var btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'giga-qh-tab';
            btn.textContent = entry[1];
            btn._tab = entry[0];
            btn.addEventListener('click', function () {
                currentTab = entry[0];
                renderTab();
            });
            tabsEl.appendChild(btn);
        });

        bodyEl = document.createElement('div');
        bodyEl.className = 'itembag-inner-inner giga-qh-body';

        inner.appendChild(heading);
        inner.appendChild(tabsEl);
        inner.appendChild(bodyEl);
        outer.appendChild(inner);

        outer.addEventListener('click', function (evt) {
            if (evt.target === outer) window.gigaQuickhacksOpen = false;
        });

        return outer;
    }

    function openMenu() {
        if (!rootEl) {
            rootEl = buildUI();
            document.body.appendChild(rootEl);
        } else if (!rootEl.isConnected) {
            document.body.appendChild(rootEl);
        }
        rootEl.style.display = 'flex';
        renderTab();
        if (statsTimer) clearInterval(statsTimer);
        statsTimer = setInterval(function () {
            if (window.gigaQuickhacksOpen) { updateStats(); refreshTourControls(); }
        }, 1000);
    }

    function closeMenu() {
        if (rootEl) rootEl.style.display = 'none';
        if (statsTimer) { clearInterval(statsTimer); statsTimer = null; }
    }

    (function setupWatcher() {
        var internal = !!window.gigaQuickhacksOpen;
        function applyState(value) {
            internal = !!value;
            if (internal) openMenu(); else closeMenu();
        }
        try {
            Object.defineProperty(window, 'gigaQuickhacksOpen', {
                configurable: true,
                enumerable: true,
                get: function () { return internal; },
                set: function (value) {
                    value = !!value;
                    if (value !== internal) applyState(value);
                    else internal = value;
                }
            });
        } catch (e) {
            setInterval(function () {
                if (!!window.gigaQuickhacksOpen !== internal) applyState(window.gigaQuickhacksOpen);
            }, 200);
        }
        if (internal) applyState(true);
    })();

    window.openGigaQuickHacks = function () { window.gigaQuickhacksOpen = true; };
    window.closeGigaQuickHacks = function () { window.gigaQuickhacksOpen = false; };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () {
            ensureFab();
            syncAllLoops();
        });
    } else {
        ensureFab();
        syncAllLoops();
    }
})();