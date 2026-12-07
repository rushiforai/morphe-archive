package io.github.zhou13.tradingview.local;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.List;

final class Quotes {
    private static final int PAGE_SIZE = 20;

    static void show(Context c, List<String> symbols, int start) {
        int end = Math.min(start + PAGE_SIZE, symbols.size());
        String title = LocalList.label(c, "Quotes", "行情") + "  " + (start + 1) + "–" + end + " / " + symbols.size();
        WebView view = new WebView(c);
        view.getSettings().setJavaScriptEnabled(true);
        view.getSettings().setAllowFileAccess(false);
        view.getSettings().setAllowContentAccess(false);
        view.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView web, WebResourceRequest request) {
                if (!request.isForMainFrame()) return false;
                android.net.Uri uri = request.getUrl();
                if ("https".equals(uri.getScheme()) && "www.tradingview.com".equals(uri.getHost())) {
                    c.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, uri));
                }
                return true;
            }
        });
        boolean dark = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        String html;
        try {
            JSONArray list = new JSONArray();
            for (String symbol : symbols.subList(start, end)) {
                list.put(new JSONObject().put("name", symbol).put("displayName", symbol));
            }
            JSONObject group = new JSONObject().put("name", LocalList.label(c, "Local", "本机")).put("symbols", list);
            JSONObject config = new JSONObject().put("width", "100%").put("height", "100%")
                    .put("locale", LocalList.label(c, "en", "zh_CN")).put("colorTheme", dark ? "dark" : "light")
                    .put("showSymbolLogo", false).put("symbolsGroups", new JSONArray().put(group));
            html = "<meta name='viewport' content='width=device-width, initial-scale=1'>"
                    + "<style>html,body,.tradingview-widget-container{height:100%;margin:0}"
                    + "body{background:" + (dark ? "#131722" : "#fff") + "}"
                    + ".tradingview-widget-container__widget{height:calc(100% - 24px)}"
                    + "a{font:13px sans-serif;color:#2962ff}</style><div class='tradingview-widget-container'>"
                    + "<div class='tradingview-widget-container__widget'></div><div class='tradingview-widget-copyright'>"
                    + "<a href='https://www.tradingview.com/markets/'>Market data by TradingView</a></div>"
                    + "<script src='https://s3.tradingview.com/external-embedding/embed-widget-market-quotes.js' async>"
                    + config.toString().replace("<", "\\u003c") + "</script></div>";
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        view.loadDataWithBaseURL("https://local-watchlist.invalid/", html, "text/html", "UTF-8", null);
        // The embedded widget uses percentage heights. Give the WebView a measured
        // viewport even while the asynchronous widget script is still loading.
        android.widget.FrameLayout viewport = new android.widget.FrameLayout(c);
        int height = Math.round(c.getResources().getDisplayMetrics().heightPixels * 0.58f);
        viewport.addView(view, new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, height));
        AlertDialog.Builder builder = LocalList.dialog(c).setTitle(title).setView(viewport)
                .setNeutralButton(LocalList.label(c, "List", "列表"), (d, w) -> LocalList.show(c));
        if (start > 0) builder.setNegativeButton(LocalList.label(c, "Previous", "上一页"),
                (d, w) -> show(c, symbols, start - PAGE_SIZE));
        if (end < symbols.size()) builder.setPositiveButton(LocalList.label(c, "Next", "下一页"),
                (d, w) -> show(c, symbols, end));
        AlertDialog dialog = builder.show();
        dialog.getWindow().setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.setOnDismissListener(d -> {
            view.stopLoading();
            viewport.removeView(view);
            view.destroy();
        });
    }
}
