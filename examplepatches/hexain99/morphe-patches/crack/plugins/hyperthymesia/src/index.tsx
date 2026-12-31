// The Palace plugin: a memory plugin a player switches on per chat, next to the lore injector, or
// that every chat uses in an app without the lore injector. It holds the choice and the room's view of authored rules, and shows above the chat's input what the
// draft would be reminded of. A chat that also allowed it sends its messages with those reminders
// and edits them out once the reply has started.
import { createApp } from './app.ts';
import { watchEdits } from './hook/edit.ts';
import { crackChat } from './platform/crack.ts';
import { nativeEncoder } from './platform/encoder.ts';
import { cloudEncoder, PLUGIN } from './embed/cloud.ts';
import { crackHistory } from './platform/history.ts';
import { crackMessageLists } from './platform/messages.ts';
import { nativeCrackRequest } from '../../lib/crack-chat.ts';
import { createWikiReader } from '../../lib/story-wiki.ts';
import { keepRunning } from '../../lib/background.ts';
import { nativeUserFiles } from '../../lib/user-files.ts';
import { nativeBinary } from '../../lib/binary.ts';
import { nodeOfChip } from './deliver/delivery.ts';
import { chipDetails, installComposerUi } from './ui/composer.tsx';
import { installSettingsUi } from './ui/entry.tsx';
import { aiFeatures, openRoom, UI_TITLE } from './ui/screens.tsx';
import { getChat } from '../../chat/src/api.ts';
import { installMessageUi } from './ui/message.tsx';
import { DraftMemories } from './ui/memory-count.tsx';
import { getAi } from '../../ai/src/api.ts';
import type { Ai } from '../../ai/src/api.ts';
import { showToast } from '../../lib/crack.ts';
import { watchCrackCall } from '../../lib/modules.ts';
import { errorMessage } from '../../lib/util.ts';

palace.plugin({
  id: 'hyperthymesia',
  name: 'Hyperthymesia',

  init({ onCleanup, db, logger, options }) {
    const warn = (message: string) => logger.warn(message);
    const chat = crackChat();
    let ai: Ai | undefined;
    try {
      ai = getAi();
    } catch {
      logger.warn('The ai plugin is not in the app, so nothing is learned from chats');
    }
    // Every embedded plugin registers before Crack's bundle runs, so one missing now is not in the app.
    const everyRoom = !palace.plugins.list().some((plugin) => plugin.id === 'lore-injector');
    const binary = nativeBinary();
    const outgoing = getChat();
    const app = createApp(db, warn, {
      everyRoom,
      switchedOn: (chatId) => outgoing.enabled('hyperthymesia', { chatId, kind: 'episode' }),
      reader: chat,
      listedName: chat.listedName,
      messages: outgoing,
      details: (chatId, chip) => chipDetails(app, chatId, chip),
      alert: (message) => showToast(message, 'error'),
      ai,
      agent: ai?.agent,
      history: crackHistory(),
      lists: crackMessageLists(),
      wiki: createWikiReader(nativeCrackRequest()),
      notice: { keepRunning, title: chat.title, link: chat.link },
      encoder: nativeEncoder(),
      sha256: binary.sha256Sync,
      cloud: ai && cloudEncoder(ai),
      packsUrl: options.encoderPacksUrl,
      files: { userFiles: nativeUserFiles(), binary },
      log: (message) => logger.log(message),
    });
    onCleanup(() => app.stop());
    onCleanup(
      outgoing.onSend((draft) => {
        const { chatId } = draft.room;
        if (app.choices.uses(chatId)) {
          app.sessions.sent(chatId);
        }
        app.continuity?.sent(chatId, draft.original);
        app.delivery.outgoing(draft);
      }),
    );
    onCleanup(
      outgoing.contribute('hyperthymesia', {
        name: UI_TITLE,
        AutoChips: DraftMemories,
        position: () => (app.inReply.common() ? 'reply' : 'after'),
        // A character chat's messages are on another API, which this plugin does not read.
        supports: (room) => room.kind === 'episode',
        // A chat that allowed reminders before it had a switch in the chat plugin keeps sending them.
        defaultOn: (room) => app.allows(room.chatId),
        openSettings: (room) => openRoom(app, room.chatId),
        onChange(invalidate) {
          const stops = [
            app.consents.onChange(() => invalidate(null)),
            app.choices.onChange(() => invalidate(null)),
            app.inReply.onChange(() => invalidate(null)),
            app.composer.onChange(() => invalidate(null)),
            app.learner.onChange(() => invalidate(null)),
            app.semantic?.onChange(() => invalidate(null)) ?? (() => {}),
          ];
          return () => stops.forEach((stop) => stop());
        },
        remove: (room, chipId) => app.composer.remove(room.chatId, nodeOfChip(chipId)),
        settle: (room) => app.recalling(room.chatId),
        busy({ chatId }) {
          if (!app.choices.uses(chatId)) {
            return [];
          }
          const indexing = app.semantic?.state().indexing.get(chatId);
          return [
            app.learner.status(chatId).state === 'working' ? '기억 배우는 중' : '',
            indexing ? `의미 검색 준비 ${indexing.done}/${indexing.total}` : '',
          ].filter(Boolean);
        },
        rerolls: (room, by) => app.delivery.rerolls(room.chatId, by),
        edited: ({ what }) => app.delivery.block(what),
        snapshot: (draft) => app.delivery.snapshot(draft),
      }),
    );
    onCleanup(
      outgoing.onEvent((event) => {
        const { chatId, kind } = event.room;
        if (kind !== 'episode') {
          return;
        }
        switch (event.kind) {
          case 'entered':
          case 'leaving':
            return;
          case 'refused':
            return app.composer.refused(chatId);
          case 'stored':
            return app.composer.delivered(chatId);
          case 'reroll':
            if (event.by === 'reroll') {
              app.continuity?.close(chatId);
            }
            return app.delivery.reroll(chatId);
          case 'rerolled':
            return app.delivery.rerolled(chatId, event.by, event.accepted);
          case 'staged':
            return app.sessions.rewritten(chatId);
          case 'replied': {
            const { _id: id, content, isSummaryCreated } = event.data;
            if (event.ok && content?.trim()) {
              app.continuity?.replied(chatId, id, content);
            }
            app.sessions.replied(chatId, !!isSummaryCreated);
            void app.learner.wake(chatId);
          }
        }
      }),
    );
    const unwatchEdits = watchEdits({
      onEdited(chatId, messageId, content) {
        app.delivery.edited(chatId, messageId, content);
        app.sessions.rewritten(chatId);
        app.continuity?.edited(chatId, messageId);
        void app.learner.edited(chatId, messageId, content);
      },
      onDeleted(chatId, messageId) {
        app.sessions.rewritten(chatId);
        void app.learner.deleted(chatId, messageId);
      },
      warn,
    });
    onCleanup(unwatchEdits);
    onCleanup(
      watchCrackCall<{ chatId: string; messageId: string }, { _id: string }>(
        'postChatByBranch',
        warn,
        ({ chatId, messageId }, branch) => {
          app
            .branched(chatId, branch._id, messageId)
            .catch((error: unknown) =>
              warn(`Cannot copy what a branch's messages were sent with: ${errorMessage(error)}`),
            );
        },
      ),
    );
    onCleanup(installSettingsUi(app));
    if (ai) {
      onCleanup(ai.registerFeatures(PLUGIN, () => aiFeatures(app)));
    }
    onCleanup(installComposerUi(app));
    onCleanup(installMessageUi(app));
    app.ready.catch((error: unknown) =>
      logger.error(`Cannot open the database: ${errorMessage(error)}`),
    );
  },
});
