package dev.syrup.tekelsilen.extension;

import android.content.Context;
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

/** Adds a card that opens the gift wheel ("Hediye Çarkı") to the right of the bill on the home screen. */
@SuppressWarnings("unused")
public final class WheelCard {
    private static final String TAG = "TekelSilen";
    private static final String WHEEL_LINK = "vfss://app/MARKETPLACE/WHEEL";
    private static final int RED = 0xFFE60000;

    /** Called when the bill component has been created. It holds a row with the bill and two small cards. */
    @Export
    public static void add(ViewGroup bill) {
        if (!Settings.isOn("wheel_on_home")) return;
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

        ImageView wheel = new ImageView(context);
        wheel.setImageDrawable(new Wheel());
        card.addView(wheel, new LinearLayout.LayoutParams(dp(context, 96), dp(context, 104)));

        String label = context.getString(id(context, "gift_wheel", "string"));
        TextView title = new TextView(context);
        title.setText(label);
        title.setTextSize(16);
        title.setTextColor(0xFF333333);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(context.getResources().getFont(id(context, "vodafone_rg_bd", "font")));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(context, 10);
        card.addView(title, titleParams);

        card.setContentDescription(label);
        card.setOnClickListener(view -> {
            try {
                gn.b.c(WHEEL_LINK, view.getContext(), null);
            } catch (Throwable e) {
                Log.e(TAG, "Could not open the gift wheel", e);
            }
        });
        return card;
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
            paint.setColor(0xFF8F0000);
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
}
