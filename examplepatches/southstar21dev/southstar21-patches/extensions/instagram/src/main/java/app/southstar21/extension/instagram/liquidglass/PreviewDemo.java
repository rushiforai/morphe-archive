package app.southstar21.extension.instagram.liquidglass;

import static app.southstar21.extension.instagram.liquidglass.PreviewFeed.IG_SEARCH;
import static app.southstar21.extension.instagram.liquidglass.PreviewFeed.IG_USERS;
import static app.southstar21.extension.instagram.liquidglass.PreviewFeed.IG_ADD;
import static app.southstar21.extension.instagram.liquidglass.PreviewFeed.IG_LINK;
import static app.southstar21.extension.instagram.liquidglass.PreviewFeed.IG_SHARE;
import static app.southstar21.extension.instagram.liquidglass.PreviewFeed.IG_DOWNLOAD;
import static app.southstar21.extension.instagram.liquidglass.PreviewFeed.IG_HEART;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.HashMap;
import java.util.Map;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.Tr;

/** The preview's demos: what plays in a setting's help sheet, and the header and share sheet scenes. */
final class PreviewDemo {
    private final NavbarPreview stage;

    PreviewDemo(NavbarPreview stage) {
        this.stage = stage;
    }

    /** What a demo acts out so its setting shows. */
    enum Act { NONE, DRAG, TAPS, SCROLL, TAP_SWITCH }

    /** Settings only the liquid glass bar has: their demos show it whatever the chosen style. */
    private static final java.util.Set<Setting> LIQUID_ONLY = new java.util.HashSet<>(java.util.Arrays.asList(
            LiquidGlassNavBarPatch.BLUR_RADIUS, LiquidGlassNavBarPatch.REFRACTION, NavbarStyle.OPACITY,
            NavbarStyle.VIBRANCY, NavbarStyle.EDGE_CLARITY, NavbarStyle.GLARE, LiquidGlassNavBarPatch.TILT_LIGHT,
            LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE, LiquidGlassNavBarPatch.GLASSY_PILL,
            LiquidGlassNavBarPatch.GLASS_WHILE_DRAGGING, LiquidGlassNavBarPatch.EDGE_COLORS, NavbarStyle.DROP_SIZE,
            LiquidGlassNavBarPatch.BLUR_VIDEOS, LiquidGlassNavBarPatch.REELS_BLUR,
            LiquidGlassNavBarPatch.REELS_CLEAR_GLASS, LiquidGlassNavBarPatch.REELS_FROSTED_STRIP));

