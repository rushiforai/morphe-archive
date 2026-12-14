package app.aqua.extension.facebook.settings;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.aqua.extension.facebook.shared.FacebookEnv;

/**
 * Native Menu row for Aqua Settings at the bottom of Facebook's "Settings & privacy" group,
 * ported from SysAdminDoc/Hushfacebook (`MenuSettingsRow`).
 *
 * <p>Facebook's native Menu row list passes through {@link #withRow(List)}, which clones the
 * first native row's icon &amp; template using the injected {@value #FACTORY} helper on the row item
 * class, assigns the title {@code "Cài đặt Aqua"} / {@code "Aqua Settings"}, clears any server URL,
 * and gives it the negative {@link #ROW_ID}. Tapping it intercepts {@link #onTap(View, long)} and
 * opens {@link FacebookSettingsPage#showSettingsDialog(Activity)}, while Menu loggers skip it via
 * {@link #isRow(long)}.
 */
@SuppressWarnings("unused")
public final class FacebookMenuSettingsRow {
    private static final String TAG = "AquaFbMenuRow";

    /**
     * Negative id so it can never collide with Facebook's positive server/bookmark row ids.
     */
    public static final long ROW_ID = -0x4151554146420001L;

    static final String FACTORY = "aquaRow";
    static final String ID_READER = "aquaRowId";

    private static volatile Helpers helpers;

    private FacebookMenuSettingsRow() { }

    private static final class Helpers {
        final Class<?> type;
        final Method factory;
        final Method idReader;

        Helpers(Class<?> type) throws NoSuchMethodException {
            this.type = type;
            this.factory = type.getMethod(FACTORY, Object.class, CharSequence.class, long.class);
            this.idReader = type.getMethod(ID_READER, Object.class);
        }
    }

    private static Helpers helpersFor(Class<?> type) throws NoSuchMethodException {
        Helpers known = helpers;
        if (known != null && known.type == type) return known;
        Helpers found = new Helpers(type);
        helpers = found;
        return found;
    }

    /**
     * Appends the Aqua Settings row once to the Menu's Settings &amp; privacy row list.
     * Never returns null and never throws.
     */
    public static List<?> withRow(List<?> rows) {
        if (rows == null) return Collections.emptyList();
        try {
            if (rows.isEmpty()) return rows;
            Object template = rows.get(0);
            if (template == null) return rows;
            Helpers found = helpersFor(template.getClass());
            for (Object row : rows) {
                if (row != null && row.getClass() == found.type) {
                    Object idVal = found.idReader.invoke(null, row);
                    if (idVal instanceof Long && isRow((Long) idVal)) {
                        return rows;
                    }
                }
            }
            Context context = FacebookEnv.appContext();
            boolean vi = context != null && FacebookEnv.isVietnamese(context);
            String title = vi ? "Cài đặt Aqua" : "Aqua Settings";
            Object ours = found.factory.invoke(null, template, title, ROW_ID);
            if (ours == null) return rows;

            List<Object> withOurs = new ArrayList<>(rows.size() + 1);
            withOurs.addAll(rows);
            withOurs.add(ours);
            return withOurs;
        } catch (Throwable failure) {
            Log.w(TAG, "Failed appending Aqua Settings row to Menu", failure);
            return rows;
        }
    }

    /** Handles taps on the injected Menu row; returns true if handled so Facebook ignores it. */
    public static boolean onTap(View view, long id) {
        if (!isRow(id)) return false;
        try {
            Activity activity = resolveHostActivity(view);
            if (activity != null) {
                FacebookEnv.init(activity);
                FacebookSettingsPage.showSettingsDialog(activity);
            } else {
                Context context = FacebookEnv.appContext();
                if (context != null) {
                    boolean vi = FacebookEnv.isVietnamese(context);
                    Toast.makeText(
                        context,
                        vi ? "Không thể mở Cài đặt Aqua tại đây." : "Aqua Settings can't open here.",
                        Toast.LENGTH_SHORT
                    ).show();
                }
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Failed opening Aqua Settings from Menu row", failure);
        }
        return true;
    }

    private static Activity resolveHostActivity(View view) {
        Activity fromView = FacebookEnv.activityOf(view != null ? view.getContext() : null);
        if (fromView != null) return fromView;
        Activity main = FacebookEnv.mainTabActivity();
        if (main != null) return main;
        return FacebookEnv.currentActivity();
    }

    /** True for Aqua's injected Menu row id so Facebook's impression/click loggers ignore it. */
    public static boolean isRow(long id) {
        return id == ROW_ID;
    }
}
