package app.morphe.extension.chmate;

import android.content.Context;
import android.content.SharedPreferences;
import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/** Exact normal-home hooks; the recent-thread popup does not enter these hooks. */
public final class BrowsingHistory {
    private static volatile Context context;
    private static final String PREFS = "io.github.areteruhiro.chmate.haiagaru.ui-config";
    private static final List<Display> displays=new ArrayList<>();
    // Updated even while the differ is still committing a previous submission.
    private static final Map<Object,Display> modernSubmissions=new java.util.WeakHashMap<>();
    private static final Map<Integer,Integer> orderRevisions=new java.util.HashMap<>();
    private static final List<Legacy> legacyFragments=new ArrayList<>();
    private static final Map<Object,Map<String,List<?>>> foldSources=new java.util.WeakHashMap<>();
    private static final ThreadLocal<Boolean> folding=new ThreadLocal<>();
    private static final ThreadLocal<Object> projectedNotification=new ThreadLocal<>();
    private static final Map<Object, SearchDisplay> searchDisplays=new java.util.WeakHashMap<>();
    private static final Map<Object, ModernSearchDisplay> modernSearchDisplays=new java.util.WeakHashMap<>();
    private static final Map<Object, List<?>> notificationRows=new java.util.WeakHashMap<>();
    private static final class SearchDisplay {
        final String query; final List<?> rows;
        SearchDisplay(String query,List<?> rows){this.query=query;this.rows=new ArrayList<>(rows);}
    }
    private static final class ModernSearchDisplay {
        final String query; final List<?> rows;
        ModernSearchDisplay(String query,List<?> rows){this.query=query;this.rows=rows;}
    }
    private static final LinkedHashMap<String,DeletedHistory> deletedHistory=new LinkedHashMap<>();
    private static final LinkedHashMap<String,DeletedHistory> archivedThreads=new LinkedHashMap<>();
    private static final ThreadLocal<HistoryDelete> HISTORY_DELETE=new ThreadLocal<>();
    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final class HistoryDelete {
        final Object fragment;final int mode;final long id,visited;final String board;
        HistoryDelete(Object f,int m,long i,String b,long v){fragment=f;mode=m;id=i;board=b;visited=v;}
    }
    private static final class Display {
        final WeakReference<List<Object>> output;List<?> source,expanded;final int mode;
        final int orderRevision; final String query;
        Display(List<Object> o,List<?> s,int m,int orderRevision,String query){
            output=new WeakReference<>(o);source=s;mode=m;this.orderRevision=orderRevision;
            this.query=query;
            expanded=HomeThreadOrder.expandedForDisplay();
        }
    }
    private static final class DisplayRows extends ArrayList<Object> {
        final Display display;
        DisplayRows(List<?> rows, List<?> source, int mode, int revision,String query) {
            super(rows);
            display = new Display(this, source, mode, revision,query);
        }
    }
    private static final class DeletedHistory {
        final long visited,expiresAt;
        DeletedHistory(long v,long expiry){visited=v;expiresAt=expiry;}
    }
    private static final class Legacy {
        final WeakReference<Object> fragment;final int mode;
        Legacy(Object f,int m){fragment=new WeakReference<>(f);mode=m;}
    }
    private BrowsingHistory() { }
    static void initialize(Context value) { context = value.getApplicationContext(); }
    static boolean enabled() { return context != null && prefs().getBoolean("groupBrowsingHistoryByBoard", true); }
    static int days() { return context == null ? 0 : Math.max(0, Math.min(36500, prefs().getInt("browsingHistoryDays", 0))); }
    private static SharedPreferences prefs() { return context.getSharedPreferences(PREFS, 0); }
    private static Field field(Object owner, String name) throws Exception {
        Field value = owner.getClass().getDeclaredField(name); value.setAccessible(true); return value;
    }
    private static int trackedLegacyMode(Object fragment){
        synchronized(legacyFragments){
            for(Legacy entry:legacyFragments)if(entry.fragment.get()==fragment)return entry.mode;
        }
        return HomeThreadOrder.mode(fragment);
    }
    /** Remove a fully deleted thread from every open HOME thread list immediately. */
    public static void nativeThreadDeleted(Object nativeBoard,long threadId){
        if(context==null||nativeBoard==null||threadId<=0)return;
        final String board=nativeBoard.toString();
        if(board.isEmpty())return;
        ArchiveOrigins.consumeHomeArchive(board,threadId);
        long visited=historyVisited(board,threadId);
        // When HOME is not open, a newly loaded stale row still needs a cutoff.
        // A later reopen receives a newer native visit timestamp and is allowed back.
        if(visited<=0)visited=System.currentTimeMillis();
        final long removedVisited=visited;
        final boolean legacy = !"0.8.10.242 dev".equals(RuntimeVersion.get(context));
        // Publish the deletion before a native list callback can deliver its stale snapshot.
        if (legacy) markArchived(board,threadId);
        Runnable update=()->{
            // The native delete caller still holds adapter positions until it
            // returns. Mutating its source in that stack can remove the next
            // row or leave a stale selection after the final starred row.
            if (!legacy) markArchived(board,threadId);
            try{HiddenDroppedThreads.removeRememberedThread(board,threadId,true,legacy);}
            catch(RuntimeException error){Log.w("Haiagaru","Deleted history source update unavailable",error);}
            try{removeDeletedHistoryThread(board,threadId,removedVisited);}
            catch(RuntimeException error){Log.w("Haiagaru","Deleted history display update unavailable",error);}
            // A covered HOME fragment can still own the live adapter in tablet
            // mode and when a separate thread Activity is closing.
            if (legacy) {
                List<Legacy> tracked;
                synchronized (legacyFragments) { tracked = new ArrayList<>(legacyFragments); }
                java.util.IdentityHashMap<Object,Integer> fragments = new java.util.IdentityHashMap<>();
                for (Object fragment : GlobalSearchHome.liveHomes()) fragments.put(fragment, 0);
                for (Legacy entry : tracked) {
                    Object fragment = entry.fragment.get();
                    if (fragment != null) fragments.put(fragment, entry.mode);
                }
                for (Map.Entry<Object,Integer> entry : fragments.entrySet()) {
                    refreshLegacyDeletion(entry.getKey(), entry.getValue());
                }
            } else {
                for (Activity home : GlobalSearchHome.activitiesForLabels()) refreshVisible(home);
            }
        };
        MAIN.post(update);
    }
    static void legacyHomeResumed(Object fragment) {
        if (!legacyHome(fragment)) return;
        if (hasArchivedThreads()) refreshLegacyDeletion(fragment, trackedLegacyMode(fragment));
        if (!fragment.getClass().getName().equals("o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk")) return;
        MAIN.post(() -> {
            int mode = HomeThreadOrder.mode(fragment);
            if (mode == 0) mode = trackedLegacyMode(fragment);
            if (!HiddenDroppedThreads.historyMode(mode)) return;
            try {
                View root = (View) fragment.getClass().getMethod("getView").invoke(fragment);
                if (root == null || !root.isShown() ||
                        !Boolean.TRUE.equals(fragment.getClass().getMethod("isResumed").invoke(fragment))) return;
                java.lang.reflect.Method rebuild = fragment.getClass().getDeclaredMethod("a", int.class, boolean.class);
                rebuild.setAccessible(true);
                rebuild.invoke(fragment, mode, true);
            } catch (ReflectiveOperationException error) {
                Log.w("Haiagaru", "191 browsing history could not be refreshed after returning", error);
            }
        });
    }

