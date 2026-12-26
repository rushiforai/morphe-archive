import type { ChannelManagers } from "./channel-managers.ts";
import type { WorkspaceAdmins } from "./workspace-admins.ts";

/** What a user may change about a channel from outside any session. */
export type ChannelRoles = {
  // Auto join, the channel's defaults and its saved sessions: the configured
  // manager and the channel's managers.
  manage: boolean;
  // Turning HuddleFM off or back on in the channel, and ending its session:
  // those, and workspace admins too.
  block: boolean;
};

const none: ChannelRoles = { manage: false, block: false };

/**
 * Whether a channel's roles let a user change it. Channel managers and
 * workspace admins count only while CHANNEL_MANAGER_PERMISSIONS and
 * WORKSPACE_ADMIN_PERMISSIONS grant them something, which their lookups
 * already answer; the configured manager can do everything. Direct messages
 * have no channel to change, and excluded users change nothing.
 */
export class ChannelAccess {
  constructor(
    private deps: {
      managerUserId?: string;
      excludedUserIds: ReadonlySet<string>;
      workspaceAdmins?: Pick<WorkspaceAdmins, "resolve">;
      channelManagers?: Pick<ChannelManagers, "resolve">;
    },
  ) {}

  async roles(channelId: string, userId: string): Promise<ChannelRoles> {
    const { managerUserId, excludedUserIds } = this.deps;
    if (!channelId || channelId.startsWith("D") || excludedUserIds.has(userId))
      return none;
    if (managerUserId && userId === managerUserId)
      return { manage: true, block: true };
    const [manager, admin] = await Promise.all([
      this.deps.channelManagers?.resolve(channelId, userId) ?? false,
      this.deps.workspaceAdmins?.resolve(userId) ?? false,
    ]);
    return { manage: manager, block: manager || admin };
  }
}
