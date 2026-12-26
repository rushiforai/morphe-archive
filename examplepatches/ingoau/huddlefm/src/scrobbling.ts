import { createHash } from "node:crypto";
import {
  capture as captureAnalytics,
  setPersonProperties,
} from "./analytics.ts";
import {
  scrobblingModes,
  usableHuddleMixSources,
  type HuddleMixSource,
  type ScrobblingMode,
  type Store,
  type UserScrobbling,
} from "./store.ts";
import { logger } from "./logger.ts";

const lastFmEndpoint = "https://ws.audioscrobbler.com/2.0/";
const listenBrainzEndpoint = "https://api.listenbrainz.org/1";
const log = logger.child({ component: "scrobbling" });

export type ScrobbleTrack = {
  id: string;
  requesterId: string;
  title: string;
  artist: string;
  album?: string;
  duration?: number;
  automatic?: boolean;
};

type Service = "lastfm" | "listenbrainz";
const services: Service[] = ["lastfm", "listenbrainz"];

class ScrobbleError extends Error {
  constructor(
    readonly service: Service,
    readonly code: number,
    message: string,
  ) {
    super(message);
  }

  // The user's credentials no longer work, so the service is switched off.
  get authFailed() {
    return this.code === (this.service === "lastfm" ? 9 : 401);
  }

  get retryable() {
    return this.service === "lastfm"
      ? [11, 16, 29].includes(this.code)
      : this.code === 429 || this.code >= 500;
  }
}

export class ScrobbleDispatcher {
  private flushing = Promise.resolve();
  private timer?: ReturnType<typeof setInterval>;
  private analyticsUsers = new Map<string, string>();

  constructor(
    private store: Store,
    private config: { lastFmApiKey?: string; lastFmSharedSecret?: string },
    private request = fetch,
    private requestTimeoutMs = 10_000,
  ) {}

  start() {
    void this.flush();
    this.timer = setInterval(() => void this.flush(), 60_000);
    log.info({ event: "started" }, "Scrobble dispatcher started");
  }

  async stop() {
    clearInterval(this.timer);
    await this.flushing;
    log.info({ event: "stopped" }, "Scrobble dispatcher stopped");
  }

  playback(
    sessionId: string,
    botUserId: string,
    ask?: (userId: string, track: ScrobbleTrack) => void,
  ) {
    return new PlaybackScrobbler(this, sessionId, botUserId, ask);
  }

  settings(userId: string, sessionId?: string) {
    const value = this.store.getUserScrobbling(userId);
    const lastFmConnected = Boolean(value.lastFmSessionKey);
    const listenBrainzConnected = Boolean(value.listenBrainzToken);
    return {
      lastFmAvailable: Boolean(
        this.config.lastFmApiKey && this.config.lastFmSharedSecret,
      ),
      lastFmConnected,
      lastFmUsername: value.lastFmUsername,
      lastFmEnabled: value.lastFmEnabled,
      listenBrainzConnected,
      listenBrainzUsername: value.listenBrainzUsername,
      listenBrainzEnabled: value.listenBrainzEnabled,
      huddleMixOptIn: value.huddleMixOptIn !== false,
      huddleMixSources: value.huddleMixSources,
      huddleMixUsable: usableHuddleMixSources(value),
      mode: value.mode,
      scrobbleOwnTracks: value.scrobbleOwnTracks,
      companionChannels: value.companionChannels,
      configured: lastFmConnected || listenBrainzConnected,
      enabledIntegration:
        (lastFmConnected && value.lastFmEnabled) ||
        (listenBrainzConnected && value.listenBrainzEnabled),
      ...(sessionId
        ? { sessionEnabled: this.sessionEnabled(sessionId, userId) }
        : {}),
    };
  }

  setMode(userId: string, mode: ScrobblingMode) {
    if (!scrobblingModes.includes(mode)) throw new Error("Invalid mode");
    this.store.setScrobblingMode(userId, mode);
    if (mode !== "always") this.store.clearPendingUserScrobbles(userId);
    this.changed(userId, "mode_changed", "Scrobbling mode changed", { mode });
  }

