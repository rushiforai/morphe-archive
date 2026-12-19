package app.template.patches.lwpplus.shared

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// LWP+ is fully R8-renamed. Its ad and purchase states are small Kotlin enums whose constant names
// survive as the strings in their static initialisers, so those <clinit>s are the anchors (rule 4).
// The code that writes and reads the states lives in R8-merged lambda classes (a switch on a byte
// field hosting unrelated code), which are never anchored or patched.

/** The const-string values of [method], in order. */
internal fun Method.constStrings(): List<String> =
    implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }.orEmpty()

// Each enum fingerprint below asks for an Enum subclass whose <clinit> holds exactly its constant
// names and no other string, so the two enums sharing "Loading" and "Donated" never swap.

// The ad state the app keeps in its ad LiveData: Loading, Donated, NotDonated. "Donated" means no ads.
internal object AdStateEnumFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Loading", "Donated", "NotDonated"),
    custom = { method, classDef ->
        classDef.superclass == "Ljava/lang/Enum;" &&
            method.constStrings().toSet() == setOf(AD_STATE_LOADING, AD_STATE_DONATED, AD_STATE_NOT_DONATED)
    },
)

internal const val AD_STATE_LOADING = "Loading"
internal const val AD_STATE_DONATED = "Donated"
internal const val AD_STATE_NOT_DONATED = "NotDonated"

// The purchase state the billing code collapses its products into: Loading, NotDonatedYet, Donated.
internal object PurchaseStateEnumFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Loading", "NotDonatedYet", "Donated"),
    custom = { method, classDef ->
        classDef.superclass == "Ljava/lang/Enum;" &&
            method.constStrings().toSet() == setOf(AD_STATE_LOADING, PURCHASE_STATE_NOT_DONATED_YET, AD_STATE_DONATED)
    },
)

internal const val PURCHASE_STATE_NOT_DONATED_YET = "NotDonatedYet"

// The ad SDK start state: Idle, WaitingBeforeInitialization, Initialization, Initialized. The one
// method that moves it to "Initialization" is the app's ad SDK starter.
internal object AdSdkStateEnumFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Idle", "WaitingBeforeInitialization", "Initialization", "Initialized"),
    custom = { method, classDef ->
        classDef.superclass == "Ljava/lang/Enum;" &&
            method.constStrings().toSet() == setOf(AD_SDK_IDLE, AD_SDK_WAITING, AD_SDK_INITIALIZATION, AD_SDK_INITIALIZED)
    },
)

internal const val AD_SDK_IDLE = "Idle"
internal const val AD_SDK_WAITING = "WaitingBeforeInitialization"
internal const val AD_SDK_INITIALIZATION = "Initialization"
internal const val AD_SDK_INITIALIZED = "Initialized"
