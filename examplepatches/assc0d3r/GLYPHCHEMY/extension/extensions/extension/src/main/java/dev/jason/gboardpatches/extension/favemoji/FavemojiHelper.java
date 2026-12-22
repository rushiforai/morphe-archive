package dev.jason.gboardpatches.extension.favemoji;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.customsettings.CustomSettingsHelper;

import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Runtime helper for FavemojiPatch.
 * Synchronizes user-defined favorite emojis into Gboard's expression-history.db (emoji_shares)
 * in exact order, renames "Recent Emoji" to "Favorite Emoji" when active, and optionally keeps
 * Emoji Kitchen collapsed and pinned at the top of the emoji panel.
 */
public final class FavemojiHelper {

    private static final String EXPRESSION_HISTORY_DB = "expression-history.db";
    private static final String TABLE_EMOJI_SHARES = "emoji_shares";
    private static final long MILLIS_PER_DAY = 86_400_000L;

    private static final String TRIGGER_BLOCK_INSERT = "favemoji_block_insert";
    private static final String TRIGGER_BLOCK_UPDATE = "favemoji_block_update";
    private static final String TRIGGER_BLOCK_DELETE = "favemoji_block_delete";

    private static final String RECENT_EMOJI_LABEL = "Recent Emoji";
    private static final String FAVORITE_EMOJI_LABEL = "Favorite Emoji";

    // Material AppBarLayout.LayoutParams scroll flag bitmasks.
    private static final int APPBAR_SCROLL_FLAG_SCROLL = 0x01;
    private static final int APPBAR_SCROLL_FLAG_ENTER_ALWAYS_MASK = 0x0C;
    private static final int APPBAR_SCROLL_FLAG_VALID_MASK = 0x3F;

    private static volatile boolean startupSynced = false;

    // Cached Emoji Kitchen AppBarLayout, RecyclerView rename target, and reflection handles.
    private static WeakReference<ViewGroup> activeEmojiAppBarRef = new WeakReference<>(null);
    private static WeakReference<ViewGroup> attachedRenameRecyclerRef = new WeakReference<>(null);
    private static final WeakHashMap<TextView, Boolean> watchedHeaderViews =
            new WeakHashMap<TextView, Boolean>();
    private static Method cachedAppBarSetExpanded = null;
    private static int cachedAppBarSetExpandedArity = 0;
    private static boolean appBarSetExpandedSearched = false;
    private static Field cachedScrollFlagsField = null;

    private FavemojiHelper() {
    }

    /**
     * Entry point called on Gboard onStartInputView.
     * Runs one-time startup DB sync and re-collapses Emoji Kitchen when enabled.
     */
    public static void onStartInputView(Context context) {
        ensureSyncedOnStartup(context);
        if (CustomSettingsHelper.isCollapseEmojiKitchenEnabled()) {
            ViewGroup emojiAppBar = activeEmojiAppBarRef.get();
            if (emojiAppBar != null && emojiAppBar.isAttachedToWindow()) {
                onAppBarAttached(emojiAppBar);
            }
        }
    }

    /**
     * Runs once per process on Gboard startup to ensure expression-history.db and its
     * write-freeze triggers match the saved Favemoji state.
     */
    public static void ensureSyncedOnStartup(Context context) {
        if (context == null || startupSynced) {
            return;
        }
        CustomSettingsHelper.ensureInitialized(context);
        startupSynced = true;
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        final boolean enabled = CustomSettingsHelper.isFavemojiEnabled();
        final String rawList = CustomSettingsHelper.getFavemojiList();
        new Thread(new Runnable() {
            @Override
            public void run() {
                syncFavoritesToDatabase(app, enabled, rawList);
            }
        }, "FavemojiStartupSync").start();
    }

