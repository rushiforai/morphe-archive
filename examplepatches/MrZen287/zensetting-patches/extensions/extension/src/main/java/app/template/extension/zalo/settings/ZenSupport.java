package app.template.extension.zalo.settings;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

final class ZenSupport {
    private static final String ACCOUNT = "35333333333";

    private ZenSupport() {}

    static void addRow(android.widget.LinearLayout list, Context context, boolean darkMode) {
        Bitmap qr;
        try (java.io.InputStream source = context.getAssets().open("zen_support_qr.png")) {
            qr = BitmapFactory.decodeStream(source);
        } catch (java.io.IOException unavailable) {
            return;
        }
        if (qr == null) return;
        View row = app.template.extension.zalo.ui.ZaloUi.row(context, "☕ Mời Zen một ly cà phê",
            null, true, darkMode, null);
        android.widget.TextView label = app.template.extension.zalo.ui.ZaloUi.rowTitle(row);
        row.setBackgroundColor(app.template.extension.zalo.ui.ZaloUi.surface(context, darkMode));
        row.setForeground(new CoffeeSparkles(row, darkMode));
        label.setTypeface(null, android.graphics.Typeface.BOLD);
        row.setOnClickListener(view -> show(context, qr, darkMode));
        if (list.getParent() instanceof android.widget.ScrollView) {
            android.widget.ScrollView scroll = (android.widget.ScrollView) list.getParent();
            if (scroll.getParent() instanceof android.widget.LinearLayout) {
                android.widget.LinearLayout page = (android.widget.LinearLayout) scroll.getParent();
                page.addView(row, page.indexOfChild(scroll), new android.widget.LinearLayout.LayoutParams(-1, -2));
                return;
            }
        }
        list.addView(row, 0);
    }

    private static final class CoffeeSparkles extends android.graphics.drawable.Drawable {
        private final View row;
        private final android.graphics.Paint paint = new android.graphics.Paint(3);
        private final android.graphics.Path star = new android.graphics.Path();
        private final float density;

