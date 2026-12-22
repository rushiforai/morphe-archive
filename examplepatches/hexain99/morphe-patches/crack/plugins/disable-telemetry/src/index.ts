// Stops Crack's JavaScript from sending analytics events and crash reports.
//
// In Crack 2.2.12:
//   - Analytics (module 1729) fans every event out to Firebase Analytics, Mixpanel, Salut
//     (event-gateway.wrtn.ai), and Airbridge. setupAnalytics passes those four adapters to its init.
//   - Mixpanel (module 1814) is also created and initialized on its own, for its device ID.
//   - Salut's client (module 6578) also takes events that web pages in Crack's WebViews post to it.
//   - SentryLogger (module 1708) starts Sentry, the only place Crack calls Sentry.init.
//
// Each hook lands on the module that defines the class or function, found by its export name.
// Crack keeps working: Analytics runs with no adapters, Mixpanel still hands out its device ID, and
// Sentry's calls go to an SDK that was never started, so they do nothing.
//
// The "Disable telemetry" patch also turns off what native code sends before JavaScript starts.
import { ownExport, ownFunction } from '../../lib/modules.ts';

function hasMethods(
  value: unknown,
  methods: string[],
): value is Record<string, (...args: unknown[]) => unknown> {
  if (value == null || typeof value !== 'object') return false;
  const object = value as Record<string, unknown>;
  return methods.every((method) => typeof object[method] === 'function');
}

/** The prototype of a class, or undefined when `value` is not a class. */
function prototypeOf(value: unknown): unknown {
  return typeof value === 'function' ? (value as { prototype: unknown }).prototype : undefined;
}

palace.plugin({
  id: 'disable-telemetry',
  name: 'Disable telemetry',

  // Before Crack's first module runs, so each hook is in place when its module initializes.
  preInit({ onCleanup, logger }) {
    const { getModules } = palace.modules;
    const { before, instead } = palace.patcher;

    /** Calls patch(prototype) on the class exported as `name` that has the given methods. */
    function patchClass(name: string, methods: string[], patch: (prototype: object) => PalaceUndo) {
      onCleanup(
        getModules(
          (exports) => hasMethods(prototypeOf(ownExport(exports, name)), methods),
          (exports, id) => {
            onCleanup(patch(prototypeOf(ownExport(exports, name)) as object));
            logger.log(`Disabled ${name} in module ${id}`);
          },
          { max: 1 },
        ),
      );
    }

    patchClass('Analytics', ['init', 'track', 'forAdapters'], (prototype) =>
      before(prototype, 'init', (args) => [Object.assign({}, args[0], { adapters: [] })]),
    );

    // Opted out, the Mixpanel SDK drops every event, automatic ones included. Opting out again after
    // init also overrides an opt-in that an earlier, unpatched run saved on the device.
    patchClass('Mixpanel', ['init', 'optOutTracking', 'track'], (prototype) =>
      instead(prototype, 'init', function (this: unknown, args, original) {
        const mixpanel = this as { optOutTracking(): void };
        const optOutTrackingDefault = true;
        return Promise.resolve(original(optOutTrackingDefault, ...args.slice(1))).then(() =>
          mixpanel.optOutTracking(),
        );
      }),
    );

    patchClass('SentryLogger', ['init', 'addFeatureFlag', 'login'], (prototype) =>
      instead(prototype, 'init', () => {}),
    );

    const SALUT_FUNCTIONS = ['init', 'logEvent', 'setUserProfile', 'removeUserProfile'];
    onCleanup(
      getModules(
        (exports) =>
          ownExport(exports, 'client') != null &&
          SALUT_FUNCTIONS.concat('__matchesKey').every((name) => !!ownFunction(exports, name)),
        (exports, id) => {
          for (const name of SALUT_FUNCTIONS)
            onCleanup(instead(exports as object, name, () => undefined));
          logger.log(`Disabled Salut in module ${id}`);
        },
        { max: 1 },
      ),
    );
  },
});
