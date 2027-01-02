package io.github.forsigh.waze.extension.audioapps.radars;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.webkit.DownloadListener;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Lufop's page inside the app: once the driver has passed the site's own check, its free zip is fetched and goes straight
 * to the import. The check is never answered in their place, and a file can still be chosen by hand.
 *
 * Also used in Google Maps (maps/apply.py). No lambdas: see maps/MoreCameras.java.
 */
final class LufopPage {
    static final String PAGE = "https://lufop.net/telechargement-radars-asc-csv/";
    /** Follows the page's own link to the free ASC zip. Not there, as on the site's check: nothing happens. */
    static final String FOLLOW = "(function(){var a=document.querySelector('a[href$=\"?file_id=32\"]');"
            + "if(a)location.href=a.href;return !!a})()";
    private static final int MAX_BYTES = 30_000_000, STEP_MS = 300, TIMEOUT_MS = 90_000;

    /** What to do with the zip; called on the main thread. */
    interface Taker {
        void take(InputStream zip);
    }

    /** From the tap on the row to the end of the page: redrawing the settings now would close it. */
    static boolean busy;
    private static boolean page;

    private LufopPage() {
    }

    private static String text(String en, String fr) {
        return BlitzerSettings.text(en, fr);
    }

    /** The tap on the Lufop row. */
    static void ask(final Activity activity, String status, final Runnable choose, final Taker taker) {
        busy = true;
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Lufop")
                .setMessage(status + "\n\n" + text(
                        "Update opens lufop.net here: answer its check if it asks for one, and the zones are imported by themselves.",
                        "« Mettre à jour » ouvre lufop.net ici : réponds à sa vérification s'il la demande, et les zones s'importent toutes seules."))
                .setNeutralButton(text("Choose a file", "Choisir un fichier"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        choose.run();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        busy = page;
                    }
                })
                .setPositiveButton(text("Update", "Mettre à jour"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            page = true;
                            new Page(activity, taker).open();
                        } catch (Throwable t) { // no WebView on this phone
                            page = false;
                            browser(activity);
                        }
                    }
                })
                .show();
    }

    /** When the page does not work in here: the phone's browser, then "Choose a file". */
    private static void browser(Activity activity) {
        try {
            Toast.makeText(activity, text("Download the zip here, then come back: Lufop, Choose a file.",
                    "Télécharge le zip ici, puis reviens : Lufop, Choisir un fichier."), Toast.LENGTH_LONG).show();
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(PAGE)));
        } catch (Throwable ignored) { // no browser
        }
    }

    /** The script that fetches {@code url} as the page itself would, and leaves it in window.lufopZip. */
    static String fetch(String url) {
        return "window.lufopZip='';fetch(" + quote(url) + ",{credentials:'include'})"
                + ".then(function(r){if(!r.ok)throw 0;return r.blob()})"
                + ".then(function(b){if(b.size>" + MAX_BYTES + ")throw 0;var f=new FileReader();"
                + "f.onload=function(){window.lufopZip=f.result};f.readAsDataURL(b)})"
                + ".catch(function(){window.lufopZip='!'});0";
    }

    /** {@code s} as a string of a script. Everything but plain characters is written as its code. */
    static String quote(String s) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c < 128 && (Character.isLetterOrDigit(c) || "-._~:/?#[]@!$&()*+,;=%".indexOf(c) >= 0)) out.append(c);
            else out.append(String.format(java.util.Locale.ROOT, "\\u%04x", (int) c));
        }
        return out.append('"').toString();
    }

    /** The base64 in the script's answer, such as "data:application/zip;base64,UEsD": null when it is no zip. */
    static String zipOf(String answer) {
        int at = answer.indexOf(";base64,");
        if (at < 0) return null;
        String data = answer.substring(at + 8).replace("\\", "").replace("\"", "");
        return data.startsWith("UEsD") ? data : null; // "PK", how every zip begins
    }

    private static final class Page extends WebViewClient
            implements DownloadListener, ValueCallback<String>, Runnable, DialogInterface.OnDismissListener, DialogInterface.OnKeyListener {
        private final Handler main = new Handler(Looper.getMainLooper());
        private final Activity activity;
        private final Taker taker;
        private final Dialog dialog;
        private final WebView web;
        private final TextView line;
        private long until;
        private boolean closed, followed;

        Page(Activity activity, Taker taker) {
            this.activity = activity;
            this.taker = taker;
            dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
            web = new WebView(activity);
            line = new TextView(activity);
        }

        void open() {
            web.getSettings().setJavaScriptEnabled(true); // the site's check needs it
            web.getSettings().setDomStorageEnabled(true);
            web.getSettings().setAllowFileAccess(false);
            web.getSettings().setAllowContentAccess(false);
            web.setWebViewClient(this);
            web.setDownloadListener(this);

            int pad = Math.round(12 * activity.getResources().getDisplayMetrics().density);
            line.setPadding(pad, pad, pad, pad);
            line.setText(text("The zip comes by itself after the site's check. If not: Zones de danger Europe ASC, Télécharger.",
                    "Le zip vient tout seul après la vérification du site. Sinon : Zones de danger Europe ASC, Télécharger."));
            LinearLayout all = new LinearLayout(activity);
            all.setOrientation(LinearLayout.VERTICAL);
            all.setFitsSystemWindows(true);
            all.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            all.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            dialog.setContentView(all);
            dialog.setOnDismissListener(this);
            dialog.setOnKeyListener(this);
            dialog.show();
            web.loadUrl(PAGE);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            if (closed || followed || !url.startsWith(PAGE)) return;
            web.evaluateJavascript(FOLLOW, new ValueCallback<String>() {
                @Override
                public void onReceiveValue(String found) {
                    followed |= "true".equals(found); // once: after that, the driver taps
                }
            });
        }

        /** Only Lufop's own pages in here; the rest, such as an advertisement, opens in the browser. */
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (!request.isForMainFrame() || lufop(request.getUrl())) return false;
            try {
                if (request.hasGesture()) activity.startActivity(new Intent(Intent.ACTION_VIEW, request.getUrl()));
            } catch (Throwable ignored) {
            }
            return true;
        }

        private static boolean lufop(Uri url) {
            String host = url.getHost();
            return "https".equals(url.getScheme()) && host != null && (host.equals("lufop.net") || host.endsWith(".lufop.net"));
        }

        @Override
        public void onDownloadStart(String url, String agent, String disposition, String type, long length) {
            if (until != 0 || closed) return;
            line.setText(text("Lufop: downloading…", "Lufop : téléchargement…"));
            until = System.currentTimeMillis() + TIMEOUT_MS;
            web.evaluateJavascript(fetch(url), null);
            main.postDelayed(this, STEP_MS);
        }

        @Override
        public void run() {
            if (!closed) web.evaluateJavascript("window.lufopZip||''", this);
        }

        @Override
        public void onReceiveValue(String answer) {
            if (closed) return;
            boolean nothing = answer == null || answer.equals("null") || answer.equals("\"\"");
            if (nothing && System.currentTimeMillis() < until) {
                main.postDelayed(this, STEP_MS);
                return;
            }
            String zip = nothing ? null : zipOf(answer);
            dialog.dismiss();
            if (zip == null) browser(activity);
            else taker.take(new ByteArrayInputStream(Base64.decode(zip, Base64.DEFAULT)));
        }

        @Override
        public boolean onKey(DialogInterface d, int key, KeyEvent event) {
            if (key != KeyEvent.KEYCODE_BACK || !web.canGoBack()) return false;
            if (event.getAction() == KeyEvent.ACTION_UP) web.goBack();
            return true;
        }

        @Override
        public void onDismiss(DialogInterface d) {
            closed = true;
            busy = page = false;
            main.removeCallbacks(this);
            web.destroy();
        }
    }
}
