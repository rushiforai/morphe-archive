// The runs in which a model called tools, as the settings screens show them: a row for each run the
// plugin keeps in memory, and a run as a timeline of what the model said and did.
import { crack, crackIcon } from '../../lib/crack.ts';
import type { Color } from '../../lib/crack.ts';
import { ButtonRow, Note, Spinner } from '../../lib/kit.tsx';
import { Fragment, h, useState } from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';
import { errorMessage } from '../../lib/util.ts';
import type { AgentTranscript } from './agent.ts';
import type { RegisteredFeature } from './features.ts';
import {
  askerName,
  RUN_STATUS,
  runCounts,
  runDay,
  runHeadline,
  runStatus,
  runSteps,
  runTime,
  valueLine,
} from './summary.ts';
import type { RunStep, RunStatus } from './summary.ts';

/** How much of a long text shows before the user asks for all of it, in UTF-16 units. */
const SHOWN = 600;

const CheckIcon = crackIcon('checkStroke');
const CancelIcon = crackIcon('cancelStroke');
const WarningIcon = crackIcon('warningCircleFill');
const DownIcon = crackIcon('arrowShortDownStroke');
const UpIcon = crackIcon('arrowShortUpStroke');

/** The width of a mark's column, and the height of the line of text it stands beside. */
const MARK = 20;
const MARK_LINE = 21;
/** The screen's side padding and the gap after a mark, as in Crack's lists. */
const SIDE = 20;
const GAP = 12;

/** What stands before a row or a step: how it went, or a dot for what cannot fail. */
function Mark(props: { status?: RunStatus }) {
  const { ThemedIcon, View } = crack();
  const icon = (): Node => {
    switch (props.status) {
      case 'running':
        return <Spinner />;
      case 'done':
        return ThemedIcon ? <ThemedIcon icon={CheckIcon} color="green" size={16} /> : null;
      case 'failed':
        return ThemedIcon ? <ThemedIcon icon={WarningIcon} color="destructive" size={16} /> : null;
      case 'cancelled':
        return ThemedIcon ? <ThemedIcon icon={CancelIcon} color="lineGray2" size={16} /> : null;
      case undefined:
        return <View width={7} height={7} rounded={4} bg="lineGray2" />;
    }
  };
  return (
    <View width={MARK} height={MARK_LINE} items="center" justify="center">
      {icon()}
    </View>
  );
}

/** A line under a title, cut at the end of the screen. */
function Line(props: { text: string; color?: Color; lines?: number }) {
  const { Typo } = crack();
  return (
    <Typo size="xs" fontColor={props.color || 'mutedForeground'} numberOfLines={props.lines || 1}>
      {props.text}
    </Typo>
  );
}

function RunRow(props: { run: AgentTranscript; name: string; onPress: () => void }) {
  const { run } = props;
  const { Pressable, Typo, View } = crack();
  const status = runStatus(run);
  return (
    <Pressable
      row
      gap={GAP}
      ph={SIDE}
      pv={12}
      pressedEffect
      accessibilityRole="button"
      accessibilityLabel={runHeadline(run)}
      onPress={props.onPress}
    >
      <Mark status={status} />
      <View flex>
        <View row items="center" gap={8}>
          <Typo
            flex={1}
            size="sm"
            weight="medium"
            fontColor={status === 'failed' ? 'destructive' : 'primary'}
            numberOfLines={1}
          >
            {runHeadline(run)}
          </Typo>
          <Note text={runTime(run)} />
        </View>
        <Line text={props.name} color="lineGray1" />
        <Line text={[runCounts(run), run.model].filter(Boolean).join(' · ')} />
      </View>
    </Pressable>
  );
}

/** The runs by day, newest first, each opening its timeline. */
export function RunsContent(props: {
  runs: ReadonlyArray<AgentTranscript>;
  features: ReadonlyArray<RegisteredFeature>;
  open: (id: number) => void;
}) {
  const { Typo, View } = crack();
  const days: Array<{ day: string; runs: Array<AgentTranscript> }> = [];
  for (const run of [...props.runs].reverse()) {
    const day = runDay(run);
    const last = days[days.length - 1] as (typeof days)[number] | undefined;
    if (last?.day === day) {
      last.runs.push(run);
    } else {
      days.push({ day, runs: [run] });
    }
  }
  return (
    <Fragment>
      {days.length ? null : (
        <View ph={40} pt={160} gap={4} items="center">
          <Typo size="lg" weight="semibold">
            아직 실행 없음
          </Typo>
          <Typo size="sm" fontColor="mutedForeground" style={{ textAlign: 'center' }}>
            AI가 도구를 부르며 답하면 그 과정이 여기 남음.
          </Typo>
        </View>
      )}
      {days.map(({ day, runs }) => (
        <View key={day}>
          <Heading text={day} />
          {runs.map((run) => (
            <RunRow
              key={run.id}
              run={run}
              name={askerName(props.features, run.feature)}
              onPress={() => props.open(run.id)}
            />
          ))}
        </View>
      ))}
      <View p={SIDE}>
        <Note text="최근 실행만 메모리에 두며, 앱을 끄면 지워짐. 채팅과 기억 내용이 들어 있을 수 있음." />
      </View>
    </Fragment>
  );
}

