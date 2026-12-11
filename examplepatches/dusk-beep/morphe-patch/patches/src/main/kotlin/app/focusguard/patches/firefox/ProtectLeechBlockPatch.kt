package app.focusguard.patches.firefox

import app.focusguard.patches.shared.Constants.FIREFOX_COMPATIBILITY
import app.focusguard.patches.shared.check8BitRegister
import app.focusguard.patches.shared.constIntInstruction
import app.focusguard.patches.shared.invokeStaticRangeInstruction
import app.focusguard.patches.shared.matchEachOrThrow
import app.focusguard.patches.shared.parameterVRegister
import app.focusguard.patches.shared.parameterVRegisters
import app.focusguard.patches.shared.planEntryScratch
import app.focusguard.patches.shared.smaliReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

/** The add-on ID of LeechBlock NG, the extension this patch protects. */
private const val LEECHBLOCK_NG_ID = "leechblockng@proginosko.com"

/** The message of the exception reported to Firefox when a protected operation is rejected. */
private const val REJECTION_MESSAGE = "LeechBlock NG is protected by Focus Guard"

private val logger = Logger.getLogger("app.focusguard")

/**
 * A Firefox engine target method, resolved and verified before anything is patched.
 *
 * @property method The matched method.
 * @property displayName The method name, used in error messages.
 * @property extensionType The type of the first parameter, which the mozilla-components API
 *   contract defines as the WebExtension. Firefox 162 renames it with R8 obfuscation, so this is
 *   the type resolved from the matched method, not a compile-time constant.
 * @property webExtensionRegister The register the original code keeps the WebExtension parameter
 *   in. Valid in clones of the method as well, because clones copy parameters back in place.
 * @property errorCallbackRegister The register of the last parameter, which the mozilla-components
 *   API contract defines as the `onError` callback, or null if the last parameter is not an object.
 */
private class GuardTarget(
    val method: MutableMethod,
    val displayName: String,
    val extensionType: String,
    val webExtensionRegister: Int,
    val errorCallbackRegister: Int?,
)

/**
 * Everything the patch needs to know about the Firefox build, resolved and verified before anything
 * is modified.
 *
 * @property targets The three target methods by method name.
 * @property engineClass The class the target methods are defined in. Firefox up to 161 names it
 *   `mozilla.components.browser.engine.gecko.GeckoEngine`; Firefox 162 obfuscates it with R8, so it
 *   is resolved from the matched methods. The helper method is added to this class.
 * @property extensionType The WebExtension class the target methods take, renamed in obfuscated
 *   builds and resolved from their first parameter.
 * @property idField The field of the WebExtension class that holds the add-on id, resolved through
 *   the exception listener that reads it when an uninstall fails.
 */
private class GuardContext(
    val targets: Map<String, GuardTarget>,
    val engineClass: String,
    val extensionType: String,
    val idField: FieldReference,
)

/**
 * How a rejected operation is reported to Firefox: the error callback implements a
 * `kotlin.jvm.functions.FunctionN` interface, and mozilla-components passes it `arity` arguments
 * (`Throwable`, or the extension ID and `Throwable` for arity 2).
 */
private class Rejection(
    val arity: Int,
    val callbackRegister: Int,
)

/**
 * Blocks attempts to disable or uninstall LeechBlock NG and keeps its private browsing access
 * enabled.
 *
 * The patch injects a guard at the entry of the three Firefox engine methods that manage
 * extensions, named `disableWebExtension`, `uninstallWebExtension` and
 * `setAllowedInPrivateBrowsing` on `GeckoEngine` in Firefox up to 161. Firefox 162 obfuscates all
 * classes that are not explicitly kept, so those names are renamed in the release DEX; the targets
 * are therefore matched through the GeckoView APIs they call, which every Firefox build must keep
 * readable. The guard checks the extension ID with a helper method added to the engine class and
 * either rejects the operation or continues into the original code. No class, method or field name
 * of mozilla-components is hard-coded: the WebExtension class and its id field are resolved from
 * the Firefox code that uses them. All register numbers, parameter positions and callback shapes
 * are derived from the matched methods at patch time:
 *
 * - The extension parameter is the first parameter of each target, and all three targets must agree
 *   on its type; the error callback is the last parameter. Both positions are verified.
 * - If the error callback is verified to implement `kotlin.jvm.functions.Function0`, `Function1` or
 *   `Function2`, the guard reports the rejection through it, so the add-ons manager shows an error
 *   instead of silently ignoring the request. Otherwise the operation is still blocked, but not
 *   reported.
 * - If anything about the Firefox layout cannot be verified, the patch fails with a
 *   `PatchException` instead of guessing: no method is ever patched partially or based on
 *   assumptions.
 */
