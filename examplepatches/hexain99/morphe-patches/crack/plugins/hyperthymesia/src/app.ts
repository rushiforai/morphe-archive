// The plugin assembled on its database, so the same assembly runs on the device (index.tsx) and on
// a database in memory in tests.
import type { Chat, Detail, Room } from '../../chat/src/api.ts';
import { createAsker } from './ask/asker.ts';
import type { Asker } from './ask/asker.ts';
import { createComposer } from './compose/composer.ts';
import type { Composer } from './compose/composer.ts';
import { limitOf, LIST_BUDGET, noteOf } from './compose/preview.ts';
import { lastReplies } from './compose/recall.ts';
import type { SceneDeps } from './compose/scene.ts';
import { createStandingOrder } from './compose/standing.ts';
import { createWeighFound } from './compose/found.ts';
import { createPrompts } from './prompts.ts';
import type { Prompts } from './prompts.ts';
import { createContinuity } from './check/continuity.ts';
import type { Continuity } from './check/continuity.ts';
import { createDelivery } from './deliver/delivery.ts';
import type { Delivery } from './deliver/delivery.ts';
import type { CloudEncoder } from './embed/cloud.ts';
import { createSemantic } from './embed/semantic.ts';
import type { EncoderHost, Semantic } from './embed/semantic.ts';
import { createLearner } from './learn/learner.ts';
import type { Learner } from './learn/learner.ts';
import { createRanker } from './learn/relevance.ts';
import type { ChatNotice } from './platform/crack.ts';
import type { HistoryReader } from './platform/history.ts';
import { rerolledSince } from './platform/messages.ts';
import type { MessageLists } from './platform/messages.ts';
import type { StoryWiki, WikiReader } from '../../lib/story-wiki.ts';
import { createRoomChoices, everyRoomChoices } from './room/choice.ts';
import type { RoomChoices } from './room/choice.ts';
import { createSwitch } from './room/consent.ts';
import type { OwnSwitch, Switch } from './room/consent.ts';
import { createDecider } from './room/decider.ts';
import type { Decider } from './room/decider.ts';
import { decidable, destinationsOf, featureRef, featuresOf } from './room/destinations.ts';
import type { Chosen, Destinations, FeatureWords } from './room/destinations.ts';
import { createLearning } from './room/learning.ts';
import type { Learning } from './room/learning.ts';
import { createSessions } from './room/session.ts';
import type { ChatReader, Sessions } from './room/session.ts';
import { createTimeline } from './room/timeline.ts';
import type { Timeline } from './room/timeline.ts';
import { createDeliveryLog } from './store/delivery.ts';
import type { DeliveryLog } from './store/delivery.ts';
import { exportMemories, importMemories, readMemoryFile, writeMemoryFile } from './store/backup.ts';
import type { FileBinary, MemoryFile } from './store/backup.ts';
import { readChangelog, readUnlearned } from './store/changelog.ts';
import type { Changelog } from './store/changelog.ts';
import { createFacts } from './store/facts.ts';
import type { Amendment, Cited, PlayerCause } from './store/facts.ts';
import { createGraph, isStaleHead, staleHead } from './store/graph.ts';
import type { Collection, Graph, RoomHead, RuleDraft } from './store/graph.ts';
import { createChatNames } from './store/names.ts';
import type { ChatNames } from './store/names.ts';
import { openStore } from './store/open.ts';
import { sweep } from './store/sweep.ts';
import { LEARNED_SOURCE, prepareView } from './store/view.ts';
import type { RoomView } from './store/view.ts';
import { aiHelpers } from '../../ai/src/api.ts';
import type { Agent, Ai, AiFeature } from '../../ai/src/api.ts';
import type { UserFiles } from '../../lib/user-files.ts';
import { lastOfPlayer } from '../../lib/crack-chat.ts';
import { errorMessage } from '../../lib/util.ts';

/** A chat whose memories are on this device, whether or not Crack still has the chat. */
export interface StoredChat {
  chatId: string;
  /** The name Crack last gave it, or ''. */
  name: string;
  /** The titles of the memories it holds now, in the order they were first learned. */
  memories: ReadonlyArray<string>;
  /** When its memories last changed, or 0 when that was not kept. */
  at: number;
}

export interface App {
  /** Resolves once the database can be used. Rejects when it cannot, and then nothing is stored. */
  ready: Promise<void>;
  /** Which rooms use the plugin. */
  choices: RoomChoices;

