package semicoloncolonel.mobilestream.patches.reuters.shared

import semicoloncolonel.mobilestream.patches.shared.misc.HermesBundle

// The article renderer picks how each element renders with a chain of
// LoadConstString rT, <type>; JStrictEqualLong <branch>, rT, rV. The ad and
// promo branches wrap their card in a container whose margin stays on screen
// when the card renders nothing. Redirecting a type's branch to the renderer's
// null return makes that element render nothing at all, leaving no gap. The
// type is found by its own string, and the registers and the target by the
// chain's shape, so this holds as the bundle changes between app versions.
// Reuters 8.2.0 moved the chain from r5 and r33 to r13 and r27, and the null
// return from r32 to r5.
internal object ArticleRenderer {
    private val USING = listOf("fullWidthContainer", "topic-engagement", "context-widget")

    fun drop(bundle: HermesBundle, type: String) {
        bundle.dropTypeBranch("", USING, type)
    }
}
