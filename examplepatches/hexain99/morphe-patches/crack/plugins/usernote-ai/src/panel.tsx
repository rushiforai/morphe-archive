// The userscript's dialogs as one section that folds open under Crack's user note: settings that
// fold open, the result, and the review. The note itself is the prompt to compress. Labels are upstream's.
// The settings are this plugin's own: which provider to ask, with which of the ai plugin's
// credentials, and the models. The credentials themselves are entered in the ai plugin's screen.
import { SETTINGS_PLACE } from '../../ai/src/api.ts';
import type { Ai } from '../../ai/src/api.ts';
import { crack, findCopy } from '../../lib/crack.ts';
import { SelectRow, SliderRow } from '../../lib/kit.tsx';
import type { Option } from '../../lib/kit.tsx';
import { Fragment, h, useState, useSyncExternalStore } from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';
import {
  applyToNote,
  buildPrompt,
  buildReviewPrompt,
  cleanupOutput,
  connectionChoice,
  generate,
  LEVEL_LABELS,
  modelSetting,
  offeredModels,
  REASONING_LABELS,
  RECOMMENDED,
  ratioText,
} from './ai.ts';
import type { Level, Purpose, Settings } from './ai.ts';
import { formatCount } from '../../lib/util.ts';

/** Crack's user note field, as the screen renders it now. */
export interface NoteField {
  value: string;
  /** The screen's length limit, which its text area enforces only while typing. */
  maxLength?: number;
  set: (text: string) => void;
}

/**
 * The stored settings. Until a read succeeds there are none, and no defaults stand in for them: they
 * would send the note to a connection the user did not choose, and saving them would overwrite the
 * one they did.
 */
export interface SettingsStore {
  current: () => Settings | 'loading' | 'unreadable';
  /** Reads the settings again after a read that failed. */
  retry: () => void;
  save: (settings: Settings) => void;
  /** Calls back when `current` changes. Returns the undo. */
  onChange: (listener: () => void) => () => void;
}

export interface PanelProps {
  store: SettingsStore;
  /** The credentials all plugins share, and the requester. */
  ai: Ai;
  note: NoteField;
}

const LEVEL_OPTIONS: Array<Option<Level>> = (['low', 'medium', 'high', 'maximum'] as const).map(
  (level) => [LEVEL_LABELS[level], level],
);
const REASONING_OPTIONS: Array<Option> = (['low', 'medium', 'high'] as const).map((level) => [
  REASONING_LABELS[level],
  level,
]);

/** A row's title, as the rows of the picker and of the other settings screens have it. */
function Label(props: { text: string }) {
  const { Typo } = crack();
  return (
    <Typo size="sm" weight="medium">
      {props.text}
    </Typo>
  );
}

function Help(props: { text: string; error?: boolean }) {
  const { Typo } = crack();
  return props.text ? (
    <Typo size="xs" fontColor={props.error ? 'destructive' : 'mutedForeground'}>
      {props.text}
    </Typo>
  ) : null;
}

function AreaRow(props: {
  label: string;
  value: string;
  onChange: (value: string) => void;
  placeholder: string;
  minHeight: number;
}) {
  const { TextField, View } = crack();
  return (
    <View gap={8}>
      <Label text={props.label} />
      <TextField
        value={props.value}
        placeholder={props.placeholder}
        minHeight={props.minHeight}
        textInputProps={{
          accessibilityLabel: props.label,
          multiline: true,
          autoCapitalize: 'none',
          autoCorrect: false,
        }}
        onChangeText={props.onChange}
      />
    </View>
  );
}

function Buttons(props: { children?: Node }) {
  const { View } = crack();
  return (
    <View row gap={8} pt={8} style={{ flexWrap: 'wrap' }}>
      {props.children}
    </View>
  );
}

function Stats(props: { left: string; right?: string }) {
  const { Typo, View } = crack();
  return (
    <View row justify="between">
      <Typo size="xs" fontColor="mutedForeground">
        {props.left}
      </Typo>
      <Typo size="xs" fontColor="mutedForeground">
        {props.right || ''}
      </Typo>
    </View>
  );
}

