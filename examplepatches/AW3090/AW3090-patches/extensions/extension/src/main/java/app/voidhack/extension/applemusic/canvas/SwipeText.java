package app.voidhack.extension.applemusic.canvas;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.os.Build;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/**
 * Vuốt chuyển bài: tên bài và nghệ sĩ đi theo ngón tay, tên bài trước/sau trượt vào ngay bên cạnh.
 * Chữ thật được giấu đi, thay bằng một lớp vẽ riêng cắt đúng khoảng chỗ của chữ, mép mờ dần.
 */
final class SwipeText {
    private static final class Item {
        TextView view;
        int row;
        float alpha, left, baseline;
        TextPaint paint;
        String text;
    }

    private final List<Item> items = new ArrayList<>();
    /** {tên bài, nghệ sĩ} của bài kế bên; null nếu không biết. */
    private String[] previous, next;
    private Overlay overlay;
    private ValueAnimator animator;
    private float offset, stride = 1f, left, width, fade;
    private boolean releaseAtEnd;

    /** limit là view nằm bên phải chữ (cụm nút); không có thì dùng bề rộng của chính chữ. */
    void capture(View limit, View... views) {
        release();
        int[] at = new int[2], limitAt = new int[2], base = new int[2];
        if (limit != null) limit.getLocationOnScreen(limitAt);
        ViewGroup decor = null;
        for (int row = 0; row < views.length; row++) {
            TextView view = textIn(views[row]);
            if (view == null || !view.isShown() || view.getWidth() == 0) continue;
            if (decor == null) {
                decor = (ViewGroup) view.getRootView();
                decor.getLocationOnScreen(base);
                fade = 20 * view.getResources().getDisplayMetrics().density;
            }
            view.getLocationOnScreen(at);
            Item item = new Item();
            item.view = view;
            item.row = Math.min(row, 1);
            item.left = at[0] - base[0] + view.getPaddingLeft();
            item.baseline = at[1] - base[1] + view.getBaseline();
            float window = limit != null && limit.isShown() && limit.getAlpha() > 0.1f && limitAt[0] > at[0]
                    ? limitAt[0] - at[0] : view.getWidth();
            if (items.isEmpty()) left = item.left;
            width = Math.max(width, window);
            item.alpha = hidden(view);
            item.paint = new TextPaint(view.getPaint());
            // Cho chữ dịch theo phần lẻ của pixel, không bị giật từng nấc khi trượt chậm.
            item.paint.setFlags(item.paint.getFlags() | Paint.SUBPIXEL_TEXT_FLAG | Paint.LINEAR_TEXT_FLAG);
            item.paint.setColor(view.getCurrentTextColor());
            item.paint.setAlpha(Math.round(item.paint.getAlpha() * view.getAlpha()));
            item.text = view.getText().toString();
            items.add(item);
        }
        if (decor == null) return;
        stride = width + fade;
        overlay = new Overlay(decor.getContext());
        overlay.measure(View.MeasureSpec.makeMeasureSpec(decor.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(decor.getHeight(), View.MeasureSpec.EXACTLY));
        decor.addView(overlay, new ViewGroup.LayoutParams(-1, -1));
        overlay.layout(0, 0, decor.getWidth(), decor.getHeight());
        for (Item item : items) hide(item.view, 0f);
    }

    /** Đang giữ các dòng chữ gốc ở trạng thái ẩn. */
    boolean busy() {
        return !items.isEmpty();
    }

    void preview(String[] before, String[] after) {
        previous = before;
        next = after;
    }

    void move(float x) {
        stop();
        set(x);
    }

    /** Huỷ cú vuốt: chữ quay về chỗ cũ. */
    void settle() {
        releaseAtEnd = true;
        animate(offset, 0f, 260);
    }

    /** Chữ cũ trôi ra, chữ của bài kế bên vào đúng chỗ. */
    long leave(boolean forward, float velocity) {
        releaseAtEnd = false;
        float to = forward ? -stride : stride;
        // Giảm tốc bắt đầu ở 2 × quãng / thời gian, nên chọn thời gian để nối đúng tốc độ ngón tay.
        long duration = velocity == 0f ? 300 : (long) (2000f * Math.abs(to - offset) / Math.abs(velocity));
        duration = Math.max(180, Math.min(320, duration));
        animate(offset, to, duration);
        return duration;
    }

    /** Màn hình đã đổi bài: xem trước đúng thì chỉ việc trả chữ thật, sai thì cho chữ mới trượt vào. */
    void enter(boolean forward) {
        if (items.isEmpty()) return;
        String[] guess = forward ? next : previous;
        boolean right = guess != null && items.get(0).view.getText().toString().startsWith(guess[0]);
        if (right) {
            releaseAtEnd = true;
            if (animator == null || !animator.isRunning()) release();
            return;
        }
        stop();
        for (Item item : items) item.text = item.view.getText().toString();
        previous = this.next = null;
        releaseAtEnd = true;
        float from = forward ? stride : -stride;
        set(from);
        animate(from, 0f, 260);
    }

    /** Trả chữ về nguyên trạng ngay lập tức. */
    void release() {
        stop();
        // Transition alpha chỉ do các hiệu ứng chữ đổi, nên luôn trả về 1: nhớ giá trị cũ có thể
        // nhớ nhầm trạng thái đang ẩn và làm mất chữ luôn.
        for (Item item : items) hide(item.view, Build.VERSION.SDK_INT >= 29 ? 1f : item.alpha);
        items.clear();
        if (overlay != null && overlay.getParent() != null) ((ViewGroup) overlay.getParent()).removeView(overlay);
        overlay = null;
        previous = next = null;
        offset = width = 0f;
        stride = 1f;
    }

    // Transition alpha không bị app ghi đè khi gắn lại dữ liệu bài mới.
    private static float hidden(View view) {
        return Build.VERSION.SDK_INT >= 29 ? view.getTransitionAlpha() : view.getAlpha();
    }

    private static void hide(View view, float alpha) {
        if (Build.VERSION.SDK_INT >= 29) view.setTransitionAlpha(alpha);
        else view.setAlpha(alpha);
    }

    private static TextView textIn(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = textIn(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private long movedAt;

    /** Đang giữ chữ gốc ẩn mà đã lâu không nhúc nhích: hiệu ứng bị bỏ dở. */
    boolean stale() {
        return busy() && (animator == null || !animator.isRunning())
                && android.os.SystemClock.uptimeMillis() - movedAt > 2500;
    }

    private void set(float x) {
        movedAt = android.os.SystemClock.uptimeMillis();
        offset = x;
        if (overlay != null) overlay.invalidate();
    }

    private void animate(float from, float to, long duration) {
        stop();
        if (items.isEmpty()) return;
        animator = ValueAnimator.ofFloat(from, to);
        animator.setDuration(duration);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> set((Float) a.getAnimatedValue()));
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;
            @Override public void onAnimationCancel(Animator a) { cancelled = true; }
            @Override public void onAnimationEnd(Animator a) {
                if (!cancelled && releaseAtEnd) release();
            }
        });
        animator.start();
    }

