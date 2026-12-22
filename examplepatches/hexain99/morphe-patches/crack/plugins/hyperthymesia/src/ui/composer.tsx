// What the plugin shows in the composer of an opted-in story chat: the `@` trigger button next to
// Crack's shortcuts `(/)` button, the results of an `@` search, and the chips of what the player
// picked and of what the draft recalls by itself. While the player edits their newest message, the
// `@` button sits next to Crack's cancel button and the chips are what the message would be sent
// with now, which it keeps once the edit is confirmed and its reply's next reroll is given. ChatInput gets the draft, cursor, and toolbar
// (`ExpandedArea`) as props (Crack 2.2.12, modules 7183 and 8152), so the wrapper reads them there
// and writes drafts back through Crack's callbacks. Other chats, and a Crack whose design system
// cannot be found, get the input as Crack draws it.
import type { App } from '../app.ts';
import type { ComposerState } from '../compose/composer.ts';
import { mentionAt, toggleMention } from '../compose/mention.ts';
import type { Chip } from '../compose/preview.ts';
import { statement } from '../compose/recall.ts';
import type { Reminder } from '../store/delivery.ts';
import type { Entry } from '../store/view.ts';
import { BusyPill, indexingLabel, useIndexing, useLearning } from './learning-pill.tsx';
import { Details, detailsOf } from './screens.tsx';
import { crackExport, useChatOfSettingsScreen } from '../../../lib/chat-screen.ts';
import { crack, findDesignSystem, showToast } from '../../../lib/crack.ts';
import {
  childrenOf,
  type Component,
  type Context,
  Fragment,
  h,
  isElement,
  isFunctionComponent,
  native,
  type Node,
  useContext,
  useEffect,
  useRef,
  useState,
  useSyncExternalStore,
  withChildren,
} from '../../../lib/react.ts';
import { errorMessage, isRecord } from '../../../lib/util.ts';

interface SelectionEvent {
  nativeEvent?: { selection?: { start?: number; end?: number } };
}

/** The props of ChatInput the wrapper reads. Crack passes more, which the wrapper passes on. */
interface ChatInputProps {
  inputValue?: unknown;
  inputSelection?: unknown;
  inputRef?: unknown;
  disabled?: boolean;
  isProhibited?: boolean;
  ExpandedArea?: Node;
  onChangeText?: (text: string) => void;
  onSelectionChange?: (event: SelectionEvent) => void;
}

interface InputSessionActions {
  requestInputFocus?: () => void;
}

interface Insets {
  top: number;
  bottom: number;
  left: number;
  right: number;
}

interface ProvidingContext<T> extends Context<T> {
  Provider: Component<{ value: T; children?: Node }>;
}

interface ShortcutTypes {
  button: unknown;
  reset: unknown;
  tooltip: unknown;
}

const SELECTION_HOLD_MS = 300;
const PROBLEMS = {
  stale: '고른 기억이 바뀌었거나 이 채팅에서 빠졌습니다. 빼거나 다시 골라 주세요.',
  over: '고른 기억이 한도를 넘습니다. 하나를 빼 주세요.',
};
const HELD = ' — 메시지를 보내지 않았습니다.';
const EDIT_HELD = ' — 수정을 마치지 않았습니다.';
const EDIT_NOTE = '기억은 이 메시지의 답변을 생성하거나 다시 생성할 때 붙습니다.';
/** The props of Crack's send button the hold reads (InputActionButton, Crack 2.2.12, module 8157). */
interface SendButtonProps {
  streamingStatus?: unknown;
  isAutoPlay?: boolean;
  onPress?: () => void;
}
/** The statuses in which the button stops a reply instead of sending. */
const REPLYING = ['streaming', 'loading'];
const CHIP_NOTES: Record<Chip['status'], string> = {
  in: '',
  stale: ' · 바뀜',
  over: ' · 한도 초과',
  repeat: ' · 중복',
};
const STATUS_NOTES: Record<Chip['status'], string> = {
  in: '',
  stale: '고른 뒤에 바뀌었거나 이 채팅에서 빠져서 붙지 않습니다.',
  over: '한도를 넘어 이번 메시지에는 붙지 않습니다.',
  repeat: '앞의 기억과 같은 문장이라 한 번만 붙습니다.',
};
const SENTENCE_LABEL = '메시지에 붙는 문장';
const SENT_SENTENCE_LABEL = '메시지에 붙인 문장';
/** The most a chip's dialog grows before its content scrolls, in dp. */
const DIALOG_CONTENT_HEIGHT = 420;
/** The most the `@` search results grow before they scroll, in dp: about four entries. */
const RESULTS_HEIGHT = 220;

