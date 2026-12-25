import java.io.*;import java.util.*;import java.util.zip.*;import java.util.regex.*;
import com.android.tools.smali.dexlib2.*;import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.iface.reference.*;import com.android.tools.smali.dexlib2.iface.instruction.*;import com.android.tools.smali.dexlib2.formatter.*;
public class SecurityBoundaryAudit{
 static DexFormatter f=DexFormatter.INSTANCE;
 static Pattern risk=Pattern.compile("L(android/webkit/(Web(View|Settings|ViewClient|ChromeClient|ResourceRequest|ResourceResponse)|SslErrorHandler|CookieManager|JavascriptInterface)|javax/net/ssl/|java/security/(KeyStore|cert/|MessageDigest|SecureRandom)|java/net/(URLConnection|HttpURLConnection|ServerSocket|Socket|URL;)|android/app/PendingIntent;|android/content/(Intent;|Context;|ContentResolver;|BroadcastReceiver;|FileProvider;)|android/os/Environment;|android/provider/(Settings|DocumentsContract|MediaStore)|java/(io/(FileOutputStream|FileInputStream|ObjectInputStream|File;)|util/zip/ZipEntry;))");
 static boolean isInteresting(String s){
  if(!risk.matcher(s).find())return false;
  if(s.startsWith("Landroid/content/Intent;"))return s.matches(".*->(parseUri|getParcelableExtra|getSerializableExtra|setData|setType|setClipData|addFlags|putExtra|setClassName|setComponent).*");
  if(s.startsWith("Landroid/content/Context;"))return s.matches(".*->(registerReceiver|openFileOutput|openFileInput|startActivity|startService|sendBroadcast|bindService|checkCalling).*");
  if(s.startsWith("Landroid/webkit/WebView;"))return s.matches(".*->(loadUrl|loadData|postUrl|evaluateJavascript|addJavascriptInterface|removeJavascriptInterface|setWebViewClient|setWebChromeClient|setDownloadListener).*");
  if(s.startsWith("Ljava/io/File;"))return s.matches(".*->(getCanonicalPath|getCanonicalFile|renameTo|delete|<init>).*");
  return true;
 }
 public static void main(String[]args)throws Exception{
 TreeSet<String> rows=new TreeSet<>();int count=0,instances=0;try(ZipFile z=new ZipFile(args[0])){
 for(ZipEntry e:Collections.list(z.entries()))if(e.getName().matches("classes[0-9]*\\.dex")){
 var d=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new BufferedInputStream(z.getInputStream(e)));
 for(ClassDef c:d.getClasses()){count++;String t=c.getType();String sup=c.getSuperclass();if(sup!=null&&risk.matcher(sup).find())rows.add(e.getName()+"\tDECL\t"+t+"\t"+sup);
 for(String it:c.getInterfaces())if(risk.matcher(it).find())rows.add(e.getName()+"\tDECL\t"+t+"\t"+it);
 for(var m:c.getMethods()){
  String call=f.getMethodDescriptor(m);
  for(var a:m.getAnnotations())if(a.getType().equals("Landroid/webkit/JavascriptInterface;"))rows.add(e.getName()+"\tJS_ANNOTATION\t"+call+"\t"+a.getType());
  if(m.getName().matches("onReceivedSslError|shouldInterceptRequest|shouldOverrideUrlLoading|onReceivedClientCertRequest|checkServerTrusted|checkClientTrusted|verify")&&m.getImplementation()!=null)if(sup!=null&&risk.matcher(sup).find()||c.getInterfaces().stream().anyMatch(it->risk.matcher(it).find()))rows.add(e.getName()+"\tIMPL\t"+call+"\t"+t);
  var b=m.getImplementation();if(b==null)continue;
  for(var i:b.getInstructions())if(i instanceof ReferenceInstruction ref&&ref.getReference() instanceof MethodReference mr){
   String sig=f.getMethodDescriptor(mr);if(!isInteresting(sig))continue;rows.add(e.getName()+"\t"+i.getOpcode().name+"\t"+call+"\t"+sig);instances++;}
 }
 }
 }
 }
 System.out.println("# classes "+count+" matching instruction instances "+instances+" distinct rows "+rows.size());
 for(String r:rows)System.out.println(r);
 }
}
