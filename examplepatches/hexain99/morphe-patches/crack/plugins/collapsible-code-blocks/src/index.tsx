// Makes the code blocks of AI replies collapsible, in story and character chats. Pressing a block's
// header, which shows its language, opens or closes it. By default, the latest reply's blocks start
// open and older replies' blocks start closed; a setting under 채팅방 설정 → 전체 설정 ("코드 블록
// 기본 상태") picks between always collapsed, only open the latest, and always open. Code blocks
// elsewhere, such as in the user's own messages, are left as they are.
//
// In Crack:
//   - CodeBlockUI (module 3908), a React.memo component, draws every markdown code block: a VStack
//     holding a header HStack with the language label, then the highlighted code. Character chats
//     reach it through MessageCodeBlock, which reads it from its module on each render. Story chats
//     reach it through Markdown's primitives, crackPrimitives (module 3899), an object that copies it
//     into its `CodeBlock` when its module loads. A story chat's messages draw Markdown through
//     PlotMarkdown (module 8173), and a Plot event's direction message through PlotDirectionMessage
//     (module 8147).
//   - EpisodeChatMessageProvider (module 8148) wraps the parts of a story chat's message group:
//     EpisodeChatMessage, EpisodeChatMessageFooter and EpisodeChatDirectionVideo (module 8146) each
//     render one, so a group can have several. Its `messageGroup` holds the group's messages, which
//     share a role, and `isMostRecentMessage` is true for the newest reply. A direction message that
//     follows a reply is drawn inside a provider that is given the reply's group and the reply's
//     `isMostRecentMessage`; when it is the newest group, that reply still counts as the newest.
//   - V2AssistantMessageContent (module 7149) draws a reply group of a character chat. `isFirstGroup`
//     is true for the newest group in either sort order.
//   - ChatDefaultSettingScreen (module 7851) is 채팅방 설정, a plain function. 전체 설정 is its last
//     group of ChatRoomSettingItemMenu rows (module 7849); a row with type "arrow" shows an optional
//     rightElement beside its chevron and calls onPress when pressed, as its own 미디어 자동 재생
//     row does.
import type * as Svg from 'react-native-svg';
import { crack, findDesignSystem } from '../../lib/crack.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { Note, Section, SelectRow } from '../../lib/kit.tsx';
import {
  childrenOf,
  cloneElement,
  createContext,
  h,
  isElement,
  isFunctionComponent,
  useContext,
  useState,
  useSyncExternalStore,
  withChildren,
} from '../../lib/react.ts';
import type { Component, Element, Node } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { ScreenProps } from '../../lib/screen.tsx';
import { errorMessage, isRecord } from '../../lib/util.ts';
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

interface IconProps {
  color: string;
  width: number;
  height: number;
}

type ThemedIcon = Component<{ color: 'lineGray2'; size: number; icon: Component<IconProps> }>;

type SettingsRow = Component<{
  title: string;
  type: 'arrow';
  rightElement?: Node;
  onPress(): void;
}>;

// Crack's ArrowShortDownStroke and ArrowShortUpStroke, which fill even-odd.
const ARROW_DOWN = 'm5.645 9.566 1.13-1.132L12 13.66l5.224-5.225 1.132 1.132L12 15.92z';
const ARROW_UP = 'm12 7.369 6.356 6.355-1.132 1.132L12 9.63l-5.224 5.225-1.131-1.132z';

function lookup<T>(...props: Array<string>): T | undefined {
  return palace.modules.lookupModule(palace.modules.withProps<T>(...props))[0];
}

function arrow(d: string): Component<IconProps> {
  return ({ color, width, height }) => {
    const svg = lookup<Pick<typeof Svg, 'Svg' | 'Path'>>('Svg', 'Path', 'SvgXml');
    if (!svg) {
      return null;
    }
    return (
      <svg.Svg width={width} height={height} viewBox="0 0 24 24" fill="none" color={color}>
        <svg.Path d={d} fill="currentColor" fillRule="evenodd" clipRule="evenodd" />
      </svg.Svg>
    );
  };
}

const OpenIcon = arrow(ARROW_UP);
const ClosedIcon = arrow(ARROW_DOWN);

