// The screen that saves a chat: what to save and how the file looks, then the save's progress and
// what came of it. The choices and their texts are the userscript's.
import type { ScreenChat } from '../../lib/chat-screen.ts';
import { crack } from '../../lib/crack.ts';
import { ItemRow, LinkRow, Note, NumberRow, Section, SelectRow, TextRow } from '../../lib/kit.tsx';
import type { Option } from '../../lib/kit.tsx';
import { Fragment, h, native, useState, useSyncExternalStore } from '../../lib/react.ts';
import { ScreenPage } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import type { SettingsStore } from '../../lib/settings.ts';
import type { Save, Saves } from './saves.ts';
import { COLOR_LABELS, colorsOf, isColor, PRESETS } from './settings.ts';
import type { Settings } from './settings.ts';
import type { Range } from './timeline.ts';
import { MEMORY_LABELS } from './write.ts';
import type { SaveRequest } from './write.ts';

export const TITLE = 'C4 · Crack Chat arChiving Cabinet';

type Edit = (change: Partial<Settings>) => void;

const SCOPES: Array<Option<Range['scope']>> = [
  ['전체 대화', 'all'],
  ['최근 대화', 'recent'],
  ['처음부터 구간 지정', 'range'],
  ['최근부터 구간 지정', 'lastRange'],
];

const SCOPE_HINTS: Record<Range['scope'], string> = {
  all: '도입부부터 마지막 메시지까지 저장합니다.',
  recent: '답변까지 완료된 최근 턴을 저장합니다.',
  range: '도입부는 0턴, 첫 답변까지가 1턴입니다. 입력 없이 이어진 답변도 한 턴씩 셉니다.',
  lastRange: '최근 완료된 턴이 1턴입니다. 저장본은 시간순으로 정렬합니다.',
};

const COMMANDS: Array<[label: string, key: 'shortcut' | 'bang' | 'ooc']> = [
  ['단축어', 'shortcut'],
  ['!명령어', 'bang'],
  ['OOC', 'ooc'],
];

const COMMAND_OPTIONS: Array<Option<Settings['commands']['shortcut']>> = [
  ['이름만', 'name'],
  ['내용까지', 'full'],
  ['모두 숨김', 'off'],
];

const PRESET_OPTIONS: Array<Option<Settings['preset']>> = [
  ['크랙', 'crack'],
  ['세피아', 'paper'],
  ['미드나이트', 'ocean'],
  ['포레스트', 'forest'],
  ['라일락', 'lilac'],
  ['직접 설정', 'custom'],
];

const FONT_OPTIONS: Array<Option<Settings['font']>> = [
  ['기본 고딕', 'sans'],
  ['마루부리', 'maru'],
  ['KoPub 바탕', 'kopub'],
  ['나눔명조', 'nanum'],
  ['기본 명조체', 'serif'],
  ['고정폭', 'mono'],
];

const CHUNKS: ReadonlyArray<Settings['chunk']> = [0, 10, 25, 50, 100, 200];

/** A few lines in the archive's colors. */
function Preview({ settings }: { settings: Settings }) {
  const { Typo, View } = crack();
  const [background, body, narration, accent, bubble] = colorsOf(settings);
  return (
    <View rounded={12} p={14} gap={8} border style={{ backgroundColor: background }}>
      <Typo size="xs" style={{ color: narration }}>
        창밖으로 비가 내리기 시작했다.
      </Typo>
      <Typo size="sm" weight="bold" style={{ color: accent }}>
        이름
      </Typo>
      <Typo size="sm" style={{ color: body }}>
        “오늘은 조금 늦었네요.”
      </Typo>
      <View
        rounded={12}
        ph={12}
        pv={8}
        style={{
          backgroundColor: bubble,
          alignSelf: settings.view === 'chat' ? 'flex-end' : 'stretch',
        }}
      >
        <Typo size="sm" style={{ color: body }}>
          우산을 접으며 웃었다.
        </Typo>
      </View>
    </View>
  );
}

/** The boxes for the user's own colors of the current theme. A color counts once it is whole. */
function CustomColors({ settings, edit }: { settings: Settings; edit: Edit }) {
  const { theme, palette } = settings;
  const colors = colorsOf(settings);
  return (
    <Fragment>
      {COLOR_LABELS.map((label, index) => (
        <TextRow
          key={`${theme}-${label}`}
          label={label}
          value={colors[index]}
          placeholder="#RRGGBB"
          onChange={(color) => {
            if (isColor(color)) {
              const next = colors.map((each, at) => (at === index ? color.toLowerCase() : each));
              edit({ palette: { ...palette, [theme]: next } });
            }
          }}
        />
      ))}
    </Fragment>
  );
}

function CommandRows({ settings, edit }: { settings: Settings; edit: Edit }) {
  const { Switch } = crack();
  const { commands } = settings;
  return (
    <Fragment>
      {COMMANDS.map(([label, key]) => (
        <SelectRow
          key={key}
          label={label}
          value={commands[key]}
          options={COMMAND_OPTIONS}
          onChange={(value) => edit({ commands: { ...commands, [key]: value } })}
        />
      ))}
      <Switch
        label="줄바꿈 뒤 내용도 함께 접기"
        value={commands.paragraph}
        onValueChange={(paragraph) => edit({ commands: { ...commands, paragraph } })}
      />
      <Note text="저장한 파일에서 이름을 누르면 내용을 펼치거나 접을 수 있습니다. 숨긴 원문도 파일에는 남습니다." />
    </Fragment>
  );
}

