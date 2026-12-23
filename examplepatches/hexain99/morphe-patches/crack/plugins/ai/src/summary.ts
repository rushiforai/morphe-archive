// What the settings screen says of the features that use the connections (features.ts) and of the
// session's usage (usage.ts), as lines of text: a feature's line under its connection, the warning
// before a connection is removed, and a usage row's counts, which summary-ui.tsx draws, and of a
// tool run, which runs-ui.tsx draws.
import type { AiOperation, AiResolution } from './connections.ts';
import { isRecord } from '../../lib/util.ts';
import type { AgentTranscript, TranscriptEntry } from './agent.ts';
import type { AiFeatureRef, FeatureUse, RegisteredFeature } from './features.ts';
import type { UsageRow } from './usage.ts';

export const USAGE_TITLE = '이번 실행의 사용량';
export const RUNS_TITLE = '에이전트 실행 기록';
/** Said wherever features are listed, so a connection without any is not taken for unused. */
export const COVERAGE =
  '지금 실행 중인 플러그인이 등록한 기능만 표시함. 꺼져 있거나 등록하지 않는 플러그인이 쓰는 연결은 여기 보이지 않음.';

const OPERATIONS: Record<AiOperation, string> = {
  generate: '작성',
  decide: '판단',
  embed: '임베딩',
};

export const featureName = (feature: RegisteredFeature): string =>
  `${feature.plugin.name} · ${feature.label}`;

/** What a call was made for: the registered feature it named, or the IDs it gave when that feature is gone. */
export function askerName(
  features: ReadonlyArray<RegisteredFeature>,
  asker: AiFeatureRef | undefined,
): string {
  if (!asker?.plugin) {
    return '기능을 밝히지 않은 호출';
  }
  const ofPlugin = features.filter((feature) => feature.plugin.id === asker.plugin);
  const found = ofPlugin.find((feature) => feature.id === asker.feature);
  if (found) {
    return featureName(found);
  }
  const plugin = ofPlugin[0]?.plugin.name ?? asker.plugin;
  return asker.feature ? `${plugin} · ${asker.feature}` : plugin;
}

/** Whether a feature sends, as far as its registration tells: not while it is off, and not while no chat turned it on. */
function sending(feature: RegisteredFeature): string {
  if (feature.enabled === false) {
    return '꺼져 있음: 연결만 정해져 있고 보내지 않음';
  }
  if (!feature.chats) {
    return '';
  }
  if (feature.chats.enabled === undefined) {
    return '켠 채팅에서만 보냄';
  }
  return feature.chats.enabled
    ? `켠 채팅 ${feature.chats.enabled}개에서만 보냄`
    : '켠 채팅 없음: 연결만 정해져 있고 보내지 않음';
}

/** What a feature asks and sends, in a line: its operation and model, how the connection was chosen, what goes out, and from where. */
export function featureDetails({ feature, resolution }: FeatureUse): string {
  const chosen = feature.inherited
    ? feature.inherited
    : feature.choice.kind === 'automatic'
      ? '자동 선택 (첫 연결)'
      : '';
  return [
    `${OPERATIONS[feature.operation]} · ${feature.model ? `모델 ${feature.model}` : '기본 모델'}`,
    chosen,
    feature.sends.length ? `보내는 것: ${feature.sends.join(', ')}` : '',
    sending(feature),
    resolution.ok ? '' : resolution.reason,
    feature.settings?.place ? `바꾸는 곳: ${feature.settings.place}` : '',
  ]
    .filter(Boolean)
    .join('\n');
}

export const removalTitle = (name: string): string => `${name} 연결을 삭제할까요?`;
export const REMOVAL_UNUSED =
  '실행 중인 플러그인이 등록한 기능 중에는 이 연결을 쓰는 것이 없음. 꺼져 있는 플러그인의 기능은 확인되지 않으며, 이 연결을 고른 기능은 다른 연결을 고를 때까지 AI를 부르지 않음.';
