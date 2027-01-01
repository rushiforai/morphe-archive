// The Palace plugin: the one place where plugins add to a message going out. A plugin registers a
// contributor with getChat() (api.ts); each chat chooses which contributors are switched on in it
// and which gets space first (rooms.ts), on a screen opened from the chat's settings (ui.tsx); the
// message Crack sends is held until the blocks of those contributors are put together with it
// (coordinator.ts, socket.ts); above the chat's input, what they would add to the draft shows as
// chips, and Send is held while a pick cannot go out as shown (composer.tsx); and what each stored message holds is recorded, so every block is
// taken out again in its own time and a reroll is given new ones (messages.ts), while the chat's screen
// leaves out those that go with the reply (shown.tsx). A plugin whose text
// is too long for a message has the chat's last replies hold it, recorded and taken out the same way.
// The patches that
// embed a contributing plugin embed this one too.
import type { Chat } from './api.ts';
import { installComposerUi } from './composer.tsx';
import { createCoordinator } from './coordinator.ts';
import { createMessages } from './messages.ts';
import { migrations } from './migrations.ts';
import { createRooms } from './rooms.ts';
import { installShown } from './shown.tsx';
import { createSocketHooks } from './socket.ts';
import type { SocketModule } from './socket.ts';
import { recordStore, roomStore } from './store.ts';
import { installSettingsUi } from './ui.tsx';
import { showToast } from '../../lib/crack.ts';
import { createCrackChat, nativeCrackRequest, nativeShowMessage } from '../../lib/crack-chat.ts';
import { openDatabase } from '../../lib/database.ts';
import { watchCrackCall } from '../../lib/modules.ts';

/** How many of a chat's newest messages are read to find the one a reroll answers. */
const REROLL_READ = 20;
/** For a block of a plugin that is not asked about it, as text that a reply holds is not. */
const STUCK =
  '붙인 내용을 지우지 못했습니다 — 다음 메시지를 보낼 때 다시 지웁니다. 그래도 남으면 메시지나 답변을 수정해 지울 수 있습니다.';
const UNSAVED = '설정을 저장하지 못했습니다 — 바꾼 내용을 되돌렸습니다.';

palace.plugin({
  id: 'chat',
  name: 'Chat',

  init({ db, expose, logger, onCleanup }) {
    const warn = (message: string) => logger.warn(message);
    const database = openDatabase(db, migrations);
    const rooms = createRooms({
      store: roomStore(database),
      warn,
      unsaved: () => showToast(UNSAVED, 'error'),
    });
    const coordinator = createCoordinator({
      priority: (room, plugins, defaultOn) => rooms.priority(room, plugins, defaultOn),
      loading: () => (rooms.state() === 'loading' ? rooms.loaded : null),
      addToReply: (pluginId, draft, write, signal) =>
        messages.addToReplyBefore(pluginId, draft, write, signal),
      spaceInReply: (draft, replaced) => messages.spaceInReplyBefore(draft, replaced),
      warn,
    });
    onCleanup(rooms.onChange((room) => coordinator.invalidate(room)));

    const crack = createCrackChat(nativeCrackRequest());
    const show = nativeShowMessage();
    const messages = createMessages({
      store: recordStore(database),
      read(room, messageId) {
        crack.noteKind(room.chatId, room.kind);
        return crack.readMessage(room.chatId, messageId);
      },
      edit(room, messageId, text) {
        crack.noteKind(room.chatId, room.kind);
        return crack.patchMessage(room.chatId, messageId, text);
      },
      show: (room, messageId, content) => void show(room.chatId, messageId, content),
      recent(room) {
        crack.noteKind(room.chatId, room.kind);
        return crack.fetchLogs(room.chatId, REROLL_READ);
      },
      rerolling: (room, by) => coordinator.rerolling(room, by),
      plan: (draft, base, asked) => coordinator.reroll(draft, base, asked),
      tell(pluginId, event) {
        const { room, what } = event;
        if (coordinator.contributors(room).some((each) => each.pluginId === pluginId)) {
          coordinator.tell(pluginId, event);
        } else if (what === 'stuck') {
          showToast(STUCK, 'error');
        }
      },
      warn,
    });
    onCleanup(messages.onChange((room) => coordinator.invalidate(room)));
    onCleanup(installShown(messages));
    // Only a story chat can be branched (modules 8151, 8162, and 8324).
    onCleanup(
      watchCrackCall<{ chatId: string }, { _id: string }>(
        'postChatByBranch',
        warn,
        ({ chatId }, branch) => messages.branched({ chatId, kind: 'episode' }, branch._id),
      ),
    );

    onCleanup(installSettingsUi({ coordinator, rooms, warn }));
    onCleanup(installComposerUi({ coordinator, warn }));

    const hooks = createSocketHooks({
      send: (draft) => coordinator.send(draft),
      confirm: (plan) => coordinator.confirm(plan),
      messages,
      warn,
    });
    const api: Chat = {
      contribute: (pluginId, contributor) => coordinator.contribute(pluginId, contributor),
      onSend: (listener) => coordinator.onSend(listener),
      onEvent: (listener) => hooks.onEvent(listener),
      hold: (room, until) => hooks.hold(room, until),
      addToReplies: (pluginId, room, additions, signal) =>
        messages.addToReplies(pluginId, room, additions, signal),
      enabled: (pluginId, room) => coordinator.enabled(pluginId, room),
      onChange: (listener) => coordinator.onChange(listener),
      holds: (room, messageId, content) => messages.holds(room, messageId, content),
      typed: (room, messageId, content) => messages.typed(room, messageId, content),
    };
    expose(api);

    let unhook: { emit: () => void; received: () => void } | null = null;
    const stopWaiting = palace.modules.getModules(
      palace.modules.withProps<SocketModule>('io', 'Manager', 'Socket'),
      ({ Socket: { prototype } }) => {
        if (unhook) {
          return;
        }
        unhook = {
          emit: palace.patcher.instead(prototype, 'emit', hooks.emit),
          // emitEvent takes one list: the event's name and what came with it.
          received: palace.patcher.before(prototype, 'emitEvent', function ([event]) {
            hooks.received.call(this, event);
          }),
        };
      },
    );
    onCleanup(() => {
      stopWaiting();
      const hooked = unhook;
      hooks.stop(() => hooked?.received());
      hooked?.emit();
      coordinator.stop();
    });
  },
});
