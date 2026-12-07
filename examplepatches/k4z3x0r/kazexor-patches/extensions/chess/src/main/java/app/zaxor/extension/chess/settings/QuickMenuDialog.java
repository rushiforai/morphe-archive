package app.zaxor.extension.chess.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.board.Blindfold;
import app.zaxor.extension.chess.board.Coordinates;
import app.zaxor.extension.chess.board.Speech;
import app.zaxor.extension.chess.misc.KeepScreenOn;
import app.zaxor.extension.chess.theme.Accent;
import app.zaxor.extension.chess.theme.Amoled;
import app.zaxor.extension.chess.x0r.AudioHapticsControl;
import app.zaxor.extension.chess.x0r.CuratedPalettes;
import app.zaxor.extension.chess.x0r.NightDimmer;
import app.zaxor.extension.chess.x0r.PgnExport;
import app.zaxor.extension.chess.x0r.ZenMode;

/**
 * Instant top-bar long-press Quick Menu for Chess X0R (bilingual VI / EN).
 */
public final class QuickMenuDialog {
    private QuickMenuDialog() {}

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        ScrollView scroll = new ScrollView(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Utils.dp(18);
        root.setPadding(pad, pad, pad, pad);
        int bgColor = (Amoled.enabled() && Features.curatedPalettesPatched() && Features.isEnabled(Features.CURATED_PALETTES))
            ? CuratedPalettes.current().card
            : (Amoled.enabled() ? 0xFF101010 : 0xFF141619);
        int accentColor = Accent.current() | 0xFF000000;
        root.setBackgroundColor(bgColor);
        scroll.addView(root);

        TextView header = new TextView(activity);
        header.setText("Chess X0R · " + ChessI18n.t("Menu Nhanh", "Quick Menu"));
        header.setTextColor(accentColor);
        header.setTextSize(18f);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setPadding(0, 0, 0, Utils.dp(10));
        root.addView(header);

        AlertDialog dialog = new AlertDialog.Builder(activity)
            .setView(scroll)
            .create();

        if (Features.zenModePatched()) {
            addToggle(activity, root, ChessI18n.t("Chế độ Thiền (Zen Mode)", "Zen / Focus Mode"),
                Features.isRawEnabled(Features.ZEN_MODE), checked -> {
                    Features.setEnabled(Features.ZEN_MODE, checked);
                    ZenMode.applyToActivity(activity);
                });
        }
        if (Features.blindfoldPatched()) {
            addToggle(activity, root, ChessI18n.t("Cờ mù (Blindfold)", "Blindfold Mode"),
                Features.isRawEnabled(Features.BLINDFOLD), Blindfold::setEnabled);
        }
        if (Features.coordinatesPatched()) {
            addToggle(activity, root, ChessI18n.t("Tọa độ mọi ô (a1–h8)", "All-Square Coordinates"),
                Features.isRawEnabled(Features.COORDINATES), Coordinates::setEnabled);
        }
        if (Features.speakMovesPatched()) {
            addToggle(activity, root, ChessI18n.t("Đọc nước đi (TTS)", "Speak Moves (TTS)"),
                Speech.rawSpeakNotation(), Speech::setSpeakNotation);
        }
        if (Features.nightDimmerPatched()) {
            addToggle(activity, root, ChessI18n.t("Lọc dịu mắt ban đêm", "Night Dimmer"),
                Features.isRawEnabled(Features.NIGHT_DIMMER), checked -> {
                    Features.setEnabled(Features.NIGHT_DIMMER, checked);
                    NightDimmer.apply(activity);
                });
        }
        if (Features.keepScreenOnPatched()) {
            addToggle(activity, root, ChessI18n.t("Giữ sáng màn hình", "Keep Screen On"),
                Features.isRawEnabled(Features.KEEP_SCREEN_ON), KeepScreenOn::setEnabled);
        }
        if (Features.audioControlPatched()) {
            boolean muted = AudioHapticsControl.soundVolumePercent() == 0;
            addToggle(activity, root, ChessI18n.t("Tắt tiếng quân cờ (Học tập yên tĩnh)", "Quiet Study Mute (0%)"),
                muted, checked -> AudioHapticsControl.setSoundVolumePercent(checked ? 0 : 100));
        }

        if (Features.pgnExportPatched() && PgnExport.isAllowedPostGameScreen(activity.getClass().getName())) {
            addActionButton(activity, root, ChessI18n.t("Sao chép FEN ván này", "Copy Finished-Game FEN"), 0xFF263238, v -> {
                PgnExport.copyCurrentFen(activity);
                dialog.dismiss();
            });
            addActionButton(activity, root, ChessI18n.t("Mở phân tích trên Lichess ↗", "Open in Lichess Analysis ↗"), 0xFF263238, v -> {
                PgnExport.openInLichess(activity);
                dialog.dismiss();
            });
        }

        addActionButton(activity, root, ChessI18n.t("Mở toàn bộ Cài đặt Chess X0R", "Open Full Chess X0R Studio"), accentColor, v -> {
            dialog.dismiss();
            activity.startActivity(new Intent(activity, ChessX0RSettingsActivity.class));
        });

        dialog.show();
    }

    private static void addToggle(Activity act, LinearLayout parent, String label, boolean initial, OnToggle onToggle) {
        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Utils.dp(4), Utils.dp(8), Utils.dp(4), Utils.dp(8));

        TextView tv = new TextView(act);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(15f);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(act);
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener((b, c) -> onToggle.onChanged(c));

        row.addView(tv);
        row.addView(sw);
        parent.addView(row);
    }

    private static void addActionButton(Activity act, LinearLayout parent, String label, int bgColor, android.view.View.OnClickListener click) {
        int opaqueBg = bgColor | 0xFF000000;
        TextView btn = new TextView(act);
        btn.setText(label);
        btn.setTextColor(contrast(opaqueBg));
        btn.setTextSize(14f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        int p = Utils.dp(11);
        btn.setPadding(p, p, p, p);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(opaqueBg);
        bg.setCornerRadius(Utils.dp(10));
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Utils.dp(10);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(click);
        parent.addView(btn);
    }

    private static int contrast(int color) {
        double luminance = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0;
        return luminance > 0.62 ? 0xFF141619 : Color.WHITE;
    }

    private interface OnToggle {
        void onChanged(boolean checked);
    }
}
