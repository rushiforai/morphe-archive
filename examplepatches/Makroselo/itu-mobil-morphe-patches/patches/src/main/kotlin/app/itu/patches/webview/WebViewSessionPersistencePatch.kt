package app.itu.patches.webview

import app.itu.patches.shared.Constants.COMPATIBILITY_ITU_MOBIL
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val RNC_WEBVIEW = "Lcom/reactnativecommunity/webview/RNCWebView;"
private const val RNC_WEBVIEW_CLIENT = "Lcom/reactnativecommunity/webview/RNCWebViewClient;"
private const val MAIN_ACTIVITY = "Lcom/v2/itumobil/MainActivity;"
private const val AUTO_HELPER = "Lapp/itu/ext/AutoTopUpHelper;"

internal object MainActivityClassFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY
)

internal object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onResume",
    parameters = emptyList(),
    returnType = "V"
)

internal object RNCWebViewClassFingerprint : Fingerprint(
    definingClass = RNC_WEBVIEW
)

internal object RNCWebViewLoadUrlFingerprint : Fingerprint(
    definingClass = RNC_WEBVIEW,
    name = "loadUrl",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V"
)

internal object RNCWebViewLoadUrlHeadersFingerprint : Fingerprint(
    definingClass = RNC_WEBVIEW,
    name = "loadUrl",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    returnType = "V"
)

internal object RNCWebViewOnPageFinishedFingerprint : Fingerprint(
    definingClass = RNC_WEBVIEW_CLIENT,
    name = "onPageFinished",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    returnType = "V"
)

internal object RNCWebViewOnDownloadStartFingerprint : Fingerprint(
    name = "onDownloadStart",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J"
    ),
    returnType = "V",
    custom = { _, classDef ->
        classDef.type.startsWith("Lcom/reactnativecommunity/webview/")
    }
)

