/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

/**
 * The Regex and Match case buttons in Telegram's search bars (#139), one pair per bar, and what
 * each bar holds. A request only carries the text, so the pair that goes with it is the one whose
 * bar holds that text.
 */
final class SearchBar {
    private static final String FAMILY = FamilyNames.DISABLE_DRAFT_PREVIEWS;
    static final String SHOWN = "search buttons added to a search bar";
    static final String NO_PLACE = "search buttons found no room in a search bar";
    static final int BUTTON_DP = 34;
    static final int HEIGHT_DP = 32;
    /** Telegram's own clear button, which stays at the end of a chat's search bar. */
    private static final int CLEAR_DP = 48;
    static final int BAD_COLOR = 0xFFE5484D;
    /** A pattern is read again with every letter, so what's wrong with it is said once it's left alone. */
    static final long SAID_AFTER_MS = 900;
    /** The chat list builds its search bar after its top bar, on the way to the screen. */
    private static final int[] LOOKS_MS = {0, 300, 1500};

    /** What a request's text means: the text as it was typed, and the bar's two buttons. */
    static final class Typed {
        final String text;
        final boolean regex;
        final boolean cased;

        Typed(String text, boolean regex, boolean cased) {
            this.text = text;
            this.regex = regex;
            this.cased = cased;
        }
    }

