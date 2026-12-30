package app.cleanplaats.extension;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.horizon.android.core.datamodel.CapiAd;
import com.horizon.android.core.datamodel.FeedItem;
import com.horizon.android.core.datamodel.SellerInformation;
import com.horizon.android.core.datamodel.search.SearchParams;
import com.horizon.android.core.datamodel.search.SearchResultItem;
import com.horizon.android.feature.search.search.LrpActivity;
import com.horizon.android.feature.search.search.model.FlexibleSearchResponse;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Runs inside the Marktplaats app and drops unwanted items from the lists the server sends.
 * The rules follow Cleanplaats (https://github.com/Aron220/Cleanplaats).
 *
 * If anything goes wrong the original list is returned, so the app keeps working.
 */
@SuppressWarnings("unused")
public final class ListingFilter {
    private static final String TAG = "Cleanplaats";

    /** Load another page when a page has fewer real listings left than this. */
    private static final int FEW_LISTINGS = 8;
    /** Stop after this many nearly empty pages in a row, so a search can't load forever. */
    private static final int MAX_AUTO_PAGES = 15;

    private static volatile boolean loadMoreWanted;
    private static volatile boolean pageWasFiltered;
    private static volatile boolean loadingMore;
    private static volatile int autoPages;
    /** Changes with every page that is shown and every new search. Only used on the main thread. */
    private static int shownPages;

    // The patches replace the return values of these methods.
    private static boolean hideTopAds() { return false; }
    private static boolean hideDagtoppers() { return false; }
    private static boolean hideBusinessAds() { return false; }
    private static boolean hideStickers() { return false; }
    private static boolean hideReserved() { return false; }
    private static boolean hideBanners() { return false; }
    private static String blockedWords() { return ""; }
    private static String blockedSellers() { return ""; }

    /** Called with every page of search results. */
    public static FlexibleSearchResponse filterSearch(FlexibleSearchResponse response, SearchParams params) {
        pageWasFiltered = false;
        try {
            if (response == null || response.getItems() == null) return response;

            // On a seller's own page all listings are wanted, also when the seller is a business.
            boolean sellerPage = params != null && params.isSoiSearch();
            List<SearchResultItem> items = response.getItems();

            // A top ad is often repeated further down without a label. Same id, same paid ad.
            Set<String> topAdUrns = new HashSet<>();
            if (hideTopAds() && !sellerPage) {
                for (SearchResultItem item : items) {
                    CapiAd ad = item == null ? null : item.getListing();
                    if (ad != null && ad.getAdUrn() != null && isTopAd(item, ad)) topAdUrns.add(ad.getAdUrn());
                }
            }

            String[] words = split(blockedWords());
            String[] sellers = split(blockedSellers());

            List<SearchResultItem> kept = new ArrayList<>(items.size());
            int listings = 0;
            int hidden = 0;
            for (SearchResultItem item : items) {
                if (item == null) continue;
                CapiAd ad = item.getListing();
                if (ad == null) {
                    if (!(hideBanners() && isPromotion(typeOf(item)))) kept.add(item);
                } else if (!sellerPage && isUnwanted(item, ad, topAdUrns, words, sellers)) {
                    hidden++;
                } else {
                    kept.add(item);
                    listings++;
                }
            }

            pageWasFiltered = hidden > 0;
            loadMoreWanted = hidden > 0 && listings < FEW_LISTINGS;
            if (loadMoreWanted && response.getSearchHistograms() != null) {
                Integer found = response.getSearchHistograms().getNumFound();
                if (found != null) PageLoader.loadAhead(found, MAX_AUTO_PAGES - autoPages);
            }
            if (kept.size() == items.size()) return response;

            return new FlexibleSearchResponse(kept, response.getSearchHistograms(), response.getBigViewAllowed(),
                    response.getCorrelationId(), response.getHasErrors(), response.getRecommendCategoryData());
        } catch (Throwable e) {
            Log.w(TAG, "Could not filter the search results", e);
            return response;
        }
    }

    /**
     * When a page has no listings, the app concludes that the results have ended. It sets the total to 0
     * (first page) or to the number of listings shown (later pages), and then never loads another page.
     * That is wrong when the listings were only hidden here.
     */
    public static Integer totalResults(Integer shown, Integer found) {
        return pageWasFiltered && found != null ? found : shown;
    }

    /** Called with every page of the homepage feeds. */
    public static List<FeedItem> filterFeed(List<FeedItem> items) {
        try {
            if (items == null) return null;
            String[] words = split(blockedWords());

            List<FeedItem> kept = new ArrayList<>(items.size());
            for (FeedItem item : items) {
                if (item == null) continue;
                String urn = item.getUrn();
                // Paid business listings have an id starting with 'a', normal listings with 'm'.
                if (hideBusinessAds() && urn != null && urn.startsWith("a")) continue;
                if (containsAny(item.getTitle(), words)) continue;
                kept.add(item);
            }
            // The feed shows an error when it is empty.
            return kept.isEmpty() ? items : kept;
        } catch (Throwable e) {
            Log.w(TAG, "Could not filter the feed", e);
            return items;
        }
    }

    /** Called when the user starts a search, or changes the filters or the sort order. */
    public static void onNewSearch() {
        shownPages++;
        autoPages = 0;
        loadMoreWanted = false;
        loadingMore = false;
    }

    /**
     * Called when a page of results is shown. The app only loads the next page when the user scrolls,
     * which is impossible when (almost) everything on a page was hidden.
     */
    public static void onResultsShown(LrpActivity activity, boolean hasMorePages) {
        shownPages++;
        // The map gets its listings in another way.
        boolean wanted = loadMoreWanted && !activity.k0();
        loadMoreWanted = false;
        loadingMore = wanted && hasMorePages && autoPages < MAX_AUTO_PAGES;
        if (!loadingMore) {
            autoPages = 0;
            return;
        }
        autoPages++;
        loadMore(activity, shownPages, 0);
    }

    /** The app refuses to load a page until it is done with the previous one, which is almost immediately. */
    private static void loadMore(final LrpActivity activity, final int shownPage, final int attempt) {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (shownPage != shownPages || activity.isFinishing() || activity.isDestroyed()) return;
                    if (!activity.cleanplaatsLoadMore() && attempt < 200) loadMore(activity, shownPage, attempt + 1);
                } catch (Throwable e) {
                    Log.w(TAG, "Could not load the next page", e);
                }
            }
        }, attempt == 0 ? 0 : 50);
    }

    /** Whether to show the "no results" text when the list is empty. Not while the next page is on its way. */
    public static boolean showNoResults() {
        return !loadingMore;
    }

    private static boolean isUnwanted(SearchResultItem item, CapiAd ad, Set<String> topAdUrns,
                                      String[] words, String[] sellers) {
        if (hideTopAds() && (isTopAd(item, ad) || topAdUrns.contains(ad.getAdUrn()))) return true;
        if (hideDagtoppers() && "DAGTOPPER".equals(String.valueOf(ad.getRankingLabel()))) return true;
        if (hideBusinessAds() && ad.isAdmarktAd()) return true;
        if (hideStickers() && hasSticker(ad)) return true;
        if (hideReserved() && ad.isReserved()) return true;
        if (words.length > 0 && (containsAny(ad.getTitle(), words) || containsAny(ad.getDescription(), words))) return true;
        if (sellers.length > 0) {
            SellerInformation seller = ad.getSellerInformation();
            String name = seller == null || seller.name == null ? "" : seller.name.trim();
            for (String blocked : sellers) if (blocked.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    private static boolean isTopAd(SearchResultItem item, CapiAd ad) {
        return "icasTopBlockListing".equals(typeOf(item))
                || "TOPADVERTENTIE".equals(String.valueOf(ad.getRankingLabel()));
    }

    /** An "opvalsticker" is a paid text on the listing, "Moet nu weg" is a separate paid label. */
    private static boolean hasSticker(CapiAd ad) {
        String sticker = ad.getMicroTip();
        if (sticker != null && !sticker.trim().isEmpty()) return true;
        List<String> traits = ad.getAdTraits();
        if (traits != null) for (String trait : traits) if ("URGENCY".equalsIgnoreCase(trait)) return true;
        return false;
    }

    private static boolean isPromotion(String type) {
        switch (type) {
            case "srpHeaderNativeAd":
            case "srpListNativeAd":
            case "displayBanner":
            case "similarItems":
            case "lrpDisclaimer":
            case "shippingPromotion":
            case "genAiPromotion":
                return true;
            default:
                return false;
        }
    }

    private static String typeOf(SearchResultItem item) {
        String type = item.getItemType() == null ? null : item.getItemType().getValue();
        return type == null ? "" : type;
    }

    private static String[] split(String list) {
        List<String> parts = new ArrayList<>();
        for (String part : list.split(",")) {
            String trimmed = part.trim().toLowerCase(Locale.ROOT);
            if (!trimmed.isEmpty()) parts.add(trimmed);
        }
        return parts.toArray(new String[0]);
    }

    private static boolean containsAny(String text, String[] words) {
        if (text == null || words.length == 0) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        for (String word : words) if (lower.contains(word)) return true;
        return false;
    }
}
