// 로어 추출/변환: where, when, and what the injector extracts from a chat, and the button that does it now.
import type { App } from '../../app.ts';
import type { ExtractTopic } from '../../defaults.ts';
import { CHUNK_CHARS, convertReportLine, wikiText } from '../../lore/convert.ts';
import type { Conversion, ConvertReport, ConvertSource } from '../../lore/convert.ts';
import type { StoryWiki } from '../../../../lib/story-wiki.ts';
import type { BatchOptions, BatchReport, ExtractProgress } from '../../lore/extract.ts';
import { listPacks } from '../../lore/library.ts';
import { chatKeyOf } from '../../types.ts';
import type { ChatRef } from '../../types.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { Fields, note, number, toggle } from '../fields.tsx';
import type { Field, FieldSection } from '../fields.tsx';
import { crack } from '../../../../lib/crack.ts';
import { LinkRow, Note, NumberRow, Section, SelectRow, TextRow } from '../../../../lib/kit.tsx';
import type { Option } from '../../../../lib/kit.tsx';
import {
  Fragment,
  h,
  useEffect,
  useRef,
  useState,
  useSyncExternalStore,
} from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';

const TOPICS: Array<[key: ExtractTopic, label: string]> = [
  ['identityState', '인물·현재 상태'],
  ['relationships', '관계·호칭'],
  ['obligations', '약속·의무'],
  ['worldContinuity', '세계·장소·물건·능력'],
  ['majorScenes', '중요 장면'],
  ['importantLines', '기억할 대사'],
];

/** The switches for what to extract. A topic is on unless it was turned off. */
function topicFields(settingKey: 'autoExtractTopics' | 'manualExtractTopics'): Array<Field> {
  const fields: Array<Field> = TOPICS.map(([key, label]) => ({
    kind: 'toggle',
    label: `추출할 항목: ${label}`,
    get: (config) => config[settingKey][key] !== false,
    set: (config, value) => void (config[settingKey] = { ...config[settingKey], [key]: value }),
  }));
  return fields.concat(
    note(
      '기억할 대사는 나중에 다시 인용될 가능성이 뚜렷한 대사만 저장하며, 해당되는 대사가 없으면 만들지 않음.',
    ),
  );
}

function extractSections(): {
  auto: FieldSection;
  manual: FieldSection;
  rest: Array<FieldSection>;
} {
  return {
    auto: {
      title: '자동 추출',
      fields: [
        note('설정한 주기마다 최근 대화에서 선택한 항목을 로어로 저장함.'),
        toggle('자동 로어 추출', '정해진 턴마다 대화를 로어에 추가함.', 'autoExtEnabled'),
        toggle(
          '로어팩 있는 채팅만',
          '이 채팅에 켜진 로어팩이 있을 때만 자동 삽입과 자동 추출을 실행함. 새 채팅은 수동 추출로 로어팩을 만들면 시작됨.',
          'autoOnlyWithPacks',
        ),
        {
          kind: 'toggle',
          label: '자동 추출에서 중요 장면 정밀 분석',
          desc: '중요 장면을 선택한 경우 전용 API 호출을 한 번 더 실행함. 시간과 생성 API 사용량이 늘어남.',
          get: (config) => config.temporalExtractAutoEnabled,
          set: (config, value) => void (config.temporalExtractAutoEnabled = value),
        },
        ...topicFields('autoExtractTopics'),
        number('실행 주기(턴)', 'autoExtTurns'),
        number('읽을 대화(턴)', 'autoExtScanRange'),
        number('최근 제외(턴)', 'autoExtOffset'),
      ],
    },
    manual: {
      title: '수동 추출',
      fields: [
        note('버튼을 누를 때만 별도의 범위와 항목으로 최근 대화를 추출함.'),
        toggle(
          '수동 추출에서 중요 장면 정밀 분석',
          '중요 장면을 선택한 경우 일반 추출 뒤 전용 분석을 한 번 더 실행함.',
          'temporalExtractEnabled',
        ),
        ...topicFields('manualExtractTopics'),
        number('읽을 대화(턴)', 'manualExtScanRange'),
        number('최근 제외(턴)', 'manualExtOffset'),
      ],
    },
    rest: [
      {
        title: '공통 저장 방식',
        fields: [
          note('자동 추출과 수동 추출이 함께 사용하는 중복 방지와 저장 설정.'),
          toggle('기존 로어 참고', '저장된 로어를 같이 참고해 중복 저장 줄임.', 'autoExtIncludeDb'),
          toggle(
            '변경분만 저장',
            '바뀐 내용만 받아 저장해 비용과 시간을 줄임.',
            'autoExtPatchMode',
          ),
          toggle(
            '내 캐릭터 이름 함께 사용',
            '추출할 때 현재 페르소나 이름을 참고함.',
            'autoExtIncludePersona',
          ),
          toggle(
            '진행 상태 표시',
            '추출, 전체 대화 추출, 검색 준비 진행 상태를 채팅 입력창 위에 띄움. AI 응답 교정의 상태 배지 표시가 꺼져 있으면 나타나지 않음.',
            'extractStatusBadgeEnabled',
          ),
        ],
      },
      {
        title: '과거 장면 불러오기 판단',
        fields: [
          note('저장된 장면 기억 중 지금 대화에 필요한 것만 고르는 방식.'),
          toggle(
            'AI가 참고 장면 고르기',
            '관련 장면을 한 번 더 추려 정확도를 높임. 시간이 조금 더 걸릴 수 있음.',
            'temporalRecallJudgeEnabled',
          ),
          number('판단 제한 시간(ms)', 'temporalRecallJudgeTimeoutMs', { min: 1000, max: 60_000 }),
          number('검토할 장면 수', 'temporalRecallJudgeCandidateLimit', { min: 1, max: 30 }),
        ],
      },
    ],
  };
}

