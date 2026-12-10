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
    private static final String TELEGRAM_URL = "https://t.me/ZALOMOD";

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

    private static Bitmap transparentQr(Bitmap source) {
        int width = source.getWidth(), height = source.getHeight();
        int[] pixels = new int[width * height];
        source.getPixels(pixels, 0, width, 0, 0, width, height);
        for (int i = 0; i < pixels.length; i++) {
            int pixel = pixels[i];
            int light = (android.graphics.Color.red(pixel) + android.graphics.Color.green(pixel)
                + android.graphics.Color.blue(pixel)) / 3;
            pixels[i] = (255 - light) << 24;
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
    }
    /** Organic lub-dub heartbeat curve in [0..1] for cycle progress t in [0..1). */
    static float heartbeatPulse(float t) {
        if (t < 0.11f) {
            return (float) Math.sin((t / 0.11f) * (Math.PI * 0.5)) * 0.78f;
        }
        if (t < 0.22f) {
            float p = (t - 0.11f) / 0.11f;
            return 0.78f * (1f - p) + 0.08f * p;
        }
        if (t < 0.34f) {
            float p = (t - 0.22f) / 0.12f;
            return 0.08f + 0.92f * (float) Math.sin(p * (Math.PI * 0.5));
        }
        if (t < 0.56f) {
            float p = (t - 0.34f) / 0.22f;
            float inv = 1f - p;
            return inv * inv;
        }
        return 0f;
    }

    private static android.widget.LinearLayout content(Context context, Bitmap qr, boolean darkMode, Runnable beforeSearch) {
        ImageView image = new ImageView(context);
        Bitmap qrOnly = qr;
        android.graphics.drawable.BitmapDrawable qrDrawable =
            new android.graphics.drawable.BitmapDrawable(context.getResources(), transparentQr(qrOnly));
        qrDrawable.setFilterBitmap(false);
        image.setImageDrawable(qrDrawable);
        if (darkMode) image.setBackgroundColor(0xFFF4F1EA);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setMaxHeight((int) (context.getResources().getDisplayMetrics().heightPixels * 0.55f));
        image.setContentDescription("QR Techcombank. TRAN QUY TRONG. " + ACCOUNT);
        android.widget.LinearLayout content = new android.widget.LinearLayout(context);
        content.setOrientation(android.widget.LinearLayout.VERTICAL);
        content.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        content.setClipChildren(false);
        content.setClipToPadding(false);
        int dp = Math.round(16 * context.getResources().getDisplayMetrics().density);
        content.setPadding(dp, dp / 2, dp, dp);
        android.widget.LinearLayout bank = new android.widget.LinearLayout(context);
        bank.setGravity(android.view.Gravity.CENTER_VERTICAL);
        bank.setClipChildren(false);
        bank.setClipToPadding(false);
        int qrSize = Math.min(dp * 8, context.getResources().getDisplayMetrics().widthPixels / 3);
        int padQr = Math.max(2, dp / 4);
        android.graphics.drawable.GradientDrawable qrBorder = new android.graphics.drawable.GradientDrawable();
        qrBorder.setColor(darkMode ? 0xFFF4F1EA : 0xFFFFFFFF);
        qrBorder.setCornerRadius(dp * 0.55f);
        qrBorder.setStroke(Math.max(2, dp / 8), 0x33FF4D6D);
        image.setBackground(null);
        android.widget.FrameLayout qrPulse = new android.widget.FrameLayout(context) {
            private android.animation.ValueAnimator beat;

            @Override protected void onAttachedToWindow() {
                super.onAttachedToWindow();
                if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
                if (beat != null) beat.cancel();
                beat = android.animation.ValueAnimator.ofFloat(0f, 1f);
                beat.setDuration(1250L);
                beat.setRepeatCount(android.animation.ValueAnimator.INFINITE);
                beat.setInterpolator(new android.view.animation.LinearInterpolator());
                beat.addUpdateListener(anim -> {
                    float t = (float) anim.getAnimatedValue();
                    float pulse = heartbeatPulse(t);
                    float scale = 1f + 0.095f * pulse;
                    setScaleX(scale);
                    setScaleY(scale);
                    int alpha = Math.round((0.18f + 0.62f * pulse) * 255f);
                    qrBorder.setStroke(Math.max(2, dp / 8), (alpha << 24) | 0xFF4D6D);
                });
                beat.start();
            }

            @Override protected void onDetachedFromWindow() {
                if (beat != null) {
                    beat.cancel();
                    beat = null;
                }
                super.onDetachedFromWindow();
            }
        };
        qrPulse.setBackground(qrBorder);
        qrPulse.setPadding(padQr, padQr, padQr, padQr);
        qrPulse.addView(image, new android.widget.FrameLayout.LayoutParams(-1, -1));
        bank.addView(qrPulse, new android.widget.LinearLayout.LayoutParams(qrSize, qrSize));
        android.widget.LinearLayout fields = new android.widget.LinearLayout(context);
        fields.setOrientation(android.widget.LinearLayout.VERTICAL);
        fields.setPaddingRelative(dp, 0, 0, 0);
        int textColor = darkMode ? 0xFFF5F0E8 : 0xFF24211D;
        android.widget.TableLayout details = new android.widget.TableLayout(context);
        details.setShrinkAllColumns(true);
        String[] labels = {"Chủ tài khoản:", "Số tài khoản:", "Tại Ngân hàng:"};
        String[] values = {"TRAN QUY TRONG", ACCOUNT, "Techcombank"};
        for (int i = 0; i < labels.length; i++) {
            android.widget.TableRow line = new android.widget.TableRow(context);
            for (String value : new String[]{labels[i], values[i]}) {
                android.widget.TextView cell = new android.widget.TextView(context);
                cell.setText(value);
                cell.setTextSize(13);
                cell.setTextColor(textColor);
                cell.setPaddingRelative(0, dp / 4, dp / 2, dp / 4);
                line.addView(cell);
            }
            details.addView(line);
        }
        fields.addView(details);
        bank.addView(fields, new android.widget.LinearLayout.LayoutParams(0, -2, 1f));
        var bankFrame = new android.widget.FrameLayout(context);
        bankFrame.setClipChildren(false);
        bankFrame.setClipToPadding(false);
        bankFrame.addView(bank, new android.widget.FrameLayout.LayoutParams(-1, -2));
        var confirmation = app.template.extension.zalo.ui.ZaloUi.text(context, "", darkMode);
        confirmation.setTextSize(22);
        confirmation.setTypeface(null, android.graphics.Typeface.BOLD);
        confirmation.setTextColor(0xFF0068FF);
        confirmation.setGravity(android.view.Gravity.CENTER);
        confirmation.setVisibility(View.INVISIBLE);
        bankFrame.addView(confirmation, new android.widget.FrameLayout.LayoutParams(-1, -1));
        content.addView(bankFrame, new android.widget.LinearLayout.LayoutParams(-1, -2));
        java.util.function.Consumer<String> confirm = message -> {
            if (bank.getAlpha() > 0f) {
                app.template.extension.zalo.messages.ThanosEffect.animateSurface(bank, () -> {});
                bank.setAlpha(0f);
            }
            confirmation.animate().withEndAction(null).cancel();
            confirmation.animate().setStartDelay(0);
            confirmation.setText(message);
            confirmation.setVisibility(View.VISIBLE);
            confirmation.setAlpha(0f);
            confirmation.setScaleX(.84f);
            confirmation.setScaleY(.84f);
            confirmation.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(480)
                .setInterpolator(app.template.extension.zalo.ui.ZenMotion.bounce())
                .withEndAction(() -> confirmation.animate().alpha(0f).setStartDelay(1300)
                    .setDuration(app.template.extension.zalo.ui.ZenMotion.EXPAND_MS).withEndAction(() -> {
                        confirmation.setVisibility(View.INVISIBLE);
                        confirmation.animate().setStartDelay(0);
                        bank.animate().alpha(1f).setDuration(app.template.extension.zalo.ui.ZenMotion.EXPAND_MS).start();
                    }).start()).start();
        };
        int linkText = darkMode ? 0xFFE6F3FF : 0xFF084F94;
        int linkFill = darkMode ? 0xFF344B63 : 0xFFEAF4FF;
        android.widget.LinearLayout bankActions = new android.widget.LinearLayout(context);
        bankActions.setPadding(0, dp, 0, 0);
        addQrAction(bankActions, "Chép STK", 0xFF0877CF, 0xFFFFFFFF, () -> { if (copyAccount(context)) confirm.accept("Đã chép xong! Oh yeah..."); });
        addQrAction(bankActions, "Lưu QR", 0xFF0877CF, 0xFFFFFFFF, () -> { if (saveQr(context, qrOnly)) confirm.accept("Đã lưu xong! Oh yeah..."); });
        addQrAction(bankActions, "Chuyển ngay", 0xFF0877CF, 0xFFFFFFFF, () -> openBankChooser(context));
        content.addView(bankActions, new android.widget.LinearLayout.LayoutParams(-1, -2));
        var section = app.template.extension.zalo.ui.ZaloUi.text(context, "Kết nối với Zen", darkMode);
        section.setTextSize(16);
        section.setGravity(android.view.Gravity.START);
        section.setPadding(0, dp, 0, 0);
        content.addView(section);
        android.widget.LinearLayout contacts = new android.widget.LinearLayout(context);
        contacts.setOrientation(android.widget.LinearLayout.VERTICAL);
        contacts.setPadding(0, dp / 2, 0, 0);
        addContact(contacts, "Zalo\n0981.347.318", "zen_contact_zalo.png", ZALO_URL, ZALO_URL, context.getPackageName(),
            linkFill, linkText, beforeSearch);
        addContact(contacts, "Group Telegram", "zen_contact_telegram.png", TELEGRAM_URL,
            "tg://resolve?domain=ZALOMOD", null, linkFill, linkText);
        addContact(contacts, "Kết bạn với Zen", "zen_contact_telegram.png", "https://t.me/MrZen287", "tg://resolve?domain=MrZen287", null, linkFill, linkText);
        String whatsapp = "https://wa.me/qr/EG26VQXQKF76M1?s=v";
        addContact(contacts, "WhatsApp", "zen_contact_whatsapp.webp", whatsapp, whatsapp, "com.whatsapp",
            linkFill, linkText);
        content.addView(contacts, new android.widget.LinearLayout.LayoutParams(-1, -2));
        addThankYou(content, darkMode, dp);
        return content;
    }

    private static Bitmap withSoftShadow(Bitmap artwork) {
        int pad = Math.max(8, artwork.getWidth() / 30);
        Bitmap image = Bitmap.createBitmap(artwork.getWidth() + 2 * pad,
            artwork.getHeight() + 2 * pad, Bitmap.Config.ARGB_8888);
        var canvas = new android.graphics.Canvas(image);
        var paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        var blur = new android.graphics.Paint();
        blur.setMaskFilter(new android.graphics.BlurMaskFilter(pad / 2f, android.graphics.BlurMaskFilter.Blur.NORMAL));
        int[] offset = new int[2];
        Bitmap shadow = artwork.extractAlpha(blur, offset);
        paint.setColor(0x34000000);
        canvas.drawBitmap(shadow, pad + offset[0], pad + offset[1] + pad / 4f, paint);
        paint.setAlpha(255);
        canvas.drawBitmap(artwork, pad, pad, paint);
        shadow.recycle();
        return image;
    }
    private static void addThankYou(android.widget.LinearLayout content, boolean dark, int dp) {
        Context context = content.getContext();
        var cycle = new android.widget.FrameLayout(context);
        var cat = new ImageView(context);
        Bitmap artwork = loadQr(context, "zen_thank_you_cat.png");
        if (artwork != null) cat.setImageBitmap(withSoftShadow(artwork));
        cat.setContentDescription("Mèo cảm ơn");
        cat.setScaleType(ImageView.ScaleType.FIT_CENTER);
        cat.setAlpha(0f);
        cycle.addView(cat, new android.widget.FrameLayout.LayoutParams(-1, -1));
        android.widget.TextView note = new android.widget.TextView(context) {
            private final Runnable hideCat = () -> {
                if (!isAttachedToWindow()) return;
                Runnable next = () -> { if (isAttachedToWindow()) post(this::revealNote); };
                if (app.template.extension.zalo.messages.ThanosEffect.animateSurface(cat, .5f, next)) {
                    cat.setAlpha(0f);
                } else {
                    cat.animate().alpha(0f).setDuration(150).withEndAction(next).start();
                }
            };

            private void showCat() {
                if (!isAttachedToWindow()) return;
                cat.setScaleX(.88f);
                cat.setScaleY(.88f);
                cat.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(325)
                    .setInterpolator(app.template.extension.zalo.ui.ZenMotion.bounce())
                    .withEndAction(() -> postDelayed(hideCat, 10_000)).start();
            }
            private void revealNote() { reveal.run(); }
            private android.animation.ValueAnimator wave;
            private final Runnable reveal = () -> {
                if (!isShown()) {
                    setAlpha(.60f);
                    schedule();
                    return;
                }
                setScaleX(.86f);
                setScaleY(.86f);
                setTextColor(0xFF0068FF);
                wave = android.animation.ValueAnimator.ofFloat(.86f, 1.07f, .98f, 1.04f, .99f, 1f);
                wave.setDuration(1450);
                wave.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
                wave.addUpdateListener(frame -> {
                    float scale = (float) frame.getAnimatedValue();
                    setScaleX(scale);
                    setScaleY(scale);
                });
                wave.addListener(new android.animation.AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(android.animation.Animator ended) {
                        setTextColor(app.template.extension.zalo.ui.ZaloUi.primaryText(getContext(), dark));
                        schedule();
                    }
                });
                wave.start();
                animate().alpha(.60f).setDuration(420)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
            };

            private final Runnable dissolve = () -> {
                if (!isShown() || !getLocalVisibleRect(new android.graphics.Rect())) {
                    schedule();
                    return;
                }
                Runnable replay = () -> {
                    if (isAttachedToWindow()) showCat();
                };
                if (app.template.extension.zalo.messages.ThanosEffect.animateSurface(this, replay)) {
                    setAlpha(0f);
                } else {
                    animate().alpha(0f).setDuration(300).withEndAction(replay).start();
                }
            };

            private final Runnable waitForVisibility = this::schedule;
            private android.animation.ValueAnimator karaoke;

            private void schedule() {
                if (!isAttachedToWindow()) return;
                if (!isShown() || !getLocalVisibleRect(new android.graphics.Rect())) {
                    postDelayed(waitForVisibility, 350);
                    return;
                }
                String text = getText().toString();
                var words = new java.util.ArrayList<Integer>();
                var matcher = java.util.regex.Pattern.compile("\\S+").matcher(text);
                while (matcher.find()) words.add(matcher.end());
                if (words.isEmpty() || !android.animation.ValueAnimator.areAnimatorsEnabled()) return;
                karaoke = android.animation.ValueAnimator.ofInt(0, words.size());
                karaoke.setDuration(words.size() * 220L);
                karaoke.setInterpolator(new android.view.animation.LinearInterpolator());
                var highlighted = new android.text.SpannableString(text);
                var ink = new android.text.style.CharacterStyle() {
                    @Override public void updateDrawState(android.text.TextPaint paint) {
                        paint.setColor(0xFF0068FF);
                        paint.setFakeBoldText(true);
                    }
                };
                setText(highlighted, android.widget.TextView.BufferType.SPANNABLE);
                var displayed = (android.text.Spannable) getText();
                int[] painted = {0};
                karaoke.addUpdateListener(frame -> {
                    int count = (int) frame.getAnimatedValue();
                    if (count == painted[0]) return;
                    painted[0] = count;
                    if (count > 0) displayed.setSpan(ink, 0, words.get(count - 1),
                        android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                });
                karaoke.addListener(new android.animation.AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(android.animation.Animator ended) {
                        post(dissolve);
                    }
                });
                karaoke.start();
            }
            @Override protected void onAttachedToWindow() {
                super.onAttachedToWindow();
                setAlpha(.60f);
                schedule();
            }

            @Override protected void onDetachedFromWindow() {
                if (wave != null) {
                    wave.removeAllListeners();
                    wave.cancel();
                    wave = null;
                }
                removeCallbacks(reveal);
                removeCallbacks(hideCat);
                cat.animate().withEndAction(null).cancel();
                cat.setAlpha(0f);
                removeCallbacks(waitForVisibility);
                removeCallbacks(dissolve);
                if (karaoke != null) {
                    karaoke.removeAllListeners();
                    karaoke.cancel();
                    karaoke = null;
                }
                animate().withEndAction(null).cancel();
                super.onDetachedFromWindow();
            }
        };
        note.setText("Chào bạn, cảm ơn bạn đã mời Zen một ly cà phê. Mỗi ly cà phê tiếp thêm động lực để Zen chăm chút ứng dụng này mỗi ngày. Cảm ơn bạn đã đồng hành cùng dự án. Chúc bạn và gia đình một ngày bình an, nhiều niềm vui.");
        note.setTextColor(app.template.extension.zalo.ui.ZaloUi.primaryText(content.getContext(), dark));
        note.setTextSize(14);
        note.setGravity(android.view.Gravity.START);
        note.setPaddingRelative(0, dp, 0, dp);
        cycle.addView(note, new android.widget.FrameLayout.LayoutParams(-1, -2));
        cycle.setMinimumHeight(dp * 12);
        content.addView(cycle, new android.widget.LinearLayout.LayoutParams(-1, -2));
    }

    static void open(Context context, boolean dark) {
        Bitmap qr = loadQr(context, "zen_support_qr.png");
        if (qr != null) show(context, qr, dark);
    }

    static View buildContent(Context context, boolean darkMode, Runnable beforeSearch) {
        Bitmap qr = loadQr(context, "zen_support_qr.png");
        return qr == null ? null : content(context, qr, darkMode, beforeSearch);
    }

    private static void show(Context context, Bitmap qr, boolean darkMode) {
        int dp = Math.round(16 * context.getResources().getDisplayMetrics().density);
        android.widget.LinearLayout content = content(context, qr, darkMode, () -> {});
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

    private static void openBankChooser(Context context) {
        var dialog = new android.app.Dialog(context);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(context);
        int inset = Math.round(16 * context.getResources().getDisplayMetrics().density);
        var panel = new android.widget.LinearLayout(context);
        panel.setOrientation(android.widget.LinearLayout.VERTICAL);
        var shape = new android.graphics.drawable.GradientDrawable();
        shape.setCornerRadius(inset);
        shape.setColor(app.template.extension.zalo.ui.ZaloUi.surface(context, dark));
        panel.setBackground(shape);
        panel.setClipToOutline(true);
        var heading = app.template.extension.zalo.ui.ZaloUi.text(context, "Bạn muốn chuyển từ ngân hàng nào?", dark);
        heading.setTextSize(18);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        heading.setPadding(inset, inset, inset, inset);
        panel.addView(heading);
        var scroll = new android.widget.ScrollView(context);
        var list = new android.widget.LinearLayout(context);
        list.setOrientation(android.widget.LinearLayout.VERTICAL);
        scroll.addView(list);
        panel.addView(scroll, new android.widget.LinearLayout.LayoutParams(-1, 0, 1f));
        try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(
                context.getAssets().open("zen_banks.tsv"), java.nio.charset.StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null;) {
                String[] parts = line.split("\t", 2);
                if (parts.length != 2) continue;
                String id = parts[0];
                Bitmap logo = loadQr(context, "bank-" + id + ".webp");
                var icon = logo == null ? null : new android.graphics.drawable.BitmapDrawable(context.getResources(), logo);
                View row = app.template.extension.zalo.ui.ZaloUi.row(context, parts[1], icon, true, dark, null, 32);
                list.addView(row);
                row.setOnClickListener(view -> {
                    copyAccount(context);
                    dialog.dismiss();
                    if (!openLink(context, "https://dl.vietqr.io/pay?app=" + id, null)) {
                        Toast.makeText(context, "Đã chép xong! Oh yeah...", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        } catch (java.io.IOException failure) {
            Toast.makeText(context, "Không tải được danh sách ngân hàng", Toast.LENGTH_SHORT).show();
            return;
        }
        dialog.setContentView(panel);
        dialog.show();
        var window = dialog.getWindow();
        if (window != null) {
            var metrics = context.getResources().getDisplayMetrics();
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setLayout(Math.min(metrics.widthPixels - inset * 2, inset * 26),
                Math.min(Math.round(metrics.heightPixels * .8f), inset * 40));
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
            String fallback, String primary, String packageName, int fill, int text, Runnable... beforeSearch) {
        Context context = row.getContext();
        boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(context);
        Bitmap bitmap = loadQr(context, asset);
        android.graphics.drawable.Drawable icon = bitmap == null ? null
            : new android.graphics.drawable.BitmapDrawable(context.getResources(), bitmap);
        if (icon != null && "com.whatsapp".equals(packageName)) {
            var background = new android.graphics.drawable.GradientDrawable();
            background.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            background.setColor(0xFF25D366);
            var layers = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{background, icon});
            int inset = Math.round(3 * context.getResources().getDisplayMetrics().density);
            layers.setLayerInset(1, inset, inset, inset, inset);
            icon = layers;
        }
        View item = app.template.extension.zalo.ui.ZaloUi.row(context, label, icon, true, dark, null);
        android.widget.TextView title = app.template.extension.zalo.ui.ZaloUi.rowTitle(item);
        title.setSingleLine(false);
        row.addView(item);
        item.setOnClickListener(view -> {
            if (ZALO_URL.equals(primary)) {
                ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("Zen", "0981347318"));
                if (beforeSearch.length > 0) beforeSearch[0].run();
                var activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(context);
                if (activity != null) {
                    var decor = activity.getWindow().getDecorView();
                    decor.postDelayed(() -> findZenContact(decor), 180);
                }
            } else if (!openLink(context, primary, packageName) && !openLink(context, fallback, null)) {
                Toast.makeText(context, "Không mở được liên kết", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private static void findZenContact(View decor) {
        Context context = decor.getContext();
        int id = context.getResources().getIdentifier("action_bar_search_btn", "id", context.getPackageName());
        View search = decor.findViewById(id);
        if (search == null || !search.isShown() || !search.performClick()) {
            Toast.makeText(context, "Đã chép số điện thoại", Toast.LENGTH_SHORT).show();
            return;
        }
        fillSearch(decor, 15);
    }

    private static void fillSearch(View decor, int attempts) {
        View screen = findSearchScreen(decor);
        View focused = decor.findFocus();
        if (screen != null && focused instanceof android.widget.EditText field) {
            for (View view = field; view != null; view = view.getParent() instanceof View parent ? parent : null) {
                if (view == screen) {
                    field.setText("0981347318");
                    field.setSelection(field.length());
                    return;
                }
            }
        }
        if (attempts > 0) decor.postDelayed(() -> fillSearch(decor, attempts - 1), 100);
        else Toast.makeText(decor.getContext(), "Đã chép số điện thoại", Toast.LENGTH_SHORT).show();
    }

    private static View findSearchScreen(View view) {
        if (!view.isShown()) return null;
        if (view.getClass().getName().equals("com.zing.zalo.globalsearch.view.GlobalSearchViewV3")) return view;
        if (view instanceof android.view.ViewGroup group) {
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View found = findSearchScreen(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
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

    private static boolean saveQr(Context context, Bitmap qr) {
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
            return true;
        } catch (java.io.IOException | RuntimeException failure) {
            if (saved != null) {
                try { resolver.delete(saved, null, null); } catch (RuntimeException ignored) { }
            }
            Toast.makeText(context, "Không lưu được mã QR", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private static boolean copyAccount(Context context) {
        ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
        if (clipboard == null) return false;
        clipboard.setPrimaryClip(ClipData.newPlainText("Techcombank", ACCOUNT));
        return true;
    }
}
