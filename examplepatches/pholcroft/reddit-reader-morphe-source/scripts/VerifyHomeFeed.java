import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.File;
import java.util.*;

/** Verify the patched feed call sites and reflective bindings in the final 2640091 APK. */
class VerifyHomeFeed {
    static final String HOME = "Lcom/reddit/feeds/home/impl/";
    static final String READER = "Lnet/holcroft/reader/Reader;";
    static final String EVENTS = "Lcom/reddit/feeds/ui/events/";
    static final String SORT = "Lcom/reddit/listing/model/sort/";
    static void check(boolean ok, String detail) {
        if (!ok) throw new AssertionError(detail);
    }
    public static void main(String[] args) throws Exception {
        var apk = DexFileFactory.loadDexContainer(new File(args[0]), null);
        var expected = new HashSet<>(List.of(
                "Lbfy;->a()F",
                EVENTS + "OnClickLink;-><init>(Ljava/lang/String;Ljava/lang/String;ZLo030;Z" +
                        "Lcom/reddit/ads/analytics/ClickLocation;Ln240;Ljava/lang/Integer;I)V",
                "Lcom/reddit/ads/analytics/ClickLocation;->TITLE:Lcom/reddit/ads/analytics/ClickLocation;",
                "Lcom/reddit/feeds/impl/ui/events/OnClickOpenComments;-><init>(" +
                        "Ljava/lang/String;Ljava/lang/String;ZLo030;Ln240;Ljava/lang/Integer;)V",
                "Lvvf0;-><init>(" + SORT + "SortType;" + SORT + "SortTimeFrame;)V",
                "Ld6j;->i:Lvvf0;", "Lvvf0;->a:" + SORT + "SortType;", "Lvvf0;->b:" + SORT + "SortTimeFrame;",
                EVENTS + "sort/OnExternalSortChange;-><init>(Lvvf0;)V",
                EVENTS + "OnFeedRefresh;-><init>(" + EVENTS + "FeedRefreshType;" +
                        EVENTS + "FeedRefreshInteractionMode;I)V",
                "La6j;->a:Z", "Lcom/reddit/profile/ui/screens/SavedPagerScreen;-><init>()V",
                "Lpzo0;->g0(Landroid/content/Context;Lcom/reddit/screen/BaseScreen;Lhhy;)V",
                "Lpkf0;->y(Ljax;Ln12;Z)Ljax;", "Lkwn;->Y(Ljax;FFFF)Ljax;",
                "Lfax;->a:Lfax;", "Ljq40;->B:Luy5;"));
        for (String name : List.of("HOT","NEW","TOP","BEST","CONTROVERSIAL","RISING")) {
            expected.add(SORT + "SortType;->" + name + ":" + SORT + "SortType;");
            expected.add("Lcom/reddit/type/PostFeedSort;->" + name + ":Lcom/reddit/type/PostFeedSort;");
        }
        for (String name : List.of("HOUR","DAY","WEEK","MONTH","YEAR","ALL")) {
            expected.add(SORT + "SortTimeFrame;->" + name + ":" + SORT + "SortTimeFrame;");
            expected.add("Lcom/reddit/type/PostFeedRange;->" + name + ":Lcom/reddit/type/PostFeedRange;");
        }
        var hooks = Map.of(HOME + "ui/a;->invoke", List.of("homeInset","homeBar"),
                "Lcom/reddit/screens/listing/compose/c;->invoke", List.of("sortBar"),
                "Lcom/reddit/feeds/popular/impl/ui/PopularFeedScreen;->d5", List.of("feedInset","sortBar"),
                "Lcom/reddit/feeds/popular/impl/data/paging/a;->n", List.of("popularRange","popularSort"),
                HOME + "data/paging/c;->h", List.of("homeSort","homeSort"),
                HOME + "data/paging/c;->n", List.of("useBestPreload"));
        Set<String> owners = new HashSet<>();
        for (String ref : expected) owners.add(ref.split("->")[0]);
        for (String sig : hooks.keySet()) owners.add(sig.split("->")[0]);
        var actual = new HashMap<String,List<String>>();
        for (var name : apk.getDexEntryNames()) {
            for (var cls : apk.getEntry(name).getDexFile().getClasses()) {
                if (!owners.contains(cls.getType())) continue;
                for (var field : cls.getFields()) expected.remove(field.toString());
                for (var method : cls.getMethods()) {
                    expected.remove(method.toString());
                    var key = cls.getType() + "->" + method.getName();
                    if (!hooks.containsKey(key) || method.getImplementation() == null) continue;
                    for (var ins : method.getImplementation().getInstructions()) {
                        if (ins instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference m
                                && READER.equals(m.getDefiningClass())) {
                            actual.computeIfAbsent(key, k -> new ArrayList<>()).add(m.getName());
                        }
                    }
                }
            }
        }
        check(expected.isEmpty(), "Missing bindings " + expected);
        check(hooks.equals(actual), "Unexpected Home calls " + actual);
        System.out.println("Verified Home, community and Popular bars, refresh, Saved, sort ranges, query, mapper and preload hooks.");
    }
}
