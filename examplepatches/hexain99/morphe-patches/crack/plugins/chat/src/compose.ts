// The one message several plugins' blocks and the player's text make together, within the length
// Crack's server takes. The player's text is never changed and a block is in whole or out whole.
// Blocks of the player's picks reserve their space first; the plugins then take what is left, one
// after another in the priority the player gave them. Where a block goes is not a matter of
// priority: before or after the text as its plugin says, and by plugin ID within a side.
import type { Block, Fit } from './api.ts';

/**
 * The longest message that Crack's server takes, in UTF-16 units, as a string's length counts. It
 * counts so in an edit, which is how blocks leave a message and are written onto one for a reroll.
 * It takes a new message by its code points, so one with emoji could be sent longer than it can be edited.
 */
export const MESSAGE_LIMIT = 2000;
export const SEPARATOR = '\n\n';

/** What one plugin offers for a message. */
export interface Source {
  /** The plugin's ID, unique among the sources of a message. */
  id: string;
  position: 'before' | 'after';
  minimum?: Block;
  fit?: Fit;
}

export interface Placed {
  id: string;
  position: 'before' | 'after';
  block: Block;
}

export type Composition =
  /** `blocks` are in the order their texts appear in `text`. */
  | { held: false; text: string; blocks: ReadonlyArray<Placed> }
  /** The text and the picks do not fit together. `required` are the plugins whose picks reserved space, `over` how many UTF-16 units too many. */
  | { held: true; over: number; required: ReadonlyArray<string> };

/** The message the text makes with the blocks, which are in the order their texts appear. */
export const assemble = (original: string, blocks: ReadonlyArray<Placed>): string =>
  [
    ...blocks.filter((placed) => placed.position === 'before').map((placed) => placed.block.text),
    original,
    ...blocks.filter((placed) => placed.position === 'after').map((placed) => placed.block.text),
  ]
    .filter(Boolean)
    .join(SEPARATOR);

/** The minimum when it reserves space: one with text that holds only what the player picked. */
export function reserved(minimum: Block | undefined): Block | undefined {
  if (!minimum?.text.trim() || !minimum.chips.length) {
    return undefined;
  }
  return minimum.chips.every((chip) => chip.origin === 'manual') ? minimum : undefined;
}

/** The block a source's fit gives for the room, when it has text, keeps within the room, and holds every pick of the minimum. */
function fitted(source: Source, room: number, minimum: Block | undefined): Block | undefined {
  if (room <= 0 || !source.fit) {
    return undefined;
  }
  let block: Block | null;
  try {
    block = source.fit(room);
  } catch {
    return undefined;
  }
  if (!block?.text.trim() || block.text.length > room) {
    return undefined;
  }
  const held = new Set(block.chips.map((chip) => chip.id));
  return !minimum || minimum.chips.every((chip) => held.has(chip.id)) ? block : undefined;
}

/**
 * The text of at most `limit` that `original` makes with the sources' blocks. `priority` lists the sources from the one
 * that gets space first. A text that is too long by itself goes out as it is when no pick reserves
 * space, for Crack to refuse as it would without plugins.
 */
export function compose(
  original: string,
  priority: ReadonlyArray<Source>,
  limit = MESSAGE_LIMIT,
): Composition {
  const layout = [...priority].sort((a, b) => (a.id < b.id ? -1 : a.id > b.id ? 1 : 0));
  const chosen = new Map<string, Block>();
  const side = (position: Source['position']): Array<Placed> =>
    layout.flatMap((source) => {
      const block = source.position === position ? chosen.get(source.id) : undefined;
      return block ? [{ id: source.id, position, block }] : [];
    });
  const blocks = () => [...side('before'), ...side('after')];
  const render = () => assemble(original, blocks());

  for (const source of priority) {
    const minimum = reserved(source.minimum);
    if (minimum) {
      chosen.set(source.id, minimum);
    }
  }
  const over = render().length - limit;
  if (chosen.size && over > 0) {
    return { held: true, over, required: blocks().map((placed) => placed.id) };
  }

  for (const source of priority) {
    const minimum = chosen.get(source.id);
    chosen.delete(source.id);
    const rest = render();
    const room = limit - rest.length - (rest ? SEPARATOR.length : 0);
    const block = fitted(source, room, minimum) ?? minimum;
    if (block) {
      chosen.set(source.id, block);
    }
  }
  return { held: false, text: render(), blocks: blocks() };
}
