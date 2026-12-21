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
package me.toidicakhia.patches.shared.gms

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchBuilder
import kotlin.properties.ReadWriteProperty
import me.toidicakhia.patches.shared.gms.GmsConstants.GMS_CORE_VENDOR_GROUP_ID
import me.toidicakhia.patches.shared.option.certSha1Option
import me.toidicakhia.patches.shared.option.textOption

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
        "MicroG-RE (app.revanced)" to "app.revanced",
        "Vanced microG (com.mgoogle)" to "com.mgoogle",
        "Upstream microG (org.microg)" to "org.microg",
    ),
    title = "GmsCore vendor group ID",
    description = "Package prefix of the installed GmsCore / MicroG provider (e.g. app.revanced -> app.revanced.android.gms).",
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