    private static boolean legacyHome(Object fragment) {
        if (fragment == null) return false;
        String name = fragment.getClass().getName();
        return name.equals("o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk")
                || name.equals("jp.syoboi.a2chMate.fragment.HomeFragment");
    }

    static List<?> legacyIncomingRows(Object fragment, List<?> rows) {
        if (!hasArchivedThreads()) return rows;
        return withoutArchivedThreads(rows, trackedLegacyMode(fragment), true);
    }

    private static boolean hasArchivedThreads() {
        synchronized (archivedThreads) { return !archivedThreads.isEmpty(); }
    }

    private static void refreshLegacyDeletion(Object fragment, int trackedMode) {
        if (!legacyHome(fragment)) return;
        int mode = HomeThreadOrder.mode(fragment);
        if (mode == 0) mode = trackedMode;
        if (!fullDeleteMode(mode, true)) return;
        prepareLegacy(fragment, mode);
        try {
            boolean old = fragment.getClass().getName().equals("o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk");
            Object adapter = field(fragment, old ? "e" : "i").get(fragment);
            if (!(adapter instanceof BaseAdapter)) return;
            // The reader can close after HOME's last sort. Inspect the actual visible rows,
            // which can differ from the projection or the source kept for a later rebuild.
            Object rows = field(adapter, old ? "j" : "d").get(adapter);
            if (rows instanceof List<?> && withoutArchivedThreads((List<?>)rows, mode, true) != rows) {
                applyLegacy(fragment, mode);
            }
        } catch (Exception error) {
            Log.w("Haiagaru", "Deleted thread HOME refresh unavailable", error);
        }
    }

