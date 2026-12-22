// The Palace plugin: a memory plugin a player chooses per chat, in place of the lore injector, or
// that every chat uses in an app without the lore injector. It holds the choice and the room's view of authored rules, and shows above the chat's input what the
// draft would be reminded of. A chat that also allowed it sends its messages with those reminders
// and edits them out once the reply has started.
import { createApp } from './app.ts';
import { watchEdits } from './hook/edit.ts';
import { watchSocket } from './hook/socket.ts';
import { crackChat } from './platform/crack.ts';
import { nativeEncoder } from './platform/encoder.ts';
import { cloudEncoder, PLUGIN } from './embed/cloud.ts';
import { crackHistory } from './platform/history.ts';
import { keepRunning } from '../../lib/background.ts';
import { nativeUserFiles } from '../../lib/user-files.ts';
import { nativeBinary } from '../../lib/binary.ts';
import { installComposerUi } from './ui/composer.tsx';
import { installSettingsUi } from './ui/entry.tsx';
import { aiFeatures } from './ui/screens.tsx';
import { installMessageUi } from './ui/message.tsx';
import { type Ai, useAi } from '../../ai/src/api.ts';
import { showToast } from '../../lib/crack.ts';
import { errorMessage } from '../../lib/util.ts';

palace.plugin({
  id: 'hyperthymesia',
  name: 'Hyperthymesia',

  init({ onCleanup, db, expose, logger, options }) {
    const warn = (message: string) => logger.warn(message);
    const chat = crackChat();
    let ai: Ai | undefined;
    try {
      ai = useAi();
    } catch {
      logger.warn('The ai plugin is not in the app, so nothing is learned from chats');
    }
    // Every embedded plugin registers before Crack's bundle runs, so one missing now is not in the app.
    const everyRoom = !palace.plugins.list().some((plugin) => plugin.id === 'lore-injector');
    const binary = nativeBinary();
    const app = createApp(db, warn, {
      everyRoom,
      reader: chat,
      edit: (chatId, messageId, text) => chat.edit(chatId, messageId, text),
      show: (messageId, content) => chat.show(messageId, content),
      alert: (message) => showToast(message, 'error'),
      ai,
      agent: ai?.agent,
      history: crackHistory(),
      notice: { keepRunning, title: chat.title, link: chat.link },
      encoder: nativeEncoder(),
      sha256: binary.sha256Sync,
      cloud: ai && cloudEncoder(ai),
      packsUrl: options.encoderPacksUrl,
      files: { userFiles: nativeUserFiles(), binary },
      log: (message) => logger.log(message),
    });
    expose(app.shared);
    onCleanup(() => app.stop());
    const unwatch = watchSocket({
      onSend(chatId, message) {
        if (app.choices.owner(chatId) === 'hyperthymesia') app.sessions.sent(chatId);
        app.continuity?.sent(chatId, message);
        return app.delivery.outgoing(chatId, message);
      },
      onRefused: (chatId) => app.delivery.refused(chatId),
      onStored: (chatId, messageId, content) => app.delivery.stored(chatId, messageId, content),
      onReroll(chatId) {
        app.continuity?.rerolled(chatId);
        return app.delivery.reroll(chatId);
      },
      onRerolled: (chatId, accepted) => app.delivery.rerolled(chatId, accepted),
      onAutoPlay: (chatId) => app.delivery.autoPlay(chatId),
      onAutoPlayed: (chatId, accepted) => app.delivery.autoPlayed(chatId, accepted),
      onChunk: (chatId) => app.delivery.chunk(chatId),
      onReply(chatId, summarized, reply) {
        if (reply) app.continuity?.replied(chatId, reply.id, reply.content);
        app.delivery.replied(chatId);
        app.sessions.replied(chatId, summarized);
        void app.learner.wake(chatId);
      },
      warn,
    });
    onCleanup(unwatch);
    const unwatchEdits = watchEdits({
      onEdited(chatId, messageId, content) {
        app.delivery.edited(chatId, messageId, content);
        app.sessions.rewritten(chatId);
        app.continuity?.edited(chatId, messageId);
        void app.learner.edited(chatId, messageId, content);
      },
      onDeleted(chatId, messageId) {
        app.sessions.rewritten(chatId);
        void app.learner.deleted(chatId, messageId);
      },
      warn,
    });
    onCleanup(unwatchEdits);
    onCleanup(installSettingsUi(app));
    if (ai) onCleanup(ai.registerFeatures(PLUGIN, () => aiFeatures(app)));
    onCleanup(installComposerUi(app));
    onCleanup(installMessageUi(app));
    app.ready.catch((error: unknown) =>
      logger.error(`Cannot open the database: ${errorMessage(error)}`),
    );
  },
});
