package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fast, viewport-first, context-preserving DOM translator (Chrome-grade grammar).
 * - Preserves inline tags (<a>, <b>, <span>) using Chrome's native <a i=0>...</a> marker so Google NMT
 *   produces accurate Russian/Slavic declensions and preserves brand/device names.
 * - Sends visible-screen blocks FIRST (~250-350ms to first visible translation) and remaining blocks in 4 parallel threads.
 * - Supports both SBrowserMainActivity (native TransBar) and CustomTabActivity (Telegram links + Chrome-style banner).
 */
public final class SBrowserXDomTranslator {
    private static final String TAG = "SBrowserXDomTrans";
    private static final ExecutorService POOL = Executors.newFixedThreadPool(4);
    private static final ExecutorService GEMINI_POOL = Executors.newFixedThreadPool(2);
    private static final AtomicInteger GENERATION = new AtomicInteger(0);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final String EXTRACT_BLOCKS_JS =
            "(function(){"
            + "var skip={SCRIPT:1,STYLE:1,NOSCRIPT:1,TEXTAREA:1,CODE:1,PRE:1,SVG:1,IFRAME:1,CANVAS:1,MATH:1};"
            + "var inlineTags={A:1,B:1,STRONG:1,I:1,EM:1,SPAN:1,SMALL:1,MARK:1,U:1,S:1,SUB:1,SUP:1,ABBR:1,TIME:1,CITE:1,Q:1};"
            + "function hasBlockChild(el){"
            + "  for(var c=el.firstElementChild;c;c=c.nextElementSibling){"
            + "    if(c.tagName==='SVG'||c.tagName==='IMG'||c.tagName==='CANVAS'||c.tagName==='INPUT'||c.tagName==='SELECT'||c.tagName==='VIDEO'||c.tagName==='IFRAME')return true;"
            + "    if(!inlineTags[c.tagName]&&!skip[c.tagName])return true;"
            + "    if(hasBlockChild(c))return true;"
            + "  }"
            + "  return false;"
            + "}"
            + "function esc(s){return s.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');}"
            + "function serialize(el,saved){"
            + "  var out='';"
            + "  for(var n=el.firstChild;n;n=n.nextSibling){"
            + "    if(n.nodeType===3){out+=esc(n.nodeValue);}"
            + "    else if(n.nodeType===1&&!skip[n.tagName]){"
            + "      if(n.getAttribute&&n.getAttribute('aria-hidden')==='true')continue;"
            + "      if(n.tagName==='A'&&n.getAttribute('href')){"
            + "        var inner=serialize(n,saved);"
            + "        if(inner&&inner.trim()){var idx=saved.length;saved.push(n);out+='<a i='+idx+'>'+inner+'</a>';}"
            + "        else{out+=inner;}"
            + "      }else if(inlineTags[n.tagName]){"
            + "        out+=serialize(n,saved);"
            + "      }else{out+=' ';}"
            + "    }"
            + "  }"
            + "  return out;"
            + "}"
            + "if(window.__sbxBlocks){for(var k=0;k<window.__sbxBlocks.length;k++){try{var b0=window.__sbxBlocks[k];b0.el.removeAttribute('data-sbx-done');b0.el.textContent='';for(var m=0;m<b0.origNodes.length;m++){b0.el.appendChild(b0.origNodes[m].cloneNode(true));}}catch(e){}}window.__sbxBlocks=null;}"
            + "if(!window.__sbxBlocks){"
            + "  try{"
            + "    var containers=document.querySelectorAll('div,article,section,main,td,dd,blockquote,li,a,button,label');"
            + "    var wrapped=0;"
            + "    for(var ci=0;ci<containers.length&&wrapped<400;ci++){"
            + "      var ce=containers[ci];"
            + "      if(ce.getAttribute('data-sbx-done')==='1'||skip[ce.tagName]||ce.closest('[data-sbx-done=\"1\"],script,style,code,pre,noscript,svg,[aria-hidden=true]'))continue;"
            + "      if(!hasBlockChild(ce))continue;"
            + "      var hasBrOrMedia=!!ce.querySelector(':scope > br, :scope > svg, :scope > img');"
            + "      var cn=ce.firstChild;"
            + "      while(cn&&wrapped<400){"
            + "        var nxt=cn.nextSibling;"
            + "        if(cn.nodeType===3&&cn.nodeValue){"
            + "          var tv=cn.nodeValue.trim();"
            + "          if((hasBrOrMedia&&tv.length>=2)||tv.length>=25){"
            + "            var sp=document.createElement('span');sp.setAttribute('data-sbx-tn','1');"
            + "            ce.insertBefore(sp,cn);sp.appendChild(cn);wrapped++;"
            + "          }"
            + "        }"
            + "        cn=nxt;"
            + "      }"
            + "    }"
            + "  }catch(we){}"
            + "  var all=document.querySelectorAll('h1,h2,h3,h4,h5,h6,p,li,blockquote,figcaption,dt,dd,td,th,a,button,label,time,div,span');"
            + "  var vis=[],rest=[],seen=new Set();"
            + "  var vh=window.innerHeight||800;"
            + "  var keepBrand=/^(the\\s+)?(youtube|google|google news|telegram|github|reddit|samsung|one ui|galaxy|android|ios|chrome|safari|windows|linux|wi-fi|wifi|usb-c|amoled|webrtc|nfc|bluetooth|discord|spotify|netflix|tiktok|instagram|whatsapp|paypal|play store|app store|sammobile|ebay|amazon|apple|nvidia|amd|intel|qualcomm|snapdragon|bbc|bbc news|cnn|cnbc|reuters|ap|associated press|afp|bloomberg|forbes|fortune|guardian|sun|telegraph|daily telegraph|daily mail|mail online|mailonline|times|financial times|ft|sky news|independent|mirror|daily mirror|express|daily express|evening standard|metro|itv|itv news|channel 4|euronews|al jazeera|nbc|nbc news|abc|abc news|cbs|cbs news|fox news|msnbc|npr|pbs|new york times|nyt|washington post|wsj|wall street journal|usa today|los angeles times|politico|axios|atlantic|time|newsweek|economist|wired|verge|techcrunch|engadget|ars technica|gizmodo|cnet|zdnet|tom's hardware|gsmarena|9to5google|9to5mac|macrumors|android authority|android police|xda|xda developers|nme|rolling stone|variety|hollywood reporter|deadline|espn|ign|kotaku|polygon|pc gamer|eurogamer|london review of books|new statesman|spectator|vice|vox|buzzfeed|huffpost|slate|salon|business insider|marketwatch|yahoo news|msn)$/i;"
            + "  for(var i=0;i<all.length&&(vis.length+rest.length)<1200;i++){"
            + "    var el=all[i];"
            + "    if(skip[el.tagName]||el.closest('script,style,code,pre,noscript,svg,[aria-hidden=true]'))continue;"
            + "    if(hasBlockChild(el))continue;"
            + "    var r=el.getBoundingClientRect();"
            + "    if(r.width<=0||r.height<=0)continue;"
            + "    var ancestor=el.parentElement,dup=false;"
            + "    while(ancestor){if(seen.has(ancestor)){dup=true;break;}ancestor=ancestor.parentElement;}"
            + "    if(dup)continue;"
            + "    var txt=(el.innerText||el.textContent||'').trim();"
            + "    if(txt.length<2||txt.length>4500)continue;"
            + "    if(/^[\\d\\s.,:%$€£₽+\\-\\/()•|]+$/.test(txt))continue;"
            + "    if(keepBrand.test(txt))continue;"
            + "    var saved=[];"
            + "    var markup=serialize(el,saved);"
            + "    if(!markup||!markup.trim())continue;"
            + "    seen.add(el);"
            + "    el.setAttribute('data-sbx-done','1');"
            + "    var origNodes=[];for(var c0=el.firstChild;c0;c0=c0.nextSibling){origNodes.push(c0.cloneNode(true));}"
            + "    var rec={el:el,origNodes:origNodes,saved:saved,markup:markup};"
            + "    if(r.bottom>=-150&&r.top<=vh+400){vis.push(rec);}else{rest.push(rec);}"
            + "  }"
            + "  window.__sbxBlocks=vis.concat(rest);"
            + "  window.__sbxLastScan=Date.now();"
            + "  window.__sbxScrollTs=0;"
            + "  if(!window.__sbxScrollBound){"
            + "    window.__sbxScrollBound=true;"
            + "    window.addEventListener('scroll',function(){window.__sbxScrollTs=Date.now();},{passive:true});"
            + "  }"
            + "}"
            + "var out=[];"
            + "for(var j=0;j<window.__sbxBlocks.length;j++){out.push(window.__sbxBlocks[j].markup);}"
            + "return JSON.stringify({lang:(document.documentElement.lang||''),host:(location.hostname||''),items:out});"
            + "})();";

