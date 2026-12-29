// What the player chose, for every chat and for single chats. A chat follows the shared settings in
// everything it has no value of its own for.
import * as v from 'valibot';
import { aiHelpers } from '../../ai/src/api.ts';
import type { AiChoice, AiFeature, Provider } from '../../ai/src/api.ts';
import { REPLY_LIMIT } from '../../chat/src/api.ts';
import { hasNote } from '../../lib/reply-notes.ts';
import { isRecord } from '../../lib/util.ts';
import { DEFAULT_PREFIX, DEFAULT_RULE, frame } from './notes.ts';
import type { Format } from './notes.ts';
import { INSTRUCTIONS } from './prompts.ts';

/** Crack's limit for a message with everything added to it, in UTF-16 units. */
export const MESSAGE_LIMIT = 2000;
export const LIMITS = {
  limit: { min: 1, max: 20 },
  recent: { min: 0, max: 20 },
  budget: { min: 300, max: REPLY_LIMIT },
} as const;

const whole = (range: { min: number; max: number }) =>
  v.pipe(v.number(), v.integer(), v.minValue(range.min), v.maxValue(range.max));

const own = {
  /** Whether memories are recalled for each message. */
  armed: v.boolean(),
  /** The most memories that go with a message. */
  limit: whole(LIMITS.limit),
  /** How many messages before the player's are read for what to recall. */
  recent: whole(LIMITS.recent),
  /** The most characters recalled memories take, with their frame. */
  budget: whole(LIMITS.budget),
  /** What the reply is told about recalled memories, or '' for the default. */
  rule: v.string(),
  /** What happens when Crack has summarized the chat: nothing, a draft to look over, or a replacement. */
  mode: v.picklist(['watch', 'draft', 'apply']),
  /** What the summary model is told, or '' for the default. */
  instructions: v.string(),
};

/** What a chat can have a value of its own for. */
export type Own = { [Key in keyof typeof own]: v.InferOutput<(typeof own)[Key]> };
export type Mode = Own['mode'];

const roomSchema = v.pipe(
  v.fallback(v.custom<Record<string, unknown>>(isRecord), {}),
  v.object({
    armed: v.fallback(v.optional(own.armed), undefined),
    limit: v.fallback(v.optional(own.limit), undefined),
    recent: v.fallback(v.optional(own.recent), undefined),
    budget: v.fallback(v.optional(own.budget), undefined),
    rule: v.fallback(v.optional(own.rule), undefined),
    mode: v.fallback(v.optional(own.mode), undefined),
    instructions: v.fallback(v.optional(own.instructions), undefined),
    /** The date and time of day in the story, for a summary of a chat that does not say them. */
    storyTime: v.fallback(v.string(), ''),
  }),
);
export type RoomSettings = v.InferOutput<typeof roomSchema>;

function settingsSchema() {
  const { isProvider } = aiHelpers();
  return v.pipe(
    v.fallback(v.custom<Record<string, unknown>>(isRecord), {}),
    v.object({
      armed: v.fallback(own.armed, false),
      limit: v.fallback(own.limit, 3),
      recent: v.fallback(own.recent, 4),
      budget: v.fallback(own.budget, 4000),
      rule: v.fallback(own.rule, ''),
      mode: v.fallback(own.mode, 'watch'),
      instructions: v.fallback(own.instructions, ''),
      prefix: v.fallback(v.string(), DEFAULT_PREFIX),
      suffix: v.fallback(v.string(), ''),
      includeTitle: v.fallback(v.boolean(), true),
      flatten: v.fallback(v.boolean(), false),
      provider: v.fallback(v.custom<Provider>(isProvider), 'gemini'),
      /** The summary model's connection among the provider's, or '' for its first. */
      credential: v.fallback(v.string(), ''),
      model: v.fallback(v.string(), ''),
      reasoning: v.fallback(v.string(), 'default'),
      reasoningBudget: v.fallback(v.number(), 2048),
      /** What single chats have of their own, by chat ID. */
      rooms: v.fallback(v.record(v.string(), roomSchema), {}),
    }),
  );
}
export type Settings = v.InferOutput<ReturnType<typeof settingsSchema>>;

/** Stored settings, with the defaults for what is missing or invalid. */
export const readSettings = (stored: unknown): Settings => v.parse(settingsSchema(), stored);

const NO_ROOM: RoomSettings = v.parse(roomSchema, {});
export const roomOf = (settings: Settings, chatId: string): RoomSettings =>
  settings.rooms[chatId] ?? NO_ROOM;

/** Whether the chat has a value of its own for anything that is shared. */
export const hasOwn = (settings: Settings, chatId: string): boolean => {
  const { storyTime: _, ...room } = roomOf(settings, chatId);
  return JSON.stringify(room) !== '{}';
};

/** What counts in the chat. */
export function ownOf(settings: Settings, chatId: string): Own {
  const room = roomOf(settings, chatId);
  return {
    armed: room.armed ?? settings.armed,
    limit: room.limit ?? settings.limit,
    recent: room.recent ?? settings.recent,
    budget: room.budget ?? settings.budget,
    rule: room.rule ?? settings.rule,
    mode: room.mode ?? settings.mode,
    instructions: room.instructions ?? settings.instructions,
  };
}

export const withRoom = (
  settings: Settings,
  chatId: string,
  change: Partial<RoomSettings>,
): Settings => ({
  ...settings,
  rooms: { ...settings.rooms, [chatId]: { ...roomOf(settings, chatId), ...change } },
});

export const ruleOf = (chosen: Own): string => chosen.rule.trim() || DEFAULT_RULE;
export const instructionsOf = (chosen: Own): string => chosen.instructions.trim() || INSTRUCTIONS;

/** Why no memory can be recalled with these settings, for the player to read, or null. */
export function problemOf(chosen: Own, format: Format): string | null {
  const rule = ruleOf(chosen);
  if (hasNote(rule)) {
    return '지침에서 위키와 장기기억 참고 구분 문구를 지워 주세요.';
  }
  return frame(rule, format.prefix + format.suffix).length >= chosen.budget
    ? '지침과 앞뒤 문구만으로 추가 분량 상한에 도달합니다. 문구를 줄이거나 상한을 늘려 주세요.'
    : null;
}

/** Whom the settings have write the summaries: the connection chosen for it, or the provider's first while none is chosen. */
export const writerChoice = (settings: Settings): AiChoice =>
  settings.credential
    ? { kind: 'explicit', id: settings.credential, provider: settings.provider }
    : { kind: 'automatic', provider: settings.provider };

export const PLUGIN = { id: 're-member', name: 'RE-Member' };
export const SUMMARY = { plugin: PLUGIN.id, feature: 'summary' };

/** For the ai plugin's list of the features that use each connection. `open` opens the settings. */
export const featuresOf = (settings: Settings, open: () => void): Array<AiFeature> => [
  {
    id: SUMMARY.feature,
    label: '요약 메모리 다시 쓰기',
    operation: 'generate',
    choice: writerChoice(settings),
    model: settings.model,
    sends: ['요약할 구간의 대화', '단기 기억·관계도·목표', '최근 장기 기억 10개'],
    settings: { place: `앱 설정 > ${PLUGIN.name}`, open },
  },
];
