package app.nogoogle.gboard;

import android.content.Context;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import java.util.ArrayDeque;
import java.util.Arrays;

/**
 * "More toolbar buttons" (No-Google settings → Keyboard): copy, cut, paste, select all, Incognito's and AppAutocorrect's
 * in the toolbar's menu, from where they can be dragged onto the toolbar. The first four have Android's own names and icons.
 */
@SuppressWarnings("unused")
public final class ToolbarButton implements Runnable {
    private static final ArrayDeque<ToolbarButton> LEFT = new ArrayDeque<>(); // still to be added to the toolbar

    public final String id;
    public final int name;
    public final int icon;
    private final Runnable tap;

    /** @param action what Android calls it */
    private ToolbarButton(String id, int name, int iconAttribute, int action) {
        this.id = id;
        this.name = name;
        TypedValue drawable = new TypedValue();
        Context themed = new ContextThemeWrapper(NoGoogleSettings.context(), android.R.style.Theme_Material);
        themed.getTheme().resolveAttribute(iconAttribute, drawable, true);
        icon = drawable.resourceId;
        tap = () -> edit(action);
    }

    /** One of ours, whose name and icon the patch adds to Gboard's. */
    private ToolbarButton(String id, Runnable tap) {
        this.id = id;
        this.tap = tap;
        name = resource(id, "string");
        icon = resource(id, "drawable");
    }

    private static int resource(String id, String type) {
        Context c = NoGoogleSettings.context();
        return c.getResources().getIdentifier("nogoogle_" + id, type, c.getPackageName());
    }

    /** Patched over the ids of the toolbar's items, read when it is built: it leaves out any other. */
    public static String[] ids(String[] gboards) {
        if (!NoGoogleSettings.bool(NoGoogleSettings.EDIT_BUTTONS)) return gboards;
        ToolbarButton[] ours = {
                new ToolbarButton("copy", android.R.string.copy, android.R.attr.actionModeCopyDrawable, android.R.id.copy),
                new ToolbarButton("cut", android.R.string.cut, android.R.attr.actionModeCutDrawable, android.R.id.cut),
                new ToolbarButton("paste", android.R.string.paste, android.R.attr.actionModePasteDrawable, android.R.id.paste),
                new ToolbarButton("select_all", android.R.string.selectAll, android.R.attr.actionModeSelectAllDrawable,
                        android.R.id.selectAll),
                new ToolbarButton("incognito", Incognito::toggle),
                new ToolbarButton("autocorrect", AppAutocorrect::toggle)};
        String[] all = Arrays.copyOf(gboards, gboards.length + ours.length);
        synchronized (LEFT) {
            LEFT.clear();
            for (int i = 0; i < ours.length; i++) {
                all[gboards.length + i] = ours[i].id;
                LEFT.add(ours[i]);
            }
        }
        return all;
    }

    /** Called before Gboard adds a button of its own: one of ours, which the patch makes and adds first, or null. */
    public static ToolbarButton next() {
        synchronized (LEFT) {
            return LEFT.poll();
        }
    }

    /** A tap on it. */
    @Override
    public void run() {
        tap.run();
    }

    /** With nothing selected, Copy takes all of the text and leaves the cursor where it was. */
    private static void edit(int action) {
        InputConnection text = KeyboardNote.text();
        if (text == null) return;
        int cursor = -1;
        if (action == android.R.id.copy && TextUtils.isEmpty(text.getSelectedText(0))) {
            ExtractedText field = text.getExtractedText(new ExtractedTextRequest(), 0);
            if (field == null) return;
            cursor = field.startOffset + field.selectionStart;
            text.performContextMenuAction(android.R.id.selectAll);
        }
        text.performContextMenuAction(action);
        if (cursor >= 0) text.setSelection(cursor, cursor);
    }
}
