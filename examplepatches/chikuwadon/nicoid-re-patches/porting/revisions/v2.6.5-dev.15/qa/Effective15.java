import java.io.*;import java.util.*;import java.util.regex.*;import java.util.zip.*;
import com.android.tools.smali.baksmali.Adaptors.ClassDefinition;
import com.android.tools.smali.baksmali.BaksmaliOptions;
import com.android.tools.smali.baksmali.formatter.BaksmaliWriter;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
/** Applied APK only. Method-level ownership gate for feed persistence and UI highlight routes. */
public final class Effective15 {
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
   Set<String> allowedRemoved=Set.of();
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
 // Exact reverse projection in actual applied Smali. Blank lines / label renumbering
 // are assembly presentation, not a permitted change to the original semantics.
 static String compact(String s){
   StringBuilder b=new StringBuilder();Map<String,String> labels=new LinkedHashMap<>();
   Pattern l=Pattern.compile("(?<![A-Za-z0-9_]):(?:cond|goto|try_start|try_end|catchall|catch|pswitch|sswitch|array|label)_[a-zA-Z0-9_]+");
   for(String line:s.split("\\n")){
     line=line.trim();if(line.isEmpty()||line.startsWith("#"))continue;
     Matcher m=l.matcher(line);StringBuffer w=new StringBuffer();while(m.find()){
       String lx=labels.computeIfAbsent(m.group(),k->":L"+labels.size());m.appendReplacement(w,lx);
     }m.appendTail(w);b.append(w).append('\n');
   }return b.toString();
 }
 static String removeOnce(String s,String block,String to){
   int i=s.indexOf(block);need(i>=0&&i==s.lastIndexOf(block),"bad reverse projection "+block);
   return s.substring(0,i)+to+s.substring(i+block.length());
 }
 static String plain(String s){return Arrays.stream(s.split("\\n")).map(String::trim).filter(x->!x.isEmpty()&&!x.startsWith("#")).reduce("",(a,b)->a+b+"\n");}
 static String body(Map<String,ClassDef> a,String c,String name)throws Exception{
   for(var x:methods(raw(a,c)).entrySet())if(x.getKey().startsWith(name+"("))return x.getValue();throw new AssertionError(c+" "+name);
 }
 static void feed(Map<String,ClassDef> o,Map<String,ClassDef> n)throws Exception{
   Set<String> NONE=Set.of();
   unchanged(o,n,"FollowFeed",Set.of("load","select"),NONE,NONE);
   unchanged(o,n,"FollowFeed$Rows",Set.of("getView"),NONE,NONE);
   String oldLoad=body(o,"FollowFeed","load"),newLoad=body(n,"FollowFeed","load");
   String load=plain(newLoad);
   String saved="invoke-static {p0}, Le/e/a/NicoRepoPrefs265;->restore(Landroid/content/Context;)I\nmove-result v7\niput v7, v0, Le/e/a/FollowFeed$State;->filter:I\naput-object v0, v6, v7\n";
   load=removeOnce(load,saved,"aput-object v0, v6, v2\n");
   String seed="iget v8, v0, Le/e/a/FollowFeed$State;->filter:I\niput v8, v6, Le/e/a/Ui110$Swipe;->selected:I\n";
   load=removeOnce(load,seed,"");
   need(compact(oldLoad).equals(compact(load)),"unexpected original load control/state difference");
   String oldSel=body(o,"FollowFeed","select"),newSel=body(n,"FollowFeed","select");
   String store="invoke-virtual {v0, p2}, Le/e/a/Ui110$Tabs;->select(I)V\ninvoke-static {p0, p2}, Le/e/a/NicoRepoPrefs265;->save(Landroid/content/Context;I)V\n";
   String compat="invoke-virtual {v0, p2}, Le/e/a/Ui110$Tabs;->select(I)V\n";
   need(compact(oldSel).equals(compact(removeOnce(plain(newSel),store,compat))),"unexpected select guard/owner/request difference");
   // Original date header uses v3=24dp, v7=12dp; insertion follows the
   // header-only branch when value is an Integer. Recycle resets per getView.
   String rows=plain(body(n,"FollowFeed$Rows","getView"));
   Pattern edit=Pattern.compile("(?m)^move/from16 v3, p1\nif-nez v3, (:[a-zA-Z0-9_]+)\nconst/16 v3, 0x8\ngoto (:[a-zA-Z0-9_]+)\n\\1\nconst/16 v3, 0x10\n\\2\nconst/16 v7, 0x8\n");
   Matcher m=edit.matcher(rows);need(m.find(),"header 8/16/8dp branch missing");
   String trimmed=rows.substring(0,m.start())+rows.substring(m.end());need(!m.find(),"duplicate header change");
   need(compact(body(o,"FollowFeed$Rows","getView")).equals(compact(trimmed)),"unexpected row layout/recycling/empty/marker control difference");
   for(String c:List.of("FollowFeed$State","FollowFeed$1","FollowFeed$2","FollowFeed$$ExternalSyntheticLambda16","FollowFeed$$ExternalSyntheticLambda17","Ui110$Swipe","Ui110$Tabs","NicoRepoSwipe270","FeedLocalSearch259","FeedFollowChooser271","CompactFeed257","FeedRefresh209","ListSignal264"))
     need(raw(o,c).equals(raw(n,c)),"original selection/lifecycle/layout owner changed "+c);
   refs(n,"NicoRepoPrefs265","restore","PreferenceManager;->getDefaultSharedPreferences","NicoRepoPrefs265;->read","NicoRepoPrefs265;->normalized");
   refs(n,"NicoRepoPrefs265","save","PreferenceManager;->getDefaultSharedPreferences","NicoRepoPrefs265;->read","SharedPreferences;->edit","SharedPreferences$Editor;->putInt","SharedPreferences$Editor;->apply");
   refs(n,"NicoRepoPrefs265","read","SharedPreferences;->getInt");
   String pref=raw(n,"NicoRepoPrefs265");need(pref.contains("nicoid_nicorepo_tab_v1")&&pref.contains("Ljava/lang/ClassCastException;"),"typed pref fallback missing");
   need(count(code(n,"NicoRepoPrefs265","save"),"SharedPreferences$Editor;->apply")==1,"unexpected save count");
   for(String no:List.of("->commit(","->remove(","->clear(","->putString(","->putBoolean(","->putLong(","->request(","->loadUrl(","->getCookie("))
     need(scanFamily(n,"NicoRepoPrefs265",no)==0,"unexpected preference side effect "+no);
   need(scanFamily(n,"FollowFeed","NicoRepoPrefs265;->restore")==1&&scanFamily(n,"FollowFeed","NicoRepoPrefs265;->save")==1,"extra feed read/write site");
   System.out.println("FEED PASS exact reverse projection preserves all existing calls/ownership/request/restore paths; date-header 8/16/8 only");
 }
 static void highlight(Map<String,ClassDef> o,Map<String,ClassDef> n)throws Exception{
   Set<String> NONE=Set.of();
   // Existing shared palette and rendering engines cannot change. Widen only the old
   // neutral method, without widening the old state behavior or action colors.
   unchanged(o,n,"PressFeedback",NONE,NONE,Set.of("neutral"));
   String oldPress=raw(o,"PressFeedback"),newPress=raw(n,"PressFeedback");
   need(oldPress.replace(".method private static neutral(",".method static neutral(").equals(newPress),"existing pressure state/algorithm changed");
   unchanged(o,n,"MorphCommand264",Set.of("<init>"),Set.of("<init>"),NONE);
   Map<String,String> beforeMorph=methods(raw(o,"MorphCommand264")),afterMorph=methods(raw(n,"MorphCommand264"));
   String oldctor=beforeMorph.get("<init>(Landroid/content/Context;II)V");
   String wrap=plain(afterMorph.get("<init>(Landroid/content/Context;II)V"));
   need(wrap.contains("const/4 v0, 0x0\ninvoke-direct {p0, p1, p2, p3, v0}, Le/e/a/MorphCommand264;-><init>(Landroid/content/Context;IIZ)V\nreturn-void"),"old Morph callers no longer use false");
   String m2=plain(afterMorph.get("<init>(Landroid/content/Context;IIZ)V"));
   Pattern opt=Pattern.compile("(?m)^if-eqz p4, (:[a-zA-Z0-9_]+)\ninvoke-static \\{p1\\}, Le/e/a/PressFeedback;->neutral\\(Landroid/content/Context;\\)I\nmove-result v0\nconst/high16 p2, -0x1000000\nor-int/2addr v0, p2\niput v0, p0, Le/e/a/MorphCommand264;->ink:I\niput v0, p0, Le/e/a/MorphCommand264;->accent:I\ngoto (:[a-zA-Z0-9_]+)\n\\1\n");
   Matcher z=opt.matcher(m2);need(z.find(),"Morph exact neutral opt-in branch missing");
   String end=z.group(2)+"\n";String projection=m2.substring(0,z.start())+m2.substring(z.end());
   projection=removeOnce(projection,end,"").replace("<init>(Landroid/content/Context;IIZ)V","<init>(Landroid/content/Context;II)V").replace(".registers 7",".registers 6");
   need(compact(oldctor).equals(compact(projection)),"original Morph(false) semantics changed");
   unchanged(o,n,"PlayerPanel310",Set.of("face","feedback"),NONE,NONE);
   String faceOld=body(o,"PlayerPanel310","face"),faceNew=body(n,"PlayerPanel310","face");
   need(compact(faceOld.replace("UiDialogs;->accent(","PressFeedback;->neutral(")).equals(compact(faceNew)), "player face shape/base/accessibility altered");
   String fNew=body(n,"PlayerPanel310","feedback");
   need(plain(fNew).contains("const/16 v0, 0x8\ninvoke-static {p0, v0}, Le/e/a/NeutralHighlight265;->player(Landroid/view/View;I)V\nreturn-void"),"real player feedback route or radius changed");
   unchanged(o,n,"Registration265",Set.of("input","rowRipple","show","styleCreateButton"),NONE,NONE);
   unchanged(o,n,"Registration265$Tile",Set.of("<init>"),NONE,NONE);
   unchanged(o,n,"QueueDialog265",Set.of("getView"),NONE,NONE);
   refs(n,"Registration265","styleCreateButton","UiDialogs;->actionButton","->setForeground(","NeutralHighlight265;->secondary");
   refs(n,"Registration265","show","PlaybackSession;->showForm","->setForeground(","NeutralHighlight265;->secondary");
   refs(n,"Registration265","input","PressFeedback;->neutral");
   refs(n,"Registration265","rowRipple","NeutralHighlight265;->color","PlaylistVisualD2;->shape","Landroid/graphics/drawable/RippleDrawable;-><init>");
   refs(n,"Registration265$Tile","<init>","NeutralHighlight265;->selected","UiDialogs;->actionTextAccent","StateListDrawable;->addState");
   literal(code(n,"Registration265$Tile","<init>"),56,"registration min row");
   refs(n,"QueueDialog265","getView","NeutralHighlight265;->selected","NeutralHighlight265;->action","->setActivated(","->showMeta(");
   literal(code(n,"QueueDialog265","getView"),72,"queue min row");
   refs(n,"NeutralHighlight265","color","PressFeedback;->neutral");
   refs(n,"NeutralHighlight265","selected","PressFeedback;->neutral","UiDialogs;->glassTabSelection36","PlaylistVisualD2;->mix","PlaylistVisualD2;->surface");
   refs(n,"NeutralHighlight265","secondary","View;->getBackground","RippleDrawable;->setColor");
   refs(n,"NeutralHighlight265","action","MorphCommand264;-><init>(Landroid/content/Context;IIZ)V");
   refs(n,"NeutralHighlight265","player","StateListDrawable;->addState","NeutralHighlight265;->color","PlaylistVisualD2;->shape","RippleDrawable;-><init>");
   var states=code(n,"NeutralHighlight265","player");
   need(count(states,"StateListDrawable;->addState")==3,"disabled/selected/idle distinct");
   literal(states,0x10100a1,"player state selected");literal(states,-0x101009e,"player state disabled");
   need(count(states,"->setBackground(")==1&&count(states,"->setForeground(")==1,"must install single background and clear old foreground");
   // The frozen compile path uses D8 --min-api 26. It intentionally folds the
   // Java API>=23 branch; the direct View.setForeground call is valid Android 8+.
   need(count(states,"->setPaddingRelative(")==1&&count(states,"->setPadding(")==1,"player spacing/RTL preservation absent");
   need(scanFamily(n,"NeutralHighlight265","->setBackground(")==1&&scanFamily(n,"NeutralHighlight265","->setForeground(")==1,"other owner background changes");
   for(String no:List.of("UiDialogs;->accent(","UiDialogs;->primaryAccent(","UiDialogs;->actionTextAccent(","->setTextColor(","->setChecked(","->setActivated(","->setSelected(","->setOnClickListener(","->setEnabled("))
     need(scanFamily(n,"NeutralHighlight265",no)==0,"highlight changes action/state/icon "+no);
   for(String c:List.of("UiDialogs","GlassDraft264","ThemeChoice","PlaylistVisualD2","ExpressiveControl264","PlayerPanel310$Glyph","PlayerPanel311","PlayerPanel311$State","Registration265$Adapter","Registration265$1","QueueDialog265$Holder","QueueDialog265$Drag","QueueSession265","QueueMetadata265","SessionOrder265","CastQueue265","PlayingRows265","MyPageSite299","MyPageSite299$Guard","MyPageBrowse266","MyPageWebPolicy299","WebResourcePolicy265","WebTls265","WebTls265$State","MyPageWebSession299"))
     need(raw(o,c).equals(raw(n,c)),"protected style/owner/ABI/security "+c);
   System.out.println("HIGHLIGHT PASS original shared layers preserved; neutral selected/press separated from original real player state/icon, registration and queue state");
 }
 public static void main(String[] args)throws Exception{
   need(args.length==2,"usage: Effective15 BASELINE_APK CANDIDATE_APK");
   Map<String,ClassDef> o=load(args[0]),n=load(args[1]);
   feed(o,n);highlight(o,n);
 }
}
