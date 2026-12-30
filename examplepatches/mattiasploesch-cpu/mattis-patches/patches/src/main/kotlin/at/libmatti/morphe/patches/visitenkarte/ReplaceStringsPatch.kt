package at.libmatti.morphe.patches.visitenkarte

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_VISITENKARTE
import at.libmatti.morphe.patches.shared.fingerprintByName
import at.libmatti.morphe.patches.shared.replaceString
import at.libmatti.morphe.patches.shared.replaceStringPart
import at.libmatti.morphe.patches.shared.showMatches

val replaceStringsPatch = patch(name = "Replace Strings", "Change some strings so the app is nicer", default = true) {
    compatibleWith(COMPATIBILITY_VISITENKARTE)
    execute {
        val contactInfoFingerprint: Fingerprint = fingerprintByName("com.example.visitenkarte.MainActivityKt", "ContactInfo")
        val cardFingerprint: Fingerprint = fingerprintByName("com.example.visitenkarte.MainActivityKt", "Card")
        showMatches(contactInfoFingerprint)
        showMatches(cardFingerprint)
        replaceString("12TheCoolBear34", "12TheCoolBear34 and 23TheCoolBear45", contactInfoFingerprint)
        replaceString("craftmine1@outlook.at", "nenze13@gym1.at", contactInfoFingerprint)
        replaceStringPart("Anfänglich", "Bester Freund und Android Entwickler den ich kenne", cardFingerprint)
    }
}