/** Why a reminder came, for the player to read. `writing` names the text it was recalled from, such as `쓰고 있는 글`. */
function reasonOf(reminder: Pick<Reminder, 'origin' | 'why'>, writing: string): string {
  const why = reminder.why;
  if (!why)
    return reminder.origin === 'manual'
      ? '@로 직접 고른 기억입니다.'
      : '자동으로 떠올린 기억입니다.';
  switch (why.by) {
    case 'words':
      return `${writing}의 ${why.words.map((word) => `‘${word}’`).join(', ')}에 맞아 자동으로 떠올렸습니다.`;
    case 'reply':
      if (!why.words.length) return 'AI 답변과 뜻이 가까워 자동으로 떠올렸습니다.';
      return `AI 답변 속 ${why.words.map((word) => `‘${word}’`).join(', ')}에 맞아 자동으로 떠올렸습니다.`;
    case 'link':
      return `떠올린 기억 ‘${why.from.title}’에 이어져 있어 함께 떠올렸습니다.`;
    case 'meaning':
      return `${writing}과 뜻이 가까워 자동으로 떠올렸습니다.`;
    case 'repair':
      return '이전 AI 답변이 이 기억과 어긋나, 연속성 확인에서 다시 생성하며 붙였습니다.';
  }
}

function selectionOf(selection: unknown, draft: string): { start: number; end: number } {
  if (!isRecord(selection)) return { start: draft.length, end: draft.length };
  const start = typeof selection.start === 'number' ? selection.start : undefined;
  const end = typeof selection.end === 'number' ? selection.end : undefined;
  if (start !== undefined && end !== undefined) return { start, end };
  const cursor = end ?? start ?? draft.length;
  return { start: cursor, end: cursor };
}

function hasFocus(value: unknown): value is { focus(): void } {
  return isRecord(value) && typeof value.focus === 'function';
}

function useFocusInput(inputRef: unknown): () => void {
  const useSessionActions = crackExport<() => InputSessionActions>('useChatInputSessionActions');
  let actions: InputSessionActions | null = null;
  if (useSessionActions) {
    try {
      actions = useSessionActions();
    } catch {
      actions = null;
    }
  }
  return () => {
    if (actions?.requestInputFocus) {
      actions.requestInputFocus();
      return;
    }
    const input = isRecord(inputRef) ? inputRef.current : null;
    if (hasFocus(input)) input.focus();
  };
}

/**
 * The player's newest message among the chat's messages last read, which is the one a reroll
 * answers (deliver/delivery.ts), or null while they are not in memory. Crack's list draws it in a
 * row of its own, above the row of its replies (Crack 2.2.12, module 7114).
 */
function newestOwn(app: App, chatId: string): string | null {
  const recent = app.sessions.context(chatId).recent || [];
  const at = recent.map((turn) => turn.role).lastIndexOf('user');
  return at < 0 ? null : (recent[at].id ?? null);
}

/**
 * The stored message the player is editing in the story chat's input, the player's own or a reply
 * (Crack 2.2.12, modules 7100 and 8152), or null. An edit goes out as a PATCH, never with reminders.
 */
