package xyz.urro.activityspoof;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.*;
import java.util.*;
import java.util.function.*;

/** The production codec and hooks against a host Parcel. No SDK, device or network needed. */
public final class CodecTest {
 private static final String SERVICE="com.google.android.gms.location.internal.IGoogleLocationManagerService";
 private static final int OBJECT=0x4f45;
 private static int checks;
 private static void check(boolean ok,String what){checks++;if(!ok)throw new AssertionError(what);}
 private static void same(int[] expected,int[] actual,String what){check(Arrays.equals(expected,actual),what+": "+Arrays.toString(actual));}

 // An independent writer, so a mistake shared by the codec's reader and writer can't cancel out.
 private static void object(Parcel p,int id,boolean wide,Runnable body){
  if(!wide){int at=p.dataPosition();p.writeInt(0);body.run();int end=p.dataPosition();p.setDataPosition(at);p.writeInt(id|end-at-4<<16);p.setDataPosition(end);return;}
  p.writeInt(id|0xffff0000);int at=p.dataPosition();p.writeInt(0);body.run();int end=p.dataPosition();p.setDataPosition(at);p.writeInt(end-at-4);p.setDataPosition(end);
 }
 private static void item(Parcel p,Runnable body){int at=p.dataPosition();p.writeInt(0);body.run();int end=p.dataPosition();p.setDataPosition(at);p.writeInt(end-at-4);p.setDataPosition(end);}
 private static void unknown(Parcel p,int id){object(p,id,true,()->{p.writeLong(-1);p.writeString("later SDK");});}
 /** A list of {activity,transition} objects as field 1, optionally surrounded by fields we don't know. */
 private static void pairs(Parcel p,boolean wide,boolean extra,int... values){
  object(p,OBJECT,true,()->{
   if(extra)unknown(p,9);
   object(p,1,true,()->{
    p.writeInt(values.length/2);
    for(int i=0;i<values.length;i+=2){int at=i;item(p,()->object(p,OBJECT,wide,()->{
     if(extra)unknown(p,7);
     p.writeInt(1|4<<16);p.writeInt(values[at]);p.writeInt(2|4<<16);p.writeInt(values[at+1]);
     if(extra)unknown(p,3);
    }));}
   });
   if(extra)unknown(p,2);
  });
 }
 private static byte[] bytes(Consumer<Parcel> body){Parcel p=Parcel.obtain();body.accept(p);return p.marshall();}
 private static Parcel request(String service,Consumer<Parcel> body){Parcel p=Parcel.obtain();p.writeInterfaceToken(service);body.accept(p);return p;}
 private static void callback(Parcel p,int id){p.writeInt(1);new PendingIntent(id).writeToParcel(p,0);}
 private static Codec.Call read(int code,Parcel p){
  int position=p.dataPosition();byte[] before=p.marshall();
  Codec.Call call=Codec.call(code,p);
  check(p.dataPosition()==position&&Arrays.equals(before,p.marshall()),"parcel left as it was, code "+code);
  return call;
 }

