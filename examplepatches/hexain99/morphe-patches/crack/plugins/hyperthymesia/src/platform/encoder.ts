// The text encoders of the Inject extension (EmbedMethods.kt): downloads a pack's files, loads
// one pack at a time into the Tract runtime, and turns a text into a vector, all off the JS thread.
import type { EncoderHost } from '../embed/semantic.ts';

export function nativeEncoder(): EncoderHost {
  return {
    available: () => palace.native.embedAvailable().catch(() => false),
    files: (pack) => palace.native.embedFiles(pack),
    download: (url, pack, file, sha256) => palace.native.embedDownload(url, pack, file, sha256),
    progress: async (pack, file) => (await palace.native.embedProgress(pack, file)) ?? null,
    cancel: (pack, file) => palace.native.embedCancel(pack, file),
    remove: (pack) => palace.native.embedRemove(pack),
    load: (pack) => palace.native.embedLoad(pack),
    unload: () => palace.native.embedUnload(),
    embed: (pack, text) => palace.native.embedText(pack, text),
  };
}
