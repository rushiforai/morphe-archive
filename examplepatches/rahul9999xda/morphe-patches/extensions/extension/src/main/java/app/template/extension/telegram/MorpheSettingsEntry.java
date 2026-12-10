package app.template.extension.telegram;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Builds the native Morphe Settings-list entry, with a legacy card fallback.
 *
 * The public factory name and return type intentionally remain unchanged so
 * the bytecode injection can call this stable extension API.
 */
public final class MorpheSettingsEntry {
    private static final int MORPHE_WHITE = 0xffffffff;

    private MorpheSettingsEntry() { }

    /** Legacy factory retained for earlier Telegram row-injection targets. */
    public static View createSettingsRow(Context context) {
        return createSettingsRow(null, context);
    }

    /** Current R8 factory: prefer the host Settings Activity theme, fall back to app context. */
    public static View createSettingsRow(Object parentFragment, Context fallbackContext) {
        Context context = resolveHostContext(parentFragment, fallbackContext);
        if (context == null) {
            throw new IllegalStateException("Telegram Settings Activity and application context are unavailable");
        }

        // A single Help-style card. No separate Morphe heading above it.
        LinearLayout section = new LinearLayout(context);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(context, 12), dp(context, 8),
                dp(context, 12), dp(context, 8));
        section.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(context, 22), dp(context, 12),
                dp(context, 18), dp(context, 12));
        card.setBackground(createCardBackground(context));
        section.addView(card, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout item = new LinearLayout(context);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setMinimumHeight(dp(context, 76));
        item.setBackground(selectableBackground(context));
        item.setClickable(true);
        item.setFocusable(true);
        item.setContentDescription("Morphe Settings");
        card.addView(item, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        MorpheMarkView icon = new MorpheMarkView(context);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                dp(context, 56), dp(context, 56));
        item.addView(icon, iconParams);

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        labelsParams.leftMargin = dp(context, 18);
        item.addView(labels, labelsParams);

        TextView title = new TextView(context);
        title.setText("Morphe Settings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",
                android.graphics.Typeface.NORMAL));
        int telegramAccent = themeColor(context, android.R.attr.colorAccent, 0xff3390ec);
        title.setTextColor(telegramAccent);
        labels.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(context);
        subtitle.setText("Automatic forwarding and custom options");
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        subtitle.setLineSpacing(0f, 1.0f);
        subtitle.setTextColor(telegramAccent);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(context, 3);
        labels.addView(subtitle, subtitleParams);

        TextView chevron = new TextView(context);
        chevron.setText("›");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        chevron.setTextColor(telegramAccent);
        chevron.setGravity(Gravity.CENTER);
        item.addView(chevron, new LinearLayout.LayoutParams(
                dp(context, 24), dp(context, 48)));

        item.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                try {
                    Intent intent = new Intent(context, MorpheSettingsActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    if (!(context instanceof android.app.Activity)) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    context.startActivity(intent);
                } catch (Throwable launchError) {
                    String detail = launchError.getMessage();
                    Toast.makeText(context,
                            "Couldn't open Morphe Settings: " + (detail == null
                                    ? launchError.getClass().getSimpleName() : detail),
                            Toast.LENGTH_LONG).show();
                }
            }
        });
        return section;
    }

    /**
     * White app tile with a centred black Morphe "M" mark. Avoids font-dependent glyphs.
     */
    private static final class MorpheMarkView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path mark = new Path();
        private final GradientDrawable tile = new GradientDrawable();

        MorpheMarkView(Context context) {
            super(context);
            tile.setColor(MORPHE_WHITE);
            tile.setCornerRadius(dp(context, 15));
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float side = Math.min(getWidth(), getHeight());
            float left = (getWidth() - side) * 0.5f;
            float top = (getHeight() - side) * 0.5f;
            canvas.save();
            canvas.translate(left, top);
            tile.setBounds(0, 0, (int) side, (int) side);
            tile.draw(canvas);

            // A compact, geometric M monogram drawn as a filled path.
            // It remains crisp at Telegram's standard 56dp settings-icon size.
            float unit = side / 56f;
            canvas.translate(0f, 0f);
            canvas.scale(unit, unit);
            mark.reset();
            mark.moveTo(13f, 39f);
            mark.lineTo(13f, 17f);
            mark.cubicTo(13f, 14.5f, 16f, 13.5f, 18f, 15.5f);
            mark.lineTo(28f, 27f);
            mark.lineTo(38f, 15.5f);
            mark.cubicTo(40f, 13.5f, 43f, 14.5f, 43f, 17f);
            mark.lineTo(43f, 39f);
            mark.lineTo(36.5f, 39f);
            mark.lineTo(36.5f, 25.5f);
            mark.lineTo(30.5f, 32.5f);
            mark.cubicTo(29f, 34.2f, 27f, 34.2f, 25.5f, 32.5f);
            mark.lineTo(19.5f, 25.5f);
            mark.lineTo(19.5f, 39f);
            mark.close();
            paint.setShader(new LinearGradient(13f, 28f, 43f, 28f,
                    0xff00b67a, 0xff00e68a, Shader.TileMode.CLAMP));
            paint.setStyle(Paint.Style.FILL);
            canvas.drawPath(mark, paint);
            paint.setShader(null);
            canvas.restore();
        }
    }

    private static final String SETTINGS_TITLE = "Morphe Settings";
    private static final String SETTINGS_SUBTITLE = "Automatic forwarding and custom options";
    private static final int SETTINGS_ROW_ID = 0x4d4f5250;

    /** Native Telegram Settings-page row metadata and click bridge. */
    public static int nativeSettingsRowId() {
        return SETTINGS_ROW_ID;
    }

    /** Resource ID of the bundled green Morphe M mark on a white tile. */
    public static int nativeSettingsIconResourceId() {
        Context context = resolveTelegramApplicationContext(null);
        return resolveSettingsIconResource(context, android.R.drawable.ic_menu_manage);
    }

    /**
     * Insert directly before Telegram's Account row (native row ID 1), rather
     * than blindly prepending before profile/header rows in the Settings page.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void insertBeforeAccountSettingsRow(ArrayList rows, Object morpheRow) {
        if (rows == null || morpheRow == null) return;
        try {
            Field idField = findField(morpheRow.getClass(), "d");
            if (idField == null || idField.getType() != Integer.TYPE) {
                throw new NoSuchFieldException("Telegram Settings row ID field d:I");
            }
            idField.setAccessible(true);
            for (int i = 0; i < rows.size(); i++) {
                Object row = rows.get(i);
                if (row == null || !morpheRow.getClass().isInstance(row)) continue;
                if (idField.getInt(row) == 1) {
                    rows.add(i, morpheRow);
                    android.util.Log.i("MorpheSettingsEntry",
                            "Inserted Morphe Settings immediately before Account row at index " + i);
                    return;
                }
            }
            // Keep Settings usable on an unforeseen host layout, but make the
            // missing Account anchor explicit instead of silently claiming exact placement.
            rows.add(0, morpheRow);
            android.util.Log.w("MorpheSettingsEntry",
                    "Account row ID 1 was not present; inserted Morphe Settings at index 0 as fallback");
        } catch (Throwable error) {
            android.util.Log.e("MorpheSettingsEntry",
                    "Could not position Morphe Settings before Account row", error);
            throw new IllegalStateException("Could not insert Morphe Settings row", error);
        }
    }

    public static String nativeSettingsTitle() {
        return SETTINGS_TITLE;
    }

    public static String nativeSettingsSubtitle() {
        return SETTINGS_SUBTITLE;
    }

    public static void openFromNative(Activity activity) {
        launchSettings(activity);
    }

    /** Legacy row-array helper for 13.4.3; 13.4.4 uses Telegram native page rows. */
    public static Object appendAndroidSettingsItem(Object parentFragment, Object rows) {
        if (rows == null || !rows.getClass().isArray()) return rows;
        try {
            Class<?> rowType = rows.getClass().getComponentType();
            if (rowType == null) return rows;
            Field titleField = findField(rowType, "a");
            Field callbackField = findField(rowType, "b");
            Field rowTypeField = findField(rowType, "f");
            Field iconField = findField(rowType, "e");
            if (titleField == null || callbackField == null || rowTypeField == null || iconField == null)
                throw new NoSuchFieldException("Telegram Settings row model fields");
            int count = Array.getLength(rows);
            Object template = null;
            Object firstUsableRow = null;
            for (int i = 0; i < count; i++) {
                Object row = Array.get(rows, i);
                if (row == null) continue;
                Object title = titleField.get(row);
                if (title instanceof CharSequence && SETTINGS_TITLE.contentEquals((CharSequence) title)) {
                    android.util.Log.i("MorpheSettingsEntry", "Telegram Settings row already exists");
                    return rows;
                }
                if (!(title instanceof CharSequence) || ((CharSequence) title).length() == 0) continue;
                if (firstUsableRow == null) firstUsableRow = row;
                // Prefer a row with a Runnable callback, but don't reject the entire
                // Settings screen when this Telegram build stores callbacks differently.
                if (callbackField.get(row) instanceof Runnable) {
                    template = row;
                    break;
                }
            }
            if (template == null) template = firstUsableRow;
            if (template == null) {
                throw new IllegalStateException("Telegram Settings row array has no usable template (count=" + count + ")");
            }
            // Legacy Telegram row builders pass an ActionBar theme object, not a
            // Fragment. Resolve Telegram's application Context as the fallback so
            // the row can launch the registered MorpheSettingsActivity.
            Context applicationContext = resolveTelegramApplicationContext(parentFragment);
            Context context = resolveHostContext(parentFragment, applicationContext);
            if (context == null) {
                // The row model itself does not need an Activity Context. Do not
                // drop the Settings entry just because Telegram has not published
                // its static Application Context yet; the click action resolves it
                // again when the user opens the row.
                android.util.Log.w("MorpheSettingsEntry",
                        "Settings row has no immediate Context; creating it with extension resources");
            }
            int rowKind = ((Number) rowTypeField.get(template)).intValue();
            int icon = resolveSettingsIconResource(context, ((Number) iconField.get(template)).intValue());
            Constructor<?> constructor = rowType.getDeclaredConstructor(int.class, String.class, String.class, int.class, Runnable.class);
            constructor.setAccessible(true);
            Object morpheRow = constructor.newInstance(rowKind, SETTINGS_TITLE, SETTINGS_SUBTITLE, icon,
                    new SettingsAction(parentFragment, context));
            // The adapter rebuild (Lkn8.J / Lln8.K / Lun8.K) assigns its native row position/ID after this array is returned.
            Object expanded = Array.newInstance(rowType, count + 1);
            System.arraycopy(rows, 0, expanded, 0, count);
            Array.set(expanded, count, morpheRow);
            android.util.Log.i("MorpheSettingsEntry",
                     "Appended Morphe Settings row to Telegram Settings model; rows " + count + " -> " + (count + 1));
            return expanded;
        } catch (Throwable error) {
            android.util.Log.e("MorpheSettingsEntry", "Could not append Telegram Settings row", error);
            return rows;
        }
    }

    /**
     * Legacy adapter synchronization retained for the 13.4.3 compatibility path.
     * Telegram 13.4.4 now inserts directly into its native main Settings page.
     * The inherited f()V dispatches the Observable update notification.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void appendAndroidSettingsAdapterItem(Object adapter) {
        if (adapter == null) return;
        try {
            Field rowsField = findField(adapter.getClass(), "w");
            Field sourceField = findField(adapter.getClass(), "c");
            Field contextField = findField(adapter.getClass(), "h");
            if (rowsField == null || !(rowsField.get(adapter) instanceof ArrayList)) {
                throw new IllegalStateException("Android Settings adapter display list Lkn8.w is unavailable");
            }
            ArrayList rows = (ArrayList) rowsField.get(adapter);
            Object source = sourceField == null ? null : sourceField.get(adapter);
            Object sourceMorpheRow = null;
            if (source != null && source.getClass().isArray()) {
                int sourceLength = Array.getLength(source);
                for (int i = 0; i < sourceLength; i++) {
                    Object sourceRow = Array.get(source, i);
                    if (sourceRow == null) continue;
                    Field sourceTitle = findField(sourceRow.getClass(), "a");
                    if (sourceTitle != null && sourceTitle.get(sourceRow) instanceof CharSequence &&
                            SETTINGS_TITLE.contentEquals((CharSequence) sourceTitle.get(sourceRow))) {
                        sourceMorpheRow = sourceRow;
                        break;
                    }
                }
            }

            // Legacy adapter rebuild: reuse the exact row object from c instead of creating a second row.
            if (sourceMorpheRow != null) {
                for (Object row : rows) {
                    if (row == null) continue;
                    Field title = findField(row.getClass(), "a");
                    if (title != null && title.get(row) instanceof CharSequence &&
                            SETTINGS_TITLE.contentEquals((CharSequence) title.get(row))) {
                        android.util.Log.i("MorpheSettingsEntry",
                                "Morphe Settings already exists in Android adapter display list");
                        return;
                    }
                }
                if (rows.isEmpty()) {
                    android.util.Log.i("MorpheSettingsEntry",
                            "Settings adapter w is empty after rebuild; retaining complete source array c");
                    return;
                }
                int oldSize = rows.size();
                rows.add(sourceMorpheRow);
                try {
                    Method notifyObservers = adapter.getClass().getMethod("f");
                    if (notifyObservers.getParameterTypes().length != 0 ||
                            notifyObservers.getReturnType() != Void.TYPE) {
                        throw new NoSuchMethodException("Telegram Settings adapter observer method f()V changed");
                    }
                    notifyObservers.invoke(adapter);
                } catch (NoSuchMethodException ignored) {
                    // Some legacy adapter subclasses notify from their caller.
                }
                android.util.Log.i("MorpheSettingsEntry",
                        "Reused Morphe source row in rebuilt Android adapter list; rows " +
                                oldSize + " -> " + rows.size());
                return;
            }

            // If an older row-array hook already populated source field c, do not append
            // a second copy to adapter field w. Telegram prefers a non-empty w list.
            if (source != null && source.getClass().isArray()) {
                int sourceLength = Array.getLength(source);
                for (int i = 0; i < sourceLength; i++) {
                    Object sourceRow = Array.get(source, i);
                    if (sourceRow == null) continue;
                    Field sourceTitle = findField(sourceRow.getClass(), "a");
                    if (sourceTitle != null && sourceTitle.get(sourceRow) instanceof CharSequence &&
                            SETTINGS_TITLE.contentEquals((CharSequence) sourceTitle.get(sourceRow))) {
                        android.util.Log.i("MorpheSettingsEntry",
                                "Morphe Settings already exists in source row array; skipping legacy adapter-list injection");
                        return;
                    }
                }
            }

            Object template = null;
            Object firstUsableRow = null;

            for (Object row : rows) {
                if (row == null) continue;
                Field title = findField(row.getClass(), "a");
                if (title != null && title.get(row) instanceof CharSequence &&
                        SETTINGS_TITLE.contentEquals((CharSequence) title.get(row))) {
                    android.util.Log.i("MorpheSettingsEntry", "Morphe Settings already exists in Android adapter list");
                    return;
                }
                Field callback = findField(row.getClass(), "b");
                Field titleField = findField(row.getClass(), "a");
                if (firstUsableRow == null && titleField != null &&
                        titleField.get(row) instanceof CharSequence &&
                        ((CharSequence) titleField.get(row)).length() > 0) {
                    firstUsableRow = row;
                }
                if (template == null && titleField != null && titleField.get(row) instanceof CharSequence &&
                        ((CharSequence) titleField.get(row)).length() > 0 &&
                        callback != null && callback.get(row) instanceof Runnable) {
                    template = row;
                }
            }

            if (source != null && source.getClass().isArray()) {
                int length = Array.getLength(source);
                for (int i = 0; i < length; i++) {
                    Object row = Array.get(source, i);
                    if (row == null) continue;
                    Field title = findField(row.getClass(), "a");
                    Field callback = findField(row.getClass(), "b");
                    if (firstUsableRow == null && title != null && title.get(row) instanceof CharSequence &&
                            ((CharSequence) title.get(row)).length() > 0) {
                        firstUsableRow = row;
                    }
                    if (template == null && title != null && title.get(row) instanceof CharSequence &&
                            ((CharSequence) title.get(row)).length() > 0 &&
                            callback != null && callback.get(row) instanceof Runnable) {
                        template = row;
                    }
                }
            }

            // The new Morphe row receives its own SettingsAction callback, so the
            // template only needs to supply Telegram's row kind/icon layout values.
            // Fall back to any populated native row when this build leaves its
            // existing Runnable callback field null or stores callbacks elsewhere.
            if (template == null) template = firstUsableRow;
            if (template == null) {
                throw new IllegalStateException("Android Settings adapter has no usable native row template");
            }
            Class<?> rowType = template.getClass();
            Field rowKindField = findField(rowType, "f");
            Field iconField = findField(rowType, "e");
            if (rowKindField == null || iconField == null) {
                throw new NoSuchFieldException("Android Settings row type/icon fields");
            }

            Context context = contextField != null && contextField.get(adapter) instanceof Context
                    ? (Context) contextField.get(adapter)
                    : resolveTelegramApplicationContext(adapter);
            if (context == null) {
                throw new IllegalStateException("Android Settings adapter has no Telegram Context");
            }

            int rowKind = ((Number) rowKindField.get(template)).intValue();
            int icon = resolveSettingsIconResource(context, ((Number) iconField.get(template)).intValue());
            Constructor<?> constructor = rowType.getDeclaredConstructor(
                    int.class, String.class, String.class, int.class, Runnable.class);
            constructor.setAccessible(true);
            Object morpheRow = constructor.newInstance(rowKind, SETTINGS_TITLE, SETTINGS_SUBTITLE,
                    icon, new SettingsAction(adapter, context));
            insertBeforeAccountSettingsRow(rows, morpheRow);
            // This legacy adapter is not a RecyclerView.Adapter: its inherited
            // public f()V dispatches the android.database.Observable notification.
            // Calling f() is required after mutating w or the row can remain invisible.
            Method notifyObservers = adapter.getClass().getMethod("f");
            if (notifyObservers.getParameterTypes().length != 0 ||
                    notifyObservers.getReturnType() != Void.TYPE) {
                throw new NoSuchMethodException("Telegram Settings adapter observer method f()V changed");
            }
            notifyObservers.invoke(adapter);
            int itemCount = -1;
            try {
                Method getItemCount = adapter.getClass().getMethod("getItemCount");
                Object value = getItemCount.invoke(adapter);
                if (value instanceof Number) itemCount = ((Number) value).intValue();
            } catch (Throwable ignored) { }
            int sourceCount = source != null && source.getClass().isArray()
                    ? Array.getLength(source) : -1;
            android.util.Log.i("MorpheSettingsEntry",
                    "Appended Morphe Settings to Android adapter display list; adapter=" +
                            adapter.getClass().getName() + ", sourceRows=" + sourceCount +
                            ", rows " + (rows.size() - 1) + " -> " + rows.size() +
                            ", adapterItemCount=" + itemCount);
        } catch (Throwable error) {
            android.util.Log.e("MorpheSettingsEntry",
                    "Could not append Morphe Settings to Android adapter display list", error);
        }
    }

    /** Appends a native Lg2c row to Telegram 13.4.3 Web's Settings fragment list. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void appendWebSettingsRow(Object parentFragment, ArrayList rows) {
        if (rows == null) return;
        try {
            // Keep Web's Fragment Activity when available, but don't make row
            // visibility depend on getParentActivity() being present.
            Context context = resolveHostContext(parentFragment,
                    resolveTelegramApplicationContext(parentFragment));
            if (context == null) {
                android.util.Log.e("MorpheSettingsEntry", "No Telegram Context available for Web Settings row");
                return;
            }
            ClassLoader loader = parentFragment != null
                    ? parentFragment.getClass().getClassLoader() : context.getClassLoader();
            Class<?> rowType = Class.forName("g2c", false, loader);
            Class<?> factoryClass = Class.forName("f6a", false, loader);
            Field titleField = findField(rowType, "m");
            Field rendererTypeField = findField(rowType, "A");
            Field iconStyleField = findField(rowType, "k");
            Field colorField = findField(rowType, "C");
            if (titleField == null || rendererTypeField == null || iconStyleField == null || colorField == null)
                throw new NoSuchFieldException("Telegram 13.4.3 Web Settings row model fields");
            for (Object row : rows) {
                if (!rowType.isInstance(row)) continue;
                Object title = titleField.get(row);
                if (title instanceof CharSequence && SETTINGS_TITLE.contentEquals((CharSequence) title)) return;
            }

            Method factory = factoryClass.getDeclaredMethod("i", int.class, int.class, int.class, int.class,
                    CharSequence.class, CharSequence.class, CharSequence.class);
            factory.setAccessible(true);
            // Lf6a.i selects the native Lf6a renderer through Lg2c's renderer map.
            // The reserved d value is intercepted by the click hook; C/k are copied
            // from an existing row using the same renderer to preserve native styling.
            Object morpheRow = factory.invoke(null, SETTINGS_ROW_ID, 0, 0, 0,
                    SETTINGS_TITLE, SETTINGS_SUBTITLE, null);
            if (morpheRow == null || !rowType.isInstance(morpheRow))
                throw new IllegalStateException("Unexpected Web Settings row model");
            int rendererType = ((Number) rendererTypeField.get(morpheRow)).intValue();
            for (Object row : rows) {
                if (!rowType.isInstance(row)) continue;
                if (((Number) rendererTypeField.get(row)).intValue() != rendererType) continue;
                iconStyleField.setInt(morpheRow, iconStyleField.getInt(row));
                colorField.setLong(morpheRow, colorField.getLong(row));
                break;
            }
            insertBeforeAccountSettingsRow(rows, morpheRow);
        } catch (Throwable error) {
            android.util.Log.e("MorpheSettingsEntry", "Could not append Web Settings row", error);
        }
    }

    /** Opens Morphe Settings for the Web Settings-list click hook. */
    public static void openSettings(Object parentFragment) {
        Context context = resolveHostContext(parentFragment,
                resolveTelegramApplicationContext(parentFragment));
        if (context == null) {
            android.util.Log.e("MorpheSettingsEntry", "No Activity context for Morphe Settings");
            return;
        }
        launchSettings(context);
    }

    /** Returns the bundled Morphe mark resource for the Web row's ImageView. */
    public static int getSettingsIconResourceId(View imageView) {
        Context context = imageView == null ? null : imageView.getContext();
        return resolveSettingsIconResource(context, android.R.drawable.ic_menu_manage);
    }

    /**
     * Replaces only the icon for the Morphe Settings row. The Web binder's title
     * register is still live immediately after its native ImageView.setImageResource
     * call; using that CharSequence avoids rereading the row model from a register
     * Telegram has already reused as a CharSequence.
     */
    /**
     * Clears Telegram's native Android Settings-row tint after the row binder
     * sets the drawable. The same helper is also used by the Web binder.
     */
    public static void applyWebSettingsIconIfMorphe(View imageView, CharSequence rowTitle) {
        if (!(imageView instanceof ImageView) || rowTitle == null ||
                !SETTINGS_TITLE.contentEquals(rowTitle)) return;
        ImageView icon = (ImageView) imageView;
        icon.setImageTintList(null);
        icon.clearColorFilter();
        icon.setImageResource(getSettingsIconResourceId(imageView));
        icon.setImageTintList(null);
        icon.clearColorFilter();
        android.util.Log.i("MorpheSettingsEntry", "Applied untinted Morphe M icon to native Settings row");
    }

    /**
     * Web 13.4.4 calls the row view's updateColors() after setImageResource(),
     * which reapplies Telegram's blue theme tint. Run this helper after that
     * method and identify the Morphe row by its stable native row ID, not text.
     *
     * Telegram Android/Web 13.4.4 pass their native row root and model. Both
     * model classes use field d for the reserved 0x4d4f5250 row ID, and both
     * row roots use field d for the icon ImageView.
     */
    public static void applyNativeSettingsIconAfterColors(View rowView, Object rowModel) {
        if (rowView == null || rowModel == null) return;
        try {
            // The row binder is shared by every Telegram Settings item. Only the
            // Morphe model carries our reserved row ID; a null/String/other model
            // must never have its icon touched.
            Field idField = findField(rowModel.getClass(), "d");
            if (idField == null || idField.getType() != Integer.TYPE) return;
            idField.setAccessible(true);
            if (idField.getInt(rowModel) != SETTINGS_ROW_ID) return;

            Field iconField = findField(rowView.getClass(), "d");
            if (iconField == null || !ImageView.class.isAssignableFrom(iconField.getType())) {
                throw new NoSuchFieldException(rowView.getClass().getName()
                        + ".d is not the Telegram Settings-row ImageView");
            }
            iconField.setAccessible(true);
            Object value = iconField.get(rowView);
            if (!(value instanceof ImageView)) {
                throw new IllegalStateException("Morphe Settings row icon ImageView is unavailable");
            }
            ImageView icon = (ImageView) value;
            // Keep the bundled Morphe drawable selected by nativeSettingsIconResourceId().
            // Only remove Telegram's generic row tint after updateColors().
            icon.setImageTintList(null);
            icon.clearColorFilter();
            android.util.Log.i("MorpheSettingsEntry",
                    "Cleared Telegram tint for Morphe row only; root="
                            + rowView.getClass().getName() + " model=" + rowModel.getClass().getName());
        } catch (Throwable error) {
            android.util.Log.e("MorpheSettingsEntry",
                    "Could not apply Morphe-only native icon tint correction", error);
        }
    }

    private static TextView findSettingsTitleView(View view) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && SETTINGS_TITLE.contentEquals(text)) return (TextView) view;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findSettingsTitleView(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static ImageView findSettingsIconForTitle(TextView title) {
        if (title == null) return null;
        View current = title;
        // Telegram's row layout is a horizontal container holding the icon and
        // a vertical title/subtitle column. Climb only until that nearest common
        // row parent is found, then search that parent for its icon.
        for (int depth = 0; depth < 6 && current.getParent() instanceof View; depth++) {
            current = (View) current.getParent();
            ImageView icon = findSettingsIconView(current);
            if (icon != null) return icon;
            if (current instanceof android.view.ViewGroup
                    && ((android.view.ViewGroup) current).getChildCount() > 8) {
                break;
            }
        }
        return null;
    }

    private static ImageView findSettingsIconView(View view) {
        if (view instanceof ImageView) return (ImageView) view;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ImageView found = findSettingsIconView(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Android Preferences glyph on a Telegram-style rounded blue gradient tile.
     * The original Morphe M artwork remains available in MorpheMarkView and as
     * the standalone custom-row design; this is only the native Settings-row trial.
     */
    private static Drawable createPreferencesSettingsIcon(Context context) {
        GradientDrawable tile = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { 0xff3390ec, 0xff168bd4 });
        tile.setCornerRadius(dp(context, 13));

        Drawable preferences = context.getDrawable(android.R.drawable.ic_menu_preferences);
        if (preferences == null) {
            return createMorpheSettingsFallback(context);
        }
        preferences = preferences.mutate();
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            preferences.setTint(Color.WHITE);
        }
        LayerDrawable layered = new LayerDrawable(new Drawable[] { tile, preferences });
        int inset = dp(context, 13);
        layered.setLayerInset(1, inset, inset, inset, inset);
        return layered;
    }

    private static Drawable createMorpheSettingsFallback(Context context) {
        int side = dp(context, 56);
        MorpheMarkView mark = new MorpheMarkView(context);
        int spec = View.MeasureSpec.makeMeasureSpec(side, View.MeasureSpec.EXACTLY);
        mark.measure(spec, spec);
        mark.layout(0, 0, side, side);
        Bitmap bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        mark.draw(new Canvas(bitmap));
        return new BitmapDrawable(context.getResources(), bitmap);
    }

    /** Backward-compatible bridge retained for the 13.4.3 Web binder. */
    public static void applyWebSettingsIconAfterColors(View rowView, Object rowModel) {
        applyNativeSettingsIconAfterColors(rowView, rowModel);
    }

    private static int resolveSettingsIconResource(Context context, int fallback) {
        // Telegram's native row binder resolves this ID through Telegram's Resources.
        // Extension R.drawable IDs are not present in that resource table, so use
        // the Android framework preferences glyph for both native Android and Web rows.
        return android.R.drawable.ic_menu_preferences;
    }

    private static void launchSettings(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent(context, MorpheSettingsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable error) {
            android.util.Log.e("MorpheSettingsEntry", "Could not launch Morphe Settings", error);
        }
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    /** Marker for the Web row and Runnable callback for Android's native row model. */
    public static final class SettingsAction implements Runnable {
        private final Object parentFragment;
        private final Context fallbackContext;
        public SettingsAction(Object parentFragment, Context fallbackContext) {
            this.parentFragment = parentFragment;
            this.fallbackContext = fallbackContext;
        }
        @Override public void run() {
            launchSettings(resolveHostContext(parentFragment, fallbackContext));
        }
    }

    /**
     * Resolves the current Telegram application's Context without assuming that
     * the Settings row builder receives a Fragment. In 13.4.3 both APK variants
     * use Application class org.telegram.messenger.a with static Context field b;
     * the named ApplicationLoader field is retained only for older row builders.
     */
    private static Context resolveTelegramApplicationContext(Object anchor) {
        // Prefer the exact Application context passed to MorpheForwardingRuntime at
        // startup; fall back to Telegram's version-specific static ApplicationLoader field.
        Context runtimeContext = MorpheForwardingRuntime.getApplicationContext();
        if (runtimeContext != null) return runtimeContext;
        ClassLoader loader = anchor != null ? anchor.getClass().getClassLoader()
                : MorpheSettingsEntry.class.getClassLoader();
        String[][] candidates = new String[][] {
                {"org.telegram.messenger.a", "b"},
                {"org.telegram.messenger.ApplicationLoader", "applicationContext"}
        };
        for (String[] candidate : candidates) {
            try {
                Class<?> applicationClass = Class.forName(candidate[0], false, loader);
                Field contextField = findField(applicationClass, candidate[1]);
                if (contextField == null ||
                        !java.lang.reflect.Modifier.isStatic(contextField.getModifiers()) ||
                        !Context.class.isAssignableFrom(contextField.getType())) {
                    continue;
                }
                Object value = contextField.get(null);
                if (value instanceof Context) return (Context) value;
            } catch (Throwable ignored) { }
        }
        return null;
    }

    private static Context resolveHostContext(Object parentFragment, Context fallbackContext) {
        if (parentFragment instanceof Context) return (Context) parentFragment;
        if (parentFragment instanceof View) return ((View) parentFragment).getContext();
        if (parentFragment != null) {
            // Settings row builders can receive Telegram's ActionBar/theme object
            // rather than a Fragment. Try its Context accessor before the older
            // Fragment.getParentActivity() path.
            try {
                java.lang.reflect.Method getContext = parentFragment.getClass().getMethod("getContext");
                Object context = getContext.invoke(parentFragment);
                if (context instanceof Context) return (Context) context;
            } catch (Throwable ignored) { }
            try {
                java.lang.reflect.Method getParentActivity = parentFragment.getClass().getMethod("getParentActivity");
                Object activity = getParentActivity.invoke(parentFragment);
                if (activity instanceof Context) return (Context) activity;
            } catch (Throwable ignored) { }
        }
        return fallbackContext;
    }

    private static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static int themeColor(Context context, int attribute, int fallback) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(attribute, value, true)) {
            if (value.resourceId != 0) {
                try { return context.getResources().getColor(value.resourceId); }
                catch (Throwable ignored) { }
            }
            if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return value.data;
            }
        }
        return fallback;
    }

    private static boolean isColorDark(int color) {
        double luminance = 0.2126 * Color.red(color) + 0.7152 * Color.green(color) + 0.0722 * Color.blue(color);
        return luminance < 145.0;
    }

    private static int blend(int from, int to, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        return Color.rgb(
                Math.round(Color.red(from) * (1f - t) + Color.red(to) * t),
                Math.round(Color.green(from) * (1f - t) + Color.green(to) * t),
                Math.round(Color.blue(from) * (1f - t) + Color.blue(to) * t));
    }

    private static android.graphics.drawable.Drawable createCardBackground(Context context) {
        // Match Telegram's Help card: white rounded surface on the Settings page background.
        GradientDrawable shape = new GradientDrawable();
        int background = themeColor(context, android.R.attr.colorBackground, 0xfff1f1f3);
        boolean dark = isColorDark(background);
        shape.setColor(dark ? blend(background, Color.WHITE, 0.085f) : Color.WHITE);
        shape.setCornerRadius(dp(context, 24));
        return shape;
    }

    private static android.graphics.drawable.Drawable selectableBackground(Context context) {
        TypedArray array = context.obtainStyledAttributes(
                new int[]{android.R.attr.selectableItemBackground});
        try {
            int resource = array.getResourceId(0, 0);
            return resource != 0 ? context.getDrawable(resource) : new GradientDrawable();
        } catch (Throwable ignored) {
            return new GradientDrawable();
        } finally {
            array.recycle();
        }
    }
}
