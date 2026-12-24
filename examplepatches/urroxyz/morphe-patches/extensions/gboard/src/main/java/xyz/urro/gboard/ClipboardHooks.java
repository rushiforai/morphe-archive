package xyz.urro.gboard;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Adds virtual rows after the native list. Gboard's local database/list and Tips stay untouched. */
public final class ClipboardHooks {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, List<ClipStore.Entry>> adapters = new WeakHashMap<>();
    private static final Map<Object, java.lang.ref.WeakReference<Object>> holderAdapters = new WeakHashMap<>();
    private static Context context;
    private static ClipStore store;
    private static ClipCascadeClient client;
    private static final int REMOTE_HEADER = 127;
    private static final java.util.concurrent.ExecutorService IMAGE_IO = java.util.concurrent.Executors.newSingleThreadExecutor();
    /** Must match the name the patch gives the original bind method. */
    private static final String NATIVE_BIND = "urroNative_clipboardBind";
    /** Native section headers by item type; index 0 is unused. */
    private static final Map<Object, Object[]> headers = new WeakHashMap<>();
    private static final int SEND_TAG = 0x7e750002;
    private static volatile long ttl = 3600000;
    private static volatile int maximum = 5;

    private ClipboardHooks() {}
    static SharedPreferences preferences(Context value) { return value.getSharedPreferences("urro_gboard", Context.MODE_PRIVATE); }
    static String label(boolean remote) { return preferences(context).getString(remote ? "remote_section_name" : "local_section_name", remote ? "Other devices" : "This device"); }

    private static void init(Context value) {
        if (context == null) {
            context = value.getApplicationContext(); store = new ClipStore(context); client = new ClipCascadeClient(context);
            MAIN.postDelayed(new Runnable() {
                @Override public void run() {
                    if (!adapters.isEmpty()) refresh();
                    MAIN.postDelayed(this, 60000);
                }
            }, 60000);
        }
        if (preferences(context).getBoolean("clipcascade_enabled", true)) client.start();
        // Honor the community clipboard patch's public settings API when it is installed.
        try {
            Class<?> settings = Class.forName("dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettings", false, value.getClassLoader());
            ttl = ((Number) settings.getMethod("readClipboardTtlMs", Context.class).invoke(null, context)).longValue();
            maximum = ((Number) settings.getMethod("readClipboardMaxCount", Context.class).invoke(null, context)).intValue();
        } catch (ClassNotFoundException ignored) {
            ttl = 3600000; maximum = 5;
        } catch (ReflectiveOperationException exception) { log(exception); }
    }

    /** Connects as soon as the keyboard process runs, so clips arrive before the clipboard is opened. */
    static void autostart(Context value) {
        MAIN.postDelayed(() -> {
            try { init(value); } catch (RuntimeException exception) { log(exception); }
        }, 3000);
    }

    private static Object field(Object value, String name) throws ReflectiveOperationException { return TranslationHooks.field(value, name); }
    private static Object call(Object value, String name, Class<?>[] types, Object... args) throws ReflectiveOperationException { return TranslationHooks.call(value, name, types, args); }
    private static void log(Exception exception) { android.util.Log.e("UrroGboard", "Clipboard integration failed", exception); }
    private static int nativeSize(Object adapter) throws ReflectiveOperationException { return ((List<?>) field(adapter, NativeApi.adapterItems())).size(); }
    private static List<ClipStore.Entry> snapshot(Object adapter) {
        List<ClipStore.Entry> value = adapters.get(adapter);
        if (value == null) { value = store.entries(ttl, maximum); adapters.put(adapter, value); }
        return value;
    }

    private static ClipboardRows rows(Object adapter) throws ReflectiveOperationException {
        List<?> items = (List<?>) field(adapter, NativeApi.adapterItems());
        boolean visible = context != null && preferences(context).getBoolean("show_remote_clipboard", true);
        int[] types = new int[items.size()];
        if (visible) for (int i = 0; i < types.length; i++) types[i] = ((Number) call(items.get(i), NativeApi.itemType(), new Class<?>[0])).intValue();
        return new ClipboardRows(types, visible ? snapshot(adapter).size() : 0, visible);
    }

