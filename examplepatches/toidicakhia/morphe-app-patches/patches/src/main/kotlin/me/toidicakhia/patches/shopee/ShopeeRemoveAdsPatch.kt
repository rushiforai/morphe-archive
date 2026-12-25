package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.shared.Constants.SHOPEE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.SHOPEE_PH_COMPATIBILITY

private const val HOME_JSON_HANDLER_CLASS = "Lcom/shopee/app/biz/home/js/handler/d;"
private const val HOME_FEED_FILTER_METHOD = "filterShopeeAds"
private const val LIVE_MAPPING_RULES_CLASS = "Lcom/shopee/app/biz/home/ui/home/native_home/ShopeeLiveMappingRules;"
private const val LIVE_ITEMS_FILTER_METHOD = "filterShopeeLiveAds"

private fun addStaticFilterHelper(definingClass: String,
    methodName: String, instructions: String) {
    val mutableClass = mutableClassDefBy(definingClass)
    if (mutableClass.methods.any { it.name == methodName }) return

    val helper = ImmutableMethod(mutableClass.type, methodName,
        listOf(ImmutableMethodParameter("Lorg/json/JSONArray;", null, null)), "Lorg/json/JSONArray;",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(8)).toMutable()

    helper.addInstructions(0, instructions.trimIndent())
    mutableClass.methods.add(helper)
}

@Suppress("unused")
val shopeeRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Hides sponsored item cards and livestream ad slots in the home feed and disables the live ad refresh handler.",
    default = true,
) {
    compatibleWith(SHOPEE_COMPATIBILITY, SHOPEE_PH_COMPATIBILITY)

    execute {
        // Home feed JSON handler: filter isAds cards before any location or
        // click/impression metadata is stamped onto them.
        addStaticFilterHelper(
            HOME_JSON_HANDLER_CLASS,
            HOME_FEED_FILTER_METHOD,
            """
                if-eqz p0, :null
                new-instance v0, Lorg/json/JSONArray;
                invoke-direct {v0}, Lorg/json/JSONArray;-><init>()V
                invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
                move-result v1
                const/4 v2, 0x0
                :loop
                if-ge v2, v1, :done
                invoke-virtual {p0, v2}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
                move-result-object v3
                if-nez v3, :next
                const-string v4, "isAds"
                const/4 v5, 0x0
                invoke-virtual {v3, v4, v5}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;Z)Z
                move-result v6
                if-eqz v6, :next
                const-string v4, "data"
                invoke-virtual {v3, v4}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
                move-result-object v4
                if-eqz v4, :keep
                const-string v5, "isAds"
                const/4 v6, 0x0
                invoke-virtual {v4, v5, v6}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;Z)Z
                move-result v6
                if-eqz v6, :next
                :keep
                invoke-virtual {v0, v3}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;
                :next
                add-int/lit8 v2, v2, 0x1
                goto :loop
                :done
                return-object v0
                :null
                return-object p0
            """,
        )
        ShopeeHomeFeedTransformFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p1}, $HOME_JSON_HANDLER_CLASS->$HOME_FEED_FILTER_METHOD(Lorg/json/JSONArray;)Lorg/json/JSONArray;
                move-result-object p1
            """.trimIndent(),
        )

        // Shopee Live section: remove entries carrying ads_reason before the
        // section is converted into Leego cards.
        addStaticFilterHelper(
            LIVE_MAPPING_RULES_CLASS,
            LIVE_ITEMS_FILTER_METHOD,
            """
                if-eqz p0, :null
                new-instance v0, Lorg/json/JSONArray;
                invoke-direct {v0}, Lorg/json/JSONArray;-><init>()V
                invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
                move-result v1
                const/4 v2, 0x0
                :loop
                if-ge v2, v1, :done
                invoke-virtual {p0, v2}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
                move-result-object v3
                if-nez v3, :next
                const-string v4, "ads_reason"
                invoke-virtual {v3, v4}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
                move-result-object v4
                if-eqz v4, :next
                invoke-virtual {v0, v3}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;
                :next
                add-int/lit8 v2, v2, 0x1
                goto :loop
                :done
                return-object v0
                :null
                return-object p0
            """,
        )
        ShopeeLiveItemsFingerprint.matchSingle().method.apply {
            val callIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()?.name == "getValidItems"
            }
            addInstructions(
                callIndex + 2,
                """
                    invoke-static {p1}, $LIVE_MAPPING_RULES_CLASS->$LIVE_ITEMS_FILTER_METHOD(Lorg/json/JSONArray;)Lorg/json/JSONArray;
                    move-result-object p1
                """.trimIndent(),
            )
        }

        // Stop the refresh timer from requesting and injecting live ad cards.
        ShopeeLiveAdsRefreshFingerprint.matchSingle().method.returnEarly(false)
    }
}
