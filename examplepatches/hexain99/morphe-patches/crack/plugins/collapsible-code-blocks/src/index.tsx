// Makes the code blocks of AI replies collapsible, in story and character chats. Pressing a block's
// header, which shows its language, opens or closes it. By default, the latest reply's blocks start
// open and older replies' blocks start closed; a setting under 채팅방 설정 → 전체 설정 ("코드 블록
// 기본 상태") picks between always collapsed, only open the latest, and always open. Code blocks
// elsewhere, such as in the user's own messages, are left as they are.
//
// In Crack:
//   - CodeBlockUI (module 4253), a React.memo component, draws every markdown code block: a VStack
//     holding a header HStack with the language label, then the highlighted code. Character chats
//     reach it through MessageCodeBlock, which reads it from its module on each render. Story chats
//     reach it through Markdown's primitives, crackPrimitives (module 4244), an object that copies it
//     into its `CodeBlock` when its module loads. A story chat's messages draw Markdown through
//     PlotMarkdown (module 8136), and a Plot event's direction message through PlotDirectionMessage
//     (module 8110).
//   - EpisodeChatMessageProvider (module 8111) wraps the parts of a story chat's message group:
//     EpisodeChatMessage, EpisodeChatMessageFooter and EpisodeChatDirectionVideo (module 8109) each
//     render one, so a group can have several. Its `messageGroup` holds the group's messages, which
//     share a role, and `isMostRecentMessage` is true for the newest group, the player's too. A
//     direction message that follows a reply is drawn inside a provider that is given the reply's group
//     and the reply's `isMostRecentMessage`; when it is the newest group, that reply counts as the
//     newest. While the newest group is the player's, the newest reply is looked up in the messages
//     Crack's list draws, `[getChatMessageListV2, { chatId, sortOrder }]` in its react-query cache.
//   - V2AssistantMessageContent (module 7138) draws a reply group of a character chat. `isFirstGroup`
//     is true for the newest group in either sort order, the player's too. useCharacterChatLogic (module
//     6993) gives the chat's groups. A reply being written has the role "streaming" and no ID.
//   - ChatDefaultSettingScreen (module 7814) is 채팅방 설정, a plain function. 전체 설정 is its last
//     group of ChatRoomSettingItemMenu rows (module 7812); a row with type "arrow" shows an optional
//     rightElement beside its chevron and calls onPress when pressed, as its own 미디어 자동 재생
//     row does.
import type { QueryClient } from '@tanstack/react-query';
import { crackHook } from '../../lib/chat-screen.ts';
import { crack, crackIcon, findDesignSystem } from '../../lib/crack.ts';
import { withDirections } from '../../lib/crack-chat.ts';
import type { MessageListData } from '../../lib/crack-chat.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { Note, Section } from '../../lib/kit.tsx';
import { crackExport } from '../../lib/modules.ts';
import {
  childrenOf,
  cloneElement,
  createContext,
  h,
  isElement,
  isFunctionComponent,
  wrapFunction,
  useContext,
  useMemo,
  useState,
  useSyncExternalStore,
  withRowAtEnd,
} from '../../lib/react.ts';
import type { Component, Node } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { ScreenProps } from '../../lib/screen.tsx';
import { createSettingsStore } from '../../lib/settings.ts';
import { isRecord } from '../../lib/util.ts';
import { migrations } from './migrations.ts';

const SETTINGS_TITLE = '코드 블록 기본 상태';

type DefaultMode = 'collapsed' | 'latest' | 'expanded';

interface Choice {
  readonly value: DefaultMode;
  readonly label: string;
  readonly description: string;
}

const CHOICES: ReadonlyArray<Choice> = [
  {
    value: 'collapsed',
    label: '항상 접기',
    description: '마지막 답변을 포함한 모든 AI 답변의 코드 블록을 접은 채로 표시합니다.',
  },
  {
    value: 'latest',
    label: '마지막 답변만 펼치기',
    description:
      '마지막 AI 답변의 코드 블록만 펼치고, 이전 답변은 접어 둡니다. 새 답변이 오면 이전 답변은 자동으로 접힙니다.',
  },
  {
    value: 'expanded',
    label: '항상 펼치기',
    description: '모든 AI 답변의 코드 블록을 펼친 채로 표시합니다.',
  },
];