function useEditing(): { id: unknown; role: unknown; content: unknown } | null {
  const useDataState = crackExport<() => unknown>('useEpisodeChatDataState');
  if (!useDataState) return null;
  try {
    const state = useDataState();
    return isRecord(state) && isRecord(state.editingMessage)
      ? {
          id: state.editingMessage._id,
          role: state.editingMessage.role,
          content: state.editingMessage.content,
        }
      : null;
  } catch {
    return null;
  }
}

/**
 * The input's text, and the text Crack saves when the edit in it is confirmed: the input with its
 * shortcut chip written out, as Crack composes it (Crack 2.2.12, modules 7348 and 8015). Null when
 * Crack's state cannot be read.
 */
function useEditText(): { input: string; saved: string } | null {
  const useActionState = crackExport<() => unknown>('useEpisodeChatActionState');
  if (!useActionState) return null;
  try {
    const state = useActionState();
    if (!isRecord(state) || typeof state.input !== 'string') return null;
    const compose = crackExport<(input: string, chip: unknown) => unknown>(
      'composeContentWithShortcutChip',
    );
    const composed = compose ? compose(state.input, state.chip ?? null) : state.input;
    return { input: state.input, saved: typeof composed === 'string' ? composed : state.input };
  } catch {
    return null;
  }
}

function isShortcutSlot(node: Node, types: ShortcutTypes): boolean {
  if (!isElement(node)) return false;
  if (node.type === types.button) return true;
  if (node.type !== types.reset && (types.tooltip === undefined || node.type !== types.tooltip))
    return false;
  const children = childrenOf(node);
  return children.length === 1 && isShortcutSlot(children[0], types);
}

function insertAfterShortcut(
  node: Node,
  button: Node,
  types: ShortcutTypes,
): { node: Node; inserted: boolean } {
  if (!isElement(node)) return { node, inserted: false };
  const children = childrenOf(node);
  const slot = children.findIndex((child) => isShortcutSlot(child, types));
  if (slot >= 0) {
    const next = [...children.slice(0, slot + 1), button, ...children.slice(slot + 1)];
    return { node: withChildren(node, ...next), inserted: true };
  }
  for (let index = 0; index < children.length; index++) {
    const updated = insertAfterShortcut(children[index], button, types);
    if (updated.inserted) {
      const next = [...children.slice(0, index), updated.node, ...children.slice(index + 1)];
      return { node: withChildren(node, ...next), inserted: true };
    }
  }
  return { node, inserted: false };
}

/** Puts the button after `anchor`: Crack's shortcuts button, or its cancel button while the player edits. */
function withAtButton(
  expandedArea: Node,
  button: Node,
  resetTrigger: unknown,
  anchor: 'ShortcutPanelTriggerActionButton' | 'EditCancelActionButton',
): Node {
  const anchorButton = crackExport(anchor);
  if (anchorButton === undefined) return expandedArea;
  const types: ShortcutTypes = {
    button: anchorButton,
    reset: resetTrigger,
    tooltip: crackExport('ShortcutTooltip'),
  };
  return insertAfterShortcut(expandedArea, button, types).node;
}

/**
 * Wraps the send button of a story chat. Crack empties its input as it sends, so a message waits
 * here for the recall still pending for its draft, and one whose picks cannot go out as shown is
 * held, with the draft and the picks as they are, until the player takes a pick out or picks again.
 */
function installSendHold(app: App): () => void {
  return palace.react.wrapComponent<unknown>('InputActionButton', (Original) => {
    if (!isFunctionComponent<SendButtonProps>(Original)) return Original;
    const SendButton = Original;
    return function HyperthymesiaSendButton(props: SendButtonProps) {
      const chat = useChatOfSettingsScreen();
      const chatId = chat?.kind === 'episode' ? chat.chatId : null;
      const waiting = useRef(false);
      const { onPress } = props;
      if (
        chatId === null ||
        !onPress ||
        props.isAutoPlay ||
        REPLYING.includes(String(props.streamingStatus))
      )
        return <SendButton {...props} />;
      const send = () => {
        const problem = app.held(chatId);
        if (problem) showToast(PROBLEMS[problem] + HELD, 'error');
        else onPress();
      };
      const press = () => {
        const recalling = app.recalling(chatId);
        if (!recalling) return send();
        if (waiting.current) return;
        waiting.current = true;
        void recalling.then(() => {
          waiting.current = false;
          send();
        });
      };
      return <SendButton {...props} onPress={press} />;
    };
  });
}

