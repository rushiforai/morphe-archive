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
import android.graphics.Rect;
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
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import dev.mozkey.bridge.meltype.LanguageMemory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * "日本語入力", opened from the keyboard's settings list. Material 3 Expressive, built in code
 * (the bridge has no resources of its own): dynamic colour, a large title that hands over to the
 * top bar as the list scrolls, grouped rows whose shape morphs when pressed, M3 switches and
 * dialogs, spring motion, and built-in data management for mozc.data and zenz.gguf.
 */
public final class SettingsActivity extends Activity implements DataJobs.Watcher {
    private static final int REQ_IMPORT_MOZC = 4101;
    private static final int REQ_IMPORT_ZENZ = 4102;
    /** What typo_habit.txt has in it (typo_habit.h), and where nothing is counted. */
    static final String HABIT_NOTE = "「打っている途中でも自動で直す」がオンのとき、キーごとの打った回数と、隣のキーと打ち間違えた組ごとの回数だけを覚えます"
        + "（直近およそ5,000打）。打った言葉、順番、時刻、指の位置は残しません。パスワード欄とシークレットモードでは数えません。"
        + "このスマホの中だけに置き、外へ送ることも、バックアップに入れることもありません";

    private Palette c;
    private LinearLayout list;
    private SharedPreferences prefs;
    private final List<Runnable> refreshers = new ArrayList<>();
    private final SharedPreferences.OnSharedPreferenceChangeListener onChange = (p, k) -> {
        for (Runnable r : refreshers) r.run();
    };

    private TextView mozcStatusView;
    private TextView zenzStatusView;
    private boolean started;