  setScrobbleOwnTracks(userId: string, enabled: boolean) {
    this.store.setScrobbleOwnTracks(userId, enabled);
    this.changed(
      userId,
      "own_tracks_changed",
      "Scrobbling of own tracks changed",
      { enabled },
    );
  }

  // Not a scrobbling setting, but kept with the user's others.
  setCompanionChannels(userId: string, enabled: boolean) {
    this.store.setCompanionChannels(userId, enabled);
    log.info(
      { event: "companion_channels_changed", userId, enabled },
      "Controls channel opt-in changed",
    );
  }

  setHuddleMixSources(
    userId: string,
    choices: Partial<Record<HuddleMixSource, boolean>>,
  ) {
    this.store.setHuddleMixSources(userId, choices);
    log.info(
      { event: "huddle_mix_sources_changed", userId, choices },
      "Huddle mix sources changed",
    );
  }

  sessionEnabled(sessionId: string, userId: string) {
    const override = this.store.getSessionScrobbling(sessionId, userId);
    return override ?? this.store.getUserScrobbling(userId).mode === "always";
  }

  shouldPrompt(sessionId: string, userId: string) {
    const settings = this.settings(userId);
    return (
      settings.mode === "ask" &&
      settings.enabledIntegration &&
      this.store.getSessionScrobbling(sessionId, userId) === undefined
    );
  }

  // Whether to ask this listener about each track they hear here.
  shouldAskForTrack(sessionId: string, userId: string, track: ScrobbleTrack) {
    const settings = this.settings(userId);
    return (
      settings.mode === "ask_track" &&
      settings.enabledIntegration &&
      !this.sessionEnabled(sessionId, userId) &&
      !this.scrobblesOwnTrack(sessionId, userId, track)
    );
  }

  // Whether a song this listener added scrobbles without asking them: when
  // their mode asks first, they chose to scrobble their own songs, and they
  // have not turned scrobbling off for this session.
  scrobblesOwnTrack(sessionId: string, userId: string, track: ScrobbleTrack) {
    if (track.requesterId !== userId || track.automatic) return false;
    const settings = this.store.getUserScrobbling(userId);
    return (
      settings.scrobbleOwnTracks &&
      (settings.mode === "ask" || settings.mode === "ask_track") &&
      this.store.getSessionScrobbling(sessionId, userId) === undefined
    );
  }

  setSessionEnabled(sessionId: string, userId: string, enabled: boolean) {
    this.store.setSessionScrobbling(sessionId, userId, enabled);
    if (!enabled) this.store.clearPendingSessionScrobbles(sessionId, userId);
    log.info(
      { event: "session_setting_changed", sessionId, userId, enabled },
      "Session scrobbling setting changed",
    );
    captureAnalytics("scrobbling.session_setting_changed", {
      distinctId: userId,
      sessionId,
      properties: { enabled },
    });
  }

  async beginLastFm(userId: string) {
    const token = String((await this.lastFm("auth.getToken")).token ?? "");
    if (!token) throw new Error("Last.fm returned no authentication token");
    this.store.setLastFmPending(userId, token, Date.now());
    log.info(
      { event: "lastfm_auth_started", userId },
      "Last.fm authorization started",
    );
    captureAnalytics("scrobbling.lastfm_auth_started", {
      distinctId: userId,
    });
    return `https://www.last.fm/api/auth/?api_key=${encodeURIComponent(this.config.lastFmApiKey!)}&token=${encodeURIComponent(token)}`;
  }