/** The run in progress as one line: its step and how long it has taken. */
function extractProgressLine(progress: ExtractProgress, now: number): string {
  const seconds = Math.max(0, Math.floor((now - progress.startedAt) / 1000));
  return `${progress.manual ? '' : '자동 추출: '}에리가 ${progress.step || '준비 중'} · ${seconds}초`;
}

/** The run in progress, automatic or manual. Renders again at each step, and every second while a run goes. */
function useExtractProgress(app: App): ExtractProgress | null {
  const progress = useSyncExternalStore(
    (onChange) => app.onStatus(onChange),
    () => app.extractor.progress(),
  );
  const [tick, setTick] = useState(0);
  useEffect(() => {
    if (!progress) {
      return undefined;
    }
    const timer = setTimeout(() => setTick(tick + 1), 1000);
    return () => clearTimeout(timer);
  }, [progress, tick]);
  return progress;
}

/** What a whole-chat run did, in one line. */
function batchReportLine(report: BatchReport, seconds: number): string {
  let line = `완료 (${seconds}초) · 이번 실행 ${report.attemptedBatches}개 구간 / 내용 있음 ${report.ok} / 변경 없음 ${report.empty} / 저장 ${report.entriesAdded}건`;
  if (report.failed > 0) {
    line += ` / 다시 시도 ${report.failedBatchIndexes.join(', ')}`;
  }
  if (report.embedError) {
    line += ` / 검색 준비 실패: ${report.embedError.slice(0, 60)}`;
  }
  return line;
}

