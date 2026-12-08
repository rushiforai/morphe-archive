/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.mygate.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.mygate.shared.Constants.COMPATIBILITY_MYGATE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner ads, sponsored cards, ad SDK loaders, and neutralizes the VIP crown icon.",
) {
    compatibleWith(COMPATIBILITY_MYGATE)

    execute {
        // ── 1. MygateAdLoader entry points — short-circuit every ad load call ─────────
        listOf(
            // loadAd() — pre-approval, allow-entries, activity-feed popup
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/MygateAdLoader;",
                name = "loadAd",
                returnType = "V",
                parameters = listOf(
                    "Landroid/widget/ImageView;",
                    "Lcom/mygate/adsdk/ScratchView;",
                    "Landroid/widget/TextView;",
                    "Landroid/widget/FrameLayout;",
                ),
            ),
            // loadGlobalMastheadAd() — visitor profile card masthead
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/MygateAdLoader;",
                name = "loadGlobalMastheadAd",
                returnType = "V",
                parameters = listOf("Landroid/widget/ImageView;"),
            ),
            // loadImageAd() — dashboard image/spotlight ad
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/MygateAdLoader;",
                name = "loadImageAd",
                returnType = "V",
                parameters = listOf("Landroid/widget/ImageView;", "I", "I"),
            ),
            // getMyGateAdData (4-param) — background ad fetch
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/MygateAdLoader;",
                name = "getMyGateAdData",
                returnType = "V",
                parameters = listOf(
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Lcom/mygate/adsdk/utils/MygateAdDataListener;",
                    "Z",
                ),
            ),
            // getMyGateAdData (7-param) — extended background ad fetch
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/MygateAdLoader;",
                name = "getMyGateAdData",
                returnType = "V",
                parameters = listOf(
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Lcom/mygate/adsdk/utils/MygateAdDataListener;",
                    "Z",
                    "Z",
                ),
            ),
            // getMyGateMultiAdData — multi-ad carousel
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/MygateAdLoader;",
                name = "getMyGateMultiAdData",
                returnType = "V",
                parameters = listOf(
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Lcom/mygate/adsdk/utils/MygateAdDataListener;",
                    "Z",
                    "Z",
                ),
            ),
            // FloatingBannerAdHandler — floating bottom-sheet banner ads
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/ads/FloatingBannerAdHandler;",
                name = "loadAd",
                returnType = "V",
                parameters = listOf("Ljava/lang/String;", "Z"),
            ),
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/ads/FloatingBannerAdHandler;",
                name = "loadViews",
                returnType = "V",
                parameters = emptyList(),
            ),
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/ads/FloatingBannerAdHandler;",
                name = "showAd",
                returnType = "V",
                parameters = emptyList(),
            ),
            // NotificationEngine approval alert / creative request -> no-op
            Fingerprint(
                definingClass = "Lcom/mygate/user/modules/notifications/engine/NotificationEngine;",
                name = "c",
                returnType = "V",
                parameters = listOf(
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                ),
            ),
        ).forEach { it.method.addInstructions(0, "return-void") }

        // ── 2. Base ad URLs -> point to localhost sinkhole ───────────────────────────
        val sinkhole = "const-string v0, \"http://127.0.0.1:9/\"\nreturn-object v0"
        listOf("getBASE_URL", "getMETRIC_BASE_URL").forEach { name ->
            Fingerprint(
                definingClass = "Lcom/mygate/adsdk/MygateAdSdk;",
                name = name,
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
            ).method.addInstructions(0, sinkhole)
        }

        // ── 3. Disable ad SDK flags on Flat & UserInfo ────────────────────────────────
        val returnZero = "const-string v0, \"0\"\nreturn-object v0"
        listOf(
            "Lcom/mygate/user/modules/flats/entity/Flat;" to "getHomePageEnableAdSdk",
            "Lcom/mygate/user/modules/flats/entity/Flat;" to "getNotificationEnableAdSdk",
            "Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;" to "getHomePageEnableAdSdk",
            "Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;" to "getNotificationEnableAdSdk",
        ).forEach { (className, methodName) ->
            Fingerprint(
                definingClass = className,
                name = methodName,
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
            ).method.addInstructions(0, returnZero)
        }

        // ── 4. Clean up XML ad layouts & floating banner ad container ─────────────────
        resourceXml("res/layout/advertisement.xml").use { xml ->
            xml.elements().forEach { element ->
                val id = element.attribute("android:id")
                if (id == "@id/brand_details_layout" || id == "@id/second_submit" || id == "@id/disclaimer" || id == "@id/second_layout") {
                    element.setAttribute("android:visibility", "gone")
                    element.setAttribute("android:layout_width", "0.0dp")
                    element.setAttribute("android:layout_height", "0.0dp")
                }
            }
        }
        resourceXml("res/layout/item_activity_feed_ad_image.xml").use { xml ->
            xml.elements("LinearLayout").firstOrNull()?.let {
                it.setAttribute("android:visibility", "gone")
                it.setAttribute("android:layout_width", "0.0dp")
                it.setAttribute("android:layout_height", "0.0dp")
            }
        }
        resourceXml("res/layout/item_entry_update_ad.xml").use { xml ->
            xml.elements().firstOrNull()?.let {
                it.setAttribute("android:visibility", "gone")
                it.setAttribute("android:layout_width", "0.0dp")
                it.setAttribute("android:layout_height", "0.0dp")
            }
        }
        resourceXml("res/layout/home_activity.xml").use { xml ->
            xml.elements().forEach { element ->
                if (element.attribute("android:id") == "@id/floating_banner_ad_cl") {
                    element.setAttribute("android:visibility", "gone")
                    element.setAttribute("android:layout_width", "0.0dp")
                    element.setAttribute("android:layout_height", "0.0dp")
                }
            }
        }

        // ── 5. Neutralize VIP Crown & Promotional Plan Badges in XML ──────────────────
        resourceXml("res/layout/layout_plan_badge.xml").use { xml ->
            xml.root.let { root ->
                root.setAttribute("android:visibility", "gone")
                root.setAttribute("android:layout_width", "0.0dp")
                root.setAttribute("android:layout_height", "0.0dp")
            }
            xml.elements().forEach { element ->
                element.setAttribute("android:visibility", "gone")
                element.setAttribute("android:layout_width", "0.0dp")
                element.setAttribute("android:layout_height", "0.0dp")
            }
        }
        resourceXml("res/layout/view_flat_selection.xml").use { xml ->
            xml.elements().forEach { element ->
                if (element.attribute("android:id") == "@id/l_plan_badge") {
                    element.setAttribute("android:visibility", "gone")
                    element.setAttribute("android:layout_width", "0.0dp")
                    element.setAttribute("android:layout_height", "0.0dp")
                }
            }
        }
        resourceXml("res/layout/activity_settings.xml").use { xml ->
            xml.elements().forEach { element ->
                val id = element.attribute("android:id")
                if (id == "@id/l_plan_badge" || id == "@id/l_plan_badge_toolbar") {
                    element.setAttribute("android:visibility", "gone")
                    element.setAttribute("android:layout_width", "0.0dp")
                    element.setAttribute("android:layout_height", "0.0dp")
                }
            }
        }

        // ── 6. Flutter premium payload injection (UserProfileEngine.b) ────────────────
        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/engine/UserProfileEngine;",
            name = "b",
            returnType = "V",
            parameters = listOf(
                "Lcom/mygate/user/modules/userprofile/engine/UserProfileEngine;",
                "Lorg/json/JSONObject;",
                "Z",
            ),
        ).method.addInstructions(
            0,
            """
                new-instance v0, Lorg/json/JSONObject;
                invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
                const-string v1, "status"
                const-string v2, "ACTIVE"
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "code"
                const-string v2, "USER_PREMIUM_PLAN"
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "name"
                const-string v2, "Premium"
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "user_plan"
                invoke-virtual {p1, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                new-instance v0, Lorg/json/JSONObject;
                invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
                const-string v1, "status"
                const-string v2, "ACTIVE"
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "code"
                const-string v2, "SOCIETY_PREMIUM_PLAN"
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "name"
                const-string v2, "Premium"
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "sort_index"
                const/4 v2, 0x3
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;
                const-string v1, "society_highest_plan"
                invoke-virtual {p1, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "home_page_enabled_ad_sdk"
                const-string v2, "0"
                invoke-virtual {p1, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "notification_enabled_ad_sdk"
                invoke-virtual {p1, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            """,
        )

        // ── 6b. Filter MyPulse & sponsored ad cards in Notice Board WebView (cmp.mygate.com) ──
        val noticeAdFilterJs = "(function(){if(window.__morpheNoticeFilterInstalled){if(window.__morpheHideNoticeAds)window.__morpheHideNoticeAds();return;}window.__morpheNoticeFilterInstalled=true;var AD_HOST_RE=/mypulse|my_pulse|\\/digital\\/campaign|\\/creatives\\/|classifieds-be|trill\\.mygate|doubleclick|googlesyndication|googleadservices|adsdk/i;var PULSE_RE=/my\\s*_?pulse|\\bsponsored\\b|\\badvertisement\\b/i;var TYPE_AD_RE=/^(ad|ads|promo|promoted|sponsored|mypulse|my_pulse|campaign|cmp|marketing)$/i;var DATE_RE=/\\b(?:\\d{1,2}\\s+(?:jan|feb|mar|apr|may|jun|jul|aug|sep|sept|oct|nov|dec)[a-z]*,?\\s*'?(?:\\d{2,4})|(?:jan|feb|mar|apr|may|jun|jul|aug|sep|sept|oct|nov|dec)[a-z]*\\.?\\s+\\d{1,2},?\\s*'?(?:\\d{2,4}))\\b/gi;var NUM_DATE_RE=/\\b\\d{1,2}[\\/-]\\d{1,2}[\\/-]\\d{2,4}\\b/g;var TIME_RE=/\\b\\d{1,2}:\\d{2}\\s*(?:am|pm)?\\b/gi;var CHROME_RE=/\\b(?:today|yesterday|new|unread|ad|share|view|read\\s*more|likes?)\\b|\\b\\d+(?:\\.\\d+)?[km]?\\b/gi;var PUNCT_RE=/[\\s\\u2022\\u00b7|,.\\-:!?\\/()]+/g;function isMyPulseItem(item){if(!item||typeof item!=='object')return false;if(item.is_ad===true||item.is_ad===1||item.isAd===true||item.isAd===1||item.is_sponsored===true||item.isSponsored===true||item.is_promo===true||item.isPromo===true||item.is_mypulse===true||item.isMyPulse===true||item.ad===true||item.sponsored===true||item.campaign_id||item.campaignId||item.ad_id||item.adId)return true;var typeStr=String(item.notice_type||item.noticeType||item.type||item.sub_type||item.subType||item.category||'');if(TYPE_AD_RE.test(typeStr.trim()))return true;var fields=[item.author,item.author_name,item.authorName,item.published_by,item.publishedBy,item.created_by,item.createdBy,item.created_by_name,item.createdByName,item.sender,item.sender_name,item.senderName,item.source,item.category_name,item.categoryName,item.tag,item.tags,item.title,item.name,item.sub_title,item.subTitle];for(var i=0;i<fields.length;i++){if(fields[i]&&PULSE_RE.test(String(fields[i])))return true;}try{if(AD_HOST_RE.test(JSON.stringify(item)))return true;}catch(e){}var hasImg=!!(item.image||item.image_url||item.imageUrl||item.banner||item.banner_url||item.bannerUrl||item.creative_url||item.creativeUrl||item.media_url||item.mediaUrl);if(hasImg){var t=String(item.title||item.subject||item.heading||'').trim();var d=String(item.description||item.desc||item.body||item.message||item.content||item.text||'').trim();var a=String(item.author_name||item.authorName||item.published_by||item.publishedBy||item.created_by_name||item.createdByName||item.author||'').trim();if((!t||/^notice$/i.test(t))&&!d&&!a)return true;}return false;}function scrubJson(node){if(!node||typeof node!=='object')return node;if(Array.isArray(node)){var out=[];for(var i=0;i<node.length;i++){var el=node[i];if(el&&typeof el==='object'&&!Array.isArray(el)&&isMyPulseItem(el))continue;out.push(scrubJson(el));}return out;}var keys=Object.keys(node);for(var k=0;k<keys.length;k++){node[keys[k]]=scrubJson(node[keys[k]]);}return node;}function filterJsonText(txt){try{return JSON.stringify(scrubJson(JSON.parse(txt)));}catch(e){return txt;}}function scrubXhr(xhr){if(xhr.__morpheScrubbed||xhr.readyState!==4||xhr.status<200||xhr.status>=300)return;xhr.__morpheScrubbed=true;try{var rt=xhr.responseType;if(!rt||rt===''||rt==='text'){var raw=xhr.responseText;if(raw&&(raw[0]==='{'||raw[0]==='[')){var filtered=filterJsonText(raw);if(filtered!==raw){Object.defineProperty(xhr,'responseText',{configurable:true,get:function(){return filtered;}});Object.defineProperty(xhr,'response',{configurable:true,get:function(){return filtered;}});}}}else if(rt==='json'&&xhr.response&&typeof xhr.response==='object'){var scrubbed=scrubJson(xhr.response);Object.defineProperty(xhr,'response',{configurable:true,get:function(){return scrubbed;}});}}catch(e){}}if(typeof window.fetch==='function'){var origFetch=window.fetch;window.fetch=function(input){var url=typeof input==='string'?input:(input&&input.url?input.url:'');if(url&&AD_HOST_RE.test(url)&&url.indexOf('noticeListing')===-1){return Promise.resolve(new Response('{}',{status:200,headers:{'Content-Type':'application/json'}}));}return origFetch.apply(this,arguments).then(function(resp){try{var ct=(resp.headers&&resp.headers.get('content-type'))||'';if(resp&&resp.status>=200&&resp.status<300&&resp.status!==204&&(ct.indexOf('json')!==-1||(url&&url.toLowerCase().indexOf('notice')!==-1))){return resp.clone().text().then(function(txt){var filtered=filterJsonText(txt);if(filtered===txt)return resp;return new Response(filtered,{status:resp.status,statusText:resp.statusText,headers:resp.headers});}).catch(function(){return resp;});}}catch(e){}return resp;});};}if(window.XMLHttpRequest&&window.XMLHttpRequest.prototype){var origOpen=XMLHttpRequest.prototype.open;var origSend=XMLHttpRequest.prototype.send;XMLHttpRequest.prototype.open=function(m,u){this.__morpheUrl=u?String(u):'';this.__morpheScrubbed=false;if(!this.__morpheHooked){this.__morpheHooked=true;var x=this;this.addEventListener('readystatechange',function(){scrubXhr(x);});}return origOpen.apply(this,arguments);};XMLHttpRequest.prototype.send=function(){var xhr=this,u=xhr.__morpheUrl||'';if(u&&AD_HOST_RE.test(u)&&u.indexOf('noticeListing')===-1){try{Object.defineProperty(xhr,'readyState',{configurable:true,get:function(){return 4;}});Object.defineProperty(xhr,'status',{configurable:true,get:function(){return 200;}});Object.defineProperty(xhr,'responseText',{configurable:true,get:function(){return '{}';}});Object.defineProperty(xhr,'response',{configurable:true,get:function(){return '{}';}});setTimeout(function(){if(xhr.onreadystatechange)xhr.onreadystatechange();if(xhr.onload)xhr.onload();},0);return;}catch(e){}}var origRsc=xhr.onreadystatechange;if(typeof origRsc==='function'&&!origRsc.__morpheWrapped){var wrapped=function(){scrubXhr(xhr);return origRsc.apply(this,arguments);};wrapped.__morpheWrapped=true;xhr.onreadystatechange=wrapped;}return origSend.apply(this,arguments);};}function findCardContainer(el){var cur=el.parentElement,card=null;for(var d=0;d<9&&cur&&cur!==document.body&&cur!==document.documentElement;d++){if(cur.id==='root'||cur.id==='app'||cur.tagName==='MAIN')break;var txt=cur.textContent||'';if(txt.indexOf('Unread Notices')!==-1||txt.length>1500)break;var cr=cur.getBoundingClientRect();if(cr&&cr.height>=70&&cr.height<=680&&cr.width>=200){var cardKids=0;for(var k=0;k<cur.children.length;k++){var kEl=cur.children[k],kr=kEl.getBoundingClientRect();if(kr&&kr.height>=70&&kr.width>=200&&(kEl.querySelector('img')||(kEl.textContent||'').trim().length>25))cardKids++;}if(cardKids>=2)break;card=cur;}cur=cur.parentElement;}return card;}function hideCard(card){if(card&&card.style&&card.style.display!=='none'){card.style.setProperty('display','none','important');}}function hideAds(){try{var els=document.querySelectorAll('*');for(var i=0;i<els.length;i++){var el=els[i];if(el.childElementCount>1)continue;if(el.childElementCount===1&&(!el.firstElementChild||el.firstElementChild.tagName.toLowerCase()!=='svg'))continue;var t=(el.textContent||'').trim();if(!t)continue;if(t!=='Ad'&&t!=='AD'&&!PULSE_RE.test(t))continue;var r=el.getBoundingClientRect();if(!r||r.height<=0||r.height>60)continue;hideCard(findCardContainer(el));}var isNL=!!(window.location&&window.location.href&&window.location.href.indexOf('noticeListing')!==-1);var imgs=document.querySelectorAll('img');for(var m=0;m<imgs.length;m++){var img=imgs[m],src=img.getAttribute('src')||img.src||'',ir=img.getBoundingClientRect();if(src&&AD_HOST_RE.test(src)){hideCard(findCardContainer(img));continue;}if(isNL&&ir&&ir.width>=150&&ir.height>=60){var card=findCardContainer(img);if(!card)continue;var rawTxt=(card.innerText||card.textContent||'').trim();if(PULSE_RE.test(rawTxt)){hideCard(card);continue;}var stripped=rawTxt.replace(DATE_RE,'').replace(NUM_DATE_RE,'').replace(TIME_RE,'').replace(CHROME_RE,'').replace(PUNCT_RE,'');if(stripped.length<=2){hideCard(card);}}}}catch(e){}}window.__morpheHideNoticeAds=hideAds;hideAds();setTimeout(hideAds,300);setTimeout(hideAds,1000);setTimeout(hideAds,2500);document.addEventListener('load',function(e){if(e&&e.target&&e.target.tagName==='IMG')hideAds();},true);if(window.MutationObserver){var obs=new MutationObserver(function(){hideAds();});var root=document.documentElement||document.body;if(root)obs.observe(root,{childList:true,subtree:true});document.addEventListener('DOMContentLoaded',function(){var t=document.body||document.documentElement;if(t)obs.observe(t,{childList:true,subtree:true});hideAds();});}})();"
        val escapedNoticeAdFilterJs = noticeAdFilterJs.replace("\\", "\\\\").replace("\"", "\\\"")

        fun buildNoticeFilterSmali(webViewReg: String, urlReg: String, reg0: String, reg1: String, suffix: String): String =
            """
                if-eqz $webViewReg, :cond_skip_notice_$suffix
                if-eqz $urlReg, :cond_skip_notice_$suffix
                const-string $reg0, "noticeListing"
                invoke-virtual {$urlReg, $reg0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result $reg0
                if-nez $reg0, :cond_inject_notice_$suffix
                const-string $reg0, "cmp.mygate.com"
                invoke-virtual {$urlReg, $reg0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result $reg0
                if-eqz $reg0, :cond_skip_notice_$suffix
                :cond_inject_notice_$suffix
                const-string $reg0, "$escapedNoticeAdFilterJs"
                const/4 $reg1, 0x0
                invoke-virtual {$webViewReg, $reg0, $reg1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
            """

        // Use addInstructionsWithLabels so branch offsets rebind in the target method
        // (plain addInstructions keeps labels bound to InlineSmaliCompiler's dummy method, shifting targets when insertIndex > 0).
        fun injectNoticeAdFilter(original: MutableMethod, suffix: String) {
            val impl = original.implementation!!
            val oldFirstParam = impl.registerCount - original.numberOfParameterRegisters
            if (oldFirstParam >= 2) {
                original.addInstructionsWithLabels(
                    0,
                    buildNoticeFilterSmali("p1", "p2", "v0", "v1", suffix),
                    ExternalLabel("cond_skip_notice_$suffix", 0),
                )
            } else {
                val reg0 = impl.registerCount
                val (method, added) = original.addFreeRegisters(2)
                method.addInstructionsWithLabels(
                    added,
                    buildNoticeFilterSmali("v${oldFirstParam + 1}", "v${oldFirstParam + 2}", "v$reg0", "v${reg0 + 1}", suffix),
                    ExternalLabel("cond_skip_notice_$suffix", added),
                )
            }
        }

        injectNoticeAdFilter(
            Fingerprint(
                definingClass = "Lcom/mygate/user/common/ui/CustomWebviewActivity\$4;",
                name = "onPageStarted",
                returnType = "V",
                parameters = listOf(
                    "Landroid/webkit/WebView;",
                    "Ljava/lang/String;",
                    "Landroid/graphics/Bitmap;",
                ),
            ).method,
            "start",
        )

        injectNoticeAdFilter(
            Fingerprint(
                definingClass = "Lcom/mygate/user/common/ui/CustomWebviewActivity\$4;",
                name = "onPageFinished",
                returnType = "V",
                parameters = listOf(
                    "Landroid/webkit/WebView;",
                    "Ljava/lang/String;",
                ),
            ).method,
            "finish",
        )

        // ── 7. Flutter binary string sinkhole in libapp.so ────────────────────────────
        val replacements = listOf(
            // Endpoints & Image CDN Sinkholes
            "https://cmp.mygate.com/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099//".toByteArray(Charsets.UTF_8),
            "https://classifieds-be.mygate.com/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099/blocked-ads/".toByteArray(Charsets.UTF_8),
            "https://classifieds-be-mint-01.me-central-1.mgmaglev.xyz/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099/blocked-classifieds-me-central-001/".toByteArray(Charsets.UTF_8),
            "https://cmp.mint-01.mgmaglev.xyz/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099/blocked/xyz".toByteArray(Charsets.UTF_8),
            "https://trill.mygate.com/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099////".toByteArray(Charsets.UTF_8),
            "/digital/campaign/".toByteArray(Charsets.UTF_8) to "/blocked/campaign/".toByteArray(Charsets.UTF_8),
            "/metrics/capture/campaign".toByteArray(Charsets.UTF_8) to "/blocked/capture/campaign".toByteArray(Charsets.UTF_8),

            // Feed Notice & Marketing Platform Sinkhole
            "mobile/noticeListing".toByteArray(Charsets.UTF_8) to "mobile/blockedNotice".toByteArray(Charsets.UTF_8),

            // Spotlight Dynamic Widget Ads & Staging Metrics Sinkholes
            "/spotlight".toByteArray(Charsets.UTF_8) to "/blocklite".toByteArray(Charsets.UTF_8),
            "https://metrics.kappa.mgmaglev.xyz/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099/blocked/abcd/".toByteArray(Charsets.UTF_8),

            // Logical Plan & Tier Ad Banners
            "SOCIETY_FREE_PLAN".toByteArray(Charsets.UTF_8) to "SOCIETY_DISA_PLAN".toByteArray(Charsets.UTF_8),
            "shouldShowAdTierBanner".toByteArray(Charsets.UTF_8) to "shouldHideAdTierBanner".toByteArray(Charsets.UTF_8),
            "ad_tag_enabled".toByteArray(Charsets.UTF_8) to "ad_tag_disable".toByteArray(Charsets.UTF_8),

            // Feed Sponsored Notice Asset Neutralization
            "assets/images/svg/common/ic_notice_yellow.svg".toByteArray(Charsets.UTF_8) to "assets/images/svg/common/ic_notice_blockd.svg".toByteArray(Charsets.UTF_8),
        ).onEach { (target, replacement) ->
            require(target.size == replacement.size) {
                "Length mismatch for ${target.toString(Charsets.UTF_8)}: ${target.size} != ${replacement.size}"
            }
        }

        listOf("lib/arm64-v8a/libapp.so", "lib/armeabi-v7a/libapp.so").forEach { entry ->
            try {
                val file = resourceFile(entry)
                if (file.exists()) {
                    val bytes = file.readBytes()
                    var modified = false
                    val newBytes = bytes.clone()

                    for ((target, replacement) in replacements) {
                        for (i in 0..(newBytes.size - target.size)) {
                            var match = true
                            for (j in target.indices) {
                                if (newBytes[i + j] != target[j]) {
                                    match = false
                                    break
                                }
                            }
                            if (match) {
                                for (j in replacement.indices) {
                                    newBytes[i + j] = replacement[j]
                                }
                                modified = true
                            }
                        }
                    }

                    if (modified) {
                        file.writeBytes(newBytes)
                    }
                }
            } catch (_: Exception) {
            }
        }

        // ── 8. Neutralize Flutter home header VIP crown icon asset ────────────────────
        try {
            val emptySvg = """<svg width="0" height="0" viewBox="0 0 0 0" fill="none" xmlns="http://www.w3.org/2000/svg"/>""".toByteArray(Charsets.UTF_8)
            val premiumUserSvg = resourceFile("assets/flutter_assets/assets/images/svg/common/ic_premium_user.svg")
            if (premiumUserSvg.exists()) {
                premiumUserSvg.writeBytes(emptySvg)
            }
        } catch (_: Exception) {
        }

        // ── 9. Neutralize Plan Badge binding (removes VIP crown & ad-supported badge) ───
        Fingerprint(
            definingClass = "Lcom/mygate/user/utilities/KotlinUtils\$Companion;",
            name = "M",
            returnType = "V",
            parameters = listOf(
                "Lcom/mygate/user/databinding/LayoutPlanBadgeBinding;",
                "Z",
            ),
        ).method.addInstructions(
            0,
            """
                if-eqz p0, :cond_badge_end
                iget-object v0, p0, Lcom/mygate/user/databinding/LayoutPlanBadgeBinding;->a:Landroidx/constraintlayout/widget/ConstraintLayout;
                if-eqz v0, :cond_badge_end
                invoke-static {v0}, Lcom/mygate/user/common/extensions/ViewExtensionsKt;->j(Landroid/view/View;)V
                :cond_badge_end
                return-void
            """,
        )

        // ── 10. KotlinUtils.showUpgradePremiumDialog() -> no-op ──────────────────────
        Fingerprint(
            definingClass = "Lcom/mygate/user/utilities/KotlinUtils\$Companion;",
            returnType = "V",
            filters = listOf(
                methodCall(name = "show", returnType = "V", parameters = emptyList()),
            ),
            custom = { method, _ -> method.parameters.size == 1 },
        ).method.addInstructions(0, "return-void")

        // ── 11. UpgradePlanFragment plan-status gate ──────────────────────────────────
        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/ui/UpgradePlanFragment;",
            returnType = "V",
            filters = listOf(
                string("USER_PREMIUM_PLAN"),
                string("SOCIETY_PREMIUM_PLAN"),
            ),
        ).let { fingerprint ->
            val method = fingerprint.method
            fingerprint.instructionMatches.reversed().forEach { match ->
                val instructions = method.instructions
                var moveResultIndex = -1
                var moveResultRegister = -1
                for (i in match.index + 1 until instructions.size) {
                    val instruction = instructions[i]
                    if (instruction.opcode == Opcode.MOVE_RESULT) {
                        moveResultIndex = i
                        moveResultRegister = (instruction as OneRegisterInstruction).registerA
                        break
                    }
                }
                if (moveResultIndex >= 0) {
                    method.addInstructions(
                        moveResultIndex + 1,
                        "const/4 v$moveResultRegister, 0x1",
                    )
                }
            }
        }

        // ── 12. Core Gatekeeper KotlinUtils.isPremiumUser() -> true ───────────────────
        Fingerprint(
            definingClass = "Lcom/mygate/user/utilities/KotlinUtils\$Companion;",
            returnType = "Z",
            parameters = emptyList(),
            strings = listOf("USER_PREMIUM_PLAN", "SOCIETY_PREMIUM_PLAN"),
        ).method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        // ── 13. UserProfile plan resolvers ────────────────────────────────────────────
        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserProfile;",
            name = "getCombinedUserPlanStatus",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
        ).method.addInstructions(0, "const-string v0, \"SOCIETY_PREMIUM_PLAN\"\nreturn-object v0")

        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserProfile;",
            name = "getAdTierLabel",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
        ).method.addInstructions(0, "const-string v0, \"Premium\"\nreturn-object v0")

        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserProfile;",
            name = "getUserPlan",
            returnType = "Lcom/mygate/user/modules/flats/entity/SocietyPlan;",
            parameters = emptyList(),
        ).method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserProfile;->userPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                if-nez v0, :cond_has_user_plan
                new-instance v0, Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                invoke-direct {v0}, Lcom/mygate/user/modules/flats/entity/SocietyPlan;-><init>()V
                iput-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserProfile;->userPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                :cond_has_user_plan
                return-object v0
            """,
        )

        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserProfile;",
            name = "getSocietyHighestPlan",
            returnType = "Lcom/mygate/user/modules/flats/entity/SocietyPlan;",
            parameters = emptyList(),
        ).method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserProfile;->societyHighestPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                if-nez v0, :cond_has_soc_plan
                new-instance v0, Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                invoke-direct {v0}, Lcom/mygate/user/modules/flats/entity/SocietyPlan;-><init>()V
                iput-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserProfile;->societyHighestPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                :cond_has_soc_plan
                return-object v0
            """,
        )

        // ── 14. SocietyPlan getters ───────────────────────────────────────────────────
        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/flats/entity/SocietyPlan;",
            name = "getCode",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
        ).method.addInstructions(0, "const-string v0, \"SOCIETY_PREMIUM_PLAN\"\nreturn-object v0")

        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/flats/entity/SocietyPlan;",
            name = "getName",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
        ).method.addInstructions(0, "const-string v0, \"Premium Plan\"\nreturn-object v0")

        // ── 15. Flat.getProductPackage() & getSocietyPlan() ───────────────────────────
        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/flats/entity/Flat;",
            name = "getProductPackage",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
        ).method.addInstructions(0, "const-string v0, \"PREMIUM\"\nreturn-object v0")

        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/flats/entity/Flat;",
            name = "getSocietyPlan",
            returnType = "Lcom/mygate/user/modules/flats/entity/SocietyPlan;",
            parameters = emptyList(),
        ).method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/mygate/user/modules/flats/entity/Flat;->societyPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                if-nez v0, :cond_has_flat_soc_plan
                new-instance v0, Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                invoke-direct {v0}, Lcom/mygate/user/modules/flats/entity/SocietyPlan;-><init>()V
                iput-object v0, p0, Lcom/mygate/user/modules/flats/entity/Flat;->societyPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                :cond_has_flat_soc_plan
                return-object v0
            """,
        )

        // ── 16. UserInfoPojoTemp getters ──────────────────────────────────────────────
        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;",
            name = "getAdTierLabel",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
        ).method.addInstructions(0, "const-string v0, \"Premium\"\nreturn-object v0")

        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;",
            name = "getProductPackage",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
        ).method.addInstructions(0, "const-string v0, \"PREMIUM\"\nreturn-object v0")

        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;",
            name = "getSocietyPlan",
            returnType = "Lcom/mygate/user/modules/flats/entity/SocietyPlan;",
            parameters = emptyList(),
        ).method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;->societyPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                if-nez v0, :cond_has_temp_soc_plan
                new-instance v0, Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                invoke-direct {v0}, Lcom/mygate/user/modules/flats/entity/SocietyPlan;-><init>()V
                iput-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;->societyPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                :cond_has_temp_soc_plan
                return-object v0
            """,
        )

        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;",
            name = "getUserPlan",
            returnType = "Lcom/mygate/user/modules/flats/entity/SocietyPlan;",
            parameters = emptyList(),
        ).method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;->userPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                if-nez v0, :cond_has_temp_user_plan
                new-instance v0, Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                invoke-direct {v0}, Lcom/mygate/user/modules/flats/entity/SocietyPlan;-><init>()V
                iput-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;->userPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                :cond_has_temp_user_plan
                return-object v0
            """,
        )

        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;",
            name = "getSocietyHighestPlan",
            returnType = "Lcom/mygate/user/modules/flats/entity/SocietyPlan;",
            parameters = emptyList(),
        ).method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;->societyHighestPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                if-nez v0, :cond_has_temp_high_plan
                new-instance v0, Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                invoke-direct {v0}, Lcom/mygate/user/modules/flats/entity/SocietyPlan;-><init>()V
                iput-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserInfoPojoTemp;->societyHighestPlan:Lcom/mygate/user/modules/flats/entity/SocietyPlan;
                :cond_has_temp_high_plan
                return-object v0
            """,
        )

        // ── 17. UserProfile.getPremiumFeatureList() — ensure non-null ─────────────────
        Fingerprint(
            definingClass = "Lcom/mygate/user/modules/userprofile/entity/UserProfile;",
            name = "getPremiumFeatureList",
            returnType = "Lcom/mygate/user/modules/userprofile/entity/PremiumFeatureCategory;",
            parameters = emptyList(),
        ).method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserProfile;->premiumFeatureCategory:Lcom/mygate/user/modules/userprofile/entity/PremiumFeatureCategory;
                if-nez v0, :cond_0
                new-instance v0, Lcom/mygate/user/modules/userprofile/entity/PremiumFeatureCategory;
                invoke-direct {v0}, Lcom/mygate/user/modules/userprofile/entity/PremiumFeatureCategory;-><init>()V
                iput-object v0, p0, Lcom/mygate/user/modules/userprofile/entity/UserProfile;->premiumFeatureCategory:Lcom/mygate/user/modules/userprofile/entity/PremiumFeatureCategory;
                :cond_0
                return-object v0
            """,
        )

        // ── 18. PremiumFeatureCategory getters — force all limits to 1 ────────────────
        val returnOne = "const/4 v0, 0x1\ninvoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;\nmove-result-object v0\nreturn-object v0"
        listOf("getFreqDelivery", "getSurpriseDelivery", "getFreqCab", "getFreqVisitingHelp", "getFreqGuest").forEach { name ->
            Fingerprint(
                definingClass = "Lcom/mygate/user/modules/userprofile/entity/PremiumFeatureCategory;",
                name = name,
                returnType = "Ljava/lang/Integer;",
                parameters = emptyList(),
            ).method.addInstructions(0, returnOne)
        }
    }
}
