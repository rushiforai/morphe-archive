package app.yydarlinker.aicaptions.overlay;

import app.yydarlinker.aicaptions.CaptionDisplayPage;
import app.yydarlinker.aicaptions.CaptionPresentationBudget;
import app.yydarlinker.aicaptions.CaptionRenderSpec;
import app.yydarlinker.aicaptions.TranslationPresentation;
import app.yydarlinker.aicaptions.diagnostics.CaptionDiagnostics;
import app.yydarlinker.aicaptions.host.CaptionActions;
import app.yydarlinker.aicaptions.host.CaptionSurface;
import app.yydarlinker.aicaptions.host.NativeCaptionBridge;
import app.yydarlinker.aicaptions.settings.AiCaptionConfig;

import static org.junit.Assert.*;

import android.app.Activity;
import android.graphics.Rect;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

/** Native Android text measurement with controlled player bounds; not a real YouTube screenshot. */
public class CaptionUiGeometryFixture {
  public static Rect bounds;
  public static boolean shorts;
  public static boolean miniplayer;
  public static int renderFaults;
  Activity a;

  @Implements(CaptionSurface.class)
  public static class Geometry {
    @Implementation
    public static boolean isShorts() {
      return shorts;
    }

    @Implementation
    protected static boolean miniplayerSurfaceVisible(boolean discover) {
      return miniplayer && bounds != null && !bounds.isEmpty();
    }

    @Implementation
    public static boolean shortsSurfaceNow() {
      return shorts;
    }

    @Implementation
    public static View refresh() {
      return null;
    }

    @Implementation
    public static Rect currentVideoBounds(View h) {
      if (renderFaults > 0) {
        renderFaults--;
        throw new IllegalStateException("fixture render fault");
      }
      return bounds == null ? null : new Rect(bounds);
    }

    @Implementation
    public static Rect projectedVideoBounds(CaptionSurface.Projection frame) {
      return bounds == null ? null : new Rect(bounds);
    }
  }

  public void setup() {
    NativeCaptionBridge.setCc(NativeCaptionBridge.ON);
    shorts = false;
    bounds = new Rect(0, 0, 600, 340);
    a = Robolectric.buildActivity(Activity.class).setup().visible().get();
    a.getResources().getDisplayMetrics().widthPixels = 1264;
    a.getResources().getDisplayMetrics().heightPixels = 2736;
    AiCaptionConfig.saveCaptionSizeTier(a, 2);
    CaptionActions.install(new app.yydarlinker.caption.contracts.CaptionContracts.CaptionPort(){
      public void command(app.yydarlinker.caption.contracts.CaptionContracts.Action action,String value){}public boolean active(){return false;}public boolean ownsNativeTrack(){return false;}public String restoreTarget(String u){return u;}public String videoId(){return "fixture";}public void playback(long t){}
    },new CaptionActions.SettingsServices(){public CaptionActions.ApiTestResult testApi(){return new CaptionActions.ApiTestResult("fixture", false);}public java.util.List<String> models(String endpoint){return java.util.Collections.emptyList();}
      public java.util.List<CaptionDisplayPage> displayPages(String body,long start,long end,CaptionPresentationBudget geometry,CaptionRenderSpec spec){return TranslationPresentation.pages(body,start,end,geometry,spec);}
    });
    CaptionOverlay.resetPresentationDedupForTests();
    CaptionOverlay.clear();
    CaptionOverlay.setActivity(a);
  }

  void awaitPreparedCaption(){
    long deadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(4);
    while(System.nanoTime()<deadline){
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(20));
      try{TextView view=text();FrameLayout box=anchor();if(view!=null&&view.getText().length()>0&&box!=null&&box.getVisibility()==View.VISIBLE
          &&((Long)field("layoutHoldSince"))<0)return;}catch(Exception ignored){} // not the previous caption held during layout
      try{Thread.sleep(2);}catch(InterruptedException stopped){Thread.currentThread().interrupt();throw new AssertionError(stopped);}
    }
    throw new AssertionError("Upstream page never became visible: "+presentationHistory());
  }

  public void done() {
    CaptionOverlay.clear();
    CaptionOverlay.setActivity(null);
    a.finish();
  }

  static Object field(String name) throws Exception {
    Field f = CaptionOverlay.class.getDeclaredField(name);
    f.setAccessible(true);
    return f.get(null);
  }

  TextView text() throws Exception {
    return (TextView) ((WeakReference<?>) field("textRef")).get();
  }

  FrameLayout anchor() throws Exception {
    return (FrameLayout) ((WeakReference<?>) field("anchorRef")).get();
  }

  String presentationHistory() {
    return CaptionDiagnostics.history(a);
  }

}
