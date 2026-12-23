// 활동 > 현재 대화 상태: what the injector remembers of one chat between sends, which decides when
// an entry may go in again, and forgetting it. Follows the userscript's session screen.
import { calcReinjectionScore, inferEntryEntities } from '../core/memory.ts';
import type { Store } from '../store/store.ts';
import type { ChatState } from './chat-state.ts';

/** Where one entry stands in a chat. */
export interface SessionRow {
  id: number;
  name: string;
  type: string;
  packName: string;
  /** Turns until the entry may be injected again; 0 when it may. */
  cooldownLeft: number;
  /** Turns since the entry was last injected, or since the chat began for one that never was. */
  turnsSince: number;
  /** How much the entry needs injecting again, 0 to 1. Always 0 with decay off. */
  score: number;
  /** The turn the entry's event happened at, or 0. */
  eventTurn: number;
  /** Turns since that event, or null without one. */
  gap: number | null;
  entities: Array<string>;
}

/**
 * The entries in use in the chat that have a cooldown, a score, or turns behind them, the one that
 * most needs injecting again first.
 */
export function sessionRows(store: Store, state: ChatState, chatKey: string): Array<SessionRow> {
  const config = store.settings.config;
  const turn = state.turn(chatKey);
  const cooldowns = state.cooldownMap(chatKey);
  const mentions = state.lastMentions(chatKey);
  const rows: Array<SessionRow> = [];
  store.db.entries.all().forEach((entry) => {
    if (!state.isEntryEnabled(chatKey, entry)) {
      return;
    }
    const lastInjected = cooldowns[entry.id];
    const cooldownLeft =
      lastInjected === undefined ? 0 : Math.max(0, config.cooldownTurns - (turn - lastInjected));
    const turnsSince = turn - (mentions[entry.id] || 0);
    const score = config.decayEnabled ? calcReinjectionScore(turnsSince, entry.type, config) : 0;
    if (cooldownLeft <= 0 && score <= 0.1 && turnsSince <= 0) {
      return;
    }
    const eventTurn = entry.eventTurn || entry.timeline?.eventTurn || entry.createdTurn || 0;
    rows.push({
      id: entry.id,
      name: entry.name,
      type: entry.type,
      packName: entry.packName,
      cooldownLeft,
      turnsSince,
      score,
      eventTurn,
      gap: eventTurn ? Math.max(0, turn - eventTurn) : null,
      entities: inferEntryEntities(entry).slice(0, 4),
    });
  });
  return rows.sort((a, b) => b.score - a.score);
}

/**
 * Forgets everything the injector counts for the chat: its turns, cooldowns, and last mentions.
 * The chat's lore, packs, and logs stay.
 */
export function resetSession(store: Store, state: ChatState, chatKey: string): void {
  const { db } = store;
  const packs = state.activePacks(chatKey);
  state.forgetChat(chatKey);
  db.entries
    .filter((entry) => packs.includes(entry.packName))
    .forEach((entry) => db.entries.update(entry.id, { lastMentionedTurn: 0 }));
}
