package app.template.patches.niagara

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.getReference
import app.template.patches.shared.Constants.COMPATIBILITY_NIAGARA
import app.template.patches.shared.addComponent
import app.template.patches.shared.allowPackageVisibility
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val EXTENSION = "Lapp/template/extension/niagara/NiagaraWeatherBridge;"
private const val REPOSITORY_INTERFACE = "Lapp/template/extension/niagara/WeatherRepositoryBridge;"
private const val NO_WEATHER_EXCEPTION = "Lbitpit/launcher/weather/NoWeatherDataException;"
private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"

// Shared with the WeatherMaster patch through the extension (BridgeConstants.java).
private const val RECEIVER_CLASS = "app.template.extension.niagara.WeatherUpdateReceiver"
private const val ACTION_WEATHER_UPDATED = "app.template.extension.bridge.action.WEATHER_UPDATED"
private val WEATHERMASTER_PACKAGES = listOf(
    "com.pranshulgg.weather_master_app",
    "com.pranshulgg.weather_master",
)

@Suppress("unused")
val weatherMasterWeatherPatch = patch(
    name = "WeatherMaster weather source",
    description = "Takes the at-a-glance weather from the patched WeatherMaster app instead of " +
        "Niagara's own weather service, so no Niagara account is needed. Niagara pulls " +
        "when the agenda is tapped and whenever WeatherMaster broadcasts new data. " +
        "Requires the \"WeatherMaster weather broadcast\" patch applied to WeatherMaster.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    extendWith("extensions/extension.mpe")

    execute {
        // Broadcast receiver, and visibility of WeatherMaster for binding to its service.
        document("AndroidManifest.xml").use { manifest ->
            manifest.addComponent(
                tag = "receiver",
                className = RECEIVER_CLASS,
                exported = true,
                actions = listOf(ACTION_WEATHER_UPDATED),
            )
            WEATHERMASTER_PACKAGES.forEach { manifest.allowPackageVisibility(it) }
        }

        // The weather settings credit reads "Powered by <open_weather>". Name the real source.
        // It is cosmetic, so a Niagara version without this resource is left alone.
        document("res/values/strings.xml").use { strings ->
            val nodes = strings.getElementsByTagName("string")
            for (i in 0 until nodes.length) {
                val node = nodes.item(i)
                if ((node as? Element)?.getAttribute("name") == "open_weather") {
                    node.textContent = "WeatherMaster"
                }
            }
        }

        val refreshMethod = WeatherRefreshFingerprint.originalMethod
        val repository = WeatherRefreshFingerprint.classDef
        val repositoryType = repository.type

        val nextRefreshField = nextRefreshTimeField(refreshMethod, repositoryType)
        val contextField = repository.fields.firstOrNull { it.type == CONTEXT }
            ?: throw PatchException("Context field not found on $repositoryType")

        // Let the extension register the repository instance. In the constructor, `this` is
        // only guaranteed to be in p0 right after the super constructor call: the optimizer
        // reuses the register for other values before the constructor returns.
        repository.methods.filter { it.name == "<init>" }.forEach { constructor ->
            val superCall = constructor.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT &&
                    it.getReference<MethodReference>()?.name == "<init>"
            }
            if (superCall < 0) throw PatchException("Repository constructor has no super call")
            constructor.addInstructions(
                superCall + 1,
                "invoke-static { p0 }, $EXTENSION->onRepositoryCreated(Ljava/lang/Object;)V"
            )
        }

        // The refresh method runs regularly and always has `this` in p0 on entry, so register
        // the instance there too, in case the process created the repository before the hook.
        WeatherRefreshFingerprint.method.addInstructions(
            0,
            """
                iget-object t0, p0, $repositoryType->${contextField.name}:$CONTEXT
                invoke-static { p0, t0 }, $EXTENSION->onRepositoryCreated(Ljava/lang/Object;$CONTEXT)V
            """
        )

        // Redirect the fetch coroutine to the extension.
        val fetchMethod = WeatherFetchFingerprint.method
        val fetchClass = fetchMethod.definingClass
        val fetchInstructions = fetchMethod.instructions.toList()

        val (repositoryIndex, repositoryCapture) = captureField(fetchMethod, fetchInstructions, repositoryType)

        val calls = fetchInstructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .mapNotNull { it.getReference<MethodReference>() }
            .filter { it.definingClass == repositoryType }
        val parse = calls.firstOrNull {
            it.parameterTypes.map(CharSequence::toString) == listOf(STRING, "J")
        } ?: throw PatchException("Weather parse method not found in $fetchClass")
        val cache = calls.firstOrNull {
            it.parameterTypes.map(CharSequence::toString) == listOf(STRING) && it.returnType == "V"
        } ?: throw PatchException("Weather cache method not found in $fetchClass")

        // Fail early with a clear message if the exception Niagara throws for "no data" moved.
        classDefBy(NO_WEATHER_EXCEPTION)

        // WeatherMaster pushes: reset the "next refresh allowed" time and run Niagara's own
        // refresh, which then fetches through the hook below.
        repository.addPatchInterface(
            REPOSITORY_INTERFACE,
            "patch_refreshNow",
            """
                const-wide/16 v0, 0x0
                iput-wide v0, p0, $repositoryType->${nextRefreshField.name}:J
                invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                move-result-wide v0
                const/4 v2, 0x1
                invoke-virtual { p0, v2, v0, v1 }, $repositoryType->${refreshMethod.name}(ZJ)V
                return-void
            """
        )

        // The method that stores a fetched result: it takes the result object, records it,
        // schedules the next refresh and tells the home screen and the agenda to redraw. It is
        // the only (Object)V method of the repository that writes the next refresh time.
        val store = repository.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                method.implementation != null &&
                method.instructions.any {
                    it.opcode == Opcode.IPUT_WIDE &&
                        it.getReference<FieldReference>()?.name == nextRefreshField.name
                }
        } ?: throw PatchException("Weather store method not found on $repositoryType")

        // WeatherMaster pushes data: run the tail of Niagara's own fetch with it (parse, cache,
        // store), which includes the redraw, without waiting for or depending on a refresh job.
        repository.addPatchInterface(
            REPOSITORY_INTERFACE,
            "patch_applyWeather",
            """
                invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                move-result-wide v0
                invoke-virtual { p0, p1, v0, v1 }, ${methodSmali(parse)}
                move-result-object v2
                invoke-virtual { p0, p1 }, ${methodSmali(cache)}
                invoke-virtual { p0, v2 }, $repositoryType->${store.name}(Ljava/lang/Object;)V
                return-void
            """
        )

        fetchMethod.addInstructions(
            repositoryIndex,
            """
                iget-object t0, p0, ${fieldSmali(repositoryCapture)}
                check-cast t0, $repositoryType
                iget-object t1, t0, $repositoryType->${contextField.name}:$CONTEXT
                invoke-static { t1 }, $EXTENSION->pull($CONTEXT)$STRING
                move-result-object t1
                if-nez t1, :pulled
                const-string t1, "WeatherMaster data unavailable"
                new-instance t2, $NO_WEATHER_EXCEPTION
                const/4 t3, 0x6
                const/4 t4, 0x0
                invoke-direct { t2, t3, t4, t1 }, $NO_WEATHER_EXCEPTION-><init>(ILjava/lang/Exception;$STRING)V
                throw t2
                :pulled
                invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                move-result-wide t2
                invoke-virtual { t0, t1, t2, t3 }, ${methodSmali(parse)}
                move-result-object t2
                invoke-virtual { t0, t1 }, ${methodSmali(cache)}
                return-object t2
            """
        )
    }
}