/** The model and reasoning choices of one purpose, among the models of the connection chosen. */
function ModelRows(props: {
  draft: Settings;
  ai: Ai;
  purpose: Purpose;
  edit: (change: Partial<Settings>) => void;
}) {
  const { draft, ai, purpose, edit } = props;
  const review = purpose === 'review';
  const modelKey = modelSetting(draft.provider, purpose);
  const reasoningKey = review ? 'reviewReasoningLevel' : 'reasoningLevel';
  return (
    <Fragment>
      <ai.AiModelRow
        operation="generate"
        connection={connectionChoice(draft)}
        model={draft[modelKey]}
        label={review ? '검토 AI 모델' : '작성/압축 AI 모델'}
        recommended={RECOMMENDED[purpose]}
        // OpenRouter serves any model slug. The other providers' settings hold only a model they list.
        typed={draft.provider === 'openrouter' || draft.provider === 'openai'}
        placeholder={
          review
            ? '비워두면 작성/압축 AI 모델 사용'
            : draft.provider === 'openrouter'
              ? '예: openai/gpt-6.2-sol'
              : '모델명 직접 입력'
        }
        onChange={(model) => edit({ [modelKey]: model })}
      />
      <SliderRow
        label={review ? '검토 추론 강도' : '작성/압축 추론 강도'}
        value={draft[reasoningKey]}
        options={REASONING_OPTIONS}
        onChange={(value) => edit({ [reasoningKey]: value })}
      />
    </Fragment>
  );
}

/**
 * Which connection to call, among every provider's. The provider is the connection's. The one a
 * call would use shows: the provider's first while none is chosen. A chosen one that was removed
 * stays chosen, shown as removed, and no call is made until the user chooses another.
 */
function ProviderRows(props: {
  draft: Settings;
  ai: Ai;
  edit: (change: Partial<Settings>) => void;
}) {
  const { draft, ai, edit } = props;
  return (
    <Fragment>
      <ai.AiConnectionRow
        operation="generate"
        choice={connectionChoice(draft)}
        label="사용할 연결"
        onChange={(_choice, connection) => {
          // A model the newly chosen connection's account does not offer gives way to one it does.
          if (connection) {
            edit({
              provider: connection.provider,
              credential: connection.id,
              ...offeredModels(draft, connection),
            });
          }
        }}
      />
      <Help
        text={`API 키 등 연결 정보는 ${SETTINGS_PLACE}에서 등록하며, 로어 인젝터 등 AI를 쓰는 다른 기능과 함께 사용합니다.`}
      />
    </Fragment>
  );
}

function SettingsPanel(props: {
  draft: Settings;
  edit: (change: Partial<Settings>) => void;
  ai: Ai;
  status: string;
  onSave: () => void;
  onFold: () => void;
}) {
  const { draft, edit } = props;
  const { Button, View } = crack();
  return (
    <View gap={8} pb={16}>
      <ProviderRows draft={draft} ai={props.ai} edit={edit} />
      <ModelRows draft={draft} ai={props.ai} purpose="generate" edit={edit} />
      <ModelRows draft={draft} ai={props.ai} purpose="review" edit={edit} />
      {draft.provider === 'gemini' || draft.provider === 'firebase' ? (
        <Help text="기본값: 작성/압축 3.8 Flash · 검토 3.1 Pro. 3.1 Pro는 결제 설정과 API 접근 권한이 필요할 수 있습니다." />
      ) : null}
      <AreaRow
        label="추가 작성/압축 지침 (선택)"
        value={draft.additionalCompressionPrompt}
        minHeight={76}
        placeholder="기본 지침에 더할 내용만 입력하세요."
        onChange={(value) => edit({ additionalCompressionPrompt: value })}
      />
      <Help text="압축 모드에는 1차 압축 지침, 검토에는 2차 구조 분석 지침이 자동 적용됩니다." />
      <Buttons>
        <Button label="설정 저장" size="small" onPress={props.onSave} />
        <Button label="설정 접기" variant="outline" size="small" onPress={props.onFold} />
      </Buttons>
      <Help text={props.status} />
    </View>
  );
}

/** How far to turn the square, and where to move it so that the two sides drawn are centered. */
const CHEVRONS = {
  down: { transform: [{ rotate: '135deg' }], top: -3 },
  up: { transform: [{ rotate: '-45deg' }], top: 3 },
};

/** A chevron like the one on Crack's own rows, drawn as two sides of a square as the lore injector does. */
function Chevron(props: { up: boolean }) {
  const { View } = crack();
  return (
    <View width={24} height={24} items="center" justify="center">
      <View
        width={11}
        height={11}
        border={1.5}
        borderColor="lineGray1"
        style={{ borderLeftWidth: 0, borderBottomWidth: 0, ...CHEVRONS[props.up ? 'up' : 'down'] }}
      />
    </View>
  );
}

