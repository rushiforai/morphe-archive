package app.tweakbox.patches.reddit.signedout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val SEARCH = "Lapp/tweakbox/extension/reddit/SignedOutSearch;"

private const val RESULTS = "Lcom/reddit/search/combined/ui/CombinedSearchResultsScreen;"
private const val QUERY = "Lcom/reddit/domain/model/search/Query;"

private object ResultsQueryFingerprint : Fingerprint(
    definingClass = RESULTS, parameters = emptyList(), returnType = QUERY,
)

private object CommunitySearchFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(
        string("DynamicSearchQuery(includeRepostInnerPostType="),
        string(", filters="),
        fieldAccess(type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT),
        string(", options="),
        fieldAccess(type = "Ljava/util/List;", opcode = Opcode.IGET_OBJECT),
    ),
)

private object SearchFilterInputFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(
        string("FilterInput(key="),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        string(", value="),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
    ),
)

/** Inspect Apollo's actual filter list, without parsing printed query text or copying HTTP bodies. */
internal fun wireCommunitySearch() {
    val screenQuery = ResultsQueryFingerprint.match().method
    replaceSignedOutBridge(SEARCH, "destination", 1) {
        """
            check-cast p0, $RESULTS
            invoke-virtual {p0}, $screenQuery
            move-result-object p0
            if-eqz p0, :other
            invoke-virtual {p0}, $QUERY->getQuery()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result v0
            if-eqz v0, :other
            invoke-virtual {p0}, $QUERY->getSubreddit()Ljava/lang/String;
            move-result-object v0
            return-object v0
            :other
            const/4 v0, 0x0
            return-object v0
        """
    }
    val fields = CommunitySearchFingerprint.match().instructionMatches
    val query = fields[2].fieldReference
    val filters = fields[4].fieldReference
    replaceSignedOutBridge(SEARCH, "emptySearchFilters", 1) {
        """
            instance-of v0, p0, ${query.definingClass}
            if-eqz v0, :other
            check-cast p0, ${query.definingClass}
            iget-object v0, p0, $query
            invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result v0
            if-eqz v0, :other
            iget-object v0, p0, $filters
            return-object v0
            :other
            const/4 v0, 0x0
            return-object v0
        """
    }
    replaceSignedOutBridge(SEARCH, "searchFilters", 1) {
        """
            instance-of v0, p0, ${query.definingClass}
            if-eqz v0, :other
            check-cast p0, ${query.definingClass}
            iget-object v0, p0, $filters
            return-object v0
            :other
            const/4 v0, 0x0
            return-object v0
        """
    }
    val inputs = SearchFilterInputFingerprint.match().instructionMatches
    val unwrap = Fingerprint(
        definingClass = inputs[1].fieldReference.type, parameters = emptyList(), returnType = "Ljava/lang/Object;",
    ).match().method
    for ((index, name) in listOf(1 to "key", 3 to "value")) {
        val field = inputs[index].fieldReference
        replaceSignedOutBridge(SEARCH, name, 0) {
            """
                check-cast p0, ${field.definingClass}
                iget-object p0, p0, $field
                invoke-virtual {p0}, $unwrap
                move-result-object p0
                return-object p0
            """
        }
    }
}