    private static long historyVisited(String board,long threadId){
        String key=board+"\n"+threadId;long result=0;
        synchronized(displays){
            for(Display display:displays){
                if(!HiddenDroppedThreads.historyMode(display.mode))continue;
                result=Math.max(result,historyVisited(display.source,key));
                List<?> output=display.output.get();if(output!=null)result=Math.max(result,historyVisited(output,key));
            }
        }
        return result;
    }
    private static long historyVisited(List<?> rows,String key){
        if(rows==null)return 0;long result=0;
        for(Object row:rows)if(key.equals(HomeThreadOrder.key(row)))result=Math.max(result,historyVisited(row));
        return result;
    }
    /** Capture the HOME history row before ChMate runs its native swipe removal. */
    public static void nativeHistoryDeleteStart(Object fragment,int position,long threadId){
        HISTORY_DELETE.remove();
        if(fragment==null||threadId<=0||!fragment.getClass().getName().equals("o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk"))return;
        int mode=trackedLegacyMode(fragment);
        if(!HiddenDroppedThreads.historyMode(mode))return;
        String board=null;long visited=0;
        try{
            Object adapter=field(fragment,"e").get(fragment);Object value=field(adapter,"j").get(adapter);
            if(value instanceof List&&position>=0&&position<((List<?>)value).size()){
                Object row=((List<?>)value).get(position);
                if(row!=null&&row.getClass().getName().equals("o.onAdDisplayed$setIcon")){
                    Object id=field(row,"h").get(row);
                    if(id instanceof Number&&((Number)id).longValue()==threadId){Object b=field(row,"g").get(row);if(b!=null)board=b.toString();visited=field(row,"c").getLong(row);}
                }
            }
        }catch(Exception error){Log.w("Haiagaru","HOME history swipe target unavailable",error);}
        if(board==null)board=HiddenDroppedThreads.uniqueHistoryBoard(fragment,threadId);
        HISTORY_DELETE.set(new HistoryDelete(fragment,mode,threadId,board,visited));
    }
    /** Keep the source copy used by refresh hooks in sync after native swipe succeeds. */
    public static void nativeHistoryDeleteResult(Object fragment,int position,long threadId,boolean removed){
        HistoryDelete pending=HISTORY_DELETE.get();HISTORY_DELETE.remove();
        if(!removed||fragment==null||threadId<=0)return;
        boolean matched=pending!=null&&pending.fragment==fragment&&pending.id==threadId;
        int mode=matched?pending.mode:trackedLegacyMode(fragment);
        if(!HiddenDroppedThreads.historyMode(mode))return;
        String board=matched?pending.board:null;
        long visited=matched?pending.visited:0;
        if(board==null)board=HiddenDroppedThreads.uniqueHistoryBoard(fragment,threadId);
        if(board==null){Log.w("Haiagaru","HOME deleted history board could not be resolved; leaving other boards unchanged",null);return;}
        try{
            HiddenDroppedThreads.removeRememberedHistoryThread(board,threadId);
        }catch(Exception error){Log.w("Haiagaru","HOME history source refresh unavailable",error);}
        try{
            HiddenDroppedThreads.removeLiveHistoryThread(fragment,board,threadId);
        }catch(Exception error){Log.w("Haiagaru","HOME history swipe refresh unavailable",error);}
        try{removeDeletedHistoryThread(board,threadId,visited);}
        catch(Exception error){Log.w("Haiagaru","HOME history display-copy refresh unavailable",error);}
        try{applyLegacy(fragment,mode);}
        catch(Exception error){Log.w("Haiagaru","HOME history adapter notification unavailable",error);}
    }
    public static List<?> transform(List<?> input, int mode) {
        mode=HomeThreadOrder.logicalMode(mode);
        return projectModern(input,mode);
    }
    private static List<?> projectModern(List<?> input,int mode) {
        int revision=orderRevision(mode);
        List<?> result=transformValues(input,mode);
        if(input==null)return result;
        // A display-owned copy lets ON/OFF refresh without editing the native model.
        String query=GlobalSearchHome.isModernSearchResult(input)?GlobalSearchHome.queryInRows(input):null;
        DisplayRows copy=new DisplayRows(result,input,mode,revision,query);
        synchronized(displays){
            displays.removeIf(d->d.output.get()==null);
            if(displays.size()>=32)displays.remove(0);
            displays.add(copy.display);
        }
        return copy;
    }
    private static List<?> transformValues(List<?> input,int mode){
        return transformValues(input, mode, null, false);
    }

