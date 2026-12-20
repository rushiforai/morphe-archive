package app.zen.extension.tv;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

/**
 * Панель управления встроенным плеером на телевизоре (рисуется поверх видео, как в YouTube для TV):
 * название, полоса прогресса со временем и ряд кнопок — ⏪ 10 с, ⏯, 10 с ⏩, скорость, качество и субтитры,
 * рекомендации.
 *
 * <ul>
 *   <li>Полоса прогресса в фокусе: ←/→ — перемотка, ОК — пауза, ↓ — к кнопкам.</li>
 *   <li>Кнопки: ←/→ — выбор, ОК — нажать, ↑ — к полосе прогресса, ↓ — рекомендации.</li>
 *   <li>«Назад» — скрыть панель. Без нажатий панель прячется через 5 с (на паузе остаётся).</li>
 * </ul>
 * Короткий вариант (только прогресс) показывается при перемотке и кнопках ⏯ пульта.
 */
final class PlayerPanel extends Drawable {
    static final int BUTTON_REWIND = 0;
    static final int BUTTON_PLAY = 1;
    static final int BUTTON_FORWARD = 2;
    static final int BUTTON_SPEED = 3;
    static final int BUTTON_SETTINGS = 4;
    static final int BUTTON_RECOMMENDATIONS = 5;
    private static final int BUTTONS = 6;
    private static final int ROW_PROGRESS = 0;
    private static final int ROW_BUTTONS = 1;
    private static final long FULL_HIDE_MS = 5000;
    private static final long COMPACT_HIDE_MS = 2500;

    private static PlayerPanel current;
    private static WeakReference<View> shownOn = new WeakReference<>(null);

    private final float density;
    private final Paint shade = new Paint();
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint played = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint button = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF tmp = new RectF();
    private boolean full;
    private int row = ROW_BUTTONS;
    private int index = BUTTON_PLAY;
    private String flash; // значок ⏩/⏪/⏸ в коротком варианте
    private int shadeHeight;

