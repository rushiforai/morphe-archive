// What `node:crypto` gives a bundled Node.js library, as far as the library uses it (build.mjs
// puts this file in its place). Hermes has no secure random source of its own, so nothing here is
// for secrets: those come from the device through palace.native.

/**
 * The quota module imports it for an account key the plugin never asks for, so a call is a
 * mistake. Hermes has no hash of its own to give it.
 */
export function createHash(): never {
  throw new Error('createHash is not available on Hermes');
}

/**
 * The fingerprint module names it in a function the bundle drops, and Rolldown warns about an
 * import that is missing here even then. A call is a mistake.
 */
export function randomBytes(): never {
  throw new Error('randomBytes is not available on Hermes');
}

/** A version 4 UUID from Math.random, for identifiers that only need to differ. */
export function randomUUID(): string {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const r = Math.floor(Math.random() * 16);
    return (c === 'x' ? r : (r & 3) | 8).toString(16);
  });
}
