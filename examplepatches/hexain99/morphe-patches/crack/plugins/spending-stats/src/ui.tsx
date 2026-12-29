// The statistics screen, 통계 보기, and the five screens its rows open. All show what the store has
// read so far, all but 소멸 예정 크래커 for the period chosen on the first one, and draw again as it
// reads more. The lists of modes and extras and the prices per turn are worked out only when one of
// them opens.
import { crack } from '../../lib/crack.ts';
import { ButtonRow, LinkRow, Note, Section } from '../../lib/kit.tsx';
import { crackExport } from '../../lib/modules.ts';
import { Fragment, h, useEffect, useState, useSyncExternalStore } from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { formatCount } from '../../lib/util.ts';
import type { Grant } from './expiring.ts';
import type { Load, Snapshot, SpendingStore } from './store.ts';
import { sum } from './summary.ts';
import type { Bar, Breakdown, Period, Ranked } from './summary.ts';

export const TITLE = '통계 보기';
const EXPIRING = '소멸 예정 크래커';
const STORIES = '많이 쓴 스토리';
const MODES = '많이 쓴 대화 모드';
const PER_TURN = '턴당 크래커 (페이블챗 제외)';
const EXTRAS = '추가 기능에 쓴 크래커';

const PERIODS: Array<[Period, string]> = [
  ['week', '7일'],
  ['month', '30일'],
  ['quarter', '3개월'],
  ['year', '1년'],
];
const DAYS = ['일', '월', '화', '수', '목', '금', '토'];
/** What the hint under the total calls a bar's time. */
const BAR_NAMES: Record<Period, string> = {
  week: '그날',
  month: '그날',
  quarter: '그 주',
  year: '그달',
};
const CHART_HEIGHT = 140;
const TOP = 10;

const EXTRA_ROWS: Array<[keyof Breakdown['extras'], string, string]> = [
  ['length', '답변 길이 연장', '기본 길이를 넘긴 만큼 낸 크래커. 생각에 쓴 만큼은 뺌.'],
  ['thinking', '생각', '추정치. 길이 연장으로 낸 크래커에 크랙이 알려준 생각 비중을 곱함.'],
  ['note', '유저노트 확장', '답변 가격에서 계산한 값.'],
  ['wiki', '위키', '이용내역에 적힌 값.'],
];

const crackers = (count: number) => `${formatCount(count)}개`;
/** An average or median, to a tenth. */
const price = (value: number) => crackers(Math.round(value * 10) / 10);
const won = (amount: number) => `${formatCount(amount)}원`;
const periodName = (period: Period) =>
  `최근 ${PERIODS.find(([each]) => each === period)?.[1] ?? ''}`;

function dayText(time: number): string {
  const date = new Date(time);
  return `${date.getMonth() + 1}.${date.getDate()}`;
}

/** The day crackers expire on, with its year when that is not this one's. */
function expiryText(time: number): string {
  const date = new Date(time);
  const year = date.getFullYear();
  return `${year === new Date().getFullYear() ? '' : `${year}.`}${dayText(time)} (${DAYS[date.getDay()]})`;
}

/** How many days from today a time is, by the calendar. */
function daysLeft(time: number): number {
  const day = (date: Date) => Date.UTC(date.getFullYear(), date.getMonth(), date.getDate());
  return (day(new Date(time)) - day(new Date())) / 86_400_000;
}

const leftText = (days: number) => (days ? `${formatCount(days)}일 남음` : '오늘');

/** What expires on each day, and how many its grants gave, in the order of the grants. */
function byDay(grants: ReadonlyArray<Grant>) {
  const days = new Map<
    number,
    { until: number; received: number; total: number; titles: Set<string> }
  >();
  for (const { until, title, received, total } of grants) {
    const left = daysLeft(until);
    const day = days.get(left) ?? { until, received: 0, total: 0, titles: new Set() };
    day.received += received;
    day.total += total;
    day.titles.add(title);
    days.set(left, day);
  }
  return [...days];
}

/** What a bar covers, in full. */
function barText(period: Period, from: number): string {
  const date = new Date(from);
  switch (period) {
    case 'week':
    case 'month':
      return `${dayText(from)} (${DAYS[date.getDay()]})`;
    case 'quarter':
      return `${dayText(from)}~${dayText(new Date(date.getFullYear(), date.getMonth(), date.getDate() + 6).getTime())}`;
    case 'year':
      return `${date.getFullYear()}년 ${date.getMonth() + 1}월`;
  }
}

