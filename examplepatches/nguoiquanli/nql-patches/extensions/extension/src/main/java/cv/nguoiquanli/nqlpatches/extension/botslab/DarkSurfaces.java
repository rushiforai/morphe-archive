// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.extension.botslab;

import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.view.*;
import android.webkit.WebView;
import android.widget.*;
import java.util.Locale;

/** Native screens presented on top of Flutter. Never walk the Flutter activity or player. */
final class DarkSurfaces {
    private static final int INK=0xfff5f5f5, MUTED=0xffbcbfc3;
    private final int base, card, line;
    private final boolean feedback;
    private final Bitmap addPhoto;

    private DarkSurfaces(Activity a,boolean feedback) {
        boolean black=Settings.theme()==1;
        base=black?Color.BLACK:0xff161616;
        card=black?0xff161616:0xff212121;
        line=black?0xff272727:0xff353535;
        this.feedback=feedback;
        int id=feedback?a.getResources().getIdentifier("fb_ic_add","drawable",a.getPackageName()):0;
        Drawable d=id==0?null:a.getDrawable(id);
        addPhoto=d instanceof BitmapDrawable?((BitmapDrawable)d).getBitmap():null;
    }

    static void resume(Activity a) {
        if (Settings.theme()==0) return;
        String name=a.getClass().getName();
        boolean feedback=name.equals("com.qihoo.qfeedbacksdk.FeedBackActivity");
        if (!feedback && !name.equals("com.qihoo.main.activity.SHStaticIndexWebViewActivity")
                && !name.equals("com.qihoo.main.activity.SHWebViewActivity")
                && !name.equals("com.example.camera_native_service.doorbell.DoorbellWebViewActivity")
                && !name.equals("com.example.camera_native_service.cloudmarket.activity.CloudMarketWebViewActivity")
                && !name.equals("com.qihoo.card4g_traffic.feature_card4g_traffic.Card4gWebViewActivity")
                && !name.equals("com.pichillilorenzo.flutter_inappwebview_android.in_app_browser.InAppBrowserActivity")
                && !name.equals("io.flutter.plugins.urllauncher.WebViewActivity")) return;
        try {
            DarkSurfaces palette=new DarkSurfaces(a,feedback);
            Window w=a.getWindow();
            View decor=w.getDecorView();
            View content=decor.findViewById(android.R.id.content);
            if (content==null) return;
            w.setStatusBarColor(palette.card);
            w.setNavigationBarColor(palette.base);
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() &
                    ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
            if (Build.VERSION.SDK_INT>=30 && w.getInsetsController()!=null)
                w.getInsetsController().setSystemBarsAppearance(0,WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        |WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            content.setBackgroundColor(palette.base);
            palette.paint(content,false);
            // AppCompat toolbars, photo tiles and web headers are populated after resume.
            Runnable refresh=() -> {
                if (!a.isFinishing() && !a.isDestroyed()) {
                    try { palette.paint(content,false); } catch (RuntimeException ignored) {}
                }
            };
            content.post(refresh);
            content.postDelayed(refresh,450);
        } catch (RuntimeException | LinkageError ignored) {}
    }

    private static String id(View v) {
        if (v.getId()<=0) return "";
        try { return v.getResources().getResourceEntryName(v.getId()); }
        catch (android.content.res.Resources.NotFoundException ignored) { return ""; }
    }

    private static boolean neutral(int c) {
        int r=Color.red(c),g=Color.green(c),b=Color.blue(c);
        return Color.alpha(c)>160 && Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))<30;
    }

    private void paint(View v,boolean header) {
        if (v instanceof SurfaceView || v instanceof TextureView || v instanceof ProgressBar) return;
        if (v instanceof WebView) {
            WebView web=(WebView)v;
            if (web.getProgress()==100) Settings.web(web);
            return;
        }
        String key=id(v);
        header|=key.equals("tool_bar") || key.equals("sh_activity_webview_header")
                || v.getClass().getSimpleName().endsWith("Toolbar") || key.equals("back_action_container");
        Drawable bg=v.getBackground();
        if (bg instanceof ColorDrawable) {
            int c=((ColorDrawable)bg).getColor();
            if (neutral(c) && Color.red(c)>110) {
                ViewGroup.LayoutParams lp=v.getLayoutParams();
                boolean rule=lp!=null && lp.height>0 && lp.height<=2*v.getResources().getDisplayMetrics().density;
                v.setBackgroundColor(rule?line:header || Color.red(c)>=246?card:base);
            }
        }
        if (v instanceof TextView) {
            TextView text=(TextView)v;
            int c=text.getCurrentTextColor();
            if (feedback && key.equals("tv_submit")) {
                // The rounded teal selector is retained, including its disabled state.
                text.setTextColor(0xff003732);
            } else if (neutral(c) && Color.red(c)<180) {
                text.setTextColor(Color.red(c)<90?INK:MUTED);
            }
            if (text instanceof EditText) {
                text.setHintTextColor(MUTED);
                text.setHighlightColor(0x6650dace);
            }
        } else if (v instanceof ImageView) {
            ImageView icon=(ImageView)v;
            if (header || key.equals("iv_device_next") || key.equals("iv_issue_next")) {
                if (icon.getDrawable()!=null) icon.setColorFilter(INK,PorterDuff.Mode.SRC_IN);
                else if (bg!=null && !(bg instanceof ColorDrawable)) bg.mutate().setTint(INK);
            } else if (addPhoto!=null && icon.getDrawable() instanceof BitmapDrawable
                    && ((BitmapDrawable)icon.getDrawable()).getBitmap()==addPhoto) {
                // Replace only the SDK placeholder. A recycled tile can later hold a photo.
                icon.setImageDrawable(new AddPhoto());
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)v;
            for (int i=0;i<group.getChildCount();i++) paint(group.getChildAt(i),header);
        }
    }

    private static final class AddPhoto extends Drawable {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        public void draw(Canvas canvas) {
            Rect r=getBounds();
            float x=r.exactCenterX(), y=r.exactCenterY(), arm=Math.min(r.width(),r.height())*.18f;
            paint.setColor(0xff363b40);
            canvas.drawRect(r,paint);
            paint.setColor(INK);
            paint.setStrokeWidth(Math.max(2,arm*.11f));
            canvas.drawLine(x-arm,y,x+arm,y,paint);
            canvas.drawLine(x,y-arm,x,y+arm,paint);
        }
        public void setAlpha(int value) { paint.setAlpha(value); }
        public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    static void web(WebView view,String script) {
        if (view==null || script==null || Settings.theme()==0) return;
        view.post(() -> {
            try {
                String url=view.getUrl();
                if (url==null || !view.getSettings().getJavaScriptEnabled()) return;
                String page=url.toLowerCase(Locale.ROOT);
                if (!page.startsWith("https://") && !page.startsWith("http://")
                        && !page.startsWith("file:///android_asset/")) return;
                for (String part:new String[]{"login","oauth","captcha","checkout","payment","paypal","alipay"})
                    if (page.contains(part)) return;
                view.evaluateJavascript(script,null);
            } catch (RuntimeException | LinkageError ignored) {}
        });
    }
}
