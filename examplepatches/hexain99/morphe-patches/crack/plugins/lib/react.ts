// React and React Native, typed as far as plugins use them, and the JSX factory. Both are Crack's
// own copies, which exist only from a plugin's init stage on, so everything here reads them when it
// is called, never when a file loads. React Native loads each export on first use: read `native()`
// where it is used, and take from it only what that code uses. Add to the interfaces below what a
// plugin starts to use.
import { isRecord } from './util.ts';

/** A rendered element. Only React reads it. */
export interface Element {
  readonly $$typeof: unknown;
}

/** An element with its component and props, for code that rearranges what Crack rendered. */
export interface ElementOf<Props> extends Element {
  readonly type: unknown;
  readonly key: string | null;
  readonly props: Props;
}

/** What a component may render. */
export type Node = Element | string | number | boolean | null | undefined | readonly Node[];

/**
 * A component, ours or Crack's. Some of Crack's are React.memo objects; only React calls a
 * component, so typing those as functions too is enough.
 */
export type Component<Props> = (props: Props) => Node;

/** A React Native style object. A list is the value of `transform`. */
export type Style = Record<string, string | number | undefined | readonly Record<string, string>[]>;

export interface Context<T> {
  /** Never set: carries the type of the context's value. */
  readonly value?: T;
}

type SetState<T> = (next: T | ((previous: T) => T)) => void;

/** What useRef returns: a box that keeps its value between renders. */
export interface Ref<T> {
  current: T;
}

/** A mounted ScrollView, as its `ref` gets it. */
export interface ScrollViewHandle {
  scrollToEnd(options?: { animated?: boolean }): void;
}

/** React's API, as much of it as plugins call. */
interface React {
  createElement(type: unknown, props: unknown, ...children: Node[]): Element;
  cloneElement(element: Element, props: unknown, ...children: Node[]): Element;
  Fragment: unknown;
  useState<T>(initial: T | (() => T)): [T, SetState<T>];
  useEffect(effect: () => void | (() => void), dependencies?: unknown[]): void;
  useRef<T>(initial: T): Ref<T>;
  useContext<T>(context: Context<T>): T;
  useSyncExternalStore<T>(subscribe: (onChange: () => void) => () => void, getSnapshot: () => T): T;
  createContext<T>(value: T): Context<T>;
}

interface FlatListProps<Item> {
  data: readonly Item[];
  renderItem(info: { item: Item; index: number }): Node;
  keyExtractor(item: Item, index: number): string;
  /** Lays the items out in rows of this many. */
  numColumns?: number;
  /** How many items the first render mounts. Default 10. */
  initialNumToRender?: number;
  /** How many screens' heights of items stay mounted, the visible one included. Default 21. */
  windowSize?: number;
  /** Rendered above the items, and scrolls with them. */
  ListHeaderComponent?: Node;
  contentContainerStyle?: Style;
  /** Scrolls sideways. */
  horizontal?: boolean;
  /** Stops on multiples of the list's width, one page at a time with disableIntervalMomentum. */
  pagingEnabled?: boolean;
  disableIntervalMomentum?: boolean;
  showsHorizontalScrollIndicator?: boolean;
  /** Android's default detaches the views off screen, which redraws images as they return. */
  removeClippedSubviews?: boolean;
  /** Where the list starts, with getItemLayout so it needs no measuring. */
  initialScrollIndex?: number;
  getItemLayout?(
    data: readonly Item[] | null | undefined,
    index: number,
  ): { length: number; offset: number; index: number };
  /** Called when a scroll comes to rest. */
  onMomentumScrollEnd?(event: { nativeEvent: { contentOffset: { x: number; y: number } } }): void;
  /** The style of each row when `numColumns` is above 1. */
  columnWrapperStyle?: Style;
  /** Draws the items again when this changes, for state that `data` does not hold. */
  extraData?: unknown;
}

