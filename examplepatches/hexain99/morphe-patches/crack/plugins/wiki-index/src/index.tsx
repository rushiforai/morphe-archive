// A port of the userscript "Crack Wiki Index" (1.2.1.1): gives the story's AI the parts of the
// story's own wiki (오리지널 위키) that fit the message the player sends, or all of it.
//
// The text goes where the userscript puts it: after the text of the chat's last reply, on Crack's
// server, just before the message leaves, and out again once the story starts its reply. A reply takes
// 8,000 characters where a message takes 2,000, which the other plugins' blocks share. So this
// adds nothing to the message itself. The message waits until the chat plugin has had the reply hold
// the text (injector.ts), which the chat plugin records and takes out like a block of a message.
import { getChat } from '../../chat/src/api.ts';
import type { ScreenRoute } from '../../lib/chat-screen.ts';
import { nativeCrackRequest } from '../../lib/crack-chat.ts';
import { showToast } from '../../lib/crack.ts';
import { openDatabase } from '../../lib/database.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { h, useEffect } from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';
import { hasNote } from '../../lib/reply-notes.ts';
import { createSettingsStore } from '../../lib/settings.ts';
import { sleep } from '../../lib/util.ts';
import { createInjector } from './injector.ts';
import { createLibrary } from './library.ts';
import { migrations } from './migrations.ts';
import { choiceOf, readSettings } from './settings.ts';
import { workStore } from './store.ts';
import { installUi } from './ui.tsx';

const ID = 'wiki-index';
/** How long a message waits for its wiki at most. */
const WAIT_MS = 10_000;

palace.plugin({
  id: ID,
  name: 'Wiki index',

  init({ db, logger, onCleanup }) {
    const chat = getChat();
    const warn = (message: string) => logger.warn(message);
    const database = openDatabase(db, migrations);
    const settings = createSettingsStore({
      documents: pluginDocuments(db, migrations),
      parse: readSettings,
      report: (message) => logger.error(message),
    });

    const request = nativeCrackRequest();
    const library = createLibrary({ request, store: workStore(database) });
    onCleanup(library.stop);
    const injector = createInjector({
      request,
      library,
      addToReplies: (chatId, additions, signal) =>
        chat.addToReplies(ID, { chatId, kind: 'episode' }, additions, signal),
      settings: settings.get,
      tell: (message) => showToast(`위키 없이 보냈습니다 — ${message}`, 'error'),
    });

    onCleanup(installUi({ library, injector, settings, warn }));

    /** The player's choice for the chat, once it is read. */
    const switchedOn = async (chatId: string) => {
      await settings.settled();
      return choiceOf(settings.get(), chatId).on;
    };

    onCleanup(
      chat.onSend((draft) => {
        const { room, original } = draft;
        const { chatId } = room;
        if (
          draft.kind !== 'send' ||
          room.kind !== 'episode' ||
          !original.trim() ||
          hasNote(original) ||
          (settings.isLoaded() && !choiceOf(settings.get(), chatId).on)
        ) {
          return undefined;
        }
        const late = new AbortController();
        const added = async () => {
          if (await switchedOn(chatId)) {
            await injector.prepare(
              { chatId, text: original, chosen: draft.prevMessageId },
              late.signal,
            );
          }
        };
        return Promise.race([added(), sleep(WAIT_MS).then(() => late.abort())]);
      }),
    );

    /** Has the wiki of a chat that is switched on checked, and opened, before the first message. */
    async function entered(chatId: string): Promise<void> {
      if (await switchedOn(chatId)) {
        const story = await injector.storyOf(chatId);
        library.recheck(story);
        await library.open(story);
      }
    }

    onCleanup(
      chat.onEvent(({ kind, room }) => {
        if (kind === 'entered' && room.kind === 'episode') {
          entered(room.chatId).catch(() => {});
        }
      }),
    );

    // Crack also leaves and enters a chat on its socket when the login is renewed, so only its screen
    // closing tells that the player left. The settings open over that screen, which stays.
    onCleanup(
      palace.react.wrapComponent<Component<{ route: ScreenRoute }>>(
        'EpisodeChatScreen',
        (Screen) =>
          function WikiIndexChatScreen(props) {
            const chatId = props.route.params?.chatId;
            useEffect(() => (chatId ? () => library.leave(chatId) : undefined), [chatId]);
            return h(Screen, props);
          },
      ),
    );
  },
});
