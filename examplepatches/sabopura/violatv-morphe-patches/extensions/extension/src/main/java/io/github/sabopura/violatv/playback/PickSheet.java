package io.github.sabopura.violatv.playback;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import io.github.sabopura.violatv.core.ScreenDialogs;

/**
 * A short list to pick one from, rising from the bottom over the player as Clear Stage's More sheet does (QA 1.1.0,
 * S23-8: the sleep timer's list came up as an old dialog in the middle of the screen, far from the button that opened
 * it): a handle, a title, and a row per option, 56 dp tall, the one in use ticked. A tap closes the sheet, then passes
 * on the row's place; Back or a tap outside closes it with nothing picked. It rises in 280 ms on the More sheet's curve
 * (at once while Android's animations are off), in the colours of the collab's sheets.
 */
final class PickSheet {
    /** What a pick does: [which] is the row's place. */
    interface Picked {
        void picked(int which);
    }

    private static final PathInterpolator RISE = new PathInterpolator(0.2f, 0, 0, 1);
    static final int ROW_DP = 56;

    final Dialog dialog;
    private final LinearLayout sheet;
    private final Picked picked;
    private final float density;

    private PickSheet(Context context, String title, String[] labels, int checked, Picked picked) {
        this.picked = picked;
        density = context.getResources().getDisplayMetrics().density;
        Configuration shape = context.getResources().getConfiguration();
        boolean night = shape == null || (shape.uiMode & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_NO;
        boolean nocturne = io.github.sabopura.violatv.appearance.Nocturne.on();
        int sheetColor = night ? (nocturne ? 0xFF0D0D12 : 0xFF1F1D26) : 0xFFFDFDFF;
        int textColor = night ? 0xFFEDECF1 : 0xFF16151C;
        int text2Color = night ? 0xFFB6B4BE : 0xFF504E58;
        int accentColor = nocturne ? (night ? 0xFFB3A3F7 : 0xFF6740C0) : (night ? 0xFFBF94FF : 0xFF9147FF);
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        sheet = new LinearLayout(context);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(px(8), px(10), px(8), px(16));
        GradientDrawable face = new GradientDrawable();
        face.setColor(sheetColor);
        float corner = px(24);
        face.setCornerRadii(new float[] {corner, corner, corner, corner, 0, 0, 0, 0});
        sheet.setBackground(face);
        sheet.setClickable(true);
        View grip = new View(context);
        GradientDrawable handle = new GradientDrawable();
        handle.setColor(text2Color & 0x00FFFFFF | 0x66000000);
        handle.setCornerRadius(px(2));
        grip.setBackground(handle);
        LinearLayout.LayoutParams gripPlace = new LinearLayout.LayoutParams(px(36), px(4));
        gripPlace.gravity = Gravity.CENTER_HORIZONTAL;
        gripPlace.bottomMargin = px(12);
        sheet.addView(grip, gripPlace);
        TextView head = text(context, title, 20, textColor, true);
        head.setPadding(px(16), 0, px(16), px(8));
        sheet.addView(head);
        // Keep the heading visible and the last option reachable even in landscape or with large type.
        ScrollView viewport = new ScrollView(context);
        LinearLayout choices = new LinearLayout(context);
        choices.setOrientation(LinearLayout.VERTICAL);
        viewport.addView(choices);
        sheet.addView(viewport);
        int tint = (accentColor & 0x00ffffff) | 0x24000000;
        for (int i = 0; i < labels.length; i++) {
            boolean on = i == checked;
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(px(ROW_DP));
            row.setPadding(px(16), 0, px(16), 0);
            row.addView(text(context, labels[i], 16, on ? accentColor : textColor, on), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            TextView tick = text(context, on ? "✓" : "", 18, accentColor, true);
            tick.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(tick);
            row.setSelected(on);
            GradientDrawable fill = new GradientDrawable();
            fill.setCornerRadius(px(16));
            fill.setColor(on ? tint : nocturne && night ? 0xFF16161C : Color.TRANSPARENT);
            if (nocturne) fill.setStroke(Math.max(1, px(.8f)), on ? accentColor : (textColor & 0x00FFFFFF) | 0x26_000000);
            GradientDrawable mask = new GradientDrawable();
            mask.setCornerRadius(px(16));
            mask.setColor(Color.WHITE);
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(tint), fill, mask));
            int which = i;
            row.setOnClickListener(tap -> tapped(which));
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (nocturne) place.bottomMargin = px(5);
            choices.addView(row, place);
        }
        FrameLayout frame = new FrameLayout(context);
        frame.addView(sheet, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        dialog.setContentView(frame);
        dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.setWindowAnimations(0);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.5f);
        }
    }

    /** Shows [feature]'s [labels] under [title], [checked] ticked (-1 for none); a pick runs [picked]. */
    static PickSheet show(Context context, int feature, String title, String[] labels, int checked, Picked picked) {
        PickSheet shown = new PickSheet(context, title, labels, checked, picked);
        shown.dialog.show();
        ScreenDialogs.keep(shown.dialog, feature);
        if (ValueAnimator.areAnimatorsEnabled()) {
            shown.sheet.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    view.removeOnLayoutChangeListener(this);
                    view.setTranslationY(view.getHeight());
                    view.animate().translationY(0).setDuration(280).setInterpolator(RISE).start();
                }
            });
        }
        return shown;
    }

    void tapped(int which) {
        sheet.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        dialog.dismiss();
        picked.picked(which);
    }

    private static TextView text(Context context, String value, float size, int color, boolean bold) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        text.setTextColor(color);
        text.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return text;
    }

    private int px(float dp) {
        return Math.round(dp * density);
    }
}
