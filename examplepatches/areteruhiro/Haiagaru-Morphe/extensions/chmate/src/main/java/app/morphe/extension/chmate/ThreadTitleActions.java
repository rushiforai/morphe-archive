package app.morphe.extension.chmate;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import java.lang.reflect.Field;

/** Extends the native title dialog before its view is attached; native actions stay intact. */
public final class ThreadTitleActions {
    static final String SHOW_REFRESH="titleMenuShowRefresh",SHOW_WATCH="titleMenuShowWatch",SHOW_AUTH="titleMenuShowAuth",SHOW_REPORTER="titleMenuShowReporterCopy";
    private static java.lang.ref.WeakReference<Object> pending=new java.lang.ref.WeakReference<>(null);
    /** 242 renders the dialog through a Compose callback, before its view is attached. */
    public static void bindModern(Object fragment){pending=new java.lang.ref.WeakReference<>(fragment);}

    private static Object threadInfo(Object fragment)throws Exception{
        Bundle args=(Bundle)fragment.getClass().getMethod("getArguments").invoke(fragment);
        if(args==null)return null;
        Object info=args.get("threadUrl");
        if(info!=null)return info;
        Object packed=args.get("args");
        if(packed!=null)for(Field field:packed.getClass().getDeclaredFields())
            if(field.getType().getName().equals("jp.syoboi.a2chMate.client.BBSUrlInfo")){
                field.setAccessible(true);return field.get(packed);
            }
        return null;
    }

    private static Object nativeActionIcon(java.util.List<?> groups,Class<?> row,Field iconField)throws Exception{
        java.util.ArrayDeque<Object> pendingGroups=new java.util.ArrayDeque<>();
        java.util.IdentityHashMap<Object,Boolean> visited=new java.util.IdentityHashMap<>();
        pendingGroups.add(groups);
        while(!pendingGroups.isEmpty()){
            Object current=pendingGroups.removeFirst();
            if(visited.put(current,Boolean.TRUE)!=null)continue;
            if(current instanceof Iterable){
                for(Object item:(Iterable<?>)current){
                    if(item==null)continue;
                    if(row.isInstance(item)){
                        Object icon=iconField.get(item);
                        if(icon!=null)return icon;
                    }else if(item instanceof Iterable)pendingGroups.addLast(item);
                }
            }
        }
        // The native menu can be empty when optional actions are disabled.
        // Use ChMate's built-in vector in that case, without requiring a menu row.
        Class<?> vectors=row.getClassLoader().loadClass("o.doDumpMemInfo$write");
        java.lang.reflect.Method factory=vectors.getDeclaredMethod("e");
        factory.setAccessible(true);
        Object icon=factory.invoke(null);
        return iconField.getType().isInstance(icon)?icon:null;
    }

