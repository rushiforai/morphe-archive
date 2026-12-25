// What the plugin shows on a message the player sent with reminders: a row of pills inside the
// message's row, above its text, one per reminder, as the chips above the input named them. A story
// chat draws each row of its list with EpisodeChatMessage, which gets the row's messages, the
// versions of one turn, as `messageGroup` (module 8142). The novel layout then draws
// the row's parts in MessageWrapper, which puts a player's message between two dividers (module
// 8190) and is not told which message it draws, so the row hands its reminders down in a context.
// The bubble layout (module 8165) has no MessageWrapper: it draws the message in ChatBubble (module
// 8183), which reads the same context and gets the pills above the bubble, on the player's side.
// A story event's direction is a row of its own, after the row of the reply it follows: its
// `messageGroup` is the direction alone, the reply's versions come as `pairedAnswer`, and it is
// drawn by PlotDirectionMessage (module 8143), in neither MessageWrapper nor ChatBubble. So the
// reply's row is the one that holds its versions, and a direction's row gets no pill.
// The pills are read from what the plugin recorded for the chat that is open, so a message copied
// into a fork shows none.
// Tapping a pill opens the dialog a chip in the composer opens, with what the message went out with.
//
// The row also shows a message as typed while Crack still stores it with its `[OOC 기억]` block: from
// the moment the message is stored until the edit that takes the block out has answered.
//
// A reply the continuity check flagged (check/continuity.ts) gets one pill under its text, or under its bubble, while the
// reply still reads as it was checked. It opens to the sentence and the memory it contradicts, and
// can be dismissed there. The flag is in memory only, so it is gone after a restart.
// In a chat that allowed reminders the dialog also repairs the reply: it rerolls it through Crack's
// own reroll, handleReroll of useEpisodeChatSocketAction (modules 8034 and 8144),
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
import type { Reminder } from '../store/delivery.ts';
import { inspectSent } from './composer.tsx';
import { countsOf, headlineOf, openChange } from './screens.tsx';
import { crackHook, useChatIdOfScreen } from '../../../lib/chat-screen.ts';
import { crack, findDesignSystem, showToast } from '../../../lib/crack.ts';
import {
  createContext,
  ErrorBoundary,
  Fragment,
  h,
  isFunctionComponent,
  native,
  useContext,
  useEffect,
  useState,
  useSyncExternalStore,
} from '../../../lib/react.ts';
import type { Component, Node } from '../../../lib/react.ts';
import { errorMessage, isRecord } from '../../../lib/util.ts';

/** The props of EpisodeChatMessage the wrapper reads. Crack passes more, which the wrapper passes on. */
interface MessageRowProps {
  messageGroup?: unknown;
}

/** The player's message in a row, or null for a row of the story's. */
function userMessage(messageGroup: unknown): { _id: string; content: string } | null {
  if (!Array.isArray(messageGroup)) {
    return null;
  }
  const message: unknown = messageGroup.find(
    (each: unknown) => isRecord(each) && each.role === 'user',
  );
  return isRecord(message) && typeof message._id === 'string' && typeof message.content === 'string'
    ? { _id: message._id, content: message.content }
    : null;
}

/** The row's reply that the continuity check flagged, as long as it still reads as it was checked. */
function flagged(app: App, chatId: string | null, messageGroup: unknown): Flag | undefined {
  if (chatId === null || !app.continuity || !Array.isArray(messageGroup)) {
    return undefined;
  }
  for (const each of messageGroup as Array<unknown>) {
    if (!isRecord(each) || typeof each._id !== 'string') {
      continue;
    }
    const flag = app.continuity.flag(chatId, each._id);
    if (flag && each.content === flag.reply) {
      return flag;
    }
  }
  return undefined;
}

const FLAG_LABEL = '연속성 확인 · 1';
const FLAG_NOTE =
  '판단 모델이 이 문장이 기억과 어긋난다고 보았습니다. 이야기가 실제로 바뀐 것일 수도 있으니 직접 확인해 주세요.';
const REPAIR_LABEL = '기억 붙여 다시 생성';
const REPAIR_NOTE = `${REPAIR_LABEL}하면 이 기억을 메시지에 붙여 답변을 다시 생성합니다.`;
/** Crack's limit of replies to one message, and what its reroll button says past it (modules 8158 and 8144). */
const REPLIES_PER_MESSAGE = 5;
const TOO_MANY_REPLIES = '리롤 횟수를 초과했습니다';

/** Crack's reroll, called as its reroll button calls it. */
type Reroll = (options: Record<string, boolean>) => void;

/** A hook: Crack's reroll of the story chat being drawn, or undefined when it cannot be found. */
function useReroll(): Reroll | undefined {
  const useSocketAction = crackHook<{ handleReroll?: Reroll } | null>('useEpisodeChatSocketAction');
  const reroll = useSocketAction()?.handleReroll;
  return typeof reroll === 'function' ? reroll : undefined;
}

/**
 * Opens a flag: the sentence, the memory it contradicts, and a way to dismiss it, and, in a chat
 * that allowed reminders, to reroll the reply with the memory. `replies` counts the row's replies.
 */
