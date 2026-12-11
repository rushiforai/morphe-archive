import { expect, test } from "bun:test";
import { CompanionChannels } from "./companion-channels.ts";
import { Store } from "./store.ts";

function setup(accessible = false, restrictionFails = false) {
  const store = new Store(":memory:");
  const invited: string[] = [];
  const removed: string[] = [];
  const deleted: string[] = [];
  const restricted: string[] = [];
  const dms: string[] = [];
  const members = new Set<string>(["bot"]);
  const slack = {
    ensureChannelAccess: async () => accessible,
    createCompanionChannel: async () => "companion",
    restrictCompanionPosting: async (channelId: string, userId: string) => {
      restricted.push(`${channelId}:${userId}`);
      if (restrictionFails) throw new Error("failed");
    },
    inviteToChannel: async (_channelId: string, userId: string) => {
      invited.push(userId);
      if (members.has(userId)) return false;
      members.add(userId);
      return true;
    },
    removeFromChannel: async (_channelId: string, userId: string) => {
      removed.push(userId);
      members.delete(userId);
    },
  };
  const messages = {
    channelMembers: async () => ["bot", "host", "stale"],
    dm: async (userId: string, text: string) => {
      dms.push(`${userId}:${text}`);
      return undefined;
    },
    delete: async (_channelId: string, messageTs: string) => {
      deleted.push(messageTs);
    },
  };
  return {
    store,
    invited,
    removed,
    deleted,
    restricted,
    dms,
    manager: new CompanionChannels(store, slack, messages, "bot"),
  };
}

function createSession(store: Store, companionChannelId?: string) {
  store.createSession({
    id: "session",
    huddleId: "huddle",
    callId: "call",
    channelId: "companion",
    threadTs: "",
    ...(companionChannelId ? { companionChannelId } : {}),
    creatorId: "creator",
    volume: 0.6,
  });
}

function runCleanup(manager: CompanionChannels, now: number) {
  return (
    manager as unknown as { cleanup(now: number): Promise<void> }
  ).cleanup(now);
}

test("creates and reconciles a companion channel", async () => {
  const { store, manager, invited, removed, restricted, dms } = setup();
  expect(await manager.prepare("source", "host")).toBe("companion");
  expect(store.companionChannel("source")).toBe("companion");
  expect(restricted).toEqual(["companion:bot"]);
  await manager.activate("companion", ["host", "guest"]);
  expect(invited).toEqual(["host", "host", "guest"]);
  expect(removed).toEqual(["stale"]);
  expect(dms).toEqual([
    "host:You invited me to a huddle in <#source>, so I've added you to <#companion> to control the music.",
    "guest:You joined a huddle in <#source>, so I've added you to <#companion> to control the music.",
  ]);
  store.close();
});

test("leaves out users who turned controls channels off", async () => {
  const { store, manager, invited, removed, dms } = setup();
  store.setCompanionChannels("host", false);
  store.setCompanionChannels("guest", false);
  expect(await manager.prepare("source", "host")).toBe("companion");
  await manager.activate("companion", ["host", "guest", "friend"]);
  // Leaving the channel and being re-added on the way back doesn't add them
  // either.
  await manager.add("companion", "guest");
  expect(invited).toEqual(["friend"]);
  // They are still in the huddle, so they may stay if they are in it.
  expect(removed).toEqual(["stale"]);
  const hostNotice =
    "host:You’ve turned off being added to controls channels, so I haven’t added you to <#companion>, where the player for your huddle is. Mention me in the huddle’s thread to control the music, or with nothing else to be added for that huddle.";
  expect(dms).toEqual([
    hostNotice,
    "friend:You joined a huddle in <#source>, so I've added you to <#companion> to control the music.",
  ]);
  // The host is told where the player is once, not every session.
  await manager.prepare("source", "host", true);
  expect(dms.filter((dm) => dm === hostNotice)).toHaveLength(1);
  // Until they turn it on and off again.
  store.setCompanionChannels("host", true);
  store.setCompanionChannels("host", false);
  await manager.prepare("source", "host", true);
  expect(dms.filter((dm) => dm === hostNotice)).toHaveLength(2);
  store.close();
});