  async finishLastFm(userId: string) {
    const pending = this.store.getUserScrobbling(userId);
    if (
      !pending.lastFmPendingToken ||
      !pending.lastFmPendingAt ||
      Date.now() - pending.lastFmPendingAt > 60 * 60_000
    )
      throw new Error("Last.fm login expired; start again");
    const result = await this.lastFm("auth.getSession", {
      token: pending.lastFmPendingToken,
    }).catch((error) => {
      // Last.fm's own wording for these names a token the user never sees.
      if (error instanceof ScrobbleError && error.code === 14)
        throw new Error(
          "Authorize HuddleFM on Last.fm first, then press Continue again",
        );
      if (error instanceof ScrobbleError && [4, 15].includes(error.code))
        throw new Error("Last.fm login expired; start again");
      throw error;
    });
    const session = result.session as
      { key?: string; name?: string } | undefined;
    if (!session?.key || !session.name)
      throw new Error("Last.fm returned no session");
    this.store.connectLastFm(userId, session.name, session.key);
    this.changed(userId, "lastfm_connected", "Last.fm connected");
    return session.name;
  }

  disconnectLastFm(userId: string) {
    this.store.disconnectLastFm(userId);
    this.store.clearPendingScrobbles(userId, "lastfm");
    this.changed(userId, "lastfm_disconnected", "Last.fm disconnected");
  }

  setLastFmEnabled(userId: string, enabled: boolean) {
    const settings = this.store.getUserScrobbling(userId);
    if (enabled && !settings.lastFmSessionKey)
      throw new Error("Connect Last.fm before enabling scrobbling");
    this.store.setLastFmEnabled(userId, enabled);
    if (!enabled) this.store.clearPendingScrobbles(userId, "lastfm");
    this.changed(
      userId,
      "lastfm_setting_changed",
      "Last.fm scrobbling setting changed",
      { enabled },
    );
  }

  async setListenBrainz(
    userId: string,
    token: string | undefined,
    enabled: boolean,
  ) {
    const current = this.store.getUserScrobbling(userId);
    let username = current.listenBrainzUsername;
    if (token) {
      const response = await this.request(
        `${listenBrainzEndpoint}/validate-token`,
        {
          headers: { authorization: `Token ${token}` },
          signal: this.deadline("ListenBrainz"),
        },
      );
      const result = (await response.json()) as {
        valid?: boolean;
        user_name?: string;
      };
      if (!response.ok || !result.valid || !result.user_name)
        throw new Error("That ListenBrainz user token is invalid");
      username = result.user_name;
      this.store.setListenBrainzToken(userId, token, username);
    }
    if (enabled && !(token || current.listenBrainzToken))
      throw new Error(
        "Enter a ListenBrainz user token before enabling scrobbling",
      );
    this.store.setListenBrainzEnabled(userId, enabled);
    if (!enabled) this.store.clearPendingScrobbles(userId, "listenbrainz");
    this.changed(
      userId,
      "listenbrainz_setting_changed",
      "ListenBrainz setting changed",
      { enabled, connected: Boolean(username) },
    );
    return username;
  }

  disconnectListenBrainz(userId: string) {
    this.store.disconnectListenBrainz(userId);
    this.store.clearPendingScrobbles(userId, "listenbrainz");
    this.changed(
      userId,
      "listenbrainz_disconnected",
      "ListenBrainz disconnected",
    );
  }

  syncAnalyticsUser(userId: string) {
    const settings = this.settings(userId);
    const properties = {
      lastfm_connected: settings.lastFmConnected,
      lastfm_enabled: settings.lastFmEnabled,
      listenbrainz_connected: settings.listenBrainzConnected,
      listenbrainz_enabled: settings.listenBrainzEnabled,
      scrobbling_mode: settings.mode,
    };
    const snapshot = JSON.stringify(properties);
    if (this.analyticsUsers.get(userId) === snapshot) return;
    this.analyticsUsers.set(userId, snapshot);
    setPersonProperties(userId, properties);
  }

  private changed(
    userId: string,
    event: string,
    text: string,
    properties?: Record<string, unknown>,
  ) {
    log.info({ event, userId, ...properties }, text);
    captureAnalytics(`scrobbling.${event}`, {
      distinctId: userId,
      ...(properties ? { properties } : {}),
    });
    this.syncAnalyticsUser(userId);
  }

