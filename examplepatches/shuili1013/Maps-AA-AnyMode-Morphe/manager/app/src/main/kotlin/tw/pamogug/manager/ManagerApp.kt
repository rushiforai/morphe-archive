package tw.pamogug.manager

import android.app.Application
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import rikka.shizuku.ShizukuProvider
import tw.pamogug.core.Packages
import tw.pamogug.manager.flow.PatchFlow
import tw.pamogug.manager.flow.RunnerTools
import tw.pamogug.manager.health.HealthProbe
import tw.pamogug.manager.install.AndroidPhone
import tw.pamogug.manager.install.Installer
import tw.pamogug.manager.microg.MicrogFlow
import tw.pamogug.manager.points.PointStore
import tw.pamogug.manager.report.ReportDesk
import tw.pamogug.manager.settings.AppearanceStore
import tw.pamogug.manager.settings.SettingsStore
import tw.pamogug.manager.shizuku.ShizukuShell
import tw.pamogug.manager.taps.TapBox
import tw.pamogug.manager.update.UpdateFlow
import tw.pamogug.runner.AndroidPatchRunner
import tw.pamogug.runner.KeyBackup

/** Everything that outlives a screen. All lazy: the patch process creates this class too and needs none of it. */
class Graph(context: Context) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val phone by lazy { AndroidPhone(context) }
    val installer by lazy { Installer(context) }
    val settings by lazy { SettingsStore(context) }
    val points by lazy { PointStore(context) }
    val reports by lazy { ReportDesk() }
    val taps by lazy { TapBox(context.getSharedPreferences("taps", Context.MODE_PRIVATE), reports) }
    val appearance by lazy { AppearanceStore(context) }
    val keys by lazy { KeyBackup(context) }
    val health by lazy { HealthProbe(context, phone) }
    val shizuku by lazy { ShizukuShell(context) }
    val microg by lazy {
        MicrogFlow(context.filesDir.resolve("microg"), context.getSharedPreferences("flow", Context.MODE_PRIVATE), phone, scope)
    }
    val update by lazy {
        // Where 2.0.2 kept what it downloaded.
        context.filesDir.resolve("update").deleteRecursively()
        UpdateFlow(phone.installed(context.packageName)?.versionName.orEmpty(), scope)
    }
    private val tools by lazy { RunnerTools(AndroidPatchRunner(context)) }
    val flow by lazy {
        val saved = context.getSharedPreferences("flow", Context.MODE_PRIVATE)
        PatchFlow(context.filesDir.resolve("input"), saved, tools, phone, scope)
    }

    /** As [tw.pamogug.manager.flow.FlowState.outdated], without the rest of [flow]. Reads files. */
    fun patchedWithOthers(): Boolean {
        val maps = phone.installed(Packages.PATCHED_MAPS) ?: return false
        return runCatching(tools::revision).getOrNull()?.let { it != maps.patches } ?: false
    }
}

class ManagerApp : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Its provider would look for a rooted phone's Sui at every start, before anyone asks for it.
        ShizukuProvider.disableAutomaticSuiInitialization()
    }

    val graph by lazy { Graph(this) }
}

val Context.graph: Graph get() = (applicationContext as ManagerApp).graph
