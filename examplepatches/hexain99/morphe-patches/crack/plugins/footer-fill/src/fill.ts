// Filling in a reply whose footer was cut off. Many stories end every reply with a footer in a fixed
// format, such as a status panel, and a reply that reaches the length limit loses it. When the story
// finishes a reply, a decision model of an AI connection says how likely its footer is cut off,
// judged against the endings of the replies before it. Above the chosen threshold, a text model
// writes what comes after the reply's last character, and the reply is stored with it appended.
// A reply the user has Crack continue meanwhile is left alone: Crack writes the rest of it itself.
import * as v from 'valibot';
import { aiHelpers } from '../../ai/src/api.ts';
import type { Ai, AiChoice, AiFeature, AiFeatureRef, Provider } from '../../ai/src/api.ts';
import type { WritesOn } from '../../chat/src/api.ts';
import { isEventMessage } from '../../lib/crack-chat.ts';
import type { CrackChat, RawChatMessage } from '../../lib/crack-chat.ts';
import { errorMessage, isRecord, sleep } from '../../lib/util.ts';
import { FOOTER_QUESTION, WRITER_INSTRUCTION } from './prompts.ts';

function settingsSchema() {
  const { isProvider } = aiHelpers();
  const id = v.fallback(v.string(), '');
  return v.pipe(
    v.fallback(v.custom<Record<string, unknown>>(isRecord), {}),
    v.object({
      /** The chats it is on in, by ID. */
      chats: v.fallback(v.array(v.string()), []),
      /** The connection whose decision model judges, or '' for the first that has one. */
      decisionCredential: id,
      /** The decision model, or '' for the connection's default. */
      decisionModel: id,
      /** The probability, in percent, at or above which a footer counts as cut off. */
      threshold: v.fallback(v.pipe(v.number(), v.integer(), v.minValue(1), v.maxValue(99)), 50),
      provider: v.fallback(v.custom<Provider>(isProvider), 'gemini'),
      /** The writing model's connection among the provider's, or '' for its first. */
      credential: id,
      /** The writing model, or '' for the provider's default. */
      model: id,
      /** How hard the writing model thinks, and the thinking tokens for "budget". */
      reasoning: v.fallback(v.string(), 'default'),
      reasoningBudget: v.fallback(v.number(), 2048),
    }),
  );
}

export type Settings = v.InferOutput<ReturnType<typeof settingsSchema>>;

/** Stored settings, with the defaults for what is missing or invalid. */
export const readSettings = (stored: unknown): Settings => v.parse(settingsSchema(), stored);

/** Whom the settings have judge: the connection chosen for it, or the first that has a decision model while none is chosen. */
export const judgeChoice = (settings: Settings): AiChoice =>
  settings.decisionCredential
    ? { kind: 'explicit', id: settings.decisionCredential }
    : { kind: 'automatic' };

/** Whom the settings have write: the connection chosen for it, or the provider's first while none is chosen. */
export const writerChoice = (settings: Settings): AiChoice =>
  settings.credential
    ? { kind: 'explicit', id: settings.credential, provider: settings.provider }
    : { kind: 'automatic', provider: settings.provider };

export const PLUGIN = { id: 'footer-fill', name: '잘린 하단 채우기' };
const JUDGE: AiFeatureRef = { plugin: PLUGIN.id, feature: 'judge' };
const WRITER: AiFeatureRef = { plugin: PLUGIN.id, feature: 'write' };

/**
 * What the settings have the plugin ask of which connection, for the ai plugin's list of the
 * features that use each. `open` opens the plugin's screen in the app's settings.
 */
export function featuresOf(settings: Settings, open?: () => void): Array<AiFeature> {
  const shared = {
    chats: { enabled: settings.chats.length },
    settings: { place: `앱 설정 > ${PLUGIN.name}`, open },
  };
  return [
    {
      ...shared,
      id: JUDGE.feature,
      label: '하단이 잘렸는지 판단',
      operation: 'decide',
      choice: judgeChoice(settings),
      model: settings.decisionModel,
      sends: ['앞선 응답 3개의 끝부분', '새 응답의 끝부분'],
    },
    {
      ...shared,
      id: WRITER.feature,
      label: '잘린 하단 작성',
      operation: 'generate',
      choice: writerChoice(settings),
      model: settings.model,
      sends: ['앞선 응답 3개의 끝부분', '새 응답 전체'],
    },
  ];
}

/** How much of each earlier reply's end the models read. Footers are at the end. */
const EARLIER_TAIL = 1500;
/** How much of the new reply's end the decision model reads. */
const NEW_TAIL = 2500;
const EARLIER_REPLIES = 3;
/** The writing model's answer when nothing is missing. */
const NONE = 'NONE';

const tail = (text: string, length: number) =>
  text.length > length ? `…${text.slice(-length)}` : text;