    /**
     * Sweeps one setting between low and high while the bar acts out what shows it. The values
     * only live here: the stored settings and Instagram's bar are untouched.
     */
    final class Demo {
        private static final long SWEEP_MS = 5000;
        static final long ACT_MS = 2800;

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
        int lastValue = Integer.MIN_VALUE;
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
            reels = setting == LiquidGlassNavBarPatch.REELS_BLUR || setting == LiquidGlassNavBarPatch.REELS_CLEAR_GLASS
                    || setting == LiquidGlassNavBarPatch.REELS_FROSTED_STRIP;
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
                // The card keeps showing shrink. Hide would slide this bar out of the preview.
                fixed.put(LiquidGlassNavBarPatch.SCROLL_ACTION.key, LiquidGlassNavBarPatch.SCROLL_SHRINK);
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
                if (stage.scene != null) stage.scene.update(stage.studio != null ? 1200 : ms % ACT_MS, valueAt(ms) != 0);
                if (reels) stage.controller.forceOverMedia(clearGlass(ms));
                perform(ms);
            } finally {
                acting = false;
            }
        }

        private boolean acting;

        /** Reels: the reel runs behind the bar (always, in the clear glass and frosted strip demos). */
        boolean reelsStrip(long ms) {
            if (stage.studio != null) return stage.studio.on();
            return setting == LiquidGlassNavBarPatch.REELS_CLEAR_GLASS
                    || setting == LiquidGlassNavBarPatch.REELS_FROSTED_STRIP || valueAt(ms) != 0;
        }

        /** Reels: the strip behind the bar is frosted, not left sharp. */
        boolean frostedStrip(long ms) {
            if (stage.studio != null) return stage.studio.frostedStrip();
            if (setting == LiquidGlassNavBarPatch.REELS_FROSTED_STRIP) return valueAt(ms) != 0;
            return LiquidGlassNavBarPatch.REELS_FROSTED_STRIP.get();
        }

        /** Reels: the bar is clearer glass, as Instagram's would be with these settings. */
        private boolean clearGlass(long ms) {
            if (stage.studio != null) return stage.studio.on() && stage.studio.clear();
            if (setting == LiquidGlassNavBarPatch.REELS_CLEAR_GLASS) return valueAt(ms) != 0;
            if (setting == LiquidGlassNavBarPatch.REELS_FROSTED_STRIP) return LiquidGlassNavBarPatch.REELS_CLEAR_GLASS.get();
            return valueAt(ms) != 0 && LiquidGlassNavBarPatch.REELS_CLEAR_GLASS.get();
        }

        long elapsedMs() {
            // The studio's reel holds still.
            if (stage.studio != null) return 0;
            return (System.nanoTime() - start) / 1_000_000L;
        }

        private int valueAt(long ms) {
            if (stage.studio != null) return stage.studio.on() ? 1 : 0;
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
            if (act == Act.NONE || stage.router == null) return;
            if (System.nanoTime() - stage.lastUserTouch < 2_500_000_000L && stage.lastUserTouch != 0) return;
            LiquidGlassLens lens = stage.controller.lens();
            long c = ms / ACT_MS;
            long t = ms % ACT_MS;
            if (c != cycle) {
                cycle = c;
                step = 0;
            }
            switch (act) {
                case DRAG: {
                    // Press one tab, glide to another and let go; back again next time.
                    int from = stage.demoTab(c % 2 == 0 ? 0 : 3), to = stage.demoTab(c % 2 == 0 ? 3 : 0);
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
                        stage.bar.getChildAt((stage.selectedIndex() + 1) % stage.bar.getChildCount()).performClick();
                    }
                    break;
                case TAP_SWITCH: {
                    // A quick tap on the next tab, as a finger would: down, then up 90ms later.
                    if (step == 0 && t >= 300) {
                        step = 1;
                        tapTarget = (stage.selectedIndex() + 1) % Math.max(2, stage.bar.getChildCount() - 1);
                        float x = lens.tabCenterX(tapTarget);
                        if (Float.isNaN(x)) return;
                        lens.beginPress(x);
                    } else if (step == 1 && t >= 390) {
                        step = 2;
                        if (!lens.deferTapOnOtherTab()) {
                            lens.release();
                            stage.bar.getChildAt(tapTarget).performClick();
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
            return "%".equals(s.unit) ? v + "%" : v + " " + app.southstar21.extension.instagram.menu.SettingsMenu.unitWord(s.unit);
        }
    }

    /** The demo's caption: the setting's name and its value right now. */
    final class Caption extends View {
        private final Paint pill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        Caption() {
            super(stage.getContext());
            label.setTextSize(13 * stage.density);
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
            String value = stage.demo.valueText();
            if (!value.equals(shownValue)) {
                shownValue = value;
                text = Tr.t(stage.demo.setting.title) + "  " + Tr.t(value);
                textW = label.measureText(text);
            }
            float w = textW + 24 * stage.density;
            rect.set(10 * stage.density, 10 * stage.density, 10 * stage.density + w, 38 * stage.density);
            pill.setColor(0xB3000000);
            canvas.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, pill);
            label.setColor(Color.WHITE);
            canvas.drawText(text, rect.left + 12 * stage.density, rect.centerY() + 4.5f * stage.density, label);
        }
    }

    // endregion

    // region Scenes

    /** A demo's mock screen around the bar, moved on once a frame. */
    interface Scene {
        /** @param t ms into the demo's act; {@code on} the setting's value right now */
        void update(long t, boolean on);
    }

    /**
     * Home's top: a status bar and the "For you" header over the feed. With the header blur on,
     * the header is see-through and the real top blur fades the feed out under the status bar;
     * off, it's Instagram's solid header. With {@code buttons}, the blur stays on and the two
     * header buttons get the real glass circles, which come and go with the setting.
     */
    final class HeaderScene implements Scene {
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
            blur = new EdgeBlurView(activity, stage.density, true);
            int blurH = blur.edgeOnly() ? blur.edgeBandPx() : statusH + blur.extraTop;
            stage.addView(blur, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, blurH, Gravity.TOP));
            header = new View(activity) {
                private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

                {
                    paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                }

                @Override
                protected void onDraw(Canvas canvas) {
                    int ink = stage.dark ? Color.WHITE : SystemColors.INK_ON_LIGHT;
                    // Only its own area: the preview doesn't clip its children, so drawColor would fill all of it.
                    if (opaque) {
                        paint.setColor(stage.dark ? SystemColors.PREVIEW_DARK : Color.WHITE);
                        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
                    }
                    paint.setColor(ink);
                    paint.setTextSize(12 * stage.density);
                    if (!stage.framed) {
                        canvas.drawText("9:41", dp(16), statusH - dp(7), paint);
                        canvas.drawRoundRect(getWidth() - dp(40), statusH - dp(15), getWidth() - dp(16),
                                statusH - dp(7), dp(3), dp(3), paint);
                    }
                    paint.setTextSize(19 * stage.density);
                    paint.setTextAlign(Paint.Align.CENTER);
                    // White title: white with a soft shadow, as Instagram's turns over the posts.
                    boolean white = stage.studio != null && !opaque && stage.studio.whiteTitle();
                    if (white) {
                        paint.setColor(Color.WHITE);
                        paint.setShadowLayer(4f * stage.density, 0f, 0.5f * stage.density, 0x59000000);
                    }
                    canvas.drawText("For you", getWidth() / 2f, statusH + rowH / 2f + dp(7), paint);
                    paint.clearShadowLayer();
                    paint.setColor(ink);
                    paint.setTextAlign(Paint.Align.LEFT);
                    if (group == null) drawIcons(canvas, paint, ink);
                }
            };
            stage.addView(header, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, statusH + rowH, Gravity.TOP));
            if (!withButtons) return;
            group = new HeaderGlass(stage.density, c -> stage.feed.draw(c), circles);
            for (int i = 0; i < 2; i++) {
                final int which = i;
                View button = new View(activity) {
                    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

                    @Override
                    protected void onDraw(Canvas canvas) {
                        int ink = stage.dark ? Color.WHITE : SystemColors.INK_ON_LIGHT;
                        // The Style page's stage has the header as the style in use has it.
                        if (stage.picture != null && InstagramStyle.expressive(InstagramStyle.HEADER)) {
                            ExpressiveColors c = ExpressiveColors.now(activity, stage.dark);
                            float x = getWidth() / 2f, y = getHeight() / 2f, half = dp(20), corner = which == 0 ? dp(14) : half;
                            paint.setColor(which == 0 ? c.primaryContainer : c.secondaryContainer);
                            paint.setStyle(Paint.Style.FILL);
                            canvas.drawRoundRect(x - half, y - half, x + half, y + half, corner, corner, paint);
                        }
                        canvas.save();
                        canvas.translate(getWidth() / 2f - dp(12), getHeight() / 2f - dp(12));
                        drawIcon(canvas, paint, ink, which);
                        canvas.restore();
                    }
                };
                GlassButtonDrawable circle = new GlassButtonDrawable(stage.density, group);
                button.setBackground(circle);
                circles.add(circle);
                buttons[i] = button;
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.TOP | (i == 0 ? Gravity.START : Gravity.END));
                lp.topMargin = statusH;
                lp.setMarginStart(dp(8));
                lp.setMarginEnd(dp(8));
                stage.addView(button, lp);
            }
        }

        /** The header's new post and heart icons, drawn by the header itself when there are no circles. */
        private void drawIcons(Canvas canvas, Paint paint, int ink) {
            for (int i = 0; i < 2; i++) {
                canvas.save();
                float cx = i == 0 ? dp(30) : stage.getWidth() - dp(30);
                canvas.translate(cx - dp(12), statusH + rowH / 2f - dp(12));
                drawIcon(canvas, paint, ink, i);
                canvas.restore();
            }
        }

        private final Path heart = new Path();

        /** A 24dp icon: a plus, or a heart. */
        private void drawIcon(Canvas canvas, Paint paint, int ink, int which) {
            paint.setColor(ink);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * stage.density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            float u = stage.density;
            if (which == 0) {
                canvas.drawLine(12 * u, 4 * u, 12 * u, 20 * u, paint);
                canvas.drawLine(4 * u, 12 * u, 20 * u, 12 * u, paint);
            } else {
                TabGlyphs.heart(heart);
                paint.setStrokeWidth(2);
                paint.setStrokeJoin(Paint.Join.ROUND);
                canvas.save();
                canvas.scale(u, u);
                canvas.drawPath(heart, paint);
                canvas.restore();
            }
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void update(long t, boolean on) {
            boolean blurOn = stage.studio != null ? on : group != null || on;
            opaque = !blurOn;
            blur.setVisibility(blurOn ? View.VISIBLE : View.GONE);
            if (blurOn && stage.studio != null) {
                // Reach: the blur's tail follows the studio's draft.
                blur.syncLook();
                int height = blur.edgeOnly() ? blur.edgeBandPx() : statusH + blur.extraTop;
                ViewGroup.LayoutParams lp = blur.getLayoutParams();
                if (lp != null && lp.height != height) {
                    lp.height = height;
                    blur.setLayoutParams(lp);
                }
            }
            if (blurOn) {
                blur.setDark(stage.dark);
                blur.setBackgroundColorBehind(stage.dark ? SystemColors.PREVIEW_DARK : Color.WHITE);
                blur.setExtent(-1);
                blur.invalidate();
            }
            header.invalidate();
            if (group == null) return;
            long now = System.nanoTime();
            float dt = lastStep == 0 ? 0f : Math.min(1f / 30f, (now - lastStep) / 1e9f);
            lastStep = now;
            // The circles fade in and out over a quarter second, like scrolling away from the top.
            if (stage.studio != null) reveal = on && stage.studio.buttons() ? 1f : 0f;
            else reveal = on ? Math.min(1f, reveal + dt * 4f) : Math.max(0f, reveal - dt * 4f);
            group.beginFrame(stage.getWidth(), statusH + rowH + dp(24));
            for (int i = 0; i < buttons.length; i++) {
                View button = buttons[i];
                GlassButtonDrawable circle = circles.get(i);
                circle.setDark(stage.dark);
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
    final class ShareScene implements Scene {
        private final View dim;
        private final View sheet;
        private final ShareGlassDrawable glass;
        private final GradientDrawable plain = new GradientDrawable();
        private boolean glassy;

        ShareScene(Activity activity, boolean comments) {
            dim = new View(activity);
            dim.setBackgroundColor(0x59000000);
            dim.setAlpha(0f);
            stage.addView(dim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            sheet = new View(activity) {
                private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final RectF r = new RectF();

                @Override
                protected void onDraw(Canvas canvas) {
                    float w = getWidth(), h = getHeight(), u = stage.density;
                    int ink = stage.fakeFeed.igInk(), sub = stage.fakeFeed.igSub();
                    // On glass the fields are lighter glass; on the plain sheet, grey.
                    int field = glassy ? (stage.dark ? 0x2EFFFFFF : 0x66FFFFFF) : (stage.dark ? SystemColors.GREY_DARK_RAISED : 0xFFEFEFF2);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(stage.dark ? 0x66FFFFFF : 0x33000000);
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
                    stage.fakeFeed.igIcon(canvas, IG_SEARCH, 26 * u, 28 * u, 16 * u, sub);
                    stage.fakeFeed.igWords(canvas, "Search", 48 * u, 41 * u, 13, sub, false);
                    float step = (w - 16 * u) / 4f;
                    float actionsTop = h - 62 * u;
                    int person = 0;
                    // Smaller faces on the short sheet of the demos, so a row of them fits.
                    float face = h < 250 * u ? 18 * u : 24 * u;
                    for (float rowTop = 58 * u; rowTop + face * 2 + 20 * u <= actionsTop - 2 * u; rowTop += face * 2 + 28 * u) {
                        for (int i = 0; i < 4; i++, person++) {
                            float cx = 8 * u + step * (i + 0.5f);
                            stage.fakeFeed.igAvatar(canvas, cx, rowTop + face, face, person);
                            String name = IG_USERS[person % IG_USERS.length];
                            if (person >= IG_USERS.length) name = name.replace('.', '_') + "2";
                            stage.fakeFeed.igText.setTextAlign(Paint.Align.CENTER);
                            stage.fakeFeed.igWords(canvas, fit(name, step - 6 * u, 11), cx, rowTop + face * 2 + 14 * u, 11, ink, false);
                            stage.fakeFeed.igText.setTextAlign(Paint.Align.LEFT);
                        }
                    }
                    paint.setColor(stage.dark ? 0x26FFFFFF : 0x1A000000);
                    canvas.drawRect(0, actionsTop - 4 * u, w, actionsTop - 4 * u + Math.max(1f, 0.5f * u), paint);
                    String[] labels = {"Add to story", "Copy link", "Share", "Download"};
                    int[] icons = {IG_ADD, IG_LINK, IG_SHARE, IG_DOWNLOAD};
                    for (int i = 0; i < 4; i++) {
                        float cx = 8 * u + step * (i + 0.5f);
                        // The action buttons: grey circles, glass ones on the glass sheet with Glass buttons on.
                        paint.setColor(glassy && stage.studio != null && !stage.studio.shareButtons() ? solidField() : field);
                        canvas.drawCircle(cx, actionsTop + 20 * u, 19 * u, paint);
                        stage.fakeFeed.igIcon(canvas, icons[i], cx - 10 * u, actionsTop + 10 * u, 20 * u, ink);
                        stage.fakeFeed.igText.setTextAlign(Paint.Align.CENTER);
                        stage.fakeFeed.igWords(canvas, fit(labels[i], step - 4 * u, 10), cx, actionsTop + 54 * u, 10, ink, false);
                        stage.fakeFeed.igText.setTextAlign(Paint.Align.LEFT);
                    }
                }

                /** Instagram's own grey for buttons and fields, where they aren't glass. */
                private int solidField() {
                    return stage.dark ? 0xFF363638 : 0xFFEFEFF2;
                }

                /** Shortens {@code words} to fit {@code max} px at {@code sizeDp}. */
                private String fit(String words, float max, float sizeDp) {
                    stage.fakeFeed.igText.setTextSize(sizeDp * stage.density);
                    if (stage.fakeFeed.igText.measureText(words) <= max) return words;
                    int n = stage.fakeFeed.igText.breakText(words, true, max - stage.fakeFeed.igText.measureText("..."), null);
                    return words.substring(0, Math.max(1, n)) + "...";
                }

                /** The title, comments with a heart each, and the field to type in. */
                private void drawComments(Canvas canvas, float w, float h, float u, int ink, int sub, int field) {
                    stage.fakeFeed.igText.setTextAlign(Paint.Align.CENTER);
                    stage.fakeFeed.igWords(canvas, "Comments", w / 2, 36 * u, 14, ink, true);
                    stage.fakeFeed.igText.setTextAlign(Paint.Align.LEFT);
                    String[] said = {"This view is unreal", "Saving this for my next trip",
                            "The colors here!", "Where is this?", "Need to go back"};
                    String[] when = {"2h", "1h", "48m", "20m", "5m"};
                    float fieldTop = h - 44 * u;
                    int i = 0;
                    for (float top = 52 * u; top + 44 * u <= fieldTop && i < said.length; top += 50 * u, i++) {
                        stage.fakeFeed.igAvatar(canvas, 30 * u, top + 16 * u, 15 * u, i + 1);
                        float x = stage.fakeFeed.igWords(canvas, IG_USERS[(i + 1) % IG_USERS.length], 54 * u, top + 10 * u, 12, ink, true);
                        stage.fakeFeed.igWords(canvas, "  " + when[i], x, top + 10 * u, 12, sub, false);
                        stage.fakeFeed.igWords(canvas, fit(said[i], w - 100 * u, 13), 54 * u, top + 27 * u, 13, ink, false);
                        stage.fakeFeed.igWords(canvas, "Reply", 54 * u, top + 42 * u, 11, sub, true);
                        stage.fakeFeed.igIcon(canvas, IG_HEART, w - 36 * u, top + 8 * u, 16 * u, sub);
                    }
                    // The field: a glass capsule on the glass sheet, a grey one on the plain sheet.
                    stage.fakeFeed.igAvatar(canvas, 30 * u, fieldTop + 18 * u, 14 * u, 4);
                    paint.setColor(glassy && stage.studio != null && !stage.studio.commentsField() ? solidField() : field);
                    r.set(52 * u, fieldTop + 4 * u, w - 16 * u, fieldTop + 32 * u);
                    canvas.drawRoundRect(r, 14 * u, 14 * u, paint);
                    stage.fakeFeed.igWords(canvas, fit("Add a comment for " + IG_USERS[0] + "...", w - 90 * u, 13),
                            66 * u, fieldTop + 23 * u, 13, sub, false);
                }
            };
            glass = new ShareGlassDrawable(sheet, stage.density);
            if (comments) glass.setPart(GlassLook.COMMENTS);
            glass.setSkip(dim);
            float corner = ShareGlassDrawable.CORNER_DP * stage.density;
            plain.setCornerRadii(new float[]{corner, corner, corner, corner, 0, 0, 0, 0});
            // Taller in the studio, about as tall as Instagram's own, where the sheet is the subject.
            stage.addView(sheet, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(stage.studio != null ? 300 : 180),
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
                plain.setColor(stage.dark ? 0xFF262628 : Color.WHITE);
                sheet.setBackground(on ? glass : plain);
            }
            glass.setDark(stage.dark);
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

    private int dp(float value) {
        return stage.dp(value);
    }
}
