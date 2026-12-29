// 활동 > 실행 기록: what the injector did in this chat, newest first, and what its API calls cost.
import { clearContradictions, contradictions } from '../../lore/merge.ts';
import type { Contradiction } from '../../lore/merge.ts';
import { breakdownCosts } from '../../providers/cost.ts';
import type { CostRow } from '../../providers/cost.ts';
import { chatKeyOf } from '../../types.ts';
import type { ExtLogItem, InjLogItem, RefLogItem } from '../../types.ts';
import { crack } from '../../../../lib/crack.ts';
import { ButtonRow, LinkRow, Note, Section } from '../../../../lib/kit.tsx';
import { Fragment, h, native, useState } from '../../../../lib/react.ts';
import { isRecord } from '../../../../lib/util.ts';
import type { Screen, Ui } from '../ui.ts';

/** One injection, as lines: when, how much of the input limit it used, and what went in. */
function injectionLines(item: InjLogItem): Array<string> {
  const lines = [`${item.turn}턴 (${item.time})`];
  if (item.totalChars && item.maxChars) {
    const percent = Math.round((item.totalChars / item.maxChars) * 100);
    lines.push(
      `총 ${item.totalChars}/${item.maxChars}자 (${percent}%) · 유저 ${item.userInputChars || 0} + 주입 ${item.injectedChars || 0}`,
    );
  }
  lines.push(
    item.count > 0 ? `${item.count}개: ${item.matched.join(', ')}` : item.note || '매치없음',
  );
  const timing = timingLine(item.timings);
  if (timing) {
    lines.push(timing);
  }
  return lines;
}

const STEP_NAMES: Array<[string, string]> = [
  ['history', '대화'],
  ['embedding', '임베딩'],
  ['judge', '장면 판단'],
  ['rerank', '재정렬'],
];

/** How long the send waited, in all and for each step that ran: `0.42초 · 대화 0.01초(캐시) · 임베딩 0.38초`. */
function timingLine(timings: unknown): string {
  if (!isRecord(timings) || typeof timings.total !== 'number') {
    return '';
  }
  const seconds = (ms: number) => `${(ms / 1000).toFixed(2)}초`;
  const steps = STEP_NAMES.flatMap(([key, name]) => {
    const ms = timings[key];
    if (typeof ms !== 'number') {
      return [];
    }
    return [`${name} ${seconds(ms)}${key === 'history' && timings.historyCached ? '(캐시)' : ''}`];
  });
  return [seconds(timings.total), ...steps].join(' · ');
}

function extractionLine(item: ExtLogItem): string {
  return `[${item.time}] ${item.isManual ? '수동' : '자동'} - ${item.status} (${item.count || 0}개)${item.error ? ` · ${item.error}` : ''}`;
}

const MAX_SHOWN_CORRECTION = 300;

/** One checked reply, as lines: when and how it ended, why, the corrected reply, and the call. */
function refinementLines(item: RefLogItem): Array<string> {
  const lines = [`[${item.time}] ${item.isPass ? '통과' : item.isError ? '에러' : '교정됨'}`];
  if (item.isError && item.result) {
    lines.push(item.result);
  }
  if (item.reason) {
    lines.push(item.reason);
  }
  if (item.refined) {
    lines.push(
      item.refined.length > MAX_SHOWN_CORRECTION
        ? `${item.refined.slice(0, MAX_SHOWN_CORRECTION)}…`
        : item.refined,
    );
  }
  const call = [item.model, item.elapsedMs ? `${(item.elapsedMs / 1000).toFixed(2)}s` : '']
    .filter(Boolean)
    .join(' · ');
  if (call) {
    lines.push(call);
  }
  return lines;
}

function LogSection<Item>(props: {
  ui: Ui;
  title: string;
  items: Array<Item>;
  lines(item: Item): Array<string>;
  failed?(item: Item): boolean;
  clearQuestion?: string;
  onClear(): void;
}) {
  const { ui, items } = props;
  const { Button, Divider, Typo, View } = crack();
  return (
    <Section title={props.title}>
      {items.length ? null : <Note text="기록 없음." />}
      {items.map((item, index) => (
        <Fragment key={index}>
          {index ? <Divider /> : null}
          <View gap={2}>
            {props.lines(item).map((line, lineIndex) => (
              <Typo
                key={lineIndex}
                size={lineIndex ? 'xs' : 'sm'}
                fontColor={
                  props.failed?.(item) ? 'destructive' : lineIndex ? 'mutedForeground' : 'primary'
                }
              >
                {line}
              </Typo>
            ))}
          </View>
        </Fragment>
      ))}
      {items.length ? (
        <View row>
          <Button
            variant="outline"
            size="small"
            label="초기화"
            onPress={async () => {
              if (!(await ui.confirm(props.clearQuestion || `${props.title} 로그 삭제?`, '삭제'))) {
                return;
              }
              props.onClear();
              ui.refresh();
            }}
          />
        </View>
      ) : null}
    </Section>
  );
}

