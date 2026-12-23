// The encoder runtime on the device, which holds one pack at a time. Everything asked of it runs
// in order, each after the one before, so a load never comes between another pack's texts.
import type { EncoderHost } from './semantic.ts';

export interface Runtime {
  /** Encodes the text with the pack, loading it first in place of any other. */
  embed(pack: string, text: string): Promise<Array<number>>;
  /** Unloads the pack the runtime holds unless it is one of these. */
  keep(packs: ReadonlyArray<string>): Promise<void>;
  /** Deletes the pack's files, unloading it first. */
  remove(pack: string): Promise<void>;
}

export function createRuntime(host: EncoderHost): Runtime {
  /** The pack the runtime holds. Null while one loads, so a load that fails leaves none. */
  let loaded: string | null = null;
  let line: Promise<unknown> = Promise.resolve();

  /** Runs `use` once the runtime has done what it was asked before. */
  function queue<T>(use: () => Promise<T>): Promise<T> {
    const done = line.then(use);
    line = done.catch(() => {});
    return done;
  }

  async function unload(): Promise<void> {
    loaded = null;
    await host.unload();
  }

  return {
    embed: (pack, text) =>
      queue(async () => {
        if (loaded !== pack) {
          loaded = null;
          await host.load(pack);
          loaded = pack;
        }
        return host.embed(pack, text);
      }),
    keep: (packs) =>
      queue(async () => {
        if (loaded && !packs.includes(loaded)) {
          await unload();
        }
      }),
    remove: (pack) =>
      queue(async () => {
        if (loaded === pack) {
          await unload();
        }
        await host.remove(pack);
      }),
  };
}
