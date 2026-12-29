// Puts a story chat's long-term memories (장기 기억) to use and rewrites its other memory, a port of the
// userscript Crack RE-Member:
//   - Memories the player picks, or those a message calls for by its words (recall.ts), go out with
//     the message through the chat plugin (carrier.ts).
//   - When Crack has summarized the chat, the player's own model writes the short-term, relationship,
//     and goal cards anew, for the player to look over or to be stored at once (summarizer.ts).
// Both are off until the player turns them on, for every story chat or for one. Character chats have
// neither long-term memories nor cards, and are left alone.
import { getAi } from '../../ai/src/api.ts';
import { getChat } from '../../chat/src/api.ts';
import { createCrackChat, nativeCrackRequest } from '../../lib/crack-chat.ts';
import { showToast } from '../../lib/crack.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { createSettingsStore } from '../../lib/settings.ts';
import { createCarrier } from './carrier.ts';
import { refreshMemoryScreen } from './memory.ts';
import { migrations } from './migrations.ts';
import { featuresOf, PLUGIN, readSettings } from './settings.ts';
import { createSummarizer } from './summarizer.ts';
import { turnKeyOf } from './turns.ts';
import { createScreens } from './ui.tsx';

palace.plugin({
  id: PLUGIN.id,
  name: PLUGIN.name,

  init({ db, logger, onCleanup }) {
    const ai = getAi();
    const chat = getChat();
    const request = nativeCrackRequest();
    const documents = pluginDocuments(db, migrations);
    const warn = (message: string) => logger.warn(message);
    const settings = createSettingsStore({
      documents,
      parse: readSettings,
      report: (message) => logger.error(message),
    });
    const screens = createScreens(() => ({ ai, chat, carrier, summarizer, settings }));

    const carrier = createCarrier({
      request,
      chat: createCrackChat(request),
      settings: settings.get,
      onSettings: settings.subscribe,
      openSettings: ({ chatId }) => screens.openRoom(chatId),
      notify: (message) => showToast(message, 'error'),
      warn,
    });
    const summarizer = createSummarizer({
      ai,
      request,
      documents,
      settings: settings.get,
      typed: (room, messageId, content) => chat.typed(room, messageId, content),
      hold: (room, until) => chat.hold(room, until),
      shown: refreshMemoryScreen,
      notify: showToast,
      warn,
    });
    onCleanup(() => summarizer.stopAll());

    onCleanup(screens.install());
    onCleanup(ai.registerFeatures(PLUGIN, () => featuresOf(settings.get(), screens.openShared)));
    onCleanup(chat.contribute(PLUGIN.id, carrier.contributor));
    onCleanup(
      chat.onEvent((event) => {
        const { room } = event;
        if (room.kind !== 'episode') {
          return;
        }
        if (event.kind === 'entered') {
          void settings.settled().then(() => carrier.follow(room.chatId));
        } else if (event.kind === 'leaving') {
          summarizer.left(room);
        } else if (event.kind === 'replied' && event.ok) {
          carrier.follow(room.chatId);
          if (event.data.isSummaryCreated === true) {
            void summarizer.updated(room, turnKeyOf(event.data));
          }
        }
      }),
    );
  },
});
