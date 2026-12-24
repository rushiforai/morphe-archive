// Fills in the footer of a story chat's reply when the length limit cut it off (fill.ts), with a
// decision model and a text model of the ai plugin's connections. Off in every story chat until the
// user turns it on for that chat, with the switch in the chat's settings screen; the models are
// chosen in the app's settings. Character chats are left alone.
//
// A story chat learns that a reply is finished from Socket.IO's "characterMessageGenerated", whose
// data is the stored message (module 8038; a character chat's is module 7004). Only a
// reply Crack itself marks as cut off, with isContinuallyGeneratable, is looked at: the flag its
// "이어서 생성" button needs (module 8182), though Crack hides the button of a reply that a story
// event's direction message follows. A story event's own messages, of kind "eventDirection" and
// "eventEntry", come with "storyEventEntered" instead and are never taken for a reply. Socket.IO
// hands each event from the server to Socket.prototype.emitEvent as one list. A character chat's
// socket gets the same event in a namespace that names characters, and is skipped. The reply is
// stored with Crack's API client and shown through react-query's cache, as the lore injector stores
// a corrected reply.
import { getAi } from '../../ai/src/api.ts';
import { isEventMessage } from '../../lib/crack-chat.ts';
import { showToast } from '../../lib/crack.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { errorMessage, isRecord } from '../../lib/util.ts';
import {
  createCrackChat,
  nativeCrackRequest,
  nativeShowMessage,
  toMessage,
} from '../../lib/crack-chat.ts';
import { createFiller, featuresOf, PLUGIN, readSettings } from './fill.ts';
import type { Settings } from './fill.ts';
import { migrations } from './migrations.ts';
import { installSettingsUi } from './ui.tsx';

const REPLY_FINISHED = 'characterMessageGenerated';

const chatIdOf = (value: unknown): string | null =>
  isRecord(value) && typeof value.chatId === 'string' && value.chatId ? value.chatId : null;

palace.plugin({
  id: 'footer-fill',
  name: 'Footer fill',

  init({ onCleanup, db, logger }) {
    const ai = getAi();
    const documents = pluginDocuments(db, migrations);
    let settings: Settings = readSettings({});
    let writing: Promise<unknown> = Promise.resolve();
    void documents
      .read('settings')
      .then((text) => {
        if (text != null) {
          settings = readSettings(JSON.parse(text));
        }
      })
      .catch((error: unknown) => logger.error(`Cannot read the settings: ${errorMessage(error)}`));

    const show = nativeShowMessage();
    const filler = createFiller({
      ai,
      chat: createCrackChat(nativeCrackRequest()),
      show: (chatId, messageId, content) => void show(chatId, messageId, content),
      settings: () => settings,
      warn: (message) => logger.warn(message),
      notify: (message) => showToast(message, 'ok'),
    });

    const settingsUi = installSettingsUi(ai, filler, {
      get: () => settings,
      set(change) {
        settings = readSettings({ ...settings, ...change });
        const text = JSON.stringify(settings);
        writing = writing
          .then(() => documents.write('settings', text))
          .catch((error: unknown) =>
            logger.error(`Cannot save the settings: ${errorMessage(error)}`),
          );
      },
    });
    onCleanup(settingsUi.remove);
    onCleanup(ai.registerFeatures(PLUGIN, () => featuresOf(settings, settingsUi.open)));

    let hooked = false;
    return palace.modules.getModules(
      palace.modules.withProps('io', 'Manager', 'Socket'),
      (exports) => {
        const Socket: unknown =
          isRecord(exports) || typeof exports === 'function'
            ? 'Socket' in exports && exports.Socket
            : undefined;
        const prototype: unknown = typeof Socket === 'function' ? Socket.prototype : undefined;
        if (hooked || !isRecord(prototype) || typeof prototype.emitEvent !== 'function') {
          return;
        }
        const unhookReceived = palace.patcher.before(
          prototype,
          'emitEvent',
          function (this: unknown, args) {
            const [event, payload] = Array.isArray(args[0]) ? (args[0] as Array<unknown>) : [];
            if (event !== REPLY_FINISHED || !isRecord(payload) || !isRecord(payload.data)) {
              return;
            }
            if (payload.result != null && payload.result !== 'success') {
              return;
            }
            if (payload.data.isContinuallyGeneratable !== true) {
              return;
            }
            if (isEventMessage({ kind: String(payload.data.kind) })) {
              return;
            }
            if (isRecord(this) && typeof this.nsp === 'string' && /character/i.test(this.nsp)) {
              return;
            }
            try {
              const reply = toMessage(payload.data);
              const chatId = chatIdOf(payload.data);
              if (reply && chatId) {
                filler.onReply(chatId, reply);
              }
            } catch (error) {
              logger.warn(`Handling a finished reply failed: ${errorMessage(error)}`);
            }
          },
        );
        onCleanup(unhookReceived);
        hooked = true;
      },
    );
  },
});
