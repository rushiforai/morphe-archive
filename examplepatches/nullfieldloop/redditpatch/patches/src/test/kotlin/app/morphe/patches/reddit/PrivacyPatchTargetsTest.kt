/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.reddit.ad.COMMENT_AD_VIEW_MODEL
import app.morphe.patches.reddit.ad.FEED_AD_CONVERTER_A
import app.morphe.patches.reddit.ad.FEED_AD_CONVERTER_B
import app.morphe.patches.reddit.ad.resolveHideAdsTargets
import app.morphe.patches.reddit.misc.incognito.ACCOUNT_PICKER_VM
import app.morphe.patches.reddit.misc.incognito.INCOGNITO_EXIT_USECASE
import app.morphe.patches.reddit.misc.incognito.resolveIncognitoForegroundCheck
import app.morphe.patches.reddit.misc.incognito.resolvePersistentIncognitoTargets
import app.morphe.patches.reddit.misc.tracking.SHARE_LINK_FACTORY
import app.morphe.patches.reddit.misc.tracking.resolveShareLinkTarget
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PrivacyPatchTargetsTest {
    @Test
    fun `resolvers fail loudly when required classes or methods are missing`() {
        assertFailsWith<PatchException> { resolveHideAdsTargets(emptyList()) }
        assertFailsWith<PatchException> { resolveShareLinkTarget(emptyList()) }
        assertFailsWith<PatchException> { resolvePersistentIncognitoTargets(emptyList()) }
        assertFailsWith<PatchException> { resolveIncognitoForegroundCheck(emptyList()) }

        // Partial HideAds fixture missing CommentAdViewModel must fail instead of silently succeeding.
        val partialAds = listOf(
            syntheticClass(FEED_AD_CONVERTER_A, listOf(syntheticMethod(FEED_AD_CONVERTER_A, "a", listOf("La;", "Lb;"), "Lc;"))),
            syntheticClass(FEED_AD_CONVERTER_B, listOf(syntheticMethod(FEED_AD_CONVERTER_B, "a", listOf("La;", "Lb;"), "Lc;"))),
        )
        assertFailsWith<PatchException> { resolveHideAdsTargets(partialAds) }
    }

    @Test
    fun `resolvers match synthetic fixtures uniquely`() {
        val classes = listOf(
            syntheticClass(FEED_AD_CONVERTER_A, listOf(syntheticMethod(FEED_AD_CONVERTER_A, "a", listOf("La;", "Lb;"), "Lc;"))),
            syntheticClass(FEED_AD_CONVERTER_B, listOf(syntheticMethod(FEED_AD_CONVERTER_B, "a", listOf("La;", "Lb;"), "Lc;"))),
            syntheticClass(COMMENT_AD_VIEW_MODEL, listOf(syntheticMethod(COMMENT_AD_VIEW_MODEL, "N", listOf("Lygl;"), "Ljava/lang/Object;"))),
            syntheticClass(
                SHARE_LINK_FACTORY,
                listOf(syntheticMethod(SHARE_LINK_FACTORY, "c", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"), "Ljava/lang/Object;")),
            ),
            syntheticClass(ACCOUNT_PICKER_VM, listOf(syntheticMethod(
                ACCOUNT_PICKER_VM, "O", listOf(ACCOUNT_PICKER_VM, "Z"), "Ll6r;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            ))),
            syntheticClass(INCOGNITO_EXIT_USECASE, listOf(syntheticMethod(INCOGNITO_EXIT_USECASE, "a", emptyList(), "V"))),
        )

        val adTargets = resolveHideAdsTargets(classes)
        assertEquals(2, adTargets.feedConverters.size)
        assertEquals("N", adTargets.commentAdLoad.name)

        val shareTarget = resolveShareLinkTarget(classes)
        assertEquals("c", shareTarget.name)

        val incognitoTargets = resolvePersistentIncognitoTargets(classes)
        assertEquals("O", incognitoTargets.toggleMethod.name)
        assertEquals("a", incognitoTargets.exitMethod.name)
    }

    @Test
    fun `all privacy patch target resolvers match real Reddit 2026_49_0 APKM uniquely`() {
        val stockClasses = RedditApkmTestFixture.loadStockClasses()

        val adTargets = resolveHideAdsTargets(stockClasses)
        assertEquals(listOf(FEED_AD_CONVERTER_A, FEED_AD_CONVERTER_B), adTargets.feedConverters.map { it.definingClass })
        assertEquals(COMMENT_AD_VIEW_MODEL, adTargets.commentAdLoad.definingClass)

        val shareTarget = resolveShareLinkTarget(stockClasses)
        assertEquals(SHARE_LINK_FACTORY, shareTarget.definingClass)
        assertEquals("c", shareTarget.name)

        val incognitoTargets = resolvePersistentIncognitoTargets(stockClasses)
        assertEquals(ACCOUNT_PICKER_VM, incognitoTargets.toggleMethod.definingClass)
        assertEquals(INCOGNITO_EXIT_USECASE, incognitoTargets.exitMethod.definingClass)

        val foregroundCheck = resolveIncognitoForegroundCheck(stockClasses)
        assertEquals("Lo6r;", foregroundCheck.definingClass)
        assertEquals("d", foregroundCheck.name)
    }

    private fun syntheticMethod(
        owner: String,
        name: String,
        params: List<String>,
        returnType: String,
        accessFlags: Int = AccessFlags.PUBLIC.value,
    ) =
        ImmutableMethod(
            owner,
            name,
            params.map { ImmutableMethodParameter(it, null, null) },
            returnType,
            accessFlags,
            null,
            null,
            null,
        )

    private fun syntheticClass(type: String, methods: List<ImmutableMethod>) =
        ImmutableClassDef(
            type,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptyList(),
            emptyList(),
            methods,
        )
}