/** What the writing model is asked. */
function writerPrompt(earlier: ReadonlyArray<string>, reply: string): string {
  const endings = earlier
    .map((text, index) => `--- ${index + 1} ---\n${tail(text, EARLIER_TAIL)}`)
    .join('\n\n');
  return `${WRITER_INSTRUCTION}\n\n[EARLIER REPLY ENDINGS]\n${endings}\n\n[NEW REPLY]\n${reply}`;
}

/**
 * The writing model's answer as the text to append, or '' when it says nothing is missing. A model
 * that starts by repeating the end of the reply has that repetition dropped: at least 8 characters
 * of it, or the whole cut-off last line, however short.
 */
function continuationOf(reply: string, answer: string): string {
  const text = answer.trimEnd();
  if (!text.trim() || text.trim() === NONE) {
    return '';
  }
  for (let length = Math.min(text.length, reply.length, 400); length >= 2; length--) {
    const wholeLine = reply.length === length || reply[reply.length - length - 1] === '\n';
    if ((length >= 8 || wholeLine) && reply.endsWith(text.slice(0, length))) {
      return text.slice(length);
    }
  }
  return text;
}

export type Tone = 'ok' | 'error' | 'plain';

/** What happened to the last reply the plugin looked at. */
export interface Outcome {
  at: number;
  text: string;
  tone: Tone;
}

export interface FillerDeps {
  ai: Pick<Ai, 'resolve' | 'describeModel' | 'generate' | 'decide'>;
  chat: Pick<CrackChat, 'fetchLogs' | 'readMessage' | 'patchMessage'>;
  /** Shows a message's new text in the chat's screen. */
  show: (chatId: string, messageId: string, content: string) => void;
  /** Keeps what writes on in the chat from reaching Crack's server until the promise settles. */
  hold?: (chatId: string, until: Promise<unknown>) => void;
  settings: () => Settings;
  warn: (message: string) => void;
  /** Tells the user a reply was filled in. */
  notify: (message: string) => void;
  wait?: (ms: number) => Promise<void>;
}

export interface Filler {
  /** The story finished a reply in the story chat. Looks at it when the chat turned the plugin on. */
  onReply(chatId: string, reply: RawChatMessage): void;
  /** The user asks Crack to write on in the chat, after `prevMessageId` or else after its newest message. */
  onLeaving(chatId: string, by: WritesOn, prevMessageId?: string): void;
  /** What happened to the last reply it looked at, in any chat. */
  last: () => Outcome | null;
  /** Calls back when the last outcome changes. Returns the undo. */
  onChange: (listener: () => void) => () => void;
}

/** Crack's server can list a reply a few seconds after its socket delivered it. */
const NOT_LISTED_RETRY_MS = 3000;
/** How many of the chat's newest messages are read. */
const RECENT = 2 * EARLIER_REPLIES + 4;
const CONTINUED = '그사이 응답이 이어서 생성되어 채우지 않음';

