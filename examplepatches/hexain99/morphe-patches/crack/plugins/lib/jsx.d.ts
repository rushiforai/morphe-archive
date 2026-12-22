// JSX compiles to h() calls (react.ts). A tag is a component, the plugin's own or one of Crack's;
// there are no built-in tags. Props are checked against the component's type.
declare namespace JSX {
  type Element = import('./react.ts').Element;
  type ElementType = (props: never) => import('./react.ts').Node;
  interface ElementChildrenAttribute {
    children: unknown;
  }
  interface IntrinsicAttributes {
    key?: string | number;
  }
}
