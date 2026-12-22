/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.copyids

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.pinedrama.interaction.sharesheet.ShareSnapshotFingerprint
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION = "Lapp/morphe/extension/pinedrama/interaction/CopyIds;"
private const val COPY_IDS = "Copy bio and IDs"
internal const val SIGNATURE_COMPONENT =
    "Lcom/ss/android/ugc/profile/platform/business/header/business/bio/business/signature/base/ProfileHeaderBaseSignatureComponent;"
internal const val TRANSLATED_SIGNATURE_COMPONENT =
    "Lcom/ss/android/ugc/profile/platform/business/header/business/bio/business/signature/base/ProfileHeaderSignatureTranslationComponent;"
internal const val TUX_TEXT_VIEW = "Lcom/bytedance/tux/input/TuxTextView;"
internal const val BASE_SHARE_PACKAGE = "Lcom/ss/android/ugc/aweme/share/base/model/BaseSharePackage;"

/** What the share sheet's action panel (X.0KJf on 48.2.3) names as it attaches. */
internal const val SHARE_PANEL_MARKER = "share_panel_action"

/** What the share sheet's apps panel (X.0KJp on 48.2.3) names as it attaches. */
internal const val SHARE_APPS_MARKER = "share_panel_channel"

/**
 * The one onAttachedToWindow that loads exactly [marker]: the share sheet's action panel for
 * [SHARE_PANEL_MARKER] and its apps panel for [SHARE_APPS_MARKER], each a FrameLayout. A profile's
 * sheet from Settings and privacy can come up with the apps panel alone.
 */
internal fun sharePanelAttach(classes: Iterable<ClassDef>, marker: String): Method {
    val candidates = classes.flatMap { classDef ->
        classDef.methods.filter { method ->
            method.name == "onAttachedToWindow" && method.returnType == "V" && method.parameterTypes.isEmpty() &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.implementation?.instructions?.any { it.getReference<StringReference>()?.string == marker } == true
        }.map { classDef to it }
    }
    val (owner, method) = candidates.singleOrNull()
        ?: throw PatchException("$COPY_IDS: expected one share panel attach naming $marker, found ${candidates.size}.")
    if (owner.superclass != "Landroid/widget/FrameLayout;") {
        throw PatchException("$COPY_IDS: the panel naming $marker is no longer a FrameLayout.")
    }
    return method
}

/**
 * The profile header's bio bind, handed the signature and its extra spans: `YP0` on 48.2.3. It's
 * the item's one public (String, List) method returning nothing.
 */
internal object BioBindFingerprint : Fingerprint(
    definingClass = SIGNATURE_COMPONENT,
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
)

/** The bio on someone else's profile, with PineDrama's translation: the sibling item's own bind (`YP0` on 48.2.3, final there). */
internal object TranslatedBioBindFingerprint : Fingerprint(
    definingClass = TRANSLATED_SIGNATURE_COMPONENT,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
)

/** The text view a bio bind draws the signature in: the first TuxTextView field of its own class it reads. */
internal fun Method.bioTextField(): FieldReference? = implementation?.instructions?.firstNotNullOfOrNull { instruction ->
    if (instruction.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
    instruction.getReference<FieldReference>()?.takeIf { it.type == TUX_TEXT_VIEW && it.definingClass == definingClass }
}

/** The registers a method's own parameters take, `this` included for an instance method. */
internal fun Method.parameterRegisters(): Int =
    (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.sumOf { type -> if (type.toString() == "J" || type.toString() == "D") 2 else 1 }

/** The share model builder's one BaseSharePackage field, the package the sheet is built from. */
internal fun ClassDef.sharePackageField(): Field? = fields.singleOrNull {
    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == BASE_SHARE_PACKAGE
}

@Suppress("unused")
val copyIdsPatch = bytecodePatch(
    name = "Copy bio and IDs",
    description = "Lets you long-press a bio to copy it, and adds share sheet buttons that copy a display name, " +
        "username, user ID or video ID. Starts off. Turn it on in HushPine settings > App.",
) {
    category("Interaction")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        listOf(BioBindFingerprint, TranslatedBioBindFingerprint).forEach { fingerprint ->
            fingerprint.method.apply {
                val bioText = bioTextField()
                    ?: throw PatchException("$COPY_IDS: $definingClass's bio bind reads no text view.")
                // p0 and p1 are copied down first, so a larger frame can't push them past v15.
                if (implementation!!.registerCount - parameterRegisters() < 2) {
                    throw PatchException("$COPY_IDS: $definingClass's bio bind has no two free registers.")
                }
                addInstructions(
                    0,
                    """
                        move-object/from16 v0, p0
                        iget-object v0, v0, $definingClass->${bioText.name}:$TUX_TEXT_VIEW
                        move-object/from16 v1, p1
                        invoke-static { v0, v1 }, $EXTENSION->onBio(Landroid/view/View;Ljava/lang/String;)V
                    """,
                )
            }
        }

        // The share model's constructor, before its super call: only p1, the builder, is read.
        ShareSnapshotFingerprint.method.apply {
            val builder = parameterTypes.single().toString()
            val packageField = classDefBy(builder).sharePackageField()
                ?: throw PatchException("$COPY_IDS: $builder holds no single BaseSharePackage.")
            if (implementation!!.registerCount - parameterRegisters() < 1) {
                throw PatchException("$COPY_IDS: the share model has no free register.")
            }
            addInstructions(
                0,
                """
                    move-object/from16 v0, p1
                    iget-object v0, v0, $builder->${packageField.name}:$BASE_SHARE_PACKAGE
                    invoke-static { v0 }, $EXTENSION->onSharePackage(Ljava/lang/Object;)V
                """,
            )
        }

        // 48.2.3 carries no LIVE profile card (no livesdk/profile classes), so the two share
        // panels are the only places the buttons go.
        listOf(SHARE_PANEL_MARKER to "onSharePanel", SHARE_APPS_MARKER to "onAppsPanel").forEach { (marker, hook) ->
            val panel = sharePanelAttach(classDefByStrings(marker), marker)
            mutableClassDefBy(panel.definingClass).findMutableMethodOf(panel).addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $EXTENSION->$hook(Landroid/view/View;)V",
            )
        }

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableCopyIds()V",
        )
    }
}
