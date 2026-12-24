// The lore injector, assembled. Everything it needs from outside comes in as a Platform, so the
// same assembly runs on the device (index.ts) and on fakes in tests.
import { createCloudSave } from './cloud/cloud-save.ts';
import type { CloudSave } from './cloud/cloud-save.ts';
import type { Contributor, Fit } from '../../chat/src/api.ts';
import { createChatState } from './lore/chat-state.ts';
import type { ChatState } from './lore/chat-state.ts';
import { createCleanup } from './lore/cleanup.ts';
import type { Cleanup } from './lore/cleanup.ts';
import { createConsolidator } from './lore/consolidate.ts';
import type { Consolidator } from './lore/consolidate.ts';
import { createConverter } from './lore/convert.ts';
import type { Converter } from './lore/convert.ts';
import { createExtractor } from './lore/extract.ts';
import type { Extractor } from './lore/extract.ts';
import { createChatHistory } from './lore/history.ts';
import type { ChatHistory } from './lore/history.ts';
import { createInjector, historyCount } from './lore/inject.ts';
import { createRefiner } from './lore/refine.ts';
import type { NoticeTone, Refiner } from './lore/refine.ts';
import type { Binary } from '../../lib/binary.ts';
import type { UserFiles } from '../../lib/user-files.ts';
import { createCrackChat } from '../../lib/crack-chat.ts';
import type { CrackChat, CrackRequest, RawChatMessage, ShowMessage } from '../../lib/crack-chat.ts';
import { createWikiReader } from '../../lib/story-wiki.ts';
import type { WikiReader } from '../../lib/story-wiki.ts';
import type { Ai } from '../../ai/src/api.ts';
import type { BackgroundHold } from '../../lib/background.ts';
import { createCostLog } from './providers/cost.ts';
import type { CostLog } from './providers/cost.ts';
import { createEmbeddings, createEmbedTexts } from './providers/embed.ts';
import type { Embeddings, EmbedTexts } from './providers/embed.ts';
import { createDecide } from './providers/decide.ts';
import { createGenerate } from './providers/generate.ts';
import type { Generate } from './providers/generate.ts';
import { createStore } from './store/store.ts';
import type { Store } from './store/store.ts';
import type { ChatRef } from './types.ts';
import { errorMessage } from '../../lib/util.ts';

export interface Platform {
  /** The plugin's database, where the store keeps everything. */
  db: PalaceDatabase;
  binary: Binary;
  /** The embeddings, the cloud save, and the pages URL conversion reads. Model calls go through `ai`. */
  fetch: typeof fetch;
  /** The model providers' credentials, which all plugins share, and the requester. */
  ai: Ai;
  crack: CrackRequest;
  warn: (message: string) => void;
  /** Shows new text for a message in the chat's screen. Without it an edit shows when the chat is opened again. */
  showMessage?: ShowMessage;
  /** Tells the user something in passing, as a toast does. */
  notify?: (message: string, tone: NoticeTone) => void;
  /** Calls back when the app comes to the foreground (true) or leaves it (false). Returns the undo. */
  watchAppState?: (listener: (active: boolean) => void) => () => void;
  /** Keeps the app running until the hold is released, also when the user leaves it. */
  keepRunning?: (title: string) => BackgroundHold;
  /** Opens a file the user picks and saves files to the Download folder. Without it packs move only as pasted JSON. */
  userFiles?: UserFiles;
}

/** The part of the injector that a status comes from. */
export type StatusSource = 'inject' | 'extract' | 'refine';

export interface Status {
  source: StatusSource;
  text: string;
}

/**
 * How long a message waits for its lore: the search, with a query embedding, a judge, and a rerank
 * when they are on. After that it goes out without lore.
 */
const LORE_WAIT_MS = 30_000;

/** How long after a chat opens its old injections are cleaned, so the chat's own loading goes first. */
const CLEANUP_AFTER_OPEN_MS = 4000;

