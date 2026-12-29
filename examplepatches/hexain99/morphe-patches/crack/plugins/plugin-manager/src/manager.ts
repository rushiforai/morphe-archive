// The plugin manager, assembled: the plugins the user installed from URLs, and installing, switching,
// updating, and removing them. What it needs from outside comes in as a platform, so the same assembly runs on
// the device (index.ts) and on fakes in tests.
//
// The index file is the only record of what is installed. This file writes it, and the loader in
// Java reads it at every launch and runs the enabled plugins before Crack's bundle (UrlPlugins.kt).
//
// An installed plugin follows its manifest's URL. Each time the app opens, checkForUpdates asks for
// the manifest of every enabled plugin again, as its server's cache headers allow (cache.ts). When
// the manifest names another build, that build is downloaded and recorded without asking the user,
// and the loader runs it from the next launch on: a plugin is never swapped while it runs.
import * as v from 'valibot';
import { timeoutSignal } from '../../lib/timeout.ts';
import { errorMessage } from '../../lib/util.ts';
import { cachedAfter, isFresh, readCached, revalidationHeaders } from './cache.ts';
import type { Cached } from './cache.ts';
import { isHttps, readManifest } from './manifest.ts';
import type { Build, Manifest } from './manifest.ts';

const DIRECTORY = 'crack-inject/url-plugins';
const INDEX_FILE = `${DIRECTORY}/index.json`;
/** How long a plugin run in the running app gets to register, checked every POLL_MS. */
const REGISTER_MS = 3000;
const POLL_MS = 100;

/**
 * An installed plugin, as the index holds it. An entry without an ID or a hash is left out, and the
 * fields an older index may lack get defaults, so that every index saved before still loads.
 */
const installedSchema = v.pipe(
  v.object({
    id: v.string(),
    name: v.fallback(v.optional(v.string()), undefined),
    version: v.fallback(v.string(), ''),
    manifestUrl: v.fallback(v.string(), ''),
    /** Of the bytecode the manifest named when it was last read, which names its file. */
    sha256: v.string(),
    /** The bytecode version that build is for. */
    hermes: v.fallback(v.optional(v.number()), undefined),
    // Only true switches a plugin on: the loader runs what the index enables.
    enabled: v.fallback(v.boolean(), false),
    /** What the manifest's server said about caching the manifest that this record was made from. */
    cache: v.optional(v.unknown()),
  }),
  v.transform((plugin) => ({
    ...plugin,
    name: plugin.name ?? plugin.id,
    cache: readCached(plugin.cache),
  })),
);
export type Installed = v.InferOutput<typeof installedSchema>;

const indexSchema = v.object({ plugins: v.array(v.unknown()) });

/** A plugin the user may install: its manifest, and the build of it that this app runs. */
export interface Offer {
  manifestUrl: string;
  manifest: Manifest;
  build: Build;
  cache: Cached;
}

export interface ManagerPlatform {
  /** Files under the app's files/ directory. `read` resolves to null for a file that does not exist. */
  files: {
    read(path: string): Promise<string | null>;
    write(path: string, text: string): Promise<void>;
    delete(path: string): Promise<void>;
  };
  fetch: typeof fetch;
  /** The loader's bridge methods (UrlPlugins.kt). */
  loader: {
    bytecodeVersion(): Promise<number>;
    /** Downloads the bytecode and keeps it only when it has the SHA-256. */
    download(url: string, sha256: string, id: string): Promise<void>;
    /** Runs the plugin the index names in the running app. Resolves before the script ran. */
    run(id: string): Promise<void>;
  };
  /** Palace's plugins, which include the ones the build embeds. */
  plugins: Pick<Palace['plugins'], 'list' | 'stop' | 'remove'>;
  log: (message: string) => void;
  warn: (message: string) => void;
  wait: (ms: number) => Promise<void>;
}