    /** Add the visibility action independently of optional title actions. */
    public static java.util.List<?> appendVisibility242(java.util.List<?> original){
        Object fragment=pending.get();if(fragment==null||original==null)return original;
        try{
            Activity activity=Haiagaru.toolbarActivity(fragment);if(activity==null)return original;
            Object info=threadInfo(fragment);if(info==null)return original;
            String version="0.8.10.242 dev";
            String server=(String)NativeFields.find(info.getClass(),"f").get(info);
            String board=(String)NativeFields.find(info.getClass(),"g").get(info);
            Object id=NativeFields.find(info.getClass(),"e").get(info);
            ThreadWatchRules.Target target=ThreadWatchRules.fromParts(server,board,id);
            Runnable action=UnreadThreadVisibility.screenAction(activity,info,target==null?null:target.url,
                    DisplayNames.nativeThreadTitle(fragment));
            if(action==null)return original;
            ClassLoader loader=fragment.getClass().getClassLoader();
            Class<?> row=loader.loadClass("o.zzbbs$RemoteActionCompatParcelizer");
            Class<?> fn=loader.loadClass("o.zzcbx");
            Field iconField=NativeFields.find(row,"d");
            Object icon=nativeActionIcon(original,row,iconField);
            if(icon==null){android.util.Log.w("Haiagaru","242 thread visibility action has no native icon source");return original;}
            Object unit=NativeFields.find(loader.loadClass("o.zzbwq"),"INSTANCE").get(null);
            Object callback=java.lang.reflect.Proxy.newProxyInstance(loader,new Class<?>[]{fn},(self,method,args)->{
                switch(method.getName()){
                    case "invoke": if(!activity.isFinishing()&&!activity.isDestroyed())action.run();return unit;
                    case "hashCode": return System.identityHashCode(self);
                    case "equals": return self==args[0];
                    default: return "Haiagaru thread visibility";
                }
            });
            java.lang.reflect.Constructor<?> ctor=row.getDeclaredConstructor(String.class,iconField.getType(),fn,boolean.class,boolean.class);
            ctor.setAccessible(true);
            java.util.ArrayList<Object> groups=new java.util.ArrayList<>(original);
            groups.add(java.util.Collections.singletonList(ctor.newInstance("このスレを非表示",icon,callback,false,true)));
            return groups;
        }catch(Exception error){android.util.Log.w("Haiagaru","242 thread visibility action unavailable",error);return original;}
    }
    public static View wrap(Object fragment,View original){
        if(original==null)return null;
        try{
            Activity a=Haiagaru.toolbarActivity(fragment);if(a==null)return original;
            String version=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;
            if(!"0.8.10.191 dev".equals(version)){
                // Material's ModalBottomSheet creates a separate Dialog window.
                // Decorating this Fragment's ComposeView would put controls behind it.
                pending=new java.lang.ref.WeakReference<>(fragment);return original;
            }
            return content(fragment,a,original);
        }catch(Exception error){android.util.Log.w("Haiagaru","Thread title actions unavailable",error);return original;}
    }
    private static final class MenuThread {
        final Object info;
        final ThreadWatchRules.Target target;
        final String reporterId, reporterBoard, externalBoardTitle;
        String postingUrl;
        MenuThread(Object info,ThreadWatchRules.Target target,String reporterId,String reporterBoard,String externalBoardTitle){
            this.info=info;this.target=target;this.reporterId=reporterId;this.reporterBoard=reporterBoard;
            this.externalBoardTitle=externalBoardTitle;
        }
    }
    private static ManualDroppedThreads.Action manualDrop(Activity activity, MenuThread menu) {
        if (menu.externalBoardTitle == null) return null;
        try {
            String key = RefreshTargets.menuKey(activity, menu.info);
            return key == null ? null : new ManualDroppedThreads.Action(activity, key);
        } catch (Exception unavailable) {
            return null;
        }
    }

    private static MenuThread thread(Object fragment,Activity a)throws Exception{
        String version=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;
        boolean old=version.contains("191"), middle=version.contains("226");
        Bundle args=(Bundle)fragment.getClass().getMethod("getArguments").invoke(fragment);
        if(args==null)return null;
        Object info=args.get("threadUrl");
        if(info==null){Object packed=args.get("args");if(packed!=null)for(Field f:packed.getClass().getDeclaredFields())if(f.getType().getName().equals("jp.syoboi.a2chMate.client.BBSUrlInfo")){f.setAccessible(true);info=f.get(packed);break;}}
        if(info==null)return null;
        String server=(String)NativeFields.find(info.getClass(),old?"i":middle?"g":"f").get(info);
        String board=(String)NativeFields.find(info.getClass(),old?"b":middle?"f":"g").get(info);
        Object id=NativeFields.find(info.getClass(),middle?"c":"e").get(info);
        String title=args.getString("threadTitle");if(title==null)title=DisplayNames.nativeThreadTitle(fragment);
        ReporterArchiveLookup.request(a,server,board,id,title);
        String reporter=EdgeReporterId.reporterId(EdgeReporterHistory.resolveTitle(info,title));
        String reporterBoard=null;
        String externalBoardTitle=externalBoardTitle(a,info,server,board,version);
        if(reporter!=null&&EdgeReporterOptions.menu()&&(old||middle||"0.8.10.242 dev".equals(version))) {
            Object nativeBoard=RefreshTargets.nativeBoard(info,version);
            if(EdgeReporterId.isBoard(nativeBoard))reporterBoard=nativeBoard.toString();
        }
        MenuThread result = new MenuThread(info,ThreadWatchRules.fromParts(server,board,id),reporter,reporterBoard,externalBoardTitle);
        if (result.target != null) result.postingUrl = result.target.url;
        else if (server != null && board != null && id != null)
            result.postingUrl = "http://" + server + "/test/read.cgi/" + board + "/" + id + "/";
        return result;
    }

