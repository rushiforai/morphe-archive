package app.morphe.extension.pixiv.ui

import java.util.Locale

/** User-facing text of the Pixiv-Patched page, following the language of the app. */
object Strings {

    private val language: String = Locale.getDefault().language

    private fun pick(chinese: String, japanese: String, english: String): String = when {
        language.startsWith("zh") -> chinese
        language == "ja" -> japanese
        else -> english
    }

    val pageTitle: String get() = "Pixiv-Patched"

    val statusSection: String get() = pick("状态", "状態", "Status")
    val premium: String get() = pick("高级功能模拟", "プレミアム機能の再現", "Premium emulation")
    val adblock: String get() = pick("广告拦截", "広告ブロック", "Ad blocking")
    val aiFlag: String get() = pick("AI 作品标记", "AI作品のマーク", "AI work flagging")
    val historyCount: String get() = pick("本地浏览记录", "ローカル閲覧履歴", "Local browsing history")
    val enabled: String get() = pick("已开启", "有効", "On")

    val historySection: String get() = pick("本地浏览记录", "ローカル閲覧履歴", "Browsing history")
    val historyEmpty: String get() = pick(
        "还没有记录。打开任意插画或小说后会自动记录在这里。",
        "まだ記録がありません。イラストや小説を開くと自動で記録されます。",
        "Nothing yet. Open any illustration or novel and it will show up here."
    )
    val clearHistory: String get() = pick("清空本地记录", "履歴を消去", "Clear history")
    val historyCleared: String get() = pick("已清空本地记录", "履歴を消去しました", "History cleared")
    val countSuffix: String get() = pick("条", "件", "entries")
    val kindIllust: String get() = pick("插画", "イラスト", "Illustration")
    val kindNovel: String get() = pick("小说", "小説", "Novel")

    val historyIllustTab: String get() = pick("漫画", "マンガ", "Manga")
    val historyNovelTab: String get() = pick("小说", "小説", "Novels")
    val historyEmptyIllust: String get() = pick(
        "还没有漫画记录。打开任意插画或漫画后会自动记录在这里。",
        "マンガの記録はまだありません。イラストやマンガを開くと自動で記録されます。",
        "No manga yet. Open any illustration or manga and it will show up here."
    )
    val historyEmptyNovel: String get() = pick(
        "还没有小说记录。打开任意小说后会自动记录在这里。",
        "小説の記録はまだありません。小説を開くと自動で記録されます。",
        "No novels yet. Open any novel and it will show up here."
    )

    val settingsSection: String get() = pick("设置", "設定", "Settings")
    val aiSettingsEntry: String get() = pick("AI 作品显示设置", "AI作品の表示設定", "AI work display settings")
    val aiSettingsHint: String get() = pick(
        "缩略图变暗、隐藏 AI 作品、屏蔽 AI 作者与标签黑名单",
        "サムネイルを暗くする・AI作品を隠す・AI作者のブロック・タグのブラックリスト",
        "Dim thumbnails, hide AI works, block AI artists, tag blacklist"
    )

    val searchRanking: String get() = pick("热门搜索排序", "人気順検索の並べ替え", "Popular search ranking")
    val searchRankingHint: String get() = pick(
        "插画与小说都适用：把热门排序换成 Pixiv 免费下发的那份热度榜（约 30 件）。点击切换。",
        "イラスト・小説共通：人気順をPixivが無料で返す人気上位（約30件）に置き換えます。タップで切替。",
        "Illusts and novels: swaps the popular sort for Pixiv's free popularity list (about 30 works). Tap to switch."
    )

    fun searchRankingMode(mode: Int): String = when (mode) {
        0 -> pick("关闭", "オフ", "Off")
        else -> pick("热度预览", "人気プレビュー", "Preview")
    }

