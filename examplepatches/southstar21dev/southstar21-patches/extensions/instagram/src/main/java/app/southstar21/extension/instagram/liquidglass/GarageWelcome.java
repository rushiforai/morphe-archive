package app.southstar21.extension.instagram.liquidglass;


import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.List;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/** The welcome note on the garage's first open. */
final class GarageWelcome {
    private final Garage garage;

    GarageWelcome(Garage garage) {
        this.garage = garage;
    }

    /** Kept with the other bookkeeping (its own file before, see StorageMigration). */
    private static final String WELCOMED = "garage_welcomed";
    View welcome, welcomeVeil;
    private ValueAnimator welcomeBlur;

    /** On the first open only: a note from me over the garage, blurred behind it. */
    void maybeWelcome() {
        if (garage.closing || welcome != null) return;
        android.content.SharedPreferences prefs = app.southstar21.extension.instagram.settings.Settings.stateOrNull();
        if (prefs == null || prefs.getBoolean(WELCOMED, false)) return;
        prefs.edit().putBoolean(WELCOMED, true).apply();
        showWelcome();
    }

    void showWelcome() {
        View veil = new View(garage.activity);
        veil.setBackgroundColor(garage.pal.scrim);
        veil.setAlpha(0f);
        veil.setOnClickListener(v -> dismissWelcome());
        veil.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        garage.frame.addView(veil, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        veil.animate().alpha(1f).setDuration(Motion.SLOW).start();
        welcomeVeil = veil;
        blurGarage(true);

        LinearLayout card = new LinearLayout(garage.activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(garage.activity, garage.pal, 30));
        card.setElevation(dp(24));
        card.setPadding(dp(22), dp(22), dp(22), dp(18));
        card.setClickable(true);

        LinearLayout from = new LinearLayout(garage.activity);
        from.setGravity(Gravity.CENTER_VERTICAL);
        from.addView(text("A note from", 13, garage.pal.sub, false));
        View logo = new View(garage.activity);
        logo.setBackground(new app.southstar21.extension.instagram.ui.Logo(garage.pal.dark));
        logo.setContentDescription(Tr.t("southstar21"));
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(146), dp(20));
        logoLp.setMarginStart(dp(4));
        from.addView(logo, logoLp);
        card.addView(from);

        TextView title = Fluid.text(garage.activity, "Thanks for installing my patches!", 24, garage.pal.text, Fluid.BOLD);
        title.setLetterSpacing(-0.01f);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(8);
        card.addView(title, titleLp);

        TextView body = text(garage.kind.expressive ? "This is the Expressive garage, where you make the navigation bar "
                + "your own. Here's what you can do:" : "This is the Glass garage, where you make the navigation bar your own. "
                + "Here's what you can do:", 15, garage.pal.text, false);
        body.setLineSpacing(0f, 1.12f);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyLp.topMargin = dp(12);
        card.addView(body, bodyLp);

        String[][] features = {
                {"A live stage", "Your real bar at the top, changing as you drag. Tap its tabs to try it."},
                {"Your bar and the new one", "Tap Compare on the stage and drag the line across to see both."},
                {"Looks", "Start from a ready-made one, save your own, and share them as a short code."},
                garage.kind.expressive
                        ? new String[]{"Five bars", "Pick one, then set its colors, shape, size and bounce."}
                        : new String[]{"Help where it hides", "If one setting covers another, the garage tells you and fixes it in a tap."},
        };
        int[] colors = {garage.accent, SystemColors.INDIGO, SystemColors.ORANGE, SystemColors.GREEN};
        List<View> rows = new ArrayList<>();
        for (int i = 0; i < features.length; i++) {
            LinearLayout row = new LinearLayout(garage.activity);
            // The tile's top lines up with the title, as in a list of what's new on iOS.
            row.setGravity(Gravity.TOP);
            row.addView(new FeatureIcon(i == 3 && !garage.kind.expressive ? 4 : i, colors[i]), new LinearLayout.LayoutParams(dp(40), dp(40)));
            LinearLayout words = new LinearLayout(garage.activity);
            words.setOrientation(LinearLayout.VERTICAL);
            TextView name = text(features[i][0], 15, garage.pal.text, true);
            name.setIncludeFontPadding(false);
            words.addView(name);
            TextView say = text(features[i][1], 13, garage.pal.sub, false);
            say.setLineSpacing(dp(1), 1f);
            say.setIncludeFontPadding(false);
            say.setPadding(0, dp(3), 0, 0);
            words.addView(say);
            LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            wordsLp.setMarginStart(dp(14));
            row.addView(words, wordsLp);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = dp(i == 0 ? 18 : 14);
            card.addView(row, rowLp);
            rows.add(row);
        }

        TextView foot = text("Nothing changes on your bar until you tap Apply.", 13, garage.pal.sub, false);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        footLp.topMargin = dp(16);
        card.addView(foot, footLp);

        TextView go = Fluid.button(garage.activity, garage.pal, "Let's tune! \u2764\uFE0F", true, this::dismissWelcome);
        LinearLayout.LayoutParams goLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        goLp.topMargin = dp(16);
        card.addView(go, goLp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.setMargins(dp(12), 0, dp(12), garage.insetBottom + dp(16));
        garage.frame.addView(card, lp);
        welcome = card;

        card.setAlpha(0f);
        card.setTranslationY(dp(40));
        card.setScaleX(0.92f);
        card.setScaleY(0.92f);
        card.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f).setDuration(560)
                .setInterpolator(Motion.SPRING).start();
        for (int i = 0; i < rows.size(); i++) {
            View row = rows.get(i);
            row.setAlpha(0f);
            row.setTranslationX(-dp(10));
            row.animate().alpha(1f).translationX(0f).setStartDelay(260 + i * 70L).setDuration(380)
                    .setInterpolator(Motion.SPRING).start();
        }
        card.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_FOCUSED);
        go.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    void dismissWelcome() {
        View card = welcome, veil = welcomeVeil;
        if (card == null) return;
        welcome = null;
        welcomeVeil = null;
        card.animate().cancel();
        card.animate().alpha(0f).translationY(dp(16)).scaleX(0.96f).scaleY(0.96f).setDuration(Motion.BASE)
                .setInterpolator(Motion.EASE).withEndAction(() -> garage.frame.removeView(card)).start();
        if (veil != null) veil.animate().alpha(0f).setDuration(Motion.STANDARD).withEndAction(() -> garage.frame.removeView(veil)).start();
        blurGarage(false);
    }

