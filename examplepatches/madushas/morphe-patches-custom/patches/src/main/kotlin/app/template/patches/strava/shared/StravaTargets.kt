package app.template.patches.strava.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

internal data class StravaMethodTarget(
    val classDef: ClassDef,
    val method: Method,
)

internal data class StravaMethodSpec(
    val classType: String,
    val name: String,
    val returnType: String,
    val parameterTypes: List<String>,
)

internal fun <T> requireExactlyOne(
    label: String,
    matches: List<T>,
): T {
    if (matches.size != 1) {
        throw PatchException(
            "$label resolved to ${matches.size} matches; expected exactly one.",
        )
    }
    return matches.single()
}

internal fun findStravaMethodMatches(
    classDefs: Iterable<ClassDef>,
    specs: List<StravaMethodSpec>,
): List<Pair<ClassDef, Method>> {
    val matches = ArrayList<Pair<ClassDef, Method>>()

    classDefs.forEach { classDef ->
        val classSpecs = specs.filter { it.classType == classDef.type }
        if (classSpecs.isEmpty()) return@forEach

        classDef.methods.forEach { method ->
            val matchesSpec = classSpecs.any { spec ->
                method.name == spec.name &&
                    method.returnType == spec.returnType &&
                    method.parameterTypes == spec.parameterTypes
            }
            if (matchesSpec) matches += classDef to method
        }
    }

    return matches
}

internal fun BytecodePatchContext.resolveStravaMethod(
    label: String,
    specs: List<StravaMethodSpec>,
): StravaMethodTarget {
    val matches = ArrayList<Pair<ClassDef, Method>>()

    classDefForEach { classDef ->
        matches += findStravaMethodMatches(listOf(classDef), specs)
    }

    val (classDef, method) = requireExactlyOne(label, matches)
    return StravaMethodTarget(classDef, method)
}

internal fun BytecodePatchContext.resolveStravaMethod(
    label: String,
    vararg specs: StravaMethodSpec,
): StravaMethodTarget = resolveStravaMethod(label, specs.toList())

internal fun BytecodePatchContext.mutableStravaMethod(
    target: StravaMethodTarget,
): MutableMethod {
    val mutable = mutableClassDefBy(target.classDef).methods.firstOrNull {
        it.name == target.method.name &&
            it.returnType == target.method.returnType &&
            it.parameterTypes == target.method.parameterTypes
    } ?: throw PatchException(
        "Resolved Strava method ${target.classDef.type}->${target.method.name} disappeared.",
    )
    return mutable
}

internal data class StravaFieldTarget(
    val classDef: ClassDef,
    val field: Field,
)

internal fun BytecodePatchContext.resolveStravaField(
    label: String,
    classTypes: Set<String>,
    fieldName: String,
    fieldType: String,
): StravaFieldTarget {
    val matches = ArrayList<Pair<ClassDef, Field>>()

    classDefForEach { classDef ->
        if (classDef.type !in classTypes) return@classDefForEach
        classDef.fields.forEach { field ->
            if (field.name == fieldName && field.type == fieldType) {
                matches += classDef to field
            }
        }
    }

    if (matches.size != 1) {
        throw PatchException(
            "$label resolved to ${matches.size} fields; expected exactly one.",
        )
    }

    val (classDef, field) = matches.single()
    return StravaFieldTarget(classDef, field)
}

internal data class StravaStaticSelfFieldTarget(
    val classDef: ClassDef,
    val field: Field,
)

internal fun findStravaStaticSelfFieldMatches(
    classDefs: Iterable<ClassDef>,
    classTypes: Set<String>,
    literal: String,
): List<Pair<ClassDef, Field>> {
    val matches = ArrayList<Pair<ClassDef, Field>>()

    classDefs.forEach { classDef ->
        if (classDef.type !in classTypes) return@forEach
        val containsLiteral = classDef.methods.any { method ->
            method.implementation?.instructions?.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference is StringReference &&
                    (instruction.reference as StringReference).string == literal
            } == true
        }
        if (!containsLiteral) return@forEach

        classDef.fields
            .filter { field ->
                field.name == "a" &&
                    field.type == classDef.type &&
                    AccessFlags.STATIC.isSet(field.accessFlags)
            }
            .forEach { field -> matches += classDef to field }
    }

    return matches
}