const TITLE = '✨ AI 작성·압축·검토';
const modeButtonText = (level: Level) => `${LEVEL_LABELS[level]} 압축`;

/** The AI tools. They stay mounted while folded, which keeps the result and the unsaved settings. */
function Tools(props: {
  open: boolean;
  settings: Settings;
  saveSettings: (settings: Settings) => void;
  ai: Ai;
  note: NoteField;
}) {
  const { note } = props;
  const { Button, Divider, Typo, View } = crack();

  // Null until the settings are edited here.
  const [draft, setDraft] = useState<Settings | null>(null);
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [settingsStatus, setSettingsStatus] = useState('');
  const [result, setResult] = useState('');
  const [reviewResult, setReviewResult] = useState('');
  const [status, setStatus] = useState({ text: '', error: false });
  const [busy, setBusy] = useState<Purpose | null>(null);

  const shown = draft ?? props.settings;
  const edit = (change: Partial<Settings>) =>
    setDraft((current) => ({ ...(current ?? props.settings), ...change }));
  const say = (text: string, error = false) => setStatus({ text, error });
  /** The settings to use now, stored first when they were edited here. */
  const save = () => {
    if (!draft) {
      return props.settings;
    }
    props.saveSettings(draft);
    return draft;
  };

  async function run(purpose: Purpose) {
    const target = purpose === 'review' ? result.trim() : note.value.trim();
    if (!target) {
      return say(
        purpose === 'review'
          ? '먼저 작성/압축 결과를 만들어줘'
          : '압축할 유저노트 내용을 먼저 입력해줘',
        true,
      );
    }
    const settings = save();
    const prompt =
      purpose === 'review'
        ? buildReviewPrompt(target)
        : buildPrompt(target, settings.additionalCompressionPrompt, settings.compressionLevel);
    setBusy(purpose);
    say(
      purpose === 'review'
        ? '선택한 검토 모델이 프롬프트 구조를 분석하는 중…'
        : `AI가 ${LEVEL_LABELS[settings.compressionLevel]} 단계로 압축하는 중…`,
    );
    try {
      const { text, cutOff } = await generate(props.ai, prompt, settings, purpose);
      const answer = cleanupOutput(text);
      if (purpose === 'review') {
        setReviewResult(answer);
        if (cutOff) {
          say('검토가 모델의 출력 한도에 걸려 중간에 잘림. 잘린 데까지만 아래에 표시함.', true);
        } else {
          say('검토 완료. 분석 결과를 아래에 표시함.');
        }
      } else {
        setResult(answer);
        if (cutOff) {
          say(
            '결과가 모델의 출력 한도에 걸려 중간에 잘림. 유저노트를 교체하면 원본의 뒷부분을 잃을 수 있음.',
            true,
          );
        } else {
          say('완료됨. 결과를 확인한 뒤 유저노트에 적용하면 됨.');
        }
      }
    } catch (error) {
      say(error instanceof Error ? error.message : String(error), true);
    } finally {
      setBusy(null);
    }
  }

  function apply(mode: 'append' | 'replace') {
    if (!result.trim()) {
      return say('적용할 결과가 없음', true);
    }
    const next = applyToNote(note.value, result, mode);
    if (note.maxLength !== undefined && next.length > note.maxLength) {
      return say(
        `유저노트 길이 제한(${formatCount(note.maxLength)}자)을 넘어서 적용하지 않음 (${formatCount(next.length)}자)`,
        true,
      );
    }
    note.set(next);
    say(
      mode === 'append'
        ? '유저노트 아래에 추가함. 저장은 직접 눌러줘.'
        : '유저노트를 교체함. 저장은 직접 눌러줘.',
    );
  }

  function copy(text: string, done?: () => void) {
    const copyText = findCopy();
    if (!copyText) {
      return say('클립보드를 찾지 못함', true);
    }
    copyText(text);
    if (done) {
      done();
    }
  }

  if (!props.open) {
    return null;
  }
  const level = shown.compressionLevel;

  return (
    <View gap={8} pb={14}>
      <View row justify="between" items="center">
        <Typo size="xs" fontColor="mutedForeground" flex={1}>
          위 유저노트 내용을 원본 프롬프트로 사용합니다.
        </Typo>
        <Button
          label="⚙ 설정"
          variant="outline"
          size="small"
          onPress={() => setSettingsOpen(!settingsOpen)}
        />
      </View>
      {settingsOpen ? (
        <SettingsPanel
          draft={shown}
          edit={edit}
          ai={props.ai}
          status={settingsStatus}
          onSave={() => {
            save();
            setSettingsStatus('설정 저장 완료');
          }}
          onFold={() => setSettingsOpen(false)}
        />
      ) : null}
      {settingsOpen ? <Divider /> : null}
      <SelectRow
        label="압축 강도"
        value={level}
        options={LEVEL_OPTIONS}
        onChange={(value) => edit({ compressionLevel: value })}
      />
      <Help text={`선택한 ${LEVEL_LABELS[level]} 단계로 압축합니다.`} />
      <Buttons>
        <Button
          label={busy === 'generate' ? '압축 중…' : modeButtonText(level)}
          size="small"
          disabled={busy !== null}
          onPress={() => void run('generate')}
        />
      </Buttons>
      <AreaRow
        label="작성/압축 결과"
        value={result}
        minHeight={180}
        placeholder={`${LEVEL_LABELS[level]} 단계 압축 결과`}
        onChange={setResult}
      />
      <Stats left={`${formatCount(result.length)}자`} right={ratioText(note.value, result)} />
      <Buttons>
        <Button
          label="유저노트 아래에 추가"
          variant="outline"
          size="small"
          onPress={() => apply('append')}
        />
        <Button
          label="유저노트 교체"
          variant="outline"
          size="small"
          onPress={() => apply('replace')}
        />
        <Button
          label="복사"
          variant="outline"
          size="small"
          onPress={() =>
            result.trim() ? copy(result, () => say('결과 복사됨')) : say('복사할 결과가 없음', true)
          }
        />
        <Button
          label={busy === 'review' ? '검토 중…' : '🔎 결과 검토'}
          size="small"
          disabled={busy !== null}
          onPress={() => void run('review')}
        />
      </Buttons>
      <Help text={status.text} error={status.error} />
      {reviewResult ? (
        <Fragment>
          <Divider />
          <Help text="선택한 검토 모델이 2차 지침으로 한글화·우선순위·충돌/반영 방식을 분석한 결과입니다." />
          <AreaRow
            label="검토 결과"
            value={reviewResult}
            minHeight={240}
            placeholder="검토 결과가 여기에 표시됩니다."
            onChange={setReviewResult}
          />
          <Buttons>
            <Button
              label="검토 결과 복사"
              variant="outline"
              size="small"
              onPress={() => copy(reviewResult)}
            />
          </Buttons>
        </Fragment>
      ) : null}
    </View>
  );
}

