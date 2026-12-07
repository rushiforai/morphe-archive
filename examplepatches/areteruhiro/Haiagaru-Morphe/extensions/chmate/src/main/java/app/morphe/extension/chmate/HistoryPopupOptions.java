package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class HistoryPopupOptions {
    static final String ORDER = "historyPopupTabOrder", HIDDEN = "historyPopupHiddenTabs";
    static final int DEFAULT_ORDER = 12345;
    static final int STOCK_TABS = 0b11101;
    static final List<Integer> DEFAULT = Collections.unmodifiableList(Arrays.asList(0, 1, 2, 3, 4));
    static final String[] LABELS = {"スレ", "更新対象", "板", "書込", "画像"};

    static List<Integer> decode(int order) {
        List<Integer> tabs = new ArrayList<>(5);
        for (char digit : Integer.toString(order).toCharArray()) {
            int tab = digit - '1';
            if (tab < 0 || tab >= LABELS.length || tabs.contains(tab)) return DEFAULT;
            tabs.add(tab);
        }
        return tabs.size() == LABELS.length ? tabs : DEFAULT;
    }

    static List<Integer> visible(Context context) {
        SharedPreferences prefs = RefreshTargets.prefs(context);
        List<Integer> tabs = new ArrayList<>(decode(prefs.getInt(ORDER, DEFAULT_ORDER)));
        int hidden = prefs.getInt(HIDDEN, 0);
        tabs.removeIf(tab -> tab == 1 ? !RefreshTargetHistory.enabled(context) : (hidden & (1 << tab)) != 0);
        return tabs.isEmpty() ? Collections.singletonList(0) : tabs;
    }

    static int adjacent(List<Integer> tabs, int selected, boolean forward) {
        int index = tabs.indexOf(selected);
        return index < 0 ? tabs.get(0) : tabs.get((index + (forward ? 1 : tabs.size() - 1)) % tabs.size());
    }

    static void addSettings(LinearLayout root, Activity activity) {
        Button button = new Button(activity);
        button.setText("履歴ポップアップのタブを並べ替え・非表示");
        button.setOnClickListener(view -> edit(activity));
        root.addView(button);
    }

    private static void edit(Activity activity) {
        SharedPreferences prefs = RefreshTargets.prefs(activity);
        List<Integer> order = new ArrayList<>(decode(prefs.getInt(ORDER, DEFAULT_ORDER)));
        int[] hidden = {prefs.getInt(HIDDEN, 0)};
        boolean[] targets = {RefreshTargetHistory.enabled(activity)};
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        Runnable render = new Runnable() {
            @Override public void run() {
                rows.removeAllViews();
                for (int i = 0; i < order.size(); i++) {
                    int index = i, tab = order.get(i);
                    LinearLayout row = new LinearLayout(activity);
                    row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    CheckBox enabled = new CheckBox(activity);
                    enabled.setText(LABELS[tab]);
                    enabled.setChecked(tab == 1 ? targets[0] : (hidden[0] & (1 << tab)) == 0);
                    enabled.setOnCheckedChangeListener((view, on) -> {
                        if (tab == 1) targets[0] = on;
                        else if (on) hidden[0] &= ~(1 << tab);
                        else hidden[0] |= 1 << tab;
                    });
                    row.addView(enabled, new LinearLayout.LayoutParams(0, -2, 1));
                    for (int offset : new int[]{-1, 1}) {
                        Button move = new Button(activity);
                        move.setText(offset < 0 ? "↑" : "↓");
                        move.setContentDescription(LABELS[tab] + (offset < 0 ? "を上へ" : "を下へ"));
                        move.setEnabled(index + offset >= 0 && index + offset < order.size());
                        move.setOnClickListener(view -> { Collections.swap(order, index, index + offset); run(); });
                        row.addView(move);
                    }
                    rows.addView(row);
                }
            }
        };
        render.run();
        HaiagaruDialog dialog = new HaiagaruDialog.Builder(activity).setTitle("履歴ポップアップのタブ")
                .setView(rows).setNeutralButton("初期設定", null).setNegativeButton("キャンセル", null)
                .setPositiveButton("保存", null).create();
        dialog.setOnShowListener(ignored -> {
            dialog.getButton(android.content.DialogInterface.BUTTON_NEUTRAL).setOnClickListener(view -> {
                order.clear(); order.addAll(DEFAULT); hidden[0] = 0; targets[0] = false; render.run();
            });
            dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener(view -> {
                if (!targets[0] && (hidden[0] & STOCK_TABS) == STOCK_TABS) {
                    android.widget.Toast.makeText(activity, "タブを1つ以上表示してください", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
                int number = 0;
                for (int tab : order) number = number * 10 + tab + 1;
                prefs.edit().putInt(ORDER, number).putInt(HIDDEN, hidden[0])
                        .putBoolean(RefreshTargetHistory.VISIBLE_KEY, targets[0]).apply();
                dialog.dismiss();
            });
        });
        dialog.show();
    }

    private HistoryPopupOptions() {}
}
