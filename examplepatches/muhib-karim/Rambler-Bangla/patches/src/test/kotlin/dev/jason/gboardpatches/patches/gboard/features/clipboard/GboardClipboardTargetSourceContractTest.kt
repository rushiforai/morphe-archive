package dev.jason.gboardpatches.patches.gboard.features.clipboard

import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertThrows
import org.junit.Test

class GboardClipboardTargetSourceContractTest {
    @Test
    fun `production is target-only exact 1853 with pure runtime reads`() {
        validate(loadSources())
    }

    @Test
    fun `old token wrong member signature and missing target mutations fail`() {
        val stock = loadSources()
        listOf(
            "Lfpn;" to "Leun;", "Lfqx;" to "Levu;", "Lfqn;" to "Levn;", "Lkr;" to "Lkl;",
            "installClipboard1853GridAdapter(this)" to "", "0x7f14091c" to "0x7f14094c",
            "\"fpk\"" to "\"euk\"", "\"fpm\"" to "\"eum\"", "receiver.getClass(), \"z\"" to "receiver.getClass(), \"y\"",
            "expectedRecent != currentRecent" to "expectedRecent > currentRecent",
            "name = \"call\"" to "name = \"run\"", "name = \"g\"" to "name = \"call\"",
            "Object dataHandler = receiver;" to "Object dataHandler = null;",
            "CLIPBOARD_LOADER_CALLABLE_CLASS = \"Lfpn;\"" to "",
        ).forEachIndexed { idx, (old, rep) ->
            assertThrows("mutation $idx", IllegalStateException::class.java) { validate(stock.mutate(old, rep)) }
        }
    }

    private fun validate(s: Sources) {
        requireAll(s.patchOptions, "Lfpn;", "Lfqx;", "Lfqn;", "Lkr;")
        requireAll(s.loaderPatch, "CLIPBOARD_LOADER_CALLABLE_CLASS", "name = \"call\"", "emptyList()")
        requireAll(s.prunePatch, "CLIPBOARD_PRUNE_CALLABLE_CLASS", "name = \"g\"", "returnType = \"V\"", "emptyList()")
        requireAll(s.adapterPatch, "CLIPBOARD_ADAPTER_CLASS", "\"F\"", "\"p\"", "listOf(RECYCLER_VIEW_HOLDER_CLASS, \"I\")", "ITEM_BIND_ENTRY", "ITEM_BIND_BEFORE_METHOD_DESCRIPTOR", "ITEM_BIND_EXPANDED_REGISTER_COUNT", "expandClipboardItemBindRegisters()", "validateExpandedClipboardItemBind()")
        requireAll(s.columnPatch, "installClipboard1853GridAdapter(this)")
        requireAll(
            s.runtimeSupport,
            "CLIPBOARD_LOADER_CALLABLE_CLASS = \"fpn\"", "CLIPBOARD_ADAPTER_CLASS = \"fqn\"", "CLIPBOARD_VIEW_HOLDER_CLASS = \"fql\"",
            "LAST_VISIBLE_TIMESTAMP_PREF_RES_ID = 0x7f14091c", "receiver.getClass(), \"z\"",
            "resolveClass(classLoader, \"fpo\")", "resolveClass(classLoader, \"fqx\")", "resolveClass(classLoader, \"fpk\")",
            "resolveClass(classLoader, \"fpm\")", "resolveClass(classLoader, \"fqr\")", "resolveClass(classLoader, \"qvt\")",
            "resolveClass(classLoader, \"cht\")", "declaredField(dataHandlerClass, \"f\")", "declaredField(dataHandlerClass, \"g\")",
            "declaredField(adapterClass, \"e\")", "declaredField(adapterClass, \"n\")", "declaredField(adapterClass, \"o\")",
            "declaredField(adapterClass, \"z\")", "clipModelTextField = declaredField(clipModelClass, \"a\")",
            "clipModelItemTypeField = declaredField(clipModelClass, \"c\")", "clipIsSensitiveMethod = declaredMethod(clipClass, \"m\")",
            "readClipboardShowSensitiveContent(preferences)", "declaredMethod(dataHandlerClass, \"t\"",
            "declaredMethod(preferencesClass, \"I\"", "declaredMethod(preferenceBaseClass, \"s\"",
            "timestampToEpochMillis(handles.clipTimestampField.get(clip))",
        )
        requireAll(s.pruneAdapter, "Object dataHandler = receiver;", "Context context = support.pruneContext(handles, receiver);")
        requireAll(
            s.uiAdapter,
            "cardPreviewFeature.beforeItemBind(receiver, position)", "cardPreviewFeature.afterItemBind()", "sensitiveContentFeature.apply(",
            "expectedRecent != currentRecent", "expectedPinned != currentPinned", "expectedSize != currentSize",
            "clearCountdownBinding(textView, Long.valueOf(clipId))",
        )

        val forbidden = listOf(
            "Leun;", "Levu;", "Levn;", "Lkl;", "0x7f14094c", "\"eln\"", "\"emr\"", "\"emk\"", "\"elo\"", "\"emy\"",
            "\"elk\"", "\"elm\"", "\"emo\"", "\"oql\"", "\"bze\"", "name = \"k\"", "receiver.getClass(), \"y\"",
            "pruneCallableOwnerField", "expectedRecent > currentRecent", "expectedPinned > currentPinned", "expectedSize > currentSize",
        )
        val targets = listOf(s.patchOptions, s.loaderPatch, s.prunePatch, s.adapterPatch, s.columnPatch, s.runtimeSupport, s.pruneAdapter, s.uiAdapter)
        forbidden.forEach { t -> check(targets.none { t in it }) { t } }
        listOf("readClipboardTtlCustomMinutes", "readClipboardMaxCountCustomValue", "readClipboardContentMaxLinesCustomValue").forEach { m ->
            val body = methodBody(s.settings, m)
            listOf("ensureDefaults", ".edit(", ".apply(", ".commit(").forEach { t -> check(t !in body) { "$m writes through $t" } }
        }
        check("GboardClipboardSettings.ensureDefaults" !in s.runtimeSupport)
    }

