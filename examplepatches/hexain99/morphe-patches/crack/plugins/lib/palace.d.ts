// Types of globalThis.palace, the runtime in crack/morphe-patches (patches/src/main/palace/*.js).
// Each of those files documents its part; keep this in step with them. Palace's functions do not use
// `this`, so they are typed as properties that hold functions, which plugins may destructure.

interface PalaceLogger {
  log(message: string): void;
  warn(message: string): void;
  error(message: string): void;
}

/** Undoes what a Palace call did. */
type PalaceUndo = () => void;

/** A value SQLite stores or returns. Booleans are stored as 1 and 0, and blobs are ArrayBuffers. */
type PalaceSqlValue =
  import('../../morphe-patches/extensions/inject/nitro/src/CrackBridge.nitro.ts').SqlValue;

/** A statement for PalaceDatabase.transaction: SQL alone, or SQL with its arguments. */
type PalaceStatement = string | [sql: string, args?: PalaceSqlValue[]];

/**
 * A plugin's own SQLite database, files/crack-inject/<id>/data.db. Its calls run one after another
 * in the order they were made. While a transaction is open, the other calls wait for it. Statements
 * that control transactions, such as BEGIN, COMMIT, and SAVEPOINT, are refused: use `transaction`.
 */
interface PalaceDatabase {
  /** The rows the query returns, each an object by column name. */
  query: (sql: string, args?: PalaceSqlValue[]) => Promise<Record<string, PalaceSqlValue>[]>;
  /** The rows the query returns, each an array of its values in the order of the columns. */
  values: (sql: string, args?: PalaceSqlValue[]) => Promise<PalaceSqlValue[][]>;
  /** Runs one statement and resolves to the number of rows it changed. */
  execute: (sql: string, args?: PalaceSqlValue[]) => Promise<number>;
  transaction: {
    /** Runs the statements in one transaction: all of them, or none when one fails. */
    (statements: PalaceStatement[]): Promise<void>;
    /**
     * Opens a transaction and runs `work` with `tx`, then commits when its promise resolves, or rolls
     * back when it rejects. A call through `tx` that fails dooms the transaction: later calls
     * through `tx` fail, and it rolls back. Call only `tx` inside `work`: a call on the database itself waits for the transaction
     * to end, so it never runs. Transactions do not nest.
     */
    <T>(work: (tx: PalaceDatabase) => Promise<T>): Promise<T>;
  };
}

interface PalacePluginApi {
  plugin: { id: string; name: string };
  options: Record<string, string>;
  logger: PalaceLogger;
  db: PalaceDatabase;
  /** Registers an undo for plugin stop, or runs it immediately if already stopped. */
  onCleanup: (undo: PalaceUndo) => void;
  /** Offers a value to other plugins, which get it from palace.plugins.use. */
  expose: (value: unknown) => void;
}

interface PalacePluginDefinition {
  id: string;
  name?: string;
  preInit?(api: PalacePluginApi): void | PalaceUndo;
  init?(api: PalacePluginApi): void | PalaceUndo;
  start?(api: PalacePluginApi): void | PalaceUndo;
  stop?(api: PalacePluginApi): void;
}

/** Crack's modules are untyped: check what a module exports before using it. */
type PalaceFilter = (exports: unknown, id: number) => boolean;

