package app.template.extension.zalo.settings;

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
    private static final String ZALO_URL = "https://zaloapp.com/qr/p/1pd66mb481umm";
    private static final String TELEGRAM_URL = "https://t.me/MrZen287";

    private ZenSupport() {}

    static View addRow(android.widget.LinearLayout list, Context context, boolean darkMode) {
        Bitmap qr = loadQr(context, "zen_support_qr.png");
        if (qr == null) return null;
        View row = app.template.extension.zalo.ui.ZaloUi.row(context, "Mời Zen một ly cà phê",
            new SteamingCoffee(darkMode), true, darkMode, null, 44);
        android.widget.TextView label = app.template.extension.zalo.ui.ZaloUi.rowTitle(row);
        row.setBackgroundColor(app.template.extension.zalo.ui.ZaloUi.surface(context, darkMode));
        label.setTypeface(null, android.graphics.Typeface.BOLD);
        if (label.getParent() instanceof android.widget.LinearLayout) {
            android.widget.LinearLayout line = (android.widget.LinearLayout) label.getParent();
            View icon = line.getChildAt(0);
            line.addOnLayoutChangeListener((view, l, t, r, b, ol, ot, or, ob) -> {
                float baseline = label.getTop() + label.getBaseline();
                float cupBottom = icon.getTop() + icon.getHeight() * (22.8f / 24f);
                if (label.getBaseline() >= 0) icon.setTranslationY(baseline - cupBottom);
            });
        }
        row.setOnClickListener(view -> show(context, qr, darkMode));
        if (list.getParent() instanceof android.widget.ScrollView) {
            android.widget.ScrollView scroll = (android.widget.ScrollView) list.getParent();
            if (scroll.getParent() instanceof android.widget.LinearLayout) {
                android.widget.LinearLayout page = (android.widget.LinearLayout) scroll.getParent();
                page.addView(row, page.indexOfChild(scroll), new android.widget.LinearLayout.LayoutParams(-1, -2));
                return row;
            }
        }
        list.addView(row, 0);
        return row;
    }

    private static Bitmap loadQr(Context context, String asset) {
        try (java.io.InputStream source = context.getAssets().open(asset)) {
            return BitmapFactory.decodeStream(source);
        } catch (java.io.IOException unavailable) {
            return null;
        }
    }

    private static final class SteamingCoffee extends android.graphics.drawable.Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private static final float[] STAR_X = {2.6f, 6.3f, 10f, 14.2f, 18.1f, 21.2f, 1.8f, 22.2f};
        private static final float[] STAR_Y = {6.8f, 2.8f, 1.6f, 3.4f, 2.2f, 6.5f, 14.2f, 10.4f};
        private final android.graphics.Path steam = new android.graphics.Path();
        private final android.graphics.Path star = new android.graphics.Path();
        private final boolean dark;
        private final Runnable redraw = this::invalidateSelf;

        SteamingCoffee(boolean dark) {
            this.dark = dark;
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            long now = android.os.SystemClock.uptimeMillis();
            boolean animate = android.animation.ValueAnimator.areAnimatorsEnabled();
            canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.scale(bounds.width() / 24f, bounds.height() / 24f);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            paint.setStrokeWidth(1.3f);
            for (int index = 0; index < 3; index++) {
                float phase = animate ? ((now + index * 380L) % 1500L) / 1500f : .42f;
                float x = 7.8f + index * 3.7f;
                float y = 10f - 5f * phase;
                paint.setColor(dark ? 0xFFE6DCCE : 0xFF795942);
                paint.setAlpha(Math.round(215f * (float) Math.sin(Math.PI * phase)));
                steam.reset();
                steam.moveTo(x, y + 2f);
                steam.cubicTo(x - 2f, y, x + 2f, y - 1.5f, x, y - 3.5f);
                canvas.drawPath(steam, paint);
            }
            paint.setColor(dark ? 0xFFF5C491 : 0xFFA36640);
            paint.setStrokeWidth(1.7f);
            canvas.drawOval(15.5f, 12f, 22f, 18f, paint);
            paint.setStyle(android.graphics.Paint.Style.FILL);
            canvas.drawRoundRect(4f, 11.5f, 18f, 21f, 3f, 3f, paint);
            paint.setColor(dark ? 0xFF754629 : 0xFF623C25);
            canvas.drawOval(5.2f, 11.3f, 16.8f, 14.5f, paint);
            paint.setColor(dark ? 0xFFF5C491 : 0xFFA36640);
            canvas.drawRoundRect(2.8f, 21.5f, 20f, 22.8f, .65f, .65f, paint);
            for (int index = 0; index < STAR_X.length; index++) {
                float phase = animate ? ((now + index * 397L) % 2100L) / 2100f : .45f;
                float shine = (float) Math.sin(Math.PI * phase);
                float x = STAR_X[index], y = STAR_Y[index], r = .52f + shine * .79f;
                paint.setColor(dark ? 0xFFFFDF88 : 0xFFB97814);
                paint.setAlpha(40 + Math.round(210 * shine));
                star.reset();
                star.moveTo(x, y-r);
                star.quadTo(x+r*.16f,y-r*.16f,x+r,y);
                star.quadTo(x+r*.16f,y+r*.16f,x,y+r);
                star.quadTo(x-r*.16f,y+r*.16f,x-r,y);
                star.quadTo(x-r*.16f,y-r*.16f,x,y-r);
                star.close();
                canvas.drawPath(star, paint);
            }
            canvas.restore();
            if (animate && isVisible()) scheduleSelf(redraw, now + 42L);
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
        int qrSize = Math.min(dp * 16, (int) (context.getResources().getDisplayMetrics().widthPixels * 0.68f));
        content.addView(image, new android.widget.LinearLayout.LayoutParams(qrSize, qrSize));
        addDetail(content, "TRAN QUY TRONG", 17, darkMode ? 0xFFF5F0E8 : 0xFF24211D, true, dp / 2);
        addDetail(content, "Techcombank", 14, darkMode ? 0xFFF0AA9D : 0xFFAE2929, false, dp / 4);
        addDetail(content, "3533 3333 333", 16, darkMode ? 0xFFF5F0E8 : 0xFF24211D, true, dp / 4);
        int linkText = darkMode ? 0xFFE6F3FF : 0xFF084F94;
        int linkFill = darkMode ? 0xFF344B63 : 0xFFEAF4FF;
        android.widget.LinearLayout bankActions = new android.widget.LinearLayout(context);
        bankActions.setPadding(0, dp, 0, 0);
        addQrAction(bankActions, "Sao chép STK", linkFill, linkText, () -> copyAccount(context));
        addQrAction(bankActions, "Lưu mã QR", 0xFF0877CF, 0xFFFFFFFF, () -> saveQr(context, qrOnly));
        content.addView(bankActions, new android.widget.LinearLayout.LayoutParams(-1, -2));
        addDetail(content, "Kết nối với Zen", 16, darkMode ? 0xFFF5F0E8 : 0xFF24211D, true, dp);
        android.widget.LinearLayout contacts = new android.widget.LinearLayout(context);
        contacts.setPadding(0, dp / 2, 0, 0);
        addContact(contacts, "Mở Zalo", "zen_contact_zalo.png", ZALO_URL, ZALO_URL, context.getPackageName(),
            linkFill, linkText);
        addContact(contacts, "Mở Telegram", "zen_contact_telegram.png", TELEGRAM_URL,
            "tg://resolve?domain=MrZen287", null, linkFill, linkText);
        content.addView(contacts, new android.widget.LinearLayout.LayoutParams(-1, -2));
        android.widget.ScrollView scroll = new android.widget.ScrollView(context);
        scroll.addView(content);
        float density = context.getResources().getDisplayMetrics().density;
        android.widget.LinearLayout panel = new android.widget.LinearLayout(context);
        panel.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable surface = new android.graphics.drawable.GradientDrawable();
        surface.setColor(darkMode ? 0xFF242F3D : 0xFFFFFFFF);
        surface.setCornerRadius(24 * density);
        panel.setBackground(surface);
        panel.setClipToOutline(true);

        android.widget.TextView title = new android.widget.TextView(context);
        title.setText("Mời Zen một ly cà phê");
        title.setTextSize(19);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(android.view.Gravity.CENTER);
        title.setTextColor(0xFFFFFFFF);
        title.setBackgroundColor(0xFF087CDA);
        title.setPadding(dp, dp, dp, dp);
        panel.addView(title, new android.widget.LinearLayout.LayoutParams(-1, -2));
        scroll.setFillViewport(false);
        panel.addView(scroll, new android.widget.LinearLayout.LayoutParams(-1, -2, 1f));

        android.app.Dialog dialog = new android.app.Dialog(context);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setContentView(panel);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
        android.view.Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            int widthPx = Math.min(Math.round(390 * density),
                context.getResources().getDisplayMetrics().widthPixels - dp * 2);
            int heightPx = Math.round(context.getResources().getDisplayMetrics().heightPixels * .88f);
            window.setLayout(widthPx, Math.min(heightPx, Math.round(620 * density)));
        }
    }

    private static void addQrAction(android.widget.LinearLayout row, String label, int fill, int text, Runnable click) {
        Context context = row.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        android.widget.Button button = new android.widget.Button(context);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(text);
        android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(12 * density);
        button.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x22000000), shape, null));
        boolean horizontal = row.getOrientation() == android.widget.LinearLayout.HORIZONTAL;
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
            horizontal ? 0 : -1, -2, horizontal ? 1f : 0f);
        if (horizontal && row.getChildCount() > 0) params.setMarginStart(Math.round(8 * density));
        row.addView(button, params);
        button.setOnClickListener(view -> click.run());
    }

    private static void addContact(android.widget.LinearLayout row, String label, String asset,
            String fallback, String primary, String packageName, int fill, int text) {
        Context context = row.getContext();
        android.widget.LinearLayout card = new android.widget.LinearLayout(context);
        card.setOrientation(android.widget.LinearLayout.VERTICAL);
        card.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(0, -2, 1f);
        if (row.getChildCount() > 0) params.setMarginStart(Math.round(8 * row.getResources().getDisplayMetrics().density));
        row.addView(card, params);
        Runnable open = () -> {
            if (!openLink(context, primary, packageName) && !openLink(context, fallback, null))
                Toast.makeText(context, "Không mở được liên kết", Toast.LENGTH_SHORT).show();
        };
        Bitmap qr = loadQr(context, asset);
        if (qr != null) {
            ImageView image = new ImageView(context);
            image.setImageBitmap(qr);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setContentDescription("Quét mã hoặc bấm để " + label.toLowerCase(java.util.Locale.ROOT));
            image.setOnClickListener(view -> open.run());
            int size = Math.round(96 * row.getResources().getDisplayMetrics().density);
            card.addView(image, new android.widget.LinearLayout.LayoutParams(-1, size));
        }
        addQrAction(card, label, fill, text, open);
    }

    private static boolean openLink(Context context, String link, String packageName) {
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse(link));
        if (packageName != null) intent.setPackage(packageName);
        if (!(context instanceof android.app.Activity)) intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
            return true;
        } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
            return false;
        }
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
