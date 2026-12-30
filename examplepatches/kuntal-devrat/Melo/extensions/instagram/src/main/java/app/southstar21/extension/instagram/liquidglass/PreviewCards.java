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

/** The cards around the bar preview on the Navigation bar page: the style cards, the garage card, the solid bar's customizer and the starter build cards. */
final class PreviewCards {
    private PreviewCards() {
    }

    /**
     * The navigation bar page's choice of style: two big cards, each a small bar in its style,
     * the chosen one ringed. Tapping the other switches to it.
     */
    static View styleCards(Activity activity, Runnable refresh) {
        int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean dark = mode == Configuration.UI_MODE_NIGHT_YES;
        Chrome ui = new Chrome(activity, dark);
        boolean solid = LiquidGlassNavBarPatch.SOLID.get();

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = new LinearLayout(activity);
        String[] names = {"Solid", "Liquid Glass"};
        for (int i = 0; i < names.length; i++) {
            boolean isSolid = i == 0;
            Map<String, Integer> look = new HashMap<>();
            look.put(LiquidGlassNavBarPatch.SOLID.key, isSolid ? 1 : 0);
            boolean chosen = isSolid == solid;
            PresetCard card = new PresetCard(activity, names[i], NavbarStyle.withOverrides(look), dark, chosen);
            // Solid draws a fraction of what the glass does every frame.
            card.setContentDescription(names[i] + " style, " + (isSolid ? "lightest on older phones"
                    : "for newer, faster phones") + (chosen ? ", chosen" : ""));
            card.setOnClickListener(v -> {
                if (LiquidGlassNavBarPatch.SOLID.get() == isSolid) return;
                // The tap answers at once: the ring and the check move to this card. The page,
                // made again for the new style, fades in just after.
                for (int k = 0; k < row.getChildCount(); k++) {
                    View other = row.getChildAt(k);
                    if (other instanceof PresetCard) ((PresetCard) other).setActive(other == v, true);
                }
                LiquidGlassNavBarPatch.SOLID.set(isSolid);
                v.postDelayed(refresh, 200);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ui.dp(176), 1f);
            if (i > 0) lp.setMarginStart(ui.dp(10));
            row.addView(card, lp);
        }
        column.addView(row);
        column.addView(comingSoonCard(activity, ui, dark));

        TextView note = new TextView(activity);
        note.setText(solid
                ? "A plain bar floating over the page. Nothing behind it is blurred or bent, so it's by far the "
                + "lightest on the phone. Recommended for older phones."
                : "Glass like iOS 26: what's behind the bar is blurred and bent at its edges, redrawn as the "
                + "page under it moves. "
                + "It's the heaviest look; on an older phone, Solid runs much smoother.");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        note.setTextColor(new app.southstar21.extension.shared.settings.Fluid.Palette(dark).sub);
        note.setLineSpacing(0, 1.15f);
        note.setPadding(ui.dp(16), ui.dp(10), ui.dp(16), 0);
        column.addView(note);
        if (!solid) column.addView(garageCard(activity, ui, refresh));
        return column;
    }

    /**
     * A third style that isn't here yet: Material 3 Expressive, as a quiet card marked Coming soon
     * that can't be picked. A tap only says so.
     */
    private static View comingSoonCard(Activity activity, Chrome ui, boolean dark) {
        Fluid.Palette p = new Fluid.Palette(dark);
        LinearLayout card = new LinearLayout(activity);
        card.setGravity(android.view.Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(ui.dp(60));
        card.setPaddingRelative(ui.dp(20), ui.dp(10), ui.dp(16), ui.dp(10));
        card.setBackground(Fluid.card(activity, p, Fluid.CARD_RADIUS));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView name = Fluid.text(activity, "Material 3 Expressive", 17, p.text, Fluid.REGULAR);
        name.setAlpha(0.6f);
        words.addView(name);
        TextView sub = Fluid.text(activity, "Bold shapes and springy motion, for the bar and the menu", 14, p.sub,
                android.graphics.Typeface.DEFAULT);
        sub.setPadding(0, ui.dp(3), 0, 0);
        sub.setAlpha(0.8f);
        words.addView(sub);
        card.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView soon = Fluid.text(activity, "Coming soon", 12, p.accentInk, Fluid.SEMIBOLD);
        soon.setPadding(ui.dp(10), ui.dp(5), ui.dp(10), ui.dp(5));
        soon.setBackground(Fluid.pill(p.accentTint));
        LinearLayout.LayoutParams soonLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        soonLp.setMarginStart(ui.dp(10));
        card.addView(soon, soonLp);
        card.setContentDescription("Material 3 Expressive style, coming soon");
        card.setOnClickListener(v -> android.widget.Toast.makeText(activity,
                "Material 3 Expressive is coming soon", android.widget.Toast.LENGTH_SHORT).show());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = ui.dp(10);
        card.setLayoutParams(lp);
        return card;
    }

    /**
     * The way into the glass garage: the bar as it looks now on a small stage, and what the
     * garage does. The garage grows out of it.
     */
    private static View garageCard(Activity activity, Chrome ui, Runnable refresh) {
        app.southstar21.extension.shared.settings.Fluid.Palette pal =
                app.southstar21.extension.shared.settings.Fluid.Palette.of(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(app.southstar21.extension.shared.settings.Fluid.card(activity, pal, 24));
        card.setClipToOutline(true);

        // The bar as it is now, live: the feed scrolls under it and it hops between tabs.
        Map<String, Integer> now = NavbarStyle.storedValues();
        now.put(LiquidGlassNavBarPatch.SOLID.key, 0);
        // It hops between tabs by itself: no buzz each time.
        now.put(LiquidGlassNavBarPatch.HAPTICS.key, 0);
        NavbarStyle look = NavbarStyle.withOverrides(now);
        NavbarPreview stage = new NavbarPreview(activity, null, () -> look);
        stage.carryIn();
        // Light or dark with the system, as the garage it opens starts.
        stage.garageTheme(pal.dark);
        stage.garageBackdrop(0);
        stage.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        // Touches go to the card, not the stage's tabs.
        FrameLayout stageWrap = new FrameLayout(activity) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                return true;
            }
        };
        stageWrap.addView(stage, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        // A still of the stage, standing in for it while the garage is open and closing.
        android.widget.ImageView still = new android.widget.ImageView(activity);
        still.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
        still.setVisibility(View.GONE);
        stageWrap.addView(still, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        // The stage sits inset in the card, its corners following the card's.
        float stageRadius = ui.dp(18);
        stageWrap.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), stageRadius);
            }
        });
        stageWrap.setClipToOutline(true);
        LinearLayout.LayoutParams lookLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(128));
        lookLp.setMargins(ui.dp(6), ui.dp(6), ui.dp(6), 0);
        card.addView(stageWrap, lookLp);
        int[] order = {2, 4, 1, 3, 0};
        int[] step = {0};
        Runnable hop = new Runnable() {
            @Override
            public void run() {
                if (!stage.isAttachedToWindow()) return;
                if (stage.isShown()) stage.selectTab(order[step[0]++ % order.length]);
                stage.postDelayed(this, 2400);
            }
        };
        stage.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                stage.removeCallbacks(hop);
                stage.postDelayed(hop, 1600);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                stage.removeCallbacks(hop);
            }
        });

        // Its name and what the bar is set to now on the left, a chevron at the end: it opens.
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout foot = new LinearLayout(activity);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        foot.setPadding(ui.dp(18), ui.dp(12), ui.dp(18), ui.dp(14));
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        LinearLayout titleRow = new LinearLayout(activity);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.addView(app.southstar21.extension.shared.settings.Fluid.text(activity, "Glass garage", 17, pal.text,
                app.southstar21.extension.shared.settings.Fluid.BOLD));
        TextView fresh = app.southstar21.extension.shared.settings.Fluid.text(activity, "New", 11, pal.accent,
                app.southstar21.extension.shared.settings.Fluid.BOLD);
        fresh.setBackground(app.southstar21.extension.shared.settings.Fluid.pill((pal.accent & 0x00FFFFFF) | 0x1F000000));
        fresh.setPadding(ui.dp(8), ui.dp(3), ui.dp(8), ui.dp(3));
        LinearLayout.LayoutParams freshLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        freshLp.setMarginStart(ui.dp(8));
        titleRow.addView(fresh, freshLp);
        labels.addView(titleRow);
        String preset = NavbarStyle.presetMatching(NavbarStyle.storedValues());
        String summary = (preset != null ? preset + ": blur " : "Blur ") + LiquidGlassNavBarPatch.BLUR_RADIUS.get()
                + ", refraction " + LiquidGlassNavBarPatch.REFRACTION.get()
                + ", edge colors " + LiquidGlassNavBarPatch.EDGE_COLORS.get();
        TextView sub = app.southstar21.extension.shared.settings.Fluid.text(activity, summary, 13, pal.sub,
                Typeface.DEFAULT);
        sub.setLineSpacing(0, 1.15f);
        sub.setPadding(0, ui.dp(3), 0, 0);
        labels.addView(sub);
        foot.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.ImageView chevron = new android.widget.ImageView(activity);
        chevron.setImageDrawable(app.southstar21.extension.instagram.ui.PatchIcons.line("chev",
                pal.dark ? SystemColors.CHEVRON_ON_DARK : pal.off, density, 16, 2.4f));
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(ui.dp(16), ui.dp(16));
        chevronLp.setMarginStart(ui.dp(10));
        foot.addView(chevron, chevronLp);
        card.addView(foot);

        card.setContentDescription("Glass garage. Tune the glass bar on a live preview. " + summary);
        android.view.animation.PathInterpolator settle = new android.view.animation.PathInterpolator(0.25f, 1f, 0.35f, 1f);
        card.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(Motion.FAST).setInterpolator(settle).start();
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(280).setInterpolator(settle).start();
            }
            return false;
        });
        card.setOnClickListener(v -> {
            // While the garage covers it, a still takes the stage's place, so two stages don't run
            // at once, and the live one only starts again once the garage is gone: starting it
            // while the garage shrinks back into the card made that stutter.
            freezeStage(stage, still);
            stage.carryOut();
            // As the garage starts to close, the page builds a new card under it, its stage where
            // the garage's is, so the garage shrinks onto the same picture.
            GlassGarage.openWithClosing(activity, v, () -> {
                if (refresh != null) {
                    refresh.run();
                } else {
                    still.setVisibility(View.GONE);
                    stage.setVisibility(View.VISIBLE);
                }
            }, null);
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = ui.dp(16);
        card.setLayoutParams(lp);
        return card;
    }

    /** Copies the stage into {@code still}, shows the still and hides the stage behind it. */
    private static void freezeStage(NavbarPreview stage, android.widget.ImageView still) {
        if (android.os.Build.VERSION.SDK_INT < 34 || stage.getWidth() == 0 || stage.getHeight() == 0) return;
        try {
            int[] at = new int[2];
            stage.getLocationInWindow(at);
            android.view.PixelCopy.Request request = android.view.PixelCopy.Request.Builder.ofWindow(stage)
                    .setSourceRect(new android.graphics.Rect(at[0], at[1], at[0] + stage.getWidth(), at[1] + stage.getHeight()))
                    .build();
            android.view.PixelCopy.request(request, stage.getContext().getMainExecutor(), result -> {
                if (result.getStatus() != android.view.PixelCopy.SUCCESS || !stage.isAttachedToWindow()) return;
                still.setImageBitmap(result.getBitmap());
                still.setClipToOutline(true);
                still.setOutlineProvider(stage.getOutlineProvider());
                still.setVisibility(View.VISIBLE);
                // Hidden once the garage has grown over the card.
                stage.postDelayed(() -> {
                    if (still.getVisibility() == View.VISIBLE) stage.setVisibility(View.INVISIBLE);
                }, 600);
            });
        } catch (Throwable ignored) {
        }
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
        pause.setContentDescription(paused ? "Play" : "Pause");
        pause.setOnClickListener(v -> {
            paused = !paused;
            v.setContentDescription(paused ? "Play" : "Pause");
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
        themeIcon.setImageDrawable(new GlassGarage.HalfMoon(pal.icon));
        themeIcon.setRotation(preview.isDark() ? 0f : 180f);
        theme.addView(themeIcon, new FrameLayout.LayoutParams(ui.dp(20), ui.dp(20), Gravity.CENTER));
        Runnable describe = () -> theme.setContentDescription("Preview in " + (preview.isDark() ? "dark" : "light")
                + " mode. Switches to " + (preview.isDark() ? "light." : "dark."));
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
        hold.setContentDescription("Hold to see the default look");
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

    // region Presets

    /**
     * A preset as a tiny navbar: its pill drawn in the preset's material, opacity, tint,
     * roundness, height, rim and selection over a small photo, with the name under it. The
     * preset the settings match now is ringed.
     */
    static final class PresetCard extends View {
        private String name;
        private NavbarStyle style;
        boolean dark;
        private boolean active;
        /** How chosen it shows, 0 to 1: the ring and the check come and go with it. */
        private float on;
        private android.animation.ValueAnimator onAnim;

        /** Chosen or not; {@code animate}: the ring and the check fade over, the name's color with them. */
        void setActive(boolean chosen, boolean animate) {
            if (onAnim != null) onAnim.cancel();
            active = chosen;
            float to = chosen ? 1f : 0f;
            if (!animate) {
                on = to;
                invalidate();
                return;
            }
            onAnim = android.animation.ValueAnimator.ofFloat(on, to);
            onAnim.setDuration(200);
            onAnim.setInterpolator(app.southstar21.extension.shared.settings.Motion.EASE);
            onAnim.addUpdateListener(a -> {
                on = (float) a.getAnimatedValue();
                invalidate();
            });
            onAnim.start();
        }
        final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF pill = new RectF();
        private final RectF box = new RectF();
        private final android.graphics.Path clip = new android.graphics.Path();
        private final android.graphics.Path tick = new android.graphics.Path();
        /** The kit's colors and the photo's gradients, made again only for a new size or theme. */
        private app.southstar21.extension.shared.settings.Fluid.Palette pal;
        private Shader sky, sun;
        private float shadersW = -1f, shadersH = -1f;
        private boolean shadersDark;
        private static final Typeface NAME_FACE = Typeface.create("sans-serif", Typeface.BOLD);
        /** A small label in the card's top left corner (up to two lines), or null, and its color. */
        String badge;
        int badgeColor;
        private android.text.StaticLayout badgeLayout;

        /**
         * Lays out the badge in at most two lines. StaticLayout.Builder.obtain is called by
         * reflection: Piko's Custom emoji font patch rewrites every direct call to it and stops
         * if it finds one more than Instagram has, so a direct call here would make it fail.
         */
        @SuppressWarnings("deprecation")
        private static android.text.StaticLayout badgeLayout(String text, android.text.TextPaint paint, int width) {
            try {
                Object builder = android.text.StaticLayout.Builder.class
                        .getMethod("obtain", CharSequence.class, int.class, int.class,
                                android.text.TextPaint.class, int.class)
                        .invoke(null, text, 0, text.length(), paint, width);
                return ((android.text.StaticLayout.Builder) builder).setMaxLines(2).build();
            } catch (ReflectiveOperationException e) {
                return new android.text.StaticLayout(text, paint, width,
                        android.text.Layout.Alignment.ALIGN_NORMAL, 1f, 0f, false);
            }
        }
        private int badgeLayoutWidth = -1;

        PresetCard(Activity activity, String name, NavbarStyle style, boolean dark, boolean active) {
            super(activity);
            this.name = name;
            this.style = style;
            this.dark = dark;
            this.active = active;
            this.on = active ? 1f : 0f;
            this.density = activity.getResources().getDisplayMetrics().density;
            text.setTextSize(13 * density);
            text.setTextAlign(Paint.Align.CENTER);
            setContentDescription(name + " preset");
        }

        void setDark(boolean dark) {
            if (this.dark == dark) return;
            this.dark = dark;
            invalidate();
        }

        /** Shows another look under another name, e.g. as the garage's preview bubble moves. */
        void show(String name, NavbarStyle style) {
            this.name = name;
            this.style = style;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float d = density;
            float w = getWidth(), h = getHeight();
            if (pal == null || pal.dark != dark) pal = new app.southstar21.extension.shared.settings.Fluid.Palette(dark);
            app.southstar21.extension.shared.settings.Fluid.Palette pal = this.pal;
            // The kit's card: solid, rounded, a thin rim.
            float outer = 24 * d;
            rect.set(0, 0, w, h);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(pal.card);
            canvas.drawRoundRect(rect, outer, outer, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, d));
            paint.setColor(pal.rim);
            rect.inset(0.5f * d, 0.5f * d);
            canvas.drawRoundRect(rect, outer, outer, paint);
            paint.setStyle(Paint.Style.FILL);
            // The picture inside it, and the name under it.
            float labelH = 40 * d;
            rect.set(6 * d, 6 * d, w - 6 * d, h - labelH);
            float corner = 18 * d;

            // A small photo: a sky gradient with a sun, so the glass's opacity shows.
            canvas.save();
            if (sky == null || shadersW != w || shadersH != h || shadersDark != dark) {
                shadersW = w;
                shadersH = h;
                shadersDark = dark;
                clip.reset();
                clip.addRoundRect(rect, corner, corner, android.graphics.Path.Direction.CW);
                sky = new LinearGradient(0, rect.top, w, rect.bottom,
                        dark ? 0xFF3B2667 : 0xFFFF9A8B, dark ? 0xFF0B486B : 0xFFFFD86F, Shader.TileMode.CLAMP);
                sun = new RadialGradient(w * 0.7f, rect.top + 18 * d, 18 * d,
                        0xCCFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
            }
            canvas.clipPath(clip);
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(sky);
            canvas.drawRect(rect, paint);
            paint.setShader(sun);
            canvas.drawCircle(w * 0.7f, rect.top + 18 * d, 18 * d, paint);
            paint.setShader(null);

            // The pill: height and side margin scaled to the card, at the preset's roundness.
            float scale = 0.42f;
            float ph = style.heightDp * scale * d;
            float side = Math.min(style.sideMarginDp * scale * d, w * 0.25f) + 6 * d;
            float bottom = rect.bottom - 6 * d;
            pill.set(rect.left + side, bottom - ph, rect.right - side, bottom);
            float r = ph / 2f * style.roundness;

            // Shadow, then the material at the preset's opacity, then the rim.
            paint.setColor(Color.argb(Math.round(70 * style.shadow), 0, 0, 0));
            paint.setShadowLayer(4 * d * style.shadow + 0.5f, 0, 1.5f * d, Color.argb(Math.round(110 * style.shadow), 0, 0, 0));
            canvas.drawRoundRect(pill, r, r, paint);
            paint.clearShadowLayer();
            paint.setColor(style.material(dark, style.solid ? 255 : Math.round(255 * Math.min(1f, style.opacity))));
            canvas.drawRoundRect(pill, r, r, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, 0.8f * d));
            paint.setColor(Color.argb(Math.min(255, Math.round((dark ? 0x66 : 0xF2) * style.rim)), 0xFF, 0xFF, 0xFF));
            canvas.drawRoundRect(pill, r, r, paint);
            paint.setStyle(Paint.Style.FILL);

            // Five tabs, the first selected in the preset's capsule.
            float inset = Math.max(1f, style.selectionInsetDp * scale * d);
            float tabInset = style.tabInsetDp * scale * d;
            float tabW = (pill.width() - 2 * tabInset) / 5f;
            float cy = pill.centerY();
            int shade = Math.min(255, Math.round((dark ? 0x36 : 0x29) * style.selectionShade));
            if (shade > 0) {
                float cw = Math.min(tabW + style.selectionWidthDp * scale * d, pill.width());
                float cx = pill.left + tabInset + tabW / 2f;
                float left = Math.max(pill.left + inset, cx - cw / 2f);
                RectF capsule = box;
                capsule.set(left, pill.top + inset, left + cw, pill.bottom - inset);
                float cr = capsule.height() / 2f * style.roundness;
                paint.setColor(dark ? Color.argb(shade, 0xFF, 0xFF, 0xFF) : Color.argb(shade, 0, 0, 0));
                canvas.drawRoundRect(capsule, cr, cr, paint);
            }
            paint.setColor(dark ? Color.WHITE : SystemColors.INK_ON_LIGHT);
            for (int i = 0; i < 5; i++) {
                float x = pill.left + tabInset + tabW * (i + 0.5f);
                canvas.drawCircle(x, cy, (i == 0 ? 2.6f : 2.1f) * d, paint);
            }
            canvas.restore();

            if (badge != null) {
                // Wrapped to the card: a rounded tag with the text in white.
                int maxW = Math.round(rect.width() - 16 * d - 16 * d);
                if (badgeLayout == null || badgeLayoutWidth != maxW) {
                    badgeLayoutWidth = maxW;
                    android.text.TextPaint tp = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
                    tp.setTextSize(11 * d);
                    tp.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    tp.setColor(Color.WHITE);
                    badgeLayout = badgeLayout(badge, tp, Math.max(1, maxW));
                }
                float lw = 0;
                for (int line = 0; line < badgeLayout.getLineCount(); line++) {
                    lw = Math.max(lw, badgeLayout.getLineWidth(line));
                }
                RectF tag = box;
                tag.set(rect.left + 8 * d, rect.top + 8 * d,
                        rect.left + 8 * d + lw + 16 * d, rect.top + 8 * d + badgeLayout.getHeight() + 8 * d);
                paint.setColor(badgeColor);
                canvas.drawRoundRect(tag, 9 * d, 9 * d, paint);
                canvas.save();
                canvas.translate(tag.left + 8 * d, tag.top + 4 * d);
                badgeLayout.draw(canvas);
                canvas.restore();
            }

            // Ring around the chosen one, inside the card so nothing cuts it.
            if (on > 0f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.5f * d);
                paint.setColor(pal.accent);
                paint.setAlpha(Math.round(255 * on));
                rect.set(1.25f * d, 1.25f * d, w - 1.25f * d, h - 1.25f * d);
                canvas.drawRoundRect(rect, outer - 1.25f * d, outer - 1.25f * d, paint);
                paint.setStyle(Paint.Style.FILL);
            }

            // The name, with a check when chosen.
            text.setTextSize(15 * d);
            text.setTypeface(NAME_FACE);
            text.setColor(android.graphics.Color.argb(255,
                    Math.round(android.graphics.Color.red(pal.text) + (android.graphics.Color.red(pal.accent) - android.graphics.Color.red(pal.text)) * on),
                    Math.round(android.graphics.Color.green(pal.text) + (android.graphics.Color.green(pal.accent) - android.graphics.Color.green(pal.text)) * on),
                    Math.round(android.graphics.Color.blue(pal.text) + (android.graphics.Color.blue(pal.accent) - android.graphics.Color.blue(pal.text)) * on)));
            Paint.FontMetrics fm = text.getFontMetrics();
            float baseline = h - labelH / 2f - (fm.ascent + fm.descent) / 2f;
            float tw = text.measureText(name);
            float check = 22 * d * on;
            float cx = w / 2f + check / 2f;
            canvas.drawText(name, cx, baseline, text);
            if (on > 0f) {
                float x0 = cx - tw / 2f - check, ly = h - labelH / 2f;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.4f * d);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(pal.accent);
                paint.setAlpha(Math.round(255 * on));
                tick.rewind();
                tick.moveTo(x0 + 3 * d, ly);
                tick.lineTo(x0 + 7 * d, ly + 4 * d);
                tick.lineTo(x0 + 15 * d, ly - 4.5f * d);
                canvas.drawPath(tick, paint);
                paint.setStyle(Paint.Style.FILL);
            }
        }
    }

    // endregion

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
