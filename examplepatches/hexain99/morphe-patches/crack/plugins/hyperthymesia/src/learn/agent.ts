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
import { learningRows, readObservations } from './contract.ts';
import type { Reading } from './contract.ts';
import type { Line } from './history.ts';
import { lookupTools } from './lookup.ts';
import type { Rank, Sources } from './lookup.ts';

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
  messages: v.array(v.object({ line: v.number(), observations: v.array(Observation) })),
  list: v.optional(
    v.array(
      v.object({
        id: v.string(),
        on: v.boolean(),
      }),
    ),
  ),
  summary: v.string(),
});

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
  rank?: Rank,
  sources?: Sources,
): Record<string, AgentTool> {
  const told = new Set(learningRows(known, ranked));
  const { read, ...more } = lookupTools({
    rows: known,
    told: (rows) => rows.forEach((row) => told.add(row)),
    rank,
    sources,
    messagesNote: 'report observations only for BATCH lines',
  });
  return {
    read,
    submit: {
      description:
        'Hands in the whole answer for the batch and checks it. Refuses an answer with an observation that fails a check, and says which observations failed and why. Says of an accepted answer how many changes it would store, how many lines it would add as sources of stored facts, why it stores matched observations as new, and why it leaves entries of "list" out. A later accepted submission replaces this one.',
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
          leftOutOfList: reading.unlisted,
        };
      },
    },
    ...more,
  };
}
