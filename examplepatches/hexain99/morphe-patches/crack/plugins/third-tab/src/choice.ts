// What the user has in the third place of Crack's bottom tab bar, kept as the document `tab`.
//
// Crack's tab bar may draw before the stored choice arrives. It shows the default until then.
import { getQol } from '../../qol/src/api.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { useSyncExternalStore } from '../../lib/react.ts';
import { errorMessage } from '../../lib/util.ts';
import { migrations } from './migrations.ts';

const DOCUMENT = 'tab';

const TABS = ['kuji', 'myContent', 'feed'] as const;
export type ThirdTab = (typeof TABS)[number];

let choice: ThirdTab = 'myContent';
const listeners = new Set<() => void>();

function subscribe(listener: () => void): PalaceUndo {
  listeners.add(listener);
  return () => void listeners.delete(listener);
}

function show(tab: ThirdTab) {
  choice = tab;
  listeners.forEach((listener) => listener());
}

/** A hook: the tab to show. The component draws again when that changes. */
export function useThirdTab(): ThirdTab {
  return useSyncExternalStore(subscribe, () => choice);
}

/** Loads the stored choice. Returns what changes the tab and stores that. */
export function openChoice({ db, logger }: Pick<PalacePluginApi, 'db' | 'logger'>) {
  const documents = pluginDocuments(db, migrations);
  let chosen = false;

  async function load() {
    const text = await documents.read(DOCUMENT);
    let stored = TABS.find((tab) => tab === text);
    // The 내 작품 tab used to be a switch of 편의 기능. Whoever turned it off keeps 쿠지.
    if (!stored && (await getQol()?.storedSwitch('myContentTab')) === false) {
      stored = 'kuji';
    }
    // A choice made while the read ran is newer than what was read.
    if (stored && !chosen) {
      show(stored);
    }
  }

  load().catch((error: unknown) =>
    logger.error(`Cannot read the third tab: ${errorMessage(error)}`),
  );

  return (tab: ThirdTab) => {
    chosen = true;
    show(tab);
    documents
      .write(DOCUMENT, tab)
      .catch((error: unknown) => logger.error(`Cannot save the third tab: ${errorMessage(error)}`));
  };
}