    private static final String EXTRACT_NEW_BLOCKS_JS =
            "(function(){"
            + "if(!window.__sbxBlocks||!window.__sbxBlocks.length)return '';"
            + "var now=Date.now();var st=window.__sbxScrollTs||0;var last=window.__sbxLastScan||0;"
            + "var scrolled=(st>last&&(now-st)>=250);"
            + "var idleDue=((now-last)>=2500);"
            + "if(!scrolled&&!idleDue)return '';"
            + "window.__sbxLastScan=now;"
            + "var skip={SCRIPT:1,STYLE:1,NOSCRIPT:1,TEXTAREA:1,CODE:1,PRE:1,SVG:1,IFRAME:1,CANVAS:1,MATH:1};"
            + "var inlineTags={A:1,B:1,STRONG:1,I:1,EM:1,SPAN:1,SMALL:1,MARK:1,U:1,S:1,SUB:1,SUP:1,ABBR:1,TIME:1,CITE:1,Q:1};"
            + "function hasBlockChild(el){"
            + "  for(var c=el.firstElementChild;c;c=c.nextElementSibling){"
            + "    if(c.tagName==='SVG'||c.tagName==='IMG'||c.tagName==='CANVAS'||c.tagName==='INPUT'||c.tagName==='SELECT'||c.tagName==='VIDEO'||c.tagName==='IFRAME')return true;"
            + "    if(!inlineTags[c.tagName]&&!skip[c.tagName])return true;"
            + "    if(hasBlockChild(c))return true;"
            + "  }"
            + "  return false;"
            + "}"
            + "function esc(s){return s.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');}"
            + "function serialize(el,saved){"
            + "  var out='';"
            + "  for(var n=el.firstChild;n;n=n.nextSibling){"
            + "    if(n.nodeType===3){out+=esc(n.nodeValue);}"
            + "    else if(n.nodeType===1&&!skip[n.tagName]){"
            + "      if(n.getAttribute&&n.getAttribute('aria-hidden')==='true')continue;"
            + "      if(n.tagName==='A'&&n.getAttribute('href')){"
            + "        var inner=serialize(n,saved);"
            + "        if(inner&&inner.trim()){var idx=saved.length;saved.push(n);out+='<a i='+idx+'>'+inner+'</a>';}"
            + "        else{out+=inner;}"
            + "      }else if(inlineTags[n.tagName]){"
            + "        out+=serialize(n,saved);"
            + "      }else{out+=' ';}"
            + "    }"
            + "  }"
            + "  return out;"
            + "}"
            + "var all=document.querySelectorAll('h1,h2,h3,h4,h5,h6,p,li,blockquote,figcaption,dt,dd,td,th,a,button,label,time,div,span');"
            + "var added=[],seen=new Set();"
            + "var vh=window.innerHeight||800;"
            + "var keepBrand=/^(the\\s+)?(youtube|google|google news|telegram|github|reddit|samsung|one ui|galaxy|android|ios|chrome|safari|windows|linux|wi-fi|wifi|usb-c|amoled|webrtc|nfc|bluetooth|discord|spotify|netflix|tiktok|instagram|whatsapp|paypal|play store|app store|sammobile|ebay|amazon|apple|nvidia|amd|intel|qualcomm|snapdragon|bbc|bbc news|cnn|cnbc|reuters|ap|associated press|afp|bloomberg|forbes|fortune|guardian|sun|telegraph|daily telegraph|daily mail|mail online|mailonline|times|financial times|ft|sky news|independent|mirror|daily mirror|express|daily express|evening standard|metro|itv|itv news|channel 4|euronews|al jazeera|nbc|nbc news|abc|abc news|cbs|cbs news|fox news|msnbc|npr|pbs|new york times|nyt|washington post|wsj|wall street journal|usa today|los angeles times|politico|axios|atlantic|time|newsweek|economist|wired|verge|techcrunch|engadget|ars technica|gizmodo|cnet|zdnet|tom's hardware|gsmarena|9to5google|9to5mac|macrumors|android authority|android police|xda|xda developers|nme|rolling stone|variety|hollywood reporter|deadline|espn|ign|kotaku|polygon|pc gamer|eurogamer|london review of books|new statesman|spectator|vice|vox|buzzfeed|huffpost|slate|salon|business insider|marketwatch|yahoo news|msn)$/i;"
            + "for(var i=0;i<all.length&&added.length<120;i++){"
            + "  var el=all[i];"
            + "  if(el.getAttribute('data-sbx-done')==='1')continue;"
            + "  if(skip[el.tagName]||el.closest('[data-sbx-done=\"1\"],script,style,code,pre,noscript,svg,[aria-hidden=true]'))continue;"
            + "  if(hasBlockChild(el))continue;"
            + "  var r=el.getBoundingClientRect();"
            + "  if(r.width<=0||r.height<=0)continue;"
            + "  if(r.bottom<-400||r.top>vh+2200)continue;"
            + "  var ancestor=el.parentElement,dup=false;"
            + "  while(ancestor){if(seen.has(ancestor)){dup=true;break;}ancestor=ancestor.parentElement;}"
            + "  if(dup)continue;"
            + "  var txt=(el.innerText||el.textContent||'').trim();"
            + "  if(txt.length<2||txt.length>4500)continue;"
            + "  if(/^[\\d\\s.,:%$€£₽+\\-\\/()•|]+$/.test(txt))continue;"
            + "  if(keepBrand.test(txt))continue;"
            + "  var saved=[];"
            + "  var markup=serialize(el,saved);"
            + "  if(!markup||!markup.trim())continue;"
            + "  seen.add(el);"
            + "  el.setAttribute('data-sbx-done','1');"
            + "  var origNodes=[];for(var c0=el.firstChild;c0;c0=c0.nextSibling){origNodes.push(c0.cloneNode(true));}"
            + "  added.push({el:el,origNodes:origNodes,saved:saved,markup:markup});"
            + "}"
            + "if(!added.length)return '';"
            + "var startIndex=window.__sbxBlocks.length;"
            + "var out=[];"
            + "for(var j=0;j<added.length;j++){window.__sbxBlocks.push(added[j]);out.push(added[j].markup);}"
            + "return JSON.stringify({startIndex:startIndex,items:out});"
            + "})();";