    private static List<?> transformValues(List<?> input,int mode,HomeThreadOrder.ProjectionBatch batch,boolean legacy){
        boolean search = legacy ? GlobalSearchHome.hasQueryRows(input,null) : GlobalSearchHome.isModernSearchResult(input);
        input=withoutArchivedThreads(GlobalSearchHome.rows(input),mode,legacy);
        if(HiddenDroppedThreads.historyMode(mode))input=withoutRecentlyDeleted(input);
        input=HiddenDroppedThreads.filter(input,mode);
        // HOME search can publish thread rows too. Apply the same per-list
        // visibility scope before taking the search ordering shortcut.
        input=UnreadThreadVisibility.filter(input, mode);
        if (search) return HomeThreadOrder.applyModernSearch(input, mode);
        // Native HOME IDs: 100 = browsing history, 101 = unread, 104 = posted.
        // Never override unread sorting (including its native board-sort option).
        if (input == null || !HiddenDroppedThreads.historyMode(mode) || !enabled()) return HomeThreadOrder.apply(input,mode,batch);
        try {
            BrowsingHistoryOrder.Access<Object> access = new BrowsingHistoryOrder.Access<Object>() {
                @Override public String board(Object row) throws Exception {
                    if (row == null) return null;
                    String name = row.getClass().getName();
                    String board;
                    if (name.equals("o.onAdDisplayed$setIcon")) board = "g";
                    else if (name.equals("o.Yy2$open")) board = "b";
                    else if (name.equals("o.getAvailabilityStatus$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ")) board = "e";
                    else return null;
                    Object id = field(row, board).get(row);
                    if (id == null) throw new IllegalStateException("Missing history BoardID");
                    return id.toString();
                }
                @Override public long visited(Object row) throws Exception {
                    String name = row.getClass().getName();
                    return field(row, name.equals("o.onAdDisplayed$setIcon") ? "c"
                            : name.equals("o.Yy2$open") ? "e" : "d").getLong(row);
                }
            };
            long cutoff = BrowsingHistoryOrder.cutoff(System.currentTimeMillis(), days(), TimeZone.getDefault());
            // Keep ChMate's native relative-time headings on 191/226 too. The
            // flat legacy path used to drop those rows on every refresh.
            List<?> ordered = groupWithinTimeHeadings(input, access, cutoff);
            return HomeThreadOrder.apply(ordered, mode);
        } catch (Exception error) {
            Log.w("Haiagaru", "Browsing history grouping left native list unchanged", error);
            return input;
        }
    }
    private static List<?> groupWithinTimeHeadings(List<?> input, BrowsingHistoryOrder.Access<Object> access,
            long cutoff) throws Exception {
        List<Object> rows = new ArrayList<>(input.size());
        int start = 0;
        Object heading = null;
        for (int i = 0; i <= input.size(); i++) {
            if (i != input.size() && !HiddenDroppedThreads.timeHeading(input.get(i))) continue;
            List<?> section = BrowsingHistoryOrder.arrange(input.subList(start, i), access, cutoff);
            if (!section.isEmpty()) {
                if (heading != null) rows.add(heading);
                rows.addAll(section);
            }
            if (i == input.size()) break;
            heading = input.get(i);
            start = i + 1;
        }
        return rows;
    }
    /** Keep a successful native deletion out of cached display/source copies until it is re-read. */
    static void removeDeletedHistoryThread(String board,long threadId,long visited){
        if(board==null||threadId<=0)return;
        String key=board+"\n"+threadId;long now=System.currentTimeMillis();
        synchronized(deletedHistory){
            deletedHistory.put(key,new DeletedHistory(Math.max(now,visited),now+7L*24*60*60*1000));
            while(deletedHistory.size()>512)deletedHistory.remove(deletedHistory.keySet().iterator().next());
        }
        synchronized(displays){
            displays.removeIf(display->display.output.get()==null);
            for(Display display:displays){
                if(!HiddenDroppedThreads.historyMode(display.mode))continue;
                ArrayList<Object> source=new ArrayList<>(display.source);
                HiddenDroppedThreads.removeHistoryRows(source,board,threadId);
                HiddenDroppedThreads.removeEmptyTimeHeadings(source);
                display.source=source;
                // The 242 AsyncListDiffer may still read the last submission on its worker.
                // Only edit the projection source; the next submission gets a fresh list.
            }
        }
        // Invalidate projections produced before this deletion but not yet submitted.
        synchronized (orderRevisions) {
            for (int mode : new int[]{100, 101, 102, 103, 108, 109}) {
                orderRevisions.put(mode, orderRevisions.getOrDefault(mode, 0) + 1);
                orderRevisions.put(-mode, orderRevisions.getOrDefault(-mode, 0) + 1);
            }
        }
    }
    static void markArchived(String board,long threadId){
        long now=System.currentTimeMillis();
        synchronized(archivedThreads){
            archivedThreads.put(board+"\n"+threadId,new DeletedHistory(now,now+10*60_000L));
            while(archivedThreads.size()>512)archivedThreads.remove(archivedThreads.keySet().iterator().next());
        }
    }
    static boolean fullDeleteMode(int mode, boolean legacy) {
        int screen = HomeThreadOrder.logicalMode(mode);
        return screen == 100 || screen == 101 || screen == 102 || screen == 103
                || screen == 108 || screen == 109 || (legacy && screen == 104);
    }
    static List<?> withoutArchivedThreads(List<?> rows,int mode,boolean legacy){
        // In legacy post history the thread summary uses a thread row. Sent posts
        // and drafts have separate row types without a HomeThreadOrder thread key.
        if(rows==null||!fullDeleteMode(mode,legacy))return rows;
        synchronized(archivedThreads){
            if(archivedThreads.isEmpty())return rows;
            long now=System.currentTimeMillis();
            archivedThreads.entrySet().removeIf(e->now>=e.getValue().expiresAt);
            if(archivedThreads.isEmpty())return rows;
            List<Object> kept=null;
            for(int i=0;i<rows.size();i++){
                Object row=rows.get(i);
                if(archivedRow(row)){
                    if(kept==null)kept=new ArrayList<>(rows.subList(0,i));
                }else if(kept!=null)kept.add(row);
            }
            if(kept!=null&&HomeThreadOrder.logicalMode(mode)==104)HiddenDroppedThreads.removeEmptyPostHeadings(kept);
            if(kept!=null&&HiddenDroppedThreads.historyMode(mode))HiddenDroppedThreads.removeEmptyTimeHeadings(kept);
            return kept==null?rows:kept;
        }
    }

