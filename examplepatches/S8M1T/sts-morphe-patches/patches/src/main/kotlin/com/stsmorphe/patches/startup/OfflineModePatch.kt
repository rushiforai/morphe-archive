package com.stsmorphe.patches.startup

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.stsmorphe.patches.shared.Constants
import com.stsmorphe.patches.shared.findMutableMethod

private const val GPG_CALLS_CLASS = "Lcom/humble/SlayTheSpire/GPGCalls;"
private const val LICENSING_CALLBACK_CLASS = "Lcom/humble/SlayTheSpire/SpireLicensingServiceCallback;"

private val OFFLINE_PERMISSIONS = setOf(
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.ACCESS_WIFI_STATE",
    "com.android.vending.CHECK_LICENSE",
)

private val GMS_QUERY_PACKAGES = setOf(
    "com.google.android.gms",
    "com.android.vending",
)

private val PLAY_SERVICES_META_DATA = setOf(
    "com.google.android.gms.games.APP_ID",
    "com.google.android.gms.games.version",
    "com.google.android.gms.version",
)

private val PLAY_SERVICES_COMPONENTS = setOf(
    "com.google.android.gms.games.provider.PlayGamesInitProvider",
    "com.google.android.gms.games.internal.v2.resolution.GamesResolutionActivity",
    "com.google.android.gms.games.internal.v2.appshortcuts.PlayGamesAppShortcutsActivity",
    "com.google.android.gms.auth.api.signin.internal.SignInHubActivity",
    "com.google.android.gms.auth.api.signin.RevocationBoundService",
    "com.google.android.gms.common.api.GoogleApiActivity",
)

private data class OfflineMethodStub(
    val classDescriptor: String,
    val name: String,
    val params: List<String>,
    val returnType: String,
    val smali: String,
)

private val OFFLINE_METHOD_STUBS = listOf(
    OfflineMethodStub(
        classDescriptor = GPG_CALLS_CLASS,
        name = "GPGInit",
        params = listOf("Landroid/app/NativeActivity;"),
        returnType = "V",
        smali = """
            sput-object p0, $GPG_CALLS_CLASS->nActivity:Landroid/app/NativeActivity;
            invoke-static {}, $GPG_CALLS_CLASS->GPGCheckLogin()V
            return-void
        """.trimIndent(),
    ),
    OfflineMethodStub(
        classDescriptor = GPG_CALLS_CLASS,
        name = "GPGCheckLogin",
        params = emptyList(),
        returnType = "V",
        smali = """
            const/4 v0, 0x0
            sput-boolean v0, $GPG_CALLS_CLASS->m_GameCenterLoggedIn:Z
            const/4 v0, 0x1
            sput-boolean v0, $GPG_CALLS_CLASS->m_GCLoginFinished:Z
            return-void
        """.trimIndent(),
    ),
    OfflineMethodStub(
        classDescriptor = GPG_CALLS_CLASS,
        name = "WaitForLogin",
        params = emptyList(),
        returnType = "V",
        smali = "return-void",
    ),
    OfflineMethodStub(
        classDescriptor = GPG_CALLS_CLASS,
        name = "haveNetworkConnection",
        params = emptyList(),
        returnType = "Z",
        smali = """
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    ),
    OfflineMethodStub(
        classDescriptor = GPG_CALLS_CLASS,
        name = "LoadLeaderboardScores",
        params = listOf("Ljava/lang/String;", "Z", "Z"),
        returnType = "I",
        smali = """
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    ),
    OfflineMethodStub(
        classDescriptor = GPG_CALLS_CLASS,
        name = "LoadNextPage",
        params = emptyList(),
        returnType = "I",
        smali = """
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    ),
    OfflineMethodStub(
        classDescriptor = GPG_CALLS_CLASS,
        name = "SubmitSpireScore",
        params = listOf("Ljava/lang/String;", "J"),
        returnType = "V",
        smali = "return-void",
    ),
    OfflineMethodStub(
        classDescriptor = GPG_CALLS_CLASS,
        name = "GetDescription",
        params = emptyList(),
        returnType = "Ljava/lang/String;",
        smali = """
            const-string v0, ""
            return-object v0
        """.trimIndent(),
    ),
    OfflineMethodStub(
        classDescriptor = GPG_CALLS_CLASS,
        name = "GetScoreSet",
        params = emptyList(),
        returnType = "Ljava/lang/String;",
        smali = """
            const-string v0, ""
            return-object v0
        """.trimIndent(),
    ),
    OfflineMethodStub(
        classDescriptor = LICENSING_CALLBACK_CLASS,
        name = "<init>",
        params = listOf("Landroid/app/NativeActivity;"),
        returnType = "V",
        smali = """
            invoke-direct {p0}, Ljava/lang/Object;-><init>()V
            const/4 v0, 0x0
            iput-object v0, p0, $LICENSING_CALLBACK_CLASS->key:Ljava/lang/String;
            iput-object p1, p0, $LICENSING_CALLBACK_CLASS->nActivity:Landroid/app/NativeActivity;
            return-void
        """.trimIndent(),
    ),
    OfflineMethodStub(
        classDescriptor = LICENSING_CALLBACK_CLASS,
        name = "isNetworkAvailable",
        params = emptyList(),
        returnType = "Z",
        smali = """
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    ),
    OfflineMethodStub(
        classDescriptor = LICENSING_CALLBACK_CLASS,
        name = "onDestroy",
        params = emptyList(),
        returnType = "V",
        smali = "return-void",
    ),
)

