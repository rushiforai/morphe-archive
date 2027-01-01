// Finding memories by semantic search, with an encoder that runs on the device or
// with a provider. The player chooses the encoder pack every room uses, or none. One that is not on
// the device is downloaded first, and the one in use stays until it is there. A room's
// entries are encoded in the background with the pack, as its view is prepared, and their vectors
// kept in the database by pack and the text encoded, so entries that say the same share one and an
// entry restored or imported with the text it had is not encoded again. An entry that was edited,
// removed, or rewound away is simply no longer among the entries compared. Only a view's entries
// are ever encoded, so nothing the view left out can be found this way. The runtime holds one pack
// at a time. The room the player is in goes first, so a
// room opened again after the pack changed is encoded at once, ahead of the rooms opened before it.
// While a room's entries are encoded, how far they are is in the state for the composer and the
// pages to show, as is how many had vectors when encoding last left the room, and in an Android notification that keeps the app running until nothing is left
// to encode. A pack that fails to encode waits for the room's next view, choice, or a retry,
// and its error clears once it encodes again. A cloud pack is sent several requests of a room's
// entries at once; when its provider refuses one for its rate limit, the entries wait and are sent
// again, one request at a time.
//
// A draft is encoded on the device too, after it has rested, and compared in memory. Nothing here
// touches the network except the download of the pack the player chose, and a cloud pack: each room
// sends its entries, and each draft that rested longer, to the provider of the player's AI
// connection, without anything waiting on the answer. A room that learns also ranks what it knows
// against the turns it reads (`ranked`), which sends those turns to a cloud pack's provider.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { BatchItem } from 'drizzle-orm/batch';
import { and, eq, inArray, like, sql } from 'drizzle-orm/sql';
import { readSettings, storeSettings } from '../room/consent.ts';
import { revision, setting, sharedVector, vectorRef } from '../schema.ts';
import type { Entry } from '../store/view.ts';
import { isRateLimited } from './cloud.ts';
import type { CloudEncoder } from './cloud.ts';
import { createDrafts } from './drafts.ts';
import { createRoomNotice } from './notice.ts';
import { createPace } from './pace.ts';
import type { Pace } from './pace.ts';
import { createRuntime } from './runtime.ts';
import { PACKS, passage, spaceOf, STRICTNESSES } from './packs.ts';
import type { Pack, Strictness } from './packs.ts';
import { digest, dot, pack as packVector, unit, unpack } from './vector.ts';
import type { Orm } from '../../../lib/database.ts';
import type { ChatNotice } from '../platform/crack.ts';
import { errorMessage } from '../../../lib/util.ts';

/** The device's encoder runtime. Every call rejects when it fails. */
export interface EncoderHost {
  /** Whether the app carries the runtime at all. */
  available(): Promise<boolean>;
  /** The pack's whole files on the device, by name, with their sizes. */
  files(pack: string): Promise<Record<string, number>>;
  /** Fetches the file and keeps it only when it has the SHA-256. */
  download(url: string, pack: string, file: string, sha256: string): Promise<void>;
  progress(pack: string, file: string): Promise<{ done: number; total: number } | null>;
  cancel(pack: string, file: string): Promise<void>;
  remove(pack: string): Promise<void>;
  /** Makes the pack the one loaded, in place of any other. */
  load(pack: string): Promise<void>;
  unload(): Promise<void>;
  /** Rejects when the pack is not the one loaded. */
  embed(pack: string, text: string): Promise<Array<number>>;
}

/** An entry a draft is semantically close to, with their cosine. */
export interface SemanticMatch {
  revision: number;
  score: number;
}

export interface PackState {
  pack: Pack;
  installed: boolean;
  /** How many bytes of the pack have arrived, while it downloads. */
  downloading: number | null;
  /** Why the last download failed, or why the pack could not encode. */
  error?: string;
  /** For a cloud pack, what the AI connections lack to reach its provider, or ''. */
  missing?: string;
  /** For a cloud pack, the ID of the AI connection the player chose to send it on, or '' before they chose one. */
  credential?: string;
}

/** How far a room's entries are in getting vectors of its pack. */
export interface IndexProgress {
  pack: string;
  /** The entries of the room's view that have a vector of the pack. */
  done: number;
  total: number;
}

export interface SemanticState {
  /** Whether the app has the runtime for the packs on the device. Null until that is known. */
  available: boolean | null;
  /** Whether packs can be downloaded: the build names where from. */
  source: boolean;
  packs: ReadonlyArray<PackState>;
  /** The ID of the pack every room finds memories by semantic search with, or '' when they find them by their words only. */
  chosen: string;
  /** The ID of the pack that takes the chosen one's place once it is here, or ''. */
  switchingTo: string;
  /** How close a memory must be to be recalled, in every room and with whichever pack is chosen. */
  strictness: Strictness;
  /** The rooms whose entries are being given vectors now, by chat ID. */
  indexing: ReadonlyMap<string, IndexProgress>;
  /** How many of each room's entries had a vector of the chosen pack when encoding last left the room, by chat ID. */
  indexed: ReadonlyMap<string, IndexProgress>;
}

