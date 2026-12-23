#!/usr/bin/env python3
"""Run the last crash's text for "Report a problem" on the JVM: causes and frames, which errors keep their own words, a
freeze's main thread and a native crash's tombstone. What Android hands over is checked on a device."""
from pathlib import Path
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parent))
from host_java import PACKAGE, run

SETTINGS = PACKAGE + 'settings/'
EXTRA = {
    'android/app/ActivityManager.java': '''package android.app; public class ActivityManager {
        public java.util.List<ApplicationExitInfo> getHistoricalProcessExitReasons(String p,int pid,int max){return null;}}''',
    'android/app/ApplicationExitInfo.java': '''package android.app; public class ApplicationExitInfo {
        public static final int REASON_CRASH_NATIVE=5,REASON_ANR=6;
        public long getTimestamp(){return 0;} public int getReason(){return 0;}
        public java.io.InputStream getTraceInputStream()throws java.io.IOException{return null;}}''',
    'android/content/Context.java': '''package android.content; public class Context {
        public static final String ACTIVITY_SERVICE="activity";
        public Object getSystemService(String name){return null;} public String getPackageName(){return "app.test";}
        public android.content.res.Resources getResources(){return null;}}''',
    'android/content/SharedPreferences.java': '''package android.content; public interface SharedPreferences {
        long getLong(String k,long d); String getString(String k,String d); Editor edit();
        interface Editor {Editor putLong(String k,long v); Editor putString(String k,String v); boolean commit();}}''',
    'android/content/res/Resources.java': '''package android.content.res; public class Resources {
        public static class NotFoundException extends RuntimeException {public NotFoundException(String m){super(m);}}}''',
    SETTINGS + 'Registry.java': '''package io.github.jordanwoodson.extension.shared.settings;
        final class Registry {String app="Twitch",version="1.2.3";}''',
    SETTINGS + 'Settings.java': '''package io.github.jordanwoodson.extension.shared.settings;
        public final class Settings {
          static android.content.SharedPreferences state(){return null;}
          static android.content.Context context(){return null;}
          static long processStart(){return 0;}
          static Registry registry(){return new Registry();}
          static String appVersion(android.content.Context c){return "32.5.0";}}''',
}

PROBE = r'''
import java.io.*;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

public class CrashReportProbe {
  static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
  static Object call(String name,Class<?> type,Object value)throws Exception{
    Method m=Class.forName("io.github.jordanwoodson.extension.shared.settings.CrashReport").getDeclaredMethod(name,type);
    m.setAccessible(true);return m.invoke(null,value);}
  static StackTraceElement[] frames(String owner,int count){
    StackTraceElement[] out=new StackTraceElement[count];
    for(int i=0;i<count;i++)out[i]=new StackTraceElement(owner,"m"+i,"SourceFile",i+1);
    return out;}

  /** A message in protocol buffer form: { field, value } pairs of a number, a text or another message. */
  static byte[] message(Object... parts)throws IOException{
    ByteArrayOutputStream out=new ByteArrayOutputStream();
    for(int i=0;i<parts.length;i+=2){
      int field=(Integer)parts[i];Object value=parts[i+1];
      if(value instanceof Long){varint(out,(long)field<<3);varint(out,(Long)value);continue;}
      byte[] data=value instanceof String?((String)value).getBytes(StandardCharsets.UTF_8):(byte[])value;
      varint(out,(long)field<<3|2);varint(out,data.length);out.write(data);}
    return out.toByteArray();}
  static void varint(ByteArrayOutputStream out,long value){
    while((value&~0x7fL)!=0){out.write((int)(value&0x7f|0x80));value>>>=7;}
    out.write((int)value);}

  public static void main(String[] args)throws Exception{
    Throwable root=new NoSuchFieldError("No field x in class La/b;");
    root.setStackTrace(frames("a.b",30));
    Throwable top=new IllegalStateException("token=secret of someone",root);
    top.setStackTrace(frames("tv.twitch.c",30));
    String text=(String)call("describe",Throwable.class,top);
    check(text.startsWith("java.lang.IllegalStateException\n  at tv.twitch.c.m0(SourceFile:1)\n"),"the error and its first frame: "+text);
    check(!text.contains("secret"),"an error's free text is kept: "+text);
    check(text.contains("Caused by: java.lang.NoSuchFieldError: No field x in class La/b;\n  at a.b.m0(SourceFile:1)"),"the cause: "+text);
    check(text.split("\n").length==1+12+1+8,"frames per error: "+text.split("\n").length);
    Throwable loop=new RuntimeException("a");
    for(int i=0;i<20;i++){loop=new RuntimeException("x",loop);loop.setStackTrace(frames("long.name.of.a.class.that.takes.room.C"+i,40));}
    text=(String)call("describe",Throwable.class,loop);
    check(text.length()<=2500&&text.matches("(?s).*\n(  at \\S+\\(SourceFile:\\d+\\)|Caused by: java.lang.RuntimeException)"),"a long chain is cut at a line: "+text.length());

    String trace="----- pid 1 -----\nCmd line: app\n\n\"Signal Catcher\" daemon prio=10\n  at not.This(X:1)\n\n"
      +"\"main\" prio=5 tid=1 Blocked\n  | group=\"main\"\n  at a.b.c(SourceFile:3)\n  - waiting to lock <0x01> (a java.lang.Object)\n"
      +"  at d.e.f(Native method)\n\n\"other\" prio=5\n  at not.That(X:1)\n";
    text=(String)call("mainThread",InputStream.class,new ByteArrayInputStream(trace.getBytes(StandardCharsets.UTF_8)));
    check(text.equals("  at a.b.c(SourceFile:3)\n  at d.e.f(Native method)\n"),"a freeze's main thread: "+text);

    byte[] frame=message(1,4096L,4,"player::decode(int)",5,12L,6,"/data/app/x==/lib/arm64/libplayer.so",8,"abcd");
    byte[] plain=message(1,1L,6,"/apex/com.android.runtime/lib64/bionic/libc.so");
    byte[] crashed=message(1,7L,2,"decoder",3,message(1,"x0",2,99999999999L),4,frame,4,plain);
    byte[] other=message(1,8L,4,message(4,"wrong"));
    byte[] tombstone=message(2,"fingerprint",5,1L,6,7L,10,message(1,11L,2,"SIGSEGV",3,1L,4,"SEGV_MAPERR"),14,"free text",
      16,message(1,8L,2,other),16,message(1,7L,2,crashed),20,5L);
    text=(String)call("tombstone",byte[].class,tombstone);
    check(text.equals("SIGSEGV SEGV_MAPERR\n  at libplayer.so (player::decode(int))\n  at libc.so\n"),"a native crash: "+text);
    for(int cut=0;cut<tombstone.length;cut+=7)call("tombstone",byte[].class,java.util.Arrays.copyOf(tombstone,cut));

    System.out.println("PASS: the last crash's text names errors and code, keeps free text out, and reads a freeze's and a native crash's record");
  }
}
'''

if __name__ == '__main__':
    run('CrashReportProbe', ['settings/CrashReport.java'], PROBE, [''], extra=EXTRA)
