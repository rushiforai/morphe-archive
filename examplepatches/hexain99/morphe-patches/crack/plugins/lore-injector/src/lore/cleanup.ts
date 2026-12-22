// Injection cleanup: some turns after an injection, edit the stored user message back to what the
// user typed, so old lore blocks do not pile up in the chat's context. Follows the userscript's
// cleanup queue (injecter-5.js).
//
// A sent message has no ID yet, so an item starts "pending", is linked to its message by text once
// the message shows up in the chat log ("tracked"), and is cleaned when enough user turns followed.
import type { CrackChat } from '../platform/crack.ts';
import type { Store } from '../store/store.ts';
import { buildInjectedMessage } from '../core/format.ts';
import { chatKeyOf, type ChatRef, type CleanupItem, type RawChatMessage } from '../types.ts';
import { simpleHash } from '../util.ts';
import type { ChatState } from './chat-state.ts';

const LOG_LIMIT = 90;
const QUEUE_MAX_EDITS = 5;
const FALLBACK_MAX_EDITS = 5;
const FALLBACK_MIN_INTERVAL_MS = 4000;
const KEEP_FINISHED_MS = 7 * 24 * 60 * 60 * 1000;
const KEEP_FINISHED = 80;
const LORE_CONTEXT_TAG = /\s*<ooc_lore_context>[\s\S]*?<\/ooc_lore_context>\s*/gi;

export interface Cleanup {
  /** Remembers an injection so it can be cleaned later. */
  queue(
    chat: ChatRef,
    originalText: string,
    injectedText: string,
    finalText: string,
    turn: number,
    position: string,
  ): void;
  /** Runs a cleanup pass for the chat after the delay. A later call replaces an earlier one. */
  schedule(chat: ChatRef, reason: string, delayMs?: number): void;
  run(chat: ChatRef, reason: string): Promise<void>;
  /** Takes every injected lore block out of the chat's user messages now, however recent. */
  clearAll(chat: ChatRef): Promise<{ cleaned: number; failed: number }>;
  stop(): void;
}

const isFinished = (item: CleanupItem) =>
  item.status === 'done' || item.status === 'stale' || item.status === 'failed';
const normalize = (text: string) => text.replace(/\s+/g, ' ').trim();

/** The message without the lore blocks injected into it; unchanged when it has none. */
export function stripLoreContext(text: string): string {
  if (!text.includes('<ooc_lore_context>')) return text;
  return text
    .replace(LORE_CONTEXT_TAG, '\n')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}

function cleanLoreContextTags(current: string): string | null {
  const next = stripLoreContext(current);
  return next && next !== current ? next : null;
}

/** The message with the injected block taken out, or why it is not safe to edit. */
export function cleanInjectedContent(
  current: string,
  item: CleanupItem,
): { ok: true; text: string; mode: string } | { ok: false; reason: string } {
  // Crack's server trims the message it stores, and the block starts and ends with whitespace.
  const original = item.originalText;
  const injected = item.injectedText.trim();
  if (
    current.trim() ===
    (item.finalText || buildInjectedMessage(original, item.injectedText, item.position)).trim()
  )
    return { ok: true, text: original, mode: 'exact' };
  if (!original || !injected) return { ok: false, reason: 'missing_text' };
  // The user edited the message since: leave it alone unless the block can be lifted out cleanly.
  if (!current.includes(original) || !current.includes(injected))
    return { ok: false, reason: 'content_changed' };
  const next = current
    .replace(injected, '')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
  if (next === original || simpleHash(next) === item.originalHash)
    return { ok: true, text: next, mode: 'block' };
  const tagCleaned = cleanLoreContextTags(current);
  return tagCleaned && normalize(tagCleaned) === normalize(original)
    ? { ok: true, text: original, mode: 'tag' }
    : { ok: false, reason: 'unsafe_partial' };
}

/**
 * Taken when work on a chat starts: whether the chat has been this plugin's without a break since.
 * A chat that uses the other memory plugin is left alone, and so is one that switched away and back.
 */
export type Claim = (chatId: string) => () => boolean;

export const alwaysOurs: Claim = () => () => true;