    private static final String DETECT_SAMPLE_JS =
            "(function(){"
            + "if(window.__sbxBlocks&&window.__sbxBlocks.length>0){"
            + "  var vh=window.innerHeight||800;var missed=0;"
            + "  var chk=document.querySelectorAll('article a,article h1,article h2,article h3,article p,main h1,main h2,main h3,main p,h1,h2,h3,p');"
            + "  for(var k=0;k<chk.length&&missed<3;k++){"
            + "    var ce=chk[k];"
            + "    if(ce.getAttribute('data-sbx-done')==='1'||ce.closest('[data-sbx-done=\"1\"],script,style,noscript,svg,[aria-hidden=true]'))continue;"
            + "    var cr=ce.getBoundingClientRect();"
            + "    if(cr.width<=0||cr.height<=0||cr.bottom<-150||cr.top>vh+500)continue;"
            + "    var ct=(ce.innerText||'').trim();"
            + "    if(ct.length>=12)missed++;"
            + "  }"
            + "  if(missed<3){return JSON.stringify({alreadyTranslated:true,url:location.href||''});}"
            + "  window.__sbxScrollTs=Date.now()-600;"
            + "  return JSON.stringify({needIncremental:true,url:location.href||''});"
            + "}"
            + "var lang=(document.documentElement.lang||'').trim();"
            + "var parts=[];var total=0;"
            + "var nodes=document.querySelectorAll('article a,article h1,article h3,article h4,article p,main a,main h1,main p,h1,h2,h3,h4,p');"
            + "for(var i=0;i<nodes.length&&total<260;i++){"
            + "  var el=nodes[i];var r=el.getBoundingClientRect();"
            + "  if(r.width<=0||r.height<=0)continue;"
            + "  var t=(el.innerText||'').replace(/\\s+/g,' ').trim();"
            + "  if(t.length>=12){parts.push(t);total+=t.length;}"
            + "}"
            + "var txt=parts.join(' ').trim();"
            + "if(txt.length<20&&document.body){txt=(document.body.innerText||'').replace(/\\s+/g,' ').trim();}"
            + "return JSON.stringify({lang:lang,sample:txt.slice(0,260),url:location.href||''});"
            + "})();";

