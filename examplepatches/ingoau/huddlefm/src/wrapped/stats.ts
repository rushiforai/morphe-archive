// Per-person Wrapped stats from HuddleFM's own records: the SQLite store and the audit log
// (audit.jsonl).
import type { Database } from "bun:sqlite";

export type AuditEvent = {
  time: string;
  event: string;
  actor?: { id?: string; name?: string };
  sessionId?: string;
  trackId?: string;
  title?: string;
  artist?: string;
  requesterId?: string;
  origin?: string;
  capability?: string;
  actionId?: string;
  reason?: string;
  volume?: number;
  previous?: unknown;
  mode?: string;
  kind?: string;
  detach?: boolean;
  /** Seconds since the epoch, filled in on load. */
  t: number;
};

export type Profile = {
  id: string;
  name?: string;
  realName?: string;
  avatar?: string;
  tz?: string;
  isBot?: boolean;
};

export type Sources = {
  db: Database;
  audit: AuditEvent[];
  botUserId: string;
  year: number;
  users?: Record<string, Profile>;
  excludedUserIds?: ReadonlySet<string>;
  /** Wrapped covers this window; derived from the year's data when omitted. */
  period?: { from: string; to: string };
};

export type Person = {
  id: string;
  name: string;
  realName: string;
  avatar?: string;
  count?: number;
};

export type UserStats = {
  year: number;
  user: Person;
  tz: string;
  period: { from: string; to: string };
  totals: {
    minutes: number;
    plays: number;
    distinctSongs: number;
    artists: number;
    huddles: number;
    huddleHours: number;
    added: number;
    rank: number;
    listeners: number;
  };
  topArtists: { name: string; adds: number; artwork?: string }[];
  topSongs: { title: string; artist: string; adds: number; artwork?: string }[];
  records: {
    longestHuddle?: {
      seconds: number;
      date: string;
      songs: number;
      people: Person[];
      peopleCount: number;
    };
    mostAdds?: { count: number; date: string };
    longestSong?: { title: string; artist: string; seconds: number };
  };
  timing: {
    hours: number[];
    weekdays: number[];
    months: Record<string, number>;
    latest?: { title: string; artist: string; time: string };
  };
  humanVsAlgo: { human: number; algorithm: number; yours: number };
  skippedYou: {
    count: number;
    ofPlayed: number;
    self: number;
    topSkipper?: Person;
    mostSkipped?: { title: string; artist: string; count: number };
  };
  controls: Record<
    | "skips"
    | "skipsAutoplay"
    | "volume"
    | "volumeUp"
    | "volumeDown"
    | "removed"
    | "removedOthers"
    | "seeks"
    | "reorders"
    | "shuffles"
    | "cleared"
    | "previous"
    | "paused"
    | "liked"
    | "playSomething"
    | "hostClaimed"
    | "videoMode",
    number
  >;
  communism: {
    you: number;
    everyone: number;
    rank?: number;
    comrades: number;
  };
  /** Denied actions by capability, most first. "outside" means outside the huddle. */
  denied: [string, number][];
  deniedEveryone: [string, number][];
  people: { buddies: Person[]; dj?: Person };
};

export function parseAuditLine(line: string): AuditEvent | undefined {
  try {
    const parsed: unknown = JSON.parse(line);
    if (!parsed || typeof parsed !== "object") return undefined;
    const event = parsed as AuditEvent;
    if (typeof event.time !== "string" || typeof event.event !== "string")
      return undefined;
    if (
      event.actor !== undefined &&
      (typeof event.actor !== "object" ||
        event.actor === null ||
        (event.actor.id !== undefined && typeof event.actor.id !== "string") ||
        (event.actor.name !== undefined &&
          typeof event.actor.name !== "string"))
    ) {
      return undefined;
    }
    const t = Date.parse(event.time) / 1000;
    if (!Number.isFinite(t)) return undefined;
    event.t = t;
    return event;
  } catch {
    return undefined;
  }
}

export function parseAuditLog(contents: string): AuditEvent[] {
  const events: AuditEvent[] = [];
  for (const line of contents.split("\n")) {
    if (!line.trim()) continue;
    const event = parseAuditLine(line);
    if (event) events.push(event);
  }
  return events;
}

type Play = {
  trackId?: string;
  title: string;
  artist: string;
  requester?: string;
  origin?: string;
  start: number;
  end: number;
  skippedBy?: string;
  secs: number;
  /** Unpaused intervals while the track was playing. */
  segments: [number, number][];
};

const END_EVENTS = new Set([
  "track.finished",
  "track.skipped",
  "track.removed",
  "track.previous",
  "track.failed",
]);
const ARTIST_SPLIT = /,\s+|\s+&\s+|\s+feat\.?\s+|\s+ft\.?\s+|\s+x\s+/i;
const NOT_ARTISTS = new Set([
  "various artists",
  "unknown artist",
  "unknown",
  "",
]);
/** Tracks longer than this are films, mixes or streams, not songs. */
const LONGEST_SONG = 20 * 60;

export function artistsOf(artist: string) {
  const parts = artist
    .split(ARTIST_SPLIT)
    .map((part) => part.trim())
    .filter(Boolean);
  return parts.length ? parts : [artist || "Unknown"];
}