test("adds a user who turned controls channels off when they ask", async () => {
  const { store, manager, invited, dms } = setup();
  store.setCompanionChannels("guest", false);
  expect(await manager.prepare("source", "host")).toBe("companion");
  invited.length = 0;
  dms.length = 0;
  await manager.add("companion", "guest", "asked");
  expect(invited).toEqual(["guest"]);
  // They hear back in the thread they asked in, not in a DM.
  expect(dms).toEqual([]);
  // A channel that takes over the huddle's controls adds them as well.
  invited.length = 0;
  await manager.activate("companion", ["guest"]);
  expect(invited).toEqual(["guest"]);
  // Leaving takes the request back.
  invited.length = 0;
  manager.left("companion", "guest");
  await manager.activate("companion", ["guest"]);
  expect(invited).toEqual([]);
  // So does leaving the huddle, before the channel is cleaned up.
  await manager.add("companion", "guest", "asked");
  manager.removeLater("companion", "guest");
  invited.length = 0;
  await manager.activate("companion", ["guest"]);
  expect(invited).toEqual([]);
  // And ending the session.
  await manager.add("companion", "guest", "asked");
  manager.endSession("session", "companion", ["guest"]);
  invited.length = 0;
  await manager.activate("companion", ["guest"]);
  expect(invited).toEqual([]);
  // A channel no longer the source's still finds the request to take back.
  await manager.add("companion", "guest", "asked");
  store.clearCompanionChannel("source");
  manager.left("companion", "guest");
  store.setCompanionChannel("source", "companion");
  invited.length = 0;
  await manager.activate("companion", ["guest"]);
  expect(invited).toEqual([]);
  store.close();
});

test("continues when companion posting restrictions fail", async () => {
  const { store, manager, invited, dms } = setup(false, true);
  expect(await manager.prepare("source", "host")).toBe("companion");
  expect(invited).toEqual(["host"]);
  expect(dms).toEqual([
    "host:I couldn’t restrict posting in <#companion>, so anyone in it can post there. You can change this in the channel’s settings.",
    "host:You invited me to a huddle in <#source>, so I've added you to <#companion> to control the music.",
  ]);
  store.close();
});

test("uses an accessible source channel without creating a companion", async () => {
  const { store, manager, invited } = setup(true);
  expect(await manager.prepare("source", "host")).toBeUndefined();
  expect(invited).toEqual([]);
  store.close();
});

test("forces a companion channel for an accessible source", async () => {
  const { store, manager, invited, dms } = setup(true);
  expect(await manager.prepare("source", "host", true)).toBe("companion");
  expect(invited).toEqual(["host"]);
  expect(dms).toEqual([
    "host:You invited me to a huddle in <#source>, so I've added you to <#companion> to control the music.",
  ]);
  store.close();
});

test("DMs a participant when they are added after joining the huddle", async () => {
  const { store, manager, dms } = setup();
  await manager.prepare("source", "host");
  dms.length = 0;
  await manager.add("companion", "guest");
  expect(dms).toEqual([
    "guest:You joined a huddle in <#source>, so I've added you to <#companion> to control the music.",
  ]);
  store.close();
});

test("does not DM a participant who is already in the companion channel", async () => {
  const { store, manager, dms } = setup();
  store.setCompanionChannel("source", "companion");
  await manager.add("companion", "guest");
  dms.length = 0;
  await manager.add("companion", "guest");
  expect(dms).toEqual([]);
  store.close();
});

