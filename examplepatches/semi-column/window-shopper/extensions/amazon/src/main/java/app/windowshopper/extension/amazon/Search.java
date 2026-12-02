package app.windowshopper.extension.amazon;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.webkit.WebView;
import android.widget.Toast;
import androidx.webkit.ScriptHandler;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class Search {
    static final Set<String> ORIGINS = Set.of("https://amazon.in", "https://www.amazon.in", "https://m.amazon.in");
    private static final Map<WebView, WeakReference<Viewport>> VIEWPORTS = new WeakHashMap<>();
    private static boolean warnedAboutWebView;
    private static boolean warnedAboutCartSelector;
    private static int settingsGeneration;

    private Search() {}

    public static boolean hideAdsEnabled() { return false; }
    public static boolean sortEnabled() { return false; }
    public static boolean hideSubcategoriesEnabled() { return false; }
    public static boolean hideNowTrayEnabled() { return false; }

    public static void install(WebView view) {
        trackViewport(view);
    }

    public static void onPageFinished(WebView view, String url) {
        if (Shopping.cartPage(url)) {
            if (Settings.enabled(Settings.Feature.CART_TRAYS)) {
                view.evaluateJavascript(Cart.script() + "CSS.supports('selector(:has(*))')", supported -> {
                    if (!"true".equals(supported) && !warnedAboutCartSelector) {
                        warnedAboutCartSelector = true;
                        Log.w("WindowShopper", "Cart recommendation filtering requires a newer WebView");
                        Toast.makeText(view.getContext(), "Update Android System WebView to hide cart recommendations.",
                            Toast.LENGTH_LONG).show();
                    }
                });
            }
            return;
        }
        if (!Shopping.contentPage(url)) return;
        boolean ads = Settings.enabled(Settings.Feature.ADS);
        boolean sort = Settings.enabled(Settings.Feature.SORT);
        boolean trays = Settings.enabled(Settings.Feature.SUBCATEGORIES);
        boolean nowTray = Settings.enabled(Settings.Feature.NOW_TRAY);
        if (!(ads || sort || trays || nowTray)) return;
        view.evaluateJavascript(script(ads, sort, trays, nowTray), null);
        refreshViewport(view);
    }

    static void applySettings() {
        settingsGeneration++;
        for (WeakReference<Viewport> reference : new ArrayList<>(VIEWPORTS.values())) {
            Viewport viewport = reference.get();
            if (viewport == null || !viewport.view.isAttachedToWindow()) continue;
            viewport.configure();
            if (Shopping.contentPage(viewport.view.getUrl()) || Shopping.cartPage(viewport.view.getUrl())) viewport.view.reload();
        }
    }

    static Viewport trackViewport(WebView view) {
        WeakReference<Viewport> existing = VIEWPORTS.get(view);
        Viewport current = existing == null ? null : existing.get();
        if (current != null) return current;
        Viewport viewport = new Viewport(view);
        VIEWPORTS.put(view, new WeakReference<>(viewport));
        view.addOnAttachStateChangeListener(viewport);
        if (view.isAttachedToWindow()) viewport.onViewAttachedToWindow(view);
        return viewport;
    }

    static void refreshViewport(WebView view) {
        WeakReference<Viewport> reference = VIEWPORTS.get(view);
        Viewport viewport = reference == null ? null : reference.get();
        if (viewport != null) viewport.refresh(true);
    }

    static final class Viewport implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener {
        private final WebView view;
        private final Rect visible = new Rect(), previous = new Rect();
        private ScriptHandler scriptHandler;
        private int width, height;
        private int generation = settingsGeneration;
        private boolean pending = true;

        Viewport(WebView view) {
            this.view = view;
            configure();
        }

        void configure() {
            configure(Settings.enabled(Settings.Feature.ADS), Settings.enabled(Settings.Feature.SORT),
                Settings.enabled(Settings.Feature.SUBCATEGORIES), Settings.enabled(Settings.Feature.NOW_TRAY),
                Settings.enabled(Settings.Feature.CART_TRAYS));
            generation = settingsGeneration;
        }

        void configure(boolean ads, boolean sort, boolean trays) {
            configure(ads, sort, trays, false, false);
        }

        void configure(boolean ads, boolean sort, boolean trays, boolean nowTray, boolean cartTrays) {
            if (scriptHandler != null) {
                // Amazon strips ScriptHandler.remove(), but retains the Chromium boundary method.
                try {
                    var field = scriptHandler.getClass().getDeclaredField("mBoundaryInterface");
                    field.setAccessible(true);
                    Object boundary = field.get(scriptHandler);
                    Class.forName("org.chromium.support_lib_boundary.ScriptHandlerBoundaryInterface")
                        .getMethod("remove").invoke(boundary);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Could not remove the previous content script", error);
                }
                scriptHandler = null;
            }
            pending = true;
            if (!(ads || sort || trays || nowTray || cartTrays)) return;
            if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                scriptHandler = WebViewCompat.addDocumentStartJavaScript(view,
                    script(ads, sort, trays, nowTray) + ";" + (cartTrays ? Cart.script() : ""), ORIGINS);
            } else if (!warnedAboutWebView) {
                warnedAboutWebView = true;
                Log.w("WindowShopper", "Document-start scripts unavailable; filtering will run after page load");
                Toast.makeText(view.getContext(),
                    "Update Android System WebView to filter shopping pages before they draw.", Toast.LENGTH_LONG).show();
            }
        }

        @Override public void onViewAttachedToWindow(View ignored) {
            pending = true;
            view.getViewTreeObserver().addOnPreDrawListener(this);
            if (generation != settingsGeneration) {
                configure();
                if (Shopping.contentPage(view.getUrl()) || Shopping.cartPage(view.getUrl())) view.reload();
            }
        }

        @Override public void onViewDetachedFromWindow(View ignored) {
            view.getViewTreeObserver().removeOnPreDrawListener(this);
        }

        @Override public boolean onPreDraw() {
            refresh(false);
            return true;
        }

        void refresh(boolean force) {
            pending |= force;
            if (view.getWidth() == 0 || view.getHeight() == 0 || !view.getLocalVisibleRect(visible)) {
                pending = true;
                return;
            }
            // WebView's DOM viewport can extend underneath the native Tab bar.
            visible.offset(-view.getScrollX(), -view.getScrollY());
            if (!pending && visible.equals(previous) && width == view.getWidth() && height == view.getHeight()) return;
            previous.set(visible);
            width = view.getWidth();
            height = view.getHeight();
            pending = false;
            if (!Shopping.contentPage(view.getUrl())) return;
            double bottom = 100.0 * Math.max(0, height - visible.bottom) / height;
            double right = 100.0 * Math.max(0, width - visible.right) / width;
            view.evaluateJavascript("(function(){const root=document.documentElement;if(!root)return;" +
                "root.style.setProperty('--window-shopper-bottom-inset','" + bottom + "%');" +
                "root.style.setProperty('--window-shopper-right-inset','" + right + "%');" +
                "root.setAttribute('data-window-shopper-viewport','');})()", null);
        }
    }

    static String script(boolean hideAds, boolean allowSort, boolean hideSubcategories) {
        return script(hideAds, allowSort, hideSubcategories, false);
    }

    static String script(boolean hideAds, boolean allowSort, boolean hideSubcategories, boolean hideNowTray) {
        return Now.script(hideAds, allowSort) + """
            (function(hideAds, allowSort, hideSubcategories, hideNowTray) {
              const styleId = 'window-shopper-content';
              const buttonId = 'window-shopper-sort';
              const optionId = 'window-shopper-sort-option';
              function scope() {
                const path = location.pathname;
                const search = path === '/s' || path.startsWith('/s/');
                const product = ['/dp/', '/gp/aw/d/', '/gp/product/'].some(p => path.startsWith(p));
                const home = ['/', '/gp/aw', '/gp/aw/'].includes(path) ||
                  /^\\/gp\\/gw\\/ajax\\/mshop\\.html(?:\\/ref(?:=|%3[dD])[^/]*)?$/.test(path);
                return {
                  search,
                  shopping: location.protocol === 'https:' && !location.username && !location.password &&
                    ['amazon.in', 'www.amazon.in', 'm.amazon.in'].includes(location.hostname) &&
                    (search || product || home)
                };
              }
              if (!scope().shopping || document.getElementById(styleId)) return;
              const brandAdSelector = '[data-component-type^="sbv-video-"],.sb-video-creative';
              const placementSelector = '.ape-wrapper,.ape-placement,.mobile-ad-container,.sp_top_divider,' +
                '.sponsored-products-detail-mobile,[cel_widget_id^="sp_phoneapp_"],' +
                '[cel_widget_id^="adplacements:"],[data-cel-widget^="adplacements:"],' +
                '[class*="_ad-placements-"],[class*="csm-strategy-id-ad-placements-"]';
              const placementOwnerSelector = 'li.a-carousel-card,[class*="_tile-wrapper_"],.s-result-item,' +
                '.gwm-widget,.gwm-widget-atf,.sp_top_divider,[data-feature-name="mobile-dp-ilm"],' +
                '[data-feature-name="universal-hero-quick-promo"]';
              const adSelector = '.AdHolder,[data-component-type="sp-sponsored-result"],' +
                '[data-window-shopper-ad],' + brandAdSelector + ',' + placementSelector;
              const adMarker = brandAdSelector + ',.puis-sponsored-label-text,a[href*="/sspa/click"],[aria-label^="Sponsored Ad -"],' +
                '[aria-label^="View Sponsored information"],[aria-label^="Sponsored ad from"],' +
                '[aria-label^="Leave feedback on Sponsored"],.hybrid-sponsored-label,.hybrid-widget-sponsored-label,' +
                '.p13n-sc-unified-ad-label,.w1-sponsored-label-pill,' + placementSelector;
              const subcategorySelector = '[cel_widget_id^="MAIN-SEARCH_TILES-"]';
              const nowTraySelector = '[cel_widget_id^="tez-search-recs-carousel-mobile_"]';
              const style = document.createElement('style');
              style.id = styleId;
              style.textContent = (hideAds ? adSelector + '{display:none!important}' +
                'html:not([data-window-shopper-ready]) .s-main-slot,' +
                'html:not([data-window-shopper-ready]) .s-main-slot *,' +
                'html:not([data-window-shopper-ready]) #gwm-Deck,' +
                'html:not([data-window-shopper-ready]) #gwm-Deck *{visibility:hidden!important}' : '') +
                (hideSubcategories ? 'html[data-window-shopper-search] .s-main-slot ' + subcategorySelector +
                  ',html[data-window-shopper-search] .s-main-slot [data-window-shopper-subcategory]{display:none!important}' : '') +
                (hideNowTray ? 'html[data-window-shopper-search] .s-main-slot ' + nowTraySelector +
                  ',html[data-window-shopper-search] .s-main-slot [data-window-shopper-now-tray]{display:none!important}' : '') +
                '#' + buttonId + ',#' + optionId + '{cursor:pointer;touch-action:manipulation}' +
                '#' + buttonId + '[aria-disabled="true"],#' + optionId + '[aria-disabled="true"]{opacity:.5;cursor:default}' +
                '#' + buttonId + ':focus-visible,#' + optionId + ':focus-visible{outline:3px solid #007185;outline-offset:3px}' +
                '.window-shopper-sort-fallback{padding:8px 12px}' +
                '.window-shopper-sort-fallback #' + buttonId + '{display:inline-block;padding:8px 12px;' +
                'border:1px solid #d5d9d9;border-radius:8px;background:white;color:#0f1111;' +
                'font:14px "Amazon Ember",Arial,sans-serif}';
              const originalOrder = new WeakMap();
              const knownCounts = new Map();
              let nextOrder = 0, sorted = false, pending = false, updateTimer;
              let lastPath = location.pathname;
              function countLabel(label) {
                const match = label.trim().match(/^(\\d[\\d,]*(?:\\.\\d+)?)\\s*(k|m|l|lakhs?|crores?)?\\s*\\+?\\s+(?:ratings?|reviews?)$/i);
                if (!match) return -1;
                const number = match[1], integer = number.split('.')[0];
                if (integer.includes(',') && !/^\\d{1,3}(,\\d{3})+$/.test(integer) &&
                    !/^\\d{1,2}(,\\d{2})*,\\d{3}$/.test(integer)) return -1;
                if (!match[2] && number.includes('.')) return -1;
                const unit = (match[2] || '').toLowerCase();
                const factor = {k:1000, m:1000000, l:100000, lakh:100000, lakhs:100000,
                  crore:10000000, crores:10000000}[unit] || 1;
                const parts = number.replaceAll(',', '').split('.');
                const numerator = Number(parts.join('')) * factor;
                const value = numerator / (10 ** (parts[1] || '').length);
                return Number.isSafeInteger(numerator) && Number.isSafeInteger(value) ? value : -1;
              }
              function ratingCount(card) {
                const asin = card.getAttribute('data-asin');
                for (const node of card.querySelectorAll('[aria-label]')) {
                  const count = countLabel(node.getAttribute('aria-label'));
                  if (count >= 0) {
                    knownCounts.set(asin, count);
                    return count;
                  }
                }
                return knownCounts.get(asin) ?? -1;
              }
              function matching(root, selector) {
                const descendants = root.querySelectorAll(selector);
                return root.matches?.(selector) ? [root, ...descendants] : descendants;
              }
              function adContainer(marker) {
                const search = marker.closest('.s-main-slot');
                const row = marker.closest('.s-result-item,[data-asin]');
                if (row && search?.contains(row)) return row;
                const placement = marker.closest(placementSelector);
                if (placement) {
                  return placement.closest('[data-feature-name="sponsoredProducts"]') ||
                    placement.closest(placementOwnerSelector) || placement;
                }
                return marker.closest('[class*="_multi-bundle-card_"]') ||
                  marker.closest('li.a-carousel-card,[class*="_tile-wrapper_"],.s-result-item,[data-asin],' +
                    '.a-cardui,.gwm-widget,.gwm-widget-atf,.celwidget');
              }
              function filterContent(root = document) {
                const state = scope();
                if (!style.isConnected && document.documentElement) {
                  (document.head || document.documentElement).appendChild(style);
                }
                style.disabled = !state.shopping;
                if (document.documentElement) {
                  document.documentElement.toggleAttribute('data-window-shopper-search', state.shopping && state.search);
                }
                if (state.shopping && hideAds) {
                  for (const marker of matching(root, adMarker)) {
                    const ad = adContainer(marker);
                    if (ad && !ad.hasAttribute('data-window-shopper-ad')) {
                      ad.setAttribute('data-window-shopper-ad', '');
                    }
                  }
                }
                if (state.shopping && state.search) {
                  if (hideSubcategories) {
                    for (const widget of matching(root, subcategorySelector)) {
                      const container = widget.closest('.s-main-slot');
                      const row = widget.closest('.s-result-item');
                      if (row && container?.contains(row) && !row.hasAttribute('data-window-shopper-subcategory')) {
                        row.setAttribute('data-window-shopper-subcategory', '');
                      }
                    }
                  }
                  if (hideNowTray) {
                    for (const widget of matching(root, nowTraySelector)) {
                      const row = widget.closest('.s-result-item');
                      if (row && widget.closest('.s-main-slot') && !row.hasAttribute('data-window-shopper-now-tray')) {
                        row.setAttribute('data-window-shopper-now-tray', '');
                      }
                    }
                  }
                }
                if (document.documentElement && document.readyState !== 'loading' &&
                    !document.documentElement.hasAttribute('data-window-shopper-ready')) {
                  document.documentElement.setAttribute('data-window-shopper-ready', '');
                }
              }
              function scheduleUpdate() {
                clearTimeout(updateTimer);
                pending = true;
                updateTimer = setTimeout(update, 150);
              }
              const observer = new MutationObserver(records => {
                const pathChanged = lastPath !== location.pathname;
                lastPath = location.pathname;
                if (pathChanged) filterContent();
                const roots = new Set();
                for (const record of records) {
                  if (record.target.closest?.('#' + buttonId + ',#' + optionId)) continue;
                  const nodes = record.type === 'childList' && record.addedNodes.length ?
                    record.addedNodes : [record.target];
                  for (const node of nodes) {
                    const root = node.nodeType === 1 ? node : node.parentElement;
                    if (root?.isConnected && !root.closest('#' + buttonId + ',#' + optionId)) roots.add(root);
                  }
                }
                let changed = pathChanged;
                for (const root of roots) {
                  filterContent(root);
                  changed ||= !!(root.closest('.s-main-slot,.sf-rib-row,#filter-sort') ||
                    root.querySelector('.s-main-slot,.sf-rib-row,#filter-sort'));
                }
                if (changed) scheduleUpdate();
              });
              window.addEventListener('scroll', () => { if (pending) scheduleUpdate(); }, {passive:true});
              document.addEventListener('DOMContentLoaded', () => { filterContent(); update(); }, {once:true});
              function makeSortControl(id, template, label, closeSheet) {
                const control = document.createElement('a');
                control.id = id;
                control.className = template?.className || 'sf-filter-floatbox aok-inline-block aok-align-bottom';
                control.setAttribute('role', 'button');
                control.setAttribute('tabindex', '0');
                const text = document.createElement('span');
                text.className = 'a-size-small a-color-base puis-normal-weight-text';
                text.textContent = label;
                control.appendChild(text);
                const activate = event => {
                  event.preventDefault();
                  event.stopPropagation();
                  if (control.getAttribute('aria-disabled') === 'true') return;
                  if (closeSheet) control.closest('.a-sheet-web')?.querySelector('button.a-sheet-close')?.click();
                  sorted = true;
                  update();
                  window.scrollTo({top:0, behavior:'instant'});
                };
                control.addEventListener('click', activate);
                control.addEventListener('keydown', event => {
                  if (event.key === 'Enter' || event.key === ' ') activate(event);
                });
                return control;
              }
              function update() {
                clearTimeout(updateTimer);
                pending = false;
                lastPath = location.pathname;
                observer.disconnect();
                try {
                  const state = scope();
                  filterContent();
                  let button = document.getElementById(buttonId);
                  if (!state.shopping || !state.search || !allowSort) {
                    document.getElementById('window-shopper-sort-host')?.remove();
                    document.getElementById(optionId)?.remove();
                  }
                  if (!state.shopping) return;
                  const cards = Array.from(document.querySelectorAll('.s-main-slot .s-result-item[data-asin]'))
                    .filter(card => card.getAttribute('data-asin'));
                  if (!state.search || !allowSort) return;
                  const products = cards.filter(card => !hideAds || !card.closest(adSelector));
                  if (products.length < 2) {
                    document.getElementById('window-shopper-sort-host')?.remove();
                    document.getElementById(optionId)?.remove();
                    return;
                  }
                  const counts = new Map();
                  for (const card of products) {
                    if (!originalOrder.has(card)) originalOrder.set(card, nextOrder++);
                    counts.set(card, ratingCount(card));
                  }
                  const nativePill = Array.from(document.querySelectorAll('.sf-rib-row .s-filter-item-recommended'))
                    .find(pill => !pill.closest('.aok-hidden'));
                  const nativeWrapper = nativePill?.closest('.sf-rib-element');
                  let host = document.getElementById('window-shopper-sort-host');
                  if (!button || !host) {
                    button = makeSortControl(buttonId, nativePill, 'Rating count: High to low', false);
                    host = document.createElement('div');
                    host.id = 'window-shopper-sort-host';
                    host.appendChild(button);
                  }
                  if (nativeWrapper && host.parentElement !== nativeWrapper.parentElement) {
                    host.className = nativeWrapper.className;
                    button.className = nativePill.className;
                    nativeWrapper.after(host);
                  } else if (!host.isConnected) {
                    host.className = 'window-shopper-sort-fallback';
                    document.querySelector('.s-main-slot')?.before(host);
                  }
                  let option = document.getElementById(optionId);
                  const section = document.querySelector('#filter-sort .sf-filter-section');
                  if (!option && section) {
                    option = makeSortControl(optionId, section.querySelector('.sf-filter-floatbox'),
                      'Rating count: High to low', true);
                    section.appendChild(option);
                  }
                  const available = products.some(card => counts.get(card) >= 0);
                  for (const control of [button, option]) {
                    if (!control) continue;
                    if (control.getAttribute('data-sorted') !== String(sorted) ||
                        control.getAttribute('aria-disabled') !== String(!available)) {
                      control.setAttribute('aria-disabled', String(!available));
                      control.setAttribute('aria-label', !available ? 'Rating counts unavailable for loaded products' :
                        'Sort loaded products by rating count, highest first.');
                      control.setAttribute('data-sorted', String(sorted));
                      control.setAttribute('aria-pressed', String(sorted));
                    }
                    control.classList.toggle('s-filter-item-selected', sorted);
                  }
                  if (!sorted) return;
                  const groups = new Map();
                  for (const card of products) {
                    const parent = card.parentElement;
                    if (!groups.has(parent)) groups.set(parent, []);
                    groups.get(parent).push(card);
                  }
                  for (const [parent, current] of groups) {
                    const desired = current.slice().sort((a, b) =>
                      counts.get(b) - counts.get(a) || originalOrder.get(a) - originalOrder.get(b));
                    if (current.every((card, i) => card === desired[i])) continue;
                    const slots = current.map((card, i) => card === desired[i] ? null :
                      parent.insertBefore(document.createComment(''), card));
                    desired.forEach((card, i) => {
                      if (slots[i]) { parent.insertBefore(card, slots[i]); slots[i].remove(); }
                    });
                  }
                } finally {
                  observer.observe(document, {
                    childList:true, subtree:true, characterData:true, attributes:true,
                    attributeFilter:['aria-label', 'class', 'data-asin', 'cel_widget_id', 'data-cel-widget',
                      'data-component-type', 'data-feature-name']
                  });
                }
              }
              update();
            })(
            """ + hideAds + "," + allowSort + "," + hideSubcategories + "," + hideNowTray + ")";
    }
}
