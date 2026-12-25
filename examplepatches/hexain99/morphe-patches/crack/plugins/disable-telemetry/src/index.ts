// Stops Crack's JavaScript from sending analytics events and crash reports.
//
// In Crack:
//   - Analytics (module 1729) fans every event out to Firebase Analytics, Mixpanel, Salut
//     (event-gateway.wrtn.ai), and Airbridge. setupAnalytics passes those four adapters to its init.
//   - Mixpanel (module 1814) is also created and initialized on its own, for its device ID.
//   - Salut's client (module 6560) also takes events that web pages in Crack's WebViews post to it.
//   - SentryLogger (module 1708) starts Sentry, the only place Crack calls Sentry.init.
//   - clickTrackingLink (module 6782) hands an Airbridge link tapped in a feed post to the Airbridge
//     SDK's click, which reports the click before opening the link. When the SDK cannot take the
//     link, it calls the function it was given instead, which opens the link itself.
//
// Each hook lands on the module that defines the class or function, found by its export name.
// Crack keeps working: Analytics runs with no adapters, Mixpanel still hands out its device ID,
// Sentry's calls go to an SDK that was never started, so they do nothing, and a tapped Airbridge link
// opens like any other link.
//
// The "Disable telemetry" patch also turns off what native code sends before JavaScript starts.
import type { Mixpanel } from 'mixpanel-react-native';
import { defines } from '../../lib/modules.ts';
import { isFunction, isRecord } from '../../lib/util.ts';

/** Crack's own analytics, which hands each event to its adapters. */
interface Analytics {
  init(options?: object): void;
}

interface SentryLogger {
  init(): void;
}

palace.plugin({
  id: 'disable-telemetry',
  name: 'Disable telemetry',

  // Before Crack's first module runs, so each hook is in place when its module initializes.
  preInit({ onCleanup, logger }) {
    const { getModules } = palace.modules;
    const { before, instead } = palace.patcher;

    /** Calls patch(prototype) on the class exported as `name` that has the given methods. */
    function patchClass<Instance extends object>(
      name: string,
      methods: Array<string>,
      patch: (prototype: Instance) => PalaceUndo,
    ) {
      const isClass = (value: unknown) => {
        const prototype: unknown = typeof value === 'function' ? value.prototype : undefined;
        return (
          isRecord(prototype) && methods.every((method) => typeof prototype[method] === 'function')
        );
      };
      onCleanup(
        getModules(
          defines<Record<string, { prototype: Instance }>>({ [name]: isClass }),
          (exports, id) => {
            onCleanup(patch(exports[name].prototype));
            logger.log(`Disabled ${name} in module ${id}`);
          },
          { max: 1 },
        ),
      );
    }

    patchClass<Analytics>('Analytics', ['init', 'track', 'forAdapters'], (prototype) =>
      before(prototype, 'init', ([options]): [object] => [
        Object.assign({}, options, { adapters: [] }),
      ]),
    );

    // Opted out, the Mixpanel SDK drops every event, automatic ones included. Opting out again after
    // init also overrides an opt-in that an earlier, unpatched run saved on the device.
    patchClass<Mixpanel>('Mixpanel', ['init', 'optOutTracking', 'track'], (prototype) =>
      instead(prototype, 'init', function ([, ...rest], original) {
        const optOutTrackingDefault = true;
        return Promise.resolve(original(optOutTrackingDefault, ...rest)).then(() =>
          this.optOutTracking(),
        );
      }),
    );

    patchClass<SentryLogger>('SentryLogger', ['init', 'addFeatureFlag', 'login'], (prototype) =>
      instead(prototype, 'init', () => {}),
    );

    const SALUT_FUNCTIONS = ['init', 'logEvent', 'setUserProfile', 'removeUserProfile'] as const;
    onCleanup(
      getModules(
        defines<Record<(typeof SALUT_FUNCTIONS)[number], () => void>>({
          client: (value) => value != null,
          __matchesKey: isFunction,
          ...Object.fromEntries(SALUT_FUNCTIONS.map((name) => [name, isFunction])),
        }),
        (exports, id) => {
          for (const name of SALUT_FUNCTIONS) {
            onCleanup(instead(exports, name, () => undefined));
          }
          logger.log(`Disabled Salut in module ${id}`);
        },
        { max: 1 },
      ),
    );

    onCleanup(
      getModules(
        defines<{ clickTrackingLink: (link: string, open: () => void) => void }>({
          clickTrackingLink: isFunction,
        }),
        (exports, id) => {
          onCleanup(instead(exports, 'clickTrackingLink', ([, open]) => open()));
          logger.log(`Disabled clickTrackingLink in module ${id}`);
        },
        { max: 1 },
      ),
    );
  },
});
