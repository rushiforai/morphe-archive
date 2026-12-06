/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.InsetDrawable;
import android.os.Bundle;
import android.net.Uri;
import android.text.Editable;
import android.text.TextUtils;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONTokener;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.fakh.extension.shared.AppRuntime;
import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * Find on page for the READMEs, descriptions, comments and files of a screen. Each text sits in a WebView as tall as
 * its content inside a scrolling list, and the lines of a file in a list that holds only the ones on screen, so the
 * list cannot be scrolled to a match. The menu item copies the text into one full-screen page, which scrolls to each
 * match with the WebView's own find.
 */
@SuppressWarnings("unused")
public final class FindOnPage {
    private static final String READ_CONTENT =
            "(function(){var c=document.getElementById('content');return c?c.innerHTML:''})()";

    // The menus of a repository, an issue or pull request, a release (which shares its menu with the reply thread of
    // a discussion) and a file. The screens have no other menu resource in common.
    private static final Set<String> SCREENS = new HashSet<>(
            Arrays.asList("menu_repository", "menu_issue_pr", "menu_share", "menu_file"));
    private static final int TIMEOUT_MS = 20_000;
    // The address of the file each file menu belongs to, which the file screen hands over after inflating it.
    private static final Map<Menu, String> FILES = new WeakHashMap<>();

    private static WeakReference<Activity> top = new WeakReference<>(null);
    private static boolean tracking;

    private FindOnPage() {
    }

    /**
     * Inflates a menu, with Find on page first in the menus of a repository, issue, pull request, release and file
     * while its switch is on. Every inflate call of the app goes through here.
     *
     * @param inflater The app's inflater.
     * @param resource The menu resource.
     * @param menu     The menu to fill.
     */
    public static void inflate(MenuInflater inflater, int resource, Menu menu) {
        try {
            Application application = AppRuntime.application();
            String name = application.getResources().getResourceEntryName(resource);
            if (SCREENS.contains(name) && Features.on("fakh_find_on_page")) {
                track(application);
                add(menu, application, name.equals("menu_share"));
            }
        } catch (RuntimeException error) {
            // The menu is left as the app built it.
        }
        inflater.inflate(resource, menu);
    }

    /**
     * Called by the file screen after its menu is built: the address of the file the menu belongs to.
     *
     * @param menu    The file screen's menu.
     * @param address The address of the file's page on the web.
     */
    static void file(Menu menu, String address) {
        FILES.put(menu, address);
    }