/** Map counter that keeps first-seen order for ties, like Python's Counter.most_common. */
class Tally<K> extends Map<K, number> {
  add(key: K, by = 1) {
    this.set(key, (this.get(key) ?? 0) + by);
  }
  top(n = Infinity): [K, number][] {
    return [...this].sort((a, b) => b[1] - a[1]).slice(0, n);
  }
  total() {
    let sum = 0;
    for (const value of this.values()) sum += value;
    return sum;
  }
}

/** Local wall-clock parts and an ISO string with offset, for a timestamp in a time zone. */
export function zoned(seconds: number, timeZone: string) {
  let formatter: Intl.DateTimeFormat;
  try {
    formatter = new Intl.DateTimeFormat("en-US", {
      timeZone,
      hourCycle: "h23",
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      second: "2-digit",
      weekday: "short",
    });
  } catch {
    formatter = new Intl.DateTimeFormat("en-US", {
      timeZone: "UTC",
      hourCycle: "h23",
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      second: "2-digit",
      weekday: "short",
    });
  }
  const parts = Object.fromEntries(
    formatter
      .formatToParts(new Date(seconds * 1000))
      .map((part) => [part.type, part.value]),
  ) as Record<string, string>;
  const [year, month, day, hour, minute, second] = [
    "year",
    "month",
    "day",
    "hour",
    "minute",
    "second",
  ].map((key) => Number(parts[key]));
  const local = Date.UTC(year!, month! - 1, day!, hour!, minute!, second!);
  const offset = Math.round((local - Math.floor(seconds) * 1000) / 60000);
  const sign = offset < 0 ? "-" : "+";
  const pad = (value: number) => String(value).padStart(2, "0");
  return {
    hour: hour!,
    minute: minute!,
    /** Monday is 0. */
    weekday: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"].indexOf(
      parts.weekday!,
    ),
    month: `${year}-${pad(month!)}`,
    iso:
      `${year}-${pad(month!)}-${pad(day!)}T${pad(hour!)}:${pad(minute!)}:${pad(second!)}` +
      `${sign}${pad(Math.floor(Math.abs(offset) / 60))}:${pad(Math.abs(offset) % 60)}`,
  };
}

export class WrappedStats {
  private readonly users: Record<string, Profile>;
  private readonly bot: string;
  private readonly excluded: Set<string>;
  private readonly year: number;
  private readonly audit: AuditEvent[];
  private readonly explicitPeriod?: { from: string; to: string };
  private readonly minT: number;
  private readonly maxT: number;
  private readonly names = new Map<string, string>();
  private readonly eventsBySession = new Map<string, AuditEvent[]>();
  private readonly participants = new Map<string, Set<string>>();
  private readonly bounds = new Map<string, [number, number]>();
  private readonly plays = new Map<string, Play[]>();
  private readonly presenceSessions = new Set<string>();
  private readonly presence = new Map<
    string,
    Map<string, [number, number][]>
  >();
  private readonly userSessions = new Map<string, Set<string>>();
  private readonly trackPlaySessions = new Set<string>();
  /** Tracks that started playing; a song queued and then removed or cleared never counts as added. */
  private readonly startedTracks = new Set<string>();
  private readonly heardTimes = new Map<string, Map<string, number[]>>();
  private readonly deletedAllAt = new Map<string, number>();
  private readonly deletedPlaysAt = new Map<string, number>();
  private readonly deletedAddedAt = new Map<string, number>();
  private readonly deletedSkipsAt = new Map<string, number>();
  private readonly deletedLikesAt = new Map<string, number>();
  private readonly minutesAll = new Map<string, number>();
  private readonly tracks: {
    id: string;
    requester_id: string;
    title: string;
    artist: string;
    duration: number | null;
    automatic: number;
    live: number;
  }[];