  nowPlaying(userIds: Iterable<string>, track: ScrobbleTrack) {
    for (const userId of userIds)
      void this.sendNowPlaying(userId, track).catch((error) =>
        log.warn(
          {
            event: "now_playing_failed",
            userId,
            trackId: track.id,
            err: error,
          },
          "Now-playing submission failed",
        ),
      );
  }

  // The huddle mix remembers what each listener actually heard, so it does not
  // serve them the same songs the next time they are in a huddle. This is the
  // same threshold a scrobble uses, and it is recorded whether or not the
  // listener scrobbles \u2014 but never for someone who opted out of the mix.
  private rememberListen(
    sessionId: string,
    userId: string,
    track: ScrobbleTrack,
    listenedAt: number,
  ) {
    if (this.store.getUserScrobbling(userId).huddleMixOptIn === false) return;
    this.store.recordTrackPlay({
      sessionId,
      userId,
      title: track.title,
      artist: track.artist,
      playedAt: listenedAt * 1000,
    });
  }

  reached(
    sessionId: string,
    userId: string,
    track: ScrobbleTrack,
    listenedAt: number,
    listenedSeconds: number,
    {
      confirmed = false,
      remembered = false,
      play = 0,
    }: {
      // The listener said yes to scrobbling this track.
      confirmed?: boolean;
      // This listen already reached the threshold once and was recorded.
      remembered?: boolean;
      // Which play of the track this is, as it loops.
      play?: number;
    } = {},
  ) {
    const threshold = track.duration ? Math.min(track.duration / 2, 240) : 240;
    if (listenedSeconds < threshold) return false;
    if (!remembered) this.rememberListen(sessionId, userId, track, listenedAt);
    // A song of their own counts as one they said yes to.
    confirmed ||= this.scrobblesOwnTrack(sessionId, userId, track);
    if (confirmed || this.sessionEnabled(sessionId, userId))
      this.queueListen(sessionId, userId, track, listenedAt, confirmed, play);
    return true;
  }

  // Queues an eligible listen for each service the listener scrobbles to,
  // once for each play of the track however often it is queued.
  queueListen(
    sessionId: string,
    userId: string,
    track: ScrobbleTrack,
    listenedAt: number,
    confirmed = false,
    play = 0,
  ) {
    const settings = this.store.getUserScrobbling(userId);
    const lastFm = enabled(settings, "lastfm");
    const listenBrainz = enabled(settings, "listenbrainz");
    const queue = (service: Service) =>
      this.store.queueScrobble(
        sessionId,
        track.id,
        userId,
        service,
        listenedAt,
        storedTrack(track),
        confirmed,
        play,
      );
    if (lastFm && (track.duration === undefined || track.duration > 30))
      queue("lastfm");
    if (listenBrainz) queue("listenbrainz");
    log.debug(
      {
        event: "eligible_listen_queued",
        sessionId,
        userId,
        trackId: track.id,
        lastFm,
        listenBrainz,
        confirmed,
      },
      "Eligible listen queued",
    );
    void this.flush();
  }

  flush() {
    const next = this.flushing.then(
      () => this.flushPending(),
      () => this.flushPending(),
    );
    this.flushing = next.catch(() => undefined);
    return next;
  }

  private async sendNowPlaying(userId: string, track: ScrobbleTrack) {
    const settings = this.store.getUserScrobbling(userId);
    const errors: unknown[] = [];
    for (const service of services) {
      if (!enabled(settings, service)) continue;
      try {
        await this.submit(service, settings, track);
      } catch (error) {
        if (error instanceof ScrobbleError && error.authFailed)
          void this.revoke(service, userId);
        errors.push(error);
      }
    }
    if (errors.length) throw errors[0];
  }

  // Switches a service off once its credentials stop working.
  private async revoke(service: Service, userId: string) {
    if (service === "lastfm") this.disconnectLastFm(userId);
    else await this.setListenBrainz(userId, undefined, false);
  }

