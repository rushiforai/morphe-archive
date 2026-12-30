package app.southstar21.extension.instagram.consciousgate;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.TextUtils;
import android.view.View;

import app.southstar21.extension.instagram.preview.Scene;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Conscious gate in pictures, one per group of options: the screens it closes, the daily time and
 * the week, when a new day starts, the quiet hours and morning start on a clock, and the gate
 * itself with its message and its extra minutes button.
 */
final class GateScene extends Scene {
    private static final int TEAL = SystemColors.TEAL_LIGHT;
    private static final int NIGHT = 0xFF2B2F4A;
    private static final int MORNING = 0xFFF2A93B;
    /** Minutes already used today in the pictures. */
    private static final int USED = 12;

    private static final BooleanSetting[] SCREENS = {ConsciousGatePatch.GATE_HOME, ConsciousGatePatch.GATE_REELS,
            ConsciousGatePatch.GATE_EXPLORE, ConsciousGatePatch.GATE_STORIES, ConsciousGatePatch.GATE_FEEDS};
    private static final String[] SCREEN_NAMES = {"Home feed", "Reels", "Explore", "Stories", "Post feeds"};

    private GateScene(Activity activity, Setting focus) {
        super(activity, ConsciousGatePatch.SETTINGS, focus);
    }

    static View create(Activity activity, Setting focus) {
        return new GateScene(activity, focus);
    }

    @Override
    protected String word(BooleanSetting s, boolean on) {
        for (BooleanSetting g : SCREENS) if (g == s) return on ? "Gated" : "Open";
        return super.word(s, on);
    }

    @Override
    protected String valueText(Setting s) {
        if (s == ConsciousGatePatch.MESSAGE) {
            String m = ConsciousGatePatch.MESSAGE.get();
            return TextUtils.isEmpty(m) ? "Not set" : m;
        }
        return super.valueText(s);
    }

    @Override
    protected void paintScene(Canvas c) {
        Setting f = focus;
        if (!patchOn()) {
            // Off: the feed, open as always.
            avatar(c, 24f, 22f, 11f, 0, false);
            words(c, 42f, 17f, 64f, 9f, ink);
            photo(c, 0f, 40f, w, h - 40f, 1, 0f);
            return;
        }
        if (f == ConsciousGatePatch.DAY_START) {
            day(c);
        } else if (f == ConsciousGatePatch.QUIET_HOURS || f == ConsciousGatePatch.QUIET_FROM
                || f == ConsciousGatePatch.QUIET_UNTIL || f == ConsciousGatePatch.MORNING_START
                || f == ConsciousGatePatch.MORNING_TIME) {
            schedule(c);
        } else if (f == ConsciousGatePatch.EXTRA_MINUTES || f == ConsciousGatePatch.EXTRA_TIMES
                || f == ConsciousGatePatch.EXTRA_WAIT || f == ConsciousGatePatch.MESSAGE) {
            gate(c);
        } else if (f == ConsciousGatePatch.WEEKDAY_MINUTES || f == ConsciousGatePatch.WEEKEND_MINUTES) {
            budget(c);
        } else if (f != null && f != patch.enabled) {
            screens(c);
        } else {
            gate(c);
        }
    }

    // region Gated screens

