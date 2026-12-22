// Locks Crack's chat input while a sent message is held for lore. Crack has cleared the input by
// then, and its send button with nothing typed starts auto-play, which would go out before the
// held message. Both chat products draw their input with ChatInput, whose prohibited state, for a
// chat the user may not write in, already hides the field and its buttons, blurs the field, and
// shows one line of text in its place (Crack 2.2.12, module 7183).
//
// Pulling the chat list down to generate ("당겨서 자동 진행") starts auto-play the same way, and
// neither chat list looks at the input's state, so the lock also turns that setting off while it
// holds. Both lists read it from useGetChatGlobalSetting (Crack 2.2.12, module 7082).
//
// The input is also the one component of ours that renders wherever a chat is open, so the
// refiner's question about a reply (proposal.tsx) is mounted next to it, and so is what opens
// 로어 추출 when a link asks for it (entry.tsx), and what the injector is doing: the step of an
// injection in the locked input's line, and extraction's and the refiner's in a badge above the
// input, where upstream shows its status badge.
import type { App, Status } from '../app.ts';
import { findDesignSystem } from '../../../lib/crack.ts';
import {
  Fragment,
  h,
  isFunctionComponent,
  useEffect,
  useState,
  useSyncExternalStore,
} from '../../../lib/react.ts';
import { useChatIdOfScreen } from '../../../lib/chat-screen.ts';
import { isRecord } from '../../../lib/util.ts';
import { ExtractLinkOpener } from './entry.tsx';
import { ProposalHost } from './proposal.tsx';

const LOCKED_MESSAGE = '로어 주입 중...';
/** How often the badge's dot fades and comes back, as upstream's does. */
const PULSE_MS = 500;

/** The props of ChatInput the lock sets. Crack passes more, which the lock passes on. */
interface ChatInputProps {
  isProhibited?: boolean;
  prohibitedMessage?: string;
  ProhibitedArea?: unknown;
}

/** Wraps Crack's ChatInput and turns off pull-to-generate while the input is locked. Returns the undo. */
export function installInputLock(app: App): () => void {
  const unwrap = wrapChatInput(app);
  const unlockPull = installPullLock(app);
  return () => {
    unwrap();
    unlockPull();
  };
}

/**
 * Hooks useGetChatGlobalSetting, now when its module has loaded or else when it loads, to report
 * isPullToGenerateEnabled as false while a message is held. Returns the undo.
 */
function installPullLock(app: App): () => void {
  const subscribe = (onChange: () => void) => app.onInjecting(onChange);
  const injecting = () => app.injecting();
  // Crack's screens memoize on the setting and run effects when it changes, so each setting
  // read from the server gets one locked copy.
  const locked = new WeakMap<object, object>();
  let unhook: (() => void) | null = null;
  const stopWaiting = palace.modules.getModules(
    palace.modules.withProps('useGetChatGlobalSetting'),
    (exports) => {
      if (unhook || !isRecord(exports)) return;
      unhook = palace.patcher.after(exports, 'useGetChatGlobalSetting', (result) => {
        // A hook of the hook: called on every call, so React sees the same hooks on every render.
        if (!useSyncExternalStore(subscribe, injecting)) return undefined;
        if (!isRecord(result)) return undefined;
        const data = result.data;
        if (!isRecord(data) || !data.isPullToGenerateEnabled) return undefined;
        let copy = locked.get(data);
        if (!copy) {
          copy = { ...data, isPullToGenerateEnabled: false };
          locked.set(data, copy);
        }
        // react-query's result tracks which fields a screen reads through getters, so the result is
        // kept as the prototype and only `data` is replaced.
        return Object.create(result, { data: { value: copy, enumerable: true } });
      });
    },
  );
  return () => {
    stopWaiting();
    if (unhook) unhook();
  };
}

function wrapChatInput(app: App): () => void {
  return palace.react.wrapComponent<unknown>('ChatInput', (Original) => {
    if (!isFunctionComponent<ChatInputProps>(Original)) return Original;
    const ChatInput = Original;
    function LoreInjectorChatInput(props: ChatInputProps) {
      const locked = useSyncExternalStore(
        (onChange) => app.onInjecting(onChange),
        () => app.injecting(),
      );
      const status = useSyncExternalStore(
        (onChange) => {
          const unwatchStatus = app.onStatus(onChange);
          const unwatchSettings = app.store.settings.onSave(onChange);
          return () => {
            unwatchStatus();
            unwatchSettings();
          };
        },
        () => app.chatStatus(),
      );
      // A chat that uses the other memory plugin gets its input as Crack draws it, with nothing of this plugin's.
      const chatId = useChatIdOfScreen();
      const ours = useSyncExternalStore(
        (onChange) => app.onOwner(onChange),
        () => chatId === null || app.owns(chatId),
      );
      if (!ours) {
        return (
          <Fragment>
            {null}
            <ChatInput {...props} />
          </Fragment>
        );
      }
      const step = status?.source === 'inject' ? status.text : null;
      // A chat Crack itself prohibits keeps Crack's own message.
      const lock =
        locked && !props.isProhibited
          ? {
              isProhibited: true,
              prohibitedMessage: step ? `로어 주입 중 · ${step}` : LOCKED_MESSAGE,
              ProhibitedArea: null,
            }
          : null;
      return (
        <Fragment>
          {status && !step ? <StatusBadge status={status} /> : null}
          <ChatInput {...props} {...lock} />
          <ProposalHost app={app} />
          <ExtractLinkOpener app={app} />
        </Fragment>
      );
    }
    // Crack reads the parts from the export, so the replacement carries them too.
    return Object.assign(LoreInjectorChatInput, ChatInput);
  });
}

/**
 * A status in one of Crack's badges, with a dot that pulses while it shows, above the right end of
 * the input. It takes its own row with a margin above it, so it never covers the last message, and
 * takes no touches.
 */
function StatusBadge(props: { status: Status }) {
  const ds = findDesignSystem();
  const [on, setOn] = useState(true);
  useEffect(() => {
    const timer = setTimeout(() => setOn(!on), PULSE_MS);
    return () => clearTimeout(timer);
  }, [on]);
  if (!ds?.Badge) return null;
  const { Badge, View } = ds;
  const dot = (
    <View width={8} height={8} rounded={4} bg="green" style={{ opacity: on ? 1 : 0.35 }} />
  );
  return (
    <View
      pointerEvents="none"
      row
      justify="end"
      style={{ paddingTop: 12, paddingBottom: 8, paddingRight: 16 }}
    >
      <View style={{ maxWidth: '80%' }}>
        <Badge type="outline" size="large" label={props.status.text} leftElement={dot} />
      </View>
    </View>
  );
}