/** How often a confirmed edit waits again for the composer to hold the text Crack is about to save. */
const CONFIRM_TRIES = 3;

/**
 * Wraps the button that confirms an edit of the player's message. The press waits for the recall
 * pending for the text, as Send does, and then confirms the text the input holds by then with what
 * the composer worked out for exactly that text. Crack saves a changed text with a PATCH, which can
 * fail, and stores nothing for an unchanged one, so the delivery is told which it is and keeps the
 * chips for the message only once the text is stored. Picks that cannot go out as shown hold the
 * edit as the send button holds a message.
 */
function installEditConfirm(app: App): () => void {
  return palace.react.wrapComponent<unknown>('EditConfirmButton', (Original) => {
    if (!isFunctionComponent<{ onPress?: () => void }>(Original)) return Original;
    const ConfirmButton = Original;
    return function HyperthymesiaEditConfirmButton(props: { onPress?: () => void }) {
      const chat = useChatOfSettingsScreen();
      const chatId = chat?.kind === 'episode' ? chat.chatId : null;
      const state = useSyncExternalStore(
        (onChange) => app.composer.onChange(onChange),
        () => (chatId !== null ? app.composer.state(chatId) : null),
      );
      const waiting = useRef(false);
      const edited = useEditing();
      const text = useEditText();
      const { onPress } = props;
      // What Crack holds now, for a press that waited: the player may have typed meanwhile.
      const latest = useRef({ onPress, text, stored: edited?.content });
      latest.current = { onPress, text, stored: edited?.content };
      const messageId = state?.editing;
      if (chatId === null || !onPress || !messageId) return <ConfirmButton {...props} />;
      const confirm = async () => {
        for (let tries = 0; ; tries++) {
          await app.recalling(chatId);
          const now = latest.current;
          const edit = app.composer.confirm(chatId);
          if (!now.onPress || !edit || edit.messageId !== messageId) return;
          const saved = now.text ? now.text.saved : edit.preview.draft;
          // The composer follows the input an effect later, so it may still hold an older text.
          if (now.text && edit.preview.draft !== now.text.input) {
            if (tries < CONFIRM_TRIES) continue;
            return now.onPress();
          }
          if (edit.preview.problem)
            return showToast(PROBLEMS[edit.preview.problem] + EDIT_HELD, 'error');
          app.delivery.confirmed(chatId, messageId, {
            text: saved,
            unchanged: saved === now.stored,
            preview: edit.preview,
            excluded: edit.excluded,
          });
          now.onPress();
          if (edit.preview.chips.some((chip) => chip.status === 'in')) showToast(EDIT_NOTE, 'info');
          return;
        }
      };
      const press = () => {
        if (waiting.current) return;
        waiting.current = true;
        confirm().then(
          () => {
            waiting.current = false;
          },
          (error: unknown) => {
            waiting.current = false;
            showToast(errorMessage(error), 'error');
          },
        );
      };
      return <ConfirmButton {...props} onPress={press} />;
    };
  });
}

/** The props of a suggested reply the hold reads (MessageRecommendationItemView, Crack 2.2.12, module 8035). */
interface SuggestionProps {
  recommendation?: unknown;
  onPressText?: () => void;
}

/**
 * Wraps a suggested reply of a story chat. Choosing one sends its text without passing the draft
 * (Crack 2.2.12, module 8015), so the choice waits here for the recall of that text, as Send waits
 * for a draft's, before Crack sends it.
 */