    val bookmarkThreshold: String get() = pick("搜索收藏数门槛", "検索のブックマーク数", "Bookmark threshold")
    val bookmarkThresholdHint: String get() = pick(
        "只显示收藏数达到设定值的作品，插画与小说都适用，可填任意数值。",
        "設定したブックマーク数以上の作品だけを表示します（イラスト・小説共通）。自由な数値を入力できます。",
        "Shows only works with at least the chosen number of bookmarks, illusts and novels alike. Any count can be typed."
    )
    val bookmarkThresholdTitle: String get() = pick("收藏数门槛", "ブックマーク数の基準", "Bookmark threshold")
    val bookmarkThresholdCustom: String get() = pick("自定义…", "カスタム…", "Custom…")
    val bookmarkThresholdCustomTitle: String get() = pick("自定义收藏数", "ブックマーク数を入力", "Custom bookmark count")
    val bookmarkThresholdScale: String get() = pick(
        "0 表示关闭，范围 0 - 999999",
        "0 でオフ、範囲 0〜999999",
        "0 turns it off, range 0 - 999999"
    )
    val save: String get() = pick("保存", "保存", "Save")
    val cancel: String get() = pick("取消", "キャンセル", "Cancel")

    fun numberInvalid(from: Int, to: Int): String = pick(
        "请输入 $from - $to 之间的整数",
        "$from〜$to の整数を入力してください",
        "Enter a whole number from $from to $to"
    )

    val bookmarkThresholdEmpty: String get() = pick(
        "本页没有达标的作品，换个排序或调低门槛试试",
        "このページに基準以上の作品はありません。並び順を変えるか基準を下げてみてください。",
        "No work here cleared the threshold - try another order or a lower number."
    )

    val off: String get() = pick("关闭", "オフ", "Off")

    val relativeThreshold: String get() = pick("相对热度门槛", "相対人気の基準", "Relative popularity threshold")
    val relativeThresholdHint: String get() = pick(
        "只显示收藏数排在前 N% 的作品，按当前搜索实时计算。",
        "現在の検索からリアルタイムに計算し、ブックマーク数が上位 N% の作品だけを表示します。",
        "Shows only works in the top N% of bookmark counts, worked out from the current search."
    )
    val relativeThresholdTitle: String get() = pick("相对热度门槛", "相対人気の基準", "Relative popularity threshold")
    val relativeThresholdCustomTitle: String get() = pick("自定义分位", "上位％を入力", "Custom top share")
    val relativeThresholdScale: String get() = pick(
        "范围 1 - 90（%）",
        "範囲 1〜90（%）",
        "Range 1 - 90 (%)"
    )

    val fillBudget: String get() = pick("补页时长", "追加取得の時間", "Top-up time")
    val fillBudgetHint: String get() = pick(
        "过滤后不满一页时，最多花多久往下抓。关闭则只过滤当前页。",
        "絞り込みで 1 ページに満たないとき、下のページを取りに行く上限時間です。オフなら現在のページだけを絞り込みます。",
        "How long to keep fetching further pages when filtering leaves a page short. Off filters the current page only."
    )
    val fillBudgetTitle: String get() = pick("补页时长", "追加取得の時間", "Top-up time")
    val fillBudgetCustomTitle: String get() = pick("自定义补页时长", "秒数を入力", "Custom top-up time")
    val fillBudgetScale: String get() = pick(
        "单位秒，0 表示关闭，范围 0 - 10",
        "単位は秒、0 でオフ、範囲 0〜10",
        "In seconds, 0 turns it off, range 0 - 10"
    )

    /** [ms] is stored in milliseconds; 0 is the row's own off. */
    fun fillBudgetValue(ms: Int): String = if (ms <= 0) off else pick(
        "${ms / 1000} 秒",
        "${ms / 1000} 秒",
        "${ms / 1000} s"
    )

    fun bookmarkThresholdValue(count: Int): String = "$count+"

    fun bookmarkThresholdPercentLabel(percent: Int): String =
        pick("前 $percent%", "上位 $percent%", "Top $percent%")

    /**
     * The share with the count it currently resolves to. The rounded count is only ever a label: the
     * floor itself is recomputed from the search being read, so this is a marker, not the value.
     */
    fun bookmarkThresholdPercentEstimate(percent: Int, floor: Int): String {
        val label = bookmarkThresholdPercentLabel(percent)
        val count = "%,d".format(floor)
        // Full-width brackets are the sentence's own punctuation in the two CJK locales.
        return if (language.startsWith("zh") || language == "ja") {
            "$label（≈$count）"
        } else {
            "$label (≈$count)"
        }
    }

