// The popup where the player picks long-term memories for the next message, and the brain button under
// a story chat's input that opens it.
import type { BottomSheetModal } from '@gorhom/bottom-sheet';
import { useChatOfSettingsScreen, withInputButton } from '../../lib/chat-screen.ts';
import {
  crack,
  crackIcon,
  findBottomSheet,
  findDesignSystem,
  showToast,
  useInsets,
  useSheetFocus,
} from '../../lib/crack.ts';
import type { BottomSheet } from '../../lib/crack.ts';
import { ButtonRow, InputButton, Note, SectionTitle } from '../../lib/kit.tsx';
import {
  Fragment,
  h,
  native,
  useEffect,
  useRef,
  useState,
  useStored,
  useSyncExternalStore,
  wrapFunction,
} from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';
import type { SettingsStore } from '../../lib/settings.ts';
import { formatCount, toggled } from '../../lib/util.ts';
import type { Carrier } from './carrier.ts';
import { PickIcon } from './icon.ts';
import { writeMemories } from './notes.ts';
import type { Memory } from './notes.ts';
import { MESSAGE_LIMIT } from './settings.ts';
import type { Settings } from './settings.ts';

export const PICK_TITLE = '수동 삽입';
const SEARCH = '제목과 내용 검색';
const PickedIcon = crackIcon('checkStroke');
/** How many memories the list grows by. */
const SHOWN = 30;

export interface PickerDeps {
  carrier: Carrier;
  settings: SettingsStore<Settings>;
}

const normal = (text: string) => text.normalize('NFKC').toLowerCase().trim();

/** The memories a search finds, those it finds in the title first. */
function searched(memories: ReadonlyArray<Memory>, query: string): ReadonlyArray<Memory> {
  const sought = normal(query);
  if (!sought) {
    return memories;
  }
  const inTitle = memories.filter(({ title }) => normal(title).includes(sought));
  return [
    ...inTitle,
    ...memories.filter(
      (memory) => !inTitle.includes(memory) && normal(memory.summary).includes(sought),
    ),
  ];
}

function MemoryRow(props: { memory: Memory; picked: boolean; onPress: () => void }) {
  const { Pressable, ThemedIcon, Typo, View } = crack();
  const { memory, picked } = props;
  const title = memory.title || '제목 없음';
  return (
    <Pressable
      row
      items="start"
      gap={8}
      border
      borderColor={picked ? 'primary' : 'border'}
      rounded={8}
      ph={12}
      pv={10}
      pressedEffect
      accessibilityRole="checkbox"
      accessibilityLabel={title}
      accessibilityState={{ checked: picked }}
      onPress={props.onPress}
    >
      <View flex gap={4}>
        <Typo size="sm" weight="medium">
          {title}
        </Typo>
        <Typo size="xs" fontColor="mutedForeground" numberOfLines={picked ? undefined : 2}>
          {memory.summary || '(내용 없음)'}
        </Typo>
      </View>
      {picked ? <ThemedIcon icon={PickedIcon} size={20} /> : null}
    </Pressable>
  );
}

/** What the popup holds: the search and the count over the memories, which scroll, and a button that closes it. */
function PickerContent(props: {
  deps: PickerDeps;
  chatId: string;
  sheet: BottomSheet;
  onDone: () => void;
}) {
  const { Button, InputBar, Typo, View } = crack();
  const { deps, chatId, sheet } = props;
  const { BottomSheetScrollView } = sheet;
  const { carrier } = deps;
  const settings = useSyncExternalStore(deps.settings.subscribe, deps.settings.get);
  const insets = useInsets();
  const focusProps = useSheetFocus(sheet);
  const [query, setQuery] = useState('');
  const [shown, setShown] = useState(SHOWN);
  const { index, loading, problem, picked } = useStored(carrier, () => carrier.shelf(chatId));
  useEffect(() => void carrier.refresh(chatId), [chatId]);
  const memories = index?.memories ?? [];
  const found = searched(memories, query);
  const written = picked.size ? writeMemories(carrier.pickedOf(chatId), settings) : '';
  const over = written.length > MESSAGE_LIMIT;
  const state = loading && !index ? '장기 기억을 읽고 있습니다.' : problem;
  return (
    <View flex>
      <View ph={20} pt={28} pb={12} gap={12}>
        <Typo accessibilityRole="header" size="lg" weight="semibold" leading="none">
          {PICK_TITLE}
        </Typo>
        <InputBar
          {...focusProps}
          accessibilityLabel={SEARCH}
          placeholder={SEARCH}
          value={query}
          autoCapitalize="none"
          autoCorrect={false}
          onChangeText={(next) => {
            setQuery(next);
            setShown(SHOWN);
          }}
        />
        <Note
          text={`${query.trim() ? '검색 결과' : '전체'} ${formatCount(found.length)}개 · ${picked.size}개 선택 · ${formatCount(written.length)}자`}
          tone={over ? 'error' : undefined}
        />
        {over ? (
          <Note text="한 메시지에 다 들어가지 않습니다. 선택을 줄여 주세요." tone="error" />
        ) : null}
        <ButtonRow>
          <Button
            label="전체 선택"
            variant="outline"
            size="default"
            disabled={found.every(({ id }) => picked.has(id))}
            onPress={() => carrier.pick(chatId, new Set([...picked, ...found.map(({ id }) => id)]))}
          />
          <Button
            label="선택 해제"
            variant="outline"
            size="default"
            disabled={!picked.size}
            onPress={() => carrier.pick(chatId, new Set())}
          />
          <Button
            label="새로고침"
            variant="outline"
            size="default"
            loading={loading}
            onPress={() => void carrier.refresh(chatId)}
          />
        </ButtonRow>
      </View>
      <BottomSheetScrollView style={{ flex: 1 }} keyboardShouldPersistTaps="handled">
        <View ph={20} pb={12} gap={8}>
          {state ? <Note text={state} tone={loading ? undefined : 'error'} /> : null}
          {index && !found.length ? (
            <Note
              text={
                memories.length
                  ? '일치하는 기억이 없습니다.'
                  : '이 방에 저장된 장기 기억이 없습니다.'
              }
            />
          ) : null}
          {found.slice(0, shown).map((memory) => (
            <MemoryRow
              key={memory.id}
              memory={memory}
              picked={picked.has(memory.id)}
              onPress={() => carrier.pick(chatId, toggled(picked, memory.id))}
            />
          ))}
          {found.length > shown ? (
            <Button
              label="더 보기"
              variant="outline"
              size="default"
              onPress={() => setShown(shown + SHOWN)}
            />
          ) : null}
          {written ? (
            <View pt={12} gap={8}>
              <SectionTitle text="다음 메시지에 붙을 내용" />
              <Note text={written} />
            </View>
          ) : null}
        </View>
      </BottomSheetScrollView>
      <View ph={20} pt={12} pb={insets.bottom + 12}>
        <Button label="완료" size="large" onPress={props.onDone} />
      </View>
    </View>
  );
}

