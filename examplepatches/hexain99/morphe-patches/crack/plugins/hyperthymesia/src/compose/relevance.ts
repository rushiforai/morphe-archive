// Whether the entries the graph links to what a draft speaks of are what the draft is about. Its
// words cannot tell: a link is followed whatever the draft says of its end, so a draft about the key
// also brings what was promised about it when it does not touch that promise. A decision model of
// the room's AI connection reads the draft and answers for each such entry, in one request. It is
// the one part of recall that leaves the device, so only rooms whose player turned it on ask, and
// the composer asks only once the draft rests (composer.ts).
import type { AbortSignalLike } from '@azure/abort-controller';
import type { Ai, NoulQuestion } from '../../../ai/src/api.ts';
import type { Criteria, PromptEdit } from '../prompts.ts';
import renderQuestion from './question.hbs';
import { statement } from './recall.ts';
import type { Recalled } from './recall.ts';

/** The probability from which a linked entry counts as what the draft is about. */
const RELEVANT = 0.5;
/** A check that takes longer than this would come after the player sent the draft. */
const TIMEOUT_MS = 10_000;

/**
 * The revisions of the linked entries the draft is about. Null when the model could not say, so
 * none of them is.
 */
export type CheckLinks = (
  chatId: string,
  draft: string,
  linked: ReadonlyArray<Recalled>,
  signal: AbortSignalLike,
) => Promise<ReadonlySet<number> | null>;

export interface RelevanceDeps {
  ai: Pick<Ai, 'decide'>;
  /** The AI connection the room asks, by its ID, or undefined when it may not ask. */
  credential(chatId: string): string | undefined;
  /** The player's edit of when a linked entry is worth a reminder. */
  prompt(): PromptEdit;
  warn(message: string): void;
  log(message: string): void;
}

/** What a linked entry is asked, whose criteria the player may replace. */
export const RELEVANCE: Criteria = {
  true: 'player_message speaks of what this memory says, or the reply to it would need the memory to stay consistent.',
  false:
    'The memory is about something player_message does not touch; it only shares a person, place, or thing with what the message speaks of.',
};

const RELEVANCE_BY_RULES: Criteria = {
  true: 'By the rules, the storyteller should be reminded of the memory.',
  false: 'By the rules, the storyteller should not be reminded of the memory.',
};

function question(found: Recalled, edit: PromptEdit): NoulQuestion {
  return {
    instructions: renderQuestion({
      ...edit,
      memory: statement(found.entry),
      linkedFrom: found.why.by === 'link' ? statement(found.why.from) : '',
    }),
    criteria: edit.own ? RELEVANCE_BY_RULES : RELEVANCE,
  };
}

export function createCheckLinks(deps: RelevanceDeps): CheckLinks {
  return async (chatId, draft, linked, signal) => {
    const credential = deps.credential(chatId);
    if (!credential || !linked.length) {
      return null;
    }
    const questions = Object.fromEntries(
      linked.map((found, index) => [`memory_${index}`, question(found, deps.prompt())]),
    );
    const answer = await deps.ai.decide({ player_message: draft }, questions, {
      credential,
      timeoutMs: TIMEOUT_MS,
      signal,
    });
    if (!answer.ok) {
      if (answer.error.code !== 'cancelled') {
        deps.warn(
          `Cannot check which linked reminders chat ${chatId}'s draft is about, so none is added: ${answer.error.message}`,
        );
      }
      return null;
    }
    for (const usage of answer.usage) {
      deps.log(
        `Link check for chat ${chatId}: ${linked.length} reminders, ${usage.inTok} in, ${usage.outTok} out`,
      );
    }
    return new Set(
      linked.flatMap((found, index) =>
        answer.value.probabilities[`memory_${index}`] >= RELEVANT ? [found.entry.revision] : [],
      ),
    );
  };
}