 private static void requests(){
  for(int words=1;words<=3;words++){
   Parcel.tokenWords=words;String where=" with "+words+" token words";
   Codec.Call c=read(5,request(SERVICE,p->{p.writeLong(30000);p.writeInt(1);callback(p,11);}));
   check(c!=null&&!c.transition&&!c.remove&&c.interval==30000&&c.callback.id==11&&c.filters==null,"legacy sampling"+where);
   c=read(6,request(SERVICE,p->callback(p,12)));
   check(c!=null&&!c.transition&&c.remove&&c.callback.id==12,"sampling removal"+where);
   for(boolean extra:new boolean[]{false,true}){
    c=read(70,request(SERVICE,p->{p.writeInt(1);object(p,OBJECT,true,()->{if(extra)unknown(p,8);p.writeInt(1|8<<16);p.writeLong(5000);if(extra)unknown(p,2);});callback(p,13);}));
    check(c!=null&&!c.transition&&!c.remove&&c.interval==5000&&c.callback.id==13,"sampling request"+where);
    for(boolean wide:new boolean[]{false,true}){
     c=read(72,request(SERVICE,p->{p.writeInt(1);pairs(p,wide,extra,0,0,0,1,7,0);callback(p,14);p.writeInt(99);}));
     check(c!=null&&c.transition&&!c.remove&&c.callback.id==14,"transition request"+where);
     same(new int[]{0,0,0,1,7,0},c.filters,"transition filters"+where);
    }
   }
   c=read(73,request(SERVICE,p->callback(p,15)));
   check(c!=null&&c.transition&&c.remove&&c.callback.id==15,"transition removal"+where);
  }
  Parcel sent=request(SERVICE,p->callback(p,16));sent.setDataPosition(8);
  check(read(6,sent)!=null,"any starting position");
 }
 private static void foreign(){
  check(Codec.call(5,null)==null,"no parcel");
  for(int code=0;code<120;code++)if(!Codec.candidate(code))check(read(code,request(SERVICE,p->callback(p,1)))==null,"unrelated code "+code);
  for(int code:new int[]{5,6,70,72,73}){
   check(read(code,request("com.example.IOther",p->callback(p,1)))==null,"another interface, code "+code);
   check(read(code,request(SERVICE.replace('I','J'),p->callback(p,1)))==null,"same length, another name, code "+code);
   check(read(code,Parcel.obtain())==null,"empty parcel, code "+code);
  }
  check(read(6,request(SERVICE,p->p.writeInt(0)))==null,"null callback");
  check(read(6,request(SERVICE,p->{p.writeInt(1);p.writeInt(0);}))==null,"callback without a binder");
  check(read(72,request(SERVICE,p->{p.writeInt(0);callback(p,1);}))==null,"null request");
 }
 private static void malformed(){
  // Stray bytes at the end once looped forever, and missing items once became IN_VEHICLE events.
  for(byte[] payload:new byte[][]{{0x45,0x4f,2,0,0,0},{0x45,0x4f,1,0,0},{0x45,0x4f,3,0,1,2,3}}){
   boolean refused=false;try{refused=Codec.transitions(payload).length==0;}catch(BadParcelableException e){refused=true;}
   check(refused,"stray trailing bytes");
  }
  Parcel shortList=Parcel.obtain();object(shortList,OBJECT,true,()->object(shortList,1,true,()->shortList.writeInt(3)));
  boolean invented;try{invented=Codec.transitions(shortList.marshall()).length>0;}catch(BadParcelableException e){invented=false;}
  check(!invented,"missing items are not events");
  Parcel whole=request(SERVICE,p->{p.writeInt(1);pairs(p,true,true,0,0,7,1);callback(p,1);});byte[] all=whole.marshall();
  for(int length=0;length<all.length;length++){Parcel p=Parcel.obtain();p.unmarshall(all,0,length);p.setDataPosition(0);check(read(72,p)==null,"request cut at "+length);}
  check(read(70,request(SERVICE,p->{p.writeInt(1);p.writeInt(0x1234|8<<16);p.writeLong(1);callback(p,1);}))==null,"not a SafeParcel object");
  for(int size:new int[]{-1,Integer.MIN_VALUE,Integer.MAX_VALUE,1<<20})
   check(read(70,request(SERVICE,p->{p.writeInt(1);p.writeInt(OBJECT|0xffff0000);p.writeInt(size);callback(p,1);}))==null,"object size "+size);
  for(int count:new int[]{-1,257,Integer.MAX_VALUE})
   check(read(72,request(SERVICE,p->{p.writeInt(1);object(p,OBJECT,true,()->object(p,1,true,()->p.writeInt(count)));callback(p,1);}))==null,"list size "+count);
  Codec.Call c=read(70,request(SERVICE,p->{p.writeInt(1);object(p,OBJECT,true,()->{p.writeInt(1|4<<16);p.writeInt(5);});callback(p,1);}));
  check(c!=null&&c.interval==0,"interval of another width is ignored");

  byte[] result=bytes(p->pairs(p,true,true,0,0,7,1));
  for(int length=0;length<result.length;length++){
   // Cut inside its first header a result looks empty. It must never look like events that weren't sent.
   int[] events;try{events=Codec.transitions(Arrays.copyOf(result,length));}catch(BadParcelableException e){events=new int[0];}
   same(new int[0],events,"result cut at "+length);
  }
  rejected(bytes(p->{p.writeInt(0x1234|4<<16);p.writeInt(0);}),"result of another type");
  rejected(bytes(p->object(p,OBJECT,true,()->{p.writeInt(1|0xffff0000);p.writeInt(-8);})),"negative field size");
  same(new int[0],Codec.transitions((byte[])null),"no payload");
  same(new int[0],Codec.transitions(bytes(p->object(p,OBJECT,true,()->unknown(p,4)))),"no event list");
 }
 private static void rejected(byte[] payload,String what){
  try{Codec.transitions(payload);}catch(BadParcelableException expected){checks++;return;}
  throw new AssertionError("Accepted "+what);
 }
 private static void results(){
  same(new int[]{0,0,3,1},Codec.transitions(bytes(p->pairs(p,false,true,0,0,3,1))),"genuine events between unknown fields");
  for(int[] events:new int[][]{{},{0,0},{0,1,3,0},{7,1,0,0,8,0}}){
   List<int[]> list=new ArrayList<>();for(int i=0;i<events.length;i+=2)list.add(new int[]{events[i],events[i+1]});
   same(events,Codec.transitions(Codec.transitions(list)),"round trip");
  }
  // Exact layout of a sample: result{1:[{1:type,2:confidence}],2:wall time,3:elapsed time,4:0}
  Parcel p=Parcel.obtain();byte[] sample=Codec.sample(3,87);p.unmarshall(sample,0,sample.length);p.setDataPosition(0);
  check(p.readInt()==(OBJECT|0xffff0000)&&p.readInt()==sample.length-8,"sample size");
  check(p.readInt()==(1|0xffff0000),"list field");int list=p.readInt(),end=p.dataPosition()+list;
  check(p.readInt()==1,"one activity");int item=p.readInt();check(p.dataPosition()+item==end,"item size");
  check(p.readInt()==(OBJECT|0xffff0000)&&p.readInt()==16,"activity object");
  check(p.readInt()==(1|4<<16)&&p.readInt()==3&&p.readInt()==(2|4<<16)&&p.readInt()==87,"type and confidence");
  check(p.dataPosition()==end&&p.readInt()==(2|8<<16)&&p.readLong()>0&&p.readInt()==(3|8<<16)&&p.readLong()==5000,"times");
  check(p.readInt()==(4|4<<16)&&p.readInt()==0&&p.dataPosition()==sample.length,"nothing after the last field");
 }
 private static void replies(){
  check(Codec.accepted(null)&&Codec.accepted(Parcel.obtain()),"one-way call");
  Parcel ok=Parcel.obtain();ok.writeNoException();check(Codec.accepted(ok)&&ok.dataPosition()==4,"accepted, position kept");
  for(int header:new int[]{-127,-128}){Parcel audited=Parcel.obtain();audited.writeInt(header);audited.writeInt(0);check(Codec.accepted(audited),"accepted behind header "+header);}
  Parcel denied=Parcel.obtain();denied.writeInt(-1);denied.setDataPosition(0);check(!Codec.accepted(denied)&&denied.dataPosition()==0,"rejected, position kept");
 }

