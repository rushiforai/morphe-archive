// What the chat plugin shows above a chat's input, and what it does to the send button: one chip
// for each thing the chat's switched-on contributors would add to the draft, whichever plugin it
// comes from, and a pulsing note for each piece of work a plugin does for the chat in the
// background. A chip opens to the exact text it adds, what its plugin says of it, where the text
// goes in the message, how long it is, when it is taken out again, and why it is there. ✕ and 빼기
// take it out of the draft. A chip in red goes out with no message as things are: there is no room
// for it, or its plugin says why. With nothing to show, the row takes no space, and
// with many chips it scrolls.
//
// Crack empties its input as it sends, so the send button is held here: a press waits for what the
// contributors still work out for the draft, and a draft whose picks cannot go out as shown stays
// in the input, with a toast that says why, until the player takes a pick out or picks again.
//
// While the player edits a stored message of theirs, the chips are what the next reroll of its
// reply would be given, and the button that confirms the edit is its plugins' to hold.
import type { Chip, Draft, Room } from './api.ts';
import type { Coordinator, Plan, PlannedChip, Problem } from './coordinator.ts';
import {
  AboveChatInput,
  useChatOfSettingsScreen,
  useEditedMessage,
} from '../../lib/chat-screen.ts';
import { crack, findDesignSystem, showToast } from '../../lib/crack.ts';
import { BusyPill, DetailsDialogContent } from '../../lib/kit.tsx';
import type { Detail } from '../../lib/kit.tsx';
import {
  ErrorBoundary,
  h,
  native,
  wrapFunction,
  useEffect,
  useRef,
  useState,
} from '../../lib/react.ts';
import { errorMessage } from '../../lib/util.ts';

export interface ComposerUiDeps {
  coordinator: Pick<Coordinator, 'plan' | 'contributors' | 'settling' | 'busy' | 'onChange'>;
  warn: (message: string) => void;
}

/** The props of ChatInput the wrapper reads. Crack passes more, which the wrapper passes on. */
interface ChatInputProps {
  inputValue?: string;
}

/** The props of Crack's send button the hold reads (InputActionButton, module 8247). */
interface SendButtonProps {
  streamingStatus?: unknown;
  isAutoPlay?: boolean;
  onPress?: () => void;
}

/** The statuses in which the button stops a reply instead of sending. */
const REPLYING = new Set(['streaming', 'loading']);
const HELD = ' — 메시지를 보내지 않았습니다.';
const SENTENCE_LABEL = '메시지에 붙는 문장';
const OVER = { label: '한도 초과', note: '한도를 넘어 이번 메시지에는 붙지 않습니다.' };
/** The most the chips grow before they scroll, in dp: about four rows. */
const CHIPS_HEIGHT = 120;
const POSITIONS = { before: '메시지 앞', after: '메시지 뒤', reply: '직전 답변 뒤' };

const keyOf = (room: Room) => `${room.kind}:${room.chatId}`;

function cleanupLabel(cleanup: NonNullable<ReturnType<Plan['cleanup']['get']>>): string {
  if (cleanup === 'firstChunk') {
    return '답변이 시작되면';
  }
  if (cleanup === 'keep') {
    return '지우지 않음';
  }
  return `${cleanup.afterTurns}턴 뒤`;
}

/** Why the plan's message cannot go out, for the player to read, or null when it can. */
function holdOf(plan: Plan, nameOf: (pluginId: string) => string): string | null {
  if (!plan.problems.length) {
    return null;
  }
  const [problem] = plan.problems;
  switch (problem.kind) {
    case 'picks':
      return problem.problem;
    case 'over':
      return `고른 내용이 메시지 한도를 ${problem.over}자 넘습니다.`;
    case 'failed':
    case 'changed':
      return `${nameOf(problem.pluginId)}에서 붙일 내용을 확인하지 못했습니다.`;
  }
}

/** Why the chip goes out with no message as planned, or undefined when it is in. */
function outOf(planned: PlannedChip, problems: ReadonlyArray<Problem>): Chip['unsent'] {
  if (planned.chip.unsent) {
    return planned.chip.unsent;
  }
  if (planned.included) {
    return undefined;
  }
  // Picks their plugin holds the message for are fine themselves, apart from those it marked.
  const held = problems.some(
    (problem) => problem.pluginId === planned.pluginId && problem.kind !== 'over',
  );
  return held ? undefined : OVER;
}

