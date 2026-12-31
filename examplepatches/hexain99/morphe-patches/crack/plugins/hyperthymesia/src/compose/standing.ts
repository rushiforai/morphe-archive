// Which memories of the standing list go first when it holds more than a message takes. The learning
// model puts on the list whatever the story must not forget, and only the scene tells which of that
// the next reply needs. So once a reply is there, a decision model reads the chat's newest messages
// and answers for each memory the model listed, in one request (scene.ts). What the player put on the
// list goes first without asking, then what the scene needs, surest first, then the rest as the list
// has them, since nobody can tell who comes back without warning.
//
// Nothing waits for the answer. Until it is there, and when it fails, the list keeps its own order.
// A reroll goes by the reply before the message it answers.
import type { NoulQuestion } from '../../../ai/src/api.ts';
import type { Criteria, PromptEdit } from '../prompts.ts';
import { LISTED } from '../store/view.ts';
import type { Entry, RoomView } from '../store/view.ts';
import { size } from './preview.ts';
import { statement } from './recall.ts';
import type { Turn } from './recall.ts';
import { createSceneAnswers } from './scene.ts';
import type { SceneAnswers, SceneDeps } from './scene.ts';
import renderQuestion from './standing.hbs';

/** The probability from which the scene counts as needing a memory. */
const NEEDED = 0.5;

export interface StandingOrder extends Pick<SceneAnswers, 'close' | 'onChange'> {
  /** Something of the chat is newly in memory: asks about its newest reply when the list is too long for a message and that was not asked yet. */
  read(chatId: string, view: RoomView, recent: ReadonlyArray<Turn>): void;
  /**
   * The standing list in the order its memories get space after `recent`, the chat's newest messages
   * up to where the message goes, or null while they are not known, which means after the reply last read.
   */
  order(chatId: string, view: RoomView, recent: ReadonlyArray<Turn> | null): ReadonlyArray<Entry>;
}

interface StandingDeps extends SceneDeps {
  /** How many code points of the list go with a message. */
  limit(): number;
  /** The player's edit of when the scene needs a memory. */
  prompt(): PromptEdit;
}

/** What a listed memory is asked, whose criteria the player may replace. */
export const SCENE_NEEDS: Criteria = {
  true: 'A person, place, thing, or situation of the current scene is what this fact is about, also when the chat does not name it, so the storyteller needs it to stay consistent.',
  false:
    'The fact is about someone or something that is not part of the current scene, or it would only turn the story to another topic.',
};

const NEEDS_BY_RULES: Criteria = {
  true: 'By the rules, the storyteller should be reminded of the fact.',
  false: 'By the rules, the storyteller should not be reminded of the fact.',
};

export const question = (entry: Entry, edit: PromptEdit): NoulQuestion => ({
  instructions: renderQuestion({ ...edit, memory: statement(entry) }),
  criteria: edit.own ? NEEDS_BY_RULES : SCENE_NEEDS,
});

/** The list's memories the player put on, and those the model did, each in the list's order. */
function split(view: RoomView): { own: Array<Entry>; learned: Array<Entry> } {
  const byPlayer = new Set(
    view.known.flatMap((row) => (row.list === LISTED.player ? [row.nodeId] : [])),
  );
  return {
    own: view.standing.filter((entry) => byPlayer.has(entry.nodeId)),
    learned: view.standing.filter((entry) => !byPlayer.has(entry.nodeId)),
  };
}

export function createStandingOrder(deps: StandingDeps): StandingOrder {
  const answers = createSceneAnswers(deps, {
    question: (entry) => question(entry, deps.prompt()),
    about: (chatId) => `Standing list of chat ${chatId}`,
    failed: (chatId) =>
      `Cannot tell which memories of chat ${chatId}'s standing list its scene needs, so the list keeps its order`,
  });
  return {
    read(chatId, view, recent) {
      // A room that may not ask now goes on by the reply it last asked about.
      if (!deps.credential(chatId)) {
        return;
      }
      const fits = size(view.standing.map(statement).join('\n')) <= deps.limit();
      answers.read(chatId, fits ? [] : split(view).learned, recent);
    },
    order(chatId, view, recent) {
      const scored = answers.of(chatId, recent);
      if (!scored) {
        return view.standing;
      }
      const { own, learned } = split(view);
      const chance = (entry: Entry) => scored.get(entry.revision) ?? 0;
      const needed = learned
        .filter((entry) => chance(entry) >= NEEDED)
        .sort((a, b) => chance(b) - chance(a));
      return [...own, ...needed, ...learned.filter((entry) => !needed.includes(entry))];
    },
    close: answers.close,
    onChange: answers.onChange,
  };
}
