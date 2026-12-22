import { logger } from "./logger.ts";

const log = logger.child({ component: "slack-setup" });

/**
 * The Slack app HuddleFM makes for itself. Socket Mode delivers its
 * interactions; messages and huddle events reach the bot through its browser
 * session instead, so the app has no events, commands or bot user, only the
 * user scopes behind the Web API calls in slack-app.ts.
 */
export const slackAppManifest = {
  display_information: { name: "HuddleFM" },
  oauth_config: {
    scopes: {
      user: [
        "chat:write",
        "canvases:write",
        "users:read",
        "im:write",
        "channels:read",
        "groups:read",
        "im:read",
        "mpim:read",
      ],
    },
  },
  settings: {
    interactivity: { is_enabled: true },
    socket_mode_enabled: true,
  },
};

/** A short fingerprint of a manifest, to notice when it changes. */
export function manifestVersion(manifest: object = slackAppManifest) {
  return new Bun.CryptoHasher("sha256")
    .update(JSON.stringify(manifest))
    .digest("hex")
    .slice(0, 16);
}

/** What HuddleFM keeps about the app it made, in the store. */
export type SavedSlackApp = {
  appId: string;
  // The account and workspace the app was made by and for.
  teamId: string;
  userId: string;
  // The manifest version the app was last given.
  manifest: string;
  // The manifest version the tokens were granted for.
  installedManifest?: string;
  userToken?: string;
  appToken?: string;
  // The manifest version an admin approval was last asked for, so a restart
  // waits on that request rather than asking again.
  approvalRequested?: string;
  iconSet?: boolean;
};

/** A saved app, or undefined when the value is not a whole one. */
export function parseSavedSlackApp(value: unknown): SavedSlackApp | undefined {
  if (!value || typeof value !== "object") return undefined;
  const saved = value as Record<string, unknown>;
  const text = (key: string) =>
    typeof saved[key] === "string" && saved[key] ? saved[key] : undefined;
  const appId = text("appId");
  const teamId = text("teamId");
  const userId = text("userId");
  const manifest = text("manifest");
  if (!appId || !teamId || !userId || !manifest) return undefined;
  return {
    appId,
    teamId,
    userId,
    manifest,
    installedManifest: text("installedManifest"),
    userToken: text("userToken"),
    appToken: text("appToken"),
    approvalRequested: text("approvalRequested"),
    iconSet: saved.iconSet === true,
  };
}

export type SlackResponse = Record<string, unknown> & {
  ok?: boolean;
  error?: string;
};

/**
 * Calls a Slack API method as the bot's browser session, or with `token`
 * in its place.
 */
export type SlackCall = (
  method: string,
  fields?: Record<string, string | Blob>,
  token?: string,
) => Promise<SlackResponse>;

export function sessionCall(
  session: { workspaceUrl: string; xoxc: string; xoxd: string },
  fetchImpl: typeof fetch = fetch,
  // A stalled call must not hold startup past the setup's own deadlines.
  timeoutMs = 20_000,
): SlackCall {
  return async (method, fields = {}, token) => {
    const form = new FormData();
    if (!token) form.set("token", session.xoxc);
    for (const [key, value] of Object.entries(fields)) form.set(key, value);
    const response = await fetchImpl(
      new URL(`/api/${method}`, session.workspaceUrl),
      {
        method: "POST",
        headers: token
          ? { authorization: `Bearer ${token}` }
          : { cookie: `d=${session.xoxd}` },
        body: form,
        signal: AbortSignal.timeout(timeoutMs),
      },
    );
    const body = await response.text();
    try {
      return JSON.parse(body) as SlackResponse;
    } catch {
      throw new Error(`${method} answered HTTP ${response.status}`);
    }
  };
}

export class SlackAppSetupError extends Error {}

export type SlackAppStore = {
  slackApp(): unknown;
  setSlackApp(app: SavedSlackApp | undefined): void;
};

export type SlackAppSetupOptions = {
  call: SlackCall;
  store: SlackAppStore;
  icon: () => Promise<Blob>;
  manifest?: object;
  sleep?: (ms: number) => Promise<unknown>;
  now?: () => number;
  // How often, and for how long, to check on an admin approval request.
  pollMs?: number;
  approvalWaitMs?: number;
  // How long to wait when the app's current tokens can carry on meanwhile.
  upgradeWaitMs?: number;
};