function inspectFlag(
  app: App,
  chatId: string,
  flag: Flag,
  reroll: Reroll | undefined,
  replies: number,
): void {
  const { Typo, View, showDialog } = crack();
  const repairs = reroll !== undefined && app.delivery.repairs(chatId);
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
      {part('답변의 문장', flag.passage)}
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
        app.continuity?.dismiss(chatId);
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
  role?: unknown;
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

/** What a change did, on one line. A change of one entry is told by the entry's name. */
function lineOf(item: LogItem): string {
  const headline = headlineOf(item);
  const named = item.changes.length === 1 && !item.rewound && !item.collections?.length;
  const line = named ? headline : `${headline} · ${countsOf(item)}`;
  return item.cause === 'reset' ? line : `기억 · ${line}`;
}

let useDataState: (() => unknown) | undefined;

/** A hook: the order the story chat's list is sorted in. Crack's hook throws outside a story chat. */
function useSortOrder(): string {
  useDataState ??= crackHook<unknown>('useEpisodeChatDataState');
  const state = useDataState();
  return isRecord(state) && state.sortOrder === 'asc' ? 'asc' : 'desc';
}

/** The changes to the chat's memories after one message. */
function StepsAfter(props: { app: App; chatId: string; messageId: string }) {
  const { app, chatId, messageId } = props;
  const sortOrder = useSortOrder();
  const [unfolded, setUnfolded] = useState(false);
  const steps = useSyncExternalStore(
    (onChange) => app.timeline.onChange(onChange),
    () => app.timeline.after(chatId, sortOrder, messageId),
  );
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
const idsOf = (messageGroup: unknown): Array<string> =>
  (Array.isArray(messageGroup) ? messageGroup : [])
    .flatMap((each: unknown) => (isRecord(each) && typeof each._id === 'string' ? [each._id] : []))
    .sort();

/** Wraps Crack's EpisodeChatMessage, MessageWrapper, and ChatBubble. Returns the undo. */
export function installMessageUi(app: App): () => void {
  const Sent = createContext<SentRow>(NONE);
  const unwrapRow = palace.react.wrapComponent<unknown>('EpisodeChatMessage', (Original) => {
    if (!isFunctionComponent<MessageRowProps>(Original)) {
      return Original;
    }
    const EpisodeChatMessage = Original;
    function HyperthymesiaChatMessage(props: MessageRowProps) {
      const chatId = useChatIdOfScreen();
      const message = userMessage(props.messageGroup);
      const messageId = message ? message._id : null;
      // The row also takes what editing and copying start from out of its messages, so they get the typed text too.
      const typed = useSyncExternalStore(
        (onChange) => app.delivery.onChange(onChange),
        () =>
          chatId !== null && message
            ? app.delivery.shown(chatId, message._id, message.content)
            : undefined,
      );
      const messageGroup =
        typed !== undefined && Array.isArray(props.messageGroup)
          ? props.messageGroup.map((each: unknown) =>
              isRecord(each) && each._id === messageId ? { ...each, content: typed } : each,
            )
          : props.messageGroup;
      const reminders = useSyncExternalStore(
        (onChange) => app.deliveries.onChange(onChange),
        () =>
          chatId !== null && messageId !== null
            ? app.deliveries.reminders(chatId, messageId)
            : undefined,
      );
      const flag = useSyncExternalStore(
        (onChange) => (app.continuity ? app.continuity.onChange(onChange) : () => {}),
        () => flagged(app, chatId, props.messageGroup),
      );
      const reroll = useReroll();
      useEffect(() => {
        if (chatId !== null && messageId !== null) {
          app.deliveries.open(chatId);
        }
      }, [chatId, messageId]);
      const inspect =
        flag && chatId !== null
          ? () =>
              inspectFlag(
                app,
                chatId,
                flag,
                reroll,
                Array.isArray(props.messageGroup) ? props.messageGroup.length : 0,
              )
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
            <EpisodeChatMessage {...props} messageGroup={messageGroup} />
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
  const unwrapParts = palace.react.wrapComponent<unknown>('MessageWrapper', (Original) => {
    if (!isFunctionComponent<MessageWrapperProps>(Original)) {
      return Original;
    }
    const MessageWrapper: Component<MessageWrapperProps> = Original;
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
  const unwrapBubble = palace.react.wrapComponent<unknown>('ChatBubble', (Original) => {
    if (!isFunctionComponent<ChatBubbleProps>(Original)) {
      return Original;
    }
    const ChatBubble: Component<ChatBubbleProps> = Original;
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
  return (
    <View
      row
      gap={6}
      ph={props.bubble ? 0 : 16}
      pb={props.bubble ? 6 : 12}
      style={{ flexWrap: 'wrap', justifyContent: props.bubble ? 'flex-end' : 'flex-start' }}
    >
      {props.reminders.map((reminder, index) => (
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
            {`${reminder.origin === 'auto' ? '자동 · ' : '@ '}${reminder.title}`}
          </Typo>
        </Pressable>
      ))}
    </View>
  );
}