@Suppress("unused")
val protectLeechBlockPatch =
    patch(
        name = "Protect LeechBlock NG",
        description =
            "Protects LeechBlock NG from disabling, uninstalling and losing private browsing access.",
    ) {
      compatibleWith(FIREFOX_COMPATIBILITY)

      execute {
        // Resolve and verify everything first, so a changed Firefox aborts the patch
        // before anything is modified.
        val guard = resolveGuardContext()

        // The helper reads the id field of the WebExtension, which was resolved through the
        // code Firefox itself uses to read it. The field is verified to be declared by the
        // WebExtension class, so the injected helper cannot reference a field that is not
        // there.
        val webExtensionClass =
            classDefByOrNull(guard.extensionType)
                ?: throw PatchException(
                    "Firefox has no WebExtension class ${guard.extensionType}. " +
                        "Nothing was patched.",
                )

        if (
            webExtensionClass.fields.none {
              it.name == guard.idField.name && it.type == guard.idField.type
            }
        ) {
          throw PatchException(
              "The WebExtension class (${guard.extensionType}) does not declare the id " +
                  "field '${guard.idField.name}' that the uninstall exception listener " +
                  "reads. Firefox changed; nothing was patched.",
          )
        }

        // Add one shared helper to the engine class that checks whether an extension is
        // protected. Keeping the check in a single method keeps the injected guards minimal
        // and free of register-width constraints of their own.
        val isProtected =
            mutableClassDefBy(guard.engineClass)
                .addMethod(
                    name = "patch_isProtected",
                    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
                    returnType = "Z",
                    parameters = listOf(guard.extensionType),
                    smali =
                        isProtectedHelperSmali(
                            addOnId = LEECHBLOCK_NG_ID,
                            extensionType = guard.extensionType,
                            idField = guard.idField.name,
                        ),
                )

        // Insert the guards. Every guard is one self-contained block: check the extension ID,
        // then either reject the operation or continue into the original code.
        insertRejectGuard(
            target = guard.targets.getValue("disableWebExtension"),
            isProtectedReference = isProtected.smaliReference,
            continueLabel = "fg_disable_continue",
        )

        insertRejectGuard(
            target = guard.targets.getValue("uninstallWebExtension"),
            isProtectedReference = isProtected.smaliReference,
            continueLabel = "fg_uninstall_continue",
        )

        insertPrivateBrowsingGuard(
            target = guard.targets.getValue("setAllowedInPrivateBrowsing"),
            isProtectedReference = isProtected.smaliReference,
            continueLabel = "fg_private_browsing_continue",
        )
      }
    }

/**
 * Matches and verifies everything the patch needs before it modifies anything: the three engine
 * target methods, their defining class, the WebExtension class and the id field that identifies a
 * protected extension.
 *
 * @throws PatchException Naming everything that is missing, ambiguous or shaped differently than
 *   the mozilla-components API contract requires. Also covers obfuscated builds, where the renamed
 *   classes and fields are resolved from the code structure. Thrown before anything is modified.
 */
private fun resolveGuardContext(): GuardContext {
  val targets = resolveGuardTargets()

  // The three methods are the extension management API of one engine implementation, so they
  // must share their defining class and their WebExtension parameter type. This cross-links the
  // three matches: an update that moves or retypes one of them is reported instead of patched.
  val extensionTypes = targets.values.map { it.extensionType }.distinct()

  if (extensionTypes.size != 1) {
    throw PatchException(
        "The Firefox extension management methods take ${extensionTypes.size} different " +
            "WebExtension parameter types (${extensionTypes.joinToString()}), expected one " +
            "engine with one WebExtension type. Firefox changed; nothing was patched.",
    )
  }

  val engineClasses = targets.values.map { it.method.definingClass }.distinct()

  if (engineClasses.size != 1) {
    throw PatchException(
        "The Firefox extension management methods are defined in ${engineClasses.size} " +
            "classes (${engineClasses.joinToString()}), expected one engine class. Firefox " +
            "changed; nothing was patched.",
    )
  }

  return GuardContext(
      targets = targets,
      engineClass = engineClasses.single(),
      extensionType = extensionTypes.single(),
      idField = resolveIdField(extensionTypes.single()),
  )
}