/** The chevron at the end of a block's header, in the color of its language label. */
function Chevron({ open }: { open: boolean }): Node {
  const ThemedIcon = lookup<{ ThemedIcon: ThemedIcon }>('ThemedIcon', 'useColors')?.ThemedIcon;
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

/**
 * What a settings screen rendered, with `added` after the last row of its last group of `Row`s.
 * Undefined for a screen without such a group.
 */
function withRowAtEnd(node: Node, Row: unknown, added: Node): Element | undefined {
  if (!isElement(node)) {
    return undefined;
  }
  const children = childrenOf(node);
  if (children.some((child) => isElement(child) && child.type === Row)) {
    return withChildren(node, ...children, added);
  }
  for (let at = children.length - 1; at >= 0; at--) {
    const changed = withRowAtEnd(children[at], Row, added);
    if (changed) {
      return withChildren(node, ...children.slice(0, at), changed, ...children.slice(at + 1));
    }
  }
  return undefined;
}

interface MessageGroupProps {
  isMostRecentMessage?: boolean;
  messageGroup?: ReadonlyArray<{ role?: unknown } | null | undefined>;
}

palace.plugin({
  id: 'collapsible-code-blocks',
  name: 'Collapsible code blocks',

  init({ onCleanup, db, logger }) {
    const documents = pluginDocuments(db, migrations);
    let defaultMode: DefaultMode = 'latest';
    let chosenByUser = false;
    let writing: Promise<unknown> = Promise.resolve();
    const listeners = new Set<() => void>();

    function setDefaultMode(next: DefaultMode) {
      if (next === defaultMode) {
        return;
      }
      defaultMode = next;
      listeners.forEach((listener) => listener());
    }

    function subscribe(listener: () => void) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    }

    void documents
      .read('settings')
      .then((text) => {
        if (chosenByUser || text == null) {
          return;
        }
        const parsed: unknown = JSON.parse(text);
        if (isRecord(parsed) && isDefaultMode(parsed.defaultMode)) {
          setDefaultMode(parsed.defaultMode);
        }
      })
      .catch((error: unknown) => logger.error(`Cannot read the settings: ${errorMessage(error)}`));

    function choose(next: DefaultMode) {
      chosenByUser = true;
      if (next === defaultMode) {
        return;
      }
      setDefaultMode(next);
      const text = JSON.stringify({ defaultMode: next });
      writing = writing
        .then(() => documents.write('settings', text))
        .catch((error: unknown) =>
          logger.error(`Cannot save the settings: ${errorMessage(error)}`),
        );
    }

    function SettingsScreen({ navigation }: ScreenProps<undefined>) {
      const mode = useSyncExternalStore(subscribe, () => defaultMode);
      const { RadioGroup, RadioItem } = crack();
      return (
        <ScreenPage title={SETTINGS_TITLE} navigation={navigation}>
          <Section title="기본 상태">
            <Note text="AI 답변 안의 코드 블록을 처음에 펼칠지 접을지 정합니다. 어떤 설정이든 헤더를 눌러 직접 펼치거나 접을 수 있습니다." />
            {RadioGroup && RadioItem ? (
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
            ) : (
              <SelectRow
                label="기본 상태"
                value={mode}
                options={CHOICES.map((choice) => [choice.label, choice.value])}
                onChange={(value) => {
                  if (isDefaultMode(value)) {
                    choose(value);
                  }
                }}
              />
            )}
          </Section>
        </ScreenPage>
      );
    }

    const settingsScreen = defineScreen('collapsible-code-blocks/settings', SettingsScreen);
    onCleanup(settingsScreen.register());

    function ModeRow(props: { Row: SettingsRow }) {
      const mode = useSyncExternalStore(subscribe, () => defaultMode);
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
      palace.react.wrapComponent<unknown>('ChatDefaultSettingScreen', (Screen) => {
        if (!isFunctionComponent<object>(Screen)) {
          return Screen;
        }
        return function CollapsibleCodeBlocksSettingScreen(props: object) {
          const screen = Screen(props);
          const Row = lookup<{ ChatRoomSettingItemMenu: SettingsRow }>(
            'ChatRoomSettingItemMenu',
          )?.ChatRoomSettingItemMenu;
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

    onCleanup(
      palace.react.wrapComponent<Component<MessageGroupProps>>(
        'EpisodeChatMessageProvider',
        (Provider) => (props) => {
          const isReply = props.messageGroup?.[0]?.role === 'assistant';
          return (
            <latestReply.Provider value={isReply ? !!props.isMostRecentMessage : undefined}>
              {h(Provider, props)}
            </latestReply.Provider>
          );
        },
      ),
    );

    onCleanup(
      palace.react.wrapComponent<Component<{ isFirstGroup?: boolean }>>(
        'V2AssistantMessageContent',
        (Content) => (props) => (
          <latestReply.Provider value={!!props.isFirstGroup}>
            {h(Content, props)}
          </latestReply.Provider>
        ),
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
        const mode = useSyncExternalStore(subscribe, () => defaultMode);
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
