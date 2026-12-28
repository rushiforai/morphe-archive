package app.ayufa.extension.twitch;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Custom original settings screen for Ayufa Twitch patches.
 * Features a dark obsidian/neon-violet card UI, live /health status & latency telemetry,
 * server URL editor, choice pickers, and instant multi-language switching.
 */
@SuppressWarnings("unused")
public final class TwitchSettingsUi {

    private static final int BG_CANVAS = 0xFF0A0C12;
    private static final int BG_CARD = 0xFF141826;
    private static final int BG_CARD_ELEVATED = 0xFF1B2033;
    private static final int BG_HERO_START = 0xFF281456;
    private static final int BG_HERO_END = 0xFF131729;
    private static final int BORDER_SUBTLE = 0xFF262C44;
    private static final int BORDER_ACCENT = 0xFF5B32B4;
    private static final int ACCENT_VIOLET = 0xFF9146FF;
    private static final int ACCENT_VIOLET_SOFT = 0x339146FF;
    private static final int TEXT_PRIMARY = 0xFFF4F6FB;
    private static final int TEXT_SECONDARY = 0xFF9AA3BC;
    private static final int TEXT_MUTED = 0xFF6B738C;
    private static final int DIVIDER = 0xFF21263B;

    private static final int COLOR_ACTIVE = 0xFF22D3A6;
    private static final int COLOR_CHECKING = 0xFFA78BFA;
    private static final int COLOR_WARN = 0xFFF59E0B;
    private static final int COLOR_ERROR = 0xFFF43F5E;
    private static final int COLOR_PAUSED = 0xFF64748B;

