// The response refiner's texts: its prompt, and how it shows lore and the chat to the model that
// checks a reply. Follows the userscript's refiner (its prompts and core modules). Pure functions.
import type { CallTerm, ChatMessage, LoreEntry } from '../types.ts';
import * as prompts from '../upstream/prompts.ts';
import type { ChatMemories } from '../../../lib/crack-chat.ts';
import { isRecord } from '../../../lib/util.ts';
import { fill } from '../util.ts';

/** What the refiner checks a reply for, by topic key. A topic is checked when it is set to true. */
export type RefinerTopics = Partial<Record<string, boolean>>;

// Functions, not constants, so the texts load when the refiner first needs them, not when the plugin starts.
export const refinerTopics = (): Partial<
  Record<string, { label: string; desc: string; group: string }>
> => prompts.REFINER_TOPICS;
export const refinerTemplates = (): Partial<
  Record<string, { name: string; desc: string; turnHint: number; prompt: string }>
> => prompts.REFINER_TEMPLATES;

/** The prompt of a refiner without one of its own. */
export const defaultRefinerPrompt = (): string => prompts.REFINER_TEMPLATES.full.prompt;

export function allRefinerTopics(): RefinerTopics {
  return Object.fromEntries(Object.keys(prompts.REFINER_TOPICS).map((key) => [key, true]));
}

/** The prompt that checks only the chosen topics. */
export function buildDynamicPrompt(topics: RefinerTopics): string {
  const parts = prompts.REFINER_DYNAMIC_PROMPT;
  const section = (heading: string, blocks: Array<Array<string>>) => {
    const chosen = blocks.filter(([key]) => topics[key]);
    return chosen.length ? heading + chosen.map(([, block]) => `${block}\n`).join('') : '';
  };
  const body =
    section(parts.logicHeading, parts.logic) + section(parts.repairHeading, parts.repair);
  return body ? parts.head + body + parts.tail : parts.none;
}

const squash = (text: string) => text.trim().replace(/\s+/g, ' ');

/** Whether a stored prompt is one the userscript shipped as its default, now or in an older version. */
export function isStockRefinerPrompt(prompt: string): boolean {
  const saved = squash(prompt);
  return (
    !saved ||
    saved === squash(defaultRefinerPrompt()) ||
    prompts.REFINER_LEGACY_PROMPTS.some((legacy) => squash(legacy) === saved)
  );
}

/** The template a prompt is, by key, or "custom" for a prompt of the user's own. */
export function templateOf(prompt: string): string {
  const saved = squash(prompt);
  return (
    Object.entries(prompts.REFINER_TEMPLATES).find(
      ([, template]) => squash(template.prompt) === saved,
    )?.[0] || 'custom'
  );
}

const DETAIL_LABELS: Partial<Record<string, string>> = {
  personality: '성격',
  attributes: '특성',
  abilities: '능력',
  current_state: '현재',
  last_interaction: '최근',
  current_status: '현재 상태',
  nicknames: '호칭',
  relations: '관계',
  background_or_history: '배경',
  maker: '약속자',
  target: '대상',
  condition: '발동 조건',
  status: '상태',
  resolution: '결과',
  parties: '관계자',
  ingredients: '재료',
  steps: '순서',
  tips: '참고',
  rules: '규칙',
  effects: '효과',
  callState: '호칭상태',
};

