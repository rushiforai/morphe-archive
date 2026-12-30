// Opens a dialog with the query parameters of an SVG image's address when the image is long-pressed in
// a chat, and saves the changed address to the message. Stories have a server draw such images from
// the parameters, such as a status panel.
//
// In Crack:
//   - CommonImage (module 3599) draws every image of a message. It takes `onPress` and no long press.
//   - PlotMarkdown (module 8136) draws the text of a story chat's message, the player's or a reply,
//     and useEpisodeChatMessageState (module 8111) gives that message. A story event's direction is
//     drawn without PlotMarkdown. V2AssistantMessageContent (module 7138) draws a character chat's reply.
//   - ContextMenu (module 6350) wraps each message of both chats. Its native view opens the message's
//     menu 500 ms after a touch starts anywhere in it, unless its `disabled` is set by then, and then
//     cancels the touch for JavaScript. So a touch on an SVG image disables the menu until it ends. The
//     view it draws (module 6351) is exported as ContextMenu too.
//   - The image view takes a response for an SVG by its content type or its content, not its address,
//     and does not tell JavaScript which it was. It keeps every response it draws in a disk cache
//     (Coil's), under the image's address: the body in `<hash>.1` and the headers, as text, in `<hash>.0`.
import {
  createCrackChat,
  isEventMessage,
  nativeCrackRequest,
  nativeShowMessage,
} from '../../lib/crack-chat.ts';
import { crackHook, useChatIdOfScreen } from '../../lib/chat-screen.ts';
import type { ChatKind } from '../../lib/chat-screen.ts';
import { crack, crackImage, useInsets } from '../../lib/crack.ts';
import { Note, TextRow } from '../../lib/kit.tsx';
import {
  createContext,
  h,
  native,
  useContext,
  useEffect,
  useMemo,
  useState,
} from '../../lib/react.ts';
import type { Component, Node } from '../../lib/react.ts';
import { errorMessage } from '../../lib/util.ts';
import { useOn } from './settings.ts';

interface ImageProps {
  uri?: string | null;
  width?: number;
  onPress?: () => void;
}

interface MenuProps {
  actions?: ReadonlyArray<unknown>;
  disabled?: boolean;
}

/** The message an image is drawn in. */
interface Message {
  kind: ChatKind;
  id: string;
  /** Unknown in a character chat. */
  content?: string;
}

/** The menu of the message around an image. */
interface Menu {
  /** Whether the message has a menu now. It has none while a reply is being written, for one. */
  enabled: boolean;
  setHeld: (held: boolean) => void;
}

type UseMessageState = () =>
  | { message?: { _id?: string; content?: string; kind?: string } | null }
  | undefined;

