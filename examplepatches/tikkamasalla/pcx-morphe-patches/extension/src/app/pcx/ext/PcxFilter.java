package app.pcx.ext;

import android.util.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/** Component-level filters called from patched smali (no references to obfuscated app classes). */
public final class PcxFilter {
    private static final String TAG = "PCXFILTER";
    /**
     * Home keeps only these component types: the owner's "My Shop" regulars carousel, plus the FUNCTIONAL types that show the account's own
     * live data if the server ever sends them on Home (none of them appeared in the 25-component Home layouts logged so far):
     *  liveNotificationsCarouselComponent: live order notifications / tracking ("last updated"),
     *  dynamicFulfillmentComponent: pickup/delivery time-slot and reservation block,
     *  pointsDashboardCardComponent, offerFeedHeaderComponent: PC Optimum points balance and loaded-offers header,
     *  alertComponent: service/account alerts,
     *  reorderableItemsListComponent, bookmarksCarousel, shoppingListItemListComponent: the owner's own reorder, saved and list items.
     * Everything else (menu tiles, product carousels of suggestions, banners, spotlights, media ads, firework) is dropped.
     */
    private static final java.util.Set<String> HOME_KEEP = new java.util.HashSet<>(java.util.Arrays.asList(
        "stackedProductCarouselComponent",
        "liveNotificationsCarouselComponent",
        "dynamicFulfillmentComponent",
        "pointsDashboardCardComponent",
        "offerFeedHeaderComponent",
        "alertComponent",
        "reorderableItemsListComponent",
        "bookmarksCarousel",
        "shoppingListItemListComponent"));
    private static final String MY_SHOP = "stackedProductCarouselComponent";
    /** Providers (sduipage.provider.d instances) that serve the Home page. Marked by the Home view model right before it calls provider.c. */
    private static final WeakHashMap<Object, Boolean> HOME = new WeakHashMap<>();
    /**
     * The provider whose c(...) is running on this thread. d.a(List) (the per-zone dedup, only ever called from c) is static and has no
     * provider, so c's entry hook (beginPage) parks it here and c's exit hook (endPage) clears it. Per thread, never shared.
     */
    private static final ThreadLocal<Object> CURRENT = new ThreadLocal<>();

    /** getId/getData of a UiComponent class. Immutable, published through the ConcurrentHashMap below. */
    private static final class CompAccess {
        final Method getId, getData;
        CompAccess(Method getId, Method getData) { this.getId = getId; this.getData = getData; }
    }
    private static final ConcurrentHashMap<Class<?>, CompAccess> COMP = new ConcurrentHashMap<>();
    /** UiComponentId.getIdentifier() per implementing class (DefaultComponentIds, PcxComponentIds, UiComponentId.NONE, ... each has its own Method). */
    private static final ConcurrentHashMap<Class<?>, Method> IDENT = new ConcurrentHashMap<>();

    static boolean isComponent(Object o) {
        return o != null && o.getClass().getName().endsWith("core.models.UiComponent");
    }

    private static CompAccess access(Object comp) throws Exception {
        Class<?> k = comp.getClass();
        CompAccess a = COMP.get(k);
        if (a == null) {
            a = new CompAccess(k.getMethod("getId"), k.getMethod("getData"));
            COMP.put(k, a);
        }
        return a;
    }

