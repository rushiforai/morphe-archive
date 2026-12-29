// What the summary model is given and what it answers: Crack's short-term, relationship, and goal
// cards, each rewritten in place. The rules a card must follow are the userscript's.
import { hasNote } from '../../lib/reply-notes.ts';
import type { MemoryItem, MemoryType } from './memory.ts';
import type { LogLine } from './turns.ts';
import { isRecord, text } from '../../lib/util.ts';

export const CARD_TYPES = ['shortTerm', 'relationship', 'goal'] as const;
export type CardType = (typeof CARD_TYPES)[number];
export const CARD_NAMES: Record<CardType, string> = {
  shortTerm: '단기 기억',
  relationship: '관계도',
  goal: '목표',
};
const CODES: Record<CardType, string> = { shortTerm: 's', relationship: 'r', goal: 'g' };
export const BODY_LIMITS: Record<CardType, number> = {
  shortTerm: 300,
  relationship: 200,
  goal: 200,
};
export const TITLE_LIMIT = 20;

export interface Written {
  title: string;
  summary: string;
}

/** One of Crack's cards with what it is to read. */
export interface Card {
  type: CardType;
  /** What the model knows the card by, such as "s1". */
  key: string;
  id: string;
  before: Written;
  after: Written;
  /** What the answer's structure had wrong, which its text no longer shows. */
  flaw?: string;
}

export type Memories = Record<CardType, ReadonlyArray<MemoryItem>>;

/** The cards Crack's last update wrote, oldest first. Throws when they are not as Crack writes them. */
export function cardsOf(memories: Memories): Array<Card> {
  return CARD_TYPES.flatMap((type) => {
    const generated = memories[type].filter((item) => item.generated);
    const fresh = generated.filter((item) => item.fresh);
    const items = fresh.length ? fresh : generated;
    if (!items.length || (type === 'goal' && items.length > 1)) {
      throw new Error(`${CARD_NAMES[type]}에서 이번에 교체할 카드를 확인하지 못했습니다.`);
    }
    return [...items].reverse().map(({ id, title, summary }, at): Card => {
      const written = { title, summary };
      return { type, key: `${CODES[type]}${at + 1}`, id, before: written, after: written };
    });
  });
}

export const countsOf = (cards: ReadonlyArray<Card>): string =>
  CARD_TYPES.map(
    (type) => `${CARD_NAMES[type]} ${cards.filter((card) => card.type === type).length}개`,
  ).join(' · ');

const DATE_FIRST = /^\s*\d{3,4}[./-]\d{1,2}[./-]\d{1,2}(?:\s|$)/;

/** Whether the text starts with a date that exists and a time of day, as "0925.05.03 아침". */
function startsWithDate(body: string): boolean {
  const match =
    /^(\d{4})\.(\d\d)\.(\d\d) (?:새벽|아침|오전|점심|오후|저녁|밤)(?=$|[\s.,·。:/-])/.exec(body);
  if (!match) {
    return false;
  }
  const [year, month, day] = match.slice(1).map(Number);
  const leap = year % 400 === 0 || (year % 4 === 0 && year % 100 !== 0);
  const days = [31, leap ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31][month - 1] ?? 0;
  return year > 0 && day > 0 && day <= days;
}