    public static int nativePosition(Object adapter, int display) {
        try { return rows(adapter).nativePosition(display); }
        catch (ReflectiveOperationException exception) { log(exception); return display; }
    }

    /** Native clipboard callbacks use list indices; RecyclerView still uses display indices. */
    public static int nativeHolderPosition(Object holder) {
        try {
            int display = ((Number) call(holder, NativeApi.holderPosition(), new Class<?>[0])).intValue();
            java.lang.ref.WeakReference<Object> reference = holderAdapters.get(holder);
            Object adapter = reference == null ? null : reference.get();
            return adapter == null ? display : nativePosition(adapter, display);
        } catch (ReflectiveOperationException exception) { log(exception); return -1; }
    }

    /** A full refresh keeps native notifications correct when our inserted section shifts. */
    public static boolean refreshNative(Object adapter) {
        if (context == null || !adapters.containsKey(adapter)
                || !preferences(context).getBoolean("show_remote_clipboard", true)) return false;
        try { call(adapter, NativeApi.refresh(), new Class<?>[0]); return true; }
        catch (ReflectiveOperationException exception) { log(exception); return false; }
    }

    /** Used by the patched getter, which keeps its stock registers. */
    public static int countOf(Object adapter) {
        try {
            int stock = ((java.util.List<?>) field(adapter, NativeApi.adapterItems())).size();
            return count(adapter, stock);
        } catch (ReflectiveOperationException | RuntimeException exception) { log(exception); return 0; }
    }

    public static int count(Object adapter, int count) {
        try {
            long oldTtl = ttl;
            int oldMaximum = maximum;
            init((Context) field(adapter, NativeApi.adapterContext()));
            if (oldTtl != ttl || oldMaximum != maximum) adapters.remove(adapter);
            if (!preferences(context).getBoolean("show_remote_clipboard", true)) return count;
            return rows(adapter).count();
        } catch (ReflectiveOperationException | RuntimeException exception) { log(exception); return count; }
    }

    public static int type(Object adapter, int position) {
        try {
            ClipboardRows rows = rows(adapter);
            return rows.remote(position) ? position == rows.insertion ? REMOTE_HEADER : 0 : -1;
        }
        catch (ReflectiveOperationException exception) { log(exception); return -1; }
    }

    public static Object header(Object adapter, ViewGroup parent, int type) {
        if (type != REMOTE_HEADER) return null;
        try { return call(adapter, NativeApi.header(), new Class<?>[]{ViewGroup.class}, parent); }
        catch (ReflectiveOperationException exception) { log(exception); return null; }
    }

    public static boolean bind(Object adapter, Object holder, int position) {
        try {
            holderAdapters.put(holder, new java.lang.ref.WeakReference<>(adapter));
            ClipboardRows rows = rows(adapter);
            if (!rows.remote(position)) return false;
            if (position == rows.insertion) {
                ((TextView) field(holder, NativeApi.headerTitle())).setText(label(true));
                call(holder, NativeApi.headerVisibility(), new Class<?>[]{int.class}, View.VISIBLE);
                View edit = (View) field(holder, NativeApi.headerEdit());
                if (edit != null) edit.setVisibility(View.GONE);
                return true;
            }
            List<ClipStore.Entry> entries = snapshot(adapter);
            int index = position - rows.insertion - 1;
            if (index < 0 || index >= entries.size()) return true;
            ClipStore.Entry entry = entries.get(index);
            bindNatively(adapter, holder, nativeItem(adapter.getClass().getClassLoader(), entry), entry);
            // Remote rows can't join native multi-select, which only knows its own list.
            View checkbox = (View) field(holder, NativeApi.cardCheckbox());
            View root = (View) field(holder, NativeApi.holderView());
            if (checkbox != null && checkbox.getParent() instanceof View && checkbox.getParent() != root)
                ((View) checkbox.getParent()).setVisibility(View.GONE);
            root.setContentDescription(entry.type.equals("image") ? "Image from other devices" : entry.text);
            root.setOnClickListener(view -> {
                try {
                    Object item = nativeItem(adapter.getClass().getClassLoader(), entry);
                    Object keyboard = field(adapter, NativeApi.adapterKeyboard());
                    call(keyboard, NativeApi.paste(), new Class<?>[]{item.getClass(), boolean.class}, item, true);
                } catch (ReflectiveOperationException exception) { log(exception); }
            });
            root.setOnLongClickListener(view -> {
                remoteMenu(view, entry); return true;
            });
            return true;
        } catch (Exception exception) { log(exception); return true; }
    }

