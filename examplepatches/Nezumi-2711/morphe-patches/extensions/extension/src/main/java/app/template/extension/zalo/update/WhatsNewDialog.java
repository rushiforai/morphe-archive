package app.template.extension.zalo.update;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiSettingsPage;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The What's new carousel: one page per {@link WhatsNew.Entry} (title, text, a {@link MockScreen} with
 * a {@link Spotlight}), and within a page one caption per step. Next/Back and a horizontal swipe walk
 * the steps, then the pages; "Try it" opens the feature's settings row; Skip, Done, Back and a tap
 * outside close it. With release notes, a last page lists them (Changelog sections, scrolling) with a
 * link to the GitHub release. Seen state is the caller's: {@link WhatsNewPrompt} marks entries before showing.
 */
final class WhatsNewDialog {
    private static final String TAG = "WhatsNew";
    private static final long SLIDE_MS = 200;

    private final Context context;
    private final List<WhatsNew.Entry> entries;
    /** Parsed release notes; empty for no notes page. */
    private final List<Changelog.Section> notes;
    private final String version;
    private final boolean dark;
    private final boolean vietnamese;
    private final Dialog dialog;
    private final FrameLayout pages;
    private final LinearLayout dots;
    private final TextView back;
    private final TextView tryIt;
    private final TextView next;
    private int entryIndex;
    private int stepIndex;
    /** Holds the step's screen: a {@link MockScreen} or a {@link CompareView}. */
    private FrameLayout stage;
    private MockScreen mock;
    /** What {@link #stage} shows now ({@code mock name} or {@code mock name + compare}), to rebuild only on change. */
    private String staged;
    private TextView caption;

    /** {@code notes}: release-notes markdown of {@code version}, or null for no notes page. */
    static void show(Context context, List<WhatsNew.Entry> entries, String notes, String version) {
        List<Changelog.Section> sections = notes == null ? new ArrayList<>() : Changelog.parse(notes);
        if (entries.isEmpty() && sections.isEmpty()) return;
        new WhatsNewDialog(context, entries, sections, version).open();
    }

