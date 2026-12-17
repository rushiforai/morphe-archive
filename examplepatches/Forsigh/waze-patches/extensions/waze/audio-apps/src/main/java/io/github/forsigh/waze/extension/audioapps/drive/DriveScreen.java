package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import io.github.forsigh.waze.extension.audioapps.Brand;
import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;

/**
 * Base of the driving assistant's screens: the panel's colours (handed over by the mod's settings
 * panel), a scrolling list, and the row kinds the screens need (switch, choice, number, link, info).
 * Built in code: an extension carries no layouts.
 */
abstract class DriveScreen extends Activity {
    protected Brand.Palette palette;
    protected LinearLayout list;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        palette = Brand.palette(this, getIntent());
        getWindow().setStatusBarColor(palette.bg);
        getWindow().setNavigationBarColor(palette.bg);
        if (!palette.night) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(palette.bg);
        root.setFitsSystemWindows(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        TextView title = text(title(), 22, palette.text, true);
        title.setPadding(dp(20), dp(18), dp(20), dp(8));
        page.addView(title);
        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, 0, 0, dp(32));
        scroll.addView(list);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(page);
        setContentView(root);
        build();
    }

    protected abstract String title();

    /** Fills {@link #list}; called again by {@link #rebuild}. */
    protected abstract void build();

    protected void rebuild() {
        list.removeAllViews();
        build();
    }

    protected int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    protected TextView text(String value, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    protected void section(String label) {
        TextView v = text(T.upper(label), 12, palette.muted, false);
        v.setLetterSpacing(0.08f);
        v.setPadding(dp(20), dp(20), dp(20), dp(6));
        list.addView(v);
    }

    protected LinearLayout shell(String title, String summary) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(60));
        row.setPadding(dp(20), dp(10), dp(20), dp(10));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(text(title, 16, palette.text, false));
        if (summary != null && !summary.isEmpty()) {
            TextView sub = text(summary, 13, palette.muted, false);
            sub.setPadding(0, dp(2), 0, 0);
            col.addView(sub);
        }
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        list.addView(row);
        return row;
    }

    /** A switch bound to a setting; {@code after} runs on change (may be null). */
    protected void switchRow(final String title, String summary, final String key, final Runnable after) {
        final LinearLayout row = shell(title, summary);
        final View thumb = new View(this);
        final GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(dp(15));
        FrameLayout toggle = new FrameLayout(this);
        toggle.setBackground(track);
        GradientDrawable knob = new GradientDrawable();
        knob.setShape(GradientDrawable.OVAL);
        knob.setColor(Color.WHITE);
        thumb.setBackground(knob);
        toggle.addView(thumb, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER_VERTICAL));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(52), dp(30));
        lp.leftMargin = dp(16);
        row.addView(toggle, lp);
        paint(track, thumb, DriveConfig.on(key));
        row.setContentDescription(title);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean on = !DriveConfig.on(key);
                DriveConfig.set(key, on);
                paint(track, thumb, on);
                if (after != null) after.run();
            }
        });
    }

    private void paint(GradientDrawable track, View thumb, boolean on) {
        track.setColor(on ? palette.accent : (palette.night ? 0xFF5F6368 : 0xFFBDC1C6));
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) thumb.getLayoutParams();
        p.gravity = Gravity.CENTER_VERTICAL | (on ? Gravity.END : Gravity.START);
        p.leftMargin = dp(4);
        p.rightMargin = dp(4);
        thumb.setLayoutParams(p);
    }

    /** One choice among labels, stored as its index. */
    protected void choiceRow(final String title, final String key, final String[] labels, final Runnable after) {
        int cur = Math.max(0, Math.min(labels.length - 1, DriveConfig.num(key)));
        final LinearLayout row = shell(title, labels[cur]);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(DriveScreen.this, dialogTheme())
                        .setTitle(title)
                        .setSingleChoiceItems(labels, DriveConfig.num(key), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int which) {
                                DriveConfig.set(key, which);
                                d.dismiss();
                                if (after != null) after.run();
                                rebuild();
                            }
                        })
                        .show();
            }
        });
    }

    /**
     * A number: shown and typed as {@code stored / scale} with {@code unit}, kept within [min, max]
     * (in stored units).
     */
    protected void numberRow(final String title, final String key, final String unit, final int min, final int max,
                             final int scale, final boolean signed) {
        int v = DriveConfig.num(key);
        final LinearLayout row = shell(title, format(v, scale, signed) + (unit.isEmpty() ? "" : " " + unit));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final EditText input = new EditText(DriveScreen.this);
                int type = InputType.TYPE_CLASS_NUMBER;
                if (scale > 1) type |= InputType.TYPE_NUMBER_FLAG_DECIMAL;
                if (signed) type |= InputType.TYPE_NUMBER_FLAG_SIGNED;
                input.setInputType(type);
                input.setText(format(DriveConfig.num(key), scale, false));
                input.setSelectAllOnFocus(true);
                AlertDialog dlg = new AlertDialog.Builder(DriveScreen.this, dialogTheme())
                        .setTitle(title + (unit.isEmpty() ? "" : " (" + unit + ")"))
                        .setView(DriveUi.wrapInput(DriveScreen.this, input, palette.night))
                        .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int which) {
                                String raw = input.getText().toString().trim().replace(',', '.');
                                try {
                                    int value = (int) Math.round(Double.parseDouble(raw) * scale);
                                    DriveConfig.set(key, Math.max(min, Math.min(max, value)));
                                } catch (NumberFormatException ignored) {
                                }
                                rebuild();
                            }
                        })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
                DriveUi.styleDialog(DriveScreen.this, dlg, palette.night);
            }
        });
    }

    /**
     * A distance setting stored in km, shown and edited in miles when Waze uses imperial units.
     */
    protected void distanceKmRow(final String title, final String key, final int minKm, final int maxKm) {
        final boolean imperial = RadarApi.imperial();
        final String unit = imperial ? "mi" : "km";
        int shown = kmToDisplay(DriveConfig.num(key), imperial);
        final LinearLayout row = shell(title, shown + " " + unit);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final EditText input = new EditText(DriveScreen.this);
                input.setInputType(InputType.TYPE_CLASS_NUMBER);
                input.setText(String.valueOf(kmToDisplay(DriveConfig.num(key), imperial)));
                input.setSelectAllOnFocus(true);
                AlertDialog dlg = new AlertDialog.Builder(DriveScreen.this, dialogTheme())
                        .setTitle(title + " (" + unit + ")")
                        .setView(DriveUi.wrapInput(DriveScreen.this, input, palette.night))
                        .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int which) {
                                String raw = input.getText().toString().trim().replace(',', '.');
                                try {
                                    int km = displayToKm(Double.parseDouble(raw), imperial, minKm, maxKm);
                                    DriveConfig.set(key, km);
                                } catch (NumberFormatException ignored) {
                                }
                                rebuild();
                            }
                        })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
                DriveUi.styleDialog(DriveScreen.this, dlg, palette.night);
            }
        });
    }

    /** Converts a stored km setting to the display unit (km or mi). Pure. */
    static int kmToDisplay(int km, boolean imperial) {
        return imperial ? (int) Math.round(km / 1.609344) : km;
    }

    /** Converts a user-entered distance (km or mi) back to clamped km. Pure. */
    static int displayToKm(double val, boolean imperial, int minKm, int maxKm) {
        int km = (int) Math.round(imperial ? val * 1.609344 : val);
        return Math.max(minKm, Math.min(maxKm, km));
    }

    /** A text setting. */
    protected void textRow(final String title, final String key, final String hint, final Runnable after) {
        String v = DriveConfig.text(key);
        final LinearLayout row = shell(title, v.isEmpty() ? hint : v);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final EditText input = new EditText(DriveScreen.this);
                input.setSingleLine(true);
                input.setText(DriveConfig.text(key));
                AlertDialog dlg = new AlertDialog.Builder(DriveScreen.this, dialogTheme())
                        .setTitle(title)
                        .setView(DriveUi.wrapInput(DriveScreen.this, input, palette.night))
                        .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int which) {
                                DriveConfig.set(key, input.getText().toString().trim());
                                if (after != null) after.run();
                                rebuild();
                            }
                        })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
                DriveUi.styleDialog(DriveScreen.this, dlg, palette.night);
            }
        });
    }

    protected void linkRow(String title, String summary, final Runnable action) {
        LinearLayout row = shell(title, summary);
        TextView chevron = text("›", 24, palette.muted, false);
        chevron.setGravity(Gravity.CENTER);
        row.addView(chevron, new LinearLayout.LayoutParams(dp(32), dp(32)));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action.run();
            }
        });
    }

    protected void infoRow(String title, String value) {
        shell(title, value);
    }

    protected void note(String value) {
        TextView t = text(value, 13, palette.muted, false);
        t.setPadding(dp(20), dp(4), dp(20), dp(8));
        list.addView(t);
    }

    protected int dialogTheme() {
        return palette.night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    static String format(int v, int scale, boolean signed) {
        String s = scale <= 1 ? String.valueOf(v)
                : String.format(java.util.Locale.ROOT, scale == 10 ? "%.1f" : "%.3f", v / (double) scale);
        return signed && v > 0 ? "+" + s : s;
    }
}