    private static final String REVERT_JS =
            "(function(){"
            + "if(window.__sbxBlocks){"
            + "  for(var i=0;i<window.__sbxBlocks.length;i++){"
            + "    try{var b=window.__sbxBlocks[i];b.el.removeAttribute('data-sbx-done');b.el.textContent='';for(var m=0;m<b.origNodes.length;m++){b.el.appendChild(b.origNodes[m].cloneNode(true));}}catch(e){}"
            + "  }"
            + "}"
            + "window.__sbxBlocks=null;"
            + "})();";

    private static volatile String sLastAutoUrl = "";
    private static volatile long sLastAutoTime = 0L;
    private static volatile String sInFlightUrl = "";
    private static volatile long sInFlightUntilMs = 0L;

    private SBrowserXDomTranslator() {}

    public static void translateCurrentTab(String sourceLang, String targetLang) {
        translateTab(SBrowserXHooks.getMainActivity(), sourceLang, targetLang, true);
    }

    public static void translateTab(Activity targetActivity, String sourceLang, String targetLang, boolean showChromeBanner) {
        Context ctx = SBrowserXPrefs.getAppContext();
        if (ctx != null && !SBrowserXPrefs.isGoogleTranslateEnabled(ctx)) return;

        final String sl = (sourceLang == null || sourceLang.isEmpty() || "auto".equalsIgnoreCase(sourceLang) || "und".equalsIgnoreCase(sourceLang))
                ? "auto" : sourceLang.replace('_', '-');
        String resolvedTl = targetLang;
        if ((resolvedTl == null || resolvedTl.isEmpty()) && ctx != null) {
            resolvedTl = SBrowserXPrefs.getTranslateTargetLang(ctx);
        }
        final String tl = (resolvedTl == null || resolvedTl.isEmpty()) ? "ru" : resolvedTl.replace('_', '-');
        final String engine = ctx != null ? SBrowserXPrefs.getTranslateEngine(ctx) : "google";
        final int gen = GENERATION.incrementAndGet();

        MAIN.post(() -> {
            final Activity act = targetActivity != null ? targetActivity : SBrowserXHooks.getMainActivity();
            Object tab = getTabFromActivity(act);
            if (tab == null) return;
            evalJs(tab, EXTRACT_BLOCKS_JS, rawJson -> {
                if (gen != GENERATION.get()) return;
                if (rawJson == null || rawJson.isEmpty() || "null".equals(rawJson)) return;
                try {
                    JSONObject obj = new JSONObject(unwrapJsString(rawJson));
                    JSONArray itemsArr = obj.optJSONArray("items");
                    final String host = obj.optString("host", "");
                    final String docLang = SBrowserXGoogleTranslator.normalizeLang(obj.optString("lang", ""));
                    if (itemsArr == null || itemsArr.length() == 0) return;

                    final boolean[] bannerShown = new boolean[1];
                    int total = itemsArr.length();
                    List<int[]> ranges = new ArrayList<>();
                    int idx = 0;
                    boolean isGemini = "gemini".equalsIgnoreCase(engine);
                    while (idx < total) {
                        int start = idx;
                        int chars = 0;
                        int maxItems = isGemini ? ((start == 0) ? 12 : 20) : ((start == 0) ? 10 : 24);
                        int maxChars = isGemini ? ((start == 0) ? 1800 : 2200) : ((start == 0) ? 1200 : 2600);
                        while (idx < total && (idx - start) < maxItems && (idx == start || chars + itemsArr.optString(idx, "").length() < maxChars)) {
                            chars += itemsArr.optString(idx, "").length();
                            idx++;
                        }
                        ranges.add(new int[] {start, idx});
                    }

                    final ExecutorService exec = "gemini".equalsIgnoreCase(engine) ? GEMINI_POOL : POOL;
                    final int totalBatches = ranges.size();
                    final AtomicInteger okCount = new AtomicInteger(0);
                    final AtomicInteger doneCount = new AtomicInteger(0);
                    final String[] lastErr = new String[] {""};
                    for (int[] range : ranges) {
                        final int start = range[0];
                        final int end = range[1];
                        final String[] slice = new String[end - start];
                        for (int k = 0; k < slice.length; k++) {
                            slice[k] = itemsArr.optString(start + k, "");
                        }
                        exec.execute(() -> {
                            if (gen != GENERATION.get()) return;
                            try {
                                SBrowserXGoogleTranslator.BatchResult br =
                                        SBrowserXGoogleTranslator.translateBatchHtml(engine, sl, tl, slice);
                                if (gen != GENERATION.get()) return;
                                okCount.incrementAndGet();
                                applyBatchToDom(act, start, br.translations, gen);
                                if (showChromeBanner && !bannerShown[0]) {
                                    bannerShown[0] = true;
                                    String detected = (br.detectedLang != null && !br.detectedLang.isEmpty())
                                            ? br.detectedLang : (!docLang.isEmpty() ? docLang : sl);
                                    SBrowserXChromeTranslateBanner.show(act, detected, tl, host);
                                }
                            } catch (Throwable t) {
                                Log.w(TAG, "Batch [" + start + ".." + end + "] failed", t);
                                lastErr[0] = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
                            } finally {
                                if (doneCount.incrementAndGet() == totalBatches && gen == GENERATION.get()) {
                                    if (okCount.get() == 0) {
                                        MAIN.post(() -> {
                                            try {
                                                Context c = act != null ? act : SBrowserXPrefs.getAppContext();
                                                if (c != null) {
                                                    String msg = "Translate error" + (lastErr[0].isEmpty() ? "" : (": " + lastErr[0]));
                                                    android.widget.Toast.makeText(c, msg, android.widget.Toast.LENGTH_SHORT).show();
                                                }
                                            } catch (Throwable ignored) {}
                                        });
                                    } else {
                                        sInFlightUntilMs = 0L;
                                        scheduleAutoSettleSweep(act, engine, sl, tl, gen, 900L);
                                        scheduleAutoSettleSweep(act, engine, sl, tl, gen, 2200L);
                                        scheduleAutoSettleSweep(act, engine, sl, tl, gen, 4000L);
                                        scheduleIncrementalScrollWatch(act, engine, sl, tl, gen);
                                    }
                                }
                            }
                        });
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "Extract/dispatch failed", t);
                }
            });
        });
    }

