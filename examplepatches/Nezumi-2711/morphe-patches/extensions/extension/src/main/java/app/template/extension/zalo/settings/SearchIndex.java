package app.template.extension.zalo.settings;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Registry of every Nezumi setting row, and the bridge that lists them in Zalo's own Settings search.
 *
 * <p><b>Registry.</b> One {@link Entry} per row (key, Vietnamese and English title, feature bit,
 * location, stable search id). The registry is the single source of truth for row titles: the page
 * builders take their label from {@link #of} and create rows through {@link #row} / {@link #toggleRow},
 * which tag the row view with its entry so {@link SearchReveal} can scroll to it.
 * Search ids are {@code 90000 + n}; {@code n} is assigned explicitly below and must never change or be
 * reused once shipped (recent searches store the id). New entries take the next free {@code n}.
 *
 * <p><b>Applied features.</b> {@link NezumiBuildInfo#appliedFeatures()} is baked at patch time (a
 * comma-separated list of {@code NezumiSettings.attachXxx} method names); {@link #appliedMask()} maps it
 * to feature bits through {@link NezumiSettings#featureOf}. Unbaked (empty) means "unknown": only the
 * always-on rows (feature 0: About, General, Updates, Backup &amp; restore) and the page itself are
 * indexed, never a row whose feature may be missing.
 *
 * <p><b>Runtime API, called from smali injected into Zalo (no Zalo class is referenced here):</b>
 * <ul>
 * <li>{@link #append(Object, String)}: in {@code j820.h()V} ({@code Lp000/j820;->m34895h}), call
 *   {@code SearchIndex.append(nsb.d, "<descriptor>")} <b>after</b> the locale loop that fills
 *   {@code syn.l} and right <b>before</b> {@code nsb.b.set(true)}. {@code nsb.d} is the shared index
 *   ({@code x9k}, an ArrayList). The descriptor is seven {@code ;}-separated names, no spaces:
 *   {@code <syn class>;<id field>;<parentId field>;<title field>;<titleRes field>;<icon field>;<langMap field>}
 *   e.g. {@code p000.syn;c;b;d;f;g;l} (class name in {@code Class.forName} form, dots not slashes).
 *   It needs the string resource {@code nezumi_search_title} (the group name, "Nezumi") and skips
 *   everything when it is missing. Idempotent: ids already in the list are skipped.</li>
 * <li>{@link #onClick(Object)} / {@link #onClick(Object, Object)}: in
 *   {@code SearchSettingView.U6(I)V} right after {@code syn = dnf.O(i)} (pass the {@code syn} and, as
 *   the second argument, {@code this} or any object with a {@code getContext()}/{@code getActivity()}),
 *   and in {@code vkc.run()} right before its {@code switch (syn.c)} (pass the {@code syn}). When it
 *   returns {@code true} the click was Nezumi's: return from the method, skip the switch.</li>
 * <li>{@link #iconFor(int)} (optional): Zalo draws the group icon of the first result of a group with
 *   {@code j820.m34891d(parentId)}, which is 0 for an unknown group. Hook the start of
 *   {@code m34891d(I)I}: {@code r = SearchIndex.iconFor(i); if (r != 0) return r;}.</li>
 * </ul>
 * All of it is exception-safe: a failure is logged and Zalo carries on without the Nezumi entries.
 */
public final class SearchIndex {
    private SearchIndex() { }

    private static final String TAG = "SearchIndex";

    /** Search id of {@code n}: {@code BASE_ID + n}. */
    public static final int BASE_ID = 90000;

    /**
     * The group id every Nezumi result lists under. It is the id of the "Nezumi's Settings" entry itself
     * (entry 0), as Zalo's own groups are their first entry (id == parent id), and sits far above Zalo's
     * own ids (1..165), so {@code pan.n(id)} (default: visible) never hides it.
     */
    public static final int PARENT_ID = BASE_ID;

    /** The string resource ({@code strings.xml}) the Kotlin patch adds: the group name shown as breadcrumb/recents label. */
    private static final String TITLE_RESOURCE = "nezumi_search_title";

    /** Where a row lives. */
    public enum Location {
        /** The page itself, no row. */
        PAGE,
        /** The main Nezumi's Settings page. */
        MAIN,
        /** The "Customize appearance" sub-page. */
        APPEARANCE
    }

    /** One setting row. */
    public static final class Entry {
        private final int n;
        private final String key;
        private final String vi;
        private final String en;
        private final long feature;
        private final Location location;

        private Entry(int n, String key, String vi, String en, long feature, Location location) {
            this.n = n;
            this.key = key;
            this.vi = vi;
            this.en = en;
            this.feature = feature;
            this.location = location;
        }

        public String key() {
            return key;
        }

        public int id() {
            return BASE_ID + n;
        }

        public Location location() {
            return location;
        }

        /** The row title: Vietnamese when {@code vietnamese}, otherwise English. */
        public String title(boolean vietnamese) {
            return vietnamese ? vi : en;
        }

        /** Whether the row exists with the given applied-feature mask; feature 0 is always on. */
        boolean applies(long mask) {
            return feature == 0 || (mask & feature) != 0;
        }
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static final Map<String, Entry> BY_KEY = new LinkedHashMap<>();
    private static final Map<Integer, Entry> BY_ID = new HashMap<>();

    private static void add(int n, String key, String vi, String en, long feature, Location location) {
        Entry entry = new Entry(n, key, vi, en, feature, location);
        ENTRIES.add(entry);
        BY_KEY.put(key, entry);
        BY_ID.put(entry.id(), entry);
    }

    static {
        add(0, "nezumi_page", "Nezumi's Settings", "Nezumi's Settings", 0, Location.PAGE);
        add(1, "about", "Nezumi Patches", "Nezumi Patches", 0, Location.MAIN);
        add(2, "rename_entry", "Đổi tên mục cài đặt", "Rename settings entry", 0, Location.MAIN);
        add(3, "online_status", "Ẩn trạng thái hoạt động", "Hide activity status", NezumiSettingsPage.FEATURE_ONLINE_STATUS, Location.MAIN);
        add(4, "reaction", "Mở khóa biểu tượng cảm xúc", "Unlock reaction icons", NezumiSettingsPage.FEATURE_REACTION, Location.MAIN);
        add(5, "typing", "Ẩn trạng thái đang nhập", "Hide typing status", NezumiSettingsPage.FEATURE_TYPING, Location.MAIN);
        add(6, "read_receipts", "Ẩn trạng thái đã xem", "Hide read receipts", NezumiSettingsPage.FEATURE_READ_RECEIPTS, Location.MAIN);
        add(7, "mark_as_read", "Hiện nút Đánh dấu đã xem", "Show Mark as read button", NezumiSettingsPage.FEATURE_READ_RECEIPTS, Location.MAIN);
        add(8, "delivery_receipts", "Ẩn trạng thái đã nhận", "Hide delivery receipts", NezumiSettingsPage.FEATURE_DELIVERY_RECEIPTS, Location.MAIN);
        add(9, "conversation_protection", "Gỡ giới hạn hội thoại được bảo vệ", "Bypass conversation protection", NezumiSettingsPage.FEATURE_CONVERSATION_PROTECTION, Location.MAIN);
        add(10, "recalled_messages", "Giữ tin nhắn đã thu hồi", "Keep recalled messages", NezumiSettingsPage.FEATURE_RECALLED_MESSAGES, Location.MAIN);
        add(11, "rich_text", "Thanh định dạng văn bản", "Text formatting toolbar", NezumiSettingsPage.FEATURE_RICH_TEXT, Location.MAIN);
        add(12, "message_input_lines", "Số dòng ô nhập tin nhắn", "Message input lines", NezumiSettingsPage.FEATURE_MESSAGE_INPUT_LINES, Location.MAIN);
        add(13, "appearance", "Tùy chỉnh giao diện", "Customize appearance", NezumiSettingsPage.FEATURES_APPEARANCE, Location.MAIN);
        add(14, "modern_ui", "Modern UI", "Modern UI", NezumiSettingsPage.FEATURE_MODERN_UI, Location.APPEARANCE);
        add(16, "navigation_tabs", "Thanh điều hướng", "Navigation tabs", NezumiSettingsPage.FEATURE_NAVIGATION_TABS, Location.APPEARANCE);
        add(17, "liquid_glass", "Thanh điều hướng kính lỏng", "Liquid glass navigation bar", NezumiSettingsPage.FEATURE_LIQUID_GLASS_NAV, Location.APPEARANCE);
        add(18, "liquid_glass_customize", "Tuỳ chỉnh kính lỏng", "Customize liquid glass", NezumiSettingsPage.FEATURE_LIQUID_GLASS_NAV, Location.APPEARANCE);
        add(19, "app_icon", "Biểu tượng ứng dụng", "App icon", NezumiSettingsPage.FEATURE_APP_ICON, Location.APPEARANCE);
        add(20, "app_name", "Tên ứng dụng", "App name", NezumiSettingsPage.FEATURE_APP_ICON, Location.APPEARANCE);
        add(21, "accent_switch", "Tùy chỉnh màu chủ đạo", "Custom accent color", NezumiSettingsPage.FEATURE_ACCENT_COLOR, Location.APPEARANCE);
        add(22, "accent_color", "Màu chủ đạo", "Accent color", NezumiSettingsPage.FEATURE_ACCENT_COLOR, Location.APPEARANCE);
        add(23, "accent_header_end", "Màu cuối thanh tiêu đề", "Header gradient end", NezumiSettingsPage.FEATURE_ACCENT_COLOR, Location.APPEARANCE);
        add(24, "custom_font", "Phông chữ tùy chọn", "Custom font", NezumiSettingsPage.FEATURE_CUSTOM_FONT, Location.APPEARANCE);
        add(25, "feed_ads", "Ẩn quảng cáo Bảng tin", "Hide feed ads", NezumiSettingsPage.FEATURE_FEED_ADS, Location.MAIN);
        add(26, "video_ads", "Ẩn quảng cáo Zalo Video", "Hide Zalo Video ads", NezumiSettingsPage.FEATURE_VIDEO_ADS, Location.MAIN);
        add(27, "labels_tab_bar", "Thanh tab thẻ phân loại", "Label tab bar", NezumiSettingsPage.FEATURE_CONVERSATION_LABELS, Location.MAIN);
        add(28, "labels_arrange", "Sắp xếp tab", "Arrange tabs", NezumiSettingsPage.FEATURE_CONVERSATION_LABELS, Location.MAIN);
        add(30, "media_box", "Ẩn Media Box", "Hide Media Box", NezumiSettingsPage.FEATURE_MEDIA_BOX, Location.MAIN);
        add(31, "business_box", "Ẩn Business Box", "Hide Business Box", NezumiSettingsPage.FEATURE_BUSINESS_BOX, Location.MAIN);
        add(32, "oa_hide", "Ẩn tài khoản OA", "Hide OA accounts", NezumiSettingsPage.FEATURE_OA_MESSAGES, Location.MAIN);
        add(33, "oa_mute", "Tắt thông báo tài khoản OA", "Mute OA accounts", NezumiSettingsPage.FEATURE_OA_MESSAGES, Location.MAIN);
        add(34, "mute_mention_all", "Chặn @All trong nhóm đã tắt thông báo", "Block @All in muted chats", NezumiSettingsPage.FEATURE_MUTE_MENTION_ALL, Location.MAIN);
        add(35, "keyword_filter", "Lọc thông báo theo từ khóa", "Notification keyword filter", NezumiSettingsPage.FEATURE_NOTIFICATION_KEYWORD_FILTER, Location.MAIN);
        add(36, "keyword_list", "Từ khóa", "Keywords", NezumiSettingsPage.FEATURE_NOTIFICATION_KEYWORD_FILTER, Location.MAIN);
        add(37, "message_ads", "Ẩn quảng cáo trong Messages", "Hide ads in Messages", NezumiSettingsPage.FEATURE_MESSAGE_ADS, Location.MAIN);
        add(38, "sound_notification", "Âm báo tin nhắn", "Notification sound", NezumiSettingsPage.FEATURE_CUSTOM_SOUNDS, Location.MAIN);
        add(39, "sound_ringtone", "Nhạc chuông cuộc gọi", "Incoming-call ringtone", NezumiSettingsPage.FEATURE_CUSTOM_SOUNDS, Location.MAIN);
        add(40, "camera_real_photo", "Chụp ảnh độ phân giải đầy đủ", "Full-resolution photos", NezumiSettingsPage.FEATURE_CAMERA_CAPTURE, Location.MAIN);
        add(41, "camera_max_quality", "Chụp chất lượng tối đa", "Maximum quality capture", NezumiSettingsPage.FEATURE_CAMERA_CAPTURE, Location.MAIN);
        add(42, "call_background", "Nền đen cho màn hình cuộc gọi", "True-black call screen", NezumiSettingsPage.FEATURE_CALL_BACKGROUND, Location.MAIN);
        add(43, "auto_skin_filter", "Tự bật Mịn da khi gọi video", "Auto skin smoothing in video calls", NezumiSettingsPage.FEATURE_AUTO_SKIN_FILTER, Location.MAIN);
        add(44, "call_record_button", "Hiện nút ghi âm", "Show record button", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(45, "call_record_auto", "Tự động ghi âm cuộc gọi", "Auto-record calls", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(46, "call_record_auto_voice", "Cuộc gọi thoại", "Voice calls", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(47, "call_record_auto_video", "Cuộc gọi video", "Video calls", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(48, "call_record_auto_group", "Cuộc gọi nhóm", "Group calls", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(49, "call_audio_format", "Định dạng âm thanh", "Audio format", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(50, "call_record_video", "Ghi hình video call", "Record video of video calls", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(51, "call_record_remote_only", "Chỉ ghi hình người bên kia", "Record only the other person", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(52, "call_video_quality", "Chất lượng video", "Video quality", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(53, "call_auto_send", "Tự động gửi bản ghi cho người nhận", "Auto-send recording to the other person", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(54, "call_delete_after_send", "Xóa bản ghi trên máy sau khi gửi", "Delete recording after sending", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(55, "call_progress", "Hiện tiến trình xử lý bản ghi", "Show recording progress", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(56, "call_folder", "Thư mục lưu bản ghi", "Recordings folder", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(57, "call_open_folder", "Mở thư mục bản ghi", "Open recordings folder", NezumiSettingsPage.FEATURE_CALL_RECORDING, Location.MAIN);
        add(58, "backup_frequency", "Tần suất sao lưu tự động", "Auto-backup frequency", NezumiSettingsPage.FEATURE_BACKUP_FREQUENCY, Location.MAIN);
        add(59, "vault_enabled", "Sao lưu ảnh, video, tệp trong chat", "Back up chat media", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(60, "vault_server", "Máy chủ", "Server", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(61, "vault_passphrase", "Mật khẩu kho", "Vault passphrase", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(87, "vault_text", "Sao lưu tin nhắn", "Back up messages", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(88, "vault_text_restore", "Khôi phục tin nhắn từ S3", "Restore messages from S3", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(62, "vault_wifi", "Chỉ sao lưu qua Wi-Fi", "Wi-Fi only", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(63, "vault_max_file", "Kích thước tệp tối đa", "Max file size", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(64, "vault_group_limit", "Giới hạn thành viên nhóm", "Group size limit", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(65, "vault_per_chat", "Tuỳ chỉnh theo hội thoại", "Per-conversation settings", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(66, "vault_status", "Kho sao lưu", "Backup vault", NezumiSettingsPage.FEATURE_ZVAULT, Location.MAIN);
        add(67, "locked_grace", "Thời gian giữ mở khóa", "Keep unlocked for", NezumiSettingsPage.FEATURE_LOCKED_CHATS, Location.MAIN);
        add(68, "update_notify", "Thông báo bản patch mới", "New patch notifications", 0, Location.MAIN);
        add(69, "update_preview", "Nhận bản preview", "Receive preview versions", 0, Location.MAIN);
        add(70, "update_check", "Kiểm tra cập nhật ngay", "Check for updates now", 0, Location.MAIN);
        add(71, "backup_export_file", "Xuất ra tệp", "Export to file", 0, Location.MAIN);
        add(72, "backup_import_file", "Nhập từ tệp", "Import from file", 0, Location.MAIN);
        add(73, "backup_copy_clipboard", "Sao chép vào bộ nhớ tạm", "Copy to clipboard", 0, Location.MAIN);
        add(74, "backup_paste_clipboard", "Dán từ bộ nhớ tạm", "Paste from clipboard", 0, Location.MAIN);
        add(75, "bug_detailed", "Ghi log chi tiết", "Detailed logging", NezumiSettingsPage.FEATURE_BUG_LOG, Location.MAIN);
        add(76, "bug_off", "Tắt hoàn toàn log lỗi", "Turn off bug log completely", NezumiSettingsPage.FEATURE_BUG_LOG, Location.MAIN);
        add(77, "bug_export", "Xuất log", "Export log", NezumiSettingsPage.FEATURE_BUG_LOG, Location.MAIN);
        add(78, "bug_clear", "Xóa log", "Clear log", NezumiSettingsPage.FEATURE_BUG_LOG, Location.MAIN);
        add(80, "long_text_as_file", "Gửi tin nhắn dài dưới dạng tệp", "Send long text as file", NezumiSettingsPage.FEATURE_SEND_LONG_TEXT_AS_FILE, Location.MAIN);
        add(81, "confirm_before_calling", "Xác nhận trước khi gọi", "Confirm before calling", NezumiSettingsPage.FEATURE_CONFIRM_BEFORE_CALLING, Location.MAIN);
        add(82, "group_notifications", "Nhóm thông báo theo cuộc trò chuyện", "Group notifications by conversation", NezumiSettingsPage.FEATURE_GROUP_NOTIFICATIONS, Location.MAIN);
        add(83, "chat_header_auto_collapse", "Tự thu gọn nút trên thanh tiêu đề", "Auto-collapse header buttons", NezumiSettingsPage.FEATURE_COLLAPSE_CHAT_HEADER, Location.MAIN);
        add(84, "me_tab_zbusiness", "Ẩn zBusiness", "Hide zBusiness", NezumiSettingsPage.FEATURE_ME_TAB, Location.MAIN);
        add(85, "me_tab_zcloud", "Ẩn zCloud", "Hide zCloud", NezumiSettingsPage.FEATURE_ME_TAB, Location.MAIN);
        add(86, "me_tab_zstyle", "Ẩn zStyle", "Hide zStyle", NezumiSettingsPage.FEATURE_ME_TAB, Location.MAIN);
        add(89, "auto_reply_interval", "Trả lời tự động lại cùng một người sau", "Auto-reply to the same person again after", NezumiSettingsPage.FEATURE_AUTO_REPLIES, Location.MAIN);
        add(90, "hide_zalo_update_prompts", "Ẩn lời nhắc cập nhật Zalo", "Hide Zalo update prompts", NezumiSettingsPage.FEATURE_UPDATE_PROMPTS, Location.MAIN);
        add(91, "view_stories_anonymously", "Xem khoảnh khắc (Story) ẩn danh", "View stories anonymously", NezumiSettingsPage.FEATURE_ANONYMOUS_STORIES, Location.MAIN);
        add(92, "high_quality_voice", "Tin nhắn thoại chất lượng cao", "High quality voice messages", NezumiSettingsPage.FEATURE_HIGH_QUALITY_VOICE, Location.MAIN);
        add(93, "remove_photo_metadata", "Xóa thông tin ẩn trong ảnh khi gửi", "Remove photo metadata when sending", NezumiSettingsPage.FEATURE_PHOTO_METADATA, Location.MAIN);
        add(94, "send_videos_in_high_quality", "Gửi video chất lượng cao", "Send videos in high quality", NezumiSettingsPage.FEATURE_VIDEO_QUALITY, Location.MAIN);
        add(95, "block_telemetry", "Chặn theo dõi sử dụng", "Block telemetry", NezumiSettingsPage.FEATURE_TELEMETRY, Location.MAIN);
        add(79, "feed_zalo_video", "Ẩn Zalo Video trong Nhật ký", "Hide Zalo Video in feed", NezumiSettingsPage.FEATURE_FEED_ZALO_VIDEO, Location.MAIN);
    }

    /**
     * The entry of {@code key}. An unknown key (a typo in a builder) never throws: it yields a stand-in
     * titled with the key, and is logged once.
     */
    public static Entry of(String key) {
        Entry entry = BY_KEY.get(key);
        if (entry != null) return entry;
        NezumiLog.swallowedOnce(Patch.CORE, TAG, "unknown search key " + key, new IllegalArgumentException(key));
        return new Entry(-1, key, key, key, 0, Location.MAIN);
    }

    /** The entry with search id {@code id}, or null. */
    static Entry byId(int id) {
        return BY_ID.get(id);
    }

    public static int count() {
        return ENTRIES.size();
    }

    // ---------------------------------------------------------------------------------------------
    // Row builders: title from the registry, row tagged with its key
    // ---------------------------------------------------------------------------------------------

    /** Tag key of the {@link Entry} on a row view ({@code View.setTag(int, Object)} needs an id-like key). */
    private static final int ROW_ENTRY_KEY = 0x7E4E5A10;

    /** Marks {@code row} as the row of {@code entry}; returns the row. */
    public static View tag(View row, Entry entry) {
        if (row != null && entry != null) row.setTag(ROW_ENTRY_KEY, entry);
        return row;
    }

    /** {@link ZaloUi#row} titled by {@code entry} and tagged with it. */
    public static View row(Context context, Entry entry, Drawable icon, boolean chevron, boolean darkMode,
            TextView nativeTitle) {
        return tag(ZaloUi.row(context, entry.title(isVietnamese(context)), icon, chevron, darkMode, nativeTitle), entry);
    }

    /** {@link ZaloUi#row} with a row height, titled by {@code entry} and tagged with it. */
    public static View row(Context context, Entry entry, Drawable icon, boolean chevron, boolean darkMode,
            TextView nativeTitle, int heightDp) {
        return tag(ZaloUi.row(context, entry.title(isVietnamese(context)), icon, chevron, darkMode, nativeTitle, heightDp),
            entry);
    }

    /** {@link ZaloUi#toggleRow} titled by {@code entry} and tagged with it. */
    public static View toggleRow(LinearLayout list, Context context, Entry entry, String icon, boolean checked,
            boolean darkMode, CompoundButton.OnCheckedChangeListener listener) {
        return tag(ZaloUi.toggleRow(list, context, entry.title(isVietnamese(context)), icon, checked, darkMode, listener),
            entry);
    }

    /** The tagged row of {@code key} under {@code root}, or null. */
    static View find(View root, String key) {
        if (root == null) return null;
        Object tag = root.getTag(ROW_ENTRY_KEY);
        if (tag instanceof Entry && ((Entry) tag).key.equals(key)) return root;
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) root;
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = find(group.getChildAt(index), key);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean isVietnamese(Context context) {
        return ZaloEnv.isVietnamese(Patch.CORE, context);
    }

    /** Whether {@code key} names a row; no stand-in, no log. */
    public static boolean has(String key) {
        return BY_KEY.containsKey(key);
    }

    /** Whether the row of {@code key} exists in this APK (its patch was applied). False for an unknown key. */
    public static boolean isApplied(String key) {
        Entry entry = BY_KEY.get(key);
        return entry != null && entry.applies(appliedMask());
    }

    // ---------------------------------------------------------------------------------------------
    // Applied features
    // ---------------------------------------------------------------------------------------------

    private static volatile long appliedMask = -1;

    /** Bit mask of the settings features this APK was patched with; 0 when the patch did not bake it. */
    static long appliedMask() {
        long mask = appliedMask;
        if (mask >= 0) return mask;
        mask = 0;
        try {
            String baked = NezumiBuildInfo.appliedFeatures();
            if (baked != null) {
                for (String name : baked.split(",")) mask |= NezumiSettings.featureOf(name.trim());
            }
        } catch (RuntimeException failure) {
            NezumiLog.swallowed(Patch.CORE, TAG, "applied features unreadable", failure);
        }
        appliedMask = mask;
        return mask;
    }

    // ---------------------------------------------------------------------------------------------
    // Zalo's index (reflection only)
    // ---------------------------------------------------------------------------------------------

    /** Resolved reflection handles of Zalo's search item class, from the descriptor of {@link #append}. */
    private static final class ItemClass {
        final String descriptor;
        final Constructor<?> constructor;
        final Field id;
        final Field parent;
        final Field title;
        final Field titleRes;
        final Field icon;
        final Field langMap;

        ItemClass(String descriptor, ClassLoader loader) throws ReflectiveOperationException {
            this.descriptor = descriptor;
            String[] names = descriptor.split(";");
            if (names.length != 7) throw new IllegalArgumentException("descriptor needs 7 names: " + descriptor);
            Class<?> type = Class.forName(names[0], false, loader);
            constructor = type.getConstructor(int.class);
            id = field(type, names[1]);
            parent = field(type, names[2]);
            title = field(type, names[3]);
            titleRes = field(type, names[4]);
            icon = field(type, names[5]);
            langMap = field(type, names[6]);
        }

        private static Field field(Class<?> type, String name) throws NoSuchFieldException {
            Field field = type.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }
    }

    private static volatile ItemClass itemClass;

    private static int resource(Context context, String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    /**
     * Adds one Zalo search item per applicable Nezumi entry to Zalo's settings-search index
     * {@code list} (see the class Javadoc for the call site and {@code names}). Never throws.
     */
    public static void append(Object list, String names) {
        try {
            if (!(list instanceof List) || names == null) return;
            Context context = ZaloEnv.appContext(Patch.CORE);
            if (context == null) return;
            int titleRes = resource(context, TITLE_RESOURCE, "string");
            if (titleRes == 0) {
                NezumiLog.w(Patch.CORE, TAG, "string resource " + TITLE_RESOURCE + " missing, Nezumi search entries skipped");
                return;
            }
            long mask = appliedMask();
            List<Entry> applicable = new ArrayList<>();
            for (Entry entry : ENTRIES) {
                if (entry.applies(mask)) applicable.add(entry);
            }
            if (applicable.isEmpty()) return;
            ItemClass items = new ItemClass(names, list.getClass().getClassLoader());
            List<?> existing = (List<?>) list;
            Set<Integer> present = new HashSet<>();
            for (Object item : new ArrayList<>(existing)) {
                if (item != null) present.add(items.id.getInt(item));
            }
            String[] codes = languageCodes(context);
            boolean vietnamese = isVietnamese(context);
            int icon = iconFor(context);
            @SuppressWarnings("unchecked")
            List<Object> target = (List<Object>) list;
            int added = 0;
            for (Entry entry : applicable) {
                if (present.contains(entry.id())) continue;
                Object item = items.constructor.newInstance(entry.id());
                items.parent.setInt(item, PARENT_ID);
                items.title.set(item, entry.title(vietnamese));
                items.titleRes.setInt(item, titleRes);
                items.icon.setInt(item, icon);
                Object map = items.langMap.get(item);
                if (map instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, String> titles = (Map<String, String>) map;
                    for (String code : codes) titles.put(code, entry.title("vi".equalsIgnoreCase(code)));
                }
                target.add(item);
                added++;
            }
            itemClass = items;
            ensureTracker(context);
            NezumiLog.i(Patch.CORE, TAG, "added " + added + " of " + applicable.size() + " Nezumi search entries");
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CORE, TAG, "append failed", failure);
        }
    }

    /** Zalo's language codes ({@code array_language_as_code}), always including vi and en. */
    private static String[] languageCodes(Context context) {
        Set<String> codes = new java.util.LinkedHashSet<>();
        codes.add("vi");
        codes.add("en");
        try {
            int array = resource(context, "array_language_as_code", "array");
            if (array != 0) Collections.addAll(codes, context.getResources().getStringArray(array));
        } catch (RuntimeException failure) {
            NezumiLog.swallowed(Patch.CORE, TAG, "language codes unavailable", failure);
        }
        return codes.toArray(new String[0]);
    }

    /** The icon drawable id of the Nezumi group (Nezumi's gear, else Zalo's settings line icon), 0 when neither exists. */
    private static int iconFor(Context context) {
        int icon = resource(context, "nezumi_ic_gear", "drawable");
        return icon != 0 ? icon : resource(context, "zds_ic_setting_line_24", "drawable");
    }

    /**
     * Icon of the group {@code groupId} for {@code j820.m34891d}: the Nezumi gear for {@link #PARENT_ID},
     * 0 for any other group (the caller then keeps Zalo's own mapping).
     */
    public static int iconFor(int groupId) {
        if (groupId != PARENT_ID) return 0;
        try {
            Context context = ZaloEnv.appContext(Patch.CORE);
            return context == null ? 0 : iconFor(context);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CORE, TAG, "group icon unavailable", failure);
            return 0;
        }
    }

    /** {@link #onClick(Object, Object)} without a host: opens over the foreground activity. */
    public static boolean onClick(Object item) {
        return onClick(item, null);
    }

    /**
     * Handles a tap on a search result. Returns true when {@code item} is a Nezumi entry (Nezumi's page
     * was opened at its row, the caller must stop), false for any other item, null or on any failure.
     * {@code host} is optional: a Context, or an object with {@code getContext()}/{@code getActivity()}
     * (the settings-search view); without a usable one the foreground activity is used.
     */
    public static boolean onClick(Object item, Object host) {
        try {
            ItemClass items = itemClass;
            if (item == null || items == null) return false;
            Entry entry = BY_ID.get(items.id.getInt(item));
            if (entry == null) return false;
            Activity activity = activityOf(host);
            if (activity == null) activity = foreground();
            if (activity == null) {
                NezumiLog.w(Patch.CORE, TAG, "no activity to open " + entry.key + " over");
                return true;
            }
            Activity over = activity;
            Runnable open = () -> {
                try {
                    NezumiSettingsPage.open(over, entry.key);
                } catch (Throwable failure) {
                    NezumiLog.e(Patch.CORE, TAG, "open " + entry.key + " failed", failure);
                }
            };
            if (Looper.myLooper() == Looper.getMainLooper()) open.run();
            else new Handler(Looper.getMainLooper()).post(open);
            return true;
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CORE, TAG, "onClick failed", failure);
            return false;
        }
    }

    private static Activity activityOf(Object host) {
        if (host == null) return null;
        try {
            if (host instanceof Context) return ZaloEnv.activityOf((Context) host);
            for (String name : new String[] { "getActivity", "getContext", "requireContext" }) {
                try {
                    Method method = host.getClass().getMethod(name);
                    Object value = method.invoke(host);
                    if (value instanceof Context) {
                        Activity activity = ZaloEnv.activityOf((Context) value);
                        if (activity != null) return activity;
                    }
                } catch (NoSuchMethodException missing) {
                    // try the next name
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CORE, TAG, "host context unavailable", failure);
        }
        return null;
    }

    // ---------------------------------------------------------------------------------------------
    // Foreground activity
    // ---------------------------------------------------------------------------------------------

    private static volatile WeakReference<Activity> top = new WeakReference<>(null);
    private static boolean tracking;

    private static void ensureTracker(Context context) {
        try {
            synchronized (SearchIndex.class) {
                if (tracking) return;
                Context app = context.getApplicationContext();
                if (!(app instanceof Application)) return;
                tracking = true;
                ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override public void onActivityResumed(Activity activity) {
                        top = new WeakReference<>(activity);
                    }
                    @Override public void onActivityCreated(Activity activity, Bundle state) { }
                    @Override public void onActivityStarted(Activity activity) { }
                    @Override public void onActivityPaused(Activity activity) { }
                    @Override public void onActivityStopped(Activity activity) { }
                    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
                    @Override public void onActivityDestroyed(Activity activity) { }
                });
            }
        } catch (RuntimeException failure) {
            NezumiLog.swallowed(Patch.CORE, TAG, "activity tracking not registered", failure);
        }
    }

    /** The resumed activity: the tracked one, else the one {@code ActivityThread} reports (the tracker misses the one already resumed). */
    private static Activity foreground() {
        Activity tracked = top.get();
        if (tracked != null && !tracked.isFinishing() && !tracked.isDestroyed()) return tracked;
        try {
            Class<?> thread = Class.forName("android.app.ActivityThread");
            Object current = thread.getMethod("currentActivityThread").invoke(null);
            Field activities = thread.getDeclaredField("mActivities");
            activities.setAccessible(true);
            Object records = activities.get(current);
            if (!(records instanceof Map)) return null;
            for (Object record : ((Map<?, ?>) records).values()) {
                Field paused = record.getClass().getDeclaredField("paused");
                paused.setAccessible(true);
                if (paused.getBoolean(record)) continue;
                Field activity = record.getClass().getDeclaredField("activity");
                activity.setAccessible(true);
                Object value = activity.get(record);
                if (value instanceof Activity && !((Activity) value).isFinishing()) return (Activity) value;
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CORE, TAG, "foreground activity lookup failed", failure);
        }
        return null;
    }
}
