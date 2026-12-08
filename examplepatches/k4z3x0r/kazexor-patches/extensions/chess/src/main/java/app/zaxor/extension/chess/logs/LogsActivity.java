/*
 * Derived from quwi26/Quwis-Patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.logs;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.settings.StudioComponents;
import app.zaxor.extension.chess.settings.StudioIcons;
import app.zaxor.extension.chess.settings.StudioThemeEngine;

/** The diagnostic log viewer styled with the Chess X0R Studio v2 Design System. */
public final class LogsActivity extends Activity {
    private TextView text;
    private String shown = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StudioThemeEngine.Tokens t = StudioThemeEngine.resolve(this);
        StudioComponents.applySystemBars(this, t, t.bg);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(t.bg);

        // Top Bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(10), dp(12), dp(16), dp(8));

        FrameLayout back = new FrameLayout(this);
        back.setBackground(StudioComponents.ripple(t, null, dp(24)));
        back.setContentDescription(ChessI18n.t("Quay lại", "Back"));
        ImageView backIv = new ImageView(this);
        backIv.setImageDrawable(StudioIcons.create(StudioIcons.IC_BACK, t.textPrimary));
        back.addView(backIv, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        back.setOnClickListener(v -> finish());
        topBar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout hdrTxt = new LinearLayout(this);
        hdrTxt.setOrientation(LinearLayout.VERTICAL);
        hdrTxt.setPadding(dp(6), 0, 0, 0);
        hdrTxt.addView(StudioComponents.text(this, ChessI18n.t("Nhật ký chẩn đoán", "Diagnostic App Logs"), 19f, t.textPrimary, true));
        hdrTxt.addView(StudioComponents.text(this, ChessI18n.t("Tự động che sạch bí mật & cookie cục bộ", "Secret-redacted on-device diagnostic stream"), 12f, t.textSecondary, false));
        topBar.addView(hdrTxt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(topBar);

        // Log Console Card
        LinearLayout box = StudioComponents.card(this, t);
        box.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        boxParams.setMargins(dp(14), dp(6), dp(14), dp(12));
        box.setLayoutParams(boxParams);

        ScrollView vertical = new ScrollView(this);
        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        text = new TextView(this);
        text.setTextColor(t.isLight ? 0xFF065F46 : 0xFF9FD3A0);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        text.setTypeface(Typeface.MONOSPACE);
        text.setHorizontallyScrolling(true);
        text.setMovementMethod(new ScrollingMovementMethod());
        horizontal.addView(text);
        vertical.addView(horizontal);
        box.addView(vertical);
        root.addView(box);

        // Action Bar
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(dp(14), 0, dp(14), dp(16));

        TextView copy = StudioComponents.secondaryButton(this, t, ChessI18n.t("Sao chép", "Copy"), v -> {
            copy(shown);
            Toast.makeText(this, ChessI18n.t("Đã sao chép nhật ký", "Copied"), Toast.LENGTH_SHORT).show();
        });
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        copyLp.setMarginEnd(dp(8));
        buttons.addView(copy, copyLp);

        TextView share = StudioComponents.primaryButton(this, t, ChessI18n.t("Chia sẻ", "Share"), v -> share(shown));
        LinearLayout.LayoutParams shareLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        shareLp.setMarginEnd(dp(8));
        buttons.addView(share, shareLp);

        TextView refresh = StudioComponents.secondaryButton(this, t, ChessI18n.t("Làm mới", "Refresh"), v -> load());
        buttons.addView(refresh, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(buttons);

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int top, bottom, left, right;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets sb = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                top = sb.top;
                bottom = sb.bottom;
                left = sb.left;
                right = sb.right;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            topBar.setPadding(dp(10), top + dp(8), dp(16), dp(8));
            root.setPadding(left, 0, right, bottom);
            return insets;
        });

        setContentView(root);
        load();
    }

    private void load() {
        text.setText(ChessI18n.t("Đang đọc nhật ký...", "Reading..."));
        new Thread(() -> {
            String read = AppLog.text();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                shown = read;
                text.setText(read);
            });
        }, "morphe-logs-read").start();
    }

    private void copy(String text) {
        try {
            ClipboardManager manager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (manager != null) {
                ClipData clip = ClipData.newPlainText("Chess.com logs", text);
                if (Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                manager.setPrimaryClip(clip);
            }
        } catch (Throwable ignored) {}
    }

    private void share(String text) {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "Chess X0R logs");
            send.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(send, ChessI18n.t("Chia sẻ nhật ký", "Share logs")));
        } catch (Throwable ignored) {}
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
