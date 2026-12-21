package app.southstar21.extension.instagram.profilepicture;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import app.southstar21.extension.instagram.preview.Scene;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * A profile page with the patch's button on the profile picture: a finger taps it and the picture
 * opens full size, with its save button, then closes again. While the patch is off there is no
 * button and nothing opens.
 */
final class ProfilePictureScene extends Scene {
    private static final long TAP_MS = 4600;

    private ProfilePictureScene(Activity activity, Setting focus, boolean demo) {
        super(activity, ViewProfilePicturePatch.SETTINGS, focus, demo);
    }

    static View create(Activity activity, Setting focus, boolean demo) {
        return new ProfilePictureScene(activity, focus, demo);
    }

    @Override
    protected boolean captionAtBottom() {
        return true;
    }

    /** The profile picture itself: a photo, {@code side} square with corners of {@code radius}. */
    private void picture(Canvas c, float l, float t, float side, float radius) {
        photo(c, l, t, side, side, 1, radius);
    }

    @Override
    protected void paintScene(Canvas c) {
        boolean on = patchOn();
        float button = demo ? (on ? 1f : 0f) : onF(patch.enabled);
        long t = resting() ? 0 : beat(TAP_MS);
        float ax = 58f, ay = 66f, ar = 38f;

        // The profile: picture, counts, name and bio, and the grid.
        avatar(c, ax, ay, ar, 4, true);
        picture(c, ax - ar, ay - ar, ar * 2f, ar);
        String[] counts = {"128", "2,140", "311"};
        String[] names = {"posts", "followers", "following"};
        float col = (w - ax - ar - 24f) / 3f;
        for (int i = 0; i < 3; i++) {
            float cx = ax + ar + 22f + col * (i + 0.5f);
            sayCentered(c, counts[i], cx, ay - 2f, 15f, ink, true);
            sayCentered(c, names[i], cx, ay + 14f, 11.5f, ink, false);
        }
        say(c, "Mira Hale", 18f, ay + ar + 26f, 13.5f, ink, true);
        words(c, 18f, ay + ar + 34f, w * 0.55f, 7f, sub);
        float gy = ay + ar + 52f, cell = (w - 4f) / 3f;
        for (int i = 0; i < 6; i++) photo(c, (i % 3) * (cell + 2f), gy + (i / 3) * (cell + 2f), cell, cell, i, 0f);

        // The button, on the bottom left of the picture as the story "+" sits on the right.
        float bx = ax - ar * 0.733f - 2f, by = ay + ar * 0.733f + 2f;
        if (button > 0f) {
            c.save();
            float s = 0.4f + 0.6f * button;
            c.scale(s, s, bx, by);
            paint.setColor(bg);
            c.drawCircle(bx, by, 13.5f, paint);
            paint.setColor(dark ? 0xFF363636 : 0xFFEFEFEF);
            c.drawCircle(bx, by, 11f, paint);
            icon(c, "expand", bx, by, 13f, ink, 2.2f, Math.round(255 * button));
            c.restore();
            if (!demo && clock() < 3600) mark(c, bx, by, 17f, clamp(1f - (clock() - 600) / 3000f));
        }

        // The tap, and the picture opening full size.
        float press = t < 700 ? 0f : t < 1100 ? 1f : 1f - span(t, 1100, 1300);
        float open = on ? span(t, 1150, 1650) * (1f - span(t, 3700, 4200)) : 0f;
        if (!resting()) finger(c, on ? bx : ax, on ? by : ay, press * (1f - open));
        if (open > 0f) {
            paint.setColor(withAlpha(0xFF000000, open));
            c.drawRect(0, 0, w, h, paint);
            float side = Math.min(w - 40f, h - 50f);
            float size = lerp(ar * 2f, side, open);
            float cx = lerp(ax, w / 2f, open), cy = lerp(ay, h / 2f, open);
            c.save();
            path.reset();
            rect.set(cx - size / 2f, cy - size / 2f, cx + size / 2f, cy + size / 2f);
            float radius = lerp(size / 2f, 6f, open);
            path.addRoundRect(rect, radius, radius, Path.Direction.CW);
            c.clipPath(path);
            c.restore();
            picture(c, rect.left, rect.top, size, radius);
            int a = Math.round(255 * open);
            icon(c, "close", 22f, 22f, 20f, 0xFFFFFFFF, 2.2f, a);
            icon(c, "download", w - 24f, h - 24f, 20f, 0xFFFFFFFF, 2.2f, a);
        }
    }
}