test("tells a participant when adding them to the companion channel fails", async () => {
  const store = new Store(":memory:");
  const dms: string[] = [];
  const manager = new CompanionChannels(
    store,
    {
      ensureChannelAccess: async () => false,
      createCompanionChannel: async () => "companion",
      restrictCompanionPosting: async () => {},
      inviteToChannel: async () => {
        throw new Error("restricted");
      },
      removeFromChannel: async () => {},
    },
    {
      dm: async (userId: string, text: string) => {
        dms.push(`${userId}:${text}`);
        return undefined;
      },
      delete: async () => {},
      channelMembers: async () => ["bot"],
    },
    "bot",
  );
  await manager.activate("companion", ["guest"]);
  expect(dms).toEqual([
    "guest:I couldn’t add you to the HuddleFM controls channel. Ask the host to restart the session.",
  ]);
  store.close();
});

test("cleans tracked members and messages after their deadlines", async () => {
  const { store, manager, removed, deleted } = setup();
  createSession(store);
  manager.recordMessage("session", "companion", "1.0");
  manager.removeLater("companion", "guest", 0);
  manager.endSession("session", "companion", ["host"]);
  manager.recordMessage("session", "companion", "2.0");
  const deadline = Date.now() + 10 * 60_000;
  await runCleanup(manager, deadline);
  expect(removed).toEqual(["guest", "host"]);
  expect(deleted).toEqual(["1.0", "2.0"]);
  store.close();
});

test("keeps companion player messages after a session is restored", async () => {
  const { store, manager, deleted } = setup();
  createSession(store);
  manager.recordMessage("session", "companion", "player");
  manager.endSession("session", "companion", ["host"]);
  manager.recordMessage("session", "companion", "recap");
  // resume() activates the session and reuses the recap message as the player
  store.activateSession("session", "playing");
  manager.recordMessage("session", "companion", "restored-player");
  const deadline = Date.now() + 10 * 60_000;
  await runCleanup(manager, deadline);
  expect(deleted).toEqual([]);
  expect(store.dueSessionMessages(deadline)).toEqual([]);
  store.close();
});

test("activateSession during message cleanup prevents deletion", async () => {
  const { store, manager, deleted } = setup();
  createSession(store);
  manager.recordMessage("session", "companion", "player");
  manager.endSession("session", "companion", ["host"]);
  const deadline = Date.now() + 10 * 60_000;
  expect(store.dueSessionMessages(deadline)).toHaveLength(1);

  // Cleanup already read the due job; restoring the session must still win.
  const claim = store.claimDueSessionMessage.bind(store);
  store.claimDueSessionMessage = (
    channelId: string,
    messageTs: string,
    now: number,
  ) => {
    store.activateSession("session", "playing");
    return claim(channelId, messageTs, now);
  };

  await runCleanup(manager, deadline);
  expect(deleted).toEqual([]);
  expect(store.dueSessionMessages(deadline)).toEqual([]);
  expect(
    store.claimDueSessionMessage("companion", "player", deadline),
  ).toBeFalse();
  store.close();
});

test("failed delete after activateSession does not restore cleanup", async () => {
  const store = new Store(":memory:");
  const slack = {
    ensureChannelAccess: async () => false,
    createCompanionChannel: async () => "companion",
    restrictCompanionPosting: async () => {},
    inviteToChannel: async () => true,
    removeFromChannel: async () => {},
  };
  const manager = new CompanionChannels(
    store,
    slack,
    {
      channelMembers: async () => ["bot"],
      dm: async () => undefined,
      delete: async () => {
        // Session restored while Slack delete is in flight, then delete fails.
        store.activateSession("session", "playing");
        throw new Error("slack failed");
      },
    },
    "bot",
  );
  createSession(store);
  manager.recordMessage("session", "companion", "player");
  manager.endSession("session", "companion", ["host"]);
  const deadline = Date.now() + 10 * 60_000;
  expect(store.dueSessionMessages(deadline)).toHaveLength(1);

  await runCleanup(manager, deadline);

  expect(store.dueSessionMessages(deadline)).toEqual([]);
  expect(
    store.db
      .query(
        "SELECT delete_at, next_attempt_at, attempts FROM session_messages WHERE channel_id = ? AND message_ts = ?",
      )
      .get("companion", "player"),
  ).toEqual({ delete_at: null, next_attempt_at: null, attempts: 0 });
  store.close();
});

