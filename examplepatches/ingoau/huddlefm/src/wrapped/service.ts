import { S3Client } from "bun";
import { randomBytes } from "node:crypto";
import { mkdir, readFile, rename, writeFile } from "node:fs/promises";
import { dirname, join } from "node:path";
import { capture as captureAnalytics } from "../analytics.ts";
import type { AuditLog } from "../audit-log.ts";
import type { WrappedConfig, WrappedR2Config } from "../config.ts";
import { actions, button, plain, section } from "../coordinator-ui.ts";
import { logger } from "../logger.ts";
import type { Interaction, SlackAppAdapter } from "../slack-app.ts";
import type { Store } from "../store.ts";
import { cachedFetcher, type Fetcher, type ProfileResolver } from "./assets.ts";
import { buildWrapped } from "./page.ts";
import { parseAuditLog, WrappedStats } from "./stats.ts";

const log = logger.child({ component: "wrapped" });

export const WRAPPED_ACTION_ID = "get_wrapped";
export const WRAPPED_OPEN_URL_ACTION_ID = "open_wrapped_url";
export const WRAPPED_REGEN_MS = 24 * 60 * 60 * 1000;
const SNAPSHOT_TTL_MS = 60_000;
const PROFILE_LOOKUPS = 8;

export type WrappedStorage = {
  put(key: string, html: string): Promise<void>;
  delete(key: string): Promise<void>;
};

function r2Storage(config: WrappedR2Config): WrappedStorage {
  const client = new S3Client({
    endpoint: config.endpoint,
    bucket: config.bucket,
    accessKeyId: config.accessKeyId,
    secretAccessKey: config.secretAccessKey,
    region: "auto",
  });
  return {
    async put(key, html) {
      await client.write(key, html, { type: "text/html; charset=utf-8" });
    },
    async delete(key) {
      await client.delete(key);
    },
  };
}

function generateSlug() {
  return randomBytes(9).toString("base64url");
}

export function isWrappedDm(text: string) {
  return text.trim().toLowerCase() === "wrapped";
}

function readyBlocks(year: number, url: string) {
  return [
    section(
      `*Your ${year} HuddleFM Wrapped is ready.*\n<${url}|${url}>\nAnyone with this link can view it.`,
    ),
    actions(`wrapped_open_${year}`, [
      button(WRAPPED_OPEN_URL_ACTION_ID, plain("Open my Wrapped"), {
        style: "primary",
        url,
        value: String(year),
      }),
    ]),
  ];
}

type DeletionStore = Pick<
  Store,
  | "queueWrappedDeletionsForUser"
  | "queueWrappedDeletion"
  | "pendingWrappedDeletions"
  | "completeWrappedDeletion"
>;

async function drainDeletions(store: DeletionStore, storage: WrappedStorage) {
  for (const key of store.pendingWrappedDeletions()) {
    try {
      await storage.delete(key);
      store.completeWrappedDeletion(key);
    } catch (err) {
      log.warn(
        { event: "r2_delete_failed", key, err },
        "Could not delete Wrapped page from R2; will retry later",
      );
    }
  }
}

/**
 * Deletes hosted Wrapped pages even when WRAPPED=false, as long as R2
 * credentials are configured. Failed deletes remain queued in SQLite and are
 * retried on startup and subsequent deletions.
 */
export class WrappedCleanup {
  private readonly storage: WrappedStorage;

  constructor(
    private readonly store: DeletionStore,
    config: WrappedR2Config,
    storage?: WrappedStorage,
  ) {
    this.storage = storage ?? r2Storage(config);
  }

  async forget(userId: string) {
    this.store.queueWrappedDeletionsForUser(userId);
    await drainDeletions(this.store, this.storage);
  }

  async drainPending() {
    await drainDeletions(this.store, this.storage);
  }
}

type WrappedSource = "player" | "dm";

type ReplySender = (text: string, blocks?: unknown[]) => Promise<void>;

type WrappedServiceDeps = {
  config: WrappedConfig;
  store: Pick<Store, "db" | "wrappedPage" | "saveWrappedPage"> & DeletionStore;
  audit: Pick<AuditLog, "flush">;
  auditPath?: string;
  slack: Pick<SlackAppAdapter, "ephemeral" | "dm" | "userProfile">;
  botUserId: () => string;
  excludedUserIds?: ReadonlySet<string>;
  capture?: typeof captureAnalytics;
  storage?: WrappedStorage;
  fetcher?: Fetcher;
  /** The public network proxy pictures and fonts are fetched through. */
  proxy?: () => string | undefined;
  cacheDir?: string;
  regenMs?: number;
  now?: () => number;
  slug?: () => string;
};

