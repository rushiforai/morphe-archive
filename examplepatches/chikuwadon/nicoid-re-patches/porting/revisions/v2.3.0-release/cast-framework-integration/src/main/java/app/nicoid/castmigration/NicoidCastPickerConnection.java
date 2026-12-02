package app.nicoid.castmigration;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.widget.BaseAdapter;
import android.widget.ListView;
import com.google.android.gms.cast.framework.CastContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public final class NicoidCastPickerConnection implements AutoCloseable {
    private final ArrayList<HashMap<String, Object>> rows;
    private final BaseAdapter adapter;
    private final NicoidCastRoutes routes;

    private NicoidCastPickerConnection(Activity activity, ListView list, BaseAdapter adapter,
            ArrayList<HashMap<String, Object>> rows, Class<?> service) {
        this.rows = rows;
        this.adapter = adapter;
        routes = new NicoidCastRoutes(activity, CastContext.getSharedInstance(activity), this::update);
        list.setOnItemClickListener((parent, view, position, id) -> {
            HashMap<String, Object> row = selectedRow(rows, position);
            if (row == null) return;
            String routeId = (String) row.get("id");
            if (!routes.canSelect(routeId)) return;
            Intent intent = new Intent(activity, service)
                    .putExtra("nicoid.cast.route", routeId)
                    .putExtra("castdevicename", (String) row.get("title"));
            if (Build.VERSION.SDK_INT >= 26) {
                activity.startForegroundService(intent);
            } else {
                activity.startService(intent);
            }
            activity.finish();
        });
    }

    public static NicoidCastPickerConnection create(Activity activity, ListView list,
            BaseAdapter adapter, ArrayList<HashMap<String, Object>> rows, Class<?> service) {
        try {
            return new NicoidCastPickerConnection(activity, list, adapter, rows, service);
        } catch (IllegalStateException failure) {
            Log.w("NicoidCast", "Cast device discovery is unavailable", failure);
            return null;
        }
    }

    static HashMap<String, Object> selectedRow(List<HashMap<String, Object>> rows, int position) {
        if (position < 0 || position >= rows.size()) return null;
        HashMap<String, Object> row = rows.get(position);
        return row.get("id") instanceof String ? row : null;
    }

    public void start() {
        routes.start();
    }

    private void update(List<NicoidCastRoutes.Device> devices) {
        rows.clear();
        for (NicoidCastRoutes.Device device : devices) {
            HashMap<String, Object> row = new HashMap<>();
            row.put("id", device.routeId);
            row.put("title", device.label);
            row.put("subtitle", device.subtitle == null ? "" : device.subtitle);
            row.put("islabel", false);
            row.put("type", 4);
            rows.add(row);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void close() {
        routes.close();
    }
}