    private TwitchSettingsUi() {
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        TwitchSettings.init(activity);
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    final Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    final FrameLayout container = new FrameLayout(activity);
                    container.setBackgroundColor(BG_CANVAS);
                    dialog.setContentView(container);

                    Window window = dialog.getWindow();
                    if (window != null) {
                        window.setLayout(
                                WindowManager.LayoutParams.MATCH_PARENT,
                                WindowManager.LayoutParams.MATCH_PARENT
                        );
                        window.setBackgroundDrawable(new ColorDrawable(BG_CANVAS));
                        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                        window.setStatusBarColor(BG_CANVAS);
                        window.setNavigationBarColor(BG_CANVAS);
                    }

                    renderInto(activity, dialog, container);
                    dialog.show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void renderInto(final Activity activity, final Dialog dialog, final FrameLayout container) {
        container.removeAllViews();
        final Context ctx = activity;

        final LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG_CANVAS);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    v.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
                    return insets;
                }
            });
        }

        // Top Bar
        LinearLayout topBar = new LinearLayout(ctx);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 12));

        TextView backBtn = new TextView(ctx);
        backBtn.setText("←");
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        backBtn.setTextColor(TEXT_PRIMARY);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setBackground(pillDrawable(ctx, BG_CARD_ELEVATED, BORDER_SUBTLE, 20));
        backBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        topBar.addView(backBtn);

        LinearLayout titleBox = new LinearLayout(ctx);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(dp(ctx, 12), 0, dp(ctx, 8), 0);

        LinearLayout titleRow = new LinearLayout(ctx);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(ctx);
        titleView.setText(TwitchI18n.t(TwitchI18n.HEADER_TITLE));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(TEXT_PRIMARY);
        titleView.setLetterSpacing(0.06f);
        titleRow.addView(titleView);

        TextView badge = new TextView(ctx);
        badge.setText("v2.0");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(0xFFE9D5FF);
        badge.setBackground(pillDrawable(ctx, ACCENT_VIOLET_SOFT, ACCENT_VIOLET, 8));
        badge.setPadding(dp(ctx, 7), dp(ctx, 2), dp(ctx, 7), dp(ctx, 2));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.leftMargin = dp(ctx, 8);
        titleRow.addView(badge, badgeLp);
        titleBox.addView(titleRow);

        TextView subtitleView = new TextView(ctx);
        subtitleView.setText(TwitchI18n.t(TwitchI18n.HEADER_SUBTITLE));
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitleView.setTextColor(TEXT_SECONDARY);
        titleBox.addView(subtitleView);

        topBar.addView(titleBox, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(topBar);

        // Scrollable Body
        ScrollView scroll = new ScrollView(ctx);
        scroll.setFillViewport(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(ctx, 16), dp(ctx, 4), dp(ctx, 16), dp(ctx, 28));

        // 1. Hero Live Status Card
        final StatusViews statusViews = new StatusViews();
        body.addView(buildHeroStatusCard(ctx, statusViews));

        // 2. Turbo Playlist Proxy
        body.addView(sectionHeader(ctx, TwitchI18n.t(TwitchI18n.SEC_TURBO_PROXY)));
        LinearLayout proxyCard = cardContainer(ctx);
        proxyCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_PROXY_ENABLED),
                TwitchI18n.t(TwitchI18n.OPT_PROXY_ENABLED_DESC), TwitchSettings.isProxyEnabled(),
                new SwitchListener() {
                    @Override
                    public void onChanged(boolean checked) {
                        TwitchSettings.setEnabled(TwitchSettings.KEY_PROXY_ENABLED, checked);
                        if (checked) {
                            TwitchTurboProxy.checkHealthAsync(new TwitchTurboProxy.HealthCallback() {
                                @Override
                                public void onResult(int status, int httpCode, long latencyMs) {
                                    updateStatusViews(ctx, statusViews);
                                }
                            });
                        }
                        updateStatusViews(ctx, statusViews);
                    }
                }));
        proxyCard.addView(cardDivider(ctx));
        proxyCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_AUTO_FALLBACK),
                TwitchI18n.t(TwitchI18n.OPT_AUTO_FALLBACK_DESC), TwitchSettings.isAutoFallbackEnabled(),
                new SwitchListener() {
                    @Override
                    public void onChanged(boolean checked) {
                        TwitchSettings.setEnabled(TwitchSettings.KEY_AUTO_FALLBACK, checked);
                        TwitchTurboProxy.checkHealthAsync(new TwitchTurboProxy.HealthCallback() {
                            @Override
                            public void onResult(int status, int httpCode, long latencyMs) {
                                updateStatusViews(ctx, statusViews);
                            }
                        });
                        updateStatusViews(ctx, statusViews);
                    }
                }));
        proxyCard.addView(cardDivider(ctx));
        proxyCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_AD_SWITCH),
                TwitchI18n.t(TwitchI18n.OPT_AD_SWITCH_DESC), TwitchSettings.isAdSwitchEnabled(),
                new SwitchListener() {
                    @Override
                    public void onChanged(boolean checked) {
                        TwitchSettings.setEnabled(TwitchSettings.KEY_AD_SWITCH, checked);
                        updateStatusViews(ctx, statusViews);
                    }
                }));
        proxyCard.addView(cardDivider(ctx));
        final TextView[] serverValueHolder = new TextView[1];
        proxyCard.addView(actionRow(ctx, TwitchI18n.t(TwitchI18n.OPT_SERVER_URL),
                TwitchI18n.t(TwitchI18n.OPT_SERVER_URL_DESC), serverDisplay(),
                serverValueHolder, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showServerUrlDialog(activity, new Runnable() {
                            @Override
                            public void run() {
                                if (serverValueHolder[0] != null) {
                                    serverValueHolder[0].setText(serverDisplay());
                                }
                                updateStatusViews(ctx, statusViews);
                                TwitchTurboProxy.checkHealthAsync(new TwitchTurboProxy.HealthCallback() {
                                    @Override
                                    public void onResult(int status, int httpCode, long latencyMs) {
                                        updateStatusViews(ctx, statusViews);
                                    }
                                });
                            }
                        });
                    }
                }));
        body.addView(proxyCard);

        // 3. Extra Ad Blocking
        body.addView(sectionHeader(ctx, TwitchI18n.t(TwitchI18n.SEC_EXTRA_BLOCKING)));
        LinearLayout extraCard = cardContainer(ctx);
        extraCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_DISPLAY_ADS),
                TwitchI18n.t(TwitchI18n.OPT_DISPLAY_ADS_DESC), TwitchSettings.isBlockDisplayAdsEnabled(),
                prefToggle(TwitchSettings.KEY_BLOCK_DISPLAY_ADS)));
        extraCard.addView(cardDivider(ctx));
        extraCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_CLIENT_ADS),
                TwitchI18n.t(TwitchI18n.OPT_CLIENT_ADS_DESC), TwitchSettings.isBlockClientAdsEnabled(),
                prefToggle(TwitchSettings.KEY_BLOCK_CLIENT_ADS)));
        body.addView(extraCard);

        // 4. Chat & Rewards
        body.addView(sectionHeader(ctx, TwitchI18n.t(TwitchI18n.SEC_CHAT_REWARDS)));
        LinearLayout chatCard = cardContainer(ctx);
        chatCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_AUTO_CLAIM),
                TwitchI18n.t(TwitchI18n.OPT_AUTO_CLAIM_DESC), TwitchSettings.isAutoClaimPointsEnabled(),
                prefToggle(TwitchSettings.KEY_AUTO_CLAIM_POINTS)));
        chatCard.addView(cardDivider(ctx));
        chatCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_AUTO_CLAIM_DROPS),
                TwitchI18n.t(TwitchI18n.OPT_AUTO_CLAIM_DROPS_DESC), TwitchSettings.isAutoClaimDropsEnabled(),
                prefToggle(TwitchSettings.KEY_AUTO_CLAIM_DROPS)));
        chatCard.addView(cardDivider(ctx));
        chatCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_SHOW_DELETED),
                TwitchI18n.t(TwitchI18n.OPT_SHOW_DELETED_DESC), TwitchSettings.isShowDeletedMessagesEnabled(),
                prefToggle(TwitchSettings.KEY_SHOW_DELETED_MESSAGES)));
        chatCard.addView(cardDivider(ctx));
        chatCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_IGNORE_CLEARS),
                TwitchI18n.t(TwitchI18n.OPT_IGNORE_CLEARS_DESC), TwitchSettings.isIgnoreChatClearsEnabled(),
                prefToggle(TwitchSettings.KEY_IGNORE_CHAT_CLEARS)));
        chatCard.addView(cardDivider(ctx));
        chatCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_CHAT_TIMESTAMPS),
                TwitchI18n.t(TwitchI18n.OPT_CHAT_TIMESTAMPS_DESC), TwitchSettings.isChatTimestampsEnabled(),
                prefToggle(TwitchSettings.KEY_CHAT_TIMESTAMPS)));
        body.addView(chatCard);

        // 5. Playback & Navigation
        body.addView(sectionHeader(ctx, TwitchI18n.t(TwitchI18n.SEC_PLAYBACK_NAV)));
        LinearLayout navCard = cardContainer(ctx);
        final String[] bgValues = {"0", "1", "2"};
        final String[] bgLabels = {
                TwitchI18n.t(TwitchI18n.BG_AUDIO_NEVER),
                TwitchI18n.t(TwitchI18n.BG_AUDIO_ALWAYS),
                TwitchI18n.t(TwitchI18n.BG_AUDIO_HEADPHONES)
        };
        final TextView[] bgValueHolder = new TextView[1];
        navCard.addView(actionRow(ctx, TwitchI18n.t(TwitchI18n.OPT_BG_AUDIO),
                TwitchI18n.t(TwitchI18n.OPT_BG_AUDIO_DESC),
                labelFor(bgValues, bgLabels, TwitchSettings.getBackgroundAudioMode()),
                bgValueHolder, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showChoiceDialog(activity, TwitchI18n.t(TwitchI18n.OPT_BG_AUDIO),
                                bgValues, bgLabels, TwitchSettings.getBackgroundAudioMode(),
                                new ChoiceListener() {
                                    @Override
                                    public void onSelected(String value, String label) {
                                        TwitchSettings.setString(TwitchSettings.KEY_BACKGROUND_AUDIO, value);
                                        if (bgValueHolder[0] != null) bgValueHolder[0].setText(label);
                                    }
                                });
                    }
                }));
        navCard.addView(cardDivider(ctx));
        final String[] tabValues = {"0", "1", "2", "3"};
        final String[] tabLabels = {
                TwitchI18n.t(TwitchI18n.TAB_HOME),
                TwitchI18n.t(TwitchI18n.TAB_BROWSE),
                TwitchI18n.t(TwitchI18n.TAB_FOLLOWING),
                TwitchI18n.t(TwitchI18n.TAB_ACTIVITY)
        };
        final TextView[] tabValueHolder = new TextView[1];
        navCard.addView(actionRow(ctx, TwitchI18n.t(TwitchI18n.OPT_STARTUP_TAB),
                TwitchI18n.t(TwitchI18n.OPT_STARTUP_TAB_DESC),
                labelFor(tabValues, tabLabels, TwitchSettings.getStartupTabMode()),
                tabValueHolder, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showChoiceDialog(activity, TwitchI18n.t(TwitchI18n.OPT_STARTUP_TAB),
                                tabValues, tabLabels, TwitchSettings.getStartupTabMode(),
                                new ChoiceListener() {
                                    @Override
                                    public void onSelected(String value, String label) {
                                        TwitchSettings.setString(TwitchSettings.KEY_STARTUP_TAB, value);
                                        if (tabValueHolder[0] != null) tabValueHolder[0].setText(label);
                                    }
                                });
                    }
                }));
        navCard.addView(cardDivider(ctx));
        navCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_NATIVE_PLAYER),
                TwitchI18n.t(TwitchI18n.OPT_NATIVE_PLAYER_DESC), TwitchSettings.isNativePlayerEnabled(),
                prefToggle(TwitchSettings.KEY_NATIVE_PLAYER)));
        navCard.addView(cardDivider(ctx));
        navCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_HOLD_2X_SPEED),
                TwitchI18n.t(TwitchI18n.OPT_HOLD_2X_SPEED_DESC), TwitchSettings.isHold2xSpeedEnabled(),
                prefToggle(TwitchSettings.KEY_HOLD_2X_SPEED)));
        body.addView(navCard);

        // 6. Stream Buttons & Overlays (per-button visibility controls)
        body.addView(sectionHeader(ctx, TwitchI18n.t(TwitchI18n.SEC_STREAM_BUTTONS)));
        LinearLayout btnCard = cardContainer(ctx);
        btnCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_RELOAD_BUTTON),
                TwitchI18n.t(TwitchI18n.OPT_RELOAD_BUTTON_DESC), TwitchSettings.isReloadButtonEnabled(),
                prefToggle(TwitchSettings.KEY_RELOAD_BUTTON)));
        btnCard.addView(cardDivider(ctx));
        btnCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_HIDE_SHARE),
                TwitchI18n.t(TwitchI18n.OPT_HIDE_SHARE_DESC), TwitchSettings.isHideShareButtonEnabled(),
                prefToggle(TwitchSettings.KEY_HIDE_SHARE_BUTTON)));
        btnCard.addView(cardDivider(ctx));
        btnCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_HIDE_CLIP),
                TwitchI18n.t(TwitchI18n.OPT_HIDE_CLIP_DESC), TwitchSettings.isHideClipButtonEnabled(),
                prefToggle(TwitchSettings.KEY_HIDE_CLIP_BUTTON)));
        btnCard.addView(cardDivider(ctx));
        btnCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_HIDE_CAST),
                TwitchI18n.t(TwitchI18n.OPT_HIDE_CAST_DESC), TwitchSettings.isHideCastButtonEnabled(),
                prefToggle(TwitchSettings.KEY_HIDE_CAST_BUTTON)));
        btnCard.addView(cardDivider(ctx));
        btnCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_HIDE_CONTENT_LABEL),
                TwitchI18n.t(TwitchI18n.OPT_HIDE_CONTENT_LABEL_DESC), TwitchSettings.isHideContentLabelEnabled(),
                prefToggle(TwitchSettings.KEY_HIDE_CONTENT_LABEL)));
        btnCard.addView(cardDivider(ctx));
        btnCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_HIDE_PROMOTIONS),
                TwitchI18n.t(TwitchI18n.OPT_HIDE_PROMOTIONS_DESC), TwitchSettings.isHidePromotionsEnabled(),
                prefToggle(TwitchSettings.KEY_HIDE_PROMOTIONS)));
        btnCard.addView(cardDivider(ctx));
        btnCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_HIDE_BITS),
                TwitchI18n.t(TwitchI18n.OPT_HIDE_BITS_DESC), TwitchSettings.isHideBitsEnabled(),
                prefToggle(TwitchSettings.KEY_HIDE_BITS)));
        btnCard.addView(cardDivider(ctx));
        btnCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_HIDE_LEADERBOARDS),
                TwitchI18n.t(TwitchI18n.OPT_HIDE_LEADERBOARDS_DESC), TwitchSettings.isHideLeaderboardsEnabled(),
                prefToggle(TwitchSettings.KEY_HIDE_LEADERBOARDS)));
        body.addView(btnCard);

        // 7. Interface & Theme
        body.addView(sectionHeader(ctx, TwitchI18n.t(TwitchI18n.SEC_INTERFACE_THEME)));
        LinearLayout uiCard = cardContainer(ctx);
        uiCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_AMOLED),
                TwitchI18n.t(TwitchI18n.OPT_AMOLED_DESC), TwitchSettings.isAmoledBlackEnabled(),
                prefToggle(TwitchSettings.KEY_AMOLED_BLACK)));
        uiCard.addView(cardDivider(ctx));
        uiCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_EXACT_COUNTS),
                TwitchI18n.t(TwitchI18n.OPT_EXACT_COUNTS_DESC), TwitchSettings.isExactCountsEnabled(),
                prefToggle(TwitchSettings.KEY_EXACT_COUNTS)));
        uiCard.addView(cardDivider(ctx));
        uiCard.addView(switchRow(ctx, TwitchI18n.t(TwitchI18n.OPT_BLOCK_UPDATES),
                TwitchI18n.t(TwitchI18n.OPT_BLOCK_UPDATES_DESC), TwitchSettings.isBlockUpdatesEnabled(),
                prefToggle(TwitchSettings.KEY_BLOCK_UPDATES)));
        body.addView(uiCard);

        // 7. Language
        body.addView(sectionHeader(ctx, TwitchI18n.t(TwitchI18n.SEC_APPEARANCE)));
        LinearLayout langCard = cardContainer(ctx);
        langCard.addView(actionRow(ctx, TwitchI18n.t(TwitchI18n.OPT_LANGUAGE),
                TwitchI18n.t(TwitchI18n.OPT_LANGUAGE_DESC), TwitchI18n.currentLanguageDisplay(),
                null, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showLanguageDialog(activity, new Runnable() {
                            @Override
                            public void run() {
                                renderInto(activity, dialog, container);
                            }
                        });
                    }
                }));
        body.addView(langCard);

        // Footer
        TextView footer = new TextView(ctx);
        footer.setText(TwitchI18n.t(TwitchI18n.FOOTER_NOTE));
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTextColor(TEXT_MUTED);
        footer.setLineSpacing(dp(ctx, 3), 1f);
        footer.setBackground(pillDrawable(ctx, 0xFF101320, BORDER_SUBTLE, 14));
        footer.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = dp(ctx, 18);
        body.addView(footer, footerLp);

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        container.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        updateStatusViews(ctx, statusViews);
        if (TwitchSettings.isProxyEnabled()) {
            TwitchTurboProxy.checkHealthAsync(new TwitchTurboProxy.HealthCallback() {
                @Override
                public void onResult(int status, int httpCode, long latencyMs) {
                    updateStatusViews(ctx, statusViews);
                }
            });
        }
    }

    private static SwitchListener prefToggle(final String key) {
        return new SwitchListener() {
            @Override
            public void onChanged(boolean checked) {
                TwitchSettings.setEnabled(key, checked);
            }
        };
    }

    private static String labelFor(String[] values, String[] labels, String current) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(current)) return labels[i];
        }
        return labels[0];
    }

    private static final class StatusViews {
        View dot;
        TextView statusBadge;
        TextView hostLabel;
        TextView routeDetail;
        TextView latencyValue;
        TextView redirectedValue;
        TextView fallbackValue;
    }

    private static View buildHeroStatusCard(final Context ctx, final StatusViews views) {
        LinearLayout hero = new LinearLayout(ctx);
        hero.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{BG_HERO_START, BG_HERO_END}
        );
        bg.setCornerRadius(dp(ctx, 20));
        bg.setStroke(dp(ctx, 1), BORDER_ACCENT);
        hero.setBackground(bg);
        hero.setPadding(dp(ctx, 18), dp(ctx, 16), dp(ctx, 18), dp(ctx, 16));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.topMargin = dp(ctx, 4);
        heroLp.bottomMargin = dp(ctx, 8);
        hero.setLayoutParams(heroLp);

        LinearLayout statusRow = new LinearLayout(ctx);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(ctx);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(ctx, 10), dp(ctx, 10));
        dotLp.rightMargin = dp(ctx, 8);
        dot.setLayoutParams(dotLp);
        views.dot = dot;
        statusRow.addView(dot);

        TextView statusText = new TextView(ctx);
        statusText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        statusText.setTypeface(Typeface.DEFAULT_BOLD);
        statusText.setLetterSpacing(0.05f);
        views.statusBadge = statusText;
        statusRow.addView(statusText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView testBtn = new TextView(ctx);
        testBtn.setText(TwitchI18n.t(TwitchI18n.BTN_TEST_CONNECTION));
        testBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        testBtn.setTypeface(Typeface.DEFAULT_BOLD);
        testBtn.setTextColor(Color.WHITE);
        testBtn.setBackground(pillDrawable(ctx, ACCENT_VIOLET, 0xFFAC72FF, 16));
        testBtn.setPadding(dp(ctx, 12), dp(ctx, 6), dp(ctx, 12), dp(ctx, 6));
        testBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TwitchTurboProxy.checkHealthAsync(new TwitchTurboProxy.HealthCallback() {
                    @Override
                    public void onResult(int status, int httpCode, long latencyMs) {
                        updateStatusViews(ctx, views);
                    }
                });
                updateStatusViews(ctx, views);
            }
        });
        statusRow.addView(testBtn);
        hero.addView(statusRow);

        TextView hostView = new TextView(ctx);
        hostView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        hostView.setTypeface(Typeface.MONOSPACE);
        hostView.setTextColor(TEXT_PRIMARY);
        hostView.setSingleLine(true);
        hostView.setEllipsize(TextUtils.TruncateAt.END);
        hostView.setPadding(0, dp(ctx, 10), 0, dp(ctx, 2));
        views.hostLabel = hostView;
        hero.addView(hostView);

        TextView routeDetailView = new TextView(ctx);
        routeDetailView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        routeDetailView.setTextColor(TEXT_SECONDARY);
        routeDetailView.setPadding(0, 0, 0, dp(ctx, 12));
        views.routeDetail = routeDetailView;
        hero.addView(routeDetailView);

        LinearLayout statsRow = new LinearLayout(ctx);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView[] latencyOut = new TextView[1];
        View latencyTile = statTile(ctx, TwitchI18n.t(TwitchI18n.STAT_LATENCY), "--", latencyOut);
        views.latencyValue = latencyOut[0];
        LinearLayout.LayoutParams leftTileLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftTileLp.rightMargin = dp(ctx, 8);
        statsRow.addView(latencyTile, leftTileLp);

        TextView[] redirectedOut = new TextView[1];
        View redirectedTile = statTile(ctx, TwitchI18n.t(TwitchI18n.STAT_REDIRECTED), "0", redirectedOut);
        views.redirectedValue = redirectedOut[0];
        LinearLayout.LayoutParams midTileLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        midTileLp.rightMargin = dp(ctx, 8);
        statsRow.addView(redirectedTile, midTileLp);

        TextView[] fallbackOut = new TextView[1];
        View fallbackTile = statTile(ctx, TwitchI18n.t(TwitchI18n.STAT_FALLBACK), "0", fallbackOut);
        views.fallbackValue = fallbackOut[0];
        statsRow.addView(fallbackTile, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        hero.addView(statsRow);
        return hero;
    }

    private static View statTile(Context ctx, String label, String initialValue, TextView[] valueOut) {
        LinearLayout tile = new LinearLayout(ctx);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setBackground(pillDrawable(ctx, 0x550A0C12, 0x44FFFFFF, 12));
        tile.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));

        TextView l = new TextView(ctx);
        l.setText(label);
        l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        l.setTextColor(TEXT_SECONDARY);
        tile.addView(l);

        TextView v = new TextView(ctx);
        v.setText(initialValue);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setTextColor(TEXT_PRIMARY);
        v.setPadding(0, dp(ctx, 2), 0, 0);
        tile.addView(v);
        valueOut[0] = v;
        return tile;
    }

    private static void updateStatusViews(Context ctx, StatusViews views) {
        if (views == null || views.dot == null) return;
        boolean enabled = TwitchSettings.isProxyEnabled();
        boolean autoFallback = TwitchSettings.isAutoFallbackEnabled();
        int status = TwitchTurboProxy.getHealthStatus();
        int route = TwitchTurboProxy.getActiveRoute();
        int ttvStatus = TwitchTurboProxy.getTtvStatus();
        String serverUrl = TwitchSettings.getServerUrl();

        boolean localSwap = TwitchSettings.isLocalAdSwap();

        int color;
        String text;
        if (!enabled) {
            color = COLOR_PAUSED;
            text = TwitchI18n.t(TwitchI18n.STATUS_PAUSED);
        } else if (route == TwitchTurboProxy.ROUTE_TTV_FALLBACK) {
            color = COLOR_WARN;
            text = TwitchI18n.t(TwitchI18n.STATUS_FALLBACK);
        } else if (route == TwitchTurboProxy.ROUTE_DIRECT) {
            color = COLOR_ERROR;
            text = TwitchI18n.t(TwitchI18n.STATUS_DIRECT);
        } else if (route == TwitchTurboProxy.ROUTE_LOCAL_AD_SWAP || localSwap) {
            color = COLOR_ACTIVE;
            text = TwitchI18n.t(TwitchI18n.STATUS_LOCAL);
        } else if (status == TwitchTurboProxy.STATUS_ACTIVE) {
            color = COLOR_ACTIVE;
            text = TwitchI18n.t(TwitchI18n.STATUS_ACTIVE);
        } else if (status == TwitchTurboProxy.STATUS_CHECKING) {
            color = COLOR_CHECKING;
            text = TwitchI18n.t(TwitchI18n.STATUS_CHECKING);
        } else if (status == TwitchTurboProxy.STATUS_UNHEALTHY) {
            color = COLOR_WARN;
            int code = TwitchTurboProxy.getLastHttpCode();
            text = TwitchI18n.t(TwitchI18n.STATUS_UNHEALTHY) + (code > 0 ? " (" + code + ")" : "");
        } else if (status == TwitchTurboProxy.STATUS_UNREACHABLE) {
            color = COLOR_ERROR;
            text = TwitchI18n.t(TwitchI18n.STATUS_UNREACHABLE);
        } else {
            color = COLOR_PAUSED;
            text = TwitchI18n.t(TwitchI18n.STATUS_UNKNOWN);
        }

        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(color);
        views.dot.setBackground(dotBg);

        views.statusBadge.setText(text);
        views.statusBadge.setTextColor(color);

        if (!enabled) {
            views.hostLabel.setText(serverDisplay());
        } else if (route == TwitchTurboProxy.ROUTE_TTV_FALLBACK) {
            String endpoint = TwitchTurboProxy.getTtvEndpoint();
            if (endpoint == null || endpoint.isEmpty()) endpoint = TwitchI18n.t(TwitchI18n.ROUTE_TTV);
            views.hostLabel.setText(endpoint);
        } else if (route == TwitchTurboProxy.ROUTE_DIRECT) {
            views.hostLabel.setText(TwitchI18n.t(TwitchI18n.ROUTE_DIRECT));
        } else if (route == TwitchTurboProxy.ROUTE_LOCAL_AD_SWAP || localSwap) {
            views.hostLabel.setText(TwitchI18n.t(TwitchI18n.ROUTE_LOCAL));
        } else {
            views.hostLabel.setText(serverUrl);
        }

        String primaryShort = primaryShortStatus();
        String ttvShort = ttvShortStatus();

        StringBuilder detail = new StringBuilder();
        detail.append(TwitchI18n.t(TwitchI18n.LBL_PRIMARY)).append(": ").append(primaryShort);
        detail.append(" · ").append(TwitchI18n.t(TwitchI18n.LBL_TTV)).append(": ").append(ttvShort);
        String channel = TwitchTurboProxy.getLastRouteChannel();
        if (enabled && route == TwitchTurboProxy.ROUTE_TTV_FALLBACK && channel != null && !channel.isEmpty()) {
            detail.append(" · #").append(channel);
        } else if (enabled && route == TwitchTurboProxy.ROUTE_DIRECT) {
            String reason = TwitchTurboProxy.getLastFallbackReason();
            if (reason != null && !reason.isEmpty()) detail.append(" · ").append(reason);
        }
        views.routeDetail.setText(detail.toString());

        long latency = TwitchTurboProxy.getLastLatencyMs();
        views.latencyValue.setText(latency >= 0 ? (latency + " ms") : "--");
        views.redirectedValue.setText(String.valueOf(TwitchTurboProxy.getRedirectedCount()));
        views.fallbackValue.setText(String.valueOf(TwitchTurboProxy.getFallbackCount()));
    }

    /** Server URL shown in the settings row; empty means the built-in on-device ad swap. */
    private static String serverDisplay() {
        String url = TwitchSettings.getServerUrl();
        return url == null || url.isEmpty() ? TwitchI18n.t(TwitchI18n.ROUTE_LOCAL) : url;
    }

    public static String primaryShortStatus() {
        if (TwitchSettings.isLocalAdSwap()) {
            return TwitchI18n.t(TwitchI18n.SHORT_LOCAL);
        }
        int status = TwitchTurboProxy.getHealthStatus();
        if (status == TwitchTurboProxy.STATUS_ACTIVE) {
            return TwitchI18n.t(TwitchI18n.SHORT_OK);
        } else if (status == TwitchTurboProxy.STATUS_CHECKING) {
            return TwitchI18n.t(TwitchI18n.SHORT_CHECKING);
        } else if (status == TwitchTurboProxy.STATUS_UNHEALTHY) {
            int code = TwitchTurboProxy.getLastHttpCode();
            return TwitchI18n.t(TwitchI18n.SHORT_WARN) + (code > 0 ? " " + code : "");
        } else if (status == TwitchTurboProxy.STATUS_UNREACHABLE) {
            return TwitchI18n.t(TwitchI18n.SHORT_UNREACHABLE);
        }
        return TwitchI18n.t(TwitchI18n.SHORT_UNKNOWN);
    }

    public static String ttvShortStatus() {
        boolean autoFallback = TwitchSettings.isAutoFallbackEnabled() || TwitchSettings.isAdSwitchEnabled();
        int ttvStatus = TwitchTurboProxy.getTtvStatus();
        int status = TwitchTurboProxy.getHealthStatus();
        if (!autoFallback) {
            return TwitchI18n.t(TwitchI18n.SHORT_OFF);
        } else if (ttvStatus == TwitchTurboProxy.TTV_ACTIVE) {
            long ttvLatency = TwitchTurboProxy.getTtvLatencyMs();
            return TwitchI18n.t(TwitchI18n.SHORT_OK)
                    + (ttvLatency >= 0 ? " " + ttvLatency + " ms" : "");
        } else if (ttvStatus == TwitchTurboProxy.TTV_UNREACHABLE) {
            return TwitchI18n.t(TwitchI18n.SHORT_UNREACHABLE);
        } else if (ttvStatus == TwitchTurboProxy.TTV_DISABLED) {
            return TwitchI18n.t(TwitchI18n.SHORT_OFF);
        } else if (autoFallback && status == TwitchTurboProxy.STATUS_ACTIVE) {
            return TwitchI18n.t(TwitchI18n.SHORT_STANDBY);
        }
        return TwitchI18n.t(TwitchI18n.SHORT_UNKNOWN);
    }

    /** Compact current-route summary used by the player's reload-button long press. */
    public static String statusSummary() {
        if (!TwitchSettings.isProxyEnabled()) {
            return TwitchI18n.t(TwitchI18n.STATUS_PAUSED);
        }
        int route = TwitchTurboProxy.getActiveRoute();
        StringBuilder sb = new StringBuilder();
        String endpoint = null;
        if (route == TwitchTurboProxy.ROUTE_TTV_FALLBACK) {
            sb.append(TwitchI18n.t(TwitchI18n.STATUS_FALLBACK));
            endpoint = TwitchTurboProxy.getTtvEndpoint();
        } else if (route == TwitchTurboProxy.ROUTE_DIRECT) {
            sb.append(TwitchI18n.t(TwitchI18n.STATUS_DIRECT));
        } else if (route == TwitchTurboProxy.ROUTE_LOCAL_AD_SWAP || TwitchSettings.isLocalAdSwap()) {
            sb.append(TwitchI18n.t(TwitchI18n.STATUS_LOCAL));
            endpoint = TwitchI18n.t(TwitchI18n.ROUTE_LOCAL);
        } else {
            int status = TwitchTurboProxy.getHealthStatus();
            if (status == TwitchTurboProxy.STATUS_ACTIVE) {
                sb.append(TwitchI18n.t(TwitchI18n.STATUS_ACTIVE));
            } else if (status == TwitchTurboProxy.STATUS_CHECKING) {
                sb.append(TwitchI18n.t(TwitchI18n.STATUS_CHECKING));
            } else if (status == TwitchTurboProxy.STATUS_UNHEALTHY) {
                int code = TwitchTurboProxy.getLastHttpCode();
                sb.append(TwitchI18n.t(TwitchI18n.STATUS_UNHEALTHY)).append(code > 0 ? " (" + code + ")" : "");
            } else if (status == TwitchTurboProxy.STATUS_UNREACHABLE) {
                sb.append(TwitchI18n.t(TwitchI18n.STATUS_UNREACHABLE));
            } else {
                sb.append(TwitchI18n.t(TwitchI18n.ROUTE_PRIMARY));
            }
            endpoint = TwitchSettings.getServerUrl();
        }
        if (endpoint != null && !endpoint.isEmpty()) {
            sb.append("\n").append(endpoint);
        }
        sb.append("\n").append(TwitchI18n.t(TwitchI18n.LBL_PRIMARY)).append(": ").append(primaryShortStatus());
        sb.append(" · ").append(TwitchI18n.t(TwitchI18n.LBL_TTV)).append(": ").append(ttvShortStatus());
        String channel = TwitchTurboProxy.getLastRouteChannel();
        if (route != TwitchTurboProxy.ROUTE_NONE && channel != null && !channel.isEmpty()) {
            sb.append(" · #").append(channel);
        }
        int fallbacks = TwitchTurboProxy.getFallbackCount();
        if (fallbacks > 0) {
            sb.append("\n").append(TwitchI18n.t(TwitchI18n.STAT_FALLBACK)).append(": ").append(fallbacks);
        }
        return sb.toString();
    }

    private static View sectionHeader(Context ctx, String title) {
        TextView tv = new TextView(ctx);
        tv.setText(title);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setLetterSpacing(0.1f);
        tv.setTextColor(0xFFA78BFA);
        tv.setPadding(dp(ctx, 4), dp(ctx, 16), dp(ctx, 4), dp(ctx, 8));
        return tv;
    }

    private static LinearLayout cardContainer(Context ctx) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(pillDrawable(ctx, BG_CARD, BORDER_SUBTLE, 18));
        return card;
    }

    private static View cardDivider(Context ctx) {
        View v = new View(ctx);
        v.setBackgroundColor(DIVIDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(ctx, 1)));
        lp.leftMargin = dp(ctx, 16);
        lp.rightMargin = dp(ctx, 16);
        v.setLayoutParams(lp);
        return v;
    }

    private interface SwitchListener {
        void onChanged(boolean checked);
    }

    private interface ChoiceListener {
        void onSelected(String value, String label);
    }

    private static View switchRow(
            Context ctx,
            String title,
            String description,
            boolean initialValue,
            final SwitchListener listener
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14));
        row.setClickable(true);

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(ctx);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(TEXT_PRIMARY);
        texts.addView(titleView);

        if (description != null && !description.isEmpty()) {
            TextView descView = new TextView(ctx);
            descView.setText(description);
            descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            descView.setTextColor(TEXT_SECONDARY);
            descView.setPadding(0, dp(ctx, 3), dp(ctx, 12), 0);
            texts.addView(descView);
        }

        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final Switch toggle = new Switch(ctx);
        toggle.setChecked(initialValue);
        tintSwitch(toggle);
        toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (listener != null) listener.onChanged(isChecked);
            }
        });
        row.addView(toggle);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggle.toggle();
            }
        });
        return row;
    }

    private static View actionRow(
            Context ctx,
            String title,
            String description,
            String value,
            TextView[] valueHolder,
            View.OnClickListener onClick
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14));
        row.setClickable(true);
        row.setOnClickListener(onClick);

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(ctx);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(TEXT_PRIMARY);
        texts.addView(titleView);

        TextView valueView = new TextView(ctx);
        valueView.setText(value);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        valueView.setTextColor(0xFFC4B5FD);
        valueView.setPadding(0, dp(ctx, 3), 0, 0);
        valueView.setSingleLine(true);
        valueView.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(valueView);
        if (valueHolder != null && valueHolder.length > 0) valueHolder[0] = valueView;

        if (description != null && !description.isEmpty()) {
            TextView descView = new TextView(ctx);
            descView.setText(description);
            descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            descView.setTextColor(TEXT_SECONDARY);
            descView.setPadding(0, dp(ctx, 3), dp(ctx, 10), 0);
            texts.addView(descView);
        }

        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(ctx);
        chevron.setText("›");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setTextColor(TEXT_MUTED);
        chevron.setPadding(dp(ctx, 8), 0, 0, 0);
        row.addView(chevron);
        return row;
    }

    private static void showChoiceDialog(
            final Activity activity,
            String titleText,
            final String[] values,
            final String[] labels,
            String currentValue,
            final ChoiceListener listener
    ) {
        final Dialog modal = new Dialog(activity);
        modal.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(pillDrawable(activity, BG_CARD, BORDER_ACCENT, 20));
        box.setPadding(dp(activity, 18), dp(activity, 16), dp(activity, 18), dp(activity, 14));

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(TEXT_PRIMARY);
        title.setPadding(dp(activity, 4), 0, 0, dp(activity, 10));
        box.addView(title);

        for (int i = 0; i < values.length; i++) {
            final String val = values[i];
            final String lbl = labels[i];
            boolean selected = val.equals(currentValue);

            LinearLayout item = new LinearLayout(activity);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(activity, 12), dp(activity, 11), dp(activity, 12), dp(activity, 11));
            if (selected) item.setBackground(pillDrawable(activity, ACCENT_VIOLET_SOFT, BORDER_ACCENT, 12));

            TextView label = new TextView(activity);
            label.setText(lbl);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            label.setTextColor(selected ? Color.WHITE : TEXT_PRIMARY);
            label.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            item.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (selected) {
                TextView check = new TextView(activity);
                check.setText("✓");
                check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                check.setTextColor(COLOR_ACTIVE);
                item.addView(check);
            }

            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    modal.dismiss();
                    if (listener != null) listener.onSelected(val, lbl);
                }
            });
            box.addView(item);
        }

        modal.setContentView(box);
        Window w = modal.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        modal.show();
    }

    private static void showServerUrlDialog(final Activity activity, final Runnable onSaved) {
        final Dialog modal = new Dialog(activity);
        modal.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(pillDrawable(activity, BG_CARD, BORDER_ACCENT, 20));
        box.setPadding(dp(activity, 20), dp(activity, 18), dp(activity, 20), dp(activity, 16));

        TextView title = new TextView(activity);
        title.setText(TwitchI18n.t(TwitchI18n.DIALOG_SERVER_TITLE));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(TEXT_PRIMARY);
        box.addView(title);

        final EditText input = new EditText(activity);
        input.setText(TwitchSettings.getServerUrl());
        input.setHint(TwitchI18n.t(TwitchI18n.DIALOG_SERVER_HINT));
        input.setHintTextColor(TEXT_MUTED);
        input.setTextColor(TEXT_PRIMARY);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setTypeface(Typeface.MONOSPACE);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setBackground(pillDrawable(activity, BG_CANVAS, BORDER_SUBTLE, 12));
        input.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(activity, 12);
        box.addView(input, inputLp);

        final TextView errorView = new TextView(activity);
        errorView.setTextColor(COLOR_ERROR);
        errorView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        errorView.setVisibility(View.GONE);
        errorView.setPadding(dp(activity, 2), dp(activity, 6), 0, 0);
        box.addView(errorView);

        TextView resetChip = new TextView(activity);
        String defaultServer = TwitchSettings.getDefaultServerUrl();
        resetChip.setText(TwitchI18n.t(TwitchI18n.DIALOG_BTN_RESET) + ": "
                + (defaultServer.isEmpty() ? TwitchI18n.t(TwitchI18n.ROUTE_LOCAL) : defaultServer));
        resetChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        resetChip.setTextColor(0xFFC4B5FD);
        resetChip.setBackground(pillDrawable(activity, ACCENT_VIOLET_SOFT, BORDER_ACCENT, 10));
        resetChip.setPadding(dp(activity, 10), dp(activity, 6), dp(activity, 10), dp(activity, 6));
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipLp.topMargin = dp(activity, 10);
        resetChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                input.setText(TwitchSettings.getDefaultServerUrl());
                errorView.setVisibility(View.GONE);
            }
        });
        box.addView(resetChip, chipLp);

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        LinearLayout.LayoutParams btnsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnsLp.topMargin = dp(activity, 18);

        TextView cancelBtn = new TextView(activity);
        cancelBtn.setText(TwitchI18n.t(TwitchI18n.DIALOG_BTN_CANCEL));
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        cancelBtn.setTextColor(TEXT_SECONDARY);
        cancelBtn.setPadding(dp(activity, 14), dp(activity, 8), dp(activity, 14), dp(activity, 8));
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modal.dismiss();
            }
        });
        buttons.addView(cancelBtn);

        TextView saveBtn = new TextView(activity);
        saveBtn.setText(TwitchI18n.t(TwitchI18n.DIALOG_BTN_SAVE));
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        saveBtn.setTextColor(Color.WHITE);
        saveBtn.setBackground(pillDrawable(activity, ACCENT_VIOLET, 0xFFAC72FF, 12));
        saveBtn.setPadding(dp(activity, 18), dp(activity, 8), dp(activity, 18), dp(activity, 8));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.leftMargin = dp(activity, 8);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String candidate = TwitchSettings.normalizeServer(input.getText().toString());
                if (!candidate.isEmpty() && !TwitchTurboProxy.isValidServerUrl(candidate)) {
                    errorView.setText(TwitchI18n.t(TwitchI18n.DIALOG_SERVER_INVALID));
                    errorView.setVisibility(View.VISIBLE);
                    return;
                }
                TwitchSettings.setServerUrl(candidate);
                modal.dismiss();
                if (onSaved != null) onSaved.run();
            }
        });
        buttons.addView(saveBtn, saveLp);
        box.addView(buttons, btnsLp);

        modal.setContentView(box);
        Window w = modal.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        modal.show();
    }

    private static void showLanguageDialog(final Activity activity, final Runnable onSelected) {
        final Dialog modal = new Dialog(activity);
        modal.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(pillDrawable(activity, BG_CARD, BORDER_ACCENT, 20));
        box.setPadding(dp(activity, 18), dp(activity, 16), dp(activity, 18), dp(activity, 14));

        TextView title = new TextView(activity);
        title.setText(TwitchI18n.t(TwitchI18n.DIALOG_LANG_TITLE));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(TEXT_PRIMARY);
        title.setPadding(dp(activity, 4), 0, 0, dp(activity, 10));
        box.addView(title);

        ScrollView scroller = new ScrollView(activity);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);

        final String current = TwitchSettings.getLanguageCode();
        for (int i = 0; i < TwitchI18n.LANGUAGE_CODES.length; i++) {
            final String code = TwitchI18n.LANGUAGE_CODES[i];
            boolean selected = code.equals(current);

            LinearLayout item = new LinearLayout(activity);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(activity, 12), dp(activity, 11), dp(activity, 12), dp(activity, 11));
            if (selected) item.setBackground(pillDrawable(activity, ACCENT_VIOLET_SOFT, BORDER_ACCENT, 12));

            TextView label = new TextView(activity);
            label.setText(TwitchI18n.nativeNameFor(code));
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            label.setTextColor(selected ? Color.WHITE : TEXT_PRIMARY);
            label.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            item.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (selected) {
                TextView check = new TextView(activity);
                check.setText("✓");
                check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                check.setTextColor(COLOR_ACTIVE);
                item.addView(check);
            }

            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TwitchSettings.setLanguageCode(code);
                    modal.dismiss();
                    if (onSelected != null) onSelected.run();
                }
            });
            list.addView(item);
        }

        scroller.addView(list);
        box.addView(scroller, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 340)));

        modal.setContentView(box);
        Window w = modal.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        modal.show();
    }

    private static void tintSwitch(Switch toggle) {
        try {
            int[][] states = new int[][]{
                    new int[]{android.R.attr.state_checked},
                    new int[]{}
            };
            toggle.setThumbTintList(new ColorStateList(states, new int[]{ACCENT_VIOLET, 0xFFCBD5E1}));
            toggle.setTrackTintList(new ColorStateList(states, new int[]{0x779146FF, 0xFF333B57}));
        } catch (Throwable ignored) {
        }
    }

    private static GradientDrawable pillDrawable(Context ctx, int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(ctx, radiusDp));
        d.setColor(fillColor);
        if (strokeColor != 0) d.setStroke(Math.max(1, dp(ctx, 1)), strokeColor);
        return d;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
