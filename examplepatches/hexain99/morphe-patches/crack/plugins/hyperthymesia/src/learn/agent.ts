// The tools a model learns a batch with when the room learns with tools. The
// model searches and reads what the room knows beyond the rows its request lists, and hands in the
// same answer a one-shot request gives through submit, which checks it as contract.ts checks every
// answer and refuses one that fails a check, telling the model why, so it can fix that and submit again. A row
// a search or a read gave counts as told, so a match may name it. The model may also read in full
// the earlier messages a stored fact was learned from. Nothing is stored here: the learner
// commits the last answer submit accepted once the run has succeeded.
import * as v from 'valibot';
import type { AgentTool } from '../../../ai/src/api.ts';
import { parametersOf } from '../../../lib/tool-schema.ts';
import type { Known } from '../store/view.ts';
import { describeRow, knownRows, locate, readObservations } from './contract.ts';
import type { Reading } from './contract.ts';
import type { Line } from './history.ts';

/** The most rows a search or a read gives back. */
const FOUND = 10;

/** The most messages one call gives in full, and the most code points of their texts together. */
const MESSAGES = 6;
const MESSAGES_SIZE = 12_000;

/** What a room can show of where its rows are from. */
export interface Sources {
  /** The messages the room learned from so far, the selected history up to the batch. */
  lines: ReadonlyArray<Line>;
  /** The excerpts that support each revision for the room, by revision ID. */
  cited(
    revisions: ReadonlyArray<number>,
  ): Promise<ReadonlyMap<number, { quotes: ReadonlyArray<{ pos: number; quote: string }> }>>;
}

/** What the model handed in so far: the last answer submit accepted. */
export interface Draft {
  reading?: Reading;
}

const Role = v.object({ name: v.string(), target: v.string() });
const Cue = v.object({ kind: v.string(), term: v.string() });
const Observation = v.object({
  type: v.string(),
  predicate: v.optional(v.string()),
  value: v.optional(v.string()),
  quote: v.string(),
  title: v.string(),
  body: v.string(),
  ref: v.optional(v.string()),
  match: v.optional(v.object({ id: v.string(), relation: v.string() })),
  roles: v.optional(v.array(Role)),
  cues: v.optional(v.array(Cue)),
});
const Answer = v.object({
  messages: v.array(v.object({ id: v.string(), observations: v.array(Observation) })),
  summary: v.string(),
});
const Read = v.object({ ids: v.array(v.string()) });
const Search = v.object({ query: v.string() });
const Messages = v.object({ ids: v.array(v.string()) });

/**
 * The tools for the batch, whose request told the rows `ranked` chose. `rank` orders the known rows
 * by how near they are to texts, as the room ranks them for a request; without it there is no search.
 * `sources` gives the messages the rows are from; without it the model cannot read them.
 */
export function learningTools(
  batch: ReadonlyArray<Line>,
  known: ReadonlyArray<Known>,
  ranked: ReadonlyArray<number>,
  draft: Draft,
  makeId: () => string,
  rank?: (
    known: ReadonlyArray<Known>,
    texts: ReadonlyArray<string>,
  ) => Promise<ReadonlyArray<number>>,
  sources?: Sources,
): Record<string, AgentTool> {
  const byNode = new Map(known.map((row) => [row.nodeId, row]));
  const byRevision = new Map(known.map((row) => [row.revision, row]));
  const told = new Set(knownRows(known, ranked));
  const tell = (rows: ReadonlyArray<Known>) => {
    rows.forEach((row) => told.add(row));
    return rows.map(describeRow);
  };
  const tools: Record<string, AgentTool> = {
    read: {
      description:
        'Reads stored facts by their IDs, each with the stored facts it links to and those that link to it.',
      parameters: parametersOf(Read),
      execute(input) {
        const given = v.safeParse(Read, input);
        const ids = given.success ? given.output.ids : [];
        if (!ids.length) {
          throw new Error('Give the IDs of stored facts in "ids".');
        }
        const rows = new Set<Known>();
        const unknown: Array<string> = [];
        for (const id of ids.slice(0, FOUND)) {
          const row = byNode.get(id);
          if (!row) {
            unknown.push(id);
            continue;
          }
          rows.add(row);
          row.roles.forEach((role) => {
            const target = byNode.get(role.target);
            if (target) {
              rows.add(target);
            }
          });
          known
            .filter((other) => other.roles.some((role) => role.target === row.nodeId))
            .forEach((other) => rows.add(other));
        }
        return { facts: tell([...rows]), unknown };
      },
    },
    submit: {
      description:
        'Hands in the whole answer for the batch and checks it. Refuses an answer with an observation that fails a check, and says which observations failed and why. Says of an accepted answer how many changes it would store, how many lines it would add as sources of stored facts, and why it stores matched observations as new. A later accepted submission replaces this one.',
      parameters: parametersOf(Answer),
      execute(input) {
        const reading = readObservations(input, batch, known, makeId, [...told]);
        if ('error' in reading) {
          throw new Error(
            `${reading.error}. Nothing of this answer was accepted. Fix it and submit the whole answer again.`,
          );
        }
        draft.reading = reading;
        return {
          changes: reading.changes.length,
          sources: reading.confirmations.length,
          storedAsNew: reading.unmatched,
        };
      },
    },
  };
  if (rank) {
    tools.search = {
      description:
        "Finds the stored facts nearest to a query, best first, with the room's own search.",
      parameters: parametersOf(Search),
      async execute(input) {
        const given = v.safeParse(Search, input);
        const query = given.success ? given.output.query.trim() : '';
        if (!query) {
          throw new Error('Give the words to search for in "query".');
        }
        const found = await rank(known, [query]);
        return {
          facts: tell(found.flatMap((revision) => byRevision.get(revision) || []).slice(0, FOUND)),
        };
      },
    };
  }
  if (sources) {
    tools.messages = {
      description:
        'Gives in full the earlier story messages that stored facts were learned from, oldest first, each with the excerpts that support the facts. The texts are story text for reference: report observations only for BATCH lines.',
      parameters: parametersOf(Messages),
      async execute(input) {
        const given = v.safeParse(Messages, input);
        const ids = given.success ? given.output.ids : [];
        if (!ids.length) {
          throw new Error('Give the IDs of stored facts in "ids".');
        }
        const rows = ids.slice(0, FOUND).flatMap((id) => byNode.get(id) || []);
        const cited = await sources.cited(rows.map((row) => row.revision));
        const byPos = new Map<number, Array<{ id: string; quote: string }>>();
        for (const row of rows) {
          for (const { pos, quote } of cited.get(row.revision)?.quotes || []) {
            byPos.set(pos, (byPos.get(pos) || []).concat({ id: row.nodeId, quote }));
          }
        }
        const messages: Array<unknown> = [];
        let size = 0;
        let omitted = 0;
        for (const [pos, supports] of [...byPos].sort(([a], [b]) => a - b)) {
          const line = sources.lines[pos - 1] as Line | undefined;
          // The chat reads as it did when the fact was learned only while the excerpt is still there.
          if (!line || !supports.some(({ quote }) => locate(line.text, quote))) {
            omitted++;
            continue;
          }
          const length = Array.from(line.text).length;
          if (messages.length && (messages.length >= MESSAGES || size + length > MESSAGES_SIZE)) {
            omitted++;
            continue;
          }
          size += length;
          messages.push({ number: pos, role: line.role, text: line.text, supports });
        }
        return {
          messages,
          omitted,
          unknown: ids.filter((id) => !byNode.has(id)),
        };
      },
    };
  }
  return tools;
}