interface Palace {
  createLogger: (tag: string) => PalaceLogger;
  plugin: (definition: PalacePluginDefinition) => void;
  plugins: {
    configure: (id: string, options: Record<string, string>) => void;
    stop: (id: string) => void;
    /** Stops the plugin and forgets it, so that a script run afterwards can register its ID again. */
    remove: (id: string) => void;
    /**
     * What the plugin exposed, after running the stages it is due, so the order plugins registered
     * in does not matter. Undefined for a plugin that is not there, has stopped, or exposes nothing.
     */
    use: (id: string) => unknown;
    list: () => { id: string; name: string; stopped: boolean }[];
    /**
     * The database of the plugin `id`, on the same queue as its own api.db, so calls wait for the
     * plugin's calls and transactions. For development scripts, such as one that seeds test data.
     */
    database: (id: string) => PalaceDatabase;
  };
  /**
   * Modules that several scripts share, each a file of its own. The build writes the calls: plugin
   * code imports a module, and never names a chunk.
   */
  chunks: {
    define: (
      name: string,
      factory: (
        require: (name: string) => unknown,
        module: { exports: unknown },
        exports: unknown,
      ) => void,
    ) => void;
    /** The exports of a chunk, whose factory runs the first time. Throws when none of that name is defined. */
    require: (name: string) => unknown;
    has: (name: string) => boolean;
  };
  /**
   * Calls into Java: CrackBridge, a Nitro module, whose definition lists its methods. Unlike the rest
   * of Palace they are the object's own, so call them on `palace.native` and do not destructure them.
   */
  native: import('../../morphe-patches/extensions/inject/nitro/src/CrackBridge.nitro.ts').CrackBridge;
  metro: {
    modules: Map<number, unknown>;
    dependencies: Map<number, number[]>;
    onModuleFirstRequired: (id: number, callback: (id: number) => void) => PalaceUndo;
    onModuleInitialized: (
      id: number,
      callback: (exports: unknown, id: number) => void,
    ) => PalaceUndo;
    onAnyModuleInitialized: (callback: (exports: unknown, id: number) => void) => PalaceUndo;
  };
  modules: {
    lookupModule: (filter: PalaceFilter) => [unknown, number] | [];
    lookupModules: (filter: PalaceFilter) => [unknown, number][];
    waitForModules: (
      filter: PalaceFilter,
      callback: (exports: unknown, id: number) => void,
    ) => PalaceUndo;
    getModules: (
      filter: PalaceFilter,
      callback: (exports: unknown, id: number) => void,
      options?: { max?: number },
    ) => PalaceUndo;
    /** Runs the one uninitialized module that depends on all of `ids`, and returns it if the filter matches it. */
    loadDependent: (ids: number[], filter: PalaceFilter) => [unknown, number] | [];
    withProps: (...props: string[]) => PalaceFilter;
    withName: (name: string) => PalaceFilter;
  };
  patcher: {
    before: (
      parent: object,
      key: string,
      hook: (this: unknown, args: unknown[]) => unknown[] | void,
    ) => PalaceUndo;
    after: (
      parent: object,
      key: string,
      hook: (this: unknown, result: unknown, args: unknown[]) => unknown,
    ) => PalaceUndo;
    instead: (
      parent: object,
      key: string,
      hook: (this: unknown, args: unknown[], original: (...args: unknown[]) => unknown) => unknown,
    ) => PalaceUndo;
  };
  react: {
    /** Crack's React. Throws before the init stage. */
    readonly React: unknown;
    /** Crack's React Native. Each export loads on first use, so read them where they are used. */
    readonly ReactNative: unknown;
    onRunApplication: (callback: () => void) => PalaceUndo;
    replaceComponent: (name: string, Replacement: unknown) => PalaceUndo;
    /** Like replaceComponent, with a replacement made from the original, once per defining module. */
    wrapComponent: <Component>(
      name: string,
      wrap: (Original: Component) => Component,
    ) => PalaceUndo;
  };
  crack: {
    /** One of Crack's zustand stores, by export name. Throws until its module has loaded. */
    store: (name: string) => unknown;
  };
  /** Plugin screens in Crack's own navigator. Plugins built here use lib/screen.tsx's `defineScreen`. */
  screens: {
    /**
     * Adds a screen named `name`, "<plugin id>/<name>" by convention, to Crack's navigator. The
     * component gets React Navigation's `navigation` and `route`; `options` are the screen's
     * options. Throws on a name already registered. Returns the undo, which closes it if it is open.
     */
    register: (name: string, component: unknown, options?: Record<string, unknown>) => PalaceUndo;
    /** Pushes the screen on Crack's stack. Throws for a name that is not registered. */
    open: (name: string, params?: unknown) => void;
  };
}

declare const palace: Palace;

/**
 * What palace.native's definition needs of Nitro Modules' types. The package itself is installed only
 * where the bridge is built, in the Inject extension of crack/morphe-patches.
 */
declare module 'react-native-nitro-modules' {
  export interface HybridObject<
    Platforms extends { ios?: 'c++' | 'swift'; android?: 'c++' | 'kotlin' },
  > {
    readonly name: string;
    toString(): string;
    equals(other: HybridObject<Platforms>): boolean;
    dispose(): void;
  }
}
