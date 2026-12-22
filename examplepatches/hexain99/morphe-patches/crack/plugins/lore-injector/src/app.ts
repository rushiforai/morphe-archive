// The lore injector, assembled. Everything it needs from outside comes in as a Platform, so the
// same assembly runs on the device (index.ts) and on fakes in tests.
import { createCloudSave, type CloudSave } from './cloud/cloud-save.ts';
import type { RoomChoice } from '../../hyperthymesia/src/api.ts';
import type { SendHookDeps } from './hook/send.ts';
import { createChatState, type ChatState } from './lore/chat-state.ts';
import { type Claim, createCleanup, type Cleanup } from './lore/cleanup.ts';
import { type Consolidator, createConsolidator } from './lore/consolidate.ts';
import { createConverter, type Converter } from './lore/convert.ts';
import { createExtractor, type Extractor } from './lore/extract.ts';
import { createChatHistory, type ChatHistory } from './lore/history.ts';
import { createInjector, historyCount } from './lore/inject.ts';
import { createRefiner, type NoticeTone, type Refiner } from './lore/refine.ts';
import type { Binary } from '../../lib/binary.ts';
import type { UserFiles } from '../../lib/user-files.ts';
import {
  createCrackChat,
  type CrackChat,
  type CrackRequest,
  type ShowMessage,
} from './platform/crack.ts';
import type { Ai } from '../../ai/src/api.ts';
import type { BackgroundHold } from '../../lib/background.ts';
import { createCostLog, type CostLog } from './providers/cost.ts';
import {
  createEmbeddings,
  createEmbedTexts,
  type Embeddings,
  type EmbedTexts,
} from './providers/embed.ts';
import { createDecide } from './providers/decide.ts';
import { createGenerate, type Generate } from './providers/generate.ts';
import { createStore, type Store } from './store/store.ts';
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
  /** Shows new text for a message in the chat on screen. Without it an edit shows when the chat is opened again. */
  showMessage?: ShowMessage;
  /** Tells the user something in passing, as a toast does. */
  notify?: (message: string, tone: NoticeTone) => void;
  /** Calls back when the app comes to the foreground (true) or leaves it (false). Returns the undo. */
  watchAppState?: (listener: (active: boolean) => void) => () => void;
  /** Keeps the app running until the hold is released, also when the user leaves it. */
  keepRunning?: (title: string) => BackgroundHold;
  /** Opens a file the user picks and saves files to the Download folder. Without it packs move only as pasted JSON. */
  userFiles?: UserFiles;
  /**
   * Which memory plugin each chat uses, in an app that has the other one, Hyperthymesia. A chat that
   * uses it is not this plugin's: nothing here holds its messages, reads its log, or edits it.
   * Without it every chat is this plugin's.
   */
  rooms?: RoomChoice;
}

/** The part of the injector that a status comes from. */
export type StatusSource = 'inject' | 'extract' | 'refine';

export interface Status {
  source: StatusSource;
  text: string;
}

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
  refiner: Refiner;
  cloud: CloudSave;
  /** What the send hook calls. */
  hook: SendHookDeps;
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
  /** Whether the chat uses this plugin. False for a chat that uses the other memory plugin, and until the choices have loaded. */
  owns(chatId: string): boolean;
  /** Calls back when a chat's choice of memory plugin changes. Returns the undo. */
  onOwner(listener: () => void): () => void;
  /** Stops timers and waiting work, then resolves when every change is on disk. */
  stop(): Promise<void>;
}

export function createApp(platform: Platform): App {
  const { ai, rooms, warn } = platform;
  const owns = (chatId: string) => !rooms || rooms.owner(chatId) === 'lore-injector';
  const claim: Claim = (chatId) => (rooms ? rooms.claim(chatId, 'lore-injector') : () => true);
  /** Resolves once the stored data is loaded and it is known which chats are this plugin's. */
  const roomsReady = () => Promise.all([ready, rooms?.loaded]);
  const store = createStore(platform.db, warn);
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
  const cleanup = createCleanup(store, state, chat, warn, undefined, claim);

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
    if (next?.text === shown?.text && next?.source === shown?.source) return;
    shown = next;
    notify(listeners, shown && shown.text);
  };

  /** How many sent messages are held for injection. */
  let held = 0;
  const injectingListeners = new Set<(injecting: boolean) => void>();
  const hold = (change: 1 | -1) => {
    const was = held > 0;
    held += change;
    if (was !== held > 0) notify(injectingListeners, held > 0);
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
    owns,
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
      if (!stopped) extractor.setActive(active);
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
    claim,
  });
  // A chat that switched to the other plugin loses the work waiting for it here. What is stored stays.
  const unwatchRooms = rooms?.onChange((chatId) => {
    if (chatId === null || owns(chatId)) return;
    extractor.cancel(chatId);
    refiner.cancel(chatId);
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
    refiner,
    cloud: createCloudSave(store, platform.binary, platform.fetch),
    hook: {
      // A message typed while the data still loads waits for it.
      inject(ref: ChatRef, text: string, prevMessageId?: string) {
        if (!owns(ref.chatId)) return Promise.resolve(text);
        hold(1);
        return ready.then(() => injector.inject(ref, text, prevMessageId)).finally(() => hold(-1));
      },
      onEnterChat(ref) {
        chat.noteKind(ref.chatId, ref.kind);
        void roomsReady().then(() => {
          if (stopped || !owns(ref.chatId)) return;
          history.refresh(ref.chatId);
          void injector.prepare(ref);
          cleanup.schedule(ref, 'chat-open', CLEANUP_AFTER_OPEN_MS);
          // An extraction the app closing cut off is done once the chat is open again.
          extractor.resume(ref.chatId);
        }, ignoreFailedLoad);
      },
      onReply(ref, reply) {
        chat.noteKind(ref.chatId, ref.kind);
        void roomsReady().then(() => {
          if (!owns(ref.chatId)) return;
          // The next send reads the log that ends with this reply.
          if (!stopped) {
            history.refresh(ref.chatId);
            void injector.prepare(ref);
          }
          refiner.onReply(ref, reply);
        }, ignoreFailedLoad);
      },
      // Decided when the message is sent: one of another plugin's chat, or of a chat not known yet, is not held.
      owns,
      warn,
    },
    status: () => shown && shown.text,
    onStatus(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    chatStatus() {
      const config = store.settings.config;
      if (!config.statusBadgeEnabled) return null;
      // What extraction said stays hidden, and the others show as if it had not spoken.
      if (shown?.source === 'extract' && !config.extractStatusBadgeEnabled)
        return statuses.inject || statuses.refine;
      return shown;
    },
    injecting: () => held > 0,
    onInjecting(listener) {
      injectingListeners.add(listener);
      return () => injectingListeners.delete(listener);
    },
    owns,
    onOwner: (listener) => rooms?.onChange(listener) ?? (() => {}),
    async stop() {
      stopped = true;
      unwatchAppState?.();
      unwatchRooms?.();
      extractor.stop();
      converter.stop();
      refiner.stop();
      cleanup.stop();
      await ready;
      await store.flush();
    },
  };
}