    private static final java.util.LinkedHashMap<String,String> boardTitles=new java.util.LinkedHashMap<>(32,.75f,true);
    private static final java.util.Map<String,Long> boardTitleTimes=new java.util.HashMap<>();
    private static String externalBoardTitle(Activity activity,Object info,String server,String board,String version){
        if(activity==null||server==null||board==null||server.isEmpty()||board.isEmpty())return null;
        String address=(server.contains("://")?server:"https://"+server)+"/"+board.replaceFirst("^/+","")+
                (board.endsWith("/")?"":"/");
        if(!BoardAddress.externalRegistration(0,address))return null;
        Object nativeBoard=null;
        try{nativeBoard=RefreshTargets.nativeBoard(info,version);}catch(Exception ignored){}
        java.util.LinkedHashSet<String> candidates=new java.util.LinkedHashSet<>();
        if(nativeBoard!=null){candidates.add(nativeBoard.toString());try{candidates.add(java.net.URLDecoder.decode(nativeBoard.toString(),"UTF-8"));}catch(Exception ignored){}}
        candidates.add(server+"/"+board.replaceFirst("^/+","").replaceFirst("/+$",""));
        candidates.add(board.replaceFirst("^/+","").replaceFirst("/+$",""));
        try{candidates.add(java.net.URLDecoder.decode(candidates.iterator().next(),"UTF-8"));}catch(Exception ignored){}
        String cacheKey=server+"\n"+board;
        long now=android.os.SystemClock.elapsedRealtime();
        synchronized(boardTitles){
            Long timestamp=boardTitleTimes.get(cacheKey);String cached=boardTitles.get(cacheKey);
            if(timestamp!=null&&now-timestamp<5*60_000L)return cached;
        }
        String result=null;
        try(android.database.sqlite.SQLiteDatabase db=android.database.sqlite.SQLiteDatabase.openDatabase(
                activity.getDatabasePath("roidon.sqlite").getPath(),null,android.database.sqlite.SQLiteDatabase.OPEN_READONLY)){
            for(String candidate:candidates){
                if(candidate==null||candidate.isEmpty())continue;
                try(android.database.Cursor row=db.rawQuery("SELECT title FROM boards WHERE name=? LIMIT 1",new String[]{candidate})){
                    if(row.moveToFirst()){String title=row.getString(0);if(title!=null&&!title.trim().isEmpty()&&!title.startsWith("http")){result=title.trim();break;}}
                }
            }
        }catch(Exception error){android.util.Log.w("Haiagaru","External board title lookup unavailable",error);}
        if(result==null){
            String path=board.replaceFirst("^/+","").replaceFirst("/+$","");
            int slash=path.lastIndexOf('/');result=slash>=0?path.substring(slash+1):path;
            try{result=java.net.URLDecoder.decode(result,"UTF-8");}catch(Exception ignored){}
        }
        synchronized(boardTitles){
            boardTitles.put(cacheKey,result);boardTitleTimes.put(cacheKey,now);
            while(boardTitles.size()>128){String oldest=boardTitles.keySet().iterator().next();boardTitles.remove(oldest);boardTitleTimes.remove(oldest);}
        }
        return result;
    }
    private static void copyExternalBoardTitle(Activity activity,String title){
        try{
            android.content.ClipboardManager clipboard=(android.content.ClipboardManager)activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
            if(clipboard==null)throw new IllegalStateException("Clipboard unavailable");
            ClipboardHistory.setPrimaryClip(clipboard,android.content.ClipData.newPlainText("外部板名",title));
            if(android.os.Build.VERSION.SDK_INT<33)android.widget.Toast.makeText(activity,"板名をコピーしました",android.widget.Toast.LENGTH_SHORT).show();
        }catch(RuntimeException error){android.util.Log.w("Haiagaru","Cannot copy external board title",error);}
    }
    private static void reporterNg(Activity activity, MenuThread menu) {
        if (!EdgeReporterId.isBoard(menu.reporterBoard)) return;
        EdgeReporterHistory.confirm(activity, "[" + menu.reporterId + "★]", menu.reporterBoard, 0, menu.target, () -> {});
    }