function Heading(props: { text: string; children?: Node }) {
  const { Typo, View } = crack();
  return (
    <View row items="center" justify="between" ph={SIDE} pt={SIDE} pb={4}>
      <Typo
        accessibilityRole="header"
        size="sm"
        weight="semibold"
        fontColor="lineGray2"
        leading="none"
      >
        {props.text}
      </Typo>
      {props.children}
    </View>
  );
}

/** A text of the transcript, cut when it is long, with the button that shows all of it. */
function LongText(props: { text: string; size?: 'xs' | 'sm'; color?: Color }) {
  const { text } = props;
  const { Button, Typo, View } = crack();
  const [whole, setWhole] = useState(false);
  const long = text.length > SHOWN;
  const shown = long && !whole ? `${text.slice(0, SHOWN).replace(/[\uD800-\uDBFF]$/, '')}…` : text;
  return (
    <View gap={8}>
      <Typo size={props.size || 'xs'} fontColor={props.color || 'primary'}>
        {shown}
      </Typo>
      {long ? (
        <ButtonRow>
          <Button
            label={whole ? '접기' : `전체 보기 (${text.length}자)`}
            variant="outline"
            size="small"
            onPress={() => setWhole(!whole)}
          />
        </ButtonRow>
      ) : null}
    </View>
  );
}

function Box(props: { title?: string; text: string; color?: Color }) {
  const { View } = crack();
  return (
    <View gap={2}>
      {props.title ? <Note text={props.title} /> : null}
      <View bg="secondary" rounded={8} ph={12} pv={10}>
        <LongText text={props.text} color={props.color} />
      </View>
    </View>
  );
}

const json = (value: unknown): string =>
  typeof value === 'string' ? value : JSON.stringify(value, null, 2);

/** A step as the timeline draws it: `folded` shows while it is closed, `body` once it is open, and `always` either way. */
interface Shown {
  title: string;
  color?: Color;
  status?: RunStatus;
  side?: string;
  folded?: Node;
  body?: Node;
  always?: Node;
}

function asked(title: string, text: string): Shown {
  return {
    title,
    side: `${text.length}자`,
    folded: <Line text={valueLine(text)} />,
    body: <Box text={text} />,
  };
}

function shownStep(step: RunStep, run: AgentTranscript): Shown {
  switch (step.type) {
    case 'reasoning':
      return {
        title: '추론',
        folded: <Line text={valueLine(step.text)} />,
        body: <Box text={step.text} />,
      };
    case 'text':
      return { title: '답변', status: 'done', always: <LongText text={step.text} size="sm" /> };
    case 'tool': {
      const { end } = step;
      const error = end?.type === 'tool-error' ? end.error : undefined;
      const output = end?.type === 'tool-result' ? end.output : undefined;
      const input = valueLine(step.input);
      const over = run.endedAt !== undefined;
      return {
        title: step.tool,
        status: error !== undefined ? 'failed' : end ? 'done' : over ? 'cancelled' : 'running',
        folded: (
          <Fragment>
            {input ? <Line text={input} color="lineGray1" /> : null}
            {error !== undefined ? (
              <Line text={error} color="destructive" lines={2} />
            ) : (
              <Line
                text={end ? `→ ${valueLine(output)}` : over ? '결과 없음' : '결과를 기다리는 중'}
              />
            )}
          </Fragment>
        ),
        body: (
          <Fragment>
            <Box title="입력" text={json(step.input)} />
            {error !== undefined ? (
              <Box title="오류" text={error} color="destructive" />
            ) : end ? (
              <Box title="결과" text={json(output)} />
            ) : null}
          </Fragment>
        ),
      };
    }
  }
}

