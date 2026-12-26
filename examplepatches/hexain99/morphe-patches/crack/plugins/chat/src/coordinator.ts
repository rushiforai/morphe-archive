// Who contributes to a message, and the plan their snapshots make for it. A plugin registers one
// contributor. For a draft the coordinator asks each one the room has switched on for its snapshot,
// in the room's priority, and composes what they offer. When a message goes out it also runs the
// work the snapshots left for then, all at once and within one time limit, and composes again from
// what is still valid, asking each contributor that worked once more where its block goes, since the
// work may have waited for the settings that say. A plan may then wait behind the chat's earlier messages, so the socket has it
// confirmed as it leaves: a block whose plugin was switched off, left, or lost its input since is
// taken out then. Between two drafts the coordinator holds no snapshot: each is read from a plugin's
// own state.
import type { Chat, Chip, Contributor, Draft, Fit, Room, Snapshot } from './api.ts';
import { compose, reserved } from './compose.ts';
import type { Composition, Source } from './compose.ts';
import { errorMessage } from '../../lib/util.ts';

/** How long a message going out waits for a contributor's work, unless its snapshot names another time. */
export const PREPARE_MS = 2000;
/** How long Send waits at most for what contributors still work out for the draft. */
const SETTLE_MS = 3000;

/** Why a message cannot go out with what the player picked. */
export type Problem = Readonly<
  { pluginId: string } & (
    | { kind: 'picks'; problem: string; picks: ReadonlyArray<Chip> }
    /** The text and the picks are `over` UTF-16 units too long together. */
    | { kind: 'over'; over: number }
    /** The plugin could not say what the player picked. */
    | { kind: 'failed' }
    /** The plugin's picks stopped being valid while the message waited. */
    | { kind: 'changed' }
  )
>;

export interface PlannedChip {
  pluginId: string;
  chip: Chip;
  /** Whether the chip's text is in the message as planned. */
  included: boolean;
}

export interface Plan {
  /** The message as it would go out, or null while a problem holds it. */
  composition: Extract<Composition, { held: false }> | null;
  problems: ReadonlyArray<Problem>;
  chips: ReadonlyArray<PlannedChip>;
  /** When the block of each plugin that offered one leaves its message. */
  cleanup: ReadonlyMap<string, Snapshot['cleanup']>;
}

export interface CoordinatorDeps {
  /**
   * Those of `plugins` switched on for the room, from the one that gets space first. `defaultOn`
   * answers for a plugin whose switch the room's player never set.
   */
  priority(
    room: Room,
    plugins: ReadonlyArray<string>,
    defaultOn: (pluginId: string) => boolean,
  ): ReadonlyArray<string>;
  /** A promise while the rooms' switches cannot be read yet, which a message going out waits for. Null once they can. */
  loading?(): Promise<unknown> | null;
  warn(message: string): void;
  prepareMs?: number;
}

export interface Coordinator extends Omit<Chat, 'holds' | 'typed' | 'shown' | 'onEvent' | 'hold'> {
  /** The plan for a draft from what the contributors hold now. Starts no work. */
  plan(draft: Draft): Plan;
  /**
   * A message is going out. Returns its plan at once when no contributor has work left for it, and
   * otherwise once that work is done or its time is up. Never rejects.
   */
  send(draft: Draft): Plan | Promise<Plan>;
  /**
   * The plan `send` gave, as it may leave now: the same plan while every contributor in it is still
   * switched on and its snapshot holds, and otherwise one without those that are not. Starts no work.
   */
  confirm(plan: Plan): Plan;
  /**
   * The plan for a reroll's draft, as `send` makes one, for a stored message that already reads
   * `base`: the blocks are put around it and get the space it leaves. Only `asked` are asked, and
   * no `onSend` listener is told.
   */
  reroll(draft: Draft, base: string, asked: ReadonlyArray<string>): Promise<Plan>;
  /** The plugins switched on in the room that add to the message a reroll or an autoPlay answers. */
  rerolling(room: Room, by: 'reroll' | 'autoPlay'): ReadonlyArray<string>;
  /** Tells a plugin what became of its block in a stored message. */
  tell(pluginId: string, event: Parameters<NonNullable<Contributor['edited']>>[0]): void;
  /**
   * What the room's switched-on contributors still work out for the draft its input holds.
   * Resolves when they are done or `SETTLE_MS` have passed. Null when nothing is being worked out.
   */
  settling(room: Room): Promise<void> | null;
  /** What the plugins that support the room do for it in the background now, each named in a few words. */
  busy(room: Room): ReadonlyArray<string>;
  /** The contributors registered now that support the room, by plugin ID. */
  contributors(room: Room): ReadonlyArray<{ pluginId: string; contributor: Contributor }>;
  /** Whether a plugin is on in the room when its player never set the plugin's switch there. */
  defaultOn(room: Room): (pluginId: string) => boolean;
  /** Aborts the work that runs for messages going out. */
  stop(): void;
  /** The room's switches or priority changed, or every room's for null. */
  invalidate(room: Room | null): void;
  /** Calls back with the room whose plans changed, or null for every room. Returns the undo. */
  onChange(listener: (room: Room | null) => void): () => void;
}