  private async flushPending() {
    const pending = this.store.pendingScrobbles(Date.now());
    if (pending.length)
      log.debug(
        { event: "flush_started", count: pending.length },
        "Flushing pending scrobbles",
      );
    for (const item of pending) {
      const settings = this.store.getUserScrobbling(item.userId);
      const service: Service =
        item.service === "lastfm" ? "lastfm" : "listenbrainz";
      try {
        if (
          !item.confirmed &&
          !this.sessionEnabled(item.sessionId, item.userId)
        )
          continue;
        if (!enabled(settings, service)) continue;
        await this.submit(service, settings, item.track, item.listenedAt);
        this.store.finishScrobble(item.id, "sent");
        log.info(
          {
            event: "submission_sent",
            service: item.service,
            sessionId: item.sessionId,
            userId: item.userId,
            trackId: item.track.id,
            attempts: item.attempts + 1,
          },
          "Scrobble submitted",
        );
      } catch (error) {
        if (error instanceof ScrobbleError && error.authFailed) {
          await this.revoke(service, item.userId);
          continue;
        }
        const retry = !(error instanceof ScrobbleError) || error.retryable;
        if (retry)
          this.store.retryScrobble(
            item.id,
            item.attempts + 1,
            Date.now() + Math.min(3_600_000, 30_000 * 2 ** item.attempts),
          );
        else this.store.finishScrobble(item.id, "failed");
        log.error(
          {
            event: "submission_failed",
            service: item.service,
            sessionId: item.sessionId,
            userId: item.userId,
            trackId: item.track.id,
            attempts: item.attempts + 1,
            retry,
            err: error,
          },
          "Scrobble submission failed",
        );
        if (retry) break;
      }
    }
  }

  // Sends a now-playing update, or a scrobble when `listenedAt` is given.
  private async submit(
    service: Service,
    settings: UserScrobbling,
    track: ScrobbleTrack,
    listenedAt?: number,
  ) {
    if (service === "listenbrainz")
      return this.listenBrainz(
        settings.listenBrainzToken!,
        listenedAt === undefined ? "playing_now" : "single",
        track,
        listenedAt,
      );
    const params = trackParams(track, settings.lastFmSessionKey!);
    if (listenedAt === undefined) {
      await this.lastFm("track.updateNowPlaying", params);
      return;
    }
    const result = await this.lastFm("track.scrobble", {
      ...params,
      timestamp: String(listenedAt),
      ...(track.automatic ? { chosenByUser: "0" } : {}),
    });
    const scrobbles = result.scrobbles as
      { "@attr"?: { ignored?: number | string } } | undefined;
    if (Number(scrobbles?.["@attr"]?.ignored))
      throw new ScrobbleError("lastfm", 0, "Last.fm ignored the scrobble");
  }

  // A provider that stops answering would otherwise hold up whoever waits on
  // it: for linking an account, that is everything else in the session.
  private deadline(provider: string) {
    const controller = new AbortController();
    setTimeout(
      () => controller.abort(new Error(`${provider} did not answer in time`)),
      this.requestTimeoutMs,
    ).unref();
    return controller.signal;
  }

  private async lastFm(method: string, params: Record<string, string> = {}) {
    if (!this.config.lastFmApiKey || !this.config.lastFmSharedSecret)
      throw new Error("Last.fm is not configured");
    const signed = { api_key: this.config.lastFmApiKey, method, ...params };
    const signature =
      Object.entries(signed)
        .sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0))
        .map(([key, value]) => key + value)
        .join("") + this.config.lastFmSharedSecret;
    const response = await this.request(lastFmEndpoint, {
      method: "POST",
      headers: {
        "content-type": "application/x-www-form-urlencoded; charset=utf-8",
      },
      body: new URLSearchParams({
        ...signed,
        api_sig: createHash("md5").update(signature, "utf8").digest("hex"),
        format: "json",
      }),
      signal: this.deadline("Last.fm"),
    });
    const result = (await response.json()) as Record<string, unknown> & {
      error?: number;
      message?: string;
    };
    if (!response.ok || result.error)
      throw new ScrobbleError(
        "lastfm",
        result.error ?? response.status,
        result.message ?? `HTTP ${response.status}`,
      );
    return result;
  }

  private async listenBrainz(
    token: string,
    listenType: "single" | "playing_now",
    track: ScrobbleTrack,
    listenedAt?: number,
  ) {
    const response = await this.request(
      `${listenBrainzEndpoint}/submit-listens`,
      {
        method: "POST",
        signal: this.deadline("ListenBrainz"),
        headers: {
          authorization: `Token ${token}`,
          "content-type": "application/json",
        },
        body: JSON.stringify({
          listen_type: listenType,
          payload: [
            {
              ...(listenedAt === undefined ? {} : { listened_at: listenedAt }),
              track_metadata: {
                artist_name: track.artist,
                track_name: track.title,
                ...(track.album ? { release_name: track.album } : {}),
                additional_info: {
                  submission_client: "HuddleFM",
                  ...(track.duration
                    ? { duration_ms: track.duration * 1000 }
                    : {}),
                },
              },
            },
          ],
        }),
      },
    );
    if (!response.ok)
      throw new ScrobbleError(
        "listenbrainz",
        response.status,
        `ListenBrainz HTTP ${response.status}`,
      );
  }
}

