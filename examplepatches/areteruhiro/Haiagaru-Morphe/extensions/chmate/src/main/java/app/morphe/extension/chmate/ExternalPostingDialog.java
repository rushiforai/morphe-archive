package app.morphe.extension.chmate;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.net.Uri;
import android.os.PersistableBundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import org.json.JSONObject;

/** Opens the site's own reply form and lets the user submit it. */
final class ExternalPostingDialog {
    static final String TANUKI_LABEL = "たぬき板の公式投稿フォームを開く";
    static final String LABEL = "公式投稿フォームを開く";
    private static final Map<Object, Binding> EDITORS = new WeakHashMap<>();

    static SiteBoardProtocol.Board replyTarget(String address) {
        try {
            SiteBoardProtocol.Board board = SiteBoardProtocol.address(address);
            return board.thread == null ? null : board;
        } catch (java.io.IOException | RuntimeException invalid) {
            return null;
        }
    }

    private static final class Binding {
        final WeakReference<View> root;
        final WeakReference<EditText> draft;
        final SiteBoardProtocol.Board board;
        final String page;
        final String label;
        boolean open;

        Binding(View root, EditText draft, SiteBoardProtocol.Board board) {
            this.root = new WeakReference<>(root);
            this.draft = new WeakReference<>(draft);
            this.board = board;
            page = board.replyFormUrl(board.thread);
            label = TanukiProtocol.KIND.equals(board.kind) ? TANUKI_LABEL : LABEL;
        }
    }

    static void bind(Object fragment, Object model, View root, EditText draft, SiteBoardProtocol.Board board) {
        Binding binding = new Binding(root, draft, board);
        EDITORS.put(fragment, binding);
        EDITORS.put(model, binding);
    }

    static boolean intercept(Object owner) {
        Binding binding = EDITORS.get(owner);
        if (binding == null || !TanukiProtocol.KIND.equals(binding.board.kind)) return false;
        return show(binding);
    }

    static boolean show(Object owner) {
        Binding binding = EDITORS.get(owner);
        return binding != null && show(binding);
    }

    private static boolean show(Binding binding) {
        View root = binding.root.get();
        EditText draft = binding.draft.get();
        if (root == null || draft == null || !root.isAttachedToWindow()) return false;
        return open(binding, root, draft);
    }