    /**
     * Hooked from AppBarLayout.onAttachedToWindow().
     * Handles both Emoji Kitchen collapse (when enabled) and dynamic "Recent Emoji" renaming
     * (when Favemoji is active) in a single posted pass with zero cost outside the emoji panel.
     */
    public static void onAppBarAttached(final ViewGroup appBar) {
        if (appBar == null) {
            return;
        }
        CustomSettingsHelper.ensureInitializedFromView(appBar);
        final boolean shouldCollapse = CustomSettingsHelper.isCollapseEmojiKitchenEnabled();
        final boolean shouldRename = CustomSettingsHelper.isFavemojiActive();
        if (!shouldCollapse && !shouldRename) {
            return;
        }
        appBar.post(new Runnable() {
            @Override
            public void run() {
                if (!appBar.isAttachedToWindow()) {
                    return;
                }
                ViewGroup emojiRecycler = findEmojiPickerRecycler(appBar);
                if (emojiRecycler == null) {
                    return;
                }
                if (shouldCollapse) {
                    activeEmojiAppBarRef = new WeakReference<>(appBar);
                    stripEnterAlwaysFlags(appBar);
                    collapseAppBar(appBar);
                }
                if (shouldRename) {
                    applyFavoriteEmojiTitle(emojiRecycler);
                    ensureRenameHierarchyListener(emojiRecycler);
                }
            }
        });
    }

    /**************************************************************************
     *               EMOJI PANEL TITLE & EMOJI KITCHEN HELPERS                *
     **************************************************************************/

    private static ViewGroup findEmojiPickerRecycler(ViewGroup appBar) {
        if (!(appBar.getParent() instanceof ViewGroup)) {
            return null;
        }
        ViewGroup parent = (ViewGroup) appBar.getParent();
        for (int i = 0; i < parent.getChildCount(); i++) {
            View sibling = parent.getChildAt(i);
            if (sibling instanceof ViewGroup
                    && sibling != appBar
                    && isVerticalScrollContainer(sibling)) {
                String cls = sibling.getClass().getName();
                if (cls.contains("EmojiPicker") || cls.toLowerCase(Locale.ROOT).contains("emoji")) {
                    return (ViewGroup) sibling;
                }
            }
        }
        return null;
    }

