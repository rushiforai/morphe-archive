package app.southstar21.extension.instagram.liquidglass;

import android.annotation.SuppressLint;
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
import android.os.SystemClock;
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

import java.util.HashMap;
import java.util.Map;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.Fluid;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * A live glass bar for the settings: the same controller, drawable and lens as on
 * Instagram's bar, over a sample feed that scrolls by itself.
 * <ul>
 *   <li>{@link #customizer}: the Customize navbar page's preview, following the settings as
 *   they change, with a toolbar (light/dark, backdrop, pause, hold to compare) and presets.</li>
 *   <li>{@link #demo}: the clip behind a setting's "?" button. That one setting sweeps between
 *   low and high on its own while the bar acts out what shows it (a drag, taps, scrolling).
 *   Drawn live, so it costs no space.</li>
 * </ul>
 * Tap or drag along the bar to try the selection; drag the feed to scroll it.
 */
@SuppressLint("ViewConstructor")
final class NavbarPreview extends FrameLayout {
    private static final int TABS = 5;
    /** How long the "Switch after the glide" demo stops for, standing in for Instagram building a page. */
    private static final long PAGE_BUILD_MS = 130;
    private static final String[] BACKDROPS = {"Photos", "Text", "Colors"};

    // Kept across page rebuilds (a preset or a switch rebuilds the page).
    private static Boolean previewDark;
    private static int backdrop;
    private static boolean paused;

    private final float density;
    private final boolean appDark;
    private boolean dark;
    private final LinearLayout bar;
    private final Feed feed;
    private final LiquidGlassController controller;
    private final Demo demo;
    private TouchRouter router;
    private boolean comparing;
    private long lastUserTouch;
    /** The demo's mock screen around the bar (a header, a share sheet), or null. */
    private Scene scene;
    /** The garage's own choices, kept apart from the customize page's: theme, backdrop, feed speed. */
    private Boolean garageTheme;
    private int garageBackdrop = -1;
    private float feedSpeed = 1f;

    // region Factories

    /** The solid bar's customize page preview, with its toolbar. (The glass has the garage.) */
    static View solidCustomizer(Activity activity, Runnable refresh) {
        return customizer(activity);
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
                LiquidGlassNavBarPatch.SOLID.set(isSolid);
                refresh.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ui.dp(176), 1f);
            if (i > 0) lp.leftMargin = ui.dp(10);
            row.addView(card, lp);
        }
        column.addView(row);

        TextView note = new TextView(activity);
        note.setText(solid
                ? "A plain bar floating over the page. Nothing behind it is blurred or bent, so it's by far the "
                + "lightest on the phone. Recommended for older phones."
                : "Glass like iOS 26: what's behind the bar is blurred and bent at its edges, redrawn every frame. "
                + "It's the heaviest look; on an older phone, Solid runs much smoother.");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        note.setTextColor(new app.southstar21.extension.instagram.settings.Fluid.Palette(dark).sub);
        note.setLineSpacing(0, 1.15f);
        note.setPadding(ui.dp(16), ui.dp(10), ui.dp(16), 0);
        column.addView(note);
        if (!solid) column.addView(garageCard(activity, ui, refresh));
        return column;
    }

    /**
     * The way into the glass garage: the bar as it looks now on a small stage, and what the
     * garage does. The garage grows out of it.
     */
    private static View garageCard(Activity activity, Chrome ui, Runnable refresh) {
        app.southstar21.extension.instagram.settings.Fluid.Palette pal =
                app.southstar21.extension.instagram.settings.Fluid.Palette.of(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(app.southstar21.extension.instagram.settings.Fluid.card(activity, pal, 24));
        card.setClipToOutline(true);

        // The bar as it is now, live: the feed scrolls under it and it hops between tabs.
        Map<String, Integer> now = NavbarStyle.storedValues();
        now.put(LiquidGlassNavBarPatch.SOLID.key, 0);
        // It hops between tabs by itself: no buzz each time.
        now.put(LiquidGlassNavBarPatch.HAPTICS.key, 0);
        NavbarStyle look = NavbarStyle.withOverrides(now);
        NavbarPreview stage = new NavbarPreview(activity, null, () -> look);
        stage.carryIn();
        stage.garageTheme(true);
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
        float stageRadius = ui.dp(19);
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
        titleRow.addView(app.southstar21.extension.instagram.settings.Fluid.text(activity, "Glass garage", 17, pal.text,
                app.southstar21.extension.instagram.settings.Fluid.BOLD));
        TextView fresh = app.southstar21.extension.instagram.settings.Fluid.text(activity, "New", 11, pal.accent,
                app.southstar21.extension.instagram.settings.Fluid.BOLD);
        fresh.setBackground(app.southstar21.extension.instagram.settings.Fluid.pill((pal.accent & 0x00FFFFFF) | 0x1F000000));
        fresh.setPadding(ui.dp(8), ui.dp(3), ui.dp(8), ui.dp(3));
        LinearLayout.LayoutParams freshLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        freshLp.leftMargin = ui.dp(8);
        titleRow.addView(fresh, freshLp);
        labels.addView(titleRow);
        String preset = NavbarStyle.presetMatching(NavbarStyle.storedValues());
        String summary = (preset != null ? preset + ": blur " : "Blur ") + LiquidGlassNavBarPatch.BLUR_RADIUS.get()
                + ", refraction " + LiquidGlassNavBarPatch.REFRACTION.get()
                + ", edge colors " + LiquidGlassNavBarPatch.EDGE_COLORS.get();
        TextView sub = app.southstar21.extension.instagram.settings.Fluid.text(activity, summary, 13, pal.sub,
                Typeface.DEFAULT);
        sub.setLineSpacing(0, 1.15f);
        sub.setPadding(0, ui.dp(3), 0, 0);
        labels.addView(sub);
        foot.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.ImageView chevron = new android.widget.ImageView(activity);
        chevron.setImageDrawable(app.southstar21.extension.instagram.settings.PatchIcons.line("chev",
                pal.dark ? 0xFF5A5A64 : pal.off, density, 16, 2.4f));
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(ui.dp(16), ui.dp(16));
        chevronLp.leftMargin = ui.dp(10);
        foot.addView(chevron, chevronLp);
        card.addView(foot);

        card.setContentDescription("Glass garage. Tune the glass bar on a live preview. " + summary);
        android.view.animation.PathInterpolator settle = new android.view.animation.PathInterpolator(0.25f, 1f, 0.35f, 1f);
        card.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(120).setInterpolator(settle).start();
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

    private static View customizer(Activity activity) {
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
        pauseLp.setMargins(0, ui.dp(10), ui.dp(10), 0);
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
        themeLp.leftMargin = ui.dp(10);
        tools.addView(theme, themeLp);

        LinearLayout hold = new LinearLayout(activity);
        hold.setGravity(Gravity.CENTER_VERTICAL);
        hold.setBackground(ui.cardPill(pal));
        hold.setPadding(ui.dp(14), 0, ui.dp(14), 0);
        ImageView eye = new ImageView(activity);
        eye.setImageDrawable(Fluid.icon(activity, Fluid.Icon.EYE, pal.text, 16));
        hold.addView(eye, new LinearLayout.LayoutParams(ui.dp(16), ui.dp(16)));
        TextView holdText = Fluid.text(activity, "Default", 13, pal.text, Fluid.BOLD);
        holdText.setPadding(ui.dp(6), 0, 0, 0);
        hold.addView(holdText);
        hold.setContentDescription("Hold to see the default look");
        hold.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                preview.comparing = true;
                v.animate().scaleX(0.92f).scaleY(0.88f).setDuration(120).start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                preview.comparing = false;
                v.animate().scaleX(1f).scaleY(1f).setDuration(260)
                        .setInterpolator(new android.view.animation.PathInterpolator(0.25f, 1f, 0.35f, 1f)).start();
            }
            return true;
        });
        LinearLayout.LayoutParams holdLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ui.dp(42));
        holdLp.leftMargin = ui.dp(10);
        tools.addView(hold, holdLp);
        column.addView(tools);
        return column;
    }

    /** The looping demo of one setting, for its "?" button. */
    static View demo(Activity activity, Setting setting) {
        // No demo of their own: the explanation says it all.
        if (setting == LiquidGlassNavBarPatch.REELS_FULL_SCREEN
                || setting == LiquidGlassNavBarPatch.WHITE_HEADER_TITLE
                || setting == LiquidGlassNavBarPatch.SOLID_REELS) {
            return null;
        }
        return new NavbarPreview(activity, setting, null);
    }

    /** What the Glass studio shows on one of its previews, read whenever it draws again. */
    interface Studio {
        /** The part's glass is on. */
        boolean on();

        /** Header: the glass circles behind its buttons. */
        boolean buttons();

        /** Reels: the bar turns to clearer glass. */
        boolean clear();

        /** Header: the title turns white over the posts. */
        boolean whiteTitle();

        /** Reels: up behind the status bar. */
        boolean fullScreen();

        /** Share menu: glass buttons (Add to story and the rest). */
        boolean shareButtons();

        /** Comments: a glass text field. */
        boolean commentsField();
    }

    /** The Glass studio's preview of one part, still until {@link #studioChanged()}. */
    private Studio studio;
    private int studioFrames;

    /**
     * A preview for the Glass studio: the part ({@link GlassLook#HEADER} and so on) with the real
     * glass, as {@code studio} and the studio's draft say. It holds still and stops drawing once
     * settled, like a still; {@link #studioChanged()} draws it again.
     */
    static NavbarPreview studio(Activity activity, int part, Studio studio) {
        Setting setting = part == GlassLook.HEADER ? LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS
                : part == GlassLook.REELS ? LiquidGlassNavBarPatch.REELS_BLUR
                : part == GlassLook.SHARE ? LiquidGlassNavBarPatch.GLASS_SHARE_MENU
                : LiquidGlassNavBarPatch.GLASS_COMMENTS;
        NavbarPreview preview = new NavbarPreview(activity, setting, null, studio);
        // The header's preview: scrolled down a little, so a photo sits under the glass.
        if (part == GlassLook.HEADER) preview.feed.scroll = 200 * preview.density;
        preview.still();
        preview.studioFrames = STILL_FRAMES;
        return preview;
    }

    /** The studio's values changed: draw again until the glass has settled. */
    void studioChanged() {
        if (studio == null) return;
        studioFrames = STILL_FRAMES;
        restill();
        feed.invalidate();
        if (isAttachedToWindow()) postTicker();
    }

    /** The glass garage's stage: the bar drawn from {@code source}, the garage's draft. */
    static NavbarPreview garage(Activity activity, NavbarStyle.Source source) {
        NavbarPreview preview = new NavbarPreview(activity, null, source);
        preview.carryIn();
        return preview;
    }

    /**
     * A second stage that shows {@code source} on the same moment as {@code leader}: its feed
     * stands where the leader's is, and the theme, backdrop, tab, glide and feed speed set on the
     * leader carry over. The garage lays it over its stage, left of the compare line, so both
     * looks show live side by side. Touches reach it only if its holder hands them on.
     */
    static NavbarPreview twinOf(Activity activity, NavbarPreview leader, NavbarStyle.Source source) {
        NavbarPreview twin = new NavbarPreview(activity, null, source);
        twin.leader = leader;
        leader.twin = twin;
        twin.garageTheme = leader.garageTheme;
        twin.applyTheme();
        twin.garageBackdrop = leader.garageBackdrop;
        twin.feedSpeed = leader.feedSpeed;
        twin.feed.scroll = leader.feed.scroll;
        int tab = leader.selectedIndex();
        for (int i = 0; i < twin.bar.getChildCount(); i++) {
            twin.bar.getChildAt(i).setSelected(i == tab);
            // Taps reach both stages: one click sound.
            twin.bar.getChildAt(i).setSoundEffectsEnabled(false);
        }
        return twin;
    }

    /** The stage this one keeps in step with ({@link #twinOf}), and the one keeping in step with this. */
    private NavbarPreview leader, twin;

    /** A stage on its own, e.g. a build in a list: like the garage's, without its handed-over tab. */
    static NavbarPreview standalone(Activity activity, NavbarStyle.Source source) {
        return new NavbarPreview(activity, null, source);
    }

    /**
     * The tab and the feed's place handed from one stage to the next: from the garage card to
     * the garage as it opens, and back to the card as it closes, so the one growing out of or
     * shrinking into the other shows the same thing and nothing jumps.
     */
    private static int carryTab = -1;
    private static float carryScroll = Float.NaN;

    void carryOut() {
        carryTab = selectedIndex();
        carryScroll = feed.scroll;
    }

    /** Takes the handed over tab and feed place, if any. Before the stage is on screen. */
    private void carryIn() {
        if (carryTab >= 0 && carryTab < bar.getChildCount()) {
            for (int i = 0; i < bar.getChildCount(); i++) bar.getChildAt(i).setSelected(i == carryTab);
        }
        if (!Float.isNaN(carryScroll)) feed.scroll = carryScroll;
        carryTab = -1;
        carryScroll = Float.NaN;
    }

    // endregion

    // region Garage

    void garageTheme(boolean dark) {
        if (twin != null) twin.garageTheme(dark);
        garageTheme = dark;
        applyTheme();
        restill();
    }

    boolean isDark() {
        return dark;
    }

    /** A poster's gradient, for {@link #garagePoster}. */
    private int posterPalette;

    /**
     * A poster behind the bar (5): one gradient with a sun and stripes, as tall as the stage, for
     * a theme's picture in a list. {@code palette} picks the gradient.
     */
    void garagePoster(int palette) {
        posterPalette = palette;
        garageBackdrop(5);
        feed.invalidate();
    }

    /** 0 photos, 1 text, 2 colors, 4 a grid (straight lines show where glass bends them), 5 a poster. */
    void garageBackdrop(int kind) {
        if (twin != null) twin.garageBackdrop(kind);
        if (kind == garageBackdrop) return;
        // From one backdrop to another (the grid for a close-up, back to photos): a cross-fade.
        if (garageBackdrop >= 0 && isAttachedToWindow()) {
            fadeFrom = garageBackdrop;
            fadeStart = System.nanoTime();
        }
        garageBackdrop = kind;
        restill();
        feed.invalidate();
    }

    private static final long BACKDROP_FADE_NS = 260_000_000L;
    private int fadeFrom = -1;
    private long fadeStart;

    /** How fast the feed scrolls by itself: 1 normally, faster for a test drive. */
    void feedSpeed(float speed) {
        if (twin != null) twin.feedSpeed(speed);
        feedSpeed = speed;
    }

    /** Frames a still preview draws before it stops (for the glass to settle); -1 for a live one. */
    private static final int STILL_FRAMES = 6;
    private int stillFrames = -1;

    /**
     * Makes this a still: the feed stands, and once the glass has settled it stops drawing, so
     * a page can show many of them, e.g. the garage's saved builds.
     */
    void still() {
        feedSpeed = 0f;
        stillFrames = STILL_FRAMES;
        // A still is a picture of a bar: its glint doesn't follow the phone.
        controller.lens().setTiltStill(true);
    }

    private float heldSpeed = Float.NaN;

    /**
     * Holds a live preview still while its page is on its way out, so it doesn't draw its glass
     * every frame of the slide; {@link #letGo} starts it again (the page stayed after all).
     */
    void hold() {
        if (twin != null) twin.hold();
        if (stillFrames >= 0 || demo != null || garageGlide) return;
        heldSpeed = feedSpeed;
        still();
    }

    void letGo() {
        if (twin != null) twin.letGo();
        if (Float.isNaN(heldSpeed)) return;
        feedSpeed = heldSpeed;
        heldSpeed = Float.NaN;
        stillFrames = -1;
        controller.lens().setTiltStill(false);
        // Out of sight it stays paused; it goes on once it can be seen (see keepGoing).
        if (!unseen) controller.freeze(false);
        feed.invalidate();
    }

    // region Out of sight

    /**
     * Paused because nobody can see it: scrolled out of its page, its page put away or covered
     * by another window of ours. A live stage draws its glass every frame, so it stops until it
     * can be seen again (see {@link #keepGoing}).
     */
    private boolean unseen;
    /** How many windows of ours cover this stage's window (see {@link #cover}). */
    private int covers;
    private long unseenSince;
    private final android.graphics.Rect seenRect = new android.graphics.Rect();
    private android.view.ViewTreeObserver watchedTree;
    /** While paused: each frame its window draws (a scroll, a page sliding), whether it shows again. */
    private final android.view.ViewTreeObserver.OnPreDrawListener seenWatch = () -> {
        if (unseen && canBeSeen()) wake();
        return true;
    };

    /** Every stage on a window, for {@link #cover}. */
    private static final java.util.Set<NavbarPreview> ON_WINDOW =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /**
     * A full screen window of ours ({@code over}: the garage, the studio) now covers the windows
     * under it: their stages pause until {@link #uncover}. Returns what to pass to it.
     */
    static Object cover(View over) {
        View top = over.getRootView();
        java.util.List<NavbarPreview> under = new java.util.ArrayList<>();
        for (NavbarPreview p : ON_WINDOW) {
            if (p.getRootView() == top) continue;
            p.covers++;
            under.add(p);
        }
        return under;
    }

    /**
     * A sheet of ours ({@code card}, on a window of its own) now hides the stages under it that
     * it covers completely: they pause until {@link #uncover}. Returns what to pass to it.
     */
    static Object coverUnder(View card) {
        View top = card.getRootView();
        int[] at = new int[2];
        card.getLocationOnScreen(at);
        android.graphics.Rect over = new android.graphics.Rect(at[0], at[1], at[0] + card.getWidth(), at[1] + card.getHeight());
        android.graphics.Rect seen = new android.graphics.Rect();
        java.util.List<NavbarPreview> under = new java.util.ArrayList<>();
        for (NavbarPreview p : ON_WINDOW) {
            if (p.getRootView() == top || !p.isAttachedToWindow() || !p.getGlobalVisibleRect(seen)) continue;
            // The visible part, from the window onto the screen.
            p.getRootView().getLocationOnScreen(at);
            seen.offset(at[0], at[1]);
            if (!over.contains(seen)) continue;
            p.covers++;
            under.add(p);
        }
        return under;
    }

    /** The cover {@link #cover} returned has gone (or is about to): the stages under it go on. */
    @SuppressWarnings("unchecked")
    static void uncover(Object covered) {
        if (!(covered instanceof java.util.List)) return;
        for (NavbarPreview p : (java.util.List<NavbarPreview>) covered) {
            if (p.covers > 0) p.covers--;
            if (p.covers == 0 && p.unseen && p.canBeSeen()) p.wake();
        }
    }

    private boolean canBeSeen() {
        return covers == 0 && isAttachedToWindow() && getWindowVisibility() == VISIBLE && isShown()
                && getGlobalVisibleRect(seenRect);
    }

    /**
     * Where a live stage would ask for its next frame: whether to, or, out of sight, pauses it
     * (its glass too) until it can be seen again.
     */
    private boolean keepGoing() {
        if (canBeSeen()) {
            if (unseen) wake();
            return true;
        }
        if (!unseen) {
            unseen = true;
            unseenSince = System.nanoTime();
            controller.freeze(true);
            watch();
        }
        return false;
    }

    /** Can be seen again: goes on from where it stopped. */
    private void wake() {
        unseen = false;
        unwatch();
        // A demo picks up where it was, not where its clock ran on to meanwhile.
        if (demo != null && studio == null) demo.start += System.nanoTime() - unseenSince;
        if (stillFrames != 0) controller.freeze(false);
        feed.invalidate();
        if (isAttachedToWindow() && (demo != null || garageGlide)) postTicker();
    }

    private void watch() {
        android.view.ViewTreeObserver tree = getViewTreeObserver();
        if (tree == watchedTree) return;
        unwatch();
        if (!tree.isAlive()) return;
        tree.addOnPreDrawListener(seenWatch);
        watchedTree = tree;
    }

    private void unwatch() {
        if (watchedTree != null && watchedTree.isAlive()) watchedTree.removeOnPreDrawListener(seenWatch);
        watchedTree = null;
    }

    // endregion

    /** A still with something new to show draws again until it has settled. */
    private void restill() {
        if (stillFrames < 0) return;
        stillFrames = STILL_FRAMES;
        controller.freeze(false);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        // Resized: a still draws again until the glass has settled at the new size.
        if (stillFrames >= 0) {
            restill();
            feed.invalidate();
        }
    }

    private static final long GLIDE_MS = 2600;
    private boolean garageGlide;
    private long glideStart, glideCycle;
    private int glideStep;
    private float glideX = Float.NaN;

    /**
     * Acts out a press and a glide along the bar, over and over, for settings that only show
     * while a tab is pressed or dragged. Pauses while the preview itself is touched.
     */
    void garageGlide(boolean on) {
        if (twin != null) twin.garageGlide(on);
        if (garageGlide == on) return;
        garageGlide = on;
        if (on) {
            // A twin glides on the very same beat as its leader.
            glideStart = leader != null && leader.garageGlide ? leader.glideStart : System.nanoTime();
            glideCycle = -1;
            glideStep = 0;
            if (isAttachedToWindow()) postTicker();
        } else if (glideStep == 1 && !Float.isNaN(glideX) && router != null) {
            controller.lens().endDrag(glideX);
            glideStep = 2;
        }
    }

    private void glideTick() {
        if (router == null) return;
        if (lastUserTouch != 0 && System.nanoTime() - lastUserTouch < 2_500_000_000L) return;
        LiquidGlassLens lens = controller.lens();
        long ms = (System.nanoTime() - glideStart) / 1_000_000L;
        long c = ms / GLIDE_MS, t = ms % GLIDE_MS;
        if (c != glideCycle) {
            glideCycle = c;
            glideStep = 0;
        }
        int from = c % 2 == 0 ? 1 : 3, to = c % 2 == 0 ? 3 : 1;
        float x0 = lens.tabCenterX(from), x1 = lens.tabCenterX(to);
        if (Float.isNaN(x0) || Float.isNaN(x1)) return;
        // Pressed for a moment, a glide, a moment held at the end, then let go.
        if (glideStep == 0 && t >= 250) {
            glideStep = 1;
            glideX = x0;
            lens.beginPress(x0);
        } else if (glideStep == 1 && t >= 700 && t < 1700) {
            float f = (t - 700) / 1000f;
            f = f * f * (3 - 2 * f);
            glideX = x0 + (x1 - x0) * f;
            lens.dragTo(glideX);
        } else if (glideStep == 1 && t >= 2150) {
            glideStep = 2;
            lens.endDrag(x1);
        }
    }

    int selectedTab() {
        return selectedIndex();
    }

    private Runnable onSelectionChange;

    /** Runs {@code r} whenever another tab gets selected, by a tap or {@link #selectTab}. */
    void onSelectionChange(Runnable r) {
        onSelectionChange = r;
    }

    /** Selects tab {@code index}, as a tap on it would. */
    void selectTab(int index) {
        if (twin != null) twin.selectTab(index);
        if (index >= 0 && index < bar.getChildCount()) select(bar.getChildAt(index));
    }

    // endregion

    private NavbarPreview(Activity activity, Setting demoSetting, NavbarStyle.Source custom) {
        this(activity, demoSetting, custom, null);
    }

    private NavbarPreview(Activity activity, Setting demoSetting, NavbarStyle.Source custom, Studio studio) {
        super(activity);
        this.studio = studio;
        density = getResources().getDisplayMetrics().density;
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        appDark = mode == Configuration.UI_MODE_NIGHT_YES;
        demo = demoSetting != null ? new Demo(demoSetting) : null;
        dark = themeDark();

        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 20 * density);
            }
        });

        feed = new Feed();
        addView(feed, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // Header demos sit between the feed and the bar, like Instagram's header.
        if (demo != null && (demo.setting == LiquidGlassNavBarPatch.HEADER_BLUR
                || demo.setting == LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS)) {
            scene = new HeaderScene(activity, demo.setting == LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS);
        }

        bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < TABS; i++) {
            FrameLayout tab = new FrameLayout(activity);
            tab.addView(new TabIcon(i), new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
            tab.setOnClickListener(this::select);
            tab.setContentDescription(new String[]{"Home", "Reels", "Messages", "Search", "Profile"}[i]);
            bar.addView(tab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        bar.getChildAt(0).setSelected(true);
        // Instagram's bar is 48dp; the controller grows it to the chosen height.
        addView(bar, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48), Gravity.BOTTOM));

        NavbarStyle.Source source = demo != null ? demo::style : custom != null ? custom
                : () -> comparing ? NavbarStyle.defaults() : NavbarStyle.get();
        controller = new LiquidGlassController(bar, null, true, source);
        // The share sheet and the comments cover the bar, like Instagram's.
        if (demo != null && (demo.setting == LiquidGlassNavBarPatch.GLASS_SHARE_MENU
                || demo.setting == LiquidGlassNavBarPatch.GLASS_COMMENTS)) {
            scene = new ShareScene(activity, demo.setting == LiquidGlassNavBarPatch.GLASS_COMMENTS);
        }
        // Above a share sheet, and over a scene's header, moved down out of its way.
        if (demo != null) demo.caption.setTranslationZ(dp(32));
        if (demo != null && studio == null) addView(demo.caption, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                (scene instanceof HeaderScene ? Gravity.CENTER_VERTICAL : Gravity.TOP) | Gravity.START));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (router == null) {
            controller.install(true);
            router = new TouchRouter(super::dispatchTouchEvent, controller.lens());
            applyTheme();
        }
        ON_WINDOW.add(this);
        if (unseen) {
            // Put on a window again: see from its first frame whether it can be seen. A demo
            // picks up where it was, as in wake().
            unseen = false;
            if (demo != null && studio == null) demo.start += System.nanoTime() - unseenSince;
            if (stillFrames != 0) controller.freeze(false);
            feed.invalidate();
        }
        if (demo != null || garageGlide) postTicker();
        // A settled still put back on a page (one built again from the same views) only draws
        // once, with what it showed: settling it again would draw the glass of every still on
        // the page for several frames at once, right as the page slides back in.
        if (stillFrames != 0) restill();
    }

    private boolean tickerPosted;

    private void postTicker() {
        if (tickerPosted) return;
        tickerPosted = true;
        android.view.Choreographer.getInstance().postFrameCallback(ticker);
    }

    @Override
    protected void onDetachedFromWindow() {
        android.view.Choreographer.getInstance().removeFrameCallback(ticker);
        tickerPosted = false;
        ON_WINDOW.remove(this);
        unwatch();
        super.onDetachedFromWindow();
    }

    /**
     * Moves the demo on once a frame, before drawing. Not from the feed's drawing: the glass and
     * the blurs draw the feed again to record it, which would run the demo several times a frame.
     */
    private final android.view.Choreographer.FrameCallback ticker = new android.view.Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            if (!isAttachedToWindow() || (demo == null && !garageGlide) || unseen) {
                tickerPosted = false;
                return;
            }
            if (demo != null) demo.tick();
            else glideTick();
            // A studio preview only moves on while it settles after a change.
            if (studio != null && --studioFrames <= 0) {
                tickerPosted = false;
                return;
            }
            android.view.Choreographer.getInstance().postFrameCallback(this);
        }
    };

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        lastUserTouch = System.nanoTime();
        // Like on Instagram: taps go to the tabs, a drag along the bar glides the selection.
        boolean handled = router != null ? router.dispatchTouchEvent(event) : super.dispatchTouchEvent(event);
        // A press on the lens is the lens's until the finger lifts: a page scrolling under it (a
        // theme's page) would otherwise take the drag as soon as the finger drifts up or down,
        // and the lens would snap back.
        if (router != null && event.getActionMasked() == MotionEvent.ACTION_DOWN && controller.lens().claimedDown
                && getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return handled;
    }

    private boolean themeDark() {
        if (demo != null && demo.forcedDark != null) return demo.forcedDark;
        if (garageTheme != null) return garageTheme;
        return previewDark != null ? previewDark : appDark;
    }

    private void applyTheme() {
        dark = themeDark();
        boolean forced = (demo != null && demo.forcedDark != null) || previewDark != null || garageTheme != null;
        controller.forceDark(forced ? dark : null);
        feed.invalidate();
        for (int i = 0; i < bar.getChildCount(); i++) ((ViewGroup) bar.getChildAt(i)).getChildAt(0).invalidate();
    }

    private void select(View tab) {
        if (demo != null && demo.act == Act.TAP_SWITCH && !tab.isSelected()) {
            // Like Instagram building the page that was tapped: the app stops for a moment, and
            // a new page shows.
            SystemClock.sleep(PAGE_BUILD_MS);
            feed.newPage();
        }
        boolean changed = !tab.isSelected();
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            child.setSelected(child == tab);
            ((ViewGroup) child).getChildAt(0).invalidate();
        }
        if (changed && onSelectionChange != null) onSelectionChange.run();
    }

    private int selectedIndex() {
        for (int i = 0; i < bar.getChildCount(); i++) if (bar.getChildAt(i).isSelected()) return i;
        return 0;
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    // region Demo

    /** What a demo acts out so its setting shows. */
    private enum Act { NONE, DRAG, TAPS, SCROLL, TAP_SWITCH }

    /** Settings only the liquid glass bar has: their demos show it whatever the chosen style. */
    private static final java.util.Set<Setting> LIQUID_ONLY = new java.util.HashSet<>(java.util.Arrays.asList(
            LiquidGlassNavBarPatch.BLUR_RADIUS, LiquidGlassNavBarPatch.REFRACTION, NavbarStyle.OPACITY,
            NavbarStyle.VIBRANCY, NavbarStyle.EDGE_CLARITY, NavbarStyle.GLARE, LiquidGlassNavBarPatch.TILT_LIGHT,
            LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE, LiquidGlassNavBarPatch.GLASSY_PILL,
            LiquidGlassNavBarPatch.GLASS_WHILE_DRAGGING, LiquidGlassNavBarPatch.EDGE_COLORS, NavbarStyle.DROP_SIZE,
            LiquidGlassNavBarPatch.BLUR_VIDEOS, LiquidGlassNavBarPatch.REELS_BLUR,
            LiquidGlassNavBarPatch.REELS_CLEAR_GLASS));

    /**
     * Sweeps one setting between low and high while the bar acts out what shows it. The values
     * only live here: the stored settings and Instagram's bar are untouched.
     */
    private final class Demo {
        private static final long SWEEP_MS = 5000;
        private static final long ACT_MS = 2800;

        final Setting setting;
        final Caption caption = new Caption();
        /** Light or dark for settings that only show in one, else null. */
        final Boolean forcedDark;
        final Act act;
        /** Tilt light: the glint follows a tilt that sweeps by itself. */
        private final boolean tilt;
        /** Blur videos: the feed is a playing video, which the bar can't see with the setting off. */
        final boolean video;
        /** Content behind bar: off, the page stops at the top of the bar. */
        final boolean extend;
        /** Reels: reels page up under the bar (see Feed#drawReels). */
        final boolean reels;
        private int lastTilt;
        private int tapTarget;
        private final int low, high;
        private final Map<String, Integer> fixed = new HashMap<>();
        /** When the demo started, moved on by the time it was out of sight (see wake). */
        long start = System.nanoTime();
        private int lastValue = Integer.MIN_VALUE;
        private NavbarStyle style;
        private long cycle = -1;
        private int step;

        Demo(Setting setting) {
            this.setting = setting;
            String key = setting.key;
            Act a = Act.NONE;
            Boolean theme = null;
            // Haptics would buzz on every demo drag; only its own demo feels them.
            fixed.put(LiquidGlassNavBarPatch.HAPTICS.key, 0);
            // The bar in the style chosen, unless the setting only exists on the glass.
            fixed.put(LiquidGlassNavBarPatch.SOLID.key,
                    !LIQUID_ONLY.contains(setting) && LiquidGlassNavBarPatch.SOLID.get() ? 1 : 0);
            tilt = setting == LiquidGlassNavBarPatch.TILT_LIGHT;
            video = setting == LiquidGlassNavBarPatch.BLUR_VIDEOS;
            extend = setting == LiquidGlassNavBarPatch.EXTEND_CONTENT;
            reels = setting == LiquidGlassNavBarPatch.REELS_BLUR || setting == LiquidGlassNavBarPatch.REELS_CLEAR_GLASS;
            if (setting == NavbarStyle.DROP_SIZE || setting == LiquidGlassNavBarPatch.EDGE_COLORS) {
                a = Act.DRAG;
                fixed.put(LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE.key, 1);
            } else if (setting == LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE || setting == LiquidGlassNavBarPatch.HAPTICS) {
                a = Act.DRAG;
            } else if (setting == LiquidGlassNavBarPatch.GLASS_WHILE_DRAGGING) {
                a = Act.DRAG;
                fixed.put(LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE.key, 0);
            } else if (setting == NavbarStyle.SELECTION_SHADE || setting == NavbarStyle.SELECTION_WIDTH
                    || setting == NavbarStyle.SELECTION_INSET || setting == LiquidGlassNavBarPatch.GLASSY_PILL) {
                a = Act.TAPS;
            } else if (setting == NavbarStyle.SHRUNK_SIZE || setting == LiquidGlassNavBarPatch.SHRINK_ON_SCROLL) {
                a = Act.SCROLL;
                fixed.put(LiquidGlassNavBarPatch.SHRINK_ON_SCROLL.key, 1);
            } else if (setting == LiquidGlassNavBarPatch.SWITCH_AFTER_GLIDE) {
                a = Act.TAP_SWITCH;
            }
            if (setting == NavbarStyle.GLARE) theme = false;
            // Reels is always dark.
            if (reels) theme = true;
            if (setting == NavbarStyle.EDGE_CLARITY) theme = true;
            // The glint is white light: on a dark bar it shows.
            if (setting == LiquidGlassNavBarPatch.TILT_LIGHT) theme = true;
            act = a;
            forcedDark = theme;
            int[] range = NavbarStyle.demoRange(setting);
            low = range[0];
            high = range[1];
        }

        /**
         * The style for this frame, with the demo's value. Only reads: the bar calls this from
         * inside the lens, so acting from here would call back into the lens without end.
         */
        NavbarStyle style() {
            long ms = (System.nanoTime() - start) / 1_000_000L;
            int value = valueAt(ms);
            // A slow tilt back and forth, in steps of 0.02 radians.
            int tiltNow = tilt ? Math.round((float) Math.sin(ms / 1000.0 * 1.4) * 60) * 20 : 0;
            if (value != lastValue || tiltNow != lastTilt || style == null) {
                lastValue = value;
                lastTilt = tiltNow;
                Map<String, Integer> overrides = new HashMap<>(fixed);
                overrides.put(setting.key, value);
                if (tilt) overrides.put(NavbarStyle.DEMO_TILT, tiltNow);
                if (video) overrides.put(NavbarStyle.DEMO_VIDEO_HOLE, value == 0 ? 1 : 0);
                style = NavbarStyle.withOverrides(overrides);
                caption.invalidate();
            }
            return style;
        }

        /** Once a frame, before drawing: moves the scene on and acts out the demo's gesture. */
        void tick() {
            if (acting) return;
            acting = true;
            try {
                long ms = (System.nanoTime() - start) / 1_000_000L;
                // The studio's sheets stay up, held where the demo pauses them.
                if (scene != null) scene.update(studio != null ? 1200 : ms % ACT_MS, valueAt(ms) != 0);
                if (reels) controller.forceOverMedia(clearGlass(ms));
                perform(ms);
            } finally {
                acting = false;
            }
        }

        private boolean acting;

        /** Reels: the frosted strip shows (always, in the clear glass demo). */
        boolean reelsStrip(long ms) {
            if (studio != null) return studio.on();
            return setting == LiquidGlassNavBarPatch.REELS_CLEAR_GLASS || valueAt(ms) != 0;
        }

        /** Reels: the bar is clearer glass, as Instagram's would be with these settings. */
        private boolean clearGlass(long ms) {
            if (studio != null) return studio.on() && studio.clear();
            if (setting == LiquidGlassNavBarPatch.REELS_CLEAR_GLASS) return valueAt(ms) != 0;
            return valueAt(ms) != 0 && LiquidGlassNavBarPatch.REELS_CLEAR_GLASS.get();
        }

        long elapsedMs() {
            // The studio's reel holds still.
            if (studio != null) return 0;
            return (System.nanoTime() - start) / 1_000_000L;
        }

        private int valueAt(long ms) {
            if (studio != null) return studio.on() ? 1 : 0;
            if (setting instanceof BooleanSetting) {
                return (int) ((ms / ACT_MS) % 2);
            }
            if (setting instanceof ChoiceSetting) {
                return (int) ((ms / 1200) % ((ChoiceSetting) setting).labels.length);
            }
            if (act != Act.NONE) {
                // Low, middle, high, one per act, so each look holds still while it's shown.
                int phase = (int) ((ms / ACT_MS) % 4);
                float f = phase == 0 ? 0f : phase == 1 || phase == 3 ? 0.5f : 1f;
                return Math.round(low + (high - low) * f);
            }
            float t = (ms % SWEEP_MS) / (float) SWEEP_MS;
            float wave = 0.5f - 0.5f * (float) Math.cos(t * 2 * Math.PI);
            return Math.round(low + (high - low) * wave);
        }

        /** Acts out the demo's gesture; waits while you touch the preview yourself. */
        private void perform(long ms) {
            if (act == Act.NONE || router == null) return;
            if (System.nanoTime() - lastUserTouch < 2_500_000_000L && lastUserTouch != 0) return;
            LiquidGlassLens lens = controller.lens();
            long c = ms / ACT_MS;
            long t = ms % ACT_MS;
            if (c != cycle) {
                cycle = c;
                step = 0;
            }
            switch (act) {
                case DRAG: {
                    // Press one tab, glide to another and let go; back again next time.
                    int from = c % 2 == 0 ? 0 : 3, to = c % 2 == 0 ? 3 : 0;
                    float x0 = lens.tabCenterX(from), x1 = lens.tabCenterX(to);
                    if (Float.isNaN(x0) || Float.isNaN(x1)) return;
                    if (step == 0 && t >= 300) {
                        step = 1;
                        lens.beginPress(x0);
                    } else if (step == 1 && t >= 500 && t < 1500) {
                        float f = (t - 500) / 1000f;
                        f = f * f * (3 - 2 * f);
                        lens.dragTo(x0 + (x1 - x0) * f);
                    } else if (step == 1 && t >= 1500) {
                        step = 2;
                        lens.endDrag(x1);
                    }
                    break;
                }
                case TAPS:
                    if (step == 0) {
                        step = 1;
                        bar.getChildAt((selectedIndex() + 1) % TABS).performClick();
                    }
                    break;
                case TAP_SWITCH: {
                    // A quick tap on the next tab, as a finger would: down, then up 90ms later.
                    if (step == 0 && t >= 300) {
                        step = 1;
                        tapTarget = (selectedIndex() + 1) % 4;
                        float x = lens.tabCenterX(tapTarget);
                        if (Float.isNaN(x)) return;
                        lens.beginPress(x);
                    } else if (step == 1 && t >= 390) {
                        step = 2;
                        if (!lens.deferTapOnOtherTab()) {
                            lens.release();
                            bar.getChildAt(tapTarget).performClick();
                        }
                    }
                    break;
                }
                case SCROLL:
                    if (step == 0 && t < ACT_MS / 2) {
                        step = 1;
                        lens.onContentScroll(-1f);
                    } else if (step == 1 && t >= ACT_MS / 2) {
                        step = 2;
                        lens.onContentScroll(1f);
                    }
                    break;
                default:
                    break;
            }
        }

        String valueText() {
            int v = lastValue == Integer.MIN_VALUE ? low : lastValue;
            if (setting instanceof BooleanSetting) return v != 0 ? "On" : "Off";
            if (setting instanceof ChoiceSetting) return ((ChoiceSetting) setting).labels[v];
            IntSetting s = (IntSetting) setting;
            if (s.unit == null) return String.valueOf(v);
            return "%".equals(s.unit) ? v + "%" : v + " " + s.unit;
        }
    }

    /** The demo's caption: the setting's name and its value right now. */
    private final class Caption extends View {
        private final Paint pill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        Caption() {
            super(NavbarPreview.this.getContext());
            label.setTextSize(13 * density);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(dp(260), dp(44));
        }

        /** The value last drawn, and its caption and width: made again only when it changes. */
        private String shownValue, text;
        private float textW;

        @Override
        protected void onDraw(Canvas canvas) {
            String value = demo.valueText();
            if (!value.equals(shownValue)) {
                shownValue = value;
                text = demo.setting.title + "  " + value;
                textW = label.measureText(text);
            }
            float w = textW + 24 * density;
            rect.set(10 * density, 10 * density, 10 * density + w, 38 * density);
            pill.setColor(0xB3000000);
            canvas.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, pill);
            label.setColor(Color.WHITE);
            canvas.drawText(text, rect.left + 12 * density, rect.centerY() + 4.5f * density, label);
        }
    }

    // endregion

    // region Scenes

    /** A demo's mock screen around the bar, moved on once a frame. */
    private interface Scene {
        /** @param t ms into the demo's act; {@code on} the setting's value right now */
        void update(long t, boolean on);
    }

    /**
     * Home's top: a status bar and the "For you" header over the feed. With the header blur on,
     * the header is see-through and the real top blur fades the feed out under the status bar;
     * off, it's Instagram's solid header. With {@code buttons}, the blur stays on and the two
     * header buttons get the real glass circles, which come and go with the setting.
     */
    private final class HeaderScene implements Scene {
        private final EdgeBlurView blur;
        private final View header;
        private final int statusH = dp(24), rowH = dp(44);
        private boolean opaque;
        private final java.util.ArrayList<GlassButtonDrawable> circles = new java.util.ArrayList<>();
        private final View[] buttons = new View[2];
        private HeaderGlass group;
        private float reveal;
        private long lastStep;

        HeaderScene(Activity activity, boolean withButtons) {
            blur = new EdgeBlurView(activity, density, true);
            addView(blur, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, statusH + blur.extraTop, Gravity.TOP));
            header = new View(activity) {
                private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

                {
                    paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                }

                @Override
                protected void onDraw(Canvas canvas) {
                    int ink = dark ? Color.WHITE : 0xFF111111;
                    // Only its own area: the preview doesn't clip its children, so drawColor would fill all of it.
                    if (opaque) {
                        paint.setColor(dark ? 0xFF0B0F14 : Color.WHITE);
                        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
                    }
                    paint.setColor(ink);
                    paint.setTextSize(12 * density);
                    canvas.drawText("9:41", dp(16), statusH - dp(7), paint);
                    canvas.drawRoundRect(getWidth() - dp(40), statusH - dp(15), getWidth() - dp(16),
                            statusH - dp(7), dp(3), dp(3), paint);
                    paint.setTextSize(19 * density);
                    paint.setTextAlign(Paint.Align.CENTER);
                    // White title: white with a soft shadow, as Instagram's turns over the posts.
                    boolean white = studio != null && !opaque && studio.whiteTitle();
                    if (white) {
                        paint.setColor(Color.WHITE);
                        paint.setShadowLayer(4f * density, 0f, 0.5f * density, 0x59000000);
                    }
                    canvas.drawText("For you", getWidth() / 2f, statusH + rowH / 2f + dp(7), paint);
                    paint.clearShadowLayer();
                    paint.setColor(ink);
                    paint.setTextAlign(Paint.Align.LEFT);
                    if (group == null) drawIcons(canvas, paint, ink);
                }
            };
            addView(header, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, statusH + rowH, Gravity.TOP));
            if (!withButtons) return;
            group = new HeaderGlass(density, c -> feed.draw(c), circles);
            for (int i = 0; i < 2; i++) {
                final int which = i;
                View button = new View(activity) {
                    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

                    @Override
                    protected void onDraw(Canvas canvas) {
                        int ink = dark ? Color.WHITE : 0xFF111111;
                        canvas.save();
                        canvas.translate(getWidth() / 2f - dp(12), getHeight() / 2f - dp(12));
                        drawIcon(canvas, paint, ink, which);
                        canvas.restore();
                    }
                };
                GlassButtonDrawable circle = new GlassButtonDrawable(density, group);
                button.setBackground(circle);
                circles.add(circle);
                buttons[i] = button;
                LayoutParams lp = new LayoutParams(dp(44), dp(44), Gravity.TOP | (i == 0 ? Gravity.START : Gravity.END));
                lp.topMargin = statusH;
                lp.leftMargin = dp(8);
                lp.rightMargin = dp(8);
                addView(button, lp);
            }
        }

        /** The header's new post and heart icons, drawn by the header itself when there are no circles. */
        private void drawIcons(Canvas canvas, Paint paint, int ink) {
            for (int i = 0; i < 2; i++) {
                canvas.save();
                float cx = i == 0 ? dp(30) : getWidth() - dp(30);
                canvas.translate(cx - dp(12), statusH + rowH / 2f - dp(12));
                drawIcon(canvas, paint, ink, i);
                canvas.restore();
            }
        }

        /** A 24dp icon: a plus, or a heart. */
        private void drawIcon(Canvas canvas, Paint paint, int ink, int which) {
            paint.setColor(ink);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            float u = density;
            if (which == 0) {
                canvas.drawLine(12 * u, 4 * u, 12 * u, 20 * u, paint);
                canvas.drawLine(4 * u, 12 * u, 20 * u, 12 * u, paint);
            } else {
                Path heart = new Path();
                heart.moveTo(12 * u, 20 * u);
                heart.cubicTo(1 * u, 12 * u, 4 * u, 3 * u, 12 * u, 8 * u);
                heart.cubicTo(20 * u, 3 * u, 23 * u, 12 * u, 12 * u, 20 * u);
                canvas.drawPath(heart, paint);
            }
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void update(long t, boolean on) {
            boolean blurOn = studio != null ? on : group != null || on;
            opaque = !blurOn;
            blur.setVisibility(blurOn ? VISIBLE : GONE);
            if (blurOn && studio != null) {
                // Reach: the blur's tail follows the studio's draft.
                blur.syncLook();
                int height = statusH + blur.extraTop;
                ViewGroup.LayoutParams lp = blur.getLayoutParams();
                if (lp != null && lp.height != height) {
                    lp.height = height;
                    blur.setLayoutParams(lp);
                }
            }
            if (blurOn) {
                blur.setDark(dark);
                blur.setBackgroundColorBehind(dark ? 0xFF0B0F14 : Color.WHITE);
                blur.setExtent(-1);
                blur.invalidate();
            }
            header.invalidate();
            if (group == null) return;
            long now = System.nanoTime();
            float dt = lastStep == 0 ? 0f : Math.min(1f / 30f, (now - lastStep) / 1e9f);
            lastStep = now;
            // The circles fade in and out over a quarter second, like scrolling away from the top.
            if (studio != null) reveal = on && studio.buttons() ? 1f : 0f;
            else reveal = on ? Math.min(1f, reveal + dt * 4f) : Math.max(0f, reveal - dt * 4f);
            group.beginFrame(getWidth(), statusH + rowH + dp(24));
            for (int i = 0; i < buttons.length; i++) {
                View button = buttons[i];
                GlassButtonDrawable circle = circles.get(i);
                circle.setDark(dark);
                circle.setReveal(reveal);
                circle.setDiameter(dp(40));
                circle.setPlacement(button.getLeft() + button.getWidth() / 2f, button.getTop() + button.getHeight() / 2f);
                circle.step(dt);
                button.invalidate();
            }
        }
    }

    /**
     * The share menu (or the comments) rising over the feed and the bar, holding, and going down
     * again, once per act. On, it's the real frosted glass sheet; off, Instagram's plain one.
     */
    private final class ShareScene implements Scene {
        private final View dim;
        private final View sheet;
        private final ShareGlassDrawable glass;
        private final GradientDrawable plain = new GradientDrawable();
        private boolean glassy;

        ShareScene(Activity activity, boolean comments) {
            dim = new View(activity);
            dim.setBackgroundColor(0x59000000);
            dim.setAlpha(0f);
            addView(dim, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            sheet = new View(activity) {
                private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final RectF r = new RectF();

                @Override
                protected void onDraw(Canvas canvas) {
                    float w = getWidth(), h = getHeight(), u = density;
                    int ink = igInk(), sub = igSub();
                    // On glass the fields are lighter glass; on the plain sheet, grey.
                    int field = glassy ? (dark ? 0x2EFFFFFF : 0x66FFFFFF) : (dark ? 0xFF2C2C2E : 0xFFEFEFF2);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(dark ? 0x66FFFFFF : 0x33000000);
                    r.set(w / 2 - 18 * u, 8 * u, w / 2 + 18 * u, 12 * u);
                    canvas.drawRoundRect(r, 2 * u, 2 * u, paint);
                    if (comments) {
                        drawComments(canvas, w, h, u, ink, sub, field);
                        return;
                    }
                    // Search, then the people to send to, then what else it can do.
                    paint.setColor(field);
                    r.set(16 * u, 22 * u, w - 16 * u, 50 * u);
                    canvas.drawRoundRect(r, 10 * u, 10 * u, paint);
                    igIcon(canvas, IG_SEARCH, 26 * u, 28 * u, 16 * u, sub);
                    igWords(canvas, "Search", 48 * u, 41 * u, 13, sub, false);
                    float step = (w - 16 * u) / 4f;
                    float actionsTop = h - 62 * u;
                    int person = 0;
                    // Smaller faces on the short sheet of the demos, so a row of them fits.
                    float face = h < 250 * u ? 18 * u : 24 * u;
                    for (float rowTop = 58 * u; rowTop + face * 2 + 20 * u <= actionsTop - 2 * u; rowTop += face * 2 + 28 * u) {
                        for (int i = 0; i < 4; i++, person++) {
                            float cx = 8 * u + step * (i + 0.5f);
                            igAvatar(canvas, cx, rowTop + face, face, person);
                            String name = IG_USERS[person % IG_USERS.length];
                            if (person >= IG_USERS.length) name = name.replace('.', '_') + "2";
                            igText.setTextAlign(Paint.Align.CENTER);
                            igWords(canvas, fit(name, step - 6 * u, 11), cx, rowTop + face * 2 + 14 * u, 11, ink, false);
                            igText.setTextAlign(Paint.Align.LEFT);
                        }
                    }
                    paint.setColor(dark ? 0x26FFFFFF : 0x1A000000);
                    canvas.drawRect(0, actionsTop - 4 * u, w, actionsTop - 4 * u + Math.max(1f, 0.5f * u), paint);
                    String[] labels = {"Add to story", "Copy link", "Share", "Download"};
                    int[] icons = {IG_ADD, IG_LINK, IG_SHARE, IG_DOWNLOAD};
                    for (int i = 0; i < 4; i++) {
                        float cx = 8 * u + step * (i + 0.5f);
                        // The action buttons: grey circles, glass ones on the glass sheet with Glass buttons on.
                        paint.setColor(glassy && studio != null && !studio.shareButtons() ? solidField() : field);
                        canvas.drawCircle(cx, actionsTop + 20 * u, 19 * u, paint);
                        igIcon(canvas, icons[i], cx - 10 * u, actionsTop + 10 * u, 20 * u, ink);
                        igText.setTextAlign(Paint.Align.CENTER);
                        igWords(canvas, fit(labels[i], step - 4 * u, 10), cx, actionsTop + 54 * u, 10, ink, false);
                        igText.setTextAlign(Paint.Align.LEFT);
                    }
                }

                /** Instagram's own grey for buttons and fields, where they aren't glass. */
                private int solidField() {
                    return dark ? 0xFF363638 : 0xFFEFEFF2;
                }

                /** Shortens {@code words} to fit {@code max} px at {@code sizeDp}. */
                private String fit(String words, float max, float sizeDp) {
                    igText.setTextSize(sizeDp * density);
                    if (igText.measureText(words) <= max) return words;
                    int n = igText.breakText(words, true, max - igText.measureText("..."), null);
                    return words.substring(0, Math.max(1, n)) + "...";
                }

                /** The title, comments with a heart each, and the field to type in. */
                private void drawComments(Canvas canvas, float w, float h, float u, int ink, int sub, int field) {
                    igText.setTextAlign(Paint.Align.CENTER);
                    igWords(canvas, "Comments", w / 2, 36 * u, 14, ink, true);
                    igText.setTextAlign(Paint.Align.LEFT);
                    String[] said = {"This view is unreal", "Saving this for my next trip",
                            "The colors here!", "Where is this?", "Need to go back"};
                    String[] when = {"2h", "1h", "48m", "20m", "5m"};
                    float fieldTop = h - 44 * u;
                    int i = 0;
                    for (float top = 52 * u; top + 44 * u <= fieldTop && i < said.length; top += 50 * u, i++) {
                        igAvatar(canvas, 30 * u, top + 16 * u, 15 * u, i + 1);
                        float x = igWords(canvas, IG_USERS[(i + 1) % IG_USERS.length], 54 * u, top + 10 * u, 12, ink, true);
                        igWords(canvas, "  " + when[i], x, top + 10 * u, 12, sub, false);
                        igWords(canvas, fit(said[i], w - 100 * u, 13), 54 * u, top + 27 * u, 13, ink, false);
                        igWords(canvas, "Reply", 54 * u, top + 42 * u, 11, sub, true);
                        igIcon(canvas, IG_HEART, w - 36 * u, top + 8 * u, 16 * u, sub);
                    }
                    // The field: a glass capsule on the glass sheet, a grey one on the plain sheet.
                    igAvatar(canvas, 30 * u, fieldTop + 18 * u, 14 * u, 4);
                    paint.setColor(glassy && studio != null && !studio.commentsField() ? solidField() : field);
                    r.set(52 * u, fieldTop + 4 * u, w - 16 * u, fieldTop + 32 * u);
                    canvas.drawRoundRect(r, 14 * u, 14 * u, paint);
                    igWords(canvas, fit("Add a comment for " + IG_USERS[0] + "...", w - 90 * u, 13),
                            66 * u, fieldTop + 23 * u, 13, sub, false);
                }
            };
            glass = new ShareGlassDrawable(sheet, density);
            if (comments) glass.setPart(GlassLook.COMMENTS);
            glass.setSkip(dim);
            float corner = ShareGlassDrawable.CORNER_DP * density;
            plain.setCornerRadii(new float[]{corner, corner, corner, corner, 0, 0, 0, 0});
            // Taller in the studio, about as tall as Instagram's own, where the sheet is the subject.
            addView(sheet, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(studio != null ? 300 : 180),
                    Gravity.BOTTOM));
            // The bar has elevation for its shadow, which would draw it over the sheet: lift the
            // dimmer and the sheet above it, without shadows of their own.
            for (View v : new View[]{dim, sheet}) {
                v.setOutlineProvider(null);
                v.setTranslationZ(dp(24));
            }
        }

        @Override
        public void update(long t, boolean on) {
            if (on != glassy || sheet.getBackground() == null) {
                glassy = on;
                plain.setColor(dark ? 0xFF262628 : Color.WHITE);
                sheet.setBackground(on ? glass : plain);
            }
            glass.setDark(dark);
            // Up over 0.4s, held, and down again in the last half second of the act.
            float up = Math.min(1f, Math.max(0f, (t - 200) / 400f));
            float down = Math.min(1f, Math.max(0f, (t - 2200) / 400f));
            float f = up * (1f - down);
            f = f * f * (3 - 2 * f);
            sheet.setTranslationY((1f - f) * sheet.getHeight());
            dim.setAlpha(f);
            sheet.invalidate();
        }
    }

    // endregion

    // region Instagram look

    /**
     * Pieces of Instagram's own screens for the Glass studio's previews, so the glass shows over
     * what it covers in the app: photos (drawn landscapes), avatars, the icons and the words.
     * The people and their words are made up.
     */
    static final int IG_HEART = 0, IG_COMMENT = 1, IG_SEND = 2, IG_SAVE = 3, IG_MORE = 4, IG_PLUS = 5,
            IG_LINK = 6, IG_SHARE = 7, IG_DOWNLOAD = 8, IG_MUSIC = 9, IG_CAMERA = 10, IG_SEARCH = 11, IG_ADD = 12;
    private static final String[] IG_USERS = {"maya.lens", "the.wanderer", "noor.cooks", "leo_rides", "sam.studio"};
    private static final String[] IG_PLACES = {"Lake Bled", "Algarve, Portugal", "Downtown", "The Dolomites"};
    private static final String[] IG_CAPTIONS = {"Golden hour never misses", "Salt water and slow mornings",
            "City lights after the rain", "Weekend somewhere green"};
    private static final int[][] IG_TONES = {{0xFFF4D3B5, 0xFFC08560}, {0xFFC9DAF0, 0xFF5D80B8},
            {0xFFF6C9D4, 0xFFC25D80}, {0xFFCDE8CF, 0xFF4F9A66}, {0xFFE6DAF6, 0xFF8664C4}};
    private final Paint igPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint igText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path igPath = new Path();
    private final RectF igRect = new RectF();

    private int igInk() {
        return dark ? Color.WHITE : 0xFF000000;
    }

    private int igSub() {
        return dark ? 0xFFA8A8A8 : 0xFF737373;
    }

    /** Text at {@code x, y} (baseline), returning where it ends. */
    private float igWords(Canvas c, String words, float x, float y, float sizeDp, int color, boolean bold) {
        igText.setTextSize(sizeDp * density);
        igText.setColor(color);
        igText.setTypeface(bold ? Typeface.create("sans-serif-medium", Typeface.BOLD) : Typeface.DEFAULT);
        c.drawText(words, x, y, igText);
        return x + igText.measureText(words);
    }

    /** Someone's round picture: a soft background and a head and shoulders. */
    private void igAvatar(Canvas c, float cx, float cy, float r, int seed) {
        int[] tone = IG_TONES[Math.floorMod(seed, IG_TONES.length)];
        int save = c.save();
        igPath.reset();
        igPath.addCircle(cx, cy, r, Path.Direction.CW);
        c.clipPath(igPath);
        igPaint.setShader(null);
        igPaint.setStyle(Paint.Style.FILL);
        igPaint.setColor(tone[0]);
        c.drawCircle(cx, cy, r, igPaint);
        igPaint.setColor(tone[1]);
        c.drawCircle(cx, cy - r * 0.16f, r * 0.38f, igPaint);
        igRect.set(cx - r * 0.78f, cy + r * 0.34f, cx + r * 0.78f, cy + r * 1.5f);
        c.drawOval(igRect, igPaint);
        c.restoreToCount(save);
    }

    /** The colorful ring of someone with a new story. */
    private void igStoryRing(Canvas c, float cx, float cy, float r, float width) {
        igPaint.setStyle(Paint.Style.STROKE);
        igPaint.setStrokeWidth(width);
        igPaint.setShader(new LinearGradient(cx - r, cy + r, cx + r, cy - r,
                new int[]{0xFFFEDA75, 0xFFFA7E1E, 0xFFD62976, 0xFF962FBF}, null, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r, igPaint);
        igPaint.setShader(null);
        igPaint.setStyle(Paint.Style.FILL);
    }

    /** One of Instagram's line icons, {@code size} wide with its top left at {@code x, y}. */
    private void igIcon(Canvas c, int kind, float x, float y, float size, int color) {
        int save = c.save();
        c.translate(x, y);
        float s = size / 24f;
        c.scale(s, s);
        Paint p = igPaint;
        p.setShader(null);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.9f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        Path path = igPath;
        path.reset();
        switch (kind) {
            case IG_HEART:
                path.moveTo(12f, 20.5f);
                path.cubicTo(1.5f, 13f, 3.5f, 3.5f, 12f, 8f);
                path.cubicTo(20.5f, 3.5f, 22.5f, 13f, 12f, 20.5f);
                c.drawPath(path, p);
                break;
            case IG_COMMENT:
                path.moveTo(20.6f, 15.9f);
                path.arcTo(new RectF(2.8f, 2.8f, 21.2f, 21.2f), 25f, -295f, false);
                path.lineTo(3.2f, 21f);
                path.close();
                c.drawPath(path, p);
                break;
            case IG_SEND:
                path.moveTo(21.5f, 2.5f);
                path.lineTo(2.5f, 9.5f);
                path.lineTo(10f, 13.5f);
                path.lineTo(13.8f, 21.2f);
                path.close();
                c.drawPath(path, p);
                c.drawLine(10f, 13.5f, 21.5f, 2.5f, p);
                break;
            case IG_SAVE:
                path.moveTo(5.5f, 3f);
                path.lineTo(18.5f, 3f);
                path.lineTo(18.5f, 21f);
                path.lineTo(12f, 15.5f);
                path.lineTo(5.5f, 21f);
                path.close();
                c.drawPath(path, p);
                break;
            case IG_MORE:
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 3; i++) c.drawCircle(5f + i * 7f, 12f, 1.7f, p);
                break;
            case IG_PLUS:
                c.drawLine(12f, 5f, 12f, 19f, p);
                c.drawLine(5f, 12f, 19f, 12f, p);
                break;
            case IG_ADD:
                c.drawCircle(12f, 12f, 9f, p);
                c.drawLine(12f, 7.5f, 12f, 16.5f, p);
                c.drawLine(7.5f, 12f, 16.5f, 12f, p);
                break;
            case IG_LINK:
                c.rotate(-45f, 12f, 12f);
                RectF a = new RectF(2.5f, 8.5f, 13f, 15.5f), b = new RectF(11f, 8.5f, 21.5f, 15.5f);
                c.drawRoundRect(a, 3.5f, 3.5f, p);
                c.drawRoundRect(b, 3.5f, 3.5f, p);
                break;
            case IG_SHARE:
                c.drawLine(12f, 3f, 12f, 15f, p);
                path.moveTo(7.5f, 7.5f);
                path.lineTo(12f, 3f);
                path.lineTo(16.5f, 7.5f);
                c.drawPath(path, p);
                path.reset();
                path.moveTo(6f, 11f);
                path.lineTo(4.5f, 11f);
                path.lineTo(4.5f, 21f);
                path.lineTo(19.5f, 21f);
                path.lineTo(19.5f, 11f);
                path.lineTo(18f, 11f);
                c.drawPath(path, p);
                break;
            case IG_DOWNLOAD:
                c.drawLine(12f, 3f, 12f, 15.5f, p);
                path.moveTo(7f, 11f);
                path.lineTo(12f, 16f);
                path.lineTo(17f, 11f);
                c.drawPath(path, p);
                c.drawLine(4.5f, 20.5f, 19.5f, 20.5f, p);
                break;
            case IG_MUSIC:
                path.moveTo(9f, 17.5f);
                path.lineTo(9f, 5.5f);
                path.lineTo(19f, 3.5f);
                path.lineTo(19f, 15.5f);
                c.drawPath(path, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(6.8f, 17.5f, 2.4f, p);
                c.drawCircle(16.8f, 15.5f, 2.4f, p);
                break;
            case IG_CAMERA:
                c.drawRoundRect(new RectF(2.5f, 6f, 21.5f, 20f), 4f, 4f, p);
                c.drawCircle(12f, 13f, 3.8f, p);
                c.drawLine(8.5f, 3.8f, 15.5f, 3.8f, p);
                break;
            default:
                c.drawCircle(10.5f, 10.5f, 6.8f, p);
                c.drawLine(15.6f, 15.6f, 20.5f, 20.5f, p);
                break;
        }
        p.setStyle(Paint.Style.FILL);
        c.restoreToCount(save);
    }

    /** A photo: one of four drawn landscapes, filling {@code w x h} at {@code left, top}. */
    private void igPhoto(Canvas c, float left, float top, float w, float h, int variant) {
        int save = c.save();
        c.clipRect(left, top, left + w, top + h);
        c.translate(left, top);
        Paint p = igPaint;
        p.setStyle(Paint.Style.FILL);
        switch (Math.floorMod(variant, 4)) {
            case 0: { // A sunset over mountains and a lake.
                float horizon = h * 0.62f;
                p.setShader(new LinearGradient(0, 0, 0, horizon, new int[]{0xFF2E3A6E, 0xFFE07A5F, 0xFFF6BD60},
                        new float[]{0f, 0.68f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, horizon, p);
                p.setShader(new RadialGradient(w * 0.56f, h * 0.36f, h * 0.3f, 0x88FFE7A8, 0x00FFE7A8,
                        Shader.TileMode.CLAMP));
                c.drawCircle(w * 0.56f, h * 0.36f, h * 0.3f, p);
                p.setShader(null);
                p.setColor(0xFFFFEBB8);
                c.drawCircle(w * 0.56f, h * 0.36f, h * 0.07f, p);
                ridge(c, w, horizon, new float[]{0, .44f, .12f, .36f, .25f, .48f, .4f, .3f, .55f, .42f, .7f, .34f, .85f, .46f, 1, .38f},
                        h, 0xFF7A5878);
                ridge(c, w, horizon, new float[]{0, .5f, .18f, .56f, .32f, .47f, .5f, .58f, .68f, .5f, .86f, .57f, 1, .52f},
                        h, 0xFF3E2F4D);
                p.setShader(new LinearGradient(0, horizon, 0, h, 0xFFB57461, 0xFF2A2440, Shader.TileMode.CLAMP));
                c.drawRect(0, horizon, w, h, p);
                p.setShader(null);
                p.setColor(0x55FFE3A0);
                for (int i = 0; i < 6; i++) {
                    float y = horizon + h * (0.03f + i * 0.05f), half = w * (0.12f - i * 0.016f);
                    c.drawRect(w * 0.56f - half, y, w * 0.56f + half, y + h * 0.012f, p);
                }
                break;
            }
            case 1: { // A beach on a clear day.
                p.setShader(new LinearGradient(0, 0, 0, h * 0.5f, 0xFF3F95DA, 0xFFC4E8F8, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h * 0.5f, p);
                p.setShader(null);
                p.setColor(0xCCFFFFFF);
                c.drawOval(new RectF(w * 0.08f, h * 0.12f, w * 0.38f, h * 0.2f), p);
                c.drawOval(new RectF(w * 0.2f, h * 0.08f, w * 0.44f, h * 0.17f), p);
                c.drawOval(new RectF(w * 0.62f, h * 0.22f, w * 0.9f, h * 0.29f), p);
                p.setShader(new LinearGradient(0, h * 0.5f, 0, h * 0.72f, 0xFF16679E, 0xFF35B2C2, Shader.TileMode.CLAMP));
                c.drawRect(0, h * 0.5f, w, h * 0.72f, p);
                p.setShader(new LinearGradient(0, h * 0.72f, 0, h, 0xFFF1DDB2, 0xFFD6B47E, Shader.TileMode.CLAMP));
                c.drawRect(0, h * 0.72f, w, h, p);
                p.setShader(null);
                p.setColor(0xE6FFFFFF);
                igPath.reset();
                igPath.moveTo(0, h * 0.72f);
                for (int i = 0; i <= 8; i++) {
                    igPath.quadTo(w * (i + 0.5f) / 8f, h * (i % 2 == 0 ? 0.75f : 0.735f), w * (i + 1) / 8f, h * 0.725f);
                }
                igPath.lineTo(w, h * 0.705f);
                igPath.lineTo(0, h * 0.705f);
                igPath.close();
                c.drawPath(igPath, p);
                break;
            }
            case 2: { // A city at dusk.
                p.setShader(new LinearGradient(0, 0, 0, h * 0.8f, new int[]{0xFF141A33, 0xFF5B3E7A, 0xFFE98A6B},
                        new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(null);
                float[][] towers = {{0, .1f, .55f}, {.09f, .2f, .38f}, {.2f, .28f, .5f}, {.3f, .42f, .28f},
                        {.43f, .52f, .44f}, {.53f, .66f, .2f}, {.67f, .76f, .4f}, {.77f, .9f, .3f}, {.9f, 1f, .5f}};
                for (int i = 0; i < towers.length; i++) {
                    float l = towers[i][0] * w, r = towers[i][1] * w, t = towers[i][2] * h;
                    p.setColor(i % 2 == 0 ? 0xFF1B1828 : 0xFF241F35);
                    c.drawRect(l, t, r, h, p);
                    p.setColor(0xCCFFD27A);
                    for (float y = t + h * 0.03f; y < h * 0.9f; y += h * 0.045f) {
                        for (float x = l + w * 0.015f; x < r - w * 0.02f; x += w * 0.035f) {
                            if (((int) (x * 7 + y * 3 + i * 5)) % 3 != 0) c.drawRect(x, y, x + w * 0.014f, y + h * 0.018f, p);
                        }
                    }
                }
                p.setColor(0xFF0E0C16);
                c.drawRect(0, h * 0.9f, w, h, p);
                break;
            }
            default: { // Green hills and a road.
                p.setShader(new LinearGradient(0, 0, 0, h * 0.56f, 0xFF7FC0EC, 0xFFE6F3FB, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(null);
                ridge(c, w, h, new float[]{0, .5f, .2f, .42f, .45f, .5f, .7f, .4f, 1, .47f}, h, 0xFF84C46F);
                ridge(c, w, h, new float[]{0, .66f, .3f, .58f, .6f, .66f, .85f, .6f, 1, .63f}, h, 0xFF4F9A4B);
                p.setColor(0xFFE2D2A6);
                igPath.reset();
                igPath.moveTo(w * 0.44f, h);
                igPath.cubicTo(w * 0.5f, h * 0.85f, w * 0.7f, h * 0.78f, w * 0.6f, h * 0.64f);
                igPath.lineTo(w * 0.63f, h * 0.64f);
                igPath.cubicTo(w * 0.76f, h * 0.78f, w * 0.62f, h * 0.88f, w * 0.66f, h);
                igPath.close();
                c.drawPath(igPath, p);
                break;
            }
        }
        p.setShader(null);
        c.restoreToCount(save);
    }

    /** A ridge through {@code points} (x, y as fractions of w and h), filled down to {@code bottom}. */
    private void ridge(Canvas c, float w, float bottom, float[] points, float h, int color) {
        igPath.reset();
        igPath.moveTo(0, bottom);
        for (int i = 0; i < points.length; i += 2) igPath.lineTo(points[i] * w, points[i + 1] * h);
        igPath.lineTo(w, bottom);
        igPath.close();
        igPaint.setShader(null);
        igPaint.setColor(color);
        c.drawPath(igPath, igPaint);
    }

    /** Instagram's home: the top row (unless a scene has its own), stories, then posts. */
    private void drawInstagramHome(Canvas c, float scroll) {
        float d = density, w = getWidth(), h = getHeight();
        int ink = igInk(), sub = igSub();
        c.drawColor(dark ? Color.BLACK : Color.WHITE);
        float y = 68 * d - scroll;
        float r = 27 * d, cy = y + 16 * d + r;
        String[] names = {"Your story", IG_USERS[0], IG_USERS[1], IG_USERS[2], IG_USERS[3]};
        for (int i = 0; i < names.length; i++) {
            float cx = 18 * d + r + i * 74 * d;
            if (i > 0) igStoryRing(c, cx, cy, r + 4.5f * d, 2.5f * d);
            igAvatar(c, cx, cy, r, i + 4);
            if (i == 0) {
                igPaint.setColor(dark ? Color.BLACK : Color.WHITE);
                c.drawCircle(cx + r * 0.72f, cy + r * 0.72f, 10 * d, igPaint);
                igPaint.setColor(0xFF0095F6);
                c.drawCircle(cx + r * 0.72f, cy + r * 0.72f, 8 * d, igPaint);
                igIcon(c, IG_PLUS, cx + r * 0.72f - 6 * d, cy + r * 0.72f - 6 * d, 12 * d, Color.WHITE);
            }
            igText.setTextAlign(Paint.Align.CENTER);
            igWords(c, names[i], cx, cy + r + 19 * d, 11, i == 0 ? sub : ink, false);
            igText.setTextAlign(Paint.Align.LEFT);
        }
        y = cy + r + 34 * d;
        for (int k = 0; y < h; k++) y = igPost(c, k, y, w, ink, sub);
        if (!(scene instanceof HeaderScene)) {
            // Its own top row: the scene's sheet rises over the page, the header stays put.
            igPaint.setColor(dark ? Color.BLACK : Color.WHITE);
            c.drawRect(0, 0, w, 68 * d, igPaint);
            igWords(c, "9:41", 16 * d, 17 * d, 12, ink, true);
            igText.setTextAlign(Paint.Align.CENTER);
            igWords(c, "For you", w / 2f, 55 * d, 19, ink, true);
            igText.setTextAlign(Paint.Align.LEFT);
            igIcon(c, IG_PLUS, 18 * d, 36 * d, 24 * d, ink);
            igIcon(c, IG_HEART, w - 42 * d, 36 * d, 24 * d, ink);
        }
    }

    /** A post from its top: who posted it, the photo, the buttons and the words. Returns its end. */
    private float igPost(Canvas c, int k, float top, float w, int ink, int sub) {
        float d = density;
        int who = Math.floorMod(k, IG_USERS.length);
        igStoryRing(c, 32 * d, top + 27 * d, 18.5f * d, 1.8f * d);
        igAvatar(c, 32 * d, top + 27 * d, 16 * d, who);
        igWords(c, IG_USERS[who], 58 * d, top + 24 * d, 13.5f, ink, true);
        igWords(c, IG_PLACES[Math.floorMod(k, 4)], 58 * d, top + 40 * d, 11.5f, ink, false);
        igIcon(c, IG_MORE, w - 38 * d, top + 15 * d, 24 * d, ink);
        float photoTop = top + 54 * d;
        igPhoto(c, 0, photoTop, w, w * 1.1f, k);
        float ay = photoTop + w * 1.1f + 10 * d;
        igIcon(c, IG_HEART, 12 * d, ay, 26 * d, ink);
        igIcon(c, IG_COMMENT, 50 * d, ay, 26 * d, ink);
        igIcon(c, IG_SEND, 88 * d, ay, 26 * d, ink);
        igIcon(c, IG_SAVE, w - 38 * d, ay, 26 * d, ink);
        float line = ay + 48 * d;
        igWords(c, String.format(java.util.Locale.US, "%,d likes", 1204 + k * 377), 14 * d, line, 13.5f, ink, true);
        line += 20 * d;
        float x = igWords(c, IG_USERS[who], 14 * d, line, 13.5f, ink, true);
        igWords(c, " " + IG_CAPTIONS[Math.floorMod(k, 4)], x, line, 13.5f, ink, false);
        line += 20 * d;
        igWords(c, "View all " + (24 + k * 7) + " comments", 14 * d, line, 13.5f, sub, false);
        line += 18 * d;
        igWords(c, (2 + k) + " hours ago", 14 * d, line, 11, sub, false);
        return line + 22 * d;
    }

    /** A reel's words and buttons over its photo, ending at {@code bottom}. */
    private void igReelChrome(Canvas c, int k, float w, float bottom) {
        float d = density;
        int who = Math.floorMod(k + 1, IG_USERS.length);
        igText.setShadowLayer(3 * d, 0, 1 * d, 0x66000000);
        igWords(c, "Reels", 16 * d, 42 * d, 21, Color.WHITE, true);
        igIcon(c, IG_CAMERA, w - 42 * d, 22 * d, 26 * d, Color.WHITE);
        String[] counts = {"12.4K", "318", "1,205"};
        int[] icons = {IG_HEART, IG_COMMENT, IG_SEND};
        float x = w - 40 * d;
        float y = bottom - 264 * d;
        for (int i = 0; i < 3; i++) {
            igIcon(c, icons[i], x, y, 28 * d, Color.WHITE);
            igText.setTextAlign(Paint.Align.CENTER);
            igWords(c, counts[i], x + 14 * d, y + 46 * d, 12, Color.WHITE, true);
            igText.setTextAlign(Paint.Align.LEFT);
            y += 66 * d;
        }
        igIcon(c, IG_MORE, x, y, 28 * d, Color.WHITE);
        // The sound's cover, bottom right.
        igPaint.setColor(Color.WHITE);
        igRect.set(x + 1 * d, bottom - 36 * d, x + 27 * d, bottom - 10 * d);
        c.drawRoundRect(igRect, 6 * d, 6 * d, igPaint);
        igPhoto(c, x + 3 * d, bottom - 34 * d, 22 * d, 22 * d, k + 2);
        igAvatar(c, 30 * d, bottom - 84 * d, 15 * d, who);
        float end = igWords(c, IG_USERS[who], 54 * d, bottom - 79 * d, 13.5f, Color.WHITE, true);
        igPaint.setStyle(Paint.Style.STROKE);
        igPaint.setStrokeWidth(1 * d);
        igPaint.setColor(0xCCFFFFFF);
        igRect.set(end + 10 * d, bottom - 95 * d, end + 66 * d, bottom - 73 * d);
        c.drawRoundRect(igRect, 7 * d, 7 * d, igPaint);
        igPaint.setStyle(Paint.Style.FILL);
        igText.setTextAlign(Paint.Align.CENTER);
        igWords(c, "Follow", igRect.centerX(), bottom - 80 * d, 12, Color.WHITE, true);
        igText.setTextAlign(Paint.Align.LEFT);
        igWords(c, IG_CAPTIONS[Math.floorMod(k, 4)], 16 * d, bottom - 48 * d, 13.5f, Color.WHITE, false);
        igIcon(c, IG_MUSIC, 16 * d, bottom - 32 * d, 13 * d, Color.WHITE);
        igWords(c, IG_USERS[who] + "  Original audio", 34 * d, bottom - 21 * d, 12, Color.WHITE, false);
        igText.clearShadowLayer();
    }

    // endregion

    // region Tab icons

    /** Simple versions of Instagram's tab icons, filled when their tab is selected. */
    private final class TabIcon extends View {
        private final int type;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        /** The profile tab's avatar fill, made once. */
        private Shader avatar;
        private final Path path = new Path();
        private final RectF rect = new RectF();

        TabIcon(int type) {
            super(NavbarPreview.this.getContext());
            this.type = type;
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            boolean selected = ((View) getParent()).isSelected();
            int ink = dark ? Color.WHITE : 0xFF111111;
            float s = getWidth() / 24f;
            canvas.save();
            canvas.scale(s, s);
            paint.setShader(null);
            paint.setColor(ink);
            paint.setStrokeWidth(2f);
            paint.setStyle(selected ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
            path.reset();
            switch (type) {
                case 0: // Home
                    path.moveTo(3f, 10f);
                    path.lineTo(12f, 3f);
                    path.lineTo(21f, 10f);
                    path.lineTo(21f, 20f);
                    path.lineTo(15f, 20f);
                    path.lineTo(15f, 14f);
                    path.lineTo(9f, 14f);
                    path.lineTo(9f, 20f);
                    path.lineTo(3f, 20f);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;
                case 1: // Reels
                    paint.setStyle(Paint.Style.STROKE);
                    rect.set(3f, 3f, 21f, 21f);
                    canvas.drawRoundRect(rect, 5f, 5f, paint);
                    paint.setStyle(Paint.Style.FILL_AND_STROKE);
                    path.moveTo(10f, 8.5f);
                    path.lineTo(16f, 12f);
                    path.lineTo(10f, 15.5f);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;
                case 2: // Messages
                    path.moveTo(21f, 3f);
                    path.lineTo(3f, 9.5f);
                    path.lineTo(10f, 13f);
                    path.lineTo(13.5f, 20.5f);
                    path.close();
                    canvas.drawPath(path, paint);
                    if (!selected) canvas.drawLine(10f, 13f, 21f, 3f, paint);
                    break;
                case 3: // Search
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(selected ? 2.8f : 2f);
                    canvas.drawCircle(10.5f, 10.5f, 6.5f, paint);
                    canvas.drawLine(15.5f, 15.5f, 20.5f, 20.5f, paint);
                    break;
                default: // Profile: an avatar, ringed when selected
                    paint.setStyle(Paint.Style.FILL);
                    if (avatar == null) {
                        avatar = new LinearGradient(4f, 4f, 20f, 20f, 0xFFFFB86C, 0xFFFF5E8A, Shader.TileMode.CLAMP);
                    }
                    paint.setShader(avatar);
                    canvas.drawCircle(12f, 12f, selected ? 8f : 10f, paint);
                    if (selected) {
                        paint.setShader(null);
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(1.6f);
                        canvas.drawCircle(12f, 12f, 11f, paint);
                    }
                    break;
            }
            canvas.restore();
        }
    }

    // endregion

    // region Feed

    /**
     * Sample posts scrolling up by themselves, so there's always something moving under the
     * glass: photos, text or bold colors. Dragging scrolls it by hand.
     */
    private final class Feed extends View {
        /** One post, in dp. */
        private static final float POST = 560f;
        private static final float SPEED_DP = 34f;
        private final int[][] palettes = {
                {0xFFFF7E5F, 0xFFFEB47B}, {0xFF2193B0, 0xFF6DD5ED},
                {0xFF8E2DE2, 0xFF4A00E0}, {0xFF11998E, 0xFF38EF7D}};
        private final int[] colors = {0xFFFF375F, 0xFFFFD60A, 0xFF30D158, 0xFF0A84FF, 0xFFBF5AF2, 0xFFFF9F0A};
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path path = new Path();
        private float scroll;
        private long lastFrame;
        private long pausedUntil;
        private float lastY;

        Feed() {
            super(NavbarPreview.this.getContext());
            text.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        }

        /**
         * The feed as drawn this frame. The glass and the edge blur draw the feed again to record
         * what's behind them, three times a frame in all: they replay this instead of drawing it
         * all over again.
         */
        private android.graphics.RenderNode recorded;
        private long recordedAt = -1;
        private int recordedW, recordedH;
        private boolean recordStale = true;
        /** Whether the feed recorded last moves on by itself every frame ({@link #drawFeed}). */
        private boolean recordedMoving;

        @Override
        public void invalidate() {
            recordStale = true;
            super.invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            boolean moving;
            if (android.os.Build.VERSION.SDK_INT >= 29 && canvas.isHardwareAccelerated()) {
                // Drawn once a frame (frames have their own drawing time), then replayed.
                long frame = getDrawingTime();
                int w = getWidth(), h = getHeight();
                if (recorded == null) recorded = new android.graphics.RenderNode("PreviewFeed");
                if (recordStale || frame != recordedAt || w != recordedW || h != recordedH || !recorded.hasDisplayList()) {
                    recordStale = false;
                    recordedAt = frame;
                    recordedW = w;
                    recordedH = h;
                    recorded.setPosition(0, 0, w, h);
                    android.graphics.RecordingCanvas rc = recorded.beginRecording(w, h);
                    try {
                        recordedMoving = drawFeed(rc);
                    } finally {
                        recorded.endRecording();
                    }
                }
                canvas.drawRenderNode(recorded);
                moving = recordedMoving;
            } else {
                moving = drawFeed(canvas);
            }
            // As often as the feed is drawn, as before: a still's settling frames count these.
            if (moving) {
                if (keepGoing()) postInvalidateOnAnimation();
            } else {
                settle();
            }
        }

        /** Draws the feed as it is now; true if it moves on by itself every frame (a video, reels). */
        private boolean drawFeed(Canvas canvas) {
            long now = System.nanoTime();
            if (leader != null) {
                // Where the leader's feed is, so the two meet seamlessly at the line.
                scroll = leader.feed.scroll;
            } else if (lastFrame != 0 && now > pausedUntil && !(paused && demo == null)) {
                scroll += SPEED_DP * feedSpeed * density * Math.min((now - lastFrame) / 1e9f, 0.05f);
            }
            lastFrame = now;

            int ink = dark ? Color.WHITE : 0xFF111111;
            int faint = dark ? 0xFF3A3A3C : 0xFFDADADF;
            canvas.drawColor(dark ? 0xFF0B0F14 : Color.WHITE);
            // Scene demos use bold colors, so there's always something to see under the glass.
            // The studio's previews show Instagram's own screens, as the glass sits on them there.
            int kind = demo != null ? (demo.video ? 3 : studio != null ? 6 : scene != null ? 2 : 0)
                    : garageBackdrop >= 0 ? garageBackdrop : backdrop;
            if (demo != null && demo.reels) {
                drawReels(canvas);
                return studio == null;
            }
            if (kind == 3) {
                drawVideo(canvas);
                return true;
            }
            float fade = 1f;
            if (fadeFrom >= 0) {
                fade = (now - fadeStart) / (float) BACKDROP_FADE_NS;
                if (fade >= 1f || demo != null || fadeFrom == 3) {
                    fadeFrom = -1;
                    fade = 1f;
                }
            }
            if (fade < 1f) {
                drawBackdrop(canvas, fadeFrom, ink, faint);
                float e = fade * fade * (3f - 2f * fade);
                int save = canvas.saveLayerAlpha(0, 0, getWidth(), getHeight(), Math.round(255 * e));
                canvas.drawColor(dark ? 0xFF0B0F14 : Color.WHITE);
                drawBackdrop(canvas, kind, ink, faint);
                canvas.restoreToCount(save);
            } else {
                drawBackdrop(canvas, kind, ink, faint);
            }
            if (demo != null && demo.extend && demo.lastValue == 0) {
                // Like stock Instagram: the page ends where the bar starts, plain background below.
                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(dark ? 0xFF0B0F14 : Color.WHITE);
                canvas.drawRect(0, bar.getTop(), getWidth(), getHeight(), paint);
            }
            return false;
        }

        /**
         * Keeps the frames coming, which also keeps the glass and the demo running; a still
         * stops once settled.
         */
        private void settle() {
            if (stillFrames < 0) {
                if (keepGoing()) postInvalidateOnAnimation();
            } else if (stillFrames > 0) {
                stillFrames--;
                postInvalidateOnAnimation();
            } else {
                // Settled: the glass stops following the page's frames too.
                controller.freeze(true);
            }
        }

        /** Photos (0), text (1), colors (2) or the grid (4), scrolled to where the feed is. */
        private void drawBackdrop(Canvas canvas, int kind, int ink, int faint) {
            if (kind == 4) {
                drawGrid(canvas, ink);
                return;
            }
            if (kind == 5) {
                drawPoster(canvas);
                return;
            }
            if (kind == 6) {
                drawInstagramHome(canvas, scroll);
                return;
            }
            float post = (kind == 1 ? 200f : POST) * density;
            int first = (int) Math.floor(scroll / post);
            for (int k = first; k * post - scroll < getHeight(); k++) {
                float top = k * post - scroll;
                if (kind == 1) drawText(canvas, k, top, ink, faint);
                else if (kind == 2) drawColors(canvas, k, top, post);
                else drawPost(canvas, k, top, ink, faint);
            }
        }

        /**
         * Bold colored verticals and thin crossing lines, every 16dp: where glass bends what's
         * behind it, the straight lines visibly curve.
         */
        private void drawGrid(Canvas canvas, int ink) {
            float d = density, cell = 16 * d;
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            int columns = (int) Math.ceil(getWidth() / cell) + 1;
            for (int i = 0; i < columns; i++) {
                paint.setColor(colors[i % colors.length]);
                float x = i * cell;
                canvas.drawRect(x, 0, x + 3 * d, getHeight(), paint);
            }
            paint.setColor(ink);
            float offset = scroll % cell;
            for (float y = -offset; y < getHeight(); y += cell) {
                canvas.drawRect(0, y, getWidth(), y + 1.5f * d, paint);
            }
        }

        private final int[][] posters = {
                {0xFFFF7E5F, 0xFFFEB47B}, {0xFF2193B0, 0xFF6DD5ED}, {0xFF8E2DE2, 0xFF4A00E0},
                {0xFF11998E, 0xFF38EF7D}, {0xFFF7971E, 0xFFFFD200}, {0xFFFC466B, 0xFF3F5EFB},
                {0xFF00C6FF, 0xFF0072FF}, {0xFFDA4453, 0xFF89216B}};

        /** The poster's shaders, made again only for another size or palette. */
        private Shader posterShader, posterSun;
        private final int[] posterFor = {-1, -1, -1};

        /**
         * The posts' shaders, one per palette, made for the feed's width at the top of a post
         * (or its picture): drawn moved down to where the post is, not made again every frame.
         */
        private final Shader[] avatarShaders = new Shader[4], imageShaders = new Shader[4],
                reelShaders = new Shader[4], chromeShaders = new Shader[4];
        private Shader sunShader;
        private int postShadersFor = -1;
        private int reelShadersW = -1, reelShadersH = -1;

        private void postShaders() {
            if (postShadersFor == getWidth()) return;
            postShadersFor = getWidth();
            float d = density, w = getWidth();
            for (int i = 0; i < palettes.length; i++) {
                int[] palette = palettes[i];
                avatarShaders[i] = new LinearGradient(16 * d, 12 * d, 48 * d, 44 * d,
                        palette[0], palette[1], Shader.TileMode.CLAMP);
                imageShaders[i] = new LinearGradient(0, 0, w, 360 * d, palette[0], palette[1], Shader.TileMode.CLAMP);
                chromeShaders[i] = new LinearGradient(16 * d, 0, 48 * d, 32 * d,
                        palette[0], palette[1], Shader.TileMode.CLAMP);
            }
            sunShader = new RadialGradient(w * 0.72f, 110 * d, 70 * d, 0xD9FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
        }

        private final String[] postWords = {"Glass", "Liquid", "Refract", "Bend"};
        private final String[] textTitles = {"Liquid Glass", "Refraction", "Frosted blur", "Rim and glare"};

        /** The post's picture without the post: a gradient, a sun and stripes, top to bottom. */
        private void drawPoster(Canvas canvas) {
            float d = density, w = getWidth(), h = getHeight();
            int[] palette = posters[Math.floorMod(posterPalette, posters.length)];
            float sunY = Math.min(h * 0.3f, 130 * d);
            if (posterShader == null || posterFor[0] != getWidth() || posterFor[1] != getHeight()
                    || posterFor[2] != Math.floorMod(posterPalette, posters.length)) {
                posterFor[0] = getWidth();
                posterFor[1] = getHeight();
                posterFor[2] = Math.floorMod(posterPalette, posters.length);
                posterShader = new LinearGradient(0, 0, w, h, palette[0], palette[1], Shader.TileMode.CLAMP);
                posterSun = new RadialGradient(w * 0.72f, sunY, 70 * d, 0xD9FFFFFF, 0x00FFFFFF,
                        Shader.TileMode.CLAMP);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(posterShader);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(posterSun);
            canvas.drawCircle(w * 0.72f, sunY, 70 * d, paint);
            paint.setShader(null);
            paint.setColor(0x33FFFFFF);
            paint.setStrokeWidth(10 * d);
            float from = h * 0.42f;
            for (int i = -6; i * 46 * d < w + 46 * d; i++) {
                float x = i * 46 * d;
                canvas.drawLine(x, h, x + (h - from) * 1.1f, from, paint);
            }
        }

        private void drawPost(Canvas canvas, int index, float top, int ink, int faint) {
            float d = density;
            float w = getWidth();
            int slot = Math.floorMod(index, palettes.length);
            postShaders();

            // Header: avatar, name and subtitle.
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(avatarShaders[slot]);
            int save = canvas.save();
            canvas.translate(0, top);
            canvas.drawCircle(32 * d, 28 * d, 16 * d, paint);
            canvas.restoreToCount(save);
            paint.setShader(null);
            paint.setColor(ink);
            rect.set(58 * d, top + 18 * d, 150 * d, top + 28 * d);
            canvas.drawRoundRect(rect, 5 * d, 5 * d, paint);
            paint.setColor(faint);
            rect.set(58 * d, top + 34 * d, 120 * d, top + 41 * d);
            canvas.drawRoundRect(rect, 4 * d, 4 * d, paint);

            // The picture: a gradient with a sun, stripes and big lettering for the glass to bend.
            float imageTop = top + 58 * d, imageBottom = imageTop + 360 * d;
            save = canvas.save();
            canvas.translate(0, imageTop);
            paint.setShader(imageShaders[slot]);
            canvas.drawRect(0, 0, w, 360 * d, paint);
            paint.setShader(sunShader);
            canvas.drawCircle(w * 0.72f, 110 * d, 70 * d, paint);
            canvas.restoreToCount(save);
            paint.setShader(null);
            paint.setColor(0x33FFFFFF);
            paint.setStrokeWidth(10 * d);
            for (int i = -4; i < 10; i++) {
                float x = i * 46 * d;
                canvas.drawLine(x, imageBottom, x + 200 * d, imageTop + 160 * d, paint);
            }
            text.setColor(Color.WHITE);
            text.setTextSize(44 * d);
            text.setShadowLayer(6 * d, 0, 2 * d, 0x55000000);
            canvas.drawText(postWords[Math.floorMod(index, 4)], 20 * d, imageBottom - 34 * d, text);
            text.clearShadowLayer();

            // Actions: heart, comment and send, then a count.
            float ay = imageBottom + 30 * d;
            paint.setColor(ink);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * d);
            path.reset();
            path.moveTo(28 * d, ay + 9 * d);
            path.cubicTo(14 * d, ay - 1 * d, 18 * d, ay - 13 * d, 28 * d, ay - 5 * d);
            path.cubicTo(38 * d, ay - 13 * d, 42 * d, ay - 1 * d, 28 * d, ay + 9 * d);
            canvas.drawPath(path, paint);
            canvas.drawCircle(66 * d, ay - 1 * d, 10 * d, paint);
            path.reset();
            path.moveTo(114 * d, ay - 11 * d);
            path.lineTo(94 * d, ay - 4 * d);
            path.lineTo(102 * d, ay);
            path.lineTo(106 * d, ay + 9 * d);
            path.close();
            canvas.drawPath(path, paint);
            paint.setStyle(Paint.Style.FILL);
            text.setColor(ink);
            text.setTextSize(15 * d);
            canvas.drawText((1204 + index * 377) + " likes", 16 * d, ay + 38 * d, text);
            paint.setColor(faint);
            rect.set(16 * d, ay + 52 * d, w - 40 * d, ay + 60 * d);
            canvas.drawRoundRect(rect, 4 * d, 4 * d, paint);
            rect.set(16 * d, ay + 68 * d, w * 0.55f, ay + 76 * d);
            canvas.drawRoundRect(rect, 4 * d, 4 * d, paint);
        }

        /** Another page: the feed jumps on, as if a different tab had opened. */
        void newPage() {
            scroll += 300 * density;
        }

        /** A video playing full screen: bands of color and a ball, moving all the time. */
        private void drawVideo(Canvas canvas) {
            float d = density;
            float w = getWidth(), h = getHeight();
            float t = (System.nanoTime() % 60_000_000_000L) / 1e9f;
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
            float band = 70 * d;
            float offset = (t * 160 * d) % (band * colors.length);
            for (int i = -1; i * band - offset < w + h; i++) {
                paint.setColor(colors[Math.floorMod(i, colors.length)]);
                float x = i * band - offset;
                path.reset();
                path.moveTo(x, 0);
                path.lineTo(x + band, 0);
                path.lineTo(x + band - h * 0.6f, h);
                path.lineTo(x - h * 0.6f, h);
                path.close();
                canvas.drawPath(path, paint);
            }
            paint.setColor(Color.WHITE);
            float bx = w * (0.5f + 0.38f * (float) Math.sin(t * 2.1)), by = h * (0.55f + 0.3f * (float) Math.cos(t * 3.3));
            canvas.drawCircle(bx, by, 26 * d, paint);
            // A play badge and a running time, so it reads as a video.
            paint.setColor(0x99000000);
            rect.set(w - 92 * d, 12 * d, w - 12 * d, 38 * d);
            canvas.drawRoundRect(rect, 13 * d, 13 * d, paint);
            paint.setColor(Color.WHITE);
            path.reset();
            path.moveTo(w - 82 * d, 18 * d);
            path.lineTo(w - 70 * d, 25 * d);
            path.lineTo(w - 82 * d, 32 * d);
            path.close();
            canvas.drawPath(path, paint);
            text.setColor(Color.WHITE);
            text.setTextSize(13 * d);
            int sec = (int) t % 60;
            canvas.drawText("0:" + (sec < 10 ? "0" : "") + sec, w - 62 * d, 30 * d, text);
        }

        /** Recorded reels for the frosted strip, two since two reels show mid-scroll. */
        private final android.graphics.RenderNode[] reelNodes = new android.graphics.RenderNode[2];
        private final android.graphics.RenderNode[] blurNodes = new android.graphics.RenderNode[2];
        private final Paint stripMask = new Paint();
        private final Paint stripTint = new Paint();
        private int stripMaskFor = -1;
        private final float[] blurRadii = {-1f, -1f};
        private float stripMilk = -1f;

        /**
         * Reels paging up under the bar, one every act. With the strip on, each reel runs down
         * behind the bar and the strip under its caption is a frosted copy of it, which scrolls
         * away with it. Off, like stock Instagram: the reel stops above the bar, black below.
         */
        private void drawReels(Canvas canvas) {
            float d = density;
            int w = getWidth();
            int h = getHeight();
            long ms = demo.elapsedMs();
            boolean strip = demo.reelsStrip(ms);
            int barTop = bar.getTop() > 0 ? bar.getTop() : h - dp(70);
            int pageH = strip ? h : barTop;
            // Where the strip starts, a little above the pill, as in Instagram.
            int stripTop = barTop - dp(10);
            if (studio != null) stripTop = h - Math.round((h - stripTop) * GlassLook.reelsStrip());
            canvas.drawColor(Color.BLACK);

            // Hold, then swipe on to the next reel, settled before the setting flips.
            long act = ms / Demo.ACT_MS;
            float f = Math.max(0f, Math.min(1f, (ms % Demo.ACT_MS - 1500) / 650f));
            f = f * f * (3 - 2 * f);
            float position = act + f;
            int first = (int) Math.floor(position);
            for (int k = first; k <= first + 1; k++) {
                float top = (k - position) * pageH;
                if (top >= h) break;
                int save = canvas.save();
                canvas.translate(0, top);
                canvas.clipRect(0, 0, w, pageH);
                int slot = Math.floorMod(k, 2);
                boolean frosted = strip && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
                        && canvas.isHardwareAccelerated();
                if (frosted) {
                    android.graphics.RenderNode node = reelNode(slot, w, pageH);
                    android.graphics.RecordingCanvas rc = node.beginRecording(w, pageH);
                    try {
                        drawReelVideo(rc, k, w, pageH);
                    } finally {
                        node.endRecording();
                    }
                    canvas.drawRenderNode(node);
                    drawStrip(canvas, slot, node, w, pageH, pageH - (h - stripTop));
                } else {
                    drawReelVideo(canvas, k, w, pageH);
                }
                // The caption and buttons end above the strip (or the bar).
                drawReelChrome(canvas, k, w, strip ? pageH - (h - stripTop) : pageH - dp(8));
                canvas.restoreToCount(save);
            }
            if (studio != null) {
                // The status bar: over the reel when it's full screen, else on black above it.
                int statusH = dp(24);
                if (!(strip && studio.fullScreen())) {
                    paint.setShader(null);
                    paint.setColor(Color.BLACK);
                    canvas.drawRect(0, 0, w, statusH, paint);
                }
                igText.setShadowLayer(3 * d, 0, 1 * d, 0x66000000);
                igWords(canvas, "9:41", dp(16), statusH - dp(7), 12, Color.WHITE, true);
                igText.clearShadowLayer();
                paint.setColor(Color.WHITE);
                rect.set(w - dp(40), statusH - dp(15), w - dp(16), statusH - dp(7));
                canvas.drawRoundRect(rect, dp(3), dp(3), paint);
            }
        }

        private android.graphics.RenderNode reelNode(int slot, int w, int h) {
            float r = 20 * density * (studio != null ? GlassLook.frost(GlassLook.REELS) : 1f);
            if (reelNodes[slot] == null) {
                reelNodes[slot] = new android.graphics.RenderNode("PreviewReel" + slot);
                blurNodes[slot] = new android.graphics.RenderNode("PreviewReelBlur" + slot);
            }
            if (blurRadii[slot] != r) {
                blurRadii[slot] = r;
                blurNodes[slot].setRenderEffect(android.graphics.RenderEffect.createBlurEffect(r, r,
                        Shader.TileMode.CLAMP));
            }
            reelNodes[slot].setPosition(0, 0, w, h);
            return reelNodes[slot];
        }

        /** The frosted strip from {@code top} to the reel's bottom, easing in over its top. */
        private void drawStrip(Canvas canvas, int slot, android.graphics.RenderNode reel, int w, int pageH, int top) {
            int sh = pageH - top;
            if (sh <= 0) return;
            float milk = studio != null ? GlassLook.milk(GlassLook.REELS) : 1f;
            if (stripMaskFor != sh || stripMilk != milk) {
                stripMaskFor = sh;
                stripMilk = milk;
                float feather = Math.min(0.6f, 56 * density / sh);
                stripMask.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
                stripMask.setShader(new LinearGradient(0, 0, 0, sh, new int[]{0, 0xFF000000, 0xFF000000},
                        new float[]{0f, feather, 1f}, Shader.TileMode.CLAMP));
                stripTint.setShader(new LinearGradient(0, 0, 0, sh, new int[]{0,
                        GlassLook.alpha(0x18 * milk) << 24, GlassLook.alpha(0x38 * milk) << 24},
                        new float[]{0f, feather, 1f}, Shader.TileMode.CLAMP));
            }
            android.graphics.RenderNode blur = blurNodes[slot];
            blur.setPosition(0, 0, w, pageH);
            android.graphics.RecordingCanvas rc = blur.beginRecording(w, pageH);
            try {
                rc.drawRenderNode(reel);
            } finally {
                blur.endRecording();
            }
            int save = canvas.save();
            canvas.translate(0, top);
            int layer = canvas.saveLayer(0, 0, w, sh, null);
            canvas.translate(0, -top);
            canvas.drawRenderNode(blur);
            canvas.translate(0, top);
            canvas.drawRect(0, 0, w, sh, stripMask);
            canvas.restoreToCount(layer);
            canvas.drawRect(0, 0, w, sh, stripTint);
            canvas.restoreToCount(save);
        }

        /** A reel's video: bold diagonal bands and a ball, in colors of its own. */
        private void drawReelVideo(Canvas canvas, int index, int w, int h) {
            float d = density;
            if (studio != null) {
                // A photo, darker towards the bottom where the words sit, as on Instagram.
                igPhoto(canvas, 0, 0, w, h, index + 1);
                paint.setShader(new LinearGradient(0, h * 0.55f, 0, h, 0, 0x73000000, Shader.TileMode.CLAMP));
                canvas.drawRect(0, h * 0.55f, w, h, paint);
                paint.setShader(null);
                return;
            }
            float t = (System.nanoTime() % 60_000_000_000L) / 1e9f;
            if (reelShadersW != w || reelShadersH != h) {
                reelShadersW = w;
                reelShadersH = h;
                for (int i = 0; i < palettes.length; i++) {
                    reelShaders[i] = new LinearGradient(0, 0, w, h, palettes[i][0], palettes[i][1], Shader.TileMode.CLAMP);
                }
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(reelShaders[Math.floorMod(index, palettes.length)]);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
            float band = 64 * d;
            float offset = (t * 60 * d) % (band * 2);
            for (int i = -2; i * band - offset < w + h; i += 2) {
                paint.setColor(colors[Math.floorMod(i / 2 + index, colors.length)] & 0x99FFFFFF);
                float x = i * band - offset;
                path.reset();
                path.moveTo(x, 0);
                path.lineTo(x + band, 0);
                path.lineTo(x + band - h * 0.5f, h);
                path.lineTo(x - h * 0.5f, h);
                path.close();
                canvas.drawPath(path, paint);
            }
            paint.setColor(Color.WHITE);
            float bx = w * (0.5f + 0.35f * (float) Math.sin(t * 1.7 + index));
            float by = h * (0.7f + 0.2f * (float) Math.cos(t * 2.3 + index));
            canvas.drawCircle(bx, by, 30 * d, paint);
        }

        /** The name, caption and button column, ending at {@code bottom}. */
        private void drawReelChrome(Canvas canvas, int index, int w, int bottom) {
            float d = density;
            if (studio != null) {
                igReelChrome(canvas, index, w, bottom);
                return;
            }
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            postShaders();
            paint.setShader(chromeShaders[Math.floorMod(index + 1, palettes.length)]);
            int save = canvas.save();
            canvas.translate(0, bottom - 64 * d);
            canvas.drawCircle(32 * d, 16 * d, 15 * d, paint);
            canvas.restoreToCount(save);
            paint.setShader(null);
            paint.setColor(Color.WHITE);
            rect.set(56 * d, bottom - 54 * d, 150 * d, bottom - 43 * d);
            canvas.drawRoundRect(rect, 5 * d, 5 * d, paint);
            paint.setColor(0xCCFFFFFF);
            rect.set(16 * d, bottom - 22 * d, w * 0.62f, bottom - 13 * d);
            canvas.drawRoundRect(rect, 4 * d, 4 * d, paint);
            // Like, comment, share and more, up the right edge.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * d);
            paint.setColor(Color.WHITE);
            for (int i = 0; i < 4; i++) {
                canvas.drawCircle(w - 30 * d, bottom - 24 * d - i * 46 * d, 11 * d, paint);
            }
            paint.setStyle(Paint.Style.FILL);
        }

        /** Lines of crisp text, where blur and refraction are easiest to read. */
        private void drawText(Canvas canvas, int index, float top, int ink, int faint) {
            float d = density;
            text.setColor(ink);
            text.setTextSize(22 * d);
            canvas.drawText(textTitles[Math.floorMod(index, 4)], 18 * d, top + 40 * d, text);
            text.setTextSize(14 * d);
            text.setColor(dark ? 0xFFB0B0B5 : 0xFF48484A);
            String body = "The quick brown fox jumps over the lazy dog. 0123456789";
            for (int line = 0; line < 6; line++) {
                canvas.drawText(body, 18 * d - (line % 2) * 30 * d, top + (70 + line * 22) * d, text);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(faint);
            canvas.drawRect(0, top + 196 * d, getWidth(), top + 198 * d, paint);
        }

        /** Big bands of bold color, where tint and vibrancy show most. */
        private void drawColors(Canvas canvas, int index, float top, float height) {
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
            int bands = 3;
            for (int b = 0; b < bands; b++) {
                paint.setColor(colors[Math.floorMod(index * bands + b, colors.length)]);
                canvas.drawRect(0, top + height * b / bands, getWidth(), top + height * (b + 1) / bands, paint);
            }
            paint.setColor(0x66FFFFFF);
            canvas.drawCircle(getWidth() * (0.2f + 0.6f * Math.floorMod(index, 3) / 2f), top + height / 2,
                    46 * density, paint);
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastY = event.getY();
                    pausedUntil = Long.MAX_VALUE;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    scroll = Math.max(0f, scroll + lastY - event.getY());
                    lastY = event.getY();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    // Carry on by itself a moment after letting go.
                    pausedUntil = System.nanoTime() + 1_200_000_000L;
                    return true;
                default:
                    return true;
            }
        }
    }

    // endregion

    // region Presets

    /**
     * A preset as a tiny navbar: its pill drawn in the preset's material, opacity, tint,
     * roundness, height, rim and selection over a small photo, with the name under it. The
     * preset the settings match now is ringed.
     */
    static final class PresetCard extends View {
        private String name;
        private NavbarStyle style;
        private boolean dark;
        private final boolean active;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF pill = new RectF();
        private final RectF box = new RectF();
        private final android.graphics.Path clip = new android.graphics.Path();
        private final android.graphics.Path tick = new android.graphics.Path();
        /** The kit's colors and the photo's gradients, made again only for a new size or theme. */
        private app.southstar21.extension.instagram.settings.Fluid.Palette pal;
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
            if (pal == null || pal.dark != dark) pal = new app.southstar21.extension.instagram.settings.Fluid.Palette(dark);
            app.southstar21.extension.instagram.settings.Fluid.Palette pal = this.pal;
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
            float corner = 19 * d;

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
            paint.setColor(dark ? Color.WHITE : 0xFF111111);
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
            if (active) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.5f * d);
                paint.setColor(pal.accent);
                rect.set(1.25f * d, 1.25f * d, w - 1.25f * d, h - 1.25f * d);
                canvas.drawRoundRect(rect, outer - 1.25f * d, outer - 1.25f * d, paint);
                paint.setStyle(Paint.Style.FILL);
            }

            // The name, with a check when chosen.
            text.setTextSize(15 * d);
            text.setTypeface(NAME_FACE);
            text.setColor(active ? pal.accent : pal.text);
            Paint.FontMetrics fm = text.getFontMetrics();
            float baseline = h - labelH / 2f - (fm.ascent + fm.descent) / 2f;
            float tw = text.measureText(name);
            float check = active ? 22 * d : 0f;
            float cx = w / 2f + check / 2f;
            canvas.drawText(name, cx, baseline, text);
            if (active) {
                float x0 = cx - tw / 2f - check, ly = h - labelH / 2f;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.4f * d);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(pal.accent);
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
        private final float density;

        Chrome(Activity activity, boolean dark) {
            this.density = activity.getResources().getDisplayMetrics().density;
        }

        int dp(float v) {
            return Math.round(v * density);
        }

        /** A card colored pill with the cards' thin edge, like the garage's small buttons. */
        GradientDrawable cardPill(Fluid.Palette pal) {
            GradientDrawable d = Fluid.pill(pal.card);
            d.setStroke(Math.max(1, dp(1)), pal.rim);
            return d;
        }
    }

    // endregion
}
