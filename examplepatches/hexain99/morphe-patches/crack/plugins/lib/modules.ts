// Finding what Crack's modules export, on top of palace.modules' finders.

/** What Crack exports under `name` from a module that has loaded, or undefined. `Value` is what Crack exports there. */
export function crackExport<Value>(name: string): Value | undefined {
  const [exports] = palace.modules.lookupModule(
    palace.modules.withProps<Record<string, Value | undefined>>(name),
  );
  return exports?.[name] ?? undefined;
}

/**
 * Matches the module that itself defines every export in `checks`, each a value its check accepts.
 * Reads them without running a getter. Re-exports are getters, so this skips the modules that only
 * re-export one, and loads no module. `Exports` is what the plugin uses of the module.
 */
export function defines<Exports>(checks: Record<string, (value: unknown) => boolean>) {
  const names = Object.keys(checks);
  return (exports: unknown): exports is Exports =>
    exports != null &&
    typeof exports === 'object' &&
    names.every((name) => {
      const value: unknown = Object.getOwnPropertyDescriptor(exports, name)?.value;
      return checks[name](value);
    });
}