/** What shows in place of the tools while there are no settings to use them with. */
function NoSettings(props: { unreadable: boolean; onRetry: () => void }) {
  const { Button, View } = crack();
  return (
    <View gap={8} pb={14}>
      {props.unreadable ? (
        <Fragment>
          <Help text="저장된 설정을 읽지 못해 AI를 사용할 수 없음." error />
          <Buttons>
            <Button label="다시 읽기" variant="outline" size="small" onPress={props.onRetry} />
          </Buttons>
        </Fragment>
      ) : (
        <Help text="저장된 설정을 불러오는 중…" />
      )}
    </View>
  );
}

/** A box under the note that shows its title until pressed, and the AI tools while open. */
export function UserNoteAiPanel(props: PanelProps) {
  const { store } = props;
  const { Pressable, Typo, View } = crack();
  const [open, setOpen] = useState(false);
  const settings = useSyncExternalStore(store.onChange, store.current);

  let body: Node = null;
  if (typeof settings !== 'string') {
    body = (
      <Tools
        open={open}
        settings={settings}
        saveSettings={store.save}
        ai={props.ai}
        note={props.note}
      />
    );
  } else if (open) {
    body = <NoSettings unreadable={settings === 'unreadable'} onRetry={store.retry} />;
  }

  return (
    <View border rounded={12} ph={12}>
      <Pressable
        row
        items="center"
        justify="between"
        pv={10}
        pressedEffect
        accessibilityRole="button"
        accessibilityLabel={TITLE}
        accessibilityState={{ expanded: open }}
        onPress={() => setOpen(!open)}
      >
        <Typo size="sm" weight="semibold" leading="none">
          {TITLE}
        </Typo>
        <Chevron up={open} />
      </Pressable>
      {body}
    </View>
  );
}