/** The labels under the chart: one a bar when they fit, or those of the first and last bar. */
function axisLabels(period: Period, bars: ReadonlyArray<Bar>): Array<string> {
  switch (period) {
    case 'week':
      return bars.map(({ from }) => DAYS[new Date(from).getDay()]);
    case 'year':
      return bars.map(({ from }) => String(new Date(from).getMonth() + 1));
    case 'month':
    case 'quarter':
      return [dayText(bars[0].from), dayText(bars[bars.length - 1].from)];
  }
}

function Card(props: { label: string; value: string; note: string }) {
  const { Typo, View } = crack();
  return (
    <View flex border rounded={12} ph={14} pv={14} gap={8}>
      <Typo size="xs" weight="medium" fontColor="mutedForeground" leading="none">
        {props.label}
      </Typo>
      <Typo size="lg" weight="bold" leading="none" numberOfLines={1}>
        {props.value}
      </Typo>
      <Typo size="xs" fontColor="lineGray2" leading="none">
        {props.note}
      </Typo>
    </View>
  );
}

function Chart(props: { period: Period; bars: ReadonlyArray<Bar> }) {
  const { Pressable, Typo, View } = crack();
  const { bars, period } = props;
  const [chosen, setChosen] = useState<number | null>(null);
  const most = bars.reduce((max, { total }) => Math.max(max, total), 0);
  const bar = chosen === null ? undefined : bars[chosen];
  const labels = axisLabels(period, bars);
  const each = labels.length === bars.length;
  return (
    <View gap={8}>
      <Typo size="xs" fontColor="mutedForeground">
        {bar
          ? `${barText(period, bar.from)} · ${crackers(bar.total)}`
          : `막대를 누르면 ${BAR_NAMES[period]}의 크래커를 볼 수 있음`}
      </Typo>
      <View row items="end" gap={bars.length > 13 ? 2 : 6} height={CHART_HEIGHT}>
        {bars.map(({ from, total }, index) => (
          <Pressable
            key={from}
            flex
            height={CHART_HEIGHT}
            justify="end"
            accessibilityRole="button"
            accessibilityLabel={`${barText(period, from)} ${crackers(total)}`}
            onPress={() => setChosen(index === chosen ? null : index)}
          >
            <View
              rounded={3}
              height={total ? Math.max(3, Math.round((total / most) * CHART_HEIGHT)) : 2}
              bg={!total ? 'border' : bar && index !== chosen ? 'lineGray2' : 'brandStroke'}
            />
          </Pressable>
        ))}
      </View>
      <View row justify="between" gap={each ? 6 : 0}>
        {labels.map((label, index) => (
          <Typo
            key={index}
            size="xs"
            fontColor="lineGray2"
            leading="none"
            flex={each ? 1 : undefined}
            style={each ? { textAlign: 'center' } : undefined}
          >
            {label}
          </Typo>
        ))}
      </View>
    </View>
  );
}

/** A name with its crackers and a line filled up to the share, from 0 to 1. */
function AmountRow(props: { label: string; note: string; total: number; share: number }) {
  const { Typo, View } = crack();
  return (
    <View flex gap={6}>
      <View row items="center" gap={12}>
        <Typo flex={1} size="sm" weight="medium" numberOfLines={1}>
          {props.label}
        </Typo>
        <Typo size="sm" weight="semibold">
          {crackers(props.total)}
        </Typo>
      </View>
      <View bg="secondary" rounded={2} height={4}>
        <View
          bg="brandStroke"
          rounded={2}
          height={4}
          width={`${Math.round(Math.min(1, props.share) * 100)}%`}
        />
      </View>
      <Note text={props.note} />
    </View>
  );
}

function RankedRows(props: {
  items: ReadonlyArray<Ranked>;
  total: number;
  onPress?: (name: string) => (() => void) | undefined;
  /** More about an item, under its count. */
  note?: (name: string) => string | undefined;
}) {
  const { Pressable } = crack();
  const top = props.items.slice(0, TOP);
  return (
    <Fragment>
      {top.map((item, index) => {
        const note = props.note?.(item.name);
        const share = Math.round((item.total / props.total) * 100);
        const row = (
          <AmountRow
            label={`${index + 1}. ${item.name}`}
            note={`${formatCount(item.count)}회 · ${share}%${note ? ` · ${note}` : ''}`}
            total={item.total}
            share={item.total / (top[0].total || 1)}
          />
        );
        const onPress = props.onPress?.(item.name);
        return onPress ? (
          <Pressable
            key={item.name}
            row
            pv={4}
            pressedEffect
            accessibilityRole="button"
            accessibilityLabel={item.name}
            onPress={onPress}
          >
            {row}
          </Pressable>
        ) : (
          <Fragment key={item.name}>{row}</Fragment>
        );
      })}
    </Fragment>
  );
}

