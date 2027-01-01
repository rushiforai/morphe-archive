// What the plugin shows on a message the player sent with reminders: a row of pills inside the
// message's row, above its text, one per reminder, as the chips above the input named them. A story
// chat draws each row of its list with EpisodeChatMessage, which gets the row's messages, the
// versions of one turn, as `messageGroup` (module 8149). The novel layout then draws
// the row's parts in MessageWrapper, which puts a player's message between two dividers (module
// 8209) and is not told which message it draws, so the row hands its reminders down in a context.
// The bubble layout (module 8172) has no MessageWrapper: it draws the message in ChatBubble (module
// 8202), which reads the same context and gets the pills above the bubble, on the player's side.
// A story event's direction is a row of its own, after the row of the reply it follows: its
// `messageGroup` is the direction alone, the reply's versions come as `pairedAnswer`, and it is
// drawn by PlotDirectionMessage (module 8150), in neither MessageWrapper nor ChatBubble. So the
// reply's row is the one that holds its versions, and a direction's row gets no pill.
// The pills are read from what the plugin recorded for the chat that is open. A fork made in this app
// gets the records of the chat it was made from; the messages of one made elsewhere show none.
// Tapping a pill opens the dialog a chip in the composer opens, with what the message went out with.
//
// A reply the continuity check flagged (check/continuity.ts) gets one pill under its text, or under its bubble, while the
// reply still reads as it was checked. It opens to the sentence and the memory it contradicts, and
// can be dismissed there. The flag is in memory only, so it is gone after a restart.
// In a chat whose messages are given reminders the dialog also repairs the reply: it rerolls it through Crack's
// own reroll, handleReroll of useEpisodeChatSocketAction (modules 8030 and 8151),
// and the reroll is given the flagged memory besides what it recalls (deliver/delivery.ts). Crack
// drops a reroll asked for while it judges or enters a story event, without saying so; the memory
// then goes with the next reroll.
//
// Under a row, in both layouts and outside what Crack draws of the message, a line each names the changes
// to the chat's memories that happened after it (room/timeline.ts), but for the learning runs. A line
// opens its step in the change history. A row with more than STEPS_SHOWN folds them into one line.
import type { App } from '../app.ts';
import type { Flag } from '../check/continuity.ts';
import { statement } from '../compose/recall.ts';
import type { LogItem } from '../store/changelog.ts';
import { labelOf } from '../store/delivery.ts';
import type { Reminder } from '../store/delivery.ts';
import { inspectSent } from './composer.tsx';
import { MemoryCount } from './memory-count.tsx';
import { countsOf, headlineOf, onlyChangeOf, openChange } from './screens.tsx';
import { crackHook, useChatIdOfScreen } from '../../../lib/chat-screen.ts';
import { crack, findDesignSystem, showToast } from '../../../lib/crack.ts';
import {
  createContext,
  ErrorBoundary,
  Fragment,
  h,
  wrapFunction,
  native,
  useContext,
  useEffect,
  useState,
  useStored,
} from '../../../lib/react.ts';
import type { Node } from '../../../lib/react.ts';
import type { StoryMessage } from '../../../lib/crack-chat.ts';
import { errorMessage } from '../../../lib/util.ts';

/** The props of EpisodeChatMessage the wrapper reads. Crack passes more, which the wrapper passes on. */
interface MessageRowProps {
  messageGroup: ReadonlyArray<StoryMessage>;
}

/** The row's reply that the continuity check flagged, as long as it still reads as it was checked. */
function flagged(
  app: App,
  chatId: string | null,
  messageGroup: MessageRowProps['messageGroup'],
): Flag | undefined {
  if (chatId === null || !app.continuity) {
    return undefined;
  }
  for (const each of messageGroup) {
    const flag = app.continuity.flag(chatId, each._id);
    if (flag && each.content === flag.reply) {
      return flag;
    }
  }
  return undefined;
}

const FLAG_LABEL = '연속성 확인 · 1';
const FLAG_NOTE =
  '판단 모델이 이 답변이 기억과 어긋난다고 보았습니다. 이야기가 실제로 바뀐 것일 수도 있으니 직접 확인해 주세요.';
