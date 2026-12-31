// The plugin's screens, in Crack's navigator. A room's screen holds what the chat chose for itself: whether
// it uses the plugin, which an app without the lore injector does not ask, and its own choice of the
// two switches a chat may set apart from every chat, with pages for what it remembers, how that
// changed, the collections it uses, and learning from the chat now.
// The shared screen holds what every chat has in common: where the features send what, the
// switches, how chats learn, the encoder they find by, the AI connections they ask, and pages for
// the memories of each chat, the encoder packs on the device, the collections with their rules, and
// the file of every chat's memory. Each reads what it shows from the database when it opens and when
// it comes back on top, so it shows what the screens above it changed.
import { wikiCollectionId } from '../app.ts';
import type { App, StoredChat } from '../app.ts';
import type { StoryWiki } from '../../../lib/story-wiki.ts';
import { packBytes, STRICTNESSES } from '../embed/packs.ts';
import type { Strictness } from '../embed/packs.ts';
import { indexStatus } from '../embed/semantic.ts';
import type { IndexStatus, PackState } from '../embed/semantic.ts';
import { CONTRADICTION } from '../check/continuity.ts';
import { SCENE_NEEDS } from '../compose/standing.ts';
import { NOTE, NOTE_LIMIT, noteOf, size } from '../compose/preview.ts';
import { LEARN_TEXT } from '../learn/prompt.ts';
import { criteriaText, PROMPTS } from '../prompts.ts';
import type { PromptEdit, PromptName } from '../prompts.ts';
import { decidable, KINDS as SENT } from '../room/destinations.ts';
import type { Destination, Destinations, Feature, FeatureWords } from '../room/destinations.ts';
import { isChangedMemory, isStaleHead } from '../store/graph.ts';
import type { Collection, Rule } from '../store/graph.ts';
import type { Amendment, Cited } from '../store/facts.ts';
import { MEMORY_FORMAT } from '../store/backup.ts';
import type { ReviewReport } from '../learn/learner.ts';
import type { Changelog, EntryChange, LogItem } from '../store/changelog.ts';
import { wikiRules } from '../wiki-rules.ts';
import type { PageRules } from '../wiki-rules.ts';
import { VALUE_ROLE } from '../learn/contract.ts';
import { LEARNED_SOURCE } from '../store/view.ts';
import type { Entry, RoomView } from '../store/view.ts';
import { crack, crackIcon, keyboardScreenLayout, showToast } from '../../../lib/crack.ts';
import type { IconProps } from '../../../lib/crack.ts';
import { SETTINGS_PLACE, getAi } from '../../../ai/src/api.ts';
import type { AiChoice, AiConnection, AiFeature } from '../../../ai/src/api.ts';
import {
  ButtonRow,
  Details,
  IconAction,
  ItemRow,
  LinkRow,
  Note,
  NumberRow,
  Section,
  SelectRow,
  SliderRow,
  Spinner,
  TextRow,
} from '../../../lib/kit.tsx';
import type { Detail, Option } from '../../../lib/kit.tsx';
import {
  Fragment,
  h,
  useEffect,
  useMemo,
  useRef,
  useState,
  useStored,
} from '../../../lib/react.ts';
import type { Component, Node } from '../../../lib/react.ts';
import { defineScreen, ScreenPage, useVisits } from '../../../lib/screen.tsx';
import type { Navigation, ScreenProps } from '../../../lib/screen.tsx';
import { errorMessage, fileStamp, toggled } from '../../../lib/util.ts';
import { findGraphParts } from '../platform/graph.ts';
import { Ask } from './ask.tsx';
import { GraphCanvas } from './graph.tsx';
import { entityOf, graphOf, layOut } from './graph-layout.ts';
import type { GraphLayout } from './graph-layout.ts';
import { currentOf } from './current-state.ts';
import { KINDS, LISTED_BY, PHASES, ROLE_NAMES } from './words.ts';

export const UI_TITLE = 'Hyperthymesia';
/** The title of the screen every chat shares, and of the row in Crack's settings that opens it. */
export const SHARED_TITLE = 'Hyperthymesia 설정';
const SHARED_ROW = '모든 채팅 공통 설정';

const OPT_IN_LABEL = '이 채팅에서 Hyperthymesia 사용';

const NEW_CHATS_LABEL = '새 채팅에서 Hyperthymesia 사용';
const NEW_CHATS_NOTE = '직접 켜거나 끈 채팅은 그대로입니다.';
const OWN_TITLE = '이 채팅만 따로';
const FOLLOW_LABEL = '공통 설정 따르기';
const OWN_NOTE = ' 채팅마다 따로 켜거나 끌 수 있습니다.';
const OPT_IN_EFFECT_NOTE = '켜면 입력창 위에 필요한 기억이 보이고, @로 직접 고를 수 있습니다.';
const EVERY_ROOM_NOTE = '입력창 위에 필요한 기억이 보이고, @로 직접 고를 수 있습니다.';
const CONSENT_LABEL = '메시지에 기억 붙여 보내기';
const CONSENT_NOTE =
  '입력창 위의 기억을 [OOC 기억] 블록으로 붙여 보내고, 답변이 시작되면 원래 메시지로 되돌립니다.';
const IN_REPLY_LABEL = 'AI의 직전 답변에 붙이기';
const IN_REPLY_NOTE =
  '기억을 내 메시지가 아니라 AI의 직전 답변 뒤에 붙입니다. 메시지 글자 수를 쓰지 않고 두 배까지 붙이며, 답변이 시작되면 지웁니다. 직전 답변이 없거나 자리가 모자라면 원래 한도로 내 메시지에 붙입니다.';
const ORDER_LABEL = '판단 모델로 필요한 기억부터 붙이기';
const ORDER_NOTE =
  '붙일 기억이 넘치면 지금 장면에 필요한 기억부터 붙입니다. 답변이 끝나거나 입력을 멈출 때 최근 메시지 여섯 개와 쓰던 메시지, 그 기억을 판단 모델로 보냅니다.';
const REPLY_RECALL_LABEL = 'AI 답변으로도 기억 찾기';
const REPLY_RECALL_NOTE =
  'AI의 최근 답변 두 개에 나온 말로도 기억을 찾아, 자리가 되는 만큼 붙입니다. 끄면 쓰는 글에 나온 인물의 호칭·말투만 붙습니다.';
const REPLY_RECALL_SEMANTIC = {
  device: '의미 검색을 쓰는 동안에는 두 답변과 뜻이 가까운 기억을 이 기기에서 찾습니다.',
  cloud:
    '의미 검색을 쓰는 동안에는 두 답변을 클라우드 모델의 AI 연결로 보내, 뜻이 가까운 기억을 찾습니다.',
};
const REPLY_CHECK_LABEL = '답변을 기억과 대조';
const REPLY_CHECK_NOTE =
  '답변이 끝나면 기억과 어긋나는지 판단 모델로 확인해 ‘연속성 확인’을 보여 줍니다. 대조할 기억은 답변과 내 메시지로 찾고, ‘AI 답변으로도 기억 찾기’를 켜면 그 전 답변 두 개로도 찾습니다. 답변은 고치지 않습니다.';
const REPLY_CHECK_SEMANTIC = {
  device:
    '의미 검색을 쓰는 동안에는 대조할 기억을 낱말 대신 뜻이 가까운 것으로 이 기기에서 찾습니다.',
  cloud:
    '의미 검색을 쓰는 동안에는 기억을 찾는 데 쓰는 답변과 내 메시지를 클라우드 모델의 AI 연결로 보내, 뜻이 가까운 기억을 찾습니다.',
};
const REPLY_CHECK_LACKS = {
  ai: 'AI 플러그인이 없는 앱이라 쓸 수 없습니다.',
  decider: 'API 키가 있는 판단 모델 연결이 없습니다. 아래 판단 모델에서 고르면 켤 수 있습니다.',
};
const LEARN_LABEL = '대화에서 배우기';
const LEARN_NOTE =
  '끝난 턴을 고른 AI 연결에 보내 인물, 사건, 약속을 이 기기에 적어 둡니다. 요청마다 그 연결의 요금이나 한도가 쓰입니다.';
const AUTO_LABEL = '자동으로 배우기';
const AGENT_LABEL = '에이전트 학습';
const AGENT_NOTE =
  '배울 때마다 AI가 이 채팅의 기억을 직접 찾아보고, 저장 전에 걸러진 내용을 고쳐 다시 냅니다. AI가 끝낼 때까지 요청 횟수 제한 없이 이어가므로 시간과 요금이 더 들 수 있습니다. 멈추기를 누르면 중단합니다.';
const TURNS_LABEL = '몇 턴마다 배울지(턴)';
const MODEL_TITLE = '모든 채팅 공통';
const LEARN_NOW_TITLE = '지금 배우기';
const REVIEW_TITLE = '기존 기억 다시 살펴보기';
const REVIEW_ACTION = '다시 살펴보기';
const REVIEW_NOTE =
  '이 채팅에서 배운 기억을 AI가 처음부터 모두 읽고, 이야기가 바꾼 인물의 문장과 늘 붙는 기억을 정리합니다. 호칭·말투를 저장하지 않던 때의 대화는 다시 읽어 누가 누구를 어떻게 부르는지 채웁니다. 그 밖에 기억에 없는 일은 되살리지 못합니다. 직접 고친 문장과 직접 정한 목록은 그대로 둡니다.';
const REVIEW_COST =
  '기억 100개마다 한 번, 호칭·말투를 채울 대화는 약 4만 자마다 한 번 요청합니다. 에이전트 학습을 켰다면 AI가 끝낼 때까지 요청이 더 늘 수 있습니다.';
const HOLD_BACK_LABEL = '지금 배우기에서 최근 제외(턴)';
const DECIDER_LABEL = '판단 모델 연결';
const DECIDER_NOTE =
  '장면에 필요한 기억을 고르거나, 답변을 기억과 대조하는 모든 채팅이 이 연결의 판단 모델에 묻습니다. 따로 고르면 대화에서 배우기를 켜지 않은 채팅도 확인할 수 있습니다.';
const DECISION_MODEL_LABEL = '판단 모델';
const DECISION_MODEL_NOTE = '모든 채팅의 판단 모델 확인이 판단 모델 연결의 이 모델에 묻습니다.';
const SAME_AS_LEARNING = 'AI 학습 연결과 같음';
const ASK_TITLE = '기억에 대해 묻기';
const ASK_WHEN = '물을 때만';
const COLLECTIONS_TITLE = '규칙 모음';
const MEMORY_TITLE = '이 채팅이 기억하는 것';
const CURRENT_LABEL = '지금 상태';
const STANDING_TITLE = '늘 붙는 기억';
const SPEECH_TITLE = '호칭·말투';
const SPEECH_NOTE =
  '인물이 서로를 부르는 말과 말투입니다. 쓰는 글에서 찾은 인물의 것만 붙고, ‘AI 답변으로도 기억 찾기’를 켜면 AI의 최근 답변 두 개에서도 인물을 찾습니다. 찾지 못한 인물의 것은 자리가 남아도 붙지 않습니다. 자리는 늘 붙는 기억과 따로 300자, AI의 직전 답변에 붙이면 600자이고, 넘치면 자동으로 떠올린 기억과 자리를 나눕니다.';
const PIN_ACTION = '늘 붙이기';
const UNLIST_ACTION = '목록에서 빼기';
const STANDING_NOTE =
  '크랙이 잊지 않도록 챙기는 기억입니다. 대화에서 배울 때 AI가 고르고, 메시지마다 300자까지, AI의 직전 답변에 붙이면 600자까지 붙습니다. 넘치면 직접 붙인 기억, 지금 장면에 필요한 기억, 최근에 바뀐 기억 순으로 붙습니다. 다른 기억도 펼쳐 ‘늘 붙이기’를 누르면 먼저 붙고, 직접 붙이거나 뺀 기억은 AI가 바꾸지 않습니다.';
const GRAPH_TITLE = '기억 그래프';
const AROUND_ACTION = '그래프에서 보기';
const CHANGELOG_TITLE = '기억 변경 기록';
const SEMANTIC_TITLE = '의미 검색';
const SEMANTIC_NOTE =
  '모델을 켜면 자동으로 떠올릴 기억을 낱말 대신 뜻이 가까운 것으로만 찾습니다. 아직 준비되지 않은 기억은 찾지 않고, 모델이 멈추거나 답하지 못하면 아무 기억도 떠올리지 않습니다. 모든 채팅이 같은 모델을 씁니다. 내려받은 모델은 이 기기에서만 돌아가고, 클라우드 모델은 채팅의 기억과, 잠시 멈춘 뒤의 쓰는 글을 그 모델의 AI 연결로 보냅니다. ‘AI 답변으로도 기억 찾기’나 ‘답변을 기억과 대조’를 켜면 AI의 답변도 보냅니다.';
const STRICTNESS_LABEL = '기억을 떠올리는 기준';
const STRICTNESS_NOTE =
  '메시지나 AI 답변과 뜻이 얼마나 가까운 기억까지 떠올릴지 정합니다. ‘답변을 기억과 대조’도 이 기준을 따라, 엄격할수록 대조할 기억이 줄어듭니다. 모든 채팅에 적용됩니다.';
/** Each strictness as its stop on the slider reads, and what it does. */
const STRICTNESS_WORDS: Record<Strictness, [label: string, effect: string]> = {
  loosest: [
    '아주 느슨',
    '뜻이 조금만 가까워도 떠올립니다. 빠뜨리는 기억은 가장 적지만 관계없는 기억이 자주 섞입니다.',
  ],
  looser: ['느슨', '기본보다 자주 떠올립니다. 관계없는 기억이 더 섞입니다.'],
  standard: [
    '기본',
    '필요한 기억을 되도록 빠뜨리지 않도록 모델마다 맞춘 기준입니다. 관계없는 기억이 섞일 수 있습니다.',
  ],
  stricter: ['엄격', '뜻이 더 가까워야 떠올립니다. 필요한 기억을 가끔 빠뜨릴 수 있습니다.'],
  strictest: [
    '아주 엄격',
    '뜻이 아주 가까울 때만 떠올립니다. 관계없는 기억은 가장 적지만 필요한 기억도 자주 빠뜨립니다.',
  ],
};
const PACKS_TITLE = '의미 검색 모델·연결';
const LIBRARY_TITLE = '규칙 모음 관리';
const WIKI_TITLE = '스토리 위키에서 가져오기';
const WIKI_NOTE =
  '고른 문서의 글을 제목별로 나눠 규칙으로 저장합니다. 긴 글은 여러 규칙으로 나뉘고, 스포일러로 가린 글과 그림은 빠집니다.';
const PROMPTS_TITLE = '프롬프트';
const PROMPTS_NOTE =
  'AI에게 보내는 문구를 직접 쓰거나, 기본 문구에 지시를 덧붙입니다. 모든 채팅에 적용됩니다.';
/** Each prompt a player may edit: its title, the plugin's text, where it goes, what stays, and an example of an added instruction. */
const PROMPT_PAGES: Record<
  PromptName,
  { title: string; text: string; use: string; fixed: string; example: string }