/**
 * Where a room's entries are in getting vectors, for the player: semantic search is off; its pack
 * cannot encode now, as a cloud pack without its AI connection; they are being encoded; the pack
 * failed; every entry has its vector; some have none yet, as new entries or after the pack
 * changed; or the room was not looked at since the app started.
 */
export type IndexStatus =
  | { kind: 'off' }
  | { kind: 'paused'; pack: Pack; why: string }
  | { kind: 'building'; pack: Pack; done: number; total: number }
  | { kind: 'failed'; pack: Pack; error: string }
  | { kind: 'ready'; pack: Pack; total: number }
  | { kind: 'stale'; pack: Pack; left: number }
  | { kind: 'changed'; pack: Pack }
  | { kind: 'unknown'; pack: Pack };

export function indexStatus(state: SemanticState, chatId: string | undefined): IndexStatus {
  const chosen = state.packs.find((each) => each.pack.id === state.chosen);
  if (!chosen) {
    return { kind: 'off' };
  }
  const { pack } = chosen;
  if (!chosen.installed) {
    return {
      kind: 'paused',
      pack,
      why: pack.cloud
        ? chosen.missing || '쓸 AI 연결이 없습니다.'
        : state.available === false
          ? '이 앱에서는 이 모델을 돌릴 수 없습니다.'
          : '모델 파일이 이 기기에 없습니다.',
    };
  }
  const building = chatId === undefined ? undefined : state.indexing.get(chatId);
  if (building?.pack === pack.id) {
    return { kind: 'building', pack, done: building.done, total: building.total };
  }
  if (chosen.error) {
    return { kind: 'failed', pack, error: chosen.error };
  }
  const last = chatId === undefined ? undefined : state.indexed.get(chatId);
  if (!last) {
    return { kind: 'unknown', pack };
  }
  if (last.pack !== pack.id) {
    return { kind: 'changed', pack };
  }
  return last.done < last.total
    ? { kind: 'stale', pack, left: last.total - last.done }
    : { kind: 'ready', pack, total: last.total };
}

export interface Semantic {
  /** The same object until something changes. */
  state(): SemanticState;
  onChange(listener: () => void): () => void;
  download(packId: string): Promise<void>;
  cancel(packId: string): void;
  /** Deletes the pack's files. When rooms find by it, they go back to none. */
  remove(packId: string): Promise<void>;
  /**
   * Stores the pack as every room's, in place of any other, or with null turns semantic search off.
   * Rejects when it cannot be stored. A pack that is not here is fetched first, or for a cloud pack
   * waits for a connection, and the one chosen now stays until then.
   */
  choose(packId: string | null): Promise<void>;
  /** Stores how close a memory must be to be recalled, for every room and pack. Rejects when it cannot be stored. */
  setStrictness(strictness: Strictness): Promise<void>;
  /** The room's entries, as its view now holds them: those without a vector of the room's pack get one in the background. */
  index(chatId: string, entries: ReadonlyArray<Entry>): void;
  /**
   * The room's entries changed in the store, whether or not it is open: `read` reads them, and those
   * without a vector get one. The app is kept running from this call on, so what kept it running
   * for the change may let go.
   */
  refresh(chatId: string, read: () => Promise<ReadonlyArray<Entry>>): void;
  /**
   * The player came to the room, or back to it: its entries get vectors before every other room's,
   * which wait meanwhile, and are tried again after a failure.
   */
  focus(chatId: string): void;
  /** Stores the AI connection a cloud pack is sent on, by its ID, for every room. Rejects when it cannot be stored. */
  connect(packId: string, credential: string): Promise<void>;
  /** Tries again what the pack failed at: downloads it when it is not here, or gives vectors to the rooms that chose it. */
  retry(packId: string): void;
  /** The room stopped using the plugin: forgets its entries, and encodes no more of them. */
  close(chatId: string): void;
  /**
   * Whether rooms find memories by semantic search, and never by their words: a pack is chosen, or
   * which one is not known yet. They do so also while the pack cannot encode, and then recall
   * nothing, and while some entries have no vector yet, which are then not found.
   */
  on(): boolean;
  /**
   * The entries semantically nearest the text by the room's pack and close enough to be recalled for
   * it alone, nearest first. Null when the room chose none, or when a newer text was
   * asked about meanwhile. Rejects when the text cannot be encoded.
   */
  query(entries: ReadonlyArray<Entry>, text: string): Promise<Array<SemanticMatch> | null>;
  /**
   * For each text, the room's entries semantically close enough to it, nearest first, by the room's
   * pack. Unlike `query` it takes the place of no draft that is being asked about. Null
   * when the room chose no pack, or when the pack cannot encode.
   */
  passages(
    entries: ReadonlyArray<Entry>,
    texts: ReadonlyArray<string>,
  ): Promise<Array<Array<SemanticMatch>> | null>;
  /**
   * Of the revisions, every one that has a vector of the pack, nearest first by the text it is
   * nearest to, however far: what the learner ranks a room's memories by. Unlike `query` and
   * `passages` it has no cutoff, and it reads the vectors as stored, so the room need
   * not be open. It encodes nothing but the texts, which a cloud pack is sent. Null when no pack is
   * chosen or the pack cannot encode, and once `signal` aborts, after which no more texts are
   * encoded and a cloud pack's request is cancelled.
   */
  ranked(
    revisions: ReadonlyArray<number>,
    texts: ReadonlyArray<string>,
    signal?: AbortSignalLike,
  ): Promise<Array<SemanticMatch> | null>;
  /** Sends the draft a cloud pack holds while it rests now. */
  hurry(): void;
  /**
   * Calls back with the room whose entries got vectors, or whose pack changed, and with null when
   * how close a memory must be changed for every room.
   */
  onIndexed(listener: (chatId: string | null) => void): () => void;
}