/** One contradiction, as lines: the entry, how its status changed, and when. */
function contradictionLines(item: Contradiction): Array<string> {
  return [
    item.name,
    `"${item.oldStatus}" → "${item.newStatus}"`,
    `${new Date(item.time).toLocaleString()} (~${item.turn}턴)`,
  ];
}

const PERIODS: Array<[label: string, ms: number | null]> = [
  ['24h', 864e5],
  ['7d', 6048e5],
  ['30d', 2592e6],
  ['전체', null],
];

const FEATURE_LABELS: Partial<Record<string, string>> = {
  autoExtract: '자동 추출',
  batchExtract: '전체 추출',
  batchExtractRetry: '실패 구간 재시도',
  temporalExtract: '장면 기억',
  urlImport: 'URL 가져오기',
  wikiImport: '위키 가져오기',
  textImport: '텍스트 변환',
  refine: '교정',
  refineDecision: '교정 판단',
  rerank: '후보 재정렬',
  judge: '장면 판단',
  embed: '검색 준비',
  merge: '로어 병합',
  apiTest: 'API 테스트',
  importEmbed: '변환 후 검색 준비',
  serverRestoreEmbed: '복원 후 검색 준비',
  unknown: '기타',
};

const usd = (n: number) => `$${Math.abs(n) < 0.01 ? n.toFixed(5) : n.toFixed(4)}`;
const tokens = (n: number) => (n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n));

/** A row's dollars: a dash when no call's cost is known, and marks for calls left out or estimated. */
function usdCell(row: CostRow): string {
  if (row.unknown === row.calls) {
    return '—';
  }
  return `${usd(row.usd)}${row.unknown ? ` (+${row.unknown} 제외)` : ''}${row.estimated ? ' ~' : ''}`;
}

const COLUMNS: Array<[label: string, cell: (row: CostRow) => string]> = [
  ['호출', (row) => String(row.calls)],
  ['입력', (row) => tokens(row.inTok)],
  ['출력', (row) => tokens(row.outTok)],
  ['USD', usdCell],
];

/**
 * A table of costs, laid out column by column inside a sideways scroll, so a long model name stays
 * on one line and every column stays as wide as its widest cell.
 */
function CostTable(props: {
  title: string;
  keyLabel: string;
  rows: Array<CostRow>;
  label(key: string): string;
}) {
  const { Typo, View } = crack();
  const { ScrollView } = native();
  const column = (header: string, cells: Array<string>, right: boolean, index: number) => (
    <View key={index} gap={4} items={right ? 'end' : 'start'}>
      <Typo size="xs" fontColor="mutedForeground" numberOfLines={1}>
        {header}
      </Typo>
      {cells.map((cell, row) => (
        <Typo key={row} size="xs" fontColor="primary" numberOfLines={1}>
          {cell}
        </Typo>
      ))}
    </View>
  );
  return (
    <View gap={4}>
      <Typo size="sm" weight="semibold">
        {props.title}
      </Typo>
      <ScrollView horizontal showsHorizontalScrollIndicator={false}>
        <View row gap={16}>
          {column(
            props.keyLabel,
            props.rows.map((row) => props.label(row.key)),
            false,
            0,
          )}
          {COLUMNS.map(([label, cell], index) =>
            column(
              label,
              props.rows.map((row) => cell(row)),
              true,
              index + 1,
            ),
          )}
        </View>
      </ScrollView>
    </View>
  );
}