function installSuggestionHold(app: App): () => void {
  return palace.react.wrapComponent<unknown>('MessageRecommendationItemView', (Original) => {
    if (!isFunctionComponent<SuggestionProps>(Original)) return Original;
    const Suggestion = Original;
    return function HyperthymesiaSuggestion(props: SuggestionProps) {
      const chat = useChatOfSettingsScreen();
      const chatId = chat?.kind === 'episode' ? chat.chatId : null;
      const waiting = useRef(false);
      const { recommendation: text, onPressText } = props;
      if (chatId === null || !onPressText || typeof text !== 'string')
        return <Suggestion {...props} />;
      const press = () => {
        if (waiting.current) return;
        const choosing = app.choosing(chatId, text);
        if (!choosing) return onPressText();
        waiting.current = true;
        void choosing.then(() => {
          waiting.current = false;
          onPressText();
        });
      };
      return <Suggestion {...props} onPressText={press} />;
    };
  });
}

/** Wraps Crack's ChatInput, its send button, its edit's confirm button, and its suggested replies. Returns the undo. */
export function installComposerUi(app: App): () => void {
  const undo = [
    installSendHold(app),
    installEditConfirm(app),
    installSuggestionHold(app),
    wrapChatInput(app),
  ];
  return () => undo.forEach((each) => each());
}