  /** Whether rooms may add reminders to the messages they send, which a room may also choose for itself. */
  consents: OwnSwitch;
  /** Whether the reply before a message holds its reminders until the answer starts, and not the message. */
  inReply: Switch;
  /** Whether rooms let a decision model put first the memories the scene needs, of those a draft recalls and of the standing list, when not all fit in a message. */
  recallOrders: Switch;
  /** Whether rooms also recall by the words of the story's last reply. */
  replyRecalls: Switch;
  /** Whether rooms let a decision model check each finished reply against their memories. */
  replyChecks: Switch;
  /** Checks finished replies of those rooms, in the background, or undefined in an app without the ai plugin. */
  continuity?: Continuity;
  graph: Graph;
  /** What messages were sent with. */
  deliveries: DeliveryLog;
  /** Offers a message its reminders and edits them out once its reply has started. */
  delivery: Delivery;
  /** The chat plugin's record of what stored messages hold, or undefined in an app without it. */
  messages?: Platform['messages'];
  /** Whether the chat uses the plugin and allowed reminders in its messages: what the plugin's switch in the chat plugin starts as. */
  allows(chatId: string): boolean;
  /** What is in memory of the chats whose composer shows. */
  sessions: Sessions;
  /** The player came to the chat, or back to it: reads what is not in memory, and gives vectors to the entries without one, also after a failure. */
  enter(chatId: string): void;
  /** The drafts of those chats, with their picks and preview. */
  composer: Composer;
  /** Whether rooms may have a model read their completed turns, how they learn, and the AI connection and model they all ask. */
  learning: Learning;
  /** The AI connection every room's decision model checks ask, when the player chose one apart from the learning connection, and the decision model they ask. */
  decider: Decider;
  /** What the player changed in the prompts every room shares. */
  prompts: Prompts;
  /** Where the chats that turned a feature on send their turns, drafts, memories, and replies, as the choices are now. */
  destinations(): Destinations;
  /** The features that ask an AI connection, as the choices are now, for the ai plugin's list of what uses each connection. */
  features(words: FeatureWords, settings: AiFeature['settings']): Array<AiFeature>;
  /** Learns from the completed turns of those rooms, in the background. */
  learner: Learner;
  /** Semantic search with an encoder on the device, or undefined in an app without the runtime's bridge. */
  semantic?: Semantic;
  /** The player's questions about what rooms remember, or undefined in an app without the ai plugin. */
  asker?: Asker;
  /** Whether a room can learn with tools: the ai plugin is in the app. */
  agentic: boolean;
  /** The AI connections to choose from, or undefined in an app without the ai plugin. */
  ai?: Pick<Ai, 'ready' | 'connections' | 'generate' | 'decide'>;
  /** The room's prepared view: what its pinned collections hold that it may show. */
  view(chatId: string): Promise<RoomView>;
  /** The excerpts and cues of revisions the room's view holds, to show the player. */
  cited(chatId: string, revisions: ReadonlyArray<number>): Promise<Map<number, Cited>>;
  /**
   * Adds the player's changes to what the room learned, as one step of its chain: a rewind to an
   * earlier checkpoint takes them back with what was learned after it. Rejects with a changed memory
   * (`isChangedMemory`), storing nothing, when an entry is no longer what the change was made from.
   */
  amend(chatId: string, changes: ReadonlyArray<Amendment>, cause: PlayerCause): Promise<void>;
  /**
   * Forgets everything the room learned and the player changed, keeping the collections it uses and
   * every switch. Other rooms, forks too, keep what they share with it. The room then learns its chat
   * from the start if it learns.
   */
  reset(chatId: string): Promise<void>;
  /** As `reset`, but the room learns nothing until its chat is opened again. */
  clear(chatId: string): Promise<void>;
  /**
   * Takes the room back to how it was right after a step of its change history, keeping the
   * collections it uses now: what it learned and the player changed since is forgotten for good, and
   * the turns after the step wait to be learned again. With `learn` the room wakes for them, and
   * without it when its chat is opened again. Other rooms, forks too, keep what they share with it.
   * Rejects with a stale head (`isStaleHead`) when the step is no longer in the room's history.
   */
  resetTo(chatId: string, checkpoint: number, learn: boolean): Promise<void>;
  /** Forgets a room whose chat is gone: its memories, what its messages were sent with, and its name. Its switches stay. */
  remove(chatId: string): Promise<void>;
  /** The chats with memories or a history of them, last changed first. Reads only this device. */
  storedChats(): Promise<Array<StoredChat>>;
  /** Crack made the chat `branch` with the messages of `chatId` up to one of them: they keep what they were sent with. */
  branched(chatId: string, branch: string, messageId: string): Promise<void>;
  /** What the chats are called. */
  names: ChatNames;
  /** The newest `limit` steps of the room's change history, from its chain, or with `only` just the step of that checkpoint. */
  changelog(chatId: string, limit: number, only?: number): Promise<Changelog>;
  /** The steps of that history but the learning runs, by the message of the chat each belongs after. */
  timeline: Timeline;
  /**
   * What a send in the chat waits for before it goes out: the recall still pending for its draft,
   * for at most SEND_WAIT_MS. Null in a chat whose messages carry no reminders.
   */
  recalling(chatId: string): Promise<void> | null;
  /**
   * What a suggested reply the player chose waits for before it goes out: the recall for its text,
   * for at most SEND_WAIT_MS. Null in a chat whose messages carry no reminders.
   */
  choosing(chatId: string, text: string): Promise<void> | null;
  /** Makes the room use the release of the collection, or with null stop using the collection. */
  pin(chatId: string, collectionId: string, release: number | null): Promise<void>;
  /**
   * Adds a release of the collection with the rule written, or with null removed. `chatId` is the
   * room the player edits from, or null outside a room: when it uses the release edited, it moves
   * to the new one. Every other room stays on the release it pinned.
   */
  edit(
    chatId: string | null,
    from: Collection,
    nodeId: string | undefined,
    rule: Omit<RuleDraft, 'nodeId'> | null,
  ): Promise<Collection>;
  /** Deletes the collection with its rules, which no room recalls from then on. */
  deleteCollection(id: string): Promise<void>;
  /** Whether the chat's story has a wiki to import. False also when that cannot be found out. */
  hasWiki(chatId: string): Promise<boolean>;
  /**
   * Adds the rules to the collection of the story's wiki (`wikiCollectionId`), made with the story's
   * name on the first import, and makes the room use it. A rule whose title it already has is skipped.
   */
  importWiki(
    chatId: string,
    story: StoryWiki['story'],
    rules: ReadonlyArray<Omit<RuleDraft, 'nodeId'>>,
  ): Promise<void>;
  /** Reads the wiki of a chat's story, or undefined in an app without Crack's API. */
  wiki?: WikiReader;
  /** Every room's memory as a file's text, encrypted to the password unless it is '', with the file it holds. */
  exportMemories(password?: string): Promise<{ text: string; file: MemoryFile }>;
  /** The memory file in a file's text, with the password it was encrypted to. Rejects, with why for the player, for anything else. */
  readMemories(text: string, password?: string): Promise<MemoryFile>;
  /** Gives each room and collection in the file the file's memory, and puts it in force. Resolves to the rooms that changed. */
  importMemories(file: MemoryFile): Promise<Array<string>>;
  /** Opens a file the player picks and saves files to the Download folder, or undefined in an app without them. */
  userFiles?: UserFiles;
  stop(): void;
}