export interface App {
  /** Resolves once the stored data is loaded. Nothing reads or changes the store before that. */
  ready: Promise<void>;
  store: Store;
  ai: Ai;
  binary: Binary;
  userFiles?: UserFiles;
  state: ChatState;
  chat: CrackChat;
  history: ChatHistory;
  costs: CostLog;
  generate: Generate;
  embedTexts: EmbedTexts;
  embeddings: Embeddings;
  cleanup: Cleanup;
  extractor: Extractor;
  consolidator: Consolidator;
  converter: Converter;
  /** Reads the wiki of a chat's story. */
  wiki: WikiReader;
  refiner: Refiner;
  cloud: CloudSave;
  /** What the plugin follows of a chat, as the chat plugin tells it. */
  hook: {
    /** Crack entered a chat, before any message is sent in it. */
    onEnterChat(chat: ChatRef): void;
    /** A story event was entered, so its scene is the chat's newest message. */
    onScene(chat: ChatRef): void;
    /** The story or character has finished writing a reply. */
    onReply(chat: ChatRef, reply: RawChatMessage): void;
  };
  /**
   * What the plugin offers the chat plugin for a message going out: its lore block, searched for
   * when the message is sent. A chat that never set the plugin's switch has it on when the chat is
   * this plugin's.
   */
  contribution: Pick<Contributor, 'position' | 'defaultOn' | 'onChange' | 'snapshot'>;
  /** What the injector, extraction, or the refiner is waiting on, or null. */
  status(): string | null;
  /** Calls back when the status changes. Returns the undo. */
  onStatus(listener: (text: string | null) => void): () => void;
  /**
   * The status as the chat may show it: none when 상태 배지 표시 (`statusBadgeEnabled`) is off, and
   * not extraction's when 진행 상태 표시 (`extractStatusBadgeEnabled`) is off. The same object until
   * it changes, which `onStatus` or a save of the settings announces.
   */
  chatStatus(): Status | null;
  /** Whether a message the user sent is held while lore is added to it. */
  injecting(): boolean;
  /** Calls back when `injecting` changes. Returns the undo. */
  onInjecting(listener: (injecting: boolean) => void): () => void;
  /** Stops timers and waiting work, then resolves when every change is on disk. */
  stop(): Promise<void>;
}

