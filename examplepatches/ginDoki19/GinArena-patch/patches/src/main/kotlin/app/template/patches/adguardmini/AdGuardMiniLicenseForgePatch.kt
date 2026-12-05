package app.template.patches.adguardmini

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.Opcode
import app.template.patches.shared.Constants

/**
 * AdGuard Mini — premium unlock.
 *
 * The app builds its license state entirely from locally-parsed response
 * models (MobileStatusResponse / SubscriptionStatusResponse) and locally-built
 * enum lookups. Nothing re-verifies them — so, exactly like the audited
 * 3.1.1 mod, we forge the models at their construction sites and never touch
 * any license-*checking* method (z/X2 PlusManager stays byte-identical):
 *
 *   A. enum companion factories a(String)  -> early-return the premium constant
 *      LicenseKeyStatus -> Valid, MobileLicenseType -> Premium,
 *      MobileStatus -> Premium, SubscriptionStatus -> Active
 *   B. MobileStatusResponse ctor seams     -> status=Premium, keyStatus=Valid,
 *      key="Lifetime", devices=1, maxDevices=10, lifetime=true
 *      SubscriptionStatusResponse ctor seams -> state=Active, period=Yearly
 *   C. activation-source ctors (2)         -> source=License (never Trial)
 *   D. PromoFragment state transition      -> display state=Premium
 *   E. license notification schedulers     -> no-op (forged models already
 *      starve them; belt-and-braces, optional on rename)
 *
 * Billing is intentionally NOT touched (unlike the mod, which amputates the
 * BILLING permission): with the models forged, purchases are unnecessary, and
 * leaving the Play path intact keeps "Restore purchase" working — any real
 * purchase response is forged into Premium on arrival anyway.
 *
 * Every fingerprint is cross-checked against its string-anchored sibling
 * (assertEnumConstants / assertCompanionOf), and the engine verifies each
 * injected seam after writing, so a future AdGuard release that renames or
 * reshapes any target aborts the patch instead of half-applying.
 */
@Suppress("unused")
/** `LicenseKeyStatus` enum the guard inspects. */
private const val LICENSE_KEY_STATUS_TYPE = "LB/b;"

/** `LicenseKeyStatus.a(String)` - the factory this patch forges. */
private const val LICENSE_KEY_STATUS_FACTORY_TYPE = "LB/b\$a;"
private const val LICENSE_KEY_STATUS_FACTORY_METHOD = "a"

/**
 * True when this factory body already begins with `sget-object <status>->Valid; return-object`.
 *
 * Read-only on purpose: this is the re-patch marker, so it must not go through Fingerprint or any
 * Mutable* type - either would bind the class and make the patcher rewrite it on every run.
 */