    /** Lends the item to Gboard's list for one bind, so remote cards look exactly like local ones. */
    @SuppressWarnings("unchecked")
    private static void bindNatively(Object adapter, Object holder, Object item, ClipStore.Entry entry) throws Exception {
        if (entry.type.equals("image")) {
            Map<Object, Object> thumbnails = (Map<Object, Object>) field(adapter, NativeApi.adapterBitmaps());
            Object cached = thumbnails.get(entry.text);
            if (!(cached instanceof android.graphics.Bitmap) || ((android.graphics.Bitmap) cached).isRecycled()) {
                // A missing file still gets a card, so it can be deleted.
                try { thumbnails.put(entry.text, ClipImages.thumbnail(context, Uri.parse(entry.text))); }
                catch (java.io.IOException | RuntimeException exception) { log(exception); }
            }
        }
        List<Object> items = (List<Object>) field(adapter, NativeApi.adapterItems());
        int position = items.size();
        items.add(item);
        try {
            for (Class<?> type = holder.getClass(); ; type = type.getSuperclass()) {
                if (type == null) throw new NoSuchMethodException(NATIVE_BIND);
                try { call(adapter, NATIVE_BIND, new Class<?>[]{type, int.class}, holder, position); break; }
                catch (NoSuchMethodException ignored) { }
            }
        } finally { items.remove(position); }
    }

    /** Called after native binding; header 1 remains Gboard's own header with just a new label. */
    public static void localBound(Object adapter, Object holder, int position) {
        try {
            List<?> items = (List<?>) field(adapter, NativeApi.adapterItems());
            if (position >= items.size()) return;
            Object item = items.get(position);
            int type = ((Number) call(item, NativeApi.itemType(), new Class<?>[0])).intValue();
            if (type < 1 || type > 3) return;
            Object[] sections = headers.get(adapter);
            if (sections == null) { sections = new Object[4]; headers.put(adapter, sections); }
            sections[type] = new java.lang.ref.WeakReference<>(holder);
            if (type == 1) ((TextView) field(holder, NativeApi.headerTitle())).setText(label(false));
        } catch (ReflectiveOperationException exception) { log(exception); }
    }

    private static Object header(Object adapter, int type) {
        Object[] sections = headers.get(adapter);
        return sections == null || type < 1 || type > 3 || sections[type] == null ? null : ((java.lang.ref.WeakReference<?>) sections[type]).get();
    }

