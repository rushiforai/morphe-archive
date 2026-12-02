package app.yologurt.patches.vivaldi.search

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val SERVICE_CLASS = "Lorg/chromium/components/search_engines/TemplateUrlService;"
private const val TEMPLATE_URL_CLASS = "Lorg/chromium/components/search_engines/TemplateUrl;"
private const val ADD_METHOD = "patch_addDuckDuckNo"
private const val CHECK_METHOD = "patch_checkDuckDuckNo"
private const val CHECKED_FIELD = "patch_duckDuckNoChecked"
private const val BUSY_FIELD = "patch_duckDuckNoBusy"

private const val ENGINE_NAME = "DuckDuckNo"
private const val ENGINE_KEYWORD = "n"
private const val ENGINE_URL = "https://noai.duckduckgo.com/?q=%s"

// Default search engine types, as used by the "Set as Default Search" checkbox.
private const val DEFAULT_TYPE_NORMAL = 1
private const val DEFAULT_TYPE_PRIVATE = 2

/**
 * The "Add" button of the Add Search Engine screen in Settings, which saves a custom engine with a native call.
 * (Another add dialog makes the same call, so the Settings screen is required to tell them apart.)
 */
internal object AddSearchEngineButtonFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        fieldAccess(definingClass = "Lorg/vivaldi/browser/preferences/search_engines/VivaldiCustomSearchEnginePreference;"),
        methodCall(
            definingClass = "LJ/N;",
            parameters = listOf("J") + List(8) { "Ljava/lang/Object;" },
            returnType = "V",
        ),
    )
)

