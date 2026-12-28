package app.aqua.extension.zalo.backup;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import java.util.regex.Pattern;

import app.aqua.extension.zalo.shared.ZaloEnv;

/** Decorate only Zalo's pending-photo label. Zalo still owns the queue and the card action. */
public final class DriveBackupCard {
    private static final Pattern PENDING = Pattern.compile(
        "(?iu)^[0-9][0-9.,\\s\\u00a0]*[\\s\\u00a0]+(?:ảnh chưa (?:được )?sao lưu|photos? (?:not (?:yet )?backed up|pending backup))\\.?$");

    private DriveBackupCard() {}

    static boolean pending(CharSequence text) {
        return text != null && text.length() <= 96 && PENDING.matcher(text).matches();
    }

    public static void bind(Object receiver) {
        if (!(receiver instanceof TextView) || receiver instanceof EditText) return;
        TextView label = (TextView) receiver;
        try {
            if (!label.isClickable() && !label.hasOnClickListeners() && pending(label.getText())) {
                label.post(() -> decorate(label));
            }
        } catch (RuntimeException ignored) {
            // Optional diagnostics must not interrupt native data binding.
        }
    }

    // A wrap-content label only reports the width of the count before we add the link.
    // Limit expansion to free space in the row, stopping before any neighboring control.
    private static int availableWidth(TextView label) {
        int width = label.getWidth();
        ViewGroup.LayoutParams params = label.getLayoutParams();
        if (params != null && params.width == ViewGroup.LayoutParams.WRAP_CONTENT
                && label.getParent() instanceof ViewGroup && label.getLayoutDirection() == View.LAYOUT_DIRECTION_LTR) {
            ViewGroup row = (ViewGroup) label.getParent();
            int right = row.getWidth() - row.getPaddingRight();
            for (int i = 0; i < row.getChildCount(); i++) {
                View other = row.getChildAt(i);
                if (other == label || other.getVisibility() == View.GONE
                        || other.getBottom() <= label.getTop() || other.getTop() >= label.getBottom()) continue;
                if (other.getLeft() >= label.getRight()) right = Math.min(right, other.getLeft());
            }
            if (params instanceof ViewGroup.MarginLayoutParams) {
                right -= ((ViewGroup.MarginLayoutParams) params).rightMargin;
            }
            width = Math.max(width, Math.min(label.getMaxWidth(), right - label.getLeft()));
        }
        return width - label.getCompoundPaddingLeft() - label.getCompoundPaddingRight();
    }

    private static void decorate(TextView label) {
        try {
            CharSequence original = label.getText();
            if (label.isClickable() || label.hasOnClickListeners() || !pending(original)) return;
            if (label.getWidth() == 0) {
                label.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override public void onLayoutChange(View v, int l, int t, int r, int b,
                                                         int oldL, int oldT, int oldR, int oldB) {
                        v.removeOnLayoutChangeListener(this);
                        bind(v);
                    }
                });
                return;
            }
            Activity activity = ZaloEnv.activityOf(label.getContext());
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            String summary = original.toString();
            boolean vi = summary.contains("ảnh");
            SpannableStringBuilder line = new SpannableStringBuilder(original);
            line.append("  ·  ");
            int start = line.length();
            if (DriveTransfer.available()) line.append(vi ? "Sao lưu" : "Backup");
            else line.append(vi ? "Kiểm tra" : "Check");
            line.setSpan(new StyleSpan(Typeface.BOLD), start, line.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            line.setSpan(new UnderlineSpan(), start, line.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            // Keep the full count visible even when the native row is narrow.
            int width = availableWidth(label);
            if (width > 0 && label.getPaint().measureText(line.toString()) * 1.05f <= width) {
                label.setText(line);
            }
            label.setOnClickListener(v -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    DriveConnection.show(activity, vi, summary, label);
                }
            });
            // The same view can later display a different count, progress or a completed backup.
            label.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    label.removeTextChangedListener(this);
                    label.setOnClickListener(null);
                    label.setClickable(false);
                    bind(label);
                }
            });
        } catch (RuntimeException ignored) {
            // Leave Zalo's title and chevron untouched on incompatible layouts.
        }
    }
}
