package haodh;
/** A valid current preview may open the reader while the cold loader finishes its background jobs. */
public final class ReaderReady {
 public static void publish(Object reader,int index){
  try {
   if(index!=(Integer)NativeAiQueue.field(reader,"t1") || !(Boolean)NativeAiQueue.field(reader,"p1"))return;
   String engine=String.valueOf(NativeAiQueue.call(NativeAiQueue.field(reader,"X"),"getValue"));
   if(!BoundedAiQueue.allowed(engine))return;
   Object layout=NativeAiQueue.call(NativeAiQueue.field(reader,"i1"),"b",Integer.valueOf(index));
   if(layout==null || NativeAiQueue.call(layout,"c").toString().trim().isEmpty())return;
   SavedReader.schedule(reader,index);
   Object state=NativeAiQueue.field(reader,"l2");Class<?> row=Class.forName("cfc");
   java.lang.reflect.Method copy=row.getMethod("a",row,boolean.class,boolean.class,boolean.class,String.class,String.class,boolean.class,String.class,int.class);
   for(;;){Object old=NativeAiQueue.call(state,"getValue");
    if(!(Boolean)NativeAiQueue.field(old,"a"))return;
    Object next=copy.invoke(null,old,false,false,false,null,null,false,null,0x7e);
    if(Boolean.TRUE.equals(NativeAiQueue.call(state,"k",old,next)))break;
   }
   android.util.Log.i("HaoDHReader","Current preview opened cover gate");
  }catch(Exception failure){android.util.Log.w("HaoDHReader","Preview gate: "+failure.getClass().getSimpleName());}
 }
 public static boolean keepTitle(Object reader){
  try{return BoundedAiQueue.allowed(String.valueOf(NativeAiQueue.call(NativeAiQueue.field(reader,"X"),"getValue")));}
  catch(Exception error){return false;}
 }
 public static String savedTitle(Object reader,String value){return keepTitle(reader)?null:value;}
}