    private static void copyReporterId(Activity activity,String reporter){
        try{
            android.content.ClipboardManager clipboard=(android.content.ClipboardManager)activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
            if(clipboard==null)throw new IllegalStateException("Clipboard unavailable");
            ClipboardHistory.setPrimaryClip(clipboard,android.content.ClipData.newPlainText("記者ID",reporter));
            if(android.os.Build.VERSION.SDK_INT<33)android.widget.Toast.makeText(activity,"記者IDをコピーしました",android.widget.Toast.LENGTH_SHORT).show();
        }catch(RuntimeException error){android.util.Log.w("Haiagaru","Cannot copy reporter ID",error);
            android.widget.Toast.makeText(activity,"記者IDをコピーできませんでした",android.widget.Toast.LENGTH_SHORT).show();}
    }
    // Use ChMate's own Compose runtime. The extension's isolated Compose state
    // cannot invalidate a native composition. Each menu row has its own token.
    private static final java.util.List<java.lang.ref.WeakReference<RefreshLabel>> refreshLabels=new java.util.ArrayList<>();

    private static final class RefreshLabel implements Runnable {
        final Activity activity;
        final Object info, state;
        final String token;
        final java.lang.reflect.Method read, write;

        RefreshLabel(Activity activity,Object info,String initial,boolean middle)throws Exception{
            this.activity=activity;this.info=info;
            token=new String(initial);
            ClassLoader loader=activity.getClassLoader();
            Class<?> factory=loader.loadClass(middle?"o.gc":"o.b8");
            Class<?> policy=loader.loadClass(middle?"o.b1":"o.b7d");
            java.lang.reflect.Method create=factory.getDeclaredMethod(middle?"c":"a",Object.class,policy,int.class);
            create.setAccessible(true);
            state=create.invoke(null,initial,null,2);
            Class<?> implementation=loader.loadClass(middle?"o.i":"o.b7c");
            read=implementation.getMethod("c");
            write=implementation.getMethod(middle?"a":"c",Object.class);
            read.setAccessible(true);write.setAccessible(true);
            refreshLabels.removeIf(ref->ref.get()==null);
            refreshLabels.add(new java.lang.ref.WeakReference<>(this));
        }

        @Override public void run(){
            RefreshTargets.toggleFromMenu(activity,info);
            try{String label=RefreshTargets.menuLabel(activity,info);if(label!=null)write.invoke(state,label);}
            catch(Exception error){android.util.Log.w("Haiagaru","Refresh title menu label unavailable",error);}
        }
    }

    public static String liveLabel(String label){
        for(int i=refreshLabels.size()-1;i>=0;i--){
            RefreshLabel entry=refreshLabels.get(i).get();
            if(entry==null){refreshLabels.remove(i);continue;}
            if(entry.token==label)try{return (String)entry.read.invoke(entry.state);}
            catch(Exception error){android.util.Log.w("Haiagaru","Refresh title menu state unavailable",error);break;}
        }
        return label;
    }

