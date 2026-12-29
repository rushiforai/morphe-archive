// Saves a chat as one HTML file that reads and edits it in any browser. A port of the userscript
// "C4 · Crack Chat arChiving Cabinet" 1.0.2 for crack.wrtn.ai: the same choices, and the same file,
// with the userscript's own reader in it (reader.ts).
//
// The settings screens of story and character chats get a row "대화 HTML로 보관", which opens the
// screen that saves the chat. README.md says what differs from the userscript.
import { registerChatSettingRow } from '../../lib/chat-screen.ts';
import type { ScreenChat } from '../../lib/chat-screen.ts';
import { crackIcon } from '../../lib/crack.ts';
import { nativeCrackRequest } from '../../lib/crack-chat.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { h } from '../../lib/react.ts';
import { defineScreen } from '../../lib/screen.tsx';
import { createSettingsStore } from '../../lib/settings.ts';
import { migrations } from './migrations.ts';
import { createSaves } from './saves.ts';
import { ArchiveScreen, TITLE } from './screen.tsx';
import { readSettings } from './settings.ts';

palace.plugin({
  id: 'chat-archive',
  name: TITLE,

  init({ db, logger, onCleanup }) {
    const settings = createSettingsStore({
      documents: pluginDocuments(db, migrations),
      parse: readSettings,
      report: (message) => logger.error(message),
    });
    const saves = createSaves(nativeCrackRequest(), logger);
    onCleanup(saves.stop);
    const screen = defineScreen<ScreenChat>('chat-archive/save', ({ navigation, route }) => (
      <ArchiveScreen
        chat={route.params}
        saves={saves}
        settings={settings}
        navigation={navigation}
      />
    ));
    onCleanup(screen.register());
    onCleanup(
      registerChatSettingRow({
        section: '대화 보관',
        title: '대화 HTML로 보관',
        icon: crackIcon('downloadStroke'),
        onPress: (chat) => screen.open(chat),
      }),
    );
  },
});
