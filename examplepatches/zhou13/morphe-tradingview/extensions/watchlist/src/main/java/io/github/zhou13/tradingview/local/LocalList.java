package io.github.zhou13.tradingview.local;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;

public final class LocalList {
    private static volatile java.util.List<String> current = java.util.Collections.emptyList();

    public static void remember(java.util.List<String> symbols) {
        current = symbols;
    }

    static AlertDialog.Builder dialog(Context c) {
        int mode = c.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        int theme = mode == android.content.res.Configuration.UI_MODE_NIGHT_YES
                ? android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert;
        return new AlertDialog.Builder(c, theme) {
            @Override public AlertDialog create() {
                AlertDialog result = super.create();
                result.setOnShowListener(ignored -> {
                    int ink = mode == android.content.res.Configuration.UI_MODE_NIGHT_YES
                            ? 0xffadc6ff : 0xff1849a9;
                    for (int which : new int[] { AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE,
                            AlertDialog.BUTTON_NEUTRAL }) {
                        android.widget.Button button = result.getButton(which);
                        if (button != null) button.setTextColor(ink);
                    }
                });
                return result;
            }
        };
    }

    static String label(Context c, String english, String chinese) {
        return "zh".equals(c.getResources().getConfiguration().getLocales().get(0).getLanguage())
                ? chinese : english;
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("morphe_local_watchlist", Context.MODE_PRIVATE);
    }

    private static LinkedHashSet<String> read(Context c) {
        String saved = prefs(c).getString("symbols", "");
        LinkedHashSet<String> symbols = new LinkedHashSet<>();
        if (!saved.isEmpty()) symbols.addAll(Arrays.asList(saved.split("\n")));
        return symbols;
    }

    private static void save(Context c, LinkedHashSet<String> symbols) {
        prefs(c).edit().putString("symbols", String.join("\n", symbols)).apply();
    }

    static boolean valid(String s) {
        if (s == null) return false;
        int split = s.indexOf(':');
        if (split < 1 || split == s.length() - 1 || split != s.lastIndexOf(':')) return false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.isWhitespace(ch) || Character.isISOControl(ch) || ch == ',') return false;
        }
        return true;
    }

    // All mutations run on the main thread. Read again before each write so that
    // a previously opened dialog never replaces more recent edits.
    static boolean add(Context c, String s) {
        LinkedHashSet<String> symbols = read(c);
        boolean added = symbols.add(s);
        if (added) save(c, symbols);
        return added;
    }

    static void show(Context c) {
        ArrayList<String> symbols = new ArrayList<>(read(c));
        AlertDialog.Builder builder = dialog(c)
                .setTitle(label(c, "Local watchlist", "本机自选") + " (" + symbols.size() + ")")
                .setPositiveButton(label(c, "Add", "添加"), (dialog, which) -> addDialog(c))
                .setNegativeButton(android.R.string.cancel, null);
        if (symbols.isEmpty()) {
            builder.setMessage(label(c, "Hold + beside a symbol in search, or add exchange-qualified tickers here.",
                    "在搜索结果中长按标的右侧的「＋」，或在这里输入交易所和代码。"));
        } else {
            builder.setItems(symbols.toArray(new String[0]), (dialog, position) -> openChart(c, symbols.get(position)));
            builder.setNeutralButton(label(c, "Quotes", "行情"), (dialog, which) -> Quotes.show(c, symbols, 0));
        }
        AlertDialog list = builder.show();
        if (!symbols.isEmpty()) list.getListView().setOnItemLongClickListener((parent, view, index, id) -> {
            String selected = symbols.get(index);
            list.dismiss();
            dialog(c)
                    .setMessage(label(c, "Remove from local watchlist?", "从本机自选中移除？") + "\n" + selected)
                    .setNegativeButton(android.R.string.cancel, (d, w) -> show(c))
                    .setPositiveButton(label(c, "Remove", "移除"), (d, w) -> {
                        LinkedHashSet<String> latest = read(c);
                        latest.remove(selected);
                        save(c, latest);
                        show(c);
                    }).show();
            return true;
        });
    }

    private static void addDialog(Context c) {
        AlertDialog.Builder builder = dialog(c);
        EditText input = new EditText(builder.getContext());
        input.setSingleLine(false);
        input.setMinLines(3);
        input.setMaxLines(8);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint("NASDAQ:AAPL\nNYSE:IBM");
        FrameLayout frame = new FrameLayout(c);
        int pad = Math.round(20 * c.getResources().getDisplayMetrics().density);
        frame.setPadding(pad, 0, pad, 0);
        frame.addView(input);
        builder.setTitle(label(c, "Add symbols", "添加标的"))
                .setView(frame)
                .setNegativeButton(android.R.string.cancel, (d, w) -> show(c))
                .setPositiveButton(label(c, "Save", "保存"), null);
        java.util.List<String> snapshot = current;
        if (!snapshot.isEmpty()) builder.setNeutralButton(label(c, "Copy current", "复制当前列表"), null);
        AlertDialog editor = builder.create();
        editor.show();
        if (!snapshot.isEmpty()) editor.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            LinkedHashSet<String> eligible = new LinkedHashSet<>();
            for (String symbol : snapshot) if (valid(symbol)) eligible.add(symbol);
            if (input.length() > 0) input.append("\n");
            input.append(String.join("\n", eligible));
        });
        editor.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            String[] batch = text.split("[,，\\s]+");
            LinkedHashSet<String> latest = read(c);
            for (String symbol : batch) {
                if (!valid(symbol)) {
                    input.setError(label(c, "Use EXCHANGE:TICKER", "请使用「交易所:代码」格式") + "  " + symbol);
                    return;
                }
                latest.add(symbol);
            }
            save(c, latest);
            editor.dismiss();
            show(c);
        });
    }

    static void openChart(Context c, String symbol) {
        Uri uri = Uri.parse("https://www.tradingview.com/chart/").buildUpon()
                .appendQueryParameter("symbol", symbol).build();
        Intent chart = new Intent(Intent.ACTION_VIEW, uri).setPackage(c.getPackageName());
        try {
            c.startActivity(chart);
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(c, label(c, "Chart unavailable", "无法打开图表"), Toast.LENGTH_SHORT).show();
        }
    }
}
