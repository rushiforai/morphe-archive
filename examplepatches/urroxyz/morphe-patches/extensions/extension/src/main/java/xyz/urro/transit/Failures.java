package xyz.urro.transit;

import android.util.Log;
import java.util.HashSet;
import java.util.Set;

/** Failures only, once per kind and process. Nothing is written to storage. */
final class Failures {
 private static final Set<String> reported=new HashSet<>();
 private Failures(){}
 static synchronized void report(String what,Throwable error){
  if(reported.size()<32&&reported.add(what))Log.w("TransitMorphe",what+" failed; leaving Transit unchanged",error);
 }
}
