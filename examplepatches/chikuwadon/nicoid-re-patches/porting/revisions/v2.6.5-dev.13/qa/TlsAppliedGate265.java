import java.io.*;
import java.util.*;
import java.util.zip.*;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
/** Checks the effective APK, not just an early donor. */
public final class TlsAppliedGate265 {
 static final String GUARD="Le/e/a/MyPageSite299$Guard;",POLICY="Le/e/a/MyPageWebPolicy299;",HELPER="Le/e/a/WebTls265;";
 static Map<String,ClassDef> load(String f)throws Exception {
  Map<String,ClassDef> result=new TreeMap<>();try(ZipFile z=new ZipFile(f)){Enumeration<? extends ZipEntry> es=z.entries();
   while(es.hasMoreElements()){ZipEntry e=es.nextElement();if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
    for(ClassDef c:DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new BufferedInputStream(z.getInputStream(e))).getClasses()){
     if(result.put(c.getType(),c)!=null)throw new AssertionError("Duplicate "+c.getType());}
   }}
  return result;
 }
 static Set<String> prohibited=new TreeSet<>();
 static Set<String> sensitive=new TreeSet<>();
 static boolean target(String t){return t.startsWith("Le/e/a/MyPageSite299")||t.startsWith("Le/e/a/MyPageWeb")||t.startsWith("Le/e/a/WebTls265");}
 static boolean unsafe(String ref){
  return ref.contains("SslErrorHandler;->proceed(")||ref.contains("->setDefaultHostnameVerifier(")||ref.contains("->setHostnameVerifier(")||ref.contains("->setDefaultSSLSocketFactory(")||ref.contains("->setSSLSocketFactory(")||ref.contains("->sslSocketFactory(")||ref.contains("X509TrustManager;->checkServerTrusted(")||ref.contains("TrustManagerFactory;->init(")||ref.contains("SSLContext;->init(")||ref.contains("->addJavascriptInterface(");
 }
 static boolean safetySettings(String ref){return ref.contains("Landroid/webkit/WebSettings;->set")||ref.contains("Landroid/webkit/CookieManager;->set")||ref.contains("Le/e/a/MyPageWebPolicy299;->strict(")||ref.contains("Le/e/a/MyPageWebPolicy299;->navigation(")||ref.contains("Le/e/a/MyPageWebPolicy299;->subrequest(")||ref.contains("Le/e/a/MyPageWebPolicy299;->network(")||ref.contains("Le/e/a/MyPageBrowse266;->");}
 static void need(boolean ok,Object fail){if(!ok)throw new AssertionError(fail);}
 static class Inventory{
    Map<String,Integer> edges=new TreeMap<>(),unsafe=new TreeMap<>();
    Set<String> hooks=new TreeSet<>();boolean cancel=false,allReasons=false;
    void add(Map<String,Integer> x,String k){x.merge(k,1,Integer::sum);}
 }
 static Inventory audit(Map<String,ClassDef> all){
  Inventory a=new Inventory();
  for(ClassDef c:all.values()){if(!target(c.getType()))continue;
   need(c.getInterfaces().stream().noneMatch(t->t.contains("X509TrustManager")||t.contains("HostnameVerifier")),"trust manager in "+c.getType());
   for(Method m:c.getMethods()){
    if(m.getImplementation()==null)continue;int k=0;for(Instruction ins:m.getImplementation().getInstructions()){
     String ref=null;if(ins instanceof ReferenceInstruction){Reference r=((ReferenceInstruction)ins).getReference();if(r instanceof MethodReference)ref=r.toString();}
     if(c.getType().equals(GUARD)&&m.getName().equals("onReceivedSslError")&&k==0){
      need(ref!=null&&ref.equals("Landroid/webkit/SslErrorHandler;->cancel()V"),"SSL callback not cancel-first");a.cancel=true;
     }
     if(ref!=null){
      if(unsafe(ref))a.add(a.unsafe,c.getType()+" "+m.getName()+" "+ref);
      if(safetySettings(ref))a.add(a.edges,c.getType()+" "+m.getName()+" "+ref);
      if(ref.startsWith(HELPER+"->"))a.hooks.add(c.getType()+" "+m.getName()+" "+ref);
      if(ref.equals("Landroid/net/http/SslError;->hasError(I)Z"))a.allReasons=true;
     }k++;
    }
   }
  }
  return a;
 }
 public static void main(String[] args)throws Exception {
    Inventory old=audit(load(args[0])),n=audit(load(args[1]));
    need(n.cancel,"Missing Guard.onReceivedSslError");
    need(n.unsafe.keySet().equals(old.unsafe.keySet())&&n.unsafe.equals(old.unsafe),"changed TLS bypass references "+n.unsafe);
    need(n.allReasons,"Missing all reasons reference");
    Map<String,Integer> removedEdges=new TreeMap<>(old.edges);
    for(var e:n.edges.entrySet())if(removedEdges.getOrDefault(e.getKey(),0).equals(e.getValue()))removedEdges.remove(e.getKey());else if(removedEdges.containsKey(e.getKey()))removedEdges.put(e.getKey(),removedEdges.get(e.getKey())-e.getValue());
    need(removedEdges.values().stream().allMatch(v->v<=0),"TLS policy/owner settings call removed or moved: "+removedEdges);
    long active=n.hooks.stream().filter(s->!s.startsWith("Le/e/a/WebTls265")).count();
    need(active>=6,"effective TLS entrypoint hooks missing: "+n.hooks);
    need(n.hooks.stream().anyMatch(s->s.startsWith(GUARD+" onReceivedSslError ")&&s.contains("->cert(")),"SSL classification not wired");
    System.out.println("PASS effective SSL cancel-first, no trust/JS-bypass delta, "+old.edges.size()+" retained settings/policy edges, "+active+" external TLS hooks");
    for(String h:n.hooks)if(!h.startsWith("Le/e/a/WebTls265"))System.out.println(h);
 }
}