    /** Blurs the garage behind the welcome note (Android 12+), or brings it back. */
    private void blurGarage(boolean on) {
        if (Build.VERSION.SDK_INT < 31) return;
        if (welcomeBlur != null) welcomeBlur.cancel();
        float max = 22 * garage.density;
        ValueAnimator a = ValueAnimator.ofFloat(on ? 0f : 1f, on ? 1f : 0f);
        a.setDuration(on ? 380 : 260);
        a.setInterpolator(Motion.EASE);
        a.addUpdateListener(v -> {
            float r = max * (float) v.getAnimatedValue();
            garage.root.setRenderEffect(r < 0.5f ? null
                    : android.graphics.RenderEffect.createBlurEffect(r, r, android.graphics.Shader.TileMode.CLAMP));
        });
        welcomeBlur = a;
        a.start();
    }

    /** A colored tile with a small line icon for each thing the welcome note lists. */
    private final class FeatureIcon extends View {
        private final int kind, color;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        FeatureIcon(int kind, int color) {
            super(garage.activity);
            this.kind = kind;
            this.color = color;
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
            ink.setColor(Color.WHITE);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            fill.setColor(color);
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, 12 * garage.density, 12 * garage.density, fill);
            // Drawn on a 24 unit grid, 22dp across, in the middle of the tile.
            float u = 22 * garage.density / 24f;
            canvas.save();
            canvas.translate((w - 24 * u) / 2f, (h - 24 * u) / 2f);
            canvas.scale(u, u);
            ink.setStrokeWidth(2f);
            path.reset();
            switch (kind) {
                case 0: { // sliders being tuned
                    float[] ys = {6, 12, 18}, xs = {15, 8, 13};
                    for (int i = 0; i < 3; i++) {
                        canvas.drawLine(4, ys[i], 20, ys[i], ink);
                        fill.setColor(color);
                        canvas.drawCircle(xs[i], ys[i], 2.6f, fill);
                        canvas.drawCircle(xs[i], ys[i], 2.6f, ink);
                    }
                    break;
                }
                case 1: // the line with its handle's arrows
                    path.moveTo(12, 3);
                    path.lineTo(12, 21);
                    path.moveTo(7.5f, 8);
                    path.lineTo(3.5f, 12);
                    path.lineTo(7.5f, 16);
                    path.moveTo(16.5f, 8);
                    path.lineTo(20.5f, 12);
                    path.lineTo(16.5f, 16);
                    canvas.drawPath(path, ink);
                    break;
                case 2: // four builds
                    for (int i = 0; i < 4; i++) {
                        float x = i % 2 == 0 ? 3.5f : 13.5f, y = i < 2 ? 3.5f : 13.5f;
                        rect.set(x, y, x + 7, y + 7);
                        canvas.drawRoundRect(rect, 2f, 2f, ink);
                    }
                    break;
                case 3: // two bars of different shapes
                    rect.set(3, 4.5f, 21, 10.5f);
                    canvas.drawRoundRect(rect, 3f, 3f, ink);
                    rect.set(3, 14f, 21, 20f);
                    canvas.drawRoundRect(rect, 1.5f, 1.5f, ink);
                    canvas.drawPoint(7.5f, 7.5f, ink);
                    canvas.drawPoint(12f, 17f, ink);
                    break;
                default: // a warning sign
                    path.moveTo(12, 3.5f);
                    path.lineTo(21, 19.5f);
                    path.lineTo(3, 19.5f);
                    path.close();
                    canvas.drawPath(path, ink);
                    canvas.drawLine(12, 9.5f, 12, 13.5f, ink);
                    canvas.drawPoint(12, 16.5f, ink);
                    break;
            }
            canvas.restore();
        }
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        return Fluid.text(garage.activity, s, sp, color, bold ? Fluid.BOLD : Fluid.REGULAR);
    }

    private int dp(float value) {
        return garage.dp(value);
    }
}
