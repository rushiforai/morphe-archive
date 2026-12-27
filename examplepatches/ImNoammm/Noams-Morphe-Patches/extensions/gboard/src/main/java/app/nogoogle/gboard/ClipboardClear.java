package app.nogoogle.gboard;

import android.util.SparseArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * "Clear button" (No-Google settings → Clipboard): next to Recent in Gboard's clipboard, it deletes every item that isn't
 * pinned. Gboard does the deleting, as with items you select, so its Undo brings them back.
 */
@SuppressWarnings("unused")
public final class ClipboardClear {
    private static final int RECENT = 1; // Gboard's number for the row over the recent items
    private static final int PADDING_DP = 8;

    private static int making;

    private ClipboardClear() {
    }

    /** Called before Gboard makes a row of the clipboard's list. */
    public static void making(int row) {
        making = row;
    }

    /** Called with each new header row. Gboard's clipboard deletes the recent items when run (the patch adds that). */
    public static View header(View header, Runnable clipboard) {
        if (making != RECENT || !NoGoogleSettings.bool(NoGoogleSettings.CLIPBOARD_CLEAR)) return header;
        LinearLayout row;
        if (header instanceof LinearLayout) { // the title and an Edit button
            row = (LinearLayout) header;
        } else {
            row = new LinearLayout(header.getContext());
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setLayoutParams(header.getLayoutParams());
            row.addView(header, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        TextView title = (TextView) row.getChildAt(0);
        TextView clear = new TextView(row.getContext());
        clear.setText("Clear");
        clear.setTextColor(title.getTextColors());
        clear.setTypeface(title.getTypeface());
        clear.setTextSize(TypedValue.COMPLEX_UNIT_PX, title.getTextSize());
        int padding = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, PADDING_DP,
                row.getResources().getDisplayMetrics()));
        clear.setPadding(2 * padding, padding, 2 * padding, padding);
        clear.setOnClickListener(v -> {
            if (v.isAttachedToWindow()) clipboard.run();
        });
        row.addView(clear, 1);
        return row;
    }

    /** The items between the Recent header and the next one, with their places in the list. */
    public static SparseArray<Object> recent(List<?> list, Object recent, Object pinned, Object tips) {
        SparseArray<Object> items = new SparseArray<>();
        for (int i = list.indexOf(recent) + 1; i < list.size() && list.get(i) != pinned && list.get(i) != tips; i++) {
            items.put(i, list.get(i));
        }
        return items;
    }
}
