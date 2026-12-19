package app.tweakbox.patches.reddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.tweakbox.patches.reddit.chat.ComposeAndroidViewFingerprint
import app.tweakbox.patches.reddit.chat.replaceBridge

internal const val COMPOSE = "Lapp/tweakbox/extension/reddit/RedditCompose;"
private const val HOST = "Lcom/reddit/screen/RedditComposeView;"
private const val SENTIMENT = "Lcom/reddit/ui/compose/ds/BadgeSentiment;"
private const val SLOT = "Lkotlin/jvm/functions/Function2;"
private const val CALLBACK = "Lkotlin/jvm/functions/Function1;"
private const val CLICK = "Lkotlin/jvm/functions/Function0;"
private const val LIST_ITEM = "Lcom/reddit/ui/compose/ds/ListItemSize;"

/** Kotlin's singleton field is renamed across builds. Resolve it against the current input. */
internal fun kotlinUnitField() = Fingerprint(definingClass = "Lkotlin/Unit;", name = "<clinit>").match()
    .classDef.fields.single { it.type == "Lkotlin/Unit;" }

/** Reddit's own Compose host and design-system components, for every patch that draws Reddit UI. */
internal fun wireRedditCompose() {
    val unit = kotlinUnitField()
    replaceBridge(COMPOSE, "unit", 1) {
        """
            sget-object v0, $unit
            return-object v0
        """
    }
    replaceBridge(COMPOSE, "create", 1) {
        """
            new-instance v0, $HOST
            invoke-direct {v0, p0}, $HOST-><init>(Landroid/content/Context;)V
            return-object v0
        """
    }
    replaceBridge(COMPOSE, "content", 0) {
        """
            check-cast p0, $HOST
            invoke-virtual {p0, p1}, $HOST->setContent($SLOT)V
            return-void
        """
    }
    val badge = Fingerprint(
        strings = listOf("Badge"),
        parameters = listOf("Ljava/lang/String;", "L", SENTIMENT, "Z", "Z", "L", "L", "I", "I"),
        returnType = "V",
    ).originalMethod
    val composer = badge.parameterTypes[6].toString()
    replaceBridge(COMPOSE, "renderBadge", 9) {
        """
            move-object v0, p0
            const/4 v1, 0
            sget-object v2, $SENTIMENT->Brand:$SENTIMENT
            if-nez p1, :ready
            sget-object v2, $SENTIMENT->Secondary:$SENTIMENT
            :ready
            const/4 v3, 0
            const/4 v4, 0
            const/4 v5, 0
            move-object v6, p2
            check-cast v6, $composer
            const/4 v7, 0
            const/16 v8, 0x3a
            invoke-static/range {v0 .. v8}, $badge
            return-void
        """
    }
    wireToggleRow(composer)
    wireEntryRow(composer)
    wireCheckbox(composer)
    val androidView = ComposeAndroidViewFingerprint.originalMethod
    replaceBridge(COMPOSE, "renderAndroidView", 6) {
        """
            move-object v0, p0
            const/4 v1, 0
            move-object v2, p1
            move-object v3, p2
            check-cast v3, $composer
            const/4 v4, 0
            const/4 v5, 2
            invoke-static/range {v0 .. v5}, $androidView
            return-void
        """
    }
}

private fun wireToggleRow(composer: String) {
    val row = Fingerprint(
        parameters = listOf(
            SLOT, "Z", CALLBACK, "L", "Z", SLOT, SLOT, "L", LIST_ITEM,
            "L", SLOT, "Lcom/reddit/ui/compose/ds/ListItemContentInset;", composer, "I", "I", "I",
        ),
        returnType = "V",
    ).originalMethod
    // Supply title, checked state and onCheckedChange. Let Reddit choose the remaining defaults.
    replaceBridge(COMPOSE, "renderToggle", 16) {
        """
            move-object/from16 v0, p0
            move/from16 v1, p1
            move-object/from16 v2, p2
            const/4 v3, 0
            const/4 v4, 0
            const/4 v5, 0
            const/4 v6, 0
            const/4 v7, 0
            const/16 v8, 0
            const/16 v9, 0
            const/16 v10, 0
            const/16 v11, 0
            move-object/from16 v12, p3
            check-cast v12, $composer
            const/16 v13, 0
            const/16 v14, 0
            const/16 v15, 0x1ff8
            invoke-static/range {v0 .. v15}, $row
            return-void
        """
    }
}

/** The plain row of Reddit's settings list: a title, an optional subtitle and a tap. */
private object SettingsRowFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;", CLICK, "L", "Z", "Ljava/lang/String;", SLOT, SLOT, "L", "Z", "L", "I", "I",
    ),
    filters = listOf(methodCall(name = "<init>", parameters = listOf("J", "J", SENTIMENT))),
)

private fun wireEntryRow(composer: String) {
    val row = SettingsRowFingerprint.originalMethod
    // Title, subtitle, leading icon slot and tap are given. The flags ask Reddit's defaults for the rest, and for the
    // leading slot too when no icon is passed.
    replaceBridge(COMPOSE, "renderEntry", 12) {
        """
            move-object/from16 v0, p0
            move-object/from16 v1, p3
            const/4 v2, 0
            const/4 v3, 0
            move-object/from16 v4, p1
            move-object/from16 v5, p2
            const/4 v6, 0
            const/4 v7, 0
            const/4 v8, 0
            move-object/from16 v9, p4
            check-cast v9, $composer
            const/4 v10, 0
            const/16 v11, 0x1ec
            if-eqz v5, :plain
            const/16 v11, 0x1cc
            :plain
            invoke-static/range {v0 .. v11}, $row
            return-void
        """
    }
}

private fun wireCheckbox(composer: String) {
    val checkbox = Fingerprint(
        strings = listOf("Checkbox"),
        parameters = listOf("Z", CALLBACK, "L", "Z", SLOT, "L", composer, "I", "I"),
        returnType = "V",
    ).originalMethod
    // Checked state, change and label are given. Reddit's defaults for modifier, enabled and theme.
    replaceBridge(COMPOSE, "renderCheckbox", 9) {
        """
            move/from16 v0, p0
            move-object/from16 v1, p1
            const/4 v2, 0
            const/4 v3, 0
            move-object/from16 v4, p2
            const/4 v5, 0
            move-object/from16 v6, p3
            check-cast v6, $composer
            const/4 v7, 0
            const/16 v8, 0x2c
            invoke-static/range {v0 .. v8}, $checkbox
            return-void
        """
    }
}
