import java.io.*;import java.util.*;import java.util.regex.*;import java.util.zip.*;
import com.android.tools.smali.baksmali.Adaptors.ClassDefinition;
import com.android.tools.smali.baksmali.BaksmaliOptions;
import com.android.tools.smali.baksmali.formatter.BaksmaliWriter;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
/** Applied APK only. Method-level ownership gate for TLS/UI native entry points. */
public final class Effective14 {
 static final String B="Le/e/a/";
 static Map<String,ClassDef> load(String p)throws Exception{
   Map<String,ClassDef> r=new HashMap<>();try(ZipFile z=new ZipFile(p)){var en=z.entries();while(en.hasMoreElements()){var e=en.nextElement();if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
   for(var c:DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new BufferedInputStream(z.getInputStream(e))).getClasses())if(r.put(c.getType(),c)!=null)throw new AssertionError(c.getType());}}return r;
 }
 static String raw(Map<String,ClassDef> all,String c)throws Exception{
   BaksmaliOptions o=new BaksmaliOptions();o.debugInfo=true;o.accessorComments=false;o.sequentialLabels=true;
   StringWriter w=new StringWriter();ClassDefinition d=new ClassDefinition(o,all.get(B+c+";"));d.writeTo(new BaksmaliWriter(w));need(!d.hadValidationErrors(),c+" structural issue");
   return w.toString().replaceAll("(?m)^([ \\t]+const-string)/jumbo(?= [vp][0-9]+, )","$1");
 }
 static Map<String,String> methods(String txt){
   Pattern p=Pattern.compile("(?ms)^\\.method ([^\\n]+)\\n.*?^\\.end method$");
   Matcher m=p.matcher(txt);Map<String,String> r=new TreeMap<>();while(m.find()){
    String header=m.group(1),key=header.substring(header.lastIndexOf(' ')+1);
    if(r.put(key,m.group())!=null)throw new AssertionError(key);
   }
   long count=Pattern.compile("(?m)^\\.method ").matcher(txt).results().count();
   need(r.size()==count,"method census incomplete "+r.size()+"/"+count);
   return r;
 }
 static boolean is(Set<String> x,String full){return x.contains(full.substring(0,full.indexOf('(')));}
 static void need(boolean b,Object s){if(!b)throw new AssertionError(s);}
 static void unchanged(Map<String,ClassDef> o,Map<String,ClassDef> n,String owner,Set<String> change,Set<String> added,Set<String> visibility)throws Exception{
   Map<String,String> a=methods(raw(o,owner)),b=methods(raw(n,owner));need(!a.isEmpty(),owner+" no methods");
   Set<String> keys=new TreeSet<>(b.keySet());keys.removeAll(a.keySet());need(keys.stream().allMatch(k->is(added,k)),"unexpected added "+owner+keys);
   Set<String> removed=new TreeSet<>(a.keySet());removed.removeAll(b.keySet());
   Set<String> allowedRemoved=owner.equals("MyPageBrowse266")?Set.of("widget(Ljava/net/URI;Ljava/lang/String;)Z","officialFreeCampaign(Ljava/net/URI;Ljava/net/URI;)Z"):Set.of();
   need(removed.equals(allowedRemoved),"unexpected removed method "+owner+" "+removed);
   for(String k:removed){
    need(a.get(k).startsWith(".method private static "),"not private obsolete method "+k);
    String ref=B+owner+";->"+k;
    for(ClassDef d:n.values())for(Method m:d.getMethods())if(m.getImplementation()!=null)for(Instruction i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction){Reference z=((ReferenceInstruction)i).getReference();if(z instanceof MethodReference&&((MethodReference)z).getDefiningClass().equals(B+owner+";"))need(!z.toString().equals(ref),"remaining reference to removed "+ref);}
   }

   Set<String> diff=new TreeSet<>();
   for(String k:a.keySet()){
    if(removed.contains(k))continue;
    String before=a.get(k),after=b.get(k);
    if(is(visibility,k))before=before.replaceFirst("\\.method private static ",".method static ");
    if(!before.equals(after))diff.add(k);
   }
   need(diff.stream().allMatch(k->is(change,k)),owner+" unexpected methods "+diff);
   for(String name:change)need(diff.stream().anyMatch(k->k.startsWith(name+"(")),owner+" missing change "+name);
   for(String name:added)need(keys.stream().anyMatch(k->k.startsWith(name+"(")),owner+" missing added "+name);
   System.out.println("Method scope "+owner+" changed="+diff.size()+" added="+keys.size()+" removed="+removed.size()+" unchanged/visibility-only="+(a.size()-diff.size()-removed.size()));
 }
 static List<Instruction> code(Map<String,ClassDef> all,String c,String m){
  ClassDef d=all.get(B+c+";");if(d==null)throw new AssertionError("missing "+c);
  for(Method x:d.getMethods())if(x.getName().equals(m)&&x.getImplementation()!=null){List<Instruction> r=new ArrayList<>();x.getImplementation().getInstructions().forEach(r::add);return r;}
  throw new AssertionError("method missing "+c+" "+m);
 }
 static String call(Instruction i){if(i instanceof ReferenceInstruction){Reference r=((ReferenceInstruction)i).getReference();if(r instanceof MethodReference)return r.toString();}return "";}
 static long count(List<Instruction> body,String ref){return body.stream().filter(i->call(i).contains(ref)).count();}
 static void refs(Map<String,ClassDef> all,String c,String m,String... rs){var b=code(all,c,m);for(String s:rs)need(count(b,s)>0,c+" "+m+" missing "+s);}
 static void literal(List<Instruction> b,int val,String m){need(b.stream().anyMatch(i->i instanceof NarrowLiteralInstruction&&((NarrowLiteralInstruction)i).getNarrowLiteral()==val),m+" missing "+val);}
 static long scanFamily(Map<String,ClassDef> all,String prefix,String needle){
   long count=0;for(var c:all.values())if(c.getType().startsWith(B+prefix))for(var m:c.getMethods())if(m.getImplementation()!=null)for(var i:m.getImplementation().getInstructions())if(call(i).contains(needle))count++;
   return count;
 }
 public static void main(String[] args)throws Exception{
  Map<String,ClassDef> o=load(args[0]),n=load(args[1]);
  Set<String> NONE=Set.of();
  unchanged(o,n,"MyPageSite299$Guard",Set.of("sub"),NONE,NONE);
  unchanged(o,n,"MyPageBrowse266",Set.of("network","subrequest"),NONE,Set.of("service","publicWeb"));
  unchanged(o,n,"MyPageWebPolicy299",Set.of("network","subrequest","scripts","<clinit>"),NONE,NONE);
  String p0=methods(raw(o,"MyPageWebPolicy299")).get("<clinit>()V"),p1=methods(raw(n,"MyPageWebPolicy299")).get("<clinit>()V");
  String marker="    const-string v0, \"([a-z0-9-]+[.])*nimg[.]jp|"; Pattern dead=Pattern.compile("(?ms)^"+Pattern.quote(marker)+".*?"+Pattern.quote("    sput-object v0, Le/e/a/MyPageWebPolicy299;->PATTERN1:Ljava/util/regex/Pattern;\n\n"));
  Matcher removedPattern=dead.matcher(p0);need(removedPattern.find(),"missing old PATTERN1 initializer");
  String trimmed=removedPattern.replaceFirst("");need(trimmed.equals(p1),"other <clinit> change");
  Set<String> oldFields=new TreeSet<>(),newFields=new TreeSet<>();
  for(Field f:o.get(B+"MyPageWebPolicy299;").getFields())oldFields.add(f.getName());
  for(Field f:n.get(B+"MyPageWebPolicy299;").getFields())newFields.add(f.getName());
  need(oldFields.remove("PATTERN1")&&oldFields.equals(newFields),"unexpected policy field changes");
  for(ClassDef d:n.values())for(Method m:d.getMethods())if(m.getImplementation()!=null)for(Instruction ins:m.getImplementation().getInstructions())if(ins instanceof ReferenceInstruction){Reference r=((ReferenceInstruction)ins).getReference();if(r instanceof FieldReference){FieldReference f=(FieldReference)r;need(!(f.getDefiningClass().equals(B+"MyPageWebPolicy299;")&&f.getName().equals("PATTERN1")),"remaining dead pattern reference");}}

  unchanged(o,n,"MyPageWebTrace300",Set.of("blocked"),NONE,NONE);
  unchanged(o,n,"MyPageWebProbe302",Set.of("event","report"),NONE,NONE);
  unchanged(o,n,"PlaylistQueueD6",Set.of("run"),NONE,NONE);
  unchanged(o,n,"PlaylistTabD5",Set.of("snapshot"),NONE,NONE);
  unchanged(o,n,"VideoDetails",NONE,Set.of("queueMetadataCache265"),NONE);
  // These sensitive app owners are byte-for-byte normalized unchanged.
  for(String c:List.of("MyPageSite299","MyPageSite299$Install","MyPageWebSession299","WebTls265","WebTls265$State","VideoMetadata192","SessionOrder265","CastQueue265","UiDialogs","PressFeedback","GlassDraft264"))
    need(raw(o,c).equals(raw(n,c)),"changed protected effective owner "+c);
  refs(n,"MyPageSite299$Guard","sub","WebResourcePolicy265;->resourceRequest");
  refs(n,"MyPageSite299$Guard","shouldInterceptRequest","MyPageBrowse266;->network","MyPageSite299$Guard;->sub");
  refs(n,"WebResourcePolicy265","resourceRequest","WebResourceRequest;->getRequestHeaders");
  for(String cls:List.of("MyPageBrowse266","MyPageWebPolicy299")){
   refs(n,cls,"network","WebResourcePolicy265;->network");refs(n,cls,"subrequest","WebResourcePolicy265;->resource");
  }
  var ssl=code(n,"MyPageSite299$Guard","onReceivedSslError");
  need(call(ssl.get(0)).equals("Landroid/webkit/SslErrorHandler;->cancel()V"),"SSL not cancel-first");
  refs(n,"MyPageSite299$Guard","onReceivedSslError","WebTls265;->cert","WebTls265;->fatal");
  for(String forbidden:List.of("SslErrorHandler;->proceed(","->addJavascriptInterface(","->setDefaultHostnameVerifier(","->setHostnameVerifier(","X509TrustManager;->checkServerTrusted(","SSLContext;->init(","CookieManager;->setCookie(","->loadUrl(","->setAllowFileAccess(","->setMixedContentMode(")){
    need(scanFamily(n,"WebResourcePolicy265",forbidden)==0,"new rule side effect "+forbidden);
  }
  refs(n,"PlaylistQueueD6","run","QueueMetadata265;->playlistRow");
  refs(n,"PlaylistTabD5","snapshot","QueueMetadata265;->captureTab");
  refs(n,"QueueSession265","prepared","QueueMetadata265;->rows");
  var cache=code(n,"VideoDetails","queueMetadataCache265");
  need(count(cache,"SessionCookies194;->same314(J)Z")==2&&count(cache,"syncDetailsEpoch314()V")==1&&cache.stream().anyMatch(i->i.getOpcode()==Opcode.MONITOR_ENTER),"unsafe detail cache ownership");
  need(scanFamily(n,"QueueMetadata265","VideoDetails;->queueMetadataCache265")>0&&scanFamily(n,"QueueMetadata265","VideoMetadata192;->watch")>0,"missing real metadata paths");
  need(scanFamily(n,"QueueMetadata265","Review181;->latest")==0&&scanFamily(n,"QueueMetadata265","SeriesMetadata215;->cached")==0,"unscoped auth cache");
  refs(n,"QueueDialog265","showMeta","QueueDialog265;->secondsFor","QueueDialog265;->thumbFor","ShortImages;->load");
  List<Instruction> show=code(n,"Registration265","show");need(count(show,"PressFeedback;->force")==0,"rectangular foreground remains");
  refs(n,"Registration265","show","styleCreateButton","PlaybackSession;->showForm","->setForeground(");
  refs(n,"Registration265","styleCreateButton","UiDialogs;->actionButton","->setForeground(");
  need(count(code(n,"Registration265$Tile","<init>"),"Registration265;->compactLabel")==2,"child inset reset missing");
  literal(code(n,"Registration265$Tile","<init>"),56,"row min-height");
  var measure=code(n,"Registration265$1","onMeasure");literal(measure,0x80000000,"AT_MOST content-bound measurement");need(count(measure,"->getMode(")>0&&count(measure,"->makeMeasureSpec(")>0,"no adaptive measure");
  System.out.println("PASS exact retained TLS/credentials/Glass, expected policy methods, native queue metadata ingress/cache, UI layout/ripple hooks");
 }
}