    public static void sticky(Object adapter) {
        try {
            if (context == null) return;
            Object recycler = field(adapter, NativeApi.adapterRecycler());
            if (recycler == null) return;
            Object layout = field(recycler, NativeApi.recyclerLayout());
            if (layout == null) return;
            String positionsMethod = NativeApi.visiblePositions();
            int[] positions = (int[]) (positionsMethod.endsWith("[]")
                    ? call(layout, positionsMethod.substring(0, positionsMethod.length() - 2), new Class<?>[]{int[].class}, (Object) null)
                    : call(layout, positionsMethod, new Class<?>[0]));
            if (positions == null || positions.length == 0 || positions[0] < 0) return;
            ClipboardRows rows = rows(adapter);
            boolean remote = rows.remote(positions[0]);
            int section = 0;
            if (!remote) {
                List<?> items = (List<?>) field(adapter, NativeApi.adapterItems());
                for (int i = Math.min(rows.nativePosition(positions[0]), items.size() - 1); i >= 0; i--) {
                    section = ((Number) call(items.get(i), NativeApi.itemType(), new Class<?>[0])).intValue();
                    if (section != 0) break;
                }
            }
            Object selected = header(adapter, section);
            Object keyboard = field(adapter, NativeApi.adapterKeyboard());
            TextView sticky = (TextView) field(keyboard, NativeApi.stickyTitle());
            if (sticky != null) {
                if (remote) sticky.setText(label(true));
                else if (section == 1) sticky.setText(label(false));
                else if (selected != null) sticky.setText(((TextView) field(selected, NativeApi.headerTitle())).getText());
            }
            boolean editing = false;
            for (int type = 1; type <= 3; type++) {
                Object header = header(adapter, type);
                if (header != null) {
                    View edit = (View) field(header, NativeApi.headerEdit());
                    if (edit != null) { editing |= edit.getVisibility() == View.VISIBLE; edit.setVisibility(View.GONE); }
                }
            }
            if (!remote && editing && selected != null) ((View) field(selected, NativeApi.headerEdit())).setVisibility(View.VISIBLE);
            Object recent = header(adapter, 1);
            if (recent != null) ((TextView) field(recent, NativeApi.headerTitle())).setText(label(false));
        } catch (ReflectiveOperationException | RuntimeException exception) { log(exception); }
    }

    private static Object nativeItem(ClassLoader loader, ClipStore.Entry entry) throws ReflectiveOperationException {
        Class<?> builderClass = Class.forName(NativeApi.builderClass(), true, loader);
        Object builder = builderClass.getConstructor().newInstance();
        builderClass.getField(NativeApi.builderId()).setLong(builder, entry.id);
        java.lang.reflect.Field time = builderClass.getField(NativeApi.builderTime());
        Class<?> instant = time.getType();
        time.set(builder, instant.getMethod("ofEpochMilli", long.class).invoke(null, entry.time));
        if (entry.type.equals("image")) call(builder, NativeApi.builderUri(), new Class<?>[]{Uri.class}, Uri.parse(entry.text));
        else call(builder, NativeApi.builderText(), new Class<?>[]{String.class}, entry.text);
        Object item = Class.forName(NativeApi.itemClass(), true, loader).getConstructor(builderClass).newInstance(builder);
        call(item, NativeApi.itemPinned(), new Class<?>[]{boolean.class}, entry.pinned);
        return item;
    }