/** How many of the newest messages a reroll reads to find the player's message it answers. */
const REROLL_READ = 6;
/** How many of the newest messages the continuity check reads: a page, which holds what recall searched also behind a reply's rerolls. */
const CHECK_READ = 20;
/** How often a pin is tried again when something else moved the room's head meanwhile. */
const PIN_ATTEMPTS = 3;

/** The ID of the collection a story's wiki is imported into, the same in every chat of the story and after a rename. */
export const wikiCollectionId = (storyId: string): string => `wiki:${storyId}`;

/** What the plugin reaches outside its database. Tests replace it. */
export interface Platform {
  /** True in an app without the lore injector: every room uses this plugin, and none chooses. */
  everyRoom?: boolean;
  /**
   * Whether the plugin is switched on in the chat, among the plugins that add to its messages.
   * Switched off, no message, reroll, or autoPlay of the chat is given reminders. Without it every chat has it on.
   */
  switchedOn?: (chatId: string) => boolean;
  /** Crack's chat. Without it nothing of a chat is read. */
  reader?: ChatReader;
  /**
   * The name Crack lists the chat under, '' when it has none, or null when Crack has no such chat.
   * Rejects when Crack did not say. Without it no chat has a name.
   */
  listedName?: (chatId: string) => Promise<string | null>;
  /** Runs `run` after `ms`. Returns the undo. */
  later?: (run: () => void, ms: number) => () => void;
  /**
   * The chat plugin's record of the stored messages that hold blocks, which takes the reminders out
   * of a message again. Without it no message is sent with reminders.
   */
  messages?: Pick<Chat, 'holds' | 'typed' | 'onChange'>;
  /** What a chip's dialog shows of its entry. */
  details?: (
    chatId: string,
    chip: { nodeId: string; revision: number },
  ) => Promise<ReadonlyArray<Detail>>;
  /** Tells the player something went wrong. */
  alert?: (message: string) => void;
  /** Palace's AI connections. Without them nothing is learned from a chat. */
  ai?: Pick<Ai, 'ready' | 'connections' | 'generate' | 'decide'>;
  /** The ai plugin's tool loop. Without it rooms learn with one request a batch. */
  agent?: Agent;
  /** Crack's stored history of a chat. Without it nothing is learned from a chat. */
  history?: HistoryReader;
  /** The messages the chats' screens have loaded. Without them no change to the memories shows in a chat. */
  lists?: MessageLists;
  /** The wikis of stories. Without it no rules are imported from one. */
  wiki?: WikiReader;
  /** Android's notification of the chats learning or being indexed, which keeps the app running while they are. Without it none shows. */
  notice?: ChatNotice;
  /** The device's encoder runtime. Without it memories are found by their words only. */
  encoder?: EncoderHost;
  /** The device's SHA-256, at once, which semantic search keeps vectors by. Without it there is no semantic search. */
  sha256?: (bytes: Uint8Array) => Uint8Array;
  /** Where encoder packs are downloaded from. */
  packsUrl?: string;
  /** The providers that encode cloud packs with the AI connections. Without it no cloud pack is offered. */
  cloud?: CloudEncoder;
  /** Records something that is no problem, such as what a model request took. */
  log?: (message: string) => void;
  /** Files the player picks and saves, and what packs them. Without them memories are not exported or imported. */
  files?: { userFiles: UserFiles; binary: FileBinary };
}