    private WhatsNewDialog(Context context, List<WhatsNew.Entry> entries, List<Changelog.Section> notes,
            String version) {
        this.context = context;
        this.entries = entries;
        this.notes = notes;
        this.version = version;
        dark = ZaloUi.isDarkMode(context);
        vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(px(18), px(14), px(18), px(14));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(px(14));
        box.setBackground(background);

        LinearLayout top = new LinearLayout(context);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = label(vietnamese ? "Có gì mới" : "What's new", 13, ZaloUi.accentColor(dark));
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(heading, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView skip = link(vietnamese ? "Bỏ qua" : "Skip");
        skip.setOnClickListener(clicked -> dialog.dismiss());
        top.addView(skip, wrap());
        box.addView(top, matchWrap());

        pages = new FrameLayout(context);
        pages.setOnTouchListener(new Swipe());
        LinearLayout.LayoutParams pagesParams = matchWrap();
        pagesParams.topMargin = px(4);
        box.addView(pages, pagesParams);

        dots = new LinearLayout(context);
        dots.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dotsParams = matchWrap();
        dotsParams.topMargin = px(12);
        box.addView(dots, dotsParams);

        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        back = ZaloUi.button(context, vietnamese ? "Trước" : "Back", false, dark);
        back.setOnClickListener(clicked -> move(-1));
        actions.addView(back, wrap());
        actions.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1));
        tryIt = ZaloUi.button(context, vietnamese ? "Thử ngay" : "Try it", false, dark);
        tryIt.setOnClickListener(clicked -> tryIt());
        LinearLayout.LayoutParams tryParams = wrap();
        tryParams.rightMargin = px(8);
        actions.addView(tryIt, tryParams);
        next = ZaloUi.button(context, "", true, dark);
        next.setOnClickListener(clicked -> move(1));
        actions.addView(next, wrap());
        LinearLayout.LayoutParams actionsParams = matchWrap();
        actionsParams.topMargin = px(12);
        box.addView(actions, actionsParams);

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
            dialog.setOnShowListener(shown -> {
                int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - px(32), px(360));
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            });
        }
    }

    private void open() {
        render(0);
        dialog.show();
    }

    private int pageCount() {
        return entries.size() + (notes.isEmpty() ? 0 : 1);
    }

    /** The notes page comes after the entries. */
    private boolean isNotesPage(int page) {
        return page == entries.size();
    }

    private int stepCount(int page) {
        return isNotesPage(page) ? 1 : entries.get(page).steps.size();
    }

    /** One step forward ({@code 1}) or back ({@code -1}), crossing into the next or previous page. */
    private void move(int delta) {
        int step = stepIndex + delta;
        if (step >= 0 && step < stepCount(entryIndex)) {
            stepIndex = step;
            renderStep();
            return;
        }
        int target = entryIndex + delta;
        if (target >= pageCount()) {
            dialog.dismiss();
            return;
        }
        if (target < 0) return;
        entryIndex = target;
        stepIndex = delta > 0 ? 0 : stepCount(target) - 1;
        render(delta);
    }

    private void tryIt() {
        if (isNotesPage(entryIndex)) {
            UpdateDialog.openRelease(context, version);
            return;
        }
        String key = entries.get(entryIndex).settingsKey;
        dialog.dismiss();
        try {
            NezumiSettingsPage.open(context, key);
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CORE, TAG, "open " + key + " failed", failure);
        }
    }

    /** Builds the page of {@link #entryIndex}; {@code direction} is the slide-in side (0: none). */
    private void render(int direction) {
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        if (isNotesPage(entryIndex)) {
            renderNotes(page);
        } else {
            renderEntry(page, entries.get(entryIndex));
        }
        pages.removeAllViews();
        pages.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        if (direction != 0) {
            page.setAlpha(0f);
            page.setTranslationX(direction * px(48));
            page.animate().alpha(1f).translationX(0f).setDuration(SLIDE_MS).start();
        }
        renderDots();
        renderStep();
    }

    private void renderNotes(LinearLayout page) {
        TextView title = label((vietnamese ? "Thay đổi trong bản " : "Changes in ") + version, 18,
            ZaloUi.primaryText(context, dark));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        page.addView(title, matchWrap());
        LinearLayout.LayoutParams listParams = matchWrap();
        listParams.topMargin = px(10);
        // About the height of an entry page, so the dialog does not jump between pages.
        page.addView(UpdateDialog.changes(context, notes, px(MockScreen.HEIGHT_DP + 100), dark, vietnamese), listParams);
        stage = null;
        mock = null;
        staged = null;
        caption = null;
    }

    private void renderEntry(LinearLayout page, WhatsNew.Entry entry) {

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        Drawable icon = ZaloUi.icon(context, entry.icon, dark);
        if (icon != null) {
            ImageView image = new ImageView(context);
            image.setImageDrawable(icon);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(px(24), px(24));
            iconParams.rightMargin = px(10);
            titleRow.addView(image, iconParams);
        }
        TextView title = label(entry.title(vietnamese), 18, ZaloUi.primaryText(context, dark));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titleRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        page.addView(titleRow, matchWrap());

        TextView body = label(entry.body(vietnamese), 14, ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.topMargin = px(6);
        page.addView(body, bodyParams);

        stage = new FrameLayout(context);
        mock = null;
        staged = null;
        LinearLayout.LayoutParams stageParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            px(MockScreen.HEIGHT_DP));
        stageParams.topMargin = px(12);
        page.addView(stage, stageParams);

        caption = label("", 15, ZaloUi.primaryText(context, dark));
        // Read out when the step changes.
        caption.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        caption.setMinLines(2);
        LinearLayout.LayoutParams captionParams = matchWrap();
        captionParams.topMargin = px(10);
        page.addView(caption, captionParams);
    }

    private void renderStep() {
        boolean notesPage = isNotesPage(entryIndex);
        boolean lastStep = stepIndex == stepCount(entryIndex) - 1;
        boolean tryable;
        if (notesPage) {
            tryIt.setText(vietnamese ? "Xem trên GitHub" : "View on GitHub");
            tryable = true;
        } else {
            WhatsNew.Entry entry = entries.get(entryIndex);
            WhatsNew.Step step = entry.steps.get(stepIndex);
            stage(entry.mockOf(step), step.compare);
            if (mock != null) mock.spotlight.focus(mock.slot(step.slot));
            String counter = entry.steps.size() > 1 ? (stepIndex + 1) + "/" + entry.steps.size() + "  " : "";
            caption.setText(counter + step.caption(vietnamese));
            tryIt.setText(vietnamese ? "Thử ngay" : "Try it");
            tryable = lastStep && entry.settingsKey != null;
        }
        boolean first = entryIndex == 0 && stepIndex == 0;
        boolean last = entryIndex == pageCount() - 1 && lastStep;
        back.setVisibility(first ? View.INVISIBLE : View.VISIBLE);
        tryIt.setVisibility(tryable ? View.VISIBLE : View.GONE);
        next.setText(last ? (vietnamese ? "Xong" : "Done") : (vietnamese ? "Tiếp" : "Next"));
    }

    /** Puts {@code screen} on the stage (side by side when {@code compare}), unless it is there already. */
    private void stage(WhatsNew.Mock screen, boolean compare) {
        String key = screen.name() + (compare ? "+compare" : "");
        if (key.equals(staged)) return;
        staged = key;
        stage.removeAllViews();
        View view;
        if (compare) {
            mock = null;
            view = CompareView.withLegend(context, screen, dark, vietnamese);
        } else {
            mock = MockScreen.build(context, screen, dark, vietnamese);
            view = mock.root;
        }
        stage.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void renderDots() {
        dots.removeAllViews();
        int count = pageCount();
        if (count < 2) return;
        for (int i = 0; i < count; i++) {
            View dot = new View(context);
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(px(3));
            boolean current = i == entryIndex;
            shape.setColor(current ? ZaloUi.accentColor(dark) : ZaloUi.divider(context, dark));
            dot.setBackground(shape);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(px(current ? 16 : 6), px(6));
            params.leftMargin = px(3);
            params.rightMargin = px(3);
            dots.addView(dot, params);
        }
        dots.setContentDescription((entryIndex + 1) + " / " + count);
    }

    /** A horizontal fling over the page acts as Next (leftwards) or Back (rightwards). */
    private final class Swipe implements View.OnTouchListener {
        private float downX;
        private float downY;

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getX();
                    downY = event.getY();
                    return true;
                case MotionEvent.ACTION_UP:
                    float dx = event.getX() - downX;
                    float dy = event.getY() - downY;
                    if (Math.abs(dx) > px(48) && Math.abs(dx) > Math.abs(dy)) {
                        move(dx < 0 ? 1 : -1);
                    } else {
                        view.performClick();
                    }
                    return true;
                default:
                    return true;
            }
        }
    }

    private TextView link(String value) {
        TextView text = label(value, 14, ZaloUi.secondaryText(dark));
        text.setPadding(px(8), px(6), px(2), px(6));
        text.setClickable(true);
        text.setFocusable(true);
        return text;
    }

    private TextView label(String value, int sp, int color) {
        TextView text = ZaloUi.text(context, value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setTextColor(color);
        return text;
    }

    private static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int px(float dp) {
        return ZaloUi.px(context, dp);
    }
}
