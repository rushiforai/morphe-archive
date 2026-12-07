package p;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * The speed sheet, styled like Spotify's own bottom sheets (Spotify Mix font, #282828
 * sheet, green pill buttons, chips), and the two entry points that open it:
 *
 *  - song menu: "Change song speed" on any song (link = song URI).
 *    Chips pick "This song" (per-song speed) or "All songs" (global speed).
 *  - Settings > Playback: "Song speed" row (link == null): the global speed.
 * Both call open() from callback proxies made by PitchModRate (PitchModNames.callback).
 */
public final class PitchModMenu implements Runnable, SeekBar.OnSeekBarChangeListener,
        View.OnClickListener, DialogInterface.OnDismissListener {
    private static final float MIN = 0.5f, MAX = 2.0f;
    private static final int STEPS = Math.round((MAX - MIN) * 100);   // 0.01 per step
    private static final int MINUS = 1, PLUS = 2, SONG = 3, ALL = 4, SAVE = 5, RESET = 6, VOX = 10;   // VOX + mode
    private static final String[] VOX_NAMES = {"Normal", "Remove", "Only vocals"};
    private static final int GREEN = 0xff1ed760, SHEET = 0xff282828, TEXT = 0xffffffff,
            SUBDUED = 0xffb3b3b3, OUTLINE = 0xff7c7c7c, CHIP = 0x1affffff;

    private final String link, name;
    private Activity act;
    private Dialog dlg;
    private SeekBar bar;
    private TextView label, chipSong, chipAll, hint;
    private final TextView[] voxChips = new TextView[3];
    private int vox;
    private boolean global;
    private float value;
    private float density;
    private Typeface bold, regular;

    PitchModMenu(String link, String name) {
        this.link = link;
        this.name = name;
    }

    // ---- entry point ------------------------------------------------------------------

    void open() {
        Activity a = PitchModRate.activity();
        if (a == null || a.isFinishing()) { Log.w("PitchMod", "speed sheet: no activity", null); return; }
        act = a;
        a.runOnUiThread(this);
    }

    // ---- sheet -----------------------------------------------------------------------

    /** Builds and shows the sheet (UI thread). */
    public void run() {
        try {
            density = act.getResources().getDisplayMetrics().density;
            bold = font("spotify_mix_ui_bold", Typeface.DEFAULT_BOLD);
            regular = font("spotify_mix_ui_regular", Typeface.DEFAULT);

            LinearLayout box = new LinearLayout(act);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(16), dp(8), dp(16), dp(24));
            box.setBackground(round(SHEET, 0, dp(12), true));

            View handle = new View(act);
            handle.setBackground(round(0xff5e5e5e, 0, dp(2), false));
            LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(36), dp(4));
            hp.gravity = Gravity.CENTER_HORIZONTAL;
            hp.bottomMargin = dp(16);
            box.addView(handle, hp);

            box.addView(text(link != null && name != null && name.length() > 0 ? name : "Speed & vocals", 18, TEXT, bold));
            hint = text("", 14, SUBDUED, regular);
            hint.setPadding(0, dp(2), 0, 0);
            box.addView(hint);

            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(20), 0, dp(4));
            row.addView(circle("−", MINUS), new LinearLayout.LayoutParams(dp(40), dp(40)));
            label = text("", 40, TEXT, bold);
            label.setGravity(Gravity.CENTER);
            row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
            row.addView(circle("+", PLUS), new LinearLayout.LayoutParams(dp(40), dp(40)));
            box.addView(row);

            bar = new SeekBar(act);
            bar.setMax(STEPS);
            bar.setPadding(dp(12), dp(12), dp(12), dp(12));
            tint(bar, "setProgressTintList", GREEN);
            tint(bar, "setThumbTintList", TEXT);
            tint(bar, "setProgressBackgroundTintList", 0xff5e5e5e);
            box.addView(bar);

            LinearLayout scale = new LinearLayout(act);
            scale.setOrientation(LinearLayout.HORIZONTAL);
            scale.setPadding(dp(12), 0, dp(12), 0);
            TextView lo = text("0.50×", 12, SUBDUED, regular), hi = text("2.00×", 12, SUBDUED, regular);
            hi.setGravity(Gravity.END);
            scale.addView(lo, new LinearLayout.LayoutParams(0, -2, 1f));
            scale.addView(hi, new LinearLayout.LayoutParams(0, -2, 1f));
            box.addView(scale);

            TextView voxTitle = text("Vocals", 14, TEXT, bold);
            voxTitle.setPadding(0, dp(20), 0, dp(8));
            box.addView(voxTitle);
            LinearLayout voxRow = new LinearLayout(act);
            voxRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int m = 0; m < 3; m++) {
                voxChips[m] = chip(VOX_NAMES[m], VOX + m);
                LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-2, dp(32));
                vp.rightMargin = dp(8);
                voxRow.addView(voxChips[m], vp);
            }
            box.addView(voxRow);
            TextView voxHint = text("Removes or keeps what is mixed in the center, where lead vocals usually are",
                    12, SUBDUED, regular);
            voxHint.setPadding(0, dp(6), 0, 0);
            box.addView(voxHint);

            if (link != null) {
                LinearLayout chips = new LinearLayout(act);
                chips.setOrientation(LinearLayout.HORIZONTAL);
                chips.setPadding(0, dp(20), 0, 0);
                chipSong = chip("This song", SONG);
                chipAll = chip("All songs", ALL);
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, dp(32));
                cp.rightMargin = dp(8);
                chips.addView(chipSong, cp);
                chips.addView(chipAll, new LinearLayout.LayoutParams(-2, dp(32)));
                box.addView(chips);
            }

            LinearLayout buttons = new LinearLayout(act);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setPadding(0, dp(24), 0, 0);
            TextView reset = pill("Reset", RESET, false), save = pill("Save", SAVE, true);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, dp(48), 1f);
            bp.rightMargin = dp(12);
            buttons.addView(reset, bp);
            buttons.addView(save, new LinearLayout.LayoutParams(0, dp(48), 1f));
            box.addView(buttons);

            scope(link == null);
            bar.setOnSeekBarChangeListener(this);

            dlg = new Dialog(act);
            dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dlg.setContentView(box);
            dlg.setCanceledOnTouchOutside(true);
            dlg.setOnDismissListener(this);
            Window w = dlg.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                w.setGravity(Gravity.BOTTOM);
                w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
                w.setWindowAnimations(android.R.style.Animation_InputMethod);
                w.setDimAmount(0.6f);
            }
            dlg.show();
        } catch (Throwable t) {
            Log.w("PitchMod", "speed sheet failed", t);
        }
    }

    /** Switches between per-song (false) and global (true) speed. */
    private void scope(boolean all) {
        global = all;
        if (chipSong != null) { style(chipSong, !all); style(chipAll, all); }
        hint.setText(all ? "All songs without their own speed. Podcasts keep normal speed."
                : "Only this song, wherever it plays");
        set(all ? PitchModRate.globalSpeed() : PitchModRate.speedForLink(link));
        setVox(all ? PitchModRate.globalVox() : PitchModRate.voxForLink(link));
    }

    /** Selects a vocals mode and previews it on the playing song. */
    private void setVox(int m) {
        vox = m;
        for (int i = 0; i < 3; i++) style(voxChips[i], i == m);
        PitchModRate.previewVox(global ? null : link, m);
    }

    /** Moves slider and label to speed s and previews it on the playing song. */
    private void set(float s) {
        value = Math.max(MIN, Math.min(MAX, Math.round(s * 100) / 100f));
        label.setText(String.format(java.util.Locale.US, "%.2f×", value));
        bar.setProgress(Math.round((value - MIN) * 100));
        PitchModRate.preview(global ? null : link, value);
    }

    public void onProgressChanged(SeekBar b, int progress, boolean fromUser) {
        if (fromUser) set(MIN + progress / 100f);
    }

    public void onStartTrackingTouch(SeekBar b) { }

    public void onStopTrackingTouch(SeekBar b) { }

    public void onClick(View v) {
        switch (v.getId()) {
            case MINUS: set(value - 0.01f); break;
            case PLUS: set(value + 0.01f); break;
            case SONG: scope(false); break;
            case ALL: scope(true); break;
            case VOX: case VOX + 1: case VOX + 2: setVox(v.getId() - VOX); break;
            case SAVE: PitchModRate.save(link, global, value, vox); dlg.dismiss(); break;
            case RESET: PitchModRate.reset(link, global); dlg.dismiss(); break;
            default: break;
        }
    }

    public void onDismiss(DialogInterface d) {
        PitchModRate.refresh();
    }

    // ---- Spotify-style widgets -------------------------------------------------------

    private Typeface font(String res, Typeface fallback) {
        try {
            int id = act.getResources().getIdentifier(res, "font", act.getPackageName());
            if (id == 0) return fallback;
            Object t = act.getResources().getClass().getMethod("getFont", int.class).invoke(act.getResources(), id);
            return t instanceof Typeface ? (Typeface) t : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static void tint(SeekBar b, String method, int color) {
        try { b.getClass().getMethod(method, ColorStateList.class).invoke(b, ColorStateList.valueOf(color)); }
        catch (Throwable t) { /* older Android: default look */ }
    }

    private int dp(int v) {
        return Math.round(v * density);
    }

    private GradientDrawable round(int fill, int stroke, int radius, boolean topOnly) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        if (stroke != 0) g.setStroke(dp(1), stroke);
        if (topOnly) g.setCornerRadii(new float[]{radius, radius, radius, radius, 0, 0, 0, 0});
        else g.setCornerRadius(radius);
        return g;
    }

    private TextView text(String s, int sp, int color, Typeface tf) {
        TextView t = new TextView(act);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(tf);
        return t;
    }

    private TextView circle(String s, int id) {
        TextView t = text(s, 20, TEXT, bold);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(Color.TRANSPARENT, OUTLINE, dp(20), false));
        t.setId(id);
        t.setOnClickListener(this);
        return t;
    }

    private TextView chip(String s, int id) {
        TextView t = text(s, 14, TEXT, regular);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), 0, dp(14), 0);
        t.setId(id);
        t.setOnClickListener(this);
        return t;
    }

    private void style(TextView chip, boolean selected) {
        chip.setBackground(round(selected ? GREEN : CHIP, 0, dp(16), false));
        chip.setTextColor(selected ? 0xff000000 : TEXT);
    }

    private TextView pill(String s, int id, boolean primary) {
        TextView t = text(s, 16, primary ? 0xff000000 : TEXT, bold);
        t.setGravity(Gravity.CENTER);
        t.setBackground(primary ? round(GREEN, 0, dp(24), false) : round(Color.TRANSPARENT, OUTLINE, dp(24), false));
        t.setId(id);
        t.setOnClickListener(this);
        return t;
    }
}
