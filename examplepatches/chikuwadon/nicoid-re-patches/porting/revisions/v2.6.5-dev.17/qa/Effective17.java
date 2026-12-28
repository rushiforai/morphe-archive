import java.util.*;
import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
/** Applied APK only; assert narrow motion changes and actual old/new consumer ABI. */
public final class Effective17 {
 static final Set<String> NONE=Set.of();
 static void need(boolean b,String label){Effective16.need(b,label);}
 static Set<String> abi(ClassDef c){Set<String> s=new TreeSet<>();for(Method m:c.getMethods())if(AccessFlags.PUBLIC.isSet(m.getAccessFlags())||AccessFlags.PROTECTED.isSet(m.getAccessFlags()))s.add(m.toString());for(Field f:c.getFields())if(AccessFlags.PUBLIC.isSet(f.getAccessFlags())||AccessFlags.PROTECTED.isSet(f.getAccessFlags()))s.add(f.toString());return s;}
 public static void main(String[] args)throws Exception{
  if(args.length!=2)throw new IllegalArgumentException("Effective17 baseline-applied.apk candidate-applied.apk");
  var o=Effective16.load(args[0]);var n=Effective16.load(args[1]);need(o.keySet().equals(n.keySet()),"type inventory changed");
  Effective16.protectedOwners(o,n);
  for(String c:List.of("PlayerPanel310","PlayerPanel310$Glyph","PlayerPanel310$CenteredSend","PlayerPanel311","PlayerPanel311$State","CommandPanel311","MenuOrigin265","MenuOutcome265","ResultMotion265","NeutralHighlight265","VideoTags224","PlayerTheme","PlaybackIconShadow265","PlayerMotion308","PlayerIcons$Icon","PlayerIcons","AmbientLight$Toggle","CastControls218","PopupControls193","VideoMiniPlayer","SocialActions265","VideoDetails","VideoExtras","CommentDraft314$Binding","Registration265","ModernPosting","LocalPlaylists","DownloadJobs115","DownloadUi115$FolderPicker","Mp3Save214","PlayerDownloads116"))need(Effective16.raw(o,c).equals(Effective16.raw(n,c)),"user action, result or fixed draw owner changed: "+c);
  for(String c:List.of("IconMotion265","IconMotion265$Track","MenuGlyphSegments265","PlayerOverlayMotion265","SocialGlyph265","TagPress265"))need(abi(Effective16.get(n,c)).containsAll(abi(Effective16.get(o,c))),"existing public/protected ABI removed "+c);
  Effective16.unchanged(o,n,"TagPress265",Set.of("<init>"),NONE,NONE);
  Effective16.unchanged(o,n,"SocialGlyph265",Set.of("heart"),NONE,NONE);
  Effective16.unchanged(o,n,"PlayerOverlayMotion265",Set.of("drawSpecial","beginIcon","ambientDraw"),Set.of("scale"),NONE);
  // Actual compiled call graph: new clock supplies retained wind-up/rebound and
  // both Cast consumers share precisely this channel, rather than raw phase alone.
  var draw=Effective16.code(n,"IconMotion265","draw");
  need(Effective16.count(draw,"IconMotion265$Track;->castWave(I)F")==3,"menu three retained Cast channels missing");
  Effective16.refs(n,"IconMotion265","draw","MenuGlyphSegments265;->draw","IconMotion265;->transform");
  Effective16.refs(n,"IconMotion265$Track","start","IconMotion265$Track;->castWave","IconMotion265$Track;->strength","IconMotion265$Track;->displacement","IconMotion265$Track;->rotation","ValueAnimator;->cancel","ExpressiveMotion264;->startEnabled","View;->getGlobalVisibleRect","ValueAnimator;->start");
  Effective16.refs(n,"IconMotion265$Track","castWave","IconMotion265;->castWaveAt","IconMotion265$Track;->blend");
  Effective16.refs(n,"IconMotion265$Track","onAnimationUpdate","ExpressiveMotion264;->visible","View;->getGlobalVisibleRect","IconMotion265$Track;->stop");
  Effective16.refs(n,"PlayerOverlayMotion265","drawSpecial","IconMotion265;->castWave","IconMotion265;->strength","Canvas;->drawArc");
  need(Effective16.count(Effective16.code(n,"PlayerOverlayMotion265","drawSpecial"),"IconMotion265;->castWave")>=2,"native two distinct Cast wave channels missing");
  Effective16.refs(n,"PlayerOverlayMotion265","beginIcon","IconMotion265;->beginInset");
  Effective16.refs(n,"SocialGlyph265","heart","IconMotion265;->emphasis","Math;->min","Canvas;->drawPath");
  Effective16.literal(Effective16.code(n,"SocialGlyph265","heart"),Float.floatToIntBits(1.16f),"narrow 24-unit heart margin cap");
  Effective16.refs(n,"TagPress265","draw","IconMotion265;->fraction","Canvas;->drawRoundRect");
  // No new per-frame screenshot/layout work in any changed motion family.
  for(String c:List.of("IconMotion265","MenuGlyphSegments265","PlayerOverlayMotion265","SocialGlyph265","TagPress265"))for(String op:List.of("Bitmap;->createBitmap","Bitmap;->copy(","PixelCopy;->","SurfaceView;->","View;->requestLayout(","View;->setLayoutParams(","View;->postDelayed("))need(Effective16.scanFamily(n,c,op)==0,"performance/capture forbidden edge "+c+op);
  System.out.println("PASS dev17 actual exact narrow owner/protected state/result/shadow/Glass/seekbar and retained Cast channels/geometry ABI");
 }
}
