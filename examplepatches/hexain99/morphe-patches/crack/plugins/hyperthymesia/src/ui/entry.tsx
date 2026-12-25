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

const RowIcon = crackIcon('addressStroke');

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
