package app.nity.companion;

import android.app.*;
import android.content.*;
import android.graphics.Rect;
import android.os.*;
import android.view.*;
import android.webkit.WebView;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;
import org.json.*;

/** Uses only views owned by the resumed Shopee activity and the allowlisted Farm scene. */
public final class InAppRunner implements Application.ActivityLifecycleCallbacks {
    static final Handler handler=new Handler(Looper.getMainLooper());
    static InAppRunner instance;
    static WeakReference<Activity> current=new WeakReference<>(null);
    static Context context;
    static boolean running,busy,checkinTapped,farmOpened;
    static long generation,deadline,lastAction,awaySince;
    static int actions,coinsStable;
    static String session,script,drawScript;
    static boolean drawMode,drawJoined;
    static TextView stopView;
    static final Runnable tick=()->step();
    static final Runnable dailyTick=new Runnable(){public void run(){Activity a=current.get();if(a!=null){maybeDaily(a);handler.postDelayed(this,30000);}}};
    static boolean flag(Context c,String key){try(java.io.InputStream in=c.getAssets().open("nity-inapp-"+key)){return true;}catch(Exception e){return false;}}
    public static boolean enabled(Context c){return "com.shopee.my".equals(c.getPackageName())&&flag(c,"enabled");}
    public static void install(Context c){
        if(instance!=null||!enabled(c))return;
        Context app=c.getApplicationContext();if(!(app instanceof Application))return;
        context=app;instance=new InAppRunner();((Application)app).registerActivityLifecycleCallbacks(instance);
    }
    static String status(Context c){return RewardsActivity.prefs(c).getString("inAppStatus","Ready — no Accessibility needed");}
    static void note(String value){if(context!=null)RewardsActivity.prefs(context).edit().putString("inAppStatus",value).apply();}
    public static void begin(Activity a){
        install(a);if(!enabled(a)){return;}
        if(!flag(a,"checkin")&&!flag(a,"farm")){note("Select an in-app action patch in Morphe");return;}
        drawMode=false;stop("Started");running=true;actions=0;coinsStable=0;busy=false;checkinTapped=false;farmOpened=false;awaySince=0;
        session=UUID.randomUUID().toString();generation++;deadline=SystemClock.elapsedRealtime()+90000;lastAction=0;
        note("Opening Coins — in-app runner");
        if(!RewardsActivity.openCoins(a)){stop("Could not open Coins");return;}
        handler.postDelayed(tick,1600);
    }
    public static void beginDraw(Activity a){
        install(a);if(!flag(a,"draw")||!RewardsActivity.prefs(a).getBoolean("joinedTripDec2026",false)){note("Review and join this campaign before enabling free taps");return;}
        stop("Started");drawMode=true;drawJoined=true;running=true;actions=0;busy=false;awaySince=0;lastAction=0;
        session=UUID.randomUUID().toString();generation++;deadline=SystemClock.elapsedRealtime()+90000;
        note("Waiting for the joined Tap & Win page. Return to Shopee within 90 seconds.");
        a.finish();handler.postDelayed(tick,1600);
    }
    public static void stop(String reason){running=false;drawJoined=false;generation++;busy=false;handler.removeCallbacks(tick);removeStop();if(reason!=null)note(reason);handler.postDelayed(()->{Activity a=current.get();if(!running&&a!=null)showEntry(a);},600);}
    static void removeStop(){if(stopView!=null){try{if(stopView.getParent() instanceof ViewGroup)((ViewGroup)stopView.getParent()).removeView(stopView);}catch(Exception ignored){}stopView=null;}}
    static void showStop(Activity a){showControl(a,true);}
    static void showEntry(Activity a){if(!(a instanceof RewardsActivity)&&a.hasWindowFocus())showControl(a,false);}
    static void showControl(Activity a,boolean active){
        if(stopView!=null&&stopView.getContext()==a&&Boolean.valueOf(active).equals(stopView.getTag())){stopView.bringToFront();return;}removeStop();
        View root=a.getWindow().getDecorView();if(!(root instanceof ViewGroup))return;
        stopView=new TextView(a);stopView.setElevation(100f);stopView.setTag(active);stopView.setText(active?"STOP · in-app":"NITY");stopView.setTextColor(0xffffffff);stopView.setBackgroundColor(0xee183224);stopView.setPadding(22,14,22,14);stopView.setOnClickListener(v->{if(active){stop("Stopped by you");showEntry(a);}else a.startActivity(new Intent(a,RewardsActivity.class));});
        if(root instanceof FrameLayout){FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.END);p.topMargin=a.getResources().getDimensionPixelSize(a.getResources().getIdentifier("status_bar_height","dimen","android"))+24;((FrameLayout)root).addView(stopView,p);}
    }
    static void walk(View v,List<View> out,int depth){if(v==null||depth>32||out.size()>=2500)return;if(v.isShown())out.add(v);if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)walk(g.getChildAt(i),out,depth+1);}}
    static String text(View v){return v instanceof TextView?String.valueOf(((TextView)v).getText()).trim():"";}
    static boolean click(Activity a,View target){
        if(!running||current.get()!=a||!a.hasWindowFocus()||!target.isShown()||!target.isEnabled())return false;
        Rect rect=new Rect();if(!target.getGlobalVisibleRect(rect)||rect.isEmpty())return false;
        if(target.isClickable()&&target.performClick())return true;
        // React Native Pressability listens to the app's normal touch stream.
        View root=a.getWindow().getDecorView();int[] origin=new int[2];root.getLocationOnScreen(origin);
        long t=SystemClock.uptimeMillis();float x=rect.exactCenterX()-origin[0],y=rect.exactCenterY()-origin[1];
        MotionEvent down=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,x,y,0),up=MotionEvent.obtain(t,t+80,MotionEvent.ACTION_UP,x,y,0);
        boolean accepted=root.dispatchTouchEvent(down);root.dispatchTouchEvent(up);down.recycle();up.recycle();return accepted;
    }
    static void next(){if(running)handler.postDelayed(tick,750);}
    static void step(){
        if(!running)return;
        try{
            long now=SystemClock.elapsedRealtime();if(now>deadline||actions>=(drawMode?22:8)){stop("Session limit reached");return;}
            KeyguardManager lock=(KeyguardManager)context.getSystemService(Context.KEYGUARD_SERVICE);if(lock!=null&&lock.isKeyguardLocked()){stop("Stopped: phone locked");return;}
            Activity a=current.get();if(a==null||a.isFinishing()||a.isDestroyed()||!a.hasWindowFocus()){if(awaySince==0)awaySince=now;if(now-awaySince>2500){stop("Stopped: Shopee is not in front");return;}next();return;}
            awaySince=0;if(a instanceof RewardsActivity){next();return;}showStop(a);
            if(busy||now-lastAction<1100){next();return;}
            ArrayList<View> nodes=new ArrayList<>();walk(a.getWindow().getDecorView(),nodes,0);
            StringBuilder combined=new StringBuilder();for(View v:nodes){String s=text(v);if(!s.isEmpty())combined.append(s.toLowerCase(Locale.ROOT)).append('\n');}String page=combined.toString();
            if(InAppPolicy.needsAttention(page)){stop("Needs your attention: sign-in or verification");return;}
            if(drawMode){
                for(View v:nodes)if(v instanceof WebView){WebView w=(WebView)v;String url=w.getUrl();Rect visible=new Rect();if(url!=null&&w.getGlobalVisibleRect(visible)&&!visible.isEmpty()){
                    android.net.Uri u=android.net.Uri.parse(url);
                    if("https".equals(u.getScheme())&&"idgame.shopee.com.my".equals(u.getHost())&&"/newluckybox/iframe/1c9d5a600704fee5".equals(u.getPath())){draw(w,a);return;}
                }}next();return;
            }
            if(page.contains("check-in daily to earn")&&page.contains("earn shopee coins")){
                if(flag(a,"checkin")&&!checkinTapped){for(View v:nodes){String s=text(v).toLowerCase(Locale.ROOT);if(s.equals("check in")||s.equals("check-in")||s.equals("check in now")||s.equals("check-in today")||s.equals("check in today")){if(click(a,v)){checkinTapped=true;actions++;lastAction=now;note("Pressed check-in once; waiting for Shopee state");}next();return;}}}
                if(++coinsStable<3){next();return;}
                note(checkinTapped?"Check-in attempted; payout requires Shopee confirmation":"No available check-in control; today may already be claimed");
                if(!flag(a,"farm")){stop(status(a));return;}
                if(!farmOpened)for(View v:nodes)if(text(v).equals("Plant & Win 500 Shopee Coins")){if(click(a,v)){farmOpened=true;actions++;lastAction=now;note("Opened Farm from its live Coins view");}next();return;}
            }
            if(flag(a,"farm"))for(View v:nodes)if(v instanceof WebView){WebView w=(WebView)v;String url=w.getUrl();if(url==null)continue;android.net.Uri u=android.net.Uri.parse(url);if("https".equals(u.getScheme())&&"games.shopee.com.my".equals(u.getHost())&&"/farm/".equals(u.getPath())){farm(w,a);return;}}
            if(now>deadline-70000&&!farmOpened){stop("No supported Coins or Farm view found");return;}next();
        }catch(Exception e){stop("Stopped: unsupported app state");}
    }
    static void farm(WebView w,Activity a)throws Exception{
        if(script==null)try(java.io.InputStream in=context.getAssets().open("nity-farm-runner.js")){java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[4096];for(int n;(n=in.read(b))>0;)out.write(b,0,n);script=out.toString("UTF-8");}
        JSONObject options=new JSONObject().put("session",session).put("farm",true);
        long token=generation;busy=true;
        w.evaluateJavascript(script.replace("__NITY_OPTIONS__",options.toString()),raw->{
            if(!running||token!=generation)return;busy=false;
            if(current.get()!=a||!a.hasWindowFocus()){next();return;}
            try{JSONObject r=new JSONObject(raw);String state=r.optString("status");
                if(state.equals("action")){actions++;lastAction=SystemClock.elapsedRealtime();note("Farm: "+r.optString("action"));}
                else if(state.equals("reward_confirmation")){stop("Shopee confirmed Farm reward: "+r.optString("reward")+". Check Coins for credit.");return;}
                else if(!Arrays.asList("loading","waiting_for_reward","waiting_for_picker","waiting_for_plant","watering_busy","waiting_for_water").contains(state)){stop("Farm: "+state.replace('_',' '));return;}
            }catch(Exception e){stop("Farm adapter returned an unsupported state");return;}next();
        });
    }
    static void draw(WebView w,Activity a)throws Exception{
        if(drawScript==null)try(java.io.InputStream in=context.getAssets().open("nity-draw-runner.js")){java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[4096];for(int n;(n=in.read(b))>0;)out.write(b,0,n);drawScript=out.toString("UTF-8");}
        JSONObject options=new JSONObject().put("session",session).put("draw",true).put("joined",drawJoined);
        long token=generation;busy=true;
        w.evaluateJavascript(drawScript.replace("__NITY_OPTIONS__",options.toString()),raw->{
            if(!running||token!=generation)return;busy=false;
            if(current.get()!=a||!a.hasWindowFocus()){next();return;}
            try{JSONObject r=new JSONObject(raw);String state=r.optString("status");
                if(state.equals("action")){actions++;lastAction=SystemClock.elapsedRealtime();note("Tap & Win: "+r.optString("action")+(r.has("reward")?" · "+r.optString("reward"):""));}
                else if(!Arrays.asList("loading","waiting_for_draw","waiting_for_popup").contains(state)){stop("Tap & Win: "+state.replace('_',' '));return;}
            }catch(Exception e){stop("Draw adapter returned an unsupported state");return;}next();
        });
    }
    static void maybeDaily(Activity a){
        if(running||a instanceof RewardsActivity||!enabled(a)||!RewardFeatures.enabled(a,"daily")||!RewardsActivity.prefs(a).getBoolean("autoDaily",false))return;
        if(!flag(a,"checkin")&&!flag(a,"farm"))return;
        long now=System.currentTimeMillis();if(!DailyPolicy.due(now,RewardsActivity.prefs(a).getString("inAppLastAutoDate",""),RewardsActivity.prefs(a).getInt("autoHour",9),RewardsActivity.prefs(a).getInt("autoMinute",0)))return;
        KeyguardManager lock=(KeyguardManager)a.getSystemService(Context.KEYGUARD_SERVICE);if(lock!=null&&lock.isKeyguardLocked()||current.get()!=a||!a.hasWindowFocus())return;
        RewardsActivity.prefs(a).edit().putString("inAppLastAutoDate",DailyPolicy.day(now)).commit();begin(a);
    }
    public void onActivityResumed(Activity a){current=new WeakReference<>(a);handler.removeCallbacks(dailyTick);handler.postDelayed(dailyTick,30000);handler.postDelayed(()->{if(current.get()==a){if(running){handler.removeCallbacks(tick);handler.post(tick);}else {showEntry(a);maybeDaily(a);}}},1600);}
    public void onActivityPaused(Activity a){if(current.get()==a){current.clear();handler.removeCallbacks(dailyTick);removeStop();}}
    public void onActivityCreated(Activity a,Bundle b){}public void onActivityStarted(Activity a){}public void onActivityStopped(Activity a){}public void onActivitySaveInstanceState(Activity a,Bundle b){}public void onActivityDestroyed(Activity a){if(current.get()==a)current.clear();}
}
