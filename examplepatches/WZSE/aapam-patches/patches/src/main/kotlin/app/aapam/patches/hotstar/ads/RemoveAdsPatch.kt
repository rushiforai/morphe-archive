package app.aapam.patches.hotstar.ads

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

private const val AAPAM_SETTINGS =
    "Lapp/aapam/extension/hotstar/AapamSettings;"
private const val AD_BREAK_INTERVENTION_SOURCE =
    "Lcom/hotstar/ui/model/feature/intervention/AdBreakInterventionSource;"
private const val COROUTINE_SINGLETONS =
    "Lkotlin/coroutines/intrinsics/CoroutineSingletons;"
private const val BILLBOARD_FRAGMENT =
    "Lcom/hotstar/page/landing/billboard/BillBoardFragment;"
private const val BILLBOARD_VIEW_MODEL =
    "Lcom/hotstar/page/landing/billboard/BillBoardViewModel;"
private const val BILLBOARD_ACTION_BASE =
    "Lcom/hotstar/page/landing/billboard/a;"
private const val HIDE_BILLBOARD_ACTION =
    "Lcom/hotstar/page/landing/billboard/a\$a;"

private val IS_REMOVE_ADS_ENABLED_REF = ImmutableMethodReference(
    AAPAM_SETTINGS,
    "isRemoveAdsEnabled",
    emptyList(),
    "Z",
)

private fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.prependIfRemoveAdsEnabled(
    body: List<BuilderInstruction>,
) {
    val impl = implementation!!
    val skipLabel = impl.newLabelForIndex(0)
    impl.addInstructions(
        0,
        buildList {
            add(BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, IS_REMOVE_ADS_ENABLED_REF))
            add(BuilderInstruction11x(Opcode.MOVE_RESULT, 0))
            add(BuilderInstruction21t(Opcode.IF_EQZ, 0, skipLabel))
            addAll(body)
        },
    )
}

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes video, live-match, and home-screen banner ads.",
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    category("Android TV")
    extendWith("extensions/extension.mpe")

    execute {
        val adMetaCtor = AdMetadataConstructorFingerprint.method
        val adMetaP0 = adMetaCtor.p0Register
        val adMetaBody = buildList {
            adMetaCtor.parameterTypes.forEachIndexed { idx, type ->
                val p = adMetaP0 + idx + 1
                when {
                    idx < 2 && type == "Z" -> add(BuilderInstruction11n(Opcode.CONST_4, p, 1))
                    idx < 5 && type == "Z" -> add(BuilderInstruction11n(Opcode.CONST_4, p, 0))
                    type == "Ljava/lang/String;" -> add(
                        BuilderInstruction21c(Opcode.CONST_STRING, p, ImmutableStringReference("")),
                    )
                }
            }
        }
        adMetaCtor.prependIfRemoveAdsEnabled(adMetaBody)

        WatchLiveAdsInitDataFingerprint.method.prependIfRemoveAdsEnabled(
            listOf(BuilderInstruction10x(Opcode.RETURN_VOID)),
        )
        WatchLiveAdsInitSgaiFingerprint.matchOrNull()?.method?.prependIfRemoveAdsEnabled(
            listOf(BuilderInstruction10x(Opcode.RETURN_VOID)),
        )

        val displayAdMethod = DisplayAdComposableFingerprint.method
        // Locate the boolean billboard-ad gate helper called right before "DisplayAd" without
        // hardcoding its R8-obfuscated class/method name.
        val displayAdInsns = displayAdMethod.instructions
        val displayAdStringIndex = displayAdInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.CONST_STRING &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "DisplayAd"
        }
        if (displayAdStringIndex > 0) {
            val gateRef = displayAdInsns.subList(0, displayAdStringIndex)
                .asReversed()
                .firstNotNullOfOrNull { insn ->
                    if (insn.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOfOrNull null
                    val ref = (insn as ReferenceInstruction).reference as? MethodReference
                    if (ref?.returnType == "Z" && ref.parameterTypes.size == 1) ref else null
                }
            if (gateRef != null) {
                mutableClassDefBy(gateRef.definingClass).methods
                    .first { it.name == gateRef.name && it.parameterTypes == gateRef.parameterTypes }
                    .prependIfRemoveAdsEnabled(
                        listOf(
                            BuilderInstruction11n(Opcode.CONST_4, 0, 0),
                            BuilderInstruction11x(Opcode.RETURN, 0),
                        ),
                    )
            }
        }
        // Collapse the billboard container (HideBillBoard(focusDown = true)) instead of leaving a
        // blank/black space when ads are blocked.
        val billboardFrag = mutableClassDefBy(BILLBOARD_FRAGMENT)
        val billboardVm = mutableClassDefBy(BILLBOARD_VIEW_MODEL)
        val getVmMethod = billboardFrag.methods.firstOrNull {
            it.returnType == BILLBOARD_VIEW_MODEL && it.parameterTypes.isEmpty()
        }
        val dispatchMethod = billboardVm.methods.firstOrNull {
            it.returnType == "V" && it.parameterTypes == listOf(BILLBOARD_ACTION_BASE)
        }
        if (getVmMethod != null && dispatchMethod != null) {
            val p0 = displayAdMethod.p0Register
            displayAdMethod.prependIfRemoveAdsEnabled(
                listOf(
                    BuilderInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        1,
                        p0,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(BILLBOARD_FRAGMENT, getVmMethod.name, emptyList(), BILLBOARD_VIEW_MODEL),
                    ),
                    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                    BuilderInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference(HIDE_BILLBOARD_ACTION)),
                    BuilderInstruction11n(Opcode.CONST_4, 2, 1),
                    BuilderInstruction35c(
                        Opcode.INVOKE_DIRECT,
                        2,
                        1,
                        2,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(HIDE_BILLBOARD_ACTION, "<init>", listOf("Z"), "V"),
                    ),
                    BuilderInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        2,
                        0,
                        1,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            BILLBOARD_VIEW_MODEL,
                            dispatchMethod.name,
                            listOf(BILLBOARD_ACTION_BASE),
                            "V",
                        ),
                    ),
                    BuilderInstruction10x(Opcode.RETURN_VOID),
                ),
            )
        } else {
            displayAdMethod.prependIfRemoveAdsEnabled(
                listOf(BuilderInstruction10x(Opcode.RETURN_VOID)),
            )
        }

        SgaiPrefetcherGetAdFingerprint.matchOrNull()?.method?.prependIfRemoveAdsEnabled(
            listOf(
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(
                        "Ljava/util/Collections;",
                        "emptyList",
                        emptyList(),
                        "Ljava/util/List;",
                    ),
                ),
                BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
            ),
        )

        LiveAdsManagerProcessFingerprint.matchOrNull()?.method?.let { method ->
            // Resolve the R8-renamed Kotlin Unit singleton field dynamically from the method's own
            // `sget-object` (where definingClass == type) instead of hardcoding Lkotlin/Unit;->a.
            val unitField = method.instructions.lastOrNull { insn ->
                if (insn.opcode != Opcode.SGET_OBJECT) return@lastOrNull false
                val ref = (insn as ReferenceInstruction).reference as? FieldReference ?: return@lastOrNull false
                ref.definingClass == ref.type && ref.definingClass != COROUTINE_SINGLETONS
            }?.let { (it as ReferenceInstruction).reference as FieldReference }

            if (unitField != null) {
                method.prependIfRemoveAdsEnabled(
                    listOf(
                        BuilderInstruction21c(
                            Opcode.SGET_OBJECT,
                            0,
                            ImmutableFieldReference(unitField.definingClass, unitField.name, unitField.type),
                        ),
                        BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                    ),
                )
            } else {
                method.prependIfRemoveAdsEnabled(
                    listOf(
                        BuilderInstruction11n(Opcode.CONST_4, 0, 0),
                        BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                    ),
                )
            }
        }

        // Force PauseAdManager state changes to treat playback as active when Remove ads is enabled,
        // canceling any pending pause-ad coroutine and preventing INSTREAM_DISPLAY requests.
        PauseAdStateChangeFingerprint.matchOrNull()?.method?.let { method ->
            method.prependIfRemoveAdsEnabled(
                listOf(BuilderInstruction11n(Opcode.CONST_4, method.p0Register + 1, 1)),
            )
        }

        val cuePoints = AdCuePointsConverterFingerprint.matchOrNull()?.method ?: return@execute
        val cueInsns = cuePoints.instructions
        val fetchIndex = cueInsns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == AD_BREAK_INTERVENTION_SOURCE && ref.name == "getCuePointsList"
        }
        if (fetchIndex >= 0) {
            val resultIndex = (fetchIndex + 1..minOf(fetchIndex + 3, cueInsns.lastIndex))
                .firstOrNull { cueInsns[it].opcode == Opcode.MOVE_RESULT_OBJECT }
            if (resultIndex != null) {
                val listRegister = cuePoints.getInstruction<OneRegisterInstruction>(resultIndex).registerA
                val maybeEmptyRef = ImmutableMethodReference(
                    AAPAM_SETTINGS,
                    "maybeEmptyList",
                    listOf("Ljava/util/List;"),
                    "Ljava/util/List;",
                )
                val invokeInsn = if (listRegister < 16) {
                    BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, listRegister, 0, 0, 0, 0, maybeEmptyRef)
                } else {
                    BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, listRegister, 1, maybeEmptyRef)
                }
                cuePoints.addInstructions(
                    resultIndex + 1,
                    listOf(
                        invokeInsn,
                        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, listRegister),
                    ),
                )
            }
        }
    }
}
