// The response refiner: when the story has written a reply, a model checks it against the chat's
// lore, Crack's memory of the chat, and the last turns, and corrects what contradicts them or was
// cut off. A correction is applied at once or shown to the user first, as the settings say.
// Follows the userscript's refiner (its core, queue, and observer modules), with two differences.
// Crack's socket says when a reply is finished, so nothing polls the chat. And when the settings
// ask for it, a decision model (Gemini Decision, GPT-6 Luna, or one on OpenRouter such as Jev) says
// first how likely the reply needs correcting, and a reply it is sure of is not sent to the checking model.
import { uid } from 'uid/single';
import {
  buildCallChangeContext,
  buildDynamicPrompt,
  buildRefineContext,
  buildRefinePrompt,
  defaultRefinerPrompt,
  echoesUserMessage,
  formatMemories,
  matchEntriesByTrigger,
  normalizeRefinerText,
  renderLoreForRefiner,
} from '../core/refine.ts';
import { hybridSearch } from '../core/search.ts';
import type { Config } from '../defaults.ts';
import type { CrackChat } from '../platform/crack.ts';
import type { Ai } from '../../../ai/src/api.ts';
import { type Decide, decisionChoice } from '../providers/decide.ts';
import { buildEmbeddingOpts, type EmbedTexts } from '../providers/embed.ts';
import { buildGenerationOpts, featureModel, type Generate } from '../providers/generate.ts';
import { parseJsonLoose } from '../providers/json.ts';
import type { Store } from '../store/store.ts';
import {
  type CallCost,
  chatKeyOf,
  type ChatMessage,
  type ChatRef,
  type LoreEntry,
  type RawChatMessage,
  type RefLogItem,
} from '../types.ts';
import { errorMessage, isRecord, sleep } from '../../../lib/util.ts';
import type { ChatState } from './chat-state.ts';
import { alwaysOurs, type Claim } from './cleanup.ts';

/** How a message to the user should read: something is happening, it went well, or it did not. */
export type NoticeTone = 'info' | 'ok' | 'error';

export interface RefinerDeps {
  store: Store;
  state: ChatState;
  chat: CrackChat;
  embedTexts: EmbedTexts;
  generate: Generate;
  decide: Decide;
  /** Which of the ai plugin's connections a stored choice stands for now, or why none. */
  resolve: Ai['resolve'];
  warn: (message: string) => void;
  /** Shows what the refiner is doing, or clears it with null. */
  status?: (text: string | null) => void;
  /** Tells the user what the refiner did. */
  notify?: (message: string, tone: NoticeTone) => void;
  /** Shows a corrected reply in the chat on screen. */
  showMessage?: (messageId: string, content: string) => void;
  now?: () => number;
  wait?: (ms: number) => Promise<void>;
  /** Tells a chat that uses the other memory plugin from this plugin's own. Without it every chat is this plugin's. */
  claim?: Claim;
}

/** What the refiner is doing, for the settings screen. */
export interface RefinerStatus {
  state: 'idle' | 'off' | 'queued' | 'running' | 'skipped' | 'error';
  detail: string;
  /** When it got there, or 0 before anything happened. */
  at: number;
  queue: number;
  busy: boolean;
}

/** A correction that waits for the user's answer. */
export interface Proposal {
  chat: ChatRef;
  reason: string;
  /** The corrected reply. */
  text: string;
}

export interface Refiner {
  /** Called when the story has finished a reply. Checks it when the refiner is on. */
  onReply(chat: ChatRef, reply: RawChatMessage | null): void;
  /** Checks the chat's last reply now, also when it was checked before or the refiner is off. */
  runManual(chat: ChatRef): Promise<void>;
  status(): RefinerStatus;
  proposal(): Proposal | null;
  /** Calls back when the proposal changes. Returns the undo. */
  onProposal(listener: (proposal: Proposal | null) => void): () => void;
  /** Answers the proposal: the text to store as the reply, which the user may have edited, or null to keep the reply. */
  answer(text: string | null): Promise<void>;
  /** Forgets which replies of the chat were checked. */
  clearProcessed(chat: ChatRef): void;
  /** Drops the chat's waiting replies and its unanswered proposal. A check in progress for it changes nothing. */
  cancel(chatId: string): void;
  stop(): void;
}

