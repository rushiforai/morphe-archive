package app.v1b3harshal.patches.imou.premium

import app.morphe.patcher.patch.bytecodePatch
import app.v1b3harshal.patches.imou.shared.Constants.COMPATIBILITY_IMOU
import app.v1b3harshal.patches.imou.shared.mutableImouMethod
import app.v1b3harshal.patches.imou.shared.replaceImouBody

private const val RIGHTS_ATTR = "Lcom/mm/lc/vasapi/enums/RightsAttrName;"
private const val VAS_RIGHT = "Lcom/mm/lc/vasapi/entity/VasRight;"
private const val VAS_ATTR = "Lcom/mm/lc/vasapi/entity/VasRightAttr;"

private val PREMIUM_ATTRS = listOf(
    "storageSwitch" to "on",
    "cloudRecordType" to "cool",
    "recordSaveDays" to "30",
    "msgSaveDays30" to "on",
    "descriptiveAlert" to "on",
    "human" to "on",
    "parcel" to "on",
    "pet" to "on",
    "vehicle" to "on",
    "aiHuman" to "on",
    "aiParcel" to "on",
    "aiPet" to "on",
    "aiVehicle" to "on",
)

private fun buildRightsAttrLookup(): String = buildString {
    PREMIUM_ATTRS.forEachIndexed { index, (name, value) ->
        appendLine("sget-object v0, $RIGHTS_ATTR->$name:$RIGHTS_ATTR")
        appendLine("if-ne p5, v0, :cond_$index")
        appendLine("const-string v0, \"$value\"")
        appendLine("return-object v0")
        appendLine(":cond_$index")
    }
    appendLine("const-string v0, \"\"")
    append("return-object v0")
}

private fun buildVasRight(attrList: List<Pair<String, String>>): String = buildString {
    appendLine("new-instance v0, Ljava/util/ArrayList;")
    appendLine("invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V")
    attrList.forEach { (name, value) ->
        appendLine("new-instance v1, $VAS_ATTR")
        appendLine("const-string v2, \"$name\"")
        appendLine("const-string v3, \"$value\"")
        appendLine("invoke-direct {v1, v2, v3}, $VAS_ATTR-><init>(Ljava/lang/String;Ljava/lang/String;)V")
        appendLine("invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z")
    }
    appendLine("new-instance v1, $VAS_RIGHT")
    appendLine("invoke-virtual {p4}, Ljava/lang/Enum;->name()Ljava/lang/String;")
    appendLine("move-result-object v2")
    appendLine("const-string v3, \"using\"")
    appendLine("const/4 v4, 0x1")
    appendLine("invoke-direct {v1, v2, v3, v0, v4}, $VAS_RIGHT-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Z)V")
    append("return-object v1")
}

private fun vasRight(attrList: List<Pair<String, String>> = PREMIUM_ATTRS): String = buildString {
    appendLine("new-instance v0, $VAS_RIGHT")
    appendLine("const-string v1, \"using\"")
    appendLine("const-string v2, \"using\"")
    appendLine("const/4 v3, 0x1")
    appendLine("invoke-direct {v0, v1, v2, v3}, $VAS_RIGHT-><init>(Ljava/lang/String;Ljava/lang/String;Z)V")
    append("return-object v0")
}

/**
 * Unlocks Imou VAS / Imou Protect rights by pinning the app's own right checks
 * to "using"/enabled, mirroring the v5 smali build against 10.10.0.
 */
@Suppress("unused")
val enableImouPremiumPatch = bytecodePatch(
    name = "Enable Imou premium",
    description = "Unlocks Imou VAS/premium rights (storage, cloud record, AI, "
        + "alarm, pet/vehicle/parcel/human detection) in Imou Life 10.10.0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMOU)

    execute {
        val vasParams = "Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Lcom/mm/lc/vasapi/enums/VasRightName;"

        // ul/b: VAS right lookup and synthesized VasRight objects.
        mutableImouMethod(
            "Lul/b;",
            "p",
            vasParams,
            "Z",
        ).replaceImouBody(
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        mutableImouMethod(
            "Lul/b;",
            "s",
            vasParams,
            "Z",
        ).replaceImouBody(
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        mutableImouMethod(
            "Lul/b;",
            "k",
            "${vasParams}Lcom/mm/lc/vasapi/enums/RightsAttrName;",
            "Ljava/lang/String;",
        ).replaceImouBody(buildRightsAttrLookup())

        mutableImouMethod(
            "Lul/b;",
            "o",
            vasParams,
            "Lcom/mm/lc/vasapi/entity/VasRight;",
        ).replaceImouBody(buildVasRight(PREMIUM_ATTRS))

        // hr/Y: rights-state helpers used by the VAS UI and channel entities.
        val hr = "Lhr/Y;"
        fun hrTrue(name: String, params: String, returns: String = "Z") {
            mutableImouMethod(hr, name, params, returns).replaceImouBody(
                if (returns == "I") "const/16 v0, 0x1e\nreturn v0" else "const/4 v0, 0x1\nreturn v0",
            )
        }
        fun hrFalse(name: String, params: String) {
            mutableImouMethod(hr, name, params, "Z").replaceImouBody("const/4 v0, 0x0\nreturn v0")
        }

        val rightParam = "Lcom/mm/lc/vasapi/entity/VasRight;"
        hrTrue("a", rightParam)
        hrTrue("w", rightParam)
        hrTrue("s", rightParam)
        hrFalse("q", rightParam)
        hrFalse("o", rightParam)
        hrTrue("v", "Ljava/lang/String;")
        hrTrue(
            "r",
            "Lcom/lc/device/model/BasicChannelInfo;Lcom/mm/lc/vasapi/enums/VasRightName;Lcom/mm/lc/vasapi/enums/RightsAttrName;",
        )
        hrTrue("u", "LOl/o;")
        hrTrue("C", "LOl/o;", "I")

        // DHChannel flags and unified VasRight status.
        val dh = "Lcom/mm/android/unifiedapimodule/entity/device/DHChannel;"
        mutableImouMethod(dh, "getStorageStrategyStatus", "", "Ljava/lang/String;").replaceImouBody(
            """
                const-string v0, "using"
                return-object v0
            """.trimIndent(),
        )
        val rightName = "Lcom/mm/android/unifiedapimodule/entity/device/VasRight\$VasSupportRight\$RightName;"
        val rightType = "Lcom/mm/android/unifiedapimodule/entity/device/VasRight\$VasSupportRight\$RightType;"
        for (param in listOf(rightName, rightType)) {
            mutableImouMethod(dh, "hasVasRight", param, "Z").replaceImouBody(
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        }

        mutableImouMethod(
            "Lcom/mm/android/unifiedapimodule/entity/device/VasRight;",
            "getVasCurrentStatus",
            "",
            "Ljava/lang/String;",
        ).replaceImouBody(
            """
                const-string v0, "using"
                return-object v0
            """.trimIndent(),
        )
    }
}