/** Whether every sentence ends in a noun form such as "~했음", whose last letter closes with ㅁ. */
function endsInNouns(body: string): boolean {
  const sentences = body
    .replace(/^\d{4}\.\d\d\.\d\d\s+(?:새벽|아침|오전|점심|오후|저녁|밤)\.?\s*/, '')
    .replace(/“[^”]*”|‘[^’]*’|"[^"\n]*"|「[^」]*」/g, '인용')
    .split(/(?<=[가-힣])[.!?。]+(?=\s|$)|\n+/)
    .map((sentence) => sentence.trim())
    .filter(Boolean);
  return (
    sentences.length > 0 &&
    sentences.every((sentence) => {
      const bare = sentence.replace(/[ \t.…!?,。'"“”‘’』」\])]+$/g, '');
      const last = bare.charCodeAt(bare.length - 1);
      const syllable = last - '가'.charCodeAt(0);
      return bare !== '' && /[가-힣]$/.test(bare) && syllable % 28 === 16;
    })
  );
}

const PROFILE =
  /(?:나이|직위|직책|소속|신분|직업)\s*[:：=]|[(（]\s*\d{1,3}\s*(?:세|살)(?:[)）,\s·/])|(?:^|[\s,·])\d{1,3}(?:세|살)[ ·,][가-힣]{2,}(?:은|는|이|가)\s/;

/** What keeps a card from being stored, for the player and the model to read. */
export function problemsOf({ type, after: { title, summary }, flaw }: Card): Array<string> {
  const problems: Array<string> = [];
  const check = (wrong: boolean, problem: string) => wrong && problems.push(problem);
  check(
    type !== 'goal' && (!title || title.length > TITLE_LIMIT || /[\r\n]/.test(title)),
    '제목 1~20자',
  );
  check(!summary || summary.length > BODY_LIMITS[type], `본문 ${BODY_LIMITS[type]}자 이내`);
  if (type === 'shortTerm') {
    check(
      !startsWithDate(summary) || !/\S/.test(summary.slice(13).replace(/^[\s.,·。:/-]+/, '')),
      'YYYY.MM.DD 시간대와 실제 본문 필요',
    );
    check(!endsInNouns(summary), '각 문장을 ~임·~함·~했음 등 명사형으로 마무리');
    check(PROFILE.test(summary), '나이·소속·신분 소개 삭제');
  } else if (type === 'relationship') {
    const match = /^([^()（）\r\n]+)[(（]([^()（）\r\n]+)[)）]$/.exec(title);
    const [name = '', relation = ''] = match ? match.slice(1) : [];
    check(
      !name.trim() ||
        !relation.trim() ||
        /^(?:유저와의 관계|user와의 관계|관계|이름)$/i.test(relation.trim()),
      '이름(유저와의 관계) 형식 필요',
    );
    check(DATE_FIRST.test(summary), '연월일 머리말 삭제 후 상대별 관계 중심으로 작성');
  } else {
    check(DATE_FIRST.test(summary), '날짜로 시작하는 사건 요약을 최근 쟁점별로 압축');
    check(!/[·→]/.test(summary), '쟁점 · 현황 → 남은 조건 형식 필요');
  }
  if (flaw) {
    problems.push(flaw);
  }
  check(
    // eslint-disable-next-line no-control-regex
    hasNote(title + summary) || /[\u0000-\u0008\u000b\u000c\u000e-\u001f]/.test(title + summary),
    '주입 표식 또는 제어문자 제거',
  );
  return problems;
}

/** What the model may still better in a card: its problems, and a length far from what Crack's cards have. */
function remarksOf(card: Card): Array<string> {
  const remarks = problemsOf(card);
  if (card.type === 'shortTerm') {
    const { title, summary } = card.after;
    if (title.length < 15) {
      remarks.push('실제 사건의 핵심어가 더 있다면 제목을 18~20자로 보강');
    }
    if (summary.length < 281) {
      remarks.push('본문을 290자 가까이 보강');
    } else if (summary.length === 300) {
      remarks.push('본문을 290자 가까이 압축');
    }
  }
  return remarks;
}

export interface Sources {
  logs: ReadonlyArray<LogLine>;
  storyTime: string;
  /** Every card of this update, of which the relationships are context for the others. */
  cards: ReadonlyArray<Card>;
  shortTerm: ReadonlyArray<Written>;
  longTerm: ReadonlyArray<Written>;
}

/** What is sent with the instructions: a request for `slots`, or with `correcting` for better versions of them. */
function requestOf(sources: Sources, slots: ReadonlyArray<Card>, correcting: boolean): string {
  const written = ({ title, summary }: Written) => ({ title, summary });
  return JSON.stringify({
    task: 'summary',
    pass: correcting ? 2 : 1,
    logs: sources.logs,
    slots: slots.map(({ key, type }) => ({
      key,
      type,
      titleLimit: type === 'goal' ? 0 : TITLE_LIMIT,
      bodyLimit: BODY_LIMITS[type],
    })),
    ...(slots.some(({ type }) => type === 'shortTerm') ? { storyTime: sources.storyTime } : null),
    ...(slots.some(({ type }) => type !== 'shortTerm')
      ? {
          memory: {
            relationships: sources.cards
              .filter(({ type }) => type === 'relationship')
              .map(({ key, before }) => ({ key, ...written(before) })),
            shortTerm: sources.shortTerm.map(written),
            longTerm: sources.longTerm.map(written),
          },
        }
      : null),
    ...(correcting
      ? {
          drafts: slots.map((card) => ({
            key: card.key,
            title: card.type === 'goal' ? '' : card.after.title,
            summary: card.after.summary,
            titleLength: card.type === 'goal' ? 0 : card.after.title.length,
            bodyLength: card.after.summary.length,
            fix: remarksOf(card),
          })),
        }
      : null),
  });
}

const MISSING = '응답에서 슬롯이 누락되거나 중복되어 저장하지 않았습니다.';
const nameKey = (name: string) => name.normalize('NFC').replace(/\s+/g, '').toLowerCase();
const inline = (value: unknown) => text(value).replace(/\s+/g, ' ').trim();

/** The answer's entries for the cards of one type, by key. Throws unless there is one for each and no other. */
function entriesOf(
  value: unknown,
  slots: ReadonlyArray<Card>,
): Map<unknown, Record<string, unknown>> {
  const entries = new Map(
    (Array.isArray(value) ? value : []).filter(isRecord).map((entry) => [entry.key, entry]),
  );
  const given = value === undefined ? 0 : Array.isArray(value) ? value.length : -1;
  if (given !== slots.length || !slots.every(({ key }) => entries.has(key))) {
    throw new Error(MISSING);
  }
  return entries;
}

function relationshipOf(entry: Record<string, unknown>): Pick<Card, 'after' | 'flaw'> {
  const name = inline(entry.name);
  const profile = inline(entry.profile);
  const people = new Set([nameKey(name)]);
  let flaw: string | undefined;
  const ties = (Array.isArray(entry.ties) ? entry.ties : []).map((tie: unknown) => {
    const person = inline(isRecord(tie) && tie.person);
    const change = inline(isRecord(tie) && tie.change);
    const id = nameKey(person);
    if (!person || !change || people.has(id) || person.length > 24 || DATE_FIRST.test(change)) {
      flaw = '상대마다 이름·사건→감정 키워드를 한 번씩 작성';
    }
    people.add(id);
    return `${person} — ${change}`;
  });
  if (!ties.length || ties.length > 4) {
    flaw = '상대별 관계를 1~4개 구절로 작성';
  }
  if (profile.length > 36) {
    flaw = '인적 정보는 36자 이내로 줄이고 상대와의 관계를 중심으로 작성';
  }
  return {
    after: {
      title: `${name}(${inline(entry.relation)})`,
      summary: (profile ? `${profile} | ` : '') + ties.join(' / '),
    },
    flaw,
  };
}

function goalOf(issues: ReadonlyArray<unknown>, title: string): Pick<Card, 'after' | 'flaw'> {
  const topics = new Set<string>();
  let flaw: string | undefined;
  const lines = issues.map((issue) => {
    const [topic, state, next] = ['topic', 'state', 'next'].map((field) =>
      inline(isRecord(issue) && issue[field]),
    );
    if (
      !topic ||
      !state ||
      topic.length > 24 ||
      topics.has(nameKey(topic)) ||
      DATE_FIRST.test(topic) ||
      DATE_FIRST.test(state)
    ) {
      flaw = '중복·날짜 나열 없이 쟁점과 현황을 구분';
    }
    topics.add(nameKey(topic));
    return `${topic} · ${state}${next ? `→${next}` : ''}`;
  });
  if (lines.length > 5) {
    flaw = '서로 연관된 사안을 합쳐 5개 이내로 압축';
  }
  return { after: { title, summary: lines.join(' / ') }, flaw };
}

/** The slots as the model's answer has them. Throws when the answer does not hold exactly them. */
function readAnswer(answer: string, slots: ReadonlyArray<Card>): Array<Card> {
  let parsed: unknown;
  try {
    parsed = JSON.parse(
      answer
        .trim()
        .replace(/^```(?:json)?\s*/i, '')
        .replace(/\s*```$/, ''),
    );
  } catch {
    throw new Error('모델이 온전한 JSON을 반환하지 않아 저장하지 않았습니다.');
  }
  if (!isRecord(parsed)) {
    throw new Error(MISSING);
  }
  const ofType = (type: MemoryType) => slots.filter((card) => card.type === type);
  const events = entriesOf(parsed.cards, ofType('shortTerm'));
  const relationships = entriesOf(parsed.relationships, ofType('relationship'));
  const issues = Array.isArray(parsed.issues) ? parsed.issues : [];
  if (ofType('goal').length ? !issues.length : issues.length) {
    throw new Error(MISSING);
  }
  return slots.map((card) => {
    if (card.type === 'goal') {
      return { ...card, ...goalOf(issues, card.before.title) };
    }
    if (card.type === 'relationship') {
      return { ...card, ...relationshipOf(relationships.get(card.key) ?? {}) };
    }
    const event = events.get(card.key) ?? {};
    return {
      ...card,
      flaw: undefined,
      after: { title: text(event.title).trim(), summary: text(event.summary).trim() },
    };
  });
}

/** Which of a draft and its correction to keep. */
function better(draft: Card, corrected: Card): Card {
  const left = problemsOf(corrected).length;
  if (problemsOf(draft).length) {
    return left ? draft : corrected;
  }
  if (left) {
    return draft;
  }
  const gap = ({ after: { title, summary } }: Card) =>
    Math.abs(summary.length - 290) + Math.max(0, 18 - title.length) * 2;
  return draft.type === 'shortTerm' && gap(draft) < gap(corrected) ? draft : corrected;
}

/**
 * Has the model rewrite the cards, and once more those it can better. `ask` sends a request and
 * resolves to the answer's text; `correcting` is called before the second.
 */
export async function writeCards(
  sources: Sources,
  ask: (request: string) => Promise<string>,
  correcting: (count: number) => void,
): Promise<Array<Card>> {
  const drafts = readAnswer(await ask(requestOf(sources, sources.cards, false)), sources.cards);
  const flagged = drafts.filter((card) => remarksOf(card).length);
  if (!flagged.length) {
    return drafts;
  }
  correcting(flagged.length);
  let corrected: Array<Card> = [];
  try {
    corrected = readAnswer(await ask(requestOf(sources, flagged, true)), flagged);
  } catch {
    // The first answer stands, for the player to look over.
  }
  return drafts.map((draft) => {
    const again = corrected.find(({ key }) => key === draft.key);
    return again ? better(draft, again) : draft;
  });
}