/** 전체 대화 추출: the whole chat, a stretch at a time, and another try at the stretches that failed. */
function BatchExtract(props: { ui: Ui; running: boolean; onDone(): void }) {
  const { ui, running } = props;
  const { app } = ui;
  const { Button, Switch } = crack();
  const config = app.store.settings.config;
  const [status, setStatus] = useState<{ text: string; ok: boolean } | null>(null);
  const [busy, setBusy] = useState(false);
  const job = app.extractor.retryJob(chatKeyOf(ui.chat.chatId));
  const disabled = running || busy;

  async function run(question: string, options: BatchOptions) {
    if (!(await ui.confirm(question))) {
      return;
    }
    const started = Date.now();
    setBusy(true);
    setStatus(null);
    try {
      const report = await app.extractor.runBatch(ui.chat, options);
      setStatus({
        text: batchReportLine(report, Math.floor((Date.now() - started) / 1000)),
        ok: report.failed === 0,
      });
    } catch (error) {
      setStatus({ text: `실패 — ${errorMessage(error)}`, ok: false });
    }
    setBusy(false);
    props.onDone();
  }

  return (
    <Section title="전체 대화 추출">
      <Note text="긴 대화를 여러 구간으로 나눠 로어에 저장함. 모든 구간을 분석한 뒤 한 번에 저장하고, 실패한 구간만 나중에 다시 시도할 수 있음." />
      <NumberRow
        label="한 번에 읽을 턴"
        value={config.batchExtTurnsPerBatch ?? 50}
        min={1}
        onChange={(value) => ui.change((target) => void (target.batchExtTurnsPerBatch = value))}
      />
      <NumberRow
        label="겹쳐 읽을 턴"
        value={config.batchExtOverlap ?? 5}
        min={0}
        onChange={(value) => ui.change((target) => void (target.batchExtOverlap = value))}
      />
      <NumberRow
        label="재시도"
        value={config.batchExtMaxAttempts ?? 3}
        min={1}
        onChange={(value) => ui.change((target) => void (target.batchExtMaxAttempts = value))}
      />
      <Switch
        accessibilityLabel="전체 추출에서 중요 장면 정밀 분석"
        label="전체 추출에서 중요 장면 정밀 분석"
        description="중요 장면 항목을 선택한 경우 각 대화 구간마다 전용 API 호출을 추가함."
        value={config.temporalExtractBatchEnabled}
        onValueChange={(value) =>
          ui.change((target) => void (target.temporalExtractBatchEnabled = value))
        }
      />
      <Note
        text={
          job
            ? `다시 시도할 구간 ${job.failedBatchIndexes.join(', ')} / 전체 ${job.totalBatches}개 구간 · 마지막 저장 ${job.lastEntriesAdded}건`
            : '다시 시도할 실패 구간 없음'
        }
        tone={job ? 'error' : undefined}
      />
      {job ? (
        <Button
          variant="outline"
          size="default"
          fullWidth
          label="실패 구간만 다시 시도"
          disabled={disabled}
          onPress={() =>
            void run(`실패한 ${job.failedBatchIndexes.length}개 구간만 다시 추출할까요?`, {
              ...job,
              onlyBatchIndexes: job.failedBatchIndexes,
            })
          }
        />
      ) : null}
      <Button
        variant="primary"
        size="default"
        fullWidth
        label={busy ? '실행 중...' : '전체 대화에서 로어 추출'}
        disabled={disabled}
        onPress={() =>
          void run(
            '전체 대화를 여러 구간으로 나누어 추출합니다. 오래 걸릴 수 있습니다. 계속할까요?',
            {
              turnsPerBatch: config.batchExtTurnsPerBatch,
              overlap: config.batchExtOverlap,
              maxAttempts: config.batchExtMaxAttempts,
            },
          )
        }
      />
      {status ? <Note text={status.text} tone={status.ok ? 'ok' : 'error'} /> : null}
    </Section>
  );
}

/** The conversion going, or the last one. Renders again when it changes. */
const useConversion = (app: App): Conversion | null =>
  useSyncExternalStore(
    (onChange) => app.converter.onChange(onChange),
    () => app.converter.conversion(),
  );

/** Whether a conversion is going, which holds every convert button. */
const useConverting = (app: App): boolean => {
  const conversion = useConversion(app);
  return !!conversion && !conversion.outcome;
};

/** How this chat's conversion of the source goes, or went when it was the last one. Nothing otherwise. */
function ConversionNote(props: { ui: Ui; from: ConvertSource }) {
  const { ui } = props;
  const last = useConversion(ui.app);
  const conversion =
    last?.source === props.from && last.chatKey === chatKeyOf(ui.chat.chatId) ? last : null;
  const running = !!conversion && !conversion.outcome;
  const [tick, setTick] = useState(0);
  useEffect(() => {
    if (!running) {
      return undefined;
    }
    const timer = setTimeout(() => setTick(tick + 1), 1000);
    return () => clearTimeout(timer);
  }, [running, tick]);
  if (!conversion) {
    return null;
  }
  const { outcome } = conversion;
  if (!outcome) {
    const seconds = Math.max(0, Math.floor((Date.now() - conversion.startedAt) / 1000));
    return <Note text={`에리가 ${conversion.step} (${seconds}초)`} />;
  }
  if ('error' in outcome) {
    return <Note text={outcome.error} tone="error" />;
  }
  const { report } = outcome;
  const ok = report.added > 0 && !(report.embed && 'failed' in report.embed);
  return <Note text={convertReportLine(report)} tone={ok ? 'ok' : 'error'} />;
}