internal fun BytecodePatchContext.resolveStravaStaticSelfFieldWithLiteral(
    label: String,
    classTypes: Set<String>,
    literal: String,
): StravaStaticSelfFieldTarget {
    val matches = ArrayList<Pair<ClassDef, Field>>()

    classDefForEach { classDef ->
        matches += findStravaStaticSelfFieldMatches(
            classDefs = listOf(classDef),
            classTypes = classTypes,
            literal = literal,
        )
    }

    val (classDef, field) = requireExactlyOne(label, matches)
    return StravaStaticSelfFieldTarget(classDef, field)
}

internal object StravaTargets {
    // Names per version (same modular dispatcher, different R8 session):
    //   486.9 / 486.11 — Lhts;    490.15 — Lq0u;    494.14 — Lduu;
    val dispatcher = listOf(
        StravaMethodSpec(
            "Lhts;",
            "a",
            "Lcom/strava/modularframework/data/Module;",
            listOf("Lcom/strava/modularframework/data/GenericLayoutModule;"),
        ),
        StravaMethodSpec(
            "Lq0u;",
            "a",
            "Lcom/strava/modularframework/data/Module;",
            listOf("Lcom/strava/modularframework/data/GenericLayoutModule;"),
        ),
        StravaMethodSpec(
            "Lduu;",
            "a",
            "Lcom/strava/modularframework/data/Module;",
            listOf("Lcom/strava/modularframework/data/GenericLayoutModule;"),
        ),
    )

    // Maps "Explore anywhere with confidence" card: a Compose renderer on
    // 486.x/490.15. In 494.14 the inline card is GONE (the
    // maps_data_peek_title/subtitle resources ship but no class references
    // them) — the maps data peek moved into the view-based
    // com/strava/mapstab/view/bottomSheets/u suggested-routes sheet, which has
    // no equivalent single-method renderer to gate safely. The anchor
    // therefore deliberately stays 490.15-only: on 494.14 the resolution path
    // fails closed ("resolved to 0 matches") instead of pointing at a class
    // that no longer carries the method. See docs/strava.md.
    val mapsRenderer = listOf(
        StravaMethodSpec(
            "Lrl60;",
            "d",
            "V",
            listOf(
                "I",
                "Ljos;",
                "Landroidx/compose/runtime/a;",
                "Lkotlin/jvm/functions/Function0;",
                "Z",
            ),
        ),
        StravaMethodSpec(
            "Lh680;",
            "d",
            "V",
            listOf(
                "I",
                "Lnut;",
                "Landroidx/compose/runtime/a;",
                "Lkotlin/jvm/functions/Function0;",
                "Z",
            ),
        ),
    )

    // Subscription bottom-sheet upsells — one chokepoint per version:
    //   486.9 / 486.11 — Lww4;    490.15 — Lh95;    494.14 — Lla5;
    val upsellSheet = listOf(
        StravaMethodSpec(
            "Lww4;",
            "a",
            "V",
            listOf(
                "Landroidx/fragment/app/FragmentManager;",
                "Lcom/strava/subscriptions/data/models/SubscriptionsUpsellLocation;",
            ),
        ),
        StravaMethodSpec(
            "Lh95;",
            "a",
            "V",
            listOf(
                "Landroidx/fragment/app/FragmentManager;",
                "Lcom/strava/subscriptions/data/models/SubscriptionsUpsellLocation;",
            ),
        ),
        StravaMethodSpec(
            "Lla5;",
            "a",
            "V",
            listOf(
                "Landroidx/fragment/app/FragmentManager;",
                "Lcom/strava/subscriptions/data/models/SubscriptionsUpsellLocation;",
            ),
        ),
    )