    private void stop() {
        if (animator != null) animator.cancel();
        animator = null;
    }

    private final class Overlay extends View {
        private final Paint mask = new Paint();

        Overlay(Context context) {
            super(context);
            mask.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        }

        @Override protected void onDraw(Canvas canvas) {
            if (items.isEmpty()) return;
            float start = left - fade, end = left + width;
            float top = items.get(0).baseline + items.get(0).paint.ascent() * 1.3f;
            Item last = items.get(items.size() - 1);
            float bottom = last.baseline + last.paint.descent() * 1.6f;
            int saved = canvas.saveLayer(start, top, end, bottom, null);
            for (Item item : items) {
                draw(canvas, item, item.text, offset);
                if (next != null) draw(canvas, item, next[item.row], offset + stride);
                if (previous != null) draw(canvas, item, previous[item.row], offset - stride);
            }
            float edge = fade / (end - start);
            mask.setShader(new LinearGradient(start, 0, end, 0, new int[] {0, 0xFF000000, 0xFF000000, 0},
                    new float[] {0f, edge, 1f - edge, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(start, top, end, bottom, mask);
            canvas.restoreToCount(saved);
        }

        private void draw(Canvas canvas, Item item, String text, float shift) {
            CharSequence fitted = TextUtils.ellipsize(text, item.paint, width - fade, TextUtils.TruncateAt.END);
            canvas.drawText(fitted, 0, fitted.length(), item.left + shift, item.baseline, item.paint);
        }
    }
}
