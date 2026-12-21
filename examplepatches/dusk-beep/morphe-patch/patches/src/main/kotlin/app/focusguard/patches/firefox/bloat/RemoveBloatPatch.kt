package app.focusguard.patches.firefox.bloat

import app.focusguard.patches.shared.Constants.FIREFOX_COMPATIBILITY
import app.focusguard.patches.shared.check8BitRegister
import app.focusguard.patches.shared.parameterVRegisters
import app.focusguard.patches.shared.planEntryScratch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

/** The URL format string of the Nimbus message worker's success result, derived at patch time. */
private const val WORK_RESULT_PACKAGE = "Landroidx/work/"

/** HTTP 200 OK, the status Glean drops a ping as delivered for. */
private const val HTTP_OK = 0xc8

/** The telemetry, daily usage, marketing and studies toggles read by Fenix as off. */
private val TELEMETRY_SETTING_GETTERS =
    listOf(
        "isTelemetryEnabled",
        "isDailyUsagePingEnabled",
        "isMarketingTelemetryEnabled",
        "isExperimentationEnabled",
    )

/** The sponsored-content toggles read by Fenix as off. */
private val SPONSORED_SETTING_GETTERS =
    listOf(
        "getShowContileFeature",
        "getShowPocketSponsoredStories",
        "getShowSponsoredSuggestions",
    )

/** The Adjust statics Fenix calls; every one returns at once. */
private val ADJUST_STATICS =
    listOf(
        "initSdk" to listOf("Lcom/adjust/sdk/AdjustConfig;"),
        "enable" to emptyList(),
        "trackEvent" to listOf("Lcom/adjust/sdk/AdjustEvent;"),
        "trackThirdPartySharing" to listOf("Lcom/adjust/sdk/AdjustThirdPartySharing;"),
        "gdprForgetMe" to listOf("Landroid/content/Context;"),
    )

private val logger = Logger.getLogger("app.focusguard")

/**
 * Removes the background bloat Firefox for Android runs alongside browsing.
 *
 * Firefox keeps several services alive that most users never asked for, and each of them holds
 * memory, threads and network buffers of its own: the Glean telemetry pipeline with its ping
 * queue, upload workers and retry state; the Adjust marketing SDK; the crash reporters that
 * buffer minidumps and caught exceptions for upload; the Contile and Pocket fetchers that
 * download sponsored tiles and stories; and the WorkManager worker that periodically wakes up to
 * fetch Nimbus experiments and post promotional messages. This patch stops all of them.
 *
 * Every component is resolved and verified before anything is modified, and the patch never
 * guesses: when a component changed in a way the patch cannot verify, that component is skipped
 * with a warning naming exactly what was not found, and the rest of the patch is unaffected.
 *
 * Two kinds of components exist:
 *
 * - Enforced ones, anchored on code that survives R8 renaming: the Glean uploaders (the glean SDK
 *   keeps its names in every build), the Adjust statics (same), and the Socorro crash-report
 *   funnel, matched through the exact submission URL string only that upload path contains. These
 *   work on every Firefox version, including 162 with its R8-obfuscated mozilla-components, and a
 *   changed shape fails the patch loudly instead of letting uploads continue.
 * - Fenix-side ones, matched by the class and method names of un-obfuscated builds: the settings
 *   toggles, the crash services' report overloads, the Nimbus message worker and the sponsored
 *   top-sites fetcher. Firefox 162 renames these classes with R8, so on obfuscated builds these
 *   components are skipped with a warning. The enforced components are unaffected, exactly like
 *   the cosmetic part of the DNS filter patch.
 *
 * All register numbers are derived at patch time from the matched methods. Where a component
 * needs scratch registers, they are planned through [planEntryScratch], which never guesses
 * register widths and fails loudly when it cannot plan.
 */
