package app.ayham.extension.music.features;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.text.InputType;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.ayham.extension.music.automix.Automix;
import app.ayham.extension.music.automix.DrawEdit;
import app.ayham.extension.music.automix.MixOverride;
import app.ayham.extension.music.automix.RollEdit;
import app.ayham.extension.music.automix.Overview;
import app.ayham.extension.music.automix.Planner;
import app.ayham.extension.music.automix.QueueOrder;
import app.ayham.extension.music.automix.Waves;

/**
 * The Automix overview and transition editor (the YT Music Extension's automix-overview.js,
 * spec/automix/editor.md): the coming mix, or the one playing, drawn on its own clock. Each song
 * gets a 3-band waveform in Spotify's colours (low, mid, high), dimmed outside the mix window; the mix
 * is a lighter window with its beat grid and each song's volume, EQ and filter lanes from the plan
 * (editor.md §14, the look of Spotify's editor). For each pair:
 * a preset (or custom lanes under "Customize"), beat match, a length, and the window (each song
 * dragged under the frame, settling on a whole beat when let go, nudged in 10 ms),
 * kept (or locked) for the next time the pair plays. A lane can be drawn (editor.md §10, DrawEdit):
 * Draw… in its dropdown, then draw freehand, or tap, drag and long-press points of the chosen curve, Repeat, Undo; a
 * shape or preset picked over a drawing asks first. The play button on the window is Preview: it
 * jumps to just before the mix; the pill under it picks the length.
 * Opened from the "..." menu of the title row, or by tapping the automix line on the art.
 */
final class MixOverview {
    private static final String TAG = "AyhamOverview";
    private static final Handler main = new Handler(Looper.getMainLooper());
    /** editor.md §14 rule 1: Spotify's editor screen. */
    static final int CARD = 0xFF121212;
    /** §14 rule 3: Spotify's bands, back to front (the mid band brown with a 1 dp orange edge). */
    private static final int LOW = 0xFF1432B4, MID = 0xFF844C1A, MID_EDGE = 0xFFC68434, HIGH = 0xFFCBC3B3;
    /** The progress bar's and the number fields' accent. */
    private static final int FRAME = 0xFF3A9BDC;
    /** §14 rules 6, 7, 9: the play button, the length pill, the playhead. */
    private static final int PLAY_BG = 0xFF464646, PILL_BG = 0xFF393838, PLAYHEAD = 0xFF1ED760;
    /** §14 rule 10: the chips (the chosen one white). */
    private static final int CHIP_BG = 0xFF2A2A2A;
    /** §14 rule 5: Spotify's lane colours, the legend's too. */
    private static final int VOLUME = 0xFF41ADDF, EQ = 0xFFFFD035, EFFECT = 0xFFEF97FF, FX = 0xFFDADADA, LOOPING = 0xFFFFA500;
    /** Each lane's colour, in LANES' order. */
    private static final int[] LANE_COLORS = {VOLUME, EQ, EFFECT, FX, LOOPING};
    /** A song outside the mix window (§14 rule 3: the playing song after it, the next before it). */
    private static final float OUTSIDE_ALPHA = 0.25f;
    /** The bands as drawn: heard, and dimmed onto the card (opaque, so overlapping bands don't show through each other). */
    private static final int[] BAND_COLORS = {LOW, MID, MID_EDGE, HIGH};
    private static final int[] BAND_DIM = {dim(LOW), dim(MID), dim(MID_EDGE), dim(HIGH)};
    /** editor.md §2: id, name (Echo out is reserved, §5, and not shown). */
    private static final String[] PRESETS = MixOverride.PRESETS;
    private static final String[] PRESET_NAMES = {"Auto", "Custom", "Fade", "Rise", "Wave", "Blend", "Slam", "Melt", "Afterglow", "Surge", "Dissolve", "No transition", "Loop"};
    private static final String[] MATCH = {"auto", "sync", "glide", "off"};
    private static final String[] MATCH_NAMES = {"Auto", "Sync", "Glide", "Off"};
    private static final int[] BARS = {0, 2, 4, 8, 16, 32};
    private static final String[] LANES = {"volume", "eq", "effect", "fx", "looping"};
    private static final String[] LANE_TITLES = {"Volume", "EQ", "Filter", "Effects", "Looping"};
    private static final int NUDGE_MS = 10, NUDGE_MAX_MS = 2000;
    private static final long FRAME_MS = 50, LONG_PRESS_MS = 400;
    private static final double MAX_ZOOM = 8;

    private static Dialog dialog;
    private static Activity owner;

    /** Drops the dialog and its views, so they don't keep the activity alive. */
    private static void forget() {
        dialog = null;
        owner = null;
        sub = msg = clock = note = play = pill = workText = lock = reset = badge = winReset = customToggle = filesResult = null;
        app.ayham.extension.music.automix.MixFilesPreference.changed = null;
        Automix.replaced = null;
        bestChip = restoreChip = queueResult = analyseChip = null;
        app.ayham.extension.music.automix.AnalyseQueue.noted = null;
        songOut = songIn = work = customBox = null;
        workBar = null;
        view = null;
        drag = null;
        java.util.Arrays.fill(presetChips, null);
        java.util.Arrays.fill(matchChips, null);
        java.util.Arrays.fill(laneChips, null);
        java.util.Arrays.fill(nudgeChips, null);
        java.util.Arrays.fill(curveChips, null);
        drawRow = null;
        lateField = null;
        repFrom = repLen = null;
        repUnit = undoChip = null;
        drawKey = null;
        drawPair = null;
        pdrag = null;
        pendingDrawPair = null;
        undo.clear();
        placed = false;
        layoutPair = null;
        sheet = null;
    }

    /**
     * Whether the play button and the pill have been put on the window (place): until then they stay
     * hidden, so they never show at their default place, the drawing's top-left corner.
     */
    private static boolean placed;
    /** What controls() wants shown for the pill and the play button (shown once placed). */
    private static int pillWant = View.INVISIBLE, playWant = View.INVISIBLE;
    /** The pair the sheet was laid out for (SteadyLayout.newPair), and how many times it was laid out again. */
    private static String layoutPair;
    private static int layoutGen;
    /** The card holding the sheet (its height only grows while one pair shows: SteadyLayout). */
    private static LinearLayout sheet;

    private static TextView sub, msg, clock, note, play, pill, workText, lock, reset, badge, winReset, customToggle;
    private static LinearLayout songOut, songIn, work, customBox;
    private static android.widget.ProgressBar workBar;
    private static MixView view;
    private static final TextView[] presetChips = new TextView[PRESETS.length], matchChips = new TextView[MATCH.length],
            laneChips = new TextView[LANES.length], nudgeChips = new TextView[4];
    private static String songsSig = "";
    /** A refusal or a limit hit by the last edit, shown until the next one. */
    private static String refusedNote = "";
    /** The play button's mode (§14 rule 6): "preview", "stop", "resume", or "" (hidden). */
    private static String playMode = "";
    /** ▶ and ■ as text, never a colour emoji (U+FE0E). */
    private static final String PLAY_GLYPH = "▶︎", STOP_GLYPH = "■︎";
    /** Our own ■ or ▶ held on the button until the session reads it (§14 rule 6). */
    private static final Overview.PlayHold playHold = new Overview.PlayHold();
    private static long tagsAt;
    private static String tagsSig = "";
    private static final Map<String, Bitmap> covers = new HashMap<>();
    // the drawing (editor.md §10 rule 6): its row, the curve chosen, a point under the finger, undo
    private static LinearLayout drawRow;
    private static final TextView[] curveChips = new TextView[DrawEdit.KEYS.length + 1];
    private static EditText repFrom, repLen;
    /** B's late entry (mix-file.md rule 2): "B in after N s" by the window's nudges. */
    private static EditText lateField;
    private static TextView repUnit, undoChip;
    /** The curve being drawn (a DrawEdit key), null: none chosen (Done), the frame moves the window. */
    private static String drawKey;
    /** The pair the curve was chosen on. */
    private static String drawPair;
    private static PointDrag pdrag;
    /** Draw picked on a loop mix: Custom first, the drawing once the blend is planned for this pair. */
    private static String pendingDrawPair;
    private static int pendingDrawLane;
    private static final DrawEdit.Undo undo = new DrawEdit.Undo();

    private MixOverview() {
    }

