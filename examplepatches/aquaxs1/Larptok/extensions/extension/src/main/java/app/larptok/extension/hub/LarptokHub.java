package app.larptok.extension.hub;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;

import app.larptok.extension.LarptokLog;

/**
 * Called from the patched Settings and privacy screen.
 *
 * TikTok's support group has a "What's New" row that only shows on its internal test channel.
 * The patch renames that row to "Larptok Hub", routes its click to {@link #open(Context)} and
 * hands every freshly sorted settings list to {@link #appendHubRow(List)}, which puts the row
 * at the very bottom.
 */
@SuppressWarnings("unused")
public final class LarptokHub {
    /** Enum constant name of TikTok's support-group row the Hub takes over. */
    private static final String HUB_ROW = "WHATS_NEW";
    /** Another constant of the same enum, so a different enum with a WHATS_NEW is never picked. */
    private static final String SIBLING_ROW = "OPEN_DEBUG";

    private static volatile Object hubRow;
    private static volatile boolean warnedMissingRow;

    private LarptokHub() {
    }

    /** Video Larp editor extras: the video, its real caption, author and counts. */
    public static final String EXTRA_AID = "larptok_aid";
    public static final String EXTRA_CAPTION = "larptok_caption";
    public static final String EXTRA_AUTHOR = "larptok_author";
    public static final String EXTRA_REAL = "larptok_real";

    /** Opens the Hub's start page. Never throws into TikTok's click handler. */
    public static void open(Context context) {
        app.larptok.extension.i18n.Tr.capture(context);
        openPage(context, null, null);
    }

    /** Opens the Video Larp editor for one video, from the share sheet. */
    public static void openVideoLarp(Context context, Bundle extras) {
        app.larptok.extension.i18n.Tr.capture(context);
        openPage(context, LarptokHubActivity.PAGE_VIDEO_LARP_EDIT, extras);
    }

    static void openPage(Context context, String page) {
        openPage(context, page, null);
    }

    /** Opens one Hub page ({@link LarptokHubActivity#PAGE_LOGS}, ...), or the start page for null. */
    static void openPage(Context context, String page, Bundle extras) {
        try {
            Intent intent = new Intent(context, LarptokHubActivity.class);
            if (extras != null) intent.putExtras(extras);
            if (page != null) intent.putExtra(LarptokHubActivity.EXTRA_PAGE, page);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            LarptokLog.e("Could not open Larptok Hub page " + page, t);
        }
    }

    /**
     * Returns a copy of TikTok's sorted settings rows with the Hub row at the end, or the
     * original list unchanged if the row's enum can't be found.
     *
     * The support group only puts WHATS_NEW into its rows on TikTok's internal test channel, so
     * on release builds the row is added here rather than moved. Its cell (WhatsNewCellVM) is
     * created on demand like every other row, and is not gated.
     */
    /**
     * Called at the end of the hub row's state constructor: its icon fields hold TikTok's vector
     * resource wrapper ("VectorResource(resId=...)"); they get Larptok's note instead.
     */
    public static void brandRow(Object state) {
        try {
            android.content.Context context = app.larptok.extension.LarptokApp.context();
            if (state == null || context == null) return;
            int note = context.getResources().getIdentifier("larptok_note", "drawable", context.getPackageName());
            if (note == 0) return;
            for (java.lang.reflect.Field field : state.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object value = field.get(state);
                if (value == null || !String.valueOf(value).startsWith("VectorResource(")) continue;
                Object icon = value.getClass().getConstructor(int.class).newInstance(note);
                field.set(state, icon);
            }
        } catch (Throwable t) {
            app.larptok.extension.LarptokLog.e("Hub row icon", t);
        }
    }

    public static List<?> appendHubRow(List<?> rows) {
        if (rows == null) return null;
        try {
            Object row = hubRow(rows);
            if (row == null) return rows;
            ArrayList<Object> copy = new ArrayList<Object>(rows.size() + 1);
            for (Object item : rows) {
                // Drop a natively added copy, so Compose never sees the same row key twice.
                if (item != row) copy.add(item);
            }
            copy.add(row);
            return copy;
        } catch (Throwable t) {
            LarptokLog.e("Could not add the Larptok Hub row", t);
            return rows;
        }
    }

    private static Object hubRow(List<?> rows) {
        Object cached = hubRow;
        if (cached != null) return cached;
        for (Object item : rows) {
            if (!(item instanceof Enum)) continue;
            Object found = constant(((Enum<?>) item).getDeclaringClass());
            if (found != null) {
                hubRow = found;
                LarptokLog.i("Hub row found in Settings and privacy (" + found.getClass().getName() + ")");
                return found;
            }
        }
        if (!warnedMissingRow) {
            warnedMissingRow = true;
            LarptokLog.w("Settings rows contain no enum with " + HUB_ROW + "; Hub row not shown.");
        }
        return null;
    }

    private static Object constant(Class<?> enumClass) {
        Object[] constants = enumClass.getEnumConstants();
        if (constants == null) return null;
        Object match = null;
        boolean hasSibling = false;
        for (Object constant : constants) {
            String name = ((Enum<?>) constant).name();
            if (HUB_ROW.equals(name)) match = constant;
            if (SIBLING_ROW.equals(name)) hasSibling = true;
        }
        return hasSibling ? match : null;
    }
}
