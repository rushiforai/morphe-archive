package e.e.a;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.WeakHashMap;

/** Visual projection only. Never infers playback from selection, current activity or queue index. */
public final class PlayingRows265 {
    private PlayingRows265() {}
    private static final WeakHashMap<View, Binding> rows = new WeakHashMap<>();
    private static final HashMap<String, WeakHashMap<Binding,Boolean>> attached = new HashMap<>();
    private static String current;
    private static boolean running;
    private static final Handler ui = new Handler(Looper.getMainLooper());

    // Output of the existing watch-id extraction or official API. Do not match a path, event id, or username.
    static String id(String s) {
        if(s==null || s.length()==0 || s.length()>32) return null;
        int i=0;
        if(s.startsWith("sm")||s.startsWith("so")||s.startsWith("nm")||s.startsWith("ss")) i=2;
        if(i==s.length()) return null;
        for(;i<s.length();i++){char c=s.charAt(i);if(c<'0'||c>'9')return null;}
        return s;
    }
    // All commits have a sequence chosen at callback ingress. A delayed binder callback cannot overwrite
    // a newer owner notification already applied on the main thread.
    private static final java.util.concurrent.atomic.AtomicLong issued=new java.util.concurrent.atomic.AtomicLong();
    private static long applied;
    public static void update(final String video,final boolean playing) {
        final long serial=issued.incrementAndGet();
        if(Looper.myLooper()!=Looper.getMainLooper()) {
            ui.post(new Runnable(){public void run(){apply(serial,video,playing);}});
        } else apply(serial,video,playing);
    }
    private static void apply(long serial,String video,boolean playing){
        if(serial<applied)return;applied=serial;
        String next=id(video); boolean play=next!=null && playing;
        boolean same=current==null?next==null:current.equals(next);
        if(same && running==play)return;
        String old=current;current=next;running=play;
        if(!same) notifyRows(old);notifyRows(next);
    }
    private static void notifyRows(String id) {
        WeakHashMap<Binding,Boolean> group=attached.get(id);
        if(group!=null) for(Binding row:group.keySet())if(row!=null)row.refresh();
    }
    public static void nativeRow(View row,View thumb,String id) {
        if(row==null)return;
        bind(row,thumb,row.findViewById(0x7f0801b4),id);
    }
    public static void bind(View row,View thumb,View spoken,String value) {
        if(row==null)return;
        if(thumb==null && !(spoken instanceof TextView))value=null;
        String video=id(value);Binding b=rows.get(row);
        if(b==null) {
            if(video==null)return;
            b=new Binding(row);rows.put(row,b);row.addOnAttachStateChangeListener(b);
        }
        if(video==null) {
            b.leave();row.removeOnAttachStateChangeListener(b);rows.remove(row);return;
        }
        if(video.equals(b.id) && b.thumb.get()==thumb && b.spoken.get()==spoken) {
            b.refresh();return;
        }
        b.leave();
        b.id=video; b.thumb=new WeakReference<View>(thumb); b.spoken=new WeakReference<View>(spoken);
        if(row.isAttachedToWindow())b.enter();
    }
    static final class Binding implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener {
        final WeakReference<View> root;
        WeakReference<View> thumb=new WeakReference<View>(null),spoken=thumb;
        String id; boolean member, shown;
        WeakReference<ViewTreeObserver> watched;
        Mark mark;
        CharSequence saved,ours;
        Binding(View v){root=new WeakReference<View>(v);}
        public void onViewAttachedToWindow(View v){enter();}
        public void onViewDetachedFromWindow(View v){leave();}
        void enter(){
            if(member||id==null)return;
            WeakHashMap<Binding,Boolean> set=attached.get(id);
            if(set==null){set=new WeakHashMap<>();attached.put(id,set);}
            set.put(this,Boolean.TRUE);member=true;refresh();
        }
        void leave(){
            if(member){
                WeakHashMap<Binding,Boolean> set=attached.get(id);
                if(set!=null){set.remove(this);if(set.isEmpty())attached.remove(id);}
                member=false;
            }
            clear();
        }
        void clear(){
            if(watched!=null){ViewTreeObserver t=watched.get();if(t!=null&&t.isAlive())t.removeOnGlobalLayoutListener(this);watched=null;}
            shown=false;clearProjection();
        }
        void clearProjection(){
            if(mark!=null){mark.remove();mark=null;}
            View v=spoken.get();
            if(v!=null && ours!=null && android.text.TextUtils.equals(v.getContentDescription(),ours))v.setContentDescription(saved);
            ours=null;saved=null;
        }
        public void onGlobalLayout(){
            View v=root.get();
            if(v!=null && shown!=visible(v))refresh();
            else if(mark!=null)mark.onViewportChanged();
        }
        static boolean visible(View v){return v.getWindowVisibility()==View.VISIBLE && v.isShown() && v.getAlpha()>0f;}
        void refresh(){
            if(!member||id==null||!id.equals(current)){clear();return;}
            View r=root.get(),a=thumb.get(),v=spoken.get();
            if(r==null)return;
            // Only a matched attached row observes visibility. If its tab is cached but hidden,
            // release semantics, layout listener, artwork and timer; reattach the projection on reveal.
            if(watched==null){
                ViewTreeObserver t=r.getViewTreeObserver();
                if(t.isAlive()){t.addOnGlobalLayoutListener(this);watched=new WeakReference<ViewTreeObserver>(t);}
            }
            shown=visible(r);
            if(!shown){clearProjection();return;}
            // Every video-list route provides the existing artwork. In a malformed/artless
            // fallback row leave the accessible state, never paint on the title.
            if(a!=null){
                if(mark==null)mark=new Mark(a);
                else mark.readTheme(a);
                if(mark.play!=running){mark.play=running;mark.nextPolicy=0;mark.cancel();mark.invalidateSelf();}
            }
            if(v!=null){
                CharSequence desc=v.getContentDescription();
                if(ours==null||!android.text.TextUtils.equals(desc,ours))saved=desc;
                CharSequence label=saved;
                if((label==null||label.length()==0)&&v instanceof TextView) label=((TextView)v).getText();
                String state=language(v,running);
                String combined=label==null||label.length()==0?state:label+" · "+state;
                if(!android.text.TextUtils.equals(combined,desc))v.setContentDescription(combined);
                ours=combined;
            }
        }
    }
    private static String language(View v,boolean play) {
        // Follow the app locale, not just the device locale.
        return PanelUi.tr(v.getContext(), play?"再生中":"一時停止中", play?"Playing":"Paused", play?"播放中":"已暫停");
    }

