# 開發說明

## 環境

- JDK 17 以上（CI 用 Temurin 21）
- Android SDK，路徑寫在 `local.properties`（不進版控）
- 一組能讀 GitHub Packages 的憑證：Morphe 的 Gradle plugin 放在 `maven.pkg.github.com`，
  需要 `read:packages` 權限

### 設定 GitHub 憑證

`gh` 已經登入的話，一行就好：

```bash
{ echo "gpr.user = $(gh api user --jq .login)"; echo "gpr.key  = $(gh auth token)"; } >> ~/.gradle/gradle.properties
```

沒有 `gh` 的話，到 <https://github.com/settings/tokens/new?scopes=read:packages&description=Morphe>
建一個 classic token，自己寫進 `~/.gradle/gradle.properties` 的 `gpr.user`、`gpr.key`。
也可以改用環境變數 `GITHUB_ACTOR`、`GITHUB_TOKEN`（CI 就是這樣）。

只認這四個名字。Morphe 的 plugin 自己也會去讀這個 repo，而它只看 `gpr.user` / `gpr.key`
和那兩個環境變數，所以別的設定方式（例如只跑 `gh auth refresh -s read:packages`）不夠。
缺憑證時 `settings.gradle.kts` 會直接停下來，並告訴你該怎麼設。

## 建置

```bash
./gradlew buildAndroid
```

產出在 `patches/build/libs/patches-*.mpp`。

## 驗證

`buildAndroid` 只證明編得過。fingerprint 對不上的話照樣綠燈，要到 Manager 套用時才會發現，
所以改完一定要跑：

```bash
./gradlew verifyAgainstApk -Papk=JPTT_3.9.8.apk
```

它會像 Manager 一樣把 bundle 套到 APK 上（不簽章、不安裝），每個 patch 印 ok 或 FAILED，
然後檢查 patch 後的 dex：

- extension 和 app 之間的每一個方法呼叫都真的存在。extension 是對著完整的函式庫編譯的，但 app
  裡那份被 R8 剃過、從 3.9.8 起還改了名，少了方法也編得過、套得上，要到執行時才當掉。
- 注入的程式碼沒有 Android 一定會擋下來的錯：`move-result` 前面不是呼叫，或用到方法沒有的暫存器。
  這兩種錯會讓整個 class 在載入時 `VerifyError`。

有 patch 失敗時這兩項還是會檢查，一次就能看到全部要修的東西。最後把 patch 過的 dex 寫到
`patches/build/verify/`。

沒給 `-Papk` 時，依序找環境變數 `JPTT_APK`、專案根目錄下版本最新的 `JPTT_<版本>.apk`。

**它檢查不到的：** 暫存器裝錯了值、欄位讀錯。動到暫存器的 patch，請把 patch 後的方法反組譯出來，
確認每個值都從對的地方來（`--orig` 看原版的同一個方法）：

```bash
python scripts/jptt-update/jptt_update.py disasm 3.9.8 com.joshua.jptt.BoardFragment addSearchHistoryListToLayout
```

### 支援哪些版本

新功能和修正一律只對最新版寫。

- **JPTT：** 只支援最新版，版本寫在 `jptt/shared/Constants.kt` 的 `VERIFIED_TARGETS`，所有 patch
  共用 `COMPATIBILITY_JPTT`。PTT 一改版舊版 JPTT 本身就會壞，3.9.8 起函式庫又每版改名，舊版要另外
  一套 patch，不值得。出新版的流程見下面的「JPTT 出新版」，全部 ok 之後把 `VERIFIED_TARGETS` 換成
  新版，`util/VerifyAgainstApk.kt` 的 `KNOWN_VERSION`、`KNOWN_APK_SHA256` 也跟著換。
- **Local Dream：** 有混淆，每版都要重新驗證，版本寫在 `localdream/shared/Constants.kt`。
- **DMM VR動画プレイヤー：** Unity IL2CPP，Hand tracking 是把 ARM64 機器碼寫進 `libil2cpp.so` 的固定位置，
  版本寫在 `dmmvr/shared/Constants.kt`。新版的位址全部會變，要重新找 hook 點，改
  `scripts/dmmvr-hand-tracking/patch_handtrack.py` 後重新產生 `NativeCode.kt`（需要 capstone）。
  patch 會比對原檔的 SHA-256，版本不對只會套用失敗。

## 取得 APK

APK 不進版控（`*.apk`、`*.apks`、`*.xapk` 都已被 ignore）。從裝了 JPTT 的手機撈：

```bash
adb pull "$(adb shell pm path com.joshua.jptt | grep base.apk | sed 's/package://' | tr -d '\r')" JPTT_3.9.8.apk
```

