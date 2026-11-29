package io.github.sabopura.violatv.registry

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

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
            "\"Say \\\"hi\\\"\",",
            "public static final int GROUP_CORE = ${Group.CORE.ordinal};",
            "public static final int ICON_SHIELD = 0;",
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
    fun `the extension sees each choice's feature, values and labels`() {
        val java = featuresJava(listOf(feature("ads.z"), feature("ads.a").copy(choices = listOf(quality))))
        for (line in listOf(
            "public static final int CHOICE_COUNT = 1;",
            "public static final int CHOICE_ADS_A_QUALITY = 0;",
            "public static final int[] CHOICE_FEATURE = {\n        1,\n    };",
            "public static final String[] CHOICE_DEFAULT = {\n        \"auto\",\n    };",
            "public static final String[][] CHOICE_VALUES = {\n        {\"auto\", \"720p\"},\n    };",
            "public static final String[][] CHOICE_LABELS_JA = {\n        {\"自動\", \"720p\"},\n    };",
        )) assertContains(java, line)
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
        val java = featuresJava(listOf(feature("ads.z"), feature("ads.a").copy(lists = listOf(words))))
        for (line in listOf(
            "public static final int LIST_COUNT = 1;",
            "public static final int LIST_ADS_A_WORDS = 0;",
            "public static final int[] LIST_FEATURE = {\n        1,\n    };",
            "public static final String[] LIST_HINT_JA = {\n        \"1 行に 1 つ\",\n    };",
        )) assertContains(java, line)
        assertContains(featuresMarkdown(listOf(feature("ads.a").copy(lists = listOf(words)))),
            "- Words / 言葉: a list, one per line, empty at first (One per line / 1 行に 1 つ)")
    }
}