    public static void popup(Object popup, View root) {
        try {
            Object item = field(popup, NativeApi.popupItem());
            if (item == null) return;
            View delete = deleteRow(root);
            if (delete == null || !(delete.getParent() instanceof LinearLayout)) return;
            LinearLayout menu = (LinearLayout) delete.getParent();
            if (menu.getTag(SEND_TAG) != null) return;
            int deleteIndex = menu.indexOfChild(delete);
            if (deleteIndex < 1 || !(menu.getChildAt(deleteIndex - 1) instanceof LinearLayout)) return;
            LinearLayout middle = (LinearLayout) menu.getChildAt(deleteIndex - 1);
            TextView nativeText = findText(middle);
            ImageView nativeIcon = findImage(middle);
            if (nativeText == null || nativeIcon == null) return;
            LinearLayout row = new LinearLayout(menu.getContext());
            row.setGravity(middle.getGravity());
            row.setOrientation(middle.getOrientation());
            row.setLayoutDirection(middle.getLayoutDirection());
            row.setLayoutParams(new LinearLayout.LayoutParams((LinearLayout.LayoutParams) middle.getLayoutParams()));
            row.setPaddingRelative(middle.getPaddingStart(), middle.getPaddingTop(), middle.getPaddingEnd(), middle.getPaddingBottom());
            if (middle.getBackground() != null && middle.getBackground().getConstantState() != null)
                row.setBackground(middle.getBackground().getConstantState().newDrawable(root.getResources()).mutate());
            if (middle.getForeground() != null && middle.getForeground().getConstantState() != null)
                row.setForeground(middle.getForeground().getConstantState().newDrawable(root.getResources()).mutate());
            ImageView icon = new ImageView(menu.getContext());
            icon.setImageResource(android.R.drawable.ic_menu_send);
            icon.setImageTintList(nativeIcon.getImageTintList() != null ? nativeIcon.getImageTintList() : nativeText.getTextColors());
            icon.setScaleType(nativeIcon.getScaleType());
            icon.setPaddingRelative(nativeIcon.getPaddingStart(), nativeIcon.getPaddingTop(), nativeIcon.getPaddingEnd(), nativeIcon.getPaddingBottom());
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(icon, new LinearLayout.LayoutParams((LinearLayout.LayoutParams) nativeIcon.getLayoutParams()));
            TextView label = new TextView(menu.getContext()); label.setText("Send");
            label.setTextColor(nativeText.getTextColors());
            label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, nativeText.getTextSize());
            label.setTypeface(nativeText.getTypeface());
            label.setGravity(nativeText.getGravity());
            label.setLetterSpacing(nativeText.getLetterSpacing());
            label.setIncludeFontPadding(nativeText.getIncludeFontPadding());
            label.setPaddingRelative(nativeText.getPaddingStart(), nativeText.getPaddingTop(), nativeText.getPaddingEnd(), nativeText.getPaddingBottom());
            row.addView(label, new LinearLayout.LayoutParams((LinearLayout.LayoutParams) nativeText.getLayoutParams()));
            row.setOnClickListener(view -> {
                try {
                    String text = (String) call(item, NativeApi.itemText(), new Class<?>[0]);
                    String uri = (String) call(item, NativeApi.itemUri(), new Class<?>[0]);
                    if (text.isEmpty() && !uri.isEmpty()) sendImage(view, Uri.parse(uri));
                    else send(view, text, "text");
                } catch (ReflectiveOperationException exception) { log(exception); }
            });
            menu.addView(row, deleteIndex);
            menu.setTag(SEND_TAG, true);
        } catch (ReflectiveOperationException | RuntimeException | java.io.IOException exception) { log(exception); }
    }

    private static View deleteRow(View root) throws java.io.IOException {
        java.util.Set<String> labels = new java.util.HashSet<>();
        TextView nativeLabel = root instanceof ViewGroup ? findText((ViewGroup) root) : null;
        String resourcePackage = nativeLabel != null && nativeLabel.getId() > 0
                ? root.getResources().getResourcePackageName(nativeLabel.getId()) : root.getContext().getPackageName();
        try (java.io.BufferedReader input = new java.io.BufferedReader(new java.io.InputStreamReader(
                root.getContext().getAssets().open("urro_gboard_delete_labels.txt"), java.nio.charset.StandardCharsets.UTF_8))) {
            String name;
            while ((name = input.readLine()) != null) {
                int id = root.getResources().getIdentifier(name, "string", resourcePackage);
                if (id != 0) labels.add(root.getResources().getString(id));
            }
        }
        View text = findLabel(root, labels);
        while (text != null && text != root && text.getParent() instanceof View) {
            View parent = (View) text.getParent();
            if (parent instanceof LinearLayout && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL) return text;
            text = parent;
        }
        return null;
    }

    private static View findLabel(View view, java.util.Set<String> labels) {
        if (view instanceof TextView && labels.contains(((TextView) view).getText().toString())) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findLabel(group.getChildAt(i), labels);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static TextView findText(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof TextView) return (TextView) child;
            if (child instanceof ViewGroup) { TextView found = findText((ViewGroup) child); if (found != null) return found; }
        }
        return null;
    }

    private static ImageView findImage(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof ImageView) return (ImageView) child;
            if (child instanceof ViewGroup) { ImageView found = findImage((ViewGroup) child); if (found != null) return found; }
        }
        return null;
    }

    private static void remoteMenu(View anchor, ClipStore.Entry entry) {
        String[] choices = {entry.pinned ? "Unpin" : "Pin", "Edit", "Send", "Delete"};
        AlertDialog dialog = new AlertDialog.Builder(anchor.getContext()).setTitle(entry.type.equals("image") ? "Clipboard image" : "Clipboard text")
                .setItems(choices, (value, selected) -> {
                    if (selected == 0) { store.update(entry.id, entry.text, !entry.pinned, false); refresh(); }
                    else if (selected == 1) {
                        if (entry.type.equals("image")) { Toast.makeText(context, "Image editing isn't supported by Gboard", Toast.LENGTH_SHORT).show(); return; }
                        EditText editor = new EditText(anchor.getContext()); editor.setText(entry.text);
                        show(anchor, new AlertDialog.Builder(anchor.getContext()).setTitle("Edit").setView(editor).setNegativeButton("Cancel", null)
                                .setPositiveButton("Save", (d, w) -> { store.update(entry.id, editor.getText().toString(), entry.pinned, false); refresh(); }).create());
                    } else if (selected == 2) {
                        if (entry.type.equals("image")) sendImage(anchor, Uri.parse(entry.text)); else send(anchor, entry.text, "text");
                    } else { store.update(entry.id, entry.text, false, true); refresh(); }
                }).create();
        show(anchor, dialog);
    }

    private static void sendImage(View anchor, Uri uri) {
        confirm(anchor, () -> IMAGE_IO.execute(() -> {
            try (java.io.InputStream input = context.getContentResolver().openInputStream(uri)) {
                java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[8192]; int count;
                while ((count = input.read(buffer)) != -1) {
                    if (output.size() + count > ClipCascadeClient.MAX_BYTES) throw new java.io.IOException("Image too large");
                    output.write(buffer, 0, count);
                }
                client.send(android.util.Base64.encodeToString(output.toByteArray(), android.util.Base64.NO_WRAP), "image");
            } catch (Exception exception) { MAIN.post(() -> Toast.makeText(context, "Couldn't read or send this image", Toast.LENGTH_LONG).show()); }
        }));
    }
    private static void send(View anchor, String value, String type) { confirm(anchor, () -> client.send(value, type)); }
    private static void confirm(View anchor, Runnable action) {
        if (!preferences(context).getBoolean("confirm_clipboard_send", true)) { action.run(); return; }
        show(anchor, new AlertDialog.Builder(anchor.getContext()).setTitle("Send clipboard?")
                .setMessage("Send to all connected ClipCascade devices?")
                .setNegativeButton("Cancel", null).setPositiveButton("Confirm", (dialog, which) -> action.run()).create());
    }
    static void show(View anchor, AlertDialog dialog) {
        WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
        attributes.token = anchor.getWindowToken(); attributes.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
        dialog.getWindow().setAttributes(attributes); dialog.show();
    }

    static void received(String text, String type) {
        try {
            store.add(text, type, ttl, maximum);
            MAIN.post(ClipboardHooks::refresh);
        } catch (Exception exception) {
            log(exception);
            MAIN.post(() -> Toast.makeText(context, "Couldn't add the received clipboard", Toast.LENGTH_LONG).show());
        }
    }
    static void clear(Context value) {
        new ClipStore(value).clear();
        if (store != null) refresh();
    }
    static String status() { return client == null ? "Not connected" : client.status; }
    static void settingsChanged() {
        if (client != null) { if (preferences(context).getBoolean("clipcascade_enabled", true)) client.retry(); else client.stop(); }
        refresh();
    }
    private static void refresh() {
        for (Object adapter : new ArrayList<>(adapters.keySet())) {
            adapters.put(adapter, store.entries(ttl, maximum));
            try { call(adapter, NativeApi.refresh(), new Class<?>[0]); }
            catch (ReflectiveOperationException exception) { log(exception); }
        }
    }
}
