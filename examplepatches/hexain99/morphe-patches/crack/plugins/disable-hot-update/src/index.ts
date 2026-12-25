// Stops Crack from downloading JavaScript updates over the air, except the last-known-good bundle
// when the "Pin last-known-good bundle" patch names one.
//
// Crack ships hot-updater (@hot-updater/react-native). Its HotUpdaterProvider (module 1703)
// asks hot-updater.wrtn.ai for a new bundle when the app starts and every five minutes, downloads it,
// and for a forced update shows a blocking screen and reloads into it. A bundle built for a newer
// Crack can break the patches, which were written against the bundle in the APK.
//
// Every check goes through the HotUpdater client's checkForUpdate (module 1157), found by its export
// name. It now answers without asking the server:
//
// - With no pinned bundle (the "Disable hot updates" patch alone), that no update exists, so the
//   provider stays idle and downloads nothing. The native side launches the bundle in the APK.
// - With a pinned bundle (the options bundleId, fileUrl, and fileHash), that the pinned bundle is a
//   forced update whenever Crack runs any other bundle. The provider then shows Crack's own update
//   screen, has hot-updater download and check the archive, and reloads into it. The provider skips a
//   bundle that crashed at launch, which hot-updater rolled back, so a bad bundle is not tried twice.
//
// updateBundle downloads nothing but the pinned bundle, in case anything calls it directly.
//
// It also stops the forced update from Google Play. MinVersionControlProvider (module 11286) wraps the
// app, watches the minimum version in Crack's Firestore, and covers everything with a screen that only
// opens the store when the app is older. Its module's export checkStoreForceUpdateRequired has
// HotUpdaterProvider skip a forced hot update, which the pinned bundle is, while that screen is due.
// Its other export, checkForceUpdateAtBoot, reads the same minimum at launch and hands the provider
// the answer as isBlockedAtBoot; with the provider replaced, nothing uses it.
import type { HotUpdater } from '@hot-updater/react-native';
import { defines } from '../../lib/modules.ts';
import { isFunction, isRecord } from '../../lib/util.ts';

const METHODS = ['checkForUpdate', 'updateBundle', 'getBundleId', 'reload'];

const isHotUpdater = (value: unknown) =>
  isRecord(value) && METHODS.every((method) => typeof value[method] === 'function');

palace.plugin({
  id: 'disable-hot-update',
  name: 'Disable hot updates',

  // Before Crack's first module runs, so the hook is in place before the provider mounts.
  preInit({ onCleanup, logger, options }) {
    const { instead } = palace.patcher;
    const { bundleId, fileUrl, fileHash } = options;
    // What hot-updater's updateBundle takes. The pinned bundle may be older than the running one,
    // which hot-updater otherwise refuses.
    const pinned = bundleId
      ? {
          bundleId,
          fileUrl,
          fileHash,
          status: 'UPDATE' as const,
          shouldSkipCurrentBundleIdCheck: true,
        }
      : null;

    onCleanup(
      palace.modules.getModules(
        defines<{ HotUpdater: typeof HotUpdater }>({ HotUpdater: isHotUpdater }),
        ({ HotUpdater: client }, id) => {
          onCleanup(
            instead(client, 'checkForUpdate', () => {
              if (!pinned || client.getBundleId() === pinned.bundleId) {
                return Promise.resolve(null);
              }
              // The answer of hot-updater's server, with the updateBundle its client adds.
              return Promise.resolve({
                id: pinned.bundleId,
                status: pinned.status,
                shouldForceUpdate: true,
                message: null,
                fileUrl: pinned.fileUrl,
                fileHash: pinned.fileHash,
                updateBundle: () => client.updateBundle(pinned),
              });
            }),
          );
          onCleanup(
            instead(client, 'updateBundle', (args, original) =>
              pinned && args[0] === pinned ? original(...args) : Promise.resolve(false),
            ),
          );
          logger.log(
            pinned
              ? `Pinned bundle ${pinned.bundleId} in module ${id}; running ${client.getBundleId()}`
              : `Disabled hot updates in module ${id}`,
          );
        },
        { max: 1 },
      ),
    );

    onCleanup(
      palace.react.replaceComponent(
        'MinVersionControlProvider',
        ({ children }: { children?: unknown }) => children,
      ),
    );
    onCleanup(
      palace.modules.getModules(
        defines<{ checkStoreForceUpdateRequired: () => Promise<boolean> }>({
          checkStoreForceUpdateRequired: isFunction,
        }),
        (exports, id) => {
          onCleanup(
            instead(exports, 'checkStoreForceUpdateRequired', () => Promise.resolve(false)),
          );
          logger.log(`Disabled forced store updates in module ${id}`);
        },
        { max: 1 },
      ),
    );
  },
});
