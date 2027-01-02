package app.morphe.extension.lawnchair;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.widget.Toast;

/**
 * Shared Room database and UI utility helpers for Lawnchair 16 drawer folder extensions.
 *
 * The two stub methods (`getRoomDatabase` and `notifyRoomInvalidated`) are patched once
 * (idempotently) by LawnchairRoomBridge.kt to target Lawnchair 16's R8-compiled Room
 * database connection and invalidation tracker.
 */
final class LawnchairRoomDb {
    static final String TAG = "MorpheLawnchair";

    static final String PREFS_NAME = "com.android.launcher3.prefs";
    static final String PREF_DRAWER_LIST = "pref_drawerList";
    static final String PREF_HIDE_SINGLE_APP_FOLDERS = "pref_hideSingleAppFolders";
    static final String DB_NAME = "preferences";

    static final String TABLE_FOLDERS = "Folders";
    static final String TABLE_FOLDER_ITEMS = "FolderItems";

    static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private LawnchairRoomDb() {
    }

    /**
     * Patched by LawnchairRoomBridge.kt to return Lawnchair 16's live Room SQLiteDatabase
     * so Room invalidation triggers fire on the same connection.
     */
    private static SQLiteDatabase getRoomDatabase(Context context) {
        return null;
    }

    /**
     * Patched by LawnchairRoomBridge.kt to call Room's InvalidationTracker.refreshVersionsAsync()
     * so the app drawer updates immediately without recreating the launcher.
     */
    private static void notifyRoomInvalidated(Context context) {
    }

    static final class DbHandle {
        final SQLiteDatabase db;
        final boolean owned;

        DbHandle(SQLiteDatabase db, boolean owned) {
            this.db = db;
            this.owned = owned;
        }

        void closeIfOwned() {
            if (owned && db != null) {
                try {
                    db.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    static DbHandle openDatabase(Context context) {
        try {
            SQLiteDatabase roomDb = getRoomDatabase(context);
            if (roomDb != null && roomDb.isOpen()) {
                return new DbHandle(roomDb, false);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Falling back from Room DB accessor", t);
        }
        SQLiteDatabase fallback = context.openOrCreateDatabase(DB_NAME, Context.MODE_PRIVATE, null);
        return new DbHandle(fallback, true);
    }

    static void notifyChanged(Context context) {
        try {
            notifyRoomInvalidated(context);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to notify Room invalidation tracker", t);
        }
    }

    static int queryInt(SQLiteDatabase db, String sql, String[] args) {
        Cursor c = db.rawQuery(sql, args);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    static int dpToPx(Context context, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()));
    }

    static AlertDialog.Builder newAlertDialogBuilder(Activity activity) {
        int themeResId = isDarkTheme(activity)
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        return new AlertDialog.Builder(activity, themeResId);
    }

    /**
     * Checks Lawnchair's resolved floating dialog background first so dialogs match the
     * launcher theme even when it differs from the system dark mode setting.
     * Needed because Lawnchair's BaseLauncherTheme inherits Theme.Material.Light, leaving
     * textColorAlertDialogListItem black on dark mode dialogs.
     */
    private static boolean isDarkTheme(Context context) {
        if (context == null) {
            return false;
        }
        try {
            Resources.Theme theme = context.getTheme();
            if (theme != null) {
                TypedValue tv = new TypedValue();
                if (theme.resolveAttribute(android.R.attr.colorBackgroundFloating, tv, true)) {
                    int color = resolveColorValue(context, tv);
                    if (color != 0 && Color.alpha(color) > 0) {
                        return isDarkColor(color);
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                        && theme.resolveAttribute(android.R.attr.isLightTheme, tv, true)
                        && tv.type == TypedValue.TYPE_INT_BOOLEAN) {
                    return tv.data == 0;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            int nightMode = context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            return nightMode == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int resolveColorValue(Context context, TypedValue tv) {
        if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return tv.data;
        }
        if (tv.resourceId != 0) {
            try {
                return context.getColor(tv.resourceId);
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    private static boolean isDarkColor(int color) {
        double luminance = (0.299 * Color.red(color)
                + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255.0;
        return luminance < 0.5;
    }

    static boolean isActivityDead(Activity activity) {
        return activity == null || activity.isFinishing() || activity.isDestroyed();
    }

    static void postToast(final Context context, final String message) {
        MAIN_HANDLER.post(() -> {
            try {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        });
    }
}