    private static boolean archivedRow(Object row) {
        DeletedHistory deletion=archivedThreads.get(HomeThreadOrder.key(row));
        return deletion!=null&&historyVisited(row)<=deletion.visited;
    }

    private static List<?> withoutRecentlyDeleted(List<?> rows){
        if(rows==null)return null;
        long now=System.currentTimeMillis();
        synchronized(deletedHistory){
            java.util.Iterator<Map.Entry<String,DeletedHistory>> iterator=deletedHistory.entrySet().iterator();
            while(iterator.hasNext())if(now>=iterator.next().getValue().expiresAt)iterator.remove();
            if(deletedHistory.isEmpty())return rows;
            java.util.HashSet<String> reopened=new java.util.HashSet<>();
            for(Object row:rows){
                String key=HomeThreadOrder.key(row);DeletedHistory deleted=key==null?null:deletedHistory.get(key);
                if(deleted!=null&&historyVisited(row)>deleted.visited)reopened.add(key);
            }
            for(String key:reopened)deletedHistory.remove(key);
            if(deletedHistory.isEmpty())return rows;
            ArrayList<Object> kept=null;
            for(int index=0;index<rows.size();index++){
                Object row=rows.get(index);String key=HomeThreadOrder.key(row);
                if(key!=null&&deletedHistory.containsKey(key)){
                    if(kept==null){kept=new ArrayList<>(rows.size());for(int i=0;i<index;i++)kept.add(rows.get(i));}
                }else if(kept!=null)kept.add(row);
            }
            if(kept!=null)HiddenDroppedThreads.removeEmptyTimeHeadings(kept);
            return kept==null?rows:kept;
        }
    }
    private static long historyVisited(Object row){
        if(row==null)return 0;
        try{
            String name=row.getClass().getName();
            String field=name.equals("o.onAdDisplayed$setIcon")?"c":name.equals("o.Yy2$open")?"e"
                    :name.equals("o.getAvailabilityStatus$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ")?"d":null;
            return field==null?0:field(row,field).getLong(row);
        }catch(Exception ignored){return 0;}
    }
    /** Run only after the exact legacy home-sort method has completed. */
    public static void applyLegacy(Object fragment, int mode) {
        applyLegacy(fragment, mode, null);
    }

    private static void applyLegacy(Object fragment, int mode, Set<Object> notified) {
        if (fragment == null) return;
        int selectedMode=HomeThreadOrder.mode(fragment);
        if(selectedMode!=0)mode=selectedMode;
        prepareLegacy(fragment, mode);
        try {
            boolean legacy191 = fragment.getClass().getName().equals("o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk");
            Object adapter = field(fragment, legacy191 ? "e" : "i").get(fragment);
            if (!(adapter instanceof BaseAdapter) || (notified != null && !notified.add(adapter))) return;
            boolean repeatProjection = true;
            try{repeatProjection = !filterLegacyAdapter(adapter, fragment, mode, true);}
            catch(Exception error){Log.w("Haiagaru","Normal history rows could not be rebuilt after refresh",error);}
            finally{notifyLegacy((BaseAdapter) adapter, repeatProjection);}
            // Legacy HOME can replace the ListView after the fragment has resumed.
            HomeBoardFoldLabels.ensureAttached(fragment);
        } catch (Exception error) {
            Log.w("Haiagaru", "Normal history adapter left unchanged", error);
        }
    }

    private static void notifyLegacy(BaseAdapter adapter, boolean repeatProjection) {
        if (repeatProjection) {
            adapter.notifyDataSetChanged();
            return;
        }
        Object previous = projectedNotification.get();
        projectedNotification.set(adapter);
        try { adapter.notifyDataSetChanged(); }
        finally {
            if (previous == null) projectedNotification.remove();
            else projectedNotification.set(previous);
        }
    }

    private static boolean ordinaryLegacyThreadList(int mode) {
        if (HomeThreadOrder.logicalMode(mode) != 102 || HiddenDroppedThreads.active(mode)) return false;
        synchronized (archivedThreads) { return archivedThreads.isEmpty(); }
    }

