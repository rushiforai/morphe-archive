package app.polishapps.extension.openfm;

import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Filters the open.fm web app, which is what the Android app shows.
 *
 * <p>Two layers, because WP serves much of its traffic from disguised paths on open.fm and www.wp.pl:
 * <ul>
 *   <li>{@link #script()} runs at document start. It checks the URLs of requests, scripts, images and
 *       frames after decoding them with the ad library's own {@code WP.crux.unmess}.</li>
 *   <li>{@link #intercept} answers requests to the plain hosts natively, including those of frames.</li>
 * </ul>
 * {@link #blockAds()}, {@link #blockTelemetry()} and {@link #removeTv()} are turned on by the Remove
 * ads, Block telemetry and Remove TV patches.
 */
@SuppressWarnings("unused")
public final class WebFilter {
    private static final String[] AD_HOSTS = {
            "doubleclick.net", "googlesyndication.com", "googleadservices.com", "adservice.google.com",
            "imasdk.googleapis.com", "amazon-adsystem.com", "adform.net", "criteo.com", "criteo.net",
            "adnxs.com", "adnxs-simple.com", "rubiconproject.com", "pubmatic.com", "casalemedia.com",
            "openx.net", "rek.www.wp.pl",
    };

    /** WP's header bidding (Prebid) bundle, which runs the auctions with the hosts above. */
    private static final String[] AD_PATHS = {"/wppbjs/"};

    private static final String[] TELEMETRY_HOSTS = {
            "dot.wp.pl", "sentry-openfm-frontend.wp.pl", "googletagmanager.com", "google-analytics.com",
            "analytics.google.com", "app-measurement.com", "connect.facebook.net", "gemius.pl",
            "litix.io", "singular.net",
    };

    /**
     * Turns off WP's advertising API. wpjslib publishes it on {@code window.WP} with
     * {@code Object.defineProperty}, which is wrapped here:
     * <ul>
     *   <li>{@code WP.gaf}, the display ad API: the methods that register or load slots do nothing.</li>
     *   <li>{@code WP.player}, the audio and video player factory: every player is created with
     *       {@code adv: false}, and every clip passed to its {@code setClipData} gets the same.
     *       The player skips a preroll or midroll when either is false. wpjslib defines the factory
     *       twice, first as a queueing stub and then from the player library.</li>
     * </ul>
     * The account is left as it is, so nothing that needs Open FM Premium is unlocked.
     */
    private static final String ADS_SCRIPT = ""
            + "  var define = Object.defineProperty;\n"
            + "  var isObject = function (v) { return !!v && typeof v === 'object'; };\n"
            // An accessor on the instance, so that later assignments are filtered too.
            + "  function filtered(target, key, value, filter) {\n"
            + "    var current = filter(value);\n"
            + "    define(target, key, {configurable: true, enumerable: true,\n"
            + "      get: function () { return current; },\n"
            + "      set: function (v) { current = filter(v); }});\n"
            + "  }\n"
            + "  function noAdvConfig(config) {\n"
            + "    if (isObject(config)) config.adv = false;\n"
            + "    return config;\n"
            + "  }\n"
            + "  function noAdvClip(setClipData) {\n"
            + "    if (typeof setClipData !== 'function' || setClipData.__ofm) return setClipData;\n"
            + "    var wrapped = function (data) {\n"
            + "      (Array.isArray(data) ? data : [data]).forEach(noAdvConfig);\n"
            + "      return setClipData.apply(this, arguments);\n"
            + "    };\n"
            + "    wrapped.__ofm = true;\n"
            + "    return wrapped;\n"
            + "  }\n"
            + "  function guardPlayer(player) {\n"
            + "    if (isObject(player) && !player.__ofm) {\n"
            + "      define(player, '__ofm', {value: true});\n"
            + "      filtered(player, 'setClipData', player.setClipData, noAdvClip);\n"
            + "    }\n"
            + "    return player;\n"
            + "  }\n"
            // WP.player(config) creates a player, WP.player(index) looks one up.
            + "  function wrapPlayer(Player) {\n"
            + "    var wrapper = new Proxy(Player, {\n"
            + "      apply: function (target, self, args) {\n"
            + "        noAdvConfig(args[0]);\n"
            + "        return guardPlayer(Reflect.apply(target, self, args));\n"
            + "      },\n"
            + "      construct: function (target, args, newTarget) {\n"
            + "        noAdvConfig(args[0]);\n"
            + "        return guardPlayer(Reflect.construct(target, args,\n"
            + "          newTarget === wrapper ? target : newTarget));\n"
            + "      }\n"
            + "    });\n"
            + "    return wrapper;\n"
            + "  }\n"
            // wpjslib reads the property back while defining it and expects its own function there,
            // so the wrapper only takes over once that script is done.
            + "  function playerDescriptor(descriptor) {\n"
            + "    var original = descriptor.value;\n"
            + "    var wrapper = wrapPlayer(original);\n"
            + "    var live = false;\n"
            + "    queueMicrotask(function () { live = true; });\n"
            + "    return {configurable: !!descriptor.configurable, enumerable: !!descriptor.enumerable,\n"
            + "      get: function () { return live ? wrapper : original; }};\n"
            + "  }\n"
            + "  var slotMethods = ['registerSlot', 'registerPlaceholder', 'registerAlternativeSlot',\n"
            + "    'registerSticky', 'registerWelcomeScreen', 'registerFarewellScreen',\n"
            + "    'registerCommercialBreak', 'loadAndRunBunch', 'loadAndRunSlots', 'loadBunch',\n"
            + "    'loadSlots'];\n"
            + "  function patchGaf(gaf) {\n"
            + "    var copy = {};\n"
            + "    Object.getOwnPropertyNames(gaf).forEach(function (key) {\n"
            + "      define(copy, key, {configurable: true, enumerable: true,\n"
            + "        get: function () { return gaf[key]; },\n"
            + "        set: function (v) { gaf[key] = v; }});\n"
            + "    });\n"
            + "    slotMethods.forEach(function (key) {\n"
            + "      define(copy, key, {configurable: true, enumerable: true, writable: false,\n"
            + "        value: function () { return Promise.resolve(); }});\n"
            + "    });\n"
            + "    return copy;\n"
            + "  }\n"
            + "  Object.defineProperty = function (target, key, descriptor) {\n"
            + "    if ((key === 'gaf' || key === 'player') && target === window.WP\n"
            + "        && descriptor && descriptor.value) {\n"
            + "      try {\n"
            + "        if (key === 'player') descriptor = playerDescriptor(descriptor);\n"
            + "        else descriptor = {configurable: descriptor.configurable,\n"
            + "          enumerable: descriptor.enumerable, value: patchGaf(descriptor.value)};\n"
            + "      } catch (e) { console.warn('[ofm] ad hook failed for ' + key, e); }\n"
            + "    }\n"
            + "    return define.call(Object, target, key, descriptor);\n"
            + "  };\n";

    /**
     * Hides what the web app renders itself: the box that reserves room for a banner (WP logo and
     * "REKLAMA"), which stays empty with slot loading off, and the Premium upsell banner.
     */
    private static final String[] ADS_CSS = {
            ".Placeholder",
            "[class*=\"banner_bannerPremium\"]",
    };

    /**
     * Every way into the TV channels, which play in WP's Pilot service: the home page carousel, the
     * header icon, the menu and footer links, and the Pilot promos. The {@code :has} selector also
     * removes the list item around a link, so no gap or "new" dot is left behind.
     */
    private static final String[] TV_CSS = {
            "#kanaly-tv",
            "li:has(> a[href^=\"/kanaly-tv\"])",
            "a[href^=\"/kanaly-tv\"]",
            ".tv-promo",
            ".tv-offer",
            ".tv-sheet",
            "[class*=\"bannerPilot\"]",
    };

    /** A link from outside the app can still open the TV page, so it goes to the home page instead. */
    private static final String TV_SCRIPT = ""
            + "  if (location.pathname.indexOf('/kanaly-tv') === 0) location.replace('/' + location.search);\n";

    /** Needs {@code rules}, the selectors to hide. One rule each, so an unsupported selector only drops itself. */
    private static final String STYLE_SCRIPT = ""
            + "  document.addEventListener('DOMContentLoaded', function () {\n"
            + "    var style = document.createElement('style');\n"
            + "    style.textContent = rules.map(function (r) { return r + '{display:none!important}'; }).join('');\n"
            + "    (document.head || document.documentElement).appendChild(style);\n"
            + "  });\n";

    /** Needs {@code hosts} and {@code paths}, the block lists. */
    private static final String GUARD_SCRIPT = ""
            + "  function isBlocked(url) {\n"
            + "    try {\n"
            + "      var parsed = new URL(url, location.href);\n"
            + "      var crux = window.WP && window.WP.crux;\n"
            + "      if (crux && crux.unmess && /^\\/[\\w-]{40,}/.test(parsed.pathname)) {\n"
            + "        parsed = new URL(crux.unmess(parsed.href), location.href);\n"
            + "      }\n"
            + "      var host = parsed.hostname;\n"
            + "      return hosts.some(function (h) { return host === h || host.endsWith('.' + h); })\n"
            + "        || paths.some(function (p) { return parsed.pathname.indexOf(p) >= 0; });\n"
            + "    } catch (e) { return false; }\n"
            + "  }\n"
            + "  var nativeFetch = window.fetch;\n"
            + "  if (nativeFetch) window.fetch = function (input) {\n"
            + "    var url = input && input.url ? input.url : input;\n"
            + "    if (isBlocked(url)) return Promise.resolve(new Response(null, {status: 204}));\n"
            + "    return nativeFetch.apply(this, arguments);\n"
            + "  };\n"
            + "  var beacon = navigator.sendBeacon;\n"
            + "  if (beacon) navigator.sendBeacon = function (url) {\n"
            + "    return isBlocked(url) ? true : beacon.apply(this, arguments);\n"
            + "  };\n"
            + "  var open = XMLHttpRequest.prototype.open;\n"
            + "  XMLHttpRequest.prototype.open = function (method, url) {\n"
            + "    var args = Array.prototype.slice.call(arguments);\n"
            + "    if (isBlocked(url)) { args[0] = 'GET'; args[1] = 'data:text/plain,'; }\n"
            + "    return open.apply(this, args);\n"
            + "  };\n"
            // A blocked script or image is swapped for an empty one, so that its load event still fires.
            + "  var empty = {SCRIPT: 'data:text/javascript,', IFRAME: 'about:blank',\n"
            + "    IMG: 'data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7'};\n"
            + "  function safe(element, url) {\n"
            + "    var replacement = empty[element.tagName];\n"
            + "    return replacement && isBlocked(url) ? replacement : url;\n"
            + "  }\n"
            + "  [HTMLScriptElement, HTMLImageElement, HTMLIFrameElement].forEach(function (type) {\n"
            + "    var src = Object.getOwnPropertyDescriptor(type.prototype, 'src');\n"
            + "    if (!src || !src.set) return;\n"
            + "    Object.defineProperty(type.prototype, 'src', {configurable: true, enumerable: true,\n"
            + "      get: src.get,\n"
            + "      set: function (v) { src.set.call(this, safe(this, v)); }});\n"
            + "  });\n"
            + "  var setAttribute = Element.prototype.setAttribute;\n"
            + "  Element.prototype.setAttribute = function (name, value) {\n"
            + "    if (name === 'src') value = safe(this, value);\n"
            + "    return setAttribute.call(this, name, value);\n"
            + "  };\n";

    private WebFilter() {
    }

    /** The Remove ads patch makes this return true. */
    private static boolean blockAds() {
        return false;
    }

    /** The Block telemetry patch makes this return true. */
    private static boolean blockTelemetry() {
        return false;
    }

    /** The Remove TV patch makes this return true. */
    private static boolean removeTv() {
        return false;
    }

    public static String script() {
        List<String> rules = new ArrayList<>();
        if (blockAds()) rules.addAll(Arrays.asList(ADS_CSS));
        if (removeTv()) rules.addAll(Arrays.asList(TV_CSS));
        return "(function () {\n"
                + "  if (window.__ofmFilter) return;\n"
                + "  window.__ofmFilter = true;\n"
                + "  var hosts = " + jsArray(blockedHosts()) + ";\n"
                + "  var paths = " + jsArray(blockAds() ? Arrays.asList(AD_PATHS) : new ArrayList<String>()) + ";\n"
                + "  var rules = " + jsArray(rules) + ";\n"
                + GUARD_SCRIPT
                + STYLE_SCRIPT
                + (blockAds() ? ADS_SCRIPT : "")
                + (removeTv() ? TV_SCRIPT : "")
                + "})();";
    }

    /** Returns an empty response for a blocked request, or null to let the WebView load it. */
    public static WebResourceResponse intercept(WebResourceRequest request) {
        if (request == null || request.isForMainFrame()) return null;
        Uri url = request.getUrl();
        String host = url == null ? null : url.getHost();
        if (host == null) return null;
        for (String blocked : blockedHosts()) {
            if (host.equals(blocked) || host.endsWith("." + blocked)) {
                return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
            }
        }
        return null;
    }

    private static List<String> blockedHosts() {
        List<String> hosts = new ArrayList<>();
        if (blockAds()) hosts.addAll(Arrays.asList(AD_HOSTS));
        if (blockTelemetry()) hosts.addAll(Arrays.asList(TELEMETRY_HOSTS));
        return hosts;
    }

    /** Only used with the constant lists above, which contain no single quotes or backslashes. */
    private static String jsArray(List<String> values) {
        StringBuilder array = new StringBuilder("[");
        for (String value : values) {
            if (array.length() > 1) array.append(',');
            array.append('\'').append(value).append('\'');
        }
        return array.append(']').toString();
    }
}
