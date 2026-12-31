// Which of the plugin's features are on, kept as the document `settings`: an object with true or false
// under each feature the user turned on or off. A feature it does not name is on, also one added later,
// unless OFF_AT_FIRST lists it.
//
// Crack's modules load before the stored settings do, so a feature hooks Crack whether it is on or
// not, and asks when Crack calls the hook or draws the component.
import { pluginDocuments } from '../../lib/documents.ts';
import { useSyncExternalStore } from '../../lib/react.ts';
import { createSettingsStore } from '../../lib/settings.ts';
import type { SettingsStore } from '../../lib/settings.ts';
import { isRecord } from '../../lib/util.ts';
import { migrations } from './migrations.ts';

export type Feature =
  | 'homeSwitch'
  | 'unsafetyBadge'
  | 'thumbnailPreview'
  | 'swipeTabs'
  | 'hideKujiRequest'
  | 'newWorksTab'
  | 'dailyAttendance'
  | 'modelStatus'
  | 'hideDefaultChatSets'
  | 'hideChatSets'
  // The query parameter editor. Stored under this name since it took only SVG images.
  | 'svgParams'
  | 'composerGuard'
  | 'scrolledPress'
  | 'seasonalIcons';

const OFF_AT_FIRST: ReadonlySet<Feature> = new Set<Feature>([
  'newWorksTab',
  'dailyAttendance',
  'hideChatSets',
  'hideKujiRequest',
]);

/** What the user turned on or off, also features this version does not know. */
type Choices = Readonly<Record<string, boolean | undefined>>;

function readChoices(stored: unknown): Choices {
  return isRecord(stored)
    ? Object.fromEntries(
        Object.entries(stored).filter(
          (entry): entry is [string, boolean] => typeof entry[1] === 'boolean',
        ),
      )
    : {};
}

/** Undefined until openSettings, since some features hook Crack before the plugin's init. */
let settings: SettingsStore<Choices> | undefined;
const listeners = new Set<() => void>();

export const isOn = (feature: Feature): boolean =>
  settings?.get()[feature] ?? !OFF_AT_FIRST.has(feature);

/**
 * What the user set a switch to, also one of a feature this plugin no longer has, once the stored
 * settings are read. Undefined for one the user never set.
 */
export async function storedSwitch(name: string): Promise<boolean | undefined> {
  await settings?.settled();
  return settings?.get()[name];
}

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
  const store = createSettingsStore({
    documents: pluginDocuments(db, migrations),
    parse: readChoices,
    report: (message) => logger.error(message),
  });
  settings = store;
  store.subscribe(() => listeners.forEach((listener) => listener()));

  return (feature: Feature, on: boolean) =>
    store.change((choices) => ({ ...choices, [feature]: on }));
}
