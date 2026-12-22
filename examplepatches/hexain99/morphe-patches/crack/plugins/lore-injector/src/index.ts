// The Palace plugin: the lore injector on the plugin's database, network, and Crack's own API.
import { useAi } from '../../ai/src/api.ts';
import { createApp } from './app.ts';
import { useRoomChoice } from '../../hyperthymesia/src/api.ts';
import { installSendHook } from './hook/send.ts';
import { featuresOf } from './providers/features.ts';
import { PLUGIN } from './providers/generate.ts';
import { nativeCrackRequest, nativeShowMessage } from './platform/crack.ts';
import { keepRunning } from '../../lib/background.ts';
import { nativeBinary } from '../../lib/binary.ts';
import { nativeUserFiles } from '../../lib/user-files.ts';
import { showToast } from '../../lib/crack.ts';
import { native } from '../../lib/react.ts';
import { installSettingsUi } from './ui/entry.tsx';
import { installInputLock } from './ui/input-lock.tsx';
import { errorMessage } from '../../lib/util.ts';

palace.plugin({
  id: 'lore-injector',
  name: 'Lore injector',

  init({ onCleanup, db, logger }) {
    const ai = useAi();
    const app = createApp({
      db,
      binary: nativeBinary(),
      fetch,
      ai,
      rooms: useRoomChoice(),
      crack: nativeCrackRequest(),
      warn: (message) => logger.warn(message),
      showMessage: nativeShowMessage(),
      notify: showToast,
      keepRunning,
      userFiles: nativeUserFiles(),
      watchAppState(listener) {
        const subscription = native().AppState.addEventListener('change', (state) =>
          listener(state === 'active'),
        );
        return () => subscription.remove();
      },
    });
    onCleanup(() => {
      app.stop().catch((error) => logger.error(`Cannot save on stop: ${errorMessage(error)}`));
    });
    onCleanup(ai.registerFeatures(PLUGIN, () => featuresOf(app.store.settings.config, ai.resolve)));
    onCleanup(installSendHook(app.hook));
    onCleanup(installInputLock(app));
    onCleanup(installSettingsUi(app));
    app.ready.then(
      () =>
        logger.log(
          `Loaded ${app.store.db.entries.all().length} lore entries in ${app.store.db.packs.all().length} packs`,
        ),
      (error) => logger.error(`Cannot load the stored data: ${errorMessage(error)}`),
    );
  },
});
