// A tempura template, which build.mjs compiles into the function that renders it. Its {{#expect}}
// names the values it takes.
declare module '*.hbs' {
  const render: (values: Record<string, unknown>) => string;
  export default render;
}
