package fr.josselinonduty.snapchat.filter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.Loc;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.SnapStrings;

/**
 * Declarative UI-text hider rules. Each rule is its own toggleable feature: when the pref is on,
 * UpsellHider hides the matching TextView (and its small clickable container) on every pass.
 * Labels were taken from live Snapchat 14.33.1.0 hierarchies.
 */
public final class HiderRules {
    public static final class Rule {
        public final String id;
        public final String key;
        public final String label;
        public final boolean prefix; // true: startsWith(label); false: exact equals
        public final String title;
        public final String icon;

        Rule(String id, String key, String label, boolean prefix, String title, String icon) {
            this.id = id;
            this.key = key;
            this.label = label;
            this.prefix = prefix;
            this.title = title;
            this.icon = icon;
        }

        public String desc() {
            return (prefix ? "Hide \u201C" : "Hide \u201C") + label + (prefix ? "\u201D labels" : "\u201D");
        }
    }

    private static final List<Rule> RULES = new ArrayList<>();

    private static void exact(String id, String label, String title, String icon) {
        RULES.add(new Rule(id, "hide_ui_" + id, label, false, title, icon));
    }

    private static void prefix(String id, String label, String title, String icon) {
        RULES.add(new Rule(id, "hide_ui_" + id, label, true, title, icon));
    }

