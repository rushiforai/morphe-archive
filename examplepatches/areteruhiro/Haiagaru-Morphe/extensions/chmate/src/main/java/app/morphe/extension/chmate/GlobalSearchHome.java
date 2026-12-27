package app.morphe.extension.chmate;

import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.io.IOException;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;

/** HOME search controls and saved results, rendered and opened by ChMate's original list. */
public final class GlobalSearchHome {
    static final String BACKGROUND="globalSearchBackground",HISTORY="globalSearchHistory",PARTIAL="globalSearchPartial";
    static final String EXTRA="haiagaru.globalSearchResult";
    private static final ExecutorService DISPLAY_IO=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"Haiagaru-search-view");t.setDaemon(true);return t;});
    private static final Map<String,Runnable> REFRESHED=new HashMap<>();
    private static final Map<Activity,String> DISPLAY_QUERY=new WeakHashMap<>();
    private static final Map<Object,String> LEGACY_GLOBAL_QUERY=new WeakHashMap<>();
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final ThreadLocal<Boolean> BYPASS=new ThreadLocal<>();
    private static final ThreadLocal<Object> OVERRIDE=new ThreadLocal<>();
    private static final Map<Object,String> OPEN_PROVIDERS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final ConcurrentMap<String,String> OPEN_QUERIES=new ConcurrentHashMap<>();
    private static final Map<Object,Action> ACTIONS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity,String> DISPLAYED=new WeakHashMap<>();
    private static final List<WeakReference<Object>> HOMES=new ArrayList<>();
    private static final Map<View,WeakReference<View>> SEARCH_TOOLBARS=new WeakHashMap<>();
    private static final Map<Class<?>,Method> SEARCH_ACCESSORS=new HashMap<>();
    private static final class Action{final String query,id;Action(String query,String id){this.query=query;this.id=id;}}
    private static volatile Type cachedType;
    private static final String MODERN_SEARCH_ROW =
            "o.getAvailabilityStatus$r8lambdavCwjfXDiSGcirCy4I008VOiJ_lw";

    private static final class Type {
        final Class<?> row;
        final Field enumField,queryField;
        final Constructor<?> constructor;
        final Map<String,Object> kinds=new HashMap<>();
        Type(ClassLoader loader,String version)throws Exception{
            String name=version.contains("191")?"o.onAdDisplayed$setHasDecor":version.contains("226")?"o.Yy2$value":MODERN_SEARCH_ROW;
            row=loader.loadClass(name);
            Class<?> kind=row.getConstructors()[0].getParameterTypes()[1];
            constructor=row.getConstructor(String.class,kind,String.class);
            for(Object value:kind.getEnumConstants())kinds.put(((Enum<?>)value).name(),value);
            enumField=NativeFields.find(row,version.contains("226")?"c":"a");
            queryField=NativeFields.find(row,version.contains("242")?"d":"e");
        }
        Object make(String title,String query,String value)throws Exception{
            Object item=kinds.get(value);
            if(item==null)throw new IllegalStateException("Unknown native search action");
            return constructor.newInstance(title,item,query);
        }
    }
    static boolean enabled(Context c){return c!=null&&SettingsProfiles.prefs(c).getBoolean(BACKGROUND,true);}
    static boolean history(Context c){return c!=null&&SettingsProfiles.prefs(c).getBoolean(HISTORY,true);}
    static boolean partial(Context c){return c!=null&&SettingsProfiles.prefs(c).getBoolean(PARTIAL,true);}
    static void settings(LinearLayout root,Activity a){
        LiveSettings live=new LiveSettings(SettingsProfiles.prefs(a),()->{});
        String[] keys={BACKGROUND,HISTORY,PARTIAL};
        String[] labels={"全板検索をバックグラウンドで実行して完了を通知","過去の全板検索結果を取得日付きで再表示","検索中に取得できた結果も表示"};
        for(int i=0;i<keys.length;i++){
            LiveSettings.Toggle t=new LiveSettings.Toggle(a);t.setText(labels[i]);t.setChecked(SettingsProfiles.prefs(a).getBoolean(keys[i],true));root.addView(t);live.toggle(t,keys[i]);
        }
        TextView help=new TextView(a);help.setText("通知や保存済みの結果はChMate標準の全板検索結果一覧で開きます。保存済み結果の再表示では再検索しません。バックグラウンド検索をオフにすると従来の検索に戻ります。途中表示がオンの場合は取得済み結果を先に表示し、取得できた板から追加します。保存は最新50件までです。");root.addView(help);
    }
    private static Type type(Context context) throws Exception {
        Type current = cachedType;
        if (current != null) return current;
        current = new Type(context.getClassLoader(),
                context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName);
        cachedType = current;
        return current;
    }

    /** Use the query attached to the native result, which is available off the UI thread. */
    static boolean isModernSearchResult(List<?> rows) {
        if (rows == null) return false;
        ListIterator<?> iterator = rows.listIterator(rows.size());
        while (iterator.hasPrevious()) {
            Object row = iterator.previous();
            if (row == null || !MODERN_SEARCH_ROW.equals(row.getClass().getName())) continue;
            try {
                Object kind = NativeFields.find(row.getClass(), "a").get(row);
                if (!(kind instanceof Enum<?>)) continue;
                String name = ((Enum<?>) kind).name();
                if (!"LOCAL".equals(name) && !"FF2CH".equals(name)) continue;
                Object query = NativeFields.find(row.getClass(), "d").get(row);
                if (query instanceof String && !((String) query).trim().isEmpty()) return true;
            } catch (ReflectiveOperationException ignored) {
                // Keep ordinary HOME processing if the row structure is unavailable.
            }
        }
        return false;
    }

    static boolean hasNativeSearchRows(Context context, List<?> rows) {
        if (context == null) return true;
        try {
            Class<?> searchRow = type(context).row;
            for (Object row : rows) if (searchRow.isInstance(row)) return true;
            return false;
        } catch (Exception unavailable) {
            return true;
        }
    }

    /** Read the query belonging to this HOME, including on split screen. UI thread only. */
    static String visibleQuery(Object fragment) {
        if (fragment == null || Looper.myLooper() != Looper.getMainLooper()) return null;
        Activity activity = Haiagaru.toolbarActivity(fragment);
        if (activity == null) return null;
        String query = filterText(homeToolbar(fragment, activity));
        return query == null || query.trim().isEmpty() ? null : query;
    }

    /** Search action rows carry the native query even when HOME has other rows. */
    static boolean hasQueryRows(List<?> rows, String query) {
        Context context = Haiagaru.applicationContextForExtension();
        if (rows == null || context == null) return false;
        try {
            Type t = type(context);
            for (Object row : rows) {
                if (!t.row.isInstance(row)) continue;
                Object value = t.queryField.get(row);
                if (!(value instanceof String) || ((String)value).trim().isEmpty()
                        || query != null && !query.equals(value)) continue;
                String kind = ((Enum<?>) t.enumField.get(row)).name();
                if ("LOCAL".equals(kind) || "FF2CH".equals(kind)) return true;
            }
        } catch (Exception ignored) { }
        return false;
    }

    static String queryInRows(List<?> rows) {
        Context context=Haiagaru.applicationContextForExtension();
        if(rows==null||context==null)return null;
        try {
            Type t=type(context);
            for(Object row:rows)if(t.row.isInstance(row)){
                String kind=((Enum<?>)t.enumField.get(row)).name();
                Object query=t.queryField.get(row);
                if(("LOCAL".equals(kind)||"FF2CH".equals(kind)) && query instanceof String
                        && !((String)query).trim().isEmpty())return (String)query;
            }
        }catch(Exception ignored){}
        return null;
    }

    static boolean isVisibleQuery(String query) {
        if(query==null||Looper.myLooper()!=Looper.getMainLooper())return false;
        for(WeakReference<Object> ref:new ArrayList<>(HOMES)){
            Object home=ref.get();
            try {
                if(home!=null && Boolean.TRUE.equals(home.getClass().getMethod("isResumed").invoke(home))
                        && query.equals(visibleQuery(home)))return true;
            }catch(ReflectiveOperationException ignored){}
        }
        return false;
    }
    public static List<?> rows(List<?> input){
        Context c=Haiagaru.applicationContextForExtension();
        if(input==null||c==null)return input;
        try{
            Type t=type(c);
            input=withoutDuplicateManagedBoards(c,input);
            if (hasSearchQuery(input, t)) input = withBoardSearchPaths(c, input);
            if(!enabled(c))return input;
            ArrayList<Object> out=null;
            Map<String,Integer> localRows=new HashMap<>(),globalRows=new HashMap<>();
            Map<String,Object> extra=new LinkedHashMap<>();
            int index=0;
            for(Object row:input){
                int current=index++;
                if(!t.row.isInstance(row)){if(out!=null)out.add(row);continue;}
                String query=(String)t.queryField.get(row);
                String kind=((Enum<?>)t.enumField.get(row)).name();
                if((!"FF2CH".equals(kind)&&!"LOCAL".equals(kind))||query==null||query.trim().isEmpty()){
                    if(out!=null)out.add(row);
                    continue;
                }
                if(out==null){out=new ArrayList<>(input.size());out.addAll(input.subList(0,current));}
                Action previous=ACTIONS.get(row);
                if(previous!=null&&previous.id!=null)continue; // Do not duplicate inserted history controls.
                if("LOCAL".equals(kind)){
                    localRows.putIfAbsent(query,out.size());
                    out.add(t.make("取得済みのスレから検索",query,kind));continue;
                }
                Object global=t.make("全板から「"+query+"」を検索",query,"FF2CH");
                ACTIONS.put(global,new Action(query,null));globalRows.putIfAbsent(query,out.size());out.add(global);
                GlobalTitleSearchService.Job running=GlobalTitleSearchService.running(query);
                if(running!=null){
                    if(partial(c)){
                        Object result=t.make("検索中のスレ一覧を表示（"+GlobalSearchResults.count(running.text)+"件）",query,"FF2CH");
                        ACTIONS.put(result,new Action(query,running.id));extra.put(query,result);
                    }
                }else if(history(c)){
                    String id=GlobalSearchResults.latest(c,query);
                    if(id!=null){Object saved=t.make("過去に取得したスレ一覧を表示（"+GlobalSearchResults.dateLabel(GlobalSearchResults.date(c,query))+"）",query,"FF2CH");
                        ACTIONS.put(saved,new Action(query,id));extra.put(query,saved);}
                }
            }
            if(out==null)return input;
            if(extra.isEmpty())return out;
            Map<Integer,Object> after=new HashMap<>();
            for(Map.Entry<String,Object> item:extra.entrySet()){
                String query=item.getKey();
                after.put(localRows.getOrDefault(query,globalRows.get(query)),item.getValue());
            }
            ArrayList<Object> ordered=new ArrayList<>(out.size()+extra.size());
            for(int i=0;i<out.size();i++){
                ordered.add(out.get(i));
                Object action=after.get(i);if(action!=null)ordered.add(action);
            }
            return ordered;
        }catch(Exception error){android.util.Log.w("HaiagaruSearch","Native HOME search controls unchanged",error);return input;}
    }

    private static List<?> withoutDuplicateManagedBoards(Context context, List<?> input) {
        if (context == null || input == null) return input;
        Set<String> seen = new HashSet<>();
        ArrayList<Object> filtered = null;
        SiteBoardGateway gateway = null;
        for (int index = 0; index < input.size(); index++) {
            Object row = input.get(index);
            String identity = null;
            boolean hidden = false;
            String field = row == null ? "" : boardResultField(row.getClass().getName());
            if (!field.isEmpty()) {
                try {
                    Object id = NativeFields.find(row.getClass(), field).get(row);
                    String decoded = android.net.Uri.decode(String.valueOf(id));
                    int slash = decoded.indexOf('/');
                    if (slash > 0 && SiteBoardVisibility.loopbackServer(decoded.substring(0, slash))) {
                        if (gateway == null) gateway = SiteBoardGateway.get(context);
                        String server = decoded.substring(0, slash);
                        String path = decoded.substring(slash + 1);
                        hidden = !SiteBoardVisibility.visible(gateway, server, path);
                        String local = "http://" + decoded + (decoded.endsWith("/") ? "" : "/");
                        String address = gateway.originalUrl(local);
                        if (!address.equals(local)) {
                            identity = SiteBoardProtocol.bakusaiBoardIdentity(address);
                            if (identity == null) identity = address;
                        }
                    }
                } catch (Exception ignored) {
                    // Preserve native rows whose board could not be resolved.
                }
            }
            if (hidden || identity != null && !seen.add(identity)) {
                if (filtered == null) filtered = new ArrayList<>(input.subList(0, index));
            } else if (filtered != null) {
                filtered.add(row);
            }
        }
        return filtered == null ? input : filtered;
    }

    private static boolean hasSearchQuery(List<?> input, Type type) throws IllegalAccessException {
        for (Object row : input) {
            if (!type.row.isInstance(row)) continue;
            Object query = type.queryField.get(row);
            Object kind = type.enumField.get(row);
            if (query instanceof String && !((String)query).trim().isEmpty() && kind instanceof Enum<?>) {
                String name = ((Enum<?>)kind).name();
                if ("LOCAL".equals(name) || "FF2CH".equals(name)) return true;
            }
        }
        return false;
    }

    private static List<?> withBoardSearchPaths(Context context, List<?> input) {
        ArrayList<Object> result = null;
        for (int index = 0; index < input.size(); index++) {
            Object row = input.get(index);
            Object replacement = row;
            String idField = row == null ? "" : boardResultField(row.getClass().getName());
            if (!idField.isEmpty()) {
                try {
                    Class<?> type = row.getClass();
                    boolean modern = type.getName().equals("o.getAvailabilityStatus$ComponentActivity");
                    boolean old = type.getName().equals("o.onAdDisplayed$IconCompatParcelizer");
                    Object id = NativeFields.find(type, idField).get(row);
                    String original = (String) NativeFields.find(type, modern ? "d" : "e").get(row);
                    String address = android.net.Uri.decode(String.valueOf(id));
                    int slash = address.indexOf('/');
                    if (!address.isEmpty() && original != null && !original.contains("\n")) {
                        String server = slash > 0 ? address.substring(0, slash) : ExternalBoardGroups.searchServer(id);
                        String path = address.substring(slash + 1).replaceFirst("/+$", "");
                        String group = server == null ? "" : BbsMenuHtml.siteKey(server);
                        String provider;
                        if (group.matches("(?:.*\\.)?5ch\\.(?:io|net)")) provider = "5ch";
                        else if (group.matches("(?:.*\\.)?bbspink\\.com")) provider = "BBSPINK";
                        else provider = server == null ? "" : BbsMenuHtml.siteTitle(server);
                        String folder = ExternalBoardGroups.searchFolder(id);
                        if (server != null && SiteBoardVisibility.loopbackServer(server)) {
                            SiteBoardGateway gateway = SiteBoardGateway.get(context);
                            SiteBoardProtocol.Board board = gateway.boards.get(path);
                            if (board != null) {
                                provider = SiteBoardMenuProtocol.title(board.kind);
                                if (folder == null) folder = gateway.folders.get(path);
                            }
                        }
                        if (folder == null || folder.equals(provider)) folder = path;
                        String breadcrumb = provider.isEmpty() ? folder : folder.isEmpty() ? provider : provider + " › " + folder;
                        String title = original + "\n" + breadcrumb;
                        boolean flag = NativeFields.find(type, old ? "c" : "b").getBoolean(row);
                        if (modern) replacement = type.getConstructor(String.class, id.getClass(), int.class, boolean.class)
                                .newInstance(title, id, NativeFields.find(type, "e").getInt(row), flag);
                        else replacement = type.getConstructor(String.class, id.getClass(), byte.class, boolean.class)
                                .newInstance(title, id, NativeFields.find(type, old ? "b" : "c").getByte(row), flag);
                    }
                } catch (Exception unavailable) { /* Keep the original display row. */ }
            }
            if (replacement != row && result == null) result = new ArrayList<>(input.subList(0, index));
            if (result != null) result.add(replacement);
        }
        return result == null ? input : result;
    }

    private static String boardResultField(String type) {
        switch (type) {
            case "o.onAdDisplayed$IconCompatParcelizer":
            case "o.getAvailabilityStatus$ComponentActivity": return "a";
            case "o.Yy2$RemoteActionCompatParcelizer": return "d";
            default: return "";
        }
    }
    public static void menu(Object fragment,Menu menu){
        if(menu==null)return;Activity a=Haiagaru.toolbarActivity(fragment);if(a==null)return;
        final int itemId=0x4847387;MenuItem item=menu.findItem(itemId);
        String query=DISPLAY_QUERY.get(a);boolean visible=enabled(a)&&query!=null&&query.equals(filterText(homeToolbar(fragment,a)));
        if(item==null&&visible){item=menu.add(0,itemId,menu.size(),"全板検索を最新に更新");item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);}
        if(item!=null){item.setVisible(visible);item.setOnMenuItemClickListener(v->{String q=DISPLAY_QUERY.get(a);if(q!=null)start(a,fragment,q);return true;});}
    }
    public static Object overrideRow(Object original){Object replacement=OVERRIDE.get();return replacement==null?original:replacement;}
    public static boolean legacyClick(Object fragment,ListView list,int position){
        if(Boolean.TRUE.equals(BYPASS.get())||list==null||position<0||position>=list.getCount())return false;
        return click(fragment,list.getItemAtPosition(position));
    }
    public static boolean click(Object fragment,Object row){
        if(Boolean.TRUE.equals(BYPASS.get()))return false;
        if(HiddenDroppedThreads.timeHeading(row)
                && "jp.syoboi.a2chMate.ui.home.HomeFragment".equals(fragment.getClass().getName())
                && HomeBoardMultiSelect.selectBoard(fragment,row))return true;
        if(HomeThreadOrder.toggleCategory(fragment,row))return true;
        Activity a=Haiagaru.toolbarActivity(fragment);if(a==null)return false;
        try{
            Type t=type(a);if(!t.row.isInstance(row))return false;
            String kind=((Enum<?>)t.enumField.get(row)).name();if(!"FF2CH".equals(kind)){LEGACY_GLOBAL_QUERY.remove(fragment);DISPLAYED.remove(a);DISPLAY_QUERY.remove(a);return false;}
            String query=(String)t.queryField.get(row);
            if (searchHome226(fragment)) LEGACY_GLOBAL_QUERY.put(fragment,query);
            if(!enabled(a))return false;
            Action action=ACTIONS.get(row);
            if(action!=null&&action.id!=null){show(a,fragment,action.id);return true;}
            GlobalTitleSearchService.Job running=GlobalTitleSearchService.running(query);
            if(running!=null){if(partial(a))show(a,fragment,running.id);else Toast.makeText(a,"検索中です。完了すると通知します。",0).show();return true;}
            String saved=history(a)?GlobalSearchResults.latest(a,query):null;
            if(saved!=null)show(a,fragment,saved);
            else start(a,fragment,query);
            return true;
        }catch(Exception error){android.util.Log.w("HaiagaruSearch","Cannot start background search",error);return false;}
    }

    private static boolean searchHome226(Object fragment) {
        return "jp.syoboi.a2chMate.fragment.HomeFragment".equals(fragment.getClass().getName());
    }

    static boolean refreshVisibleSearch(Object fragment, int action) {
        if (action != 5 || fragment == null || !searchHome226(fragment)) return false;
        String query = LEGACY_GLOBAL_QUERY.get(fragment);
        if (query == null || query.isEmpty()) return false;
        Activity activity = Haiagaru.toolbarActivity(fragment);
        if (activity == null) return false;
        try {
            if (!query.equals(filterText(homeToolbar(fragment, activity)))) {
                LEGACY_GLOBAL_QUERY.remove(fragment);
                return false;
            }
            nativeOpen(fragment, query);
            return true;
        } catch (Exception error) {
            android.util.Log.w("HaiagaruSearch", "Cannot refresh current search", error);
            return false;
        }
    }
    private static void start(Activity a,Object fragment,String query){
        // Ask once from the user action; denied permission never silently claims completion delivery.
        if(Build.VERSION.SDK_INT>=33&&a.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},0x4837);
            Toast.makeText(a,"検索を開始します。通知を許可すると完了をお知らせできます。",1).show();
        }
        GlobalTitleSearchService.launch(a,query);
        if(partial(a)){
            MAIN.postDelayed(()->{GlobalTitleSearchService.Job running=GlobalTitleSearchService.running(query);
                if(running!=null&&!a.isFinishing()&&partial(a))show(a,fragment,running.id);},200);
        }
        Toast.makeText(a,"バックグラウンドで検索します。途中結果と完了は通知から開けます。",1).show();
    }
    static Intent intent(Context c,String id){
        return new Intent().setClassName(c,"jp.syoboi.a2chMate.activity.HomeActivity").setAction("app.haiagaru.SHOW_GLOBAL_SEARCH")
            .setData(android.net.Uri.parse("haiagaru-search://result/"+id)).putExtra(EXTRA,id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
    }
    public static void resumed(Object fragment){
        Activity a=Haiagaru.toolbarActivity(fragment);if(a==null)return;
        HOMES.removeIf(ref->ref.get()==null||ref.get()==fragment);HOMES.add(new WeakReference<>(fragment));
        BrowsingHistory.legacyHomeResumed(fragment);
        HomeBoardFoldLabels.attach(fragment);
        String id=a.getIntent().getStringExtra(EXTRA);
        if(id!=null){a.getIntent().removeExtra(EXTRA);show(a,fragment,id);return;}
        // Search progress can finish while the user is reading a result thread.
        // Refresh the visible result list once HOME is resumed, instead of doing
        // that work underneath the thread's pull-to-refresh gesture.
        String query=DISPLAY_QUERY.get(a);
        if(query!=null)MAIN.post(()->refreshNow(query));
    }
    public static void received(Activity activity,Intent intent){
        if(intent==null||!intent.hasExtra(EXTRA)||!"app.haiagaru.SHOW_GLOBAL_SEARCH".equals(intent.getAction()))return;
        activity.setIntent(intent);
        // Some native HOME implementations stay resumed when notification brings them forward.
        MAIN.post(()->{
            for(WeakReference<Object> ref:new ArrayList<>(HOMES)){
                Object fragment=ref.get();
                if(fragment==null||Haiagaru.toolbarActivity(fragment)!=activity)continue;
                try{
                    View root=(View)fragment.getClass().getMethod("getView").invoke(fragment);
                    if(root!=null&&root.isShown()){resumed(fragment);break;}
                }catch(Exception ignored){}
            }
        });
    }
    static void refresh(String query){
        if(Looper.myLooper()!=Looper.getMainLooper()){MAIN.post(()->refresh(query));return;}
        Runnable pending=REFRESHED.remove(query);if(pending!=null)MAIN.removeCallbacks(pending);
        Runnable refresh=()->{REFRESHED.remove(query);refreshNow(query);};
        REFRESHED.put(query,refresh);MAIN.postDelayed(refresh,350);
    }
    private static void refreshNow(String query){
        for(WeakReference<Object> ref:new ArrayList<>(HOMES)){
            Object fragment=ref.get();if(fragment==null)continue;Activity a=Haiagaru.toolbarActivity(fragment);
            if(a==null||a.isFinishing()||!partial(a)||!query.equals(DISPLAY_QUERY.get(a))||!canRefreshVisibleHome(a,fragment))continue;
            try{View root=(View)fragment.getClass().getMethod("getView").invoke(fragment);if(root==null||!root.isShown())continue;
                String current=filterText(homeToolbar(fragment,a));
                if(current==null||!query.equals(current)){DISPLAYED.remove(a);DISPLAY_QUERY.remove(a);continue;}
            }catch(Exception ignored){continue;}
            String id=DISPLAYED.get(a);GlobalTitleSearchService.Job job=GlobalTitleSearchService.byId(id);
            // The last progress callback may have been skipped while a thread
            // was active. Reopen the in-memory completed job, or its saved
            // result, as well as a still-running partial result.
            if(id!=null&&((job!=null&&query.equals(job.query))||history(a)))show(a,fragment,id);
        }
    }
    /** Do not rebuild the background HOME result list while another screen is active. */
    private static boolean canRefreshVisibleHome(Activity activity,Object fragment){
        if(!activity.hasWindowFocus())return false;
        try{
            if(!Boolean.TRUE.equals(fragment.getClass().getMethod("isResumed").invoke(fragment)))return false;
            if(!"jp.syoboi.a2chMate.activity.TabletHomeActivity".equals(activity.getClass().getName()))return true;
            Object page=NativeToolTabs.selectedPage(activity,false);
            if(page==null)return false;
            String version=activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionName;
            String typeField=version.contains("191")?"i":version.contains("226")?"o":"f";
            Object value=NativeFields.find(page.getClass(),typeField).get(page);
            // In split view the HOME pane can remain visible while a thread is
            // selected in the other pane. Updating HOME then competes with the
            // thread adapter on the same UI thread during pull-to-refresh.
            return value instanceof Number&&((Number)value).intValue()!=2;
        }catch(Exception unavailable){
            // If tablet selection cannot be resolved, keep the current reader
            // responsive and let the user reopen/refresh search results later.
            return false;
        }
    }
    private static void show(Activity a,Object fragment,String id){
        DISPLAY_IO.execute(()->{
            try{
                GlobalSearchResults.Result r=GlobalTitleSearchService.result(a,id);
                if(r==null)throw new IOException("保存済みの結果が見つかりません");
                if(r.partial&&GlobalTitleSearchService.running(r.query)!=null&&!partial(a)){
                    MAIN.post(()->Toast.makeText(a,"途中結果の表示はオフです。完了後に開いてください。",1).show());return;
                }
                String endpoint=SiteBoardGateway.get(a).globalSearchUrl(id);
                MAIN.post(()->{if(!a.isFinishing()&&!a.isDestroyed())try{
                    OPEN_QUERIES.put(r.query,endpoint);DISPLAYED.put(a,id);DISPLAY_QUERY.put(a,r.query);nativeOpen(fragment,r.query);a.invalidateOptionsMenu();
                }catch(Exception e){OPEN_QUERIES.remove(r.query);android.util.Log.w("HaiagaruSearch","Cannot show native search results",e);Toast.makeText(a,"全板検索結果を開けませんでした",1).show();}});
            }catch(Exception e){MAIN.post(()->Toast.makeText(a,e.getMessage(),1).show());}
        });
    }
    static boolean viewing(Object provider){return OPEN_PROVIDERS.remove(provider)!=null;}
    public static String url(Object provider,String query,String original){
        String endpoint=OPEN_QUERIES.remove(query);if(endpoint==null)return original;
        OPEN_PROVIDERS.put(provider,endpoint);return endpoint;
    }
    private static void nativeOpen(Object fragment,String query)throws Exception{
        Activity a=Haiagaru.toolbarActivity(fragment);Type type=type(a);Object row=type.make("全板から「"+query+"」を検索",query,"FF2CH");
        BYPASS.set(true);OVERRIDE.set(row);
        try{
            View toolbar = homeToolbar(fragment,a);
            if (!query.equals(filterText(toolbar))) filter(toolbar,query);
            if (searchHome226(fragment)) LEGACY_GLOBAL_QUERY.put(fragment,query);
            if(fragment.getClass().getName().equals("jp.syoboi.a2chMate.ui.home.HomeFragment")){
                Method dispatch=fragment.getClass().getDeclaredMethod("d",type.row.getSuperclass());dispatch.setAccessible(true);dispatch.invoke(fragment,row);
            }else{
                boolean old=fragment.getClass().getName().equals("o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk");
                View root=(View)fragment.getClass().getMethod("getView").invoke(fragment);
                View list=FilterPosition.findListForBinding(root);
                Method dispatch=fragment.getClass().getDeclaredMethod(old?"Wx_":"a",ListView.class,View.class,int.class,long.class);
                dispatch.setAccessible(true);dispatch.invoke(fragment,list,null,0,0L);
            }
        }finally{OVERRIDE.remove();BYPASS.remove();}
    }
    static List<Object> liveHomes() {
        List<Object> fragments = new ArrayList<>();
        for (WeakReference<Object> ref : new ArrayList<>(HOMES)) {
            Object home = ref.get();
            Activity activity = home == null ? null : ownActivity(home);
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) fragments.add(home);
        }
        return fragments;
    }

    static List<Activity> activitiesForLabels(){
        List<Activity> activities=new ArrayList<>();
        for(WeakReference<Object> ref:new ArrayList<>(HOMES)){
            Object home=ref.get();
            Activity activity=home==null?null:ownActivity(home);
            if(activity!=null&&!activity.isFinishing()&&!activity.isDestroyed()&&!activities.contains(activity))activities.add(activity);
        }
        return activities;
    }

    private static Activity ownActivity(Object fragment){
        try{
            return (Activity)fragment.getClass().getMethod("getActivity").invoke(fragment);
        }catch(ReflectiveOperationException unavailable){return null;}
    }
    static boolean hasSearchText(View root){
        String text=filterText(root);
        return text!=null&&!text.trim().isEmpty();
    }

    // BackgroundGlobalSearchPatch adds the query accessor only to these toolbars.
    private static boolean searchToolbar(View view) {
        if (view == null) return false;
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            switch (type.getName()) {
                case "o.r8lambdaBgNelb8wzuneQt5bGzKp1rt5TaY": // 191
                case "o.PAGBannerAd": // 226
                case "o.zzaK": // 242
                    return true;
            }
        }
        return false;
    }

    private static String filterText(View root) {
        if(root==null)return null;
        View cached;
        synchronized(SEARCH_TOOLBARS){
            WeakReference<View> ref=SEARCH_TOOLBARS.get(root);
            cached=ref==null?null:ref.get();
        }
        if(cached!=null && (cached==root || belongsTo(cached,root)))return toolbarText(cached);
        if (searchToolbar(root)) {
            return toolbarText(root);
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child=group.getChildAt(i);
                String found = filterText(child);
                if (found != null) {
                    synchronized(SEARCH_TOOLBARS){
                        WeakReference<View> nested=SEARCH_TOOLBARS.get(child);
                        View toolbar=nested==null?null:nested.get();
                        if(toolbar==null && searchToolbar(child))toolbar=child;
                        if(toolbar!=null)SEARCH_TOOLBARS.put(root,new WeakReference<>(toolbar));
                    }
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean belongsTo(View child,View root){
        for(View current=child;current!=null;){
            if(current==root)return true;
            ViewParent parent=current.getParent();
            current=parent instanceof View?(View)parent:null;
        }
        return false;
    }

    private static String toolbarText(View toolbar){
        try{
            Method accessor;
            synchronized(SEARCH_ACCESSORS){
                accessor=SEARCH_ACCESSORS.get(toolbar.getClass());
                if(accessor==null){
                    accessor=toolbar.getClass().getMethod("haiagaruGlobalSearchQuery");
                    SEARCH_ACCESSORS.put(toolbar.getClass(),accessor);
                }
            }
            Object value=accessor.invoke(toolbar);
            return value instanceof String?(String)value:null;
        }catch(ReflectiveOperationException ignored){return null;}
    }

    private static View homeToolbar(Object fragment, Activity activity) {
        try {
            View root = (View) fragment.getClass().getMethod("getView").invoke(fragment);
            View toolbar = findSearchToolbar(root);
            if (toolbar != null) return toolbar;
        } catch (ReflectiveOperationException ignored) { }
        // A tablet Activity owns several independent search controls.
        return "jp.syoboi.a2chMate.activity.HomeActivity".equals(activity.getClass().getName())
                ? findSearchToolbar(activity.getWindow().getDecorView()) : null;
    }

    private static View findSearchToolbar(View view) {
        if (view == null || !view.isShown()) return null;
        if (searchToolbar(view)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findSearchToolbar(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
    private static EditText input(View root){
        if(root instanceof EditText)return (EditText)root;
        if(root instanceof ViewGroup){ViewGroup group=(ViewGroup)root;for(int i=0;i<group.getChildCount();i++){EditText text=input(group.getChildAt(i));if(text!=null)return text;}}
        return null;
    }
    private static boolean filter(View root,String query){
        if (searchToolbar(root)) try{Method method=root.getClass().getMethod("setFilter",CharSequence.class);
            // Open the original search input and dispatch its TextWatcher. setFilter alone
            // only paints the toolbar and does not change the HOME model's search query.
            for(Method show:root.getClass().getDeclaredMethods())if(show.getReturnType()==void.class&&Arrays.equals(show.getParameterTypes(),new Class<?>[]{boolean.class,boolean.class})){show.setAccessible(true);show.invoke(root,true,false);break;}
            EditText edit=input(root);if(edit!=null&&!query.contentEquals(edit.getText()))edit.setText(query);
            method.invoke(root,query);return true;
        }catch(ReflectiveOperationException ignored){}
        return false;
    }
    private GlobalSearchHome(){}
}