export function createCleanup(
  store: Store,
  state: ChatState,
  chat: CrackChat,
  onError: (message: string) => void,
  now: () => number = Date.now,
  claim: Claim = alwaysOurs,
): Cleanup {
  const { db, settings } = store;
  let timer: ReturnType<typeof setTimeout> | null = null;
  let running = false;
  let pendingRun: ChatRef | null = null;
  const lastFallbackAt = new Map<string, number>();

  const enabled = () => settings.config.injectionCleanupEnabled;
  const cleanupTurns = (item?: CleanupItem) =>
    Math.max(
      1,
      parseInt(
        String(settings.config.injectionCleanupTurns || (item && item.cleanupAfterTurns) || 8),
        10,
      ) || 8,
    );
  const logTime = () => new Date(now()).toLocaleTimeString();

  /** Drops finished items that are old or beyond the newest 80. */
  function compact(): void {
    const finished = db.cleanupQueue
      .filter(isFinished)
      .filter((item) => !item.completedAt || now() - item.completedAt < KEEP_FINISHED_MS)
      .sort((a, b) => (a.completedAt || a.createdAt || 0) - (b.completedAt || b.createdAt || 0));
    const keep = new Set(finished.slice(-KEEP_FINISHED).map((item) => item.id));
    db.cleanupQueue.deleteWhere((item) => isFinished(item) && !keep.has(item.id));
  }

  /** Counts the user messages after the item's message, or null when the log does not hold it. */
  function userTurnsAfter(logs: RawChatMessage[], item: CleanupItem): number | null {
    const full =
      item.finalText || buildInjectedMessage(item.originalText, item.injectedText, item.position);
    let index = -1;
    for (let i = logs.length - 1; i >= 0; i--) {
      const log = logs[i];
      if (
        log.role === 'user' &&
        ((item.messageId && log.id === item.messageId) || log.content === full)
      ) {
        index = i;
        break;
      }
    }
    if (index < 0) return null;
    return logs.slice(index + 1).filter((log) => log.role === 'user').length;
  }

  /** Finds the item's message in the log by its text. */
  function link(item: CleanupItem, logs: RawChatMessage[]): Partial<CleanupItem> {
    const full =
      item.finalText || buildInjectedMessage(item.originalText, item.injectedText, item.position);
    for (let i = logs.length - 1; i >= 0; i--) {
      const log = logs[i];
      if (log.role !== 'user') continue;
      const body = log.content;
      // The server stored the message without the block: nothing to clean.
      if (body === item.originalText || simpleHash(body) === item.originalHash) {
        return {
          messageId: log.id,
          status: 'done',
          cleanedMode: 'already_clean',
          completedAt: now(),
          linkedAt: now(),
        };
      }
      const normalizedOriginal = normalize(item.originalText);
      const looseMatch =
        !!normalizedOriginal &&
        normalize(body).includes(normalizedOriginal) &&
        body.indexOf('<ooc_lore_context>') >= 0;
      if (body === full || cleanInjectedContent(body, item).ok || looseMatch)
        return { messageId: log.id, status: 'tracked', linkedAt: now() };
    }
    const linkAttempts = (item.linkAttempts || 0) + 1;
    const changes: Partial<CleanupItem> = { linkAttempts, lastLinkAttemptAt: now() };
    // Never appeared in the log: the send must have failed.
    if (linkAttempts >= 12 && now() - (item.createdAt || 0) > 600000)
      Object.assign(changes, { status: 'stale', completedAt: now() });
    return changes;
  }

  /** Cleans lore blocks of old messages that the queue does not know, such as ones another device injected. */
  async function fallbackTagCleanup(
    ref: ChatRef,
    chatKey: string,
    logs: RawChatMessage[],
    maxEdits: number,
    mine: () => boolean,
  ): Promise<number> {
    const turns = cleanupTurns();
    const userMessages = logs.filter((log) => log.role === 'user');
    if (userMessages.length <= turns) return 0;
    let attempted = 0;
    let deferred = 0;
    for (const log of userMessages.slice(0, userMessages.length - turns)) {
      const cleanText = cleanLoreContextTags(log.content);
      if (!cleanText) continue;
      if (attempted >= maxEdits) {
        deferred++;
        continue;
      }
      if (!mine()) return 0;
      attempted++;
      const patched = await chat.patchMessage(ref.chatId, log.id, cleanText);
      const entry = { time: logTime(), turn: state.turn(chatKey), matched: [], count: 0 };
      if (patched.ok)
        state.addInjLog(chatKey, {
          ...entry,
          reason: 'cleanup_fallback_done',
          note: `${turns}턴 지난 삽입 태그 흔적 정리`,
          messageId: log.id,
        });
      else
        state.addInjLog(chatKey, {
          ...entry,
          reason: 'cleanup_fallback_failed',
          note: '삽입 태그 흔적 정리 실패',
          status: patched.status,
        });
    }
    return deferred;
  }

  async function run(ref: ChatRef, reason: string): Promise<void> {
    const mine = claim(ref.chatId);
    if (!enabled() || !ref.chatId || !mine()) return;
    if (running) {
      pendingRun = ref;
      return;
    }
    running = true;
    const chatKey = chatKeyOf(ref.chatId);
    try {
      const items = db.cleanupQueue.filter(
        (item) => (item.chatId === ref.chatId || item.chatKey === chatKey) && !isFinished(item),
      );
      const logs = await chat.fetchLogs(ref.chatId, LOG_LIMIT).catch(() => [] as RawChatMessage[]);
      if (!mine()) return;
      const update = (item: CleanupItem, changes: Partial<CleanupItem>) => {
        db.cleanupQueue.update(item.id, changes);
      };

      items.filter((item) => !item.messageId).forEach((item) => update(item, link(item, logs)));

      const currentTurn = state.turn(chatKey);
      const logEntry = { time: logTime(), turn: currentTurn, matched: [], count: 0 };
      let attempted = 0;
      let cleaned = 0;
      let queueDeferred = false;
      for (const item of items) {
        if (!item.messageId || isFinished(item)) continue;
        const turns = cleanupTurns(item);
        const serverTurns = userTurnsAfter(logs, item);
        const expired =
          serverTurns != null
            ? serverTurns >= turns
            : !!(currentTurn && item.turn && currentTurn - item.turn >= turns);
        if (!expired) continue;
        if (attempted >= QUEUE_MAX_EDITS) {
          queueDeferred = true;
          continue;
        }
        attempted++;
        const attempts = {
          cleanupAttempts: (item.cleanupAttempts || 0) + 1,
          lastCleanupAttemptAt: now(),
        };
        const current = await chat.getMessage(item.chatId || ref.chatId, item.messageId);
        if (!mine()) return;
        if (!current || current.role !== 'user') {
          update(item, attempts);
          continue;
        }
        // The fallback below edits from these logs: show it the message as it is now, so it does not
        // write back text the user has changed since the logs were read.
        const log = logs.find((each) => each.id === item.messageId);
        if (log) log.content = current.content;
        const clean = cleanInjectedContent(current.content, item);
        if (!clean.ok) {
          update(item, { status: 'failed', failReason: clean.reason, completedAt: now() });
          state.addInjLog(chatKey, {
            ...logEntry,
            reason: `cleanup_skip_${clean.reason}`,
            note: '삽입 흔적 정리 건너뜀',
          });
          continue;
        }
        const patched = await chat.patchMessage(
          item.chatId || ref.chatId,
          item.messageId,
          clean.text,
        );
        if (patched.ok) {
          if (log) log.content = clean.text;
          update(item, {
            ...attempts,
            status: 'done',
            completedAt: now(),
            cleanedMode: clean.mode,
          });
          cleaned++;
          state.addInjLog(chatKey, {
            ...logEntry,
            reason: 'cleanup_done',
            note: `${turns}턴 지난 삽입 흔적 정리`,
            messageId: item.messageId,
          });
        } else if (attempts.cleanupAttempts >= 5) {
          update(item, {
            ...attempts,
            status: 'failed',
            failReason: patched.error || `http_${patched.status}`,
            completedAt: now(),
          });
          state.addInjLog(chatKey, {
            ...logEntry,
            reason: 'cleanup_failed',
            note: '삽입 흔적 정리 실패',
            status: patched.status,
          });
        } else {
          update(item, attempts);
        }
      }

      const fallbackBudget = Math.max(0, FALLBACK_MAX_EDITS - attempted);
      const fallbackDue =
        now() - (lastFallbackAt.get(chatKey) || 0) >= FALLBACK_MIN_INTERVAL_MS &&
        (!items.length ||
          cleaned < FALLBACK_MAX_EDITS ||
          reason === 'chat-open' ||
          reason === 'pending-reconcile');
      if (fallbackBudget > 0 && fallbackDue) {
        lastFallbackAt.set(chatKey, now());
        if ((await fallbackTagCleanup(ref, chatKey, logs, fallbackBudget, mine)) > 0)
          schedule(ref, 'fallback-drain', 5000);
      }
      if (queueDeferred) schedule(ref, 'queue-drain', 5000);
      compact();
      if (items.some((item) => !item.messageId && item.status !== 'stale'))
        schedule(ref, 'pending-reconcile', 10000);
    } finally {
      running = false;
      if (pendingRun) {
        const next = pendingRun;
        pendingRun = null;
        schedule(next, 'pending-run', 1000);
      }
    }
  }

  async function clearAll(ref: ChatRef): Promise<{ cleaned: number; failed: number }> {
    if (running) throw new Error('삽입 흔적 정리가 이미 진행 중임. 잠시 후 다시 시도.');
    running = true;
    const chatKey = chatKeyOf(ref.chatId);
    try {
      const logs = await chat.fetchLogs(ref.chatId, 99999);
      const items = db.cleanupQueue.filter(
        (item) => (item.chatId === ref.chatId || item.chatKey === chatKey) && !isFinished(item),
      );
      const logEntry = { time: logTime(), turn: state.turn(chatKey), matched: [], count: 0 };
      let cleaned = 0;
      let failed = 0;
      for (const log of logs) {
        if (log.role !== 'user') continue;
        const owners = items.filter(
          (item) =>
            item.messageId === log.id ||
            (!item.messageId && cleanInjectedContent(log.content, item).ok),
        );
        const fromQueue = owners
          .map((item) => cleanInjectedContent(log.content, item))
          .find((clean) => clean.ok);
        const text = fromQueue?.ok ? fromQueue.text : cleanLoreContextTags(log.content);
        if (!text || text === log.content) continue;
        const patched = await chat.patchMessage(ref.chatId, log.id, text);
        if (patched.ok) {
          log.content = text;
          cleaned++;
          owners.forEach((item) =>
            db.cleanupQueue.update(item.id, {
              messageId: log.id,
              status: 'done',
              completedAt: now(),
              cleanedMode: 'manual_all',
            }),
          );
        } else {
          failed++;
          state.addInjLog(chatKey, {
            ...logEntry,
            reason: 'cleanup_all_failed',
            note: '삽입 흔적 전체 정리 실패',
            status: patched.status,
            messageId: log.id,
          });
        }
      }
      if (cleaned)
        state.addInjLog(chatKey, {
          ...logEntry,
          reason: 'cleanup_all_done',
          note: `삽입 흔적 전체 정리 (${cleaned}개)`,
        });
      compact();
      return { cleaned, failed };
    } finally {
      running = false;
      if (pendingRun) {
        const next = pendingRun;
        pendingRun = null;
        schedule(next, 'pending-run', 1000);
      }
    }
  }

  function schedule(ref: ChatRef, reason: string, delayMs = 2500): void {
    if (!enabled()) return;
    if (timer) clearTimeout(timer);
    timer = setTimeout(
      () => {
        timer = null;
        run(ref, reason).catch((error) =>
          onError(`Injection cleanup failed: ${error instanceof Error ? error.message : error}`),
        );
      },
      Math.max(250, delayMs),
    );
  }

  return {
    queue(ref, originalText, injectedText, finalText, turn, position) {
      if (!enabled() || !ref.chatId || !originalText || !injectedText || !finalText) return;
      const createdAt = now();
      db.cleanupQueue.put({
        id: simpleHash([ref.chatId, turn, createdAt, finalText].join('|')),
        chatKey: chatKeyOf(ref.chatId),
        chatId: ref.chatId,
        messageId: null,
        turn,
        cleanupAfterTurns: cleanupTurns(),
        createdAt,
        status: 'pending',
        position: position === 'after' ? 'after' : 'before',
        originalText,
        injectedText,
        finalText,
        originalHash: simpleHash(originalText),
        injectedHash: simpleHash(injectedText),
        finalHash: simpleHash(finalText),
        linkAttempts: 0,
        cleanupAttempts: 0,
      });
      schedule(ref, 'link-after-send', 3500);
    },
    schedule,
    run,
    clearAll,
    stop() {
      if (timer) clearTimeout(timer);
      timer = null;
    },
  };
}
