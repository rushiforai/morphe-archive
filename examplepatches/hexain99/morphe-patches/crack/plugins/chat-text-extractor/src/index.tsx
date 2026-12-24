// Saves a story chat's messages as .txt files in the device's Download folder. A port of the
// userscript "크랙 대화 텍스트 추출기" 2.0.0 (crack_text_extractor.user.js) for crack.wrtn.ai: the same
// four ranges, the same option to split the result over several files, and the same text.
//
// A story chat's settings screen gets a "대화 텍스트 추출" row after its last settings row, which opens
// the extractor, a screen of its own drawn with Crack's design system.
//
// Unlike the userscript, turns are counted as the "Show reply details" patch labels them: turn N is
// the story's Nth reply, with its regenerations and the messages sent before it since the reply
// before. The opening message and the user's first message are therefore part of turn 1. A Plot
// event's direction and entry messages are no replies: they belong to the turn of the reply after them.
//
// In Crack:
//   - EpisodeChatSettingScreen (module 7802) is a story chat's settings screen. Its rows are
//     ChatRoomSettingItemMenu elements (module 7849) under ChatRoomSettingTitle headings (module
//     7848), the children of one VStack, which also holds `false` or `null` in place of each row a
//     chat lacks, such as "이벤트 발생" and "미디어 자동 재생" in a story without Plot events. A chat
//     with update information has a second VStack after it, whose row is not such an element.
//   - The screen's route params hold chatId and characterInfo, which the row passes on to the
//     extractor's screen.
//   - useGetEpisodeChat(chatId) (module 7103) answers { chat } from react-query's cache; the screen
//     shows chat.title, or characterInfo.characterName for a chat without a title.
//   - getChatMessageList (module 4653) fetches one page of /v3/chats/<chatId>/messages:
//     { chatId, cursor, limit, sortOrder }, answering { messages, nextCursor }, newest first for "desc".
//     A message has role ("user" or "assistant"), content, and parentTurnId, which a reply shares
//     with its regenerations and the opening message lacks.
//   - A Plot event's direction message has kind "eventDirection" and the role "assistant"; its entry
//     message has kind "eventEntry". A direction message's content is markdown, in which the event's
//     video and sound are image links titled "::event-video::" and "::event-audio::". When the
//     content is empty, Crack shows event.direction.markdown instead (getEventDirectionBlocks,
//     module 8117).
//   - A message can hold its direction message as directionMessage. Crack's message list shows one
//     that is not a message of the list itself right after the message that holds it
//     (expandDirectionGroups, module 8043).
import {
  childrenOf,
  h,
  isElement,
  isFunctionComponent,
  native,
  useEffect,
  useRef,
  useState,
  withChildren,
} from '../../lib/react.ts';
import type { ScrollView } from 'react-native';
import type { Component, Element, Node, Style } from '../../lib/react.ts';
import { markdownOf } from '../../lib/crack-chat.ts';
import { findDesignSystem } from '../../lib/crack.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { ScreenProps } from '../../lib/screen.tsx';
import { cursorTrail, isRecord, sleep } from '../../lib/util.ts';

/** A message of a chat, as far as extracting reads it. */
interface Message {
  _id?: string;
  role: string;
  content?: string;
  parentTurnId?: string;
  /** "eventDirection" and "eventEntry" for a Plot event's messages. Replies have none of the two. */
  kind?: string;
  /** The event of a direction message. */
  event?: { direction?: { markdown?: string } | null } | null;
  /** The direction message of the event entered after this message. */
  directionMessage?: Message | null;
}

interface MessagePage {
  messages?: Array<Message | null>;
  nextCursor?: string | null;
}

type GetChatMessageList = (params: {
  chatId: string;
  cursor: string | undefined;
  limit: number;
  sortOrder: 'desc';
}) => Promise<MessagePage | null | undefined>;

type Color = 'background' | 'secondary' | 'primary' | 'lineGray2' | 'mutedForeground';

