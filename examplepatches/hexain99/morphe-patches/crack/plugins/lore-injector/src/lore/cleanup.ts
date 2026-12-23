// Injection cleanup for the lore blocks the chat plugin has no record of, such as ones another
// device or an earlier version added: some turns after a message, its `<ooc_lore_context>` tags are
// edited out, so old lore blocks do not pile up in the chat's context. The chat plugin takes out
// the blocks it sent itself, from its own record. Follows the userscript's fallback cleanup
// (injecter-5.js).
import type { CrackChat, RawChatMessage } from '../../../lib/crack-chat.ts';
import type { Store } from '../store/store.ts';
import { chatKeyOf } from '../types.ts';
import type { ChatRef } from '../types.ts';
import type { ChatState } from './chat-state.ts';

const LOG_LIMIT = 90;
const MAX_EDITS = 5;
const MIN_INTERVAL_MS = 4000;
const LORE_CONTEXT_TAG = /\s*<ooc_lore_context>[\s\S]*?<\/ooc_lore_context>\s*/gi;

export interface Cleanup {
  /** Runs a cleanup pass for the chat after the delay. A later call replaces an earlier one. */
  schedule(chat: ChatRef, delayMs?: number): void;
  run(chat: ChatRef): Promise<void>;
  /** Takes every injected lore block out of the chat's user messages now, however recent. */
  clearAll(chat: ChatRef): Promise<{ cleaned: number; failed: number }>;
  stop(): void;
}

/** The message without the lore blocks injected into it; unchanged when it has none. */
export function stripLoreContext(text: string): string {
  if (!text.includes('<ooc_lore_context>')) {
    return text;
  }
  return text
    .replace(LORE_CONTEXT_TAG, '\n')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}

function cleanLoreContextTags(current: string): string | null {
  const next = stripLoreContext(current);
  return next && next !== current ? next : null;
}

export function createCleanup(
  store: Store,
  state: ChatState,
  chat: CrackChat,
  onError: (message: string) => void,
  now: () => number = Date.now,
): Cleanup {
  const { settings } = store;
  let timer: ReturnType<typeof setTimeout> | null = null;
  let running = false;
  let pendingRun: ChatRef | null = null;
  const lastRunAt = new Map<string, number>();

  const enabled = () => settings.config.injectionCleanupEnabled;
  const cleanupTurns = () =>
    Math.max(1, Number.parseInt(String(settings.config.injectionCleanupTurns || 8), 10) || 8);
  const logTime = () => new Date(now()).toLocaleTimeString();

  /** Cleans the lore tags of messages older than the cleanup turns. Returns how many are left for later. */
  async function sweep(
    ref: ChatRef,
    chatKey: string,
    logs: Array<RawChatMessage>,
  ): Promise<number> {
    const turns = cleanupTurns();
    const userMessages = logs.filter((log) => log.role === 'user');
    if (userMessages.length <= turns) {
      return 0;
    }
    let attempted = 0;
    let deferred = 0;
    for (const log of userMessages.slice(0, userMessages.length - turns)) {
      const cleanText = cleanLoreContextTags(log.content);
      if (!cleanText) {
        continue;
      }
      if (attempted >= MAX_EDITS) {
        deferred++;
        continue;
      }
      attempted++;
      const patched = await chat.patchMessage(ref.chatId, log.id, cleanText);
      const entry = { time: logTime(), turn: state.turn(chatKey), matched: [], count: 0 };
      if (patched.ok) {
        state.addInjLog(chatKey, {
          ...entry,
          reason: 'cleanup_fallback_done',
          note: `${turns}턴 지난 삽입 태그 흔적 정리`,
          messageId: log.id,
        });
      } else {
        state.addInjLog(chatKey, {
          ...entry,
          reason: 'cleanup_fallback_failed',
          note: '삽입 태그 흔적 정리 실패',
          status: patched.status,
        });
      }
    }
    return deferred;
  }

  /** Runs the next pass that waited for this one. */
  function finished(): void {
    running = false;
    if (pendingRun) {
      const next = pendingRun;
      pendingRun = null;
      schedule(next, 1000);
    }
  }

  async function run(ref: ChatRef): Promise<void> {
    if (!enabled() || !ref.chatId) {
      return;
    }
    if (running) {
      pendingRun = ref;
      return;
    }
    const chatKey = chatKeyOf(ref.chatId);
    if (now() - (lastRunAt.get(chatKey) || 0) < MIN_INTERVAL_MS) {
      return;
    }
    running = true;
    try {
      lastRunAt.set(chatKey, now());
      const logs = await chat
        .fetchLogs(ref.chatId, LOG_LIMIT)
        .catch(() => [] as Array<RawChatMessage>);
      if ((await sweep(ref, chatKey, logs)) > 0) {
        schedule(ref, 5000);
      }
    } finally {
      finished();
    }
  }

  async function clearAll(ref: ChatRef): Promise<{ cleaned: number; failed: number }> {
    if (running) {
      throw new Error('삽입 흔적 정리가 이미 진행 중임. 잠시 후 다시 시도.');
    }
    running = true;
    const chatKey = chatKeyOf(ref.chatId);
    try {
      const logs = await chat.fetchLogs(ref.chatId, 99_999);
      const logEntry = { time: logTime(), turn: state.turn(chatKey), matched: [], count: 0 };
      let cleaned = 0;
      let failed = 0;
      for (const log of logs) {
        if (log.role !== 'user') {
          continue;
        }
        const text = cleanLoreContextTags(log.content);
        if (!text) {
          continue;
        }
        const patched = await chat.patchMessage(ref.chatId, log.id, text);
        if (patched.ok) {
          cleaned++;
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
      if (cleaned) {
        state.addInjLog(chatKey, {
          ...logEntry,
          reason: 'cleanup_all_done',
          note: `삽입 흔적 전체 정리 (${cleaned}개)`,
        });
      }
      return { cleaned, failed };
    } finally {
      finished();
    }
  }

  function schedule(ref: ChatRef, delayMs = 2500): void {
    if (!enabled()) {
      return;
    }
    if (timer) {
      clearTimeout(timer);
    }
    timer = setTimeout(
      () => {
        timer = null;
        run(ref).catch((error: unknown) =>
          onError(
            `Injection cleanup failed: ${error instanceof Error ? error.message : String(error)}`,
          ),
        );
      },
      Math.max(250, delayMs),
    );
  }

  return {
    schedule,
    run,
    clearAll,
    stop() {
      if (timer) {
        clearTimeout(timer);
      }
      timer = null;
    },
  };
}
