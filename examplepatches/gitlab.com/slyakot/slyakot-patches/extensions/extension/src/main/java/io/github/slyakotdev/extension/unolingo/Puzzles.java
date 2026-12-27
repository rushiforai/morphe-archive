package io.github.slyakotdev.extension.unolingo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public final class Puzzles {
    private static final String STATE = "COALESCE(scores.state,puzzles.state)";
    private static final String SERIES = "unolingo.series";
    private static final String STATUS = "unolingo.status";
    private static final String[] PACKS = {"All series", "Intro", "Bonus", "Series 1", "Series 2",
            "Series 3", "Series 4", "Series 5", "Series 6", "Series 7", "Series 8", "Series 9"};
    private static final String[] STATES = {"All progress", "New", "In progress", "Complete", "Replays"};

    private Puzzles() {}

    public static void ensureCatalog(SQLiteDatabase db) {
        // Do not rely on a preference marker: a restore or catalog update may add missing rows.
        if (DatabaseUtils.longForQuery(db, "SELECT EXISTS(SELECT 1 FROM packs WHERE purchased IS NOT 'Y')"
                + " OR EXISTS(SELECT 1 FROM packs_puzzles WHERE puzzle_id NOT IN (SELECT _id FROM puzzles))",
                null) == 0) return;
        db.beginTransaction();
        try {
            db.execSQL("UPDATE packs SET purchased='Y' WHERE purchased IS NOT 'Y'");
            db.execSQL("INSERT OR IGNORE INTO puzzles (_id,data,levelId,creationDate,lastUpdated,state,time,"
                    + "lastPlayed,moves,audited,hints,audits,resets,note) SELECT puzzle_id,date,puzzle_id/1000,"
                    + "created,updated,0,-5000,0,NULL,NULL,0,0,0,NULL FROM packs_puzzles");
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public static void next(Activity activity) {
        long id = activity.getIntent().getLongExtra("puzzle_id", -1);
        // Prefer this difficulty, wrapping within it before trying the other levels.
        launch(activity, STATE + " != 2 AND puzzles._id != " + id,
                "(levelId != " + id / 1000 + "), (puzzles._id <= " + id + "), puzzles._id", true);
    }

    private static void launch(Activity a, String where, String order, boolean replace) {
        Uri uri = Uri.parse("content://" + a.getPackageName() + "/puzzles");
        try (Cursor c = a.getContentResolver().query(uri, new String[]{"_id", "levelId"}, where, null, order)) {
            if (c == null || !c.moveToFirst()) {
                Toast.makeText(a, "No unfinished puzzles in this selection.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent().setClassName(a, "com.equazi.unolingo.ui.UnolingoPlayActivity")
                    .putExtra("puzzle_id", c.getLong(0)).putExtra("difficulty_id", c.getLong(1));
            if (replace) a.finish();
            a.startActivity(intent);
        }
    }

    static int id(Activity a, String name) {
        return a.getResources().getIdentifier(name, "id", a.getPackageName());
    }

    static Button button(LinearLayout row, String label, View.OnClickListener listener) {
        Button b = new Button(row.getContext(), null, android.R.attr.borderlessButtonStyle);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(0xffe5f4ff);
        b.setTextSize(15);
        b.setOnClickListener(listener);
        row.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        return b;
    }

    static LinearLayout toolbar(View anchor) {
        LinearLayout parent = (LinearLayout) anchor.getParent();
        LinearLayout row = new LinearLayout(parent.getContext());
        row.setBackgroundColor(0xff203b55);
        parent.addView(row, parent.indexOfChild(anchor), new LinearLayout.LayoutParams(-1, -2));
        return row;
    }

    public static void addRandom(Activity a) {
        button(toolbar(a.findViewById(android.R.id.list)), "Random puzzle", v ->
            new AlertDialog.Builder(a).setTitle("Random unfinished puzzle")
                .setItems(new String[]{"Any difficulty", "1 star", "2 stars", "3 stars", "4 stars"},
                    (d, level) -> launch(a, STATE + " != 2" + (level == 0 ? "" : " AND levelId=" + level),
                            "RANDOM()", false)).show());
    }

    public static void addFilters(Activity a) {
        LinearLayout row = toolbar(a.findViewById(android.R.id.list));
        addChoice(a, row, SERIES, PACKS);
        addChoice(a, row, STATUS, STATES);
        TextView empty = a.findViewById(id(a, "puzzles_empty"));
        empty.setText("No matching puzzles. Try another series or progress filter.");
        empty.setTextColor(0xffffffff);
    }

    private static void addChoice(Activity a, LinearLayout row, String key, String[] options) {
        int current = a.getIntent().getIntExtra(key, 0);
        button(row, options[current] + " ▾", v -> new AlertDialog.Builder(a)
                .setTitle(key.equals(SERIES) ? "Series" : "Progress")
                .setSingleChoiceItems(options, current, (dialog, choice) -> {
                    dialog.dismiss();
                    if (choice == current) return;
                    long level = a.getIntent().getLongExtra("difficulty_id", 1);
                    PreferenceManager.getDefaultSharedPreferences(a).edit()
                            .putInt("puzzle_list_pos_" + level, 0).apply();
                    a.getIntent().putExtra(key, choice);
                    a.recreate();
                }).show());
    }

    public static String filter(Activity a, String original) {
        int series = a.getIntent().getIntExtra(SERIES, 0);
        int status = a.getIntent().getIntExtra(STATUS, 0);
        // An explicit status overrides Hide completed. Otherwise preserve the native setting.
        String where = "(" + original + ")";
        if (status > 0) where = "levelId=? AND " + (status == 4 ? "scores._id IS NOT NULL" : STATE + "=" + (status - 1));
        if (series == 0) return where;
        String pack = series == 1 ? "pack_id='U0001'" : series == 2 ? "pack_id LIKE 'PP%'"
                : "pack_id NOT LIKE 'PP%' AND substr(pack_id,2,2)='0" + (series - 2) + "'";
        return where + " AND puzzles._id IN (SELECT puzzle_id FROM packs_puzzles WHERE " + pack + ")";
    }
}
