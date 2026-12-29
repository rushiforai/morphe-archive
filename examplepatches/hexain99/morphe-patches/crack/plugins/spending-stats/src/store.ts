// What the screens show during a visit to the statistics. Five things load, and fail, on their own:
//
//   history    the year's charges: the total, the chart, and the stories. Read when the page opens.
//   payments   the money paid. Read when the page opens.
//   expiring   the crackers left, by when they expire. Read when the page opens.
//   links      which story each title is. Read when the list of stories opens.
//   breakdown  the modes and extras. Read when one of their lists opens, as it can take thousands of
//              messages.
//
// The last two are the chosen period's, and wait until the history covers it. Everything read but the
// crackers left is kept in the plugin's database, so a visit asks Crack only for what may have changed
// since the last one.
//
// Working out the breakdown keeps the app running, and goes on after the page closes: the visit ends once
// it is done or has failed. Logging out fails it, as Crack then refuses every request.
import { keepRunning } from '../../lib/background.ts';
import type { BackgroundHold } from '../../lib/background.ts';
import type { Orm } from '../../lib/database.ts';
import { errorMessage } from '../../lib/util.ts';
import type { Payment, SpendingApi } from './api.ts';
import { openChats } from './chats.ts';
import { readExpiring } from './expiring.ts';
import type { Expiring } from './expiring.ts';
import { openHistory } from './history.ts';
import { readPayments } from './payments.ts';
import { readPrices } from './prices.ts';
import { readReplies } from './replies.ts';
import { bars, barStarts, breakDown, stories, storyIds, sum, yearBefore } from './summary.ts';
import type { Bar, Breakdown, Period, Ranked } from './summary.ts';

export type Load<Value> =
  | { state: 'idle' }
  /** Asked for, but the history does not cover the period yet. */
  | { state: 'waiting' }
  | { state: 'loading'; progress?: { read: number; of: number } }
  | { state: 'failed' }
  | { state: 'ready'; value: Value };

export interface HistoryView {
  yearTotal: number;
  yearComplete: boolean;
  bars: Array<Bar>;
  periodTotal: number;
  periodComplete: boolean;
  stories: Array<Ranked>;
  failed: boolean;
}

export interface Snapshot {
  period: Period;
  history: HistoryView;
  payments: Load<{ year: number; period: number }>;
  expiring: Load<Expiring>;
  /** The IDs of the stories with a title. Several when different stories share it. */
  links: Load<ReadonlyMap<string, ReadonlySet<string>>>;
  breakdown: Load<Breakdown>;
}

type History = Awaited<ReturnType<typeof openHistory>>;

const IDLE = { state: 'idle' } as const;

/** Work that ends quietly when it is started again or stopped. */
function task(work: (isCurrent: () => boolean) => Promise<void>, onFail: (error: unknown) => void) {
  let running: object | undefined;
  return {
    start() {
      const own = {};
      running = own;
      const isCurrent = () => running === own;
      work(isCurrent).catch((error: unknown) => {
        if (isCurrent()) {
          running = undefined;
          onFail(error);
        }
      });
    },
    stop() {
      running = undefined;
    },
  };
}

/** What several loads need: read for the first that asks, and again only after it failed. */
function shared<Value>(read: (isCurrent: () => boolean) => Promise<Value>) {
  let running: object | undefined;
  let value: Promise<Value> | undefined;
  return {
    get(): Promise<Value> {
      if (!value) {
        const own = {};
        running = own;
        const isCurrent = () => running === own;
        value = read(isCurrent);
        value.catch(() => {
          if (isCurrent()) {
            value = undefined;
          }
        });
      }
      return value;
    },
    reset() {
      running = undefined;
      value = undefined;
    },
  };
}

export type SpendingStore = ReturnType<typeof spendingStore>;

