package app.nity.companion;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Local journal/reminders and an optional separately selected claim assistant. */
public class RewardsActivity extends Activity {
    static final String PREF="nity_rewards_companion",CHANNEL="nity_daily_rewards";
    static final int NOTIFY=34917,PERMISSION=34918;
    static final int BG=0xfff4f7f4,TEXT=0xff183224,MUTED=0xff5d7163,ACCENT=0xff244a32;
    LinearLayout content;
    static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences(PREF,0);}
    static JSONObject config(Context c){try(InputStream in=c.getAssets().open("nity-rewards.json")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[2048];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return new JSONObject(out.toString("UTF-8"));}catch(Exception ignored){return new JSONObject();}}
    static String label(Context c,String key,String fallback){return config(c).optString(key,fallback);}
    static String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
    static JSONArray entries(Context c){try{return new JSONArray(prefs(c).getString("entries","[]"));}catch(Exception ignored){return new JSONArray();}}
    static void openApp(Context c){Intent launch=c.getPackageManager().getLaunchIntentForPackage(ClaimService.available(c)?ClaimService.TARGET:c.getPackageName());if(launch!=null)c.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));}
    static boolean openCoins(Context c){try{c.startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://shopee.com.my/shopee-coins")).setPackage(ClaimService.TARGET).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return true;}catch(Exception e){Toast.makeText(c,"Could not open Shopee Coins.",Toast.LENGTH_LONG).show();return false;}}
    public static void install(Context context){
        InAppRunner.install(context);
        final Context c=context.getApplicationContext()!=null?context.getApplicationContext():context;
        new Handler(Looper.getMainLooper()).post(()->{
            try{
                if(Build.VERSION.SDK_INT>=25){
                    ShortcutManager shortcuts=c.getSystemService(ShortcutManager.class);
                    if(shortcuts!=null){
                        Intent intent=new Intent(c,RewardsActivity.class).setAction(Intent.ACTION_VIEW);
                        ShortcutInfo.Builder builder=new ShortcutInfo.Builder(c,"nity_rewards").setShortLabel("Coin rewards").setLongLabel(label(c,"title","Rewards companion")).setIntent(intent);
                        int icon=c.getApplicationInfo().icon;if(icon!=0)builder.setIcon(Icon.createWithResource(c,icon));
                        shortcuts.addDynamicShortcuts(Collections.singletonList(builder.build()));
                    }
                }
                if(prefs(c).getBoolean("reminder",false)||prefs(c).getBoolean("autoDaily",false))schedule(c);
            }catch(Exception ignored){}
        });
    }
    static PendingIntent alarm(Context c){return PendingIntent.getBroadcast(c,NOTIFY,new Intent(c,RewardsReceiver.class).setAction("app.nity.REWARD_REMINDER"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static void schedule(Context c){
        AlarmManager manager=(AlarmManager)c.getSystemService(ALARM_SERVICE);if(manager==null)return;
        manager.cancel(alarm(c));boolean auto=(InAppRunner.enabled(c)||ClaimService.available(c))&&RewardFeatures.enabled(c,"daily")&&prefs(c).getBoolean("autoDaily",false);if(!prefs(c).getBoolean("reminder",false)&&!auto)return;
        Calendar next=Calendar.getInstance();next.set(Calendar.HOUR_OF_DAY,prefs(c).getInt("hour",9));next.set(Calendar.MINUTE,prefs(c).getInt("minute",0));next.set(Calendar.SECOND,0);next.set(Calendar.MILLISECOND,0);
        if(next.getTimeInMillis()<=System.currentTimeMillis())next.add(Calendar.DAY_OF_YEAR,1);
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,auto?DailyPolicy.next(System.currentTimeMillis(),prefs(c).getInt("autoHour",9),prefs(c).getInt("autoMinute",0)):next.getTimeInMillis(),alarm(c));
    }
    static void notifyReminder(Context c){
        boolean auto=(InAppRunner.enabled(c)||ClaimService.available(c))&&RewardFeatures.enabled(c,"daily")&&prefs(c).getBoolean("autoDaily",false);
        if(!prefs(c).getBoolean("reminder",false)&&!auto)return;
        if(auto)ClaimService.tryDaily();
        if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED){schedule(c);return;}
        NotificationManager manager=(NotificationManager)c.getSystemService(NOTIFICATION_SERVICE);if(manager==null)return;
        if(Build.VERSION.SDK_INT>=26)manager.createNotificationChannel(new NotificationChannel(CHANNEL,"Daily reward reminder",NotificationManager.IMPORTANCE_DEFAULT));
        PendingIntent open=PendingIntent.getActivity(c,NOTIFY,new Intent(c,RewardsActivity.class).setAction(Intent.ACTION_VIEW),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,CHANNEL):new Notification.Builder(c);
        builder.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle(label(c,"title","Rewards companion")).setContentText(auto?"Daily reward session queued. Open Shopee on your unlocked phone to run supported claims.":label(c,"reminderMessage","Check available rewards, then record any coins earned.")).setContentIntent(open).setAutoCancel(true);
        manager.notify(NOTIFY,builder.build());schedule(c);
    }
    @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);render();}
    @Override public void onResume(){super.onResume();render();}
    int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
    GradientDrawable background(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    TextView text(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setLineSpacing(dp(3),1);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    void space(LinearLayout parent,int height){View v=new View(this);parent.addView(v,new LinearLayout.LayoutParams(1,dp(height)));}
    LinearLayout card(){LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(20),dp(19),dp(20),dp(19));box.setBackground(background(Color.WHITE,20));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(16);content.addView(box,lp);return box;}
    Button button(String label,Runnable action,boolean primary){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(primary?Color.WHITE:TEXT);b.setBackground(background(primary?ACCENT:0xffe8f0e9,14));b.setMinHeight(dp(50));b.setPadding(dp(12),dp(10),dp(12),dp(10));b.setOnClickListener(v->action.run());return b;}
    void addButton(LinearLayout parent,String label,Runnable action,boolean primary){space(parent,12);parent.addView(button(label,action,primary),new LinearLayout.LayoutParams(-1,dp(52)));}
    void render(){
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);scroll.setFillViewport(true);scroll.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());return insets;});
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(22),dp(24),dp(22),dp(36));scroll.addView(content);setContentView(scroll);
        content.addView(text("NITY MODS",11,MUTED,true));space(content,10);content.addView(text(label(this,"title","Rewards companion"),28,TEXT,true));space(content,6);content.addView(text("Daily reminders and your own coin journal.",14,MUTED,false));space(content,24);
        if(RewardFeatures.enabled(this,"direct_coins")){LinearLayout navigation=card();navigation.addView(text("Coins rewards",18,TEXT,true));space(navigation,7);navigation.addView(text("Open Shopee's Coins page directly, then review the rewards available to your account.",13,MUTED,false));addButton(navigation,"Open Coins rewards",()->openCoins(this),true);}
        if(InAppRunner.enabled(this)||ClaimService.available(this)){
            LinearLayout queue=card();queue.addView(text("Daily automation",18,TEXT,true));space(queue,8);
            queue.addView(text("Malaysia time. Runs once per day after your chosen time when Shopee is visible and unlocked. If locked or another app is open, it waits. Changing the time does not reset an attempt already made today.",13,MUTED,false));
            Switch auto=new Switch(this);auto.setText(RewardFeatures.enabled(this,"daily")?"Automatic daily session":"Daily automation not selected in Morphe");auto.setTextColor(TEXT);auto.setPadding(0,dp(14),0,dp(10));auto.setChecked(RewardFeatures.enabled(this,"daily")&&prefs(this).getBoolean("autoDaily",false));auto.setEnabled(RewardFeatures.enabled(this,"daily"));queue.addView(auto);
            auto.setOnCheckedChangeListener((view,value)->{prefs(this).edit().putBoolean("autoDaily",value).apply();schedule(this);if(value&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},34919);});
            if(InAppRunner.enabled(this))addButton(queue,String.format(Locale.US,"Daily run time · %02d:%02d MY",prefs(this).getInt("autoHour",9),prefs(this).getInt("autoMinute",0)),()->new TimePickerDialog(this,(picker,h,m)->{prefs(this).edit().putInt("autoHour",h).putInt("autoMinute",m).apply();schedule(this);render();},prefs(this).getInt("autoHour",9),prefs(this).getInt("autoMinute",0),true).show(),false);
            queue.addView(text(InAppRunner.enabled(this)?"Runner: in-app — no Accessibility":ClaimService.standaloneOwns(this)?"Runner: standalone Nity Coin Assistant (this service stays idle)":"Runner: Accessibility assistant",12,MUTED,true));space(queue,10);
            queue.addView(text(InAppRunner.enabled(this)?"In-app check-in: "+(InAppRunner.flag(this,"checkin")?"selected":"not selected")+"\nIn-app Farm: "+(InAppRunner.flag(this,"farm")?"selected":"not selected"):RewardFeatures.summary(this),13,MUTED,false));
            if(!InAppRunner.enabled(this))addButton(queue,"Open official Shopee Go page",()->startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://shopee.com.my/m/99shopee-go")).setPackage(ClaimService.TARGET)),false);
            space(queue,8);queue.addView(text(InAppRunner.enabled(this)?"Uses Shopee’s live views and named Farm controls. No screenshots or Accessibility. Unknown dialogs stop the run. Rewards count only after Shopee confirms them.":"Farm controls depend on matching the inspected phone layout. Reward confirmations end the session. Draws, boardgame turns and Live claims are not automated yet. No reward is counted as earned until Shopee confirms it.",12,MUTED,false));
            LinearLayout assist=card();assist.addView(text("Free reward claim assistant",18,TEXT,true));space(assist,8);
            assist.addView(text(InAppRunner.enabled(this)?"Run selected check-in and Farm actions inside Shopee. Keep it open and unlocked. The runner stops after 90 seconds, eight actions or an unknown state. The highest available free coin seed is chosen first.":"Run the check-in and Farm actions selected in Morphe. Keep Shopee open and the phone unlocked. Stops after 3 minutes or an unknown screen. Farm recognition currently supports the inspected 1440×3120 portrait layout.",13,MUTED,false));
            space(assist,10);assist.addView(text(InAppRunner.enabled(this)?InAppRunner.status(this):ClaimService.status(this),13,TEXT,true));
            addButton(assist,InAppRunner.enabled(this)?"Start in-app runner":"Start claim assistant",()->{if(InAppRunner.enabled(this))InAppRunner.begin(this);else ClaimService.begin(this);},true);
            addButton(assist,"Stop claim assistant",()->{InAppRunner.stop("Stopped by you");ClaimService.cancel();render();},false);
            if(!InAppRunner.enabled(this))addButton(assist,"Accessibility settings",()->startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)),false);
            space(assist,8);assist.addView(text(InAppRunner.enabled(this)?"STOP is attached to the app window during a session. No Accessibility permission, screenshot capture, automatic purchases, contact sync or balance edits.":"You enable Accessibility yourself. A floating STOP control remains visible during a session. No automatic purchases or balance edits. Screenshots are processed in memory on your phone.",12,MUTED,false));
        }
        if(InAppRunner.flag(this,"draw")){
            LinearLayout draw=card();draw.addView(text("Tap & Win · joined campaign",18,TEXT,true));space(draw,8);
            draw.addView(text("Trip.com campaign, ending 12 Dec 2026. Open its page in Shopee Prizes first, then tap its NITY button. Free taps may award tickets or vouchers. The runner waits for Shopee’s counter and prize confirmation.",13,MUTED,false));
            Switch joined=new Switch(this);joined.setText("I reviewed and joined this Trip.com campaign");joined.setTextColor(TEXT);joined.setChecked(prefs(this).getBoolean("joinedTripDec2026",false));draw.addView(joined);
            joined.setOnCheckedChangeListener((v,value)->{prefs(this).edit().putBoolean("joinedTripDec2026",value).apply();if(!value)InAppRunner.stop("Campaign automation disabled");});
            addButton(draw,"Run free taps on the open campaign",()->InAppRunner.beginDraw(this),true);
        }
        LinearLayout activities=card();activities.addView(text("More reward activities",18,TEXT,true));space(activities,8);
        activities.addView(text("Shopee Go: free turns and redemption require inspection of the active game. Paid extra turns are excluded.\nShopee Live: watch the eligible stream normally and claim when its countdown ends; automation is still being validated.\nPrizes: Candy, Bubble and Fruity can offer rewards after gameplay.\nPurchase reviews and cashback require real eligible purchases.",13,MUTED,false));
        addButton(activities,"Open Shopee Go",()->startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://shopee.com.my/m/99shopee-go")).setPackage(ClaimService.TARGET)),false);
        addButton(activities,"Open Shopee Prizes",()->startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://shopee.com.my/m/44shopee-prizes")).setPackage(ClaimService.TARGET)),false);
        LinearLayout daily=card();daily.addView(text("Your daily check-in",18,TEXT,true));space(daily,7);daily.addView(text(label(this,"dailyTask","Open the app and check rewards available to your account."),14,MUTED,false));
        boolean done=today().equals(prefs(this).getString("checkedDate",""));space(daily,14);daily.addView(text(done?"Recorded as checked today":"Not recorded today",13,done?ACCENT:MUTED,true));
        addButton(daily,"Open "+label(this,"appName","app"),()->openApp(this),true);
        addButton(daily,done?"Undo today's check-in record":"Mark as checked",()->{prefs(this).edit().putString("checkedDate",done?"":today()).apply();render();},false);
        space(daily,10);daily.addView(text("This records your check-in locally. Claim any available reward inside the app.",12,MUTED,false));
        LinearLayout reminder=card();reminder.addView(text("Daily reminder",18,TEXT,true));space(reminder,6);reminder.addView(text("A local notification around your chosen time. Delivery can be delayed by battery settings.",13,MUTED,false));
        Switch enabled=new Switch(this);enabled.setText("Remind me each day");enabled.setTextColor(TEXT);enabled.setTextSize(15);enabled.setPadding(0,dp(15),0,dp(8));enabled.setChecked(prefs(this).getBoolean("reminder",false));reminder.addView(enabled);
        enabled.setOnCheckedChangeListener((view,value)->{
            if(value&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},PERMISSION);return;}
            prefs(this).edit().putBoolean("reminder",value).apply();schedule(this);
        });
        String clock=String.format(Locale.getDefault(),"%02d:%02d",prefs(this).getInt("hour",9),prefs(this).getInt("minute",0));
        addButton(reminder,"Change reminder time · "+clock,()->new TimePickerDialog(this,(picker,h,m)->{prefs(this).edit().putInt("hour",h).putInt("minute",m).apply();schedule(this);render();},prefs(this).getInt("hour",9),prefs(this).getInt("minute",0),true).show(),false);
        LinearLayout journal=card();journal.addView(text(label(this,"metricName","Coins")+" journal",18,TEXT,true));space(journal,6);journal.addView(text("Manual records only. This is separate from your account balance.",13,MUTED,false));
        JSONArray rows=entries(this);long total=0,todayTotal=0;for(int i=0;i<rows.length();i++){JSONObject row=rows.optJSONObject(i);if(row!=null){total+=row.optLong("amount");if(today().equals(row.optString("date")))todayTotal+=row.optLong("amount");}}
        space(journal,16);journal.addView(text(String.valueOf(total)+" recorded",29,TEXT,true));journal.addView(text("Today: "+todayTotal+" · Earned minus spent entries",12,MUTED,false));
        addButton(journal,"Record coins earned",()->entry(false),true);addButton(journal,"Record coins spent",()->entry(true),false);
        if(rows.length()>0){space(journal,18);journal.addView(text("Recent entries",13,MUTED,true));for(int i=rows.length()-1;i>=Math.max(0,rows.length()-12);i--){JSONObject row=rows.optJSONObject(i);if(row==null)continue;space(journal,12);long amount=row.optLong("amount");journal.addView(text((amount>0?"+":"")+amount+" · "+row.optString("note","Coins"),14,TEXT,true));journal.addView(text(row.optString("date"),11,MUTED,false));}addButton(journal,"Remove last journal entry",()->new AlertDialog.Builder(this).setTitle("Remove last entry?").setMessage("This changes only this local journal.").setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->{JSONArray kept=entries(this);kept.remove(kept.length()-1);prefs(this).edit().putString("entries",kept.toString()).apply();render();}).show(),false);}
        content.addView(text("Open this companion again by long-pressing the app icon and choosing Coin rewards. Records stay in this app's private storage.",12,MUTED,false));
    }
    AlertDialog entry(boolean spent){
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(22),dp(10),dp(22),0);
        EditText amount=new EditText(this);amount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);amount.setHint("Number of coins");form.addView(amount);
        EditText note=new EditText(this);note.setHint(spent?"Where you spent them (optional)":"How you earned them (optional)");note.setSingleLine(true);form.addView(note);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(spent?"Record coins spent":"Record coins earned").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            try{long value=Long.parseLong(amount.getText().toString());if(value<1||value>10000000)throw new Exception();JSONArray rows=entries(this);if(rows.length()>=2000){Toast.makeText(this,"Journal limit reached (2,000 entries).",Toast.LENGTH_LONG).show();return;}JSONObject row=new JSONObject();row.put("amount",spent?-value:value);row.put("date",today());String memo=note.getText().toString().trim();row.put("note",memo.isEmpty()?(spent?"Spent":"Earned"):memo.substring(0,Math.min(100,memo.length())));rows.put(row);prefs(this).edit().putString("entries",rows.toString()).apply();dialog.dismiss();render();}catch(Exception e){amount.setError("Enter 1–10,000,000 coins");}
        }));dialog.show();return dialog;
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(request==PERMISSION){boolean allowed=results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED;prefs(this).edit().putBoolean("reminder",allowed).apply();schedule(this);render();if(!allowed)Toast.makeText(this,"Allow notifications in app settings to use reminders.",Toast.LENGTH_LONG).show();}}
}