test("reinvites a participant who rejoins during an in-flight removal", async () => {
  const store = new Store(":memory:");
  const operations: string[] = [];
  const dms: string[] = [];
  const members = new Set<string>(["user"]);
  const kickStarted = Promise.withResolvers<void>();
  const releaseKick = Promise.withResolvers<void>();
  const slack = {
    ensureChannelAccess: async () => false,
    createCompanionChannel: async () => "companion",
    restrictCompanionPosting: async () => {},
    inviteToChannel: async (_channelId: string, userId: string) => {
      operations.push("invite");
      if (members.has(userId)) return false;
      members.add(userId);
      return true;
    },
    removeFromChannel: async (_channelId: string, userId: string) => {
      operations.push("kick");
      members.delete(userId);
      kickStarted.resolve();
      await releaseKick.promise;
    },
  };
  const manager = new CompanionChannels(
    store,
    slack,
    {
      dm: async (userId: string, text: string) => {
        dms.push(`${userId}:${text}`);
        return undefined;
      },
      delete: async () => {},
      channelMembers: async () => [],
    },
    "bot",
  );
  store.setCompanionChannel("source", "companion");
  manager.removeLater("companion", "user", 0);
  const cleanup = runCleanup(manager, 10 * 60_000);
  await kickStarted.promise;
  const rejoin = manager.add("companion", "user");
  releaseKick.resolve();
  await Promise.all([cleanup, rejoin]);
  expect(operations).toEqual(["kick", "invite", "invite"]);
  expect(dms).toEqual([
    "user:You joined a huddle in <#source>, so I've added you to <#companion> to control the music.",
  ]);
  expect(store.companionRemovalDeadline("companion", "user")).toBeUndefined();
  store.close();
});

test("schedules persisted participants when abandoning a session", () => {
  const { store, manager } = setup();
  createSession(store, "companion");
  store.setSessionParticipants("session", ["bot", "host", "guest"]);
  manager.abandonSession("session");
  expect(
    store
      .dueCompanionRemovals(Date.now() + 10 * 60_000)
      .map(({ userId }) => userId)
      .sort(),
  ).toEqual(["guest", "host"]);
  store.close();
});

test("gives up on a kick or delete Slack keeps refusing", async () => {
  const store = new Store(":memory:");
  let kicks = 0;
  let deletes = 0;
  const manager = new CompanionChannels(
    store,
    {
      ensureChannelAccess: async () => false,
      createCompanionChannel: async () => "companion",
      restrictCompanionPosting: async () => {},
      inviteToChannel: async () => true,
      removeFromChannel: async () => {
        kicks++;
        throw new Error("conversations.kick: restricted_action");
      },
    },
    {
      channelMembers: async () => ["bot"],
      dm: async () => undefined,
      delete: async () => {
        deletes++;
        throw new Error("cant_delete_message");
      },
    },
    "bot",
  );
  createSession(store);
  manager.recordMessage("session", "companion", "player");
  manager.endSession("session", "companion", ["host"]);

  // Each pass is later than the longest wait between tries.
  let now = Date.now() + 10 * 60_000;
  for (let pass = 0; pass < 30; pass++, now += 5 * 60_000)
    await runCleanup(manager, now);

  expect(kicks).toBe(12);
  expect(deletes).toBe(12);
  expect(store.dueCompanionRemovals(now)).toEqual([]);
  expect(store.dueSessionMessages(now)).toEqual([]);
  expect(store.companionRemovalDeadline("companion", "host")).toBeUndefined();
  store.close();
});