> = {
  learn: {
    title: '학습 프롬프트',
    text: LEARN_TEXT,
    use: '대화에서 무엇을 기억할지 AI에게 알려 줍니다. 에이전트 학습을 켜도 같은 문구를 씁니다. 저장하면 다음에 배울 때부터 적용되고, 이미 배운 기억은 그대로입니다.',
    fixed:
      '대화를 읽는 법, 답의 형식, 기억의 종류와 관계, 에이전트 학습의 도구 사용법은 바꿀 수 없고 항상 함께 보냅니다. AI가 형식을 어긴 답은 저장하지 않습니다.',
    example: '예: 옷차림과 다친 곳도 기억해 줘.',
  },
  list: {
    title: '장면에 맞는 기억 프롬프트',
    text: criteriaText(SCENE_NEEDS),
    use: '붙일 기억이 넘칠 때 지금 장면에 필요한 기억을 판단 모델이 정하는 기준입니다. ‘판단 모델로 필요한 기억부터 붙이기’를 켰을 때 씁니다.',
    fixed: '판단 모델은 예나 아니요로만 답합니다. 기억과 최근 메시지는 항상 함께 보냅니다.',
    example: '예: 약속은 상대가 장면에 있으면 붙여 줘.',
  },
  replies: {
    title: '답변 대조 프롬프트',
    text: criteriaText(CONTRADICTION),
    use: '답변이 기억과 어긋나는지 판단 모델이 정하는 기준입니다. ‘답변을 기억과 대조’를 켰을 때 씁니다.',
    fixed:
      '판단 모델은 어긋나는지를 예나 아니요로만 답합니다. 기억과 내 메시지, 그리고 답변의 문장과 그 앞뒤나 답변 전체는 항상 함께 보냅니다.',
    example: '예: 말투나 호칭이 기억과 달라도 어긋난 것으로 봐 줘.',
  },
  note: {
    title: '기억 안내 문구',
    text: NOTE,
    use: '메시지에 붙는 [OOC 기억] 블록의 첫 줄로, 크랙의 AI에게 기억을 어떻게 쓸지 알려 줍니다.',
    fixed: `앞뒤의 [OOC 기억: ]과 [/OOC 기억] 표시는 바꿀 수 없습니다. 두 칸을 합쳐 ${NOTE_LIMIT}자까지 쓸 수 있고, 줄바꿈은 띄어쓰기로 바뀝니다. 길수록 메시지에 쓸 수 있는 글자가 줄어듭니다.`,
    example: '예: 기억 속 말투를 그대로 살려 줘.',
  },
};
const BACKUP_TITLE = '기억 내보내기·가져오기';
const BACKUP_NOTE =
  '모든 채팅의 기억과 변경 기록, 규칙 모음을 한 파일로 Download 폴더에 저장하고, 그 파일을 이 기기나 다른 기기에서 가져옵니다. 가져오면 파일에 있는 채팅과 규칙 모음은 파일의 내용으로 바뀌고, 파일에 없는 것은 그대로입니다. 채팅마다 켠 설정과 AI 연결은 파일에 들어가지 않습니다.';
const PASSWORD_NOTE =
  '넣으면 내보낼 때 파일을 age 형식으로 암호화하고, 암호화된 파일을 가져올 때 이 비밀번호로 풉니다. 잊으면 파일을 열 수 없습니다. 암호화와 풀기에 1분 정도 걸릴 수 있습니다.';
const RESET_TITLE = '이 채팅의 기억 초기화';
const RESET_EFFECT =
  '이 채팅이 배운 기억과 직접 고친 기억, 변경 기록을 모두 지웁니다. 되돌릴 수 없습니다. 채팅 설정과 사용 중인 규칙 모음, 분기한 채팅을 포함한 다른 채팅의 기억은 그대로입니다.';
const RESET_NOTE = `${RESET_EFFECT} AI 학습이 켜져 있으면 대화를 처음부터 다시 배웁니다.`;
const RESET_TO_TITLE = '이 시점으로 초기화';
const RESET_TO_NOTE =
  '이 시점 뒤에 배운 기억과 직접 고친 기억, 변경 기록을 모두 지웁니다. 되돌릴 수 없습니다. 그 뒤의 턴은 자동 학습이나 ‘지금 배우기’로 다시 배울 수 있습니다. 대화 메시지와 사용 중인 규칙 모음, 분기한 채팅을 포함한 다른 채팅의 기억은 그대로입니다.';
const STORED_TITLE = '채팅별 기억 관리';
const STORED_NOTE =
  '이 기기에 배운 기억이나 그 변경 기록이 있는 채팅입니다. 최근에 바뀐 채팅이 위에 있습니다.';
const CLEAR_NOTE = `${RESET_EFFECT} AI 학습이 켜져 있으면 이 채팅을 다시 열 때 처음부터 배웁니다.`;
const GONE_TITLE = '크랙에서 찾을 수 없는 채팅';
const GONE_NOTE =
  '크랙에서 삭제했거나 다른 계정으로 만든 채팅입니다. 기억은 이 기기에 남아 있습니다.';
const HISTORY_ACTION = '변경 기록 보기';
const REMOVE_TITLE = '이 채팅의 기억 삭제';
const REMOVE_NOTE =
  '이 채팅이 배운 기억과 직접 고친 기억, 변경 기록, 메시지에 붙여 보낸 기억의 기록을 모두 지웁니다. 되돌릴 수 없습니다. 규칙 모음과 분기한 채팅을 포함한 다른 채팅의 기억은 그대로입니다.';
const DELETE_COLLECTION_TITLE = '규칙 모음 삭제';
const STALE_NOTE = '다른 화면에서 먼저 바뀌었습니다. 화면을 다시 열어 주세요.';
const CHANGED_NOTE = '이 기억은 이미 바뀌었습니다. 목록에서 다시 열어 주세요.';

/**
 * A hook: what `load` resolves to, read when the component mounts, when one of `changes` does, and on
 * `reload`. Null until then, or `initial` when given.
 */
function useLoaded<T>(
  load: () => Promise<T>,
  changes: ReadonlyArray<unknown> = [],
  initial: T | null = null,
): [value: T | null, reload: () => void] {
  const [value, setValue] = useState<T | null>(initial);
  const [turn, setTurn] = useState(0);
  useEffect(() => {
    let shown = true;
    load().then(
      (loaded) => shown && setValue(loaded),
      (error: unknown) => shown && fail(error),
    );
    return () => {
      shown = false;
    };
  }, [turn, ...changes]);
  return [value, () => setTurn((count) => count + 1)];
}

function fail(error: unknown): void {
  void crack().showDialog({
    title: UI_TITLE,
    description: isChangedMemory(error)
      ? CHANGED_NOTE
      : isStaleHead(error)
        ? STALE_NOTE
        : `저장소 오류: ${errorMessage(error)}`,
    primaryLabel: '확인',
  });
}

/** Runs what a press asks for, then `after`. A failure is shown and `after` does not run. */
function act(action: () => Promise<unknown>, after?: () => void): void {
  action().then(after, fail);
}

/** A screen that passes its content how many times the screen has come back on top. */
function Page(props: ScreenProps<unknown> & { title: string; content: (visits: number) => Node }) {
  return (
    <ScreenPage title={props.title} navigation={props.navigation}>
      {props.content(useVisits(props.navigation))}
    </ScreenPage>
  );
}

interface RoomParams {
  app: App;
  chatId: string;
}

interface SharedParams {
  app: App;
  /** The room whose screens led here, if any: a collection edited from here moves in that room as one edited from the room does. */
  chatId?: string;
}

/** A stored connection ID as the choice the picker shows: the connection, or none chosen yet. */
const choiceOf = (id: string | undefined): AiChoice =>
  id ? { kind: 'explicit', id } : { kind: 'unselected' };

/** A hook: the AI connections, none until they have loaded, and whether they have. */
function useCredentials(app: App): { loaded: boolean; credentials: ReadonlyArray<AiConnection> } {
  const [loaded] = useLoaded(async () => {
    await app.ai?.ready;
    return true;
  });
  return { loaded: !!loaded, credentials: (loaded && app.ai?.connections()) || [] };
}

/** A hook: the model every room learns with, kept current. */
function useLearnModel(app: App) {
  return useStored(app.learning, () => app.learning.model());
}

/** The model a connection is asked for, by name: the one chosen, or the connection's default. */
const modelName = (credential: AiConnection, model: string) =>
  model || credential.defaultModel || '연결의 기본 모델';

/** Whether the chat uses this plugin, or undefined until that is known. */
function useOwned(app: App, chatId: string): boolean | undefined {
  return useStored(app.choices, () => app.choices.uses(chatId));
}

/** A full-width button, in red, for what cannot be undone. */
function DestructiveButton(props: { label: string; onPress(): Promise<void> }) {
  const { Pressable, Typo } = crack();
  return (
    <Pressable
      height={36}
      rounded={6}
      ph={16}
      bg="brandForeground"
      border
      borderColor="destructive"
      items="center"
      justify="center"
      pressedEffect
      accessibilityRole="button"
      accessibilityLabel={props.label}
      onPress={() => void props.onPress()}
    >
      <Typo size="sm" weight="medium" fontColor="destructive" leading="none">
        {props.label}
      </Typo>
    </Pressable>
  );
}

const onOff = (on: boolean) => (on ? '켬' : '끔');

/** A switch a chat may set apart from every chat: on as the chat chose or else as every chat is, with a way back to every chat's. */
function OwnRow(props: {
  label: string;
  own: boolean | undefined;
  common: boolean;
  disabled?: boolean;
  onChange(on: boolean | null): void;
}) {
  const { Button, Switch: Toggle, View } = crack();
  const { own, common } = props;
  return (
    <Fragment>
      <Toggle
        label={props.label}
        description={
          own === undefined
            ? `모든 채팅 공통 설정을 따릅니다 (${onOff(common)}).`
            : `이 채팅만 ${onOff(own)} · 공통 설정은 ${onOff(common)}`
        }
        disabled={props.disabled}
        value={own ?? common}
        onValueChange={(on) => props.onChange(on === common ? null : on)}
      />
      {own === undefined ? null : (
        <View row>
          <Button
            variant="outline"
            size="small"
            label={FOLLOW_LABEL}
            disabled={props.disabled}
            onPress={() => props.onChange(null)}
          />
        </View>
      )}
    </Fragment>
  );
}

function useLearning(app: App, chatId: string) {
  const choice = useStored(app.learning, () => app.learning.of(chatId));
  const status = useStored(app.learner, () => app.learner.status(chatId));
  return { choice, status };
}

/** What a review did, for the player. */
function reviewedText(done: ReviewReport): string {
  if (done.state === 'stopped') {
    return '멈췄습니다. 기억은 그대로입니다.';
  }
  if (done.state === 'failed') {
    return done.why;
  }
  const did = [
    done.characters && `인물 문장 ${done.characters}개를 고쳐 썼습니다.`,
    done.addresses && `호칭·말투 ${done.addresses}개를 대화에서 찾아 저장했습니다.`,
    done.added && `늘 붙는 기억에 ${done.added}개를 넣었습니다.`,
    done.removed && `늘 붙는 기억에서 ${done.removed}개를 뺐습니다.`,
  ].filter(Boolean);
  return `기억 ${done.read}개를 살펴봤습니다. ${did.length ? did.join(' ') : '바꿀 것이 없었습니다.'}`;
}

/** How far the room has learned, learning what waits now, and reviewing what it remembers. Whether and how it learns are on the room's and the shared screen. */
function Learning(props: RoomParams) {
  const { app, chatId } = props;
  const { Button, Progress, View } = crack();
  const owned = useOwned(app, chatId);
  const { choice, status } = useLearning(app, chatId);
  const { loaded, credentials } = useCredentials(app);
  const [ran, setRan] = useState('');
  const [reviewed, setReviewed] = useState<ReviewReport | null>(null);
  const learnNow = () => {
    setRan('');
    act(() =>
      app.learner
        .all(chatId)
        .then((done) =>
          setRan(
            `${done.stopped ? '멈췄습니다. ' : ''}이번에 ${done.batches}묶음을 배워 ${done.stored}개를 저장했습니다 (${done.seconds}초).`,
          ),
        ),
    );
  };
  const review = () => {
    setReviewed(null);
    act(() => app.learner.review(chatId).then(setReviewed));
  };
  const { run, review: reviewing } = status;
  const learning = !reviewing && (!!run || status.state === 'working');
  const progress = learning
    ? '배우는 중입니다.'
    : status.state === 'idle'
      ? `메시지 ${status.through}개까지 배웠고, 끝난 턴 ${status.waiting}개가 기다립니다.`
      : status.note;
  return (
    <Fragment>
      <Section>
        {loaded && !credentials.length ? (
          <Note text={`AI 연결이 없습니다. ${SETTINGS_PLACE}에서 추가하면 켤 수 있습니다.`} />
        ) : !choice ? (
          <Note
            text={`이 채팅은 대화에서 배우지 않습니다. ${OWN_TITLE}이나 ${SHARED_ROW}에서 켤 수 있습니다.`}
          />
        ) : null}
        {choice ? (
          <Fragment>
            {learning && run ? (
              <View gap={6}>
                <Progress value={run.total ? (100 * run.learned) / run.total : 0} />
                <Note
                  text={
                    run.total
                      ? `${run.manual ? '' : '자동으로 배우는 중입니다. '}끝난 턴 ${run.total}개 중 ${run.learned}개를 배웠습니다.`
                      : '배울 턴을 세는 중입니다.'
                  }
                />
              </View>
            ) : progress && !reviewing ? (
              <Note
                text={progress}
                tone={learning || status.state === 'idle' ? undefined : 'error'}
              />
            ) : null}
            <Button
              variant="outline"
              size="default"
              fullWidth
              label={
                learning && run
                  ? run.stopped
                    ? '멈추는 중...'
                    : '멈추기'
                  : learning
                    ? '배우는 중...'
                    : LEARN_NOW_TITLE
              }
              disabled={!owned || !!reviewing || (run ? run.stopped : learning)}
              onPress={run ? () => app.learner.stop(chatId) : learnNow}
            />
            {ran && !learning ? <Note text={ran} tone="ok" /> : null}
          </Fragment>
        ) : null}
      </Section>
      {choice ? (
        <Section title={REVIEW_TITLE}>
          <Note text={REVIEW_NOTE} />
          {reviewing ? (
            <View gap={6}>
              <Progress value={reviewing.total ? (100 * reviewing.done) / reviewing.total : 0} />
              <Note
                text={
                  reviewing.total
                    ? `${reviewing.total}번 중 ${reviewing.done}번 살펴봤습니다. 끝까지 살펴본 뒤 한꺼번에 저장합니다.`
                    : '살펴볼 기억을 세는 중입니다.'
                }
              />
            </View>
          ) : (
            <Note text={REVIEW_COST} />
          )}
          <Button
            variant="outline"
            size="default"
            fullWidth
            label={reviewing ? (reviewing.stopped ? '멈추는 중...' : '멈추기') : REVIEW_ACTION}
            disabled={!owned || learning || !!reviewing?.stopped}
            onPress={reviewing ? () => app.learner.stop(chatId) : review}
          />
          {reviewed && !reviewing ? (
            <Note
              text={reviewedText(reviewed)}
              tone={reviewed.state === 'failed' ? 'error' : 'ok'}
            />
          ) : null}
        </Section>
      ) : null}
      <Section title={MODEL_TITLE}>
        <LinkRow
          label={SHARED_ROW}
          desc="자동 학습과 턴 수, 최근 제외, AI 연결과 모델을 고릅니다."
          onPress={() => sharedScreen.open({ app, chatId })}
        />
      </Section>
    </Fragment>
  );
}