export const REMOVAL_UNCHECKED = '꺼져 있는 플러그인의 기능은 확인되지 않음.';

/** Features of one plugin, each by its label. */
export interface PluginFeatures {
  plugin: string;
  features: Array<string>;
}

/** One outcome of a removal: what it does, and the features it does it to, by plugin. */
export interface RemovalOutcome {
  title: string;
  note: string;
  plugins: Array<PluginFeatures>;
}

function byPlugin(features: ReadonlyArray<[plugin: string, label: string]>): Array<PluginFeatures> {
  const groups: Array<PluginFeatures> = [];
  for (const [plugin, label] of features) {
    const group = groups.find((each) => each.plugin === plugin);
    if (group) {
      group.features.push(label);
    } else {
      groups.push({ plugin, features: [label] });
    }
  }
  return groups;
}

/** What removing a connection does to the features that use it, for the dialog that asks first: those an automatic choice moves, which keep sending, then those that stop. */
export function removalOutcomes(
  affected: ReadonlyArray<{ feature: RegisteredFeature; after: AiResolution }>,
): Array<RemovalOutcome> {
  const stops = affected.flatMap(({ feature, after }): Array<[string, string]> =>
    after.ok ? [] : [[feature.plugin.name, feature.label]],
  );
  const moves = affected.flatMap(({ feature, after }): Array<[string, string]> =>
    after.ok ? [[feature.plugin.name, `${feature.label} → ${after.connection.name}`]] : [],
  );
  return [
    {
      title: `다른 연결로 넘어가는 기능 ${moves.length}개`,
      note: '자동 선택이라 남은 연결로 계속 보냄.',
      plugins: byPlugin(moves),
    },
    {
      title: `멈추는 기능 ${stops.length}개`,
      note: '다른 연결을 고를 때까지 AI를 부르지 않음.',
      plugins: byPlugin(stops),
    },
  ].filter((outcome) => outcome.plugins.length);
}

const tokens = (count: number): string =>
  count >= 1000 ? `${(count / 1000).toFixed(1)}k` : String(count);
const usd = (amount: number): string =>
  `$${Math.abs(amount) < 0.01 ? amount.toFixed(5) : amount.toFixed(4)}`;

/** A row's counts in a line: reported tokens, estimated ones apart, the answers without a count, and the cost as far as providers reported it. */
export function usageLine(row: UsageRow): string {
  const reported = row.answers - row.estimatedAnswers - row.unknownAnswers;
  const unpriced = row.answers - row.pricedAnswers;
  return [
    `응답 ${row.answers}회`,
    reported ? `보고된 토큰: 입력 ${tokens(row.inTok)} · 출력 ${tokens(row.outTok)}` : '',
    row.estimatedAnswers
      ? `추정 토큰 (응답 ${row.estimatedAnswers}회, 제공자가 알려주지 않음): 입력 약 ${tokens(row.estimatedInTok)} · 출력 약 ${tokens(row.estimatedOutTok)}`
      : '',
    row.unknownAnswers ? `토큰 수 알 수 없음: 응답 ${row.unknownAnswers}회` : '',
    row.pricedAnswers ? `보고된 비용: ${usd(row.cost)} (응답 ${row.pricedAnswers}회)` : '',
    unpriced ? `비용 알 수 없음: 응답 ${unpriced}회` : '',
  ]
    .filter(Boolean)
    .join('\n');
}

export type RunStatus = 'running' | 'done' | 'failed' | 'cancelled';

export function runStatus({ error, endedAt }: AgentTranscript): RunStatus {
  if (error) {
    return error.code === 'cancelled' ? 'cancelled' : 'failed';
  }
  return endedAt === undefined ? 'running' : 'done';
}

export const RUN_STATUS: Record<RunStatus, string> = {
  running: '실행 중',
  done: '완료',
  failed: '실패',
  cancelled: '취소됨',
};

