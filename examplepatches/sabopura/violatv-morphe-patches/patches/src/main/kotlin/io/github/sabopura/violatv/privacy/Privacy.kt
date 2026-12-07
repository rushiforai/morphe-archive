package io.github.sabopura.violatv.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.Injection
import io.github.sabopura.violatv.hooks.Result
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.consentOptions
import io.github.sabopura.violatv.targets.fieldAfter
import io.github.sabopura.violatv.targets.makerOf
import io.github.sabopura.violatv.targets.userDataConsent
import io.github.sabopura.violatv.targets.branchPreference
import io.github.sabopura.violatv.targets.branchTrackingSwitch
import io.github.sabopura.violatv.targets.anrWatchdog
import io.github.sabopura.violatv.targets.comscoreForegroundCalls
import io.github.sabopura.violatv.targets.comscoreSetup
import io.github.sabopura.violatv.targets.comscoreStart
import io.github.sabopura.violatv.targets.crashlyticsCollection
import io.github.sabopura.violatv.targets.engageAvailability
import io.github.sabopura.violatv.targets.experimentPolling
import io.github.sabopura.violatv.targets.mutableMethod
import io.github.sabopura.violatv.targets.nielsenPing
import io.github.sabopura.violatv.targets.sprigEvent
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.listAdderOf
import io.github.sabopura.violatv.targets.onlyMethodReturning
import io.github.sabopura.violatv.targets.reactNativeRequest
import io.github.sabopura.violatv.targets.reactNativeShare
import io.github.sabopura.violatv.targets.recentSearches
import io.github.sabopura.violatv.targets.shareableLinks
import io.github.sabopura.violatv.targets.spadeEvent
import io.github.sabopura.violatv.targets.vodShareText
import org.w3c.dom.Element

private const val COOKIE_NOTICE = "Lio/github/sabopura/violatv/privacy/CookieNotice;"
private const val RECENT_SEARCHES = "Lio/github/sabopura/violatv/privacy/RecentSearches;"
private const val CLEAN_LINKS = "Lio/github/sabopura/violatv/privacy/CleanLinks;"
private const val USAGE_REPORTS = "Lio/github/sabopura/violatv/privacy/UsageReports;"
private const val LINK_TRACKING = "Lio/github/sabopura/violatv/privacy/LinkTracking;"
private const val CRASH_REPORTS = "Lio/github/sabopura/violatv/privacy/CrashReports;"
private const val ANR_WATCHDOG = "Lio/github/sabopura/violatv/privacy/AnrWatchdog;"
private const val COMSCORE = "Lio/github/sabopura/violatv/privacy/Comscore;"
private const val EXPERIMENT_REFRESH = "Lio/github/sabopura/violatv/privacy/ExperimentRefresh;"
private const val ENGAGE = "Lio/github/sabopura/violatv/privacy/Engage;"
private const val SURVEYS = "Lio/github/sabopura/violatv/privacy/Surveys;"
private const val NIELSEN = "Lio/github/sabopura/violatv/privacy/Nielsen;"
private const val READ_STRING = "Lcom/facebook/react/bridge/ReadableMap;->getString(Ljava/lang/String;)Ljava/lang/String;"
private const val PUT_TEXT = "Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;"

/** Google Play services' permission to read the advertising ID (needed from Android 13). */
private const val AD_ID = "com.google.android.gms.permission.AD_ID"

/**
 * A permission no app declares, so Android never grants it. The request keeps its place in the
 * manifest (gate G9 matches elements by their place), but asks for nothing.
 */
private const val NOTHING = "io.github.sabopura.violatv.permission.NONE"

/** The manifest part of the Privacy patch (C2). */
internal val privacyManifestPatch = resourcePatch {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val requests = manifest.getElementsByTagName("uses-permission")
            val adId = (0 until requests.length).map { requests.item(it) as Element }.filter { it.getAttribute("android:name") == AD_ID }
            if (adId.size != 1) {
                Ledger.skip(Registry.adId.id, "the manifest requests $AD_ID ${adId.size} times")
                return@use
            }
            adId.single().setAttribute("android:name", NOTHING)
            Ledger.record(Injection(Registry.adId.id, "Manifest", "uses-permission@android:name: $AD_ID -> $NOTHING"))
        }
    }
}

