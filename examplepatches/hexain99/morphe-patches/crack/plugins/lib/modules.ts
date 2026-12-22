// Reading Crack's modules, which are untyped.

/**
 * A module's own export `name`, read without running a getter. Re-exports are getters, so this
 * skips the modules that only re-export it, and finds the module that defines it.
 */
export function ownExport(exports: unknown, name: string): unknown {
  if (exports == null || typeof exports !== 'object') return undefined;
  const descriptor = Object.getOwnPropertyDescriptor(exports, name);
  return descriptor ? descriptor.value : undefined;
}

/** Like ownExport, for an export that is a function. */
export function ownFunction(
  exports: unknown,
  name: string,
): ((...args: never[]) => unknown) | undefined {
  const value = ownExport(exports, name);
  return typeof value === 'function' ? (value as (...args: never[]) => unknown) : undefined;
}
