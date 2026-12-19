package app.template.extension.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Native bridge exposed as {@code window.MorpheTools} inside Amazon's WebView so Saved items,
 * BYOK AI requests (bypassing WebView CSP), Settings, and PDP Product Tools share the exact
 * same storage and native UI as the other three apps.
 */
final class MorpheToolsBridge {

    private static final java.util.Map<WebView, KbListener> LISTENERS =
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<WebView, KbListener>());

    private final WebView webView;
    private int lastVisDp = -1;

    MorpheToolsBridge(WebView webView) {
        this.webView = webView;
        attachKeyboardListener(webView);
    }

    private static int computeVisibleHeightDp(WebView target, android.view.View decor) {
        android.graphics.Rect visible = new android.graphics.Rect();
        decor.getWindowVisibleDisplayFrame(visible);
        android.graphics.Rect wvVisible = new android.graphics.Rect();
        int[] loc = new int[2];
        target.getLocationOnScreen(loc);
        int bottom = target.getGlobalVisibleRect(wvVisible)
            ? Math.min(wvVisible.bottom, visible.bottom)
            : visible.bottom;
        int visPx = Math.max(0, bottom - loc[1]);
        float density = target.getResources().getDisplayMetrics().density;
        return density > 0f ? Math.round(visPx / density) : visPx;
    }

    private void attachKeyboardListener(final WebView wv) {
        final Activity act = activityOf(wv.getContext());
        if (act == null || act.getWindow() == null) return;
        final android.view.View decor = act.getWindow().getDecorView();
        KbListener prev = LISTENERS.remove(wv);
        if (prev != null) prev.detach();
        KbListener listener = new KbListener(wv, decor, this);
        LISTENERS.put(wv, listener);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }

    private static final class KbListener implements android.view.ViewTreeObserver.OnGlobalLayoutListener {
        private final java.lang.ref.WeakReference<WebView> wvRef;
        private final java.lang.ref.WeakReference<android.view.View> decorRef;
        private final java.lang.ref.WeakReference<MorpheToolsBridge> bridgeRef;

        KbListener(WebView wv, android.view.View decor, MorpheToolsBridge bridge) {
            this.wvRef = new java.lang.ref.WeakReference<>(wv);
            this.decorRef = new java.lang.ref.WeakReference<>(decor);
            this.bridgeRef = new java.lang.ref.WeakReference<>(bridge);
        }

        void detach() {
            android.view.View decor = decorRef.get();
            if (decor != null) {
                android.view.ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto.isAlive()) vto.removeOnGlobalLayoutListener(this);
            }
        }

        @Override public void onGlobalLayout() {
            WebView target = wvRef.get();
            MorpheToolsBridge bridge = bridgeRef.get();
            if (target == null || bridge == null || !target.isAttachedToWindow()) {
                detach();
                if (target != null) {
                    synchronized (LISTENERS) {
                        if (LISTENERS.get(target) == this) LISTENERS.remove(target);
                    }
                }
                return;
            }
            android.view.View decor = decorRef.get();
            if (decor == null) {
                detach();
                return;
            }
            int visDp = computeVisibleHeightDp(target, decor);
            if (visDp > 0 && visDp != bridge.lastVisDp) {
                bridge.lastVisDp = visDp;
                final int sendDp = visDp;
                target.post(new Runnable() {
                    @Override public void run() {
                        WebView t = wvRef.get();
                        if (t != null && t.isAttachedToWindow()) {
                            t.evaluateJavascript("window.__morpheKb&&window.__morpheKb(" + sendDp + ")", null);
                        }
                    }
                });
            }
        }
    }

    /** The remembered-filters URL for a fresh search page, or null (asked synchronously at install). */
    @JavascriptInterface
    public String amazonSavedUrl(String href) {
        try {
            return AmazonFilters.savedUrlFor(href);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** In-page href/filter report from the page script; applies the fallback redirect when asked. */
    @JavascriptInterface
    public void amazonPageState(final String href, final String labelsJson, final boolean initial) {
        final String redirect;
        try {
            redirect = AmazonFilters.handlePageState(href, labelsJson, initial);
        } catch (Throwable ignored) {
            return;
        }
        if (redirect != null) {
            webView.post(new Runnable() {
                @Override public void run() {
                    // The page may already be navigating to the same filters via location.replace.
                    AmazonFilters.Parsed current = AmazonFilters.parse(webView.getUrl());
                    AmazonFilters.Parsed target = AmazonFilters.parse(redirect);
                    if (current != null && target != null && target.key.equals(current.key)
                            && target.raw != null && target.raw.equals(current.raw)) return;
                    webView.loadUrl(redirect);
                }
            });
        }
    }

    /** Labels-only report (no page-state change): merges learned facet-value names. */
    @JavascriptInterface
    public void amazonLabels(String labelsJson) {
        try {
            AmazonFilters.noteLabels(labelsJson);
        } catch (Throwable ignored) {}
    }

    @JavascriptInterface
    public void openFilters() {
        webView.post(new Runnable() {
            @Override public void run() {
                Activity a = activityOf(webView.getContext());
                if (a == null) return;
                FilterPanel.show(a, new Runnable() {
                    @Override public void run() {
                        webView.evaluateJavascript(
                            "window.__morpheSort&&window.__morpheSort.refresh&&window.__morpheSort.refresh()",
                            null);
                    }
                });
            }
        });
    }

    @JavascriptInterface
    public int getVisibleHeightDp() {
        Activity act = activityOf(webView.getContext());
        if (act == null || act.getWindow() == null) return 0;
        return computeVisibleHeightDp(webView, act.getWindow().getDecorView());
    }

    @JavascriptInterface
    public boolean isAiEnabled() {
        return AiSettings.isAiEnabled(webView.getContext());
    }

    @JavascriptInterface
    public boolean hasAiKey() {
        return AiSettings.hasKey(webView.getContext());
    }

    @JavascriptInterface
    public boolean hasAiApiKey() {
        return AiSettings.hasApiKeyOnly(webView.getContext());
    }

    @JavascriptInterface
    public int savedCount() {
        return SavedStore.size(webView.getContext());
    }

    @JavascriptInterface
    public String getSavedJson() {
        JSONArray arr = new JSONArray();
        for (Product p : SavedStore.list(webView.getContext())) {
            try {
                arr.put(SavedStore.productToJson(p));
            } catch (Throwable ignored) {}
        }
        return arr.toString();
    }

    @JavascriptInterface
    public boolean isSaved(String id) {
        return SavedStore.contains(webView.getContext(), id);
    }

    @JavascriptInterface
    public boolean toggleSaved(String productJson) {
        try {
            Product p = SavedStore.productFromJson(new JSONObject(productJson));
            return p != null && SavedStore.toggle(webView.getContext(), p);
        } catch (Throwable ignored) {
            return false;
        }
    }

    @JavascriptInterface
    public void openSettings() {
        webView.post(new Runnable() {
            @Override public void run() {
                Activity a = activityOf(webView.getContext());
                if (a == null) return;
                SettingsSheet.show(a, new Runnable() {
                    @Override public void run() {
                        webView.evaluateJavascript(
                            "window.__morpheSort&&window.__morpheSort.refresh&&window.__morpheSort.refresh()",
                            null);
                    }
                });
            }
        });
    }

    @JavascriptInterface
    public void openPdpTools(final String url, final String productJson,
                             final String rankSummary, final String details) {
        webView.post(new Runnable() {
            @Override public void run() {
                Activity a = activityOf(webView.getContext());
                if (a == null) return;
                Product p = null;
                if (productJson != null && !productJson.isEmpty()) {
                    try {
                        p = SavedStore.productFromJson(new JSONObject(productJson));
                    } catch (Throwable ignored) {}
                }
                PdpToolsSheet.show(a, url, p, rankSummary, details);
            }
        });
    }

    @JavascriptInterface
    public boolean copyText(String label, String text) {
        try {
            android.content.ClipboardManager cb = (android.content.ClipboardManager)
                webView.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb == null) return false;
            cb.setPrimaryClip(android.content.ClipData.newPlainText(
                label == null ? "Morphe data" : label, text == null ? "" : text));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @JavascriptInterface
    public void askAi(final String requestId, final String itemsJson, final String query) {
        askAiScoped(requestId, itemsJson, query, false);
    }

    @JavascriptInterface
    public void askAiScoped(final String requestId, final String itemsJson, final String query, final boolean saved) {
        final Context ctx = webView.getContext();
        String missing = AiSettings.missingConfigMessage(ctx);
        if (missing != null) {
            openSettings();
            deliverAiReply(requestId, null, missing + ".");
            return;
        }
        List<Product> items = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(itemsJson);
            for (int i = 0; i < arr.length(); i++) {
                Product p = SavedStore.productFromJson(arr.optJSONObject(i));
                if (p != null) items.add(p);
            }
        } catch (Throwable ignored) {}

        AiSettings.Config cfg = AiSettings.load(ctx);
        int median = Ranker.medianCount(items);
        String prompt = AiClient.buildListPrompt(items, query, saved, cfg.responseMode, median);
        AiClient.ask(cfg, AiClient.systemPrompt(cfg.responseMode), prompt, new AiClient.Callback() {
            @Override public void onResult(String text, String error) {
                deliverAiReply(requestId, text, error);
            }
        });
    }

    private void deliverAiReply(final String requestId, final String text, final String error) {
        webView.post(new Runnable() {
            @Override public void run() {
                String js = "window.__morpheAiReply&&window.__morpheAiReply("
                    + JSONObject.quote(requestId == null ? "" : requestId) + ","
                    + (text == null ? "null" : JSONObject.quote(text)) + ","
                    + (error == null ? "null" : JSONObject.quote(error)) + ")";
                webView.evaluateJavascript(js, null);
            }
        });
    }

    private static Activity activityOf(Context ctx) {
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }
}