/** Crack's design system, as far as the extractor's screen uses it. */
interface DesignSystem {
  View: Component<{
    row?: boolean;
    flex?: boolean;
    gap?: number;
    p?: number;
    ph?: number;
    pt?: number;
    bg?: Color;
    rounded?: number;
    style?: Style;
    children?: Node;
  }>;
  Typo: Component<{
    size: 'xs' | 'sm';
    weight?: 'medium';
    leading: 'paragraph' | 'none';
    fontColor: Color;
    children?: Node;
  }>;
  Button: Component<{
    label: string;
    variant?: 'primary' | 'outline';
    size?: 'default';
    flex?: number;
    fullWidth?: boolean;
    disabled?: boolean;
    /** Shows a spinner in place of the label. */
    loading?: boolean;
    onPress(): void;
  }>;
  /** A single-line box. `label` shows at the end of the box, which suits a unit. */
  Input: Component<{
    value: string;
    onChangeText(text: string): void;
    keyboardType: 'number-pad';
    clearable: boolean;
    label: string;
    state: 'enabled' | 'disabled';
  }>;
  Switch: Component<{
    label: string;
    value: boolean;
    disabled: boolean;
    onValueChange(value: boolean): void;
  }>;
  Divider: Component<object>;
}

/** The theme export tells the design system's full index from a smaller one that lacks it. */
const DESIGN_SYSTEM = [
  'useColors',
  'View',
  'Typo',
  'Button',
  'Input',
  'Switch',
  'Divider',
  'NavigationHeader',
] as const;

/** What the row and the extractor's screen are made of, all Crack's own. */
interface Crack extends DesignSystem {
  ChatRoomSettingTitle: Component<{ title: string }>;
  /** A row of a chat's settings screen. An "arrow" row leads somewhere. */
  ChatRoomSettingItemMenu: Component<{ title: string; type: 'arrow'; onPress(): void }>;
  useGetEpisodeChat: (chatId: string) => object | null | undefined;
  getChatMessageList: GetChatMessageList;
}

let crack: Crack | undefined;

/**
 * Crack's code that the plugin uses, or undefined while some of it has not loaded: Crack loads most
 * modules on first use. What each export takes cannot be checked; the types say what they take in
 * Crack's bundle.
 */
function findCrack(): Crack | undefined {
  if (crack) {
    return crack;
  }
  const { lookupModule, withProps } = palace.modules;
  const [designSystem] = lookupModule(withProps<DesignSystem>(...DESIGN_SYSTEM));
  const [title] = lookupModule(
    withProps<Pick<Crack, 'ChatRoomSettingTitle'>>('ChatRoomSettingTitle'),
  );
  const [row] = lookupModule(
    withProps<Pick<Crack, 'ChatRoomSettingItemMenu'>>('ChatRoomSettingItemMenu'),
  );
  const [chat] = lookupModule(withProps<Pick<Crack, 'useGetEpisodeChat'>>('useGetEpisodeChat'));
  const [messages] = lookupModule(
    withProps<Pick<Crack, 'getChatMessageList'>>('getChatMessageList'),
  );
  // The screen's header and layout come from the shared design system, which needs a few more parts.
  if (!designSystem || !findDesignSystem() || !title || !row || !chat || !messages) {
    return undefined;
  }
  crack = {
    View: designSystem.View,
    Typo: designSystem.Typo,
    Button: designSystem.Button,
    Input: designSystem.Input,
    Switch: designSystem.Switch,
    Divider: designSystem.Divider,
    ChatRoomSettingTitle: title.ChatRoomSettingTitle,
    ChatRoomSettingItemMenu: row.ChatRoomSettingItemMenu,
    useGetEpisodeChat: chat.useGetEpisodeChat,
    getChatMessageList: messages.getChatMessageList,
  };
  return crack;
}

// Extraction.

type Mode = 'recent' | 'turnrange' | 'msgrange' | 'all';

/** What the screen's boxes hold. Numbers stay text while they are edited. */
interface Settings {
  mode: Mode;
  turns: string;
  turnStart: string;
  turnEnd: string;
  messageStart: string;
  messageEnd: string;
  split: boolean;
  splitSize: string;
}

type NumberSetting =
  | 'turns'
  | 'turnStart'
  | 'turnEnd'
  | 'messageStart'
  | 'messageEnd'
  | 'splitSize';

/** One run of the extractor. Closing the screen cancels it. */
interface Job {
  cancelled: boolean;
  log(line: string): void;
}

/** What a range gives: its messages, oldest first, and how the file names it. */
interface Collected {
  messages: Array<Message>;
  rangeLabel: string;
  fileSuffix: string;
}

