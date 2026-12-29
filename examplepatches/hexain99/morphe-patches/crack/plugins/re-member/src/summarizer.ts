// Rewrites what Crack's last update wrote into a story chat's summary memory with the player's own
// model: reads the cards and the turns to summarize, has the model write the cards anew, and stores
// them at once or once the player has looked them over.
//
// Crack takes a rewritten card for free only until the player's next message (memory.ts). When the
// player writes on in the chat, the draft is dropped and the work stops, except while cards are being
// stored (replacement.ts), for which the player's message waits.
import type { Ai } from '../../ai/src/api.ts';
import type { Room } from '../../chat/src/api.ts';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import type { StoredDocuments } from '../../lib/documents.ts';
import { errorMessage } from '../../lib/util.ts';
import { hasItems, memoryPage } from './memory.ts';
import { hasNote } from '../../lib/reply-notes.ts';
import { createRecords } from './records.ts';
import type { Backup } from './records.ts';
import { createReplacement, mustBeFinished, same } from './replacement.ts';
import type { Draft } from './replacement.ts';
import { instructionsOf, ownOf, roomOf, SUMMARY, writerChoice } from './settings.ts';
import type { Settings } from './settings.ts';
import { cardsOf, countsOf, problemsOf, writeCards } from './summary.ts';
import type { Card, Written } from './summary.ts';
import { checkpointFor, rangeOf } from './turns.ts';

const TIMEOUT_MS = 180_000;
const LONG_TERM = 10;
const MOST_UPDATES = 6;

const LEFT = '새 메시지를 보내 이번 요약의 무료 수정 기간이 끝났습니다.';

export interface Status {
  title: string;
  detail: string;
  tone: 'plain' | 'ok' | 'error';
}

export interface State {
  status: Status | null;
  /** What is being done, or null. */
  busy: 'reading' | 'writing' | 'storing' | null;
  draft: Draft | null;
  backup: Backup | null;
}

export interface SummarizerDeps {
  ai: Pick<Ai, 'resolve' | 'generate'>;
  request: CrackRequest;
  documents: StoredDocuments;
  settings: () => Settings;
  typed: (room: Room, messageId: string, content: string) => string | undefined;
  /** Keeps the player's next message from leaving until the promise settles. */
  hold: (room: Room, until: Promise<unknown>) => void;
  /** Has Crack show the memory as it is now. */
  shown: (chatId: string) => void;
  /** Tells the player how work they did not start ended. */
  notify: (message: string, tone: 'ok' | 'info' | 'error') => void;
  warn: (message: string) => void;
}

interface Job {
  controller: InstanceType<typeof AbortController>;
  /** Why the work was stopped, for the player to read. */
  reason: string;
}

interface Session {
  state: State;
  job?: Job;
  /** Whether the player wrote on since the last update that this app saw. */
  left: boolean;
}

const isAmong = (cards: ReadonlyArray<Card>, id: string) => cards.some((card) => card.id === id);

export type Summarizer = ReturnType<typeof createSummarizer>;