    private fun requireAll(source: String, vararg tokens: String) = tokens.forEach { check(it in source) { "Missing $it" } }

    private fun methodBody(source: String, methodName: String): String {
        val start = source.indexOf(" $methodName(").also { check(it >= 0) { methodName } }
        val next = Regex("\\n    (?:public|private|protected) static ").find(source, start + methodName.length)?.range?.first ?: -1
        return source.substring(start, if (next >= 0) next else source.length)
    }

    private fun loadSources() = Sources(
        repoText(FEAT + "GboardClipboardPatchOptions.kt", false), repoText(FEAT + "GboardClipboardLoaderPatch.kt", false),
        repoText(FEAT + "GboardClipboardPrunePatch.kt", false), repoText(FEAT + "GboardClipboardAdapterPatch.kt", false),
        repoText(FEAT + "GboardClipboardColumnCountPatch.kt", false),
        repoText(EXT + "runtime/GboardClipboardRuntimeSupport.java", false),
        repoText(EXT + "runtime/hooks/GboardClipboardPruneHookAdapter.java", false),
        repoText(EXT + "runtime/hooks/GboardClipboardUiHookAdapter.java", false),
        repoText(EXT + "settings/GboardClipboardSettings.java", false),
    )

    private data class Sources(
        val patchOptions: String, val loaderPatch: String, val prunePatch: String, val adapterPatch: String, val columnPatch: String,
        val runtimeSupport: String, val pruneAdapter: String, val uiAdapter: String, val settings: String,
    ) {
        fun mutate(old: String, rep: String): Sources {
            val v = listOf(patchOptions, loaderPatch, prunePatch, adapterPatch, columnPatch, runtimeSupport, pruneAdapter, uiAdapter, settings)
            val i = v.indexOfFirst { old in it }.also { check(it >= 0) { old } }
            val c = v.toMutableList().apply { this[i] = this[i].replaceFirst(old, rep) }
            return Sources(c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7], c[8])
        }
    }

    private companion object {
        const val FEAT = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/clipboard/"
        const val EXT = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/clipboard/"
    }
}