/** One way into 지식 변환: a field for the source when the user gives it, the pack's name, and the button that converts. */
function ConvertForm(props: {
  ui: Ui;
  from: ConvertSource;
  source?: { label: string; placeholder: string; multiline?: boolean };
  /** What to say when a field is empty. */
  missing: string;
  /** The pack's name to start with. */
  packName?: string;
  button: string;
  /** Whether there is nothing to convert yet. */
  disabled?: boolean;
  convert(source: string, packName: string): Promise<ConvertReport>;
}) {
  const { ui } = props;
  const { Button } = crack();
  const [source, setSource] = useState('');
  const [packName, setPackName] = useState(props.packName ?? '');
  const conversion = useConversion(ui.app);
  const converting = useConverting(ui.app);

  function run() {
    if ((props.source && !source.trim()) || !packName.trim()) {
      ui.alert(props.missing);
      return;
    }
    // ConversionNote shows how it ends, also on a screen opened after this one closed.
    props.convert(source.trim(), packName.trim()).catch(() => {});
  }

  return (
    <Fragment>
      {props.source ? (
        <TextRow
          label={props.source.label}
          placeholder={props.source.placeholder}
          multiline={props.source.multiline}
          value={source}
          onChange={setSource}
        />
      ) : null}
      <TextRow
        label="저장할 로어팩 이름"
        placeholder="팩 이름"
        value={packName}
        onChange={setPackName}
      />
      <Button
        variant="primary"
        size="default"
        fullWidth
        label={converting && conversion?.source === props.from ? '변환중...' : props.button}
        disabled={converting || !!props.disabled}
        onPress={run}
      />
      <ConversionNote ui={ui} from={props.from} />
    </Fragment>
  );
}

/** What reading the wiki came to. */
type WikiRead =
  | { state: 'reading'; pages: number }
  | { state: 'none' }
  | { state: 'failed'; error: string }
  | { state: 'read'; wiki: StoryWiki };

/** 위키 문서 골라 변환: the pages of the wiki of the chat's story, each with a switch, and converting the ones switched on. */
function Wiki(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const { chatId } = ui.chat;
  const { Switch } = crack();
  const [read, setRead] = useState<WikiRead>({ state: 'reading', pages: 0 });
  const [picked, setPicked] = useState<ReadonlySet<string>>(new Set());
  const converting = useConverting(app);
  useEffect(() => {
    let shown = true;
    app.wiki
      .read(
        chatId,
        (pages) => shown && setRead({ state: 'reading', pages }),
        () => !shown,
      )
      .then(
        (wiki) => shown && setRead(wiki ? { state: 'read', wiki } : { state: 'none' }),
        (error: unknown) => shown && setRead({ state: 'failed', error: errorMessage(error) }),
      );
    return () => {
      shown = false;
    };
  }, []);
  if (read.state !== 'read') {
    return (
      <Section>
        {read.state === 'reading' ? (
          <Note text={`위키 읽는 중 · 문서 ${read.pages}개 읽음`} />
        ) : read.state === 'none' ? (
          <Note text="이 스토리에는 위키가 없음." />
        ) : (
          <Note text={`위키를 읽지 못함: ${read.error}`} tone="error" />
        )}
        <ConversionNote ui={ui} from="wikiImport" />
      </Section>
    );
  }
  const { story, unread } = read.wiki;
  const pages = read.wiki.pages.filter((page) => wikiText([page]));
  const chosen = pages.filter((page) => picked.has(page.id));
  const text = wikiText(chosen);
  return (
    <Fragment>
      <Section>
        <Note text="고른 문서를 AI로 로어로 바꿔 로어팩에 저장하고 이 채팅에서 켬. 스포일러로 가려진 내용과 그림은 제외하며, 한 구간이라도 실패하면 아무것도 저장하지 않음." />
        {unread ? <Note text={`문서 ${unread}개는 읽지 못해 목록에 없음.`} tone="error" /> : null}
        {chosen.length ? (
          <Note
            text={`고른 문서 ${text.length.toLocaleString()}자 · 생성 API ${Math.ceil(text.length / CHUNK_CHARS)}번 이상 호출`}
          />
        ) : null}
        <ConvertForm
          ui={ui}
          from="wikiImport"
          packName={`${story.name} 위키`}
          missing="저장할 로어팩 이름을 입력해 주세요."
          button={chosen.length ? `문서 ${chosen.length}개 변환` : '변환할 문서를 고르세요'}
          disabled={!chosen.length}
          convert={(_source, packName) => app.converter.fromWiki(text, packName, chatKeyOf(chatId))}
        />
      </Section>
      <Section title="문서">
        {pages.length ? null : <Note text="위키에 변환할 글이 없음." />}
        {pages.length > 1 ? (
          <Switch
            accessibilityLabel="모두 고르기"
            label="모두 고르기"
            disabled={converting}
            value={chosen.length === pages.length}
            onValueChange={(on) => setPicked(new Set(on ? pages.map((page) => page.id) : []))}
          />
        ) : null}
        {pages.map((page) => {
          const title = page.title.trim() || '제목 없음';
          return (
            <Switch
              key={page.id}
              accessibilityLabel={title}
              label={title}
              description={`${wikiText([page]).length.toLocaleString()}자`}
              disabled={converting}
              value={picked.has(page.id)}
              onValueChange={(on) => {
                const next = new Set(picked);
                if (on) {
                  next.add(page.id);
                } else {
                  next.delete(page.id);
                }
                setPicked(next);
              }}
            />
          );
        })}
      </Section>
    </Fragment>
  );
}

