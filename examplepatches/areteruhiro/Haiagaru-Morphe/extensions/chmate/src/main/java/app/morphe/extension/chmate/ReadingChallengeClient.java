package app.morphe.extension.chmate;

import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Keeps legacy native dialogs open until the Edge browser challenge actually completes. */
final class ReadingChallengeClient extends WebViewClient {
    static final String CHECK_PAGE = "JSON.stringify([document.title,!!document.querySelector('[id^=\"cf-chl\"],iframe[src*=\"challenges.cloudflare.com\"],form#challenge-form'),!!document.body&&document.body.innerText.trim().length>0])";
    private final WebViewClient nativeClient;
    private final boolean waitForVerification;
    private TextView status;
    private boolean failed;
    private boolean completed;
    private long navigation;
    private long verificationNavigation = -1;
    private int verificationAttempts;
    ReadingChallengeClient(WebView web,WebViewClient original,boolean waitForVerification){
        nativeClient=original;
        this.waitForVerification=waitForVerification;
        if(web.getParent() instanceof LinearLayout){
            LinearLayout parent=(LinearLayout)web.getParent();
            status=new TextView(web.getContext());
            int padding=(int)(12*web.getResources().getDisplayMetrics().density);
            status.setPadding(padding,padding,padding,padding);
            status.setText("確認ページを読み込んでいます…");
            status.setOnClickListener(v->web.reload());
            parent.addView(status,parent.indexOfChild(web),new LinearLayout.LayoutParams(-1,-2));
        }
    }
    private void message(String text){if(status!=null)status.setText(text);}
    @Override public void onPageStarted(WebView web,String url,android.graphics.Bitmap icon){
        navigation++;failed=false;completed=false;verificationNavigation=-1;verificationAttempts=0;
        message("サイト上で確認を完了してください。ここをタップすると再読み込みします。");
        nativeClient.onPageStarted(web,url,icon);
    }
    @Override public void onReceivedHttpError(WebView web,WebResourceRequest request,WebResourceResponse response){
        if(request.isForMainFrame()){
            int statusCode=response.getStatusCode();
            String url=request.getUrl()==null?null:request.getUrl().toString();
            // Cloudflare may serve its interactive browser challenge with HTTP 403.
            // Do not poison that document's navigation: a challenge iframe can
            // finish in place without another main-frame onPageStarted callback.
            boolean edgeRead=ReadingAuthRules.isPage(url)
                    ||ReadingAuthRules.isReadingRequest(url,request.getMethod());
            if(edgeRead&&(statusCode==403||statusCode==429)){
                message("CloudflareからHTTP "+statusCode+"が返りました。確認画面が表示されている場合は、画面上で認証を完了してください。");
                return;
            }
            failed=true;
            message("サイトの確認が必要です（HTTP "+statusCode+"）。確認画面を操作してください。タップで再読み込み。");
        }
        nativeClient.onReceivedHttpError(web,request,response);
    }
    @Override public void onReceivedError(WebView web,WebResourceRequest request,android.webkit.WebResourceError error){
        if(request.isForMainFrame()){
            failed=true;
            message("確認ページを読み込めませんでした。接続を確認して、ここをタップで再読み込み。");
        }
        nativeClient.onReceivedError(web,request,error);
    }
    @Override public void onReceivedSslError(WebView web,android.webkit.SslErrorHandler handler,android.net.http.SslError error){
        failed=true;handler.cancel();message("証明書を確認できないため接続を停止しました。");
    }
    @Override public void onPageFinished(WebView web,String url){
        if(!waitForVerification){
            if(ReadingAuthRules.isPage(url)) ReadingAuth.challengeFinished(web,url);
            nativeClient.onPageFinished(web,url);
            return;
        }
        // 191/226 treat every finished WebView load as a completed challenge
        // and immediately close their dialog. A Cloudflare 403 page also fires
        // onPageFinished, so only forward the callback after the challenge page
        // has been replaced by a populated, non-challenge document with a
        // clearance cookie. 242 performs this check in its native dialog.
        if(!ReadingAuthRules.isPage(url)||failed||completed)return;
        long generation=navigation;
        if(verificationNavigation==generation)return;
        verificationNavigation=generation;
        verificationAttempts=0;
        verifyChallenge(web,url,generation);
    }

    private void verifyChallenge(WebView web,String url,long generation){
        if(failed||completed||generation!=navigation||!url.equals(web.getUrl())||!web.isAttachedToWindow())return;
        if(++verificationAttempts>180){
            message("認証の完了を確認できませんでした。画面をタップして再読み込みしてください。");
            return;
        }
        // Cloudflare can set cf_clearance from its challenge iframe without a
        // second main-frame onPageFinished callback. Keep checking this single
        // navigation so the 191/226 native dialog closes only after success.
        if(!ReadingAuth.hasClearance(url)){
            web.postDelayed(()->verifyChallenge(web,url,generation),500);
            return;
        }
        web.evaluateJavascript(CHECK_PAGE,value->{
            if(failed||generation!=navigation||!url.equals(web.getUrl())||!web.isAttachedToWindow())return;
            if(verified(value)){
                completed=true;
                ReadingAuth.challengeFinished(web,url);
                nativeClient.onPageFinished(web,url);
            }else{
                web.postDelayed(()->verifyChallenge(web,url,generation),500);
            }
        });
    }

    static boolean verified(String value) {
        if (value == null) return false;
        try {
            Object decoded = new org.json.JSONTokener(value).nextValue();
            org.json.JSONArray page = new org.json.JSONArray(String.valueOf(decoded));
            return !ReadingAuthRules.challengeTitle(page.optString(0))
                    && !page.optBoolean(1, true)
                    && page.optBoolean(2, false);
        } catch (org.json.JSONException invalid) {
            return false;
        }
    }
}