function isDefaultMode(value: unknown): value is DefaultMode {
  return value === 'collapsed' || value === 'latest' || value === 'expanded';
}

function readSettings(stored: unknown): { defaultMode: DefaultMode } {
  return {
    defaultMode:
      isRecord(stored) && isDefaultMode(stored.defaultMode) ? stored.defaultMode : 'latest',
  };
}

function choiceOf(mode: DefaultMode): Choice {
  return CHOICES.find((choice) => choice.value === mode) ?? CHOICES[1];
}

function defaultOpen(mode: DefaultMode, latest: boolean): boolean {
  if (mode === 'collapsed') {
    return false;
  }
  if (mode === 'expanded') {
    return true;
  }
  return latest;
}

/** Crack's code block: a component, or React.memo's object around one. */
type CodeBlock = Component<object> | { type: Component<object> };

type SettingsRow = Component<{
  title: string;
  type: 'arrow';
  rightElement?: Node;
  onPress(): void;
}>;

const OpenIcon = crackIcon('arrowShortUpStroke');
const ClosedIcon = crackIcon('arrowShortDownStroke');

/** The chevron at the end of a block's header, in the color of its language label. */
function Chevron({ open }: { open: boolean }): Node {
  const ThemedIcon = findDesignSystem()?.ThemedIcon;
  if (!ThemedIcon) {
    return null;
  }
  return <ThemedIcon color="lineGray2" size={16} icon={open ? OpenIcon : ClosedIcon} />;
}

/** Whether a component carries a version of itself that takes presses, as Crack's Row does. */
function hasPressable(component: unknown): component is { Pressable: Component<object> } {
  return (
    (isRecord(component) || typeof component === 'function') &&
    'Pressable' in component &&
    !!component.Pressable
  );
}

interface Message {
  _id?: unknown;
  role?: unknown;
}

interface MessageGroupProps {
  isMostRecentMessage?: boolean;
  messageGroup?: ReadonlyArray<Message>;
}

/** What useEpisodeChatDataState (module 7090) gives, as far as the plugin reads it. */
interface StoryChat {
  chatId: string;
  sortOrder: string;
}

/** What useCharacterChatLogic gives, as far as the plugin reads it. */
interface CharacterChat {
  groupList?: ReadonlyArray<ReadonlyArray<Message>>;
  sortOrder: string;
  hasNextPage: boolean;
  hasPreviousPage: boolean;
}

/**
 * The ID of the newest reply in a story chat's loaded messages, or '' when there is none or newer
 * messages are not loaded, as in a list opened at a search result. As in Crack's list, a direction
 * message counts only when it follows no reply.
 */
function newestStoryReply(data: MessageListData | undefined, sortOrder: string): string {
  const newestFirst = <T,>(list: ReadonlyArray<T>) =>
    sortOrder === 'asc' ? [...list].reverse() : list;
  let direction = '';
  for (const [at, page] of newestFirst(data?.pages ?? []).entries()) {
    const newer = sortOrder === 'asc' ? page.nextCursor : page.__cursorMeta?.previousCursor;
    if (at === 0 && newer) {
      return '';
    }
    for (const message of withDirections(newestFirst(page.messages))) {
      if (message.kind === 'eventDirection') {
        direction ||= message._id;
      } else if (message.role === 'assistant') {
        return message._id;
      } else if (direction) {
        return direction;
      }
    }
  }
  return direction;
}

/** The group of the newest reply in a character chat, or undefined when newer messages are not loaded. */
function newestCharacterReply(chat: CharacterChat): ReadonlyArray<Message> | undefined {
  const { groupList = [], sortOrder, hasNextPage, hasPreviousPage } = chat;
  const ascending = sortOrder === 'asc';
  if (ascending ? hasNextPage : hasPreviousPage) {
    return undefined;
  }
  // The player's messages have the role "user", or "starting-set-user" in the chat's opening.
  return (ascending ? [...groupList].reverse() : groupList).find(
    ([message]) => !String(message.role).endsWith('user'),
  );
}