@Suppress("unused")
val webViewSessionPersistencePatch = bytecodePatch(
    name = "WebView Session Persistence & KampusKart Redirect",
    description = "Persists cookies, enables autofill in WebViews, and rewrites the balance shortcut URL directly to KampusKart LoginITU.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ITU_MOBIL)
    extendWith("extensions/itu-auto-ext.dex")

    execute {
        val clientClass = RNCWebViewOnPageFinishedFingerprint.classDef

        val onPageFinishedHelper = ImmutableMethod(
            RNC_WEBVIEW_CLIENT,
            "ituOnPageFinished",
            listOf(
                ImmutableMethodParameter("Landroid/webkit/WebView;", null, "webView"),
                ImmutableMethodParameter("Ljava/lang/String;", null, "url")
            ),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4)
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-static {}, Landroid/webkit/CookieManager;->getInstance()Landroid/webkit/CookieManager;
                    move-result-object v0
                    const/4 v1, 0x1
                    invoke-virtual {v0, v1}, Landroid/webkit/CookieManager;->setAcceptCookie(Z)V
                    invoke-virtual {v0, p0, v1}, Landroid/webkit/CookieManager;->setAcceptThirdPartyCookies(Landroid/webkit/WebView;Z)V
                    invoke-virtual {v0}, Landroid/webkit/CookieManager;->flush()V
                    invoke-static {p0, p1}, $AUTO_HELPER->onWebViewUrl(Landroid/webkit/WebView;Ljava/lang/String;)V
                    invoke-static {p0, p1}, $RNC_WEBVIEW_CLIENT->ituInjectLoginHelperJs(Landroid/webkit/WebView;Ljava/lang/String;)V
                    invoke-static {p0, p1}, $RNC_WEBVIEW_CLIENT->ituInjectPortalShortcutJs(Landroid/webkit/WebView;Ljava/lang/String;)V
                    invoke-static {p0, p1}, $RNC_WEBVIEW_CLIENT->ituInjectKampusKartJs(Landroid/webkit/WebView;Ljava/lang/String;)V
                    invoke-static {p0, p1}, $RNC_WEBVIEW_CLIENT->ituInjectPosAutofillJs(Landroid/webkit/WebView;Ljava/lang/String;)V
                    return-void
                """.trimIndent()
            )
        }

        val rewriteUrlHelper = ImmutableMethod(
            RNC_WEBVIEW_CLIENT,
            "ituRewriteUrl",
            listOf(ImmutableMethodParameter("Ljava/lang/String;", null, "url")),
            "Ljava/lang/String;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2)
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    if-eqz p0, :keep
                    const-string v0, "https://www.itu.edu.tr/profil_bakiye"
                    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :check_portal
                    invoke-static {}, $AUTO_HELPER->consumePendingPortalUrl()Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :open_kk
                    return-object v0
                    :open_kk
                    const-string v0, "https://kampuskart.itu.edu.tr/User/LoginITU"
                    return-object v0
                    :check_portal
                    const-string v0, "https://portal.itu.edu.tr"
                    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :keep
                    invoke-static {}, $AUTO_HELPER->consumePendingPortalUrl()Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :keep
                    return-object v0
                    :keep
                    return-object p0
                """.trimIndent()
            )
        }

        val injectJsHelper = ImmutableMethod(
            RNC_WEBVIEW_CLIENT,
            "ituInjectKampusKartJs",
            listOf(
                ImmutableMethodParameter("Landroid/webkit/WebView;", null, "webView"),
                ImmutableMethodParameter("Ljava/lang/String;", null, "url")
            ),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4)
        ).toMutable().apply {
            val js = """
                (function applyKk(){
                  if(window.__ituKkPatched) return;
                  var txt = document.body ? document.body.innerText : '';
                  if(txt.indexOf('YEMEKHANE BAK') === -1 || txt.indexOf('TUTAR') === -1){
                    if(!window.__ituKkRetry) window.__ituKkRetry = 0;
                    if(window.__ituKkRetry < 10){
                      window.__ituKkRetry++;
                      setTimeout(applyKk, 300);
                    }
                    return;
                  }
                  window.__ituKkPatched = true;
                  console.log('[ITU_PATCH] applying kampus kart layout');

                  function cardOf(el){
                    var re = /(^|\s)(card|panel|box)(\s|$)/;
                    while(el && el !== document.body){
                      var cl = el.className || '';
                      if(typeof cl === 'string' && re.test(cl)) return el;
                      el = el.parentElement;
                    }
                    return null;
                  }

                  function isRoleText(t){
                    return /^(öğrenci|ogrenci|akademik|idari|personel)$/i.test(t.trim());
                  }

                  var balTable = Array.from(document.querySelectorAll('table')).find(function(t){
                    return t.innerText && t.innerText.indexOf('YEMEKHANE BAK') !== -1;
                  });
                  var curBal = 0;
                  var mBal = txt.match(/YEMEKHANE BAK[İI]YE:\s*([\d.,]+)/i);
                  if(mBal){
                    curBal = parseFloat(mBal[1].replace(/\./g,'').replace(',','.')) || 0;
                    if(window.ItuQuickTopUp && window.ItuQuickTopUp.reportBalance){
                      window.ItuQuickTopUp.reportBalance(String(curBal));
                    }
                  }

                  if(balTable){
                    var pCard = cardOf(balTable) || balTable.parentElement;
                    if(pCard.style) pCard.style.minHeight = 'auto';
                    pCard.querySelectorAll('img').forEach(function(img){
                      if(img.style) img.style.display = 'none';
                    });
                    pCard.querySelectorAll('br').forEach(function(br){
                      if(!balTable.contains(br) && (balTable.compareDocumentPosition(br) & 4) !== 0){
                        br.style.display = 'none';
                      }
                    });

                    var nameEl = null;
                    var roleEl = null;
                    var walker = document.createTreeWalker(pCard, NodeFilter.SHOW_TEXT, null, false);
                    var tn;
                    var textNodes = [];
                    while((tn = walker.nextNode())){
                      var val = (tn.nodeValue || '').trim();
                      if(!val) continue;
                      if(balTable.contains(tn)) continue;
                      textNodes.push(tn);
                    }
                    textNodes.forEach(function(n){
                      var t = (n.nodeValue || '').trim();
                      var pos = balTable.compareDocumentPosition(n);
                      var isBefore = (pos & 2) !== 0;
                      var isAfter = (pos & 4) !== 0;
                      if(isBefore){
                        if(t.indexOf('KART NO') !== -1) return;
                        if(!nameEl && t.indexOf('*') !== -1){
                          nameEl = n;
                        } else if(nameEl && !roleEl && isRoleText(t)){
                          roleEl = n;
                        }
                      } else if(isAfter){
                        if(isRoleText(t) || t.indexOf('*') !== -1){
                          if(n.parentElement && n.parentElement !== pCard && n.parentElement.childNodes.length === 1){
                            n.parentElement.style.display = 'none';
                          } else {
                            n.nodeValue = '';
                          }
                        }
                      }
                    });
                    if(nameEl && roleEl){
                      var rTxt = (roleEl.nodeValue || '').trim();
                      nameEl.nodeValue = (nameEl.nodeValue || '').trim() + ' · ' + rTxt;
                      if(roleEl.parentElement && roleEl.parentElement !== pCard && roleEl.parentElement.childNodes.length === 1){
                        roleEl.parentElement.style.display = 'none';
                      } else {
                        roleEl.nodeValue = '';
                      }
                    }
                  }

                  function findIletisimCard(){
                    var el = Array.from(document.querySelectorAll('h1,h2,h3,h4,h5,h6,div,span,p,strong,b')).find(function(e){
                      return e.textContent && e.textContent.trim() === 'İletişim' && !Array.from(e.children).some(function(c){ return c.textContent && c.textContent.trim() === 'İletişim'; });
                    });
                    return el ? cardOf(el) : null;
                  }
                  function findCalCard(){
                    var calEl = Array.from(document.querySelectorAll('select')).find(function(s){
                      return s.innerText && /202\d/.test(s.innerText);
                    });
                    if(!calEl){
                      calEl = Array.from(document.querySelectorAll('h1,h2,h3,h4,h5,h6,div,span,p,strong,b,th')).find(function(e){
                        var t = (e.textContent || '').trim();
                        return (t.indexOf('Takvim') !== -1 || t === 'Pzt' || t === 'Pazartesi') && !Array.from(e.children).some(function(c){ return (c.textContent || '').indexOf('Takvim') !== -1; });
                      });
                    }
                    return calEl ? cardOf(calEl) : null;
                  }
                  function moveIletisim(){
                    var iletisimCard = findIletisimCard();
                    var calCard = findCalCard();
                    if(!iletisimCard || !calCard || iletisimCard === calCard) return false;
                    var moveNode = iletisimCard;
                    var afterNode = calCard;
                    var guard = 0;
                    while(moveNode && afterNode && moveNode.parentElement !== afterNode.parentElement && guard < 4){
                      if(moveNode.parentElement && moveNode.parentElement !== document.body && moveNode.parentElement.querySelectorAll('.card,.panel').length <= 1){
                        moveNode = moveNode.parentElement;
                      }
                      if(afterNode.parentElement && afterNode.parentElement !== document.body && afterNode.parentElement.querySelectorAll('.card,.panel').length <= 1){
                        afterNode = afterNode.parentElement;
                      }
                      guard++;
                    }
                    if(!afterNode || !afterNode.parentElement) return false;
                    if((afterNode.compareDocumentPosition(moveNode) & 4) !== 0 && afterNode.nextElementSibling === moveNode) return true;
                    afterNode.parentElement.insertBefore(moveNode, afterNode.nextSibling);
                    return true;
                  }
                  var ilCard0 = findIletisimCard();
                  if(ilCard0) ilCard0.style.visibility = 'hidden';
                  var ilTries = 0;
                  var ilOkStreak = 0;
                  var ilTimer = setInterval(function(){
                    ilTries++;
                    var ok = moveIletisim();
                    ilOkStreak = ok ? (ilOkStreak + 1) : 0;
                    if(ok || ilTries > 40){
                      var c = findIletisimCard();
                      if(c) c.style.visibility = '';
                      if(ilOkStreak >= 3 || ilTries > 50) clearInterval(ilTimer);
                    }
                  }, 250);
                  moveIletisim();

                  function deepest(selector, test){
                    var all = Array.from(document.querySelectorAll(selector)).filter(test);
                    return all.filter(function(e){ return !all.some(function(o){ return o !== e && e.contains(o); }); })[0] || null;
                  }
                  var tutarEl = deepest('label,div,span,p,strong,b', function(e){
                    return e.textContent && e.textContent.trim() === 'TUTAR';
                  });
                  var loadBtn = deepest('button,a,input[type=submit],input[type=button]', function(e){
                    var t = ((e.value || '') + ' ' + (e.textContent || '')).trim();
                    return t.indexOf('Yemekhane Karta Para Y') !== -1;
                  });
                  if(!loadBtn){
                    loadBtn = deepest('div,span', function(e){
                      return (e.textContent || '').trim().indexOf('Yemekhane Karta Para Y') === 0;
                    });
                  }
                  var amountInp = null;
                  if(tutarEl){
                    var sc = tutarEl.parentElement;
                    for(var k = 0; k < 4 && sc && !amountInp; k++){
                      amountInp = Array.from(sc.querySelectorAll('input')).find(function(i){
                        return i.type !== 'hidden' && i.type !== 'checkbox' && i.type !== 'submit' && i.type !== 'button';
                      }) || null;
                      if(!amountInp) sc = sc.parentElement;
                    }
                  }

                  if(tutarEl && loadBtn && amountInp && !document.getElementById('itu-quick-box')){
                    var box = document.createElement('div');
                    box.id = 'itu-quick-box';
                    box.style.cssText = 'width:100%;box-sizing:border-box;background:#f8f9fa;border:1px solid #dee2e6;border-radius:8px;padding:12px;margin-bottom:16px;';

                    var anchor = tutarEl;
                    var ap = tutarEl.parentElement;
                    if(ap && ap.contains(amountInp) && !ap.contains(loadBtn) && ap.children.length <= 4){
                      anchor = ap;
                    }
                    anchor.parentElement.insertBefore(box, anchor);
                    var frm = loadBtn.form || (loadBtn.closest ? loadBtn.closest('form') : null);
                    if(frm && !frm.contains(box)){
                      frm.insertBefore(box, frm.firstChild);
                    }

                    var isEn = (window.ItuQuickTopUp && window.ItuQuickTopUp.getLang) ? (window.ItuQuickTopUp.getLang() === 'en') : false;
                    var titleRow = document.createElement('div');
                    titleRow.style.cssText = 'display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:8px;';
                    var title = document.createElement('div');
                    title.style.cssText = 'font-weight:bold;font-size:14px;color:#002855;';
                    title.textContent = isEn ? 'Quick Top-Up' : 'Hızlı Yükleme';
                    titleRow.appendChild(title);
                    if(window.ItuQuickTopUp && window.ItuQuickTopUp.openInCustomTab){
                      var brBtn = document.createElement('button');
                      brBtn.type = 'button';
                      brBtn.textContent = isEn ? 'Top up in Browser' : 'Tarayıcıda Yükle';
                      brBtn.style.cssText = 'background:#e8f0fe;color:#002855;border:1px solid #c5d7f2;border-radius:5px;padding:4px 9px;font-size:11px;font-weight:bold;cursor:pointer;white-space:nowrap;';
                      brBtn.onclick = function(ev){
                        ev.preventDefault();
                        ev.stopPropagation();
                        window.ItuQuickTopUp.openInCustomTab('https://kampuskart.itu.edu.tr/User/LoginITU');
                      };
                      titleRow.appendChild(brBtn);
                    }
                    box.appendChild(titleRow);

                    if(anchor === tutarEl){
                      box.appendChild(tutarEl);
                      var inpWrap = amountInp;
                      while(inpWrap.parentElement && inpWrap.parentElement !== document.body && inpWrap.parentElement.querySelectorAll('input').length === 1 && !inpWrap.parentElement.contains(loadBtn) && !inpWrap.parentElement.contains(box)){
                        inpWrap = inpWrap.parentElement;
                      }
                      box.appendChild(inpWrap);
                    } else {
                      box.appendChild(anchor);
                    }
                    var btnWrap = loadBtn;
                    if(btnWrap.parentElement && btnWrap.parentElement.children.length === 1 && !btnWrap.parentElement.contains(box)){
                      btnWrap = btnWrap.parentElement;
                    }
                    box.appendChild(btnWrap);
                    btnWrap.style.margin = '8px 0 0 0';
                    btnWrap.style.padding = '0';
                    btnWrap.style.width = '100%';
                    btnWrap.style.maxWidth = 'none';
                    btnWrap.style.boxSizing = 'border-box';
                    loadBtn.style.width = '100%';
                    loadBtn.style.maxWidth = 'none';
                    loadBtn.style.boxSizing = 'border-box';
                    loadBtn.style.margin = '0';
                    loadBtn.style.borderRadius = '6px';

                    var status = document.createElement('div');
                    status.style.cssText = 'display:none;font-size:12px;color:#d9534f;margin-top:6px;';

                    function setAmountAndLoad(amount){
                      if(!(amount > 0)){
                        status.textContent = isEn ? 'Balance is already at or above this value.' : 'Bakiye zaten bu değerde veya üzerinde.';
                        status.style.display = 'block';
                        return;
                      }
                      status.textContent = '';
                      status.style.display = 'none';
                      var v = amount.toFixed(2);
                      try {
                        var setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set;
                        setter.call(amountInp, v);
                      } catch(e){ amountInp.value = v; }
                      amountInp.dispatchEvent(new Event('input', {bubbles:true}));
                      amountInp.dispatchEvent(new Event('change', {bubbles:true}));
                      amountInp.dispatchEvent(new Event('keyup', {bubbles:true}));
                      amountInp.dispatchEvent(new Event('blur', {bubbles:true}));
                      setTimeout(function(){ loadBtn.click(); }, 150);
                    }

                    var mealPrice = (window.ItuQuickTopUp && window.ItuQuickTopUp.getMealPrice) ? (parseFloat(window.ItuQuickTopUp.getMealPrice()) || 60) : 60;
                    var mults = [1, 2, 10, 14];
                    function buildRows(mp){
                      var oldRows = box.querySelectorAll('.itu-q-sec');
                      for(var i = 0; i < oldRows.length; i++) oldRows[i].parentElement.removeChild(oldRows[i]);
                      function makeRow(label, prefix, color, calc){
                        var sec = document.createElement('div');
                        sec.className = 'itu-q-sec';
                        var lbl = document.createElement('div');
                        lbl.style.cssText = 'font-size:11px;color:#555;margin-top:10px;';
                        lbl.textContent = label;
                        var row = document.createElement('div');
                        row.style.cssText = 'display:flex;gap:6px;margin-top:6px;';
                        mults.forEach(function(m){
                          var val = Math.round(m * mp * 100) / 100;
                          var b = document.createElement('button');
                          b.type = 'button';
                          b.textContent = prefix + val;
                          var amt = calc(val);
                          var isDis = !(amt > 0);
                          b.disabled = isDis;
                          b.style.cssText = 'flex:1;padding:9px 0;border:none;border-radius:6px;font-size:14px;font-weight:bold;color:#fff;background:' + (isDis ? '#adb5bd' : color) + ';opacity:' + (isDis ? '0.55' : '1') + ';cursor:' + (isDis ? 'not-allowed' : 'pointer') + ';';
                          b.onclick = function(ev){
                            ev.preventDefault();
                            ev.stopPropagation();
                            if(b.disabled) return;
                            setAmountAndLoad(calc(val));
                          };
                          row.appendChild(b);
                        });
                        sec.appendChild(lbl);
                        sec.appendChild(row);
                        return sec;
                      }
                      var rDiv = document.getElementById('itu-rule-div');
                      var s1 = makeRow(isEn ? 'Quick add (top up by amount)' : 'Hızlı ekle (tutar kadar yükle)', '+', '#002855', function(v){ return v; });
                      var s2 = makeRow(isEn ? 'Top up to target (set balance to)' : 'Bakiyeyi tamamla (bakiye bu değere gelsin)', '=', '#28a745', function(v){ return Math.round((v - curBal) * 100) / 100; });
                      if(rDiv){
                        box.insertBefore(s1, rDiv);
                        box.insertBefore(s2, rDiv);
                      } else {
                        box.appendChild(s1);
                        box.appendChild(s2);
                      }
                    }

                    var ruleDiv = document.createElement('div');
                    ruleDiv.id = 'itu-rule-div';
                    ruleDiv.style.cssText = 'border-top:1px solid #dee2e6;margin-top:12px;padding-top:10px;';
                    var curTh = (window.ItuQuickTopUp && window.ItuQuickTopUp.getThreshold) ? String(window.ItuQuickTopUp.getThreshold()) : '240';
                    var curTg = (window.ItuQuickTopUp && window.ItuQuickTopUp.getTarget) ? String(window.ItuQuickTopUp.getTarget()) : '840';
                    function fmtRule(th, tg, mp){
                      return isEn ? ('Th: ' + th + ' ₺ · Tgt: ' + tg + ' ₺ · Meal: ' + mp + ' ₺') : ('Alt: ' + th + ' ₺ · Hedef: ' + tg + ' ₺ · Yemek: ' + mp + ' ₺');
                    }
                    ruleDiv.innerHTML =
                      '<div style="font-size:11px;font-weight:bold;color:#002855;margin-bottom:3px;">' + (isEn ? "Home 'Fill Up' & meal settings" : "Ana ekran 'Tamamla' ve yemek ayarları") + '</div>' +
                      '<div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">' +
                        '<span id="itu-rule-sum" style="font-size:11.5px;color:#333;">' + fmtRule(curTh, curTg, mealPrice) + '</span>' +
                        '<button type="button" id="itu-rule-edit" style="background:#002855;color:#fff;border:none;border-radius:5px;padding:6px 12px;font-size:11px;font-weight:bold;">' + (isEn ? 'Edit' : 'Düzenle') + '</button>' +
                      '</div>';
                    box.appendChild(ruleDiv);
                    box.appendChild(status);
                    buildRows(mealPrice);

                    window.__ituRefreshRule = function(th, tg, mp){
                      var mpNum = parseFloat(mp) || mealPrice;
                      mealPrice = mpNum;
                      var s = document.getElementById('itu-rule-sum');
                      if(s) s.textContent = fmtRule(th, tg, mp);
                      buildRows(mpNum);
                    };
                    document.getElementById('itu-rule-edit').onclick = function(){
                      if(window.ItuQuickTopUp && window.ItuQuickTopUp.openRuleDialog){
                        window.ItuQuickTopUp.openRuleDialog();
                      }
                    };
                    if(window.ItuQuickTopUp){
                      var pendStr = window.ItuQuickTopUp.consume();
                      var pend = parseFloat(pendStr);
                      if(pend > 0){
                        status.textContent = (isEn ? 'Starting top-up: ' : 'Yükleme başlatılıyor: ') + pend.toFixed(2) + ' ₺';
                        status.style.color = '#002855';
                        status.style.display = 'block';
                        setTimeout(function(){ setAmountAndLoad(pend); }, 250);
                      }
                    }
                  }
                  console.log('[ITU_PATCH] kampus kart layout applied, bal=' + curBal + ', hasTutar=' + !!tutarEl + ', hasBtn=' + !!loadBtn + ', hasInp=' + !!amountInp);
                })();
            """.trimIndent().lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
            val escapedJs = js.replace("\\", "\\\\").replace("\"", "\\\"")
            addInstructions(
                0,
                """
                    if-eqz p1, :done
                    const-string v0, "https://kampuskart.itu.edu.tr/"
                    invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :done
                    const-string v0, "$escapedJs"
                    const/4 v1, 0x0
                    invoke-virtual {p0, v0, v1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
                    :done
                    return-void
                """.trimIndent()
            )
        }

        val posAutofillHelper = ImmutableMethod(
            RNC_WEBVIEW_CLIENT,
            "ituInjectPosAutofillJs",
            listOf(
                ImmutableMethodParameter("Landroid/webkit/WebView;", null, "webView"),
                ImmutableMethodParameter("Ljava/lang/String;", null, "url")
            ),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4)
        ).toMutable().apply {
            val posJs = """
                (function(){
                  if(!document.body) return;
                  var txt = (document.body.innerText || '').toLowerCase();
                  if(location.hostname.indexOf('portal.itu.edu.tr') !== -1 && window.ItuQuickTopUp && window.ItuQuickTopUp.saveMealPrice){
                    var rawTxt = document.body.innerText || '';
                    var reSp = /₺\s*-\s*([\d.,]+)/g;
                    var counts = {};
                    var m;
                    while((m = reSp.exec(rawTxt)) !== null){
                      var v = parseFloat(m[1].replace(/\./g,'').replace(',','.'));
                      if(v > 10 && v < 500){
                        var k = (Math.round(v * 100) / 100).toString();
                        counts[k] = (counts[k] || 0) + 1;
                      }
                    }
                    var curMp = parseFloat(window.ItuQuickTopUp.getMealPrice()) || 60;
                    var bestK = null, bestC = 0;
                    Object.keys(counts).forEach(function(k){
                      var kv = parseFloat(k);
                      if(Math.abs(kv - curMp) >= 0.5 && counts[k] >= 5 && counts[k] > bestC){
                        bestC = counts[k];
                        bestK = k;
                      }
                    });
                    if(bestK){
                      window.ItuQuickTopUp.saveMealPrice(bestK);
                    }
                  }
                  var isPos = txt.indexOf('kart sahibi') !== -1 || txt.indexOf('kart no') !== -1 || txt.indexOf('cvv') !== -1 || txt.indexOf('sanal pos') !== -1;
                  var is3ds = txt.indexOf('3d') !== -1 || txt.indexOf('doğrulama kodu') !== -1 || txt.indexOf('sms') !== -1 || txt.indexOf('tek kullanımlık') !== -1 || txt.indexOf('otp') !== -1;
                  if(!isPos && !is3ds) return;
                  document.querySelectorAll('form').forEach(function(f){ f.setAttribute('autocomplete','on'); });
                  function hintOf(el){
                    var lbl = '';
                    if(el.id){
                      var l = document.querySelector('label[for="' + el.id + '"]');
                      if(l) lbl = l.textContent || '';
                    }
                    var p = el.parentElement;
                    if(p && lbl.length < 2) lbl = (p.innerText || '').slice(0, 60);
                    return ((el.name || '') + ' ' + (el.id || '') + ' ' + (el.placeholder || '') + ' ' + (el.getAttribute('aria-label') || '') + ' ' + lbl).toLowerCase();
                  }
                  if(isPos){
                    document.querySelectorAll('input,select').forEach(function(el){
                      if(el.type === 'hidden' || el.type === 'submit' || el.type === 'button') return;
                      var h = hintOf(el);
                      if(h.indexOf('cvv') !== -1 || h.indexOf('cvc') !== -1 || h.indexOf('güvenlik') !== -1){
                        el.setAttribute('autocomplete','cc-csc');
                        el.setAttribute('inputmode','numeric');
                      } else if(h.indexOf('kart no') !== -1 || h.indexOf('pan') !== -1 || h.indexOf('cardnumber') !== -1 || h.indexOf('card number') !== -1 || h.indexOf('kart numara') !== -1){
                        el.setAttribute('autocomplete','cc-number');
                        el.setAttribute('inputmode','numeric');
                      } else if(h.indexOf('sahibi') !== -1 || h.indexOf('holder') !== -1 || h.indexOf('ad soyad') !== -1 || h.indexOf('adı soyadı') !== -1){
                        el.setAttribute('autocomplete','cc-name');
                      } else if(h.indexOf('ay') !== -1 || h.indexOf('month') !== -1 || h.indexOf('expm') !== -1){
                        el.setAttribute('autocomplete','cc-exp-month');
                      } else if(h.indexOf('yıl') !== -1 || h.indexOf('yil') !== -1 || h.indexOf('year') !== -1 || h.indexOf('expy') !== -1){
                        el.setAttribute('autocomplete','cc-exp-year');
                      }
                    });
                    if(location.hostname.indexOf('.itu.edu.tr') === -1){
                      document.querySelectorAll('form').forEach(function(f){ f.setAttribute('autocomplete','on'); });
                    }
                  }
                  if(is3ds){
                    document.querySelectorAll('input').forEach(function(el){
                      if(el.type === 'hidden' || el.type === 'submit' || el.type === 'button' || el.type === 'checkbox') return;
                      var h = hintOf(el);
                      if(h.indexOf('kod') !== -1 || h.indexOf('code') !== -1 || h.indexOf('otp') !== -1 || h.indexOf('sms') !== -1 || h.indexOf('şifre') !== -1 || h.indexOf('sifre') !== -1 || h.indexOf('pass') !== -1){
                        el.setAttribute('autocomplete','one-time-code');
                        el.setAttribute('inputmode','numeric');
                      }
                    });
                  }
                })();
            """.trimIndent().lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
            val escapedPosJs = posJs.replace("\\", "\\\\").replace("\"", "\\\"")
            addInstructions(
                0,
                """
                    if-eqz p1, :done
                    const-string v0, "https://"
                    invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :done
                    const-string v0, "$escapedPosJs"
                    const/4 v1, 0x0
                    invoke-virtual {p0, v0, v1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
                    :done
                    return-void
                """.trimIndent()
            )
        }

        val loginHelperJsMethod = ImmutableMethod(
            RNC_WEBVIEW_CLIENT,
            "ituInjectLoginHelperJs",
            listOf(
                ImmutableMethodParameter("Landroid/webkit/WebView;", null, "webView"),
                ImmutableMethodParameter("Ljava/lang/String;", null, "url")
            ),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4)
        ).toMutable().apply {
            val loginJs = """
                (function initItuLogin(){
                  if(window.__ituLoginBound) return;
                  var h = (location.hostname || '').toLowerCase();
                  if(h !== 'girisv3.itu.edu.tr' && h !== 'webmail.itu.edu.tr') return;
                  var passInp = document.querySelector('input[type="password"]');
                  if(!passInp){
                    if(!window.__ituLoginTries) window.__ituLoginTries = 0;
                    if(window.__ituLoginTries < 10){
                      window.__ituLoginTries++;
                      setTimeout(initItuLogin, 250);
                    }
                    return;
                  }
                  var form = passInp.form || passInp.closest('form') || document;
                  var userInp = Array.from(form.querySelectorAll('input')).find(function(i){
                    var tp = (i.type || 'text').toLowerCase();
                    return i !== passInp && (tp === 'text' || tp === 'email' || tp === 'tel' || tp === '');
                  });
                  var loginBtn = Array.from(form.querySelectorAll('button,input[type="submit"],input[type="button"]')).find(function(b){
                    if(b.type === 'submit') return true;
                    var t = ((b.value || '') + ' ' + (b.textContent || '')).toLowerCase();
                    return t.indexOf('giriş') !== -1 || t.indexOf('giris') !== -1 || t.indexOf('login') !== -1 || t.indexOf('oturum') !== -1;
                  });
                  if(!userInp || !loginBtn) return;
                  window.__ituLoginBound = true;

                  var bridge = window.ItuQuickTopUp;
                  var isEn = (bridge && bridge.getLang) ? (bridge.getLang() === 'en') : false;

                  function setVal(el, val){
                    try {
                      var setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set;
                      setter.call(el, val);
                    } catch(e){ el.value = val; }
                    el.dispatchEvent(new Event('input', {bubbles:true}));
                    el.dispatchEvent(new Event('change', {bubbles:true}));
                  }

                  var bodyLow = ((document.body && document.body.innerText) || '').toLowerCase();
                  var hasErr = bodyLow.indexOf('hatalı') !== -1 || bodyLow.indexOf('hatali') !== -1
                    || bodyLow.indexOf('yanlış') !== -1 || bodyLow.indexOf('yanlis') !== -1
                    || bodyLow.indexOf('invalid') !== -1 || bodyLow.indexOf('incorrect') !== -1
                    || bodyLow.indexOf('başarısız') !== -1 || bodyLow.indexOf('failed') !== -1;

                  if(bridge && bridge.hasSavedLogin && bridge.hasSavedLogin() === '1'){
                    if(!hasErr && bridge.canAutoLogin && bridge.canAutoLogin() === '1'){
                      var su = bridge.getSavedUser ? bridge.getSavedUser() : '';
                      var sp = bridge.getSavedPass ? bridge.getSavedPass() : '';
                      if(su && sp){
                        if(bridge.markAutoLoginAttempt) bridge.markAutoLoginAttempt();
                        setVal(userInp, su);
                        setVal(passInp, sp);
                        setTimeout(function(){ loginBtn.click(); }, 120);
                        return;
                      }
                    }
                  }

                  var cb = document.getElementById('itu-remember-cb');
                  if(!cb){
                    var wrap = document.createElement('label');
                    wrap.id = 'itu-remember-wrap';
                    wrap.style.cssText = 'display:flex;align-items:center;gap:8px;margin:10px 2px 12px 2px;cursor:pointer;font-size:13px;font-weight:600;color:#1e293b;user-select:none;';
                    cb = document.createElement('input');
                    cb.type = 'checkbox';
                    cb.id = 'itu-remember-cb';
                    cb.style.cssText = 'width:18px!important;height:18px!important;min-width:18px!important;max-width:18px!important;flex:0 0 18px!important;padding:0!important;margin:0!important;border:none!important;background:transparent!important;box-shadow:none!important;accent-color:#002855;cursor:pointer;-webkit-appearance:checkbox;appearance:auto;';
                    var span = document.createElement('span');
                    span.textContent = isEn ? 'Remember me' : 'Beni Hatırla';
                    wrap.appendChild(cb);
                    wrap.appendChild(span);

                    var btnAnchor = loginBtn;
                    while(btnAnchor.parentElement && btnAnchor.parentElement !== form && btnAnchor.parentElement !== document.body && !btnAnchor.parentElement.contains(passInp)){
                      btnAnchor = btnAnchor.parentElement;
                    }
                    if(btnAnchor.parentElement){
                      btnAnchor.parentElement.insertBefore(wrap, btnAnchor);
                    }
                  }

                  function persistIfChecked(){
                    if(cb && cb.checked && bridge && bridge.saveLogin){
                      var u = (userInp.value || '').trim();
                      var p = passInp.value || '';
                      if(u.length > 0 && p.length > 0){
                        bridge.saveLogin(u, p);
                      }
                    }
                  }

                  if(form && form.addEventListener){
                    form.addEventListener('submit', persistIfChecked, true);
                  }
                  loginBtn.addEventListener('click', persistIfChecked, true);

                  var lastKeyTs = 0;
                  var autoSubmitted = false;
                  var initUser = userInp.value || '';
                  var initPass = passInp.value || '';
                  function onKey(){ lastKeyTs = Date.now(); }
                  userInp.addEventListener('keydown', onKey, true);
                  passInp.addEventListener('keydown', onKey, true);

                  function checkAutofillSubmit(){
                    if(autoSubmitted) return;
                    var u = (userInp.value || '').trim();
                    var p = passInp.value || '';
                    if(u.length > 0 && p.length >= 4 && (u !== initUser || p !== initPass)){
                      if(Date.now() - lastKeyTs > 450){
                        autoSubmitted = true;
                        persistIfChecked();
                        setTimeout(function(){ loginBtn.click(); }, 150);
                      }
                    }
                  }
                  userInp.addEventListener('input', checkAutofillSubmit, true);
                  passInp.addEventListener('input', checkAutofillSubmit, true);
                  userInp.addEventListener('change', checkAutofillSubmit, true);
                  passInp.addEventListener('change', checkAutofillSubmit, true);
                  var afTicks = 0;
                  var afTimer = setInterval(function(){
                    afTicks++;
                    checkAutofillSubmit();
                    if(autoSubmitted || afTicks > 180) clearInterval(afTimer);
                  }, 300);
                })();
            """.trimIndent().lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
            val escapedLoginJs = loginJs.replace("\\", "\\\\").replace("\"", "\\\"")
            addInstructions(
                0,
                """
                    if-eqz p1, :done
                    invoke-static {p1}, $AUTO_HELPER->isAllowedLoginUrl(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :done
                    const-string v0, "$escapedLoginJs"
                    const/4 v1, 0x0
                    invoke-virtual {p0, v0, v1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
                    :done
                    return-void
                """.trimIndent()
            )
        }

        val portalShortcutJsMethod = ImmutableMethod(
            RNC_WEBVIEW_CLIENT,
            "ituInjectPortalShortcutJs",
            listOf(
                ImmutableMethodParameter("Landroid/webkit/WebView;", null, "webView"),
                ImmutableMethodParameter("Ljava/lang/String;", null, "url")
            ),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4)
        ).toMutable().apply {
            val scJs = """
                (function(){
                  if(window.__ituScBound) return;
                  var h = (location.hostname || '').toLowerCase();
                  if(h.indexOf('.itu.edu.tr') === -1 || h === 'girisv3.itu.edu.tr') return;
                  window.__ituScBound = true;

                  if(h === 'portal.itu.edu.tr'){
                    function fixSanalPos(){
                      document.querySelectorAll('a[href]').forEach(function(a){
                        if(a.__ituPosFixed) return;
                        var href = (a.getAttribute('href') || '').toLowerCase();
                        var txt = (a.innerText || '').toLowerCase();
                        if(href.indexOf('kampuskart.itu.edu.tr') !== -1 || txt.indexOf('sanal pos') !== -1){
                          a.__ituPosFixed = true;
                          a.removeAttribute('target');
                          a.setAttribute('href', 'https://kampuskart.itu.edu.tr/User/LoginITU');
                          a.addEventListener('click', function(ev){
                            if(Date.now() < suppressClickUntil) return;
                            ev.preventDefault();
                            ev.stopPropagation();
                            window.location.href = 'https://kampuskart.itu.edu.tr/User/LoginITU';
                          }, true);
                        }
                      });
                    }
                    fixSanalPos();
                    setTimeout(fixSanalPos, 800);
                    setTimeout(fixSanalPos, 2000);
                  }

                  var timer = null;
                  var sx = 0, sy = 0;
                  var suppressClickUntil = 0;

                  function findTarget(el){
                    var cur = el;
                    var best = null;
                    for(var d = 0; d < 7 && cur && cur !== document.body; d++){
                      if(cur.tagName === 'A' && cur.getAttribute('href')){
                        return cur;
                      }
                      if(!best && (cur.tagName === 'BUTTON' || cur.getAttribute('onclick') || cur.getAttribute('data-url') || cur.getAttribute('data-href') || cur.getAttribute('role') === 'button')){
                        best = cur;
                      }
                      if(!best && cur.className && typeof cur.className === 'string' && /(card|box|tile|menu|item|btn)/i.test(cur.className)){
                        var innerA = cur.querySelector('a[href]');
                        if(innerA) return innerA;
                        best = cur;
                      }
                      cur = cur.parentElement;
                    }
                    return best;
                  }

                  function extractUrl(el){
                    if(!el) return location.href;
                    var a = el.tagName === 'A' ? el : (el.querySelector ? el.querySelector('a[href]') : null);
                    if(a){
                      var raw = (a.getAttribute('href') || '').trim();
                      if(raw && raw !== '#' && raw.indexOf('javascript:') !== 0){
                        try { return new URL(raw, location.href).href; } catch(e){ if(a.href) return a.href; }
                      }
                    }
                    var du = el.getAttribute('data-url') || el.getAttribute('data-href');
                    if(du){
                      try { return new URL(du, location.href).href; } catch(e){}
                    }
                    var oc = el.getAttribute('onclick') || '';
                    var m = oc.match(/['"]((https?:\/\/|\/)[^'"]+)['"]/);
                    if(m){
                      try { return new URL(m[1], location.href).href; } catch(e){}
                    }
                    return location.href;
                  }

                  function extractTitle(el){
                    var raw = (el && (el.innerText || el.getAttribute('title') || el.getAttribute('aria-label'))) || document.title || '';
                    var lines = raw.split(/\r?\n/).map(function(s){ return s.trim(); }).filter(function(s){ return s.length > 0; });
                    var t = lines[0] || document.title || 'Kısayol';
                    return t.slice(0, 36);
                  }

                  function cancel(){
                    if(timer){ clearTimeout(timer); timer = null; }
                  }

                  document.addEventListener('touchstart', function(ev){
                    if(!ev.touches || ev.touches.length !== 1) return;
                    var target = findTarget(ev.target);
                    if(!target) return;
                    sx = ev.touches[0].clientX;
                    sy = ev.touches[0].clientY;
                    cancel();
                    timer = setTimeout(function(){
                      timer = null;
                      suppressClickUntil = Date.now() + 600;
                      var url = extractUrl(target);
                      var title = extractTitle(target);
                      if(window.ItuQuickTopUp && window.ItuQuickTopUp.promptAddShortcut){
                        window.ItuQuickTopUp.promptAddShortcut(title, url);
                      }
                    }, 550);
                  }, true);

                  document.addEventListener('touchmove', function(ev){
                    if(!timer || !ev.touches || !ev.touches[0]) return;
                    if(Math.abs(ev.touches[0].clientX - sx) > 12 || Math.abs(ev.touches[0].clientY - sy) > 12){
                      cancel();
                    }
                  }, true);
                  document.addEventListener('touchend', cancel, true);
                  document.addEventListener('touchcancel', cancel, true);
                  document.addEventListener('click', function(ev){
                    if(Date.now() < suppressClickUntil){
                      ev.preventDefault();
                      ev.stopPropagation();
                    }
                  }, true);
                })();
            """.trimIndent().lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
            val escapedScJs = scJs.replace("\\", "\\\\").replace("\"", "\\\"")
            addInstructions(
                0,
                """
                    if-eqz p1, :done
                    const-string v0, ".itu.edu.tr"
                    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v0
                    if-eqz v0, :done
                    const-string v0, "$escapedScJs"
                    const/4 v1, 0x0
                    invoke-virtual {p0, v0, v1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
                    :done
                    return-void
                """.trimIndent()
            )
        }

        clientClass.methods.add(onPageFinishedHelper)
        clientClass.methods.add(rewriteUrlHelper)
        clientClass.methods.add(loginHelperJsMethod)
        clientClass.methods.add(portalShortcutJsMethod)
        clientClass.methods.add(injectJsHelper)
        clientClass.methods.add(posAutofillHelper)

        RNCWebViewOnDownloadStartFingerprint.methodOrNull?.addInstructions(
            0,
            """
                if-eqz p1, :allow_dl
                const-string v0, "kampuskart.itu.edu.tr"
                invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v0
                if-nez v0, :block_dl
                const-string v0, "gizliliktaahhudu"
                invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :allow_dl
                :block_dl
                return-void
                :allow_dl
                nop
            """.trimIndent()
        )

        RNCWebViewOnPageFinishedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1, p2}, $RNC_WEBVIEW_CLIENT->ituOnPageFinished(Landroid/webkit/WebView;Ljava/lang/String;)V
            """.trimIndent()
        )

        val existingLoadUrl = RNCWebViewLoadUrlFingerprint.methodOrNull
        if (existingLoadUrl != null) {
            existingLoadUrl.addInstructions(
                0,
                """
                    invoke-static {p1}, $RNC_WEBVIEW_CLIENT->ituRewriteUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                    invoke-static {p0, p1}, $AUTO_HELPER->onWebViewLoadUrl(Landroid/webkit/WebView;Ljava/lang/String;)V
                """.trimIndent()
            )
        } else {
            val overrideLoadUrl = ImmutableMethod(
                RNC_WEBVIEW,
                "loadUrl",
                listOf(ImmutableMethodParameter("Ljava/lang/String;", null, "url")),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(2)
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-static {p1}, $RNC_WEBVIEW_CLIENT->ituRewriteUrl(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object p1
                        invoke-static {p0, p1}, $AUTO_HELPER->onWebViewLoadUrl(Landroid/webkit/WebView;Ljava/lang/String;)V
                        invoke-super {p0, p1}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V
                        return-void
                    """.trimIndent()
                )
            }
            RNCWebViewClassFingerprint.classDef.methods.add(overrideLoadUrl)
        }
        val existingLoadUrlHeaders = RNCWebViewLoadUrlHeadersFingerprint.methodOrNull
        if (existingLoadUrlHeaders != null) {
            existingLoadUrlHeaders.addInstructions(
                0,
                """
                    invoke-static {p1}, $RNC_WEBVIEW_CLIENT->ituRewriteUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                    invoke-static {p0, p1}, $AUTO_HELPER->onWebViewLoadUrl(Landroid/webkit/WebView;Ljava/lang/String;)V
                """.trimIndent()
            )
        } else {
            val overrideLoadUrlHeaders = ImmutableMethod(
                RNC_WEBVIEW,
                "loadUrl",
                listOf(
                    ImmutableMethodParameter("Ljava/lang/String;", null, "url"),
                    ImmutableMethodParameter("Ljava/util/Map;", null, "headers")
                ),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(3)
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-static {p1}, $RNC_WEBVIEW_CLIENT->ituRewriteUrl(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object p1
                        invoke-static {p0, p1}, $AUTO_HELPER->onWebViewLoadUrl(Landroid/webkit/WebView;Ljava/lang/String;)V
                        invoke-super {p0, p1, p2}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;Ljava/util/Map;)V
                        return-void
                    """.trimIndent()
                )
            }
            RNCWebViewClassFingerprint.classDef.methods.add(overrideLoadUrlHeaders)
        }

        val existingOnResume = MainActivityOnResumeFingerprint.methodOrNull
        if (existingOnResume != null) {
            existingOnResume.addInstructions(
                0,
                """
                    invoke-static {p0}, $AUTO_HELPER->attach(Landroid/app/Activity;)V
                """.trimIndent()
            )
        } else {
            val overrideOnResume = ImmutableMethod(
                MAIN_ACTIVITY,
                "onResume",
                emptyList(),
                "V",
                AccessFlags.PROTECTED.value,
                null,
                null,
                MutableMethodImplementation(1)
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-super {p0}, Lcom/facebook/react/ReactActivity;->onResume()V
                        invoke-static {p0}, $AUTO_HELPER->attach(Landroid/app/Activity;)V
                        return-void
                    """.trimIndent()
                )
            }
            MainActivityClassFingerprint.classDef.methods.add(overrideOnResume)
        }
    }
}
