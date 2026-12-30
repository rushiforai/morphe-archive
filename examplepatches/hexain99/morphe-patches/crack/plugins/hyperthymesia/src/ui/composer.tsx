// What the plugin shows in the composer of an opted-in story chat: the `@` trigger button next to
// Crack's shortcuts `(/)` button, and the results of an `@` search. The chips of what the player
// picked and of what the draft recalls are the chat plugin's to draw, from what this plugin offers
// it (deliver/delivery.ts), and so is holding Send. While the player edits their newest message,
// the `@` button sits next to Crack's cancel button and the chips are what the message would be
// sent with now, which it keeps once the edit is confirmed and its reply's next reroll is given.
// ChatInput gets the draft, cursor, and toolbar (`ExpandedArea`) as props (modules
// 7180 and 8242), so the wrapper reads them there and writes drafts back through Crack's
// callbacks. Other chats, and a Crack whose design system cannot be found, get the input as Crack
// draws it.
import type { App } from '../app.ts';
import { mentionAt, toggleMention } from '../compose/mention.ts';
import { PROBLEMS } from '../compose/preview.ts';
import { statement } from '../compose/recall.ts';
import { reasonOf } from '../store/delivery.ts';
import type { Reminder } from '../store/delivery.ts';
import type { Entry } from '../store/view.ts';
import { detailsOf } from './screens.tsx';
import {
  AboveChatInput,
  crackHook,
  useChatOfSettingsScreen,
  useEditedMessage,
  withInputButton,
} from '../../../lib/chat-screen.ts';
import { DetailsDialogContent, InputButton } from '../../../lib/kit.tsx';
import type { Detail } from '../../../lib/kit.tsx';
import { lastOfPlayer } from '../../../lib/crack-chat.ts';
import { crack, findDesignSystem, showToast } from '../../../lib/crack.ts';
import { crackExport } from '../../../lib/modules.ts';
import {
  ErrorBoundary,
  h,
  wrapFunction,
  native,
  useEffect,
  useRef,
  useStored,
} from '../../../lib/react.ts';
import type { RefObject } from 'react';
import type { Node } from '../../../lib/react.ts';
import { errorMessage } from '../../../lib/util.ts';

interface SelectionEvent {
  nativeEvent?: { selection?: { start?: number; end?: number } };
}

/** The props of ChatInput the wrapper reads. Crack passes more, which the wrapper passes on. */
interface ChatInputProps {
  inputValue?: string;
  /** Absent until the player moves the cursor. `end` is absent for a cursor. */
  inputSelection?: { start: number; end?: number };
  inputRef?: RefObject<{ focus(): void } | null>;
  disabled?: boolean;
  isProhibited?: boolean;
  ExpandedArea?: Node;
  onChangeText?: (text: string) => void;
  onSelectionChange?: (event: SelectionEvent) => void;
}

interface InputSessionActions {
  requestInputFocus?: () => void;
}

const SELECTION_HOLD_MS = 300;
const EDIT_HELD = ' — 수정을 마치지 않았습니다.';
const EDIT_NOTE = '기억은 이 메시지의 답변을 생성하거나 다시 생성할 때 붙습니다.';
/** The most the `@` search results grow before they scroll, in dp: about four entries. */
const RESULTS_HEIGHT = 220;

function selectionOf(
  selection: ChatInputProps['inputSelection'],
  draft: string,
): { start: number; end: number } {
  const { start, end = start } = selection ?? { start: draft.length };
  return { start, end };
}

function useFocusInput(inputRef: ChatInputProps['inputRef']): () => void {
  const useSessionActions = crackHook<InputSessionActions>('useChatInputSessionActions');
  const actions = useSessionActions();
  return () => {
    if (actions?.requestInputFocus) {
      actions.requestInputFocus();
      return;
    }
    inputRef?.current?.focus();
  };
}