    val filteredWorksTitle: String get() = pick("已过滤的作品", "除外された作品", "Filtered works")
    val filteredWorksEmpty: String get() = pick(
        "没有作品被过滤掉",
        "除外された作品はありません",
        "Nothing was filtered out"
    )

    fun filteredWorksFloor(floor: Int): String = pick("阈值 $floor", "基準 $floor", "Floor $floor")

    /** [count] arrives already shaped as a number or as a capped one such as `200+`. */
    fun filteredWorksCount(count: String): String = pick("共 $count 条", "全 $count 件", "$count works")

    val aiTitle: String get() = pick("AI 作品过滤设置", "AI作品フィルター設定", "AI Work Filter Settings")
    val aiDisplaySection: String get() = pick("显示偏好", "表示設定", "DISPLAY PREFERENCES")
    val aiEnabled: String get() = pick("启用 AI 标记", "AI作品のマークを有効にする", "Enable AI Flagging")
    val aiEnabledDesc: String get() = pick(
        "关掉后缩略图不再压暗、不加 [AI] 角标，详情页不提示，也不再自动屏蔽作者。",
        "オフにするとサムネイルの減光・[AI]バッジ・詳細画面の警告・作者の自動ブロックをすべて停止します。",
        "Off stops the dimming, the [AI] badge, the detail warning and the auto-blocking."
    )
    val aiHideWorks: String get() = pick("完全隐藏 AI 作品", "AI作品を完全に非表示", "Hide AI Works Completely")
    val aiHideWorksDesc: String get() = pick(
        "从信息流直接去掉 AI 作品，而不是用 [AI] 角标压暗。",
        "フィードからAI作品を取り除きます（[AI]バッジで暗くする代わり）。",
        "Completely remove AI works from feeds instead of dimming them with [AI] badge."
    )
    val aiAutoBlock: String get() = pick("自动屏蔽 AI 作者", "AI作者を自動ブロック", "Auto-Block AI Artists")
    val aiAutoBlockDesc: String get() = pick(
        "自动记录投稿 AI 作品的账号，隐藏其当前与今后的全部作品。",
        "AI作品を投稿したアカウントを記録し、現在と今後の作品をすべて非表示にします。",
        "Automatically record accounts that post AI works to hide all their current and future works."
    )
    val aiBlockedSection: String get() = pick("已屏蔽作者", "ブロック中の作者", "BLOCKED ARTISTS")
    val aiSubstringSection: String get() = pick("标签黑名单（包含匹配）", "タグブラックリスト（部分一致）", "SUBSTRING TAG BLOCKLIST")
    val aiExactSection: String get() = pick("标签黑名单（完全匹配）", "タグブラックリスト（完全一致）", "EXACT TAG BLOCKLIST")
    val aiWhitelistSection: String get() = pick("标签白名单（永不标记）", "タグホワイトリスト（除外）", "TAG WHITELIST (NEVER FLAGGED)")
    val aiAddKeyword: String get() = pick("添加关键词…", "キーワードを追加…", "Add keyword...")
    val aiAddExact: String get() = pick("添加标签…", "タグを追加…", "Add exact tag...")
    val aiAddWhitelist: String get() = pick("添加白名单标签…", "ホワイトリストに追加…", "Add whitelist tag...")
    val aiAdd: String get() = pick("添加", "追加", "Add")
    val aiClearAll: String get() = pick("全部清除", "すべて解除", "Clear All")
    val aiClearTitle: String get() = pick("清除已屏蔽作者", "ブロック作者を解除", "Clear Blocked Artists")
    val aiClearConfirm: String get() = pick("确定要解除全部自动屏蔽的作者吗？", "自動ブロックした作者をすべて解除しますか？", "Are you sure you want to unblock all auto-blocked artists?")
    val aiCleared: String get() = pick("已清除屏蔽列表", "ブロックリストを解除しました", "Blocked artists list cleared")
    val aiResetTags: String get() = pick("重置默认标签", "タグを初期化", "Reset Default Tags")
    val aiResetTitle: String get() = pick("重置标签", "タグを初期化", "Reset Tags")
    val aiResetConfirm: String get() = pick("恢复默认的标签黑名单并清空白名单？", "タグブラックリストを初期化し、ホワイトリストを空にしますか？", "Restore default tag blocklists and clear the whitelist?")
    val aiResetDone: String get() = pick("标签已恢复默认", "タグを初期化しました", "Tags reset to defaults")
    val aiReset: String get() = pick("重置", "初期化", "Reset")
    val aiCancel: String get() = pick("取消", "キャンセル", "Cancel")
    val aiClear: String get() = pick("清除", "解除", "Clear")

