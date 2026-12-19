package app.nexyr.extension.gboard;

import android.app.Activity;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Process;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/**
 * The patches' page in Gboard's settings. Some values are read when the keyboard starts: when one
 * of them changed, the keyboard restarts on leaving the page.
 */
public final class SettingsActivity extends Activity {
    private LinearLayout list;
    private boolean restartNeeded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NexyrSettings.use(this);
        setTitle("nexyr patches");

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        list.setPadding(pad, dp(8), pad, dp(24));
        scroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);

        boolean trackpad = TrackpadTuning.sensitivityApplied() != 0 || TrackpadShiftSelect.applied() != 0;
        if (trackpad) {
            section("Trackpad");
            slider("Cursor speed", "In percent of Gboard's: lower moves the cursor less for the same finger move.",
                    NexyrSettings.SPEED, TrackpadTuning.speedPercent(), 20, 200, 5, "%", true);
            slider("Start distance", "Finger travel before the cursor starts moving, in percent of one cursor step.",
                    NexyrSettings.START, TrackpadTuning.startPercent(), 10, 100, 5, "%", true);
            toggle("Linear movement", "The cursor follows the finger: the same speed whether it moves slowly or fast, "
                            + "diagonal moves kept, no stop at word ends.",
                    NexyrSettings.LINEAR, TrackpadTuning.linear(), true);
            slider("Activation distance", "Finger travel on the space bar that opens the trackpad, with no waiting. "
                            + "0: Gboard's rule (keep moving for about 150 ms).",
                    NexyrSettings.ACTIVATION, TrackpadTuning.activationDistanceMm(), 0, 10, 1, " mm", true);
            toggle("Start from any key", "A swipe from any key but Shift opens the trackpad. "
                            + "Warning: glide typing then no longer works.",
                    NexyrSettings.ANY_KEY, TrackpadTuning.anyKey(), false);
            toggle("Trackpad while ?123 is held", "Hold ?123 (ABC on the symbols keyboard): another finger moves "
                            + "the cursor. Lifting that finger keeps the trackpad; lifting ?123 closes it. Slide the ?123 "
                            + "finger up onto Shift to select text.",
                    NexyrSettings.HOLD_SYMBOLS, TrackpadTuning.holdSymbols(), false);
            toggle("Keep the cursor on the first and last lines", "Moving up on the first line (down on the last) "
                            + "does not send the cursor to the start (end) of the text, unless the finger keeps going.",
                    NexyrSettings.EDGE_LINES, TrackpadTuning.edgeLines(), false);
        }
        if (TrackpadShiftSelect.applied() != 0) {
            section("Trackpad Shift selection");
            toggle("Shift key on the trackpad", "Hold it with one finger while the other moves the cursor to select text.",
                    NexyrSettings.SHIFT_SELECT, TrackpadShiftSelect.enabled(), false);
        }
        if (ShiftDelete.applied() != 0) {
            section("Shift + delete");
            toggle("Shift + delete deletes a word", "While Shift is held, delete removes the word before the cursor "
                    + "(or the selection), and keeps going while held.", NexyrSettings.SHIFT_DELETE, ShiftDelete.enabled(), false);
        }
        note("Settings marked ↻ apply when the keyboard restarts: it restarts when you leave this page.");
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (restartNeeded && isFinishing()) {
            // The keyboard reads these when it starts: Android starts it again when it is next needed.
            Process.killProcess(Process.myPid());
        }
    }

    private void section(String title) {
        TextView text = new TextView(this);
        text.setText(title);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setTextColor(themeColor(android.R.attr.colorAccent));
        text.setPadding(0, dp(20), 0, dp(4));
        list.addView(text);
    }

    private void note(String message) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        text.setAlpha(0.7f);
        text.setPadding(0, dp(24), 0, 0);
        list.addView(text);
    }

    private LinearLayout texts(String title, String summary, boolean restart) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(this);
        titleView.setText(restart ? title + "  ↻" : title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        box.addView(titleView);
        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setAlpha(0.7f);
        box.addView(summaryView);
        return box;
    }

    private void toggle(String title, String summary, String key, boolean value, boolean restart) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(12), 0, dp(12));
        LinearLayout box = texts(title, summary, restart);
        row.addView(box, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch toggle = new Switch(this);
        toggle.setChecked(value);
        toggle.setPadding(dp(12), 0, 0, 0);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            NexyrSettings.putBool(key, checked);
            if (restart) restartNeeded = true;
        });
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        list.addView(row);
    }

    private void slider(String title, String summary, String key, int value, int min, int max, int step,
                        String unit, boolean restart) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(12), 0, dp(4));
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.addView(texts(title, summary, restart), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView shown = new TextView(this);
        shown.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        shown.setPadding(dp(12), 0, 0, 0);
        shown.setText(value + unit);
        head.addView(shown);
        row.addView(head);
        SeekBar bar = new SeekBar(this);
        bar.setMax((max - min) / step);
        bar.setProgress((Math.max(min, Math.min(max, value)) - min) / step);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = min + progress * step;
                shown.setText(v + unit);
                if (fromUser) {
                    NexyrSettings.putInt(key, v);
                    if (restart) restartNeeded = true;
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        row.addView(bar);
        list.addView(row);
    }

    private int themeColor(int attr) {
        TypedArray a = obtainStyledAttributes(new int[] {attr});
        try {
            return a.getColor(0, 0xFF1A73E8);
        } finally {
            a.recycle();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