/**
 * Matches and verifies the three engine target methods.
 *
 * @return The targets by method name.
 * @throws PatchException Naming every method that is missing, ambiguous or shaped differently than
 *   the mozilla-components API contract requires. Thrown before anything is modified.
 */
private fun resolveGuardTargets(): Map<String, GuardTarget> {
  val methods =
      matchEachOrThrow(
          DisableWebExtensionFingerprint,
          UninstallWebExtensionFingerprint,
          SetAllowedInPrivateBrowsingFingerprint,
      )

  val methodNames =
      listOf("disableWebExtension", "uninstallWebExtension", "setAllowedInPrivateBrowsing")

  return methods.zip(methodNames).associate { (method, name) ->
    name to verifyTarget(method, name)
  }
}

/**
 * Resolves the field that holds the add-on id of the Firefox WebExtension class, which the guard
 * compares the protected add-on ID against.
 *
 * The WebExtension class declares more than one String field, and Firefox 162 renames the class and
 * all of its fields with R8 obfuscation, so the id cannot be recognized by name or as the only
 * String field. It is resolved through the only code that unambiguously identifies it: the
 * exception listener that the engine registers when uninstalling a WebExtension, which reads the id
 * to report the failure through the error callback. Every matching listener must read the same
 * String field of the WebExtension class, or the layout is no longer understood and nothing is
 * patched.
 *
 * @param extensionType The WebExtension class resolved from the target methods.
 * @throws PatchException If no listener reads a String field of the WebExtension, or the listeners
 *   disagree on which field is the id.
 */
private fun resolveIdField(extensionType: String): FieldReference {
  val listeners = UninstallErrorListenerFingerprint.matchAllOrNull()

  if (listeners.isNullOrEmpty()) {
    throw PatchException(
        "Firefox has no exception listener that reads the id of a WebExtension, which the " +
            "patch needs to identify extensions. Firefox changed; nothing was patched.",
    )
  }

  val idFields =
      listeners
          .map { listener -> listener.instructionMatches.single().fieldReference }
          .distinctBy { field -> Triple(field.definingClass, field.name, field.type) }

  val idField = idFields.singleOrNull()

  if (idField == null) {
    throw PatchException(
        "The Firefox exception listeners read ${idFields.size} different fields of the " +
            "WebExtension (${idFields.joinToString { field -> "${field.definingClass}->${field.name}" }}), " +
            "expected only the id. Firefox changed; nothing was patched.",
    )
  }

  if (idField.definingClass != extensionType || idField.type != "Ljava/lang/String;") {
    throw PatchException(
        "The uninstall exception listener reads ${idField.definingClass}->${idField.name}:" +
            "${idField.type}, expected the String id field of $extensionType. Firefox " +
            "changed; nothing was patched.",
    )
  }

  return idField
}

/**
 * Verifies the structural contract of one target method: the first parameter is the WebExtension,
 * and the last parameter is an object, which the mozilla-components API contract defines as the
 * error callback.
 */
private fun verifyTarget(method: MutableMethod, displayName: String): GuardTarget {
  val parameters = method.parameters

  if (parameters.isEmpty()) {
    throw PatchException("$displayName has no parameters, expected a WebExtension parameter")
  }

  val extensionType = parameters.first().type
  if (!extensionType.startsWith("L") && !extensionType.startsWith("[")) {
    throw PatchException(
        "The first parameter of $displayName is $extensionType, expected the object type of " +
            "the WebExtension. Firefox changed; nothing was patched.",
    )
  }

  val callbackType = parameters.last().type
  if (!callbackType.startsWith("L") && !callbackType.startsWith("[")) {
    throw PatchException(
        "The last parameter of $displayName is $callbackType, expected an object type for " +
            "the error callback. Firefox changed; nothing was patched.",
    )
  }

  return GuardTarget(
      method = method,
      displayName = displayName,
      extensionType = extensionType,
      webExtensionRegister = method.parameterVRegister(0),
      errorCallbackRegister = method.parameterVRegister(parameters.size - 1),
  )
}

/**
 * The arity of the `kotlin.jvm.functions.FunctionN` interface [type] names, if it names one of the
 * supported arities.
 */
private fun functionArity(type: String): Int? {
  if (!type.startsWith("Lkotlin/jvm/functions/Function") || !type.endsWith(";")) {
    return null
  }

  val arity = type.removePrefix("Lkotlin/jvm/functions/Function").removeSuffix(";").toIntOrNull()

  return arity?.takeIf { it in 0..2 }
}

