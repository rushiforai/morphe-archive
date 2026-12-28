/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.azota;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AzotaWebViewBridgeTest {

    @BeforeEach
    void setUp() {
        AzotaSettings.resetForTest();
        AzotaRuntime.resetForTest();
    }

    @AfterEach
    void tearDown() {
        AzotaSettings.resetForTest();
        AzotaRuntime.resetForTest();
    }

    @Test
    void bridgeObjectDelegatesSynchronousQueriesToSettings() throws Exception {
        assertEquals("__azotaPatches", AzotaWebViewBridge.JS_BRIDGE_NAME);

        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        AzotaSettings.setPrefsForTest(prefs, new InMemorySharedPreferences());

        AzotaWebViewBridge.BridgeObject bridge = new AzotaWebViewBridge.BridgeObject(null);

        // All 5 bridge methods must carry @JavascriptInterface
        for (String name : new String[]{
                "isWebAntiWatcherEnabled",
                "getLanguage",
                "getEntryTitle",
                "getActiveBadge",
                "openSettings"
        }) {
            Method m = AzotaWebViewBridge.BridgeObject.class.getDeclaredMethod(name);
            assertTrue(m.isAnnotationPresent(JavascriptInterface.class),
                    "Missing @JavascriptInterface on " + name);
        }

        // Web anti-watcher tracks master + child synchronously
        assertTrue(bridge.isWebAntiWatcherEnabled());
        AzotaSettings.WEB_ANTI_WATCHER_JS.set(prefs, false);
        assertFalse(bridge.isWebAntiWatcherEnabled());
        AzotaSettings.WEB_ANTI_WATCHER_JS.set(prefs, true);
        AzotaSettings.APP_LEAVE_MASTER.set(prefs, false);
        assertFalse(bridge.isWebAntiWatcherEnabled());
        AzotaSettings.APP_LEAVE_MASTER.set(prefs, true);
        assertTrue(bridge.isWebAntiWatcherEnabled());

        // Language & entry title follow AzotaSettings.resolveEffectiveLanguage()
        AzotaSettings.DISPLAY_LANGUAGE.set(prefs, "vi");
        assertEquals("vi", bridge.getLanguage());
        assertEquals("Cài đặt bản vá", bridge.getEntryTitle());

        AzotaSettings.DISPLAY_LANGUAGE.set(prefs, "en");
        assertEquals("en", bridge.getLanguage());
        assertEquals("Patches Settings", bridge.getEntryTitle());

        // Active badge follows AzotaSettings.getActiveBadgeText()
        assertEquals("", bridge.getActiveBadge());
        AzotaSettings.markAppLeaveWatcherPatchApplied();
        assertEquals("1/1", bridge.getActiveBadge());
        AzotaSettings.markAllowScreenshotsPatchApplied();
        AzotaSettings.ALLOW_SCREENSHOTS_MASTER.set(prefs, false);
        assertEquals("1/2", bridge.getActiveBadge());

        // openSettingsIfAllowed() gates on HTTPS *.azota.vn / azota.vn origins
        Activity fakeActivity = allocateInstance(Activity.class);
        Field activityRefField = AzotaRuntime.class.getDeclaredField("currentActivityRef");
        activityRefField.setAccessible(true);
        activityRefField.set(null, new WeakReference<>(fakeActivity));

        List<Activity> opened = new ArrayList<>();
        AzotaRuntime.setSettingsOpener(opened::add);

        // No WebView attached -> bridge.openSettings() fails closed
        bridge.openSettings();
        assertEquals(0, opened.size());

        // Disallowed origin -> blocked
        assertFalse(AzotaWebViewBridge.openSettingsIfAllowed("https://evil.example/settings"));
        assertEquals(0, opened.size());

        // Allowed origin -> opens settings
        assertTrue(AzotaWebViewBridge.openSettingsIfAllowed("https://student2.azota.vn/settings"));
        assertEquals(1, opened.size());
        assertSame(fakeActivity, opened.get(0));
    }

    @Test
    void isAllowedUrlRestrictsToHttpsAzotaOrigins() {
        assertTrue(AzotaWebViewBridge.isAllowedUrl("https://student2.azota.vn/settings"));
        assertTrue(AzotaWebViewBridge.isAllowedUrl("https://azota.vn/"));
        assertTrue(AzotaWebViewBridge.isAllowedUrl("HTTPS://SUB.DOMAIN.AZOTA.VN/path?a=1"));
        assertTrue(AzotaWebViewBridge.isAllowedUrl("https://azota.vn:443/"));

        assertFalse(AzotaWebViewBridge.isAllowedUrl("http://student2.azota.vn/"));
        assertFalse(AzotaWebViewBridge.isAllowedUrl("https://evil-azota.vn/"));
        assertFalse(AzotaWebViewBridge.isAllowedUrl("https://azota.vn.evil.com/"));
        assertFalse(AzotaWebViewBridge.isAllowedUrl("https://.azota.vn/"));
        assertFalse(AzotaWebViewBridge.isAllowedUrl("https://azota.vn@evil.com/"));
        assertFalse(AzotaWebViewBridge.isAllowedUrl("javascript:alert(1)"));
        assertFalse(AzotaWebViewBridge.isAllowedUrl("about:blank"));
        assertFalse(AzotaWebViewBridge.isAllowedUrl("https://"));
        assertFalse(AzotaWebViewBridge.isAllowedUrl(null));
        assertFalse(AzotaWebViewBridge.isAllowedUrl(""));
        assertFalse(AzotaWebViewBridge.isAllowedUrl("   "));
    }

    @Test
    void settingsInjectorJsContainsRequiredHooksAndFallback() {
        String js = AzotaWebViewBridge.getSettingsInjectorJs();
        assertNotNull(js);
        assertFalse(js.isBlank());

        // Idempotency guard & row/badge markers
        assertTrue(js.contains("__aztPatchesUiInit"));
        assertTrue(js.contains("data-azota-patches-row"));
        assertTrue(js.contains("data-azota-patches-badge"));
        assertTrue(js.contains("display"));
        assertTrue(js.contains("none"));

        // SPA navigation & DOM observation hooks
        assertTrue(js.contains("pushState"));
        assertTrue(js.contains("replaceState"));
        assertTrue(js.contains("popstate"));
        assertTrue(js.contains("hashchange"));
        assertTrue(js.contains("MutationObserver"));

        // Settings routes
        for (String routeToken : new String[]{
                "setting", "account", "profile", "tai-khoan", "cai-dat", "ca-nhan", "user"
        }) {
            assertTrue(js.contains(routeToken), "Missing route token: " + routeToken);
        }

        // Anchor labels
        for (String label : new String[]{
                "Đăng xuất", "Log out",
                "Ngôn ngữ", "Language",
                "Đổi mật khẩu", "Change password",
                "Sinh trắc học", "Biometric"
        }) {
            assertTrue(js.contains(label), "Missing anchor label: " + label);
        }

        // Bridge calls & live refresh hook
        assertTrue(js.contains("window.__azotaPatches.openSettings()"));
        assertTrue(js.contains("getEntryTitle()"));
        assertTrue(js.contains("getActiveBadge()"));
        assertTrue(js.contains("window.__aztRefreshPatchesRow"));

        // Fallback timer & styling
        assertTrue(js.contains("1500"));
        assertTrue(js.contains("#2262AE"));
        assertTrue(js.contains("#EAF0F7"));
        assertTrue(js.contains("main"));
        assertTrue(js.contains("getElementById('app')") || js.contains("getElementById(\"app\")"));
        assertTrue(js.contains("document.body"));

        // ES5 compatibility (older Android 8.1 WebViews)
        assertFalse(js.contains("?."), "ES5 script must not contain optional chaining");
        assertFalse(js.contains("??"), "ES5 script must not contain nullish coalescing");
        assertFalse(js.contains("=>"), "ES5 script must not contain arrow functions");
        assertFalse(js.contains("const "), "ES5 script must not contain const");
        assertFalse(js.contains("let "), "ES5 script must not contain let");

        // Regression guards: origin gate, route gate before findAnchorRow, fallback removal, styling, observer
        assertTrue(js.contains("var HOST_RE=/(^|\\.)azota\\.vn$/i;"));
        int hostCheckIdx = js.indexOf("if(!HOST_RE.test(window.location.hostname||'')){return;}");
        int initFlagIdx = js.indexOf("window.__aztPatchesUiInit=true;");
        assertTrue(hostCheckIdx > 0 && hostCheckIdx < initFlagIdx, "HOST_RE check must run before __aztPatchesUiInit");

        int onRouteAssignIdx = js.indexOf("var onRoute=isSettingsRoute();");
        int onRouteGuardIdx = js.indexOf("if(!onRoute){clearFallback();removeFallbackCard();return;}");
        int findAnchorCallIdx = js.indexOf("var anchor=findAnchorRow();");
        assertTrue(onRouteAssignIdx > 0 && onRouteGuardIdx > onRouteAssignIdx && findAnchorCallIdx > onRouteGuardIdx,
                "findAnchorRow() must be gated behind onRoute with fallback cleanup");

        assertTrue(js.contains("if(norm===ANCHORS[i].toLowerCase()){return true;}"),
                "matchesAnchorText must use exact normalized match");
        assertFalse(js.contains("borderLeft"), "fallback card must not apply asymmetric borderLeft");
        assertFalse(js.contains("#1F2937"), "injectClonedRow must not hardcode dark text color");
        assertTrue(js.contains("clone.type='button'"), "cloned button must set type='button'");
        assertTrue(js.contains("FALLBACK_ATTR='data-azota-patches-fallback'"));

        // Verify HOST_RE and ROUTE_RE patterns directly
        Pattern hostPattern = extractJsRegex(js, "HOST_RE");
        assertTrue(hostPattern.matcher("azota.vn").find());
        assertTrue(hostPattern.matcher("student2.azota.vn").find());
        assertFalse(hostPattern.matcher("evil-azota.vn").find());
        assertFalse(hostPattern.matcher("azota.vn.evil.com").find());

        Pattern routePattern = extractJsRegex(js, "ROUTE_RE");
        assertTrue(routePattern.matcher("/settings").find());
        assertTrue(routePattern.matcher("/student/account").find());
        assertTrue(routePattern.matcher("/cai-dat").find());
        assertTrue(routePattern.matcher("#/profile").find());
        assertTrue(routePattern.matcher("#/user").find());
        assertFalse(routePattern.matcher("/superuser").find());
        assertFalse(routePattern.matcher("/browser").find());
        assertFalse(routePattern.matcher("#userId=1").find());

        // FindAnchorRow cheap checks precede getBoundingClientRect/isVisible
        String findFn = js.substring(js.indexOf("function findAnchorRow(){"), js.indexOf("function stripInlineHandlers("));
        int childrenIdx = findFn.indexOf("children.length>3");
        int matchesIdx = findFn.indexOf("matchesAnchorText(el.textContent)");
        int visibleIdx = findFn.indexOf("isVisible(el)");
        assertTrue(childrenIdx > 0 && matchesIdx > childrenIdx && visibleIdx > matchesIdx,
                "cheap checks must precede isVisible(el) in findAnchorRow()");

        // stripAttributes skips descendant traversal since clone.textContent='' clears descendants
        String stripFn = js.substring(js.indexOf("function stripAttributes("), js.indexOf("function clearFallback("));
        assertFalse(stripFn.contains("querySelectorAll"), "stripAttributes should not traverse descendants");

        // Regression guards: avoid MutationObserver loops, match innermost anchor, strip on* handlers
        assertTrue(js.contains("if(el.textContent!==text){el.textContent=text;}"));
        assertTrue(js.contains("if(el.style.display!==nextDisplay){el.style.display=nextDisplay;}"));
        assertTrue(js.contains("if(lbl&&lbl.textContent!==title){lbl.textContent=title;}"));
        assertTrue(js.contains("for(var i=nodes.length-1;i>=0;i--)"));
        assertTrue(js.contains("stripInlineHandlers(root)"));
        assertTrue(js.contains("indexOf('on')===0"));
        assertTrue(js.contains("node.removeAttribute(attr.name)"));
        String tryInjectFn = js.substring(js.indexOf("function tryInject(){"), js.indexOf("function scheduleCheck("));
        assertFalse(tryInjectFn.contains("__aztRefreshPatchesRow"),
                "tryInject must not call __aztRefreshPatchesRow on arbitrary mutations");
    }

    private static Pattern extractJsRegex(String js, String varName) {
        Matcher m = Pattern.compile("var " + Pattern.quote(varName) + "=/(.+?)/i;").matcher(js);
        assertTrue(m.find(), "Missing regex variable: " + varName);
        return Pattern.compile(m.group(1), Pattern.CASE_INSENSITIVE);
    }

    @Test
    void noStrongStaticWebViewField() {
        Class<?>[] forbidden = new Class<?>[]{
                WebView.class,
                Activity.class,
                Dialog.class,
                View.class
        };
        for (Class<?> owner : new Class<?>[]{AzotaWebViewBridge.class, AzotaWebViewBridge.BridgeObject.class}) {
            for (Field field : owner.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> type = field.getType();
                for (Class<?> bad : forbidden) {
                    assertFalse(bad.isAssignableFrom(type),
                            "Static field " + owner.getSimpleName() + "." + field.getName()
                                    + " must not hold strong reference to " + bad.getName());
                }
            }
        }
    }

    @Test
    void multiWebViewBridgeValidatesOwnerUrlNotActiveWebView() throws Exception {
        Activity fakeActivity = allocateInstance(Activity.class);
        Field activityRefField = AzotaRuntime.class.getDeclaredField("currentActivityRef");
        activityRefField.setAccessible(true);
        activityRefField.set(null, new WeakReference<>(fakeActivity));

        List<Activity> opened = new ArrayList<>();
        AzotaRuntime.setSettingsOpener(opened::add);

        StubWebView evilWebView = allocateInstance(StubWebView.class);
        evilWebView.url = "https://evil.example/page";
        StubWebView azotaWebView = allocateInstance(StubWebView.class);
        azotaWebView.url = "https://student2.azota.vn/settings";

        AzotaWebViewBridge.attach(evilWebView);
        AzotaWebViewBridge.attach(azotaWebView);

        assertEquals(AzotaWebViewBridge.JS_BRIDGE_NAME, evilWebView.attachedName);
        assertEquals(AzotaWebViewBridge.JS_BRIDGE_NAME, azotaWebView.attachedName);
        assertTrue(evilWebView.attachedBridge instanceof AzotaWebViewBridge.BridgeObject);
        assertTrue(azotaWebView.attachedBridge instanceof AzotaWebViewBridge.BridgeObject);

        AzotaWebViewBridge.BridgeObject evilBridge = (AzotaWebViewBridge.BridgeObject) evilWebView.attachedBridge;
        AzotaWebViewBridge.BridgeObject azotaBridge = (AzotaWebViewBridge.BridgeObject) azotaWebView.attachedBridge;

        // activeWebViewRef points to azotaWebView, but evilBridge must still validate its own WebView URL.
        evilBridge.openSettings();
        assertEquals(0, opened.size());

        azotaBridge.openSettings();
        assertEquals(1, opened.size());
        assertSame(fakeActivity, opened.get(0));

        // Attaching another untrusted WebView updates activeWebViewRef without breaking azotaBridge.
        StubWebView otherEvilWebView = allocateInstance(StubWebView.class);
        otherEvilWebView.url = "https://evil2.example/page";
        AzotaWebViewBridge.attach(otherEvilWebView);
        AzotaWebViewBridge.BridgeObject otherEvilBridge =
                (AzotaWebViewBridge.BridgeObject) otherEvilWebView.attachedBridge;

        azotaBridge.openSettings();
        assertEquals(2, opened.size());

        otherEvilBridge.openSettings();
        assertEquals(2, opened.size());
    }

    @Test
    void unboundWebViewHelpersAreSafeNoOps() {
        assertDoesNotThrow(() -> AzotaWebViewBridge.attach(null));
        assertDoesNotThrow(AzotaWebViewBridge::reloadActiveWebView);
        assertDoesNotThrow(AzotaWebViewBridge::refreshInjectedRow);
    }

    private static final class StubWebView extends WebView {
        String url;
        Object attachedBridge;
        String attachedName;

        StubWebView() {
            super((Context) null);
        }

        @Override
        public String getUrl() {
            return url;
        }

        @Override
        public void addJavascriptInterface(Object object, String name) {
            this.attachedBridge = object;
            this.attachedName = name;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T allocateInstance(Class<T> type) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Method allocate = unsafeClass.getMethod("allocateInstance", Class.class);
        return (T) allocate.invoke(unsafe, type);
    }
}