private fun Method.alreadyReturnsValid(statusType: String): Boolean {
    val insns = implementation?.instructions?.toList() ?: return false
    if (insns.size < 2) return false
    val first = insns[0]
    val field = (first as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return first.opcode == Opcode.SGET_OBJECT &&
        field.definingClass == statusType &&
        field.name == "Valid" &&
        insns[1].opcode == Opcode.RETURN_OBJECT
}

val adGuardMiniUnlockPatch = bytecodePatch(
    name = "Unlock AdGuard Mini Premium",
    description = "Unlocks the paid features by forging the locally-built license models " +
        "into a valid lifetime Premium subscription. No purchase screens, no upsell, " +
        "no license-expiration notifications. Filtering, DNS protection and billing " +
        "are left untouched.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_ADGUARD_MINI)

    execute {
        // -- re-patch guard: dexlib2 appends, so a second run must be a no-op ----
        // Read-only lookup by class name: resolving LicenseKeyStatusEnum.classDef binds that class for
        // mutation, which makes the patcher rewrite it into a fresh dex even when the guard then
        // returns early. Same failure the AdGuard premium patch had.
        val keyStatusType = classDefByOrNull(LICENSE_KEY_STATUS_TYPE)?.type ?: LicenseKeyStatusEnum.classDef.type
        val validRef = "$keyStatusType->Valid:$keyStatusType"
        // Read-only by class name: matching a Fingerprint binds its class for mutation, so a
        // guard built on `matchOrNull()/methodOrNull` would itself force the patcher to rewrite that
        // class into a fresh dex. The forged factory always begins `sget-object Valid; return-object`,
        // which stock never does, so the body itself is the marker.
        val forgedFactory = classDefByOrNull(LICENSE_KEY_STATUS_FACTORY_TYPE)?.methods
            ?.firstOrNull { it.name == LICENSE_KEY_STATUS_FACTORY_METHOD && it.parameterTypes.size == 1 }
        if (forgedFactory != null && forgedFactory.alreadyReturnsValid(LICENSE_KEY_STATUS_TYPE)) {
            return@execute
        }

        // -- fail-closed enum guards (string anchors -> constant sets) ----------
        assertEnumConstants(
            LicenseKeyStatusEnum.classDef,
            listOf("Valid", "Blocked", "Expired", "MaxComputersExceed", "NotExists"),
        )
        assertEnumConstants(
            MobileLicenseTypeEnum.classDef,
            listOf("Premium", "Standard", "Personal", "Family", "Mobile", "Beta", "Bonus"),
        )
        assertEnumConstants(MobileStatusEnum.classDef, listOf("Free", "Trial", "Premium", "Expired", "Error"))
        assertEnumConstants(SubscriptionStatusEnum.classDef, listOf("Active", "PastDue", "Deleted"))
        assertEnumConstants(SubscriptionPeriodEnum.classDef, listOf("Monthly", "Yearly"))
        assertEnumConstants(ActivationSourceEnum.classDef, listOf("License", "Trial"))
        assertEnumConstants(
            PromoDisplayStateEnum.classDef,
            listOf("BlockedLicense", "FreeTrialAvailable", "FreeTrialUnavailable", "Premium", "Trial", "Undefined"),
        )
        assertCompanionOf(LicenseKeyStatusEnum.classDef, LicenseKeyStatusFactory.classDef, "LicenseKeyStatus factory")
        assertCompanionOf(MobileLicenseTypeEnum.classDef, MobileLicenseTypeFactory.classDef, "MobileLicenseType factory")
        assertCompanionOf(MobileStatusEnum.classDef, MobileStatusFactory.classDef, "MobileStatus factory")
        assertCompanionOf(SubscriptionStatusEnum.classDef, SubscriptionStatusFactory.classDef, "SubscriptionStatus factory")
        assertCompanionType(
            MobileStatusResponseCompanion.classDef,
            MobileStatusResponseCtor.classDef.type,
            "MobileStatusResponse model",
        )

        // resolved types for the forge constants
        val licenseType = MobileLicenseTypeEnum.classDef.type // LB/c;
        val statusType = MobileStatusEnum.classDef.type // LB/d;
        val subStatusType = SubscriptionStatusEnum.classDef.type // LB/h$c;
        val periodType = SubscriptionPeriodEnum.classDef.type // LB/h$b;
        val activationType = ActivationSourceEnum.classDef.type // Lz/a;
        val promoDisplayType = PromoDisplayStateEnum.classDef.type // LO/n$h;

        // -- A. enum factories: any parsed wire string forges to Premium --------
        forge(LicenseKeyStatusFactory.method, ForgeEdit.ReturnNow(ForgeValue.StaticField(validRef)))
        forge(
            MobileLicenseTypeFactory.method,
            ForgeEdit.ReturnNow(ForgeValue.StaticField("$licenseType->Premium:$licenseType")),
        )
        forge(
            MobileStatusFactory.method,
            ForgeEdit.ReturnNow(ForgeValue.StaticField("$statusType->Premium:$statusType")),
        )
        forge(
            SubscriptionStatusFactory.method,
            ForgeEdit.ReturnNow(ForgeValue.StaticField("$subStatusType->Active:$subStatusType")),
        )

        // -- B. model constructors: forge params at their iput seams -------------
        forge(
            MobileStatusResponseCtor.method,
            ForgeEdit.CtorSeams(
                listOf(
                    Seam("a", 1, ForgeValue.StaticField("$statusType->Premium:$statusType")), // status
                    Seam("b", 2, ForgeValue.StaticField("$keyStatusType->Valid:$keyStatusType")), // key status
                    Seam("c", 3, ForgeValue.Literal("Lifetime")), // license key (cosmetic)
                    Seam("f", 6, ForgeValue.Num(1)), // license_devices_count
                    Seam("g", 7, ForgeValue.Num(10)), // license_max_devices_count
                    Seam("h", 8, ForgeValue.Num(1)), // lifetime
                ),
            ),
        )
        forge(
            SubscriptionResponseCtor.method,
            ForgeEdit.CtorSeams(
                listOf(
                    Seam("a", 1, ForgeValue.StaticField("$subStatusType->Active:$subStatusType")), // state
                    Seam("c", 3, ForgeValue.StaticField("$periodType->Yearly:$periodType")), // period
                ),
            ),
        )

        // -- C. activation state: source is always License, never Trial ---------
        forge(
            CheckLicenseActivationStateCtor.method,
            ForgeEdit.CtorSeams(
                listOf(Seam("a", 1, ForgeValue.StaticField("$activationType->License:$activationType"))),
            ),
        )
        forge(
            LicenseActivationStateCtor.method,
            ForgeEdit.CtorSeams(
                listOf(Seam("a", 1, ForgeValue.StaticField("$activationType->License:$activationType"))),
            ),
        )

        // -- D. promo screen: display state always Premium ----------------------
        forge(
            PromoScreenStateHandler.method,
            ForgeEdit.BeforeInvoke(
                ref = "LO/n;->p(LO/n;)",
                paramIndex = 1,
                value = ForgeValue.StaticField("$promoDisplayType->Premium:$promoDisplayType"),
            ),
        )

        // -- E. notification schedulers: both no-arg void methods are no-oped ---
        val schedulers = LicenseNotificationAssistant.classDef.methods.filter {
            it.name != "<clinit>" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        if (schedulers.size != 2) {
            throw PatchException(
                "LicenseNotificationAssistant: expected the 2 no-arg void schedulers " +
                    "(expiration + promo), found ${schedulers.map { it.name }}",
            )
        }
        schedulers.forEach { method ->
            if (!method.hasForged(ForgeEdit.ReturnVoid)) method.applyForge(ForgeEdit.ReturnVoid)
        }
        forge(LicenseStateChangeHandler.methodOrNull, ForgeEdit.ReturnVoid)
    }
}
