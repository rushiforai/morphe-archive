package io.github.sabopura.violatv.registry

/** Every ViolaTV feature, in the order the settings screen lists them within a group. */
object Registry {
    val selfRepair = Feature(
        id = "core.self_repair",
        group = Group.CORE,
        title = Text("Self-repair: turn off a feature that fails", "自己修復：エラーの出た機能を止める"),
        does = Text(
            "Turns off a ViolaTV feature that hits an error, so Twitch keeps working as it would without it.",
            "エラーを出した ViolaTV の機能を止め、その機能がないときと同じように Twitch を動かし続けます。",
        ),
        doesNot = Text(
            "Does not send error reports anywhere, and does not change Twitch's own settings.",
            "エラーの報告をどこにも送りません。Twitch 自身の設定も変えません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val separateApp = Feature(
        id = "install.separate_app",
        group = Group.SEPARATE_APP,
        title = Text("Install as a separate app", "別のアプリとして入れる"),
        does = Text(
            "Installs ViolaTV under its own package name, next to the official Twitch app, which stays untouched.",
            "ViolaTV を別のパッケージ名で入れ、公式の Twitch アプリと並べて使えるようにします。公式のアプリには触りません。",
        ),
        doesNot = Text(
            "Does not copy your sign-in or settings from the official app; sign in again in ViolaTV.",
            "公式のアプリのログインや設定は引き継ぎません。ViolaTV でもう一度ログインしてください。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.FAIL,
    )

    val pushNotifications = Feature(
        id = "fix.push_notifications",
        group = Group.CORE,
        title = Text("Receive push notifications", "プッシュ通知を受け取れるようにする"),
        does = Text(
            "Lets the patched app register for Twitch's push notifications, which Google refuses for a re-signed app.",
            "署名し直したアプリを Google が断るため届かなくなる Twitch のプッシュ通知を、受け取れるようにします。",
        ),
        doesNot = Text(
            "Does not contact any new server; it tells Google's servers the official app's package and certificate.",
            "新しいサーバーには通信しません。Google のサーバーに、公式のアプリのパッケージ名と証明書を伝えるだけです。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val notificationCheck = Feature(
        id = "core.notification_check",
        group = Group.CORE,
        title = Text("Check that notifications arrive", "通知が届くかを確かめる"),
        does = Text(
            "Checks at the top of these settings whether Twitch's notifications can reach this phone, and opens the fix in one tap—including " +
                "Android's one-step prompt to allow unrestricted battery use. It checks Google Play services, Google registration, " +
                "notification permission, Twitch's Live Now switch, battery limits, and each Twitch notification channel.",
            "Twitch の通知がこの端末に届くかを設定の先頭で確かめ、止めている項目を押すとその場で直す画面（電池の「制限なし」を 1 回で許可する確認など）を開きます。" +
                "Google Play 開発者サービス、Google への登録、通知の許可、Twitch の「ライブ配信中」の通知、電池の制限と、通知の種類ごとのスイッチを一覧できます。",
        ),
        doesNot = Text(
            "Does not send anything or change a setting without asking: it reads this phone's state, and you approve each fix in Android's prompt or settings " +
                "(on Samsung phones, also check Device care's Sleeping apps if notifications still stop). Which channels notify you is set in Twitch's own settings.",
            "勝手に通信したり設定を変えたりはしません。端末の状態を読むだけで、許可や変更は Android の確認画面や設定であなたが行います" +
                "（Galaxy などの端末で止まるときは、端末の「バックグラウンドでの使用を制限（スリープ状態のアプリ）」も確かめてください）。" +
                "どのチャンネルから通知が来るかは、Twitch 自身の設定で決まります。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val settingsScreen = Feature(
        id = "core.settings",
        group = Group.CORE,
        title = Text("ViolaTV settings", "ViolaTV の設定"),
        does = Text(
            "Adds this settings screen, opened from Twitch's settings and from Android's app info.",
            "この設定画面を足し、Twitch の設定と Android のアプリ情報から開けるようにします。",
        ),
        doesNot = Text(
            "Does not change Twitch's own settings; other apps can only open the screen.",
            "Twitch 自身の設定は変えません。ほかのアプリは、この画面を開くことしかできません。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.FAIL,
        internal = true,
    )

    val settingsRow = Feature(
        id = "core.settings_row",
        group = Group.CORE,
        title = Text("Add a row to Twitch's settings", "Twitch の設定に入口を足す"),
        does = Text(
            "Adds a ViolaTV row right below Preferences in Twitch's settings, drawn like Twitch's own rows.",
            "Twitch の設定の「お好み設定」のすぐ下に、Twitch の行と同じ形で ViolaTV の行を足します。",
        ),
        doesNot = Text(
            "Does not change Twitch's own rows; signed out, open ViolaTV from Android's app info instead.",
            "Twitch 自身の行は変えません。ログインしていないときは、Android のアプリ情報から開いてください。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val health = Feature(
        id = "core.health",
        group = Group.CORE,
        title = Text("Show whether each feature works", "各機能が効いているかを出す"),
        does = Text(
            "Shows at the top of these settings whether each feature works on this phone now: green when it works, grey when it is off, " +
                "yellow when it isn't available on this Twitch version, red when it stopped after an error. Yellow and red say why, with a report a tap away.",
            "この設定の最初に、各機能がこの端末でいま効いているかを出します。効いていれば緑、オフなら灰、この版の Twitch で使えなければ黄、" +
                "エラーで止まったら赤です。黄と赤には理由が付き、1 回押せば報告できます。",
        ),
        doesNot = Text(
            "Does not test the features or send anything: it reads what patching recorded, what self-repair stopped since the app started, and your switches.",
            "機能を試したり、何かを送ったりはしません。パッチを当てたときの記録、起動してから自己修復が止めたもの、スイッチの状態を読むだけです。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val updateNotice = Feature(
        id = "core.update_notice",
        group = Group.CORE,
        title = Text("Say when a new version is out", "新しい版が出たら知らせる"),
        does = Text(
            "When a newer ViolaTV is out, says so in a line at the top of these settings. It looks at most once a day, and only when you open these settings.",
            "ViolaTV の新しい版が出たら、この設定の最初に 1 行で知らせます。確かめるのは 1 日 1 回まで、この設定を開いたときだけです。",
        ),
        doesNot = Text(
            "No notification and no pop-up, and it updates nothing by itself: patch Twitch again in Morphe Manager to get the new version. " +
                "It asks GitHub for one public file with no identifier, so GitHub learns only what any web request shows (such as your IP address); " +
                "nothing about your account or settings is sent.",
            "通知やポップアップは出さず、自分では何も更新しません。新しい版にするには、Morphe Manager でパッチを当て直してください。" +
                "GitHub には公開のファイルを 1 つ、識別子なしで頼むだけなので、伝わるのはふつうの Web の通信で分かること（IP アドレスなど）だけです。" +
                "アカウントや設定のことは送りません。",
        ),
        destinations = listOf(
            Destination("raw.githubusercontent.com", Text("The number of ViolaTV's newest version, from its public bundle file on GitHub",
                "ViolaTV の最新の版の番号（GitHub に公開している束のファイルから）")),
        ),
        control = Control.SWITCH,
        // On: the check rides on opening these settings, at most once a day, asks only for a public file with
        // no identifier, and is how a viewer whose features a Twitch update broke learns the fix is out.
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val nativePlayer = Feature(
        id = "playback.native_player",
        group = Group.PLAYBACK,
        title = Text("Open live streams in the Android player", "ライブを Android 版のプレイヤーで開く"),
        does = Text(
            "Opens live channels in Twitch's Android player, where ViolaTV's playback and ad features work, " +
                "instead of the newer player Twitch moves some accounts to.",
            "ライブを、ViolaTV の再生や広告の機能が効く Twitch の Android 版のプレイヤーで開きます。" +
                "Twitch が一部のアカウントに出す新しいプレイヤーは使いません。",
        ),
        doesNot = Text(
            "Does not change the home feed or videos; the player looks and works as Twitch's own.",
            "ホームのフィードや動画は変えません。プレイヤーの見た目と操作は Twitch のものです。",
        ),
        searchTerms = Text("Native player", "ネイティブ、Android 版のプレイヤー"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Turning it on works for the next channel; turning it off only after Twitch restarts, since
        // Twitch keeps its theatre choice for the session (on a phone, 2026-11-25).
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
        parts = listOf(
            Part(
                "stream_preload",
                Text("Clearing stuck stream preloads in the Android player", "Android 版のプレイヤーで止まった先読みの解除"),
            ),
        ),
    )

    val startScreen = Feature(
        id = "fix.start_screen",
        group = Group.CORE,
        title = Text("Don't wait long at the start screen", "起動画面で長く待たない"),
        does = Text(
            "Moves on from Twitch's start screen after 3 seconds when Branch, the link service Twitch asks on every " +
                "start, has not answered. When an ad blocker or firewall drops Branch, Twitch otherwise waits about 16 seconds.",
            "Twitch が起動のたびに問い合わせるリンクのサービス（Branch）が 3 秒たっても答えないとき、起動画面から先に進めます。" +
                "広告ブロッカーやファイアウォールが Branch への通信を落とすと、Twitch は 16 秒ほど待たされます。",
        ),
        doesNot = Text(
            "Does not block or contact Branch; when Branch answers in time, nothing changes.",
            "Branch への通信を止めることも、新しく送ることもしません。Branch が間に合えば、何も変わりません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val adId = Feature(
        id = "privacy.ad_id",
        group = Group.PRIVACY,
        title = Text("Don't let Twitch read the advertising ID", "広告 ID を読ませない"),
        does = Text(
            "Removes Twitch's permission to read your advertising ID, so Google Play services gives it only zeros.",
            "Twitch が広告 ID を読む権限を外します。Google Play 開発者サービスは、Twitch に 0 だけの ID を返します。",
        ),
        doesNot = Text(
            "Does not reset or change your advertising ID for other apps.",
            "ほかのアプリの広告 ID を変えたり、リセットしたりはしません。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val recentSearches = Feature(
        id = "privacy.recent_searches",
        group = Group.PRIVACY,
        title = Text("Don't keep search history", "検索の履歴を残さない"),
        does = Text(
            "Stops Twitch from keeping your searches on the device; recent searches no longer appear under the search field.",
            "検索した言葉を Twitch が端末に残さないようにします。検索欄の下に、最近の検索が出なくなります。",
        ),
        doesNot = Text(
            "Does not change search results or suggestions, which come from Twitch's servers.",
            "検索の結果や候補は変えません。これらは Twitch のサーバーから届きます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        // Twitch reads the list once per start and keeps it in memory.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val cleanLinks = Feature(
        id = "privacy.clean_links",
        group = Group.PRIVACY,
        title = Text("Clean shared links", "共有リンクの追跡を外す"),
        does = Text(
            "Removes the markers that tell Twitch who shared a link and from where (such as ?sr=a) from the links you share or copy.",
            "共有やコピーをするリンクから、誰がどこから共有したかを Twitch に伝える印（?sr=a など）を外します。",
        ),
        doesNot = Text(
            "Keeps everything else in the link, such as a video's start time.",
            "動画の開始位置など、リンクのほかの部分はそのままです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val backgroundAudio = Feature(
        id = "playback.background_audio",
        group = Group.PLAYBACK,
        title = Text("Keep playing audio when you leave the app", "アプリを離れても音を流す"),
        does = Text(
            "Keeps a stream's audio playing when you leave Twitch, unless you choose otherwise for Background Audio in Twitch's Preferences.",
            "Twitch を離れても配信の音声を流し続けます。Twitch のお好み設定の「バックグラウンドオーディオ」で別の値を選んだ場合は、その値に従います。",
        ),
        doesNot = Text(
            "Does not change a choice you already made in Twitch's Preferences.",
            "Twitch のお好み設定で、すでに選んだ値は変えません。",
        ),
        searchTerms = Text("Background Audio, Background audio by default", "バックグラウンドオーディオ、バックグラウンド再生、裏での音声"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val mediaNotification = Feature(
        id = "playback.media_notification",
        group = Group.PLAYBACK,
        title = Text("Tint the media notification with the channel's color", "再生の通知カードをチャンネルの色で整える"),
        does = Text(
            "Draws a smooth dark gradient from the channel's icon color behind Android's media notification, keeps the channel's crisp icon, " +
                "and shows the category name without Twitch's all-caps prefix.",
            "Android の再生通知の背景をチャンネルのアイコンの色から作った落ち着いた暗いグラデーションにし、アイコンをくっきり保ち、" +
                "カテゴリ名を大文字の接頭辞なしで出します。",
        ),
        doesNot = Text(
            "Does not fetch any extra image: it uses the channel icon Twitch already loads, and falls back to ViolaTV's dark violet when an icon has no color. " +
                "Changes take effect on the next notification update.",
            "新しい画像は取りに行きません。Twitch が読み込むチャンネルのアイコンを使い、色のないアイコンでは ViolaTV の暗い紫を使います。" +
                "切り替えは次の通知の更新から反映します。",
        ),
        searchTerms = Text("lock screen, quick panel, album art, background audio notification, PLAYING", "ロック画面、クイックパネル、メディア通知、バックグラウンド再生の通知"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val audioOnly = Feature(
        id = "playback.audio_only",
        group = Group.PLAYBACK,
        title = Text("Play only the sound on mobile data or face down", "モバイル通信や伏せたときは音だけにする"),
        does = Text(
            "At the moments you tick (on mobile data, or with the phone lying face down), plays only the stream's audio and fetches " +
                "no video, which saves data and battery. Once they end, the quality you watched comes back.",
            "チェックした場面（モバイル通信のとき、端末を伏せて置いたとき）では、配信の音だけを流し、映像を取りません。" +
                "通信と電池を節約できます。その場面が終わると、見ていた画質に戻します。",
        ),
        doesNot = Text(
            "With the screen off or Twitch in the background, Twitch already plays only the audio, so nothing changes there. " +
                "The quality Twitch remembers stays, and a quality you pick in the player meanwhile is kept. Where there's no " +
                "audio-only version (clips, for one), the video stays. Face down also needs the proximity sensor covered, so holding the phone above your face doesn't count.",
            "画面を消したときや Twitch を裏にしたときは、Twitch がもともと音だけを流すので、何も変えません。" +
                "Twitch が覚えている画質は変えず、その間にプレイヤーで選んだ画質もそのままにします。音だけの版が無いもの（クリップなど）は映像のままです。" +
                "伏せたときは近接センサーが覆われていることも見るので、顔の上に持って見ているときは当てはまりません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        // It changes what the player fetches, so it waits to be asked for.
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("playback.audio_only.mobile", Text("On mobile data", "モバイル通信のとき"), true),
            Check("playback.audio_only.face_down", Text("When the phone lies face down", "端末を伏せたとき"), true),
        ),
    )

    val adServer = Feature(
        id = "ads.ad_server",
        group = Group.ADS,
        title = Text("Block ad requests", "広告の取得を止める"),
        does = Text(
            "Stops the app from fetching ads from Twitch's and Amazon's ad servers, such as the banner under the video, video ad requests and the ads in the feeds.",
            "アプリが Twitch や Amazon の広告サーバーから広告を取るのを止めます。動画の下に出る帯の広告や、動画の広告取得、フィードの広告などです。",
        ),
        doesNot = Text(
            "Does not block any other server, so watch time, channel points and Drops are recorded as usual.",
            "ほかのサーバーへの通信は止めません。視聴時間・チャンネルポイント・Drops は、いつもどおり記録されます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val stitchedAds = Feature(
        id = "ads.stitched",
        group = Group.ADS,
        title = Text("Avoid ads in the stream", "配信の中の広告を避ける"),
        does = Text(
            "When Twitch puts ads into the stream you watch, races candidate viewing sessions in parallel to play the same stream without ads, " +
                "at full quality right away where Twitch allows it (or bridging at 360p and upgrading automatically mid-break as soon as a full-quality session is ready), and goes back to yours when the ads end.",
            "Twitch が見ている配信の中に広告を入れたとき、複数の候補を並列に試して、広告の入らない 2 つ目の視聴で同じ配信を流します。" +
                "画質は Twitch が許す限り最初からそのまま（無理なときは 360p で即座につなぎ、高画質の準備ができ次第、広告の途中でも自動で昇格します）で、広告が終わると元の視聴に戻ります。",
        ),
        doesNot = Text(
            "Doesn't change your own viewing session: watch time, channel points and Drops are recorded on it as usual. " +
                "The second session asks Twitch without your account, and only while ads would play.",
            "自分の視聴そのものは変えません。視聴時間・チャンネルポイント・Drops は、いつもどおりそちらに記録されます。" +
                "2 つ目の視聴はアカウントなしで Twitch に頼み、広告が流れるはずの間だけ使います。",
        ),
        destinations = listOf(
            Destination("gql.twitch.tv", Text("Twitch's permission to watch the stream as a second session, without your account", "2 つ目の視聴の許可（アカウントなし）を Twitch に頼む")),
            Destination("usher.ttvnw.net", Text("The second session's list of the stream's qualities", "2 つ目の視聴の画質の一覧")),
            Destination("playlist.ttvnw.net", Text("The second session's list of the stream's next seconds (on a regional host of Twitch's, such as apn11.playlist.ttvnw.net)", "2 つ目の視聴の、配信の続きの一覧（apn11.playlist.ttvnw.net のような、Twitch の地域ごとの場所）")),
        ),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val clientVideoAds = Feature(
        id = "ads.client_video",
        group = Group.ADS,
        title = Text("Stop the app's own video ads", "アプリが流す動画広告を止める"),
        does = Text(
            "Stops the video ads the app fetches by itself before a stream starts or during it (the ads inside the stream are " +
                "for \"Avoid ads in the stream\"). The app's check whether you should get one gets Twitch's own answer \"no ad\", so it fetches none.",
            "配信の始まりや途中に、アプリが自分で取ってきて流す動画広告を止めます（配信の中に入っている広告は「配信の中の広告を避ける」の担当です）。" +
                "広告を出すかの確かめに Twitch 自身の「広告なし」の答えを返すので、アプリは広告を取りに行きません。",
        ),
        doesNot = Text(
            "Doesn't touch ads that are part of the stream itself, and doesn't change how watch time, channel points and Drops are recorded.",
            "配信そのものに入っている広告には触りません。視聴時間・チャンネルポイント・Drops の記録も変えません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        parts = listOf(
            Part(
                "supported_channels",
                Text("The app's own video ads on channels you support", "応援するチャンネルでのアプリの動画広告"),
                alsoFor = listOf("ads.support_channels"),
            ),
        ),
    )

    val coverStreamAds = Feature(
        id = "ads.cover",
        group = Group.ADS,
        title = Text("Cover ads in the stream", "配信の中の広告を隠す"),
        does = Text(
            "Skips overlaid audio and display ad cues over live video, and while a stitched ad inside the stream plays (one \"Avoid ads in the stream\" couldn't avoid, or any while that is off), turns its " +
                "sound off and covers the video and Twitch's countdown with a quiet notice (and a shortcut to the ad-free proxy setting while that is off). " +
                "The sound comes back as it was when the stream returns.",
            "ライブ映像に重ねて届く音声広告・縮小枠広告の合図を遮断し、配信の中の広告が流れる間（「配信の中の広告を避ける」で避けられなかったとき、またはそれがオフのとき）は音を消し、" +
                "映像と Twitch のカウントダウン表示を静かな案内画面で隠します（プロキシがオフのときは設定への案内も出します）。" +
                "配信に戻ると、音は元のとおりに戻ります。",
        ),
        doesNot = Text(
            "Doesn't skip an ad inside the stream itself: that break still plays muted for its length and counts as watched, while overlaid audio and display ad cues are stopped before they start.",
            "配信の映像自体に入った広告は飛ばしません（消音のまま最後まで流れ、見たものとして数えられます。ライブ映像に重ねる音声・縮小枠広告は始まる前に止めます）。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        parts = listOf(
            Part(
                "warm_preload",
                Text("Covering ads that start during stream preload", "配信の先読み中に始まる広告の消音と非表示"),
            ),
            Part(
                "player_handoff",
                Text("Keeping ads covered when the player moves between screens", "画面を移ったときも広告を隠す"),
            ),
        ),
    )

    val usageReports = Feature(
        id = "privacy.usage_reports",
        group = Group.PRIVACY,
        title = Text("Stop usage reports", "利用状況の送信を止める"),
        does = Text(
            "Stops the reports the app sends Twitch about how you use it, such as the screens you open, what you tap and how the video plays.",
            "アプリが Twitch に送る利用状況の報告を止めます。開いた画面、押したもの、動画の再生の様子などです。",
        ),
        doesNot = Text(
            "Still sends the one report that records watch time, so channel points, watch streaks and Drops are earned as usual.",
            "視聴時間を記録する報告だけは送ります。チャンネルポイント・連続視聴記録・Drops は、いつもどおり貯まります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val linkTracking = Feature(
        id = "privacy.link_tracking",
        group = Group.PRIVACY,
        title = Text("Stop Branch's install tracking", "どのリンクから来たかの追跡（Branch）を止める"),
        does = Text(
            "Puts Branch, the service Twitch uses to learn which link or ad brought you to the app, into its own no-tracking mode, so it stops reporting your device and what you do.",
            "Twitch が「どのリンクや広告からアプリに来たか」を調べるのに使う Branch というサービスを、Branch 自身の「追跡しない」動きに切り替えます。端末の情報や操作を送らなくなります。",
        ),
        doesNot = Text(
            "Links to twitch.tv still open the channel or video they point to.",
            "twitch.tv のリンクは、これまでどおり行き先のチャンネルや動画を開きます。",
        ),
        searchTerms = Text("Stop link tracking, Branch", "リンクの追跡"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Branch reads its tracking state when the app starts.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val crashReports = Feature(
        id = "privacy.crash_reports",
        group = Group.PRIVACY,
        title = Text("Don't send crash reports", "クラッシュの報告を送らない"),
        does = Text(
            "Stops the app from sending Twitch reports when it crashes or runs into errors (Firebase Crashlytics), which carry details of your device.",
            "アプリが落ちたときやエラーのときに、端末の詳しい情報を含む報告を Twitch に送るのを止めます（Firebase Crashlytics）。",
        ),
        doesNot = Text(
            "Does not change how the app behaves when it crashes; notifications keep working.",
            "落ちたときのアプリの動きは変わりません。通知は、これまでどおり届きます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Crashlytics decides at start whether it may collect.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val anrWatchdog = Feature(
        id = "privacy.anr_watchdog",
        group = Group.PRIVACY,
        title = Text("Stop the freeze watchdog", "フリーズの監視を止める"),
        does = Text(
            "Stops Twitch's freeze watchdog from waking the app every 5 seconds while both \"Stop usage reports\" and \"Don't send crash reports\" are on. " +
                "Since freeze reports go out only through those two channels, stopping the timer saves background wakeups when neither is sent.",
            "「利用状況の送信を止める」と「クラッシュの報告を送らない」の両方がオンの間、5 秒ごとにアプリを起こすフリーズ監視を止めます。" +
                "フリーズの記録はその 2 つにしか送られないため、どちらも送らない間は監視自体を止めて無駄な起床を減らします。",
        ),
        doesNot = Text(
            "Does nothing while either of those reports is sent. Android still tells you when the app stops responding.",
            "どちらかの報告を送る設定のときは何もしません。アプリが応答しないときは、これまでどおり Android が知らせます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // The watchdog starts with the app.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val comscore = Feature(
        id = "privacy.comscore",
        group = Group.PRIVACY,
        title = Text("Don't start Comscore", "Comscore を起動しない"),
        does = Text(
            "Keeps Comscore's audience measurement from loading or starting, so nothing is sent to scorecardresearch.com or zqtk.net. " +
                "Without this, Twitch starts Comscore on every launch and reports each time the player goes to the background or returns.",
            "視聴計測サービスの Comscore を読み込みも起動もせず、scorecardresearch.com と zqtk.net に何も送りません。" +
                "オフのままでは起動のたびに動き、プレイヤーが裏に回るたびにも通信します。",
        ),
        doesNot = Text(
            "Does not change what you see, or your cookie and privacy choices.",
            "画面の表示や、Cookie とプライバシーの選択は変わりません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Comscore starts with the main screen and then runs until the app closes.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val experimentRefresh = Feature(
        id = "privacy.experiment_refresh",
        group = Group.PRIVACY,
        title = Text("Fetch experiments only at start", "実験の設定は起動のときだけ取る"),
        does = Text(
            "Fetches Twitch's experiment settings (Eppo, from assets.twitch.tv) once at launch and stops the 15-minute background repeats, " +
                "so behavior doesn't shift mid-session.",
            "Twitch の実験設定（Eppo、assets.twitch.tv）を起動時の 1 回だけ取り、15 分ごとの裏での取り直しを止めます。" +
                "使っている途中でアプリの動きが変わらなくなります。",
        ),
        doesNot = Text(
            "The experiments' settings still update the next time the app starts.",
            "実験の設定は、次にアプリを起動したときに新しくなります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // The repeats are set up when the app starts.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val engage = Feature(
        id = "privacy.engage",
        group = Group.PRIVACY,
        title = Text("Don't share what you watch with Google", "見たものを Google の画面に出さない"),
        does = Text(
            "Stops Twitch from publishing the channels you watched and its recommendations to Google's own screens, " +
                "such as Google Play's \"Continue watching\" (Google Engage), and the background job that does it every " +
                "15 minutes. A job set up before is cancelled.",
            "Twitch が、見たチャンネルやおすすめを Google の画面（Google Play の「続きを見る」など。Google Engage という仕組み）に" +
                "出すのと、そのために 15 分ごとに裏で動く作業を止めます。前に予約された作業も取り消します。",
        ),
        doesNot = Text(
            "Does not change Twitch's own home, history or recommendations.",
            "Twitch のアプリの中のホーム・履歴・おすすめは変わりません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Twitch sets up the job when the app starts.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val surveys = Feature(
        id = "privacy.surveys",
        group = Group.PRIVACY,
        title = Text("Don't show surveys", "アンケートを出さない"),
        does = Text(
            "Keeps Sprig, the survey service Twitch uses in some countries, from starting, so it doesn't show surveys, " +
                "record the screen for them, or send anything to sprig.com.",
            "Twitch が一部の国で使うアンケートのサービス Sprig を起動しないようにします。アンケートを出さず、" +
                "そのための画面の記録もせず、sprig.com に何も送りません。",
        ),
        doesNot = Text(
            "Does not change anything else in the app.",
            "アプリのほかの所は変わりません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Once started, Sprig runs until the app closes.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val nielsen = Feature(
        id = "privacy.nielsen",
        group = Group.PRIVACY,
        title = Text("Don't send Nielsen measurement pings", "Nielsen に視聴の計測を送らない"),
        does = Text(
            "Stops the pings Twitch's Android player sends Nielsen (imrworldwide.com) while you watch one of the few " +
                "channels Nielsen measures.",
            "Nielsen が視聴を計測する一部のチャンネルを見ている間に、Twitch の Android 版のプレイヤーが Nielsen" +
                "（imrworldwide.com）に送る知らせを止めます。",
        ),
        doesNot = Text(
            "Those channels play as usual.",
            "そのチャンネルは、いつもどおり再生します。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val nextVideo = Feature(
        id = "playback.next_video",
        group = Group.PLAYBACK,
        title = Text("Don't play the next video by itself", "次の動画を自動で再生しない"),
        does = Text(
            "When a video ends, the next recommended video no longer starts on its own when the countdown runs out.",
            "動画が終わったとき、おすすめの次の動画が、カウントダウンのあとに勝手に始まらないようにします。",
        ),
        doesNot = Text(
            "The next video still starts when you tap it.",
            "次の動画を押せば、これまでどおり再生します。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val feedAutoplay = Feature(
        id = "playback.feed_autoplay",
        group = Group.PLAYBACK,
        title = Text("Don't autoplay previews and clips", "プレビューとクリップを自動で再生しない"),
        does = Text(
            "Previews in Home, its feed and a category's pages don't start playing by themselves, and the clips feed doesn't " +
                "move on to the next clip by itself.",
            "ホーム・フィード・カテゴリのページのプレビューが勝手に再生されず、クリップのフィードも次のクリップへ勝手に進みません。",
        ),
        doesNot = Text(
            "It works as Twitch's Video Autoplaying set to Never does, but Twitch's own settings stay as you set them. A preview or " +
                "clip still plays when you tap it, and in the full-screen feed the stream you swipe to plays. In the clips feed, the " +
                "clip's menu gets Twitch's switch to move on to the next clip; once you turn it on there, clips move on again.",
            "Twitch の「ビデオ自動再生」を「不可」にしたときと同じ動きですが、Twitch の設定は変えず、選んだ値もそのままです。押せば、これまでどおり" +
                "再生し、全画面のフィードではスワイプで選んだ配信を再生します。クリップのフィードでは、クリップのメニューに Twitch の" +
                "「次のクリップへ自動で進む」のスイッチが出ます。そこでオンにすると、また次へ進みます。",
        ),
        searchTerms = Text("Video Autoplaying, autoplay", "ビデオ自動再生、自動再生"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // The feeds read the setting when they are made.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val updatePrompts = Feature(
        id = "fix.update_prompts",
        group = Group.CORE,
        title = Text("Don't ask to update", "更新を求めない"),
        does = Text(
            "Stops Twitch from asking you to update the app from Google Play. A patched app can't be updated " +
                "from Google Play; update it by patching a newer Twitch.",
            "Google Play からアプリを更新するよう Twitch が求める画面を出さないようにします。パッチを当てたアプリは " +
                "Google Play からは更新できないので、新しい Twitch にパッチを当て直して更新します。",
        ),
        doesNot = Text(
            "Does not change Google Play or its own updates of other apps.",
            "Google Play そのものや、ほかのアプリの更新は変わりません。",
        ),
        searchTerms = Text("update", "アップデート"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Twitch asks Google Play when its start screen opens.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val shippedScreens = Feature(
        id = "fix.shipped_screens",
        group = Group.CORE,
        title = Text("Don't let Twitch swap its screens' code", "画面の中身の自動の差し替えを止める"),
        does = Text(
            "Stops Twitch from replacing the code of its newer screens over the air (about 20 MB from assets.twitch.tv) without an app update, " +
                "so ViolaTV's features don't suddenly break between updates. Any code downloaded earlier stays on the phone and returns if you turn this off.",
            "アプリの更新なしに新しい画面の中身を assets.twitch.tv から落として差し替える（約 20 MB）のを止め、" +
                "ViolaTV の機能が急に効かなくなるのを防ぎます。前に落とした中身は端末に残り、オフにすれば元どおり使われます。",
        ),
        doesNot = Text(
            "Fixes and new features Twitch sends this way arrive only with a newer Twitch version (patched again). " +
                "Twitch still asks every few minutes whether there is new code (two small files). Experiments, " +
                "the other screens and what Twitch's servers answer are not affected.",
            "Twitch がこの方法で送る直しや新しい機能は、新しい版の Twitch（パッチを当て直したもの）で届きます。" +
                "新しい中身があるかは、これまでどおり数分ごとに確かめます（小さなファイル 2 つ）。" +
                "実験、ほかの画面、Twitch のサーバーの答えは変わりません。",
        ),
        searchTerms = Text("over the air, Keep Twitch's screens as installed", "画面の中身を入れた版のまま保つ"),
        destinations = listOf(),
        control = Control.SWITCH,
        // On: ViolaTV is checked against the code that ships with the Twitch version it supports, and Twitch
        // sends new code to versions it is already out for (2026-11-29: to half of 32.0.0); its fixes come with the
        // next Twitch version, which ViolaTV follows anyway.
        defaultOn = true,
        // React Native's host picks its code when it starts.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val channelPoints = Feature(
        id = "rewards.channel_points",
        group = Group.REWARDS,
        title = Text("Claim channel points bonuses", "ポイントのボーナスを自動で受け取る"),
        does = Text(
            "Claims a channel's bonus chest as soon as it appears while you watch, with the same request as tapping it.",
            "チャンネルを見ているときにボーナスの箱が出たら、すぐに受け取ります。箱を押したときと同じ通信です。",
        ),
        doesNot = Text(
            "Works only while you are signed in and watching in the app's player, as the chest itself does. " +
                "Earns no more points than watching gives.",
            "箱そのものと同じく、ログインしてアプリのプレイヤーで見ているときだけ働きます。見て得られる分より多くのポイントは増えません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val drops = Feature(
        id = "rewards.drops",
        group = Group.REWARDS,
        title = Text("Claim Drops", "Drops を自動で受け取る"),
        does = Text(
            "Claims a Drop as soon as the channel's Drops notice shows it can be claimed, as tapping its Claim button does.",
            "チャンネルの Drops のお知らせが「受け取れる」になったら、すぐに受け取ります。受け取るボタンを押したときと同じです。",
        ),
        doesNot = Text(
            "Works only while you are signed in and watching a channel with Drops, as the notice itself does; Drops earned " +
                "elsewhere stay in your inventory.",
            "お知らせそのものと同じく、ログインして Drops のあるチャンネルを見ているときだけ働きます。ほかで得た Drops は、" +
                "これまでどおりインベントリに残ります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val danmaku = Feature(
        id = "danmaku.chat",
        group = Group.DANMAKU,
        title = Text("Fly chat across the video (danmaku)", "チャットを映像の上に流す（弾幕）"),
        does = Text(
            "Sends live chat messages, and a video's chat replay as it plays, flying across the player from right to left, " +
                "as on Niconico. Emotes fly as their images once those have loaded. You can pick the text color (very dark " +
                "colors switch to a white outline to stay readable), filter to text only or emotes and emojis only, and " +
                "keep a strip of the picture clear: the top, where scores and titles often are, the bottom, where subtitles " +
                "are, or both. While the player's controls show, the messages fade so the buttons stay easy to see.",
            "ライブのチャットの発言と、動画のチャットリプレイの発言（再生に合わせて）を、ニコニコ動画のように" +
                "プレイヤーの上で右から左へ流します。エモートは、画像を読み込んだあとは画像で流します。" +
                "文字の色（暗い色では読みやすさを保つため自動で白縁取りになります）や、流す発言の絞り込み（文字だけ・エモートと絵文字だけ）、" +
                "映像の帯をよけて流す範囲（スコアや題名が多い上の帯、字幕の出る下の帯、その両方）を選べます。" +
                "プレイヤーの操作が出ている間は、ボタンが見やすいように薄くします。",
        ),
        doesNot = Text(
            "Messages that \"Hide and highlight messages\" (Chat) hides don't fly: to keep words out of danmaku, list them there. " +
                "Highlighted messages stay purple even with a custom text color. " +
                "After a seek, older messages don't fly all at once; " +
                "animated emotes fly still. The strips kept clear are set places (the top 15% or the bottom 25% of the " +
                "picture): it doesn't look at the video, so a face camera in a corner isn't avoided. The picture is taken " +
                "as 16:9 in the middle of the player, so for a vertical stream or a picture zoomed to fill the screen the " +
                "strips are near, not exact. Where not even one line fits between the strips, no messages fly.",
            "「発言を隠す・目立たせる」（チャット）で隠す発言は流しません。弾幕に流したくない言葉は、そこに書きます。" +
                "目立たせた発言は、文字の色を変えても紫のまま流れます。" +
                "シークしたときに、前の発言をまとめて流すことは" +
                "しません。動くエモートは止まった絵で流します。よける帯は決まった場所（映像の上の 15% か下の 25%）で、" +
                "映像の中身は見ないので、隅の顔のワイプなどはよけません。映像はプレイヤーの真ん中の 16:9 と見て計るので、" +
                "縦の配信や、画面いっぱいに広げた映像では、帯の位置はおおよそです。帯の間に 1 行も入らないときは流しません。",
        ),
        searchTerms = Text("Danmaku, Niconico, flying comments, color, emoji filter", "弾幕、ニコニコ、コメント、文字の色、絵文字フィルター"),
        destinations = listOf(
            Destination("static-cdn.jtvnw.net", Text("The images of Twitch's emotes in the messages that fly", "流す発言の中の Twitch のエモートの画像")),
            Destination("cdn.betterttv.net", Text("The images of BetterTTV emotes in the messages that fly", "流す発言の中の BetterTTV のエモートの画像")),
            Destination("cdn.frankerfacez.com", Text("The images of FrankerFaceZ emotes in the messages that fly", "流す発言の中の FrankerFaceZ のエモートの画像")),
            Destination("cdn.7tv.app", Text("The images of 7TV emotes in the messages that fly", "流す発言の中の 7TV のエモートの画像")),
        ),
        control = Control.SWITCH,
        // It covers the video, so it waits to be asked for.
        defaultOn = false,
        // The layer is laid over the player whether on or off, so the switch (and the player's button) works at once.
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "danmaku.chat.speed", Text("Speed", "速さ"),
                listOf(Option("slow", Text("Slow", "ゆっくり")), Option("normal", Text("Standard", "標準")), Option("fast", Text("Fast", "速い"))),
                "normal",
            ),
            Choice(
                "danmaku.chat.size", Text("Text size", "文字の大きさ"),
                listOf(Option("small", Text("Small", "小")), Option("normal", Text("Standard", "標準")), Option("large", Text("Large", "大"))),
                "normal",
            ),
            Choice(
                "danmaku.chat.color", Text("Text color", "文字の色"),
                listOf(
                    Option("white", Text("White", "白")),
                    Option("yellow", Text("Yellow", "黄")),
                    Option("cyan", Text("Cyan", "水色")),
                    Option("green", Text("Green", "緑")),
                    Option("pink", Text("Pink", "ピンク")),
                    Option("orange", Text("Orange", "オレンジ")),
                    Option("black", Text("Black (white outline)", "黒（白縁取り）")),
                    Option("custom", Text("Custom hex color", "好きな色（#RRGGBB）")),
                ),
                "white",
            ),
            Choice(
                "danmaku.chat.opacity", Text("Opacity", "濃さ"),
                listOf(Option("50", Text("50%", "50%")), Option("75", Text("75%", "75%")), Option("100", Text("100%", "100%"))),
                "100",
            ),
            Choice(
                "danmaku.chat.area", Text("Area", "流す範囲"),
                listOf(Option("top", Text("Top third", "上の 3 分の 1")), Option("half", Text("Top half", "上半分")), Option("full", Text("Whole player", "全体"))),
                "full",
            ),
            Choice(
                "danmaku.chat.keep_clear", Text("Keep clear", "よける所"),
                listOf(
                    Option("none", Text("Nothing", "なし")),
                    Option("top", Text("The top (scores, titles)", "上の帯（スコア・題名）")),
                    Option("bottom", Text("The bottom (subtitles)", "下の帯（字幕）")),
                    Option("both", Text("The top and the bottom", "上と下の帯")),
                ),
                "none",
            ),
            Choice(
                "danmaku.chat.filter", Text("Filter messages", "流す発言"),
                listOf(
                    Option("all", Text("All messages", "すべて")),
                    Option("text_only", Text("Text only (strip emotes and emojis)", "文字だけ（エモート・絵文字を除く）")),
                    Option("emoji_only", Text("Emotes and emojis only", "エモート・絵文字だけ")),
                ),
                "all",
            ),
        ),
        lists = listOf(
            WordList(
                "danmaku.chat.color_hex", Text("Custom color", "好きな色のコード"),
                Text("Hex color such as #FFE066 or #181818", "#FFE066 や #181818 のような 6 桁の色コード"),
                onlyWhen = When("danmaku.chat.color", "custom"),
            ),
        ),
    )

    val danmakuButton = Feature(
        id = "danmaku.button",
        group = Group.DANMAKU,
        title = Text("Put a danmaku button in the player", "プレイヤーに弾幕ボタンを置く"),
        does = Text(
            "Puts a button left of the player's settings (gear) button. Tap it to turn danmaku on or off there and then; " +
                "long-press it to open danmaku's settings. With danmaku off, the button is crossed out.",
            "プレイヤーの歯車ボタンの左にボタンを置きます。押すとその場で弾幕をオン・オフし、長押しすると弾幕の設定を開きます。" +
                "弾幕がオフのときは、斜線の入った形になります。",
        ),
        doesNot = Text(
            "It shows with the player's other buttons, so not on a feed's preview, which has none.",
            "プレイヤーのほかのボタンと一緒に出るので、ボタンのないフィードのプレビューには出ません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val danmakuTranslate = Feature(
        id = "danmaku.translate",
        group = Group.DANMAKU,
        title = Text("Translate danmaku automatically", "弾幕を自動で訳す"),
        does = Text(
            "Translates foreign-language messages in danmaku before they fly across the video, in live chat and in a video's " +
                "chat replay. Custom emotes stay alongside the translated text. You can pick the display format (translation " +
                "only, original then translation, or translation then original), the target language, languages to skip, and " +
                "the translation service: Google Translate (default, no account), this phone (Android 12+), DeepL with your " +
                "own key, or MyMemory.",
            "ライブのチャットと動画のチャットリプレイで、別の言語の発言を訳してから弾幕として流します。エモートは訳文の横に残ります。" +
                "表示形式（訳文だけ・原文の後ろに訳文・訳文の後ろに原文）、訳す先の言語、訳さない言語、訳し方（既定の Google 翻訳・" +
                "この端末・DeepL・MyMemory）を選べます。",
        ),
        doesNot = Text(
            "It only runs while \"Fly chat across the video (danmaku)\" is on. Messages with no letters (only emotes, emojis, " +
                "numbers or links), or in the target or skipped languages, fly as they are without being sent. If a service " +
                "fails or hits its rate limit, the original message still flies. Each distinct text is kept in memory until " +
                "the app closes.",
            "「チャットを映像の上に流す（弾幕）」がオンのときだけ動きます。文字のない発言（エモート・絵文字・数字・リンクだけ）や、" +
                "訳す先・訳さない言語の発言は送らずそのまま流します。翻訳に失敗したときや上限に達したときも、元の発言をそのまま流します。" +
                "同じ文は一度だけ訳し、アプリを閉じるまで覚えます。",
        ),
        searchTerms = Text("Danmaku translation, Niconico comments translate, DeepL, Google Translate", "弾幕翻訳、自動翻訳、ニコニココメント翻訳、DeepL、Google翻訳"),
        destinations = listOf(
            Destination("translate.googleapis.com", Text("The words of a danmaku message to translate, when you pick Google Translate", "訳す弾幕の発言の言葉（Google 翻訳を選んだとき）")),
            Destination("api.mymemory.translated.net", Text("The words of a danmaku message to translate, when you pick MyMemory", "訳す弾幕の発言の言葉（MyMemory を選んだとき）")),
            Destination("api-free.deepl.com", Text("The words of a danmaku message to translate, with your DeepL API Free key, when you pick DeepL", "訳す弾幕の発言の言葉と、DeepL API Free のキー（DeepL を選んだとき）")),
            Destination("api.deepl.com", Text("The same, when your DeepL key is a paid (Pro) one", "同じもの（DeepL のキーが有料の Pro のとき）")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "danmaku.translate.style", Text("Display format", "表示形式"),
                listOf(
                    Option("replace", Text("Translation only", "訳文だけ")),
                    Option("original_first", Text("Original + translation", "原文（訳文）")),
                    Option("translated_first", Text("Translation + original", "（訳文）原文")),
                ),
                "replace",
            ),
            Choice(
                "danmaku.translate.language", Text("Translate into", "訳す先の言語"),
                listOf(
                    Option("device", Text("Phone language", "端末の言語")),
                    Option("ja", Text("Japanese", "日本語")),
                    Option("en", Text("English", "英語")),
                    Option("ko", Text("Korean", "韓国語")),
                    Option("zh-Hans", Text("Chinese (Simplified)", "中国語（簡体字）")),
                    Option("zh-Hant", Text("Chinese (Traditional)", "中国語（繁体字）")),
                    Option("es", Text("Spanish", "スペイン語")),
                    Option("fr", Text("French", "フランス語")),
                    Option("de", Text("German", "ドイツ語")),
                    Option("pt", Text("Portuguese", "ポルトガル語")),
                    Option("ru", Text("Russian", "ロシア語")),
                    Option("id", Text("Indonesian", "インドネシア語")),
                    Option("th", Text("Thai", "タイ語")),
                    Option("vi", Text("Vietnamese", "ベトナム語")),
                ),
                "device",
            ),
            Choice(
                "danmaku.translate.service", Text("Translate with", "訳し方"),
                listOf(
                    Option("google", Text("Google Translate (online, no account)", "Google 翻訳（外部、アカウント不要）")),
                    Option("device", Text("This phone (nothing is sent)", "この端末（何も送らない）")),
                    Option("deepl", Text("DeepL (online, your key)", "DeepL（外部、自分のキー）")),
                    Option("mymemory", Text("MyMemory (online, no key)", "MyMemory（外部、キー不要）")),
                ),
                "google",
            ),
        ),
        lists = listOf(
            WordList(
                "danmaku.translate.exclude", Text("Languages to skip", "訳さない言語"),
                Text("Language codes such as en, ko, zh-TW (one per line or comma-separated)", "en、ko、zh-TW などの言語コード（改行かカンマ区切り）"),
            ),
            WordList(
                "danmaku.translate.deepl_key", Text("DeepL API key", "DeepL の API キー"),
                Text("Your DeepL API key (a key entered in any translation feature is shared automatically when left blank)",
                    "DeepL の API キー（どれか 1 つの翻訳機能に入れれば、空欄のほかの翻訳機能でも自動で共用します）"),
                onlyWhen = When("danmaku.translate.service", "deepl"),
                secret = true,
            ),
        ),
    )

    val thirdPartyEmotes = Feature(
        id = "emotes.third_party",
        group = Group.EMOTES,
        title = Text("Show BetterTTV, FrankerFaceZ and 7TV emotes", "BetterTTV・FrankerFaceZ・7TV のエモートを出す"),
        does = Text(
            "Shows BetterTTV, FrankerFaceZ and 7TV emotes in live chat, video chat replay, the emote picker and typing suggestions. " +
                "Long-press an emote in the picker to favorite it, and 7TV zero-width overlays draw over the emote before them.",
            "ライブと動画のチャット、エモート一覧、入力中の候補に BetterTTV・FrankerFaceZ・7TV のエモートを出します。" +
                "一覧の長押しでお気に入りに入れられ、7TV の重ねるエモートも前のエモートに重ねて表示します。",
        ),
        doesNot = Text(
            "Twitch's Frequently Used set doesn't keep them. The emote picker and danmaku show animated ones still, and a " +
                "zero-width emote with no emote right before it is shown on its own.",
            "Twitch の「頻繁に使用」には入りません。エモートの一覧と弾幕では、動くエモートは止まった絵です。" +
                "すぐ前にエモートのない重ねるエモートは、それだけで出します。",
        ),
        searchTerms = Text("BTTV, FFZ, 7TV", "BTTV、FFZ、7TV、スタンプ"),
        destinations = listOf(
            Destination("api.betterttv.net", Text("The BetterTTV emotes of the channel you watch, and the ones for everyone", "見ているチャンネルと全体の BetterTTV のエモートの一覧")),
            Destination("cdn.betterttv.net", Text("The images of those BetterTTV emotes", "その BetterTTV のエモートの画像")),
            Destination("api.frankerfacez.com", Text("The FrankerFaceZ emotes of the channel you watch, and the ones for everyone", "見ているチャンネルと全体の FrankerFaceZ のエモートの一覧")),
            Destination("cdn.frankerfacez.com", Text("The images of those FrankerFaceZ emotes", "その FrankerFaceZ のエモートの画像")),
            Destination("7tv.io", Text("The 7TV emotes of the channel you watch, and the ones for everyone", "見ているチャンネルと全体の 7TV のエモートの一覧")),
            Destination("cdn.7tv.app", Text("The images of those 7TV emotes", "その 7TV のエモートの画像")),
        ),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val exactCounts = Feature(
        id = "interface.exact_counts",
        group = Group.INTERFACE,
        title = Text("Show exact numbers", "数を省略せずに出す"),
        does = Text(
            "Shows viewers, followers and other counts in full, such as 12,834 instead of 12.8K.",
            "視聴者数やフォロワー数などを、「1.28万」ではなく「12,834」のように省略せずに出します。",
        ),
        doesNot = Text(
            "Twitch's newer screens, such as the Home you get signed in, keep the short form.",
            "ログインしたときのホームなど、Twitch の新しい画面では、省略した形のままです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val matureWarning = Feature(
        id = "interface.mature_warning",
        group = Group.INTERFACE,
        title = Text("Skip the mature warning and hide content labels", "成人向けの確認を飛ばし、コンテンツのラベルを隠す"),
        does = Text(
            "Opens streams marked for mature audiences without the warning first, and hides the content classification label on them.",
            "成人向けと示された配信を、先に出る確認の画面なしで開きます。配信に付くコンテンツの分類のラベルも隠します。",
        ),
        doesNot = Text(
            "The newer player, which some accounts get while \"Open live streams in the Android player\" is off, still shows the warning.",
            "「ライブを Android 版のプレイヤーで開く」をオフにしたときに一部のアカウントで出る新しいプレイヤーでは、確認の画面が出ます。",
        ),
        searchTerms = Text("Mature, content classification, age-restricted", "Mature、コンテンツの分類、年齢制限、成人向け"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val raids = Feature(
        id = "playback.raids",
        group = Group.PLAYBACK,
        title = Text("Stay when a raid starts", "レイドで移動しない"),
        does = Text(
            "When the channel you watch raids another one, you stay where you are; a note at the bottom offers to go along.",
            "見ているチャンネルが別のチャンネルにレイドしても、移動しません。画面の下に、一緒に移るための案内を出します。",
        ),
        doesNot = Text(
            "The newer player, which some accounts get while \"Open live streams in the Android player\" is off, still follows raids.",
            "「ライブを Android 版のプレイヤーで開く」をオフにしたときに一部のアカウントで出る新しいプレイヤーでは、これまでどおりレイド先へ移ります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val amoled = Feature(
        id = "interface.amoled",
        group = Group.INTERFACE,
        title = Text("Make dark mode backgrounds black", "ダークモードの背景を真っ黒にする"),
        does = Text(
            "In dark mode, turns the app's dark grey backgrounds pure black, which saves power on OLED screens.",
            "ダークモードで、アプリの濃い灰色の背景を真っ黒にします。有機 EL の画面では電池の持ちが良くなります。",
        ),
        doesNot = Text(
            "Some parts drawn by Twitch's newer screens keep their grey, and light mode is unchanged.",
            "Twitch の新しい画面で描かれる一部は灰色のままです。ライトモードは変わりません。",
        ),
        searchTerms = Text("Black background, AMOLED, OLED", "真っ黒の背景、AMOLED、有機 EL"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val nocturne = Feature(
        id = "interface.nocturne",
        group = Group.APPEARANCE,
        title = Text("Use the ViolaTV theme", "ViolaTVのテーマを使う"),
        does = Text(
            "Applies ViolaTV's colors, fonts and rounded controls to the player, chat, settings and bottom bar. " +
                "Supports light and dark modes. Turn it off and restart the app to restore Twitch's original look.",
            "プレイヤー、チャット、設定、下部バーの配色・フォント・操作ボタンをViolaTVのデザインに変更します。" +
                "ライトモードとダークモードに対応します。オフにしてアプリを再起動すると、Twitch の元の見た目に戻ります。",
        ),
        doesNot = Text(
            "Twitch's newer screens (the Home you get signed in, Browse, a channel's page) take only its colors and keep Twitch's type. " +
                "With \"Make dark mode backgrounds black\" also on, the other screens' backgrounds turn pure black and the rest keeps this theme.",
            "Twitch の新しい画面（ログインしたときのホーム・ブラウズ・チャンネルのページ）は、色だけが変わり、字は Twitch のままです。" +
                "「ダークモードの背景を真っ黒にする」も一緒にオンなら、それ以外の画面の背景は真っ黒になり、ほかはこのテーマのままです。",
        ),
        searchTerms = Text("Nocturne, Inter, Use a calmer theme", "Nocturne、見た目、Inter、落ち着いたテーマにする"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    /** The player tools the bar can pin, in the order its sheet lists them (playback.Tools has the same ids). */
    private val clearStageTools = listOf(
        Option("quality", Text("Quality", "画質")),
        Option("audio_only", Text("Audio only", "音声のみ")),
        Option("captions", Text("Live captions", "リアルタイム字幕")),
        Option("reload", Text("Reload", "再読み込み")),
        Option("sleep_timer", Text("Sleep timer", "スリープタイマー")),
        Option("danmaku", Text("Danmaku", "弾幕")),
        Option("speed", Text("Speed", "再生速度")),
        Option("mute", Text("Mute", "消音")),
        Option("lock", Text("Lock the screen", "画面のロック")),
        Option("chapters", Text("Chapters", "チャプター")),
        Option("catch_up", Text("Catch up", "追いつく")),
    )

    private val clearStagePinOptions = listOf(Option("none", Text("None", "なし"))) + clearStageTools

    val clearStage = Feature(
        id = "interface.clear_stage",
        group = Group.APPEARANCE,
        title = Text("Put player tools by the message box", "入力欄の近くにプレイヤー操作を置く"),
        does = Text(
            "Puts up to two pinned player tools and a tools menu button right beside the chat message box, within thumb reach and adding no bar height. " +
                "The menu opens quality, audio only, live captions, reload, sleep timer and danmaku, plus speed, catch up, mute, lock and chapters while their features are on; showing a tool also enables its required feature. Hiding one leaves its feature, pins and hold menu preferences unchanged.",
            "チャットの入力欄の横に、高さを足さず親指の届く位置へ、ピン留めしたプレイヤー操作（0〜2 つ）と操作一覧ボタンを置きます。" +
                "一覧からは画質・音声のみ・リアルタイム字幕・再読み込み・スリープタイマー・弾幕と、機能がオンのあいだは再生速度・追いつく・消音・ロック・チャプターを開け、「表示項目」で操作を選ぶと必要な機能も有効になります。隠しても機能やピン、長押しの設定は変わりません。",
        ),
        doesNot = Text(
            "Adds no tool of its own: each button runs the same feature as the player's settings. Reload and Sleep timer work " +
                "here with their own switches off (setting a timer turns the Sleep timer switch on, which the timer needs); the " +
                "other tools show while their features are on. While you type, Twitch's row comes back as it was. Turning the " +
                "switch off brings back Twitch's message bar at once; turned on, the buttons come the next time a stream opens.",
            "独自の操作は足しません。どのボタンも、プレイヤーの設定と同じ機能を動かします。再読み込みとスリープタイマーは、" +
                "それぞれのスイッチがオフでもここから使えます（タイマーを設定すると、タイマーが動くのに要るスリープタイマーの" +
                "スイッチがオンになります）。ほかの操作は、その機能がオンのあいだだけ出ます。文字を打つあいだは Twitch の元の" +
                "並びに戻ります。オフにするとすぐに Twitch の入力欄に戻り、オンにすると次に配信を開いたときからボタンが出ます。",
        ),
        searchTerms = Text("Clear Stage, message box, player tools", "Clear Stage、入力欄の横の操作"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "interface.clear_stage.place",
                Text("Where the tools sit", "操作を置く場所"),
                listOf(
                    Option("bar", Text("In the message bar", "入力欄の行")),
                    Option("row", Text("Always a row above it", "その上にいつも 1 列")),
                ),
                "bar",
            ),
            Choice(
                "interface.clear_stage.pin1",
                Text("First pinned tool", "1 つ目のピン"),
                clearStagePinOptions,
                "reload",
                onlyWhen = When("interface.clear_stage.place", "bar"),
            ),
            Choice(
                "interface.clear_stage.pin2",
                Text("Second pinned tool", "2 つ目のピン"),
                clearStagePinOptions,
                "none",
                onlyWhen = When("interface.clear_stage.place", "bar"),
            ),
        ),
        lists = listOf(
            WordList(
                "interface.clear_stage.hidden", Text("Player tools to show", "プレイヤーの操作に表示する項目"),
                Text("Showing a tool enables its required feature. Hiding a tool leaves the feature on.",
                    "オンで必要な機能を有効にします。オフにしても操作を隠すだけで、機能は停止しません。"),
            ),
        ),
    )

    val customFonts = Feature(
        id = "interface.custom_fonts",
        group = Group.APPEARANCE,
        title = Text("Use custom fonts and emoji", "フォントと絵文字を変更する"),
        does = Text(
            "Pick separate TTF files for text and emoji on Home, Browse, in chat, danmaku and ViolaTV settings. " +
                "Files stay on this device and out of backups. Remove either file to restore the default.",
            "ホーム、検索、チャット、弾幕、ViolaTV の設定で、文字と絵文字の TTF を別々に選べます。" +
                "ファイルは端末内にのみ保存し、バックアップには含めません。片方ずつ標準に戻せます。",
        ),
        doesNot = Text(
            "Input fields, Twitch emotes, badges, images and some custom-drawn labels keep their original appearance.",
            "入力欄、Twitch のエモートやバッジ、画像、一部の独自描画の文字は変わりません。",
        ),
        searchTerms = Text("TTF, typeface, emoji font", "TTF、書体、絵文字フォント"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val streamTint = Feature(
        id = "interface.stream_tint",
        group = Group.APPEARANCE,
        title = Text("Tint the screen with the stream's color", "画面に配信の色を移す"),
        does = Text(
            "On the stream screen, gives the backgrounds, the message box, the player tool buttons and the accent a faint tint " +
                "of the stream's own color, with a soft glow under the video at night. It looks at the video every 5 seconds, " +
                "and moves to a new color over 1.2 seconds. The slider sets how strong it is.",
            "配信の画面で、背景・入力欄・プレイヤー操作ボタン・強調の色に、映っている配信の色をうっすら移します。夜は映像の下に" +
                "やわらかい光も重ねます。映像の色は 5 秒に 1 回だけ見て、新しい色へ 1.2 秒かけて移ります。強さはスライダーで変えられます。",
        ),
        doesNot = Text(
            "Backgrounds stay as light or dark as they were, so text reads as before. With \"Make chat names readable\" " +
                "on, chat names are made to read on the glow too, so a dark name may come out a little lighter. Grey streams and " +
                "protected video add no tint. Other screens, Twitch's newer screens (the Home you get signed in, Browse, a channel's " +
                "page) and some of Twitch's newer buttons (such as Follow) keep their colors. Turned off, the colors go back as the " +
                "stream screen next shows.",
            "背景の明るさは変えないので、文字は前と同じように読めます。「チャットの名前を読みやすくする」がオンなら、" +
                "名前も光の上で読める明るさにするので、暗い名前は少し明るくなることがあります。灰色の配信と、保護された映像では" +
                "色を移しません。ほかの画面、Twitch の新しい画面（ログインしたときのホーム・ブラウズ・チャンネルのページ）、" +
                "フォローのボタンなど Twitch の新しい一部のボタンの色は変わりません。オフにすると、次に配信の画面が出たときに" +
                "元の色に戻ります。",
        ),
        searchTerms = Text("Stream Tint, ambient", "Stream Tint、配信の色、アンビエント"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "interface.stream_tint.strength",
                Text("Strength", "強さ"),
                (0..100 step 5).map { Option("$it", Text("$it%", "$it%")) },
                "30",
                slider = true,
            ),
        ),
    )

    val readableNames = Feature(
        id = "interface.readable_names",
        group = Group.APPEARANCE,
        title = Text("Make chat names readable", "チャットの名前を読みやすくする"),
        does = Text(
            "With the ViolaTV theme on, brightens a chat name whose color is too dark to read on the chat's background " +
                "(darkens it in light mode), keeping its hue.",
            "ViolaTVのテーマがオンのとき、背景に対して暗すぎて読みにくいチャットの名前の色を、色合いはそのままに" +
                "明るくします（ライトモードでは暗くします）。",
        ),
        doesNot = Text(
            "Names that already read well keep their color. Turn off the ViolaTV theme to restore Twitch's colors " +
                "from the next message on.",
            "もともと読みやすい名前の色は変えません。ViolaTVのテーマをオフにすると、次の発言から Twitch の色に戻ります。",
        ),
        searchTerms = Text("Nocturne, contrast, chat names", "Nocturne、コントラスト、読みやすい名前"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val nocturneCompose = Feature(
        id = "interface.nocturne_compose",
        group = Group.APPEARANCE,
        title = Text("Theme Twitch's newer buttons and sheets", "Twitch の新しいボタンとシートをテーマに合わせる"),
        does = Text(
            "While the ViolaTV theme is on, gives some of Twitch's newer parts (the Follow button, sheets, some screens) " +
                "the theme's backgrounds, text and accent too.",
            "ViolaTVのテーマがオンのとき、Twitch の新しい一部の部品（フォローのボタン、シート、一部の画面）にも、" +
                "同じ背景・文字・強調の色を使います。",
        ),
        doesNot = Text(
            "Has no switch of its own: turning the ViolaTV theme off brings back Twitch's colors after a restart. Status colors " +
                "(live, errors, success) and colors over the video keep Twitch's.",
            "自分のスイッチはありません。ViolaTVのテーマをオフにすると、再起動のあとで Twitch の色に戻ります。状態の色" +
                "（配信中・エラー・成功）と、映像の上の色は Twitch のままです。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
        internal = true,
    )

    val nocturneReactNative = Feature(
        id = "interface.nocturne_react_native",
        group = Group.APPEARANCE,
        title = Text("Theme Twitch's newer screens", "Twitch の新しい画面をテーマに合わせる"),
        does = Text(
            "While the ViolaTV theme is on, gives Twitch's newer screens (on some accounts Home, Browse, a category's or a " +
                "channel's page) the theme's backgrounds, lines, text and accent colors too.",
            "ViolaTVのテーマがオンのとき、Twitch の新しい画面（アカウントによってホーム・ブラウズ・カテゴリーや" +
                "チャンネルのページ）にも、同じ背景・線・文字・強調の色を使います。",
        ),
        doesNot = Text(
            "Has no switch of its own: turning the ViolaTV theme off brings back Twitch's colors after a restart. There, Twitch's type, " +
                "corners, spacing, icons and the color of text typed in a box stay; a purple button takes the theme's deeper lilac, as its label stays white; " +
                "status colors stay Twitch's; and \"Tint the screen with the stream's color\" and \"Make dark mode backgrounds black\" leave these screens as they are.",
            "自分のスイッチはありません。ViolaTVのテーマをオフにすると、再起動のあとで Twitch の色に戻ります。これらの画面では、" +
                "字・角の丸み・余白・アイコンと、入力欄に打つ字の色は Twitch のままです。紫のボタンは、上の字が白のままなので、濃い藤色になります。" +
                "状態の色は Twitch のままで、「画面に配信の色を移す」と「ダークモードの背景を真っ黒にする」はこれらの画面を変えません。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
        internal = true,
    )

    val startTab = Feature(
        id = "interface.start_tab",
        group = Group.INTERFACE,
        title = Text("Start on another tab", "起動したときのタブを変える"),
        does = Text(
            "Opens the app on the tab you choose instead of Home.",
            "アプリを、ホームではなく選んだタブで開きます。",
        ),
        doesNot = Text(
            "Opening a link or a notification still goes where it points.",
            "リンクや通知から開いたときは、その行き先へ行きます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "interface.start_tab.tab", Text("Tab", "タブ"),
                listOf(Option("following", Text("Following", "フォロー中")), Option("browse", Text("Browse", "ブラウズ"))),
                "following",
            ),
        ),
    )

    val timestamps = Feature(
        id = "chat.timestamps",
        group = Group.CHAT,
        title = Text("Show the time of every message", "すべての発言に時刻を出す"),
        does = Text(
            "Shows the time in front of the chat messages that arrive while you watch, which Twitch shows without one (it shows them only for the chat's history).",
            "見ている間に届いたチャットの発言の前に、時刻を出します。Twitch は、さかのぼって読み込んだ発言にしか時刻を出しません。",
        ),
        doesNot = Text(
            "The time is when the message reached you, in Twitch's 24-hour format; video chat replay keeps its own times.",
            "時刻は発言が届いた時刻で、形は Twitch と同じ 24 時間です。動画のチャットリプレイは、もともとの時刻のままです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        parts = listOf(Part("sent_time", Text("The time each message was sent", "発言が送られた時刻"))),
    )

    val hideBadges = Feature(
        id = "chat.hide_badges",
        group = Group.CHAT,
        title = Text("Hide badges", "バッジを隠す"),
        does = Text(
            "Leaves the badges out in front of names in chat and in video chat replay, for a quieter chat.",
            "チャットと動画のチャットリプレイで、名前の前のバッジを出しません。チャットがすっきりします。",
        ),
        doesNot = Text(
            "Names keep their colors.",
            "名前の色はそのままです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val emotesAsText = Feature(
        id = "chat.emotes_as_text",
        group = Group.CHAT,
        title = Text("Show emotes as text", "エモートを文字で出す"),
        does = Text(
            "Shows emotes in chat as their names, without images, which also saves their downloads.",
            "チャットのエモートを、画像なしで名前の文字で出します。画像を読み込まないので通信も減ります。",
        ),
        doesNot = Text(
            "The emote picker still shows images.",
            "エモートの一覧には画像が出ます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val hideHighlights = Feature(
        id = "chat.hide_highlights",
        group = Group.CHAT,
        title = Text("Hide banners above the chat (hype trains, leaderboards)", "チャットの上の帯（ハイプトレイン・ランキング）を隠す"),
        does = Text(
            "Hides the banners above the chat: hype trains, gift subs, promotions (SUBtember among them) and Bits spender rewards, the channel's leaderboards (Top Gifters, \"Gift a Sub now to be #1!\"), and the extensions' icons. Pinned messages and Shared Chat notices go too, each when you tick it.",
            "チャットの上に出る帯を隠します。ハイプトレイン、サブスクギフト、キャンペーン（SUBtember も）、ビッツの特典、チャンネルのランキング（トップギフター、「いまサブスクを贈ればナンバー1！」）、拡張機能のアイコンです。ピン留めの発言と統合チャットの案内も、チェックすれば 1 つずつ隠します。",
        ),
        doesNot = Text(
            "Polls, predictions, goals, raids and Drops still show. Subscribe and Gift a Sub beside Follow are for \"Hide subscription and Turbo offers\", and Get Bits for \"Hide Bits around the chat\". Turning it on or off changes the banners already shown from the next stream you open; the leaderboards and the extensions' icons change at once.",
            "アンケート・予想・目標・レイド・Drops は出ます。フォローの横のサブスクライブとサブスクを贈るは「サブスクと Turbo の勧めを隠す」、「ビッツの購入」は「チャットまわりのビッツを隠す」の担当です。オンやオフにしても、すでに出ている帯は次に開いた配信から変わります。ランキングと拡張機能のアイコンはすぐに変わります。",
        ),
        searchTerms = Text("Hype Train, Gift a Sub now to be #1!, Leaderboard, Top Gifters, gift subs, SUBtember, Pinned, Shared Chat, extensions, Hide hype trains and leaderboards", "ハイプトレイン、いまサブスクを贈ればナンバー1！、ランキング、トップギフター、サブスクギフト、サブスクを贈る、SUBtember、ピン留め、統合チャット、拡張機能、ハイプトレインやランキングを隠す"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("chat.hide_highlights.pinned", Text("Pinned messages", "ピン留めの発言"), false),
            Check("chat.hide_highlights.shared_chat", Text("Shared Chat notices", "統合チャットの案内"), false),
        ),
    )

    val hideAlerts = Feature(
        id = "chat.hide_alerts",
        group = Group.CHAT,
        title = Text("Hide pop-ups and celebrations", "ポップアップとお祝いの演出を隠す"),
        does = Text(
            "Hides, each on its own, what you tick: the pop-up when you reach a watch streak, and on-screen celebrations (Power-ups and alerts).",
            "チェックしたものを 1 つずつ隠します。連続視聴記録に届いたときのポップアップと、画面のお祝い（パワーアップやアラート）の演出です。",
        ),
        doesNot = Text(
            "Your watch streak still counts, and what anyone sends (Power-ups included) still reaches the streamer.",
            "連続視聴記録はそのまま数えられます。だれかが送ったもの（パワーアップも）は、そのまま配信者に届きます。",
        ),
        searchTerms = Text("Watch Streak, Power-ups, alerts", "連続視聴記録、パワーアップ、アラート、視聴ストリーク、知らせと演出を隠す"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("chat.hide_alerts.watch_streaks", Text("Watch streak pop-ups", "連続視聴記録のポップアップ"), true),
            Check("chat.hide_alerts.celebrations", Text("On-screen celebrations", "画面のお祝い"), true),
        ),
    )

    val hideReplies = Feature(
        id = "chat.hide_replies",
        group = Group.CHAT,
        title = Text("Hide reply headers", "返信先の表示を隠す"),
        does = Text(
            "Doesn't show the \"Replying to\" line above a reply in chat, with the message it answers, so a reply takes no more room than any other message.",
            "チャットの返信の上に出る「返信先」と、返信された元の発言の行を出しません。返信もほかの発言と同じ広さで並びます。",
        ),
        doesNot = Text(
            "The reply itself still shows, with the @name it starts with, and you can still reply. Messages already in the chat keep their line. " +
                "With \"Show replied-to messages in full\" on too, the line is hidden all the same.",
            "返信の発言そのものと、その頭の @名前 は出ます。返信もできます。すでにチャットに出ている発言の行はそのままです。" +
                "「返信先の発言を全部出す」も一緒にオンなら、行ごと隠れます。",
        ),
        searchTerms = Text("Replying to", "返信先は、返事"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val cookieNotice = Feature(
        id = "privacy.cookie_notice",
        group = Group.PRIVACY,
        title = Text("Hide the cookie notice", "クッキーの通知を隠す"),
        does = Text(
            "Doesn't show Twitch's cookie consent notice, without consenting to anything.",
            "Twitch のクッキーの同意の通知を出しません。何にも同意しません。",
        ),
        doesNot = Text(
            "Your choices in Twitch's cookie settings stay as they are, and the settings page still opens.",
            "Twitch のクッキーの設定で選んだことはそのままで、設定の画面も開けます。",
        ),
        searchTerms = Text("cookie consent", "Cookie、同意"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val dropsBanner = Feature(
        id = "rewards.drops_banner",
        group = Group.REWARDS,
        title = Text("Keep the Drops banner", "Drops のバナーを残す"),
        does = Text(
            "Keeps the Drops banner above the chat until you close it, instead of letting it go after a minute.",
            "チャットの上の Drops のバナーを、1 分で消さずに、閉じるまで残します。",
        ),
        doesNot = Text(
            "Doesn't change your Drops or how they are earned.",
            "Drops や、その貯まり方は変えません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val hideBits = Feature(
        id = "interface.hide_bits",
        group = Group.INTERFACE,
        title = Text("Hide Bits around the chat", "チャットまわりのビッツを隠す"),
        does = Text(
            "Hides the Bits button and picker by the chat's message box, the Bits spending trays, and the buttons to buy Bits, Get Bits above the chat among them.",
            "チャットの入力欄の横のビッツのボタンと選ぶ画面、ビッツを使う欄、ビッツを買うボタン（チャットの上の「ビッツの購入」も）を隠します。",
        ),
        doesNot = Text(
            "Turning it on or off changes Get Bits above the chat from the next stream you open; the rest changes at once. Combos and the Cheers in chat messages stay. " +
                "Bits over the video in landscape full screen are for \"Hide player buttons\", and the newer player, which some accounts get while " +
                "\"Open live streams in the Android player\" is off, may still show Bits.",
            "オンやオフにすると、チャットの上の「ビッツの購入」は次に開いた配信から、ほかはすぐに変わります。コンボと、チャットの発言の中の Cheer は残ります。" +
                "横向きの全画面で映像に重なるビッツは「プレイヤーのボタンを隠す」の担当です。「ライブを Android 版のプレイヤーで開く」をオフにしたときに" +
                "一部のアカウントで出る新しいプレイヤーでは、ビッツが出ることがあります。",
        ),
        searchTerms = Text("Bits, Get Bits, Buy Bits, Cheer, Hide Bits", "ビッツ、ビッツの購入、ビッツ購入、Bits を隠す"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val hideBitsHeader = Feature(
        id = "interface.hide_bits_header",
        group = Group.INTERFACE,
        title = Text("Bits above the chat", "チャットの上のビッツ"),
        does = Text(
            "While \"Hide Bits around the chat\" is on, leaves Get Bits out of the buttons above the chat.",
            "「チャットまわりのビッツを隠す」がオンのとき、チャットの上のボタンから「ビッツの購入」を外します。",
        ),
        doesNot = Text(
            "Has no switch of its own: it follows \"Hide Bits around the chat\", from the next stream you open. Follow, Subscribe and Gift a Sub stay as they are.",
            "自分のスイッチはありません。「チャットまわりのビッツを隠す」に従い、次に開いた配信から効きます。フォロー・サブスクライブ・サブスクを贈るはそのままです。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        internal = true,
    )

    val hideChatFollow = Feature(
        id = "interface.hide_chat_follow",
        group = Group.INTERFACE,
        title = Text("Hide Follow button above chat", "チャット上のフォローボタンを隠す"),
        does = Text(
            "Hides the Follow button Twitch shows in the bar above the chat on channels you don't follow. When Subscribe, Gift a Sub, and Get Bits are already hidden, the whole bar collapses.",
            "フォローしていないチャンネルでチャットの上に出る「フォロー」ボタンを隠します。サブスクライブ・サブスクを贈る・ビッツの購入も隠していれば、上の帯ごと消えます。",
        ),
        doesNot = Text(
            "Takes effect from the next stream you open. Follow buttons on the channel's profile and stream info stay as they are.",
            "次に開いた配信から効きます。チャンネルのプロフィールや配信情報のフォローボタンはそのまま残ります。",
        ),
        searchTerms = Text("Follow, chat header, Hide Follow", "フォロー、フォローボタン、チャット上"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val hidePaidPromotion = Feature(
        id = "interface.hide_paid_promotion",
        group = Group.INTERFACE,
        title = Text("Hide the paid promotion banner", "「有料プロモーションを含む」を隠す"),
        does = Text(
            "Hides the \"Includes Paid Promotion\" banner Twitch shows on or below the player while a stream is sponsored, and the same label among the stream's or video's details.",
            "スポンサーのついた配信で、プレイヤー上やその下に出る「有料プロモーションを含む」の帯と、配信や動画の詳しい情報の中の同じ表示を隠します。",
        ),
        doesNot = Text(
            "The stream and what the streamer says or shows stay as they are. The label among the details changes from the next stream you open, and the cards of Home's feed may still show it.",
            "配信と、配信者が話す・見せる宣伝はそのままです。詳しい情報の中の表示は、次に開いた配信から変わります。ホームのフィードのカードには出ることがあります。",
        ),
        searchTerms = Text("Includes Paid Promotion, sponsored", "有料プロモーションを含む、スポンサー"),
        destinations = listOf(),
        control = Control.SWITCH,
        // The banner is Twitch's notice that a stream is sponsored, so it shows unless asked otherwise.
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val hidePaidPromotionLabel = Feature(
        id = "interface.hide_paid_promotion_label",
        group = Group.INTERFACE,
        title = Text("Paid promotion in the details", "詳しい情報の有料プロモーション"),
        does = Text(
            "While \"Hide the paid promotion banner\" is on, leaves \"Includes Paid Promotion\" out of a stream's or video's details.",
            "「有料プロモーションを含む」を隠す機能がオンのとき、配信や動画の詳しい情報からも、この表示を外します。",
        ),
        doesNot = Text(
            "Has no switch of its own: it follows \"Hide the paid promotion banner\", from the next stream you open. The stream's other labels stay.",
            "自分のスイッチはありません。「有料プロモーションを含む」を隠す機能に従い、次に開いた配信から効きます。配信のほかの表示はそのままです。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        internal = true,
    )

    val navBar = Feature(
        id = "interface.nav_bar",
        group = Group.INTERFACE,
        title = Text("Tidy the bottom bar", "下のバーを整える"),
        does = Text(
            "Hides what you tick on the bottom bar: the Create button and the tabs' labels, each on its own.",
            "下のバーのうち、チェックしたものを隠します。「作成」ボタンとタブの名前を 1 つずつ選べます。",
        ),
        doesNot = Text(
            "The tabs stay where they are.",
            "タブの並びは変えません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("interface.nav_bar.create", Text("The Create button", "作成ボタン"), true),
            Check("interface.nav_bar.labels", Text("The tabs' labels", "タブの名前"), false),
        ),
    )

    val quietHaptics = Feature(
        id = "interface.quiet_haptics",
        group = Group.INTERFACE,
        title = Text("Stop Twitch's own vibrations", "Twitch の勝手な振動を止める"),
        does = Text(
            "Stops the vibrations Twitch's newer screens (such as the Home you get signed in) make with the phone's vibrator, which " +
                "Android's touch vibration setting can't turn off, each on its own: the buzz when you claim channel points, tap a button " +
                "or pick an item there; and its success and error buzzes.",
            "Twitch の新しい画面（ログインしたときのホームなど）が端末の振動を直接鳴らすもので、Android の「タップ時の振動」の設定では止められない振動を、" +
                "1 つずつ選んで止めます。チャンネルポイントを受け取ったとき・ボタンを押したとき・項目を選んだときの振動と、成功や失敗のときの振動です。",
        ),
        doesNot = Text(
            "Twitch's other screens vibrate only as Android's touch vibration setting allows, so they are left to it; the keyboard " +
                "is another app. ViolaTV's own vibrations (a mention, a long press in the emote picker) stay.",
            "Twitch のほかの画面の振動は、Android の「タップ時の振動」の設定に従うので、そちらに任せます。キーボードは別のアプリです。" +
                "ViolaTV 自身の振動（名前を呼ばれたとき、エモートの一覧の長押し）はそのままです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("interface.quiet_haptics.taps", Text("When you claim channel points, tap or pick", "ポイントの受け取り・押したとき・選んだとき"), true),
            Check("interface.quiet_haptics.notices", Text("Success and error buzzes", "成功と失敗のときの振動"), true),
        ),
    )

    val deletedMessages = Feature(
        id = "chat.deleted_messages",
        group = Group.CHAT,
        title = Text("Keep deleted messages", "消された発言を残す"),
        does = Text(
            "When a moderator deletes a message you already see, keeps it struck through and dimmed instead of a deletion notice; a clear of the whole chat does not empty it.",
            "モデレーターが表示済みの発言を消しても、「メッセージは削除されました」ではなく、取り消し線と薄い色で残します。チャット全体の消去でも空になりません。",
        ),
        doesNot = Text(
            "A message deleted before it showed still reads as deleted.",
            "表示される前に消された発言は、削除の表示のままです。",
        ),
        searchTerms = Text("message deleted", "メッセージは削除されました、削除"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val firstMessage = Feature(
        id = "chat.first_message",
        group = Group.CHAT,
        title = Text("Highlight first messages", "初めての発言を目立たせる"),
        does = Text(
            "Turns the line of a viewer's first message in the channel faintly green.",
            "そのチャンネルで初めて発言した人の発言を、薄い緑で目立たせます。",
        ),
        doesNot = Text(
            "Works in live chat; video chat replay doesn't carry the mark.",
            "ライブのチャットで効きます。動画のチャットリプレイには、その印がありません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val thirdPartyBadges = Feature(
        id = "chat.third_party_badges",
        group = Group.CHAT,
        title = Text("Show FrankerFaceZ and Chatterino badges", "FrankerFaceZ・Chatterino のバッジを出す"),
        does = Text(
            "Shows the badges FrankerFaceZ and Chatterino give their users next to Twitch's own, in live chat and video chat replay.",
            "FrankerFaceZ と Chatterino が利用者に付けたバッジを、Twitch のバッジの横に出します。ライブのチャットと動画のチャットリプレイで効きます。",
        ),
        doesNot = Text(
            "7TV's badges are not shown.",
            "7TV のバッジは出しません。",
        ),
        destinations = listOf(
            Destination("api.frankerfacez.com", Text("The list of FrankerFaceZ's badges and who has them", "FrankerFaceZ のバッジと、その持ち主の一覧")),
            Destination("cdn.frankerfacez.com", Text("The images of FrankerFaceZ's badges", "FrankerFaceZ のバッジの画像")),
            Destination("api.chatterino.com", Text("The list of Chatterino's badges and who has them", "Chatterino のバッジと、その持ち主の一覧")),
            Destination("fourtf.com", Text("The images of Chatterino's badges", "Chatterino のバッジの画像")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val pronouns = Feature(
        id = "chat.pronouns",
        group = Group.CHAT,
        title = Text("Show pronouns in chat", "チャットに代名詞を出す"),
        does = Text(
            "Shows the pronouns a viewer set on pronouns.alejo.io in front of their message, dimmed.",
            "pronouns.alejo.io で設定された代名詞を、発言の前に薄い色で出します。",
        ),
        doesNot = Text(
            "A viewer's pronouns show from their next message after the first, once they have been read.",
            "代名詞は、その人の最初の発言で問い合わせ、読めたあとの発言から出ます。",
        ),
        destinations = listOf(
            Destination("api.pronouns.alejo.io", Text("The pronouns a viewer who writes in chat set, by their login name", "チャットで発言した人が設定した代名詞（ログイン名で問い合わせ）")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val imageInfo = Feature(
        id = "chat.image_info",
        group = Group.CHAT,
        title = Text("Tap badges and emotes for details", "バッジやエモートを押して詳細を見る"),
        does = Text(
            "Tapping a badge or an emote that has no card of Twitch's shows what it is: a badge's set and version, an emote's code, and the service it comes from.",
            "Twitch のカードが出ないバッジやエモートを押すと、それが何かを出します。バッジは種類とバージョン、エモートは名前と、どのサービスのものかです。",
        ),
        doesNot = Text(
            "Twitch's own emotes still open Twitch's card.",
            "Twitch のエモートは、これまでどおり Twitch のカードが開きます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val playerHooks = Feature(
        id = "core.player_hooks",
        group = Group.CORE,
        title = Text("Base for player features", "プレイヤーの機能の土台"),
        does = Text(
            "Gives the player features one place each in Twitch's player (its load, its controls), so several can work together. " +
                "If this isn't available, the player features aren't either.",
            "プレイヤーの機能が、Twitch のプレイヤーの同じ場所（読み込み・操作の表示）を一緒に使えるようにします。" +
                "これが使えないと、プレイヤーの機能も使えません。",
        ),
        doesNot = Text(
            "Changes nothing by itself: each player feature has its own switch.",
            "これだけでは何も変えません。それぞれのプレイヤーの機能に、自分のスイッチがあります。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        internal = true,
    )

    val normalLatency = Feature(
        id = "playback.normal_latency",
        group = Group.PLAYBACK,
        title = Text("Turn off low latency", "低遅延を切る"),
        does = Text(
            "Plays live streams with normal latency instead of Twitch's low latency, which keeps a larger buffer and stalls less on a weak connection.",
            "ライブを、Twitch の低遅延ではなく通常の遅延で再生します。たくさん先読みするので、回線が弱いときに止まりにくくなります。",
        ),
        doesNot = Text(
            "The delay behind the broadcaster grows by a few seconds; it applies from the next stream you open.",
            "配信者からの遅延が数秒ほど大きくなります。次に開いた配信から効きます。",
        ),
        searchTerms = Text("Normal latency", "通常の遅延"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val hideButtons = Feature(
        id = "playback.hide_buttons",
        group = Group.PLAYBACK,
        title = Text("Hide player buttons", "プレイヤーのボタンを隠す"),
        does = Text(
            "Hides the buttons you tick on the player, each on its own: Clip, Cast and Share, and the column over the video in landscape full screen: Follow or Subscribe, Bits, channel points and Combos.",
            "プレイヤーのボタンのうち、チェックしたものを 1 つずつ隠します。クリップ・キャスト・シェアと、横向きの全画面で映像に重なる列のフォロー（サブスク）・ビッツ・チャンネルポイント・コンボです。",
        ),
        doesNot = Text(
            "The same actions stay in the player's menu where Twitch has them there; Follow, Bits and channel points stay on the portrait screen.",
            "Twitch がプレイヤーのメニューにも置いている操作はそちらから、フォロー・ビッツ・チャンネルポイントは縦向きの画面からできます。",
        ),
        searchTerms = Text("Clip, Cast, Share, Follow, Subscribe, Bits, Channel Points, Combos", "クリップ、キャスト、Cast、シェア、共有、フォロー、サブスクライブ、ビッツ、チャンネルポイント、コンボ"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("playback.hide_buttons.clip", Text("Clip", "クリップ"), true),
            Check("playback.hide_buttons.cast", Text("Cast", "キャスト"), true),
            Check("playback.hide_buttons.share", Text("Share", "シェア"), false),
            Check("playback.hide_buttons.follow", Text("Follow and Subscribe in full screen", "全画面のフォロー・サブスク"), true),
            Check("playback.hide_buttons.bits", Text("Bits in full screen", "全画面のビッツ"), true),
            Check("playback.hide_buttons.points", Text("Channel points in full screen", "全画面のチャンネルポイント"), true),
            Check("playback.hide_buttons.combos", Text("Combos in full screen", "全画面のコンボ"), true),
        ),
    )

    val videoStats = Feature(
        id = "playback.video_stats",
        group = Group.PLAYBACK,
        title = Text("Add a video stats button", "再生の統計のボタンを足す"),
        does = Text(
            "Adds an ⓘ button to the player's controls; tapping it shows Twitch's panel of video stats over the player: bit rate, buffer, latency, resolution and more.",
            "プレイヤーの操作ボタンに ⓘ を足します。押すと、プレイヤーの上に Twitch の再生の統計の表が出ます。ビットレート・先読み・遅延・解像度などです。",
        ),
        doesNot = Text(
            "The panel is Twitch's own, in English.",
            "表は Twitch 自身のもので、英語です。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val reload = Feature(
        id = "playback.reload",
        group = Group.PLAYBACK,
        title = Text("Reload a stalled stream", "止まった配信を読み込み直す"),
        does = Text(
            "A long press outside the hold menu area on a live video, or the row in the player's settings, reloads the stream the way Twitch's Retry does; a live stream that buffers for 12 seconds is reloaded by itself, at most every 30 seconds.",
            "ライブ映像のランチャーが開かない位置を長押しするか、プレイヤーの設定の行を押すと、Twitch の「再試行」と同じように配信を読み込み直します。12 秒止まったままのライブは自動で読み込み直します（30 秒に 1 回まで）。",
        ),
        doesNot = Text(
            "Videos are left alone, since a reload starts them over; outside the hold menu area, holding a video still plays it at 2x.",
            "動画は読み込み直すと最初からになるので対象外です。ランチャーが開かない位置で動画を長押しすると、これまでどおり押している間だけ 2 倍速になります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val landscape = Feature(
        id = "playback.landscape",
        group = Group.PLAYBACK,
        title = Text("Open streams and videos in landscape", "配信や動画を開いたら横向きにする"),
        does = Text(
            "Turns the screen to landscape when a stream or video opens, however the phone is held, and back when you leave it.",
            "配信や動画を開くと、端末の持ち方にかかわらず画面を横向きにし、閉じると元に戻します。",
        ),
        doesNot = Text(
            "Previews playing in Home and other lists don't turn the screen; Twitch's rotate button still turns it upright.",
            "ホームなどの一覧で流れるプレビューでは回しません。Twitch の回転のボタンで縦にもできます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val speed = Feature(
        id = "playback.speed",
        group = Group.PLAYBACK,
        title = Text("Add playback speed, live too", "再生速度を変えられるようにする（ライブも）"),
        does = Text(
            "Adds a speed row (0.5x to 2x) to the player's settings, for live streams too. A live stream faster than 1x goes back to 1x once it catches up with the broadcaster. Catch up temporarily plays a delayed live stream at 1.5x without skipping.",
            "プレイヤーの設定に再生速度（0.5〜2 倍）の行を足します。ライブでも使えます。ライブを 1 倍より速くしたときは、配信者に追いついたところで等速に戻します。遅延が大きいライブでは「追いつく」で映像を飛ばさず一時的に1.5倍速にできます。",
        ),
        doesNot = Text(
            "Twitch's own speed rows for videos stay; both change the same speed.",
            "動画で Twitch がもともと出す速度の行も残ります。どちらも同じ速度を変えます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val sleepTimer = Feature(
        id = "playback.sleep_timer",
        group = Group.PLAYBACK,
        title = Text("Add a sleep timer", "スリープタイマーを足す"),
        does = Text(
            "Adds a sleep timer row to the player's settings: after the chosen time (15 minutes to 2 hours), or at the end of the video " +
                "you are watching, the player pauses, background audio too. With Fade out ticked, the sound goes down over the last minute " +
                "first, and is back at its volume for the next play.",
            "プレイヤーの設定にスリープタイマーの行を足します。選んだ時間（15 分〜2 時間）がたつか、見ている動画が終わるところで、" +
                "バックグラウンド再生も含めて再生を止めます。「音を下げてから止める」にチェックを入れると、最後の 1 分で音を少しずつ下げてから止め、" +
                "次に再生するときは元の音量に戻ります。",
        ),
        doesNot = Text(
            "The timer lasts while the app runs; closing the app turns it off. The end of a video is offered for videos, not live streams; " +
                "for a video still being recorded, its end moves as it grows, and opening another video ends that wait without a pause. " +
                "If you mute or change the volume during the fade, the fade stops and your volume stays.",
            "タイマーはアプリが動いている間だけ有効で、アプリを閉じると切れます。「この動画の終わり」は動画のときだけ選べ、" +
                "ライブ配信では選べません。録画中の動画では、伸びた分だけ終わりも先になります。別の動画を開くと、止めずにその待ちを終えます。" +
                "音を下げている間に消音したり音量を変えたりすると、そこで下げるのをやめ、その音量のままにします。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("playback.sleep_timer.fade", Text("Fade out over the last minute", "音を下げてから止める（最後の 1 分）"), true),
        ),
    )

    val keepPlace = Feature(
        id = "playback.keep_place",
        group = Group.PLAYBACK,
        title = Text("Keep the video's place", "動画の位置を保つ"),
        does = Text(
            "Restores your playback position with a short note if a video drops its connection and reloads minutes back, at the start, or at the live edge.",
            "通信が途切れて動画が最初からや数分前・最後へ飛んで読み込み直されたとき、見ていた位置へ戻して短く知らせます。",
        ),
        doesNot = Text(
            "Your own seeks are never undone, nor are a quality change, a video Twitch opens at another place on purpose (a link with a " +
                "time, Continue Watching) or another video. Live streams and clips are left as they are. The place is kept while the app " +
                "runs; it is not your Twitch watch history.",
            "自分でシークした位置、画質の変更、Twitch が意図して別の位置から開いた動画（時刻つきのリンク、「視聴を続ける」）、別の動画は戻しません。" +
                "ライブ配信とクリップには何もしません。位置はアプリが動いている間だけ覚え、Twitch の視聴履歴とは別です。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val backClosesPlayer = Feature(
        id = "playback.back_closes_player",
        group = Group.PLAYBACK,
        title = Text("Close the player with Back", "戻るでプレイヤーを閉じる"),
        does = Text(
            "Back closes the player instead of shrinking it to the mini player, as the mini player's close button does. " +
                "The minimize button and swiping the player down still give the mini player.",
            "戻るを押すと、ミニプレイヤーにせずにプレイヤーを閉じます（ミニプレイヤーの × と同じ閉じ方です）。" +
                "最小化のボタンや、プレイヤーを下へ払う操作では、これまでどおりミニプレイヤーになります。",
        ),
        doesNot = Text(
            "Works in Twitch's Android player (the one videos and clips use, and live streams while \"Open live streams in the Android player\" is on). " +
                "The mini player's size is Twitch's own: pinch it with two fingers, and Twitch keeps the size.",
            "Twitch の Android 版のプレイヤー（動画とクリップ、「ライブを Android 版のプレイヤーで開く」がオンのときのライブ配信）で効きます。" +
                "ミニプレイヤーの大きさは Twitch 自身の機能で、2 本の指でつまんで変えると Twitch が覚えます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val muteLock = Feature(
        id = "playback.mute_lock",
        group = Group.PLAYBACK,
        title = Text("Add mute and screen lock to the player", "プレイヤーに消音と画面のロックを足す"),
        does = Text(
            "Adds Mute and Lock the screen to the player's settings. While locked, touches and the back key do nothing until you hold the lock's button; closing the player unlocks too.",
            "プレイヤーの設定に「消音する」と「画面をロックする」を足します。ロック中は画面に触れても戻るを押しても反応せず、ロックのボタンを長押しすると解除します。プレイヤーを閉じても解除されます。",
        ),
        doesNot = Text(
            "Mute is Twitch's own mute, not a second one: the player's speaker button shows it and undoes it, and it lasts as long as a mute from that button does.",
            "消音は Twitch 自身の消音で、別の消音は足しません。プレイヤーのスピーカーのボタンにも出て、そちらでも戻せます。続く長さも、そのボタンで消したときと同じです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val keepLatency = Feature(
        id = "playback.keep_latency",
        group = Group.PLAYBACK,
        title = Text("Hold the delay at a set time", "遅延を決めた秒数にそろえる"),
        does = Text(
            "Keeps a live stream's delay behind the broadcaster near the chosen value by playing a little faster (1.1x) or slower (0.9x) instead of jumping.",
            "ライブの配信者からの遅延を、少し速く（1.1 倍）または遅く（0.9 倍）再生して、選んだ秒数の近くに保ちます。飛ばして追いつくことはしません。",
        ),
        doesNot = Text(
            "A speed you chose yourself is left alone. Twitch's low latency also moves the delay; for 6 seconds or more, use this with \"Turn off low latency\".",
            "自分で選んだ再生速度のときは何もしません。Twitch の低遅延も遅延を動かすので、6 秒以上にするときは「低遅延を切る」と一緒に使ってください。",
        ),
        searchTerms = Text("Keep the stream delay, latency", "遅延を保つ"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "playback.keep_latency.seconds", Text("Delay", "遅延"),
                listOf(
                    Option("2", Text("2 seconds", "2 秒")),
                    Option("4", Text("4 seconds", "4 秒")),
                    Option("6", Text("6 seconds", "6 秒")),
                    Option("10", Text("10 seconds", "10 秒")),
                ),
                "4",
            ),
        ),
    )

    val weakNetwork = Feature(
        id = "playback.weak_network",
        group = Group.PLAYBACK,
        title = Text("Ride out a weak connection", "弱い回線でも止まりにくくする"),
        does = Text(
            "Plays buffered video through brief signal drops and resumes automatically when the connection returns, temporarily switching to " +
                "audio-only after 4 seconds of buffering so playback keeps moving. Once the connection steadies, video returns on its own and live streams catch up with the broadcaster.",
            "電波が途切れても読み込み済みの分を流して自動で再開し、4 秒止まったときは一時的に音だけにして再生をつなぎます。" +
                "回線が落ち着くと自動で映像に戻り、ライブは配信者に追いつきます。",
        ),
        doesNot = Text(
            "It doesn't load more than Twitch does or save anything to the phone, so the picture still stops in a gap once " +
                "what was loaded runs out (some seconds). A quality you pick while only the sound plays is kept. While \"Play only " +
                "the sound on mobile data or face down\" holds, that feature decides. The picture doesn't come back while the stream is paused or " +
                "the screen is off. Ads and previews are left as Twitch has them. Clips have no audio-only version, so they keep their picture.",
            "Twitch より多く読み込むことも、端末に保存することもしないので、途切れが長いと、読み込み済みの分（数秒）が尽きたところで止まります。" +
                "音だけの間にプレイヤーで選んだ画質はそのままにします。「モバイル通信や伏せたときは音だけにする」が働いている間は、そちらに任せます。" +
                "一時停止の間や画面が消えている間は、映像に戻しません。広告やプレビューは Twitch のままです。クリップには音だけの版が無いので、映像のままです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        // It changes how the player behaves on a weak connection, so it waits to be asked for.
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val ignoreCutout = Feature(
        id = "playback.ignore_cutout",
        group = Group.PLAYBACK,
        title = Text("Use the camera cutout area in landscape", "横向きでカメラの切り欠きまで使う"),
        does = Text(
            "Removes the black bar beside the camera cutout in landscape streams, including when chat sits next to the video, without cropping the picture.",
            "横向きの配信で、カメラの切り欠きの横に入る黒い帯をなくします。チャットを横に並べているときも効き、映像の上下は切りません。",
        ),
        doesNot = Text(
            "Upright, in picture in picture and in split screen, Twitch's own cutout margin stays. Buttons or chat near the camera hole can sit under it.",
            "縦向き、ピクチャーインピクチャー、分割画面では元のままです。カメラの穴の近くにあるボタンやチャットの一部が穴に重なることがあります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        searchTerms = Text("camera hole, notch, punch hole, black bar", "カメラホール、ノッチ、パンチホール、黒い帯"),
    )

    val fillScreen = Feature(
        id = "playback.fill_screen",
        group = Group.PLAYBACK,
        title = Text("Fill the screen in landscape", "横向きで画面いっぱいに表示する"),
        does = Text(
            "When a stream fills the screen in landscape, shows it without the black bars at the sides, reaching into the camera cutout; a little of the top and bottom is cut off.",
            "横向きで配信を画面いっぱいに出しているとき、左右の黒い帯をなくし、カメラの切り欠きまで映します。そのぶん上下が少し切れます。",
        ),
        doesNot = Text(
            "Upright, beside the chat, in picture in picture and in previews, the video keeps Twitch's fit.",
            "縦向き、チャットを横に並べたとき、ピクチャーインピクチャー、プレビューでは、Twitch の表示のままです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val gestures = Feature(
        id = "playback.gestures",
        group = Group.PLAYBACK,
        title = Text("Set up the hold menu, seek steps and swipes", "長押しランチャーと画面操作を設定する"),
        does = Text(
            "Rewind and fast forward in videos (the buttons, double taps and the media notification) jump by the seconds chosen here. In landscape, dragging up or down on the left of a stream sets the brightness, on the right the volume. Hold the lower middle of the video, slide to a tool and release. Choose and arrange up to five tools independently of chat pins. With playback speed on, pause briefly on Speed, then drag sideways to adjust. Drag down to cancel.",
            "動画の巻き戻しと早送り（ボタン、ダブルタップ、通知）で飛ぶ秒数を、ここで選んだ秒数にします。横向きの配信で、左側を上下にドラッグすると明るさ、右側だと音量が変わります。映像の中央下を長押しし、使いたい操作へ滑らせて離します。チャットのピンとは別に、最大5個の操作と並び順を選べます。再生速度がオンなら、速度の上で少し止め、振動したら左右に動かすと調整できます。下に引くと取り消せます。",
        ),
        doesNot = Text(
            "The rewind and fast forward icons still show Twitch's 10 and 30. Videos shown upright (vertical videos) keep Twitch's steps.",
            "巻き戻しと早送りのアイコンの数字は、Twitch の 10 と 30 のままです。縦型の動画は Twitch の秒数のままです。",
        ),
        searchTerms = Text("Seek steps, double tap, rewind, fast forward", "ダブルタップ、早送り、巻き戻し、明るさ、音量"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "playback.gestures.back", Text("Rewind", "巻き戻し"),
                listOf(
                    Option("5", Text("5 seconds", "5 秒")),
                    Option("10", Text("10 seconds", "10 秒")),
                    Option("15", Text("15 seconds", "15 秒")),
                    Option("30", Text("30 seconds", "30 秒")),
                ),
                "10",
            ),
            Choice(
                "playback.gestures.forward", Text("Fast forward", "早送り"),
                listOf(
                    Option("10", Text("10 seconds", "10 秒")),
                    Option("15", Text("15 seconds", "15 秒")),
                    Option("30", Text("30 seconds", "30 秒")),
                    Option("60", Text("60 seconds", "60 秒")),
                ),
                "30",
            ),
        ),
        checks = listOf(
            Check("playback.gestures.swipe", Text("Brightness and volume swipes", "明るさと音量のスワイプ"), true),
        ),
        lists = listOf(
            WordList(
                "playback.gestures.launcher", Text("Edit hold menu", "長押しランチャーを編集"),
                Text("Choose up to five tools, ordered left to right. Unavailable tools stay hidden.",
                    "左から順に最大5個。今の配信や設定で使えない操作は表示されません。"),
            ),
        ),
    )

    val playlistProxy = Feature(
        id = "ads.playlist_proxy",
        group = Group.ADS,
        title = Text("Get live streams through an ad-free proxy (advanced)", "広告のないプロキシからライブを取る（上級者向け）"),
        does = Text(
            "Fetches live stream playlists through an ad-free proxy (Luminous, PerfProd, or your own HTTPS URL) so streams play without Twitch's ads. " +
                "With \"Only during ads\" (default in the Android player), streams connect directly to Twitch until an ad break starts; \"Every stream open\" routes through the proxy from the start.",
            "ライブ配信のプレイリストを広告のないプロキシ（Luminous・PerfProd または自分の HTTPS アドレス）から取り、Twitch の広告なしで再生します。" +
                "「広告の間だけ」（Android 版のプレイヤーでの既定）では普段は Twitch に直接つなぎ、「配信を開くたび毎回」では最初からプロキシを通します。",
        ),
        doesNot = Text(
            "Videos and clips don't use it, and a repeatedly unreachable or failing proxy is skipped for 5 minutes (a single hiccup retries after 15 seconds, failing over to another healthy preset or the next custom URL and then Twitch). " +
                "Custom URLs (one per line) take {channel} or \$channel for the channel name, or {url} for Twitch's full URL; when used, the proxy sees the channel and your IP address (and with {url}, your playback token).",
            "動画とクリップには使わず、続けてつながらないプロキシは 5 分間飛ばします（1 回だけの失敗は 15 秒後に再試行し、その間は別のプリセットや次のカスタム URL、なければ Twitch へ切り替えます）。" +
                "カスタム URL（1 行に 1 つ）は {channel}・\$channel でチャンネル名、{url} でアドレス全体を渡します。通信したプロキシには見ているチャンネルと IP アドレス（{url} では再生トークンも）が伝わります。",
        ),
        searchTerms = Text("playlist, Fetch playlists through a proxy", "プレイリスト、プロキシ経由"),
        destinations = listOf(
            Destination("as.luminous.dev", Text("Luminous Asia, when picked, checked, or tried as a preset fallback: live playlists", "選んだとき（または稼働確認・プリセットの予備）：Luminous（アジア）のライブのプレイリスト")),
            Destination("eu.luminous.dev", Text("Luminous Europe, when picked, checked, or tried as a preset fallback: live playlists", "選んだとき（または稼働確認・プリセットの予備）：Luminous（ヨーロッパ）のライブのプレイリスト")),
            Destination("lb-as.cdn-perfprod.com", Text("PerfProd Asia, when picked, checked, or tried as a preset fallback: live playlists", "選んだとき（または稼働確認・プリセットの予備）：PerfProd（アジア）のライブのプレイリスト")),
            Destination("lb-eu.cdn-perfprod.com", Text("PerfProd Europe, when picked or checked: live playlists", "選んだとき（または稼働確認）：PerfProd（ヨーロッパ）のライブのプレイリスト")),
            Destination("lb-na.cdn-perfprod.com", Text("PerfProd North America, when picked or checked: live playlists", "選んだとき（または稼働確認）：PerfProd（北米）のライブのプレイリスト")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "ads.playlist_proxy.when", Text("When to use the proxy", "プロキシを使うとき"),
                listOf(
                    Option("ads_only", Text("Only during ads", "広告の間だけ")),
                    Option("always", Text("Every stream open", "配信を開くたび毎回")),
                ),
                "ads_only",
            ),
            Choice(
                "ads.playlist_proxy.server", Text("Proxy", "プロキシ"),
                listOf(
                    Option("luminous_asia", Text("Luminous Asia", "Luminous（アジア）")),
                    Option("luminous_europe", Text("Luminous Europe", "Luminous（ヨーロッパ）")),
                    Option("perfprod_asia", Text("PerfProd Asia", "PerfProd（アジア）")),
                    Option("perfprod_europe", Text("PerfProd Europe", "PerfProd（ヨーロッパ）")),
                    Option("custom", Text("Custom URL…", "カスタム URL…")),
                    Option("perfprod_north_america", Text("PerfProd North America (not recommended)", "PerfProd（北米・非推奨）")),
                ),
                "luminous_asia",
            ),
        ),
        lists = listOf(
            WordList(
                "ads.playlist_proxy.address", Text("Custom URL", "カスタム URL"),
                Text("https://… with {channel}, \$channel, or {url} (one per line)", "https://…（{channel}・\$channel・{url} に対応、1 行に 1 つ）"),
                onlyWhen = When("ads.playlist_proxy.server", "custom"),
                secret = true,
            ),
        ),
    )

    val supportChannels = Feature(
        id = "ads.support_channels",
        group = Group.ADS,
        title = Text("Watch ads on channels you support", "応援するチャンネルでは広告を見る"),
        does = Text(
            "On the live streams of the channels in the list below, the ad features above step aside, so the streamer earns from " +
                "your views as without ViolaTV: the ads in the stream play and are heard, the stream is fetched from Twitch rather " +
                "than a proxy, and the app's own video ads are checked and fetched as Twitch does.",
            "下のリストに書いたチャンネルのライブ配信では、上の広告の機能が手を引き、ViolaTV がないときと同じように配信者の収入になります。" +
                "配信の中の広告はそのまま流れて音も出ます。配信はプロキシではなく Twitch から取り、アプリが流す動画広告も Twitch のとおりに確かめて取ります。",
        ),
        doesNot = Text(
            "Changes nothing on other channels, and nothing while the list is empty. A channel's videos and clips, and the ads in the " +
                "feeds and under the video, keep their ads blocked, as the features can't tell which channel they belong to. Names are user names (the part after twitch.tv/); letter case and an @ in front don't " +
                "matter. A change counts from the next ad, and for the proxy from the next time the stream opens. With \"Avoid ads " +
                "in the stream\" off, \"Cover ads in the stream\" may not tell the channel and cover its ads anyway.",
            "ほかのチャンネルでは何も変えません。リストが空のあいだも何も変えません。チャンネルの動画やクリップ、フィードや動画の下の広告は、" +
                "どのチャンネルのものか機能が見分けられないため、止めたままです。" +
                "名前はユーザー名（twitch.tv/ のあとの部分）で、大文字と小文字、前の @ は区別しません。変えた内容は次の広告から効きます" +
                "（プロキシは、次に配信を開いたときから）。「配信の中の広告を避ける」がオフのときは、「配信の中の広告を隠す」が" +
                "チャンネルを見分けられず、隠してしまうことがあります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        // With the list empty (its default) nothing changes, so a name written there is enough.
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        lists = listOf(
            WordList(
                "ads.support_channels.channels", Text("Channels you support", "応援するチャンネル"),
                Text("One user name per line (the part after twitch.tv/)", "1 行に 1 つ。ユーザー名（twitch.tv/ のあとの部分）"),
            ),
        ),
    )

    val adNotice = Feature(
        id = "ads.ad_notice",
        group = Group.ADS,
        title = Text("Hide the ad notice under the video", "動画の下の広告の知らせを隠す"),
        does = Text(
            "When an ad break is avoided or covered, hides Twitch's line under the video about the ad, such as \"Thanks for " +
                "watching this ad to support …\". Twitch shows it when an ad begins and keeps it until the last ad of the break " +
                "ends, so it can stay while the stream plays; once hidden, it stays hidden until Twitch writes it again.",
            "配信の中の広告を避けたり隠したりしたとき、動画の下に出る広告の 1 行（「Thanks for watching this ad to support …」など）を隠します。" +
                "Twitch は広告が始まるとこの行を出し、続けて流れる広告の最後の 1 本が終わるまで残すため、配信が映っていても出たままになることがあります。" +
                "一度隠した行は、Twitch が次に書くまで隠したままです。",
        ),
        doesNot = Text(
            "Hides only that line: the small picture of the stream Twitch may show beside an ad stays. An ad that plays as Twitch's " +
                "(a video's ad, or one no stream without ads could be found for) keeps it. On channels you support, and while both " +
                "\"Avoid ads in the stream\" and \"Cover ads in the stream\" are off, the line shows as Twitch's.",
            "その 1 行だけを隠します。広告の横に Twitch が出すことのある配信の小さな映像は残ります。Twitch のとおりに流れる広告" +
                "（動画の広告や、広告のない配信が見つからなかったとき）では出たままです。応援するチャンネルと、" +
                "「配信の中の広告を避ける」と「配信の中の広告を隠す」がどちらもオフのときは、Twitch のとおりに出ます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val appName = Feature(
        id = "install.app_name",
        group = Group.APP_NAME,
        title = Text("Change the app's name and icon", "アプリの名前とアイコンを変える"),
        does = Text(
            "Names the app as you choose (ViolaTV by default) and gives it ViolaTV's icon, with a themed version.",
            "アプリの名前を好きな名前（既定は ViolaTV）にし、アイコンを ViolaTV のもの（テーマのアイコンにも対応）にします。",
        ),
        doesNot = Text(
            "Changes only what the launcher, the launch screen and Android's settings show; inside the app Twitch's name stays. With the official app installed too, use \"Install as a separate app\" as well.",
            "変わるのは、ホーム画面・起動したときの画面・Android の設定に出る名前とアイコンだけで、アプリの中の Twitch の名前はそのままです。公式のアプリも入れているときは「別のアプリとして入れる」と一緒に使ってください。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.FAIL,
    )

    val vodChapters = Feature(
        id = "playback.vod_chapters",
        group = Group.PLAYBACK,
        title = Text("Add chapters to videos", "動画にチャプターを足す"),
        does = Text(
            "Adds a Chapters row to the player's settings of a video: the games and categories the broadcaster played, with their start times. A tap on one jumps there.",
            "動画のプレイヤーの設定に「チャプター」の行を足します。配信者が遊んだゲームやカテゴリーを始まりの時間つきで並べ、押すとそこへ飛びます。",
        ),
        doesNot = Text(
            "Only in Twitch's Android player: where Twitch moves an account to its newer player, the row doesn't show. A video with one category all the way through has no chapters.",
            "Twitch の Android 版のプレイヤーだけで使えます。Twitch がアカウントを新しいプレイヤーに移したときは出ません。最初から最後まで同じカテゴリーの動画には、チャプターがありません。",
        ),
        destinations = listOf(
            Destination("gql.twitch.tv", Text("The video's chapters, asked for without your account", "動画のチャプター（アカウントなしで聞きます）")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val clipDownload = Feature(
        id = "playback.clip_download",
        group = Group.PLAYBACK,
        title = Text("Save clips", "クリップを保存できるようにする"),
        does = Text(
            "Adds a Download clip row to a clip's (⋮) menu in the clips feed. It saves the clip's best quality as an MP4 in Downloads/Twitch; the progress shows in your notifications.",
            "クリップのフィードで、クリップの（⋮）メニューに「クリップを保存」の行を足します。いちばん高い画質の MP4 を「Download/Twitch」に保存し、進み具合は通知に出ます。",
        ),
        doesNot = Text(
            "Not in the clip player's own menu, whose Download row Twitch shows only to the clip's channel. Needs no storage permission on Android 10 and later.",
            "クリップのプレイヤーのメニューには足しません（そこの保存の行は、Twitch がチャンネルの持ち主にだけ出します）。Android 10 以降では、ストレージの許可は要りません。",
        ),
        destinations = listOf(
            Destination("gql.twitch.tv", Text("The clip's video file addresses, asked for without your account", "クリップの動画ファイルの場所（アカウントなしで聞きます）")),
            Destination("d1ndex63qxojbr.cloudfront.net", Text("The clip's video file, saved by Android's download manager", "クリップの動画ファイル（Android のダウンロード機能が保存します）")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val evenSound = Feature(
        id = "playback.even_sound",
        group = Group.PLAYBACK,
        title = Text("Even out the sound", "音の大きさをそろえる"),
        does = Text(
            "Evens out the sound of the stream or video you watch: loud moments, such as an alert or an ad that gets through, " +
                "are brought down and quiet streams are brought up, so you reach for the volume less. Android's own sound " +
                "processing does it on the player's sound alone.",
            "見ている配信や動画の音の大きさをそろえます。アラートや抜けてきた広告のような急に大きい音を抑え、小さい配信は持ち上げるので、" +
                "音量を何度も変えずに済みます。Android 自身の音の処理を、プレイヤーの音にだけ掛けます。",
        ),
        doesNot = Text(
            "Other apps, the clips feed and the previews in Home sound as before. Music " +
                "loses a little of its punch. A phone that can't do this processing plays as before.",
            "ほかのアプリ、クリップのフィード、ホームのプレビューの音は変えません。音楽は少し迫力が減ります。" +
                "この処理ができない端末では、これまでどおりに鳴ります。",
        ),
        searchTerms = Text("loudness, normalize, volume", "音をならす、音量、ラウドネス"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val skipMuted = Feature(
        id = "playback.skip_muted",
        group = Group.PLAYBACK,
        title = Text("Skip muted parts of videos", "動画のミュート区間を飛ばす"),
        does = Text(
            "When a video plays into a part Twitch muted for copyrighted music, it jumps to where the sound comes back, " +
                "with a short note.",
            "著作権の音楽のために Twitch が音を消した区間に動画が差しかかると、音が戻るところまで飛ばして、短く知らせます。",
        ),
        doesNot = Text(
            "A muted part you seek into yourself, even at its start, plays on, and one that runs to the end of the video is " +
                "left, as is one near the end while the sleep timer waits for the video's end. While \"Keep the video's place\" " +
                "puts a video back where it was, nothing is skipped. Live streams and clips are left alone; where Twitch moves an " +
                "account to its newer player, it does nothing there.",
            "自分でシークして入ったミュート区間は、区間の頭でも、そのまま再生します。動画の最後まで続く区間と、スリープタイマーが" +
                "動画の終わりを待っている間の終わり近くの区間は飛ばしません。「動画の位置を保つ」が見ていた位置に戻している間は飛ばしません。" +
                "ライブ配信とクリップには何もしません。Twitch がアカウントを新しいプレイヤーに移したときは、そのプレイヤーでは働きません。",
        ),
        destinations = listOf(
            Destination("gql.twitch.tv", Text("The video's muted parts, asked for without your account", "動画のミュートされた区間（アカウントなしで聞きます）")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val channelMemory = Feature(
        id = "playback.channel_memory",
        group = Group.PLAYBACK,
        title = Text("Remember settings per channel", "チャンネルごとに設定を覚える"),
        does = Text(
            "Each channel remembers its player volume, video speed and switches for captions, caption translation and danmaku. " +
                "Open Channel memory in the player to set the volume (25% to 100%), reset volume and speed, or exclude " +
                "the channel. Including it again restores its saved settings.",
            "チャンネルごとに音量、動画の速度、字幕・字幕翻訳・弾幕のオンとオフを覚えます。" +
                "プレイヤーの「チャンネル記憶」では、音量の選択（25〜100%）や音量と速度の初期化、記憶の対象から外す操作ができます。" +
                "対象に戻すと、以前の設定をもう一度使います。",
        ),
        doesNot = Text(
            "Your phone's volume and Twitch's mute stay as they are. Live streams keep 1x. Danmaku and chat sizes " +
                "are shared across channels. This app keeps the last 300 channels you changed, including exclusions.",
            "端末の音量や Twitch の消音は変えません。ライブは等速のままです。弾幕やチャットの大きさは全チャンネル共通です。" +
                "対象から外したものも含め、最近設定を変えた 300 チャンネルまでこのアプリ内に保存します。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val hideLength = Feature(
        id = "playback.hide_length",
        group = Group.PLAYBACK,
        title = Text("Hide video lengths", "動画の長さを隠す"),
        does = Text(
            "Keeps a video's length from giving its end away (a final that lasts an hour and a half was a sweep): the video " +
                "player hides, as you tick, the total length and the seek bar with its muted marks. The time played so far " +
                "and the jump buttons stay.",
            "動画の長さで結末が分かってしまうのを防ぎます（1 時間半で終わる決勝はストレート勝ち、など）。動画のプレイヤーで、" +
                "チェックしたもの（全体の長さ、シークバーとミュートの印）を隠します。今の再生位置と、早送り・巻き戻しのボタンは残ります。",
        ),
        doesNot = Text(
            "With the seek bar hidden you move by the jump buttons and double taps. A screen reader doesn't read what is " +
                "hidden either. Lengths on video thumbnails, titles and the notification's progress stay; live streams and " +
                "clips are left alone.",
            "シークバーを隠している間は、早送り・巻き戻しのボタンやダブルタップで移動します。隠したものは読み上げもしません。" +
                "動画の一覧のサムネイルの長さ、題名、通知の進み具合はそのままです。ライブ配信とクリップには何もしません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("playback.hide_length.total", Text("Total length", "全体の長さ"), true),
            Check("playback.hide_length.seek_bar", Text("Seek bar and its muted marks", "シークバーとミュートの印"), true),
        ),
    )

    val homeTabs = Feature(
        id = "core.home_tabs",
        group = Group.CORE,
        title = Text("Base for Home's tab features", "ホームのタブの機能の土台"),
        does = Text(
            "Gives the features that take tabs off Home one place in Twitch's list of Home's tabs, so they can work together. " +
                "If this isn't available, those features aren't either.",
            "ホームのタブを外す機能が、Twitch のホームのタブの一覧を一緒に使えるようにします。" +
                "これが使えないと、それらの機能も使えません。",
        ),
        doesNot = Text(
            "Changes nothing by itself: each of those features has its own switch.",
            "これだけでは何も変えません。それぞれの機能に、自分のスイッチがあります。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        internal = true,
    )

    val rnAnswers = Feature(
        id = "core.rn_answers",
        group = Group.CORE,
        title = Text("Base for the newer screens' features", "新しい画面の機能の土台"),
        does = Text(
            "Gives the features that change what Twitch tells its newer screens (the Home you get signed in and its player) one place where Twitch's answers arrive, so they can work together. " +
                "If this isn't available, those features aren't either.",
            "Twitch が新しい画面（ログインしたときのホームとそのプレイヤー）に返す答えを変える機能が、答えの届く場所を一緒に使えるようにします。" +
                "これが使えないと、それらの機能も使えません。",
        ),
        doesNot = Text(
            "Changes nothing by itself: each of those features has its own switch.",
            "これだけでは何も変えません。それぞれの機能に、自分のスイッチがあります。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        internal = true,
    )

    val hideHomeSections = Feature(
        id = "interface.hide_home_sections",
        group = Group.INTERFACE,
        title = Text("Hide parts of Home", "ホームの一部を隠す"),
        does = Text(
            "Hides the parts of Home you tick, each on its own: Continue Watching and offline channels; Stories and stream recaps; " +
                "the recommended live channels and the Live tab (with all three, the live channels you follow are what is left).",
            "ホームのうち、チェックした部分を隠します。1 つずつ選べます。「視聴を続ける」とオフラインのチャンネル、ストーリーと配信のまとめ、" +
                "おすすめのライブとライブのタブです（3 つとも隠すと、フォロー中のライブだけが残ります）。",
        ),
        doesNot = Text(
            "On Twitch's newer Home screen (the one phones get), only Continue Watching and offline channels go.",
            "Twitch の新しいホーム画面（端末で出る画面）では、「視聴を続ける」とオフラインのチャンネルだけが消えます。",
        ),
        searchTerms = Text("Continue Watching, Stories, recaps, Recommended, Live tab", "視聴を続ける、続きから見る、ストーリー、まとめ、おすすめ、ライブのタブ"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        // Home reads what it shows (its tabs, the Stories row, its sections) when it is made.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("interface.hide_home_sections.watched", Text("Continue Watching, offline channels", "「視聴を続ける」・オフラインのチャンネル"), true),
            Check("interface.hide_home_sections.extras", Text("Stories and stream recaps", "ストーリーと配信のまとめ"), false),
            Check("interface.hide_home_sections.recommended", Text("Recommended live channels and the Live tab", "おすすめのライブとライブのタブ"), false),
        ),
    )

    val hideRecommended = Feature(
        id = "interface.hide_recommended",
        group = Group.INTERFACE,
        title = Text("Hide channels and categories from recommendations", "おすすめからチャンネル・カテゴリを隠す"),
        does = Text(
            "On Twitch's newer Home screen (the one phones get), leaves the channels you list out of Home's feed and the pages of a category, and " +
                "the categories you list out of Home's feed.",
            "Twitch の新しいホーム画面（端末で出る画面）で、リストのチャンネルをフィードとカテゴリのページに、" +
                "リストのカテゴリをフィードに出しません。",
        ),
        doesNot = Text(
            "Search, channel pages and the channels you follow stay as they are, as does the older Home screen (for example on tablets). " +
                "A category's own page shows that category. The lists start empty; letter case and an @ in " +
                "front of a name don't matter, and a category can be written as its name or as it is in its link " +
                "(Just Chatting or just-chatting).",
            "検索、チャンネルのページ、フォロー中のチャンネルは変えません。古いホーム画面（タブレットなど）も変えません。" +
                "カテゴリのページには、そのカテゴリが出ます。リストは最初は空です。大文字と小文字、名前の前の @ は区別しません。" +
                "カテゴリは、名前か、リンクの中の書き方（Just Chatting か just-chatting）で書きます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Each answer is looked at as it arrives; what is already on screen goes when the page is pulled to refresh.
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        lists = listOf(
            WordList("interface.hide_recommended.channels", Text("Channels to hide", "隠すチャンネル"),
                Text("A user name or display name per line", "1 行に 1 つ（ユーザー名か表示名）")),
            WordList("interface.hide_recommended.categories", Text("Categories to hide", "隠すカテゴリ"),
                Text("A category name per line, such as Just Chatting", "1 行に 1 つ（Just Chatting など、カテゴリの名前）")),
        ),
    )

    val followingOrder = Feature(
        id = "interface.following_order",
        group = Group.INTERFACE,
        title = Text("Sort the live channels you follow", "フォロー中のライブを好きな順に並べる"),
        does = Text(
            "On the Home you get signed in, puts the live channels you follow in the order you choose, your favorite channels " +
                "first, in the Following tab and the row of channels you follow at the top of the feed.",
            "ログインしたときのホームで、フォロー中のタブとフィードの上のフォロー中の列の" +
                "ライブを、選んだ順に並べます。お気に入りのチャンネルが先頭に来ます。",
        ),
        doesNot = Text(
            "Offline channels keep Twitch's order, as does Home when you are signed out. Favorites are " +
                "the list below (Twitch's own menus can't take a new item), first to last as you write them; letter case and " +
                "an @ in front of a name don't matter. With Twitch's order and no favorites, nothing changes.",
            "オフラインのチャンネルは Twitch の順のままです。ログインしていないときのホームも変えません。" +
                "お気に入りは下のリストに書きます（Twitch のメニューには項目を足せないため）。書いた順に並びます。" +
                "大文字と小文字、名前の前の @ は区別しません。「Twitch の順」でお気に入りが空なら、何も変わりません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Each answer is looked at as it arrives; what is already on screen changes when the page is pulled to refresh.
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "interface.following_order.sort", Text("After your favorites", "お気に入りのあと"),
                listOf(
                    Option("twitch", Text("Twitch's order", "Twitch の順")),
                    Option("most_viewers", Text("Most viewers first", "視聴者の多い順")),
                    Option("fewest_viewers", Text("Fewest viewers first", "視聴者の少ない順")),
                    Option("name", Text("By name", "名前の順")),
                ),
                "twitch",
            ),
        ),
        lists = listOf(
            WordList("interface.following_order.favorites", Text("Favorite channels", "お気に入りのチャンネル"),
                Text("A user name or display name per line, in the order you want", "1 行に 1 つ（ユーザー名か表示名）。書いた順に並びます")),
        ),
    )

    val appShortcuts = Feature(
        id = "interface.app_shortcuts",
        group = Group.INTERFACE,
        title = Text("Open channels from the app icon", "アプリのアイコンからチャンネルを開く"),
        does = Text(
            "Touch and hold ViolaTV's icon to open a channel from the list below in one tap. Android can also put each one " +
                "on the home screen as an icon of its own: hold it in that menu and drag it out.",
            "ViolaTV のアイコンを長押しすると、下のリストのチャンネルを 1 回で開けます。そのメニューの項目を長押ししてドラッグすると、" +
                "ホーム画面にそのチャンネルだけのアイコンとして置けます。",
        ),
        doesNot = Text(
            "Up to four, by user name (the part after twitch.tv/; an @ in front doesn't matter); a display name in Japanese or " +
                "other non-Latin letters can't be used, so write the user name. Nothing is fetched: each icon is the name's first letter. The list takes effect when you leave these " +
                "settings. Off, the menu loses them, and one put on the home screen greys out.",
            "最大 4 つで、英数字のユーザー名（twitch.tv/ のあとの部分。前の @ は区別しません）で書きます。日本語などの表示名では見つけられません。" +
                "何も取りに行かず、アイコンは名前の最初の 1 文字です。リストは、この設定を離れたときに反映します。" +
                "オフにするとメニューから消え、ホーム画面に置いたものは灰色になります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        lists = listOf(
            WordList("interface.app_shortcuts.channels", Text("Channels", "チャンネル"),
                Text("A user name per line, as in twitch.tv/name", "1 行に 1 つ、twitch.tv/名前 の名前の部分")),
        ),
    )

    val continueWatching = Feature(
        id = "interface.continue_watching",
        group = Group.INTERFACE,
        title = Text("Tidy up Continue Watching", "「視聴を続ける」を整理する"),
        does = Text(
            "On the Home you get signed in, leaves videos out of Continue Watching, in the Following tab and the feed's card: " +
                "the videos you have watched to the end (to their last 3%, or last 2 minutes if that is longer) and the videos you list.",
            "ログインしたときのホームで、フォロー中のタブとフィードのカードの「視聴を続ける」から動画を外します。" +
                "最後まで見た動画（残りが 3% か 2 分の長いほうより短い）と、リストに書いた動画です。",
        ),
        doesNot = Text(
            "Twitch's record of what you watched stays as it is: only what is shown changes. Home when you are signed out " +
                "stays as it is. To hide the whole row, use \"Hide parts of Home\". A stream's video watched up to its live " +
                "end leaves too, until the stream goes on long enough.",
            "Twitch に残る視聴の記録は変えません。変わるのは表示だけです。ログインしていないときのホームも変えません。" +
                "行ごと隠すときは「ホームの一部を隠す」を使います。配信中の動画をライブの近くまで見た場合も、配信がしばらく続くまでは外れます。",
        ),
        searchTerms = Text("Continue Watching", "視聴を続ける、続きから見る"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        // Each answer is looked at as it arrives; what is already on screen changes when the page is pulled to refresh.
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("interface.continue_watching.finished", Text("Videos you have watched to the end", "最後まで見た動画"), true),
        ),
        lists = listOf(
            WordList("interface.continue_watching.videos", Text("Videos to leave out", "外す動画"),
                Text("A video's link or number per line (twitch.tv/videos/…)", "1 行に 1 つ（動画のリンクか番号。twitch.tv/videos/…）")),
        ),
    )

    val hideClips = Feature(
        id = "interface.hide_clips",
        group = Group.INTERFACE,
        title = Text("Hide the Clips tabs", "クリップのタブを隠す"),
        does = Text(
            "Hides the Clips tab of Home and the Clips tab of a channel's page.",
            "ホームのクリップのタブと、チャンネルのページのクリップのタブを隠します。",
        ),
        doesNot = Text(
            "Clip links still open, and a channel page opened for a clip keeps its tab. Twitch's newer screens (Home on phones and some channel pages) keep theirs.",
            "クリップのリンクはこれまでどおり開きます。クリップを見るために開いたチャンネルのページでは、タブを残します。" +
                "Twitch の新しい画面（端末のホームや一部のチャンネルのページ）では、タブは残ります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        // Home and a channel's page take their tabs when they are made.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val watch = Feature(
        id = "interface.watch",
        group = Group.INTERFACE,
        title = Text("Get notified about channels you pick", "選んだチャンネルの見どころを通知する"),
        does = Text(
            "Notifies you every 15 to 60 minutes when a listed channel goes live in a game you pick, puts a keyword in its title, or shares a game with another listed channel. " +
                "Optional checks add quiet Starts soon reminders and a morning card summarizing last night's streams and top clips.",
            "登録したチャンネルが指定のゲームを始めたとき、題に指定の言葉を入れたとき、または 2 人が同じゲームを遊んでいるときに 15〜60 分ごとの確認で通知します。" +
                "チェックで「もうすぐ始まりそう」の静かな通知や、昨夜の配信と人気クリップの朝まとめも出せます。",
        ),
        doesNot = Text(
            "Doesn't notify a stream just for starting, and uses no Twitch account: it reads what Twitch shows everyone. Up to 20 " +
                "channels, by user name (the part after twitch.tv/; an @ in front doesn't matter); a display name in Japanese or other " +
                "non-Latin letters can't be used, so write the user name. A stream tells each reason once. Android may hold the checks " +
                "back while the phone sleeps or its battery is low, and after a restart or a force stop they resume once ViolaTV is " +
                "opened. Notifications need Android's permission, asked when you turn this on. The lists take effect when you leave " +
                "these settings. The usual start needs two or more past streams kept as videos on that weekday, within an hour of " +
                "each other (a day's first stream only); they are read once a day and kept in this app only. The digest is made once " +
                "between 5:00 and 12:00, only while charging on Wi-Fi; a morning without that has none.",
            "配信を始めただけでは通知しません。Twitch のアカウントは使わず、だれにでも見える情報を読みます。最大 20 チャンネルで、" +
                "英数字のユーザー名（twitch.tv/ のあとの部分。前の @ は区別しません）で書きます。日本語などの表示名では見つけられません。" +
                "1 つの配信で、同じ理由は 1 回だけ通知します。端末が眠っている間や電池が少ないときは Android が確認を遅らせることがあり、" +
                "端末の再起動やアプリの強制停止のあとは、ViolaTV を開くと再開します。通知には Android の通知の許可が要ります（オンにしたときに聞きます）。" +
                "リストは、この設定を離れたときに反映します。いつもの開始時刻には、動画として残った過去の配信が、その曜日に 2 回以上、" +
                "1 時間以内にそろっていることが要ります（数えるのはその日の最初の配信だけ）。過去の配信は 1 日 1 回だけ読み、このアプリの中だけに置きます。" +
                "昨夜のまとめは 5:00〜12:00 に 1 回、充電中で Wi-Fi のときだけ作ります。その条件がない朝は作りません。",
        ),
        searchTerms = Text("notifications, favorite channels, Morning digest, Keep an eye on", "見張る、お気に入りの配信、朝の昨夜まとめ"),
        destinations = listOf(
            Destination("gql.twitch.tv", Text("Whether the channels you list are live, with their title and game; with Starts soon, " +
                "once a day the start and length of their past streams; with Last night's digest, once a morning their streams of last " +
                "night with the games of their chapters, and their three most watched clips of the day; all without your account",
                "リストのチャンネルが配信中か、その題とゲーム。「もうすぐ始まりそう」では 1 日 1 回、過去の配信の開始時刻と長さ。" +
                    "「昨夜のまとめ」では朝 1 回、昨夜の配信と章のゲーム、その日の人気のクリップ 3 つ（どれもアカウントなし）")),
            Destination("static-cdn.jtvnw.net", Text("With Last night's digest, once a morning: the small pictures of the clips in it",
                "「昨夜のまとめ」で朝 1 回：まとめのクリップの小さな画像")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        // The checks are scheduled again when the settings are left.
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "interface.watch.every", Text("Look every", "確かめる間隔"),
                listOf(
                    Option("15", Text("15 minutes", "15 分")),
                    Option("30", Text("30 minutes", "30 分")),
                    Option("60", Text("1 hour", "1 時間")),
                ),
                "30",
            ),
            Choice(
                "interface.watch.quiet", Text("Sleeping hours (no sound)", "寝る時間（音を鳴らさない）"),
                listOf(
                    Option("off", Text("None", "なし")),
                    Option("23-7", Text("23:00 to 7:00", "23:00〜7:00")),
                    Option("0-8", Text("0:00 to 8:00", "0:00〜8:00")),
                    Option("1-9", Text("1:00 to 9:00", "1:00〜9:00")),
                ),
                "23-7",
            ),
        ),
        lists = listOf(
            WordList("interface.watch.channels", Text("Channels to notify about", "通知するチャンネル"),
                Text("A user name per line, as in twitch.tv/name", "1 行に 1 つ、twitch.tv/名前 の名前の部分")),
            WordList("interface.watch.games", Text("Games", "ゲーム"),
                Text("A game or category per line, such as Overwatch", "1 行に 1 つ（Overwatch など、ゲームかカテゴリの名前）")),
            WordList("interface.watch.words", Text("Words in the title", "題に入る言葉"),
                Text("A word per line, such as karaoke or 歌枠", "1 行に 1 つ（歌枠など）")),
        ),
        checks = listOf(
            Check("interface.watch.together", Text("Two of them playing the same game", "2 人が同じゲームを配信している"), true),
            Check("interface.watch.soon", Text("Starts soon, by their usual time (quiet)", "もうすぐ始まりそう（いつもの時刻から、音なし）"), false),
            Check("interface.watch.morning", Text("Last night's digest (in the morning, charging, Wi-Fi)", "昨夜のまとめ（朝、充電中・Wi-Fi）"), false),
        ),
    )

    val streamRhythm = Feature(
        id = "playback.stream_rhythm",
        group = Group.PLAYBACK,
        title = Text("Show how long the stream usually runs", "いつもの配信の長さを出す"),
        does = Text(
            "Adds how long the channel's streams usually run (the middle of its last 30) after the time live that Twitch's " +
                "player shows with its controls, as in 1:01:46 · usually 3h, or says that this one runs longer than usual: " +
                "whether starting it before bed is worth it.",
            "Twitch のプレイヤーの操作に出る配信の経過時間のあとに、そのチャンネルのいつもの配信の長さ（過去 30 回の真ん中）を足します" +
                "（1:01:46 ・ いつもは 3 時間 のように）。いつもより長いときは「いつもより長め」と出します。寝る前に見始めて大丈夫かが分かります。",
        ),
        doesNot = Text(
            "Videos and clips stay as they are. The usual length needs three past streams kept as videos; a channel that keeps " +
                "fewer adds nothing. Uses no Twitch account. Off, the time shows as Twitch has it. Where it doesn't fit, it is " +
                "shortened, and where even that doesn't fit, it isn't shown.",
            "動画とクリップは変えません。いつもの長さには、動画として残った過去の配信が 3 回以上要ります。少ないチャンネルでは何も足しません。" +
                "Twitch のアカウントは使いません。オフにすると、経過時間は Twitch のとおりに戻ります。入りきらないときは短い形で出し、" +
                "それでも入らなければ出しません。",
        ),
        destinations = listOf(
            Destination("gql.twitch.tv", Text("When a live stream opens: when it started, and the start and length of the channel's past " +
                "streams, without your account", "ライブ配信を開いたとき：その配信の開始時刻と、チャンネルの過去の配信の開始時刻と長さ（アカウントなし）")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        // Read as each stream opens.
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val pipLinks = Feature(
        id = "fix.pip_links",
        group = Group.CORE,
        title = Text("Open links properly during picture in picture", "ピクチャーインピクチャー中のリンクを正しく開く"),
        does = Text(
            "Fixes links opened while a video plays in picture in picture: the channel opens and the video goes to the mini player, instead of the old video coming back full screen. Also hides watch streak pop-ups while the video is in picture in picture.",
            "動画をピクチャーインピクチャーで再生中に開いたリンクを直します。前の動画が全画面に戻ってしまわず、ミニプレイヤーになってリンク先のチャンネルが開きます。ピクチャーインピクチャーの間は連続視聴記録のポップアップも隠します。",
        ),
        doesNot = Text(
            "Only Twitch's Android player; the newer player Twitch moves some accounts to has its own picture in picture.",
            "Twitch の Android 版のプレイヤーだけです。Twitch が一部のアカウントに出す新しいプレイヤーには、別のピクチャーインピクチャーがあります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    private val qualities = listOf(
        Option("source", Text("Source (best)", "ソース（最高）")),
        Option("1080p60", Text("1080p60", "1080p60")),
        Option("1080p", Text("1080p", "1080p")),
        Option("720p60", Text("720p60", "720p60")),
        Option("720p", Text("720p", "720p")),
        Option("480p", Text("480p", "480p")),
        Option("360p", Text("360p", "360p")),
        Option("160p", Text("160p", "160p")),
    )

    val defaultQuality = Feature(
        id = "playback.default_quality",
        group = Group.PLAYBACK,
        title = Text("Start videos at a set quality", "決めた画質で再生を始める"),
        does = Text(
            "Starts videos at the quality chosen here, and at a second one on mobile data if you like, until you " +
                "pick a quality in the player; Twitch remembers what you pick there.",
            "プレイヤーで画質を選ぶまでは、ここで選んだ画質で再生を始めます。モバイル通信のときの画質も別に選べます。" +
                "プレイヤーで選んだ画質は、これまでどおり Twitch が覚えます。",
        ),
        doesNot = Text(
            "When a video doesn't have the quality, Twitch picks one automatically, as it does now.",
            "動画にその画質が無いときは、これまでどおり Twitch が自動で選びます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "playback.default_quality.wifi", Text("Quality", "画質"),
                listOf(Option("auto", Text("Auto", "自動"))) + qualities, "source",
            ),
            Choice(
                "playback.default_quality.mobile", Text("On mobile data", "モバイル通信のとき"),
                listOf(Option("same", Text("Same as above", "上と同じ")), Option("auto", Text("Auto", "自動"))) + qualities.drop(1),
                "same",
            ),
        ),
    )

    val latency = Feature(
        id = "playback.latency",
        group = Group.PLAYBACK,
        title = Text("Show the stream delay", "遅延を表示する"),
        does = Text(
            "Shows how far behind the broadcast a live stream plays, after the viewer count on the player, every second.",
            "ライブ配信の配信者からの遅延を、プレイヤーの視聴者数のあとに 1 秒ごとに表示します。",
        ),
        doesNot = Text(
            "Doesn't change the delay; videos and clips show nothing. Where it doesn't fit, it is shortened, and where even " +
                "that doesn't fit, it isn't shown.",
            "遅延そのものは変えません。動画とクリップでは表示しません。入りきらないときは短い形で出し、それでも入らなければ出しません。",
        ),
        searchTerms = Text("latency", "遅れ"),
        destinations = listOf(),
        control = Control.SWITCH,
        // It adds to Twitch's own player, so it waits to be asked for.
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val upsells = Feature(
        id = "interface.upsells",
        group = Group.INTERFACE,
        title = Text("Hide subscription and Turbo offers", "サブスクと Turbo の勧めを隠す"),
        does = Text(
            "Hides Subscribe, Gift a Sub and Twitch Turbo promotions across the player, chat header, channel profiles, Home and Settings. " +
                "Discount banners, \"Tap Follow!\" free-sub prompts, and startup or mid-ad Turbo offers are hidden too.",
            "プレイヤー・チャットの上・プロフィール・ホーム・設定に出るサブスクライブやサブスクを贈るボタン、Twitch Turbo（「広告なしで試してみる」など）の勧めをまとめて隠します。" +
                "割引の帯や「フォローをタップ！」の帯、起動時や広告中の案内も出なくなります。",
        ),
        doesNot = Text(
            "Your own subscriptions still show, and the Turbo row of Settings stays. The banners above the chat that ask you to " +
                "gift subs (hype trains, leaderboards with \"Gift a Sub now to be #1!\") are for \"Hide banners above the chat " +
                "(hype trains, leaderboards)\", and Get Bits for \"Hide Bits around the chat\". Home's Turbo tab, Subscribe on " +
                "goals and Drops, and the newer player's Subscribe and Gift a Sub stay.",
            "サブスク中の表示はそのまま出ます。設定の Twitch Turbo の項目は残ります。チャットの上の、サブスクを贈るよう呼びかける帯" +
                "（ハイプトレイン、「いまサブスクを贈ればナンバー1！」のランキング）は「チャットの上の帯（ハイプトレイン・ランキング）を隠す」、" +
                "「ビッツの購入」は「チャットまわりのビッツを隠す」の担当です。ホームの Turbo のタブ、目標と Drops のサブスクライブ、" +
                "新しいプレイヤーのサブスクライブとサブスクを贈るは残ります。",
        ),
        searchTerms = Text("Subscribe, Gift a Sub, Turbo, Try Ad-Free, Go Ad-Free, Ad-free viewing, Tap Follow!, Off Your Next Sub, discount", "サブスクライブ、サブスクを贈る、Turbo、広告なしで試してみる、広告なし視聴、フォローをタップ！、次のサブスクが、割引"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // A stream already open keeps the buttons it was given.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val upsellsSignup = Feature(
        id = "interface.upsells_signup",
        group = Group.INTERFACE,
        title = Text("Turbo offer after signing up", "登録の直後の Turbo の案内"),
        does = Text(
            "While \"Hide subscription and Turbo offers\" is on, doesn't open the Turbo offer Twitch shows right after you sign up.",
            "「サブスクと Turbo の勧めを隠す」がオンのとき、登録の直後に Twitch が開く Turbo の案内を開きません。",
        ),
        doesNot = Text(
            "Has no switch of its own: it follows \"Hide subscription and Turbo offers\". Turbo can still be bought from Settings.",
            "自分のスイッチはありません。「サブスクと Turbo の勧めを隠す」に従います。Turbo は設定から買えます。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        internal = true,
    )

    val webPageErrors = Feature(
        id = "fix.web_page_errors",
        group = Group.CORE,
        title = Text("Keep in-app web pages open", "アプリの中の Web のページを閉じない"),
        does = Text(
            "Keeps Twitch's in-app web pages (Create Clip, Report, Sign up and others) open when a request they make " +
                "to another site fails its certificate check, as it can behind an ad blocker or VPN that filters HTTPS.",
            "クリップの作成・報告・登録などのアプリ内の Web のページを、ほかのサイトへの通信が証明書の確認で失敗しても" +
                "閉じないようにします。HTTPS を調べる広告ブロッカーや VPN を使っていると起きることがあります。",
        ),
        doesNot = Text(
            "The failed request stays blocked, and an error on the page's own site still closes it.",
            "失敗した通信は止めたままです。ページそのもののサイトで起きたエラーでは、これまでどおり閉じます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val signedOut = Feature(
        id = "interface.signed_out",
        group = Group.INTERFACE,
        title = Text("Watch without signing in", "ログインせずに見る"),
        does = Text(
            "While you are signed out, opens Twitch's own signed-out mode instead of stopping at the Log In / Sign Up screen: " +
                "streams, videos and chat can be watched.",
            "ログインしていないとき、「ログイン／登録」の画面で止まらずに、Twitch 自身のログインせずに見る形で開きます。" +
                "配信・動画・チャットを見られます。",
        ),
        doesNot = Text(
            "Following, chatting and other account actions still ask you to sign in, and signing in works as before.",
            "フォローやチャットへの書き込みなど、アカウントが要る操作では、これまでどおりログインを求められます。ログインもこれまでどおりできます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Twitch picks the first screen when it starts.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val chatLook = Feature(
        id = "chat.look",
        group = Group.CHAT,
        title = Text("Change chat text size and spacing", "チャットの文字の大きさと間隔を変える"),
        does = Text(
            "Sets the size of chat text and the space between messages and between their lines, and can tint every other message so rows are easier to follow.",
            "チャットの文字の大きさと、発言の間と行の間隔を変えます。1 行おきに薄く色を付けて、行を追いやすくもできます。",
        ),
        doesNot = Text(
            "Emotes and badges keep their size (\"Change the size of emotes, badges and GIFs\" sets it), and messages Twitch highlights keep their color.",
            "エモートとバッジの大きさは変わりません（「エモート・バッジ・GIF の大きさを変える」で変えられます）。Twitch が色を付ける発言は、その色のままです。",
        ),
        searchTerms = Text("Chat text and rows, font size", "チャットの文字と行、文字サイズ"),
        destinations = listOf(),
        control = Control.SWITCH,
        // It changes how Twitch's chat looks, so it waits to be asked for.
        defaultOn = false,
        // A chat already open keeps its look; the next chat opened follows the choices.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "chat.look.text_size", Text("Text size", "文字の大きさ"),
                listOf(
                    Option("small", Text("Small", "小")), Option("standard", Text("Standard", "標準")),
                    Option("large", Text("Large", "大")), Option("larger", Text("Larger", "特大")),
                ),
                "large",
            ),
            Choice(
                "chat.look.spacing", Text("Line spacing", "行の間隔"),
                listOf(
                    Option("standard", Text("Standard", "標準")), Option("roomy", Text("Roomy", "広め")),
                    Option("roomier", Text("Roomier", "もっと広く")),
                ),
                "standard",
            ),
            Choice(
                "chat.look.rows", Text("Every other message", "1 行おきの色"),
                listOf(Option("tinted", Text("Tinted", "付ける")), Option("plain", Text("Plain", "付けない"))),
                "tinted",
            ),
        ),
    )

    val chatImageSize = Feature(
        id = "chat.image_size",
        group = Group.CHAT,
        title = Text("Change the size of emotes, badges and GIFs", "エモート・バッジ・GIF の大きさを変える"),
        does = Text(
            "Sets the size of the emotes and badges in chat messages, and can make the GIFs people send in chat smaller; " +
                "third-party emotes follow the emote size.",
            "チャットの発言の中のエモートとバッジの大きさを変え、チャットに送られた GIF を小さくできます。" +
                "ほかのサービスのエモートも、エモートの大きさに合わせます。",
        ),
        doesNot = Text(
            "Emotes and badges outside chat messages, such as in the emote picker, channel points and the hype train, keep their size. " +
                "To stop GIFs moving or hide them, apart from animated emotes, use Twitch's own chat settings (Animated GIFs, Show GIFs in Chat).",
            "チャットの発言の外（エモートの一覧、チャンネルポイント、ハイプトレインなど）のエモートとバッジは、大きさが変わりません。" +
                "GIF だけを止める・隠すには、Twitch 自身のチャット設定（「アニメーションGIF」「チャットでGIFを表示」）を使ってください。",
        ),
        searchTerms = Text("Emote, badge and GIF size", "スタンプ、GIF"),
        destinations = listOf(),
        control = Control.SWITCH,
        // It changes how Twitch's chat looks, so it waits to be asked for.
        defaultOn = false,
        // Each image is sized as it loads, so the next message follows the choices.
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "chat.image_size.emote", Text("Emote size", "エモートの大きさ"),
                listOf(
                    Option("small", Text("Small", "小")), Option("standard", Text("Standard", "標準")),
                    Option("large", Text("Large", "大")), Option("larger", Text("Larger", "特大")),
                ),
                "standard",
            ),
            Choice(
                "chat.image_size.badge", Text("Badge size", "バッジの大きさ"),
                listOf(
                    Option("small", Text("Small", "小")), Option("standard", Text("Standard", "標準")),
                    Option("large", Text("Large", "大")), Option("larger", Text("Larger", "特大")),
                ),
                "standard",
            ),
            Choice(
                "chat.image_size.gif", Text("GIF size", "GIF の大きさ"),
                listOf(
                    Option("smaller", Text("Smaller", "もっと小さく")), Option("small", Text("Small", "小")),
                    Option("standard", Text("Standard", "標準")),
                ),
                "standard",
            ),
        ),
    )

    val chatFilters = Feature(
        id = "chat.filters",
        group = Group.CHAT,
        title = Text("Hide and highlight messages", "発言を隠す・目立たせる"),
        does = Text(
            "Hides chat messages, live and in a video's chat replay, that contain words you list or come from people you " +
                "list, and tints messages that contain your highlight words or come from people you highlight. Danmaku leaves the hidden ones out too.",
            "リストの言葉を含む発言や、リストの人の発言を、ライブのチャットと動画のチャットリプレイに出しません。" +
                "目立たせる言葉を含む発言や、目立たせる人の発言には色を付けます。隠した発言は弾幕にも流しません。",
        ),
        doesNot = Text(
            "Changes only what this device shows; the lists start empty, and letter case doesn't matter.",
            "この端末の表示だけを変えます。リストは最初は空です。大文字と小文字は区別しません。",
        ),
        searchTerms = Text("block words, muted words, filter", "NG ワード、NGワード、フィルター、メッセージを隠す"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        lists = listOf(
            WordList("chat.filters.hidden_words", Text("Hide messages with", "隠す言葉"), Text("A word or phrase per line", "1 行に 1 つ")),
            WordList("chat.filters.hidden_users", Text("Hide messages from", "隠す人"), Text("A user name per line", "1 行に 1 人（ユーザー名）")),
            WordList("chat.filters.highlight_words", Text("Highlight messages with", "目立たせる言葉"), Text("A word or phrase per line", "1 行に 1 つ")),
            WordList("chat.filters.highlight_users", Text("Highlight messages from", "目立たせる人"), Text("A user name per line", "1 行に 1 人（ユーザー名）")),
        ),
    )

    val recentMessages = Feature(
        id = "chat.recent_messages",
        group = Group.CHAT,
        title = Text("Show messages from before you came", "入る前の発言を出す"),
        does = Text(
            "When you open a stream's chat, shows the messages sent just before you came above Twitch's \"New\" line, " +
                "with the time they were sent, the way Twitch shows its own chat history. The service is told only the channel's name.",
            "配信のチャットを開いたとき、入る直前の発言を、Twitch の「NEW」の線の上に、送られた時刻のまま、" +
                "Twitch 自身のチャットの履歴と同じ形で出します。サービスに伝わるのはチャンネルの名前だけです。",
        ),
        doesNot = Text(
            "Deleted messages and people you blocked are left out, and danmaku does not fly them. Opening the chat waits " +
                "up to 4 seconds for the service; if it has not answered by then, the chat starts as usual.",
            "消された発言とブロックした人の発言は出さず、弾幕にも流しません。チャットを開くとき、サービスの答えを最大 4 秒待ちます。" +
                "それまでに答えがなければ、いつもどおり始まります。",
        ),
        searchTerms = Text("Recent messages, chat history", "過去のチャット、最近の発言、履歴"),
        destinations = listOf(
            Destination("recent-messages.robotty.de", Text("The last messages of the channel whose chat you open, by its name", "開いたチャットのチャンネルの最近の発言（チャンネルの名前で問い合わせ）")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        parts = listOf(Part("live_repeats", Text("Showing a message once when it also arrives live", "ライブでも届いた発言を二度出さない"))),
    )

    val mentions = Feature(
        id = "chat.mentions",
        group = Group.CHAT,
        title = Text("Highlight messages that mention you", "名前を呼ばれた発言を目立たせる"),
        does = Text(
            "Gives a live chat message that mentions you a faint tint and a line on its left: your user name or display name, " +
                "with or without @, or a name you list. It can also vibrate once for each new one.",
            "ライブのチャットで、あなたの名前（ユーザー名か表示名。@ があってもなくても）か、リストの名前を含む発言に、" +
                "薄い色と左の線を付けます。新しく届いたものごとに、1 回振動させることもできます。",
        ),
        doesNot = Text(
            "Your own messages and video chat replay are left as they are. A name counts only as a whole word (\"ann\" " +
                "doesn't mark \"anna\"); a Japanese name counts wherever it is. Signed out, only the names you list count.",
            "自分の発言と、動画のチャットリプレイはそのままです。名前は単語として含むときだけ数えます（ann は anna に付きません）。" +
                "日本語の名前は、どこに含まれていても数えます。ログインしていないときは、リストの名前だけを見ます。",
        ),
        searchTerms = Text("Messages that mention you, @mention", "名前を呼ばれたら知らせる、メンション"),
        destinations = listOf(),
        control = Control.SWITCH,
        // It marks only messages that name you, and vibrates only when asked.
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "chat.mentions.vibrate", Text("Vibrate", "振動"),
                listOf(
                    Option("off", Text("Off", "しない")), Option("short", Text("Short", "短く")),
                    Option("long", Text("Long", "長く")),
                ),
                "off",
            ),
        ),
        lists = listOf(
            WordList("chat.mentions.names", Text("Other names for you", "あなたの別の呼び名"), Text("A name per line", "1 行に 1 つ")),
        ),
    )

    val streamerNotes = Feature(
        id = "chat.streamer_notes",
        group = Group.CHAT,
        title = Text("Keep the streamer's messages", "配信者の発言を残す"),
        does = Text(
            "Keeps the streamer's messages, and the moderators' if you like, in a thin bar above the live chat, so they stay " +
                "after the chat moves on; a reply from the streamer shows the message it answers. Tap the bar to read the " +
                "last ones in full, or close it.",
            "配信者の発言を、選べばモデレーターの発言も、ライブのチャットの上の細い帯に残します。チャットが流れても消えません。" +
                "配信者の返信には、返信先の発言も出します。帯を押すと最近のものを全文で読め、閉じることもできます。",
        ),
        doesNot = Text(
            "Bots such as Nightbot are left out, and so are the other channels' messages in a Shared Chat. The bar starts " +
                "again for each channel, and video chat replay has none.",
            "Nightbot などのボットと、統合チャットのほかのチャンネルの発言は入れません。帯はチャンネルごとに空から始まり、" +
                "動画のチャットリプレイには出ません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        // It adds a bar over the top of the chat, so it waits to be asked for.
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("chat.streamer_notes.moderators", Text("Moderators' messages too", "モデレーターの発言も"), true),
        ),
    )

    val fullReplies = Feature(
        id = "chat.full_replies",
        group = Group.CHAT,
        title = Text("Show replied-to messages in full", "返信先の発言を全部出す"),
        does = Text(
            "Shows the whole \"Replying to\" line above a reply, the way Twitch does once you tap the reply, instead of " +
                "cutting it off with \"…\" after one line.",
            "返信の上の「返信先」の行を、1 行で「…」と切らずに、返信を押したときの Twitch と同じように全部出します。",
        ),
        doesNot = Text("Messages themselves are never cut off; this changes only the line above a reply. With \"Hide reply headers\" on, the line isn't there to show.",
            "発言そのものは、もともと切られません。変わるのは返信の上の行だけです。「返信先の表示を隠す」がオンなら、行ごと隠れます。"),
        searchTerms = Text("Replying to", "返信先は、返事"),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val keepKeyboard = Feature(
        id = "chat.keep_keyboard",
        group = Group.CHAT,
        title = Text("Keep the keyboard after sending", "送ったあとキーボードを閉じない"),
        does = Text(
            "Leaves the keyboard open after you send a chat message, so you can keep typing.",
            "チャットに発言を送ったあともキーボードを開いたままにして、続けて打てるようにします。",
        ),
        doesNot = Text(
            "Twitch still closes it for a message it refuses (slow mode and the like), and when you leave the chat.",
            "Twitch が送らなかったとき（低速モードなど）と、チャットを離れたときは、これまでどおり閉じます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val messageMenu = Feature(
        id = "chat.message_menu",
        group = Group.CHAT,
        title = Text("Base for the chat's long-press menu", "チャットの長押しメニューの土台"),
        does = Text(
            "Lets the chat features add rows to the menu Twitch opens when you long-press a live chat message, and tells " +
                "them which message each row on screen shows. If this isn't available, those rows aren't either.",
            "ライブのチャットの発言を長押ししたときに Twitch が開くメニューに、チャットの機能が行を足せるようにし、" +
                "画面のどの行がどの発言かを伝えます。これが使えないと、それらの行も出ません。",
        ),
        doesNot = Text(
            "Changes nothing by itself: each chat feature that adds a row has its own switch.",
            "これだけでは何も変えません。行を足すそれぞれの機能に、自分のスイッチがあります。",
        ),
        destinations = listOf(),
        control = Control.PATCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        internal = true,
    )

    val translate = Feature(
        id = "chat.translate",
        group = Group.CHAT,
        title = Text("Translate chat", "チャットを訳す"),
        does = Text(
            "Long-press a live chat message and choose Translate to read it in your phone's language, or translate each " +
                "message that isn't in your language automatically. You can choose how translations appear: below the " +
                "original, replacing it, translation first with the original below, inline, or replaced with a language " +
                "tag. By default it uses Google Translate with no account or setup; you can also pick on-device " +
                "translation (nothing is sent), DeepL, or MyMemory.",
            "ライブのチャットの発言を長押しして「訳す」を選ぶか、自分の言語でない発言を自動で端末の言語に訳します。" +
                "表示形式は、原文の下に訳文・訳文に置き換え・訳文の下に小さく原文・同じ行の後ろに並べる・元の言語タグ付き置き換え" +
                "から選べます。既定ではアカウント不要の Google 翻訳を使い、端末の中の翻訳（何も送らない）・DeepL・MyMemory も選べます。",
        ),
        doesNot = Text(
            "Only the words of a message are translated or sent: names, @mentions, emotes and links are not. A message " +
                "a moderator deleted is not translated, unless \"Keep deleted messages\" shows it. Video chat replay and the view of a reply thread (opened from a " +
                "reply) are left as they are. Translating on the phone needs Android 12 or later and a translation service " +
                "from the phone's maker (Pixel phones have one); where there is none, the settings say so. A message is " +
                "translated once and remembered until the app closes.",
            "訳すもの・送るものは発言の言葉だけで、名前・@ の呼びかけ・エモート・リンクは含めません。モデレーターが削除した" +
                "発言は、「消された発言を残す」で見えているとき以外は訳しません。動画のチャットリプレイと、返信から開くスレッドの画面はそのままです。端末の中で訳すには、" +
                "Android 12 以降と、端末の会社の翻訳サービス（Pixel にはあります）が要ります。無い端末では、設定にそう出ます。" +
                "同じ文は一度だけ訳し、アプリを閉じるまで覚えます。",
        ),
        destinations = listOf(
            Destination("translate.googleapis.com", Text("The words of a message to translate, when you pick Google Translate", "訳す発言の言葉（Google 翻訳を選んだとき）")),
            Destination("api.mymemory.translated.net", Text("The words of a message to translate, when you pick MyMemory", "訳す発言の言葉（MyMemory を選んだとき）")),
            Destination("api-free.deepl.com", Text("The words of a message to translate, with your DeepL API Free key, when you pick DeepL", "訳す発言の言葉と、DeepL API Free のキー（DeepL を選んだとき）")),
            Destination("api.deepl.com", Text("The same, when your DeepL key is a paid (Pro) one", "同じもの（DeepL のキーが有料の Pro のとき）")),
        ),
        control = Control.SWITCH,
        // It adds a row to Twitch's menu and lines under messages, so it waits to be asked for.
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "chat.translate.service", Text("Translate with", "訳し方"),
                listOf(
                    Option("google", Text("Google Translate (online, no account)", "Google 翻訳（外部、アカウント不要）")),
                    Option("device", Text("This phone (nothing is sent)", "この端末（何も送らない）")),
                    Option("deepl", Text("DeepL (online, your key)", "DeepL（外部、自分のキー）")),
                    Option("mymemory", Text("MyMemory (online, no key)", "MyMemory（外部、キー不要）")),
                ),
                "google",
            ),
            Choice(
                "chat.translate.style", Text("Display format", "表示形式"),
                listOf(
                    Option("below", Text("Below the original", "原文の下に訳文")),
                    Option("replace", Text("Replace the original", "訳文に置き換え")),
                    Option("above", Text("Translation first, original below", "訳文の下に小さく原文")),
                    Option("inline", Text("Next to the original", "同じ行の後ろに並べる")),
                    Option("tag", Text("Replace with language tag", "訳文に置き換え＋元の言語")),
                ),
                "below",
            ),
        ),
        lists = listOf(
            WordList(
                "chat.translate.deepl_key", Text("DeepL API key", "DeepL の API キー"),
                Text("Your DeepL API key (:fx for free; shared automatically across translation features when others are left blank)",
                    "DeepL の API キー（無料枠は :fx で終わる。1 か所に入れれば、空欄のほかの翻訳機能でも自動で共用します）"),
                onlyWhen = When("chat.translate.service", "deepl"),
                secret = true,
            ),
        ),
        checks = listOf(
            Check("chat.translate.auto", Text("Translate messages not in my language automatically", "自分の言語でない発言を自動で訳す"), true),
        ),
    )

    val chatSearch = Feature(
        id = "chat.search",
        group = Group.CHAT,
        title = Text("Search the chat", "チャットを探す"),
        does = Text(
            "Long-press a live chat message to search the messages you have seen in this stream by words or names, or " +
                "to list only that person's messages.",
            "ライブのチャットの発言を長押しすると、この配信で見た発言を、言葉か名前で探したり、その人の発言だけを並べたりできます。",
        ),
        doesNot = Text(
            "It looks only at the messages that came while you watched (the last 500), and fetches nothing. They are " +
                "forgotten when you open another channel or close the app; a message a moderator deleted leaves them once " +
                "the chat shows it deleted, unless \"Keep deleted messages\" shows it. The view of a reply thread (opened from a reply) has no search.",
            "見ているあいだに届いた発言（新しい 500 件）だけを見て、何も取りに行きません。別のチャンネルを開くか、" +
                "アプリを閉じると忘れます。モデレーターが削除した発言は、チャットに削除済みと出た時点で外します（「消された発言を残す」で見えているときは残します）。" +
                "返信から開くスレッドの画面には、探す行はありません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val chatLayers = Feature(
        id = "chat.layers",
        group = Group.CHAT,
        title = Text("Gather reactions in a fast chat", "速いチャットの反応を帯にまとめる"),
        does = Text(
            "In a fast live chat, gathers emote-only messages, laughter and repeated reactions into a compact counter strip above the chat (\"😂 ×148  W ×96\") " +
                "so real conversation stays readable. With danmaku on, reactions fly over the video while conversation stays in chat.",
            "流れの速いライブチャットで、エモートだけ・笑い・同じ反応の連投をチャット上端の帯に数でまとめ（「😂 ×148  W ×96」）、会話の行を読みやすく保ちます。" +
                "弾幕がオンのときは、反応を弾幕に流して会話をチャットに残します。",
        ),
        doesNot = Text(
            "Nothing changes while the chat is slow: it starts once more than 20 messages came in 10 seconds, and stops " +
                "after 10 calmer seconds. Messages from the streamer, moderators, VIPs and you (in a Shared Chat, the other " +
                "channel's too), replies, questions, links, first messages, Cheers with Bits and messages that mention you " +
                "always stay in the rows, and so do short answers like yes, no, ok or a number until several others say the " +
                "same. The messages from before you came, and messages \"Hide and highlight messages\" hides, aren't counted. " +
                "The counted messages don't come back when you scroll up, but \"Search the chat\" still finds them, even one a " +
                "moderator deleted later. A video's chat replay is left as it is.",
            "遅いチャットでは何も変えません。10 秒に 20 件を超えたら分け始め、落ち着いた 10 秒のあとで戻します。配信者・モデレーター・" +
                "VIP・自分の発言（統合チャットでは相手のチャンネルの方も）、返信、質問、リンク、初めての発言、ビッツの Cheer、名前を呼ばれた発言は、" +
                "必ず行に残します。yes・no・ok・数字のような短い答えも、ほかの何人もが同じことを言うまでは行に残します。" +
                "入る前の発言と、「発言を隠す・目立たせる」で隠した発言は数えません。" +
                "数にまとめた発言は、遡っても行には出ませんが、「チャットを探す」では見つかります（あとでモデレーターが消した発言も）。" +
                "動画のチャットリプレイはそのままです。",
        ),
        searchTerms = Text("Cheers above, talk below, emote spam", "感情は上に、会話は行に、草、連投"),
        destinations = listOf(
            Destination("static-cdn.jtvnw.net", Text("The images of Twitch's emotes counted in the strip", "帯に数える Twitch のエモートの画像")),
            Destination("cdn.betterttv.net", Text("The images of BetterTTV emotes counted in the strip", "帯に数える BetterTTV のエモートの画像")),
            Destination("cdn.frankerfacez.com", Text("The images of FrankerFaceZ emotes counted in the strip", "帯に数える FrankerFaceZ のエモートの画像")),
            Destination("cdn.7tv.app", Text("The images of 7TV emotes counted in the strip", "帯に数える 7TV のエモートの画像")),
        ),
        control = Control.SWITCH,
        // It takes messages out of Twitch's rows, and they don't come back when scrolling up, so it waits to be asked for.
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val userNotes = Feature(
        id = "chat.user_notes",
        group = Group.CHAT,
        title = Text("Keep your own notes on people in chat", "チャットの人に自分だけのメモを付ける"),
        does = Text(
            "Long-press a live chat message and choose Add a note to write a note on its sender, such as who they are or " +
                "where you met them. From then on their messages carry a small amber dot, and long-pressing one shows the " +
                "note, to read or change. Every note is listed below, one per line, to change or remove.",
            "ライブのチャットの発言を長押しして「メモを付ける」を選ぶと、送った人にメモ（誰か、どこで知ったかなど）を付けられます。" +
                "その人の発言には小さな琥珀色の点が付き、長押しするとメモを読んだり直したりできます。メモは全部この下に" +
                " 1 行に 1 件で並び、直したり消したりできます。",
        ),
        doesNot = Text(
            "Notes stay on this phone and are included in settings backups. When Twitch supplies a user ID, notes " +
                "follow that ID across name changes. Older name-only notes stay editable here and match only messages " +
                "without a user ID. Replays and reply threads have no dots. You can keep 1,000 notes of 200 characters " +
                "each. Saving more replaces the oldest.",
            "メモは端末内に保存し、設定のバックアップにも含めます。ユーザー ID があるときは、名前が変わっても同じ ID の人にだけ表示します。" +
                "名前だけのメモはここで編集でき、ID がない発言にだけ名前で照合します。動画のリプレイと返信スレッドには点が付きません。" +
                "1 件 200 字、1,000 件まで保存でき、上限を超えると古いものから消えます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        // It adds a row to Twitch's menu and dots to rows, so it waits to be asked for.
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        lists = listOf(
            WordList(
                "chat.user_notes.notes", Text("Notes", "メモ"),
                Text("One per line (#11 alice: met at the cup). Keep the ID when editing.", "1 行に 1 件（#11 alice: 大会で知った人）。編集時は ID を残してください。"),
            ),
        ),
    )

    val liveCaptions = Feature(
        id = "playback.live_captions",
        group = Group.PLAYBACK,
        title = Text("Show live captions and translation", "配信の自動字幕と翻訳を出す"),
        does = Text(
            "Transcribes the on-screen stream's audio on this phone (Cohere Transcribe 2.0 Nano, in an isolated process) or " +
                "with Deepgram / OpenAI, rolls finalized captions over or below the video with customizable look, and optionally " +
                "translates them with Google Translate, this phone (Android 12+), DeepL or MyMemory. The player menu lets you " +
                "transcribe the last 30 seconds and view, copy or clear recent captions.",
            "画面に出ている配信の音声をこの端末内（Cohere Transcribe 2.0 Nano・独立プロセス）または Deepgram・OpenAI で文字起こしし、" +
                "好みに調整できる 2 段ロール字幕と翻訳を出します。Google 翻訳・この端末・DeepL・MyMemory での翻訳と、" +
                "プレイヤーの設定で直前 30 秒の文字起こしや字幕履歴の表示・コピー・消去ができます。",
        ),
        doesNot = Text(
            "With This phone, audio stays on the device. Download a speech model here. A missing voice activity " +
                "model downloads automatically. Deepgram and OpenAI receive audio and your API key if selected. " +
                "Translation is separate. When enabled, including for one channel, an online translator receives " +
                "the caption text even with on-device speech recognition. Captions pause during covered ads.",
            "文字起こしで「この端末」を選ぶと音声は外に送りません。ここで認識モデルを取得してください。音声区間の検出モデルがなければ自動で取得します。" +
                "Deepgram や OpenAI を選ぶと音声と API キーをそのサービスへ送ります。" +
                "翻訳は別の設定です。チャンネルごとの指定も含め、外部サービスで翻訳すると端末内で認識した字幕の文も送信します。広告カバー中は字幕を止めます。",
        ),
        searchTerms = Text("Live captions, subtitles, transcribe, Cohere, Deepgram, OpenAI, 30s recap", "自動字幕、文字起こし、翻訳字幕、直前30秒、Cohere、Deepgram、OpenAI"),
        destinations = listOf(
            Destination("huggingface.co", Text("Cohere Nano when you tap Download, and Silero VAD automatically if missing after download or when local captions start", "端末内の認識モデルはダウンロードを押したとき、音声区間検出モデルは取得後や端末内字幕の開始時に未取得なら自動で要求")),
            Destination("us.aws.cdn.hf.co", Text("Delivers the speech and voice activity models when Hugging Face redirects a download here", "Hugging Face から転送されたときに音声認識・音声区間検出モデルを取得")),
            Destination("api.deepgram.com", Text("Stream audio and your Deepgram API key, when you pick Deepgram", "配信の音声と Deepgram の API キー（Deepgram を選んだとき）")),
            Destination("api.openai.com", Text("Stream speech chunks and your OpenAI API key, when you pick OpenAI", "配信の音声チャンクと OpenAI の API キー（OpenAI を選んだとき）")),
            Destination("translate.googleapis.com", Text("Recognized caption text to translate, when you pick Google Translate", "訳す自動字幕の文（Google 翻訳を選んだとき）")),
            Destination("api.mymemory.translated.net", Text("Recognized caption text to translate, when you pick MyMemory", "訳す自動字幕の文（MyMemory を選んだとき）")),
            Destination("api-free.deepl.com", Text("Recognized caption text and your DeepL API Free key, when you pick DeepL", "訳す自動字幕の文と DeepL API Free のキー（DeepL を選んだとき）")),
            Destination("api.deepl.com", Text("The same, when your DeepL key is a paid (Pro) one", "同じもの（DeepL のキーが有料の Pro のとき）")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "playback.live_captions.asr_service", Text("Speech recognition", "文字起こしエンジン"),
                listOf(
                    Option("local", Text("This phone — Cohere Nano (free, offline)", "この端末 — Cohere Nano（無料・オフライン）")),
                    Option("deepgram", Text("Deepgram Nova-3 (your API key)", "Deepgram Nova-3（自分のキー）")),
                    Option("openai", Text("OpenAI (your API key)", "OpenAI（自分のキー）")),
                ),
                "local",
            ),
            Choice(
                "playback.live_captions.model", Text("On-device model", "端末内モデル"),
                listOf(
                    Option("q4", Text("Q4_K_M — 319 MiB (recommended)", "Q4_K_M — 319 MiB（おすすめ）")),
                    Option("q8", Text("Q8_0 — 503 MiB (higher accuracy)", "Q8_0 — 503 MiB（高精度）")),
                ),
                "q4",
                onlyWhen = When("playback.live_captions.asr_service", "local"),
            ),
            Choice(
                "playback.live_captions.threads", Text("CPU threads", "CPU スレッド数"),
                listOf(
                    Option("2", Text("2 (low power)", "2（省電力）")),
                    Option("4", Text("4 (balanced)", "4（標準）")),
                    Option("6", Text("6 (fast)", "6（高速）")),
                ),
                "4",
                onlyWhen = When("playback.live_captions.asr_service", "local"),
            ),
            Choice(
                "playback.live_captions.language", Text("Speech language", "認識する言語"),
                listOf(
                    Option("auto", Text("Auto (14 languages)", "自動（多言語）")),
                    Option("ja", Text("Japanese", "日本語")),
                    Option("en", Text("English", "英語")),
                    Option("ko", Text("Korean", "韓国語")),
                    Option("zh", Text("Chinese", "中国語")),
                    Option("es", Text("Spanish", "スペイン語")),
                    Option("fr", Text("French", "フランス語")),
                    Option("de", Text("German", "ドイツ語")),
                ),
                "auto",
            ),
            Choice(
                "playback.live_captions.style", Text("Display format", "表示形式"),
                listOf(
                    Option("both", Text("Original + translation", "原文と訳文")),
                    Option("translated", Text("Translation only", "訳文だけ")),
                    Option("original", Text("Original only (no translation)", "原文だけ（翻訳しない）")),
                ),
                "both",
            ),
            Choice(
                "playback.live_captions.theme", Text("Caption style", "字幕の見た目"),
                listOf(
                    Option("pill", Text("Frosted pill", "半透明ピル")),
                    Option("outline", Text("Outline (no background)", "縁取り（背景なし）")),
                    Option("box", Text("Black box (broadcast)", "黒帯ボックス")),
                ),
                "pill",
            ),
            Choice(
                "playback.live_captions.position", Text("Placement", "置く場所"),
                listOf(
                    Option("bottom", Text("Bottom of video", "映像の下部")),
                    Option("top", Text("Top of video", "映像の上部")),
                    Option("below", Text("Below video (portrait)", "映像の外・下（縦画面）")),
                ),
                "bottom",
            ),
            Choice(
                "playback.live_captions.size", Text("Text size", "文字の大きさ"),
                listOf(
                    Option("small", Text("Small", "小")),
                    Option("normal", Text("Standard", "標準")),
                    Option("large", Text("Large", "大")),
                    Option("xlarge", Text("Extra large", "特大")),
                ),
                "normal",
            ),
            Choice(
                "playback.live_captions.opacity", Text("Background opacity", "背景の濃さ"),
                listOf(
                    Option("none", Text("None", "なし")),
                    Option("light", Text("Light", "薄め")),
                    Option("medium", Text("Standard", "標準")),
                    Option("dark", Text("Dark", "濃いめ")),
                ),
                "medium",
            ),
            Choice(
                "playback.live_captions.color", Text("Translation color", "訳文の色"),
                listOf(
                    Option("white", Text("White", "白")),
                    Option("yellow", Text("Soft yellow (cinema)", "淡い黄（シネマ風）")),
                    Option("lavender", Text("Soft lavender (Nocturne)", "淡い紫（Nocturne）")),
                    Option("cyan", Text("Soft cyan", "淡い水色")),
                ),
                "white",
            ),
            Choice(
                "playback.live_captions.lines", Text("Rolling display", "流し方"),
                listOf(
                    Option("two", Text("2-line roll (previous + latest)", "2 段ロール（直前＋最新）")),
                    Option("one", Text("Latest utterance only", "1 文のみ")),
                ),
                "two",
            ),
            Choice(
                "playback.live_captions.translate_language", Text("Translate into", "訳す先の言語"),
                listOf(
                    Option("device", Text("Phone language", "端末の言語")),
                    Option("ja", Text("Japanese", "日本語")),
                    Option("en", Text("English", "英語")),
                    Option("ko", Text("Korean", "韓国語")),
                    Option("zh-Hans", Text("Chinese (Simplified)", "中国語（簡体字）")),
                    Option("zh-Hant", Text("Chinese (Traditional)", "中国語（繁体字）")),
                    Option("es", Text("Spanish", "スペイン語")),
                    Option("fr", Text("French", "フランス語")),
                    Option("de", Text("German", "ドイツ語")),
                ),
                "device",
            ),
            Choice(
                "playback.live_captions.service", Text("Translate with", "訳し方"),
                listOf(
                    Option("google", Text("Google Translate (no account)", "Google 翻訳（登録不要）")),
                    Option("device", Text("This phone (Android 12+)", "この端末（Android 12 以降）")),
                    Option("deepl", Text("DeepL (your API key)", "DeepL（自分のキー）")),
                    Option("mymemory", Text("MyMemory (no key)", "MyMemory（キー不要）")),
                ),
                "google",
            ),
            Choice(
                "playback.live_captions.clean", Text("Disfluencies", "言い淀み"),
                listOf(
                    Option("clean", Text("Clean up fillers", "省く")),
                    Option("verbatim", Text("Keep as spoken", "そのまま出す")),
                ),
                "clean",
                onlyWhen = When("playback.live_captions.asr_service", "local"),
            ),
        ),
        lists = listOf(
            WordList(
                "playback.live_captions.deepgram_key", Text("Deepgram API key", "Deepgram の API キー"),
                Text("Your Deepgram API key (free $200 credit available without card)", "Deepgram の API キー（クレカ不要で $200 無料枠あり）"),
                onlyWhen = When("playback.live_captions.asr_service", "deepgram"),
                secret = true,
            ),
            WordList(
                "playback.live_captions.openai_key", Text("OpenAI API key", "OpenAI の API キー"),
                Text("Your OpenAI API key (uses gpt-4o-mini-transcribe)", "OpenAI の API キー（gpt-4o-mini-transcribe を使用）"),
                onlyWhen = When("playback.live_captions.asr_service", "openai"),
                secret = true,
            ),
            WordList(
                "playback.live_captions.deepl_key", Text("DeepL key", "DeepL のキー"),
                Text("Your DeepL API key (a key entered in any translation feature is shared automatically when left blank)",
                    "DeepL の API キー（どれか 1 つの翻訳機能に入れれば、空欄のほかの翻訳機能でも自動で共用します）"),
                onlyWhen = When("playback.live_captions.service", "deepl"),
                secret = true,
            ),
        ),
    )

    val features: List<Feature> = listOf(selfRepair, separateApp, pushNotifications, notificationCheck, settingsScreen, settingsRow, health, updateNotice, nativePlayer, startScreen,
        adId, recentSearches, cleanLinks, backgroundAudio, mediaNotification, audioOnly, adServer, usageReports, linkTracking, crashReports, anrWatchdog, comscore, experimentRefresh, engage, surveys, nielsen, nextVideo, feedAutoplay, updatePrompts, shippedScreens, channelPoints, defaultQuality, latency, upsells, upsellsSignup, webPageErrors, signedOut, chatLook, chatImageSize, chatFilters, recentMessages, mentions, streamerNotes, fullReplies, keepKeyboard, messageMenu, translate, chatSearch, userNotes, chatLayers, drops, danmaku, danmakuButton, danmakuTranslate, thirdPartyEmotes, stitchedAds, clientVideoAds, coverStreamAds, exactCounts, matureWarning, raids, amoled, nocturne, clearStage, customFonts, streamTint, readableNames, nocturneCompose, nocturneReactNative, startTab, timestamps, hideBadges, emotesAsText, hideHighlights, hideAlerts, hideReplies, cookieNotice, dropsBanner, hideBits, hideBitsHeader, hideChatFollow, hidePaidPromotion, hidePaidPromotionLabel, navBar, quietHaptics, deletedMessages, firstMessage, thirdPartyBadges, pronouns, imageInfo, playerHooks, normalLatency, hideButtons, videoStats, reload, landscape, speed, sleepTimer, keepPlace, backClosesPlayer, muteLock, keepLatency, weakNetwork, ignoreCutout, fillScreen, gestures, playlistProxy, supportChannels, adNotice, appName, vodChapters, clipDownload, evenSound, skipMuted, channelMemory, hideLength, liveCaptions, homeTabs, hideHomeSections, hideRecommended, followingOrder, appShortcuts, continueWatching, hideClips, watch, streamRhythm, pipLinks, rnAnswers)
}

/** Rows that turn several switches on at once, shown first on their group's page. */
object Presets {
    val quietWatching = Preset(
        id = "interface.quiet_watching",
        group = Group.INTERFACE,
        title = Text("Quiet watching", "静かな視聴"),
        does = Text(
            "One tap turns on what hides Twitch's pushes: subscription and Turbo offers, Bits around the chat, the banners above " +
                "the chat (hype trains, leaderboards), watch streak pop-ups and celebrations, the column over the video in landscape " +
                "full screen, Stories and stream recaps on Home, and Twitch's own vibrations.",
            "1 回押すと、Twitch の押しつけを隠す機能をまとめてオンにします。サブスクと Turbo の勧め、チャットまわりのビッツ、" +
                "チャットの上の帯（ハイプトレイン・ランキング）、連続視聴記録のポップアップと画面のお祝い、横向きの全画面で映像に重なる列、" +
                "ホームのストーリーと配信のまとめ、Twitch の勝手な振動です。",
        ),
        doesNot = Text(
            "It is not a switch: each of those keeps its own switch, to turn back off one by one, and Undo puts back only what " +
                "the tap changed. It turns nothing off, and what a feature hides only when you tick it stays as you set it. " +
                "A feature this app wasn't patched with, or one this Twitch version left out, stays as it is.",
            "スイッチではありません。それぞれの機能のスイッチはそのまま残り、あとから 1 つずつオフにできます。「元に戻す」は、押して変えたものだけを戻します。" +
                "オフにするものはなく、チェックして隠すものは、ここで入れるもの以外は今の設定のままです。" +
                "パッチで入れていない機能と、この版の Twitch で使えない機能は変えません。",
        ),
        features = listOf(
            Registry.upsells, Registry.hideBits, Registry.hideHighlights, Registry.hideAlerts, Registry.hideButtons,
            Registry.hideHomeSections, Registry.quietHaptics,
        ),
        checks = listOf(
            "chat.hide_alerts.watch_streaks", "chat.hide_alerts.celebrations",
            "playback.hide_buttons.follow", "playback.hide_buttons.bits", "playback.hide_buttons.points", "playback.hide_buttons.combos",
            "interface.hide_home_sections.extras",
            "interface.quiet_haptics.taps", "interface.quiet_haptics.notices",
        ),
    )

    // Each feature here saves data or battery, or keeps Twitch from fetching what the viewer never sees. Left out: audio
    // only on mobile data (a viewer choosing this still expects video there; 480p keeps it at about a third of Source),
    // normal latency (a steadier buffer, no measured saving).
    val saveData = Preset(
        id = "playback.save_data",
        group = Group.PLAYBACK,
        title = Text("Save data and battery", "通信と電池の節約"),
        does = Text(
            "One tap starts videos at 480p on mobile data, plays only the sound while the phone lies face down, keeps " +
                "previews, clips and the next video from playing by themselves, and stops what Twitch fetches in the " +
                "background: new code for its screens, its experiments every 15 minutes, and what it shows on Google's screens.",
            "1 回押すと、モバイル通信のときは 480p で再生を始め、端末を伏せている間は音だけにし、プレビュー・クリップ・次の動画の" +
                "自動の再生を止め、Twitch が裏で取りに行くもの（画面の中身の差し替え、15 分ごとの実験の設定、Google の画面に出すもの）を止めます。",
        ),
        doesNot = Text(
            "It is not a switch: each of those keeps its own switch, to turn back off one by one, and Undo puts back only what " +
                "the tap changed. A quality you already picked for mobile data stays, as does Wi-Fi's. It turns nothing off. " +
                "A feature this app wasn't patched with, or one this Twitch version left out, stays as it is.",
            "スイッチではありません。それぞれの機能のスイッチはそのまま残り、あとから 1 つずつオフにできます。「元に戻す」は、押して変えたものだけを戻します。" +
                "モバイル通信のときの画質を自分で選んでいれば、そのままです。Wi-Fi の画質も変えません。オフにするものはありません。" +
                "パッチで入れていない機能と、この版の Twitch で使えない機能は変えません。",
        ),
        features = listOf(
            Registry.defaultQuality, Registry.audioOnly, Registry.feedAutoplay, Registry.nextVideo,
            Registry.shippedScreens, Registry.experimentRefresh, Registry.engage,
        ),
        checks = listOf("playback.audio_only.face_down"),
        choices = mapOf("playback.default_quality.mobile" to "480p"),
    )

    // What makes a chat livelier to read and join, without covering the video (danmaku) or showing what moderators
    // removed (deleted messages). Three of them ask services outside Twitch, which the description says.
    val enjoyChat = Preset(
        id = "chat.enjoy_chat",
        group = Group.CHAT,
        title = Text("Enjoy chat", "チャットを楽しむ"),
        does = Text(
            "One tap turns on what makes chat livelier: the messages from before you came, BetterTTV, FrankerFaceZ and " +
                "7TV emotes, FrankerFaceZ and Chatterino badges, first messages in a channel lit up, a tap on a badge or emote " +
                "telling what it is, messages that mention you lit up, and replies that show the whole message they answer.",
            "1 回押すと、チャットを楽しくする機能をまとめてオンにします。入る前の発言、BetterTTV・FrankerFaceZ・7TV のエモート、" +
                "FrankerFaceZ と Chatterino のバッジ、そのチャンネルで初めての発言を目立たせる、バッジやエモートを押して何かを見る、" +
                "名前を呼ばれた発言を目立たせる、返信先の発言を全部出す、です。",
        ),
        doesNot = Text(
            "It is not a switch: each of those keeps its own switch, to turn back off one by one, and Undo puts back only what " +
                "the tap changed. The messages before you came, the emotes and the badges come from those services, which then " +
                "learn the channel's name (see Where ViolaTV connects). It turns nothing off and leaves the danmaku as it is.",
            "スイッチではありません。それぞれの機能のスイッチはそのまま残り、あとから 1 つずつオフにできます。「元に戻す」は、押して変えたものだけを戻します。" +
                "入る前の発言・エモート・バッジはそれぞれのサービスから取るので、チャンネルの名前が伝わります（「通信先の一覧」に載っています）。" +
                "オフにするものはなく、弾幕も変えません。",
        ),
        features = listOf(
            Registry.recentMessages, Registry.thirdPartyEmotes, Registry.thirdPartyBadges, Registry.firstMessage,
            Registry.imageInfo, Registry.mentions, Registry.fullReplies,
        ),
    )

    val presets: List<Preset> = listOf(quietWatching, saveData, enjoyChat)

    /** The three ways to start (S7), in the order the settings offer them. */
    val starts: List<Start> = listOf(
        Start(quietWatching, Text("Turns on hiding offers, chat banners, Bits, pop-ups and vibrations",
            "オンにする：勧め・チャットの上の帯・ビッツ・ポップアップ・勝手な振動を隠す")),
        Start(saveData, Text("Turns on 480p on mobile data, sound only face down",
            "オンにする：モバイル通信は 480p、伏せたら音だけ")),
        Start(enjoyChat, Text("Turns on messages from before you came, more emotes and badges",
            "オンにする：入る前の発言、外部のエモートとバッジ")),
    )
}

private val ID = Regex("[a-z]+(\\.[a-z][a-z0-9_]*)+")
private val HOST = Regex("([a-z0-9-]+\\.)+[a-z]{2,}")
private val SECRET_ENDINGS = listOf("_key", "_token", "_secret", "_password")

fun secretListKey(key: String): Boolean =
    key == "ads.playlist_proxy.address" || SECRET_ENDINGS.any { key.endsWith(it) }

/** Problems that make [features] unusable, one sentence each. Empty when the registry is sound. */
fun validate(features: List<Feature>): List<String> {
    val problems = mutableListOf<String>()
    for (group in Group.entries) {
        for ((name, text) in listOf("title" to group.title, "summary" to group.summary)) {
            if (text.en.isBlank() || text.ja.isBlank()) problems += "group ${group.name}: $name is blank in a language"
            else if (text.en.trim() == text.ja.trim()) problems += "group ${group.name}: $name is not translated"
        }
    }
    features.groupBy { it.id }.filter { it.value.size > 1 }.keys.forEach { problems += "$it: id is used more than once" }
    for (feature in features) {
        val id = feature.id
        if (!ID.matches(id)) problems += "$id: id must look like area.name, in lower case"
        val texts = listOf("title" to feature.title, "does" to feature.does, "doesNot" to feature.doesNot) +
            feature.destinations.map { "purpose of ${it.host}" to it.purpose }
        for ((name, text) in texts) {
            if (text.en.isBlank() || text.ja.isBlank()) problems += "$id: $name is blank in a language"
            else if (text.en.trim() == text.ja.trim()) problems += "$id: $name is not translated"
        }
        // Twitch's words may read the same in both languages ("Turbo"), but each language has some.
        val terms = feature.searchTerms
        if (terms != null && (terms.en.isBlank() || terms.ja.isBlank())) problems += "$id: search terms are blank in a language"
        for (destination in feature.destinations) {
            if (!HOST.matches(destination.host)) problems += "$id: ${destination.host} is not a host name"
        }
        feature.destinations.groupBy { it.host }.filter { it.value.size > 1 }.keys
            .forEach { problems += "$id: $it is listed more than once" }
        for (choice in feature.choices) {
            val key = choice.key
            if (!key.startsWith("$id.") || !ID.matches(key)) problems += "$id: choice $key must be the id and one more part"
            if (choice.title.en.isBlank() || choice.title.ja.isBlank()) problems += "$key: title is blank in a language"
            else if (choice.title.en.trim() == choice.title.ja.trim()) problems += "$key: title is not translated"
            if (choice.options.isEmpty()) problems += "$key: there is nothing to choose"
            // An option's label may read the same in both languages ("720p"), but never be blank.
            if (choice.options.any { it.label.en.isBlank() || it.label.ja.isBlank() }) problems += "$key: a label is blank in a language"
            choice.options.groupBy { it.value }.filter { it.value.size > 1 }.keys.forEach { problems += "$key: $it is offered more than once" }
            if (choice.options.none { it.value == choice.default }) problems += "$key: the default ${choice.default} is not offered"
            val steps = choice.options.map { it.value.toIntOrNull() }
            if (choice.slider && (steps.any { it == null } || steps.zipWithNext().any { (a, b) -> a!! >= b!! })) {
                problems += "$key: a slider's values must be whole numbers in ascending order"
            }
            if (choice.slider && steps.size < 2) problems += "$key: a slider needs two values or more to move between"

        }
    }
    features.flatMap { it.choices }.groupBy { it.key }.filter { it.value.size > 1 }.keys
        .forEach { problems += "$it: choice key is used more than once" }
    for (feature in features) {
        for (list in feature.lists) {
            val key = list.key
            if (!key.startsWith("${feature.id}.") || !ID.matches(key)) problems += "${feature.id}: list $key must be the id and one more part"
            if (list.title.en.isBlank() || list.title.ja.isBlank()) problems += "$key: title is blank in a language"
            else if (list.title.en.trim() == list.title.ja.trim()) problems += "$key: title is not translated"
            if (list.hint.en.isBlank() || list.hint.ja.isBlank()) problems += "$key: hint is blank in a language"
            if (secretListKey(key) && !list.secret) problems += "$key: secret or token list must set secret = true"
        }
    }
    for (feature in features) {
        for (choice in feature.choices) {
            val condition = choice.onlyWhen ?: continue
            val other = feature.choices.firstOrNull { it.key == condition.choice && it.key != choice.key }
            if (other == null) problems += "${choice.key}: it shows for ${condition.choice}, which is not another choice of ${feature.id}"
            else if (other.options.none { it.value == condition.value }) problems += "${choice.key}: ${condition.choice} never is ${condition.value}"
        }
        for (list in feature.lists) {
            val condition = list.onlyWhen ?: continue
            val choice = feature.choices.firstOrNull { it.key == condition.choice }
            if (choice == null) problems += "${list.key}: it shows for ${condition.choice}, which is not a choice of ${feature.id}"
            else if (choice.options.none { it.value == condition.value }) problems += "${list.key}: ${condition.choice} never is ${condition.value}"
        }
        if (feature.internal && feature.control == Control.SWITCH) problems += "${feature.id}: an internal feature can't have a switch"
        for (check in feature.checks) {
            val key = check.key
            if (!key.startsWith("${feature.id}.") || !ID.matches(key)) problems += "${feature.id}: check $key must be the id and one more part"
            if (check.title.en.isBlank() || check.title.ja.isBlank()) problems += "$key: title is blank in a language"
            else if (check.title.en.trim() == check.title.ja.trim()) problems += "$key: title is not translated"
        }
    }
    val choiceKeys = features.flatMap { it.choices.map { c -> c.key } }.toSet()
    val listKeys = features.flatMap { it.lists.map { l -> l.key } }
    (listKeys.groupBy { it }.filter { it.value.size > 1 }.keys + listKeys.filter { it in choiceKeys })
        .toSet().forEach { problems += "$it: list key is used more than once" }
    val checkKeys = features.flatMap { it.checks.map { c -> c.key } }
    (checkKeys.groupBy { it }.filter { it.value.size > 1 }.keys + checkKeys.filter { it in choiceKeys || it in listKeys })
        .toSet().forEach { problems += "$it: check key is used more than once" }
    val ids = features.map { it.id }.toSet()
    for (feature in features) {
        feature.parts.groupBy { it.key }.filter { it.value.size > 1 }.keys.forEach { problems += "${feature.id}: part $it is listed more than once" }
        for (part in feature.parts) {
            val key = "${feature.id}.${part.key}"
            if (!ID.matches(key)) problems += "${feature.id}: part ${part.key} must be one more part of the id, in lower case"
            if (key in ids) problems += "$key: a part can't take a feature's id"
            if (part.title.en.isBlank() || part.title.ja.isBlank()) problems += "$key: title is blank in a language"
            else if (part.title.en.trim() == part.title.ja.trim()) problems += "$key: title is not translated"
            for (other in part.alsoFor) {
                if (other !in ids || other == feature.id) problems += "$key: $other is not another feature"
            }
        }
    }
    return problems
}

/** Problems that make [presets] unusable with [features], one sentence each. Empty when they are sound. */
fun validatePresets(presets: List<Preset>, features: List<Feature>): List<String> {
    val problems = mutableListOf<String>()
    val ids = features.map { it.id }.toSet()
    presets.groupBy { it.id }.filter { it.value.size > 1 }.keys.forEach { problems += "$it: preset id is used more than once" }
    for (preset in presets) {
        val id = preset.id
        if (!ID.matches(id)) problems += "$id: id must look like area.name, in lower case"
        if (id in ids) problems += "$id: a preset can't take a feature's id"
        for ((name, text) in listOf("title" to preset.title, "does" to preset.does, "doesNot" to preset.doesNot)) {
            if (text.en.isBlank() || text.ja.isBlank()) problems += "$id: $name is blank in a language"
            else if (text.en.trim() == text.ja.trim()) problems += "$id: $name is not translated"
        }
        if (preset.features.isEmpty()) problems += "$id: it turns nothing on"
        if (features.none { it.group == preset.group && it.control == Control.SWITCH && !it.internal }) {
            problems += "$id: ${preset.group.patchName} has no switches, so its page (and the preset's row) never shows"
        }
        for (feature in preset.features) {
            if (feature !in features) problems += "$id: ${feature.id} is not in the registry"
            if (feature.control != Control.SWITCH || feature.internal) problems += "$id: ${feature.id} has no switch to turn on"
        }
        preset.features.groupBy { it.id }.filter { it.value.size > 1 }.keys.forEach { problems += "$id: $it is turned on more than once" }
        for (key in preset.checks) {
            if (preset.features.none { feature -> feature.checks.any { it.key == key } }) problems += "$id: $key is not a check of its features"
        }
        preset.checks.groupBy { it }.filter { it.value.size > 1 }.keys.forEach { problems += "$id: $it is ticked more than once" }
        for ((key, value) in preset.choices) {
            val choice = preset.features.flatMap { it.choices }.firstOrNull { it.key == key }
            if (choice == null) problems += "$id: $key is not a choice of its features"
            else if (choice.options.none { it.value == value }) problems += "$id: $value is not an option of $key"
            // A choice is set only where it still has its default, so the default would set nothing, and the row
            // would never read as all on (it counts a choice at its default as one a tap still sets).
            else if (value == choice.default) problems += "$id: $value is the default of $key, so it sets nothing"
        }
    }
    return problems
}

/** Problems that make [starts] unusable with [presets], one sentence each. Empty when they are sound. */
fun validateStarts(starts: List<Start>, presets: List<Preset>): List<String> {
    val problems = mutableListOf<String>()
    for (start in starts) {
        val id = start.preset.id
        if (start.preset !in presets) problems += "$id: a start must be one of the presets"
        if (start.line.en.isBlank() || start.line.ja.isBlank()) problems += "$id: its line is blank in a language"
        else if (start.line.en.trim() == start.line.ja.trim()) problems += "$id: its line is not translated"
    }
    starts.groupBy { it.preset.id }.filter { it.value.size > 1 }.keys.forEach { problems += "$it: offered as a start more than once" }
    return problems
}