export function createSummarizer(deps: SummarizerDeps) {
  const { request, documents } = deps;
  const sessions = new Map<string, Session>();
  const listeners = new Set<() => void>();
  const IDLE: State = { status: null, busy: null, draft: null, backup: null };

  function sessionOf(chatId: string): Session {
    const session = sessions.get(chatId) ?? { state: IDLE, left: false };
    sessions.set(chatId, session);
    return session;
  }
  function show(chatId: string, change: Partial<State>) {
    const session = sessionOf(chatId);
    session.state = { ...session.state, ...change };
    listeners.forEach((listener) => listener());
  }
  const say = (chatId: string, title: string, detail = '', tone: Status['tone'] = 'plain') =>
    show(chatId, { status: { title, detail, tone } });

  const records = createRecords(documents, (chatId, { backup }) =>
    show(chatId, { backup: backup ?? null }),
  );

  /** Runs one piece of work for the chat at a time. Resolves to whether it was done. */
  async function run(
    { chatId }: Room,
    busy: NonNullable<State['busy']>,
    work: (check: () => void, job: Job) => Promise<void>,
  ): Promise<boolean> {
    const session = sessionOf(chatId);
    if (session.job) {
      return false;
    }
    const job: Job = { controller: new AbortController(), reason: '작업을 중단했습니다.' };
    session.job = job;
    const check = () => {
      if (job.controller.signal.aborted) {
        throw new Error(job.reason);
      }
    };
    show(chatId, { busy });
    try {
      await work(check, job);
      return true;
    } catch (error) {
      const stopped = job.controller.signal.aborted;
      if (!stopped) {
        deps.warn(`The summary of chat ${chatId} failed: ${errorMessage(error)}`);
      }
      say(chatId, '요약 보류', stopped ? job.reason : errorMessage(error), 'error');
      return false;
    } finally {
      session.job = undefined;
      show(chatId, { busy: null });
    }
  }

  /** Runs work that changes cards, for which the player's next message waits. */
  async function storing(room: Room, work: () => Promise<void>): Promise<void> {
    show(room.chatId, { busy: 'storing' });
    const done = work();
    deps.hold(room, done);
    try {
      await done;
    } finally {
      // Whether or not all of it was stored, the cards no longer read as the draft found them.
      show(room.chatId, { draft: null });
      deps.shown(room.chatId);
    }
  }

  const replacement = createReplacement({
    request,
    records,
    hasLeft: (chatId) => sessionOf(chatId).left,
    storing,
    progress: say,
  });
  async function replace(room: Room, draft: Draft, check: () => void): Promise<void> {
    await replacement.replace(room, draft, check);
    say(room.chatId, '교체 완료', `${countsOf(draft.cards)} 대조 완료`, 'ok');
  }

  /** What the summary is written from. */
  async function read(room: Room, check: () => void) {
    const { chatId } = room;
    say(chatId, '메모리 확인 중');
    if (!(await hasItems(request, chatId))) {
      throw new Error('이전 방식의 요약 메모리는 고칠 때마다 크래커가 들어 교체하지 않습니다.');
    }
    const record = await records.read(chatId);
    const memories = await replacement.readCards(chatId, check);
    const cards = cardsOf(memories);
    const { prefix } = deps.settings();
    const range = await rangeOf(request, chatId, {
      checkpoint: record.checkpoint,
      updates: record.updates,
      prefix,
      typed: (messageId, content) => deps.typed(room, messageId, content),
    });
    check();
    const longTerm = (await memoryPage(request, chatId, 'longTerm')).items
      .filter(({ title, summary }) => summary && !hasNote(title + summary))
      .slice(0, LONG_TERM);
    check();
    // The short-term cards from before this update: those Crack still lists, and those last replaced.
    const replaced = (record.backup?.phase === 'complete' ? record.backup.cards : [])
      .filter((card) => card.type === 'shortTerm' && !isAmong(cards, card.id))
      .map(({ after }) => after);
    const listed = memories.shortTerm.filter(
      (item) => item.generated && item.summary && !isAmong(cards, item.id),
    );
    const shortTerm = [...replaced, ...listed].filter(
      (card, at, all) => all.findIndex((other) => same(other, card)) === at,
    );
    return { record, range, sources: { cards, shortTerm, longTerm } };
  }
  async function write(room: Room, atOnce: boolean, check: () => void, job: Job): Promise<void> {
    const { chatId } = room;
    show(chatId, { draft: null });
    const settings = deps.settings();
    const connection = () => {
      const resolution = deps.ai.resolve('generate', writerChoice(settings));
      if (!resolution.ok) {
        throw new Error(`요약 모델을 부를 수 없음: ${resolution.reason}`);
      }
      return resolution.connection.id;
    };
    connection();
    const { record, range, sources } = await read(room, check);
    mustBeFinished(record.backup, sources.cards);
    if (!range.count) {
      throw new Error(`새로 요약할 대화가 없습니다. ${range.note}`);
    }
    const instructions = instructionsOf(ownOf(settings, chatId));
    const { storyTime } = roomOf(settings, chatId);
    show(chatId, { busy: 'writing' });
    say(chatId, '단기 기억·관계도·목표 작성 중', `${range.note}\n${countsOf(sources.cards)}`);
    const cards = await writeCards(
      { ...sources, logs: range.logs, storyTime },
      async (input) => {
        check();
        const answer = await deps.ai.generate(`${instructions}\n\n${input}`, {
          credential: connection(),
          model: settings.model || undefined,
          reasoning: settings.reasoning,
          reasoningBudget: settings.reasoningBudget,
          responseMimeType: 'application/json',
          timeoutMs: TIMEOUT_MS,
          signal: job.controller.signal,
          scope: chatId,
          feature: SUMMARY,
        });
        check();
        if (!answer.ok) {
          throw new Error(`요약 모델 실패: ${answer.error.message}`);
        }
        return answer.value.text;
      },
      (count) => say(chatId, '요약 교정 중', `${count}개 카드의 형식과 분량을 한 번에 교정합니다.`),
    );
    check();
    const draft: Draft = { cards, next: range.next };
    show(chatId, { draft });
    const flawed = cards.filter((card) => problemsOf(card).length).length;
    if (flawed) {
      return say(
        chatId,
        '교체 전 검토 필요',
        `${flawed}개 카드의 형식 또는 분량을 확인해 주세요.`,
        'error',
      );
    }
    if (atOnce) {
      return replace(room, draft, check);
    }
    say(
      chatId,
      '초안 준비 완료',
      `${countsOf(cards)}\n다음 메시지를 보내기 전까지 검토하고 교체하세요.`,
      'ok',
    );
  }

  return {
    state: (chatId: string): State => sessions.get(chatId)?.state ?? IDLE,
    onChange(listener: () => void) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
    /** Reads what is kept of the chat, for a screen to show. */
    open: (chatId: string) =>
      records
        .read(chatId)
        .catch((error: unknown) =>
          say(chatId, '요약 기록을 읽지 못함', errorMessage(error), 'error'),
        ),
    /** Crack finished a reply that it updated the memory with. */
    async updated(room: Room, turnKey: string): Promise<void> {
      const { chatId } = room;
      sessionOf(chatId).left = false;
      const { mode } = ownOf(deps.settings(), chatId);
      try {
        await records.change(chatId, ({ updates }) => ({
          updates: [turnKey, ...updates.filter((key) => key !== turnKey)].slice(0, MOST_UPDATES),
        }));
      } catch (error) {
        deps.warn(`Cannot keep the update of chat ${chatId}: ${errorMessage(error)}`);
      }
      if (mode === 'watch') {
        return say(chatId, '업데이트 알림 감지');
      }
      const done = await run(room, 'reading', (check, job) =>
        write(room, mode === 'apply', check, job),
      );
      const { status, draft } = sessionOf(chatId).state;
      if (!done) {
        deps.notify(`RE-Member 요약 보류 — ${status?.detail ?? ''}`, 'error');
      } else if (draft) {
        deps.notify(
          'RE-Member 요약 초안이 준비되었습니다 — 다음 메시지를 보내기 전에 검토하고 교체하세요.',
          'info',
        );
      } else {
        deps.notify('RE-Member가 요약 메모리를 교체했습니다.', 'ok');
      }
    },
    /** The player wrote on in the chat, which ends the free window. Cards being stored hold the message. */
    left({ chatId }: Room): void {
      const session = sessionOf(chatId);
      session.left = true;
      if (session.job && session.state.busy !== 'storing') {
        session.job.reason = LEFT;
        session.job.controller.abort();
      }
      if (session.state.draft && session.state.busy !== 'storing') {
        show(chatId, { draft: null });
        say(chatId, '이전 초안 만료', LEFT);
      }
    },
    /** Reads what a summary would be written from. Sends nothing to a model and changes nothing. */
    check: (room: Room) =>
      run(room, 'reading', async (check) => {
        const { range, sources } = await read(room, check);
        say(
          room.chatId,
          '업데이트 감지 확인',
          `${countsOf(sources.cards)}\n${range.note}\n지난 단기 ${sources.shortTerm.length}개 · 최근 장기 ${sources.longTerm.length}개\n조회만 완료 · 외부 전송 및 수정 없음`,
          'ok',
        );
      }),
    draft: (room: Room) => run(room, 'reading', (check, job) => write(room, false, check, job)),
    apply: (room: Room) =>
      run(room, 'reading', async (check) => {
        const { draft } = sessionOf(room.chatId).state;
        if (draft) {
          await replace(room, draft, check);
        }
      }),
    /** Changes a card of the draft as the player edits it. */
    edit(chatId: string, key: string, after: Written): void {
      const { draft } = sessionOf(chatId).state;
      if (draft) {
        show(chatId, {
          draft: {
            ...draft,
            cards: draft.cards.map((card) =>
              card.key === key ? { ...card, after, flaw: undefined } : card,
            ),
          },
        });
      }
    },
    /** Puts back what the last replaced cards read before. */
    restore: (room: Room) =>
      run(room, 'reading', async (check) => {
        const count = await replacement.restore(room, check);
        say(room.chatId, '원복 완료', `${count}개 카드 대조 완료`, 'ok');
      }),
    /** Has the next summary be of `count` turns, or start over from now for 0. */
    setCount: (room: Room, count: number) =>
      run(room, 'reading', async (check) => {
        const checkpoint = await checkpointFor(request, room.chatId, count);
        check();
        await records.change(room.chatId, () => ({ checkpoint }));
        show(room.chatId, { draft: null });
        say(
          room.chatId,
          count ? '요약 범위 변경 완료' : '카운트 초기화 완료',
          count ? `다음 요약은 최근 5턴을 뺀 ${count}턴을 다룹니다.` : '지금부터 새로 셉니다.',
          'ok',
        );
      }),
    stop(chatId: string): void {
      if (sessionOf(chatId).state.busy !== 'storing') {
        sessionOf(chatId).job?.controller.abort();
      }
    },
    stopAll(): void {
      sessions.forEach(({ job, state }) => state.busy !== 'storing' && job?.controller.abort());
    },
  };
}
