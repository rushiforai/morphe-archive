// The memory graph: a card for every person and thing of a chat, and where each one is. Joining all that
// share a memory would be a tangle, so a line joins each only to the one it shares the most memories
// with, which makes trees whose lines never cross.
import type { Dagre, DagreGraph } from '../platform/graph.ts';
import type { Entry, RoomView } from '../store/view.ts';

const CARD = { width: 136, height: 52 };
/** An open card. Its list shows half a row more than fits, so that it looks as if it scrolls. */
export const PANEL = { width: 256, header: 48, row: 48, list: 264, footer: 48 };
/** `across` is between a card and those that hang from it, `down` between cards on top of each other. */
const GAP = { across: 36, down: 12 };
const MARGIN = 16;
export const LINE = 1.5;

/** A memory of a person or thing. */
export interface Memory {
  entry: Entry;
  /** The names of the roles by which it links to them. */
  roles: ReadonlyArray<string>;
}

/** A person or a thing. */
export interface Entity {
  entry: Entry;
  /** Newest first. */
  memories: ReadonlyArray<Memory>;
}

export interface MemoryGraph {
  /** All of the room, those with the most memories first. */
  entities: ReadonlyArray<Entity>;
  /** The lines, each away from the root of its tree, and how many memories the two share. */
  joins: ReadonlyArray<{ from: Entity; to: Entity; shared: number }>;
  /** For each, how many memories it shares with every other that shares any. */
  near: ReadonlyMap<Entity, ReadonlyMap<Entity, number>>;
}

/** The person or thing whose card lists `entry`: itself, or the first it links to. */
export function entityOf(view: RoomView, entry: Entry): Entry | undefined {
  return entry.kind === 'entity'
    ? entry
    : view.links.find(({ from, to }) => from === entry && to.kind === 'entity')?.to;
}

export function graphOf(view: RoomView): MemoryGraph {
  const rolesOf = new Map<Entry, Map<Entry, Array<string>>>();
  for (const { from, to, name } of view.links) {
    if (to.kind === 'entity') {
      const targets = rolesOf.get(from) || new Map<Entry, Array<string>>();
      targets.set(to, (targets.get(to) || []).concat(name));
      rolesOf.set(from, targets);
    }
  }
  const memories = new Map<Entry, Array<Memory>>(
    view.entries.filter(({ kind }) => kind === 'entity').map((entry) => [entry, []]),
  );
  for (const entry of [...view.entries].reverse()) {
    rolesOf.get(entry)?.forEach((roles, target) => memories.get(target)?.push({ entry, roles }));
  }
  const byEntry = new Map([...memories].map(([entry, its]) => [entry, { entry, memories: its }]));
  // The sort is stable, so of two alike the one written first stays first.
  const entities = [...byEntry.values()].sort(
    (one, other) => other.memories.length - one.memories.length,
  );
  const near = new Map(entities.map((entity) => [entity, new Map<Entity, number>()]));
  for (const targets of rolesOf.values()) {
    const together = [...targets.keys()].flatMap((entry) => byEntry.get(entry) || []);
    for (const one of together) {
      for (const other of together.filter((each) => each !== one)) {
        const shared = near.get(one);
        shared?.set(other, (shared.get(other) || 0) + 1);
      }
    }
  }
  return { entities, joins: joinsOf(entities, near), near };
}

/** Trees grown from those with the most memories, each time by the strongest pair of one in the tree and one outside. */
function joinsOf(entities: MemoryGraph['entities'], near: MemoryGraph['near']) {
  const joins: Array<{ from: Entity; to: Entity; shared: number }> = [];
  const joined = new Set<Entity>();
  const outside = new Map<Entity, { from: Entity; shared: number }>();
  const add = (entity: Entity) => {
    joined.add(entity);
    outside.delete(entity);
    near.get(entity)?.forEach((shared, other) => {
      if (!joined.has(other) && shared > (outside.get(other)?.shared || 0)) {
        outside.set(other, { from: entity, shared });
      }
    });
  };
  for (const root of entities) {
    if (joined.has(root)) {
      continue;
    }
    add(root);
    while (outside.size) {
      const [to, join] = [...outside].reduce((most, each) =>
        each[1].shared > most[1].shared ? each : most,
      );
      joins.push({ to, ...join });
      add(to);
    }
  }
  return joins;
}

