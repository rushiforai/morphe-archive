// Per-chat state: turn counters, which packs and entries are on, cooldowns, and logs. Everything is
// keyed by chat key ("chat:<id>") and kept where the userscript keeps it, so a backup carries it:
// counters and active packs under its localStorage keys (store.values), the rest in the settings.
import type { Store } from '../store/store.ts';
import type { ChatMap, ExtLogItem, InjLogItem, LoreEntry, RefLogItem } from '../types.ts';
import { cloneJson } from '../util.ts';

const ACTIVE_PACKS = 'lore-active-packs-v1';
const TURN_COUNTERS = 'lore-turn-counters';
const LAST_MENTION = 'lore-last-mention';
const MAX_EXT_LOGS = 30;
const MAX_INJ_LOGS = 100;
const MAX_REF_LOGS = 50;

export interface ChatState {
  turn(chatKey: string): number;
  incrementTurn(chatKey: string): number;
  setTurn(chatKey: string, turn: number): void;
  /** Records that the entry was injected at the chat's current turn. */
  recordMention(chatKey: string, entryId: number): void;
  /** Per entry ID, the turn the entry was last injected at. */
  lastMentions(chatKey: string): Record<string, number>;
  /** Per entry ID, the turn the entry was last injected at, for the entries on cooldown. */
  cooldownMap(chatKey: string): Partial<Record<string, number>>;
  setCooldown(chatKey: string, entryId: number, turn: number): void;
  /** Forgets when one entry was last injected in the chat, so its cooldown and its decay start over. */
  forgetEntry(chatKey: string, entryId: number): void;
  /** Forgets the chat's turn count and when each entry was last injected in it. */
  forgetChat(chatKey: string): void;
  activePacks(chatKey: string): Array<string>;
  disabledEntries(chatKey: string): Array<number>;
  isEntryEnabled(chatKey: string, entry: LoreEntry): boolean;
  /** Turns a pack on or off for the chat. Turning it on also re-enables its entries. */
  setPackEnabled(chatKey: string, packName: string, enabled: boolean): void;
  setEntryEnabled(chatKey: string, entry: LoreEntry, enabled: boolean): void;
  extLog(chatKey: string): Array<ExtLogItem>;
  addExtLog(chatKey: string, item: ExtLogItem): void;
  clearExtLog(chatKey: string): void;
  injLog(chatKey: string): Array<InjLogItem>;
  addInjLog(chatKey: string, item: InjLogItem): void;
  clearInjLog(chatKey: string): void;
  refLog(chatKey: string): Array<RefLogItem>;
  addRefLog(chatKey: string, item: RefLogItem): void;
  clearRefLog(chatKey: string): void;
  /** The pack that extraction writes to for this chat, named after the chat on first use. */
  autoExtPack(chatKey: string, chatTitle: () => Promise<string>): Promise<string>;
  /** The name a new pack for this chat gets: its title, numbered past names other chats or packs have. */
  defaultPackName(chatKey: string, chatTitle: () => Promise<string>): Promise<string>;
  setAutoExtPack(chatKey: string, packName: string): void;
}

const packList = (list: Array<string> | undefined) =>
  Array.from(new Set((list || []).filter(Boolean)));

const hasOwn = (object: object, key: string) => Object.prototype.hasOwnProperty.call(object, key);