const megabytes = (bytes: number) => `${Math.round(bytes / (1024 * 1024))}MB`;

const DownloadIcon = crackIcon('downloadStroke');
const RemoveIcon = crackIcon('trashStroke');
const CancelIcon = crackIcon('cancelStroke');

function useSemantic(app: App) {
  return useStored(app.semantic, () => app.semantic?.state());
}

/** Where a room's entries are in getting vectors of the chosen model, in a line without its name, and whether that is a problem. */
function indexLine(status: IndexStatus): { text: string; tone?: 'error' } {
  switch (status.kind) {
    case 'off':
      return { text: '꺼짐 · 낱말로 찾음' };
    case 'paused':
      return { text: `멈춤 · ${status.why}`, tone: 'error' };
    case 'building':
      return { text: `준비 중 ${status.done}/${status.total} · 준비된 기억만 찾음` };
    case 'failed':
      return { text: `오류 · ${status.error}`, tone: 'error' };
    case 'ready':
      return { text: `준비 완료 · 기억 ${status.total}개를 의미 검색` };
    case 'stale':
      return { text: `기억 ${status.left}개 준비 전 · 준비된 기억만 찾음` };
    case 'changed':
      return { text: '모델이 바뀌어 다시 준비해야 함 · 채팅을 열면 준비' };
    case 'unknown':
      return { text: '채팅을 열면 준비 상태를 확인' };
  }
}

/** One encoder pack that runs on the device: whether it is here, whether chats use it, and its download or removal. */
function DevicePack(props: { app: App; state: PackState; used: boolean; source: boolean }) {
  const { Typo, View } = crack();
  const { state, used } = props;
  const semantic = props.app.semantic;
  if (!semantic) {
    return null;
  }
  const { pack, installed, downloading } = state;
  const size = megabytes(packBytes(pack));
  const status = installed
    ? `받음 · ${size}${used ? ' · 사용 중' : ''}`
    : downloading !== null
      ? `받는 중 ${megabytes(downloading)} / ${size}`
      : `${size} 내려받기 필요`;
  const [label, Icon, onPress]: [string, Component<IconProps>, () => void] =
    downloading !== null
      ? [`${pack.title} 받기 취소`, CancelIcon, () => semantic.cancel(pack.id)]
      : installed
        ? [`${pack.title} 삭제`, RemoveIcon, () => act(() => semantic.remove(pack.id))]
        : [`${pack.title} 내려받기`, DownloadIcon, () => void semantic.download(pack.id)];
  const disabled = !installed && downloading === null && !props.source;
  return (
    <View gap={8}>
      <View row items="center" gap={8}>
        <View flex gap={4}>
          <Typo size="sm" weight="medium">
            {pack.title}
          </Typo>
          <Note text={`${pack.note} ${status}`} />
        </View>
        <IconAction icon={Icon} label={label} disabled={disabled} onPress={onPress} />
      </View>
      {state.error ? <PackError app={props.app} state={state} /> : null}
    </View>
  );
}

/** Why a pack could not download or encode, with a way to try again. */
function PackError(props: { app: App; state: PackState }) {
  const { Button } = crack();
  const { pack, error } = props.state;
  return (
    <Fragment>
      <Note text={error || ''} tone="error" />
      <Button
        variant="outline"
        size="small"
        label={`${pack.title} 다시 시도`}
        onPress={() => props.app.semantic?.retry(pack.id)}
      />
    </Fragment>
  );
}

/** One encoder pack a provider runs: whether a connection reaches it, whether chats use it, and the connection every chat sends it on. */
function CloudPack(props: { app: App; state: PackState; used: boolean }) {
  const { Typo, View } = crack();
  const { state, used } = props;
  const { pack, installed } = state;
  const semantic = props.app.semantic;
  if (!semantic || !pack.cloud) {
    return null;
  }
  // The ai plugin as it runs, for the rows it hands out.
  const ai = props.app.ai && getAi();
  // The row under the note says why a pack cannot be sent, so the note says only that it is.
  const status = installed ? `AI 연결로 보냄${used ? ' · 사용 중' : ''}` : '';
  return (
    <View gap={8}>
      <View gap={4}>
        <Typo size="sm" weight="medium">
          {pack.title}
        </Typo>
        <Note text={`${pack.note} ${status}`.trim()} />
      </View>
      {ai ? (
        <ai.AiConnectionRow
          operation="embed"
          providers={pack.cloud.providers}
          choice={choiceOf(state.credential)}
          label={`${pack.title} AI 연결`}
          onChange={(_choice, connection) => {
            if (connection) {
              act(() => semantic.connect(pack.id, connection.id));
            }
          }}
        />
      ) : state.missing ? (
        <Note text={state.missing} />
      ) : null}
      {state.error ? <PackError app={props.app} state={state} /> : null}
    </View>
  );
}

/** The encoder packs every chat shares: the ones downloaded to this device, and the connections the cloud ones are sent on. */
function Packs(props: SharedParams) {
  const { app } = props;
  const state = useSemantic(app);
  useCredentials(app);
  const device = state?.available ? state.packs.filter((each) => !each.pack.cloud) : [];
  const cloud = state ? state.packs.filter((each) => each.pack.cloud) : [];
  return (
    <Fragment>
      <Section>
        <Note
          text={`의미 검색이 쓰는 모델입니다. 내려받은 모델과 클라우드 모델의 AI 연결은 모든 채팅이 함께 쓰고, 어느 모델을 쓸지는 ${SHARED_TITLE}의 의미 검색에서 고릅니다.`}
        />
      </Section>
      <Section title="내려받는 모델">
        <Note text="이 기기에서만 돌아가고, 쓰는 글을 어디로도 보내지 않습니다. 쓰던 모델을 삭제하면 의미 검색이 꺼집니다." />
        {!state || state.available === false ? (
          <Note text="이 앱에는 내려받는 모델을 돌리는 부분이 들어 있지 않습니다." tone="error" />
        ) : null}
        {state?.available && !state.source ? (
          <Note text="이 빌드에는 모델을 내려받을 주소가 정해져 있지 않습니다." tone="error" />
        ) : null}
        {state
          ? device.map((each) => (
              <DevicePack
                key={each.pack.id}
                app={app}
                state={each}
                used={state.chosen === each.pack.id}
                source={state.source}
              />
            ))
          : null}
      </Section>
      {state && cloud.length ? (
        <Section title="클라우드 모델">
          <Note text="기억과, 잠시 멈춘 뒤의 쓰는 글을 고른 AI 연결로 Google이나 OpenAI에 보냅니다. ‘AI 답변으로도 기억 찾기’나 ‘답변을 기억과 대조’를 켠 채팅은 AI의 답변도 보냅니다." />
          {cloud.map((each) => (
            <CloudPack
              key={each.pack.id}
              app={app}
              state={each}
              used={state.chosen === each.pack.id}
            />
          ))}
        </Section>
      ) : null}
    </Fragment>
  );
}

const packsScreen = defineScreen<SharedParams>('hyperthymesia/packs', (props) => (
  <Page {...props} title={PACKS_TITLE} content={() => <Packs {...props.route.params} />} />
));

/**
 * Which of the packs this device can use every chat finds memories by semantic search with, the
 * chosen one also while it cannot encode, and where the chats' entries are in getting its vectors.
 */
function SemanticChoice(props: { app: App; chatId?: string }) {
  const { app, chatId } = props;
  const { Button, Divider, RadioGroup, RadioItem, View } = crack();
  const state = useSemantic(app);
  const semantic = app.semantic;
  const usable = state
    ? state.packs.filter(
        (each) =>
          (each.installed && (state.available || each.pack.cloud)) || each.pack.id === state.chosen,
      )
    : [];
  const chosen = usable.find((each) => state?.chosen === each.pack.id)?.pack.id || '';
  const status = state ? indexStatus(state, chatId) : null;
  const line = status && indexLine(status);
  const others = state ? [...state.indexing.keys()].filter((each) => each !== chatId).length : 0;
  return (
    <Section title={SEMANTIC_TITLE}>
      <Note text={SEMANTIC_NOTE} />
      {state && !usable.length ? (
        <Note
          text={`쓸 수 있는 모델이 아직 없습니다. 아래 ${PACKS_TITLE}에서 모델을 내려받거나 클라우드 모델의 AI 연결을 고르면 여기서 켤 수 있습니다.`}
        />
      ) : null}
      {state && semantic && usable.length ? (
        <RadioGroup
          itemVariant="plain"
          gap={16}
          value={chosen}
          onChangeItem={(value) => act(() => semantic.choose(value || null))}
        >
          <RadioItem item={{ value: '', label: '사용 안 함' }} />
          {usable.map(({ pack }) => (
            <View key={pack.id} gap={8}>
              <RadioItem
                item={{
                  value: pack.id,
                  label: pack.title,
                  description: pack.cloud ? `${pack.note} AI 연결로 보냄` : pack.note,
                }}
              />
              {pack.id === chosen && status && line ? (
                <Fragment>
                  {status.kind === 'paused' || status.kind === 'failed' ? (
                    <Note text={line.text} tone="error" />
                  ) : chatId !== undefined ? (
                    <Note text={`이 채팅: ${line.text}`} />
                  ) : null}
                  {others ? (
                    <Note text={`${chatId !== undefined ? '다른 ' : ''}채팅 ${others}곳 준비 중`} />
                  ) : null}
                  {status.kind === 'failed' ? (
                    <Button
                      variant="outline"
                      size="small"
                      label="다시 시도"
                      onPress={() => semantic.retry(pack.id)}
                    />
                  ) : status.kind === 'paused' && pack.cloud ? (
                    <Note text={`${PACKS_TITLE}에서 이 모델의 AI 연결을 고르면 다시 준비합니다.`} />
                  ) : null}
                </Fragment>
              ) : null}
            </View>
          ))}
        </RadioGroup>
      ) : null}
      {state && semantic && chosen ? (
        <Fragment>
          <Divider />
          <SliderRow
            label={STRICTNESS_LABEL}
            desc={STRICTNESS_NOTE}
            value={state.strictness}
            options={STRICTNESSES.map((each) => [STRICTNESS_WORDS[each][0], each])}
            onChange={(strictness) => act(() => semantic.setStrictness(strictness))}
          />
          <Note text={STRICTNESS_WORDS[state.strictness][1]} />
        </Fragment>
      ) : null}
    </Section>
  );
}

const learningScreen = defineScreen<RoomParams>('hyperthymesia/learning', (props) => (
  <Page {...props} title={LEARN_NOW_TITLE} content={() => <Learning {...props.route.params} />} />
));

interface RoomState {
  learned: number;
  entities: number;
  rules: number;
  pinned: number;
  latest: LogItem | undefined;
}

function Room(props: RoomParams & { visits: number }) {
  const { app, chatId } = props;
  const { Switch } = crack();
  const owned = useOwned(app, chatId);
  const { choice, status } = useLearning(app, chatId);
  const { credentials } = useCredentials(app);
  const consentOwn = useStored(app.consents, () => app.consents.own(chatId));
  const consentCommon = useStored(app.consents, () => app.consents.common());
  const learnOwn = useStored(app.learning, () => app.learning.own(chatId));
  const learnCommon = useStored(app.learning, () => app.learning.common());
  const setLearnOwn = (on: boolean | null) =>
    act(async () => {
      if (on && !app.learning.model() && credentials.length) {
        await app.learning.setModel({ credential: credentials[0].id, model: '' });
      }
      await app.learning.setOwn(chatId, on);
    });
  const [state, reload] = useLoaded(async (): Promise<RoomState> => {
    await app.ready;
    const pins = await app.graph.pins(chatId);
    const { entries } = await app.view(chatId);
    const entities = entries.filter((entry) => entry.kind === 'entity').length;
    const learned = entries.filter((entry) => entry.source === LEARNED_SOURCE).length;
    const { items } = await app.changelog(chatId, 1);
    return {
      learned,
      entities,
      rules: entries.length - learned,
      pinned: pins.size,
      latest: items[0],
    };
  }, [status.through, props.visits]);
  const semantic = useSemantic(app);
  const index = semantic ? indexStatus(semantic, chatId) : null;
  const indexed = index && indexLine(index);
  const [opening, setOpening] = useState(false);
  const pending = useRef(false);
  const openMemory = () => {
    if (pending.current) {
      return;
    }
    pending.current = true;
    setOpening(true);
    const done = () => {
      pending.current = false;
      setOpening(false);
    };
    loadMemory(app, chatId).then(
      (loaded) => {
        done();
        memoryScreen.open({ app, chatId, loaded });
      },
      (error: unknown) => {
        done();
        showToast(errorMessage(error), 'error');
      },
    );
  };
  const reset = async () => {
    const pressed = await crack().showDialog({
      title: RESET_TITLE,
      description: RESET_NOTE,
      primaryLabel: '초기화',
      secondaryLabel: '취소',
      backdropDismiss: false,
    });
    if (pressed === 'primary') {
      act(() => app.reset(chatId), reload);
    }
  };
  const learning = !choice
    ? '꺼짐'
    : status.state === 'working'
      ? '배우는 중'
      : status.state === 'idle'
        ? `${choice.auto ? '' : '수동 · '}끝난 턴 ${status.waiting}개 대기 중`
        : status.note;
  return (
    <Fragment>
      <Section>
        {app.choices.everyRoom ? null : (
          <Switch
            label={OPT_IN_LABEL}
            disabled={owned === undefined}
            value={!!owned}
            onValueChange={(value) => act(() => app.choices.set(chatId, value), reload)}
          />
        )}
        <Note text={app.choices.everyRoom ? EVERY_ROOM_NOTE : OPT_IN_EFFECT_NOTE} />
      </Section>
      <Section title={OWN_TITLE}>
        <OwnRow
          label={CONSENT_LABEL}
          own={consentOwn}
          common={consentCommon}
          disabled={!owned}
          onChange={(on) => act(() => app.consents.setOwn(chatId, on))}
        />
        <OwnRow
          label={LEARN_LABEL}
          own={learnOwn}
          common={learnCommon}
          disabled={!owned || !credentials.length}
          onChange={setLearnOwn}
        />
      </Section>
      <Section title="기억 관리">
        <LinkRow
          label={MEMORY_TITLE}
          desc={state ? `배운 기억 ${state.learned}개 · 규칙 ${state.rules}개` : undefined}
          loading={opening}
          onPress={openMemory}
        />
        {app.asker ? (
          <LinkRow
            label={ASK_TITLE}
            desc="AI가 이 채팅의 기억을 찾아보고 답합니다."
            onPress={() => askScreen.open({ app, chatId })}
          />
        ) : null}
        <LinkRow
          label={GRAPH_TITLE}
          desc={state ? `인물·사물 ${state.entities}개` : undefined}
          onPress={() => graphScreen.open({ app, chatId })}
        />
        <LinkRow
          label={CHANGELOG_TITLE}
          desc={
            state
              ? state.latest
                ? `최근 ${whenOf(state.latest.at)} · ${CAUSES[state.latest.cause]}`
                : '아직 바뀐 적이 없습니다.'
              : undefined
          }
          onPress={() => changelogScreen.open({ app, chatId })}
        />
        <LinkRow
          label={COLLECTIONS_TITLE}
          desc={state ? `사용 중 ${state.pinned}개` : undefined}
          onPress={() => collectionsScreen.open({ app, chatId })}
        />
        <LinkRow
          label={SEMANTIC_TITLE}
          desc={
            index && indexed
              ? index.kind === 'off'
                ? indexed.text
                : `${index.pack.title} · ${indexed.text}`
              : undefined
          }
          tone={indexed?.tone}
          onPress={() => sharedScreen.open({ app, chatId })}
        />
        <DestructiveButton label={RESET_TITLE} onPress={reset} />
      </Section>
      <Section title="AI 학습">
        <LinkRow
          label={LEARN_NOW_TITLE}
          desc={learning}
          onPress={() => learningScreen.open({ app, chatId })}
        />
      </Section>
      <Section title={MODEL_TITLE}>
        <LinkRow
          label={SHARED_ROW}
          desc={connectionsOf(app.destinations())}
          onPress={() => sharedScreen.open({ app, chatId })}
        />
      </Section>
    </Fragment>
  );
}