    fun aiBlockedCount(count: Int): String =
        pick("已屏蔽作者：$count", "ブロック中の作者：$count", "Blocked Artists: $count")

    val novelCopyTitle: String get() = pick("复制标题", "タイトルをコピー", "Copy title")
    val novelCopyAuthor: String get() = pick("复制作者", "作者名をコピー", "Copy author")
    val novelDownloadText: String get() = pick("下载全文", "本文をダウンロード", "Download full text")
    val novelCopied: String get() = pick("已复制", "コピーしました", "Copied")
    val novelCopyFailed: String get() = pick("操作失败", "操作に失敗しました", "That did not work")
    val novelNothingToCopy: String get() = pick("没有可复制的文字", "コピーできる文字がありません", "Nothing to copy")
    val novelDownloadDone: String get() = pick("已保存到下载目录", "ダウンロードフォルダに保存しました", "Saved to Downloads")
    val novelDownloadFailed: String get() = pick("保存失败", "保存に失敗しました", "Could not save the file")
    val novelDownloadUnsupported: String get() =
        pick("需要 Android 10 以上才能写入下载目录", "Android 10 以降で利用できます", "Saving to Downloads needs Android 10 or newer")

    val download: String get() = pick("下载", "ダウンロード", "Download")
    val downloadPickerTitle: String get() = pick("选择要下载的图片", "ダウンロードする画像を選択", "Select images to download")
    val downloadSelectAll: String get() = pick("全选", "すべて選択", "Select all")
    val downloadDeselectAll: String get() = pick("取消全选", "選択を解除", "Deselect all")
    val downloadPickerNeedsApp: String get() = pick("只能在 App 内使用下载功能", "アプリ内でのみ利用できます", "Downloads only work inside the app")

    fun downloadIncomplete(count: Int): String =
        pick("作品页数不完整，只找到 $count 张", "ページ数が不完全です。見つかったのは $count 枚です", "Page list is incomplete; only $count pages were found")

    fun downloadSelectedCount(selected: Int, total: Int): String =
        pick("已选 $selected / $total", "$selected / $total 件選択", "$selected / $total selected")

    fun downloadWithCount(count: Int): String =
        pick("下载（$count）", "ダウンロード（$count）", "Download ($count)")

    val downloadStarting: String get() = pick("正在下载原图…", "原寸画像を取得中…", "Downloading the original…")

    fun downloadStartingMany(count: Int): String =
        pick("正在下载 $count 张…", "$count 件を取得中…", "Downloading $count images…")

    fun downloadSaved(location: String): String = pick("已保存：$location", "保存しました：$location", "Saved: $location")

    val downloadFetchFailed: String get() =
        pick("下载失败：取不到图片", "ダウンロード失敗：画像を取得できません", "Download failed: could not fetch the image")

    fun downloadFailed(reason: String?): String =
        pick("下载失败：${reason ?: "未知错误"}", "ダウンロード失敗：${reason ?: "不明なエラー"}", "Download failed: ${reason ?: "unknown error"}")

    fun downloadProgress(done: Int, total: Int): String =
        pick("已下载 $done/$total", "$done/$total 件取得", "$done/$total downloaded")

    fun downloadSavedMany(count: Int, location: String): String =
        pick("已保存 $count 张到 $location", "$count 件を保存しました：$location", "Saved $count images to $location")

    fun downloadSavedSome(saved: Int, failed: Int): String =
        pick("已保存 $saved 张，$failed 张失败", "$saved 件保存、$failed 件失敗", "Saved $saved, $failed failed")

    val downloadAllFailed: String get() = pick("全部下载失败", "すべて失敗しました", "Every image failed")

    fun ugoiraSavedAt(location: String): String =
        pick("动图已保存：$location", "アニメーションを保存しました：$location", "Animation saved: $location")

    val ugoiraFetchFailed: String get() =
        pick("下载失败：取不到动图帧包", "ダウンロード失敗：フレームを取得できません", "Download failed: could not fetch the frames")
}