 private static void transactions()throws Exception{
  int[] seen=new int[2];
  IBinder binder=(code,data,reply,flags)->{seen[0]=code;seen[1]=flags;if(reply!=null)reply.writeInt(flags==1?-1:0);return flags!=2;};
  Parcel data=request(SERVICE,p->callback(p,1));
  ReceiverRuntime.reset();
  check(ApiHooks.transact(binder,6,data,Parcel.obtain(),0)&&seen[0]==6&&ReceiverRuntime.changes.size()==1,"accepted change is reported");
  check(ApiHooks.transact(binder,6,data,Parcel.obtain(),1)&&seen[1]==1&&ReceiverRuntime.changes.size()==1,"rejected change is not");
  check(!ApiHooks.transact(binder,6,data,Parcel.obtain(),2)&&ReceiverRuntime.changes.size()==1,"unhandled change is not");
  check(ApiHooks.transact(binder,1,data,Parcel.obtain(),0)&&seen[0]==1&&ReceiverRuntime.changes.size()==1,"other calls pass through");
  ReceiverRuntime.broken=true;check(ApiHooks.transact(binder,6,data,Parcel.obtain(),0),"our failure stays ours");
  RemoteException dead=new RemoteException();
  try{ApiHooks.transact((c,d,r,f)->{throw dead;},6,data,Parcel.obtain(),0);check(false,"exception swallowed");}catch(RemoteException e){check(e==dead,"host sees its exception");}
 }
 private static void intents(){
  byte[] real=bytes(p->pairs(p,true,false,3,0));
  ReceiverRuntime.reset();Intent intent=new Intent().putExtra(Codec.TRANSITION,real);
  check(ApiHooks.getByteArrayExtra(intent,Codec.TRANSITION)==real,"genuine transition without an override");
  same(new int[]{3,0},ReceiverRuntime.genuine.get(0),"remembered transition");
  ReceiverRuntime.active=true;
  check(!ApiHooks.hasExtra(intent,Codec.TRANSITION),"transition withheld during an override");
  Intent own=new Intent().putExtra(Codec.TRANSITION,real).putExtra(Wire.SYNTHETIC,true);
  check(ApiHooks.getByteArrayExtra(own,Codec.TRANSITION)==real&&ReceiverRuntime.genuine.size()==2,"our own event is delivered untouched");

  byte[] still=Codec.sample(3,60);Intent sample=new Intent().putExtra(Codec.SAMPLE,still).putExtra(Codec.SAMPLES,new ArrayList<>(List.of("old")));
  byte[] shown=ApiHooks.getByteArrayExtra(sample,Codec.SAMPLE);
  check(shown!=still&&shown.length==still.length&&ReceiverRuntime.lastSample==still,"sample replaced and remembered");
  check(!sample.hasExtra(Codec.SAMPLES)&&sample.getBooleanExtra(Wire.SYNTHETIC,false),"no contradictory list left");
  check(ApiHooks.getByteArrayExtra(sample,Codec.SAMPLE)==shown,"replaced once");

  Intent odd=new Intent().putExtra(Codec.TRANSITION,new byte[]{1,2,3});ReceiverRuntime.reset();
  check(ApiHooks.getByteArrayExtra(odd,Codec.TRANSITION).length==3,"unreadable payload still reaches the app");
  Intent other=new Intent().putExtra("other",real);
  check(ApiHooks.getByteArrayExtra(other,"other")==real&&ReceiverRuntime.genuine.isEmpty()&&!ApiHooks.hasExtra(other,Codec.SAMPLE),"other extras");
  ReceiverRuntime.broken=true;check(ApiHooks.getByteArrayExtra(new Intent().putExtra(Codec.SAMPLE,still),Codec.SAMPLE)==still,"our failure leaves the sample alone");
 }
 public static void main(String[] args)throws Exception{
  Thread main=Thread.currentThread();
  Thread watchdog=new Thread(()->{try{Thread.sleep(20000);}catch(InterruptedException e){return;}
   System.err.println("Hung at:");for(StackTraceElement e:main.getStackTrace())System.err.println("  "+e);Runtime.getRuntime().halt(1);});
  watchdog.setDaemon(true);watchdog.start();
  requests();foreign();malformed();results();replies();transactions();intents();
  System.out.println("PASS "+checks+" codec, malformed input and hook checks");
 }
}
