// What the memory graph is drawn with, all of it Crack's own: the dagre library that lays out Crack's
// event map, and the Reanimated and gesture handler libraries that move it.
import type * as GestureHandler from 'react-native-gesture-handler';
import type * as Reanimated from 'react-native-reanimated';

interface Point {
  x: number;
  y: number;
}

/** A dagre graph, as far as the plugin uses one. `layout` puts the center of each node on it. */
export interface DagreGraph {
  setGraph(options: Record<string, string | number>): void;
  setNode(id: string, size: { width: number; height: number }): void;
  setEdge(from: string, to: string, label: object): void;
  graph(): { width?: number; height?: number };
  node(id: string): Point & { width: number; height: number };
}

export interface Dagre {
  graphlib: { Graph: new () => DagreGraph };
  layout(graph: DagreGraph, options: { disableOptimalOrderHeuristic: boolean }): void;
}

export interface GraphParts {
  dagre: Dagre;
  reanimated: typeof Reanimated;
  gestures: Pick<typeof GestureHandler, 'Gesture' | 'GestureDetector'>;
}

/** Whether a module that requires `ids` is dagre's: graphlib, layout, debug, util, and version, of which debug requires graphlib and util alone, layout both, and version nothing. */
function isDagre(ids: Array<number>): boolean {
  if (ids.length !== 5) {
    return false;
  }
  const [graphlib, layout, debug, util, version] = ids.map(
    (id) => palace.metro.dependencies.get(id) ?? [],
  );
  const needs = (dependencies: Array<number>) =>
    dependencies.includes(ids[0]) && dependencies.includes(ids[3]);
  return (
    graphlib.length > 0 &&
    util.length > 0 &&
    needs(layout) &&
    needs(debug) &&
    debug.length === 2 &&
    !version.length
  );
}

/**
 * The parts, or undefined when this version of Crack lacks one. Crack loads dagre only with its event
 * map, so this loads it, by its place among the modules: it does nothing but define its exports.
 */
export function findGraphParts(): GraphParts | undefined {
  const { loadByDependencies, lookupModule, withProps } = palace.modules;
  const isLibrary = withProps<Dagre>('graphlib', 'layout');
  const [dagre] = lookupModule(isLibrary);
  const [reanimated] = lookupModule(
    withProps<typeof Reanimated>(
      'useSharedValue',
      'withDecay',
      'withRepeat',
      'withTiming',
      'cancelAnimation',
    ),
  );
  const [gestures] = lookupModule(withProps<GraphParts['gestures']>('Gesture', 'GestureDetector'));
  const library = dagre ?? loadByDependencies(isDagre, isLibrary)[0];
  return library && reanimated && gestures && { dagre: library, reanimated, gestures };
}
