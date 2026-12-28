import java.util.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
/** Independent actual-applied APK route gate: cache completion and quality value. */
public final class Effective19 {
 static final String N="Lcom/sauzask/nicoid/";
 static final String SERVICE=N+"NicoidDownloadCache;", FRAG=N+"NicoidVideoFragment;", POS=N+"NicoidVideoFragment$u;";
 static void need(boolean x,String s){Effective16.need(x,s);}
 static List<Instruction> exact(Map<String,ClassDef> x,String clazz,String method){return Effective16.exact(x,clazz,method);}
 static void refs(List<Instruction> b,String loc,String... s){for(String r:s)need(Effective16.count(b,r)>0,loc+" missing "+r);}
 static void preserve(Map<String,ClassDef> o,Map<String,ClassDef> n,String... classes)throws Exception{for(String c:classes)need(Effective16.rawFull(o,c).equals(Effective16.rawFull(n,c)),"unexpected actual owner change "+c);}
 static void outerAccess(Map<String,ClassDef> n,String caller,String method,String owner,String intended){
   for(var i:Effective16.code(n,caller,method)){
     String c=Effective16.call(i);String prefix="Le/e/a/"+owner+";->";
     if(c.startsWith(prefix+intended+"("))return;
     if(c.startsWith(prefix+"access$")){
       String sig=c.substring(prefix.length());
       if(Effective16.count(exact(n,owner,sig),prefix+intended+"(")>0)return;
     }
   }
   throw new AssertionError(caller+" "+method+" missing exact direct/synthetic wrapper of "+owner+"."+intended);
 }
 static int callIndex(List<Instruction> l,String target){for(int i=0;i<l.size();i++)if(Effective16.call(l.get(i)).contains(target))return i;throw new AssertionError(target);}
 static int branchTarget(List<Instruction> l,int idx){
   need(l.get(idx) instanceof OffsetInstruction,"expected branch");int pc=0;for(int i=0;i<idx;i++)pc+=l.get(i).getCodeUnits();int target=pc+((OffsetInstruction)l.get(idx)).getCodeOffset();pc=0;
   for(int i=0;i<l.size();i++){if(pc==target)return i;pc+=l.get(i).getCodeUnits();}throw new AssertionError("no target pc "+target);
 }
 static boolean normalReach(List<Instruction> l,int from,int to){
   Deque<Integer> todo=new ArrayDeque<>();Set<Integer> seen=new HashSet<>();todo.add(from);
   while(!todo.isEmpty()){int i=todo.removeFirst();if(i==to)return true;if(i<0||i>=l.size()||!seen.add(i))continue;String op=l.get(i).getOpcode().name;
     if(op.startsWith("return")||op.equals("throw"))continue;
     need(!op.endsWith("switch"),"unhandled switch in exact commit branch");
     if(op.startsWith("goto")){todo.add(branchTarget(l,i));continue;}
     if(op.startsWith("if-"))todo.add(branchTarget(l,i));
     todo.add(i+1);
   }return false;
 }
 static void baseline(Map<String,ClassDef> o)throws Exception{
   var confirm=exact(o,FRAG,"u()V");
   Effective16.callOrder(confirm,"actual cache confirm and already-present return","CacheFile;-><init>","File;->exists","AlertDialog$Builder;-><init>","NicoidVideoFragment$u;-><init>","AlertDialog$Builder;->setPositiveButton","NicoidVideoFragment$v;-><init>","AlertDialog$Builder;->setNegativeButton","PlaybackSession;->showDialog");
   var submit=exact(o,POS,"onClick(Landroid/content/DialogInterface;I)V");
   Effective16.callOrder(submit,"actual explicit cache Intent from confirm","Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)","Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)","Le/e/a/v0;->a(Landroid/content/Context;Landroid/content/Intent;)V");
   var admission=exact(o,SERVICE,"b(Landroid/content/Intent;)V");
   Effective16.callOrder(admission,"real worker admission not separate file-save worker","DownloadWorker115;->start","Intent;->getStringExtra","NicoidDownloadCache$c;-><init>","Thread;-><init>","Thread;->start");
   var onStart=exact(o,SERVICE,"onStartCommand(Landroid/content/Intent;II)I");
   Effective16.callOrder(onStart,"real service commands/queue/cancel handling","DownloadWorker115;->command","DownloadWorker115;->ready","Intent;->getBooleanExtra","CacheControl110;->stop","List;->add");
   for(String suffix:List.of("$d","$e$a")){
     var worker=exact(o,N+"NicoidDownloadCache"+suffix+";","run()V");
     refs(worker,"actual worker "+suffix,"CacheControl110;->active","CacheControl110;->enter","NicoidDownloadCache;->a(Ljava/lang/String;Ljava/lang/String;)V");
     need(Effective16.count(worker,"CacheControl110;->finish")==2,"cleanup runs also on exception, not success site "+suffix);
   }
   var download=exact(o,SERVICE,"nicoidReDownload270(Ljava/lang/String;Ljava/lang/String;)V");
   Effective16.callOrder(download,"actual HLS branch","CacheHls;->download","CachePack;->completed","CacheProgress;->done");
   Effective16.callOrder(download,"legacy commit requires successful final rename","BufferedOutputStream;->write","BufferedOutputStream;->close","File;->renameTo");
   int i=0;for(var item:download){if(Effective16.call(item).contains("File;->renameTo"))need(i+1<download.size()&&!download.get(i+1).getOpcode().name.startsWith("move-result"),"legacy old bool actually consumed");i++;}
   var hls=exact(o,"CacheHls","download(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)J");
   Effective16.callOrder(hls,"old cached reuse before real media fetch","CachedPlayback;->completedBytes","CacheProgress;->prepare","CacheHls;->playlist","CacheControl110;->check","FileOutputStream;->write","FileOutputStream;->close");
   var top=exact(o,"ModernControls","update(Lcom/sauzask/nicoid/NicoidVideoFragment;)V");
   need(Effective16.count(top,"Button;->setText")==2,"actual quality+speed writers");
   Effective16.refs(o,"ModernControls","label","Pattern;->compile","Matcher;->group");
   var enh=exact(o,"ModernEnhancements","update(Ljava/lang/Object;)V");
   Effective16.callOrder(enh,"fallback quality value and accessibility description","Matcher;->group","Button;->setText","View;->setContentDescription");
   var menu=exact(o,"PlayerPanel311$State","refresh()V");
   Effective16.callOrder(menu,"actual menu label from native target, current text and a11y","PlayerPanel311$State;->target","TextView;->getText","String;->contentEquals","Button;->setText","Button;->setContentDescription");
   Effective16.refs(o,"PlayerPanel311$State","target","PlayerControls194;->button");
   Effective16.refs(o,"MenuOutcome265","finish","MenuOutcome265;->current","SessionCookies194;->generation314","IconMotion265;->pulse");
   Effective16.refs(o,"MenuOrigin265$1","onClick","MenuOutcome265;->begin","MenuOutcome265;->end");
   System.out.println("BASELINE PASS cache confirm/explicit Intent/queued actual workers, HLS old reuse and legacy unchecked rename; actual menu/top quality value writers");
 }
 public static void main(String[] args)throws Exception{
   if(args.length<1||args.length>2)throw new IllegalArgumentException("Effective19 baseline-applied.apk [candidate-applied.apk]");
   var o=Effective16.load(args[0]);baseline(o);if(args.length==1)return;
   var n=Effective16.load(args[1]);Effective16.protectedOwners(o,n);
   preserve(o,n,"Le/e/a/PlaybackMorphOwner265;","Le/e/a/PlaybackMorphOwner265$1;","Le/e/a/PlayerMotion308;","Le/e/a/PlayerIcons;","Le/e/a/PlayerIcons$Icon;","Le/e/a/PlaybackIconShadow265;","Le/e/a/PlayerOverlayMotion265;","Le/e/a/IconMotion265;","Le/e/a/TagPress265;","Le/e/a/SocialActions265;","Le/e/a/SocialGlyph265;","Le/e/a/Quality195;","Le/e/a/Quality195$State;","Le/e/a/Quality195$1;","Le/e/a/MenuOrigin265;","Le/e/a/MenuOrigin265$1;","Le/e/a/Registration265;","Le/e/a/DestinationIndex265;","Le/e/a/PlayerPanel310;","Le/e/a/LocalPlaylists;","Le/e/a/PlayerDownloads116;","Le/e/a/DownloadWorker115;");
   Set<String> NONE=Set.of();
   Effective16.changedExactOwner(o,n,FRAG,Set.of("u()V"),NONE,NONE);
   Effective16.changedExactOwner(o,n,POS,Set.of("onClick(Landroid/content/DialogInterface;I)V"),NONE,NONE);
   Effective16.changedExactOwner(o,n,SERVICE,Set.of("b(Landroid/content/Intent;)V","nicoidReDownload270(Ljava/lang/String;Ljava/lang/String;)V","a()V"),NONE,NONE);
   String dispatch=N+"NicoidDownloadCache$c$a;", direct=N+"NicoidDownloadCache$d;", metadata=N+"NicoidDownloadCache$e$a;";
   Effective16.changedExactOwner(o,n,dispatch,Set.of("run()V"),NONE,NONE);
   Effective16.changedExactOwner(o,n,direct,Set.of("<init>(Lcom/sauzask/nicoid/NicoidDownloadCache;Landroid/content/Intent;)V","run()V"),NONE,NONE);
   Effective16.changedExactOwner(o,n,metadata,Set.of("<init>(Lcom/sauzask/nicoid/NicoidDownloadCache$e;Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;Ljava/lang/String;)V","run()V"),NONE,NONE);
   Effective16.unchanged(o,n,"CacheHls",Set.of("download"),NONE,NONE);
   Effective16.unchanged(o,n,"CachePack",Set.of("completed"),NONE,NONE);
   Effective16.unchanged(o,n,"CacheControl110",Set.of("cancel","stop"),Set.of("response265"),NONE);
   Effective16.unchanged(o,n,"ResultMotion265",Set.of("take"),Set.of("takeCache"),NONE);
   preserve(o,n,"Le/e/a/MenuOutcome265;","Le/e/a/MenuOutcome265$Ticket;","Le/e/a/MenuOutcome265$Binding;","Le/e/a/CacheProgress;","Le/e/a/CacheFile;","Le/e/a/CacheFolders;","Le/e/a/CachedPlayback;","Lcom/sauzask/nicoid/NicoidVideoFragment$v;","Lnicoid/network238/LegacyGet258;");
   var dialog=exact(n,FRAG,"u()V");Effective16.callOrder(dialog,"only actual positive confirmation scoped","File;->exists","NicoidVideoFragment$u;-><init>","ResultMotion265;->wrap","AlertDialog$Builder;->setPositiveButton","NicoidVideoFragment$v;-><init>","AlertDialog$Builder;->setNegativeButton");
   need(Effective16.count(dialog,"ResultMotion265;->wrap")==1,"only positive listener gets cache ticket");
   var submit=exact(n,POS,"onClick(Landroid/content/DialogInterface;I)V");Effective16.callOrder(submit,"native positive Intent unchanged then presentation mark","Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)","Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)","CacheResult265;->mark","Le/e/a/v0;->a(Landroid/content/Context;Landroid/content/Intent;)V");
   var admit=exact(n,SERVICE,"b(Landroid/content/Intent;)V");Effective16.callOrder(admit,"real admitted cache only, after separate save branch","DownloadWorker115;->start","Intent;->getStringExtra","CacheResult265;->admit","NicoidDownloadCache$c;-><init>","Thread;->start");
   int other=callIndex(admit,"DownloadWorker115;->start"),accepted=callIndex(admit,"CacheResult265;->admit");
   need(admit.get(other+1).getOpcode().name.equals("move-result")&&admit.get(other+2).getOpcode().name.equals("if-eqz"),"separate save branch condition");
   need(!normalReach(admit,other+3,accepted)&&normalReach(admit,branchTarget(admit,other+2),accepted),"unrelated save incorrectly reaches cache admission");
   var workerDispatch=exact(n,dispatch,"run()V");Effective16.callOrder(workerDispatch,"direct and metadata branches preserve original native dispatch","CacheResult265;->beginDispatch","NicoidDownloadCache;->a(Landroid/content/Intent;)V","CacheResult265;->endDispatch","CacheResult265;->beginDispatch","NicoidDownloadCache;->a()V","CacheResult265;->endDispatch");
   need(Effective16.count(workerDispatch,"CacheResult265;->endDispatch")>=3,"exception scope not cleared");
   Effective16.callOrder(exact(n,SERVICE,"a()V"),"metadata actual callback before worker start","NicoidDownloadCache$e;-><init>","CacheResult265;->bind","Thread;->start");
   refs(exact(n,direct,"<init>(Lcom/sauzask/nicoid/NicoidDownloadCache;Landroid/content/Intent;)V"),"actual direct precise owner","Object;-><init>","CacheResult265;->bind");
   refs(exact(n,metadata,"<init>(Lcom/sauzask/nicoid/NicoidDownloadCache$e;Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;Ljava/lang/String;)V"),"actual async hand-off","Object;-><init>","CacheResult265;->transfer");
   for(String c:List.of(direct,metadata)){
     var r=exact(n,c,"run()V");Effective16.callOrder(r,c+" actual worker scope","CacheControl110;->enter","CacheResult265;->download","CacheControl110;->finish");
     need(Effective16.count(r,"CacheResult265;->download")==1 && Effective16.count(r,"NicoidDownloadCache;->a(Ljava/lang/String;Ljava/lang/String;)V")==0,"worker actual download not uniquely wrapped "+c);
   }
   var dl=exact(n,SERVICE,"nicoidReDownload270(Ljava/lang/String;Ljava/lang/String;)V");
   Effective16.callOrder(dl,"HLS native post-pack then proof","CacheHls;->download","CachePack;->completed","CacheResult265;->hlsDone","CacheProgress;->done");
   Effective16.callOrder(dl,"legacy native output close then actual rename result","BufferedOutputStream;->write","BufferedOutputStream;->close","File;->renameTo","CacheResult265;->mp4Renamed");
   Effective16.callOrder(dl,"legacy response proof uses actual network response before entity body","LegacyGet258;->executeDownload","CacheControl110;->response265","HttpResponse;->getEntity","HttpEntity;->getContentLength");
   Effective16.callOrder(Effective16.code(n,"CacheControl110","response265"),"read-only actual response proof","CacheResult265;->tracked","HttpResponse;->getStatusLine","StatusLine;->getStatusCode","HttpMessage;->getFirstHeader","Header;->getValue","HttpMessage;->getFirstHeader","Header;->getValue","CacheResult265;->mp4Response");
   need(Effective16.count(Effective16.code(n,"CacheControl110","response265"),"HttpEntity;->getContent")==0,"result indicator must not consume actual downloaded body");
   var response=Effective16.code(n,"CacheControl110","response265");int rangeHeader=-1;
   for(int i=0;i<response.size();i++)if(Effective16.call(response.get(i)).contains("getFirstHeader"))rangeHeader=i;
   need(rangeHeader>=0&&response.get(rangeHeader+1).getOpcode().name.equals("move-result-object")&&response.get(rangeHeader+2).getOpcode().name.equals("if-eqz"),"nullable actual Range header branch");
   int nullTarget=branchTarget(response,rangeHeader+2);Instruction clear=response.get(nullTarget);
   need(clear.getOpcode().name.equals("const/4")&&clear instanceof NarrowLiteralInstruction&&((NarrowLiteralInstruction)clear).getNarrowLiteral()==0&&clear instanceof OneRegisterInstruction&&((OneRegisterInstruction)clear).getRegisterA()==((OneRegisterInstruction)response.get(rangeHeader+1)).getRegisterA(),"nullable Header register must be explicit const-null before String merge; do not rely on analyzer refinement");
   int merge=callIndex(response,"CacheResult265;->mp4Response");need(normalReach(response,nullTarget,merge)&&normalReach(response,rangeHeader+3,merge),"both nullable header and actual string value reach presentation proof");
   var http=Effective16.code(n,"CacheResult265","mp4Response");Effective16.literal(http,200,"fresh HTTP status");Effective16.literal(http,206,"partial HTTP status");
   refs(http,"strict resume range parse","Long;->parseLong","CacheResult265;->validStage");
   refs(Effective16.code(n,"CacheResult265","mp4Renamed"),"final bytes and actual owner required","CacheResult265;->validStage","File;->isFile","File;->length");
   Effective16.refs(n,"CacheHls","connect","HttpURLConnection;->getResponseCode");
   for(int i=0;i<dl.size();i++)if(Effective16.call(dl.get(i)).contains("File;->renameTo"))need(i+2<dl.size()&&dl.get(i+1).getOpcode().name.equals("move-result")&&Effective16.call(dl.get(i+2)).contains("CacheResult265;->mp4Renamed"),"legacy rename result not fed to proof");
   refs(dl,"swallowed native error must invalidate proof","CacheResult265;->failed");
   Effective16.callOrder(Effective16.code(n,"CacheHls","download"),"fresh marker, no old-cache success","CachedPlayback;->completedBytes","CacheProgress;->prepare","CacheHls;->playlist","FileOutputStream;->write","FileOutputStream;->close","CacheResult265;->hlsWritten");
   Effective16.callOrder(Effective16.code(n,"CachePack","completed"),"real verified archive rename commit","CachePackIndex;->read","CacheResult265;->packIndex","File;->renameTo","CachePack;->invalidate","CacheResult265;->packCommitted");
   var pack=Effective16.code(n,"CachePack","completed");int commit=callIndex(pack,"CacheResult265;->packCommitted"),lastRename=-1;
   for(int i=0;i<commit;i++)if(Effective16.call(pack.get(i)).contains("File;->renameTo"))lastRename=i;
   need(lastRename>=0&&pack.get(lastRename+1).getOpcode().name.equals("move-result")&&pack.get(lastRename+2).getOpcode().name.equals("if-eqz"),"pack successful actual rename branch");
   need(normalReach(pack,lastRename+3,commit)&&!normalReach(pack,branchTarget(pack,lastRename+2),commit),"false pack commit reachable after failed rename");
   var hls=Effective16.code(n,"CacheHls","download");int reused=callIndex(hls,"CachedPlayback;->completedBytes"),fresh=callIndex(hls,"CacheResult265;->hlsWritten"),ret=-1;
   for(int i=reused+1;i<fresh;i++)if(hls.get(i).getOpcode().name.equals("return-wide")){ret=i;break;}
   need(ret>reused&&ret<fresh&&!normalReach(hls,ret,fresh),"already present HLS must not signal fresh commit");
   Effective16.refs(n,"CacheControl110","cancel","CacheResult265;->cancel");Effective16.refs(n,"CacheControl110","stop","CacheResult265;->cancelExplicit");
   Effective16.callOrder(Effective16.code(n,"ResultMotion265","takeCache"),"one ticket from native confirmation and matching account","ThreadLocal;->get","FeedbackHud219;->activity","SessionCookies194;->generation314","ThreadLocal;->remove");
   Effective16.refs(n,"CacheResult265","eligible","Intent;->getBooleanExtra","Intent;->hasExtra","Intent;->getComponent","ComponentName;->getPackageName","ComponentName;->getClassName","VideoTabHistory248;->isVideoId","HistoryRules;->id");
   Effective16.callOrder(Effective16.code(n,"CacheResult265","mark"),"presentation ticket only","CacheResult265;->eligible","ResultMotion265;->takeCache","View;->isAttachedToWindow","UUID;->randomUUID","Intent;->putExtra");
   Effective16.callOrder(Effective16.code(n,"CacheResult265","admit"),"one-shot nonce consumed and account checked","CacheResult265;->eligible","Intent;->getStringExtra","Intent;->removeExtra","->remove(","CacheResult265;->latest","CacheResult265;->generation");
   Effective16.refs(n,"CacheResult265","live","WeakReference;->get","CacheControl110;->active","CacheResult265;->latest");
   Effective16.refs(n,"CacheResult265","takeWorker","CacheResult265;->live","WeakReference;->get","CacheResult265;->generation","CacheResult265;->notCancelled");
   var real=Effective16.code(n,"CacheResult265","download");Effective16.callOrder(real,"true normal return actual worker","CacheResult265;->takeWorker","NicoidDownloadCache;->a(Ljava/lang/String;Ljava/lang/String;)V","CacheResult265;->complete");
   need(Effective16.count(real,"NicoidDownloadCache;->a(Ljava/lang/String;Ljava/lang/String;)V")==1,"original operation duplicated");
   Effective16.refs(n,"CacheResult265","complete","CacheResult265;->generation","CacheResult265;->notCancelled","File;->isFile","File;->length","CacheResult265;->loose","CacheResult265;->live","View;->post");
   need(Effective16.scanFamily(n,"CacheResult265","MenuOutcome265;->success")==1,"success must be one completion only, never enqueue/open");
   for(String sideEffect:List.of("HttpURLConnection;->","HttpClient;->execute","File;->delete(","File;->renameTo(","FileOutputStream;->","CacheOutputStream;->","Context;->startService(","Intent;->setComponent(","Intent;->setData(","Log;->"))
     need(Effective16.scanFamily(n,"CacheResult265",sideEffect)==0,"ticket helper must not perform media/network mutation or logs "+sideEffect);
   System.out.println("CACHE PASS actual Intent/admission/both worker paths, fresh media/real pack or rename proof, scope/failure/cancel hooks and one true result");
   Effective16.unchanged(o,n,"ModernControls",Set.of("add","update"),NONE,NONE);
   Effective16.unchanged(o,n,"ModernEnhancements",Set.of("update"),NONE,NONE);
   Effective16.unchanged(o,n,"Quality195$1$1",Set.of("run"),NONE,NONE);
   Effective16.unchanged(o,n,"Quality195$1$2",Set.of("run"),NONE,NONE);
   Effective16.unchanged(o,n,"PlayerPanel311$State",Set.of("refresh"),NONE,NONE);
   Effective16.callOrder(Effective16.code(n,"ModernControls","add"),"native existing top button and tag","View;->setTag","View;->setContentDescription","ModernControls;->label","QualityLabel265;->top","Button;->setTextColor","View;->setOnClickListener");
   var top=Effective16.code(n,"ModernControls","update");Effective16.callOrder(top,"top quality only, speed prior route","View;->findViewWithTag","ModernControls;->label","QualityLabel265;->top","View;->findViewWithTag","ModernControls;->label","Button;->setText");
   need(Effective16.count(top,"QualityLabel265;->top")==1&&Effective16.count(top,"Button;->setText")==1,"speed updated by existing route");
   Effective16.callOrder(Effective16.code(n,"ModernEnhancements","update"),"popup quality and unchanged immediate description","Matcher;->group","QualityLabel265;->popup","View;->setContentDescription");
   for(String c:List.of("Quality195$1$1","Quality195$1$2")){
     var r=Effective16.code(n,c,"run");need(Effective16.count(r,"QualityLabel265;->failed")==1,"actual rollback exactly once "+c);
     Effective16.callOrder(r,c+" generation-checked rollback before native label restore","QualityLabel265;->failed","Quality195;->access$4");
   }
   var menu=Effective16.code(n,"PlayerPanel311$State","refresh");Effective16.callOrder(menu,"actual menu current target text, quality helper then others unchanged","PlayerPanel311$State;->target","TextView;->getText","QualityLabel265;->menu","String;->contentEquals","Button;->setText","Button;->setContentDescription");
   Effective16.literal(menu,15,"quality role15");
   refs(menu,"menu original live icon/state gates","Button;->setEnabled","Button;->setSelected","IconMotion265;->wrap","IconMotion265;->menuState");
   Effective16.callOrder(Effective16.code(n,"QualityLabel265","menu"),"same immediate text and a11y","QualityLabel265$Track;->update","->setContentDescription");
   Effective16.callOrder(Effective16.code(n,"QualityLabel265","top"),"same immediate top value and a11y","QualityLabel265$Track;->update","->setContentDescription");
   Effective16.refs(n,"QualityLabel265","popup","QualityLabel265$Track;->update");
   Effective16.refs(n,"QualityLabel265$Track","update","ExpressiveMotion264;->startEnabled","->getGlobalVisibleRect","SpannableString;->setSpan","->setText","->getOverlay","->addTouchExplorationStateChangeListener","ValueAnimator;->setDuration","ValueAnimator;->start");
   Effective16.literal(Effective16.code(n,"QualityLabel265$Track","update"),210,"quality numeric through-fade duration");
   Effective16.refs(n,"QualityLabel265$Track","valid","->isAttachedToWindow","->isEnabled","ExpressiveMotion264;->visible","ExpressiveMotion264;->systemEnabled","->getGlobalVisibleRect","QualityLabel265$Snapshot;->sameMetrics");
   outerAccess(n,"QualityLabel265$Track","valid","QualityLabel265","video");
   Effective16.refs(n,"QualityLabel265$Track","finish","ValueAnimator;->cancel","->removeTouchExplorationStateChangeListener","->getOverlay","->removeSpan");
   Effective16.refs(n,"QualityLabel265$Track","onViewDetachedFromWindow","QualityLabel265$Track;->finish");
   Effective16.refs(n,"QualityLabel265$OldPaint","draw","QualityLabel265$Track;->valid","Canvas;->drawText");
   outerAccess(n,"QualityLabel265$OldPaint","draw","QualityLabel265","layout");
   for(String no:List.of("Bitmap;->","View;->requestLayout(","View;->setLayoutParams(","VideoView;->","SurfaceView;->","->setBackground(","->setAlpha(F)","HttpURLConnection;->"))need(Effective16.scanFamily(n,"QualityLabel265",no)==0,"quality display must not change transport, layout, or whole view alpha "+no);
   System.out.println("QUALITY PASS three actual label routes, current value/contentDescription, exact rollback, old numeric glyph overlay, same owner/size/visibility and removal");
   System.out.println("Effective19 PASS: actual final native/modern/legacy-facing paths and protected owners");
 }
}