只需要 `base.apk`，其他 split 只有 native library、圖片資源和語系，patch 用不到。
`.apks` 裡的 `base.apk`、APKPure 的 XAPK 裡的 `com.joshua.jptt.apk` 都是同一個檔案（作者簽章和
Play 的 source stamp 都在），用腳本解出來會自動照版本命名：

```bash
python scripts/jptt-update/jptt_update.py extract JPTT_3.9.8.apks
```

## JPTT 出新版

`scripts/jptt-update/jptt_update.py` 把機械性的部分做完，只印出要判斷的東西：

```bash
python scripts/jptt-update/jptt_update.py all <下載的 .apks / .xapk / .apk>
```

依序做：解出 `JPTT_<版本>.apk`、用 apktool 反組譯到 `.work/smali<版本>`、跟專案根目錄裡上一版
比較（app 內建的更新說明、函式庫被混淆的比例、app 自己的類別／成員／字串的增減，編譯器產生的
名字不列）、跑 `verifyAgainstApk` 並把找不到的呼叫依 extension 類別彙整。需要 Java、
`.work/tools/` 裡的 apktool（或 `$APKTOOL_JAR`），以及 `local.properties` 指到的 SDK 裡的 aapt2。

各步驟也能單獨跑（`extract`、`decode`、`diff`、`verify`、`disasm`），`--help` 有說明。
手機上的 JPTT 一更新，舊版就撈不回來了。要換到新版之前，舊版最好先留著，新版有問題時才能比對；
換過去之後就可以刪了。

## 目錄

```
patches/src/main/kotlin/app/lchanc3/patches/<app>/        patch 本體
extensions/<app>/src/main/java/app/lchanc3/extension/<app>/  注入 app 的程式碼
extensions/<app>/stub/                                     app 裡既有 class 的空殼，只給編譯用
docs/<App>.md                                              那個 app 的使用說明（README 會連過去）
```

要支援新的 app，就並排開一組同名資料夾；`settings.gradle.kts` 會自己找到新的 extension 模組。

## 寫 patch 要注意的

### 找方法

JPTT 自己的類別（`com.joshua.jptt`）沒有混淆，fingerprint 用 `definingClass` + `name` 就夠。
匿名類別（`$4` 這種）的編號可能隨版本變，改用方法裡的字串比對，再用 `custom` 限定在哪個類別底下。

### 函式庫被混淆了（3.9.8 起）

3.9.8 起 JPTT 打開了 R8 的混淆：app 自己的類別和方法名稱不變，但 Fresco、androidx 等函式庫大多
改成 `b`、`tj4` 這種名字，而且每次建置都可能不同。所以：

- **fingerprint 不能寫函式庫的名字**，連參數型別也不行。改用 app 自己的類別和方法名稱、字串、
  或呼叫的形狀（`methodCall` 只給 `definingClass`、參數和回傳型別，不給 `name`）。參數型別寫
  `"L"` 代表任何物件。
- **有些函式庫類別會留下名字**：manifest 或 layout 用到的（`FileProvider`、`SimpleDraweeView`）、
  app 自己有覆寫的方法（`Fragment.onCreateView`）、廣告 SDK 這類自帶 keep 規則的。留下來的類別，
  方法還是可能被改名（`FileProvider.getUriForFile` 變成 `h`）。用之前到 `.work/smali<版本>` 確認。
- **app 覆寫或實作的函式庫方法會留下名字**（例如 `DataSubscriber.onNewResult`），因為 R8 不能改掉
  被保留的 app 類別所覆寫的東西；只被 app 呼叫的才會改名。
- **extension 不能呼叫被改名的函式庫。** 能用 Android 內建的就用內建的（對話框用
  `android.app.AlertDialog`、設定頁用自己畫的 view）。非用不可的用「橋接方法」：extension 宣告一個
  只收 `Object` 和平台型別、內容是 `throw` 的 static 方法（不要 `private`），patch 套用時用
  `fillBridge()`（`jptt/shared/Bridges.kt`）把內容換成這一版真正的呼叫。名字從 app 自己用到它的
  地方讀（`jptt/shared/Fresco.kt` 從 `FrescoRegionDecoder.init()` 讀 Fresco 的），讀不到就用結構找
  （常數、字串、enum 的名字），找不到或找到不只一個就丟 `PatchException`。
- 要知道某個函式庫成員這一版叫什麼，先跑 `jptt_update.py map <舊版> <新版> <關鍵字>`：它把兩版
  app 自己的方法逐一對齊，列出每個被改名的函式庫類別和成員。