export interface SemanticDeps {
  orm: Orm;
  ready: Promise<void>;
  host: EncoderHost;
  /** SHA-256, at once. A text's vector is kept by its hash. */
  sha256: (bytes: Uint8Array) => Uint8Array;
  /** Where packs are fetched from, without a closing slash, or '' when the build names no place. */
  packsUrl: string;
  /** The providers that encode cloud packs, once the AI connections are loaded. Without it there are no cloud packs. */
  cloud?: { encoder: CloudEncoder; ready: Promise<void> };
  warn(message: string): void;
  /** Tells the player why a pack could not download or encode. */
  alert(message: string): void;
  /**
   * Shows the room being encoded in a notification, which keeps the app running until nothing is
   * left to encode. Without it no notification shows.
   */
  notice?: ChatNotice;
}

const PROGRESS_MS = 700;
/** How long a draft rests before a cloud pack sends it, so typing sends few. */
export const CLOUD_REST_MS = 800;
/** The most entries one call to a provider encodes. */
const CLOUD_BATCH = 32;
/**
 * The most requests of a room's entries a provider is sent at once. Crack's HTTP client runs five
 * to a host at a time, and the fifth stays free for a draft.
 */
const CLOUD_PARALLEL = 4;
/** The most revisions one statement reads the vectors of. */
const READ_BATCH = 500;
/** The `setting` that holds the AI connection a cloud pack is sent on, after the pack's ID. */
const CONNECTION = 'embed.credential.';
const ENCODER = 'encoder';
const STRICTNESS = 'encoder.strictness';

