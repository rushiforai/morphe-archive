package app.fdroidbackends.settings

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AppSettingsAlt
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemSecurityUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.fdroidbackends.extension.InstallBackendPrefs
import app.fdroidbackends.extension.InstallerType
import app.fdroidbackends.extension.JavaUtil
import app.fdroidbackends.extension.LegacyInstallerMode
import app.fdroidbackends.extension.ShizukuApiMode
import app.fdroidbackends.extension.ThemeHelper
import app.fdroidbackends.extension.installer.ActivePrivilegedApi
import app.fdroidbackends.extension.installer.DetectedInstallerApp
import app.fdroidbackends.extension.installer.DhizukuInstaller
import app.fdroidbackends.extension.installer.LegacyInstaller
import app.fdroidbackends.extension.installer.RootInstaller
import app.fdroidbackends.extension.installer.ShizukuInstaller
import org.fdroid.ui.FDroidContent

class InstallBackendSettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        InstallBackendPrefs.ensureLoaded(this)
        ShizukuInstaller.ensureSuiInit(this)
        DhizukuInstaller.ensureInit(this)

        setContent {
            val themeMode = remember { InstallBackendPrefs.getThemeMode(this) }
            ThemeHelper.setAmoledSelected(themeMode == ThemeHelper.KEY_AMOLED)
            val dynamicColors = remember { InstallBackendPrefs.isDynamicColorsEnabled(this) }
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                "dark", "night", ThemeHelper.KEY_AMOLED -> true
                "light" -> false
                else -> systemDark
            }
            FDroidContent(
                darkTheme = darkTheme,
                dynamicColors = dynamicColors,
            ) {
                InstallBackendScreen(
                    onBack = { finish() },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstallBackendScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val ru = remember(context) { InstallBackendPrefs.isRussian(context) }
    val config by InstallBackendPrefs.configFlow.collectAsState()

    var statusRefreshTick by remember { mutableIntStateOf(0) }
    var shizukuInstalled by remember { mutableStateOf(false) }
    var shizukuSui by remember { mutableStateOf(false) }
    var shizukuAlive by remember { mutableStateOf(false) }
    var shizukuGranted by remember { mutableStateOf(false) }
    var shizukuApiVersion by remember { mutableIntStateOf(-1) }
    var sheveryInstalled by remember { mutableStateOf(false) }
    var sheveryAlive by remember { mutableStateOf(false) }
    var sheveryGranted by remember { mutableStateOf(false) }
    var sheveryApiVersion by remember { mutableIntStateOf(-1) }
    var dhizukuInstalled by remember { mutableStateOf(false) }
    var dhizukuAvailable by remember { mutableStateOf(false) }
    var dhizukuGranted by remember { mutableStateOf(false) }
    var dhizukuVersion by remember { mutableIntStateOf(-1) }
    var rootGranted by remember { mutableStateOf<Boolean?>(null) }
    var rootChecking by remember { mutableStateOf(false) }
    var detectedInstallers by remember {
        mutableStateOf(LegacyInstaller.queryInstallerApps(context))
    }

    fun refreshStatuses(checkRoot: Boolean = config.installerType == InstallerType.ROOT) {
        ShizukuInstaller.ensureSuiInit(context)
        sheveryInstalled = ShizukuInstaller.isSheveryInstalled(context)
        sheveryAlive = ShizukuInstaller.isSheveryAlive(context)
        sheveryGranted = if (sheveryAlive) ShizukuInstaller.isSheveryGranted(context) else false
        sheveryApiVersion = if (sheveryAlive) ShizukuInstaller.getSheveryVersion(context) else -1
        shizukuInstalled = ShizukuInstaller.isShizukuInstalled(context)
        shizukuSui = ShizukuInstaller.isSuiAvailable()
        shizukuAlive = ShizukuInstaller.isShizukuAlive()
        shizukuGranted = if (shizukuAlive) ShizukuInstaller.isShizukuGranted() else false
        shizukuApiVersion = if (shizukuAlive) ShizukuInstaller.getShizukuVersion() else -1
        dhizukuInstalled = DhizukuInstaller.isDhizukuInstalled(context)
        dhizukuAvailable = DhizukuInstaller.isDhizukuAvailable(context)
        dhizukuGranted = if (dhizukuAvailable) DhizukuInstaller.isPermissionGranted(context) else false
        dhizukuVersion = if (dhizukuAvailable) DhizukuInstaller.getVersionCode(context) else -1
        detectedInstallers = LegacyInstaller.queryInstallerApps(context)
        if (checkRoot) {
            rootChecking = true
            JavaUtil.IO_EXECUTOR.execute {
                val granted = RootInstaller.isRootGranted()
                JavaUtil.MAIN_HANDLER.post {
                    rootGranted = granted
                    rootChecking = false
                }
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, statusRefreshTick) {
        refreshStatuses()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshStatuses()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (ru) "Назад" else "Back",
                        )
                    }
                },
                title = {
                    Text(
                        text = if (ru) "Источник установки" else "Installation source",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(onClick = {
                        statusRefreshTick++
                        refreshStatuses(checkRoot = true)
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = if (ru) "Обновить" else "Refresh",
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemSecurityUpdate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (ru) "Активный способ" else "Active backend",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = InstallBackendPrefs.getSummaryText(context),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }

            // 1. Session Installer
            item {
                InstallerOptionCard(
                    title = if (ru) "Сессионный установщик" else "Session installer",
                    description = if (ru) {
                        "Стандартный Android PackageInstaller: предпроверка и тихие автообновления на Android 12+."
                    } else {
                        "Native Android PackageInstaller with pre-approval and unattended updates on Android 12+."
                    },
                    icon = Icons.Filled.Android,
                    selected = config.installerType == InstallerType.SESSION,
                    badge = if (ru) "По умолчанию" else "Default",
                    badgePositive = true,
                    onClick = {
                        InstallBackendPrefs.setInstallerType(context, InstallerType.SESSION)
                    },
                )
            }

            // 2. Legacy Installer + Manual Installer Picker
            item {
                InstallerOptionCard(
                    title = if (ru) "Устаревший установщик" else "Legacy installer",
                    description = if (ru) {
                        "Установка через системный или сторонний установщик пакетов (Intent) с выбором вручную."
                    } else {
                        "Installs via APK intent with manual selection of system or third-party package installers."
                    },
                    icon = Icons.Filled.AppSettingsAlt,
                    selected = config.installerType == InstallerType.LEGACY,
                    badge = if (ru) "Выбор APK-обработчика" else "Intent picker",
                    badgePositive = false,
                    onClick = {
                        InstallBackendPrefs.setInstallerType(context, InstallerType.LEGACY)
                        detectedInstallers = LegacyInstaller.queryInstallerApps(context)
                    },
                ) {
                    AnimatedVisibility(visible = config.installerType == InstallerType.LEGACY) {
                        LegacyInstallerPickerSection(
                            ru = ru,
                            currentMode = config.legacyMode,
                            currentPkg = config.legacyPackage,
                            currentActivity = config.legacyActivity,
                            detectedApps = detectedInstallers,
                            onSelectUnspecified = {
                                InstallBackendPrefs.setLegacyComponent(
                                    context,
                                    LegacyInstallerMode.UNSPECIFIED,
                                )
                            },
                            onSelectAlwaysChoose = {
                                InstallBackendPrefs.setLegacyComponent(
                                    context,
                                    LegacyInstallerMode.ALWAYS_CHOOSE,
                                )
                            },
                            onSelectApp = { app ->
                                InstallBackendPrefs.setLegacyComponent(
                                    context,
                                    LegacyInstallerMode.COMPONENT,
                                    app.packageName,
                                    app.activityName,
                                )
                            },
                            onRefresh = {
                                detectedInstallers = LegacyInstaller.queryInstallerApps(context)
                            },
                        )
                    }
                }
            }

            // 3. Shevery / Shizuku / Sui Installer
            item {
                val activeApi = when (config.shizukuApiMode) {
                    ShizukuApiMode.SHEVERY -> ActivePrivilegedApi.SHEVERY
                    ShizukuApiMode.SHIZUKU -> ActivePrivilegedApi.SHIZUKU
                    ShizukuApiMode.AUTO -> when {
                        sheveryAlive -> ActivePrivilegedApi.SHEVERY
                        shizukuAlive -> ActivePrivilegedApi.SHIZUKU
                        sheveryInstalled -> ActivePrivilegedApi.SHEVERY
                        else -> ActivePrivilegedApi.SHIZUKU
                    }
                }
                val activeReady = if (activeApi == ActivePrivilegedApi.SHEVERY) {
                    sheveryAlive && sheveryGranted
                } else {
                    shizukuAlive && shizukuGranted
                }
                val shizukuStatusText = if (activeApi == ActivePrivilegedApi.SHEVERY) {
                    when {
                        sheveryAlive && sheveryGranted ->
                            if (ru) "Shevery готов (API v$sheveryApiVersion)" else "Shevery ready (API v$sheveryApiVersion)"
                        sheveryAlive && !sheveryGranted ->
                            if (ru) "Нужен доступ (Shevery)" else "Permission required (Shevery)"
                        sheveryInstalled ->
                            if (ru) "Shevery не запущен" else "Shevery not running"
                        else ->
                            if (ru) "Shevery не установлен" else "Shevery not installed"
                    }
                } else {
                    when {
                        shizukuAlive && shizukuGranted -> {
                            val kind = if (shizukuSui) "Sui" else "Shizuku"
                            if (ru) "$kind готов (API v$shizukuApiVersion)" else "$kind ready (API v$shizukuApiVersion)"
                        }
                        shizukuAlive && !shizukuGranted ->
                            if (ru) "Требуется разрешение" else "Permission required"
                        shizukuInstalled || shizukuSui ->
                            if (ru) "Служба не запущена" else "Service not running"
                        else ->
                            if (ru) "Не установлен" else "Not installed"
                    }
                }
                InstallerOptionCard(
                    title = "Shevery / Shizuku / Sui",
                    description = if (ru) {
                        "Тихая фоновая установка без Root. По умолчанию предпочитает прямой Shevery API (в обход заглушки) с возможностью переключения на Shizuku API."
                    } else {
                        "Silent background installation without Root. Prefers native Shevery API (bypassing the stub) by default, with manual fallback to standard Shizuku API."
                    },
                    icon = Icons.Filled.Security,
                    selected = config.installerType == InstallerType.SHIZUKU,
                    badge = shizukuStatusText,
                    badgePositive = activeReady,
                    onClick = {
                        InstallBackendPrefs.setInstallerType(context, InstallerType.SHIZUKU)
                        refreshStatuses()
                        if (activeApi == ActivePrivilegedApi.SHEVERY) {
                            if (sheveryAlive && !sheveryGranted) {
                                ShizukuInstaller.requestSheveryPermission(context) { granted ->
                                    sheveryGranted = granted
                                }
                            }
                        } else if (shizukuAlive && !shizukuGranted) {
                            ShizukuInstaller.requestPermission { granted ->
                                shizukuGranted = granted
                            }
                        }
                    },
                ) {
                    AnimatedVisibility(visible = config.installerType == InstallerType.SHIZUKU) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (ru) "Канал API" else "API channel",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val sheveryLine = when {
                                sheveryAlive && sheveryGranted -> if (ru) "Готов (v$sheveryApiVersion)" else "Ready (v$sheveryApiVersion)"
                                sheveryAlive -> if (ru) "Активен, нет доступа" else "Running, needs access"
                                sheveryInstalled -> if (ru) "Не запущен" else "Not running"
                                else -> if (ru) "Не установлен" else "Not installed"
                            }
                            val shizukuLine = when {
                                shizukuAlive && shizukuGranted -> if (ru) "Готов (v$shizukuApiVersion)" else "Ready (v$shizukuApiVersion)"
                                shizukuAlive -> if (ru) "Активен, нет доступа" else "Running, needs access"
                                shizukuInstalled || shizukuSui -> if (ru) "Не запущен" else "Not running"
                                else -> if (ru) "Не установлен" else "Not installed"
                            }
                            LegacyChoiceRow(
                                title = if (ru) "Авто (сначала Shevery)" else "Auto (prefer Shevery)",
                                subtitle = if (ru) "Shevery: $sheveryLine • Shizuku: $shizukuLine" else "Shevery: $sheveryLine • Shizuku: $shizukuLine",
                                tag = if (ru) "По умолчанию" else "Default",
                                selected = config.shizukuApiMode == ShizukuApiMode.AUTO,
                                onClick = {
                                    InstallBackendPrefs.setShizukuApiMode(context, ShizukuApiMode.AUTO)
                                    refreshStatuses()
                                },
                            )
                            LegacyChoiceRow(
                                title = "Shevery API",
                                subtitle = if (ru) "Прямой канал без заглушки ($sheveryLine)" else "Direct native channel ($sheveryLine)",
                                tag = null,
                                selected = config.shizukuApiMode == ShizukuApiMode.SHEVERY,
                                onClick = {
                                    InstallBackendPrefs.setShizukuApiMode(context, ShizukuApiMode.SHEVERY)
                                    refreshStatuses()
                                },
                            )
                            LegacyChoiceRow(
                                title = "Shizuku API",
                                subtitle = if (ru) "Стандартный API / заглушка ($shizukuLine)" else "Standard Shizuku API ($shizukuLine)",
                                tag = null,
                                selected = config.shizukuApiMode == ShizukuApiMode.SHIZUKU,
                                onClick = {
                                    InstallBackendPrefs.setShizukuApiMode(context, ShizukuApiMode.SHIZUKU)
                                    refreshStatuses()
                                },
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                if (activeApi == ActivePrivilegedApi.SHEVERY && sheveryAlive && !sheveryGranted) {
                                    Button(
                                        onClick = {
                                            ShizukuInstaller.requestSheveryPermission(context) { granted ->
                                                sheveryGranted = granted
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(if (ru) "Доступ Shevery" else "Grant Shevery")
                                    }
                                } else if (activeApi == ActivePrivilegedApi.SHIZUKU && shizukuAlive && !shizukuGranted) {
                                    Button(
                                        onClick = {
                                            ShizukuInstaller.requestPermission { granted ->
                                                shizukuGranted = granted
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(if (ru) "Выдать доступ" else "Grant permission")
                                    }
                                }
                                if (activeApi == ActivePrivilegedApi.SHEVERY && sheveryInstalled) {
                                    OutlinedButton(
                                        onClick = { ShizukuInstaller.launchSheveryManager(context) },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(if (ru) "Открыть Shevery" else "Open Shevery")
                                    }
                                } else if (shizukuInstalled && !shizukuSui) {
                                    OutlinedButton(
                                        onClick = { ShizukuInstaller.launchShizukuManager(context) },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(if (ru) "Открыть Shizuku" else "Open Shizuku")
                                    }
                                }
                                TextButton(onClick = { refreshStatuses() }) {
                                    Text(if (ru) "Проверить" else "Check")
                                }
                            }
                        }
                    }
                }
            }

            // 4. Dhizuku (Device Owner silent install)
            item {
                val dhizukuStatusText = when {
                    dhizukuAvailable && dhizukuGranted ->
                        if (ru) "Dhizuku готов (v$dhizukuVersion)" else "Dhizuku ready (v$dhizukuVersion)"
                    dhizukuAvailable && !dhizukuGranted ->
                        if (ru) "Требуется разрешение" else "Permission required"
                    dhizukuInstalled ->
                        if (ru) "Служба не активна" else "Service not active"
                    else ->
                        if (ru) "Не установлен" else "Not installed"
                }
                InstallerOptionCard(
                    title = "Dhizuku (Device Owner)",
                    description = if (ru) {
                        "Абсолютно тихая установка и автообновления без диалогов подтверждения (включая MIUI / HyperOS)."
                    } else {
                        "Completely silent background installs and automatic updates with Device Owner privileges (bypasses MIUI / HyperOS prompts)."
                    },
                    icon = Icons.Filled.Security,
                    selected = config.installerType == InstallerType.DHIZUKU,
                    badge = dhizukuStatusText,
                    badgePositive = dhizukuAvailable && dhizukuGranted,
                    onClick = {
                        InstallBackendPrefs.setInstallerType(context, InstallerType.DHIZUKU)
                        refreshStatuses()
                        if (dhizukuAvailable && !dhizukuGranted) {
                            DhizukuInstaller.requestPermission(context) { granted ->
                                dhizukuGranted = granted
                            }
                        }
                    },
                ) {
                    AnimatedVisibility(visible = config.installerType == InstallerType.DHIZUKU) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                if (dhizukuAvailable && !dhizukuGranted) {
                                    Button(
                                        onClick = {
                                            DhizukuInstaller.requestPermission(context) { granted ->
                                                dhizukuGranted = granted
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(if (ru) "Выдать доступ" else "Grant permission")
                                    }
                                }
                                if (dhizukuInstalled) {
                                    OutlinedButton(
                                        onClick = { DhizukuInstaller.launchDhizukuApp(context) },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(if (ru) "Открыть Dhizuku" else "Open Dhizuku")
                                    }
                                }
                                TextButton(onClick = { refreshStatuses() }) {
                                    Text(if (ru) "Проверить" else "Check")
                                }
                            }
                        }
                    }
                }
            }

            // 5. Root Installer
            item {
                val rootStatusText = when {
                    rootChecking -> if (ru) "Проверка Root..." else "Checking Root..."
                    rootGranted == true -> if (ru) "Root доступен" else "Root granted"
                    rootGranted == false -> if (ru) "Root недоступен" else "Root denied"
                    else -> if (ru) "Нажмите для проверки" else "Tap to check"
                }
                InstallerOptionCard(
                    title = "Root (su)",
                    description = if (ru) {
                        "Прямая установка через su (Magisk / KernelSU / APatch) в фоне."
                    } else {
                        "Direct background installation using su (Magisk / KernelSU / APatch)."
                    },
                    icon = Icons.Filled.Settings,
                    selected = config.installerType == InstallerType.ROOT,
                    badge = rootStatusText,
                    badgePositive = rootGranted == true,
                    onClick = {
                        InstallBackendPrefs.setInstallerType(context, InstallerType.ROOT)
                        refreshStatuses(checkRoot = true)
                    },
                ) {
                    AnimatedVisibility(visible = config.installerType == InstallerType.ROOT) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedButton(
                                    onClick = { refreshStatuses(checkRoot = true) },
                                    enabled = !rootChecking,
                                ) {
                                    Text(if (ru) "Проверить Root-права" else "Test Root access")
                                }
                            }
                        }
                    }
                }
            }

            // Auto-install updates toggle (for Shizuku & Dhizuku)
            if (config.installerType == InstallerType.SHIZUKU || config.installerType == InstallerType.DHIZUKU) {
                val autoChecked = if (config.installerType == InstallerType.SHIZUKU) {
                    config.autoInstallOnShizuku
                } else {
                    config.autoInstallOnDhizuku
                }
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SystemSecurityUpdate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (ru) "Автоустановка найденных обновлений" else "Auto-install discovered updates",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = if (ru) {
                                        "Автоматически скачивает и тихо устанавливает обновления сразу при их обнаружении"
                                    } else {
                                        "Automatically downloads and silently installs updates as soon as F-Droid finds them"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = autoChecked,
                                onCheckedChange = { enabled ->
                                    if (config.installerType == InstallerType.SHIZUKU) {
                                        InstallBackendPrefs.setAutoInstallOnShizuku(context, enabled)
                                    } else {
                                        InstallBackendPrefs.setAutoInstallOnDhizuku(context, enabled)
                                    }
                                },
                            )
                        }
                    }
                }
            }

            // Delete APK after install toggle (for Shizuku, Dhizuku & Root)
            if (config.installerType == InstallerType.SHIZUKU ||
                config.installerType == InstallerType.DHIZUKU ||
                config.installerType == InstallerType.ROOT
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (ru) "Удалять APK после установки" else "Delete APK after install",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = if (ru) {
                                        "Удаляет загруженный APK из кэша сразу после успешной установки"
                                    } else {
                                        "Removes downloaded APK from cache right after installation succeeds"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = config.deleteApkOnInstall,
                                onCheckedChange = {
                                    InstallBackendPrefs.setDeleteApkOnInstall(context, it)
                                },
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun InstallerOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    badge: String,
    badgePositive: Boolean,
    onClick: () -> Unit,
    extraContent: @Composable () -> Unit = {},
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val border = if (selected) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }

    val cardShape = RoundedCornerShape(18.dp)
    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (badgePositive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            if (badgePositive) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (badgePositive) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                RadioButton(
                    selected = selected,
                    onClick = onClick,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            extraContent()
        }
    }
}

