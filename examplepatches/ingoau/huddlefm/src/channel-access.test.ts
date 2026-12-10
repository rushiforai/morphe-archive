import { expect, test } from "bun:test";
import { ChannelAccess } from "./channel-access.ts";
import { ChannelManagers } from "./channel-managers.ts";
import type { RolePermissions } from "./config.ts";
import { WorkspaceAdmins } from "./workspace-admins.ts";

function access(
  permissions: { managers?: RolePermissions; admins?: RolePermissions } = {},
) {
  return new ChannelAccess({
    managerUserId: "boss",
    excludedUserIds: new Set(["excluded"]),
    channelManagers: new ChannelManagers(async () => ["manager", "excluded"], {
      permissions: permissions.managers ?? "end",
    }),
    workspaceAdmins: new WorkspaceAdmins(async (userId) => userId === "admin", {
      permissions: permissions.admins ?? "end",
    }),
  });
}

test("channel managers manage a channel, and admins may also turn it off", async () => {
  const roles = access();
  expect(await roles.roles("C1", "manager")).toEqual({
    manage: true,
    block: true,
  });
  expect(await roles.roles("C1", "admin")).toEqual({
    manage: false,
    block: true,
  });
  expect(await roles.roles("C1", "guest")).toEqual({
    manage: false,
    block: false,
  });
  // The configured manager can do everything.
  expect(await roles.roles("C1", "boss")).toEqual({
    manage: true,
    block: true,
  });
});

test("roles granted nothing, excluded users and DMs change nothing", async () => {
  const none = access({ managers: "none", admins: "none" });
  expect(await none.roles("C1", "manager")).toEqual({
    manage: false,
    block: false,
  });
  expect(await none.roles("C1", "admin")).toEqual({
    manage: false,
    block: false,
  });
  expect(await none.roles("C1", "boss")).toEqual({
    manage: true,
    block: true,
  });
  expect(await access().roles("C1", "excluded")).toEqual({
    manage: false,
    block: false,
  });
  expect(await access().roles("D1", "boss")).toEqual({
    manage: false,
    block: false,
  });
});
