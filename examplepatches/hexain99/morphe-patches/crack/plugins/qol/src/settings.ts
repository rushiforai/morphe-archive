// Which of the plugin's features are on, kept as the document `settings`: an object with true or false
// under each feature the user turned on or off. A feature it does not name is on, also one added later,
// unless OFF_AT_FIRST lists it.
//
// Crack's modules load before the stored settings do, so a feature hooks Crack whether it is on or
// not, and asks when Crack calls the hook or draws the component.
import { pluginDocuments } from '../../lib/documents.ts';
import type { Documents } from '../../lib/documents.ts';
import { useSyncExternalStore } from '../../lib/react.ts';
import { errorMessage, isRecord } from '../../lib/util.ts';
import { migrations } from './migrations.ts';

const DOCUMENT = 'settings';

export type Feature =
  | 'homeSwitch'
  | 'myContentTab'
  | 'unsafetyBadge'
  | 'thumbnailPreview'
  | 'oldStoryPage'
  | 'newWorksTab'
  | 'crackerShop'
  | 'dailyAttendance'
  | 'seasonalIcons';

const OFF_AT_FIRST: ReadonlySet<Feature> = new Set<Feature>([
  'oldStoryPage',
  'newWorksTab',
  'dailyAttendance',
]);

const choices = new Map<string, boolean>();
const listeners = new Set<() => void>();
let writing: Promise<unknown> = Promise.resolve();

export const isOn = (feature: Feature): boolean =>
  choices.get(feature) ?? !OFF_AT_FIRST.has(feature);

/** Calls back after any feature is turned on or off. Returns the undo. */
export function onChange(listener: () => void): PalaceUndo {
  listeners.add(listener);
  return () => void listeners.delete(listener);
}

/** A hook: whether the feature is on. The component draws again when that changes. */
export function useOn(feature: Feature): boolean {
  return useSyncExternalStore(onChange, () => isOn(feature));
}

/** Loads the stored settings. Returns what turns a feature on or off and stores that. */
export function openSettings({ db, logger }: Pick<PalacePluginApi, 'db' | 'logger'>) {
  const documents: Documents = pluginDocuments(db, migrations);
  let isRead = false;

  async function load() {
    try {
      const text = await documents.read(DOCUMENT);
      isRead = true;
      const stored: unknown = text == null ? null : JSON.parse(text);
      if (!isRecord(stored)) {
        return;
      }
      Object.entries(stored).forEach(([feature, on]) => {
        // A choice made while the read ran is newer than what was read.
        if (typeof on === 'boolean' && !choices.has(feature)) {
          choices.set(feature, on);
        }
      });
      listeners.forEach((listener) => listener());
    } catch (error) {
      logger.error(`Cannot read the settings: ${errorMessage(error)}`);
    }
  }

  // Stores every choice, so only once the stored ones are read: it would erase them otherwise.
  async function save() {
    if (!isRead) {
      await load();
    }
    if (isRead) {
      await documents.write(DOCUMENT, JSON.stringify(Object.fromEntries(choices)));
    }
  }

  writing = load();

  return (feature: Feature, on: boolean) => {
    choices.set(feature, on);
    listeners.forEach((listener) => listener());
    writing = writing
      .then(save)
      .catch((error: unknown) => logger.error(`Cannot save the settings: ${errorMessage(error)}`));
  };
}