export function createChatState(store: Store): ChatState {
  const { settings, values, db } = store;
  const config = () => settings.config;
  const activeMap = () => values.get<ChatMap<Array<string>>>(ACTIVE_PACKS, {});
  const turnMap = () => values.get<ChatMap<number>>(TURN_COUNTERS, {});
  const mentionMap = () => values.get<ChatMap<Record<string, number>>>(LAST_MENTION, {});
  const turn = (chatKey: string) => turnMap()[chatKey] || 0;

  /**
   * Keys the userscript stored this chat's state under before it used chat keys: page paths, which
   * contain the chat ID. A backup from an old userscript version can still hold them.
   */
  function legacyKeys(chatKey: string, map: object): Array<string> {
    const chatId = chatKey.startsWith('chat:') ? chatKey.slice(5) : '';
    return chatId ? Object.keys(map).filter((key) => key !== chatKey && key.includes(chatId)) : [];
  }

  function writeActivePacks(chatKey: string, list: Array<string> | undefined): Array<string> {
    const normalized = packList(list);
    values.set(ACTIVE_PACKS, { ...activeMap(), [chatKey]: normalized });
    return normalized;
  }

  /** Moves a chat's value in a settings map from a legacy key to its chat key. */
  function adoptLegacy(map: ChatMap<Array<string> | Array<number>>, chatKey: string): void {
    if (map[chatKey] !== undefined) {
      return;
    }
    const legacy = legacyKeys(chatKey, map).find((key) => map[key]?.length);
    if (!legacy) {
      return;
    }
    map[chatKey] = cloneJson(map[legacy]);
    settings.save();
  }

  function activePacks(chatKey: string): Array<string> {
    const active = activeMap();
    if (hasOwn(active, chatKey)) {
      return packList(active[chatKey]);
    }
    const legacy = legacyKeys(chatKey, active)[0];
    if (legacy) {
      const migrated = writeActivePacks(chatKey, active[legacy]);
      config().urlPacks[chatKey] = migrated;
      settings.save();
      return migrated;
    }
    adoptLegacy(config().urlPacks, chatKey);
    adoptLegacy(config().urlDisabledEntries, chatKey);
    const fromSettings = packList(config().urlPacks[chatKey]);
    if (fromSettings.length) {
      writeActivePacks(chatKey, fromSettings);
    }
    return fromSettings;
  }

  function disabledEntries(chatKey: string): Array<number> {
    adoptLegacy(config().urlDisabledEntries, chatKey);
    return Array.from(new Set(config().urlDisabledEntries[chatKey]));
  }

  function setEnabled(
    chatKey: string,
    change: (
      packs: Array<string>,
      disabled: Array<number>,
    ) => { packs: Array<string>; disabled: Array<number> },
  ): void {
    const result = change(activePacks(chatKey), disabledEntries(chatKey));
    config().urlPacks[chatKey] = writeActivePacks(chatKey, result.packs);
    config().urlDisabledEntries[chatKey] = result.disabled;
    settings.save();
  }

  /** Puts the item first in the chat's log, which keeps its newest `max`. */
  function addLog<T>(map: ChatMap<Array<T>>, chatKey: string, item: T, max: number): void {
    map[chatKey] = [item, ...(map[chatKey] || [])].slice(0, max);
    settings.save();
  }

  async function defaultPackName(
    chatKey: string,
    chatTitle: () => Promise<string>,
  ): Promise<string> {
    let baseName = '자동추출';
    try {
      baseName = (await chatTitle()) || baseName;
    } catch {
      // Without the chat's title the default name does.
    }
    // Another chat with the same title must not share the pack.
    const map = config().urlAutoExtPacks;
    const taken = new Set(
      Object.keys(map)
        .filter((key) => key !== chatKey)
        .map((key) => map[key]),
    );
    let name = baseName;
    for (let n = 2; db.packs.get(name) || taken.has(name); n++) {
      name = `${baseName} ${n}`;
    }
    return name;
  }

  return {
    turn,
    incrementTurn(chatKey) {
      const next = turn(chatKey) + 1;
      values.set(TURN_COUNTERS, { ...turnMap(), [chatKey]: next });
      return next;
    },
    setTurn(chatKey, value) {
      values.set(TURN_COUNTERS, { ...turnMap(), [chatKey]: value });
    },

    recordMention(chatKey, entryId) {
      const all = mentionMap();
      values.set(LAST_MENTION, {
        ...all,
        [chatKey]: { ...all[chatKey], [entryId]: turn(chatKey) },
      });
    },
    lastMentions: (chatKey) => mentionMap()[chatKey] || {},

    cooldownMap: (chatKey) => config().urlCooldownMaps[chatKey] || {},
    setCooldown(chatKey, entryId, value) {
      const map = config().urlCooldownMaps;
      map[chatKey] = { ...map[chatKey], [entryId]: value };
      settings.save();
    },

    forgetEntry(chatKey, entryId) {
      const cooldowns = config().urlCooldownMaps[chatKey];
      if (cooldowns && hasOwn(cooldowns, String(entryId))) {
        delete cooldowns[entryId];
        settings.save();
      }
      const all = mentionMap();
      if (all[chatKey] && hasOwn(all[chatKey], String(entryId))) {
        const { [String(entryId)]: _forgotten, ...rest } = all[chatKey];
        values.set(LAST_MENTION, { ...all, [chatKey]: rest });
      }
    },
    forgetChat(chatKey) {
      delete config().urlCooldownMaps[chatKey];
      settings.save();
      const { [chatKey]: _mentions, ...mentions } = mentionMap();
      values.set(LAST_MENTION, mentions);
      const { [chatKey]: _turn, ...turns } = turnMap();
      values.set(TURN_COUNTERS, turns);
    },

    activePacks,
    disabledEntries,
    isEntryEnabled: (chatKey, entry) =>
      activePacks(chatKey).includes(entry.packName) && !disabledEntries(chatKey).includes(entry.id),
    setPackEnabled(chatKey, packName, enabled) {
      setEnabled(chatKey, (packs, disabled) => {
        if (!enabled) {
          return { packs: packs.filter((name) => name !== packName), disabled };
        }
        const ids = new Set(
          db.entries.filter((entry) => entry.packName === packName).map((entry) => entry.id),
        );
        return { packs: packs.concat(packName), disabled: disabled.filter((id) => !ids.has(id)) };
      });
    },
    setEntryEnabled(chatKey, entry, enabled) {
      setEnabled(chatKey, (packs, disabled) =>
        enabled
          ? {
              packs: packs.concat(entry.packName),
              disabled: disabled.filter((id) => id !== entry.id),
            }
          : { packs, disabled: disabled.concat(entry.id) },
      );
    },

    extLog: (chatKey) => config().urlExtLogs[chatKey] || [],
    addExtLog: (chatKey, item) => addLog(config().urlExtLogs, chatKey, item, MAX_EXT_LOGS),
    clearExtLog(chatKey) {
      config().urlExtLogs[chatKey] = [];
      settings.save();
    },
    injLog: (chatKey) => config().urlInjLogs[chatKey] || [],
    addInjLog: (chatKey, item) => addLog(config().urlInjLogs, chatKey, item, MAX_INJ_LOGS),
    clearInjLog(chatKey) {
      config().urlInjLogs[chatKey] = [];
      settings.save();
    },
    refLog: (chatKey) => config().urlRefinerLogs[chatKey] || [],
    addRefLog: (chatKey, item) => addLog(config().urlRefinerLogs, chatKey, item, MAX_REF_LOGS),
    clearRefLog(chatKey) {
      config().urlRefinerLogs[chatKey] = [];
      settings.save();
    },

    async autoExtPack(chatKey, chatTitle) {
      const map = config().urlAutoExtPacks;
      const known =
        map[chatKey] ||
        legacyKeys(chatKey, map)
          .map((key) => map[key])
          .find(Boolean);
      if (known) {
        if (map[chatKey] !== known) {
          map[chatKey] = known;
          settings.save();
        }
        return known;
      }
      const name = await defaultPackName(chatKey, chatTitle);
      map[chatKey] = name;
      settings.save();
      return name;
    },
    defaultPackName,
    setAutoExtPack(chatKey, packName) {
      config().urlAutoExtPacks[chatKey] = packName;
      settings.save();
    },
  };
}