@Suppress("unused")
val removeBloatPatch =
    patch(
        name = "Remove bloat",
        description =
            "Disables telemetry and crash-report uploads, sponsored-content fetching and the " +
                "Nimbus message worker, so their background services stop holding memory and " +
                "waking up.",
        default = false,
    ) {
      compatibleWith(FIREFOX_COMPATIBILITY)

      execute {
        val plans = mutableListOf<Injection>()
        val failures = mutableListOf<String>()
        val warnings = mutableListOf<String>()

        // Resolve and verify every component before anything is modified.
        hookGleanUploaders(plans, failures, warnings)

        disableAdjustStatics(plans, failures, warnings)

        stopSocorroUploads(plans, failures)

        forceSettingsOff(plans, warnings)

        stopCrashServiceUploads(plans, warnings)

        stopSentryInitialization(plans, warnings)

        stopMessageWorker(plans, warnings)

        stopSponsoredTopSites(plans, warnings)

        forcePocketHelperOff(plans, warnings)

        if (failures.isNotEmpty()) {
          throw PatchException(
              "Firefox does not match the layout Focus Guard expects, or matches it ambiguously. " +
                  "Nothing was patched. Please report this with your exact Firefox version: " +
                  failures.joinToString("; "),
          )
        }

        if (warnings.isNotEmpty()) {
          logger.warning(
              "Some bloat components were skipped; the remaining ones are unaffected: " +
                  warnings.joinToString("; "),
          )
        }

        // Everything verified: apply the planned injections.
        plans.forEach { it.apply() }
      }
    }

/** A single verified injection, applied after all components have been resolved. */
private class Injection(
    val method: MutableMethod,
    val label: String,
    private val requestedRegisters: Int,
    private val fourBitOnly: Boolean,
    private val build: (registers: List<Int>) -> String,
) {
  /**
   * Inserts the code at the entry of [method].
   *
   * @throws PatchException If scratch registers were requested but cannot be planned. This happens
   *   after other injections may already be applied, but a failure still aborts the whole patch,
   *   so no half patched Firefox is ever emitted.
   */
  fun apply() {
    if (requestedRegisters == 0) {
      method.addInstructionsAtControlFlowLabel(0, build(emptyList()))
      return
    }

    val scratch = planEntryScratch(method, requestedRegisters, fourBitOnly, method.parameterVRegisters())

    scratch.method.addInstructionsAtControlFlowLabel(scratch.insertIndex, build(scratch.registers))
  }
}

/**
 * Makes every Glean ping uploader answer HTTP 200 without touching the network.
 *
 * The uploader is Glean's only way out, and some pings (deletion-request, usage-reporting,
 * onboarding opt-out) are sent whatever the telemetry toggle says. A 200 makes Glean drop the
 * ping as delivered, so nothing queues up and retries. Every implementer of `PingUploader` whose
 * `upload` builds an `UploadResult$HttpStatus` is hooked; implementers that only delegate, like
 * `BaseUploader`, are left alone. The `HttpStatus(I)` constructor is copied from the method's own
 * code instead of being pinned.
 *
 * Glean keeps its names in every Firefox build (its consumer rules survive R8), so this works on
 * obfuscated builds too: in Firefox 162 the AC `ConceptFetchHttpUploader` is renamed but still
 * found through the kept interface it implements.
 */
private fun hookGleanUploaders(
    plans: MutableList<Injection>,
    failures: MutableList<String>,
    warnings: MutableList<String>,
) {
  if (classDefByOrNull(PING_UPLOADER) == null) {
    warnings += "the Glean PingUploader interface is absent, so there is nothing to disable"
    return
  }

  val implementers = mutableListOf<String>()

  classDefForEach { if (PING_UPLOADER in it.interfaces) implementers += it.type }

  var hooked = 0

  for (type in implementers) {
    val upload =
        mutableClassDefBy(type).methods.firstOrNull {
          it.name == "upload" &&
              it.parameterTypes.map(CharSequence::toString) == listOf(CAPABLE_PING_UPLOAD_REQUEST) &&
              it.implementation != null
        }

    if (upload == null) {
      // Not a failure: an implementer that does not upload (an abstract helper) needs no hook.
      continue
    }

    // Only the uploaders that report a status themselves are hooked; the delegating
    // BaseUploader keeps working and forwards to the hooked ones.
    if (!buildsHttpStatus(upload)) continue

    val constructor = httpStatusConstructorOf(upload)

    if (constructor == null) {
      failures += "$type->upload builds an HttpStatus but has no HttpStatus(I) constructor to copy"
      continue
    }

    plans +=
        Injection(
            method = upload,
            label = "$type->upload answers 200",
            requestedRegisters = 2,
            fourBitOnly = true,
        ) { registers ->
          val result = registers[0]
          val status = registers[1]

          """
          new-instance v$result, $UPLOAD_RESULT_HTTP_STATUS
          const/16 v$status, $HTTP_OK
          invoke-direct {v$result, v$status}, $constructor
          return-object v$result
          """
        }

    hooked++
  }

  if (hooked == 0) {
    failures += "no PingUploader that reports an HTTP status was found, so ping uploads would continue"
  }
}

