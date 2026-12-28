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

import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.lang.ref.WeakReference;
import java.net.URI;
import java.util.Locale;

/**
 * Pure Android WebView JS bridge and ES5 Settings-row DOM injector for Azota Patches Settings.
 * Holds active {@link WebView} instances solely through a {@link WeakReference}.
 */
public final class AzotaWebViewBridge {

    public static final String JS_BRIDGE_NAME = "__azotaPatches";

    private static final String REFRESH_JS =
            "if(window.__aztRefreshPatchesRow)window.__aztRefreshPatchesRow();";

    private static final String SETTINGS_INJECTOR_JS =
            "(function(){"
            + "var HOST_RE=/(^|\\.)azota\\.vn$/i;"
            + "try{if(!HOST_RE.test(window.location.hostname||'')){return;}}catch(e){return;}"
            + "if(window.__aztPatchesUiInit){"
            + "if(window.__aztRefreshPatchesRow){window.__aztRefreshPatchesRow();}"
            + "return;"
            + "}"
            + "window.__aztPatchesUiInit=true;"
            + "var ROUTE_RE=/(^|[\\/#?&=])(setting|settings|account|profile|tai-khoan|cai-dat|ca-nhan|user)([\\/#?&=]|$)/i;"
            + "var ANCHORS=['\u0110\u0103ng xu\u1ea5t','Log out','Ng\u00f4n ng\u1eef','Language',"
            + "'\u0110\u1ed5i m\u1eadt kh\u1ea9u','Change password','Sinh tr\u1eafc h\u1ecdc','V\u00e2n tay','Biometric'];"
            + "var ROW_ATTR='data-azota-patches-row';"
            + "var FALLBACK_ATTR='data-azota-patches-fallback';"
            + "var LABEL_ATTR='data-azota-patches-label';"
            + "var BADGE_ATTR='data-azota-patches-badge';"
            + "var debounceTimer=null;"
            + "var lastScheduleAt=0;"
            + "var fallbackTimer=null;"
            + "function getTitle(){"
            + "try{"
            + "if(window.__azotaPatches&&window.__azotaPatches.getEntryTitle){"
            + "var t=window.__azotaPatches.getEntryTitle();"
            + "if(t){return String(t);}"
            + "}"
            + "}catch(e){}"
            + "return 'Patches Settings';"
            + "}"
            + "function getBadge(){"
            + "try{"
            + "if(window.__azotaPatches&&window.__azotaPatches.getActiveBadge){"
            + "var b=window.__azotaPatches.getActiveBadge();"
            + "return b?String(b):'';"
            + "}"
            + "}catch(e){}"
            + "return '';"
            + "}"
            + "function applyBadgeStyle(el,text){"
            + "if(!el){return;}"
            + "if(el.textContent!==text){el.textContent=text;}"
            + "var nextDisplay=text?'inline-block':'none';"
            + "if(el.style.display!==nextDisplay){el.style.display=nextDisplay;}"
            + "}"
            + "function createLabel(text){"
            + "var s=document.createElement('span');"
            + "s.setAttribute(LABEL_ATTR,'1');"
            + "s.textContent=text;"
            + "s.style.flex='1 1 auto';"
            + "s.style.overflow='hidden';"
            + "s.style.textOverflow='ellipsis';"
            + "s.style.whiteSpace='nowrap';"
            + "return s;"
            + "}"
            + "function createBadge(text){"
            + "var b=document.createElement('span');"
            + "b.setAttribute(BADGE_ATTR,'1');"
            + "b.style.background='#EAF0F7';"
            + "b.style.color='#2262AE';"
            + "b.style.fontSize='12px';"
            + "b.style.fontWeight='600';"
            + "b.style.padding='2px 8px';"
            + "b.style.borderRadius='999px';"
            + "b.style.marginLeft='8px';"
            + "b.style.whiteSpace='nowrap';"
            + "b.style.flexShrink='0';"
            + "applyBadgeStyle(b,text);"
            + "return b;"
            + "}"
            + "function bindOpen(el){"
            + "el.addEventListener('click',function(ev){"
            + "if(ev&&ev.preventDefault){ev.preventDefault();}"
            + "if(ev&&ev.stopPropagation){ev.stopPropagation();}"
            + "try{"
            + "if(window.__azotaPatches&&window.__azotaPatches.openSettings){"
            + "window.__azotaPatches.openSettings();"
            + "}"
            + "}catch(e){}"
            + "},false);"
            + "}"
            + "function isSettingsRoute(){"
            + "try{"
            + "return ROUTE_RE.test((window.location.pathname||'')+(window.location.hash||''));"
            + "}catch(e){return false;}"
            + "}"
            + "function isVisible(el){"
            + "if(!el||!el.getBoundingClientRect){return false;}"
            + "var r=el.getBoundingClientRect();"
            + "return r.width>0&&r.height>0;"
            + "}"
            + "function isInsideInjectedRow(el){"
            + "var cur=el;"
            + "while(cur&&cur.getAttribute){"
            + "if(cur.getAttribute(ROW_ATTR)==='1'){return true;}"
            + "cur=cur.parentNode;"
            + "}"
            + "return false;"
            + "}"
            + "function matchesAnchorText(raw){"
            + "if(!raw){return false;}"
            + "var norm=raw.replace(/\\s+/g,' ').trim().toLowerCase();"
            + "if(!norm||norm.length>48){return false;}"
            + "for(var i=0;i<ANCHORS.length;i++){"
            + "if(norm===ANCHORS[i].toLowerCase()){return true;}"
            + "}"
            + "return false;"
            + "}"
            + "function findRowContainer(el){"
            + "var best=el;"
            + "var cur=el;"
            + "for(var depth=0;depth<5&&cur&&cur.tagName;depth++){"
            + "var tag=cur.tagName.toUpperCase();"
            + "if(tag==='BODY'||tag==='HTML'||tag==='MAIN'||cur.id==='app'){break;}"
            + "var rect=cur.getBoundingClientRect?cur.getBoundingClientRect():null;"
            + "if(rect&&rect.height>140){break;}"
            + "var role=cur.getAttribute?cur.getAttribute('role'):'';"
            + "var cls=typeof cur.className==='string'?cur.className.toLowerCase():'';"
            + "if(tag==='A'||tag==='BUTTON'||tag==='LI'||role==='button'"
            + "||cls.indexOf('item')!==-1||cls.indexOf('row')!==-1"
            + "||cls.indexOf('tile')!==-1||cls.indexOf('menu')!==-1"
            + "||cls.indexOf('setting')!==-1||cls.indexOf('option')!==-1){"
            + "best=cur;"
            + "}"
            + "cur=cur.parentNode;"
            + "}"
            + "return best;"
            + "}"
            + "function findAnchorRow(){"
            + "var nodes=document.querySelectorAll('a,button,[role=\"button\"],li,div,span,p');"
            + "for(var i=nodes.length-1;i>=0;i--){"
            + "var el=nodes[i];"
            + "if(isInsideInjectedRow(el)){continue;}"
            + "if(el.children&&el.children.length>3){continue;}"
            + "if(!matchesAnchorText(el.textContent)){continue;}"
            + "if(!isVisible(el)){continue;}"
            + "var row=findRowContainer(el);"
            + "if(row&&row.parentNode&&!isInsideInjectedRow(row)){return row;}"
            + "}"
            + "return null;"
            + "}"
            + "function stripInlineHandlers(node){"
            + "if(!node||!node.attributes){return;}"
            + "for(var i=node.attributes.length-1;i>=0;i--){"
            + "var attr=node.attributes[i];"
            + "if(attr&&attr.name&&attr.name.toLowerCase().indexOf('on')===0){"
            + "node.removeAttribute(attr.name);"
            + "}"
            + "}"
            + "}"
            + "function stripAttributes(root){"
            + "var attrs=['id','href','for','name'];"
            + "for(var a=0;a<attrs.length;a++){"
            + "if(root.removeAttribute){root.removeAttribute(attrs[a]);}"
            + "}"
            + "stripInlineHandlers(root);"
            + "}"
            + "function clearFallback(){"
            + "if(fallbackTimer!==null){clearTimeout(fallbackTimer);fallbackTimer=null;}"
            + "}"
            + "function removeFallbackCard(){"
            + "var cards=document.querySelectorAll('['+FALLBACK_ATTR+'=\"1\"]');"
            + "for(var i=0;i<cards.length;i++){"
            + "if(cards[i].parentNode){cards[i].parentNode.removeChild(cards[i]);}"
            + "}"
            + "}"
            + "function injectClonedRow(anchor){"
            + "var clone=anchor.cloneNode(true);"
            + "clone.setAttribute(ROW_ATTR,'1');"
            + "if(clone.tagName&&clone.tagName.toUpperCase()==='BUTTON'){clone.type='button';}"
            + "stripAttributes(clone);"
            + "clone.textContent='';"
            + "clone.style.display='flex';"
            + "clone.style.alignItems='center';"
            + "clone.style.justifyContent='space-between';"
            + "clone.style.cursor='pointer';"
            + "clone.appendChild(createLabel(getTitle()));"
            + "clone.appendChild(createBadge(getBadge()));"
            + "bindOpen(clone);"
            + "anchor.parentNode.insertBefore(clone,anchor.nextSibling);"
            + "clearFallback();"
            + "}"
            + "function injectFallbackCard(){"
            + "clearFallback();"
            + "if(!isSettingsRoute()||document.querySelector('['+ROW_ATTR+'=\"1\"]')){return;}"
            + "var host=document.querySelector('main')||document.getElementById('app')||document.body;"
            + "if(!host){return;}"
            + "var card=document.createElement('button');"
            + "card.type='button';"
            + "card.setAttribute(ROW_ATTR,'1');"
            + "card.setAttribute(FALLBACK_ATTR,'1');"
            + "card.style.display='flex';"
            + "card.style.alignItems='center';"
            + "card.style.justifyContent='space-between';"
            + "card.style.width='calc(100% - 32px)';"
            + "card.style.minHeight='48px';"
            + "card.style.margin='12px 16px';"
            + "card.style.padding='12px 16px';"
            + "card.style.borderRadius='12px';"
            + "card.style.border='1px solid #2262AE';"
            + "card.style.background='#FFFFFF';"
            + "card.style.color='#2262AE';"
            + "card.style.boxSizing='border-box';"
            + "card.style.fontSize='15px';"
            + "card.style.fontWeight='600';"
            + "card.style.textAlign='left';"
            + "card.style.cursor='pointer';"
            + "card.appendChild(createLabel(getTitle()));"
            + "card.appendChild(createBadge(getBadge()));"
            + "bindOpen(card);"
            + "host.appendChild(card);"
            + "}"
            + "window.__aztRefreshPatchesRow=function(){"
            + "try{"
            + "var rows=document.querySelectorAll('['+ROW_ATTR+'=\"1\"]');"
            + "var title=getTitle();"
            + "var badge=getBadge();"
            + "for(var i=0;i<rows.length;i++){"
            + "var lbl=rows[i].querySelector('['+LABEL_ATTR+'=\"1\"]');"
            + "if(lbl&&lbl.textContent!==title){lbl.textContent=title;}"
            + "var bd=rows[i].querySelector('['+BADGE_ATTR+'=\"1\"]');"
            + "if(bd){applyBadgeStyle(bd,badge);}"
            + "}"
            + "}catch(e){}"
            + "};"
            + "function tryInject(){"
            + "try{"
            + "var onRoute=isSettingsRoute();"
            + "if(!onRoute){"
            + "clearFallback();"
            + "removeFallbackCard();"
            + "return;"
            + "}"
            + "if(document.querySelector('['+ROW_ATTR+'=\"1\"]')){"
            + "clearFallback();"
            + "return;"
            + "}"
            + "var anchor=findAnchorRow();"
            + "if(anchor){"
            + "injectClonedRow(anchor);"
            + "return;"
            + "}"
            + "if(fallbackTimer===null){"
            + "fallbackTimer=setTimeout(injectFallbackCard,1500);"
            + "}"
            + "}catch(e){}"
            + "}"
            + "function scheduleCheck(){"
            + "var now=Date.now?Date.now():0;"
            + "if(debounceTimer!==null){"
            + "if(now&&lastScheduleAt&&(now-lastScheduleAt)>=600){return;}"
            + "clearTimeout(debounceTimer);"
            + "}else{"
            + "lastScheduleAt=now;"
            + "}"
            + "debounceTimer=setTimeout(function(){"
            + "debounceTimer=null;"
            + "lastScheduleAt=0;"
            + "tryInject();"
            + "},120);"
            + "}"
            + "function onRouteChange(){"
            + "clearFallback();"
            + "scheduleCheck();"
            + "}"
            + "try{"
            + "if(window.history){"
            + "var origPush=window.history.pushState;"
            + "if(typeof origPush==='function'){"
            + "window.history.pushState=function(){"
            + "var res=origPush.apply(this,arguments);"
            + "onRouteChange();"
            + "return res;"
            + "};"
            + "}"
            + "var origReplace=window.history.replaceState;"
            + "if(typeof origReplace==='function'){"
            + "window.history.replaceState=function(){"
            + "var res=origReplace.apply(this,arguments);"
            + "onRouteChange();"
            + "return res;"
            + "};"
            + "}"
            + "}"
            + "window.addEventListener('popstate',onRouteChange,false);"
            + "window.addEventListener('hashchange',onRouteChange,false);"
            + "if(typeof MutationObserver!=='undefined'){"
            + "var obs=new MutationObserver(scheduleCheck);"
            + "var target=document.documentElement||document.body;"
            + "if(target){obs.observe(target,{childList:true,subtree:true});}"
            + "}"
            + "if(document.readyState==='loading'){"
            + "document.addEventListener('DOMContentLoaded',scheduleCheck,false);"
            + "}else{"
            + "scheduleCheck();"
            + "}"
            + "}catch(e){}"
            + "})();";

