// Crack's own image component, the one its CommonImage draws chat images with: `Image` of Crack's
// build of expo-image (Crack 2.2.12, module 2030), backed by its native WrtnImageView. It loads,
// decodes, and caches as Crack's own images do, so the gallery keeps no cache and downloads nothing
// itself. React Native also exports an `Image`; Crack's is the one that carries the cache's static
// methods, which this never calls.
import { type Component, type Style, useEffect, useState } from '../../lib/react.ts';
import { ownExport } from '../../lib/modules.ts';

export type CrackImage = Component<{
  source: { uri: string };
  contentFit: 'contain';
  /** Keeps a view that is reused for another address from showing the one before. */
  recyclingKey: string;
  style: Style;
  /** The image's size in pixels is in `source`. */
  onLoad(event: { source: { width: number; height: number } }): void;
  onError(): void;
}>;

function isCrackImage(value: unknown): value is CrackImage {
  if (value == null || (typeof value !== 'object' && typeof value !== 'function')) return false;
  const statics = value as { configureCache?: unknown; getCachePathAsync?: unknown };
  return (
    typeof statics.configureCache === 'function' && typeof statics.getCachePathAsync === 'function'
  );
}

/** The module that defines the component. A getter is never run, so no module loads to answer this. */
const definesImage: PalaceFilter = (exports) => isCrackImage(ownExport(exports, 'Image'));

let image: CrackImage | undefined;

function findCrackImage(): CrackImage | undefined {
  if (!image) {
    const [exports] = palace.modules.lookupModule(definesImage);
    const found = ownExport(exports, 'Image');
    if (isCrackImage(found)) image = found;
  }
  return image;
}

/** A hook: Crack's image component, or undefined until Crack has loaded it. */
export function useCrackImage(): CrackImage | undefined {
  const [, setTick] = useState(0);
  const found = findCrackImage();
  useEffect(() => {
    if (found) return undefined;
    return palace.modules.waitForModules(definesImage, () => setTick((tick) => tick + 1));
  }, [found]);
  return found;
}