/** Whether [method] constructs [UPLOAD_RESULT_HTTP_STATUS] in its own code. */
private fun buildsHttpStatus(method: MutableMethod): Boolean =
    instructionsOf(method).any {
      it.opcode == Opcode.NEW_INSTANCE && typeReferenceOf(it) == UPLOAD_RESULT_HTTP_STATUS
    }

/** The smali reference of the `HttpStatus(I)` constructor [method] constructs, or null. */
private fun httpStatusConstructorOf(method: MutableMethod): String? {
  instructionsOf(method).forEach { instruction ->
    if (instruction.opcode != Opcode.INVOKE_DIRECT) return@forEach

    val reference = methodReferenceOf(instruction) ?: return@forEach

    if (reference.definingClass == UPLOAD_RESULT_HTTP_STATUS &&
        reference.name == "<init>" &&
        reference.parameterTypes.map(CharSequence::toString) == listOf("I")) {
      return "${reference.definingClass}->${reference.name}(${reference.parameterTypes.joinToString("")})${reference.returnType}"
    }
  }

  return null
}

/**
 * Makes the Adjust statics Fenix calls return at once, so the marketing SDK never starts, tracks
 * or shares anything.
 *
 * The marketing toggle in [forceSettingsOff] already keeps `AdjustMetricsService` from calling
 * these; this is the backstop that also covers other callers.
 */
private fun disableAdjustStatics(
    plans: MutableList<Injection>,
    failures: MutableList<String>,
    warnings: MutableList<String>,
) {
  if (classDefByOrNull(ADJUST) == null) {
    warnings += "the Adjust SDK is absent, so there is nothing to disable"
    return
  }

  val adjust = mutableClassDefBy(ADJUST)

  for ((name, parameters) in ADJUST_STATICS) {
    val matches =
        adjust.methods.filter {
          it.name == name &&
              it.parameterTypes.map(CharSequence::toString) == parameters &&
              it.implementation != null
        }

    val static = matches.singleOrNull()

    if (static == null) {
      failures += "expected one concrete Adjust->$name(${parameters.joinToString()}), found ${matches.size}"
      continue
    }

    if (static.returnType != "V") {
      failures += "Adjust->$name returns ${static.returnType}, expected void"
      continue
    }

    plans +=
        Injection(
            method = static,
            label = "Adjust.$name returns at once",
            requestedRegisters = 0,
            fourBitOnly = false,
        ) {
          "return-void"
        }
  }
}

/**
 * Stops Socorro crash-report uploads on every Firefox version.
 *
 * The single funnel that submits crash reports to crash-reports.mozilla.com is made to return
 * null at once. In un-obfuscated builds this is `MozillaSocorroService.sendReport`, and in
 * Firefox 162's renamed build it is the same method under its obfuscated name; the fingerprint
 * finds it either way through the exact submission URL only that code contains. A caught
 * exception still shows the local "Firefox crashed" dialog; nothing is uploaded.
 */
