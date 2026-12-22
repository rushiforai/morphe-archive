// Where the settings UI opens from: a row in each chat's settings screen, which opens the UI for
// that chat. The row is Crack's own row component, so it looks like its neighbors. A Crack whose
// components cannot be found gets no row: its screens stay as they are.
import { master as bookOpen } from '@master/icons/data/native/24/sharp/book-open';
import type { App } from '../app.ts';
import { EXTRACT_PAGE_PARAM } from '../lore/extract.ts';
import { isRecord } from '../../../lib/util.ts';
import {
  crackExport,
  MEMORY_SECTION_TITLE,
  registerChatSettingRow,
  useScreenRoute,
} from '../../../lib/chat-screen.ts';
import { findDesignSystem, masterIcon } from '../../../lib/crack.ts';
import { useEffect } from '../../../lib/react.ts';
import { openSettings, registerSettings } from './host.tsx';
import { extractScreen } from './screens/extract.tsx';
import { menuScreen } from './screens/menu.tsx';

const ROW_TITLE = '로어 인젝터 설정';

const RowIcon = masterIcon(bookOpen);

/** The part of React Navigation's navigation object the opener uses. */
interface Navigation {
  setParams(params: Record<string, unknown>): void;
}

const isNavigation = (value: unknown): value is Navigation =>
  isRecord(value) && typeof value.setParams === 'function';

/** React Navigation's hook for the screen's navigation, as Crack exports it, found when first needed. */
let useNavigation: (() => unknown) | null | undefined;
/** The route params whose request to open 로어 추출 was answered. */
const answered = new WeakSet<object>();

/**
 * Opens 로어 추출 over a chat whose screen a link opened with `?loreInjector=extract`: the link a tap
 * on an extraction's notification opens. Rendered next to the chat input, which renders wherever a
 * chat is open, so it reads the chat screen's route.
 */
export function ExtractLinkOpener(props: { app: App }) {
  if (useNavigation === undefined)
    useNavigation = crackExport<() => unknown>('useNavigation') || null;
  const route = useScreenRoute();
  const navigation = useNavigation ? useNavigation() : null;
  const params = isRecord(route) && isRecord(route.params) ? route.params : null;
  useEffect(() => {
    if (
      !params ||
      params[EXTRACT_PAGE_PARAM] !== 'extract' ||
      typeof params.chatId !== 'string' ||
      !params.chatId ||
      answered.has(params)
    )
      return;
    answered.add(params);
    // The request is used up, so the screen's params changing later does not open the page again.
    if (isNavigation(navigation)) navigation.setParams({ [EXTRACT_PAGE_PARAM]: undefined });
    if (!findDesignSystem()) return;
    openSettings(
      props.app,
      {
        chatId: params.chatId,
        kind: isRecord(route) && route.name === 'CharacterChatScreen' ? 'character' : 'episode',
      },
      [menuScreen, extractScreen],
    );
  }, [params]);
  return null;
}

/** Adds the settings' screen, and the row that opens it to Crack's chat settings screens. Returns the undo. */
export function installSettingsUi(app: App): () => void {
  const unregister = registerSettings();
  const unlist = registerChatSettingRow({
    section: MEMORY_SECTION_TITLE,
    title: ROW_TITLE,
    icon: RowIcon,
    onPress: (chat) => openSettings(app, chat),
  });
  return () => {
    unlist();
    unregister();
  };
}
