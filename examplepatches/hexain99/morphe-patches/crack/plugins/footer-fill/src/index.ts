// Fills in the footer of a story chat's reply when the length limit cut it off (fill.ts), with a
// decision model and a text model of the ai plugin's connections. Off in every story chat until the
// user turns it on for that chat, with the switch in the chat's settings screen; the models are
// chosen in the app's settings. Character chats are left alone.
//
// The chat plugin tells when a reply is finished, with the stored message as Crack sent it. Only a
// reply Crack itself marks as cut off, with isContinuallyGeneratable, is looked at: the flag its
// "이어서 생성" button needs (module 8178), though Crack hides the button of a reply that a story
// event's direction message follows. A story event's own messages, of kind "eventDirection" and
// "eventEntry", are never taken for a reply. The reply is stored with Crack's API client and shown
// through react-query's cache, as the lore injector stores a corrected reply.
import { getAi } from '../../ai/src/api.ts';
import { getChat } from '../../chat/src/api.ts';
import { isEventMessage } from '../../lib/crack-chat.ts';
import { showToast } from '../../lib/crack.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { createSettingsStore } from '../../lib/settings.ts';
import {
  createCrackChat,
  nativeCrackRequest,
  nativeShowMessage,
  toMessage,
} from '../../lib/crack-chat.ts';
import { createFiller, featuresOf, PLUGIN, readSettings } from './fill.ts';
import { migrations } from './migrations.ts';
import { installSettingsUi } from './ui.tsx';

palace.plugin({
  id: 'footer-fill',
  name: 'Footer fill',

  init({ onCleanup, db, logger }) {
    const ai = getAi();
    const settings = createSettingsStore({
      documents: pluginDocuments(db, migrations),
      parse: readSettings,
      report: (message) => logger.error(message),
    });

    const show = nativeShowMessage();
    const filler = createFiller({
      ai,
      chat: createCrackChat(nativeCrackRequest()),
      show: (chatId, messageId, content) => void show(chatId, messageId, content),
      settings: settings.get,
      warn: (message) => logger.warn(message),
      notify: (message) => showToast(message, 'ok'),
    });

    const settingsUi = installSettingsUi(ai, filler, settings);
    onCleanup(settingsUi.remove);
    onCleanup(ai.registerFeatures(PLUGIN, () => featuresOf(settings.get(), settingsUi.open)));

    onCleanup(
      getChat().onEvent((event) => {
        if (
          event.kind !== 'replied' ||
          !event.ok ||
          event.room.kind === 'character' ||
          event.data.isContinuallyGeneratable !== true
        ) {
          return;
        }
        const reply = toMessage(event.data);
        if (reply && !isEventMessage(reply)) {
          filler.onReply(event.room.chatId, reply);
        }
      }),
    );
  },
});