/** API costs over a period, in all and by model, feature, and chat. The whole period's total outlives the log of calls. */
function Costs(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const { Button, View } = crack();
  const [period, setPeriod] = useState<number | null>(null);
  const [open, setOpen] = useState(false);
  const events = app.costs.events();
  const now = Date.now();
  const shown = breakdownCosts(
    period == null ? events : events.filter((event) => now - (event.ts || 0) <= period),
  );
  const cumulative = app.costs.cumulative();
  // The whole period's total counts the calls the log no longer keeps.
  const total =
    period == null && cumulative.count > 0
      ? {
          usd: cumulative.usd,
          calls: cumulative.count,
          unknown: cumulative.unknownCount,
          estimated: cumulative.estimatedCount,
        }
      : { usd: shown.usd, calls: shown.calls, unknown: shown.unknown, estimated: shown.estimated };
  const parts = [`${total.calls}회`];
  if (total.unknown) {
    parts.push(`비용 미상 ${total.unknown}회 제외`);
  }
  if (total.estimated) {
    parts.push(`추정 ${total.estimated}회`);
  }
  const packs = app.store.settings.config.urlAutoExtPacks;
  const chatLabel = (key: string) =>
    (key === 'global' ? '공통' : packs[key]) || (key.startsWith('chat:') ? key.slice(5, 13) : key);
  return (
    <Section title="API 비용">
      <Note text={`${usd(total.usd)} (${parts.join(' · ')})`} />
      <ButtonRow>
        {PERIODS.map(([label, ms]) => (
          <Button
            key={label}
            variant={period === ms ? 'primary' : 'outline'}
            size="small"
            label={label}
            onPress={() => setPeriod(ms)}
          />
        ))}
        {events.length || cumulative.count ? (
          <Button
            variant="outline"
            size="small"
            label="초기화"
            onPress={async () => {
              if (
                !(await ui.confirm(
                  '전체 API 비용 기록(최근 호출 기록 + 전체 기간 누적)을 삭제할까요?',
                  '삭제',
                ))
              ) {
                return;
              }
              app.costs.clear();
              ui.refresh();
            }}
          />
        ) : null}
      </ButtonRow>
      <LinkRow label="모델·기능·로어팩별 비용" expanded={open} onPress={() => setOpen(!open)} />
      {!open ? null : shown.calls ? (
        <View gap={16}>
          {total.calls > shown.calls ? (
            <Note
              text={`아래 상세는 최근 호출 ${shown.calls}건 기준 (전체 ${total.calls}건, 오래된 호출은 합계에만 반영).`}
            />
          ) : null}
          <CostTable title="모델별" keyLabel="모델" rows={shown.byModel} label={(key) => key} />
          <CostTable
            title="기능별"
            keyLabel="기능"
            rows={shown.byFeature}
            label={(key) => FEATURE_LABELS[key] || key}
          />
          <CostTable title="로어팩별" keyLabel="로어팩" rows={shown.byChat} label={chatLabel} />
          <Note text="~ 사용량 정보가 없어 글자 수/4로 추정. — 가격 미등록 모델(직접입력 등)은 호출 수만 표기, USD 합산 제외." />
        </View>
      ) : (
        <Note
          text={total.calls ? '최근 호출 기록 없음. 합계는 전체 기간 누적치(보존).' : '기록 없음.'}
        />
      )}
    </Section>
  );
}

function Log(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const chatKey = chatKeyOf(ui.chat.chatId);
  return (
    <Fragment>
      <LogSection
        ui={ui}
        title="주입 기록"
        items={app.state.injLog(chatKey)}
        lines={injectionLines}
        onClear={() => app.state.clearInjLog(chatKey)}
      />
      <LogSection
        ui={ui}
        title="추출 기록"
        items={app.state.extLog(chatKey)}
        lines={(item) => [extractionLine(item)]}
        failed={(item) => item.status === '실패'}
        onClear={() => app.state.clearExtLog(chatKey)}
      />
      <LogSection
        ui={ui}
        title="교정 기록"
        items={app.state.refLog(chatKey)}
        lines={refinementLines}
        failed={(item) => !!item.isError}
        onClear={() => app.state.clearRefLog(chatKey)}
      />
      <LogSection
        ui={ui}
        title="모순 기록 (모든 채팅)"
        clearQuestion="모든 채팅의 모순 기록을 삭제할까요?"
        items={contradictions(app.store)}
        lines={contradictionLines}
        onClear={() => clearContradictions(app.store)}
      />
      <Costs ui={ui} />
    </Fragment>
  );
}

export const logScreen: Screen = { title: '실행 기록', body: Log };
