/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.update;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.Browser;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/** The "New patch version" dialog: versions, channel chip, coloured changelog and the three actions. */
final class UpdateDialog {
    private UpdateDialog() { }

    private static final String TAG = "UpdateDialog";

    /** Shows the dialog for {@code release} over {@code activity}; never throws. */
    static void show(Activity activity, String installed, UpdateChecker.Release release) {
        try {
            build(activity, installed, release).show();
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CORE, TAG, "update dialog failed", failure);
        }
    }

    private static Dialog build(Activity context, String installed, UpdateChecker.Release release) {
        boolean dark = ZaloUi.isDarkMode(context);
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 22), ZaloUi.px(context, 20), ZaloUi.px(context, 16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(ZaloUi.px(context, 12));
        box.setBackground(background);

        // Title + channel chip.
        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = ZaloUi.text(context, "Có bản cập nhật mới\nNew patch version", dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        titleRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        int chipBackground = release.preview ? (dark ? 0xFF3A2A14 : 0xFFFFF1DC) : (dark ? 0xFF12253F : 0xFFE8F1FF);
        int chipText = release.preview ? (dark ? 0xFFF0A24A : 0xFF9A4F00) : ZaloUi.accentColor(dark);
        String chipLabel = release.preview
            ? (vietnamese ? "Thử nghiệm" : "Preview")
            : (vietnamese ? "Ổn định" : "Stable");
        TextView chip = chip(context, chipLabel, chipBackground, chipText, null, dark);
        LinearLayout.LayoutParams chipParams = wrap();
        chipParams.leftMargin = ZaloUi.px(context, 8);
        titleRow.addView(chip, chipParams);
        box.addView(titleRow, matchWrap());

        TextView versions = ZaloUi.text(context, (vietnamese ? "Bạn đang dùng " : "You are on ")
            + installed + " → " + release.version, dark);
        versions.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        versions.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams versionsParams = matchWrap();
        versionsParams.topMargin = ZaloUi.px(context, 6);
        box.addView(versions, versionsParams);

        // Changelog.
        List<Changelog.Section> sections = Changelog.parse(release.notes);
        if (!sections.isEmpty()) {
            int maxHeight = Math.round(context.getResources().getDisplayMetrics().heightPixels * 0.4f);
            ScrollView scroll = new CappedScrollView(context, maxHeight);
            scroll.setVerticalScrollBarEnabled(true);
            LinearLayout changes = new LinearLayout(context);
            changes.setOrientation(LinearLayout.VERTICAL);
            // Vietnamese block first, English second, whatever the phone language.
            addLanguage(changes, context, Changelog.VIETNAMESE, dark);
            boolean translated = false;
            for (Changelog.Section section : sections) {
                if (!Changelog.VIETNAMESE.equals(section.heading)) continue;
                for (Changelog.Item item : section.items) {
                    changes.addView(itemRow(context, item, colorOf(section.kind, dark), dark), matchWrap());
                    translated = true;
                }
            }
            if (!translated) {
                changes.addView(ZaloUi.text(context, "Bản này chưa có ghi chú tiếng Việt, xem phần English bên dưới.",
                    dark), matchWrap());
            }
            addLanguage(changes, context, "English", dark);
            boolean first = true;
            for (Changelog.Section section : sections) {
                if (Changelog.VIETNAMESE.equals(section.heading)) continue;
                addSection(changes, context, section, first, dark, false);
                first = false;
            }
            scroll.addView(changes, matchWrap());
            LinearLayout.LayoutParams scrollParams = matchWrap();
            scrollParams.topMargin = ZaloUi.px(context, 10);
            box.addView(scroll, scrollParams);
        }

        // Actions: View release on top, then Skip (text, left) and Later (secondary, right).
        TextView view = ZaloUi.button(context, vietnamese ? "Xem bản phát hành" : "View release", true, dark);
        LinearLayout.LayoutParams viewParams = matchWrap();
        viewParams.topMargin = ZaloUi.px(context, 18);
        box.addView(view, viewParams);
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView skip = ZaloUi.text(context, vietnamese ? "Bỏ qua bản này" : "Skip this version", dark);
        skip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        skip.setTextColor(ZaloUi.accentColor(dark));
        skip.setSingleLine(true);
        skip.setPadding(ZaloUi.px(context, 4), ZaloUi.px(context, 9), ZaloUi.px(context, 4), ZaloUi.px(context, 9));
        skip.setClickable(true);
        actions.addView(skip, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView later = ZaloUi.button(context, vietnamese ? "Để sau" : "Later", false, dark);
        actions.addView(later, wrap());
        LinearLayout.LayoutParams actionsParams = matchWrap();
        actionsParams.topMargin = ZaloUi.px(context, 8);
        box.addView(actions, actionsParams);

        view.setOnClickListener(clicked -> {
            dialog.dismiss();
            openRelease(context, release.version);
        });
        skip.setOnClickListener(clicked -> {
            dialog.dismiss();
            try {
                UpdateChecker.skip(context, release.version);
                UpdateChecker.toast(context, vietnamese ? "Sẽ không nhắc lại bản " + release.version
                    : "Won't remind you again about " + release.version);
            } catch (RuntimeException failure) {
                ZaxorLog.e(Patch.CORE, TAG, "skip failed", failure);
            }
        });
        later.setOnClickListener(clicked -> dialog.dismiss());

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
            dialog.setOnShowListener(shown -> {
                int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(context, 48),
                    ZaloUi.px(context, 340));
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            });
        }
        return dialog;
    }

    private static void openRelease(Context context, String version) {
        Browser.open(context, UpdateChecker.releaseUrl(version), Patch.CORE);
    }

    // ==================== changelog ====================

    private static final int[] FEAT = { 0xFF1A8F4E, 0xFF5CC98A };
    private static final int[] FIX = { 0xFFD23B35, 0xFFFF7B72 };
    private static final int[] PERF = { 0xFF7A4ED8, 0xFFB69CFF };
    private static final int[] APP = { 0xFF0A8389, 0xFF4FD1D9 };
    private static final int[] WARN = { 0xFFB4610A, 0xFFF0A24A };
    private static final int[] OTHER = { 0xFF5F6B7A, 0xFFA3A9B1 };

    private static int colorOf(Changelog.Kind kind, boolean dark) {
        int[] pair;
        switch (kind) {
            case FEAT: pair = FEAT; break;
            case FIX: pair = FIX; break;
            case PERF: pair = PERF; break;
            case APP: pair = APP; break;
            case WARN: pair = WARN; break;
            default: pair = OTHER; break;
        }
        return pair[dark ? 1 : 0];
    }

    private static String labelOf(Changelog.Section section, boolean vietnamese) {
        switch (section.kind) {
            case FEAT: return vietnamese ? "Tính năng mới" : "New features";
            case FIX: return vietnamese ? "Sửa lỗi" : "Bug fixes";
            case PERF: return vietnamese ? "Cải thiện" : "Improvements";
            case APP: return vietnamese ? "Hỗ trợ bản Zalo mới" : "New app support";
            case WARN: return vietnamese ? "Lưu ý" : "Heads up";
            default: return section.heading;
        }
    }

    private static void addLanguage(LinearLayout parent, Context context, String name, boolean dark) {
        TextView header = ZaloUi.text(context, name, dark);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        header.setTypeface(Typeface.create(header.getTypeface(), Typeface.BOLD));
        header.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = ZaloUi.px(context, 8);
        params.bottomMargin = ZaloUi.px(context, 4);
        parent.addView(header, params);
    }

    private static void addSection(LinearLayout parent, Context context, Changelog.Section section, boolean first,
            boolean dark, boolean vietnamese) {
        int color = colorOf(section.kind, dark);
        String label = labelOf(section, vietnamese);
        if (!label.isEmpty()) {
            LinearLayout header = new LinearLayout(context);
            header.setGravity(Gravity.CENTER_VERTICAL);
            int chipBackground = (color & 0x00FFFFFF) | 0x26000000;
            header.addView(chip(context, label, chipBackground, color, new KindIcon(section.kind, color), dark), wrap());
            TextView count = ZaloUi.text(context, String.valueOf(section.items.size()), dark);
            count.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            count.setTextColor(ZaloUi.secondaryText(dark));
            LinearLayout.LayoutParams countParams = wrap();
            countParams.leftMargin = ZaloUi.px(context, 8);
            header.addView(count, countParams);
            LinearLayout.LayoutParams headerParams = matchWrap();
            headerParams.topMargin = ZaloUi.px(context, first ? 2 : 12);
            headerParams.bottomMargin = ZaloUi.px(context, 4);
            parent.addView(header, headerParams);
        }
        for (Changelog.Item item : section.items) {
            parent.addView(itemRow(context, item, color, dark), matchWrap());
        }
    }

    private static View itemRow(Context context, Changelog.Item item, int color, boolean dark) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(ZaloUi.px(context, 4), ZaloUi.px(context, 3), 0, ZaloUi.px(context, 3));
        View dot = new View(context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        dot.setBackground(circle);
        int size = ZaloUi.px(context, 6);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(size, size);
        dotParams.topMargin = ZaloUi.px(context, 8);
        dotParams.rightMargin = ZaloUi.px(context, 10);
        row.addView(dot, dotParams);
        SpannableStringBuilder text = new SpannableStringBuilder();
        if (item.scope != null) {
            text.append(item.scope).append(':');
            text.setSpan(new StyleSpan(Typeface.BOLD), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (!item.text.isEmpty()) text.append(' ');
        }
        text.append(item.text);
        TextView body = ZaloUi.text(context, "", dark);
        body.setText(text);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setGravity(Gravity.START | Gravity.TOP);
        body.setLineSpacing(0f, 1.15f);
        row.addView(body, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return row;
    }

    /** A small rounded chip: optional leading icon, text in {@code textColor} over {@code fill}. */
    private static TextView chip(Context context, String value, int fill, int textColor, Drawable icon, boolean dark) {
        TextView chip = ZaloUi.text(context, value, dark);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTextColor(textColor);
        chip.setTypeface(Typeface.create(chip.getTypeface(), Typeface.BOLD));
        chip.setSingleLine(true);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(ZaloUi.px(context, icon == null ? 10 : 8), ZaloUi.px(context, 3),
            ZaloUi.px(context, 10), ZaloUi.px(context, 3));
        GradientDrawable background = new GradientDrawable();
        background.setColor(fill);
        background.setCornerRadius(ZaloUi.px(context, 12));
        chip.setBackground(background);
        if (icon != null) {
            int size = ZaloUi.px(context, 14);
            icon.setBounds(0, 0, size, size);
            chip.setCompoundDrawables(icon, null, null, null);
            chip.setCompoundDrawablePadding(ZaloUi.px(context, 5));
        }
        return chip;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** A ScrollView that grows with its content up to {@code maxHeight}. */
    private static final class CappedScrollView extends ScrollView {
        private final int maxHeight;

        CappedScrollView(Context context, int maxHeight) {
            super(context);
            this.maxHeight = maxHeight;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int limit = maxHeight;
            if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED) {
                limit = Math.min(limit, MeasureSpec.getSize(heightMeasureSpec));
            }
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST));
        }
    }

    /**
     * Section icons drawn on a 24-unit grid: sparkle (features), wrench (fixes), bolt (improvements),
     * warning triangle (heads up), dot (anything else). Drawn rather than taken from Zalo's icon set,
     * which has no wrench or sparkle.
     */
    private static final class KindIcon extends Drawable {
        private final Changelog.Kind kind;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF arc = new RectF(7, 2, 17, 12);

        KindIcon(Changelog.Kind kind, int color) {
            this.kind = kind;
            fill.setColor(color);
            fill.setStyle(Paint.Style.FILL);
            stroke.setColor(color);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setStrokeWidth(2.4f);
        }

        @Override
        public void draw(Canvas canvas) {
            int save = canvas.save();
            float scale = Math.min(getBounds().width(), getBounds().height()) / 24f;
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(scale, scale);
            path.reset();
            switch (kind) {
                case FEAT:
                    path.moveTo(12, 1.5f);
                    path.quadTo(13.2f, 10.8f, 22.5f, 12);
                    path.quadTo(13.2f, 13.2f, 12, 22.5f);
                    path.quadTo(10.8f, 13.2f, 1.5f, 12);
                    path.quadTo(10.8f, 10.8f, 12, 1.5f);
                    path.close();
                    canvas.drawPath(path, fill);
                    break;
                case FIX:
                    canvas.rotate(45, 12, 12);
                    canvas.drawLine(12, 11, 12, 22, strokeWidth(3.2f));
                    canvas.drawArc(arc, -60, 300, false, strokeWidth(2.6f));
                    break;
                case PERF:
                    path.moveTo(13.5f, 1.5f);
                    path.lineTo(4, 13.5f);
                    path.lineTo(11, 13.5f);
                    path.lineTo(10, 22.5f);
                    path.lineTo(20, 10);
                    path.lineTo(13, 10);
                    path.close();
                    canvas.drawPath(path, fill);
                    break;
                case APP:
                    // Phone outline with a speaker slot and a home dot.
                    canvas.drawRoundRect(6, 2, 18, 22, 2.6f, 2.6f, strokeWidth(2.2f));
                    canvas.drawLine(10.5f, 5, 13.5f, 5, strokeWidth(1.8f));
                    canvas.drawCircle(12, 18.3f, 1.3f, fill);
                    break;
                case WARN:
                    path.moveTo(12, 3);
                    path.lineTo(22, 20.5f);
                    path.lineTo(2, 20.5f);
                    path.close();
                    canvas.drawPath(path, strokeWidth(2.2f));
                    canvas.drawLine(12, 9.5f, 12, 14, strokeWidth(2.4f));
                    canvas.drawCircle(12, 17.3f, 1.4f, fill);
                    break;
                default:
                    canvas.drawCircle(12, 12, 5, fill);
                    break;
            }
            canvas.restoreToCount(save);
        }

        private Paint strokeWidth(float width) {
            stroke.setStrokeWidth(width);
            return stroke;
        }

        @Override
        public void setAlpha(int alpha) {
            fill.setAlpha(alpha);
            stroke.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            fill.setColorFilter(filter);
            stroke.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public int getIntrinsicWidth() {
            return -1;
        }

        @Override
        public int getIntrinsicHeight() {
            return -1;
        }
    }
}