function Step(props: { step: Shown; last: boolean; open: boolean; toggle: () => void }) {
  const { step, open } = props;
  const { Pressable, ThemedIcon, Typo, View } = crack();
  const head = (
    <Fragment>
      <Mark status={step.status} />
      <View flex>
        <View row items="center" gap={8}>
          <Typo flex={1} size="sm" weight="medium" fontColor={step.color}>
            {step.title}
          </Typo>
          {step.side ? <Note text={step.side} /> : null}
        </View>
        {step.always}
        {open ? null : step.folded}
      </View>
    </Fragment>
  );
  return (
    <View>
      {props.last ? null : (
        <View
          width={1}
          bg="border"
          style={{ position: 'absolute', left: SIDE + MARK / 2, top: 34, bottom: -8 }}
        />
      )}
      {step.body ? (
        <Pressable
          row
          gap={GAP}
          ph={SIDE}
          pv={10}
          pressedEffect
          accessibilityRole="button"
          accessibilityLabel={step.title}
          onPress={props.toggle}
        >
          {head}
          <View width={MARK} height={MARK_LINE} items="center" justify="center">
            {ThemedIcon ? (
              <ThemedIcon icon={open ? UpIcon : DownIcon} color="lineGray2" size={16} />
            ) : null}
          </View>
        </Pressable>
      ) : (
        <View row gap={GAP} ph={SIDE} pv={10}>
          {head}
        </View>
      )}
      {open && step.body ? (
        <View gap={10} pb={12} style={{ paddingLeft: SIDE + MARK + GAP, paddingRight: SIDE }}>
          {step.body}
        </View>
      ) : null}
    </View>
  );
}

/** The button that saves the run with `save`, which resolves to where the file is, and what came of it. */
function SaveRun(props: { save: () => Promise<string> }) {
  const { Button } = crack();
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState<{ text: string; ok: boolean } | null>(null);
  const press = () => {
    setBusy(true);
    props
      .save()
      .then(
        (where) => setResult({ text: `저장함: ${where}`, ok: true }),
        (error: unknown) => setResult({ text: `내보내기 실패: ${errorMessage(error)}`, ok: false }),
      )
      .finally(() => setBusy(false));
  };
  return (
    <Fragment>
      <ButtonRow>
        <Button
          label="파일로 내보내기"
          variant="outline"
          size="small"
          disabled={busy}
          onPress={press}
        />
      </ButtonRow>
      {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
    </Fragment>
  );
}

/** One run: how it went, then what it was asked and what the model and the tools said, in order. */
export function RunContent(props: {
  run: AgentTranscript;
  connection: string;
  features: ReadonlyArray<RegisteredFeature>;
  /** Saves the run to a file. Without it the page has no button for it. */
  save?: () => Promise<string>;
}) {
  const { run } = props;
  const { Button, Divider, Typo, View } = crack();
  const [opened, setOpened] = useState<ReadonlyArray<number>>([]);
  const status = runStatus(run);
  const steps: Array<Shown> = [
    ...(run.instructions ? [asked('지시문', run.instructions)] : []),
    asked('프롬프트', run.prompt),
    ...runSteps(run.entries).map((step) => shownStep(step, run)),
  ];
  if (status === 'failed') {
    steps.push({ title: '여기서 실패', color: 'destructive', status });
  }
  if (status === 'cancelled') {
    steps.push({ title: '여기서 취소됨', status });
  }
  const foldable = steps.flatMap((step, index) => (step.body ? [index] : []));
  const allOpen = foldable.every((index) => opened.includes(index));
  return (
    <Fragment>
      <View p={SIDE} gap={6}>
        <View row items="center" gap={8}>
          <Typo flex={1} weight="semibold">
            {askerName(props.features, run.feature)}
          </Typo>
          <Mark status={status} />
          <Typo
            size="sm"
            weight="medium"
            fontColor={status === 'failed' ? 'destructive' : 'primary'}
          >
            {RUN_STATUS[status]}
          </Typo>
        </View>
        <Note text={`${runDay(run)} ${runTime(run)} · ${runCounts(run)}`} />
        <Note text={[props.connection, run.model].filter(Boolean).join(' · ')} />
        {run.error && status === 'failed' ? (
          <Typo size="sm" fontColor="destructive">
            {run.error.message}
          </Typo>
        ) : null}
        {props.save ? <SaveRun save={props.save} /> : null}
      </View>
      <Divider />
      <Heading text="진행 과정">
        <Button
          label={allOpen ? '모두 접기' : '모두 펼치기'}
          variant="plain"
          size="small"
          onPress={() => setOpened(allOpen ? [] : foldable)}
        />
      </Heading>
      {steps.map((step, index) => (
        <Step
          key={index}
          step={step}
          last={index === steps.length - 1}
          open={opened.includes(index)}
          toggle={() =>
            setOpened((before) =>
              before.includes(index) ? before.filter((each) => each !== index) : [...before, index],
            )
          }
        />
      ))}
    </Fragment>
  );
}
