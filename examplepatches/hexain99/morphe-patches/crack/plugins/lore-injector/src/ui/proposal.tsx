// The question the refiner asks before it changes a reply, when it is not set to apply corrections
// by itself: why the reply should change, and each change next to the original, which the user accepts
// or refuses one by one. A reply that was mostly rewritten shows as two whole texts instead. The
// user may also edit the text by hand, and then reviews that against the original. It is one of
// Crack's bottom sheets.
//
// A sheet draws above every screen, also the settings' screens. Like Crack's dialog layers, the host
// mounted last draws the proposal.
import type { BottomSheetModal } from '@gorhom/bottom-sheet';
import type { App } from '../app.ts';
import { isChange, sentenceAround, resolveParts, reviewOf } from '../core/review.ts';
import type { Part } from '../core/review.ts';
import type { Proposal } from '../lore/refine.ts';
import {
  crack,
  crackIcon,
  findBottomSheet,
  findDesignSystem,
  findTabs,
  useInsets,
  useSheetFocus,
  useThemeColors,
} from '../../../lib/crack.ts';
import type { BottomSheet } from '../../../lib/crack.ts';
import {
  h,
  native,
  useEffect,
  useRef,
  useState,
  useSyncExternalStore,
} from '../../../lib/react.ts';
import type { Node } from '../../../lib/react.ts';

const PROPOSAL_TITLE = 'AI 응답 교정 제안';
/** The tallest the text box grows before it scrolls, so the buttons stay on screen. */
const MAX_TEXT_HEIGHT = 280;
const EditIcon = crackIcon('editStroke');

/** The mounted hosts, oldest first. Only the last one draws. */
const hosts: Array<number> = [];
const hostListeners = new Set<() => void>();
let nextHostId = 1;
/** Goes back in the sheet that shows, if one does. */
let backShown: (() => void) | null = null;

/**
 * Goes back in the proposal's sheet as Android's back button does: from the text box to the review,
 * and from there out of the sheet, keeping the reply. False when none shows. The settings' screens
 * ask here first, so the back button does not leave them under it.
 */
export function backInShownProposal(): boolean {
  if (!backShown) {
    return false;
  }
  backShown();
  return true;
}
function changeHosts(change: () => void): void {
  change();
  hostListeners.forEach((listener) => listener());
}

const NONE: ReadonlySet<number> = new Set();

/** A change's text. One of spaces and line breaks alone would not show, so those get a mark. */
const visible = (text: string) =>
  text.trim() ? text : text.replace(/ /g, '␣').replace(/\n/g, '↵\n');

/** A change inside a text: the original struck through and then the correction, or only the original once refused. */
function Change(props: {
  part: Part;
  refused: boolean;
  size: 'sm' | 'base';
  onPress?: () => void;
}) {
  const { Typo } = crack();
  const { destructive, green } = useThemeColors();
  const { size, onPress } = props;
  const from = visible(props.part.from);
  const to = visible(props.part.to);
  if (props.refused) {
    return (
      <Typo size={size} onPress={onPress} style={{ textDecorationLine: 'underline' }}>
        {from || '…'}
      </Typo>
    );
  }
  // The theme's red and green are six hex digits, which take two more for their opacity.
  return (
    <Typo size={size} onPress={onPress}>
      {from ? (
        <Typo
          size={size}
          fontColor="lineGray1"
          style={{
            textDecorationLine: 'line-through',
            backgroundColor: destructive && `${destructive}24`,
          }}
        >
          {from}
        </Typo>
      ) : null}
      {from && to ? ' ' : null}
      {to ? (
        <Typo size={size} weight="semibold" style={{ backgroundColor: green && `${green}38` }}>
          {to}
        </Typo>
      ) : null}
    </Typo>
  );
}

