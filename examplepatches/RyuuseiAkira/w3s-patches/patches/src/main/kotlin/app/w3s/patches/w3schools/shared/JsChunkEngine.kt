// patches/src/main/kotlin/app/w3s/patches/w3schools/shared/JsChunkEngine.kt
package app.w3s.patches.w3schools.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.w3s.patches.w3schools.shared.Constants.CHUNKS_PREFIX
import app.w3s.patches.w3schools.shared.Constants.IDENT

internal enum class MatchMode {
    FIRST,
    ALL,
}

internal data class ChunkRule(
    val id: String,
    val prefilter: (String) -> Boolean,
    val regex: Regex,
    val minHits: Int = 1,
    val maxHits: Int = Int.MAX_VALUE,
    val mode: MatchMode = MatchMode.FIRST,
    val ownerPatch: String? = null,
    val transform: (MatchResult) -> String,
)

internal fun interface ChunkPostProcessor {
    fun process(
        chunks: MutableMap<String, String>,
        modifiedKeys: MutableSet<String>,
        registeredToggles: List<AkiraToggleSpec>,
        hitsByRule: MutableMap<String, MutableList<String>>,
    )
}

internal data class TaggedPostProcessor(
    val ownerPatch: String,
    val processor: ChunkPostProcessor,
)

internal data class ChunkTransformReport(
    val modifiedChunks: Map<String, String>,
    val hitsByRule: Map<String, List<String>>,
)

private val LOGOUT_PRESERVE_ARRAY_REGEX = Regex(
    """(let $IDENT=\[[^\]]*?$IDENT\.HAPTICS_ENABLED_PREFIX[^\]]*?)(\];async function $IDENT\(\)\{await \(0,$IDENT\.signOut\)\(\))""",
)

private val SIGNIN_LOGOUT_FILTER_REGEX = Regex(
    """(Object\.keys\(localStorage\)\.filter\(($IDENT)=>\2\.startsWith\($IDENT\.HAPTICS_ENABLED_PREFIX\))(\))""",
)

internal object JsChunkEngine {
    const val RUNTIME_BOOTSTRAP_RULE_ID = "AkiraRuntime.bootstrap"

    private fun isTurbopackChunk(entryName: String): Boolean {
        val base = entryName.substringAfterLast('/')
        return base.startsWith("turbopack-") && base.endsWith(".js")
    }

    private fun ownerPrefix(ownerPatch: String?): String =
        ownerPatch?.takeIf { it.isNotBlank() }?.let { "Patch '$it': " } ?: ""

    fun preservedStorageKeyRules(keys: Set<String>): List<ChunkRule> {
        if (keys.isEmpty()) return emptyList()
        val ordered = keys.toList()
        val arrayLiterals = ordered.joinToString(",") { "\"${AkiraRuntime.jsEscape(it)}\"" }
        return listOf(
            ChunkRule(
                id = "JsChunkWorkspace.logoutPreserveArray",
                prefilter = { it.contains("HAPTICS_ENABLED_PREFIX") && it.contains("localStorage.clear") },
                regex = LOGOUT_PRESERVE_ARRAY_REGEX,
                ownerPatch = "Akira runtime",
                transform = { match ->
                    "${match.groupValues[1]},$arrayLiterals${match.groupValues[2]}"
                },
            ),
            ChunkRule(
                id = "JsChunkWorkspace.signInLogoutFilter",
                prefilter = { it.contains("HAPTICS_ENABLED_PREFIX") && it.contains("localStorage.clear") },
                regex = SIGNIN_LOGOUT_FILTER_REGEX,
                ownerPatch = "Akira runtime",
                transform = { match ->
                    val keyVar = match.groupValues[2]
                    val extraChecks = ordered.joinToString("||") { "$keyVar===\"${AkiraRuntime.jsEscape(it)}\"" }
                    "${match.groupValues[1]}||$extraChecks${match.groupValues[3]}"
                },
            ),
        )
    }