function wrapChatInput(app: App): () => void {
  return palace.react.wrapComponent<unknown>('ChatInput', (Original) => {
    if (!isFunctionComponent<ChatInputProps>(Original)) return Original;
    const ChatInput = Original;
    const resetTrigger: unknown = Reflect.get(ChatInput, 'ResetTrigger');
    // Crack lets a dragged-up input grow to 20 dp under the safe area's top (Crack 2.2.12, module
    // 7186), so a larger top keeps the chips above it on screen.
    const insetsContext = crackExport<ProvidingContext<Insets | null>>('SafeAreaInsetsContext');
    function HyperthymesiaChatInput(props: ChatInputProps) {
      const insets = insetsContext ? useContext(insetsContext) : null;
      const [barHeight, setBarHeight] = useState(0);
      // Only story chats: a character chat's messages are on another API, which this plugin does not read.
      const chat = useChatOfSettingsScreen();
      const chatId = chat?.kind === 'episode' ? chat.chatId : null;
      const ours = useSyncExternalStore(
        (onChange) => app.choices.onChange(onChange),
        () => chatId !== null && app.choices.owner(chatId) === 'hyperthymesia',
      );
      const state = useSyncExternalStore(
        (onChange) => app.composer.onChange(onChange),
        () => (ours && chatId !== null ? app.composer.state(chatId) : null),
      );
      const learning = useLearning(app, ours ? chatId : null);
      const indexing = useIndexing(app, ours ? chatId : null);
      const busy = [
        learning ? '기억 배우는 중' : '',
        indexing ? indexingLabel(indexing) : '',
      ].filter(Boolean);
      const draft = typeof props.inputValue === 'string' ? props.inputValue : '';
      const selection = selectionOf(props.inputSelection, draft);
      const cursor = selection.end;
      const focusInput = useFocusInput(props.inputRef);
      const edited = useEditing();
      const prepared = useSyncExternalStore(
        (onChange) => app.sessions.onChange(() => onChange()),
        () => ours && chatId !== null && app.sessions.view(chatId) !== undefined,
      );
      const newest = useSyncExternalStore(
        (onChange) => app.sessions.onChange(() => onChange()),
        () => (ours && chatId !== null ? newestOwn(app, chatId) : null),
      );
      // Only the newest message's picks reach a reply, through a reroll, so only its edit offers them.
      const repicking =
        ours &&
        chatId !== null &&
        edited?.role === 'user' &&
        typeof edited.id === 'string' &&
        edited.id === newest &&
        prepared &&
        app.delivery.repicks(chatId)
          ? edited.id
          : null;
      // Until the composer has started from what the message's record holds, the edit is Crack's alone.
      const editing = edited !== null && (repicking === null || state?.editing !== repicking);
      const pendingRef = useRef<{ draft: string; cursor: number; cancel(): void } | null>(null);

      useEffect(
        () => () => {
          pendingRef.current?.cancel();
          pendingRef.current = null;
        },
        [],
      );

      useEffect(() => {
        if (!ours || chatId === null) return;
        app.sessions.open(chatId);
        if (repicking === null) {
          app.composer.editing(chatId, null);
          return;
        }
        let stopped = false;
        app.deliveries.record(chatId, repicking).then(
          (record) => {
            if (stopped) return;
            const picked = (record?.reminders || []).flatMap(({ nodeId, title, origin }) =>
              origin === 'manual' && nodeId ? [{ nodeId, title }] : [],
            );
            app.composer.editing(chatId, {
              messageId: repicking,
              picked,
              excluded: record?.excluded || [],
            });
          },
          (error: unknown) => showToast(errorMessage(error), 'error'),
        );
        return () => {
          stopped = true;
        };
      }, [ours, chatId, repicking]);

      useEffect(() => {
        if (!ours || chatId === null || editing) return;
        app.sessions.open(chatId);
        app.composer.edit(chatId, draft, cursor);
      }, [ours, chatId, draft, cursor, editing]);

      const search = editing ? null : state?.search;
      const unmatched = search && !search.results.length ? search.query : null;
      useEffect(() => {
        if (unmatched === null) return;
        showToast(
          unmatched ? `@${unmatched}에 맞는 기억이 없습니다.` : '이 채팅에 켜 둔 규칙이 없습니다.',
          'info',
        );
      }, [unmatched === null]);

      const clearPending = () => {
        pendingRef.current?.cancel();
        pendingRef.current = null;
      };

      const applyDraft = (nextDraft: string, nextCursor: number, focus: boolean) => {
        clearPending();
        if (props.onSelectionChange) {
          const id = setTimeout(() => {
            pendingRef.current = null;
          }, SELECTION_HOLD_MS);
          pendingRef.current = {
            draft: nextDraft,
            cursor: nextCursor,
            cancel: () => clearTimeout(id),
          };
        }
        props.onChangeText?.(nextDraft);
        props.onSelectionChange?.({
          nativeEvent: { selection: { start: nextCursor, end: nextCursor } },
        });
        if (focus) focusInput();
      };

      const pick = (entry: Entry) => {
        if (chatId === null) return;
        const found = mentionAt(draft, cursor);
        const next = app.composer.pick(chatId, entry);
        applyDraft(next, found ? found.start : next.length, false);
      };

      const pressAt = () => {
        const next = toggleMention(draft, selection.start, selection.end);
        applyDraft(next.draft, next.cursor, mentionAt(next.draft, next.cursor) !== null);
      };

      const ds = findDesignSystem();
      if (!ours || chatId === null || !ds || editing) return <ChatInput {...props} />;

      const onChangeText = props.onChangeText
        ? (text: string) => {
            if (pendingRef.current && text !== pendingRef.current.draft) clearPending();
            props.onChangeText?.(text);
          }
        : undefined;

      const onSelectionChange = props.onSelectionChange
        ? (event: SelectionEvent) => {
            const pending = pendingRef.current;
            if (pending) {
              if (event.nativeEvent?.selection?.end === pending.cursor) clearPending();
              else return;
            }
            props.onSelectionChange?.(event);
          }
        : undefined;

      const expandedArea =
        !props.isProhibited && props.ExpandedArea !== undefined
          ? withAtButton(
              props.ExpandedArea,
              <AtButton
                key="hyperthymesia-at"
                active={Boolean(state?.search)}
                disabled={Boolean(props.disabled)}
                onPress={pressAt}
              />,
              resetTrigger,
              repicking === null ? 'ShortcutPanelTriggerActionButton' : 'EditCancelActionButton',
            )
          : props.ExpandedArea;

      const input = (
        <ChatInput
          {...props}
          ExpandedArea={expandedArea}
          onChangeText={onChangeText}
          onSelectionChange={onSelectionChange}
        />
      );
      return (
        <Fragment>
          <ds.View onLayout={(event) => setBarHeight(event.nativeEvent.layout.height)}>
            {state ? (
              <ComposerBar app={app} chatId={chatId} state={state} busy={busy} onPick={pick} />
            ) : null}
          </ds.View>
          {insetsContext && insets ? (
            <insetsContext.Provider value={{ ...insets, top: insets.top + barHeight }}>
              {input}
            </insetsContext.Provider>
          ) : (
            input
          )}
        </Fragment>
      );
    }
    // Crack reads the parts from the export, so the replacement carries them too.
    return Object.assign(HyperthymesiaChatInput, ChatInput);
  });
}