/**
 * Generates per-user HuddleFM Wrapped pages on demand, hosts them in R2 under
 * a random per-user slug, and refreshes them at the same URL after 24 hours.
 */
export class WrappedService {
  private readonly storage: WrappedStorage;
  private readonly fetcher: Fetcher;
  private readonly auditPath: string;
  private readonly botsPath: string;
  /** Whether Slack says each user is a bot, kept on disk so a restart doesn't look everyone up again. */
  private readonly bots = new Map<string, boolean>();
  private botsLoaded?: Promise<void>;
  private readonly regenMs: number;
  private readonly now: () => number;
  private readonly slug: () => string;
  private readonly capture: typeof captureAnalytics;
  private readonly inFlight = new Map<string, Promise<void>>();
  private readonly forgetting = new Map<string, number>();
  private readonly forgetEpoch = new Map<string, number>();
  private snapshotVersion = 0;
  private snapshot?: { createdAt: number; stats: WrappedStats };
  private snapshotInFlight?: {
    version: number;
    promise: Promise<WrappedStats>;
  };

  constructor(private readonly deps: WrappedServiceDeps) {
    this.storage = deps.storage ?? r2Storage(deps.config);
    this.fetcher =
      deps.fetcher ??
      cachedFetcher(
        deps.cacheDir ?? "data/wrapped-cache",
        deps.proxy ?? (() => undefined),
      );
    this.auditPath = deps.auditPath ?? "data/audit.jsonl";
    this.botsPath = join(deps.cacheDir ?? "data/wrapped-cache", "bots.json");
    this.regenMs = deps.regenMs ?? WRAPPED_REGEN_MS;
    this.now = deps.now ?? (() => Date.now());
    this.slug = deps.slug ?? generateSlug;
    this.capture = deps.capture ?? captureAnalytics;
  }

  urlFor(year: number, slug: string) {
    return `${this.deps.config.publicUrl}/${year}/${slug}`;
  }

  async drainPending() {
    await drainDeletions(this.deps.store, this.storage);
  }

  async action(interaction: Interaction, threadTs?: string) {
    const { userId, channelId } = interaction;
    if (interaction.actionId === WRAPPED_OPEN_URL_ACTION_ID) {
      if (
        userId &&
        userId !== "unknown" &&
        !this.deps.excludedUserIds?.has(userId)
      ) {
        const parsedYear = Number(interaction.value);
        this.capture("wrapped.opened", {
          distinctId: userId,
          properties: {
            year:
              Number.isInteger(parsedYear) && parsedYear > 0
                ? parsedYear
                : this.deps.config.year,
          },
        });
      }
      return;
    }
    if (interaction.actionId !== WRAPPED_ACTION_ID) return;
    if (!channelId || !userId || userId === "unknown") return;
    const replyThread = threadTs ?? interaction.threadTs;
    await this.request(userId, "player", async (text, blocks) => {
      await this.deps.slack
        .ephemeral(channelId, userId, text, replyThread, blocks)
        .catch((err) =>
          log.warn(
            { event: "ephemeral_failed", userId, channelId, err },
            "Could not post Wrapped ephemeral message",
          ),
        );
    });
  }

  async requestFromDm(userId: string, channelId: string) {
    if (!channelId || !userId || userId === "unknown") return;
    await this.request(userId, "dm", async (text, blocks) => {
      await this.deps.slack
        .dm(userId, text, { channelId, ...(blocks ? { blocks } : {}) })
        .catch((err) =>
          log.warn(
            { event: "dm_failed", userId, channelId, err },
            "Could not post Wrapped DM",
          ),
        );
    });
  }