/** React Native's exports, as many of them as plugins use. Draw everything else with Crack's design system. */
interface ReactNative {
  ScrollView: Component<{
    /** Gets the scroll view while it is mounted. */
    ref?: Ref<ScrollViewHandle | null>;
    keyboardShouldPersistTaps?: 'handled';
    /** Scrolls sideways; its content is as wide as it needs. */
    horizontal?: boolean;
    showsHorizontalScrollIndicator?: boolean;
    style?: Style;
    contentContainerStyle?: Style;
    children?: Node;
  }>;
  /** A list that mounts only the items near what is on screen. */
  FlatList: <Item>(props: FlatListProps<Item>) => Node;
  ActivityIndicator: Component<{ size?: 'small' | 'large'; color?: string }>;
  /** Loads with its own cache, apart from Crack's images. `resizeMethod` 'resize' decodes at the view's size. */
  Image: Component<{
    source: { uri: string };
    resizeMode: 'cover' | 'contain';
    resizeMethod?: 'auto' | 'resize' | 'scale';
    blurRadius?: number;
    style: Style;
    onLoad?(event: { nativeEvent: { source: { width: number; height: number } } }): void;
    onError(): void;
  }>;
  Keyboard: { isVisible(): boolean; dismiss(): void };
  /** Android's back button. A handler that returns true takes the press; the one added last asks first. */
  BackHandler: {
    addEventListener(type: 'hardwareBackPress', handler: () => boolean): { remove(): void };
  };
  StatusBar: { currentHeight?: number };
  /** `openSettings` opens the app's page in Android's settings. */
  Linking: { openURL(url: string): Promise<void>; openSettings(): Promise<void> };
  /** A native module by name, or null when the app has none. Its methods are the module's own. */
  TurboModuleRegistry: { get(name: string): unknown };
  /** On Android the state is 'active' in the foreground and 'background' otherwise. */
  AppState: {
    addEventListener(type: 'change', listener: (state: string) => void): { remove(): void };
  };
}

// Palace hands out Crack's React and React Native untyped. The two interfaces above are those
// libraries' documented API.
const react = (): React => palace.react.React as React;

export function native(): ReactNative {
  return palace.react.ReactNative as ReactNative;
}

/** Stands in for React.Fragment, which cannot be read when this file loads. Never called. */
export const Fragment: Component<{ children?: Node }> = () => null;

/** The JSX factory (see "jsxFactory" in tsconfig.json and build.mjs). */
export function h(type: unknown, props: unknown, ...children: Node[]): Element {
  const React = react();
  return React.createElement(type === Fragment ? React.Fragment : type, props, ...children);
}

/** An element Crack rendered, whose props are unknown but for its children. */
export type AnyElement = ElementOf<{ children?: Node; [prop: string]: unknown }>;

/** Whether what a component rendered is an element, with its component and props. */
export function isElement(node: unknown): node is AnyElement {
  return isRecord(node) && node.$$typeof !== undefined && node.type != null && isRecord(node.props);
}

/** An element's children as a list, which is empty without children. */
export function childrenOf(element: ElementOf<{ children?: Node }>): readonly Node[] {
  const { children } = element.props;
  if (Array.isArray(children)) return children as readonly Node[];
  return children == null ? [] : [children];
}

/**
 * Whether a component is a plain function, which a wrapper can call to get what it renders and
 * change that. Crack's React.memo and forwardRef components are objects instead.
 */
export function isFunctionComponent<Props = object>(
  component: unknown,
): component is Component<Props> {
  return typeof component === 'function';
}

/** Whether an element is a fragment, which only groups its children. */
export function isFragment(element: ElementOf<unknown>): boolean {
  return element.type === react().Fragment;
}

/** A copy of an element with other children. */
export function withChildren(element: Element, ...children: Node[]): Element {
  return react().cloneElement(element, null, ...children);
}

/** A copy of an element with some props changed and other children. */
export function cloneElement(element: Element, props: object | null, ...children: Node[]): Element {
  return react().cloneElement(element, props, ...children);
}

export function useState<T>(initial: T | (() => T)): [T, SetState<T>] {
  return react().useState(initial);
}

export function useEffect(effect: () => void | (() => void), dependencies?: unknown[]): void {
  react().useEffect(effect, dependencies);
}

export function useRef<T>(initial: T): Ref<T> {
  return react().useRef(initial);
}

export function useContext<T>(context: Context<T>): T {
  return react().useContext(context);
}

export function useSyncExternalStore<T>(
  subscribe: (onChange: () => void) => () => void,
  getSnapshot: () => T,
): T {
  return react().useSyncExternalStore(subscribe, getSnapshot);
}

export function createContext<T>(value: T): Context<T> {
  return react().createContext(value);
}