/**
 * Determines how a rejected operation can be reported through the error callback of
 * [GuardTarget.method].
 *
 * The callback parameter is declared either as the Kotlin function interface itself, or, in Firefox
 * release builds, as the R8-specialized synthetic lambda class that implements it. Both forms are
 * resolved. Returns null when the callback shape cannot be verified; the caller then blocks the
 * operation without reporting it rather than guessing how to call the callback.
 *
 * Firefox 162 also renames the Kotlin function interfaces themselves; an unverified callback is
 * then reported to the log, and the operation is blocked without an error shown to the add-ons
 * manager.
 */
private fun detectRejection(target: GuardTarget): Rejection? {
  val method = target.method
  val callbackType = method.parameters.last().type
  val callbackRegister = target.errorCallbackRegister ?: return null

  functionArity(callbackType)?.let {
    return Rejection(it, callbackRegister)
  }

  val callbackClass = classDefByOrNull(callbackType) ?: return null

  val arity = callbackClass.interfaces.firstNotNullOfOrNull(::functionArity) ?: return null

  return Rejection(arity, callbackRegister)
}

/**
 * The smali body of the `patch_isProtected` helper added to the Firefox engine class.
 *
 * Firefox 162 renames the WebExtension class and its id field with R8 obfuscation, so both are the
 * ones resolved from the patched Firefox build, not compile-time constants.
 */
internal fun isProtectedHelperSmali(
    addOnId: String,
    extensionType: String,
    idField: String,
): String =
    """
    if-eqz p0, :fg_not_protected
    iget-object v0, p0, $extensionType->$idField:Ljava/lang/String;
    if-eqz v0, :fg_not_protected
    const-string/jumbo v1, "$addOnId"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    return v0
    :fg_not_protected
    const/4 v0, 0x0
    return v0
    """

/**
 * The smali lines reporting a rejected operation through the error callback, which implements
 * `kotlin.jvm.functions.Function[arity]`.
 *
 * Arity 1 callbacks receive the exception; arity 2 callbacks receive the protected add-on ID and
 * then the exception, which is the argument order of the mozilla-components error callbacks. Arity
 * 0 callbacks receive nothing and need no scratch registers.
 */
internal fun rejectionLines(
    arity: Int,
    callbackRegister: Int,
    scratchRegisters: List<Int>,
): List<String> {
  val callback = "v$callbackRegister"

  return when (arity) {
    0 ->
        listOf(
            "invoke-interface {$callback}, Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;",
        )

    1 -> {
      val exception = scratchRegisters[0]
      val message = scratchRegisters[1]

      listOf(
          "new-instance v$exception, Ljava/lang/IllegalStateException;",
          "const-string/jumbo v$message, \"$REJECTION_MESSAGE\"",
          "invoke-direct {v$exception, v$message}, " +
              "Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V",
          "invoke-interface {$callback, v$exception}, " +
              "Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;",
      )
    }

    else -> {
      val exception = scratchRegisters[0]
      val message = scratchRegisters[1]

      listOf(
          "new-instance v$exception, Ljava/lang/IllegalStateException;",
          "const-string/jumbo v$message, \"$REJECTION_MESSAGE\"",
          "invoke-direct {v$exception, v$message}, " +
              "Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V",
          // The register holding the message is dead now, so it is reused for the ID.
          "const-string/jumbo v$message, \"$LEECHBLOCK_NG_ID\"",
          "invoke-interface {$callback, v$message, v$exception}, " +
              "Lkotlin/jvm/functions/Function2;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
      )
    }
  }
}

/**
 * The complete guard block for a reject target: check the extension ID, and either reject the
 * operation or continue into the original code.
 */
internal fun rejectGuardLines(
    isProtectedReference: String,
    webExtensionRegister: Int,
    resultRegister: Int,
    continueLabel: String,
    rejectionLines: List<String>?,
): List<String> =
    listOf(
        invokeStaticRangeInstruction(webExtensionRegister, isProtectedReference),
        "move-result v$resultRegister",
        "if-eqz v$resultRegister, :$continueLabel",
        *(rejectionLines?.toTypedArray() ?: emptyArray()),
        "return-void",
        ":$continueLabel",
        // A label needs an instruction to attach to; the nop keeps the original code intact.
        "nop",
    )

/**
 * The complete guard block for the private browsing target: force the `allowed` flag for the
 * protected extension, then continue into the original code so the setting is applied.
 */
