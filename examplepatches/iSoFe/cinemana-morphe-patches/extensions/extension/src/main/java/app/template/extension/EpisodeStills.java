package app.template.extension;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.graphics.Rect;
import android.widget.ImageView;
import java.lang.reflect.Field;
import java.util.concurrent.Future;

/** The episode binding and the attached card both refresh the same image token. */
public final class EpisodeStills {
    private static final int TASK_TAG=0x7e700001, GENERATION_TAG=0x7e700002, RETRIES_TAG=0x7e700003, WATCH_TAG=0x7e810001;
    private EpisodeStills() {}
    private static void cancel(ImageView v){Object task=v.getTag(TASK_TAG);if(task instanceof Future)TmdbImages.cancelEpisode((Future<?>)task);v.setTag(TASK_TAG,null);v.setTag(GENERATION_TAG,null);}

    public static void onBind(final Object binding) {
        if (binding == null) return;
        try {
            View item = null;
            for (Class<?> type=binding.getClass(); type!=null; type=type.getSuperclass()) {
                try {
                    Field f=type.getDeclaredField("v");
                    f.setAccessible(true);
                    Object v=f.get(binding);
                    if(v instanceof View) { item=(View)v; break; }
                } catch(NoSuchFieldException ignored) {}
            }
            if(item==null) return;
            final View card=item;
            card.post(() -> attach(card.getContext(), card, binding));
        } catch(Throwable ignored) {}
    }

    public static void attach(Context ctx, View item) {
        if(item==null) return;
        int key=idOf(ctx,"dataBinding");
        Object binding=key==0?null:item.getTag(key);
        if(binding!=null) attach(ctx,item,binding);
    }

