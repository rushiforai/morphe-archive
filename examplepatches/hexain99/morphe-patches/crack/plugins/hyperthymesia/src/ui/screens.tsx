// The plugin's screens, in Crack's navigator. A room's screen holds what is about one chat: whether it
// uses the plugin, how far it has learned, and pages for what it remembers and the collections it
// uses. The shared screen holds what every chat has in common: whether chats use the plugin unless
// switched, the AI connections they learn with and check with, and pages for how they find memories,
// the collections, the memories of each chat with the file that carries them, and what has a good
// default. Each reads what it shows from the database when it opens and when it comes back on top, so
// it shows what the screens above it changed.
import { wikiCollectionId } from '../app.ts';
import type { App, StoredChat } from '../app.ts';
import type { StoryWiki } from '../../../lib/story-wiki.ts';
import { packBytes, STRICTNESSES } from '../embed/packs.ts';
import type { Strictness } from '../embed/packs.ts';
import { indexStatus } from '../embed/semantic.ts';
import type { IndexStatus, PackState, Semantic, SemanticState } from '../embed/semantic.ts';
import { CONTRADICTION } from '../check/continuity.ts';
import { SCENE_NEEDS } from '../compose/standing.ts';
import { NOTE, NOTE_LIMIT, noteOf, size } from '../compose/preview.ts';
import { LEARN_TEXT } from '../learn/prompt.ts';
import { criteriaText, PROMPTS } from '../prompts.ts';
import type { PromptEdit, PromptName } from '../prompts.ts';
import { rewriteReasoning } from '../compose/rewrite.ts';
import { decidable, KINDS as SENT, rewriteConnection } from '../room/destinations.ts';
import type { Destinations, Feature, FeatureWords } from '../room/destinations.ts';
import type { LearnModel } from '../room/learning.ts';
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
import type { BottomSheetModal } from '@gorhom/bottom-sheet';
import type { ScrollView } from 'react-native';
import { isAgeArmor } from '../../../lib/age.ts';
import {
  crack,
  crackIcon,
  findBottomSheet,
  findTabs,
  keyboardScreenLayout,
  showToast,
  useInsets,
} from '../../../lib/crack.ts';
import type { BottomSheet, IconProps } from '../../../lib/crack.ts';
import { getAi } from '../../../ai/src/api.ts';
import type { Ai, AiChoice, AiConnection, AiFeature, AiSelection } from '../../../ai/src/api.ts';
import {
  ButtonRow,
  Details,
  IconAction,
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
  native,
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
const SHARED_ROW = '모든 채팅 설정';

const OPT_IN_LABEL = '이 채팅에서 사용';
const OPT_IN_NOTE = '대화를 기억해 두었다가, 필요한 기억을 메시지에 붙여 보냅니다.';
const EVERY_CHAT_LABEL = '모든 채팅에서 사용';
const EVERY_CHAT_NOTE = '직접 끈 채팅은 빼고 모두 씁니다.';
const UNATTACHED_NOTE =
  '지금은 메시지에 기억을 붙이지 않습니다. 채팅방 설정의 ‘붙일 내용과 순서’에서 켤 수 있습니다.';
const LEARN_TITLE = '배우기';
const LEARN_LABEL = '대화에서 배우기';
const CONNECTION_LABEL = 'AI 연결';
const NO_AI = 'AI 플러그인이 없는 앱이라 대화에서 배우지 못합니다.';
const NOT_LEARNING = '대화에서 배우지 못합니다.';
const AUTO_LABEL = '자동으로 배우기';
const LEARN_NOW_LABEL = '지금 배우기';
const TURNS_LABEL = '몇 턴마다 배울지(턴)';
const AGENT_LABEL = '에이전트 학습';
const AGENT_NOTE =
  'AI가 기억을 직접 찾아보며 배웁니다. 요청 횟수 제한이 없어 시간과 요금이 더 들 수 있습니다.';
const MORE_LABEL = '더 보기';
const REVIEW_TITLE = '기존 기억 다시 살펴보기';
const REVIEW_NOTE =
  'AI가 저장된 기억을 모두 읽고 정리합니다. 기억 100개마다 한 번, 호칭·말투를 저장하지 않던 때의 대화는 약 4만 자마다 한 번 요청합니다.';
const DECIDER_TITLE = '판단 모델';
const DECIDER_NOTE =
  '지금 장면에 필요한 기억을 먼저 붙이고, 답변을 기억과 대조합니다. 학습과 다른 연결을 쓸 수 있습니다.';
const DECIDER_LABEL = '판단 모델 연결';
const DECIDER_LACKS = {
  model: '학습에 쓰는 연결에는 판단 모델이 없습니다. 다른 연결을 고르면 쓸 수 있습니다.',
  connection: '학습에 쓸 AI 연결을 아직 고르지 않았습니다. 다른 연결을 고르면 쓸 수 있습니다.',
};
const SAME_AS_LEARNING = 'AI 학습 연결과 같음';
const SAME_AS_LEARNING_MODEL = '학습 모델과 같음';
const REWRITE_LACKS = '쓸 수 있는 모델이 없어 지금은 검색문을 만들지 않습니다.';
const ORDER_LABEL = '필요한 기억 고르기';
const REPLY_CHECK_LABEL = '답변을 기억과 대조';
const REPLY_CHECK_NOTE = '답변이 기억과 어긋나면 답변 아래에 알려 줍니다.';
const ASK_TITLE = '기억에 대해 묻기';
const COLLECTIONS_TITLE = '규칙 모음';
const MEMORY_TITLE = '이 채팅의 기억';
const SEARCH_LABEL = '기억 검색';
const CURRENT_LABEL = '지금 상태';
const STANDING_TITLE = '늘 붙는 기억';
const SPEECH_TITLE = '호칭·말투';
const SPEECH_NOTE = '그 인물이 나올 때 붙습니다.';
const PIN_ACTION = '늘 붙이기';
const UNLIST_ACTION = '목록에서 빼기';
const STANDING_NOTE =
  '어느 메시지에나 자리가 되는 만큼 붙습니다. AI가 고르고, 직접 넣거나 뺄 수 있습니다.';
const AROUND_ACTION = '그래프에서 보기';
const SEMANTIC_TITLE = '의미 검색';
const SEMANTIC_NOTE = '모델을 켜면 낱말 대신 뜻이 가까운 기억을 찾습니다. 모든 채팅에 적용됩니다.';
const STRICTNESS_LABEL = '기억을 떠올리는 기준';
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
const ADVANCED_TITLE = '고급 설정';
const WIKI_TITLE = '스토리 위키에서 가져오기';
const WIKI_NOTE =
  '고른 문서의 글을 제목별로 나눠 규칙으로 저장합니다. 긴 글은 여러 규칙으로 나뉘고, 스포일러로 가린 글과 그림은 빠집니다.';
const PROMPTS_TITLE = '프롬프트';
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
    use: '붙일 기억이 넘칠 때 지금 장면에 필요한 기억을 판단 모델이 정하는 기준입니다. 판단 모델을 쓸 수 있을 때 씁니다.',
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
const EXPORT_LABEL = '파일로 내보내기';
const IMPORT_LABEL = '파일에서 가져오기';
const RESET_TITLE = '이 채팅의 기억 초기화';
const RESET_EFFECT =
  '이 채팅이 배운 기억과 직접 고친 기억, 변경 기록을 모두 지웁니다. 되돌릴 수 없습니다. 채팅 설정과 사용 중인 규칙 모음, 분기한 채팅을 포함한 다른 채팅의 기억은 그대로입니다.';
const RESET_TO_TITLE = '이 시점으로 초기화';
const RESET_TO_NOTE =
  '이 시점 뒤에 배운 기억과 직접 고친 기억, 변경 기록을 모두 지웁니다. 되돌릴 수 없습니다. 그 뒤의 턴은 자동 학습이나 ‘지금 배우기’로 다시 배울 수 있습니다. 대화 메시지와 사용 중인 규칙 모음, 분기한 채팅을 포함한 다른 채팅의 기억은 그대로입니다.';
const STORED_TITLE = '저장된 기억';
const CLEAR_NOTE = `${RESET_EFFECT} ‘자동으로 배우기’가 켜져 있으면 이 채팅을 다시 열 때 처음부터 배웁니다.`;
const GONE_TITLE = '크랙에서 찾을 수 없는 채팅';
const GONE_NOTE =
  '크랙에서 삭제했거나 다른 계정으로 만든 채팅입니다. 기억은 이 기기에 남아 있습니다.';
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
  /** The room whose screens led here, if any, whose own state the page then shows too. */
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

const MoreIcon = crackIcon('moreHStroke');

/** A rarer thing to do on a page, behind the button of its header. */
interface PageAction {
  label: string;
  desc?: string;
  /** Drawn in red, for what cannot be undone. */
  destructive?: boolean;
  onPress: () => void;
}

/** Crack's bottom sheet with the actions, open for as long as it is mounted. An action runs once the sheet has gone, so a dialog it shows is not under the sheet. */
function ActionSheet(props: {
  sheet: BottomSheet;
  actions: ReadonlyArray<PageAction>;
  onClosed: () => void;
}) {
  const { Pressable, Typo, View } = crack();
  const { BottomSheetView, ThemedBottomSheetModal } = props.sheet;
  const insets = useInsets();
  const ref = useRef<BottomSheetModal | null>(null);
  const chosen = useRef<PageAction | null>(null);
  useEffect(() => {
    ref.current?.present();
  }, []);
  const close = (action: PageAction | null) => {
    chosen.current = action;
    ref.current?.dismiss();
  };
  const modalProps = {
    bottomInset: 0,
    enableDynamicSizing: true,
    enablePanDownToClose: true,
    onDismiss() {
      props.onClosed();
      chosen.current?.onPress();
    },
  };
  return (
    <ThemedBottomSheetModal ref={ref} modalProps={modalProps} onBackdropPress={() => close(null)}>
      <BottomSheetView>
        <View ph={20} pt={20} pb={insets.bottom + 12} gap={4}>
          {props.actions.map((action) => (
            <Pressable
              key={action.label}
              pv={12}
              gap={4}
              pressedEffect
              accessibilityRole="button"
              accessibilityLabel={action.label}
              onPress={() => close(action)}
            >
              <Typo
                size="sm"
                weight="medium"
                fontColor={action.destructive ? 'destructive' : undefined}
              >
                {action.label}
              </Typo>
              {action.desc ? <Note text={action.desc} /> : null}
            </Pressable>
          ))}
        </View>
      </BottomSheetView>
    </ThemedBottomSheetModal>
  );
}

function useLearning(app: App, chatId: string) {
  const choice = useStored(app.learning, () => app.learning.choice());
  const status = useStored(app.learner, () => app.learner.status(chatId));
  return { choice, status };
}

/** What learning or a review the player asked for came to. */
interface Outcome {
  text: string;
  ok: boolean;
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

/** How far the room has learned, with learning what waits now, or the choice of an AI connection while there is none to learn with. */
function Learning(props: RoomParams & { outcome: Outcome | null; onLearn: () => void }) {
  const { app, chatId, outcome } = props;
  const { Button, Progress, View } = crack();
  const { choice, status } = useLearning(app, chatId);
  const { auto } = useStored(app.learning, () => app.learning.settings());
  const { loaded, credentials } = useCredentials(app);
  const ai = app.ai && getAi();
  if (!ai) {
    return (
      <Section title={LEARN_TITLE}>
        <Note text={NO_AI} />
      </Section>
    );
  }
  if (!loaded) {
    return null;
  }
  if (!choice || !credentials.some((each) => each.id === choice.credential)) {
    return (
      <Section title={LEARN_TITLE}>
        <ai.AiConnectionRow
          operation="generate"
          label={CONNECTION_LABEL}
          desc={`${auto ? '고르면 대화에서 배우기 시작합니다.' : '고르면 ‘지금 배우기’를 누를 때 배웁니다.'} 모든 채팅에 적용되고, 그 연결의 요금이나 한도가 쓰입니다.`}
          choice={choiceOf(choice?.credential)}
          consequence={choice || !credentials.length ? NOT_LEARNING : undefined}
          onChange={(_choice, connection) => {
            if (connection) {
              act(() => app.learning.setModel({ credential: connection.id, model: '' }));
            }
          }}
        />
      </Section>
    );
  }
  const { run, review } = status;
  const learning = !review && (!!run || status.state === 'working');
  const stopping = review?.stopped || run?.stopped;
  const caughtUp = status.state === 'idle' && status.through > 0 && !status.waiting;
  const reached =
    status.state !== 'idle'
      ? status.note
      : caughtUp
        ? `메시지 ${status.through}개까지 모두 배웠습니다.`
        : `메시지 ${status.through}개까지 배웠고, 끝난 턴 ${status.waiting}개가 기다립니다.${auto ? '' : ' 자동으로 배우기는 꺼져 있습니다.'}`;
  const [done, total, told] = review
    ? [
        review.done,
        review.total,
        review.total
          ? `${review.total}번 중 ${review.done}번 살펴봤습니다. 끝까지 살펴본 뒤 한꺼번에 저장합니다.`
          : '살펴볼 기억을 세는 중입니다.',
      ]
    : run
      ? [
          run.learned,
          run.total,
          run.total
            ? `끝난 턴 ${run.total}개 중 ${run.learned}개를 배웠습니다.`
            : '배울 턴을 세는 중입니다.',
        ]
      : [0, 0, ''];
  return (
    <Section title={LEARN_TITLE}>
      {told ? (
        <View gap={6}>
          <Progress value={total ? (100 * done) / total : 0} />
          <Note text={told} />
        </View>
      ) : learning ? (
        <Note text="배우는 중입니다." />
      ) : reached ? (
        <Note text={reached} tone={status.state === 'idle' ? undefined : 'error'} />
      ) : null}
      <Button
        variant="outline"
        size="default"
        fullWidth
        label={
          told
            ? stopping
              ? '멈추는 중...'
              : '멈추기'
            : learning
              ? '배우는 중...'
              : LEARN_NOW_LABEL
        }
        disabled={told ? !!stopping : learning || caughtUp}
        onPress={told ? () => app.learner.stop(chatId) : props.onLearn}
      />
      {outcome && !told && !learning ? (
        <Note text={outcome.text} tone={outcome.ok ? 'ok' : 'error'} />
      ) : null}
    </Section>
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

/**
 * One encoder pack to choose: with its download or removal when it runs on the device, or the
 * connection every chat sends it on when a provider runs it, and how the chosen one is doing.
 */
function PackChoice(props: {
  app: App;
  chatId?: string;
  semantic: Semantic;
  state: SemanticState;
  each: PackState;
}) {
  const { app, chatId, semantic, state, each } = props;
  const { Button, RadioItem, View } = crack();
  const { pack, installed, downloading, error } = each;
  const chosen = state.chosen === pack.id;
  const waiting = state.switchingTo === pack.id;
  // The ai plugin as it runs, for the rows it hands out.
  const ai = app.ai && getAi();
  const size = megabytes(packBytes(pack));
  const fetchable = state.source || installed;
  const [label, Icon, onPress]: [string, Component<IconProps>, () => void] =
    downloading !== null
      ? [`${pack.title} 받기 취소`, CancelIcon, () => semantic.cancel(pack.id)]
      : installed
        ? [`${pack.title} 삭제`, RemoveIcon, () => act(() => semantic.remove(pack.id))]
        : [
            `${pack.title} 내려받기`,
            DownloadIcon,
            () => (chosen ? semantic.retry(pack.id) : act(() => semantic.choose(pack.id))),
          ];
  const status = chosen ? indexStatus(state, chatId) : null;
  const line = status && status.kind !== 'failed' ? indexLine(status) : null;
  return (
    <View gap={8}>
      <View row items="center" gap={8}>
        <View flex>
          <RadioItem
            item={{
              value: pack.id,
              label: pack.title,
              description: pack.cloud
                ? pack.note
                : `${pack.note} ${downloading === null ? size : `받는 중 ${megabytes(downloading)} / ${size}`}`,
              disabled: !pack.cloud && !fetchable,
            }}
          />
        </View>
        {pack.cloud ? null : (
          <IconAction icon={Icon} label={label} disabled={!fetchable} onPress={onPress} />
        )}
      </View>
      {chosen || waiting || error ? (
        <View gap={8} style={{ paddingLeft: 28 }}>
          {line ? (
            <Note
              text={
                line.tone ? line.text : chatId === undefined ? '사용 중' : `이 채팅: ${line.text}`
              }
              tone={line.tone}
            />
          ) : null}
          {waiting && downloading !== null ? <Note text="다 받으면 이 모델로 바뀝니다." /> : null}
          {error ? (
            <Fragment>
              <Note text={error} tone="error" />
              <View row>
                <Button
                  variant="outline"
                  size="small"
                  label={`${pack.title} 다시 시도`}
                  onPress={() => semantic.retry(pack.id)}
                />
              </View>
            </Fragment>
          ) : null}
          {pack.cloud && ai ? (
            <ai.AiConnectionRow
              operation="embed"
              providers={pack.cloud.providers}
              choice={choiceOf(each.credential)}
              label={`${pack.title} ${CONNECTION_LABEL}`}
              desc={waiting ? '고르면 이 모델로 바뀝니다.' : undefined}
              onChange={(_choice, connection) => {
                if (connection) {
                  act(() => semantic.connect(pack.id, connection.id));
                }
              }}
            />
          ) : null}
        </View>
      ) : null}
    </View>
  );
}

/** Which encoder pack every chat finds memories by, if any, and how close a memory must be. */
function SemanticSearch(props: SharedParams) {
  const { app } = props;
  const { RadioGroup, RadioItem } = crack();
  const state = useSemantic(app);
  const { semantic } = app;
  useCredentials(app);
  if (!semantic || !state) {
    return null;
  }
  const choices = (cloud: boolean) =>
    state.packs
      .filter((each) => !!each.pack.cloud === cloud)
      .map((each) => (
        <PackChoice key={each.pack.id} {...props} semantic={semantic} state={state} each={each} />
      ));
  const clouds = choices(true);
  return (
    <Fragment>
      <RadioGroup
        itemVariant="plain"
        gap={0}
        value={state.chosen}
        onChangeItem={(value) => act(() => semantic.choose(value || null))}
      >
        <Section>
          <Note text={SEMANTIC_NOTE} />
          <RadioItem
            item={{
              value: '',
              label: '사용 안 함',
              description: '같은 낱말이 나오는 기억을 찾습니다.',
            }}
          />
        </Section>
        <Section title="이 기기에서 찾기">
          <Note text="아무것도 밖으로 보내지 않습니다." />
          {state.available === false ? (
            <Note text="이 앱에는 내려받는 모델을 돌리는 부분이 들어 있지 않습니다." tone="error" />
          ) : null}
          {state.available && !state.source ? (
            <Note text="이 빌드에는 모델을 내려받을 주소가 정해져 있지 않습니다." tone="error" />
          ) : null}
          {state.available ? choices(false) : null}
        </Section>
        {clouds.length ? (
          <Section title="클라우드에서 찾기">
            <Note text="기억과 대화, 쓰던 메시지를 고른 AI 연결로 보냅니다." />
            {clouds}
          </Section>
        ) : null}
      </RadioGroup>
      {state.chosen ? (
        <Section>
          <SliderRow
            label={STRICTNESS_LABEL}
            value={state.strictness}
            options={STRICTNESSES.map((each) => [STRICTNESS_WORDS[each][0], each])}
            onChange={(strictness) => act(() => semantic.setStrictness(strictness))}
          />
          <Note text={STRICTNESS_WORDS[state.strictness][1]} />
        </Section>
      ) : null}
    </Fragment>
  );
}

const semanticScreen = defineScreen<SharedParams>('hyperthymesia/semantic', (props) => (
  <Page
    {...props}
    title={SEMANTIC_TITLE}
    content={() => <SemanticSearch {...props.route.params} />}
  />
));

interface RoomState {
  learned: number;
  rules: number;
  pinned: number;
}

function Room(props: RoomParams & { navigation: Navigation }) {
  const { app, chatId, navigation } = props;
  const { NavigationHeader, Switch } = crack();
  const visits = useVisits(navigation);
  const owned = useOwned(app, chatId);
  const { choice, status } = useLearning(app, chatId);
  const { credentials } = useCredentials(app);
  const [state, reload] = useLoaded(async (): Promise<RoomState> => {
    await app.ready;
    const pins = await app.graph.pins(chatId);
    const { entries } = await app.view(chatId);
    const learned = entries.filter((entry) => entry.source === LEARNED_SOURCE).length;
    return { learned, rules: entries.length - learned, pinned: pins.size };
  }, [status.through, visits]);
  const semantic = useSemantic(app);
  const found = semantic && indexLine(indexStatus(semantic, chatId));
  const [outcome, setOutcome] = useState<Outcome | null>(null);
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
  const learnNow = () => {
    setOutcome(null);
    act(() =>
      app.learner.all(chatId).then(({ stopped, stored }) =>
        setOutcome({
          text: `${stopped ? '멈췄습니다. ' : ''}기억 ${stored}개를 저장했습니다.`,
          ok: true,
        }),
      ),
    );
  };
  const review = () => {
    if (!owned || !choice || !credentials.some((each) => each.id === choice.credential)) {
      return showToast('AI 연결을 고르고 이 채팅에서 켜면 할 수 있습니다.', 'error');
    }
    if (status.run || status.review || status.state === 'working') {
      return showToast('배우기가 끝나면 할 수 있습니다.', 'error');
    }
    setOutcome(null);
    act(() =>
      app.learner
        .review(chatId)
        .then((done) => setOutcome({ text: reviewedText(done), ok: done.state !== 'failed' })),
    );
  };
  const reset = async () => {
    const relearns = owned && choice?.auto;
    const pressed = await crack().showDialog({
      title: '기억을 초기화할까요?',
      description: `${RESET_EFFECT}${relearns ? ' 그 뒤 대화를 처음부터 다시 배웁니다.' : ''}`,
      primaryLabel: '초기화',
      secondaryLabel: '취소',
      backdropDismiss: false,
    });
    if (pressed === 'primary') {
      setOutcome(null);
      act(() => app.reset(chatId), reload);
    }
  };
  const actions: ReadonlyArray<PageAction> = [
    ...(app.ai ? [{ label: REVIEW_TITLE, desc: REVIEW_NOTE, onPress: review }] : []),
    { label: RESET_TITLE, destructive: true, onPress: () => void reset() },
  ];
  const sheet = useMemo(findBottomSheet, []);
  const [more, setMore] = useState(false);
  return (
    <ScreenPage
      title={UI_TITLE}
      navigation={navigation}
      header={
        <NavigationHeader
          variant="modal"
          title={UI_TITLE}
          divider
          onBackPress={() => navigation.goBack()}
          RightSlot={
            sheet ? (
              <IconAction
                icon={MoreIcon}
                size="large"
                iconColor="primary"
                label={MORE_LABEL}
                onPress={() => setMore(true)}
              />
            ) : undefined
          }
        />
      }
    >
      <Section>
        <Switch
          label={OPT_IN_LABEL}
          description={OPT_IN_NOTE}
          disabled={owned === undefined}
          value={!!owned}
          onValueChange={(value) => act(() => app.choices.set(chatId, value), reload)}
        />
        {owned && !app.delivery.reminds(chatId) ? <Note text={UNATTACHED_NOTE} /> : null}
      </Section>
      {owned ? <Learning app={app} chatId={chatId} outcome={outcome} onLearn={learnNow} /> : null}
      <Section title="기억">
        <LinkRow
          label={MEMORY_TITLE}
          desc={
            state
              ? state.learned || state.rules
                ? `배운 기억 ${state.learned}개 · 규칙 ${state.rules}개`
                : '아직 배운 기억이 없습니다.'
              : undefined
          }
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
          label={COLLECTIONS_TITLE}
          desc={state ? `사용 중 ${state.pinned}개` : undefined}
          onPress={() => collectionsScreen.open({ app, chatId })}
        />
        {found?.tone ? (
          <LinkRow
            label={SEMANTIC_TITLE}
            desc={found.text}
            tone={found.tone}
            onPress={() => semanticScreen.open({ app, chatId })}
          />
        ) : null}
      </Section>
      <Section>
        <LinkRow
          label={SHARED_ROW}
          desc="학습 모델, 의미 검색, 판단 모델"
          onPress={() => sharedScreen.open({ app, chatId })}
        />
      </Section>
      {sheet ? null : (
        <Section>
          {actions.map((action) => (
            <LinkRow
              key={action.label}
              label={action.label}
              desc={action.desc}
              onPress={action.onPress}
            />
          ))}
        </Section>
      )}
      {sheet && more ? (
        <ActionSheet sheet={sheet} actions={actions} onClosed={() => setMore(false)} />
      ) : null}
    </ScreenPage>
  );
}

/** The password of a memory file, asked in a dialog. Null when the player backed out. */
async function askPassword(
  title: string,
  description: string,
  primaryLabel: string,
  placeholder: string,
): Promise<string | null> {
  let password = '';
  const pressed = await crack().showDialog({
    title,
    description,
    primaryLabel,
    secondaryLabel: '취소',
    backdropDismiss: false,
    children: (
      <TextRow
        placeholder={placeholder}
        value=""
        secret
        onChange={(text) => {
          password = text;
        }}
      />
    ),
  });
  return pressed === 'primary' ? password : null;
}

/** Every room's memory to a file in the Download folder, and back from a file the player picks. */
function Backup(props: { app: App; onImported: () => void }) {
  const { app } = props;
  const { userFiles } = app;
  const { Button } = crack();
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState<Outcome | null>(null);
  if (!userFiles) {
    return null;
  }
  const run = (work: () => Promise<string | null>) => {
    setBusy(true);
    setResult(null);
    work()
      .then(
        (text) => setResult(text ? { text, ok: true } : null),
        (error: unknown) => setResult({ text: errorMessage(error), ok: false }),
      )
      .finally(() => setBusy(false));
  };
  /** Says that a password takes a while, before the work with it. */
  const decoding = (password: string) =>
    setResult(
      password ? { text: '암호를 처리하는 중... (1분 정도 걸릴 수 있습니다)', ok: true } : null,
    );
  const exportFile = () =>
    run(async () => {
      const password = await askPassword(
        EXPORT_LABEL,
        '비밀번호를 넣으면 파일을 암호화합니다. 잊으면 열 수 없습니다.',
        '내보내기',
        '비밀번호 (선택)',
      );
      if (password === null) {
        return null;
      }
      decoding(password);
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
      const password = isAgeArmor(picked.text)
        ? await askPassword(
            IMPORT_LABEL,
            '암호화된 파일입니다. 내보낼 때 넣은 비밀번호를 넣어 주세요.',
            '열기',
            '비밀번호',
          )
        : '';
      if (password === null) {
        return null;
      }
      decoding(password);
      const file = await app.readMemories(picked.text, password);
      const rooms = file.tables.room.length;
      const collections = file.tables.collection.length;
      const pressed = await crack().showDialog({
        title: IMPORT_LABEL,
        description: `${picked.name}${file.exportedAt ? ` (${whenOf(file.exportedAt)})` : ''}의 채팅 ${rooms}개와 규칙 모음 ${collections}개를 이 기기에 가져옵니다. 이 기기에 같은 채팅이나 규칙 모음이 있으면 파일의 내용으로 바뀝니다.`,
        primaryLabel: '가져오기',
        secondaryLabel: '취소',
      });
      if (pressed !== 'primary') {
        return null;
      }
      await app.importMemories(file);
      props.onImported();
      return `채팅 ${rooms}개와 규칙 모음 ${collections}개를 가져왔습니다.`;
    });
  return (
    <Section>
      <Note text="모든 채팅의 기억과 규칙 모음을 한 파일로 옮깁니다. 채팅마다 켠 설정과 AI 연결은 들어가지 않습니다." />
      <ButtonRow>
        <Button
          variant="outline"
          size="default"
          label={EXPORT_LABEL}
          disabled={busy}
          onPress={exportFile}
        />
        <Button
          variant="outline"
          size="default"
          label={IMPORT_LABEL}
          disabled={busy}
          onPress={importFile}
        />
      </ButtonRow>
      {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
    </Section>
  );
}

/** A collection the room can switch on, whose name opens its rules. */
function CollectionSwitch(props: {
  title: string;
  desc: string;
  on: boolean;
  onOpen: () => void;
  onToggle: (on: boolean) => void;
}) {
  const { Pressable, Switch, Typo, View } = crack();
  return (
    <View row items="center" gap={12}>
      <Pressable
        flex
        gap={4}
        pv={4}
        pressedEffect
        accessibilityRole="button"
        accessibilityLabel={`${props.title} 규칙 고치기`}
        onPress={props.onOpen}
      >
        <Typo size="sm" weight="medium">
          {props.title}
        </Typo>
        <Note text={props.desc} />
      </Pressable>
      <Switch accessibilityLabel={props.title} value={props.on} onValueChange={props.onToggle} />
    </View>
  );
}

/** The collections this device has. Each opens to its rules, and new ones are made here. From a chat, each also has the chat's switch. */
function Collections(props: SharedParams & { wiki: boolean }) {
  const { app, chatId, wiki } = props;
  const { Button } = crack();
  const [collections, reload] = useLoaded(async () => {
    await app.ready;
    const pins = chatId === undefined ? null : await app.graph.pins(chatId);
    const listed = [];
    for (const collection of await app.graph.collections()) {
      listed.push({
        collection,
        rules: (await app.graph.rules(collection.head)).length,
        on: pins?.has(collection.id) === true,
      });
    }
    return listed;
  });
  const open = (collectionId: string) => collectionScreen.open({ app, collectionId });
  return (
    <Fragment>
      <Section>
        <Note
          text={
            chatId === undefined
              ? '모음을 고치면 그 모음을 켠 모든 채팅에 적용됩니다.'
              : '켜면 이 채팅에서 씁니다. 이름을 누르면 규칙을 고칩니다. 고친 규칙은 그 모음을 켠 모든 채팅에 적용됩니다.'
          }
        />
        {collections && !collections.length ? <Note text="아직 규칙 모음이 없습니다." /> : null}
        {collections?.map(({ collection, rules, on }) =>
          chatId === undefined ? (
            <LinkRow
              key={collection.id}
              label={collection.title}
              desc={`규칙 ${rules}개`}
              onPress={() => open(collection.id)}
            />
          ) : (
            <CollectionSwitch
              key={collection.id}
              title={collection.title}
              desc={`규칙 ${rules}개`}
              on={on}
              onOpen={() => open(collection.id)}
              onToggle={(value) =>
                act(() => app.pin(chatId, collection.id, value ? collection.head : null), reload)
              }
            />
          ),
        )}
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
              .then((created) => open(created.id), fail);
          }}
        />
      </Section>
      {wiki && chatId !== undefined ? (
        <Section>
          <LinkRow
            label={WIKI_TITLE}
            desc="이 스토리의 위키 문서를 골라 규칙으로 저장합니다."
            onPress={() => wikiScreen.open({ app, chatId })}
          />
        </Section>
      ) : null}
    </Fragment>
  );
}

/** The collections, read again on each visit, with whether the chat's story has a wiki, asked once. */
function CollectionsPage(props: SharedParams & { visits: number }) {
  const { app, chatId, visits } = props;
  const [wiki] = useLoaded(async () => chatId !== undefined && (await app.hasWiki(chatId)));
  return <Collections key={visits} app={app} chatId={chatId} wiki={wiki === true} />;
}

const collectionsScreen = defineScreen<SharedParams>('hyperthymesia/collections', (props) => (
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
      { label: '버전', value: `r${entry.revision}` },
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
  /** The tab it opens on, the list unless given. */
  tab?: MemoryTab;
  /** The one entry the list shows, open, by its node, or whose card the graph opens. */
  focus?: string;
  /** The one step of the changes to show, open, by its checkpoint. */
  step?: number;
  /** Whether the list of every chat's memories opened it, where no learning starts. */
  listed?: boolean;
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
        ? 'AI 연결을 아직 고르지 않아'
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
    <View row gap={8}>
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
 * groups, and a query only what it finds. With `focus`, only that entry shows, open.
 */
function Memory(
  props: Pick<MemoryParams, 'app' | 'chatId' | 'focus' | 'loaded'> & {
    query: string;
    visits: number;
    /** Told whether there are entries to search, once they are read. */
    onSearchable: (searchable: boolean) => void;
    /** Shows every entry again. */
    onAll: () => void;
    /** Shows the entry, by its node, in the graph. */
    onAround: (nodeId: string) => void;
  },
) {
  const { app, chatId, focus, visits } = props;
  const query = props.query.trim();
  const { Button, Divider, View } = crack();
  const { status } = useLearning(app, chatId);
  const [open, setOpen] = useState<ReadonlySet<string>>(new Set(props.focus ? [props.focus] : []));
  const [removed, setRemoved] = useState<Entry | null>(null);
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
      ruleScreen.open({ app, collectionId: entry.collectionId, nodeId: entry.nodeId });
    } else {
      memoryEditScreen.open({ app, chatId, revision: entry.revision });
    }
  };
  const sections = state && !focus && !filtered && !query ? state.view : null;
  const standing = sections?.standing ?? [];
  const speech = sections?.speech ?? [];
  const shown =
    state &&
    (focus
      ? [...state.view.entries, ...state.closed].filter((entry) => entry.nodeId === focus)
      : query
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
  useEffect(() => {
    if (state) {
      props.onSearchable(searchable);
    }
  }, [state, searchable]);
  const current = useMemo(
    () => (state && filtered && searchable ? currentOf(state.view) : null),
    [state, filtered, searchable],
  );
  const groups = current?.flatMap(({ title, rows }) => {
    const found = rows.filter(({ entry }) => shown?.includes(entry));
    return found.length ? [{ title, rows: found }] : [];
  });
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
                  onPress={() => props.onAround(entry.nodeId)}
                />
              ) : null}
            </ButtonRow>
          </Fragment>
        ) : null}
      </View>
    );
  };
  return (
    <Fragment>
      {searchable ? (
        <View ph={20} pt={16}>
          <MemoryFilter current={filtered} onChange={setFiltered} />
        </View>
      ) : null}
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
          <Button variant="outline" size="small" label="모든 기억 보기" onPress={props.onAll} />
        ) : null}
        {(groups || shown)?.length === 0 && query && !focus ? (
          <Note text="찾는 기억이 없습니다." />
        ) : null}
        {current && !current.length && !query ? (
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
    </Fragment>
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

const askScreen = defineScreen<RoomParams>('hyperthymesia/ask', ({ navigation, route }) => (
  <Ask
    {...route.params}
    title={ASK_TITLE}
    navigation={navigation}
    onOpen={(nodeId) => memoryScreen.open({ ...route.params, focus: nodeId })}
    onSettings={() => sharedScreen.open(route.params)}
  />
));

/**
 * The room's memories as a graph: a card for each person and thing, which opens in place to list the
 * memories that a link the store holds joins to it. Pressing a memory opens its details over this
 * screen, so going back returns here. With `focus`, the card that lists that memory starts open.
 */
function Graph(props: RoomParams & { focus?: string; visits: number }) {
  const { app, chatId, focus, visits } = props;
  const { Divider, View } = crack();
  const { through } = useLearning(app, chatId).status;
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
    <Fragment>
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
    </Fragment>
  );
}

const CAUSES: Record<LogItem['cause'], string> = {
  learn: '자동 학습',
  learn_now: LEARN_NOW_LABEL,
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

/**
 * How the room's memory changed, newest first, from its chain. Each step opens to the entries it
 * added, changed, or removed, and to taking the room back to it, but for the step the room is at.
 * With `focus`, only that step shows, open.
 */
function Changes(
  props: RoomParams & {
    focus?: number;
    listed?: boolean;
    visits: number;
    /** Shows every step again. */
    onAll: () => void;
  },
) {
  const { app, chatId, focus } = props;
  const { Button, Divider, View } = crack();
  const { status } = useLearning(app, chatId);
  const [limit, setLimit] = useState(CHANGELOG_PAGE);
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
        <Button variant="outline" size="small" label="모든 변경 기록 보기" onPress={props.onAll} />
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

type MemoryTab = 'list' | 'graph' | 'changes';
const MEMORY_TABS: ReadonlyArray<[tab: MemoryTab, label: string]> = [
  ['list', '목록'],
  ['graph', '그래프'],
  ['changes', '변경 기록'],
];

/** The tabs of the memory page: Crack's own, or its buttons in a Crack without them. */
function MemoryTabs(props: { tab: MemoryTab; onChange: (tab: MemoryTab) => void }) {
  const { Button, Chip = Button, View } = crack();
  const tabs = findTabs();
  const choose = (value: string) => {
    const [next] = MEMORY_TABS.find(([tab]) => tab === value) ?? [];
    if (next && next !== props.tab) {
      props.onChange(next);
    }
  };
  return tabs ? (
    <tabs.Tabs variant="underline" value={props.tab} onValueChange={choose}>
      {MEMORY_TABS.map(([tab, label]) => (
        <tabs.TabsItem key={tab} value={tab} label={label} />
      ))}
    </tabs.Tabs>
  ) : (
    <View row gap={8} ph={20} pt={16}>
      {MEMORY_TABS.map(([tab, label]) => (
        <Chip
          key={tab}
          label={label}
          variant={tab === props.tab ? 'primary' : 'outline'}
          accessibilityRole="button"
          accessibilityState={{ selected: tab === props.tab }}
          onPress={() => choose(tab)}
        />
      ))}
    </View>
  );
}

const SearchIcon = crackIcon('searchStroke');

/**
 * What the room remembers, as a list or a graph, and how that changed. The list's search button puts
 * a search box in place of the title, which back closes before the screen.
 */
function MemoryPage(props: MemoryParams & { navigation: Navigation }) {
  const { app, chatId, navigation } = props;
  const { BackHandler } = native();
  const { InputBar, NavigationHeader, View } = crack();
  const Layout = keyboardScreenLayout();
  const visits = useVisits(navigation);
  const [tab, setTab] = useState(props.tab ?? 'list');
  const [focus, setFocus] = useState(props.focus);
  const [step, setStep] = useState(props.step);
  const [searchable, setSearchable] = useState(false);
  /** What the search box holds, or null while it is closed. */
  const [query, setQuery] = useState<string | null>(null);
  const searching = query !== null;
  const scroll = useRef<ScrollView | null>(null);
  useEffect(() => {
    if (!searching) {
      return undefined;
    }
    // This runs before the navigator's handler, also while another screen covers this one.
    const subscription = BackHandler.addEventListener('hardwareBackPress', () => {
      if (!navigation.isFocused()) {
        return false;
      }
      setQuery(null);
      return true;
    });
    return () => subscription.remove();
  }, [searching]);
  const choose = (next: MemoryTab, node?: string) => {
    setQuery(null);
    setTab(next);
    setFocus(node);
    setStep(undefined);
  };
  const tabs = <MemoryTabs tab={tab} onChange={choose} />;
  if (tab === 'graph') {
    return (
      <Layout>
        <NavigationHeader
          variant="modal"
          title={MEMORY_TITLE}
          divider
          onBackPress={() => navigation.goBack()}
        />
        {tabs}
        <Graph app={app} chatId={chatId} focus={focus} visits={visits} />
      </Layout>
    );
  }
  const header = searching ? (
    <NavigationHeader
      variant="back"
      divider
      onBackPress={() => setQuery(null)}
      title={
        <View style={{ paddingRight: 16 }}>
          <InputBar
            autoFocus
            returnKeyType="search"
            placeholder={SEARCH_LABEL}
            accessibilityLabel={SEARCH_LABEL}
            value={query}
            onChangeText={(text) => {
              setQuery(text);
              scroll.current?.scrollTo({ y: 0, animated: false });
            }}
          />
        </View>
      }
    />
  ) : (
    <NavigationHeader
      variant="modal"
      title={MEMORY_TITLE}
      divider
      onBackPress={() => navigation.goBack()}
      RightSlot={
        tab === 'list' && searchable ? (
          <IconAction
            icon={SearchIcon}
            size="large"
            iconColor="primary"
            label={SEARCH_LABEL}
            onPress={() => setQuery('')}
          />
        ) : undefined
      }
    />
  );
  return (
    <ScreenPage
      title={MEMORY_TITLE}
      navigation={navigation}
      header={header}
      banner={tabs}
      scrollRef={scroll}
    >
      {tab === 'list' ? (
        <Memory
          app={app}
          chatId={chatId}
          focus={focus}
          loaded={props.loaded}
          query={query ?? ''}
          visits={visits}
          onSearchable={setSearchable}
          onAll={() => setFocus(undefined)}
          onAround={(node) => choose('graph', node)}
        />
      ) : (
        <Changes
          app={app}
          chatId={chatId}
          focus={step}
          listed={props.listed}
          visits={visits}
          onAll={() => setStep(undefined)}
        />
      )}
    </ScreenPage>
  );
}

const memoryScreen = defineScreen<MemoryParams>('hyperthymesia/memory', (props) => (
  <MemoryPage {...props.route.params} navigation={props.navigation} />
));

const roomScreen = defineScreen<RoomParams>('hyperthymesia/room', (props) => (
  <Room {...props.route.params} navigation={props.navigation} />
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

/** A chat with memories on this device. Pressing it opens its memories, or their history when that is all it has left, and the button beside it forgets them. */
function StoredChatRow(props: {
  app: App;
  chat: StoredChat;
  presence: Presence;
  onForgotten: () => void;
}) {
  const { app, chat, presence } = props;
  const { chatId, memories } = chat;
  const { View } = crack();
  const name = chat.name || (presence === 'asking' ? '이름 확인 중' : '이름을 모르는 채팅');
  const counted = memories.length
    ? `배운 기억 ${memories.length}개`
    : '지금 기억 없음 · 변경 기록만 있음';
  const newest = memories.slice(-NAMED_MEMORIES).reverse().join(', ');
  const gone = presence === 'gone';
  const forget = async () => {
    const pressed = await crack().showDialog({
      title: gone ? REMOVE_TITLE : RESET_TITLE,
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
    <View row items="center" gap={8}>
      <View flex>
        <LinkRow
          label={name}
          desc={`${counted}${chat.at ? ` · ${whenOf(chat.at)}` : ''}${newest ? `\n${newest}` : ''}`}
          onPress={() =>
            memoryScreen.open({
              app,
              chatId,
              tab: memories.length ? 'list' : 'changes',
              listed: true,
            })
          }
        />
      </View>
      <IconAction icon={RemoveIcon} label={`${name}의 기억 지우기`} onPress={forget} />
    </View>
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
      <Section title="채팅">
        {chats.length ? null : <Note text="이 기기에 기억이 저장된 채팅이 없습니다." />}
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

/** What the device keeps for every chat: their memories, and the file that carries them elsewhere. */
function Stored(props: { app: App; visits: number }) {
  const [imports, setImports] = useState(0);
  return (
    <Fragment>
      <Backup app={props.app} onImported={() => setImports((count) => count + 1)} />
      <StoredChats app={props.app} visits={props.visits + imports} />
    </Fragment>
  );
}

const storedChatsScreen = defineScreen<{ app: App }>('hyperthymesia/stored-chats', (props) => (
  <Page
    {...props}
    title={STORED_TITLE}
    content={(visits) => <Stored app={props.route.params.app} visits={visits} />}
  />
));

interface CollectionParams {
  app: App;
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
  const { app, collectionId } = props;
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
            onPress={() => ruleScreen.open({ app, collectionId, nodeId: rule.nodeId })}
          />
        ))}
        <Button
          variant="outline"
          size="default"
          fullWidth
          label="규칙 추가"
          onPress={() => ruleScreen.open({ app, collectionId })}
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
  const { app, collection, rule } = props;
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
                app.edit(collection, rule?.nodeId, {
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
            onPress={() => act(() => app.edit(collection, rule.nodeId, null), props.back)}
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
        <Note text="이 규칙은 모음에서 삭제되어 고칠 수 없습니다." />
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
  rewrite: 'AI로 검색문 만들기',
  replies: REPLY_CHECK_LABEL,
  checks: '판단 모델 확인',
  semantic: SEMANTIC_TITLE,
};

/** The features that ask an AI connection, in this screen's words, with the page where the player chooses their connections. It opens without a chat. */
export const aiFeatures = (app: App): Array<AiFeature> => {
  const place = `앱 설정 > ${SHARED_TITLE}`;
  return app
    .features(
      {
        features: FEATURES,
        data: SENT_LABELS,
        sameAsLearning: SAME_AS_LEARNING,
      },
      { place, open: () => sharedScreen.open({ app }) },
    )
    .map((feature) =>
      feature.id === 'rewrite'
        ? {
            ...feature,
            settings: {
              place: `${place} > ${ADVANCED_TITLE}`,
              open: () => advancedScreen.open({ app }),
            },
          }
        : feature,
    );
};

/** Each AI connection and model that is sent something, with what it gets and for which features, as the choices are now. */
function Sent(props: { sent: Destinations }) {
  const { Typo, View } = crack();
  const receivers = new Map<string, { name: string; data: Set<string>; features: Set<string> }>();
  for (const what of SENT) {
    for (const { credential, feature, model } of props.sent[what]) {
      const key = `${credential.id}:${model}`;
      const receiver = receivers.get(key) ?? {
        name: `${credential.name} · ${model || credential.defaultModel || '연결의 기본 모델'}`,
        data: new Set(),
        features: new Set(),
      };
      receivers.set(key, receiver);
      receiver.data.add(SENT_LABELS[what]);
      // Every check sends the memories it asks about, and is named for what else it sends.
      if (feature !== 'checks') {
        receiver.features.add(FEATURES[feature]);
      }
    }
  }
  return (
    <Fragment>
      {[...receivers].map(([key, { name, data, features }]) => (
        <View key={key} bg="secondary" rounded={12} ph={14} pv={12} gap={4}>
          <Typo size="xs" weight="medium">
            {name}
          </Typo>
          <Note text={[...data].join(', ')} />
          <Note text={`쓰는 기능: ${[...features].join(', ')}`} />
        </View>
      ))}
      <Note
        text={
          receivers.size
            ? '여기에 없는 것은 이 기기 밖으로 나가지 않습니다.'
            : '아무것도 보내지 않습니다.'
        }
      />
    </Fragment>
  );
}

/** What learning asks, as the picker of the ai plugin takes it. */
const selectionOf = (chosen: LearnModel | undefined): AiSelection => ({
  connection: choiceOf(chosen?.credential),
  model: chosen?.model ?? '',
  reasoning: chosen?.reasoning ?? 'default',
  reasoningBudget: chosen?.reasoningBudget,
});

const storeModel = (app: App, credential: string, selection: AiSelection) =>
  act(() =>
    app.learning.setModel({
      credential,
      model: selection.model,
      reasoning: selection.reasoning,
      reasoningBudget: selection.reasoningBudget,
    }),
  );

/** The connection and decision model that put what a scene needs first and check replies, with the switch of that check. */
function Deciding(props: { app: App; ai: Ai; credentials: ReadonlyArray<AiConnection> }) {
  const { app, ai, credentials } = props;
  const { Switch } = crack();
  const learner = useLearnModel(app)?.credential;
  const decider = useStored(app.decider, () => app.decider.credential());
  const model = useStored(app.decider, () => app.decider.model());
  const checking = useStored(app.replyChecks, () => app.replyChecks.on());
  const deciding = decidable(credentials, decider || learner);
  const provider = deciding && ai.decisionProviderOf(deciding.provider);
  const any = ai.connections('decide').length > 0;
  return (
    <Section title={DECIDER_TITLE}>
      <Note text={DECIDER_NOTE} />
      {any ? (
        <ai.AiModelPicker
          operation="decide"
          selection={{
            connection: decider ? choiceOf(decider) : { kind: 'inherited' },
            model,
          }}
          inherited={{
            label: SAME_AS_LEARNING,
            // One that has no decision model is no mistake to mark in red, so the note below tells of it.
            choice: choiceOf(decidable(credentials, learner)?.id),
          }}
          labels={{
            connection: DECIDER_LABEL,
            model: '모델',
            defaultModel: `연결의 기본 판단 모델${provider ? ` (${ai.defaultDecisionModel(provider)})` : ''}`,
          }}
          onChange={(selection) => {
            const credential =
              selection.connection.kind === 'explicit' ? selection.connection.id : '';
            act(async () => {
              if (credential !== decider) {
                await app.decider.set(credential);
              }
              if (selection.model !== model) {
                await app.decider.setModel(selection.model);
              }
            });
          }}
        />
      ) : (
        <ai.AiConnectionRow
          operation="decide"
          label={DECIDER_LABEL}
          choice={choiceOf(decider)}
          onChange={() => {}}
        />
      )}
      {any && !decider && !deciding ? (
        <Note text={learner ? DECIDER_LACKS.model : DECIDER_LACKS.connection} />
      ) : null}
      <Switch
        label={REPLY_CHECK_LABEL}
        description={REPLY_CHECK_NOTE}
        disabled={!deciding}
        value={!!deciding && checking}
        onValueChange={(on) => act(() => app.replyChecks.set(on))}
      />
    </Section>
  );
}

/** What every chat shares: whether they use the plugin, whom they learn with, how they find memories, and whom their decision model checks ask. */
function Shared(props: SharedParams & { visits: number }) {
  const { app, chatId } = props;
  const { Switch } = crack();
  // The ai plugin as it runs, for the picker it hands out.
  const ai = app.ai && getAi();
  const chosen = useLearnModel(app);
  const byDefault = useStored(app.choices, () => app.choices.byDefault());
  const how = useStored(app.learning, () => app.learning.settings());
  const semantic = useSemantic(app);
  const { loaded, credentials } = useCredentials(app);
  const [kept] = useLoaded(async () => {
    await app.ready;
    return {
      chats: (await app.graph.stored()).length,
      collections: (await app.graph.collections()).length,
    };
  }, [props.visits]);
  const learner = chosen && credentials.find((each) => each.id === chosen.credential);
  const index = semantic && indexStatus(semantic, undefined);
  const found = index && indexLine(index);
  return (
    <Fragment>
      <Section>
        <Switch
          label={EVERY_CHAT_LABEL}
          description={EVERY_CHAT_NOTE}
          value={byDefault}
          onValueChange={(on) => act(() => app.choices.setDefault(on))}
        />
      </Section>
      <Section title={LEARN_TITLE}>
        {ai ? (
          <ai.AiModelPicker
            operation="generate"
            selection={selectionOf(chosen)}
            reasoningElsewhere
            consequence={loaded && chosen && !learner ? NOT_LEARNING : undefined}
            labels={{
              connection: CONNECTION_LABEL,
              connectionDesc: '끝난 대화를 보내 기억할 것을 뽑습니다. 요금이나 한도가 쓰입니다.',
              model: '모델',
              defaultModel: `연결의 기본 모델${learner?.defaultModel ? ` (${learner.defaultModel})` : ''}`,
            }}
            onChange={(selection, connection) => {
              if (connection) {
                storeModel(app, connection.id, selection);
              }
            }}
          />
        ) : (
          <Note text={NO_AI} />
        )}
        {learner ? (
          <Switch
            label={AUTO_LABEL}
            description={
              how.auto
                ? `끝난 턴이 ${how.turns}개 모일 때마다 배웁니다.`
                : `‘${LEARN_NOW_LABEL}’를 누를 때만 배웁니다.`
            }
            value={how.auto}
            onValueChange={(auto) => act(() => app.learning.setSettings({ auto }))}
          />
        ) : null}
      </Section>
      {index && found ? (
        <Section>
          <LinkRow
            label={SEMANTIC_TITLE}
            desc={
              index.kind === 'off'
                ? found.text
                : `${index.pack.title} · ${found.tone ? found.text : index.pack.cloud ? '클라우드에서 찾음' : '이 기기에서 찾음'}`
            }
            tone={found.tone}
            onPress={() => semanticScreen.open({ app, chatId })}
          />
        </Section>
      ) : null}
      {ai && loaded ? <Deciding app={app} ai={ai} credentials={credentials} /> : null}
      <Section title="관리">
        <LinkRow
          label={COLLECTIONS_TITLE}
          desc={kept ? `모음 ${kept.collections}개` : undefined}
          onPress={() => collectionsScreen.open({ app })}
        />
        <LinkRow
          label={STORED_TITLE}
          desc={
            kept ? `채팅 ${kept.chats}개${app.userFiles ? ' · 내보내기·가져오기' : ''}` : undefined
          }
          onPress={() => storedChatsScreen.open({ app })}
        />
        <LinkRow
          label={ADVANCED_TITLE}
          desc="배우는 방법, 프롬프트, 데이터 전송 대상"
          onPress={() => advancedScreen.open({ app })}
        />
      </Section>
    </Fragment>
  );
}

/** Whether drafts are turned into search queries, and once they are, who writes them. */
function RewriteSection(props: { app: App; ai: Ai; credentials: ReadonlyArray<AiConnection> }) {
  const { app, ai, credentials } = props;
  const { Switch } = crack();
  const learn = useLearnModel(app);
  const on = useStored(app.rewriting, () => app.rewriting.on());
  const own = useStored(app.rewriting, () => app.rewriting.model());
  const chosen = own ?? learn;
  const writer = rewriteConnection(credentials, chosen);
  const connection = credentials.find((each) => each.id === chosen?.credential);
  const name = (own ? '' : chosen?.model) || connection?.defaultModel;
  const receiver = writer ? `(${writer.name} · ${chosen?.model || writer.defaultModel})` : '';
  return (
    <Section title={SEMANTIC_TITLE}>
      <Switch
        label={FEATURES.rewrite}
        value={on}
        description={`의미 검색을 쓸 때 입력을 잠시 멈추면 쓰던 메시지와 최근 메시지 최대 6개를 AI 모델${receiver}에 보내 검색문을 만듭니다. 원문도 함께 검색하며, 요청마다 비용이 들 수 있습니다.`}
        onValueChange={(next) => act(() => app.rewriting.set(next))}
      />
      {on ? (
        <ai.AiModelPicker
          operation="generate"
          selection={own ? selectionOf(own) : { connection: { kind: 'inherited' }, model: '' }}
          inherited={{ label: SAME_AS_LEARNING_MODEL, choice: choiceOf(learn?.credential) }}
          labels={{
            connection: '검색문 AI 연결',
            model: '검색문 모델',
            reasoning: '검색문 추론 강도',
            defaultModel: `${own ? '연결의 기본 모델' : SAME_AS_LEARNING_MODEL}${name ? ` (${name})` : ''}`,
          }}
          onChange={(selection, asked) => {
            // A model picked while the learning connection stands in stays on that connection, also
            // after learning moves to another.
            const stays = selection.connection.kind === 'explicit' || (!own && selection.model);
            const { model } = selection;
            const same = own && asked?.id === own.credential && model === own.model;
            act(() =>
              app.rewriting.setModel(
                stays && asked
                  ? {
                      credential: asked.id,
                      model,
                      reasoning: (same && selection.reasoning) || rewriteReasoning(asked, model),
                      reasoningBudget: selection.reasoningBudget ?? 2048,
                    }
                  : undefined,
              ),
            );
          }}
        />
      ) : null}
      {on && !writer ? <Note text={REWRITE_LACKS} /> : null}
    </Section>
  );
}

/** What has a good default: how rooms learn, the prompts, and where the features send what. */
function Advanced(props: { app: App }) {
  const { app } = props;
  const { Switch } = crack();
  const ai = app.ai && getAi();
  const chosen = useLearnModel(app);
  const how = useStored(app.learning, () => app.learning.settings());
  useStored(app.decider, () => app.decider.credential() + app.decider.model());
  useStored(app.replyChecks, () => app.replyChecks.on());
  useStored(app.rewriting, () => app.rewriting.on());
  useStored(app.rewriting, () => app.rewriting.model());
  useSemantic(app);
  const { credentials } = useCredentials(app);
  return (
    <Fragment>
      {ai ? (
        <Section title={LEARN_TITLE}>
          {chosen ? (
            <ai.AiReasoningRow
              selection={selectionOf(chosen)}
              onChange={(selection) => storeModel(app, chosen.credential, selection)}
            />
          ) : null}
          {how.auto ? (
            <NumberRow
              label={TURNS_LABEL}
              value={how.turns}
              min={1}
              max={20}
              onChange={(turns) => act(() => app.learning.setSettings({ turns }))}
            />
          ) : null}
          {app.agentic ? (
            <Switch
              label={AGENT_LABEL}
              description={AGENT_NOTE}
              value={how.agent}
              onValueChange={(agent) => act(() => app.learning.setSettings({ agent }))}
            />
          ) : null}
        </Section>
      ) : null}
      {ai && credentials.some((each) => each.supports.includes('generate')) ? (
        <RewriteSection app={app} ai={ai} credentials={credentials} />
      ) : null}
      <Section title={PROMPTS_TITLE}>
        {PROMPTS.filter((name) => ai || name === 'note').map((name) => (
          <PromptRow key={name} app={app} name={name} />
        ))}
      </Section>
      <Section title="데이터 전송 대상">
        <Sent sent={app.destinations()} />
      </Section>
    </Fragment>
  );
}

const advancedScreen = defineScreen<{ app: App }>('hyperthymesia/advanced', (props) => (
  <Page
    {...props}
    title={ADVANCED_TITLE}
    content={(visits) => <Advanced key={visits} {...props.route.params} />}
  />
));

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
    semanticScreen.register(),
    advancedScreen.register(),
    memoryScreen.register(),
    askScreen.register(),
    memoryEditScreen.register(),
    collectionsScreen.register(),
    collectionScreen.register(),
    ruleScreen.register(),
    wikiScreen.register(),
  ];
  return () => undo.forEach((each) => each());
}

/** Opens the room's screen for the chat. */
export const openRoom = (app: App, chatId: string): void => roomScreen.open({ app, chatId });

/** Opens the chat's change history at one step. */
export const openChange = (app: App, chatId: string, checkpoint: number): void =>
  memoryScreen.open({ app, chatId, tab: 'changes', step: checkpoint });

/** Opens the screen of what every chat shares. */
export const openShared = (app: App): void => sharedScreen.open({ app });