/**
 * The player's newest message among the chat's messages last read, which is the one a reroll
 * answers (deliver/delivery.ts), or null while they are not in memory. Crack's list draws it in a
 * row of its own, above the row of its replies (module 7105).
 */
function newestOwn(app: App, chatId: string): string | null {
  const recent = app.sessions.context(chatId).recent || [];
  const at = lastOfPlayer(recent);
  return at < 0 ? null : (recent[at].id ?? null);
}

/**
 * The input's text, and the text Crack saves when the edit in it is confirmed: the input with its
 * shortcut chip written out, as Crack composes it (modules 7347 and 8039). Null when
 * Crack's hook for it has not loaded.
 */
function useEditText(): { input: string; saved: string } | null {
  const useActionState = crackHook<{ input: string; chip?: unknown }>('useEpisodeChatActionState');
  const state = useActionState();
  if (!state) {
    return null;
  }
  const compose = crackExport<(input: string, chip: unknown) => string>(
    'composeContentWithShortcutChip',
  );
  const { input, chip = null } = state;
  return { input, saved: compose ? compose(input, chip) : input };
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
  return wrapFunction<{ onPress?: () => void }>('EditConfirmButton', (ConfirmButton) => {
    function HyperthymesiaEditConfirmButton(props: { onPress?: () => void }) {
      const chat = useChatOfSettingsScreen();
      const chatId = chat?.kind === 'episode' ? chat.chatId : null;
      const state = useStored(app.composer, () =>
        chatId !== null ? app.composer.state(chatId) : null,
      );
      const waiting = useRef(false);
      const edited = useEditedMessage();
      const text = useEditText();
      const { onPress } = props;
      // What Crack holds now, for a press that waited: the player may have typed meanwhile.
      const latest = useRef({ onPress, text, stored: edited?.content });
      latest.current = { onPress, text, stored: edited?.content };
      const messageId = state?.editing;
      if (chatId === null || !onPress || !messageId) {
        return <ConfirmButton {...props} />;
      }
      const confirm = async () => {
        for (let tries = 0; ; tries++) {
          await app.recalling(chatId);
          const now = latest.current;
          const edit = app.composer.confirm(chatId);
          if (!now.onPress || !edit || edit.messageId !== messageId) {
            return;
          }
          const saved = now.text ? now.text.saved : edit.preview.draft;
          // The composer follows the input an effect later, so it may still hold an older text.
          if (now.text && edit.preview.draft !== now.text.input) {
            if (tries < CONFIRM_TRIES) {
              continue;
            }
            return now.onPress();
          }
          if (edit.preview.problem) {
            return showToast(PROBLEMS[edit.preview.problem] + EDIT_HELD, 'error');
          }
          app.delivery.confirmed(chatId, messageId, {
            text: saved,
            unchanged: saved === now.stored,
            preview: edit.preview,
            excluded: edit.excluded,
          });
          now.onPress();
          if (edit.preview.chips.some((chip) => chip.status === 'in')) {
            showToast(EDIT_NOTE, 'info');
          }
          return;
        }
      };
      const press = () => {
        if (waiting.current) {
          return;
        }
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
    }
    // When Crack's edit state cannot be read, the button confirms as Crack's own does.
    return function GuardedEditConfirmButton(props: { onPress?: () => void }) {
      return (
        <ErrorBoundary fallback={<ConfirmButton {...props} />}>
          <HyperthymesiaEditConfirmButton {...props} />
        </ErrorBoundary>
      );
    };
  });
}

/** The props of a suggested reply the hold reads (MessageRecommendationItemView, module 8087). */
interface SuggestionProps {
  recommendation?: string;
  onPressText?: () => void;
}

/**
 * Wraps a suggested reply of a story chat. Choosing one sends its text without passing the draft
 * (module 8039), so the choice waits here for the recall of that text, as Send waits
 * for a draft's, before Crack sends it.
 */
function installSuggestionHold(app: App): () => void {
  return wrapFunction<SuggestionProps>('MessageRecommendationItemView', (Suggestion) => {
    return function HyperthymesiaSuggestion(props: SuggestionProps) {
      const chat = useChatOfSettingsScreen();
      const chatId = chat?.kind === 'episode' ? chat.chatId : null;
      const waiting = useRef(false);
      const { recommendation: text, onPressText } = props;
      if (chatId === null || !onPressText || text === undefined) {
        return <Suggestion {...props} />;
      }
      const press = () => {
        if (waiting.current) {
          return;
        }
        const choosing = app.choosing(chatId, text);
        if (!choosing) {
          return onPressText();
        }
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

/** Wraps Crack's ChatInput, its edit's confirm button, and its suggested replies. Returns the undo. */
export function installComposerUi(app: App): () => void {
  const undo = [installEditConfirm(app), installSuggestionHold(app), wrapChatInput(app)];
  return () => undo.forEach((each) => each());
}

function wrapChatInput(app: App): () => void {
  return wrapFunction<ChatInputProps>('ChatInput', (ChatInput) => {
    const resetTrigger = 'ResetTrigger' in ChatInput ? ChatInput.ResetTrigger : undefined;
    function HyperthymesiaChatInput({ chatId, ...props }: ChatInputProps & { chatId: string }) {
      const ours = useStored(app.choices, () => app.choices.uses(chatId) === true);
      const state = useStored(app.composer, () => (ours ? app.composer.state(chatId) : null));
      const draft = props.inputValue ?? '';
      const selection = selectionOf(props.inputSelection, draft);
      const cursor = selection.end;
      const focusInput = useFocusInput(props.inputRef);
      const useIsFocused = crackHook<boolean>('useIsFocused');
      // A Crack without the hook counts as showing the chat.
      const onTop = useIsFocused() !== false;
      const edited = useEditedMessage();
      const newest = useStored(app.sessions, () =>
        ours && app.sessions.view(chatId) ? newestOwn(app, chatId) : null,
      );
      // Only the newest message's picks reach a reply, through a reroll, so only its edit offers them.
      const repicking =
        ours && edited?.role === 'user' && edited._id === newest && app.delivery.reminds(chatId)
          ? edited._id
          : null;
      // Until the composer has started from what the message's record holds, the edit is Crack's alone.
      const editing = edited !== null && (repicking === null || state?.editing !== repicking);
      const pendingRef = useRef<{ draft: string; cursor: number; cancel(): void } | null>(null);

      // A chat stays mounted while another screen covers it, so going back to it opens it again.
      useEffect(() => {
        if (!ours || !onTop) {
          return;
        }
        app.enter(chatId);
        // Coming back to the app shows the chat again without another render of it.
        const subscription = native().AppState.addEventListener('change', (next) => {
          if (next === 'active') {
            app.enter(chatId);
          }
        });
        return () => subscription.remove();
      }, [ours, chatId, onTop]);

      useEffect(() => {
        if (!ours) {
          return;
        }
        if (repicking === null) {
          app.composer.editing(chatId, null);
          return;
        }
        let stopped = false;
        app.deliveries.record(chatId, repicking).then(
          (record) => {
            if (stopped) {
              return;
            }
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
        if (!ours || editing) {
          return;
        }
        app.sessions.open(chatId);
        app.composer.edit(chatId, draft, cursor);
      }, [ours, chatId, draft, cursor, editing]);

      const search = editing ? null : state?.search;
      const unmatched = search && !search.results.length ? search.query : null;
      useEffect(() => {
        if (unmatched === null) {
          return;
        }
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
        if (focus) {
          focusInput();
        }
      };

      const pick = (entry: Entry) => {
        const found = mentionAt(draft, cursor);
        const next = app.composer.pick(chatId, entry);
        applyDraft(next, found ? found.start : next.length, false);
      };

      const pressAt = () => {
        const next = toggleMention(draft, selection.start, selection.end);
        applyDraft(next.draft, next.cursor, mentionAt(next.draft, next.cursor) !== null);
      };

      const ds = findDesignSystem();
      if (!ours || !ds || editing) {
        return <ChatInput {...props} />;
      }
      const { View } = ds;

      const onChangeText = props.onChangeText
        ? (text: string) => {
            if (pendingRef.current && text !== pendingRef.current.draft) {
              clearPending();
            }
            props.onChangeText?.(text);
          }
        : undefined;

      const onSelectionChange = props.onSelectionChange
        ? (event: SelectionEvent) => {
            const pending = pendingRef.current;
            if (pending) {
              if (event.nativeEvent?.selection?.end === pending.cursor) {
                clearPending();
              } else {
                return;
              }
            }
            props.onSelectionChange?.(event);
          }
        : undefined;

      const expandedArea =
        !props.isProhibited && props.ExpandedArea !== undefined
          ? withInputButton(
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
        <AboveChatInput
          bar={
            state?.search?.results.length ? (
              <View ph={12} pt={8} pb={4}>
                <SearchResults results={state.search.results} onPick={pick} />
              </View>
            ) : null
          }
        >
          {input}
        </AboveChatInput>
      );
    }
    // Only story chats: a character chat's messages are on another API, which this plugin does not read.
    // A character chat's input has none of the story chat's state, and one that cannot be read
    // leaves Crack's input as it is.
    function GuardedChatInput(props: ChatInputProps) {
      const original = <ChatInput {...props} />;
      const chat = useChatOfSettingsScreen();
      return chat?.kind === 'episode' ? (
        <ErrorBoundary fallback={original}>
          <HyperthymesiaChatInput {...props} chatId={chat.chatId} />
        </ErrorBoundary>
      ) : (
        original
      );
    }
    // Crack reads the parts from the export, so the replacement carries them too.
    return Object.assign(GuardedChatInput, ChatInput);
  });
}

function AtButton(props: { active: boolean; disabled: boolean; onPress: () => void }) {
  const { Typo } = crack();
  return (
    <InputButton label="기억 검색" {...props}>
      <Typo size="sm" weight="semibold" leading="none" fontColor="lineGray1">
        @
      </Typo>
    </InputButton>
  );
}

function SearchResults(props: { results: ReadonlyArray<Entry>; onPick(entry: Entry): void }) {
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

/** What a chip's dialog shows of its entry, as the memory page shows it. Nothing for an entry the room no longer holds at that revision. */
export async function chipDetails(
  app: App,
  chatId: string,
  chip: { revision: number },
): Promise<Array<Detail>> {
  const view = app.sessions.view(chatId);
  const entry = view?.entries.find((each) => each.revision === chip.revision);
  if (!view || !entry) {
    return [];
  }
  return detailsOf(entry, view, (await app.cited(chatId, [entry.revision])).get(entry.revision));
}

/**
 * What a sent message's pill opens to: the entry's details as the memory page shows them,
 * with the exact sentence it adds, then why it came. An entry the room no longer holds at that
 * revision has only the sentence, if it is known, and the why.
 */
async function openSent(app: App, chatId: string, reminder: Reminder): Promise<void> {
  const entry = app.sessions
    .view(chatId)
    ?.entries.find((each) =>
      reminder.revision !== undefined
        ? each.revision === reminder.revision
        : each.nodeId === reminder.nodeId,
    );
  const details = entry && (await chipDetails(app, chatId, entry));
  const body = reminder.statement || (entry ? statement(entry) : '');
  await crack().showDialog({
    title: reminder.title,
    size: 'medium',
    children: body ? (
      <DetailsDialogContent label="메시지에 붙인 문장" body={body} details={details} />
    ) : undefined,
    description: reasonOf(reminder, '보낸 글'),
    descriptionAlign: 'left',
    primaryLabel: '닫기',
  });
}

/** Opens a sent message's pill. */
export function inspectSent(app: App, chatId: string, reminder: Reminder): void {
  openSent(app, chatId, reminder).catch((error: unknown) =>
    showToast(errorMessage(error), 'error'),
  );
}
