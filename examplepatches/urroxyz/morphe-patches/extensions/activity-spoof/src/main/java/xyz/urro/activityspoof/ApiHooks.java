package xyz.urro.activityspoof;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.*;

/** Call-site adapters for Android framework methods, which no optimizer can rename. None may break the host. */
public final class ApiHooks {
 private ApiHooks(){}
 public static boolean transact(IBinder binder,int code,Parcel data,Parcel reply,int flags)throws RemoteException{
  Codec.Call call=Codec.candidate(code)?Codec.call(code,data):null;
  boolean handled=binder.transact(code,data,reply,flags);
  if(call!=null&&handled&&Codec.accepted(reply))try{ReceiverRuntime.changed(call);}catch(RuntimeException e){Trace.failed("subscription",e);}
  return handled;
 }
 public static boolean hasExtra(Intent intent,String name){normalize(intent);return intent.hasExtra(name);}
 public static Bundle getExtras(Intent intent){normalize(intent);return intent.getExtras();}
 public static byte[] getByteArrayExtra(Intent intent,String name){
  if(Codec.SAMPLE.equals(name)||Codec.TRANSITION.equals(name))normalize(intent);
  return intent.getByteArrayExtra(name);
 }
 public static java.io.Serializable getSerializableExtra(Intent intent,String name){
  if(Codec.SAMPLES.equals(name)||Codec.SAMPLE.equals(name))normalize(intent);
  return intent.getSerializableExtra(name);
 }
 /** Before the app reads a genuine result, remember it and apply the active override to it. */
 private static void normalize(Intent intent){
  if(intent==null)return;
  try{
   boolean sample=intent.hasExtra(Codec.SAMPLE)||intent.hasExtra(Codec.SAMPLES),transition=intent.hasExtra(Codec.TRANSITION);
   if(!sample&&!transition||intent.getBooleanExtra(Wire.SYNTHETIC,false))return;
   if(transition){
    ReceiverRuntime.realTransitions(Codec.transitions(intent.getByteArrayExtra(Codec.TRANSITION)));
    // Contradictory physical transitions are withheld while the override is active.
    if(ReceiverRuntime.active())intent.removeExtra(Codec.TRANSITION);
   }
   if(sample){
    byte[] replacement=ReceiverRuntime.sampleOverride(intent.getByteArrayExtra(Codec.SAMPLE));
    if(replacement!=null){intent.removeExtra(Codec.SAMPLES);intent.putExtra(Codec.SAMPLE,replacement);intent.putExtra(Wire.SYNTHETIC,true);}
   }
  }catch(RuntimeException e){Trace.failed("result",e);}
 }
}