// Errors after which a saved app is no use any more.
const appGone = new Set(["app_not_found", "invalid_app_id", "app_deleted"]);
// Errors that say nothing about whether a token still works.
const tokenUnsure = new Set([
  "ratelimited",
  "internal_error",
  "fatal_error",
  "service_unavailable",
  "request_timeout",
]);

const appUrl = (appId: string) => `https://api.slack.com/apps/${appId}`;

/**
 * The tokens of HuddleFM's own Slack app: made from the manifest and
 * installed for the bot on first start, then kept in step with the manifest.
 * An install that needs an admin's approval asks for it once and waits a few
 * minutes for it; if it doesn't come, this throws, and the next start waits
 * on the same request again.
 */
export async function setUpSlackApp(options: SlackAppSetupOptions) {
  const {
    call,
    store,
    manifest = slackAppManifest,
    sleep = Bun.sleep,
    now = Date.now,
    pollMs = 5_000,
    approvalWaitMs = 5 * 60_000,
    upgradeWaitMs = 30_000,
  } = options;
  const version = manifestVersion(manifest);
  const manifestJson = JSON.stringify(manifest);

  const auth = await call("auth.test");
  if (!auth.ok || typeof auth.user_id !== "string")
    throw new Error(`auth.test failed: ${auth.error ?? "unknown_error"}`);
  const userId = auth.user_id;
  const teamId = String(auth.team_id ?? "");

  const save = (app: SavedSlackApp | undefined) => {
    store.setSlackApp(app);
    return app;
  };

  let app = parseSavedSlackApp(store.slackApp());
  if (app && (app.userId !== userId || app.teamId !== teamId)) {
    log.warn(
      { event: "slack_app_account_changed", appId: app.appId },
      `The saved Slack app ${app.appId} belongs to another account; setting up a new one`,
    );
    app = save(undefined);
  }

  const create = async () => {
    const created = await call("apps.manifest.create", {
      manifest: manifestJson,
    });
    if (!created.ok || typeof created.app_id !== "string")
      throw new Error(
        `apps.manifest.create failed: ${created.error ?? "unknown_error"}`,
      );
    log.info(
      { event: "slack_app_created", appId: created.app_id },
      `Created Slack app ${created.app_id}`,
    );
    return save({
      appId: created.app_id,
      teamId,
      userId,
      manifest: version,
    })!;
  };

  // Brings the app up to the current manifest, or answers undefined when it
  // no longer exists.
  const update = async (saved: SavedSlackApp) => {
    if (saved.manifest === version) return saved;
    const updated = await call("apps.manifest.update", {
      app_id: saved.appId,
      manifest: manifestJson,
    });
    if (!updated.ok && appGone.has(String(updated.error))) return undefined;
    if (!updated.ok)
      throw new Error(
        `apps.manifest.update failed: ${updated.error ?? "unknown_error"}`,
      );
    log.info(
      {
        event: "slack_app_updated",
        appId: saved.appId,
        permissionsUpdated: updated.permissions_updated === true,
      },
      `Updated Slack app ${saved.appId} to the current manifest`,
    );
    // Tokens keep working through a change that adds no permissions, unless
    // they were still waiting on permissions an earlier change added.
    const current =
      updated.permissions_updated !== true &&
      saved.installedManifest === saved.manifest;
    const nothingNew = updated.permissions_updated !== true;
    return save({
      ...saved,
      manifest: version,
      installedManifest: current ? version : saved.installedManifest,
      // A request for the same permissions still stands for this version.
      approvalRequested:
        nothingNew && saved.approvalRequested === saved.manifest
          ? version
          : saved.approvalRequested,
    })!;
  };

  const setIcon = async (saved: SavedSlackApp) => {
    try {
      const result = await call("apps.icon.set", {
        app_id: saved.appId,
        file: new File([await options.icon()], "huddlefm.png", {
          type: "image/png",
        }),
      });
      if (!result.ok) throw new Error(result.error ?? "unknown_error");
      return save({ ...saved, iconSet: true })!;
    } catch (error) {
      // The app works without its icon; the next start tries again.
      log.warn(
        { event: "slack_app_icon_failed", appId: saved.appId, err: error },
        "Could not set the Slack app's icon",
      );
      return saved;
    }
  };

  // Whether a saved token still works: the user token as the bot, checked
  // with auth.test, or the app-level token, by opening a Socket Mode URL.
  const tokenWorks = async (
    token: string,
    method: "auth.test" | "apps.connections.open",
  ) => {
    let result: SlackResponse;
    try {
      result = await call(method, {}, token);
    } catch (error) {
      result = { ok: false, error: "request_failed", err: error };
    }
    if (result.ok) return method !== "auth.test" || result.user_id === userId;
    if (result.error !== "request_failed" && !tokenUnsure.has(result.error!))
      return false;
    // A passing hiccup is no reason to install again.
    log.warn(
      {
        event: "slack_app_token_check_failed",
        error: result.error,
        err: result.err,
      },
      "Could not check a Slack app token",
    );
    return true;
  };

  // The status of the app's newest approval request: pending, approved,
  // denied or cancelled, "none" without one, or "unknown" if Slack didn't say.
  const requestStatus = async (appId: string) => {
    const listed = await call("apps.approvals.requests.list", {
      app_id: appId,
    });
    if (!listed.ok) {
      log.warn(
        {
          event: "slack_app_approval_check_failed",
          appId,
          error: listed.error,
        },
        "Could not check the Slack app's approval request",
      );
      return "unknown";
    }
    const requests = (
      Array.isArray(listed.requests) ? listed.requests : []
    ) as { team_id?: string; status?: string; date_created?: number }[];
    const ours = requests.filter((request) => request.team_id === teamId);
    const newest = (ours.length ? ours : requests).reduce<
      (typeof requests)[number] | undefined
    >(
      (latest, request) =>
        !latest || (request.date_created ?? 0) > (latest.date_created ?? 0)
          ? request
          : latest,
      undefined,
    );
    return newest?.status ?? "none";
  };

  if (app) app = await update(app);
  if (!app) app = await create();
  if (!app.iconSet) app = await setIcon(app);

  let previous =
    app.userToken &&
    app.appToken &&
    (
      await Promise.all([
        tokenWorks(app.userToken, "auth.test"),
        tokenWorks(app.appToken, "apps.connections.open"),
      ])
    ).every(Boolean)
      ? { xoxp: app.userToken, xapp: app.appToken }
      : undefined;
  // Tokens granted for an older manifest still do what they did, so they
  // carry on while a change to the app waits for approval.
  if (previous && app.installedManifest === version) return previous;

  // Gives up on an install that wasn't approved: carrying on with the
  // tokens there are, or failing startup without any.
  const notApproved = (installing: SavedSlackApp, pending: boolean) => {
    const event = pending
      ? "slack_app_approval_pending"
      : "slack_app_approval_denied";
    if (previous) {
      log.warn(
        { event, appId: installing.appId },
        pending
          ? `Slack app ${installing.appId} is still waiting for an admin's approval of its changes; carrying on with its current permissions`
          : `Slack admins did not approve the changes to app ${installing.appId}; carrying on with its current permissions`,
      );
      return previous;
    }
    log.error(
      { event, appId: installing.appId },
      pending
        ? `Slack app ${installing.appId} is still waiting for an admin's approval`
        : `Slack admins did not approve app ${installing.appId}`,
    );
    throw new SlackAppSetupError(
      pending
        ? `HuddleFM's Slack app ${installing.appId} needs a Slack admin's approval before it can be installed. HuddleFM will check again when it next starts.`
        : `Slack admins did not approve HuddleFM's Slack app ${installing.appId}. To ask again, delete it at ${appUrl(installing.appId)} and restart HuddleFM.`,
    );
  };

  // One wait covers the whole install. With tokens to carry on with it is
  // short, so a restart isn't held up while a change waits on an admin.
  let deadline =
    now() +
    (previous ? Math.min(approvalWaitMs, upgradeWaitMs) : approvalWaitMs);
  let recreated = false;
  let waiting = false;
  const install = async (
    app: SavedSlackApp,
  ): Promise<{ xoxp: string; xapp: string }> => {
    for (;;) {
      const installed = await call("apps.developerInstall", {
        app_id: app.appId,
      });
      const tokens = installed.api_access_tokens as
        { user?: string; app_level?: string } | undefined;
      if (installed.ok && tokens?.user && tokens.app_level) {
        save({
          ...app,
          userToken: tokens.user,
          appToken: tokens.app_level,
          installedManifest: version,
          approvalRequested: undefined,
        });
        log.info(
          { event: "slack_app_installed", appId: app.appId },
          `Installed Slack app ${app.appId}`,
        );
        return { xoxp: tokens.user, xapp: tokens.app_level };
      }
      const error = String(installed.error ?? "unknown_error");
      if (appGone.has(error) && !recreated) {
        log.warn(
          { event: "slack_app_missing", appId: app.appId },
          `Slack app ${app.appId} no longer exists; setting up a new one`,
        );
        recreated = true;
        previous = undefined;
        app = await setIcon(await create());
        // A new app has no tokens to carry on with, so it gets the full wait.
        deadline = now() + approvalWaitMs;
        continue;
      }

      let status: string;
      if (error === "app_approval_request_pending") status = "pending";
      else if (error === "app_approval_request_denied") status = "denied";
      else if (error !== "app_approval_request_eligible")
        throw new Error(`apps.developerInstall failed: ${error}`);
      else if (app.approvalRequested === version) {
        // Asked already: how that request stands says what comes next, and
        // one that has gone was withdrawn.
        status = await requestStatus(app.appId);
        if (status === "none") status = "cancelled";
      } else {
        const team =
          typeof installed.team_id === "string" &&
          installed.team_id.startsWith("T")
            ? installed.team_id
            : undefined;
        const requested = await call("apps.approvals.requests.create", {
          app: app.appId,
          ...(team ? { team_id: team } : {}),
        });
        if (!requested.ok)
          throw new Error(
            `apps.approvals.requests.create failed: ${requested.error ?? "unknown_error"}`,
          );
        app = save({ ...app, approvalRequested: version })!;
        log.info(
          { event: "slack_app_approval_requested", appId: app.appId },
          `Asked Slack admins to approve HuddleFM's app ${app.appId}`,
        );
        status = "pending";
      }

      if (!waiting) {
        waiting = true;
        log.warn(
          { event: "slack_app_approval_waiting", appId: app.appId },
          `Waiting for a Slack admin to approve HuddleFM's app ${app.appId}`,
        );
      }
      // An approval the install hasn't caught up with yet gets a moment.
      if (status === "approved") {
        if (now() >= deadline) return notApproved(app, true);
        await sleep(pollMs);
      }
      // A request Slack doesn't list yet is still open.
      while (
        status === "pending" ||
        status === "unknown" ||
        status === "none"
      ) {
        if (now() >= deadline) return notApproved(app, true);
        await sleep(pollMs);
        status = await requestStatus(app.appId);
      }
      if (status !== "approved") return notApproved(app, false);
    }
  };

  try {
    return await install(app);
  } catch (error) {
    // Working tokens carry on through anything but a settled answer, such
    // as a request to Slack that failed or timed out mid-upgrade.
    if (!previous || error instanceof SlackAppSetupError) throw error;
    log.warn(
      { event: "slack_app_upgrade_failed", appId: app.appId, err: error },
      `Could not update Slack app ${app.appId}'s permissions; carrying on with its current ones`,
    );
    return previous;
  }
}

/**
 * The Slack app tokens HuddleFM runs with: the ones it was given, or else
 * those of the app it sets up for itself.
 */
export async function slackAppTokens(
  config: {
    workspaceUrl: string;
    xoxp?: string;
    xapp?: string;
    workspaceXoxc?: string;
    xoxd: string;
  },
  store: SlackAppStore,
) {
  if (config.xoxp && config.xapp)
    return { xoxp: config.xoxp, xapp: config.xapp };
  if (!config.workspaceXoxc)
    throw new SlackAppSetupError(
      "Set SLACK_XOXC, the workspace's own browser session token, so HuddleFM can set up its Slack app, or set SLACK_XOXP and SLACK_XAPP",
    );
  return setUpSlackApp({
    call: sessionCall({
      workspaceUrl: config.workspaceUrl,
      xoxc: config.workspaceXoxc,
      xoxd: config.xoxd,
    }),
    store,
    icon: async () =>
      Bun.file(new URL("./slack-app-icon.png", import.meta.url)),
  });
}