  constructor(private readonly src: Sources) {
    this.users = src.users ?? {};
    this.bot = src.botUserId;
    this.excluded = new Set(src.excludedUserIds ?? []);
    this.year = src.year;
    const yearStart = Date.UTC(this.year, 0, 1) / 1000;
    const yearEnd = Date.UTC(this.year + 1, 0, 1) / 1000;
    const { db } = src;
    this.audit = src.audit.filter((e) => e.t >= yearStart && e.t < yearEnd);

    // Track data.deleted cutoffs across the entire audit log so a deletion
    // recorded even in a later year still hides earlier history.
    const bumpCutoff = (map: Map<string, number>, uid: string, t: number) => {
      const prev = map.get(uid);
      if (prev === undefined || t > prev) map.set(uid, t);
    };
    for (const event of src.audit) {
      if (event.event === "track.started" && event.trackId)
        this.startedTracks.add(event.trackId);
      if (event.event !== "data.deleted" || !event.actor?.id) continue;
      const uid = event.actor.id;
      if (event.kind === "all") {
        bumpCutoff(this.deletedAllAt, uid, event.t);
        bumpCutoff(this.deletedPlaysAt, uid, event.t);
        bumpCutoff(this.deletedAddedAt, uid, event.t);
        bumpCutoff(this.deletedSkipsAt, uid, event.t);
        bumpCutoff(this.deletedLikesAt, uid, event.t);
      } else if (event.kind === "plays") {
        bumpCutoff(this.deletedPlaysAt, uid, event.t);
      } else if (event.kind === "added") {
        bumpCutoff(this.deletedAddedAt, uid, event.t);
      } else if (event.kind === "skips") {
        bumpCutoff(this.deletedSkipsAt, uid, event.t);
      } else if (event.kind === "likes") {
        bumpCutoff(this.deletedLikesAt, uid, event.t);
      }
    }

    for (const event of this.audit) {
      const actor = typeof event.actor?.id === "string" ? event.actor.id : "";
      if (isSlackUserId(actor) && typeof event.actor?.name === "string")
        this.names.set(actor, event.actor.name);
      if (!event.sessionId) continue;
      const list = this.eventsBySession.get(event.sessionId) ?? [];
      list.push(event);
      this.eventsBySession.set(event.sessionId, list);
    }

    const sessions = new Map(
      db
        .query<{ id: string; creator_id: string; created_at: number }, []>(
          "select id, creator_id, created_at from sessions",
        )
        .all()
        .map((row) => [row.id, row]),
    );
    const member = (session: string, user: string) => {
      if (user === this.bot || this.excluded.has(user)) return;
      const set = this.participants.get(session) ?? new Set<string>();
      set.add(user);
      this.participants.set(session, set);
    };
    for (const row of db
      .query<{ session_id: string; user_id: string }, []>(
        "select session_id, user_id from session_participants",
      )
      .all())
      member(row.session_id, row.user_id);
    for (const [id, session] of sessions) member(id, session.creator_id);
    for (const [id, events] of this.eventsBySession)
      for (const event of events) {
        if (event.event === "action.denied" && event.reason === "not in huddle")
          continue;
        const actor = typeof event.actor?.id === "string" ? event.actor.id : "";
        if (isSlackUserId(actor)) member(id, actor);
      }

    // The audit trail bounds a session; SQLite's updated_at drifts when a session is touched after it ends.
    let minT = Infinity;
    let maxT = -Infinity;
    for (const id of new Set([
      ...sessions.keys(),
      ...this.eventsBySession.keys(),
    ])) {
      const events = this.eventsBySession.get(id) ?? [];
      let minEventT = Infinity;
      let maxEventT = -Infinity;
      let startedT: number | undefined;
      let lastEnded: { t: number; idx: number } | undefined;
      let lastResumed: { t: number; idx: number } | undefined;
      for (let i = 0; i < events.length; i++) {
        const event = events[i]!;
        if (event.t < minEventT) minEventT = event.t;
        if (event.t > maxEventT) maxEventT = event.t;
        if (event.event === "session.started" && startedT === undefined)
          startedT = event.t;
        if (
          event.event === "session.ended" &&
          (!lastEnded || event.t >= lastEnded.t)
        )
          lastEnded = { t: event.t, idx: i };
        if (
          event.event === "session.resumed" &&
          (!lastResumed || event.t >= lastResumed.t)
        )
          lastResumed = { t: event.t, idx: i };
      }
      const row = sessions.get(id);
      const start =
        startedT ??
        (Number.isFinite(minEventT) ? minEventT : undefined) ??
        (row ? row.created_at / 1000 : undefined);
      const resumedAfterEnd =
        lastEnded &&
        lastResumed &&
        (lastResumed.t > lastEnded.t ||
          (lastResumed.t === lastEnded.t && lastResumed.idx > lastEnded.idx));
      const end =
        lastEnded && !resumedAfterEnd
          ? lastEnded.t
          : Number.isFinite(maxEventT)
            ? maxEventT
            : undefined;
      if (
        start &&
        end &&
        end >= start &&
        start >= yearStart &&
        start < yearEnd
      ) {
        this.bounds.set(id, [start, end]);
        if (start < minT) minT = start;
        if (end > maxT) maxT = end;
      }
    }
    for (const event of this.audit) {
      if (event.t < minT) minT = event.t;
      if (event.t > maxT) maxT = event.t;
    }
    this.explicitPeriod = src.period;
    this.minT = minT;
    this.maxT = Number.isFinite(maxT) ? Math.min(maxT, yearEnd - 1) : maxT;

    const durations = new Map(
      db
        .query<{ id: string; duration: number | null }, []>(
          "select id, duration from tracks",
        )
        .all()
        .map((row) => [row.id, row.duration]),
    );
    this.tracks = db
      .query<(typeof this.tracks)[number], [number, number]>(
        "select id, requester_id, title, artist, duration, automatic, live from tracks where created_at >= ? and created_at < ?",
      )
      .all(yearStart * 1000, yearEnd * 1000);

    // Every play, from track.started to whatever ended it, excluding paused time.
    for (const [id, events] of this.eventsBySession) {
      const list: Play[] = [];
      let open: (Play & { resumedAt: number; paused: boolean }) | undefined;
      const close = (end: number) => {
        if (!open) return;
        if (!open.paused) {
          if (end > open.resumedAt) open.segments.push([open.resumedAt, end]);
          open.secs += Math.max(0, end - open.resumedAt);
        }
        open.end = end;
        list.push(open);
        open = undefined;
      };
      for (const event of events) {
        if (event.event === "track.started") {
          close(event.t);
          open = {
            trackId: event.trackId,
            title: event.title ?? "",
            artist: event.artist ?? "",
            requester: event.requesterId,
            origin: event.origin,
            start: event.t,
            end: event.t,
            secs: 0,
            segments: [],
            resumedAt: event.t,
            paused: false,
          };
        } else if (open && event.event === "playback.paused" && !open.paused) {
          if (event.t > open.resumedAt)
            open.segments.push([open.resumedAt, event.t]);
          open.secs += Math.max(0, event.t - open.resumedAt);
          open.paused = true;
        } else if (open && event.event === "playback.resumed" && open.paused) {
          open.resumedAt = event.t;
          open.paused = false;
        } else if (
          open &&
          END_EVENTS.has(event.event) &&
          event.trackId === open.trackId
        ) {
          if (event.event === "track.skipped") open.skippedBy = event.actor?.id;
          close(event.t);
        } else if (
          open &&
          (event.event === "session.ended" ||
            event.event === "session.suspended")
        ) {
          close(event.t);
        }
      }
      if (open) close(this.bounds.get(id)?.[1] ?? open.start);
      for (const play of list) {
        const duration = play.trackId ? durations.get(play.trackId) : undefined;
        let secs = Math.max(0, play.secs);
        if (duration) secs = Math.min(secs, duration + 5);
        play.secs = Math.min(secs, 3 * 3600);
        let remaining = play.secs;
        const trimmed: [number, number][] = [];
        for (const [segStart, segEnd] of play.segments) {
          if (remaining <= 0) break;
          const take = Math.min(segEnd - segStart, remaining);
          if (take > 0) {
            trimmed.push([segStart, segStart + take]);
            remaining -= take;
          }
        }
        play.segments = trimmed;
      }
      this.plays.set(id, list);
    }

    // Pre-year lifecycle & presence events for sessions that span midnight on Jan 1.
    const preYearBySession = new Map<string, AuditEvent[]>();
    for (const event of src.audit) {
      if (event.t >= yearStart || !event.sessionId) continue;
      if (!this.eventsBySession.has(event.sessionId)) continue;
      if (
        event.event !== "member.joined" &&
        event.event !== "member.left" &&
        event.event !== "session.ended" &&
        event.event !== "session.suspended" &&
        event.event !== "session.resumed"
      )
        continue;
      const list = preYearBySession.get(event.sessionId) ?? [];
      list.push(event);
      preYearBySession.set(event.sessionId, list);
    }

    // Durable audio join/leave intervals per session, when recorded.
    for (const [id, events] of this.eventsBySession) {
      const bound = this.bounds.get(id);
      if (!bound) continue;
      const [boundStart, boundEnd] = bound;
      const preYear = preYearBySession.get(id) ?? [];
      const ordered = [...preYear, ...events].sort((a, b) => a.t - b.t);
      let hasPresence = false;
      let sawSessionEnd = false;
      const open = new Map<string, number>();
      const byUser = new Map<string, [number, number][]>();
      const recordInterval = (uid: string, start: number, end: number) => {
        const from = Math.max(start, boundStart);
        const to = Math.min(end, boundEnd);
        if (to <= from) return;
        const list = byUser.get(uid) ?? [];
        const prev = list.at(-1);
        if (prev && from <= prev[1]) prev[1] = Math.max(prev[1], to);
        else list.push([from, to]);
        byUser.set(uid, list);
      };
      const shouldCloseOnSuspend = (index: number, event: AuditEvent) => {
        if (event.detach === true) return false;
        if (event.detach === false || event.reason === "auto_rejoin")
          return true;
        // Legacy log without `detach`: close if the session never resumed, or
        // if an already-open user emits a fresh `member.joined` before the next
        // suspend/end (indicating a new media process rather than a reattach).
        let sawResume = false;
        for (let j = index + 1; j < ordered.length; j++) {
          const next = ordered[j]!;
          if (
            next.event === "session.ended" ||
            next.event === "session.suspended"
          )
            break;
          if (next.event === "session.resumed") {
            sawResume = true;
            continue;
          }
          if (next.event === "member.joined") {
            const uid = typeof next.actor?.id === "string" ? next.actor.id : "";
            if (open.has(uid)) return true;
          }
        }
        return !sawResume;
      };
      for (let i = 0; i < ordered.length; i++) {
        const event = ordered[i]!;
        if (event.event === "member.joined" || event.event === "member.left") {
          hasPresence = true;
          const uid = typeof event.actor?.id === "string" ? event.actor.id : "";
          if (!isSlackUserId(uid) || uid === this.bot || this.excluded.has(uid))
            continue;
          if (event.event === "member.joined") {
            if (!open.has(uid)) open.set(uid, event.t);
          } else if (open.has(uid)) {
            const joinedAt = open.get(uid)!;
            open.delete(uid);
            recordInterval(uid, joinedAt, event.t);
          } else if (!byUser.has(uid) && !sawSessionEnd) {
            recordInterval(uid, boundStart, event.t);
          }
        } else if (event.event === "session.ended") {
          sawSessionEnd = true;
          for (const [uid, joinedAt] of open)
            recordInterval(uid, joinedAt, event.t);
          open.clear();
        } else if (
          event.event === "session.suspended" &&
          shouldCloseOnSuspend(i, event)
        ) {
          for (const [uid, joinedAt] of open)
            recordInterval(uid, joinedAt, event.t);
          open.clear();
        }
      }
      for (const [uid, joinedAt] of open)
        recordInterval(uid, joinedAt, boundEnd);
      if (hasPresence) {
        this.presenceSessions.add(id);
        this.presence.set(id, byUser);
        for (const uid of byUser.keys()) member(id, uid);
      }
    }

    // track_plays says who was actually there for each song when recorded.
    const hasPlayedAt = db
      .query<{ name: string }, []>("pragma table_info(track_plays)")
      .all()
      .some((col) => col.name === "played_at");
    for (const row of db
      .query<
        {
          session_id: string;
          user_id: string;
          title: string;
          artist: string;
          played_at?: number;
        },
        []
      >(
        hasPlayedAt
          ? "select session_id, user_id, title, artist, played_at from track_plays"
          : "select session_id, user_id, title, artist from track_plays",
      )
      .all()) {
      this.trackPlaySessions.add(row.session_id);
      let byKey = this.heardTimes.get(row.user_id);
      if (!byKey) {
        byKey = new Map();
        this.heardTimes.set(row.user_id, byKey);
      }
      const key = heardKey(row.session_id, row.title, row.artist);
      const list = byKey.get(key) ?? [];
      list.push(row.played_at ? row.played_at / 1000 : 0);
      byKey.set(key, list);
    }

    for (const [id, people] of this.participants) {
      const bound = this.bounds.get(id);
      if (!bound) continue;
      for (const user of people) {
        if (bound[1] <= (this.deletedAllAt.get(user) ?? -Infinity)) continue;
        if (
          this.presenceSessions.has(id) &&
          this.sessionSecondsFor(id, user) <= 0
        )
          continue;
        const set = this.userSessions.get(user) ?? new Set<string>();
        set.add(id);
        this.userSessions.set(user, set);
      }
    }
    this.rankListeners();
  }

