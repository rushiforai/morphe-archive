package com.example.patches.overlay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// 1. 定位 AppListFragment$2 (負責填入版本資訊與 app_desc)
private val portalDescFingerprint = fingerprint {
    strings("com.xerox.mobility.portal")
    custom { method, classDef ->
        classDef.type == "Lcom/xerox/mobility/portal/AppListFragment\$2;" &&
            method.name == "handleMessage"
    }
}

// 2. 定位 AppListFragment$ListAdapter.getView (負責載入列表圖示)
private val appListIconFingerprint = fingerprint {
    custom { method, classDef ->
        classDef.type == "Lcom/xerox/mobility/portal/AppListFragment\$ListAdapter;" &&
            method.name == "getView"
    }
}

// 資源 Patch：從現有路徑讀取 service_icon.png，寫入 APK 的 assets/service_icon.png
private val portalIconResourcePatch = resourcePatch {
    execute {
        val classLoader = object {}.javaClass.classLoader
        val inputStream = classLoader.getResourceAsStream("custom-overlay/res/drawable/service_icon.png")
            ?: classLoader.getResourceAsStream("/custom-overlay/res/drawable/service_icon.png")
            ?: throw IllegalStateException("找不到 custom-overlay/res/drawable/service_icon.png")

        val outFile = get("assets/service_icon.png")
        outFile.parentFile?.mkdirs()
        inputStream.use { input ->
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}


// 主 Patch：同時修改 text_app_desc 與中間「04.技術服務APP」圖示
@Suppress("unused")
val portalCustomPatch = bytecodePatch(
    name = "Portal Custom Desc & Icon",
    description = "修改側邊欄 App 描述文字與 04.技術服務APP 列表圖示",
) {
    compatibleWith(
        Compatibility(
            packageName = "com.xerox.mobility.portal",
            name = "台灣富士軟片資訊",
        )
    )
    dependsOn(portalIconResourcePatch)

    execute {
        // --- A. 覆蓋 AppInfo.getAppDesc() 填入的文字 ---
        portalDescFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val getAppDescIndex = instructions.indexOfFirst { inst ->
                inst.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((inst as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Lcom/xerox/mobility/portal/util/AppInfo;" &&
                            ref.name == "getAppDesc"
                    } == true
            }

            if (getAppDescIndex == -1) {
                throw IllegalStateException("在 AppListFragment$2 找不到 AppInfo.getAppDesc() 呼叫")
            }

            // 在 move-result-object v1 之後、setText(v1) 之前覆蓋 v1
            addInstructions(
                getAppDescIndex + 2,
                """
                    const-string v1, "我們一家都是人"
                """.trimIndent()
            )
        }

        // --- B. 覆蓋 04.技術服務APP 的圖示 ---
        appListIconFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val setBitmapIndex = instructions.indexOfFirst { inst ->
                inst.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((inst as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/widget/ImageView;" &&
                            ref.name == "setImageBitmap"
                    } == true
            }

            if (setBitmapIndex == -1) {
                throw IllegalStateException("在 ListAdapter.getView 找不到 setImageBitmap 呼叫")
            }

            // 在 setImageBitmap(v1) 之前，若 App 名稱以 "04." 開頭則改讀 assets/service_icon.png
            // 尾端將 v0 歸零 (const/4 v0, 0x0)，避免影響後方 getPackageInfo 的 null 判斷
            addInstructions(
                setBitmapIndex,
                """
                    invoke-virtual {p1}, Lcom/xerox/mobility/portal/util/AppInfo;->getAppName()Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :skip_service_icon
                    const-string v2, "04."
                    invoke-virtual {v0, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :skip_service_icon
                    invoke-virtual {p0}, Landroid/widget/ArrayAdapter;->getContext()Landroid/content/Context;
                    move-result-object v0
                    invoke-virtual {v0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;
                    move-result-object v0
                    const-string v2, "service_icon.png"
                    invoke-virtual {v0, v2}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;
                    move-result-object v0
                    invoke-static {v0}, Landroid/graphics/BitmapFactory;->decodeStream(Ljava/io/InputStream;)Landroid/graphics/Bitmap;
                    move-result-object v1
                    invoke-virtual {v0}, Ljava/io/InputStream;->close()V
                    :skip_service_icon
                    const/4 v0, 0x0
                """.trimIndent()
            )
        }
    }
}

