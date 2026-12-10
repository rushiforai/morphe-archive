package io.github.forsigh.waze.extension.audioapps;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import io.github.forsigh.waze.extension.audioapps.Brand;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Map;
import java.util.Set;

/**
 * A bottom sheet in Waze's own look listing the media apps on the phone, a switch per app Waze should
 * offer. Declared in the manifest by the patch. Colours are Waze's: panel #202124 in the dark, white in
 * the light, accent #0099FF.
 */
public final class AudioAppPickerActivity extends Activity {

    private Brand.Palette palette;
    private static final String KEY_CHANGED = "changed";

    private boolean changed;
    private boolean night;
    private boolean fromSettings;

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private int panelColor() {
        return palette.bg;
    }

    private int textColor() {
        return palette.text;
    }

    private int mutedColor() {
        return palette.muted;
    }

    private int dividerColor() {
        return palette.divider;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // A rotation rebuilds the activity: a change made before it must still restart Waze.
        changed = savedInstanceState != null && savedInstanceState.getBoolean(KEY_CHANGED);
        fromSettings = getIntent() != null && getIntent().getBooleanExtra("from_settings", false);
        palette = Brand.palette(this, getIntent());
        night = palette.night;
        final Context context = getApplicationContext();
        final Set<String> enabled = AudioApps.enabled(context);
        Map<String, String> apps = AudioApps.installedMediaApps(context);

        // The sheet runs down to the screen edge: the navigation bar takes the sheet's colour.
        getWindow().setNavigationBarColor(panelColor());

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#99000000"));
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        final LinearLayout sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true); // taps inside the sheet must not reach the dismiss layer
        GradientDrawable sheetBackground = new GradientDrawable();
        sheetBackground.setColor(panelColor());
        float corner = dp(28);
        sheetBackground.setCornerRadii(new float[]{corner, corner, corner, corner, 0, 0, 0, 0});
        sheet.setBackground(sheetBackground);
        final int side = dp(24);
        sheet.setPadding(side, dp(12), side, dp(20));

        // The grab handle Waze's own panels carry.
        View handle = new View(this);
        GradientDrawable handleShape = new GradientDrawable();
        handleShape.setColor(night ? Color.parseColor("#5F6368") : Color.parseColor("#DADCE0"));
        handleShape.setCornerRadius(dp(2));
        handle.setBackground(handleShape);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(dp(40), dp(4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = dp(16);
        sheet.addView(handle, handleParams);

        sheet.addView(text(Texts.title(), 24, textColor(), true));
        TextView subtitle = text(apps.isEmpty() ? Texts.empty() : Texts.subtitle(), 15, mutedColor(), false);
        subtitle.setPadding(0, dp(6), 0, dp(8));
        sheet.addView(subtitle);

        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        boolean first = true;
        for (Map.Entry<String, String> app : apps.entrySet()) {
            if (!first) {
                View divider = new View(this);
                divider.setBackgroundColor(dividerColor());
                rows.addView(divider, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            }
            first = false;
            rows.addView(row(context, app.getKey(), app.getValue(), enabled.contains(app.getKey())));
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(rows);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        if (!fromSettings) {
            TextView settings = text(Brand.NAME, 15, palette.accent, true);
            settings.setPadding(0, dp(12), 0, dp(12));
            settings.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent intent = Brand.carry(new Intent(), palette);
                        intent.setClassName(AudioAppPickerActivity.this,
                                "io.github.forsigh.waze.extension.audioapps.settings.ForsighSettingsActivity");
                        startActivity(intent);
                    } catch (Throwable ignored) {
                        // No panel in this build: stay on the picker.
                    }
                }
            });
            sheet.addView(settings);
        }
        TextView note = text(Texts.restartNote(), 13, mutedColor(), false);
        note.setPadding(0, dp(12), 0, dp(12));
        note.setGravity(Gravity.CENTER_HORIZONTAL);
        sheet.addView(note);

