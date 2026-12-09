package app.fblite.extension.settings;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.util.Locale;

/**
 * Settings screen of the patches, opened from the app icon's long-press menu. Built in code, since
 * the extension cannot add layout resources. Settings are grouped into cards, each row has an icon.
 */
public final class SettingsActivity extends Activity {
    private boolean zh;
    private boolean night;

    private int bg;
    private int surface;
    private int stroke;
    private int divider;
    private int textPrimary;
    private int textSecondary;
    private int accent;
    private int accentTint;
    private int onAccent;
    private int trackOff;
    private int thumbOff;
    private int thumbOn;
    private int ripple;

    private TextView value;
    private TextView preview;
    private int percent;
    private View qualityRow;
    private View debugOptions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Material rather than DeviceDefault: some OEM DeviceDefault themes leave TextView text black in dark mode.
        night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        setTheme(night ? android.R.style.Theme_Material_NoActionBar : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(savedInstanceState);
        MorpheLog.init(this);
        zh = "zh".equals(Locale.getDefault().getLanguage());
        setTitle(t("Morphe settings", "Morphe 設定"));
        initColors();

        percent = MorpheSettings.fontScalePercent(this);

        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        // Starting padding: the insets listener below does not always fire, and the content must never touch the screen edge.
        root.setPadding(dp(16), dp(12), dp(16), dp(32));

        root.addView(header());

        root.addView(sectionLabel(t("Appearance", "外觀")));
        root.addView(fontCard());

        LinearLayout downloads = card();
        addToggle(downloads, MorpheSettings.VIDEO_DOWNLOAD, SettingsIcons.DOWNLOAD,
                t("Download videos", "下載影片"),
                t("Shows a download button on playing videos and reels. Saved to Movies/Facebook Lite.",
                        "播放影片或 Reels 時顯示下載按鈕，儲存至 Movies/Facebook Lite。"));
        qualityRow = addToggle(downloads, MorpheSettings.ASK_DOWNLOAD_QUALITY, SettingsIcons.HD,
                t("Choose quality", "選擇畫質"),
                t("Asks for the quality (HD, SD...) on each download. Off: always saves the highest quality.",
                        "每次下載詢問畫質（HD、SD...）；關閉則預設儲存最高畫質。"));
        if (qualityRow != null && !MorpheSettings.isEnabled(this, MorpheSettings.VIDEO_DOWNLOAD)
                && PatchedFeatures.allowed(MorpheSettings.VIDEO_DOWNLOAD)) {
            qualityRow.setAlpha(0.5f);
            qualityRow.setEnabled(false);
        }
        addSection(root, t("Downloads", "下載"), downloads);

        LinearLayout playback = card();
        addToggle(playback, MorpheSettings.AUTO_NEXT_REEL, SettingsIcons.SKIP_NEXT,
                t("Auto next reel", "自動播放下一則 Reel"),
                t("Moves on to the next reel when one ends, instead of playing it again.",
                        "Reel 播畢後自動切換下一則，而非重複播放。"));
        addToggle(playback, MorpheSettings.SHORT_VIDEO_CONTROLS, SettingsIcons.FAST_FORWARD,
                t("Seek bar for short videos", "短片進度條"),
                t("Shows a seek bar and back/forward 10 second buttons on reels and videos under a minute, when the app's own controls are hidden.",
                        "當原生控制列隱藏時，為 Reels 與 1 分鐘內短片顯示進度條與快轉／倒轉 10 秒按鈕。"));
        addToggle(playback, MorpheSettings.DOUBLE_TAP_SEEK, SettingsIcons.TOUCH_APP,
                t("Double tap to seek", "雙擊快轉／倒轉"),
                t("Double tap the left or right side to go back or forward 10 seconds. The middle is left to the app.",
                        "雙擊畫面左側或右側倒轉／快轉 10 秒，中央維持原 App 操作。"));
        addToggle(playback, MorpheSettings.HIDE_OVER_COMMENTS, SettingsIcons.VISIBILITY_OFF,
                t("Hide buttons over comments", "開啟留言時隱藏按鈕"),
                t("Hides the download button and seek bar while comments or a menu cover the video. Turn off if they vanish by mistake.",
                        "當留言或選單覆蓋影片時隱藏下載按鈕與進度條；若誤判消失可關閉。"));
        addSection(root, t("Video player", "影片播放器"), playback);

        LinearLayout ads = card();
        addToggle(ads, MorpheSettings.REELS_HIDE_ADS, SettingsIcons.MOVIE,
                t("Remove sponsored reels", "移除贊助 Reels"),
                t("Collapses sponsored reels as they load, so a swipe lands on the next real reel. Applies to reels loaded after the Reels tab is opened.",
                        "載入時自動收合贊助 Reels，滑動直接跳至下一則一般 Reel。"));
        addToggle(ads, MorpheSettings.STORIES_HIDE_ADS, SettingsIcons.BLOCK,
                t("Skip sponsored stories", "略過贊助限時動態"),
                t("Moves past sponsored stories automatically. No download button shows on them.",
                        "自動略過贊助限時動態，且不顯示下載按鈕。"));
        addToggle(ads, MorpheSettings.HIDE_SUGGESTED_POSTS, SettingsIcons.VISIBILITY_OFF,
                t("Hide suggested posts", "隱藏推薦貼文"),
                t("Hides \"Suggested for you\" / Follow posts in the feed.",
                        "隱藏動態消息中的「為你推薦」與未追蹤的推薦貼文。"));
        addToggle(ads, MorpheSettings.HIDE_FEED_STORIES, SettingsIcons.VIEW_CAROUSEL,
                t("Hide Stories tray in feed", "隱藏動態消息限時動態列"),
                t("Hides the horizontal Stories tray at the top of the news feed.",
                        "隱藏動態消息頂部的限時動態橫列。"));
        addToggle(ads, MorpheSettings.HIDE_FEED_REELS, SettingsIcons.MOVIE,
                t("Hide Reels in feed", "隱藏動態消息 Reels"),
                t("Hides embedded Reels videos and Reels shelves in the news feed.",
                        "隱藏動態消息中內嵌的 Reels 影片與 Reels 推薦區塊。"));
        addSection(root, t("Ads & feed", "廣告與動態"), ads);

        LinearLayout profiles = card();
        addToggle(profiles, MorpheSettings.PROFILE_WHEN_NO_REELS, SettingsIcons.PERSON,
                t("Open profile when no reels", "無 Reels 時開啟個人檔案"),
                t("When a creator's Reels page says \"No reels yet\", jumps to their main profile (like 3 dot menu > View main profile).",
                        "當創作者 Reels 頁面顯示「尚無 Reels」時，自動跳轉至其主要個人檔案。"));
        addToggle(profiles, MorpheSettings.PROFILE_ALWAYS, SettingsIcons.ACCOUNT_CIRCLE,
                t("Skip creator's Reels page", "略過創作者 Reels 頁面"),
                t("Tapping a creator's name in a reel opens their main profile, even when their Reels page has reels.",
                        "在 Reel 點擊創作者名稱時直接開啟主要個人檔案，即使其頁面有 Reels。"));
        addSection(root, t("Creator profiles", "創作者檔案"), profiles);

        LinearLayout debug = card();
        addToggle(debug, MorpheSettings.DEBUG_LOG, SettingsIcons.BUG_REPORT,
                t("Debug logging", "除錯日誌"),
                t("Writes a log file for bug reports. The log holds on-screen text, so keep it off unless needed.",
                        "寫入除錯日誌供回報問題；因含畫面文字，平時建議關閉。"));
        debugOptions = debugOptions();
        debugOptions.setVisibility(MorpheSettings.isEnabled(this, MorpheSettings.DEBUG_LOG) ? View.VISIBLE : View.GONE);
        debug.addView(debugOptions);
        debug.addView(divider());
        debug.addView(logButtons());
        root.addView(sectionLabel(t("Troubleshooting", "疑難排解")));
        root.addView(debug);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(root);
        final int side = dp(16);
        // The app targets a recent SDK, so the window is edge to edge: keep the content clear of the system bars.
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            root.setPadding(side + insets.getSystemWindowInsetLeft(), dp(12) + insets.getSystemWindowInsetTop(),
                    side + insets.getSystemWindowInsetRight(), dp(32) + insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        setContentView(scroll);
        scroll.requestApplyInsets();
        applySystemBars();
        update();
    }

    private String t(String en, String zhText) {
        return zh ? zhText : en;
    }

    private void initColors() {
        if (night) {
            bg = 0xFF101318;
            surface = 0xFF1A1F27;
            stroke = 0xFF2B323D;
            divider = 0xFF262C36;
            textPrimary = 0xFFE9ECF2;
            textSecondary = 0xFF9BA4B3;
            accent = 0xFF8AB4FF;
            accentTint = 0xFF24324F;
            onAccent = 0xFF0A1B3D;
            trackOff = 0xFF1A1F27;
            thumbOff = 0xFF8791A1;
            thumbOn = 0xFF0A1B3D;
        } else {
            bg = 0xFFF3F5F9;
            surface = 0xFFFFFFFF;
            stroke = 0xFFE1E5ED;
            divider = 0xFFEDF0F5;
            textPrimary = 0xFF1A1E26;
            textSecondary = 0xFF5E6676;
            accent = 0xFF1A6CF0;
            accentTint = 0xFFE7EFFE;
            onAccent = 0xFFFFFFFF;
            trackOff = 0xFFF0F2F7;
            thumbOff = 0xFF7C8596;
            thumbOn = 0xFFFFFFFF;
        }
        ripple = (accent & 0x00FFFFFF) | 0x26000000;
    }

    private void applySystemBars() {
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        if (!night) {
            View decor = getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (Build.VERSION.SDK_INT >= 23) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            decor.setSystemUiVisibility(flags);
        }
    }

    // ---- Sections and cards ----

    private LinearLayout header() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout back = new FrameLayout(this);
        GradientDrawable circle = rounded(surface, dp(20));
        circle.setStroke(dp(1), stroke);
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), circle, rounded(Color.BLACK, dp(20))));
        back.setClickable(true);
        back.setFocusable(true);
        back.setContentDescription(t("Back", "返回"));
        back.setOnClickListener(v -> finish());
        ImageView arrow = new ImageView(this);
        arrow.setImageDrawable(SettingsIcons.get(SettingsIcons.ARROW_BACK, textPrimary));
        back.addView(arrow, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        bar.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));

        TextView title = text(getTitle(), 22, textPrimary, true);
        title.setPadding(dp(14), 0, 0, 0);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams aboutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aboutParams.setMargins(0, dp(16), 0, 0);
        header.addView(aboutCard(), aboutParams);

        LinearLayout note = new LinearLayout(this);
        note.setOrientation(LinearLayout.HORIZONTAL);
        note.setGravity(Gravity.CENTER_VERTICAL);
        note.setPadding(dp(12), dp(10), dp(14), dp(10));
        note.setBackground(rounded(accentTint, dp(14)));
        ImageView info = new ImageView(this);
        info.setImageDrawable(SettingsIcons.get(SettingsIcons.INFO, accent));
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(dp(18), dp(18));
        infoParams.setMargins(0, 0, dp(10), 0);
        note.addView(info, infoParams);
        note.addView(text(t("Changes apply right away, except font settings.",
                "設定多數會立即生效（字型相關設定需重啟）。"), 13, textPrimary, false));
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteParams.setMargins(0, dp(12), 0, 0);
        header.addView(note, noteParams);
        return header;
    }

    /** Version of the patches (set by the patch when the app was built). */
    private LinearLayout aboutCard() {
        LinearLayout card = card();

        LinearLayout versionRow = new LinearLayout(this);
        versionRow.setOrientation(LinearLayout.HORIZONTAL);
        versionRow.setGravity(Gravity.CENTER_VERTICAL);
        versionRow.setPadding(dp(16), dp(14), dp(16), dp(14));
        versionRow.addView(iconTile(SettingsIcons.EXTENSION));
        versionRow.addView(textColumn(t("Morphe patches", "Morphe 補釘"), t("Custom build", "自訂版")));
        String version = MorpheSettings.patchVersionLabel();
        if (!version.isEmpty()) {
            TextView pill = text(version, 13, accent, true);
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(dp(12), dp(5), dp(12), dp(5));
            pill.setBackground(rounded(accentTint, dp(14)));
            versionRow.addView(pill);
        }
        card.addView(versionRow);
        return card;
    }

    private TextView sectionLabel(String label) {
        TextView view = text(label.toUpperCase(Locale.getDefault()), 12, accent, true);
        view.setLetterSpacing(0.08f);
        view.setPadding(dp(4), dp(24), 0, dp(8));
        return view;
    }

    private void addSection(LinearLayout root, String label, LinearLayout card) {
        // A section whose patches were not selected has no rows, so it is left out entirely.
        if (card.getChildCount() == 0) return;
        root.addView(sectionLabel(label));
        root.addView(card);
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(surface);
        shape.setCornerRadius(dp(20));
        shape.setStroke(dp(1), stroke);
        card.setBackground(shape);
        card.setClipToOutline(true);
        card.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        return card;
    }

    private View divider() {
        View line = new View(this);
        line.setBackgroundColor(divider);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        params.setMargins(dp(70), 0, dp(16), 0);
        line.setLayoutParams(params);
        return line;
    }

    // ---- Font size ----

    private LinearLayout fontCard() {
        LinearLayout card = card();

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(16), dp(16), dp(16), dp(4));
        top.addView(iconTile(SettingsIcons.FORMAT_SIZE));
        top.addView(textColumn(t("Font size", "字體大小"),
                t("Scales Facebook Lite's text relative to the system font size. The app lays itself out for it on restart.",
                        "依系統字體比例縮放 Facebook Lite 文字大小，需重新啟動 App 套用版面。")));
        value = text("", 13, accent, true);
        value.setGravity(Gravity.CENTER);
        value.setPadding(dp(12), dp(5), dp(12), dp(5));
        value.setBackground(rounded(accentTint, dp(14)));
        top.addView(value);
        card.addView(top);

        LinearLayout sliderBox = new LinearLayout(this);
        sliderBox.setOrientation(LinearLayout.VERTICAL);
        sliderBox.setPadding(dp(8), dp(4), dp(8), 0);

        final Slider slider = new Slider(this,
                (MorpheSettings.MAX_PERCENT - MorpheSettings.MIN_PERCENT) / MorpheSettings.STEP_PERCENT,
                (percent - MorpheSettings.MIN_PERCENT) / MorpheSettings.STEP_PERCENT);
        slider.setListener(progress -> {
            percent = MorpheSettings.MIN_PERCENT + progress * MorpheSettings.STEP_PERCENT;
            update();
        });
        sliderBox.addView(slider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout ends = new LinearLayout(this);
        ends.setOrientation(LinearLayout.HORIZONTAL);
        ends.setPadding(dp(8), 0, dp(8), 0);
        TextView min = text(MorpheSettings.MIN_PERCENT + "%", 12, textSecondary, false);
        TextView max = text(MorpheSettings.MAX_PERCENT + "%", 12, textSecondary, false);
        max.setGravity(Gravity.END);
        ends.addView(min, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ends.addView(max, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sliderBox.addView(ends);
        card.addView(sliderBox);

        LinearLayout previewBox = new LinearLayout(this);
        previewBox.setOrientation(LinearLayout.VERTICAL);
        previewBox.setPadding(dp(16), dp(12), dp(16), dp(14));
        previewBox.setBackground(rounded(bg, dp(14)));
        TextView previewLabel = text(t("Preview", "預覽"), 12, textSecondary, true);
        previewLabel.setPadding(0, 0, 0, dp(4));
        previewBox.addView(previewLabel);
        preview = text(t("Feed text will look like this.", "動態時報文字將呈現如下效果。"), 16, textPrimary, false);
        previewBox.addView(preview);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewParams.setMargins(dp(16), dp(12), dp(16), 0);
        card.addView(previewBox, previewParams);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(dp(16), dp(14), dp(16), dp(16));
        View reset = button(t("Default", "預設"), null, false);
        reset.setOnClickListener(v -> slider.setProgress(
                (MorpheSettings.DEFAULT_PERCENT - MorpheSettings.MIN_PERCENT) / MorpheSettings.STEP_PERCENT));
        View apply = button(t("Apply and restart", "套用並重啟"), SettingsIcons.REFRESH, true);
        apply.setOnClickListener(v -> applyAndRestart());
        buttons.addView(reset, buttonParams(0));
        buttons.addView(apply, buttonParams(dp(8)));
        card.addView(buttons);
        addToggle(card, MorpheSettings.USE_SYSTEM_FONT, SettingsIcons.FORMAT_SIZE,
                t("Use system font (restart)", "使用系統字型（需重啟）"),
                t("Blocks downloaded Meta fonts so the app uses your device's system font.",
                        "阻擋下載 Meta 字型並改用系統字型，需重新啟動 App 生效。"));
        return card;
    }

    // ---- Log options ----

    private LinearLayout debugOptions() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        addToggle(box, MorpheSettings.DEBUG_ADS, SettingsIcons.BLOCK,
                t("Ads and sponsored items", "廣告與贊助項目"),
                t("How Facebook loads ads in the feed, Reels and Marketplace, and what was hidden.",
                        "記錄動態消息、Reels 與 Marketplace 的廣告載入及過濾結果。"));
        addToggle(box, MorpheSettings.DEBUG_VIEWS, SettingsIcons.VIEW_CAROUSEL,
                t("Views and layout", "檢視與版面"),
                t("Every view of the current reel or video with its size and position. Use it for button placement bugs.",
                        "記錄目前影片或 Reel 的各個 View 尺寸與位置，用於排查按鈕錯位。"));
        addToggle(box, MorpheSettings.DEBUG_PLAYER, SettingsIcons.FAST_FORWARD,
                t("Player buttons", "播放器按鈕"),
                t("Seek bar, double tap, speaker button, and when buttons hide over comments.",
                        "記錄進度條、雙擊快轉、音量按鈕及留言覆蓋時的隱藏狀態。"));
        addToggle(box, MorpheSettings.DEBUG_VIDEO, SettingsIcons.DOWNLOAD,
                t("Videos and downloads", "影片與下載"),
                t("Where video files come from, quality options and downloads.",
                        "記錄影片來源、畫質選項與下載過程。"));
        addToggle(box, MorpheSettings.DEBUG_STORIES, SettingsIcons.PERSON,
                t("Stories and profiles", "限時動態與個人檔案"),
                t("Story headers and ads, and the creator profile redirect.",
                        "記錄限時動態標題、廣告及創作者個人檔案跳轉。"));
        addToggle(box, MorpheSettings.DEBUG_APP, SettingsIcons.INFO,
                t("Screens and app", "畫面與應用程式"),
                t("Which screen is open, clone install, and your switches at the start of each session.",
                        "記錄目前開啟的畫面、分身安裝及每次啟動時的開關狀態。"));
        box.addView(divider(), 0);
        return box;
    }

    private void showDebugOptions(boolean visible) {
        if (debugOptions == null) return;
        debugOptions.animate().cancel();
        if (visible) {
            debugOptions.setAlpha(0f);
            debugOptions.setVisibility(View.VISIBLE);
            debugOptions.animate().alpha(1f).setDuration(150).start();
        } else {
            debugOptions.setVisibility(View.GONE);
        }
    }

    // ---- Log buttons ----

    private LinearLayout logButtons() {
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(dp(16), dp(12), dp(16), dp(14));
        View save = button(t("Save to Downloads", "儲存至 Downloads"), SettingsIcons.DESCRIPTION, false);
        save.setOnClickListener(v -> saveLog());
        View clear = button(t("Clear log", "清除日誌"), SettingsIcons.DELETE, false);
        clear.setOnClickListener(v -> {
            MorpheLog.clear(this);
            Toast.makeText(this, t("Log cleared", "已清除日誌"), Toast.LENGTH_SHORT).show();
        });
        buttons.addView(save, buttonParams(0));
        buttons.addView(clear, buttonParams(dp(8)));
        return buttons;
    }

    // ---- Toggle rows ----

    /** Adds a switch row when its patch is in the app. Returns the row, or null when it was left out. */
    private View addToggle(LinearLayout card, final String key, String icon, String title, String summary) {
        if (!PatchedFeatures.allowed(key)) return null;
        if (card.getChildCount() > 0) card.addView(divider());

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        row.setBackground(ripple(0, 0));
        row.setClickable(true);
        row.setFocusable(true);

        row.addView(iconTile(icon));
        row.addView(textColumn(title, summary));
        final Toggle toggle = new Toggle(this, MorpheSettings.isEnabled(this, key));
        row.addView(toggle, new LinearLayout.LayoutParams(dp(52), dp(32)));

        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(toggle.isChecked());
            }
        });
        row.setOnClickListener(v -> {
            boolean checked = !toggle.isChecked();
            toggle.setChecked(checked, true);
            MorpheSettings.preferences(this).edit().putBoolean(key, checked).apply();
            if (MorpheSettings.VIDEO_DOWNLOAD.equals(key) && qualityRow != null) {
                qualityRow.setEnabled(checked);
                qualityRow.animate().alpha(checked ? 1f : 0.5f).setDuration(150).start();
            }
            if (MorpheSettings.DEBUG_LOG.equals(key)) showDebugOptions(checked);
        });
        card.addView(row);
        return row;
    }

    private View iconTile(String icon) {
        FrameLayout tile = new FrameLayout(this);
        tile.setBackground(rounded(accentTint, dp(12)));
        ImageView image = new ImageView(this);
        image.setImageDrawable(SettingsIcons.get(icon, accent));
        tile.addView(image, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(40), dp(40));
        params.setMargins(0, 0, dp(14), 0);
        tile.setLayoutParams(params);
        return tile;
    }

    private LinearLayout textColumn(String title, String summary) {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(text(title, 16, textPrimary, true));
        TextView description = text(summary, 13, textSecondary, false);
        description.setLineSpacing(0, 1.12f);
        description.setPadding(0, dp(2), 0, 0);
        column.addView(description);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(0, 0, dp(12), 0);
        column.setLayoutParams(params);
        return column;
    }

    // ---- Views and drawables ----

    private LinearLayout.LayoutParams buttonParams(int marginStart) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        params.setMargins(marginStart, 0, 0, 0);
        return params;
    }

    /** Compact pill button: the icon and the label sit together in the middle. */
    private View button(String label, String icon, boolean filled) {
        LinearLayout button = new LinearLayout(this);
        button.setOrientation(LinearLayout.HORIZONTAL);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(icon != null ? 12 : 16), 0, dp(16), 0);
        button.setClickable(true);
        button.setFocusable(true);
        int color = filled ? ((onAccent & 0x00FFFFFF) | 0x33000000) : ripple;
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(color),
                rounded(filled ? accent : accentTint, dp(18)), rounded(Color.BLACK, dp(18))));
        int content = filled ? onAccent : accent;
        if (icon != null) {
            ImageView image = new ImageView(this);
            image.setImageDrawable(SettingsIcons.get(icon, content));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(16), dp(16));
            params.setMargins(0, 0, dp(6), 0);
            button.addView(image, params);
        }
        TextView labelView = text(label, 13, content, true);
        labelView.setGravity(Gravity.CENTER);
        button.addView(labelView);
        return button;
    }

    /** Ripple for a row or round button. A radius of 0 gives a plain rectangle. */
    private Drawable ripple(int fill, int radius) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.BLACK);
        mask.setCornerRadius(radius);
        return new RippleDrawable(ColorStateList.valueOf(ripple), fill == 0 ? null : new ColorDrawable(fill), mask);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private TextView text(CharSequence content, int sp, int color, boolean medium) {
        TextView view = new TextView(this);
        view.setText(content);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (medium) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    private interface SliderListener {
        void onChanged(int progress);
    }

    /** Slider drawn by hand: a thick track and a clear round thumb, the same on every device. */
    private final class Slider extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int max;
        private int progress;
        private SliderListener listener;

        Slider(Context context, int max, int progress) {
            super(context);
            this.max = max;
            this.progress = progress;
        }

        void setListener(SliderListener listener) {
            this.listener = listener;
        }

        void setProgress(int value) {
            value = Math.max(0, Math.min(max, value));
            if (value == progress) return;
            progress = value;
            invalidate();
            if (listener != null) listener.onChanged(progress);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            setMeasuredDimension(resolveSize(dp(200), widthSpec), dp(36));
        }

        private float left() {
            return dp(12);
        }

        private float right() {
            return getWidth() - dp(12);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cy = getHeight() / 2f;
            float half = dp(3);
            float x = left() + (right() - left()) * progress / max;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(night ? 0xFF3A4352 : 0xFFD9DFEA);
            canvas.drawRoundRect(left(), cy - half, right(), cy + half, half, half, paint);
            paint.setColor(accent);
            canvas.drawRoundRect(left(), cy - half, x, cy + half, half, half, paint);
            paint.setColor(surface);
            canvas.drawCircle(x, cy, dp(11), paint);
            paint.setColor(accent);
            canvas.drawCircle(x, cy, dp(8), paint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    // fall through
                case MotionEvent.ACTION_MOVE:
                    float fraction = (event.getX() - left()) / (right() - left());
                    setProgress(Math.round(Math.max(0f, Math.min(1f, fraction)) * max));
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                    return true;
                default:
                    return super.onTouchEvent(event);
            }
        }
    }

    /** Pill switch drawn by hand, so it follows the accent colour on every device. */
    private final class Toggle extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ArgbEvaluator evaluator = new ArgbEvaluator();
        private boolean checked;
        private float progress;
        private ValueAnimator animator;

        Toggle(Context context, boolean checked) {
            super(context);
            this.checked = checked;
            this.progress = checked ? 1f : 0f;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean value, boolean animate) {
            checked = value;
            if (animator != null) animator.cancel();
            float target = value ? 1f : 0f;
            if (!animate) {
                progress = target;
                invalidate();
                return;
            }
            animator = ValueAnimator.ofFloat(progress, target);
            animator.setDuration(180);
            animator.addUpdateListener(a -> {
                progress = (Float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float outline = dp(2);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor((Integer) evaluator.evaluate(progress, trackOff, accent));
            canvas.drawRoundRect(0, 0, w, h, h / 2, h / 2, paint);
            if (progress < 1f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(outline);
                paint.setColor(thumbOff);
                paint.setAlpha(Math.round(255 * (1f - progress)));
                canvas.drawRoundRect(outline / 2, outline / 2, w - outline / 2, h - outline / 2,
                        (h - outline) / 2, (h - outline) / 2, paint);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor((Integer) evaluator.evaluate(progress, thumbOff, thumbOn));
            float radius = dp(8) + (dp(12) - dp(8)) * progress;
            float x = h / 2 + (w - h) * progress;
            canvas.drawCircle(x, h / 2, radius, paint);
        }
    }

    private void saveLog() {
        try {
            String path = MorpheLog.saveToDownloads(this);
            Toast.makeText(this, path == null ? t("The log is empty", "日誌為空")
                    : t("Saved: ", "已儲存：") + path, Toast.LENGTH_LONG).show();
        } catch (IOException | RuntimeException e) {
            Toast.makeText(this, t("Could not save: ", "無法儲存：") + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void update() {
        value.setText(percent + "%");
        // The system font scale is already applied to sp sizes here.
        preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f * percent / 100f);
    }

    private void applyAndRestart() {
        MorpheSettings.preferences(this).edit().putInt(MorpheSettings.FONT_SCALE_PERCENT, percent).commit();
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch != null && launch.getComponent() != null) {
            startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        }
        // The font scale is read once at startup, so the process has to restart.
        Runtime.getRuntime().exit(0);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
