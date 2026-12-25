// Turns off Crack's own memory (요약 메모리) of a story chat: each time Crack has summarized the chat,
// what it wrote is wiped (memory.ts), so no later reply reads it. Crack has no setting for this, and
// its server writes the memory by itself.
//
// Changing the memory is free only from the update that wrote it until the player writes on in the
// chat, and can cost crackers after that. So nothing is ever wiped outside that window:
//   - Crack's server says with a finished reply that it updated the memory (`isSummaryCreated`), which
//     opens the window and starts a wipe. Opening the chat and turning the memory off start one only
//     while the window is open, for an update that came before.
//   - Anything the player asks for that writes on closes the window at once and stops the wipe. While
//     a change is on its way to the server, what the player asked for waits until it is done.
//   - The server is asked again right before each change, since another device may have written on.
// What a wipe leaves waits for the next update.
//
// A wipe cannot be undone, so this is off until the player asks for it in a chat: with the switch in
// the header of the chat's 요약 메모리 screen, which shows whether Crack's memory is on, after a dialog
// that says what is lost. Long-term memories the player wrote are left alone. Character chats have a
// screen of their own for their memory, without the switch: Crack's API cannot change it.
//
// The switch stands where that screen (module 8792) draws ChatSummaryTopRightElement (module 8805),
// which shows nothing but 전체 선택 while the player picks memories to delete.
import type { QueryClient } from '@tanstack/react-query';
import { getChat } from '../../chat/src/api.ts';
import type { Room } from '../../chat/src/api.ts';
import { useChatIdOfScreen } from '../../lib/chat-screen.ts';
import { crack, findDesignSystem, showToast } from '../../lib/crack.ts';
import { nativeCrackRequest } from '../../lib/crack-chat.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { crackExport } from '../../lib/modules.ts';
import { h, useState } from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';
import { errorMessage, isRecord } from '../../lib/util.ts';
import { isWipeable, wipeMemory } from './memory.ts';
import { migrations } from './migrations.ts';

const SWITCH = '크랙 요약 메모리';

function readChats(text: string | null): Array<string> {
  const stored: unknown = text === null ? null : JSON.parse(text);
  return isRecord(stored) && Array.isArray(stored.chats)
    ? stored.chats.filter((chatId): chatId is string => typeof chatId === 'string')
    : [];
}

/** Has Crack's memory screen read the chat's memory again. */
function refreshScreen(chatId: string) {
  return crackExport<QueryClient>('queryClient')?.invalidateQueries({
    predicate: ({ queryKey: [name, params] }) =>
      name === 'getChatSummariesV2' && isRecord(params) && params.chatId === chatId,
  });
}

palace.plugin({
  id: 'disable-native-memory',
  name: 'Disable native memory',

  init({ db, logger, onCleanup }) {
    const request = nativeCrackRequest();
    const documents = pluginDocuments(db, migrations);
    /** The chats whose memory is off. Undefined until they are read, when nothing is wiped. */
    let chats: Set<string> | undefined;
    const loaded = documents
      .read('settings')
      .then((text) => {
        chats = new Set(readChats(text));
      })
      .catch((error: unknown) => logger.error(`Cannot read the settings: ${errorMessage(error)}`));

    let writing: Promise<unknown> = Promise.resolve();
    function save() {
      const text = JSON.stringify({ chats: [...(chats ?? [])] });
      writing = writing
        .then(() => documents.write('settings', text))
        .catch((error: unknown) =>
          logger.error(`Cannot save the settings: ${errorMessage(error)}`),
        );
    }

    const chat = getChat();
    /** The chats the player wrote on in since the last update that this app saw. */
    const closed = new Set<string>();
    let wiping: Promise<unknown> = loaded;
    /**
     * Wipes the chat's memory after the wipes before it, if its memory is still off then.
     * Resolves to whether everything was wiped, which is false outside the free window.
     */
    function wipe(room: Room): Promise<boolean> {
      const { chatId } = room;
      const wiped = wiping.then(async () => {
        const isOpen = () => !!chats?.has(chatId) && !closed.has(chatId);
        if (!isOpen()) {
          return false;
        }
        try {
          return await wipeMemory(request, chatId, {
            isOpen,
            keepOpen: (change) => chat.hold(room, change),
          });
        } catch (error) {
          logger.warn(`Cannot wipe the memory of chat ${chatId}: ${errorMessage(error)}`);
          throw error;
        } finally {
          void refreshScreen(chatId);
        }
      });
      wiping = wiped.catch(() => {});
      return wiped;
    }

    const failed = () =>
      showToast(
        '크랙 요약 메모리를 지우지 못했습니다 — 채팅방에 다시 들어오면 한 번 더 지웁니다.',
        'error',
      );

    async function press(room: Room) {
      const { chatId } = room;
      if (!chats) {
        showToast('설정을 불러오지 못했습니다 — 앱을 다시 시작해 주세요.', 'error');
        return;
      }
      if (chats.delete(chatId)) {
        save();
        return;
      }
      try {
        if (!(await isWipeable(request, chatId))) {
          showToast(
            '이 채팅에서는 끌 수 없습니다 — 이전 방식의 요약 메모리는 고칠 때마다 크래커가 듭니다.',
            'error',
          );
          return;
        }
      } catch (error) {
        logger.warn(`Cannot read the memory of chat ${chatId}: ${errorMessage(error)}`);
        showToast('요약 메모리를 확인하지 못했습니다 — 잠시 뒤 다시 시도해 주세요.', 'error');
        return;
      }
      const answer = await crack().showDialog({
        title: '크랙 요약 메모리를 끌까요?',
        description:
          '크랙이 이 채팅을 요약할 때마다 그 기억을 지웁니다. 지운 기억은 되돌릴 수 없고, 직접 추가한 장기 기억은 남습니다.\n\n요약된 뒤 다음 메시지를 보내기 전까지만 무료로 지울 수 있고, 그 뒤에는 크래커가 듭니다. 크래커가 들 때는 지우지 않고 다음 요약을 기다립니다.',
        primaryLabel: '끄기',
        secondaryLabel: '취소',
      });
      if (answer !== 'primary') {
        return;
      }
      chats.add(chatId);
      save();
      wipe(room).then(
        (clean) =>
          !clean &&
          showToast(
            '지금은 무료로 지울 수 없어 지우지 않았습니다 — 크랙이 다음에 요약하면 그때부터 지웁니다.',
            'info',
          ),
        failed,
      );
    }

    onCleanup(
      palace.react.wrapComponent<Component<{ isEditing?: boolean }>>(
        'ChatSummaryTopRightElement',
        (SelectAll) => {
          return function MemorySwitch(props) {
            const chatId = useChatIdOfScreen();
            const [, setTick] = useState(0);
            const ds = findDesignSystem();
            if (!ds || !chatId || props.isEditing) {
              return h(SelectAll, props);
            }
            return h(ds.Switch, {
              accessibilityLabel: SWITCH,
              hitSlop: 10,
              value: !chats?.has(chatId),
              onValueChange: () =>
                void press({ chatId, kind: 'episode' }).then(() => setTick((tick) => tick + 1)),
            });
          };
        },
      ),
    );

    onCleanup(
      chat.onEvent((event) => {
        const { room } = event;
        if (event.kind === 'leaving') {
          closed.add(room.chatId);
        } else if (event.kind === 'entered') {
          // The failure is in the log. The next update or visit tries again.
          wipe(room).catch(() => {});
        } else if (event.kind === 'replied' && event.ok && event.data.isSummaryCreated === true) {
          closed.delete(room.chatId);
          wipe(room).catch(failed);
        }
      }),
    );
  },
});