type Listener = {
  listenedAt: number;
  seconds: number;
  active: boolean;
  reported?: boolean;
  // Their listen is recorded for the huddle mix, which it only ever is once.
  remembered?: boolean;
  // The listener said yes when asked whether to scrobble this track.
  confirmed?: boolean;
};

type Playing = {
  track: ScrobbleTrack;
  // Each loop of the track is a new play, and so a new scrobble.
  play: number;
  playing: boolean;
  lastPosition: number;
  listeners: Map<string, Listener>;
};

// What became of a listener's yes to one track.
export type TrackConfirmation = "scrobbling" | "too_short" | "unknown";

export class PlaybackScrobbler {
  private current?: Playing;
  // The track before this one, so a listener who answers its prompt late
  // still gets it scrobbled.
  private previous?: Playing;

  constructor(
    private dispatcher: ScrobbleDispatcher,
    private sessionId: string,
    private botUserId: string,
    private ask?: (userId: string, track: ScrobbleTrack) => void,
  ) {}

  start(
    track: ScrobbleTrack,
    userIds: Iterable<string>,
    playing = true,
    position = 0,
    ask = true,
    play = 0,
  ) {
    // A replay of the same track, as when it loops, keeps the answers already
    // given for it, and its earlier prompt still answers for it.
    const last = this.current ?? this.previous;
    const replayed = last?.track.id === track.id ? last.listeners : undefined;
    const listeners = new Map<string, Listener>();
    for (const userId of userIds)
      if (userId !== this.botUserId)
        listeners.set(userId, {
          ...newListener(),
          confirmed: replayed?.get(userId)?.confirmed,
        });
    if (this.current) this.previous = this.current;
    this.current = { track, play, playing, lastPosition: position, listeners };
    this.announce(listeners.keys());
    if (ask)
      for (const userId of listeners.keys())
        if (!replayed?.has(userId)) this.askAbout(userId, track);
  }

  memberJoined(userId: string) {
    if (!this.current || userId === this.botUserId) return;
    const existing = this.current.listeners.get(userId);
    if (existing?.active) return;
    if (existing) existing.active = true;
    else this.current.listeners.set(userId, newListener());
    this.announce([userId]);
    if (!existing) this.askAbout(userId, this.current.track);
  }

  /** Scrobbles one track for a listener who has scrobbling off here. */
  confirm(userId: string, trackId: string): TrackConfirmation {
    // When a track loops, the play they answered about may have just ended
    // while the next is under way: the yes is for both.
    const candidates = [this.current, this.previous].filter(
      (candidate): candidate is Playing =>
        candidate?.track.id === trackId &&
        Boolean(candidate.listeners.get(userId)),
    );
    if (!candidates.length) return "unknown";
    let result: TrackConfirmation = "too_short";
    for (const playing of candidates) {
      const listener = playing.listeners.get(userId)!;
      // A finished track is only worth scrobbling if they heard enough of it.
      if (playing !== this.current && !listener.reported) continue;
      result = "scrobbling";
      if (listener.confirmed) continue;
      listener.confirmed = true;
      // They already heard enough of it, so it goes out now.
      if (listener.reported)
        this.dispatcher.queueListen(
          this.sessionId,
          userId,
          playing.track,
          listener.listenedAt,
          true,
          playing.play,
        );
      if (playing === this.current) this.announce([userId]);
    }
    return result;
  }

