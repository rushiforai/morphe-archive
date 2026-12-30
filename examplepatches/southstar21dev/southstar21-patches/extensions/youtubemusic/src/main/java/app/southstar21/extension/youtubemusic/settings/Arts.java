package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import app.southstar21.extension.shared.liquidglass.Goo;
import app.southstar21.extension.shared.liquidglass.GooPath;
import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Melt;

import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.youtubemusic.logo.CustomLogoPatch;
import app.southstar21.extension.youtubemusic.logo.LogoDrawable;
import app.southstar21.extension.youtubemusic.player.SeekBarColor;
import app.southstar21.extension.youtubemusic.playercolor.PlayerColorPatch;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Every patch's picture (see {@link Art}): a small piece of YouTube Music, drawn, as the patch
 * changes it. One class per patch serves both its page's header and its options' demos.
 */
final class Arts {
    private Arts() {
    }

    /** YouTube Music's red, the page's black and the cards on it. */
    static final int RED = 0xFFFF0033, SCREEN = 0xFF0F0F0F, CARD = 0xFF212121, LINE = 0x33FFFFFF, DIM = 0x99FFFFFF;

    /** The picture of {@code patch}: its header ({@code demo} null), or the demo of one of its options. */
    static View of(Activity activity, PatchSettings patch, Setting demo) {
        switch (patch.title) {
            case Patches.GLASS_TITLE:
                return new Glass(activity, patch, demo);
            case Patches.ASK_TITLE:
                return new Ask(activity, patch, demo);
            case Patches.COLOR_TITLE:
                return new PlayerColor(activity, patch, demo);
            case Patches.PLAYER_TITLE:
                return new Player(activity, patch, demo);
            case Patches.NOTIFICATION_TITLE:
                return new Notification(activity, patch, demo);
            case Patches.LOCK_TITLE:
                return new Lock(activity, patch, demo);
            case Patches.HOME_TITLE:
                return new HomeBackground(activity, patch, demo);
            case Patches.SHELVES_TITLE:
                return new Shelves(activity, patch, demo);
            case Patches.LIBRARY_TITLE:
                return new Library(activity, patch, demo);
            case Patches.LIST_COVERS_TITLE:
                return new Covers(activity, patch, demo);
            case Patches.LOGO_TITLE:
                return new Logo(activity, patch, demo);
            default:
                return null;
        }
    }

    /** Compatibility's picture: Morphe Patches and these patches, linked through a shield, green or orange. */
    static View compatibility(Activity activity, int clashes) {
        return new Compat(activity, clashes);
    }

    /** The patch {@code setting} is on, or null. */
    static PatchSettings patchOf(Setting setting) {
        for (PatchSettings patch : Patches.included()) {
            if (setting == patch.master || patch.settings().contains(setting)) return patch;
        }
        return null;
    }

    // region Liquid Glass

    /** The navigation bar over songs scrolling past: lightweight glass, or full glass with its lens gliding. */
    private static final class Glass extends Art {
        private final Spring full = smooth(0f), lens = spring(0f, 120f, 0.78f);
        private int tab;
        /** Jelly mode's demo: the song bar coming out of the tab bar, or fading in with it off. */
        private final Melt out = new Melt();
        private final Goo goo = new Goo();
        private final GooPath melted = new GooPath();
        private long lastOut;
        private float sinceOut;
        private final Runnable next = new Runnable() {
            @Override
            public void run() {
                tab = (tab + 1) % 4;
                lens.to(tab);
                postDelayed(this, 2200);
            }
        };