        CoffeeSparkles(View row, boolean dark) {
            this.row = row;
            density = row.getResources().getDisplayMetrics().density;
            paint.setColor(dark ? 0xFFFFDC88 : 0xFFAE7600);
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            boolean animate = android.animation.ValueAnimator.areAnimatorsEnabled();
            long time = android.os.SystemClock.uptimeMillis();
            for (int index = 0; index < 3; index++) {
                float x = bounds.right - (37 + index * 8) * density;
                float y = bounds.exactCenterY() + (index == 1 ? -7 : 4) * density;
                float pulse = animate ? (float) (0.55 + 0.45 * Math.sin(time / 280.0 + index * 1.7)) : 0.8f;
                float size = (index == 1 ? 5 : 3) * density * (0.55f + 0.45f * pulse);
                paint.setAlpha(Math.round(65 + pulse * 185));
                star.reset();
                star.moveTo(x, y - size);
                star.quadTo(x + size * .2f, y - size * .2f, x + size, y);
                star.quadTo(x + size * .2f, y + size * .2f, x, y + size);
                star.quadTo(x - size * .2f, y + size * .2f, x - size, y);
                star.quadTo(x - size * .2f, y - size * .2f, x, y - size);
                star.close();
                canvas.drawPath(star, paint);
            }
            if (animate && row.isShown()) row.postInvalidateDelayed(32);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static void show(Context context, Bitmap qr, boolean darkMode) {
        ImageView image = new ImageView(context);
        // Preserve the QR pixels and its white quiet zone from the supplied image.
        int left = qr.getWidth() * 82 / 388;
        int top = qr.getHeight() * 152 / 434;
        int width = qr.getWidth() * 214 / 388;
        int height = qr.getHeight() * 212 / 434;
        Bitmap qrOnly = Bitmap.createBitmap(qr, left, top, width, height);
        android.graphics.drawable.BitmapDrawable qrDrawable =
            new android.graphics.drawable.BitmapDrawable(context.getResources(), qrOnly);
        qrDrawable.setFilterBitmap(false);
        image.setImageDrawable(qrDrawable);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setMaxHeight((int) (context.getResources().getDisplayMetrics().heightPixels * 0.55f));
        image.setContentDescription("QR Techcombank. TRAN QUY TRONG. " + ACCOUNT);
        android.widget.LinearLayout content = new android.widget.LinearLayout(context);
        content.setOrientation(android.widget.LinearLayout.VERTICAL);
        content.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        int dp = Math.round(16 * context.getResources().getDisplayMetrics().density);
        content.setPadding(dp, dp / 2, dp, dp);
        int qrSize = Math.min(dp * 14, (int) (context.getResources().getDisplayMetrics().widthPixels * 0.60f));
        content.addView(image, new android.widget.LinearLayout.LayoutParams(qrSize, qrSize));
        addDetail(content, "TRAN QUY TRONG", 17, darkMode ? 0xFFF5F0E8 : 0xFF24211D, true, dp / 2);
        addDetail(content, "Techcombank", 14, darkMode ? 0xFFF0AA9D : 0xFFAE2929, false, dp / 4);
        addDetail(content, "3533 3333 333", 16, darkMode ? 0xFFF5F0E8 : 0xFF24211D, true, dp / 4);
        android.widget.ScrollView scroll = new android.widget.ScrollView(context);
        scroll.addView(content);
        AlertDialog dialog = new AlertDialog.Builder(context, darkMode
            ? android.R.style.Theme_Material_Dialog_Alert
            : android.R.style.Theme_Material_Light_Dialog_Alert)
            .setTitle("Mời Zen một ly cà phê")
            .setView(scroll)
            .setNeutralButton("Sao chép STK", null)
            .setNegativeButton("Đóng", null)
            .setPositiveButton("Lưu QR", null)
            .create();
        dialog.setOnShowListener(ignored -> {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(view -> copyAccount(context));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> saveQr(context, qrOnly));
        });
        dialog.show();
    }

    private static void addDetail(android.widget.LinearLayout content, String value, int size,
                                  int color, boolean bold, int gap) {
        android.widget.TextView text = new android.widget.TextView(content.getContext());
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setGravity(android.view.Gravity.CENTER);
        if (bold) text.setTypeface(null, android.graphics.Typeface.BOLD);
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(-1, -2);
        params.topMargin = gap;
        content.addView(text, params);
    }

    private static void saveQr(Context context, Bitmap qr) {
        android.content.ContentResolver resolver = context.getContentResolver();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "Zen-Techcombank-QR.png");
        values.put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png");
        values.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Zen");
        values.put(android.provider.MediaStore.Images.Media.IS_PENDING, 1);
        android.net.Uri saved = null;
        try {
            saved = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (saved == null) throw new java.io.IOException("No image destination");
            try (java.io.OutputStream output = resolver.openOutputStream(saved)) {
                if (output == null || !qr.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    throw new java.io.IOException("QR save failed");
                }
            }
            values.clear();
            values.put(android.provider.MediaStore.Images.Media.IS_PENDING, 0);
            if (resolver.update(saved, values, null, null) != 1) throw new java.io.IOException("QR publish failed");
            Toast.makeText(context, "Đã lưu QR vào Ảnh · Zen", Toast.LENGTH_SHORT).show();
        } catch (java.io.IOException | RuntimeException failure) {
            if (saved != null) {
                try { resolver.delete(saved, null, null); } catch (RuntimeException ignored) { }
            }
            Toast.makeText(context, "Không lưu được mã QR", Toast.LENGTH_SHORT).show();
        }
    }

    private static void copyAccount(Context context) {
        ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText("Techcombank", ACCOUNT));
        Toast.makeText(context, "Đã sao chép số tài khoản", Toast.LENGTH_SHORT).show();
    }
}