    private static boolean open(Binding binding, View button, EditText draft) {
        if (binding.open) return true;
        Activity activity = Haiagaru.toolbarActivity(button.getContext());
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        String page = binding.page;
        String origin = BoardAuthRules.origin(page);
        if (origin.isEmpty()) return false;
        SiteBoardProtocol.Board board = binding.board;
        String body = draft.getText().toString();

        WebView web = new WebView(activity);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(web, false);
        String[] pickerToken = new String[1];
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, android.webkit.ValueCallback<Uri[]> callback,
                                                       FileChooserParams params) {
                if (!binding.open || !page.equals(view.getUrl())) return false;
                SitePostingImageActivity.finishWebPicker(pickerToken[0], null);
                pickerToken[0] = SitePostingImageActivity.openWebPicker(activity, callback);
                return true;
            }
        });
        web.setWebViewClient(new WebViewClient() {
            private boolean seeded;
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                String path = url.getPath();
                if (TanukiProtocol.KIND.equals(board.kind) && !request.isForMainFrame()
                        && sameOrigin(url) && path != null && path.startsWith("/test/ad/"))
                    return new WebResourceResponse("text/plain", "UTF-8", new ByteArrayInputStream(new byte[0]));
                return null;
            }
            @Override public void onPageFinished(WebView view, String url) {
                if (!binding.open || seeded || !page.equals(url)) return;
                String script = formScript(origin, board, body);
                view.evaluateJavascript(script, applied -> {
                    if (binding.open && "true".equals(applied)) seeded = true;
                });
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return request.isForMainFrame() && !sameOrigin(request.getUrl());
            }
            @SuppressWarnings("deprecation")
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return !sameOrigin(Uri.parse(url));
            }
            private boolean sameOrigin(Uri target) {
                return origin.equals(BoardAuthRules.origin(target.toString()));
            }
        });
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(binding.label)
                .setView(web)
                .setNegativeButton("閉じる", null)
                .setNeutralButton("本文をコピー", null)
                .setPositiveButton("スマホのブラウザで開く", null)
                .create();
        dialog.setOnDismissListener(ignored -> {
            binding.open = false;
            SitePostingImageActivity.finishWebPicker(pickerToken[0], null);
            web.stopLoading();
            if (web.getParent() instanceof ViewGroup) ((ViewGroup) web.getParent()).removeView(web);
            web.destroy();
        });
        binding.open = true;
        dialog.show();
        if (dialog.getWindow() != null) {
            android.graphics.Rect bounds = new android.graphics.Rect();
            activity.getWindow().getDecorView().getWindowVisibleDisplayFrame(bounds);
            int height = bounds.height();
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    height > 0 ? (int) (height * .9f) : ViewGroup.LayoutParams.MATCH_PARENT);
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> copy(activity, draft));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            dialog.dismiss();
            ExternalBoardAuth.openBrowser(activity, page);
        });
        web.loadUrl(page);
        return true;
    }

    static String formScript(String origin, SiteBoardProtocol.Board board, String draft) {
        String id = JSONObject.quote(board.thread);
        String locate;
        switch (board.kind) {
            case TanukiProtocol.KIND:
                locate = "const f=document.querySelector('form#form1');"
                        + "if(!f||f.method!=='post')return false;const a=new URL(f.action),e=f.elements;"
                        + "if(a.origin!==location.origin||a.pathname!=='/test/bbs.cgi'||a.searchParams.get('guid')!=='on'"
                        + "||!e.bbs||e.bbs.value!==" + JSONObject.quote(board.path)
                        + "||!e.key||e.key.value!==" + id + ")return false;const input=e.MESSAGE;";
                break;
            case "animanch":
                locate = "const f=document.querySelector('#resform'),tid=f&&f.querySelector('#upform [name=thread]');"
                        + "if(!tid||tid.value!==" + id + "||!f.querySelector('#respost'))return false;"
                        + "const input=f.querySelector('#formarea textarea[name=text]');"
                        + "if(input&&!input.getClientRects().length){const toggle=f.querySelector('.openform.res');"
                        + "if(toggle)toggle.click();}";
                break;
            case "bakusai":
                StringBuilder checks = new StringBuilder();
                for (String segment : board.path.split("/")) {
                    String[] field = segment.split("=", 2);
                    String element = "e[" + JSONObject.quote(field[0]) + "]";
                    checks.append("||!").append(element).append("||").append(element)
                            .append(".value!==").append(JSONObject.quote(field[1]));
                }
                locate = "const f=document.querySelector('form#ajax_directForm,form#imgForm');"
                        + "if(!f||f.method!=='post')return false;const a=new URL(f.action),e=f.elements;"
                        + "if(a.origin!==location.origin||a.pathname.indexOf('/thr_cp/')!==0||!e.tid||e.tid.value!=="
                        + id + checks + ")return false;const input=e.body;";
                break;
            case "futaba":
                locate = "const f=document.querySelector('form#fm');"
                        + "if(!f||f.method!=='post')return false;const a=new URL(f.action),e=f.elements;"
                        + "if(a.origin!==location.origin||a.pathname!==" + JSONObject.quote("/" + board.path + "/futaba.php")
                        + "||!e.mode||e.mode.value!=='regist'||!e.resto||e.resto.value!==" + id
                        + ")return false;const input=e.com;";
                break;
            default:
                return "false";
        }
        String layout = TanukiProtocol.KIND.equals(board.kind)
                ? "for(let p=f.parentElement;p;p=p.parentElement)p.classList.add('haiagaru-form-path');"
                    + "style.textContent+='.haiagaru-form-path > :not(.haiagaru-form-path):not(#form1)"
                    + "{display:none!important}body{padding:8px!important;margin:0!important}';"
                : "";
        return "(()=>{if(location.origin!==" + JSONObject.quote(origin) + ")return false;"
                + "if(document.getElementById('haiagaru-reply-style'))return true;" + locate
                + "if(!input||input.tagName!=='TEXTAREA')return false;"
                + "if(!input.value)input.value=" + JSONObject.quote(draft) + ";"
                + "f.classList.add('haiagaru-reply-form');"
                + "const style=document.createElement('style');style.id='haiagaru-reply-style';"
                + "style.textContent='.haiagaru-reply-form textarea{width:100%;min-height:7em;box-sizing:border-box}"
                + ".haiagaru-reply-form button[type=submit],.haiagaru-reply-form input[type=submit],"
                + ".haiagaru-reply-form #respost{min-height:48px}"
                + ".haiagaru-reply-form ins.adsbygoogle,#resform #formad,#resform [data-cptid]"
                + "{display:none!important}';" + layout
                + "document.head.appendChild(style);f.scrollIntoView({block:'start'});return true;})()";
    }

    private static void copy(Activity activity, EditText draft) {
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null || draft.length() == 0) return;
        ClipData clip = ClipData.newPlainText("投稿本文", draft.getText().toString());
        PersistableBundle extras = new PersistableBundle();
        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
        clip.getDescription().setExtras(extras);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(activity, "本文をコピーしました。公式フォームに貼り付けてください。", Toast.LENGTH_SHORT).show();
    }

    private ExternalPostingDialog() {}
}
