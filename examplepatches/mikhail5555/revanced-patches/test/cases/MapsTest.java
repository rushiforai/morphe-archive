import android.content.Context; import android.content.pm.*;
import java.io.File; import java.net.*; import java.util.*;
/** Lets the real, patched map loader choose where the map code comes from. */
public class MapsTest {
 static final String V8="app.morphe.android.gms", V7="app.revanced.android.gms", GOOGLE="com.google.android.gms", OFFICIAL="0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7";
 static Set<String> official=new HashSet<>(); static ClassLoader code; static List<String> opened=new ArrayList<>();
 static class Pm extends PackageManager { public boolean hasSigningCertificate(String p,byte[] c,int t){ StringBuilder b=new StringBuilder(); for(byte x:c) b.append(String.format("%02x",x)); return t==1&&b.toString().equals(OFFICIAL)&&official.contains(p); } }
 static class Ctx extends Context { final String name; Ctx(String n){name=n;} public PackageManager getPackageManager(){return new Pm();} public String getPackageName(){return name;} public ClassLoader getClassLoader(){return code;} public Context getApplicationContext(){return this;}
  public Context createPackageContext(String p,int f){ opened.add(p); return new Ctx(p); } }
 public static void main(String[] a)throws Exception{ String want=a[0]; official.addAll(Arrays.asList(a[1].split(","))); code=a.length>2?new URLClassLoader(new URL[]{new File(a[2]).toURI().toURL()}):new URLClassLoader(new URL[0],null);
  Context c=null; try{ c=oak.b(new Ctx("nl.marktplaats.android"),null);}catch(Throwable t){ System.out.println("   "+t); }
  Context again=null; try{ again=oak.b(new Ctx("nl.marktplaats.android"),null);}catch(Throwable t){}
  boolean ok=c!=null&&c.getPackageName().equals(want)&&again==c; System.out.println((ok?"  pass  ":"  FAIL  ")+"maps from "+(c==null?"nowhere":c.getPackageName())); System.exit(ok?0:1); } }