const REPAIR_LABEL = '기억 붙여 다시 생성';
const REPAIR_NOTE = `${REPAIR_LABEL}하면 이 기억을 붙여 답변을 다시 생성합니다.`;
/** Crack's limit of replies to one message, and what its reroll button says past it (modules 8165 and 8151). */
const REPLIES_PER_MESSAGE = 5;
const TOO_MANY_REPLIES = '리롤 횟수를 초과했습니다';

/** Crack's reroll, called as its reroll button calls it. */
type Reroll = (options: Record<string, boolean>) => void;

/** A hook: Crack's reroll of the story chat being drawn, or undefined when it cannot be found. */
function useReroll(): Reroll | undefined {
  const useSocketAction = crackHook<{ handleReroll: Reroll } | null>('useEpisodeChatSocketAction');
  return useSocketAction()?.handleReroll;
}

/**
 * Opens a flag: the sentence, when one is known, the memory it contradicts, and a way to dismiss it, and, in a chat
 * whose messages are given reminders, to reroll the reply with the memory. `replies` counts the row's replies.
 */
function inspectFlag(
  app: App,
  chatId: string,
  flag: Flag,
  reroll: Reroll | undefined,
  replies: number,
): void {
  const { Typo, View, showDialog } = crack();
  const repairs = reroll !== undefined && app.delivery.reminds(chatId);
  const part = (label: string, text: string) => (
    <View gap={4}>
      <Typo size="xs" fontColor="mutedForeground">
        {label}
      </Typo>
      <Typo size="sm">{text}</Typo>
    </View>
  );
  const children = (
    <View gap={12}>
      {flag.passage ? part('답변의 문장', flag.passage) : null}
      {part(`기억 · ${flag.entry.title}`, statement(flag.entry))}
      {part('출처', flag.entry.source)}
    </View>
  );
  showDialog({
    title: '연속성 확인',
    size: 'medium',
    children,
    description: repairs ? `${FLAG_NOTE} ${REPAIR_NOTE}` : FLAG_NOTE,
    descriptionAlign: 'left',
    primaryLabel: repairs ? REPAIR_LABEL : '닫기',
    secondaryLabel: '무시',
  }).then(
    (answer) => {
      if (answer === 'secondary') {
        app.continuity?.close(chatId);
      }
      if (answer !== 'primary' || !repairs) {
        return;
      }
      if (replies >= REPLIES_PER_MESSAGE) {
        return showToast(TOO_MANY_REPLIES, 'error');
      }
      app.delivery.repair(chatId, [flag.entry.nodeId]);
      reroll({
        hasPressedSituationalPrompt: false,
        isAutoPlay: false,
        isContinue: false,
        isRecommended: false,
        isReroll: true,
      });
    },
    (error: unknown) => showToast(errorMessage(error), 'error'),
  );
}

/** The props of MessageWrapper the wrapper reads. */
interface MessageWrapperProps {
  role?: string;
  children?: Node;
}

/** The row being drawn: its chat, and the reminders its message went out with. */
interface SentRow {
  chatId: string | null;
  reminders: ReadonlyArray<Reminder>;
  /** Opens the flag on the row's reply. */
  inspect?: () => void;
}

const NONE: SentRow = { chatId: null, reminders: [] };
const NO_REMINDERS: ReadonlyArray<Reminder> = [];

/** The props of ChatBubble the wrapper reads. */
interface ChatBubbleProps {
  children?: Node;
}

/** How many changes after one message each get a line of their own. */
const STEPS_SHOWN = 3;

/** What a change did, on one line. A change of one entry, or of its place on the standing list, is told by its name. */
function lineOf(item: LogItem): string {
  const headline = headlineOf(item);
  const named = onlyChangeOf(item) && !item.rewound && !item.collections?.length;
  const line = named ? headline : `${headline} · ${countsOf(item)}`;
  return item.cause === 'reset' ? line : `기억 · ${line}`;
}

let useDataState: (() => { sortOrder: string } | undefined) | undefined;

/** A hook: the order the story chat's list is sorted in. Crack's hook throws outside a story chat. */
function useSortOrder(): string {
  useDataState ??= crackHook<{ sortOrder: string }>('useEpisodeChatDataState');
  return useDataState()?.sortOrder ?? 'desc';
}