    private static volatile WeakReference<WebView> activeWebViewRef = new WeakReference<>(null);

    private AzotaWebViewBridge() {
    }

    public static void attach(WebView webView) {
        if (webView == null) {
            return;
        }
        activeWebViewRef = new WeakReference<>(webView);
        try {
            webView.addJavascriptInterface(new BridgeObject(webView), JS_BRIDGE_NAME);
        } catch (Throwable ignored) {
            // Guard older or partially torn-down WebView instances.
        }
    }

    public static String getSettingsInjectorJs() {
        return SETTINGS_INJECTOR_JS;
    }

    static boolean isAllowedUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        try {
            URI uri = URI.create(url.trim());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(scheme) || host == null) {
                return false;
            }
            String lowerHost = host.toLowerCase(Locale.ROOT);
            return "azota.vn".equals(lowerHost)
                    || (lowerHost.endsWith(".azota.vn") && !lowerHost.startsWith("."));
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    static boolean openSettingsIfAllowed(String url) {
        if (!isAllowedUrl(url)) {
            return false;
        }
        AzotaRuntime.openSettings();
        return true;
    }

    public static void reloadActiveWebView() {
        final WeakReference<WebView> ref = activeWebViewRef;
        if (ref.get() == null) {
            return;
        }
        runOnMainThread(() -> {
            WebView webView = ref.get();
            if (webView == null) {
                return;
            }
            try {
                webView.reload();
            } catch (Throwable ignored) {
                // Guard WebView instances detached or destroyed mid-dispatch.
            }
        });
    }