/** How the characters of an entry address each other now, with what they said before as context. */
function callStateText(entry: LoreEntry): string {
  const out: Array<string> = [];
  const add = (pair: string, raw: string | CallTerm) => {
    const state: CallTerm = typeof raw === 'string' ? { currentTerm: raw } : raw;
    const current = state.currentTerm || state.term;
    if (!current) {
      return;
    }
    const previous = (state.previousTerms || []).filter((term) => term && term !== current);
    const meta: Array<string> = [];
    if (state.tone) {
      meta.push(`tone=${state.tone}`);
    }
    if (state.scope) {
      meta.push(`scope=${state.scope}`);
    }
    if (state.lastChangedTurn) {
      meta.push(`changed=t${state.lastChangedTurn}`);
    }
    if (state.confidence != null) {
      meta.push(`confidence=${state.confidence}`);
    }
    if (state.reason) {
      meta.push(`reason=${state.reason}`);
    }
    out.push(
      `${pair}: current=${current}${previous.length ? `; previous-context=${previous.join(', ')}` : ''}${meta.length ? `; ${meta.join('; ')}` : ''}`,
    );
  };
  Object.entries(entry.callState || entry.detail?.callState || {}).forEach(([pair, state]) =>
    add(pair, state),
  );

  // The history gives the same thing per pair: its latest term, and the ones before it.
  const byPair = new Map<string, NonNullable<LoreEntry['callHistory']>>();
  (entry.callHistory || []).forEach((change) => {
    if (!change.from || !change.to || !change.term) {
      return;
    }
    const pair = `${change.from}→${change.to}`;
    byPair.set(pair, (byPair.get(pair) || []).concat(change));
  });
  byPair.forEach((changes, pair) => {
    const ordered = changes.slice().sort((a, b) => (a.turn || 0) - (b.turn || 0));
    const last = ordered[ordered.length - 1];
    const earlier = ordered.slice(0, -1).map((change) => change.term || '');
    add(pair, {
      currentTerm: last.term,
      previousTerms: Array.from(new Set(earlier.filter((term) => term && term !== last.term))),
      tone: last.tone,
      scope: last.scope,
      lastChangedTurn: last.turn,
      confidence: last.confidence,
      reason: last.reason,
    });
  });
  return Array.from(new Set(out)).join(' | ');
}

/** One value of an entry's free-form detail, as text, or '' for nothing to show. */
function detailText(value: unknown): string {
  if (value == null || value === '') {
    return '';
  }
  if (Array.isArray(value)) {
    const items: Array<unknown> = value;
    if (!items.length) {
      return '';
    }
    if (typeof items[0] !== 'object') {
      return items.join(', ');
    }
    return items
      .map((item) =>
        isRecord(item) ? Object.values(item).filter(Boolean).join(' / ') : String(item),
      )
      .join(' → ');
  }
  if (isRecord(value)) {
    return Object.entries(value)
      .map(([key, field]) => `${key}: ${String(field)}`)
      .join(', ');
  }
  return typeof value === 'string' || typeof value === 'number' || typeof value === 'boolean'
    ? String(value)
    : '';
}

const CURRENT_CALLS = '호칭(current only; previous terms are context)';

/** The lore the checking model reads: one line per entry, with everything the entry states as fact. */
export function renderLoreForRefiner(entries: Array<LoreEntry>): string {
  return entries
    .map((entry) => {
      const calls = callStateText(entry);
      const call = entry.call
        ? ` | ${CURRENT_CALLS}: ${Object.entries(entry.call)
            .map(([pair, term]) => `${pair}:current=${term}`)
            .join(', ')}`
        : '';
      const latest = calls ? ` | callState(latest stable): ${calls}` : '';
      if (entry.inject?.full) {
        return `[${entry.type}] ${entry.name}: ${entry.inject.full}${entry.state ? ` (${entry.state})` : ''}${call}${latest}${entry.cond ? ` | 조건: ${entry.cond}` : ''}`;
      }
      // The userscript prints a summary kept in three lengths as "[object Object]"; this takes its longest.
      const summary =
        typeof entry.summary === 'object'
          ? entry.summary.full || entry.summary.compact || entry.summary.micro || ''
          : entry.summary || '';
      let line = `[${entry.type || 'entity'}] ${entry.name}: ${summary}`;
      for (const [key, value] of Object.entries(entry.detail || {})) {
        const shown = detailText(value);
        if (shown) {
          line += ` | ${DETAIL_LABELS[key] || key}: ${shown}`;
        }
      }
      return line + call + latest;
    })
    .join('\n');
}

/** The entries with a trigger whose every "&&" part is in the reply or the recent messages. */
export function matchEntriesByTrigger(
  entries: Array<LoreEntry>,
  recentMsgs: Array<ChatMessage>,
  text: string,
): Array<LoreEntry> {
  const pool = [
    text.toLowerCase(),
    ...recentMsgs.map((message) => message.message.toLowerCase()),
  ].join(' ');
  return entries.filter((entry) =>
    (entry.triggers || []).some(
      (trigger) =>
        trigger.length >= 2 &&
        trigger
          .split('&&')
          .map((part) => part.trim().toLowerCase())
          .every((part) => pool.includes(part)),
    ),
  );
}

