// Which of a room's known rows a batch is about, for a room that knows more than a request tells
// the model (contract.ts). It only orders the rows the room may show: which of them a line means,
// and what the lines say of it, is the model's to read.
//
// A room that finds by its words ranks by BM25 over the rows' titles and texts, by the words of the
// batch and the turn before it. A room that finds by semantic search ranks by its encoder alone,
// on the device or at the pack's provider: by how near each row's stored vector is to the passage
// of those lines it is nearest to. Such a room never ranks by words, so while its encoder cannot
// encode, or for rows without a vector, nothing is ranked and the request tells the rows the story
// changed last. Rows that rank the same keep that order too.
import type { AbortSignalLike } from '@azure/abort-controller';
import { sentences } from '../check/candidates.ts';
import type { Semantic } from '../embed/semantic.ts';
import { indexEntries } from '../store/search.ts';
import type { Known } from '../store/view.ts';
import { byRecency } from './contract.ts';

/** About how long a passage of a line is when it is encoded, in code points: an encoder reads only the start of a long text. */
const PASSAGE = 400;

/** The texts as passages of whole sentences. */
function passages(texts: ReadonlyArray<string>): Array<string> {
  return texts.flatMap((text) => {
    const out: Array<string> = [];
    let held = '';
    for (const sentence of sentences(text)) {
      if (held && Array.from(held).length + Array.from(sentence).length > PASSAGE) {
        out.push(held);
        held = '';
      }
      held = held ? `${held} ${sentence}` : sentence;
    }
    return held ? out.concat(held) : out;
  });
}

/**
 * The ranking a learner asks for (`LearnerDeps.rank`), by the room's semantic search when there is one.
 * Null while semantic search is on and cannot encode.
 */
export function createRanker(
  semantic: () => Pick<Semantic, 'on' | 'ranked'> | undefined,
): (
  known: ReadonlyArray<Known>,
  texts: ReadonlyArray<string>,
  signal: AbortSignalLike,
) => Promise<Array<number> | null> {
  return async (known, texts, signal) => {
    const recent = [...known].sort(byRecency);
    const encoder = semantic();
    if (encoder?.on()) {
      const near = await encoder.ranked(
        recent.map((row) => row.revision),
        passages(texts),
        signal,
      );
      return near && near.map((match) => match.revision);
    }
    const index = indexEntries(
      recent.map(({ revision, nodeId, kind, title, body, source }) => ({
        revision,
        nodeId,
        kind,
        title,
        body,
        source,
      })),
    );
    return index.matches(texts.join('\n')).map((match) => match.entry.revision);
  };
}
