package app.template.extension.samsungkeyboard.controls;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

/**
 * The "Swipes and their actions" page of Patch settings: what each swipe with two or three fingers does. A choice is
 * saved at once ({@link SwipeGestures}); the keyboard reads it when it builds its view, so a restart button appears after
 * the first change. The Patch settings screen makes the page through {@link #create} (a page row, see
 * docs/heval-controls.md).
 */
@SuppressWarnings("unused")
public final class SwipeGesturesPage extends KeyboardPage {
    private static final String TITLE = "Swipes and their actions";
    private static final String INTRO = "Choose what a swipe over the keys does. \"Keyboard's own\" leaves it to the keyboard: undo and "
            + "redo for two fingers left and right while swipe typing is off, nothing for the others. While Samsung's Keys Cafe "
            + "app sets its own gestures, those are used instead of these.";
    private static final String OWN = "Keyboard's own";

    private static final String[] FINGER_NAMES = {"Two fingers", "Three fingers"};
    private static final String[] DIRECTION_NAMES = {"Swipe left", "Swipe right", "Swipe up", "Swipe down"};

    private final Map<String, Object> picked;
    private final View restartButton;

    /** Called by the Patch settings screen, by reflection. */
    public static View create(Activity activity, Runnable close, Runnable restart, int[] colors) {
        return new SwipeGesturesPage(activity, close, restart, colors).build();
    }

    private SwipeGesturesPage(Activity activity, Runnable close, Runnable restart, int[] colors) {
        super(activity, close, colors);
        picked = new HashMap<>(SwipeGestures.read(activity));
        restartButton = outlineButton("Restart the keyboard to use the changes", view -> restart.run());
        restartButton.setVisibility(View.GONE);
    }

    private View build() {
        LinearLayout content = content(INTRO);
        for (int i = 0; i < SwipeGestures.FINGERS.length; i++) {
            TextView heading = text(FINGER_NAMES[i], 14, colors[ACCENT]);
            heading.setAccessibilityHeading(true);
            heading.setPadding(dp(4), dp(i == 0 ? 0 : 20), dp(4), dp(8));
            content.addView(heading);
            LinearLayout card = card();
            for (int j = 0; j < SwipeGestures.DIRECTIONS.length; j++) card.addView(row(i, j));
            content.addView(card);
        }
        content.addView(restartButton);
        return page(TITLE, content);
    }

    private View row(int fingers, int direction) {
        LinearLayout row = column();
        row.setMinimumHeight(dp(56));
        row.setPadding(dp(16), dp(8), dp(16), dp(8));
        row.setBackground(ripple(new ColorDrawable(Color.TRANSPARENT), new ColorDrawable(Color.WHITE)));
        TextView action = text(name(fingers, direction), 14, colors[SECONDARY]);
        row.addView(text(DIRECTION_NAMES[direction], 16, colors[TEXT]));
        row.addView(action);
        row.setOnClickListener(view -> choose(fingers, direction, action));
        return row;
    }

    private void choose(int fingers, int direction, TextView action) {
        String[] names = new String[SwipeGestures.ACTIONS.length + 1];
        names[0] = OWN;
        int now = 0;
        Object saved = picked.get(SwipeGestures.key(SwipeGestures.FINGERS[fingers], SwipeGestures.DIRECTIONS[direction]));
        for (int i = 1; i < names.length; i++) {
            names[i] = SwipeGestures.ACTIONS[i - 1][1];
            if (SwipeGestures.ACTIONS[i - 1][0].equals(saved)) now = i;
        }
        new AlertDialog.Builder(activity)
                .setTitle(FINGER_NAMES[fingers] + ", " + DIRECTION_NAMES[direction].toLowerCase(java.util.Locale.ENGLISH))
                .setSingleChoiceItems(names, now, (dialog, which) -> {
                    pick(fingers, direction, which == 0 ? null : SwipeGestures.ACTIONS[which - 1][0]);
                    action.setText(name(fingers, direction));
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void pick(int fingers, int direction, String action) {
        String key = SwipeGestures.key(SwipeGestures.FINGERS[fingers], SwipeGestures.DIRECTIONS[direction]);
        if (action == null) picked.remove(key);
        else picked.put(key, action);
        SwipeGestures.save(activity, SwipeGestures.FINGERS[fingers], SwipeGestures.DIRECTIONS[direction], action);
        restartButton.setVisibility(View.VISIBLE);
    }

    private String name(int fingers, int direction) {
        Object action = picked.get(SwipeGestures.key(SwipeGestures.FINGERS[fingers], SwipeGestures.DIRECTIONS[direction]));
        String name = action instanceof String ? SwipeGestures.label((String) action) : null;
        return name == null ? OWN : name;
    }
}
