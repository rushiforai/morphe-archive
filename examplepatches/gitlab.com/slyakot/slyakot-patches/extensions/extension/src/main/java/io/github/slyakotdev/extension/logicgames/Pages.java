package io.github.slyakotdev.extension.logicgames;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Previous, next and jump buttons in place of the More button of GameBoardListPage. */
final class Pages {
    private static final int SIZE = 36;

    private final Activity activity;
    private final View root;
    private final View more;
    private final LinearLayout bar;
    private final TextView range;
    private int count, page;

    static void install(Activity a, View root) {
        View more = Play.find(root, "SimpleButton");
        if (more == null) more = Play.find(root, "DraggableButton"); // LogicGames 5
        if (more != null && more.getParent() instanceof ViewGroup) new Pages(a, root, more);
    }

    private Pages(Activity a, View root, View more) {
        activity = a;
        this.root = root;
        this.more = more;
        bar = new LinearLayout(a);
        TextView previous = button("‹", 30, "Previous page");
        range = button("", 16, null);
        TextView next = button("›", 30, "Next page");
        // Both wrap around, like the original button does after the last page.
        previous.setOnClickListener(v -> open((page + pages() - 1) % pages()));
        next.setOnClickListener(v -> open((page + 1) % pages()));
        range.setOnClickListener(v -> choose());
        int gap = Play.dp(a, 6);
        bar.addView(previous, new LinearLayout.LayoutParams(0, -1, 1f));
        LinearLayout.LayoutParams middle = new LinearLayout.LayoutParams(0, -1, 2f);
        middle.leftMargin = middle.rightMargin = gap;
        bar.addView(range, middle);
        bar.addView(next, new LinearLayout.LayoutParams(0, -1, 1f));
        bar.setVisibility(View.GONE);
        ((ViewGroup) more.getParent()).addView(bar, more.getLayoutParams());
        // The game adds the levels after its own timer, and again when it resumes.
        root.getViewTreeObserver().addOnGlobalLayoutListener(this::update);
        update();
    }

    private TextView button(String title, int size, String description) {
        TextView label = new TextView(activity);
        int ink = Play.prefs(activity).getBoolean("LightTheme", false) ? Color.BLACK : Color.WHITE;
        label.setText(title);
        label.setTextSize(size);
        label.setTextColor(ink);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine();
        label.setIncludeFontPadding(false);
        label.setFocusable(true);
        label.setContentDescription(description);
        GradientDrawable outline = new GradientDrawable();
        outline.setStroke(Play.dp(activity, 1), ink);
        label.setBackground(new RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x55888888), outline, new android.graphics.drawable.ColorDrawable(Color.WHITE)));
        return label;
    }

    private int pages() { return (count + SIZE - 1) / SIZE; }

    private String range(int page) {
        return (page * SIZE + 1) + "–" + Math.min(count, (page + 1) * SIZE);
    }

    /** The game leaves the number of levels in the Intent, and the first tile tells the page. */
    private void update() {
        count = activity.getIntent().getIntExtra("SelectedLevel", 0);
        // Leaves the button of the daily puzzles in Parks: Seasons alone.
        int visibility = count > SIZE ? View.VISIBLE : View.GONE;
        if (bar.getVisibility() != visibility) bar.setVisibility(visibility);
        View tile = Play.find(root, "GameBoardPuzzle");
        if (count <= SIZE || !(tile instanceof ViewGroup)) return;
        // The level number is brought to the front, above the board size.
        ViewGroup labels = (ViewGroup) tile;
        String level = Play.text(labels.getChildAt(labels.getChildCount() - 1));
        if (!level.matches("[0-9]{1,6}")) return;
        page = Math.max(0, Math.min(pages() - 1, (Integer.parseInt(level) - 1) / SIZE));
        String title = range(page) + " of " + count + "  ▾";
        if (title.contentEquals(range.getText())) return;
        range.setText(title);
        range.setContentDescription("Levels " + range(page) + " of " + count + ". Choose a page");
    }

    private void open(int target) {
        if (count <= SIZE || activity.isFinishing()) return;
        Intent intent = activity.getIntent();
        intent.putExtra("SelectedLevel", target);
        more.performClick(); // reads the page and writes the number of levels back
        page = target; // the tiles follow a moment later
    }

    private void choose() {
        String[] ranges = new String[pages()];
        for (int i = 0; i < ranges.length; i++) ranges[i] = range(i);
        Play.dialog(activity).setTitle("Go to levels")
                .setSingleChoiceItems(ranges, page, (dialog, index) -> {
                    dialog.dismiss();
                    if (index != page) open(index);
                }).setNegativeButton("Cancel", null).show();
    }
}
