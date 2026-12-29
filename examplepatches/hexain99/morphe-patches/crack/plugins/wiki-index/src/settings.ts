// The player's choices: how much wiki goes with a message, for all chats, the note for the AI, per
// story, and whether anything goes and what, per chat.
import { isRecord, text } from '../../lib/util.ts';
import { hasNote } from '../../lib/reply-notes.ts';
import { RULE, wrap } from './select.ts';

export interface ChatChoice {
  /** Whether the chat's messages get the wiki. */
  on: boolean;
  /** 'auto' picks passages for each message; 'full' sends the whole wiki with each. */
  mode: 'auto' | 'full';
  /** Whether 'auto' may pick what the author hid as a spoiler. */
  spoilers: boolean;
  /** Whether 'full' may spread over several replies. */
  spread: boolean;
}

/** The player's own note for a story, kept also while the default is used. */
interface Rule {
  text: string;
  on: boolean;
}

export interface Settings {
  /** The longest text added to a reply, with the note and its framing. */
  budget: number;
  /** How many of the chat's latest messages are searched with. */
  recent: number;
  rules: Readonly<Record<string, Rule>>;
  chats: Readonly<Record<string, ChatChoice>>;
}

export const BUDGET = { min: 400, max: 8000, usual: 1200 };
export const RECENT = { min: 0, max: 20, usual: 4 };
export const RULE_MAX = 6000;
const NEW_CHAT: ChatChoice = { on: false, mode: 'auto', spoilers: false, spread: false };

const whole = (value: unknown, { min, max, usual }: typeof BUDGET) =>
  typeof value === 'number' && Number.isFinite(value)
    ? Math.min(max, Math.max(min, Math.round(value)))
    : usual;

function entries<T>(value: unknown, read: (entry: Record<string, unknown>) => T) {
  return Object.fromEntries(
    Object.entries(isRecord(value) ? value : {}).flatMap(([key, entry]) =>
      isRecord(entry) ? [[key, read(entry)] as const] : [],
    ),
  );
}

export function readSettings(stored: unknown): Settings {
  const { budget, recent, rules, chats } = isRecord(stored) ? stored : {};
  return {
    budget: whole(budget, BUDGET),
    recent: whole(recent, RECENT),
    rules: entries(rules, (rule) => ({
      text: text(rule.text).slice(0, RULE_MAX),
      on: rule.on === true,
    })),
    chats: entries(chats, ({ on, mode, spoilers, spread }) => ({
      on: on === true,
      mode: mode === 'full' ? 'full' : 'auto',
      spoilers: spoilers === true,
      spread: spread === true,
    })),
  };
}

export const choiceOf = (settings: Settings, chatId: string): ChatChoice =>
  settings.chats[chatId] ?? NEW_CHAT;

export const ownRule = (settings: Settings, story: string): Rule =>
  settings.rules[story] ?? { text: RULE, on: false };

/** The note that goes with the story's wiki. */
export function ruleOf(settings: Settings, story: string): string {
  const own = ownRule(settings, story);
  return own.on ? own.text.trim() : RULE;
}

/** Why nothing can go with the player's note as it is, or ''. */
export function ruleProblem(settings: Settings, story: string, mode: ChatChoice['mode']): string {
  const rule = ruleOf(settings, story);
  if (!rule) {
    return '내 지침이 비어 있습니다.';
  }
  if (hasNote(rule)) {
    return '내 지침에서 위키와 장기기억 참고 구분 문구를 지워 주세요.';
  }
  return mode === 'auto' && wrap('x', rule).length + 100 > settings.budget
    ? '지침이 길어 위키를 넣을 공간이 부족합니다. 추가 분량 상한을 늘리거나 지침을 줄여 주세요.'
    : '';
}