private fun stopSocorroUploads(plans: MutableList<Injection>, failures: MutableList<String>) {
  val matches = SocorroUploadFingerprint.matchAllOrNull()

  when {
    matches.isNullOrEmpty() ->
        failures += "Firefox has no method that submits crash reports to crash-reports.mozilla.com"
    matches.size > 1 ->
        failures +=
            "ambiguous: ${matches.size} methods submit to crash-reports.mozilla.com " +
                "(${matches.joinToString { it.method.smaliReferenceOf() }})"
    else -> {
      val funnel = matches.first().method

      when {
        funnel.returnType == "V" ->
            plans +=
                Injection(
                    method = funnel,
                    label = "the Socorro upload funnel returns at once",
                    requestedRegisters = 0,
                    fourBitOnly = false,
                ) {
                  "return-void"
                }
        funnel.returnType.startsWith("L") ->
            plans +=
                Injection(
                    method = funnel,
                    label = "the Socorro upload funnel returns null at once",
                    requestedRegisters = 1,
                    fourBitOnly = true,
                ) { registers ->
                  val result = registers[0]

                  """
                  const/4 v$result, 0x0
                  return-object v$result
                  """
                }
        else -> failures += "the Socorro upload funnel returns ${funnel.returnType}, which the patch does not understand"
      }
    }
  }
}

/**
 * Makes the telemetry, daily-usage, marketing, studies and sponsored-content toggles read as off.
 *
 * These getters gate the Fenix side of the bloat: Glean's upload switch, the Adjust start, the
 * Nimbus studies toggle and the Contile, Pocket and sponsored-suggestions fetchers. Glean itself
 * is additionally stopped at the uploader by [hookGleanUploaders], so this only needs to hold for
 * the Fenix code that reads the toggles.
 *
 * `Settings` is a Fenix class renamed by R8 from Firefox 162 on; on such builds this component
 * is skipped with a warning and the enforced components are unaffected.
 */
private fun forceSettingsOff(plans: MutableList<Injection>, warnings: MutableList<String>) {
  val settingsClass = classDefByOrNull(FENIX_SETTINGS)

  if (settingsClass == null) {
    warnings += "the Fenix Settings class was not found (renamed by R8?), so its toggles are left as-is"
    return
  }

  val settings = mutableClassDefBy(FENIX_SETTINGS)

  for (name in TELEMETRY_SETTING_GETTERS + SPONSORED_SETTING_GETTERS) {
    val getter =
        settings.methods.singleOrNull {
          it.name == name && it.parameterTypes.isEmpty() && it.implementation != null
        }

    if (getter == null || getter.returnType != "Z") {
      warnings += "Settings has no $name()Z getter, so that toggle is left as-is"
      continue
    }

    plans +=
        Injection(
            method = getter,
            label = "Settings.$name returns false",
            requestedRegisters = 1,
            fourBitOnly = true,
        ) { registers ->
          val result = registers[0]

          """
          const/4 v$result, 0x0
          return v$result
          """
        }
  }
}

/**
 * Makes every crash service return at once instead of uploading.
 *
 * Every concrete `report` overload of every `CrashReporterService` implementer answers
 * immediately: the void one (caught exceptions) with return-void, the object-returning ones
 * (native and uncaught crashes) with null. `CrashReporter.onCrash` is untouched, so the local
 * "Firefox crashed" screen still shows.
 *
 * On builds that rename the crash classes (Firefox 162 on) this component is skipped with a
 * warning; the Socorro funnel is still stopped by [stopSocorroUploads] on every build.
 */
private fun stopCrashServiceUploads(plans: MutableList<Injection>, warnings: MutableList<String>) {
  if (classDefByOrNull(CRASH_REPORTER_SERVICE) == null) {
    warnings += "the CrashReporterService interface was not found (renamed by R8?), so crash services are left as-is"
    return
  }

  val services = mutableListOf<String>()

  classDefForEach { if (CRASH_REPORTER_SERVICE in it.interfaces) services += it.type }

  for (type in services) {
    val reports =
        mutableClassDefBy(type).methods.filter { it.name == "report" && it.implementation != null }

    if (reports.size < 2) {
      warnings += "$type has ${reports.size} concrete report overloads, expected the crash and exception ones"
      continue
    }

    for (report in reports) {
      when {
        report.returnType == "V" ->
            plans +=
                Injection(
                    method = report,
                    label = "$type->report returns at once",
                    requestedRegisters = 0,
                    fourBitOnly = false,
                ) {
                  "return-void"
                }
        report.returnType.startsWith("L") ->
            plans +=
                Injection(
                    method = report,
                    label = "$type->report returns null at once",
                    requestedRegisters = 1,
                    fourBitOnly = true,
                ) { registers ->
                  val result = registers[0]

                  """
                  const/4 v$result, 0x0
                  return-object v$result
                  """
                }
        else ->
            warnings += "$type->report returns ${report.returnType}, which the patch does not understand"
      }
    }
  }
}

