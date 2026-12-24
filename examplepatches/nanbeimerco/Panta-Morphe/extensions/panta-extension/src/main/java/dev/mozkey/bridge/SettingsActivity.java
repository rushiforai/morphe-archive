package dev.mozkey.bridge;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * "日本語入力", opened from the keyboard's settings list. Material 3 Expressive, built in code
 * (the bridge has no resources of its own): dynamic colour, a large title that hands over to the
 * top bar as the list scrolls, grouped rows whose shape morphs when pressed, M3 switches and
 * dialogs, spring motion, and built-in data management for mozc.data and zenz.gguf.
 */
public final class SettingsActivity extends Activity {
    private static final int REQ_IMPORT_MOZC = 4101;
    private static final int REQ_IMPORT_ZENZ = 4102;

    private Palette c;
    private LinearLayout list;
    private SharedPreferences prefs;
    private final List<Runnable> refreshers = new ArrayList<>();
    private final SharedPreferences.OnSharedPreferenceChangeListener onChange = (p, k) -> {
        for (Runnable r : refreshers) r.run();
    };

    private TextView mozcStatusView;
    private TextView zenzStatusView;
    private volatile boolean mozcBusy;
    private volatile boolean zenzBusy;

    @Override
    protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_DeviceDefault_DayNight);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        c = new Palette(this);
        prefs = Settings.prefs(this);
        Window w = getWindow();
        w.setDecorFitsSystemWindows(false);
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.setBackgroundDrawable(new ColorDrawable(c.background));
        setContentView(build());
        WindowInsetsController ic = w.getDecorView().getWindowInsetsController();
        if (ic != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            ic.setSystemBarsAppearance(c.dark ? 0 : light, light);
        }
        prefs.registerOnSharedPreferenceChangeListener(onChange);
    }

    @Override
    protected void onDestroy() {
        prefs.unregisterOnSharedPreferenceChangeListener(onChange);
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQ_IMPORT_MOZC) {
            startImport(false, uri);
        } else if (requestCode == REQ_IMPORT_ZENZ) {
            startImport(true, uri);
        }
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    // ---- screen ----

    private View build() {
        FrameLayout root = new FrameLayout(this);
        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(c.background);
        FrameLayout back = new FrameLayout(this);
        GradientDrawable backBg = new GradientDrawable();
        backBg.setShape(GradientDrawable.OVAL);
        backBg.setColor(c.surfaceHighest);
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), backBg, null));
        ImageView arrow = new ImageView(this);
        arrow.setImageDrawable(new LucideIcon(LucideIcon.ARROW_LEFT, c.onSurface));
        back.addView(arrow, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        back.setContentDescription("戻る");
        back.setOnClickListener(v -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView small = new TextView(this);
        small.setText("日本語入力");
        small.setTextColor(c.onSurface);
        small.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        small.setPadding(dp(12), 0, 0, 0);
        small.setAlpha(0f);
        bar.addView(small, new LinearLayout.LayoutParams(0, -2, 1f));
        root.addView(bar, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));

        TextView large = new TextView(this);
        large.setText("日本語入力");
        large.setTextColor(c.onSurface);
        large.setTextSize(TypedValue.COMPLEX_UNIT_SP, 36);
        large.setPadding(dp(24), dp(28), dp(24), dp(20));
        list.addView(large);

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets bars =
                insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            bar.setPadding(dp(8) + bars.left, bars.top + dp(8), dp(16) + bars.right, dp(8));
            scroll.setPadding(bars.left, bars.top + dp(64), bars.right, bars.bottom + dp(24));
            return WindowInsets.CONSUMED;
        });
        scroll.setOnScrollChangeListener((v, x, y, ox, oy) -> {
            float f = Math.max(0f, Math.min(1f, (y - dp(16)) / (float) dp(40)));
            small.setAlpha(f);
            large.setAlpha(1f - f);
            bar.setBackgroundColor(blend(c.background, c.surfaceHigh, Math.min(1f, y / (float) dp(56))));
        });

        addDataSection();

        addSectionHeader("キー");
        View lpRow = dataRow("キーの長押し", true, true, v -> new LongPressSettings(this, c).show());
        TextView lpSum = (TextView) lpRow.getTag();
        Runnable lpRefresh = () -> {
            int n = LongPress.load(this).size();
            lpSum.setText(!Settings.bool(this, LongPress.ENABLED, false) ? "オフ"
                : n == 0 ? "オン（スロットを入れたキーはまだありません）" : "オン・" + n + " キーを設定済み");
        };
        lpRefresh.run();
        refreshers.add(lpRefresh);
        LinearLayout.LayoutParams lpl = new LinearLayout.LayoutParams(-1, -2);
        lpl.setMargins(dp(16), 0, dp(16), 0);
        list.addView(lpRow, lpl);

        for (Settings.Section s : Settings.SECTIONS) {
            if (s.debugOnly && !Settings.debugBuild(this)) continue;
            addSectionHeader(s.title);
            // By its first setting, not its title (the title changes: "実験的").
            boolean isMeltype = !s.items.isEmpty()
                && Settings.MELTYPE_AUTO_DETECT.equals(s.items.get(0).key);
            boolean isWord = !s.items.isEmpty()
                && Settings.WORD_REGISTER.equals(s.items.get(0).key);
            for (int i = 0; i < s.items.size(); i++) {
                boolean isLast = !isMeltype && !isWord && i == s.items.size() - 1;
                View row = row(s.items.get(i), i == 0, isLast);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.setMargins(dp(16), i == 0 ? 0 : dp(2), dp(16), 0);
                list.addView(row, lp);
            }
            if (isWord) {
                View wordRow = dataRow("登録した単語", false, false, v -> showWordsDialog());
                TextView sum = (TextView) wordRow.getTag();
                Runnable count = () -> {
                    int n = WordStore.list(this).size();
                    sum.setText(n == 0 ? "ボタンから登録した単語はまだありません" : n + " 語（タップして確認・削除）");
                };
                count.run();
                refreshers.add(count);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.setMargins(dp(16), dp(2), dp(16), 0);
                list.addView(wordRow, lp);
                View hiddenRow = dataRow("ボタンを出さない単語", false, true, v -> showHiddenWordsDialog());
                TextView hiddenSum = (TextView) hiddenRow.getTag();
                Runnable hiddenCount = () -> {
                    int n = WordStore.hidden(this).size();
                    hiddenSum.setText(n == 0 ? "✕を2回押した単語はありません" : n + " 語（タップして元に戻す）");
                };
                hiddenCount.run();
                refreshers.add(hiddenCount);
                lp = new LinearLayout.LayoutParams(-1, -2);
                lp.setMargins(dp(16), dp(2), dp(16), 0);
                list.addView(hiddenRow, lp);
            }
            if (isMeltype) {
                View learnRow = dataRow("学習した日英の語を管理", false, true, v -> showMeltypeLearnedDialog());
                TextView sum = (TextView) learnRow.getTag();
                // The learned words load with the dictionary, in the background: count them
                // once they are there (opened before, it said "none" and the list had words).
                Runnable count = new Runnable() {
                    int tries;
                    @Override public void run() {
                        if (!MeltypeBridge.isReady() && tries++ < 50) {
                            MeltypeBridge.init(SettingsActivity.this);
                            sum.setText("学習した語を読み込んでいます…");
                            sum.postDelayed(this, 200);
                            return;
                        }
                        int cnt = MeltypeBridge.learnedItems().size();
                        sum.setText(cnt == 0 ? "学習した語はまだありません" : cnt + " 語を学習済み（タップして確認・削除）");
                    }
                };
                count.run();
                refreshers.add(count);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.setMargins(dp(16), dp(2), dp(16), 0);
                list.addView(learnRow, lp);
            }
        }
        return root;
    }

    /** The words registered from the strip's button; a tap asks whether to delete one. */
    private void showWordsDialog() {
        List<WordStore.Entry> words = WordStore.list(this);
        Sheet d = new Sheet("登録した単語");
        if (words.isEmpty()) {
            TextView none = new TextView(this);
            none.setText("変換にない語を組み立てると、キーボードの上段に登録ボタンが出ます。そこから登録した語がここに並びます。");
            none.setTextColor(c.onSurfaceVariant);
            none.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            none.setPadding(dp(24), 0, dp(24), dp(8));
            d.options.addView(none);
        }
        for (WordStore.Entry e : words) {
            d.actionOption(e.value + "（" + e.reading + "）", () -> {
                d.dismissAnimated();
                Sheet ask = new Sheet("「" + e.value + "」を削除しますか？");
                ask.button("キャンセル", ask::dismissAnimated);
                ask.button("削除", () -> {
                    if (WordStore.remove(this, e.reading, e.value)) {
                        SegmentStrip.runOffMain(MozkeyBridge::reloadWords);
                    }
                    for (Runnable r : refreshers) r.run();
                    ask.dismissAnimated();
                });
                ask.show();
            });
        }
        d.button("閉じる", d::dismissAnimated);
        d.show();
    }

    /** The words whose button was closed for good; a tap lets it come again. */
    private void showHiddenWordsDialog() {
        List<String> words = WordStore.hidden(this);
        Sheet d = new Sheet("ボタンを出さない単語");
        TextView note = new TextView(this);
        note.setText(words.isEmpty()
            ? "登録ボタンの✕を同じ単語で2回押すと、その単語ではボタンが出なくなり、ここに並びます。"
            : "タップした単語は、またボタンが出るようになります。");
        note.setTextColor(c.onSurfaceVariant);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        note.setPadding(dp(24), 0, dp(24), dp(8));
        d.options.addView(note);
        for (String w : words) {
            d.actionOption(w, () -> {
                WordStore.offerAgain(this, w);
                for (Runnable r : refreshers) r.run();
                d.dismissAnimated();
            });
        }
        d.button("閉じる", d::dismissAnimated);
        d.show();
    }

    private void showMeltypeLearnedDialog() {
        java.util.List<dev.mozkey.bridge.meltype.LanguageMemory.LearnedItem> items = MeltypeBridge.learnedItems();
        if (items.isEmpty()) {
            new android.app.AlertDialog.Builder(this)
                .setTitle("学習した日英の語")
                .setMessage("学習した語はまだありません。文節バーで英字・かなを切り替えるとここに記録されます。")
                .setPositiveButton("閉じる", null)
                .show();
            return;
        }
        String[] labels = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            dev.mozkey.bridge.meltype.LanguageMemory.LearnedItem it = items.get(i);
            String lang = it.english ? "英語" : "日本語";
            String ctx = it.contextLabel != null ? "（" + it.contextLabel + "）" : "";
            String state = it.active ? "" : " [2回目待ち]";
            labels[i] = it.word + " → " + lang + ctx + state;
        }
        new android.app.AlertDialog.Builder(this)
            .setTitle("学習した日英の語（タップで削除）")
            .setItems(labels, (d, which) -> {
                MeltypeBridge.forgetLearned(items.get(which).entryKey);
                recreate();
            })
            .setNeutralButton("すべて消去", (d, w) -> {
                MeltypeBridge.clearLearned();
                recreate();
            })
            .setNegativeButton("閉じる", null)
            .show();
    }

    private void addSectionHeader(String title) {
        TextView h = new TextView(this);
        h.setText(title);
        h.setTextColor(c.primary);
        h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        h.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        h.setPadding(dp(28), dp(20), dp(28), dp(10));
        list.addView(h);
    }

    // ---- data management section ----

    private void addDataSection() {
        addSectionHeader("データ管理（辞書・AI モデル）");
        View mozcRow = dataRow("Mozkey 変換辞書（mozc.data）", true, false, v -> {
            if (!mozcBusy) showDataDialog(false);
        });
        mozcStatusView = (TextView) mozcRow.getTag();
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-1, -2);
        lp1.setMargins(dp(16), 0, dp(16), 0);
        list.addView(mozcRow, lp1);

        View zenzRow = dataRow("Zenz AI 変換モデル（zenz.gguf）", false, true, v -> {
            if (!zenzBusy) showDataDialog(true);
        });
        zenzStatusView = (TextView) zenzRow.getTag();
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, -2);
        lp2.setMargins(dp(16), dp(2), dp(16), 0);
        list.addView(zenzRow, lp2);

        refreshDataStatus();
    }

    private View dataRow(String titleText, boolean first, boolean last, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(14), dp(16), dp(14));
        row.setMinimumHeight(dp(64));
        float outer = dp(24), inner = dp(4);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(c.surface);
        float[] rest = radii(first ? outer : inner, last ? outer : inner);
        shape.setCornerRadii(rest);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), shape, null));
        morphOnPress(row, shape, rest);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(this);
        title.setText(titleText);
        title.setTextColor(c.onSurface);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        texts.addView(title);
        TextView summary = new TextView(this);
        summary.setTextColor(c.onSurfaceVariant);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        summary.setPadding(0, dp(2), 0, 0);
        texts.addView(summary);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        row.setOnClickListener(onClick);
        row.setTag(summary);
        return row;
    }

    private void refreshDataStatus() {
        if (mozcStatusView != null && !mozcBusy) {
            File f = DataAssets.mozcFile(this);
            if (f.isFile()) {
                String state = MozkeyBridge.isBound() ? "有効" : "導入済み（キーボード再表示で有効）";
                String status = state + " ・ " + DataAssets.formatSize(f.length());
                if (f.length() != DataAssets.MOZC_EXPECTED_BYTES) {
                    status += "\n新しい辞書があります（タップして更新・約 46 MB）";
                }
                setText(mozcStatusView, status);
            } else if (DataAssets.hasAsset(this, DataAssets.MOZC_ASSET_PATH)) {
                setText(mozcStatusView, "APK 同梱辞書を使用中");
            } else {
                setText(mozcStatusView, "未導入（タップして取得・約 46 MB）\n未導入時は Gboard 標準エンジンで動作します");
            }
        }
        if (zenzStatusView != null && !zenzBusy) {
            File f = DataAssets.zenzFile(this);
            if (f.isFile()) {
                String state = MozkeyBridge.isZenzReady() ? "稼働中" : "導入済み";
                setText(zenzStatusView, state + " ・ " + DataAssets.formatSize(f.length()));
            } else if (DataAssets.hasAsset(this, DataAssets.ZENZ_ASSET_PATH)) {
                setText(zenzStatusView, "APK 同梱モデルを使用中");
            } else {
                setText(zenzStatusView, "未導入（任意・タップして取得・約 74 MB）");
            }
        }
    }

    private void showDataDialog(boolean isZenz) {
        String title = isZenz ? "Zenz AI 変換モデル" : "Mozkey 変換辞書";
        File target = isZenz ? DataAssets.zenzFile(this) : DataAssets.mozcFile(this);
        Sheet d = new Sheet(title);
        d.actionOption(
            isZenz ? "GitHub Releases からダウンロード（約 74 MB）" : "GitHub Releases からダウンロード（約 46 MB）",
            () -> {
                d.dismissAnimated();
                startDownload(isZenz);
            }
        );
        d.actionOption(
            "端末のファイルからインポート（SAF）",
            () -> {
                d.dismissAnimated();
                Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                pick.addCategory(Intent.CATEGORY_OPENABLE);
                pick.setType("*/*");
                startActivityForResult(pick, isZenz ? REQ_IMPORT_ZENZ : REQ_IMPORT_MOZC);
            }
        );
        if (target.isFile()) {
            d.actionOption("導入済みファイルを削除", () -> {
                d.dismissAnimated();
                DataAssets.deleteFile(target);
                refreshDataStatus();
                if (!isZenz && MozkeyBridge.isBound()) {
                    Toast.makeText(this, title + " を削除しました。キーボードを再起動します...", Toast.LENGTH_SHORT).show();
                    scheduleProcessRestart();
                } else {
                    Toast.makeText(this, title + " を削除しました", Toast.LENGTH_SHORT).show();
                }
            });
        }
        d.button("閉じる", d::dismissAnimated);
        d.show();
    }

    /** Built with the "Panta Offline Mode" patch: no INTERNET permission, no download. */
    private boolean offline() {
        return checkSelfPermission(android.Manifest.permission.INTERNET)
            != android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    private void startDownload(boolean isZenz) {
        if (offline()) {
            Toast.makeText(this, "オフラインモードではダウンロードできません。"
                + "「端末のファイルからインポート」で入れてください", Toast.LENGTH_LONG).show();
            return;
        }
        setBusy(isZenz, true, "ダウンロード準備中...");
        new Thread(() -> {
            try {
                File target = isZenz ? DataAssets.zenzFile(this) : DataAssets.mozcFile(this);
                String url = isZenz ? DataAssets.ZENZ_DOWNLOAD_URL : DataAssets.MOZC_DOWNLOAD_URL;
                String sha = isZenz ? DataAssets.ZENZ_EXPECTED_SHA256 : DataAssets.MOZC_EXPECTED_SHA256;
                DataAssets.downloadFile(this, url, target, sha, isZenz, (done, total) -> {
                    String msg = total > 0
                        ? String.format(java.util.Locale.US, "ダウンロード中... %d%% (%s / %s)",
                            (int) Math.min(100, (done * 100L) / total),
                            DataAssets.formatSize(done),
                            DataAssets.formatSize(total))
                        : "ダウンロード中... " + DataAssets.formatSize(done);
                    runOnUiThread(() -> setBusyText(isZenz, msg));
                });
                onDataInstalled(isZenz);
            } catch (Throwable t) {
                String err = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
                runOnUiThread(() -> {
                    setBusy(isZenz, false, null);
                    refreshDataStatus();
                    Toast.makeText(this, "ダウンロード失敗: " + err, Toast.LENGTH_LONG).show();
                });
            }
        }, isZenz ? "panta-dl-zenz" : "panta-dl-mozc").start();
    }

    private void startImport(boolean isZenz, Uri uri) {
        setBusy(isZenz, true, "ファイルをインポート中...");
        new Thread(() -> {
            try {
                File target = isZenz ? DataAssets.zenzFile(this) : DataAssets.mozcFile(this);
                DataAssets.importFromUri(this, uri, target, isZenz, (done, total) ->
                    runOnUiThread(() -> setBusyText(isZenz, "インポート中... " + DataAssets.formatSize(done)))
                );
                onDataInstalled(isZenz);
            } catch (Throwable t) {
                String err = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
                runOnUiThread(() -> {
                    setBusy(isZenz, false, null);
                    refreshDataStatus();
                    Toast.makeText(this, "インポート失敗: " + err, Toast.LENGTH_LONG).show();
                });
            }
        }, isZenz ? "panta-imp-zenz" : "panta-imp-mozc").start();
    }

    private void onDataInstalled(boolean isZenz) {
        if (isZenz) {
            MozkeyBridge.reloadZenz(this);
            runOnUiThread(() -> {
                setBusy(true, false, null);
                refreshDataStatus();
                Toast.makeText(this, "Zenz モデルを導入しました", Toast.LENGTH_LONG).show();
            });
            return;
        }
        // Do not hot-swap MozcJni mid-process: Gboard's SessionExecutor may already hold a stock
        // session ID. Restarting the IME process cleanly ensures MozkeyBridge.bind() runs before
        // SessionExecutor initializes its first session.
        runOnUiThread(() -> {
            setBusy(false, false, null);
            refreshDataStatus();
            Toast.makeText(
                this,
                "Mozkey 辞書を導入しました。反映のためキーボードを再起動します...",
                Toast.LENGTH_LONG
            ).show();
            scheduleProcessRestart();
        });
    }

    private void scheduleProcessRestart() {
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            finishAffinity();
            android.os.Process.killProcess(android.os.Process.myPid());
        }, 700L);
    }

    private void setBusy(boolean isZenz, boolean busy, String msg) {
        if (isZenz) zenzBusy = busy; else mozcBusy = busy;
        if (msg != null) setBusyText(isZenz, msg);
    }

    private void setBusyText(boolean isZenz, String msg) {
        TextView tv = isZenz ? zenzStatusView : mozcStatusView;
        if (tv != null) setText(tv, msg);
    }

    // ---- rows ----

    private View row(Settings.Item item, boolean first, boolean last) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(14), dp(16), dp(14));
        row.setMinimumHeight(dp(64));
        float outer = dp(24), inner = dp(4);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(c.surface);
        float[] rest = radii(first ? outer : inner, last ? outer : inner);
        shape.setCornerRadii(rest);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), shape, null));
        morphOnPress(row, shape, rest);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(this);
        title.setText(item.title);
        title.setTextColor(c.onSurface);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        texts.addView(title);
        TextView summary = new TextView(this);
        summary.setTextColor(c.onSurfaceVariant);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        summary.setPadding(0, dp(2), 0, 0);
        texts.addView(summary);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        Runnable refresh;
        switch (item.kind) {
            case BOOL: {
                M3Switch sw = new M3Switch(this, c);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(52), dp(32));
                lp.setMarginStart(dp(16));
                row.addView(sw, lp);
                setText(summary, item.summary);
                sw.set(Boolean.parseBoolean(Settings.get(prefs, item)), false);
                row.setOnClickListener(v -> {
                    boolean on = !Boolean.parseBoolean(Settings.get(prefs, item));
                    sw.set(on, true);
                    prefs.edit().putBoolean(item.key, on).apply();
                });
                refresh = () -> sw.set(Boolean.parseBoolean(Settings.get(prefs, item)), true);
                break;
            }
            case CHOICE: {
                refresh = () -> setText(summary, labelOf(item, Settings.get(prefs, item)));
                row.setOnClickListener(v -> choiceDialog(item));
                break;
            }
            default: {
                refresh = () -> {
                    String s = flagsLabel(item, parse(Settings.get(prefs, item)));
                    setText(summary, item.summary == null ? s : item.summary + "\n" + s);
                };
                row.setOnClickListener(v -> flagsDialog(item));
                break;
            }
        }
        Runnable enable = () -> {
            boolean on = item.dependsOn == null || Settings.bool(this, item.dependsOn, false);
            row.setEnabled(on);
            row.animate().alpha(on ? 1f : 0.38f).setDuration(200).start();
        };
        refresh.run();
        enable.run();
        refreshers.add(refresh);
        refreshers.add(enable);
        return row;
    }

    private static float[] radii(float top, float bottom) {
        return new float[] {top, top, top, top, bottom, bottom, bottom, bottom};
    }

    private void morphOnPress(View row, GradientDrawable shape, float[] rest) {
        float pressedRadius = dp(28);
        ValueAnimator[] anim = new ValueAnimator[1];
        float[] now = rest.clone();
        row.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a != MotionEvent.ACTION_DOWN && a != MotionEvent.ACTION_UP && a != MotionEvent.ACTION_CANCEL) return false;
            if (!v.isEnabled()) return false;
            boolean down = a == MotionEvent.ACTION_DOWN;
            float[] from = now.clone();
            if (anim[0] != null) anim[0].cancel();
            SegmentStrip.Spring spring = new SegmentStrip.Spring(down ? 0.8f : 0.6f, 700);
            ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
            va.setDuration(spring.durationMs());
            va.setInterpolator(spring);
            va.addUpdateListener(x -> {
                float f = (float) x.getAnimatedValue();
                for (int i = 0; i < 8; i++) now[i] = from[i] + ((down ? pressedRadius : rest[i]) - from[i]) * f;
                shape.setCornerRadii(now);
            });
            anim[0] = va;
            va.start();
            return false;
        });
    }

    private static void setText(TextView v, String text) {
        v.setText(text == null ? "" : text);
        v.setVisibility(text == null || text.isEmpty() ? View.GONE : View.VISIBLE);
    }

    // ---- dialogs ----

    private void choiceDialog(Settings.Item item) {
        int checked = indexOf(item.values, Settings.get(prefs, item));
        Sheet d = new Sheet(item.title);
        List<M3Mark> marks = new ArrayList<>();
        for (int i = 0; i < item.values.length; i++) {
            final int which = i;
            M3Mark radio = new M3Mark(this, c, false);
            radio.set(i == checked, false);
            marks.add(radio);
            d.option(item.labels[i], radio, () -> {
                for (int j = 0; j < marks.size(); j++) marks.get(j).set(j == which, true);
                prefs.edit().putString(item.key, item.values[which]).apply();
                d.content.postDelayed(d::dismissAnimated, 220);
            });
        }
        d.button("キャンセル", d::dismissAnimated);
        d.show();
    }

    private void flagsDialog(Settings.Item item) {
        int bits = parse(Settings.get(prefs, item));
        boolean[] on = new boolean[item.values.length];
        Sheet d = new Sheet(item.title);
        for (int i = 0; i < on.length; i++) {
            final int which = i;
            on[i] = (bits & parse(item.values[i])) != 0;
            M3Mark box = new M3Mark(this, c, true);
            box.set(on[i], false);
            d.option(item.labels[i], box, () -> {
                on[which] = !on[which];
                box.set(on[which], true);
            });
        }
        d.button("キャンセル", d::dismissAnimated);
        d.button("OK", () -> {
            int b = 0;
            for (int i = 0; i < on.length; i++) if (on[i]) b |= parse(item.values[i]);
            prefs.edit().putString(item.key, Integer.toString(b)).apply();
            d.dismissAnimated();
        });
        d.show();
    }

    private final class Sheet extends Dialog {
        final LinearLayout content;
        final LinearLayout options;
        final LinearLayout buttons;

        Sheet(String title) {
            super(SettingsActivity.this);
            requestWindowFeature(Window.FEATURE_NO_TITLE);
            content = new LinearLayout(getContext());
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(0, dp(24), 0, dp(16));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(c.surfaceHigh);
            bg.setCornerRadius(dp(28));
            content.setBackground(bg);
            TextView h = new TextView(getContext());
            h.setText(title);
            h.setTextColor(c.onSurface);
            h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
            h.setPadding(dp(24), 0, dp(24), dp(16));
            content.addView(h);
            options = new LinearLayout(getContext());
            options.setOrientation(LinearLayout.VERTICAL);
            ScrollView sv = new ScrollView(getContext());
            sv.addView(options);
            content.addView(sv, new LinearLayout.LayoutParams(-1, -2));
            buttons = new LinearLayout(getContext());
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setGravity(Gravity.END);
            buttons.setPadding(dp(16), dp(12), dp(16), 0);
            content.addView(buttons);
            setContentView(content);
            Window w = getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                int width = Math.min(dp(560), getResources().getDisplayMetrics().widthPixels - dp(48));
                w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                w.setDimAmount(0.32f);
            }
        }

        void actionOption(String label, Runnable onTap) {
            LinearLayout r = new LinearLayout(getContext());
            r.setOrientation(LinearLayout.HORIZONTAL);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(24), dp(12), dp(24), dp(12));
            r.setMinimumHeight(dp(56));
            r.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), null, new ColorDrawable(Color.WHITE)));
            TextView t = new TextView(getContext());
            t.setText(label);
            t.setTextColor(c.onSurface);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            r.addView(t);
            r.setOnClickListener(v -> onTap.run());
            options.addView(r, new LinearLayout.LayoutParams(-1, -2));
        }

        void option(String label, M3Mark mark, Runnable onTap) {
            LinearLayout r = new LinearLayout(getContext());
            r.setOrientation(LinearLayout.HORIZONTAL);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(24), 0, dp(24), 0);
            r.setMinimumHeight(dp(56));
            r.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), null, new ColorDrawable(Color.WHITE)));
            r.addView(mark, new LinearLayout.LayoutParams(dp(24), dp(24)));
            TextView t = new TextView(getContext());
            t.setText(label);
            t.setTextColor(c.onSurface);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            t.setPadding(dp(16), 0, 0, 0);
            r.addView(t);
            r.setOnClickListener(v -> onTap.run());
            options.addView(r, new LinearLayout.LayoutParams(-1, -2));
        }

        void button(String label, Runnable onTap) {
            TextView b = new TextView(getContext());
            b.setText(label);
            b.setTextColor(c.primary);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            b.setGravity(Gravity.CENTER);
            b.setPadding(dp(16), 0, dp(16), 0);
            b.setMinWidth(dp(64));
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadius(dp(20));
            b.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), null, mask));
            b.setOnClickListener(v -> onTap.run());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(40));
            lp.setMarginStart(dp(8));
            buttons.addView(b, lp);
        }

        @Override
        public void show() {
            super.show();
            content.setScaleX(0.86f);
            content.setScaleY(0.86f);
            content.setAlpha(0f);
            SegmentStrip.Spring spring = new SegmentStrip.Spring(0.7f, 600);
            content.animate().scaleX(1f).scaleY(1f).alpha(1f)
                .setInterpolator(spring).setDuration(spring.durationMs()).start();
        }

        void dismissAnimated() {
            if (!isShowing()) return;
            content.animate().scaleX(0.92f).scaleY(0.92f).alpha(0f)
                .setInterpolator(new android.view.animation.AccelerateInterpolator())
                .setDuration(120).withEndAction(() -> {
                    if (isShowing()) dismiss();
                }).start();
        }
    }

    // ---- controls ----

    static final class M3Switch extends View {
        private final Palette c;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final LucideIcon check;
        private final RectF r = new RectF();
        private float f;
        private boolean on;
        private ValueAnimator anim;

        M3Switch(Context ctx, Palette c) {
            super(ctx);
            this.c = c;
            check = new LucideIcon(LucideIcon.CHECK, c.onPrimaryContainer);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void set(boolean value, boolean animate) {
            float target = value ? 1f : 0f;
            if (value == on && anim == null && f == target) return;
            on = value;
            if (anim != null) anim.cancel();
            if (!animate || !isAttachedToWindow()) {
                f = target;
                invalidate();
                return;
            }
            SegmentStrip.Spring spring = new SegmentStrip.Spring(0.55f, 900);
            ValueAnimator va = ValueAnimator.ofFloat(f, target);
            va.setDuration(spring.durationMs());
            va.setInterpolator(spring);
            va.addUpdateListener(a -> {
                f = (float) a.getAnimatedValue();
                invalidate();
            });
            va.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator a) {
                    if (anim == va) anim = null;
                }
            });
            anim = va;
            va.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float d = getResources().getDisplayMetrics().density;
            float w = getWidth(), h = getHeight();
            float k = Math.max(0f, Math.min(1f, f));
            r.set(0, 0, w, h);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(blend(c.surfaceHighest, c.primary, k));
            canvas.drawRoundRect(r, h / 2, h / 2, paint);
            if (k < 1f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2 * d);
                paint.setColor(c.outline);
                paint.setAlpha(Math.round(255 * (1f - k)));
                r.inset(d, d);
                canvas.drawRoundRect(r, h / 2 - d, h / 2 - d, paint);
                paint.setAlpha(255);
            }
            float radius = (8 + 4 * f) * d;
            float cx = (16 + 20 * f) * d;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(blend(c.outline, c.onPrimary, k));
            canvas.drawCircle(cx, h / 2, radius, paint);
            if (k > 0.3f) {
                int s = Math.round(16 * d * Math.min(1f, (k - 0.3f) / 0.7f));
                check.setBounds(Math.round(cx - s / 2f), Math.round(h / 2 - s / 2f),
                    Math.round(cx + s / 2f), Math.round(h / 2 + s / 2f));
                check.draw(canvas);
            }
        }
    }

    static final class M3Mark extends View {
        private final Palette c;
        private final boolean box;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final LucideIcon check;
        private final RectF r = new RectF();
        private float f;
        private ValueAnimator anim;

        M3Mark(Context ctx, Palette c, boolean box) {
            super(ctx);
            this.c = c;
            this.box = box;
            check = new LucideIcon(LucideIcon.CHECK, c.onPrimary);
        }

        void set(boolean on, boolean animate) {
            float target = on ? 1f : 0f;
            if (anim != null) anim.cancel();
            if (!animate) {
                f = target;
                invalidate();
                return;
            }
            SegmentStrip.Spring spring = new SegmentStrip.Spring(0.5f, 900);
            anim = ValueAnimator.ofFloat(f, target);
            anim.setDuration(spring.durationMs());
            anim.setInterpolator(spring);
            anim.addUpdateListener(a -> {
                f = (float) a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float d = getResources().getDisplayMetrics().density;
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float k = Math.max(0f, Math.min(1f, f));
            int color = blend(c.onSurfaceVariant, c.primary, k);
            if (box) {
                float half = 9 * d;
                r.set(cx - half, cy - half, cx + half, cy + half);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(c.primary);
                paint.setAlpha(Math.round(255 * k));
                canvas.drawRoundRect(r, 2 * d, 2 * d, paint);
                paint.setAlpha(255);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2 * d);
                paint.setColor(color);
                r.inset(d, d);
                canvas.drawRoundRect(r, d, d, paint);
                if (f > 0.05f) {
                    int s = Math.round(14 * d * Math.min(1.2f, f));
                    check.setBounds(Math.round(cx - s / 2f), Math.round(cy - s / 2f),
                        Math.round(cx + s / 2f), Math.round(cy + s / 2f));
                    check.draw(canvas);
                }
            } else {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2 * d);
                paint.setColor(color);
                canvas.drawCircle(cx, cy, 9 * d, paint);
                if (f > 0.01f) {
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(cx, cy, 5 * d * f, paint);
                }
            }
        }
    }

    // ---- colour ----

    static int blend(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = Color.alpha(a), ar = Color.red(a), ag = Color.green(a), ab = Color.blue(a);
        return Color.argb(Math.round(aa + (Color.alpha(b) - aa) * t), Math.round(ar + (Color.red(b) - ar) * t),
            Math.round(ag + (Color.green(b) - ag) * t), Math.round(ab + (Color.blue(b) - ab) * t));
    }

    static final class Palette {
        final boolean dark;
        final int background, surface, surfaceHigh, surfaceHighest;
        final int primary, onPrimary, onPrimaryContainer, onSurface, onSurfaceVariant, outline, pressed;

        Palette(Context ctx) {
            dark = (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
            String m = dark ? "_dark" : "_light";
            background = sys(ctx, "system_surface_container" + m, dark ? 0xFF1E1F25 : 0xFFEEEDF4);
            surface = sys(ctx, (dark ? "system_surface_bright" : "system_surface_container_lowest") + m,
                dark ? 0xFF383940 : 0xFFFFFFFF);
            surfaceHigh = sys(ctx, "system_surface_container_high" + m, dark ? 0xFF292A2F : 0xFFE8E7EF);
            surfaceHighest = sys(ctx, "system_surface_container_highest" + m, dark ? 0xFF34343A : 0xFFE2E2E9);
            primary = sys(ctx, "system_primary" + m, dark ? 0xFFADC6FF : 0xFF415F91);
            onPrimary = sys(ctx, "system_on_primary" + m, dark ? 0xFF102F60 : 0xFFFFFFFF);
            onPrimaryContainer = sys(ctx, "system_on_primary_container" + m, dark ? 0xFFD6E3FF : 0xFF001B3E);
            onSurface = sys(ctx, "system_on_surface" + m, dark ? 0xFFE2E2E9 : 0xFF1A1B20);
            onSurfaceVariant = sys(ctx, "system_on_surface_variant" + m, dark ? 0xFFC4C6D0 : 0xFF44474F);
            outline = sys(ctx, "system_outline" + m, dark ? 0xFF8E9099 : 0xFF74777F);
            pressed = (onSurface & 0x00FFFFFF) | 0x1F000000;
        }

        private static int sys(Context ctx, String name, int fallback) {
            try {
                int id = ctx.getResources().getIdentifier(name, "color", "android");
                return id != 0 ? ctx.getColor(id) : fallback;
            } catch (Throwable t) {
                return fallback;
            }
        }
    }

    // ---- values ----

    private static int indexOf(String[] values, String v) {
        for (int i = 0; i < values.length; i++) if (values[i].equals(v)) return i;
        return -1;
    }

    private static String labelOf(Settings.Item item, String value) {
        int i = indexOf(item.values, value);
        return i >= 0 ? item.labels[i] : value;
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String flagsLabel(Settings.Item item, int bits) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < item.values.length; i++) {
            if ((bits & parse(item.values[i])) != 0) b.append(item.labels[i]).append(' ');
        }
        return b.length() == 0 ? "なし" : b.toString().trim();
    }

    static void open(Context ctx) {
        Intent i = new Intent(ctx, SettingsActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(i);
    }
}
