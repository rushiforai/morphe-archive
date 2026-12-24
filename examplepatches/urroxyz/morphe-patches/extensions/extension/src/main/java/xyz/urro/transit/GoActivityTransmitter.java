package xyz.urro.transit;
import android.content.Context;
import android.content.Intent;
import android.os.*;

/** Publishes the active GO model's vehicle state independently of alerts and translations. */
public final class GoActivityTransmitter {
 private static final String SERVICE="com.thetransitapp.droid.shared.service.GoService";
 private static final Handler main=new Handler(Looper.getMainLooper());
 private static Context context;
 private static boolean aboard,published,queued,serviceStopped,settling;
 private static final GoLiveRide live=new GoLiveRide();
 /** Set by a background live edge; held until GoService publishes a different (fresh) TripDetails. */
 private static Boolean liveAboard;private static Object liveBasis;
 private static PowerManager.WakeLock awake;
 private static final Runnable read=()->{queued=false;readActiveTrip();};
 private static final Runnable settle=()->{settling=false;applyEdge(live.settle(SystemClock.elapsedRealtime()));};
 private GoActivityTransmitter(){}
 public static void init(Context c){context=c.getApplicationContext();}
 static void onLive(Context c,Object data){
  if(c==null||!TransitHooks.activityFeature())return;
  init(c);
  GoLiveRide.Snapshot snapshot=GoLiveRide.read(data);
  if(snapshot!=null){long now=SystemClock.elapsedRealtime();main.post(()->applyLive(snapshot,now));}
  schedule();
 }
 /** The trip screen's model pauses in the background; the live notification keeps updating. */
 private static void applyLive(GoLiveRide.Snapshot snapshot,long now){
  if(context==null||serviceStopped)return;
  Boolean edge=live.next(snapshot,now);
  if(!live.leaving())cancelSettle();
  else if(aboard&&!settling){
   // Arriving is often the last update Transit sends, so nothing else would end the ride.
   settling=true;main.postDelayed(settle,GoLiveRide.EXIT_SETTLE_MS);stayAwake();
  }
  applyEdge(edge);
 }
 private static void applyEdge(Boolean edge){
  if(edge==null||edge==aboard||serviceStopped)return;
  liveAboard=edge;liveBasis=activeModel();aboard=edge;evaluate();
 }
 /** With the screen off the CPU may sleep through the settle delay. Bounded, once per alighting. */
 private static void stayAwake(){
  try{
   if(awake==null){
    awake=context.getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"TransitMorphe:alighting");
    awake.setReferenceCounted(false);
   }
   awake.acquire(GoLiveRide.EXIT_SETTLE_MS+2000);
  }catch(RuntimeException e){Failures.report("Alighting wake lock",e);}
 }
 private static void cancelSettle(){
  if(!settling)return;
  settling=false;main.removeCallbacks(settle);
  try{if(awake!=null&&awake.isHeld())awake.release();}catch(RuntimeException e){Failures.report("Alighting wake lock",e);}
 }
 /** GoService's own model holder, or null when GO isn't running. */
 private static Object viewModel()throws ReflectiveOperationException{
  return Class.forName(SERVICE,true,context.getClassLoader()).getField("e").get(null);
 }
 private static Object value(Object viewModel)throws ReflectiveOperationException{
  Object state=viewModel.getClass().getField("e").get(viewModel);
  return state==null?null:state.getClass().getMethod("getValue").invoke(state);
 }
 private static Object activeModel(){
  try{Object vm=viewModel();return vm==null?null:value(vm);}
  catch(ReflectiveOperationException|LinkageError|RuntimeException e){return null;}
 }
 /** Every Transit model callback passes here; only the trip model matters. */
 public static void onModel(Object model){
  if(model!=null&&model.getClass().getName().equals("djinni.java.src.TripDetails"))schedule();
 }
 private static void schedule(){
  if(!TransitHooks.activityFeature())return;
  main.post(()->{if(!queued){queued=true;main.postDelayed(read,16);}});
 }
 /** Read GoService's own model; an unrelated itinerary preview mustn't change activity. */
 private static void readActiveTrip(){
  if(context==null)return;
  if(serviceStopped){aboard=false;evaluate();return;}
  try{
   Object vm=viewModel();
   if(vm==null){aboard=false;evaluate();return;}
   Object trip=value(vm);
   if(liveAboard!=null){if(trip==liveBasis)return;liveAboard=null;liveBasis=null;}
   GoVehicleState.State next=GoVehicleState.fromTrip(trip);
   if(next==GoVehicleState.State.UNKNOWN)return; // missing data never changes the last known state
   aboard=next==GoVehicleState.State.ABOARD;evaluate();
  }catch(ReflectiveOperationException|LinkageError|RuntimeException e){Failures.report("Reading the active GO trip",e);}
 }
 /** Explicit service cancellation, never a missing or temporary notification model. */
 public static void serviceCommand(Intent intent){
  if(intent==null||!TransitHooks.activityFeature())return;
  if("start-go".equals(intent.getAction()))main.post(()->{serviceStopped=false;resetLive();schedule();});
  else if((SERVICE+".ACTION_CLEANUP_AND_STOP").equals(intent.getAction()))stop();
 }
 /** Inherited onDestroy: runs for every lifecycle service, so only GoService counts. */
 public static void serviceDestroyed(Object owner){
  if(owner==null||!owner.getClass().getName().equals(SERVICE))return;
  LiveReminders.release();
  if(TransitHooks.activityFeature())stop();
 }
 private static void resetLive(){cancelSettle();live.reset();liveAboard=null;liveBasis=null;}
 static void preferenceChanged(){main.post(GoActivityTransmitter::evaluate);schedule();}
 static void stop(){main.post(()->{main.removeCallbacks(read);queued=false;serviceStopped=true;resetLive();aboard=false;evaluate();});}
 private static void evaluate(){
  if(context==null)return;
  try{
   boolean enabled=TransitHooks.activityFeature()&&context.getSharedPreferences("xyz.urro.transit.go.v1",0).getBoolean("activity_spoof",false);
   boolean desired=enabled&&aboard;if(desired==published)return;
   Class<?> transmitter=Class.forName("xyz.urro.activityspoof.Transmitter",true,context.getClassLoader());
   if(desired)transmitter.getMethod("set",Context.class,int.class,int.class).invoke(null,context,0,100);
   else transmitter.getMethod("clear",Context.class).invoke(null,context);
   published=desired;
  }catch(ReflectiveOperationException|LinkageError|RuntimeException e){Failures.report("Activity transmission",e);}
 }
}
