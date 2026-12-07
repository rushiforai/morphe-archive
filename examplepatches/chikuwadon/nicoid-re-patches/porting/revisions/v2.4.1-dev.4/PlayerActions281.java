package e.e.a;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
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
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import app.nicoid.castmigration.NicoidCastRoutes;
import com.google.android.gms.cast.framework.CastContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;

final class PlayerActions281 {
    private static final String CAST = "cast";
    private static final String CAST_TAG = "nicoid-player-cast";
    private static final int WHITE_RIPPLE = 0x33ffffff;

    private PlayerActions281() {}

    static String[] append(String[] entries, String value) {
        int index = 0;
        String anchor = CAST.equals(value) ? "ambient" : "アンビエントモード";
        while (index < entries.length && !anchor.equals(entries[index])) index++;
        String[] result = new String[entries.length + 1];
        System.arraycopy(entries, 0, result, 0, index);
        result[index] = value;
        System.arraycopy(entries, index, result, index + 1, entries.length - index);
        return result;
    }

    static void placeNewCast(List<String> order) {
        int ambient = order.indexOf("ambient");
        if (ambient >= 0 && !order.contains(CAST)) order.add(ambient, CAST);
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

    private static final class OpenPicker implements View.OnClickListener, AdapterView.OnItemClickListener,
            DialogInterface.OnDismissListener, NicoidCastRoutes.Listener {
        private final List<NicoidCastRoutes.Device> devices = new ArrayList<>();
        private NicoidCastRoutes routes;
        private AlertDialog dialog;
        private ArrayAdapter<String> names;
        private TextView empty;
        private Context owner;

        @Override public void onClick(View view) {
            if (dialog != null) return;
            owner = view.getContext();
            Activity activity = activityFor(owner);
            if (activity != null && (activity.isFinishing() || activity.isDestroyed())) return;
            AlertDialog.Builder builder = UiDialogs.builder(owner);
            Context theme = builder.getContext();
            FrameLayout content = new FrameLayout(theme);
            content.setMinimumHeight((int) (theme.getResources().getDisplayMetrics().density * 112));
            ListView list = new ListView(theme);
            empty = new TextView(theme);
            empty.setGravity(Gravity.CENTER);
            empty.setText(PanelUi.tr(theme, "キャスト先を検索しています…", "Looking for Cast devices…", "正在搜索投放设备…"));
            content.addView(list, new FrameLayout.LayoutParams(-1, -2));
            content.addView(empty, new FrameLayout.LayoutParams(-1, -1));
            names = new ArrayAdapter<>(theme, android.R.layout.simple_list_item_1);
            list.setEmptyView(empty);
            list.setAdapter(names);
            list.setOnItemClickListener(this);
            dialog = builder.setTitle(PanelUi.tr(theme, "キャスト先を選択", "Cast to", "选择投放设备"))
                    .setView(content).setNegativeButton(android.R.string.cancel, null).create();
            dialog.setOnDismissListener(this);
            try {
                Window window = dialog.getWindow();
                if (activity == null && window != null) {
                    android.view.ViewGroup.LayoutParams params = view.getRootView().getLayoutParams();
                    if (params instanceof WindowManager.LayoutParams
                            && ((WindowManager.LayoutParams) params).type == WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY) {
                        window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
                    }
                }
                UiDialogs.show(dialog);
                routes = new NicoidCastRoutes(owner, CastContext.getSharedInstance(owner), this);
                routes.start();
            } catch (WindowManager.BadTokenException unavailable) {
                Log.w("NicoidCast", "Cast dialog window unavailable", unavailable);
                onDismiss(dialog);
            } catch (RuntimeException | LinkageError unavailable) {
                Log.w("NicoidCast", "Cast discovery is unavailable", unavailable);
                empty.setText(PanelUi.tr(theme, "キャストを開始できません", "Cast is unavailable", "无法启动投放"));
            }
        }

        private static Activity activityFor(Context context) {
            while (context instanceof ContextWrapper) {
                if (context instanceof Activity) return (Activity) context;
                Context base = ((ContextWrapper) context).getBaseContext();
                if (base == context) break;
                context = base;
            }
            return null;
        }

        @Override public void onRoutesChanged(List<NicoidCastRoutes.Device> updated) {
            devices.clear();
            devices.addAll(updated);
            names.setNotifyOnChange(false);
            names.clear();
            for (NicoidCastRoutes.Device device : devices) names.add(device.label);
            names.notifyDataSetChanged();
            empty.setText(PanelUi.tr(owner, "キャスト先が見つかりません", "No Cast devices found", "未找到投放设备"));
        }

        @Override public void onItemClick(AdapterView<?> list, View row, int position, long id) {
            if (routes == null || position < 0 || position >= devices.size()) return;
            NicoidCastRoutes.Device device = devices.get(position);
            if (!routes.canSelect(device.routeId)) return;
            Intent intent = new Intent().setClassName(owner, "com.sauzask.nicoid.NicoidChormecastSenderService")
                    .putExtra("nicoid.cast.route", device.routeId)
                    .putExtra("castdevicename", device.label);
            try {
                owner.startForegroundService(intent);
                dialog.dismiss();
            } catch (IllegalStateException | SecurityException unavailable) {
                Log.w("NicoidCast", "Cast connection could not start", unavailable);
                android.widget.Toast.makeText(owner, PanelUi.tr(owner, "キャスト接続を開始できません",
                        "Could not connect to Cast device", "无法连接投放设备"), android.widget.Toast.LENGTH_SHORT).show();
            }
        }

        @Override public void onDismiss(DialogInterface ignored) {
            if (routes != null) routes.close();
            routes = null;
            dialog = null;
            names = null;
            empty = null;
            owner = null;
            devices.clear();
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
            float size = Math.min(bounds.width(), bounds.height()) * 0.86f;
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
