package com.anime.witcher;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Built-in manga reader.
 *
 * The stock app has no manga reader of its own: every chapter is handed to the external
 * "AW Player" app through an explicit Intent (chapter pages in the {@code images} string
 * array list extra). When AW Player is missing that Intent throws and the app shows the
 * "install AW Player" dialog.
 *
 * This class is installed as the replacement for those {@code startActivity} calls. When the
 * Intent targets AW Player it renders the chapter pages inside the app in a full-screen
 * WebView; every other Intent is forwarded to the original {@code startActivity}.
 */
public final class MangaReader {
    private static final String TAG = "WitcherMangaReader";
    private static final String AW_PLAYER = "awystudio.awplayer";

    private static Dialog current;
    private static WebView currentView;

    private MangaReader() {
    }

    /** Replacement for {@code Context.startActivity(Intent)} used by the manga call sites. */
    public static void start(Object source, Intent intent) {
        Context context = resolveContext(source);
        if (context == null || intent == null) {
            return;
        }
        if (!isAwPlayerIntent(intent)) {
            try {
                if (!(context instanceof Activity)) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                context.startActivity(intent);
            } catch (RuntimeException error) {
                Log.w(TAG, "Could not forward intent", error);
            }
            return;
        }
        ArrayList<String> images = readImages(intent);
        if (images.isEmpty()) {
            Log.w(TAG, "Chapter has no pages");
            return;
        }
        show(context, images, intent.getStringExtra("manga_name"),
                intent.getStringExtra("chapter_name"));
    }

    /** Resolves an Activity context from an Activity, Fragment or ContextWrapper. */
    private static Context resolveContext(Object source) {
        if (source instanceof Context) {
            return (Context) source;
        }
        if (source == null) {
            return null;
        }
        try {
            java.lang.reflect.Method method = source.getClass().getMethod("getActivity");
            Object activity = method.invoke(source);
            if (activity instanceof Context) {
                return (Context) activity;
            }
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Method method = source.getClass().getMethod("getContext");
            Object context = method.invoke(source);
            if (context instanceof Context) {
                return (Context) context;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isAwPlayerIntent(Intent intent) {
        android.content.ComponentName component = intent.getComponent();
        if (component == null) {
            return false;
        }
        String className = component.getClassName();
        String packageName = component.getPackageName();
        return (className != null && className.contains(AW_PLAYER))
                || (packageName != null && packageName.contains(AW_PLAYER));
    }

    @SuppressWarnings("unchecked")
    private static ArrayList<String> readImages(Intent intent) {
        ArrayList<String> images = new ArrayList<>();
        try {
            ArrayList<String> extra = intent.getStringArrayListExtra("images");
            if (extra == null) {
                return images;
            }
            for (String page : extra) {
                if (page != null && !page.isEmpty()) {
                    images.add(page);
                }
            }
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not read chapter pages", error);
        }
        return images;
    }

    private static void show(Context context, List<String> images, String mangaName, String chapterName) {
        Activity activity = context instanceof Activity ? (Activity) context
                : context instanceof android.content.ContextWrapper
                ? findActivity((android.content.ContextWrapper) context) : null;
        if (activity == null) {
            Log.w(TAG, "No activity to host the reader");
            return;
        }
        if (activity.isFinishing() || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
            return;
        }
        dismiss();

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
        }
        dialog.setCanceledOnTouchOutside(false);
        dialog.setOnKeyListener((d, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                dismiss();
                return true;
            }
            return false;
        });

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(Color.BLACK);

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(Color.BLACK);
        bar.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 8), dp(activity, 8));

        TextView title = new TextView(activity);
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        String label = chapterName != null && !chapterName.isEmpty() ? chapterName
                : mangaName != null && !mangaName.isEmpty() ? mangaName : "Manga";
        title.setText(label);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        title.setPadding(0, 0, dp(activity, 12), 0);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button close = new Button(activity);
        close.setText("Close");
        close.setAllCaps(false);
        close.setMinWidth(0);
        close.setMinimumWidth(0);
        close.setPadding(dp(activity, 16), dp(activity, 4), dp(activity, 16), dp(activity, 4));
        close.setOnClickListener(v -> dismiss());
        bar.addView(close, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        WebView view = new WebView(activity) {
            @Override
            public boolean onKeyDown(int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    dismiss();
                    return true;
                }
                return super.onKeyDown(keyCode, event);
            }
        };
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setSupportZoom(true);
        if (Build.VERSION.SDK_INT >= 21) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
        view.setBackgroundColor(Color.BLACK);
        column.addView(view, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        dialog.setContentView(column);
        dialog.setOnShowListener(d -> {
            Window shown = dialog.getWindow();
            if (shown != null) {
                shown.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT);
            }
        });
        try {
            dialog.show();
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not show the manga reader", error);
            destroyView(view);
            return;
        }
        Window shown = dialog.getWindow();
        if (shown != null) {
            shown.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
        }
        view.post(() -> {
            Window again = dialog.getWindow();
            if (again != null) {
                again.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT);
            }
            view.loadDataWithBaseURL(null, buildHtml(images), "text/html", "utf-8", null);
        });
        current = dialog;
        currentView = view;
        Log.i(TAG, "Reader opened with " + images.size() + " pages");
    }

    private static Activity findActivity(android.content.ContextWrapper wrapper) {
        if (wrapper instanceof Activity) {
            return (Activity) wrapper;
        }
        if (wrapper.getBaseContext() instanceof android.content.ContextWrapper) {
            return findActivity((android.content.ContextWrapper) wrapper.getBaseContext());
        }
        return null;
    }

    private static String buildHtml(List<String> images) {
        StringBuilder html = new StringBuilder(4096);
        html.append("<!doctype html><html><head><meta name=\"viewport\" ")
                .append("content=\"width=device-width,initial-scale=1\">")
                .append("<style>html,body{margin:0;padding:0;background:#000}")
                .append("img{display:block;width:100%;height:auto;margin:0 auto}</style>")
                .append("</head><body>");
        for (String image : images) {
            html.append("<img src=\"").append(escape(image)).append("\" onerror=\"void 0\">");
        }
        html.append("</body></html>");
        return html.toString();
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("\"", "&quot;")
                .replace("<", "&lt;").replace(">", "&gt;");
    }

    private static void dismiss() {
        Dialog dialog = current;
        WebView view = currentView;
        current = null;
        currentView = null;
        if (dialog != null) {
            try {
                dialog.dismiss();
            } catch (RuntimeException ignored) {
            }
        }
        if (view != null) {
            destroyView(view);
        }
    }

    private static void destroyView(WebView view) {
        try {
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent != null) {
                parent.removeView(view);
            }
        } catch (RuntimeException ignored) {
        }
        try {
            view.stopLoading();
            view.loadUrl("about:blank");
            view.removeAllViews();
            view.destroy();
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not release the reader view", error);
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