/** One change in its sentence, with a checkbox that says whether the reply gets it. */
function ChangeCard(props: {
  parts: Array<Part>;
  at: number;
  refused: ReadonlySet<number>;
  onPress: () => void;
}) {
  const { CheckboxButton, Pressable, Typo, View } = crack();
  const { parts, at, refused } = props;
  const { from, to } = parts[at];
  const { before, after } = sentenceAround(parts, at, refused);
  const checked = !refused.has(at);
  return (
    <Pressable
      row
      gap={10}
      p={12}
      border
      rounded={12}
      pressedEffect
      accessibilityRole="checkbox"
      accessibilityState={{ checked }}
      accessibilityLabel={`원본: ${from.trim() || '없음'}, 교정본: ${to.trim() || '없음'}`}
      onPress={props.onPress}
    >
      {CheckboxButton ? (
        <View pt={3}>
          <CheckboxButton checked={checked} />
        </View>
      ) : null}
      <Typo size="sm" flex={1}>
        {before}
        <Change part={parts[at]} refused={!checked} size="sm" />
        {after}
      </Typo>
    </Pressable>
  );
}

/** What the sheet holds: the reason, the changes to accept or refuse, and the two answers. */
function ProposalForm(props: {
  sheet: BottomSheet;
  proposal: Proposal;
  answered: boolean;
  onAnswer(text: string | null): void;
  /** Gets what the back button does while the text is edited by hand, and null once it is not. */
  onEdit(leave: (() => void) | null): void;
}) {
  const { Button, TextField, ThemedIcon, Typo, View } = crack();
  const { BottomSheetScrollView } = props.sheet;
  const { original, reason } = props.proposal;
  const tabs = findTabs();
  const insets = useInsets();
  const focusProps = useSheetFocus(props.sheet);
  const [{ parts, rewritten }, setReview] = useState(() => reviewOf(original, props.proposal.text));
  /** The places in `parts` of the changes the reply does not get. */
  const [refused, setRefused] = useState(NONE);
  const [tab, setTab] = useState<string>('changes');
  /** The text being edited by hand, or null while the changes show. */
  const [draft, setDraft] = useState<string | null>(null);
  const text = resolveParts(parts, refused);

  const toggle = (at: number) => {
    const next = new Set(refused);
    if (!next.delete(at)) {
      next.add(at);
    }
    setRefused(next);
  };
  const closeEditor = () => {
    native().Keyboard.dismiss();
    setDraft(null);
  };
  const reviewDraft = () => {
    // An empty reply cannot be stored, so there is nothing to review.
    if (draft?.trim()) {
      setReview(reviewOf(original, draft));
      setRefused(NONE);
      setTab('changes');
    }
    closeEditor();
  };
  useEffect(() => props.onEdit(draft === null ? null : reviewDraft), [draft]);
  const footer = (left: Node, right: Node) => (
    <View row gap={12} ph={16} pt={12} pb={insets.bottom + 18}>
      {left}
      {right}
    </View>
  );

  if (draft !== null) {
    const textInputProps = {
      accessibilityLabel: '수정된 응답',
      scrollEnabled: true,
      style: { maxHeight: MAX_TEXT_HEIGHT },
      ...focusProps,
    };
    return (
      <View flex>
        <View flex gap={14} ph={20} pt={36}>
          <Typo size="lg" weight="semibold" leading="none">
            직접 수정
          </Typo>
          <TextField
            value={draft}
            placeholder="수정된 응답"
            onChangeText={setDraft}
            textInputProps={textInputProps}
          />
        </View>
        {footer(
          <Button flex={1} size="large" variant="secondary" label="취소" onPress={closeEditor} />,
          <Button
            flex={1}
            size="large"
            label="수정 완료"
            disabled={!draft.trim()}
            onPress={reviewDraft}
          />,
        )}
      </View>
    );
  }

  const changes = parts.flatMap((part, at) => (isChange(part) ? [at] : []));
  const accepted = changes.length - refused.size;
  const acceptLabel = rewritten
    ? '교정본 변경'
    : refused.size
      ? `${accepted}곳만 반영`
      : `${accepted}곳 모두 반영`;
  const whole = tab === 'whole';
  const wholeText = rewritten ? (
    <Typo>{whole ? original : text}</Typo>
  ) : (
    <Typo>
      {parts.map((part, at) =>
        isChange(part) ? (
          <Change
            key={at}
            part={part}
            refused={refused.has(at)}
            size="base"
            onPress={() => toggle(at)}
          />
        ) : (
          part.to
        ),
      )}
    </Typo>
  );
  return (
    <View flex>
      <View gap={10} ph={20} pt={20} pb={12}>
        <View row items="center" justify="between">
          <Typo size="lg" weight="semibold" leading="none">
            {PROPOSAL_TITLE}
          </Typo>
          {/* The label, not the button's padding, ends where the text under it does. */}
          <View style={{ marginRight: -16 }}>
            <Button
              size="default"
              variant="plain"
              label="직접 수정"
              LeftIcon={<ThemedIcon icon={EditIcon} />}
              onPress={() => setDraft(text)}
            />
          </View>
        </View>
        <Typo size="sm" fontColor="mutedForeground">
          {reason || '(이유 없음)'}
        </Typo>
        {tabs ? (
          <tabs.Tabs variant="pill" value={tab} onValueChange={setTab}>
            <tabs.TabsItem
              value="changes"
              label={rewritten ? '교정본' : `바뀐 곳 ${changes.length}`}
            />
            <tabs.TabsItem value="whole" label={rewritten ? '원본' : '전체 글'} />
          </tabs.Tabs>
        ) : null}
      </View>
      <BottomSheetScrollView style={{ flex: 1 }}>
        <View gap={10} ph={20} pb={12}>
          {rewritten || whole
            ? wholeText
            : changes.map((at) => (
                <ChangeCard
                  key={at}
                  parts={parts}
                  at={at}
                  refused={refused}
                  onPress={() => toggle(at)}
                />
              ))}
        </View>
      </BottomSheetScrollView>
      {footer(
        <Button
          flex={1}
          size="large"
          variant="secondary"
          label="원본 유지"
          disabled={props.answered}
          onPress={() => props.onAnswer(null)}
        />,
        <Button
          flex={1}
          size="large"
          label={acceptLabel}
          disabled={props.answered || !accepted || !text.trim()}
          onPress={() => props.onAnswer(text)}
        />,
      )}
    </View>
  );
}