const PAGE_SIZE = 20;
const PAGE_PAUSE_MS = 300;

const CANCELLED = new Error('cancelled');

/** An error whose message is for the user as it is, such as a number they must correct. */
function userError(message: string): Error {
  return Object.assign(new Error(message), { forUser: true });
}

/** Called after every wait: the screen may have closed meanwhile. */
function stopIfCancelled(job: Job): void {
  if (job.cancelled) {
    throw CANCELLED;
  }
}

function isReply(message: Message): boolean {
  return (
    message.role === 'assistant' &&
    !!message.parentTurnId &&
    message.kind !== 'eventDirection' &&
    message.kind !== 'eventEntry'
  );
}

/** The turn of each message, for messages oldest first. */
function turnsOf(messages: Array<Message>): Array<number> {
  const turnOfReply = new Map<string | undefined, number>();
  return messages.map((message) => {
    // A message that is not a reply leads up to the next one.
    if (!isReply(message)) {
      return turnOfReply.size + 1;
    }
    const turn = turnOfReply.get(message.parentTurnId) ?? turnOfReply.size + 1;
    turnOfReply.set(message.parentTurnId, turn);
    return turn;
  });
}

/** Where the newest `turns` turns end in messages newest first, or -1 while they hold no older turn. */
function endOfNewestTurns(messages: Array<Message>, turns: number): number {
  const replies = new Set<string | undefined>();
  return messages.findIndex((message) => {
    if (isReply(message)) {
      replies.add(message.parentTurnId);
    }
    return replies.size > turns;
  });
}

/** Fetches the chat's messages, newest first, page by page until there are no more or `isEnough` says so. */
async function fetchMessages(
  fetchPage: GetChatMessageList,
  chatId: string,
  job: Job,
  isEnough?: (messages: Array<Message>) => boolean,
): Promise<Array<Message>> {
  const messages: Array<Message> = [];
  const follow = cursorTrail();
  const listed = new Set<string | undefined>();
  let cursor: string | undefined;
  let pages = 0;
  while (true) {
    const response = await fetchPage({ chatId, cursor, limit: PAGE_SIZE, sortOrder: 'desc' });
    stopIfCancelled(job);

    const page = ((response && response.messages) || []).filter((message) => message !== null);
    page.forEach((message) => listed.add(message._id));
    for (const message of page) {
      // A direction message that the pages do not list themselves follows the message that holds it.
      const direction = message.directionMessage;
      if (direction && !listed.has(direction._id)) {
        listed.add(direction._id);
        messages.push(direction);
      }
      messages.push(message);
    }
    pages++;
    cursor = (response && response.nextCursor) || undefined;
    const done = !cursor || (!!isEnough && isEnough(messages));
    if (done || pages % 5 === 0) {
      job.log(`  페이지 ${pages} / 누적 ${messages.length}개`);
    }
    if (done || !cursor) {
      return messages;
    }

    follow(cursor);
    await sleep(PAGE_PAUSE_MS);
    stopIfCancelled(job);
  }
}

function number(text: string): number {
  return Number.parseInt(text, 10);
}