    /** Set scope before native sorting/notifying, including leaving the target tabs. */
    public static void prepareLegacy(Object fragment, int mode) {
        if (fragment == null) return;
        synchronized(legacyFragments){
            legacyFragments.removeIf(e->e.fragment.get()==null||e.fragment.get()==fragment);
            if(legacyFragments.size()>=16)legacyFragments.remove(0);
            legacyFragments.add(new Legacy(fragment,mode));
        }
    }
    private static boolean sameRows(List<?> a,List<?> b){
        if(a==null||b==null||a.size()!=b.size())return false;
        java.util.Iterator<?> it=b.iterator();for(Object row:a)if(row!=it.next())return false;
        return true;
    }
    private static boolean filterLegacyAdapter(Object adapter,Object fragment,int mode,boolean group) throws Exception {
            boolean legacy191 = adapter.getClass().getName().equals("o.r8lambdaXZREaGE4vvLAA2ZOtsKBd3knAPA");
            String visibleField=legacy191?"j":"d";
            Object visible=field(adapter,visibleField).get(adapter);
            if(!group && visible instanceof List<?> && sameRows((List<?>)visible,notificationRows.get(adapter)))return true;
            String query=GlobalSearchHome.visibleQuery(fragment);
            SearchDisplay saved=searchDisplays.get(adapter);
            if(query==null || saved!=null&&!query.equals(saved.query))searchDisplays.remove(adapter);
            if(query!=null && saved!=null && query.equals(saved.query) && visible instanceof List<?>
                    && !GlobalSearchHome.hasQueryRows((List<?>)visible,query)){
                // HOME sorting can publish the unfiltered model before the native search
                // filter finishes. Keep the last matching display until it publishes.
                field(adapter,visibleField).set(adapter,visible.getClass().getConstructor(List.class).newInstance(saved.rows));
                return true;
            }
            // 191 getItem/getCount read j. Native b() and Filter.publishResults replace j later.
            String[] fields = legacy191 ? new String[]{"g", "i", "j"} : new String[]{"g", "d"};
            Object[] replacements = new Object[fields.length];
            java.util.IdentityHashMap<Object,Object> processed=new java.util.IdentityHashMap<>();
            java.util.IdentityHashMap<Object,List<?>> expandedCopies=new java.util.IdentityHashMap<>();
            boolean ordinary = ordinaryLegacyThreadList(mode);
            boolean alreadyProjected = group && ordinary;
            HomeThreadOrder.ProjectionBatch batch = ordinary && android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
                    ? new HomeThreadOrder.ProjectionBatch() : null;
            for (int i = 0; i < fields.length; i++) {
                Object original = field(adapter, fields[i]).get(adapter);
                // Native lazy/search adapters may not have populated every cache yet.
                // An absent source cache must not bypass filtering of the visible list.
                if (!(original instanceof List)) {replacements[i]=original;continue;}
                if(processed.containsKey(original)){
                    replacements[i]=processed.get(original);
                    List<?> expanded=expandedCopies.get(original);
                    if(expanded!=null)foldSources.computeIfAbsent(adapter,k->new java.util.HashMap<>()).put(fields[i],expanded);
                    continue;
                }
                List<?> source=HiddenDroppedThreads.source(original,(List<?>)original);
                if (alreadyProjected && GlobalSearchHome.hasNativeSearchRows(
                        Haiagaru.applicationContextForExtension(), source)) alreadyProjected = false;
                // Notification must preserve the native search result/order. The full sort
                // path restores from its source; the final boundary only removes dropped rows.
                List<?> ordered = group ? transformValues(source, mode, batch, true)
                        : HiddenDroppedThreads.active(mode) && HiddenDroppedThreads.target(mode)
                                ? HiddenDroppedThreads.filter((List<?>)original, mode) : source;
                // transformValues already runs both passes for the full sort.
                if(!group){
                    ordered=withoutArchivedThreads(GlobalSearchHome.rows(ordered),mode,true);
                    if(HiddenDroppedThreads.historyMode(mode))ordered=withoutRecentlyDeleted(ordered);
                    ordered = UnreadThreadVisibility.filter(ordered, mode);
                    ordered=GlobalSearchHome.hasQueryRows(ordered,null)
                            ? HomeThreadOrder.applyModernSearch(ordered,mode)
                            : HomeThreadOrder.apply(ordered,mode,batch);
                }
                List<?> expanded=HomeThreadOrder.expandedForDisplay();
                if(expanded!=null)expandedCopies.put(original,expanded);
                if(expanded!=null)foldSources.computeIfAbsent(adapter,k->new java.util.HashMap<>()).put(fields[i],expanded);
                if(ordered==original){replacements[i]=original;processed.put(original,original);continue;}
                replacements[i] = original.getClass().getConstructor(List.class).newInstance(ordered);
                HiddenDroppedThreads.remember(replacements[i],source,mode);
                processed.put(original,replacements[i]);
            }
            for (int i = 0; i < fields.length; i++) field(adapter, fields[i]).set(adapter, replacements[i]);
            Object displayed=field(adapter,visibleField).get(adapter);
            if(displayed instanceof List<?>){
                List<?> rows=(List<?>)displayed;
                if(query!=null && GlobalSearchHome.hasQueryRows(rows,query))searchDisplays.put(adapter,new SearchDisplay(query,rows));
                // Notifications commonly arrive several times in one main-loop turn.
                // Expire this identity snapshot on the next turn so later updates are processed.
                List<?> snapshot=new ArrayList<>(rows);
                notificationRows.put(adapter,snapshot);
                WeakReference<Object> ref=new WeakReference<>(adapter);
                MAIN.post(()->{Object key=ref.get();if(key!=null&&notificationRows.get(key)==snapshot)notificationRows.remove(key);});
            }
            // This flag is consumed only by the notification immediately following the full pass.
            return alreadyProjected && ordinaryLegacyThreadList(mode);
    }
    /** Runs at the final adapter notification boundary; never notifies recursively. */
    public static void beforeLegacyNotify(Object adapter) {
        if(projectedNotification.get()==adapter||Boolean.TRUE.equals(folding.get()))return;
        List<Legacy> tracked; synchronized(legacyFragments){tracked=new ArrayList<>(legacyFragments);}
        for(Legacy entry:tracked){
            Object fragment=entry.fragment.get();if(fragment==null)continue;
            try {
                boolean v191=fragment.getClass().getName().equals("o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk");
                if(field(fragment,v191?"e":"i").get(fragment)!=adapter)continue;
                filterLegacyAdapter(adapter,fragment,entry.mode,false);return;
            }catch(Exception error){Log.w("Haiagaru","HOME notification filter unavailable",error);}
        }
    }
    /** Observe submissions and rerun projections that were created before a completed drag. */
    public static List<?> modernSubmitted(Object differ, List<?> rows) {
        Display display = displayFor(rows);
        if(display!=null && android.os.Looper.myLooper()==android.os.Looper.getMainLooper()){
            String query=display.query;
            ModernSearchDisplay saved=modernSearchDisplays.get(differ);
            if(query!=null && GlobalSearchHome.isVisibleQuery(query)){
                modernSearchDisplays.put(differ,new ModernSearchDisplay(query,rows));
            }else if(query==null && saved!=null && GlobalSearchHome.isVisibleQuery(saved.query)){
                rows=saved.rows;
                display=displayFor(rows);
            }else modernSearchDisplays.remove(differ);
        }else if(display==null)modernSearchDisplays.remove(differ);
        if (display != null && display.orderRevision != orderRevision(display.mode)) {
            rows = projectModern(display.source, display.mode);
            display = displayFor(rows);
        }
        synchronized (modernSubmissions) {
            if (display == null) modernSubmissions.remove(differ);
            else modernSubmissions.put(differ, display);
        }
        return rows;
    }