type Controller = InstanceType<typeof AbortController>;

interface Registration {
  id: string;
  contributor: Contributor;
  /** False once the plugin took its contributor back. A plugin that registers again is another registration. */
  live: boolean;
  /** The work running for this registration. */
  working: Set<Controller>;
}

/** What one contributor offers for one draft. */
interface Offer {
  registration: Registration;
  snapshot: Snapshot;
  /** Where the contributor put its block when it was last asked. */
  position: Source['position'];
  /** The snapshot's fit, until the work for the message gives another. */
  fit: Fit | undefined;
}

export function createCoordinator(deps: CoordinatorDeps): Coordinator {
  const registrations = new Map<string, Registration>();
  const listeners = new Set<(room: Room | null) => void>();
  const sendListeners = new Set<(draft: Draft) => void>();
  const defaultOn = (room: Room) => (pluginId: string) => {
    try {
      return registrations.get(pluginId)?.contributor.defaultOn?.(room) === true;
    } catch (error) {
      deps.warn(`${pluginId} could not say whether it starts switched on: ${errorMessage(error)}`);
      return false;
    }
  };
  const notify = (room: Room | null) => listeners.forEach((listener) => listener(room));
  /** What each plan of a message going out was made from. */
  const sending = new WeakMap<
    Plan,
    { draft: Draft; base: string; offers: ReadonlyArray<Offer>; problems: ReadonlyArray<Problem> }
  >();
  /** The registrations whose plugins support the room. One that cannot say counts as not. */
  const supporting = (room: Room) =>
    [...registrations.values()].filter(({ id, contributor }) => {
      try {
        return !contributor.supports || contributor.supports(room);
      } catch (error) {
        deps.warn(`${id} could not say whether it supports the chat: ${errorMessage(error)}`);
        return false;
      }
    });

  function gather(
    draft: Draft,
    asked?: ReadonlyArray<string>,
  ): { offers: Array<Offer>; problems: Array<Problem> } {
    const offers: Array<Offer> = [];
    const problems: Array<Problem> = [];
    const switchedOn = deps.priority(
      draft.room,
      supporting(draft.room).map(({ id }) => id),
      defaultOn(draft.room),
    );
    for (const pluginId of new Set(switchedOn)) {
      const registration = registrations.get(pluginId);
      if (!registration || asked?.includes(pluginId) === false) {
        continue;
      }
      try {
        const snapshot = registration.contributor.snapshot(draft);
        if (!snapshot) {
          continue;
        }
        if ('problem' in snapshot) {
          problems.push({
            pluginId,
            kind: 'picks',
            problem: snapshot.problem,
            picks: snapshot.picks,
          });
          continue;
        }
        const position = registration.contributor.position(draft.room);
        offers.push({ registration, snapshot, position, fit: snapshot.fit });
      } catch (error) {
        deps.warn(`${pluginId} could not say what it adds: ${errorMessage(error)}`);
        problems.push({ pluginId, kind: 'failed' });
      }
    }
    return { offers, problems };
  }

  function settle(
    base: string,
    offers: ReadonlyArray<Offer>,
    reported: ReadonlyArray<Problem>,
  ): Plan {
    const composition = compose(
      base,
      offers.map(({ registration, snapshot, position, fit }) => ({
        id: registration.id,
        position,
        minimum: snapshot.minimum,
        fit,
      })),
    );
    const problems = composition.held
      ? [
          ...reported,
          ...composition.required.map((pluginId): Problem => ({
            pluginId,
            kind: 'over',
            over: composition.over,
          })),
        ]
      : reported;
    const sent = !composition.held && !problems.length ? composition : null;
    const included = new Map(
      sent?.blocks.map((placed) => [placed.id, new Set(placed.block.chips.map((chip) => chip.id))]),
    );
    const chips = [
      ...problems.flatMap((problem) =>
        problem.kind === 'picks'
          ? problem.picks.map((chip) => ({ pluginId: problem.pluginId, chip, included: false }))
          : [],
      ),
      ...offers.flatMap(({ registration: { id }, snapshot }) =>
        snapshot.chips.map((chip) => ({
          pluginId: id,
          chip,
          included: included.get(id)?.has(chip.id) ?? false,
        })),
      ),
    ];
    const cleanup = new Map(
      offers.map(({ registration, snapshot }) => [registration.id, snapshot.cleanup]),
    );
    return { composition: sent, problems, chips, cleanup };
  }

  /**
   * Runs the offers' work at once. Resolves when each piece of it is done or aborted, which its own
   * time running out does too.
   */
  function prepare(offers: ReadonlyArray<Offer>, room: Room): Promise<void> {
    const working = offers.flatMap((offer) => {
      const { prepare, wait } = offer.snapshot;
      if (!prepare) {
        return [];
      }
      const { registration } = offer;
      const controller = new AbortController();
      registration.working.add(controller);
      let prepared: Promise<Fit>;
      try {
        prepared = prepare(controller.signal);
      } catch (error) {
        prepared = Promise.reject(error);
      }
      return [
        new Promise<void>((resolve) => {
          const timer = setTimeout(() => controller.abort(), wait ?? deps.prepareMs ?? PREPARE_MS);
          const done = () => {
            clearTimeout(timer);
            registration.working.delete(controller);
            resolve();
          };
          controller.signal.addEventListener('abort', done);
          void prepared
            .then(
              (fit) => {
                if (controller.signal.aborted) {
                  return;
                }
                offer.fit = fit;
                try {
                  offer.position = registration.contributor.position(room);
                } catch (error) {
                  deps.warn(
                    `${registration.id} could not say where its block goes: ${errorMessage(error)}`,
                  );
                }
              },
              (error: unknown) => {
                if (!controller.signal.aborted) {
                  deps.warn(
                    `${registration.id} could not prepare its block: ${errorMessage(error)}`,
                  );
                }
              },
            )
            .then(done);
        }),
      ];
    });
    return Promise.all(working).then(() => {});
  }

  const switchedOn = (pluginId: string, room: Room) =>
    supporting(room).some(({ id }) => id === pluginId) &&
    deps.priority(room, [pluginId], defaultOn(room)).includes(pluginId);

  function valid({ registration, snapshot }: Offer, room: Room): boolean {
    if (!registration.live || !switchedOn(registration.id, room)) {
      return false;
    }
    try {
      return snapshot.current();
    } catch (error) {
      deps.warn(`${registration.id} could not say whether its block holds: ${errorMessage(error)}`);
      return false;
    }
  }

  /** The plan of a message going out, from those of `offers` that are valid now. */
  function leaving(
    draft: Draft,
    base: string,
    offers: ReadonlyArray<Offer>,
    reported: ReadonlyArray<Problem>,
  ): Plan {
    const kept = offers.filter((offer) => valid(offer, draft.room));
    const lost = offers
      .filter((offer) => !kept.includes(offer) && reserved(offer.snapshot.minimum))
      .map(({ registration }): Problem => ({ pluginId: registration.id, kind: 'changed' }));
    const problems = [...reported, ...lost];
    const plan = settle(base, kept, problems);
    sending.set(plan, { draft, base, offers: kept, problems });
    return plan;
  }

  /** The plan of a message going out, once the work its contributors left for then is done. */
  function planned(
    draft: Draft,
    base: string,
    asked?: ReadonlyArray<string>,
  ): Plan | Promise<Plan> {
    const { offers, problems } = gather(draft, asked);
    const local = leaving(draft, base, offers, problems);
    if (local.problems.length || !offers.some(({ snapshot }) => snapshot.prepare)) {
      return local;
    }
    return prepare(offers, draft.room).then(() => leaving(draft, base, offers, problems));
  }

  return {
    contribute(pluginId, contributor) {
      if (registrations.has(pluginId)) {
        throw new Error(`${pluginId} already contributes to chat`);
      }
      const registration: Registration = {
        id: pluginId,
        contributor,
        live: true,
        working: new Set(),
      };
      const unsubscribe = contributor.onChange(notify);
      registrations.set(pluginId, registration);
      notify(null);
      return () => {
        if (!registration.live) {
          return;
        }
        registration.live = false;
        registrations.delete(pluginId);
        unsubscribe();
        registration.working.forEach((controller) => controller.abort());
        notify(null);
      };
    },
    plan(draft) {
      const { offers, problems } = gather(draft);
      return settle(draft.original, offers, problems);
    },
    send(draft) {
      sendListeners.forEach((listener) => {
        try {
          listener(draft);
        } catch (error) {
          deps.warn(`A plugin could not take note of a message going out: ${errorMessage(error)}`);
        }
      });
      const plan = () => planned(draft, draft.original);
      const loading = deps.loading?.();
      return loading ? loading.then(plan, plan) : plan();
    },
    reroll(draft, base, asked) {
      const plan = () => planned(draft, base, asked);
      return Promise.resolve(deps.loading?.()).then(plan, plan);
    },
    rerolling: (room, by) =>
      supporting(room).flatMap(({ id, contributor }) => {
        try {
          return switchedOn(id, room) && contributor.rerolls?.(room, by) ? [id] : [];
        } catch (error) {
          deps.warn(`${id} could not say whether it adds to a reroll: ${errorMessage(error)}`);
          return [];
        }
      }),
    tell(pluginId, event) {
      try {
        registrations.get(pluginId)?.contributor.edited?.(event);
      } catch (error) {
        deps.warn(`${pluginId} could not take note of its block: ${errorMessage(error)}`);
      }
    },
    onSend(listener) {
      sendListeners.add(listener);
      return () => void sendListeners.delete(listener);
    },
    settling(room) {
      const pending = supporting(room).flatMap(({ id, contributor }) => {
        try {
          const settled = switchedOn(id, room) ? contributor.settle?.(room) : null;
          return settled
            ? [
                settled.catch((error: unknown) =>
                  deps.warn(`${id} could not work out its draft: ${errorMessage(error)}`),
                ),
              ]
            : [];
        } catch (error) {
          deps.warn(`${id} could not say what it still works out: ${errorMessage(error)}`);
          return [];
        }
      });
      if (!pending.length) {
        return null;
      }
      return new Promise((resolve) => {
        const timer = setTimeout(resolve, SETTLE_MS);
        void Promise.all(pending).then(() => {
          clearTimeout(timer);
          resolve();
        });
      });
    },
    busy: (room) =>
      supporting(room).flatMap(({ id, contributor }) => {
        try {
          return contributor.busy?.(room) ?? [];
        } catch (error) {
          deps.warn(`${id} could not say what it is doing: ${errorMessage(error)}`);
          return [];
        }
      }),
    confirm(plan) {
      const made = sending.get(plan);
      if (!made || made.offers.every((offer) => valid(offer, made.draft.room))) {
        return plan;
      }
      return leaving(made.draft, made.base, made.offers, made.problems);
    },
    stop() {
      for (const { working } of registrations.values()) {
        [...working].forEach((controller) => controller.abort());
      }
    },
    defaultOn,
    enabled: switchedOn,
    contributors: (room) =>
      supporting(room)
        .map(({ id, contributor }) => ({ pluginId: id, contributor }))
        .sort((a, b) => (a.pluginId < b.pluginId ? -1 : a.pluginId > b.pluginId ? 1 : 0)),
    invalidate: notify,
    onChange(listener) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
  };
}
