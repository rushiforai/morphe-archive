package e.e.a;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.Arrays;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;

final class PlayerActions281 {
    private static final String CAST = "cast";
    private static final String CAST_TAG = "nicoid-player-cast";
    private static final int WHITE_RIPPLE = 0x33ffffff;

    private PlayerActions281() {}

    static String[] append(String[] entries, String value) {
        String[] result = Arrays.copyOf(entries, entries.length + 1);
        result[entries.length] = value;
        return result;
    }

    static void defaultHidden(SharedPreferences prefs, Set<String> hidden, String orderKey) {
        try {
            JSONArray order = new JSONArray(prefs.getString(orderKey, "[]"));
            for (int i = 0; i < order.length(); i++) {
                if (CAST.equals(order.optString(i))) return;
            }
        } catch (JSONException | ClassCastException ignored) {
            // Missing or invalid saved ordering keeps the new button off.
        }
        hidden.add(CAST);
    }

    static View find(View root) {
        return root.findViewWithTag(CAST_TAG);
    }

    static void ensure(LinearLayout row) {
        if (find(row) == null) {
            View button = castButton(row.getContext());
            button.setVisibility(View.GONE);
            row.addView(button);
        }
    }

    static View castButton(Context context) {
        ImageButton button = new ImageButton(context);
        button.setTag(CAST_TAG);
        button.setContentDescription("Cast");
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        button.setImageDrawable(new CastIcon());
        button.setPadding(0, 0, 0, 0);
        button.setMinimumWidth(0);
        button.setMinimumHeight(0);
        button.setBackground(new ControlRipple(context, null));
        button.setOnClickListener(new OpenPicker());
        return button;
    }

    private static final class OpenPicker implements View.OnClickListener {
        @Override public void onClick(View view) {
            Context owner = view.getContext();
            Intent picker = new Intent(Intent.ACTION_VIEW);
            picker.setClassName(owner, "com.sauzask.nicoid.NicoidChromecastReceiverSelect");
            if (!(owner instanceof android.app.Activity)) picker.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            owner.startActivity(picker);
        }
    }

    static Drawable castIcon() {
        return new CastIcon();
    }

    static Drawable ripple(View view, Drawable icon) {
        return new ControlRipple(view.getContext(), icon);
    }

    static void feedback(View view) {
        if (view == null) return;
        Drawable previous = view.getBackground();
        if (previous instanceof ControlRipple) return;

        Drawable content = previous;
        if (previous instanceof RippleDrawable) {
            RippleDrawable old = (RippleDrawable) previous;
            content = null;
            for (int i = 0; i < old.getNumberOfLayers(); i++) {
                if (old.getId(i) != android.R.id.mask) {
                    content = old.getDrawable(i);
                    break;
                }
            }
        } else if (previous instanceof StateListDrawable) {
            // The idle drawable includes the stock glyph on background-based buttons.
            previous.setState(new int[] {android.R.attr.state_enabled});
            content = previous.getCurrent();
        }

        int start = view.getPaddingStart();
        int end = view.getPaddingEnd();
        int top = view.getPaddingTop();
        int bottom = view.getPaddingBottom();
        boolean relative = view.isPaddingRelative();
        int left = view.getPaddingLeft();
        int right = view.getPaddingRight();
        int minWidth = view.getMinimumWidth();
        int minHeight = view.getMinimumHeight();
        view.setBackgroundTintList(null);
        view.setBackground(ripple(view, content));
        if (relative) view.setPaddingRelative(start, top, end, bottom);
        else view.setPadding(left, top, right, bottom);
        view.setMinimumWidth(minWidth);
        view.setMinimumHeight(minHeight);
    }

    private static final class ControlRipple extends RippleDrawable {
        ControlRipple(Context context, Drawable content) {
            super(ColorStateList.valueOf(WHITE_RIPPLE), content, mask(context));
        }

        private static Drawable mask(Context context) {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(Color.WHITE);
            shape.setCornerRadius(18 * context.getResources().getDisplayMetrics().density);
            return shape;
        }
    }

    private static final class CastIcon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CastIcon() {
            paint.setColor(Color.WHITE);
            paint.setStrokeWidth(1.8f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float size = Math.min(bounds.width(), bounds.height()) * 0.69f;
            int save = canvas.save();
            canvas.translate(bounds.exactCenterX() - size / 2, bounds.exactCenterY() - size / 2);
            canvas.scale(size / 24, size / 24);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawLine(3, 5, 22, 5, paint);
            canvas.drawLine(22, 5, 22, 19, paint);
            canvas.drawLine(22, 19, 15, 19, paint);
            canvas.drawLine(3, 5, 3, 8, paint);
            canvas.drawArc(-7, 9, 13, 29, 270, 90, false, paint);
            canvas.drawArc(-3, 13, 9, 25, 270, 90, false, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(3, 19, 1.2f, paint);
            canvas.restoreToCount(save);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