/**
 * Makes `SentryService.initIfNeeded` return at once, so Sentry never initializes when the build
 * still ships it. Its in-memory event queue and send worker never start.
 *
 * This is independent of the crash services: on a build that renames the crash interface but
 * keeps the Sentry class, the reports above are skipped while this still applies.
 */
private fun stopSentryInitialization(plans: MutableList<Injection>, warnings: MutableList<String>) {
  if (classDefByOrNull(SENTRY_SERVICE) == null) {
    warnings += "the SentryService class was not found (renamed by R8?), so Sentry is left to initialize"
    return
  }

  val initIfNeeded =
      mutableClassDefBy(SENTRY_SERVICE).methods.singleOrNull {
        it.name == "initIfNeeded" && it.parameterTypes.isEmpty() && it.implementation != null
      }

  if (initIfNeeded == null || initIfNeeded.returnType != "V") {
    warnings += "SentryService has no initIfNeeded()V, so Sentry is left to initialize"
    return
  }

  plans +=
      Injection(
          method = initIfNeeded,
          label = "SentryService.initIfNeeded returns at once",
          requestedRegisters = 0,
          fourBitOnly = false,
      ) {
        "return-void"
      }
}

/**
 * Makes the Nimbus message worker succeed without doing anything.
 *
 * `MessageNotificationWorker` is what WorkManager periodically wakes up to fetch Nimbus
 * experiments and post promotional messages. Its `doWork` returns the `Success` result its own
 * code constructs, derived at patch time from the stock method, so the worker stops waking up,
 * fetching and notifying, and WorkManager sees a clean success.
 */
private fun stopMessageWorker(plans: MutableList<Injection>, warnings: MutableList<String>) {
  if (classDefByOrNull(MESSAGE_NOTIFICATION_WORKER) == null) {
    warnings += "the Nimbus message worker was not found (renamed by R8?), so it is left as-is"
    return
  }

  val worker = mutableClassDefBy(MESSAGE_NOTIFICATION_WORKER)

  val doWork =
      worker.methods.filter { it.name == "doWork" && it.implementation != null }.singleOrNull()

  if (doWork == null) {
    warnings += "MessageNotificationWorker has no single concrete doWork, so it is left as-is"
    return
  }

  // The success result type is derived from the stock code: the one androidx.work type it
  // constructs. Anything else is a shape the patch does not understand.
  val successType =
      instructionsOf(doWork)
          .mapNotNull { if (it.opcode == Opcode.NEW_INSTANCE) typeReferenceOf(it) else null }
          .filter { it.startsWith(WORK_RESULT_PACKAGE) }
          .distinct()
          .singleOrNull()

  if (successType == null) {
    warnings += "MessageNotificationWorker.doWork constructs no single androidx.work result, so it is left as-is"
    return
  }

  val constructor =
      instructionsOf(doWork).firstNotNullOfOrNull { instruction ->
        if (instruction.opcode != Opcode.INVOKE_DIRECT) return@firstNotNullOfOrNull null

        val reference = methodReferenceOf(instruction) ?: return@firstNotNullOfOrNull null

        if (reference.definingClass == successType && reference.name == "<init>") {
          "${reference.definingClass}->${reference.name}(${reference.parameterTypes.joinToString("")})${reference.returnType}"
        } else {
          null
        }
      }

  if (constructor == null) {
    warnings += "MessageNotificationWorker.doWork constructs $successType without a constructor to copy"
    return
  }

  plans +=
      Injection(
          method = doWork,
          label = "MessageNotificationWorker.doWork returns Success at once",
          requestedRegisters = 1,
          fourBitOnly = true,
      ) { registers ->
        val result = registers[0]

        """
        new-instance v$result, $successType
        invoke-direct {v$result}, $constructor
        return-object v$result
        """
      }
}