export function spendingStore(
  api: SpendingApi,
  orm: Orm,
  ready: Promise<void>,
  onError: (message: string) => void,
) {
  const listeners = new Set<() => void>();
  let now = Date.now();
  let ledger: History | undefined;
  /** Whether this visit has read the charges made since the last one. */
  let refreshed = false;
  let paid: Array<Payment> = [];
  let chatsSince: ReturnType<typeof openChats> | undefined;
  let snapshot = blank('week');
  /** Keeps the app running while the breakdown is worked out. */
  let hold: BackgroundHold | undefined;
  /** How many pages show this visit: two quick presses on the row open two. */
  let pages = 0;
  /** Whether the last page closed before the breakdown was done. */
  let left = false;

  function historyView(period: Period, failed: boolean): HistoryView {
    const starts = barStarts(period, now);
    const charges = ledger?.since(starts[0]) ?? [];
    return {
      yearTotal: sum(ledger?.since(yearBefore(now)) ?? []),
      yearComplete: refreshed && !!ledger?.complete,
      bars: bars(starts, charges),
      periodTotal: sum(charges),
      periodComplete: refreshed && !!ledger?.covers(starts[0]),
      stories: stories(charges),
      failed,
    };
  }

  function blank(period: Period): Snapshot {
    return {
      period,
      history: historyView(period, false),
      payments: IDLE,
      expiring: IDLE,
      links: IDLE,
      breakdown: IDLE,
    };
  }

  /** Whether the breakdown is being worked out, or will be once the history covers the period. */
  function isBreakingDown() {
    const { breakdown: load, history: view } = snapshot;
    return load.state === 'loading' || (load.state === 'waiting' && !view.failed);
  }

  function updateHold() {
    if (!isBreakingDown()) {
      hold?.release();
      hold = undefined;
      return;
    }
    hold ??= keepRunning('통계 계산 중');
    const { breakdown: load } = snapshot;
    if (load.state === 'loading' && load.progress) {
      const { read, of } = load.progress;
      hold.progress(`채팅방 ${read}/${of} 확인 중`, read, of);
    } else {
      hold.progress(
        load.state === 'waiting' ? '이용내역을 불러오는 중' : '채팅방 목록을 불러오는 중',
      );
    }
  }

  function update(fields: Partial<Snapshot>) {
    snapshot = { ...snapshot, ...fields };
    updateHold();
    listeners.forEach((listener) => listener());
    if (left && !isBreakingDown()) {
      close();
    }
  }

  function showHistory(failed = false) {
    update({ history: historyView(snapshot.period, failed) });
    startWaiting();
  }

  function startWaiting() {
    if (!snapshot.history.periodComplete) {
      return;
    }
    if (snapshot.links.state === 'waiting') {
      update({ links: { state: 'loading' } });
      links.start();
    }
    if (snapshot.breakdown.state === 'waiting') {
      update({ breakdown: { state: 'loading' } });
      breakdown.start();
    }
  }

  function moneyOf(period: Period): Snapshot['payments'] {
    const since = (from: number) => sum(paid.filter(({ at }) => at >= from));
    return {
      state: 'ready',
      value: { year: since(yearBefore(now)), period: since(barStarts(period, now)[0]) },
    };
  }

  const account = shared(async () => {
    const [id] = await Promise.all([api.account(), ready]);
    return id;
  });

  /** The chats with the period's stories. */
  const periodChats = shared(async (isCurrent) => {
    const { bars: shown, stories: charged } = snapshot.history;
    if (!charged.length) {
      return [];
    }
    chatsSince ??= openChats(api, orm, await account.get());
    const titles = new Set(charged.map(({ name }) => name));
    const used = await chatsSince(shown[0].from, isCurrent);
    return used.filter(({ story }) => titles.has(story));
  });

  const history = task(
    async (isCurrent) => {
      if (!ledger) {
        const id = await account.get();
        const opened = await openHistory(orm, id);
        if (!isCurrent()) {
          return;
        }
        ledger = opened;
        showHistory();
      }
      const own = ledger;
      if (!refreshed) {
        await own.refresh(api, isCurrent);
        if (!isCurrent()) {
          return;
        }
        refreshed = true;
        showHistory();
      }
      if (!own.complete) {
        await own.readOlder(api, isCurrent, () => showHistory());
      }
    },
    (error) => {
      onError(`Cannot read the usage history: ${errorMessage(error)}`);
      showHistory(true);
    },
  );

  const payments = task(
    async (isCurrent) => {
      const all = await readPayments(api, orm, await account.get(), isCurrent);
      if (isCurrent()) {
        paid = all;
        update({ payments: moneyOf(snapshot.period) });
      }
    },
    (error) => {
      onError(`Cannot read the payments: ${errorMessage(error)}`);
      update({ payments: { state: 'failed' } });
    },
  );

  const expiring = task(
    async (isCurrent) => {
      const value = await readExpiring(api, now, isCurrent);
      if (isCurrent()) {
        update({ expiring: { state: 'ready', value } });
      }
    },
    (error) => {
      onError(`Cannot read the expiring crackers: ${errorMessage(error)}`);
      update({ expiring: { state: 'failed' } });
    },
  );

  const links = task(
    async (isCurrent) => {
      const used = await periodChats.get();
      if (isCurrent()) {
        update({ links: { state: 'ready', value: storyIds(used) } });
      }
    },
    (error) => {
      onError(`Cannot read the stories of the chats: ${errorMessage(error)}`);
      update({ links: { state: 'failed' } });
    },
  );

  const breakdown = task(
    async (isCurrent) => {
      if (!ledger) {
        return;
      }
      const start = snapshot.history.bars[0].from;
      const charges = ledger.since(start);
      const id = ledger.account;
      const [{ modes, notePrice }, used] = await Promise.all([
        readPrices(api, orm, id),
        periodChats.get(),
      ]);
      const progress = (read: number) => {
        if (isCurrent()) {
          update({ breakdown: { state: 'loading', progress: { read, of: used.length } } });
        }
      };
      progress(0);
      const replies = await readReplies(api, orm, id, start, used, isCurrent, progress);
      if (isCurrent()) {
        const value = breakDown(charges, replies, modes, notePrice);
        update({ breakdown: { state: 'ready', value } });
      }
    },
    (error) => {
      onError(`Cannot read the replies: ${errorMessage(error)}`);
      update({ breakdown: { state: 'failed' } });
    },
  );

  function stopPeriod() {
    links.stop();
    breakdown.stop();
    periodChats.reset();
  }

  function loadHistory() {
    showHistory();
    history.start();
  }

  function loadPayments() {
    update({ payments: { state: 'loading' } });
    payments.start();
  }

  function loadExpiring() {
    update({ expiring: { state: 'loading' } });
    expiring.start();
  }

  /** Forgets the visit, except for what is in the database. */
  function reset(period: Period, breakdownLoad: Snapshot['breakdown']) {
    left = false;
    history.stop();
    payments.stop();
    expiring.stop();
    stopPeriod();
    account.reset();
    chatsSince = undefined;
    ledger = undefined;
    refreshed = false;
    paid = [];
    now = Date.now();
    update({ ...blank(period), breakdown: breakdownLoad });
  }

  function close() {
    reset('week', IDLE);
  }

  return {
    subscribe: (listener: () => void) => {
      listeners.add(listener);
      return () => {
        listeners.delete(listener);
      };
    },
    snapshot: () => snapshot,
    /**
     * Starts a visit, from nothing: the account may be another one than before. A breakdown the last
     * visit left running is started again, and goes on from what is in the database.
     */
    open() {
      pages++;
      if (left) {
        reset(snapshot.period, { state: 'waiting' });
      } else {
        close();
      }
      loadHistory();
      loadPayments();
      loadExpiring();
    },
    /** Ends the visit with its last page, once a breakdown being worked out is done. */
    leave() {
      pages--;
      if (pages) {
        return;
      }
      if (isBreakingDown()) {
        left = true;
      } else {
        close();
      }
    },
    /** Ends the visit now. What was read stays in the database. */
    close,
    choose(period: Period) {
      stopPeriod();
      update({
        period,
        history: historyView(period, snapshot.history.failed),
        payments: snapshot.payments.state === 'ready' ? moneyOf(period) : snapshot.payments,
        links: IDLE,
        breakdown: IDLE,
      });
    },
    /** Each of these also tries again after a failure, going on from what was read. */
    loadHistory,
    loadPayments,
    loadExpiring,
    loadLinks() {
      if (snapshot.links.state === 'idle' || snapshot.links.state === 'failed') {
        update({ links: { state: 'waiting' } });
        startWaiting();
      }
    },
    loadBreakdown() {
      if (snapshot.breakdown.state === 'idle' || snapshot.breakdown.state === 'failed') {
        update({ breakdown: { state: 'waiting' } });
        startWaiting();
      }
    },
  };
}
