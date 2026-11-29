package io.github.sabopura.violatv.registry

/** Every ViolaTV feature, in the order the settings screen lists them within a group. */
object Registry {
    val selfRepair = Feature(
        id = "core.self_repair",
        group = Group.CORE,
        title = Text("Self-repair", "自己修復"),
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
        title = Text("Separate app", "別のアプリとして入れる"),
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
        title = Text("Push notifications", "プッシュ通知"),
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
        title = Text("Row in Twitch's settings", "Twitch の設定の入口"),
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

    val nativePlayer = Feature(
        id = "playback.native_player",
        group = Group.PLAYBACK,
        title = Text("Native player", "Android 版のプレイヤー"),
        does = Text(
            "Opens live channels in Twitch's Android player, where ViolaTV's playback and ad features work, " +
                "instead of the React Native player Twitch moves some accounts to.",
            "ライブを、ViolaTV の再生や広告の機能が効く Twitch の Android 版のプレイヤーで開きます。" +
                "Twitch が一部のアカウントに出す React Native 版のプレイヤーは使いません。",
        ),
        doesNot = Text(
            "Does not change the home feed or videos; the player looks and works as Twitch's own.",
            "ホームのフィードや動画は変えません。プレイヤーの見た目と操作は Twitch のものです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Turning it on works for the next channel; turning it off only after Twitch restarts, since
        // Twitch keeps its theatre choice for the session (on a phone, 2026-11-25).
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val startScreen = Feature(
        id = "fix.start_screen",
        group = Group.CORE,
        title = Text("Start screen wait", "起動画面の待ち時間"),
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
        title = Text("Advertising ID", "広告 ID"),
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
        title = Text("Background audio by default", "裏での音声を既定にする"),
        does = Text(
            "Keeps a stream's audio playing when you leave Twitch, unless you choose otherwise in Twitch's Preferences.",
            "Twitch を離れても配信の音声を流し続けます。Twitch のお好み設定で別の値を選んだ場合は、その値に従います。",
        ),
        doesNot = Text(
            "Does not change a choice you already made in Twitch's Preferences.",
            "Twitch のお好み設定で、すでに選んだ値は変えません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val adServer = Feature(
        id = "ads.ad_server",
        group = Group.ADS,
        title = Text("Block ad requests", "広告の取得を止める"),
        does = Text(
            "Stops the app from fetching ads from Twitch's ad server, such as the banner under the video and the ads in the feeds.",
            "アプリが Twitch の広告サーバーから広告を取るのを止めます。動画の下に出る帯の広告や、フィードの広告などです。",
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
            "When Twitch puts ads into the stream you watch, plays the same stream from a second viewing session that gets no ads, " +
                "at the same quality where Twitch allows it (else up to 360p), and goes back to yours when the ads end.",
            "Twitch が見ている配信の中に広告を入れたとき、広告の入らない2つ目の視聴で同じ配信を流します。" +
                "画質は Twitch が許す限りそのまま（無理なときは 360p まで）で、広告が終わると元の視聴に戻ります。",
        ),
        doesNot = Text(
            "Doesn't change your own viewing session: watch time, channel points and Drops are recorded on it as usual. " +
                "The second session asks Twitch without your account, and only while ads would play.",
            "自分の視聴そのものは変えません。視聴時間・チャンネルポイント・Drops は、いつもどおりそちらに記録されます。" +
                "2つ目の視聴はアカウントなしで Twitch に頼み、広告が流れるはずの間だけ使います。",
        ),
        destinations = listOf(
            Destination("gql.twitch.tv", Text("Twitch's permission to watch the stream as a second session, without your account", "2つ目の視聴の許可（アカウントなし）を Twitch に頼む")),
            Destination("usher.ttvnw.net", Text("The second session's list of the stream's qualities", "2つ目の視聴の画質の一覧")),
            Destination("playlist.ttvnw.net", Text("The second session's list of the stream's next seconds (on a regional host of Twitch's, such as apn11.playlist.ttvnw.net)", "2つ目の視聴の、配信の続きの一覧（apn11.playlist.ttvnw.net のような、Twitch の地域ごとの場所）")),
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
            "Before the app plays a video ad of its own (before a stream starts, or during it), it asks whether you should get one. " +
                "That check now gets Twitch's own answer \"no ad\", so the app plays none and doesn't ask for one.",
            "アプリが自分で動画広告を流す前（配信の始まりや途中）には、広告を出すかどうかを確かめます。" +
                "その確かめに Twitch 自身の「広告なし」の答えを返すので、アプリは広告を取りに行かず、流しもしません。",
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
    )

    val coverStreamAds = Feature(
        id = "ads.cover",
        group = Group.ADS,
        title = Text("Cover ads in the stream", "配信の中の広告を隠す"),
        does = Text(
            "While an ad that is part of the stream plays, turns its sound off and covers the video with black under Twitch's countdown. " +
                "The sound comes back as it was when the stream returns.",
            "配信の中に入っている広告が流れている間、音を消し、Twitch のカウントダウンの下で映像を黒く隠します。" +
                "配信に戻ると、音は元のとおりに戻ります。",
        ),
        doesNot = Text(
            "Doesn't skip the ad: it still plays for its length, and Twitch counts it as watched, as usual.",
            "広告を飛ばしはしません。広告は最後まで流れ、Twitch はいつもどおり見たものとして数えます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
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
            "視聴時間を記録する報告だけは送ります。チャンネルポイント・視聴ストリーク・Drops は、いつもどおり貯まります。",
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
        title = Text("Stop link tracking", "リンクの追跡を止める"),
        does = Text(
            "Puts Branch, the service Twitch uses to learn which link or ad brought you to the app, into its own no-tracking mode, so it stops reporting your device and what you do.",
            "Twitch が「どのリンクや広告からアプリに来たか」を調べるのに使う Branch というサービスを、Branch 自身の「追跡しない」動きに切り替えます。端末の情報や操作を送らなくなります。",
        ),
        doesNot = Text(
            "Links to twitch.tv still open the channel or video they point to.",
            "twitch.tv のリンクは、これまでどおり行き先のチャンネルや動画を開きます。",
        ),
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

    val nextVideo = Feature(
        id = "playback.next_video",
        group = Group.PLAYBACK,
        title = Text("Don't play the next video by itself", "次の動画を自動で再生しない"),
        does = Text(
            "When a video ends, the next recommended video no longer starts on its own when the countdown runs out.",
            "動画が終わったとき、おすすめの次の動画が、数え下げのあとに勝手に始まらないようにします。",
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
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // Twitch asks Google Play when its start screen opens.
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
        title = Text("Danmaku", "弾幕"),
        does = Text(
            "Sends live chat messages, and a video's chat replay as it plays, flying across the player from right to left, " +
                "as on Niconico. Emotes fly as their images once those have loaded.",
            "ライブのチャットのメッセージと、VOD のチャットリプレイのコメント（再生に合わせて）を、ニコニコ動画のように" +
                "プレイヤーの上で右から左へ流します。エモートは、画像を読み込んだあとは画像で流します。",
        ),
        doesNot = Text(
            "Messages that Hide and highlight messages hides don't fly. After a seek, older comments don't fly all at once; " +
                "animated emotes fly still.",
            "「メッセージを隠す・目立たせる」で隠すメッセージは流しません。シークしたときに、前のコメントをまとめて流すことは" +
                "しません。動くエモートは止まった絵で流します。",
        ),
        destinations = listOf(
            Destination("static-cdn.jtvnw.net", Text("The images of Twitch's emotes in the messages that fly", "流すメッセージの中の Twitch のエモートの画像")),
            Destination("cdn.betterttv.net", Text("The images of BetterTTV emotes in the messages that fly", "流すメッセージの中の BetterTTV のエモートの画像")),
            Destination("cdn.frankerfacez.com", Text("The images of FrankerFaceZ emotes in the messages that fly", "流すメッセージの中の FrankerFaceZ のエモートの画像")),
            Destination("cdn.7tv.app", Text("The images of 7TV emotes in the messages that fly", "流すメッセージの中の 7TV のエモートの画像")),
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
                listOf(Option("slow", Text("Slow", "ゆっくり")), Option("normal", Text("Normal", "ふつう")), Option("fast", Text("Fast", "速い"))),
                "normal",
            ),
            Choice(
                "danmaku.chat.size", Text("Text size", "文字の大きさ"),
                listOf(Option("small", Text("Small", "小")), Option("normal", Text("Standard", "標準")), Option("large", Text("Large", "大"))),
                "normal",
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
        ),
    )

    val danmakuButton = Feature(
        id = "danmaku.button",
        group = Group.DANMAKU,
        title = Text("Danmaku button in the player", "プレイヤーの弾幕ボタン"),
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

    val thirdPartyEmotes = Feature(
        id = "emotes.third_party",
        group = Group.EMOTES,
        title = Text("BetterTTV, FrankerFaceZ and 7TV emotes", "BetterTTV・FrankerFaceZ・7TV のエモート"),
        does = Text(
            "Shows the emotes of BetterTTV, FrankerFaceZ and 7TV in live chat and in a video's chat replay, theirs for " +
                "everyone and the channel's, as images where a message types their names, your own messages too. Twitch's emote picker " +
                "lists them after its channel emotes, and suggests them as you type; long-press one in the picker to add it to your " +
                "favorites, shown first among them, or to take it out.",
            "ライブのチャットと VOD のチャットリプレイで、BetterTTV・FrankerFaceZ・7TV のエモート（全体のものとチャンネルのもの）を、自分の発言も含めて、" +
                "名前の所に画像で出します。Twitch のエモートの一覧（チャンネルのエモートの後）と、入力中の候補にも出ます。" +
                "一覧で長押しすると、お気に入り（その中で最初に出ます）に入れたり外したりできます。",
        ),
        doesNot = Text(
            "Twitch's Frequently Used set doesn't keep them.",
            "Twitch の「頻繁に使用」には入りません。",
        ),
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
            "The screens of Twitch's newer design (React Native), such as its home feed, keep the short form.",
            "Twitch の新しいデザイン（React Native）の画面、たとえばそのホームでは、省略した形のままです。",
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
        title = Text("Skip the mature content warning", "成人向けの確認を飛ばす"),
        does = Text(
            "Opens streams marked for mature audiences without the warning first, and hides the content classification label on them.",
            "成人向けと示された配信を、先に出る確認の画面なしで開きます。配信に付く内容の分類のラベルも隠します。",
        ),
        doesNot = Text(
            "The React Native player still shows the warning.",
            "React Native 版のプレイヤーでは、確認の画面が出ます。",
        ),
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
            "The React Native player still follows raids.",
            "React Native 版のプレイヤーでは、これまでどおりレイド先へ移ります。",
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
        title = Text("Black background", "真っ黒の背景"),
        does = Text(
            "In dark mode, turns the app's dark grey backgrounds pure black, which saves power on OLED screens.",
            "ダークモードで、アプリの濃い灰色の背景を真っ黒にします。有機 EL の画面では電池の持ちが良くなります。",
        ),
        doesNot = Text(
            "Some parts drawn by Twitch's newer screens keep their grey, and light mode is unchanged.",
            "Twitch の新しい画面で描かれる一部は灰色のままです。ライトモードは変わりません。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val startTab = Feature(
        id = "interface.start_tab",
        group = Group.INTERFACE,
        title = Text("Open on another tab", "起動したときのタブ"),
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
        title = Text("Time of every message", "すべての発言に時刻"),
        does = Text(
            "Shows the time in front of the chat messages that arrive while you watch, which Twitch shows without one (it shows them only for the chat's history).",
            "見ている間に届いたチャットの発言の前に、時刻を出します。Twitch は、さかのぼって読み込んだ発言にしか時刻を出しません。",
        ),
        doesNot = Text(
            "The time is when the message reached you, in Twitch's 24-hour format; video chat replay keeps its own times.",
            "時刻は発言が届いた時刻で、形は Twitch と同じ 24 時間です。VOD のチャットリプレイは、もともとの時刻のままです。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    val hideBadges = Feature(
        id = "chat.hide_badges",
        group = Group.CHAT,
        title = Text("Hide badges", "バッジを隠す"),
        does = Text(
            "Leaves the badges out in front of names in chat and in video chat replay, for a quieter chat.",
            "チャットと VOD のチャットリプレイで、名前の前のバッジを出しません。チャットがすっきりします。",
        ),
        doesNot = Text(
            "Names keep their colours.",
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
        title = Text("Emotes as text", "エモートを文字で出す"),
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
        title = Text("Hide hype trains and leaderboards", "ハイプトレインやランキングを隠す"),
        does = Text(
            "Hides the hype train, gift sub, promotion and spender highlights above the chat, the channel's leaderboards, and the extensions' icons.",
            "チャットの上に出るハイプトレイン・サブスクギフト・キャンペーン・応援の表示と、チャンネルのランキング、拡張機能のアイコンを隠します。",
        ),
        doesNot = Text(
            "Polls, predictions, goals, raids and Drops still show.",
            "投票・予想・目標・レイド・Drops は出ます。",
        ),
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
        title = Text("Hide Bits", "Bits を隠す"),
        does = Text(
            "Hides the Bits button and picker by the chat, the Bits spending trays, and the buttons to buy Bits.",
            "チャットの横の Bits のボタンと選ぶ画面、Bits を使う欄、Bits を買うボタンを隠します。",
        ),
        doesNot = Text(
            "The screens of Twitch's newer design (React Native) may still show Bits.",
            "Twitch の新しいデザイン（React Native）の画面では、Bits が出ることがあります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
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

    val deletedMessages = Feature(
        id = "chat.deleted_messages",
        group = Group.CHAT,
        title = Text("Keep deleted messages", "消された発言を残す"),
        does = Text(
            "When a moderator deletes a message you already see, keeps it struck through and dimmed instead of a deletion notice; a clear of the whole chat does not empty it.",
            "モデレーターが表示済みの発言を消しても、「メッセージが削除されました」ではなく、取り消し線と薄い色で残します。チャット全体の消去でも空になりません。",
        ),
        doesNot = Text(
            "A message deleted before it showed still reads as deleted.",
            "表示される前に消された発言は、削除の表示のままです。",
        ),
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
            "ライブのチャットで効きます。VOD のチャットリプレイには、その印がありません。",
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
        title = Text("Third-party badges", "外部のバッジ"),
        does = Text(
            "Shows the badges FrankerFaceZ and Chatterino give their users next to Twitch's own, in live chat and video chat replay.",
            "FrankerFaceZ と Chatterino が利用者に付けたバッジを、Twitch のバッジの横に出します。ライブのチャットと VOD のチャットリプレイで効きます。",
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
        title = Text("Pronouns", "代名詞"),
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
        title = Text("The player's shared hooks", "プレイヤーの共通の差し込み口"),
        does = Text(
            "Gives the player features one place each in Twitch's player (its load, its controls), so several can work together.",
            "プレイヤーの機能が、Twitch のプレイヤーの同じ場所（読み込み・操作の表示）を一緒に使えるようにします。",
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
        title = Text("Normal latency", "低遅延を切る"),
        does = Text(
            "Plays live streams with normal latency instead of Twitch's low latency, which keeps a larger buffer and stalls less on a weak connection.",
            "ライブを、Twitch の低遅延ではなく通常の遅延で再生します。たくさん先読みするので、回線が弱いときに止まりにくくなります。",
        ),
        doesNot = Text(
            "The delay behind the broadcaster grows by a few seconds; it applies from the next stream you open.",
            "配信者との時間差が数秒ほど大きくなります。次に開いた配信から効きます。",
        ),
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
            "Hides the buttons you tick on the player: Clip, Cast and Share, each on its own.",
            "プレイヤーのボタンのうち、チェックしたものを隠します。クリップ・キャスト・共有を 1 つずつ選べます。",
        ),
        doesNot = Text(
            "The same actions stay in the player's menu where Twitch has them there.",
            "Twitch がプレイヤーのメニューにも置いている操作は、そちらからできます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("playback.hide_buttons.clip", Text("Clip", "クリップ"), true),
            Check("playback.hide_buttons.cast", Text("Cast", "キャスト"), true),
            Check("playback.hide_buttons.share", Text("Share", "共有"), false),
        ),
    )

    val videoStats = Feature(
        id = "playback.video_stats",
        group = Group.PLAYBACK,
        title = Text("Video stats", "再生の統計"),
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
            "A long press on a live video, or the row in the player's settings, reloads the stream the way Twitch's Retry does; a live stream that buffers for 12 seconds is reloaded by itself, at most every 30 seconds.",
            "ライブの動画を長押しするか、プレイヤーの設定の行を押すと、Twitch の「再試行」と同じように配信を読み込み直します。12 秒止まったままのライブは自動で読み込み直します（30 秒に 1 回まで）。",
        ),
        doesNot = Text(
            "Videos are left alone, since a reload starts them over; a long press on a video still plays it at 2x while held.",
            "動画は読み込み直すと最初からになるので対象外です。動画の長押し（押している間だけ 2 倍速）はこれまでどおりです。",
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
        title = Text("Open streams in landscape", "開いたら横向きにする"),
        does = Text(
            "Turns the screen to landscape when a stream or video opens, however the phone is held, and back when you leave it.",
            "配信や動画を開くと、スマホの持ち方にかかわらず画面を横向きにし、閉じると元に戻します。",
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
        title = Text("Playback speed", "再生速度"),
        does = Text(
            "Adds a speed row (0.5x to 2x) to the player's settings, for live streams too. A live stream faster than 1x goes back to 1x once it catches up with the broadcaster.",
            "プレイヤーの設定に再生速度（0.5〜2 倍）の行を足します。ライブでも使えます。ライブを 1 倍より速くしたときは、配信者に追いついたところで等速に戻します。",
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
        title = Text("Sleep timer", "スリープタイマー"),
        does = Text(
            "Adds a sleep timer row to the player's settings: after the chosen time (15 minutes to 2 hours) the player pauses, background audio too.",
            "プレイヤーの設定にスリープタイマーの行を足します。選んだ時間（15 分〜2 時間）がたつと、バックグラウンド再生も含めて再生を止めます。",
        ),
        doesNot = Text(
            "The timer lasts while the app runs; closing the app turns it off.",
            "タイマーはアプリが動いている間だけ有効で、アプリを閉じると切れます。",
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
        title = Text("Mute and screen lock in the player", "プレイヤーの消音と画面のロック"),
        does = Text(
            "Adds Mute and Lock the screen to the player's settings. While locked, touches and the back key do nothing until you hold the lock's button; closing the player unlocks too.",
            "プレイヤーの設定に「消音する」と「画面をロックする」を足します。ロック中は画面に触れても戻るを押しても反応せず、ロックのボタンを長押しすると解除します。プレイヤーを閉じても解除されます。",
        ),
        doesNot = Text(
            "The mute ends when the player plays something else (a raid, another channel); Twitch's volume button doesn't show it.",
            "消音は、プレイヤーが別のもの（レイド先や別のチャンネル）を再生すると解除されます。Twitch の音量のボタンには消音の状態は出ません。",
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
        title = Text("Keep the stream delay", "遅延を保つ"),
        does = Text(
            "Keeps a live stream's delay behind the broadcaster near the chosen value by playing a little faster (1.1x) or slower (0.9x) instead of jumping.",
            "ライブの配信者からの遅れを、少し速く（1.1 倍）または遅く（0.9 倍）再生して、選んだ秒数の近くに保ちます。飛ばして追いつくことはしません。",
        ),
        doesNot = Text(
            "A speed you chose yourself is left alone. Twitch's low latency also moves the delay; for 6 seconds or more, use this with Normal latency.",
            "自分で選んだ再生速度のときは何もしません。Twitch の低遅延も遅れを動かすので、6 秒以上にするときは「低遅延を切る」と一緒に使ってください。",
        ),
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
        title = Text("Seek steps and swipes", "早送りの秒数とスワイプ"),
        does = Text(
            "Rewind and fast forward in videos (the buttons, double taps and the media notification) jump by the seconds chosen here. In landscape, dragging up or down on the left of a stream sets the brightness, on the right the volume.",
            "動画の巻き戻しと早送り（ボタン、ダブルタップ、通知）で飛ぶ秒数を、ここで選んだ秒数にします。横向きの配信で、左側を上下にドラッグすると明るさ、右側だと音量が変わります。",
        ),
        doesNot = Text(
            "The rewind and fast forward icons still show Twitch's 10 and 30. Videos shown upright (vertical videos) keep Twitch's steps.",
            "巻き戻しと早送りのアイコンの数字は、Twitch の 10 と 30 のままです。縦型の動画は Twitch の秒数のままです。",
        ),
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
    )

    val playlistProxy = Feature(
        id = "ads.playlist_proxy",
        group = Group.ADS,
        title = Text("Fetch playlists through a proxy", "プレイリストをプロキシ経由で取る"),
        does = Text(
            "Live streams' playlists come from the proxy you pick (PerfProd or Luminous), or from your own https address, in the Android and React Native players. " +
                "In your own address, {channel} passes only the channel's name to the proxy, {url} Twitch's whole address.",
            "ライブのプレイリストを、選んだプロキシ（PerfProd か Luminous）か、自分で入れた https のアドレスから取ります。Android のプレイヤーでも React Native のプレイヤーでも効きます。" +
                "自分のアドレスに {channel} を入れるとチャンネル名だけを、{url} を入れると Twitch のアドレス全体をプロキシに渡します。",
        ),
        doesNot = Text(
            "For experienced users: the proxy sees which channels you watch and your IP address, and with {url} your playback token. " +
                "A proxy that can't be reached or answers with an error is skipped for 5 minutes and the stream plays from Twitch. Videos and clips don't use it.",
            "上級者向けです。プロキシには見ているチャンネルと IP アドレスが伝わり、{url} のときは再生のトークンも渡ります。" +
                "つながらないプロキシや、エラーを返すプロキシは 5 分間使わず、Twitch から再生します。動画とクリップには使いません。",
        ),
        destinations = listOf(
            Destination("lb-as.cdn-perfprod.com", Text("PerfProd Asia, when picked: live playlists", "選んだときの PerfProd（アジア）：ライブのプレイリスト")),
            Destination("lb-eu.cdn-perfprod.com", Text("PerfProd Europe, when picked: live playlists", "選んだときの PerfProd（ヨーロッパ）：ライブのプレイリスト")),
            Destination("lb-na.cdn-perfprod.com", Text("PerfProd North America, when picked: live playlists", "選んだときの PerfProd（北米）：ライブのプレイリスト")),
            Destination("as.luminous.dev", Text("Luminous Asia, when picked: live playlists", "選んだときの Luminous（アジア）：ライブのプレイリスト")),
            Destination("eu.luminous.dev", Text("Luminous Europe, when picked: live playlists", "選んだときの Luminous（ヨーロッパ）：ライブのプレイリスト")),
        ),
        control = Control.SWITCH,
        defaultOn = false,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
        choices = listOf(
            Choice(
                "ads.playlist_proxy.server", Text("Proxy", "プロキシ"),
                listOf(
                    Option("perfprod_asia", Text("PerfProd Asia", "PerfProd（アジア）")),
                    Option("perfprod_europe", Text("PerfProd Europe", "PerfProd（ヨーロッパ）")),
                    Option("perfprod_north_america", Text("PerfProd North America", "PerfProd（北米）")),
                    Option("luminous_asia", Text("Luminous Asia", "Luminous（アジア）")),
                    Option("luminous_europe", Text("Luminous Europe", "Luminous（ヨーロッパ）")),
                    Option("custom", Text("Custom URL…", "カスタム URL…")),
                ),
                "perfprod_asia",
            ),
        ),
        lists = listOf(
            WordList(
                "ads.playlist_proxy.address", Text("Custom URL", "カスタム URL"),
                Text("https://… with {channel} or {url}", "https://…（{channel} か {url} を入れる）"),
                onlyWhen = When("ads.playlist_proxy.server", "custom"),
            ),
        ),
    )

    val appName = Feature(
        id = "install.app_name",
        group = Group.APP_NAME,
        title = Text("App name and icon", "アプリの名前とアイコン"),
        does = Text(
            "Names the app as you choose (ViolaTV by default) and gives it ViolaTV's icon, with a themed version.",
            "アプリの名前を好きな名前（既定は ViolaTV）にし、アイコンを ViolaTV のもの（テーマのアイコンにも対応）にします。",
        ),
        doesNot = Text(
            "Changes only what the launcher, the launch screen and Android's settings show; inside the app Twitch's name stays. With the official app installed too, use Separate app as well.",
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
        title = Text("Video chapters", "動画のチャプター"),
        does = Text(
            "Adds a Chapters row to the player's settings of a video: the games and categories the broadcaster played, with their start times. A tap on one jumps there.",
            "動画のプレイヤーの設定に「チャプター」の行を足します。配信者が遊んだゲームやカテゴリーを始まりの時間つきで並べ、押すとそこへ飛びます。",
        ),
        doesNot = Text(
            "Only in Twitch's Android player, not in its newer React Native one. A video with one category all the way through has no chapters.",
            "Twitch の Android 版のプレイヤーだけで使えます。新しい React Native 版のプレイヤーでは出ません。最初から最後まで同じカテゴリーの動画には、チャプターがありません。",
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
        title = Text("Save clips", "クリップを保存"),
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

    val homeTabs = Feature(
        id = "core.home_tabs",
        group = Group.CORE,
        title = Text("Home's shared hooks", "ホームの共通の差し込み口"),
        does = Text(
            "Gives the features that take tabs off Home one place in Twitch's list of Home's tabs, so they can work together.",
            "ホームのタブを外す機能が、Twitch のホームのタブの一覧を一緒に使えるようにします。",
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
        title = Text("React Native's shared hooks", "React Native の共通の差し込み口"),
        does = Text(
            "Gives the features that change what Twitch tells its React Native screens (the signed-in Home and its player) one place where Twitch's answers arrive, so they can work together.",
            "Twitch が React Native の画面（ログインしたホームとそのプレイヤー）に返す答えを変える機能が、答えの届く場所を一緒に使えるようにします。",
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
            "ホームのうち、チェックした部分を隠します。1 つずつ選べます。「続きから見る」とオフラインのチャンネル、ストーリーと配信のまとめ、" +
                "おすすめのライブとライブのタブです（3 つとも隠すと、フォロー中のライブだけが残ります）。",
        ),
        doesNot = Text(
            "On the home of Twitch's newer design (React Native), which signed-in phones get, only Continue Watching and offline channels go.",
            "ログインしたスマホに出る Twitch の新しいデザイン（React Native）のホームでは、「続きから見る」とオフラインのチャンネルだけが消えます。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        // Home reads what it shows (its tabs, the Stories row, its sections) when it is made.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
        checks = listOf(
            Check("interface.hide_home_sections.watched", Text("Continue Watching, offline channels", "続きから見る・オフラインのチャンネル"), true),
            Check("interface.hide_home_sections.extras", Text("Stories and stream recaps", "ストーリーと配信のまとめ"), false),
            Check("interface.hide_home_sections.recommended", Text("Recommended live channels and the Live tab", "おすすめのライブとライブのタブ"), false),
        ),
    )

    val hideClips = Feature(
        id = "interface.hide_clips",
        group = Group.INTERFACE,
        title = Text("Hide Clips", "クリップを隠す"),
        does = Text(
            "Hides the Clips tab of Home and the Clips tab of a channel's page.",
            "ホームのクリップのタブと、チャンネルのページのクリップのタブを隠します。",
        ),
        doesNot = Text(
            "Clip links still open, and a channel page opened for a clip keeps its tab. The home and channel pages of Twitch's newer design (React Native) keep theirs.",
            "クリップのリンクはこれまでどおり開きます。クリップを見るために開いたチャンネルのページでは、タブを残します。" +
                "Twitch の新しいデザイン（React Native）のホームとチャンネルのページでは、タブは残ります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = false,
        // Home and a channel's page take their tabs when they are made.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val pipLinks = Feature(
        id = "fix.pip_links",
        group = Group.CORE,
        title = Text("Links during picture in picture", "ピクチャーインピクチャー中のリンク"),
        does = Text(
            "Fixes links opened while a video plays in picture in picture: the channel opens and the video goes to the mini player, instead of the old video coming back full screen.",
            "動画をピクチャーインピクチャーで再生中に開いたリンクを直します。前の動画が全画面に戻ってしまわず、ミニプレイヤーになってリンク先のチャンネルが開きます。",
        ),
        doesNot = Text(
            "Only Twitch's Android player; the newer React Native player has its own picture in picture.",
            "Twitch の Android 版のプレイヤーだけです。新しい React Native 版のプレイヤーには別のピクチャーインピクチャーがあります。",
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
        title = Text("Default video quality", "既定の画質"),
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
            "ライブ配信が配信者からどれだけ遅れて再生されているかを、プレイヤーの視聴者数のあとに 1 秒ごとに表示します。",
        ),
        doesNot = Text(
            "Doesn't change the delay; videos and clips show nothing.",
            "遅延そのものは変えません。VOD とクリップでは表示しません。",
        ),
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
            "Hides Subscribe and Gift a Sub beside Follow, above the chat and in the stream's info; the Turbo offer that opens when the app starts; Try Ad-Free on Home's Following tab and Turbo's offer in its player; and \"Ad-free viewing\" on the Turbo row of Settings.",
            "チャットの上と配信の情報で、フォローの横のサブスクライブとサブスクを贈るを隠します。起動したときに開く Turbo の案内、ホームのフォロー中とそのプレイヤーに出る「広告なしで試してみる」などの Turbo の勧め、設定の Twitch Turbo の「広告なし視聴」も隠します。",
        ),
        doesNot = Text(
            "Your own subscriptions still show, and the Turbo row of Settings stays.",
            "サブスク中の表示はそのまま出ます。設定の Twitch Turbo の項目は残ります。",
        ),
        destinations = listOf(),
        control = Control.SWITCH,
        defaultOn = true,
        // A stream already open keeps the buttons it was given.
        restart = Restart.APP,
        onMismatch = Mismatch.SKIP,
    )

    val webPageErrors = Feature(
        id = "fix.web_page_errors",
        group = Group.CORE,
        title = Text("Keep web pages open", "Web のページを閉じない"),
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
        title = Text("Chat text and rows", "チャットの文字と行"),
        does = Text(
            "Sets the size of chat text and the space between messages and between their lines, and can tint every other message so rows are easier to follow.",
            "チャットの文字の大きさと、メッセージの間と行の間隔を変えます。1 行おきに薄く色を付けて、行を追いやすくもできます。",
        ),
        doesNot = Text(
            "Emotes and badges keep their size, and messages Twitch highlights keep their color.",
            "スタンプとバッジの大きさは変わりません。Twitch が色を付けるメッセージは、その色のままです。",
        ),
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

    val chatFilters = Feature(
        id = "chat.filters",
        group = Group.CHAT,
        title = Text("Hide and highlight messages", "メッセージを隠す・目立たせる"),
        does = Text(
            "Hides chat messages, live and in a video's chat replay, that contain words you list or come from people you " +
                "list, and tints messages that contain your highlight words or come from people you highlight.",
            "リストの言葉を含むメッセージや、リストの人のメッセージを、ライブのチャットと VOD のチャットリプレイに出しません。" +
                "目立たせる言葉を含むメッセージや、目立たせる人のメッセージには色を付けます。",
        ),
        doesNot = Text(
            "Changes only what this device shows; the lists start empty, and letter case doesn't matter.",
            "この端末の表示だけを変えます。リストは最初は空です。大文字と小文字は区別しません。",
        ),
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

    val features: List<Feature> = listOf(selfRepair, separateApp, pushNotifications, settingsScreen, settingsRow, nativePlayer, startScreen,
        adId, recentSearches, cleanLinks, backgroundAudio, adServer, usageReports, linkTracking, crashReports, nextVideo, updatePrompts, channelPoints, defaultQuality, latency, upsells, webPageErrors, signedOut, chatLook, chatFilters, drops, danmaku, danmakuButton, thirdPartyEmotes, stitchedAds, clientVideoAds, coverStreamAds, exactCounts, matureWarning, raids, amoled, startTab, timestamps, hideBadges, emotesAsText, hideHighlights, cookieNotice, dropsBanner, hideBits, navBar, deletedMessages, firstMessage, thirdPartyBadges, pronouns, imageInfo, playerHooks, normalLatency, hideButtons, videoStats, reload, landscape, speed, sleepTimer, muteLock, keepLatency, fillScreen, gestures, playlistProxy, appName, vodChapters, clipDownload, homeTabs, hideHomeSections, hideClips, pipLinks, rnAnswers)
}

private val ID = Regex("[a-z]+(\\.[a-z][a-z0-9_]*)+")
private val HOST = Regex("([a-z0-9-]+\\.)+[a-z]{2,}")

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
        }
    }
    for (feature in features) {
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
    return problems
}