  private rankListeners() {
    this.minutesAll.clear();
    for (const user of this.userSessions.keys()) {
      if (!isSlackUserId(user) || this.isExcluded(user)) continue;
      const mins = sum(this.heard(user).map(([, play]) => play.secs)) / 60;
      if (mins > 0) this.minutesAll.set(user, mins);
    }
  }

  /** Everyone who was in a huddle this year and isn't excluded, such as the people a page can name. */
  listeners() {
    return [...this.userSessions.keys()].filter(
      (user) => isSlackUserId(user) && !this.isExcluded(user),
    );
  }

  /** Leaves more people out, such as bots found after the stats were built, and ranks the rest again. */
  exclude(users: Iterable<string>) {
    let changed = false;
    for (const user of users) {
      if (this.excluded.has(user)) continue;
      this.excluded.add(user);
      changed = true;
    }
    if (changed) this.rankListeners();
  }

  private isExcluded(user: string) {
    return (
      user === this.bot ||
      this.excluded.has(user) ||
      Boolean(this.users[user]?.isBot)
    );
  }

  private presenceIntervals(
    sessionId: string,
    user: string,
    cutoff = -Infinity,
  ): [number, number][] | undefined {
    if (!this.presenceSessions.has(sessionId)) return undefined;
    const intervals = this.presence.get(sessionId)?.get(user) ?? [];
    if (cutoff === -Infinity) return intervals;
    const filtered: [number, number][] = [];
    for (const [start, end] of intervals) {
      if (end <= cutoff) continue;
      filtered.push([Math.max(start, cutoff), end]);
    }
    return filtered;
  }

