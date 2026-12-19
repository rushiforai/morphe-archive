package app.template.extension;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;

/** Only the Downloads fragments/rows of Cinemana 5.3.3. Native adapters and playback remain in charge. */
public final class Downloads65 {
    private static final String P="com.shabakaty.downloader.";
    private static final int ROW=0x7e650001, PAGE=0x7e650002, LIST=0x7e650003, INSIDE=0x7e650004;
    private static final int CLEARANCE=0x7e670001;
    // This scrollable already reserves room for both floating capsules.
    static boolean ownsClearance(View v){return Boolean.TRUE.equals(v.getTag(CLEARANCE))&&enabled(v);}
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final ExecutorService IO=Executors.newSingleThreadExecutor();
    private static final Map<Object,Integer> RETURN=new WeakHashMap<>();
    private static final ArrayDeque<String> UI67C=new ArrayDeque<>();
    private static void ui67c(String line){
        try { Diagnostic78.note("DOWNLOAD_UI",line); } catch(Throwable ignored) {}
        synchronized(UI67C){UI67C.addLast(android.os.SystemClock.uptimeMillis()+"ms "+line);while(UI67C.size()>120)UI67C.removeFirst();}
    }
    static String uiDiagnostics(){synchronized(UI67C){StringBuilder s=new StringBuilder();for(String line:UI67C)s.append(line).append('\n');return s.toString();}}
    private static String identity(Object o){return o==null?"null":Integer.toHexString(System.identityHashCode(o));}
    private static int adapterCount(View recycler){try{Object a=call(recycler,"getAdapter");return a==null?-1:((Number)call(a,"getItemCount")).intValue();}catch(Throwable e){return -1;}}
    private static String dimensions(View v){return v.getWidth()+"x"+v.getHeight();}
    private static boolean sizeIs(View v,int w,int h){ViewGroup.LayoutParams p=v.getLayoutParams();return p!=null&&p.width==w&&p.height==h;}
    private static final int FG=0xffedf4f8,SUB=0xffa0b3be,BG=0xff06131b,PANEL=0xff172b36;
    private Downloads65(){}
    static void log(String s){CrashLog.note("Downloads65: "+s);}
    private static boolean enabled(View v){Configuration c=v.getResources().getConfiguration();return c.smallestScreenWidthDp>=600&&c.orientation==Configuration.ORIENTATION_LANDSCAPE;}
    private static int dp(View v,int n){return Math.round(v.getResources().getDisplayMetrics().density*n);}
    private static int id(View v,String name){return v.getResources().getIdentifier(name,"id",v.getContext().getPackageName());}
    private static View find(View v,String name){return v.findViewById(id(v,name));}
    private static boolean rtl(View v){int i=v.getResources().getIdentifier("items_txt","string",v.getContext().getPackageName());return i!=0&&v.getResources().getString(i).matches(".*[\u0600-\u06ff].*");}
    private static String tr(View v,String ar,String en){return rtl(v)?ar:en;}
    private static Class<?> cls(String name)throws Exception{return Class.forName(name,false,Downloads65.class.getClassLoader());}
    private static Object f(Object o,String n)throws Exception{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field x=c.getDeclaredField(n);x.setAccessible(true);return x.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(n);}
    private static String str(Object o,String n){try{Object x=f(o,n);return x==null?"":(x instanceof Enum?((Enum<?>)x).name():String.valueOf(x));}catch(Throwable e){return "";}}
    private static long longNum(Object o,String n){try{return Long.parseLong(str(o,n));}catch(Exception e){return 0;}}
    private static int num(Object o,String n){try{return Integer.parseInt(str(o,n));}catch(Exception e){return 0;}}
    private static Class<?> boxed(Class<?> c){if(c==int.class)return Integer.class;if(c==boolean.class)return Boolean.class;if(c==float.class)return Float.class;if(c==long.class)return Long.class;return c;}
    private static boolean match(Class<?>[] t,Object[] a){if(t.length!=a.length)return false;for(int i=0;i<t.length;i++)if(a[i]==null?t[i].isPrimitive():!boxed(t[i]).isInstance(a[i]))return false;return true;}
    private static Object call(Object o,String n,Object... a)throws Exception{return invoke(o.getClass(),o,n,a);}
    private static Object stat(String c,String n,Object... a)throws Exception{return invoke(cls(c),null,n,a);}
    private static Object invoke(Class<?> type,Object o,String n,Object[] a)throws Exception{for(Class<?> c=type;c!=null;c=c.getSuperclass())for(Method m:c.getDeclaredMethods())if(m.getName().equals(n)&&match(m.getParameterTypes(),a)){m.setAccessible(true);return m.invoke(o,a);}throw new NoSuchMethodException(n);}
    private static Object make(String n,Object...a)throws Exception{for(Constructor<?> c:cls(n).getDeclaredConstructors())if(match(c.getParameterTypes(),a)){c.setAccessible(true);return c.newInstance(a);}throw new NoSuchMethodException(n);}
    private static void set(Object o,String n,int x)throws Exception{Field k=o.getClass().getDeclaredField(n);k.setAccessible(true);k.setInt(o,x);}
    private static Object staticValue(String c,String n)throws Exception{Field x=cls(c).getDeclaredField(n);x.setAccessible(true);return x.get(null);}
    private static Object suspended(Object o,String n,Object... args)throws Exception{
        final java.util.concurrent.atomic.AtomicReference<Object> response=new java.util.concurrent.atomic.AtomicReference<>();final CountDownLatch latch=new CountDownLatch(1);
        Class<?> ct=cls(P+"ud0");
        Object continuation=Proxy.newProxyInstance(ct.getClassLoader(),new Class[]{ct},(p,m,a)->{
            switch(m.getName()){
                case "a":return staticValue(P+"s21","r");
                case "i":response.set(a[0]);latch.countDown();return null;
                case "hashCode":return System.identityHashCode(p);
                case "equals":return p==a[0];
                case "toString":return "Downloads65Continuation";
                default:return null;
            }
        });
        Object[] full=Arrays.copyOf(args,args.length+1);full[args.length]=continuation;
        Object r=o instanceof Class?invoke((Class<?>)o,null,n,full):call(o,n,full);
        if(r==staticValue(P+"te0","r")){if(!latch.await(20,TimeUnit.SECONDS))throw new TimeoutException(n);r=response.get();}
        stat(P+"j96","i",r);return r;
    }
    private static Object dao(Context c)throws Exception{return call(c.getApplicationContext(),"h");}
    private static Object manager()throws Exception{return stat(P+"vy0","b");}
    private static List<?> list(Object x){return x instanceof List?(List<?>)x:Collections.emptyList();}
    private static Object item(Object row){try{return f(row,"cinemanaDownloadItem");}catch(Exception e){return row;}}
    private static boolean movie(Object row){return "1".equals(str(item(row),"kind"));}
    private static boolean custom(Object group){if(group==null)return false;try{for(Object x:list(f(group,"u")))if(!movie(x))return false;return true;}catch(Exception e){return false;}}
    private static boolean customDao(Object row)throws Exception{for(Object x:list(f(row,"b")))if(!movie(x))return false;return true;}
    private static boolean attached(View v){return v!=null&&v.isAttachedToWindow();}
    private static GradientDrawable rounded(int color,int radius){GradientDrawable d=new GradientDrawable();
        if(color==PANEL||color==0xff10222c)color=Appearance85.color(color,Appearance85.PANEL);
        else if(color==0xf2172b36)color=Theme87.withAlpha(Appearance85.color(color,Appearance85.PANEL),color);
        else if(color==0xff344a57)color=Appearance85.color(color,Appearance85.SELECTED);d.setColor(color);d.setCornerRadius(radius);return d;}
    private static TextView label(View v,String s,int sp,int color){TextView t=new TextView(v.getContext());t.setText(s);t.setTextSize(sp);t.setTextColor(color==FG?Appearance85.color(color,Appearance85.INK):color==SUB?Appearance85.color(color,Appearance85.MUTED):color);t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);return t;}

    // Binding exits, including recycled rows; native binding has already handled content and clicks.
    public static void bindItem(Object binding){try{
        ViewGroup root=(ViewGroup)f(binding,"v");Object model=f(binding,"S");
        if(root.getResources().getConfiguration().smallestScreenWidthDp<600)return;
        ItemRow r=(ItemRow)root.getTag(ROW);
        if(r==null){r=new ItemRow(root);root.setTag(ROW,r);final ItemRow state=r;root.addOnLayoutChangeListener((v,l,t,rr,b,ol,ot,or,ob)->state.update());}
        r.model=model;r.nativeEpisodeText=r.episode.getText();r.nativeEpisodeVisibility=r.episode.getVisibility();r.update();
        if(r.active){r.applyContent();DownloadArtwork65.bind(r.art,model);}
    }catch(Throwable e){log("item bind "+e.getClass().getSimpleName());}}
    private static ViewGroup.LayoutParams constraint(int w,int h,String... pairs)throws Exception{
        Object p=make("androidx.constraintlayout.widget.ConstraintLayout$a",w,h);
        for(int i=0;i<pairs.length;i+=2)set(p,pairs[i],Integer.parseInt(pairs[i+1]));
        return (ViewGroup.LayoutParams)p;
    }
    private static void constrain(View v,int w,int h,int start,int end,int top,int bottom,int ms,int mt)throws Exception{
        ViewGroup.MarginLayoutParams p=(ViewGroup.MarginLayoutParams)constraint(w,h);
        if(start>=0)set(p,start==0?"s":"r",start);
        if(end>=0)set(p,end==0?"u":"t",end);
        if(top>=0)set(p,top==0?"h":"i",top);
        if(bottom>=0)set(p,bottom==0?"k":"j",bottom);
        p.setMarginStart(ms);p.topMargin=mt;v.setLayoutParams(p);
    }
    private static class Row {
        final ViewGroup root; final int direction; final android.graphics.drawable.Drawable originalBackground; Integer nativeBottom; final IdentityHashMap<View,ViewGroup.LayoutParams> old=new IdentityHashMap<>();
        boolean active,failed;
        Row(ViewGroup r){root=r;direction=r.getLayoutDirection();originalBackground=r.getBackground();}
        void save(View... views){for(View v:views){if(v==null)throw new IllegalStateException("missing row view");old.put(v,v.getLayoutParams());}}
        void restore(){for(Map.Entry<View,ViewGroup.LayoutParams> e:old.entrySet())e.getKey().setLayoutParams(e.getValue());root.setLayoutDirection(direction);root.setBackground(originalBackground);if(nativeBottom!=null&&root.getLayoutParams() instanceof ViewGroup.MarginLayoutParams){ViewGroup.MarginLayoutParams p=(ViewGroup.MarginLayoutParams)root.getLayoutParams();p.bottomMargin=nativeBottom;root.setLayoutParams(p);}}
        void update(){boolean wanted=enabled(root);if(failed||wanted==active)return;active=wanted;try{if(wanted){root.setLayoutDirection(rtl(root)?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);root.setBackground(rounded(0xff10222c,dp(root,13)));if(root.getLayoutParams() instanceof ViewGroup.MarginLayoutParams){ViewGroup.MarginLayoutParams p=(ViewGroup.MarginLayoutParams)root.getLayoutParams();if(nativeBottom==null)nativeBottom=p.bottomMargin;p.bottomMargin=this instanceof ItemRow?dp(root,8):Math.max(nativeBottom,dp(root,8));root.setLayoutParams(p);}apply();}else restore();}catch(Throwable e){failed=true;active=false;try{restore();}catch(Throwable ignored){}log("row restore "+e.getClass().getSimpleName());}}
        void apply()throws Exception{}
    }
    private static final class ItemRow extends Row {
        final View poster,play,button,rating,guideline;final TextView title,episode,size;final Artwork art;
        final float nativeAspect; final int oldPlay,oldRating,oldSizeGravity,oldSizeAlignment,oldEpisodeDirection; final float oldTitle,oldEpisode,oldSize;
        Object model; CharSequence nativeEpisodeText=""; int nativeEpisodeVisibility=View.GONE;
        ItemRow(ViewGroup root)throws Exception{super(root);poster=find(root,"simpleDraweeView2");play=find(root,"imageView4");button=find(root,"download_button");rating=find(root,"download_rating_imdb");guideline=find(root,"guideline3");
            title=(TextView)find(root,"download_title");episode=(TextView)find(root,"download_season_and_episode");size=(TextView)find(root,"download_size");
            save(poster,button,title,episode,size,rating);nativeAspect=((Number)call(poster,"getAspectRatio")).floatValue();oldPlay=play.getVisibility();oldRating=rating.getVisibility();oldTitle=title.getTextSize();oldEpisode=episode.getTextSize();oldSize=size.getTextSize();oldSizeGravity=size.getGravity();oldSizeAlignment=size.getTextAlignment();oldEpisodeDirection=episode.getTextDirection();
            art=new Artwork(root.getContext());art.setOnClickListener(v->poster.performClick());
        }
        @Override void apply()throws Exception{
            int w=dp(root,192),h=dp(root,108),gap=dp(root,12);
            constrain(poster,w,h,0,-1,0,0,dp(root,12),dp(root,8));
            call(poster,"setAspectRatio",16f/9f);
            constrain(button,dp(root,42),dp(root,42),-1,0,0,0,0,0);
            constrain(title,0,-2,poster.getId(),button.getId(),0,-1,gap,dp(root,16));
            constrain(episode,0,-2,poster.getId(),button.getId(),title.getId(),-1,gap,dp(root,4));
            constrain(size,0,-2,poster.getId(),button.getId(),episode.getId(),-1,gap,dp(root,4));
            episode.setTextDirection(rtl(root)?View.TEXT_DIRECTION_RTL:View.TEXT_DIRECTION_LTR);size.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);size.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            // Root height is derived from the poster plus normal margins; no percentage guideline.
            title.setTextSize(17);title.setMaxLines(1);title.setEllipsize(TextUtils.TruncateAt.END);episode.setTextSize(13);size.setTextSize(13);
            if(art.getParent()==null)root.addView(art,constraint(w,h,"s","0","h","0","k","0"));
            constrain(art,w,h,0,-1,0,0,dp(root,12),dp(root,8));
            art.setElevation(dp(root,14));art.setVisibility(View.VISIBLE);applyContent();DownloadArtwork65.bind(art,model);
        }
        void applyContent(){play.setVisibility(View.INVISIBLE);rating.setVisibility(View.GONE);art.setContentDescription(tr(root,"\u062a\u0634\u063a\u064a\u0644 ","Play ")+str(model,"title"));
            String q=str(model,"qualityName"), base=num(model,"sizeMB")+" MB";
            boolean inside=false;for(android.view.ViewParent p=root.getParent();p instanceof View;p=p.getParent()){if(Boolean.TRUE.equals(((View)p).getTag(INSIDE))){inside=true;break;}}
            if(inside&&"2".equals(str(model,"kind"))){title.setText(tr(root,"\u0627\u0644\u062d\u0644\u0642\u0629 ","Episode ")+str(model,"episodeNumber"));}else title.setText(str(model,"title"));
            if(!q.isEmpty())size.setText(base+"  •  "+q);
            String prefix="";
            if("2".equals(str(model,"kind"))){
                try{prefix=String.valueOf(call(model,"a")).replace(" ","");}catch(Exception ignored){}
            }
            DownloadDuration67.bind(episode,prefix,str(model,"id"),str(model,"path"),num(model,"sizeMB"));
        }
        @Override void restore(){super.restore();try{call(poster,"setAspectRatio",nativeAspect);}catch(Exception ignored){}play.setVisibility(oldPlay);rating.setVisibility(oldRating);title.setTextSize(0,oldTitle);episode.setTextSize(0,oldEpisode);size.setTextSize(0,oldSize);size.setGravity(oldSizeGravity);size.setTextAlignment(oldSizeAlignment);episode.setTextDirection(oldEpisodeDirection);DownloadDuration67.clear(episode);episode.setText(nativeEpisodeText);episode.setVisibility(nativeEpisodeVisibility);art.setVisibility(View.GONE);art.picture=null;art.key="";}
    }
    static final class Artwork extends View {
        Bitmap picture;String key="";final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        Artwork(Context c){super(c);setFocusable(true);}
        void setPicture(Bitmap b){picture=b;invalidate();}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();if(w==0||h==0)return;
            if(picture!=null){Path clip=new Path();clip.addRoundRect(new RectF(0,0,w,h),dp(this,10),dp(this,10),Path.Direction.CW);int save=c.save();c.clipPath(clip);float scale=Math.max(w/picture.getWidth(),h/picture.getHeight()),bw=picture.getWidth()*scale,bh=picture.getHeight()*scale;p.setColor(0xffffffff);c.drawBitmap(picture,null,new RectF((w-bw)/2,(h-bh)/2,(w+bw)/2,(h+bh)/2),p);c.restoreToCount(save);}
            float x=w/2,y=h/2,r=dp(this,12);p.setColor(0xfff4f7fa);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(this,2));p.setStrokeJoin(Paint.Join.ROUND);Path triangle=new Path();triangle.moveTo(x-r*.55f,y-r*.8f);triangle.lineTo(x+r*.8f,y);triangle.lineTo(x-r*.55f,y+r*.8f);triangle.close();c.drawPath(triangle,p);p.setStyle(Paint.Style.FILL);
        }
    }

    public static void bindGroup(Object binding){try{
        ViewGroup root=(ViewGroup)f(binding,"v");if(root.getResources().getConfiguration().smallestScreenWidthDp<600)return;
        GroupRow r=(GroupRow)root.getTag(ROW);if(r==null){r=new GroupRow(root,binding);root.setTag(ROW,r);final GroupRow state=r;root.addOnLayoutChangeListener((v,l,t,rr,b,ol,ot,or,ob)->state.update());}
        Object group=f(binding,"S");if(group!=r.group){r.group=group;r.repairAttempts=0;r.artRetry=false;r.metadataRetry=false;}r.update();if(r.active)r.content();
        if(attached(root)){r.scheduleRepair();}
    }catch(Throwable e){log("collection bind "+e.getClass().getSimpleName());}}
    private static final class GroupRow extends Row {
        final View art,images,empty,menu;final TextView title,count,size;final View folder;Object group;boolean observingTiles,repairPosted,artRetry,metadataRetry;int repairAttempts;
        GroupRow(ViewGroup root,Object binding)throws Exception{super(root);art=find(root,"cardView");images=find(root,"collection_images_recycler");empty=(View)f(binding,"W");menu=find(root,"imageView10");title=(TextView)find(root,"collection_title");count=(TextView)find(root,"collection_count");size=(TextView)find(root,"collection_size");save(art,images,empty,menu,title,count,size);folder=new Glyph(root.getContext(),4);
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
                public void onViewAttachedToWindow(View v){repairAttempts=0;artRetry=false;metadataRetry=false;scheduleRepair();}
                public void onViewDetachedFromWindow(View v){}
            });
        }
        @Override void apply()throws Exception{
            int square=dp(root,104),gap=dp(root,12);
            constrain(art,square,square,0,-1,0,0,gap,dp(root,6));
            call(art,"setAspectRatio",1f);
            for(View v:new View[]{images,empty}){ViewGroup.LayoutParams p=v.getLayoutParams();ViewGroup.LayoutParams next=new android.widget.FrameLayout.LayoutParams(p.width,square);v.setLayoutParams(next);}
            constrain(menu,dp(root,42),dp(root,42),-1,0,0,0,0,0);
            constrain(title,0,-2,art.getId(),menu.getId(),0,-1,gap,dp(root,23));
            constrain(count,-2,-2,art.getId(),-1,title.getId(),-1,gap,dp(root,5));
            constrain(size,-2,-2,count.getId(),menu.getId(),title.getId(),-1,dp(root,8),dp(root,5));
            if(folder.getParent()==null){root.addView(folder,constraint(square,square));constrain(folder,square,square,0,-1,0,0,gap,dp(root,6));folder.setElevation(dp(root,15));folder.setClickable(false);}
            if(images instanceof ViewGroup&&!observingTiles){observingTiles=true;ViewGroup tiles=(ViewGroup)images;tiles.addOnLayoutChangeListener((v,l,t,rr,b,ol,ot,or,ob)->resizeTiles(tiles));}
            content();
        }
        void resizeTiles(ViewGroup tiles){if(!active)return;int n;try{n=list(f(group,"u")).size();}catch(Exception e){return;}
            boolean one=true;String first="";try{for(Object x:list(f(group,"u"))){String name=str(x,"title");if(first.isEmpty())first=name;else if(!first.equals(name))one=false;}}catch(Exception ignored){}
            int h=dp(root,one?104:52);
            for(int i=0;i<tiles.getChildCount();i++){View child=tiles.getChildAt(i);ViewGroup.LayoutParams lp=child.getLayoutParams();if(lp!=null&&lp.height!=h){lp.height=h;child.setLayoutParams(lp);}}
        }
        void content(){
            if(group==null)return;
            int n=groupCount();if(n<0)return;boolean none=n==0;
            folder.setVisibility(none?View.VISIBLE:View.GONE);
            empty.setVisibility(View.INVISIBLE);
            images.setVisibility(none?View.GONE:View.VISIBLE);
            if(n>0){
                // Native bind normally populates these. Recover a partially restored binding only.
                try{
                    if(TextUtils.isEmpty(count.getText()))count.setText(root.getResources().getQuantityString(0x7f100009,n,n));
                    if(TextUtils.isEmpty(size.getText()))size.setText(String.valueOf(call(group,"a")));
                }catch(Throwable e){ui67c("group metadata "+e.getClass().getSimpleName());}
            }
            if(images instanceof ViewGroup)images.post(()->resizeTiles((ViewGroup)images));
        }
        int groupCount(){try{return list(f(group,"u")).size();}catch(Throwable e){return -1;}}
        String diagnostic(){return "row="+identity(root)+" bounds="+dimensions(root)+" art="+dimensions(art)+" modelCount="+groupCount()+" tiles="+adapterCount(images)+" imagesVis="+images.getVisibility()+" countText="+!TextUtils.isEmpty(count.getText())+" sizeText="+!TextUtils.isEmpty(size.getText())+" active="+active+" failed="+failed;}
        boolean needsGeometry(){
            int square=dp(root,104);return !sizeIs(art,square,square)||(images.getLayoutParams()==null||images.getLayoutParams().height!=square)
                ||(art.getWidth()>0&&Math.abs(art.getWidth()-square)>2)||(art.getHeight()>0&&Math.abs(art.getHeight()-square)>2);
        }
        void scheduleRepair(){
            if(repairPosted||!active||!attached(root)||!enabled(root))return;
            repairPosted=true;root.post(()->{repairPosted=false;repairVisible();});
        }
        void repairVisible(){
            if(!active||!enabled(root)||!attached(root)||!root.isShown()||group==null)return;
            try{
                if(needsGeometry()&&repairAttempts<2){repairAttempts++;ui67c("group geometry repair "+diagnostic());apply();root.requestLayout();}
                int n=groupCount();
                if(n>0&&!metadataRetry&&(images.getVisibility()!=View.VISIBLE||TextUtils.isEmpty(count.getText())||TextUtils.isEmpty(size.getText()))){metadataRetry=true;ui67c("group content recover "+diagnostic());content();}
                // Native fo3.a submits the group's artwork items after an adapter is installed.
                // Do not replace the adapter or blindly notify on every frame.
                if(n>0&&adapterCount(images)==0&&!artRetry){
                    artRetry=true;ui67c("group tiles recover "+diagnostic());
                    stat(P+"fo3","a",images,list(f(group,"u")),Integer.valueOf(4),null);
                    images.post(()->{if(images instanceof ViewGroup)resizeTiles((ViewGroup)images);});
                }
            }catch(Throwable e){ui67c("group repair "+e.getClass().getSimpleName());}
        }
        @Override void restore(){super.restore();folder.setVisibility(View.GONE);try{empty.setVisibility(list(f(group,"u")).isEmpty()?View.VISIBLE:View.GONE);}catch(Exception ignored){}}
    }

    // Native tab handler selects pager; when returning from a collection, restore the actual page.
    public static void page(Object fragment){try{View view=(View)call(fragment,"getView");if(view!=null)pageView(fragment,view);}catch(Throwable e){log("page lifecycle "+e.getClass().getSimpleName());}}
    private static void pageView(Object fragment,View view){view.post(()->{try{
        if(!(view instanceof ViewGroup))return;
        if(!attached(view)){view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(View v){v.removeOnAttachStateChangeListener(this);pageView(fragment,v);}
            public void onViewDetachedFromWindow(View v){}
        });return;}
        if(view.getTag(PAGE) instanceof Nav){((Nav)view.getTag(PAGE)).reconcile();return;}
        View pager=find(view,"downloads_viewpager"),tabs=find(view,"tabLayout"),create=find(view,"create_collection_button");
        if(pager==null||tabs==null||create==null)return;
        Object activity=call(fragment,"getActivity");Integer requested=RETURN.remove(activity);
        int selected=requested==null?((Number)call(pager,"getCurrentItem")).intValue():requested;
        if(enabled(view)){
            Nav nav=new Nav(fragment,(ViewGroup)view,pager,tabs,create);view.setTag(PAGE,nav);nav.select(Math.min(selected,2));log("Stage67 page tab="+selected+" landscape");
        }else if(requested!=null){selectNative(pager,tabs,Math.min(requested,1));}
        else selectNative(pager,tabs,selected);
    }catch(Throwable e){log("page "+e.getClass().getSimpleName());}});}
    private static void selectNative(View pager,View tabs,int n)throws Exception{
        n=Math.max(0,Math.min(n,1));Object tab=call(tabs,"g",n);
        // APK 5.3.3: c(int,boolean) is the actual non-animated setter.
        // Correct the physical snap first if restored state reports a stale logical page.
        int actual=snappedPage(pager);
        if(actual>=0&&actual!=n&&((Number)call(pager,"getCurrentItem")).intValue()==n)call(pager,"e");
        if(((Number)call(pager,"getCurrentItem")).intValue()!=n)call(pager,"c",n,false);
        if(((Number)call(tabs,"getSelectedTabPosition")).intValue()!=n)call(tabs,"j",tab,true);
    }
    private static int snappedPage(View pager){
        try{
            if(((Number)call(pager,"getScrollState")).intValue()!=0)return -1;
            Object lm=f(pager,"x"),snap=f(pager,"B");Object displayed=call(snap,"d",lm);
            return displayed instanceof View?((Number)call(lm,"Z",displayed)).intValue():-1;
        }catch(Throwable ignored){return -1;}
    }
    private static boolean wrongPage(View pager,int n)throws Exception{
        int physical=snappedPage(pager);
        return ((Number)call(pager,"getCurrentItem")).intValue()!=n||(physical>=0&&physical!=n);
    }
    private static ViewGroup.MarginLayoutParams overlayParams(ViewGroup host,int w,int h,int gravity,int bottom)throws Exception{
        ViewGroup.MarginLayoutParams p;
        if(host.getClass().getName().endsWith("CoordinatorLayout")){p=(ViewGroup.MarginLayoutParams)make("androidx.coordinatorlayout.widget.CoordinatorLayout$f",w,h);set(p,"c",gravity);}
        else if(host instanceof FrameLayout){p=new FrameLayout.LayoutParams(w,h,gravity);}
        else {p=(ViewGroup.MarginLayoutParams)constraint(w,h);if((gravity&Gravity.BOTTOM)==Gravity.BOTTOM)set(p,"k",0);else set(p,"h",0);if((gravity&Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK)==Gravity.START)set(p,"s",0);else set(p,"u",0);}
        p.setMarginStart(dp(host,8));p.setMarginEnd(dp(host,8));p.bottomMargin=bottom;return p;
    }
    private static LinearLayout capsule(ViewGroup root,java.util.function.IntConsumer click)throws Exception{
        LinearLayout l=new LinearLayout(root.getContext());l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(root,5),dp(root,5),dp(root,5),dp(root,5));
        GradientDrawable bg=rounded(0xf2172b36,dp(root,30));bg.setStroke(dp(root,1),Appearance85.color(0xff2b414d,Appearance85.LINE));l.setBackground(bg);l.setElevation(dp(root,9));
        for(int i=0;i<3;i++){final int n=i;Glyph g=new Glyph(root.getContext(),i);g.setContentDescription(i==0?tr(root,"\u0627\u0644\u0639\u0646\u0627\u0635\u0631","Items"):i==1?tr(root,"\u0627\u0644\u0645\u062c\u0645\u0648\u0639\u0627\u062a","Collections"):tr(root,"\u0637\u0627\u0628\u0648\u0631 \u0627\u0644\u062a\u0646\u0632\u064a\u0644","Download queue"));g.setOnClickListener(v->click.accept(n));l.addView(g,new LinearLayout.LayoutParams(dp(root,44),dp(root,44)));}
        root.addView(l,overlayParams(root,dp(root,54),dp(root,142),Gravity.START|Gravity.TOP,0));
        l.setElevation(dp(root,24));
        final ViewTreeObserver.OnPreDrawListener position=()->{
            if(l.getVisibility()!=View.VISIBLE||l.getHeight()==0)return true;
            Rect visible=new Rect();root.getWindowVisibleDisplayFrame(visible);
            int[] xy=new int[2];root.getLocationOnScreen(xy);
            int[] at=new int[2];l.getLocationOnScreen(at);
            int bottom=Math.min(visible.bottom,xy[1]+root.getHeight());
            if(android.os.Build.VERSION.SDK_INT>=23){WindowInsets insets=root.getRootWindowInsets();if(insets!=null){View decor=root.getRootView();int[] origin=new int[2];decor.getLocationOnScreen(origin);bottom=Math.min(bottom,origin[1]+decor.getHeight()-insets.getStableInsetBottom());}}
            // The window can be taller than an ancestor's actual visible bounds.
            Rect clipped=new Rect();android.graphics.Point offset=new android.graphics.Point();
            if(root.getGlobalVisibleRect(clipped,offset))bottom=Math.min(bottom,clipped.bottom+xy[1]-offset.y);
            bottom-=dp(root,12);
            int top=Math.max(visible.top,xy[1]);
            float y=l.getTranslationY()+Math.max(top,bottom-l.getHeight())-at[1];
            if(Math.abs(y-l.getTranslationY())>1){l.setTranslationY(y);log("Stage67 capsule y="+Math.round(y)+" bottom="+bottom+" height="+l.getHeight());}
            return true;
        };
        l.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){root.getViewTreeObserver().addOnPreDrawListener(position);}public void onViewDetachedFromWindow(View v){if(root.getViewTreeObserver().isAlive())root.getViewTreeObserver().removeOnPreDrawListener(position);}});
        if(attached(l))root.getViewTreeObserver().addOnPreDrawListener(position);
        return l;
    }
    private static void highlight(LinearLayout capsule,int selected){for(int i=0;i<3;i++){View g=capsule.getChildAt(i);g.setSelected(i==selected);g.setBackground(i==selected?rounded(0xff344a57,dp(g,24)):null);g.invalidate();}}
    private static final class Nav {
        final Object fragment;final ViewGroup root;final View pager,tabs,create,toolbar;final int toolbarHeight;final LinearLayout capsule;final ListView queue;final QueueAdapter adapter;int current=-1,lastSettled=-1;boolean active=true;long lastRepair,lastCheck;int repairs;
        final Runnable refresh=new Runnable(){public void run(){if(!attached(root)||!active||current!=2)return;adapter.refresh();MAIN.postDelayed(this,1000);}};
        Nav(Object f,ViewGroup r,View p,View t,View c)throws Exception{fragment=f;root=r;pager=p;tabs=t;create=c;toolbar=find(root,"toolBar");toolbarHeight=toolbar==null?0:toolbar.getLayoutParams().height;root.setLayoutDirection(rtl(root)?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
            queue=new ListView(root.getContext());queue.setBackgroundColor(0);queue.setTag(CLEARANCE,Boolean.TRUE);queue.setClipToPadding(false);queue.setPadding(dp(root,12),dp(root,8),dp(root,12),dp(root,174));queue.setDivider(null);adapter=new QueueAdapter(root);queue.setAdapter(adapter);
            ViewGroup.MarginLayoutParams lp=overlayParams(root,-1,-1,Gravity.TOP|Gravity.START,0);lp.topMargin=0;lp.setMarginStart(0);lp.setMarginEnd(0);root.addView(queue,lp);queue.setVisibility(View.GONE);
            capsule=capsule(root,n->select(n));tabs.setVisibility(View.INVISIBLE);call(pager,"setUserInputEnabled",false);
            final ViewTreeObserver.OnPreDrawListener sync=()->{reconcile();return true;};
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){root.getViewTreeObserver().addOnPreDrawListener(sync);if(current==2&&active){MAIN.removeCallbacks(refresh);MAIN.post(refresh);}} public void onViewDetachedFromWindow(View v){MAIN.removeCallbacks(refresh);if(root.getViewTreeObserver().isAlive())root.getViewTreeObserver().removeOnPreDrawListener(sync);}});
            if(attached(root))root.getViewTreeObserver().addOnPreDrawListener(sync);
            root.addOnLayoutChangeListener((v,l,tt,rr,b,ol,ot,or,ob)->{if(enabled(root)!=active){active=enabled(root);try{call(pager,"setUserInputEnabled",!active);}catch(Exception ignored){}capsule.setVisibility(active?View.VISIBLE:View.GONE);tabs.setVisibility(active?View.INVISIBLE:View.VISIBLE);select(current==2&&!active?0:current);}});
        }
        void reconcile(){
            if(!active||!root.isShown()||current<0)return;
            long check=android.os.SystemClock.uptimeMillis();if(check-lastCheck<150)return;lastCheck=check;
            try{
                if(!Boolean.TRUE.equals(call(fragment,"isResumed")))return;
                Object activity=call(fragment,"getActivity");
                Integer requested=activity==null?null:RETURN.remove(activity);
                if(requested!=null){log("Stage67 return tab="+requested);select(requested);return;}
                if(capsule.getVisibility()!=View.VISIBLE)capsule.setVisibility(View.VISIBLE);
                if(current<2&&(wrongPage(pager,current)||
                    ((Number)call(tabs,"getSelectedTabPosition")).intValue()!=current)){
                    long now=android.os.SystemClock.uptimeMillis();
                    if(repairs<8&&now-lastRepair>=100){lastRepair=now;repairs++;ui67c("pager reconcile attempt="+repairs+" wanted="+current+" physical="+snappedPage(pager));applySelection();root.postDelayed(()->root.invalidate(),180);}
                }else {repairs=0;if(lastSettled!=current){lastSettled=current;ui67c("selection settled="+current+" pager="+call(pager,"getCurrentItem")+" physical="+snappedPage(pager)+" tab="+call(tabs,"getSelectedTabPosition"));}}
            }catch(Throwable e){if(repairs++==0)log("Stage67 reconcile "+e.getClass().getSimpleName());}
        }
        void select(int n){ui67c("select request="+n+" old="+current+" root="+identity(root));lastSettled=-1;current=Math.max(0,Math.min(n,active?2:1));repairs=0;lastRepair=0;lastCheck=0;applySelection();if(active)root.postDelayed(()->{reconcile();root.invalidate();},150);}
        void applySelection(){int n=current;try{MAIN.removeCallbacks(refresh);
            if(active){capsule.setVisibility(View.VISIBLE);tabs.setVisibility(View.INVISIBLE);}
            highlight(capsule,n);
            if(toolbar!=null){ViewGroup.LayoutParams bar=toolbar.getLayoutParams();int height=active?(n==1?dp(root,40):0):toolbarHeight;if(bar.height!=height){bar.height=height;toolbar.setLayoutParams(bar);}}
            if(n<2){queue.setVisibility(View.GONE);pager.setVisibility(View.VISIBLE);selectNative(pager,tabs,n);create.animate().cancel();create.setVisibility(n==1?View.VISIBLE:View.INVISIBLE);create.setAlpha(n==1?1f:0f);}
            else{pager.setVisibility(View.INVISIBLE);create.setVisibility(View.INVISIBLE);queue.setVisibility(View.VISIBLE);adapter.refresh();MAIN.postDelayed(refresh,1000);}
            ui67c("selection wanted="+n+" pager="+call(pager,"getCurrentItem")+" physical="+snappedPage(pager)+" tab="+call(tabs,"getSelectedTabPosition")+" root="+identity(root));
        }catch(Throwable e){log("Stage67 tab "+n+" "+e.getClass().getSimpleName()+" "+e.getMessage());
            // Do not discard the only way out of this tab on a transient native restore.
            if(active){capsule.setVisibility(View.VISIBLE);tabs.setVisibility(View.INVISIBLE);}}
        }
    }
    static final class Glyph extends View {
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final int type;
        Glyph(Context c,int t){super(c);type=t;setFocusable(t<3);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float x=getWidth()/2f,y=getHeight()/2f;float r=dp(this,10);p.setColor(isSelected()?Appearance85.color(FG,Appearance85.INK):Appearance85.color(SUB,Appearance85.MUTED));p.setStrokeWidth(dp(this,2));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
            if(type==0){c.drawRoundRect(x-r,y-r*.7f,x+r,y+r*.7f,r*.2f,r*.2f,p);Path a=new Path();a.moveTo(x-r*.2f,y-r*.37f);a.lineTo(x+r*.4f,y);a.lineTo(x-r*.2f,y+r*.37f);a.close();c.drawPath(a,p);}
            else if(type==2){c.drawLine(x,y-r,x,y+r*.35f,p);c.drawLine(x-r*.55f,y-r*.18f,x,y+r*.35f,p);c.drawLine(x+r*.55f,y-r*.18f,x,y+r*.35f,p);c.drawLine(x-r,y+r*.9f,x+r,y+r*.9f,p);}
            else{Path a=new Path();a.moveTo(x-r,y+r*.75f);a.lineTo(x-r,y-r*.75f);a.lineTo(x-r*.2f,y-r*.75f);a.lineTo(x+r*.1f,y-r*.35f);a.lineTo(x+r,y-r*.35f);a.lineTo(x+r,y+r*.75f);a.close();c.drawPath(a,p);}
        }
    }
    // Native recyclers stay native. Only the group span and scroll-end clearance are changed.
    public static void listPage(Object fragment){try{View root=(View)call(fragment,"getView");if(root!=null)listView(fragment,root);}catch(Throwable e){log("list lifecycle "+e.getClass().getSimpleName());}}
    private static final class ListLayout {
        final View root,r;final boolean groups;final int bottom,originalTop;int originalSpans=2;Object manager;
        String lastReport="";long lastCheck;boolean posted;
        final ViewTreeObserver.OnPreDrawListener preDraw=()->{try{check(false);}catch(Throwable e){ui67c("list draw "+e.getClass().getSimpleName());}return true;};
        ListLayout(View root,View recycler,boolean groups){
            this.root=root;r=recycler;this.groups=groups;bottom=r.getPaddingBottom();originalTop=r.getPaddingTop();
            r.setTag(CLEARANCE,Boolean.TRUE);
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
                public void onViewAttachedToWindow(View v){
                    lastReport="";lastCheck=0;root.getViewTreeObserver().addOnPreDrawListener(preDraw);
                    ui67c("list attach "+identity(root)+" groups="+groups);apply();
                }
                public void onViewDetachedFromWindow(View v){
                    if(root.getViewTreeObserver().isAlive())root.getViewTreeObserver().removeOnPreDrawListener(preDraw);
                    ui67c("list detach "+identity(root)+" groups="+groups);
                }
            });
            if(attached(root))root.getViewTreeObserver().addOnPreDrawListener(preDraw);
            root.addOnLayoutChangeListener((v,l,t,rr,b,ol,ot,or,ob)->schedule());
            apply();
            ui67c("list install "+identity(root)+" groups="+groups+" attached="+attached(root));
        }
        void schedule(){if(posted)return;posted=true;root.post(()->{posted=false;apply();});}
        void apply(){
            try{
                boolean wanted=enabled(root);int pad=wanted?Math.max(bottom,dp(root,174)):bottom;
                int top=wanted?dp(root,groups?8:16):originalTop;
                if(Boolean.TRUE.equals(root.getTag(INSIDE))&&wanted)top=Math.max(top,r.getPaddingTop());
                // APK 5.3.3 RecyclerView.X() is isComputingLayout (W > 0).
                if(Boolean.TRUE.equals(call(r,"X"))){schedule();return;}
                if(r.getPaddingBottom()!=pad||r.getPaddingTop()!=top)r.setPadding(r.getPaddingLeft(),top,r.getPaddingRight(),pad);
                if(r instanceof ViewGroup&&((ViewGroup)r).getClipToPadding())((ViewGroup)r).setClipToPadding(false);
                if(groups){
                    Object lm=call(r,"getLayoutManager");
                    if(lm==null)return;
                    int spans=num(lm,"X");
                    if(lm!=manager){manager=lm;if(spans>1)originalSpans=spans;ui67c("list manager "+identity(root)+" lm="+identity(lm)+" spans="+spans);}
                    int target=wanted?1:originalSpans;
                    if(spans>0&&spans!=target){call(lm,"P1",target);ui67c("list spans "+identity(root)+" "+spans+"->"+target);}
                }
            }catch(Throwable e){ui67c("list apply "+e.getClass().getSimpleName());}
        }
        void check(boolean force){
            if(!attached(root)||!root.isShown())return;
            long now=android.os.SystemClock.uptimeMillis();if(!force&&now-lastCheck<180)return;lastCheck=now;
            apply();
            if(!(r instanceof ViewGroup)||!enabled(root))return;
            ViewGroup rows=(ViewGroup)r;String first="";
            for(int i=0;i<rows.getChildCount();i++){
                View child=rows.getChildAt(i);Object tag=child.getTag(ROW);
                if(groups&&tag instanceof GroupRow){
                    GroupRow row=(GroupRow)tag;if(first.isEmpty())first=row.diagnostic();
                    boolean geometry=row.needsGeometry();if(!geometry)row.repairAttempts=0;
                    int tiles=adapterCount(row.images);if(tiles>0)row.artRetry=false;
                    boolean metadataMissing=row.images.getVisibility()!=View.VISIBLE||TextUtils.isEmpty(row.count.getText());
                    if(!metadataMissing)row.metadataRetry=false;
                    if(row.active&&((row.repairAttempts<2&&geometry)||row.groupCount()>0&&((!row.artRetry&&tiles==0)||(!row.metadataRetry&&metadataMissing))))row.scheduleRepair();
                }
            }
            String report="list "+identity(root)+" groups="+groups+" inside="+Boolean.TRUE.equals(root.getTag(INSIDE))+" adapter="+adapterCount(r)+" spans="+(manager==null?-1:num(manager,"X"))+" children="+rows.getChildCount()+" bounds="+dimensions(r)+" "+first;
            if(!report.equals(lastReport)){lastReport=report;ui67c(report);}
        }
    }
    private static void listView(Object fragment,View root){
        // onViewCreated may run while the ViewPager2 child is detached. Install once
        // immediately, and re-read the real manager on every attach/visible layout.
        try{
            View recycler=find(root,"collections_recycler");boolean groups=recycler!=null;
            if(recycler==null)recycler=find(root,"downloads_recycler");if(recycler==null)return;
            final View r=recycler;
            Object installed=root.getTag(LIST);
            if(installed instanceof ListLayout)((ListLayout)installed).apply();
            else root.setTag(LIST,new ListLayout(root,r,groups));
            if(groups)return;
            root.post(()->finishItemList(fragment,root,r));
        }catch(Throwable e){ui67c("list install "+e.getClass().getSimpleName());}
    }
    private static void finishItemList(Object fragment,View root,View r){try{
        if(!attached(root)){
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
                public void onViewAttachedToWindow(View v){v.removeOnAttachStateChangeListener(this);v.post(()->finishItemList(fragment,v,r));}
                public void onViewDetachedFromWindow(View v){}
            });return;
        }
        if(!enabled(root)||!(root instanceof ViewGroup)||root.getTag(PAGE)!=null)return;
        Object vm=call(fragment,"c2");Object g=f(vm,"g");if(g==null)return;root.setTag(INSIDE,Boolean.TRUE);
        ViewGroup host=(ViewGroup)root;
        LinearLayout nav=capsule(host,n->{try{Object activity=call(fragment,"getActivity");RETURN.put(activity,n);ui67c("inside collection destination="+n+" root="+identity(root));if(!Boolean.TRUE.equals(call(navController(fragment),"l")))RETURN.remove(activity);}catch(Throwable e){log("collection back "+e.getClass().getSimpleName());}});
        highlight(nav,1);root.setTag(PAGE,nav);root.addOnLayoutChangeListener((v,l,t,rr,b,ol,ot,or,ob)->nav.setVisibility(enabled(root)?View.VISIBLE:View.GONE));
        if(custom(g)){
            TextView add=label(root,tr(root,"+ \u0625\u0636\u0627\u0641\u0629 \u0645\u0644\u0641\u0627\u062a","+ Add files"),15,FG);add.setGravity(Gravity.CENTER);add.setBackground(rounded(PANEL,dp(root,12)));add.setOnClickListener(v->addFiles(root,g));
            host.addView(add,overlayParams(host,dp(root,126),dp(root,40),Gravity.END|Gravity.TOP,0));
            final int before=r.getPaddingTop();r.setPadding(r.getPaddingLeft(),Math.max(before,dp(root,48)),r.getPaddingRight(),r.getPaddingBottom());root.addOnLayoutChangeListener((v,l,t,rr,b,ol,ot,or,ob)->{boolean on=enabled(root);add.setVisibility(on?View.VISIBLE:View.GONE);int top=on?Math.max(before,dp(root,48)):before;if(r.getPaddingTop()!=top)r.setPadding(r.getPaddingLeft(),top,r.getPaddingRight(),r.getPaddingBottom());});
        }
    }catch(Throwable e){log("list page "+e.getClass().getSimpleName());}}
    private static Object navController(Object fragment)throws Exception{return stat("androidx.navigation.fragment.NavHostFragment","X1",fragment);}
    // Called before the original empty-collection guard. Nonempty collections keep the native route.
    public static boolean openGroup(Object fragment,Object group){
        try{View v=(View)call(fragment,"getView");if(v==null||group==null)return false;Object activity=call(fragment,"getActivity");boolean empty=list(f(group,"u")).isEmpty();if(activity!=null&&(!empty||enabled(v)))RETURN.put(activity,1);
            if(!enabled(v)||!empty)return false;
            Bundle b=new Bundle();b.putParcelable("COLLECTION_ARG",(Parcelable)group);call(navController(fragment),"i",7102,b,null,null);log("opened empty custom group");return true;
        }catch(Throwable e){log("empty group "+e.getClass().getSimpleName());return false;}
    }
    private static void addFiles(View root,Object group){int target=num(group,"r");if(target<=0)return;Context context=root.getContext();IO.execute(()->{try{
        Object d=dao(context);List<Object> movies=new ArrayList<>();for(Object row:list(call(d,"j"))){Object m=item(row);if(movie(m)&&num(m,"collectionID")!=target)movies.add(m);}
        // Only completed native files are offered; no partially downloaded or series rows.
        Set<String> complete=new HashSet<>();for(Object r:list(suspended(manager(),"f")))if("COMPLETED".equals(str(r,"z")))complete.add(str(r,"s"));
        movies.removeIf(m->!complete.contains(str(m,"id")));
        MAIN.post(()->{if(!attached(root))return;if(movies.isEmpty()){Toast.makeText(context,tr(root,"\u0644\u0627 \u062a\u0648\u062c\u062f \u0623\u0641\u0644\u0627\u0645 \u0645\u062a\u0627\u062d\u0629","No available movies"),Toast.LENGTH_SHORT).show();return;}
            String[] names=new String[movies.size()];boolean[] selected=new boolean[movies.size()];for(int i=0;i<names.length;i++)names[i]=str(movies.get(i),"title");
            new AlertDialog.Builder(context).setTitle(tr(root,"\u0625\u0636\u0627\u0641\u0629 \u0645\u0644\u0641\u0627\u062a","Add files")).setMultiChoiceItems(names,selected,(dialog,i,on)->selected[i]=on).setNegativeButton(android.R.string.cancel,null).setPositiveButton(tr(root,"\u0625\u0636\u0627\u0641\u0629 \u0627\u0644\u0645\u062d\u062f\u062f","Add selected"),(dialog,i)->{List<String> ids=new ArrayList<>();for(int k=0;k<selected.length;k++)if(selected[k])ids.add(str(movies.get(k),"id"));move(root,ids,target);}).show();
        });
    }catch(Throwable e){log("load movies "+e.getClass().getSimpleName());failure(root);}});}
    private static void failure(View root){MAIN.post(()->{if(attached(root))Toast.makeText(root.getContext(),tr(root,"\u062a\u0639\u0630\u0631 \u062a\u0646\u0641\u064a\u0630 \u0627\u0644\u0639\u0645\u0644\u064a\u0629","Could not complete action"),Toast.LENGTH_SHORT).show();});}
    private static void move(View root,List<String> ids,int target){Context c=root.getContext();IO.execute(()->{try{
        Object d=dao(c);if(target!=0){boolean found=false;for(Object g:list(call(d,"J"))){Object collection=f(g,"a");if(num(collection,"r")==target&&customDao(g)){found=true;break;}}if(!found)throw new IllegalStateException("group missing");}
        Set<String> wanted=new HashSet<>(ids);Set<String> complete=new HashSet<>();for(Object r:list(suspended(manager(),"f")))if("COMPLETED".equals(str(r,"z")))complete.add(str(r,"s"));int done=0;
        for(Object row:list(call(d,"j"))){Object m=item(row);if(!movie(m)||!wanted.contains(str(m,"id"))||!complete.contains(str(m,"id")))continue; // re-read current model, never use a stale bind
            set(m,"collectionID",target);suspended(d,"r",m);done++;
        }
        if(done==0)throw new IllegalStateException("no completed movies");final int count=done;log("collection membership updated count="+count);
        MAIN.post(()->{if(attached(root))Toast.makeText(c,tr(root,"\u062a\u0645 \u0627\u0644\u062d\u0641\u0638","Saved"),Toast.LENGTH_SHORT).show();});
    }catch(Throwable e){log("membership "+e.getClass().getSimpleName());failure(root);}});}
    public static boolean movieMenu(Object fragment,Object record,View anchor,View poster){try{
        if(!enabled(poster)||!attached(anchor))return false;
        if(!movie(record)){
            boolean inside=num(record,"collectionID")!=0;
            ArrayList<String> names=new ArrayList<>();ArrayList<Runnable> actions=new ArrayList<>();
            names.add(tr(anchor,"حذف التنزيل","Delete download"));actions.add(()->nativeAction(anchor,"vw0",fragment,record));
            names.add(inside?tr(anchor,"إزالة من المجموعة","Remove from collection"):tr(anchor,"إضافة إلى مجموعة","Add to collection"));actions.add(()->nativeAction(anchor,inside?"ww0":"tw0",fragment,record));
            if("com.shabakaty.cinemana.ui.home_activity.HomeActivity".equals(call(fragment,"getActivity").getClass().getName())){names.add(tr(anchor,"عرض التفاصيل","View details"));actions.add(()->nativeAction(anchor,"xw0",fragment,poster,record));}
            popup(anchor,names.toArray(new String[0]),i->actions.get(i).run());return true;
        }
        Context c=poster.getContext();boolean inside=num(record,"collectionID")!=0;
        boolean details="com.shabakaty.cinemana.ui.home_activity.HomeActivity".equals(call(fragment,"getActivity").getClass().getName());
        String[] options=inside?new String[]{tr(poster,"\u0646\u0642\u0644 \u0625\u0644\u0649 \u0645\u062c\u0645\u0648\u0639\u0629","Move to collection"),tr(poster,"\u0625\u0632\u0627\u0644\u0629 \u0645\u0646 \u0627\u0644\u0645\u062c\u0645\u0648\u0639\u0629","Remove from collection"),tr(poster,"\u062d\u0630\u0641 \u0627\u0644\u062a\u0646\u0632\u064a\u0644","Delete download"),tr(poster,"\u0639\u0631\u0636 \u0627\u0644\u062a\u0641\u0627\u0635\u064a\u0644","View details")}:
            new String[]{tr(poster,"\u0625\u0636\u0627\u0641\u0629 \u0625\u0644\u0649 \u0645\u062c\u0645\u0648\u0639\u0629","Add to collection"),tr(poster,"\u062d\u0630\u0641 \u0627\u0644\u062a\u0646\u0632\u064a\u0644","Delete download"),tr(poster,"\u0639\u0631\u0636 \u0627\u0644\u062a\u0641\u0627\u0635\u064a\u0644","View details")};
        if(!details)options=Arrays.copyOf(options,options.length-1);
        popup(anchor,options,i->{try{
            if(i==0)chooseGroup(poster,record);else if(inside&&i==1)move(poster,Collections.singletonList(str(record,"id")),0);
            else if(i==(inside?2:1))call(make(P+"vw0",fragment,record),"invoke");else call(make(P+"xw0",fragment,poster,record),"invoke");
        }catch(Throwable e){log("native movie menu "+e.getClass().getSimpleName());failure(poster);}});return true;
    }catch(Throwable e){log("movie menu "+e.getClass().getSimpleName());return false;}}
    private static void nativeAction(View anchor,String name,Object... args){try{call(make(P+name,args),"invoke");}catch(Throwable e){log("Stage66 action "+name+" "+e.getClass().getSimpleName());failure(anchor);}}
    private static View groupAnchor(View v,Object group){
        Object tag=v.getTag(ROW);if(tag instanceof GroupRow){GroupRow row=(GroupRow)tag;if(row.group==group||group.equals(row.group))return row.menu;}
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View found=groupAnchor(g.getChildAt(i),group);if(found!=null)return found;}}return null;
    }
    public static boolean groupMenu(Object fragment,Object group){try{
        View root=(View)call(fragment,"getView");if(root==null||!enabled(root))return false;
        View anchor=groupAnchor(root,group);if(!attached(anchor))return false;
        popup(anchor,new String[]{tr(anchor,"إعادة تسمية","Rename"),tr(anchor,"حذف","Delete")},i->nativeAction(anchor,i==0?"cw0":"bw0",fragment,group));return true;
    }catch(Throwable e){log("Stage66 group menu "+e.getClass().getSimpleName());return false;}}
    private static View itemAnchor(View v,String id){
        Object tag=v.getTag(ROW);
        if(tag instanceof ItemRow&&id.equals(str(((ItemRow)tag).model,"id")))return ((ItemRow)tag).button;
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View anchor=itemAnchor(g.getChildAt(i),id);if(anchor!=null)return anchor;}}
        return null;
    }
    // Only the native paused-download sheet gx0; preserve native actions and portrait.
    public static boolean pausedMenu(Object worker){try{
        Object fragment=f(worker,"v"),record=f(worker,"w");View root=(View)call(fragment,"getView");
        if(root==null||!enabled(root))return false;
        View anchor=itemAnchor(root,str(record,"id"));if(!attached(anchor))return false;
        popup(anchor,new String[]{tr(anchor,"استئناف","Resume"),tr(anchor,"حذف التنزيل","Delete download")},i->{
            if(i==0){if(!SeasonDownload.resume67(str(record,"id")))nativeAction(anchor,"kx0",fragment,record);}
            else nativeAction(anchor,"lx0",fragment,record);
        });return true;
    }catch(Throwable e){log("Stage67b paused menu "+e.getClass().getSimpleName());return false;}}
    private static void popup(View anchor,String[] names,java.util.function.IntConsumer action){
        LinearLayout body=new LinearLayout(anchor.getContext());body.setOrientation(LinearLayout.VERTICAL);body.setLayoutDirection(rtl(anchor)?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);body.setPadding(dp(anchor,6),dp(anchor,6),dp(anchor,6),dp(anchor,6));
        GradientDrawable bg=rounded(PANEL,dp(anchor,14));bg.setStroke(dp(anchor,1),Appearance85.color(0xff344a57,Appearance85.LINE));
        PopupWindow window=new PopupWindow(body,dp(anchor,230),-2,true);window.setBackgroundDrawable(bg);window.setOutsideTouchable(true);window.setElevation(dp(anchor,12));
        for(int i=0;i<names.length;i++){final int n=i;String name=names[i];String icon=name.equals(tr(anchor,"حذف","Delete"))||name.equals(tr(anchor,"حذف التنزيل","Delete download"))?"×":name.equals(tr(anchor,"إعادة تسمية","Rename"))?"✎":name.equals(tr(anchor,"عرض التفاصيل","View details"))?"ⓘ":name.equals(tr(anchor,"إزالة من المجموعة","Remove from collection"))?"−":"+";
            if(name.equals(tr(anchor,"استئناف","Resume")))icon="▶";
            LinearLayout row=new LinearLayout(anchor.getContext());row.setOrientation(LinearLayout.HORIZONTAL);row.setLayoutDirection(rtl(anchor)?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(anchor,10),0,dp(anchor,10),0);
            TextView glyph=label(anchor,icon,18,FG);glyph.setGravity(Gravity.CENTER);row.addView(glyph,new LinearLayout.LayoutParams(dp(anchor,32),-1));
            TextView caption=label(anchor,name,15,FG);caption.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);caption.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            row.addView(caption,new LinearLayout.LayoutParams(0,-1,1));row.setOnClickListener(v->{window.dismiss();action.accept(n);});body.addView(row,new LinearLayout.LayoutParams(-1,dp(anchor,44)));}
        window.showAsDropDown(anchor,0,0,Gravity.START);
    }
    private static void chooseGroup(View root,Object record){Context c=root.getContext();String movieId=str(record,"id");IO.execute(()->{try{
        List<Object> groups=new ArrayList<>();for(Object r:list(call(dao(c),"J"))){Object g=f(r,"a");if(customDao(r)&&num(g,"r")!=num(record,"collectionID"))groups.add(g);}
        MAIN.post(()->{if(!attached(root))return;if(groups.isEmpty()){Toast.makeText(c,tr(root,"\u0623\u0646\u0634\u0626 \u0645\u062c\u0645\u0648\u0639\u0629 \u0645\u0646 \u062a\u0628\u0648\u064a\u0628 \u0627\u0644\u0645\u062c\u0645\u0648\u0639\u0627\u062a \u0623\u0648\u0644\u0627\u064b","Create a collection first"),Toast.LENGTH_SHORT).show();return;}
            String[] names=new String[groups.size()];for(int i=0;i<names.length;i++)names[i]=str(groups.get(i),"s");
            new AlertDialog.Builder(c).setTitle(tr(root,"\u0627\u062e\u062a\u0631 \u0645\u062c\u0645\u0648\u0639\u0629","Choose collection")).setItems(names,(d,i)->move(root,Collections.singletonList(movieId),num(groups.get(i),"r"))).show();
        });
    }catch(Throwable e){log("groups query "+e.getClass().getSimpleName());failure(root);}});}
    private static final Set<String> CANCELLING67=new HashSet<>();
    private static long removalVersion67;
    private static final Map<String,Long> REMOVED67=new LinkedHashMap<String,Long>(32,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<String,Long> e){return size()>256;}
    };
    static void noteNativeGone67(String id){REMOVED67.put(id,++removalVersion67);}
    private static boolean stale67(String id,long snapshot){Long removed=REMOVED67.get(id);return removed!=null&&removed>snapshot;}
    static boolean cancelling67(String id){return CANCELLING67.contains(id);}
    static void deleteNative67(Context context,String id,int expectedTask,java.util.function.Consumer<Boolean> done){
        if(id.isEmpty()||!CANCELLING67.add(id)){done.accept(false);return;}
        Context c=context.getApplicationContext();
        IO.execute(()->{boolean success=false;try{
            Object nativeDao=manager(),records=dao(c);
            Object record=suspended(nativeDao,"e",id),combined=suspended(records,"n",id);
            if(record!=null){
                int task=num(record,"r");String path=str(record,"x");
                if(task==0||path.isEmpty()||(expectedTask!=0&&task!=expectedTask))throw new IllegalStateException("download identity changed");
                Object service=stat(P+"vy0","c");
                if(!cls(P+"ey0").isInstance(service))throw new IllegalStateException("native service unavailable");
                // bx0.h2 -> i44.j -> ey0.k is the original delete route.
                // Await native clearing instead of deleting arbitrary paths ourselves.
                suspended(cls(P+"ey0"),"k",service,task,path);
                if(suspended(nativeDao,"e",id)!=null)throw new IllegalStateException("native task still present");
            }else if(expectedTask==0&&combined!=null)throw new IllegalStateException("registration pending");
            if(combined!=null){
                Object service=stat(P+"vy0","c");
                for(Object subtitle:list(f(combined,"subtitles"))){
                    int subTask=num(subtitle,"downloadTaskId");String subPath=str(subtitle,"file");
                    if(subTask!=0&&!subPath.isEmpty())suspended(cls(P+"ey0"),"k",service,subTask,subPath);
                }
            }
            // by0.l -> qx0.c -> jw0.h, exactly the native item removal.
            if(suspended(nativeDao,"e",id)!=null)throw new IllegalStateException("download reappeared");
            if(combined!=null)suspended(records,"h",id);
            success=true;log("Stage67b native cancellation confirmed");
        }catch(Throwable e){log("Stage67b cancel "+e.getClass().getSimpleName()+" "+e.getMessage());}
        final boolean ok=success;MAIN.post(()->{CANCELLING67.remove(id);if(ok)noteNativeGone67(id);done.accept(ok);if(!ok)Toast.makeText(c,"تعذر إلغاء التنزيل / Could not cancel download",Toast.LENGTH_SHORT).show();});});
    }
    // Live queue view uses the current scheduler, not a second queue.
    private static final class QueueAdapter extends BaseAdapter {
        final View base; List<SeasonDownload.Queue65> jobs=Collections.emptyList(),nativeJobs=Collections.emptyList();boolean polling;String stamp="";long nativeSnapshot;
        QueueAdapter(View v){base=v;}
        void refresh(){
            List<SeasonDownload.Queue65> current=SeasonDownload.queue65();Set<String> ids=new HashSet<>();
            for(SeasonDownload.Queue65 j:current)ids.add(j.id);
            for(SeasonDownload.Queue65 j:nativeJobs)if(!ids.contains(j.id)&&!stale67(j.id,nativeSnapshot))current.add(j);
            jobs=current;StringBuilder hash=new StringBuilder();for(SeasonDownload.Queue65 j:jobs)hash.append(j.id).append(j.paused).append(j.cancelable).append(j.cancelling).append(cancelling67(j.id)).append(j.percent).append(j.description(rtl(base))).append("|");String fingerprint=hash.toString();if(!fingerprint.equals(stamp)){stamp=fingerprint;notifyDataSetChanged();}
            if(polling)return;polling=true;final long snapshot=removalVersion67;Context c=base.getContext().getApplicationContext();
            IO.execute(()->{List<SeasonDownload.Queue65> next=new ArrayList<>();try{
                Map<String,Object> records=new HashMap<>();for(Object row:list(call(dao(c),"j"))){Object m=item(row);records.put(str(m,"id"),m);}
                for(Object raw:list(suspended(manager(),"f"))){String id=str(raw,"s"),state=str(raw,"z");Object m=records.get(id);if(m==null||"COMPLETED".equals(state))continue;
                    int task=num(raw,"r");if(task==0)continue;
                    long bytes=longNum(raw,"t"),total=longNum(raw,"y");next.add(new SeasonDownload.Queue65(id,str(m,"title"),str(m,"season"),str(m,"episodeNumber"),state,task,bytes,total));
                }
            }catch(Throwable e){log("native queue "+e.getClass().getSimpleName());}
            MAIN.post(()->{nativeJobs=next;nativeSnapshot=snapshot;polling=false;});});
        }
        void toggleAll(){boolean pause=false;for(SeasonDownload.Queue65 j:jobs)if(!j.paused){pause=true;break;}for(SeasonDownload.Queue65 j:jobs)if(j.paused==pause)j.toggle();refresh();}
        @Override public int getCount(){return jobs.isEmpty()?1:jobs.size()+1;}
        @Override public Object getItem(int position){return jobs.isEmpty()||position==0?null:jobs.get(position-1);}
        @Override public long getItemId(int position){return position;}
        @Override public View getView(int position,View convert,ViewGroup parent){
            if(jobs.isEmpty()){TextView empty=label(base,tr(base,"\u0637\u0627\u0628\u0648\u0631 \u0627\u0644\u062a\u0646\u0632\u064a\u0644 \u0641\u0627\u0631\u063a","Download queue is empty"),16,SUB);empty.setPadding(dp(base,16),dp(base,32),dp(base,16),dp(base,32));return empty;}
            if(position==0){TextView all=label(base,tr(base,"\u0625\u064a\u0642\u0627\u0641 / \u0627\u0633\u062a\u0626\u0646\u0627\u0641 \u0627\u0644\u0643\u0644","Pause / resume all"),15,FG);all.setPadding(dp(base,16),dp(base,12),dp(base,16),dp(base,12));all.setOnClickListener(v->toggleAll());return all;}
            SeasonDownload.Queue65 j=jobs.get(position-1);LinearLayout row=new LinearLayout(base.getContext());row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(base,8),dp(base,8),dp(base,8),dp(base,8));
            LinearLayout details=new LinearLayout(base.getContext());details.setOrientation(LinearLayout.VERTICAL);TextView title=label(base,j.title+(j.episode.isEmpty()||"0".equals(j.episode)?"":"  •  S"+j.season+" E"+j.episode),16,FG);title.setMaxLines(1);title.setEllipsize(TextUtils.TruncateAt.END);details.addView(title);
            details.addView(label(base,j.description(rtl(base)),13,SUB));ProgressBar progress=new ProgressBar(base.getContext(),null,android.R.attr.progressBarStyleHorizontal);progress.setMax(100);progress.setProgress(j.percent);details.addView(progress,new LinearLayout.LayoutParams(-1,dp(base,5)));row.addView(details,new LinearLayout.LayoutParams(0,-2,1));
            TextView toggle=label(base,j.paused?"▶":"Ⅱ",21,FG);toggle.setGravity(Gravity.CENTER);toggle.setContentDescription(j.paused?tr(base,"\u0627\u0633\u062a\u0626\u0646\u0627\u0641","Resume"):tr(base,"\u0625\u064a\u0642\u0627\u0641 \u0645\u0624\u0642\u062a","Pause"));toggle.setEnabled(!cancelling67(j.id)&&!j.cancelling);toggle.setOnClickListener(v->{if(!cancelling67(j.id))j.toggle();refresh();});row.addView(toggle,new LinearLayout.LayoutParams(dp(base,44),dp(base,44)));
            if(j.cancelable&&!cancelling67(j.id)){TextView cancel=label(base,"×",24,SUB);cancel.setGravity(Gravity.CENTER);cancel.setOnClickListener(v->new AlertDialog.Builder(base.getContext()).setMessage(tr(base,"إلغاء التنزيل وحذف الجزء المحمّل؟","Cancel download and delete downloaded data?")).setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(d,i)->{j.cancel(base.getContext(),()->{List<SeasonDownload.Queue65> remaining=new ArrayList<>(nativeJobs);remaining.removeIf(x->x.id.equals(j.id));nativeJobs=remaining;refresh();});refresh();}).show());row.addView(cancel,new LinearLayout.LayoutParams(dp(base,44),dp(base,44)));}
            return row;
        }
    }
}