- 每改一個，`verifyAgainstApk` 最後列的「call(s) to a method the patched app does not have」
  應該少幾行；全部清空才算完成。

### 不要假設有暫存器可借

R8 常把方法編到只剩剛好夠用的暫存器，同一個方法在 3.8.4 和 3.8.5 還可能不一樣：

- 有的方法 `.locals 0`，`v0` 就是 `p0`（`this`）。在開頭寫 `v0` 等於把 `this` 蓋掉。
- 3.8.5 有的地方會把 `this` 所在的暫存器拿去放別的值，所以方法中段的 `p0` 不一定還是 `this`。

這些錯誤 `verifyAgainstApk` 都抓不到。安全的寫法：

- **重用原本指令的暫存器**，例如把呼叫的參數換成另一個已經在暫存器裡的值。
- **把邏輯放進自己新增的方法**（`ImmutableMethod(...)` 自訂 `registerCount`），原地只留一行
  呼叫。Reconnect on return 和 Preload article images 都是這樣做的。新增的方法用 `newMethod(...)`
  建：直接 `"...".toInstructions()` 的話，不管有幾個暫存器 `p0` 都會被編成 `v1`。
- 真的要借暫存器，先呼叫 `requireFreeLocals(method, n)`，讓它在打包時就失敗。

### 一行換成多行

`replaceInstructions(index, ...)` 給幾行，就從 `index` 起蓋掉幾行舊指令。把一個 `const-string`
換成呼叫加 `move-result` 會連下一行一起蓋掉，Fix photo upload in clones 就這樣把 `getUriForFile()`
吃掉，讓拍照上傳閃退了好幾個版本。一換多要先 `removeInstruction` 再 `addInstructions`。
現在 `verifyAgainstApk` 會抓到留下來的 `move-result`，但被蓋掉的若是不回傳值的呼叫就抓不到。

### extension 要呼叫 app 的東西

- app 自己的 class：在 `extensions/<app>/stub/` 放一個只有用得到的簽章的空殼。
- app 內建的函式庫（androidx 等）：在 `extensions/<app>/build.gradle.kts` 用 `compileOnly`
  加上同版本的函式庫。

兩者都不會被打包進去。app 裡的函式庫被 R8 剃過，缺什麼 `verifyAgainstApk` 會告訴你。

### 畫面上的文字

跟 app 本身用同一種語言：JPTT 用繁體中文，Local Dream 用英文。設定頁、選單這類標籤和說明
不加句號；要跟 app 原本的畫面一致時，沿用 app 的用字。

## 文件

- README 裡 `<!-- PATCHES_START -->` 到 `<!-- PATCHES_END -->` 之間是發版時由
  `.github/scripts/generate_patches_readme.py` 產生的，不要手改。
- 表格裡的說明來自每個 patch 的 `description`，patch 自己的事寫在那裡就好。
- 每個 app 的使用說明寫在 `docs/<App>.md`，README 在那個 app 的表格下面放一個
  連結過去。檔名要跟 patch 的 `Compatibility.name` 一樣（例如 `JPTT.md`），沒有這個檔就
  沒有連結。只寫從表格看不出來、又會害人卡住的事，README 本身只放 patch 清單。

## 發版

到 GitHub 的 **Actions → Release → Run workflow**，填版本號。Workflow 會：

1. 編譯 bundle，更新 `patches-bundle.json`、`patches-list.json` 和 README 的 patch 清單
2. 把自上一版以來的 commit 整理成更新說明（`.github/scripts/release_notes.py`），寫進
   Release，也加到 `CHANGELOG.md` 最前面
3. 建立 Release，附上 `.mpp`

**更新說明直接取自 commit 標題**，所以標題要寫給使用者看：

| 開頭 | 放在 |
|---|---|
| `feat:` | 新功能 |
| `fix:` | 修正 |
| `docs:`、`refactor:`、`perf:` 等 | 其他 |
| `chore:`、`ci:`、`build:`、`test:`、`style:` | 不列出 |

`feat:` 和 `fix:` 在 `CHANGELOG.md` 裡會標上 app 名稱，Manager 靠這個在那個 app 上標示有更新。
預設是 JPTT；支援別的 app 之後，在 commit 寫上範圍，例如 `fix(YouTube): ...`。

`CHANGELOG.md` 是給 Morphe Manager 的「檢視變更紀錄」讀的（它不讀 Release），格式是 Manager
規定的，**不要手改**。發完之後想補充說明，改 GitHub 上的 Release 就好。

## 反組譯資料

`.work/`（已被 ignore）放 jadx 的反編譯結果、apktool 的 smali、工具和參考用的 repo。隨時可以刪，
APK 撈回來重跑 jadx、apktool 就有了。
