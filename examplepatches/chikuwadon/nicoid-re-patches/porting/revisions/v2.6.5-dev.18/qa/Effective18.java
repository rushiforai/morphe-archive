import java.util.*;
import com.android.tools.smali.dexlib2.iface.*;
/** Independent actual-APK gate for central playback morph and its existing event owner. */
public final class Effective18 {
 static void need(boolean x,String s){Effective16.need(x,s);}
 static void preserve(Map<String,ClassDef> o,Map<String,ClassDef> n,String... classes)throws Exception{for(String c:classes)need(Effective16.rawFull(o,c).equals(Effective16.rawFull(n,c)),"unrelated actual owner changed "+c);}
 static void baseline(Map<String,ClassDef> o)throws Exception{
  Effective16.refs(o,"k1","d","VideoView;->isPlaying","VideoView;->pause","MiniCompletion;->startFromControls","PlayerIcons;->background");
  Effective16.refs(o,"PlayerIcons","apply","PlayerMotion308;->bind","PlayerActions281;->ripple","FlatUi191;->playerBackground236");
  need(Effective16.count(Effective16.code(o,"PlayerIcons","apply"),"PlayerMotion308;->bind")==2,"central regular ImageView and Background binding not both present");
  Effective16.refs(o,"PlayerIcons$PlaybackWatcher","run","Class;->getMethod","PlayerIcons;->access$3","View;->postDelayed");
  Effective16.literal(Effective16.code(o,"PlayerIcons$PlaybackWatcher","run"),400,"old reconciliation period");
  need(Effective16.get(o,"AmbientCard217$Card").getSuperclass().equals("Landroid/graphics/drawable/LayerDrawable;"),"actual ambient container type");
  need(Effective16.count(Effective16.code(o,"AmbientCard217$Card","<init>"),"LayerDrawable;-><init>")==1,"ambient old background layer");
  Effective16.refs(o,"AmbientCard217$Panel","scan","AmbientCard217$Panel;->wrap","ViewGroup;->getChildAt");
  Effective16.refs(o,"AmbientCard217$Panel","wrap","View;->getBackground","AmbientCard217$Card;-><init>","AmbientCard217$Panel;->attach");
  Effective16.callOrder(Effective16.code(o,"AmbientCard217$Panel","attach"),"actual callback repair after ambient insertion","AmbientCard217;->access$700","LayerDrawable;->getDrawable","Drawable;->setCallback");
  Effective16.refs(o,"PlayerActions281$ControlRipple","<init>","RippleDrawable;-><init>");
  need(Effective16.get(o,"PlayerActions281$ControlRipple").getSuperclass().equals("Landroid/graphics/drawable/RippleDrawable;"),"native control ripple content and mask");
  Effective16.refs(o,"PlayerMotion308","<init>","ExpressiveMotion264;->fastEffects","->setDuration(J)");
  Effective16.literal(Effective16.code(o,"PlayerMotion308","<init>"),185,"old morph duration");
  need(Effective16.count(Effective16.code(o,"PlayerMotion308","bind"),"LayerDrawable;->getDrawable")==1,"old one-level unwrap path");
  need(Effective16.count(Effective16.code(o,"PlayerMotion308","onAnimationUpdate"),"Drawable;->getCallback")==2,"old one-hop callback path");
  System.out.println("BASELINE proven: native k1 immediate command + watcher; ambient Card→Ripple→Icon not handled by one-level old bind/tick; old 185ms FAST_EFFECT");
 }
 public static void main(String[] args)throws Exception{
  if(args.length<1||args.length>2)throw new IllegalArgumentException("Effective18 baseline-applied.apk [candidate-applied.apk]");
  var o=Effective16.load(args[0]);baseline(o);if(args.length==1)return;var n=Effective16.load(args[1]);
  Effective16.protectedOwners(o,n);
  preserve(o,n,"Le/e/a/k1;","Le/e/a/PlayerActions281$ControlRipple;","Le/e/a/AmbientCard217$Card;","Le/e/a/AmbientCard217$Panel;","Le/e/a/AmbientCard217;","Le/e/a/PlaybackIconShadow265;","Le/e/a/PlayerIcons$Icon;","Le/e/a/IconMotion265;","Le/e/a/PlayerPanel310;","Le/e/a/PlayerPanel311$State;","Le/e/a/MenuOrigin265;","Le/e/a/ResultMotion265;","Le/e/a/PlayerIcons$PlaybackWatcher;","Le/e/a/Media3VideoPlayer;","Lcom/sauzask/nicoid/NicoidVideoFragment;");
  Effective16.unchanged(o,n,"PlayerMotion308",Set.of("<init>","bind","onAnimationUpdate"),Set.of(),Set.of());
  Effective16.unchanged(o,n,"PlayerIcons",Set.of("apply","attach"),Set.of(),Set.of());
  Effective16.unchanged(o,n,"PlayerOverlayMotion265",Set.of("legacyFeedback"),Set.of(),Set.of());
  // Match the exact effective constructor and existing control-to-clock route.
  Effective16.refs(n,"PlayerMotion308","<init>","PlaybackMorphOwner265;->curve","->setInterpolator(","->setDuration(J)");
  Effective16.literal(Effective16.code(n,"PlayerMotion308","<init>"),340,"new morph duration");
  need(Effective16.count(Effective16.code(n,"PlayerMotion308","<init>"),"ExpressiveMotion264;->fastEffects")==0,"old critically front-loaded clock retained");
  Effective16.callOrder(Effective16.code(n,"PlayerMotion308","bind"),"confirmed existing morph transfer","PlayerMotion308;->glyph","PlaybackMorphOwner265;->previous","ExpressiveMotion264;->startEnabled","PlayerMotion308;->to");
  need(Effective16.count(Effective16.code(n,"PlayerMotion308","bind"),"LayerDrawable;->getDrawable")==0,"old one-level owner search retained");
  Effective16.refs(n,"PlayerMotion308","bind","PlayerMotion308;->settle","PlayerMotion308;-><init>");
  Effective16.callOrder(Effective16.code(n,"PlayerMotion308","onAnimationUpdate"),"actual clock updates leaf then redraw","PlaybackMorphOwner265;->activeOwner","ValueAnimator;->getAnimatedFraction","PlayerMotion308;->mix","PlaybackMorphOwner265;->redraw");
  Effective16.refs(n,"PlayerMotion308","onAnimationUpdate","PlayerMotion308;->settle");
  need(Effective16.count(Effective16.code(n,"PlayerMotion308","onAnimationUpdate"),"Drawable;->getCallback")==0,"old one-hop callback retained");
  Effective16.refs(n,"PlayerMotion308","glyphFrame","PlaybackIconShadow265;->motion");
  // Both actual first-render routes still lead to the existing morph only after real installation.
  var apply=Effective16.code(n,"PlayerIcons","apply");
  Effective16.callOrder(apply,"same-state check before new replacement","PlayerOverlayMotion265;->legacyFeedback","PlaybackMorphOwner265;->samePlayback","PlayerIcons$Icon;-><init>","ImageView;->setImageDrawable","PlayerMotion308;->bind");
  Effective16.callOrder(apply,"actual original background installed before bind","PlayerActions281;->ripple","FlatUi191;->playerBackground236","PlayerMotion308;->bind");
  need(Effective16.count(apply,"PlayerMotion308;->bind")==2,"both actual native install routes must survive");
  Effective16.callOrder(Effective16.code(n,"PlayerIcons","attach"),"existing central reconciliation remains","QueueButtons110;->bind","QueueVisibility204;->attach","PlayerIcons;->watchPlayback","PlaybackMorphOwner265;->owned","View;->getBackground");
  Effective16.refs(n,"PlayerOverlayMotion265","legacyFeedback","PlaybackIconShadow265;->playback","FlatUi191;->iconState235","View;->getTag","View;->setTag");
  Effective16.literal(Effective16.code(n,"PlayerOverlayMotion265","legacyFeedback"),0x7e023335,"original flat UI neutral state tag");
  preserve(o,n,"Le/e/a/FlatUi191;");
  // Exact installed-owner checks, nested content and callback validation, not a global animation flag.
  Effective16.refs(n,"PlaybackMorphOwner265","display","ImageView;->getDrawable","View;->getBackground");
  Effective16.refs(n,"PlaybackMorphOwner265","belongs","WeakReference;->get");
  Effective16.refs(n,"PlaybackMorphOwner265","chain","Drawable;->getCallback","PlaybackMorphOwner265;->directChild");
  Effective16.refs(n,"PlaybackMorphOwner265","directChild","LayerDrawable;->getNumberOfLayers","LayerDrawable;->getId","LayerDrawable;->getDrawable");
  Effective16.refs(n,"PlaybackMorphOwner265","search","LayerDrawable;->getNumberOfLayers","LayerDrawable;->getId","LayerDrawable;->getDrawable","PlaybackMorphOwner265;->search","PlaybackMorphOwner265;->belongs");
  Effective16.refs(n,"PlaybackMorphOwner265","foreignRoot","Drawable;->getCallback");
  for(String method:List.of("installed","previous","owned","samePlayback"))Effective16.refs(n,"PlaybackMorphOwner265",method,"PlaybackMorphOwner265;->foreignRoot");
  Effective16.refs(n,"PlaybackMorphOwner265","samePlayback","PlaybackMorphOwner265;->remembered","PlaybackMorphOwner265;->display","String;->equals");
  Effective16.refs(n,"PlaybackMorphOwner265","previous","PlaybackMorphOwner265;->installed","PlaybackMorphOwner265;->remembered","WeakReference;-><init>","WeakHashMap;->put");
  Effective16.refs(n,"PlaybackMorphOwner265","activeOwner","WeakReference;->get","PlayerIcons$Icon;->isVisible","View;->isEnabled","ExpressiveMotion264;->enabled","PlaybackMorphOwner265;->installed");
  Effective16.callOrder(Effective16.code(n,"PlaybackMorphOwner265","redraw"),"retain Drawable invalidation and bounded fallback","Drawable;->invalidateSelf","PlaybackMorphOwner265;->display","PlaybackMorphOwner265;->chain","Drawable;->getCallback","PlaybackMorphOwner265;->installed","View;->invalidateDrawable");
  need(Effective16.get(n,"PlaybackMorphOwner265$1").getInterfaces().contains("Landroid/animation/TimeInterpolator;"),"real Android clock interpolation interface");
  var curve=Effective16.code(n,"PlaybackMorphOwner265$1","getInterpolation");
  need(curve.stream().filter(i->i.getOpcode().name.startsWith("mul-float")).count()>=3,"smoothstep's cubic clock not present");
  for(String no:List.of("Bitmap;->","View;->requestLayout(","View;->setLayoutParams(","View;->setBackground(","VideoView;->","SurfaceView;->","Class;->forName","Method;->invoke"))
    need(Effective16.scanFamily(n,"PlaybackMorphOwner265",no)==0,"owner resolver must not mutate transport/layout "+no);
  System.out.println("ACTUAL ROUTE PASS 340ms clock, old nested callback limitation removed, confirmed-state transfer and same-state install skip, actual nested Drawable redraw, unchanged native k1/watcher/transport & neutral tag");
  System.out.println("Protected native action/transport, watcher, Ambient Card/ripple and all noncentral motion routes remain identical");
 }
}