/** Crack's bottom sheet with the chat's memories, open for as long as it is mounted. */
function PickerPopup(props: {
  deps: PickerDeps;
  chatId: string;
  sheet: BottomSheet;
  onClosed: () => void;
}) {
  const { ThemedBottomSheetModal } = props.sheet;
  const ref = useRef<BottomSheetModal | null>(null);
  useEffect(() => {
    native().Keyboard.dismiss();
    ref.current?.present();
  }, []);
  const close = () => {
    native().Keyboard.dismiss();
    ref.current?.dismiss();
  };
  const modalProps = {
    // To the screen's edge, under the navigation bar, with the content padded clear of it.
    bottomInset: 0,
    // The keyboard pushes the sheet up as far as the status bar. The safe area's top is no good for
    // this: in the chat input it grows with the chips above it, and would move the open sheet.
    topInset: native().StatusBar.currentHeight || 0,
    // Searching changes how much there is to list, which must not move the search box.
    enableDynamicSizing: false,
    snapPoints: ['75%'],
    enablePanDownToClose: true,
    keyboardBehavior: 'interactive' as const,
    keyboardBlurBehavior: 'restore' as const,
    onDismiss: props.onClosed,
  };
  return (
    <ThemedBottomSheetModal ref={ref} modalProps={modalProps} onBackdropPress={close}>
      <PickerContent deps={props.deps} chatId={props.chatId} sheet={props.sheet} onDone={close} />
    </ThemedBottomSheetModal>
  );
}

/** A hook: opens the popup of the chat's memories, which shows above every screen wherever `popup` is rendered. */
export function usePicker(deps: PickerDeps, chatId: string): { open: () => void; popup: Node } {
  const [sheet, setSheet] = useState<BottomSheet | null>(null);
  return {
    open() {
      const found = findBottomSheet();
      if (found) {
        setSheet(found);
      } else {
        showToast(`이 버전의 크랙에서는 ${PICK_TITLE} 창을 열 수 없습니다.`, 'error');
      }
    },
    popup: sheet ? (
      <PickerPopup deps={deps} chatId={chatId} sheet={sheet} onClosed={() => setSheet(null)} />
    ) : null,
  };
}

/** Opens the chat's memories, and is filled while some are picked for the next message. */
function PickButton(props: { deps: PickerDeps; chatId: string }) {
  const { ThemedIcon } = crack();
  const { deps, chatId } = props;
  const { carrier } = deps;
  const picker = usePicker(deps, chatId);
  const picked = useStored(carrier, () => carrier.shelf(chatId).picked.size > 0);
  return (
    <Fragment>
      <InputButton label={PICK_TITLE} active={picked} onPress={picker.open}>
        <ThemedIcon icon={PickIcon} size={16} color="lineGray1" />
      </InputButton>
      {picker.popup}
    </Fragment>
  );
}

/** The props of ChatInput the wrapper reads. Crack passes more, which the wrapper passes on. */
interface ChatInputProps {
  isProhibited?: boolean;
  ExpandedArea?: Node;
}

/** Puts the button after the shortcuts button of a story chat, which is gone while a message is edited. */
export function installPickButton(deps: () => PickerDeps): () => void {
  return wrapFunction<ChatInputProps>('ChatInput', (ChatInput) => {
    const resetTrigger = 'ResetTrigger' in ChatInput ? ChatInput.ResetTrigger : undefined;
    function ReMemberChatInput(props: ChatInputProps) {
      const chat = useChatOfSettingsScreen();
      if (
        chat?.kind !== 'episode' ||
        props.isProhibited ||
        props.ExpandedArea === undefined ||
        !findDesignSystem()
      ) {
        return <ChatInput {...props} />;
      }
      const button = <PickButton key="re-member-pick" deps={deps()} chatId={chat.chatId} />;
      return (
        <ChatInput
          {...props}
          ExpandedArea={withInputButton(
            props.ExpandedArea,
            button,
            resetTrigger,
            'ShortcutPanelTriggerActionButton',
          )}
        />
      );
    }
    // Crack reads the parts from the export, so the replacement carries them too.
    return Object.assign(ReMemberChatInput, ChatInput);
  });
}
