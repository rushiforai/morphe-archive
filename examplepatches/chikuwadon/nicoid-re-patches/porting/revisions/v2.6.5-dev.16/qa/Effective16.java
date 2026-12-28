import java.io.*;import java.util.*;import java.util.regex.*;import java.util.zip.*;
import com.android.tools.smali.baksmali.Adaptors.ClassDefinition;
import com.android.tools.smali.baksmali.BaksmaliOptions;
import com.android.tools.smali.baksmali.formatter.BaksmaliWriter;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
/** Applied APK only. Method-level ownership gate for feature-specific motion, native request result and actual owner routes. */
public final class Effective16 {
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
 static ClassDef get(Map<String,ClassDef> a,String c){ClassDef d=a.get(c.startsWith("L")&&c.endsWith(";")?c:B+c+";");need(d!=null,"missing class "+c);return d;}
 static List<Instruction> exact(Map<String,ClassDef> a,String owner,String signature){
  for(Method m:get(a,owner).getMethods())if(m.toString().endsWith("->"+signature)&&m.getImplementation()!=null){List<Instruction> r=new ArrayList<>();m.getImplementation().getInstructions().forEach(r::add);return r;}
  throw new AssertionError(owner+" missing exact method "+signature);
 }
 static String rawFull(Map<String,ClassDef> all,String full)throws Exception{
   BaksmaliOptions o=new BaksmaliOptions();o.debugInfo=true;o.accessorComments=false;o.sequentialLabels=true;
   StringWriter w=new StringWriter();ClassDefinition d=new ClassDefinition(o,get(all,full));d.writeTo(new BaksmaliWriter(w));need(!d.hadValidationErrors(),full+" structural issue");
   return w.toString().replaceAll("(?m)^([ \\t]+const-string)/jumbo(?= [vp][0-9]+, )","$1");
 }
 static String methodFull(Map<String,ClassDef> a,String owner,String signature)throws Exception{
   String m=methods(rawFull(a,owner)).get(signature);need(m!=null,owner+" missing "+signature);return m;
 }
 static void callOrder(List<Instruction> code,String loc,String... needle){
   int p=-1;for(String s:needle){boolean found=false;for(int i=p+1;i<code.size();i++)if(call(code.get(i)).contains(s)){p=i;found=true;break;}
   need(found,loc+" missing ordered call "+s);}
 }
 static void unchangedExact(Map<String,ClassDef> o,Map<String,ClassDef> n,String owner,String... signatures)throws Exception{
   for(String sig:signatures)need(methodFull(o,owner,sig).equals(methodFull(n,owner,sig)),owner+" changed critical method "+sig);
 }
 static void protectedOwners(Map<String,ClassDef> o,Map<String,ClassDef> n)throws Exception{
   for(String c:List.of("PressFeedback","GlassDraft264","UiDialogs","ThemeChoice","PlaylistVisualD2","Ui110$Swipe","Ui110$Tabs","NicoRepoPrefs265","FollowFeed","FollowFeed$Rows","PlayingRows265","SessionOrder265","QueueSession265","QueueMetadata265","TabQueueD7","CastQueue265","PlaybackSliderStyle278","CommentSlider279","MyPageSite299","MyPageSite299$Guard","MyPageBrowse266","MyPageWebPolicy299","WebResourcePolicy265","WebTls265","WebTls265$State","MyPageWebSession299","SessionCookies194"))
     need(raw(o,c).equals(raw(n,c)),c+" core/UI/security changed");
 }
 static void menu(Map<String,ClassDef> o,Map<String,ClassDef> n)throws Exception{
   Set<String> NONE=Set.of();
   unchanged(o,n,"PlayerPanel310",Set.of("style","composer","bind"),NONE,NONE);
   unchanged(o,n,"PlayerPanel310$CenteredSend",Set.of("draw"),Set.of("bindMotion265","glyph265","isStateful","onStateChange"),NONE);
   unchanged(o,n,"PlayerPanel311$State",Set.of("refresh","click"),NONE,NONE);
   unchanged(o,n,"CommandPanel311",Set.of("show"),NONE,NONE);
   refs(n,"PlayerPanel310","style","NeutralHighlight265;->player","IconMotion265;->wrap","PlayerPanel310$Glyph;-><init>","->setCompoundDrawables","->setCompoundDrawablesRelative");
   need(count(code(n,"PlayerPanel310","style"),"IconMotion265;->wrap")==2,"save auxiliary arrow missing");
   refs(n,"PlayerPanel310","composer","IconMotion265;->wrap","CenteredSend;->bindMotion265","PlayerPanel311;->watchSend");
   refs(n,"PlayerPanel310","bind","MenuOutcome265;->bind","PlayerPanel311;->addControls","PlayerPanel311;->addModes","PlayerPanel310;->addSave","PlayerPanel310;->strip");
   refs(n,"PlayerPanel310$CenteredSend","bindMotion265","IconMotion265;->wrap");
   refs(n,"PlayerPanel310$CenteredSend","draw","->glyph265","->draw(");
   refs(n,"PlayerPanel310$CenteredSend","onStateChange","->setState(");
   refs(n,"PlayerPanel311$State","refresh","IconMotion265;->wrap","IconMotion265;->menuState","->setSelected(","->setEnabled(","->setText(","UiDialogs;->accent");
   refs(n,"PlayerPanel311$State","click","IconMotion265;->pulse","PlaybackSession;->normalChoose","SeriesPlayback;->toggleRepeat","->performClick(","->refresh()");
   var exactShow=exact(n,"CommandPanel311","show(Landroid/widget/EditText;Landroid/widget/EditText;)V");
   callOrder(exactShow,"command actual dialog","AlertDialog$Builder;->create","UiDialogs;->show","UiDialogs;->glassDialog18","MenuOutcome265;->commandOpen");
   refs(n,"MenuOutcome265","commandOpen","AlertDialog;->isShowing","->getDecorView","->addOnAttachStateChangeListener","IconMotion265;->state");
   // Actual menuGlass reapply must still remove only the three persistent ON backgrounds.
   refs(n,"PlayerPanel311","menuGlass","PlayerPanel310;->feedback");
   List<Instruction> fb=code(n,"PlayerPanel310","feedback"),compat=exact(n,"NeutralHighlight265","player(Landroid/view/View;I)V"),role=exact(n,"NeutralHighlight265","player(Landroid/view/View;II)V");
   need(count(fb,"IconMotion265;->boundRole")+count(compat,"IconMotion265;->boundRole")>0,"Glass reapply lost actual role");
   literal(role,17,"Ambient role");literal(role,18,"Comments role");literal(role,19,"Loop role");
   need(count(role,"StateListDrawable;->addState")==3,"selected+idle+disabled branch expected; three selected roles conditionally excluded");
   refs(n,"NeutralHighlight265","selected","PressFeedback;->neutral","UiDialogs;->glassTabSelection36","PlaylistVisualD2;->mix");
   unchangedExact(o,n,"NeutralHighlight265","selected(Landroid/content/Context;Z)I","secondary(Landroid/view/View;)V","action(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;");
   // Role coverage is actual Glyph identity, not generic pulse only.
   for(int r:new int[]{1,2,3,4,5,6,7,8,9,10,11,12,14,15,16,17,18,19,20,22}){
     need(lengthRole(n,r),"missing declared individual role "+r);
   }
   refs(n,"IconMotion265","draw","MenuGlyphSegments265;->draw","IconMotion265;->transform","->drawLine(","Drawable;->draw(");
   refs(n,"IconMotion265$Track","start","ExpressiveMotion264;->startEnabled","View;->getGlobalVisibleRect","ValueAnimator;->start","ValueAnimator;->cancel");
   refs(n,"IconMotion265$Track","onAnimationUpdate","ExpressiveMotion264;->visible","View;->getGlobalVisibleRect","IconMotion265$Track;->stop");
   refs(n,"IconMotion265","stop","IconMotion265$Track;->stop","IconMotion265$Track;->stopDelegate");
   for(String no:List.of("Bitmap;->createBitmap","Bitmap;->copy(","View;->requestLayout(","View;->setLayoutParams(","->postDelayed(","SurfaceView;->","PixelCopy;->"))
     need(scanFamily(n,"IconMotion265",no)==0&&scanFamily(n,"MenuGlyphSegments265",no)==0,"drawing/ownership cost violation "+no);
   System.out.println("MENU PASS 17 operations + 2 composer + save auxiliary actual bindings, exact owner state, visible bounded clock and scoped neutral ON background");
 }
 static boolean lengthRole(Map<String,ClassDef> n,int role){for(Field f:get(n,"IconMotion265").getFields())if(f.getType().equals("I")&&f.getInitialValue() instanceof com.android.tools.smali.dexlib2.iface.value.IntEncodedValue&&((com.android.tools.smali.dexlib2.iface.value.IntEncodedValue)f.getInitialValue()).getValue()==role)return true;return false;}
 static void overlay(Map<String,ClassDef> o,Map<String,ClassDef> n)throws Exception{
   Set<String> NONE=Set.of();
   unchanged(o,n,"PlayerIcons",Set.of("apply"),NONE,NONE);
   unchanged(o,n,"PlayerIcons$Icon",Set.of("draw"),Set.of("isStateful","onStateChange"),NONE);
   unchanged(o,n,"PlayerMotion308",Set.of("glyphFrame"),NONE,NONE);
   unchanged(o,n,"AmbientLight$Toggle",Set.of("showState","onDraw","onDetachedFromWindow"),Set.of("drawableStateChanged"),NONE);
   unchanged(o,n,"PopupControls193",Set.of("update"),NONE,NONE);
   unchanged(o,n,"VideoMiniPlayer",Set.of("configureGlyph"),NONE,NONE);
   unchanged(o,n,"PopupReturnIcon223",Set.of("apply"),NONE,NONE);
   unchanged(o,n,"CastControls218",Set.of("update"),NONE,NONE);
   refs(n,"PlayerIcons","apply","PlayerOverlayMotion265;->sync","PlayerMotion308;->bind");
   var draw=code(n,"PlayerIcons$Icon","draw");
   need(count(draw,"PlaybackIconShadow265;->endpoint")==2,"both actual endpoint branches required");
   refs(n,"PlayerIcons$Icon","draw","PlayerOverlayMotion265;->drawSpecial","PlayerOverlayMotion265;->beginIcon","PlayerMotion308;->glyphFrame");
   refs(n,"PlayerIcons$Icon","onStateChange","PlayerOverlayMotion265;->drawableState");
   refs(n,"PlayerMotion308","glyphFrame","PlaybackIconShadow265;->motion");
   need(count(code(n,"PlayerMotion308","glyphFrame"),"Canvas;->drawPath(")==0,"old hard outline paint still in morph");
   refs(n,"PlaybackIconShadow265","motion","Paint;->clearShadowLayer","Paint;->setShadowLayer","Canvas;->drawPath");
   refs(n,"PlaybackIconShadow265","endpoint","PlaybackIconShadow265;->shape","PlaybackIconShadow265;->motion");
   for(String no:List.of("Bitmap;->createBitmap","Bitmap;->copy(","PixelCopy;->","SurfaceTexture;->","Canvas;->drawCircle(","Canvas;->saveLayer("))
     need(scanFamily(n,"PlaybackIconShadow265",no)==0,"shadow must not allocate/read video/circle/layer "+no);
   refs(n,"AmbientLight$Toggle","showState","->setSelected","PlayerOverlayMotion265;->ambientState");
   refs(n,"AmbientLight$Toggle","onDraw","PlayerOverlayMotion265;->ambientDraw");
   refs(n,"AmbientLight$Toggle","onDetachedFromWindow","PlayerOverlayMotion265;->closeView");
   refs(n,"PopupControls193","update","PlayerOverlayMotion265;->popupGlyph");
   refs(n,"VideoMiniPlayer","configureGlyph","PlayerOverlayMotion265;->miniGlyph");
   refs(n,"PopupReturnIcon223","apply","PlayerOverlayMotion265;->popupReturn");
   refs(n,"CastControls218","update","CastControls218;->current","PlayerOverlayMotion265;->castState");
   refs(n,"PlayerOverlayMotion265","sync","PlaybackIconShadow265;->bind","IconMotion265;->state");
   for(String c:List.of("PlayerIcons$PlaybackWatcher","PlayerButtons192","PlayerButtons193","PlayerControls194","FullscreenControls","FullscreenScreen203","PopupGestures","PlaybackSession","TabPlayback110"))
     need(raw(o,c).equals(raw(n,c)),"transport/tap geometry owner changed "+c);
   System.out.println("OVERLAY PASS true playback state paths, two white endpoints and morph draw shared shadow, original transport/tap owner retained");
 }
 static void social(Map<String,ClassDef> o,Map<String,ClassDef> n)throws Exception{
   Set<String> NONE=Set.of();
   unchanged(o,n,"VideoExtras",Set.of("toggle","bind","style"),NONE,NONE);
   unchanged(o,n,"VideoDetails",Set.of("followButton","addLike","addMetadata","request"),NONE,NONE);
   unchanged(o,n,"VideoDetails$LikeIcon",Set.of("onDraw"),NONE,NONE);
   unchanged(o,n,"VideoDetails$FollowIcon",Set.of("onDraw"),NONE,NONE);
   unchanged(o,n,"Ui110",Set.of("like"),NONE,NONE);
   unchanged(o,n,"Ui110$Heart",Set.of("draw"),Set.of("motionOwner265","motionView265"),NONE);
   refs(n,"VideoExtras","toggle","SocialActions265;->like");
   callOrder(code(n,"VideoExtras","bind"),"native like binding","->setOnClickListener","SocialActions265;->bindLike");
   callOrder(code(n,"VideoDetails","addLike"),"new info page like binding","->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)","->attach(Landroid/view/View;Ljava/lang/String;)","SocialActions265;->bindLike");
   need(count(code(n,"VideoDetails","addLike"),"addOnPreDrawListener")==0,"per-frame like poll not removed");
   callOrder(code(n,"VideoDetails","addMetadata"),"like statistics actual sibling","VideoCounts;->render","->addView(Landroid/view/View;)","SocialActions265;->attachStatistics");
   need(count(exact(n,"VideoDetails","followButton(Landroid/widget/Button;Ljava/lang/String;Lorg/json/JSONObject;Z)V"),"SocialActions265;->follow")==1,"actual follow binding missing");
   String req="request(Ljava/lang/String;Ljava/lang/String;ZLe/e/a/NetworkTask;Ljava/lang/String;)Lorg/json/JSONObject;", jp="jsonPost(Ljava/lang/String;Lorg/json/JSONObject;Le/e/a/NetworkTask;)Lorg/json/JSONObject;";
   for(String[] v:new String[][]{{"VideoDetails",req},{"ModernPosting",jp}}){
     var before=exact(o,v[0],v[1]);var after=exact(n,v[0],v[1]);
     List<String> a=before.stream().map(Effective16::call).filter(x->!x.isEmpty()).toList();
     List<String> b=after.stream().map(Effective16::call).filter(x->!x.isEmpty()&&!x.contains("SocialActions265;->requireEpoch")).toList();
     need(a.equals(b),"HTTP existing sequence changed "+v[0]);
     callOrder(after,"social cookie owner boundary "+v[0],"->cookie()Ljava/lang/String;","SocialActions265;->requireEpoch","HttpURLConnection;->setRequestProperty");
   }
   unchangedExact(o,n,"VideoExtras","request(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONObject;");
   refs(n,"VideoDetails$LikeIcon","onDraw","SocialGlyph265;->detailHeart");
   refs(n,"VideoDetails$FollowIcon","onDraw","SocialGlyph265;->follow");
   refs(n,"Ui110","like","Ui110$Heart;->motionOwner265");
   refs(n,"Ui110$Heart","draw","SocialGlyph265;->heart");
   refs(n,"SocialActions265","dispatch","SocialActions265;->valid","SocialActions265;->modelOwned","Map;->containsKey","IconMotion265;->pulse","->setEnabled","ExecutorService;->execute");
   refs(n,"SocialActions265","work","SessionCookies194;->same314","SocialActions265;->requireEpoch","VideoExtras;->request","ModernPosting;->jsonPost","VideoDetails;->request","Handler;->post");
   refs(n,"SocialActions265","finish","SessionCookies194;->same314","NetworkTask;->cancelled","SocialActions265;->modelOwned","SocialActions265;->updateLike","SocialActions265;->renderLike","SocialActions265;->renderFollow","SocialActions265;->fail");
   refs(n,"SocialActions265","updateLike","LikeState219;->readBoolean","Bundle;->putBoolean","Bundle;->putString");
   refs(n,"SocialActions265","renderLike","SocialActions265;->ownerVisible","IconMotion265;->state","IconMotion265;->baseline","SocialActions265;->updateStatistics");
   refs(n,"SocialActions265","renderFollow","SocialActions265;->ownerVisible","IconMotion265;->state","IconMotion265;->baseline");
   refs(n,"SocialGlyph265","heart","IconMotion265;->emphasis","Canvas;->drawPath","UiDialogs;->accent");
   refs(n,"SocialGlyph265","follow","IconMotion265;->emphasis","Revision196;->followTint");
   need(count(code(n,"SocialGlyph265","follow"),"Revision196;->followTint")==2,"original follow color used for both actual states");
   System.out.println("SOCIAL PASS existing actual transport/cookie sequence, real old entry and new per-owner response/count, dedicated geometry");
 }
 static void tags(Map<String,ClassDef> o,Map<String,ClassDef> n)throws Exception{
   unchanged(o,n,"VideoTags224",Set.of("chip"),Set.of(),Set.of());
   unchanged(o,n,"PlayerTheme",Set.of("tagItem"),Set.of(),Set.of());
   refs(n,"VideoTags224","chip","TagPress265;->create","->setBackground");
   refs(n,"PlayerTheme","tagItem","TagPress265;->create","FlatUi191;->replaceBackground");
   refs(n,"TagPress265","onStateChange","IconMotion265;->baseline","IconMotion265;->state");
   refs(n,"TagPress265","draw","IconMotion265;->fraction","Canvas;->drawRoundRect");
   refs(n,"TagPress265","setVisible","IconMotion265;->stop");
   need(lengthRole(n,33),"missing tag role");
   System.out.println("TAG PASS new shape state in both existing tag entry APIs, other methods all exact");
 }
 static void changedExactOwner(Map<String,ClassDef> o, Map<String,ClassDef> n,String owner,Set<String> changed,Set<String> add,Set<String> removed)throws Exception{
   var a=methods(rawFull(o,owner));var b=methods(rawFull(n,owner));
   Set<String> actualAdded=new TreeSet<>(b.keySet());actualAdded.removeAll(a.keySet());
   Set<String> actualRemoved=new TreeSet<>(a.keySet());actualRemoved.removeAll(b.keySet());
   Set<String> diff=new TreeSet<>();for(String sig:a.keySet())if(b.containsKey(sig)&&!a.get(sig).equals(b.get(sig)))diff.add(sig);
   need(diff.equals(changed)&&actualAdded.equals(add)&&actualRemoved.equals(removed),owner+" method scope mismatch changed="+diff+" added="+actualAdded+" removed="+actualRemoved);
   System.out.println("Exact method scope "+owner+" change="+diff.size()+" add="+add.size()+" remove="+removed.size());
 }
 static void results(Map<String,ClassDef> o,Map<String,ClassDef> n)throws Exception{
   Set<String> NONE=Set.of();
   unchanged(o,n,"Registration265",Set.of("fetchSingle","local","lambda$12$e-e-a-Registration265","lambda$14$e-e-a-Registration265"),NONE,NONE);
   unchanged(o,n,"CommentDraft314$Binding",Set.of("submit"),NONE,NONE);
   unchanged(o,n,"Mp3Save214",Set.of("chooseFormat","export"),NONE,NONE);
   unchanged(o,n,"DownloadJobs115",Set.of("submit","export"),NONE,NONE);
   unchanged(o,n,"DownloadUi115$FolderPicker",Set.of("pick","onActivityResult"),NONE,NONE);
   unchanged(o,n,"ModernPosting$$ExternalSyntheticLambda1",Set.of("run"),NONE,NONE);
   changedExactOwner(o,n,"ModernPosting",Set.of("jsonPost(Ljava/lang/String;Lorg/json/JSONObject;Le/e/a/NetworkTask;)Lorg/json/JSONObject;","comment(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V","lambda$0(Ljava/lang/Object;Ljava/lang/String;Le/e/a/NetworkTask;Ljava/lang/String;Ljava/lang/String;JLandroid/app/Activity;)V","later(Ljava/lang/Object;Ljava/lang/String;)V","lambda$2(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/String;Landroid/content/DialogInterface;I)V"),Set.of("lambda$3(Ljava/lang/Object;Ljava/lang/String;Landroid/app/Activity;Ljava/lang/Object;)V"),Set.of("lambda$3(Ljava/lang/Object;Ljava/lang/String;Landroid/app/Activity;)V"));
   String fragment="Lcom/sauzask/nicoid/NicoidVideoFragment;",copy="Lcom/sauzask/nicoid/NicoidVideoFragment$w;";
   changedExactOwner(o,n,fragment,Set.of("q()V","s()V"),NONE,NONE);
   changedExactOwner(o,n,copy,Set.of("onClick(Landroid/content/DialogInterface;I)V"),NONE,NONE);
   var q=exact(n,fragment,"q()V");callOrder(q,"copy chooser existing listener", "NicoidVideoFragment$w;-><init>","ResultMotion265;->wrap","AlertDialog$Builder;->setItems");
   callOrder(exact(n,fragment,"s()V"),"watch later original confirmation","NicoidVideoFragment$s;-><init>","ResultMotion265;->wrap","AlertDialog$Builder;->setPositiveButton");
   var c=exact(n,copy,"onClick(Landroid/content/DialogInterface;I)V");String clipboard="Le/e/a/v0;->a(Ljava/lang/String;Landroid/content/Context;)V",success="ResultMotion265;->scopeSuccess(I)V";
   need(count(c,clipboard)==3&&count(c,success)==3,"copy actual three selected format paths");
   int pending=0;for(var i:c){if(call(i).contains(clipboard))pending++;if(call(i).contains(success)){need(pending==1,"copy success before write or duplicate");pending--;}}need(pending==0,"clipboard path missing result");
   unchangedExact(o,n,"Le/e/a/v0;","a(Ljava/lang/String;Landroid/content/Context;)V");
   var submit=code(n,"CommentDraft314$Binding","submit");callOrder(submit,"accepted comment before busy disable","WeakHashMap;->containsKey","String;->trim","String;->isEmpty","ResultMotion265;->commentBegin","CommentDraft314$Draft;->refresh","ResultMotion265;->submitComment");
   refs(n,"ResultMotion265","commentBegin","MenuOutcome265;->capture","IconMotion265;->acceptedSend");
   refs(n,"ResultMotion265","submitComment","ModernPosting;->comment","ResultMotion265;->commentEnd");
   callOrder(code(n,"ModernPosting","comment"),"comment exact task key","NetworkTask;-><init>","ResultMotion265;->commentAttach","ExecutorService;->execute");
   callOrder(code(n,"ModernPosting","lambda$0"),"authoritative comment result","CommentDraft314;->finish","ResultMotion265;->finish");
   refs(n,"ResultMotion265","finish","ResultMotion265;->pull","MenuOutcome265;->success");
   refs(n,"Registration265","fetchSingle","ResultMotion265;->capture");refs(n,"Registration265","local","ResultMotion265;->capture");
   callOrder(code(n,"Registration265","lambda$12$e-e-a-Registration265"),"no already-added check","Boolean;->equals","AlertDialog;->dismiss","ResultMotion265;->complete");
   callOrder(code(n,"Registration265","lambda$14$e-e-a-Registration265"),"remote all pending completed, active account","Registration265;->current","ArrayList;->isEmpty","ResultMotion265;->complete");
   refs(n,"ModernPosting","later","ResultMotion265;->wrapContext");
   callOrder(code(n,"ModernPosting","lambda$2"),"watchlater worker source","ResultMotion265;->attachScope","ExecutorService;->execute");
   callOrder(code(n,"ModernPosting","lambda$3"),"watchlater genuine response","VideoDetails;->request","ResultMotion265;->complete");
   refs(n,"ModernPosting$$ExternalSyntheticLambda1","run","ModernPosting;->lambda$3(Ljava/lang/Object;Ljava/lang/String;Landroid/app/Activity;Ljava/lang/Object;)V");
   refs(n,"Mp3Save214","chooseFormat","ResultMotion265;->wrapContext");
   refs(n,"DownloadJobs115","submit","ResultMotion265;->attachScope");
   refs(n,"DownloadUi115$FolderPicker","pick","ResultMotion265;->attachScope","ResultMotion265;->discard");
   refs(n,"DownloadUi115$FolderPicker","onActivityResult","ResultMotion265;->enqueueFolder");
   refs(n,"ResultMotion265","enqueueFolder","ResultMotion265;->pull","DownloadUi115;->enqueue","ResultMotion265;->restore");
   for(String owner:List.of("Mp3Save214","DownloadJobs115")){
     var b=code(n,owner,"export");need(count(b,"ResultMotion265;->complete")==1,"single file export result only "+owner);
     var sm=body(n,owner,"export");int x=sm.indexOf("ResultMotion265;->complete");need(x>sm.lastIndexOf("DownloadJobs115$Job;->savedAt:J"),"save success before committed savedAt "+owner);
   }
   refs(n,"MenuOutcome265","finish","MenuOutcome265;->current","SessionCookies194;->generation314","IconMotion265;->pulse");
   String nativeMenu="Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;", nativeBuilder="a(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;";
   changedExactOwner(o,n,nativeMenu,Set.of(nativeBuilder),NONE,NONE);
   unchanged(o,n,"LocalPlaylists",Set.of("addPlayerButton256"),NONE,NONE);
   unchanged(o,n,"PlayerDownloads116",Set.of("install"),NONE,NONE);
   var builder=exact(n,nativeMenu,nativeBuilder);
   need(count(builder,"MenuOrigin265;->install")==4,"four actual stock menu listeners");
   for(String listener:List.of("e","i","j","b"))callOrder(builder,"stock listener identity "+listener,"NicoidVideoPlayerMenuFragment$"+listener+";-><init>","MenuOrigin265;->install");
   callOrder(code(n,"LocalPlaylists","addPlayerButton256"),"playlist menu true listener","LocalPlaylists;-><init>","MenuOrigin265;->install");
   callOrder(code(n,"PlayerDownloads116","install"),"save menu true listener","PlayerDownloads116$0;-><init>","MenuOrigin265;->install");
   refs(n,"MenuOrigin265","install","->setOnClickListener");
   need(scanFamily(n,"MenuOrigin265","MenuOutcome265;->begin(")==1,"actual dispatch begin missing/duplicate");
   need(scanFamily(n,"MenuOrigin265","MenuOutcome265;->end(")>=1,"actual dispatch finally missing");
   need(scanFamily(n,"MenuOrigin265","View$OnClickListener;->onClick(")>=1,"original native listener never forwarded");
   refs(n,"PlayerDownloads116","lambda$1","DownloadUi115;->choose");
   refs(n,"DownloadUi115","choose","Mp3Save214;->chooseFormat");
   refs(n,"LocalPlaylists","onClick","LocalPlaylists;->add");
   need(count(exact(n,"LocalPlaylists","add(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V"),"Registration265;->local")==1,"playlist local registration entry missing");
   System.out.println("RESULT PASS true registration/save/copy/watchlater/comment result hooks, owner/ticket guards; cache only press unless separately verified");
 }
 public static void main(String[] args)throws Exception{
   if(args.length!=2)throw new IllegalArgumentException("usage: Effective16 baseline-applied.apk candidate-applied.apk");
   var o=load(args[0]);var n=load(args[1]);
   System.out.println("Classes loaded "+o.size()+" -> "+n.size());
   protectedOwners(o,n);menu(o,n);overlay(o,n);social(o,n);tags(o,n);results(o,n);
   System.out.println("PASS: actual native/applied dev16 feature and method ownership gate");
 }
}