    /** Keeps the activity on screen, which the item opens its page over. */
    private static void track(Application application) {
        if (tracking) return;
        tracking = true;
        // The screen that builds its menu first is already resumed, so the callbacks below never see it.
        try {
            Object thread = Class.forName("android.app.ActivityThread").getMethod("currentActivityThread").invoke(null);
            java.lang.reflect.Field field = thread.getClass().getDeclaredField("mActivities");
            field.setAccessible(true);
            for (Object record : ((java.util.Map<?, ?>) field.get(thread)).values()) {
                java.lang.reflect.Field paused = record.getClass().getDeclaredField("paused");
                paused.setAccessible(true);
                if (paused.getBoolean(record)) continue;
                java.lang.reflect.Field activity = record.getClass().getDeclaredField("activity");
                activity.setAccessible(true);
                top = new WeakReference<>((Activity) activity.get(record));
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The next resumed screen is tracked by the callbacks.
        }
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                top = new WeakReference<>(activity);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    /** Adds the item to a menu. */
    private static void add(Menu menu, Context context, boolean action) {
        MenuItem item = menu.add(I18n.tr("Find on page"));
        item.setOnMenuItemClickListener(clicked -> {
            Activity activity = top.get();
            if (activity == null || collect(activity)) return true;
            // A file of code: its lines sit in a list that holds only the ones on screen, so the file is read whole.
            RepoFile file = RepoFile.of(FILES.get(menu));
            if (file != null) code(activity, file);
            return true;
        });
        if (action) toolbarIcon(item, context);
        else icon(item, context);
        // A popup draws no icons, so a screen with room in its toolbar shows the item there.
        if (action) item.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
    }

    /** Gives a toolbar item the 24 dp search icon in the accent, like the Share icon beside it. */
    private static void toolbarIcon(MenuItem item, Context context) {
        int drawable = context.getResources().getIdentifier("ic_search_24", "drawable", context.getPackageName());
        if (drawable == 0) {
            icon(item, context);
            return;
        }
        item.setIcon(context.getDrawable(drawable));
        boolean night = app.fakh.extension.shared.MaterialYou.night(context);
        Integer accent = android.os.Build.VERSION.SDK_INT < 31 ? null : MaterialYou.system(context, night
                ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600, night);
        if (accent != null) item.setIconTintList(android.content.res.ColorStateList.valueOf(accent));
    }

    /** Gives the item the app's own search icon, padded and tinted like the icons of the other items. */
    private static void icon(MenuItem item, Context context) {
        Resources resources = context.getResources();
        String pkg = context.getPackageName();
        int drawable = resources.getIdentifier("ic_search_16", "drawable", pkg);
        int tint = resources.getIdentifier("iconPrimary", "color", pkg);
        if (drawable == 0) return;
        // The app's other 16 dp icons come padded; this one has no padded copy, so it gets the same room.
        int inset = Math.round(8 * resources.getDisplayMetrics().density);
        item.setIcon(new InsetDrawable(context.getDrawable(drawable), inset));
        if (tint != 0) item.setIconTintList(context.getColorStateList(tint));
    }

    /** Reads the HTML of every markdown page on screen, then opens the viewer with them in reading order. */
    private static boolean collect(Activity activity) {
        List<WebView> pages = new ArrayList<>();
        shownPages(activity.getWindow().getDecorView(), pages);
        if (pages.isEmpty()) return false;
        // Top to bottom, as the screen lists them.
        pages.sort((a, b) -> {
            int[] first = new int[2];
            int[] second = new int[2];
            a.getLocationOnScreen(first);
            b.getLocationOnScreen(second);
            return Integer.compare(first[1], second[1]);
        });
        String[] html = new String[pages.size()];
        int[] waiting = {pages.size()};
        for (int i = 0; i < pages.size(); i++) {
            int at = i;
            pages.get(i).evaluateJavascript(READ_CONTENT, value -> {
                html[at] = decode(value);
                if (--waiting[0] == 0) {
                    StringBuilder all = new StringBuilder();
                    for (String part : html) if (part != null && !part.isEmpty()) all.append(part).append("<hr>");
                    if (all.length() > 0) show(activity, all.toString());
                }
            });
        }
        return true;
    }

    /** Reads a file of the repository through the API, then opens the viewer with its text. */
    private static void code(Activity activity, RepoFile file) {
        new Thread(() -> {
            String text = null;
            try {
                Uri source = file.api(file.path);
                HttpURLConnection connection = (HttpURLConnection) new URL(source.toString()).openConnection();
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                connection.setRequestProperty("Accept", RepoFile.RAW);
                String token = NativeAssetDownload.token(source);
                if (token != null) connection.setRequestProperty("Authorization", "token " + token);
                if (connection.getResponseCode() == 200) {
                    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                    try (InputStream in = connection.getInputStream()) {
                        byte[] buffer = new byte[16384];
                        for (int read; (read = in.read(buffer)) > 0; ) bytes.write(buffer, 0, read);
                    }
                    String read = bytes.toString("UTF-8");
                    // A NUL byte marks a binary file, such as an image, which has no text to search.
                    if (read.indexOf('\0') < 0) text = read;
                }
                connection.disconnect();
            } catch (IOException error) {
                // Reported below as a file that could not be loaded.
            }
            String body = text == null ? null : "<pre>" + TextUtils.htmlEncode(text) + "</pre>";
            activity.runOnUiThread(() -> {
                if (activity.isFinishing()) return;
                if (body != null) show(activity, body);
                else Toast.makeText(activity, I18n.tr("Could not load the file"), Toast.LENGTH_SHORT).show();
            });
        }, "FakhFindFile").start();
    }

    /** The string a script returned, which arrives as JSON. */
    private static String decode(String value) {
        try {
            Object text = new JSONTokener(value).nextValue();
            return text instanceof String ? (String) text : "";
        } catch (Exception error) {
            return "";
        }
    }

    /** Adds every WebView below {@code view} that is on screen. */
    private static void shownPages(View view, List<WebView> into) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view instanceof WebView) {
            if (view.isShown()) into.add((WebView) view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) shownPages(group.getChildAt(i), into);
        }
    }