/** The connections learning and the checks ask, in a line. */
function connectionsOf(sent: Destinations): string {
  const named = (to: Array<Destination>, what: string) =>
    to.length ? [`${what}: ${to[0].credential.name}`] : [];
  return (
    [
      ...named(sent.turns, '학습'),
      ...named(
        sent.replies.filter((each) => each.feature === 'replies'),
        '판단',
      ),
    ].join(' · ') || '메시지·답변 확인·학습·의미 검색 설정과 AI 연결'
  );
}

/** Every room's memory to a file in the Download folder, and back from a file the player picks. */
function Backup(props: SharedParams) {
  const { app } = props;
  const { userFiles } = app;
  const { Button } = crack();
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState<{ text: string; ok: boolean } | null>(null);
  const [password, setPassword] = useState('');
  if (!userFiles) {
    return null;
  }
  const run = (work: () => Promise<string | null>) => {
    setBusy(true);
    setResult(
      password ? { text: '암호를 처리하는 중... (1분 정도 걸릴 수 있습니다)', ok: true } : null,
    );
    work()
      .then(
        (text) => setResult(text ? { text, ok: true } : null),
        (error: unknown) => setResult({ text: errorMessage(error), ok: false }),
      )
      .finally(() => setBusy(false));
  };
  const exportFile = () =>
    run(async () => {
      const { text, file } = await app.exportMemories(password);
      const where = await userFiles.saveText(
        `${MEMORY_FORMAT}-${fileStamp(new Date())}${password ? '.age' : ''}.txt`,
        text,
        'text/plain',
      );
      return `${password ? '암호화해 ' : ''}채팅 ${file.tables.room.length}개, 규칙 모음 ${file.tables.collection.length}개를 저장했습니다: ${where}`;
    });
  const importFile = () =>
    run(async () => {
      const picked = await userFiles.openText();
      if (!picked) {
        return null;
      }
      const file = await app.readMemories(picked.text, password);
      const rooms = file.tables.room.length;
      const collections = file.tables.collection.length;
      const pressed = await crack().showDialog({
        title: BACKUP_TITLE,
        description: `${picked.name}${file.exportedAt ? ` (${whenOf(file.exportedAt)})` : ''}의 채팅 ${rooms}개와 규칙 모음 ${collections}개를 이 기기에 가져옵니다. 이 기기에 같은 채팅이나 규칙 모음이 있으면 파일의 내용으로 바뀝니다.`,
        primaryLabel: '가져오기',
        secondaryLabel: '취소',
      });
      if (pressed !== 'primary') {
        return null;
      }
      await app.importMemories(file);
      return `채팅 ${rooms}개와 규칙 모음 ${collections}개를 가져왔습니다.`;
    });
  return (
    <Section>
      <Note text={BACKUP_NOTE} />
      <TextRow
        label="비밀번호 (선택)"
        desc={PASSWORD_NOTE}
        value={password}
        secret
        disabled={busy}
        onChange={setPassword}
      />
      <ButtonRow>
        <Button
          variant="outline"
          size="default"
          label="파일로 내보내기"
          disabled={busy}
          onPress={exportFile}
        />
        <Button
          variant="outline"
          size="default"
          label="파일에서 가져오기"
          disabled={busy}
          onPress={importFile}
        />
      </ButtonRow>
      {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
    </Section>
  );
}

const backupScreen = defineScreen<SharedParams>('hyperthymesia/backup', (props) => (
  <Page {...props} title={BACKUP_TITLE} content={() => <Backup {...props.route.params} />} />
));

/** The collections this device has, each switched on or off for the room. */
function Collections(props: RoomParams & { wiki: boolean }) {
  const { app, chatId, wiki } = props;
  const { Button, Switch, View } = crack();
  const [collections, reload] = useLoaded(async () => {
    await app.ready;
    const pins = await app.graph.pins(chatId);
    const listed = [];
    for (const collection of await app.graph.collections()) {
      listed.push({
        collection,
        rules: (await app.graph.rules(collection.head)).length,
        pinned: pins.get(collection.id) ?? null,
      });
    }
    return listed;
  });
  return (
    <Fragment>
      <Section>
        <Note text="모음을 켜면 지금 버전이 이 채팅에 고정됩니다. 다른 채팅에서 고쳐도 이 채팅은 고정된 버전을 씁니다." />
        {collections && !collections.length ? (
          <Note text="아직 규칙 모음이 없습니다. 아래에서 만들면 여기서 켤 수 있습니다." />
        ) : null}
        {collections?.map(({ collection, rules, pinned }) => {
          const outdated = pinned !== null && pinned !== collection.head;
          return (
            <View key={collection.id} gap={8}>
              <Switch
                label={collection.title}
                description={`규칙 ${rules}개${outdated ? ' · 새 버전 있음' : ''}`}
                value={pinned !== null}
                onValueChange={(value) =>
                  act(() => app.pin(chatId, collection.id, value ? collection.head : null), reload)
                }
              />
              {outdated ? (
                <ButtonRow>
                  <Button
                    variant="outline"
                    size="small"
                    label={`${collection.title} 새 버전 쓰기`}
                    onPress={() =>
                      act(() => app.pin(chatId, collection.id, collection.head), reload)
                    }
                  />
                </ButtonRow>
              ) : null}
            </View>
          );
        })}
      </Section>
      <Section title={MODEL_TITLE}>
        <LinkRow
          label={LIBRARY_TITLE}
          desc="모음을 만들거나 지우고, 모음의 규칙을 고칩니다."
          onPress={() => libraryScreen.open({ app, chatId })}
        />
        {wiki ? (
          <LinkRow
            label={WIKI_TITLE}
            desc="이 스토리의 위키 문서를 골라 규칙으로 저장합니다."
            onPress={() => wikiScreen.open({ app, chatId })}
          />
        ) : null}
      </Section>
    </Fragment>
  );
}

/** The room's collections, read again on each visit, with whether its story has a wiki, asked once. */
function CollectionsPage(props: RoomParams & { visits: number }) {
  const { app, chatId, visits } = props;
  const [wiki] = useLoaded(() => app.hasWiki(chatId));
  return <Collections key={visits} app={app} chatId={chatId} wiki={wiki === true} />;
}

/** The collections this device has, for every room: each opens to its rules, and new ones are made here. */
function Library(props: SharedParams) {
  const { app, chatId } = props;
  const { Button } = crack();
  const [collections] = useLoaded(async () => {
    await app.ready;
    const listed = [];
    for (const collection of await app.graph.collections()) {
      listed.push({ collection, rules: (await app.graph.rules(collection.head)).length });
    }
    return listed;
  });
  return (
    <Section>
      <Note
        text={`모음을 고치면 새 버전이 생깁니다. 모음을 켜 둔 채팅은 그 채팅의 규칙 모음에서 새 버전 쓰기를 누를 때까지 고정된 버전을 씁니다.${chatId ? ' 지금 설정하던 채팅은 고친 모음을 쓰고 있으면 바로 새 버전으로 옮겨 갑니다.' : ''}`}
      />
      {collections && !collections.length ? <Note text="아직 규칙 모음이 없습니다." /> : null}
      {collections?.map(({ collection, rules }) => (
        <LinkRow
          key={collection.id}
          label={collection.title}
          desc={`규칙 ${rules}개`}
          onPress={() => collectionScreen.open({ app, chatId, collectionId: collection.id })}
        />
      ))}
      <Button
        variant="outline"
        size="default"
        fullWidth
        label="규칙 모음 만들기"
        onPress={() => {
          const taken = new Set(collections?.map(({ collection }) => collection.title));
          let number = taken.size + 1;
          while (taken.has(`규칙 모음 ${number}`)) {
            number++;
          }
          app.ready
            .then(() => app.graph.createCollection(`규칙 모음 ${number}`))
            .then(
              (created) => collectionScreen.open({ app, chatId, collectionId: created.id }),
              fail,
            );
        }}
      />
    </Section>
  );
}

const libraryScreen = defineScreen<SharedParams>('hyperthymesia/library', (props) => (
  <Page
    {...props}
    title={LIBRARY_TITLE}
    content={(visits) => <Library key={visits} {...props.route.params} />}
  />
));

const collectionsScreen = defineScreen<RoomParams>('hyperthymesia/collections', (props) => (
  <Page
    {...props}
    title={COLLECTIONS_TITLE}
    content={(visits) => <CollectionsPage visits={visits} {...props.route.params} />}
  />
));

const ORIGINS: Record<string, string> = {
  player: '플레이어가 말함',
  scene: '장면에서 확인',
  inferred: '대화에서 추론',
};
const PREDICATES: Record<string, string> = {
  held_by: '가진 사람',
  located_in: '있는 곳',
  relationship: '관계',
  address: SPEECH_TITLE,
};
const EDITED = '직접 고침';
const CUE_KINDS: Record<string, string> = {
  alias: '다른 이름',
  phrase: '표현',
  question: '질문',
  action: '행동',
  condition: '조건',
};

/**
 * What the room learned at `revision`, the phase of its promise, and the title of a node the room
 * knows. An authored rule is not learned, so it has neither.
 */
function learnedOf(view: RoomView, revision: number) {
  const known = view.known.find((each) => each.revision === revision);
  const phase =
    known &&
    view.known.find(
      (each) =>
        each.predicate === 'phase' &&
        each.roles.some((role) => role.name === 'subject' && role.target === known.nodeId),
    );
  const titleOf = (nodeId: string) =>
    view.known.find((each) => each.nodeId === nodeId)?.title || '';
  return { known, phase, titleOf };
}

/** What one entry shows when it is open, from what the room's view holds: nothing it filtered out. */
export function detailsOf(entry: Entry, view: RoomView, cited: Cited | undefined): Array<Detail> {
  const { known, phase, titleOf } = learnedOf(view, entry.revision);
  const kind = KINDS[entry.kind] || entry.kind;
  if (!known) {
    return [
      { label: '종류', value: kind },
      { label: '출처', value: `규칙 모음 · ${entry.source}` },
      { label: '버전', value: `r${entry.revision} · 이 채팅에 고정된 버전` },
    ];
  }
  const value =
    known.kind === 'state' && known.value
      ? `${PREDICATES[known.predicate] || known.predicate} = ${titleOf(known.value) || known.value}`
      : '';
  const details: Array<Detail> = [
    {
      label: '종류',
      value: [kind, phase ? PHASES[phase.value || ''] || phase.value : value]
        .filter(Boolean)
        .join(' · '),
    },
  ];
  const how = known.edited ? EDITED : ORIGINS[known.origin];
  if (how) {
    details.push({ label: '확인한 방법', value: how });
  }
  const roles = known.roles.flatMap((role) =>
    titleOf(role.target) ? [`${ROLE_NAMES[role.name] || role.name} · ${titleOf(role.target)}`] : [],
  );
  if (roles.length) {
    details.push({ label: '관련 인물·물건', value: roles });
  }
  for (const { pos, quote } of cited?.quotes || []) {
    details.push({ label: '근거', value: `메시지 ${pos}`, quote });
  }
  if (cited?.cues.length) {
    details.push({
      label: '찾는 말',
      value: cited.cues.map((cue) => `${cue.term} · ${CUE_KINDS[cue.kind] || cue.kind}`),
    });
  }
  const earlier = known.earlier ? ` · 이전 버전 ${known.earlier}개` : '';
  details.push({
    label: '버전',
    value: `r${known.revision}${earlier} · ${known.edited ? EDITED : `메시지 ${known.pos}에서 ${known.earlier ? '바뀜' : '배움'}`}`,
  });
  return details;
}

interface MemoryParams extends RoomParams {
  /** The one entry to show, open, by its node. */
  focus?: string;
  /** What the screen shows, read before it opened, so it opens with its entries in place. */
  loaded?: MemoryState;
}

type MemoryState = Awaited<ReturnType<typeof loadMemory>>;

/** What the room remembers, with the messages each entry cites and the last message it learned from. */
async function loadMemory(app: App, chatId: string) {
  await app.ready;
  const room = await app.graph.room(chatId);
  const learned = room && (await app.graph.chain(room.head)).find((step) => step.learned);
  const view = await app.view(chatId);
  const entries = new Set(view.entries.map((entry) => entry.nodeId));
  /** The promises that were kept or dropped, which are no entries: they open only by themselves. */
  const closed = view.known
    .filter((row) => row.kind === 'promise' && !entries.has(row.nodeId))
    .map(({ revision, nodeId, kind, title, body }): Entry => ({
      revision,
      nodeId,
      kind,
      title,
      body,
      source: LEARNED_SOURCE,
    }));
  return {
    view,
    closed,
    cited: await app.cited(
      chatId,
      [...view.entries, ...closed].map((entry) => entry.revision),
    ),
    learnedThrough: learned?.throughPos ?? 0,
  };
}

/** How far the chat was learned, as stored, and what keeps the memories from following it now. */
function LearnedNote(props: RoomParams & { through: number }) {
  const { app, chatId, through } = props;
  const owned = useOwned(app, chatId);
  const { choice, status } = useLearning(app, chatId);
  const { loaded, credentials } = useCredentials(app);
  const connected = !loaded || credentials.some((each) => each.id === choice?.credential);
  const frozen =
    owned === false
      ? '이 채팅에서 Hyperthymesia가 꺼져 있어'
      : !choice
        ? '대화에서 배우기가 꺼져 있어'
        : !connected
          ? '고른 AI 연결이 없어'
          : status.state === 'paused' || status.state === 'blocked'
            ? '배우기가 멈춰 있어'
            : '';
  const learned = through
    ? `메시지 ${through}까지 배운 내용입니다.`
    : '아직 대화에서 배운 내용이 없습니다.';
  const next = frozen
    ? `${frozen} 그 뒤의 대화는 반영되지 않습니다.`
    : status.state === 'working'
      ? '그 뒤의 대화를 배우는 중입니다.'
      : status.waiting
        ? `끝난 턴 ${status.waiting}개는 아직 반영되지 않았습니다.`
        : '';
  return <Note text={[learned, next].filter(Boolean).join(' ')} />;
}

/** The two lists of the memory page, as Crack's own filters look. */
function MemoryFilter(props: { current: boolean; onChange(current: boolean): void }) {
  const { Button, Chip = Button, View } = crack();
  return (
    <View row gap={8} ph={20} pt={16}>
      {[false, true].map((current) => (
        <Chip
          key={String(current)}
          label={current ? CURRENT_LABEL : '전체'}
          variant={current === props.current ? 'primary' : 'outline'}
          accessibilityRole="button"
          accessibilityState={{ selected: current === props.current }}
          onPress={() => props.onChange(current)}
        />
      ))}
    </View>
  );
}

/**
 * What the room remembers: the rules of its collections and what it learned, as the composer sees
 * them. Each opens to its details, and to editing them. 지금 상태 keeps only what still holds, in
 * groups. With `focus`, only that entry shows, open.
 */
function Memory(props: MemoryParams & { navigation: Navigation }) {
  const { app, chatId, navigation } = props;
  const { Button, Divider, InputBar, NavigationHeader, View } = crack();
  const visits = useVisits(navigation);
  const { status } = useLearning(app, chatId);
  const [open, setOpen] = useState<ReadonlySet<string>>(new Set(props.focus ? [props.focus] : []));
  const [focus, setFocus] = useState(props.focus);
  const [removed, setRemoved] = useState<Entry | null>(null);
  const [query, setQuery] = useState('');
  const [filtered, setFiltered] = useState(false);
  // A room that does not learn takes up a fork's checkpoint without moving `through`.
  const prepared = useStored(app.sessions, () => app.sessions.view(chatId));
  const [state, reload] = useLoaded(
    () => loadMemory(app, chatId),
    [status.through, prepared, visits],
    props.loaded,
  );
  const toggle = (nodeId: string) => setOpen((before) => toggled(before, nodeId));
  const edit = (entry: Entry) => {
    if (entry.collectionId) {
      ruleScreen.open({ app, chatId, collectionId: entry.collectionId, nodeId: entry.nodeId });
    } else {
      memoryEditScreen.open({ app, chatId, revision: entry.revision });
    }
  };
  const sections = state && !focus && !filtered && !query.trim() ? state.view : null;
  const standing = sections?.standing ?? [];
  const speech = sections?.speech ?? [];
  const shown =
    state &&
    (focus
      ? [...state.view.entries, ...state.closed].filter((entry) => entry.nodeId === focus)
      : query.trim()
        ? state.view.find(query)
        : state.view.entries.filter(
            (entry) => !standing.includes(entry) && !speech.includes(entry),
          ));
  const remove = (entry: Entry) =>
    act(
      () => app.amend(chatId, [{ from: entry.revision, put: null }], 'delete').finally(reload),
      () => setRemoved(entry),
    );
  const restore = (entry: Entry) =>
    act(
      () => app.amend(chatId, [{ from: entry.revision, put: {} }], 'restore'),
      () => (setRemoved(null), reload()),
    );
  const pin = (entry: Entry, put: 'pin' | 'unpin') =>
    act(() => app.amend(chatId, [{ from: entry.revision, put }], 'edit').finally(reload));
  const searchable = !!state?.view.entries.length && !focus;
  const current = useMemo(
    () => (state && filtered && searchable ? currentOf(state.view) : null),
    [state, filtered, searchable],
  );
  const groups = current?.flatMap(({ title, rows }) => {
    const found = rows.filter(({ entry }) => shown?.includes(entry));
    return found.length ? [{ title, rows: found }] : [];
  });
  const header = searchable ? (
    <NavigationHeader
      variant="back"
      divider
      onBackPress={() => navigation.goBack()}
      title={
        <View style={{ paddingRight: 12 }}>
          <InputBar
            placeholder="기억 검색"
            accessibilityLabel="기억 검색"
            value={query}
            onChangeText={setQuery}
          />
        </View>
      }
    />
  ) : undefined;
  const rowOf = (
    entry: Entry,
    index: number,
    about = `${KINDS[entry.kind] || entry.kind} · ${entry.source}`,
    namesakes: ReadonlyArray<string> = [],
  ) => {
    if (!state) {
      return null;
    }
    const expanded = open.has(entry.nodeId);
    const listed = state.view.standing.includes(entry);
    return (
      <View key={entry.revision} gap={8}>
        {index ? <Divider /> : null}
        <LinkRow
          label={entry.title}
          desc={[expanded ? about : `${about} · ${entry.body}`, ...namesakes].join('\n')}
          expanded={expanded}
          onPress={() => toggle(entry.nodeId)}
        />
        {expanded ? (
          <Fragment>
            <Details
              body={entry.body}
              details={detailsOf(entry, state.view, state.cited.get(entry.revision))}
            />
            <ButtonRow>
              <Button variant="outline" size="small" label="수정" onPress={() => edit(entry)} />
              {state.view.entries.includes(entry) && !entry.collectionId ? (
                <Button
                  variant="outline"
                  size="small"
                  label={listed ? UNLIST_ACTION : PIN_ACTION}
                  onPress={() => pin(entry, listed ? 'unpin' : 'pin')}
                />
              ) : null}
              {entry.collectionId ? null : (
                <Button variant="outline" size="small" label="삭제" onPress={() => remove(entry)} />
              )}
              {entityOf(state.view, entry) ? (
                <Button
                  variant="outline"
                  size="small"
                  label={AROUND_ACTION}
                  onPress={() => graphScreen.open({ app, chatId, focus: entry.nodeId })}
                />
              ) : null}
            </ButtonRow>
          </Fragment>
        ) : null}
      </View>
    );
  };
  return (
    <ScreenPage
      title={MEMORY_TITLE}
      navigation={navigation}
      header={header}
      banner={searchable ? <MemoryFilter current={filtered} onChange={setFiltered} /> : undefined}
    >
      {state && standing.length ? (
        <Section title={STANDING_TITLE}>
          <Note text={STANDING_NOTE} />
          {standing.map((entry, index) =>
            rowOf(entry, index, LISTED_BY[learnedOf(state.view, entry.revision).known?.list || '']),
          )}
        </Section>
      ) : null}
      {speech.length ? (
        <Section title={SPEECH_TITLE}>
          <Note text={SPEECH_NOTE} />
          {speech.map((entry, index) => rowOf(entry, index))}
        </Section>
      ) : null}
      <Section>
        {current && state ? (
          <LearnedNote app={app} chatId={chatId} through={state.learnedThrough} />
        ) : null}
        {removed ? (
          <View row items="center" gap={12}>
            <View flex>
              <Note text={`“${removed.title}”을 지웠습니다.`} />
            </View>
            <Button
              variant="outline"
              size="small"
              label="되돌리기"
              onPress={() => restore(removed)}
            />
          </View>
        ) : null}
        {state && !state.view.entries.length ? (
          <Note text="켜 둔 모음의 규칙도, 대화에서 배운 것도 아직 없습니다." />
        ) : null}
        {focus ? (
          <Button
            variant="outline"
            size="small"
            label="모든 기억 보기"
            onPress={() => setFocus(undefined)}
          />
        ) : null}
        {(groups || shown)?.length === 0 && query.trim() && !focus ? (
          <Note text="찾는 기억이 없습니다." />
        ) : null}
        {current && !current.length && !query.trim() ? (
          <Note text="지금 남아 있는 상태나 약속이 없습니다." />
        ) : null}
        {shown && !shown.length && focus ? <Note text="이 기억은 이제 없습니다." /> : null}
        {current ? null : shown?.map((entry, index) => rowOf(entry, index))}
      </Section>
      {groups?.map(({ title, rows }) => (
        <Section key={title} title={title}>
          {rows.map(({ entry, about, namesakes }, index) => rowOf(entry, index, about, namesakes))}
        </Section>
      ))}
    </ScreenPage>
  );
}

interface MemoryEditParams extends RoomParams {
  revision: number;
}

const PHASE_OPTIONS = Object.entries(PHASES).map(([value, label]): Option => [label, value]);

/** A learned entry's text, cues, and the promise's phase or the state's holder or place, as the player corrects them. */
function MemoryEditor(
  props: MemoryEditParams & { view: RoomView; cited: Cited | undefined; back: () => void },
) {
  const { app, chatId, view } = props;
  const { Button, Pressable, Typo, View } = crack();
  const { known, phase, titleOf } = learnedOf(view, props.revision);
  const valueRole = known?.kind === 'state' ? VALUE_ROLE[known.predicate] : undefined;
  const [title, setTitle] = useState(known?.title || '');
  const [body, setBody] = useState(known?.body || '');
  const [phaseValue, setPhaseValue] = useState(phase?.value || '');
  const [value, setValue] = useState(known?.value || '');
  /** The text as the last choice of a holder or place left it, and the text it was made from. */
  const [renamed, setRenamed] = useState<{
    title: string;
    body: string;
    from: { value: string; title: string; body: string };
  } | null>(null);
  const [cues, setCues] = useState(props.cited?.cues || []);
  const [typed, setTyped] = useState('');
  if (!known) {
    return (
      <Section>
        <Note text={CHANGED_NOTE} />
      </Section>
    );
  }
  const people: Array<Option> = view.known
    .filter((each) => each.kind === 'entity')
    .map((each) => [each.title, each.nodeId]);
  const complete = !!title.trim() && !!body.trim();
  const addCue = () => {
    const term = typed.trim();
    if (term && !cues.some((cue) => cue.term === term)) {
      setCues([...cues, { kind: 'phrase', term }]);
    }
    setTyped('');
  };
  const changeValue = (next: string) => {
    // A second choice starts from the text before the first, unless the player wrote in it since.
    const from =
      renamed?.title === title && renamed.body === body ? renamed.from : { value, title, body };
    const [before, after] = [titleOf(from.value), titleOf(next)];
    const rename = (text: string) =>
      before && after && from.value !== next ? text.split(before).join(after) : text;
    const to = { title: rename(from.title), body: rename(from.body) };
    setTitle(to.title);
    setBody(to.body);
    setRenamed({ from, ...to });
    setValue(next);
  };
  const unnamed =
    valueRole && value !== known.value && titleOf(value) && !body.includes(titleOf(value));
  const save = () => {
    const roles = valueRole
      ? known.roles.map((role) => (role.name === valueRole ? { ...role, target: value } : role))
      : undefined;
    const changes: Array<Amendment> = [
      {
        from: known.revision,
        put: {
          title: title.trim(),
          body: body.trim(),
          value: valueRole ? value : undefined,
          roles,
          cues,
        },
      },
    ];
    if (phase && phaseValue !== phase.value) {
      changes.push({
        from: phase.revision,
        put: { title: `${title.trim()} · ${phaseValue}`, value: phaseValue },
      });
    }
    act(() => app.amend(chatId, changes, 'edit'), props.back);
  };
  return (
    <Section>
      <TextRow label="제목" value={title} onChange={setTitle} />
      <TextRow
        label="내용"
        desc="기억에 그대로 쓰일 한두 문장"
        value={body}
        onChange={setBody}
        multiline
      />
      {phase ? (
        <SelectRow
          label="약속 단계"
          desc="지킴이나 그만둠으로 바꾸면 더는 떠올리지 않습니다."
          value={phaseValue}
          options={PHASE_OPTIONS}
          onChange={setPhaseValue}
        />
      ) : null}
      {valueRole ? (
        <SelectRow
          label={ROLE_NAMES[valueRole] || valueRole}
          desc="이 채팅이 아는 인물 가운데서 고릅니다."
          value={value}
          options={people}
          onChange={changeValue}
        />
      ) : null}
      {valueRole && value !== known.value ? (
        <Note
          text={
            unnamed
              ? `내용에 “${titleOf(value)}”이(가) 없습니다. 메시지에는 내용이 그대로 붙으니, 내용을 고쳐 주세요.`
              : '내용과 제목의 이름도 함께 바꿨습니다. 메시지에는 내용이 그대로 붙으니, 문장을 확인해 주세요.'
          }
        />
      ) : null}
      <View gap={8}>
        <Typo size="sm" weight="medium">
          찾는 말
        </Typo>
        <Note text="입력창에서 이 말이 나오면 떠올립니다. 보내지는 않습니다." />
        {cues.length ? (
          <View row gap={4} style={{ flexWrap: 'wrap' }}>
            {cues.map((cue) => (
              <Pressable
                key={cue.term}
                row
                items="center"
                gap={4}
                border
                rounded={6}
                ph={6}
                accessibilityRole="button"
                accessibilityLabel={`${cue.term} 빼기`}
                onPress={() => setCues(cues.filter((each) => each !== cue))}
              >
                <Typo size="xs">{`${cue.term} · ${CUE_KINDS[cue.kind] || cue.kind}`}</Typo>
                <Typo size="xs" fontColor="mutedForeground">
                  ×
                </Typo>
              </Pressable>
            ))}
          </View>
        ) : null}
        <TextRow placeholder="새 찾는 말" value={typed} onChange={setTyped} />
        <Button
          variant="outline"
          size="small"
          label="찾는 말 추가"
          disabled={!typed.trim()}
          onPress={addCue}
        />
      </View>
      <Note text="근거와 관련 인물은 대화에서 배운 그대로 남습니다. 앞선 메시지를 고치거나 다시 생성해 대화가 되감기면, 그 뒤에 한 수정도 함께 되돌아갑니다." />
      <Button label="저장" size="default" disabled={!complete} onPress={save} />
    </Section>
  );
}

function MemoryEditPage(props: MemoryEditParams & { back: () => void }) {
  const [state] = useLoaded(async () => {
    const view = await props.app.view(props.chatId);
    return {
      view,
      cited: (await props.app.cited(props.chatId, [props.revision])).get(props.revision),
    };
  });
  if (!state) {
    return null;
  }
  return <MemoryEditor {...props} view={state.view} cited={state.cited} />;
}

const memoryEditScreen = defineScreen<MemoryEditParams>('hyperthymesia/memory-edit', (props) => (
  <Page
    {...props}
    title="기억 수정"
    content={() => (
      <MemoryEditPage {...props.route.params} back={() => props.navigation.goBack()} />
    )}
  />
));

const memoryScreen = defineScreen<MemoryParams>('hyperthymesia/memory', (props) => (
  <Memory {...props.route.params} navigation={props.navigation} />
));

const askScreen = defineScreen<RoomParams>('hyperthymesia/ask', ({ navigation, route }) => (
  <Ask
    {...route.params}
    title={ASK_TITLE}
    navigation={navigation}
    onOpen={(nodeId) => memoryScreen.open({ ...route.params, focus: nodeId })}
    onSettings={() => sharedScreen.open(route.params)}
  />
));

interface GraphParams extends RoomParams {
  /** The node of the memory to show: the card that lists it starts open. */
  focus?: string;
}

/**
 * The room's memories as a graph: a card for each person and thing, which opens in place to list the
 * memories that a link the store holds joins to it. Pressing a memory opens its details over this
 * screen, so going back returns here.
 */
function Graph(props: GraphParams & { navigation: Navigation }) {
  const { app, chatId, focus, navigation } = props;
  const { Divider, NavigationHeader, View } = crack();
  const Layout = keyboardScreenLayout();
  const { through } = useLearning(app, chatId).status;
  const visits = useVisits(navigation);
  const [view] = useLoaded(() => app.view(chatId), [through, visits]);
  const parts = useMemo(findGraphParts, []);
  const start = useMemo(() => {
    const entry = view?.entries.find(({ nodeId }) => nodeId === focus);
    return view && entry ? entityOf(view, entry)?.nodeId : undefined;
  }, [view, focus]);
  const [toggled, setToggled] = useState<string | null | undefined>(undefined);
  const open = (toggled === undefined ? start : toggled) || undefined;
  const graph = useMemo(() => view && graphOf(view), [view]);
  const before = useRef<GraphLayout | null>(null);
  const layout = useMemo(
    () =>
      parts && graph?.entities.length ? layOut(parts.dagre, graph, open, before.current) : null,
    [parts, graph, open],
  );
  useEffect(() => {
    before.current = layout;
  }, [layout]);
  return (
    <Layout>
      <NavigationHeader
        variant="modal"
        title={GRAPH_TITLE}
        divider
        onBackPress={() => navigation.goBack()}
      />
      <View ph={20} pv={12} gap={8}>
        {!parts ? (
          <Note text="이 버전의 크랙에서는 그래프를 그릴 수 없습니다." />
        ) : !view ? (
          <Spinner />
        ) : !layout ? (
          <Note text="인물이나 사물을 아직 배우지 않았습니다. 대화에서 배우면 여기에 나타납니다." />
        ) : focus && !start ? (
          <Note text="이 기억은 이제 그래프에 없습니다." />
        ) : (
          <Note text="인물·사물을 누르면 이어진 기억이 펼쳐지고, 함께 나오지 않는 것은 회색이 됩니다. 선은 같은 기억에 가장 많이 함께 나온 사이를 잇습니다." />
        )}
      </View>
      <Divider />
      {parts && layout ? (
        <GraphCanvas
          parts={parts}
          layout={layout}
          marked={focus}
          onToggle={({ nodeId }) => setToggled(nodeId === open ? null : nodeId)}
          onOpen={(entry) => memoryScreen.open({ app, chatId, focus: entry.nodeId })}
        />
      ) : null}
    </Layout>
  );
}

const graphScreen = defineScreen<GraphParams>('hyperthymesia/graph', (props) => (
  <Graph {...props.route.params} navigation={props.navigation} />
));

const CAUSES: Record<LogItem['cause'], string> = {
  learn: '자동 학습',
  learn_now: '지금 배우기',
  review: REVIEW_TITLE,
  edit: EDITED,
  delete: '삭제',
  restore: '되돌리기',
  pin: COLLECTIONS_TITLE,
  rewind: '대화 되감기',
  forget: '지운 메시지 반영',
  reset: '기억 초기화',
};
const CHANGES: Record<EntryChange['change'], string> = {
  added: '추가',
  changed: '바뀜',
  removed: '빠짐',
};
/** How many steps the history shows at first, and how many more each press adds. */
const CHANGELOG_PAGE = 20;

/** When a step happened, for the player, in the device's time zone. */
function whenOf(at: number): string {
  const date = new Date(at);
  const year = date.getFullYear() === new Date().getFullYear() ? '' : `${date.getFullYear()}년 `;
  return `${year}${date.getMonth() + 1}월 ${date.getDate()}일 ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
}

/** The one thing a step changed, if it was one: an entry, or without any its place on the standing list. */
export const onlyChangeOf = ({ changes, list }: LogItem): EntryChange | undefined => {
  const told = changes.length ? changes : list;
  return told.length === 1 ? told[0] : undefined;
};

/** What a step did, as its row's title: what caused it and what it touched. */
export function headlineOf(item: LogItem): string {
  const cause = CAUSES[item.cause];
  if (item.rewound) {
    return `${cause} · 메시지 ${item.rewound.from}부터`;
  }
  if (item.messages) {
    return `${cause} · 메시지 ${item.messages.from}~${item.messages.through}`;
  }
  if (item.collections?.length) {
    const what = item.collections.map(
      ({ title, was, release }) =>
        `${title} ${release === null ? '끔' : was === null ? '켬' : '새 버전'}`,
    );
    return `${cause} · ${what.join(', ')}`;
  }
  const only = onlyChangeOf(item);
  const what =
    only && !item.changes.length && item.cause === 'edit'
      ? only.change === 'added'
        ? PIN_ACTION
        : UNLIST_ACTION
      : cause;
  return only ? `${what} · ${only.entry.title}` : cause;
}

/** How many entries a step added, changed, and removed, and put on the standing list or took off it. */
export function countsOf(item: LogItem): string {
  if (item.cause === 'reset') {
    return '이전 기억을 모두 지움';
  }
  const counted = (changes: ReadonlyArray<EntryChange>) =>
    (['added', 'changed', 'removed'] as const)
      .flatMap((change) => {
        const count = changes.filter((each) => each.change === change).length;
        return count ? [`${CHANGES[change]} ${count}`] : [];
      })
      .join(' · ');
  const list = counted(item.list);
  return (
    [counted(item.changes), list && `${STANDING_TITLE} ${list}`].filter(Boolean).join(' · ') ||
    '바뀐 기억 없음'
  );
}

/** One entry a step changed. It opens on the memory page while the room still remembers it. */
function ChangeRow(props: { change: EntryChange; present: boolean; onPress: () => void }) {
  const { Pressable, Typo, View } = crack();
  const { change, entry, before } = props.change;
  const was = before && before.body !== entry.body ? before.body : '';
  const content = (
    <View flex gap={2}>
      <View row items="center" gap={6}>
        <View border rounded={6} ph={6}>
          <Typo size="xs" fontColor={change === 'removed' ? 'mutedForeground' : undefined}>
            {CHANGES[change]}
          </Typo>
        </View>
        <View flex>
          <Typo size="sm" weight="medium" numberOfLines={1}>
            {entry.title}
          </Typo>
        </View>
      </View>
      <Typo size="xs" fontColor="mutedForeground" numberOfLines={2}>
        {entry.body}
      </Typo>
      {was ? (
        <Typo size="xs" fontColor="mutedForeground" numberOfLines={2}>
          {`이전: ${was}`}
        </Typo>
      ) : null}
      {props.present ? null : (
        <Typo size="xs" fontColor="mutedForeground">
          지금은 기억에 없음
        </Typo>
      )}
    </View>
  );
  if (!props.present) {
    return <View pv={4}>{content}</View>;
  }
  return (
    <Pressable
      row
      items="center"
      gap={12}
      pv={4}
      pressedEffect
      accessibilityRole="button"
      accessibilityLabel={`${CHANGES[change]} ${entry.title}`}
      onPress={props.onPress}
    >
      {content}
      <Typo size="sm" fontColor="mutedForeground">
        ›
      </Typo>
    </Pressable>
  );
}

interface ChangelogParams extends RoomParams {
  /** The one step to show, open, by its checkpoint. */
  focus?: number;
  /** Whether the list of every chat's memories opened it, where no learning starts. */
  listed?: boolean;
}

/**
 * How the room's memory changed, newest first, from its chain. Each step opens to the entries it
 * added, changed, or removed, and to taking the room back to it, but for the step the room is at.
 * With `focus`, only that step shows, open.
 */
function Changes(props: ChangelogParams & { visits: number }) {
  const { app, chatId } = props;
  const { Button, Divider, View } = crack();
  const { status } = useLearning(app, chatId);
  const [limit, setLimit] = useState(CHANGELOG_PAGE);
  const [focus, setFocus] = useState(props.focus);
  const [open, setOpen] = useState<ReadonlySet<number>>(
    new Set(props.focus === undefined ? [] : [props.focus]),
  );
  const [log, setLog] = useState<Changelog | null>(null);
  const [state, setState] = useState<'loading' | 'ready' | 'failed'>('loading');
  const [attempt, setAttempt] = useState(0);
  const retry = () => setAttempt(attempt + 1);
  useEffect(() => {
    let shown = true;
    setState('loading');
    app.changelog(chatId, limit, focus).then(
      (result) => {
        if (shown) {
          setLog(result);
          setState('ready');
        }
      },
      (error: unknown) => {
        if (shown) {
          setState('failed');
          fail(error);
        }
      },
    );
    return () => {
      shown = false;
    };
  }, [app, chatId, status.through, props.visits, limit, focus, attempt]);
  const toggle = (checkpoint: number) => setOpen((before) => toggled(before, checkpoint));
  const resetTo = async (item: LogItem) => {
    const pressed = await crack().showDialog({
      title: RESET_TO_TITLE,
      description: `‘${headlineOf(item)}’ (${whenOf(item.at)})\n${RESET_TO_NOTE}`,
      primaryLabel: '초기화',
      secondaryLabel: '취소',
      backdropDismiss: false,
    });
    if (pressed === 'primary') {
      act(() => app.resetTo(chatId, item.checkpoint, !props.listed), retry);
    }
  };
  if (!log || (!log.items.length && state !== 'ready')) {
    return (
      <Section>
        {state === 'loading' ? (
          <View row items="center" justify="center" gap={8}>
            <Spinner />
            <Note text="기억 변경 기록을 불러오는 중입니다." />
          </View>
        ) : (
          <Button variant="outline" label="다시 시도" onPress={retry} />
        )}
      </Section>
    );
  }
  return (
    <Section>
      {focus === undefined ? null : (
        <Button
          variant="outline"
          size="small"
          label="모든 변경 기록 보기"
          onPress={() => setFocus(undefined)}
        />
      )}
      {log.items.length ? null : (
        <Note
          text={
            focus === undefined
              ? '아직 바뀐 적이 없습니다. 대화에서 배우거나 기억을 고치면 여기에 남습니다.'
              : '이 변경은 이제 기록에 없습니다.'
          }
        />
      )}
      {log.items.map((item, index) => {
        const expanded = open.has(item.checkpoint);
        return (
          <View key={item.checkpoint} gap={8}>
            {index ? <Divider /> : null}
            <LinkRow
              label={headlineOf(item)}
              desc={`${item.summary ? `${item.summary}\n` : ''}${whenOf(item.at)} · ${countsOf(item)}`}
              expanded={expanded}
              onPress={() => toggle(item.checkpoint)}
            />
            {expanded ? (
              <View gap={8} pb={8}>
                {item.rewound ? (
                  <Note
                    text={`메시지 ${item.rewound.from}부터 대화가 수정, 삭제, 다시 생성으로 바뀌어, 그 뒤에 배운 것 ${item.rewound.learned}번${item.rewound.edits ? `과 직접 고친 것 ${item.rewound.edits}번` : ''}을 되돌렸습니다. 바뀐 턴은 다시 배웁니다.`}
                  />
                ) : null}
                {[item.changes, item.list].map((changes) =>
                  changes.length ? (
                    <View
                      key={changes === item.list ? 'list' : 'changes'}
                      bg="secondary"
                      rounded={12}
                      ph={14}
                      pv={8}
                      gap={4}
                    >
                      {changes === item.list ? <Note text={STANDING_TITLE} /> : null}
                      {changes.map((change) => (
                        <ChangeRow
                          key={`${change.change}:${change.entry.nodeId}`}
                          change={change}
                          present={log.present.has(change.entry.nodeId)}
                          onPress={() =>
                            memoryScreen.open({ app, chatId, focus: change.entry.nodeId })
                          }
                        />
                      ))}
                    </View>
                  ) : null,
                )}
                {item.checkpoint === log.head ? null : (
                  <DestructiveButton label={RESET_TO_TITLE} onPress={() => resetTo(item)} />
                )}
              </View>
            ) : null}
          </View>
        );
      })}
      {log.more || state === 'failed' ? (
        <Button
          variant="outline"
          size="default"
          fullWidth
          label={state === 'failed' ? '다시 시도' : '이전 기록 더 보기'}
          loading={state === 'loading'}
          onPress={state === 'failed' ? retry : () => setLimit(limit + CHANGELOG_PAGE)}
        />
      ) : null}
    </Section>
  );
}

const changelogScreen = defineScreen<ChangelogParams>('hyperthymesia/changelog', (props) => (
  <Page
    {...props}
    title={CHANGELOG_TITLE}
    content={(visits) => <Changes visits={visits} {...props.route.params} />}
  />
));

const roomScreen = defineScreen<RoomParams>('hyperthymesia/room', (props) => (
  <Page
    {...props}
    title={UI_TITLE}
    content={(visits) => <Room visits={visits} {...props.route.params} />}
  />
));

/** Whether Crack has a chat: not answered yet, yes, no, or it could not be asked. */
type Presence = 'asking' | 'here' | 'gone' | 'unknown';
interface Answer {
  presence: Presence;
  /** The name Crack gave, if it did. */
  name?: string;
}

/** How many chats Crack is asked about at once. */
const ASKS = 4;
/** How many memories a chat's row names. */
const NAMED_MEMORIES = 3;

/**
 * A chat with memories on this device. Pressing it opens its memories, or their history when that is
 * all it has left. The buttons under it are the history and forgetting them.
 */
function StoredChatRow(props: {
  app: App;
  chat: StoredChat;
  presence: Presence;
  onForgotten: () => void;
}) {
  const { app, chat, presence } = props;
  const { chatId, memories } = chat;
  const { Button, Pressable, View } = crack();
  const name = chat.name || (presence === 'asking' ? '이름 확인 중' : '이름을 모르는 채팅');
  const counted = memories.length
    ? `배운 기억 ${memories.length}개`
    : '지금 기억 없음 · 변경 기록만 있음';
  const newest = memories.slice(-NAMED_MEMORIES).reverse().join(', ');
  const gone = presence === 'gone';
  const title = gone ? REMOVE_TITLE : RESET_TITLE;
  const openHistory = () => changelogScreen.open({ app, chatId, listed: true });
  const forget = async () => {
    const pressed = await crack().showDialog({
      title,
      description: `‘${name}’\n${gone ? REMOVE_NOTE : CLEAR_NOTE}`,
      primaryLabel: gone ? '삭제' : '초기화',
      secondaryLabel: '취소',
      backdropDismiss: false,
    });
    if (pressed === 'primary') {
      act(() => (gone ? app.remove(chatId) : app.clear(chatId)), props.onForgotten);
    }
  };
  return (
    <Fragment>
      <View row>
        <Pressable
          flex
          pressedEffect
          accessibilityRole="button"
          accessibilityLabel={name}
          onPress={() => (memories.length ? memoryScreen.open({ app, chatId }) : openHistory())}
        >
          <ItemRow
            label={name}
            desc={`${counted}${chat.at ? ` · ${whenOf(chat.at)}` : ''}${newest ? `\n${newest}` : ''}`}
          />
        </Pressable>
      </View>
      <ButtonRow>
        <Button variant="outline" size="small" label={HISTORY_ACTION} onPress={openHistory} />
      </ButtonRow>
      <DestructiveButton label={title} onPress={forget} />
    </Fragment>
  );
}

/**
 * Every chat with memories on this device, those Crack no longer has apart. The list is the
 * device's own and shows at once; Crack is then asked for each chat's name, which also tells
 * whether it still has the chat. A chat it could not be asked about stays among the others.
 */
function StoredChats(props: { app: App; visits: number }) {
  const { app } = props;
  const { Button, Divider, View } = crack();
  const [chats, reload] = useLoaded(() => app.storedChats(), [props.visits]);
  const [answers, setAnswers] = useState<ReadonlyMap<string, Answer>>(new Map());
  const [round, setRound] = useState(0);
  const loaded = chats !== null;
  useEffect(() => {
    if (!chats) {
      return;
    }
    let shown = true;
    const showing = () => shown;
    const note = (chatId: string, answer: Answer) =>
      setAnswers((before) => new Map(before).set(chatId, answer));
    const waiting = chats
      .map((chat) => chat.chatId)
      .filter((chatId) => !['here', 'gone'].includes(answers.get(chatId)?.presence ?? ''));
    waiting.forEach((chatId) => note(chatId, { presence: 'asking' }));
    const ask = async () => {
      while (showing() && waiting.length) {
        const [chatId] = waiting.splice(0, 1);
        const answer = await app.names.ask(chatId).then(
          (name): Answer => (name === null ? { presence: 'gone' } : { presence: 'here', name }),
          (): Answer => ({ presence: 'unknown' }),
        );
        if (showing()) {
          note(chatId, answer);
        }
      }
    };
    void Promise.all(Array.from({ length: ASKS }, ask));
    return () => {
      shown = false;
    };
  }, [loaded, round]);
  if (!chats) {
    return null;
  }
  const presenceOf = (chat: StoredChat) => answers.get(chat.chatId)?.presence ?? 'asking';
  const gone = chats.filter((chat) => presenceOf(chat) === 'gone');
  const others = chats.filter((chat) => presenceOf(chat) !== 'gone');
  const unknown = chats.filter((chat) => presenceOf(chat) === 'unknown').length;
  const rows = (listed: ReadonlyArray<StoredChat>) =>
    listed.map((chat, index) => (
      <View key={chat.chatId} gap={8}>
        {index ? <Divider /> : null}
        <StoredChatRow
          app={app}
          chat={{ ...chat, name: answers.get(chat.chatId)?.name || chat.name }}
          presence={presenceOf(chat)}
          onForgotten={reload}
        />
      </View>
    ));
  return (
    <Fragment>
      <Section>
        <Note text={chats.length ? STORED_NOTE : '이 기기에 기억이 저장된 채팅이 없습니다.'} />
        {unknown ? (
          <Fragment>
            <Note text={`채팅 ${unknown}개가 크랙에 있는지 확인하지 못했습니다.`} tone="error" />
            <ButtonRow>
              <Button
                variant="outline"
                size="small"
                label="다시 확인"
                onPress={() => setRound(round + 1)}
              />
            </ButtonRow>
          </Fragment>
        ) : null}
        {rows(others)}
      </Section>
      {gone.length ? (
        <Section title={GONE_TITLE}>
          <Note text={GONE_NOTE} />
          {rows(gone)}
        </Section>
      ) : null}
    </Fragment>
  );
}

const storedChatsScreen = defineScreen<SharedParams>('hyperthymesia/stored-chats', (props) => (
  <Page
    {...props}
    title={STORED_TITLE}
    content={(visits) => <StoredChats app={props.route.params.app} visits={visits} />}
  />
));

interface CollectionParams extends SharedParams {
  collectionId: string;
}

/** The collection as it is now, with the rules of its newest release. */
async function loadCollection(
  app: App,
  collectionId: string,
): Promise<{ collection: Collection; rules: Array<Rule> } | null> {
  await app.ready;
  const collection = (await app.graph.collections()).find((each) => each.id === collectionId);
  return collection ? { collection, rules: await app.graph.rules(collection.head) } : null;
}

function CollectionRules(props: CollectionParams & { back: () => void }) {
  const { app, chatId, collectionId } = props;
  const { Button } = crack();
  const [state] = useLoaded(() => loadCollection(app, collectionId));
  if (!state) {
    return null;
  }
  const remove = async () => {
    const pressed = await crack().showDialog({
      title: DELETE_COLLECTION_TITLE,
      description: `이 모음과 규칙 ${state.rules.length}개를 지웁니다. 되돌릴 수 없습니다. 이 모음을 켜 둔 모든 채팅에서 규칙이 빠져 더는 떠올리지 않고, 모음을 켜고 끈 변경 기록도 사라집니다. 이미 보낸 메시지에 붙은 기억은 그대로 볼 수 있습니다.`,
      primaryLabel: '삭제',
      secondaryLabel: '취소',
      backdropDismiss: false,
    });
    if (pressed === 'primary') {
      act(() => app.deleteCollection(collectionId), props.back);
    }
  };
  return (
    <Fragment>
      <Section>
        <TextRow
          label="모음 이름"
          value={state.collection.title}
          onChange={(title) => {
            if (title.trim()) {
              app.graph.renameCollection(collectionId, title.trim()).catch(fail);
            }
          }}
        />
      </Section>
      <Section title="규칙">
        {state.rules.length ? null : <Note text="아직 규칙이 없습니다." />}
        {state.rules.map((rule) => (
          <LinkRow
            key={rule.nodeId}
            label={rule.title}
            desc={rule.body}
            onPress={() => ruleScreen.open({ app, chatId, collectionId, nodeId: rule.nodeId })}
          />
        ))}
        <Button
          variant="outline"
          size="default"
          fullWidth
          label="규칙 추가"
          onPress={() => ruleScreen.open({ app, chatId, collectionId })}
        />
      </Section>
      <Section>
        <DestructiveButton label={DELETE_COLLECTION_TITLE} onPress={remove} />
      </Section>
    </Fragment>
  );
}

const collectionScreen = defineScreen<CollectionParams>('hyperthymesia/collection', (props) => (
  <Page
    {...props}
    title={COLLECTIONS_TITLE}
    content={(visits) => (
      <CollectionRules
        key={visits}
        {...props.route.params}
        back={() => props.navigation.goBack()}
      />
    )}
  />
));

interface RuleParams extends CollectionParams {
  /** The rule to change. Without it the screen writes a new one. */
  nodeId?: string;
}

function RuleEditor(props: RuleParams & { collection: Collection; rule?: Rule; back: () => void }) {
  const { app, chatId, collection, rule } = props;
  const { Button } = crack();
  const [title, setTitle] = useState(rule?.title || '');
  const [body, setBody] = useState(rule?.body || '');
  const complete = !!title.trim() && !!body.trim();
  return (
    <Section>
      <TextRow label="제목" value={title} onChange={setTitle} placeholder="등대의 철문" />
      <TextRow
        label="내용"
        desc="기억에 그대로 쓰일 한두 문장"
        value={body}
        onChange={setBody}
        multiline
        placeholder="등대의 철문은 등대지기의 황동 열쇠로만 열린다."
      />
      <ButtonRow>
        <Button
          label="저장"
          size="default"
          disabled={!complete}
          onPress={() =>
            act(
              () =>
                app.edit(chatId ?? null, collection, rule?.nodeId, {
                  title: title.trim(),
                  body: body.trim(),
                }),
              props.back,
            )
          }
        />
        {rule ? (
          <Button
            variant="outline"
            size="default"
            label="삭제"
            onPress={() =>
              act(() => app.edit(chatId ?? null, collection, rule.nodeId, null), props.back)
            }
          />
        ) : null}
      </ButtonRow>
    </Section>
  );
}

function RulePage(props: RuleParams & { back: () => void }) {
  const [state] = useLoaded(() => loadCollection(props.app, props.collectionId));
  if (!state) {
    return null;
  }
  const rule = state.rules.find((each) => each.nodeId === props.nodeId);
  if (props.nodeId && !rule) {
    return (
      <Section>
        <Note text="이 규칙은 모음의 새 버전에서 삭제되어 고칠 수 없습니다." />
      </Section>
    );
  }
  return <RuleEditor {...props} collection={state.collection} rule={rule} />;
}

const ruleScreen = defineScreen<RuleParams>('hyperthymesia/rule', (props) => (
  <Page
    {...props}
    title={props.route.params.nodeId ? '규칙 수정' : '규칙 추가'}
    content={() => <RulePage {...props.route.params} back={() => props.navigation.goBack()} />}
  />
));

/** What reading the wiki came to. */
type WikiRead =
  | { state: 'reading'; pages: number }
  | { state: 'none' }
  | { state: 'failed'; error: string }
  | {
      state: 'read';
      story: StoryWiki['story'];
      /** The name of the collection the rules go in. */
      into: string;
      pages: Array<PageRules>;
      unread: number;
    };

/** The pages of the wiki of the chat's story, each with a switch, and importing the ones switched on. */
function Wiki(props: RoomParams & { back: () => void }) {
  const { app, chatId } = props;
  const { Button, Switch } = crack();
  const [read, setRead] = useState<WikiRead>({ state: 'reading', pages: 0 });
  const [picked, setPicked] = useState<ReadonlySet<string>>(new Set());
  const [saving, setSaving] = useState(false);
  useEffect(() => {
    let shown = true;
    const load = async (): Promise<WikiRead> => {
      const wiki = await app.wiki?.read(
        chatId,
        (pages) => shown && setRead({ state: 'reading', pages }),
        () => !shown,
      );
      if (!wiki) {
        return { state: 'none' };
      }
      const { story, unread } = wiki;
      const now = await loadCollection(app, wikiCollectionId(story.id));
      // A rule the collection already has stays as it is, so what the player changed in it is kept.
      const held = new Set(now?.rules.map((rule) => rule.title));
      const pages = wikiRules(wiki.pages)
        .filter((page) => page.rules.length)
        .map((page) => ({ ...page, rules: page.rules.filter((rule) => !held.has(rule.title)) }));
      return { state: 'read', story, into: now?.collection.title ?? story.name, pages, unread };
    };
    load().then(
      (loaded) => shown && setRead(loaded),
      (error: unknown) => shown && setRead({ state: 'failed', error: errorMessage(error) }),
    );
    return () => {
      shown = false;
    };
  }, []);
  if (read.state !== 'read') {
    return (
      <Section>
        {read.state === 'reading' ? (
          <Note text={`위키를 읽는 중입니다. 문서 ${read.pages}개를 읽었습니다.`} />
        ) : read.state === 'none' ? (
          <Note text="이 스토리에는 위키가 없습니다." />
        ) : (
          <Note text={`위키를 읽지 못했습니다: ${read.error}`} tone="error" />
        )}
      </Section>
    );
  }
  const open = read.pages.filter((page) => page.rules.length);
  const all = open.length > 0 && open.every((page) => picked.has(page.id));
  const rules = open.flatMap((page) => (picked.has(page.id) ? page.rules : []));
  return (
    <Fragment>
      <Section>
        <Note
          text={`${WIKI_NOTE} 규칙은 ‘${read.into}’ 모음에 들어가고, 이 채팅에서 바로 켜집니다.`}
        />
        {read.unread ? (
          <Note text={`문서 ${read.unread}개는 읽지 못해 목록에 없습니다.`} tone="error" />
        ) : null}
        <Button
          size="default"
          fullWidth
          label={rules.length ? `규칙 ${rules.length}개 가져오기` : '가져올 문서를 고르세요'}
          disabled={!rules.length}
          loading={saving}
          onPress={() => {
            setSaving(true);
            app.importWiki(chatId, read.story, rules).then(props.back, (error: unknown) => {
              setSaving(false);
              fail(error);
            });
          }}
        />
      </Section>
      <Section title="문서">
        {read.pages.length ? null : <Note text="위키에 가져올 글이 없습니다." />}
        {open.length > 1 ? (
          <Switch
            label="모두 고르기"
            value={all}
            onValueChange={(on) => setPicked(new Set(on ? open.map((page) => page.id) : []))}
          />
        ) : null}
        {read.pages.map((page) => (
          <Switch
            key={page.id}
            label={page.title}
            description={
              page.rules.length ? `규칙 ${page.rules.length}개` : '이미 모두 가져왔습니다.'
            }
            disabled={!page.rules.length}
            value={picked.has(page.id)}
            onValueChange={() => setPicked(toggled(picked, page.id))}
          />
        ))}
      </Section>
    </Fragment>
  );
}

const wikiScreen = defineScreen<RoomParams>('hyperthymesia/wiki', (props) => (
  <Page
    {...props}
    title={WIKI_TITLE}
    content={() => <Wiki {...props.route.params} back={() => props.navigation.goBack()} />}
  />
));

const SENT_LABELS: FeatureWords['data'] = {
  turns: '끝난 대화 턴',
  drafts: '쓰던 메시지',
  memories: '기억',
  replies: '답변',
  questions: '기억에 대한 질문',
};
const FEATURES: Record<Feature, string> = {
  learn: LEARN_LABEL,
  ask: ASK_TITLE,
  order: ORDER_LABEL,
  replies: REPLY_CHECK_LABEL,
  checks: '판단 모델 확인',
  semantic: SEMANTIC_TITLE,
};

/** The features that ask an AI connection, in this screen's words, with the page where the player chooses their connections. It opens without a chat. */
export const aiFeatures = (app: App): Array<AiFeature> =>
  app.features(
    {
      features: FEATURES,
      data: SENT_LABELS,
      sameAsLearning: SAME_AS_LEARNING,
    },
    { place: `앱 설정 > ${SHARED_TITLE}`, open: () => sharedScreen.open({ app }) },
  );

/** What sends to a destination and from which chats, in a line. */
function featureOf({ feature, pack, learnersOnly }: Destination): string {
  return [
    FEATURES[feature],
    ...(pack ? [pack.title] : []),
    ...(learnersOnly ? ['대화에서 배우는 채팅만'] : []),
    ...(feature === 'ask' ? [ASK_WHEN] : []),
  ].join(' · ');
}

/** Which AI connection and model gets completed turns, drafts, memories, and replies, as the choices are now. */
function Sent(props: { sent: Destinations }) {
  const { Typo, View } = crack();
  return (
    <View bg="secondary" rounded={12} ph={14} pv={12} gap={10}>
      {SENT.map((what) => (
        <View key={what} row gap={14}>
          <Typo size="xs" fontColor="mutedForeground" style={{ width: 84 }}>
            {SENT_LABELS[what]}
          </Typo>
          <View flex gap={6}>
            {props.sent[what].length ? (
              props.sent[what].map((each) => (
                <View key={`${each.feature}:${each.credential.id}:${each.model}`} gap={2}>
                  <Typo
                    size="xs"
                    weight="medium"
                  >{`${each.credential.name} · ${modelName(each.credential, each.model)}`}</Typo>
                  <Typo size="xs" fontColor="mutedForeground">
                    {featureOf(each)}
                  </Typo>
                </View>
              ))
            ) : (
              <Typo size="xs" weight="medium">
                보내지 않음
              </Typo>
            )}
          </View>
        </View>
      ))}
    </View>
  );
}

/**
 * What every chat shares: where the features send what, the AI connection and model rooms learn
 * with, the connection whose decision model checks ask, and the pages of what the device keeps for
 * all of them.
 */
function Shared(props: SharedParams & { visits: number }) {
  const { app, chatId } = props;
  const { Switch } = crack();
  // The ai plugin as it runs, for the picker it hands out.
  const ai = app.ai && getAi();
  const chosen = useLearnModel(app);
  const byDefault = useStored(app.choices, () => app.choices.byDefault());
  const consented = useStored(app.consents, () => app.consents.common());
  const inReply = useStored(app.inReply, () => app.inReply.common());
  const replyRecalling = useStored(app.replyRecalls, () => app.replyRecalls.common());
  const ordering = useStored(app.recallOrders, () => app.recallOrders.common());
  const replyChecking = useStored(app.replyChecks, () => app.replyChecks.common());
  const learning = useStored(app.learning, () => app.learning.common());
  const how = useStored(app.learning, () => app.learning.settings());
  const decider = useStored(app.decider, () => app.decider.credential());
  const decisionModel = useStored(app.decider, () => app.decider.model());
  const semantic = useSemantic(app);
  const { loaded, credentials } = useCredentials(app);
  const [kept] = useLoaded(async () => {
    await app.ready;
    return {
      chats: (await app.graph.stored()).length,
      collections: (await app.graph.collections()).length,
    };
  }, [props.visits]);
  const asked = chosen && credentials.find((each) => each.id === chosen.credential);
  const deciding = credentials.find((each) => each.id === (decider || chosen?.credential));
  const decidingProvider = ai && deciding && ai.decisionProviderOf(deciding.provider);
  const canDecide = decidable(credentials, decider || chosen?.credential) !== undefined;
  const lacks = !ai ? 'ai' : !canDecide ? 'decider' : null;
  const found = semantic?.packs.find(
    (each) => each.installed && each.pack.id === semantic.chosen,
  )?.pack;
  const where = found ? (found.cloud ? 'cloud' : 'device') : null;
  const toggle =
    (store: Pick<App['consents'], 'setCommon'>) =>
    (on: boolean): void =>
      act(() => store.setCommon(on));
  const learnEvery = (on: boolean) =>
    act(async () => {
      if (on && !chosen && credentials.length) {
        await app.learning.setModel({ credential: credentials[0].id, model: '' });
      }
      await app.learning.setCommon(on);
    });
  const learnHow = (next: Parameters<App['learning']['setSettings']>[0]) =>
    act(() => app.learning.setSettings(next));
  const sent = app.destinations();
  const installed = semantic ? semantic.packs.filter((each) => each.installed) : [];
  const packs = [
    `내려받은 모델 ${installed.filter((each) => !each.pack.cloud).length}개`,
    `연결된 클라우드 모델 ${installed.filter((each) => each.pack.cloud).length}개`,
  ].join(' · ');
  return (
    <Fragment>
      <Section title="데이터 전송 대상">
        <Sent sent={sent} />
        <Note text="기능마다 그 기능을 켠 채팅만 보내고, 기억에 대한 질문은 물을 때만 보냅니다. 여기에 없는 것은 이 기기 밖으로 나가지 않습니다." />
        {sent.learnerGone ? (
          <Note
            text="대화에서 배우는 AI 연결이 사라져 아무것도 배우지 않습니다. 아래에서 다시 골라 주세요."
            tone="error"
          />
        ) : null}
        {sent.deciderGone ? (
          <Note
            text="고른 판단 모델 연결을 쓸 수 없어 판단 모델 확인을 하지 않습니다. 아래에서 다시 골라 주세요."
            tone="error"
          />
        ) : null}
      </Section>
      {app.choices.everyRoom ? null : (
        <Section title="새 채팅">
          <Switch
            label={NEW_CHATS_LABEL}
            description={NEW_CHATS_NOTE}
            value={byDefault}
            onValueChange={(on) => act(() => app.choices.setDefault(on))}
          />
        </Section>
      )}
      <Section title="메시지에 기억 사용">
        <Switch
          label={CONSENT_LABEL}
          description={CONSENT_NOTE + OWN_NOTE}
          value={consented}
          onValueChange={toggle(app.consents)}
        />
        <Switch
          label={IN_REPLY_LABEL}
          description={IN_REPLY_NOTE}
          value={inReply}
          onValueChange={toggle(app.inReply)}
        />
        <Switch
          label={ORDER_LABEL}
          description={ORDER_NOTE}
          disabled={!canDecide}
          value={canDecide && ordering}
          onValueChange={toggle(app.recallOrders)}
        />
        <Switch
          label={REPLY_RECALL_LABEL}
          description={REPLY_RECALL_NOTE}
          value={replyRecalling}
          onValueChange={toggle(app.replyRecalls)}
        />
        {where ? <Note text={REPLY_RECALL_SEMANTIC[where]} /> : null}
      </Section>
      <Section title="답변 확인">
        <Switch
          label={REPLY_CHECK_LABEL}
          description={REPLY_CHECK_NOTE}
          disabled={lacks !== null}
          value={lacks === null && replyChecking}
          onValueChange={toggle(app.replyChecks)}
        />
        {lacks && (lacks === 'ai' || loaded) ? <Note text={REPLY_CHECK_LACKS[lacks]} /> : null}
        {where && !lacks ? <Note text={REPLY_CHECK_SEMANTIC[where]} /> : null}
      </Section>
      <Section title="AI 학습">
        <Switch
          label={LEARN_LABEL}
          description={LEARN_NOTE + OWN_NOTE}
          disabled={!credentials.length}
          value={learning}
          onValueChange={learnEvery}
        />
        {loaded && !credentials.length ? (
          <Note text={`AI 연결이 없습니다. ${SETTINGS_PLACE}에서 추가하면 켤 수 있습니다.`} />
        ) : null}
        {ai ? (
          <ai.AiModelPicker
            operation="generate"
            selection={{
              connection: choiceOf(chosen?.credential),
              model: chosen?.model ?? '',
              reasoning: chosen?.reasoning ?? 'default',
              reasoningBudget: chosen?.reasoningBudget,
            }}
            labels={{
              connection: 'AI 연결',
              model: '모델',
              defaultModel: `연결의 기본 모델${asked?.defaultModel ? ` (${asked.defaultModel})` : ''}`,
            }}
            onChange={(selection, connection) => {
              if (connection) {
                act(() =>
                  app.learning.setModel({
                    credential: connection.id,
                    model: selection.model,
                    reasoning: selection.reasoning ?? 'default',
                    reasoningBudget: selection.reasoningBudget ?? 2048,
                  }),
                );
              }
            }}
          />
        ) : (
          <Note text="AI 플러그인이 없는 앱이라 쓸 수 없습니다." />
        )}
        {app.agentic ? (
          <Switch
            label={AGENT_LABEL}
            description={AGENT_NOTE}
            value={how.agent}
            onValueChange={(agent) => learnHow({ agent })}
          />
        ) : null}
        <Switch
          label={AUTO_LABEL}
          description={
            how.auto
              ? `끝난 턴이 ${how.turns}개 모이면 한 번 보냅니다.`
              : '지금 배우기를 누를 때만 보냅니다.'
          }
          value={how.auto}
          onValueChange={(auto) => learnHow({ auto })}
        />
        {how.auto ? (
          <NumberRow
            label={TURNS_LABEL}
            value={how.turns}
            min={1}
            max={20}
            onChange={(turns) => learnHow({ turns })}
          />
        ) : null}
        <NumberRow
          label={HOLD_BACK_LABEL}
          value={how.holdBack}
          min={0}
          max={50}
          onChange={(holdBack) => learnHow({ holdBack })}
        />
      </Section>
      {app.semantic ? <SemanticChoice app={app} chatId={chatId} /> : null}
      {ai && loaded ? (
        <Section title="판단 모델">
          <ai.AiModelPicker
            operation="decide"
            selection={{
              connection: decider ? choiceOf(decider) : { kind: 'inherited' },
              model: decisionModel,
            }}
            inherited={{ label: SAME_AS_LEARNING, choice: choiceOf(chosen?.credential) }}
            labels={{
              connection: DECIDER_LABEL,
              connectionDesc: DECIDER_NOTE,
              model: DECISION_MODEL_LABEL,
              modelDesc: DECISION_MODEL_NOTE,
              defaultModel: `연결의 기본 판단 모델${decidingProvider ? ` (${ai.defaultDecisionModel(decidingProvider)})` : ''}`,
            }}
            onChange={(selection) => {
              const credential =
                selection.connection.kind === 'explicit' ? selection.connection.id : '';
              act(async () => {
                if (credential !== decider) {
                  await app.decider.set(credential);
                }
                if (selection.model !== decisionModel) {
                  await app.decider.setModel(selection.model);
                }
              });
            }}
          />
        </Section>
      ) : null}
      <Section title={PROMPTS_TITLE}>
        <Note text={PROMPTS_NOTE} />
        {PROMPTS.filter((name) => ai || name === 'note').map((name) => (
          <PromptRow key={name} app={app} name={name} />
        ))}
      </Section>
      <Section title="기기 공통 관리">
        <LinkRow
          label={STORED_TITLE}
          desc={kept ? `기억이 저장된 채팅 ${kept.chats}개` : undefined}
          onPress={() => storedChatsScreen.open({ app })}
        />
        <LinkRow
          label={PACKS_TITLE}
          desc={semantic ? packs : undefined}
          onPress={() => packsScreen.open({ app, chatId })}
        />
        <LinkRow
          label={LIBRARY_TITLE}
          desc={kept ? `모음 ${kept.collections}개` : undefined}
          onPress={() => libraryScreen.open({ app, chatId })}
        />
        {app.userFiles ? (
          <LinkRow
            label={BACKUP_TITLE}
            desc="모든 채팅의 기억과 규칙 모음을 한 파일로 저장하고 가져옵니다."
            onPress={() => backupScreen.open({ app })}
          />
        ) : null}
      </Section>
    </Fragment>
  );
}

/** One prompt every chat shares, with what the player changed in it. */
function PromptRow(props: { app: App; name: PromptName }) {
  const { app, name } = props;
  const { own, added } = useStored(app.prompts, () => app.prompts.of(name));
  return (
    <LinkRow
      label={PROMPT_PAGES[name].title}
      desc={[own ? '직접 쓴 문구' : '기본 문구', ...(added ? ['덧붙인 지시 있음'] : [])].join(
        ' · ',
      )}
      onPress={() => promptScreen.open({ app, name })}
    />
  );
}

interface PromptParams {
  app: App;
  name: PromptName;
}

/** Writes a prompt anew or adds to it. The plugin's text left as it is, or nothing, is stored as no text of the player's, so it follows the plugin's later ones. */
function PromptEditor(props: PromptParams & { back: () => void }) {
  const { app, name } = props;
  const { Button } = crack();
  const { text, use, fixed, example } = PROMPT_PAGES[name];
  const [stored] = useState(() => app.prompts.of(name));
  const [own, setOwn] = useState(stored.own || text);
  const [added, setAdded] = useState(stored.added);
  const written = own.trim();
  const edit: PromptEdit = { own: written === text ? '' : written, added: added.trim() };
  const length = name === 'note' ? size(noteOf(edit)) : 0;
  const over = length > NOTE_LIMIT;
  const same = edit.own === stored.own && edit.added === stored.added;
  return (
    <Section>
      <Note text={use} />
      <TextRow
        label="문구"
        desc="고치면 기본 문구 대신 이 문구를 씁니다. 비우고 저장하면 기본 문구로 돌아갑니다."
        value={own}
        onChange={setOwn}
        multiline
      />
      {edit.own || !written ? (
        <ButtonRow>
          <Button
            variant="outline"
            size="small"
            label="기본 문구로 되돌리기"
            onPress={() => setOwn(text)}
          />
        </ButtonRow>
      ) : null}
      <TextRow
        label="덧붙일 지시"
        desc="위 문구는 그대로 두고 뒤에 더합니다."
        value={added}
        onChange={setAdded}
        placeholder={example}
        multiline
      />
      <Note text={fixed} />
      {length ? (
        <Note text={`${length}/${NOTE_LIMIT}자`} tone={over ? 'error' : undefined} />
      ) : null}
      <Button
        label="저장"
        size="default"
        disabled={same || over}
        onPress={() => act(() => app.prompts.set(name, edit), props.back)}
      />
    </Section>
  );
}

const promptScreen = defineScreen<PromptParams>('hyperthymesia/prompt', (props) => (
  <Page
    {...props}
    title={PROMPT_PAGES[props.route.params.name].title}
    content={() => <PromptEditor {...props.route.params} back={() => props.navigation.goBack()} />}
  />
));

const sharedScreen = defineScreen<SharedParams>('hyperthymesia/shared', (props) => (
  <Page
    {...props}
    title={SHARED_TITLE}
    content={(visits) => <Shared visits={visits} {...props.route.params} />}
  />
));

/** Adds the screens to Crack's navigator. Returns the undo. */
export function registerScreens(): () => void {
  const undo = [
    roomScreen.register(),
    sharedScreen.register(),
    promptScreen.register(),
    storedChatsScreen.register(),
    packsScreen.register(),
    libraryScreen.register(),
    learningScreen.register(),
    memoryScreen.register(),
    askScreen.register(),
    graphScreen.register(),
    changelogScreen.register(),
    memoryEditScreen.register(),
    collectionsScreen.register(),
    collectionScreen.register(),
    ruleScreen.register(),
    wikiScreen.register(),
    backupScreen.register(),
  ];
  return () => undo.forEach((each) => each());
}

/** Opens the room's screen for the chat. */
export const openRoom = (app: App, chatId: string): void => roomScreen.open({ app, chatId });

/** Opens the chat's change history at one step. */
export const openChange = (app: App, chatId: string, checkpoint: number): void =>
  changelogScreen.open({ app, chatId, focus: checkpoint });

/** Opens the screen of what every chat shares. */
export const openShared = (app: App): void => sharedScreen.open({ app });