    /** UiComponentId.getIdentifier() of a UiComponent, or null. */
    static String typeOf(Object comp) {
        try {
            Object id = access(comp).getId.invoke(comp);
            if (id == null) return null;
            Class<?> k = id.getClass();
            Method m = IDENT.get(k);
            if (m == null) {
                m = k.getMethod("getIdentifier");
                IDENT.put(k, m);
            }
            return (String) m.invoke(id);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * True for ad slots (media* component types) and for any component whose data says getIsSponsored() == true. A component whose own
     * data holds the plain caption "Sponsored" (the "Featured Products" ad carousels) is dropped too, except Home's kept types and the
     * My Shop carousel, which are never judged by a label.
     */
    public static boolean dropAd(Object comp) {
        try {
            if (!PcxPrefs.sponsored()) return false;
            String type = typeOf(comp);
            if (type != null && type.startsWith("media")) return true;
            Object data = access(comp).getData.invoke(comp);
            if (data == null) return false;
            if (!MY_SHOP.equals(type) && !HOME_KEEP.contains(type) && hasSponsoredLabel(data, 0)) return true;
            try {
                Object s = data.getClass().getMethod("getIsSponsored").invoke(data);
                return Boolean.TRUE.equals(s);
            } catch (NoSuchMethodException e) {
                return false;
            }
        } catch (Throwable t) {
            return false;
        }
    }

    /** Replaces an ArrayList.add that must not happen (the cart's own NEXT_GEN_ON_CART ad slot). */
    public static boolean skip(Collection<Object> c, Object o) {
        return !PcxPrefs.sponsored() && c.add(o);
    }

    /**
     * True if a String field of the component's own data object, or of an object it holds directly (depth <= 2), is exactly "Sponsored"
     * (the caption of ad carousels such as "Featured Products"). Never walks into Collections, arrays or maps, so a container (My Shop,
     * a results grid) is not dropped because one item inside it carries the word.
     */
    private static boolean hasSponsoredLabel(Object o, int depth) {
        if (o == null || depth > 2) return false;
        try {
            for (Class<?> c = o.getClass(); c != null && c.getName().startsWith("com.loblaw"); c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    Object v = f.get(o);
                    if (v instanceof String) {
                        if (((String) v).trim().equalsIgnoreCase("sponsored")) return true;
                    } else if (v != null && v.getClass().getName().startsWith("com.loblaw") && !v.getClass().isEnum()) {
                        if (hasSponsoredLabel(v, depth + 1)) return true;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    /** Called by the Home view model right before it calls provider.c(...): marks THIS provider instance as the Home page's. */
    public static void markHome(Object provider) {
        if (provider == null) return;
        synchronized (HOME) { HOME.put(provider, Boolean.TRUE); }
    }

    private static boolean isHome(Object provider) {
        if (provider == null) return false;
        synchronized (HOME) { return Boolean.TRUE.equals(HOME.get(provider)); }
    }

    /** Called at the start of sduipage.provider.d.c(PageLayout, title): remembers (this thread only) which provider is building. */
    public static void beginPage(Object provider, Object layout, Object title) {
        CURRENT.set(provider);
        StringBuilder sb = new StringBuilder("page title=" + title + " home=" + isHome(provider) + " layout:");
        try {
            if (layout != null) {
                for (Field f : layout.getClass().getDeclaredFields()) {
                    f.setAccessible(true);
                    Object v = f.get(layout);
                    if (v instanceof String) sb.append(' ').append(f.getName()).append('=').append(v);
                }
            }
        } catch (Throwable ignored) { }
        Log.i(TAG, sb.toString());
    }

    /** Called before every return of sduipage.provider.d.c. */
    public static void endPage() {
        CURRENT.remove();
    }

    /** For the static dedup d.a(List), which has no provider: it only runs inside c, so the provider is the one beginPage parked on this thread. */
    public static boolean pageAdd(Collection<Object> c, Object o) {
        return pageAdd(c, o, CURRENT.get());
    }

    /** Weak, identity-based key (lists compare by content and change while they are read, so they cannot key a map themselves). */
    private static final class ListKey extends java.lang.ref.WeakReference<Object> {
        private final int hash;
        ListKey(Object o) { super(o); hash = System.identityHashCode(o); }
        @Override public int hashCode() { return hash; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ListKey)) return false;
            Object mine = get();
            return mine != null && mine == ((ListKey) o).get();
        }
    }

    /** Elements dropped per destination list: what the filters removed while the list was being read. */
    private static final java.util.HashMap<ListKey, Integer> REMOVED = new java.util.HashMap<>();

    private static int removed(Object list) {
        synchronized (REMOVED) {
            Integer n = REMOVED.get(new ListKey(list));
            return n == null ? 0 : n;
        }
    }

    private static void addRemoved(Object list, int n) {
        if (n <= 0) return;
        synchronized (REMOVED) {
            if (REMOVED.size() > 512) {
                java.util.Iterator<ListKey> it = REMOVED.keySet().iterator();
                while (it.hasNext()) if (it.next().get() == null) it.remove();
            }
            ListKey k = new ListKey(list);
            Integer old = REMOVED.get(k);
            REMOVED.put(k, (old == null ? 0 : old) + n);
        }
    }

    /** Called from the add filter (the helper the Moshi list adapter uses) when it refuses an element for list c. */
    public static void dropped(Collection<Object> c) {
        addRemoved(c, 1);
    }

    /** A results grid component's tile list (ProductGridComponentData.productTiles), or null. */
    @SuppressWarnings("unchecked")
    private static java.util.List<Object> gridTiles(Object comp) {
        try {
            if (!"productGridComponent".equals(typeOf(comp))) return null;
            Object data = access(comp).getData.invoke(comp);
            if (data == null) return null;
            Field f = data.getClass().getDeclaredField("productTiles");
            f.setAccessible(true);
            Object v = f.get(data);
            return v instanceof java.util.List ? (java.util.List<Object>) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Search and category pages are a column of product grid components (the app puts an ad banner or a separator between them), each laid out two tiles
     * per row. When the filter removed a sponsored tile from a grid and that leaves an odd count, the last row would show one tile and an empty slot,
     * with a gap before the next grid. Called with the next grid component right before it is added: the half-empty grid just before it moves its tiles
     * to the front of this one and leaves the page, so the products run on without a hole. Only grids the filter itself shortened are touched.
     */
    private static void mergeHalfGrid(java.util.List<Object> page, Object next) {
        try {
            if (page.isEmpty()) return;
            java.util.List<Object> nextTiles = gridTiles(next);
            if (nextTiles == null) return;
            Object prev = page.get(page.size() - 1);
            java.util.List<Object> prevTiles = isComponent(prev) ? gridTiles(prev) : null;
            if (prevTiles == null || prevTiles.size() % 2 == 0) return;
            int gone = removed(prevTiles);
            if (gone == 0) return;
            nextTiles.addAll(0, prevTiles);
            page.remove(page.size() - 1);
            addRemoved(nextTiles, gone);
            Log.i(TAG, "merged a grid left with " + prevTiles.size() + " tile(s) into the next one (" + nextTiles.size() + " tiles)");
        } catch (Throwable t) {
            Log.i(TAG, "merge skipped: " + t);
        }
    }

    /** Replaces ArrayList.add in the provider's component loops: drops everything but My Shop on Home, ad slots everywhere. */
    @SuppressWarnings("unchecked")
    public static boolean pageAdd(Collection<Object> c, Object o, Object provider) {
        if (isComponent(o)) {
            if (dropAd(o)) return false;
            if (isHome(provider) && PcxPrefs.cleanHome() && !HOME_KEEP.contains(typeOf(o))) return false;
            if (hideNotice(o)) return false;
            if (c instanceof java.util.List) mergeHalfGrid((java.util.List<Object>) c, o);
        }
        return c.add(o);
    }


    // ---- product page and category notices (Mod settings: carousels off by default, disclaimers hidden) ----------------------

    private static final java.util.Set<String> PDP_TITLES = new java.util.HashSet<>(java.util.Arrays.asList("related items", "bestsellers", "recently viewed"));

    /**
     * The carousel title among the String fields of a component's data (looking into com.loblaw objects up to depth 3, never into collections):
     * the field names are obfuscated, so the value is what identifies it. Returns the lower-case title or null.
     */
    private static String pdpTitle(Object o, int depth) {
        if (o == null || depth > 3) return null;
        try {
            for (Class<?> c = o.getClass(); c != null && c.getName().startsWith("com.loblaw"); c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    Object v = f.get(o);
                    if (v instanceof String) {
                        String t = ((String) v).trim().toLowerCase(java.util.Locale.ROOT);
                        if (PDP_TITLES.contains(t)) return t;
                    } else if (v != null && v.getClass().getName().startsWith("com.loblaw") && !v.getClass().isEnum()) {
                        String t = pdpTitle(v, depth + 1);
                        if (t != null) return t;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    /**
     * Product page, Compose list of carousels under the product details (Bm.c): true when this component is the "Related Items",
     * "Bestsellers" or "Recently Viewed" carousel and its Mod settings switch is off, so the caller skips drawing it (no gap, the list
     * spaces only what it draws).
     */
    public static boolean hidePdp(Object comp) {
        try {
            if (comp == null) return false;
            String t = pdpTitle(access(comp).getData.invoke(comp), 0);
            String seen = typeOf(comp) + "/" + t;
            if (SEEN_PDP.size() < 40 && SEEN_PDP.add(seen)) Log.i(TAG, "pdp component " + seen);
            if (t == null) return false;
            if (t.equals("related items")) return !PcxPrefs.get(PcxPrefs.RELATED);
            if (t.equals("bestsellers")) return !PcxPrefs.get(PcxPrefs.BESTSELLERS);
            return !PcxPrefs.get(PcxPrefs.RECENT);
        } catch (Throwable ignored) { }
        return false;
    }

    private static final java.util.Set<String> SEEN_PDP = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final String NOTICE = "product availability and prices are subject to change";

    /** The category pages' notice "Product availability and prices are subject to change ..." (a headline component's disclaimer text). */
    private static boolean hideNotice(Object comp) {
        try {
            if (!PcxPrefs.hideDisclaimers()) return false;
            String type = typeOf(comp);
            if (!"headlineComponent".equals(type) && !"longTextComponent".equals(type)) return false;
            Object data = access(comp).getData.invoke(comp);
            if (data == null) return false;
            for (Class<?> c = data.getClass(); c != null && c.getName().startsWith("com.loblaw"); c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType() != String.class) continue;
                    f.setAccessible(true);
                    Object v = f.get(data);
                    if (v instanceof String && ((String) v).trim().toLowerCase(java.util.Locale.ROOT).startsWith(NOTICE)) {
                        Log.i(TAG, "dropped notice component type=" + type);
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    /** BrowseL2Data.getDisclaimerText: the same notice on product listing pages is built by the app from this text. */
    public static String notice(String text) {
        if (text != null && SEEN_PDP.size() < 40 && SEEN_PDP.add("notice/" + text.length())) Log.i(TAG, "disclaimer text (" + text.length() + "): " + text.substring(0, Math.min(70, text.length())));
        return text != null && PcxPrefs.hideDisclaimers() && text.trim().toLowerCase(java.util.Locale.ROOT).startsWith(NOTICE) ? null : text;
    }

    /** End of the product page's item builder (viewmodels.y.n): the "Disclaimer >" row (viewmodels.B) and its separator (viewmodels.r) leave the list. */
    @SuppressWarnings("unchecked")
    public static void pdpItems(Object list) {
        try {
            if (!PcxPrefs.hideDisclaimers() || !(list instanceof java.util.List)) return;
            java.util.List<Object> l = (java.util.List<Object>) list;
            for (int i = l.size() - 1; i >= 0; i--) {
                if (!"com.loblaw.pdp.viewmodels.B".equals(l.get(i).getClass().getName())) continue;
                l.remove(i);
                if (i < l.size() && "com.loblaw.pdp.viewmodels.r".equals(l.get(i).getClass().getName())) l.remove(i);
            }
        } catch (Throwable t) {
            Log.w(TAG, "pdpItems", t);
        }
    }
}
