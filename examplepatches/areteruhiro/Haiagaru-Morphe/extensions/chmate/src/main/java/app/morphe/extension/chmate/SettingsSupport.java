package app.morphe.extension.chmate;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Typeface;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.util.Linkify;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** One local introduction, independent of exported preferences and NG-sharing consent. */
final class SettingsSupport {
    static final String URL="https://jbbs.shitaraba.net/computer/45040/";
    private static final String FAQ_URL="https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/faq.md";
    private static final String GUIDE_URL="https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/yome.md";
    private static final String GUIDE_RAW_URL="https://raw.githubusercontent.com/areteruhiro/Haiagaru-Morphe/master/docs/yome.md";
    private static final String GUIDE_PREFS="haiagaru.support-guide";
    static void offer(Activity activity,Runnable next){
        android.content.SharedPreferences prefs=activity.getSharedPreferences("haiagaru.settings-introduction",0);
        if(prefs.getBoolean("supportOffered",false)){next.run();return;}
        if(activity.isFinishing()||activity.isDestroyed())return;
        boolean[] opened={false};
        HaiagaruDialog dialog=new HaiagaruDialog.Builder(activity).setTitle("Haiagaruのサポート板")
            .setMessage("不具合の報告や使い方の相談は、したらばのサポート板をご利用ください。")
            .setPositiveButton("サポート板を開く",(d,w)->{opened[0]=true;activity.startActivity(intent(activity));})
            .setNegativeButton("閉じる",null).create();
        dialog.setOnDismissListener(d->{if(!opened[0]&&!activity.isFinishing()&&!activity.isDestroyed())next.run();});
        dialog.show();prefs.edit().putBoolean("supportOffered",true).apply();
    }
    static Intent intent(Activity activity){return new Intent(Intent.ACTION_VIEW,Uri.parse(URL)).setClass(activity,OpenUrlActivity.class);}
    static void showGuide(Activity activity) {
        if(activity==null||activity.isFinishing()||activity.isDestroyed())return;
        android.content.Context context=SettingsTabUi.context(activity);
        int pad=Math.round(16*context.getResources().getDisplayMetrics().density);
        LinearLayout content=new LinearLayout(context);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(pad,pad,pad,pad);
        TextView status=new TextView(context);status.setText("GitHubから最新の案内を確認しています…");content.addView(status);
        TextView source=new TextView(context);source.setText("原文（GitHub）を開く：\n"+GUIDE_URL);source.setTextColor(0xff448aff);Linkify.addLinks(source,Linkify.WEB_URLS);source.setMovementMethod(LinkMovementMethod.getInstance());
        LinearLayout.LayoutParams sourceParams=new LinearLayout.LayoutParams(-1,-2);sourceParams.topMargin=pad/2;sourceParams.bottomMargin=pad/2;content.addView(source,sourceParams);
        TextView body=new TextView(context);body.setTextSize(15);body.setTextIsSelectable(true);body.setAutoLinkMask(Linkify.WEB_URLS);body.setMovementMethod(LinkMovementMethod.getInstance());body.setLineSpacing(Math.round(2*context.getResources().getDisplayMetrics().density),1f);content.addView(body,new LinearLayout.LayoutParams(-1,-2));
        ScrollView scroll=new ScrollView(context);scroll.setFillViewport(false);scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        String bundled=readBundledGuide(activity);
        android.content.SharedPreferences prefs=activity.getSharedPreferences(GUIDE_PREFS,0);
        String cached=prefs.getString("markdown",null);
        final String[] shown={validGuide(cached)?cached:bundled};
        body.setText(formatGuide(context,shown[0]));
        status.setText(validGuide(cached)?"保存済みの案内を表示しています。最新版を確認しています…":"同梱した案内を表示しています。最新版を確認しています…");
        HaiagaruDialog dialog=new HaiagaruDialog.Builder(activity).setTitle("サポート板の使い方")
            .setView(scroll).setNegativeButton("閉じる",null)
            .setNeutralButton("すべてコピー",(d,w)->{
                ClipboardManager clipboard=(ClipboardManager)activity.getSystemService(Activity.CLIPBOARD_SERVICE);
                if(clipboard!=null){clipboard.setPrimaryClip(ClipData.newPlainText("Haiagaru サポート案内",shown[0]));Toast.makeText(activity,"案内をコピーしました。",Toast.LENGTH_SHORT).show();}
            }).setPositiveButton("サポート板を開く",(d,w)->activity.startActivity(intent(activity))).create();
        dialog.show();
        Thread worker=new Thread(()->{
            try{
                String latest=fetchGuide();
                prefs.edit().putString("markdown",latest).apply();
                activity.runOnUiThread(()->{
                    if(activity.isFinishing()||activity.isDestroyed()||!dialog.isShowing())return;
                    shown[0]=latest;body.setText(formatGuide(context,latest));
                    status.setText("GitHubの最新案内を表示しています。長押し選択または「すべてコピー」で文章をコピーできます。");
                });
            }catch(Exception error){
                activity.runOnUiThread(()->{
                    if(activity.isFinishing()||activity.isDestroyed()||!dialog.isShowing())return;
                    status.setText("GitHubから取得できないため、同梱または保存済みの案内を表示しています。");
                });
            }
        },"Haiagaru-support-guide");worker.setDaemon(true);worker.start();
    }
    private static String readBundledGuide(Activity activity){
        try(InputStream input=activity.getAssets().open("haiagaru-support-guide.md");ByteArrayOutputStream output=new ByteArrayOutputStream()){
            byte[] buffer=new byte[4096];int count;while((count=input.read(buffer))!=-1){if(output.size()+count>256*1024)break;output.write(buffer,0,count);}return output.toString(StandardCharsets.UTF_8.name());
        }catch(Exception missing){return "不具合の報告は「bug」、機能要望は「feat」と記載し、現在の状態・期待する動作・HaiagaruとChMateのバージョンを添えてください。\n\nGitHubから案内を取得できませんでした。下の原文URLを開いて確認してください。";}
    }
    private static String fetchGuide()throws Exception{
        HttpURLConnection connection=(HttpURLConnection)new URL(GUIDE_RAW_URL).openConnection();connection.setConnectTimeout(8000);connection.setReadTimeout(12000);connection.setInstanceFollowRedirects(false);connection.setRequestProperty("Accept","text/plain");
        try{if(connection.getResponseCode()!=200)throw new java.io.IOException("GitHubの応答を取得できません");try(InputStream input=connection.getInputStream();ByteArrayOutputStream output=new ByteArrayOutputStream()){
            byte[] buffer=new byte[4096];int count;while((count=input.read(buffer))!=-1){if(output.size()+count>256*1024)throw new java.io.IOException("案内文が長すぎます");output.write(buffer,0,count);}String value=output.toString(StandardCharsets.UTF_8.name());if(!validGuide(value))throw new java.io.IOException("案内文を確認できません");return value;
        }}finally{connection.disconnect();}
    }
    private static boolean validGuide(String value){return value!=null&&value.contains("[機能要望]")&&value.contains("バグ報告")&&value.length()<256*1024;}
    private static CharSequence formatGuide(android.content.Context context,String markdown){
        android.text.SpannableStringBuilder text=new android.text.SpannableStringBuilder();
        for(String raw:markdown.split("\\r?\\n")){String line=raw.trim();if(line.isEmpty()){text.append('\n');continue;}int start=text.length();text.append(line).append('\n');
            if(line.startsWith("[")&&line.endsWith("]")){text.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),start,text.length()-1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
            else if(line.equals("ルール")||line.equals("バグ報告（相談もあり）")||line.equals("関連スレ")){text.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),start,text.length()-1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);text.setSpan(new android.text.style.RelativeSizeSpan(1.08f),start,text.length()-1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
        }
        Linkify.addLinks(text,Linkify.WEB_URLS);return text;
    }
    static Intent faqIntent(Activity activity) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(FAQ_URL))
                .setClassName(activity, "jp.syoboi.a2chMate.activity.WebViewActivity");
    }
    private SettingsSupport(){}
}