    private static boolean isVerticalScrollContainer(View view) {
        if (view instanceof HorizontalScrollView) {
            return false;
        }
        if (view instanceof ScrollView || view instanceof AbsListView) {
            return true;
        }
        Class<?> cls = view.getClass();
        while (cls != null && cls != ViewGroup.class && cls != View.class) {
            if (cls.getName().contains("RecyclerView")) {
                return true;
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    private static void applyFavoriteEmojiTitle(ViewGroup emojiRecycler) {
        int halfWidth = emojiRecycler.getWidth() / 2;
        for (int i = 0; i < emojiRecycler.getChildCount(); i++) {
            View child = emojiRecycler.getChildAt(i);
            if (child == null) {
                continue;
            }
            // Skip narrow emoji cells in a single integer compare; category headers span the row.
            if (halfWidth > 0 && child.getWidth() > 0 && child.getWidth() < halfWidth) {
                continue;
            }
            renameRecentHeaderInView(child);
        }
    }

    private static void ensureRenameHierarchyListener(final ViewGroup emojiRecycler) {
        if (attachedRenameRecyclerRef.get() == emojiRecycler) {
            return;
        }
        attachedRenameRecyclerRef = new WeakReference<>(emojiRecycler);

        // Catch initial async adapter layout and panel switches (Letters/GIFs/Stickers -> Emoji).
        emojiRecycler.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (CustomSettingsHelper.isFavemojiActive()) {
                    applyFavoriteEmojiTitle(emojiRecycler);
                }
            }
        });

        // Attach watchers to newly created header ViewHolders as they enter the RecyclerView.
        emojiRecycler.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            @Override
            public void onChildViewAdded(View parent, final View child) {
                if (!CustomSettingsHelper.isFavemojiActive() || child == null) {
                    return;
                }
                int halfWidth = emojiRecycler.getWidth() / 2;
                if (halfWidth > 0 && child.getWidth() > 0 && child.getWidth() < halfWidth) {
                    return;
                }
                renameRecentHeaderInView(child);
                child.post(new Runnable() {
                    @Override
                    public void run() {
                        if (CustomSettingsHelper.isFavemojiActive()) {
                            renameRecentHeaderInView(child);
                        }
                    }
                });
            }

            @Override
            public void onChildViewRemoved(View parent, View child) {
                // No action needed on view recycle.
            }
        });
    }

    private static void renameRecentHeaderInView(View view) {
        if (view == null) {
            return;
        }
        if (view instanceof TextView) {
            final TextView tv = (TextView) view;
            CharSequence text = tv.getText();
            if (text != null && RECENT_EMOJI_LABEL.equals(text.toString().trim())) {
                tv.setText(FAVORITE_EMOJI_LABEL);
            }
            if (!watchedHeaderViews.containsKey(tv)) {
                watchedHeaderViews.put(tv, Boolean.TRUE);
                tv.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (s != null
                                && CustomSettingsHelper.isFavemojiActive()
                                && RECENT_EMOJI_LABEL.equals(s.toString().trim())) {
                            tv.setText(FAVORITE_EMOJI_LABEL);
                        }
                    }
                });
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            if (count > 4) {
                return;
            }
            for (int i = 0; i < count; i++) {
                renameRecentHeaderInView(group.getChildAt(i));
            }
        }
    }

    private static void stripEnterAlwaysFlags(ViewGroup appBar) {
        for (int i = 0; i < appBar.getChildCount(); i++) {
            View child = appBar.getChildAt(i);
            if (child == null) {
                continue;
            }
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            if (lp == null) {
                continue;
            }
            Field scrollFlagsField = resolveScrollFlagsField(lp);
            if (scrollFlagsField == null) {
                continue;
            }
            try {
                int flags = scrollFlagsField.getInt(lp);
                if ((flags & APPBAR_SCROLL_FLAG_SCROLL) != 0
                        && (flags & APPBAR_SCROLL_FLAG_ENTER_ALWAYS_MASK) != 0
                        && (flags & ~APPBAR_SCROLL_FLAG_VALID_MASK) == 0) {
                    scrollFlagsField.setInt(lp, flags & ~APPBAR_SCROLL_FLAG_ENTER_ALWAYS_MASK);
                    child.setLayoutParams(lp);
                }
            } catch (Throwable ignored) {
                // Ignore inaccessible or non-matching LayoutParams.
            }
        }
    }

    private static Field resolveScrollFlagsField(ViewGroup.LayoutParams lp) {
        if (cachedScrollFlagsField != null
                && cachedScrollFlagsField.getDeclaringClass().isInstance(lp)) {
            return cachedScrollFlagsField;
        }
        Class<?> cls = lp.getClass();
        while (cls != null
                && cls != LinearLayout.LayoutParams.class
                && cls != ViewGroup.MarginLayoutParams.class
                && cls != ViewGroup.LayoutParams.class) {
            for (Field field : cls.getDeclaredFields()) {
                if (field.getType() != int.class || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    int flags = field.getInt(lp);
                    if ((flags & APPBAR_SCROLL_FLAG_SCROLL) != 0
                            && (flags & ~APPBAR_SCROLL_FLAG_VALID_MASK) == 0) {
                        cachedScrollFlagsField = field;
                        return field;
                    }
                } catch (Throwable ignored) {
                    // Continue scanning remaining int fields.
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static void collapseAppBar(ViewGroup appBar) {
        Method method = resolveAppBarSetExpanded(appBar.getClass());
        if (method == null) {
            return;
        }
        try {
            if (cachedAppBarSetExpandedArity == 3) {
                method.invoke(appBar, Boolean.FALSE, Boolean.FALSE, Boolean.TRUE);
            } else {
                method.invoke(appBar, Boolean.FALSE, Boolean.FALSE);
            }
        } catch (Throwable ignored) {
            // Ignore invocation failures on unexpected Material versions.
        }
    }

    private static Method resolveAppBarSetExpanded(Class<?> appBarClass) {
        if (appBarSetExpandedSearched) {
            return cachedAppBarSetExpanded;
        }
        appBarSetExpandedSearched = true;

        Class<?> cls = appBarClass;
        while (cls != null && cls != ViewGroup.class && cls != View.class) {
            if (cls.getName().endsWith(".AppBarLayout")) {
                Method twoArg = null;
                Method threeArg = null;
                for (Method m : cls.getDeclaredMethods()) {
                    if (m.getReturnType() != void.class || Modifier.isStatic(m.getModifiers())) {
                        continue;
                    }
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 3
                            && params[0] == boolean.class
                            && params[1] == boolean.class
                            && params[2] == boolean.class) {
                        threeArg = m;
                    } else if (params.length == 2
                            && params[0] == boolean.class
                            && params[1] == boolean.class) {
                        if ("setExpanded".equals(m.getName()) || twoArg == null) {
                            twoArg = m;
                        }
                    }
                }
                if (threeArg != null) {
                    threeArg.setAccessible(true);
                    cachedAppBarSetExpanded = threeArg;
                    cachedAppBarSetExpandedArity = 3;
                    return threeArg;
                }
                if (twoArg != null) {
                    twoArg.setAccessible(true);
                    cachedAppBarSetExpanded = twoArg;
                    cachedAppBarSetExpandedArity = 2;
                    return twoArg;
                }
                break;
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    /**************************************************************************
     *                     SQLITE FAVORITES SYNCHRONIZATION                   *
     **************************************************************************/

    /**
     * Synchronizes favorite emojis and SQLite RAISE(IGNORE) triggers on emoji_shares.
     * When enabled with a non-empty list: drops triggers, replaces emoji_shares in exact order,
     * and installs RAISE(IGNORE) triggers so Gboard cannot mutate or reorder emoji_shares.
     * When disabled (or list empty): drops the triggers so Gboard resumes normal recents.
     * Returns null on success, or a short error message if SQLite fails.
     */
    public static synchronized String syncFavoritesToDatabase(
            Context context,
            boolean enabled,
            String rawEmojis) {
        if (context == null) {
            return null;
        }

        File dbFile = context.getDatabasePath(EXPRESSION_HISTORY_DB);
        if (dbFile == null || !dbFile.exists()) {
            return null;
        }

        List<String> emojis = enabled ? parseEmojis(rawEmojis) : new ArrayList<String>();
        boolean shouldLock = enabled && !emojis.isEmpty();

        SQLiteDatabase db = null;
        try {
            db = SQLiteDatabase.openDatabase(
                    dbFile.getAbsolutePath(),
                    null,
                    SQLiteDatabase.OPEN_READWRITE);

            // Wait up to 3s if Gboard's own WAL connection is briefly busy.
            execPragma(db, "PRAGMA busy_timeout = 3000");

            Set<String> columns = readTableColumns(db, TABLE_EMOJI_SHARES);
            if (columns.isEmpty() || !columns.contains("emoji")) {
                return null;
            }

            db.beginTransaction();
            try {
                // Always drop existing triggers first so we can write cleanly or unlock when disabled.
                dropFreezeTriggers(db);

                if (shouldLock) {
                    long nowMillis = System.currentTimeMillis();
                    long truncatedDayMillis = (nowMillis / MILLIS_PER_DAY) * MILLIS_PER_DAY;
                    int total = emojis.size();

                    db.delete(TABLE_EMOJI_SHARES, null, null);

                    for (int i = 0; i < total; i++) {
                        String emoji = emojis.get(i);
                        ContentValues values = new ContentValues();
                        values.put("emoji", emoji);

                        if (columns.contains("base_variant_emoji")) {
                            values.put("base_variant_emoji", stripSkinToneModifiers(emoji));
                        }
                        if (columns.contains("truncated_timestamp_millis")) {
                            values.put("truncated_timestamp_millis", truncatedDayMillis);
                        }
                        if (columns.contains("last_event_millis")) {
                            values.put("last_event_millis", nowMillis - (i * 1000L));
                        }
                        if (columns.contains("shares")) {
                            values.put("shares", (long) (total - i) * 100L);
                        }

                        db.insertWithOnConflict(
                                TABLE_EMOJI_SHARES,
                                null,
                                values,
                                SQLiteDatabase.CONFLICT_REPLACE);
                    }

                    // Install native SQLite triggers that silently ignore all Gboard writes to emoji_shares.
                    installFreezeTriggers(db);
                }

                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }

            // Flush WAL frames into the main DB file before Reload kills the process.
            execPragma(db, "PRAGMA wal_checkpoint(TRUNCATE)");
            return null;
        } catch (Throwable t) {
            return "Favemoji sync error: " + t.getClass().getSimpleName() + ": " + t.getMessage();
        } finally {
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable ignored) {
                    // Ignore close error.
                }
            }
        }
    }

    private static void dropFreezeTriggers(SQLiteDatabase db) {
        db.execSQL("DROP TRIGGER IF EXISTS " + TRIGGER_BLOCK_INSERT);
        db.execSQL("DROP TRIGGER IF EXISTS " + TRIGGER_BLOCK_UPDATE);
        db.execSQL("DROP TRIGGER IF EXISTS " + TRIGGER_BLOCK_DELETE);
    }

    private static void installFreezeTriggers(SQLiteDatabase db) {
        db.execSQL("CREATE TRIGGER IF NOT EXISTS " + TRIGGER_BLOCK_INSERT
                + " BEFORE INSERT ON " + TABLE_EMOJI_SHARES
                + " BEGIN SELECT RAISE(IGNORE); END;");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS " + TRIGGER_BLOCK_UPDATE
                + " BEFORE UPDATE ON " + TABLE_EMOJI_SHARES
                + " BEGIN SELECT RAISE(IGNORE); END;");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS " + TRIGGER_BLOCK_DELETE
                + " BEFORE DELETE ON " + TABLE_EMOJI_SHARES
                + " BEGIN SELECT RAISE(IGNORE); END;");
    }

    private static void execPragma(SQLiteDatabase db, String pragma) {
        Cursor c = null;
        try {
            c = db.rawQuery(pragma, null);
            if (c != null) {
                c.moveToFirst();
            }
        } catch (Throwable ignored) {
            // Best-effort pragma.
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Throwable ignored) {
                    // Ignore.
                }
            }
        }
    }

    /**
     * Splits raw user input into ordered, deduplicated Unicode grapheme clusters,
     * preserving complex emojis (skin tones, flags, ZWJ sequences, variation selectors).
     */
    public static List<String> parseEmojis(String raw) {
        List<String> result = new ArrayList<String>();
        if (raw == null || raw.trim().isEmpty()) {
            return result;
        }

        LinkedHashSet<String> seen = new LinkedHashSet<String>();
        BreakIterator iterator = BreakIterator.getCharacterInstance();
        iterator.setText(raw);

        int start = iterator.first();
        for (int end = iterator.next(); end != BreakIterator.DONE; start = end, end = iterator.next()) {
            String grapheme = raw.substring(start, end).trim();
            if (grapheme.isEmpty()) {
                continue;
            }
            if (isSeparatorOrControl(grapheme)) {
                continue;
            }
            seen.add(grapheme);
        }

        result.addAll(seen);
        return result;
    }

    private static boolean isSeparatorOrControl(String grapheme) {
        if (grapheme.length() == 1) {
            char ch = grapheme.charAt(0);
            if (ch == ',' || ch == ';' || ch == '|' || Character.isWhitespace(ch) || Character.isISOControl(ch)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes Fitzpatrick skin-tone modifier code points (U+1F3FB..U+1F3FF)
     * to compute Gboard's base_variant_emoji column cleanly.
     */
    private static String stripSkinToneModifiers(String emoji) {
        StringBuilder sb = new StringBuilder(emoji.length());
        int i = 0;
        while (i < emoji.length()) {
            int cp = emoji.codePointAt(i);
            int charCount = Character.charCount(cp);
            if (cp < 0x1F3FB || cp > 0x1F3FF) {
                sb.append(emoji, i, i + charCount);
            }
            i += charCount;
        }
        return sb.length() > 0 ? sb.toString() : emoji;
    }

    private static Set<String> readTableColumns(SQLiteDatabase db, String tableName) {
        Set<String> columns = new HashSet<String>();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null);
            if (cursor != null) {
                int nameIndex = cursor.getColumnIndex("name");
                while (cursor.moveToNext()) {
                    if (nameIndex >= 0) {
                        String col = cursor.getString(nameIndex);
                        if (col != null) {
                            columns.add(col);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Return empty set on failure.
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable ignored) {
                    // Ignore close error.
                }
            }
        }
        return columns;
    }
}