    private static void scheduleAutoSettleSweep(
            Activity act, String engine, String sl, String tl, int gen, long delayMs
    ) {
        MAIN.postDelayed(() -> {
            if (gen != GENERATION.get()) return;
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            Object tab = getTabFromActivity(act);
            if (tab == null) return;
            evalJs(tab, "(function(){if(window.__sbxBlocks&&window.__sbxBlocks.length>0){window.__sbxScrollTs=Date.now()-600;}})();", null);
        }, delayMs);
    }

    private static void scheduleIncrementalScrollWatch(
            Activity act, String engine, String sl, String tl, int gen
    ) {
        MAIN.postDelayed(() -> {
            if (gen != GENERATION.get()) return;
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            Object tab = getTabFromActivity(act);
            if (tab == null) return;
            evalJs(tab, EXTRACT_NEW_BLOCKS_JS, rawJson -> {
                if (gen != GENERATION.get()) return;
                if (rawJson != null && !rawJson.isEmpty() && !"null".equals(rawJson) && !"\"\"".equals(rawJson)) {
                    try {
                        String unwrapped = unwrapJsString(rawJson);
                        if (!unwrapped.isEmpty()) {
                            JSONObject obj = new JSONObject(unwrapped);
                            int baseStart = obj.optInt("startIndex", -1);
                            JSONArray itemsArr = obj.optJSONArray("items");
                            if (baseStart >= 0 && itemsArr != null && itemsArr.length() > 0) {
                                boolean isGemini = "gemini".equalsIgnoreCase(engine);
                                int total = itemsArr.length();
                                int idx = 0;
                                final ExecutorService exec = isGemini ? GEMINI_POOL : POOL;
                                while (idx < total) {
                                    int start = idx;
                                    int chars = 0;
                                    int maxItems = isGemini ? 16 : 20;
                                    int maxChars = isGemini ? 2000 : 2400;
                                    while (idx < total && (idx - start) < maxItems && (idx == start || chars + itemsArr.optString(idx, "").length() < maxChars)) {
                                        chars += itemsArr.optString(idx, "").length();
                                        idx++;
                                    }
                                    final int sliceStart = start;
                                    final String[] slice = new String[idx - start];
                                    for (int k = 0; k < slice.length; k++) {
                                        slice[k] = itemsArr.optString(start + k, "");
                                    }
                                    exec.execute(() -> {
                                        if (gen != GENERATION.get()) return;
                                        try {
                                            SBrowserXGoogleTranslator.BatchResult br =
                                                    SBrowserXGoogleTranslator.translateBatchHtml(engine, sl, tl, slice);
                                            if (gen != GENERATION.get()) return;
                                            applyBatchToDom(act, baseStart + sliceStart, br.translations, gen);
                                        } catch (Throwable t) {
                                            Log.w(TAG, "Incremental batch failed", t);
                                        }
                                    });
                                }
                            }
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "Incremental scroll parse failed", t);
                    }
                }
                scheduleIncrementalScrollWatch(act, engine, sl, tl, gen);
            });
        }, 450L);
    }

