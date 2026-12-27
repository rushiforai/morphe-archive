package io.github.ayushtnm.microg.sdk34

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import io.github.ayushtnm.microg.core.MANIFEST
import io.github.ayushtnm.microg.core.StandardInput
import io.github.ayushtnm.microg.core.allElements
import io.github.ayushtnm.microg.core.copy
import io.github.ayushtnm.microg.core.elementsNamed
import io.github.ayushtnm.microg.core.readDocument
import io.github.ayushtnm.microg.core.usesSdk
import io.github.ayushtnm.microg.dex.edit
import io.github.ayushtnm.microg.dex.observeCode
import io.github.ayushtnm.microg.entry.companion
import io.github.ayushtnm.microg.entry.microgCompanion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MigrationTest {
    @Test
    fun exportKeysAreFixed() {
        val ledger = StandardInput.inventory("missing-exports.txt").readLines()
        assertEquals(ledger, checkedExportKeys(ledger.toSet()))
        val drift = ledger.drop(1).toSet() + (ledger.first() + "0")
        assertTrue(runCatching { checkedExportKeys(drift) }.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun driftIsRejectedWithoutWrites() {
        val probe =
            patch {
                dependsOn(companion)
                execute {
                    val original = resourceFile(MANIFEST).readBytes()
                    checkIntermediate(original)
                    assertTrue(runCatching { checkIntermediate(original + 0) }.exceptionOrNull() is IllegalArgumentException)
                    val copy = readDocument(MANIFEST).copy()
                    manifestPlan(copy)()
                    assertEquals("34", copy.usesSdk().getAttribute("android:targetSdkVersion"))
                    val typed = copy.allElements().filter { it.getAttribute("android:foregroundServiceType") == "specialUse" }.map { it.getAttribute("android:name") }
                    val push = listOf("checkin.CheckinService", "gcm.McsService", "gcm.GcmInGmsService", "findmydevice.gcm.GcmReceiverService", "auth.gcm.GcmReceiverService")
                    assertEquals(push.map { "org.microg.gms.$it" }, typed)
                    val requests = copy.elementsNamed("uses-permission").map { it.getAttribute("android:name") }
                    assertEquals(1, requests.count { it == "android.permission.FOREGROUND_SERVICE_SPECIAL_USE" })
                    assertTrue(runCatching { manifestPlan(copy) }.exceptionOrNull() is IllegalArgumentException)
                    val scanner = "Lorg/microg/gms/nearby/exposurenotification/ScannerService;"
                    val changed = observeCode().edit(scanner, "scheduleStartScan(J)V") { it.replaceInstruction(21, BuilderInstruction10x(Opcode.NOP)) }
                    val problem = runCatching { runtimePlan(changed) }.exceptionOrNull()
                    assertEquals("Unexpected SDK site $scanner->scheduleStartScan", problem?.message)
                    val nearby = "Lorg/microg/gms/nearby/exposurenotification/ServiceTrigger;"
                    for (site in listOf(27, 42, 60, 75)) {
                        val missing =
                            observeCode().edit(nearby, "onReceive(Landroid/content/Context;Landroid/content/Intent;)V") {
                                it.replaceInstruction(site, BuilderInstruction10x(Opcode.NOP))
                            }
                        assertEquals("Unexpected SDK site $nearby->onReceive", runCatching { runtimePlan(missing) }.exceptionOrNull()?.message)
                    }
                    val wrapper =
                        observeCode().edit("Lorg/microg/gms/common/ForegroundServiceContext;", "startService(Landroid/content/Intent;)Landroid/content/ComponentName;") {
                            it.replaceInstruction(12, BuilderInstruction10x(Opcode.NOP))
                        }
                    assertEquals("Unexpected Nearby start wrapper", runCatching { runtimePlan(wrapper) }.exceptionOrNull()?.message)
                    assertFalse(classDefBy(nearby) is MutableClass)
                    val service = "Lorg/microg/gms/checkin/CheckinService;"
                    val receiver = "Lorg/microg/gms/checkin/TriggerReceiver;"
                    val alarm = observeCode().edit(service, "schedule(Landroid/content/Context;)V") { it.replaceInstruction(11, BuilderInstruction10x(Opcode.NOP)) }
                    assertEquals("Unexpected check-in dispatch", runCatching { runtimePlan(alarm) }.exceptionOrNull()?.message)
                    val callback =
                        observeCode().edit(receiver, "onReceive(Landroid/content/Context;Landroid/content/Intent;)V") {
                            it.replaceInstruction(72, BuilderInstruction10x(Opcode.NOP))
                        }
                    assertEquals("Unexpected SDK site $receiver->onReceive", runCatching { runtimePlan(callback) }.exceptionOrNull()?.message)
                    assertFalse(classDefBy(receiver) is MutableClass)
                    assertFalse(classDefBy("Lorg/microg/gms/gcm/ServiceInfoKt;") is MutableClass)
                    assertTrue(resourceFile(MANIFEST).readBytes().contentEquals(original))
                }
            }
        StandardInput.run(probe).forEach { it.exception?.let { error -> throw error } }
    }

    @Test
    fun theFinishedAppTargetsAndroid14() {
        val probe =
            patch {
                dependsOn(microgCompanion)
                execute {
                    assertEquals("34", readDocument(MANIFEST).usesSdk().getAttribute("android:targetSdkVersion"))
                    assertTrue(runCatching { updateTargetSdk() }.exceptionOrNull() is IllegalArgumentException)
                }
            }
        StandardInput.run(probe).forEach { it.exception?.let { error -> throw error } }
    }
}