function LookRows({ settings, edit }: { settings: Settings; edit: Edit }) {
  const { Switch } = crack();
  return (
    <Fragment>
      <SelectRow
        label="채팅방 형식"
        value={settings.view}
        options={[
          ['대화형', 'chat'],
          ['소설형', 'novel'],
        ]}
        onChange={(view) => edit({ view })}
      />
      <SelectRow
        label="밝기"
        value={settings.theme}
        options={[
          ['다크 모드', 'dark'],
          ['라이트 모드', 'light'],
        ]}
        onChange={(theme) => edit({ theme })}
      />
      <SelectRow
        label="테마"
        value={settings.preset}
        options={PRESET_OPTIONS}
        onChange={(preset) =>
          edit(
            // The user's own colors start as those they had.
            preset === 'custom' && !settings.palette[settings.theme]
              ? {
                  preset,
                  palette: { ...settings.palette, [settings.theme]: colorsOf(settings) },
                }
              : { preset },
          )
        }
      />
      {settings.preset === 'custom' ? <CustomColors settings={settings} edit={edit} /> : null}
      <Preview settings={settings} />
      <SelectRow
        label="본문 글꼴"
        value={settings.font}
        options={FONT_OPTIONS}
        onChange={(font) => edit({ font })}
      />
      <Switch
        label="코드블록 보이기"
        value={settings.showCode}
        onValueChange={(showCode) => edit({ showCode })}
      />
      <SelectRow
        label="최초 챕터 구성"
        value={String(settings.chunk)}
        options={CHUNKS.map((chunk) => [
          chunk ? `${chunk}턴씩 나누기` : '한 챕터에 모두 저장',
          String(chunk),
        ])}
        onChange={(value) => edit({ chunk: CHUNKS.find((chunk) => String(chunk) === value) ?? 0 })}
      />
    </Fragment>
  );
}

function SaveForm(props: {
  chat: ScreenChat;
  settings: Settings;
  edit: Edit;
  problem?: string;
  onStart(request: SaveRequest): void;
}) {
  const { Button, Switch } = crack();
  const { chat, settings, edit } = props;
  const [scope, setScope] = useState<Range['scope']>('all');
  const [count, setCount] = useState(50);
  const [start, setStart] = useState(1);
  const [end, setEnd] = useState(10);
  const [fileName, setFileName] = useState('');
  const [open, setOpen] = useState<'commands' | 'look' | null>(null);
  const [problem, setProblem] = useState(props.problem);
  const ranged = scope === 'range' || scope === 'lastRange';
  const kinds = (['long', 'short', 'note'] as const).filter(
    (kind) => kind !== 'short' || chat.kind === 'episode',
  );

  const begin = () => {
    native().Keyboard.dismiss();
    const first = scope === 'lastRange' ? Math.max(1, start) : start;
    if (ranged && end < first) {
      setProblem('끝 턴은 첫 턴보다 작을 수 없습니다.');
      return;
    }
    const range: Range =
      scope === 'all'
        ? { scope }
        : scope === 'recent'
          ? { scope, count }
          : { scope, start: first, end };
    props.onStart({ chat, range, fileName: fileName.trim(), settings });
  };

  return (
    <Fragment>
      <Section title="저장 범위">
        <SelectRow
          label="범위"
          value={scope}
          options={SCOPES}
          onChange={(value) => setScope(value)}
        />
        {scope === 'recent' ? (
          <NumberRow label="최근 턴 수" value={count} min={1} onChange={setCount} />
        ) : null}
        {ranged ? (
          <Fragment>
            <NumberRow
              label="첫 턴"
              value={scope === 'lastRange' ? Math.max(1, start) : start}
              min={scope === 'range' ? 0 : 1}
              onChange={setStart}
            />
            <NumberRow label="끝 턴" value={end} min={0} onChange={setEnd} />
          </Fragment>
        ) : null}
        <Note text={SCOPE_HINTS[scope]} />
      </Section>
      <Section title="포함할 내용">
        <SelectRow
          label="이미지"
          desc={
            settings.embed
              ? '이미지를 HTML에 넣어 오프라인에서도 볼 수 있습니다.'
              : '본문에 주소를 남기고 모아보기에서 원본을 불러옵니다.'
          }
          value={settings.embed ? 'yes' : 'no'}
          options={[
            ['함께 저장', 'yes'],
            ['주소만 저장', 'no'],
          ]}
          onChange={(value) => edit({ embed: value === 'yes' })}
        />
        {kinds.map((kind) => (
          <Switch
            key={kind}
            label={MEMORY_LABELS[kind]}
            value={settings[kind]}
            onValueChange={(value) => edit({ [kind]: value })}
          />
        ))}
        {scope === 'all' ? null : <Note text="기억과 노트는 방 전체 기준입니다." />}
      </Section>
      <Section title="저장한 파일의 모습">
        <SelectRow
          label="대화 보기 방식"
          desc={
            settings.readMode === 'paged'
              ? '챕터 안에서 메시지 약 100개씩 넘겨 읽습니다.'
              : '챕터가 바뀌어도 끝까지 스크롤로 읽습니다.'
          }
          value={settings.readMode}
          options={[
            ['이어 보기', 'scroll'],
            ['나눠 보기', 'paged'],
          ]}
          onChange={(readMode) => edit({ readMode })}
        />
        <LinkRow
          label="단축어 · !명령어 · OOC"
          expanded={open === 'commands'}
          onPress={() => setOpen(open === 'commands' ? null : 'commands')}
        />
        {open === 'commands' ? <CommandRows settings={settings} edit={edit} /> : null}
        <LinkRow
          label="화면 구성과 테마"
          desc={`${settings.view === 'novel' ? '소설형' : '대화형'} · ${settings.preset === 'custom' ? '직접 설정' : PRESETS[settings.preset].label}`}
          expanded={open === 'look'}
          onPress={() => setOpen(open === 'look' ? null : 'look')}
        />
        {open === 'look' ? <LookRows settings={settings} edit={edit} /> : null}
      </Section>
      <Section title="파일">
        <TextRow
          label="파일 이름"
          value={fileName}
          placeholder="채팅방 이름과 날짜로 자동 생성"
          onChange={setFileName}
        />
        {problem ? <Note text={problem} tone="error" /> : null}
        <Button label="HTML 저장" fullWidth onPress={begin} />
        <Note text="기기의 Download 폴더에 저장됩니다. 파일은 암호화되지 않으며, 저장한 파일은 웹 브라우저에서 읽고 편집할 수 있습니다." />
      </Section>
    </Fragment>
  );
}