export function createFiller(deps: FillerDeps): Filler {
  const { ai, chat, warn } = deps;
  const wait = deps.wait || sleep;
  const seen = new Set<string>();
  /** For each chat, the newest reply it looks at. */
  const newest = new Map<string, string>();
  /** What the user asked Crack to write on with after a reply. Once it is 'continue', it stays that. */
  const askedAfter = new Map<string, WritesOn>();
  const listeners = new Set<() => void>();
  let last: Outcome | null = null;
  let queue: Promise<void> = Promise.resolve();

  /** The probability, in percent, that the footer is cut off, or null when the decision model cannot say. */
  async function cutOffOdds(
    settings: Settings,
    earlier: Array<string>,
    reply: string,
  ): Promise<number | null> {
    const judge = ai.resolve('decide', judgeChoice(settings));
    if (!judge.ok) {
      return null;
    }
    const { id: credential } = judge.connection;
    const model = ai.describeModel('decide', { connection: credential }, settings.decisionModel);
    const answer = await ai.decide(
      {
        earlier_reply_endings: earlier.map((text) => tail(text, EARLIER_TAIL)),
        new_reply_ending: tail(reply, NEW_TAIL),
      },
      { footer_cut_off: FOOTER_QUESTION },
      {
        credential,
        model: model?.listed ? model.id : undefined,
        feature: JUDGE,
      },
    );
    if (!answer.ok) {
      warn(`The decision model failed, so the writing model decides: ${answer.error.message}`);
      return null;
    }
    return Math.round(answer.value.probabilities.footer_cut_off * 100);
  }

  /**
   * Whether the user had Crack continue the reply, also while the continuation is still written.
   * When nothing was asked for in this app, a reply stored right after it was asked for elsewhere.
   */
  function isContinued(replyId: string, logs: ReadonlyArray<RawChatMessage>): boolean {
    const asked = askedAfter.get(replyId);
    if (asked) {
      return asked === 'continue';
    }
    const at = logs.findIndex((message) => message.id === replyId);
    const next = at < 0 ? undefined : logs[at + 1];
    return !!next && next.role.toLowerCase() === 'assistant' && !isEventMessage(next);
  }

  /**
   * Stores the filled reply in place of the one the models read. 'continued' when the user had Crack
   * continue it, and 'edited' when Crack holds another text by now, which stays. A reply Crack does
   * not list yet is a 404, as it is to a PATCH. What the user asks for during the PATCH goes out
   * after it, so Crack continues the filled reply and not the cut-off one.
   */
  async function store(
    chatId: string,
    reply: RawChatMessage,
    filled: string,
  ): Promise<'continued' | 'edited' | Awaited<ReturnType<CrackChat['patchMessage']>>> {
    const logs = await chat.fetchLogs(chatId, RECENT);
    const stored = await chat.readMessage(chatId, reply.id);
    if (isContinued(reply.id, logs)) {
      return 'continued';
    }
    if (!stored) {
      return { ok: false, status: 404, error: '응답을 찾지 못함' };
    }
    if (stored.content !== reply.content) {
      return 'edited';
    }
    const patched = chat.patchMessage(chatId, reply.id, filled);
    deps.hold?.(chatId, patched);
    return patched;
  }

  async function fill(
    chatId: string,
    reply: RawChatMessage,
    report: (text: string, tone?: Tone) => void,
  ): Promise<void> {
    const settings = deps.settings();
    const logs = await chat.fetchLogs(chatId, RECENT);
    if (isContinued(reply.id, logs)) {
      return report(CONTINUED);
    }
    const earlier = logs
      .filter(
        (message) =>
          message.role.toLowerCase() === 'assistant' &&
          message.id !== reply.id &&
          !isEventMessage(message),
      )
      .slice(-EARLIER_REPLIES)
      .map((message) => message.content);
    if (!earlier.length) {
      return report('앞선 응답이 없어 비교할 하단이 없음');
    }

    // Without a connection to write with, the reply is not sent to be judged either.
    const writer = () => ai.resolve('generate', writerChoice(settings));
    const unable = writer();
    if (!unable.ok) {
      return report(`작성 모델을 부를 수 없음: ${unable.reason}`, 'error');
    }
    const odds = await cutOffOdds(settings, earlier, reply.content);
    if (odds !== null && odds < settings.threshold) {
      return report(`하단이 잘렸을 확률 ${odds}%: 그대로 둠`);
    }
    const judged = odds === null ? '' : `잘렸을 확률 ${odds}%, `;
    if (isContinued(reply.id, logs)) {
      return report(judged + CONTINUED);
    }

    // The user may have removed the connection while the decision model answered.
    const chosen = writer();
    if (!chosen.ok) {
      return report(`작성 모델을 부를 수 없음: ${chosen.reason}`, 'error');
    }
    const answer = await ai.generate(writerPrompt(earlier, reply.content), {
      credential: chosen.connection.id,
      model: settings.model || undefined,
      reasoning: settings.reasoning,
      reasoningBudget: settings.reasoningBudget,
      maxRetries: 1,
      timeoutMs: 90_000,
      feature: WRITER,
    });
    if (!answer.ok) {
      return report(`작성 모델 실패: ${answer.error.message}`, 'error');
    }
    const continuation = continuationOf(reply.content, answer.value.text);
    if (!continuation) {
      return report(`${judged}작성 모델이 채울 내용이 없다고 답함`);
    }

    const filled = reply.content + continuation;
    let result = await store(chatId, reply, filled);
    if (typeof result === 'object' && !result.ok && result.status === 404) {
      await wait(NOT_LISTED_RETRY_MS);
      result = await store(chatId, reply, filled);
    }
    if (result === 'continued') {
      return report(judged + CONTINUED);
    }
    if (result === 'edited') {
      return report(`${judged}그사이 응답이 수정되어 채우지 않음`);
    }
    if (!result.ok) {
      return report(
        `크랙이 고친 응답을 받지 않음 (${result.status} ${result.error || ''})`.trim(),
        'error',
      );
    }
    deps.show(chatId, reply.id, filled);
    deps.notify('잘린 하단을 채움');
    report(`${judged}하단을 ${continuation.length}자 채움`, 'ok');
  }

  return {
    onReply(chatId, reply) {
      if (!deps.settings().chats.includes(chatId) || seen.has(reply.id) || !reply.content.trim()) {
        return;
      }
      seen.add(reply.id);
      newest.set(chatId, reply.id);
      const report = (text: string, tone: Tone = 'plain') => {
        last = { at: Date.now(), text, tone };
        listeners.forEach((listener) => listener());
      };
      queue = queue.then(() =>
        fill(chatId, reply, report).catch((error: unknown) => {
          warn(`Filling reply ${reply.id} failed: ${errorMessage(error)}`);
          report(`채우지 못함: ${errorMessage(error)}`, 'error');
        }),
      );
    },
    onLeaving(chatId, by, prevMessageId) {
      const replyId = (by === 'continue' && prevMessageId) || newest.get(chatId);
      if (replyId && askedAfter.get(replyId) !== 'continue') {
        askedAfter.set(replyId, by);
      }
    },
    last: () => last,
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}