/** What the checking model said about a reply. */
export type Verdict =
  | { kind: 'pass'; reason: string }
  | { kind: 'refined'; text: string; reason: string }
  /** The answer could not be used. `result` is the log line, `notice` what the user is told. */
  | { kind: 'error'; result: string; reason?: string; notice: string };

/**
 * Reads the model's answer, which is its text: every field is checked here, and nowhere after.
 * `recentMsgs` are the messages the model saw, to catch one of the user's handed back as the reply.
 */
export function readVerdict(
  answer: string,
  passWord: string,
  original: string,
  recentMsgs: ChatMessage[],
): Verdict {
  const text = answer.trim();
  if (text.includes(passWord) && text.length < passWord.length + 10)
    return { kind: 'pass', reason: 'PASS' };
  const parsed = parseJsonLoose(
    text
      .replace(/^```json\s*/i, '')
      .replace(/\s*```$/i, '')
      .trim(),
  );
  if (!parsed)
    return {
      kind: 'error',
      result: `Parsing Error: ${text.slice(0, 50)}`,
      notice: '에리: 응답 해석 실패, 원본 유지',
    };
  const fields = isRecord(parsed) ? parsed : {};
  const reason = typeof fields.reason === 'string' ? fields.reason : '';
  if (fields.pass === true) return { kind: 'pass', reason: reason || 'PASS' };
  const replacements: unknown[] = Array.isArray(fields.replacements) ? fields.replacements : [];
  const whole = typeof fields.refined_text === 'string' ? fields.refined_text : '';
  // In JSON mode a model cannot answer with the bare pass word, so it may put it in the reason instead.
  if (!fields.replacements && !whole && reason.trim() === passWord)
    return { kind: 'pass', reason: 'PASS' };
  if (!fields.replacements && !whole)
    return {
      kind: 'error',
      result: '응답 구조 불명',
      reason: reason || '(이유 없음)',
      notice: '에리: 응답 구조 불명',
    };

  let corrected = original;
  if (replacements.length) {
    for (const replacement of replacements) {
      if (!isRecord(replacement)) continue;
      const { from, to } = replacement;
      if (
        typeof from !== 'string' ||
        !from ||
        (typeof to !== 'string' && typeof to !== 'number') ||
        !original.includes(from)
      )
        continue;
      corrected = corrected.replace(from, () => String(to));
    }
  } else if (whole) {
    corrected = whole;
  }
  if (normalizeRefinerText(corrected) === normalizeRefinerText(original))
    return { kind: 'pass', reason: reason || '교정 대상 변경 없음' };
  if (echoesUserMessage(corrected, recentMsgs))
    return { kind: 'pass', reason: '유저 입력이 교정본으로 반환되어 원본 유지' };
  return { kind: 'refined', text: corrected, reason };
}

/** The prompt the settings call for: built from the chosen topics, or the stored one. */
export function refinerPromptOf(config: Config): string {
  return config.refinerUseDynamic
    ? buildDynamicPrompt(config.refinerTopics)
    : config.refinerCustomPrompt || defaultRefinerPrompt();
}

/** What the decision model is asked about a reply before the refiner checks it. */
const CORRECTION_QUESTION = {
  instructions:
    'Does new_speech, the latest reply of a roleplay story, need correcting? recent_context is the chat before it; its user messages are reference, never text to correct.',
  criteria: {
    true: "new_speech contradicts lore, memory, or recent_context, such as a fact, a character's state or relationship, or how characters now address each other, or it is cut off or broken.",
    false: 'new_speech agrees with lore, memory, and recent_context, and it is complete.',
  },
} as const;

const PROCESSED = 'speech-refiner-processed:';
const MAX_PROCESSED = 50;
/** A check that takes longer than this is given up on, so one stuck request cannot hold up the next reply. */
const CHECK_TIMEOUT_MS = 200000;
/** Crack's server can list a reply a few seconds after its socket delivered it. */
const NOT_LISTED_RETRY_MS = 3000;