export interface Manager {
  /** Resolves when the index has loaded. */
  ready: Promise<void>;
  installed(): ReadonlyArray<Installed>;
  /** Whether the plugin runs in the app right now. */
  running(id: string): boolean;
  /** Whether a newer build than the one that runs was downloaded, which runs from the next launch on. */
  updated(id: string): boolean;
  /**
   * Asks for the manifest of every enabled plugin whose stored manifest is no longer fresh, and
   * downloads the build of a manifest that changed. Never rejects: a plugin whose check fails
   * stays as it is and is checked again at the next call.
   */
  checkForUpdates(): Promise<void>;
  /** Fetches the manifest at the URL and checks that this app can install it. Rejects with a message for the user. */
  offer(manifestUrl: string): Promise<Offer>;
  /** Downloads what the user approved, stores it, and runs it. Rejects with a message for the user. */
  install(offer: Offer): Promise<void>;
  /** Switches a plugin off, which stops it now, or on, which runs it now. */
  setEnabled(id: string, enabled: boolean): Promise<void>;
  remove(id: string): Promise<void>;
  /** Calls back when the installed plugins or what runs changed. Returns the undo. */
  onChange(listener: () => void): () => void;
}

function readIndex(value: unknown): Array<Installed> {
  const index = v.safeParse(indexSchema, value);
  if (!index.success) {
    return [];
  }
  return index.output.plugins.flatMap((plugin) => {
    const result = v.safeParse(installedSchema, plugin);
    return result.success ? [result.output] : [];
  });
}

/** What an error says. The bridge's is a Java stack trace, whose first line says what failed. */
const reasonOf = (error: unknown) => errorMessage(error).split('\n')[0];

