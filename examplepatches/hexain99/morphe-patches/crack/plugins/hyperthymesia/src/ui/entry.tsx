// Where the plugin's screens open from: a row in the settings screen of a solo story chat, which
// opens them for that chat, and a row in Crack's own settings, which opens what every chat shares.
// Character chats get no row yet, and a party chat's settings screen names no chat, so it gets none
// either. A Crack whose components cannot be found gets no row.
import type { App } from '../app.ts';
import { MEMORY_SECTION_TITLE, registerChatSettingRow } from '../../../lib/chat-screen.ts';
import { SETTINGS_TITLE } from '../../../ai/src/api.ts';
import { crackIcon } from '../../../lib/crack.ts';
import { registerSettingRow } from '../../../lib/setting-list.ts';
import { openRoom, openShared, registerScreens, SHARED_TITLE } from './screens.tsx';

const ROW_TITLE = 'Hyperthymesia 설정';

/** Crack's AddressStroke icon. */
const RowIcon = crackIcon([
  '0 0 24 24',
  [
    [
      'M2.02 12c0-5.512 4.468-9.98 9.98-9.98s9.98 4.468 9.98 9.98v2.86c0 1.859-1.516 3.39-3.39 3.39a3.4 3.4 0 0 1-3.282-2.54 5.36 5.36 0 1 1-.108-7.53V7h1.6v7.859c0 .986.81 1.79 1.79 1.79.986 0 1.79-.81 1.79-1.79v-2.88a8.38 8.38 0 1 0-4.273 7.324l.786 1.393A9.9 9.9 0 0 1 12 21.98c-5.512 0-9.98-4.469-9.98-9.98m13.18-.03a3.76 3.76 0 1 0 0 .062z',
      true,
    ],
  ],
]);

/**
 * Adds the plugin's screens, the row that opens a chat's to the settings screens of story chats, and
 * the row that opens the shared one to Crack's settings, under the AI connections'. Returns the undo.
 */
export function installSettingsUi(app: App): () => void {
  const unregister = registerScreens();
  const unrow = registerChatSettingRow({
    section: MEMORY_SECTION_TITLE,
    title: ROW_TITLE,
    icon: RowIcon,
    shows: (chat) => chat.kind === 'episode',
    onPress: (chat) => openRoom(app, chat.chatId),
  });
  const unlist = registerSettingRow(SHARED_TITLE, () => openShared(app), SETTINGS_TITLE);
  return () => {
    unlist();
    unrow();
    unregister();
  };
}
