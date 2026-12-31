package io.github.sabopura.violatv.registry

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class RegistryTest {
    private fun feature(id: String, vararg destinations: Destination, title: Text = Text("Title", "題")) = Feature(
        id = id,
        group = Group.ADS,
        title = title,
        does = Text("Does", "する"),
        doesNot = Text("Does not", "しない"),
        destinations = destinations.toList(),
        control = Control.SWITCH,
        defaultOn = true,
        restart = Restart.NONE,
        onMismatch = Mismatch.SKIP,
    )

    @Test
    fun `the shipped registry is sound`() {
        assertEquals(emptyList(), validate(Registry.features))
    }

    @Test
    fun `local speech and external translation are explained separately`() {
        val captions = Registry.liveCaptions
        val downloads = captions.destinations.associate { it.host to it.purpose }
        assertContains(downloads.getValue("huggingface.co").en, "automatically")
        assertContains(downloads.getValue("huggingface.co").ja, "自動")
        assertContains(downloads.getValue("us.aws.cdn.hf.co").en, "voice activity")
        assertContains(downloads.getValue("us.aws.cdn.hf.co").ja, "音声区間検出")
        assertContains(captions.doesNot.en, "caption text even with on-device speech recognition")
        assertContains(captions.doesNot.ja, "端末内で認識した字幕の文も送信")
    }

    @Test
    fun `only available player controls are advertised`() {
        for (feature in Registry.features) {
            assertFalse(feature.doesNot.en.contains("Keep beside"))
            assertFalse(feature.doesNot.ja.contains("横に残す"))
        }
        assertContains(Registry.channelMemory.does.en, "reset volume and speed")
        assertContains(Registry.channelMemory.does.ja, "記憶の対象から外す")
        assertContains(Registry.liveCaptions.does.en, "clear recent captions")
        assertContains(Registry.liveCaptions.does.ja, "字幕履歴の表示・コピー・消去")
    }

    @Test
    fun `a sound feature has no problems`() {
        val usher = Destination("usher.ttvnw.net", Text("Playlists", "再生リスト"))
        assertEquals(emptyList(), validate(listOf(feature("ads.stitched", usher))))
    }

    @Test
    fun `the extension sees every destination with its feature and purpose`() {
        val usher = Destination("usher.ttvnw.net", Text("Playlists", "再生リスト"))
        val java = featuresJava(listOf(feature("ads.z"), feature("ads.a", usher)))
        assertContains(java, "public static final int[] DESTINATION_FEATURE = {\n        1,\n    };")
        assertContains(java, "public static final String[] DESTINATION_HOST = {\n        \"usher.ttvnw.net\",\n    };")
        assertContains(java, "public static final String[] DESTINATION_PURPOSE_JA = {\n        \"再生リスト\",\n    };")
    }

    @Test
    fun `internal plumbing has no switch and the extension knows which it is`() {
        assertEquals(listOf("ads.a: an internal feature can't have a switch"), validate(listOf(feature("ads.a").copy(internal = true))))
        assertEquals(emptyList(), validate(listOf(feature("ads.a").copy(internal = true, control = Control.PATCH))))
        assertContains(featuresJava(listOf(feature("ads.z"), feature("ads.a").copy(internal = true, control = Control.PATCH))),
            "public static final boolean[] INTERNAL = {\n        false,\n        true,\n    };")
    }

    @Test
    fun `ids are unique and shaped area dot name`() {
        assertEquals(
            listOf("ads.a: id is used more than once", "Ads: id must look like area.name, in lower case"),
            validate(listOf(feature("ads.a"), feature("ads.a"), feature("Ads"))),
        )
    }

    @Test
    fun `every text is written in both languages`() {
        assertEquals(
            listOf("ads.a: title is blank in a language", "ads.b: title is not translated"),
            validate(listOf(feature("ads.a", title = Text("Title", " ")), feature("ads.b", title = Text("Ads", "Ads")))),
        )
    }

    @Test
    fun `search terms are written in both languages, and may read the same in both`() {
        assertEquals(emptyList(), validate(listOf(feature("ads.a").copy(searchTerms = Text("Turbo", "Turbo")))))
        assertEquals(
            listOf("ads.a: search terms are blank in a language"),
            validate(listOf(feature("ads.a").copy(searchTerms = Text("Bits", " ")))),
        )
        assertContains(featuresJava(listOf(feature("ads.z"), feature("ads.a").copy(searchTerms = Text("Get Bits", "ビッツの購入")))),
            "public static final String[] SEARCH_JA = {\n        \"\",\n        \"ビッツの購入\",\n    };")
    }

    /**
     * The features the settings' search finds for [typed], looking where SettingsActivity.searchable looks: the title,
     * description and checks in the shown language, and the search terms in both.
     */
    private fun searched(typed: String, japanese: Boolean) = Registry.features.filter { feature ->
        val shown = listOf(feature.title, feature.does, feature.doesNot) + feature.checks.map { it.title }
        val words = shown.map { if (japanese) it.ja else it.en } + listOfNotNull(feature.searchTerms?.en, feature.searchTerms?.ja)
        typed.lowercase() in words.joinToString(" ").lowercase()
    }.map { it.id }

    @Test
    fun `the words on Twitch's screens find the feature that changes them`() {
        for ((typed, japanese, id) in listOf(
            Triple("サブスクを贈", true, "chat.hide_highlights"),
            Triple("ナンバー1", true, "chat.hide_highlights"),
            Triple("Gift a Sub now", false, "chat.hide_highlights"),
            Triple("ピン留め", true, "chat.hide_highlights"),
            Triple("ビッツの購入", true, "interface.hide_bits"),
            Triple("ビッツ", true, "interface.hide_bits"),
            Triple("広告なしで試してみる", true, "interface.upsells"),
            Triple("視聴を続ける", true, "interface.continue_watching"),
            Triple("NG ワード", true, "chat.filters"),
            // A renamed feature is still found by the title it had.
            Triple("Native player", false, "playback.native_player"),
            Triple("ハイプトレインやランキングを隠す", true, "chat.hide_highlights"),
        )) assertContains(searched(typed, japanese), id, "searching $typed")
    }

    @Test
    fun `the shipped wording is sound`() {
        assertEquals(emptyList(), validateWording(Registry.features, Presets.presets, Presets.starts))
    }

    private fun titled(id: String, en: String, ja: String) = feature(id, title = Text(en, ja))

    @Test
    fun `a title says first what turning it on does, in both languages`() {
        assertEquals(
            emptyList(),
            validateWording(listOf(
                titled("ads.a", "Hide Bits around the chat", "チャットまわりのビッツを隠す"),
                titled("ads.b", "Clear Stage: put player tools by the message box", "Clear Stage：入力欄の横にプレイヤーの操作を置く"),
                titled("ads.c", "Keep beside (two streams at once)", "横に残す（2 つの配信を同時に見る）"),
                titled("ads.d", "Don't wait long at the start screen", "起動画面で長く待たない"),
                // Plumbing never shows as a switch, so its title names it.
                titled("ads.e", "Base for player features", "プレイヤーの機能の土台").copy(internal = true, control = Control.PATCH),
            )),
        )
        assertEquals(
            listOf(
                "ads.a: the title doesn't say first what it does (\"Danmaku\" / 「弾幕を流す」)",
                "ads.b: the title doesn't say first what it does (\"Show the time\" / 「すべての発言に時刻」)",
                "ads.c: the title doesn't say first what it does (\"Stream Tint\" / 「Stream Tint（配信の色）」)",
            ),
            validateWording(listOf(
                titled("ads.a", "Danmaku", "弾幕を流す"),
                titled("ads.b", "Show the time", "すべての発言に時刻"),
                titled("ads.c", "Stream Tint", "Stream Tint（配信の色）"),
            )),
        )
    }

    @Test
    fun `texts use the one name each thing goes by, and quotes keep the names they quote`() {
        val inner = titled("ads.a", "Hide Bits", "ビッツを隠す").copy(
            does = Text("Works in the React Native player and VODs.", "VOD のコメントの Bits を隠す"),
            doesNot = Text("Twitch's \"React Native\" stays.", "「メッセージは削除されました」と「アニメーションスタンプ」はそのまま"),
            checks = listOf(Check("ads.a.colour", Text("Its colour", "スマホの色"), true)),
        )
        assertEquals(
            listOf(
                "ads.a: does uses \"React Native\" (write ${Wording.en.getValue("React Native")})",
                "ads.a: does uses \"native\" (write ${Wording.en.getValue("native")})",
                "ads.a: does uses \"VOD\" (write ${Wording.en.getValue("VOD")})",
                "ads.a: does uses \"VOD\" (write 動画)",
                "ads.a: does uses \"コメント\" (write 発言)",
                "ads.a: does uses \"Bits\" (write ビッツ（Twitch の言葉）)",
                "ads.a.colour: title uses \"colour\" (write color)",
                "ads.a.colour: title uses \"スマホ\" (write 端末)",
            ),
            validateWording(listOf(inner)),
        )
        // A word inside another isn't the word ("alternative" isn't "native"), and nested 「」 quote too.
        assertEquals(emptyList(), validateWording(listOf(titled("ads.b", "Show an alternative", "「「VOD」を見る」を出す"))))
        assertEquals(
            listOf("chat.q: its line uses \"スタンプ\" (write エモート)"),
            validateWording(listOf(), starts = listOf(Start(preset("chat.q", feature("ads.a")), Text("Emotes", "スタンプ")))),
        )
    }

    @Test
    fun `destinations are host names listed once`() {
        val purpose = Text("Playlists", "再生リスト")
        assertEquals(
            listOf("ads.a: https://x.tv is not a host name", "ads.b: x.tv is listed more than once"),
            validate(listOf(
                feature("ads.a", Destination("https://x.tv", purpose)),
                feature("ads.b", Destination("x.tv", purpose), Destination("x.tv", purpose)),
            )),
        )
    }

    @Test
    fun `the extension sees each feature's index, key, switch and texts`() {
        val danmaku = feature("chat.danmaku").copy(
            group = Group.DANMAKU, control = Control.PATCH, defaultOn = false, restart = Restart.APP,
            title = Text("Say \"hi\"", "弾幕"),
        )
        val java = featuresJava(listOf(feature("ads.stitched"), danmaku))
        for (line in listOf(
            "public static final int COUNT = 2;",
            "public static final int ADS_STITCHED = 0;",
            "public static final int CHAT_DANMAKU = 1;",
            "public static final String[] KEYS = {\n        \"ads.stitched\",\n        \"chat.danmaku\",\n    };",
            "public static final int[] GROUP = {\n        ${Group.ADS.ordinal},\n        ${Group.DANMAKU.ordinal},\n    };",
            "public static final boolean[] SWITCH = {\n        true,\n        false,\n    };",
            "public static final boolean[] NEEDS_RESTART = {\n        false,\n        true,\n    };",
            "public static final String[] DOES_NOT_EN = {\n        \"Does not\",\n        \"Does not\",\n    };",
            "public static final String[] DOES_NOT_JA = {\n        \"しない\",\n        \"しない\",\n    };",
            "\"Say \\\"hi\\\"\",",
            "public static final int GROUP_CORE = ${Group.CORE.ordinal};",
            "public static final int ICON_SHIELD = 0;",
        )) assertContains(java, line)
    }

    @Test
    fun `a part is named in both languages, keyed under its feature, and tells features that exist`() {
        // Q11c-3: the health list showed a part by its key ("sent time") in Japanese too.
        val times = Part("sent_time", Text("The time each message was sent", "発言が送られた時刻"))
        assertEquals(emptyList(), validate(listOf(feature("chat.a").copy(parts = listOf(times.copy(alsoFor = listOf("chat.b")))), feature("chat.b"))))
        assertEquals(
            listOf(
                "chat.a: part sent_time is listed more than once",
                "chat.a.sent_time: title is not translated",
                "chat.a.sent_time: title is not translated",
                "chat.a.Bad: title is blank in a language",
                "chat.a: part Bad must be one more part of the id, in lower case",
                "chat.a.b: a part can't take a feature's id",
                "chat.a.x: chat.a is not another feature",
                "chat.a.x: chat.none is not another feature",
            ).sorted(),
            validate(listOf(
                feature("chat.a").copy(parts = listOf(
                    times.copy(title = Text("Same", "Same")), times.copy(title = Text("Same", "Same")),
                    Part("Bad", Text("Bad", " ")), Part("b", Text("B", "ビー")),
                    Part("x", Text("X", "エックス"), alsoFor = listOf("chat.a", "chat.none")),
                )),
                feature("chat.a.b"),
            )).filter { "chat.a.b: id" !in it }.sorted(),
        )
    }

    @Test
    fun `the extension sees each part's key, feature, names and the features it tells too`() {
        val ads = feature("ads.client").copy(parts = listOf(Part("supported", Text("Supported", "応援"), alsoFor = listOf("ads.support"))))
        val java = featuresJava(listOf(ads, feature("ads.support")))
        for (line in listOf(
            "public static final int PART_COUNT = 1;",
            "public static final String[] PART_KEYS = {\n        \"ads.client.supported\",\n    };",
            "public static final int[] PART_FEATURE = {\n        0,\n    };",
            "public static final String[] PART_TITLE_JA = {\n        \"応援\",\n    };",
            "public static final int[][] PART_ALSO_FOR = {\n        {1},\n    };",
        )) assertContains(java, line)
    }

    private val quality = Choice(
        "ads.a.quality", Text("Quality", "画質"),
        listOf(Option("auto", Text("Auto", "自動")), Option("720p", Text("720p", "720p"))), "auto",
    )

    @Test
    fun `choices are keyed under their feature and offer their default`() {
        val bad = quality.copy(key = "ads.b.quality", title = Text("Q", "Q"), options = quality.options + quality.options[1], default = "1080p")
        assertEquals(
            listOf(
                "ads.a: choice ads.b.quality must be the id and one more part",
                "ads.b.quality: title is not translated",
                "ads.b.quality: 720p is offered more than once",
                "ads.b.quality: the default 1080p is not offered",
            ),
            validate(listOf(feature("ads.a").copy(choices = listOf(bad)))),
        )
        assertEquals(emptyList(), validate(listOf(feature("ads.a").copy(choices = listOf(quality)))))
        assertEquals(
            listOf("ads.a.quality: choice key is used more than once"),
            validate(listOf(feature("ads.a").copy(choices = listOf(quality, quality)))),
        )
    }

    @Test
    fun `a slider offers whole numbers in ascending order`() {
        val percent = Choice("ads.a.strength", Text("Strength", "強さ"), (0..100 step 50).map { Option("$it", Text("$it%", "$it%")) }, "50", slider = true)
        assertEquals(emptyList(), validate(listOf(feature("ads.a").copy(choices = listOf(percent)))))
        assertEquals(
            listOf("ads.a.quality: a slider's values must be whole numbers in ascending order"),
            validate(listOf(feature("ads.a").copy(choices = listOf(quality.copy(slider = true))))),
        )
        assertEquals(
            listOf("ads.a.strength: a slider's values must be whole numbers in ascending order"),
            validate(listOf(feature("ads.a").copy(choices = listOf(percent.copy(options = percent.options.reversed()))))),
        )
        assertEquals(
            listOf("ads.a.strength: a slider needs two values or more to move between"),
            validate(listOf(feature("ads.a").copy(choices = listOf(percent.copy(options = percent.options.take(1), default = "0"))))),
        )
        assertContains(featuresJava(listOf(feature("ads.a").copy(choices = listOf(quality, percent)))),
            "public static final boolean[] CHOICE_SLIDER = {\n        false,\n        true,\n    };")
    }

    @Test
    fun `the extension sees each choice's feature, values and labels`() {
        val shown = Choice("ads.a.sub", Text("Sub", "副"), listOf(Option("x", Text("X", "エックス"))), "x", onlyWhen = When("ads.a.quality", "auto"))
        val java = featuresJava(listOf(feature("ads.z"), feature("ads.a").copy(choices = listOf(quality, shown))))
        for (line in listOf(
            "public static final int CHOICE_COUNT = 2;",
            "public static final int CHOICE_ADS_A_QUALITY = 0;",
            "public static final int[] CHOICE_FEATURE = {\n        1,\n        1,\n    };",
            "public static final String[] CHOICE_DEFAULT = {\n        \"auto\",\n        \"x\",\n    };",
            "public static final int[] CHOICE_SHOWN_BY = {\n        -1,\n        0,\n    };",
            "public static final String[] CHOICE_SHOWN_WHEN = {\n        null,\n        \"auto\",\n    };",
            "public static final String[][] CHOICE_VALUES = {\n        {\"auto\", \"720p\"},\n        {\"x\"},\n    };",
            "public static final String[][] CHOICE_LABELS_JA = {\n        {\"自動\", \"720p\"},\n        {\"エックス\"},\n    };",
        )) assertContains(java, line)
        assertEquals(emptyList(), validate(listOf(feature("ads.a").copy(choices = listOf(quality, shown)))))
        assertEquals(
            listOf("ads.a.sub: it shows for ads.a.sub, which is not another choice of ads.a"),
            validate(listOf(feature("ads.a").copy(choices = listOf(quality, shown.copy(onlyWhen = When("ads.a.sub", "x")))))),
        )
        assertEquals(
            listOf("ads.a.sub: ads.a.quality never is 480p"),
            validate(listOf(feature("ads.a").copy(choices = listOf(quality, shown.copy(onlyWhen = When("ads.a.quality", "480p")))))),
        )
        assertContains(featuresMarkdown(listOf(feature("ads.a").copy(choices = listOf(quality)))),
            "- Quality / 画質: Auto / 自動, 720p (starts at Auto / 自動)")
    }

    private val words = WordList("ads.a.words", Text("Words", "言葉"), Text("One per line", "1 行に 1 つ"))

    @Test
    fun `lists are keyed under their feature, named and hinted`() {
        val bad = WordList("ads.b.words", Text("W", "W"), Text("", "x"))
        assertEquals(
            listOf("ads.a: list ads.b.words must be the id and one more part", "ads.b.words: title is not translated", "ads.b.words: hint is blank in a language"),
            validate(listOf(feature("ads.a").copy(lists = listOf(bad)))),
        )
        assertEquals(emptyList(), validate(listOf(feature("ads.a").copy(lists = listOf(words)))))
        assertEquals(
            listOf("ads.a.words: list key is used more than once"),
            validate(listOf(feature("ads.a").copy(lists = listOf(words, words)))),
        )
        assertEquals(
            listOf("ads.a.quality: list key is used more than once"),
            validate(listOf(feature("ads.a").copy(choices = listOf(quality), lists = listOf(words.copy(key = "ads.a.quality"))))),
        )
    }

    private val tick = Check("ads.a.clip", Text("Clip", "クリップ"), true)

    @Test
    fun `checks are keyed under their feature and named, and a list shows for a choice of its own feature`() {
        assertEquals(emptyList(), validate(listOf(feature("ads.a").copy(checks = listOf(tick)))))
        assertEquals(
            listOf("ads.a: check ads.b.clip must be the id and one more part", "ads.b.clip: title is not translated"),
            validate(listOf(feature("ads.a").copy(checks = listOf(tick.copy(key = "ads.b.clip", title = Text("C", "C")))))),
        )
        assertEquals(
            listOf("ads.a.clip: check key is used more than once", "ads.a.quality: check key is used more than once"),
            validate(listOf(feature("ads.a").copy(choices = listOf(quality), checks = listOf(tick, tick, tick.copy(key = "ads.a.quality"))))),
        )
        val shown = words.copy(onlyWhen = When("ads.a.quality", "720p"))
        assertEquals(emptyList(), validate(listOf(feature("ads.a").copy(choices = listOf(quality), lists = listOf(shown)))))
        assertEquals(
            listOf("ads.a.words: it shows for ads.a.quality, which is not a choice of ads.a"),
            validate(listOf(feature("ads.a").copy(lists = listOf(shown)))),
        )
        assertEquals(
            listOf("ads.a.words: ads.a.quality never is 1080p"),
            validate(listOf(feature("ads.a").copy(choices = listOf(quality), lists = listOf(words.copy(onlyWhen = When("ads.a.quality", "1080p")))))),
        )
    }

    @Test
    fun `the extension sees each check, and the choice a list shows for`() {
        val java = featuresJava(listOf(feature("ads.z"), feature("ads.a").copy(choices = listOf(quality), checks = listOf(tick),
            lists = listOf(words.copy(onlyWhen = When("ads.a.quality", "720p")), words.copy(key = "ads.a.more")))))
        for (line in listOf(
            "public static final int CHECK_COUNT = 1;",
            "public static final int CHECK_ADS_A_CLIP = 0;",
            "public static final int[] CHECK_FEATURE = {\n        1,\n    };",
            "public static final boolean[] CHECK_DEFAULT = {\n        true,\n    };",
            "public static final String[] CHECK_TITLE_JA = {\n        \"クリップ\",\n    };",
            "public static final int[] LIST_SHOWN_BY = {\n        0,\n        -1,\n    };",
            "public static final String[] LIST_SHOWN_WHEN = {\n        \"720p\",\n        null,\n    };",
        )) assertContains(java, line)
        val markdown = featuresMarkdown(listOf(feature("ads.a").copy(choices = listOf(quality), checks = listOf(tick),
            lists = listOf(words.copy(onlyWhen = When("ads.a.quality", "720p"))))))
        assertContains(markdown, "- Clip / クリップ: a check box, ticked / チェックあり at first")
        assertContains(markdown, "(One per line / 1 行に 1 つ), shown for 720p / 720p")
    }

    @Test
    fun `the extension sees each list's feature, title and hint`() {
        val secretWords = words.copy(key = "ads.a.api_key", title = Text("API key", "API キー"), secret = true)
        val java = featuresJava(listOf(feature("ads.z"), feature("ads.a").copy(lists = listOf(words, secretWords))))
        for (line in listOf(
            "public static final int LIST_COUNT = 2;",
            "public static final int LIST_ADS_A_WORDS = 0;",
            "public static final int[] LIST_FEATURE = {\n        1,\n        1,\n    };",
            "public static final String[] LIST_HINT_JA = {\n        \"1 行に 1 つ\",\n        \"1 行に 1 つ\",\n    };",
            "public static final boolean[] LIST_SECRET = {\n        false,\n        true,\n    };",
        )) assertContains(java, line)
        assertContains(featuresMarkdown(listOf(feature("ads.a").copy(lists = listOf(words)))),
            "- Words / 言葉: a list, one per line, empty at first (One per line / 1 行に 1 つ)")
    }

    @Test
    fun `every secret or token list in the registry is marked secret`() {
        val allLists = Registry.features.flatMap { it.lists }
        val expectedSecrets = setOf(
            "ads.playlist_proxy.address",
            "chat.translate.deepl_key",
            "danmaku.translate.deepl_key",
            "playback.live_captions.deepgram_key",
            "playback.live_captions.openai_key",
            "playback.live_captions.deepl_key",
        )
        for (list in allLists) {
            if (secretListKey(list.key)) {
                kotlin.test.assertTrue(list.secret, "${list.key} must have secret = true")
            }
        }
        assertEquals(expectedSecrets, allLists.filter { it.secret }.map { it.key }.toSet())
        val unmasked = listOf(
            WordList("ads.a.api_key", Text("Key", "キー"), Text("Hint", "ヒント")),
            WordList("ads.a.access_token", Text("Token", "トークン"), Text("Hint", "ヒント")),
            WordList("ads.a.client_secret", Text("Secret", "秘密"), Text("Hint", "ヒント")),
            WordList("ads.a.user_password", Text("Password", "合言葉"), Text("Hint", "ヒント")),
            WordList("ads.playlist_proxy.address", Text("Custom URL", "カスタム URL"), Text("Hint", "ヒント")),
        )
        assertEquals(
            unmasked.map { "${it.key}: secret or token list must set secret = true" },
            validate(listOf(
                feature("ads.a").copy(lists = unmasked.take(4)),
                feature("ads.playlist_proxy").copy(lists = unmasked.drop(4)),
            )),
        )
        assertEquals(
            emptyList(),
            validate(listOf(
                feature("ads.a").copy(lists = unmasked.take(4).map { it.copy(secret = true) }),
                feature("ads.playlist_proxy").copy(lists = unmasked.drop(4).map { it.copy(secret = true) }),
            )),
        )
    }

    private val clip = Check("ads.a.clip", Text("Clip", "クリップ"), true)
    private fun preset(id: String, vararg features: Feature, checks: List<String> = listOf()) =
        Preset(id, Group.ADS, Text("Quiet", "静か"), Text("Turns on", "入れる"), Text("Turns off nothing", "切らない"), features.toList(), checks)

    @Test
    fun `the shipped presets are sound`() {
        assertEquals(emptyList(), validatePresets(Presets.presets, Registry.features))
    }

    @Test
    fun `a preset turns on switches of the registry, ticks their checks, and is written in both languages`() {
        val a = feature("ads.a").copy(checks = listOf(clip))
        val patch = feature("ads.b").copy(control = Control.PATCH)
        assertEquals(emptyList(), validatePresets(listOf(preset("ads.quiet", a, checks = listOf("ads.a.clip"))), listOf(a, patch)))
        assertEquals(
            listOf(
                "Ads: id must look like area.name, in lower case",
                "ads.b: a preset can't take a feature's id",
                "ads.b: ads.b has no switch to turn on",
                "ads.b: ads.c is not in the registry",
                "ads.b: ads.a.cast is not a check of its features",
                "ads.e: it turns nothing on",
                "ads.e: title is not translated",
                "ads.e: preset id is used more than once",
            ).sorted(),
            validatePresets(
                listOf(
                    preset("Ads", a),
                    preset("ads.b", patch, feature("ads.c"), checks = listOf("ads.a.cast")),
                    preset("ads.e").copy(title = Text("Q", "Q")),
                    preset("ads.e", a),
                ),
                listOf(a, patch),
            ).sorted(),
        )
        assertEquals(
            listOf("ads.q: ads.a is turned on more than once", "ads.q: ads.a.clip is ticked more than once"),
            validatePresets(listOf(preset("ads.q", a, a, checks = listOf("ads.a.clip", "ads.a.clip"))), listOf(a)),
        )
        // A group without switches has no page to show the row on.
        assertEquals(
            listOf("ads.q: Chat has no switches, so its page (and the preset's row) never shows"),
            validatePresets(listOf(preset("ads.q", a).copy(group = Group.CHAT)), listOf(a, patch)),
        )
    }

    @Test
    fun `the shipped starts are sound`() {
        assertEquals(emptyList(), validateStarts(Presets.starts, Presets.presets))
    }

    private val sizes = Choice("ads.a.size", Text("Size", "大きさ"), listOf(Option("big", Text("Big", "大")), Option("small", Text("Small", "小"))), "big")

    @Test
    fun `a preset sets only choices of its features, to one of their options`() {
        val a = feature("ads.a").copy(choices = listOf(sizes))
        assertEquals(emptyList(), validatePresets(listOf(preset("ads.q", a).copy(choices = mapOf("ads.a.size" to "small"))), listOf(a)))
        assertEquals(
            listOf("ads.q: ads.b.size is not a choice of its features", "ads.q: tiny is not an option of ads.a.size"),
            validatePresets(listOf(preset("ads.q", a).copy(choices = mapOf("ads.b.size" to "small", "ads.a.size" to "tiny"))), listOf(a)),
        )
        assertEquals(
            listOf("ads.q: big is the default of ads.a.size, so it sets nothing"),
            validatePresets(listOf(preset("ads.q", a).copy(choices = mapOf("ads.a.size" to "big"))), listOf(a)),
        )
    }

    @Test
    fun `a start is a preset offered once, with a short line in both languages`() {
        val a = feature("ads.a")
        val quiet = preset("ads.quiet", a)
        val other = preset("ads.other", a)
        assertEquals(emptyList(), validateStarts(listOf(Start(quiet, Text("Quiet", "静か"))), listOf(quiet)))
        assertEquals(
            listOf(
                "ads.other: a start must be one of the presets",
                "ads.quiet: its line is not translated",
                "ads.quiet: offered as a start more than once",
            ),
            validateStarts(listOf(Start(other, Text("Other", "他")), Start(quiet, Text("Q", "Q")), Start(quiet, Text("Quiet", "静か"))), listOf(quiet)).sorted(),
        )
        assertEquals(listOf("ads.quiet: its line is blank in a language"), validateStarts(listOf(Start(quiet, Text("Quiet", " "))), listOf(quiet)))
    }

    @Test
    fun `the extension sees each preset's choices and the starts`() {
        val a = feature("ads.a").copy(choices = listOf(sizes))
        val quiet = preset("ads.quiet", a).copy(choices = mapOf("ads.a.size" to "small"))
        val java = featuresJava(listOf(a), presets = listOf(preset("ads.none", a), quiet), starts = listOf(Start(quiet, Text("Small", "小さく"))))
        for (line in listOf(
            "public static final int[][] PRESET_CHOICES = {\n        {},\n        {0},\n    };",
            "public static final String[][] PRESET_CHOICE_VALUES = {\n        {},\n        {\"small\"},\n    };",
            "public static final int[] START_PRESETS = {\n        1,\n    };",
            "public static final String[] START_LINE_JA = {\n        \"小さく\",\n    };",
        )) assertContains(java, line)
        val markdown = featuresMarkdown(listOf(a), listOf(quiet), listOf(Start(quiet, Text("Small", "小さく"))))
        assertContains(markdown, "- Sets, where you haven't picked one: Size Small / 大きさ 小")
        assertContains(markdown, "- Offered as a way to start at the top of the settings / 設定の最初の「始め方」に出る")
    }

    @Test
    fun `the extension sees each preset's group, features, checks and texts`() {
        val a = feature("ads.a").copy(checks = listOf(clip))
        val b = feature("ads.b").copy(restart = Restart.APP)
        val java = featuresJava(listOf(a, b), presets = listOf(preset("ads.quiet", b, a, checks = listOf("ads.a.clip"))))
        for (line in listOf(
            "public static final int PRESET_COUNT = 1;",
            "public static final int PRESET_ADS_QUIET = 0;",
            "        {1, 0},",
            "        {0},",
            "\"静か\",",
        )) assertContains(java, line)
        val markdown = featuresMarkdown(listOf(a, b), listOf(preset("ads.quiet", b, a)))
        assertContains(markdown, "### Quiet / 静か (one tap turns several on)")
        assertFalse("PRESET_NEEDS_RESTART" in java)
        assertContains(markdown, "- Turns on: Title / 題, Title / 題 (those this app was patched with)")
        assertContains(markdown, "- Restart: needed when it turns one of those on / それらのどれかをオンにしたときは必要")
    }

    @Test
    fun `clear stage pins offer audio only and live captions and media notification starts on`() {
        val pinValues = Registry.clearStage.choices.first { it.key == "interface.clear_stage.pin1" }.options.map { it.value }
        assertContains(pinValues, "audio_only")
        assertContains(pinValues, "captions")
        kotlin.test.assertTrue(Registry.mediaNotification.defaultOn)
        assertEquals(Restart.NONE, Registry.mediaNotification.restart)
    }
}