@Suppress("unused")
val addDuckDuckNoPatch = patch(
    name = "Add DuckDuckGo No AI search",
    description = "Adds noai.duckduckgo.com as \"DuckDuckNo\" (nickname \"n\") with an option to set as default search.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)
    category("Other")

    val setDefaultOption = booleanOption(
        key = "setAsDefault",
        default = true,
        title = "Set as default",
        description = "Makes $ENGINE_NAME the default search engine, in normal and private tabs. " +
            "Turn off to only add it to the list.",
    )

    execute {
        val setDefault = setDefaultOption.value == true

        // The native call that saves a custom search engine.
        val addCall = AddSearchEngineButtonFingerprint.let {
            val instruction = it.method.implementation!!.instructions.elementAt(it.instructionMatches.last().index)
            (instruction as ReferenceInstruction).reference as MethodReference
        }

        // The native call the Add button uses to convert the URL ("%s" to the stored format) first,
        // and the number that selects that conversion.
        val (convertCall, convertNumber) = AddSearchEngineButtonFingerprint.let {
            val instructions = it.method.implementation!!.instructions.toList()
            val index = instructions.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                instruction.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == "LJ/N;" &&
                    ref.returnType == "Ljava/lang/Object;" &&
                    ref.parameterTypes.map(CharSequence::toString) ==
                    listOf("I", "J", "Ljava/lang/Object;", "Ljava/lang/Object;")
            }
            if (index < 0) throw PatchException("Could not find how the Add button converts the URL")
            val call = instructions[index] as FiveRegisterInstruction
            val number = (index - 1 downTo maxOf(0, index - 8)).map { i -> instructions[i] }.firstNotNullOfOrNull { i ->
                if ((i as? OneRegisterInstruction)?.registerA == call.registerC) (i as? WideLiteralInstruction)?.wideLiteral else null
            } ?: throw PatchException("Could not find the URL conversion number")
            (call as ReferenceInstruction).reference as MethodReference to number
        }

        val service = mutableClassDefBy(SERVICE_CLASS)

        // The native pointer, the list of engines, and the method that sets a default engine.
        val nativePointer = service.fields.singleOrNull { it.type == "J" && !AccessFlags.STATIC.isSet(it.accessFlags) }
            ?: throw PatchException("Could not find the search engine service pointer")
        val getEngines = service.methods.singleOrNull {
            it.returnType == "Ljava/util/ArrayList;" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Could not find the list of search engines")
        val setDefaultEngine = service.methods.singleOrNull {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;")
        } ?: throw PatchException("Could not find how the default search engine is set")

        // The keyword (nickname) getter is the first thing TemplateUrl.toString() reads.
        val getKeyword = classDefBy(TEMPLATE_URL_CLASS).methods.first { it.name == "toString" }
            .implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull { it.definingClass == TEMPLATE_URL_CLASS && it.returnType == "Ljava/lang/String;" }
            ?: throw PatchException("Could not find the search engine nickname getter")

        val setDefaultSmali = if (setDefault) {
            """
                const/4 v0, $DEFAULT_TYPE_NORMAL
                const-string v1, "$ENGINE_KEYWORD"
                invoke-virtual { p0, v0, v1 }, $setDefaultEngine
                const/4 v0, $DEFAULT_TYPE_PRIVATE
                invoke-virtual { p0, v0, v1 }, $setDefaultEngine
            """
        } else ""

        // Adds the engine unless one with the same nickname already exists, so it is only added once
        // and is not added back (or made default again) after you change or delete it.
        service.methods.add(
            ImmutableMethod(
                SERVICE_CLASS,
                ADD_METHOD,
                listOf(ImmutableMethodParameter(SERVICE_CLASS, null, null)),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(15),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-virtual { p0 }, $getEngines
                        move-result-object v0
                        invoke-virtual { v0 }, Ljava/util/ArrayList;->size()I
                        move-result v1
                        const/4 v2, 0x0
                        :loop
                        if-ge v2, v1, :add
                        invoke-virtual { v0, v2 }, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
                        move-result-object v3
                        check-cast v3, $TEMPLATE_URL_CLASS
                        invoke-virtual { v3 }, $getKeyword
                        move-result-object v3
                        const-string v4, "$ENGINE_KEYWORD"
                        invoke-virtual { v4, v3 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                        move-result v3
                        if-nez v3, :done
                        add-int/lit8 v2, v2, 0x1
                        goto :loop
                        :add
                        iget-wide v4, p0, $nativePointer
                        move-object v6, p0
                        const-string v7, "$ENGINE_NAME"
                        const-string v8, "$ENGINE_KEYWORD"
                        const-string v9, "$ENGINE_URL"
                        const/16 v10, $convertNumber
                        invoke-static { v10, v4, v5, v6, v9 }, $convertCall
                        move-result-object v9
                        check-cast v9, Ljava/lang/String;
                        const-string v10, ""
                        const-string v11, ""
                        const-string v12, ""
                        const-string v13, ""
                        invoke-static/range { v4 .. v13 }, $addCall
                        $setDefaultSmali
                        :done
                        return-void
                    """
                )
            }
        )

        // Run it the first time the service reports it is loaded. Vivaldi checks this whenever it needs
        // search engine info (like the default engine's name in the address bar). The load notice is not
        // used, because it is never sent when the engines finished loading before Vivaldi started listening.
        val isLoaded = run {
            // isLoaded is the check that "run when loaded" (the only method taking a Runnable) does first.
            val runWhenLoaded = service.methods.singleOrNull { m ->
                m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Runnable;")
            } ?: throw PatchException("Could not find run when loaded")
            runWhenLoaded.implementation!!.instructions
                .mapNotNull { i -> (i as? ReferenceInstruction)?.reference as? MethodReference }
                .firstOrNull { ref -> ref.definingClass == SERVICE_CLASS && ref.returnType == "Z" && ref.parameterTypes.isEmpty() }
                ?: throw PatchException("Could not find isLoaded")
        }

        listOf(CHECKED_FIELD, BUSY_FIELD).forEach { name ->
            service.fields.add(
                ImmutableField(
                    SERVICE_CLASS, name, "Z",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null, null, null,
                ).toMutable()
            )
        }

        service.methods.add(
            ImmutableMethod(
                SERVICE_CLASS,
                CHECK_METHOD,
                listOf(ImmutableMethodParameter(SERVICE_CLASS, null, null)),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        sget-boolean v0, $SERVICE_CLASS->$BUSY_FIELD:Z
                        if-nez v0, :end
                        sget-boolean v0, $SERVICE_CLASS->$CHECKED_FIELD:Z
                        if-nez v0, :end
                        const/4 v0, 0x1
                        sput-boolean v0, $SERVICE_CLASS->$BUSY_FIELD:Z
                        invoke-virtual { p0 }, $isLoaded
                        move-result v1
                        if-eqz v1, :clear
                        sput-boolean v0, $SERVICE_CLASS->$CHECKED_FIELD:Z
                        invoke-static { p0 }, $SERVICE_CLASS->$ADD_METHOD($SERVICE_CLASS)V
                        :clear
                        const/4 v0, 0x0
                        sput-boolean v0, $SERVICE_CLASS->$BUSY_FIELD:Z
                        :end
                        return-void
                    """
                )
            }
        )

        // First instruction, while p0 still holds the service.
        service.methods.first { it.name == isLoaded.name && it.returnType == "Z" && it.parameterTypes.isEmpty() }
            .addInstructions(0, "invoke-static { p0 }, $SERVICE_CLASS->$CHECK_METHOD($SERVICE_CLASS)V")
    }
}
