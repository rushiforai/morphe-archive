// Where the plugin's features send what they send: the AI connections that get completed turns,
// drafts, memories, replies, and questions, worked out from the stored choices the way the features work them
// out, for the player to read in one place. A feature sends only from the chats that use the plugin,
// and everything else stays on the device.
import { aiHelpers } from '../../../ai/src/api.ts';
import type { AiChoice, AiConnection, AiFeature, AiFeatureRef } from '../../../ai/src/api.ts';
import { packConnection, packFeatureRef, PLUGIN, usable } from '../embed/cloud.ts';
import type { SemanticState } from '../embed/semantic.ts';
import type { LearnModel } from './learning.ts';

/**
 * What sends: learning from completed turns, the player's questions about the memories, which memories a scene needs, the check of finished
 * replies, any of these checks for the memories they all send, or a cloud encoder pack.
 */
export type Feature = 'learn' | 'ask' | 'order' | 'rewrite' | 'replies' | 'checks' | 'semantic';

export interface Destination {
  feature: Feature;
  credential: AiConnection;
  /** The model asked, or '' for the connection's default. */
  model: string;
  /** For a cloud pack: its title. */
  pack?: { title: string };
}

export interface Destinations {
  /** Completed turns: the player's messages and the replies to them, to the learning model, which also answers questions with them, to the decision model that tells which memories a scene needs, and to a cloud encoder that ranks what the room knows against them. */
  turns: Array<Destination>;
  /** What is being typed, before it is sent. */
  drafts: Array<Destination>;
  /** What rooms remember. */
  memories: Array<Destination>;
  /** Finished replies or their sentences: with the message they answer to a check, or to a cloud encoder for recall or the check. */
  replies: Array<Destination>;
  /** What the player asks about the memories: to the learning model that answers, and to a cloud encoder that searches with it. */
  questions: Array<Destination>;
}

/** The connection with the ID, when its provider has decision models and it has a key. */
export function decidable(
  credentials: ReadonlyArray<AiConnection>,
  id: string | undefined,
): AiConnection | undefined {
  return id ? credentials.find((each) => each.id === id && !each.availability.decide) : undefined;
}

/** The stored choices the destinations are worked out from. */
export interface Chosen {
  credentials: ReadonlyArray<AiConnection>;
  learn: Pick<LearnModel, 'credential' | 'model'> | undefined;
  decider: string;
  decisionModel: string;
  semantic: SemanticState | undefined;
  /** Whether finished replies are checked against the memories. */
  checking: boolean;
  /** Whether drafts are turned into search queries. */
  rewriting?: boolean;
  /** Who writes the queries, when it is not the learning model. */
  rewriter?: Chosen['learn'];
}

/** The connection that can write search queries as chosen, or undefined when it is gone, cannot write, or has no model to ask. */
export function rewriteConnection(
  credentials: ReadonlyArray<AiConnection>,
  writer: Chosen['learn'],
): AiConnection | undefined {
  return (
    writer &&
    credentials.find(
      (each) =>
        each.id === writer.credential &&
        !each.availability.generate &&
        (writer.model || each.defaultModel),
    )
  );
}

export function destinationsOf(chosen: Chosen): Destinations {
  const { credentials, learn } = chosen;
  const learner = learn && credentials.find((each) => each.id === learn.credential);
  const asked = (feature: Feature): Array<Destination> =>
    learn && learner ? [{ feature, credential: learner, model: learn.model }] : [];
  const learning = asked('learn');
  const asking = asked('ask');
  const decider = decidable(credentials, chosen.decider || learn?.credential);
  const writer = chosen.rewriter ?? learn;
  const writing =
    chosen.rewriting && chosen.semantic?.chosen
      ? rewriteConnection(credentials, writer)
      : undefined;
  const rewrite: Array<Destination> =
    writer && writing ? [{ feature: 'rewrite', credential: writing, model: writer.model }] : [];
  const provider = decider && aiHelpers().decisionProviderOf(decider.provider);
  const offered =
    provider &&
    aiHelpers()
      .decisionModels(provider)
      .some(([, options]) => options.some(([, id]) => id === chosen.decisionModel));
  const check = (feature: Feature): Array<Destination> =>
    decider && provider
      ? [
          {
            feature,
            credential: decider,
            model: offered ? chosen.decisionModel : aiHelpers().defaultDecisionModel(provider),
          },
        ]
      : [];
  const cloud = (chosen.semantic?.packs || []).flatMap(
    ({ pack, installed, credential: id }): Array<Destination> => {
      // What the encoder asks: the pack's chosen connection, and only while it can be asked.
      const credential = pack.cloud && packConnection(credentials, pack.cloud, id);
      const used = chosen.semantic?.chosen === pack.id;
      return pack.cloud && installed && credential && usable(credential) && used
        ? [
            {
              feature: 'semantic',
              credential,
              model: pack.cloud.model,
              pack: { title: pack.title },
            },
          ]
        : [];
    },
  );
  return {
    // A room that learns ranks its memories against the turns with the encoder it finds by.
    turns: [
      ...learning,
      ...asking,
      ...check('order'),
      ...rewrite,
      ...(learning.length ? cloud : []),
    ],
    drafts: [...(rewrite.length ? rewrite : check('order')), ...cloud],
    memories: [...learning, ...asking, ...check('checks'), ...cloud],
    replies: [...(chosen.checking ? check('replies') : []), ...rewrite, ...cloud],
    questions: [...asking, ...(asking.length ? cloud : [])],
  };
}