    private static final List<WeakReference<SearchBar>> BARS = new ArrayList<>();
    /** The last searches a bar's buttons went with. A chat asks for the next page of one after its bar has changed. */
    private static final Map<String, Typed> SEARCHED = new LinkedHashMap<String, Typed>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Typed> eldest) {
            return size() > 8;
        }
    };
    /** What the last toast was about, so one bad pattern gets one. */
    private static String shownFor = "";

    private final EditText field;
    private final boolean chat;
    final LinearLayout buttons;
    private final CheckedTextView regex;
    private final CheckedTextView cased;
    // Read where Telegram sends its requests, off the main thread.
    private volatile String text = "";
    private volatile boolean regexOn;
    private volatile boolean casedOn;
    private SearchQuery.Fault fault = SearchQuery.Fault.NONE;

    private SearchBar(EditText field, boolean chat) {
        this.field = field;
        this.chat = chat;
        Context context = field.getContext();
        buttons = new LinearLayout(context);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        regex = button(context, ".*", L10n.t(context, "Regex"));
        cased = button(context, "Aa", L10n.t(context, "Match case"));
        regex.setOnClickListener(tapped -> tap(() -> regexOn = !regexOn));
        cased.setOnClickListener(tapped -> tap(() -> casedOn = !casedOn));
        text = field.getText() == null ? "" : field.getText().toString();
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence typed, int start, int count, int after) {}

            @Override public void onTextChanged(CharSequence typed, int start, int before, int count) {
                text = typed == null ? "" : typed.toString();
            }

            @Override public void afterTextChanged(Editable typed) {
                refresh();
            }
        });
        refresh();
        synchronized (BARS) {
            BARS.removeIf(each -> each.get() == null || each.get().field == field);
            BARS.add(new WeakReference<>(this));
        }
        // The buttons keep this bar for as long as they're in one.
        buttons.setTag(this);
    }

    private CheckedTextView button(Context context, String sign, String name) {
        CheckedTextView button = new CheckedTextView(context);
        button.setText(sign);
        button.setContentDescription(name);
        button.setTextSize(14);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setGravity(Gravity.CENTER);
        button.setClickable(true);
        button.setFocusable(true);
        buttons.addView(button, new LinearLayout.LayoutParams(dp(context, BUTTON_DP), dp(context, HEIGHT_DP)));
        return button;
    }

    private void tap(Runnable flip) {
        try {
            flip.run();
            refresh();
            searchAgain();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "search button tap", failure);
        }
    }

    /** The bar's search again, now with its buttons as they are. */
    private void searchAgain() {
        Editable typed = field.getText();
        if (typed == null || typed.toString().trim().isEmpty()) return;
        if (chat) {
            // A chat searches on the keyboard's Search key.
            field.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
        } else {
            // The chat list searches when the text changes.
            typed.append(' ');
            typed.delete(typed.length() - 1, typed.length());
        }
    }

    /** Draws the buttons as they are now, and hides them on the chat list while nothing is searched for. */
    private void refresh() {
        SearchQuery query = regexOn ? SearchQuery.parse(text, true, casedOn) : null;
        fault = query == null ? SearchQuery.Fault.NONE : query.fault;
        draw(regex, regexOn, fault != SearchQuery.Fault.NONE);
        draw(cased, casedOn, false);
        Context context = field.getContext();
        String name = L10n.t(context, "Regex");
        regex.setContentDescription(fault == SearchQuery.Fault.NONE ? name : name + ". " + words(fault));
        if (!chat) buttons.setVisibility(AdvancedSearch.on() && (field.hasFocus() || !text.isEmpty()) ? View.VISIBLE : View.GONE);
    }

    private void draw(CheckedTextView button, boolean on, boolean bad) {
        button.setChecked(on);
        int color = bad ? BAD_COLOR : field.getCurrentTextColor() | 0xFF000000;
        button.setTextColor(on ? color : color & 0xFFFFFF | 0x99000000);
        if (!on) {
            button.setBackground(null);
            return;
        }
        GradientDrawable back = new GradientDrawable();
        back.setColor(color & 0xFFFFFF | 0x2E000000);
        back.setCornerRadius(dp(field.getContext(), 8));
        button.setBackground(back);
    }

    static String words(SearchQuery.Fault fault) {
        return fault == SearchQuery.Fault.SLOW ? L10n.t("That pattern is too slow to use. Try a simpler one.")
                : L10n.t("That pattern can't be read. Check its brackets.");
    }

    // ---- Which bar a request came from -------------------------------------------------------------

    /** The bar holding [text], or the text with neither button on. */
    static Typed typed(String text) {
        String asked = text.trim();
        if (asked.isEmpty()) return new Typed(text, false, false);
        Typed found = null;
        synchronized (BARS) {
            for (int i = BARS.size() - 1; i >= 0 && found == null; i--) {
                SearchBar bar = BARS.get(i).get();
                // The chat list hands some searches on in lowercase, which would change a pattern.
                if (bar != null && bar.text.trim().equalsIgnoreCase(asked)) found = new Typed(bar.text.trim(), bar.regexOn, bar.casedOn);
            }
        }
        synchronized (SEARCHED) {
            if (found != null) SEARCHED.put(asked, found);
            else found = SEARCHED.get(asked);
        }
        return found == null ? new Typed(text, false, false) : found;
    }

    /** A search with a pattern that can't be used: says so, once, if it's still in a bar a moment later. */
    static void refused(SearchQuery query) {
        Utils.runOnMainThreadDelayed(() -> {
            String now = null;
            synchronized (BARS) {
                for (WeakReference<SearchBar> each : BARS) {
                    SearchBar bar = each.get();
                    if (bar != null && bar.regexOn && bar.fault == query.fault && !bar.text.isEmpty()) now = bar.text;
                }
            }
            if (now == null || now.equals(shownFor)) return;
            shownFor = now;
            Utils.showToastLong(words(query.fault));
        }, SAID_AFTER_MS);
    }

    // ---- Where they go ------------------------------------------------------------------------------

    /**
     * A chat's bar: Telegram's search button keeps room beside its text for one more button, and
     * nothing in this version puts one there.
     */
    static void inChat(@Nullable Object item) throws Exception {
        if (item == null) return;
        Class<?> type = item.getClass();
        View found = (View) type.getMethod("getSearchField").invoke(item);
        Object container = type.getMethod("getSearchContainer").invoke(item);
        if (!(found instanceof EditText) || !(container instanceof FrameLayout)) {
            HookStatus.counted(FAMILY, NO_PLACE);
            return;
        }
        SearchBar bar = new SearchBar((EditText) found, true);
        Context context = found.getContext();
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, HEIGHT_DP),
                Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        place.rightMargin = dp(context, CLEAR_DP);
        ((FrameLayout) container).addView(bar.buttons, place);
        if (rightToLeft(type.getClassLoader())) {
            // Telegram only keeps the room when it writes from the left.
            ViewGroup.LayoutParams own = found.getLayoutParams();
            if (own instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) own).rightMargin += dp(context, 2 * BUTTON_DP);
                found.setLayoutParams(own);
            }
        } else {
            type.getMethod("setSearchAdditionalButton", View.class).invoke(item, bar.buttons);
        }
        HookStatus.counted(FAMILY, SHOWN);
    }

    private static boolean rightToLeft(ClassLoader loader) {
        try {
            return HostNames.field(Class.forName("org.telegram.messenger.LocaleController", false, loader), "isRTL").getBoolean(null);
        } catch (ReflectiveOperationException | LinkageError unknown) {
            return false;
        }
    }

    static void onChatList(View bar) {
        for (int i = 0; i < LOOKS_MS.length; i++) {
            boolean last = i == LOOKS_MS.length - 1;
            bar.postDelayed(() -> {
                try {
                    place(bar, last);
                } catch (Throwable failure) {
                    HookStatus.threw(FAMILY, "search buttons on the chat list", failure);
                }
            }, LOOKS_MS[i]);
        }
    }

    /** Puts the buttons in the search field beside [bar], once per field. */
    static void place(View bar, boolean last) {
        if (!(bar.getParent() instanceof ViewGroup)) return;
        FrameLayout field = searchField((ViewGroup) bar.getParent(), 4);
        LinearLayout icons = field == null ? null : icons(field);
        EditText typed = field == null ? null : edit(field);
        if (icons == null || typed == null) {
            if (last && AdvancedSearch.on()) HookStatus.counted(FAMILY, NO_PLACE);
            return;
        }
        for (int i = 0; i < icons.getChildCount(); i++) if (icons.getChildAt(i).getTag() instanceof SearchBar) return;
        SearchBar made = new SearchBar(typed, false);
        icons.addView(made.buttons, 0, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // The field's own focus listener is Telegram's, so this one listens for focus moving anywhere.
        ViewTreeObserver.OnGlobalFocusChangeListener focus = (before, now) -> {
            if (before == typed || now == typed) made.refresh();
        };
        made.buttons.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnGlobalFocusChangeListener(focus);
                made.refresh();
            }

            @Override public void onViewDetachedFromWindow(View view) {
                view.getViewTreeObserver().removeOnGlobalFocusChangeListener(focus);
            }
        });
        if (made.buttons.isAttachedToWindow()) made.buttons.getViewTreeObserver().addOnGlobalFocusChangeListener(focus);
        HookStatus.counted(FAMILY, SHOWN);
    }

    /** Telegram's search field: a frame with a text field in it and a row for the icons at its end. */
    @Nullable
    private static FrameLayout searchField(ViewGroup group, int deep) {
        if (group instanceof FrameLayout && edit((FrameLayout) group) != null && icons((FrameLayout) group) != null) return (FrameLayout) group;
        if (deep == 0) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (!(group.getChildAt(i) instanceof ViewGroup)) continue;
            FrameLayout found = searchField((ViewGroup) group.getChildAt(i), deep - 1);
            if (found != null) return found;
        }
        return null;
    }

    @Nullable
    private static EditText edit(FrameLayout frame) {
        for (int i = 0; i < frame.getChildCount(); i++) if (frame.getChildAt(i) instanceof EditText) return (EditText) frame.getChildAt(i);
        return null;
    }

    @Nullable
    private static LinearLayout icons(FrameLayout frame) {
        for (int i = 0; i < frame.getChildCount(); i++) {
            if (frame.getChildAt(i).getClass() == LinearLayout.class) return (LinearLayout) frame.getChildAt(i);
        }
        return null;
    }

    private static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** For tests. */
    static void forget() {
        synchronized (BARS) {
            BARS.clear();
        }
        synchronized (SEARCHED) {
            SEARCHED.clear();
        }
        shownFor = "";
    }
}
