package xyz.urro.activityspoof;
import android.app.PendingIntent;
import android.os.*;
import com.google.android.gms.common.api.internal.IStatusCallback;
import com.google.android.gms.location.*;
import java.lang.reflect.*;
import java.util.*;

/** The codec against Google's own classes, in both directions. */
public final class FiltersTest {
 private static int checks;
 private static void check(boolean ok,String what){checks++;if(!ok)throw new AssertionError(what);}
 private static ActivityTransition transition(int activity,int type){return new ActivityTransition.Builder().setActivityType(activity).setActivityTransition(type).build();}
 private static <T extends Parcelable> T read(Parcelable.Creator<T> creator,byte[] bytes){
  Parcel p=Parcel.obtain();p.unmarshall(bytes,0,bytes.length);p.setDataPosition(0);T value=creator.createFromParcel(p);
  check(p.dataPosition()==bytes.length,"Google's reader consumed everything");return value;
 }

 /** Google's IGoogleLocationManagerService proxy; parameter types select the method, not R8's names. */
 private static Codec.Call send(int code,Object... arguments)throws Exception{
  Codec.Call[] result=new Codec.Call[1];int[] codes={-1};
  IBinder binder=(c,data,reply,flags)->{codes[0]=c;result[0]=Codec.call(c,data);reply.writeNoException();reply.setDataPosition(0);return true;};
  Constructor<?> constructor=Class.forName("com.google.android.gms.internal.location.zzt").getDeclaredConstructor(IBinder.class);
  constructor.setAccessible(true);Object proxy=constructor.newInstance(binder);
  for(Method m:proxy.getClass().getMethods()){
   Class<?>[] types=m.getParameterTypes();
   if(m.getDeclaringClass()!=proxy.getClass()||types.length!=arguments.length)continue;
   boolean fits=true;
   for(int i=0;i<types.length;i++){Object a=arguments[i];fits&=a instanceof Long?types[i]==long.class:a instanceof Boolean?types[i]==boolean.class:types[i].isInstance(a);}
   if(!fits)continue;
   m.setAccessible(true);m.invoke(proxy,arguments);
   if(codes[0]==code)return result[0];
  }
  throw new AssertionError("Google's proxy never sent "+code);
 }
 public static void main(String[] args)throws Exception{
  ActivityTransitionRequest request=new ActivityTransitionRequest(Arrays.asList(transition(0,0),transition(0,1),transition(7,0)));
  PendingIntent callback=new PendingIntent(42);
  IStatusCallback status=(IStatusCallback)Proxy.newProxyInstance(FiltersTest.class.getClassLoader(),new Class<?>[]{IStatusCallback.class},(o,m,a)->null);
  for(int words=1;words<=3;words++){
   Parcel.tokenWords=words;
   Codec.Call c=send(72,request,callback,status);
   check(c!=null&&c.transition&&!c.remove&&c.callback.id==42&&Arrays.equals(new int[]{0,0,0,1,7,0},c.filters),"transition request");
   c=send(73,callback,status);check(c!=null&&c.transition&&c.remove&&c.callback.id==42,"transition removal");
   c=send(5,5000L,true,callback);check(c!=null&&!c.transition&&!c.remove&&c.interval==5000&&c.callback.id==42,"legacy sampling");
   c=send(6,callback);check(c!=null&&!c.transition&&c.remove&&c.callback.id==42,"sampling removal");
   Constructor<?> sampling=null;for(Constructor<?> k:Class.forName("com.google.android.gms.location.zzb").getDeclaredConstructors())if(k.getParameterCount()==9)sampling=k;
   sampling.setAccessible(true);
   c=send(70,sampling.newInstance(7000L,true,null,"tag",new int[]{0,3},false,"app",0L,null),callback,status);
   check(c!=null&&!c.transition&&!c.remove&&c.interval==7000&&c.callback.id==42,"sampling request");
  }
  ActivityRecognitionResult sample=read(ActivityRecognitionResult.CREATOR,Codec.sample(0,100));
  check(sample.getMostProbableActivity().getType()==0&&sample.getMostProbableActivity().getConfidence()==100&&sample.getProbableActivities().size()==1&&sample.getElapsedRealtimeMillis()==5000&&sample.getTime()>0,"sample read by Google's class");
  List<ActivityTransitionEvent> events=read(ActivityTransitionResult.CREATOR,Codec.transitions(Arrays.asList(new int[]{3,1},new int[]{0,0}))).getTransitionEvents();
  check(events.size()==2&&events.get(0).getActivityType()==3&&events.get(0).getTransitionType()==1&&events.get(1).getActivityType()==0&&events.get(1).getTransitionType()==0,"events read by Google's class");
  check(events.get(0).getElapsedRealTimeNanos()<events.get(1).getElapsedRealTimeNanos(),"events in order");
  Parcel p=Parcel.obtain();new ActivityTransitionResult(Arrays.asList(new ActivityTransitionEvent(3,0,1),new ActivityTransitionEvent(3,1,2))).writeToParcel(p,0);
  check(Arrays.equals(new int[]{3,0,3,1},Codec.transitions(p.marshall())),"events written by Google's class");
  System.out.println("PASS "+checks+" checks against Google's location SDK classes");
 }
}
