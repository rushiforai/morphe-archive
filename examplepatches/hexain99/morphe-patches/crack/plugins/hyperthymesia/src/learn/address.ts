// The contract between the learner and the model for the part of the player's review that fills in how
// the characters speak to each other. A room that learned turns before it kept that has no memory
// of it, and no stored fact tells it, so this part reads those messages again, for this alone. A
// batch reports the same states as it learns (contract.ts).
//
// The model says who speaks to whom and how. This file checks that both are entities the room knows
// and that the excerpt is in its line, keeps one state for each direction, and leaves what the room
// already keeps as it is, since that is from later turns.
import * as v from 'valibot';
import type { AgentTool } from '../../../ai/src/api.ts';
import { parametersOf } from '../../../lib/tool-schema.ts';
import { isRecord } from '../../../lib/util.ts';
import type { PromptEdit } from '../prompts.ts';
import type { Change } from '../store/facts.ts';
import { ADDRESSES } from '../store/view.ts';
import type { Known } from '../store/view.ts';
import {
  BODY_LIMIT,
  describeRow,
  locate,
  oneLine,
  parse,
  REMINDER_MARK,
  size,
  TITLE_LIMIT,
  VALUE_LIMIT,
} from './contract.ts';
import renderAddress from './address.hbs';
import { completedTurns } from './history.ts';
import type { Line } from './history.ts';
import { lookupTools } from './lookup.ts';
import type { Rank, Sources } from './lookup.ts';
import { ADDRESS } from './prompt.ts';

/** About how much text one request reads, in code points. It looks for one thing, so it reads more than a batch. */
const PART_LIMIT = 40_000;

/** How one character speaks to another, as found so far. */
interface Speaks {
  nodeId: string;
  subject: string;
  qualifier: string;
  value: string;
  body: string;
}

/** What the messages read so far showed. */
export interface Addressing {
  rows: ReadonlyArray<Speaks>;
  /** Each version of each state, in the order of the messages, so a deleted message gives the one before it back. */
  changes: ReadonlyArray<Change>;
}

const targetOf = (row: Known, name: string) => row.roles.find((role) => role.name === name)?.target;

/**
 * The messages that no request read for how the characters speak, in parts of whole turns. None in a
 * room that knows nobody.
 */
export function addressParts(
  known: ReadonlyArray<Known>,
  unread: ReadonlyArray<Line>,
): Array<ReadonlyArray<Line>> {
  if (!known.some((row) => row.kind === 'entity')) {
    return [];
  }
  const parts: Array<Array<Line>> = [];
  let taken = 0;
  for (const { lines } of completedTurns(unread)) {
    const length = lines.reduce((sum, line) => sum + size(line.text), 0);
    if (!parts.length || taken + length > PART_LIMIT) {
      parts.push([]);
      taken = 0;
    }
    parts[parts.length - 1].push(...lines);
    taken += length;
  }
  return parts;
}

export const buildAddress = (
  lines: ReadonlyArray<Line>,
  known: ReadonlyArray<Known>,
  { rows }: Addressing,
  edit: PromptEdit,
  tools?: Record<string, AgentTool>,
): string =>
  renderAddress({
    address: ADDRESS,
    edit,
    tools,
    characters: known.filter((row) => row.kind === 'entity').map(describeRow),
    states: rows.map(
      ({ subject, qualifier, value, body }) =>
        `subject=${subject} qualifier=${qualifier} value=${value} — ${body}`,
    ),
    lines,
  });

/**
 * What was found with the answer's states, and why some were left out, one text each: a state that
 * cannot be used changes nothing by itself. Or the error of an answer that is not the object asked for.
 */
