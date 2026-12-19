package app.template.extension.extension;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.widget.Toast;

/**
 * Colours (and a few view helpers) for the floating button and the ranked sheet, chosen to sit naturally on top of
 * whichever app they are drawn in: light or dark following the system theme the app itself
 * follows, and the host app's brand colour as the accent.
 */
final class OverlayTheme {

    final boolean dark;
    /** The host app's brand colour: toggles that are on, the selected segment, the badge. */
    final int accent;
    final int onAccent = 0xFFFFFFFF;
    final int surface;
    final int onSurface;
    /** Secondary text. */
    final int subtle;
    /** Resting chips and thumbnails' placeholder. */
    final int chip;
    final int stroke;

    private OverlayTheme(boolean dark, int accent) {
        this.dark = dark;
        this.accent = accent;
        this.surface = dark ? 0xFF1F2125 : 0xFFFFFFFF;
        this.onSurface = dark ? 0xFFECEFF1 : 0xFF1F2328;
        this.subtle = dark ? 0xFF9AA3AD : 0xFF68717B;
        this.chip = dark ? 0xFF2C2F35 : 0xFFF0F2F4;
        this.stroke = dark ? 0x33FFFFFF : 0x1F000000;
    }

    static OverlayTheme of(Context context) {
        boolean dark = false;
        String pkg = "";
        try {
            pkg = context.getPackageName();
            // The app's own look, not the phone's night mode: many apps (Myntra) draw a light
            // interface whatever the system says, others follow it through a DayNight theme.
            TypedValue background = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.colorBackground, background, true)
                && background.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && background.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                dark = isDark(background.data);
            }
        } catch (Throwable ignored) {
            // light default
        }
        return new OverlayTheme(dark, accentFor(pkg));
    }

    /** True when a background colour is dark enough that light text belongs on top of it. */
    static boolean isDark(int argb) {
        double r = ((argb >> 16) & 0xFF) / 255.0;
        double g = ((argb >> 8) & 0xFF) / 255.0;
        double b = (argb & 0xFF) / 255.0;
        return 0.299 * r + 0.587 * g + 0.114 * b < 0.5;
    }

    /** Test seam: the same theme without a Context. */
    static OverlayTheme forTest(boolean dark, String packageName) {
        return new OverlayTheme(dark, accentFor(packageName));
    }

    /** The host app's brand colour, by package (also matches the {@code .morphe} side-by-side copies). */
    static int accentFor(String packageName) {
        String p = packageName == null ? "" : packageName;
        if (p.startsWith("com.myntra")) return 0xFFE5325D;
        if (p.startsWith("com.flipkart")) return 0xFF2874F0;
        if (p.startsWith("com.meesho")) return 0xFF9F2089;
        return 0xFF067D62;
    }

    // ---- small view helpers shared by the FAB and the ranked sheet ----

    static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
            context.getResources().getDisplayMetrics()));
    }

    static void toast(Context context, String message) {
        try {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // cosmetic
        }
    }

    /** A rounded rectangle of one colour. */
    static GradientDrawable round(float radiusPx, int color) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(radiusPx);
        d.setColor(color);
        return d;
    }

    /** A rounded rectangle with fill colour and a hairline border. */
    static GradientDrawable outlined(float radiusPx, int fillColor, int strokeWidthPx, int strokeColor) {
        GradientDrawable d = round(radiusPx, fillColor);
        d.setStroke(Math.max(1, strokeWidthPx), strokeColor);
        return d;
    }

    static android.widget.TextView text(Context context, int sp, boolean bold, int color) {
        android.widget.TextView tv = new android.widget.TextView(context);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(null, android.graphics.Typeface.BOLD);
        return tv;
    }

    static android.view.View divider(Context context, OverlayTheme theme) {
        android.view.View v = new android.view.View(context);
        v.setBackgroundColor(theme.stroke);
        return v;
    }

    static android.widget.TextView closeButton(Context context, OverlayTheme theme, final Runnable onClose) {
        android.widget.TextView close = text(context, 18, false, theme.subtle);
        close.setText("✕");
        close.setGravity(android.view.Gravity.CENTER);
        close.setOnClickListener(new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View v) { onClose.run(); }
        });
        return close;
    }

    static android.widget.LinearLayout sheetHeader(android.app.Activity activity, OverlayTheme theme,
                                                   android.widget.TextView title,
                                                   android.widget.TextView subtitle,
                                                   android.view.View trailing) {
        android.widget.LinearLayout top = new android.widget.LinearLayout(activity);
        top.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.view.View handle = new android.view.View(activity);
        handle.setBackground(round(dp(activity, 2), theme.stroke));
        android.widget.LinearLayout.LayoutParams hlp =
            new android.widget.LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 4));
        hlp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = dp(activity, 10);
        top.addView(handle, hlp);

        android.widget.LinearLayout header = new android.widget.LinearLayout(activity);
        header.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        header.setPadding(dp(activity, 20), dp(activity, 8), dp(activity, 8), dp(activity, 4));
        android.widget.LinearLayout titles = new android.widget.LinearLayout(activity);
        titles.setOrientation(android.widget.LinearLayout.VERTICAL);
        titles.addView(title);
        if (subtitle != null) titles.addView(subtitle);
        header.addView(titles, new android.widget.LinearLayout.LayoutParams(
            0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (trailing != null) header.addView(trailing);
        top.addView(header);
        return top;
    }

    static void attachSheetDragDismiss(final android.app.Activity activity,
                                       final android.app.Dialog dialog,
                                       final android.view.View sheet,
                                       android.view.View handleArea) {
        final float closeAt = dp(activity, 110);
        handleArea.setOnTouchListener(new android.view.View.OnTouchListener() {
            private float downY;

            @Override public boolean onTouch(android.view.View v, android.view.MotionEvent e) {
                switch (e.getActionMasked()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        downY = e.getRawY();
                        return true;
                    case android.view.MotionEvent.ACTION_MOVE:
                        sheet.setTranslationY(Math.max(0, e.getRawY() - downY));
                        return true;
                    case android.view.MotionEvent.ACTION_UP:
                        if (sheet.getTranslationY() > closeAt) dialog.dismiss();
                        else sheet.animate().translationY(0).setDuration(150).start();
                        return true;
                    case android.view.MotionEvent.ACTION_CANCEL:
                        sheet.animate().translationY(0).setDuration(150).start();
                        return true;
                    default:
                        return true;
                }
            }
        });
    }

    static android.app.Dialog newBottomSheetDialog(android.app.Activity activity, OverlayTheme theme,
                                                   android.widget.LinearLayout sheet) {
        android.app.Dialog dialog = new android.app.Dialog(activity);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);
        GradientDrawable sheetBg = new GradientDrawable();
        float r = dp(activity, 20);
        sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheetBg.setColor(theme.surface);
        sheet.setBackground(sheetBg);
        sheet.setOrientation(android.widget.LinearLayout.VERTICAL);
        return dialog;
    }

    static void showBottomSheetWindow(final android.app.Activity activity, final android.app.Dialog dialog,
                                      float heightFraction, boolean adjustableInput) {
        dialog.show();
        final android.view.Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            w.setGravity(android.view.Gravity.BOTTOM);
            w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setDimAmount(0.45f);
            // The window itself fills the screen (so the system can shrink it above the keyboard) and a
            // wrapper caps the sheet to the requested fraction or to whatever room is left, keeping the
            // bottom-anchored input visible. Taps on the dim area dismiss the dialog.
            w.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT);
            final android.view.ViewGroup content = w.findViewById(android.R.id.content);
            if (content != null && content.getChildCount() == 1) {
                final android.view.View sheet = content.getChildAt(0);
                content.removeView(sheet);
                final int fixed = heightFraction > 0
                    ? Math.round(activity.getResources().getDisplayMetrics().heightPixels * heightFraction)
                    : 0;
                android.widget.FrameLayout wrap = new android.widget.FrameLayout(activity) {
                    @Override protected void onMeasure(int wSpec, int hSpec) {
                        int width = MeasureSpec.getSize(wSpec);
                        int avail = MeasureSpec.getSize(hSpec);
                        int childH = fixed > 0
                            ? MeasureSpec.makeMeasureSpec(Math.min(fixed, avail), MeasureSpec.EXACTLY)
                            : MeasureSpec.makeMeasureSpec(avail, MeasureSpec.AT_MOST);
                        sheet.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), childH);
                        setMeasuredDimension(width, avail);
                    }
                };
                sheet.setClickable(true);
                wrap.addView(sheet, new android.widget.FrameLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.Gravity.BOTTOM));
                wrap.setOnClickListener(new android.view.View.OnClickListener() {
                    @Override public void onClick(android.view.View v) { dialog.cancel(); }
                });
                content.addView(wrap, new android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT));
            }
            if (adjustableInput) {
                w.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
        }
    }

    static boolean copyToClipboard(Context context, String label, String text) {
        if (context == null || text == null) return false;
        try {
            android.content.ClipboardManager cb =
                (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb == null) return false;
            cb.setPrimaryClip(android.content.ClipData.newPlainText(label, text));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static android.widget.ScrollView cappedScrollView(Context context, final int maxDp) {
        return new android.widget.ScrollView(context) {
            @Override protected void onMeasure(int w, int h) {
                int maxPx = dp(getContext(), maxDp);
                int mode = MeasureSpec.getMode(h);
                int size = MeasureSpec.getSize(h);
                int capped = mode == MeasureSpec.UNSPECIFIED
                    ? MeasureSpec.makeMeasureSpec(maxPx, MeasureSpec.AT_MOST)
                    : MeasureSpec.makeMeasureSpec(Math.min(size, maxPx), MeasureSpec.AT_MOST);
                super.onMeasure(w, capped);
            }
        };
    }
}