    @Override
    protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_DeviceDefault_DayNight);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        c = new Palette(this);
        prefs = Settings.prefs(this);
        Window w = getWindow();
        w.setBackgroundDrawable(new ColorDrawable(c.background));
        setContentView(build());
        Edge.toEdge(w, c.dark);
        prefs.registerOnSharedPreferenceChangeListener(onChange);
        DataJobs.watch(this);
        if (state == null && !Settings.simple(this)) TutorialActivity.offer(this);
    }

    private TextView howSummary;

    @Override
    protected void onResume() {
        super.onResume();
        if (howSummary != null) howSummary.setText(TutorialActivity.summary(this));
    }

    @Override
    protected void onDestroy() {
        prefs.unregisterOnSharedPreferenceChangeListener(onChange);
        DataJobs.unwatch(this);
        super.onDestroy();
    }

    @Override
    protected void onStart() {
        super.onStart();
        started = true;
    }

    @Override
    protected void onStop() {
        started = false;
        super.onStop();
    }

    @Override
    public void onData(boolean zenz) {
        refreshDataStatus();
    }

    @Override
    public void onProcessEnds() {
        if (started) finishAffinity();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQ_IMPORT_MOZC) {
            DataJobs.importFrom(this, false, uri);
        } else if (requestCode == REQ_IMPORT_ZENZ) {
            DataJobs.importFrom(this, true, uri);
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
            Rect bars = Edge.room(insets, false);
            bar.setPadding(dp(8) + bars.left, bars.top + dp(8), dp(16) + bars.right, dp(8));
            scroll.setPadding(bars.left, bars.top + dp(64), bars.right, bars.bottom + dp(24));
            return Edge.consumed(insets);
        });
        scroll.setOnScrollChangeListener((v, x, y, ox, oy) -> {
            float f = Math.max(0f, Math.min(1f, (y - dp(16)) / (float) dp(40)));
            small.setAlpha(f);
            large.setAlpha(1f - f);
            bar.setBackgroundColor(blend(c.background, c.surfaceHigh, Math.min(1f, y / (float) dp(56))));
        });

        // What follows is made for the mode chosen; choosing the other ends this screen (setMode).
        boolean simple = Settings.simple(this);
        if (!simple) {
            View howRow = dataRow("使い方", true, true, v -> TutorialActivity.open(this, TutorialActivity.HUB));
            howSummary = (TextView) howRow.getTag();
            LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-1, -2);
            hl.setMargins(dp(16), 0, dp(16), 0);
            list.addView(howRow, hl);
        }

        addModeSection();
        addDataSection(simple);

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

        if (simple) return root;  // all of them are for live conversion
        for (Settings.Section s : Settings.SECTIONS) {
            if (s.debugOnly && !Settings.debugBuild(this)) continue;
            addSectionHeader(s.title);
            // By its first setting, not its title (the title changes: "実験的").
            boolean isMeltype = !s.items.isEmpty()
                && Settings.MELTYPE_AUTO_DETECT.equals(s.items.get(0).key);
            boolean isWord = !s.items.isEmpty()
                && Settings.WORD_REGISTER.equals(s.items.get(0).key);
            // The button that offered words by itself is off (WordOffer.AUTO), and its settings.
            for (int i = 0; i < (isWord ? 0 : s.items.size()); i++) {
                boolean isLast = !isMeltype && !isWord
                    && !Settings.TAP_FIX.equals(s.items.get(0).key) && i == s.items.size() - 1;
                View row = row(s.items.get(i), i == 0, isLast);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.setMargins(dp(16), i == 0 ? 0 : dp(2), dp(16), 0);
                list.addView(row, lp);
            }
            if (!s.items.isEmpty() && Settings.TAP_FIX.equals(s.items.get(0).key)) {
                View forget = dataRow("覚えた打ち間違いの癖を消す", false, true, v -> askDelete(
                    "覚えた打ち間違いの癖（隣のキーの組ごとの回数）を消しますか？",
                    () -> {
                        Settings.prefs(this).edit()
                            .putString(Settings.TYPO_HABIT_CLEARED, Long.toString(System.currentTimeMillis())).apply();
                        MozkeyBridge.habitFile(this).delete();
                    }));
                TextView sum = (TextView) forget.getTag();
                Runnable when = () -> {
                    String t = Settings.string(this, Settings.TYPO_HABIT_CLEARED, "");
                    sum.setText(HABIT_NOTE + (t.isEmpty() ? ""
                        : "\n前回消した日時: " + android.text.format.DateFormat.format("M月d日 H:mm", Long.parseLong(t))));
                };
                when.run();
                refreshers.add(when);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.setMargins(dp(16), dp(2), dp(16), 0);
                list.addView(forget, lp);
            }
            if (isWord) {
                View wordRow = dataRow("登録した単語", true, true, v -> showWordsDialog());
                TextView sum = (TextView) wordRow.getTag();
                Runnable count = () -> {
                    int n = WordStore.list(this).size();
                    sum.setText(n == 0 ? "登録した単語はまだありません。文節をタップして選び、右の本のボタンを押すと登録できます" : n + " 語（タップして確認・削除）");
                };
                count.run();
                refreshers.add(count);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.setMargins(dp(16), 0, dp(16), 0);
                list.addView(wordRow, lp);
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
            d.note("キーボードの上段で文節をタップして選び、右の本のボタンを押すと、その読みで単語を登録できます。登録した語はここに並びます。");
        }
        for (WordStore.Entry e : words) {
            d.actionOption(e.value + "（" + e.reading + "）", () -> {
                d.dismissAnimated();
                askDelete("「" + e.value + "」を削除しますか？", () -> {
                    if (WordStore.remove(this, e.reading, e.value)) {
                        SegmentStrip.runOffMain(MozkeyBridge::reloadWords);
                    }
                });
            });
        }
        d.button("閉じる", d::dismissAnimated);
        d.show();
    }

    /** The words Meltype learned, deleted as the registered ones are. */
    private void showMeltypeLearnedDialog() {
        List<LanguageMemory.LearnedItem> items = MeltypeBridge.learnedItems();
        Sheet d = new Sheet("学習した日英の語");
        if (items.isEmpty()) {
            d.note("文節バーで英字とかなを切り替えると、その語をどちらで打つかを覚えます。覚えた語はここに並びます。");
        } else {
            List<String> names = new ArrayList<>();
            for (LanguageMemory.LearnedItem it : items) {
                names.add(it.word + " → " + (it.english ? "英語" : "日本語")
                    + (it.contextLabel != null ? "（" + it.contextLabel + "）" : "")
                    + (it.active ? "" : " [2回目待ち]"));
            }
            d.list(names, i -> {
                d.dismissAnimated();
                askDelete("「" + names.get(i) + "」を削除しますか？",
                    () -> MeltypeBridge.forgetLearned(items.get(i).entryKey));
            });
            d.button("すべて削除", () -> {
                d.dismissAnimated();
                askDelete("学習した " + items.size() + " 語をすべて削除しますか？", MeltypeBridge::clearLearned);
            });
        }
        d.button("閉じる", d::dismissAnimated);
        d.show();
    }

    private void askDelete(String question, Runnable delete) {
        Sheet ask = new Sheet(question);
        ask.button("キャンセル", ask::dismissAnimated);
        ask.button("削除", () -> {
            delete.run();
            for (Runnable r : refreshers) r.run();
            ask.dismissAnimated();
        });
        ask.show();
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

    // ---- input mode ----

    private void addModeSection() {
        addSectionHeader("入力方式");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(16), 0, dp(16), 0);
        boolean simple = Settings.simple(this);
        list.addView(row(Settings.MODE, true, !simple), lp);
        if (simple) {
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, -2);
            cl.setMargins(dp(16), dp(2), dp(16), 0);
            list.addView(row(Settings.COMBINED_ITEM, false, true), cl);
        }
        TextView note = new TextView(this);
        note.setText("シンプル：Gboardの変換を使います。文節の欄やスペースキーの割り当てなど、"
            + "ライブ変換用の設定は表示されません（設定した内容は残ります）");
        note.setTextColor(c.onSurfaceVariant);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        note.setPadding(dp(36), dp(8), dp(36), 0);
        list.addView(note);
    }

    /** The mode is chosen: the keyboard starts again in it (InputMode), and this screen closes. */
    private void setMode(String mode) {
        if (mode.equals(Settings.get(prefs, Settings.MODE))) return;
        prefs.edit().putString(Settings.INPUT_MODE, mode).commit();  // the process ends soon
        DataJobs.restart(this, "入力方式を切り替えました。キーボードを再起動します...");
    }

    // ---- data management section ----

    private void addDataSection(boolean simple) {
        addSectionHeader(simple ? "データ管理（辞書）" : "データ管理（辞書・AI モデル）");
        View mozcRow = dataRow("Mozkey 変換辞書（mozc.data）", true, simple, v -> {
            if (!DataJobs.busy(false)) showDataDialog(false);
        });
        mozcStatusView = (TextView) mozcRow.getTag();
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-1, -2);
        lp1.setMargins(dp(16), 0, dp(16), 0);
        list.addView(mozcRow, lp1);
        if (simple) {  // no model is used there
            refreshDataStatus();
            return;
        }

        View zenzRow = dataRow("Zenz AI 変換モデル（zenz.gguf）", false, true, v -> {
            if (!DataJobs.busy(true)) showDataDialog(true);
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
        if (mozcStatusView == null) return;
        boolean simple = Settings.simple(this);
        if (DataJobs.busy(false)) {
            setText(mozcStatusView, DataJobs.text(false));
        } else {
            File f = DataAssets.mozcFile(this);
            boolean rejected = DataAssets.rejected(f);
            if (f.isFile() && rejected) {
                setText(mozcStatusView, "入れた辞書では変換できなかったため、前の辞書に戻しました");
            } else if (f.isFile()) {
                String state = MozkeyBridge.isBound() || MozkeyBridge.isCombined() ? "有効"
                    : simple && !Settings.bool(this, Settings.COMBINED, true) ? "導入済み（複合辞書がオフの間は使いません）"
                    : "導入済み（キーボード再表示で有効）";
                String status = state + " ・ " + DataAssets.formatSize(f.length());
                if (f.length() != DataAssets.MOZC_EXPECTED_BYTES) {
                    status += "\n新しい辞書があります（タップして更新・約 46 MB）";
                }
                setText(mozcStatusView, status);
            } else if (DataAssets.hasAsset(this, DataAssets.MOZC_ASSET_PATH)) {
                setText(mozcStatusView, "APK 同梱辞書を使用中");
            } else {
                setText(mozcStatusView, (rejected ? "入れた辞書では変換できませんでした\n" : "")
                    + "未導入（タップして取得・約 46 MB）\n"
                    + (simple ? "未導入の間は、Gboardの候補だけが出ます" : "未導入時は Gboard 標準エンジンで動作します"));
            }
        }
        if (zenzStatusView == null) return;  // the rows are being made
        if (DataJobs.busy(true)) {
            setText(zenzStatusView, DataJobs.text(true));
        } else {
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
                if (offline()) {
                    Toast.makeText(this, "オフラインモードではダウンロードできません。"
                        + "「端末のファイルからインポート」で入れてください", Toast.LENGTH_LONG).show();
                    return;
                }
                DataJobs.download(this, isZenz, false);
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
                // What the engine reads, it goes on reading until its process ends.
                boolean inUse = isZenz ? MozkeyBridge.isZenzReady()
                    : MozkeyBridge.isBound() || MozkeyBridge.isCombined();
                DataAssets.deleteFile(target);
                refreshDataStatus();
                if (inUse) {
                    DataJobs.restart(this, title + " を削除しました。キーボードを再起動します...");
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
                    if (Settings.COMBINED.equals(item.key)) {  // read when the keyboard starts
                        prefs.edit().putBoolean(item.key, on).commit();
                        if (DataAssets.hasMozcData(this)) {
                            DataJobs.restart(this, "複合辞書を" + (on ? "オン" : "オフ") + "にしました。キーボードを再起動します...");
                        }
                        return;
                    }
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
            boolean on = item.dependsOn == null || Settings.on(prefs, item.dependsOn);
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
        if (item.summary != null && !item.summary.isEmpty()) d.note(item.summary);
        List<M3Mark> marks = new ArrayList<>();
        for (int i = 0; i < item.values.length; i++) {
            final int which = i;
            M3Mark radio = new M3Mark(this, c, false);
            radio.set(i == checked, false);
            marks.add(radio);
            d.option(item.labels[i], radio, () -> {
                for (int j = 0; j < marks.size(); j++) marks.get(j).set(j == which, true);
                if (item == Settings.MODE) setMode(item.values[which]);
                else prefs.edit().putString(item.key, item.values[which]).apply();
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
        final ScrollView scroll;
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
            scroll = new ScrollView(getContext());
            scroll.addView(options);
            // Its own height; what does not fit on the screen is taken from it (it scrolls), not
            // from the buttons under it.
            content.addView(scroll, new LinearLayout.LayoutParams(-1, -2, 1f));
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

        private TextView actionRow() {
            TextView t = new TextView(getContext());
            t.setTextColor(c.onSurface);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            t.setGravity(Gravity.CENTER_VERTICAL);
            t.setPadding(dp(24), dp(12), dp(24), dp(12));
            t.setMinHeight(dp(56));
            t.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), null, new ColorDrawable(Color.WHITE)));
            return t;
        }

        void actionOption(String label, Runnable onTap) {
            TextView t = actionRow();
            t.setText(label);
            t.setOnClickListener(v -> onTap.run());
            options.addView(t, new LinearLayout.LayoutParams(-1, -2));
        }

        /** As actionOption, for up to thousands: only the rows in sight are made. */
        void list(List<String> labels, java.util.function.IntConsumer onTap) {
            ListView l = new ListView(getContext());
            l.setDivider(null);
            l.setSelector(new ColorDrawable(Color.TRANSPARENT));
            l.setAdapter(new BaseAdapter() {
                @Override public int getCount() { return labels.size(); }
                @Override public Object getItem(int i) { return labels.get(i); }
                @Override public long getItemId(int i) { return i; }
                @Override public View getView(int i, View old, ViewGroup parent) {
                    TextView t = old != null ? (TextView) old : actionRow();
                    t.setText(labels.get(i));
                    t.setOnClickListener(v -> onTap.accept(i));
                    return t;
                }
            });
            int at = content.indexOfChild(scroll);
            content.removeView(scroll);
            content.addView(l, at, new LinearLayout.LayoutParams(-1, -2, 1f));
        }

        void note(String s) {
            TextView t = new TextView(getContext());
            t.setText(s);
            t.setTextColor(c.onSurfaceVariant);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            t.setPadding(dp(24), 0, dp(24), dp(8));
            options.addView(t);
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

        static int sys(Context ctx, String name, int fallback) {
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
