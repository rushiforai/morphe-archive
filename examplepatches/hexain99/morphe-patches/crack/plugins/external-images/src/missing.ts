// The images whose host answered 404, which the gallery leaves out: a template often makes addresses
// the author never uploaded. An address stays left out for as long as the app runs, so the app's
// next start asks for it again. Any other failure may pass, and keeps the image's place.
import { useSyncExternalStore } from '../../lib/react.ts';

/** How long, in ms, images found missing together wait to leave the screens in one pass. */
const SETTLE = 100;

/**
 * What the two image components say of a 404: Crack's own passes on the message of
 * Coil's HttpException, and React Native's that of Fresco's OkHttpNetworkFetcher, which goes on
 * with the status text and the address.
 */
const NOT_FOUND = /^(?:HTTP 404$|Unexpected HTTP code Response\{protocol=[^,]*, code=404,)/;

const missing = new Set<string>();
const listeners = new Set<() => void>();
let timer: ReturnType<typeof setTimeout> | undefined;

function subscribe(listener: () => void) {
  listeners.add(listener);
  return () => void listeners.delete(listener);
}

/** Whether the error of an image component is a 404. */
export const isNotFound = (error: unknown): boolean =>
  typeof error === 'string' && NOT_FOUND.test(error);

/** Leaves the image out of every screen. */
export function markMissing(url: string): void {
  missing.add(url);
  timer ??= setTimeout(() => {
    timer = undefined;
    listeners.forEach((listener) => listener());
  }, SETTLE);
}

/** A hook: whether an image has not been found missing. The screen draws again as more are. */
export function usePresent(): (image: { url: string }) => boolean {
  useSyncExternalStore(subscribe, () => missing.size);
  return (image) => !missing.has(image.url);
}
