/*
 * Copyright 2026 Duy-D3v
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.smartlife

import app.fakh.patches.shared.register
import app.fakh.patches.smartlife.shared.Constants.COMPATIBILITY_SMARTLIFE
import app.fakh.patches.smartlife.shared.Constants.ROLLING_DOOR_WIDGET
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val RECORDER = "Lapp/fakh/extension/smartlife/RollingDoorRecorder;"
private const val WIDGET_PROVIDER = "app.fakh.extension.smartlife.RollingDoorWidgetProvider"
private const val CONFIG_ACTIVITY = "app.fakh.extension.smartlife.RollingDoorConfigActivity"
private const val CONTROLS_SERVICE = "app.fakh.extension.smartlife.RollingDoorControlsService"

private const val TUYA_BUSINESS = "Lcom/thingclips/smart/android/network/Business;"
private const val TUYA_API_PARAMS = "Lcom/thingclips/smart/android/network/ThingApiParams;"

private fun Document.addStringIfMissing(name: String, value: String) {
    val existing = getElementsByTagName("string")
    for (i in 0 until existing.length) {
        if ((existing.item(i) as Element).getAttribute("name") == name) return
    }
    documentElement.appendChild(
        createElement("string").also {
            it.setAttribute("name", name)
            it.textContent = value
        },
    )
}

@Suppress("unused")
val rollingDoorWidgetPatch = patch(
    name = "Rolling door widget",
    description = "Adds a 3-button Home & Lock Screen widget (Close / Pause / Open) and Android Lock Screen Device Controls for rolling doors that execute silently in the background without opening Smart Life.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SMARTLIFE)
    category("Feature")
    extendWith("extensions/extension.mpe")
    dependsOn(settingsSwitchesPatch)

    execute {
        register(ROLLING_DOOR_WIDGET)

        // 1. Strings
        document("res/values/strings.xml").use { xml ->
            xml.addStringIfMissing("fakh_door_widget_label", "Cửa cuốn (Rolling Door)")
            xml.addStringIfMissing("fakh_door_widget_desc", "Đóng / Dừng / Mở cửa cuốn trực tiếp không cần mở app")
        }

        // 2. Drawables (dark card + circular tactile buttons + vector icons matching Smart Life door UI)
        resourceFile("res/drawable/fakh_door_widget_bg.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#E61C1E22" />
    <corners android:radius="24dp" />
    <stroke android:width="1dp" android:color="#26FFFFFF" />
</shape>
""",
            )
        }

        resourceFile("res/drawable/fakh_door_btn_bg.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#4DFFFFFF">
    <item>
        <shape android:shape="oval">
            <solid android:color="#24FFFFFF" />
            <stroke android:width="1dp" android:color="#2EFFFFFF" />
        </shape>
    </item>
</ripple>
""",
            )
        }

        resourceFile("res/drawable/fakh_door_btn_open_bg.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#5510B981">
    <item>
        <shape android:shape="oval">
            <solid android:color="#2610B981" />
            <stroke android:width="1dp" android:color="#6610B981" />
        </shape>
    </item>
</ripple>
""",
            )
        }

        resourceFile("res/drawable/fakh_ic_door_close.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#F3F4F6"
        android:pathData="M12,15.5L6.5,9h11L12,15.5zM5,17.5h14v2H5v-2z" />
</vector>
""",
            )
        }

        resourceFile("res/drawable/fakh_ic_door_pause.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FBBF24"
        android:pathData="M7,5h3.5v14H7V5zM13.5,5H17v14h-3.5V5z" />
</vector>
""",
            )
        }

        resourceFile("res/drawable/fakh_ic_door_open.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#34D399"
        android:pathData="M5,4.5h14v2H5v-2zM12,8.5L17.5,15h-11L12,8.5z" />
</vector>
""",
            )
        }

        resourceFile("res/drawable/fakh_ic_door_shutter.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#34D399"
        android:pathData="M12,3L2,9v12h3v-9h14v9h3V9L12,3zM7,13h10v2H7v-2zM7,16.5h10v2H7v-2z" />
</vector>
""",
            )
        }

        resourceFile("res/drawable/fakh_ic_door_settings.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="18dp"
    android:height="18dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#9CA3AF"
        android:pathData="M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94s-0.02,-0.64 -0.07,-0.94l2.03,-1.58a0.49,0.49 0,0 0,0.12 -0.61l-1.92,-3.32a0.49,0.49 0,0 0,-0.59 -0.22l-2.39,0.96a7.03,7.03 0,0 0,-1.62 -0.94l-0.36,-2.54A0.484,0.484 0,0 0,13.92 2h-3.84a0.484,0.484 0,0 0,-0.48 0.41l-0.36,2.54c-0.59,0.24 -1.13,0.56 -1.62,0.94l-2.39,-0.96a0.48,0.48 0,0 0,-0.59 0.22L2.72,8.47a0.48,0.48 0,0 0,0.12 0.61l2.03,1.58c-0.05,0.3 -0.07,0.63 -0.07,0.94s0.02,0.64 0.07,0.94l-2.03,1.58a0.49,0.49 0,0 0,-0.12 0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.48,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32a0.49,0.49 0,0 0,-0.12 -0.61l-2.01,-1.58zM12,15.6A3.6,3.6 0,1 1,15.6 12,3.6 3.6,0 0,1 12,15.6z" />
</vector>
""",
            )
        }

        // 3. RemoteViews widget layout
        resourceFile("res/layout/fakh_door_widget.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/fakh_door_widget_bg"
    android:orientation="vertical"
    android:paddingStart="14dp"
    android:paddingTop="10dp"
    android:paddingEnd="14dp"
    android:paddingBottom="12dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <ImageView
            android:layout_width="18dp"
            android:layout_height="18dp"
            android:contentDescription="@null"
            android:src="@drawable/fakh_ic_door_shutter" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/fakh_door_title"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="Cửa Trước"
                android:textColor="#F9FAFB"
                android:textSize="14sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/fakh_door_status"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="1"
                android:text="Bấm ⚙ để ghi lệnh"
                android:textColor="#9CA3AF"
                android:textSize="11sp" />
        </LinearLayout>

        <ImageView
            android:id="@+id/fakh_door_settings"
            android:layout_width="36dp"
            android:layout_height="36dp"
            android:contentDescription="Cài đặt widget cửa cuốn"
            android:padding="9dp"
            android:src="@drawable/fakh_ic_door_settings" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_marginTop="8dp"
        android:layout_weight="1"
        android:gravity="center"
        android:orientation="horizontal">

        <LinearLayout
            android:id="@+id/fakh_btn_close"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical">

            <ImageView
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:background="@drawable/fakh_door_btn_bg"
                android:contentDescription="Đóng cửa"
                android:padding="12dp"
                android:src="@drawable/fakh_ic_door_close" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="Đóng"
                android:textColor="#E5E7EB"
                android:textSize="11sp" />
        </LinearLayout>

        <LinearLayout
            android:id="@+id/fakh_btn_pause"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical">

            <ImageView
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:background="@drawable/fakh_door_btn_bg"
                android:contentDescription="Dừng cửa"
                android:padding="12dp"
                android:src="@drawable/fakh_ic_door_pause" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="Dừng"
                android:textColor="#FDE68A"
                android:textSize="11sp" />
        </LinearLayout>

        <LinearLayout
            android:id="@+id/fakh_btn_open"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:gravity="center"
            android:orientation="vertical">

            <ImageView
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:background="@drawable/fakh_door_btn_open_bg"
                android:contentDescription="Mở cửa"
                android:padding="12dp"
                android:src="@drawable/fakh_ic_door_open" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:text="Mở"
                android:textColor="#A7F3D0"
                android:textSize="11sp" />
        </LinearLayout>
    </LinearLayout>
</LinearLayout>
""",
            )
        }

        // 4. AppWidgetProvider metadata (supports Home Screen & Keyguard/Lock Screen + reconfigurable)
        resourceFile("res/xml/fakh_door_widget_info.xml").apply {
            parentFile.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:configure="$CONFIG_ACTIVITY"
    android:description="@string/fakh_door_widget_desc"
    android:initialLayout="@layout/fakh_door_widget"
    android:minHeight="110dp"
    android:minResizeHeight="96dp"
    android:minResizeWidth="180dp"
    android:minWidth="220dp"
    android:resizeMode="horizontal|vertical"
    android:targetCellHeight="2"
    android:targetCellWidth="4"
    android:updatePeriodMillis="0"
    android:widgetCategory="home_screen|keyguard"
    android:widgetFeatures="reconfigurable|configuration_optional" />
""",
            )
        }

        // 5. Register widget receiver, config activity, and Android 11+ Lock Screen ControlsProviderService
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0)

            val receiver = manifest.createElement("receiver").apply {
                setAttribute("android:name", WIDGET_PROVIDER)
                setAttribute("android:exported", "true")
                setAttribute("android:label", "@string/fakh_door_widget_label")
                appendChild(
                    manifest.createElement("intent-filter").apply {
                        appendChild(
                            manifest.createElement("action").apply {
                                setAttribute("android:name", "android.appwidget.action.APPWIDGET_UPDATE")
                            },
                        )
                    },
                )
                appendChild(
                    manifest.createElement("meta-data").apply {
                        setAttribute("android:name", "android.appwidget.provider")
                        setAttribute("android:resource", "@xml/fakh_door_widget_info")
                    },
                )
            }
            app.appendChild(receiver)

            val configActivity = manifest.createElement("activity").apply {
                setAttribute("android:name", CONFIG_ACTIVITY)
                setAttribute("android:exported", "true")
                setAttribute("android:theme", "@style/Default_Public_Theme")
                appendChild(
                    manifest.createElement("intent-filter").apply {
                        appendChild(
                            manifest.createElement("action").apply {
                                setAttribute("android:name", "android.appwidget.action.APPWIDGET_CONFIGURE")
                            },
                        )
                    },
                )
            }
            app.appendChild(configActivity)

            val controlsService = manifest.createElement("service").apply {
                setAttribute("android:name", CONTROLS_SERVICE)
                setAttribute("android:exported", "true")
                setAttribute("android:label", "@string/fakh_door_widget_label")
                setAttribute("android:permission", "android.permission.BIND_CONTROLS")
                appendChild(
                    manifest.createElement("intent-filter").apply {
                        appendChild(
                            manifest.createElement("action").apply {
                                setAttribute("android:name", "android.service.controls.ControlsProviderService")
                            },
                        )
                    },
                )
            }
            app.appendChild(controlsService)
        }

        // 6. Bytecode hooks for "Learn once" command recorder (both publishDps & Business.asyncRequest)
        var hookedBusiness = 0
        var hookedDps = 0
        classDefForEach { classDef ->
            val type = classDef.type
            if (type == TUYA_BUSINESS) {
                mutableClassDefBy(classDef).methods.forEach { method ->
                    val params = method.parameterTypes.map(CharSequence::toString)
                    val isInstance = !AccessFlags.STATIC.isSet(method.accessFlags)
                    val isAsync = isInstance && method.name == "asyncRequest" && method.returnType == "V" &&
                        method.implementation != null &&
                        (params == listOf(TUYA_API_PARAMS) || (params.size >= 2 && params[0] == TUYA_API_PARAMS))
                    if (isAsync) {
                        method.addInstructions(
                            0,
                            "invoke-static/range { p1 .. p1 }, $RECORDER->onBusinessRequest(Ljava/lang/Object;)V",
                        )
                        hookedBusiness++
                    }
                }
            } else if (type.startsWith("Lcom/thingclips/") || type.startsWith("Lcom/tuya/")) {
                val hasPublishDps = classDef.methods.any { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.name == "publishDps" && m.returnType == "V" && m.implementation != null &&
                        m.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;"
                }
                if (hasPublishDps) {
                    mutableClassDefBy(classDef).methods.forEach { method ->
                        if (!AccessFlags.STATIC.isSet(method.accessFlags) &&
                            method.name == "publishDps" && method.returnType == "V" && method.implementation != null &&
                            method.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;"
                        ) {
                            method.addInstructions(
                                0,
                                "invoke-static/range { p0 .. p1 }, $RECORDER->onPublishDps(Ljava/lang/Object;Ljava/lang/String;)V",
                            )
                            hookedDps++
                        }
                    }
                }
            }
        }
        if (hookedBusiness == 0 && hookedDps == 0) {
            throw PatchException("Rolling door widget: could not locate publishDps or Business.asyncRequest in target APK")
        }
    }
}
