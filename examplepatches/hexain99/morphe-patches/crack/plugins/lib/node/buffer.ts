// What `node:buffer` gives a bundled Node.js library, as far as the library uses it (build.mjs
// puts this file in its place).

export const Buffer = {
  /** The UTF-8 bytes of a text. */
  from(text: string): Array<number> {
    // ASCII as it is, the rest as encodeURIComponent's %XX escapes.
    return (encodeURIComponent(text).match(/%[0-9A-F]{2}|[^%]/g) || []).map((c) =>
      c.length === 3 ? Number.parseInt(c.slice(1), 16) : c.charCodeAt(0),
    );
  },
};