function openStory(storyId: string) {
  const navigation = crackExport<{ navigate(screen: string, params: object): void }>(
    'navigationRef',
  );
  // Crack's name for the story's ID here is characterId.
  navigation?.navigate('StoryInfoScreen', { characterId: storyId });
}

function Failure(props: { text: string; onRetry: () => void }) {
  const { Button } = crack();
  return (
    <Fragment>
      <Note tone="error" text={props.text} />
      <ButtonRow>
        <Button label="다시 시도" variant="outline" size="default" onPress={props.onRetry} />
      </ButtonRow>
    </Fragment>
  );
}

const READING = '불러오는 중…';
const FAILED = '불러오지 못함';

const progressText = (load: Load<unknown>) =>
  load.state === 'loading' && load.progress ? ` (${load.progress.read}/${load.progress.of})` : '';

const topOf = (items: ReadonlyArray<Ranked>) => (items.length ? `1위 ${items[0].name}` : '없음');

export function spendingScreens(store: SpendingStore) {
  const useSnapshot = () => useSyncExternalStore(store.subscribe, store.snapshot);

  /** The chosen period's charges: that they are still read, or that reading them failed. */
  function HistoryStatus({ history }: Pick<Snapshot, 'history'>) {
    if (history.periodComplete) {
      return null;
    }
    if (history.failed) {
      return (
        <Failure
          text="이용내역을 불러오지 못함. 표시된 값은 일부일 수 있음."
          onRetry={() => store.loadHistory()}
        />
      );
    }
    return <Note text="이용내역을 불러오는 중… 표시된 값은 일부임." />;
  }

  /** Reads the modes and extras when a screen that needs them opens. */
  function BreakdownPage(props: {
    title: string;
    navigation: Navigation;
    children: (breakdown: Breakdown, snapshot: Snapshot) => Node;
  }) {
    const snapshot = useSnapshot();
    const { breakdown } = snapshot;
    useEffect(() => store.loadBreakdown(), []);
    return (
      <ScreenPage title={props.title} navigation={props.navigation}>
        <Section title={periodName(snapshot.period)}>
          <HistoryStatus history={snapshot.history} />
          {breakdown.state === 'loading' ? (
            <Note text={`채팅방의 답변을 확인하는 중…${progressText(breakdown)}`} />
          ) : null}
          {breakdown.state === 'failed' ? (
            <Failure text="채팅방의 답변을 불러오지 못함." onRetry={() => store.loadBreakdown()} />
          ) : null}
          {breakdown.state === 'ready' ? props.children(breakdown.value, snapshot) : null}
        </Section>
      </ScreenPage>
    );
  }

  /** What expires on each day, the soonest first, with a line for how much of it is left. */
  function ExpiryRows({ grants }: { grants: ReadonlyArray<Grant> }) {
    return (
      <Fragment>
        {byDay(grants).map(([left, { until, received, total, titles }]) => (
          <AmountRow
            key={left}
            label={expiryText(until)}
            note={`${leftText(left)} · ${[...titles].join(', ')}`}
            total={total}
            share={total / received}
          />
        ))}
      </Fragment>
    );
  }

  const expiringScreen = defineScreen('spending-stats/expiring', ({ navigation }) => {
    const { View } = crack();
    const { expiring } = useSnapshot();
    if (expiring.state !== 'ready') {
      return (
        <ScreenPage title={EXPIRING} navigation={navigation}>
          <Section>
            {expiring.state === 'failed' ? (
              <Failure text="남은 크래커를 불러오지 못함." onRetry={() => store.loadExpiring()} />
            ) : (
              <Note text={READING} />
            )}
          </Section>
        </ScreenPage>
      );
    }
    const { free, paid, undated } = expiring.value;
    const within = (days: number) =>
      crackers(sum([...free, ...paid].filter(({ until }) => daysLeft(until) <= days)));
    return (
      <ScreenPage title={EXPIRING} navigation={navigation}>
        <Section>
          <View row gap={8}>
            <Card label="7일 안에 소멸" value={within(7)} note="지금 남은 크래커 기준" />
            <Card label="30일 안에 소멸" value={within(30)} note="지금 남은 크래커 기준" />
          </View>
          <Note text="크랙은 유효기간이 임박한 크래커부터 씀. 남은 개수는 이용내역으로 계산한 값." />
        </Section>
        <Section title={`무료 크래커 ${crackers(sum(free))}`}>
          {free.length ? <ExpiryRows grants={free} /> : <Note text="남은 무료 크래커가 없음." />}
        </Section>
        <Section title={`유료 크래커 ${crackers(sum(paid) + undated)}`}>
          <ExpiryRows grants={paid} />
          {undated ? (
            <Note
              text={`${crackers(undated)}는 받은 지 1년이 넘어 유효기간을 알 수 없음. 크랙은 최근 1년의 내역만 제공함.`}
            />
          ) : null}
          {paid.length || undated ? null : <Note text="남은 유료 크래커가 없음." />}
        </Section>
      </ScreenPage>
    );
  });

  const storiesScreen = defineScreen('spending-stats/stories', ({ navigation }) => {
    const { history, links, period } = useSnapshot();
    useEffect(() => store.loadLinks(), []);
    const idsOf = (name: string) => [
      ...((links.state === 'ready' ? links.value.get(name) : undefined) ?? []),
    ];
    return (
      <ScreenPage title={STORIES} navigation={navigation}>
        <Section title={periodName(period)}>
          <HistoryStatus history={history} />
          {history.periodComplete && !history.stories.length ? (
            <Note text="이 기간에 크래커를 쓴 스토리가 없음." />
          ) : null}
          <RankedRows
            items={history.stories}
            total={history.periodTotal}
            onPress={(name) => {
              const ids = idsOf(name);
              return ids.length === 1 ? () => openStory(ids[0]) : undefined;
            }}
            note={(name) => {
              const { length } = idsOf(name);
              return length > 1 ? `제목이 같은 스토리 ${length}개의 합계` : undefined;
            }}
          />
          {links.state === 'failed' ? (
            <Failure
              text="채팅방 목록을 불러오지 못해 스토리를 열 수 없음."
              onRetry={() => store.loadLinks()}
            />
          ) : null}
        </Section>
      </ScreenPage>
    );
  });

  const modesScreen = defineScreen('spending-stats/modes', ({ navigation }) => (
    <BreakdownPage title={MODES} navigation={navigation}>
      {(breakdown, { history }) => (
        <Fragment>
          {breakdown.modes.length ? null : (
            <Note text="이 기간에 대화 모드를 알 수 있는 답변이 없음." />
          )}
          <RankedRows items={breakdown.modes} total={history.periodTotal} />
          {breakdown.inferredMode ? (
            <Note
              text={`이 중 ${crackers(breakdown.inferredMode)}는 답변이 삭제되어 같은 스토리의 다른 답변과 가격으로 모드를 추정함.`}
            />
          ) : null}
          {breakdown.unknownMode ? (
            <Note text={`모드를 알 수 없는 크래커: ${crackers(breakdown.unknownMode)}`} />
          ) : null}
        </Fragment>
      )}
    </BreakdownPage>
  ));

  const perTurnScreen = defineScreen('spending-stats/per-turn', ({ navigation }) => {
    const { View } = crack();
    return (
      <BreakdownPage title={PER_TURN} navigation={navigation}>
        {({ perTurn: { count, average, median }, unknownMode }) => (
          <Fragment>
            {count ? (
              <View row gap={8}>
                <Card label="평균" value={price(average)} note={`${formatCount(count)}턴 기준`} />
                <Card label="중앙값" value={price(median)} note={`${formatCount(count)}턴 기준`} />
              </View>
            ) : (
              <Note text="이 기간에 가격을 계산할 수 있는 턴이 없음." />
            )}
            <Note text="크래커를 쓴 답변마다 한 턴으로 셈. 재생성한 답변도 따로 셈." />
            {unknownMode ? (
              <Note text={`모드를 알 수 없어 뺀 크래커: ${crackers(unknownMode)}`} />
            ) : null}
          </Fragment>
        )}
      </BreakdownPage>
    );
  });

  const extrasScreen = defineScreen('spending-stats/extras', ({ navigation }) => (
    <BreakdownPage title={EXTRAS} navigation={navigation}>
      {({ extras, others, unknownMode, unsplit }) => {
        const most = EXTRA_ROWS.reduce((max, [name]) => Math.max(max, extras[name].total), 0);
        return (
          <Fragment>
            {EXTRA_ROWS.map(([name, label, note]) => (
              <AmountRow
                key={name}
                label={label}
                note={`${formatCount(extras[name].count)}회 · ${note}`}
                total={extras[name].total}
                share={extras[name].total / (most || 1)}
              />
            ))}
            {others.count ? (
              <Note text={`답변이 아닌 곳에 쓴 크래커(에필로그 등): ${crackers(others.total)}`} />
            ) : null}
            {unsplit + unknownMode ? (
              <Note
                text={`${crackers(unsplit + unknownMode)}는 지금 가격표와 맞지 않거나 모드를 알 수 없어 나누지 못함.`}
              />
            ) : null}
          </Fragment>
        );
      }}
    </BreakdownPage>
  ));

  const main = defineScreen('spending-stats/main', ({ navigation }) => {
    const { Button, Typo, View } = crack();
    const snapshot = useSnapshot();
    const { breakdown, expiring, history, payments, period } = snapshot;
    useEffect(() => {
      store.open();
      return () => store.leave();
    }, []);
    const reading = history.failed ? FAILED : READING;
    const money = payments.state === 'ready' ? payments.value : undefined;
    const expiringText = () => {
      if (expiring.state !== 'ready') {
        return expiring.state === 'failed' ? FAILED : READING;
      }
      const days = byDay([...expiring.value.free, ...expiring.value.paid]);
      if (!days.length) {
        return '없음';
      }
      const [left, { until, total }] = days[0];
      return `${expiryText(until)}에 ${crackers(total)} · ${leftText(left)}`;
    };
    const breakdownText = (text: (value: Breakdown) => string) => {
      switch (breakdown.state) {
        case 'idle':
          return '누르면 계산함';
        case 'waiting':
          return reading;
        case 'loading':
          return `${READING}${progressText(breakdown)}`;
        case 'failed':
          return FAILED;
        case 'ready':
          return text(breakdown.value);
      }
    };
    return (
      <ScreenPage title={TITLE} navigation={navigation}>
        <Section>
          <View row gap={8}>
            <Card
              label="쓴 크래커"
              value={crackers(history.yearTotal)}
              note={history.yearComplete ? '최근 1년' : reading}
            />
            <Card
              label="결제 금액"
              value={money ? won(money.year) : '-'}
              note={money ? '최근 1년' : payments.state === 'failed' ? FAILED : READING}
            />
          </View>
          <Note text="크랙은 최근 1년의 내역만 제공함. 환불되거나 실패한 결제는 뺌." />
          {history.failed && history.periodComplete ? (
            <Failure
              text="1년 이용내역을 끝까지 불러오지 못함. 쓴 크래커는 일부임."
              onRetry={() => store.loadHistory()}
            />
          ) : null}
          {payments.state === 'failed' ? (
            <Failure text="결제 내역을 불러오지 못함." onRetry={() => store.loadPayments()} />
          ) : null}
        </Section>
        <Section>
          <LinkRow label={EXPIRING} desc={expiringText()} onPress={() => expiringScreen.open()} />
        </Section>
        <Section title="크래커 사용량">
          <View row gap={8}>
            {PERIODS.map(([value, label]) => (
              <Button
                key={value}
                flex={1}
                size="default"
                variant={value === period ? 'primary' : 'outline'}
                label={label}
                onPress={() => {
                  if (value !== period) {
                    store.choose(value);
                  }
                }}
              />
            ))}
          </View>
          <View gap={4}>
            <Typo size="lg" weight="bold">
              {crackers(history.periodTotal)}
            </Typo>
            {money ? <Note text={`${periodName(period)} 결제 ${won(money.period)}`} /> : null}
          </View>
          <Chart key={period} period={period} bars={history.bars} />
          <HistoryStatus history={history} />
        </Section>
        <Section title={`${periodName(period)} 자세히`}>
          <LinkRow
            label={STORIES}
            desc={history.periodComplete ? topOf(history.stories) : reading}
            onPress={() => storiesScreen.open()}
          />
          <LinkRow
            label={MODES}
            desc={breakdownText(({ modes }) => topOf(modes))}
            onPress={() => modesScreen.open()}
          />
          <LinkRow
            label={PER_TURN}
            desc={breakdownText(({ perTurn: { count, average, median } }) =>
              count ? `평균 ${price(average)} · 중앙값 ${price(median)}` : '없음',
            )}
            onPress={() => perTurnScreen.open()}
          />
          <LinkRow
            label={EXTRAS}
            desc={breakdownText(({ extras }) =>
              crackers(sum(EXTRA_ROWS.map(([name]) => extras[name]))),
            )}
            onPress={() => extrasScreen.open()}
          />
        </Section>
      </ScreenPage>
    );
  });

  return {
    main,
    all: [main, expiringScreen, storiesScreen, modesScreen, perTurnScreen, extrasScreen],
  };
}
