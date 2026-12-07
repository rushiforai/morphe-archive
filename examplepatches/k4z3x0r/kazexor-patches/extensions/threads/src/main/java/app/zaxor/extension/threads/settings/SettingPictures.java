/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.zaxor.extension.threads.settings;

import android.content.Context;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Logger;

/**
 * The help sheet's pictures: which rows have one, and the view that draws it in the page's colors,
 * with its labels and the line a screen reader reads, in the phone's language. The sketches
 * themselves are {@link Sketches}, drawn by {@link PicturePair}.
 */
final class SettingPictures {
    /** The picture's tag in the help sheet, for the tests. */
    static final String TAG = "hushthreads_help_picture";
    /** The keys whose sketch has failed, each logged once. */
    private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();

    private SettingPictures() {
    }

    /** Whether [key]'s row has a picture to show. */
    static boolean has(@Nullable String key) {
        return Sketches.of(key) != null;
    }

    /**
     * The picture of what [key]'s row titled [title] changes, or null when it has none or it can't
     * be drawn. Never throws.
     */
    @Nullable
    static View view(Context context, @Nullable String key, CharSequence title) {
        Sketches.Sketch sketch = Sketches.of(key);
        if (sketch == null) return null;
        try {
            CharSequence off = L10n.t("Off");
            CharSequence on = L10n.t("On");
            CharSequence said = L10n.f("Picture: %1$s, %2$s, then %3$s", title, off, on);
            PicturePair pair = new PicturePair(context, sketch, palette(ScreenColors.DEFAULT), off, on, said,
                    failure -> failed(key, failure));
            // Drawn once off screen first, so a sketch that throws leaves the sheet without a picture.
            pair.tryDraw();
            pair.setTag(TAG);
            return pair;
        } catch (Throwable failure) {
            failed(key, failure);
            return null;
        }
    }

    /**
     * The page's colors as a picture's: the phone's screen is the page, its bezel the hairline
     * between rows, the quiet shapes the title's color faintly over the page, and the part the
     * option changes the accent.
     */
    static PicturePair.Palette palette(ScreenColors colors) {
        return new PicturePair.Palette(colors.background, colors.divider,
                PicturePair.Palette.blend(colors.title, colors.background, 0.16f),
                PicturePair.Palette.blend(colors.title, colors.background, 0.09f),
                PicturePair.Palette.blend(colors.title, colors.background, 0.42f),
                colors.heading, colors.summary, colors.card);
    }

    private static void failed(@Nullable String key, Throwable failure) {
        if (key == null || FAILED.add(key)) {
            Logger.printInfo(() -> "Help sheet: no picture for " + key + ", its sketch failed: " + failure);
        }
    }

    /** Lets each sketch log its failure again. For tests. */
    static void forgetFailuresForTests() {
        FAILED.clear();
    }
}