/** The messages of the range the settings ask for. */
async function collect(
  fetchPage: GetChatMessageList,
  chatId: string,
  settings: Settings,
  job: Job,
): Promise<Collected> {
  if (settings.mode === 'recent') {
    const turns = number(settings.turns);
    if (!(turns >= 1)) {
      throw userError('턴 수를 올바르게 입력해주세요.');
    }
    job.log(`최근 ${turns}턴 수집 중...`);
    const fetched = await fetchMessages(
      fetchPage,
      chatId,
      job,
      (messages) => endOfNewestTurns(messages, turns) !== -1,
    );
    const end = endOfNewestTurns(fetched, turns);
    return {
      messages: (end === -1 ? fetched : fetched.slice(0, end)).reverse(),
      rangeLabel: `최근 ${turns}턴`,
      fileSuffix: `최근${turns}턴`,
    };
  }

  if (settings.mode === 'all') {
    job.log('전체 대화를 불러오는 중... (시간이 걸립니다)');
    const messages = (await fetchMessages(fetchPage, chatId, job)).reverse();
    return { messages, rangeLabel: '전체', fileSuffix: `전체${messages.length}개` };
  }

  if (settings.mode === 'turnrange') {
    const start = number(settings.turnStart);
    const end = number(settings.turnEnd);
    if (!(start >= 1) || !(end >= start)) {
      throw userError('턴 번호를 올바르게 입력해주세요.');
    }
    job.log('전체 대화를 불러오는 중... (턴 구간 모드)');
    const all = (await fetchMessages(fetchPage, chatId, job)).reverse();
    const turns = turnsOf(all);
    const total = turns.length ? turns[turns.length - 1] : 0;
    job.log(`전체 ${total}턴(${all.length}개 메시지) 중 ${start}~${end}턴 추출`);
    if (start > total) {
      throw userError(`시작 턴이 전체 턴수(${total})를 넘습니다.`);
    }
    const messages = all.filter((_message, index) => turns[index] >= start && turns[index] <= end);
    return { messages, rangeLabel: `${start}~${end}턴`, fileSuffix: `turn${start}-${end}` };
  }

  const start = number(settings.messageStart);
  const end = number(settings.messageEnd);
  if (!(start >= 1) || !(end >= start)) {
    throw userError('메시지 번호를 올바르게 입력해주세요.');
  }
  job.log('전체 대화를 불러오는 중... (메시지 구간 모드)');
  const all = (await fetchMessages(fetchPage, chatId, job)).reverse();
  job.log(`전체 ${all.length}개 중 ${start}~${end}번 추출`);
  return {
    messages: all.slice(start - 1, end),
    rangeLabel: `메시지 ${start}~${end}번`,
    fileSuffix: `msg${start}-${end}`,
  };
}

function fileText(title: string, range: string, messages: Array<Message>): string {
  const header = `제목: ${title}\n추출 범위: ${range} (메시지 ${messages.length}개)\n추출 시각: ${new Date().toLocaleString('ko-KR')}\n\n${'='.repeat(50)}\n\n`;
  const body = messages.map(
    (message, index) =>
      `[${index + 1}] ${message.role === 'assistant' ? 'AI' : 'USER'}:\n${markdownOf(message)}`,
  );
  return header + body.join('\n\n---\n\n');
}

/** Saves a file to the Download folder and answers where it is, which has another name when `name` was taken. */
async function save(name: string, text: string): Promise<string> {
  return palace.native.saveTextToDownloads(name, text);
}

/** Extracts what the settings ask for from the chat and saves it. Reports to job.log as it goes. */
async function extract(
  fetchPage: GetChatMessageList,
  chatId: string,
  title: string,
  settings: Settings,
  job: Job,
  logger: PalaceLogger,
): Promise<void> {
  try {
    job.log(`제목: ${title}`);
    const { messages, rangeLabel, fileSuffix } = await collect(fetchPage, chatId, settings, job);
    if (!messages.length) {
      throw userError('추출된 메시지가 없습니다.');
    }
    job.log(`✅ ${messages.length}개 메시지 추출 완료`);

    const name = `${title.replace(/[\\/:*?"<>|]/g, '_')}_${fileSuffix}`;
    if (settings.split) {
      const size = number(settings.splitSize) >= 1 ? number(settings.splitSize) : 100;
      const total = Math.ceil(messages.length / size);
      job.log(`${total}개 파일로 분할 저장 중...`);
      for (let part = 1; part <= total; part++) {
        const chunk = messages.slice((part - 1) * size, part * size);
        const text = fileText(title, `${rangeLabel} — ${part}/${total}번째 파일`, chunk);
        const saved = await save(`${name}_${String(part).padStart(3, '0')}.txt`, text);
        stopIfCancelled(job);
        job.log(`  파일 ${part}/${total} 저장됨: ${saved}`);
      }
    } else {
      job.log(`저장됨: ${await save(`${name}.txt`, fileText(title, rangeLabel, messages))}`);
    }
    job.log('🎉 저장 완료!');
  } catch (error) {
    if (error === CANCELLED) {
      return;
    }
    if (error instanceof Error && 'forUser' in error) {
      return job.log(`❌ ${error.message}`);
    }
    job.log(`❌ 오류: ${error instanceof Error ? error.message : String(error)}`);
    logger.error(
      `Cannot extract chat ${chatId}: ${error instanceof Error && error.stack ? error.stack : String(error)}`,
    );
  }
}

// The extractor's screen.

