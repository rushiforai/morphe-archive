package xyz.urro.activityspoof;
import android.app.PendingIntent;
import android.os.*;
import java.util.*;

/**
 * Play services' SafeParcel wire format, read and written without the app's SDK classes. Those are
 * renamed, merged or inlined in optimized apps; the bytes exchanged with Play services never are.
 */
final class Codec {
 static final String SAMPLE="com.google.android.location.internal.EXTRA_ACTIVITY_RESULT";
 static final String SAMPLES=SAMPLE+"_LIST";
 static final String TRANSITION="com.google.android.location.internal.EXTRA_ACTIVITY_TRANSITION_RESULT";
 private static final String SERVICE="com.google.android.gms.location.internal.IGoogleLocationManagerService";
 private static final int OBJECT=0x4f45, MAX_EVENTS=256;
 // Transaction codes are unchanged across every published play-services-location release checked.
 private static final int SAMPLING=5, SAMPLING_REMOVE=6, SAMPLING_REQUEST=70, TRANSITION_REQUEST=72, TRANSITION_REMOVE=73;
 private Codec(){}

 /** One subscription change on its way to Play services. */
 static final class Call {
  final PendingIntent callback;final boolean transition,remove;final long interval;final int[] filters;
  Call(PendingIntent callback,boolean transition,boolean remove,long interval,int[] filters){this.callback=callback;this.transition=transition;this.remove=remove;this.interval=interval;this.filters=filters;}
 }
 static boolean candidate(int code){return code==SAMPLING||code==SAMPLING_REMOVE||code==SAMPLING_REQUEST||code==TRANSITION_REQUEST||code==TRANSITION_REMOVE;}

 /** Null for every other interface. The caller's parcel position is always restored. */
 static Call call(int code,Parcel data){
  if(data==null||!candidate(code))return null;
  int position=data.dataPosition();
  try{
   if(!addressed(data))return null;
   long interval=0;int[] filters=null;
   if(code==SAMPLING){interval=data.readLong();data.readInt();}
   else if(code==SAMPLING_REQUEST||code==TRANSITION_REQUEST){
    if(data.readInt()==0)return null;
    int end=begin(data);
    while(data.dataPosition()<end){
     int field=next(data),size=size(data,field),next=data.dataPosition()+size;
     if((field&0xffff)==1){if(code==TRANSITION_REQUEST)filters=pairs(data);else if(size==8)interval=data.readLong();}
     data.setDataPosition(next);
    }
    data.setDataPosition(end);
   }
   if(data.readInt()==0)return null;
   PendingIntent callback=PendingIntent.CREATOR.createFromParcel(data);
   if(callback==null)return null;
   return new Call(callback,code>=TRANSITION_REQUEST,code==SAMPLING_REMOVE||code==TRANSITION_REMOVE,interval,filters);
  }catch(RuntimeException e){Trace.failed("subscription_unreadable",e);return null;}
  finally{data.setDataPosition(position);}
 }
 /** The token's header length differs between Android releases, so find the name behind it. */
 private static boolean addressed(Parcel data){
  for(int offset=4;offset<=16&&offset+4<=data.dataSize();offset+=4){
   data.setDataPosition(offset);
   if(data.readInt()!=SERVICE.length())continue;
   data.setDataPosition(offset);
   if(SERVICE.equals(data.readString()))return true;
  }
  return false;
 }
 /**
  * False when Play services answered the transaction with an exception. Android also puts headers
  * there on success: -127 for audited permission use, -128 for StrictMode details.
  */
 static boolean accepted(Parcel reply){
  if(reply==null||reply.dataSize()==0)return true;
  int position=reply.dataPosition();
  try{reply.setDataPosition(0);int code=reply.readInt();return code==0||code==-127||code==-128;}
  catch(RuntimeException e){return true;}
  finally{reply.setDataPosition(position);}
 }

 /** Parcel keeps returning zero past its end without moving, which would never finish a loop. */
 private static int next(Parcel p){
  if(p.dataSize()-p.dataPosition()<4)throw new BadParcelableException("Truncated payload");
  return p.readInt();
 }
 private static int size(Parcel p,int header){
  int size=(header&0xffff0000)==0xffff0000?p.readInt():header>>>16;
  if(size<0||size>p.dataSize()-p.dataPosition())throw new BadParcelableException("Invalid field size");
  return size;
 }
 private static int begin(Parcel p){
  int header=next(p),size=size(p,header);
  if((header&0xffff)!=OBJECT)throw new BadParcelableException("Not a Play services object");
  return p.dataPosition()+size;
 }
 /** Every list we need holds objects whose first two fields are the activity and transition type. */
 private static int[] pairs(Parcel p){
  int count=p.readInt();
  if(count<0||count>MAX_EVENTS)throw new BadParcelableException("Invalid list size");
  int[] result=new int[count*2];int found=0;
  for(int i=0;i<count;i++){
   if(next(p)==0)continue;
   int end=begin(p);
   while(p.dataPosition()<end){
    int header=next(p),size=size(p,header),next=p.dataPosition()+size,id=header&0xffff;
    if((id==1||id==2)&&size==4)result[found*2+id-1]=p.readInt();
    p.setDataPosition(next);
   }
   p.setDataPosition(end);found++;
  }
  return found==count?result:Arrays.copyOf(result,found*2);
 }
 /** Activity and transition type pairs of a genuine transition result. */
 static int[] transitions(byte[] payload){
  if(payload==null)return new int[0];
  Parcel p=Parcel.obtain();
  try{
   p.unmarshall(payload,0,payload.length);p.setDataPosition(0);
   int end=begin(p);
   while(p.dataPosition()<end){
    int header=next(p),size=size(p,header),next=p.dataPosition()+size;
    if((header&0xffff)==1)return pairs(p);
    p.setDataPosition(next);
   }
   return new int[0];
  }finally{p.recycle();}
 }

 private static int open(Parcel p,int id){p.writeInt(id|0xffff0000);p.writeInt(0);return p.dataPosition();}
 private static void close(Parcel p,int start){int end=p.dataPosition();p.setDataPosition(start-4);p.writeInt(end-start);p.setDataPosition(end);}
 private static void integer(Parcel p,int id,int value){p.writeInt(id|4<<16);p.writeInt(value);}
 private static void number(Parcel p,int id,long value){p.writeInt(id|8<<16);p.writeLong(value);}
 private static int item(Parcel p){p.writeInt(0);return p.dataPosition();}
 private static byte[] finish(Parcel p,int start){close(p,start);return p.marshall();}

 static byte[] sample(int activity,int confidence){
  Parcel p=Parcel.obtain();
  try{
   int root=open(p,OBJECT),list=open(p,1);p.writeInt(1);
   int item=item(p),detected=open(p,OBJECT);integer(p,1,activity);integer(p,2,confidence);close(p,detected);close(p,item);close(p,list);
   number(p,2,System.currentTimeMillis());number(p,3,SystemClock.elapsedRealtime());integer(p,4,0);
   return finish(p,root);
  }finally{p.recycle();}
 }
 static byte[] transitions(List<int[]> events){
  Parcel p=Parcel.obtain();long time=SystemClock.elapsedRealtimeNanos();
  try{
   int root=open(p,OBJECT),list=open(p,1);p.writeInt(events.size());
   for(int[] e:events){int item=item(p),event=open(p,OBJECT);integer(p,1,e[0]);integer(p,2,e[1]);number(p,3,time++);close(p,event);close(p,item);}
   close(p,list);return finish(p,root);
  }finally{p.recycle();}
 }
}
