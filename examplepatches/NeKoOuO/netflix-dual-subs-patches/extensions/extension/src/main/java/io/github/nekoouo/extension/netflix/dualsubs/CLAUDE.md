module: extensions/extension/src/main/java/io/github/nekoouo/extension/netflix/dualsubs/
level: L2
parent: ../../../../../../../../../../../CLAUDE.md
members:
  DualSubsConfig.java: 工作階段、主字幕與字幕畫筆的反射符號表
  DualSubsDialogs.java: 選單 UI 與控制器之間的事件橋接，雙字幕入口、零軌診斷與共用設定視窗
  DualSubsSettingsEntry.java: 在共用設定頁容器預留入口列，隨 View 卸載關閉視窗
  DualSubsLog.java: 擴充的日誌入口，可在 JVM 執行的警告輸出
  DualSubsOverlayController.java: 協調選單、字幕與播放生命週期，選軌狀態與時間軸輪詢
  DualSubsOverlayViews.java: 播放器的副字幕繪製層，按主字幕區間、字級與安全邊距定位
  DualSubsPrefs.java: App 設定與播放共用的開關、語言、間距、相對字級、字型與時間偏好
  DualSubsRuntime.java: 分派 App 設定頁、播放、主字幕繪製與選單事件
  NetflixBridge.java: 控制器存取 Netflix 物件的介面，播放進度、字幕軌與 hydration 回呼
  PlaygraphBridge.java: 依影片 ID 讀取當前視窗、快取與選軌，建立獨立 hydration 選項
  PrimarySubtitleFlattener.java: 合併水平 Cue，切換並還原播放樣式，回傳主字幕畫筆與區間
  ReflectionHelper.java: 播放與字幕繪製共用的反射欄位與方法查詢
  SubtitleCue.java: 解析器與時間軸的交換資料，字幕片段
  SubtitleDownloader.java: 背景下載與 CDN 切換，解析後的字幕時間軸
  SubtitleLine.java: 主副字幕共用的空白合併與單行縮放計算
  SubtitleTextView.java: 副字幕文字元件，鏡像主字幕 TextPaint 與邊緣效果，共用字型映射
  SubtitleTimeline.java: 控制器的時間查詢入口，當前字幕文字
  TrackSelector.java: 排除強制與關閉軌，合併同名同類軌並排序下載候選
  TtmlParser.java: 解析文字與時間偏移，字幕時間軸
  WebVttParser.java: 解析時間碼與文字，字幕時間軸
[PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
