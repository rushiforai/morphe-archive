// What this plugin offers the other memory plugin, the lore injector: which of the two a room uses.
// A room uses at most one. Both ask the same object, which answers from memory, so neither waits
// on a database to decide what to do with a message being sent.

export const HYPERTHYMESIA_PLUGIN = 'hyperthymesia';

/** The memory plugins a room chooses between. A room that never chose uses the lore injector. */
export type MemoryPlugin = 'hyperthymesia' | 'lore-injector';

export interface RoomChoice {
  /** Resolves once the stored choices are in memory. It never rejects: choices that cannot load count as never made. */
  loaded: Promise<void>;
  /**
   * The plugin the room uses, or undefined while the stored choices still load. A plugin that gets
   * undefined leaves the room alone: it neither waits nor acts as if the room were its own.
   */
  owner: (chatId: string) => MemoryPlugin | undefined;
  /**
   * A check for work that takes time, taken when the work starts: true for as long as the room has
   * used `plugin` without a break since. A room that switched away and back answers false, so
   * what was started before the switch writes nothing after it.
   */
  claim: (chatId: string, plugin: MemoryPlugin) => () => boolean;
  /** Calls back with the room whose choice changed, and once with null when the choices have loaded. Returns the undo. */
  onChange: (listener: (chatId: string | null) => void) => () => void;
}

function isRoomChoice(value: unknown): value is RoomChoice {
  if (value == null || typeof value !== 'object') return false;
  return (
    typeof Reflect.get(value, 'owner') === 'function' &&
    typeof Reflect.get(value, 'claim') === 'function' &&
    typeof Reflect.get(value, 'onChange') === 'function'
  );
}

/**
 * The rooms' choice, or undefined in an app without this plugin, where every room uses the lore
 * injector. Runs this plugin's init first when its turn has not come, so call it in or after init.
 */
export function useRoomChoice(): RoomChoice | undefined {
  const choice = palace.plugins.use(HYPERTHYMESIA_PLUGIN);
  return isRoomChoice(choice) ? choice : undefined;
}