    private void screens(Canvas c) {
        float tw = Math.min(58f, (w - 24f - 4 * 9f) / 5f), th = Math.min(104f, h - 92f);
        float total = 5 * tw + 4 * 9f;
        float x = (w - total) / 2f, top = 46f;
        for (int i = 0; i < 5; i++) {
            float l = x + i * (tw + 9f);
            tile(c, i, l, top, tw, th);
            float lock = onF(SCREENS[i]);
            if (lock > 0f) {
                box(c, l, top, l + tw, top + th, 10f, withAlpha(dark ? 0xD91C1C24 : 0xD9F0F2FA, lock));
                c.save();
                float s = 0.6f + 0.4f * lock;
                c.scale(s, s, l + tw / 2f, top + th / 2f);
                icon(c, "lock", l + tw / 2f, top + th / 2f, 22f, ACCENT, 2.2f, Math.round(255 * lock));
                c.restore();
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1f);
            paint.setColor(line);
            rect.set(l, top, l + tw, top + th);
            c.drawRoundRect(rect, 10f, 10f, paint);
            paint.setStyle(Paint.Style.FILL);
            if (SCREENS[i] == focus) {
                float a = 1f;
                if (a > 0f) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.4f);
                    paint.setColor(withAlpha(ACCENT, a));
                    rect.set(l - 4f, top - 4f, l + tw + 4f, top + th + 4f);
                    c.drawRoundRect(rect, 13f, 13f, paint);
                    paint.setStyle(Paint.Style.FILL);
                }
            }
            sayCentered(c, SCREEN_NAMES[i], l + tw / 2f, top + th + 17f, 10.5f, ink, true);
            sayCentered(c, on(SCREENS[i]) ? "Gated" : "Open", l + tw / 2f, top + th + 31f, 10f,
                    on(SCREENS[i]) ? ACCENT : sub, false);
        }
    }

    /** A tiny picture of one gated screen. */
    private void tile(Canvas c, int kind, float l, float t, float tw, float th) {
        c.save();
        path.reset();
        rect.set(l, t, l + tw, t + th);
        path.addRoundRect(rect, 10f, 10f, android.graphics.Path.Direction.CW);
        c.clipPath(path);
        paint.setColor(bg);
        c.drawRect(rect, paint);
        switch (kind) {
            case 0: // Home: a story row and a post
                for (int i = 0; i < 3; i++) avatar(c, l + 10f + i * 17f, t + 12f, 6f, i, true);
                photo(c, l, t + 26f, tw, th * 0.5f, 1, 0f);
                words(c, l + 6f, t + 30f + th * 0.5f, tw * 0.6f, 5f, sub);
                break;
            case 1: // Reels: a reel filling it
                photo(c, l, t, tw, th, 4, 0f);
                icon(c, "heart", l + tw - 9f, t + th - 30f, 10f, 0xFFFFFFFF, 2.4f, 255);
                break;
            case 2: { // Explore: the grid
                float cw = (tw - 2f) / 3f;
                for (int i = 0; i < 9; i++) {
                    photo(c, l + (i % 3) * (cw + 1f), t + 14f + (i / 3) * (cw + 1f), cw, cw, i, 0f);
                }
                break;
            }
            case 3: // Stories: a picture and its bars
                photo(c, l, t, tw, th, 2, 0f);
                words(c, l + 4f, t + 4f, tw / 2f - 5f, 2f, 0xFFFFFFFF);
                words(c, l + tw / 2f + 1f, t + 4f, tw / 2f - 5f, 2f, 0x80FFFFFF);
                break;
            default: // Post feeds: two posts
                photo(c, l, t + 6f, tw, th * 0.42f, 0, 0f);
                photo(c, l, t + 12f + th * 0.46f, tw, th * 0.42f, 3, 0f);
                break;
        }
        c.restore();
    }

    // endregion

    // region Budget

    private void budget(Canvas c) {
        boolean weekend = focus == ConsciousGatePatch.WEEKEND_MINUTES;
        float wd = num(ConsciousGatePatch.WEEKDAY_MINUTES), we = num(ConsciousGatePatch.WEEKEND_MINUTES);
        float today = weekend ? we : wd;
        float cx = Math.min(92f, w * 0.27f), cy = h / 2f + 4f, r = Math.min(50f, h * 0.27f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(12f);
        paint.setColor(chip);
        c.drawCircle(cx, cy, r, paint);
        paint.setColor(ACCENT);
        rect.set(cx - r, cy - r, cx + r, cy + r);
        float used = Math.min(1f, USED / Math.max(1f, today));
        c.drawArc(rect, -90f, 360f * used, false, paint);
        paint.setStyle(Paint.Style.FILL);
        int left = Math.max(0, Math.round(today) - USED);
        sayCentered(c, String.valueOf(left), cx, cy + 6f, 28f, ink, true);
        sayCentered(c, "min left", cx, cy + 22f, 11f, sub, false);
        sayCentered(c, weekend ? "on a Saturday" : "on a weekday", cx, cy + r + 24f, 11f, sub, false);

        // The week: weekday bars in the accent, the weekend lighter.
        // Each day's first letter in the menu's language, Monday first.
        String[] names = new java.text.DateFormatSymbols(Tr.locale()).getShortWeekdays();
        int[] order = {java.util.Calendar.MONDAY, java.util.Calendar.TUESDAY, java.util.Calendar.WEDNESDAY,
                java.util.Calendar.THURSDAY, java.util.Calendar.FRIDAY, java.util.Calendar.SATURDAY, java.util.Calendar.SUNDAY};
        String[] days = new String[7];
        for (int i = 0; i < 7; i++) {
            String n = names[order[i]];
            days[i] = n.isEmpty() ? "" : n.substring(0, 1).toUpperCase(Tr.locale());
        }
        float bx = cx + r + 34f, bw = 15f, gap = Math.min(16f, (w - bx - 14f - 7 * bw) / 6f);
        float base = h - 34f, tall = h - 92f;
        for (int i = 0; i < 7; i++) {
            boolean wkend = i >= 5;
            float v = wkend ? we : wd;
            float bh = 8f + tall * (v / 180f);
            float l = bx + i * (bw + gap);
            boolean lit = wkend == weekend && (focus == ConsciousGatePatch.WEEKDAY_MINUTES
                    || focus == ConsciousGatePatch.WEEKEND_MINUTES);
            box(c, l, base - bh, l + bw, base, 5f, wkend ? (lit ? 0xFF6E9BFF : 0xFFA9C2FF) : (lit ? ACCENT : 0xFF7FA4F7));
            sayCentered(c, String.valueOf(Math.round(v)), l + bw / 2f, base - bh - 5f, 9.5f, sub, false);
            sayCentered(c, days[i], l + bw / 2f, base + 15f, 10.5f, ink, true);
        }
    }

    // endregion

    // region When a new day starts

    private void day(Canvas c) {
        float ds = num(ConsciousGatePatch.DAY_START);
        // From 20:00 on Monday to 10:00 on Tuesday.
        float l = 18f, r = w - 18f, top = h / 2f - 18f, bottom = h / 2f + 18f;
        float from = 20f, to = 34f;
        float mark = l + (r - l) * ((24f + ds) - from) / (to - from);
        box(c, l, top, mark, bottom, 10f, 0xFF7FA4F7);
        box(c, mark, top, r, bottom, 10f, 0xFFB9E3CF);
        paint.setColor(bg);
        c.drawRect(mark - 1f, top, mark + 1f, bottom, paint);
        sayCentered(c, "Monday's time", (l + mark) / 2f, top + 23f, 12f, 0xFF0C1014, true);
        if (r - mark > 90f) sayCentered(c, "Tuesday's", (mark + r) / 2f, top + 23f, 12f, 0xFF0C1014, true);
        // Midnight, and the new day.
        float mid = l + (r - l) * (24f - from) / (to - from);
        paint.setColor(withAlpha(ink, 0.5f));
        for (float y = top - 18f; y < bottom + 6f; y += 6f) c.drawRect(mid - 0.75f, y, mid + 0.75f, y + 3f, paint);
        sayCentered(c, "Midnight", mid, top - 24f, 11f, sub, false);
        icon(c, "sunrise", mark, bottom + 20f, 18f, ACCENT, 2f, 255);
        String newDay = Tr.f("New day at %s", app.southstar21.extension.instagram.settings.TimeSetting.format(Math.round(ds) * 60));
        float half = measure(newDay, 12.5f, true) / 2f;
        sayCentered(c, newDay, Math.max(l + half, Math.min(r - half, mark)), bottom + 44f, 12.5f, ink, true);
        sayCentered(c, "20:00", l + 14f, bottom + 18f, 10f, sub, false);
        sayCentered(c, "10:00", r - 14f, bottom + 18f, 10f, sub, false);
        if (mark - mid > 30f) {
            icon(c, "moon", (mid + mark) / 2f, top - 22f, 16f, dark ? 0xFFB8BEE6 : NIGHT, 2f, 255);
        }
    }

    // endregion

    // region Schedule

    private void schedule(Canvas c) {
        // The hand does the showing, so the parts stay as picked rather than blinking.
        float quiet = on(ConsciousGatePatch.QUIET_HOURS) ? 1f : 0f;
        float morning = on(ConsciousGatePatch.MORNING_START) ? 1f : 0f;
        float qFrom = minutes(ConsciousGatePatch.QUIET_FROM) / 60f;
        float qUntil = minutes(ConsciousGatePatch.QUIET_UNTIL) / 60f;
        float mUntil = minutes(ConsciousGatePatch.MORNING_TIME) / 60f;
        float ds = ConsciousGatePatch.DAY_START.get();
        float r = Math.min(56f, h / 2f - 22f);
        float cx = Math.max(r + 22f, w * 0.32f), cy = h / 2f + 2f;
        paint.setColor(chip);
        c.drawCircle(cx, cy, r + 12f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(14f);
        rect.set(cx - r, cy - r, cx + r, cy + r);
        if (quiet > 0f) {
            paint.setColor(withAlpha(dark ? 0xFF8C93D9 : NIGHT, quiet));
            c.drawArc(rect, angle(qFrom), sweepOf(qFrom, qUntil), false, paint);
        }
        if (morning > 0f) {
            paint.setColor(withAlpha(MORNING, morning));
            c.drawArc(rect, angle(ds), sweepOf(ds, mUntil), false, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        sayCentered(c, "0", cx, cy - r + 24f, 10f, sub, false);
        sayCentered(c, "12", cx, cy + r - 16f, 10f, sub, false);
        sayCentered(c, "6", cx + r - 20f, cy + 4f, 10f, sub, false);
        sayCentered(c, "18", cx - r + 20f, cy + 4f, 10f, sub, false);

        // The hand runs from 20:00 to 10:00; the phone beside it closes while it's in a closed part.
        long t = resting() ? 4200 : beat(7000);
        float hour = (20f + 14f * t / 7000f) % 24f;
        double a = Math.toRadians(angle(hour));
        paint.setColor(ACCENT);
        paint.setStrokeWidth(3f);
        paint.setStyle(Paint.Style.STROKE);
        c.drawLine(cx, cy, cx + (float) Math.cos(a) * (r - 10f), cy + (float) Math.sin(a) * (r - 10f), paint);
        paint.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, cy, 4.5f, paint);

        boolean inQuiet = quiet > 0.5f && within(hour, qFrom, qUntil);
        boolean inMorning = morning > 0.5f && within(hour, ds, mUntil);
        float pl = Math.min(w - 112f, cx + r + 40f), pt = cy - 70f, pw = 92f, ph = 140f;
        c.save();
        path.reset();
        phone.set(pl, pt, pl + pw, pt + ph);
        path.addRoundRect(phone, 14f, 14f, android.graphics.Path.Direction.CW);
        c.clipPath(path);
        paint.setColor(bg);
        c.drawRect(phone, paint);
        photo(c, pl, pt + 16f, pw, 70f, 1, 0f);
        words(c, pl + 8f, pt + 96f, 50f, 6f, sub);
        photo(c, pl, pt + 110f, pw, 40f, 3, 0f);
        if (inQuiet || inMorning) {
            paint.setColor(inQuiet ? 0xE62B2F4A : 0xE6B76F12);
            c.drawRect(phone, paint);
            icon(c, inQuiet ? "moon" : "sun", pl + pw / 2f, pt + ph / 2f - 16f, 22f, 0xFFFFFFFF, 2f, 255);
            int until = Math.round((inQuiet ? qUntil : mUntil) * 60);
            sayCentered(c, inQuiet ? "Quiet hours" : "Not yet", pl + pw / 2f, pt + ph / 2f + 12f, 11f, 0xFFFFFFFF, true);
            sayCentered(c, "until", pl + pw / 2f, pt + ph / 2f + 27f, 10f, 0xFFFFFFFF, false);
            sayCentered(c, app.southstar21.extension.instagram.settings.TimeSetting.format(until % (24 * 60)),
                    pl + pw / 2f, pt + ph / 2f + 41f, 10.5f, 0xFFFFFFFF, true);
        }
        c.restore();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        paint.setColor(line);
        c.drawRoundRect(phone, 14f, 14f, paint);
        paint.setStyle(Paint.Style.FILL);
        String now = app.southstar21.extension.instagram.settings.TimeSetting.format(Math.round(hour * 60f) / 10 * 10 % (24 * 60));
        sayCentered(c, now, pl + pw / 2f, pt + ph + 16f, 11f, sub, false);
    }

    private final android.graphics.RectF phone = new android.graphics.RectF();

    /** A clock angle for an hour of the day, 0 at the top, in degrees as drawArc counts them. */
    private static float angle(float hour) {
        return hour / 24f * 360f - 90f;
    }

    private static float sweepOf(float from, float until) {
        float span = until - from;
        if (span <= 0f) span += 24f;
        return span / 24f * 360f;
    }

    private static boolean within(float hour, float from, float until) {
        if (from <= until) return hour >= from && hour < until;
        return hour >= from || hour < until;
    }

    // endregion

    // region The gate

    private void gate(Canvas c) {
        // The frosted feed behind it.
        avatar(c, 24f, 22f, 11f, 0, false);
        photo(c, 0f, 40f, w, h - 40f, 1, 0f);
        paint.setColor(dark ? 0xC7101014 : 0xC7F3F4F8);
        c.drawRect(0, 0, w, h, paint);

        int extraMin = Math.round(num(ConsciousGatePatch.EXTRA_MINUTES));
        int times = Math.round(num(ConsciousGatePatch.EXTRA_TIMES));
        String message = ConsciousGatePatch.MESSAGE.get();
        if (TextUtils.isEmpty(message) && focus == ConsciousGatePatch.MESSAGE) message = "Go for a walk";
        String title = TextUtils.isEmpty(message) ? "That's the feed for today" : message;

        // A compact gate card, under the caption's room at the top.
        float cw = Math.min(250f, w - 40f), cl = (w - cw) / 2f;
        float ch = times > 0 ? 126f : 90f;
        float ct = 44f + Math.max(0f, (h - 44f - ch) / 2f);
        int card = dark ? 0xFF1C1C1E : 0xFFFFFFFF;
        paint.setShadowLayer(10f, 0f, 3f, 0x26000000);
        box(c, cl, ct, cl + cw, ct + ch, 20f, card);
        paint.clearShadowLayer();
        box(c, w / 2f - 13f, ct - 13f, w / 2f + 13f, ct + 13f, 8f, TEAL);
        icon(c, "hourglass", w / 2f, ct, 16f, 0xFFFFFFFF, 2.2f, 255);
        float titleSp = measure(title, 15f, true) > cw - 24f ? 12.5f : 15f;
        sayCentered(c, title, w / 2f, ct + 34f, titleSp, ink, true);
        int budget = Math.round(num(ConsciousGatePatch.WEEKDAY_MINUTES));
        sayCentered(c, Tr.f("You've had your %s minutes.", budget), w / 2f, ct + 52f, 11f, sub, false);
        if (times > 0) {
            int wait = Math.round(num(ConsciousGatePatch.EXTRA_WAIT));
            String label;
            float ready;
            if (focus == ConsciousGatePatch.EXTRA_WAIT) {
                label = wait > 0 ? Tr.f("Wait %s s", wait) : Tr.f("%s more minutes", extraMin);
                ready = wait > 0 ? 0f : 1f;
            } else {
                // The countdown, sped up: it runs out, then the button wakes.
                long t = resting() ? 4000 : beat(4400);
                float run = span(t, 300, 2300);
                int left = Math.round(wait * (1f - run));
                ready = wait == 0 ? 1f : span(t, 2300, 2500);
                label = left > 0 ? Tr.f("Wait %s s", left) : Tr.n(extraMin, "1 more minute", "%s more minutes");
            }
            float bw = measure(label, 12.5f, true) + 32f;
            box(c, w / 2f - bw / 2f, ct + 66f, w / 2f + bw / 2f, ct + 94f, 14f, withAlpha(ACCENT, 0.45f + 0.55f * ready));
            sayCentered(c, label, w / 2f, ct + 84.5f, 12.5f, 0xFFFFFFFF, true);
            String note = times == 1 ? Tr.t("Once a day") : Tr.f("%s times a day", times);
            sayCentered(c, note, w / 2f, ct + 112f, 10.5f, sub, false);
        } else {
            sayCentered(c, "No extra time today.", w / 2f, ct + 74f, 11f, sub, false);
        }
    }

    // endregion
}