    /** Shows the text on a page of its own, with a find bar on top. */
    private static void show(Activity activity, String body) {
        boolean night = app.fakh.extension.shared.MaterialYou.night(activity);
        // The app's own color resources, which Material You and the color themes already recolor.
        int surface = color(activity, "backgroundPrimary", night ? 0xFF0D1117 : 0xFFFFFFFF);
        int text = color(activity, "textPrimary", night ? 0xFFE6EDF3 : 0xFF1F2328);
        Integer accent = MaterialYou.system(activity, night
                ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600, night);
        String look = String.format("html,body,.markdown-body{background:#%06x!important;color:#%06x!important}"
                + "pre{white-space:pre-wrap;word-break:break-word}%s", surface & 0xFFFFFF, text & 0xFFFFFF,
                accent == null || android.os.Build.VERSION.SDK_INT < 31 ? ""
                        : String.format("a{color:#%06x!important}", accent & 0xFFFFFF));
        float density = activity.getResources().getDisplayMetrics().density;
        int pad = Math.round(8 * density);

        Dialog dialog = new Dialog(activity, night
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(surface);
        // The dialog draws under the system bars; the root keeps clear of them.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });

        WebView page = new WebView(activity);
        page.setBackgroundColor(surface);
        page.setWebViewClient(new WebViewClient());
        // Same sheets as the app's own pages, so the text looks the way it does in the list.
        String[] sheets = night
                ? new String[]{"colors_dark.css", "markdown.css", "syntax_dark.css", "font.css"}
                : new String[]{"colors_light.css", "markdown.css", "syntax.css", "font.css"};
        page.loadDataWithBaseURL("file:///android_asset/webview/",
                "<!DOCTYPE html><html data-color-mode=\"" + (night ? "dark" : "light") + "\"><head>"
                        + "<meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,"
                        + "initial-scale=1\">" + links(sheets) + "<style>" + look + "</style></head><body>"
                        + "<main class=\"markdown-body\" style=\"padding:16px\">" + body + "</main></body></html>",
                "text/html", "utf-8", null);

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(pad, pad, pad, pad);

        EditText query = new EditText(activity);
        query.setHint(I18n.tr("Find on page"));
        query.setSingleLine(true);
        query.setInputType(InputType.TYPE_CLASS_TEXT);
        query.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        query.setTextColor(text);
        query.setHintTextColor(text & 0x80FFFFFF);
        TextView count = new TextView(activity);
        count.setTextColor(text);
        count.setPadding(pad, 0, pad, 0);

        page.setFindListener((active, matches, done) ->
                count.setText(matches == 0 ? (query.length() == 0 ? "" : "0") : (active + 1) + "/" + matches));
        query.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int c, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() == 0) {
                    page.clearMatches();
                    count.setText("");
                } else {
                    page.findAllAsync(s.toString());
                }
            }
        });
        query.setOnEditorActionListener((view, action, event) -> {
            page.findNext(true);
            return true;
        });

        bar.addView(query, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        bar.addView(count);
        bar.addView(button(activity, "↑", text, () -> page.findNext(false)));
        bar.addView(button(activity, "↓", text, () -> page.findNext(true)));
        bar.addView(button(activity, "✕", text, dialog::dismiss));

        root.addView(bar);
        root.addView(page, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        dialog.setContentView(root);
        dialog.setOnDismissListener(d -> {
            page.stopLoading();
            page.destroy();
        });
        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialog.getWindow().setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                        | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        query.requestFocus();
    }

    /** A color resource of the app by name, or {@code fallback} when it has none. */
    private static int color(Context context, String name, int fallback) {
        int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
        return id == 0 ? fallback : context.getColor(id);
    }

    /** The link tags of the app's style sheets. */
    private static String links(String... sheets) {
        StringBuilder tags = new StringBuilder();
        for (String sheet : sheets) {
            tags.append("<link rel=\"stylesheet\" href=\"").append(sheet).append("\">");
        }
        return tags.toString();
    }

    /** A text button of the find bar. */
    private static TextView button(Context context, String label, int color, Runnable action) {
        TextView view = new TextView(context);
        view.setText(label);
        view.setTextColor(color);
        view.setTextSize(20);
        view.setGravity(Gravity.CENTER);
        int pad = Math.round(12 * context.getResources().getDisplayMetrics().density);
        view.setPadding(pad, pad, pad, pad);
        view.setOnClickListener(v -> action.run());
        return view;
    }
}
