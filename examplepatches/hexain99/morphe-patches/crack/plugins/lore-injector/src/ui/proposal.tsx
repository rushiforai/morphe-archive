// The question the refiner asks before it changes a reply, when it is not set to apply corrections
// by itself: why the reply should change, and the corrected reply, which the user may edit before
// accepting it. It is one of Crack's bottom sheets, laid out like Crack's own sheet with a text box
// (RerollInstructionBottomSheet, module 8300): a title, the box, and two buttons
// side by side.
//
// A sheet draws above every screen, also the settings' screens. Like Crack's dialog layers, the host
// mounted last draws the proposal.
import type { BottomSheetModal } from '@gorhom/bottom-sheet';
import type { BlurEvent, FocusEvent } from 'react-native';
import type { App } from '../app.ts';
import type { Proposal } from '../lore/refine.ts';
import { crack, findBottomSheet, findDesignSystem, useInsets } from '../../../lib/crack.ts';
import type { BottomSheet } from '../../../lib/crack.ts';
import {
  h,
  native,
  useEffect,
  useRef,
  useState,
  useSyncExternalStore,
} from '../../../lib/react.ts';

const PROPOSAL_TITLE = 'AI 응답 교정 제안';
/** The tallest the text box grows before it scrolls, so the buttons stay on screen. */
const MAX_TEXT_HEIGHT = 280;

/** The mounted hosts, oldest first. Only the last one draws. */
const hosts: Array<number> = [];
const hostListeners = new Set<() => void>();
let nextHostId = 1;
/** Keeps the reply and closes the sheet that shows, if one does. */
let keepShown: (() => void) | null = null;

/**
 * Closes the proposal's sheet as Android's back button would, keeping the reply. False when none
 * shows. The settings' screens ask here first, so the back button does not leave them under it.
 */
export function closeShownProposal(): boolean {
  if (!keepShown) {
    return false;
  }
  keepShown();
  return true;
}
function changeHosts(change: () => void): void {
  change();
  hostListeners.forEach((listener) => listener());
}

/** What the sheet holds: the reason, the corrected reply to edit, and the two answers. */
function ProposalForm(props: {
  sheet: BottomSheet;
  proposal: Proposal;
  answered: boolean;
  onAnswer(text: string | null): void;
}) {
  const { Button, TextField, Typo, View } = crack();
  const [text, setText] = useState(props.proposal.text);
  // A text box tells the sheet it has focus, so the sheet moves up with the keyboard. Crack's own
  // sheets use BottomSheetTextField, which does this itself; the TextField drawn here does not.
  const { animatedKeyboardState } = props.sheet.useBottomSheetInternal();
  const textInputProps = {
    accessibilityLabel: '수정된 응답',
    scrollEnabled: true,
    style: { maxHeight: MAX_TEXT_HEIGHT },
    onFocus(event: FocusEvent) {
      const target = event.nativeEvent.target;
      animatedKeyboardState.set((state) => ({ ...state, target }));
    },
    onBlur(event: BlurEvent) {
      if (animatedKeyboardState.get().target === event.nativeEvent.target) {
        animatedKeyboardState.set((state) => ({ ...state, target: undefined }));
      }
    },
  };
  return (
    <View>
      <View gap={14} ph={20} pt={36} pb={16}>
        <Typo size="lg" weight="semibold" leading="none">
          {PROPOSAL_TITLE}
        </Typo>
        <Typo size="sm" fontColor="mutedForeground">
          {props.proposal.reason || '(이유 없음)'}
        </Typo>
        <TextField
          value={text}
          placeholder="수정된 응답"
          onChangeText={setText}
          textInputProps={textInputProps}
        />
      </View>
      <View row gap={12} ph={16} pt={16} pb={18}>
        <Button
          flex={1}
          size="large"
          variant="secondary"
          label="원본 유지"
          disabled={props.answered}
          onPress={() => props.onAnswer(null)}
        />
        <Button
          flex={1}
          size="large"
          label="교정본 변경"
          disabled={props.answered || !text.trim()}
          onPress={() => props.onAnswer(text)}
        />
      </View>
    </View>
  );
}

function ProposalSheet(props: { app: App; proposal: Proposal; sheet: BottomSheet }) {
  const { app, sheet } = props;
  const { ThemedBottomSheetModal, BottomSheetView } = sheet;
  const insets = useInsets();
  const ref = useRef<BottomSheetModal | null>(null);
  /** The text to store as the reply, or null to keep it; read when the sheet has gone, however it went. */
  const chosen = useRef<string | null>(null);
  const [answered, setAnswered] = useState(false);
  useEffect(() => {
    ref.current?.present();
  }, []);
  useEffect(() => {
    const keep = () => answer(null);
    keepShown = keep;
    return () => {
      if (keepShown === keep) {
        keepShown = null;
      }
    };
  });

  function answer(text: string | null) {
    if (answered) {
      return;
    }
    setAnswered(true);
    chosen.current = text;
    const { Keyboard } = native();
    if (Keyboard.isVisible()) {
      Keyboard.dismiss();
    }
    ref.current?.dismiss();
  }

  const modalProps = {
    // To the screen's edge, under the navigation bar, with the content padded clear of it.
    bottomInset: 0,
    enableDynamicSizing: true,
    enablePanDownToClose: true,
    keyboardBehavior: 'interactive' as const,
    keyboardBlurBehavior: 'restore' as const,
    // Pulled down, the back button, or the backdrop keep the reply as it is.
    onDismiss: () => void app.refiner.answer(chosen.current),
  };
  return (
    <ThemedBottomSheetModal ref={ref} modalProps={modalProps} onBackdropPress={() => answer(null)}>
      <BottomSheetView style={{ paddingBottom: insets.bottom }}>
        <ProposalForm
          sheet={sheet}
          proposal={props.proposal}
          answered={answered}
          onAnswer={answer}
        />
      </BottomSheetView>
    </ThemedBottomSheetModal>
  );
}

/** Shows the refiner's proposal while one waits, when this is the host mounted last. */
export function ProposalHost(props: { app: App }) {
  const { refiner } = props.app;
  const [id] = useState(() => nextHostId++);
  useEffect(() => {
    changeHosts(() => hosts.push(id));
    return () => changeHosts(() => hosts.splice(hosts.indexOf(id), 1));
  }, []);
  const top = useSyncExternalStore(
    (onChange) => {
      hostListeners.add(onChange);
      return () => hostListeners.delete(onChange);
    },
    () => hosts[hosts.length - 1] === id,
  );
  const proposal = useSyncExternalStore(
    (onChange) => refiner.onProposal(onChange),
    () => refiner.proposal(),
  );
  // Looked up only when there is something to show: the input renders on every keystroke.
  const sheet = proposal && top && findDesignSystem() ? findBottomSheet() : undefined;
  useEffect(() => {
    // Without Crack's components there is nothing to ask with, so the reply stays as it is.
    if (proposal && top && !sheet) {
      void refiner.answer(null);
    }
  }, [proposal, top, sheet]);
  // Keyed by the proposal, so the next one starts from its own text.
  return proposal && sheet ? (
    <ProposalSheet
      key={`${proposal.chat.chatId}:${proposal.text}`}
      app={props.app}
      proposal={proposal}
      sheet={sheet}
    />
  ) : null;
}