function AtButton(props: { active: boolean; disabled: boolean; onPress: () => void }) {
  const { Pressable, Typo } = crack();
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel="기억 검색"
      border
      borderColor="border"
      bg={props.active && !props.disabled ? 'secondary' : undefined}
      rounded={9999}
      width={28}
      height={28}
      items="center"
      justify="center"
      hitSlop={6}
      pressedEffect
      disabled={props.disabled}
      onPress={props.onPress}
    >
      <Typo size="sm" weight="semibold" leading="none" fontColor="lineGray1">
        @
      </Typo>
    </Pressable>
  );
}

function ComposerBar(props: {
  app: App;
  chatId: string;
  state: ComposerState;
  busy: readonly string[];
  onPick: (entry: Entry) => void;
}) {
  const { app, chatId, state, busy } = props;
  const { View } = crack();
  const { preview } = state;
  const search = state.search?.results.length ? state.search : null;
  const chips = preview?.chips.length ? preview.chips : [];
  if (!search && !chips.length && !busy.length) return null;
  return (
    <View ph={12} pt={8} pb={4} gap={6}>
      {search ? <SearchResults results={search.results} onPick={props.onPick} /> : null}
      {chips.length || busy.length ? (
        <Chips
          app={app}
          chatId={chatId}
          chips={chips}
          busy={busy}
          onRemove={(nodeId) => app.composer.remove(chatId, nodeId)}
        />
      ) : null}
    </View>
  );
}

function SearchResults(props: { results: readonly Entry[]; onPick(entry: Entry): void }) {
  const { Pressable, Typo, View } = crack();
  const { ScrollView } = native();
  return (
    <View border rounded={12} bg="card" pt={8} style={{ overflow: 'hidden' }}>
      <ScrollView keyboardShouldPersistTaps="handled" style={{ maxHeight: RESULTS_HEIGHT }}>
        {props.results.map((entry) => (
          <Pressable
            key={entry.revision}
            accessibilityRole="button"
            accessibilityLabel={`@ ${entry.title}`}
            pressedEffect
            ph={12}
            pv={8}
            gap={2}
            onPress={() => props.onPick(entry)}
          >
            <Typo size="sm" weight="medium" leading="none" numberOfLines={1}>
              {entry.title}
            </Typo>
            <Typo size="xs" fontColor="mutedForeground" numberOfLines={2}>
              {`${entry.source ? `${entry.source} · ` : ''}${statement(entry)}`}
            </Typo>
          </Pressable>
        ))}
      </ScrollView>
    </View>
  );
}

/**
 * What a chip or a sent message's pill opens to: the entry's details as the memory page shows them,
 * with the exact sentence it adds, then why it came. An entry the room no longer holds at that
 * revision has only the sentence, if it is known, and the why.
 */