        TextView done = text(Texts.done(), 17, Color.WHITE, true);
        done.setGravity(Gravity.CENTER);
        GradientDrawable doneShape = new GradientDrawable();
        doneShape.setColor(palette.accent);
        doneShape.setCornerRadius(dp(28));
        done.setBackground(doneShape);
        done.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        sheet.addView(done, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));

        FrameLayout.LayoutParams sheetParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        root.addView(sheet, sheetParams);

        // Edge-to-edge: keep the button clear of the navigation bar (at the side in landscape), and cap
        // the sheet at 80% height.
        final int basePadding = sheet.getPaddingBottom();
        sheet.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public android.view.WindowInsets onApplyWindowInsets(View view, android.view.WindowInsets insets) {
                view.setPadding(side + insets.getSystemWindowInsetLeft(), dp(12),
                        side + insets.getSystemWindowInsetRight(), basePadding + insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        root.post(new Runnable() {
            @Override
            public void run() {
                int max = (int) (root.getHeight() * 0.8f);
                if (sheet.getHeight() > max) {
                    sheet.getLayoutParams().height = max;
                    sheet.requestLayout();
                }
            }
        });

        setContentView(root);
    }

    /** Waze-blue track when on, neutral when off; the thumb slides across. */
    private void paint(GradientDrawable track, View thumb, boolean on, boolean animate) {
        track.setColor(on ? palette.accent : (night ? Color.parseColor("#3C4043") : Color.parseColor("#DADCE0")));
        float target = on ? dp(22) : 0;
        if (animate) {
            thumb.animate().translationX(target).setDuration(150).start();
        } else {
            thumb.setTranslationX(target);
        }
    }

    private TextView text(String value, float sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return view;
    }

    private View row(final Context context, final String packageName, String label, boolean on) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(68));

        ImageView icon = new ImageView(this);
        Drawable drawable = AudioApps.launcherIcon(context, packageName);
        if (drawable != null) {
            icon.setImageDrawable(drawable);
        }
        row.addView(icon, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TextView name = text(label, 17, textColor(), false);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nameParams.leftMargin = dp(16);
        nameParams.rightMargin = dp(12);
        row.addView(name, nameParams);

        final boolean[] state = {on};
        final View thumb = new View(this);
        final GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(dp(15));
        FrameLayout toggle = new FrameLayout(this);
        toggle.setBackground(track);
        GradientDrawable thumbShape = new GradientDrawable();
        thumbShape.setShape(GradientDrawable.OVAL);
        thumbShape.setColor(Color.WHITE);
        thumb.setBackground(thumbShape);
        FrameLayout.LayoutParams thumbParams = new FrameLayout.LayoutParams(dp(22), dp(22),
                Gravity.CENTER_VERTICAL);
        thumbParams.leftMargin = dp(4);
        toggle.addView(thumb, thumbParams);
        row.addView(toggle, new LinearLayout.LayoutParams(dp(52), dp(30)));
        paint(track, thumb, state[0], false);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                state[0] = !state[0];
                paint(track, thumb, state[0], true);
                AudioApps.setEnabled(context, packageName, state[0]);
                changed = true;
            }
        });
        return row;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_CHANGED, changed);
    }

    /**
     * Every way out (Done, back gesture, tap outside) ends here. Waze builds its audio list once per
     * process, so a change needs a fresh process to show.
     */
    @Override
    public void finish() {
        // Opened from Forsigh Patches: hand the change back and let that screen offer the
        // restart, so the picker never kills Waze underneath the settings list.
        if (fromSettings) {
            setResult(changed ? RESULT_OK : RESULT_CANCELED);
            super.finish();
            return;
        }
        super.finish();
        if (!changed) {
            return;
        }
        changed = false;
        Context context = getApplicationContext();
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null || launch.getComponent() == null) {
            return;
        }
        Intent restart = Intent.makeRestartActivityTask(launch.getComponent());
        restart.setPackage(context.getPackageName());
        context.startActivity(restart);
        System.exit(0);
    }
}
