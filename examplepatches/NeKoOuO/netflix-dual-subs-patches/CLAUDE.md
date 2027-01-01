project: Netflix Dual Official Subtitles - 官方第二字幕軌
stack: Gradle 9.9.4 + Morphe Gradle 2.3.1 + Morphe Patcher 2.9.0 + Kotlin + Java
directory:
  extensions/: Java 選軌、字幕解析、主副字幕縮放與相對定位。入口見 extensions/extension/src/main/java/io/github/nekoouo/extension/netflix/dualsubs/CLAUDE.md
  patches/: Kotlin DEX 指紋解析與注入。入口見 patches/src/main/kotlin/io/github/nekoouo/patches/netflix/dualsubs/CLAUDE.md
  gradle/: 版本目錄與 Wrapper
config:
  patches/build.gradle.kts: D8 打包、Android MPP 驗證與發版檔暫存
  gradle.properties: 補丁版本與 Gradle 建置設定
  .releaserc: main 分支的 GitHub Release 與訂閱檔發布順序
  .github/workflows/release.yml: 測試與發版入口
  .github/scripts/: 發版驗證與補丁清單產生器
  settings.gradle.kts: 載入 Morphe 外掛與 R8 規則
  gradle/libs.versions.toml: 定義 Patcher 與 API 驗證依賴
