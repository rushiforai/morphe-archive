package xyz.urro.activityspoof;
import android.Manifest;
import android.app.PendingIntent;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import java.util.*;
import org.json.*;

/** Subscription registry and virtual activity state, independent of the host application's code. */
public final class ReceiverRuntime {
 private static Context app;private static boolean started;
 private static final Handler main=new Handler(Looper.getMainLooper());
 private static final Map<String,Subscription> subscriptions=new LinkedHashMap<>();
 private static final Map<String,Claim> claims=new HashMap<>();
 private static final Map<String,Long> lastSequences=new LinkedHashMap<>();
 private static long order,dispatchCount,lastDispatch;
 private static byte[] lastRealSample;
 private static final Set<Integer> realActivities=new LinkedHashSet<>();
 private static final Map<ComponentName,ServiceConnection> probes=new HashMap<>();
 private ReceiverRuntime(){}
 public static synchronized void init(Context c){
  if(started)return;
  if(app==null){Context host=c.getApplicationContext();app=host==null?c:host;}
  started=true;recoverStored();
 }
 /** Null only before the process has an application. Providers don't start in secondary processes. */
 static synchronized Context context(){
  if(app==null)try{app=(Context)Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);}
  catch(ReflectiveOperationException e){Trace.failed("context",e);}
  return app;
 }
 private static boolean secondary(){return Build.VERSION.SDK_INT>=28&&!context().getApplicationInfo().processName.equals(android.app.Application.getProcessName());}
 static boolean permitted(){return Build.VERSION.SDK_INT<29||context().checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)==PackageManager.PERMISSION_GRANTED;}
 /** Runs after Play services accepted a subscription change, on whichever thread sent it. */
 static void changed(Codec.Call call){
  if(context()==null)return;
  JSONObject factory=CallbackFactories.describe(call.callback);
  main.post(()->apply(call,factory));
 }
 private static synchronized void apply(Codec.Call call,JSONObject factory){
  if(call.callback.getCreatorUid()!=android.os.Process.myUid())return;
  // Overrides arrive in the main process, so subscriptions made in any other one are handed over.
  if(secondary()){
   Subscription s=new Subscription("",call.callback,call.transition,call.interval,call.filters,factory);
   app.sendBroadcast(new Intent(app,RecoveryReceiver.class).putExtra(call.remove?"removed":"requested",s.save()));return;
  }
  change(call.callback,call.transition,call.remove,call.interval,call.filters,factory);
 }
 private static synchronized void change(PendingIntent callback,boolean transition,boolean remove,long interval,int[] filters,JSONObject factory){
  Subscription old=find(callback,transition);
  if(old!=null){subscriptions.remove(old.id);if(remove)old.recovery.cancel();}
  if(remove){if(old!=null)persist();return;}
  Subscription s=new Subscription(old==null?UUID.randomUUID().toString():old.id,callback,transition,interval,filters,factory);
  subscriptions.put(s.id,s);persist();
  Claim winner=winner();if(winner!=null)deliver(s,-1,winner.activity,winner.confidence);
  hello();
 }
 private static Subscription find(PendingIntent callback,boolean transition){for(Subscription s:subscriptions.values())if(s.transition==transition&&s.callback.equals(callback))return s;return null;}
 private static JSONObject factory(Bundle b){try{String value=b.getString("factory");return value==null?null:new JSONObject(value);}catch(JSONException e){return null;}}
 static synchronized void handover(Bundle b,boolean remove){
  if(b==null)return;PendingIntent callback=b.getParcelable("callback");
  if(callback!=null&&callback.getCreatorUid()==android.os.Process.myUid())change(callback,b.getBoolean("transition"),remove,b.getLong("interval"),b.getIntArray("filters"),factory(b));
 }
 private static void persist(){
  try{
   JSONArray records=new JSONArray();
   for(Subscription s:subscriptions.values()){
    JSONObject factory=s.factory;
    if(factory==null)continue; // Created by framework code we can't see; live delivery still works.
    JSONArray filters=new JSONArray();for(int value:s.filters)filters.put(value);
    records.put(new JSONObject().put("id",s.id).put("factory",factory).put("transition",s.transition).put("interval",s.interval).put("filters",filters));
   }
   app.getSharedPreferences("xyz.urro.activityspoof.registry",0).edit().putString("subscriptions",records.toString()).apply();
  }catch(Exception e){Trace.failed("registry_save",e);}
 }
 private static void recoverStored(){
  try{
   JSONArray records=new JSONArray(app.getSharedPreferences("xyz.urro.activityspoof.registry",0).getString("subscriptions","[]"));
   for(int i=0;i<records.length();i++){
    JSONObject r=records.getJSONObject(i);PendingIntent callback=CallbackFactories.reacquire(app,r.getJSONObject("factory"));
    if(callback==null||callback.getCreatorUid()!=android.os.Process.myUid())continue;
    JSONArray values=r.getJSONArray("filters");int[] filters=new int[values.length()];for(int j=0;j<filters.length;j++)filters[j]=values.getInt(j);
    Subscription s=new Subscription(r.getString("id"),callback,r.getBoolean("transition"),r.getLong("interval"),filters,r.getJSONObject("factory"));
    subscriptions.put(s.id,s);
   }
   if(!subscriptions.isEmpty())main.post(ReceiverRuntime::hello);
  }catch(Exception e){Trace.failed("registry_recovery",e);}
 }
 private static final class Subscription {
  final String id;final PendingIntent callback,recovery;final boolean transition;final long interval;final int[] filters;final JSONObject factory;
  int virtual=-1;boolean entered;
  Subscription(String id,PendingIntent p,boolean transition,long interval,int[] filters,JSONObject factory){
   this.id=id;this.factory=factory;callback=p;this.transition=transition;this.interval=interval;this.filters=filters==null?new int[0]:filters.clone();
   if(id.isEmpty()){recovery=null;return;}
   Bundle saved=save();Intent intent=new Intent(app,RecoveryReceiver.class).setData(Uri.parse("activity-spoof://recovery/"+id)).putExtra("subscription",saved);
   recovery=PendingIntent.getBroadcast(app,0,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  }
  Bundle save(){Bundle b=new Bundle();b.putString("id",id);b.putParcelable("callback",callback);b.putBoolean("transition",transition);b.putLong("interval",interval);b.putIntArray("filters",filters);if(factory!=null)b.putString("factory",factory.toString());return b;}
  boolean wants(int activity,int event){for(int i=0;i+1<filters.length;i+=2)if(filters[i]==activity&&filters[i+1]==event)return true;return false;}
 }
 static synchronized void restore(Bundle b){
  if(b==null)return;String id=b.getString("id");PendingIntent callback=b.getParcelable("callback");
  if(id==null||callback==null||subscriptions.containsKey(id)||callback.getCreatorUid()!=android.os.Process.myUid())return;
  if(find(callback,b.getBoolean("transition"))!=null)return;
  Subscription s=new Subscription(id,callback,b.getBoolean("transition"),b.getLong("interval"),b.getIntArray("filters"),factory(b));
  subscriptions.put(id,s);persist();Claim winner=winner();if(winner!=null)deliver(s,-1,winner.activity,winner.confidence);
 }
 static synchronized Bundle capabilities(){Bundle b=new Bundle();ArrayList<PendingIntent> tokens=new ArrayList<>();for(Subscription s:subscriptions.values())tokens.add(s.recovery);b.putParcelableArrayList("recovery",tokens);b.putInt("count",tokens.size());Claim winner=winner();b.putInt("effective_activity",winner==null?-1:winner.activity);b.putLong("dispatch_count",dispatchCount);b.putLong("last_dispatch_ms",lastDispatch);return b;}
 private static final class Claim {
  int activity,confidence;long sequence,priority;IBinder lifetime;IBinder.DeathRecipient death;
 }
 static void claim(int uid,Bundle b){
  final Bundle copy=new Bundle(b);main.post(()->accept(uid,copy));
 }
 private static synchronized void accept(int uid,Bundle b){
  String session=b.getString("session");IBinder lifetime=b.getBinder("lifetime");int type=b.getInt("activity",-1),confidence=b.getInt("confidence",-1);long sequence=b.getLong("sequence",-1);
  if(session==null||session.length()>80||lifetime==null||!Transmitter.valid(type)||confidence<0||confidence>100||sequence<0)return;
  String source=uid+":"+session;Claim old=claims.get(source);
  if(sequence<=lastSequences.getOrDefault(source,-1L)||!lifetime.isBinderAlive())return;
  lastSequences.put(source,sequence);if(lastSequences.size()>256)lastSequences.remove(lastSequences.keySet().iterator().next());
  Claim before=winner();int previous=before==null?-1:before.activity, previousConfidence=before==null?-1:before.confidence;
  if(!b.getBoolean("active")){
   if(old==null)return;claims.remove(source);old.lifetime.unlinkToDeath(old.death,0);
  }else{
   Claim next=old==null?new Claim():old;
   boolean changed=old==null||old.activity!=type||old.confidence!=confidence;
   next.activity=type;next.confidence=confidence;next.sequence=sequence;if(changed)next.priority=++order;
   if(old==null){next.lifetime=lifetime;next.death=()->main.post(()->gone(source));try{lifetime.linkToDeath(next.death,0);}catch(RemoteException e){return;}}
   claims.put(source,next);
  }
  Claim after=winner();int current=after==null?-1:after.activity;
  if(previous!=current||before!=null&&after!=null&&previousConfidence!=after.confidence)
   for(Subscription s:new ArrayList<>(subscriptions.values()))deliver(s,previous,current,after==null?0:after.confidence);
 }
 private static synchronized void gone(String source){Claim before=winner();Claim removed=claims.remove(source);if(removed==null)return;Claim after=winner();int previous=before==null?-1:before.activity,current=after==null?-1:after.activity;if(previous!=current)for(Subscription s:new ArrayList<>(subscriptions.values()))deliver(s,previous,current,after==null?0:after.confidence);}
 private static Claim winner(){Claim best=null;for(Claim c:claims.values())if(best==null||c.priority>best.priority)best=c;return best;}
 static synchronized void realTransitions(int[] events){
  for(int i=0;i+1<events.length;i+=2)if(events[i+1]==0)realActivities.add(events[i]);else realActivities.remove(events[i]);
 }
 static synchronized boolean active(){return winner()!=null&&permitted();}
 /** Bytes to show the app instead of a genuine sample, or null to leave it alone. */
 static synchronized byte[] sampleOverride(byte[] genuine){
  if(genuine!=null)lastRealSample=genuine;Claim c=winner();return c==null||!permitted()?null:Codec.sample(c.activity,c.confidence);
 }
 private static void deliver(Subscription s,int previous,int current,int confidence){
  if(!permitted())return;
  try{
   byte[] result;
   if(s.transition){
    ArrayList<int[]> events=new ArrayList<>();
    if(s.entered&&s.virtual!=current&&s.wants(s.virtual,1))events.add(new int[]{s.virtual,1});
    if(!s.entered&&current>=0)for(int real:realActivities)if(real!=current&&s.wants(real,1))events.add(new int[]{real,1});
    if(current>=0&&s.virtual!=current&&s.wants(current,0))events.add(new int[]{current,0});
    if(current<0)for(int real:realActivities)if(s.wants(real,0))events.add(new int[]{real,0});
    s.entered=current>=0;s.virtual=current;
    if(events.isEmpty())return;
    result=Codec.transitions(events);
   }else{if(current<0){if(lastRealSample==null)return;result=lastRealSample;}else result=Codec.sample(current,confidence);s.virtual=current;}
   s.callback.send(app,0,new Intent().putExtra(s.transition?Codec.TRANSITION:Codec.SAMPLE,result).putExtra(Wire.SYNTHETIC,true));dispatchCount++;lastDispatch=SystemClock.elapsedRealtime();
  }catch(PendingIntent.CanceledException e){subscriptions.remove(s.id);s.recovery.cancel();persist();}
   catch(Exception e){Trace.failed("dispatch",e);}
 }
 /** Registration notification is a short query; it doesn't keep an inactive transmitter alive. */
 private static void hello(){
  if(app==null)return;
  for(ResolveInfo r:app.getPackageManager().queryIntentServices(new Intent(Wire.TX),0)){
   ComponentName name=new ComponentName(r.serviceInfo.packageName,r.serviceInfo.name);
   if(probes.containsKey(name)||!Wire.trusted(app,name))continue;
   ServiceConnection connection=new ServiceConnection(){
    public void onServiceConnected(ComponentName n,IBinder binder){
     try{Bundle query=Wire.request("hello");query.putParcelable("receiver",new ComponentName(app,Endpoint.class));Bundle state=Wire.call(binder,query);if(state.getBoolean("active")){
      int uid=app.getPackageManager().getPackageUid(n.getPackageName(),0);claim(uid,state);
     }}catch(Exception e){Trace.failed("hello",e);}
     finally{close();}
    }
    void close(){try{app.unbindService(this);}catch(RuntimeException ignored){}probes.remove(name);}
    public void onServiceDisconnected(ComponentName n){close();}
    public void onNullBinding(ComponentName n){close();}
   };
   probes.put(name,connection);try{if(!app.bindService(new Intent().setComponent(name),connection,Context.BIND_AUTO_CREATE))probes.remove(name);}catch(RuntimeException e){probes.remove(name);}
  }
 }
}