    fun apply(
        chunks: Map<String, String>,
        rules: List<ChunkRule>,
        registeredToggles: List<AkiraToggleSpec> = emptyList(),
        runtimeBootstrap: String? = null,
        postProcessors: List<TaggedPostProcessor> = emptyList(),
    ): ChunkTransformReport {
        val working = LinkedHashMap<String, String>(chunks.size)
        working.putAll(chunks)
        val modifiedKeys = LinkedHashSet<String>()
        val hitsByRule = LinkedHashMap<String, MutableList<String>>(rules.size + 2)
        val prefilterHitsByRule = LinkedHashMap<String, MutableList<String>>(rules.size)
        for (rule in rules) {
            if (hitsByRule.put(rule.id, mutableListOf()) != null) {
                throw PatchException(
                    "${ownerPrefix(rule.ownerPatch)}Duplicate JS rule ID '${rule.id}' registered.",
                )
            }
            prefilterHitsByRule[rule.id] = mutableListOf()
        }

        if (runtimeBootstrap != null) {
            val turbopackEntries = working.keys.filter(::isTurbopackChunk)
            if (turbopackEntries.isEmpty()) {
                throw PatchException(
                    "Could not find Turbopack runtime chunk (turbopack-*.js) in $CHUNKS_PREFIX.",
                )
            }
            val bootstrapHits = mutableListOf<String>()
            for (entry in turbopackEntries) {
                val original = working[entry] ?: continue
                if (!original.contains(AkiraRuntime.BOOTSTRAP_MARKER)) {
                    working[entry] = runtimeBootstrap + original
                    modifiedKeys.add(entry)
                }
                bootstrapHits.add(entry.substringAfterLast('/'))
            }
            hitsByRule[RUNTIME_BOOTSTRAP_RULE_ID] = bootstrapHits
        }

        for ((entry, initialContent) in working.entries) {
            var content = initialContent
            var changed = false
            val shortName = entry.substringAfterLast('/')

            for (rule in rules) {
                if (!rule.prefilter(content)) continue
                prefilterHitsByRule.getValue(rule.id).add(shortName)
                when (rule.mode) {
                    MatchMode.FIRST -> {
                        val match = rule.regex.find(content) ?: continue
                        val replacement = invokeRuleTransform(rule, match, shortName)
                        content = content.replaceRange(match.range, replacement)
                        hitsByRule.getValue(rule.id).add(shortName)
                        changed = true
                    }
                    MatchMode.ALL -> {
                        val matches = rule.regex.findAll(content).toList()
                        if (matches.isEmpty()) continue
                        val sb = StringBuilder(content.length + 128)
                        var cursor = 0
                        for (match in matches) {
                            sb.append(content, cursor, match.range.first)
                            sb.append(invokeRuleTransform(rule, match, shortName))
                            cursor = match.range.last + 1
                            hitsByRule.getValue(rule.id).add(shortName)
                        }
                        sb.append(content, cursor, content.length)
                        content = sb.toString()
                        changed = true
                    }
                }
            }

            if (changed) {
                working[entry] = content
                modifiedKeys.add(entry)
            }
        }

        for (rule in rules) {
            val count = hitsByRule.getValue(rule.id).size
            if (count < rule.minHits || count > rule.maxHits) {
                val candidates = prefilterHitsByRule.getValue(rule.id)
                val hint = if (candidates.isEmpty()) {
                    "prefilter matched 0 chunks"
                } else {
                    "prefilter matched $candidates but regex did not"
                }
                throw PatchException(
                    "${ownerPrefix(rule.ownerPatch)}JS rule '${rule.id}' matched $count time(s) in $CHUNKS_PREFIX " +
                        "(expected ${rule.minHits}..${rule.maxHits}; $hint).",
                )
            }
        }

        for (tagged in postProcessors) {
            val prefix = ownerPrefix(tagged.ownerPatch)
            try {
                tagged.processor.process(working, modifiedKeys, registeredToggles, hitsByRule)
            } catch (ex: PatchException) {
                val msg = ex.message ?: "Post-processor failed."
                if (prefix.isNotEmpty() && !msg.startsWith(prefix)) {
                    throw PatchException("$prefix$msg", ex)
                }
                throw ex
            } catch (ex: RuntimeException) {
                throw PatchException(
                    "${prefix}Post-processor failed: ${ex.message ?: ex::class.java.simpleName}",
                    ex,
                )
            }
        }

        val modified = LinkedHashMap<String, String>(modifiedKeys.size)
        for (key in modifiedKeys) {
            val updated = working[key]
            if (updated != null) {
                modified[key] = updated
            }
        }

        return ChunkTransformReport(
            modifiedChunks = modified,
            hitsByRule = hitsByRule.mapValues { it.value.toList() },
        )
    }

    private fun invokeRuleTransform(rule: ChunkRule, match: MatchResult, shortName: String): String {
        val prefix = ownerPrefix(rule.ownerPatch)
        return try {
            rule.transform(match)
        } catch (ex: PatchException) {
            val msg = ex.message ?: "JS rule '${rule.id}' failed on $shortName."
            if (prefix.isNotEmpty() && !msg.startsWith(prefix)) {
                throw PatchException("$prefix$msg", ex)
            }
            throw ex
        } catch (ex: RuntimeException) {
            throw PatchException(
                "${prefix}JS rule '${rule.id}' failed on $shortName: ${ex.message ?: ex::class.java.simpleName}",
                ex,
            )
        }
    }
}

/**
 * Process-wide synchronized patch session. Morphe runs each patch job in its own JVM process,
 * while coroutine resumption inside that process can hop dispatcher threads between `execute`
 * and `finalize`.
 */
internal object JsChunkWorkspace {
    private class Session {
        val rules = mutableListOf<ChunkRule>()
        val toggles = LinkedHashMap<String, AkiraToggleSpec>()
        val postProcessors = mutableListOf<TaggedPostProcessor>()
        val bootstrapSnippets = LinkedHashMap<String, String>()
        val preservedStorageKeys = LinkedHashSet<String>()
        var needsRuntimeBootstrap = false
        var runtimeStartEnabled = true
    }

    private val lock = Any()

    @Volatile
    private var session: Session? = null

