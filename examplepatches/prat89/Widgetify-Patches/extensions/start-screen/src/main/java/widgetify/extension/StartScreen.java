package widgetify.extension;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;

/** Native launcher hub, scoped to MainActivity. Original WebView and widget creation are retained. */
public final class StartScreen {
    private static final String TAG="WidgetifyStart", HOME_TAG="widgetify.home.v010";
    private static final String APP="com.binarysmith.webclipwidget.", DOC="file:///android_asset/document/";
    private static final String APKPURE="https://apkpure.com/widgetify/com.binarysmith.webclipwidget.ad";
    private static final int WEB=0x7f0a0312, FAB=0x7f0a0151, CONTENT=0x7f0a010f, HOME_MENU=0x57494448;
    private static final String MANUAL_EXTRA="widgetify.start_screen.manual";
    private StartScreen() {}

    public static void markManual(Intent intent) {
        if(intent!=null)intent.putExtra(MANUAL_EXTRA,true);
    }

    // Called at entry to original MainActivity.v(Intent), AFTER its native WebView setup.
    // The original method still loads index.html or plan.html and handles its original branches.
    public static void onEntry(Activity a, Intent intent) {
        if(a==null || intent==null)return;
        try {
            View v=a.findViewById(WEB);
            if(!(v instanceof WebView))return;
            WebView w=(WebView)v;
            w.setWebViewClient(new ManualClient(a)); // original client is exactly new WebViewClient()
            String action=intent.getAction();
            if(intent.getBooleanExtra(MANUAL_EXTRA,false)) showManual(a,false);
            else if(action==null || Intent.ACTION_MAIN.equals(action)) showHome(a);
            else showManual(a,false); // keep WHATS_NEW, SEND, VIEW and add-widget routes native
        } catch(RuntimeException e){Log.w(TAG,"Home entry skipped",e);}
    }
    public static void addMenu(Activity a,Menu menu) {
        if(a==null||menu==null||menu.findItem(HOME_MENU)!=null)return;
        try {
            menu.add(Menu.NONE,HOME_MENU,900,"Home").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            menu.findItem(HOME_MENU).setOnMenuItemClickListener(item->{showHome(a);return true;});
        }catch(RuntimeException e){Log.w(TAG,"Home menu skipped",e);}
    }
    private static void showHome(Activity a) {
        View v=a.findViewById(WEB), fab=a.findViewById(FAB), container=a.findViewById(CONTENT);
        if(!(v instanceof WebView)||!(container instanceof ViewGroup)||fab==null||v.getParent()!=container)return;
        ViewGroup parent=(ViewGroup)container;
        try {
            View existing=parent.findViewWithTag(HOME_TAG);
            if(existing==null){
                Hub hub=new Hub(a, fab); // build completely before hiding the existing page
                hub.setTag(HOME_TAG);
                parent.addView(hub,new ViewGroup.LayoutParams(-1,-1));
                existing=hub;
            }
            existing.setVisibility(View.VISIBLE);
            v.setVisibility(View.INVISIBLE);
            // The home button invokes this same native FAB listener. Keep the original FAB attached.
            fab.setVisibility(View.INVISIBLE);
        }catch(RuntimeException e){showManual(a,false);Log.w(TAG,"Home unavailable",e);}
    }
    private static void showManual(Activity a,boolean reset) {
        View v=a.findViewById(WEB), fab=a.findViewById(FAB), container=a.findViewById(CONTENT);
        if(container instanceof ViewGroup){View hub=container.findViewWithTag(HOME_TAG);if(hub!=null)hub.setVisibility(View.GONE);}
        if(v instanceof WebView){v.setVisibility(View.VISIBLE);if(reset)((WebView)v).loadUrl(DOC+"index.html");}
        if(fab!=null)fab.setVisibility(View.VISIBLE);
    }
    private static void openOriginal(Activity a,String screen,String action) {
        try {
            Intent i=new Intent();i.setClassName(a.getPackageName(),APP+screen);
            if(action!=null)i.setAction(action);
            a.startActivity(i);
        }catch(RuntimeException e){Toast.makeText(a,"Unable to open screen",Toast.LENGTH_SHORT).show();Log.w(TAG,"Native screen unavailable",e);}
    }
    private static void openApkPure(Activity a) {
        try {a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(APKPURE)));}
        catch(RuntimeException e){Toast.makeText(a,"No browser available",Toast.LENGTH_SHORT).show();}
    }
    private static int dp(Activity a,float n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    private static final class Colors {
        final int bg,panel,edge,fg,sub,accent,pink,ripple;
        Colors(Activity a){boolean d=(a.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
            bg=d?0xff101014:0xfff8f4fb;panel=d?0xff201c27:0xffffffff;edge=d?0xff58386e:0xffd4b7eb;
            fg=d?0xfff5effb:0xff251831;sub=d?0xffc5b4d2:0xff695775;accent=d?0xffd695ff:0xff7430b5;
            pink=d?0xffff8fd1:0xffa82179;ripple=d?0x33d695ff:0x247430b5;
        }
    }
    private static GradientDrawable rounded(Activity a,int color,int stroke,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(a,radius));
        if(stroke!=0)d.setStroke(dp(a,1),stroke);return d;
    }
    private static final class Hub extends ScrollView {
        final Activity a;final View fab;
        Hub(Activity a,View fab){super(a);this.a=a;this.fab=fab;setFillViewport(true);setClipToPadding(false);build();}
        @Override protected void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);build();}
        private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(a);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return t;}
        private void add(LinearLayout parent,View child,int top){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(a,top);parent.addView(child,lp);}
        private void action(LinearLayout parent,Colors c,String title,String summary,boolean primary,Runnable click){
            LinearLayout row=new LinearLayout(a);row.setOrientation(LinearLayout.VERTICAL);row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(a,14),dp(a,10),dp(a,14),dp(a,10));row.setMinimumHeight(dp(a,56));row.setFocusable(true);row.setClickable(true);
            GradientDrawable fill=primary?new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xff6431a9,0xffa52b86}):rounded(a,c.panel,c.edge,12);
            fill.setCornerRadius(dp(a,12));row.setBackground(new RippleDrawable(ColorStateList.valueOf(c.ripple),fill,rounded(a,0xffffffff,0,12)));
            TextView t=text(title,16,primary?0xffffffff:c.fg,true);row.addView(t);
            TextView sub=text(summary,13,primary?0xfff6e4ff:c.sub,false);add(row,sub,3);
            row.setOnClickListener(v->click.run());add(parent,row,8);
        }
        private void build(){
            Colors c=new Colors(a);setBackgroundColor(c.bg);removeAllViews();
            LinearLayout list=new LinearLayout(a);list.setOrientation(LinearLayout.VERTICAL);list.setPadding(dp(a,16),dp(a,20),dp(a,16),dp(a,24));
            addView(list,new ScrollView.LayoutParams(-1,-2));
            LinearLayout header=new LinearLayout(a);header.setGravity(Gravity.CENTER_VERTICAL);
            ImageView icon=new ImageView(a);icon.setImageDrawable(a.getApplicationInfo().loadIcon(a.getPackageManager()));icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            header.addView(icon,new LinearLayout.LayoutParams(dp(a,60),dp(a,60)));
            LinearLayout title=new LinearLayout(a);title.setOrientation(LinearLayout.VERTICAL);LinearLayout.LayoutParams titleLp=new LinearLayout.LayoutParams(0,-2,1);titleLp.setMarginStart(dp(a,12));header.addView(title,titleLp);
            title.addView(text("Widgetify",25,c.fg,true));title.addView(text("Your web, on your home screen",13,c.sub,false));add(list,header,0);
            add(list,text("Capture a part of any website and keep it as a widget.",15,c.sub,false),14);
            action(list,c,"+  Add Widget","Select a widget and capture a web page",true,()->{if(!fab.performClick())Toast.makeText(a,"Add Widget unavailable",Toast.LENGTH_SHORT).show();});
            add(list,text("MANAGE",12,c.accent,true),20);
            action(list,c,"Widget Manager","Manage sources, slots and individual widgets",false,()->openOriginal(a,"ManageActivity",null));
            action(list,c,"Default Settings","Preferences for new widgets",false,()->openOriginal(a,"SettingsActivity","ACTION_DEFAULT_SETTINGS"));
            add(list,text("HELP & ABOUT",12,c.accent,true),20);
            action(list,c,"Manual & FAQ","Open the original offline documentation",false,()->showManual(a,true));
            action(list,c,"Get from APKPure","Open the original app listing in your browser",false,()->openApkPure(a));
            add(list,text("To view a widget's update history, tap the widget and choose View Logs.",13,c.sub,false),16);
        }
    }
    /** Only modifies the bundled manual after loading. No Javascript bridge; no changes to snapshot WebViews. */
    private static final class ManualClient extends WebViewClient {
        final Activity a;
        ManualClient(Activity a){this.a=a;}
        @Override public boolean shouldOverrideUrlLoading(WebView v,String url){if(APKPURE.equals(url)){openApkPure(a);return true;}return false;}
        @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(r.isForMainFrame()&&APKPURE.equals(r.getUrl().toString())){openApkPure(a);return true;}return false;}
        @Override public void onPageFinished(WebView v,String url){
            super.onPageFinished(v,url);
            if(!(DOC.concat("manual-en.html").equals(url)||DOC.concat("manual-ko.html").equals(url)))return;
            // Guard location again in JavaScript in case another navigation started since onPageFinished.
            String js="(function(){if(location.href!=="+org.json.JSONObject.quote(url)+")return;"
                +"var links=document.querySelectorAll('a[href]');for(var i=0;i<links.length;i++){var l=links[i];"
                +"if(l.href.indexOf('https://play.google.com/store/apps/details?id=com.binarysmith.webclipwidget.ad')===0){"
                +"l.href='"+APKPURE+"';l.textContent='Get from APKPure'+String.fromCharCode(160,8226);l.style.cssText='display:inline-block;padding:12px 18px;border-radius:12px;background:#7430b5;color:white;text-decoration:none;font-weight:600';}}";
            try {
                Drawable icon=a.getApplicationInfo().loadIcon(a.getPackageManager());
                Bitmap b=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);Rect old=new Rect(icon.getBounds());icon.setBounds(0,0,192,192);icon.draw(new Canvas(b));icon.setBounds(old);
                ByteArrayOutputStream out=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.PNG,100,out);b.recycle();
                String data="data:image/png;base64,"+Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);
                js+="var img=document.querySelector('img[src=\"icon.webp\"]');if(img){img.src="+org.json.JSONObject.quote(data)+";img.style.cssText='width:5rem;height:5rem;vertical-align:middle;margin:0 1rem 0 0';}";
            }catch(RuntimeException e){Log.w(TAG,"Manual icon retained",e);}
            v.evaluateJavascript(js+"})();",null);
        }
    }
}
