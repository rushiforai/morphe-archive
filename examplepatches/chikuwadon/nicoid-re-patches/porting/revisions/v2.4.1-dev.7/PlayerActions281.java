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
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import app.nicoid.castmigration.NicoidCastRoutes;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.SessionManager;
import com.google.android.gms.cast.framework.SessionManagerListener;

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
            DialogInterface.OnDismissListener, NicoidCastRoutes.Listener,
            SessionManagerListener<CastSession>, Runnable {
        private static final String SENDER = "com.sauzask.nicoid.NicoidChormecastSenderService";
        private final List<NicoidCastRoutes.Device> devices = new ArrayList<>();
        private NicoidCastRoutes routes;
        private AlertDialog dialog;
        private ArrayAdapter<String> names;
        private TextView empty;
        private ListView list;
        private Button disconnect;
        private SessionManager sessions;
        private ProgressBar progress;
        private boolean searching;
        private Context owner;

        @Override public void onClick(View view) {
            if (dialog != null) {
                if (view == disconnect) disconnectCast();
                return;
            }
            owner = view.getContext();
            Activity activity = activityFor(owner);
            if (activity != null && (activity.isFinishing() || activity.isDestroyed())) return;
            AlertDialog.Builder builder = UiDialogs.builder(owner);
            Context theme = builder.getContext();

            LinearLayout content = new LinearLayout(theme);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPaddingRelative(dp(theme, 20), dp(theme, 12), dp(theme, 18), dp(theme, 12));
            LinearLayout header = new LinearLayout(theme);
            header.setGravity(Gravity.CENTER_VERTICAL);
            TextView title = new TextView(theme);
            title.setTextAppearance(android.R.style.TextAppearance_Material_Title);
            title.setText(PanelUi.tr(theme, "キャスト先", "Cast devices", "投放设备"));
            title.setAccessibilityHeading(true);
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
            progress = new ProgressBar(theme, null, android.R.attr.progressBarStyleSmall);
            progress.setIndeterminateTintList(ColorStateList.valueOf(title.getCurrentTextColor()));
            header.addView(progress, new LinearLayout.LayoutParams(dp(theme, 18), dp(theme, 18)));
            content.addView(header, new LinearLayout.LayoutParams(-1, -2));

            empty = new TextView(theme);
            empty.setTextAppearance(android.R.style.TextAppearance_Material_Body2);
            empty.setAlpha(0.72f);
            empty.setPaddingRelative(0, dp(theme, 4), 0, dp(theme, 10));
            empty.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            content.addView(empty, new LinearLayout.LayoutParams(-1, -2));
            list = new ListView(theme);
            list.setDivider(null);
            list.setVisibility(View.GONE);
            names = new DeviceRows(theme);
            list.setAdapter(names);
            list.setOnItemClickListener(this);
            content.addView(list, new LinearLayout.LayoutParams(-1, -2));
            searching = true;
            updateStatus();
            dialog = builder.setView(content)
                    .setNegativeButton(PanelUi.tr(theme, "切断", "Disconnect", "断开连接"), null)
                    .setPositiveButton(PanelUi.tr(theme, "閉じる", "Close", "关闭"), null)
                    .create();
            dialog.setCanceledOnTouchOutside(true);
            dialog.setOnDismissListener(this);
            try {
                Window window = dialog.getWindow();
                if (window != null) window.setGravity(Gravity.CENTER);
                if (activity == null && window != null) {
                    android.view.ViewGroup.LayoutParams params = view.getRootView().getLayoutParams();
                    if (params instanceof WindowManager.LayoutParams
                            && ((WindowManager.LayoutParams) params).type == WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY) {
                        window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
                    }
                }
                UiDialogs.show(dialog);
                disconnect = dialog.getButton(DialogInterface.BUTTON_NEGATIVE);
                disconnect.setVisibility(View.GONE);
                disconnect.setOnClickListener(this);
                CastContext cast = CastContext.getSharedInstance(owner);
                sessions = cast.getSessionManager();
                sessions.addSessionManagerListener(this, CastSession.class);
                updateDisconnect();
                routes = new NicoidCastRoutes(owner, cast, this);
                routes.start();
                progress.postDelayed(this, 3200);
            } catch (WindowManager.BadTokenException unavailable) {
                Log.w("NicoidCast", "Cast dialog window unavailable", unavailable);
                onDismiss(dialog);
            } catch (RuntimeException | LinkageError unavailable) {
                Log.w("NicoidCast", "Cast discovery is unavailable", unavailable);
                if (empty != null) {
                    searching = false;
                    progress.setVisibility(View.INVISIBLE);
                    empty.setVisibility(View.VISIBLE);
                    empty.setText(PanelUi.tr(theme, "キャストを開始できません", "Cast is unavailable", "无法启动投放"));
                }
            }
        }

        private CastSession connectedSession() {
            CastSession current = sessions == null ? null : sessions.getCurrentCastSession();
            return current != null && current.isConnected() ? current : null;
        }

        private void updateDisconnect() {
            if (disconnect != null) {
                disconnect.setVisibility(connectedSession() == null ? View.GONE : View.VISIBLE);
            }
        }

        private void disconnectCast() {
            if (connectedSession() == null) {
                updateDisconnect();
                return;
            }
            Intent sender = new Intent().setClassName(owner, SENDER);
            try {
                // The sender's existing teardown ends the session and clears playback state.
                if (!owner.stopService(sender)) sessions.endCurrentSession(true);
                dialog.dismiss();
            } catch (RuntimeException unavailable) {
                Log.w("NicoidCast", "Cast disconnect failed", unavailable);
                android.widget.Toast.makeText(owner, PanelUi.tr(owner, "キャストを切断できません",
                        "Could not disconnect from Cast", "无法断开投放连接"), android.widget.Toast.LENGTH_SHORT).show();
            }
        }

        @Override public void onSessionStarted(CastSession session, String id) { updateDisconnect(); }
        @Override public void onSessionResumed(CastSession session, boolean suspended) { updateDisconnect(); }
        @Override public void onSessionEnded(CastSession session, int error) { updateDisconnect(); }
        @Override public void onSessionSuspended(CastSession session, int reason) { updateDisconnect(); }
        @Override public void onSessionStartFailed(CastSession session, int error) { updateDisconnect(); }
        @Override public void onSessionResumeFailed(CastSession session, int error) { updateDisconnect(); }
        @Override public void onSessionStarting(CastSession session) {}
        @Override public void onSessionResuming(CastSession session, String id) {}
        @Override public void onSessionEnding(CastSession session) {
            if (disconnect != null) disconnect.setVisibility(View.GONE);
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
            int maxHeight = Math.max(dp(owner, 56), owner.getResources().getDisplayMetrics().heightPixels / 3);
            list.getLayoutParams().height = Math.min(maxHeight, devices.size() * dp(owner, 52));
            list.requestLayout();
            list.setVisibility(devices.isEmpty() ? View.GONE : View.VISIBLE);
            updateStatus();
        }

        @Override public void run() {
            searching = false;
            if (empty != null) updateStatus();
        }

        private void updateStatus() {
            progress.setVisibility(searching ? View.VISIBLE : View.INVISIBLE);
            empty.setVisibility(devices.isEmpty() ? View.VISIBLE : View.GONE);
            empty.setText(searching
                    ? PanelUi.tr(owner, "近くのデバイスを検索中…", "Looking for nearby devices…", "正在搜索附近的设备…")
                    : PanelUi.tr(owner, "キャスト先が見つかりません", "No Cast devices found", "未找到投放设备"));
        }

        @Override public void onItemClick(AdapterView<?> list, View row, int position, long id) {
            if (routes == null || position < 0 || position >= devices.size()) return;
            NicoidCastRoutes.Device device = devices.get(position);
            if (!routes.canSelect(device.routeId)) return;
            Intent intent = new Intent().setClassName(owner, SENDER)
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
            if (progress != null) progress.removeCallbacks(this);
            progress = null;
            disconnect = null;
            if (sessions != null) sessions.removeSessionManagerListener(this, CastSession.class);
            sessions = null;
            list = null;
            routes = null;
            dialog = null;
            names = null;
            empty = null;
            owner = null;
            devices.clear();
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static final class DeviceRows extends ArrayAdapter<String> {
        DeviceRows(Context context) {
            super(context, android.R.layout.simple_list_item_1);
        }

        @Override public View getView(int position, View existing, ViewGroup parent) {
            TextView row;
            if (existing instanceof TextView) {
                row = (TextView) existing;
            } else {
                Context context = getContext();
                row = new TextView(context);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setTextAppearance(android.R.style.TextAppearance_Material_Body1);
                row.setMinHeight(dp(context, 52));
                row.setPaddingRelative(dp(context, 4), 0, dp(context, 4), 0);
                row.setSingleLine(true);
                row.setEllipsize(TextUtils.TruncateAt.END);

                int size = dp(context, 22);
                Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                canvas.scale(size / 24f, size / 24f);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setColor(row.getCurrentTextColor());
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1.7f);
                paint.setStrokeCap(Paint.Cap.ROUND);
                canvas.drawRoundRect(2.5f, 4f, 21.5f, 17f, 1.4f, 1.4f, paint);
                canvas.drawLine(12, 17, 12, 20, paint);
                canvas.drawLine(8, 20, 16, 20, paint);
                Drawable icon = new BitmapDrawable(context.getResources(), bitmap);
                icon.setBounds(0, 0, size, size);
                row.setCompoundDrawablesRelative(icon, null, null, null);
                row.setCompoundDrawablePadding(dp(context, 14));
            }
            row.setText(getItem(position));
            return row;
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
