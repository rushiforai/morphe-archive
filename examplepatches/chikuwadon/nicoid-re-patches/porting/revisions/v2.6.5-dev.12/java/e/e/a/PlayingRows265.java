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
            boolean textOnly=a==null;
            if(a==null)a=v;
            if(a==null)return;
            if(mark==null)mark=new Mark(a,textOnly);
            if(mark.play!=running){mark.play=running;mark.cancel();mark.invalidateSelf();}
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
    static final class Mark extends Drawable implements View.OnLayoutChangeListener,Runnable {
        final WeakReference<View> anchor; final boolean textOnly;
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        final int accent,fg;final float density;
        boolean play,queued,canMove;long nextPolicy;
        Mark(View v,boolean textOnly){
            anchor=new WeakReference<View>(v);this.textOnly=textOnly;
            density=v.getResources().getDisplayMetrics().density;
            accent=UiDialogs.accent(v.getContext())|0xff000000;
            fg=Color.luminance(accent)>.179f?Color.BLACK:Color.WHITE;
            v.addOnLayoutChangeListener(this);v.getOverlay().add(this);size(v);
        }
        void cancel(){unscheduleSelf(this);queued=false;}
        void remove(){cancel();View v=anchor.get();if(v!=null){v.removeOnLayoutChangeListener(this);v.getOverlay().remove(this);}}
        public void run(){queued=false;invalidateSelf();}
        public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or_,int ob){size(v);}
        void size(View v){setBounds(0,0,v.getWidth(),v.getHeight());invalidateSelf();}
        public void draw(Canvas c){
            View v=anchor.get();if(v==null||v.getWindowVisibility()!=View.VISIBLE||!v.isShown()||v.getAlpha()<=0f)return;
            Rect b=getBounds();int w=b.width(),h=b.height();if(w<=0||h<=0)return;
            if(textOnly) {
                // Non-artwork queue row: underline the first glyphs, never add a line or change advance.
                if(!(v instanceof TextView))return;TextView tv=(TextView)v;
                android.text.Layout l=tv.getLayout();if(l==null||l.getLineCount()==0)return;
                float offsetX=tv.getCompoundPaddingLeft()-tv.getScrollX();
                boolean rtl=l.getParagraphDirection(0)<0;
                float left=offsetX+l.getLineLeft(0),right=offsetX+l.getLineRight(0);
                float width=Math.min(Math.max(0,right-left),16*density);
                float x=rtl?right-width:left;
                float y=tv.getBaseline()+density;
                paint.setColor(tv.getCurrentTextColor());c.drawRect(x,y,x+width*(play?1f:.39f),y+density,paint);
                if(!play)c.drawRect(x+width*.62f,y,x+width,y+density,paint);
                return;
            }
            // Upper middle of the artwork: preserve native rank at the side, duration at lower end,
            // progress along the bottom and the paid/corner badges. Never covers adjacent metadata.
            float s=Math.min(Math.min(w*.30f,h*.38f),18*density);
            if(s<6*density)return;
            float x=(w-s)*.5f,y=Math.min(3*density,h-s);
            paint.setColor(accent);c.drawRoundRect(x,y,x+s,y+s,s*.3f,s*.3f,paint);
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
