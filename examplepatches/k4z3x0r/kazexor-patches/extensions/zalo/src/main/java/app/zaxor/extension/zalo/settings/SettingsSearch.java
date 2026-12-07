package app.zaxor.extension.zalo.settings;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Accent-insensitive Vietnamese + English search engine and pinned live filter bar for Zaxor Settings.
 */
public final class SettingsSearch {
    private SettingsSearch() { }

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final int SEARCH_HIDDEN_KEY = 0x7E4E5A11;
    private static final int SEARCH_KEYWORDS_KEY = 0x7E4E5A12;

    /** Normalizes text for accent-insensitive Vietnamese + English search (strips diacritics, maps đ -> d). */
    public static String normalize(String text) {
        if (text == null || text.isEmpty()) return "";
        String lower = text.toLowerCase(Locale.ROOT)
            .replace('\u0111', 'd')
            .replace('\u0110', 'd');
        String decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD);
        String stripped = COMBINING_MARKS.matcher(decomposed).replaceAll("");
        StringBuilder out = new StringBuilder(stripped.length());
        boolean prevSpace = true;
        for (int i = 0; i < stripped.length(); i++) {
            char c = stripped.charAt(i);
            if (Character.isWhitespace(c)) {
                if (!prevSpace) {
                    out.append(' ');
                    prevSpace = true;
                }
            } else {
                out.append(c);
                prevSpace = false;
            }
        }
        int len = out.length();
        if (len > 0 && out.charAt(len - 1) == ' ') out.setLength(len - 1);
        return out.toString();
    }

    /** Returns true when every whitespace-delimited token in {@code query} occurs in {@code haystack}. */
    public static boolean matches(String haystack, String query) {
        String normQuery = normalize(query);
        if (normQuery.isEmpty()) return true;
        String normHaystack = normalize(haystack);
        if (normHaystack.isEmpty()) return false;
        int start = 0;
        int len = normQuery.length();
        while (start < len) {
            int space = normQuery.indexOf(' ', start);
            String token = space < 0 ? normQuery.substring(start) : normQuery.substring(start, space);
            if (!token.isEmpty() && !normHaystack.contains(token)) return false;
            if (space < 0) break;
            start = space + 1;
        }
        return true;
    }

    /** Clears the internal search-hidden marker when app logic explicitly sets a row's visibility. */
    public static void clearSearchHidden(View view) {
        if (view != null) {
            view.setTag(SEARCH_HIDDEN_KEY, null);
        }
    }

    /** Attaches extra bilingual search keywords to a settings row so both VI and EN queries find it. */
    public static void tagKeywords(View row, String keywords) {
        if (row != null && keywords != null && !keywords.isEmpty()) {
            row.setTag(SEARCH_KEYWORDS_KEY, keywords);
        }
    }

    /**
     * Installs a pinned search bar directly above {@code list}'s {@link ScrollView} inside {@link ZaloUi#page}.
     * Filtering only hides non-matching visible views using an internal tag so dynamic child-row visibility is preserved.
     */
    public static void attach(Dialog page, LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        if (page == null || list == null || context == null) return;
        if (!(list.getParent() instanceof ScrollView)) return;
        ScrollView scroll = (ScrollView) list.getParent();
        if (!(scroll.getParent() instanceof LinearLayout)) return;
        LinearLayout screen = (LinearLayout) scroll.getParent();

        LinearLayout barWrap = new LinearLayout(context);
        barWrap.setOrientation(LinearLayout.VERTICAL);
        barWrap.setBackgroundColor(ZaloUi.surface(context, darkMode));
        barWrap.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10),
            ZaloUi.px(context, 14), ZaloUi.px(context, 10));

        LinearLayout pill = new LinearLayout(context);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 4),
            ZaloUi.px(context, 8), ZaloUi.px(context, 4));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(darkMode ? 0xFF23262C : 0xFFF2F4F7);
        pillBg.setCornerRadius(ZaloUi.px(context, 12));
        pill.setBackground(pillBg);

        Drawable searchIcon = ZaloUi.zdsIcon(context, "search", darkMode);
        if (searchIcon != null) {
            View iconView = new View(context);
            iconView.setBackground(searchIcon);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                ZaloUi.px(context, 18), ZaloUi.px(context, 18));
            iconLp.rightMargin = ZaloUi.px(context, 8);
            pill.addView(iconView, iconLp);
        }

        EditText input = new EditText(context);
        input.setContentDescription("Zaxor Settings Search");
        input.setHint(vietnamese ? "Tìm cài đặt Zaxor…" : "Search Zaxor settings…");
        input.setHintTextColor(ZaloUi.secondaryText(darkMode));
        input.setTextColor(ZaloUi.primaryText(context, darkMode));
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setSingleLine(true);
        input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(128) });
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setBackground(null);
        input.setPadding(0, ZaloUi.px(context, 6), 0, ZaloUi.px(context, 6));
        pill.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView clearBtn = ZaloUi.text(context, "\u2715", darkMode);
        clearBtn.setContentDescription(vietnamese ? "Xóa tìm kiếm" : "Clear search");
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        clearBtn.setTextColor(ZaloUi.secondaryText(darkMode));
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setPadding(ZaloUi.px(context, 8), ZaloUi.px(context, 4),
            ZaloUi.px(context, 8), ZaloUi.px(context, 4));
        clearBtn.setVisibility(View.GONE);
        pill.addView(clearBtn, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        barWrap.addView(pill, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View bottomLine = new View(context);
        bottomLine.setBackgroundColor(ZaloUi.divider(context, darkMode));
        barWrap.addView(bottomLine, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, ZaloUi.px(context, 0.5f))));

        int scrollIndex = screen.indexOfChild(scroll);
        screen.addView(barWrap, scrollIndex, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView emptyView = ZaloUi.text(context,
            vietnamese ? "Không tìm thấy cài đặt phù hợp." : "No matching settings found.",
            darkMode);
        emptyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        emptyView.setTextColor(ZaloUi.secondaryText(darkMode));
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(ZaloUi.px(context, 24), ZaloUi.px(context, 40),
            ZaloUi.px(context, 24), ZaloUi.px(context, 40));
        emptyView.setVisibility(View.GONE);
        list.addView(emptyView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        List<Section> sections = indexSections(list, emptyView);
        List<View> prelude = indexPrelude(list, emptyView);

        clearBtn.setOnClickListener(v -> input.setText(""));
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override
            public void afterTextChanged(Editable s) {
                String raw = s == null ? "" : s.toString();
                String norm = normalize(raw);
                clearBtn.setVisibility(raw.isEmpty() ? View.GONE : View.VISIBLE);
                applyFilter(list, prelude, sections, emptyView, norm);
                scroll.scrollTo(0, 0);
            }
        });
    }

    private static final class Section {
        final View spacer;
        final View heading;
        final List<View> items = new ArrayList<>();

        Section(View spacer, View heading) {
            this.spacer = spacer;
            this.heading = heading;
        }
    }

    private static List<View> indexPrelude(LinearLayout list, View emptyView) {
        List<View> prelude = new ArrayList<>();
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child == emptyView) continue;
            if (ZaloUi.GROUP_SPACER_TAG.equals(child.getTag())
                    || ZaloUi.GROUP_HEADING_TAG.equals(child.getTag())) {
                break;
            }
            prelude.add(child);
        }
        return prelude;
    }

    private static List<Section> indexSections(LinearLayout list, View emptyView) {
        List<Section> sections = new ArrayList<>();
        Section current = null;
        View pendingSpacer = null;
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child == emptyView) continue;
            Object tag = child.getTag();
            if (ZaloUi.GROUP_SPACER_TAG.equals(tag)) {
                pendingSpacer = child;
                continue;
            }
            if (ZaloUi.GROUP_HEADING_TAG.equals(tag)) {
                current = new Section(pendingSpacer, child);
                pendingSpacer = null;
                sections.add(current);
                continue;
            }
            if (current != null) {
                current.items.add(child);
            }
        }
        return sections;
    }

    private static void applyFilter(LinearLayout list, List<View> prelude, List<Section> sections,
            TextView emptyView, String normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            for (View v : prelude) restoreIfSearchHidden(v);
            for (Section section : sections) {
                restoreIfSearchHidden(section.spacer);
                restoreIfSearchHidden(section.heading);
                for (View item : section.items) {
                    restoreTree(item);
                }
            }
            emptyView.setVisibility(View.GONE);
            ZaloUi.trimGroupDividers(list);
            return;
        }

        for (View v : prelude) hideForSearch(v);
        int visibleSections = 0;
        for (Section section : sections) {
            String headingText = collectText(section.heading);
            boolean sectionMatched = false;
            for (View item : section.items) {
                if (filterItem(item, headingText, normalizedQuery)) {
                    sectionMatched = true;
                }
            }
            if (sectionMatched) {
                restoreIfSearchHidden(section.spacer);
                restoreIfSearchHidden(section.heading);
                visibleSections++;
            } else {
                hideForSearch(section.spacer);
                hideForSearch(section.heading);
            }
        }
        emptyView.setVisibility(visibleSections == 0 ? View.VISIBLE : View.GONE);
        ZaloUi.trimGroupDividers(list);
    }

    private static boolean filterItem(View item, String sectionHeading, String normalizedQuery) {
        if (item == null) return false;
        // Skip items already hidden by feature availability / parent toggle (not hidden by us).
        if (isNaturallyHidden(item)) return false;

        if (isLinkedContainer(item)) {
            ViewGroup group = (ViewGroup) item;
            int count = group.getChildCount();
            boolean anyMatched = false;
            boolean parentMatched = false;
            if (count > 0 && !isNaturallyHidden(group.getChildAt(0))) {
                parentMatched = matches(sectionHeading + " " + collectText(group.getChildAt(0)), normalizedQuery);
            }
            for (int i = 0; i < count; i++) {
                View child = group.getChildAt(i);
                if (isNaturallyHidden(child)) continue;
                boolean childMatched = (i > 0 && parentMatched)
                    || matches(sectionHeading + " " + collectText(child), normalizedQuery);
                if (childMatched) {
                    restoreIfSearchHidden(child);
                    anyMatched = true;
                } else {
                    hideForSearch(child);
                }
            }
            if (anyMatched) {
                restoreIfSearchHidden(item);
            } else {
                hideForSearch(item);
            }
            return anyMatched;
        }

        boolean matched = matches(sectionHeading + " " + collectText(item), normalizedQuery);
        if (matched) {
            restoreIfSearchHidden(item);
        } else {
            hideForSearch(item);
        }
        return matched;
    }

    private static boolean isLinkedContainer(View view) {
        if (!(view instanceof LinearLayout)) return false;
        // LinkedRows is a package-private subclass of LinearLayout directly hosting ZaloUi.row() wrappers.
        return "LinkedRows".equals(view.getClass().getSimpleName());
    }

    private static boolean isNaturallyHidden(View view) {
        return view.getVisibility() == View.GONE && !Boolean.TRUE.equals(view.getTag(SEARCH_HIDDEN_KEY));
    }

    private static void hideForSearch(View view) {
        if (view == null) return;
        if (view.getVisibility() != View.GONE) {
            view.setTag(SEARCH_HIDDEN_KEY, Boolean.TRUE);
            view.setVisibility(View.GONE);
        }
    }

    private static void restoreIfSearchHidden(View view) {
        if (view == null) return;
        if (Boolean.TRUE.equals(view.getTag(SEARCH_HIDDEN_KEY))) {
            view.setTag(SEARCH_HIDDEN_KEY, null);
            view.setVisibility(View.VISIBLE);
        }
    }

    private static void restoreTree(View item) {
        if (item == null) return;
        restoreIfSearchHidden(item);
        if (isLinkedContainer(item)) {
            ViewGroup group = (ViewGroup) item;
            for (int i = 0; i < group.getChildCount(); i++) {
                restoreIfSearchHidden(group.getChildAt(i));
            }
        }
    }

    private static String collectText(View view) {
        if (view == null) return "";
        StringBuilder sb = new StringBuilder();
        appendText(view, sb);
        return sb.toString();
    }

    private static void appendText(View view, StringBuilder sb) {
        if (view == null) return;
        Object kw = view.getTag(SEARCH_KEYWORDS_KEY);
        if (kw instanceof String && !((String) kw).isEmpty()) {
            if (sb.length() > 0) sb.append(' ');
            sb.append((String) kw);
        }
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.length() > 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(text);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                appendText(group.getChildAt(i), sb);
            }
        }
    }
}