    static void show(Activity a) {
        // a dialog on an activity going away throws BadTokenException
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        // a dialog of an activity that was destroyed while it showed never gets its dismiss
        if (dialog != null && owner != null && owner.isDestroyed()) forget();
        if (dialog != null && dialog.isShowing()) return;
        owner = a;
        Log.i(TAG, "overview opened");
        Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        int p = dp(a, 18);
        card.setPadding(p, p, p, p);
        GradientDrawable bg = new GradientDrawable();
        // editor.md §14 rule 1: Spotify's editor screen, corners 16 dp, no border
        bg.setColor(CARD);
        bg.setCornerRadius(dp(a, 16));

        // head: title, the Custom badge, what the mix is, close
        LinearLayout head = new LinearLayout(a);
        head.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titles = new LinearLayout(a);
        titles.setOrientation(LinearLayout.VERTICAL);
        LinearLayout titleRow = new LinearLayout(a);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.addView(text(a, "Automix v2", 20, 0xFFFFFFFF, true));
        badge = text(a, "Custom", 11, 0xFFFFFFFF, true);
        badge.setPadding(dp(a, 8), dp(a, 2), dp(a, 8), dp(a, 2));
        GradientDrawable bb = new GradientDrawable();
        bb.setCornerRadius(dp(a, 10));
        bb.setColor(0x33FFFFFF);
        badge.setBackground(bb);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bl.leftMargin = dp(a, 8);
        titleRow.addView(badge, bl);
        badge.setVisibility(View.GONE);
        titles.addView(titleRow);
        sub = text(a, "", 13, 0xFFB3B3B3, false);
        titles.addView(sub);
        head.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView close = text(a, "×", 26, 0xCCFFFFFF, false);
        close.setPadding(dp(a, 12), 0, dp(a, 4), 0);
        close.setOnClickListener(v -> d.dismiss());
        close.setContentDescription("Close");
        // at the head's top, not centred on it: a subtitle on more lines doesn't move it down
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cl.gravity = Gravity.TOP;
        head.addView(close, cl);
        card.addView(head);

        // editor.md §14 rule 2: the playing song's row above the waveforms, the next song's below
        songOut = songRow(a, dp(a, 14), dp(a, 8));
        card.addView(songOut, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // the well: the drawing, or why there is none; the play button and the length pill over it
        android.widget.FrameLayout well = new android.widget.FrameLayout(a);
        // room under the drawing for the half of the pill below the window's bottom edge (rule 7)
        // (not clipped to the padding: the pill's lower half is drawn in it; clipped there, only the top
        // half of its text showed)
        well.setPadding(0, 0, 0, dp(a, 18));
        well.setClipChildren(false);
        well.setClipToPadding(false);
        view = new MixView(a);
        well.addView(view, new android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 200)));
        msg = text(a, "", 14, 0xFFB3B3B3, false);
        msg.setGravity(Gravity.CENTER);
        well.addView(msg, new android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 200)));
        // §14 rule 6: Spotify's rounded play button on the window, the Preview of §6 (■ pauses near and in the mix)
        play = text(a, PLAY_GLYPH, 15, 0xFFFFFFFF, false);
        play.setGravity(Gravity.CENTER);
        play.setIncludeFontPadding(false);
        GradientDrawable pb = new GradientDrawable();
        pb.setColor(PLAY_BG);
        pb.setCornerRadius(dp(a, 12));
        play.setBackground(pb);
        play.setOnClickListener(v -> playPressed());
        play.setVisibility(View.INVISIBLE);
        well.addView(play, new android.widget.FrameLayout.LayoutParams(dp(a, 44), dp(a, 30)));
        // §14 rule 7: the length pill on the window's bottom edge, the length choices of §6
        pill = text(a, "Auto", 12, 0xFFFFFFFF, true);
        pill.setSingleLine();
        pill.setPadding(dp(a, 14), dp(a, 4), dp(a, 10), dp(a, 4));
        GradientDrawable lb = new GradientDrawable();
        lb.setColor(PILL_BG);
        lb.setCornerRadius(dp(a, 999));
        pill.setBackground(lb);
        Chevron chev = new Chevron(dp(a, 1.3f));
        chev.setBounds(0, 0, dp(a, 12), dp(a, 12));
        pill.setCompoundDrawablesRelative(null, null, chev, null);
        pill.setCompoundDrawablePadding(dp(a, 6));
        pill.setContentDescription("Length");
        pill.setOnClickListener(MixOverview::pickLength);
        pill.setVisibility(View.INVISIBLE);
        well.addView(pill, new android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(well);
        songIn = songRow(a, 0, 0);
        card.addView(songIn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // work still running for the pair: which song is analysed, and how far
        work = new LinearLayout(a);
        work.setOrientation(LinearLayout.VERTICAL);
        work.setPadding(0, dp(a, 8), 0, 0);
        workText = text(a, "", 12, 0xE6FFFFFF, false);
        work.addView(workText);
        workBar = new android.widget.ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        workBar.setMax(1000);
        workBar.setProgressTintList(android.content.res.ColorStateList.valueOf(FRAME));
        workBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0x33FFFFFF));
        workBar.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(FRAME));
        LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 6));
        wl.topMargin = dp(a, 4);
        work.addView(workBar, wl);
        work.setVisibility(View.GONE);
        card.addView(work, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // legend and the clock
        LinearLayout legend = new LinearLayout(a);
        legend.setGravity(Gravity.CENTER_VERTICAL);
        legend.setPadding(0, dp(a, 8), 0, dp(a, 6));
        // §14 rule 10: the bands as squares (the mid band in its edge colour, the one that reads at
        // this size), the lanes as Spotify's short vertical bars
        int[] keys = {LOW, MID_EDGE, HIGH, VOLUME, EQ, EFFECT, FX};
        String[] names = {"Low", "Mid", "High", "Volume", "EQ", "Filter", "Effects"};
        for (int i = 0; i < keys.length; i++) {
            View sw = i < 3 ? swatch(a, keys[i], 9, 9) : laneBar(a, keys[i]);
            ((LinearLayout.LayoutParams) sw.getLayoutParams()).rightMargin = dp(a, 4);
            legend.addView(sw);
            TextView t = text(a, names[i], 11, 0xFFB3B3B3, false);
            t.setPadding(0, 0, dp(a, 7), 0);
            legend.addView(t);
        }
        // the legend scrolls sideways rather than clipping at a large font size, and the clock has its own
        // line: sharing the legend's row, a phone's font left it one letter wide, wrapping into a tall
        // column that pushed the edit far below the drawing
        android.widget.HorizontalScrollView legendScroll = new android.widget.HorizontalScrollView(a);
        legendScroll.setHorizontalScrollBarEnabled(false);
        legendScroll.addView(legend);
        card.addView(legendScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        clock = text(a, "", 12, 0xE6FFFFFF, false);
        clock.setGravity(Gravity.END);
        clock.setSingleLine(true);
        clock.setEllipsize(android.text.TextUtils.TruncateAt.END);
        card.addView(clock, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // the pair's edit (editor.md): preset, its lanes, beat match, length, window
        card.addView(chipRow(a, "Preset", PRESETS.length, i -> PRESET_NAMES[i], presetChips, MixOverview::pickPreset));
        // the first chip reads "Auto · <what the planner chose>": as wide as its widest name, so the
        // chips after it stay where they are when the name changes
        TextView first = presetChips[0];
        String widest = SteadyLayout.widest(Overview.AUTO_NAMES, x -> first.getPaint().measureText(x));
        first.setGravity(Gravity.CENTER);
        first.setMinWidth((int) Math.ceil(first.getPaint().measureText(widest)) + first.getPaddingLeft() + first.getPaddingRight());
        customToggle = text(a, "Customize ▸", 13, 0xFFB3B3B3, true);
        customToggle.setPadding(0, dp(a, 8), 0, dp(a, 2));
        customToggle.setOnClickListener(v -> {
            boolean open = customBox.getVisibility() != View.VISIBLE;
            if (!open) card.setMinimumHeight(0); // the user folded it away: the sheet may shrink
            customBox.setVisibility(open ? View.VISIBLE : View.GONE);
            customToggle.setText(open ? "Customize ▾" : "Customize ▸");
        });
        card.addView(customToggle);
        customBox = new LinearLayout(a);
        customBox.setOrientation(LinearLayout.VERTICAL);
        customBox.setVisibility(View.GONE);
        for (int k = 0; k < LANES.length; k++) {
            LinearLayout row = new LinearLayout(a);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(a, 4), 0, 0);
            // §14 rule 10: each lane row leads with its vertical bar
            View bar = laneBar(a, LANE_COLORS[k]);
            ((LinearLayout.LayoutParams) bar.getLayoutParams()).rightMargin = dp(a, 8);
            row.addView(bar);
            TextView l = text(a, LANE_TITLES[k], 13, 0xE6FFFFFF, true);
            row.addView(l, new LinearLayout.LayoutParams(dp(a, 64), ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView c = chip(a, "…");
            int lane = k;
            c.setOnClickListener(v -> {
                if (!v.isEnabled()) return;
                PopupMenu menu = new PopupMenu(v.getContext(), v);
                final String pair = Automix.overview().pairKey;
                List<String> opts = MixOverride.options(LANES[lane]);
                for (int i = 0; i < opts.size(); i++) menu.getMenu().add(0, i, i, shapeName(opts.get(i)));
                // (Looping is shapes only: no Draw, editor.md §13)
                if (lane < MixOverride.LANE_COUNT) menu.getMenu().add(0, opts.size(), opts.size(), "Draw…");
                menu.setOnMenuItemClickListener(item -> {
                    if (current(pair) == null) return true;
                    if (item.getItemId() == opts.size()) startDraw(lane);
                    else pickLane(lane, opts.get(item.getItemId()));
                    return true;
                });
                menu.show();
            });
            laneChips[k] = c;
            row.addView(c);
            customBox.addView(row);
        }
        card.addView(customBox);
        card.addView(drawTools(a));
        card.addView(chipRow(a, "Beat match", MATCH.length, i -> MATCH_NAMES[i], matchChips, i -> {
            MixOverride o = current();
            if (o == null) return;
            // Auto on an imported mix is saved as "auto": left out, it would beat-match as Sync (mix-file.md rule 6)
            String match = i != 0 ? MATCH[i] : o.imported() ? "auto" : null;
            if ((match == null ? "auto" : match).equals(o.beatMatchOf())) return;
            // (a build-up's window is where the next song drops: another beat match is Auto's to build)
            toAuto(o, () -> {
                MixOverride now = current();
                if (now == null) return;
                RollEdit.toAuto(now);
                now.beatMatch = match;
                save(now);
            });
        }));
        // (the length is the pill on the window: §14 rule 7)
        // the window: nudges of each song, and back to where the planner puts it
        LinearLayout win = new LinearLayout(a);
        win.setGravity(Gravity.CENTER_VERTICAL);
        win.setPadding(0, dp(a, 6), 0, 0);
        win.addView(text(a, "Window", 13, 0xFFB3B3B3, false), new LinearLayout.LayoutParams(dp(a, 64), ViewGroup.LayoutParams.WRAP_CONTENT));
        HorizontalScrollView ws = new HorizontalScrollView(a);
        ws.setHorizontalScrollBarEnabled(false);
        LinearLayout wc = new LinearLayout(a);
        String[] nudgeNames = {"A −10 ms", "A +10 ms", "B −10 ms", "B +10 ms"};
        for (int i = 0; i < 4; i++) {
            TextView c = chip(a, nudgeNames[i]);
            int k = i;
            c.setOnClickListener(v -> {
                if (v.isEnabled()) nudge(k < 2, k % 2 == 0 ? -1 : 1);
            });
            nudgeChips[i] = c;
            wc.addView(c, chipLp(a));
        }
        winReset = chip(a, "Auto");
        winReset.setOnClickListener(v -> {
            MixOverride o = current();
            if (o == null || !v.isEnabled()) return;
            lateDone();
            toAuto(o, () -> {
                MixOverride now = current();
                if (now == null) return;
                RollEdit.toAuto(now);
                now.out = null;
                now.in = null;
                save(now);
            });
        });
        wc.addView(winReset, chipLp(a));
        // B's late entry (mix-file.md rule 2): a number field by the nudges, 0 clears it
        wc.addView(text(a, "  B in after ", 13, 0xE6FFFFFF, false));
        lateField = numberField(a, "0", "Seconds into the mix before the next song comes in; 0: with the mix");
        lateField.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        lateField.setOnEditorActionListener((v, id, ev) -> {
            v.clearFocus();   // (the listener below saves it)
            return false;
        });
        lateField.setOnFocusChangeListener((v, has) -> {
            if (has) {
                latePair = Automix.overview().pairKey;
                lateWas = lateField.getText().toString();
            } else if (current(latePair) != null) setLate(number(lateField));
        });
        wc.addView(lateField, new LinearLayout.LayoutParams(dp(a, 52), ViewGroup.LayoutParams.WRAP_CONTENT));
        wc.addView(text(a, " s", 13, 0xE6FFFFFF, false));
        ws.addView(wc);
        win.addView(ws, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(win);

        LinearLayout actions = new LinearLayout(a);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setPadding(0, dp(a, 10), 0, 0);
        // (Preview is the play button on the window: §14 rule 6)
        lock = chip(a, "Lock");
        lock.setOnClickListener(v -> {
            MixOverride o = current();
            if (o == null || !v.isEnabled()) return;
            o.lock = !o.lock;
            save(o);
        });
        actions.addView(lock, chipLp(a));
        reset = chip(a, "Reset");
        reset.setContentDescription("Reset to Auto");
        reset.setOnClickListener(v -> {
            if (v.isEnabled()) lateDone();
            Overview s = Automix.overview();
            if (s.pairKey != null && v.isEnabled()) {
                refusedNote = "";
                pendingDrawPair = null;   // a Draw asked before Reset: Auto's next blend isn't drawn
                undo.pushWhole(s.pairKey, s.override);
                Automix.setOverride(s.pairKey, null);
                if (view != null) view.sig = "";
            }
        });
        actions.addView(reset, chipLp(a));
        card.addView(actions);
        note = text(a, "", 12, 0xFFB3B3B3, false);
        note.setPadding(0, dp(a, 8), 0, 0);
        // three lines kept from the start: a note that first wraps would lift the chips above it
        // (the sheet sits on the bottom), and folding Customize lets the sheet's height go
        note.setMinLines(3);
        card.addView(note);

        // mix-file.md rule 9: the Mix files row at the foot (Import…, Export, Play these mixes), as
        // in Settings > Automix; its result line under it
        LinearLayout files = new LinearLayout(a);
        files.setGravity(Gravity.CENTER_VERTICAL);
        files.setPadding(0, dp(a, 6), 0, 0);
        TextView filesChip = chip(a, "Mix files…");
        filesChip.setOnClickListener(v -> {
            Activity at = owner;
            if (at != null) app.ayham.extension.music.automix.MixFilesPreference.showMenu(at);
        });
        files.addView(filesChip, chipLp(a));
        filesResult = text(a, "", 12, 0xFFB3B3B3, false);
        filesResult.setPadding(dp(a, 4), 0, 0, 0);
        files.addView(filesResult, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(files);
        showFilesResult();
        app.ayham.extension.music.automix.MixFilesPreference.changed = MixOverview::showFilesResult;
        Automix.replaced = undo::pushWhole;   // an import over this pair's edit: Undo brings it back (editor.md §10)

        // best-mix.md rule 1: the Queue row (Best Mix order, Restore order), its line under it
        LinearLayout queue = new LinearLayout(a);
        queue.setGravity(Gravity.CENTER_VERTICAL);
        queue.setPadding(0, dp(a, 6), 0, 0);
        bestChip = chip(a, "Best Mix order");
        bestChip.setOnClickListener(v -> {
            if (!v.isEnabled()) return;
            enable(bestChip, false);
            enable(restoreChip, false);
            queueProgress("Sorting…");
            QueueOrder.bestMix(MixOverview::showQueueResult);
        });
        queue.addView(bestChip, chipLp(a));
        restoreChip = chip(a, "Restore order");
        restoreChip.setOnClickListener(v -> {
            if (!v.isEnabled()) return;
            enable(bestChip, false);
            enable(restoreChip, false);
            queueProgress("Restoring…");
            QueueOrder.restore(MixOverview::showQueueResult);
        });
        queue.addView(restoreChip, chipLp(a));
        card.addView(queue);
        // analyse-queue.md rule 6: "Analyse the queue", the same chip stops it; its note in the queue row's line
        LinearLayout analyse = new LinearLayout(a);
        analyse.setGravity(Gravity.CENTER_VERTICAL);
        analyse.setPadding(0, dp(a, 6), 0, 0);
        analyseChip = chip(a, "Analyse the queue");
        analyseChip.setOnClickListener(v -> {
            if (!v.isEnabled()) return;
            if (!app.ayham.extension.music.automix.AnalyseQueue.running()) queueProgress("Reading the queue…");
            app.ayham.extension.music.automix.AnalyseQueue.press(MixOverview::showQueueResult);
            showQueueChips();
        });
        analyse.addView(analyseChip, chipLp(a));
        card.addView(analyse);
        // a line about a queue no longer playing (another song now, nothing to restore) is not shown again
        if (!QueueOrder.busy() && lastQueueFor != null && !lastQueueFor.equals(Automix.currentId()) && !QueueOrder.canRestore()) {
            lastQueueResult = QUEUE_HINT;
            lastQueueFor = null;
        }
        // best-mix.md rule 9.7: while it keeps going, its latest line (a block added, or why it stopped)
        if (QueueOrder.canRestore() && QueueOrder.note() != null) lastQueueResult = QueueOrder.note();
        QueueOrder.noted = MixOverview::showQueueResult;
        // analyse-queue.md rule 7: reopened during a run, its count again
        if (app.ayham.extension.music.automix.AnalyseQueue.running() && app.ayham.extension.music.automix.AnalyseQueue.note() != null)
            lastQueueResult = app.ayham.extension.music.automix.AnalyseQueue.note();
        app.ayham.extension.music.automix.AnalyseQueue.noted = MixOverview::showQueueResult;
        queueResult = text(a, lastQueueResult, 12, 0xFFB3B3B3, false);
        queueResult.setPadding(0, dp(a, 4), 0, 0);
        card.addView(queueResult);
        showQueueChips();

        // the sheet sits on the bottom: it only grows while open, so nothing in it moves down under a
        // finger when a shorter note or warning comes (SteadyLayout)
        // (a hold posted before the sheet was laid out again for another pair is dropped: newLayout)
        card.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int keep = SteadyLayout.hold(v.getMinimumHeight(), b - t), gen = layoutGen;
            if (keep != v.getMinimumHeight()) v.post(() -> {
                if (gen == layoutGen) v.setMinimumHeight(keep);
            });
        });
        sub.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int keep = SteadyLayout.hold(v.getMinimumHeight(), b - t), gen = layoutGen;
            if (keep != v.getMinimumHeight()) v.post(() -> {
                if (gen == layoutGen) v.setMinimumHeight(keep);
            });
        });
        sheet = card;

        // a tall editor on a short screen scrolls; the drawing keeps its drags (MixView asks the parent)
        ScrollView scroll = new ScrollView(a);
        scroll.setBackground(bg);
        scroll.setClipToOutline(true);
        scroll.addView(card);
        d.setContentView(scroll);
        d.setCanceledOnTouchOutside(true);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(a.getResources().getDisplayMetrics().widthPixels - 2 * dp(a, 12), WindowManager.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.BOTTOM);
            w.getAttributes().y = dp(a, 24);
        }
        d.setOnDismissListener(x -> {
            if (dialog == d) {
                // closing never takes the focus off the field: what was typed is saved here
                EditText f = lateField;
                if (f != null && f.hasFocus() && !TextUtils.equals(lateWas, f.getText()) && current(latePair) != null) setLate(number(f));
                forget();
            }
            Log.i(TAG, "overview closed");
        });
        // the play button and the pill are put on the window just before each draw, from the drawing's
        // laid-out width (not from the last frame's): the first frame has them in place, never at the
        // drawing's top-left corner while the window's place is not known yet
        MixView mv = view;
        view.getViewTreeObserver().addOnPreDrawListener(() -> {
            if (view == mv && mv.s != null) place(mv.s);
            return true;
        });
        dialog = d;
        songsSig = "";
        refusedNote = "";
        playMode = "";
        placed = false;
        layoutPair = null;
        pillWant = playWant = View.INVISIBLE;
        // the sheet filled before its first layout (rows, texts, chips): it is laid out once, as it
        // stays, rather than first without them and then again
        try {
            render(Automix.overview());
        } catch (Throwable t) {
            Log.w(TAG, "overview first frame failed", t);
        }
        d.show();
        main.post(MixOverview::frame);
    }

    private static LinearLayout.LayoutParams chipLp(Context a) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(a, 5);
        return lp;
    }

    /** "Center bass swap" from centerBassSwap. */
    static String shapeName(String id) {
        // Spotify's names where it has the shape (editor.md §2, spotify-mixes.md rule 4)
        switch (id) {
            case "none": return "None";
            case "centerCut": return "Center cut";
            case "smooth": return "Smooth crossfade";
            case "fadeIn1BarCutOut": return "Fade in 1 bar cut out";
            case "overlap1BarCutOut": return "Overlap 1 bar cut out";
            case "threeBandFade": return "3-band fade";
            case "hpIn": return "High pass filter in";
            case "hpOut": return "High pass filter out";
            case "hpBoth": return "High pass filter in high pass filter out";
            case "lpIn": return "Low pass filter in";
            case "lpOut": return "Low pass filter out";
            case "lpBoth": return "Low pass filter in low pass filter out";
            case "hpInLpOut": return "High pass filter in low pass filter out";
            case "lpInHpOut": return "Low pass filter in high pass filter out";
            case "hpHalfOut": return "High-pass filter half out";
            case "echo1CutEnd": return "Echo 1 cut end";
            case "echo34CutEnd": return "Echo ¾ cut end";
            case "echoHalfCutEnd": return "Echo ½ cut end";
            case "echo1OutEnd": return "Echo 1 out end";
            case "echo34OutEnd": return "Echo ¾ out end";
            case "echoHalfOutEnd": return "Echo ½ out end";
            case "delay34CutEnd": return "Delay ¾ cut end";
            case "delayHalfCutEnd": return "Delay ½ cut end";
            case "loop1": return "1 beat loop";
            case "loop2": return "2 beat loop";
            case "loop4": return "4 beat loop";
            case "loop8": return "8 beat loop";
            case "loop16": return "16 beat loop";
            case MixOverride.DRAW: return "Drawn";
            default:
                StringBuilder b = new StringBuilder();
                for (char ch : id.toCharArray()) {
                    if (Character.isUpperCase(ch)) b.append(' ').append(Character.toLowerCase(ch));
                    else b.append(b.length() == 0 ? Character.toUpperCase(ch) : ch);
                }
                return b.toString();
        }
    }

    private interface IntFn<T> {
        T at(int i);
    }

    private interface IntAct {
        void at(int i);
    }

    private static View chipRow(Activity a, String label, int n, IntFn<String> names, TextView[] into, IntAct onPick) {
        LinearLayout row = new LinearLayout(a);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(a, 6), 0, 0);
        TextView l = text(a, label, 13, 0xFFB3B3B3, false);
        row.addView(l, new LinearLayout.LayoutParams(dp(a, 64), ViewGroup.LayoutParams.WRAP_CONTENT));
        HorizontalScrollView scroll = new HorizontalScrollView(a);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(a);
        for (int i = 0; i < n; i++) {
            TextView c = chip(a, names.at(i));
            int k = i;
            c.setOnClickListener(v -> {
                if (v.isEnabled()) onPick.at(k);
            });
            chips.addView(c, chipLp(a));
            into[i] = c;
        }
        scroll.addView(chips);
        row.addView(scroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return row;
    }

    /** The Mix files row's result line: the last import or export (MixFilesPreference). */
    private static TextView filesResult;

    /** The Queue row (best-mix.md): its chips, and the last sort's or restore's line (kept while the app runs). */
    private static TextView bestChip, restoreChip, queueResult;
    /** analyse-queue.md rule 6: "Analyse the queue" / "Stop analysing". */
    private static TextView analyseChip;
    private static final String QUEUE_HINT = "Put the playlist's songs in the order that mixes best, 50 at a time, adding more as the queue runs low.";
    private static String lastQueueResult = QUEUE_HINT;
    /** The song playing when the last line came (null: the hint). */
    private static String lastQueueFor;

    /** The line while a sort or restore runs, kept so the sheet opened again meanwhile shows it too. */
    private static void queueProgress(String line) {
        lastQueueResult = line;
        lastQueueFor = null;
        if (queueResult != null) queueResult.setText(line);
    }

    private static void showQueueResult(String line) {
        lastQueueResult = line;
        lastQueueFor = Automix.currentId();
        if (queueResult != null) queueResult.setText(line);
        showQueueChips();
    }

    private static void showQueueChips() {
        boolean idle = !QueueOrder.busy();
        if (bestChip != null) enable(bestChip, idle);
        if (restoreChip != null) enable(restoreChip, idle && QueueOrder.canRestore());
        if (analyseChip != null) {
            boolean on = app.ayham.extension.music.automix.AnalyseQueue.running();
            analyseChip.setText(on ? "Stop analysing" : "Analyse the queue");
            enable(analyseChip, !app.ayham.extension.music.automix.AnalyseQueue.stopping());
        }
    }

    private static void showFilesResult() {
        TextView t = filesResult;
        if (t == null) return;
        String r = app.ayham.extension.music.automix.MixFilesPreference.lastResult();
        t.setText(r != null ? r : "Import a mix file (.json, a .zip with voice and drum parts, or a Spotify mix export), or export your edits.");
    }

    private static TextView chip(Context a, String label) {
        TextView c = text(a, label, 13, 0xFFFFFFFF, true);
        c.setPadding(dp(a, 10), dp(a, 7), dp(a, 10), dp(a, 7));
        lit(c, false);
        return c;
    }

    /** §14 rule 10: Spotify's rounded-rectangle chips, the chosen one white with black text. */
    private static void lit(TextView c, boolean on) {
        Boolean want = on;
        if (want.equals(c.getTag())) return;
        c.setTag(want);
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(c.getContext(), 8));
        g.setColor(on ? 0xFFFFFFFF : CHIP_BG);
        c.setBackground(g);
        c.setTextColor(on ? 0xFF000000 : 0xFFFFFFFF);
    }

    /** A rounded swatch [w] x [h] dp in [color]. */
    private static View swatch(Context a, int color, float w, float h) {
        View v = new View(a);
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(a, 2));
        v.setBackground(g);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(a, w), dp(a, h)));
        return v;
    }

    /** A lane's swatch: Spotify's short vertical bar in its lane list (§14 rule 10). */
    private static View laneBar(Context a, int color) {
        return swatch(a, color, 3, 12);
    }

    /** [color] at 25% over the card, made opaque (§14 rule 3: the parts of a song not heard). */
    static int dim(int color) {
        int r = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int c = (color >> shift) & 0xFF, k = (CARD >> shift) & 0xFF;
            r |= Math.round(c * OUTSIDE_ALPHA + k * (1 - OUTSIDE_ALPHA)) << shift;
        }
        return 0xFF000000 | r;
    }

    /** Spotify's thin ⌄ beside the pill's text (§14 rule 7), drawn rather than a font's heavy glyph. */
    private static final class Chevron extends android.graphics.drawable.Drawable {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Chevron(float stroke) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(stroke);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setColor(0xFFFFFFFF);
        }

        @Override
        public void draw(Canvas c) {
            android.graphics.Rect b = getBounds();
            float u = b.width() / 12f;
            Path path = new Path();
            path.moveTo(b.left + 2.5f * u, b.top + 4.5f * u);
            path.lineTo(b.left + 6 * u, b.top + 8 * u);
            path.lineTo(b.left + 9.5f * u, b.top + 4.5f * u);
            c.drawPath(path, p);
        }

        @Override
        public void setAlpha(int alpha) {
            p.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter cf) {
            p.setColorFilter(cf);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /** The length pill's choices (§6): Auto, 2 to 32 bars; a loop mix sets its own length, so only Auto. */
    private static void pickLength(View v) {
        Overview s = Automix.overview();
        if (!v.isEnabled() || s.pairKey == null || s.toId == null) return;
        MixOverride ov = s.override;
        String preset = ov != null && ov.preset != null ? ov.preset : "auto";
        boolean isLoop = preset.equals("loop") || (preset.equals("auto") && s.why == null && "loop".equals(s.style()));
        PopupMenu menu = new PopupMenu(v.getContext(), v);
        for (int i = 0; i < BARS.length; i++) {
            String label = BARS[i] == 0 ? s.pillText(null) : BARS[i] + " bars";
            if (BARS[i] == 0 && !label.startsWith("Auto")) label = "Auto · " + label;
            menu.getMenu().add(0, i, i, label).setEnabled(!(isLoop && BARS[i] != 0));
        }
        final String pair = s.pairKey;
        menu.setOnMenuItemClickListener(item -> {
            MixOverride o = current(pair);
            int bars = BARS[item.getItemId()];
            if (o != null && o.bars != bars) toAuto(o, () -> {
                MixOverride now = current();
                if (now == null) return;
                RollEdit.toAuto(now);
                now.bars = bars;
                save(now);
            });
            return true;
        });
        menu.show();
    }

    /**
     * The play button (§14 rule 6): Preview jumps to just before the mix; ■ near or in the mix pauses
     * (a mix that is heard through our engine, as the player's own button stops it); ▶ resumes.
     */
    private static void playPressed() {
        switch (playMode) {
            case "preview": {
                Overview s = Automix.overview();
                // seeks once the mix is built (10 s before it is heard), else the old jump
                if (s.why == null && s.editable && s.previewAt > 0) Automix.preview(s);
                break;
            }
            case "stop":
                if (!Automix.pauseMix()) Automix.playerPlay(false);
                playHold.set(true, android.os.SystemClock.uptimeMillis());
                break;
            case "resume":
                Automix.playerPlay(true);
                playHold.set(false, android.os.SystemClock.uptimeMillis());
                break;
            default:
        }
    }

    /** The play button's mode now: "preview", "stop", "resume", or "" (not shown); Overview.playMode. */
    private static String playModeOf(Overview s) {
        // a loop mix holds YT's player paused while it is heard: the engine says whether a mix plays;
        // our own press is held until the session reads it (a second tap meanwhile acted on the old state)
        boolean paused = !Automix.mixHeard() && PlayerScreen.sessionPaused();
        return s.playMode(playHold.paused(paused, android.os.SystemClock.uptimeMillis()));
    }

    private static void enable(TextView c, boolean on) {
        c.setEnabled(on);
        c.setAlpha(on ? 1f : 0.35f);
    }

    private static TextView text(Context a, String s, float sp, int color, boolean bold) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    static int dp(Context a, float v) {
        return Math.round(v * a.getResources().getDisplayMetrics().density);
    }

    // ---------------------------------------------------------------------------------------------
    // the edit (editor.md §1, §2): merged into what is saved; the planner gets it on its next tick

    /** The pair a menu, a question or the "B in after" field was opened on, still showing: its mix; else null (the song changed). */
    private static MixOverride current(String pair) {
        return pair != null && pair.equals(Automix.overview().pairKey) ? current() : null;
    }

    /** The pair whose late entry is being typed. */
    private static String latePair;
    /** The field's text when typing in it began: closing the sheet saves it only if it was changed. */
    private static String lateWas;

    /** The late entry being typed saved now: a reset doesn't take the focus off the field, and closing would save it after the reset. */
    private static void lateDone() {
        if (lateField != null && lateField.hasFocus()) lateField.clearFocus();
    }

    /** The pair's override to edit (a fresh one when Auto), or null when there is no pair. */
    private static MixOverride current() {
        Overview s = Automix.overview();
        if (s.pairKey == null || s.toId == null) return null;
        return s.override != null ? s.override : new MixOverride();
    }

    private static void save(MixOverride o) {
        save(Automix.overview().pairKey, o);
    }

    /** [o] saved for [pairKey] (a drag saves for the pair it started on). */
    private static void save(String pairKey, MixOverride o) {
        if (pairKey == null) return;
        if (o.loop()) {
            o.bars = 0;
            o.out = null;
            o.in = null;
        }
        String r = Automix.setOverride(pairKey, o);
        refusedNote = r != null ? r : "";
        if (view != null) view.sig = "";
    }

    /** A preset picked: keeps the window and the length (Spotify does the same); drops a migrated family. */
    private static void pickPreset(int i) {
        MixOverride o = current();
        if (o == null) return;
        String p = PRESETS[i];
        // a preset other than Custom drops the drawn lanes: asked first, and Undo brings them back
        if (!p.equals("custom") && o.hasDrawing() && !p.equals(o.preset)) {
            int drawn = 0;
            String pair = Automix.overview().pairKey;
            for (int lane = 0; lane < MixOverride.LANE_COUNT; lane++) if (drawingOf(o, lane) != null && !seeded(pair, o, lane)) drawn++;
            if (drawn == 0) {
                applyPreset(o, p);
                return;
            }
            confirmReplace(drawn, (drawn > 1 ? "The drawn lanes are" : "The drawn lane is") + " replaced by " + PRESET_NAMES[i] + ".", () -> {
                MixOverride now = current(pair);
                if (now == null) return;
                undo.push(Automix.overview().pairKey, now, now.bars);
                drawKey = null;
                applyPreset(now, p);
            });
            return;
        }
        applyPreset(o, p);
    }

    private static void applyPreset(MixOverride o, String p) {
        MixOverride roll = p.equals("custom") ? rollSeed(Automix.overview(), o) : null;
        if (roll != null) {
            save(roll);
            return;
        }
        if (!p.equals("custom")) RollEdit.presetPicked(o, p.equals("auto"));
        o.family = null;
        if (p.equals("custom")) {
            keepPlace(Automix.overview(), o);
            String[] l = lanesNow(o);
            for (int k = 0; k < l.length; k++) o.setLane(k, l[k]);
        }
        o.preset = p.equals("auto") ? null : p;
        // a preset picked (Auto too) replaces a retired one: its note goes
        o.retiredPreset = null;
        // (Loop: the loop decks do their own tempo ramp, editor.md §2)
        if (p.equals("loop")) o.beatMatch = null;
        save(o);
    }

    /** A lane edited: the preset becomes custom, with the lanes it had. */
    private static void pickLane(int lane, String shape) {
        MixOverride o = current();
        if (o == null) return;
        // a shape over a drawing replaces its points: asked first, and Undo brings them back
        if (drawingOf(o, lane) != null && !seeded(Automix.overview().pairKey, o, lane)) {
            final String pair = Automix.overview().pairKey;
            confirmReplace(1, "The drawn " + LANE_TITLES[lane] + " lane is replaced by " + shapeName(shape) + ".", () -> {
                MixOverride now = current(pair);
                if (now == null) return;
                undo.push(Automix.overview().pairKey, now, now.bars);
                if (drawKey != null && DrawEdit.laneOf(drawKey) == lane) drawKey = null;
                applyLane(now, lane, shape);
            });
            return;
        }
        applyLane(o, lane, shape);
    }

    private static void applyLane(MixOverride o, int lane, String shape) {
        MixOverride roll = rollSeed(Automix.overview(), o);
        if (roll != null) o = roll;
        else keepPlace(Automix.overview(), o);
        String[] l = lanesNow(o);
        l[lane] = shape;
        o.family = null;
        o.preset = "custom";
        o.drawn = o.drawn.clone();
        if (lane < MixOverride.LANE_COUNT) o.drawn[lane] = null;
        for (int k = 0; k < l.length; k++) o.setLane(k, l[k]);
        save(o);
    }

    /**
     * "Replace the drawing?" ("the drawings" for more than one) before a pick drops drawn points
     * (editor.md §10 rule 6). Custom and Reset to Auto don't ask.
     */
    private static void confirmReplace(int drawings, String what, Runnable yes) {
        Activity a = owner;
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        new android.app.AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(drawings > 1 ? "Replace the drawings?" : "Replace the drawing?")
                .setMessage(what + (drawings > 1 ? " Undo brings them back." : " Undo brings it back."))
                .setPositiveButton("Replace", (x, w) -> yes.run())
                .setNegativeButton("Keep it", null)
                .show();
    }

    // ---------------------------------------------------------------------------------------------
    // drawn curves (editor.md §10, automix-overview.js startDraw .. repeat)

    /** A point under the finger: the drawing as it changes, which deck and point. */
    private static final class PointDrag {
        Overview s;
        String key;
        boolean out, moved, added;
        int i;
        MixOverride.Drawing d;
        /** The line at the press (with a point just added), and the point pressed: each move starts from them. */
        double[][] base;
        int at;
        /** Freehand: the path, and what a tap without a move makes instead (null: nothing, or why not). */
        DrawEdit.Pen pen;
        double[][] tap;
        String tapNote;
        float x0, y0;
    }

    /** The beat a drawing's x counts in, as the planner reads it (drawCtx, §10 rule 4). */
    private static final class Ctx {
        double beatSec;
        Planner.Glide glide;
        String unit;
    }

    private static Ctx ctxOf(Overview s) {
        Planner.Plan m = s.plan;
        boolean beat = !"crossfade".equals(m.style) && m.barSec > 0;
        Ctx c = new Ctx();
        // (without beat match: the planner's own drawing beat, the file's gridBpm, A's grid or 0.5 s over A's
        // playlist speed; editor.md §10 rule 4, PC audit 2026-12-16)
        c.beatSec = beat ? m.barSec / 4 : m.drawBeatSec > 0 ? m.drawBeatSec : s.outGrid != null && s.outGrid[1] > 0 ? s.outGrid[1] : 0.5;
        c.glide = beat ? m.glide : null;
        c.unit = "crossfade".equals(m.style) ? "sec" : "beat";
        return c;
    }

    /** A lane's drawing in the saved edit, or null when the lane is a shape. */
    private static MixOverride.Drawing drawingOf(MixOverride o, int lane) {
        if (o == null || !"custom".equals(o.preset) || lane >= MixOverride.LANE_COUNT) return null;
        String[] l = o.lanes();
        return l != null && MixOverride.DRAW.equals(l[lane]) ? o.drawn[lane] : null;
    }

    /** Whether the frame is for points: a curve chosen on a drawn lane of a planned blend. */
    private static boolean drawOn(Overview s) {
        return drawKey != null && s != null && s.why == null && s.toId != null && s.plan != null && s.loop == null
                && s.editable && drawingOf(s.override, DrawEdit.laneOf(drawKey)) != null;
    }

    /** Draw in a lane's dropdown: the lane's shape as points, saved, its first curve chosen (rule 6). */
    private static void startDraw(int lane) {
        Overview s = Automix.overview();
        if (s.pairKey == null || s.toId == null || s.why != null) return;
        if (s.loop != null || s.plan == null || s.plan.leadSec > 0) {
            // on a loop mix or a quiet opening (Custom can't play it): Custom first, and the drawing once that is planned
            pendingDrawPair = s.pairKey;
            pendingDrawLane = lane;
            MixOverride o = current();
            if (o == null) return;
            applyPreset(o, "custom");
            return;
        }
        MixOverride o = s.override;
        MixOverride roll = rollSeed(s, o);
        if (roll != null) {
            // (a build-up: its own lanes as drawings, with its roll, its window and its length)
            undo.push(s.pairKey, o, roll.bars);
            MixOverride.Drawing d = roll.drawn[lane];
            String[] l = roll.lanes();
            drawKey = DrawEdit.firstKey(lane);
            drawPair = s.pairKey;
            save(s.pairKey, DrawEdit.withDrawing(roll, l, lane, DrawEdit.start(lane, d, ctxOf(s).unit), roll.bars));
            return;
        }
        MixOverride.Drawing had = drawingOf(o, lane);
        drawKey = DrawEdit.firstKey(lane);
        drawPair = s.pairKey;
        if (had != null) {
            if (view != null) view.sig = "";
            return;
        }
        Ctx c = ctxOf(s);
        String cur = lanesNow(o)[lane];
        Object from = MixOverride.shapeDrawing(LANES[lane], cur, s.D, c.beatSec, c.glide, c.unit);
        saveDrawing(s, lane, DrawEdit.start(lane, from, c.unit));
    }

    /** A drawing edit saved: Custom with this lane drawn and the length shown kept, one undo step. */
    private static void saveDrawing(Overview s, int lane, MixOverride.Drawing d) {
        MixOverride o = s.override;
        int bars = DrawEdit.barsToSave(o != null ? o.bars : 0, s.plan.bars, s.plan.style);
        MixOverride c = DrawEdit.withDrawing(o, lanesNow(o), lane, d, bars), at = o != null ? o.copy() : new MixOverride();
        boolean placed = keepPlace(s, at);
        if (placed) {
            c.out = at.out;
            c.in = at.in;
        }
        undo.push(s.pairKey, o, bars, placed ? at : null);
        save(s.pairKey, c);
    }

    /**
     * The first change of the lanes keeps the mix where it is shown, at the length shown (editor.md §7): a
     * Custom mix is never searched, so without its place it would move to the song's natural end. [o]: the
     * override before the change. False: Custom or placed already, no length in bars, or mixing now.
     */
    static boolean keepPlace(Overview s, MixOverride o) {
        if ("custom".equals(o.preset) || o.out != null || o.in != null || !windowEditable(s)) return false;
        int bars = DrawEdit.barsToSave(0, s.plan.bars, s.plan.style);
        if (bars == 0) return false;
        o.out = positionOf(s, true, s.plan.mixOutTrackTime, false, false);
        o.in = positionOf(s, false, s.plan.mixInTrackTime, false, false);
        if (o.bars == 0) o.bars = bars;
        return true;
    }

    private static void undoDraw() {
        Overview s = Automix.overview();
        if (s.pairKey == null) return;
        MixOverride back = undo.undo(s.pairKey, s.override);
        if (back == null) return;
        if (drawKey != null && drawingOf(back, DrawEdit.laneOf(drawKey)) == null) drawKey = null;
        save(s.pairKey, back);
    }

    private static void repeat() {
        Overview s = Automix.overview();
        if (!drawOn(s)) return;
        double from = number(repFrom), len = number(repLen);
        int lane = DrawEdit.laneOf(drawKey);
        Ctx c = ctxOf(s);
        MixOverride.Drawing d = drawingOf(s.override, lane);
        double end = MixOverride.drawX(s.D, d.unit, c.beatSec, c.glide);
        DrawEdit.Repeated r = DrawEdit.repeat(d, drawKey, from, len, end);
        if (r.refused != null) refusedNote = r.refused;
        else if (r.d != null) saveDrawing(s, lane, r.d);
    }

    private static double number(EditText e) {
        try {
            return Double.parseDouble(e.getText().toString().trim());
        } catch (Exception x) {
            return Double.NaN;
        }
    }

    /** The drawing's row: which curve (the drawn lanes' ones, and Done), Repeat, Undo. */
    private static View drawTools(Activity a) {
        drawRow = new LinearLayout(a);
        drawRow.setOrientation(LinearLayout.VERTICAL);
        drawRow.setVisibility(View.GONE);
        String[] names = new String[DrawEdit.KEYS.length + 1];
        System.arraycopy(DrawEdit.CHIPS, 0, names, 0, DrawEdit.CHIPS.length);
        names[DrawEdit.KEYS.length] = "Done";
        drawRow.addView(chipRow(a, "Draw", names.length, i -> names[i], curveChips, i -> {
            drawKey = i < DrawEdit.KEYS.length ? DrawEdit.KEYS[i] : null;
            drawPair = Automix.overview().pairKey;
            pdrag = null;
            refusedNote = "";
            if (view != null) view.sig = "";
        }));
        LinearLayout rep = new LinearLayout(a);
        rep.setGravity(Gravity.CENTER_VERTICAL);
        rep.setPadding(0, dp(a, 6), 0, 0);
        rep.addView(text(a, "Repeat", 13, 0xFFB3B3B3, false), new LinearLayout.LayoutParams(dp(a, 64), ViewGroup.LayoutParams.WRAP_CONTENT));
        rep.addView(text(a, "from ", 13, 0xE6FFFFFF, false));
        repFrom = numberField(a, "0", "Where the part to repeat starts");
        rep.addView(repFrom, new LinearLayout.LayoutParams(dp(a, 52), ViewGroup.LayoutParams.WRAP_CONTENT));
        rep.addView(text(a, " every ", 13, 0xE6FFFFFF, false));
        repLen = numberField(a, "2", "How long it is, and how far apart the copies are");
        rep.addView(repLen, new LinearLayout.LayoutParams(dp(a, 52), ViewGroup.LayoutParams.WRAP_CONTENT));
        repUnit = text(a, " beats", 13, 0xE6FFFFFF, false);
        rep.addView(repUnit);
        HorizontalScrollView hs = new HorizontalScrollView(a);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout btns = new LinearLayout(a);
        btns.setPadding(dp(a, 6), 0, 0, 0);
        TextView go = chip(a, "Repeat");
        go.setContentDescription("Copy this part of the chosen line along the window, both songs");
        go.setOnClickListener(v -> repeat());
        btns.addView(go, chipLp(a));
        undoChip = chip(a, "Undo");
        undoChip.setOnClickListener(v -> {
            if (v.isEnabled()) undoDraw();
        });
        btns.addView(undoChip, chipLp(a));
        hs.addView(btns);
        rep.addView(hs, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        drawRow.addView(rep);
        return drawRow;
    }

    private static EditText numberField(Context a, String v, String what) {
        EditText e = new EditText(a);
        e.setText(v);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setTextColor(0xFFFFFFFF);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        e.setSingleLine();
        e.setGravity(Gravity.CENTER);
        e.setContentDescription(what);
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(FRAME));
        return e;
    }

    /** The drawing's row as the edit stands: shown with a drawn lane, its curves' chips, Undo. */
    private static void drawControls(Overview s) {
        MixOverride ov = s.override;
        // (a save replans: for a moment there is no plan, and the curve chosen stays)
        boolean blend = s.why == null && s.plan != null && s.loop == null;
        boolean shown = s.why == null && s.loop == null;
        boolean any = false;
        for (int k = 0; k < LANES.length; k++) any |= drawingOf(ov, k) != null;
        boolean show = shown && any || undo.has(String.valueOf(s.pairKey));
        if (show != (drawRow.getVisibility() == View.VISIBLE)) drawRow.setVisibility(show ? View.VISIBLE : View.GONE);
        // another pair, or the lane no longer drawn: no curve chosen
        if (drawKey != null && (!TextUtils.equals(drawPair, s.pairKey) || s.why == null && drawingOf(ov, DrawEdit.laneOf(drawKey)) == null)) drawKey = null;
        for (int i = 0; i < DrawEdit.KEYS.length; i++) {
            int lane = DrawEdit.laneOf(DrawEdit.KEYS[i]);
            TextView c = curveChips[i];
            boolean on = shown && drawingOf(ov, lane) != null;
            int vis = on ? View.VISIBLE : View.GONE;
            if (c.getVisibility() != vis) c.setVisibility(vis);
            lit(c, DrawEdit.KEYS[i].equals(drawKey));
        }
        lit(curveChips[DrawEdit.KEYS.length], drawKey == null);
        enable(undoChip, undo.has(String.valueOf(s.pairKey)));
        if (blend && drawKey != null) set(repUnit, "sec".equals(ctxOf(s).unit) ? " s" : " beats");
        // Draw picked on a loop mix or a quiet opening: started once the custom mix is planned for that pair
        if (pendingDrawPair != null && blend && !(s.plan.leadSec > 0) && s.editable && pendingDrawPair.equals(s.pairKey)) {
            pendingDrawPair = null;
            startDraw(pendingDrawLane);
        } else if (pendingDrawPair != null && !pendingDrawPair.equals(s.pairKey)) {
            pendingDrawPair = null;
        }
    }

    /** The lanes on screen: the custom ones, else the preset's, else Smooth's (automix-overview.js lanesNow). */
    private static String[] lanesNow(MixOverride o) {
        String[] l = o != null ? o.lanes() : null;
        if (l == null) {
            MixOverride smooth = new MixOverride();
            smooth.preset = "smooth";
            l = smooth.lanes();
        }
        return l.clone();
    }

    // ---------------------------------------------------------------------------------------------
    // the window (editor.md §6): each song dragged under the frame, snapped to its own grid

    /** A drag in progress: which song, where it started, where it is now. */
    private static final class Drag {
        boolean out;
        float x0, w;
        double base, span;
        /** Where the song is under the finger (NaN: not moved yet), and where it lands when let go. */
        double sec = Double.NaN;
        MixOverride.Position pos;
        Overview s;
        /** Why the finger went past a limit and the song stays there (null: it didn't). */
        String limit;
    }

    /** What each limit means: A's earliest and end, B's start and end (automix-overview.js LIMIT_WHY). */
    private static final String[][] LIMIT_WHY = {
            {"A has already played up to there", "the window has to end before A does"},
            {"that is B's start", "the window has to end before B does"}};

    private static Drag drag;

    private static boolean windowEditable(Overview s) {
        return s != null && s.why == null && s.editable && s.toId != null && s.plan != null && s.loop == null
                && (s.override == null || !s.override.loop());
    }

    private static double[] grid(Overview s, boolean out) {
        return out ? s.outGrid : s.inGrid;
    }

    private static MixOverride.Position positionOf(Overview s, boolean out, double sec, boolean snap, boolean beats) {
        double[] g = grid(s, out);
        return g == null ? MixOverride.positionOf(sec, Double.NaN, Double.NaN, false, false)
                : MixOverride.positionOf(sec, g[0], g[1], snap, beats);
    }

    private static boolean snaps(Overview s) {
        return s.override == null || !"off".equals(s.override.beatMatch);
    }

    /** The limits a drag stops at, {lo, hi} in song seconds (the planner's windowLimits; no end while a length is unknown). */
    static double[] limitsOf(Overview s, boolean out) {
        double[] l = Planner.windowLimits(s.plan, s.outDur, s.inDur, s.earliest);
        if (out) return new double[]{l[0], Double.isNaN(s.outDur) ? Double.POSITIVE_INFINITY : l[1]};
        return new double[]{l[2], Double.isNaN(s.inDur) ? Double.POSITIVE_INFINITY : l[3]};
    }

    /**
     * The song follows the finger (editor.md §6 [all]): what was left of the frame comes under it, up to the
     * limits. Let go, a beat-matched mix settles on the nearest whole beat from where the song was (the two stay
     * in time, a nudge's offset is kept); with no beat match it lands right there, to 10 ms.
     */
    private static void dragTo(Drag d, float x) {
        Overview s = d.s;
        double want = d.base - ((x - d.x0) / d.w) * d.span;
        double[] lim = limitsOf(s, d.out);
        d.sec = Math.max(lim[0], Math.min(want, lim[1]));
        double[] g = grid(s, d.out);
        double t = MixOverride.landing(d.base, d.sec, snaps(s) && g != null && !"crossfade".equals(s.plan.style) ? g[1] : 0.01, lim[0], lim[1]);
        // (no step inside the limits: held where it was)
        if (!Double.isNaN(t)) d.pos = positionOf(s, d.out, t, false, false);
        String[] why = LIMIT_WHY[d.out ? 0 : 1];
        d.limit = want < lim[0] - 0.01 ? why[0] : want > lim[1] + 0.01 ? why[1] : null;
    }

    private static void dragEnd(Drag d) {
        if (d.pos == null || Math.abs(d.pos.sec - d.base) < 0.005) return;
        // the song changed under the finger: the drag was on another pair's songs, nothing saved
        if (d.s.pairKey == null || !d.s.pairKey.equals(Automix.overview().pairKey)) return;
        MixOverride o = windowBase(d.s);
        windowWith(d.s, o, d.out, d.pos);
        save(d.s.pairKey, o);
    }

    /** The pick a window edit starts from: the saved one, or Auto's build-up kept whole (editor.md §7). */
    private static MixOverride windowBase(Overview s) {
        MixOverride roll = rollSeed(s, s.override);
        return roll != null ? roll : s.override != null ? s.override.copy() : new MixOverride();
    }

    // The lanes the first edit of a build-up saved, as saved: replaced without "Replace the drawing?"
    private static String seedPair;
    private static final String[] seedLanes = new String[MixOverride.LANE_COUNT];

    /** Auto's own build-up as a pick, for its first edit (editor.md §7 "The build-up"); null: not one. */
    private static MixOverride rollSeed(Overview s, MixOverride o) {
        if (s.pairKey == null || s.why != null || s.loop != null || !RollEdit.fresh(o, s.plan)) return null;
        Ctx c = ctxOf(s);
        MixOverride r = RollEdit.seed(o, s.plan, s.D, c.beatSec, c.unit, positionOf(s, true, s.plan.mixOutTrackTime, false, false),
                positionOf(s, false, s.plan.mixInTrackTime, false, false));
        if (r == null) return null;
        seedPair = s.pairKey;
        for (int k = 0; k < seedLanes.length; k++) seedLanes[k] = laneText(r, k);
        return r;
    }

    private static String laneText(MixOverride o, int lane) {
        MixOverride.Drawing d = drawingOf(o, lane);
        return d == null ? null : String.valueOf(d.toJson(LANES[lane]));
    }

    private static boolean seeded(String pair, MixOverride o, int lane) {
        return pair != null && pair.equals(seedPair) && seedLanes[lane] != null && seedLanes[lane].equals(laneText(o, lane));
    }

    /** Runs [then]; when it takes a build-up's roll away with drawings of the user's own, asked first. */
    private static void toAuto(MixOverride o, Runnable then) {
        int own = 0;
        final String pair = Automix.overview().pairKey;
        if (RollEdit.isRoll(o.cuesOut)) {
            for (int k = 0; k < MixOverride.LANE_COUNT; k++) if (drawingOf(o, k) != null && !seeded(pair, o, k)) own++;
        }
        if (own == 0) {
            then.run();
            return;
        }
        confirmReplace(own, "Auto builds this mix again, without the drawn " + (own > 1 ? "lanes." : "lane."), () -> {
            MixOverride now = current(pair);
            if (now == null) return;
            undo.push(Automix.overview().pairKey, now, now.bars);
            drawKey = null;
            then.run();
        });
    }

    /**
     * A window edit of one side (editor.md §6, automix-overview.js windowWith): the other side is
     * saved too, where the plan on screen has it, so the planner's own moves of an unsaved side
     * (capIncomingSkip, the vocal re-route) don't move it once the window is the user's.
     */
    static void windowWith(Overview s, MixOverride o, boolean out, MixOverride.Position pos) {
        if (out) {
            // (a build-up's roll goes with its song)
            RollEdit.move(o, pos.sec - (o.out != null ? o.out.sec : s.plan.mixOutTrackTime));
            o.out = pos;
        } else {
            // moving the mix-in keeps B's late entry (mix-file.md rule 2)
            double late = o.in != null ? o.in.delaySec : 0;
            if (late > 0 && !(pos.delaySec > 0)) pos.delaySec = late;
            o.in = pos;
        }
        if (out && o.in == null) o.in = positionOf(s, false, s.plan.mixInTrackTime, false, false);
        if (!out && o.out == null) o.out = positionOf(s, true, s.plan.mixOutTrackTime, false, false);
        // Auto picks the length together with the place: a plain blend placed by hand keeps the one shown
        if (o.bars == 0 && o.cuesOut == null && o.cuesIn == null && "blend".equals(s.plan.style) && s.plan.shape == null)
            o.bars = DrawEdit.barsToSave(0, s.plan.bars, s.plan.style);
    }

    /**
     * B's late entry from the field (automix-overview.js setLate): seconds into the mix, to the ms,
     * up to 60; 0 (or nothing) clears it. The mix-in stays where the plan has it.
     */
    static void setLate(double v) {
        Overview s = Automix.overview();
        if (!windowEditable(s)) return;
        double late = v >= 0.001 ? Math.round(Math.min(v, 60) * 1000) / 1000.0 : 0;
        MixOverride o = windowBase(s);
        double was = o.in != null ? o.in.delaySec : 0;
        if (Math.abs(late - was) < 1e-9) return;
        if (late == 0 && o.in == null) return;
        MixOverride.Position in = (o.in != null ? o.in : positionOf(s, false, s.plan.mixInTrackTime, false, false)).copyOf();
        in.delaySec = late;
        o.in = null;
        windowWith(s, o, false, in);
        o.in.delaySec = late;
        save(s.pairKey, o);
    }

    /** A 10 ms step of one song's position (from where the plan has it, when nothing is saved yet). */
    private static void nudge(boolean out, int dir) {
        Overview s = Automix.overview();
        if (!windowEditable(s)) return;
        MixOverride o = windowBase(s);
        MixOverride.Position now = out ? o.out : o.in;
        if (now == null) now = positionOf(s, out, out ? s.plan.mixOutTrackTime : s.plan.mixInTrackTime, false, false);
        int n = now.nudgeMs + dir * NUDGE_MS;
        if (Math.abs(n) > NUDGE_MAX_MS) {
            refusedNote = "Nudges reach " + NUDGE_MAX_MS / 1000 + " s at most: drag the song instead";
            return;
        }
        // a nudge keeps a seconds-only position seconds only (editor.md §6)
        MixOverride.Position p = new MixOverride.Position(now.bar, now.beat, n, Math.round((now.sec + dir * NUDGE_MS / 1000.0) * 1000) / 1000.0, now.secOnly);
        // the drag's limits (editor.md §6): a nudge further past one is refused, one back inside goes
        double[] lim = limitsOf(s, out);
        String[] why = LIMIT_WHY[out ? 0 : 1];
        if (dir < 0 && p.sec < lim[0] - 1e-6 || dir > 0 && p.sec > lim[1] + 1e-6) {
            refusedNote = "Held: " + (dir < 0 ? why[0] : why[1]);
            return;
        }
        windowWith(s, o, out, p);
        // the pair the nudge was for, not one that came on meanwhile
        save(s.pairKey, o);
    }

    private static String fmtSec(double t) {
        t = Math.max(0, t);
        int m = (int) Math.floor(t / 60);
        return m + ":" + String.format(Locale.ROOT, "%04.1f", t - m * 60);
    }

    /** "A mixes out at 3:12.4 (bar 81) · B enters at 0:32.4 (bar 17)"; bars count from 1 on screen. */
    private static String readout(MixOverride.Position out, MixOverride.Position in) {
        // seconds only: no bar in the readout (editor.md §6)
        return "A mixes out at " + fmtSec(out.sec) + (out.secOnly ? "" : " (bar " + (out.bar + 1) + ")")
                + " · B enters at " + fmtSec(in.sec) + (in.secOnly ? "" : " (bar " + (in.bar + 1) + ")")
                + (in.delaySec > 0 ? String.format(Locale.ROOT, ", %.1f s into the mix", in.delaySec) : "");
    }

    // ---------------------------------------------------------------------------------------------

    /** Each frame while open (20 a second): what the mix is now. */
    private static void frame() {
        Dialog d = dialog;
        if (d == null || !d.isShowing()) return;
        if (owner != null && owner.isDestroyed()) {
            forget();
            return;
        }
        // the app in the background or the screen off: nothing to draw
        boolean seen = d.getWindow() == null || d.getWindow().getDecorView().getWindowVisibility() == View.VISIBLE;
        if (seen) try {
            render(Automix.overview());
        } catch (Throwable t) {
            Log.w(TAG, "overview frame failed", t);
        }
        main.postDelayed(MixOverview::frame, seen ? FRAME_MS : 1000);
    }

    /** The sheet laid out again as on a fresh open: nothing held from the last pair. */
    private static void newLayout() {
        layoutGen++;
        sub.setMinimumHeight(0);
        work.setVisibility(View.GONE);
        if (sheet != null) sheet.setMinimumHeight(0);
        placed = false;
    }

    private static void work(Overview s) {
        boolean on = s.waiting != null;
        // gone when it ends, as on a fresh open: kept invisible it left an empty gap under the next song's row
        // after the overview moved on to another pair ("Looking for a loop mix…", emulator 2026-11-29)
        if (on != (work.getVisibility() == View.VISIBLE)) work.setVisibility(on ? View.VISIBLE : View.GONE);
        if (!on) return;
        workBar.setVisibility(s.waitNoBar ? View.GONE : View.VISIBLE);
        if (s.waitNoBar) {
            set(workText, s.waiting);
            return;
        }
        boolean known = s.waitDone >= 0;
        set(workText, s.waiting + (known ? String.format(Locale.ROOT, " · %d%%", Math.round(s.waitDone * 100)) : "…"));
        if (workBar.isIndeterminate() == known) workBar.setIndeterminate(!known);
        if (known) workBar.setProgress(Math.round(s.waitDone * 1000));
    }

    private static void render(Overview s) {
        // another pair while open (a mix finished, the next song's plan came): the heights held for the
        // last pair (the sheet's, the subtitle's, the progress row's room) go, as on a fresh open
        if (SteadyLayout.newPair(layoutPair, s.pairKey)) newLayout();
        if (s.pairKey != null) layoutPair = s.pairKey;
        work(s);
        if (s.why != null) {
            set(sub, s.why);
            set(msg, s.why);
            msg.setVisibility(View.VISIBLE);
            view.setVisibility(View.INVISIBLE);
            // §14 rule 2: the playing song's row and "Nothing queued" when no song comes next; a pair
            // with no mix (No transition) keeps both its rows
            String cur = Automix.currentId(), next = Automix.nextId();
            boolean nothingNext = s.toId == null && cur != null && (next == null || next.equals(cur));
            rows(s, s.fromId != null ? s.fromId : nothingNext ? cur : null);
            set(clock, "");
            controls(s);
            return;
        }
        msg.setVisibility(View.GONE);
        view.setVisibility(View.VISIBLE);
        set(sub, s.describe());
        rows(s, s.fromId);
        controls(s);
        view.show(s);
        place(s);
        String c = "";
        if (!Double.isNaN(s.at)) {
            if (s.at < 0) c = "Mix in " + Overview.clock(-s.at);
            else if (s.at <= s.D) c = "Mixing · " + Overview.clock(s.at) + " / " + Overview.clock(s.D);
        }
        set(clock, c);
    }

    /** The pill and the play button as controls() wants them, once they are on the window (hidden till then). */
    private static void overlays() {
        int pv = placed ? pillWant : View.INVISIBLE, bv = placed ? playWant : View.INVISIBLE;
        if (pill.getVisibility() != pv) pill.setVisibility(pv);
        if (play.getVisibility() != bv) play.setVisibility(bv);
    }

    /** The play button centred on the window between the songs, the pill on its bottom edge (§14 rules 6, 7). */
    private static void place(Overview s) {
        if (view == null || pill == null || play == null) return;
        float cx = view.windowMid();
        if (Float.isNaN(cx)) {
            // the window's place isn't known (not laid out yet, nothing drawn): hidden, not at the corner
            placed = false;
            overlays();
            return;
        }
        int w = view.getWidth(), h = view.getHeight();
        float d = view.getResources().getDisplayMetrics().density;
        // kept on the drawing when the window is zoomed or scrolled past its edge
        float x = Math.min(w - 24 * d, Math.max(24 * d, cx));
        // the button's own size (44 x 30 dp), known before its first layout
        play.setTranslationX(Math.round(x - 22 * d));
        play.setTranslationY(Math.round(h / 2f - 15 * d));
        // the pill measured with the text it has now: its width changes with the text before the next layout
        pill.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        float pw = pill.getMeasuredWidth(), ph = pill.getMeasuredHeight();
        float px = Math.min(w - pw / 2f, Math.max(pw / 2f, x));
        pill.setTranslationX(Math.round(px - pw / 2f));
        // the window ends 2 dp above the drawing's foot; the pill whole inside the room under it
        int room = pill.getParent() instanceof View ? ((View) pill.getParent()).getPaddingBottom() : 0;
        pill.setTranslationY(Math.round(Overview.pillTop(h, 2 * d, ph, room)));
        if (!placed) {
            placed = true;
            overlays();
        }
    }

    private static void set(TextView t, String s) {
        if (!TextUtils.equals(t.getText(), s)) t.setText(s);
    }

    private static void controls(Overview s) {
        drawControls(s);
        boolean has = s.why == null;
        boolean pair = s.toId != null && s.pairKey != null;
        MixOverride ov = s.override;
        String preset = ov != null && ov.preset != null ? ov.preset : "auto";
        String bm = ov != null ? ov.beatMatchOf() : "auto";
        boolean loopNone = s.loopNone != null;
        for (int i = 0; i < PRESETS.length; i++) {
            TextView b = presetChips[i];
            lit(b, PRESETS[i].equals(preset));
            enable(b, pair && !(PRESETS[i].equals("loop") && loopNone));
            if (i == 0) set(b, preset.equals("auto") && has ? s.autoName() : "Auto");
        }
        // Loop has its own lanes; No transition has none, nor a length or beat match (editor.md §2)
        boolean off = preset.equals("loop") || preset.equals("none");
        // the lanes a first change starts from: Auto shows Smooth's (lanesNow)
        String[] lanes = lanesNow(ov);
        for (int k = 0; k < LANES.length; k++) {
            TextView c = laneChips[k];
            set(c, shapeName(lanes[k]) + " ▾");
            lit(c, preset.equals("custom"));
            enable(c, pair && !off);
        }
        enable(customToggle, !off);
        for (int i = 0; i < MATCH.length; i++) {
            lit(matchChips[i], MATCH[i].equals(bm));
            enable(matchChips[i], pair && !off);
        }
        int bars = ov != null ? ov.bars : 0;
        // §14 rule 7: the pill reads the plan's length (its choices in pickLength)
        set(pill, s.pillText(ov));
        enable(pill, pair && !preset.equals("none"));
        // (hidden while a curve is drawn: the button and the pill sit over the window, on its points; INVISIBLE,
        // not GONE, so they keep their size and show at their place the frame they come back)
        boolean drawing = drawOn(s);
        // §14 rules 6, 7: not over an empty window while a waveform is still made (a first open)
        boolean waves = s.why == null && Waves.settled(s.fromId) && Waves.settled(s.toId);
        pillWant = has && pair && !drawing && waves ? View.VISIBLE : View.INVISIBLE;
        boolean winOn = windowEditable(s);
        boolean hasWin = ov != null && (ov.out != null || ov.in != null);
        for (TextView c : nudgeChips) enable(c, winOn);
        if (lateField != null) {
            lateField.setEnabled(winOn);
            lateField.setAlpha(winOn ? 1f : 0.35f);
            if (!lateField.hasFocus()) {
                double late = ov != null && ov.in != null ? ov.in.delaySec : 0;
                String t = late > 0 ? String.valueOf(late) : "0";
                if (!t.contentEquals(lateField.getText())) lateField.setText(t);
            }
        }
        lit(winReset, !hasWin);
        enable(winReset, winOn && hasWin);
        lit(lock, ov != null && ov.lock);
        set(lock, ov != null && ov.lock ? "Locked" : "Lock");
        enable(lock, ov != null);
        enable(reset, ov != null);
        boolean custom = ov != null;
        if (custom != (badge.getVisibility() == View.VISIBLE)) badge.setVisibility(custom ? View.VISIBLE : View.GONE);
        // §14 rule 6: the play button's mode (Preview, ■, ▶)
        String mode = drawing || !waves ? "" : playModeOf(s);
        if (!mode.equals(playMode)) {
            playMode = mode;
            play.setText(mode.equals("stop") ? STOP_GLYPH : PLAY_GLYPH);
            play.setContentDescription(mode.equals("stop") ? "Pause" : mode.equals("resume") ? "Play" : "Preview: jump to just before the mix");
        }
        playWant = mode.isEmpty() ? View.INVISIBLE : View.VISIBLE;
        overlays();

        String n = "";
        Drag d = drag;
        if (!has) {
            n = s.waiting != null && !s.waitNoBar ? "The mix is planned once the analysis is done." : ov != null ? "These two songs have an edit of their own: Reset clears it." : "";
        } else if (d != null && d.pos != null && s.plan != null) {
            MixOverride.Position other = positionOf(s, !d.out, d.out ? s.plan.mixInTrackTime : s.plan.mixOutTrackTime, false, false);
            n = d.out ? readout(d.pos, other) : readout(other, d.pos);
            if (d.limit != null) n += " · held: " + d.limit;
        } else if (!refusedNote.isEmpty()) {
            n = refusedNote;
        } else if (drawOn(s)) {
            n = "Draw on the window with a finger, or drag a point or the line. Tap adds a point, long-press deletes one.";
        } else if (!s.editable) {
            n = "Mixing now: an edit is for the next time these two play.";
        } else if (s.provisional) {
            n = "A stand-in fade while the analysis runs.";
        } else if (preset.equals("loop") && s.loop == null) {
            n = loopNone ? "No loop mix for these two: " + s.loopNone : "Preparing the loop mix…";
        } else if (s.plan != null && s.plan.warnings != null && !s.plan.warnings.isEmpty()) {
            n = "⚠ " + TextUtils.join("; ", s.plan.warnings);
        } else if (bars > 0 && s.plan != null && s.plan.bars > 0 && bars != s.plan.bars && s.loop == null && !"crossfade".equals(s.plan.style)) {
            n = bars + " bars asked; " + s.plan.bars + " fit here.";
        } else if (hasWin && s.plan != null && s.loop == null) {
            n = readout(ov.out != null ? ov.out : positionOf(s, true, s.plan.mixOutTrackTime, false, false),
                    ov.in != null ? ov.in : positionOf(s, false, s.plan.mixInTrackTime, false, false));
        } else if (ov != null) {
            n = ov.lock ? "Locked for these two songs." : "Kept for these two songs.";
        } else if (s.plan != null && s.plan.reason != null) {
            n = s.plan.reason;
        } else if (s.choice != null) {
            n = (s.loop != null ? "Loop mix: " : "Blend: ") + s.choice;
        } else if (winOn) {
            n = "Drag a song under the mix to move the window.";
        }
        set(note, n);
    }

    /** A song row's holder (§14 rule 2), [top] and [bottom] dp of room around it. */
    private static LinearLayout songRow(Context a, int top, int bottom) {
        LinearLayout r = new LinearLayout(a);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, top, 0, bottom);
        r.setMinimumHeight(dp(a, 40) + top + bottom);
        return r;
    }

    /** The pair the row tags were last read for. */
    private static String tagsFor = "";

    /**
     * The song rows for the playing song [from] (null: no rows) and the overview's next song (none:
     * "Nothing queued"), made again when the songs or their tags change.
     */
    private static void rows(Overview s, String from) {
        if (from == null) {
            if (!songsSig.isEmpty()) {
                songOut.removeAllViews();
                songIn.removeAllViews();
                songsSig = "";
            }
            return;
        }
        String to = s.toId;
        // the cards again once an analysis lands (their BPM and key): looked at once a second
        long now = android.os.SystemClock.uptimeMillis();
        String pair = from + ">" + to;
        if (now - tagsAt > 1000 || !pair.equals(tagsFor)) {
            tagsAt = now;
            tagsFor = pair;
            tagsSig = Overview.songTags(from).sig() + "|" + Overview.songTags(to).sig();
        }
        String[] a = from.equals(s.fromId) && s.fromTitle != null ? new String[]{s.fromTitle, s.fromArtist} : Automix.names(from);
        String[] b = to == null ? null : s.toTitle != null ? new String[]{s.toTitle, s.toArtist} : Automix.names(to);
        String ss = pair + "|" + (a != null ? a[0] : null) + "|" + (b != null ? b[0] : null) + "|" + tagsSig;
        if (ss.equals(songsSig)) return;
        songsSig = ss;
        Context c = songOut.getContext();
        songOut.removeAllViews();
        songIn.removeAllViews();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        songOut.addView(song(c, from, a != null ? a[0] : null, a != null ? a[1] : null), lp);
        songIn.addView(song(c, to, b != null ? b[0] : null, b != null ? b[1] : null), new LinearLayout.LayoutParams(lp));
    }

    /** One row: the cover, the title over the artist, then the BPM, the Camelot pill and the duration. */
    private static View song(Context a, String id, String title, String artist) {
        LinearLayout c = new LinearLayout(a);
        c.setGravity(Gravity.CENTER_VERTICAL);
        if (id != null) {
            ImageView img = new ImageView(a);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            GradientDrawable ph = new GradientDrawable();
            ph.setColor(0x10FFFFFF);
            ph.setCornerRadius(dp(a, 4));
            img.setBackground(ph);
            img.setClipToOutline(true);
            img.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View v, android.graphics.Outline o) {
                    o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(a, 4));
                }
            });
            cover(id, img);
            LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(dp(a, 40), dp(a, 40));
            il.rightMargin = dp(a, 12);
            c.addView(img, il);
        }
        LinearLayout t = new LinearLayout(a);
        t.setOrientation(LinearLayout.VERTICAL);
        TextView name = text(a, title != null ? title : id == null ? "Nothing queued" : "…", 14, 0xFFFFFFFF, true);
        name.setSingleLine();
        name.setEllipsize(TextUtils.TruncateAt.END);
        t.addView(name);
        if (artist != null && !artist.isEmpty()) {
            TextView ar = text(a, artist, 12, 0xFFB3B3B3, false);
            ar.setSingleLine();
            ar.setEllipsize(TextUtils.TruncateAt.END);
            t.addView(ar);
        }
        c.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        // rules 2 and 8: BPM, the Camelot pill (the key's name as its description), the duration
        Overview.SongTags tags = Overview.songTags(id);
        if (tags.bpm != null) c.addView(tag(a, tags.bpm));
        if (tags.camelot != null) {
            TextView k = text(a, tags.camelot, 12, 0xFF1ED7B5, true);
            k.setPadding(dp(a, 9), dp(a, 2), dp(a, 9), dp(a, 2));
            GradientDrawable kb = new GradientDrawable();
            kb.setColor(0x331ED7B5);
            kb.setCornerRadius(dp(a, 999));
            k.setBackground(kb);
            k.setContentDescription("Key " + tags.camelot + (tags.keyName != null ? ", " + tags.keyName : ""));
            LinearLayout.LayoutParams kl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            kl.leftMargin = dp(a, 10);
            c.addView(k, kl);
        }
        if (tags.duration != null) c.addView(tag(a, tags.duration));
        return c;
    }

    private static TextView tag(Context a, String s) {
        TextView t = text(a, s, 12, 0xFFB3B3B3, false);
        t.setSingleLine();
        t.setFontFeatureSettings("tnum");
        t.setPadding(dp(a, 10), 0, 0, 0);
        return t;
    }

    private static void cover(String id, ImageView into) {
        if (id == null) return;
        Bitmap b = covers.get(id);
        if (b != null) {
            into.setImageBitmap(b);
            return;
        }
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL("https://i.ytimg.com/vi/" + id + "/mqdefault.jpg").openConnection();
                c.setConnectTimeout(6000);
                c.setReadTimeout(6000);
                try (InputStream in = c.getInputStream()) {
                    Bitmap got = BitmapFactory.decodeStream(in);
                    if (got != null) main.post(() -> {
                        if (covers.size() > 8) covers.clear();
                        covers.put(id, got);
                        into.setImageBitmap(got);
                    });
                } finally {
                    c.disconnect();
                }
            } catch (Throwable ignored) {
                // offline: the placeholder stays
            }
        }, "Overview-cover").start();
    }

    /**
     * The drawing (automix-overview.js draw/drawStatic): the static picture (waveforms and the lanes'
     * curves) once per plan, then each frame the mix window under it and the playhead. A song's
     * lane follows the finger while it is dragged under the frame. Two fingers zoom the picture (up
     * to 8x) around where they are and move it as they move; a new pair starts zoomed out.
     */
    private static final class MixView extends View {
        String sig = "";
        private Bitmap layer;
        private Overview s;
        private double t0, t1;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        /** How near a press takes a point, and the line: more than the PC's 14 px, for a finger. */
        private static final float HIT_DP = 20, LINE_DP = 16;
        private float downX;
        private boolean moved;
        /** The part of the picture in view, as fractions of the whole (pad, mix, pad). */
        private double f0 = 0, f1 = 1, anchor;
        private String zoomPair;
        private boolean pinching;
        private final ScaleGestureDetector pinch;
        /** What the last draw showed besides the layer: a curve's points, and the playhead's pixel (NO_HEAD: none, -2: nothing drawn). */
        private boolean drewDraw;
        private int drewHead = -2;
        private static final int NO_HEAD = -1;

        MixView(Context c) {
            super(c);
            pinch = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScaleBegin(ScaleGestureDetector g) {
                    int w = getWidth();
                    if (w == 0) return false;
                    anchor = f0 + (g.getFocusX() / w) * (f1 - f0);
                    return true;
                }

                @Override
                public boolean onScale(ScaleGestureDetector g) {
                    int w = getWidth();
                    if (w == 0) return false;
                    // the point under the fingers stays under them
                    double span = Math.max(1 / MAX_ZOOM, Math.min(1, (f1 - f0) / g.getScaleFactor()));
                    double a = Math.max(0, Math.min(1 - span, anchor - (g.getFocusX() / w) * span));
                    f0 = a;
                    f1 = a + span;
                    invalidate();
                    return true;
                }
            });
        }

        void show(Overview o) {
            s = o;
            if (!sameAsDrawn(o)) invalidate();
        }

        /** Whether a draw of [o] would give the picture already on screen (a still sheet is not drawn again). */
        private boolean sameAsDrawn(Overview o) {
            if (o.why != null) return false;
            // (asked for each time as a draw does, so the two songs' waveforms stay among the ones kept)
            Waves.Wave wa = Waves.get(o.fromId, null), wb = Waves.get(o.toId, null);
            int w = getWidth(), h = getHeight();
            // (while a waveform is still made each draw looks for it)
            if (wa == null || wb == null || layer == null || layer.getWidth() != w || layer.getHeight() != h) return false;
            if (drag != null || pdrag != null || pinching || drewDraw || drawOn(o)) return false;
            // (by the signature, not the plan: plans are changed in place)
            return sigOf(o, w, h, true, true).equals(sig) && headAt(o, w) == drewHead;
        }

        /** What the layer is drawn from, but for a drag. */
        private String sigOf(Overview o, int w, int h, boolean a, boolean b) {
            return o.pairKey + "|" + o.style() + "|" + (o.plan != null ? String.format(Locale.ROOT, "%.2f|%.2f|%s", o.plan.mixOutTrackTime, o.plan.mixInTrackTime, o.plan.preset) : o.loop.out.loopStart)
                    + "|" + String.format(Locale.ROOT, "%.2f", o.D) + "|" + o.bars() + "|" + w + "x" + h + "|" + a + b + "|" + o.provisional
                    + "|" + System.identityHashCode(o.curves) + String.format(Locale.ROOT, "|%.4f|%.4f", f0, f1);
        }

        /** The playhead's pixel, or NO_HEAD while the mix's clock is outside the picture. */
        private int headAt(Overview o, int w) {
            return !Double.isNaN(o.at) && o.at >= t0 && o.at <= t1 ? Math.round(X(o.at, w)) : NO_HEAD;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            Overview o = s;
            int w = getWidth();
            if (o == null || o.why != null || w == 0) return false;
            pinch.onTouchEvent(e);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_POINTER_DOWN: {
                    // a second finger: a zoom, not a drag (the drag is dropped, nothing saved)
                    pinching = true;
                    removeCallbacks(deletePress);
                    drag = null;
                    pdrag = null;
                    refusedNote = "";
                    getParent().requestDisallowInterceptTouchEvent(true);
                    invalidate();
                    return true;
                }
                case MotionEvent.ACTION_DOWN: {
                    pinching = false;
                    if (drawOn(o)) {
                        pointDown(e, o, w);
                        return true;
                    }
                    if (!windowEditable(o)) return true;
                    Drag d = new Drag();
                    d.out = e.getY() < getHeight() / 2f;
                    d.x0 = e.getX();
                    d.w = w;
                    d.span = t1 - t0;
                    d.base = d.out ? o.plan.mixOutTrackTime : o.plan.mixInTrackTime;
                    d.s = o;
                    drag = d;
                    downX = e.getX();
                    moved = false;
                    refusedNote = "";
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                }
                case MotionEvent.ACTION_MOVE: {
                    if (pdrag != null) {
                        if (!pinching) pointMove(e, w);
                        invalidate();
                        return true;
                    }
                    Drag d = drag;
                    if (d == null || pinching) return true;
                    if (!moved && Math.abs(e.getX() - downX) > 8 * getResources().getDisplayMetrics().density) {
                        moved = true;
                    }
                    if (moved) dragTo(d, e.getX());
                    invalidate();
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    removeCallbacks(deletePress);
                    PointDrag pd = pdrag;
                    pdrag = null;
                    if (pd != null && pd.pen != null && !pd.moved && !pinching && e.getActionMasked() == MotionEvent.ACTION_UP) {
                        // a tap off the line: one point there
                        if (pd.tapNote != null) refusedNote = pd.tapNote;
                        if (pd.tap != null) {
                            pd.d = DrawEdit.withPoints(pd.d, pd.key, pd.out, pd.tap);
                            pd.moved = true;
                        }
                    }
                    if (pd != null && pd.moved && !pinching && e.getActionMasked() == MotionEvent.ACTION_UP
                            && pd.s.pairKey != null && pd.s.pairKey.equals(Automix.overview().pairKey)) {
                        saveDrawing(pd.s, DrawEdit.laneOf(pd.key), pd.d);
                    }
                    Drag d = drag;
                    drag = null;
                    if (d != null && moved && !pinching && e.getActionMasked() == MotionEvent.ACTION_UP) dragEnd(d);
                    pinching = false;
                    invalidate();
                    return true;
                }
                default:
                    return true;
            }
        }

        @Override
        protected void onDraw(Canvas c) {
            Overview o = s;
            int w = getWidth(), h = getHeight();
            if (o == null || o.why != null || w == 0 || h == 0) {
                drewHead = -2;
                return;
            }
            if (!java.util.Objects.equals(zoomPair, o.pairKey)) {
                zoomPair = o.pairKey;
                f0 = 0;
                f1 = 1;
            }
            double[] span = Overview.span(o.D, f0, f1);
            t0 = span[0];
            t1 = span[1];
            // (no callback: one waiting in Waves would hold this view, and the signature sees a waveform come)
            Waves.Wave wa = Waves.get(o.fromId, null), wb = Waves.get(o.toId, null);
            String want = sigOf(o, w, h, wa != null, wb != null);
            // the dragged song's waveform slides by what the finger moved it, the other stays; drawn
            // again rather than the picture moved, so its dimmed part still starts at the window's edge
            Drag d = drag;
            int dragLane = d != null && !Double.isNaN(d.sec) ? (d.out ? 0 : 1) : -1;
            double shift = dragLane < 0 ? 0 : d.sec - d.base;
            if (dragLane >= 0) want += String.format(Locale.ROOT, "|drag%d:%.4f", dragLane, shift);
            if (!want.equals(sig) || layer == null || layer.getWidth() != w || layer.getHeight() != h) {
                sig = want;
                layer = drawStatic(o, w, h, wa, wb, dragLane, shift);
                beats = o.beats(Math.max(0, t0), Math.min(o.D, t1));
            }
            // the mix window under the waveforms, drawn here rather than in the layer: it stays put while
            // a song's half slides under it in a drag
            drawWindow(c, o, w, h);
            c.drawBitmap(layer, 0, 0, null);
            drawPoints(c, o, w, h);
            // the playhead, on the mix's clock (§14 rule 9: 2.5 dp, Spotify's green)
            if (!Double.isNaN(o.at) && o.at >= t0 && o.at <= t1) {
                float x = X(o.at, w);
                paint.setColor(PLAYHEAD);
                paint.setStyle(Paint.Style.FILL);
                float dd = getResources().getDisplayMetrics().density;
                c.drawRect(x - 1.25f * dd, 4 * dd, x + 1.25f * dd, h - 4 * dd, paint);
            }
            drewDraw = drawOn(o);
            drewHead = headAt(o, w);
        }

        /**
         * The mix window (§14 rule 4): a lighter rounded box over both songs, white at 7.5%, corners
         * 8 dp, no border; the beat grid inside it only, faint (bars white 6%, beats 3%).
         */
        private void drawWindow(Canvas g, Overview o, int w, int h) {
            float d = getResources().getDisplayMetrics().density;
            float fx0 = X(0, w), fx1 = X(o.D, w), r = 8 * d;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x13FFFFFF);
            g.drawRoundRect(fx0, 2 * d, fx1, h - 2 * d, r, r, paint);
            List<double[]> bs = beats;
            if (bs == null || bs.isEmpty()) return;
            // the grid inside the window's rounded corners only (rule 4)
            winClip.rewind();
            winRect.set(fx0, 2 * d, fx1, h - 2 * d);
            winClip.addRoundRect(winRect, r, r, Path.Direction.CW);
            g.save();
            g.clipPath(winClip);
            paint.setStrokeWidth(Math.max(1, d / 2));
            for (int i = 0, n = bs.size(); i < n; i++) {
                double[] beat = bs.get(i);
                if (beat[0] < 0 || beat[0] > o.D) continue;   // (a loop mix lists all its beats)
                float x = X(beat[0], w);
                paint.setColor(beat[1] > 0 ? 0x0FFFFFFF : 0x08FFFFFF);
                g.drawLine(x, 2 * d, x, h - 2 * d, paint);
            }
            g.restore();
        }

        /** The beat grid for the picture now (Overview.beats), made with the layer: not on every frame. */
        private List<double[]> beats;
        private final Path winClip = new Path();
        private final RectF winRect = new RectF();

        /** The window's middle on screen (x), for the play button and the pill (§14 rules 6, 7). */
        float windowMid() {
            Overview o = s;
            int w = getWidth();
            if (o == null || o.why != null || w == 0 || getHeight() == 0) return Float.NaN;
            // from the laid-out width and the plan, not from the last draw (t0, t1): known before the
            // first draw, and right on the frame a new pair comes (its zoom starts out, as onDraw has it)
            boolean same = java.util.Objects.equals(zoomPair, o.pairKey);
            double[] span = Overview.span(o.D, same ? f0 : 0, same ? f1 : 1);
            if (!(span[1] > span[0])) return Float.NaN;
            return (float) (((0 - span[0]) + (o.D - span[0])) / 2 / (span[1] - span[0]) * w);
        }

        // ----- the drawing's points (automix-overview.js hitOf, pointAt, pointStart/Move, pointDelete, drawPoints)

        /** A long press on a point without moving it: the point is deleted (a volume deck keeps its last). */
        private final Runnable deletePress = () -> {
            PointDrag pd = pdrag;
            if (pd == null || pd.added || pd.moved || pd.pen != null) return;
            pdrag = null;
            DrawEdit.Edit r = DrawEdit.delete(pd.key, DrawEdit.points(pd.d, pd.key, pd.out), pd.i);
            if (r.refused != null) refusedNote = r.refused;
            else if (r.pts != null && pd.s.pairKey != null && pd.s.pairKey.equals(Automix.overview().pairKey)) {
                performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                saveDrawing(pd.s, DrawEdit.laneOf(pd.key), DrawEdit.withPoints(pd.d, pd.key, pd.out, r.pts));
            }
            invalidate();
        };

        /** A value's height in deck k's half as y (the static picture's lanes). */
        private float Y(String key, int k, double n, int h) {
            float d = getResources().getDisplayMetrics().density, gap = 10 * d, laneH = (h - gap * 3) / 2;
            float top = k == 0 ? gap : gap * 2 + laneH;
            return key.equals("gain") ? (float) (top + laneH - d - n * (laneH - 4 * d)) : (float) (top + 2 * d + (1 - n) * (laneH - 6 * d));
        }

        private double N(String key, int k, float y, int h) {
            float d = getResources().getDisplayMetrics().density, gap = 10 * d, laneH = (h - gap * 3) / 2;
            float top = k == 0 ? gap : gap * 2 + laneH;
            return key.equals("gain") ? (top + laneH - d - y) / (laneH - 4 * d) : 1 - (y - top - 2 * d) / (laneH - 6 * d);
        }

        /** A finger's place as a point [x, v] of the chosen curve, x snapped (a quarter beat, or 10 ms). */
        private double[] pointAt(Overview o, MixOverride.Drawing d, String key, int k, float px, float py, int w) {
            Ctx c = ctxOf(o);
            double t = Math.max(0, Math.min(T(px, w), o.D));
            double x = DrawEdit.snap(MixOverride.drawX(t, d.unit, c.beatSec, c.glide), d.unit, false);
            return new double[]{x, DrawEdit.value(key, DrawEdit.edge(N(key, k, py, getHeight())))};
        }

        private void pointDown(MotionEvent e, Overview o, int w) {
            refusedNote = "";
            int h = getHeight();
            int k = e.getY() < h / 2f ? 0 : 1;
            String key = drawKey;
            MixOverride.Drawing d = drawingOf(o.override, DrawEdit.laneOf(key));
            if (d == null) return;
            getParent().requestDisallowInterceptTouchEvent(true);
            Ctx c = ctxOf(o);
            double[][] pts = DrawEdit.points(d, key, k == 0);
            float hit = HIT_DP * getResources().getDisplayMetrics().density;
            int best = -1;
            for (int i = 0; i < pts.length; i++) {
                float dist = (float) Math.hypot(X(MixOverride.drawSec(pts[i][0], d.unit, c.beatSec, c.glide), w) - e.getX(),
                        Y(key, k, DrawEdit.norm(key, pts[i][1]), h) - e.getY());
                if (dist <= hit) {
                    hit = dist;
                    best = i;
                }
            }
            PointDrag pd = new PointDrag();
            pd.s = o;
            pd.key = key;
            pd.out = k == 0;
            pd.x0 = e.getX();
            pd.y0 = e.getY();
            if (best < 0) {
                double t = T(e.getX(), w);
                if (t < 0 || t > o.D) return; // points go inside the frame
                DrawEdit.Edit r = DrawEdit.add(pts, pointAt(o, d, key, k, e.getX(), e.getY(), w));
                pd.d = d;
                pd.base = pts;
                if (Math.abs(lineY(pts, d, key, k, c, e.getX(), w, h) - e.getY()) > LINE_DP * getResources().getDisplayMetrics().density) {
                    // off the line: freehand, or one point when the finger doesn't move
                    pd.pen = new DrawEdit.Pen();
                    pd.tap = r.pts;
                    pd.tapNote = r.refused;
                } else {
                    if (r.refused != null) refusedNote = r.refused;
                    if (r.pts == null) return;
                    pd.i = pd.at = r.i;
                    pd.base = r.pts;
                    pd.d = DrawEdit.withPoints(d, key, pd.out, r.pts);
                    pd.added = pd.moved = true;
                }
            } else {
                pd.i = pd.at = best;
                pd.base = pts;
                pd.d = d;
                postDelayed(deletePress, LONG_PRESS_MS);
            }
            pdrag = pd;
            invalidate();
        }

        /** The chosen line's height at a finger's x (automix-overview.js lineY); no line: far away. */
        private float lineY(double[][] pts, MixOverride.Drawing d, String key, int k, Ctx c, float px, int w, int h) {
            float x0 = 0, y0 = 0;
            for (int i = 0; i < pts.length; i++) {
                float x = X(MixOverride.drawSec(pts[i][0], d.unit, c.beatSec, c.glide), w), y = Y(key, k, DrawEdit.norm(key, pts[i][1]), h);
                if (x >= px) return i == 0 ? y : y0 + (y - y0) * (px - x0) / Math.max(1e-6f, x - x0);
                x0 = x;
                y0 = y;
            }
            return pts.length == 0 ? Float.MAX_VALUE : y0;
        }

        private void pointMove(MotionEvent e, int w) {
            PointDrag pd = pdrag;
            if (!pd.moved && Math.hypot(e.getX() - pd.x0, e.getY() - pd.y0) < 8 * getResources().getDisplayMetrics().density) return;
            removeCallbacks(deletePress);
            int k = pd.out ? 0 : 1;
            Ctx c = ctxOf(pd.s);
            DrawEdit.Edit r;
            if (pd.pen != null) {
                if (!pd.moved) penAt(pd, k, c, pd.x0, pd.y0, w);
                for (int j = 0; j < e.getHistorySize(); j++) penAt(pd, k, c, e.getHistoricalX(j), e.getHistoricalY(j), w);
                penAt(pd, k, c, e.getX(), e.getY(), w);
                r = pd.pen.on(pd.base, pd.key);
                refusedNote = r.refused != null ? r.refused : "";
            } else {
                double[] p = pointAt(pd.s, pd.d, pd.key, k, e.getX(), e.getY(), w);
                // (the line's ends stay at the mix's: pulled inside, they swept every point on the way off)
                double x0 = pd.base[pd.at][0];
                if (x0 == 0 || MixOverride.drawSec(x0, pd.d.unit, c.beatSec, c.glide) >= pd.s.D - 0.01) p[0] = x0;
                r = DrawEdit.move(pd.base, pd.at, p);
                pd.i = r.i;
            }
            pd.moved = true;
            if (r.pts != null) pd.d = DrawEdit.withPoints(pd.d, pd.key, pd.out, r.pts);
        }

        private void penAt(PointDrag pd, int k, Ctx c, float px, float py, int w) {
            double t = Math.max(0, Math.min(T(px, w), pd.s.D));
            pd.pen.add(MixOverride.drawX(t, pd.d.unit, c.beatSec, c.glide), DrawEdit.value(pd.key, DrawEdit.edge(N(pd.key, k, py, getHeight()))));
        }

        /** The chosen curve on top: bold, with its points (the one under the finger white). */
        private void drawPoints(Canvas g, Overview o, int w, int h) {
            if (!drawOn(o)) return;
            String key = drawKey;
            int lane = DrawEdit.laneOf(key);
            PointDrag pd = pdrag;
            MixOverride.Drawing d = pd != null && pd.d != null ? pd.d : drawingOf(o.override, lane);
            if (d == null) return;
            Ctx c = ctxOf(o);
            float dd = getResources().getDisplayMetrics().density;
            float x0 = X(0, w), x1 = X(o.D, w);
            int color = LANE_COLORS[lane];
            float[][][] both = new float[2][][];
            for (int k = 0; k < 2; k++) {
                double[][] pts = DrawEdit.points(d, key, k == 0);
                if (pts.length == 0) continue;
                float[][] xy = new float[pts.length][];
                for (int i = 0; i < pts.length; i++) {
                    xy[i] = new float[]{X(MixOverride.drawSec(pts[i][0], d.unit, c.beatSec, c.glide), w), Y(key, k, DrawEdit.norm(key, pts[i][1]), h)};
                }
                both[k] = xy;
                // the curve inside the window only
                g.save();
                g.clipRect(x0, 0, x1, h);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.5f * dd);
                paint.setColor(color);
                Path path = new Path();
                path.moveTo(x0, xy[0][1]);
                for (float[] q : xy) path.lineTo(q[0], q[1]);
                path.lineTo(x1, xy[xy.length - 1][1]);
                g.drawPath(path, paint);
                g.restore();
            }
            // §14 rule 5: Spotify's handles, 10 dp across: the card's colour ringed 2.5 dp in the lane's
            // (the dragged one filled white); whole, not clipped, at the window's edges
            for (int k = 0; k < 2; k++) {
                float[][] xy = both[k];
                if (xy == null) continue;
                for (int i = 0; i < xy.length; i++) {
                    boolean held = pd != null && pd.pen == null && pd.out == (k == 0) && pd.i == i;
                    float r = 3.75f * dd;
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(held ? 0xFFFFFFFF : CARD);
                    g.drawCircle(xy[i][0], xy[i][1], r, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.5f * dd);
                    paint.setColor(color);
                    g.drawCircle(xy[i][0], xy[i][1], r, paint);
                }
            }
            paint.setStyle(Paint.Style.FILL);
        }

        private float X(double t, int w) {
            return (float) ((t - t0) / (t1 - t0) * w);
        }

        private double T(float x, int w) {
            return t0 + (x / (double) w) * (t1 - t0);
        }

        /** The picture; song [dragLane]'s waveform (-1: none) [shift] song seconds on, as a drag moved it. */
        private Bitmap drawStatic(Overview o, int w, int h, Waves.Wave wa, Waves.Wave wb, int dragLane, double shift) {
            // one bitmap reused while the size holds (a pinch redraws it on every step)
            Bitmap b = layer;
            if (b != null && b.getWidth() == w && b.getHeight() == h) b.eraseColor(0);
            else b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas g = new Canvas(b);
            float d = getResources().getDisplayMetrics().density;
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            float gap = 10 * d, laneH = (h - gap * 3) / 2;
            float[] top = {gap, gap * 2 + laneH};
            // (no grey well: the card's own background; the window and its grid are drawn under this
            // layer in drawWindow, §14 rule 4)
            float fx0 = X(0, w), fx1 = X(o.D, w);
            // the waveforms (§14 rule 3), each as Spotify draws it: the bands mirrored about the
            // song's centre line, always back to front low, mid (its outer 1 dp orange), high; each
            // column the loudest moment of the time it covers and 50 ms each side (rule 11)
            Waves.Wave[] waves = {wa, wb};
            float[] v = new float[3];
            float step = 2 * d;
            p.setStyle(Paint.Style.FILL);
            for (int lane = 0; lane < 2; lane++) {
                float yMid = top[lane] + laneH / 2, half = laneH / 2 - 2 * d;
                Waves.Wave wave = waves[lane];
                if (wave == null) continue;
                double sh = lane == dragLane ? shift : 0;
                for (float x = 0; x < w; x += step) {
                    double t = T(x + step / 2, w);
                    double tt = track(o, lane, t) + sh;
                    if (Double.isNaN(tt) || tt < 0) continue;
                    double ta = track(o, lane, T(x, w)) + sh, tb = track(o, lane, T(x + step, w)) + sh;
                    // (a column over a cue jump: only the spot in its middle, not all between the two)
                    if (tb < ta || tb - ta > 4 * (T(x + step, w) - T(x, w))) ta = tb = tt;
                    double from = Math.min(tt, Double.isNaN(ta) ? tt : ta), to = Math.max(tt, Double.isNaN(tb) ? tt : tb);
                    if (!wave.peaks(from, to, v)) continue;
                    // dimmed outside the window (§14 rule 3): the playing song after it, the next song
                    // before it; by the window, not the volume (a loop mix's A goes quiet inside it). On
                    // the mix's clock, so a drag keeps the dimmed part at the window's edge
                    int[] colors = o.dimmed(lane, t) ? BAND_DIM : BAND_COLORS;
                    for (int k = 0; k < 3; k++) {
                        float amp = v[k] * half;
                        if (amp < 0.5f) continue;
                        if (k == 1) {
                            p.setColor(colors[2]);
                            g.drawRect(x, yMid - amp, x + step, yMid + amp, p);
                            if (amp <= d) continue;
                            p.setColor(colors[1]);
                            g.drawRect(x, yMid - amp + d, x + step, yMid + amp - d, p);
                        } else {
                            p.setColor(colors[k == 0 ? 0 : 3]);
                            g.drawRect(x, yMid - amp, x + step, yMid + amp, p);
                        }
                    }
                }
            }
            // each song's volume, from the plan's curves: 2.5 dp, solid, inside the window as every
            // lane (rule 5); a stand-in fade's fainter
            p.setColor(VOLUME);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.5f * d);
            p.setStrokeJoin(Paint.Join.ROUND);
            if (o.provisional) p.setAlpha(170);
            for (int lane = 0; lane < 2; lane++) {
                float y0 = top[lane] + laneH - d, span = laneH - 4 * d;
                Path path = new Path();
                boolean first = true;
                for (float x = Math.max(0, fx0); x <= Math.min(w, fx1); x += step) {
                    double t = T(x, w);
                    float y = (float) (y0 - (lane == 0 ? o.gainOut(t) : o.gainIn(t)) * span);
                    if (first) path.moveTo(x, y);
                    else path.lineTo(x, y);
                    first = false;
                }
                g.drawPath(path, p);
            }
            p.setAlpha(255);
            // the EQ (bass, then highs; 0 dB at the top of the lane, the cut at its bottom) and the
            // filters (log Hz: 20 Hz at the bottom, 20 kHz at the top, as each song's filter opens);
            // a lane's first curve at full colour, the others fainter (rule 5)
            if (o.curves != null && o.loop == null) {
                for (int lane = 0; lane < 2; lane++) {
                    Map<String, double[][]> side = lane == 0 ? o.curves.out : o.curves.in;
                    curve(g, p, side.get("bassDb"), top[lane], laneH, fx0, fx1, w, EQ, 4);
                    curve(g, p, side.get("highDb"), top[lane], laneH, fx0, fx1, w, (EQ & 0x00FFFFFF) | 0xAA000000, 0);
                    curve(g, p, side.get("lowpassHz"), top[lane], laneH, fx0, fx1, w, EFFECT, 1);
                    curve(g, p, side.get("highpassHz"), top[lane], laneH, fx0, fx1, w, (EFFECT & 0x00FFFFFF) | 0xAA000000, 2);
                    curve(g, p, side.get("midDb"), top[lane], laneH, fx0, fx1, w, (EQ & 0x00FFFFFF) | 0x77000000, 0);
                    curve(g, p, side.get("noise"), top[lane], laneH, fx0, fx1, w, (EFFECT & 0x00FFFFFF) | 0xAA000000, 3);
                    curve(g, p, side.get("echoSend"), top[lane], laneH, fx0, fx1, w, FX, 3);
                    curve(g, p, side.get("reverbSend"), top[lane], laneH, fx0, fx1, w, (FX & 0x00FFFFFF) | 0xBB000000, 3);
                    curve(g, p, side.get("delaySend"), top[lane], laneH, fx0, fx1, w, (FX & 0x00FFFFFF) | 0x88000000, 3);
                }
            }
            // (no frame and no bars chip: the window has no border, and the length is the pill, rules 4 and 7)
            return b;
        }

        /** The song second deck [lane] (0: the playing song) is drawn at for mix time t, heard or not (§14 rule 3); NaN: none. */
        private static double track(Overview o, int lane, double t) {
            return lane == 0 ? o.outDrawTrack(t) : o.inDrawTrack(t);
        }

        /**
         * One lane's curve inside the window. kind 0: dB (0 at the top, the cut at the bottom); 1: low-pass Hz; 2: high-pass Hz;
         * 3: an amount 0..1; 4: the bass on Spotify's knob (editor.md §3 "The bass band": out at the bottom, flat at the top, a boost held there).
         */
        private void curve(Canvas g, Paint p, double[][] pts, float top, float laneH, float fx0, float fx1, int w, int color, int kind) {
            if (pts == null || pts.length == 0) return;
            float d = getResources().getDisplayMetrics().density;
            float y0 = top + 2 * d, span = laneH - 6 * d;
            p.setColor(color);
            p.setStrokeWidth(2.5f * d);   // §14 rule 5: 2.5 dp, solid as Spotify draws every lane
            Path path = new Path();
            boolean first = true;
            for (float x = Math.max(0, fx0); x <= Math.min(w, fx1); x += 2 * d) {
                double val = valueAt(pts, T(x, w), kind == 1 || kind == 2);
                double f = kind == 3 ? Math.min(1, Math.max(0, val)) : kind == 0 ? 1 - Math.min(1, Math.max(0, val / cutDb()))
                        : kind == 4 ? Math.min(1, 2 * app.ayham.extension.music.automix.MixOverride.yOfBassDb(val))
                        : Math.log(Math.max(20, val) / 20) / Math.log(1000);
                if (kind == 2) f = 1 - f;
                float y = (float) (y0 + (1 - f) * span);
                if (first) path.moveTo(x, y);
                else path.lineTo(x, y);
                first = false;
            }
            g.drawPath(path, p);
        }

        private static double cutDb() {
            return app.ayham.extension.music.automix.Planner.BASS_CUT_DB;
        }

        /** A curve at t, held outside its points; Hz between points geometric (plan.schema.json). */
        private static double valueAt(double[][] pts, double t, boolean geo) {
            if (t <= pts[0][0]) return pts[0][1];
            for (int i = 1; i < pts.length; i++) {
                double a = pts[i - 1][0], b = pts[i][0];
                if (t > b) continue;
                if (b - a < 1e-9) return pts[i][1];
                double x = (t - a) / (b - a), va = pts[i - 1][1], vb = pts[i][1];
                return geo && va > 0 && vb > 0 ? va * Math.pow(vb / va, x) : va + (vb - va) * x;
            }
            return pts[pts.length - 1][1];
        }
    }
}