export function createManager(platform: ManagerPlatform): Manager {
  const { files, fetch, loader, plugins, log, warn, wait } = platform;
  /** Plugins whose newer build was downloaded in this launch and has not run. */
  const updated = new Set<string>();
  /** The list the index on disk holds. */
  let stored: ReadonlyArray<Installed> = [];
  /** The changes to it whose save has not ended, oldest first. */
  const saving: Array<(list: ReadonlyArray<Installed>) => ReadonlyArray<Installed>> = [];
  /** The list with those changes. */
  let installed: ReadonlyArray<Installed> = [];
  /** Why the index could not be read. Saving then would forget every plugin it lists. */
  let unreadable: string | null = null;
  let writing: Promise<void> = Promise.resolve();
  /** The last task on each build's file, by path. */
  const fileTasks = new Map<string, Promise<void>>();
  const listeners = new Set<() => void>();

  function changed(): void {
    listeners.forEach((listener) => listener());
  }

  async function load(): Promise<void> {
    try {
      const text = await files.read(INDEX_FILE);
      if (text == null) {
        return;
      }
      stored = readIndex(JSON.parse(text));
      installed = stored;
      changed();
    } catch (error) {
      unreadable = reasonOf(error);
      warn(`Cannot read ${INDEX_FILE}: ${errorMessage(error)}`);
    }
  }
  const ready = load();

  /** Waits for the index, and refuses a change when it could not be read. */
  async function loaded(): Promise<void> {
    await ready;
    if (unreadable) {
      throw new Error(
        `설치된 플러그인 목록을 읽지 못해 바꿀 수 없음 (${unreadable}). 앱을 다시 시작할 것.`,
      );
    }
  }

  function showChanges(): void {
    installed = saving.reduce((list, change) => change(list), stored);
    changed();
  }

  /**
   * Changes the list. Resolves when the index is on disk, where the loader reads it. Rejects, taking
   * this change alone back, when it is not. `change` runs again on the list that is stored by its turn.
   */
  async function save(change: (typeof saving)[number]): Promise<void> {
    saving.push(change);
    showChanges();
    const written = writing.then(async () => {
      const next = change(stored);
      try {
        await files.write(INDEX_FILE, JSON.stringify({ plugins: next }));
        stored = next;
      } finally {
        saving.shift();
        showChanges();
      }
    });
    writing = written.catch(() => {});
    try {
      await written;
    } catch (error) {
      warn(`Cannot save ${INDEX_FILE}: ${errorMessage(error)}`);
      throw new Error(`플러그인 목록을 저장하지 못함: ${reasonOf(error)}`);
    }
  }

  const running = (id: string) =>
    plugins.list().some((plugin) => plugin.id === id && !plugin.stopped);

  const fileOf = (id: string, sha256: string) => `${DIRECTORY}/${id}/${sha256}.hbc`;

  /**
   * Runs the task after every earlier task on the same build's file. A download keeps its turn until
   * the index names the file, so that no delete comes between the two.
   */
  function withFile<T>(id: string, sha256: string, task: () => Promise<T>): Promise<T> {
    const path = fileOf(id, sha256);
    const result = (fileTasks.get(path) ?? Promise.resolve()).then(task);
    fileTasks.set(
      path,
      result.then(
        () => {},
        () => {},
      ),
    );
    return result;
  }

  /** Deletes a build's file unless the index names it. Runs inside withFile. */
  async function discard(id: string, sha256: string): Promise<void> {
    if (installed.some((plugin) => plugin.id === id && plugin.sha256 === sha256)) {
      return;
    }
    try {
      await files.delete(fileOf(id, sha256));
    } catch (error) {
      warn(`Cannot delete the file of ${id}: ${errorMessage(error)}`);
    }
  }

  const deleteFile = (id: string, sha256: string) =>
    withFile(id, sha256, () => discard(id, sha256));

  function parseManifest(text: string, manifestUrl: string): Manifest {
    let json: unknown;
    try {
      json = JSON.parse(text);
    } catch {
      throw new Error('플러그인 매니페스트가 아님 (JSON이 아님).');
    }
    return readManifest(json, manifestUrl);
  }

  /** The build of the manifest that this app runs. Throws when the app cannot run the plugin. */
  function chooseBuild(manifest: Manifest, version: number): Build {
    const present = new Set(plugins.list().map((plugin) => plugin.id));
    const missing = manifest.requires.filter((id) => !present.has(id));
    if (missing.length) {
      throw new Error(`이 앱에 없는 플러그인이 필요함: ${missing.join(', ')}`);
    }
    const build = manifest.builds.find((candidate) => candidate.hermes === version);
    if (!build) {
      throw new Error(`이 앱의 Hermes 바이트코드 버전(${version})용 빌드가 매니페스트에 없음.`);
    }
    return build;
  }

  /** Throws when the check fails. Only a manifest that was applied in full leaves its cache headers behind. */
  async function checkForUpdate(id: string): Promise<void> {
    const plugin = installed.find((candidate) => candidate.id === id);
    if (!plugin || !plugin.enabled || !isHttps(plugin.manifestUrl)) {
      return;
    }
    const hermes = await loader.bytecodeVersion();
    // An unchanged manifest may still name another build for a Crack with another bytecode version.
    const cache = plugin.hermes === hermes ? plugin.cache : null;
    if (isFresh(plugin.manifestUrl, cache)) {
      return;
    }
    const response = await fetch(plugin.manifestUrl, {
      headers: revalidationHeaders(plugin.manifestUrl, cache),
      signal: timeoutSignal(20_000),
    });

    let next: Pick<Installed, 'name' | 'version' | 'sha256' | 'hermes' | 'cache'>;
    let buildUrl: string | null = null;
    if (response.status === 304) {
      next = {
        name: plugin.name,
        version: plugin.version,
        sha256: plugin.sha256,
        hermes,
        cache: cachedAfter(plugin.manifestUrl, response, cache),
      };
    } else {
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }
      const manifest = parseManifest(await response.text(), plugin.manifestUrl);
      if (manifest.id !== id) {
        throw new Error(`the manifest is now of the plugin ${manifest.id}`);
      }
      const build = chooseBuild(manifest, hermes);
      if (build.sha256 !== plugin.sha256) {
        buildUrl = build.url;
      }
      next = {
        name: manifest.name,
        version: manifest.version,
        sha256: build.sha256,
        hermes,
        cache: cachedAfter(plugin.manifestUrl, response, cache),
      };
    }

    // The user may remove the plugin while this waits, and install another build of it.
    const replaced = () =>
      !installed.some((candidate) => candidate.id === id && candidate.sha256 === plugin.sha256);
    const saved = await withFile(id, next.sha256, async () => {
      if (replaced()) {
        return false;
      }
      if (buildUrl) {
        await loader.download(buildUrl, next.sha256, id);
      }
      if (replaced()) {
        if (buildUrl) {
          await discard(id, next.sha256);
        }
        return false;
      }
      try {
        await save((list) =>
          list.map((candidate) => (candidate.id === id ? { ...candidate, ...next } : candidate)),
        );
      } catch (error) {
        // The index still names the build that runs, so the one just downloaded has no record.
        if (buildUrl) {
          await discard(id, next.sha256);
        }
        throw error;
      }
      return true;
    });
    if (!saved || !buildUrl) {
      return;
    }
    updated.add(id);
    // The build that runs was read into memory when it started.
    await deleteFile(id, plugin.sha256);
    log(`Updated ${id} from ${plugin.version} to ${next.version}, to run from the next launch`);
    changed();
  }

  /** Runs an installed plugin in the running app and waits for it to register. */
  async function run(id: string): Promise<void> {
    // A plugin that ran before in this launch keeps its ID until it is forgotten.
    plugins.remove(id);
    try {
      await loader.run(id);
    } catch (error) {
      throw new Error(reasonOf(error));
    }
    // The loader ran the build that the index names, which is the newest.
    updated.delete(id);
    for (let waited = 0; waited < REGISTER_MS && !running(id); waited += POLL_MS) {
      await wait(POLL_MS);
    }
    // It may have been switched off before it registered.
    if (!stored.some((plugin) => plugin.id === id && plugin.enabled)) {
      plugins.stop(id);
    }
    changed();
  }

  return {
    ready,
    installed: () => installed,
    running,
    updated: (id) => updated.has(id),

    async checkForUpdates() {
      // An index that could not be read lists no plugin to check.
      await ready;
      // One after the other: each check saves the index.
      for (const { id } of installed) {
        try {
          await checkForUpdate(id);
        } catch (error) {
          warn(`Cannot check ${id} for updates: ${reasonOf(error)}`);
        }
      }
    },

    async offer(typed) {
      const manifestUrl = typed.trim();
      if (!isHttps(manifestUrl)) {
        throw new Error('https:// 로 시작하는 주소를 입력할 것.');
      }
      const response = await fetch(manifestUrl, { signal: timeoutSignal(20_000) });
      if (!response.ok) {
        throw new Error(`매니페스트를 받지 못함 (HTTP ${response.status}).`);
      }
      const manifest = parseManifest(await response.text(), manifestUrl);

      if (installed.some((plugin) => plugin.id === manifest.id)) {
        throw new Error(`이미 설치된 플러그인: ${manifest.id}. 다시 설치하려면 먼저 삭제할 것.`);
      }
      const present = new Set(plugins.list().map((plugin) => plugin.id));
      if (present.has(manifest.id)) {
        throw new Error(`앱에 들어 있는 플러그인과 ID가 같음: ${manifest.id}`);
      }
      return {
        manifestUrl,
        manifest,
        build: chooseBuild(manifest, await loader.bytecodeVersion()),
        cache: cachedAfter(manifestUrl, response, null),
      };
    },

    async install({ manifestUrl, manifest, build, cache }) {
      await loaded();
      if (installed.some((plugin) => plugin.id === manifest.id)) {
        throw new Error(`이미 설치된 플러그인: ${manifest.id}`);
      }
      await withFile(manifest.id, build.sha256, async () => {
        try {
          await loader.download(build.url, build.sha256, manifest.id);
        } catch (error) {
          throw new Error(`플러그인을 받지 못했거나 확인에 실패함: ${reasonOf(error)}`);
        }
        const plugin: Installed = {
          id: manifest.id,
          name: manifest.name,
          version: manifest.version,
          manifestUrl,
          sha256: build.sha256,
          hermes: build.hermes,
          enabled: true,
          cache,
        };
        try {
          await save((list) => list.concat(plugin));
        } catch (error) {
          await discard(manifest.id, build.sha256);
          throw error;
        }
      });
      await run(manifest.id);
    },

    async setEnabled(id, enabled) {
      await loaded();
      if (!installed.some((plugin) => plugin.id === id)) {
        return;
      }
      await save((list) =>
        list.map((plugin) => (plugin.id === id ? { ...plugin, enabled } : plugin)),
      );
      if (enabled) {
        await run(id);
      } else {
        plugins.stop(id);
      }
      changed();
    },

    async remove(id) {
      await loaded();
      const plugin = installed.find((candidate) => candidate.id === id);
      if (!plugin) {
        return;
      }
      await save((list) => list.filter((candidate) => candidate.id !== id));
      plugins.remove(id);
      updated.delete(id);
      await deleteFile(id, plugin.sha256);
    },

    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}