internal fun privateBrowsingGuardLines(
    isProtectedReference: String,
    webExtensionRegister: Int,
    resultRegister: Int,
    allowedRegister: Int,
    continueLabel: String,
): List<String> =
    listOf(
        invokeStaticRangeInstruction(webExtensionRegister, isProtectedReference),
        "move-result v$resultRegister",
        "if-eqz v$resultRegister, :$continueLabel",
        constIntInstruction(allowedRegister, 1),
        ":$continueLabel",
        "nop",
    )

/**
 * Inserts a guard at the entry of the target method that rejects operations on the protected
 * extension: when the callback shape is verified, Firefox's own error callback is invoked so the
 * add-ons manager shows why the operation failed, and in every case the method returns before the
 * original code runs.
 */
private fun insertRejectGuard(
    target: GuardTarget,
    isProtectedReference: String,
    continueLabel: String,
) {
  val method = target.method
  val rejection = detectRejection(target)

  // Scratch registers: one register of any width for the result of the isProtected check, and
  // two 4-bit registers when the rejection is reported through a Function1/Function2 callback,
  // because new-instance/invoke-direct/invoke-interface arguments must be 4-bit registers.
  val needsCallbackScratch = rejection != null && rejection.arity in 1..2
  val requested = if (needsCallbackScratch) 3 else 1

  var scratch =
      planEntryScratch(
          method,
          requested,
          fourBitOnly = needsCallbackScratch,
          excluded = method.parameterVRegisters(),
      )

  var reportLines: List<String>? = null

  if (rejection != null) {
    if (rejection.callbackRegister > 15) {
      logger.warning(
          "${target.displayName}: the error callback sits in register " +
              "v${rejection.callbackRegister}, which 4-bit invoke-interface cannot address. " +
              "The operation will be blocked without an error report to the add-ons manager.",
      )
    } else if (!needsCallbackScratch || scratch.registers.size == requested) {
      reportLines =
          rejectionLines(
              arity = rejection.arity,
              callbackRegister = rejection.callbackRegister,
              scratchRegisters = scratch.registers.drop(1),
          )
    } else {
      logger.warning(
          "${target.displayName}: not enough 4-bit registers are free to report the " +
              "rejection to the add-ons manager. The operation will still be blocked.",
      )
    }
  }

  if (scratch.registers.isEmpty()) {
    // Only reachable when the 4-bit plan degraded to nothing; plan a single register of any
    // width on the current method.
    scratch =
        planEntryScratch(
            scratch.method,
            1,
            fourBitOnly = false,
            excluded = method.parameterVRegisters(),
        )
  }

  val resultRegister = scratch.registers.first()
  check8BitRegister(resultRegister, "the isProtected result of ${target.displayName}")

  val guard =
      rejectGuardLines(
              isProtectedReference = isProtectedReference,
              webExtensionRegister = target.webExtensionRegister,
              resultRegister = resultRegister,
              continueLabel = continueLabel,
              rejectionLines = reportLines,
          )
          .joinToString("\n")

  scratch.method.addInstructionsAtControlFlowLabel(scratch.insertIndex, guard)
}

/**
 * Inserts a guard at the entry of `setAllowedInPrivateBrowsing` that forces the `allowed` flag to
 * true for the protected extension, and then continues into the original code so the setting is
 * actually applied.
 */
private fun insertPrivateBrowsingGuard(
    target: GuardTarget,
    isProtectedReference: String,
    continueLabel: String,
) {
  val method = target.method

  // The `allowed` flag is the method's only boolean parameter. Exactly one is required:
  // with none or several, forcing a register would be guesswork.
  val booleanParameters = method.parameters.withIndex().filter { it.value.type == "Z" }

  if (booleanParameters.size != 1) {
    throw PatchException(
        "setAllowedInPrivateBrowsing has ${booleanParameters.size} boolean parameters, " +
            "expected exactly one (the allowed flag). Firefox changed; nothing was patched.",
    )
  }

  val allowedRegister = method.parameterVRegister(booleanParameters.first().index)

  val scratch =
      planEntryScratch(
          method,
          1,
          fourBitOnly = false,
          excluded = method.parameterVRegisters(),
      )

  val resultRegister = scratch.registers.first()
  check8BitRegister(resultRegister, "the isProtected result of setAllowedInPrivateBrowsing")

  val guard =
      privateBrowsingGuardLines(
              isProtectedReference = isProtectedReference,
              webExtensionRegister = target.webExtensionRegister,
              resultRegister = resultRegister,
              allowedRegister = allowedRegister,
              continueLabel = continueLabel,
          )
          .joinToString("\n")

  scratch.method.addInstructionsAtControlFlowLabel(scratch.insertIndex, guard)
}
