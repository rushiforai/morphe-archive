/*
 * Derived from quwi26/Quwis-Patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.crash;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URLEncoder;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.gamereview.LichessSecurity;
import app.zaxor.extension.chess.settings.StudioComponents;
import app.zaxor.extension.chess.settings.StudioIcons;
import app.zaxor.extension.chess.settings.StudioThemeEngine;

/** Diagnostic crash report screen styled with Chess X0R Studio v2 Design System. */
public final class CrashActivity extends Activity {
    private static final String ISSUES = "https://github.com/K4Z3X0R/kazexor-patches/issues/new";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StudioThemeEngine.Tokens t = StudioThemeEngine.resolve(this);
        StudioComponents.applySystemBars(this, t, t.bg);

        String trace = getIntent().getStringExtra("trace");
        if (trace == null || trace.isEmpty()) trace = "No crash details were saved.";
        final String details = trace;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(t.bg);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(18), dp(16), dp(12));

        FrameLayout badge = StudioComponents.iconBadge(this, t,
            StudioIcons.create(StudioIcons.IC_SHIELD, Color.WHITE), 0xFFEF4444, 0xFFEC4899, 42);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        bLp.setMarginEnd(dp(12));
        header.addView(badge, bLp);

        LinearLayout hdrTxt = new LinearLayout(this);
        hdrTxt.setOrientation(LinearLayout.VERTICAL);
        hdrTxt.addView(StudioComponents.text(this, ChessI18n.t("Chess.com vừa gặp sự cố", "Chess.com stopped"), 19f, t.statusDanger, true));
        hdrTxt.addView(StudioComponents.text(this, ChessI18n.t(
            "Chi tiết bên dưới đã tự động lọc sạch thông tin nhạy cảm để sao chép báo lỗi.",
            "A patch or the app ran into an error. The redacted trace below can be copied into a report."
        ), 12.5f, t.textSecondary, false));
        header.addView(hdrTxt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header);

        LinearLayout box = StudioComponents.card(this, t);
        box.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        boxParams.setMargins(dp(14), dp(4), dp(14), dp(14));
        box.setLayoutParams(boxParams);

        ScrollView vertical = new ScrollView(this);
        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        TextView text = new TextView(this);
        text.setText(details);
        text.setTextColor(t.isLight ? 0xFF1E3A8A : 0xFF8FC7F0);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        text.setTypeface(Typeface.MONOSPACE);
        text.setHorizontallyScrolling(true);
        text.setMovementMethod(new ScrollingMovementMethod());
        horizontal.addView(text);
        vertical.addView(horizontal);
        box.addView(vertical);
        root.addView(box);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(dp(14), 0, dp(14), dp(16));

        TextView copy = StudioComponents.secondaryButton(this, t, ChessI18n.t("Sao chép", "Copy"), view -> {
            copy(details);
            Toast.makeText(this, ChessI18n.t("Đã sao chép", "Copied"), Toast.LENGTH_SHORT).show();
        });
        LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        copyParams.setMarginEnd(dp(8));
        buttons.addView(copy, copyParams);

        TextView report = StudioComponents.primaryButton(this, t, ChessI18n.t("Báo lỗi GitHub", "Report on GitHub"), view -> {
            copy(details);
            String url = ISSUES;
            try {
                url += "?title=" + URLEncoder.encode("[Crash] ", "UTF-8");
            } catch (Throwable ignored) {}
            Toast.makeText(this, ChessI18n.t("Đã sao chép. Dán vào báo cáo lỗi.", "Copied. Paste it into the report."), Toast.LENGTH_LONG).show();
            if (LichessSecurity.isSafeExternalBrowserUrl(url)) {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    intent.addCategory(Intent.CATEGORY_BROWSABLE);
                    startActivity(intent);
                } catch (Throwable ignored) {}
            }
        });
        buttons.addView(report, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));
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
            header.setPadding(dp(16), top + dp(12), dp(16), dp(12));
            root.setPadding(left, 0, right, bottom);
            return insets;
        });

        setContentView(root);
    }

    private void copy(String text) {
        try {
            ClipboardManager manager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (manager != null) {
                ClipData clip = ClipData.newPlainText("Chess.com crash", text);
                if (Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                manager.setPrimaryClip(clip);
            }
        } catch (Throwable ignored) {}
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
