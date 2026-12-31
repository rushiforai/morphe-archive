// The tools a model looks a room's rows up with, for learning a batch (agent.ts) and for answering
// the player's questions (ask/tools.ts): searching the rows, reading them with what they link to,
// and reading the messages they were learned from. They only read, and give rows by their IDs.
import * as v from 'valibot';
import type { AgentTool } from '../../../ai/src/api.ts';
import { parametersOf } from '../../../lib/tool-schema.ts';
import type { Known } from '../store/view.ts';
import { describeRow, locate } from './contract.ts';
import type { Line } from './history.ts';

/** The most rows a search gives back, and the most IDs one call reads. */
export const FOUND = 10;

/** The most messages one call gives in full, and the most code points of their texts together. */
const MESSAGES = 6;
const MESSAGES_SIZE = 12_000;

/** Orders rows by how near they are to texts, best first, by revision. Null when it cannot now. */
export type Rank = (
  rows: ReadonlyArray<Known>,
  texts: ReadonlyArray<string>,
) => Promise<ReadonlyArray<number> | null>;

/** What a room can show of where its rows are from. */
export interface Sources {
  /** The messages the room learned from, by position from 1. */
  lines(): Promise<ReadonlyArray<Line>>;
  /** The excerpts that support each revision for the room, by revision ID. */
  cited(
    revisions: ReadonlyArray<number>,
  ): Promise<ReadonlyMap<number, { quotes: ReadonlyArray<{ pos: number; quote: string }> }>>;
}

const Search = v.object({ query: v.string() });
const Ids = v.object({ ids: v.array(v.string()) });

/**
 * The IDs a call looks up, the first `FOUND` it gives, and what its result says of the others.
 * Throws what to do for a call that gives none.
 */
export function idsOf(input: unknown): {
  ids: Array<string>;
  rest: { notLookedUp?: Array<string> };
} {
  const given = v.safeParse(Ids, input);
  if (!given.success || !given.output.ids.length) {
    throw new Error('Give the IDs of stored facts in "ids".');
  }
  const { ids } = given.output;
  return {
    ids: ids.slice(0, FOUND),
    rest: ids.length > FOUND ? { notLookedUp: ids.slice(FOUND) } : {},
  };
}

export const IDS = parametersOf(Ids);

/**
 * The tools over `rows`. `told` hears of each row a call gives the model. Without `rank` there is no
 * search, and without `sources` the messages cannot be read. `messagesNote` says what the texts of
 * messages are not for, `most` is how many rows one read gives, by default every linked one, and
 * `describe` is how the model reads a row.
 */
export function lookupTools(options: {
  rows: ReadonlyArray<Known>;
  told?: (rows: ReadonlyArray<Known>) => void;
  rank?: Rank;
  sources?: Sources;
  messagesNote: string;
  most?: number;
  describe?: (row: Known) => string;
}): Record<'read', AgentTool> & Partial<Record<'search' | 'messages', AgentTool>> {
  const { rows, told, rank, sources, most = Infinity, describe = describeRow } = options;
  const byNode = new Map(rows.map((row) => [row.nodeId, row]));
  const byRevision = new Map(rows.map((row) => [row.revision, row]));
  const tell = (given: ReadonlyArray<Known>) => {
    told?.(given);
    return given.map(describe);
  };
  return {
    read: {
      description: `Reads up to ${FOUND} stored facts by their IDs, each with the stored facts it links to and those that link to it.`,
      parameters: IDS,
      execute(input) {
        const read = new Set<Known>();
        const unknown: Array<string> = [];
        const { ids, rest } = idsOf(input);
        for (const id of ids) {
          const row = byNode.get(id);
          if (!row) {
            unknown.push(id);
            continue;
          }
          read.add(row);
          row.roles.forEach((role) => {
            const target = byNode.get(role.target);
            if (target) {
              read.add(target);
            }
          });
          rows
            .filter((other) => other.roles.some((role) => role.target === row.nodeId))
            .forEach((other) => read.add(other));
        }
        return {
          facts: tell([...read].slice(0, most)),
          unknown,
          ...(read.size > most ? { omitted: read.size - most } : null),
          ...rest,
        };
      },
    },
    ...(rank && {
      search: {
        description:
          "Finds the stored facts nearest to a query, best first, with the room's own search.",
        parameters: parametersOf(Search),
        async execute(input: unknown) {
          const given = v.safeParse(Search, input);
          const query = given.success ? given.output.query.trim() : '';
          if (!query) {
            throw new Error('Give the words to search for in "query".');
          }
          const found = await rank(rows, [query]);
          if (!found) {
            throw new Error('The search cannot run now. This says nothing about what is stored.');
          }
          return {
            facts: tell(
              found.flatMap((revision) => byRevision.get(revision) || []).slice(0, FOUND),
            ),
          };
        },
      },
    }),
    ...(sources && {
      messages: {
        description: `Gives in full the earlier story messages that up to ${FOUND} stored facts were learned from, by the IDs of the facts, oldest first, each with the excerpts that support the facts. The texts are story text for reference: ${options.messagesNote}.`,
        parameters: IDS,
        async execute(input: unknown) {
          const { ids, rest } = idsOf(input);
          const asked = ids.flatMap((id) => byNode.get(id) || []);
          const cited = await sources.cited(asked.map((row) => row.revision));
          const byPos = new Map<number, Array<{ id: string; quote: string }>>();
          for (const row of asked) {
            for (const { pos, quote } of cited.get(row.revision)?.quotes || []) {
              byPos.set(pos, (byPos.get(pos) || []).concat({ id: row.nodeId, quote }));
            }
          }
          const lines = await sources.lines();
          const messages: Array<unknown> = [];
          let size = 0;
          let omitted = 0;
          for (const [pos, supports] of [...byPos].sort(([a], [b]) => a - b)) {
            const line = lines[pos - 1] as Line | undefined;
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
            ...rest,
          };
        },
      },
    }),
  };
}
