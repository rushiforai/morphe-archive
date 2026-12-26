// Finding what Crack's modules export, on top of palace.modules' finders, and watching the requests
// they send.
import { errorMessage, isRecord } from './util.ts';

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

/** Crack's requests, by export name. */
type Requests = Record<string, (params: object) => PromiseLike<unknown>>;

const isThenable = (value: unknown): value is PromiseLike<unknown> =>
  isRecord(value) && typeof value.then === 'function';

/**
 * Watches the request Crack exports under `name`, now when its module has loaded or else when it
 * loads. Calls `answered` with the parameters of each call and what Crack's server answered, once
 * it took the request. Returns the undo.
 */
export function watchCrackCall(
  name: string,
  warn: (message: string) => void,
  answered: (params: Record<string, unknown>, answer: unknown) => void,
): () => void {
  let unhook: (() => void) | null = null;
  const stopWaiting = palace.modules.getModules(
    palace.modules.withProps<Requests>(name),
    (exports) => {
      if (unhook || typeof exports[name] !== 'function') {
        return;
      }
      unhook = palace.patcher.after(exports, name, (result, args) => {
        const [params] = args;
        if (!isRecord(params) || !isThenable(result)) {
          return undefined;
        }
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