interface Job {
  chat: ChatRef;
  reply: RawChatMessage;
}

export function createRefiner(deps: RefinerDeps): Refiner {
  const { store, state, chat, embedTexts, generate, decide, warn } = deps;
  const { db, settings, values } = store;
  const now = deps.now || (() => Date.now());
  const wait = deps.wait || sleep;
  const showStatus = deps.status || (() => {});
  const notify = deps.notify || (() => {});
  const showMessage = deps.showMessage || (() => {});
  const claim = deps.claim || alwaysOurs;

  const queue: Job[] = [];
  let working = false;
  let stopped = false;
  let last: Pick<RefinerStatus, 'state' | 'detail' | 'at'> = { state: 'idle', detail: '', at: 0 };
  let statusTimer: ReturnType<typeof setTimeout> | undefined;
  /** The replies being checked, so a manual check and an automatic one do not both edit a reply. */
  const checking = new Set<string>();

  /** The proposal the user has not answered, and how to store the text they choose. */
  let pending: { proposal: Proposal; apply(text: string): Promise<void>; done(): void } | null =
    null;
  const proposalListeners = new Set<(proposal: Proposal | null) => void>();
  function setPending(next: typeof pending): void {
    pending = next;
    proposalListeners.forEach((listener) => {
      try {
        listener(next ? next.proposal : null);
      } catch (error) {
        warn(`A refiner listener failed: ${errorMessage(error)}`);
      }
    });
  }

  function setState(next: RefinerStatus['state'], detail: string): void {
    last = { state: next, detail, at: now() };
  }

  /** Shows a status, and clears it after a while when it is the last word on a check. */
  function status(text: string | null, clearAfterMs = 0): void {
    clearTimeout(statusTimer);
    showStatus(text);
    if (text && clearAfterMs) statusTimer = setTimeout(() => showStatus(null), clearAfterMs);
  }

  // Which replies were checked, per chat, by message ID. Kept under the userscript's storage key.
  const processedIds = (chatId: string) => values.get<string[]>(PROCESSED + chatId, []);
  function markProcessed(chatId: string, messageId: string): void {
    const ids = processedIds(chatId);
    if (!ids.includes(messageId))
      values.set(PROCESSED + chatId, ids.concat(messageId).slice(-MAX_PROCESSED));
  }

  /** The lore the model checks the reply against, as text. */
  async function loreFor(
    config: Config,
    chatKey: string,
    reply: string,
    recentMsgs: ChatMessage[],
  ): Promise<{ text: string; entries: LoreEntry[] }> {
    const activePacks = state.activePacks(chatKey);
    const entries = activePacks.length
      ? db.entries.filter((entry) => activePacks.includes(entry.packName))
      : [];
    if (!entries.length) return { text: '활성화된 로어 없음.', entries };
    let chosen: LoreEntry[] = [];
    if (config.refinerLoreMode === 'semantic' && config.embeddingEnabled) {
      try {
        const embeddingOpts = buildEmbeddingOpts(
          config,
          deps.resolve,
          {},
          { feature: 'embed', chatKey },
        );
        const found = await hybridSearch(
          reply,
          recentMsgs,
          entries,
          {
            scanRange: config.refinerMatchTurns || 5,
            strictMatch: true,
            similarityMatch: true,
            embeddingEnabled: true,
            embeddingWeight: 0.5,
          },
          {
            embedQuery: embeddingOpts.credential
              ? async (text) =>
                  (await embedTexts([text], { ...embeddingOpts, taskType: 'RETRIEVAL_QUERY' }))[0]
              : undefined,
            embeddings: (ids) => {
              const wanted = new Set(ids);
              return db.embeddings.filter((row) => wanted.has(row.entryId));
            },
            warn,
          },
        );
        chosen = found.scored.slice(0, 10).map((row) => row.entry);
      } catch (error) {
        warn(`The refiner's lore search failed, matching trigger words: ${errorMessage(error)}`);
      }
    }
    if (!chosen.length) {
      // Lore the user wrote counts only when the chat mentions it. Extracted lore is the chat's own, so by default all of it counts.
      const extractedPacks = config.autoPacks;
      const written = entries.filter((entry) => !extractedPacks.includes(entry.packName));
      const extracted = entries.filter((entry) => extractedPacks.includes(entry.packName));
      chosen = matchEntriesByTrigger(written, recentMsgs, reply).concat(
        config.refinerLoreMode === 'matchedOnly'
          ? matchEntriesByTrigger(extracted, recentMsgs, reply)
          : extracted,
      );
    }
    return {
      text: chosen.length ? renderLoreForRefiner(chosen) : '(키워드 매칭된 로어 없음)',
      entries,
    };
  }

  /**
   * The decision model's probability that a reply needs correcting, with the model that gave it,
   * or null when none can say, so that the refiner checks the reply.
   */
  async function correctionOdds(
    config: Config,
    chatKey: string,
    about: Record<string, string>,
  ): Promise<{ probability: number; model: string; cost: CallCost | null } | null> {
    const choice = decisionChoice(config, deps.resolve);
    if ('reason' in choice) {
      warn(`The refiner cannot ask its decision model (${choice.reason}), so it checks the reply.`);
      return null;
    }
    const result = await decide({
      credential: choice.credential.id,
      model: choice.model,
      state: about,
      questions: { needs_correction: CORRECTION_QUESTION },
      costContext: { feature: 'refineDecision', chatKey },
    });
    if ('error' in result) {
      warn(`The refiner's decision model failed, so it checks the reply: ${result.error}`);
      return null;
    }
    return { probability: result.nouls.needs_correction, model: choice.model, cost: result.cost };
  }

  /** Stores the corrected reply on Crack's server and shows it in the chat. */
  async function apply(job: Job, text: string, reason: string): Promise<void> {
    const { chatId } = job.chat;
    try {
      let result = await chat.patchMessage(chatId, job.reply.id, text);
      if (!result.ok && result.status === 404) {
        await wait(NOT_LISTED_RETRY_MS);
        result = await chat.patchMessage(chatId, job.reply.id, text);
      }
      if (!result.ok) {
        warn(
          `Crack did not store the corrected reply ${job.reply.id}: ${result.status} ${result.error || ''}`,
        );
        notify(`에리: 서버 수정 실패 (${result.status})`, 'error');
        return;
      }
      markProcessed(chatId, job.reply.id);
      showMessage(job.reply.id, text);
      notify(`에리가 고침 — ${reason}`, 'ok');
    } catch (error) {
      warn(`Applying a corrected reply failed: ${errorMessage(error)}`);
      notify('에리: 수정 중 오류', 'error');
    }
  }

  /**
   * Checks one reply. `requested` is the reply a socket delivered, or null to check the chat's
   * last one. Resolves when the check is over, which for a proposal is before the user answers.
   */
  async function check(
    ref: ChatRef,
    requested: RawChatMessage | null,
    force: boolean,
  ): Promise<void> {
    const config = settings.config;
    if (!config.refinerEnabled && !force) return;
    const { chatId } = ref;
    const mine = claim(chatId);
    if (!mine()) return;
    status('에리가 문장 훑는 중');
    const chatKey = chatKeyOf(chatId);
    const matchTurns = config.refinerMatchTurns || 5;
    const turns = config.refinerContextTurns;
    const skip = (detail: string) => {
      setState('skipped', detail);
      status(null);
    };

    // One read of the chat serves the target, the lore search, and the context.
    let logs: RawChatMessage[] = [];
    try {
      logs = await chat.fetchLogs(chatId, Math.max(4, 2 * matchTurns, 2 * turns + 2));
    } catch (error) {
      warn(`The refiner cannot read the chat log: ${errorMessage(error)}`);
    }
    const lastReply = logs
      .slice()
      .reverse()
      .find((message) => message.role.toLowerCase() === 'assistant');
    let target = lastReply && lastReply.content.trim() ? lastReply : null;
    if (requested) {
      const listed = logs.some((message) => message.id === requested.id);
      // A reply the server does not list yet is still the newest; one it lists below another is not.
      if (target && target.id !== requested.id && listed) return skip('지난 AI 응답 교정 생략');
      if (!listed) target = requested.content.trim() ? requested : null;
    }
    if (!target) return skip('AI 응답을 찾지 못함');

    const lock = `${chatId}:${target.id}`;
    if (checking.has(lock)) return skip('중복 교정 요청 생략');
    checking.add(lock);
    let held = false;
    const reply = target.content;
    const job: Job = { chat: ref, reply: target };
    const model = featureModel(config, 'refinerModel', 'gemini-3-flash-preview');
    let elapsedMs = 0;
    const log = (item: Omit<RefLogItem, '_id' | 'time' | 'original' | 'elapsedMs'>) => {
      state.addRefLog(chatKey, {
        _id: `${now()}-${uid(4)}`,
        time: new Date(now()).toLocaleTimeString(),
        original: reply,
        model,
        elapsedMs,
        ...item,
      });
    };

    try {
      const recentMsgs: ChatMessage[] = logs.map((message) => ({
        role: message.role,
        message: message.content,
      }));
      const lore = await loreFor(
        config,
        chatKey,
        reply,
        recentMsgs.slice(-Math.max(4, 2 * matchTurns)),
      );

      status('에리가 기억 꺼내는 중');
      const memory = formatMemories(await chat.memories(chatId));

      const contextMsgs = turns > 0 ? recentMsgs.slice(-(2 * turns + 2)) : [];
      const callContext = buildCallChangeContext(lore.entries, contextMsgs);
      const context =
        (buildRefineContext(contextMsgs, reply, turns) || '최근 대화 내역 없음.') +
        (callContext ? `\n\n${callContext}` : '');

      if (config.refinerDecisionEnabled) {
        status('에리가 교정 필요한지 판단 중');
        const started = now();
        const decision = await correctionOdds(config, chatKey, {
          lore: lore.text,
          memory: memory || '메모리 없음.',
          recent_context: context,
          new_speech: reply,
        });
        if (!mine()) {
          status(null);
          return;
        }
        if (decision && decision.probability * 100 < config.refinerDecisionThreshold) {
          elapsedMs = now() - started;
          log({
            result: 'PASS',
            isPass: true,
            reason: `판단 모델: 교정 필요 확률 ${Math.round(decision.probability * 100)}%`,
            model: decision.model,
            cost: decision.cost,
          });
          setState('idle', '교정할 내용 없음');
          status('에리: 이상 없음', 2000);
          return;
        }
      }

      const passWord = config.refinerPassKeyword || 'PASS';
      const slow =
        config.autoExtApiType === 'deepseek' ||
        config.autoExtApiType === 'anthropic' ||
        config.autoExtApiType === 'openrouter' ||
        config.autoExtApiType === 'openai' ||
        config.autoExtApiType === 'codex' ||
        config.autoExtApiType === 'antigravity';
      const opts = buildGenerationOpts(
        config,
        { model, maxRetries: 1, timeoutMs: slow ? 90000 : 60000 },
        { feature: 'refine', chatKey },
      );
      const deepSeek = opts.apiType === 'deepseek';
      const prompt = buildRefinePrompt(
        refinerPromptOf(config),
        { lore: lore.text, memory: memory || '메모리 없음.', context, message: reply, passWord },
        deepSeek,
      );

      status(deepSeek ? '에리가 딥식이에게 묻는 중' : '에리가 잼민이에게 묻는 중');
      notify(deepSeek ? '에리가 딥식이로 응답 검수 중' : '에리가 응답 검수 중', 'info');
      const started = now();
      const answer = await generate(prompt, opts);
      elapsedMs = now() - started;
      if (!mine()) {
        status(null);
        return;
      }
      const cost = answer.cost || null;
      if (!answer.text) {
        // Logged once, with what the API said. The userscript logs it a second time as an error of its own.
        log({
          result: `API Error: ${answer.error || 'AI 응답 없음'}`,
          isError: true,
          api: { status: answer.status, error: answer.error, retries: answer.retries },
          cost,
        });
        status(null);
        notify(`에리: 교정 실패 — ${answer.error || 'AI 응답 없음'}`, 'error');
        return;
      }

      const verdict = readVerdict(answer.text, passWord, reply, contextMsgs);
      if (verdict.kind === 'pass') {
        log({ result: 'PASS', isPass: true, reason: verdict.reason, cost });
        setState('idle', '교정할 내용 없음');
        status('에리: 이상 없음', 2000);
        return;
      }
      if (verdict.kind === 'error') {
        log({ result: verdict.result, isError: true, reason: verdict.reason, cost });
        status(null);
        notify(verdict.notice, 'error');
        return;
      }
      log({
        result: 'Refined',
        isPass: false,
        refined: verdict.text,
        reason: verdict.reason,
        cost,
      });
      status('에리가 뭔가 발견', 3000);

      if (config.refinerAutoMode) {
        await apply(job, verdict.text, verdict.reason);
      } else if (pending) {
        // One question at a time: this correction stays in the log.
        notify('에리: 제안을 로그에 보관함', 'info');
      } else {
        held = true;
        setPending({
          proposal: { chat: ref, reason: verdict.reason, text: verdict.text },
          apply: (text) => apply(job, text, verdict.reason),
          done: () => checking.delete(lock),
        });
      }
    } catch (error) {
      log({ result: `System Error: ${errorMessage(error)}`, isError: true });
      status(null);
      notify(`에리: 교정 실패 — ${errorMessage(error)}`, 'error');
    } finally {
      if (!held) checking.delete(lock);
    }
  }

  /** Checks the waiting replies one at a time, pausing while a proposal waits for the user. */
  async function work(): Promise<void> {
    if (working) return;
    working = true;
    try {
      while (queue.length && !pending && !stopped) {
        const job = queue.shift()!;
        if (processedIds(job.chat.chatId).includes(job.reply.id)) {
          setState('skipped', '이미 교정한 응답');
          continue;
        }
        markProcessed(job.chat.chatId, job.reply.id);
        setState('running', 'AI 교정 중');
        let timer: ReturnType<typeof setTimeout> | undefined;
        try {
          await Promise.race([
            check(job.chat, job.reply, false),
            new Promise<never>((_, reject) => {
              timer = setTimeout(
                () => reject(new Error('refineMessage 시간 초과')),
                CHECK_TIMEOUT_MS,
              );
            }),
          ]);
          if (last.state === 'running') setState('idle', '교정 완료');
        } catch (error) {
          status(null);
          setState('error', errorMessage(error));
        } finally {
          clearTimeout(timer);
        }
      }
    } finally {
      working = false;
    }
  }

  return {
    onReply(ref, reply) {
      if (stopped || !reply) return;
      if (!settings.config.refinerEnabled) {
        setState('off', '꺼짐');
        return;
      }
      if (
        processedIds(ref.chatId).includes(reply.id) ||
        queue.some((job) => job.reply.id === reply.id)
      )
        return;
      queue.push({ chat: ref, reply });
      setState('queued', '교정 대기열에 추가됨');
      void work();
    },

    async runManual(ref) {
      setState('running', 'AI 교정 중');
      await check(ref, null, true);
      if (last.state === 'skipped') throw new Error(last.detail);
      if (last.state === 'running') setState('idle', '교정 완료');
    },

    status: () => ({ ...last, queue: queue.length, busy: working }),
    proposal: () => (pending ? pending.proposal : null),
    onProposal(listener) {
      proposalListeners.add(listener);
      return () => proposalListeners.delete(listener);
    },
    async answer(text) {
      const answered = pending;
      if (!answered) return;
      setPending(null);
      try {
        if (text !== null) await answered.apply(text);
      } finally {
        answered.done();
        void work();
      }
    },

    clearProcessed(ref) {
      values.delete(PROCESSED + ref.chatId);
    },

    cancel(chatId) {
      for (let i = queue.length - 1; i >= 0; i--)
        if (queue[i].chat.chatId === chatId) queue.splice(i, 1);
      const dropped = pending?.proposal.chat.chatId === chatId ? pending : null;
      if (!dropped) return;
      setPending(null);
      dropped.done();
      void work();
    },

    stop() {
      stopped = true;
      queue.length = 0;
      clearTimeout(statusTimer);
    },
  };
}