@Suppress("unused")
val privacyPatch = bytecodePatch(name = Group.PRIVACY.patchName, description = Group.PRIVACY.description) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch, privacyManifestPatch)

    execute {
        applyFeature(Registry.recentSearches) {
            // The store's read of the list; the store hands out its SharedPreferences from one method.
            val read = find(recentSearches)
            bridge(Ext(RECENT_SEARCHES, "preferences"),
                onlyMethodReturning(read.originalMethod.definingClass, "Landroid/content/SharedPreferences;").descriptor())
            hook(read.method, Hook.ReplaceReturn(Ext(RECENT_SEARCHES, "read"), listOf(Arg.This, Arg.Value)))
            // The repository reads the list once, keeps it in memory, and saves it on every add.
            hook(listAdderOf(read.originalMethod), Hook.SkipIf(Ext(RECENT_SEARCHES, "dontKeep"), listOf(), Result.Void))
        }
        applyFeature(Registry.cleanLinks) {
            for (link in shareableLinks) hook(find(link).method, Hook.ReplaceReturn(Ext(CLEAN_LINKS, "link")))
            hook(find(vodShareText).method, Hook.ReplaceReturn(Ext(CLEAN_LINKS, "text")))
            hook(find(reactNativeShare).method, Hook.ReplaceCalls(PUT_TEXT, Ext(CLEAN_LINKS, "putExtra")))
        }
        applyFeature(Registry.usageReports) {
            // The dispatcher's callback type has one abstract success completion taking one object.
            val dispatch = find(spadeEvent).method
            val callback = dispatch.parameterTypes[2].toString()
            val success = classDefBy(callback).methods.singleOrNull {
                AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
            } ?: throw PatchException("Spade's callback has no single success completion")
            bridge(Ext(USAGE_REPORTS, "sent"), "$callback->${success.name}(Ljava/lang/Object;)V")
            hook(dispatch, Hook.SkipIf(Ext(USAGE_REPORTS, "drop"), listOf(Arg.Param(0), Arg.Param(2)), Result.Void))
            // React Native's fetch reads the request's body from the JavaScript side's map; a Spade batch
            // (sendSpadeEvents) is read there and leaves with only minute-watched. The fetch's URL is
            // A4's: each feature replaces a different call.
            bridge(Ext(USAGE_REPORTS, "readString"), READ_STRING)
            hook(find(reactNativeRequest).method, Hook.ReplaceCalls(READ_STRING, Ext(USAGE_REPORTS, "body")))
        }
        applyFeature(Registry.linkTracking) {
            // Branch's own tracking-off mode: read as on, and kept on.
            hook(find(branchPreference).method, Hook.ReplaceReturn(Ext(LINK_TRACKING, "preference"), listOf(Arg.Param(0), Arg.Value)))
            hook(find(branchTrackingSwitch).method, Hook.SkipIf(Ext(LINK_TRACKING, "keepOff"), listOf(Arg.Param(1)), Result.Void))
        }
        applyFeature(Registry.crashReports) {
            hook(find(crashlyticsCollection).method, Hook.ReplaceReturn(Ext(CRASH_REPORTS, "collect")))
        }
        applyFeature(Registry.anrWatchdog) {
            // The thread still starts with the app, and ends at once.
            hook(find(anrWatchdog).method, Hook.SkipIf(Ext(ANR_WATCHDOG, "stop"), listOf(), Result.Void))
        }
        applyFeature(Registry.comscore) {
            // Skipped, the start leaves Twitch's "started" mark unset, so each later consent change asks again.
            hook(find(comscoreStart).method, Hook.SkipIf(Ext(COMSCORE, "stop"), listOf(), Result.Void))
            // The player tells Comscore when it goes to the background and comes back, started or not. Skipped, the
            // set-up (run by each of Comscore's classes and calls) leaves its library unloaded, and those two calls
            // end before they reach the missing native code.
            hook(find(comscoreSetup).method, Hook.SkipIf(Ext(COMSCORE, "stop"), listOf(), Result.Void))
            for (call in comscoreForegroundCalls) hook(find(call).method, Hook.SkipIf(Ext(COMSCORE, "stop"), listOf(), Result.Void))
        }
        applyFeature(Registry.experimentRefresh) {
            hook(find(experimentPolling).method, Hook.SkipIf(Ext(EXPERIMENT_REFRESH, "stop"), listOf(), Result.Void))
        }
        applyFeature(Registry.engage) {
            val found = engageAvailability()
            val available = found.singleOrNull() ?: throw PatchException("Engage's scheduler has ${found.size} suspending checks")
            hook(mutableMethod(available), Hook.ReplaceReturn(Ext(ENGAGE, "available")))
        }
        applyFeature(Registry.surveys) {
            hook(find(sprigEvent).method, Hook.SkipIf(Ext(SURVEYS, "stop"), listOf(), Result.Void))
        }
        applyFeature(Registry.nielsen) {
            hook(find(nielsenPing).method, Hook.SkipIf(Ext(NIELSEN, "stop"), listOf(), Result.Void))
        }

        applyFeature(Registry.cookieNotice) {
            // The consent model is made in one place, from its options and three sets of choices; both are
            // remade with the notice off, every other field read back by its toString label.
            val consent = find(userDataConsent)
            val options = find(consentOptions)
            val consentType = consent.method.definingClass
            val optionsType = options.method.definingClass
            val consentFields = listOf("UserDataConsent(consentOptions=", ", userVendorConsent=", ", gdprUserPreferences=", ", dmaUserPreferences=")
                .map(consent::fieldAfter)
            val optionFields = listOf("ConsentOptions(isDeniedUnderage=", ", privacyLawName=", ", shouldShowNotification=",
                ", shouldShowSettingsPage=", ", shouldShowDismissButton=", ", shouldSkipDmaBanner=").map(options::fieldAfter)
            listOf("optionsOf", "vendors", "gdpr", "dma").zip(consentFields).forEach { (stub, field) -> bridge(Ext(COOKIE_NOTICE, stub), field) }
            listOf("underage", "law", "notice", "settingsPage", "dismissButton", "skipDma").zip(optionFields).forEach { (stub, field) ->
                bridge(Ext(COOKIE_NOTICE, stub), field)
            }
            bridge(Ext(COOKIE_NOTICE, "options"), "$optionsType-><init>(${optionFields.joinToString("") { it.substringAfter(":") }})V")
            bridge(Ext(COOKIE_NOTICE, "model"), "$consentType-><init>(${consentFields.joinToString("") { it.substringAfter(":") }})V")
            hook(makerOf(consentType), Hook.ReplaceReturn(Ext(COOKIE_NOTICE, "consent")))
        }
    }
}