  private sessionSecondsFor(sessionId: string, user: string) {
    const intervals = this.presenceIntervals(
      sessionId,
      user,
      this.deletedAllAt.get(user) ?? -Infinity,
    );
    if (intervals !== undefined) return sum(intervals.map(span));
    return span(this.bounds.get(sessionId)!);
  }

  /** Songs this person was around for: real join/leave intervals when recorded, otherwise track_plays or every play in their huddles. */
  private heard(user: string): [string, Play][] {
    const out: [string, Play][] = [];
    const playsCutoff = this.deletedPlaysAt.get(user) ?? -Infinity;
    const byKey = this.heardTimes.get(user);
    for (const id of this.userSessions.get(user) ?? []) {
      const remaining = new Map<string, number[]>();
      const presence = this.presenceIntervals(id, user, playsCutoff);
      const tracked = this.trackPlaySessions.has(id);
      for (const play of this.plays.get(id) ?? []) {
        if (play.start <= playsCutoff) continue;
        if (play.secs < 20) continue;
        if (presence !== undefined) {
          const secs = Math.min(
            overlapSeconds(play.segments, presence),
            play.secs,
          );
          if (secs < 20) continue;
          out.push([id, secs === play.secs ? play : { ...play, secs }]);
          continue;
        }
        if (tracked) {
          const key = heardKey(id, play.title, play.artist);
          let times = remaining.get(key);
          if (!times) {
            times = [...(byKey?.get(key) ?? [])];
            remaining.set(key, times);
          }
          if (!times.length) continue;
          const exactIdx = times.findIndex(
            (ts) => ts === 0 || (ts >= play.start - 5 && ts <= play.end + 120),
          );
          if (exactIdx === -1) continue;
          times.splice(exactIdx, 1);
        }
        out.push([id, play]);
      }
    }
    return out;
  }

