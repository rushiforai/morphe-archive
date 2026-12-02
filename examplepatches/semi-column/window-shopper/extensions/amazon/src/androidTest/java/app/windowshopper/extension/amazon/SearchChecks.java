package app.windowshopper.extension.amazon;

import android.app.Activity;
import android.app.Dialog;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Switch;
import android.widget.ViewSwitcher;
import androidx.webkit.WebViewFeature;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class SearchChecks extends Instrumentation {
    private final CountDownLatch done = new CountDownLatch(1);
    private final AtomicReference<String> result = new AtomicReference<>("FAIL: WebView check timed out");
    private WebView web;
    private Search.Viewport content;
    private FrameLayout viewport;
    private Activity host;
    private volatile int phase;
    private String loading;
    private boolean checking;
    private static final int TIMING_BASELINE = 5;
    private static final String URL = "https://www.amazon.in/s?k=fixture";
    private static final String TIMING_HTML = """
        <!doctype html><html><head><script>
        window.frames=0;window.visibleAdFrames=0;window.visibleTrayFrames=0;window.organicFrames=0;window.loadingFrames=0;
        function visible(id) {
          const el=document.getElementById(id);
          return el && el.getBoundingClientRect().height>0 && getComputedStyle(el).visibility==='visible';
        }
        function sample() {
          window.frames++;
          if(document.readyState==='loading')window.loadingFrames++;
          if(['initial-ad','initial-widget','lazy-widget','initial-brand-video','lazy-brand-video',
              'home-display','home-streamed','home-lazy'].some(visible))
            window.visibleAdFrames++;
          if(visible('subcategories'))window.visibleTrayFrames++;
          if(visible('organic'))window.organicFrames++;
          requestAnimationFrame(sample);
        }
        requestAnimationFrame(sample);
        document.addEventListener('DOMContentLoaded',()=>setTimeout(()=>{
          document.querySelector('.s-main-slot').insertAdjacentHTML('beforeend',
            '<div class="s-result-item" id="lazy-widget"><span class="puis-sponsored-label-text">Sponsored</span></div>' +
            '<div class="s-result-item" id="lazy-brand-video" style="padding:12px">' +
            '<span class="sb-video-creative">sponsored brand video and store products</span></div>');
          document.getElementById('gwm-Deck').insertAdjacentHTML('beforeend',
            '<div class="gwm-widget" id="home-lazy" style="padding:12px">' +
            '<div class="ape-wrapper" data-cel-widget="adplacements:gateway:lazy">ad</div></div>');
        },0));
        </script></head><body><div id="gwm-Deck">
        <div class="gwm-widget" id="home-display" style="padding:12px">
        <div class="ape-wrapper" cel_widget_id="adplacements:gateway:grid">ad</div></div>
        <div class="_fixture_tile-wrapper_hash" id="home-streamed">creative before sponsorship metadata
        <script src="/window-shopper-test/pause.js?home=1&phase=FIXTURE_PHASE"></script>
        <span class="hybrid-sponsored-label">Sponsored</span></div></div><div class="s-main-slot">
        <div class="s-result-item AdHolder" id="initial-ad">ad</div>
        <div class="s-result-item" id="initial-widget">creative before its sponsored label
        <script src="/window-shopper-test/pause.js?phase=FIXTURE_PHASE"></script>
        <span class="puis-sponsored-label-text">Sponsored</span></div>
        <div class="s-result-item s-widget" id="initial-brand-video" style="padding:12px">
        <span data-component-type="sbv-video-multi-product">sponsored brand video and store products</span></div>
        <div class="s-result-item" id="subcategories">
        <div cel_widget_id="MAIN-SEARCH_TILES-1"><div class="scx-stt">subcategory shortcuts</div></div></div>
        <div class="s-result-item" data-asin="organic" id="organic"><span aria-label="100 ratings">organic</span></div>
        <div class="s-result-item" data-asin="second"><span aria-label="10 ratings">organic</span></div>
        </div><img width="1" height="1" src="/window-shopper-test/slow.gif?phase=FIXTURE_PHASE"></body></html>
        """;
    private static final String SETUP = """
        document.body.innerHTML = '<div class="sf-rib-row"><div class="sf-rib-element" id="native-pill-host">' +
          '<a class="sf-filter-floatbox s-filter-item-recommended" role="button">Most Purchased</a></div></div>' +
          '<div class="a-sheet-web"><button class="a-sheet-close" id="native-close">Close</button>' +
          '<div id="filter-sort"><div class="sf-filter-section"><span data-action="sf-single-select-filter">' +
          '<a class="sf-filter-floatbox" id="native-sort">Featured</a></span></div></div></div>' +
          '<div class="s-main-slot"></div>' +
          '<div id="detail-ad" class="sponsored-products-detail-mobile">ad</div>' +
          '<div id="native-ad" cel_widget_id="sp_phoneapp_detail2">ad</div><div id="organic">keep</div>' +
          '<div id="filters">filters stay</div><div id="other-carousel" class="a-carousel-container">organic carousel</div>' +
          '<div cel_widget_id="MAIN-SEARCH_TILES-99" id="outside-search">outside search stays</div>' +
          '<div class="gwm-widget" id="home-display" style="padding:12px"><div class="ape-wrapper" ' +
          'cel_widget_id="adplacements:gateway:grid"><div class="ape-placement">ad iframe</div>' +
          '<span aria-label="Leave feedback on Sponsored advertisement">Sponsored</span></div></div>' +
          '<div class="mobile-ad-container gwm-widget" id="home-video">video ad and footer</div>' +
          '<div class="gwm-widget-atf mobile-gateway-atf_ad-placements-mobile-wp-dynamic:test" id="home-window">ad</div>' +
          '<div class="a-cardui" id="mixed-home-grid"><div class="_fixture_tile-wrapper_hash" id="home-paid-tile">' +
          '<div>ad product image</div><div class="hybrid-sponsored-label">Sponsored</div></div>' +
          '<div class="_fixture_tile-wrapper_hash" id="home-organic-tile">organic product</div></div>' +
          '<div class="a-carousel-container" id="mixed-home-carousel"><ul>' +
          '<li class="a-carousel-card" id="home-paid-slide">ad product' +
          '<span aria-label="Leave feedback on Sponsored ad">Sponsored</span></li>' +
          '<li class="a-carousel-card" id="home-organic-slide">organic slide</li></ul></div>' +
          '<div class="a-cardui" id="organic-home-card">Sponsored is just a word here</div>' +
          '<div data-feature-name="mobile-dp-ilm" id="product-display" style="padding:12px">' +
          '<div class="ape-wrapper">display banner and feedback</div></div>' +
          '<div class="a-cardui _fixture_multi-bundle-card_hash" id="product-paid-bundle">' +
          '<div class="a-cardui"><div class="p13n-sc-unified-ad-label">' +
          '<span aria-label="Leave feedback on Sponsored ad">Sponsored</span></div></div>' +
          '<button>Add bundle</button></div>' +
          '<div class="celwidget" id="product-brand-video" cel_widget_id="multi-brand-video-mobile_DetailPage_0">' +
          '<video></video><div>brand products</div><span aria-label="Leave feedback on Sponsored ad">Sponsored</span></div>' +
          '<div data-feature-name="sponsoredProducts" id="product-paid-shelf">' +
          '<div class="sp_top_divider"><div class="sponsored-products-detail-mobile">sponsored carousel</div></div></div>' +
          '<div class="celwidget" id="organic-product-shelf"><div class="a-carousel-container">organic recommendations</div></div>' +
          '<div class="gwm-widget" id="late-home-card" style="padding:12px"><div id="late-placement">unknown</div></div>' +
          '<button id="buy-now">Buy now</button>';
        const parent = document.querySelector('.s-main-slot');
        parent.innerHTML = '<div class="s-result-item" id="subcategories"><div class="sg-col-inner">' +
          '<div cel_widget_id="MAIN-SEARCH_TILES-1"><span data-component-type="s-tiles-carousel-component">' +
          '<div class="a-carousel-container"><div class="scx-stt">subcategory shortcuts</div></div>' +
          '</span></div></div></div>' +
          '<div class="s-result-item" id="organic-carousel"><div class="a-carousel-container">organic carousel</div></div>' +
          '<div class="s-result-item" id="now-tray"><div cel_widget_id="tez-search-recs-carousel-mobile_loom-mobile-top-slot_0">Now</div></div>';
        const specs = [['small','10 ratings'],['indian','1,23,456 ratings'],
          ['western','123,456 ratings'],['lakh','1.1 lakh ratings'],['million','2M ratings'],
          ['unknown','4.9 out of 5 stars'],['invalid','1,2,3 ratings'],['zero','0 ratings'],
          ['fraction','1.5K ratings'],['decimal','4.5 ratings']];
        for (const [id,label] of specs) {
          const card = document.createElement('div');
          card.className = 's-result-item';
          card.setAttribute('data-asin',id);
          const stars = document.createElement('span');
          stars.setAttribute('aria-label','4.8 out of 5 stars');
          const count = document.createElement('span');
          count.setAttribute('aria-label',label);
          card.append(stars,count);
          parent.appendChild(card);
          if (id === 'small') parent.insertAdjacentHTML('beforeend','<p id="separator">keep</p>');
        }
        parent.insertAdjacentHTML('beforeend',
          '<div class="s-result-item AdHolder" data-asin="ad"><span aria-label="9M ratings"></span></div>' +
          '<div class="s-result-item" data-asin="sponsored"><span class="puis-sponsored-label-text">Sponsored</span></div>' +
          '<div class="s-result-item" data-asin="click-ad"><a href="/sspa/click">ad</a></div>' +
          '<div class="s-result-item" id="brand-ad"><span aria-label="Sponsored ad from Brand">ad</span></div>' +
          '<div class="s-result-item" id="sponsored-widget"><span aria-label="View Sponsored information or leave ad feedback">ad</span></div>' +
          '<div class="s-result-item" id="mixed-widget"><div data-asin="nested-ad" id="nested-ad">' +
          '<span class="puis-sponsored-label-text">Sponsored</span></div><div id="nested-organic">keep</div></div>' +
          '<div class="s-result-item s-widget" id="brand-video-tray" style="padding:12px"><div class="sg-col-inner">' +
          '<div cel_widget_id="MAIN-VIDEO_MULTI_PRODUCT-72"><span data-component-type="sbv-video-multi-product">' +
          '<div>brand header</div><video aria-label="Sponsored video; click to navigate to featured product page."></video>' +
          '<div>store product carousel</div></span></div></div></div>' +
          '<div class="s-result-item" id="brand-class-tray"><span class="sb-video-creative">brand video</span></div>' +
          '<div class="s-result-item" id="brand-feedback-tray"><div>brand store carousel</div>' +
          '<div aria-label="Leave feedback on Sponsored advertisement">Sponsored</div></div>' +
          '<div class="s-result-item" id="organic-brand-tray"><div cel_widget_id="MAIN-VIDEO_MULTI_PRODUCT-99">' +
          '<span data-component-type="product-video"><video></video><div>Shop an organic brand</div></span></div></div>' +
          '<div id="pagination">next page</div>');
        window.fixtureClicks = 0;
        window.fixtureClosed = 0;
        document.getElementById('native-close').onclick = () => window.fixtureClosed++;
        document.querySelector('[data-asin="small"]').onclick = () => window.fixtureClicks++;
        """;
    private static final String ASSERTIONS = """
        const require = (value,message) => {if (!value) throw Error(message)};
        const order = () => Array.from(document.querySelectorAll('.s-main-slot [data-asin]'))
          .filter(e => getComputedStyle(e).display !== 'none').map(e => e.getAttribute('data-asin')).join(',');
        """;

    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    @Override public void onStart() {
        Bundle status = new Bundle();
        status.putString("id", "InstrumentationTestRunner");
        status.putInt("numtests", 1);
        status.putInt("current", 1);
        status.putString("class", getClass().getName());
        status.putString("test", "searchContent");
        sendStatus(1, status);
        host = startActivitySync(new Intent().setClassName(getTargetContext(), "android.app.Activity")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        runOnMainSync(() -> {
            checkNativeSettings();
            FrameLayout root = new FrameLayout(host);
            viewport = new FrameLayout(host);
            FrameLayout.LayoutParams viewportParams = new FrameLayout.LayoutParams(-1, -1);
            viewportParams.bottomMargin = Math.round(72 * host.getResources().getDisplayMetrics().density);
            root.addView(viewport, viewportParams);
            web = new WebView(host);
            viewport.addView(web, new FrameLayout.LayoutParams(-1,
                host.getResources().getDisplayMetrics().heightPixels +
                    Math.round(120 * host.getResources().getDisplayMetrics().density)));
            TextView tabs = new TextView(host);
            tabs.setText("Native Tab bar");
            root.addView(tabs, new FrameLayout.LayoutParams(-1, viewportParams.bottomMargin, Gravity.BOTTOM));
            content = Search.trackViewport(web);
            host.setContentView(root);
            web.getSettings().setJavaScriptEnabled(true);
            web.getSettings().setMediaPlaybackRequiresUserGesture(false);
            Shopping.onPageStarted(web, URL, true);
            requireNative(web.getSettings().getMediaPlaybackRequiresUserGesture(), "video setting did not enable gesture policy");
            Shopping.onPageStarted(web, URL, false);
            requireNative(!web.getSettings().getMediaPlaybackRequiresUserGesture(), "disabled video setting did not restore original policy");
            Shopping.onPageStarted(web, URL, true);
            Shopping.onPageStarted(web, "https://www.amazon.in/gp/buy/checkout", true);
            requireNative(!web.getSettings().getMediaPlaybackRequiresUserGesture(), "checkout gesture policy not restored");
            web.setWebViewClient(new WebViewClient() {
                @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                    if (phase < TIMING_BASELINE) return null;
                    if (request.isForMainFrame()) {
                        return new WebResourceResponse("text/html", "UTF-8",
                            new ByteArrayInputStream(TIMING_HTML.replace("FIXTURE_PHASE", Integer.toString(phase))
                                .getBytes(StandardCharsets.UTF_8)));
                    }
                    String path = request.getUrl().getPath();
                    if ("/window-shopper-test/pause.js".equals(path) || "/window-shopper-test/slow.gif".equals(path)) {
                        try {
                            Thread.sleep(path.endsWith(".js") ? 300 : 700);
                        } catch (InterruptedException error) {
                            Thread.currentThread().interrupt();
                            throw new IllegalStateException("Offline timing fixture interrupted", error);
                        }
                        return new WebResourceResponse(path.endsWith(".js") ? "text/javascript" : "image/gif",
                            "UTF-8", new ByteArrayInputStream(new byte[0]));
                    }
                    return new WebResourceResponse("text/plain", "UTF-8", 403, "Offline fixture request blocked",
                        Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
                }

                @Override public void onPageFinished(WebView view, String url) {
                    if (!checking && loading.equals(url)) {
                        checking = true;
                        Search.refreshViewport(view);
                        checkPage();
                    }
                }
            });
            load();
        });
        try {
            if (!done.await(30, TimeUnit.SECONDS)) result.set("FAIL: WebView check timed out");
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            result.set("FAIL: WebView check interrupted");
        }
        runOnMainSync(() -> { web.destroy(); host.finish(); });
        boolean passed = result.get().startsWith("PASS:");
        status.putString("stack", result.get());
        sendStatus(passed ? 0 : -2, status);
        Bundle output = new Bundle();
        output.putString(REPORT_KEY_STREAMRESULT, "\n" + result.get() + "\n");
        finish(passed ? Activity.RESULT_OK : Activity.RESULT_CANCELED, output);
    }

    private void load() {
        checking = false;
        if (phase >= 15) {
            loading = "https://www.amazon.in/" + (phase == 17 ? "gp/buy/checkout" : "gp/cart/view.html");
            web.loadDataWithBaseURL(loading, """
                <html><body><div id="sc-active-cart"><button id="checkout">Checkout</button></div>
                <div id="recommendation" class="p13n-sc-lazy-loadable-mobile"><div id="p13n-uf-anchor">
                <div class="p13n-flex-container-edit-recs-bottom-sheet">Recommendations</div></div></div>
                <div id="recommendation-shell" class="a-cardui sc-card-style"><div class="a-cardui-body">
                <div class="a-section"><div cel_widget_id="p13n-mobile-cart-carousel_mobile-cart-carousels_0">
                <div class="p13n-sc-lazy-loadable-mobile"><div id="p13n-uf-anchor">
                <div class="p13n-flex-container-edit-recs-bottom-sheet">Recommendations</div></div></div>
                </div></div></div></div>
                <div id="sponsored-shell" class="a-cardui sc-card-style"><div class="a-cardui-body">
                <div class="a-section"><div cel_widget_id="sp-cart-mobile-carousel_mobile-cart-carousels_1">
                Sponsored products</div></div></div></div>
                <div id="mixed-card" class="a-cardui sc-card-style"><div class="a-cardui-body">
                <div class="a-section"><div cel_widget_id="sp-cart-mobile-carousel_mobile-cart-carousels_2">
                Sponsored</div><button id="mixed-control">Keep</button></div></div></div>
                <div id="total-loading" class="sc-purchase-total-loading-indicator">
                <div class="skeleton purchase-total-line-placeholder">Loading total</div></div>
                <div id="unrelated" class="p13n-sc-lazy-loadable-mobile">Not a recommendation tray</div>
                </body></html>
                """, "text/html", "UTF-8", loading);
            return;
        }
        if (phase >= 12) {
            loading = "https://www.amazon.in/tez/browse/search?searchKeyword=rice&phase=" + phase;
            web.loadDataWithBaseURL(loading, "<html><head></head><body></body></html>", "text/html", "UTF-8", loading);
            return;
        }
        loading = (phase >= 10 ? "https://www.amazon.in/gp/gw/ajax/mshop.html/ref%3Dfixture?k=fixture" : URL) + "&phase=" + phase;
        if (phase >= TIMING_BASELINE) web.loadUrl(loading);
        else web.loadDataWithBaseURL(loading, "<html><head></head><body></body></html>", "text/html", "UTF-8", loading);
    }

    private static void requireNative(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private void checkNativeSettings() {
        SharedPreferences preferences = host.getSharedPreferences("window_shopper_amazon", Context.MODE_PRIVATE);
        requireNative(preferences.edit().clear().commit(), "could not reset test settings");
        Settings.initialize(host);
        for (Settings.Feature feature : Settings.Feature.values()) {
            requireNative(Settings.value(feature) == feature.defaultOn, "wrong default: " + feature);
            requireNative(Settings.save(feature, !feature.defaultOn), "setting write failed: " + feature);
            Settings.initialize(host);
            requireNative(Settings.value(feature) != feature.defaultOn, "setting lost after reinitialization: " + feature);
            requireNative(preferences.getBoolean(feature.name(), feature.defaultOn) != feature.defaultOn,
                "setting not persisted: " + feature);
            requireNative(!Settings.enabled(feature), "unselected patch became enabled: " + feature);
        }
        requireNative(Settings.pendingChanges(), "saved changes did not retain pending state");
        requireNative(preferences.edit().clear().commit(), "could not restore test defaults");
        Settings.applied();
        FrameLayout menu = new FrameLayout(host);
        ViewSwitcher switcher = new ViewSwitcher(host);
        switcher.setId(R.id.layoutSwitcher);
        menu.addView(switcher, new FrameLayout.LayoutParams(-1, -1));
        SettingsUi.addMenuEntry(menu, "mshopappxhubjs");
        requireNative(menu.getChildCount() == 1, "Morphe entry added outside Menu");
        SettingsUi.addMenuEntry(menu, "mshophamburgertabrn");
        SettingsUi.addMenuEntry(menu, "mshophamburgertabrn");
        requireNative(menu.getChildCount() == 2, "Menu entry missing or duplicated");
        TextView entry = findText(menu, "Morphe");
        requireNative(entry.isClickable() && entry.getVisibility() == View.INVISIBLE,
            "Menu entry must wait for the asynchronous native shortcut row");
        FrameLayout menuContent = new FrameLayout(host);
        switcher.addView(menuContent);
        LinearLayout shortcuts = new LinearLayout(host);
        shortcuts.setGravity(Gravity.CENTER);
        menuContent.addView(shortcuts,
            new FrameLayout.LayoutParams(-1, SettingsUi.dp(host, 48), Gravity.BOTTOM));
        String[] ids = {"yo", "bya", "ya", "wl"};
        String[] names = {"Orders", "Buy Again", "Account", "Lists"};
        int[] widths = {64, 88, 72, 56};
        for (int i = 0; i < ids.length; i++) {
            TextView shortcut = new TextView(host);
            shortcut.setText(names[i]);
            shortcut.setTag(R.id.react_test_id, ids[i]);
            shortcuts.addView(shortcut, new LinearLayout.LayoutParams(SettingsUi.dp(host, widths[i]), -1));
        }
        host.setContentView(menu);
        layoutMenu(menu, entry, 420);
        requireNative(((FrameLayout.LayoutParams) switcher.getLayoutParams()).topMargin == 0
                && ((FrameLayout.LayoutParams) switcher.getLayoutParams()).bottomMargin == 0,
            "inline shortcut changed native Menu margins");
        requireNative(entry.getVisibility() == View.VISIBLE && entry.getTop() == shortcuts.getTop(),
            "Morphe is not beside the native bottom shortcuts");
        requireNative(entry.getLeft() >= shortcuts.getChildAt(3).getRight() + shortcuts.getTranslationX(),
            "Morphe overlaps Lists");
        requireNative(shortcuts.getChildCount() == 4 && shortcuts.getTranslationX() < 0,
            "native shortcut children were replaced or not given space");
        int x = entry.getLeft();
        layoutMenu(menu, entry, 420);
        requireNative(entry.getLeft() == x, "Menu shortcut placement drifts on repeated layout");
        int tightDp = (int) Math.ceil((shortcuts.getChildAt(3).getRight() - shortcuts.getChildAt(0).getLeft()
            + entry.getWidth()) / host.getResources().getDisplayMetrics().density) + 8;
        layoutMenu(menu, entry, tightDp);
        requireNative(((FrameLayout.LayoutParams) switcher.getLayoutParams()).bottomMargin == 0
                && entry.getRight() <= menu.getWidth(), "five fitting shortcuts unnecessarily wrapped or clipped");
        layoutMenu(menu, entry, 320);
        requireNative(((FrameLayout.LayoutParams) switcher.getLayoutParams()).bottomMargin == entry.getHeight()
                && shortcuts.getTranslationX() == 0 && entry.getTop() >= shortcuts.getBottom(),
            "narrow Menu overlaps or shrinks native shortcut targets");
        layoutMenu(menu, entry, 420);
        requireNative(((FrameLayout.LayoutParams) switcher.getLayoutParams()).bottomMargin == 0
                && entry.getTop() == shortcuts.getTop(), "resizing did not restore the inline shortcut");
        shortcuts.getChildAt(0).setTranslationY(-SettingsUi.dp(host, 8));
        layoutMenu(menu, entry, 420);
        requireNative(entry.getTop() == shortcuts.getTop(), "Morphe follows clipped rather than visible shortcut bounds");
        shortcuts.getChildAt(0).setTranslationY(0);
        layoutMenu(menu, entry, 420);
        Dialog dialog = SettingsUi.show(host);
        requireNative(dialog.isShowing(), "settings dialog did not open");
        View root = dialog.getWindow().getDecorView();
        checkUnavailableSwitches(root);
        requireNative(findText(root, "Apply & reopen Amazon").getVisibility() == View.GONE,
            "apply button shown before a settings change");
        findText(root, "Back").performClick();
        requireNative(!dialog.isShowing(), "settings Back button did not close dialog");
        requireNative(Settings.save(Settings.Feature.ADS, false), "could not save pending test setting");
        Dialog pending = SettingsUi.show(host);
        requireNative(findText(pending.getWindow().getDecorView(), "Apply & reopen Amazon").getVisibility() == View.VISIBLE,
            "reopening settings lost the pending apply button");
        pending.dismiss();
        requireNative(preferences.edit().clear().commit(), "could not clean up pending test setting");
        Settings.applied();
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            FrameLayout container = new FrameLayout(host);
            WebView discarded = new WebView(host);
            container.addView(discarded);
            host.setContentView(container);
            Search.Viewport old = Search.trackViewport(discarded);
            old.configure(true, false, false);
            container.removeView(discarded);
            discarded.destroy();
            Search.applySettings();
        }
    }

    private void layoutMenu(FrameLayout menu, TextView entry, int widthDp) {
        int width = SettingsUi.dp(host, widthDp), height = SettingsUi.dp(host, 800);
        for (int i = 0; i < 3; i++) {
            menu.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            menu.layout(0, 0, width, height);
            ((android.view.ViewTreeObserver.OnPreDrawListener) entry).onPreDraw();
        }
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findText(group.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void checkUnavailableSwitches(View view) {
        if (view instanceof Switch) {
            requireNative(!view.isEnabled() && !((Switch) view).isChecked(), "unselected patch has an active switch");
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) checkUnavailableSwitches(group.getChildAt(i));
        }
    }

    private void evaluate(String code, Runnable next) {
        web.evaluateJavascript("(function(){try{" + code +
            ";return 'PASS';}catch(error){return 'FAIL: '+error.message;}})()", value -> {
                if (!"\"PASS\"".equals(value)) {
                    result.set("FAIL: " + value);
                    done.countDown();
                } else next.run();
            });
    }

    private void checkPage() {
        if (phase >= 15) {
            evaluate(ASSERTIONS + """
                require(CSS.supports('selector(:has(*))'),'cart recommendation selector unsupported');
                require((getComputedStyle(document.getElementById('recommendation')).display==='none')===HIDDEN,
                  'cart recommendation visibility incorrect phase PHASE style '+!!document.getElementById('window-shopper-cart')+
                    ' path '+location.pathname);
                require(['recommendation-shell','sponsored-shell'].every(id =>
                  (getComputedStyle(document.getElementById(id)).display==='none')===HIDDEN),
                  'cart recommendation or sponsored card shell visibility incorrect');
                require(getComputedStyle(document.getElementById('mixed-card')).display!=='none' &&
                  getComputedStyle(document.getElementById('mixed-control')).display!=='none',
                  'mixed cart card or its control hidden');
                require(getComputedStyle(document.getElementById('total-loading')).display!=='none',
                  'purchase-total loading indicator hidden');
                require(getComputedStyle(document.getElementById('unrelated')).display!=='none','unrelated content hidden');
                require(getComputedStyle(document.getElementById('checkout')).display!=='none','checkout control hidden');
                """.replace("HIDDEN", Boolean.toString(phase == 15)).replace("PHASE", Integer.toString(phase)), () -> {
                    if (++phase <= 17) {
                        content.configure(false, false, false, false, phase == 17);
                        load();
                    } else {
                        result.set("PASS: Amazon shopping, cart recommendation scope and settings checks");
                        done.countDown();
                    }
                });
            return;
        }
        if (phase >= 12) {
            checkNow();
            return;
        }
        if (phase >= TIMING_BASELINE) {
            boolean ads = phase == 6 || phase == 9 || phase == 11;
            boolean trays = phase < 10 && (ads || phase == 8);
            evaluate(ASSERTIONS + """
                require(window.frames>=4 && window.loadingFrames>=2,'no pre-load frames sampled: '+window.frames);
                require(window.organicFrames>0,'organic content never became visible');
                require(document.getElementById('lazy-widget'),'lazy fixture not inserted');
                require(document.getElementById('home-lazy'),'lazy home fixture not inserted');
                """ + (ads
                    ? "require(window.visibleAdFrames===0,'sponsored content visible in '+window.visibleAdFrames+' frames');" +
                      "require(getComputedStyle(document.getElementById('lazy-widget')).display==='none','lazy widget visible');"
                    : "require(window.visibleAdFrames>0,'unfiltered sponsored frames missing');") +
                (trays ? "require(window.visibleTrayFrames===0,'subcategory tray flashed');"
                    : "require(window.visibleTrayFrames>0,'disabled tray setting still hid shortcuts');") +
                (phase == TIMING_BASELINE
                    ? "require(window.visibleAdFrames>0,'baseline did not reproduce visible sponsored frames');"
                    : "require(!!document.getElementById('window-shopper-sort')===" + (ads && phase < 10) + ",'stale sort option');"),
                () -> {
                    if (phase < 11) {
                        phase++;
                        boolean nextAds = phase == 6 || phase == 9 || phase == 11;
                        content.configure(nextAds, nextAds, nextAds || phase == 8);
                        load();
                    } else {
                        phase = 12;
                        content.configure(false, false, false);
                        load();
                    }
                });
            return;
        }
        boolean hide = phase < 2;
        boolean sort = phase == 0 || phase == 2;
        boolean trays = phase == 0 || phase == 3;
        String check = SETUP + Search.script(hide, sort, trays, phase == 4) + ";" + ASSERTIONS +
            "require((getComputedStyle(document.querySelector('.AdHolder')).display==='none')===" + hide + ",'ad flag');" +
            "require((getComputedStyle(document.getElementById('detail-ad')).display==='none')===" + hide + ",'detail ad');" +
            "require((getComputedStyle(document.getElementById('native-ad')).display==='none')===" + hide + ",'native selector');" +
            "require((getComputedStyle(document.getElementById('brand-ad')).display==='none')===" + hide + ",'brand ad');" +
            "require((getComputedStyle(document.getElementById('sponsored-widget')).display==='none')===" + hide + ",'sponsored widget');" +
            "require(['brand-video-tray','brand-class-tray','brand-feedback-tray'].every(id=>" +
            "(getComputedStyle(document.getElementById(id)).display==='none')===" + hide + "),'sponsored brand tray flag');" +
            "require(getComputedStyle(document.getElementById('organic-brand-tray')).display!=='none','organic brand video hidden');" +
            "require(['home-display','home-video','home-window','home-paid-tile','home-paid-slide'," +
            "'product-display','product-paid-bundle','product-brand-video','product-paid-shelf'].every(id=>" +
            "(getComputedStyle(document.getElementById(id)).display==='none')===" + hide + "),'home/product ad flag or incomplete container');" +
            "require(['mixed-home-grid','home-organic-tile','mixed-home-carousel','home-organic-slide'," +
            "'organic-home-card','organic-product-shelf','buy-now'].every(id=>" +
            "getComputedStyle(document.getElementById(id)).display!=='none'),'organic content or purchase controls hidden');" +
            "require((getComputedStyle(document.getElementById('nested-ad')).display==='none')===" + hide + ",'nested ad');" +
            "require(getComputedStyle(document.getElementById('mixed-widget')).display!=='none','mixed widget hidden');" +
            "require((getComputedStyle(document.getElementById('subcategories')).display==='none')===" + trays + ",'subcategory flag');" +
            "require((getComputedStyle(document.getElementById('now-tray')).display==='none')===" + (phase == 4) +
            ",'Now tray flag phase " + phase + " '+document.getElementById('now-tray').outerHTML);" +
            "require(getComputedStyle(document.getElementById('filters')).display!=='none','filters hidden');" +
            "require(getComputedStyle(document.getElementById('other-carousel')).display!=='none','unrelated carousel hidden');" +
            "require(getComputedStyle(document.getElementById('organic-carousel')).display!=='none','organic search carousel hidden');" +
            "require(getComputedStyle(document.getElementById('outside-search')).display!=='none','tray filtering escaped search container');" +
            "require(!!document.getElementById('window-shopper-sort')===" + sort +
            ",'sort flag phase " + phase + " '+location.href+' cards '+document.querySelectorAll('[data-asin]').length);" +
            "require(!!document.getElementById('window-shopper-sort-option')===" + sort + ",'native sort option flag');" +
            "require(document.getElementById('native-sort').textContent==='Featured','native sort option changed');" +
            "require(getComputedStyle(document.getElementById('organic')).display!=='none','organic hidden');";
        if (phase != 0) {
            evaluate(check, () -> {
                if (++phase < TIMING_BASELINE) load();
                else {
                    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                        result.set("FAIL: test WebView lacks document-start script support");
                        done.countDown();
                    } else {
                        load();
                    }

                }
            });
            return;
        }
        evaluate(check + """
            require(!order().includes('sponsored') && !order().includes('click-ad'),'sponsored cards visible');
            document.getElementById('window-shopper-sort').click();
            require(order()==='million,indian,western,lakh,fraction,small,zero,unknown,invalid,decimal','rating-count order: '+order());
            require(document.getElementById('separator').previousElementSibling.getAttribute('data-asin')==='million','separator moved');
            require(document.querySelector('.s-main-slot').lastElementChild.id==='pagination','pagination moved');
            document.querySelector('[data-asin="small"]').click();
            require(window.fixtureClicks===1,'native click handler lost');
            document.body.style.minHeight=(innerHeight*5)+'px';
            window.scrollTo(0,innerHeight*3);
            require(window.scrollY>=innerHeight*2,'lazy-sort fixture did not scroll several pages');
            const added = document.createElement('div');
            added.className='s-result-item';added.setAttribute('data-asin','lazy');
            added.innerHTML='<span aria-label="3M ratings"></span>';
            document.querySelector('.s-main-slot').insertBefore(added,document.getElementById('pagination'));
            document.querySelector('.s-main-slot').insertAdjacentHTML('beforeend',
              '<div class="s-result-item" data-asin="late-ad"><span class="puis-sponsored-label-text">Sponsored</span></div>' +
              '<div class="s-result-item" id="late-tray"><div id="late-tray-marker">shortcuts</div></div>' +
              '<div class="s-result-item" id="late-brand-tray"><span id="late-brand-marker">brand creative</span></div>');
            """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                require(order().startsWith('lazy,million,indian'),'lazy-loaded item not sorted');
                require(window.scrollY>=innerHeight*2,'automatic lazy sorting jumped back to top');
                require(!order().includes('late-ad'),'lazy-loaded ad visible');
                require(getComputedStyle(document.getElementById('late-tray')).display!=='none','unidentified widget hidden');
                document.getElementById('window-shopper-sort').click();
                require(order()==='lazy,million,indian,western,lakh,fraction,small,zero,unknown,invalid,decimal',
                  'repeat tap undid rating-count sorting');
                require(window.scrollY===0,'repeat sorting did not return to top');
                """, () -> checkSmoothLoading(() -> checkRatingRetention(() -> checkSortControls(() ->
                    checkLateTray(() -> checkLateBrand(() -> checkLatePlacement(this::checkProductScope))))))), 250));
    }

    private void checkNow() {
        boolean hide = phase != 13;
        boolean sort = phase != 14;
        String setup = """
            document.body.innerHTML=NATIVE_ROW + '<div id="scroll" style="height:150px;overflow:auto">' +
              '<div id="grid" style="display:grid;grid-template-columns:repeat(3,1fr)"></div>' +
              '<div id="grid-alt" style="display:grid;grid-template-columns:repeat(2,1fr)"></div></div>' +
              '<button id="cart">Cart control</button>';
            function addCard(id,price,tag,size) {
              const item=document.createElement('div');item.id=id;
              item.innerHTML='<div><div role="button" class="ASINFaceOutstyles__ASINFaceOutContainer-test">' +
                '<div class="ATCOnImgLayoutstyles__ImageTag-test">'+tag+'</div>' +
                '<span>'+size+'</span>' +
                '<span aria-label="Current price: ₹'+price+'"></span><button>add</button></div></div>';
              document.getElementById('grid').appendChild(item);
              return item;
            }
            addCard('expensive','1,250','','1 kg');addCard('paid','3','Sponsored','5 kg');
            addCard('cheap','99.50','Buy Again','5 kg');addCard('unknown','?','','');
            addCard('unknown2','?','','');
            function addAlternate(id,price,listPrice,tag,size) {
              const item=document.createElement('div');item.id=id;item.setAttribute('role','button');
              item.className='sc-ab314ce-0';
              item.innerHTML='<p role="note">'+tag+'</p><p role="note">'+size+'</p><div role="group">' +
                '<p aria-label="₹'+price+'"></p><p aria-label="₹'+listPrice+'"></p></div><button>add</button>';
              document.getElementById('grid-alt').appendChild(item);
            }
            addAlternate('alt-expensive','250','300','','1 Kg');
            addAlternate('alt-paid','1','100','Sponsored','5 kg');
            addAlternate('alt-cheap','99','999','Buy Again','5 kg');
            addAlternate('alt-unknown','?','999','','5 kg');
            window.fixtureClicks=0;
            document.querySelector('#cheap button').onclick=()=>window.fixtureClicks++;
            """.replace("NATIVE_ROW", phase == 13 ? "''" :
                "'<style>#native-filters > .fixture-filter{height:32px;padding:0 10px;border:1px solid #d5d9d9;" +
                "border-radius:7px;background:white;font:12px Arial;display:inline-flex;align-items:center;gap:6px}</style>' +" +
                "'<div id=\"native-filters\" style=\"display:flex;gap:8px;width:210px\">' +" +
                "'<button class=\"fixture-filter\">Filters</button><button class=\"fixture-filter\">Brands</button>' +" +
                "'<button class=\"fixture-filter\" id=\"native-price\"><span>Price</span>' +" +
                "'<svg width=\"12\" height=\"12\"><defs><clipPath id=\"native-clip\"><rect width=\"12\" height=\"12\"/></clipPath></defs>' +" +
                "'<path d=\"M3 4 L6 7 L9 4\" clip-path=\"url(#native-clip)\"/></svg></button></div>'")
            + Search.script(hide, sort, false) + ";" + ASSERTIONS;
        evaluate(setup +
            "require((getComputedStyle(document.getElementById('paid')).display==='none')===" + hide + ",'Now sponsored flag');" +
            "require((getComputedStyle(document.getElementById('alt-paid')).display==='none')===" + hide + ",'Now alternate sponsored flag');" +
            "require(getComputedStyle(document.getElementById('cheap')).display!=='none','Now organic hidden');" +
            "require(!!document.getElementById('window-shopper-now-sort')===" + sort + ",'Now sort flag');" +
            "require(!!document.getElementById('window-shopper-now-quantity')===" + sort + ",'Now quantity flag');" +
            "require(getComputedStyle(document.getElementById('cart')).display!=='none','Now cart control hidden');" +
            (sort ? """
              const toolbar=document.getElementById('window-shopper-now-controls');
              require(getComputedStyle(toolbar).position!=='fixed','Now controls floated');
              require(NATIVE_EXPECTATION,'Now controls are not alongside native filters or above results');
              const sortChip=document.getElementById('window-shopper-now-sort-chip');
              const quantityChip=document.getElementById('window-shopper-now-quantity-chip');
              require(sortChip.querySelector('button').textContent.trim()==='Sort','sort chip label');
              require(quantityChip.querySelector('button').textContent.trim()==='Quantity','quantity chip label');
              require(sortChip.querySelector('svg') && quantityChip.querySelector('svg'),'filter chevron missing');
              require(DESIGN_EXPECTATION,'native chip design or horizontal placement differs');
              const quantity=document.getElementById('window-shopper-now-quantity');
              require(Array.from(quantity.options).some(o=>o.value==='5 kg'),'displayed quantity missing');
              require(Array.from(quantity.options).filter(o=>o.value.toLowerCase().replace(/\\s/g,'')==='1kg').length===1,
                'equivalent quantity labels duplicated');
              quantityChip.querySelector('button').click();
              let sheet=document.getElementById('window-shopper-now-sheet');
              require(sheet?.open && sheet.getAttribute('aria-labelledby')==='window-shopper-now-sheet-title',
                'quantity sheet is not an accessible modal');
              const panel=sheet.querySelector('.window-shopper-now-sheet');
              const animation=panel.getAnimations()[0];
              if (!matchMedia('(prefers-reduced-motion: reduce)').matches) {
                require(animation?.effect.getTiming().duration===400,'sheet opening animation missing');
                animation.pause();
                animation.currentTime=0;
                sheet.querySelector('input:checked').focus();
                const startRect=panel.getBoundingClientRect();
                require(sheet.scrollTop===0,'focusing the sheet scrolled it into view');
                const start=new DOMMatrixReadOnly(getComputedStyle(panel).transform).m42;
                animation.currentTime=200;
                const middle=new DOMMatrixReadOnly(getComputedStyle(panel).transform).m42;
                animation.currentTime=399;
                const end=new DOMMatrixReadOnly(getComputedStyle(panel).transform).m42;
                const endRect=panel.getBoundingClientRect();
                require(start>0 && middle>0 && middle<start && end>=0 && end<middle,
                  'sheet did not slide upward during opening');
                require(startRect.top-endRect.top >= startRect.height-2,
                  'sheet opening did not travel its full height');
              } else require(!animation,'sheet animated with reduced motion enabled');
              const options=sheet.querySelector('fieldset'), scrollProbe=document.createElement('div');
              scrollProbe.style.height='2000px';
              options.appendChild(scrollProbe);options.scrollTop=options.scrollHeight;
              require(options.scrollTop>0 && sheet.scrollTop===0,'sheet options cannot scroll independently');
              scrollProbe.remove();options.scrollTop=0;
              sheet.querySelector('input[value="5 kg"]').click();
              require(quantity.value==='','quantity applied before confirmation');
              sheet.querySelector('footer button:last-child').click();
              require(!document.getElementById('window-shopper-now-sheet') && quantity.value==='5 kg',
                'quantity sheet did not apply');
              require(quantityChip.querySelector('button').textContent.trim()==='Quantity: 5 kg','selected quantity not visible');
              require(getComputedStyle(document.getElementById('cheap')).display!=='none','matching quantity hidden');
              require(getComputedStyle(document.getElementById('alt-cheap')).display!=='none','alternate matching quantity hidden');
              require(getComputedStyle(document.getElementById('expensive')).display==='none','different quantity visible');
              require(getComputedStyle(document.getElementById('unknown')).display==='none','unknown quantity visible');
              require(getComputedStyle(document.getElementById('cart')).display!=='none','quantity filter hid cart');
              quantity.value='1 kg';quantity.dispatchEvent(new Event('change'));
              require(getComputedStyle(document.getElementById('alt-expensive')).display!=='none',
                'case variant of selected quantity hidden');
              quantity.value='';quantity.dispatchEvent(new Event('change'));
              require(getComputedStyle(document.getElementById('expensive')).display!=='none','clearing quantity did not restore products');
              const sort=document.getElementById('window-shopper-now-sort');
              sort.value='price';sort.dispatchEvent(new Event('change'));
              require(sortChip.querySelector('button').textContent.trim()==='Sort: Price','selected sort not visible');
              const ordered=Array.from(document.querySelectorAll('#grid>div'))
                .filter(e=>getComputedStyle(e).display!=='none')
                .sort((a,b)=>Number(getComputedStyle(a).order)-Number(getComputedStyle(b).order))
                .map(e=>e.id).join(',');
              require(ordered===EXPECTED,'Now price order: '+ordered);
              const alternate=Array.from(document.querySelectorAll('#grid-alt>div'))
                .filter(e=>getComputedStyle(e).display!=='none')
                .sort((a,b)=>Number(getComputedStyle(a).order)-Number(getComputedStyle(b).order))
                .map(e=>e.id).join(',');
              require(alternate===ALT_EXPECTED,'Now alternate current price order: '+alternate);
              require(Array.from(sort.options).some(o=>o.value==='price-desc' && o.textContent==='Price: high to low'),
                'high-to-low sort option missing');
              sort.value='price-desc';sort.dispatchEvent(new Event('change'));
              require(sortChip.querySelector('button').textContent.trim()==='Sort: High to low',
                'high-to-low selection not visible');
              const descending=Array.from(document.querySelectorAll('#grid>div'))
                .filter(e=>getComputedStyle(e).display!=='none')
                .sort((a,b)=>Number(getComputedStyle(a).order)-Number(getComputedStyle(b).order))
                .map(e=>e.id).join(',');
              require(descending===DESC_ORDER,'Now descending price order: '+descending);
              const altDescending=Array.from(document.querySelectorAll('#grid-alt>div'))
                .filter(e=>getComputedStyle(e).display!=='none')
                .sort((a,b)=>Number(getComputedStyle(a).order)-Number(getComputedStyle(b).order))
                .map(e=>e.id).join(',');
              require(altDescending===DESC_ALT,'Now alternate descending price order: '+altDescending);
              require(document.querySelector('#grid').firstElementChild.id==='expensive','React-owned nodes moved');
              document.querySelector('#cheap button').click();
              require(window.fixtureClicks===1,'Now product handler lost');
              """.replace("NATIVE_EXPECTATION", phase == 13
                    ? "toolbar.parentElement===document.getElementById('grid').parentElement"
                    : "toolbar.parentElement===document.getElementById('native-filters') && " +
                      "Array.from(document.querySelectorAll('#native-filters > button')).map(b=>b.textContent).join(',')==='Filters,Brands,Price'")
                  .replace("DESIGN_EXPECTATION", phase == 13
                    ? "sortChip.querySelector('button').className==='window-shopper-now-fallback'"
                    : """
                      (()=>{const native=document.getElementById('native-price'), clone=sortChip.querySelector('button');
                        const original=getComputedStyle(native), copied=getComputedStyle(clone);
                        const row=document.getElementById('native-filters');
                        const same=['height','paddingLeft','paddingRight','borderRadius','borderColor',
                          'backgroundColor','fontSize','fontFamily'].every(k=>original[k]===copied[k]);
                        const icon=clone.querySelector('path');
                        row.scrollLeft=row.scrollWidth;
                        return same && icon.getAttribute('d')==='M3 4 L6 7 L9 4' &&
                          icon.getAttribute('clip-path')==='url(#native-clip-window-shopper-window-shopper-now-sort-chip)' &&
                          row.scrollWidth>row.clientWidth && getComputedStyle(row).overflowX==='auto' &&
                          quantityChip.getBoundingClientRect().right<=row.getBoundingClientRect().right+1;})()
                      """)
                  .replace("ALT_EXPECTED", hide ? "'alt-cheap,alt-expensive,alt-unknown'" : "'alt-paid,alt-cheap,alt-expensive,alt-unknown'")
                  .replace("EXPECTED", hide ? "'cheap,expensive,unknown,unknown2'" : "'paid,cheap,expensive,unknown,unknown2'")
                  .replace("DESC_ORDER", hide ? "'expensive,cheap,unknown,unknown2'" : "'expensive,cheap,paid,unknown,unknown2'")
                  .replace("DESC_ALT", hide ? "'alt-expensive,alt-cheap,alt-unknown'" : "'alt-expensive,alt-cheap,alt-paid,alt-unknown'") : "") +
            "addCard('lazy','50','Sponsored','1 kg');addCard('lazy-organic','12','','1 kg');", () ->
            new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS +
                "require((getComputedStyle(document.getElementById('lazy')).display==='none')===" + hide + ",'Now lazy sponsored flag');" +
                (sort ? """
                  const loaded=Array.from(document.querySelectorAll('#grid>div'))
                    .filter(e=>getComputedStyle(e).display!=='none')
                    .sort((a,b)=>Number(getComputedStyle(a).order)-Number(getComputedStyle(b).order))
                    .map(e=>e.id).join(',');
                  require(loaded===EXPECTED,'Now lazy descending price order: '+loaded);
                  const quantity=document.getElementById('window-shopper-now-quantity');
                  quantity.value='1 kg';quantity.dispatchEvent(new Event('change'));
                  require(getComputedStyle(document.getElementById('lazy-organic')).display!=='none','lazy matching quantity hidden');
                  require(getComputedStyle(document.getElementById('cheap')).display==='none','lazy quantity filtering failed');
                  require(Number(getComputedStyle(document.getElementById('expensive')).order) <
                    Number(getComputedStyle(document.getElementById('lazy-organic')).order),
                    'descending sort did not preserve quantity filtering');
                  """.replace("EXPECTED", hide ? "'expensive,cheap,lazy-organic,unknown,unknown2'" :
                    "'expensive,cheap,lazy,lazy-organic,paid,unknown,unknown2'") : "") +
                (phase == 13 ? """
                  document.querySelectorAll('#grid>div').forEach(e=>{if(e.id!=='cheap')e.remove()});
                  document.querySelectorAll('#grid-alt>div').forEach(e=>e.remove());
                  document.getElementById('window-shopper-now-quantity').dispatchEvent(new Event('change'));
                  require(document.getElementById('window-shopper-now-controls').isConnected,'single result removed controls');
                  document.getElementById('window-shopper-now-quantity').value='';
                  document.getElementById('window-shopper-now-quantity').dispatchEvent(new Event('change'));
                  require(getComputedStyle(document.getElementById('cheap')).display!=='none','single result filter could not clear');
                  """ : "") +
                (sort ? """
                  const selectedSize=quantity.options[1].value;
                  quantity.value=selectedSize;quantity.dispatchEvent(new Event('change'));
                  const sort=document.getElementById('window-shopper-now-sort');
                  sort.value='price';sort.dispatchEvent(new Event('change'));
                  history.replaceState({},'', '?searchKeyword=rice&page=2');
                  window.dispatchEvent(new PopStateEvent('popstate'));
                  require(quantity.value===selectedSize && sort.value==='price','pagination reset selection');
                  document.getElementById('window-shopper-now-quantity-chip').querySelector('button').click();
                  require(document.getElementById('window-shopper-now-sheet')?.open,'sheet did not reopen');
                  history.replaceState({},'', '?searchKeyword=aata');
                  window.dispatchEvent(new PopStateEvent('popstate'));
                  require(quantity.value==='' && sort.value==='','new search retained selections');
                  require(!document.getElementById('window-shopper-now-sheet'),'new search retained sheet');
                  require(!document.documentElement.hasAttribute('data-window-shopper-now-sorted'),'new search retained ordering');
                  require(!document.querySelector('[data-window-shopper-now-quantity-hidden]'),'new search retained hidden products');
                  """ : ""), () -> {
                Runnable checkout = () -> evaluate(
                  "history.pushState({},'', '/tez/checkout');document.body.appendChild(document.createElement('div'));", () ->
                  new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                    require(!document.documentElement.hasAttribute('data-window-shopper-now'),'Now script remained active at checkout');
                    require(!document.getElementById('window-shopper-now-controls') ||
                      getComputedStyle(document.getElementById('window-shopper-now-controls')).display==='none','Now controls visible at checkout');
                    require(getComputedStyle(document.getElementById('cart')).display!=='none','checkout control hidden');
                    """, () -> {
                        if (++phase <= 14) load();
                        else {
                            content.configure(false, false, false, false, true);
                            load();
                        }
                    }), 300));
                if (sort) checkNowDismissal(checkout);
                else checkout.run();
            }), 300));
    }

    private void checkNowDismissal(Runnable next) {
        if (phase == 12) {
            evaluate(ASSERTIONS + """
                document.getElementById('window-shopper-now-sort-chip').querySelector('button').click();
                const sheet=document.getElementById('window-shopper-now-sheet');
                const high=sheet?.querySelector('input[value="price-desc"]');
                require(high && high.parentElement.textContent.trim()==='Price: high to low',
                  'high-to-low choice missing from sort sheet');
                high.click();
                sheet.querySelector('footer button:last-child').click();
                require(document.getElementById('window-shopper-now-sort').value==='price-desc',
                  'sort sheet did not apply high-to-low');
                """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> checkNowQuantityDismissal(next), 300));
        } else checkNowQuantityDismissal(next);
    }

    private void checkNowQuantityDismissal(Runnable next) {
        evaluate(ASSERTIONS + """
            const quantity=document.getElementById('window-shopper-now-quantity');
            document.getElementById('window-shopper-now-quantity-chip').querySelector('button').click();
            const sheet=document.getElementById('window-shopper-now-sheet');
            require(sheet?.open,'dismissal sheet missing');
            sheet.querySelector('input:not([value=""])').click();
            window.dispatchEvent(new PopStateEvent('popstate'));
            require(!document.getElementById('window-shopper-now-sheet') && quantity.value==='',
              'back did not dismiss without applying');
            """, next);
    }

    private void checkSmoothLoading(Runnable next) {
        evaluate("""
            window.scrollTo({top:innerHeight*3,behavior:'instant'});
            window.fixtureStableMoves=0;
            const stable=document.querySelector('[data-asin="lazy"]');
            new MutationObserver(records=>{
              for(const record of records) {
                if(Array.from(record.removedNodes).includes(stable))window.fixtureStableMoves++;
              }
            }).observe(document.querySelector('.s-main-slot'),{childList:true});
            const added=document.createElement('div');
            added.className='s-result-item';added.setAttribute('data-asin','smooth');
            added.innerHTML='<span aria-label="5 ratings"></span>';
            document.querySelector('.s-main-slot').insertBefore(added,document.getElementById('pagination'));
            document.querySelector('.s-main-slot').insertAdjacentHTML('beforeend',
              '<div class="s-result-item" id="scroll-ad"><span class="puis-sponsored-label-text">Sponsored</span></div>');
            window.fixtureScrollSteps=0;
            window.fixtureScrollTimer=setInterval(()=>{
              window.scrollBy({top:1,behavior:'instant'});
              window.fixtureScrollSteps++;
            },40);
            """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                clearInterval(window.fixtureScrollTimer);
                require(window.fixtureScrollSteps>=3,'continuous-scroll fixture did not run');
                require(order().endsWith('smooth'),'new products reordered during continuous scrolling');
                require(getComputedStyle(document.getElementById('scroll-ad')).display==='none',
                  'ad filtering was deferred along with sorting during scrolling');
                """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                    require(order()==='lazy,million,indian,western,lakh,fraction,small,smooth,zero,unknown,invalid,decimal',
                      'new products not sorted after scrolling settled');
                    require(window.scrollY>=innerHeight*2,'scroll-idle sort jumped back to top');
                    require(window.fixtureStableMoves===0,'unchanged top product was needlessly detached');
                    window.fixtureFullScans=0;
                    window.fixtureQuerySelectorAll=document.querySelectorAll;
                    document.querySelectorAll=function(selector) {
                      window.fixtureFullScans++;
                      return window.fixtureQuerySelectorAll.call(this,selector);
                    };
                    document.getElementById('filters').classList.add('unrelated-animation');
                    """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                        const scans=window.fixtureFullScans;
                        document.querySelectorAll=window.fixtureQuerySelectorAll;
                        require(scans===0,'unrelated mutation scanned the full document '+scans+' times');
                        """, next), 50)), 250)), 220));
    }

    private void checkRatingRetention(Runnable next) {
        evaluate("""
            const old=document.querySelector('[data-asin="million"]');
            const replacement=old.cloneNode(false);
            replacement.innerHTML='<span aria-label="4.8 out of 5 stars"></span>';
            old.replaceWith(replacement);
            """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                require(order().startsWith('lazy,million,indian'),'unloaded rating label discarded a known product count');
                document.querySelector('[data-asin="million"]').setAttribute('data-asin','new-unknown');
                """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                    require(order().endsWith('new-unknown'),'recycled card inherited a different product rating count');
                    document.querySelector('[data-asin="new-unknown"]').setAttribute('data-asin','million');
                    document.getElementById('window-shopper-sort').click();
                    require(order().startsWith('lazy,million,indian'),'returning product did not retain its known count');
                    """, next), 250)), 250));
    }

    private void checkLateTray(Runnable next) {
        evaluate("document.getElementById('late-tray-marker').setAttribute('cel_widget_id','MAIN-SEARCH_TILES-2');",
            () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                require(getComputedStyle(document.getElementById('late-tray')).display==='none',
                  'subcategory marker arriving without other DOM changes was not filtered');
                """, next), 50));
    }

    private void checkLateBrand(Runnable next) {
        evaluate(ASSERTIONS + """
            require(getComputedStyle(document.getElementById('late-brand-tray')).display!=='none',
              'unidentified brand creative hidden');
            document.getElementById('late-brand-marker').setAttribute('data-component-type','sbv-video-single-product');
            """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                require(getComputedStyle(document.getElementById('late-brand-tray')).display==='none',
                  'late sponsored-brand component metadata did not hide the complete row');
                """, next), 50));
    }

    private void checkProductScope() {
        evaluate("""
            history.pushState({},'', '/dp/B000000001');
            document.body.appendChild(document.createElement('p'));
            """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                require(getComputedStyle(document.getElementById('subcategories')).display!=='none',
                  'search tray styling remained active on product page');
                require(!document.getElementById('window-shopper-content').disabled,'product ad filtering disabled');
                require(['product-display','product-paid-bundle','product-brand-video','product-paid-shelf'].every(id=>
                  getComputedStyle(document.getElementById(id)).display==='none'),'product page sponsored content visible');
                require(getComputedStyle(document.getElementById('buy-now')).display!=='none','purchase control hidden');
                """, this::checkCheckout), 150));
    }

    private void checkLatePlacement(Runnable next) {
        evaluate("document.getElementById('late-placement').setAttribute('data-cel-widget','adplacements:gateway:late');",
            () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                require(getComputedStyle(document.getElementById('late-home-card')).display==='none',
                  'late ad placement metadata did not hide the full padded home card');
                """, next), 50));
    }

    private void checkCheckout() {
        evaluate("""
            history.pushState({},'', '/gp/buy/checkout');
            document.body.appendChild(document.createElement('p'));
            """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                require(!document.getElementById('window-shopper-sort'),'checkout sort control');
                require(document.getElementById('window-shopper-content').disabled,'checkout styles active');
                """, () -> { phase++; load(); }), 250));
    }

    private void checkSortControls(Runnable next) {
        evaluate("""
            document.body.style.minHeight=(innerHeight*5)+'px';
            document.documentElement.style.scrollBehavior='smooth';
            window.scrollTo({top:innerHeight*3,behavior:'instant'});
            """, () -> new Handler(Looper.getMainLooper()).postDelayed(() -> evaluate(ASSERTIONS + """
                const button=document.getElementById('window-shopper-sort');
                const option=document.getElementById('window-shopper-sort-option');
                require(getComputedStyle(button).position!=='fixed','sort pill is floating');
                require(button.closest('.sf-rib-row') && button.parentElement.previousElementSibling.id==='native-pill-host',
                  'sort pill is not beside the native pill');
                require(option.parentElement.closest('#filter-sort'),'sort option not in native filter panel');
                require(button.getAttribute('aria-label').includes('rating count'),'accessible sort name missing');
                require(window.scrollY>=innerHeight*2,'scroll fixture did not scroll several pages');
                option.click();
                require(window.fixtureClosed===1,'native filter sheet not closed');
                require(button.getAttribute('aria-pressed')==='true' && option.getAttribute('aria-pressed')==='true',
                  'sort controls do not show active state');
                require(window.scrollY===0,'native option did not immediately return to top');
                window.scrollTo({top:innerHeight*3,behavior:'instant'});
                button.click();
                require(order().startsWith('lazy,million,indian'),'pill undid rating-count order');
                require(window.scrollY===0,'pill did not immediately return to top');
                """, next), 150));
    }
}