        Glass(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        @Override
        protected void update(Setting s) {
            full.to(pick(Patches.GLASS_STYLE) == 1 ? 1f : 0f);
            if (demo != Patches.JELLY || s == null) return;
            out.spring.snap(0f);
            sinceOut = 0f;
        }

        /** Jelly mode's demo: the tab bar with the song bar on its way out of it. */
        private void songBar(float cx, float top, float width, float height) {
            long now = SystemClock.uptimeMillis();
            float dt = Math.min(1f / 30f, (now - lastOut) / 1000f), before = 0.35f, sh = 48f;
            lastOut = now;
            sinceOut += dt;
            boolean melts = on(Patches.JELLY);
            out.spring.target = sinceOut > before ? 1f : 0f;
            if (!animating()) out.spring.snap(1f);
            else if (melts) out.step(dt);
            float p = melts ? out.value() : 1f, cy = top + height / 2f, q = Melt.thin(p, 0.3f);
            float y = lerp(cy, top - 8f - sh / 2f, Melt.way(p, 0.97f)), half = width / 2f * lerp(0.8f, 1f, Melt.smooth(p / Melt.LET));
            goo.clear();
            goo.add(cx, cy, width / 2f, height / 2f, 0f, 0f);
            float shown = melts ? 1f : Melt.ramp(sinceOut, before, before + 0.15f);
            if (p > 0.02f && shown > 0.5f) {
                goo.add(cx, y, half, sh / 2f, JellyFeel.Melting.FLOW * Math.min(1f, q / 0.3f), 0f);
                Melt.neck(goo, y + sh / 2f, top, cx, q, 220f, JellyFeel.Melting.WIDE_WAIST, 14f, JellyFeel.Melting.FLOW, 0.5f, true, 0f);
            }
            melted.trace(goo, 0f, 3f);
        }

        @Override
        protected boolean moves() {
            return animating();
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f, f = full.clamped(), t = time();
            glow(c, cx, 160f, 150f, patch.color, 1f);
            // Songs scrolling by behind the bar, faded at the sides.
            float size = 74f, gap = 12f, step = size + gap, shift = (t * 18f) % step;
            c.save();
            for (int row = 0; row < 2; row++) {
                float top = 86f + row * (size + gap);
                for (int i = -1; i < (int) (w / step) + 2; i++) {
                    float l = i * step - (row == 0 ? shift : step - shift);
                    float edge = Math.min(1f, Math.min(l + size, w - l) / 60f);
                    cover(c, l, top, size, 12f, i * 2 + row * 3 + (int) ((row == 0 ? t * 18f : -t * 18f) / step), Math.max(0f, edge) * 0.8f);
                }
            }
            c.restore();
            // The bar: a pill floating over them.
            float bw = Math.min(330f, w - 40f), bh = 64f, top = 196f, l = cx - bw / 2f;
            rect.set(l, top, l + bw, top + bh);
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(mix(0xE61C1C1E, 0x661C1C1E, f));
            paint.setShadowLayer(22f, 0f, 10f, 0x99000000);
            boolean jelly = demo == Patches.JELLY;
            if (jelly) {
                songBar(cx, top, bw, bh);
                c.drawPath(melted.path, paint);
            } else {
                c.drawRoundRect(rect, bh / 2f, bh / 2f, paint);
            }
            paint.clearShadowLayer();
            // Full glass: a bright rim and a sheen along the top.
            if (f > 0.01f) {
                paint.setShader(new LinearGradient(0, top, 0, top + bh, withAlpha(0x4DFFFFFF, f), 0x00FFFFFF, Shader.TileMode.CLAMP));
                c.drawRoundRect(rect, bh / 2f, bh / 2f, paint);
                paint.setShader(null);
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1f + f * 0.6f);
            paint.setColor(mix(0x26FFFFFF, 0x80FFFFFF, f));
            if (jelly) c.drawPath(melted.path, paint);
            else c.drawRoundRect(rect, bh / 2f, bh / 2f, paint);
            paint.setStyle(Paint.Style.FILL);
            // The selection: still on Home when lightweight, gliding from tab to tab as a lens when full.
            float cell = (bw - 16f) / 4f;
            float at = lerp(0f, lens.x, f);
            float sl = l + 8f + at * cell;
            rect.set(sl, top + 7f, sl + cell, top + bh - 7f);
            paint.setColor(mix(0x33FFFFFF, 0x40FFFFFF, f));
            c.drawRoundRect(rect, (bh - 14f) / 2f, (bh - 14f) / 2f, paint);
            if (f > 0.01f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1f);
                paint.setColor(withAlpha(0x99FFFFFF, f));
                c.drawRoundRect(rect, (bh - 14f) / 2f, (bh - 14f) / 2f, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            String[] icons = {"home", "play", "compass", "list"};
            for (int i = 0; i < 4; i++) {
                float x = l + 8f + cell * (i + 0.5f);
                boolean selected = Math.abs(at - i) < 0.5f;
                icon(c, icons[i], x, top + bh / 2f, 24f, 0xFFFFFFFF, 2f, selected ? 1f : 0.7f);
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (animating()) postDelayed(next, 2200);
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(next);
            super.onDetachedFromWindow();
        }
    }

    // endregion

    // region Ask Music

    /** The top bar and Home: the sparkle button and the Ask Music banner fold away while hidden. */
    private static final class Ask extends Art {
        private final Spring shown = smooth(1f);

        Ask(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        @Override
        protected void update(Setting s) {
            shown.to(patchOn() ? 0f : 1f);
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f, s = shown.clamped();
            glow(c, cx, 150f, 150f, patch.color, 0.8f);
            float sw = Math.min(330f, w - 40f), l = cx - sw / 2f, top = 62f;
            box(c, l, top, l + sw, 250f, 26f, SCREEN);
            // The top bar: the logo, then the sparkle (it shrinks away), search and the profile picture.
            paint.setColor(RED);
            c.drawCircle(l + 30f, top + 30f, 10f, paint);
            icon(c, "play", l + 30f, top + 30f, 12f, 0xFFFFFFFF, 2.6f, 1f);
            text.setTextAlign(Paint.Align.LEFT);
            say(c, "Music", l + 46f, top + 36f, 17f, 0xFFFFFFFF, true);
            text.setTextAlign(Paint.Align.CENTER);
            float right = l + sw - 26f;
            paint.setColor(0xFF8E8E93);
            c.drawCircle(right, top + 30f, 12f, paint);
            icon(c, "search", right - 38f, top + 30f, 22f, 0xFFFFFFFF, 2f, 1f);
            float sparkX = right - 38f - 38f * s;
            c.save();
            c.scale(s, s, sparkX, top + 30f);
            icon(c, "sparkle", sparkX, top + 30f, 22f, 0xFFFFFFFF, 2f, s);
            c.restore();
            // The Ask Music banner on Home, folding up.
            float bh = 54f * s, bt = top + 58f;
            if (bh > 1f) {
                c.save();
                c.clipRect(l, bt, l + sw, bt + bh);
                box(c, l + 14f, bt, l + sw - 14f, bt + 54f, 16f, withAlpha(0xFF2A2A2E, s));
                paint.setShader(new LinearGradient(l + 14f, bt, l + sw - 14f, bt, withAlpha(0x667C4DFF, s), withAlpha(0x44FF4E8A, s), Shader.TileMode.CLAMP));
                rect.set(l + 14f, bt, l + sw - 14f, bt + 54f);
                c.drawRoundRect(rect, 16f, 16f, paint);
                paint.setShader(null);
                icon(c, "sparkle", l + 40f, bt + 27f, 22f, 0xFFFFFFFF, 2f, s);
                words(c, l + 62f, bt + 21f, 110f, 9f, withAlpha(0xE6FFFFFF, s));
                words(c, l + 62f, bt + 36f, 160f, 7f, withAlpha(0x80FFFFFF, s));
                c.restore();
            }
            // What follows moves up into its room.
            float y = bt + bh + 12f;
            for (int i = 0; i < 4; i++) {
                box(c, l + 14f + i * 74f, y, l + 14f + i * 74f + 64f, y + 26f, 13f, i == 0 ? 0xFFFFFFFF : 0xFF2A2A2E);
            }
            for (int i = 0; i < 3; i++) cover(c, l + 14f + i * 104f, y + 38f, 94f, 10f, i + 1, 1f);
        }
    }

    // endregion

    // region Player color

    /** The player and its Up next and Lyrics sheet: its color follows each song, or stays the one chosen. */
    private static final class PlayerColor extends Art {
        private final Spring keep = smooth(0f), queueKeep = smooth(0f), lyricsKeep = smooth(0f);
        private int song;
        private final Runnable next = new Runnable() {
            @Override
            public void run() {
                song++;
                invalidate();
                postDelayed(this, 2600);
            }
        };
        private static final int[] SONG = {0xFF6A3093, 0xFF1F6F8B, 0xFF89216B, 0xFF146B4A, 0xFF9A5B00};

        PlayerColor(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        @Override
        protected void update(Setting s) {
            keep.to(on(Patches.PLAYER_COLOR_ENABLED) ? 1f : 0f);
            queueKeep.to(on(Patches.QUEUE_COLOR_SETTING) ? 1f : 0f);
            lyricsKeep.to(on(Patches.LYRICS_COLOR_SETTING) ? 1f : 0f);
        }

        @Override
        protected boolean moves() {
            return animating();
        }

        /** The color chosen: YouTube Music's own, black, dark gray or the custom one. */
        private int chosen() {
            int i = pick(Patches.PLAYER_BACKGROUND);
            return i == 0 ? PlayerColorPatch.youTubeMusicDefault() : i == 1 ? 0xFF000000 : i == 2
                    ? SystemColors.GREY_DARK_CARD : PlayerColorPatch.custom(num(Patches.CUSTOM_HUE), num(Patches.CUSTOM_SHADE));
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f, t = time();
            // The song's color, easing from one song's to the next.
            float into = Math.min(1f, (t % 2.6f) / 0.9f);
            int songColor = mix(SONG[Math.floorMod(song - 1, SONG.length)], SONG[song % SONG.length], into);
            int kept = chosen();
            int player = mix(songColor, kept, keep.clamped());
            glow(c, cx, 150f, 150f, player | 0xFF000000, 1f);
            float pw = 196f, l = cx - pw / 2f, top = 40f, bottom = 270f;
            box(c, l, top, l + pw, bottom, 24f, player);
            paint.setShader(new LinearGradient(0, top, 0, bottom, 0x00000000, 0x66000000, Shader.TileMode.CLAMP));
            rect.set(l, top, l + pw, bottom);
            c.drawRoundRect(rect, 24f, 24f, paint);
            paint.setShader(null);
            cover(c, cx - 56f, top + 22f, 112f, 10f, song, 1f);
            words(c, l + 26f, top + 152f, 110f, 9f, 0xE6FFFFFF);
            words(c, l + 26f, top + 168f, 70f, 7f, 0x80FFFFFF);
            box(c, l + 26f, top + 184f, l + pw - 26f, top + 187f, 2f, 0x4DFFFFFF);
            box(c, l + 26f, top + 184f, l + 26f + (pw - 52f) * ((t % 9f) / 9f), top + 187f, 2f, 0xFFFFFFFF);
            // The sheet under it: Up next and Lyrics, each in its own color.
            float st = bottom - 26f;
            int queue = mix(mix(songColor, 0xFF000000, 0.25f), kept, queueKeep.clamped());
            int lyrics = mix(mix(songColor, 0xFF000000, 0.25f), kept, lyricsKeep.clamped());
            box(c, l - 30f, st, cx - 2f, st + 40f, 14f, queue);
            box(c, cx + 2f, st, l + pw + 30f, st + 40f, 14f, lyrics);
            say(c, "UP NEXT", (l - 30f + cx) / 2f, st + 25f, 12f, 0xFFFFFFFF, true);
            say(c, "LYRICS", (cx + l + pw + 30f) / 2f, st + 25f, 12f, 0xFFFFFFFF, true);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (animating()) postDelayed(next, 2600);
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(next);
            super.onDetachedFromWindow();
        }
    }

    // endregion

    // region Player

    /**
     * The full player (the album art, the buttons under it, the seek bar and times, the controls),
     * or, for the mini player's options, the mini player, or, for the fades, the song's volume.
     */
    private static final class Player extends Art {
        private final Spring art = smooth(1f), size = smooth(1f), labels = smooth(1f), dislike = smooth(1f),
                bar = smooth(3f), timeSize = smooth(11f), bold = smooth(0f), miniArt = smooth(1f), miniSize = smooth(1f),
                stays = smooth(1f), fadeIn = smooth(0f), fadeOut = smooth(0f), depth = smooth(1f),
                buttons = smooth(1f), square = smooth(0f), queueCover = smooth(36f), save = smooth(0f), speed = smooth(0f), record = smooth(0f);

        Player(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        private final Path shape = new Path();

        private boolean mini() {
            return demo == Patches.HIDE_MINI_COVER || demo == Patches.MINI_COVER_SIZE || demo == Patches.MINI_SEEK
                    || demo == Patches.MINI_DRAG_SEEK || demo == Patches.MINI_SAVE
                    || demo == Patches.MINI_SPIN;
        }

        /** What a long press does, in the mini player. */
        private boolean held() {
            return demo == Patches.MINI_SEEK || demo == Patches.HOLD_TO_SEEK || demo == Patches.HIDE_SEEK_NOTICE;
        }

        private boolean starts() {
            return demo == Patches.AUTO_PLAY_BLUETOOTH || demo == Patches.AUTO_PLAY_WIRED || demo == Patches.AUTO_PLAY_OPEN;
        }

        private boolean fades() {
            return demo == Patches.FADE_IN || demo == Patches.FADE_OUT || demo == Patches.FADE_DEPTH
                    || demo == Patches.FADE_OUTPUT;
        }

        @Override
        protected void update(Setting s) {
            art.to(on(Patches.HIDE_PLAYER_COVER) ? 0f : 1f);
            size.to(new float[]{1f, 0.9f, 0.8f, 0.7f}[Math.max(0, Math.min(3, pick(Patches.COVER_SIZE)))]);
            square.to(on(Patches.SQUARE_ART) ? 1f : 0f);
            labels.to(on(Patches.ICON_ONLY) ? 0f : 1f);
            dislike.to(on(Patches.HIDE_DISLIKE) ? 0f : 1f);
            bar.to(new float[]{3f, 5f, 7f}[Math.max(0, Math.min(2, pick(Patches.PROGRESS_BAR)))]);
            timeSize.to(new float[]{11f, 13f, 15f}[Math.max(0, Math.min(2, pick(Patches.TIME_SIZE)))]);
            bold.to(on(Patches.TIME_BOLD) ? 1f : 0f);
            miniArt.to(on(Patches.HIDE_MINI_COVER) ? 0f : 1f);
            miniSize.to(new float[]{0.8f, 1f, 1.25f}[Math.max(0, Math.min(2, pick(Patches.MINI_COVER_SIZE)))]);
            stays.to(on(Patches.KEEP_ON_MIX) ? 1f : 0f);
            fadeIn.to(new float[]{0f, 1f, 2f, 3f, 5f}[Math.max(0, Math.min(4, pick(Patches.FADE_IN)))]);
            fadeOut.to(new float[]{0f, 2f, 3f, 5f, 8f}[Math.max(0, Math.min(4, pick(Patches.FADE_OUT)))]);
            buttons.to(new float[]{0.8f, 1f, 1.15f}[Math.max(0, Math.min(2, pick(Patches.BUTTON_SIZE)))]);
            queueCover.to(new float[]{36f, 42f, 48f, 54f}[Math.max(0, Math.min(3, pick(Patches.QUEUE_COVER_SIZE)))]);
            save.to(on(Patches.MINI_SAVE) ? 1f : 0f);
            record.to(on(Patches.MINI_SPIN) ? 1f : 0f);
            speed.to(on(Patches.SPEED_BUTTON) ? 1f : 0f);
            depth.to(new float[]{0.35f, 0.65f, 1f}[Math.max(0, Math.min(2, pick(Patches.FADE_DEPTH)))]);
        }

        @Override
        protected boolean moves() {
            return animating();
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f;
            glow(c, cx, 150f, 150f, patch.color, 0.9f);
            if (mini() || held()) {
                paintMini(c, cx);
            } else if (fades()) {
                paintFades(c, cx);
            } else if (demo == Patches.KEEP_ON_MIX) {
                paintMix(c, cx);
            } else if (demo == Patches.QUEUE_COVER_SIZE) {
                paintQueue(c, cx);
            } else if (starts()) {
                paintStart(c, cx);
            } else {
                if (demo == Patches.TITLE_ALBUM) {
                    // The buttons end at the player's edge, not beside the album's page.
                    c.save();
                    shape.reset();
                    shape.addRoundRect(cx - 120f, 22f, cx + 120f, 296f, 26f, 26f, Path.Direction.CW);
                    c.clipPath(shape);
                    paintPlayer(c, cx);
                    c.restore();
                    paintAlbum(c, cx);
                } else {
                    paintPlayer(c, cx);
                }
            }
        }

        /** A tap on the title, then the album's page over the player. */
        private void paintAlbum(Canvas c, float cx) {
            float cycle = time() % 3.4f, l = cx - 120f, r = cx + 120f;
            float ring = (cycle - 0.4f) / 0.4f;
            if (ring > 0f && ring < 1f) {
                paint.setColor(withAlpha(0x99FFFFFF, 1f - ring));
                c.drawCircle(l + 66f, 148f, 8f + 16f * ring, paint);
            }
            if (!on(Patches.TITLE_ALBUM) || cycle < 0.8f) return;
            float up = Math.min(1f, (cycle - 0.8f) / 0.35f) * Math.min(1f, (3.4f - cycle) / 0.35f);
            up = up * up * (3f - 2f * up);
            c.save();
            shape.reset();
            shape.addRoundRect(l, 22f, r, 296f, 26f, 26f, Path.Direction.CW);
            c.clipPath(shape);
            c.translate(0f, 274f * (1f - up));
            box(c, l, 22f, r, 296f, 26f, 0xFF1C1C1E);
            cover(c, l + 18f, 40f, 72f, 10f, 0, 1f);
            words(c, l + 104f, 62f, 100f, 10f, 0xF2FFFFFF);
            words(c, l + 104f, 80f, 64f, 7f, DIM);
            for (int i = 0; i < 6; i++) {
                float y = 140f + 26f * i;
                words(c, l + 18f, y, 8f, 7f, DIM);
                words(c, l + 40f, y, new float[]{120f, 96f, 140f, 84f, 110f, 128f}[i], 8f, 0xF2FFFFFF);
            }
            c.restore();
        }

        private void paintPlayer(Canvas c, float cx) {
            float t = time();
            float pw = 240f, l = cx - pw / 2f;
            box(c, l, 22f, l + pw, 296f, 26f, SCREEN);
            // The album art: its size, or gone, with everything under it moving up.
            float a = art.clamped(), side = 96f * size.x * a;
            float top = 38f;
            if (demo == Patches.SQUARE_ART) {
                // Across the top of the screen, fading out above the title, or framed.
                float s = square.clamped();
                c.save();
                shape.reset();
                shape.addRoundRect(l, 22f, l + pw, 296f, 26f, 26f, Path.Direction.CW);
                c.clipPath(shape);
                cover(c, lerp(l, cx - 48f, s), lerp(22f, top, s), lerp(pw, 96f, s), 10f * s, 0, 1f);
                if (s < 1f) {
                    paint.setShader(new LinearGradient(0, 74f, 0, 140f, SCREEN & 0xFFFFFF, SCREEN, Shader.TileMode.CLAMP));
                    paint.setAlpha(Math.round(255 * (1f - s)));
                    c.drawRect(l, 74f, l + pw, 296f, paint);
                    paint.setShader(null);
                    paint.setAlpha(255);
                }
                c.restore();
            } else if (demo == Patches.COVER_DOUBLE_TAP) {
                // Two taps on the middle, then the video, wide, in the art's place.
                float cycle = t % 3f;
                float video = on(Patches.COVER_DOUBLE_TAP) && cycle > 0.9f ? 1f : 0f;
                cover(c, cx - side / 2f - 34f * video, top + 16f * video, side + 68f * video, 10f, video > 0f ? 2 : 0, video > 0f ? 0f : a);
                if (video > 0f) {
                    box(c, cx - 86f, top, cx + 86f, top + 96f, 10f, 0xFF35356B);
                    icon(c, "play", cx + 1f, top + 48f, 26f, 0xFFFFFFFF, 2.4f, 1f);
                }
                for (int i = 0; i < 2; i++) {
                    float ring = (cycle - 0.4f - 0.25f * i) / 0.35f;
                    if (ring <= 0f || ring >= 1f) continue;
                    paint.setColor(withAlpha(0x99FFFFFF, 1f - ring));
                    c.drawCircle(cx, top + 48f, 8f + 16f * ring, paint);
                }
            } else {
                cover(c, cx - side / 2f, top + (96f - 96f * size.x) * a / 2f, side, 10f, 0, a);
            }
            float speedShown = speed.clamped();
            if (speedShown > 0.01f) {
                text.setTextAlign(Paint.Align.CENTER);
                say(c, "1.5×", l + 28f, 48f, 13f, withAlpha(0xFFFFFFFF, speedShown), true);
            }
            float y = top + 96f * a + 14f;
            words(c, l + 22f, y, 120f, 10f, 0xF2FFFFFF);
            words(c, l + 22f, y + 16f, 76f, 7f, DIM);
            // The buttons under it: with their names or icons only; dislike can go.
            y += 34f;
            String[] kinds = {"like", "dislike", "save", "share"};
            float x = l + 18f;
            float lab = labels.clamped();
            for (int i = 0; i < kinds.length; i++) {
                float shown = i == 1 ? dislike.clamped() : 1f;
                if (shown <= 0.01f) continue;
                float bw = (30f + 34f * lab) * shown;
                box(c, x, y, x + bw, y + 26f, 13f, withAlpha(0xFF2E2E30, shown));
                icon(c, kinds[i], x + 15f * shown, y + 13f, 15f, 0xFFFFFFFF, 2f, shown);
                if (lab > 0.05f) words(c, x + 28f, y + 13f, 26f * lab * shown, 6f, withAlpha(DIM, lab * shown));
                x += bw + 6f * shown;
            }
            // The seek bar and the times, at their size and weight.
            y += 42f;
            float p = (t % 12f) / 12f, bh = bar.x;
            box(c, l + 22f, y - bh / 2f, l + pw - 22f, y + bh / 2f, bh / 2f, 0x4DFFFFFF);
            box(c, l + 22f, y - bh / 2f, l + 22f + (pw - 44f) * p, y + bh / 2f, bh / 2f, played());
            paint.setColor(played());
            c.drawCircle(l + 22f + (pw - 44f) * p, y, bh / 2f + 3f, paint);
            text.setFakeBoldText(bold.x > 0.5f);
            text.setTextAlign(Paint.Align.LEFT);
            int sec = (int) (p * 214);
            say(c, String.format(java.util.Locale.ROOT, "%d:%02d", sec / 60, sec % 60), l + 22f, y + 12f + timeSize.x, timeSize.x, DIM, bold.x > 0.5f);
            text.setTextAlign(Paint.Align.RIGHT);
            say(c, "3:34", l + pw - 22f, y + 12f + timeSize.x, timeSize.x, DIM, bold.x > 0.5f);
            text.setTextAlign(Paint.Align.CENTER);
            text.setFakeBoldText(false);
            // The controls.
            float cy = y + 30f + timeSize.x;
            c.save();
            c.scale(buttons.x, buttons.x, cx, cy);
            if (demo == Patches.FULL_PLAYER_SEEK && on(Patches.FULL_PLAYER_SEEK)) {
                float hold = (t % 1.2f) / 1.2f;
                paint.setColor(withAlpha(0x66FFFFFF, 1f - hold));
                c.drawCircle(cx + 62f, cy, 12f + 14f * hold, paint);
            }
            drawSkip(c, cx - 62f, cy, -1);
            drawSkip(c, cx + 62f, cy, 1);
            paint.setColor(0xFFFFFFFF);
            c.drawCircle(cx, cy, 22f, paint);
            icon(c, "play", cx + 1f, cy, 20f, 0xFF000000, 2.6f, 1f);
            c.restore();
        }

        /** The color of what has played. */
        private int played() {
            return SeekBarColor.color(pick(Patches.SEEK_BAR_COLOR), 0xFFFFFFFF);
        }

        /** Up next, its covers at the size chosen. */
        private void paintQueue(Canvas c, float cx) {
            float pw = 260f, l = cx - pw / 2f, side = queueCover.x;
            box(c, l, 30f, l + pw, 286f, 26f, SCREEN);
            box(c, cx - 16f, 40f, cx + 16f, 44f, 2f, 0x66FFFFFF);
            float y = 58f;
            for (int i = 0; i < 6 && y + side < 282f; i++) {
                cover(c, l + 16f, y, side, 6f, i, 1f);
                words(c, l + 28f + side, y + side / 2f - 6f, 110f, 8f, 0xE6FFFFFF);
                words(c, l + 28f + side, y + side / 2f + 8f, 70f, 6f, DIM);
                y += side + 10f;
            }
        }

        /** Headphones (or the app) arrive, and the last song goes on. */
        private void paintStart(Canvas c, float cx) {
            float cycle = time() % 3.4f, in = Math.min(1f, cycle / 0.6f);
            in = in * in * (3f - 2f * in);
            Setting which = demo;
            boolean plays = on((BooleanSetting) which) && cycle > 0.9f;
            float mw = Math.min(300f, w - 50f), l = cx - mw / 2f, top = 150f;
            box(c, l, top, l + mw, top + 64f, 16f, 0xFF2A2A2E);
            cover(c, l + 10f, top + 10f, 44f, 6f, 2, 1f);
            words(c, l + 66f, top + 25f, 104f, 9f, 0xF2FFFFFF);
            words(c, l + 66f, top + 40f, 66f, 7f, DIM);
            icon(c, which == Patches.AUTO_PLAY_OPEN ? "tabs" : "volume", cx, lerp(60f, 100f, in), 34f,
                    withAlpha(0xFFFFFFFF, in), 2.2f, 0.6f);
            if (plays) {
                for (int i = 0; i < 3; i++) {
                    float bar = 8f + 7f * (float) Math.sin(time() * 9.0 + i * 2.1);
                    box(c, l + mw - 40f + i * 8f, top + 32f - bar, l + mw - 36f + i * 8f, top + 32f + bar, 2f, 0xFFFFFFFF);
                }
            } else {
                icon(c, "play", l + mw - 30f, top + 32f, 20f, 0xFFFFFFFF, 2.4f, 1f);
            }
        }

        /** A next (1) or previous (-1) button: a triangle and a bar. */
        private void drawSkip(Canvas c, float x, float y, int dir) {
            Path p = new Path();
            p.moveTo(x - 7f * dir, y - 8f);
            p.lineTo(x + 5f * dir, y);
            p.lineTo(x - 7f * dir, y + 8f);
            p.close();
            paint.setColor(0xFFFFFFFF);
            paint.setStyle(Paint.Style.FILL);
            c.drawPath(p, paint);
            c.drawRect(x + (dir > 0 ? 6f : -8f), y - 8f, x + (dir > 0 ? 8f : -6f), y + 8f, paint);
        }

        private void paintMini(Canvas c, float cx) {
            float t = time();
            float mw = Math.min(330f, w - 40f), l = cx - mw / 2f, top = 128f, mh = 64f;
            box(c, l, top, l + mw, top + mh, 16f, 0xFF2A2A2E);
            float a = miniArt.clamped(), side = 44f * miniSize.x * a;
            float round = record.clamped();
            if (round <= 0f || side <= 0.5f) {
                cover(c, l + 10f, top + (mh - side) / 2f, side, 6f, 2, a);
            } else {
                // A record in the song's progress, turning.
                float ccx = l + 10f + side / 2f, ccy = top + mh / 2f, disc = side - 8f * round;
                c.save();
                c.rotate(t * 30f % 360f * round, ccx, ccy);
                cover(c, ccx - disc / 2f, ccy - disc / 2f, disc, lerp(6f, disc / 2f, round), 2, a);
                c.restore();
                float r = side / 2f - 1f;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2f);
                paint.setColor(withAlpha(0x4DFFFFFF, a * round));
                c.drawCircle(ccx, ccy, r, paint);
                paint.setColor(withAlpha(played(), a * round));
                rect.set(ccx - r, ccy - r, ccx + r, ccy + r);
                c.drawArc(rect, -90f, 360f * (t % 10f) / 10f, false, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            float wl = l + 10f + side + 12f * Math.max(a, 0.3f);
            words(c, wl, top + 25f, 104f, 9f, 0xF2FFFFFF);
            words(c, wl, top + 40f, 66f, 7f, DIM);
            drawSkip(c, l + mw - 30f, top + mh / 2f, 1);
            icon(c, "play", l + mw - 66f, top + mh / 2f, 20f, 0xFFFFFFFF, 2.4f, 1f);
            // Progress along the bottom; a press or a drag seeks.
            float p = (t % 10f) / 10f;
            box(c, l + 12f, top + mh - 4f, l + mw - 12f, top + mh - 2f, 1f, 0x4DFFFFFF);
            box(c, l + 12f, top + mh - 4f, l + 12f + (mw - 24f) * p, top + mh - 2f, 1f, played());
            float saves = save.clamped();
            if (saves > 0.01f) icon(c, "save", l + mw - 100f, top + mh / 2f, 20f, 0xFFFFFFFF, 2f, saves);
            if (demo == Patches.HOLD_TO_SEEK || demo == Patches.HIDE_SEEK_NOTICE) {
                // Held: one skip, or one after another, each adding up.
                boolean goesOn = on(Patches.HOLD_TO_SEEK);
                float held = t % 3f;
                int skips = goesOn ? Math.min(4, 1 + (int) (held / 0.6f)) : 1;
                float ring = goesOn ? held % 0.6f / 0.6f : Math.min(1f, held / 0.6f);
                paint.setColor(withAlpha(0x66FFFFFF, 1f - ring));
                c.drawCircle(l + mw - 30f, top + mh / 2f, 14f + 18f * ring, paint);
                if (!on(Patches.HIDE_SEEK_NOTICE)) {
                    int step = pick(Patches.MINI_SEEK) == 0 ? 10 : 5 * pick(Patches.MINI_SEEK);
                    say(c, "+" + step * skips + " s", l + mw - 40f, top - 14f, 14f, 0xFFFFFFFF, true);
                }
            }
            if (demo == Patches.MINI_SEEK && pick(Patches.MINI_SEEK) > 0) {
                float hold = (t % 2f) / 2f;
                paint.setColor(withAlpha(0x66FFFFFF, 1f - hold));
                c.drawCircle(l + mw - 30f, top + mh / 2f, 14f + 18f * hold, paint);
                say(c, "+" + Patches.MINI_SEEK.labels[pick(Patches.MINI_SEEK)], l + mw - 30f, top - 14f, 14f, 0xFFFFFFFF, true);
            }
            if (demo == Patches.MINI_DRAG_SEEK && on(Patches.MINI_DRAG_SEEK)) {
                float drag = 0.5f + 0.4f * (float) Math.sin(t * 2.2);
                float fx = l + 12f + (mw - 24f) * drag;
                paint.setColor(0xFFFFFFFF);
                c.drawCircle(fx, top + mh - 3f, 6f, paint);
                paint.setColor(0x33FFFFFF);
                c.drawCircle(fx, top + mh + 14f, 14f, paint);
            }
        }

        private void paintFades(Canvas c, float cx) {
            float gw = Math.min(320f, w - 50f), l = cx - gw / 2f, base = 230f, top = 90f, song = 30f;
            box(c, l - 14f, 60f, l + gw + 14f, 262f, 22f, SCREEN);
            // The volume over a 30 s song: rising for the fade in, falling for the fade out.
            Path env = new Path();
            float low = 1f - depth.x;
            for (int i = 0; i <= 120; i++) {
                float s = song * i / 120f;
                float v = 1f;
                if (fadeIn.x > 0.05f && s < fadeIn.x) v = Math.min(v, low + (1f - low) * s / fadeIn.x);
                if (fadeOut.x > 0.05f && s > song - fadeOut.x) v = Math.min(v, low + (1f - low) * (song - s) / fadeOut.x);
                float x = l + gw * i / 120f, y = base - (base - top) * v;
                if (i == 0) env.moveTo(x, y);
                else env.lineTo(x, y);
            }
            Path fill = new Path(env);
            fill.lineTo(l + gw, base);
            fill.lineTo(l, base);
            fill.close();
            paint.setShader(new LinearGradient(0, top, 0, base, withAlpha(patch.color, 0.55f), withAlpha(patch.color, 0.05f), Shader.TileMode.CLAMP));
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFF000000);
            c.drawPath(fill, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3f);
            paint.setColor(0xFFFFFFFF);
            c.drawPath(env, paint);
            paint.setStyle(Paint.Style.FILL);
            // Where the song is, going round.
            float p = (time() % 6f) / 6f;
            box(c, l + gw * p - 1f, top - 6f, l + gw * p + 1f, base, 1f, 0x80FFFFFF);
            icon(c, "volume", l + 4f, 78f, 18f, 0xFFFFFFFF, 2f, 0.8f);
        }

        private void paintMix(Canvas c, float cx) {
            float pw = 240f, l = cx - pw / 2f, t = time();
            box(c, l, 24f, l + pw, 286f, 26f, SCREEN);
            // A Mix opened: its songs, then the player rising over them; with the switch on it stays up.
            for (int i = 0; i < 5; i++) {
                float y = 44f + i * 46f;
                cover(c, l + 16f, y, 36f, 6f, i, 1f);
                words(c, l + 62f, y + 12f, 110f, 8f, 0xE6FFFFFF);
                words(c, l + 62f, y + 26f, 70f, 6f, DIM);
            }
            float cycle = t % 3f;
            float up = cycle < 0.6f ? cycle / 0.6f : cycle < 2.2f ? 1f : 1f - Math.min(1f, (cycle - 2.2f) / 0.5f) * (1f - stays.clamped());
            up = up * up * (3f - 2f * up);
            float top = lerp(286f, 34f, up);
            if (top < 284f) {
                box(c, l, top, l + pw, 286f, 26f, 0xFF2A2A2E);
                cover(c, cx - 50f, top + 24f, 100f, 10f, 0, 1f);
                words(c, cx - 50f, top + 146f, 100f, 9f, 0xE6FFFFFF);
            }
        }
    }

    // endregion

    // region Notification

    /** The playback notification: its album art (or a color instead) and its buttons, with repeat or not. */
    private static final class Notification extends Art {
        private final Spring art = smooth(1f), repeat = smooth(1f);

        Notification(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        @Override
        protected void update(Setting s) {
            art.to(on(Patches.NOTIFICATION_HIDE_ART) ? 0f : 1f);
            repeat.to(on(Patches.NOTIFICATION_REPEAT) ? 1f : 0f);
        }

        /** The color in place of the art: System, Album color, Black or Dark gray. */
        private int stand() {
            switch (pick(Patches.NOTIFICATION_ART_COLOR)) {
                case 0:
                    return 0xFF3A3A3C;
                case 1:
                    return 0xFF6A3093;
                case 2:
                    return 0xFF000000;
                default:
                    return SystemColors.GREY_DARK_CARD;
            }
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f, a = art.clamped();
            glow(c, cx, 150f, 150f, patch.color, 0.8f);
            float nw = Math.min(330f, w - 36f), l = cx - nw / 2f, top = 72f, nh = 156f;
            int bg = mix(stand(), 0xFF2B2B30, a);
            box(c, l, top, l + nw, top + nh, 26f, bg);
            // Its head: the app's icon and name.
            paint.setColor(RED);
            c.drawCircle(l + 24f, top + 24f, 9f, paint);
            icon(c, "play", l + 24f, top + 24f, 10f, 0xFFFFFFFF, 2.6f, 1f);
            text.setTextAlign(Paint.Align.LEFT);
            say(c, "YouTube Music", l + 40f, top + 28f, 12f, DIM, false);
            text.setTextAlign(Paint.Align.CENTER);
            words(c, l + 20f, top + 56f, 140f, 11f, 0xF2FFFFFF);
            words(c, l + 20f, top + 74f, 90f, 8f, DIM);
            // The album art, at the right; hidden, the color stands in.
            cover(c, l + nw - 96f, top + 18f, 76f, 12f, 0, a);
            // The buttons: Repeat where Like was (one or the other in the same place), then previous, play, next.
            float by = top + nh - 34f;
            float gap = (nw - 68f) / 3f;
            float x0 = l + 34f, r = repeat.clamped();
            c.save();
            c.scale(0.6f + 0.4f * (1f - r), 0.6f + 0.4f * (1f - r), x0, by);
            icon(c, "like", x0, by, 20f, 0xFFFFFFFF, 2f, 1f - r);
            c.restore();
            c.save();
            c.scale(0.6f + 0.4f * r, 0.6f + 0.4f * r, x0, by);
            icon(c, "repeat", x0, by, 20f, 0xFFFFFFFF, 2f, r);
            c.restore();
            float[] xs = {x0 + gap, x0 + gap * 2f, x0 + gap * 3f};
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFFFFFFF);
            Path p = new Path();
            p.moveTo(xs[0] + 6f, by - 7f);
            p.lineTo(xs[0] - 4f, by);
            p.lineTo(xs[0] + 6f, by + 7f);
            p.close();
            c.drawPath(p, paint);
            c.drawCircle(xs[1], by, 16f, paint);
            icon(c, "play", xs[1] + 1f, by, 14f, 0xFF000000, 2.6f, 1f);
            p.reset();
            p.moveTo(xs[2] - 6f, by - 7f);
            p.lineTo(xs[2] + 4f, by);
            p.lineTo(xs[2] - 6f, by + 7f);
            p.close();
            c.drawPath(p, paint);
        }
    }

    // endregion

    // region Lock screen art

    /** A locked phone with the playing song's art as its wallpaper, blurred behind or filling it, rain or snow over it. */
    private static final class Lock extends Art {
        private final Spring fill = smooth(0f), size = smooth(1f), place = smooth(0f), quality = smooth(0f);

        Lock(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        @Override
        protected void update(Setting s) {
            fill.to(pick(Patches.LOCK_SCREEN_ART_STYLE) == 1 ? 1f : 0f);
            size.to(num(Patches.LOCK_ART_SIZE) / 78f);
            place.to((num(Patches.LOCK_ART_PLACE) - 45) / 100f);
            quality.to(on(Patches.LOCK_ART_QUALITY) ? 1f : 0f);
        }

        @Override
        protected boolean moves() {
            return animating();
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f, f = fill.clamped(), t = time();
            glow(c, cx, 150f, 150f, patch.color, 0.9f);
            float pw = 142f, ph = 276f, l = cx - pw / 2f, top = 12f;
            box(c, l - 4f, top - 4f, l + pw + 4f, top + ph + 4f, 26f, 0xFF3A3A3C);
            c.save();
            Path clip = new Path();
            rect.set(l, top, l + pw, top + ph);
            clip.addRoundRect(rect, 22f, 22f, Path.Direction.CW);
            c.clipPath(clip);
            // Blurred backdrop: the art's colors soft behind it, the art in the middle. Fill: the art everywhere.
            paint.setShader(new LinearGradient(l, top, l + pw, top + ph, 0xFF8A4FB3, 0xFF2A1240, Shader.TileMode.CLAMP));
            paint.setColor(0xFF000000);
            c.drawRect(rect, paint);
            paint.setShader(null);
            float sharp = 104f * size.x;
            float y = Math.max(top + 4f, Math.min(top + ph - 4f - sharp, top + 160f + ph * place.x - sharp / 2f));
            float side = lerp(sharp, ph * 1.02f, f);
            cover(c, cx - side / 2f, lerp(y, top - 2f, f), side, lerp(12f, 0f, f), 0, 1f);
            float q = quality.clamped();
            if (q > 0.01f) {
                float bottom = lerp(y + sharp, top + 212f, f) - 6f;
                box(c, cx - 44f, bottom - 14f, cx + 44f, bottom, 7f, withAlpha(0xA6000000, q));
                say(c, "Opus, 141 kbps", cx, bottom - 4f, 9f, withAlpha(0xFFFFFFFF, q), true);
            }
            // The effect over it.
            int effect = pick(Patches.LOCK_EFFECT);
            if (effect == 1 || effect == 2) {
                for (int i = 0; i < 26; i++) {
                    float sx = l + (i * 37 % 142);
                    float speed = effect == 1 ? 180f : 40f;
                    float sy = top + ((i * 53 + t * speed) % ph);
                    if (effect == 1) {
                        paint.setColor(0x80FFFFFF);
                        paint.setStrokeWidth(1.2f);
                        c.drawLine(sx, sy, sx - 2f, sy + 10f, paint);
                    } else {
                        paint.setColor(0xCCFFFFFF);
                        c.drawCircle(sx + (float) Math.sin(t + i) * 4f, sy, 1.8f, paint);
                    }
                }
            } else if (effect == 3) {
                for (int i = 0; i < 12; i++) {
                    float fx = l + 12f + (i * 47 % 118) + (float) Math.sin(t * 0.8 + i) * 8f;
                    float fy = top + 40f + (i * 71 % 220) + (float) Math.cos(t * 0.6 + i * 2) * 8f;
                    float glowA = 0.5f + 0.5f * (float) Math.sin(t * 2 + i);
                    paint.setColor(withAlpha(0xFFFFE08A, 0.4f * glowA));
                    c.drawCircle(fx, fy, 5f, paint);
                    paint.setColor(withAlpha(0xFFFFF5CC, glowA));
                    c.drawCircle(fx, fy, 1.8f, paint);
                }
            }
            // The clock, over it all.
            say(c, "12:30", cx, top + 70f, 34f, 0xFFFFFFFF, true);
            c.restore();
        }
    }

    // endregion

    // region Home background

    /** Home's top: the colored background behind the chips and the first shelf, gone while hidden. */
    private static final class HomeBackground extends Art {
        private final Spring shown = smooth(1f);

        HomeBackground(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        @Override
        protected void update(Setting s) {
            shown.to(patchOn() ? 0f : 1f);
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f, s = shown.clamped();
            glow(c, cx, 150f, 150f, patch.color, 0.8f);
            float sw = Math.min(330f, w - 40f), l = cx - sw / 2f, top = 40f, bottom = 280f;
            box(c, l, top, l + sw, bottom, 26f, SCREEN);
            if (s > 0.01f) {
                paint.setShader(new LinearGradient(0, top, 0, top + 170f, new int[]{withAlpha(0xFF6A3093, s), withAlpha(0xFF2E1A47, s), 0x000F0F0F},
                        new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
                rect.set(l, top, l + sw, top + 170f);
                c.drawRoundRect(rect, 26f, 26f, paint);
                paint.setShader(null);
            }
            for (int i = 0; i < 4; i++) {
                box(c, l + 16f + i * 72f, top + 22f, l + 16f + i * 72f + 62f, top + 48f, 13f, i == 0 ? 0xFFFFFFFF : 0x33FFFFFF);
            }
            words(c, l + 16f, top + 74f, 96f, 10f, 0xF2FFFFFF);
            for (int i = 0; i < 3; i++) cover(c, l + 16f + i * 102f, top + 92f, 92f, 10f, i + 2, 1f);
            for (int i = 0; i < 2; i++) {
                float y = top + 198f + i * 20f;
                words(c, l + 16f, y, 140f - i * 40f, 8f, DIM);
            }
        }
    }

    // endregion

    // region Shelves

    /** Home's parts, top to bottom: the speed dial, the Smart downloads prompt and shelves, folding away when hidden. */
    private static final class Shelves extends Art {
        private final Spring dial = smooth(1f), smart = smooth(1f), first = smooth(1f), second = smooth(1f);

        Shelves(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        /** The shelf switch a demo shows, if it shows one. */
        private BooleanSetting shelfDemo() {
            return demo instanceof BooleanSetting && demo != Patches.HIDE_SPEED_DIAL && demo != Patches.HIDE_SMART_DOWNLOADS
                    ? (BooleanSetting) demo : null;
        }

        @Override
        protected void update(Setting s) {
            dial.to(on(Patches.HIDE_SPEED_DIAL) ? 0f : 1f);
            smart.to(on(Patches.HIDE_SMART_DOWNLOADS) ? 0f : 1f);
            BooleanSetting shelf = shelfDemo();
            first.to(shelf != null && on(shelf) ? 0f : 1f);
            second.to(1f);
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f;
            glow(c, cx, 150f, 150f, patch.color, 0.8f);
            float sw = Math.min(330f, w - 40f), l = cx - sw / 2f, top = 30f, bottom = 288f;
            box(c, l, top, l + sw, bottom, 26f, SCREEN);
            c.save();
            rect.set(l, top, l + sw, bottom);
            Path clip = new Path();
            clip.addRoundRect(rect, 26f, 26f, Path.Direction.CW);
            c.clipPath(clip);
            float y = top + 16f;
            // The speed dial: a grid of tiles.
            float d = dial.clamped();
            if (d > 0.01f) {
                for (int row = 0; row < 2; row++) {
                    for (int col = 0; col < 3; col++) {
                        float tl = l + 14f + col * ((sw - 28f) / 3f), tt = y + row * 34f * d;
                        box(c, tl, tt, tl + (sw - 28f) / 3f - 6f, tt + 28f * d, 8f, withAlpha(0xFF2A2A2E, d));
                        cover(c, tl + 2f, tt + 2f, 24f * d, 6f, row * 3 + col, d);
                    }
                }
            }
            y += 72f * d;
            // Smart downloads' prompt.
            float s = smart.clamped();
            if (s > 0.01f) {
                box(c, l + 14f, y, l + sw - 14f, y + 46f * s, 14f, withAlpha(0xFF1F2A44, s));
                icon(c, "download", l + 36f, y + 23f * s, 20f, 0xFFFFFFFF, 2f, s);
                words(c, l + 56f, y + 18f * s, 140f, 8f, withAlpha(0xE6FFFFFF, s));
                words(c, l + 56f, y + 31f * s, 90f, 6f, withAlpha(DIM, s));
            }
            y += 56f * s;
            // Shelves: a title and a row of covers; the one a demo shows folds away when hidden.
            BooleanSetting shelf = shelfDemo();
            String[] names = {shelf == null ? "Quick picks" : shelf == Patches.HIDE_YOUR_DOWNLOADS ? "Your downloads" : shelf.title, "Listen again"};
            Spring[] shelves = {first, second};
            for (int i = 0; i < 2; i++) {
                float k = shelves[i].clamped();
                if (k <= 0.01f) continue;
                text.setTextAlign(Paint.Align.LEFT);
                say(c, names[i], l + 16f, y + 14f * k, 13f, withAlpha(0xFFFFFFFF, k), true);
                text.setTextAlign(Paint.Align.CENTER);
                for (int j = 0; j < 4; j++) cover(c, l + 14f + j * 78f, y + 22f * k, 70f * k, 8f, i * 4 + j, k);
                y += 104f * k;
            }
            c.restore();
        }
    }

    // endregion

    // region Library

    /** The Library: its filter chips (the one chosen kept when you come back), and Downloads with a search field. */
    private static final class Library extends Art {
        private final Spring search = smooth(1f), remember = smooth(1f), past = smooth(1f), liked = smooth(1f);

        Library(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        @Override
        protected void update(Setting s) {
            search.to(on(Patches.SEARCH_DOWNLOADS) ? 1f : 0f);
            remember.to(on(Patches.REMEMBER_FILTER) ? 1f : 0f);
            past.to(on(Patches.HIDE_SEARCH_START) ? 0f : 1f);
            liked.to(on(Patches.HIDE_LIKED_SONGS) ? 0f : 1f);
        }

        @Override
        protected boolean moves() {
            return animating();
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f, t = time();
            glow(c, cx, 150f, 150f, patch.color, 0.8f);
            float sw = Math.min(330f, w - 40f), l = cx - sw / 2f, top = 36f, bottom = 280f;
            box(c, l, top, l + sw, bottom, 26f, SCREEN);
            if (demo == Patches.HIDE_SEARCH_START || demo == Patches.HIDE_LIKED_SONGS) {
                boolean searching = demo == Patches.HIDE_SEARCH_START;
                float y = top + 20f;
                if (searching) {
                    box(c, l + 14f, y, l + sw - 14f, y + 36f, 18f, 0xFF2A2A2E);
                    icon(c, "search", l + 34f, y + 18f, 16f, DIM, 2f, 1f);
                    words(c, l + 52f, y + 18f, 80f, 7f, 0x66FFFFFF);
                } else {
                    text.setTextAlign(Paint.Align.LEFT);
                    say(c, "Playlists", l + 16f, y + 20f, 16f, 0xFFFFFFFF, true);
                    text.setTextAlign(Paint.Align.CENTER);
                }
                y += 52f;
                for (int i = 0; i < 4 && y < bottom - 40f; i++) {
                    float shown = searching ? past.clamped() : i == 0 ? liked.clamped() : 1f;
                    if (shown > 0.01f) {
                        if (searching) icon(c, "clock", l + 34f, y + 20f, 18f, withAlpha(DIM, shown), 2f, 0f);
                        else cover(c, l + 14f, y, 40f, 6f, i, shown);
                        if (!searching && i == 0) icon(c, "like", l + 34f, y + 20f, 20f, withAlpha(0xFFFFFFFF, shown), 2f, 1f);
                        words(c, l + 64f, y + 14f, 120f - 14f * i, 8f, withAlpha(0xE6FFFFFF, shown));
                        words(c, l + 64f, y + 28f, 70f, 6f, withAlpha(DIM, shown));
                    }
                    y += 50f * (searching ? 1f : shown);
                }
                return;
            }
            // Leaving the Library and coming back, now and then: the chip chosen stays, or goes.
            float cycle = t % 4f;
            float away = cycle > 3.2f ? Math.min(1f, (cycle - 3.2f) / 0.25f) * (1f - Math.max(0f, (cycle - 3.6f) / 0.4f)) : 0f;
            boolean back = cycle < 0.15f;
            float kept = remember.clamped();
            String[] chips = {"Playlists", "Songs", "Albums", "Artists"};
            float x = l + 14f;
            for (int i = 0; i < chips.length; i++) {
                text.setTextSize(12f);
                float cw = text.measureText(chips[i]) + 24f;
                boolean chosen = i == 1;
                float sel = chosen ? (back ? kept : 1f) : 0f;
                box(c, x, top + 20f, x + cw, top + 46f, 13f, mix(0xFF2A2A2E, 0xFFFFFFFF, sel));
                say(c, chips[i], x + cw / 2f, top + 37f, 12f, mix(0xFFFFFFFF, 0xFF000000, sel), true);
                x += cw + 6f;
            }
            // Downloads, with a search field above its songs.
            float y = top + 62f;
            text.setTextAlign(Paint.Align.LEFT);
            say(c, "Downloads", l + 16f, y + 12f, 14f, 0xFFFFFFFF, true);
            text.setTextAlign(Paint.Align.CENTER);
            y += 22f;
            float s = search.clamped();
            if (s > 0.01f) {
                box(c, l + 14f, y, l + sw - 14f, y + 34f * s, 17f, withAlpha(0xFF2A2A2E, s));
                icon(c, "search", l + 34f, y + 17f * s, 16f, DIM, 2f, s);
                words(c, l + 50f, y + 17f * s, 90f, 7f, withAlpha(0x66FFFFFF, s));
            }
            y += 44f * s;
            for (int i = 0; i < 3 && y < bottom - 40f; i++) {
                cover(c, l + 14f, y, 40f, 6f, i + 1, 1f);
                words(c, l + 64f, y + 14f, 120f, 8f, 0xE6FFFFFF);
                words(c, l + 64f, y + 28f, 70f, 6f, DIM);
                y += 50f;
            }
            if (away > 0f) box(c, l, top, l + sw, bottom, 26f, withAlpha(SCREEN, away));
        }
    }

    // endregion

    // region List covers

    /** Songs in a list, their covers at the size chosen. */
    private static final class Covers extends Art {
        private final Spring size = smooth(40f);

        Covers(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        @Override
        protected void update(Setting s) {
            size.to(new float[]{40f, 48f, 56f, 64f}[Math.max(0, Math.min(3, pick(Patches.LIST_COVER_SIZE)))]);
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f, side = size.x;
            glow(c, cx, 150f, 150f, patch.color, 0.8f);
            float sw = Math.min(330f, w - 40f), l = cx - sw / 2f, top = 28f, bottom = 288f;
            box(c, l, top, l + sw, bottom, 26f, SCREEN);
            float y = top + 14f;
            for (int i = 0; i < 6 && y + side < bottom - 6f; i++) {
                cover(c, l + 14f, y, side, 6f, i, 1f);
                float mid = y + side / 2f;
                words(c, l + 24f + side, mid - 6f, 130f, 9f, 0xE6FFFFFF);
                words(c, l + 24f + side, mid + 9f, 80f, 7f, DIM);
                icon(c, "dot", l + sw - 24f, mid, 16f, DIM, 2f, 0f);
                y += side + 12f;
            }
        }
    }

    // endregion

    // region Custom logo

    /** The top of Home with the logo as set. */
    private static final class Logo extends Art {
        Logo(Activity a, PatchSettings p, Setting d) {
            super(a, p, d);
            settle();
        }

        @Override
        protected void update(Setting s) {
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f;
            glow(c, cx, 150f, 150f, patch.color, 0.8f);
            float sw = Math.min(330f, w - 40f), l = cx - sw / 2f, top = 40f, bottom = 276f;
            box(c, l, top, l + sw, bottom, 26f, SCREEN);
            LogoDrawable logo = CustomLogoPatch.drawable(getContext(), 30f * CustomLogoPatch.scale());
            int side = logo.getIntrinsicHeight(), left = Math.round(l + 18f), middle = Math.round(top + 36f);
            logo.setBounds(left, middle - side / 2, left + logo.getIntrinsicWidth(), middle + side / 2);
            logo.draw(c);
            icon(c, "search", l + sw - 60f, middle, 18f, 0xFFFFFFFF, 2f, 0f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFF7E57C2);
            c.drawCircle(l + sw - 28f, middle, 11f, paint);
            words(c, l + 18f, top + 80f, 110f, 10f, 0xE6FFFFFF);
            float cover = (sw - 36f - 20f) / 3f;
            for (int i = 0; i < 3; i++) {
                cover(c, l + 18f + i * (cover + 10f), top + 98f, cover, 8f, i, 1f);
                words(c, l + 18f + i * (cover + 10f), top + 112f + cover, cover * 0.8f, 7f, DIM);
            }
        }
    }

    // endregion

    // region Compatibility

    private static final class Compat extends Art {
        private final int clashes;

        Compat(Activity a, int clashes) {
            super(a, null, null);
            this.clashes = clashes;
        }

        @Override
        protected void update(Setting s) {
        }

        @Override
        protected boolean moves() {
            return animating();
        }

        @Override
        protected void paintArt(Canvas c) {
            float cx = w / 2f, cy = 150f, t = time();
            int color = clashes == 0 ? SystemColors.GREEN : SystemColors.ORANGE;
            glow(c, cx, cy, 150f, color, 0.9f);
            float gap = Math.min(118f, w / 2f - 56f);
            float lx = cx - gap, rx = cx + gap;
            // The link between them, with a light running along it.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4f);
            paint.setColor(withAlpha(color, 0.45f));
            c.drawLine(lx + 40f, cy, rx - 40f, cy, paint);
            paint.setStyle(Paint.Style.FILL);
            float run = (t % 2.4f) / 2.4f;
            for (int side = 0; side < 2; side++) {
                float x = side == 0 ? lerp(lx + 40f, cx - 30f, run) : lerp(rx - 40f, cx + 30f, run);
                paint.setColor(withAlpha(color, 1f - run));
                c.drawCircle(x, cy, 5f, paint);
            }
            // Morphe Patches' tile and ours.
            tile(c, lx, cy, 0xFF6B4BFF, "M");
            tile(c, rx, cy, RED, "21");
            // The shield in the middle, breathing.
            float s = 1f + 0.05f * (float) Math.sin(t * 2.2);
            paint.setColor(0xFF1C1C1E);
            paint.setShadowLayer(16f, 0f, 6f, 0x80000000);
            c.drawCircle(cx, cy, 34f * s, paint);
            paint.clearShadowLayer();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f);
            paint.setColor(color);
            c.drawCircle(cx, cy, 34f * s, paint);
            paint.setStyle(Paint.Style.FILL);
            icon(c, clashes == 0 ? "shield" : "warning", cx, cy, 30f * s, color, 2.2f, 1f);
            if (clashes > 0) say(c, Tr.n(clashes, "1 clash", "%s clashes"), cx, cy + 64f, 15f, color, true);
        }

        private void tile(Canvas c, float x, float y, int color, String mark) {
            rect.set(x - 40f, y - 40f, x + 40f, y + 40f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            paint.setShadowLayer(18f, 0f, 8f, 0x80000000);
            c.drawRoundRect(rect, 22f, 22f, paint);
            paint.clearShadowLayer();
            paint.setShader(new LinearGradient(0, y - 40f, 0, y, 0x40FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
            c.drawRoundRect(rect, 22f, 22f, paint);
            paint.setShader(null);
            say(c, mark, x, y + 10f, 28f, 0xFFFFFFFF, true);
        }
    }

    // endregion
}