/** The feature a call is made for, as the ai plugin's usage counts it: one of those `featuresOf` registers. */
export const featureRef = (
  feature: 'learn' | 'ask' | 'order' | 'rewrite' | 'replies',
): AiFeatureRef => ({
  plugin: PLUGIN.id,
  feature,
});

export const KINDS = ['turns', 'drafts', 'memories', 'replies', 'questions'] as const;

/** The names the player knows the features and what they send by, and the option a check reads while it asks the learning connection. */
export interface FeatureWords {
  features: Record<Feature, string>;
  data: Record<(typeof KINDS)[number], string>;
  sameAsLearning: string;
}

/**
 * The features as the ai plugin lists them under the connections they use: whom each chooses now,
 * and what it sends there, which is what `destinationsOf` says it sends. A feature whose connection
 * is gone or not chosen sends nothing, and the check of replies is listed as off while it is. Every one of them sends only from the chats that turned it on,
 * but for the player's questions, which any chat sends when they ask.
 */
export function featuresOf(
  chosen: Chosen,
  words: FeatureWords,
  settings: AiFeature['settings'],
): Array<AiFeature> {
  const sent = destinationsOf({ ...chosen, checking: true });
  const writer = chosen.rewriter ?? chosen.learn;
  const sends = (to: (destination: Destination) => boolean) =>
    KINDS.filter((kind) => sent[kind].some(to)).map((kind) => words.data[kind]);
  const modelOf = (feature: Feature) =>
    KINDS.flatMap((kind) => sent[kind]).find((each) => each.feature === feature)?.model;
  const explicit = (id: string | undefined): AiChoice =>
    id ? { kind: 'explicit', id } : { kind: 'unselected' };
  const check = (feature: 'order' | 'replies'): AiFeature => ({
    id: feature,
    label: words.features[feature],
    operation: 'decide',
    choice: explicit(chosen.decider || chosen.learn?.credential),
    ...(!chosen.decider && chosen.learn ? { inherited: words.sameAsLearning } : null),
    model: modelOf(feature) ?? chosen.decisionModel,
    sends: sends((each) => each.feature === feature || each.feature === 'checks'),
    ...(feature === 'replies' ? { enabled: chosen.checking } : null),
    chats: {},
    settings,
  });
  const packs = (chosen.semantic?.packs || []).flatMap(
    ({ pack, installed, credential }): Array<AiFeature> => {
      const { cloud } = pack;
      if (!cloud || !installed) {
        return [];
      }
      return [
        {
          id: packFeatureRef(cloud).feature,
          label: `${words.features.semantic} · ${pack.title}`,
          operation: 'embed',
          choice: explicit(credential),
          model: cloud.model,
          sends: sends((each) => each.feature === 'semantic' && each.pack?.title === pack.title),
          settings,
        },
      ];
    },
  );
  return [
    {
      id: 'learn',
      label: words.features.learn,
      operation: 'generate',
      choice: explicit(chosen.learn?.credential),
      model: chosen.learn?.model,
      sends: sends((each) => each.feature === 'learn'),
      chats: {},
      settings,
    },
    check('order'),
    ...(writer && chosen.rewriting && chosen.semantic?.chosen
      ? [
          {
            id: 'rewrite',
            label: words.features.rewrite,
            operation: 'generate',
            choice: explicit(writer.credential),
            ...(chosen.rewriter ? null : { inherited: words.sameAsLearning }),
            model: writer.model,
            sends: sends((each) => each.feature === 'rewrite'),
            chats: {},
            settings,
          } satisfies AiFeature,
        ]
      : []),
    check('replies'),
    ...packs,
    {
      id: 'ask',
      label: words.features.ask,
      operation: 'generate',
      choice: explicit(chosen.learn?.credential),
      ...(chosen.learn ? { inherited: words.sameAsLearning } : null),
      model: chosen.learn?.model,
      sends: sends((each) => each.feature === 'ask'),
      settings,
    },
  ];
}
