package app.nity.companion;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.util.*;

/** Foreground sessions, started by the user or an opted-in daily queue. */
public class ClaimService extends AccessibilityService {
    static final String TARGET="com.shopee.my";
    static ClaimService instance;
    final Handler handler=new Handler(Looper.getMainLooper());
    final Set<String> attempted=new HashSet<>();
    final Map<String,Bitmap> references=new HashMap<>();
    boolean running,busy; int actions,shotWidth,shotHeight; long deadline,lastAction,unknownSince,lastDailyCheck;
    WindowManager windows; TextView stopView;
    static boolean available(android.content.Context c){try(java.io.InputStream in=c.getAssets().open("nity-claim-enabled")){return true;}catch(Exception e){return false;}}
    static String status(android.content.Context c){return RewardsActivity.prefs(c).getString("claimStatus","Not started");}
    static boolean standaloneOwns(android.content.Context c){
        if("app.nity.claims".equals(c.getPackageName()))return false;
        android.view.accessibility.AccessibilityManager m=(android.view.accessibility.AccessibilityManager)c.getSystemService(ACCESSIBILITY_SERVICE);
        if(m!=null)for(android.accessibilityservice.AccessibilityServiceInfo s:m.getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK))
            if("app.nity.claims/app.nity.companion.ClaimService".equals(s.getId()))return true;
        return false;
    }
    static void tryDaily(){if(instance!=null)instance.maybeDaily();}
    void maybeDaily(){
        if(InAppRunner.enabled(this))return;
        if(running||!available(this)||!RewardFeatures.enabled(this,"daily")||standaloneOwns(this)||!RewardsActivity.prefs(this).getBoolean("autoDaily",false))return;
        long now=System.currentTimeMillis();if(!DailyPolicy.due(now,RewardsActivity.prefs(this).getString("autoAttemptDay","")))return;
        KeyguardManager keyguard=(KeyguardManager)getSystemService(KEYGUARD_SERVICE);if(keyguard!=null&&keyguard.isKeyguardLocked())return;
        AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null||!TARGET.equals(String.valueOf(root.getPackageName())))return;
        // Persist before starting so screen changes, interruptions and service rebinds cannot loop.
        if(!RewardsActivity.prefs(this).edit().putString("autoAttemptDay",DailyPolicy.day(now)).commit())return;
        startSession();
        if(running)openStartPage();
    }
    static void begin(Activity activity){
        if(standaloneOwns(activity)){try{activity.startActivity(new Intent().setClassName("app.nity.claims","app.nity.companion.RewardsActivity"));}catch(Exception e){Toast.makeText(activity,"Use the enabled standalone Nity Coin Assistant.",1).show();}return;}
        if(Build.VERSION.SDK_INT<30){Toast.makeText(activity,"Claim assist requires Android 11 or newer.",1).show();return;}
        if(instance==null){
            new android.app.AlertDialog.Builder(activity).setTitle("Enable claim assistant")
                .setMessage("In Accessibility → Installed apps, enable Nity reward claim assistant. It reads Shopee's screen and taps supported free claim controls during sessions you start. Screenshots stay in memory. Return here afterwards and tap Start.")
                .setNegativeButton("Cancel",null).setPositiveButton("Open Accessibility",(d,w)->activity.startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))).show();return;
        }
        instance.startSession();
        if(!instance.running)return;
        if(RewardFeatures.enabled(activity,"direct_coins")){if(!RewardsActivity.openCoins(activity))instance.finish("Could not open Coins rewards");return;}
        Intent launch=activity.getPackageManager().getLaunchIntentForPackage(TARGET);
        if(launch!=null)activity.startActivity(launch);
    }
    static void cancel(){if(instance!=null)instance.finish("Stopped by you");}
    void note(String message){RewardsActivity.prefs(this).edit().putString("claimStatus",message).apply();if(stopView!=null)stopView.setText("STOP · "+actions+" actions");}
    @Override protected void onServiceConnected(){instance=this;RewardsActivity.schedule(this);handler.postDelayed(()->maybeDaily(),1500);}
    @Override public void onAccessibilityEvent(AccessibilityEvent event){long now=SystemClock.elapsedRealtime();if(now-lastDailyCheck>1500){lastDailyCheck=now;handler.post(()->maybeDaily());}}
    @Override public void onInterrupt(){if(running)finish("Interrupted");}
    @Override public void onDestroy(){finish(running?"Service disabled during session":null);for(Bitmap b:references.values())b.recycle();references.clear();instance=null;super.onDestroy();}
    void startSession(){
        if(InAppRunner.enabled(this)){note("In-app runner selected; Accessibility runner is idle");return;}
        finish(null); if(!available(this))return;if(standaloneOwns(this)){note("Standalone assistant owns automation; this runner is idle");return;}
        if(!RewardFeatures.enabled(this,"checkin")&&!RewardFeatures.farm(this)){note("No claim actions selected in Morphe");return;}
        running=true;actions=0;attempted.clear();busy=false;deadline=SystemClock.elapsedRealtime()+180000;lastAction=SystemClock.elapsedRealtime();unknownSince=0;
        windows=(WindowManager)getSystemService(WINDOW_SERVICE);stopView=new TextView(this);stopView.setTextColor(Color.WHITE);stopView.setTextSize(14);stopView.setPadding(22,12,22,12);stopView.setBackgroundColor(0xee183224);stopView.setOnClickListener(v->finish("Stopped by you"));
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.END;p.y=150;
        try{windows.addView(stopView,p);}catch(Exception e){finish("Could not show Stop control");return;}
        note("Started; waiting for Shopee");handler.postDelayed(tick,1500);
    }
    void finish(String reason){running=false;handler.removeCallbacks(tick);if(stopView!=null){try{windows.removeView(stopView);}catch(Exception ignored){}stopView=null;}if(reason!=null)note(reason);}
    void openStartPage(){
        if(RewardFeatures.enabled(this,"direct_coins")){if(!RewardsActivity.openCoins(this))finish("Could not open Coins rewards");return;}
        try{startActivity(new Intent().setClassName(TARGET,"com.shopee.app.biz.home.ui.home.HomeActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));}catch(Exception e){finish("Daily session needs Shopee Home; open it and start manually");}
    }
    final Runnable tick=new Runnable(){@Override public void run(){if(!running)return;try{step();}catch(Exception e){android.util.Log.e("NityClaims","Screen read failed",e);finish("Stopped: screen could not be read");}if(running)handler.postDelayed(this,1800);}};
    void step(){
        if(standaloneOwns(this)){finish("Handed automation ownership to the standalone assistant");return;}
        long now=SystemClock.elapsedRealtime();
        if(now>deadline||actions>=12){finish("Session limit reached");return;}
        KeyguardManager keyguard=(KeyguardManager)getSystemService(KEYGUARD_SERVICE);
        if(keyguard!=null&&keyguard.isKeyguardLocked()){finish("Stopped: phone locked");return;}
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null||!TARGET.equals(String.valueOf(root.getPackageName()))){if(now-lastAction>8000)finish("Stopped: Shopee is not in front");return;}
        ArrayList<AccessibilityNodeInfo> nodes=new ArrayList<>();collect(root,nodes,0);
        StringBuilder all=new StringBuilder();for(AccessibilityNodeInfo n:nodes){if(n.getText()!=null)all.append(n.getText()).append('\n');}
        String page=all.toString().toLowerCase(Locale.ROOT);
        if(page.matches("(?s).*(captcha|verify your identity|security verification|log in to shopee|enter otp|slide to verify|verify you are human).*")){finish("Needs your attention: verification or sign-in");return;}
        if(busy||now-lastAction<4000)return;
        for(AccessibilityNodeInfo n:nodes){
            if("wallet_bar_cell_coin".equals(String.valueOf(n.getContentDescription()))&&!attempted.contains("coins")){tap(n,"coins","Opened coin rewards");return;}
        }
        if(page.contains("check-in daily to earn")&&page.contains("earn shopee coins")){
            // Only a labelled, clickable check-in control within the observed check-in card.
            for(AccessibilityNodeInfo n:nodes){String t=String.valueOf(n.getText()).trim().toLowerCase(Locale.ROOT);Rect r=new Rect();n.getBoundsInScreen(r);Rect full=new Rect();root.getBoundsInScreen(full);
                if(RewardFeatures.enabled(this,"checkin")&&(t.equals("check in")||t.equals("check-in")||t.equals("check in now"))&&r.centerY()>full.height()*.34&&r.centerY()<full.height()*.45&&clickable(n)&&!attempted.contains("checkin")){tap(n,"checkin","Tapped daily check-in; verify result in Shopee");return;}
            }
            // Do not treat the journal or yesterday's state as proof of today's reward.
            if(RewardFeatures.farm(this)&&!attempted.contains("farm"))for(AccessibilityNodeInfo n:nodes)if("Plant & Win 500 Shopee Coins".equals(String.valueOf(n.getText()))){tap(n,"farm","Opened Shopee Farm");return;}
            if(RewardFeatures.farm(this)&&!attempted.contains("farm")&&!attempted.contains("carousel")){
                android.util.DisplayMetrics m=screenMetrics();Path path=new Path();path.moveTo(m.widthPixels*.25f,m.heightPixels*.705f);path.lineTo(m.widthPixels*.9f,m.heightPixels*.705f);
                attempted.add("carousel");actions++;lastAction=now;unknownSince=0;
                if(!dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,500)).build(),null,null))finish("Android declined carousel navigation");else note("Finding Farm in the coin activity row");return;
            }
        }
        if(!RewardFeatures.strict(this)&&page.contains("earn more coins!")){
            for(AccessibilityNodeInfo n:nodes){String t=String.valueOf(n.getText()).trim().toLowerCase(Locale.ROOT);if((t.equals("claim")||t.equals("collect"))&&clickable(n)){
                Rect r=new Rect();n.getBoundsInScreen(r);String key="completed:"+r.toShortString();if(!attempted.contains(key)){tap(n,key,"Tapped a completed task reward; verify result in Shopee");return;}
            }}
        }
        if(Build.VERSION.SDK_INT>=30){busy=true;takeScreenshot(Display.DEFAULT_DISPLAY,getMainExecutor(),new TakeScreenshotCallback(){
            @Override public void onSuccess(ScreenshotResult result){
                try(android.hardware.HardwareBuffer buffer=result.getHardwareBuffer()){
                    Bitmap hardware=Bitmap.wrapHardwareBuffer(buffer,result.getColorSpace());
                    if(hardware==null)return;Bitmap software=hardware.copy(Bitmap.Config.ARGB_8888,false);hardware.recycle();shotWidth=software.getWidth();shotHeight=software.getHeight();
                    Bitmap frame=Bitmap.createScaledBitmap(software,360,Math.round(software.getHeight()*360f/software.getWidth()),true);software.recycle();
                    try{if(running)visual(frame);}finally{frame.recycle();}
                }catch(Exception e){if(running)finish("Stopped: screenshot unavailable");}finally{busy=false;}
            }
            @Override public void onFailure(int error){busy=false;if(running)finish("Stopped: screenshots unavailable ("+error+")");}
        });}
    }
    void visual(Bitmap frame){
        // These templates are bound to the inspected 1440×3120 portrait layout.
        // Other layouts stop; no coordinates are used without matching both references.
        if(Math.abs(frame.getHeight()-780)>2){finish("Unsupported screen layout; stopped without tapping");return;}
        if(matches(frame,"farm-success",88,244)){finish("Farm reward confirmation detected. Check Shopee for the credited amount.");return;}
        if(FarmActions.handle(this,frame))return;
        if(RewardFeatures.enabled(this,"farm_harvest")&&!attempted.contains("harvest")&&matches(frame,"farm-banner",124,215)&&matches(frame,"farm-harvest",91,624)){
            gesture(.5f,.813f,"harvest","Tapped Harvest Now; waiting for confirmation");return;
        }
        if(unknownSince==0)unknownSince=SystemClock.elapsedRealtime();
        if(SystemClock.elapsedRealtime()-unknownSince>18000)finish("No supported claim control found. Nothing else tapped.");
    }
    boolean matches(Bitmap frame,String file,int x,int y){
        try{
            Bitmap ref=references.get(file);if(ref==null){try(java.io.InputStream in=getAssets().open("nity-claims/"+file+".png")){ref=BitmapFactory.decodeStream(in);}if(ref==null)return false;references.put(file,ref);}
            long sum=0;int count=0,bad=0;
                if(x+ref.getWidth()>frame.getWidth()||y+ref.getHeight()>frame.getHeight())return false;
                for(int row=0;row<ref.getHeight();row+=2)for(int col=0;col<ref.getWidth();col+=2){int a=ref.getPixel(col,row),b=frame.getPixel(x+col,y+row);int d=(Math.abs(Color.red(a)-Color.red(b))+Math.abs(Color.green(a)-Color.green(b))+Math.abs(Color.blue(a)-Color.blue(b)))/3;sum+=d;count++;if(d>40)bad++;}
                return count>100&&sum/(double)count<13&&bad/(double)count<.12;
        }catch(Exception e){return false;}
    }
    static void collect(AccessibilityNodeInfo node,List<AccessibilityNodeInfo> out,int depth){if(depth>40||out.size()>=1500)return;if(node.isVisibleToUser())out.add(node);for(int i=0;i<node.getChildCount();i++){AccessibilityNodeInfo child=node.getChild(i);if(child!=null)collect(child,out,depth+1);}}
    static boolean clickable(AccessibilityNodeInfo node){for(int i=0;i<4&&node!=null;i++,node=node.getParent())if(node.isClickable()&&node.isEnabled())return true;return false;}
    android.util.DisplayMetrics screenMetrics(){android.util.DisplayMetrics m=new android.util.DisplayMetrics();((android.hardware.display.DisplayManager)getSystemService(DISPLAY_SERVICE)).getDisplay(Display.DEFAULT_DISPLAY).getRealMetrics(m);if(shotWidth>0&&shotHeight>0){m.widthPixels=shotWidth;m.heightPixels=shotHeight;}return m;}
    void tap(AccessibilityNodeInfo node,String key,String message){Rect r=new Rect();node.getBoundsInScreen(r);if(!r.isEmpty())sendTap(r.centerX(),r.centerY(),key,message);}
    void gesture(float x,float y,String key,String message){android.util.DisplayMetrics m=screenMetrics();sendTap(x*m.widthPixels,y*m.heightPixels,key,message);}
    void sendTap(float x,float y,String key,String message){
        if(!running||attempted.contains(key))return;
        AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null||!TARGET.equals(String.valueOf(root.getPackageName()))){finish("Stopped: Shopee left the foreground");return;}
        Path path=new Path();path.moveTo(x,y);
        attempted.add(key);actions++;lastAction=SystemClock.elapsedRealtime();unknownSince=0;
        boolean accepted=dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,80)).build(),null,null);
        if(!accepted){finish("Android declined the tap");return;}note(message);
    }
}