const WITH_QUERY = /^(https?:\/\/[^?#]+)\?([^#]+)(#.*)?$/;
const SVG_PATH = /\.svgz?$/i;
const CONTENT_TYPE = /^content-type:\s*([^;\s]+)/im;
const OTHER_IMAGE_TYPE = /^image\/(?!svg\+xml$)/i;
/** The start of an SVG, as Crack's image view recognizes one. */
const SVG_START = /^<[^]{0,1020}<svg|^<svg/;
/** As dark as the backdrop of Crack's dialogs. */
const BACKDROP = 'rgba(0, 0, 0, 0.8)';

/** Whether what Crack drew for an address is an SVG, going by its disk cache. False when that has no such image. */
async function drewSvg(url: string): Promise<boolean> {
  const body = await crackImage()?.getCachePathAsync(url);
  if (!body) {
    return false;
  }
  const headers = await palace.native.readFile(body.replace(/1$/, '0'));
  const type = CONTENT_TYPE.exec(headers)?.[1] ?? '';
  if (OTHER_IMAGE_TYPE.test(type)) {
    return false;
  }
  return /^image\//i.test(type) || SVG_START.test(await palace.native.readFile(body));
}

interface Param {
  name: string;
  value: string;
}

function decode(text: string): string {
  try {
    return decodeURIComponent(text.replace(/\+/g, ' '));
  } catch {
    return text;
  }
}

/**
 * Encodes only what would end the value, the address, or the image in Markdown, and leaves the rest
 * readable, since the story's AI reads the message too.
 */
function encode(text: string, space: string): string {
  return text.replace(/[\s%&#+()<>[\]"\\`*]/g, (character) => {
    if (character === ' ') {
      return space;
    }
    const encoded = encodeURIComponent(character);
    // encodeURIComponent leaves parentheses and asterisks.
    return encoded === character
      ? `%${character.charCodeAt(0).toString(16).toUpperCase()}`
      : encoded;
  });
}

const pairsOf = (url: string): Array<string> => WITH_QUERY.exec(url)?.[2].split('&') ?? [];

function paramsOf(url: string): Array<Param> {
  return pairsOf(url).map((pair) => {
    const [name, ...value] = pair.split('=');
    return { name: decode(name), value: decode(value.join('=')) };
  });
}

/** The address with other values, in the order of its parameters. A parameter whose value stays is left as it is written. */
function withValues(url: string, values: ReadonlyArray<string>): string {
  const params = paramsOf(url);
  const pairs = pairsOf(url);
  const space = pairs.some((pair) => pair.includes('+')) ? '+' : '%20';
  const query = pairs
    .map((pair, at) =>
      values[at] === params[at].value ? pair : `${pair.split('=')[0]}=${encode(values[at], space)}`,
    )
    .join('&');
  return url.replace(WITH_QUERY, (_, path: string, _query, hash?: string) =>
    [path, '?', query, hash ?? ''].join(''),
  );
}

/** Matches an address where a message's Markdown has it, and not as the start of a longer one. */
const addressIn = (url: string) =>
  new RegExp(`${url.replace(/[.*+?^${}()|[\]\\]/g, String.raw`\$&`)}(?=[\\s)>]|$)`, 'g');

/** What the dialog's panel needs around its fields: title, description, an error, buttons, padding, and margins, in dp. */
const PANEL_CHROME = 264;
const FIELDS_MIN = 80;
/** The longest value that gets a box of one line, in characters. */
const ONE_LINE = 24;

/** A hook: how much of the window the keyboard covers above the navigation bar, in dp. */
function useKeyboardHeight(): number {
  const [height, setHeight] = useState(0);
  useEffect(() => {
    const { Keyboard } = native();
    const shown = Keyboard.addListener('keyboardDidShow', ({ endCoordinates }) =>
      setHeight(endCoordinates.height),
    );
    const hidden = Keyboard.addListener('keyboardDidHide', () => setHeight(0));
    return () => {
      shown.remove();
      hidden.remove();
    };
  }, []);
  return height;
}

/**
 * The dialog: a field for each parameter. It has a window of its own, since showDialog's keeps its
 * panel in the middle of the screen, where the keyboard covers its lower half. It stays open when
 * `save` rejects, whose message it shows.
 */
function ParamsDialog(props: {
  url: string;
  save: (to: string) => Promise<void>;
  close: () => void;
}): Node {
  const { url, save, close } = props;
  const { DialogView, View } = crack();
  const { Modal, ScrollView, useWindowDimensions } = native();
  const { height } = useWindowDimensions();
  const insets = useInsets();
  const keyboard = useKeyboardHeight();
  const [params] = useState(() => paramsOf(url));
  const [values, setValues] = useState(() => params.map(({ value }) => value));
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const bottom = insets.bottom + keyboard;
  const submit = () => {
    const changed = withValues(url, values);
    if (changed === url) {
      close();
      return;
    }
    setSaving(true);
    setError('');
    save(changed).then(close, (reason: unknown) => {
      setSaving(false);
      setError(errorMessage(reason));
    });
  };
  return (
    <Modal
      visible
      transparent
      statusBarTranslucent
      animationType="fade"
      onRequestClose={saving ? undefined : close}
    >
      <View
        flex
        items="center"
        justify="center"
        style={{ backgroundColor: BACKDROP, paddingTop: insets.top, paddingBottom: bottom }}
      >
        <DialogView
          title="SVG 이미지 값 바꾸기"
          description="저장하면 메시지에 있는 이미지 주소가 바뀝니다."
          size="medium"
          primaryButton={{ label: '저장', loading: saving, onPress: submit }}
          secondaryButton={{ label: '취소', disabled: saving, onPress: close }}
        >
          <ScrollView
            persistentScrollbar
            keyboardShouldPersistTaps="handled"
            style={{ maxHeight: Math.max(FIELDS_MIN, height - insets.top - bottom - PANEL_CHROME) }}
          >
            <View gap={16}>
              {params.map(({ name, value: first }, at) => (
                <TextRow
                  key={at}
                  label={name}
                  value={values[at]}
                  multiline={first.length > ONE_LINE}
                  disabled={saving}
                  onChange={(next) =>
                    setValues((all) => all.map((value, index) => (index === at ? next : value)))
                  }
                />
              ))}
            </View>
          </ScrollView>
          {error ? <Note tone="error" text={`저장하지 못했습니다. ${error}`} /> : null}
        </DialogView>
      </View>
    </Modal>
  );
}

export function installSvgParams({ onCleanup, logger }: PalacePluginApi) {
  const chat = createCrackChat(nativeCrackRequest());
  const show = nativeShowMessage();
  const messageContext = createContext<Message | null>(null);
  const menuContext = createContext<Menu | null>(null);

  /** Stores the message with the address replaced everywhere in it. Rejects with a message for the user. */
  async function save(chatId: string, message: Message, from: string, to: string) {
    chat.noteKind(chatId, message.kind);
    const stored = await chat.readMessage(chatId, message.id);
    const content = stored?.content.replace(addressIn(from), () => to);
    if (!stored || content === undefined || content === stored.content) {
      throw new Error('메시지에서 이미지 주소를 찾지 못했습니다.');
    }
    const result = await chat.patchMessage(chatId, message.id, content);
    if (!result.ok) {
      logger.warn(`Cannot save an SVG image's address: ${result.status} ${result.error}`);
      throw new Error(result.error || `HTTP ${result.status}`);
    }
    show(chatId, message.id, content);
  }

  function PressableImage(props: {
    CommonImage: Component<ImageProps>;
    image: ImageProps;
    url: string;
    message: Message;
  }): Node {
    const { CommonImage, image, url, message } = props;
    const { Keyboard, Pressable } = native();
    const [editing, setEditing] = useState(false);
    const chatId = useChatIdOfScreen();
    const menu = useContext(menuContext);
    const [pressed, setPressed] = useState(false);
    const [svgUrl, setSvgUrl] = useState('');
    const isSvg = svgUrl === url || SVG_PATH.test(WITH_QUERY.exec(url)?.[1] ?? '');
    const setHeld = menu?.setHeld;
    const canEdit =
      isSvg &&
      chatId !== null &&
      menu?.enabled === true &&
      (message.content === undefined || addressIn(url).test(message.content));
    const held = pressed && canEdit;
    useEffect(() => {
      setHeld?.(held);
      // An image that goes away while it is pressed never hears that the touch ended.
      return () => setHeld?.(false);
    }, [setHeld, held]);
    const pressIn = () => {
      setPressed(true);
      if (!isSvg) {
        drewSvg(url).then(
          (svg) => svg && setSvgUrl(url),
          (error: unknown) => logger.warn(`Cannot read a drawn image: ${errorMessage(error)}`),
        );
      }
    };
    return (
      <Pressable
        style={{ width: image.width }}
        onPress={image.onPress}
        onPressIn={pressIn}
        onPressOut={() => setPressed(false)}
        onLongPress={
          canEdit
            ? () => {
                Keyboard.dismiss();
                setEditing(true);
              }
            : undefined
        }
      >
        {h(CommonImage, { ...image, onPress: undefined })}
        {editing && chatId !== null ? (
          <ParamsDialog
            url={url}
            save={(to) => save(chatId, message, url, to)}
            close={() => setEditing(false)}
          />
        ) : null}
      </Pressable>
    );
  }

  onCleanup(
    palace.react.wrapComponent<Component<ImageProps>>(
      'CommonImage',
      (CommonImage) =>
        function SvgParamsImage(props: ImageProps) {
          const message = useContext(messageContext);
          const on = useOn('svgParams');
          return on && message && props.uri && WITH_QUERY.test(props.uri) ? (
            <PressableImage
              CommonImage={CommonImage}
              image={props}
              url={props.uri}
              message={message}
            />
          ) : (
            h(CommonImage, props)
          );
        },
    ),
  );

  onCleanup(
    palace.react.wrapComponent<Component<MenuProps>>(
      'ContextMenu',
      (ContextMenu) =>
        function SvgParamsContextMenu(props: MenuProps) {
          const outer = useContext(menuContext);
          const [held, setHeld] = useState(false);
          const enabled = !props.disabled && !!props.actions?.length;
          const menu = useMemo(() => ({ enabled, setHeld }), [enabled]);
          // The native view that a menu draws is wrapped as well, and gets `disabled` from the menu.
          return outer ? (
            h(ContextMenu, props)
          ) : (
            <menuContext.Provider value={menu}>
              {h(ContextMenu, { ...props, disabled: props.disabled || held })}
            </menuContext.Provider>
          );
        },
    ),
  );

  let useMessageState: UseMessageState | undefined;
  onCleanup(
    palace.react.wrapComponent<Component<object>>(
      'PlotMarkdown',
      (PlotMarkdown) =>
        function SvgParamsPlotMarkdown(props: object) {
          useMessageState ??= crackHook('useEpisodeChatMessageState');
          const { _id: id, content, kind } = useMessageState()?.message ?? {};
          const message = useMemo<Message | null>(
            () => (id && !isEventMessage({ kind }) ? { kind: 'episode', id, content } : null),
            [id, content, kind],
          );
          return (
            <messageContext.Provider value={message}>
              {h(PlotMarkdown, props)}
            </messageContext.Provider>
          );
        },
    ),
  );

  onCleanup(
    palace.react.wrapComponent<Component<{ messageId?: string }>>(
      'V2AssistantMessageContent',
      (Content) =>
        function SvgParamsCharacterReply(props: { messageId?: string }) {
          const { messageId: id } = props;
          const message = useMemo<Message | null>(
            () => (id ? { kind: 'character', id } : null),
            [id],
          );
          return (
            <messageContext.Provider value={message}>{h(Content, props)}</messageContext.Provider>
          );
        },
    ),
  );
}