  private person(id: string, count?: number, override?: Profile): Person {
    const profile = override ?? this.users[id];
    return {
      id,
      name: profile?.name || this.names.get(id) || id,
      realName: profile?.realName || profile?.name || this.names.get(id) || id,
      avatar: profile?.avatar,
      ...(count === undefined ? {} : { count }),
    };
  }

  private artworkForSong(title: string, artist: string) {
    return (
      this.src.db
        .query<{ artwork: string }, [string, string]>(
          "select artwork from tracks where lower(title) = ? and lower(artist) = ? and artwork is not null limit 1",
        )
        .get(title.toLowerCase(), artist.toLowerCase())?.artwork ?? undefined
    );
  }

  private artworkForArtist(artist: string) {
    const escaped = artist
      .replaceAll("\\", "\\\\")
      .replaceAll("%", "\\%")
      .replaceAll("_", "\\_");
    return (
      this.src.db
        .query<{ artwork: string }, [string]>(
          "select artwork from tracks where artist like ? escape '\\' and artwork is not null group by artwork order by count(*) desc limit 1",
        )
        .get(`%${escaped}%`)?.artwork ?? undefined
    );
  }

  forUser(uid: string, userProfile?: Profile): UserStats {
    const tz = userProfile?.tz || this.users[uid]?.tz || "UTC";
    const allCutoff = this.deletedAllAt.get(uid) ?? -Infinity;
    const addedCutoff = this.deletedAddedAt.get(uid) ?? -Infinity;
    const skipsCutoff = this.deletedSkipsAt.get(uid) ?? -Infinity;
    const likesCutoff = this.deletedLikesAt.get(uid) ?? -Infinity;
    const mine = this.audit.filter(
      (e) => e.actor?.id === uid && e.t > allCutoff,
    );
    const byType = new Tally<string>();
    for (const event of mine) byType.add(event.event);
    const count = (type: string) => byType.get(type) ?? 0;
    const heard = this.heard(uid);
    const minutes = sum(heard.map(([, play]) => play.secs)) / 60;
    const sessions = [...(this.userSessions.get(uid) ?? [])].sort(
      (a, b) => this.bounds.get(a)![0] - this.bounds.get(b)![0],
    );

    const artistSecs = new Tally<string>();
    const songSecs = new Tally<string>();
    const songs = new Set<string>();
    for (const [, play] of heard) {
      for (const artist of artistsOf(play.artist))
        artistSecs.add(artist, play.secs);
      const key = songKey(play.title, play.artist);
      songs.add(key);
      songSecs.add(key, play.secs);
    }

    // Records
    let longest: string | undefined;
    let longestSecs = 0;
    for (const id of sessions) {
      if (!this.plays.get(id)?.length) continue;
      const secs = this.sessionSecondsFor(id, uid);
      if (secs <= 0 && this.presenceSessions.has(id)) continue;
      if (!longest || secs > longestSecs) {
        longest = id;
        longestSecs = secs;
      }
    }
    const adds = mine.filter(
      (e) =>
        e.event === "track.added" &&
        e.t > addedCutoff &&
        !!e.trackId &&
        this.startedTracks.has(e.trackId),
    );
    const addsPerSession = new Tally<string>();
    for (const event of adds)
      if (event.sessionId) addsPerSession.add(event.sessionId);
    const [busiest] = addsPerSession.top(1);
    const songsOnly = this.tracks.filter(
      (t) =>
        t.requester_id === uid &&
        this.startedTracks.has(t.id) &&
        !t.automatic &&
        !t.live &&
        t.duration &&
        t.duration <= LONGEST_SONG,
    );
    const longestSong = songsOnly.reduce<
      (typeof songsOnly)[number] | undefined
    >(
      (best, t) => (!best || t.duration! > best.duration! ? t : best),
      undefined,
    );

    // Timing, in the person's own time zone
    const hours = Array<number>(24).fill(0);
    const weekdays = Array<number>(7).fill(0);
    const months = new Tally<string>();
    const yearPrefix = `${this.year}-`;
    for (const [, play] of heard) {
      const local = zoned(play.start, tz);
      hours[local.hour]! += play.secs / 60;
      weekdays[local.weekday]! += play.secs / 60;
      if (local.month.startsWith(yearPrefix))
        months.add(local.month, play.secs / 60);
    }
    let latest: { score: number; event: AuditEvent; iso: string } | undefined;
    for (const event of adds) {
      const local = zoned(event.t, tz);
      // Hours since 5am, so 1am counts as later than 11pm.
      const score = ((local.hour - 5 + 24) % 24) * 60 + local.minute;
      if (!latest || score > latest.score)
        latest = { score, event, iso: local.iso };
    }

    // Skips of this person's songs
    const myPlays = [...this.plays.values()]
      .flat()
      .filter(
        (p) =>
          p.requester === uid &&
          p.origin !== "autoplay" &&
          p.start > addedCutoff,
      );
    const skippedByOthers = myPlays.filter(
      (p) => p.skippedBy && p.skippedBy !== uid,
    );
    const skippers = new Tally<string>();
    const skippedTitles = new Tally<string>();
    for (const play of skippedByOthers) {
      if (
        play.skippedBy &&
        !this.isExcluded(play.skippedBy) &&
        play.end > (this.deletedSkipsAt.get(play.skippedBy) ?? -Infinity)
      )
        skippers.add(play.skippedBy);
      skippedTitles.add(JSON.stringify([play.title, play.artist]));
    }
    const [topSkipper] = skippers.top(1);
    const [mostSkipped] = skippedTitles.top(1);

    // Hands on the controls
    const volumes = mine.filter((e) => e.event === "volume.changed");
    const removed = mine.filter((e) => e.event === "track.removed");
    const skips = mine.filter(
      (e) => e.event === "track.skipped" && e.t > skipsCutoff,
    );

    const communismAll = new Tally<string>();
    for (const event of this.audit)
      if (
        event.event === "communism.started" &&
        event.actor?.id &&
        event.t > (this.deletedAllAt.get(event.actor.id) ?? -Infinity)
      )
        communismAll.add(event.actor.id);
    const communism = count("communism.started");
    const deniedKey = (e: AuditEvent) =>
      e.capability ||
      (e.reason === "not in huddle" ? "outside" : e.actionId || "other");
    const denied = new Tally<string>();
    for (const event of mine)
      if (event.event === "action.denied") denied.add(deniedKey(event));
    const deniedEveryone = new Tally<string>();
    for (const event of this.audit)
      if (
        event.event === "action.denied" &&
        event.t > (this.deletedAllAt.get(event.actor?.id ?? "") ?? -Infinity)
      )
        deniedEveryone.add(deniedKey(event));

    // People
    const buddies = new Tally<string>();
    for (const id of sessions) {
      const boundEnd = this.bounds.get(id)![1];
      for (const user of this.participants.get(id) ?? [])
        if (
          user !== uid &&
          !this.isExcluded(user) &&
          boundEnd > (this.deletedAllAt.get(user) ?? -Infinity) &&
          (!this.presenceSessions.has(id) ||
            this.sessionSecondsFor(id, user) > 0)
        )
          buddies.add(user);
    }
    const dj = new Tally<string>();
    for (const [, play] of heard)
      if (
        play.origin !== "autoplay" &&
        play.requester &&
        play.requester !== uid &&
        !this.isExcluded(play.requester) &&
        play.start > (this.deletedAddedAt.get(play.requester) ?? -Infinity)
      )
        dj.add(play.requester);
    const [topDj] = dj.top(1);

    // Top lists are what this person queued themselves and went on to play; ties go to whatever played longer.
    const addSongs = new Tally<string>();
    const addLabels = new Map<string, [string, string]>();
    const addArtists = new Tally<string>();
    for (const event of adds) {
      const title = event.title ?? "";
      const artist = event.artist ?? "";
      const key = songKey(title, artist);
      addSongs.add(key);
      addLabels.set(key, [title, artist]);
      for (const name of artistsOf(artist))
        if (!NOT_ARTISTS.has(name.toLowerCase())) addArtists.add(name);
    }
    const byAddsThenTime = (tally: Tally<string>, secs: Tally<string>) =>
      [...tally.keys()]
        .sort(
          (a, b) =>
            tally.get(b)! - tally.get(a)! ||
            (secs.get(b) ?? 0) - (secs.get(a) ?? 0),
        )
        .slice(0, 5);

    const everyone = [...this.minutesAll.values()];
    const longestInfo = longest
      ? this.longestHuddle(
          longest,
          uid,
          tz,
          heard.filter(([sessionId]) => sessionId === longest).length,
        )
      : undefined;

    const clampDate = (date: string) =>
      date < `${this.year}-01-01`
        ? `${this.year}-01-01`
        : date > `${this.year}-12-31`
          ? `${this.year}-12-31`
          : date;
    const period =
      this.explicitPeriod ??
      (Number.isFinite(this.minT) && Number.isFinite(this.maxT)
        ? {
            from: clampDate(zoned(this.minT, tz).iso.slice(0, 10)),
            to: clampDate(zoned(this.maxT, tz).iso.slice(0, 10)),
          }
        : { from: `${this.year}-01-01`, to: `${this.year}-12-31` });

    return {
      year: this.year,
      user: this.person(uid, undefined, userProfile),
      tz,
      period,
      totals: {
        minutes: Math.round(minutes),
        plays: heard.length,
        distinctSongs: songs.size,
        artists: artistSecs.size,
        huddles: sessions.length,
        huddleHours:
          Math.round(
            (sum(sessions.map((id) => this.sessionSecondsFor(id, uid))) /
              3600) *
              10,
          ) / 10,
        added: adds.length,
        rank: everyone.filter((value) => value > minutes).length + 1,
        listeners: everyone.length,
      },
      topArtists: byAddsThenTime(addArtists, artistSecs).map((name) => ({
        name,
        adds: addArtists.get(name)!,
        artwork: this.artworkForArtist(name),
      })),
      topSongs: byAddsThenTime(addSongs, songSecs).map((key) => {
        const [title, artist] = addLabels.get(key)!;
        return {
          title,
          artist,
          adds: addSongs.get(key)!,
          artwork: this.artworkForSong(title, artist),
        };
      }),
      records: {
        longestHuddle: longestInfo,
        mostAdds: busiest && {
          count: busiest[1],
          date: zoned(
            this.bounds.get(busiest[0])?.[0] ??
              adds.find((e) => e.sessionId === busiest[0])?.t ??
              adds[0]!.t,
            tz,
          ).iso,
        },
        longestSong: longestSong && {
          title: longestSong.title,
          artist: longestSong.artist,
          seconds: longestSong.duration!,
        },
      },
      timing: {
        hours,
        weekdays,
        months: Object.fromEntries(
          [...months]
            .sort(([a], [b]) => a.localeCompare(b))
            .map(([k, v]) => [k, Math.round(v)]),
        ),
        latest: latest && {
          title: latest.event.title ?? "",
          artist: latest.event.artist ?? "",
          time: latest.iso,
        },
      },
      humanVsAlgo: {
        human: heard.filter(([, p]) => p.origin !== "autoplay").length,
        algorithm: heard.filter(([, p]) => p.origin === "autoplay").length,
        yours: heard.filter(
          ([, p]) => p.requester === uid && p.origin !== "autoplay",
        ).length,
      },
      skippedYou: {
        count: skippedByOthers.length,
        ofPlayed: myPlays.length,
        self: myPlays.filter((p) => p.skippedBy === uid).length,
        topSkipper: topSkipper && this.person(topSkipper[0], topSkipper[1]),
        mostSkipped: mostSkipped && {
          title: JSON.parse(mostSkipped[0])[0],
          artist: JSON.parse(mostSkipped[0])[1],
          count: mostSkipped[1],
        },
      },
      controls: {
        skips: skips.length,
        skipsAutoplay: skips.filter((e) => e.origin === "autoplay").length,
        volume: volumes.length,
        volumeUp: volumes.filter(
          (e) => (e.volume ?? 0) > Number(e.previous ?? 0),
        ).length,
        volumeDown: volumes.filter(
          (e) => (e.volume ?? 0) < Number(e.previous ?? 0),
        ).length,
        removed: removed.length,
        removedOthers: removed.filter(
          (e) => e.requesterId && e.requesterId !== uid,
        ).length,
        seeks: count("playback.seeked"),
        reorders: count("queue.reordered"),
        shuffles: count("queue.shuffled"),
        cleared: count("queue.cleared"),
        previous: count("track.previous"),
        paused: count("playback.paused"),
        liked: mine.filter(
          (e) => e.event === "track.liked" && e.t > likesCutoff,
        ).length,
        playSomething: count("autoplay.play_something"),
        hostClaimed: count("host.claimed"),
        videoMode: mine.filter(
          (e) => e.event === "session.mode_changed" && e.mode === "video",
        ).length,
      },
      communism: {
        you: communism,
        everyone: communismAll.total(),
        rank: communism
          ? [...communismAll.values()].filter((n) => n > communism).length + 1
          : undefined,
        comrades: communismAll.size,
      },
      denied: denied.top(),
      deniedEveryone: deniedEveryone.top(),
      people: {
        buddies: buddies.top(5).map(([id, n]) => this.person(id, n)),
        dj: topDj && this.person(topDj[0], topDj[1]),
      },
    };
  }

