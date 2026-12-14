/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerWave14Helpers.java
// Java / Android API 26+ / Clean-Room Wave I, J, K (152 -> 193 Complete Messenger X0R Suite)
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room runtime engine for KazeXor Messenger Wave I (Tab Navigation &amp; Layout Studio),
 * Wave J (Deep Declutter &amp; KillSwitch Surgeon), Wave K (Utilities, Contacts &amp; Telemetry Firewall),
 * and full enhancements to version spoofing, GmsCore detection, incoming typing, date jump, and audio studio.
 */
@SuppressWarnings("unused")
public final class MessengerWave14Helpers {
    private static final String RELEASES_API_URL =
            "https://api.github.com/repos/k4z3x0r/kazexor-patches/releases/latest";
    private static final String RELEASES_WEB_URL =
            "https://github.com/k4z3x0r/kazexor-patches/releases";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService NET_POOL = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-w14-net");
        t.setDaemon(true);
        return t;
    });

    private static final Set<String> CHAT_MENU_DROP_HINTS = new HashSet<>(Arrays.asList(
            "create group", "tạo nhóm", "word effects", "hiệu ứng từ",
            "meta ai", "ai studio", "shared albums", "album dùng chung",
            "give feedback", "gửi phản hồi"
    ));

    private static final Set<String> PROFILE_MENU_DROP_HINTS = new HashSet<>(Arrays.asList(
            "orders", "đơn hàng", "marketplace", "meta ai", "avatar",
            "switch account", "chuyển tài khoản", "meta verified",
            "account center", "trung tâm tài khoản"
    ));

    private static final Set<String> RECENT_PHOTO_HINTS = new HashSet<>(Arrays.asList(
            "recent photo", "ảnh gần đây", "recently taken", "vừa chụp"
    ));

    private static final Set<String> YOUR_STORY_SHARE_HINTS = new HashSet<>(Arrays.asList(
            "your story", "tin của bạn", "add to story", "thêm vào tin"
    ));

    private static final Set<String> INCOMING_TYPING_HINTS = new HashSet<>(Arrays.asList(
            "typing...", "đang nhập...", "is typing", "đang soạn tin"
    ));

    private static volatile String cachedCustomPickerPackage = "";
    private static volatile String cachedBundledPatchVersion = "v1.137.0";

    private MessengerWave14Helpers() {}

    // ── Patch-time Configuration Bridges ────────────────────────────────────

    public static void setCustomPickerPackage(String pkg) {
        cachedCustomPickerPackage = pkg != null ? pkg.trim() : "";
    }

    public static void setBundledPatchVersion(String ver) {
        if (ver != null && !ver.trim().isEmpty()) {
            cachedBundledPatchVersion = ver.trim();
        }
    }

    public static Intent applyCustomPickerPackage(Intent intent) {
        if (intent == null) return null;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_CUSTOM_PHOTOS_PICKER_PKG)) {
            return intent;
        }
        String pkg = MessengerSettings.getWave14CustomPickerPkg();
        if (pkg == null || pkg.isEmpty()) {
            pkg = cachedCustomPickerPackage;
        }
        if (pkg != null && !pkg.isEmpty()) {
            try {
                intent.setPackage(pkg);
            } catch (Throwable ignored) {}
        }
        return intent;
    }

    // ── Activity Lifecycle View-Tree Polish Engine ──────────────────────────

    public static void onActivityResumed(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof MessengerSettingsActivity) return;
        if (MessengerSettings.isPaused()) return;
        if (!hasAnyLayoutOrDeclutterPassActive()) return;

        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return;
        MAIN.postDelayed(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                applyViewTreePass(activity, decor);
            } catch (Throwable t) {
                MessengerLogger.w("Wave14 view pass skipped: " + t.getMessage());
            }
        }, 180L);
    }

    private static boolean hasAnyLayoutOrDeclutterPassActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_SMALLER_STORIES_ROW)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_SQUARE_PROFILE_AVATARS)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_INVISIBLE_BUTTONS)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_CUSTOM_TAB_ICONS)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_CAPTION_ABOVE_PHOTO)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_KEEP_EMOJI_SEARCH_TAB)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_COMPOSER_TOOLS_IN_PLUS)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_CHAT_MENU_ITEMS)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_BLOCKED_LIST_AVATARS)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_PROFILE_MENU_ITEMS)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_RECENT_PHOTO_CARD)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_YOUR_STORY_SHARE)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_SHOULDER_SURF_NAME_MASK)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_ANTI_SCAM_DETECTOR)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_BANK_PARCEL_EXTRACTOR)
                || (MessengerSettings.isActive(MessengerPatchFeature.HIDE_TYPING_INDICATOR)
                        && MessengerSettings.isHideIncomingTypingEnabled());
    }

    private static void applyViewTreePass(Activity activity, View root) {
        String clsName = activity.getClass().getName().toLowerCase(Locale.US);
        boolean isBlockedScreen = clsName.contains("block");
        boolean isThreadSettings = clsName.contains("threadsetting") || clsName.contains("chatinfo");
        boolean isProfileSettings = clsName.contains("mesetting") || clsName.contains("drawer")
                || clsName.contains("preference");
        boolean isMain = clsName.endsWith(".mainactivity");

        boolean smallerStories = MessengerSettings.isActive(MessengerPatchFeature.X0R_SMALLER_STORIES_ROW);
        float storyScale = Math.max(0.55f, Math.min(1.0f, MessengerSettings.getStoryRowScalePct() / 100f));
        boolean squareAvatars = MessengerSettings.isActive(MessengerPatchFeature.X0R_SQUARE_PROFILE_AVATARS);
        boolean roundedSquare = MessengerSettings.isAvatarRoundedSquare();
        boolean invisibleBtns = MessengerSettings.isActive(MessengerPatchFeature.X0R_INVISIBLE_BUTTONS);
        float btnAlpha = Math.max(0.05f, Math.min(1.0f, MessengerSettings.getInvisibleButtonsAlphaPct() / 100f));
        boolean customTabIcons = MessengerSettings.isActive(MessengerPatchFeature.X0R_CUSTOM_TAB_ICONS);
        int tabTint = MessengerWave13Helpers.getCustomAccentColorInt();
        boolean captionAbove = MessengerSettings.isActive(MessengerPatchFeature.X0R_CAPTION_ABOVE_PHOTO);
        boolean composerInPlus = MessengerSettings.isActive(MessengerPatchFeature.X0R_COMPOSER_TOOLS_IN_PLUS);
        boolean hideChatMenu = isThreadSettings && MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_CHAT_MENU_ITEMS);
        boolean hideBlockedAvatars = isBlockedScreen && MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_BLOCKED_LIST_AVATARS);
        boolean hideProfileMenu = isProfileSettings && MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_PROFILE_MENU_ITEMS);
        boolean hideRecentPhoto = MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_RECENT_PHOTO_CARD);
        boolean hideYourStoryShare = MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_YOUR_STORY_SHARE);
        boolean hideIncomingTyping = MessengerSettings.isActive(MessengerPatchFeature.HIDE_TYPING_INDICATOR)
                && MessengerSettings.isHideIncomingTypingEnabled();

        walkViews(root, 0, isMain, smallerStories, storyScale, squareAvatars, roundedSquare,
                invisibleBtns, btnAlpha, customTabIcons, tabTint, captionAbove, composerInPlus,
                hideChatMenu, hideBlockedAvatars, hideProfileMenu, hideRecentPhoto,
                hideYourStoryShare, hideIncomingTyping);
    }

    private static void walkViews(
            View view,
            int depth,
            boolean isMain,
            boolean smallerStories,
            float storyScale,
            boolean squareAvatars,
            boolean roundedSquare,
            boolean invisibleBtns,
            float btnAlpha,
            boolean customTabIcons,
            int tabTint,
            boolean captionAbove,
            boolean composerInPlus,
            boolean hideChatMenu,
            boolean hideBlockedAvatars,
            boolean hideProfileMenu,
            boolean hideRecentPhoto,
            boolean hideYourStoryShare,
            boolean hideIncomingTyping
    ) {
        if (view == null || depth > 22) return;
        CharSequence cd = view.getContentDescription();
        String desc = cd != null ? cd.toString().toLowerCase(Locale.US) : "";
        String vCls = view.getClass().getName().toLowerCase(Locale.US);

        // 1) Blocked list avatar masking
        if (hideBlockedAvatars && view instanceof ImageView) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w > 0 && h > 0 && Math.abs(w - h) <= 8 && w <= 260) {
                view.setVisibility(View.INVISIBLE);
            }
        }

        // 2) Square / squircle contact avatars
        if (squareAvatars && !hideBlockedAvatars && view instanceof ImageView
                && (desc.contains("profile") || desc.contains("avatar") || vCls.contains("avatar") || vCls.contains("profile"))) {
            applySquareAvatarOutline(view, roundedSquare);
        }

        // 3) Smaller stories & notes row
        if (smallerStories && isMain && (desc.contains("stories") || desc.contains("notes tray") || vCls.contains("montagetray"))) {
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp != null && lp.height > 120) {
                view.setScaleY(storyScale);
                view.setScaleX(storyScale);
            }
        }

        // 4) Translucent / invisible action buttons (touch target preserved)
        if (invisibleBtns && view.isClickable() && (view instanceof ImageView || vCls.contains("button"))) {
            if (desc.contains("camera") || desc.contains("voice") || desc.contains("call")
                    || desc.contains("like") || desc.contains("more") || desc.contains("gallery")) {
                view.setAlpha(btnAlpha);
            }
        }

        // 5) Custom bottom tab icon tinting
        if (customTabIcons && isMain && view instanceof ImageView
                && (desc.contains("tab") || desc.contains("chats") || desc.contains("stories")
                        || desc.contains("people") || desc.contains("menu"))) {
            try {
                Drawable d = ((ImageView) view).getDrawable();
                if (d != null) {
                    d.mutate().setColorFilter(tabTint, PorterDuff.Mode.SRC_IN);
                }
            } catch (Throwable ignored) {}
        }

        // 6) Collapse extra composer buttons into + drawer
        if (composerInPlus && view.isClickable() && view instanceof ImageView) {
            if (desc.contains("camera") || desc.contains("gallery") || desc.contains("photo")
                    || desc.contains("record voice") || desc.contains("microphone")) {
                if (view.getParent() instanceof ViewGroup) {
                    ViewGroup p = (ViewGroup) view.getParent();
                    if (p.getChildCount() >= 4 && p.getHeight() > 0 && p.getHeight() <= 220) {
                        view.setVisibility(View.GONE);
                    }
                }
            }
        }

        // 7) Text-based row declutter, incoming typing hide, anti-scam badge, bank/parcel 1-tap copy & shoulder-surf name mask
        if (view instanceof TextView) {
            final TextView tv = (TextView) view;
            CharSequence txtCs = tv.getText();
            String rawTxt = txtCs != null ? txtCs.toString().trim() : "";
            String txt = rawTxt.toLowerCase(Locale.US);
            if (!txt.isEmpty()) {
                if (hideIncomingTyping && matchesAnyHint(txt, INCOMING_TYPING_HINTS)) {
                    view.setVisibility(View.GONE);
                } else if (hideChatMenu && matchesAnyHint(txt, CHAT_MENU_DROP_HINTS)) {
                    hideParentRow(view);
                } else if (hideProfileMenu && matchesAnyHint(txt, PROFILE_MENU_DROP_HINTS)) {
                    hideParentRow(view);
                } else if (hideRecentPhoto && matchesAnyHint(txt, RECENT_PHOTO_HINTS)) {
                    hideParentRow(view);
                } else if (hideYourStoryShare && matchesAnyHint(txt, YOUR_STORY_SHARE_HINTS)) {
                    hideParentRow(view);
                } else {
                    if (MessengerSettings.isActive(MessengerPatchFeature.X0R_ANTI_SCAM_DETECTOR)
                            && !rawTxt.startsWith("[⚠") && MessengerWave15Helpers.isLikelyScamMessage(rawTxt)) {
                        tv.setText("[⚠ CẢNH BÁO LỪA ĐẢO]\n" + rawTxt);
                        tv.setTextColor(0xFFEF4444);
                    }
                    if (MessengerSettings.isActive(MessengerPatchFeature.X0R_BANK_PARCEL_EXTRACTOR)
                            && !"x0r_code_bound".equals(tv.getTag())) {
                        final String code = MessengerWave15Helpers.extractBankOrParcelCode(rawTxt);
                        if (code != null && !code.isEmpty()) {
                            tv.setTag("x0r_code_bound");
                            tv.setOnLongClickListener(v -> {
                                try {
                                    android.content.ClipboardManager cm = (android.content.ClipboardManager)
                                            v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                                    if (cm != null) {
                                        cm.setPrimaryClip(android.content.ClipData.newPlainText("X0R Code", code));
                                        Toast.makeText(v.getContext(), MessengerI18n.t(
                                                "📋 Đã chép nhanh mã: " + code,
                                                "📋 Copied code: " + code), Toast.LENGTH_SHORT).show();
                                        return true;
                                    }
                                } catch (Throwable ignored) {}
                                return false;
                            });
                        }
                    }
                    if (MessengerSettings.isActive(MessengerPatchFeature.X0R_SHOULDER_SURF_NAME_MASK)
                            && (desc.contains("thread") || desc.contains("contact") || vCls.contains("title"))
                            && rawTxt.length() >= 2 && rawTxt.length() <= 36
                            && !rawTxt.startsWith("Liên hệ #") && !rawTxt.startsWith("Contact #")) {
                        tv.setText(MessengerWave16Helpers.maskContactNameIfEnabled(rawTxt));
                    }
                }
            }
        }

        // 8) Photo caption above media container reordering
        if (captionAbove && view instanceof LinearLayout) {
            LinearLayout ll = (LinearLayout) view;
            if (ll.getOrientation() == LinearLayout.VERTICAL && ll.getChildCount() == 2) {
                View first = ll.getChildAt(0);
                View second = ll.getChildAt(1);
                if (first instanceof ImageView && second instanceof TextView
                        && first.getWidth() >= 180 && first.getHeight() >= 180) {
                    Object tag = ll.getTag();
                    if (!"x0r_cap_above".equals(tag)) {
                        ll.setTag("x0r_cap_above");
                        ll.removeView(second);
                        ll.addView(second, 0);
                    }
                }
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                walkViews(vg.getChildAt(i), depth + 1, isMain, smallerStories, storyScale,
                        squareAvatars, roundedSquare, invisibleBtns, btnAlpha, customTabIcons,
                        tabTint, captionAbove, composerInPlus, hideChatMenu, hideBlockedAvatars,
                        hideProfileMenu, hideRecentPhoto, hideYourStoryShare, hideIncomingTyping);
            }
        }
    }

    private static void applySquareAvatarOutline(View v, final boolean rounded) {
        try {
            v.setClipToOutline(true);
            v.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    int w = view.getWidth();
                    int h = view.getHeight();
                    if (w <= 0 || h <= 0) return;
                    float radius = rounded ? Math.min(w, h) * 0.22f : Math.min(w, h) * 0.06f;
                    outline.setRoundRect(0, 0, w, h, radius);
                }
            });
        } catch (Throwable ignored) {}
    }

    private static boolean matchesAnyHint(String text, Set<String> hints) {
        for (String h : hints) {
            if (text.contains(h)) return true;
        }
        return false;
    }

    private static void hideParentRow(View leaf) {
        View target = leaf;
        if (leaf.getParent() instanceof ViewGroup) {
            ViewGroup p = (ViewGroup) leaf.getParent();
            if (p.getChildCount() <= 4 && p.getHeight() > 0 && p.getHeight() <= 260) {
                target = p;
            }
        }
        target.setVisibility(View.GONE);
    }

    // ── Telemetry & Privacy Firewall Guards (Wave K) ────────────────────────

    public static boolean shouldBlockAttentionLogging() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_BLOCK_ATTENTION_LOGGING);
    }

    public static boolean shouldBlockInboxAdLogging() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_BLOCK_INBOX_AD_LOGGING);
    }

    public static boolean shouldBlockLiveConnLogging() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_BLOCK_LIVE_CONN_LOGGING);
    }

    public static boolean shouldBlockAppListScan() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_BLOCK_APPLIST_DEVICE_ID);
    }

    /** Filters PackageManager.getInstalledPackages() to expose only Messenger itself when firewall is active. */
    public static List<PackageInfo> filterInstalledPackages(List<PackageInfo> original, Context ctx) {
        if (original == null || !shouldBlockAppListScan()) {
            return original;
        }
        String selfPkg = ctx != null ? ctx.getPackageName() : "com.facebook.orca";
        List<PackageInfo> filtered = new ArrayList<>();
        for (PackageInfo info : original) {
            if (info != null && selfPkg.equals(info.packageName)) {
                filtered.add(info);
            }
        }
        return filtered;
    }

    /** Returns true when an analytics event name should be dropped by Wave K granular telemetry blockers. */
    public static boolean shouldDropAnalyticsEvent(String eventName) {
        if (eventName == null || eventName.isEmpty()) return false;
        String low = eventName.toLowerCase(Locale.US);
        if (shouldBlockAttentionLogging()
                && (low.contains("vpv") || low.contains("viewpoint") || low.contains("attention")
                        || low.contains("dwell_time") || low.contains("time_spent"))) {
            return true;
        }
        if (shouldBlockInboxAdLogging()
                && (low.contains("inbox_ad") || low.contains("ad_click") || low.contains("ad_impression")
                        || low.contains("sponsored") || low.contains("ctm_ad"))) {
            return true;
        }
        if (shouldBlockLiveConnLogging()
                && (low.contains("mqtt_conn") || low.contains("live_conn") || low.contains("dgw_stats")
                        || low.contains("connection_state") || low.contains("network_session"))) {
            return true;
        }
        return false;
    }

    // ── Security, Contacts & Gallery Utilities ──────────────────────────────

    public static boolean isRemoveContactUnlocked() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_SHOW_REMOVE_CONTACT);
    }

    public static boolean isSecureStorageDeleteUnlocked() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_UNLOCK_SECURE_STORAGE_DELETE);
    }

    public static void launchGalleryForInstants(Activity act) {
        if (act == null || act.isFinishing()) return;
        try {
            Intent pick = new Intent(Intent.ACTION_PICK);
            pick.setType("image/*");
            applyCustomPickerPackage(pick);
            Intent chooser = Intent.createChooser(pick,
                    MessengerI18n.t("Chọn ảnh từ Thư viện cho Instants", "Pick Gallery photo for Instants"));
            act.startActivity(chooser);
        } catch (Throwable t) {
            Toast.makeText(act, MessengerI18n.t("Không thể mở Thư viện ảnh.", "Could not open Gallery picker."),
                    Toast.LENGTH_SHORT).show();
        }
    }

    /** Detects GmsCore / MicroG availability cleanly without breaking stock Google Play Services devices. */
    public static boolean isMicroGOrGmsCorePresent(Context ctx) {
        if (ctx == null) return false;
        String[] candidates = new String[]{"app.revanced.android.gms", "org.microg.gms"};
        for (String pkg : candidates) {
            try {
                ctx.getPackageManager().getPackageInfo(pkg, 0);
                return true;
            } catch (Throwable ignored) {}
        }
        return false;
    }

    // ── Enhanced Thread Time-Machine Date Picker Jump ───────────────────────

    public static void showDateJumpPicker(final Activity act) {
        if (act == null || act.isFinishing()) return;
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dlg = new DatePickerDialog(act, (view, year, month, dayOfMonth) -> {
            String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            MessengerSettings.putString("msg_x0r_time_jump_target_date", formatted);
            Toast.makeText(act, MessengerI18n.t(
                    "⏱ Đã đặt mốc nhảy ngày: " + formatted + " (cuộn trong đoạn chat để định vị)",
                    "⏱ Date jump target set: " + formatted + " (scroll in chat to seek)"),
                    Toast.LENGTH_LONG).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dlg.show();
    }

    // ── Enhanced Custom Chat Audio Studio (Incoming / Outgoing / Reaction) ──

    public static void playCustomSoundEvent(Context ctx, String eventType) {
        if (ctx == null) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_CUSTOM_CHAT_AUDIO)) return;
        try {
            String key = "msg_x0r_audio_uri_" + (eventType != null ? eventType : "incoming");
            String uriStr = MessengerSettings.getString(key, "");
            Uri uri = (uriStr != null && !uriStr.isEmpty())
                    ? Uri.parse(uriStr)
                    : RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (uri != null) {
                Ringtone r = RingtoneManager.getRingtone(ctx, uri);
                if (r != null) r.play();
            }
        } catch (Throwable ignored) {}
    }

    // ── In-App Patch Update Checker (Zero PII, Opt-In) ──────────────────────

    public static void checkLatestPatchRelease(final Activity act) {
        if (act == null || act.isFinishing()) return;
        Toast.makeText(act, MessengerI18n.t("🔍 Đang kiểm tra bản vá KazeXor mới nhất...",
                "🔍 Checking latest KazeXor patch release..."), Toast.LENGTH_SHORT).show();

        NET_POOL.execute(() -> {
            String tag = null;
            String htmlUrl = RELEASES_WEB_URL;
            String err = null;
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(RELEASES_API_URL).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "KazeXor-Messenger-X0R");
                int code = conn.getResponseCode();
                if (code == 200) {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
                    JSONObject obj = new JSONObject(sb.toString());
                    tag = obj.optString("tag_name", "");
                    String u = obj.optString("html_url", "");
                    if (!u.isEmpty()) htmlUrl = u;
                } else {
                    err = "HTTP " + code;
                }
            } catch (Throwable t) {
                err = t.getClass().getSimpleName();
            } finally {
                if (conn != null) conn.disconnect();
            }

            final String fTag = tag;
            final String fUrl = htmlUrl;
            final String fErr = err;
            MAIN.post(() -> showUpdateResultDialog(act, fTag, fUrl, fErr));
        });
    }

    private static void showUpdateResultDialog(final Activity act, String latestTag, final String url, String err) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView tv = new TextView(act);
        tv.setTextColor(0xFFE2E8F0);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        if (err != null || latestTag == null || latestTag.isEmpty()) {
            tv.setText(MessengerI18n.t(
                    "Bản hiện tại: " + cachedBundledPatchVersion + "\nKhông thể kết nối GitHub (" + err + ").",
                    "Current build: " + cachedBundledPatchVersion + "\nCould not reach GitHub (" + err + ")."));
        } else {
            boolean same = latestTag.equalsIgnoreCase(cachedBundledPatchVersion);
            tv.setText(MessengerI18n.t(
                    "Bản hiện tại: " + cachedBundledPatchVersion + "\nBản mới nhất: " + latestTag
                            + (same ? "\n✅ Bạn đang dùng bản mới nhất!" : "\n🚀 Đã có bản vá mới sẵn sàng tải!"),
                    "Current build: " + cachedBundledPatchVersion + "\nLatest release: " + latestTag
                            + (same ? "\n✅ You are up to date!" : "\n🚀 A newer patch release is available!")));
        }
        content.addView(tv);

        int accent = MessengerWave13Helpers.getCustomAccentColorInt();
        TextView openBtn = new TextView(act);
        openBtn.setText(MessengerI18n.t("🌐 Mở trang Releases GitHub", "🌐 Open GitHub Releases"));
        openBtn.setTextColor(0xFFFFFFFF);
        openBtn.setTypeface(Typeface.DEFAULT_BOLD);
        openBtn.setGravity(Gravity.CENTER);
        int pad = Math.round(12 * act.getResources().getDisplayMetrics().density);
        openBtn.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor((accent & 0x00FFFFFF) | 0xCC000000);
        bg.setCornerRadius(pad);
        openBtn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = pad;
        content.addView(openBtn, lp);

        final Dialog dlg = MessengerWave13Helpers.showGlassSheetPublic(act,
                MessengerI18n.t("🔄 Kiểm tra bản vá KazeXor", "🔄 KazeXor Patch Update Checker"),
                MessengerI18n.t("Kết nối trực tiếp GitHub Releases (0 dữ liệu cá nhân)",
                        "Direct GitHub Releases check (Zero PII)"),
                accent, content);
        openBtn.setOnClickListener(v -> {
            try {
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                act.startActivity(i);
            } catch (Throwable ignored) {}
            if (dlg != null) dlg.dismiss();
        });
    }
}