    private static int orderRevision(int mode) {
        synchronized (orderRevisions) { return orderRevisions.getOrDefault(mode, 0); }
    }

    private static Display displayFor(List<?> rows) {
        return rows instanceof DisplayRows ? ((DisplayRows)rows).display : null;
    }

    private static Display modernDisplay(Object adapter, Integer mode) throws ReflectiveOperationException {
        if (adapter == null || !adapter.getClass().getName().equals("o.ModuleInstallStatusCodes")) return null;
        Object differ = NativeFields.find(adapter.getClass().getSuperclass(), "b").get(adapter);
        Display display;
        synchronized (modernSubmissions) { display = modernSubmissions.get(differ); }
        return display != null && (mode == null || display.mode == mode) ? display : null;
    }

    static List<?> modernOrderSource(View list, int mode) {
        if (list instanceof android.widget.ListView) return null;
        try {
            Object adapter = list.getClass().getMethod("getAdapter").invoke(list);
            Display display = modernDisplay(adapter, mode);
            return display == null ? null : display.source;
        } catch (ReflectiveOperationException unavailable) {
            return null;
        }
    }

    static boolean refreshModernOrder(View list, int mode) {
        if (list instanceof android.widget.ListView) return false;
        try {
            Object adapter = list.getClass().getMethod("getAdapter").invoke(list);
            Display display = modernDisplay(adapter, mode);
            if (display == null) return false;
            synchronized (orderRevisions) { orderRevisions.put(mode, orderRevisions.getOrDefault(mode, 0) + 1); }
            List<?> ordered = projectModern(display.source, mode);
            java.lang.reflect.Method submit = adapter.getClass().getMethod("c", List.class);
            submit.invoke(adapter, ordered);
            return true;
        } catch (ReflectiveOperationException error) {
            Log.w("Haiagaru", "HOME order submission unavailable", error);
            return false;
        }
    }