  private longestHuddle(
    id: string,
    uid: string,
    tz: string,
    heardSongs: number,
  ) {
    const [start, end] = this.bounds.get(id)!;
    const people = [...(this.participants.get(id) ?? [])]
      .filter(
        (u) =>
          u !== uid &&
          !this.isExcluded(u) &&
          end > (this.deletedAllAt.get(u) ?? -Infinity) &&
          (!this.presenceSessions.has(id) || this.sessionSecondsFor(id, u) > 0),
      )
      .sort();
    return {
      seconds: this.sessionSecondsFor(id, uid),
      date: zoned(start, tz).iso,
      songs: this.presenceSessions.has(id)
        ? heardSongs
        : (this.plays.get(id)?.length ?? 0),
      people: people.slice(0, 6).map((u) => this.person(u)),
      peopleCount: people.length,
    };
  }
}

function overlapSeconds(a: [number, number][], b: [number, number][]) {
  let total = 0;
  let i = 0;
  let j = 0;
  while (i < a.length && j < b.length) {
    const start = Math.max(a[i]![0], b[j]![0]);
    const end = Math.min(a[i]![1], b[j]![1]);
    if (end > start) total += end - start;
    if (a[i]![1] < b[j]![1]) i++;
    else j++;
  }
  return total;
}

const sum = (values: number[]) => values.reduce((a, b) => a + b, 0);
const span = ([start, end]: [number, number]) => end - start;
const isSlackUserId = (id: string) => /^[UW][A-Z0-9]{6,}$/.test(id);
const songKey = (title: string, artist: string) =>
  `${title.toLowerCase()}\n${artist.toLowerCase()}`;
const heardKey = (session: string, title: string, artist: string) =>
  `${session}\n${songKey(title, artist)}`;