export function createSemantic(deps: SemanticDeps): Semantic {
  const { orm, host } = deps;
  const listeners = new Set<() => void>();
  const indexed = new Set<(chatId: string | null) => void>();
  const offered = PACKS.filter((pack) => !pack.cloud || deps.cloud);
  let state: SemanticState = {
    available: null,
    source: !!deps.packsUrl,
    packs: offered.map((pack) => ({ pack, installed: false, downloading: null })),
    chosen: '',
    switchingTo: '',
    strictness: 'standard',
    indexing: new Map(),
    indexed: new Map(),
  };
  const runtime = createRuntime(host);
  /** The downloads under way, by pack ID, and whether the player stopped each, which is not a failure to report. */
  const downloads = new Map<string, { stopped: boolean }>();
  /** The vectors in memory, by space and revision. */
  const vectors = new Map<string, Map<number, Float32Array>>();
  /** The entries of the rooms that are open or learned since the app started. */
  const rooms = new Map<string, ReadonlyArray<Entry>>();
  /** The newest read of each room whose entries changed in the store, until it ends. */
  const reading = new Map<string, object>();
  /** The rooms asked for while encoding worked on one: a failure meanwhile does not end their turn. */
  const asked = new Set<string>();
  /** The room the player is in, whose entries are encoded first. */
  let focus: string | null = null;
  /** Encoding is idle, or works through the rooms: `wake` ends its `pause`, to look again at what is to be encoded. */
  let indexer: { kind: 'idle' } | { kind: 'working'; wake: () => void } = { kind: 'idle' };
  const pause = (ms: number) =>
    new Promise<void>((resolve) => {
      const timer = setTimeout(resolve, ms);
      indexer = {
        kind: 'working',
        wake() {
          clearTimeout(timer);
          resolve();
        },
      };
    });
  const wake = () => {
    if (indexer.kind === 'working') {
      indexer.wake();
    }
  };
  /** The packs that failed to encode: their rooms wait until one is asked for again. */
  const failed = new Set<string>();
  /** The drafts asked about: the one resting, the one being encoded, and the one waiting for it. */
  const drafts = createDrafts<Array<SemanticMatch>>();
  const notice = createRoomNotice(deps.notice, '의미 검색 준비 중');
  /** Lets the app sleep once no room is read or encoded. */
  const rest = () => {
    if (!reading.size && indexer.kind === 'idle') {
      notice.hide();
    }
  };
  /** The AI connection the player chose for each cloud pack, by pack ID. */
  let connections = new Map<string, string>();

  const publish = (next: Partial<SemanticState>) => {
    state = { ...state, ...next };
    listeners.forEach((listener) => listener());
  };
  const patch = (packId: string, next: Partial<PackState>) =>
    publish({
      packs: state.packs.map((each) => (each.pack.id === packId ? { ...each, ...next } : each)),
    });
  const find = (packId: string | null | undefined) => offered.find((pack) => pack.id === packId);
  /** The pack the rooms find by, when its files are here. */
  const packOf = () =>
    state.packs.find((each) => each.installed && each.pack.id === state.chosen)?.pack;
  const progress = (chatId: string, next: IndexProgress | null) => {
    if (next) {
      notice.show(chatId, next.done, next.total);
    }
    const indexing = new Map(state.indexing);
    if (next) {
      indexing.set(chatId, next);
    } else if (!indexing.delete(chatId)) {
      return;
    }
    publish({ indexing });
  };
  /** Keeps how many of the room's entries have a vector of the pack among those known. */
  const record = (
    chatId: string,
    pack: Pack,
    entries: ReadonlyArray<Entry>,
    known = spaceVectors(spaceOf(pack)),
  ) => {
    const done = entries.filter((entry) => known.has(entry.revision)).length;
    const last = state.indexed.get(chatId);
    if (last?.pack === pack.id && last.done === done && last.total === entries.length) {
      return;
    }
    const indexed = new Map(state.indexed);
    indexed.set(chatId, { pack: pack.id, done, total: entries.length });
    publish({ indexed });
  };

  const spaceVectors = (space: string) => {
    const inSpace = vectors.get(space) ?? new Map<number, Float32Array>();
    vectors.set(space, inSpace);
    return inSpace;
  };

  /** Why a cloud pack cannot encode now, or ''. */
  const missing = (pack: Pack) =>
    pack.cloud && deps.cloud
      ? deps.cloud.encoder.missing(pack.cloud, connections.get(pack.id))
      : '';
  /** What a cloud pack's state says of its connection. */
  const reach = (pack: Pack): Partial<PackState> =>
    pack.cloud && deps.cloud
      ? {
          installed: !missing(pack),
          missing: missing(pack),
          credential: connections.get(pack.id) || '',
        }
      : {};

  async function installed(pack: Pack): Promise<boolean> {
    const files = await host.files(pack.id);
    return pack.files.every((file) => files[file.name] === file.bytes);
  }

  const started = (async () => {
    const available = await host.available().catch(() => false);
    await deps.cloud?.ready.catch(() => {});
    await deps.ready;
    const stored = await orm
      .select()
      .from(setting)
      .where(like(setting.name, `${CONNECTION}%`));
    connections = new Map(stored.map((row) => [row.name.slice(CONNECTION.length), row.value]));
    const present = await Promise.all(
      offered.map((pack) =>
        available && !pack.cloud ? installed(pack).catch(() => false) : Promise.resolve(false),
      ),
    );
    const settings = await readSettings(orm, [ENCODER, STRICTNESS]);
    publish({
      available,
      packs: state.packs.map((each, at) => ({
        ...each,
        installed: present[at],
        ...reach(each.pack),
      })),
      chosen: settings.get(ENCODER) ?? '',
      strictness: STRICTNESSES.find((each) => each === settings.get(STRICTNESS)) ?? 'standard',
    });
  })()
    .catch((error: unknown) => {
      deps.warn(`Cannot start semantic search: ${errorMessage(error)}`);
      publish({ available: false });
    })
    .then(() =>
      [...rooms.keys()].forEach((chatId) => indexed.forEach((listener) => listener(chatId))),
    );

  /** Encodes texts with the pack: a cloud pack's at once and together, a device pack's one at a time behind what the runtime was asked before. */
  async function encode(
    pack: Pack,
    texts: ReadonlyArray<string>,
    signal?: AbortSignalLike,
  ): Promise<Array<Array<number>>> {
    if (pack.cloud) {
      if (!deps.cloud) {
        throw new Error('No cloud encoder');
      }
      return deps.cloud.encoder.embed(pack.cloud, texts, connections.get(pack.id), signal);
    }
    const out: Array<Array<number>> = [];
    for (const text of texts) {
      out.push(await runtime.embed(pack.id, text));
    }
    return out;
  }

  /** Lets go of the pack and the vectors that no open room uses. */
  function release(): void {
    const pack = rooms.size ? packOf() : undefined;
    const used = pack && spaceOf(pack);
    [...vectors.keys()].filter((space) => space !== used).forEach((space) => vectors.delete(space));
    void runtime
      .keep(pack?.id)
      .catch((error: unknown) => deps.warn(`Cannot unload the encoder: ${errorMessage(error)}`));
  }

  /** Gives vectors to the entries of the rooms held that have none of the pack, one room at a time. `chatId` is the room asked for, if one was. */
  async function work(chatId?: string): Promise<void> {
    if (indexer.kind === 'working') {
      if (chatId !== undefined) {
        asked.add(chatId);
      }
      return wake();
    }
    indexer = { kind: 'working', wake() {} };
    failed.clear();
    /** What the provider on a connection allows, which outlives the room it was learned in. */
    let paced: { connection: string; pace: Pace } = { connection: '', pace: createPace(1) };
    try {
      for (;;) {
        const pack = packOf();
        if (!pack || failed.has(pack.id)) {
          return;
        }
        const known = spaceVectors(spaceOf(pack));
        const due = [...rooms].filter(([, entries]) =>
          entries.some((entry) => !known.has(entry.revision)),
        );
        const next = due.find(([chatId]) => chatId === focus) ?? due.shift();
        if (!next) {
          return rooms.forEach((entries, chatId) => record(chatId, pack, entries));
        }
        const [chatId, entries] = next;
        asked.clear();
        const wanted = entries.filter((entry) => !known.has(entry.revision));
        const total = entries.length;
        const space = spaceOf(pack);
        const credential = connections.get(pack.id);
        const connection = `${pack.id} ${credential || ''}`;
        if (paced.connection !== connection) {
          paced = { connection, pace: createPace(pack.cloud ? CLOUD_PARALLEL : 1) };
        }
        const { pace } = paced;
        /** Whether the player opened another room meanwhile that waits for vectors, which goes before this one. */
        const yields = () =>
          focus !== null &&
          focus !== chatId &&
          !!rooms.get(focus)?.some((entry) => !known.has(entry.revision));
        try {
          const linked = await stored(
            pack,
            wanted.map((entry) => entry.revision),
          );
          linked.forEach((vector, rev) => known.set(rev, vector));
          const left = wanted.filter((entry) => !known.has(entry.revision));
          let done = total - left.length;
          /**
           * Whether the room still finds by this pack on the same connection and has not shown other
           * entries since or stopped using the plugin, and the player did not open a room that waits
           * for vectors: otherwise the rest is worked out for nothing, or after that room.
           */
          const current = () =>
            rooms.get(chatId) === entries &&
            packOf() === pack &&
            connections.get(pack.id) === credential &&
            !yields();
          // The revisions that say the same text, by its digest: they share one vector.
          const texts = new Map<string, { text: string; revs: Array<number> }>();
          for (const entry of left) {
            const text = passage(pack, entry);
            const key = digest(deps.sha256, text);
            const same = texts.get(key);
            if (same) {
              same.revs.push(entry.revision);
            } else {
              texts.set(key, { text, revs: [entry.revision] });
            }
          }
          /** Gives the texts' vectors to the revisions that say them, those that still exist, in one transaction. */
          const share = async (
            found: ReadonlyArray<readonly [key: string, data: string, vector: Float32Array]>,
          ) => {
            const writes = found.flatMap(([key, data]): Array<BatchItem<'sqlite'>> => {
              const same = texts.get(key);
              if (!same) {
                return [];
              }
              return [
                orm.insert(sharedVector).values({ space, digest: key, data }).onConflictDoNothing(),
                orm
                  .insert(vectorRef)
                  .select(
                    orm
                      .select({
                        space: sql<string>`${space}`.as('space'),
                        rev: revision.id,
                        digest: sql<string>`${key}`.as('digest'),
                      })
                      .from(revision)
                      .where(inArray(revision.id, same.revs)),
                  )
                  .onConflictDoUpdate({
                    target: [vectorRef.space, vectorRef.rev],
                    set: { digest: key },
                  }),
              ];
            });
            if (writes.length) {
              const [first, ...rest] = writes;
              await orm.batch([first, ...rest]);
            }
            for (const [key, , vector] of found) {
              const same = texts.get(key);
              if (!same) {
                continue;
              }
              const { revs } = same;
              revs.forEach((rev) => known.set(rev, vector));
              texts.delete(key);
              done += revs.length;
            }
          };
          if (texts.size) {
            const shared = await orm
              .select({ digest: sharedVector.digest, data: sharedVector.data })
              .from(sharedVector)
              .where(
                and(eq(sharedVector.space, space), inArray(sharedVector.digest, [...texts.keys()])),
              );
            await share(
              shared.flatMap((row) => {
                const vector = unpack(row.data);
                return vector ? [[row.digest, row.data, vector] as const] : [];
              }),
            );
          }
          const missed = [...texts];
          if (missed.length && current()) {
            progress(chatId, { pack: pack.id, done, total });
          }
          const size = pack.cloud ? CLOUD_BATCH : 1;
          const batches: Array<typeof missed> = [];
          for (let at = 0; at < missed.length; at += size) {
            batches.push(missed.slice(at, at + size));
          }
          const errors: Array<unknown> = [];
          const running = new Set<Promise<void>>();
          const send = async (batch: typeof missed) => {
            const sent = Date.now();
            try {
              const encoded = await encode(
                pack,
                batch.map(([, { text }]) => text),
              );
              pace.answered(sent);
              await share(
                batch.map(([key, { revs }], i) => {
                  const data = packVector(encoded[i]);
                  const vector = unpack(data);
                  if (!vector) {
                    throw new Error(`The encoder gave no usable vector for revision ${revs[0]}`);
                  }
                  return [key, data, vector] as const;
                }),
              );
              progress(chatId, { pack: pack.id, done, total });
            } catch (error) {
              if (!isRateLimited(error) || !pace.refused(sent, Date.now())) {
                return void errors.push(error);
              }
              batches.unshift(batch);
            }
          };
          while (current() && !errors.length && (batches.length || running.size)) {
            const wait = pace.wait(Date.now());
            const next = wait <= 0 && running.size < pace.parallel() ? batches.shift() : undefined;
            if (next) {
              const request = send(next).then(() => void running.delete(request));
              running.add(request);
              continue;
            }
            await Promise.race(batches.length && wait > 0 ? [...running, pause(wait)] : running);
            wake();
          }
          await Promise.all(running);
          if (errors.length) {
            throw errors[0];
          }
          if (
            texts.size < missed.length &&
            state.packs.find((each) => each.pack.id === pack.id)?.error
          ) {
            patch(pack.id, { error: undefined });
          }
          if (packOf() === pack) {
            indexed.forEach((listener) => listener(chatId));
          }
        } catch (error) {
          deps.warn(`Cannot encode memories with ${pack.id}: ${errorMessage(error)}`);
          // A failure on a connection the player replaced meanwhile says nothing of the new one.
          if (connections.get(pack.id) !== credential || asked.has(chatId)) {
            continue;
          }
          // The room the player opened meanwhile gets a try of its own, as when it is opened after the failure.
          if (!yields() && !asked.size) {
            failed.add(pack.id);
          }
          patch(pack.id, { error: errorMessage(error).split('\n')[0] });
          deps.alert(`${pack.title} — ${errorMessage(error).split('\n')[0]}`);
        } finally {
          record(chatId, pack, entries, known);
          progress(chatId, null);
        }
      }
    } finally {
      indexer = { kind: 'idle' };
      rest();
    }
  }

  async function nearest(
    pack: Pack,
    entries: ReadonlyArray<Entry>,
    text: string,
  ): Promise<Array<SemanticMatch> | null> {
    const asked = unit((await encode(pack, [pack.queryPrefix + text]))[0]);
    if (!asked || packOf() !== pack) {
      return null;
    }
    return closest(pack, entries, asked);
  }

  /** The entries whose vector of the pack is close enough to the text's, nearest first. */
  function closest(
    pack: Pack,
    entries: ReadonlyArray<Entry>,
    asked: Float32Array,
  ): Array<SemanticMatch> {
    const known = spaceVectors(spaceOf(pack));
    return entries
      .flatMap((entry): Array<SemanticMatch> => {
        const vector = known.get(entry.revision);
        return vector && vector.length === asked.length
          ? [{ revision: entry.revision, score: dot(asked, vector) }]
          : [];
      })
      .filter((match) => match.score > pack.cutoffs[state.strictness])
      .sort((a, b) => b.score - a.score);
  }

  /** The vectors of the pack the revisions have: those in memory, and the rest as stored. */
  async function stored(
    pack: Pack,
    revisions: ReadonlyArray<number>,
  ): Promise<Map<number, Float32Array>> {
    const space = spaceOf(pack);
    const held = vectors.get(space);
    const found = new Map<number, Float32Array>();
    const absent: Array<number> = [];
    for (const rev of revisions) {
      const vector = held?.get(rev);
      if (vector) {
        found.set(rev, vector);
      } else {
        absent.push(rev);
      }
    }
    for (let at = 0; at < absent.length; at += READ_BATCH) {
      const rows = await orm
        .select({ rev: vectorRef.rev, data: sharedVector.data })
        .from(vectorRef)
        .innerJoin(
          sharedVector,
          and(eq(sharedVector.space, vectorRef.space), eq(sharedVector.digest, vectorRef.digest)),
        )
        .where(
          and(
            eq(vectorRef.space, space),
            inArray(vectorRef.rev, absent.slice(at, at + READ_BATCH)),
          ),
        );
      for (const row of rows) {
        const vector = unpack(row.data);
        if (vector) {
          found.set(row.rev, vector);
        }
      }
    }
    return found;
  }

  /** Stores the pack every room finds by, puts it in force, and tells the open rooms. */
  async function chose(chosen: string): Promise<void> {
    await storeSettings(orm, { [ENCODER]: chosen });
    drafts.dropWaiting();
    publish({ chosen, switchingTo: '' });
    release();
    [...rooms.keys()].forEach((chatId) => indexed.forEach((listener) => listener(chatId)));
    void work();
  }

  /** Puts the pack in force once it is here, when the player chose it before. */
  async function arrived(packId: string): Promise<void> {
    if (
      state.switchingTo === packId &&
      state.packs.some(({ pack, installed }) => pack.id === packId && installed)
    ) {
      await chose(packId);
    }
  }

  const semantic: Semantic = {
    state() {
      if (state.available === null) {
        return state;
      }
      const packs = state.packs.map((each) => {
        const next = reach(each.pack);
        return each.pack.cloud &&
          (each.installed !== next.installed ||
            each.missing !== next.missing ||
            each.credential !== next.credential)
          ? { ...each, ...next }
          : each;
      });
      if (packs.some((each, at) => each !== state.packs[at])) {
        state = { ...state, packs };
      }
      return state;
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },

    async download(packId) {
      await started;
      const pack = find(packId);
      if (!pack || pack.cloud || downloads.has(packId) || !deps.packsUrl) {
        return;
      }
      const download = { stopped: false };
      downloads.set(packId, download);
      patch(packId, { downloading: 0, error: undefined });
      let before = 0;
      let file = pack.files[0];
      const watching = () => downloads.get(packId) === download;
      const watch = () => {
        if (!watching()) {
          return;
        }
        host.progress(packId, file.name).then(
          (progress) => {
            if (watching() && progress) {
              patch(packId, { downloading: before + progress.done });
            }
          },
          () => {},
        );
        setTimeout(watch, PROGRESS_MS);
      };
      setTimeout(watch, PROGRESS_MS);
      try {
        const have = await host.files(packId);
        for (file of pack.files) {
          if (have[file.name] !== file.bytes) {
            // The host stops only a file on its way.
            if (download.stopped) {
              throw new Error('The download was stopped');
            }
            await host.download(
              `${deps.packsUrl}/${packId}/${file.name}`,
              packId,
              file.name,
              file.sha256,
            );
          }
          before += file.bytes;
        }
        patch(packId, { installed: await installed(pack), downloading: null });
        await arrived(packId);
        void work();
      } catch (error) {
        if (download.stopped) {
          patch(packId, { downloading: null });
        } else {
          patch(packId, { downloading: null, error: errorMessage(error).split('\n')[0] });
          deps.alert(`${pack.title} — ${errorMessage(error).split('\n')[0]}`);
        }
      } finally {
        downloads.delete(packId);
      }
    },

    cancel(packId) {
      const download = downloads.get(packId);
      if (download) {
        download.stopped = true;
      }
      if (state.switchingTo === packId) {
        publish({ switchingTo: '' });
      }
      find(packId)?.files.forEach((file) => void host.cancel(packId, file.name).catch(() => {}));
    },

    async remove(packId) {
      await started;
      if (find(packId)?.cloud) {
        return;
      }
      if (state.chosen === packId) {
        await chose('');
      }
      await runtime.remove(packId);
      patch(packId, { installed: false, error: undefined });
    },

    async choose(packId) {
      await started;
      const pack = find(packId);
      if (pack?.cloud) {
        patch(pack.id, reach(pack));
      }
      const { switchingTo } = state;
      if (switchingTo && switchingTo !== packId) {
        semantic.cancel(switchingTo);
      }
      if ((packId || '') === state.chosen || (packId && !pack)) {
        return;
      }
      if (pack) {
        patch(pack.id, { error: undefined });
        if (!state.packs.some((each) => each.pack.id === packId && each.installed)) {
          publish({ switchingTo: pack.id });
          void semantic.download(pack.id);
          return;
        }
      }
      await chose(pack?.id || '');
    },

    async setStrictness(strictness) {
      await started;
      if (strictness === state.strictness) {
        return;
      }
      await storeSettings(orm, { [STRICTNESS]: strictness });
      publish({ strictness });
      indexed.forEach((listener) => listener(null));
    },

    index(chatId, entries) {
      rooms.set(chatId, entries);
      void started.then(() => work(chatId));
    },

    refresh(chatId, read) {
      const mine = {};
      reading.set(chatId, mine);
      if (packOf()) {
        notice.show(chatId, 0, 0, (name) => `${name} · 준비할 기억 확인 중`);
      }
      void read()
        .then(async (entries) => {
          await started;
          if (reading.get(chatId) === mine) {
            reading.delete(chatId);
            rooms.set(chatId, entries);
            void work(chatId);
          }
        })
        .catch((error: unknown) => {
          deps.warn(`Cannot read the memories of chat ${chatId}: ${errorMessage(error)}`);
          if (reading.get(chatId) === mine) {
            reading.delete(chatId);
          }
        })
        .then(rest);
    },

    focus(chatId) {
      focus = chatId;
      if (rooms.has(chatId)) {
        void started.then(() => work(chatId));
      }
    },

    async connect(packId, credential) {
      await started;
      const pack = find(packId);
      if (!pack?.cloud) {
        return;
      }
      await storeSettings(orm, { [CONNECTION + pack.id]: credential });
      connections.set(pack.id, credential);
      failed.delete(pack.id);
      patch(pack.id, { ...reach(pack), error: undefined });
      await arrived(pack.id);
      void work();
    },

    retry(packId) {
      if (
        state.packs.some(({ pack, installed }) => pack.id === packId && !pack.cloud && !installed)
      ) {
        void semantic.download(packId);
        return;
      }
      failed.delete(packId);
      patch(packId, { error: undefined });
      void started.then(() => work());
    },

    close(chatId) {
      rooms.delete(chatId);
      reading.delete(chatId);
      release();
    },

    query(entries, text) {
      const pack = packOf();
      drafts.dropResting();
      if (!pack || !text.trim()) {
        return Promise.resolve(null);
      }
      return drafts.ask(
        () =>
          nearest(pack, entries, text).catch((error: unknown) => {
            deps.warn(`Cannot compare a draft by semantic search: ${errorMessage(error)}`);
            throw error;
          }),
        pack.cloud ? CLOUD_REST_MS : 0,
      );
    },

    on: () => state.available === null || state.chosen !== '',

    async passages(entries, texts) {
      await started;
      const pack = packOf();
      if (!pack || failed.has(pack.id)) {
        return null;
      }
      try {
        const encoded: Array<Array<number>> = [];
        for (let at = 0; at < texts.length; at += CLOUD_BATCH) {
          encoded.push(
            ...(await encode(
              pack,
              texts.slice(at, at + CLOUD_BATCH).map((text) => pack.queryPrefix + text),
            )),
          );
          if (packOf() !== pack) {
            return null;
          }
        }
        return encoded.map((vector) => {
          const asked = unit(vector);
          return asked ? closest(pack, entries, asked) : [];
        });
      } catch (error) {
        deps.warn(`Cannot compare a text by semantic search: ${errorMessage(error)}`);
        return null;
      }
    },

    async ranked(revisions, texts, signal) {
      await started;
      const pack = packOf();
      if (!pack || failed.has(pack.id)) {
        return null;
      }
      try {
        const known = await stored(pack, revisions);
        if (!known.size || !texts.length) {
          return [];
        }
        const asked: Array<Float32Array> = [];
        for (let at = 0; at < texts.length; at += CLOUD_BATCH) {
          if (signal?.aborted) {
            return null;
          }
          const encoded = await encode(
            pack,
            texts.slice(at, at + CLOUD_BATCH).map((text) => pack.queryPrefix + text),
            signal,
          );
          for (const vector of encoded) {
            asked.push(...[unit(vector)].flatMap((each) => each || []));
          }
        }
        if (packOf() !== pack) {
          return null;
        }
        return revisions
          .flatMap((revision): Array<SemanticMatch> => {
            const vector = known.get(revision);
            const scores = vector
              ? asked.flatMap((each) => (each.length === vector.length ? [dot(each, vector)] : []))
              : [];
            return scores.length ? [{ revision, score: Math.max(...scores) }] : [];
          })
          .sort((a, b) => b.score - a.score);
      } catch (error) {
        if (!signal?.aborted) {
          deps.warn(`Cannot rank memories by semantic search: ${errorMessage(error)}`);
        }
        return null;
      }
    },

    hurry: () => drafts.hurry(),

    onIndexed(listener) {
      indexed.add(listener);
      return () => indexed.delete(listener);
    },
  };
  return semantic;
}
