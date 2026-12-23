package app.ra1nify.f4t.extension.twitter;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure DTO representing an X Community (mapped from GraphQL CommunityFragment).
 */
public final class CommunityModel {

    public static final class Rule {
        public String id = "";
        public String name = "";
        public String description = "";

        public Rule() {
        }

        public Rule(String id, String name, String description) {
            this.id = id != null ? id : "";
            this.name = name != null ? name : "";
            this.description = description != null ? description : "";
        }
    }

    public static final class Topic {
        public String id = "";
        public String name = "";
        public final List<Topic> subtopics = new ArrayList<>();

        public Topic() {
        }

        public Topic(String id, String name) {
            this.id = id != null ? id : "";
            this.name = name != null ? name : "";
        }
    }

    public String id = "";
    public String name = "";
    public String description = "";
    public String bannerUrl = "";
    public String role = "";
    public String creatorId = "";
    public String creatorName = "";
    public String creatorHandle = "";
    public long memberCount;
    public long moderatorCount;
    public long createdAtMs;
    public boolean isPinned;
    public boolean canJoin;
    public String joinUnavailableReason = "";
    public String joinUnavailableMessage = "";
    public boolean canLeave;
    public String leaveUnavailableReason = "";
    public String leaveUnavailableMessage = "";
    public final List<Rule> rules = new ArrayList<>();

    public CommunityModel() {
    }

    public boolean isMember() {
        return "Member".equalsIgnoreCase(role)
                || "Moderator".equalsIgnoreCase(role)
                || "Admin".equalsIgnoreCase(role);
    }

    public boolean isModeratorOrAdmin() {
        return "Moderator".equalsIgnoreCase(role)
                || "Admin".equalsIgnoreCase(role);
    }
}