/** The changes to the chat's memories after one message. */
function StepsAfter(props: { app: App; chatId: string; messageId: string }) {
  const { app, chatId, messageId } = props;
  const sortOrder = useSortOrder();
  const [unfolded, setUnfolded] = useState(false);
  const steps = useStored(app.timeline, () => app.timeline.after(chatId, sortOrder, messageId));
  useEffect(() => app.timeline.open(chatId, sortOrder), [chatId, sortOrder]);
  if (!steps || !findDesignSystem()) {
    return null;
  }
  const { View } = crack();
  const folds = steps.length > STEPS_SHOWN;
  return (
    <View ph={16} pt={8} items="start">
      {folds ? (
        <StepLine
          text={`기억 변경 ${steps.length}번`}
          mark={unfolded ? '접기' : '펼치기'}
          onPress={() => setUnfolded(!unfolded)}
        />
      ) : null}
      {folds && !unfolded
        ? null
        : steps.map((step) => (
            <StepLine
              key={step.checkpoint}
              text={lineOf(step)}
              mark="›"
              onPress={() => openChange(app, chatId, step.checkpoint)}
            />
          ))}
    </View>
  );
}

function StepLine(props: { text: string; mark: string; onPress(): void }) {
  const { Pressable, Typo, View } = crack();
  return (
    <Pressable
      row
      items="center"
      gap={6}
      pv={8}
      pressedEffect
      accessibilityRole="button"
      accessibilityLabel={props.text}
      style={{ maxWidth: '100%' }}
      onPress={() => props.onPress()}
    >
      <View style={{ flexShrink: 1 }}>
        <Typo size="xs" leading="none" fontColor="lineGray2" numberOfLines={1}>
          {props.text}
        </Typo>
      </View>
      <Typo size="xs" leading="none" fontColor="lineGray2">
        {props.mark}
      </Typo>
    </Pressable>
  );
}

/** The IDs of a row's messages, the oldest first: the versions of one reply, or one message. */
const idsOf = (messageGroup: MessageRowProps['messageGroup']): Array<string> =>
  messageGroup.map(({ _id }) => _id).sort();

/** Wraps Crack's EpisodeChatMessage, MessageWrapper, and ChatBubble. Returns the undo. */
export function installMessageUi(app: App): () => void {
  const Sent = createContext<SentRow>(NONE);
  const unwrapRow = wrapFunction<MessageRowProps>('EpisodeChatMessage', (EpisodeChatMessage) => {
    function HyperthymesiaChatMessage(props: MessageRowProps) {
      const chatId = useChatIdOfScreen();
      const message = props.messageGroup.find(({ role }) => role === 'user');
      const messageId = message ? message._id : null;
      const reminders = useStored(app.deliveries, () =>
        chatId !== null && messageId !== null
          ? app.deliveries.reminders(chatId, messageId)
          : undefined,
      );
      const flag = useStored(app.continuity, () => flagged(app, chatId, props.messageGroup));
      const reroll = useReroll();
      useEffect(() => {
        if (chatId !== null && messageId !== null) {
          app.deliveries.open(chatId);
        }
      }, [chatId, messageId]);
      const inspect =
        flag && chatId !== null
          ? () => inspectFlag(app, chatId, flag, reroll, props.messageGroup.length)
          : undefined;
      // One view, because an inverted list lays the parts of a row out from the bottom up.
      const { View } = native();
      return (
        <View>
          <Sent.Provider
            value={
              reminders || inspect
                ? { chatId, reminders: reminders || NO_REMINDERS, inspect }
                : NONE
            }
          >
            <EpisodeChatMessage {...props} />
          </Sent.Provider>
          {chatId === null ? null : (
            <ErrorBoundary fallback={null}>
              {idsOf(props.messageGroup).map((id) => (
                <StepsAfter key={id} app={app} chatId={chatId} messageId={id} />
              ))}
            </ErrorBoundary>
          )}
        </View>
      );
    }
    // A row whose story chat state cannot be read is drawn as Crack draws it.
    return function GuardedChatMessage(props: MessageRowProps) {
      return (
        <ErrorBoundary fallback={<EpisodeChatMessage {...props} />}>
          <HyperthymesiaChatMessage {...props} />
        </ErrorBoundary>
      );
    };
  });
  const unwrapParts = wrapFunction<MessageWrapperProps>('MessageWrapper', (MessageWrapper) => {
    return function HyperthymesiaMessageWrapper(props: MessageWrapperProps) {
      const { chatId, reminders, inspect } = useContext(Sent);
      if (inspect && props.role !== 'user' && findDesignSystem()) {
        return (
          <MessageWrapper {...props}>
            {props.children}
            <FlagPill key="hyperthymesia-flag" onPress={inspect} />
          </MessageWrapper>
        );
      }
      if (props.role !== 'user' || chatId === null || !reminders.length || !findDesignSystem()) {
        return <MessageWrapper {...props} />;
      }
      return (
        <MessageWrapper {...props}>
          <Pills
            key="hyperthymesia-pills"
            reminders={reminders}
            onPress={(reminder) => inspectSent(app, chatId, reminder)}
          />
          {props.children}
        </MessageWrapper>
      );
    };
  });
  const unwrapBubble = wrapFunction<ChatBubbleProps>('ChatBubble', (ChatBubble) => {
    return function HyperthymesiaChatBubble(props: ChatBubbleProps) {
      const { chatId, reminders, inspect } = useContext(Sent);
      if (chatId === null || (!reminders.length && !inspect) || !findDesignSystem()) {
        return <ChatBubble {...props} />;
      }
      return (
        <Fragment>
          {reminders.length ? (
            <Pills
              bubble
              reminders={reminders}
              onPress={(reminder) => inspectSent(app, chatId, reminder)}
            />
          ) : null}
          <ChatBubble {...props} />
          {inspect ? <FlagPill bubble onPress={inspect} /> : null}
        </Fragment>
      );
    };
  });
  return () => {
    unwrapRow();
    unwrapParts();
    unwrapBubble();
  };
}

