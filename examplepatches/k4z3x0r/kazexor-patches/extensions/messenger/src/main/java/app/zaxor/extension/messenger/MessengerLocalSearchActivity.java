package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Dedicated non-exported Activity for searching locally saved Messenger X0R messages.
 * Offloads disk reload & diacritic-insensitive search onto a daemon worker and respects API 35 insets.
 */
public final class MessengerLocalSearchActivity extends Activity {
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger searchSeq = new AtomicInteger(0);
    private ExecutorService searchWorker;
    private Runnable pendingSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MessengerSettings.init(this);
        searchWorker = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "ZaxorMessenger-LocalSearch");
            t.setDaemon(true);
            return t;
        });

        String initialQuery = getIntent() != null ? getIntent().getStringExtra("query") : "";
        if (initialQuery == null) initialQuery = "";
        final String threadKeyFilter = getIntent() != null ? getIntent().getStringExtra("thread_key") : null;

        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0A0F1E);
        final int p = Math.round(16 * getResources().getDisplayMetrics().density);
        root.setPadding(p, p, p, p);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bot = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 30) {
                top = Api30InsetsHelper.getTop(insets);
                bot = Api30InsetsHelper.getBottom(insets);
            }
            v.setPadding(p, p + top, p, p + bot);
            return insets;
        });

        TextView hdr = new TextView(this);
        hdr.setText(MessengerI18n.t("Tìm trong tin nhắn đã lưu cục bộ", "Search Saved Local Messages"));
        hdr.setTextColor(Color.WHITE);
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(hdr);

        final EditText queryEt = new EditText(this);
        queryEt.setText(initialQuery);
        queryEt.setHint(MessengerI18n.t("Nhập từ khóa tìm kiếm (không dấu vẫn khớp)...", "Enter search keywords..."));
        queryEt.setTextColor(Color.WHITE);
        queryEt.setHintTextColor(0xFFAAB4C4);
        queryEt.setSingleLine(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF141C2E);
        bg.setCornerRadius(Math.round(10 * getResources().getDisplayMetrics().density));
        queryEt.setBackground(bg);
        queryEt.setPadding(p, p / 2, p, p / 2);
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qlp.topMargin = p / 2;
        queryEt.setLayoutParams(qlp);
        root.addView(queryEt);

        ScrollView sv = new ScrollView(this);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = p / 2;
        sv.setLayoutParams(slp);

        final TextView body = new TextView(this);
        body.setTextColor(Color.WHITE);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        body.setTextIsSelectable(true);
        sv.addView(body);
        root.addView(sv);

        final Runnable dispatch = () -> {
            final int seq = searchSeq.incrementAndGet();
            final String q = queryEt.getText() != null ? queryEt.getText().toString() : "";
            final ExecutorService exec = searchWorker;
            if (exec == null || exec.isShutdown()) return;
            exec.execute(() -> {
                MessengerMessageLog.reloadIfModified();
                List<MessengerMessageLog.Entry> hits = MessengerMessageLog.snapshotNewestFirst(q);
                StringBuilder sb = new StringBuilder();
                int shown = 0;
                for (MessengerMessageLog.Entry e : hits) {
                    if (threadKeyFilter != null && !threadKeyFilter.isEmpty()
                            && (e.threadKey == null || !e.threadKey.contains(threadKeyFilter))) {
                        continue;
                    }
                    sb.append(MessengerMessageLog.formatEntry(e)).append("\n──────────────\n");
                    if (++shown >= 200) break;
                }
                final String rendered = shown == 0
                        ? MessengerI18n.t("Không tìm thấy tin nhắn nào khớp.", "No matching saved messages found.")
                        : sb.toString();
                mainHandler.post(() -> {
                    if (seq == searchSeq.get() && !isFinishing() && !isDestroyed()) {
                        body.setText(rendered);
                    }
                });
            });
        };

        queryEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (pendingSearch != null) mainHandler.removeCallbacks(pendingSearch);
                pendingSearch = dispatch;
                mainHandler.postDelayed(dispatch, 150L);
            }
        });
        dispatch.run();
        setContentView(root);
    }

    @Override
    protected void onDestroy() {
        if (pendingSearch != null) mainHandler.removeCallbacks(pendingSearch);
        searchSeq.incrementAndGet();
        if (searchWorker != null) {
            searchWorker.shutdownNow();
            searchWorker = null;
        }
        super.onDestroy();
    }

    @TargetApi(30)
    private static final class Api30InsetsHelper {
        static int getTop(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars()).top;
        }

        static int getBottom(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars()).bottom;
        }
    }
}
