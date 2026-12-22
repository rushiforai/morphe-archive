// A gallery of a story's "external images": the pictures a story's author hosts elsewhere and has
// the story show by address, which a reader otherwise sees only as the story reaches them. A chat's
// settings screen gets a row "외부 이미지". Its editor holds the room's URL template, with a
// parameter per placeholder (template.ts); a link to si-ran.com/preview, the web tool this follows,
// fills it in, and for a story chat a writing model of the ai plugin's connections can draft it
// from the replies the author left under their pinned (or most liked) comment and the story's own pages
// (comments.ts, story.ts, draft.ts), correcting its draft with tools (agent.ts). The gallery draws the addresses the template makes with
// Crack's own image component (image.ts). With "스포일러 방지" on, it blurs the images the room's
// chat has not shown yet, which it finds in the chat's stored messages (seen.ts).
//
// A story chat's setup is its story's, a document "story:<storyId>" in the plugin's database, so
// every chat of the story, forks included, shows the same images; a character chat keeps its own,
// "room:<chatId>".
// Image hosts get plain image requests from Crack's image loader and nothing else.
import { useAi } from '../../ai/src/api.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { nativeCrackRequest } from '../../lore-injector/src/platform/crack.ts';
import { DRAFT_FEATURE, PLUGIN } from './draft-screen.tsx';
import { AI_TITLE, TITLE } from './editor.tsx';
import { migrations } from './migrations.ts';
import { createSeen } from './seen.ts';
import { createStore, draftChoice } from './store.ts';
import { installUi } from './ui.tsx';

palace.plugin({
  id: 'external-images',
  name: 'External images',

  init({ onCleanup, db, logger }) {
    const ai = useAi();
    const store = createStore(pluginDocuments(db, migrations), (message) => logger.warn(message));
    const request = nativeCrackRequest();
    onCleanup(
      installUi(
        ai,
        (path, params) => request('Crack', 'get', path, params),
        store,
        createSeen(request),
      ),
    );
    onCleanup(
      ai.registerFeatures(PLUGIN, () => [
        {
          id: DRAFT_FEATURE.feature,
          label: AI_TITLE,
          operation: 'generate',
          choice: draftChoice(store.ai()),
          model: store.ai().model,
          sends: [
            '스토리 제작자가 고정 댓글에 단 답글',
            '답글에서 찾은 이미지 주소',
            '스토리 소개, 시작 설정, 위키(AI가 연 다른 문서 포함)',
          ],
          settings: { place: `스토리 채팅방 설정 > ${TITLE} > ${AI_TITLE}` },
        },
      ]),
    );
  },
});
