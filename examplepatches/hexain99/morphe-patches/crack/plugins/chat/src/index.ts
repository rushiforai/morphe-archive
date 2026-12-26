// The Palace plugin: the one place where plugins add to a message going out. A plugin registers a
// contributor with getChat() (api.ts); each chat chooses which contributors are switched on in it
// and which gets space first (rooms.ts), on a screen opened from the chat's settings (ui.tsx); the
// message Crack sends is held until the blocks of those contributors are put together with it
// (coordinator.ts, socket.ts); above the chat's input, what they would add to the draft shows as
// chips, and Send is held while a pick cannot go out as shown (composer.tsx); and what each stored message holds is recorded, so every block is
// taken out again in its own time and a reroll is given new ones (messages.ts). The patches that
// embed a contributing plugin embed this one too.
import type { Chat } from './api.ts';
import { installComposerUi } from './composer.tsx';
import { createCoordinator } from './coordinator.ts';
import { createMessages } from './messages.ts';
import { migrations } from './migrations.ts';
import { createRooms } from './rooms.ts';
import { createSocketHooks } from './socket.ts';
import { recordStore, roomStore } from './store.ts';
import { installSettingsUi } from './ui.tsx';
import { showToast } from '../../lib/crack.ts';
import { createCrackChat, nativeCrackRequest, nativeShowMessage } from '../../lib/crack-chat.ts';
import { openDatabase } from '../../lib/database.ts';
import { watchCrackCall } from '../../lib/modules.ts';
import { isRecord } from '../../lib/util.ts';

/** Socket.IO's client module, as far as the hook needs it. */
interface SocketModule {
  Socket: {
    prototype: {
      emit(...args: Array<unknown>): unknown;
      emitEvent?(event: Array<unknown>): void;
    };
  };
}

function isSocketModule(exports: unknown): exports is SocketModule {
  // socket.io-client exports its io function, with io, Manager, and Socket on it.
  if (typeof exports !== 'function' && !isRecord(exports)) {
    return false;
  }
  const Socket = 'Socket' in exports ? exports.Socket : undefined;
  if (typeof Socket !== 'function') {
    return false;
  }
  const prototype: unknown = Socket.prototype;
  return isRecord(prototype) && typeof prototype.emit === 'function';
}

/** How many of a chat's newest messages are read to find the one a reroll answers. */
const REROLL_READ = 20;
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
      plan: (draft, base, asked) =>
        coordinator.reroll(draft, base, asked).then((plan) => coordinator.confirm(plan)),
      tell: (pluginId, event) => coordinator.tell(pluginId, event),
      warn,
    });
    onCleanup(messages.onChange((room) => coordinator.invalidate(room)));
    // Only a story chat can be branched (modules 8144, 8155, and 8306).
    onCleanup(
      watchCrackCall('postChatByBranch', warn, ({ chatId }, answer) => {
        if (typeof chatId === 'string' && isRecord(answer) && typeof answer._id === 'string') {
          messages.branched({ chatId, kind: 'episode' }, answer._id);
        }
      }),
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
      enabled: (pluginId, room) => coordinator.enabled(pluginId, room),
      onChange: (listener) => coordinator.onChange(listener),
      holds: (room, messageId, content) => messages.holds(room, messageId, content),
      typed: (room, messageId, content) => messages.typed(room, messageId, content),
      shown: (room, messageId, content) => messages.shown(room, messageId, content),
    };
    expose(api);

    let unhook: { emit: () => void; received: () => void } | null = null;
    const stopWaiting = palace.modules.getModules(
      palace.modules.withProps('io', 'Manager', 'Socket'),
      (exports) => {
        if (unhook || !isSocketModule(exports)) {
          return;
        }
        const { prototype } = exports.Socket;
        const unhookEmit = palace.patcher.instead(prototype, 'emit', hooks.emit);
        let unhookReceived = () => {};
        if (typeof prototype.emitEvent === 'function') {
          unhookReceived = palace.patcher.before(prototype, 'emitEvent', function (args) {
            // emitEvent takes one list: the event's name and what came with it.
            if (Array.isArray(args[0])) {
              hooks.received.call(this, args[0]);
            }
          });
        } else {
          warn('This Socket.IO client has no emitEvent, so no block learns that it is stored');
        }
        unhook = { emit: unhookEmit, received: unhookReceived };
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