const MODES: Array<Array<{ mode: Mode; label: string }>> = [
  [
    { mode: 'recent', label: '최근 N턴' },
    { mode: 'turnrange', label: '턴 구간' },
  ],
  [
    { mode: 'msgrange', label: '메시지 구간' },
    { mode: 'all', label: '전체 추출' },
  ],
];

const HINTS: Record<Mode, string> = {
  recent: '가장 최근 대화부터 N턴. 필요한 만큼만 받아서 빠릅니다.',
  turnrange:
    '1턴 = 내 메시지와 그에 대한 답변. 1턴이 가장 오래된 대화이고, 도입부는 1턴에 포함됩니다.\n전체를 불러온 뒤 잘라내므로 시간이 걸립니다.',
  msgrange: '메시지 1개 단위(USER/AI 각각 1개). 1번이 가장 오래된 메시지입니다.',
  all: '전체 대화를 모두 추출합니다. 대화가 길면 수 분이 걸릴 수 있습니다.',
};

const DEFAULTS: Settings = {
  mode: 'recent',
  turns: '30',
  turnStart: '1',
  turnEnd: '50',
  messageStart: '1',
  messageEnd: '100',
  split: false,
  splitSize: '100',
};

/** The chat the extractor was opened for: its settings screen's route params, passed on by the row. */
interface ChatParams {
  chatId: string;
  characterInfo?: unknown;
}

/** What Crack's settings screen shows as the chat's name: its title, or the story's character. */
function useTitle(crack: Crack, params: ChatParams): string {
  const answer = crack.useGetEpisodeChat(params.chatId);
  const chat = isRecord(answer) && isRecord(answer.chat) ? answer.chat : {};
  const character = isRecord(params.characterInfo) ? params.characterInfo.characterName : undefined;
  const title = [chat.title, character].find((name) => typeof name === 'string' && !!name);
  return typeof title === 'string' ? title : params.chatId;
}

function ExtractorScreen(props: ScreenProps<ChatParams> & { crack: Crack; logger: PalaceLogger }) {
  const { crack } = props;
  const { Keyboard } = native();
  const { View, Typo, Button, Input, Switch, Divider } = crack;
  const { chatId } = props.route.params;
  const title = useTitle(crack, props.route.params);

  const [settings, setSettings] = useState(DEFAULTS);
  const [lines, setLines] = useState<Array<string>>([]);
  const [running, setRunning] = useState(false);
  const job = useRef<Job | null>(null);
  const scroll = useRef<ScrollView | null>(null);

  // Closing the screen stops the extraction.
  useEffect(
    () => () => {
      if (job.current) {
        job.current.cancelled = true;
      }
    },
    [],
  );

  // Keeps the newest line of the log in view, as the userscript does.
  useEffect(() => {
    if (lines.length && scroll.current) {
      scroll.current.scrollToEnd({ animated: true });
    }
  }, [lines.length]);

  function set(changes: Partial<Settings>) {
    setSettings((current) => ({ ...current, ...changes }));
  }

  function run() {
    Keyboard.dismiss();
    const started: Job = {
      cancelled: false,
      log: (line) => setLines((current) => current.concat(line)),
    };
    job.current = started;
    setLines([]);
    setRunning(true);
    void extract(crack.getChatMessageList, chatId, title, settings, started, props.logger).then(
      () => {
        if (!started.cancelled) {
          setRunning(false);
        }
      },
    );
  }

  /** A box for a number, with its unit at the end of the box. */
  function numberField(label: string, key: NumberSetting, unit: string) {
    return (
      <View flex gap={6}>
        <Typo size="sm" weight="medium" leading="none" fontColor="lineGray2">
          {label}
        </Typo>
        <Input
          value={settings[key]}
          onChangeText={(text) => set({ [key]: text.replace(/\D/g, '') })}
          keyboardType="number-pad"
          clearable={false}
          label={unit}
          state={running ? 'disabled' : 'enabled'}
        />
      </View>
    );
  }

  const fields: Record<Mode, () => Node> = {
    recent: () => numberField('추출할 턴 수', 'turns', '턴'),
    turnrange: () => (
      <View row gap={8}>
        {numberField('시작 턴', 'turnStart', '턴')}
        {numberField('끝 턴', 'turnEnd', '턴')}
      </View>
    ),
    msgrange: () => (
      <View row gap={8}>
        {numberField('시작 메시지', 'messageStart', '번')}
        {numberField('끝 메시지', 'messageEnd', '번')}
      </View>
    ),
    all: () => null,
  };

  return (
    <ScreenPage title="대화 텍스트 추출" navigation={props.navigation} scrollRef={scroll}>
      <View ph={20} pt={16} gap={16}>
        <View gap={8}>
          {MODES.map((row, index) => (
            <View key={index} row gap={8}>
              {row.map(({ mode, label }) => (
                <Button
                  key={mode}
                  label={label}
                  flex={1}
                  size="default"
                  variant={settings.mode === mode ? 'primary' : 'outline'}
                  disabled={running}
                  onPress={() => set({ mode })}
                />
              ))}
            </View>
          ))}
        </View>
        {fields[settings.mode]()}
        <Typo size="xs" leading="paragraph" fontColor="mutedForeground">
          {HINTS[settings.mode]}
        </Typo>
        <Divider />
        <Switch
          label="여러 파일로 나눠 저장"
          value={settings.split}
          disabled={running}
          onValueChange={(split) => set({ split })}
        />
        {settings.split ? numberField('파일당 메시지 수', 'splitSize', '개') : null}
        <Button label="추출 시작" fullWidth loading={running} disabled={running} onPress={run} />
        <Typo size="xs" leading="paragraph" fontColor="mutedForeground">
          기기의 Download 폴더에 txt 파일로 저장됩니다.
        </Typo>
        {lines.length ? (
          <View bg="secondary" rounded={8} p={12} gap={4}>
            {lines.map((line, index) => (
              <Typo key={index} size="xs" leading="paragraph" fontColor="primary">
                {line}
              </Typo>
            ))}
          </View>
        ) : null}
      </View>
    </ScreenPage>
  );
}

