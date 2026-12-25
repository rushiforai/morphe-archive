// Adds the player's own prompt for a chat mode (대화 모드) to the messages of the chats that are on
// that mode, through the chat plugin: the prompt goes out before or after what the player typed, and leaves the
// stored message again when the reply starts, since the reply has read it by then. A reroll is given
// the prompt of the mode the chat is on then. A chat on a mode without a prompt gets nothing. The
// prompt shows no chip above the input: it goes with every message, so there is nothing to choose.
import type { Room } from '../../chat/src/api.ts';
import { getChat } from '../../chat/src/api.ts';
import { showToast } from '../../lib/crack.ts';
import { nativeCrackRequest } from '../../lib/crack-chat.ts';
import { openDatabase } from '../../lib/database.ts';
import { migrations } from './migrations.ts';
import { currentMode, listModes, onLoaded } from './modes.ts';
import { createPrompts } from './prompts.ts';
import { installSettingsUi, TITLE } from './ui.tsx';

const STUCK =
  '대화 모드 프롬프트를 메시지에서 지우지 못했습니다 — 보낸 메시지에 남아 있습니다. 메시지를 수정해 지울 수 있습니다.';
const UNADDED = '대화 모드 프롬프트를 메시지에 붙이지 못했습니다 — 프롬프트 없이 다시 생성합니다.';

palace.plugin({
  id: 'mode-prompts',
  name: 'Chat mode prompts',

  init({ db, logger, onCleanup }) {
    const chat = getChat();
    const prompts = createPrompts(openDatabase(db, migrations), (message) => logger.error(message));

    /** The prompt that goes with a message of the room now, or an empty text. */
    function promptOf(room: Room): string {
      const mode = currentMode(room);
      return mode ? prompts.textOf(mode.key).trim() : '';
    }

    /** The chat whose input was last asked about, with the mode it was on. */
    let shown: { room: Room; mode: string | undefined } | undefined;

    onCleanup(
      chat.contribute('mode-prompts', {
        name: TITLE,
        position(room) {
          const mode = currentMode(room);
          return mode ? prompts.positionOf(mode.key) : 'after';
        },
        // Without a prompt nothing is added, so a chat needs no switch of its own to start.
        defaultOn: () => true,
        openSettings: () => screens.open(),
        onChange(invalidate) {
          const stops = [
            prompts.onChange(() => invalidate(null)),
            onLoaded(() => {
              const mode = shown && currentMode(shown.room)?.key;
              if (shown && mode !== shown.mode) {
                shown = { ...shown, mode };
                invalidate(shown.room);
              }
            }),
          ];
          return () => stops.forEach((stop) => stop());
        },
        rerolls: (room) => promptOf(room) !== '',
        edited: ({ what }) => showToast(what === 'stuck' ? STUCK : UNADDED, 'error'),
        snapshot({ kind, room }) {
          if (kind === 'draft' || kind === 'edit') {
            shown = { room, mode: currentMode(room)?.key };
          }
          const text = promptOf(room);
          if (!text) {
            return null;
          }
          return {
            chips: [],
            current: () => promptOf(room) === text,
            cleanup: 'firstChunk',
            fit: (maxCodePoints) =>
              Array.from(text).length <= maxCodePoints ? { text, chips: [] } : null,
          };
        },
      }),
    );

    const request = nativeCrackRequest();
    const screens = installSettingsUi({
      prompts,
      list: (kind) => listModes(request, kind),
      warn: (message) => logger.warn(message),
    });
    onCleanup(screens.remove);
  },
});