    public static java.util.List<?> appendNativeGroups(java.util.List<?> original){
        Object fragment=pending.get();if(fragment==null||original==null)return original;
        try{
            if(!Boolean.TRUE.equals(fragment.getClass().getMethod("isAdded").invoke(fragment)))return original;
            Activity a=Haiagaru.toolbarActivity(fragment);if(a==null)return original;
            MenuThread menu=thread(fragment,a);if(menu==null)return original;
            java.util.ArrayList<String> labels=new java.util.ArrayList<>();
            java.util.ArrayList<Runnable> actions=new java.util.ArrayList<>();
            boolean middle=fragment.getClass().getName().equals("o.getDislikeManager");
            if(menu.externalBoardTitle!=null){labels.add("外部板："+menu.externalBoardTitle);actions.add(()->copyExternalBoardTitle(a,menu.externalBoardTitle));}
            if(FeatureSwitches.enabled(SHOW_REFRESH,true)){
                String label=RefreshTargets.menuLabel(a,menu.info);
                if(label!=null){
                    try{RefreshLabel live=new RefreshLabel(a,menu.info,label,middle);labels.add(live.token);actions.add(live);}
                    catch(ReflectiveOperationException error){
                        android.util.Log.w("Haiagaru","Native refresh menu state unavailable",error);
                        labels.add(label);actions.add(()->RefreshTargets.toggleFromMenu(a,menu.info));
                    }
                }
            }
            ThreadWatchRules.Target target=menu.target;
            if(target!=null&&FeatureSwitches.enabled(SHOW_WATCH,true)){
                labels.add("このスレの新着通知");actions.add(()->ThreadWatch.show(a,target));
            }
            if(menu.reporterId!=null&&FeatureSwitches.enabled(SHOW_REPORTER,true)){labels.add("記者IDをコピー");actions.add(()->copyReporterId(a,menu.reporterId));}
            if(menu.reporterBoard!=null&&menu.target!=null){labels.add("記者IDをNGにする");actions.add(()->reporterNg(a,menu));}
            ManualDroppedThreads.Action drop = manualDrop(a, menu);
            if (drop != null) {
                labels.add(drop.label());
                actions.add(drop);
            }
            if(!fragment.getClass().getName().equals("o.zzbbk")){
                Runnable screens = UnreadThreadVisibility.screenAction(a, menu.info, menu.postingUrl, DisplayNames.nativeThreadTitle(fragment));
                if (screens != null) { labels.add("このスレを非表示"); actions.add(screens); }
            }
            if(labels.isEmpty())return middle?twoNativeColumns(original):original;
            ClassLoader loader=fragment.getClass().getClassLoader();
            Class<?> row=loader.loadClass(middle?"o.getTtAdContainer$IconCompatParcelizer":"o.zzbbs$RemoteActionCompatParcelizer");
            Class<?> fn=loader.loadClass(middle?"o.binderDied":"o.zzcbx");
            Object unit=NativeFields.find(loader.loadClass(middle?"o.Ff11":"o.zzbwq"),middle?"c":"INSTANCE").get(null);
            Object icon=null;
            if(!middle){
                Field field=NativeFields.find(row,"d");
                for(Object group:original)if(group instanceof java.util.List){
                    for(Object item:(java.util.List<?>)group)if(row.isInstance(item)){icon=field.get(item);if(icon!=null)break;}
                    if(icon!=null)break;
                }
                if(icon==null)icon=nativeActionIcon(original,row,field);
                if(icon==null)return original;
            }
            java.lang.reflect.Constructor<?> ctor=middle?row.getDeclaredConstructor(String.class,fn):
                row.getDeclaredConstructor(String.class,NativeFields.find(row,"d").getType(),fn,boolean.class,boolean.class);
            ctor.setAccessible(true);
            java.util.ArrayList<Object> added=new java.util.ArrayList<>();
            for(int i=0;i<labels.size();i++){
                Runnable action=actions.get(i);
                Object callback=java.lang.reflect.Proxy.newProxyInstance(loader,new Class<?>[]{fn},(self,method,args)->{
                    switch(method.getName()){
                        case "invoke": if(!a.isFinishing()&&!a.isDestroyed())action.run();return unit;
                        case "hashCode": return System.identityHashCode(self);
                        case "equals": return self==args[0];
                        default: return "Haiagaru thread title action";
                    }
                });
                added.add(middle?ctor.newInstance(labels.get(i),callback):ctor.newInstance(labels.get(i),icon,callback,false,true));
            }
            java.util.ArrayList<Object> groups=new java.util.ArrayList<>(original);
            groups.add(added);
            return middle?twoNativeColumns(groups):groups;
        }catch(Exception error){android.util.Log.w("Haiagaru","Native thread title actions unavailable",error);return original;}
    }
    private static java.util.List<?> twoNativeColumns(java.util.List<?> groups){
        java.util.ArrayList<Object> rows=new java.util.ArrayList<>();
        for(Object group:groups){
            if(!(group instanceof java.util.List))return groups;
            rows.addAll((java.util.List<?>)group);
        }
        if(rows.size()<2)return groups;
        int split=(rows.size()+1)/2;
        return java.util.Arrays.asList(new java.util.ArrayList<>(rows.subList(0,split)),
                new java.util.ArrayList<>(rows.subList(split,rows.size())));
    }
    /** Compose versions use packed text units. Zero leaves the themed size in effect. */
    public static long compactLabelSize(String label){
        android.content.Context context=Haiagaru.applicationContextForExtension();
        if(context==null||label==null||label.length()<8)return 0;
        android.content.res.Resources res=context.getResources();
        android.util.DisplayMetrics dm=res.getDisplayMetrics();
        int screen=res.getConfiguration().screenWidthDp;
        if(screen<=0)return 0;
        android.text.TextPaint paint=new android.text.TextPaint();
        paint.setTextSize(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,14,dm));
        float available=(screen-112)*dm.density; // Sheet padding, menu icon and text padding.
        if(available<=0)return 0;
        float measured=paint.measureText(label);
        if(measured<=available)return 0;
        float size=Math.max(11f,(float)Math.floor(28f*available/measured)/2f);
        return (1L<<32)|(Float.floatToRawIntBits(size)&0xffffffffL);
    }
    private static void fitLegacyLabels(View view){
        if(android.os.Build.VERSION.SDK_INT>=26&&view instanceof android.widget.Button){
            android.widget.TextView text=(android.widget.TextView)view;
            float scale=text.getResources().getDisplayMetrics().scaledDensity;
            int size=Math.round(text.getTextSize()/scale);
            if(text.getMaxLines()==1){
                text.setSingleLine(false);
                text.setMaxLines(2);
                text.setEllipsize(android.text.TextUtils.TruncateAt.END);
                if(size>11)text.setAutoSizeTextTypeUniformWithConfiguration(11,size,1,android.util.TypedValue.COMPLEX_UNIT_SP);
            }
        }
        if(view instanceof android.view.ViewGroup){
            android.view.ViewGroup parent=(android.view.ViewGroup)view;
            for(int i=0;i<parent.getChildCount();i++)fitLegacyLabels(parent.getChildAt(i));
        }
    }
    private static boolean nativeColumn(View view){
        if(!(view instanceof LinearLayout))return false;
        LinearLayout column=(LinearLayout)view;
        if(column.getOrientation()!=LinearLayout.VERTICAL)return false;
        for(int i=0;i<column.getChildCount();i++)
            if(column.getChildAt(i).getClass().getName().equals("o.r8lambdaFP1taOY2C0VNHH09jrpf0HpwLqQ"))return true;
        return false;
    }
    private static View content(Object fragment,Activity a,View original)throws Exception{
        MenuThread menu=thread(fragment,a);if(menu==null)return original;
        fitLegacyLabels(original);
        if(!(original instanceof android.widget.ScrollView))return original;
        View child=((android.widget.ScrollView)original).getChildAt(0);
        if(!(child instanceof LinearLayout))return original;
        LinearLayout root=(LinearLayout)child;
        LinearLayout left=null,right=null;
        for(int i=0;i<root.getChildCount();i++){
            if(!(root.getChildAt(i) instanceof LinearLayout))continue;
            LinearLayout grid=(LinearLayout)root.getChildAt(i);
            if(grid.getOrientation()==LinearLayout.HORIZONTAL&&grid.getChildCount()==2
                    &&nativeColumn(grid.getChildAt(0))&&nativeColumn(grid.getChildAt(1))){
                left=(LinearLayout)grid.getChildAt(0);right=(LinearLayout)grid.getChildAt(1);break;
            }
        }
        if(left==null||right==null)return original;
        Button template=(Button)left.getChildAt(0);
        java.util.ArrayList<Button> entries=new java.util.ArrayList<>();
        if(menu.externalBoardTitle!=null)
            entries.add(legacyItem(template,"外部板："+menu.externalBoardTitle,()->copyExternalBoardTitle(a,menu.externalBoardTitle)));
        if(FeatureSwitches.enabled(SHOW_REFRESH,true)){
            String label=RefreshTargets.menuLabel(a,menu.info);
            if(label!=null){
                Button item=legacyItem(template,label,()->{});
                item.setOnClickListener(v->{
                    RefreshTargets.toggleFromMenu(a,menu.info);
                    try{item.setText(RefreshTargets.menuLabel(a,menu.info));}
                    catch(Exception error){android.util.Log.w("Haiagaru","Refresh title menu label unavailable",error);}
                });
                entries.add(item);
            }
        }
        ThreadWatchRules.Target t=menu.target;
        if(t!=null&&FeatureSwitches.enabled(SHOW_WATCH,true))
            entries.add(legacyItem(template,"このスレの新着通知",()->ThreadWatch.show(a,t)));
        if(menu.reporterId!=null&&FeatureSwitches.enabled(SHOW_REPORTER,true))
            entries.add(legacyItem(template,"記者IDをコピー",()->copyReporterId(a,menu.reporterId)));
        if(menu.reporterBoard!=null&&menu.target!=null)
            entries.add(legacyItem(template,"記者IDをNGにする",()->reporterNg(a,menu)));
        ManualDroppedThreads.Action drop = manualDrop(a, menu);
        if (drop != null) entries.add(legacyItem(template, drop.label(), drop));
        Runnable screens = UnreadThreadVisibility.screenAction(a, menu.info, menu.postingUrl, DisplayNames.nativeThreadTitle(fragment));
        if (screens != null) entries.add(legacyItem(template, "このスレを非表示", screens));
        int leftCount=visibleItems(left),rightCount=visibleItems(right);
        for(Button entry:entries){
            LinearLayout column=leftCount<=rightCount?left:right;
            column.addView(entry,new LinearLayout.LayoutParams(-1,-2));
            if(column==left)leftCount++;else rightCount++;
        }
        return original;
    }
    private static int visibleItems(LinearLayout column){
        int count=0;
        for(int i=0;i<column.getChildCount();i++)if(column.getChildAt(i).getVisibility()==View.VISIBLE)count++;
        return count;
    }
    private static Button legacyItem(Button template,String label,Runnable action)throws Exception{
        Button button=(Button)template.getClass().getConstructor(android.content.Context.class,android.util.AttributeSet.class)
                .newInstance(template.getContext(),null);
        button.setTypeface(template.getTypeface());
        button.setTextColor(template.getTextColors());
        button.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,template.getTextSize());
        button.setGravity(template.getGravity());
        button.setPadding(template.getPaddingLeft(),template.getPaddingTop(),template.getPaddingRight(),template.getPaddingBottom());
        button.setMinHeight(template.getMinHeight());button.setMinimumHeight(template.getMinimumHeight());
        button.setAllCaps(false);button.setSingleLine(false);button.setMaxLines(2);
        button.setEllipsize(android.text.TextUtils.TruncateAt.END);
        button.setText(label);button.setOnClickListener(v->action.run());
        return button;
    }
    private ThreadTitleActions(){}
}