    public static void maybeAutoTranslateOnLoad() {
        maybeAutoTranslateActivity(SBrowserXHooks.getMainActivity(), true);
    }

    public static void maybeAutoTranslateActivity(Activity targetActivity, boolean showChromeBanner) {
        maybeAutoTranslateActivityInternal(targetActivity, showChromeBanner, 420L, 5);
    }

    private static void maybeAutoTranslateActivityInternal(
            Activity targetActivity, boolean showChromeBanner, long delayMs, int retriesLeft
    ) {
        Context ctx = SBrowserXPrefs.getAppContext();
        if (ctx == null || !SBrowserXPrefs.isGoogleTranslateEnabled(ctx) || !SBrowserXPrefs.isTranslateAutoEnabled(ctx)) {
            return;
        }
        MAIN.postDelayed(() -> {
            final Activity act = targetActivity != null ? targetActivity : SBrowserXHooks.getMainActivity();
            Object tab = getTabFromActivity(act);
            if (tab == null) return;
            evalJs(tab, DETECT_SAMPLE_JS, rawJson -> {
                if (rawJson == null || rawJson.isEmpty() || "null".equals(rawJson)) {
                    if (retriesLeft > 0) {
                        maybeAutoTranslateActivityInternal(act, showChromeBanner, 450L, retriesLeft - 1);
                    }
                    return;
                }
                POOL.execute(() -> {
                    try {
                        JSONObject obj = new JSONObject(unwrapJsString(rawJson));
                        String url = obj.optString("url", "");
                        if (url.isEmpty() || !url.startsWith("http")) return;
                        if (obj.optBoolean("alreadyTranslated", false)) {
                            sLastAutoUrl = url;
                            sLastAutoTime = System.currentTimeMillis();
                            return;
                        }
                        if (obj.optBoolean("needIncremental", false)) {
                            String eng = SBrowserXPrefs.getTranslateEngine(ctx);
                            String tlInc = SBrowserXGoogleTranslator.normalizeLang(SBrowserXPrefs.getTranslateTargetLang(ctx));
                            int curGen = GENERATION.get();
                            scheduleIncrementalScrollWatch(act, eng, "auto", tlInc, curGen);
                            return;
                        }
                        try {
                            String host = Uri.parse(url).getHost();
                            if (host != null && SBrowserXPrefs.getTranslateNeverSites(ctx).contains(host.toLowerCase(Locale.US))) {
                                return;
                            }
                        } catch (Throwable ignored) {}

                        long now = System.currentTimeMillis();
                        if (url.equals(sInFlightUrl) && now < sInFlightUntilMs) return;
                        if (url.equals(sLastAutoUrl) && (now - sLastAutoTime) < 4000L) return;

                        String targetLang = SBrowserXGoogleTranslator.normalizeLang(SBrowserXPrefs.getTranslateTargetLang(ctx));
                        String pageLang = SBrowserXGoogleTranslator.normalizeLang(obj.optString("lang", ""));
                        String sample = obj.optString("sample", "");

                        // Dynamic SPA / news feeds (Google News, CNN, CNBC, GSMArena) may still be hydrating -> retry cleanly
                        if (sample.length() < 40) {
                            if (retriesLeft > 0) {
                                long nextDelay = (retriesLeft >= 4) ? 400L : ((retriesLeft >= 2) ? 800L : 1400L);
                                maybeAutoTranslateActivityInternal(act, showChromeBanner, nextDelay, retriesLeft - 1);
                            }
                            return;
                        }

                        // Instant 0ms local script detection before falling back to network language detection
                        boolean looksMostlyLatin = isMostlyLatin(sample);
                        boolean looksMostlyCjk = isMostlyCjk(sample);
                        boolean targetIsCyrillic = "ru".equalsIgnoreCase(targetLang)
                                || "uk".equalsIgnoreCase(targetLang)
                                || "be".equalsIgnoreCase(targetLang);
                        if (targetIsCyrillic && (looksMostlyLatin || looksMostlyCjk)) {
                            if (pageLang.isEmpty() || pageLang.equalsIgnoreCase(targetLang)) {
                                pageLang = looksMostlyCjk ? "zh-CN" : "en";
                            }
                        } else if (!targetIsCyrillic && looksMostlyCjk && !"zh-CN".equalsIgnoreCase(targetLang) && !"zh-TW".equalsIgnoreCase(targetLang) && !"ja".equalsIgnoreCase(targetLang)) {
                            if (pageLang.isEmpty() || pageLang.equalsIgnoreCase(targetLang)) {
                                pageLang = "zh-CN";
                            }
                        } else if (pageLang.isEmpty()
                                || (!targetIsCyrillic && pageLang.equalsIgnoreCase(targetLang) && !looksMostlyLatin)) {
                            pageLang = SBrowserXGoogleTranslator.detectLanguageFast(sample);
                        }
                        if (pageLang.isEmpty() || pageLang.equalsIgnoreCase(targetLang)) return;

                        Set<String> never = SBrowserXPrefs.getTranslateNeverLangs(ctx);
                        Set<String> always = SBrowserXPrefs.getTranslateAlwaysLangs(ctx);
                        if (never.contains(pageLang) && !always.contains(pageLang)) return;

                        sLastAutoUrl = url;
                        sLastAutoTime = now;
                        sInFlightUrl = url;
                        sInFlightUntilMs = now + 8000L;
                        translateTab(act, pageLang, targetLang, showChromeBanner);
                    } catch (Throwable ignored) {}
                });
            });
        }, delayMs);
    }