    private fun currentLocked(): Session =
        session ?: throw PatchException(
            "JsChunkWorkspace accessed outside an active patch run (jsChunkWorkspacePatch did not execute).",
        )

    fun reset() = synchronized(lock) {
        session = Session()
    }

    fun clear() = synchronized(lock) {
        session = null
    }

    fun registerRules(ownerPatch: String, chunkRules: Iterable<ChunkRule>) = synchronized(lock) {
        if (ownerPatch.isBlank()) {
            throw PatchException("ownerPatch must not be blank when registering JS chunk rules.")
        }
        val active = currentLocked()
        for (rule in chunkRules) {
            active.rules.add(if (rule.ownerPatch.isNullOrBlank()) rule.copy(ownerPatch = ownerPatch) else rule)
        }
    }

    fun registerToggle(spec: AkiraToggleSpec) = synchronized(lock) {
        val active = currentLocked()
        active.toggles[spec.key] = spec
        active.preservedStorageKeys.add(AkiraRuntime.STORAGE_KEY)
        active.needsRuntimeBootstrap = true
    }

    fun configureRuntime(startEnabled: Boolean) = synchronized(lock) {
        val active = currentLocked()
        active.runtimeStartEnabled = startEnabled
        active.preservedStorageKeys.add(AkiraRuntime.STORAGE_KEY)
        active.needsRuntimeBootstrap = true
    }

    fun registerBootstrapSnippet(id: String, js: String) = synchronized(lock) {
        val active = currentLocked()
        val existing = active.bootstrapSnippets[id]
        if (existing != null && existing != js) {
            throw PatchException("Conflicting bootstrap snippet ID '$id' registered.")
        }
        active.bootstrapSnippets[id] = js
        active.needsRuntimeBootstrap = true
    }

    fun registerPreservedStorageKey(key: String) = synchronized(lock) {
        currentLocked().preservedStorageKeys.add(key)
    }

    fun registerPostProcessor(ownerPatch: String, processor: ChunkPostProcessor) = synchronized(lock) {
        if (ownerPatch.isBlank()) {
            throw PatchException("ownerPatch must not be blank when registering a JS post-processor.")
        }
        currentLocked().postProcessors.add(TaggedPostProcessor(ownerPatch, processor))
    }

    fun snapshotRules(): List<ChunkRule> = synchronized(lock) {
        val active = currentLocked()
        active.rules + JsChunkEngine.preservedStorageKeyRules(active.preservedStorageKeys)
    }

    fun snapshotToggles(): List<AkiraToggleSpec> = synchronized(lock) {
        currentLocked().toggles.values.toList()
    }

    fun snapshotPostProcessors(): List<TaggedPostProcessor> = synchronized(lock) {
        currentLocked().postProcessors.toList()
    }

    fun snapshotBootstrapSnippets(): List<String> = synchronized(lock) {
        currentLocked().bootstrapSnippets.values.toList()
    }

    fun snapshotPreservedStorageKeys(): Set<String> = synchronized(lock) {
        currentLocked().preservedStorageKeys.toSet()
    }

    fun shouldInjectBootstrap(): Boolean = synchronized(lock) {
        currentLocked().needsRuntimeBootstrap
    }

    fun isRuntimeStartEnabled(): Boolean = synchronized(lock) {
        currentLocked().runtimeStartEnabled
    }
}

/**
 * Internal workspace patch that executes before all JS patches to initialize the active session,
 * and finalizes last (Morphe runs finalize blocks in reverse execution order) to apply every
 * registered JS chunk transform in a single pass over `assets/public/_next/static/chunks/`.
 */
val jsChunkWorkspacePatch = patch {
    execute {
        JsChunkWorkspace.reset()
    }

    finalize {
        try {
            val rules = JsChunkWorkspace.snapshotRules()
            val toggles = JsChunkWorkspace.snapshotToggles()
            val postProcessors = JsChunkWorkspace.snapshotPostProcessors()
            val injectBootstrap = JsChunkWorkspace.shouldInjectBootstrap()

            if (rules.isEmpty() && postProcessors.isEmpty() && !injectBootstrap) {
                return@finalize
            }

            val chunkEntries = listApkEntries(CHUNKS_PREFIX)
                .filter { it.endsWith(".js") }
                .sorted()

            val chunks = LinkedHashMap<String, String>(chunkEntries.size)
            for (entry in chunkEntries) {
                chunks[entry] = resourceFile(entry).readText()
            }

            val bootstrap = if (injectBootstrap) {
                AkiraRuntime.bootstrapScript(
                    startEnabled = JsChunkWorkspace.isRuntimeStartEnabled(),
                    snippets = JsChunkWorkspace.snapshotBootstrapSnippets(),
                )
            } else {
                null
            }

            val report = JsChunkEngine.apply(
                chunks = chunks,
                rules = rules,
                registeredToggles = toggles,
                runtimeBootstrap = bootstrap,
                postProcessors = postProcessors,
            )

            for ((entry, updatedContent) in report.modifiedChunks) {
                resourceFile(entry).writeText(updatedContent)
            }
        } finally {
            JsChunkWorkspace.clear()
        }
    }
}