/** A tap beside the sheet does nothing, so that a stray one does not throw a review away. */
const ignorePress = () => {};

function ProposalSheet(props: { app: App; proposal: Proposal; sheet: BottomSheet }) {
  const { app, sheet } = props;
  const { ThemedBottomSheetModal } = sheet;
  const ref = useRef<BottomSheetModal | null>(null);
  /** The text to store as the reply, or null to keep it; read when the sheet has gone, however it went. */
  const chosen = useRef<string | null>(null);
  const [answered, setAnswered] = useState(false);
  /** Leaves the text box for the review, or null while the review shows. */
  const [leaveEditor, setLeaveEditor] = useState<(() => void) | null>(null);
  const back = () => (leaveEditor ? leaveEditor() : answer(null));
  useEffect(() => {
    ref.current?.present();
  }, []);
  useEffect(() => {
    backShown = back;
    return () => {
      if (backShown === back) {
        backShown = null;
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
    // The keyboard pushes the sheet up as far as the status bar.
    topInset: native().StatusBar.currentHeight || 0,
    // One height, so that accepting, refusing, and editing do not move the buttons.
    enableDynamicSizing: false,
    snapPoints: ['85%'],
    // Without this Crack's sheet leaves the back button to onBackPress.
    enablePanDownToClose: !leaveEditor,
    keyboardBehavior: 'interactive' as const,
    keyboardBlurBehavior: 'restore' as const,
    // Pulled down or closed with the back button, the sheet keeps the reply as it is.
    onDismiss: () => void app.refiner.answer(chosen.current),
  };
  return (
    <ThemedBottomSheetModal
      ref={ref}
      modalProps={modalProps}
      onBackdropPress={ignorePress}
      onBackPress={back}
    >
      <ProposalForm
        sheet={sheet}
        proposal={props.proposal}
        answered={answered}
        onAnswer={answer}
        onEdit={(leave) => setLeaveEditor(() => leave)}
      />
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
