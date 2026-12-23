// A time limit for React Native's fetch. Elsewhere it is AbortSignal.any([signal, AbortSignal.timeout(ms)]),
// but Crack's AbortSignal has neither, nor a `reason`: fetch rejects with the same AbortError
// whether the time ran out or the caller aborted, so timedOut tells the two apart.
//
// Plugins type a caller's signal as AbortSignalLike and never hand one to a library that needs
// more, such as p-retry.
import type { AbortSignalLike } from '@azure/abort-controller';
import { isFunction, isRecord } from './util.ts';

/** A signal for fetch that aborts after `ms` or when `signal` does. */
export function timeoutSignal(
  ms: number,
  signal?: AbortSignalLike | null,
): InstanceType<typeof AbortController>['signal'] {
  const controller = new AbortController();
  const abort = () => controller.abort();
  if (signal?.aborted) {
    abort();
  } else {
    signal?.addEventListener('abort', abort);
  }
  const timer = setTimeout(() => {
    signal?.removeEventListener('abort', abort);
    abort();
  }, ms);
  // Node.js, where the tests run, would otherwise wait for the timer before it exits.
  const handle: unknown = timer;
  if (isRecord(handle) && isFunction(handle.unref)) {
    handle.unref();
  }
  return controller.signal;
}

/** Whether a fetch given timeoutSignal(ms, signal) rejected because its time ran out. */
export function timedOut(error: unknown, signal?: AbortSignalLike | null): boolean {
  return !signal?.aborted && isRecord(error) && error.name === 'AbortError';
}
