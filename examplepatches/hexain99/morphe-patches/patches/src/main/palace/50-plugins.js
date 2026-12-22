// palace.plugin: registers a plugin, the unit a feature is written as.
//
//   palace.plugin({
//     id: 'hello',
//     name: 'Hello',
//     init({ logger, options, plugin }) {
//       logger.log(`Hello from ${plugin.id}, configured with ${options.greeting}`);
//       return palace.react.replaceComponent('IapSheet', MyIapSheet);
//     },
//   });
//
// A plugin implements any of three stages. Each receives the same api object.
//
//   preInit  Right before Crack's entry module runs. Metro exists, React does not. For hooks that
//            must be in place before Crack's first module initializes.
//   init     Right after the entry module ran. React, React Native, and the modules Crack loads at
//            startup are initialized. Most plugins start here.
//   start    When React Native starts rendering the app.
//
// Return an undo function from a stage, or call api.onCleanup(undo) as each resource is acquired.
// A plugin stops when a stage throws or on
// palace.plugins.stop(id): its stop(api) runs, then its cleanups, newest first.
//
// api.options holds the values of palace.plugins.configure(id, options). A Morphe patch that embeds
// a plugin embeds a script next to it that makes that call with the patch's options.
//
// api.expose(value) offers `value` to other plugins, which get it from palace.plugins.use(id):
//
//   palace.plugin({ id: 'ai', init: ({ expose }) => expose({ generate }) });
//   palace.plugin({ id: 'notes', init: () => palace.plugins.use('ai').generate('...') });
//
// use(id) first runs the stages that plugin has not run yet, up to the one Crack's boot has reached,
// so a plugin gets what another exposes in the same stage whichever of them registered first. It
// returns undefined for a plugin that is not registered, has stopped, or exposes nothing.
//
// api.db is the plugin's own SQLite database, files/crack-inject/<id>/data.db, through Java:
//
//   await db.transaction(['CREATE TABLE IF NOT EXISTS notes (id INTEGER PRIMARY KEY, text TEXT)']);
//   await db.execute('INSERT INTO notes (text) VALUES (?)', ['hello']);   // resolves to the rows changed
//   const rows = await db.query('SELECT id, text FROM notes WHERE id > ?', [0]);   // [{ id, text }]
//   const values = await db.values('SELECT id, text FROM notes');                  // [[id, text]]
//   await db.transaction([['DELETE FROM notes'], ['INSERT INTO notes (text) VALUES (?)', ['again']]]);
//   await db.transaction((tx) => tx.values('SELECT count(*) FROM notes').then(([[count]]) =>
//     tx.execute('INSERT INTO notes (text) VALUES (?)', [`note ${count + 1}`])));
//
// transaction runs its statements all or none; a statement is a string or [sql, args]. Given a
// function, it opens a transaction, runs the function with `tx`, which has the same methods, and
// commits when the promise it returns resolves or rolls back when it rejects. A call through tx that
// fails dooms the transaction: it then rolls back, as SQLite on Android cannot undo part of one.
// Meanwhile the plugin's other calls wait, so never call `db` inside the function, only `tx`, and
// make no network calls there. One plugin's calls run one after another in the order it made them,
// also when one fails. Plugins built in
// crack/plugins reach it through Drizzle (lib/database.ts there).
//
// palace.plugins.database(id) is another plugin's database, on the same queue as that plugin's own
// api.db, so its calls wait for the plugin's calls and transactions. It is for development scripts,
// such as one that seeds test data; never call palace.native's database methods directly for that.
//
// palace.plugins.remove(id) stops a plugin and forgets it, so that a script run afterwards can
// register the ID again. It is for plugins that arrive while the app runs, such as a new version of
// one installed from a URL; palace.plugin itself ignores a second registration of an ID.
(function () {
  const palace = globalThis.palace;
  if (palace.plugin) return;

  const logger = palace.createLogger('Palace');

  const STAGES = ['preInit', 'init', 'start'];
  /** Crack's entry module, the last one its bundle requires. */
  const ENTRY_MODULE = 0;

  const plugins = new Map();
  /** Options configured before their plugin registered. */
  const earlyOptions = new Map();
  let stagesReached = 0;

  function describe(error) {
    return (error && error.stack) || String(error);
  }

  function ignore() {}

  /** Runs the tasks one after another, each when the one before has settled. */
  function serial() {
    let queue = Promise.resolve();
    return (task) => {
      const result = queue.then(task);
      queue = result.then(ignore, ignore);
      return result;
    };
  }

  /**
   * Each plugin's queue of database calls, by ID. A plugin that registers again, such as after the
   * plugin manager runs a newer build, keeps it, so its calls wait for a transaction its earlier
   * registration still has open.
   */
  const databaseQueues = new Map();

  /**
   * The plugin's database. Its calls run one after another in the order the plugin made them. While
   * a transaction is open, only calls through its `tx` run; the plugin's other calls wait for it.
   */
  function database(id, logger) {
    const g = globalThis;
    const valuesOf = (args) => (args || []).map((value) => (value === undefined ? null : value));
    const statementsOf = (statements) => statements.map((statement) => (typeof statement === 'string' ? { sql: statement, args: [] } : { sql: statement[0], args: valuesOf(statement[1]) }));

    /**
     * The database's methods on `run`, which runs a call to Java in its turn. `number` is that of the
     * transaction the calls are part of, which Java checks, or 0 outside one.
     */
    function methods(run, transaction, number) {
      const rows = (sql, args) => run(() => palace.native.dbQuery(id, sql, valuesOf(args), number));
      const execute = (statements) => run(() => palace.native.dbExecute(id, statements, number));
      return {
        query: (sql, args) =>
          rows(sql, args).then((result) =>
            result.rows.map((values) => {
              const row = {};
              result.columns.forEach((column, index) => (row[column] = values[index]));
              return row;
            }),
          ),
        values: (sql, args) => rows(sql, args).then((result) => result.rows),
        execute: (sql, args) => execute([{ sql, args: valuesOf(args) }]),
        transaction: (work) => (typeof work === 'function' ? transaction(work) : execute(statementsOf(work)).then(ignore)),
      };
    }

    function runTransaction(work, number) {
      const inside = serial();
      let open = true;
      const tx = methods(
        (call) => (open ? inside(call) : Promise.reject(new Error('The transaction has ended'))),
        () => Promise.reject(new Error('Transactions do not nest')),
        number,
      );
      // A transaction that stays open holds up every other call of the plugin, such as a call on
      // the plugin's db made from inside it, which waits forever.
      const timer = typeof g.setTimeout === 'function' ? g.setTimeout(() => logger.warn('A database transaction has been open for 5 seconds; the plugin\'s other database calls wait for it'), 5000) : null;
      /** Waits for the calls made through tx, then ends with `call`. */
      function end(call) {
        // Closed now, so a call made after the work ended cannot queue behind the end and run
        // outside the transaction; the calls already queued run first.
        open = false;
        return inside(() => {
          if (timer != null) g.clearTimeout(timer);
          return call();
        });
      }
      return Promise.resolve()
        .then(() => work(tx))
        .then(
          (result) => end(() => palace.native.dbCommit(id, number)).then(() => result),
          (error) =>
            end(() => palace.native.dbRollback(id, number)).then(
              () => Promise.reject(error),
              () => Promise.reject(error),
            ),
        );
    }

    if (!databaseQueues.has(id)) databaseQueues.set(id, serial());
    const outside = databaseQueues.get(id);
    return methods(
      (call) => outside(call),
      (work) => outside(() => palace.native.dbBegin(id).then((number) => runTransaction(work, number))),
      0,
    );
  }

  function runCleanup(record, undo) {
    try {
      undo();
    } catch (e) {
      record.api.logger.error(`Cleanup failed: ${describe(e)}`);
    }
  }

  function stop(record) {
    if (record.stopped) return;
    record.stopped = true;
    record.exposed = undefined;

    if (typeof record.definition.stop === 'function') runCleanup(record, () => record.definition.stop(record.api));
    while (record.cleanups.length) runCleanup(record, record.cleanups.pop());
    logger.log(`Plugin ${record.api.plugin.id} stopped`);
  }

  /** Runs the stages the plugin has not run yet, up to the one Crack's boot has reached. */
  function catchUp(record) {
    while (record.stagesRun < stagesReached) {
      // Counted before it runs, so a stage that asks for this plugin again does not run it twice.
      record.stagesRun++;
      runStage(record, STAGES[record.stagesRun - 1]);
    }
  }

  function runStage(record, stage) {
    if (record.stopped || typeof record.definition[stage] !== 'function') return;
    try {
      const undo = record.definition[stage](record.api);
      if (typeof undo === 'function') record.api.onCleanup(undo);
      logger.log(`Plugin ${record.api.plugin.id} ran ${stage}`);
    } catch (e) {
      // Undo what the plugin did so far, so Crack runs unmodified instead of half modified.
      record.api.logger.error(`${stage} failed: ${describe(e)}`);
      stop(record);
    }
  }

  function reach(stageIndex) {
    if (stagesReached > stageIndex) return;
    stagesReached = stageIndex + 1;
    plugins.forEach(catchUp);
  }

  palace.plugin = function (definition) {
    const id = definition && definition.id;
    if (typeof id !== 'string' || !id) throw new TypeError('palace.plugin: a plugin needs an id');
    // The loader runs every script again when React Native loads another bundle into this runtime.
    if (plugins.has(id)) return;

    const pluginLogger = palace.createLogger(`Palace:${id}`);
    const record = {
      definition,
      stopped: false,
      stagesRun: 0,
      exposed: undefined,
      cleanups: [],
      api: {
        plugin: { id, name: definition.name || id },
        options: Object.assign({}, earlyOptions.get(id)),
        logger: pluginLogger,
        db: database(id, pluginLogger),
        onCleanup(undo) {
          if (record.stopped) runCleanup(record, undo);
          else record.cleanups.push(undo);
        },
        expose(value) {
          if (!record.stopped) record.exposed = value;
        },
      },
    };
    earlyOptions.delete(id);
    plugins.set(id, record);

    // A plugin registered late catches up on the stages it missed.
    catchUp(record);
  };

  palace.plugins = {
    /** Sets options on a plugin, registered or not. Call it before the plugin's first stage reads them. */
    configure(id, options) {
      const record = plugins.get(id);
      if (record) Object.assign(record.api.options, options);
      else earlyOptions.set(id, Object.assign({}, earlyOptions.get(id), options));
    },

    stop(id) {
      const record = plugins.get(id);
      if (record) stop(record);
    },

    /** Stops the plugin and forgets it, so its ID can register again. */
    remove(id) {
      const record = plugins.get(id);
      if (!record) return;
      stop(record);
      plugins.delete(id);
    },

    /** What the plugin exposed, after running the stages it is due. Undefined when it exposes nothing. */
    use(id) {
      const record = plugins.get(id);
      if (!record) return undefined;
      catchUp(record);
      return record.exposed;
    },

    /**
     * The database of the plugin `id`, registered or not, with the same queue as its api.db: calls
     * wait for the plugin's own, and its transactions. For development scripts, such as one that
     * seeds test data. A palace.native database call skips that queue and rolls back a
     * transaction the plugin has open.
     */
    database(id) {
      return database(id, palace.createLogger(`Palace:${id}`));
    },

    /** Every registered plugin as { id, name, stopped }. */
    list() {
      const list = [];
      plugins.forEach((record) => list.push(Object.assign({ stopped: record.stopped }, record.api.plugin)));
      return list;
    },
  };

  palace.metro.onModuleFirstRequired(ENTRY_MODULE, () => reach(0));
  palace.metro.onModuleInitialized(ENTRY_MODULE, () => reach(1));
  palace.react.onRunApplication(() => reach(2));
})();