// The row in the chat's settings.

/**
 * What a settings screen rendered, with `added` after the last child of the element that holds
 * Crack's rows. Undefined for a screen without an element whose children are such rows.
 */
function withAddedRows(node: Node, Row: unknown, added: Array<Node>): Element | undefined {
  if (!isElement(node)) {
    return undefined;
  }
  const children = childrenOf(node);
  if (children.some((child) => isElement(child) && child.type === Row)) {
    return withChildren(node, ...children, ...added);
  }
  for (let at = 0; at < children.length; at++) {
    const changed = withAddedRows(children[at], Row, added);
    if (changed) {
      return withChildren(node, ...children.slice(0, at), changed, ...children.slice(at + 1));
    }
  }
  return undefined;
}

palace.plugin({
  id: 'chat-text-extractor',
  name: 'Extract chat text',

  init({ onCleanup, logger }) {
    // Looked up when it renders: the screen opens only from the row, which shows only once it is found.
    const extractor = defineScreen<ChatParams>('chat-text-extractor/extract', (props) => {
      const crack = findCrack();
      return crack ? <ExtractorScreen {...props} crack={crack} logger={logger} /> : null;
    });
    onCleanup(extractor.register());
    onCleanup(
      palace.react.wrapComponent<unknown>('EpisodeChatSettingScreen', (Screen) => {
        if (!isFunctionComponent(Screen)) {
          return Screen;
        }
        return function ChatTextExtractorSettingScreen(props: { route?: { params?: unknown } }) {
          // Crack's screen renders as part of this component, hooks and all, so the row can go among its rows.
          const screen = Screen(props);
          // Without everything the row and its screen are made of, Crack's screen stays as it is.
          const crack = findCrack();
          const params = props.route && isRecord(props.route.params) ? props.route.params : {};
          if (!crack || typeof params.chatId !== 'string' || !params.chatId) {
            return screen;
          }
          const chat: ChatParams = { chatId: params.chatId, characterInfo: params.characterInfo };
          const { ChatRoomSettingTitle: Title, ChatRoomSettingItemMenu: Row } = crack;
          const rows = [
            <Title key="chat-text-extractor-title" title="내보내기" />,
            <Row
              key="chat-text-extractor"
              title="대화 텍스트 추출"
              type="arrow"
              onPress={() => extractor.open(chat)}
            />,
          ];
          return withAddedRows(screen, Row, rows) ?? screen;
        };
      }),
    );
  },
});