  private async request(
    userId: string,
    source: WrappedSource,
    send: ReplySender,
  ) {
    if (this.deps.excludedUserIds?.has(userId)) return;
    if ((this.forgetting.get(userId) ?? 0) > 0) return;

    const { year } = this.deps.config;
    const existing = this.deps.store.wrappedPage(userId, year);
    if (existing && this.now() - existing.generatedAt < this.regenMs) {
      this.capture("wrapped.requested", {
        distinctId: userId,
        properties: { year, source, outcome: "cached" },
      });
      const url = this.urlFor(year, existing.slug);
      await send(
        `Your ${year} HuddleFM Wrapped is ready: ${url}`,
        readyBlocks(year, url),
      );
      return;
    }

    if (this.inFlight.has(userId)) {
      this.capture("wrapped.requested", {
        distinctId: userId,
        properties: { year, source, outcome: "in_flight" },
      });
      await send(
        `Still building your ${year} HuddleFM Wrapped — it’ll be ready in a moment.`,
      );
      return;
    }

    this.capture("wrapped.requested", {
      distinctId: userId,
      properties: {
        year,
        source,
        outcome: existing ? "refreshing" : "building",
      },
    });
    const epoch = this.forgetEpoch.get(userId) ?? 0;
    const task: Promise<void> = (async () => {
      await send(
        existing
          ? `Refreshing your ${year} HuddleFM Wrapped…`
          : `Building your ${year} HuddleFM Wrapped…`,
      );
      await this.generateAndReply(userId, source, send, existing, epoch);
    })().finally(() => {
      if (this.inFlight.get(userId) === task) this.inFlight.delete(userId);
    });
    this.inFlight.set(userId, task);
    await task;
  }

  /**
   * Queues hosted Wrapped pages for deletion, removes user-linked rows
   * synchronously, and drains R2 deletions (retaining any failed keys for
   * retry).
   */
  async forget(userId: string) {
    this.forgetting.set(userId, (this.forgetting.get(userId) ?? 0) + 1);
    this.forgetEpoch.set(userId, (this.forgetEpoch.get(userId) ?? 0) + 1);
    this.inFlight.delete(userId);
    this.snapshotVersion++;
    this.snapshot = undefined;
    this.deps.store.queueWrappedDeletionsForUser(userId, this.now());

    try {
      await drainDeletions(this.deps.store, this.storage);
    } finally {
      const remaining = (this.forgetting.get(userId) ?? 1) - 1;
      if (remaining > 0) this.forgetting.set(userId, remaining);
      else this.forgetting.delete(userId);
      this.forgetEpoch.set(userId, (this.forgetEpoch.get(userId) ?? 0) + 1);
      this.snapshotVersion++;
      this.snapshot = undefined;
    }
  }

  private forgotten(userId: string, epoch: number) {
    return (
      (this.forgetting.get(userId) ?? 0) > 0 ||
      (this.forgetEpoch.get(userId) ?? 0) !== epoch
    );
  }

  private async generateAndReply(
    userId: string,
    source: WrappedSource,
    send: ReplySender,
    existing: { slug: string; generatedAt: number } | undefined,
    epoch: number,
  ) {
    const { year } = this.deps.config;
    const startedAt = this.now();
    try {
      if (this.forgotten(userId, epoch)) return;
      const stats = await this.statsSnapshot();
      if (this.forgotten(userId, epoch)) return;
      await this.excludeBots(stats);
      if (this.forgotten(userId, epoch)) return;
      const resolveProfile: ProfileResolver = (id) =>
        this.deps.slack.userProfile(id);
      const userProfile = await resolveProfile(userId);
      if (this.forgotten(userId, epoch)) return;
      const data = stats.forUser(userId, userProfile);
      if (data.totals.plays === 0 || data.totals.minutes === 0) {
        this.capture("wrapped.requested", {
          distinctId: userId,
          properties: { year, source, outcome: "insufficient_history" },
        });
        await send(
          `You don’t have enough ${year} huddle listening history for a Wrapped yet. Listen to a few songs in a huddle and try again.`,
        );
        return;
      }

      const built = await buildWrapped(data, {
        fetcher: this.fetcher,
        resolveProfile,
      });

      if (this.forgotten(userId, epoch)) return;

      const slug = existing?.slug ?? this.slug();
      const key = `${year}/${slug}`;
      await this.storage.put(key, built.html);

      if (this.forgotten(userId, epoch)) {
        this.deps.store.queueWrappedDeletion(key, this.now());
        await drainDeletions(this.deps.store, this.storage);
        return;
      }

      try {
        this.deps.store.saveWrappedPage(userId, year, slug, this.now());
      } catch (err) {
        if (!existing) {
          this.deps.store.queueWrappedDeletion(key, this.now());
          await drainDeletions(this.deps.store, this.storage);
        }
        throw err;
      }
      const durationMs = this.now() - startedAt;
      const url = this.urlFor(year, slug);
      this.capture("wrapped.generated", {
        distinctId: userId,
        properties: {
          year,
          source,
          refreshed: Boolean(existing),
          pages: built.pages,
          bytes: built.html.length,
          durationMs,
        },
      });
      log.info(
        {
          event: "generated",
          userId,
          year,
          source,
          pages: built.pages,
          bytes: built.html.length,
          style: built.style,
          refreshed: Boolean(existing),
          durationMs,
        },
        "Generated and uploaded HuddleFM Wrapped",
      );
      await send(
        `Your ${year} HuddleFM Wrapped is ready: ${url}`,
        readyBlocks(year, url),
      );
    } catch (err) {
      if (this.forgotten(userId, epoch)) return;
      this.capture("wrapped.failed", {
        distinctId: userId,
        properties: { year, source, refreshed: Boolean(existing) },
      });
      log.error(
        { event: "generation_failed", userId, year, source, err },
        "Failed to generate HuddleFM Wrapped",
      );
      if (existing) {
        const url = this.urlFor(year, existing.slug);
        await send(
          `I couldn’t refresh your ${year} HuddleFM Wrapped right now, but your previous link still works: <${url}|Open your Wrapped>`,
        );
      } else {
        await send(
          `I couldn’t build your ${year} HuddleFM Wrapped right now. Please try again in a moment.`,
        );
      }
    }
  }