export function installComposerUi(deps: ComposerUiDeps): () => void {
  const { coordinator, warn } = deps;
  /** What the input of each chat on screen holds. */
  const drafts = new Map<string, Draft | null>();
  const contributorOf = (room: Room, pluginId: string) =>
    coordinator.contributors(room).find((each) => each.pluginId === pluginId)?.contributor;
  const nameOf = (room: Room) => (pluginId: string) =>
    contributorOf(room, pluginId)?.name || pluginId;

  function remove(room: Room, planned: PlannedChip): void {
    try {
      contributorOf(room, planned.pluginId)?.remove?.(room, planned.chip.id);
    } catch (error) {
      warn(`${planned.pluginId} could not take a chip out: ${errorMessage(error)}`);
    }
  }

  async function inspect(room: Room, plan: Plan, planned: PlannedChip): Promise<void> {
    const { showDialog } = crack();
    const { chip, pluginId } = planned;
    const contributor = contributorOf(room, pluginId);
    const details: Array<Detail> = [];
    try {
      details.push(...((await chip.details?.()) ?? []));
    } catch (error) {
      warn(`${pluginId} could not say more of a chip: ${errorMessage(error)}`);
    }
    try {
      const position = contributor?.position(room);
      if (position) {
        details.push({ label: '위치', value: POSITIONS[position] });
      }
    } catch (error) {
      warn(`${pluginId} could not say where its block goes: ${errorMessage(error)}`);
    }
    if (chip.text) {
      details.push({ label: '크기', value: `${chip.text.length}자` });
    }
    const cleanup = plan.cleanup.get(pluginId);
    if (cleanup) {
      details.push({ label: '지우는 때', value: cleanupLabel(cleanup) });
    }
    const answer = await showDialog({
      title: chip.title,
      size: 'medium',
      children: chip.text ? (
        <DetailsDialogContent label={SENTENCE_LABEL} body={chip.text} details={details} />
      ) : undefined,
      description: [chip.reason, outOf(planned, plan.problems)?.note].filter(Boolean).join('\n'),
      descriptionAlign: 'left',
      primaryLabel: '닫기',
      secondaryLabel: contributor?.remove ? '빼기' : undefined,
    });
    if (answer === 'secondary') {
      remove(room, planned);
    }
  }

  function ChipRow(props: { room: Room; plan: Plan | null; busy: ReadonlyArray<string> }) {
    const { Pressable, ThemedIcon, Typo, View } = crack();
    const { ScrollView } = native();
    const { room, plan, busy } = props;
    const chips = plan?.chips ?? [];
    if (!plan || (!chips.length && !busy.length)) {
      return null;
    }
    return (
      <View ph={12} pt={8} pb={4}>
        <ScrollView keyboardShouldPersistTaps="handled" style={{ maxHeight: CHIPS_HEIGHT }}>
          <View row gap={6} style={{ flexWrap: 'wrap' }}>
            {chips.map((planned) => {
              const { chip } = planned;
              const out = outOf(planned, plan.problems);
              return (
                <View
                  key={`${planned.pluginId}:${chip.id}`}
                  row
                  items="center"
                  border
                  rounded={12}
                  bg="card"
                  borderColor={out ? 'destructive' : 'border'}
                >
                  <Pressable
                    row
                    items="center"
                    gap={4}
                    accessibilityRole="button"
                    accessibilityLabel={`붙일 내용 ${chip.title}`}
                    pressedEffect
                    style={{
                      paddingLeft: 10,
                      paddingRight: contributorOf(room, planned.pluginId)?.remove ? 0 : 10,
                      paddingVertical: 4,
                    }}
                    onPress={() =>
                      void inspect(room, plan, planned).catch((error: unknown) =>
                        showToast(errorMessage(error), 'error'),
                      )
                    }
                  >
                    {chip.Icon ? (
                      <ThemedIcon
                        icon={chip.Icon}
                        size={12}
                        color={out ? 'mutedForeground' : 'primary'}
                      />
                    ) : null}
                    <Typo
                      size="xs"
                      leading="none"
                      fontColor={out ? 'mutedForeground' : 'primary'}
                      numberOfLines={1}
                    >
                      {`${chip.label}${out ? ` · ${out.label}` : ''}`}
                    </Typo>
                  </Pressable>
                  {contributorOf(room, planned.pluginId)?.remove ? (
                    <Pressable
                      accessibilityRole="button"
                      accessibilityLabel={`${chip.title} 빼기`}
                      pressedEffect
                      style={{ paddingHorizontal: 8, paddingVertical: 4 }}
                      onPress={() => remove(room, planned)}
                    >
                      <Typo size="xs" leading="none" fontColor="mutedForeground">
                        ✕
                      </Typo>
                    </Pressable>
                  ) : null}
                </View>
              );
            })}
            {busy.map((label, at) => (
              <BusyPill key={label} label={label} first={at === 0} />
            ))}
          </View>
        </ScrollView>
      </View>
    );
  }

  const unwrapInput = wrapFunction<ChatInputProps>('ChatInput', (ChatInput) => {
    type Edited = ReturnType<typeof useEditedMessage>;
    function ChatPluginChatInput(props: ChatInputProps & { edited: Edited }) {
      const { edited, ...inputProps } = props;
      const chat = useChatOfSettingsScreen();
      const [, setTick] = useState(0);
      useEffect(() => coordinator.onChange(() => setTick((tick) => tick + 1)), []);
      const key = chat && keyOf(chat);
      useEffect(
        () => () => {
          if (key) {
            drafts.delete(key);
          }
        },
        [key],
      );
      if (!chat || !findDesignSystem()) {
        return <ChatInput {...inputProps} />;
      }
      const room: Room = { chatId: chat.chatId, kind: chat.kind };
      const original = inputProps.inputValue ?? '';
      // An edit of a reply is Crack's alone.
      const draft: Draft | null = !edited
        ? { kind: 'draft', room, original }
        : edited.role === 'user'
          ? { kind: 'edit', room, original, messageId: edited._id }
          : null;
      drafts.set(keyOf(room), draft);
      return (
        <AboveChatInput
          bar={
            <ChipRow
              room={room}
              plan={draft && coordinator.plan(draft)}
              busy={coordinator.busy(room)}
            />
          }
        >
          <ChatInput {...inputProps} />
        </AboveChatInput>
      );
    }
    function EditingChatInput(props: ChatInputProps) {
      return <ChatPluginChatInput {...props} edited={useEditedMessage()} />;
    }
    // Only a story chat has an edited message. When Crack's state for it cannot be read, the input
    // goes on as if nothing were being edited.
    function GuardedChatInput(props: ChatInputProps) {
      const unedited = <ChatPluginChatInput {...props} edited={null} />;
      return useChatOfSettingsScreen()?.kind === 'episode' ? (
        <ErrorBoundary fallback={unedited}>
          <EditingChatInput {...props} />
        </ErrorBoundary>
      ) : (
        unedited
      );
    }
    // Crack reads the parts from the export, so the replacement carries them too.
    return Object.assign(GuardedChatInput, ChatInput);
  });

  const unwrapButton = wrapFunction<SendButtonProps>('InputActionButton', (SendButton) => {
    return function ChatPluginSendButton(props: SendButtonProps) {
      const chat = useChatOfSettingsScreen();
      const waiting = useRef(false);
      const { onPress } = props;
      if (!chat || !onPress || props.isAutoPlay || REPLYING.has(String(props.streamingStatus))) {
        return <SendButton {...props} />;
      }
      const room: Room = { chatId: chat.chatId, kind: chat.kind };
      const send = () => {
        const draft = drafts.get(keyOf(room));
        const held = draft?.kind === 'draft' ? holdOf(coordinator.plan(draft), nameOf(room)) : null;
        if (held) {
          showToast(held + HELD, 'error');
        } else {
          onPress();
        }
      };
      const press = () => {
        const settling = coordinator.settling(room);
        if (!settling) {
          return send();
        }
        if (waiting.current) {
          return;
        }
        waiting.current = true;
        void settling.then(() => {
          waiting.current = false;
          send();
        });
      };
      return <SendButton {...props} onPress={press} />;
    };
  });

  return () => {
    unwrapInput();
    unwrapButton();
  };
}