    public static void refreshInjectedRow() {
        final WeakReference<WebView> ref = activeWebViewRef;
        if (ref.get() == null) {
            return;
        }
        runOnMainThread(() -> {
            WebView webView = ref.get();
            if (webView == null) {
                return;
            }
            try {
                webView.evaluateJavascript(REFRESH_JS, null);
            } catch (Throwable ignored) {
                // Guard WebView instances detached or destroyed mid-dispatch.
            }
        });
    }

    private static void runOnMainThread(Runnable action) {
        try {
            Looper main = Looper.getMainLooper();
            if (main != null && Looper.myLooper() != main) {
                new Handler(main).post(action);
                return;
            }
        } catch (RuntimeException ignored) {
            // Pure-JVM unit tests do not initialize Android Looper.
        }
        action.run();
    }

    static final class BridgeObject {
        private final WeakReference<WebView> ownerRef;

        BridgeObject(WebView owner) {
            this.ownerRef = new WeakReference<>(owner);
        }
        @JavascriptInterface
        public boolean isWebAntiWatcherEnabled() {
            return AzotaSettings.isWebAntiWatcherActive();
        }

        @JavascriptInterface
        public String getLanguage() {
            return AzotaSettings.resolveEffectiveLanguage();
        }

        @JavascriptInterface
        public String getEntryTitle() {
            return AzotaStrings.current().entryTitle;
        }

        @JavascriptInterface
        public String getActiveBadge() {
            return AzotaSettings.getActiveBadgeText();
        }

        @JavascriptInterface
        public void openSettings() {
            final WeakReference<WebView> ref = ownerRef;
            runOnMainThread(() -> {
                WebView webView = ref.get();
                if (webView == null) {
                    return;
                }
                String url;
                try {
                    url = webView.getUrl();
                } catch (RuntimeException ignored) {
                    return;
                }
                openSettingsIfAllowed(url);
            });
        }
    }
}
