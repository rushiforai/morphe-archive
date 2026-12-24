package xyz.urro.activityspoof;
import android.util.Log;
import java.util.*;
/** Failures only, once per kind and process. Nothing is written to storage. */
final class Trace {
 private static final Set<String> reported=new HashSet<>();
 private Trace(){}
 static synchronized void failed(String operation,Throwable error){
  if(reported.size()<32&&reported.add(operation))Log.w("ActivitySpoof",operation+" failed",error);
 }
}