  memberLeft(userId: string) {
    const listener = this.current?.listeners.get(userId);
    if (listener) listener.active = false;
  }

  pause() {
    if (this.current) this.current.playing = false;
  }

  resume() {
    if (!this.current) return;
    this.current.playing = true;
    this.announce(this.current.listeners.keys());
  }

  sessionEnabled(userId: string) {
    const listener = this.current?.listeners.get(userId);
    // A track they already said yes to keeps counting from where it was.
    if (listener && !listener.confirmed) {
      listener.listenedAt = Math.floor(Date.now() / 1000);
      listener.seconds = 0;
    }
    this.settingsEnabled(userId);
  }

  settingsEnabled(userId: string) {
    const listener = this.current?.listeners.get(userId);
    if (listener) listener.reported = false;
    this.announce([userId]);
  }

  position(seconds: number) {
    if (!this.current) return;
    const delta = seconds - this.current.lastPosition;
    this.current.lastPosition = seconds;
    if (!this.current.playing || delta < 0 || delta > 5) return;
    for (const [userId, listener] of this.current.listeners) {
      if (!listener.active || listener.reported) continue;
      listener.seconds += delta;
      listener.reported = this.dispatcher.reached(
        this.sessionId,
        userId,
        this.current.track,
        listener.listenedAt,
        listener.seconds,
        {
          confirmed: listener.confirmed,
          remembered: listener.remembered,
          play: this.current.play,
        },
      );
      if (listener.reported) listener.remembered = true;
    }
  }

  finish() {
    if (this.current) this.previous = this.current;
    this.current = undefined;
  }

  // Tells the listeners who scrobble here what is playing, if anything is.
  private announce(userIds: Iterable<string>) {
    if (!this.current?.playing) return;
    const { listeners, track } = this.current;
    // Someone who left the huddle is no longer listening to it.
    const enabled = [...userIds].filter(
      (userId) =>
        listeners.get(userId)?.active &&
        (listeners.get(userId)?.confirmed ||
          this.dispatcher.sessionEnabled(this.sessionId, userId) ||
          this.dispatcher.scrobblesOwnTrack(this.sessionId, userId, track)),
    );
    this.dispatcher.nowPlaying(enabled, track);
  }

  private askAbout(userId: string, track: ScrobbleTrack) {
    if (
      this.ask &&
      this.dispatcher.shouldAskForTrack(this.sessionId, userId, track)
    )
      this.ask(userId, track);
  }
}

function newListener(): Listener {
  return {
    listenedAt: Math.floor(Date.now() / 1000),
    seconds: 0,
    active: true,
  };
}

function enabled(settings: UserScrobbling, service: Service) {
  return service === "lastfm"
    ? Boolean(settings.lastFmEnabled && settings.lastFmSessionKey)
    : Boolean(settings.listenBrainzEnabled && settings.listenBrainzToken);
}

// What a queued scrobble keeps of its track: only what sending it reads back.
// The caller's track carries more, such as a stream URL holding the access
// token of whoever added it, which must never be written down.
function storedTrack(track: ScrobbleTrack): ScrobbleTrack {
  return {
    id: track.id,
    requesterId: track.requesterId,
    title: track.title,
    artist: track.artist,
    album: track.album,
    duration: track.duration,
    automatic: track.automatic,
  };
}

function trackParams(track: ScrobbleTrack, sessionKey: string) {
  return {
    artist: track.artist,
    track: track.title,
    ...(track.album ? { album: track.album } : {}),
    ...(track.duration ? { duration: String(Math.round(track.duration)) } : {}),
    sk: sessionKey,
  };
}