const oneLine = (text: string): string => text.replace(/\s+/g, ' ').trim();

/** What tells a run apart in the list: why it failed, that it goes on, or what the model said last. */
export function runHeadline(run: AgentTranscript): string {
  if (run.error) {
    return run.error.message;
  }
  if (run.endedAt === undefined) {
    return RUN_STATUS.running;
  }
  const last = run.entries.reduce((text, entry) => (entry.type === 'text' ? entry.text : text), '');
  return oneLine(last) || '답변 없이 끝남';
}

/** The day a run started, such as "오늘" or "12월 20일". */
export function runDay({ startedAt }: AgentTranscript, now = new Date()): string {
  const at = new Date(startedAt);
  const daysAgo = (days: number) =>
    new Date(now.getFullYear(), now.getMonth(), now.getDate() - days).toDateString() ===
    at.toDateString();
  if (daysAgo(0)) {
    return '오늘';
  }
  return daysAgo(1) ? '어제' : `${at.getMonth() + 1}월 ${at.getDate()}일`;
}

export function runTime({ startedAt }: AgentTranscript): string {
  const at = new Date(startedAt);
  const two = (part: number) => String(part).padStart(2, '0');
  return `${two(at.getHours())}:${two(at.getMinutes())}`;
}

/** How long a run took and how many tools it called, of which how many failed. */
export function runCounts({ startedAt, endedAt, entries }: AgentTranscript): string {
  const count = (type: TranscriptEntry['type']) =>
    entries.filter((entry) => entry.type === type).length;
  const errors = count('tool-error');
  return [
    endedAt === undefined ? '' : `${Math.round((endedAt - startedAt) / 1000)}초`,
    `도구 호출 ${count('tool-call')}회${errors ? ` (오류 ${errors}회)` : ''}`,
  ]
    .filter(Boolean)
    .join(' · ');
}

/** A tool call with what came of it, once something did. */
interface ToolStep {
  type: 'tool';
  tool: string;
  input: unknown;
  end?: Extract<TranscriptEntry, { type: 'tool-result' | 'tool-error' }>;
}

/** A step of a run: something said, or a tool call. */
export type RunStep = Extract<TranscriptEntry, { text: string }> | ToolStep;

/** The entries as steps, each result in the step of its call. An ID that comes again in a later call is that call's. */
export function runSteps(entries: ReadonlyArray<TranscriptEntry>): Array<RunStep> {
  const steps: Array<RunStep> = [];
  const waiting: Array<{ id: string; step: ToolStep }> = [];
  for (const entry of entries) {
    if ('text' in entry) {
      steps.push(entry);
    } else if (entry.type === 'tool-call') {
      const step: ToolStep = { type: 'tool', tool: entry.tool, input: entry.input };
      steps.push(step);
      waiting.push({ id: entry.id, step });
    } else {
      const at = waiting.findIndex(({ id }) => id === entry.id);
      if (at >= 0) {
        waiting.splice(at, 1)[0].step.end = entry;
      }
    }
  }
  return steps;
}

/** How much of a value its line reads: more than a line holds. */
const LINE = 200;

/** A tool's input or output in a line: an object's fields, with the length of a list in place of a long one. */
export function valueLine(value: unknown): string {
  const short = (part: unknown): string =>
    typeof part === 'string'
      ? oneLine(part.slice(0, LINE))
      : Array.isArray(part)
        ? `${part.length}개`
        : isRecord(part)
          ? '{…}'
          : String(part);
  if (!isRecord(value)) {
    return short(value);
  }
  return Object.entries(value)
    .map(([name, part]) => {
      if (!Array.isArray(part)) {
        return `${name}: ${short(part)}`;
      }
      const names = part.every((item) => typeof item === 'string' && item.length <= 12);
      return part.length && part.length <= 3 && names
        ? `${name}: ${part.join(', ')}`
        : `${name} ${part.length}개`;
    })
    .join(' · ');
}