const wikiScreen: Screen = { title: '위키 문서 골라 변환', body: Wiki };

/** 지식 변환: a web page, the wiki of the chat's story when it has one, or pasted text, turned into a new lore pack that goes on for this chat. */
function Convert(props: { ui: Ui; onDone(): void }) {
  const { ui } = props;
  const { app } = ui;
  const chatKey = chatKeyOf(ui.chat.chatId);
  const converting = useConverting(app);
  const wasConverting = useRef(converting);
  const [hasWiki, setHasWiki] = useState(false);
  useEffect(() => {
    let shown = true;
    app.wiki.has(ui.chat.chatId).then(
      (has) => shown && setHasWiki(has),
      // A wiki that cannot be asked about is not offered.
      () => {},
    );
    return () => {
      shown = false;
    };
  }, []);
  useEffect(() => {
    if (wasConverting.current && !converting) {
      props.onDone();
    }
    wasConverting.current = converting;
  }, [converting]);
  return (
    <Fragment>
      <Section title="지식 변환 (URL/텍스트 → 로어)">
        <Note text="웹 페이지나 설정, 소설 텍스트를 AI로 로어로 바꿔 새 로어팩에 저장하고 이 채팅에서 켬. 3,000자마다 생성 API를 한 번 이상 호출하며, 한 구간이라도 실패하면 아무것도 저장하지 않음." />
        <ConvertForm
          ui={ui}
          from="urlImport"
          source={{
            label: 'URL',
            placeholder: 'URL 입력',
          }}
          missing="URL과 저장할 로어팩 이름을 입력해 주세요."
          button="URL 변환"
          convert={(url, packName) => app.converter.fromUrl(url, packName, chatKey)}
        />
      </Section>
      {hasWiki ? (
        <Section title="스토리 위키 → 로어 팩">
          <LinkRow
            label={wikiScreen.title}
            desc="이 스토리의 위키에서 고른 문서를 로어로 바꿈."
            onPress={() => ui.open(wikiScreen)}
          />
          <ConversionNote ui={ui} from="wikiImport" />
        </Section>
      ) : null}
      <Section title="텍스트 → 로어 팩">
        <ConvertForm
          ui={ui}
          from="textImport"
          source={{
            label: '변환할 텍스트',
            placeholder: '설정, 소설 텍스트 등',
            multiline: true,
          }}
          missing="변환할 텍스트와 저장할 로어팩 이름을 입력해 주세요."
          button="텍스트 변환"
          convert={(text, packName) => app.converter.fromText(text, packName, chatKey)}
        />
      </Section>
    </Fragment>
  );
}

/**
 * The screen. The pack this chat's extraction writes to comes first, since automatic and manual
 * extraction both save there: a dropdown of the existing packs, with a name field under it while
 * a new pack is being named. The button under 수동 추출 extracts now.
 */
