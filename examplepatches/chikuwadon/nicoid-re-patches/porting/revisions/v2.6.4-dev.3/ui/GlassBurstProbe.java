package e.e.a;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.widget.ListView;
import java.util.ArrayList;

public final class GlassBurstProbe {
    private static int checks, failures, scheduled, hiddenCaptures;
    static void check(boolean value, String description) {
        checks++;
        if (!value) { failures++; System.out.println("FAIL " + description); }
    }
    static final class Row extends View {
        ArrayList<Runnable> pending = new ArrayList<>();
        long delay;
        int posts, invalidations;
        boolean accept = true;
        @Override public boolean postDelayed(Runnable r,long ms) {
            if (!accept) return false;
            posts++; delay=ms; pending.add(r); return true;
        }
        @Override public void postInvalidateDelayed(long ms) {
            posts++; delay=ms;
            pending.add(new Runnable(){public void run(){invalidate();}});
        }
        @Override public boolean removeCallbacks(Runnable r) {return pending.remove(r);}
        @Override public void invalidate() {invalidations++;}
        void drain() {ArrayList<Runnable> old=new ArrayList<>(pending); pending.clear(); for(Runnable r:old) r.run();}
    }
    static final class Bound extends ListView {
        @Override public boolean isAttachedToWindow() {return true;}
        // Window clipping and own/ancestor visibility are independent test axes.
        @Override public boolean getLocalVisibleRect(Rect r){r.set(0,0,w,h); return true;}
    }
    public static void main(String[] args) {
        boolean requirePass=args.length==0 || !args[0].equals("baseline");
        Row row=new Row(); Bound list=new Bound(); View root=new View();
        row.tag="selection-header"; row.root=list.root=root; root.child=list;
        row.w=list.w=600; row.h=64; list.h=720;
        row.setTag(0x7e026345,list);
        Drawable f=new Drawable(); SelectionSurface263 s=(SelectionSurface263)SelectionSurface263.wrap(row,f);
        row.bg=s; s.getBounds().set(0,0,row.w,row.h);
        Canvas canvas=new Canvas(); SystemClock.now=1000; PageGlass257.captures=0;
        s.draw(canvas); check(PageGlass257.captures==1,"first visible source sampled");
        for(int i=0;i<64;i++){s.onScrollChanged();s.onGlobalLayout();}
        for(int i=0;i<8;i++)s.draw(canvas);
        scheduled=row.posts;
        check(row.pending.size()==1,"128 observer notifications + 8 early draws schedule just one callback");
        check(row.delay==140 && PageGlass257.captures==1,"capture period preserved, no early resample");
        SystemClock.now+=140; row.drain(); s.draw(canvas);
        check(PageGlass257.captures==2 && row.invalidations==1,"one invalidation, one trailing refresh");
        s.onScrollChanged(); check(!row.pending.isEmpty(),"later burst can schedule");
        s.onViewDetachedFromWindow(row); check(row.pending.isEmpty() && row.tree.linked==0,"detach cancels pending callback and observers");
        row.drain(); SystemClock.now+=141;s.draw(canvas);
        int before=PageGlass257.captures,draws=canvas.draws;
        list.shown=false;s.onGlobalLayout(); SystemClock.now+=141;row.drain();s.draw(canvas);
        hiddenCaptures=PageGlass257.captures-before;
        check(hiddenCaptures==0 && draws==canvas.draws,"explicitly bound but not shown: no old or new pixels");
        list.shown=true;s.onGlobalLayout();SystemClock.now+=141;row.drain();s.draw(canvas);
        check(PageGlass257.captures==before+hiddenCaptures+1,"visible owner recaptured");
        int posts=row.posts; row.shown=false;s.onScrollChanged();check(row.posts==posts,"hidden bar does not post");
        row.shown=true;s.onScrollChanged();row.bg=f;int was=row.invalidations;row.drain();
        check(row.invalidations==was,"replaced surface does not invalidate previous owner's row");
        row.bg=s;SystemClock.now+=141;s.draw(canvas);
        row.accept=false;s.onScrollChanged();row.accept=true;s.onScrollChanged();
        check(row.pending.size()==1,"rejected post does not suppress later delivery");
        before=PageGlass257.captures;UiDialogs.pref=false;s.draw(canvas);
        check(row.pending.isEmpty() && row.tree.linked==0 && PageGlass257.captures==before,"disabling Glass cancels pending work");
        System.out.printf("checks=%d failures=%d requestsPerBurst=%d hiddenCaptures=%d%n", checks,failures,scheduled,hiddenCaptures);
        if(requirePass ? failures!=0 : scheduled!=136 || hiddenCaptures!=1 || failures==0) throw new AssertionError("Unexpected result");
    }
}