palace.plugin({
  id: 'collapsible-code-blocks',
  name: 'Collapsible code blocks',

  init({ onCleanup, db, logger }) {
    const settings = createSettingsStore({
      documents: pluginDocuments(db, migrations),
      parse: readSettings,
      report: (message) => logger.error(message),
    });
    const defaultMode = () => settings.get().defaultMode;
    const choose = (next: DefaultMode) => settings.change(() => ({ defaultMode: next }));

    function SettingsScreen({ navigation }: ScreenProps<undefined>) {
      const mode = useSyncExternalStore(settings.subscribe, defaultMode);
      const { RadioGroup, RadioItem } = crack();
      return (
        <ScreenPage title={SETTINGS_TITLE} navigation={navigation}>
          <Section title="기본 상태">
            <Note text="AI 답변 안의 코드 블록을 처음에 펼칠지 접을지 정합니다. 어떤 설정이든 헤더를 눌러 직접 펼치거나 접을 수 있습니다." />
            <RadioGroup
              itemVariant="card"
              gap={10}
              value={mode}
              onChangeItem={(value) => {
                if (isDefaultMode(value)) {
                  choose(value);
                }
              }}
            >
              {CHOICES.map((choice) => (
                <RadioItem key={choice.value} item={choice} />
              ))}
            </RadioGroup>
          </Section>
        </ScreenPage>
      );
    }

    const settingsScreen = defineScreen('collapsible-code-blocks/settings', SettingsScreen);
    onCleanup(settingsScreen.register());

    function ModeRow(props: { Row: SettingsRow }) {
      const mode = useSyncExternalStore(settings.subscribe, defaultMode);
      const { Typo } = crack();
      const rightElement = (
        <Typo size="sm" weight="medium" leading="none" fontColor="lineGray1">
          {choiceOf(mode).label}
        </Typo>
      );
      return h(props.Row, {
        title: SETTINGS_TITLE,
        type: 'arrow',
        rightElement,
        onPress: () => settingsScreen.open(),
      });
    }

    onCleanup(
      wrapFunction('ChatDefaultSettingScreen', (Screen) => {
        return function CollapsibleCodeBlocksSettingScreen(props: object) {
          const screen = Screen(props);
          const Row = crackExport<SettingsRow>('ChatRoomSettingItemMenu');
          if (!Row || !findDesignSystem()) {
            return screen;
          }
          return (
            withRowAtEnd(screen, Row, <ModeRow key="plugin:collapsible-code-blocks" Row={Row} />) ??
            screen
          );
        };
      }),
    );

    // Whether the AI reply being drawn is the latest, or undefined outside an AI reply.
    const latestReply = createContext<boolean | undefined>(undefined);

    let client: QueryClient | undefined;
    const queries = () => (client ??= crackExport<QueryClient>('queryClient'));
    const onLoaded = (listener: () => void) =>
      queries()
        ?.getQueryCache()
        .subscribe(({ type }) => {
          if (type === 'updated') {
            listener();
          }
        }) ?? (() => {});

    let useStoryChat: (() => StoryChat | undefined) | undefined;
    let useCharacterChat: (() => CharacterChat | undefined) | undefined;

    onCleanup(
      palace.react.wrapComponent<Component<MessageGroupProps>>(
        'EpisodeChatMessageProvider',
        (Provider) => (props) => {
          const { isMostRecentMessage, messageGroup } = props;
          const isReply = messageGroup?.[0]?.role === 'assistant';
          useStoryChat ??= crackHook<StoryChat>('useEpisodeChatDataState');
          const chat = useStoryChat();
          // Draws this group again only when it becomes, or is no longer, the newest reply.
          const isNewest = useSyncExternalStore(onLoaded, () => {
            if (!isReply || !chat) {
              return false;
            }
            const { chatId, sortOrder } = chat;
            const data = queries()?.getQueryData<MessageListData>([
              'getChatMessageListV2',
              { chatId, sortOrder },
            ]);
            const newest = newestStoryReply(data, sortOrder);
            return !!newest && messageGroup.some((message) => message._id === newest);
          });
          return (
            <latestReply.Provider value={isReply ? !!isMostRecentMessage || isNewest : undefined}>
              {h(Provider, props)}
            </latestReply.Provider>
          );
        },
      ),
    );

    onCleanup(
      palace.react.wrapComponent<Component<{ isFirstGroup?: boolean; messageId?: string }>>(
        'V2AssistantMessageContent',
        (Content) => (props) => {
          const { isFirstGroup, messageId } = props;
          useCharacterChat ??= crackHook<CharacterChat>('useCharacterChatLogic');
          const chat = useCharacterChat();
          const isNewest =
            !!chat &&
            !!messageId &&
            !!newestCharacterReply(chat)?.some((message) => message._id === messageId);
          // The chat changes with every chunk of a reply, and the reply's content need not be drawn for it.
          const content = useMemo(() => h(Content, props), [props]);
          return (
            <latestReply.Provider value={!!isFirstGroup || isNewest}>
              {content}
            </latestReply.Provider>
          );
        },
      ),
    );

    // Crack's code block -> its collapsible version, and back.
    const wrappers = new Map<CodeBlock, CodeBlock>();
    const originals = new Map<CodeBlock, CodeBlock>();

    function collapsible(CodeBlock: CodeBlock): CodeBlock {
      if (originals.has(CodeBlock)) {
        return CodeBlock;
      }
      const existing = wrappers.get(CodeBlock);
      if (existing) {
        return existing;
      }
      const inner = typeof CodeBlock === 'object' ? CodeBlock.type : CodeBlock;
      // A component Crack does not draw with a plain function stays as it is.
      if (!isFunctionComponent<object>(inner)) {
        return CodeBlock;
      }
      const render = inner;

      function CollapsibleCodeBlock(props: object): Node {
        const latest = useContext<boolean | undefined>(latestReply);
        const mode = useSyncExternalStore(settings.subscribe, defaultMode);
        const wantOpen = latest !== undefined && defaultOpen(mode, latest);
        const [state, setState] = useState({ mode, wantOpen, open: wantOpen });
        let open = state.open;
        if (state.mode !== mode || state.wantOpen !== wantOpen) {
          open = wantOpen;
          setState({ mode, wantOpen, open });
        }
        const block = render(props);
        if (latest === undefined || !isElement(block)) {
          return block;
        }
        const [header, ...code] = childrenOf(block);
        if (!isElement(header) || !hasPressable(header.type)) {
          return block;
        }
        const { Pressable } = header.type;
        const toggle = () => setState({ mode, wantOpen, open: !open });
        const pressableHeader = h(
          Pressable,
          Object.assign({}, header.props, {
            justifyContent: 'space-between',
            onPress: toggle,
            accessibilityRole: 'button',
            accessibilityState: { expanded: open },
          }),
          ...childrenOf(header),
          <Chevron open={open} />,
        );
        return cloneElement(block, null, pressableHeader, ...(open ? code : []));
      }

      wrappers.set(CodeBlock, CollapsibleCodeBlock);
      originals.set(CollapsibleCodeBlock, CodeBlock);
      return CollapsibleCodeBlock;
    }

    onCleanup(palace.react.wrapComponent('CodeBlockUI', collapsible));

    // crackPrimitives keeps the code block it read when its module loaded, which may be Crack's.
    onCleanup(
      palace.modules.getModules(
        palace.modules.withProps<{ crackPrimitives?: { CodeBlock?: CodeBlock } }>(
          'crackPrimitives',
        ),
        ({ crackPrimitives: primitives }, id) => {
          if (!primitives?.CodeBlock) {
            return;
          }
          primitives.CodeBlock = collapsible(primitives.CodeBlock);
          logger.log(`Collapsing code blocks of Markdown's primitives in module ${id}`);
          onCleanup(() => {
            const original = primitives.CodeBlock && originals.get(primitives.CodeBlock);
            if (original) {
              primitives.CodeBlock = original;
            }
          });
        },
      ),
    );
  },
});