export function createApp(platform: Platform): App {
  const { ai, warn } = platform;
  const store = createStore(platform.db, platform.binary, warn);
  // Nothing runs before the credentials have loaded either, or a first extraction would find none.
  const ready = Promise.all([store.load(), ai.ready]).then(() => {});
  // When the data cannot load, nothing runs on it; the plugin reports that failure once.
  const ignoreFailedLoad = () => {};
  const state = createChatState(store);
  // Edits through the chat API reach the logs kept for the next send.
  const history = createChatHistory(createCrackChat(platform.crack), () =>
    historyCount(store.settings.config),
  );
  const chat = history.chat;
  const costs = createCostLog(store.values);
  const generate = createGenerate(ai, costs);
  const embedTexts = createEmbedTexts(ai, costs);
  const embeddings = createEmbeddings(store.db, embedTexts);
  const cleanup = createCleanup(store, state, chat, warn);

  function notify<T>(listeners: Set<(value: T) => void>, value: T) {
    listeners.forEach((listener) => {
      try {
        listener(value);
      } catch (error) {
        warn(`A status listener failed: ${errorMessage(error)}`);
      }
    });
  }

  // The injector, extraction, and the refiner each say what they wait on; the one that spoke last shows.
  const statuses: Record<StatusSource, Status | null> = {
    inject: null,
    extract: null,
    refine: null,
  };
  let shown: Status | null = null;
  const listeners = new Set<(text: string | null) => void>();
  const setStatus = (source: StatusSource) => (text: string | null) => {
    statuses[source] = text ? { source, text } : null;
    const next = statuses[source] || statuses.inject || statuses.extract || statuses.refine;
    if (next?.text === shown?.text && next?.source === shown?.source) {
      return;
    }
    shown = next;
    notify(listeners, shown && shown.text);
  };

  /** How many sent messages are held for injection. */
  let held = 0;
  const injectingListeners = new Set<(injecting: boolean) => void>();
  const hold = (change: 1 | -1) => {
    const was = held > 0;
    held += change;
    if (was !== held > 0) {
      notify(injectingListeners, held > 0);
    }
  };

  let stopped = false;
  const extractor = createExtractor({
    store,
    state,
    chat,
    generate,
    resolve: ai.resolve,
    embeddings,
    warn,
    status: setStatus('extract'),
    keepRunning: platform.keepRunning,
  });
  const converter = createConverter({
    store,
    state,
    generate,
    resolve: ai.resolve,
    embeddings,
    fetch: platform.fetch,
    keepRunning: platform.keepRunning,
  });
  const injector = createInjector({
    store,
    state,
    history,
    embedTexts,
    generate,
    resolve: ai.resolve,
    cleanup,
    runAutoExtract: (ref) => void extractor.run(ref),
    warn,
    status: setStatus('inject'),
  });
  // Nothing runs before the data has loaded, so nothing is cut off before then either.
  const unwatchAppState = platform.watchAppState?.((active) => {
    void ready.then(() => {
      if (!stopped) {
        extractor.setActive(active);
      }
    }, ignoreFailedLoad);
  });
  const refiner = createRefiner({
    store,
    state,
    chat,
    embedTexts,
    generate,
    decide: createDecide(ai, costs),
    resolve: ai.resolve,
    warn,
    status: setStatus('refine'),
    notify: platform.notify,
    showMessage: platform.showMessage,
  });

  return {
    ready,
    store,
    ai,
    binary: platform.binary,
    userFiles: platform.userFiles,
    state,
    chat,
    history,
    costs,
    generate,
    embedTexts,
    embeddings,
    cleanup,
    extractor,
    consolidator: createConsolidator({ store, state, generate, resolve: ai.resolve, embeddings }),
    converter,
    wiki: createWikiReader(platform.crack),
    refiner,
    cloud: createCloudSave(store, platform.binary, platform.fetch),
    hook: {
      onEnterChat(ref) {
        chat.noteKind(ref.chatId, ref.kind);
        void ready.then(() => {
          if (stopped) {
            return;
          }
          cleanup.schedule(ref, CLEANUP_AFTER_OPEN_MS);
          history.refresh(ref.chatId);
          void injector.prepare(ref);
          // An extraction the app closing cut off is done once the chat is open again.
          extractor.resume(ref.chatId);
        }, ignoreFailedLoad);
      },
      onScene(ref) {
        void ready.then(() => {
          // The next send reads the log that ends with the story event's scene.
          if (!stopped) {
            history.refresh(ref.chatId);
            void injector.prepare(ref);
          }
        }, ignoreFailedLoad);
      },
      onReply(ref, reply) {
        chat.noteKind(ref.chatId, ref.kind);
        void ready.then(() => {
          // The next send reads the log that ends with this reply.
          if (!stopped) {
            history.refresh(ref.chatId);
            void injector.prepare(ref);
          }
          refiner.onReply(ref, reply);
        }, ignoreFailedLoad);
      },
    },
    contribution: {
      position: () => (store.settings.config.position === 'after' ? 'after' : 'before'),
      defaultOn: () => true,
      onChange: () => () => {},
      snapshot(draft) {
        // A message that already carries an out-of-character note is the user's own instruction: leave it alone.
        if (stopped || draft.kind !== 'send' || draft.original.includes('OOC:')) {
          return null;
        }
        const ref: ChatRef = { chatId: draft.room.chatId, kind: draft.room.kind };
        return {
          chips: [],
          current: () => !stopped,
          // Read as the message leaves, which `prepare` holds until the settings have loaded.
          get cleanup() {
            const config = store.settings.config;
            return config.injectionCleanupEnabled
              ? { afterTurns: Math.max(1, config.injectionCleanupTurns || 8) }
              : 'keep';
          },
          wait: LORE_WAIT_MS,
          // A message typed while the data still loads waits for it.
          prepare(signal) {
            let holding = true;
            const release = () => {
              if (holding) {
                hold(-1);
              }
              holding = false;
            };
            hold(1);
            signal.addEventListener('abort', release);
            return ready
              .then(() => injector.propose(ref, draft.original, draft.prevMessageId))
              .then((fit): Fit => (room) => {
                const block = fit(room);
                return (
                  block && {
                    text: block.text,
                    chips: [
                      {
                        id: 'lore',
                        title: '로어',
                        origin: 'auto',
                        text: block.text.trim(),
                        reason: `이 메시지에 맞는 로어입니다: ${block.names.join(', ')}`,
                      },
                    ],
                    stored: () => block.record(),
                  }
                );
              })
              .finally(release);
          },
        };
      },
    },
    status: () => shown && shown.text,
    onStatus(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    chatStatus() {
      const config = store.settings.config;
      if (!config.statusBadgeEnabled) {
        return null;
      }
      // What extraction said stays hidden, and the others show as if it had not spoken.
      if (shown?.source === 'extract' && !config.extractStatusBadgeEnabled) {
        return statuses.inject || statuses.refine;
      }
      return shown;
    },
    injecting: () => held > 0,
    onInjecting(listener) {
      injectingListeners.add(listener);
      return () => injectingListeners.delete(listener);
    },
    async stop() {
      stopped = true;
      unwatchAppState?.();
      extractor.stop();
      converter.stop();
      refiner.stop();
      cleanup.stop();
      await ready;
      await store.flush();
    },
  };
}
