package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import app.morphe.extension.shared.Logger
import java.lang.reflect.Method

/**
 * Starts and withdraws uploads the way Photos' own "Back up now" does (StartBackgroundUpload and
 * CancelBackgroundUpload), which works with account backup off and for folders that are not
 * backed up. All obfuscated Photos symbols are bound at patch time via [ToolkitBindings].
 */
internal object ManualBackup {
    private const val MANUAL_BACKUP = "MANUAL_BACKUP"
    private const val CANCELLED_BY_USER = "CANCELLED_BY_USER"
    private const val BATCH = 100

    // The options' six "field set" bits, inverted, with priority (1) and locked folder (2) set.
    private const val UNSET_OPTION_BITS = (1 or 2).inv() and 0x3f

    private data class Symbols(
        val schedulerClass: Class<*>,
        val startMethod: Method,
        val cancelMethod: Method,
        val optionsClass: Class<*>,
        val priorityClass: Class<*>,
        val cancellationClass: Class<*>,
        val dedupKeyFactory: Method,
    )

    private val symbols: Symbols? by lazy { resolveSymbols() }

    @JvmStatic
    fun start(context: Context, accountId: Int, dedupKeys: Collection<String>) {
        if (dedupKeys.isEmpty()) return
        val bound = symbols ?: return
        runCatching {
                val scheduler = StorageScanner.getServiceLocator(context, bound.schedulerClass)
                if (scheduler == null) {
                    Logger.printInfo { "Photos upload scheduler not found" }
                } else {
                    schedule(scheduler, bound, accountId, dedupKeys)
                }
            }
            .onFailure { Logger.printException({ "Could not start manual backup" }, it) }
    }

    @JvmStatic
    fun cancel(context: Context, accountId: Int, dedupKeys: Collection<String>) {
        if (dedupKeys.isEmpty()) return
        val bound = symbols ?: return
        runCatching {
                val scheduler = StorageScanner.getServiceLocator(context, bound.schedulerClass)
                if (scheduler != null) {
                    bound.cancelMethod.invoke(
                        scheduler,
                        accountId,
                        ArrayList(dedupKeys),
                        false,
                        enumConstant(bound.cancellationClass, CANCELLED_BY_USER),
                    )
                    Logger.printInfo { "Withdrew ${dedupKeys.size} upload requests" }
                }
            }
            .onFailure { Logger.printException({ "Could not withdraw upload requests" }, it) }
    }

    private fun schedule(
        scheduler: Any,
        bound: Symbols,
        accountId: Int,
        dedupKeys: Collection<String>,
    ) {
        val options = manualOptions(bound)
        dedupKeys.chunked(BATCH).forEach { batch ->
            bound.startMethod.invoke(
                scheduler,
                accountId,
                batch.map { bound.dedupKeyFactory.invoke(null, it) },
                options,
            )
        }
        Logger.printInfo { "Started manual backup of ${dedupKeys.size} items" }
    }

    private fun manualOptions(bound: Symbols): Any {
        // R8 inlined the options builder, so build the value with the arguments it passes for
        // StartBackgroundUpload: manual priority, not locked folder, those two bits marked set.
        val bool = Boolean::class.javaPrimitiveType
        val int = Int::class.javaPrimitiveType
        val constructor =
            bound.optionsClass
                .getDeclaredConstructor(bound.priorityClass, bool, bool, int, bool, bool, int)
                .apply { isAccessible = true }
        return constructor.newInstance(
            enumConstant(bound.priorityClass, MANUAL_BACKUP),
            false,
            false,
            0,
            false,
            false,
            UNSET_OPTION_BITS,
        )
    }

    private fun resolveSymbols(): Symbols? {
        val schedulerName = ToolkitBindings.getManualBackupSchedulerClass()
        val startName = ToolkitBindings.getManualBackupStartMethod()
        val cancelName = ToolkitBindings.getManualBackupCancelMethod()
        val optionsName = ToolkitBindings.getManualBackupOptionsClass()
        val priorityName = ToolkitBindings.getManualBackupPriorityClass()
        val cancellationName = ToolkitBindings.getManualBackupCancellationClass()
        val dedupKeyName = ToolkitBindings.getDedupKeyClass()
        val dedupFactoryName = ToolkitBindings.getDedupKeyFactoryMethod()
        val required =
            listOf(
                schedulerName,
                startName,
                cancelName,
                optionsName,
                priorityName,
                cancellationName,
                dedupKeyName,
                dedupFactoryName,
            )
        if (required.any(String::isEmpty)) {
            Logger.printInfo { "ManualBackup symbols not bound at patch time" }
            return null
        }
        return runCatching {
                val schedulerClass = Class.forName(schedulerName)
                val optionsClass = Class.forName(optionsName)
                val priorityClass = Class.forName(priorityName)
                val cancellationClass = Class.forName(cancellationName)
                val dedupKeyClass = Class.forName(dedupKeyName)
                Symbols(
                    schedulerClass = schedulerClass,
                    startMethod =
                        schedulerClass.getMethod(
                            startName,
                            Int::class.javaPrimitiveType,
                            Collection::class.java,
                            optionsClass,
                        ),
                    cancelMethod =
                        schedulerClass.getMethod(
                            cancelName,
                            Int::class.javaPrimitiveType,
                            Collection::class.java,
                            Boolean::class.javaPrimitiveType,
                            cancellationClass,
                        ),
                    optionsClass = optionsClass,
                    priorityClass = priorityClass,
                    cancellationClass = cancellationClass,
                    dedupKeyFactory =
                        dedupKeyClass
                            .getDeclaredMethod(dedupFactoryName, String::class.java)
                            .apply { isAccessible = true },
                )
            }
            .onFailure { Logger.printException({ "Could not resolve ManualBackup symbols" }, it) }
            .getOrNull()
    }

    private fun enumConstant(type: Class<*>, name: String): Any =
        type.enumConstants.first { (it as Enum<*>).name == name }
}