    private final Runnable autoHide = new Runnable() {
        @Override public void run() {
            if (full && !TvPlayer.playWhenReady) return; // на паузе панель остаётся
            hide();
        }
    };

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (current != PlayerPanel.this) return;
            TvPlayer.syncRefresh();
            invalidateSelf();
            View v = shownOn.get();
            if (v != null) v.invalidate();
            TvMode.MAIN.postDelayed(this, 500);
        }
    };

    private PlayerPanel(float density) {
        this.density = density;
        text.setColor(0xFFFFFFFF);
        track.setColor(0x55FFFFFF);
        played.setColor(0xFF2F7BFF);
        knob.setColor(0xFFFFFFFF);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(3 * density);
        ring.setColor(0xFF2F7BFF);
    }

    // ---------- показать / скрыть ----------

    static boolean isShown() {
        return current != null;
    }

    static boolean isFull() {
        return current != null && current.full;
    }

    private static PlayerPanel ensure(View root) {
        if (!(root instanceof ViewGroup)) return null;
        if (current != null && shownOn.get() == root) return current;
        hide();
        PlayerPanel p = new PlayerPanel(root.getResources().getDisplayMetrics().density);
        ((ViewGroup) root).getOverlay().add(p);
        p.setBounds(0, 0, root.getWidth(), root.getHeight());
        current = p;
        shownOn = new WeakReference<>(root);
        TvMode.MAIN.post(p.tick);
        return p;
    }

    /** Полная панель с фокусом на кнопке button. */
    static void showFull(View root, int button) {
        PlayerPanel p = ensure(root);
        if (p == null) return;
        if (!p.full) {
            p.full = true;
            p.row = ROW_BUTTONS;
            p.index = button;
        }
        p.flash = null;
        p.restart(FULL_HIDE_MS);
        p.invalidateSelf();
        root.invalidate();
    }

    /** Короткий вариант (только прогресс) — при перемотке; полная панель остаётся полной. */
    static void showCompact(View root, String icon) {
        PlayerPanel p = ensure(root);
        if (p == null) return;
        p.flash = icon;
        p.restart(p.full ? FULL_HIDE_MS : COMPACT_HIDE_MS);
        p.invalidateSelf();
        root.invalidate();
    }

    static void hide() {
        PlayerPanel p = current;
        current = null;
        if (p == null) return;
        TvMode.MAIN.removeCallbacks(p.autoHide);
        TvMode.MAIN.removeCallbacks(p.tick);
        View v = shownOn.get();
        if (v instanceof ViewGroup) {
            ((ViewGroup) v).getOverlay().remove(p);
            v.invalidate();
        }
    }

    static void refresh() {
        PlayerPanel p = current;
        if (p == null) return;
        p.invalidateSelf();
        if (p.full && TvPlayer.playWhenReady) p.restart(FULL_HIDE_MS);
    }

    private void restart(long ms) {
        TvMode.MAIN.removeCallbacks(autoHide);
        TvMode.MAIN.postDelayed(autoHide, ms);
    }

    // ---------- пульт (полная панель) ----------

    /** null — кнопку обрабатывает {@link TvPlayer} как без панели. */
    static Boolean onKey(Activity activity, View root, KeyEvent event) {
        PlayerPanel p = current;
        if (p == null || !p.full) return null;
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_BACK) p.restart(FULL_HIDE_MS);
        try {
            switch (code) {
                case KeyEvent.KEYCODE_DPAD_LEFT:
                case KeyEvent.KEYCODE_DPAD_RIGHT: {
                    if (p.row == ROW_PROGRESS) return null; // перемотка, как без панели
                    if (down) {
                        int d = code == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1;
                        p.index = Math.max(0, Math.min(BUTTONS - 1, p.index + d));
                        p.invalidateSelf();
                        root.invalidate();
                    }
                    return true;
                }
                case KeyEvent.KEYCODE_DPAD_UP:
                    if (down && p.row == ROW_BUTTONS) {
                        p.row = ROW_PROGRESS;
                        p.invalidateSelf();
                        root.invalidate();
                    }
                    return true;
                case KeyEvent.KEYCODE_DPAD_DOWN:
                    if (down && event.getRepeatCount() == 0) {
                        if (p.row == ROW_PROGRESS) {
                            p.row = ROW_BUTTONS;
                            p.invalidateSelf();
                            root.invalidate();
                        } else {
                            TvPlayer.showRecommendations(activity, root);
                        }
                    }
                    return true;
                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_ENTER:
                case KeyEvent.KEYCODE_NUMPAD_ENTER:
                    if (event.getAction() == KeyEvent.ACTION_UP) {
                        if (p.row == ROW_PROGRESS) TvPlayer.togglePause(); else p.activate(activity, root);
                        if (current != null) {
                            current.invalidateSelf();
                            root.invalidate();
                        }
                    }
                    return true;
                default:
                    return null;
            }
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "panel key", t);
            return true;
        }
    }

    private void activate(Activity activity, View root) {
        switch (index) {
            case BUTTON_REWIND:
                TvPlayer.seekBy(-TvPlayer.SEEK_STEP_MS);
                break;
            case BUTTON_FORWARD:
                TvPlayer.seekBy(TvPlayer.SEEK_STEP_MS);
                break;
            case BUTTON_PLAY:
                TvPlayer.togglePause();
                break;
            case BUTTON_SPEED:
                float s = TvPlayer.nextSpeed();
                TvLog.add("Плеер: скорость " + TvPlayer.speedLabel(s));
                break;
            case BUTTON_SETTINGS:
                hide();
                TvPlayer.openVideoSettings(root);
                break;
            case BUTTON_RECOMMENDATIONS:
                TvPlayer.showRecommendations(activity, root);
                break;
            default:
                break;
        }
    }

    private String label(int i) {
        switch (i) {
            case BUTTON_REWIND: return "\u23EA 10 с";
            case BUTTON_PLAY: return TvPlayer.playWhenReady ? "\u23F8 Пауза" : "\u25B6 Смотреть";
            case BUTTON_FORWARD: return "10 с \u23E9";
            case BUTTON_SPEED: return "Скорость " + TvPlayer.speedLabel(TvPlayer.speed);
            case BUTTON_SETTINGS: return "\u2699 Качество и субтитры";
            default: return "Рекомендации \u2193";
        }
    }

    // ---------- отрисовка ----------

    @Override protected void onBoundsChange(android.graphics.Rect bounds) {
        super.onBoundsChange(bounds);
        shadeHeight = 0;
    }

    @Override public void draw(Canvas canvas) {
        View root = shownOn.get();
        if (root != null && (getBounds().width() != root.getWidth() || getBounds().height() != root.getHeight())) {
            setBounds(0, 0, root.getWidth(), root.getHeight());
        }
        int w = getBounds().width(), h = getBounds().height();
        if (w <= 0 || h <= 0) return;
        float d = density;
        float side = 48 * d;
        int sh = Math.round((full ? 190 : 96) * d);
        if (shadeHeight != sh) {
            shadeHeight = sh;
            shade.setShader(new LinearGradient(0, h - sh, 0, h, 0x00000000, 0xE0000000, Shader.TileMode.CLAMP));
        }
        canvas.drawRect(0, h - sh, w, h, shade);

        long pos = TvPlayer.position, dur = TvPlayer.duration;
        float barY = full ? h - 96 * d : h - 40 * d;
        boolean barFocused = full && row == ROW_PROGRESS;

        // Название.
        if (full && !TextUtils.isEmpty(TvPlayer.title)) {
            text.setTypeface(Typeface.DEFAULT_BOLD);
            text.setTextSize(22 * d);
            CharSequence t = TextUtils.ellipsize(TvPlayer.title, toTextPaint(), w - 2 * side, TextUtils.TruncateAt.END);
            canvas.drawText(t, 0, t.length(), side, barY - 40 * d, text);
        }

        // Время и значок.
        text.setTypeface(Typeface.DEFAULT);
        text.setTextSize(16 * d);
        String time = TvPlayer.time(pos) + (dur > 0 ? "  /  " + TvPlayer.time(dur) : "");
        if (flash != null) time = flash + "   " + time;
        if (!TvPlayer.playWhenReady && flash == null) time = "\u23F8   " + time;
        canvas.drawText(time, side, barY - 14 * d, text);
        if (Math.abs(TvPlayer.speed - 1f) > 0.01f) {
            String sp = TvPlayer.speedLabel(TvPlayer.speed);
            canvas.drawText(sp, w - side - text.measureText(sp), barY - 14 * d, text);
        }

        // Полоса прогресса.
        float thick = (barFocused ? 8 : 5) * d;
        float frac = dur > 0 ? Math.max(0f, Math.min(1f, pos / (float) dur)) : 0f;
        tmp.set(side, barY - thick / 2, w - side, barY + thick / 2);
        canvas.drawRoundRect(tmp, thick / 2, thick / 2, track);
        float px = side + (w - 2 * side) * frac;
        tmp.set(side, barY - thick / 2, px, barY + thick / 2);
        canvas.drawRoundRect(tmp, thick / 2, thick / 2, played);
        canvas.drawCircle(px, barY, (barFocused ? 11 : 7) * d, knob);
        if (barFocused) canvas.drawCircle(px, barY, 15 * d, ring);

        if (!full) return;

        // Кнопки.
        float bh = 46 * d;
        float top = h - 30 * d - bh;
        float x = side;
        text.setTextSize(17 * d);
        for (int i = 0; i < BUTTONS; i++) {
            String l = label(i);
            boolean focused = row == ROW_BUTTONS && index == i;
            text.setTypeface(focused ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            float bw = text.measureText(l) + 40 * d;
            tmp.set(x, top, x + bw, top + bh);
            button.setColor(focused ? 0xFFFFFFFF : 0x33FFFFFF);
            canvas.drawRoundRect(tmp, bh / 2, bh / 2, button);
            if (focused) {
                RectF r = new RectF(tmp);
                float o = ring.getStrokeWidth() / 2 + 2 * d;
                r.inset(-o, -o);
                canvas.drawRoundRect(r, bh / 2 + o, bh / 2 + o, ring);
            }
            text.setColor(focused ? 0xFF111111 : 0xFFFFFFFF);
            Paint.FontMetrics fm = text.getFontMetrics();
            canvas.drawText(l, x + 20 * d, tmp.centerY() - (fm.ascent + fm.descent) / 2, text);
            text.setColor(0xFFFFFFFF);
            x += bw + 14 * d;
        }

        // Пауза — крупный значок в центре.
        if (!TvPlayer.playWhenReady) {
            float r = 44 * d;
            button.setColor(0x99000000);
            canvas.drawCircle(w / 2f, h / 2f, r, button);
            text.setTextSize(36 * d);
            text.setTypeface(Typeface.DEFAULT);
            String icon = "\u23F8";
            Paint.FontMetrics fm = text.getFontMetrics();
            canvas.drawText(icon, w / 2f - text.measureText(icon) / 2, h / 2f - (fm.ascent + fm.descent) / 2, text);
        }
    }

    private android.text.TextPaint textPaint;

    private android.text.TextPaint toTextPaint() {
        if (textPaint == null) textPaint = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
        textPaint.set(text);
        return textPaint;
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter colorFilter) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