/**
 * Makes the sponsored top-sites fetcher return an empty list.
 *
 * `MacTopSitesProvider` fetches sponsored tiles from Mozilla's ad service for the home screen.
 * Every concrete `getTopSites` overload returns `Collections.emptyList()`, so no request is made
 * and no tile is cached. On obfuscated builds the class is renamed and this component is skipped
 * with a warning.
 */
private fun stopSponsoredTopSites(
    plans: MutableList<Injection>,
    warnings: MutableList<String>,
) {
  if (classDefByOrNull(MAC_TOP_SITES_PROVIDER) == null) {
    warnings += "the sponsored top-sites provider was not found (renamed by R8?), so it is left as-is"
    return
  }

  val provider = mutableClassDefBy(MAC_TOP_SITES_PROVIDER)

  val overloads = provider.methods.filter { it.name == "getTopSites" && it.implementation != null }

  if (overloads.isEmpty()) {
    warnings += "MacTopSitesProvider has no concrete getTopSites, so it is left as-is"
    return
  }

  for (getTopSites in overloads) {
    when {
      getTopSites.returnType.startsWith("L") ->
          plans +=
              Injection(
                  method = getTopSites,
                  label = "MacTopSitesProvider.getTopSites returns an empty list",
                  requestedRegisters = 1,
                  fourBitOnly = false,
              ) { registers ->
                val result = registers[0]

                check8BitRegister(result, "move-result-object of the empty top-sites list")

                """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v$result
                return-object v$result
                """
              }
      getTopSites.returnType == "V" ->
          plans +=
              Injection(
                  method = getTopSites,
                  label = "MacTopSitesProvider.getTopSites returns at once",
                  requestedRegisters = 0,
                  fourBitOnly = false,
              ) {
                "return-void"
              }
      else ->
          warnings += "MacTopSitesProvider.getTopSites returns ${getTopSites.returnType}, which the patch does not understand"
    }
  }
}

/**
 * Makes the Pocket sponsored-stories feature check report off.
 *
 * `isPocketSponsoredStoriesFeatureEnabled` is the feature flag the home screen consults besides
 * the settings toggle. It returns false at once. On obfuscated builds the class is renamed and
 * this component is skipped with a warning.
 */
private fun forcePocketHelperOff(plans: MutableList<Injection>, warnings: MutableList<String>) {
  if (classDefByOrNull(POCKET_STORIES_HELPER) == null) {
    warnings += "the Pocket stories helper was not found (renamed by R8?), so it is left as-is"
    return
  }

  val helper = mutableClassDefBy(POCKET_STORIES_HELPER)

  val featureCheck =
      helper.methods.singleOrNull {
        it.name == "isPocketSponsoredStoriesFeatureEnabled" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
            it.implementation != null
      }

  if (featureCheck == null || featureCheck.returnType != "Z") {
    warnings += "the Pocket stories helper has no isPocketSponsoredStoriesFeatureEnabled(Context)Z, so it is left as-is"
    return
  }

  plans +=
      Injection(
          method = featureCheck,
          label = "isPocketSponsoredStoriesFeatureEnabled returns false",
          requestedRegisters = 1,
          fourBitOnly = true,
      ) { registers ->
        val result = registers[0]

        """
        const/4 v$result, 0x0
        return v$result
        """
      }
}

/** The instructions of [method], which the caller has verified to have an implementation. */
private fun instructionsOf(method: MutableMethod) = method.implementation!!.instructions

/** The type a `new-instance` instruction references, or null. */
private fun typeReferenceOf(instruction: Instruction): String? =
    ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type

/** The method an invoke instruction references, or null. */
private fun methodReferenceOf(instruction: Instruction): MethodReference? =
    (instruction as? ReferenceInstruction)?.reference as? MethodReference

/** The smali method reference of a matched method, for error messages. */
private fun MutableMethod.smaliReferenceOf(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