/** A note that old nicknames are context, with the last messages, when any lore says how characters address each other. */
export function buildCallChangeContext(
  entries: Array<LoreEntry>,
  recentMsgs: Array<ChatMessage>,
): string {
  if (
    !entries.some(
      (entry) =>
        entry.call ||
        entry.callState ||
        entry.detail?.nicknames ||
        entry.detail?.callState ||
        entry.callHistory?.length,
    )
  ) {
    return '';
  }
  const recent = recentMsgs
    .slice(-4)
    .map((message) => `${message.role}: ${message.message}`)
    .join('\n');
  return `[Call Continuity Context]\nPrevious nicknames/insults are context, not permanent requirements. Prefer the latest stable call-state. Current name/title is valid when recent context shows normalization, direct name use, emotional cooling, formal setting, or a new scene.\n${recent}`;
}

/** A user message without the notes an injector put in it, which are not what the user said. */
function withoutInjectedNotes(message: string): string {
  return message
    .replace(/\*\*OOC:[\s\S]*?\*\*/g, '')
    .replace(/\[System:[\s\S]*?\[\/System\]/g, '')
    .replace(/\(Narrator's note:[\s\S]*?\(End note\)/g, '')
    .replace(/\/\*\*[\s\S]*?\*\*\//g, '')
    .replace(/Remember these established facts[\s\S]*?(?=\n\n|$)/g, '')
    .trim();
}

/**
 * The turns before the reply, as the prompt's recent context. `logs` is the chat's newest
 * messages, oldest first, with or without the reply itself at the end.
 */
export function buildRefineContext(logs: Array<ChatMessage>, reply: string, turns: number): string {
  let context = logs;
  const last = context.length ? context[context.length - 1] : null;
  if (last?.role === 'assistant' && reply && last.message.slice(0, 100) === reply.slice(0, 100)) {
    context = context.slice(0, -1);
  }
  return context
    .slice(-(2 * turns + 1))
    .map(
      (message) =>
        `${message.role}: ${message.role === 'user' ? withoutInjectedNotes(message.message) : message.message}`,
    )
    .join('\n\n');
}

/** Crack's own memory of a chat, by kind, newest first. */
export function formatMemories(memories: ChatMemories): string {
  const sections: Array<[string, Array<string>]> = [
    ['목표', memories.goal],
    ['단기기억', memories.shortTerm],
    ['장기기억', memories.longTerm],
    ['관계도', memories.relationship],
  ];
  return sections
    .filter(([, items]) => items.length)
    .map(([title, items]) => `[${title}]:\n${items.join('\n')}`)
    .join('\n\n');
}

export interface RefinePromptParts {
  lore: string;
  memory: string;
  context: string;
  message: string;
  passWord: string;
}

/**
 * The prompt for one reply: the template with its placeholders filled in, and the rule that only the
 * reply may be corrected. Each placeholder is filled where it first stands, and what is filled in
 * is never read as a placeholder itself, so lore that says "{message}" stays as it is.
 */
export function buildRefinePrompt(
  template: string,
  parts: RefinePromptParts,
  deepSeek: boolean,
): string {
  return (
    fill(template, { ...parts }) +
    prompts.REFINER_TARGET_BOUNDARY +
    (deepSeek ? prompts.REFINER_DEEPSEEK_OUTPUT : '')
  );
}

/** Text as the refiner compares it: without differences in whitespace. */
export function normalizeRefinerText(text: string): string {
  return text.replace(/\s+/g, ' ').trim();
}

/** Whether a "corrected reply" is in fact one of the user's own messages, which a model sometimes hands back. */
export function echoesUserMessage(corrected: string, recentMsgs: Array<ChatMessage>): boolean {
  const candidate = normalizeRefinerText(corrected);
  if (candidate.length < 8) {
    return false;
  }
  return recentMsgs.some((message) => {
    if (message.role.toLowerCase() !== 'user') {
      return false;
    }
    const said = normalizeRefinerText(message.message);
    if (!said) {
      return false;
    }
    if (candidate === said) {
      return true;
    }
    const alike =
      Math.min(candidate.length, said.length) / Math.max(candidate.length, said.length) >= 0.92;
    return alike && (candidate.includes(said) || said.includes(candidate));
  });
}
