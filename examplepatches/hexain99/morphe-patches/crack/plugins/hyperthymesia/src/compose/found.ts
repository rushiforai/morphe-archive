// Which of the memories recall found go first when they do not all fit with a message. Being close to
// the draft does not tell what the reply to it needs, so a decision model reads the newest messages
// with the draft after them and answers for each memory found, in one request. The answer only orders
// them: none is dropped, and those that do not fit are the ones the scene needs least. It sends the
// draft off the device, so a room whose player turned it off asks nothing, and the composer asks only once
// the draft rests (composer.ts).
import type { AbortSignalLike } from '@azure/abort-controller';
import type { PromptEdit } from '../prompts.ts';
import type { Entry } from '../store/view.ts';
import type { Turn } from './recall.ts';
import { askScene } from './scene.ts';
import type { SceneDeps } from './scene.ts';
import { question } from './standing.ts';

/** An answer that takes longer than this would come after the player sent the draft. */
const TIMEOUT_MS = 10_000;

/** How probably the reply to `draft`, written after `recent`, needs each entry, by revision. Null when the model could not say. */
export type WeighFound = (
  chatId: string,
  recent: ReadonlyArray<Turn>,
  draft: string,
  found: ReadonlyArray<Entry>,
  signal: AbortSignalLike,
) => Promise<ReadonlyMap<number, number> | null>;

interface FoundDeps extends SceneDeps {
  /** The player's edit of when the scene needs a memory. */
  prompt(): PromptEdit;
}

export function createWeighFound(deps: FoundDeps): WeighFound {
  return async (chatId, recent, draft, found, signal) => {
    const credential = deps.credential(chatId);
    if (!credential) {
      return null;
    }
    const answer = await askScene(
      deps,
      `Order of what chat ${chatId}'s draft recalls`,
      [...recent, { role: 'user', content: draft }],
      found,
      (entry) => question(entry, deps.prompt()),
      { credential, timeoutMs: TIMEOUT_MS, signal },
    );
    if (!answer.ok) {
      if (answer.error.code !== 'cancelled') {
        deps.warn(
          `Cannot tell which memories the reply to chat ${chatId}'s draft needs, so they keep their order: ${answer.error.message}`,
        );
      }
      return null;
    }
    return answer.chances;
  };
}
