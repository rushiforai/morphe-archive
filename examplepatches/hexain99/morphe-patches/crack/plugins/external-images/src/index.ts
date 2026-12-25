// A gallery of a story's "external images": the pictures a story's author hosts elsewhere and has
// the story show by address, which a reader otherwise sees only as the story reaches them. A chat's
// settings screen and the menu of a story's page get a row "외부 이미지". Its editor holds the room's URL template, with a
// parameter per placeholder (template.ts); a link to si-ran.com/preview, the web tool this follows,
// fills it in, and for a story chat a writing model of the ai plugin's connections can draft it
// from the author's pinned (or most liked) comment, their replies to it, and the story's own pages
// (comments.ts, story.ts, draft.ts), correcting its draft with tools (agent.ts). The gallery draws the addresses the template makes with
// Crack's own image component (image.ts). With "스포일러 방지" on, it blurs the images the room's
// chat has not shown yet, which it finds in the chat's stored messages (seen.ts).
//
// A story chat's setup is its story's, a document "story:<storyId>" in the plugin's database, so
// every chat of the story, forks included, shows the same images; a character chat keeps its own,
// "room:<chatId>".
// Image hosts get plain image requests from Crack's image loader, and while a model drafts, requests
// that ask whether an image exists (agent.ts).
import { getAi } from '../../ai/src/api.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { nativeCrackRequest } from '../../lib/crack-chat.ts';
import { DRAFT_FEATURE, PLUGIN } from './draft-screen.tsx';
import { AI_TITLE, TITLE } from './editor.tsx';
import { migrations } from './migrations.ts';
import { createSeen, watchChanges } from './seen.ts';
import { createStore, draftChoice } from './store.ts';
import { installUi } from './ui.tsx';

palace.plugin({
  id: 'external-images',
  name: 'External images',

  init({ onCleanup, db, logger }) {
    const ai = getAi();
    const store = createStore(pluginDocuments(db, migrations), (message) => logger.warn(message));
    const request = nativeCrackRequest();
    const seen = createSeen(request);
    onCleanup(
      watchChanges(
        (chatId, messageId) => seen.changed(chatId, messageId),
        (message) => logger.warn(message),
      ),
    );
    onCleanup(installUi(ai, (path, params) => request('Crack', 'get', path, params), store, seen));
    onCleanup(
      ai.registerFeatures(PLUGIN, () => [
        {
          id: DRAFT_FEATURE.feature,
          label: AI_TITLE,
          operation: 'generate',
          choice: draftChoice(store.ai()),
          model: store.ai().model,
          sends: [
            '스토리 제작자의 고정 댓글(없으면 좋아요 많은 댓글)과 그 답글',
            '댓글과 답글에서 찾은 이미지 주소',
            '스토리 소개, 시작 설정, 위키(AI가 연 다른 문서 포함)',
            '사용자가 덧붙인 지시',
            'AI가 확인한 이미지 주소에 이미지가 있는지 여부',
          ],
          settings: { place: `스토리 채팅방 설정 > ${TITLE} > ${AI_TITLE}` },
        },
      ]),
    );
  },
});
