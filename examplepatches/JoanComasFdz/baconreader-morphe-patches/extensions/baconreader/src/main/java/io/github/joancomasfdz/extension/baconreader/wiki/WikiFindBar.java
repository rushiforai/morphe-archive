// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.wiki;

import static app.morphe.extension.shared.StringRef.str;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * A find bar under the toolbar of BaconReader's browser, like Search comments' one, backed by the WebView's own
 * find in page.
 */
final class WikiFindBar {
    private static final long FIND_DELAY_MS = 300;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** Weak values too: a bar holds its activity. It lives as long as its views, whose listeners hold it. */
    private static final Map<Activity, WeakReference<WikiFindBar>> BARS = new WeakHashMap<>();

    private final Activity activity;
    private final WebView webView;
    private final LinearLayout bar;
    private final EditText input;
    private final TextView counter;
    private final Runnable findRunnable = this::find;
    private String query = "";

    private WikiFindBar(Activity activity, WebView webView, ViewGroup toolbarLayout) {
        this.activity = activity;
        this.webView = webView;
        ColorStateList secondary = ColorStateList.valueOf(themeColor(activity, android.R.attr.textColorSecondary,
                Color.GRAY));

        bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(appColor(activity, "bgColor", Color.BLACK));
        bar.setElevation(dp(activity, 4));
        bar.setClickable(true); // Touches do not reach the page below.

        input = new EditText(activity);
        input.setId(resourceId("baconreader_patches_wiki_find_field"));
        input.setBackground(null);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setHint(str("revanced_baconreader_wiki_find"));
        input.setHintTextColor(secondary);
        input.setTextColor(themeColor(activity, android.R.attr.textColorPrimary, secondary.getDefaultColor()));
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setPadding(dp(activity, 16), 0, dp(activity, 8), 0);
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                MAIN.removeCallbacks(findRunnable);
                MAIN.postDelayed(findRunnable, FIND_DELAY_MS);
            }
        });
        input.setOnEditorActionListener((v, actionId, event) -> {
            MAIN.removeCallbacks(findRunnable);
            hideKeyboard();
            if (!query.equals(currentQuery())) find();
            else move(true);
            return true;
        });
        bar.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));

        counter = new TextView(activity);
        counter.setId(resourceId("baconreader_patches_wiki_find_count"));
        counter.setTextColor(secondary);
        counter.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        counter.setPadding(dp(activity, 4), 0, dp(activity, 4), 0);
        bar.addView(counter, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        bar.addView(iconButton("ic_menu_arrow_up_black_24dp", str("revanced_baconreader_wiki_find_previous"),
                        secondary, v -> move(false)),
                new LinearLayout.LayoutParams(dp(activity, 36), ViewGroup.LayoutParams.MATCH_PARENT));
        bar.addView(iconButton("ic_menu_arrow_down_black_24dp", str("revanced_baconreader_wiki_find_next"),
                        secondary, v -> move(true)),
                new LinearLayout.LayoutParams(dp(activity, 36), ViewGroup.LayoutParams.MATCH_PARENT));
        bar.addView(iconButton("abc_ic_clear_material", str("revanced_baconreader_wiki_find_close"),
                        secondary, v -> close()),
                new LinearLayout.LayoutParams(dp(activity, 44), ViewGroup.LayoutParams.MATCH_PARENT));

        bar.setVisibility(View.GONE);
        toolbarLayout.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 48)));

        webView.setFindListener((activeMatchOrdinal, numberOfMatches, isDoneCounting) -> {
            if (!isOpen() || query.isEmpty()) return;
            counter.setText(numberOfMatches == 0 ? "0/0" : (activeMatchOrdinal + 1) + "/" + numberOfMatches);
        });
    }

    /** The find bar of the browser, made under its toolbar the first time. Null when the screen has no toolbar. */
    static WikiFindBar of(Activity activity, WebView webView) {
        WikiFindBar findBar = existing(activity);
        if (findBar != null && findBar.webView == webView) return findBar;
        View toolbarLayout = activity.findViewById(ResourceUtils.getIdentifier(ResourceType.ID, "toolbarLayout"));
        if (!(toolbarLayout instanceof ViewGroup)) return null;
        if (findBar != null) ((ViewGroup) toolbarLayout).removeView(findBar.bar);
        findBar = new WikiFindBar(activity, webView, (ViewGroup) toolbarLayout);
        BARS.put(activity, new WeakReference<>(findBar));
        return findBar;
    }

    /** The browser's find bar if it was made, else null. */
    static WikiFindBar existing(Activity activity) {
        WeakReference<WikiFindBar> findBar = BARS.get(activity);
        return findBar == null ? null : findBar.get();
    }

    boolean isOpen() {
        return bar.getVisibility() == View.VISIBLE;
    }

    void open() {
        bar.setVisibility(View.VISIBLE);
        input.requestFocus();
        input.selectAll(); // Typing replaces the last search.
        InputMethodManager keyboard = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        keyboard.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
        find();
    }

    void close() {
        MAIN.removeCallbacks(findRunnable);
        hideKeyboard();
        bar.setVisibility(View.GONE);
        webView.clearMatches();
    }

    /** A new page has loaded: the matches are found in it again. */
    void onPageFinished() {
        if (isOpen()) find();
    }

    private void find() {
        query = currentQuery();
        if (query.isEmpty()) {
            webView.clearMatches();
            counter.setText("");
        } else {
            webView.findAllAsync(query);
        }
    }

    private void move(boolean forward) {
        if (query.isEmpty()) return;
        hideKeyboard();
        webView.findNext(forward);
    }

    private ImageView iconButton(String drawable, String description, ColorStateList color,
                                 View.OnClickListener listener) {
        ImageView button = new ImageView(activity);
        button.setContentDescription(description);
        int id = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, drawable);
        if (id != 0) {
            Drawable icon = activity.getDrawable(id).mutate();
            icon.setTintList(color);
            button.setImageDrawable(icon);
        }
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        TypedValue value = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, value, true)
                && value.resourceId != 0) {
            button.setBackground(activity.getDrawable(value.resourceId).mutate());
        }
        button.setOnClickListener(listener);
        return button;
    }

    private void hideKeyboard() {
        InputMethodManager keyboard = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        keyboard.hideSoftInputFromWindow(input.getWindowToken(), 0);
    }

    private String currentQuery() {
        return input.getText().toString().trim();
    }

    /** The id the patch adds to the app's resources as {@code name}, for the e2e tests to find a view by. */
    private static int resourceId(String name) {
        int id = ResourceUtils.getIdentifier(ResourceType.ID, name);
        return id == 0 ? View.NO_ID : id;
    }

    private static int themeColor(Activity activity, int attribute, int fallback) {
        TypedArray array = activity.getTheme().obtainStyledAttributes(new int[]{attribute});
        try {
            return array.getColor(0, fallback);
        } finally {
            array.recycle();
        }
    }

    /** A color attribute of BaconReader's theme, such as the background of its lists. */
    private static int appColor(Activity activity, String attributeName, int fallback) {
        int attribute = ResourceUtils.getIdentifier(ResourceType.ATTR, attributeName);
        TypedValue value = new TypedValue();
        if (attribute == 0 || !activity.getTheme().resolveAttribute(attribute, value, true)) return fallback;
        if (value.resourceId != 0) return activity.getColor(value.resourceId);
        return value.data;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }
}