@Composable
private fun LegacyInstallerPickerSection(
    ru: Boolean,
    currentMode: LegacyInstallerMode,
    currentPkg: String,
    currentActivity: String,
    detectedApps: List<DetectedInstallerApp>,
    onSelectUnspecified: () -> Unit,
    onSelectAlwaysChoose: () -> Unit,
    onSelectApp: (DetectedInstallerApp) -> Unit,
    onRefresh: () -> Unit,
) {
    Column(modifier = Modifier.padding(top = 12.dp)) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (ru) "Выбор установщика пакетов" else "Select package installer",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRefresh) {
                Text(if (ru) "Обновить список" else "Refresh list")
            }
        }
        Spacer(modifier = Modifier.height(4.dp))

        LegacyChoiceRow(
            title = if (ru) "Системный по умолчанию" else "System default",
            subtitle = if (ru) "Автоматически без указания компонента" else "Unspecified (system default handler)",
            tag = null,
            selected = currentMode == LegacyInstallerMode.UNSPECIFIED,
            onClick = onSelectUnspecified,
        )
        LegacyChoiceRow(
            title = if (ru) "Всегда спрашивать" else "Always ask",
            subtitle = if (ru) "Показывать системный диалог выбора" else "Show Android app chooser on every install",
            tag = null,
            selected = currentMode == LegacyInstallerMode.ALWAYS_CHOOSE,
            onClick = onSelectAlwaysChoose,
        )

        if (detectedApps.isEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (ru) "Сторонние установщики не найдены" else "No installer activities found",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            detectedApps.forEach { app ->
                val isSelected = currentMode == LegacyInstallerMode.COMPONENT &&
                    currentPkg == app.packageName &&
                    currentActivity == app.activityName
                val tag = if (app.isSystemApp) {
                    if (ru) "Системный" else "System"
                } else {
                    if (ru) "Установлен" else "Installed"
                }
                LegacyChoiceRow(
                    title = app.label,
                    subtitle = "${app.packageName} / ${JavaUtil.substringAfterLast(app.activityName, '.')}",
                    tag = tag,
                    selected = isSelected,
                    onClick = { onSelectApp(app) },
                )
            }
        }
    }
}

@Composable
private fun LegacyChoiceRow(
    title: String,
    subtitle: String,
    tag: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.Check else Icons.Filled.Apps,
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (tag != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