    private static boolean submitModernFold(View view, int mode) throws ReflectiveOperationException {
        if (view == null) return false;
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (!type.getName().equals("androidx.recyclerview.widget.RecyclerView")) continue;
            Object adapter = view.getClass().getMethod("getAdapter").invoke(view);
            Display current = modernDisplay(adapter, mode);
            if (current == null) return false;
            int revision;
            synchronized (orderRevisions) {
                revision = orderRevisions.getOrDefault(mode, 0) + 1;
                orderRevisions.put(mode, revision);
            }
            List<?> expanded = current.expanded;
            List<?> submission;
            if (expanded == null) {
                submission = projectModern(current.source, mode);
            } else {
                List<?> rows = HomeThreadOrder.refold(expanded, mode);
                DisplayRows folded = new DisplayRows(rows, current.source, mode, revision,current.query);
                folded.display.expanded = expanded;
                submission = folded;
            }
            // Submit at the same boundary as native HOME so the differ sees the
            // new revision and does not replace it with an older projection.
            Object differ = NativeFields.find(adapter.getClass().getSuperclass(), "b").get(adapter);
            java.lang.reflect.Method submit = differ.getClass().getDeclaredMethod("d", List.class, Runnable.class);
            submit.setAccessible(true);
            submit.invoke(differ, submission, null);
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++)
                if (submitModernFold(group.getChildAt(i), mode)) return true;
        }
        return false;
    }

    /** Reapply HOME copies when settings or asynchronously confirmed status change. */
    static void refreshThreadVisibility() {
        synchronized (orderRevisions) {
            for (int mode : new int[]{100, 101, 102, 103, 104, 108, 109})
                orderRevisions.put(mode, orderRevisions.getOrDefault(mode, 0) + 1);
        }
        for (Activity home : GlobalSearchHome.activitiesForLabels()) refreshVisible(home);
    }

    static void refreshVisible(Activity activity){
        Set<Object> notified = Collections.newSetFromMap(new IdentityHashMap<>());
        List<Legacy> legacy;synchronized(legacyFragments){legacy=new ArrayList<>(legacyFragments);}
        for(Legacy entry:legacy){
            Object f=entry.fragment.get();if(f==null)continue;
            try{
                if(Boolean.TRUE.equals(f.getClass().getMethod("isAdded").invoke(f))
                        &&f.getClass().getMethod("getActivity").invoke(f)==activity)applyLegacy(f,entry.mode,notified);
            }catch(Exception error){Log.w("Haiagaru","HOME display refresh unavailable",error);}
        }
        if(activity!=null&&activity.getWindow()!=null)notifyLists(activity.getWindow().getDecorView(), notified);
    }
    /** A heading tap only projects existing ordered rows; no NG/DB checks or sorting. */
    static void refreshCategory(Object fragment,Activity activity,int mode){
        try{
            boolean legacy=fragment.getClass().getName().equals("o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk")
                    ||fragment.getClass().getName().equals("jp.syoboi.a2chMate.fragment.HomeFragment");
            if(legacy){
                Object adapter=field(fragment,fragment.getClass().getName().startsWith("o.")?"e":"i").get(fragment);
                Map<String,List<?>> sources=foldSources.get(adapter);
                if(sources==null){applyLegacy(fragment,mode);return;}
                for(Map.Entry<String,List<?>> entry:sources.entrySet()){
                    Field target=field(adapter,entry.getKey());Object original=target.get(adapter);
                    if(!(original instanceof List))continue;
                    List<?> rows=HomeThreadOrder.refold(entry.getValue(),mode);
                    Object replacement=original.getClass().getConstructor(List.class).newInstance(rows);
                    HiddenDroppedThreads.remember(replacement,HiddenDroppedThreads.source(original,(List<?>)original),mode);
                    target.set(adapter,replacement);
                }
                folding.set(true);
                try{((BaseAdapter)adapter).notifyDataSetChanged();}finally{folding.remove();}
            }else if (!submitModernFold((View)fragment.getClass().getMethod("getView").invoke(fragment), mode)) {
                refreshVisible(activity);
            }
        }catch(Exception error){Log.w("Haiagaru","HOME heading projection unavailable",error);refreshVisible(activity);}
    }
    private static void notifyLists(View view, Set<Object> notified){
        try{
            Object adapter=null;
            if(view instanceof AdapterView)adapter=((AdapterView<?>)view).getAdapter();
            else for(Class<?> c=view.getClass();c!=null;c=c.getSuperclass())if(c.getName().equals("androidx.recyclerview.widget.RecyclerView")){
                adapter=view.getClass().getMethod("getAdapter").invoke(view);break;
            }
            if(adapter instanceof android.widget.WrapperListAdapter)adapter=((android.widget.WrapperListAdapter)adapter).getWrappedAdapter();
            // Legacy HOME adapters were handled by applyLegacy above. Notifying every
            // adapter in the window also refreshes unrelated screens and reenters filters.
            if (!(adapter instanceof BaseAdapter) && adapter != null
                    && adapter.getClass().getName().equals("o.ModuleInstallStatusCodes") && notified.add(adapter)) {
                Display display = modernDisplay(adapter, null);
                if (display != null) {
                    List<?> next = projectModern(display.source, display.mode);
                    List<?> submitted = display.output.get();
                    if (submitted == null || !submitted.equals(next)) {
                        Object differ = NativeFields.find(adapter.getClass().getSuperclass(), "b").get(adapter);
                        java.lang.reflect.Method submit = differ.getClass().getDeclaredMethod("d", List.class, Runnable.class);
                        submit.setAccessible(true);
                        submit.invoke(differ, next, null);
                    }
                }
            }
        }catch(Exception error){Log.w("Haiagaru","HOME adapter notification unavailable",error);}
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)notifyLists(group.getChildAt(i), notified);}
    }
}
