package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Proxy;

/**
 * Lightweight, distraction-free Reader Mode for Android Custom Tabs
 * (Telegram, WhatsApp, Discord, Gmail, X, Reddit, Discover, and any other app opening links in Custom Tabs).
 * Features:
 * - Works on both original and already-translated pages without reloading.
 * - Eagerly resolves lazy-loaded article images (data-lazy-src, data-src, srcset, <picture>) without scrolling first.
 * - One UI-style floating bottom glass dock bar (A-, A+, Light/Sepia/Dark themes, Close) with auto-hide on scroll down.
 */
public final class SBrowserXReaderMode {
    private static final String TAG = "SBrowserXReader";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private SBrowserXReaderMode() {}

    public static void toggle(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        MAIN.post(() -> {
            try {
                Object curTab = activity.getClass().getMethod("getCurrentTab").invoke(activity);
                if (curTab == null) return;
                Object terrace = curTab.getClass().getMethod("getTerrace").invoke(curTab);
                if (terrace == null) return;

                boolean night = (activity.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                String lang = SBrowserXStrings.getAppLang();
                boolean ru = "ru".equals(lang) || "uk".equals(lang);

                boolean amoled = SBrowserXPrefs.isAmoledBlackEnabled(activity);
                int transPct = SBrowserXPrefs.getBottomBarTransparency(activity);
                // Map browser transparency setting into translucent frosted-glass range (0.24..0.52) so text softly peeks through
                float dockAlpha = Math.max(0.24f, Math.min(0.52f, 0.24f + ((100 - transPct) / 100f) * 0.28f));
                String js = buildToggleJs(night, amoled, ru, dockAlpha);
                Class<?> cbCls = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
                Object proxyCb = Proxy.newProxyInstance(
                        cbCls.getClassLoader(),
                        new Class<?>[] { cbCls },
                        (proxy, method, args) -> {
                            if (args != null && args.length == 1 && args[0] != null) {
                                String res = String.valueOf(args[0]);
                                if (res.contains("TOO_SHORT")) {
                                    MAIN.post(() -> {
                                        try {
                                            Toast.makeText(activity,
                                                    ru ? "На странице недостаточно текста для режима чтения"
                                                            : "Not enough article text for Reader Mode",
                                                    Toast.LENGTH_SHORT).show();
                                        } catch (Throwable ignored) {}
                                    });
                                }
                            }
                            return null;
                        });
                terrace.getClass().getMethod("evaluateJavaScript", String.class, cbCls).invoke(terrace, js, proxyCb);
            } catch (Throwable t) {
                Log.e(TAG, "toggle failed", t);
            }
        });
    }

    private static String buildToggleJs(boolean defaultNight, boolean amoled, boolean ru, float dockAlpha) {
        String defaultTheme = defaultNight ? "dark" : "light";
        String closeAria = ru ? "Закрыть" : "Close";
        String aLight = String.format(java.util.Locale.US, "%.2f", Math.min(0.56f, dockAlpha + 0.06f));
        String aSepia = String.format(java.util.Locale.US, "%.2f", Math.min(0.58f, dockAlpha + 0.08f));
        String aDark = String.format(java.util.Locale.US, "%.2f", dockAlpha);
        return "(function(){"
                + "var ex=document.getElementById('sbx-reader-root');"
                + "if(ex){"
                + "  ex.remove();"
                + "  var st=document.getElementById('sbx-reader-style');if(st)st.remove();"
                + "  document.documentElement.style.overflow=window.__sbxPrevHtmlOv||'';"
                + "  if(document.body)document.body.style.overflow=window.__sbxPrevBodyOv||'';"
                + "  return 'CLOSED';"
                + "}"
                + "function isBad(el){"
                + "  if(!el||el.nodeType!==1)return true;"
                + "  var tn=el.tagName;"
                + "  if(/^(SCRIPT|STYLE|NOSCRIPT|IFRAME|SVG|NAV|FOOTER|ASIDE|FORM|BUTTON|INPUT|SELECT|TEXTAREA|DIALOG)$/i.test(tn))return true;"
                + "  var cls=((el.className&&typeof el.className==='string'?el.className:'')+' '+(el.id||'')).toLowerCase();"
                + "  if(/(^|\\b)(ad-|ads-|advert|sponsor|promo|newsletter|subscribe|share|social|comment|related|recommend|sidebar|cookie|consent|popup|modal|banner|breadcrumb|menu|nav|footer|header-bar|paywall)(\\b|$)/i.test(cls))return true;"
                + "  return false;"
                + "}"
                + "function scoreNode(node){"
                + "  if(!node||isBad(node))return 0;"
                + "  var ps=node.querySelectorAll('p');"
                + "  var score=0;"
                + "  for(var i=0;i<ps.length;i++){"
                + "    var p=ps[i];if(isBad(p))continue;"
                + "    var t=(p.innerText||'').trim();"
                + "    if(t.length<25)continue;"
                + "    var aLen=0;var links=p.querySelectorAll('a');for(var k=0;k<links.length;k++)aLen+=(links[k].innerText||'').length;"
                + "    if(aLen>t.length*0.65)continue;"
                + "    score+=Math.min(t.length,600);"
                + "  }"
                + "  return score;"
                + "}"
                + "var best=null,bestScore=0;"
                + "var cands=document.querySelectorAll('article,main,[role=main],.article,.post,.entry-content,.post-content,.story-body,.article-body,section,div');"
                + "for(var i=0;i<cands.length&&i<350;i++){"
                + "  var c=cands[i];"
                + "  var sc=scoreNode(c);"
                + "  if(c.tagName==='ARTICLE'||c.tagName==='MAIN')sc*=1.25;"
                + "  if(sc>bestScore){bestScore=sc;best=c;}"
                + "}"
                + "if(!best||bestScore<180){best=document.body;}"
                + "var h1El=document.querySelector('article h1,main h1,h1');"
                + "var titleText=(h1El&&h1El.innerText?h1El.innerText.trim():'')||(document.title||'').trim();"
                + "var hostText=(location.hostname||'').replace(/^www\\./,'');"
                + "var parts=[];var seenTxt=new Set();var totalLen=0;"
                + "var seenImgs=new Set();"
                + "function pickBestFromSrcset(ss){"
                + "  if(!ss)return '';"
                + "  var items=ss.split(',');var bestUrl='';var bestW=-1;"
                + "  for(var k=0;k<items.length;k++){"
                + "    var seg=items[k].trim().split(/\\s+/);"
                + "    var u=seg[0]||'';"
                + "    if(!u||u.indexOf('data:')===0)continue;"
                + "    var w=seg[1]?parseInt(seg[1],10):0;"
                + "    if(isNaN(w))w=0;"
                + "    if(w>=bestW){bestW=w;bestUrl=u;}"
                + "  }"
                + "  return bestUrl;"
                + "}"
                + "function isPlaceholderUrl(u){"
                + "  if(!u)return true;"
                + "  var l=u.toLowerCase();"
                + "  return l.indexOf('data:')===0||l.indexOf('blank.gif')>=0||l.indexOf('placeholder')>=0||l.indexOf('spacer.gif')>=0||l.indexOf('1x1')>=0;"
                + "}"
                + "function resolveImgUrl(img){"
                + "  var lazyAttrs=['data-lazy-src','data-src','data-original','data-url','data-actualsrc','data-hi-res-src','data-full-url'];"
                + "  for(var a=0;a<lazyAttrs.length;a++){"
                + "    var v=(img.getAttribute(lazyAttrs[a])||'').trim();"
                + "    if(v&&!isPlaceholderUrl(v))return v;"
                + "  }"
                + "  var ssAttrs=['data-lazy-srcset','data-srcset','srcset'];"
                + "  for(var s=0;s<ssAttrs.length;s++){"
                + "    var v2=pickBestFromSrcset(img.getAttribute(ssAttrs[s]));"
                + "    if(v2&&!isPlaceholderUrl(v2))return v2;"
                + "  }"
                + "  var pic=img.closest('picture');"
                + "  if(pic){"
                + "    var srcs=pic.querySelectorAll('source');"
                + "    for(var p=0;p<srcs.length;p++){"
                + "      var v3=pickBestFromSrcset(srcs[p].getAttribute('data-lazy-srcset')||srcs[p].getAttribute('data-srcset')||srcs[p].getAttribute('srcset'));"
                + "      if(v3&&!isPlaceholderUrl(v3))return v3;"
                + "    }"
                + "  }"
                + "  var cur=(img.currentSrc||img.getAttribute('src')||'').trim();"
                + "  if(cur&&!isPlaceholderUrl(cur))return cur;"
                + "  return '';"
                + "}"
                + "function addImg(img){"
                + "  if(!img)return;"
                + "  var src=resolveImgUrl(img);"
                + "  if(!src||seenImgs.has(src))return;"
                + "  var attrW=parseInt(img.getAttribute('width')||'0',10);"
                + "  var attrH=parseInt(img.getAttribute('height')||'0',10);"
                + "  if((attrW>0&&attrW<120)||(attrH>0&&attrH<80))return;"
                + "  seenImgs.add(src);"
                + "  var alt=(img.getAttribute('alt')||'').replace(/\"/g,'&quot;');"
                + "  var cap='';"
                + "  var fig=img.closest('figure');"
                + "  if(fig){var fc=fig.querySelector('figcaption');if(fc){var ft=(fc.innerText||'').replace(/\\s+/g,' ').trim();if(ft.length>=4&&ft.length<=240){seenTxt.add(ft);cap='<figcaption class=\"sbx-r-cap\">'+ft.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;')+'</figcaption>';}}}"
                + "  parts.push('<figure class=\"sbx-r-fig\"><img src=\"'+src.replace(/\"/g,'&quot;')+'\" alt=\"'+alt+'\" loading=\"eager\" onload=\"if(this.naturalWidth<120||this.naturalHeight<80){var f=this.closest(\\x27figure\\x27);if(f)f.remove();}\" onerror=\"var f=this.closest(\\x27figure\\x27);if(f)f.remove();\"/>'+cap+'</figure>');"
                + "}"
                + "var heroImg=document.querySelector('article img,main img,figure img');"
                + "if(heroImg)addImg(heroImg);"
                + "var blocks=best?best.querySelectorAll('h2,h3,h4,p,blockquote,ul,ol,pre,img'):[];"
                + "for(var bi=0;bi<blocks.length;bi++){"
                + "  var b=blocks[bi];"
                + "  var badAnc=false;var anc=b.parentElement;"
                + "  while(anc&&anc!==best){if(isBad(anc)){badAnc=true;break;}anc=anc.parentElement;}"
                + "  if(badAnc||isBad(b))continue;"
                + "  if(b.tagName==='IMG'){addImg(b);continue;}"
                + "  if(b.tagName==='P'&&b.closest('blockquote,li,figcaption'))continue;"
                + "  var txt=(b.innerText||'').replace(/\\s+/g,' ').trim();"
                + "  if(txt.length<2||seenTxt.has(txt))continue;"
                + "  if(b.tagName==='P'&&txt.length<20)continue;"
                + "  seenTxt.add(txt);totalLen+=txt.length;"
                + "  var tag=b.tagName.toLowerCase();"
                + "  if(tag==='ul'||tag==='ol'){"
                + "    var lis=b.querySelectorAll(':scope > li');var liHtml='';"
                + "    for(var li=0;li<lis.length;li++){var lt=(lis[li].innerText||'').trim();if(lt.length>1)liHtml+='<li>'+lt.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;')+'</li>';}"
                + "    if(liHtml)parts.push('<'+tag+'>'+liHtml+'</'+tag+'>');"
                + "  }else{"
                + "    var safe=txt.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');"
                + "    parts.push('<'+tag+'>'+safe+'</'+tag+'>');"
                + "  }"
                + "}"
                + "if(totalLen<160){"
                + "  var fbSrc=(best&&best.innerText&&best.innerText.length>80)?best.innerText:(document.body?document.body.innerText:'');"
                + "  var fbLines=fbSrc.split(/\\n+/);"
                + "  for(var fi=0;fi<fbLines.length;fi++){"
                + "    var fl=fbLines[fi].replace(/\\s+/g,' ').trim();"
                + "    if(fl.length<12||seenTxt.has(fl))continue;"
                + "    seenTxt.add(fl);totalLen+=fl.length;"
                + "    var fs=fl.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');"
                + "    parts.push('<p>'+fs+'</p>');"
                + "  }"
                + "}"
                + "if(totalLen<60)return 'TOO_SHORT';"
                + "var savedTheme='" + defaultTheme + "';var savedSize=18;"
                + "try{var t0=localStorage.getItem('sbx_reader_theme');if(t0==='light'||t0==='sepia'||t0==='dark')savedTheme=t0;"
                + "var s0=parseInt(localStorage.getItem('sbx_reader_size')||'18',10);if(s0>=14&&s0<=28)savedSize=s0;}catch(e){}"
                + "var css="
                + "'#sbx-reader-root{position:fixed;inset:0;z-index:2147483647;overflow-y:auto;-webkit-overflow-scrolling:touch;-webkit-font-smoothing:antialiased;text-rendering:optimizeLegibility;color-scheme:only light;font-family:-apple-system,BlinkMacSystemFont,\"Segoe UI\",Roboto,sans-serif;transition:background .18s,color .18s;}'"
                + "+'#sbx-reader-root[data-theme=light]{background:#ffffff;color:#1b1e23;--sbx-sub:#606773;--sbx-dock:rgba(248,250,255," + aLight + ");--sbx-border:rgba(255,255,255,0.75);--sbx-rim:rgba(20,24,31,0.12);--sbx-hi:inset 0 1px 0 rgba(255,255,255,0.85);--sbx-quote:#f4f6f9;--sbx-btn:rgba(20,24,31,0.07);--sbx-shadow:0 12px 34px rgba(0,0,0,0.16);}'"
                + "+'#sbx-reader-root[data-theme=sepia]{background:#f7f0e3;color:#362b20;--sbx-sub:#7a6855;--sbx-dock:rgba(245,235,218," + aSepia + ");--sbx-border:rgba(255,248,236,0.72);--sbx-rim:rgba(80,58,34,0.16);--sbx-hi:inset 0 1px 0 rgba(255,250,240,0.8);--sbx-quote:#efe5d3;--sbx-btn:rgba(80,58,34,0.09);--sbx-shadow:0 12px 34px rgba(45,30,15,0.18);}'"
                + "+'#sbx-reader-root[data-theme=dark]{background:" + (amoled ? "#000000" : "#121316") + ";color:" + (amoled ? "#f1f3f5" : "#e6e8ec") + ";--sbx-sub:#98a0ad;--sbx-dock:rgba(36,40,52," + aDark + ");--sbx-border:rgba(255,255,255,0.20);--sbx-rim:rgba(255,255,255,0.16);--sbx-hi:inset 0 1px 0 rgba(255,255,255,0.24);--sbx-quote:" + (amoled ? "#0c0d10" : "#1c1e24") + ";--sbx-btn:rgba(255,255,255,0.12);--sbx-shadow:0 12px 36px rgba(0,0,0,0.52);}'"
                + "+'.sbx-r-dock{position:fixed;left:50%;bottom:calc(18px + env(safe-area-inset-bottom,0px));transform:translateX(-50%);display:flex;align-items:center;gap:8px;padding:7px 11px;border-radius:30px;background:var(--sbx-dock);-webkit-backdrop-filter:blur(12px) saturate(170%);backdrop-filter:blur(12px) saturate(170%);border:1px solid var(--sbx-rim);box-shadow:var(--sbx-shadow),var(--sbx-hi);z-index:2147483647;transition:transform .24s cubic-bezier(.22,1,.36,1),opacity .2s ease;}'"
                + "+'.sbx-r-dock.sbx-hidden{transform:translate(-50%,96px);opacity:0;pointer-events:none;}'"
                + "+'.sbx-r-sep{width:1px;height:20px;background:var(--sbx-border);margin:0 2px;}'"
                + "+'.sbx-r-btn{border:none;border-radius:20px;min-width:36px;height:36px;padding:0 11px;font-size:14px;font-weight:700;background:var(--sbx-btn);color:inherit;cursor:pointer;display:flex;align-items:center;justify-content:center;}'"
                + "+'.sbx-r-close{background:rgba(3,129,254,0.14);color:#0381fe;min-width:36px;padding:0 12px;}'"
                + "+'.sbx-r-dot{width:24px;height:24px;border-radius:50%;border:2px solid var(--sbx-border);cursor:pointer;padding:0;box-sizing:border-box;transition:transform .15s,border-color .15s;}'"
                + "+'.sbx-r-dot.sbx-active{border-color:#0381fe;transform:scale(1.12);}'"
                + "+'.sbx-r-wrap{max-width:680px;margin:0 auto;padding:24px 18px 108px;line-height:1.68;word-wrap:break-word;}'"
                + "+'.sbx-r-host{font-size:13px;color:var(--sbx-sub);margin-bottom:8px;letter-spacing:0.2px;}'"
                + "+'.sbx-r-title{font-size:1.5em;line-height:1.28;font-weight:700;margin:0 0 18px;}'"
                + "+'.sbx-r-body p{margin:0 0 1.05em;}'"
                + "+'.sbx-r-body h2,.sbx-r-body h3,.sbx-r-body h4{margin:1.35em 0 0.55em;line-height:1.3;font-weight:700;}'"
                + "+'.sbx-r-body blockquote{margin:1em 0;padding:12px 16px;border-left:3px solid #0381fe;background:var(--sbx-quote);border-radius:0 12px 12px 0;}'"
                + "+'.sbx-r-body ul,.sbx-r-body ol{margin:0 0 1.05em;padding-left:22px;}'"
                + "+'.sbx-r-body li{margin-bottom:0.45em;}'"
                + "+'.sbx-r-fig{margin:18px 0;text-align:center;}'"
                + "+'.sbx-r-fig img{max-width:100%;height:auto;border-radius:14px;display:block;margin:0 auto;}'"
                + "+'.sbx-r-cap{font-size:0.8em;line-height:1.4;color:var(--sbx-sub);margin-top:8px;text-align:center;}';"
                + "var styleEl=document.createElement('style');styleEl.id='sbx-reader-style';styleEl.textContent=css;"
                + "(document.head||document.documentElement).appendChild(styleEl);"
                + "window.__sbxPrevHtmlOv=document.documentElement.style.overflow;"
                + "window.__sbxPrevBodyOv=document.body?document.body.style.overflow:'';"
                + "document.documentElement.style.overflow='hidden';"
                + "if(document.body)document.body.style.overflow='hidden';"
                + "var root=document.createElement('div');root.id='sbx-reader-root';root.setAttribute('data-theme',savedTheme);"
                + "var safeTitle=titleText.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');"
                + "var safeHost=hostText.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');"
                + "root.innerHTML="
                + "'<div class=\"sbx-r-wrap\" id=\"sbx-r-wrap\" style=\"font-size:'+savedSize+'px\">'"
                + "+'<div class=\"sbx-r-host\">'+safeHost+'</div>'"
                + "+'<h1 class=\"sbx-r-title\">'+safeTitle+'</h1>'"
                + "+'<div class=\"sbx-r-body\">'+parts.join('')+'</div>'"
                + "+'</div>'"
                + "+'<div class=\"sbx-r-dock\" id=\"sbx-r-dock\">'"
                + "+'<button class=\"sbx-r-btn\" id=\"sbx-r-dec\">A-</button>'"
                + "+'<button class=\"sbx-r-btn\" id=\"sbx-r-inc\">A+</button>'"
                + "+'<div class=\"sbx-r-sep\"></div>'"
                + "+'<button class=\"sbx-r-dot\" data-t=\"light\" style=\"background:#ffffff\"></button>'"
                + "+'<button class=\"sbx-r-dot\" data-t=\"sepia\" style=\"background:#f3e6cf\"></button>'"
                + "+'<button class=\"sbx-r-dot\" data-t=\"dark\" style=\"background:#18191d\"></button>'"
                + "+'<div class=\"sbx-r-sep\"></div>'"
                + "+'<button class=\"sbx-r-btn sbx-r-close\" id=\"sbx-r-close\" aria-label=\"" + closeAria + "\">\\u2715</button>'"
                + "+'</div>';"
                + "document.documentElement.appendChild(root);"
                + "var wrap=document.getElementById('sbx-r-wrap');"
                + "var dock=document.getElementById('sbx-r-dock');"
                + "function syncDots(){var ds=root.querySelectorAll('.sbx-r-dot');for(var j=0;j<ds.length;j++){if(ds[j].getAttribute('data-t')===savedTheme)ds[j].classList.add('sbx-active');else ds[j].classList.remove('sbx-active');}}"
                + "syncDots();"
                + "document.getElementById('sbx-r-dec').onclick=function(e){e.stopPropagation();savedSize=Math.max(14,savedSize-2);wrap.style.fontSize=savedSize+'px';try{localStorage.setItem('sbx_reader_size',String(savedSize));}catch(err){}};"
                + "document.getElementById('sbx-r-inc').onclick=function(e){e.stopPropagation();savedSize=Math.min(28,savedSize+2);wrap.style.fontSize=savedSize+'px';try{localStorage.setItem('sbx_reader_size',String(savedSize));}catch(err){}};"
                + "var dots=root.querySelectorAll('.sbx-r-dot');"
                + "for(var d=0;d<dots.length;d++){dots[d].onclick=function(e){e.stopPropagation();savedTheme=this.getAttribute('data-t');root.setAttribute('data-theme',savedTheme);syncDots();try{localStorage.setItem('sbx_reader_theme',savedTheme);}catch(err){}};}"
                + "document.getElementById('sbx-r-close').onclick=function(e){e.stopPropagation();root.remove();styleEl.remove();document.documentElement.style.overflow=window.__sbxPrevHtmlOv||'';if(document.body)document.body.style.overflow=window.__sbxPrevBodyOv||'';};"
                + "var lastY=0;"
                + "root.addEventListener('scroll',function(){var y=root.scrollTop;if(y>lastY+28&&y>80){dock.classList.add('sbx-hidden');}else if(y<lastY-14||y<40){dock.classList.remove('sbx-hidden');}lastY=y;},{passive:true});"
                + "wrap.addEventListener('click',function(){if(dock.classList.contains('sbx-hidden'))dock.classList.remove('sbx-hidden');});"
                + "return 'OPENED';"
                + "})();";
    }
}
