package tw.maps;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The card at the upper left of the car's screen for what has just been announced, as Maps has one there while it
 * navigates: that one belongs to the route and is not there without. It lies over the map, takes no touches and goes by itself.
 */
final class CruiseCard extends LinearLayout {
    private static final int FADE_MS = 200;
    private static final float EDGE_DP = 16, ROOM_DP = 16, ROUND_DP = 16, ICON_DP = 36, WIDE_DP = 360;

    private final ImageView icon;
    private final TextView title, limit, where;
    private final GradientDrawable ground = new GradientDrawable();
    private ViewGroup in;
    private CruiseAlert.Text shown;
    private boolean night, leaving;

    CruiseCard(Context context) {
        super(context);
        setOrientation(HORIZONTAL);
        int room = px(ROOM_DP);
        setPadding(room, room, room, room);
        ground.setCornerRadius(px(ROUND_DP));
        setBackground(ground);
        setElevation(px(4));
        icon = new ImageView(context);
        addView(icon, new LayoutParams(px(ICON_DP), px(ICON_DP)));
        LinearLayout lines = new LinearLayout(context);
        lines.setOrientation(VERTICAL);
        LayoutParams beside = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        beside.setMarginStart(room);
        addView(lines, beside);
        title = line(lines, 24, 2);
        limit = line(lines, 24, 2);
        where = line(lines, 20, 2);
    }

    private TextView line(LinearLayout in, int sp, int most) {
        TextView text = new TextView(getContext());
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setMaxLines(most);
        text.setGravity(Gravity.START);
        in.addView(text);
        return text;
    }

    private int px(float dp) { return Math.round(dp * getResources().getDisplayMetrics().density); }

    /** Shows [text] in the window of [beside], the view at the speed, clear of what Android Auto has over Maps. */
    void show(CruiseAlert.Text text, View beside, boolean night, int plate, Typeface face) {
        if (!(beside.getRootView() instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) beside.getRootView();
        boolean fresh = in == null || leaving;
        if (in != root) {
            gone();
            in = root;
            root.getOverlay().add(this);
        }
        leaving = false;
        int ink = night ? 0xFFE8EAED : 0xFF202124, soft = night ? 0xFFBDC1C6 : 0xFF5F6368;
        if (shown == null || shown.kind != text.kind || this.night != night || fresh) icon.setImageBitmap(NativeCameraIcons.icon(text.kind, Math.round(ICON_DP), getResources().getDisplayMetrics().density, false, night));
        this.night = night;
        ground.setColor(plate != 0 ? plate : night ? 0xFF202124 : 0xFFFFFFFF);
        write(title, text.title, face, ink);
        write(limit, text.limit, face, ink);
        write(where, text.where, Typeface.DEFAULT, soft);
        shown = text;
        place(beside, root);
        if (fresh) {
            animate().cancel();
            setAlpha(0);
            animate().alpha(1).setDuration(FADE_MS).withEndAction(null);
        }
    }

    private static void write(TextView line, String text, Typeface face, int colour) {
        line.setVisibility(text.isEmpty() ? GONE : VISIBLE);
        line.setTypeface(face);
        line.setTextColor(colour);
        if (!text.contentEquals(line.getText())) line.setText(text);
    }

    /** Nothing lays out what is over a window, so this does. */
    private void place(View beside, ViewGroup root) {
        Rect free = free(beside, root);
        int edge = px(EDGE_DP), most = Math.min(px(WIDE_DP), Math.round((free.width() - 2 * edge) * 0.62f));
        measure(MeasureSpec.makeMeasureSpec(most, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(free.height() - 2 * edge, MeasureSpec.AT_MOST));
        int left = free.left + edge, top = free.top + edge;
        // Maps' buttons come there for a while when the screen is touched.
        Rect taken = new Rect(left, top, left + getMeasuredWidth(), top + getMeasuredHeight());
        int past = past(root, taken, new int[2]);
        if (past > 0 && past + edge + getMeasuredWidth() <= free.right) left = past + edge;
        layout(left, top, left + getMeasuredWidth(), top + getMeasuredHeight());
    }

    /** The right end of what can be pressed in that place, in the window, or 0. */
    private static int past(View view, Rect place, int[] at) {
        if (view.getVisibility() != VISIBLE || view.getAlpha() < 0.1f || view.getWidth() == 0 || view.getHeight() == 0) return 0;
        view.getLocationInWindow(at);
        if (!place.intersects(at[0], at[1], at[0] + view.getWidth(), at[1] + view.getHeight())) return 0;
        // The map itself can be pressed as well.
        if (view.isClickable() && view.getWidth() < view.getRootView().getWidth() / 2) return at[0] + view.getWidth();
        int most = 0;
        if (view instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) most = Math.max(most, past(((ViewGroup) view).getChildAt(i), place, at));
        return most;
    }

    /** What Maps itself keeps to in its window: the largest of those around the speed that is not all of it. */
    private static Rect free(View beside, ViewGroup root) {
        int[] at = new int[2], whole = new int[2];
        root.getLocationInWindow(whole);
        Rect free = new Rect(0, 0, root.getWidth(), root.getHeight());
        for (View v = beside; v != root && v.getParent() instanceof View; v = (View) v.getParent()) {
            if (v.getWidth() < root.getWidth() * 0.6f || v.getHeight() < root.getHeight() * 0.6f) continue;
            v.getLocationInWindow(at);
            int left = at[0] - whole[0] + v.getPaddingLeft(), top = at[1] - whole[1] + v.getPaddingTop();
            free.left = Math.max(free.left, left);
            free.top = Math.max(free.top, top);
            free.right = Math.min(free.right, at[0] - whole[0] + v.getWidth() - v.getPaddingRight());
        }
        return free;
    }

    /** Away again, softly. */
    void leave() {
        if (in == null || leaving) return;
        leaving = true;
        animate().cancel();
        animate().alpha(0).setDuration(FADE_MS).withEndAction(() -> { if (leaving) gone(); });
    }

    /** At once. */
    void gone() {
        animate().cancel();
        leaving = false;
        shown = null;
        if (in == null) return;
        try {
            in.getOverlay().remove(this);
        } catch (RuntimeException e) {
            Log.w(NativeCameraEvents.TAG, "card not taken away", e);
        }
        in = null;
    }
}
