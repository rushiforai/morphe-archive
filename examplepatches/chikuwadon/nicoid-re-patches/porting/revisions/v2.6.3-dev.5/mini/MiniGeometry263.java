package e.e.a;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.preference.*;
import android.view.*;
import android.widget.FrameLayout;
import java.util.Map;
/** Store only user commits, not projections on smaller screens. PPM is portable across density/window changes. */
public final class MiniGeometry263 implements Runnable {
    static final String KEY="mini_remember_geometry", W="mini_width_dp", X="mini_anchor_x_ppm", Y="mini_anchor_y_ppm";
    static final int Q=1000000;
    private final SharedPreferences prefs; private final VideoMiniPlayer$Placement placement;
    private int w,x,y;
    private MiniGeometry263(SharedPreferences p,VideoMiniPlayer$Placement placement){this.prefs=p;this.placement=placement;}
    private static final android.os.Handler H=new android.os.Handler(android.os.Looper.getMainLooper());
    private static MiniGeometry263 pending;
    private static final java.util.WeakHashMap<VideoMiniPlayer$Placement,Boolean> seen=new java.util.WeakHashMap<VideoMiniPlayer$Placement,Boolean>();
    public void run(){if(pending!=this)return;pending=null;if(enabled(prefs))prefs.edit().putInt(W,w).putInt(X,x).putInt(Y,y).apply();}
    static void flush(){if(pending!=null){H.removeCallbacks(pending);pending.run();}}
    static boolean enabled(SharedPreferences p){try{return p.getBoolean(KEY,true);}catch(ClassCastException e){return true;}}
    static boolean valid(int w,int x,int y){return w>0&&w<=32768&&x>=0&&x<=Q&&y>=0&&y<=Q;}
    static float frac(float x){return Math.max(0f,Math.min(1f,x));}
    static void restore(FrameLayout panel,VideoMiniPlayer$Placement pos){
        flush();SharedPreferences p=PreferenceManager.getDefaultSharedPreferences(panel.getContext());
        boolean on=enabled(p); Boolean prev=seen.put(pos,Boolean.valueOf(on));
        if(prev!=null&&prev.booleanValue()==on&&!on)return; // preserve temporary edits during this OFF session
        if(!on){pos.widthDp=196;pos.x=pos.y=Float.NaN;return;}
        try {int w=p.getInt(W,-1),x=p.getInt(X,-1),y=p.getInt(Y,-1);
          if(valid(w,x,y)){pos.widthDp=w;pos.x=(float)x/Q;pos.y=(float)y/Q;}
        }catch(ClassCastException ignored){}
    }
    static void save(FrameLayout panel,VideoMiniPlayer$Placement pos){
        SharedPreferences p=PreferenceManager.getDefaultSharedPreferences(panel.getContext());
        if(!enabled(p)||Float.isNaN(pos.x)||Float.isNaN(pos.y))return;
        int w=pos.widthDp,x=Math.round(frac(pos.x)*Q),y=Math.round(frac(pos.y)*Q);
        if(!valid(w,x,y))return;
        if(pending==null||pending.placement!=pos){flush();pending=new MiniGeometry263(p,pos);}
        pending.w=w;pending.x=x;pending.y=y;
        // A single trailing write per gesture burst; bounded flush on session reopen/host detach.
        H.removeCallbacks(pending);H.postDelayed(pending,120);
    }
    static void register(Map<String,String> m){m.put(KEY,"boolean");m.put(W,"int");m.put(X,"int");m.put(Y,"int");}
    static void install(PreferenceActivity a){
        if(a==null||a.getPreferenceScreen()==null)return;
        Preference p=a.findPreference(KEY);
        if(p==null){
            SwitchPreference sw=new SwitchPreference(a);sw.setKey(KEY);sw.setDefaultValue(Boolean.TRUE);sw.setPersistent(true);
            // Will be reparented next to the inertia option by SettingsCategories241.locate.
            a.getPreferenceScreen().addPreference(sw);p=sw;
        }
        p.setTitle(PanelUi.tr(a,"ミニプレイヤーのサイズと位置を記憶","Remember mini-player size and position","記住迷你播放器的大小和位置"));
        p.setSummary(PanelUi.tr(a,"次に開いたときも同じ配置を使用します","Use this placement the next time you open the mini-player","下次開啟時使用相同配置"));
    }
    static int dp(FrameLayout p,int x){return Math.round(x*p.getResources().getDisplayMetrics().density);}
    // Coordinates of panel.getLeft()/getTop() in the parent, not absolute screen pixels.
    static Rect bounds(FrameLayout panel){
       View p=(View)panel.getParent(); Rect b=new Rect(p.getPaddingLeft(),p.getPaddingTop(),
              p.getWidth()-p.getPaddingRight(),p.getHeight()-p.getPaddingBottom());
       if(android.os.Build.VERSION.SDK_INT>=19&&p.isAttachedToWindow()){
          int[] loc=new int[2];p.getLocationOnScreen(loc);Rect visible=new Rect();p.getWindowVisibleDisplayFrame(visible);
          visible.offset(-loc[0],-loc[1]);if(!visible.isEmpty()&&!b.intersect(visible)){b.setEmpty();return b;}
          WindowInsets wi=android.os.Build.VERSION.SDK_INT>=23?p.getRootWindowInsets():null;View root=p.getRootView();
          if(wi!=null&&root!=null){
            int[] org=new int[2];root.getLocationOnScreen(org);
            int l=wi.getSystemWindowInsetLeft(),t=wi.getSystemWindowInsetTop(),r=wi.getSystemWindowInsetRight(),bo=wi.getSystemWindowInsetBottom();
            if(android.os.Build.VERSION.SDK_INT>=28&&wi.getDisplayCutout()!=null){
              DisplayCutout c=wi.getDisplayCutout();l=Math.max(l,c.getSafeInsetLeft());t=Math.max(t,c.getSafeInsetTop());r=Math.max(r,c.getSafeInsetRight());bo=Math.max(bo,c.getSafeInsetBottom());
            }
            int dx=org[0]-loc[0],dy=org[1]-loc[1];if(!b.intersect(dx+l,dy+t,dx+root.getWidth()-r,dy+root.getHeight()-bo))b.setEmpty();
          }
       }
       return b;
    }
    static int within(int i,int lo,int hi){return Math.max(lo,Math.min(hi,i));}
    static int cap(int wanted,int availW,int availH,float ratio,int min,int gap){
        if(!(ratio>0)||Float.isInfinite(ratio))ratio=.5625f;
        int max=Math.min(Math.max(1,availW-gap),Math.max(1,(int)(availH/ratio)));
        return Math.min(max,Math.max(min,wanted));
    }
    static int clamp(FrameLayout p,int wanted,float ratio){if(!(p.getParent() instanceof View))return 1;Rect b=bounds(p);return cap(wanted,b.width(),b.height(),ratio,dp(p,156),dp(p,12));}
    static Rect geometry(FrameLayout p,VideoMiniPlayer$Placement pos,float ratio,int w,int x,int y,int mode){
       View parent=(View)p.getParent();if(parent==null||parent.getWidth()<=0||parent.getHeight()<=0)return null;
       Rect b=bounds(p);if(b.isEmpty())return null;
       if(!(ratio>0)||Float.isInfinite(ratio))ratio=.5625f;
       w=cap(mode==0?dp(p,pos.widthDp):w,b.width(),b.height(),ratio,dp(p,156),dp(p,12));
       int h=Math.min(b.height(),Math.max(1,Math.round(w*ratio)));
       int rangeX=Math.max(0,b.width()-w),rangeY=Math.max(0,b.height()-h);
       if(mode==0){
           x=b.left+(Float.isNaN(pos.x)?rangeX-dp(p,12):Math.round(frac(pos.x)*rangeX));
           y=b.top+(Float.isNaN(pos.y)?rangeY-dp(p,68):Math.round(frac(pos.y)*rangeY));
       }
       x=within(x,b.left,b.left+rangeX);y=within(y,b.top,b.top+rangeY);
       FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)p.getLayoutParams();
       int ml=x-parent.getPaddingLeft(), mt=y-parent.getPaddingTop();
       p.setTranslationX(0);p.setTranslationY(0);
       if(lp.width!=w||lp.height!=h||lp.leftMargin!=ml||lp.topMargin!=mt||lp.gravity!=51||lp.rightMargin!=0||lp.bottomMargin!=0){
          lp.width=w;lp.height=h;lp.gravity=51;lp.setMargins(ml,mt,0,0);p.setLayoutParams(lp);
       }
       if(mode==2){if(rangeX>0)pos.x=(float)(x-b.left)/rangeX;else if(Float.isNaN(pos.x))pos.x=1f;if(rangeY>0)pos.y=(float)(y-b.top)/rangeY;else if(Float.isNaN(pos.y))pos.y=1f;
         pos.widthDp=Math.round(w/p.getResources().getDisplayMetrics().density);save(p,pos);}
       return new Rect(x,y,x+w,y+h);
    }
    static void drag(FrameLayout p,float x,float y){if(!(p.getParent() instanceof View))return;Rect b=bounds(p);if(b.isEmpty())return;
      p.setTranslationX(Math.max(b.left,Math.min(x,b.right-p.getWidth()))-p.getLeft());
      p.setTranslationY(Math.max(b.top,Math.min(y,b.bottom-p.getHeight()))-p.getTop());
    }
}