interface Box {
  /** The left top corner. */
  x: number;
  y: number;
  width: number;
  height: number;
}

export interface Place extends Box {
  entity: Entity;
  /** Whether it lists its memories. */
  open: boolean;
  /** Whether another is open that it shares no memory with. */
  apart: boolean;
}

export interface GraphLayout {
  width: number;
  height: number;
  /** In the order of the graph's entities. */
  places: ReadonlyArray<Place>;
  /** Each straight, across or down. */
  lines: ReadonlyArray<Box>;
}

/** The height of an open card's list on screen. */
export const listHeight = (memories: number) => Math.min(memories * PANEL.row, PANEL.list);

/**
 * The graph laid out by dagre from left to right, with room for the open card. What hangs from a card is
 * beside it, the strongest in the middle: dagre keeps the order of the edges, because it is told not to
 * look for a better one. Cards that were in the layout `before` keep their order, with new ones below.
 */
export function layOut(
  dagre: Dagre,
  graph: MemoryGraph,
  open?: string,
  before?: GraphLayout | null,
): GraphLayout {
  const heights = new Map(before?.places.map(({ entity, y }) => [entity.entry.nodeId, y]));
  const heightOf = ({ entry }: Entity) => heights.get(entry.nodeId) ?? before?.height ?? 0;
  const inOrder = (entities: ReadonlyArray<Entity>) =>
    [...entities].sort((one, other) => heightOf(one) - heightOf(other));
  const drawn: DagreGraph = new dagre.graphlib.Graph();
  drawn.setGraph({
    rankdir: 'LR',
    ranksep: GAP.across,
    nodesep: GAP.down,
    marginx: MARGIN,
    marginy: MARGIN,
  });
  for (const { entry, memories } of inOrder(graph.entities)) {
    drawn.setNode(
      entry.nodeId,
      entry.nodeId === open
        ? {
            width: PANEL.width,
            height: PANEL.header + listHeight(memories.length) + PANEL.footer,
          }
        : { ...CARD },
    );
  }
  const hanging = new Map<Entity, Array<Entity>>();
  for (const { from, to } of [...graph.joins].sort((one, other) => other.shared - one.shared)) {
    hanging.set(from, (hanging.get(from) || []).concat(to));
  }
  hanging.forEach((others, from) => {
    const above = others.filter((_, index) => index % 2).reverse();
    const below = others.filter((_, index) => !(index % 2));
    for (const { entry } of inOrder([...above, ...below])) {
      drawn.setEdge(from.entry.nodeId, entry.nodeId, {});
    }
  });
  dagre.layout(drawn, { disableOptimalOrderHeuristic: true });
  // dagre centers the cards of a column. They start at its left side instead, also beside an open one.
  const columns = new Map<number, number>();
  for (const { entry } of graph.entities) {
    const { width, x } = drawn.node(entry.nodeId);
    columns.set(x, Math.min(columns.get(x) ?? x, x - width / 2));
  }
  const opened = graph.entities.find(({ entry }) => entry.nodeId === open);
  const places = new Map(
    graph.entities.map((entity): [Entity, Place] => {
      const { height, width, x, y } = drawn.node(entity.entry.nodeId);
      return [
        entity,
        {
          entity,
          open: entity === opened,
          apart: !!opened && entity !== opened && !graph.near.get(opened)?.has(entity),
          x: columns.get(x) ?? x,
          y: y - height / 2,
          width,
          height,
        },
      ];
    }),
  );
  const lines: Array<Box> = [];
  const middle = ({ height, y }: Box) => y + height / 2;
  hanging.forEach((others, from) => {
    const start = places.get(from);
    const ends = others.flatMap((other) => places.get(other) || []);
    if (!start) {
      return;
    }
    const trunk = ends[0].x - GAP.across / 2;
    const across = (left: number, right: number, y: number) =>
      lines.push({ x: left, y: y - LINE / 2, width: right - left, height: LINE });
    across(start.x + start.width, trunk, middle(start));
    ends.forEach((end) => across(trunk, end.x, middle(end)));
    const ys = [start, ...ends].map(middle);
    const top = Math.min(...ys) - LINE / 2;
    lines.push({
      x: trunk - LINE / 2,
      y: top,
      width: LINE,
      height: Math.max(...ys) + LINE / 2 - top,
    });
  });
  const { width = 0, height = 0 } = drawn.graph();
  return { width, height, places: [...places.values()], lines };
}
