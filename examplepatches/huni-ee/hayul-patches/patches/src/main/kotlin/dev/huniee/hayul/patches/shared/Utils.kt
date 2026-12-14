package dev.huniee.hayul.patches.shared

import app.morphe.patcher.patch.PatchException

internal fun requireSupportedPackage(packageName: String) {
    if (packageName !in setOf("com.kakao.talk", "com.termux")) {
        throw PatchException("Hayul does not support $packageName. Select com.kakao.talk or com.termux.")
    }
}
