// Crack's own image component, the one its CommonImage draws chat images with: `Image` of Crack's
// build of expo-image (module 2030), backed by its native WrtnImageView. It loads,
// decodes, and caches as Crack's own images do, so the gallery keeps no cache and downloads nothing
// itself. React Native also exports an `Image`; Crack's is the one that carries the cache's static
// methods, which this never calls.
import { useEffect, useState } from '../../lib/react.ts';
import type { Component, Style } from '../../lib/react.ts';
import { defines } from '../../lib/modules.ts';

export type CrackImage = Component<{
  source: { uri: string };
  contentFit: 'contain' | 'cover';
  /** A view whose key changes empties at once; else it shows the image before until the next loads. */
  recyclingKey: string | undefined;
  style: Style;
  /** The image's size in pixels is in `source`. */
  onLoad(event: { source: { width: number; height: number } }): void;
  onError(event: { error: string }): void;
}>;

function isCrackImage(value: unknown): boolean {
  if (value == null || (typeof value !== 'object' && typeof value !== 'function')) {
    return false;
  }
  return (
    'configureCache' in value &&
    typeof value.configureCache === 'function' &&
    'getCachePathAsync' in value &&
    typeof value.getCachePathAsync === 'function'
  );
}

/** The module that defines the component. A getter is never run, so no module loads to answer this. */
const definesImage = defines<{ Image: CrackImage }>({ Image: isCrackImage });

let image: CrackImage | undefined;

/** A hook: Crack's image component, or undefined until Crack has loaded it. */
export function useCrackImage(): CrackImage | undefined {
  const [, setTick] = useState(0);
  image ??= palace.modules.lookupModule(definesImage)[0]?.Image;
  const found = image;
  useEffect(() => {
    if (found) {
      return undefined;
    }
    return palace.modules.waitForModules(definesImage, () => setTick((tick) => tick + 1));
  }, [found]);
  return found;
}