    // Settings "Subscriptions" section — renderer, header and the per-section
    // caller lambda. 494.14 moved the whole screen family to a new class
    // (bu50) and a new lambda (gt50); the section model is the non-obfuscated
    // com/strava/settings/view/settings/c$b$a.
    val settingsRenderer = listOf(
        StravaMethodSpec(
            "Lpr5;",
            "a",
            "V",
            listOf(
                "Lky20;",
                "Ljos;",
                "Lkotlin/jvm/functions/Function0;",
                "Landroidx/compose/runtime/a;",
                "I",
            ),
        ),
        StravaMethodSpec(
            "Lm46;",
            "a",
            "V",
            listOf(
                "Lmf40;",
                "Lnut;",
                "Lkotlin/jvm/functions/Function0;",
                "Landroidx/compose/runtime/a;",
                "I",
            ),
        ),
        StravaMethodSpec(
            "Lbu50;",
            "e",
            "V",
            listOf(
                "Lkotlin/jvm/functions/Function0;",
                "Lcom/strava/settings/view/settings/c\$b\$a;",
                "Ldou;",
                "Landroidx/compose/runtime/a;",
                "I",
            ),
        ),
    )

    val settingsCaller = listOf(
        StravaMethodSpec(
            "Lb130;",
            "invoke",
            "Ljava/lang/Object;",
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
        ),
        StravaMethodSpec(
            "Lki40;",
            "invoke",
            "Ljava/lang/Object;",
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
        ),
        StravaMethodSpec(
            "Lgt50;",
            "invoke",
            "Ljava/lang/Object;",
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
        ),
    )

    val settingsHeader = listOf(
        StravaMethodSpec(
            "Le130;",
            "i",
            "V",
            listOf("I", "Ljos;", "Landroidx/compose/runtime/a;", "Ljava/lang/String;"),
        ),
        StravaMethodSpec(
            "Loi40;",
            "i",
            "V",
            listOf("I", "Lnut;", "Landroidx/compose/runtime/a;", "Ljava/lang/String;"),
        ),
        StravaMethodSpec(
            "Lbu50;",
            "i",
            "V",
            listOf("I", "Ldou;", "Landroidx/compose/runtime/a;", "Ljava/lang/String;"),
        ),
    )

    // The modular-UI StackViewHolder bindView. The second parameter is the
    // module's own event-sender wrapper, renamed each release:
    //   486.x — Lx1g;    490.15 — Ldlg;    494.14 — Lbvg;
    val viewHolder = listOf(
        StravaMethodSpec(
            "Ldss;",
            "bindView",
            "V",
            listOf("Lcom/strava/modularframework/data/Module;", "Lx1g;"),
        ),
        StravaMethodSpec(
            "Lmzt;",
            "bindView",
            "V",
            listOf("Lcom/strava/modularframework/data/Module;", "Ldlg;"),
        ),
        StravaMethodSpec(
            "Lzsu;",
            "bindView",
            "V",
            listOf("Lcom/strava/modularframework/data/Module;", "Lbvg;"),
        ),
    )

    // The data-peek "Performance Predictions" Rive card (the static preview;
    // the live server banner is RaceBannerRepositoryImpl):
    //   486.x — Lfg60;.c    490.15 — Lw080;.c    494.14 — Lse90;.c
    // All three render the same Rive text ("Performance Predictions",
    // "sm-performance-predictions") and take the release's Compose
    // ui-node interface as the first parameter (Ljos; → Lnut; → Ldou;).
    val predictionsRenderer = listOf(
        StravaMethodSpec(
            "Lfg60;",
            "c",
            "V",
            listOf("Ljos;", "Landroidx/compose/runtime/a;", "I"),
        ),
        StravaMethodSpec(
            "Lw080;",
            "c",
            "V",
            listOf("Lnut;", "Landroidx/compose/runtime/a;", "I"),
        ),
        StravaMethodSpec(
            "Lse90;",
            "c",
            "V",
            listOf("Ldou;", "Landroidx/compose/runtime/a;", "I"),
        ),
    )