export function readAddress(
  parsed: unknown,
  lines: ReadonlyArray<Line>,
  known: ReadonlyArray<Known>,
  before: Addressing,
  makeId: () => string,
): { value: Addressing; left: Array<string> } | { error: string } {
  if (!isRecord(parsed) || !Array.isArray(parsed.states)) {
    return { error: 'The answer is not the JSON object asked for' };
  }
  const left: Array<string> = [];
  const entities = new Set(known.flatMap((row) => (row.kind === 'entity' ? [row.nodeId] : [])));
  const slot = (subject: string, qualifier: string) => `${subject} ${qualifier}`;
  const kept = new Set(
    known.flatMap((row) =>
      row.predicate === ADDRESSES
        ? [slot(targetOf(row, 'subject') || '', targetOf(row, 'qualifier') || '')]
        : [],
    ),
  );
  const rows = new Map(before.rows.map((row) => [slot(row.subject, row.qualifier), row]));
  const found: Array<Change> = [];
  (parsed.states as Array<unknown>).forEach((raw, place) => {
    const leave = (why: string) => void left.push(`state ${place + 1}: ${why}`);
    if (!isRecord(raw)) {
      return leave('not an object');
    }
    const line = lines.find((_, index) => index + 1 === raw.line);
    const span = line && locate(line.text, typeof raw.quote === 'string' ? raw.quote : '');
    if (!line || !span) {
      return leave('the excerpt is not in the line');
    }
    const [subject, qualifier] = [oneLine(raw.subject), oneLine(raw.qualifier)];
    const stranger = [subject, qualifier].find((id) => !entities.has(id));
    if (stranger !== undefined || subject === qualifier) {
      return leave(
        stranger === undefined
          ? 'the subject and the qualifier are the same'
          : `${stranger} is no known character`,
      );
    }
    const [title, body, value] = [oneLine(raw.title), oneLine(raw.body), oneLine(raw.value)];
    if (
      !title ||
      !body ||
      !value ||
      size(title) > TITLE_LIMIT ||
      size(body) > BODY_LIMIT ||
      size(value) > VALUE_LIMIT ||
      REMINDER_MARK.test(title + body)
    ) {
      return leave(
        `needs a title of at most ${TITLE_LIMIT} characters, a body of ${BODY_LIMIT}, and a value of ${VALUE_LIMIT}`,
      );
    }
    const key = slot(subject, qualifier);
    const was = rows.get(key);
    if (kept.has(key) || (was?.body === body && was.value === value)) {
      return;
    }
    const nodeId = was?.nodeId ?? makeId();
    rows.set(key, { nodeId, subject, qualifier, value, body });
    found.push({
      nodeId,
      ...(was ? null : { create: { kind: 'state' as const, predicate: ADDRESSES } }),
      title,
      body,
      value,
      roles: [
        { name: 'subject', target: subject },
        { name: 'qualifier', target: qualifier },
      ],
      cues: [],
      span: { pos: line.pos, hash: line.hash, ...span },
    });
  });
  return { value: { rows: [...rows.values()], changes: before.changes.concat(found) }, left };
}

/** What `readAddress` makes of the answer's text. */
export const readAddressText = (
  answer: string,
  ...rest: [
    lines: ReadonlyArray<Line>,
    known: ReadonlyArray<Known>,
    before: Addressing,
    makeId: () => string,
  ]
): ReturnType<typeof readAddress> => readAddress(parse(answer), ...rest);

const Answer = v.object({
  states: v.array(
    v.object({
      line: v.number(),
      quote: v.string(),
      subject: v.string(),
      qualifier: v.string(),
      title: v.string(),
      value: v.string(),
      body: v.string(),
    }),
  ),
});

/** The tools for a part when the room learns with tools. `draft` holds the last answer submit accepted. */
export function addressTools(
  lines: ReadonlyArray<Line>,
  known: ReadonlyArray<Known>,
  before: Addressing,
  makeId: () => string,
  draft: { value?: Addressing },
  rank?: Rank,
  sources?: Sources,
): Record<string, AgentTool> {
  return {
    ...lookupTools({
      rows: known,
      told: () => {},
      rank,
      sources,
      messagesNote: 'report states only for LINES',
    }),
    submit: {
      description:
        'Hands in the whole answer for these lines and checks it. Says which states it left out and why. A later submission replaces this one.',
      parameters: parametersOf(Answer),
      execute(input) {
        const read = readAddress(input, lines, known, before, makeId);
        if ('error' in read) {
          throw new Error(`${read.error}. Fix it and submit the whole answer again.`);
        }
        draft.value = read.value;
        return { leftOut: read.left };
      },
    },
  };
}