    // Only the currently matching row gets an overlay, layout callback or animation. No extra child/space.
    static final class Mark extends Drawable implements View.OnLayoutChangeListener, ViewTreeObserver.OnScrollChangedListener,Runnable {
        final WeakReference<View> anchor;
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Rect viewport=new Rect();
        final Point offset=new Point();
        final WeakReference<ViewTreeObserver> scroll;
        int accent,fg;
        final float density;
        float side,left,top;
        boolean play,queued,canMove,exposed,disposed;long nextPolicy;
        Mark(View v){
            anchor=new WeakReference<View>(v);
            density=v.getResources().getDisplayMetrics().density;
            ViewTreeObserver t=v.getViewTreeObserver();
            scroll=new WeakReference<ViewTreeObserver>(t);
            if(t.isAlive())t.addOnScrollChangedListener(this);
            readTheme(v);
            v.addOnLayoutChangeListener(this);v.getOverlay().add(this);size(v);
        }
        void readTheme(View v){
            int color=UiDialogs.accent(v.getContext())|0xff000000;
            if(accent!=color){accent=color;fg=Color.luminance(accent)>.179f?Color.BLACK:Color.WHITE;invalidateSelf();}
        }
        void cancel(){unscheduleSelf(this);queued=false;}
        void remove(){
            disposed=true;cancel();
            ViewTreeObserver t=scroll.get();if(t!=null&&t.isAlive())t.removeOnScrollChangedListener(this);
            View v=anchor.get();
            if(v!=null){
                // Root attachment may precede descendant attachment, merging a floating observer
                // into the actual window. Remove from that live tree too if it changed.
                ViewTreeObserver current=v.getViewTreeObserver();
                if(current!=t&&current.isAlive())current.removeOnScrollChangedListener(this);
                v.removeOnLayoutChangeListener(this);v.getOverlay().remove(this);
            }
        }
        boolean exposed(View v){
            if(disposed||v==null||side<6*density||!Binding.visible(v)||!v.getGlobalVisibleRect(viewport,offset))return false;
            // Local visible rectangle from the supplied reusable global scratch, including
            // parent clipping. A partly visible row need not animate a clipped-out corner.
            return viewport.left-offset.x<left+side && viewport.right-offset.x>left
                    && viewport.top-offset.y<top+side && viewport.bottom-offset.y>top;
        }
        void onViewportChanged(){
            boolean seen=exposed(anchor.get());
            if(!seen){if(queued)cancel();}
            else if(!exposed){nextPolicy=0;invalidateSelf();}
            exposed=seen;
        }
        public void onScrollChanged(){onViewportChanged();}
        public void run(){
            queued=false;
            exposed=exposed(anchor.get());
            if(exposed)invalidateSelf();
        }
        public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or_,int ob){size(v);onViewportChanged();}
        void size(View v){
            int w=v.getWidth(),h=v.getHeight();setBounds(0,0,w,h);
            // Physical upper-left in LTR and RTL, 4dp inset and compact 19dp.
            // On tiny artwork retain a proportional upper box, preserving lower progress/time.
            side=Math.min(Math.min(w*.30f,h*.38f),19*density);
            left=Math.min(4*density,w-side);top=Math.min(4*density,h-side);
            invalidateSelf();
        }
        public void draw(Canvas c){
            View v=anchor.get();exposed=exposed(v);
            if(!exposed){if(queued)cancel();return;}
            float s=side,x=left,y=top;
            paint.setColor(accent);c.drawRoundRect(x,y,x+s,y+s,s*.24f,s*.24f,paint);
            paint.setColor(fg);float u=s/12f;
            long now=SystemClock.uptimeMillis();
            if(play&&now>=nextPolicy){canMove=ExpressiveMotion264.startEnabled(v);nextPolicy=now+1500;}
            boolean moving=play&&canMove;
            int phase=moving?(int)((now/180)%3):0;
            if(play){
                for(int i=0;i<3;i++){
                    int height=3+2*((phase+i+1)%3);float left=x+(2.4f+i*2.7f)*u;
                    c.drawRoundRect(left,y+(9.5f-height)*u,left+1.8f*u,y+9.5f*u,u*.55f,u*.55f,paint);
                }
            }else{
                for(int i=0;i<2;i++){float left=x+(3f+4f*i)*u;c.drawRoundRect(left,y+3*u,left+2*u,y+9*u,u*.5f,u*.5f,paint);}
            }
            if(moving&&!queued){queued=true;scheduleSelf(this,now+180);}
        }
        public void setAlpha(int a){} public void setColorFilter(ColorFilter f){} public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
    }
}
