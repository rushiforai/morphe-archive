package app.southstar21.extension.youtubemusic.liquidglass;

/**
 * The glass bar's layout, which also takes a sideways swipe. Taps go on to the title and the
 * buttons as before: only a finger moving sideways past the touch slop becomes a swipe (they
 * get a cancel then).
 */
final class MiniPlayerChip extends android.widget.LinearLayout {
    private final MiniPlayerGlass host;

    private final int slop;
    private float downX, downY;
    private boolean swiping;
    private android.view.VelocityTracker velocity;

    MiniPlayerChip(MiniPlayerGlass host, android.content.Context context) {
        super(context);
        this.host = host;
        slop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
    }

    @Override
    public boolean onInterceptTouchEvent(android.view.MotionEvent event) {
        switch (event.getActionMasked()) {
            case android.view.MotionEvent.ACTION_DOWN:
                down(event);
                return false;
            case android.view.MotionEvent.ACTION_MOVE:
                track(event);
                return startsSwipe(event);
            case android.view.MotionEvent.ACTION_UP:
            case android.view.MotionEvent.ACTION_CANCEL:
                recycle();
                return false;
            default:
                return false;
        }
    }

    @Override
    public boolean onTouchEvent(android.view.MotionEvent event) {
        switch (event.getActionMasked()) {
            case android.view.MotionEvent.ACTION_DOWN:
                // Only on the glass between the title and the buttons: kept, for a swipe.
                down(event);
                return true;
            case android.view.MotionEvent.ACTION_MOVE:
                track(event);
                if (!swiping) startsSwipe(event);
                if (swiping) host.dragTitle(event.getX() - downX);
                return true;
            case android.view.MotionEvent.ACTION_UP:
                track(event);
                if (swiping) {
                    float vx = 0f;
                    if (velocity != null) {
                        velocity.computeCurrentVelocity(1000);
                        vx = velocity.getXVelocity();
                    }
                    host.endSwipe(event.getX() - downX, vx);
                }
                swiping = false;
                recycle();
                return true;
            case android.view.MotionEvent.ACTION_CANCEL:
                if (swiping) host.settleTitle();
                swiping = false;
                recycle();
                return true;
            default:
                return true;
        }
    }

    private void down(android.view.MotionEvent event) {
        downX = event.getX();
        downY = event.getY();
        swiping = false;
        recycle();
        track(event);
    }

    /** Whether the finger has moved far enough sideways (more than up or down) to swipe. */
    private boolean startsSwipe(android.view.MotionEvent event) {
        if (swiping) return true;
        float dx = event.getX() - downX, dy = event.getY() - downY;
        if (Math.abs(dx) <= slop || Math.abs(dx) <= Math.abs(dy) * 1.5f) return false;
        swiping = true;
        // The title starts moving from here, without a jump.
        downX += Math.signum(dx) * slop;
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
        return true;
    }

    private void track(android.view.MotionEvent event) {
        if (velocity == null) velocity = android.view.VelocityTracker.obtain();
        // In the screen's coordinates: the bar can move under the finger.
        android.view.MotionEvent copy = android.view.MotionEvent.obtain(event);
        copy.setLocation(event.getRawX(), event.getRawY());
        velocity.addMovement(copy);
        copy.recycle();
    }

    private void recycle() {
        if (velocity != null) {
            velocity.recycle();
            velocity = null;
        }
    }
}
