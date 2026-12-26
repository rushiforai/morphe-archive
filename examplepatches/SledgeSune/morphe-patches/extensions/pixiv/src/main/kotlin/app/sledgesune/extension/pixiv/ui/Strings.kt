// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.extension.pixiv.ui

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
        "缩略图变暗、隐藏 AI 作品、标记 AI 作者与标签黑名单",
        "サムネイルを暗くする・AI作品を隠す・AI作者のマーク・タグのブラックリスト",
        "Dim thumbnails, hide AI works, flag AI artists, tag blacklist"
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
        "关掉后缩略图不再压暗、不加 [AI] 角标，详情页不提示，也不再自动标记作者。",
        "オフにするとサムネイルの減光・[AI]バッジ・詳細画面の警告・作者の自動マークをすべて停止します。",
        "Off stops the dimming, the [AI] badge, the detail warning and the artist flagging."
    )
    val aiHideWorks: String get() = pick("完全隐藏 AI 作品", "AI作品を完全に非表示", "Hide AI Works Completely")
    val aiHideWorksDesc: String get() = pick(
        "从信息流直接去掉 AI 作品，而不是用 [AI] 角标压暗。首页信息流只支持隐藏，刷新后生效。",
        "フィードからAI作品を取り除きます（[AI]バッジで暗くする代わり）。ホームは非表示のみ対応し、更新後に反映されます。",
        "Completely remove AI works from feeds instead of dimming them with [AI] badge. The home feed can only be hidden, not dimmed; refresh it after changing this."
    )
    val aiAutoBlock: String get() = pick("自动标记 AI 作者", "AI作者を自動でマーク", "Auto-Flag AI Artists")
    val aiAutoBlockDesc: String get() = pick(
        "作品带有 Pixiv 自己的 AI 标记时，记住作者并标记其全部作品。仅标签匹配只标记那一件作品。",
        "Pixiv公式のAI表示がある作品の作者を記録し、その全作品をマークします。タグの一致だけならその作品のみです。",
        "When a work has Pixiv's own AI label, remember the artist and flag all their works. A matching tag only flags that one work."
    )
    val aiBlockedSection: String get() = pick("已标记的 AI 作者", "AI作者リスト", "FLAGGED ARTISTS")
    val aiTrustedSection: String get() = pick("信任的作者（永不标记）", "信頼する作者（除外）", "TRUSTED ARTISTS (NEVER FLAGGED)")
    val aiTrustedHint: String get() = pick(
        "在作品详情页长按标题，或点按 AI 标记，即可标记或信任该作者。",
        "作品画面でタイトルを長押しするかAIマークをタップすると、作者をマーク・信頼できます。",
        "On a work's page, long-press the title or tap the AI badge to flag or trust its artist."
    )
    val aiGenerated: String get() = pick("AI 生成作品", "AI生成作品", "AI-Generated Work")
    val aiFlagArtist: String get() = pick("标记作者为 AI", "AI作者としてマーク", "Flag artist as AI")
    val aiTrustArtist: String get() = pick("永不标记此作者", "この作者を除外", "Never flag artist")
    val aiReasonLabel: String get() = pick("Pixiv 标明此作品由 AI 生成。", "Pixivの表示によるとAI生成作品です。", "Pixiv labels this work as AI-generated.")
    fun aiReasonTag(tag: String): String = pick("标签“$tag”匹配。", "タグ「$tag」が一致しました。", "It has the tag \"$tag\".")
    val aiReasonArtist: String get() = pick("作品本身没有 AI 标记，但作者在你的 AI 作者列表中。", "作品自体にAI表示はありませんが、作者がAI作者リストにあります。", "The work itself isn't marked as AI, but its artist is on your flagged list.")
    val aiReasonTrusted: String get() = pick("你已信任此作者，其作品不会被标记。", "信頼する作者のため、マークされません。", "You trust this artist, so their works are never flagged.")
    val aiReasonNone: String get() = pick("此作品未被标记为 AI。", "この作品はAIとしてマークされていません。", "This work isn't flagged as AI.")

    val back: String get() = pick("返回", "戻る", "Back")
    val listSort: String get() = pick("排序与搜索", "並べ替え・検索", "Sort & search")
    val listSortSearch: String get() = pick("标题、标签或画师", "タイトル、タグ、作者", "Title, tag or artist")
    val listSortPixiv: String get() = pick("Pixiv 默认顺序", "Pixivの順番", "Pixiv's order")
    val listSortNewest: String get() = pick("最新发布", "新しい順", "Newest")
    val listSortOldest: String get() = pick("最早发布", "古い順", "Oldest")
    val listSortBookmarks: String get() = pick("收藏最多", "ブックマーク数順", "Most bookmarked")
    val listSortApply: String get() = pick("应用", "適用", "Apply")
    val listSortReset: String get() = pick("重置", "リセット", "Reset")
    fun bookmarkCount(count: Int): String = "%,d".format(count).let { pick("${it} 件作品", "${it}件の作品", "$it works") }
    fun listSortLoading(count: Int): String = pick("正在读取… $count", "読み込み中… $count", "Loading… $count")
    fun listSortIncomplete(count: Int): String = pick("仅读取了前 $count 个作品", "最初の $count 件のみ読み込みました", "Only the first $count works were read")

    val aiBookmarks: String get() = pick("收藏中的 AI 作品", "ブックマーク内のAI作品", "AI works in your bookmarks")
    val aiBookmarksOff: String get() = pick("AI 标记已关闭，请先开启。", "AIマークがオフです。先にオンにしてください。", "The AI flagger is off. Turn it on first.")
    fun aiBookmarksScanning(count: Int): String = pick("正在检查收藏… $count", "ブックマークを確認中… $count", "Checking your bookmarks… $count so far")
    fun aiBookmarksDone(ai: Int, all: Int): String = pick(
        "$all 个收藏中有 $ai 个 AI 作品。点按此处重新检查。",
        "ブックマーク${all}件中、AI作品は${ai}件。タップで再確認。",
        "$ai AI works in $all bookmarks. Tap here to check again."
    )
    fun aiBookmarksFailed(all: Int, error: String): String = pick(
        "检查 $all 个后停止：$error。点按此处重试。",
        "${all}件で停止しました：$error。タップで再試行。",
        "Stopped after $all bookmarks: $error. Tap here to try again."
    )
    val aiBookmarksWaiting: String get() = pick("Pixiv 要求放慢速度，等待 30 秒…", "Pixivの制限により30秒待機中…", "Pixiv asked to slow down, waiting 30 seconds…")
    fun aiBookmarksRemoving(done: Int, all: Int): String = pick("正在移除 $done / $all，请勿离开此页面", "削除中 $done / $all（このページを開いたままに）", "Removing $done of $all. Keep this page open.")
    val aiBookmarksTickAll: String get() = pick("全选 / 全不选", "すべて選択 / 解除", "Tick all / none")
    fun aiBookmarksRemove(count: Int): String = pick("移除收藏（$count）", "ブックマーク解除（$count）", "Remove bookmarks ($count)")
    val aiBookmarksConfirm: String get() = pick("将从你的 Pixiv 收藏中移除所选作品，无法撤销。", "選択した作品をPixivのブックマークから外します。元に戻せません。", "The ticked works are removed from your Pixiv bookmarks. This can't be undone.")
    val aiShortLabel: String get() = pick("Pixiv AI 标记", "PixivのAI表示", "Pixiv's AI label")
    fun aiShortArtist(name: String): String = pick("作者：$name", "作者：$name", "Artist: $name")

    val aiSubstringSection: String get() = pick("标签黑名单（包含匹配）", "タグブラックリスト（部分一致）", "SUBSTRING TAG BLOCKLIST")
    val aiExactSection: String get() = pick("标签黑名单（完全匹配）", "タグブラックリスト（完全一致）", "EXACT TAG BLOCKLIST")
    val aiWhitelistSection: String get() = pick("标签白名单（永不标记）", "タグホワイトリスト（除外）", "TAG WHITELIST (NEVER FLAGGED)")
    val aiAddKeyword: String get() = pick("添加关键词…", "キーワードを追加…", "Add keyword...")
    val aiAddExact: String get() = pick("添加标签…", "タグを追加…", "Add exact tag...")
    val aiAddWhitelist: String get() = pick("添加白名单标签…", "ホワイトリストに追加…", "Add whitelist tag...")
    val aiAdd: String get() = pick("添加", "追加", "Add")
    val aiClearAll: String get() = pick("全部清除", "すべて解除", "Clear All")
    val aiClearTitle: String get() = pick("清除已标记作者", "AI作者リストを消去", "Clear Flagged Artists")
    val aiClearConfirm: String get() = pick("确定要清除全部已标记的作者吗？", "マークした作者をすべて消去しますか？", "Remove every artist from the flagged list?")
    val aiCleared: String get() = pick("已清除作者列表", "リストを消去しました", "Flagged artists list cleared")
    val aiResetTags: String get() = pick("重置默认标签", "タグを初期化", "Reset Default Tags")
    val aiResetTitle: String get() = pick("重置标签", "タグを初期化", "Reset Tags")
    val aiResetConfirm: String get() = pick("恢复默认的标签黑名单并清空白名单？", "タグブラックリストを初期化し、ホワイトリストを空にしますか？", "Restore default tag blocklists and clear the whitelist?")
    val aiResetDone: String get() = pick("标签已恢复默认", "タグを初期化しました", "Tags reset to defaults")
    val aiReset: String get() = pick("重置", "初期化", "Reset")
    val aiCancel: String get() = pick("取消", "キャンセル", "Cancel")
    val aiClear: String get() = pick("清除", "解除", "Clear")

    fun aiBlockedCount(count: Int): String =
        pick("已标记作者：$count", "マーク中の作者：$count", "Flagged artists: $count")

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
