package app.southstar21.extension.instagram.liquidglass;

import static app.southstar21.extension.instagram.liquidglass.NavbarPreview.paused;
import static app.southstar21.extension.instagram.liquidglass.NavbarPreview.BACKDROPS;
import static app.southstar21.extension.instagram.liquidglass.NavbarPreview.backdrop;
import static app.southstar21.extension.instagram.liquidglass.NavbarPreview.previewDark;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.HashMap;
import java.util.Map;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/** The cards around the bar preview on the Navigation bar page: the garage's card and the solid bar's customizer. */
final class PreviewCards {
    private PreviewCards() {
    }

    /**
     * What the navigation bar page starts with: the way into the garage of the glass or the
     * Expressive bars, or nothing for the solid bar. The style itself is picked on the Style page.
     */
    static View styleCards(Activity activity, Runnable refresh) {
        return !LiquidGlassNavBarPatch.SOLID.get() || LiquidGlassNavBarPatch.expressiveChosen()
                ? garageCard(activity, GarageKind.now(), refresh) : null;
    }

    /** The bar as it is on a small stage, and under it the garage's name. The garage grows out of it. */
    private static View garageCard(Activity activity, GarageKind kind, Runnable refresh) {
        Fluid.Palette pal = Fluid.Palette.of(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(activity, pal, 28));

        Map<String, Integer> now = kind.stored();
        FrameLayout stage = new FrameLayout(activity) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                // Touches go to the card, not the bar's tabs.
                return true;
            }
        };
        stage.setBackgroundColor(pal.dark ? SystemColors.PREVIEW_DARK : 0xFFE3E5EC);
        stage.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 22 * density);
            }
        });
        stage.setClipToOutline(true);
        stage.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        NavbarPreview[] bar = {null};
        java.util.function.Consumer<android.graphics.Bitmap> show = picture -> {
            if (bar[0] != null) {
                bar[0].setPicture(picture);
                return;
            }
            NavbarStyle look = kind.style(now);
            bar[0] = NavbarPreview.garage(activity, () -> look, picture);
            bar[0].setClipToOutline(false);
            bar[0].garageTheme(pal.dark);
            stage.addView(bar[0], new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        };
        // The one with threads for glass takes a moment the first time: the plain one meanwhile.
        if (StylePicture.last() != null) show.accept(StylePicture.last());
        if (kind.expressive) new StylePicture().get(show);
        else StylePicture.detailed(show);
        LinearLayout.LayoutParams stageLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Dims.dp(density, 148));
        int in = Dims.dp(density, 6);
        stageLp.setMargins(in, in, in, 0);
        card.addView(stage, stageLp);

        LinearLayout foot = new LinearLayout(activity);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        foot.setPadding(Dims.dp(density, 20), Dims.dp(density, 14), Dims.dp(density, 18), Dims.dp(density, 16));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(Fluid.text(activity, kind.title, 17, pal.text, Fluid.BOLD));
        String name = kind.nameOf(now);
        TextView sub = Fluid.text(activity, name, 14, pal.sub, Fluid.REGULAR);
        sub.setPadding(0, Dims.dp(density, 2), 0, 0);
        words.addView(sub);
        foot.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chevron = new ImageView(activity);
        chevron.setImageDrawable(app.southstar21.extension.instagram.ui.PatchIcons.line("chev",
                pal.dark ? SystemColors.CHEVRON_ON_DARK : pal.off, density, 16, 2.4f));
        foot.addView(chevron, new LinearLayout.LayoutParams(Dims.dp(density, 16), Dims.dp(density, 16)));
        card.addView(foot);
        card.setContentDescription(Tr.t(kind.title) + ". " + name);
        card.setOnClickListener(v -> {
            if (bar[0] != null) bar[0].carryOut();
            // As it starts to close, the page makes a new card under it, so it shrinks onto the bar as it is then.
            Garage.openFrom(activity, v, refresh);
        });
        Fluid.press(card, 0.98f, 0.98f);
        card.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    static View customizer(Activity activity) {
        NavbarPreview preview = new NavbarPreview(activity, null, null);
        Chrome ui = new Chrome(activity, preview.appDark);
        Fluid.Palette pal = Fluid.Palette.of(activity);

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        // The stage, with play and pause on its corner like a video's.
        FrameLayout stage = new FrameLayout(activity);
        stage.addView(preview, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        View pause = new View(activity) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path tri = new Path();

            @Override
            protected void onDraw(Canvas canvas) {
                float c = getWidth() / 2f, d = ui.density;
                paint.setColor(0x66000000);
                canvas.drawCircle(c, c, c, paint);
                paint.setColor(Color.WHITE);
                if (paused) {
                    tri.reset();
                    tri.moveTo(c - 3.5f * d, c - 5.5f * d);
                    tri.lineTo(c + 5.5f * d, c);
                    tri.lineTo(c - 3.5f * d, c + 5.5f * d);
                    tri.close();
                    canvas.drawPath(tri, paint);
                } else {
                    canvas.drawRoundRect(c - 5f * d, c - 5.5f * d, c - 1.5f * d, c + 5.5f * d, d, d, paint);
                    canvas.drawRoundRect(c + 1.5f * d, c - 5.5f * d, c + 5f * d, c + 5.5f * d, d, d, paint);
                }
            }
        };
        pause.setContentDescription(Tr.t(paused ? "Play" : "Pause"));
        pause.setOnClickListener(v -> {
            paused = !paused;
            v.setContentDescription(Tr.t(paused ? "Play" : "Pause"));
            v.invalidate();
        });
        Fluid.press(pause, 0.9f, 0.84f);
        FrameLayout.LayoutParams pauseLp = new FrameLayout.LayoutParams(ui.dp(32), ui.dp(32), Gravity.TOP | Gravity.END);
        pauseLp.setMargins(0, ui.dp(10), 0, 0);
        pauseLp.setMarginStart(0);
        pauseLp.setMarginEnd(ui.dp(10));
        stage.addView(pause, pauseLp);
        column.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(220)));

        // Under the stage, as in the glass garage: its backdrop, its theme, and a pill to hold
        // for the default look.
        LinearLayout tools = new LinearLayout(activity);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        tools.setPadding(0, ui.dp(10), 0, 0);
        Fluid.Segmented backdrops = new Fluid.Segmented(activity, pal, BACKDROPS, backdrop, 42, 13);
        backdrops.setListener(index -> backdrop = index);
        tools.addView(backdrops, new LinearLayout.LayoutParams(0, ui.dp(42), 1f));

        FrameLayout theme = new FrameLayout(activity);
        theme.setBackground(ui.cardPill(pal));
        ImageView themeIcon = new ImageView(activity);
        themeIcon.setImageDrawable(new GarageGlyph.HalfMoon(pal.icon));
        themeIcon.setRotation(preview.isDark() ? 0f : 180f);
        theme.addView(themeIcon, new FrameLayout.LayoutParams(ui.dp(20), ui.dp(20), Gravity.CENTER));
        Runnable describe = () -> theme.setContentDescription(Tr.t(preview.isDark()
                ? "Preview in dark mode. Switches to light." : "Preview in light mode. Switches to dark."));
        describe.run();
        theme.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
            previewDark = !preview.isDark();
            preview.applyTheme();
            themeIcon.animate().rotation(preview.isDark() ? 0f : 180f).setDuration(420)
                    .setInterpolator(new android.view.animation.PathInterpolator(0.25f, 1f, 0.35f, 1f)).start();
            describe.run();
        });
        Fluid.press(theme, 0.9f, 0.84f);
        LinearLayout.LayoutParams themeLp = new LinearLayout.LayoutParams(ui.dp(42), ui.dp(42));
        themeLp.setMarginStart(ui.dp(10));
        tools.addView(theme, themeLp);

        LinearLayout hold = new LinearLayout(activity);
        hold.setGravity(Gravity.CENTER_VERTICAL);
        hold.setBackground(ui.cardPill(pal));
        hold.setPadding(ui.dp(14), 0, ui.dp(14), 0);
        ImageView eye = new ImageView(activity);
        eye.setImageDrawable(Fluid.icon(activity, Fluid.Icon.EYE, pal.text, 16));
        hold.addView(eye, new LinearLayout.LayoutParams(ui.dp(16), ui.dp(16)));
        TextView holdText = Fluid.text(activity, "Stock", 13, pal.text, Fluid.BOLD);
        holdText.setPaddingRelative(ui.dp(6), 0, 0, 0);
        hold.addView(holdText);
        hold.setContentDescription(Tr.t("Hold to see the default look"));
        // TalkBack can't hold: its double tap shows the default look, and the next one goes back.
        hold.setOnClickListener(v -> preview.comparing = !preview.comparing);
        hold.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                preview.comparing = true;
                v.animate().scaleX(0.92f).scaleY(0.88f).setDuration(Motion.FAST).start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                preview.comparing = false;
                v.animate().scaleX(1f).scaleY(1f).setDuration(Motion.STANDARD)
                        .setInterpolator(new android.view.animation.PathInterpolator(0.25f, 1f, 0.35f, 1f)).start();
            }
            return true;
        });
        LinearLayout.LayoutParams holdLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ui.dp(42));
        holdLp.setMarginStart(ui.dp(10));
        tools.addView(hold, holdLp);
        column.addView(tools);
        return column;
    }

    // region Chrome

    /** Sizes, and the small card colored pills by a preview, in the menu's colors. */
    private static final class Chrome {
        final float density;

        Chrome(Activity activity, boolean dark) {
            this.density = activity.getResources().getDisplayMetrics().density;
        }

        int dp(float v) {
            return Dims.dp(density, v);
        }

        /** A card colored pill with the cards' thin edge, like the garage's small buttons. */
        GradientDrawable cardPill(Fluid.Palette pal) {
            GradientDrawable d = Fluid.pill(pal.card);
            d.setStroke(Math.max(1, dp(1)), pal.rim);
            return d;
        }
    }
}
