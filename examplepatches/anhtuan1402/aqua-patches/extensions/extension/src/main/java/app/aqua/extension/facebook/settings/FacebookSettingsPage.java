package app.aqua.extension.facebook.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.lang.reflect.Field;

import app.aqua.extension.facebook.browser.FacebookExternalBrowser;
import app.aqua.extension.facebook.media.FacebookMediaDownloader;
import app.aqua.extension.facebook.privacy.FacebookPrivacy;
import app.aqua.extension.facebook.shared.FacebookEnv;
import app.aqua.extension.facebook.shared.FacebookUi;
import app.aqua.extension.facebook.ui.FacebookAppIconSwitcher;
import app.aqua.extension.facebook.ui.FacebookCleanUi;
import app.aqua.extension.facebook.ui.FacebookLiquidGlassNavBar;
import app.aqua.extension.facebook.update.FacebookPatchUpdateChecker;
import app.aqua.extension.glass.LensEffect;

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

    private static void addAdSwitch(FacebookSettingsIndex index, LinearLayout card, Activity activity, boolean dark,
                                    boolean divider, String key, String title, String summary) {
        FacebookUi.addSwitchRow(card, activity, title, summary, FacebookPrefs.blockAds(activity, key),
            dark, divider, checked -> {
                FacebookPrefs.setBool(activity, key, checked);
                index.refreshAds();
            });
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
            root.setBackgroundColor(dark ? 0xFF000000 : 0xFFF0F1F2);

            // Top Header Bar (seamless ColorOS 17 style)
            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setBackgroundColor(dark ? 0xFF000000 : 0xFFF0F1F2);
            int padH = FacebookUi.dp(activity, 18);
            int padV = FacebookUi.dp(activity, 12);
            header.setPadding(padH, padV, padH, padV);
            header.setOnApplyWindowInsetsListener((v, insets) -> {
                int topInset = insets.getSystemWindowInsetTop();
                v.setPadding(padH, padV + topInset, padH, padV);
                return insets;
            });

            LinearLayout titleCol = new LinearLayout(activity);
            titleCol.setOrientation(LinearLayout.VERTICAL);
            titleCol.addView(FacebookUi.label(
                activity,
                vi ? "Cài đặt Aqua" : "Aqua Settings",
                22f,
                dark ? 0xE6FFFFFF : 0xE6000000,
                true
            ));
            String ver = FacebookPatchUpdateChecker.currentVersion();
            String subtitle = "Aqua Patches" + (ver != null && !ver.isEmpty() ? " v" + ver : "");
            titleCol.addView(FacebookUi.label(activity, subtitle, 12.5f, dark ? 0x80FFFFFF : 0x80000000, false));
            header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView closeBtn = FacebookUi.label(activity, vi ? "Xong" : "Done", 14f, FacebookUi.accent(dark), true);
            closeBtn.setBackground(FacebookUi.roundedRect(dark ? 0xFF202022 : 0xFFFFFFFF, FacebookUi.dpF(activity, 999f)));
            closeBtn.setPadding(FacebookUi.dp(activity, 16), FacebookUi.dp(activity, 8), FacebookUi.dp(activity, 16), FacebookUi.dp(activity, 8));
            closeBtn.setMinHeight(FacebookUi.dp(activity, 48));
            closeBtn.setGravity(Gravity.CENTER);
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

            FacebookSettingsIndex index = new FacebookSettingsIndex(activity, root, scroll, content, vi, dark);
            if (FacebookSettings.hideAdsRegistered()) {
                LinearLayout ads = FacebookUi.makeCard(activity, dark);
                addAdSwitch(index, ads, activity, dark, false, FacebookPrefs.AD_FEED,
                    vi ? "Bài tài trợ trên Bảng tin" : "Sponsored posts",
                    vi ? "Ẩn từng bài được tài trợ trên Bảng tin." : "Hide individual sponsored posts in News Feed.");
                addAdSwitch(index, ads, activity, dark, true, FacebookPrefs.AD_MULTI,
                    vi ? "Cụm quảng cáo (Multi-Ads)" : "Multi-Ads",
                    vi ? "Ẩn nhóm quảng cáo xuất hiện cùng một lượt trên Bảng tin." : "Hide groups of ads shown together in News Feed.");
                addAdSwitch(index, ads, activity, dark, true, FacebookPrefs.AD_PROFILE,
                    vi ? "Trang cá nhân" : "Profiles",
                    vi ? "Ẩn bài tài trợ xen giữa các bài trên trang cá nhân." : "Hide sponsored posts on profile timelines.");
                addAdSwitch(index, ads, activity, dark, true, FacebookPrefs.AD_STORY,
                    vi ? "Story" : "Stories",
                    vi ? "Bỏ qua quảng cáo giữa các tin." : "Skip ads between stories.");
                addAdSwitch(index, ads, activity, dark, true, FacebookPrefs.AD_REELS,
                    vi ? "Reels" : "Reels",
                    vi ? "Ẩn video tài trợ khi lướt Reels." : "Hide sponsored clips while browsing Reels.");
                addAdSwitch(index, ads, activity, dark, true, FacebookPrefs.AD_WATCH,
                    vi ? "Watch" : "Watch",
                    vi ? "Ẩn video tài trợ trong danh sách video." : "Hide sponsored items in the video feed.");
                addAdSwitch(index, ads, activity, dark, true, FacebookPrefs.AD_BREAK,
                    vi ? "Quảng cáo chen ngang video" : "Video ad breaks",
                    vi ? "Bỏ qua quảng cáo làm gián đoạn video." : "Block requests for ad breaks during playback.");
                index.addAds(vi ? "Chặn quảng cáo" : "Ad blocking", ads);
            }

            if (FacebookSettings.hideAdsRegistered()
                || FacebookSettings.disableAutoRefreshRegistered()) {
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.hideAdsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn gợi ý" : "Hide suggestions (PYMK, Pages)",
                        vi ? "Ẩn gợi ý kết bạn, trang và nội dung đề xuất."
                            : "Hide Suggested for you, People You May Know, and promotions.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_SUGGESTIONS, FacebookPrefs.DEFAULT_HIDE_SUGGESTIONS),
                        dark, false,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_SUGGESTIONS, checked)
                    );
                    first = false;

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn khung Reels trên Bảng tin" : "Hide Reels on News Feed",
                        vi ? "Vẫn xem được video do các trang đăng."
                            : "Hide Reels / short-form video shelves in News Feed without hiding Pages.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_FEED_REELS, FacebookPrefs.DEFAULT_HIDE_FEED_REELS),
                        dark, true,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_FEED_REELS, checked)
                    );

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn khung Story trên Bảng tin" : "Hide Stories on News Feed",
                        vi ? "Ẩn các khối gợi ý Stories xuất hiện trong luồng Bảng tin."
                            : "Hide Stories shelves injected into the News Feed stream.",
                        FacebookPrefs.bool(activity, FacebookPrefs.HIDE_FEED_STORIES, FacebookPrefs.DEFAULT_HIDE_FEED_STORIES),
                        dark, true,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_FEED_STORIES, checked)
                    );

                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Tập trung vào bạn bè" : "Friends-Only Focus Mode",
                        vi ? "Ẩn Reels, tab Reels và nội dung khám phá từ trang lạ trên Bảng tin."
                            : "Hide Reels, Reels tab, and discovery posts from unfamiliar pages.",
                        FacebookPrefs.bool(activity, FacebookPrefs.FOCUS_MODE, FacebookPrefs.DEFAULT_FOCUS_MODE),
                        dark, true,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.FOCUS_MODE, checked);
                            FacebookCleanUi.refresh(activity);
                        }
                    );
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
                index.add(vi ? "Bảng tin" : "News Feed", card);
            }

            // 2. Navigation bar
            if (FacebookSettings.liquidGlassNavRegistered()) {
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                FacebookUi.addSwitchRow(
                    card, activity,
                    vi ? "Đặt thanh điều hướng ở dưới" : "Move navigation tabs to bottom",
                    vi ? "Facebook làm mới giao diện khi bạn đổi vị trí."
                        : "Move Facebook's navigation tab bar to the bottom (Applies immediately).",
                    FacebookPrefs.bool(activity, FacebookPrefs.BOTTOM_NAV_BAR, FacebookPrefs.DEFAULT_BOTTOM_NAV_BAR),
                    dark, false,
                    checked -> {
                        dialog.dismiss();
                        FacebookLiquidGlassNavBar.toggleBottomTabBar(activity, checked);
                    }
                );

                FacebookUi.addSwitchRow(
                    card, activity,
                    vi ? "Thanh tab nổi kiểu iOS" : "iOS-style Floating Tab Bar",
                    vi ? "Hiển thị thanh tab nổi nhỏ gọn ở cạnh dưới màn hình."
                        : "Show a compact floating pill tab bar at the bottom of the screen.",
                    FacebookPrefs.bool(activity, FacebookPrefs.LIQUID_GLASS_NAV, FacebookPrefs.DEFAULT_LIQUID_GLASS_NAV),
                    dark, true,
                    checked -> {
                        FacebookPrefs.setBool(activity, FacebookPrefs.LIQUID_GLASS_NAV, checked);
                        FacebookLiquidGlassNavBar.refresh(activity);
                    }
                );

                final Runnable[] previewUpdater = new Runnable[1];

                FacebookUi.addOptionRow(
                    card, activity,
                    vi ? "Kiểu thanh tab nổi" : "Floating tab bar style",
                    vi ? "Đổi giữa nền màu Facebook chuẩn và kính khúc xạ thời gian thực (Android 13+)."
                        : "Switch between classic Facebook surface and real-time Liquid Glass (Android 13+).",
                    vi
                        ? new String[]{"Màu Facebook", "Kính khúc xạ"}
                        : new String[]{"Classic", "Liquid Glass"},
                    FacebookPrefs.getInt(activity, FacebookPrefs.LIQUID_GLASS_STYLE, FacebookPrefs.DEFAULT_LIQUID_GLASS_STYLE),
                    dark, true,
                    selectedStyle -> {
                        FacebookLiquidGlassNavBar.setGlassStyle(activity, selectedStyle);
                        if (previewUpdater[0] != null) previewUpdater[0].run();
                    }
                );

                previewUpdater[0] = addGlassPreviewAndSlider(card, activity, dark, vi);

                FacebookUi.addSwitchRow(
                    card, activity,
                    vi ? "Ẩn thanh tab khi cuộn" : "Hide tab bar on scroll",
                    vi ? "Tự động trượt ẩn khi cuộn xuống và hiện lại khi cuộn lên hoặc về đầu trang."
                        : "Automatically hide when scrolling down and reveal on scroll up or at top.",
                    FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_BAR_ON_SCROLL, FacebookPrefs.DEFAULT_HIDE_TAB_BAR_ON_SCROLL),
                    dark, true,
                    checked -> FacebookLiquidGlassNavBar.toggleHideOnScroll(activity, checked)
                );
                index.add(vi ? "Thanh điều hướng" : "Navigation bar", card);
            }

            if (FacebookSettings.hideNavTabsRegistered()) {
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                FacebookUi.addSwitchRow(
                    card, activity,
                    vi ? "Ẩn tab Reels" : "Hide Reels tab",
                    null,
                    FacebookPrefs.bool(activity, FacebookPrefs.HIDE_TAB_REELS, FacebookPrefs.DEFAULT_HIDE_TAB_REELS),
                    dark, false,
                    checked -> {
                        FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_REELS, checked);
                        FacebookCleanUi.refresh(activity);
                    }
                );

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
                index.add(vi ? "Ẩn tab" : "Hidden tabs", card);
            }

            // 3. Appearance & prompts
            boolean hasAlternateIcons = FacebookAppIconSwitcher.hasAlternateIcons(activity);
            if (hasAlternateIcons
                || FacebookSettings.hideMetaAiRegistered()
                || FacebookSettings.disableUpdatePromptsRegistered()) {
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (hasAlternateIcons) {
                    final TextView[] iconValueHolder = new TextView[1];
                    FacebookUi.addActionRow(
                        card, activity,
                        vi ? "Đổi icon Facebook" : "Change Facebook app icon",
                        vi ? "Mở khóa các biểu tượng ứng dụng ẩn có sẵn trong Facebook."
                            : "Unlock built-in alternate Facebook launcher app icons.",
                        FacebookAppIconSwitcher.activeIconLabel(activity, vi),
                        dark, !first,
                        v -> FacebookAppIconSwitcher.showIconPickerDialog(activity, dark, vi, () -> {
                            if (iconValueHolder[0] != null) {
                                iconValueHolder[0].setText(FacebookAppIconSwitcher.activeIconLabel(activity, vi));
                            }
                        })
                    );
                    if (card.getChildCount() > 0) {
                        View addedRow = card.getChildAt(card.getChildCount() - 1);
                        if (addedRow instanceof ViewGroup) {
                            ViewGroup vg = (ViewGroup) addedRow;
                            View last = vg.getChildAt(vg.getChildCount() - 1);
                            if (last instanceof TextView) {
                                iconValueHolder[0] = (TextView) last;
                            }
                        }
                    }
                    first = false;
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

                if (FacebookSettings.disableUpdatePromptsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Ẩn lời nhắc cập nhật" : "Disable update prompts",
                        vi ? "Ngăn Facebook tự hiện thông báo ép cập nhật ứng dụng."
                            : "Block in-app update dialogs and upgrade workers.",
                        FacebookPrefs.bool(activity, FacebookPrefs.DISABLE_UPDATE_PROMPTS, FacebookPrefs.DEFAULT_DISABLE_UPDATE_PROMPTS),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.DISABLE_UPDATE_PROMPTS, checked)
                    );
                }
                index.add(vi ? "Giao diện & thông báo" : "Appearance & prompts", card);
            }

            // 4. Privacy & Stories
            if (FacebookSettings.anonymousStoryViewRegistered()
                || FacebookSettings.storyHoldRegistered()
                || FacebookSettings.allowScreenshotsRegistered()) {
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

                if (FacebookSettings.storyHoldRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Giữ Story không tự chuyển" : "Hold Stories at the end",
                        vi ? "Dừng ở cuối tin cho đến khi bạn chuyển tiếp."
                            : "Prevent Stories from auto-advancing when a timer or video ends.",
                        FacebookPrefs.bool(activity, FacebookPrefs.STORY_HOLD, FacebookPrefs.DEFAULT_STORY_HOLD),
                        dark, !first,
                        checked -> FacebookPrefs.setBool(activity, FacebookPrefs.STORY_HOLD, checked)
                    );
                    first = false;
                }

                if (FacebookSettings.allowScreenshotsRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Chụp màn hình và ảnh đại diện" : "Allow screenshots & bypass Profile Guard",
                        vi ? "Cho phép chụp màn hình cả khi có khiên bảo vệ ảnh đại diện."
                            : "Remove FLAG_SECURE and Profile Picture Guard restrictions (Live).",
                        FacebookPrefs.bool(activity, FacebookPrefs.ALLOW_SCREENSHOTS, FacebookPrefs.DEFAULT_ALLOW_SCREENSHOTS),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.ALLOW_SCREENSHOTS, checked);
                            FacebookPrivacy.refresh(activity);
                        }
                    );
                }
                index.add(vi ? "Quyền riêng tư & Story" : "Privacy & Stories", card);
            }

            // 5. Utilities & Links
            if (FacebookSettings.mediaDownloaderRegistered()
                || FacebookSettings.externalBrowserRegistered()) {
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                boolean first = true;

                if (FacebookSettings.mediaDownloaderRegistered()) {
                    FacebookUi.addSwitchRow(
                        card, activity,
                        vi ? "Nút tải nhanh Video / Reels / Ảnh gốc" : "One-tap Media Downloader",
                        vi ? "Hiện nút nổi ↓ Tải khi xem Video, Reels, Story hoặc Ảnh (mặc định tắt)."
                            : "Show floating ↓ Save button on Videos, Reels, Stories, and Photos (off by default).",
                        FacebookPrefs.bool(activity, FacebookPrefs.MEDIA_DOWNLOADER, FacebookPrefs.DEFAULT_MEDIA_DOWNLOADER),
                        dark, !first,
                        checked -> {
                            FacebookPrefs.setBool(activity, FacebookPrefs.MEDIA_DOWNLOADER, checked);
                            FacebookMediaDownloader.refresh(activity);
                        }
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
                index.add(vi ? "Tiện ích & Liên kết" : "Utilities & Links", card);
            }

            // 6. Aqua Updates
            if (FacebookSettings.checkPatchUpdatesRegistered()) {
                LinearLayout card = FacebookUi.makeCard(activity, dark);
                FacebookUi.addSwitchRow(
                    card, activity,
                    vi ? "Tự động kiểm tra bản vá mới" : "Check for patch updates",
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
                index.add(vi ? "Cập nhật Aqua" : "Aqua Updates", card);
            }

            scroll.setClipToPadding(false);
            scroll.setOnApplyWindowInsetsListener((v, insets) -> {
                v.setPadding(0, 0, 0, insets.getStableInsetBottom());
                return insets;
            });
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
                window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Failed to open Facebook Aqua Settings dialog", failure);
        }
    }

    /**
     * Renders an inline live preview of the floating bottom tab bar (using real AGSL
     * {@link LensEffect} on Android 13+) paired with a transparency slider inside Aqua Settings.
     */
    private static Runnable addGlassPreviewAndSlider(
        LinearLayout card,
        Activity activity,
        boolean dark,
        boolean vi
    ) {
        FacebookUi.addDivider(card, activity, dark);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(
            FacebookUi.dp(activity, 16),
            FacebookUi.dp(activity, 12),
            FacebookUi.dp(activity, 16),
            FacebookUi.dp(activity, 14)
        );

        float density = activity.getResources().getDisplayMetrics().density;
        float cornerPx = FacebookUi.dpF(activity, 14f);

        FrameLayout previewBox = new FrameLayout(activity);
        previewBox.setClipToOutline(true);
        previewBox.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerPx);
            }
        });

        // Vibrant mini-feed backdrop so refraction & transparency changes are immediately visible.
        View previewBackdrop = new View(activity) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF rf = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;

                paint.setShader(null);
                paint.setColor(dark ? 0xFF18191A : 0xFFF0F2F5);
                canvas.drawRect(0, 0, w, h, paint);

                // Left colorful card
                float pad = 8f * density;
                float mid = w * 0.52f;
                paint.setShader(new LinearGradient(
                    pad, pad, mid - pad * 0.5f, h - pad,
                    new int[]{0xFF0866FF, 0xFF00C6FF, 0xFF38EF7D},
                    null,
                    Shader.TileMode.CLAMP
                ));
                rf.set(pad, pad, mid - pad * 0.5f, h - pad);
                canvas.drawRoundRect(rf, 10f * density, 10f * density, paint);

                // Right colorful card
                paint.setShader(new LinearGradient(
                    mid + pad * 0.5f, pad, w - pad, h - pad,
                    new int[]{0xFFFF5F6D, 0xFFFFC371, 0xFF7F00FF},
                    null,
                    Shader.TileMode.CLAMP
                ));
                rf.set(mid + pad * 0.5f, pad, w - pad, h - pad);
                canvas.drawRoundRect(rf, 10f * density, 10f * density, paint);

                // Subtle white/dark feed text bar across upper strip for refraction contrast
                paint.setShader(null);
                paint.setColor(dark ? 0xCC242526 : 0xDDFFFFFF);
                rf.set(pad * 2f, pad * 1.8f, w - pad * 2f, pad * 3.8f);
                canvas.drawRoundRect(rf, 6f * density, 6f * density, paint);
            }
        };
        previewBox.addView(previewBackdrop, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // Mini floating pill bar with 5 mock Facebook icons (Home focused in Facebook Blue).
        View previewPill = new View(activity) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();
            private final RectF rf = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;

                int tabs = 5;
                float padX = 6f * density;
                float tabW = (w - padX * 2f) / tabs;
                float cy = h * 0.5f;

                // Soft Facebook-blue active capsule on tab 0
                float capH = h * 0.78f;
                float capL = padX + 2f * density;
                float capR = padX + tabW - 2f * density;
                p.setStyle(Paint.Style.FILL);
                p.setColor(dark ? 0x2E4E9BFF : 0x1A0866FF);
                rf.set(capL, cy - capH * 0.5f, capR, cy + capH * 0.5f);
                canvas.drawRoundRect(rf, capH * 0.5f, capH * 0.5f, p);

                int activeColor = dark ? 0xFF4E9BFF : 0xFF0866FF;
                int idleColor = dark ? 0xFFB0B3B8 : 0xFF1C1E21;
                float r = 9.5f * density;

                for (int i = 0; i < tabs; i++) {
                    float cx = padX + tabW * i + tabW * 0.5f;
                    p.setColor(i == 0 ? activeColor : idleColor);
                    p.setStrokeWidth(1.8f * density);
                    p.setStrokeCap(Paint.Cap.ROUND);
                    p.setStrokeJoin(Paint.Join.ROUND);

                    if (i == 0) {
                        // Filled Home icon
                        p.setStyle(Paint.Style.FILL);
                        path.reset();
                        path.moveTo(cx, cy - r);
                        path.lineTo(cx + r, cy);
                        path.lineTo(cx + r * 0.72f, cy);
                        path.lineTo(cx + r * 0.72f, cy + r);
                        path.lineTo(cx - r * 0.72f, cy + r);
                        path.lineTo(cx - r * 0.72f, cy);
                        path.lineTo(cx - r, cy);
                        path.close();
                        canvas.drawPath(path, p);
                    } else if (i == 1) {
                        // Video / Reels outline
                        p.setStyle(Paint.Style.STROKE);
                        rf.set(cx - r * 0.9f, cy - r * 0.75f, cx + r * 0.9f, cy + r * 0.75f);
                        canvas.drawRoundRect(rf, 3.5f * density, 3.5f * density, p);
                    } else if (i == 2) {
                        // Circle + Plus outline
                        p.setStyle(Paint.Style.STROKE);
                        canvas.drawCircle(cx, cy, r * 0.85f, p);
                        canvas.drawLine(cx - r * 0.38f, cy, cx + r * 0.38f, cy, p);
                        canvas.drawLine(cx, cy - r * 0.38f, cx, cy + r * 0.38f, p);
                    } else if (i == 3) {
                        // Bell outline
                        p.setStyle(Paint.Style.STROKE);
                        canvas.drawCircle(cx, cy - r * 0.1f, r * 0.65f, p);
                        canvas.drawLine(cx - r * 0.8f, cy + r * 0.55f, cx + r * 0.8f, cy + r * 0.55f, p);
                    } else {
                        // Profile ring
                        p.setStyle(Paint.Style.STROKE);
                        canvas.drawCircle(cx, cy, r * 0.85f, p);
                    }
                }
            }
        };
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            FacebookUi.dp(activity, 50),
            Gravity.CENTER
        );
        pillLp.leftMargin = FacebookUi.dp(activity, 18);
        pillLp.rightMargin = FacebookUi.dp(activity, 18);
        previewBox.addView(previewPill, pillLp);

        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            FacebookUi.dp(activity, 102)
        );
        container.addView(previewBox, boxLp);

        // Slider header row (title + live percentage value)
        LinearLayout sliderHeader = new LinearLayout(activity);
        sliderHeader.setOrientation(LinearLayout.HORIZONTAL);
        sliderHeader.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams shLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        shLp.topMargin = FacebookUi.dp(activity, 12);

        TextView sliderTitle = FacebookUi.label(
            activity,
            vi ? "Độ trong suốt kính" : "Glass transparency",
            14f,
            dark ? 0xFFE4E6EB : 0xFF050505,
            false
        );
        sliderHeader.addView(sliderTitle, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ));

        int initialTransparency = FacebookLiquidGlassNavBar.glassTransparencyPercent(activity);
        TextView percentLabel = FacebookUi.label(
            activity,
            initialTransparency + "%",
            13.5f,
            FacebookUi.accent(dark),
            true
        );
        sliderHeader.addView(percentLabel);
        container.addView(sliderHeader, shLp);

        SeekBar slider = new SeekBar(activity);
        slider.setMax(100);
        slider.setProgress(initialTransparency);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ColorStateList accentList = ColorStateList.valueOf(FacebookUi.accent(dark));
            slider.setThumbTintList(accentList);
            slider.setProgressTintList(accentList);
        }
        LinearLayout.LayoutParams seekLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        seekLp.topMargin = FacebookUi.dp(activity, 4);
        container.addView(slider, seekLp);

        final LensEffect[] previewLensHolder = new LensEffect[1];
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                previewLensHolder[0] = new LensEffect(previewBackdrop, true);
            } catch (Throwable ignored) {
                previewLensHolder[0] = null;
            }
        }

        Runnable applyPreview = () -> {
            boolean isLiquid = !FacebookLiquidGlassNavBar.isCleanSurface(activity);
            int pct = slider.getProgress();
            float tint = (100 - pct) / 100f;
            percentLabel.setText(pct + "%");
            slider.setEnabled(isLiquid);
            slider.setAlpha(isLiquid ? 1f : 0.45f);
            sliderTitle.setAlpha(isLiquid ? 1f : 0.55f);
            percentLabel.setAlpha(isLiquid ? 1f : 0.55f);

            LensEffect lens = previewLensHolder[0];
            if (!isLiquid) {
                if (lens != null) lens.clear();
                GradientDrawable solidBg = new GradientDrawable();
                solidBg.setShape(GradientDrawable.RECTANGLE);
                solidBg.setCornerRadius(FacebookUi.dpF(activity, 100f));
                solidBg.setColor(dark ? 0xFF242526 : 0xFFFFFFFF);
                solidBg.setStroke(
                    Math.max(1, FacebookUi.dp(activity, 1)),
                    dark ? 0x2BFFFFFF : 0x1A000000
                );
                previewPill.setBackground(solidBg);
            } else if (lens != null && previewPill.getWidth() > 0 && previewPill.getHeight() > 0) {
                previewPill.setBackground(null);
                lens.setOpticalAppearance(dark, density, tint);
                float l = previewPill.getLeft();
                float t = previewPill.getTop();
                float r = previewPill.getRight();
                float b = previewPill.getBottom();
                lens.setSlot(2, l, t, r, b, (b - t) * 0.5f, 0f, 1f, 0f);
                lens.apply();
            } else {
                // Fallback preview on Android < 13 (or before first layout pass).
                int alpha = Math.round(70 + tint * 155f);
                GradientDrawable frostBg = new GradientDrawable();
                frostBg.setShape(GradientDrawable.RECTANGLE);
                frostBg.setCornerRadius(FacebookUi.dpF(activity, 100f));
                frostBg.setColor(dark
                    ? Color.argb(alpha, 27, 30, 38)
                    : Color.argb(alpha, 248, 249, 251));
                frostBg.setStroke(
                    Math.max(1, FacebookUi.dp(activity, 1)),
                    dark ? 0x55FFFFFF : 0x44FFFFFF
                );
                previewPill.setBackground(frostBg);
            }
            previewPill.invalidate();
            previewBackdrop.invalidate();
        };

        previewPill.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> applyPreview.run());
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                applyPreview.run();
                if (fromUser) {
                    FacebookLiquidGlassNavBar.setGlassTransparency(activity, progress);
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        addSizeSlider(
            container, activity, dark,
            vi ? "Chiều dài thanh nổi" : "Floating bar width",
            75, 120,
            FacebookLiquidGlassNavBar.glassWidthPercent(activity),
            "%",
            val -> {
                FacebookLiquidGlassNavBar.setGlassWidthPercent(activity, val);
                ViewGroup.LayoutParams plp = previewPill.getLayoutParams();
                if (plp != null) {
                    plp.width = Math.round(FacebookUi.dp(activity, 240) * (val / 100f));
                    previewPill.setLayoutParams(plp);
                }
            }
        );

        addSizeSlider(
            container, activity, dark,
            vi ? "Chiều cao thanh nổi" : "Floating bar height",
            42, 68,
            FacebookLiquidGlassNavBar.glassHeightDp(activity),
            "dp",
            val -> {
                FacebookLiquidGlassNavBar.setGlassHeightDp(activity, val);
                ViewGroup.LayoutParams plp = previewPill.getLayoutParams();
                if (plp != null) {
                    plp.height = FacebookUi.dp(activity, val);
                    previewPill.setLayoutParams(plp);
                }
            }
        );

        // Apply initial preview dimensions
        ViewGroup.LayoutParams initPlp = previewPill.getLayoutParams();
        if (initPlp != null) {
            initPlp.width = Math.round(
                FacebookUi.dp(activity, 240) * (FacebookLiquidGlassNavBar.glassWidthPercent(activity) / 100f)
            );
            initPlp.height = FacebookUi.dp(activity, FacebookLiquidGlassNavBar.glassHeightDp(activity));
            previewPill.setLayoutParams(initPlp);
        }

        card.addView(container);
        applyPreview.run();
        return applyPreview;
    }

    private interface IntCallback {
        void onChanged(int value);
    }

    private static void addSizeSlider(
        LinearLayout container,
        Activity activity,
        boolean dark,
        String title,
        int min,
        int max,
        int initialValue,
        String unit,
        IntCallback onChanged
    ) {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        hLp.topMargin = FacebookUi.dp(activity, 12);

        TextView titleView = FacebookUi.label(
            activity,
            title,
            14f,
            dark ? 0xFFE4E6EB : 0xFF050505,
            false
        );
        header.addView(titleView, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ));

        TextView valueLabel = FacebookUi.label(
            activity,
            initialValue + unit,
            13.5f,
            FacebookUi.accent(dark),
            true
        );
        header.addView(valueLabel);
        container.addView(header, hLp);

        SeekBar seekBar = new SeekBar(activity);
        seekBar.setMax(max - min);
        seekBar.setProgress(Math.max(0, Math.min(max - min, initialValue - min)));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ColorStateList accentList = ColorStateList.valueOf(FacebookUi.accent(dark));
            seekBar.setThumbTintList(accentList);
            seekBar.setProgressTintList(accentList);
        }
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        sLp.topMargin = FacebookUi.dp(activity, 4);
        container.addView(seekBar, sLp);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                int val = min + progress;
                valueLabel.setText(val + unit);
                if (fromUser && onChanged != null) {
                    onChanged.onChanged(val);
                }
            }

            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) { }
        });
    }
}
