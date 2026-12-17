package dev.custom.gboardpatches.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Vibrator;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import java.lang.reflect.Method;

/**
 * Dialog for configuring Backspace Repeat Haptic Feedback style and custom strength.
 * Supports:
 *   0 = Match Gboard keypress (performBasicTapEffect)
 *   1 = Light crisp tick (performHapticTextHandleEffect)
 *   2 = Subtle release (performKeyReleaseEffect)
 *   3 = Custom strength (1-100ms via Gboard's native PressEffectPlayer.f(int))
 */
public class BackspaceHapticsDialog {

    private static final String[] STYLE_TITLES = new String[] {
        "Match Gboard keypress",
        "Light crisp tick",
        "Subtle release",
        "Custom strength"
    };

    private static final String[] STYLE_DESCS = new String[] {
        "Follows your Gboard keypress vibration strength slider",
        "Crisp text-handle tick — works regardless of Gboard slider setting",
        "Soft key-up release click — works regardless of Gboard slider setting",
        "Exact pulse strength (1–100: % intensity with modern primitives, ms otherwise)"
    };

    public static void show(final Context context, final Object preference) {
        if (context == null) return;

        int initialStyle = GlideTrailPreferences.getPrefInt(context, GlideTrailPreferences.PREF_BACKSPACE_STYLE, 0);
        if (initialStyle < 0 || initialStyle > 3) initialStyle = 0;

        int initialStrength = GlideTrailPreferences.getPrefInt(context, GlideTrailPreferences.PREF_BACKSPACE_STRENGTH_MS, 35);
        if (initialStrength < 1) initialStrength = 1;
        if (initialStrength > 100) initialStrength = 100;

        final int[] selectedStyle = new int[] { initialStyle };
        final int[] selectedStrength = new int[] { initialStrength };

        ScrollView scrollView = new ScrollView(context);
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = UiThemeHelper.dpToPx(context, 16);
        layout.setPadding(pad, pad, pad, pad);
        scrollView.addView(layout);

        final LinearLayout[] optionCards = new LinearLayout[4];
        final TextView[] optionTitleViews = new TextView[4];

        // Custom strength panel (visible only when style == 3)
        final LinearLayout customPanel = new LinearLayout(context);
        customPanel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cpLp.topMargin = UiThemeHelper.dpToPx(context, 8);
        cpLp.bottomMargin = UiThemeHelper.dpToPx(context, 4);
        customPanel.setLayoutParams(cpLp);
        int cpPad = UiThemeHelper.dpToPx(context, 12);
        customPanel.setPadding(cpPad, cpPad, cpPad, cpPad);
        customPanel.setBackground(UiThemeHelper.makePillDrawable(context, false, 12));

        final TextView strengthLabel = new TextView(context);
        strengthLabel.setText("Strength: " + selectedStrength[0] + " (% / ms)");
        strengthLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        strengthLabel.setTypeface(null, Typeface.BOLD);
        strengthLabel.setTextColor(UiThemeHelper.accentColor(context));
        strengthLabel.setGravity(Gravity.CENTER);
        customPanel.addView(strengthLabel);

        final SeekBar strengthBar = new SeekBar(context);
        strengthBar.setMax(99); // 1..100
        strengthBar.setProgress(selectedStrength[0] - 1);
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sbLp.topMargin = UiThemeHelper.dpToPx(context, 8);
        sbLp.bottomMargin = UiThemeHelper.dpToPx(context, 8);
        strengthBar.setLayoutParams(sbLp);
        customPanel.addView(strengthBar);

        HorizontalScrollView presetScroll = new HorizontalScrollView(context);
        presetScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout presetRow = new LinearLayout(context);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        presetScroll.addView(presetRow);

        final int[] presets = new int[] { 10, 20, 35, 50, 75, 100 };
        for (final int ms : presets) {
            Button chip = new Button(context);
            chip.setText(String.valueOf(ms));
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            chip.setTextColor(UiThemeHelper.chipText(context, false));
            chip.setBackground(UiThemeHelper.makePillDrawable(context, false, 12));
            chip.setPadding(UiThemeHelper.dpToPx(context, 10), UiThemeHelper.dpToPx(context, 2),
                UiThemeHelper.dpToPx(context, 10), UiThemeHelper.dpToPx(context, 2));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, UiThemeHelper.dpToPx(context, 32));
            clp.rightMargin = UiThemeHelper.dpToPx(context, 6);
            chip.setLayoutParams(clp);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedStrength[0] = ms;
                    strengthBar.setProgress(ms - 1);
                    strengthLabel.setText("Strength: " + ms + " (% / ms)");
                    triggerSamplePulse(context, v, 3, ms);
                }
            });
            presetRow.addView(chip);
        }
        customPanel.addView(presetScroll);

        strengthBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedStrength[0] = progress + 1;
                strengthLabel.setText("Strength: " + selectedStrength[0] + " (% / ms)");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                triggerSamplePulse(context, seekBar, 3, selectedStrength[0]);
            }
        });

        final Runnable refreshCards = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 4; i++) {
                    boolean isSel = (selectedStyle[0] == i);
                    optionCards[i].setBackground(UiThemeHelper.makePillDrawable(context, isSel, 12));
                    optionTitleViews[i].setTextColor(UiThemeHelper.chipText(context, isSel));
                }
                customPanel.setVisibility(selectedStyle[0] == 3 ? View.VISIBLE : View.GONE);
            }
        };

        for (int i = 0; i < 4; i++) {
            final int styleIdx = i;
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            int cPadH = UiThemeHelper.dpToPx(context, 14);
            int cPadV = UiThemeHelper.dpToPx(context, 10);
            card.setPadding(cPadH, cPadV, cPadH, cPadV);
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = UiThemeHelper.dpToPx(context, 8);
            card.setLayoutParams(cardLp);
            card.setClickable(true);

            TextView tView = new TextView(context);
            tView.setText(STYLE_TITLES[i]);
            tView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            tView.setTypeface(null, Typeface.BOLD);

            TextView dView = new TextView(context);
            dView.setText(STYLE_DESCS[i]);
            dView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            dView.setTextColor(UiThemeHelper.secondaryText(context));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.topMargin = UiThemeHelper.dpToPx(context, 2);
            dView.setLayoutParams(dlp);

            card.addView(tView);
            card.addView(dView);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedStyle[0] = styleIdx;
                    refreshCards.run();
                    triggerSamplePulse(context, v, styleIdx, selectedStrength[0]);
                }
            });

            optionCards[i] = card;
            optionTitleViews[i] = tView;
            layout.addView(card);
        }

        layout.addView(customPanel);

        // Test Vibration Button
        Button testBtn = new Button(context);
        testBtn.setText("Tap to test haptic feel");
        testBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        testBtn.setTextColor(UiThemeHelper.chipText(context, false));
        testBtn.setBackground(UiThemeHelper.makePillDrawable(context, false, 12));
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, UiThemeHelper.dpToPx(context, 40));
        tbLp.topMargin = UiThemeHelper.dpToPx(context, 8);
        testBtn.setLayoutParams(tbLp);
        testBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerSamplePulse(context, v, selectedStyle[0], selectedStrength[0]);
            }
        });
        layout.addView(testBtn);

        refreshCards.run();

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Backspace Repeat Haptic Style");
        builder.setView(scrollView);

        builder.setPositiveButton("Apply", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                GlideTrailPreferences.savePrefInt(context, GlideTrailPreferences.PREF_BACKSPACE_STYLE, selectedStyle[0]);
                GlideTrailPreferences.savePrefInt(context, GlideTrailPreferences.PREF_BACKSPACE_STRENGTH_MS, selectedStrength[0]);
                GlideTrailPreferences.setSummary(
                    preference,
                    GlideTrailPreferences.formatBackspaceStyleSummary(selectedStyle[0], selectedStrength[0])
                );
            }
        });

        builder.setNeutralButton("Reset (Default)", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                GlideTrailPreferences.savePrefInt(context, GlideTrailPreferences.PREF_BACKSPACE_STYLE, 0);
                GlideTrailPreferences.savePrefInt(context, GlideTrailPreferences.PREF_BACKSPACE_STRENGTH_MS, 35);
                GlideTrailPreferences.setSummary(
                    preference,
                    GlideTrailPreferences.formatBackspaceStyleSummary(0, 35)
                );
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    /**
     * Fires a live preview haptic matching the selected style so users can feel it immediately.
     */
    private static void triggerSamplePulse(Context context, View view, int style, int strengthMs) {
        try {
            if (style == 1) {
                // HapticFeedbackConstants.TEXT_HANDLE_MOVE = 9 (API 27+)
                if (view != null) view.performHapticFeedback(9);
                return;
            }
            if (style == 2) {
                // HapticFeedbackConstants.KEYBOARD_RELEASE = 7 (API 27+)
                if (view != null) view.performHapticFeedback(7);
                return;
            }
            if (style == 3 && context != null) {
                Vibrator vib = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
                if (vib != null) {
                    if (Build.VERSION.SDK_INT >= 26) {
                        Class<?> veClass = Class.forName("android.os.VibrationEffect");
                        Object effect = null;
                        // Prefer PRIMITIVE_CLICK composition on API 30+ (matches Gboard PressEffectPlayerImpl.f)
                        if (Build.VERSION.SDK_INT >= 30) {
                            try {
                                Method startComp = veClass.getMethod("startComposition");
                                Object comp = startComp.invoke(null);
                                Method addPrim = comp.getClass().getMethod("addPrimitive", int.class, float.class);
                                float scale = Math.max(0.05f, Math.min(1.0f, strengthMs * 0.01f));
                                addPrim.invoke(comp, 1, scale); // PRIMITIVE_CLICK = 1
                                Method compose = comp.getClass().getMethod("compose");
                                effect = compose.invoke(comp);
                            } catch (Throwable ignored) {}
                        }
                        if (effect == null) {
                            Method createOneShot = veClass.getMethod("createOneShot", long.class, int.class);
                            effect = createOneShot.invoke(null, (long) strengthMs, -1);
                        }
                        Method vibrateMethod = vib.getClass().getMethod("vibrate", veClass);
                        vibrateMethod.invoke(vib, effect);
                        return;
                    } else {
                        vib.vibrate(strengthMs);
                        return;
                    }
                }
            }
            // Style 0 or fallback: HapticFeedbackConstants.KEYBOARD_TAP = 3
            if (view != null) view.performHapticFeedback(3);
        } catch (Throwable ignored) {}
    }
}
