package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import dev.jason.gboardpatches.extension.settings.GboardInteractiveCardsUi;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

final class GboardTopRowUi {
    interface CardsRenderer {
        void render(Context context, LinearLayout cardsContainer, TextView countLabel, String selectedCategory, String query);
    }

    private GboardTopRowUi() {}

    static int dp(Context c, int v) { return GboardInteractiveCardsUi.dp(c, v); }

    static boolean isNight(Context c) {
        return c != null && c.getResources() != null
                && (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static Drawable ripplePill(int fill, int stroke, int sw, int rad, int ripple) {
        return GboardInteractiveCardsUi.rippleBox(fill, stroke, sw, rad, ripple);
    }

    static Drawable roundedBox(int fill, int stroke, int sw, int rad) {
        return GboardInteractiveCardsUi.roundedBox(fill, stroke, sw, rad);
    }

    static LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    static LinearLayout.LayoutParams lp(int w, int h, float weight) { return new LinearLayout.LayoutParams(w, h, weight); }

    static LinearLayout.LayoutParams lpTop(int w, int h, int topPx) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.topMargin = topPx;
        return p;
    }

    static ScrollView wrapInScroll(Context c, View content) {
        ScrollView sv = new ScrollView(c);
        sv.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    static TextView buildFilterChip(Context c, String label, boolean active, int padHDp, int padVDp, float textSp) {
        boolean night = isNight(c);
        int bg = active ? (night ? 0xFF435174 : 0xFFB6CCFE) : (night ? 0xFF2A2E34 : 0xFFE3E7EE);
        int stroke = active ? Color.TRANSPARENT : (night ? 0x1FE2E2E6 : 0x1F44474E);
        int textColor = active ? (night ? 0xFFD6E2FF : 0xFF132A56) : (night ? 0xFFC4C6D0 : 0xFF44474E);
        int ripple = night ? 0x26A8C7FA : 0x170B57D0;
        TextView chip = new TextView(c);
        chip.setText(label);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSp);
        chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        chip.setSingleLine(true);
        chip.setGravity(Gravity.CENTER);
        chip.setTextColor(textColor);
        chip.setPadding(dp(c, padHDp), dp(c, padVDp), dp(c, padHDp), dp(c, padVDp));
        chip.setBackground(ripplePill(bg, stroke, active ? 0 : dp(c, 1), dp(c, 999), ripple));
        return chip;
    }

    static HorizontalScrollView createChipBarScroll(Context c, int topPadDp, int bottomPadDp) {
        HorizontalScrollView s = new HorizontalScrollView(c);
        s.setHorizontalScrollBarEnabled(false);
        s.setHorizontalFadingEdgeEnabled(true);
        s.setFadingEdgeLength(dp(c, 16));
        s.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        s.setClipToPadding(true);
        s.setClipChildren(true);
        s.setPadding(0, dp(c, topPadDp), 0, dp(c, bottomPadDp));
        return s;
    }

    static void addCardHeader(Context c, LinearLayout card, String title, Typeface tf, float sp, int color,
            boolean selectable, String badgeText, boolean monoBadge, GboardInteractiveCardsUi.Palette pal) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView tv = textView(c, title, sp, color, tf, 0f);
        if (selectable) tv.setTextIsSelectable(true);
        row.addView(tv, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView badge = GboardInteractiveCardsUi.buildBadge(c, badgeText, pal.accentContainer, pal.onAccentContainer, monoBadge);
        LinearLayout.LayoutParams bp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.setMarginStart(dp(c, 8));
        row.addView(badge, bp);
        card.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    static TextView textView(Context c, String text, float sp, int color, Typeface tf, float lineMult) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (tf != null) tv.setTypeface(tf);
        if (lineMult > 0f) tv.setLineSpacing(0f, lineMult);
        return tv;
    }

    static TextView buildEditorLockButton(Context c) {
        TextView btn = new TextView(c);
        btn.setTextSize(13f);
        btn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        btn.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 8));
        btn.setClickable(true);
        btn.setFocusable(false);
        btn.setFocusableInTouchMode(false);
        return btn;
    }

    static void requestSoftInput(EditText input, boolean moveCursorToEnd) {
        if (input == null) return;
        input.requestFocusFromTouch();
        input.requestFocus();
        input.post(() -> {
            input.requestFocusFromTouch();
            input.requestFocus();
            InputMethodManager imm = (InputMethodManager) input.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) { imm.restartInput(input); imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT); }
            if (moveCursorToEnd && input.getText() != null) input.setSelection(input.getText().length());
        });
    }

    static void hideSoftInput(EditText input) {
        if (input == null) return;
        InputMethodManager imm = (InputMethodManager) input.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
    }

    static GboardPatchesSettingsContract.Screen buildFullBleedScreen(String title, String badge, String summary, View view) {
        return new GboardPatchesSettingsContract.Screen(title, badge, title, summary, Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(null, null,
                        GboardPatchesSettingsContract.SectionStyle.FULL_BLEED,
                        Collections.singletonList(new GboardPatchesSettingsContract.CustomViewRow(h -> view)))),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    static View buildInteractiveFilterView(Context c, String searchHint, String initialCategory,
            List<GboardInteractiveCardsUi.FilterTab> tabs, CardsRenderer renderer) {
        GboardInteractiveCardsUi.Palette pal = GboardInteractiveCardsUi.Palette.from(c);
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        String[] selCat = { initialCategory }, query = { "" };
        Runnable[] render = new Runnable[1];

        root.addView(GboardInteractiveCardsUi.buildSearchBar(c, searchHint, "", pal, q -> {
            query[0] = q;
            if (render[0] != null) render[0].run();
        }), lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        HorizontalScrollView chipsScroll = GboardInteractiveCardsUi.createChipScrollView(c);
        LinearLayout chipsRow = new LinearLayout(c);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipsRow.setGravity(Gravity.CENTER_VERTICAL);
        chipsScroll.addView(chipsRow, new HorizontalScrollView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(chipsScroll, lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(c, 12)));

        TextView countLabel = GboardInteractiveCardsUi.buildCountCaption(c, pal);
        LinearLayout.LayoutParams countLp = lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(c, 10));
        countLp.bottomMargin = dp(c, 6);
        countLp.setMarginStart(dp(c, 4));
        root.addView(countLabel, countLp);

        LinearLayout cards = new LinearLayout(c);
        cards.setOrientation(LinearLayout.VERTICAL);
        root.addView(cards, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        render[0] = () -> {
            GboardInteractiveCardsUi.populateFilterChips(c, chipsScroll, chipsRow, tabs, selCat[0], pal,
                    tabId -> { selCat[0] = tabId; render[0].run(); });
            renderer.render(c, cards, countLabel, selCat[0], query[0]);
        };
        render[0].run();
        return root;
    }

    static <T> T unwrapContext(Context context, Class<T> type) {
        Context cur = context;
        for (int depth = 0; depth < 16 && cur != null; depth++) {
            if (type.isInstance(cur)) return type.cast(cur);
            if (!(cur instanceof ContextWrapper wrapper)) break;
            Context base = wrapper.getBaseContext();
            if (base == cur) break;
            cur = base;
        }
        return null;
    }

    static boolean postToMain(Runnable action) {
        if (action == null) return false;
        Looper main = Looper.getMainLooper();
        if (main == null) return false;
        if (Looper.myLooper() == main) { action.run(); return true; }
        return new Handler(main).post(action);
    }

    static <T> T runOnMainSync(Callable<T> task, long timeoutMs, String timeoutMsg, String interruptMsg) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            try { return task.call(); } catch (Throwable t) { throw new IllegalStateException(t.getMessage(), t); }
        }
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        new Handler(Looper.getMainLooper()).post(() -> {
            try { result.set(task.call()); } catch (Throwable t) { error.set(t); } finally { latch.countDown(); }
        });
        try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) throw new IllegalStateException(timeoutMsg);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(interruptMsg, interrupted);
        }
        if (error.get() != null) throw new IllegalStateException(error.get().getMessage(), error.get());
        return result.get();
    }
}