/**
 * The refresh method compares the current time against the time the next refresh is allowed
 * (an instance long field), right after loading it: iget-wide, then cmp-long.
 */
private fun nextRefreshTimeField(refresh: Method, repositoryType: String): FieldReference {
    val instructions = refresh.instructions.toList()
    for (i in 0 until instructions.size - 1) {
        if (instructions[i].opcode != Opcode.IGET_WIDE) continue
        if (instructions[i + 1].opcode != Opcode.CMP_LONG) continue
        val field = instructions[i].getReference<FieldReference>() ?: continue
        if (field.definingClass == repositoryType) return field
    }
    throw PatchException("Next refresh time field not found in ${refresh.name}")
}

/**
 * Finds where the coroutine loads the weather repository from one of its own fields:
 * an iget-object directly followed by a check-cast to the repository type.
 */
private fun captureField(
    method: Method,
    instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
    type: String
): Pair<Int, FieldReference> {
    for (i in 0 until instructions.size - 1) {
        if (instructions[i].opcode != Opcode.IGET_OBJECT) continue
        if (instructions[i + 1].opcode != Opcode.CHECK_CAST) continue
        val field = instructions[i].getReference<FieldReference>() ?: continue
        if (field.definingClass != method.definingClass) continue
        if (instructions[i + 1].getReference<TypeReference>()?.type != type) continue
        return i to field
    }
    throw PatchException("Weather repository field not found in ${method.definingClass}")
}

private fun fieldSmali(field: FieldReference) = "${field.definingClass}->${field.name}:${field.type}"

private fun methodSmali(method: MethodReference) =
    "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
