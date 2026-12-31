// Finding what Crack's modules export, on top of palace.modules' finders, and watching the requests
// they send.
import { errorMessage, isFunction } from './util.ts';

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
  const filter = (exports: unknown): exports is Exports =>
    exports != null &&
    typeof exports === 'object' &&
    names.every((name) => {
      const value: unknown = Object.getOwnPropertyDescriptor(exports, name)?.value;
      return checks[name](value);
    });
  return Object.assign(filter, { needs: names[0] });
}

/**
 * Calls `hook` with the module that itself defines the function `name`, once that module has loaded.
 * `onCleanup` gets what stops the wait, and the undo that `hook` returns.
 */
export function hookFunction<Exports>(
  { onCleanup }: Pick<PalacePluginApi, 'onCleanup'>,
  name: keyof Exports & string,
  hook: (exports: Exports, id: number) => PalaceUndo,
): void {
  onCleanup(
    palace.modules.getModules(
      defines<Exports>({ [name]: isFunction }),
      (exports, id) => onCleanup(hook(exports, id)),
      { max: 1 },
    ),
  );
}

/**
 * Watches the request Crack exports under `name`, now when its module has loaded or else when it
 * loads. Calls `answered` with the parameters of each call and what Crack's server answered, once
 * it took the request. Returns the undo.
 */
export function watchCrackCall<Params, Answer>(
  name: string,
  warn: (message: string) => void,
  answered: (params: Params, answer: Answer) => void,
): () => void {
  let unhook: (() => void) | null = null;
  const stopWaiting = palace.modules.getModules(
    palace.modules.withProps<Record<string, (params: Params) => Promise<Answer>>>(name),
    (exports) => {
      if (unhook) {
        return;
      }
      unhook = palace.patcher.after(exports, name, (result, [params]) => {
        result.then(
          (answer) => {
            try {
              answered(params, answer);
            } catch (error) {
              warn(`Watching ${name} failed: ${errorMessage(error)}`);
            }
          },
          () => {},
        );
        return undefined;
      });
    },
  );
  return () => {
    stopWaiting();
    if (unhook) {
      unhook();
    }
  };
}