/** The chat as the chat plugin names it. Every room is a story chat. */
const storyRoom = (chatId: string): Room => ({ chatId, kind: 'episode' });

function timer(run: () => void, ms: number): () => void {
  const id = setTimeout(run, ms);
  return () => clearTimeout(id);
}

export function createApp(
  db: PalaceDatabase,
  warn: (message: string) => void,
  platform: Platform = {},
): App {
  const { orm, ready } = openStore(db);
  const log = platform.log || (() => {});
  ready
    .then(() => sweep(db))
    .then(
      (swept) => {
        if (swept.checkpoints || swept.vectors) {
          log(
            `Deleted ${swept.checkpoints} checkpoints no chat reaches, with ${swept.revisions} revisions, and ${swept.vectors} vectors of deleted revisions or packs`,
          );
        }
      },
      (error: unknown) => warn(`Cannot delete what no chat reaches: ${errorMessage(error)}`),
    );
  const choices = platform.everyRoom ? everyRoomChoices() : createRoomChoices(orm, ready, warn);
  const uses = (chatId: string) => choices.uses(chatId) === true;
  const graph = createGraph(db, orm);
  const facts = createFacts(db, orm);
  const changelogDeps = {
    graph,
    same: (pairs: ReadonlyArray<readonly [number, number]>) => facts.same(pairs),
  };
  const timeline = createTimeline({
    lists: platform.lists ?? { data: () => undefined, onChange: () => () => {} },
    async read(chatId, since, known) {
      await ready;
      return uses(chatId) ? readUnlearned(changelogDeps, chatId, since, known) : [];
    },
    warn,
  });

  async function view(chatId: string): Promise<RoomView> {
    await ready;
    const head = (await graph.room(chatId))?.head ?? null;
    const candidates = await graph.candidates(chatId);
    return prepareView(
      candidates,
      await facts.attached(
        candidates.map((candidate) => candidate.revision),
        head,
      ),
    );
  }

  const prompts = createPrompts(orm, ready, warn);
  const note = () => noteOf(prompts.of('note'));
  const { messages, reader: stored } = platform;
  /** Crack's chat with its replies as the story wrote them, without what plugins have them hold for a message. */
  const reader: ChatReader | undefined = stored && {
    ...stored,
    recent: async (chatId, count) =>
      (await stored.recent(chatId, count)).map((turn) =>
        turn.role === 'assistant' && turn.id
          ? {
              ...turn,
              content: messages?.typed(storyRoom(chatId), turn.id, turn.content) ?? turn.content,
            }
          : turn,
      ),
  };
  const sessions = createSessions({ uses, prepare: view, reader, warn });
  const consents = createSwitch(orm, ready, warn, 'inline');
  const inReply = createSwitch(orm, ready, warn, 'in_reply');
  const deliveries = createDeliveryLog(orm, ready, warn);
  const learning = createLearning(orm, ready, warn);
  const names = createChatNames(orm, ready, platform.listedName ?? (() => Promise.resolve('')));
  const rank = createRanker(() => semantic);
  const cited = async (chatId: string, revisions: ReadonlyArray<number>) =>
    facts.cited(revisions, (await graph.room(chatId))?.head ?? null);
  const changelog = async (chatId: string, limit: number, only?: number) => {
    await ready;
    return readChangelog(changelogDeps, chatId, limit, only);
  };
  const learner = createLearner({
    ready: prompts.loaded.then(() => ready),
    uses,
    choice: (chatId) => learning.of(chatId),
    prompt: () => prompts.of('learn'),
    ai: platform.ai,
    agent: platform.agent,
    history: platform.history,
    facts,
    graph,
    additions: async (chatId) =>
      new Map((await deliveries.of(chatId)).map((record) => [record.messageId, record.addition])),
    typed: (chatId, messageId, content) =>
      platform.messages?.typed(storyRoom(chatId), messageId, content),
    known: async (chatId) => (await view(chatId)).known,
    rank,
    warn,
    log,
    later: platform.later || timer,
    notice: platform.notice,
  });
  const asker =
    platform.ai && platform.agent
      ? createAsker({
          ai: platform.ai,
          agent: platform.agent,
          model: () => learning.model(),
          view,
          rank,
          lines: (chatId) => learner.lines(chatId),
          cited,
          versions: (chatId, nodeIds) => facts.versions(chatId, nodeIds),
          changelog,
          warn,
          log,
        })
      : undefined;
  const recallOrders = createSwitch(orm, ready, warn, 'recall_order', true);
  const replyRecalls = createSwitch(orm, ready, warn, 'reply_recall', true);
  const decider = createDecider(orm, ready, warn);
  function decidesWith(chatId: string): string | undefined {
    const credentials = platform.ai?.connections() || [];
    return decidable(credentials, decider.credential() || learning.of(chatId)?.credential)?.id;
  }
  const ordersWith = (chatId: string) =>
    reminds(chatId) && recallOrders.given(chatId) ? decidesWith(chatId) : undefined;
  const { ai } = platform;
  const decisionModel = (credential: string) => {
    const model = decider.model();
    const found = ai?.connections().find((each) => each.id === credential);
    const provider = found && aiHelpers().decisionProviderOf(found.provider);
    return provider &&
      aiHelpers()
        .decisionModels(provider)
        .some(([, options]) => options.some(([, id]) => id === model))
      ? model
      : undefined;
  };
  const deciding: Pick<Ai, 'decide'> | undefined = ai && {
    decide: (state, questions, options) =>
      ai.decide(state, questions, { ...options, model: decisionModel(options.credential) }),
  };
  const semantic =
    platform.encoder && platform.sha256
      ? createSemantic({
          orm,
          ready,
          host: platform.encoder,
          sha256: platform.sha256,
          packsUrl: (platform.packsUrl || '').replace(/\/+$/, ''),
          cloud: platform.cloud && {
            encoder: platform.cloud,
            ready: platform.ai?.ready || Promise.resolve(),
          },
          warn,
          alert: platform.alert || warn,
          notice: platform.notice,
        })
      : undefined;
  const ordering: SceneDeps['ai'] | undefined = deciding && {
    decide: (state, questions, options) =>
      deciding.decide(state, questions, { ...options, feature: featureRef('order') }),
  };
  const standing =
    ordering &&
    createStandingOrder({
      ai: ordering,
      credential: ordersWith,
      limit: () => limitOf(LIST_BUDGET, inReply.common()),
      prompt: () => prompts.of('list'),
      warn,
      log,
    });
  function orderList(chatId: string): void {
    const held = sessions.view(chatId);
    const { recent } = sessions.context(chatId);
    if (held && recent) {
      standing?.read(chatId, held, recent);
    }
  }
  const composer = createComposer({
    view: sessions.view,
    context: (chatId) => ({
      ...sessions.context(chatId),
      hashes: learner.hashes(chatId),
    }),
    note,
    inReply: () => inReply.common(),
    later: platform.later || timer,
    standing: standing && ((chatId, held, recent) => standing.order(chatId, held, recent)),
    replies: (chatId) => replyRecalls.given(chatId),
    orders: (chatId) => ordersWith(chatId) !== undefined,
    weigh:
      ordering &&
      createWeighFound({
        ai: ordering,
        credential: ordersWith,
        prompt: () => prompts.of('list'),
        warn,
        log,
      }),
    near: semantic && ((entries, text) => semantic.query(entries, text)),
    hurry: semantic && (() => semantic.hurry()),
    semantic: semantic && (() => semantic.on()),
    passages: semantic && ((entries, texts) => semantic.passages(entries, texts)),
  });
  const replyChecks = createSwitch(orm, ready, warn, 'reply_check');
  const continuity =
    deciding &&
    createContinuity({
      ai: {
        decide: (state, questions, options) =>
          deciding.decide(state, questions, { ...options, feature: featureRef('replies') }),
      },
      credential: (chatId) =>
        uses(chatId) && replyChecks.given(chatId) ? decidesWith(chatId) : undefined,
      prompt: () => prompts.of('replies'),
      near: semantic && ((entries, texts) => semantic.passages(entries, texts)),
      semantic: semantic && (() => semantic.on()),
      view: sessions.view,
      async before(chatId, messageId) {
        const recent = reader ? await reader.recent(chatId, CHECK_READ) : [];
        const at = recent.findIndex((turn) => turn.id === messageId);
        if (at < 0) {
          return null;
        }
        const turnId = recent[at].parentTurnId;
        // A reroll stands next to the replies it replaced, which are no earlier replies.
        const before = recent
          .slice(0, at)
          .filter((turn) => !turnId || turn.parentTurnId !== turnId);
        const { id, content } = before[lastOfPlayer(before)] ?? { content: '' };
        return {
          message: (id && messages?.typed(storyRoom(chatId), id, content)) ?? content,
          earlier: replyRecalls.given(chatId) ? lastReplies(before) : [],
        };
      },
      warn,
      log: platform.log || (() => {}),
    });
  const switchedOn = platform.switchedOn ?? (() => true);
  const allows = (chatId: string) =>
    uses(chatId) && messages !== undefined && consents.given(chatId);
  const reminds = (chatId: string) => allows(chatId) && switchedOn(chatId);
  const delivery = createDelivery({
    ours: uses,
    consented: reminds,
    inReply: () => inReply.common(),
    composer,
    note,
    log: deliveries,
    answered(chatId) {
      const recent = sessions.context(chatId).recent || [];
      return recent.length > 0 && recent[recent.length - 1].role === 'assistant';
    },
    recent: (chatId) => (reader ? reader.recent(chatId, REROLL_READ) : Promise.resolve([])),
    details: platform.details,
    holdsBlock: (chatId, messageId, content) =>
      messages?.holds(storyRoom(chatId), messageId, content)?.plugins.includes('hyperthymesia') ??
      false,
    alert: platform.alert || warn,
    warn,
  });
  const unwatchSessions = sessions.onChange((chatId) => {
    const held = sessions.view(chatId);
    if (held) {
      semantic?.index(chatId, held.entries);
    }
    orderList(chatId);
    composer.refresh(chatId);
    timeline.changed(chatId);
  });
  const unwatchCommits = learner.onCommitted((chatId) => {
    sessions.changed();
    names
      .ask(chatId)
      .catch((error: unknown) =>
        warn(`Cannot read the name of chat ${chatId}: ${errorMessage(error)}`),
      );
  });
  const unwatchLearned =
    semantic &&
    learner.onCommitted((chatId) =>
      semantic.refresh(chatId, async () => (await view(chatId)).entries),
    );
  const unwatchSemantic = semantic?.onIndexed((chatId) =>
    chatId === null ? composer.reset(null) : composer.refresh(chatId),
  );
  const unwatchLearning = learning.onChange((chatId) => {
    composer.reset(chatId);
    if (chatId === null) {
      return learner.restart();
    }
    learner.close(chatId);
    learnAgain(chatId);
  });
  const unwatchInReply = inReply.onChange(() => composer.reset(null));
  const unwatchReplyRecalls = replyRecalls.onChange(() => composer.reset(null));
  const unwatchStanding = standing?.onChange((chatId) => composer.reorder(chatId));
  const unwatchRecallOrders = recallOrders.onChange(() => {
    standing?.close(null);
    composer.reset(null);
  });
  const unwatchReplyChecks = replyChecks.onChange(() => continuity?.close(null));
  const unwatchDecider = decider.onChange(() => {
    standing?.close(null);
    composer.reset(null);
    continuity?.close(null);
  });
  const unwatchPrompts = prompts.onChange((name) => {
    if (name === 'learn') {
      learner.restart();
    } else if (name === 'replies') {
      continuity?.close(null);
    } else {
      if (name === 'list') {
        standing?.close(null);
      }
      composer.reset(null);
    }
  });
  // A room that stopped using the plugin keeps its graph and loses what its composer held.
  const unwatchChoices = choices.onChange((chatId) => {
    timeline.changed(chatId);
    if (chatId === null || uses(chatId)) {
      return;
    }
    sessions.close(chatId);
    semantic?.close(chatId);
    standing?.close(chatId);
    composer.close(chatId);
    learner.close(chatId);
    continuity?.close(chatId);
  });

  const chosen = (): Chosen => ({
    credentials: platform.ai?.connections() || [],
    learn: learning.model(),
    decider: decider.credential(),
    decisionModel: decider.model(),
    semantic: semantic?.state(),
    sendsReplies: replyRecalls.common() || (continuity !== undefined && replyChecks.common()),
  });

  /**
   * Makes `move` from the room's head once the database can be used, again when something else moved
   * the head meanwhile.
   */
  async function fromHead(
    chatId: string,
    move: (from: RoomHead | null) => Promise<unknown>,
  ): Promise<void> {
    await ready;
    for (let attempt = 1; ; attempt++) {
      try {
        await move(await graph.room(chatId));
        return;
      } catch (error) {
        if (!isStaleHead(error) || attempt >= PIN_ATTEMPTS) {
          throw error;
        }
      }
    }
  }

  const pin = (chatId: string, collectionId: string, release: number | null) =>
    fromHead(chatId, async (from) => {
      if (((await graph.pins(chatId)).get(collectionId) ?? null) !== release) {
        await graph.pin(chatId, from, collectionId, release);
        sessions.changed();
      }
    });

  const amend = (chatId: string, changes: ReadonlyArray<Amendment>, cause: PlayerCause) =>
    fromHead(chatId, async (from) => {
      if (!from) {
        throw new Error(`Room ${chatId} has nothing to change`);
      }
      await facts.amend(chatId, from, changes, cause);
      sessions.changed();
    });

  /** Drops the learning under way in the room and starts its chain again as `move` says. */
  async function restart(
    chatId: string,
    move: (from: RoomHead | null) => Promise<RoomHead>,
  ): Promise<void> {
    await ready;
    learner.close(chatId);
    asker?.clear(chatId);
    await fromHead(chatId, move);
    sessions.changed();
  }

  const clear = (chatId: string) => restart(chatId, (from) => graph.reset(chatId, from));

  function learnAgain(chatId: string): void {
    if (learning.of(chatId)) {
      void learner.wake(chatId);
    }
  }

  function binaryOf(): FileBinary {
    if (!platform.files) {
      throw new Error('No files in this app');
    }
    return platform.files.binary;
  }

  return {
    ready,
    choices,
    consents,
    inReply,
    recallOrders,
    replyRecalls,
    replyChecks,
    continuity,
    graph,
    deliveries,
    delivery,
    messages,
    allows,
    sessions,
    enter(chatId) {
      sessions.open(chatId);
      semantic?.focus(chatId);
      orderList(chatId);
      learner.enter(chatId);
    },
    composer,
    learning,
    decider,
    prompts,
    destinations: () => destinationsOf(chosen()),
    features: (words, settings) => featuresOf(chosen(), words, settings),
    learner,
    semantic,
    asker,
    agentic: !!platform.agent,
    ai: platform.ai,
    view,
    cited,
    amend,
    async reset(chatId) {
      await clear(chatId);
      learnAgain(chatId);
    },
    clear,
    async resetTo(chatId, checkpoint, learn) {
      try {
        await restart(chatId, async (from) => {
          const steps = from ? await graph.chain(from.head) : [];
          const at = steps.findIndex((step) => step.id === checkpoint);
          if (at < 0) {
            throw staleHead(`Checkpoint ${checkpoint} is not in the history of room ${chatId}`);
          }
          // A fork without a learned batch would take up its original's checkpoint again. Before the
          // first batch a room holds only collections, which a reset keeps.
          return steps.slice(at).some((step) => step.learned)
            ? graph.rebase(chatId, from, checkpoint)
            : graph.reset(chatId, from);
        });
      } finally {
        // Also after a refusal, which dropped the learning under way.
        if (learn) {
          learnAgain(chatId);
        }
      }
    },
    async remove(chatId) {
      await ready;
      learner.close(chatId);
      asker?.clear(chatId);
      await graph.deleteRoom(chatId);
      await deliveries.clear(chatId);
      await names.forget(chatId);
      sessions.changed();
    },
    branched: (chatId, branch, messageId) =>
      deliveries.branched(
        chatId,
        branch,
        ['desc', 'asc']
          .map((sortOrder) => rerolledSince(platform.lists?.data(chatId, sortOrder), messageId))
          .find((id) => id !== undefined),
      ),
    async storedChats() {
      await ready;
      const kept = await names.all();
      const listed: Array<StoredChat> = [];
      for (const { chatId, at } of await graph.stored()) {
        const { entries } = await view(chatId);
        listed.push({
          chatId,
          at,
          name: kept.get(chatId) ?? '',
          memories: entries
            .filter((entry) => entry.source === LEARNED_SOURCE)
            .map((entry) => entry.title),
        });
      }
      return listed;
    },
    names,
    changelog,
    timeline,
    recalling: (chatId) => (reminds(chatId) ? composer.recalled(chatId) : null),
    choosing: (chatId, text) => (reminds(chatId) ? composer.choose(chatId, text) : null),
    pin,
    async edit(chatId, from, nodeId, rule) {
      await ready;
      const next = rule
        ? await graph.putRule(from, { ...rule, nodeId })
        : nodeId
          ? await graph.removeRule(from, nodeId)
          : from;
      if (chatId !== null && (await graph.pins(chatId)).get(from.id) === from.head) {
        await pin(chatId, from.id, next.head);
      }
      return next;
    },
    async deleteCollection(id) {
      await ready;
      await graph.deleteCollection(id);
      sessions.changed();
    },
    async hasWiki(chatId) {
      try {
        return (await platform.wiki?.has(chatId)) ?? false;
      } catch (error) {
        warn(`Cannot tell whether chat ${chatId}'s story has a wiki: ${errorMessage(error)}`);
        return false;
      }
    },
    async importWiki(chatId, story, rules) {
      await ready;
      const id = wikiCollectionId(story.id);
      const from =
        (await graph.collections()).find((each) => each.id === id) ??
        (await graph.createCollection(story.name, id));
      const held = new Set((await graph.rules(from.head)).map((rule) => rule.title));
      const added = rules.filter((rule) => !held.has(rule.title));
      const next = added.length ? await graph.addRules(from, added) : from;
      await pin(chatId, id, next.head);
    },
    wiki: platform.wiki,
    async exportMemories(password) {
      await ready;
      const file = await exportMemories(orm);
      return { text: await writeMemoryFile(binaryOf(), file, password), file };
    },
    readMemories: (text, password) => readMemoryFile(binaryOf(), text, password),
    async importMemories(file) {
      await ready;
      const rooms = await importMemories(orm, file);
      rooms.forEach((chatId) => asker?.clear(chatId));
      sessions.changed();
      learner.restart();
      return rooms;
    },
    userFiles: platform.files?.userFiles,
    stop() {
      asker?.close();
      unwatchSessions();
      unwatchCommits();
      unwatchLearned?.();
      unwatchSemantic?.();
      unwatchLearning();
      unwatchInReply();
      unwatchReplyRecalls();
      unwatchReplyChecks();
      unwatchStanding?.();
      unwatchRecallOrders();
      standing?.close(null);
      continuity?.close(null);
      unwatchDecider();
      unwatchPrompts();
      unwatchChoices();
      timeline.stop();
    },
  };
}