/** `bubble` is for the bubble layout, whose row already keeps its parts off the screen's edges. */
function FlagPill(props: { bubble?: boolean; onPress(): void }) {
  const { Pressable, Typo, View } = crack();
  return (
    <View row ph={props.bubble ? 0 : 16} pt={props.bubble ? 6 : 12}>
      <Pressable
        accessibilityRole="button"
        accessibilityLabel={FLAG_LABEL}
        pressedEffect
        border
        rounded={12}
        bg="card"
        style={{ paddingHorizontal: 10, paddingVertical: 4 }}
        onPress={() => props.onPress()}
      >
        <Typo size="xs" leading="none" fontColor="primary" numberOfLines={1}>
          {FLAG_LABEL}
        </Typo>
      </Pressable>
    </View>
  );
}

function Pills(props: {
  bubble?: boolean;
  reminders: ReadonlyArray<Reminder>;
  onPress(reminder: Reminder): void;
}) {
  const { Pressable, Typo, View } = crack();
  const manual = props.reminders.filter((item) => item.origin === 'manual');
  const picked = new Set(manual.map((item) => item.nodeId));
  const auto = props.reminders.filter(
    (item) => item.origin === 'auto' && (!item.nodeId || !picked.has(item.nodeId)),
  );
  return (
    <View
      row
      gap={6}
      ph={props.bubble ? 0 : 16}
      pb={props.bubble ? 6 : 12}
      style={{ flexWrap: 'wrap', justifyContent: props.bubble ? 'flex-end' : 'flex-start' }}
    >
      {manual.concat(auto.length === 1 ? auto : []).map((reminder, index) => (
        <Pressable
          key={index}
          accessibilityRole="button"
          accessibilityLabel={`보낸 기억 ${reminder.title}`}
          pressedEffect
          border
          rounded={12}
          bg="card"
          style={{ paddingHorizontal: 10, paddingVertical: 4 }}
          onPress={() => props.onPress(reminder)}
        >
          <Typo size="xs" leading="none" fontColor="primary" numberOfLines={1}>
            {labelOf(reminder)}
          </Typo>
        </Pressable>
      ))}
      {auto.length > 1 ? (
        <MemoryCount
          items={auto.map((item, index) => ({
            id: item.nodeId ?? String(index),
            title: item.title,
            text: item.statement,
            onPress: () => props.onPress(item),
          }))}
        />
      ) : null}
    </View>
  );
}