    static {
        // Chat list
        exact("camreply", "Camera Reply", "Hide Camera Reply pills", "message-circle");
        exact("doubletap", "Double-tap to reply", "Hide Double-tap to reply", "reply");
        exact("unread_chip", "Unread", "Hide Unread filter chip", "filter");
        exact("send_chip", "Sent", "Hide Sent labels", "check-check");
        exact("newchat_action", "New Chat", "Hide New Chat labels", "message-circle");
        exact("members_meta", "members", "Hide member counts", "users");
        prefix("receipt_opened", "Opened", "Hide Opened receipts", "eye-off");
        prefix("receipt_delivered", "Delivered", "Hide Delivered receipts", "check-check");
        prefix("receipt_received", "Received from", "Hide Received-from previews", "reply");

        // Chat screen
        exact("transcript", "Show transcript", "Hide Show transcript", "list-filter");
        exact("speed_1x", "1x", "Hide 1x speed label", "play");
        exact("yesterday", "Yesterday", "Hide Yesterday labels", "clock");
        exact("today", "TODAY", "Hide TODAY labels", "clock");
        exact("me_label", "ME", "Hide ME sender label", "user-round-check");
        exact("tap_to_view", "Tap to view", "Hide Tap to view", "eye-off");

        // Message long-press actions
        exact("act_save_in_chat", "Save in Chat", "Hide Save in Chat action", "bookmark");
        exact("act_copy", "Copy", "Hide Copy action", "bookmark");
        exact("act_chat_reply", "Chat Reply", "Hide Chat Reply action", "reply");
        exact("act_gen_song", "Generate song", "Hide Generate song action", "music");
        exact("act_forward", "Forward message", "Hide Forward message action", "send");
        exact("act_snap_reply", "Snap Reply", "Hide Snap Reply action", "send");
        exact("act_report", "Report", "Hide Report actions", "ban");

        // Profiles
        exact("group_members", "Group Members", "Hide Group Members header", "users");
        exact("public_profile", "Public Profile", "Hide Public Profile row", "user-round-check");
        exact("snap_map_row", "Snap Map", "Hide Snap Map profile row", "map-pin");
        exact("wallpaper", "Wallpaper", "Hide Wallpaper row", "image");
        exact("chat_colour", "Chat colour", "Hide Chat colour row", "droplet");
        exact("our_chat", "Our Chat", "Hide Our Chat header", "message-circle");
        exact("friendships_private", "Friendships are Private", "Hide Friendships are Private", "shield");

        // Camera / tabs
        exact("ai_lens", "AI Lens", "Hide AI Lens button", "sparkles");
        exact("memories_btn", "Memories", "Hide Memories label", "media");
        exact("camera_label", "Camera", "Hide Camera tab label", "image");
        exact("chat_label", "Chat", "Hide Chat tab label", "messages");
        exact("stories_label", "Stories", "Hide Stories tab label", "layout-list");
        exact("spotlight_label", "Spotlight", "Hide Spotlight tab label", "play");
        exact("map_label", "Map", "Hide Map tab label", "map-pin");
        exact("add_friends", "Add Friends", "Hide Add Friends buttons", "user-round-check");
        exact("quick_add", "Quick Add", "Hide Quick Add labels", "sparkles");
        exact("find_friends", "Find Friends", "Hide Find Friends labels", "search");
        exact("invite_friends", "Invite Friends", "Hide Invite Friends labels", "send");
        exact("search_label", "Search", "Hide Search labels", "search");
        exact("notifications", "Notifications", "Hide Notifications label", "bell-off");
        exact("settings_label", "Settings", "Hide Settings labels", "wrench");
        exact("privacy_policy", "Privacy Policy", "Hide Privacy Policy links", "shield");
        exact("terms", "Terms of Service", "Hide Terms links", "bookmark");
        exact("support", "Support", "Hide Support links", "info");
        exact("log_out", "Log Out", "Hide Log Out buttons", "log-out");
        exact("my_story", "My Story", "Hide My Story labels", "play");
        exact("my_stories", "My Stories", "Hide My Stories labels", "layout-list");
        exact("saved_label", "Saved", "Hide Saved labels", "download");
        exact("shared_label", "Shared", "Hide Shared labels", "send");
        exact("chat_history", "Chat History", "Hide Chat History", "clock");
        exact("keep_in_chat", "Keep in Chat", "Hide Keep in Chat", "bookmark");
        exact("delete_chat", "Delete Chat", "Hide Delete Chat action", "trash");
        exact("clear_chat", "Clear Chat", "Hide Clear Chat action", "trash");
        exact("pin_chat", "Pin Chat", "Hide Pin Chat action", "bookmark");
        exact("mute_chat", "Mute Chat", "Hide Mute Chat action", "bell-off");
        exact("unmute_chat", "Unmute", "Hide Unmute action", "bell-off");
        exact("block_user", "Block", "Hide Block action", "ban");
        exact("remove_friend", "Remove Friend", "Hide Remove Friend", "user-x");
        exact("view_profile", "View Profile", "Hide View Profile", "user-round-check");
        exact("edit_profile", "Edit Profile", "Hide Edit Profile", "pencil");
        exact("snapcode", "Snapcode", "Hide Snapcode labels", "layout-grid");
        exact("snap_code", "Snap Code", "Hide Snap Code labels", "layout-grid");
        exact("bitmoji", "Bitmoji", "Hide Bitmoji labels", "ghost");
        exact("outfit", "Outfit", "Hide Outfit labels", "sparkles");
        exact("birthday", "Birthday", "Hide Birthday labels", "clock");
        exact("subscribe", "Subscribe", "Hide Subscribe buttons", "star");
        exact("upgrade", "Upgrade", "Hide Upgrade buttons", "star");
        exact("free_trial", "Free Trial", "Hide Free Trial labels", "sparkle");
        exact("restore_purchases", "Restore Purchases", "Hide Restore Purchases", "restore");
        exact("manage_subscription", "Manage Subscription", "Hide Manage Subscription", "wrench");
        exact("story_replies", "Story Replies", "Hide Story Replies", "reply");
        exact("story_views", "Story Views", "Hide Story Views", "eye-off");
        prefix("saved_by", "Saved by", "Hide Saved by labels", "bookmark");
        exact("screen_recording", "Screen Recording", "Hide Screen Recording labels", "image-off");
        exact("viewed", "Viewed", "Hide Viewed labels", "eye-off");
        exact("pending", "Pending", "Hide Pending labels", "clock");
        exact("accepted", "Accepted", "Hide Accepted labels", "check-check");
        exact("added", "Added", "Hide Added labels", "check-check");
        exact("new_friend", "New Friend", "Hide New Friend labels", "user-round-check");
        exact("friend_request", "Friend Request", "Hide Friend Request labels", "user-round-check");
        exact("snapstreak", "Snapstreak", "Hide Snapstreak labels", "flame");
        exact("streak_restore_label", "Streak Restore", "Hide Streak Restore prompts", "flame");
        exact("camera_roll", "Camera Roll", "Hide Camera Roll labels", "media");
        exact("nearby", "Nearby", "Hide Nearby labels", "map-pin");
        exact("explore", "Explore", "Hide Explore labels", "search");
        exact("discover", "Discover", "Hide Discover labels", "search");
        exact("sounds", "Sounds", "Hide Sounds labels", "music");
        exact("lenses", "Lenses", "Hide Lenses labels", "sparkles");
        exact("filters", "Filters", "Hide Filters labels", "sliders-horizontal");
        exact("places", "Places", "Hide Places labels", "map-pin");
        exact("weather", "Weather", "Hide Weather labels", "sun");
        exact("community", "Community", "Hide Community labels", "users");
        exact("shared_stories", "Shared Stories", "Hide Shared Stories", "layout-list");
        exact("create_group", "Create Group", "Hide Create Group", "users");
        exact("new_group", "New Group", "Hide New Group", "users");
        exact("reply_action", "Reply", "Hide Reply labels", "reply");
        exact("send_action", "Send", "Hide Send labels", "send");
        exact("share_action", "Share", "Hide Share labels", "send");
        exact("save_action", "Save", "Hide Save labels", "download");
        exact("download_action", "Download", "Hide Download labels", "download");
        exact("copy_link", "Copy Link", "Hide Copy Link", "bookmark");
        exact("more_options", "More Options", "Hide More Options", "list-filter");
        exact("new_snap", "New Snap", "Hide New Snap labels", "sparkles");
        prefix("added_by", "Added by", "Hide Added-by labels", "user-round-check");
        exact("joined", "Joined", "Hide Joined labels", "clock");
        exact("left_label", "Left", "Hide Left labels", "log-out");
        exact("snapchat_plus", "Snapchat+", "Hide Snapchat+ label", "star");
        exact("snapchat_plus_long", "Snapchat Plus", "Hide Snapchat Plus labels", "star");
        exact("sponsored_action", "Sponsored", "Hide Sponsored labels", "ban");
        exact("ai_generated", "AI Generated", "Hide AI Generated labels", "sparkles");
        exact("ai_generated_lower", "AI-generated", "Hide AI-generated labels", "sparkles");
        exact("tap_to_load", "Tap to load", "Hide Tap to load", "download");
        exact("u2_add", "Add", "Hide 'Add'", "filter");
        exact("u2_add_friend", "Add Friend", "Hide 'Add Friend'", "ban");
        exact("u2_add_to_story", "Add to Story", "Hide 'Add to Story'", "user-round-check");
        exact("u2_all", "All", "Hide 'All'", "shield");
        exact("u2_allow", "Allow", "Hide 'Allow'", "eye-off");
        exact("u2_apply", "Apply", "Hide 'Apply'", "image-off");
        exact("u2_are_you_sure", "Are you sure?", "Hide 'Are you sure?'", "bell-off");
        exact("u2_back", "Back", "Hide 'Back'", "reply");
        exact("u2_blocked", "Blocked", "Hide 'Blocked'", "phone");
        exact("u2_cancel", "Cancel", "Hide 'Cancel'", "heart");
        exact("u2_chat_settings", "Chat Settings", "Hide 'Chat Settings'", "users");
        exact("u2_chats", "Chats", "Hide 'Chats'", "map-pin");
        exact("u2_clear", "Clear", "Hide 'Clear'", "layout-list");
        exact("u2_close", "Close", "Hide 'Close'", "play");
        exact("u2_confirm", "Confirm", "Hide 'Confirm'", "message-circle");
        exact("u2_continue", "Continue", "Hide 'Continue'", "send");
        exact("u2_create", "Create", "Hide 'Create'", "star");
        exact("u2_create_story", "Create Story", "Hide 'Create Story'", "clock");
        exact("u2_delete", "Delete", "Hide 'Delete'", "bookmark");
        exact("u2_done", "Done", "Hide 'Done'", "trash");
        exact("u2_edit", "Edit", "Hide 'Edit'", "restore");
        exact("u2_edit_chat", "Edit Chat", "Hide 'Edit Chat'", "timer");
        exact("u2_edit_snap", "Edit Snap", "Hide 'Edit Snap'", "lock");
        exact("u2_email", "Email", "Hide 'Email'", "lock-open");
        exact("u2_emoji", "Emoji", "Hide 'Emoji'", "flame");
        exact("u2_everyone", "Everyone", "Hide 'Everyone'", "log-out");
        exact("u2_favorite", "Favorite", "Hide 'Favorite'", "pen-off");
        exact("u2_favorites", "Favorites", "Hide 'Favorites'", "user-x");
        exact("u2_filter", "Filter", "Hide 'Filter'", "ghost");
        exact("u2_flash", "Flash", "Hide 'Flash'", "sparkle");
        exact("u2_friends", "Friends", "Hide 'Friends'", "bot");
        exact("u2_friends_only", "Friends Only", "Hide 'Friends Only'", "download");
        exact("u2_get_started", "Get Started", "Hide 'Get Started'", "image");
        exact("u2_group", "Group", "Hide 'Group'", "film");
        exact("u2_group_chat", "Group Chat", "Hide 'Group Chat'", "music");
        exact("u2_hide", "Hide", "Hide 'Hide'", "contrast");
        exact("u2_hide_story", "Hide Story", "Hide 'Hide Story'", "droplet");
        exact("u2_invite", "Invite", "Hide 'Invite'", "paintbrush");
        exact("u2_join", "Join", "Hide 'Join'", "layers");
        exact("u2_leave", "Leave", "Hide 'Leave'", "search");
        exact("u2_leave_group", "Leave Group", "Hide 'Leave Group'", "info");
        exact("u2_lens", "Lens", "Hide 'Lens'", "wrench");
        exact("u2_mute_story", "Mute Story", "Hide 'Mute Story'", "archive");
        exact("u2_my_friends", "My Friends", "Hide 'My Friends'", "folder-open");
        exact("u2_name", "Name", "Hide 'Name'", "navigation");
        exact("u2_next", "Next", "Hide 'Next'", "check-check");
        exact("u2_no_thanks", "No Thanks", "Hide 'No Thanks'", "circle-slash");
        exact("u2_ok", "OK", "Hide 'OK'", "activity");
        exact("u2_open", "Open", "Hide 'Open'", "sun");
        exact("u2_open_settings", "Open Settings", "Hide 'Open Settings'", "link");
        exact("u2_options", "Options", "Hide 'Options'", "list-filter");
        exact("u2_play", "Play", "Hide 'Play'", "pencil");
        exact("u2_privacy", "Privacy", "Hide 'Privacy'", "sparkles");
        exact("u2_profile", "Profile", "Hide 'Profile'", "filter");
        exact("u2_public", "Public", "Hide 'Public'", "ban");
        exact("u2_remove", "Remove", "Hide 'Remove'", "user-round-check");
        exact("u2_restore", "Restore", "Hide 'Restore'", "shield");
        exact("u2_save_to_camera_roll", "Save to Camera Roll", "Hide 'Save to Camera Roll'", "eye-off");
        exact("u2_send_to", "Send To", "Hide 'Send To'", "image-off");
        exact("u2_share_profile", "Share Profile", "Hide 'Share Profile'", "bell-off");
        exact("u2_share_story", "Share Story", "Hide 'Share Story'", "reply");
        exact("u2_show_more", "Show More", "Hide 'Show More'", "phone");
        exact("u2_skip", "Skip", "Hide 'Skip'", "heart");
        exact("u2_snap", "Snap", "Hide 'Snap'", "users");
        exact("u2_snapchat", "Snapchat", "Hide 'Snapchat'", "map-pin");
        exact("u2_sound", "Sound", "Hide 'Sound'", "layout-list");
        exact("u2_stickers", "Stickers", "Hide 'Stickers'", "play");
        exact("u2_story", "Story", "Hide 'Story'", "message-circle");
        exact("u2_take_a_snap", "Take a Snap", "Hide 'Take a Snap'", "send");
        exact("u2_theme", "Theme", "Hide 'Theme'", "star");
        exact("u2_try_again", "Try Again", "Hide 'Try Again'", "clock");
        exact("u2_unblock", "Unblock", "Hide 'Unblock'", "bookmark");
        exact("u2_unsave", "Unsave", "Hide 'Unsave'", "trash");
        exact("u2_upload", "Upload", "Hide 'Upload'", "restore");
        exact("u2_video_call", "Video Call", "Hide 'Video Call'", "timer");
        exact("u2_voice_call", "Voice Call", "Hide 'Voice Call'", "lock");
        exact("u2_watch", "Watch", "Hide 'Watch'", "lock-open");
        exact("u2_yes", "Yes", "Hide 'Yes'", "flame");
        exact("u2_you", "You", "Hide 'You'", "log-out");
        exact("u2_added_me", "Added Me", "Hide 'Added Me'", "pen-off");
        exact("u2_decline", "Decline", "Hide 'Decline'", "user-x");
        exact("u2_ignore", "Ignore", "Hide 'Ignore'", "ghost");
        exact("u2_report_a_problem", "Report a Problem", "Hide 'Report a Problem'", "sparkle");
        exact("u2_help", "Help", "Hide 'Help'", "bot");
        exact("u2_account_settings", "Account Settings", "Hide 'Account Settings'", "download");
        exact("u2_data_saver", "Data Saver", "Hide 'Data Saver'", "image");
        exact("u2_delete_account", "Delete Account", "Hide 'Delete Account'", "film");
        exact("u2_display_name", "Display Name", "Hide 'Display Name'", "music");
        exact("u2_email_address", "Email Address", "Hide 'Email Address'", "contrast");
        exact("u2_feedback", "Feedback", "Hide 'Feedback'", "droplet");
        exact("u2_friendship_profile", "Friendship Profile", "Hide 'Friendship Profile'", "paintbrush");
        exact("u2_ghost_mode", "Ghost Mode", "Hide 'Ghost Mode'", "layers");
        exact("u2_location", "Location", "Hide 'Location'", "search");
        exact("u2_login", "Login", "Hide 'Login'", "info");
        exact("u2_password", "Password", "Hide 'Password'", "wrench");
        exact("u2_pause", "Pause", "Hide 'Pause'", "archive");
        exact("u2_phone_number", "Phone Number", "Hide 'Phone Number'", "folder-open");
        exact("u2_privacy_settings", "Privacy Settings", "Hide 'Privacy Settings'", "navigation");
        exact("u2_reset_password", "Reset Password", "Hide 'Reset Password'", "check-check");
        exact("u2_security", "Security", "Hide 'Security'", "circle-slash");
        exact("u2_snapchat_support", "Snapchat Support", "Hide 'Snapchat Support'", "activity");
        exact("u2_status", "Status", "Hide 'Status'", "sun");
        exact("u2_username", "Username", "Hide 'Username'", "link");
        exact("u2_zoom", "Zoom", "Hide 'Zoom'", "list-filter");
        exact("u2_view", "View", "Hide 'View'", "pencil");
        exact("u2_view_all", "View All", "Hide 'View All'", "sparkles");
        exact("u2_view_more", "View More", "Hide 'View More'", "filter");
        exact("u2_cancel_subscription", "Cancel Subscription", "Hide 'Cancel Subscription'", "ban");
        exact("u2_add_to_favorites", "Add to Favorites", "Hide 'Add to Favorites'", "user-round-check");
        exact("u2_remove_from_favorites", "Remove from Favorites", "Hide 'Remove from Favorites'", "shield");
        exact("u2_unmute_story", "Unmute Story", "Hide 'Unmute Story'", "eye-off");
        exact("u2_open_in_browser", "Open in Browser", "Hide 'Open in Browser'", "image-off");
        exact("u2_learn_more", "Learn More", "Hide 'Learn More'", "bell-off");
        exact("u2_got_it", "Got It", "Hide 'Got It'", "reply");
        exact("u2_dismiss", "Dismiss", "Hide 'Dismiss'", "phone");
        exact("u2_later", "Later", "Hide 'Later'", "heart");
        exact("u2_not_now", "Not Now", "Hide 'Not Now'", "users");
        exact("u2_remind_me", "Remind Me", "Hide 'Remind Me'", "map-pin");
        exact("u2_update", "Update", "Hide 'Update'", "layout-list");
        exact("u2_update_now", "Update Now", "Hide 'Update Now'", "play");
        exact("u2_install", "Install", "Hide 'Install'", "message-circle");
        exact("u2_send_feedback", "Send Feedback", "Hide 'Send Feedback'", "send");
        exact("u2_invite_via", "Invite via", "Hide 'Invite via'", "star");
        exact("u2_scan", "Scan", "Hide 'Scan'", "clock");
        exact("u2_scan_snapcode", "Scan Snapcode", "Hide 'Scan Snapcode'", "bookmark");
        exact("u2_groups", "Groups", "Hide 'Groups'", "trash");
        exact("u2_unreplied", "Unreplied", "Hide 'Unreplied'", "restore");
        exact("u2_calls", "Calls", "Hide 'Calls'", "timer");
        exact("u2_best_friends", "Best Friends", "Hide 'Best Friends'", "lock");
        exact("u2_new_reactions", "New Reactions", "Hide 'New Reactions'", "lock-open");
    }

    private HiderRules() {}

    public static List<Rule> all() {
        return RULES;
    }

    public static boolean matches(String text) {
        if (text == null) return false;
        String s = text.trim();
        if (s.length() < 1 || s.length() > 160) return false;
        String lower = s.toLowerCase(Locale.US);
        if (Prefs.getBool(Prefs.BC_PAUSED, false)) return false;
        boolean turkish = Loc.turkish();
        for (Rule r : RULES) {
            if (!RemoveAnythingCatalog.isEligible(r.id)) continue;
            if (!Prefs.getBool(r.key, false)) continue;
            String label = r.label.toLowerCase(Locale.US);
            if (r.prefix ? lower.startsWith(label) : lower.equals(label)) return true;
            if (turkish) {
                String alt = SnapStrings.tr(r.label);
                if (alt != null && !alt.equals(r.label)) {
                    String localized = alt.toLowerCase(Locale.US);
                    if (r.prefix ? lower.startsWith(localized) : lower.equals(localized)) return true;
                }
            }
        }
        return false;
    }
}
