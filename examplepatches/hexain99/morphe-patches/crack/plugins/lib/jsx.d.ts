// JSX compiles to h() calls (react.ts). A tag is a component, the plugin's own or one of Crack's;
// there are no built-in tags, so this leaves out React's IntrinsicElements. Props are checked
// against the component's type, as React's types do.
declare namespace JSX {
  type Element = React.JSX.Element;
  type ElementType = React.JSX.ElementType;
  type ElementAttributesProperty = React.JSX.ElementAttributesProperty;
  type ElementChildrenAttribute = React.JSX.ElementChildrenAttribute;
  type LibraryManagedAttributes<C, P> = React.JSX.LibraryManagedAttributes<C, P>;
  type IntrinsicAttributes = React.JSX.IntrinsicAttributes;
  interface IntrinsicClassAttributes<T> extends React.JSX.IntrinsicClassAttributes<T> {}
}
