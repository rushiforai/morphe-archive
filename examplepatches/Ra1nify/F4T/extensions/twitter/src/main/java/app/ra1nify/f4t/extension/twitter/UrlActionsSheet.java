package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Bottom-sheet action menu opened by long-pressing a URL in a tweet (~500ms).
 * Header displays the expanded URL; actions are open externally, copy, and share.
 */
final class UrlActionsSheet {

    private interface RowAction {
        void run();
    }

    private static final String OVERLAY_TAG = "f4t_url_actions_sheet";
    private static final int SCRIM_COLOR = 0x99000000;

    private final Activity activity;
    private final HarpyTheme theme;
    private final String url;
    private final FrameLayout overlay;
    private final View scrim;
    private final LinearLayout panel;
    private boolean dismissed;

    private UrlActionsSheet(Activity activity, HarpyTheme theme, String url) {
        this.activity = activity;
        this.theme = theme;
        this.url = url;

        overlay = new FrameLayout(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, android.view.KeyEvent event) {
                if (keyCode == android.view.KeyEvent.KEYCODE_BACK
                        && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                    dismiss();
                    return true;
                }
                return false;
            }
        });
        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        scrim = new View(activity);
        scrim.setBackgroundColor(SCRIM_COLOR);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, 0, 0, resourceDimen("navigation_bar_height") + dp(16));
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(theme.solidCard1);
        float radius = dp(12);
        panelBg.setCornerRadii(new float[]{radius, radius, radius, radius, 0f, 0f, 0f, 0f});
        panel.setBackground(panelBg);

        panel.addView(buildHandle());
        panel.addView(buildHeader());

        panel.addView(buildRow(HarpyIcons.Icon.OPEN_EXTERNAL,
                HarpyI18n.t("url.open_external", "open url externally"),
                new RowAction() {
                    @Override
                    public void run() {
                        openExternally(activity, UrlActionsSheet.this.url);
                    }
                }));
        panel.addView(buildRow(HarpyIcons.Icon.COPY,
                HarpyI18n.t("url.copy", "copy url"), new RowAction() {
            @Override
            public void run() {
                copyUrl();
            }
        }));
        panel.addView(buildRow(HarpyIcons.Icon.SHARE,
                HarpyI18n.t("url.share", "share url"), new RowAction() {
            @Override
            public void run() {
                shareUrl();
            }
        }));

        int panelWidth = HarpyLayout.sheetPanelMaxWidthPx(activity);
        overlay.addView(panel, new FrameLayout.LayoutParams(
                panelWidth > 0 ? panelWidth : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
    }

    static void show(Activity activity, HarpyTheme theme, String url) {
        if (activity == null || theme == null || url == null || url.isEmpty()) return;
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(OVERLAY_TAG) != null) return;
        UrlActionsSheet sheet = new UrlActionsSheet(activity, theme, url);
        sheet.attach(decor);
    }

    /**
     * Opens a URL in an external browser, rewriting exact host "twitter.com" to
     * "mobile.twitter.com" so the host X package does not intercept it in a loop.
     */
    static void openExternally(Context context, String rawUrl) {
        if (context == null || rawUrl == null || rawUrl.isEmpty()) return;
        String target = rewriteTwitterHost(rawUrl);
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            HarpyToast.show(context, HarpyI18n.t("url.cannot_open", "cannot open link"));
        }
    }

    static String rewriteTwitterHost(String rawUrl) {
        try {
            Uri uri = Uri.parse(rawUrl);
            if ("twitter.com".equalsIgnoreCase(uri.getHost())) {
                return uri.buildUpon().authority("mobile.twitter.com").build().toString();
            }
        } catch (Throwable ignored) {
        }
        return rawUrl;
    }

    private void attach(ViewGroup decor) {
        decor.addView(overlay);
        overlay.requestFocus();
        int fallbackHeight = activity.getResources().getDisplayMetrics().heightPixels;
        scrim.setAlpha(0f);
        panel.setTranslationY(fallbackHeight);
        panel.post(new Runnable() {
            @Override
            public void run() {
                if (dismissed) return;
                int height = panel.getHeight();
                float start = height > 0 ? height : panel.getTranslationY();
                panel.setTranslationY(start);
                panel.animate().translationY(0f).setDuration(250).start();
                scrim.animate().alpha(1f).setDuration(180).start();
            }
        });
        haptic();
    }

    private View buildHandle() {
        View handle = new View(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.text, 0x33));
        bg.setCornerRadius(dp(2));
        handle.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(50), dp(4));
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dp(8);
        params.bottomMargin = dp(8);
        handle.setLayoutParams(params);
        return handle;
    }

    private View buildHeader() {
        TextView header = new TextView(activity);
        header.setText(url);
        header.setTextSize(16);
        header.setTypeface(Fonts.comfortaaLight(activity));
        header.setTextColor(theme.primary);
        header.setGravity(Gravity.CENTER);
        header.setMaxLines(2);
        header.setEllipsize(TextUtils.TruncateAt.END);
        header.setPadding(dp(16), dp(8), dp(16), dp(12));
        return header;
    }

    private View buildRow(HarpyIcons.Icon icon, String label,
                          final RowAction action) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(16), 0);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));

        FrameLayout slot = new FrameLayout(activity);
        int size = dp(20);
        ImageView iconView = HarpyIcons.create(activity, icon, size, theme.text);
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(size, size);
        iconParams.gravity = Gravity.CENTER;
        slot.addView(iconView, iconParams);
        row.addView(slot, new LinearLayout.LayoutParams(
                dp(40), LinearLayout.LayoutParams.MATCH_PARENT));

        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(16);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(theme.text);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(text, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                haptic();
                dismiss();
                action.run();
            }
        });
        return row;
    }

    private int resourceDimen(String name) {
        int id = activity.getResources().getIdentifier(name, "dimen", "android");
        return id != 0 ? activity.getResources().getDimensionPixelSize(id) : 0;
    }

    private void copyUrl() {
        try {
            ClipboardManager cm = (ClipboardManager)
                    activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("url", url));
            }
        } catch (Throwable ignored) {
        }
    }

    private void shareUrl() {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, url);
            Intent chooser = Intent.createChooser(send,
                    HarpyI18n.t("common.share", "share"));
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(chooser);
        } catch (Throwable ignored) {
        }
    }

    private void haptic() {
        try {
            overlay.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } catch (Throwable ignored) {
        }
    }

    private void dismiss() {
        if (dismissed) return;
        dismissed = true;
        scrim.animate().cancel();
        panel.animate().cancel();
        float target = panel.getHeight();
        if (target <= 0f) target = panel.getTranslationY();
        if (target <= 0f) {
            target = activity.getResources().getDisplayMetrics().heightPixels;
        }
        panel.animate().translationY(target).setDuration(150).start();
        scrim.animate().alpha(0f).setDuration(150).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        }).start();
        scrim.setClickable(false);
        panel.setClickable(false);
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