@Suppress("unused", "DEPRECATION")
val completeOfflineModePatch = patch(
    name = "Complete offline mode",
    description = "Removes Google Play Games, Play Store licensing, and network permissions/components so the game runs 100% offline with zero startup delay.",
) {
    compatibleWith(Constants.COMPATIBILITY_SLAY_THE_SPIRE)
    category("Startup")

    val stripNetworkPermissions by booleanOption(
        key = "strip-network-permissions",
        default = true,
        title = "Remove network & Play Store permissions",
        description = "Strips INTERNET, network/Wi-Fi state, CHECK_LICENSE, and GMS/Play Store manifest queries.",
    )

    execute {
        OFFLINE_METHOD_STUBS.forEach { stub ->
            val method = findMutableMethod(
                classDescriptor = stub.classDescriptor,
                methodName = stub.name,
                parameterTypes = stub.params,
                returnType = stub.returnType,
            )
            method.addInstructions(0, stub.smali)
        }

        // Defense-in-depth in case PlayGamesSdk initialization or AutomaticGamesAuthenticator is ever invoked.
        val autoAuthClasses = app.morphe.patcher.patch.classDefByStrings(
            "AutomaticGamesAuthenticator",
            StringComparisonType.EQUALS,
        )
        autoAuthClasses.flatMap { classDef ->
            app.morphe.patcher.patch.mutableClassDefBy(classDef).methods.filter { method ->
                method.name == "onActivityCreated" &&
                    method.implementation?.instructions?.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                            "AutomaticGamesAuthenticator"
                    } == true
            }
        }.forEach { method ->
            method.addInstructions(0, "return-void")
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root

            if (stripNetworkPermissions != false) {
                root.children("uses-permission")
                    .filter { it.attribute("android:name") in OFFLINE_PERMISSIONS }
                    .forEach { it.remove() }

                root.children("queries").forEach { queries ->
                    queries.children("package")
                        .filter { it.attribute("android:name") in GMS_QUERY_PACKAGES }
                        .forEach { it.remove() }
                    if (queries.children.isEmpty()) {
                        queries.remove()
                    }
                }
            }

            val application = root.children("application").firstOrNull() ?: return@use

            application.children("meta-data")
                .filter { it.attribute("android:name") in PLAY_SERVICES_META_DATA }
                .forEach { it.remove() }

            listOf("provider", "activity", "service").forEach { tag ->
                application.children(tag)
                    .filter { it.attribute("android:name") in PLAY_SERVICES_COMPONENTS }
                    .forEach { it.remove() }
            }
        }
    }
}
