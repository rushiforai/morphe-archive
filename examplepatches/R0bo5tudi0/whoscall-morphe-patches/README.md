# Whoscall Unlock Patches

面向 [Morphe](https://github.com/MorpheApp) 的第三方补丁包（`.mpp`），为 **Whoscall 8.50** 提供客户端侧的高级版 / 免广告解锁。

> 本项目是独立的第三方补丁，**与 Morphe 项目、Gogolook / Whoscall 官方均无关联**，名称中不使用 “Morphe” 作为产品名；“Morphe” 仅用于说明兼容性。本补丁包也不是独立 APK，必须配合 Morphe Manager 或 Morphe Desktop 对**原版正版 Whoscall APK** 应用补丁后使用。

## ✅ 兼容范围

| 项目 | 要求 |
|---|---|
| 应用 | Whoscall（来电识别 / 骚扰拦截） |
| 包名 | `gogolook.callgogolook2` |
| 版本名 | `8.50` |
| versionCode | `85001976` |
| minSdk | `32`（Android 12L+；与 `Constants.kt` 中 `AppTarget.minSdk` 一致） |
| 输入文件类型 | 原版 `.apk`（universal APK，约 81 MB，未加固、未改包名） |
| 原版 SHA-256 | `73F3207F7C5D0E51534C2E1580B73A70A37E0E6F3452829A0FB261444FDA3312` |
| 目标框架 | Morphe Patcher 2.9.x / Morphe Manager 2.12+（模板固定 `software.morphe.patches` 2.3.1） |

> ⚠️ 只支持 **8.50 (85001976)**。补丁依赖该版本的混淆类名（`wv7$a`、`pc4$a` 等），任何其它版本或国内渠道包都会因指纹无法匹配而**直接报错中止**，不会产出半成品——请勿强行套用。

## 🧩 补丁说明

补丁包内只有一个默认启用的补丁：**解锁高级版**。它一次性改写最终 DEX 中的 7 个方法体（等价于对 Smali 做整方法替换），全部属于纯客户端的权益 / 功能开关判断：

| # | 混淆位置 | 作用 | 改写后行为 |
|---|---|---|---|
| 1 | `Lwv7$a;->emit` | `IsSubscribedUseCase` 订阅状态流 | 恒定向 UI 发出 `true`（视为已订阅） |
| 2 | `Lpc4$a;->emit` | `DefaultEntitlementRepository` 默认权益流 | 恒定发出 `true`（视为权益有效，含 `AD_FREE`） |
| 3 | `Llv7$a;->emit` | `IsAdFreeUseCase` 免广告状态流 | 恒定发出 `true`（视为免广告） |
| 4 | `Lej6;->invokeSuspend` | `GetPremiumFeatureEnabledUseCase` | 功能开关 `enable_sms_filter` 等恒为 `true` |
| 5 | `Lij6;->a(...)` | `GetPremiumFeatureStatesUseCase` | 恒返回 `PremiumFeatureState(enabled=true, hint=NONE)` |
| 6 | `La88;->b(Law5;)Z` | `LegacyPremiumUtils` 高级版权限 | 恒返回 `true` |
| 7 | `La88;->c(Law5;)Z` | `LegacyPremiumUtils` 免广告权益 | 恒返回 `true` |

**边界说明**

- 第 1–5 项覆盖 Compose / Flow 路径，第 6–7 项覆盖旧版工具路径，最终安装包中会看到对应方法的修改。
- 只绕过客户端开关。**依赖服务器鉴权 / 下发的功能、账号页或会员中心显示、云端同步（Room ↔ 服务器）、需要有效登录态或服务端签名的接口不在此补丁保证范围内**，可能出现界面已解锁但服务端拒绝的情况。
- 未对任何真机 / 模拟器做运行时验证；请自行承担使用风险，并遵守所在地区法律与软件许可协议。建议仅在拥有合法账号的设备上测试。

## 🧪 已完成的本地验证

- **构建**：`software.morphe.patches` 2.3.1 + Gradle 9.9.4 + Temurin JDK 17 完成 `:patches:buildAndroid`、`:patches:check`（AnimalSniffer Android API 26）与 `:patches:generatePatchesList`，全部 `BUILD SUCCESSFUL`。
- **产物** `patches/build/libs/patches-1.0.0.mpp`：39,833 字节，SHA-256 `92a9891019f73ea7eb4c24d89bdaf430aa60ef74eed22f1b43ae6249562a9224`；ZIP 内含 `classes.dex`（25,312 字节，D8 输出的补丁类）、`META-INF/morphe/patch-classes` 索引（`max-class-file-version=55`）与 `MANIFEST.MF`（`Patcher-Version: 2.9.0`）。本地未配置 `MORPHE_SIGNING_KEY`，因此**未签名**（无 `MorpheSig1` 签名尾）。
- **实际打补丁**：用官方 **Morphe Desktop 2.8.0**（`morphe-desktop-2.8.0-all.jar`，Temurin JDK 21）执行
  `java -jar morphe-desktop-2.8.0-all.jar patch -p patches-1.0.0.mpp --validate -o out.apk Whoscall.apk`
  对原始 `Whoscall.apk` 的副本打补丁：退出码 0，`result.json` 为 `"success":true`、`"appliedPatches":["解锁高级版"]`、`"failedPatches":[]`，PATCHING / REBUILDING / SIGNING 三步全部成功；`--validate` 模式下 7 个指纹均唯一匹配，无告警。日志显示 `Changed 6 of 80705 classes`（`a88` 一个类内含 `b`、`c` 两个被改方法），产出 1 个新 DEX，共 8 个 DEX。
- **成品静态复检**：对 Morphe 的输出 APK 再 `apktool d -r` 反汇编，确认下列 7 个方法已是上表的补丁后方法体（3 个 Flow 收集器恒 `emit(Boolean.TRUE)`；`ej6.invokeSuspend` 直接返回 `Boolean.TRUE`；`ij6.a` 返回 `new z4b(true, y4b.a)`；`a88.b` / `a88.c` 恒返回 `1`，`@NotNull` 参数注解保留）。
- **签名**：Morphe 默认签名者 `CN=Morphe`（RSA 4096）重签输出 APK，`apksigner verify --verbose` 结果 `Verifies`（v2: true），1 个签名者；与官方原版签名不同，安装前需卸载原版或处理签名冲突。
- 尚未在 Morphe Manager 图形界面或 Android 真机/模拟器上实测（本机无设备）；提示文案、分支名等以模板为准。

## 📥 使用方式

### 方式 A：作为自定义源添加（发布到 GitHub 后）

1. 把本仓库推送到你的 GitHub（见下方“发布”），并打一个 `v*` 标签或按模板的 semantic-release 流程产出 release。
2. 在 Morphe Manager 的“补丁源 / Patch sources”中通过仓库地址添加，或把发布页中的 `.mpp` / `patches-bundle.json` 源配置给 Manager。
3. 选中 **Whoscall 8.50** 原版 APK → 勾选 **解锁高级版** → 打补丁并安装。

> 首次发布前请把 `patches/build.gradle.kts` 中的 `source`、`author`、`contact`、`website` 占位符改成你自己的仓库信息。

### 方式 B：使用已构建好的 `.mpp`

1. 在 Morphe Manager 中将 `patches\build\libs\patches-1.0.0.mpp` 作为本地补丁包 / 自定义源导入（或在 Morphe Desktop 中选择 Patches → 加载本地 `.mpp`）。
2. 选择原版 `Whoscall.apk` 应用补丁，得到已重签名的 patched APK 后安装（需先卸载原版或确保签名冲突已处理）。

## 🛠️ 本地构建

环境要求：JDK 17 或 21、可访问 Maven Central / Google / Gradle Plugin Portal（首次构建会下载 Gradle 9.9.4 及依赖）。

```powershell
# 在仓库根目录（JDK 17 或 21 均可；本次实测用 JDK 17）
.\gradlew.bat :patches:buildAndroid --no-daemon
```

> 如果 `gradlew` 首次下载 `gradle-9.9.4-bin.zip` 时卡住（本机实测 wrapper 下载停在 0 字节），可手动下载并解压该发行版（官方 SHA-256 `b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b`），然后直接执行 `gradle-9.9.4\bin\gradle.bat :patches:buildAndroid --no-daemon`。本仓库产出的 `.mpp` 就是这样构建的。

输出：

- `patches\build\libs\patches-1.0.0.mpp` —— 补丁包本体（JAR/ZIP 容器，内含 DEX 化的补丁类与 `META-INF/morphe/patch-classes` 索引）。
- 构建过程同时执行 Android API 26 兼容性检查（AnimalSniffer）。

其它任务：

```powershell
.\gradlew.bat :patches:generatePatchesList   # 重新生成 patches-list.json（补丁清单）
.\gradlew.bat :patches:generateSigningKey    # 可选：生成本地签名密钥 morphe-signing.key / .pub
```

### 本地签名（可选）

模板支持 Ed25519 签名：运行 `generateSigningKey` 生成 `morphe-signing.key`（已在 `.gitignore` 中，**切勿提交**）与 `morphe-signing.pub`；CI 发布时通过环境变量 `MORPHE_SIGNING_KEY` 读取私钥为 `.mpp` 追加签名。未配置签名时本地构建产物不带签名，仅适合自用测试。

## 🚀 发布与更新

- 仓库保留模板的 `.releaserc` 与 `.github/workflows/release.yml`，通过 semantic-release 自动更新版本、生成 `patches-list.json` / `PATCHES.md` 并上传 `patches-*.mpp`。
- 用户把本仓库添加为补丁源后，Morphe Manager 会随 release 检查更新；新版本号、新补丁点只需改 `patches/src/main/kotlin/io/github/whoscallunlock/patches/`。
- 适配新 Whoscall 版本：重新反编译 → 找到对应 7 个方法 → 更新 `Fingerprints.kt` 中的 `definingClass` 与方法签名、`Constants.kt` 中的版本/`versionCode` → 重新构建并在 Morphe Desktop / Manager 中实测。

## 🗂️ 项目结构

```
whoscall-morphe-patches/
├─ settings.gradle.kts            # 根项目名 whoscall-morphe-patches；引入 software.morphe.patches 2.3.1
├─ patches/build.gradle.kts       # 补丁包元数据（about）、Morphe 插件与 D8/Android 检查任务
├─ patches/src/main/kotlin/
│  ├─ util/PatchListGenerator.kt  # 模板自带：生成 patches-list.json
│  └─ io/github/whoscallunlock/patches/
│     ├─ shared/Constants.kt      # 包名 / 版本兼容声明（Compatibility）
│     └─ whoscall/
│        ├─ Fingerprints.kt       # 7 个混淆方法的精确指纹
│        └─ WhoscallUnlockPatch.kt# 补丁定义与 smali 方法体替换
├─ patches-list.json              # 补丁清单（由发布流程 / generatePatchesList 更新）
├─ .releaserc / package.json      # semantic-release 发布配置
├─ .github/workflows/release.yml  # 自动发布 + 构建来源证明
├─ LICENSE                        # GNU GPL v3.0
└─ NOTICE                         # 模板附带的上游声明（保留）
```

## 📄 许可与致谢

- 基于 [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) 模板构建，遵循 **GNU General Public License v3.0**（见 [LICENSE](LICENSE)），并保留模板 [NOTICE](NOTICE) 中的署名与限制条款。
- 补丁原理与实现思路来自本仓库外层的 Whoscall 8.50 解锁补丁（Smali 级方法替换，最终效果一致），移植为 Morphe Patcher 的 Kotlin 补丁 DSL。
- Whoscall 及相关商标归 Gogolook 所有。