  /** Leaves bots out of a person's people and the listener ranking: Slack knows which users are bots, the store doesn't. */
  private async excludeBots(stats: WrappedStats) {
    this.botsLoaded ??= readFile(this.botsPath, "utf8")
      .then((text) => {
        for (const [id, bot] of Object.entries(JSON.parse(text)))
          if (typeof bot === "boolean") this.bots.set(id, bot);
      })
      .catch(() => {});
    await this.botsLoaded;
    const unknown = stats.listeners().filter((id) => !this.bots.has(id));
    if (unknown.length) {
      let next = 0;
      const lookUp = async () => {
        while (next < unknown.length) {
          const id = unknown[next++]!;
          const profile = await this.deps.slack.userProfile(id);
          if (profile) this.bots.set(id, profile.isBot === true);
        }
      };
      await Promise.all(
        Array.from(
          { length: Math.min(PROFILE_LOOKUPS, unknown.length) },
          lookUp,
        ),
      );
      await this.saveBots().catch((err) =>
        log.warn({ event: "bots_save_failed", err }, "Could not save bot list"),
      );
    }
    stats.exclude(stats.listeners().filter((id) => this.bots.get(id)));
  }

  private async saveBots() {
    await mkdir(dirname(this.botsPath), { recursive: true });
    const temp = `${this.botsPath}.${process.pid}.tmp`;
    await writeFile(temp, JSON.stringify(Object.fromEntries(this.bots)));
    await rename(temp, this.botsPath);
  }

  private async statsSnapshot() {
    const now = this.now();
    if (this.snapshot && now - this.snapshot.createdAt < SNAPSHOT_TTL_MS) {
      return this.snapshot.stats;
    }
    const version = this.snapshotVersion;
    if (this.snapshotInFlight && this.snapshotInFlight.version === version) {
      return this.snapshotInFlight.promise;
    }
    const promise = (async () => {
      await this.deps.audit.flush();
      const contents = await readFile(this.auditPath, "utf8").catch(
        (error: NodeJS.ErrnoException) => {
          if (error?.code === "ENOENT") return "";
          throw error;
        },
      );
      const stats = new WrappedStats({
        db: this.deps.store.db,
        audit: parseAuditLog(contents),
        botUserId: this.deps.botUserId(),
        year: this.deps.config.year,
        excludedUserIds: this.deps.excludedUserIds,
      });
      if (this.snapshotVersion === version) {
        this.snapshot = { createdAt: this.now(), stats };
      }
      return stats;
    })().finally(() => {
      if (this.snapshotInFlight?.promise === promise) {
        this.snapshotInFlight = undefined;
      }
    });
    this.snapshotInFlight = { version, promise };
    return promise;
  }
}