    private static boolean isMostlyLatin(String s) {
        if (s == null || s.isEmpty()) return false;
        int latin = 0;
        int letters = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c)) {
                letters++;
                if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) latin++;
            }
        }
        return letters >= 12 && (latin * 100 / letters) >= 65;
    }

    private static boolean isMostlyCjk(String s) {
        if (s == null || s.isEmpty()) return false;
        int cjk = 0;
        int letters = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c)) {
                letters++;
                Character.UnicodeBlock b = Character.UnicodeBlock.of(c);
                if (b == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                        || b == Character.UnicodeBlock.HIRAGANA
                        || b == Character.UnicodeBlock.KATAKANA
                        || b == Character.UnicodeBlock.HANGUL_SYLLABLES) {
                    cjk++;
                }
            }
        }
        return letters >= 8 && (cjk * 100 / letters) >= 45;
    }

    public static void revertCurrentTab() {
        revertTab(SBrowserXHooks.getMainActivity());
    }

    public static void revertTab(Activity targetActivity) {
        GENERATION.incrementAndGet();
        MAIN.post(() -> {
            Object tab = getTabFromActivity(targetActivity != null ? targetActivity : SBrowserXHooks.getMainActivity());
            if (tab != null) {
                evalJs(tab, REVERT_JS, null);
            }
        });
    }

    private static void applyBatchToDom(Activity act, int startIndex, String[] translatedSlice, int gen) {
        JSONArray arr = new JSONArray();
        for (String s : translatedSlice) {
            arr.put(s != null ? s : "");
        }
        String js = "(function(start,arr){"
                + "if(!window.__sbxBlocks)return;"
                + "function unesc(s){return s.replace(/&amp;/g,'&').replace(/&lt;/g,'<').replace(/&gt;/g,'>').replace(/&quot;/g,'\\u0022').replace(/&#39;/g,'\\u0027');}"
                + "function rebuild(parent,html,saved){"
                + "  html=html.replace(/<\\/a>\\s+([,.;:!?])/g,'</a>$1').replace(/\\s+([,.;:!?])(\\s|$)/g,'$1$2');"
                + "  var frag=document.createDocumentFragment();"
                + "  var re=/<a\\s+i=\"?(\\d+)\"?[^>]*>([\\s\\S]*?)<\\/a>/gi;"
                + "  var last=0,m;"
                + "  while((m=re.exec(html))!==null){"
                + "    if(m.index>last){frag.appendChild(document.createTextNode(unesc(html.slice(last,m.index).replace(/<[^>]+>/g,''))));}"
                + "    var orig=saved[parseInt(m[1],10)];"
                + "    var innerTxt=unesc(m[2].replace(/<[^>]+>/g,''));"
                + "    if(orig){var clone=orig.cloneNode(false);clone.appendChild(document.createTextNode(innerTxt));frag.appendChild(clone);}"
                + "    else{frag.appendChild(document.createTextNode(innerTxt));}"
                + "    last=re.lastIndex;"
                + "  }"
                + "  if(last<html.length){frag.appendChild(document.createTextNode(unesc(html.slice(last).replace(/<[^>]+>/g,''))));}"
                + "  parent.textContent='';parent.appendChild(frag);"
                + "}"
                + "for(var i=0;i<arr.length;i++){"
                + "  var b=window.__sbxBlocks[start+i];"
                + "  if(b&&arr[i]){try{rebuild(b.el,arr[i],b.saved);}catch(e){}}"
                + "}"
                + "})(" + startIndex + "," + arr.toString() + ");";

        MAIN.post(() -> {
            if (gen != GENERATION.get()) return;
            Object tab = getTabFromActivity(act);
            if (tab != null) {
                evalJs(tab, js, null);
            }
        });
    }

    private static String unwrapJsString(String raw) {
        String s = raw.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            try {
                JSONArray wrapper = new JSONArray("[" + s + "]");
                return wrapper.getString(0);
            } catch (Throwable ignored) {}
        }
        return s;
    }

    private static Object getTabFromActivity(Activity act) {
        try {
            if (act == null || act.isFinishing() || act.isDestroyed()) return null;
            return act.getClass().getMethod("getCurrentTab").invoke(act);
        } catch (Throwable t) {
            Log.e(TAG, "getTabFromActivity failed", t);
            return null;
        }
    }

    private interface JsResultCallback {
        void onResult(String result);
    }

    private static void evalJs(Object tab, String script, JsResultCallback cb) {
        try {
            Class<?> cbCls = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
            Object proxy = null;
            if (cb != null) {
                proxy = Proxy.newProxyInstance(
                        cbCls.getClassLoader(),
                        new Class<?>[] {cbCls},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object p, Method m, Object[] args) {
                                if ("handleJavaScriptResult".equals(m.getName()) && args != null && args.length > 0) {
                                    cb.onResult(args[0] instanceof String ? (String) args[0] : null);
                                }
                                return null;
                            }
                        });
            }
            Method eval = tab.getClass().getMethod("evaluateJavaScript", String.class, cbCls);
            eval.invoke(tab, script, proxy);
        } catch (Throwable t) {
            Log.e(TAG, "evaluateJavaScript failed", t);
        }
    }
}