async function inspectReminder(
  app: App,
  chatId: string,
  reminder: Reminder,
  options: { label: string; writing: string; note?: string; secondaryLabel?: string },
): Promise<'primary' | 'secondary' | 'dismissed'> {
  const { Typo, View, showDialog } = crack();
  const { ScrollView } = native();
  const view = app.sessions.view(chatId);
  const entry = view?.entries.find((each) =>
    reminder.revision !== undefined
      ? each.revision === reminder.revision
      : each.nodeId === reminder.nodeId,
  );
  const cited = entry && (await app.cited(chatId, [entry.revision])).get(entry.revision);
  const body = reminder.statement || (entry ? statement(entry) : '');
  const children = body ? (
    <ScrollView style={{ maxHeight: DIALOG_CONTENT_HEIGHT }}>
      <View gap={4}>
        <Typo size="xs" fontColor="mutedForeground">
          {options.label}
        </Typo>
        {view && entry ? (
          <Details body={body} details={detailsOf(entry, view, cited)} />
        ) : (
          <Typo size="sm">{body}</Typo>
        )}
      </View>
    </ScrollView>
  ) : undefined;
  const description = [reasonOf(reminder, options.writing), options.note]
    .filter(Boolean)
    .join('\n');
  return showDialog({
    title: reminder.title,
    size: 'medium',
    children,
    description,
    descriptionAlign: 'left',
    primaryLabel: '닫기',
    secondaryLabel: options.secondaryLabel,
  });
}

const inspectChip = (app: App, chatId: string, chip: Chip) =>
  inspectReminder(app, chatId, chip, {
    label: SENTENCE_LABEL,
    writing: '쓰고 있는 글',
    note: STATUS_NOTES[chip.status],
    secondaryLabel: '빼기',
  });

/** Opens a sent message's pill. */
export function inspectSent(app: App, chatId: string, reminder: Reminder): void {
  inspectReminder(app, chatId, reminder, { label: SENT_SENTENCE_LABEL, writing: '보낸 글' }).catch(
    (error: unknown) => showToast(errorMessage(error), 'error'),
  );
}

function Chips(props: {
  app: App;
  chatId: string;
  chips: readonly Chip[];
  busy: readonly string[];
  onRemove(nodeId: string): void;
}) {
  const { Pressable, Typo, View } = crack();
  const inspect = (chip: Chip) => {
    inspectChip(props.app, props.chatId, chip).then(
      (answer) => {
        if (answer === 'secondary') props.onRemove(chip.nodeId);
      },
      (error) => showToast(errorMessage(error), 'error'),
    );
  };
  return (
    <View row gap={6} style={{ flexWrap: 'wrap' }}>
      {props.chips.map((chip) => (
        <View
          key={chip.nodeId}
          row
          items="center"
          border
          rounded={12}
          bg="card"
          borderColor={chip.status === 'in' ? 'border' : 'destructive'}
        >
          <Pressable
            accessibilityRole="button"
            accessibilityLabel={`기억 ${chip.title}`}
            pressedEffect
            style={{ paddingLeft: 10, paddingVertical: 4 }}
            onPress={() => inspect(chip)}
          >
            <Typo
              size="xs"
              leading="none"
              fontColor={chip.status === 'in' ? 'primary' : 'mutedForeground'}
              numberOfLines={1}
            >
              {`${chip.origin === 'auto' ? '자동 · ' : '@ '}${chip.title}${CHIP_NOTES[chip.status]}`}
            </Typo>
          </Pressable>
          <Pressable
            accessibilityRole="button"
            accessibilityLabel={`${chip.title} 빼기`}
            pressedEffect
            style={{ paddingHorizontal: 8, paddingVertical: 4 }}
            onPress={() => props.onRemove(chip.nodeId)}
          >
            <Typo size="xs" leading="none" fontColor="mutedForeground">
              ✕
            </Typo>
          </Pressable>
        </View>
      ))}
      {props.busy.map((label, at) => (
        <BusyPill key={at} label={label} first={at === 0} />
      ))}
    </View>
  );
}
