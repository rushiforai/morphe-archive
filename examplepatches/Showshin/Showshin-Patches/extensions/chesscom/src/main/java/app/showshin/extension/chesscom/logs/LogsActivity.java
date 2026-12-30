package app.showshin.extension.chesscom.logs;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.showshin.extension.chesscom.UiKit;
import app.showshin.extension.chesscom.settings.Strings;
import app.showshin.extension.chesscom.theme.Accent;

/** The log screen in the Chess Studio design language: Copy, Share, and Refresh. */
public final class LogsActivity extends Activity {
    private TextView text;
    private String shown = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(UiKit.bg());
        getWindow().setNavigationBarColor(UiKit.bg());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(UiKit.bg());

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(12), dp(14), dp(10));
        header.addView(UiKit.backButton(this, this::finish));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = UiKit.text(this, Strings.t("App logs"), 16.5f, UiKit.TEXT);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titles.addView(title);
        TextView subtitle = UiKit.text(this, Strings.t("Kept locally on this phone."), 12, UiKit.MUTED);
        subtitle.setPadding(0, dp(1), 0, 0);
        titles.addView(subtitle);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.setMarginStart(dp(12));
        header.addView(titles, tp);
        root.addView(header);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(4), dp(14), dp(14));

        LinearLayout box = UiKit.card(this);
        box.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        boxParams.bottomMargin = dp(12);
        box.setLayoutParams(boxParams);

        ScrollView vertical = new ScrollView(this);
        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        text = new TextView(this);
        text.setTextColor(0xFFC9D5C4);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        text.setTypeface(Typeface.MONOSPACE);
        text.setHorizontallyScrolling(true);
        text.setMovementMethod(new ScrollingMovementMethod());
        horizontal.addView(text);
        vertical.addView(horizontal);
        box.addView(vertical);
        body.addView(box);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);

        TextView copy = UiKit.secondaryButton(this, Strings.t("Copy"));
        LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        copyParams.setMarginEnd(dp(8));
        copy.setOnClickListener(view -> {
            copy(shown);
            Toast.makeText(this, Strings.t("Copied"), Toast.LENGTH_SHORT).show();
        });
        buttons.addView(copy, copyParams);

        TextView share = UiKit.cta(this, Strings.t("Share"), Accent.current());
        LinearLayout.LayoutParams shareParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        shareParams.setMarginEnd(dp(8));
        share.setOnClickListener(view -> share(shown));
        buttons.addView(share, shareParams);

        TextView refresh = UiKit.secondaryButton(this, Strings.t("Refresh"));
        refresh.setOnClickListener(view -> load());
        buttons.addView(refresh, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        body.addView(buttons);
        root.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int top, bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                top = bars.top;
                bottom = bars.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            header.setPadding(dp(14), top + dp(10), dp(14), dp(10));
            body.setPadding(dp(14), dp(4), dp(14), bottom + dp(14));
            return insets;
        });

        setContentView(root);
        load();
    }

    private void load() {
        text.setText(Strings.t("Reading..."));
        new Thread(() -> {
            String read = AppLog.text();
            runOnUiThread(() -> {
                if (isFinishing()) return;
                shown = read;
                text.setText(read);
            });
        }, "morphe-logs-read").start();
    }

    private void copy(String value) {
        ClipboardManager manager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (manager != null) manager.setPrimaryClip(ClipData.newPlainText("Chess.com logs", value));
    }

    private void share(String value) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "Chess.com logs");
        send.putExtra(Intent.EXTRA_TEXT, value);
        startActivity(Intent.createChooser(send, Strings.t("Share the log")));
    }

    private int dp(int value) {
        return UiKit.dp(this, value);
    }
}