    static void refresh(View root) {
        if(root==null) return;
        Context ctx=root.getContext();
        int key=idOf(ctx,"video_info_episode_number");
        if(key!=0) refresh(root,ctx,key);
    }
    private static void refresh(View root,Context ctx,int key) {
        if(root.getTag(key) instanceof ImageView) { attach(ctx,root); return; }
        if(root instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)root;
            for(int i=0;i<group.getChildCount();i++) refresh(group.getChildAt(i),ctx,key);
        }
    }

    // Wait for an actual visible card; recycling/detaching invalidates only that UI consumer.
    private static final class Watch implements View.OnAttachStateChangeListener,ViewTreeObserver.OnPreDrawListener{
        final View item; final ImageView still; Object binding; ViewTreeObserver observer;
        Watch(View item,ImageView still){this.item=item;this.still=still;item.addOnAttachStateChangeListener(this);}
        final Rect bounds = new Rect();
        boolean visible(){return VisibleWork96.visible(item)&&item.getGlobalVisibleRect(bounds);}
        void await(){
            if(!item.isAttachedToWindow()||observer!=null)return;
            observer=item.getViewTreeObserver();observer.addOnPreDrawListener(this);
        }
        void stop(){if(observer!=null&&observer.isAlive())observer.removeOnPreDrawListener(this);observer=null;}
        @Override public boolean onPreDraw(){
            if(visible()){stop();attach(item.getContext(),item,binding);}return true;
        }
        @Override public void onViewAttachedToWindow(View view){attach(item.getContext(),item,binding);}
        @Override public void onViewDetachedFromWindow(View view){
            stop();
            if(still.getTag(TASK_TAG)!=null){cancel(still);still.setTag(null);}
        }
    }

    private static void attach(Context ctx, View item, Object binding) {
        try {
            int key=idOf(ctx,"video_info_episode_number");
            if(key==0) return;
            Object tagged=item.getTag(key);
            if(!(tagged instanceof ImageView)) return;
            final ImageView still=(ImageView)tagged;
            Watch watch=item.getTag(WATCH_TAG) instanceof Watch?(Watch)item.getTag(WATCH_TAG):null;
            if(watch==null){watch=new Watch(item,still);item.setTag(WATCH_TAG,watch);}
            watch.binding=binding;
            if(!Preferences84.enabled(ctx,Preferences84.Option.SHOW_STILLS)){watch.stop();cancel(still);still.animate().cancel();still.setTag(null);still.setImageDrawable(null);still.setBackgroundColor(0);still.setAlpha(0f);return;}
            final Object model=findModel(binding);
            final int season=TmdbImages.number(TmdbImages.field(model,"season"));
            final int episode=TmdbImages.number(TmdbImages.field(model,"episodeNummer"));
            final TmdbImages.Media media=TmdbImages.forItem(item,model);
            if(model==null || !media.valid() || season<=0 || episode<=0) {
                watch.stop(); cancel(still); still.animate().cancel(); still.setTag(null); still.setImageDrawable(null); still.setAlpha(0f);
                return;
            }
            final String token=media.key+"|"+media.imdb+"|"+season+"|"+episode;
            boolean same=token.equals(still.getTag());
            if(!watch.visible()){
                if(!same){cancel(still);still.setTag(null);still.setImageDrawable(null);still.setAlpha(0f);}
                watch.await();return;
            }
            watch.stop();
            if(!same)still.setTag(RETRIES_TAG,null);
            if(same) {
                Object retry=still.getTag(key);
                if(!(retry instanceof Long) || System.currentTimeMillis() < (Long)retry) return;
            }
            cancel(still);
            still.setTag(key,null);
            still.animate().cancel();
            still.setTag(token);
            if(!same || still.getDrawable()==null) {
                still.setImageDrawable(null);
                still.setBackgroundColor(Appearance85.color(0xFF14242E,Appearance85.PANEL)); // local skeleton, never blocks the card
                still.setAlpha(1f);
            }
            final Context app=ctx.getApplicationContext();
            final Object generation=new Object();
            still.setTag(GENERATION_TAG,generation);
            long started=android.os.SystemClock.elapsedRealtime();
            Future<?> task=TmdbImages.episode(() -> {
                TmdbImages.Artwork result=new TmdbImages.Artwork(null,true);
                try { result=TmdbImages.still(app,media,season,episode); }
                catch(Throwable error) { TmdbImages.log(app,"S"+season+"E"+episode+": "+error.getClass().getSimpleName()); }
                final Bitmap bmp=result.bitmap;
                final boolean retry=result.retry;
                still.post(() -> {
                    if(still.getTag(GENERATION_TAG)!=generation||!token.equals(still.getTag())) return;
                    still.setTag(TASK_TAG,null);
                    still.setBackgroundColor(0x00000000);
                    if(bmp!=null) {
                        still.setImageBitmap(bmp);
                        CrashLog.note("Stage81 displayed still "+(android.os.SystemClock.elapsedRealtime()-started)+"ms");
                        still.setAlpha(1f);
                    } else if(still.getDrawable()==null) {
                        still.setAlpha(0f); // app poster remains underneath
                    }
                    int attempts=still.getTag(RETRIES_TAG) instanceof Integer?(Integer)still.getTag(RETRIES_TAG):0;
                    if(retry && attempts<2) {
                        still.setTag(RETRIES_TAG,attempts+1);
                        long delay=attempts==0?2500L:6000L;
                        still.setTag(key,Long.valueOf(System.currentTimeMillis()+delay));
                        still.postDelayed(()->{
                            if(still.isAttachedToWindow()&&still.getTag(GENERATION_TAG)==generation)attach(ctx,item,binding);
                        },delay+50L);
                    } else if(retry || bmp==null) {
                        still.setTag(key,Long.valueOf(System.currentTimeMillis()+30000L));
                    } else still.setTag(RETRIES_TAG,null);
                });
            });
            if(task==null) {
                still.setBackgroundColor(0x00000000);if(still.getDrawable()==null)still.setAlpha(0f);
                int retries=still.getTag(RETRIES_TAG) instanceof Integer?(Integer)still.getTag(RETRIES_TAG):0;
                still.setTag(RETRIES_TAG,retries+1);
                long delay=retries<2?1200L:30000L;
                still.setTag(key,Long.valueOf(System.currentTimeMillis()+delay));
                if(retries<2)still.postDelayed(()->{
                    if(still.isAttachedToWindow()&&still.getTag(GENERATION_TAG)==generation)attach(ctx,item,binding);
                },delay+50L);
            } else still.setTag(TASK_TAG,task);
        } catch(Throwable error) { TmdbImages.log(ctx,"episode card: "+error.getClass().getSimpleName()); }
    }

    // ---------- finding the episode data in the item binding ----------

    private static Object findModel(Object binding) {
        for (Class<?> c = binding.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                try {
                    if (f.getType().isPrimitive() || View.class.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    Object v = f.get(binding);
                    if (v == null) continue;
                    if (looksLikeVideo(v)) return v;
                    if (v.getClass().getName().startsWith("com.shabakaty.")) {
                        Object inner = innerModel(v);
                        if (inner != null) return inner;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static Object innerModel(Object holder) {
        for (Class<?> c = holder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                try {
                    if (f.getType().isPrimitive()) continue;
                    f.setAccessible(true);
                    Object v = f.get(holder);
                    if (v != null && looksLikeVideo(v)) return v;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static boolean looksLikeVideo(Object o) {
        try {
            o.getClass().getDeclaredField("imdbUrlRef");
            o.getClass().getDeclaredField("episodeNummer");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static String stringField(Object o, String name) {
        if (o == null) return null;
        try {
            Field f = o.getClass().getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(o);
            return v instanceof String ? (String) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static int idOf(Context ctx, String name) {
        return ctx.getResources().getIdentifier(name,"id",ctx.getPackageName());
    }
}