/** A save that runs, is delivered, or has ended with a file. */
function SaveStatus(props: {
  save: Exclude<Save, { state: 'failed' }>;
  saves: Saves;
  onDiscard: () => void;
  onKeep: () => void;
  onRetry?: () => void;
}) {
  const { Button, Progress, View } = crack();
  const { save, saves, onDiscard, onKeep, onRetry } = props;
  if (save.state === 'running') {
    return (
      <Section title={save.step}>
        {save.portion === undefined ? null : <Progress value={save.portion * 100} />}
        {save.detail ? <Note text={save.detail} /> : null}
        <Note text="이 화면을 닫아도 작업은 이어집니다." />
        <Button label="중단" variant="outline" fullWidth onPress={onDiscard} />
      </Section>
    );
  }
  if (save.state === 'delivering') {
    return (
      <Section title="파일 저장 중">
        <Note text="이 화면을 닫아도 작업은 이어집니다." />
      </Section>
    );
  }
  const saved = save.state === 'saved';
  return (
    <Section title={saved ? '저장 완료' : '일부 항목을 받지 못했습니다'}>
      {saved ? <Note text={save.file.place} tone="ok" /> : null}
      <View gap={4}>
        {save.summary.map(([label, value]) => (
          <ItemRow key={label} label={label} desc={value} />
        ))}
      </View>
      {saved ? (
        <Fragment>
          <Button label="열기" fullWidth onPress={() => saves.open(save.file)} />
          <Button label="공유" variant="outline" fullWidth onPress={() => saves.share(save.file)} />
          <Button label="설정으로" variant="outline" fullWidth onPress={onDiscard} />
        </Fragment>
      ) : (
        <Fragment>
          {save.warnings.map((warning) => (
            <Note key={warning} text={warning} tone="error" />
          ))}
          <Button label="받은 항목만 저장" fullWidth onPress={onKeep} />
          <Button
            label={onRetry ? '다시 시도' : '설정으로'}
            variant="outline"
            fullWidth
            onPress={onRetry ?? onDiscard}
          />
        </Fragment>
      )}
    </Section>
  );
}

export function ArchiveScreen(props: {
  chat: ScreenChat;
  saves: Saves;
  settings: SettingsStore<Settings>;
  navigation: Navigation;
}) {
  const { chat, saves } = props;
  const settings = useSyncExternalStore(props.settings.subscribe, props.settings.get);
  const save = useSyncExternalStore(saves.subscribe, () => saves.get(chat.chatId));
  // The request to make again. A screen opened anew does not know it.
  const [last, setLast] = useState<SaveRequest | null>(null);
  const start = (request: SaveRequest) => {
    setLast(request);
    saves.start(request);
  };
  return (
    <ScreenPage title={TITLE} navigation={props.navigation}>
      {save && save.state !== 'failed' ? (
        <SaveStatus
          save={save}
          saves={saves}
          onDiscard={() => saves.discard(chat.chatId)}
          onKeep={() => saves.keep(chat.chatId)}
          onRetry={last ? () => start(last) : undefined}
        />
      ) : (
        <SaveForm
          chat={chat}
          settings={settings}
          edit={(change) => props.settings.change((current) => ({ ...current, ...change }))}
          problem={save?.message}
          onStart={start}
        />
      )}
    </ScreenPage>
  );
}
