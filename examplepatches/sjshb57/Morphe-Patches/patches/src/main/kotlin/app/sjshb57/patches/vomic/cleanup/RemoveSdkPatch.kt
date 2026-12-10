package app.sjshb57.patches.vomic.cleanup

import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import app.sjshb57.patches.shared.cleanup.cleanVomicManifestPatch
import app.sjshb57.patches.shared.compat.AppCompatibilities

private val sdkPrefixes = listOf(
    "LS2/",
    "LV0/",
    "LW0/",
    "Lcom/byakv/",
    "Lcom/byazt/",
    "Lcom/bykv/",
    "Lcom/byted/",
    "Lcom/bytedance/",
    "Lcom/gstory/",
    "Lcom/hihonor/",
    "Lcom/huawei/",
    "Lcom/qq/",
    "Lcom/sina/",
    "Lcom/ss/",
    "Lcom/umeng/",
    "Lcom/volcengine/",
    "Lcom/weibo/",
    "Lk3/",
    "Lms/",
    "Ln1/",
)

private val sdkClasses = setOf(
    "LE1/b;",
    "LL1/a;",
    "LL1/b;",
    "LL1/c;",
    "LL1/d;",
    "LL1/e;",
    "La/b/c/d/e/f/gng/GngFunction;",
    "Le3/a;",
)

private val retainedClasses = setOf(
    "LV0/t;",
    "LW0/n;",
)

private val sdkFiles = setOf(
    "assets/gdt_plugin/gdtadv2.jar",
    "lib/arm64-v8a/libPglbizssdk_ml.so",
    "lib/arm64-v8a/libavmdl_lite.so",
    "lib/arm64-v8a/libpanglearmor.so",
    "lib/arm64-v8a/libpangleflipped.so",
    "lib/arm64-v8a/libsharewind.so",
    "lib/arm64-v8a/libtobEmbedEncrypt.so",
    "lib/arm64-v8a/libtt_ugen_layout.so",
    "lib/arm64-v8a/libttmplayer_lite.so",
    "lib/arm64-v8a/libumeng-spy.so",
    "lib/arm64-v8a/libweibosdkcore.so",
)

@Suppress("unused")
val removeSdkPatch = patch(
    name = "Remove Unused SDKs",
    description = "Removes the disabled advertising, analytics, advertising ID and Weibo SDK classes and selected files. May affect related integrations.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Cleanup")
    dependsOn(cleanVomicManifestPatch)
    execute {
        val types = mutableSetOf<String>()
        classDefForEach { classDef ->
            val type = classDef.type
            val name = type.substringAfterLast('/')
            if (type !in retainedClasses && name != "R;" && !name.startsWith("R$") &&
                (type in sdkClasses || sdkPrefixes.any { type.startsWith(it) })) types += type
        }
        check(types.size == 10964) { "Unexpected vomic SDK class count: ${types.size}" }
        check(removeClasses(types) == types.size)
    }
    finalize {
        val entries = listApkEntries().toSet()
        sdkFiles.filter { it in entries }.forEach { deleteResource(it) }
    }
}
