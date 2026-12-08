package app.czyeru.extension.battlecats;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Search window over {@link PackStatDatabase}. Files are only read, on a background thread. */
@SuppressWarnings("unused")
public final class StatInspectorOverlay {
    private static final int MAX_RESULTS = 200;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "BattleCatsStats");
        t.setDaemon(true);
        return t;
    });

    /** Worker thread only. */
    private static PackStatDatabase database;
    /** UI thread only. */
    private static OverlayKit.Panel panel;
    private static Dialog dialog;

    private StatInspectorOverlay() {
    }

    public static void init() {
        try {
            BattleCatsBridge.register(new BattleCatsBridge.Listener() {
                @Override
                public void onScene(String scene) {
                    update(scene);
                }
            });
        } catch (Throwable t) {
            Log.w(OverlayKit.TAG, "Stats init", t);
        }
    }

    private static int kind(String scene) {
        switch (scene) {
            case "NekoBookInit_E":
            case "AdptionInit_E":
                return PackStatDatabase.UNIT;
            case "EnemyBookInit_E":
                return PackStatDatabase.ENEMY;
            case "MapInit_E":
                return PackStatDatabase.STAGE;
            default:
                return -1;
        }
    }

    private static void update(String scene) {
        if (panel != null) {
            panel.remove();
            panel = null;
        }
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
        Activity a = BattleCatsBridge.activity();
        int kind = kind(scene);
        if (a == null || kind < 0) return;
        panel = new OverlayKit.Panel(a, "stats", "Stats", true, 0);
        panel.body.addView(OverlayKit.button(a, "Search stats", () -> open(a, kind)));
        panel.show();
    }

    private static void open(Activity a, int firstKind) {
        if (dialog != null) dialog.dismiss();
        Window w = new Window(a, firstKind);
        dialog = w.dialog;
        dialog.show();
        w.search();
    }

    private static final class Window {
        final Activity activity;
        final Dialog dialog;
        final EditText query;
        final TextView status;
        final ArrayAdapter<PackStatDatabase.Item> results;
        int kind;
        /** Drops answers to older searches. */
        volatile int request;

        Window(Activity a, int kind) {
            this.activity = a;
            this.kind = kind;
            dialog = new Dialog(a, android.R.style.Theme_DeviceDefault_NoActionBar);
            LinearLayout root = new LinearLayout(a);
            root.setOrientation(LinearLayout.VERTICAL);
            int pad = OverlayKit.dp(a, 12);
            root.setPadding(pad, pad, pad, pad);

            LinearLayout top = new LinearLayout(a);
            query = new EditText(a);
            query.setSingleLine(true);
            query.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            query.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            query.setHint("Search by name or number");
            top.addView(query, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            String[] names = {"Cats", "Enemies", "Stages"};
            for (int i = 0; i < names.length; i++) {
                int k = i;
                top.addView(OverlayKit.button(a, names[i], () -> {
                    this.kind = k;
                    search();
                }));
            }
            top.addView(OverlayKit.button(a, "Close", dialog::dismiss));
            root.addView(top);

            status = new TextView(a);
            root.addView(status);
            results = new ArrayAdapter<>(a, android.R.layout.simple_list_item_1);
            ListView list = new ListView(a);
            list.setAdapter(results);
            list.setOnItemClickListener((parent, view, position, id) ->
                    OverlayKit.guarded(() -> details(results.getItem(position))));
            root.addView(list, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
            query.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    OverlayKit.guarded(Window.this::search);
                }
            });
            dialog.setContentView(root);
        }

        void search() {
            int number = ++request;
            int wanted = kind;
            String text = query.getText().toString();
            status.setText("Reading game files…");
            Context app = activity.getApplicationContext();
            WORKER.execute(() -> {
                if (number != request) return;
                try {
                    List<PackStatDatabase.Item> found = database(app).search(wanted, text, MAX_RESULTS);
                    BattleCatsBridge.runOnUi(() -> {
                        if (number != request) return;
                        results.clear();
                        results.addAll(found);
                        status.setText(found.size() == MAX_RESULTS
                                ? "First " + MAX_RESULTS + " results. Type more to narrow it down."
                                : found.size() + " results");
                    });
                } catch (Throwable t) {
                    Log.w(OverlayKit.TAG, "Stats search", t);
                    BattleCatsBridge.runOnUi(() -> {
                        if (number != request) return;
                        results.clear();
                        status.setText(message(t));
                    });
                }
            });
        }

        void details(PackStatDatabase.Item item) {
            if (item == null) return;
            Context app = activity.getApplicationContext();
            WORKER.execute(() -> {
                String text;
                try {
                    text = database(app).details(item);
                } catch (Throwable t) {
                    Log.w(OverlayKit.TAG, "Stats details", t);
                    text = message(t);
                }
                String shown = text;
                BattleCatsBridge.runOnUi(() -> {
                    if (!dialog.isShowing()) return;
                    AlertDialog open = new AlertDialog.Builder(activity,
                            android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setMessage(shown)
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                    dialog.setOnDismissListener(d -> open.dismiss());
                });
            });
        }
    }

    private static PackStatDatabase database(Context app) throws IOException {
        if (database == null) {
            PackStatDatabase loaded = new PackStatDatabase(app.getAssets()::open);
            loaded.load();
            database = loaded;
        }
        return database;
    }

    private static String message(Throwable t) {
        return t instanceof PackStatDatabase.FormatException
                ? "Stats are not available in this game version: " + t.getMessage()
                : "The game's stat files could not be read.";
    }
}