function Extract(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const { Button } = crack();
  const sections = extractSections();
  const chat = ui.chat;
  const chatKey = chatKeyOf(chat.chatId);
  const title = () => app.chat.title(chat.chatId);
  const [packs, setPacks] = useState(() => listPacks(app.store));
  // The chat's pack, null until it is read. A new pack's name is no pack until an extraction makes it.
  const [packName, setPackName] = useState<string | null>(null);
  // Whether the name field shows, what is typed there, and whether choosing 새 로어팩 만들기 opened
  // it, which focuses it.
  const [naming, setNaming] = useState(false);
  const [typed, setTyped] = useState('');
  const [chosen, setChosen] = useState(false);
  const [defaultName, setDefaultName] = useState('');
  const [status, setStatus] = useState<{ text: string; ok: boolean } | null>(null);
  const [busy, setBusy] = useState(false);
  const progress = useExtractProgress(app);
  // A run the app started also holds the button: a second run would be refused.
  const running = busy || !!progress;
  const isPack = (name: string, list = packs) => list.some((pack) => pack.name === name);

  useEffect(() => {
    let shown = true;
    // Naming the pack after the chat reads the chat's title, which takes a moment.
    Promise.all([app.state.autoExtPack(chatKey, title), app.state.defaultPackName(chatKey, title)])
      .then(([name, newName]) => {
        if (!shown) {
          return;
        }
        setPackName(name);
        setDefaultName(newName);
        setTyped(name);
        setNaming(!isPack(name));
      })
      .catch(() => shown && setPackName(''));
    return () => {
      shown = false;
    };
  }, []);

  /** After a run: one that made the new pack lists it in the dropdown, and the next new one is numbered past it. */
  async function reloadPacks() {
    const list = listPacks(app.store);
    setPacks(list);
    if (packName && isPack(packName, list)) {
      setNaming(false);
    }
    setDefaultName(await app.state.defaultPackName(chatKey, title));
  }

  async function run(target: ChatRef) {
    if (!(await ui.confirm('설정한 범위의 최근 대화에서 로어를 추출할까요?'))) {
      return;
    }
    const started = Date.now();
    const seconds = () => Math.floor((Date.now() - started) / 1000);
    setBusy(true);
    setStatus(null);
    try {
      const report = await app.extractor.run(target, true);
      setStatus({
        text: `에리: 완료 (${seconds()}초)${report ? ` · ${report.message}` : ''}`,
        ok: true,
      });
    } catch (error) {
      setStatus({ text: `에리: 실패 — ${errorMessage(error)}`, ok: false });
    }
    await reloadPacks();
    setBusy(false);
  }

  function save(name: string) {
    setPackName(name);
    app.state.setAutoExtPack(chatKey, name);
  }

  // No pack is named '' (names are trimmed and never empty), so it stands for a new pack.
  const options: Array<Option> = packs.map((pack) => [
    `${pack.name} (${pack.entryCount}개)`,
    pack.name,
  ]);
  options.push(['새 로어팩 만들기', '']);

  return (
    <Fragment>
      <Section title="추출한 로어 저장">
        <Note text="이 채팅에서 자동 추출과 수동 추출이 모두 이 로어팩에 저장함." />
        {packName === null ? null : (
          <Fragment>
            <SelectRow
              label="저장할 로어팩"
              value={naming ? '' : packName}
              options={options}
              onChange={(value) => {
                if (value) {
                  save(value);
                  setNaming(false);
                  return;
                }
                setTyped(defaultName);
                save(defaultName);
                setChosen(true);
                setNaming(true);
              }}
            />
            {naming ? (
              <Fragment>
                <TextRow
                  label="새 로어팩 이름"
                  value={typed}
                  placeholder="로어팩 이름"
                  // Only a field opened by choosing 새 로어팩 만들기 takes focus; one shown as the screen opens does not.
                  autoFocus={chosen}
                  onChange={(value) => {
                    setTyped(value);
                    // Emptying the field on the way to a new name keeps the last name until one is typed.
                    const name = value.trim();
                    if (name) {
                      save(name);
                    }
                  }}
                />
                <Note
                  text={
                    isPack(packName)
                      ? `이미 있는 로어팩 '${packName}'에 추가함.`
                      : `첫 추출 때 '${packName}' 로어팩을 만듦.`
                  }
                />
              </Fragment>
            ) : null}
          </Fragment>
        )}
      </Section>
      <Fields ui={ui} sections={[sections.auto, sections.manual]} />
      <Section title="지금 추출">
        <Button
          variant="primary"
          size="default"
          fullWidth
          label={
            running
              ? '에리가 추출 중...'
              : packName
                ? `'${packName}'에 로어 추출`
                : '최근 대화에서 로어 추출'
          }
          disabled={running}
          onPress={() => void run(chat)}
        />
        {progress ? (
          <Note text={extractProgressLine(progress, Date.now())} />
        ) : status ? (
          <Note text={status.text} tone={status.ok ? 'ok' : 'error'} />
        ) : null}
      </Section>
      <BatchExtract ui={ui} running={running} onDone={() => void reloadPacks()} />
      <Convert ui={ui} onDone={() => void reloadPacks()} />
      <Fields ui={ui} sections={sections.rest} />
    </Fragment>
  );
}

export const extractScreen: Screen = { title: '로어 추출/변환', body: Extract };
