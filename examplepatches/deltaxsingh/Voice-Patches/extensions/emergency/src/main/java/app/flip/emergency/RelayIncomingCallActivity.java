package app.flip.emergency;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * Lightweight full-screen lockscreen incoming-call UI used when the Stock Voice fallback triggers.
 * Pure programmatic UI (no XML resources) so it merges cleanly into Patched Voice.
 */
public class RelayIncomingCallActivity extends Activity {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile WeakReference<RelayIncomingCallActivity> activeRef;

    private long callToken;
    private boolean isTest;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private View declineButton;
    private View answerButton;
    private boolean actionDispatched;

    public static void dismissIfActive() {
        MAIN.post(() -> {
            WeakReference<RelayIncomingCallActivity> ref = activeRef;
            if (ref == null) return;
            RelayIncomingCallActivity act = ref.get();
            if (act != null && !act.isFinishing()) {
                act.finish();
            }
            activeRef = null;
        });
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activeRef = new WeakReference<>(this);

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }
        Window w = getWindow();
        if (w != null) {
            int flags = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
            if (Build.VERSION.SDK_INT < 27) {
                flags |= WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                        | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON;
            }
            w.addFlags(flags);
            if (Build.VERSION.SDK_INT >= 21 && Build.VERSION.SDK_INT < 35) {
                w.setStatusBarColor(0xFF0E141B);
                w.setNavigationBarColor(0xFF0E141B);
            }
        }

        setContentView(buildUi());
        applyIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        applyIntent(intent);
    }

    @Override
    protected void onDestroy() {
        WeakReference<RelayIncomingCallActivity> ref = activeRef;
        if (ref != null && ref.get() == this) {
            activeRef = null;
        }
        super.onDestroy();
    }

    private void applyIntent(Intent intent) {
        if (intent == null) return;
        callToken = intent.getLongExtra(StockVoiceRelay.EXTRA_CALL_TOKEN, 0L);
        isTest = intent.getBooleanExtra(StockVoiceRelay.EXTRA_IS_TEST, false);
        actionDispatched = false;
        if (declineButton != null) {
            declineButton.setEnabled(true);
            declineButton.setAlpha(1f);
        }
        if (answerButton != null) {
            answerButton.setEnabled(true);
            answerButton.setAlpha(1f);
        }
        String title = intent.getStringExtra(StockVoiceRelay.EXTRA_CALLER_TITLE);
        String text = intent.getStringExtra(StockVoiceRelay.EXTRA_CALLER_TEXT);
        if (tvTitle != null) {
            tvTitle.setText(title == null || title.isEmpty() ? "Incoming Voice call" : title);
        }
        if (tvSubtitle != null) {
            tvSubtitle.setText(text == null || text.isEmpty() ? "Relayed from Google Voice" : text);
        }
    }

    private View buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFF0E141B);
        root.setPadding(dp(24), dp(80), dp(24), dp(64));

        TextView badge = new TextView(this);
        badge.setText("GOOGLE VOICE RELAY");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        badge.setTextColor(0xFF8AB4F8);
        badge.setLetterSpacing(0.12f);
        root.addView(badge);

        tvTitle = new TextView(this);
        tvTitle.setText("Incoming Voice call");
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(0xFFFFFFFF);
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, dp(24), 0, dp(10));
        root.addView(tvTitle);

        tvSubtitle = new TextView(this);
        tvSubtitle.setText("Relayed from Google Voice");
        tvSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        tvSubtitle.setTextColor(0xFFB0BAC5);
        tvSubtitle.setGravity(Gravity.CENTER);
        root.addView(tvSubtitle);

        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(spacer);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER);

        declineButton = buildCallButton("Decline", 0xFFD93025, v -> {
            if (actionDispatched) return;
            actionDispatched = true;
            setButtonsEnabled(false);
            if (tvSubtitle != null) tvSubtitle.setText("Declining...");
            StockVoiceRelay.handleRelayDeclineFromActivity(
                    this, callToken, isTest, () -> MAIN.postDelayed(() -> {
                        if (!isFinishing()) finish();
                    }, 200L));
        });
        answerButton = buildCallButton("Answer", 0xFF1E8E3E, v -> {
            if (actionDispatched) return;
            actionDispatched = true;
            setButtonsEnabled(false);
            if (tvSubtitle != null) tvSubtitle.setText("Answering...");
            StockVoiceRelay.handleRelayAnswerFromActivity(
                    this, callToken, isTest, () -> MAIN.postDelayed(() -> {
                        if (!isFinishing()) finish();
                    }, 350L));
        });

        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.rightMargin = dp(56);
        declineButton.setLayoutParams(dlp);

        buttons.addView(declineButton);
        buttons.addView(answerButton);
        root.addView(buttons);

        return root;
    }

    private void setButtonsEnabled(boolean enabled) {
        float alpha = enabled ? 1f : 0.5f;
        if (declineButton != null) {
            declineButton.setEnabled(enabled);
            declineButton.setAlpha(alpha);
        }
        if (answerButton != null) {
            answerButton.setEnabled(enabled);
            answerButton.setAlpha(alpha);
        }
    }

    private View buildCallButton(String label, int circleColor, View.OnClickListener onClick) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setOnClickListener(onClick);

        TextView circle = new TextView(this);
        circle.setText(label.equals("Answer") ? "\u2713" : "\u2715");
        circle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30f);
        circle.setTextColor(0xFFFFFFFF);
        circle.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(circleColor);
        circle.setBackground(bg);
        circle.setLayoutParams(new LinearLayout.LayoutParams(dp(76), dp(76)));
        col.addView(circle);

        TextView txt = new TextView(this);
        txt.setText(label);
        txt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        txt.setTextColor(0xFFE8EAED);
        txt.setPadding(0, dp(10), 0, 0);
        col.addView(txt);

        return col;
    }

    private int dp(int value) {
        return PatchSettings.dp(this, value);
    }
}
