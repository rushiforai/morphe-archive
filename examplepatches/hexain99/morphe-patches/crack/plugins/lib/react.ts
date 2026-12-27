// React and React Native, and the JSX factory. Both are Crack's own copies, which exist only from a
// plugin's init stage on, so everything here reads them when it is called, never when a file loads.
// The npm packages give only their types, at the versions Crack ships (React 19.2.0, React Native
// 0.83.5). React Native loads each export on first use: read `native()` where it is used, and take
// from it only what that code uses.
import type {
  Component as ClassComponent,
  ComponentType,
  Context,
  DependencyList,
  Dispatch,
  EffectCallback,
  FunctionComponent,
  Key,
  PropsWithChildren,
  ReactElement,
  ReactNode,
  RefObject,
  SetStateAction,
} from 'react';
import type * as ReactNative from 'react-native';
import { isRecord } from './util.ts';

export type Element = ReactElement;

/** What a component may render. */
export type Node = ReactNode;

/** A component, ours or Crack's. Some of Crack's are React.memo objects, which only React can call. */
export type Component<Props> = ComponentType<Props>;

/** A React Native style object, for a view or for text. */
export type Style = ReactNative.TextStyle;

const react = () => palace.react.React;

export function native(): typeof ReactNative {
  return palace.react.ReactNative;
}

/** Stands in for React.Fragment, which cannot be read when this file loads. Never called. */
export const Fragment: FunctionComponent<PropsWithChildren> = () => null;

/** The JSX factory (see "jsxFactory" in tsconfig.json and build.mjs). */
export function h<Props extends object>(
  type: Component<Props> | string,
  props: (Props & { key?: Key | null }) | null,
  ...children: Array<Node>
): Element {
  const React = react();
  const component: Component<Props> | string = type === Fragment ? React.Fragment : type;
  return React.createElement(component, props, ...children);
}

/** An element Crack rendered, whose props are unknown but for its children. */
export type AnyElement = ReactElement<PropsWithChildren<Record<string, unknown>>>;

/** Whether what a component rendered is an element, with its component and props. */
export function isElement(node: unknown): node is AnyElement {
  return isRecord(node) && node.$$typeof !== undefined && node.type != null && isRecord(node.props);
}

/** An element's children as a list, which is empty without children. */
export function childrenOf(element: ReactElement<PropsWithChildren>): ReadonlyArray<Node> {
  const { children } = element.props;
  if (Array.isArray(children)) {
    return children as ReadonlyArray<Node>;
  }
  return children == null ? [] : [children];
}

/**
 * Whether a component is a plain function, which a wrapper can call to get what it renders and
 * change that. Crack's React.memo and forwardRef components are objects instead.
 */
export function isFunctionComponent<Props = object>(
  component: unknown,
): component is (props: Props) => Node {
  return typeof component === 'function';
}

/**
 * Wraps a component of Crack's that is a plain function, so the wrapper can call it and change what
 * it renders. Any other component stays as it is. Returns the undo.
 */
export function wrapFunction<Props = object>(
  name: string,
  wrap: (Original: (props: Props) => Node) => Component<Props>,
): PalaceUndo {
  return palace.react.wrapComponent<unknown>(name, (Original) =>
    isFunctionComponent<Props>(Original) ? wrap(Original) : Original,
  );
}

/** Whether an element is a fragment, which only groups its children. */
export function isFragment(element: Element): boolean {
  return element.type === react().Fragment;
}

/** A copy of an element with other children. */
export function withChildren(element: Element, ...children: Array<Node>): Element {
  return react().cloneElement(element, undefined, ...children);
}

/** A copy of an element with some props changed and other children. */
export function cloneElement(
  element: Element,
  props: object | null,
  ...children: Array<Node>
): Element {
  return react().cloneElement(element, props ?? undefined, ...children);
}

/**
 * What a component rendered, with `replace` applied to the first element that `matches`, depth
 * first. Undefined when none does.
 */
export function replaceElement(
  node: Node,
  matches: (element: AnyElement) => boolean,
  replace: (element: AnyElement) => Element,
): Element | undefined {
  if (!isElement(node)) {
    return undefined;
  }
  if (matches(node)) {
    return replace(node);
  }
  const children = childrenOf(node);
  for (let at = 0; at < children.length; at++) {
    const changed = replaceElement(children[at], matches, replace);
    if (changed) {
      return withChildren(node, ...children.slice(0, at), changed, ...children.slice(at + 1));
    }
  }
  return undefined;
}

/**
 * What a settings screen rendered, with `added` after the last row of its last group of `Row`s.
 * Undefined for a screen without such a group.
 */
export function withRowAtEnd(node: Node, Row: unknown, added: Node): Element | undefined {
  if (!isElement(node)) {
    return undefined;
  }
  const children = childrenOf(node);
  if (children.some((child) => isElement(child) && child.type === Row)) {
    return withChildren(node, ...children, added);
  }
  for (let at = children.length - 1; at >= 0; at--) {
    const changed = withRowAtEnd(children[at], Row, added);
    if (changed) {
      return withChildren(node, ...children.slice(0, at), changed, ...children.slice(at + 1));
    }
  }
  return undefined;
}

export function useState<T>(initial: T | (() => T)): [T, Dispatch<SetStateAction<T>>] {
  return react().useState(initial);
}

export function useEffect(effect: EffectCallback, dependencies?: DependencyList): void {
  react().useEffect(effect, dependencies);
}

export function useLayoutEffect(effect: EffectCallback, dependencies?: DependencyList): void {
  react().useLayoutEffect(effect, dependencies);
}

export function useRef<T>(initial: T): RefObject<T> {
  return react().useRef(initial);
}

export function useMemo<T>(make: () => T, dependencies: DependencyList): T {
  return react().useMemo(make, dependencies);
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

/** A hook: `read` of a store that calls back when it changes, kept current. */
export function useStored<T>(
  store: { onChange(listener: () => void): () => void } | undefined,
  read: () => T,
): T {
  return useSyncExternalStore((onChange) => store?.onChange(onChange) ?? (() => {}), read);
}

export function createContext<T>(value: T): Context<T> {
  return react().createContext(value);
}

interface BoundaryProps {
  /** What renders instead of the children once rendering them throws. */
  fallback: Node;
  children?: Node;
}

type BoundaryInstance = ClassComponent<BoundaryProps, { failed: boolean }>;

/** The class of ErrorBoundary, made from Crack's React when it first renders. */
let boundaryClass: Component<BoundaryProps> | undefined;

/**
 * Renders its children until rendering them throws, and its fallback from then on, for as long as
 * it stays mounted. React only catches what a render throws in a class component with
 * getDerivedStateFromError, and Hermes takes no class syntax, so the class is a function whose
 * prototype extends React.Component's.
 */
export function ErrorBoundary(props: BoundaryProps): Node {
  if (!boundaryClass) {
    const { Component } = react();
    const Boundary = function (this: BoundaryInstance, props: BoundaryProps): undefined {
      Component.call(this, props, undefined);
      this.state = { failed: false };
    };
    const prototype = {
      constructor: Boundary,
      render(this: BoundaryInstance): Node {
        return this.state.failed ? this.props.fallback : this.props.children;
      },
    };
    Object.setPrototypeOf(prototype, Component.prototype);
    Boundary.prototype = prototype;
    boundaryClass = Object.assign(Boundary, {
      getDerivedStateFromError: () => ({ failed: true }),
    });
  }
  return react().createElement(boundaryClass, props);
}
