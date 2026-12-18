package app.streamiocast.extension;

import static app.streamiocast.extension.CastUi.FAINT;
import static app.streamiocast.extension.CastUi.TEXT;
import static app.streamiocast.extension.CastUi.TEXT_DIM;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * The subtitle panel of the cast screen, in the style of the "Cast to" list: the subtitle's name,
 * then timing and size, each with − and + buttons, and Reset / Done.
 */
final class CastSubtitlesView extends LinearLayout {
    interface Listener {
        /** @param direction -1 for earlier, 1 for later */
        void onDelayStep(int direction);

        /** @param direction -1 for smaller, 1 for bigger */
        void onSizeStep(int direction);

        void onReset();

        void onDone();
    }

    private final TextView name;
    private final TextView delayValue;
    private final TextView delayNote;
    private final View delayMinus;
    private final View delayPlus;
    private final TextView sizeValue;

    CastSubtitlesView(Context context, Listener listener) {
        super(context);
        setOrientation(VERTICAL);
        CastUi.styleCard(this);
        setPadding(0, 0, 0, dp(14));

        TextView title = CastUi.text(context, 20, TEXT, true);
        title.setText("Subtitles");
        title.setPadding(dp(24), dp(22), dp(24), 0);
        addView(title);
        name = CastUi.text(context, 13, TEXT_DIM, false);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setPadding(dp(24), dp(2), dp(24), dp(10));
        addView(name);

        delayValue = CastUi.text(context, 16, TEXT, true);
        delayMinus = stepButton("−", "Earlier", v -> listener.onDelayStep(-1));
        delayPlus = stepButton("+", "Later", v -> listener.onDelayStep(1));
        addView(row("Timing", delayMinus, delayValue, delayPlus));
        delayNote = CastUi.text(context, 12, TEXT_DIM, false);
        delayNote.setPadding(dp(24), 0, dp(24), dp(6));
        addView(delayNote);

        sizeValue = CastUi.text(context, 16, TEXT, true);
        addView(row("Size", stepButton("−", "Smaller", v -> listener.onSizeStep(-1)), sizeValue,
                stepButton("+", "Bigger", v -> listener.onSizeStep(1))));

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setPadding(dp(12), dp(10), dp(12), 0);
        actions.addView(CastUi.textButton(context, "Reset", v -> listener.onReset()));
        actions.addView(new View(context), new LayoutParams(0, 1, 1));
        actions.addView(CastUi.textButton(context, "Done", v -> listener.onDone()));
        addView(actions);
    }

    /**
     * @param delayMs subtitle delay; positive shows them later
     * @param delayAvailable whether the receiver can change the timing while playing
     */
    void setValues(String subtitle, long delayMs, boolean delayAvailable, int sizePercent) {
        name.setText(TextUtils.isEmpty(subtitle) ? "From Stremio's player" : subtitle);
        delayValue.setText(String.format(Locale.ROOT, "%+.2f s", delayMs / 1000.0).replace("+0.00", "0.00"));
        delayMinus.setEnabled(delayAvailable);
        delayPlus.setEnabled(delayAvailable);
        delayMinus.setAlpha(delayAvailable ? 1f : 0.3f);
        delayPlus.setAlpha(delayAvailable ? 1f : 0.3f);
        delayValue.setAlpha(delayAvailable ? 1f : 0.5f);
        delayNote.setText(delayAvailable
                ? "− if the subtitles come too late, + if too early."
                : "Google's receiver cannot change the timing while playing. Set it in Stremio's player before casting.");
        sizeValue.setText(sizePercent + "%");
    }

    private View row(String label, View minus, TextView value, View plus) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(24), dp(6), dp(20), dp(6));
        TextView labelView = CastUi.text(getContext(), 16, TEXT, false);
        labelView.setText(label);
        row.addView(labelView, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.addView(minus, new LayoutParams(dp(44), dp(44)));
        value.setGravity(Gravity.CENTER);
        row.addView(value, new LayoutParams(dp(92), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(plus, new LayoutParams(dp(44), dp(44)));
        return row;
    }

    private View stepButton(String label, String description, OnClickListener click) {
        TextView view = CastUi.text(getContext(), 22, TEXT, true);
        view.setText(label);
        view.setGravity(Gravity.CENTER);
        view.setContentDescription(description);
        view.setIncludeFontPadding(false);
        view.setPadding(0, 0, 0, dp(2));
        view.setBackground(CastUi.ripple(CastUi.circle(FAINT), null));
        view.setOnClickListener(click);
        return view;
    }

    private int dp(int value) {
        return CastUi.dp(getContext(), value);
    }
}