    // Concrete Room DAO impl of the analytics-event interface; the DTO is the
    // AnalyticsEventEntry entity:
    //   486.x — Lwy0;.c(Lnz0;)    490.15 — Lxa1;.c(Lnb1;)    494.14 — Lhc1;.c(Lyc1;)
    val telemetryDao = listOf(
        StravaMethodSpec("Lwy0;", "c", "V", listOf("Lnz0;")),
        StravaMethodSpec("Lxa1;", "c", "V", listOf("Lnb1;")),
        StravaMethodSpec("Lhc1;", "c", "V", listOf("Lyc1;")),
    )

    // Snowplow Android tracker, R8-shrunk. The Emitter class is anchored by its
    // stable library log literals ("Shutting down emitter.", "Emitter created
    // successfully!", "Emitter paused."), and the event-accept method is the one
    // that carries the tracker event type and logs "Emitter paused." — no-op'ing
    // it means events never enter the emitter database and nothing is ever sent.
    // Names per version (same library code, different R8 session):
    //   486.9 / 486.11 — zwe.a(Lkpt;)V
    //   490.15         — wff.a(Lhxu;)V
    //   494.14         — bpf.a(Lerv;)V
    val snowplowEmitterAccept = listOf(
        StravaMethodSpec("Lzwe;", "a", "V", listOf("Lkpt;")),
        StravaMethodSpec("Lwff;", "a", "V", listOf("Lhxu;")),
        StravaMethodSpec("Lbpf;", "a", "V", listOf("Lerv;")),
    )

    // The modular-UI "print module data to logcat" debug flag: a holder class
    // with one public static boolean `a`, read (sget-boolean) by the modular
    // ViewHolder's bindView:
    //   486.x — Lpss;    490.15 — Lyzt;    494.14 — Lltu;
    val loggerFieldClasses = setOf("Lpss;", "Lyzt;", "Lltu;")
    // The kotlinx-coroutines COROUTINE_SUSPENDED enum class, anchored by its
    // static self-typed field `a` plus the enum literal:
    //   486.x — Lcmb;    490.15 — Lc4c;    494.14 — Lqbc;
    val coroutineMarkerClasses = setOf("Lcmb;", "Lc4c;", "Lqbc;")

    // Application.onCreate is the one method that runs in every process start,
    // so it is where a value the Morphe side owns gets mirrored into the app's
    // own preferences. The class name is not obfuscated.
    val applicationOnCreate = listOf(
        StravaMethodSpec(
            "Lcom/strava/StravaApplication;",
            "onCreate",
            "V",
            emptyList(),
        ),
    )

    // The single read path for every server-driven feature switch:
    //   486.x / 490.15 — Lcdh;.d(Ladh;)Z
    //   494.14         — Ljoh;.d(Lgoh;)Z
    //   = prefs.getBoolean("StravaFeature." + switch.a(), switch.b())
    // Wrapping this method is what makes an override survive Strava's own
    // feature-flag sync (defpackage/kdh copies the server's booleans straight
    // back into the same keys). The manager's SharedPreferences field and the
    // switch interface are resolved from this method's own class at patch
    // time — see FeatureSwitchOverridesPatch.
    val featureSwitchRead = listOf(
        StravaMethodSpec("Lcdh;", "d", "Z", listOf("Ladh;")),
        StravaMethodSpec("Ljoh;", "d", "Z", listOf("Lgoh;")),
    )

    // Non-obfuscated class; only the suspend-flow parameter type is renamed:
    //   486.x — Lahb;    490.15 — Lnyb;    494.14 — Lz5c;
    val raceRepository = listOf(
        StravaMethodSpec(
            "Lcom/strava/performancepredictions/data/RaceBannerRepositoryImpl;",
            "getSuggestedRaces",
            "Ljava/lang/Object;",
            listOf("Lahb;"),
        ),
        StravaMethodSpec(
            "Lcom/strava/performancepredictions/data/RaceBannerRepositoryImpl;",
            "getSuggestedRaces",
            "Ljava/lang/Object;",
            listOf("Lnyb;"),
        ),
        StravaMethodSpec(
            "Lcom/strava/performancepredictions/data/RaceBannerRepositoryImpl;",
            "getSuggestedRaces",
            "Ljava/lang/Object;",
            listOf("Lz5c;"),
        ),
    )
}
