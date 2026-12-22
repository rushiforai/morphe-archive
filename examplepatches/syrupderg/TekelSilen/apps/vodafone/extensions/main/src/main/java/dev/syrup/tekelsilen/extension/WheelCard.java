package dev.syrup.tekelsilen.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.reseam.runtime.Export;

import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings;

/**
 * Adds a card that opens the gift wheel ("Hediye Çarkı") to the right of the bill on the home screen.
 * It shows whether this week's gift has been claimed, as far as {@link WheelStatus} knows.
 */
@SuppressWarnings("unused")
public final class WheelCard {
    private static final String TAG = "TekelSilen";
    private static final String WHEEL_LINK = "vfss://app/MARKETPLACE/WHEEL";
    private static final int RED = 0xFFE60000;
    private static final int GREEN = 0xFF008A00;
    private static final int LIGHT_GREEN = 0xFF5BC85B;
    private static final int SECONDARY = 0xFF7E7E7E;
    private static final int DARK_SECONDARY = 0xFFB0B0B0;

    /** Called when the bill component has been created. It holds a row with the bill and two small cards. */
    @Export
    public static void add(ViewGroup bill) {
        try {
            Context context = bill.getContext();
            View smallCard = bill.findViewById(id(context, "offerCard", "id"));
            View smallCards = (View) smallCard.getParent();
            LinearLayout row = (LinearLayout) smallCards.getParent();
            smallCards.setVisibility(View.GONE);
            row.setWeightSum(0);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(context, 174), 0.93f);
            params.setMargins(dp(context, 6), dp(context, 16), dp(context, 16), dp(context, 8));
            row.addView(card(context), params);
        } catch (Throwable e) {
            Log.e(TAG, "Could not add the gift wheel", e);
        }
    }

    private static View card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(context, 8));
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1F000000), background, null));
        card.setElevation(dp(context, 4));

        boolean dark = DarkMode.isDark(context);
        ImageView wheel = new ImageView(context);
        wheel.setImageDrawable(new Wheel(dark));
        // Android's automatic darkening would make the white slices black and the red ones orange.
        wheel.setForceDarkAllowed(false);
        card.addView(wheel, new LinearLayout.LayoutParams(dp(context, 88), dp(context, 96)));

        String label = context.getString(id(context, "gift_wheel", "string"));
        TextView title = new TextView(context);
        title.setText(label);
        title.setTextSize(16);
        title.setTextColor(0xFF333333);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(context.getResources().getFont(id(context, "vodafone_rg_bd", "font")));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(context, 8);
        card.addView(title, titleParams);

        TextView status = new TextView(context);
        status.setTextSize(12);
        status.setGravity(Gravity.CENTER);
        status.setCompoundDrawablePadding(dp(context, 4));
        status.setForceDarkAllowed(false);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(context, 2);
        card.addView(status, statusParams);

        Runnable update = () -> show(card, status, label, dark);
        update.run();
        // The state changes while the wheel's page is open on top of the home screen.
        SharedPreferences.OnSharedPreferenceChangeListener listener = (preferences, key) -> card.post(update);
        // Preferences keep their listeners weakly, so the card holds on to it.
        card.setTag(listener);
        WheelStatus.preferences(context).registerOnSharedPreferenceChangeListener(listener);

        card.setOnClickListener(view -> {
            try {
                Links.open(WHEEL_LINK, view.getContext());
            } catch (Throwable e) {
                Log.e(TAG, "Could not open the gift wheel", e);
            }
        });
        return card;
    }

    private static void show(View card, TextView status, String label, boolean dark) {
        WheelStatus.State state = WheelStatus.get(card.getContext());
        if (state == null) {
            status.setVisibility(View.GONE);
            card.setContentDescription(label);
            return;
        }
        boolean claimed = state == WheelStatus.State.CLAIMED;
        String text = claimed ? VodafoneStrings.INSTANCE.getWheelClaimed() : VodafoneStrings.INSTANCE.getWheelReady();
        int color = claimed ? (dark ? LIGHT_GREEN : GREEN) : RED;
        status.setText(text);
        status.setTextColor(claimed ? (dark ? DARK_SECONDARY : SECONDARY) : color);
        status.setCompoundDrawablesRelative(new Mark(card.getContext(), claimed, color), null, null, null);
        status.setVisibility(View.VISIBLE);
        card.setContentDescription(label + ", " + text);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static int id(Context context, String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    /** A small version of the wheel on the page. The app itself has no picture of it. */
    private static final class Wheel extends Drawable {
        private static final int SLICES = 8;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int pointerColor;

        /** The wheel keeps its colors in the dark. Only the pointer is lighter, so it stands out from the card. */
        Wheel(boolean dark) {
            pointerColor = dark ? 0xFFFF3B30 : 0xFF8F0000;
        }

        @Override
        public void draw(Canvas canvas) {
            float width = getBounds().width();
            float radius = width / 2;
            float x = getBounds().exactCenterX();
            float y = getBounds().bottom - radius;

            paint.setColor(0xFFBD0000);
            canvas.drawCircle(x, y, radius, paint);
            float inner = radius * 0.86f;
            for (int i = 0; i < SLICES; i++) {
                paint.setColor(i % 2 == 0 ? RED : Color.WHITE);
                float start = -90 - 180f / SLICES + i * 360f / SLICES;
                canvas.drawArc(x - inner, y - inner, x + inner, y + inner, start, 360f / SLICES, true, paint);
            }
            paint.setColor(Color.WHITE);
            for (int i = 0; i < SLICES * 2; i++) {
                double angle = Math.PI * (i + 0.5) / SLICES;
                canvas.drawCircle(x + (float) Math.cos(angle) * radius * 0.93f,
                        y + (float) Math.sin(angle) * radius * 0.93f, radius * 0.035f, paint);
            }
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x, y, radius * 0.2f, paint);
            paint.setColor(RED);
            canvas.drawCircle(x, y, radius * 0.12f, paint);

            // The pointer at the top.
            float top = getBounds().top;
            float size = radius * 0.2f;
            Path pointer = new Path();
            pointer.addCircle(x, top + size, size, Path.Direction.CW);
            pointer.moveTo(x - size * 0.9f, top + size * 1.4f);
            pointer.lineTo(x, top + size * 3.2f);
            pointer.lineTo(x + size * 0.9f, top + size * 1.4f);
            pointer.close();
            paint.setColor(pointerColor);
            canvas.drawPath(pointer, paint);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x, top + size, size * 0.45f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** A dot for a gift that is waiting, a check mark for a claimed one. */
    private static final class Mark extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean check;
        private final int size;

        Mark(Context context, boolean check, int color) {
            this.check = check;
            size = dp(context, check ? 12 : 8);
            paint.setColor(color);
            setBounds(0, 0, size, size);
        }

        @Override
        public void draw(Canvas canvas) {
            float s = size;
            if (!check) {
                canvas.drawCircle(s / 2, s / 2, s / 2, paint);
                return;
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(s * 0.18f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            Path path = new Path();
            path.moveTo(s * 0.12f, s * 0.55f);
            path.lineTo(s * 0.4f, s * 0.8f);
            path.lineTo(s * 0.88f, s * 0.22f);
            canvas.drawPath(path, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
