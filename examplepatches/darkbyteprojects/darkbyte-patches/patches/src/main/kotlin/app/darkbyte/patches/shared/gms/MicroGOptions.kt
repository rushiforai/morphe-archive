package app.darkbyte.patches.shared.gms

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchBuilder
import kotlin.properties.ReadWriteProperty
import app.darkbyte.patches.shared.gms.GmsConstants.GMS_CORE_VENDOR_GROUP_ID

/**
 * The pair of options every MicroG-support patch declares. The vendor
 * group option is identical across apps; the certificate SHA-1 option
 * differs only in its per-app default, description and validator.
 */
class MicroGOptions(
    val vendorGroupId: ReadWriteProperty<Any?, String>,
    val spoofedSignatureSha1: ReadWriteProperty<Any?, String?>,
)

fun PatchBuilder<*>.microGVendorOption(): ReadWriteProperty<Any?, String> = textOption(
    key = "gmsCoreVendorGroupId",
    default = GMS_CORE_VENDOR_GROUP_ID,
    values = mapOf(
        "Morphe MicroG (app.morphe)" to "app.morphe",
        "ReVanced microG (app.revanced)" to "app.revanced",
        "Vanced microG (com.mgoogle)" to "com.mgoogle",
        "Upstream microG (org.microg)" to "org.microg",
    ),
    title = "GmsCore vendor group ID",
    description = "Package prefix of the installed GmsCore / MicroG provider (e.g. app.morphe -> app.morphe.android.gms).",
    fallback = GMS_CORE_VENDOR_GROUP_ID,
    required = true,
    validator = { isValidVendorGroupId(it) },
)

fun PatchBuilder<*>.microGAvailability() {
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.DISABLED
        }
    }
}

fun PatchBuilder<*>.microGOptions(defaultCertSha1: String,
    certDescription: String, certValidator: (String?) -> Boolean): MicroGOptions = MicroGOptions(
    vendorGroupId = microGVendorOption(),
    spoofedSignatureSha1 = certSha1Option(
        key = "spoofedSignatureSha1",
        default = defaultCertSha1,
        title = "Original signing certificate SHA-1",
        description = certDescription,
        uppercase = false,
        required = true,
        validator = certValidator,
    ),
)
