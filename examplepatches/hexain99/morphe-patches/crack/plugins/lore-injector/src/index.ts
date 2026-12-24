// The Palace plugin: the lore injector on the plugin's database, network, and Crack's own API.
import { getAi } from '../../ai/src/api.ts';
import { createApp } from './app.ts';
import { getChat } from '../../chat/src/api.ts';
import { featuresOf } from './providers/features.ts';
import { PLUGIN } from './providers/generate.ts';
import { nativeCrackRequest, nativeShowMessage, toMessage } from '../../lib/crack-chat.ts';
import { keepRunning } from '../../lib/background.ts';
import { nativeBinary } from '../../lib/binary.ts';
import { nativeUserFiles } from '../../lib/user-files.ts';
import { showToast } from '../../lib/crack.ts';
import { native } from '../../lib/react.ts';
import { installSettingsUi } from './ui/entry.tsx';
import { openSettings, UI_TITLE } from './ui/host.tsx';
import { installInputLock } from './ui/input-lock.tsx';
import { errorMessage } from '../../lib/util.ts';

palace.plugin({
  id: 'lore-injector',
  name: 'Lore injector',

  init({ onCleanup, db, logger }) {
    const ai = getAi();
    const chat = getChat();
    const app = createApp({
      db,
      binary: nativeBinary(),
      fetch,
      ai,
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
      app
        .stop()
        .catch((error: unknown) => logger.error(`Cannot save on stop: ${errorMessage(error)}`));
    });
    onCleanup(ai.registerFeatures(PLUGIN, () => featuresOf(app.store.settings.config, ai.resolve)));
    onCleanup(
      chat.onEvent((event) => {
        if (event.kind === 'entered') {
          return app.hook.onEnterChat(event.room);
        }
        if (event.kind === 'staged') {
          return app.hook.onScene(event.room);
        }
        if (event.kind !== 'replied' || !event.ok) {
          return;
        }
        const reply = toMessage(event.data);
        if (reply) {
          app.hook.onReply(event.room, reply);
        }
      }),
    );
    onCleanup(
      chat.contribute('lore-injector', {
        name: UI_TITLE,
        openSettings: (room) => openSettings(app, room),
        ...app.contribution,
      }),
    );
    onCleanup(installInputLock(app));
    onCleanup(installSettingsUi(app));
    app.ready.then(
      () =>
        logger.log(
          `Loaded ${app.store.db.entries.all().length} lore entries in ${app.store.db.packs.all().length} packs`,
        ),
      (error: unknown) => logger.error(`Cannot load the stored data: ${errorMessage(error)}`),
    );
  },
});
