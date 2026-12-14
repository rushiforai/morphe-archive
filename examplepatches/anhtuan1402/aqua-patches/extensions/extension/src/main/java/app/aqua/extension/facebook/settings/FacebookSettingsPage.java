package app.aqua.extension.facebook.settings;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Field;

import app.aqua.extension.facebook.browser.FacebookExternalBrowser;
import app.aqua.extension.facebook.media.FacebookMediaDownloader;
import app.aqua.extension.facebook.privacy.FacebookPrivacy;
import app.aqua.extension.facebook.shared.FacebookEnv;
import app.aqua.extension.facebook.shared.FacebookUi;
import app.aqua.extension.facebook.ui.FacebookCleanUi;
import app.aqua.extension.facebook.ui.FacebookLiquidGlassNavBar;
import app.aqua.extension.facebook.update.FacebookPatchUpdateChecker;

/**
 * Exposes Aqua Settings natively inside Facebook's Menu ("Settings &amp; privacy" group, via
 * {@link FacebookMenuSettingsRow}) as well as legacy {@code SettingsActivity}, and renders the
 * Aqua Settings dialog.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class FacebookSettingsPage {
    private static final String TAG = "AquaFbSettings";
    private static final String PREF_KEY = "aqua_fb_settings_entry";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private FacebookSettingsPage() { }

    /** Called from FbFragmentActivity.onResume() to keep context, cleaners, and UI hooks active. */
    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        FacebookEnv.init(activity);
        FacebookExternalBrowser.installClipboardCleaner(activity);
        FacebookPrivacy.clearFlagSecure(activity);
        FacebookCleanUi.onActivityResume(activity);
        FacebookMediaDownloader.onActivityResume(activity);
        String clsName = activity.getClass().getName();
        if (clsName.endsWith("FbMainTabActivity")) {
            if (FacebookSettings.liquidGlassNavRegistered()) {
                FacebookLiquidGlassNavBar.onActivityResume(activity);
            }
            FacebookPatchUpdateChecker.checkOnActivityResume(activity);
        }
    }

    /** Called from SettingsActivity.onActivityCreate / onResume to inject the Aqua Settings row. */
    public static void attachToSettingsActivity(Activity activity) {
        if (activity == null) return;
        FacebookEnv.init(activity);
        MAIN.postDelayed(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                PreferenceScreen screen = findPreferenceScreen(activity);
                if (screen == null) return;
                if (screen.findPreference(PREF_KEY) != null) return;

                boolean vi = FacebookEnv.isVietnamese(activity);
                Preference entry = new Preference(activity);
                entry.setKey(PREF_KEY);
                entry.setOrder(-1000);
                entry.setTitle(vi ? "Cài đặt Aqua" : "Aqua Settings");
                entry.setSummary(vi
                    ? "Chặn quảng cáo, tải video/ảnh, thanh nổi trong suốt & quyền riêng tư"
                    : "Ad blocker, media downloader, translucent floating nav & privacy");
                entry.setOnPreferenceClickListener(pref -> {
                    showSettingsDialog(activity);
                    return true;
                });
                screen.addPreference(entry);
            } catch (Throwable failure) {
                Log.w(TAG, "Failed attaching Aqua Settings preference", failure);
            }
        }, 180L);
    }

    private static PreferenceScreen findPreferenceScreen(Activity activity) {
        if (activity instanceof PreferenceActivity) {
            PreferenceScreen ps = ((PreferenceActivity) activity).getPreferenceScreen();
            if (ps != null) return ps;
        }
        try {
            Field f = activity.getClass().getDeclaredField("A0E");
            f.setAccessible(true);
            Object val = f.get(activity);
            if (val instanceof PreferenceScreen) return (PreferenceScreen) val;
        } catch (Throwable ignored) {
            // Fall through.
        }
        return null;
    }

    /** Opens the dedicated Aqua Settings dialog screen. */
    public static void showSettingsDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            boolean dark = FacebookEnv.isDarkMode(activity, decor);
            boolean vi = FacebookEnv.isVietnamese(activity);

            Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_Light_NoActionBar);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(dark ? 0xFF18191A : 0xFFF0F2F5);

            // Top Header Bar
            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setBackgroundColor(dark ? 0xFF242526 : 0xFFFFFFFF);
            int padH = FacebookUi.dp(activity, 18);
            int padV = FacebookUi.dp(activity, 14);
            header.setPadding(padH, padV, padV, padV);
            header.setOnApplyWindowInsetsListener((v, insets) -> {
                int topInset = insets.getSystemWindowInsetTop();
                v.setPadding(padH, padV + topInset, padV, padV);
                return insets;
            });
            header.setElevation(FacebookUi.dpF(activity, 3f));

            LinearLayout titleCol = new LinearLayout(activity);
            titleCol.setOrientation(LinearLayout.VERTICAL);
            titleCol.addView(FacebookUi.label(
                activity,
                vi ? "Cài đặt Aqua" : "Aqua Settings",
                18.5f,
                dark ? 0xFFE4E6EB : 0xFF050505,
                true
            ));
            String ver = FacebookPatchUpdateChecker.currentVersion();
            String subtitle = "Aqua Patches" + (ver != null && !ver.isEmpty() ? " v" + ver : "");
            titleCol.addView(FacebookUi.label(activity, subtitle, 12f, dark ? 0xFFB0B3B8 : 0xFF65676B, false));
            header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView closeBtn = FacebookUi.label(activity, vi ? "Xong" : "Done", 15f, FacebookUi.accent(dark), true);
            closeBtn.setPadding(FacebookUi.dp(activity, 12), FacebookUi.dp(activity, 8), FacebookUi.dp(activity, 12), FacebookUi.dp(activity, 8));
            closeBtn.setOnClickListener(v -> dialog.dismiss());
            header.addView(closeBtn);
            root.addView(header);

            ScrollView scroll = new ScrollView(activity);
            LinearLayout content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(
                FacebookUi.dp(activity, 14),
                FacebookUi.dp(activity, 6),
                FacebookUi.dp(activity, 14),
                FacebookUi.dp(activity, 36)
            );

            // 1. Feed & Ad Blocker
            if (FacebookSettings.hideAdsRegistered()
                || FacebookSettings.focusModeRegistered()
                || FacebookSettings.disableAutoRefreshRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Bảng tin & Quảng cáo" : "Feed & Ad Blocker", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.hideAdsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chặn bài quảng cáo (Sponsored)" : "Block Sponsored ads",
                        vi ? "Lọc bài Được tài trợ và Multi-Ads khỏi Bảng tin."
                            : "Filter Sponsored posts and Multi-Ads from News Feed.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_FEED_ADS, FacebookPrefs.DEFAULT_HIDE_FEED_ADS),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_FEED_ADS, checked)
                    );
                    first = false;

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn gợi ý rác (PYMK, Trang gợi ý)" : "Hide suggestions (PYMK, Pages)",
                        vi ? "Ẩn Gợi ý cho bạn, Những người bạn có thể biết & Quick Promotion."
                            : "Hide Suggested for you, People You May Know, and promotions.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_SUGGESTIONS, FacebookPrefs.DEFAULT_HIDE_SUGGESTIONS),
                        dark, true,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_SUGGESTIONS, checked)
                    );
                }

                if (FacebookSettings.focusModeRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chế độ Tập trung bạn bè (Focus Mode)" : "Friends-Only Focus Mode",
                        vi ? "Ẩn Reels, tab Reels và nội dung khám phá từ trang lạ trên Bảng tin."
                            : "Hide Reels, Reels tab, and discovery posts from unfamiliar pages.",
                        FacebookPrefs.bool(activity, FacebookPrefs.FOCUS_MODE, FacebookPrefs.DEFAULT_FOCUS_MODE),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.FOCUS_MODE, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );
                    first = false;
                }

                if (FacebookSettings.disableAutoRefreshRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chống tự động tải lại Bảng tin" : "Disable feed auto-refresh",
                        vi ? "Giữ nguyên vị trí đang đọc khi quay lại app; vẫn vuốt tải lại thủ công được."
                            : "Keep your scroll position on resume; manual pull-to-refresh still works.",
                        FacebookPrefs.bool(activity, FacebookPrefs.DISABLE_AUTO_REFRESH, FacebookPrefs.DEFAULT_DISABLE_AUTO_REFRESH),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.DISABLE_AUTO_REFRESH, checked)
                    );
                }
                content.addView(card);
            }

            // 2. Privacy & Protection
            if (FacebookSettings.anonymousStoryViewRegistered()
                || FacebookSettings.allowScreenshotsRegistered()
                || FacebookSettings.antiStalkConfirmRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Quyền riêng tư & Bảo vệ" : "Privacy & Protection", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.anonymousStoryViewRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Xem Story ẩn danh" : "Anonymous Story view",
                        vi ? "Xem Story bạn bè không gửi trạng thái đã xem."
                            : "View Stories without sending seen receipts.",
                        FacebookPrefs.bool(activity, FacebookPrefs.ANONYMOUS_STORY_VIEW, FacebookPrefs.DEFAULT_ANONYMOUS_STORY_VIEW),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.ANONYMOUS_STORY_VIEW, checked)
                    );
                    first = false;
                }

                if (FacebookSettings.allowScreenshotsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Vượt Khiên ảnh đại diện & Mở chụp màn hình" : "Allow screenshots & bypass Profile Guard",
                        vi ? "Gỡ FLAG_SECURE và Khiên bảo vệ ảnh đại diện (Bật/tắt trực tiếp)."
                            : "Remove FLAG_SECURE and Profile Picture Guard restrictions (Live).",
                        FacebookPrefs.bool(activity, FacebookPrefs.ALLOW_SCREENSHOTS, FacebookPrefs.DEFAULT_ALLOW_SCREENSHOTS),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.ALLOW_SCREENSHOTS, checked);
                            FacebookPrivacy.refresh(activity);
                        }
                    );
                    first = false;
                }

                if (FacebookSettings.antiStalkConfirmRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Anti-Stalk: Hỏi trước khi Like / Kết bạn" : "Anti-Stalk: Confirm Like & Add Friend",
                        vi ? "Hiện hộp thoại xác nhận khi bấm Thích, Thêm bạn bè, Theo dõi hoặc Chọc."
                            : "Ask for confirmation before tapping Like, Add Friend, Follow, or Poke.",
                        FacebookPrefs.bool(activity, FacebookPrefs.ANTI_STALK_CONFIRM, FacebookPrefs.DEFAULT_ANTI_STALK_CONFIRM),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.ANTI_STALK_CONFIRM, checked)
                    );
                }
                content.addView(card);
            }

            // 3. Utilities & Links
            if (FacebookSettings.mediaDownloaderRegistered()
                || FacebookSettings.copyEverythingRegistered()
                || FacebookSettings.externalBrowserRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Tiện ích & Liên kết" : "Utilities & Links", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.mediaDownloaderRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Nút tải nhanh Video / Reels / Ảnh gốc" : "One-tap Media Downloader",
                        vi ? "Hiện nút nổi ↓ Tải khi xem Video, Reels, Story hoặc Ảnh (lưu vào thư mục Aqua)."
                            : "Show floating ↓ Save button on Videos, Reels, Stories, and Photos.",
                        FacebookPrefs.bool(activity, FacebookPrefs.MEDIA_DOWNLOADER, FacebookPrefs.DEFAULT_MEDIA_DOWNLOADER),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.MEDIA_DOWNLOADER, checked);
                            FacebookMediaDownloader.refresh(activity);
                        }
                    );
                    first = false;
                }

                if (FacebookSettings.copyEverythingRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Sao chép chữ tự do (Nhấn giữ)" : "Copy post & comment text freely",
                        vi ? "Nhấn giữ bất kỳ bài viết, bình luận hoặc tiểu sử nào để chọn & sao chép."
                            : "Long-press any post, comment, or bio text to select and copy freely.",
                        FacebookPrefs.bool(activity, FacebookPrefs.COPY_EVERYTHING, FacebookPrefs.DEFAULT_COPY_EVERYTHING),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.COPY_EVERYTHING, checked)
                    );
                    first = false;
                }

                if (FacebookSettings.externalBrowserRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Mở link bằng trình duyệt ngoài" : "Open links in external browser",
                        vi ? "Bỏ trình duyệt tích hợp Facebook, mở thẳng trình duyệt mặc định."
                            : "Bypass Facebook's in-app browser and open in your default browser.",
                        FacebookPrefs.bool(activity, FacebookPrefs.EXTERNAL_BROWSER, FacebookPrefs.DEFAULT_EXTERNAL_BROWSER),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.EXTERNAL_BROWSER, checked)
                    );
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Xóa mã theo dõi liên kết (Clean Link)" : "Strip tracking params from links",
                        vi ? "Tự động xóa fbclid, mibextid, utm_* khi mở link hoặc sao chép liên kết."
                            : "Automatically remove fbclid, mibextid, utm_* on open and clipboard copy.",
                        FacebookPrefs.bool(activity, FacebookPrefs.CLEAN_LINKS, FacebookPrefs.DEFAULT_CLEAN_LINKS),
                        dark, true,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.CLEAN_LINKS, checked)
                    );
                }
                content.addView(card);
            }

            // 4. Interface & Navigation
            if (FacebookSettings.liquidGlassNavRegistered()
                || FacebookSettings.hideMetaAiRegistered()
                || FacebookSettings.hideNavTabsRegistered()
                || FacebookSettings.disableUpdatePromptsRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Giao diện & Thanh điều hướng" : "Interface & Navigation", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.liquidGlassNavRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chuyển thanh điều hướng xuống dưới (Bottom Bar)" : "Move navigation tabs to bottom",
                        vi ? "Đưa toàn bộ thanh tab Facebook xuống cạnh dưới màn hình giống iPhone (Tự làm mới ngay)."
                            : "Move Facebook's navigation tab bar to the bottom of the screen (Applies immediately).",
                        FacebookPrefs.bool(activity, FacebookPrefs.BOTTOM_NAV_BAR, FacebookPrefs.DEFAULT_BOTTOM_NAV_BAR),
                        dark, !first,
                        checked -> {
                            dialog.dismiss();
                            FacebookLiquidGlassNavBar.toggleBottomTabBar(activity, checked);
                        }
                    );
                    first = false;

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Thanh tab nổi kiểu iOS (Màu Facebook)" : "iOS-style Floating Tab Bar",
                        vi ? "Hiển thị thanh tab nổi nhỏ gọn như iOS với màu Facebook chuẩn sáng/tối."
                            : "Compact iOS-style floating pill styled with crisp Facebook Light/Dark colors.",
                        FacebookPrefs.bool(activity, FacebookPrefs.LIQUID_GLASS_NAV, FacebookPrefs.DEFAULT_LIQUID_GLASS_NAV),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.LIQUID_GLASS_NAV, checked);
                            FacebookLiquidGlassNavBar.refresh(activity);
                        }
                    );

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn thanh tab khi cuộn" : "Hide tab bar on scroll",
                        vi ? "Tự động trượt ẩn thanh tab dưới khi cuộn xuống và hiện lại khi cuộn lên hoặc về đầu trang."
                            : "Automatically hide the bottom tab bar while scrolling down and reveal it when scrolling up or at top.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_BAR_ON_SCROLL, FacebookPrefs.DEFAULT_HIDE_TAB_BAR_ON_SCROLL),
                        dark, true,
                        checked -> FacebookLiquidGlassNavBar.toggleHideOnScroll(activity, checked)
                    );
                }

                if (FacebookSettings.hideMetaAiRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn Meta AI" : "Hide Meta AI",
                        vi ? "Ẩn gợi ý Meta AI trong bình luận, tìm kiếm và nút AI nổi."
                            : "Hide Meta AI comment pills, banners, search prompts, and buttons.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_META_AI, FacebookPrefs.DEFAULT_HIDE_META_AI),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_META_AI, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );
                    first = false;
                }

                if (FacebookSettings.hideNavTabsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Reels" : "Hide Reels tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_REELS, FacebookPrefs.DEFAULT_HIDE_TAB_REELS),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_REELS, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );
                    first = false;

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Video / Watch" : "Hide Video / Watch tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_VIDEO, FacebookPrefs.DEFAULT_HIDE_TAB_VIDEO),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_VIDEO, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Marketplace" : "Hide Marketplace tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_MARKETPLACE, FacebookPrefs.DEFAULT_HIDE_TAB_MARKETPLACE),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_MARKETPLACE, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Bạn bè (Friends)" : "Hide Friends tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_FRIENDS, FacebookPrefs.DEFAULT_HIDE_TAB_FRIENDS),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_FRIENDS, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn tab Hẹn hò (Dating)" : "Hide Dating tab",
                        null,
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_DATING, FacebookPrefs.DEFAULT_HIDE_TAB_DATING),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_DATING, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );
                }

                if (FacebookSettings.disableUpdatePromptsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chặn popup nhắc cập nhật" : "Disable update prompts",
                        vi ? "Ngăn Facebook tự hiện thông báo ép cập nhật ứng dụng."
                            : "Block in-app update dialogs and upgrade workers.",
                        FacebookPrefs.bool(activity, FacebookPrefs.DISABLE_UPDATE_PROMPTS, FacebookPrefs.DEFAULT_DISABLE_UPDATE_PROMPTS),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.DISABLE_UPDATE_PROMPTS, checked)
                    );
                }
                content.addView(card);
            }

            // 5. Aqua Updates
            if (FacebookSettings.checkPatchUpdatesRegistered()) {
                FacebookUi.addCategoryHeader(content, activity, vi ? "Cập nhật Aqua" : "Aqua Updates", dark);
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                FacebookUi.addSwitchRow(
                    card, activity,
                    vi ? "Tự động kiểm tra bản patch mới" : "Check for patch updates",
                    vi ? "Tự động kiểm tra bản phát hành Aqua mới trên GitHub."
                        : "Automatically check GitHub for newer Aqua patch releases.",
                    FacebookPrefs.bool(activity, FacebookPrefs.CHECK_PATCH_UPDATES, FacebookPrefs.DEFAULT_CHECK_PATCH_UPDATES),
                    dark, false,
                    checked -> FacebookPrefs.setBool(activity, FacebookPrefs.CHECK_PATCH_UPDATES, checked)
                );
                FacebookUi.addActionRow(
                    card, activity,
                    vi ? "Kiểm tra cập nhật ngay" : "Check for updates now",
                    ver != null && !ver.isEmpty() ? ("v" + ver) : null,
                    vi ? "Kiểm tra" : "Check",
                    dark, true,
                    v -> FacebookPatchUpdateChecker.checkNow(activity)
                );
                content.addView(card);
            }

            scroll.addView(content);
            root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            ));

            dialog.setContentView(root);
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(dark ? 0xFF18191A : 0xFFF0F2F5));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Failed to open Facebook Aqua Settings dialog", failure);
        }
    }
}
