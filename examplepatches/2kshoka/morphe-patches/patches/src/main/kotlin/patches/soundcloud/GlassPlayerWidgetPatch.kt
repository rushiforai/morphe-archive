package patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.io.File
import patches.shared.uniqueMatch

private const val WIDGET_PKG = "Lcom/soundcloud/android/playback/widget/"
private const val PRESENTER = "${WIDGET_PKG}PlayerWidgetPresenter;"
private const val BUILDER = "${WIDGET_PKG}PlayerWidgetRemoteViewsBuilder;"
private const val WIDGET_ITEM = "${WIDGET_PKG}WidgetItem;"
private const val WIDGET_TRACK = "${WIDGET_PKG}WidgetItem\$Track;"
private const val PROVIDER = "${WIDGET_PKG}service/PlayerAppWidgetProvider;"
private const val GLASS_WIDGET = "Lnl/johninnl/soundcloud/GlassPlayerWidget;"

private val WIDGET_PLAYER_LAYOUT_XML = """<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@id/widget_body"
    android:theme="@style/Theme.AppWidget.AppWidgetContainer"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:clipChildren="false"
    android:contentDescription="@string/widget_touch_to_open">

    <ImageView
        android:id="@+id/morphe_widget_bg"
        android:src="@drawable/morphe_widget_glass_fallback"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:importantForAccessibility="no"
        android:scaleType="fitXY" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clipChildren="false"
        android:clipToPadding="false"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="12dp"
        android:paddingTop="7dp"
        android:paddingEnd="8dp"
        android:paddingBottom="7dp">

        <ViewFlipper
            android:id="@+id/morphe_appear_art"
            android:layout_width="@dimen/placeholder_64"
            android:layout_height="@dimen/placeholder_64"
            android:layout_marginEnd="12dp"
            android:clipChildren="false"
            android:inAnimation="@anim/morphe_appear_art">

            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:clipChildren="false">

                <ViewFlipper
                    android:id="@+id/morphe_art_next"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:clipChildren="false"
                    android:inAnimation="@anim/morphe_art_next_in"
                    android:outAnimation="@anim/morphe_art_next_out">

                    <ImageView
                        android:id="@+id/morphe_art_n0"
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:importantForAccessibility="no"
                        android:scaleType="fitXY"
                        android:src="@drawable/morphe_widget_art_fallback" />

                    <ImageView
                        android:id="@+id/morphe_art_n1"
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:importantForAccessibility="no"
                        android:scaleType="fitXY"
                        android:src="@drawable/morphe_widget_art_fallback" />
                </ViewFlipper>

                <ViewFlipper
                    android:id="@+id/morphe_art_prev"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:clipChildren="false"
                    android:inAnimation="@anim/morphe_art_prev_in"
                    android:outAnimation="@anim/morphe_art_prev_out"
                    android:visibility="gone">

                    <ImageView
                        android:id="@+id/morphe_art_p0"
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:importantForAccessibility="no"
                        android:scaleType="fitXY"
                        android:src="@drawable/morphe_widget_art_fallback" />

                    <ImageView
                        android:id="@+id/morphe_art_p1"
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:importantForAccessibility="no"
                        android:scaleType="fitXY"
                        android:src="@drawable/morphe_widget_art_fallback" />
                </ViewFlipper>

                <ImageView
                    android:id="@id/icon"
                    android:layout_width="1dp"
                    android:layout_height="1dp"
                    android:importantForAccessibility="no"
                    android:visibility="gone" />
            </FrameLayout>
        </ViewFlipper>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:gravity="center_vertical"
            android:orientation="vertical">

            <ViewFlipper
                android:id="@+id/morphe_appear_text"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:inAnimation="@anim/morphe_appear_text">

                <LinearLayout
                    android:id="@id/text_layout"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingBottom="2dp">

                    <TextView
                        android:id="@id/title_txt"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:focusable="true"
                        android:fontFamily="sans-serif-medium"
                        android:maxLines="1"
                        android:maxWidth="150dp"
                        android:singleLine="true"
                        android:textColor="#FFF7F9FC"
                        android:textSize="13.5sp" />

                    <TextView
                        android:id="@id/separator_txt"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="5dp"
                        android:layout_marginEnd="5dp"
                        android:text="@string/bullet"
                        android:textColor="#80FFFFFF"
                        android:textSize="13sp"
                        android:visibility="gone" />

                    <TextView
                        android:id="@id/user_txt"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:ellipsize="end"
                        android:focusable="true"
                        android:fontFamily="sans-serif"
                        android:maxLines="1"
                        android:singleLine="true"
                        android:textColor="#FFC3CCDA"
                        android:textSize="13sp"
                        android:visibility="gone" />
                </LinearLayout>
            </ViewFlipper>

            <LinearLayout
                android:id="@id/button_layout"
                android:layout_width="match_parent"
                android:layout_height="48dp"
                android:clipChildren="false"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <FrameLayout
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:clipChildren="false">

                    <ImageButton
                        android:id="@id/prev"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:layout_gravity="center"
                        android:background="@null"
                        android:contentDescription="@string/accessibility_previous"
                        android:padding="5dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/morphe_btn_prev"
                        android:stateListAnimator="@anim/morphe_press_nudge_prev" />
                </FrameLayout>

                <FrameLayout
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:clipChildren="false">

                    <ViewFlipper
                        android:id="@+id/morphe_play_flipper"
                        android:layout_width="48dp"
                        android:layout_height="48dp"
                        android:layout_gravity="center"
                        android:inAnimation="@anim/morphe_icon_in"
                        android:outAnimation="@anim/morphe_icon_out">

                        <ImageView
                            android:id="@+id/morphe_play_icon_play"
                            android:layout_width="match_parent"
                            android:layout_height="match_parent"
                            android:importantForAccessibility="no"
                            android:padding="4dp"
                            android:scaleType="fitCenter"
                            android:src="@drawable/morphe_ic_play" />

                        <ImageView
                            android:id="@+id/morphe_play_icon_pause"
                            android:layout_width="match_parent"
                            android:layout_height="match_parent"
                            android:importantForAccessibility="no"
                            android:padding="4dp"
                            android:scaleType="fitCenter"
                            android:src="@drawable/morphe_ic_pause" />
                    </ViewFlipper>

                    <ImageButton
                        android:id="@id/toggle_playback"
                        android:layout_width="48dp"
                        android:layout_height="48dp"
                        android:layout_gravity="center"
                        android:background="@null"
                        android:contentDescription="@string/accessibility_play"
                        android:padding="4dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/morphe_press_play"
                        android:stateListAnimator="@null" />
                </FrameLayout>

                <FrameLayout
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:clipChildren="false">

                    <ImageButton
                        android:id="@id/next"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:layout_gravity="center"
                        android:background="@null"
                        android:contentDescription="@string/accessibility_next"
                        android:padding="5dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/morphe_btn_next"
                        android:stateListAnimator="@anim/morphe_press_nudge_next" />
                </FrameLayout>

                <ImageView
                    android:id="@+id/morphe_widget_divider"
                    android:layout_width="1dp"
                    android:layout_height="22dp"
                    android:layout_marginStart="2dp"
                    android:layout_marginEnd="2dp"
                    android:importantForAccessibility="no"
                    android:src="@drawable/morphe_widget_divider" />

                <FrameLayout
                    android:layout_width="0dp"
                    android:layout_height="match_parent"
                    android:layout_weight="1"
                    android:clipChildren="false">

                    <ViewFlipper
                        android:id="@+id/morphe_like_flipper"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:layout_gravity="center"
                        android:inAnimation="@anim/morphe_heart_in"
                        android:outAnimation="@anim/morphe_heart_out">

                        <ImageView
                            android:id="@+id/morphe_like_off"
                            android:layout_width="match_parent"
                            android:layout_height="match_parent"
                            android:importantForAccessibility="no"
                            android:padding="6dp"
                            android:scaleType="fitCenter"
                            android:src="@drawable/morphe_ic_heart" />

                        <ImageView
                            android:id="@+id/morphe_like_on"
                            android:layout_width="match_parent"
                            android:layout_height="match_parent"
                            android:importantForAccessibility="no"
                            android:padding="6dp"
                            android:scaleType="fitCenter"
                            android:src="@drawable/morphe_ic_heart_active" />
                    </ViewFlipper>

                    <ImageButton
                        android:id="@id/btn_like"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:layout_gravity="center"
                        android:background="@null"
                        android:contentDescription="@string/accessibility_like_action"
                        android:padding="6dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/morphe_press_heart"
                        android:stateListAnimator="@anim/morphe_press_bounce" />
                </FrameLayout>
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</RelativeLayout>
""".trimIndent()
private val WIDGET_EMPTY_LAYOUT_XML = """<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@id/empty_view"
    android:theme="@style/Theme.AppWidget.AppWidgetContainer"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ImageView
        android:id="@+id/morphe_widget_empty_bg"
        android:src="@drawable/morphe_widget_glass_fallback"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:importantForAccessibility="no"
        android:scaleType="fitXY" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="12dp"
        android:paddingTop="8dp"
        android:paddingEnd="16dp"
        android:paddingBottom="8dp">

        <ImageView
            android:id="@id/logo"
            android:layout_width="@dimen/placeholder_64"
            android:layout_height="@dimen/placeholder_64"
            android:layout_marginEnd="14dp"
            android:importantForAccessibility="no"
            android:scaleType="fitXY"
            android:src="@drawable/morphe_widget_art_fallback" />

        <TextView
            android:id="@id/text_prompt"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:ellipsize="end"
            android:fontFamily="sans-serif-medium"
            android:maxLines="1"
            android:text="@string/widget_touch_to_open"
            android:textColor="#FFF5F7FA"
            android:textSize="15sp" />
    </LinearLayout>
</RelativeLayout>
""".trimIndent()
private val RES_FILES: Map<String, String> = mapOf(
    "drawable/morphe_widget_glass_fallback.xml" to """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="26dp" />
    <gradient
        android:angle="315"
        android:startColor="#D81B2130"
        android:centerColor="#D8141822"
        android:endColor="#D81B182C" />
    <stroke android:width="0.7dp" android:color="#30FFFFFF" />
</shape>
""".trimIndent(),
    "drawable/morphe_widget_art_fallback.xml" to """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="14dp" />
    <solid android:color="#CC1D2230" />
    <stroke android:width="0.8dp" android:color="#2EFFFFFF" />
</shape>
""".trimIndent(),
    "drawable/morphe_clear.xml" to """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#00000000" />
</shape>
""".trimIndent(),
    "drawable/morphe_widget_divider.xml" to """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="#00FFFFFF"
        android:centerColor="#55FFFFFF"
        android:endColor="#00FFFFFF" />
</shape>
""".trimIndent(),
    "drawable/morphe_ic_play.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF" android:pathData="M9.16,5.54A1.3,1.3 0 0 0 7.2,6.67L7.2,17.33A1.3,1.3 0 0 0 9.16,18.46L18.28,13.12A1.3,1.3 0 0 0 18.28,10.88Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_play_glow.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#1FFFFFFF"
        android:strokeColor="#1FFFFFFF"
        android:strokeWidth="5.0"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M9.16,5.54A1.3,1.3 0 0 0 7.2,6.67L7.2,17.33A1.3,1.3 0 0 0 9.16,18.46L18.28,13.12A1.3,1.3 0 0 0 18.28,10.88Z" />
    <path
        android:fillColor="#40FFFFFF"
        android:strokeColor="#40FFFFFF"
        android:strokeWidth="3.0"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M9.16,5.54A1.3,1.3 0 0 0 7.2,6.67L7.2,17.33A1.3,1.3 0 0 0 9.16,18.46L18.28,13.12A1.3,1.3 0 0 0 18.28,10.88Z" />
    <path android:fillColor="#FFFFFFFF" android:pathData="M9.16,5.54A1.3,1.3 0 0 0 7.2,6.67L7.2,17.33A1.3,1.3 0 0 0 9.16,18.46L18.28,13.12A1.3,1.3 0 0 0 18.28,10.88Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_pause.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF" android:pathData="M5.8,6A1.2,1.2 0 0 1 7,4.8L8.8,4.8A1.2,1.2 0 0 1 10,6L10,18A1.2,1.2 0 0 1 8.8,19.2L7,19.2A1.2,1.2 0 0 1 5.8,18ZM14,6A1.2,1.2 0 0 1 15.2,4.8L17,4.8A1.2,1.2 0 0 1 18.2,6L18.2,18A1.2,1.2 0 0 1 17,19.2L15.2,19.2A1.2,1.2 0 0 1 14,18Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_pause_glow.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#1FFFFFFF"
        android:strokeColor="#1FFFFFFF"
        android:strokeWidth="5.0"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M5.8,6A1.2,1.2 0 0 1 7,4.8L8.8,4.8A1.2,1.2 0 0 1 10,6L10,18A1.2,1.2 0 0 1 8.8,19.2L7,19.2A1.2,1.2 0 0 1 5.8,18ZM14,6A1.2,1.2 0 0 1 15.2,4.8L17,4.8A1.2,1.2 0 0 1 18.2,6L18.2,18A1.2,1.2 0 0 1 17,19.2L15.2,19.2A1.2,1.2 0 0 1 14,18Z" />
    <path
        android:fillColor="#40FFFFFF"
        android:strokeColor="#40FFFFFF"
        android:strokeWidth="3.0"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M5.8,6A1.2,1.2 0 0 1 7,4.8L8.8,4.8A1.2,1.2 0 0 1 10,6L10,18A1.2,1.2 0 0 1 8.8,19.2L7,19.2A1.2,1.2 0 0 1 5.8,18ZM14,6A1.2,1.2 0 0 1 15.2,4.8L17,4.8A1.2,1.2 0 0 1 18.2,6L18.2,18A1.2,1.2 0 0 1 17,19.2L15.2,19.2A1.2,1.2 0 0 1 14,18Z" />
    <path android:fillColor="#FFFFFFFF" android:pathData="M5.8,6A1.2,1.2 0 0 1 7,4.8L8.8,4.8A1.2,1.2 0 0 1 10,6L10,18A1.2,1.2 0 0 1 8.8,19.2L7,19.2A1.2,1.2 0 0 1 5.8,18ZM14,6A1.2,1.2 0 0 1 15.2,4.8L17,4.8A1.2,1.2 0 0 1 18.2,6L18.2,18A1.2,1.2 0 0 1 17,19.2L15.2,19.2A1.2,1.2 0 0 1 14,18Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_prev.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF" android:pathData="M4.8,5.9A0.9,0.9 0 0 1 5.7,5L6.3,5A0.9,0.9 0 0 1 7.2,5.9L7.2,18.1A0.9,0.9 0 0 1 6.3,19L5.7,19A0.9,0.9 0 0 1 4.8,18.1ZM17.34,6.23A1.2,1.2 0 0 1 19.2,7.23L19.2,16.77A1.2,1.2 0 0 1 17.34,17.77L10.12,13A1.2,1.2 0 0 1 10.12,11Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_prev_glow.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#1FFFFFFF"
        android:strokeColor="#1FFFFFFF"
        android:strokeWidth="5.0"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M4.8,5.9A0.9,0.9 0 0 1 5.7,5L6.3,5A0.9,0.9 0 0 1 7.2,5.9L7.2,18.1A0.9,0.9 0 0 1 6.3,19L5.7,19A0.9,0.9 0 0 1 4.8,18.1ZM17.34,6.23A1.2,1.2 0 0 1 19.2,7.23L19.2,16.77A1.2,1.2 0 0 1 17.34,17.77L10.12,13A1.2,1.2 0 0 1 10.12,11Z" />
    <path
        android:fillColor="#40FFFFFF"
        android:strokeColor="#40FFFFFF"
        android:strokeWidth="3.0"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M4.8,5.9A0.9,0.9 0 0 1 5.7,5L6.3,5A0.9,0.9 0 0 1 7.2,5.9L7.2,18.1A0.9,0.9 0 0 1 6.3,19L5.7,19A0.9,0.9 0 0 1 4.8,18.1ZM17.34,6.23A1.2,1.2 0 0 1 19.2,7.23L19.2,16.77A1.2,1.2 0 0 1 17.34,17.77L10.12,13A1.2,1.2 0 0 1 10.12,11Z" />
    <path android:fillColor="#FFFFFFFF" android:pathData="M4.8,5.9A0.9,0.9 0 0 1 5.7,5L6.3,5A0.9,0.9 0 0 1 7.2,5.9L7.2,18.1A0.9,0.9 0 0 1 6.3,19L5.7,19A0.9,0.9 0 0 1 4.8,18.1ZM17.34,6.23A1.2,1.2 0 0 1 19.2,7.23L19.2,16.77A1.2,1.2 0 0 1 17.34,17.77L10.12,13A1.2,1.2 0 0 1 10.12,11Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_next.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF" android:pathData="M16.8,5.9A0.9,0.9 0 0 1 17.7,5L18.3,5A0.9,0.9 0 0 1 19.2,5.9L19.2,18.1A0.9,0.9 0 0 1 18.3,19L17.7,19A0.9,0.9 0 0 1 16.8,18.1ZM6.66,6.23A1.2,1.2 0 0 0 4.8,7.23L4.8,16.77A1.2,1.2 0 0 0 6.66,17.77L13.88,13A1.2,1.2 0 0 0 13.88,11Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_next_glow.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#1FFFFFFF"
        android:strokeColor="#1FFFFFFF"
        android:strokeWidth="5.0"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M16.8,5.9A0.9,0.9 0 0 1 17.7,5L18.3,5A0.9,0.9 0 0 1 19.2,5.9L19.2,18.1A0.9,0.9 0 0 1 18.3,19L17.7,19A0.9,0.9 0 0 1 16.8,18.1ZM6.66,6.23A1.2,1.2 0 0 0 4.8,7.23L4.8,16.77A1.2,1.2 0 0 0 6.66,17.77L13.88,13A1.2,1.2 0 0 0 13.88,11Z" />
    <path
        android:fillColor="#40FFFFFF"
        android:strokeColor="#40FFFFFF"
        android:strokeWidth="3.0"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M16.8,5.9A0.9,0.9 0 0 1 17.7,5L18.3,5A0.9,0.9 0 0 1 19.2,5.9L19.2,18.1A0.9,0.9 0 0 1 18.3,19L17.7,19A0.9,0.9 0 0 1 16.8,18.1ZM6.66,6.23A1.2,1.2 0 0 0 4.8,7.23L4.8,16.77A1.2,1.2 0 0 0 6.66,17.77L13.88,13A1.2,1.2 0 0 0 13.88,11Z" />
    <path android:fillColor="#FFFFFFFF" android:pathData="M16.8,5.9A0.9,0.9 0 0 1 17.7,5L18.3,5A0.9,0.9 0 0 1 19.2,5.9L19.2,18.1A0.9,0.9 0 0 1 18.3,19L17.7,19A0.9,0.9 0 0 1 16.8,18.1ZM6.66,6.23A1.2,1.2 0 0 0 4.8,7.23L4.8,16.77A1.2,1.2 0 0 0 6.66,17.77L13.88,13A1.2,1.2 0 0 0 13.88,11Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_heart.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:strokeColor="#FFFFFFFF"
        android:strokeWidth="1.9"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M12,20C10.6,19 4,14.6 4,9.4C4,6.5 6.1,4.5 8.5,4.5C10,4.5 11.3,5.3 12,6.6C12.7,5.3 14,4.5 15.5,4.5C17.9,4.5 20,6.5 20,9.4C20,14.6 13.4,19 12,20Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_heart_active.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:strokeColor="#FFFFFFFF"
        android:strokeWidth="1.2"
        android:strokeLineJoin="round"
        android:pathData="M12,20C10.6,19 4,14.6 4,9.4C4,6.5 6.1,4.5 8.5,4.5C10,4.5 11.3,5.3 12,6.6C12.7,5.3 14,4.5 15.5,4.5C17.9,4.5 20,6.5 20,9.4C20,14.6 13.4,19 12,20Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_ic_heart_press.xml" to """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path
        android:fillColor="#1FFFFFFF"
        android:strokeColor="#1FFFFFFF"
        android:strokeWidth="4.4"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M12,20C10.6,19 4,14.6 4,9.4C4,6.5 6.1,4.5 8.5,4.5C10,4.5 11.3,5.3 12,6.6C12.7,5.3 14,4.5 15.5,4.5C17.9,4.5 20,6.5 20,9.4C20,14.6 13.4,19 12,20Z" />
    <path
        android:fillColor="#38FFFFFF"
        android:strokeColor="#38FFFFFF"
        android:strokeWidth="2.8"
        android:strokeLineJoin="round"
        android:strokeLineCap="round"
        android:pathData="M12,20C10.6,19 4,14.6 4,9.4C4,6.5 6.1,4.5 8.5,4.5C10,4.5 11.3,5.3 12,6.6C12.7,5.3 14,4.5 15.5,4.5C17.9,4.5 20,6.5 20,9.4C20,14.6 13.4,19 12,20Z" />
    <path
        android:fillColor="#99FFFFFF"
        android:strokeColor="#99FFFFFF"
        android:strokeWidth="1.2"
        android:strokeLineJoin="round"
        android:pathData="M12,20C10.6,19 4,14.6 4,9.4C4,6.5 6.1,4.5 8.5,4.5C10,4.5 11.3,5.3 12,6.6C12.7,5.3 14,4.5 15.5,4.5C17.9,4.5 20,6.5 20,9.4C20,14.6 13.4,19 12,20Z" />
</vector>
""".trimIndent(),
    "drawable/morphe_btn_prev.xml" to """<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true" android:drawable="@drawable/morphe_ic_prev_glow" />
    <item android:drawable="@drawable/morphe_ic_prev" />
</selector>
""".trimIndent(),
    "drawable/morphe_btn_next.xml" to """<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true" android:drawable="@drawable/morphe_ic_next_glow" />
    <item android:drawable="@drawable/morphe_ic_next" />
</selector>
""".trimIndent(),
    "drawable/morphe_press_play.xml" to """<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true" android:drawable="@drawable/morphe_ic_play_glow" />
    <item android:drawable="@drawable/morphe_clear" />
</selector>
""".trimIndent(),
    "drawable/morphe_press_pause.xml" to """<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true" android:drawable="@drawable/morphe_ic_pause_glow" />
    <item android:drawable="@drawable/morphe_clear" />
</selector>
""".trimIndent(),
    "drawable/morphe_press_heart.xml" to """<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true" android:drawable="@drawable/morphe_ic_heart_press" />
    <item android:drawable="@drawable/morphe_clear" />
</selector>
""".trimIndent(),
    "anim/morphe_art_next_in.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <translate
        android:fromXDelta="35%"
        android:toXDelta="0%"
        android:duration="380"
        android:interpolator="@android:interpolator/decelerate_cubic" />
    <alpha
        android:fromAlpha="0.0"
        android:toAlpha="1.0"
        android:duration="300"
        android:startOffset="40"
        android:interpolator="@android:interpolator/decelerate_quad" />
</set>
""".trimIndent(),
    "anim/morphe_art_next_out.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <translate
        android:fromXDelta="0%"
        android:toXDelta="-35%"
        android:duration="320"
        android:interpolator="@android:interpolator/accelerate_decelerate" />
    <alpha
        android:fromAlpha="1.0"
        android:toAlpha="0.0"
        android:duration="220"
        android:interpolator="@android:interpolator/accelerate_quad" />
</set>
""".trimIndent(),
    "anim/morphe_art_prev_in.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <translate
        android:fromXDelta="-35%"
        android:toXDelta="0%"
        android:duration="380"
        android:interpolator="@android:interpolator/decelerate_cubic" />
    <alpha
        android:fromAlpha="0.0"
        android:toAlpha="1.0"
        android:duration="300"
        android:startOffset="40"
        android:interpolator="@android:interpolator/decelerate_quad" />
</set>
""".trimIndent(),
    "anim/morphe_art_prev_out.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <translate
        android:fromXDelta="0%"
        android:toXDelta="35%"
        android:duration="320"
        android:interpolator="@android:interpolator/accelerate_decelerate" />
    <alpha
        android:fromAlpha="1.0"
        android:toAlpha="0.0"
        android:duration="220"
        android:interpolator="@android:interpolator/accelerate_quad" />
</set>
""".trimIndent(),
    "anim/morphe_icon_out.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <alpha
        android:fromAlpha="1.0"
        android:toAlpha="0.0"
        android:duration="120"
        android:interpolator="@android:interpolator/accelerate_quad" />
    <scale
        android:fromXScale="1.0"
        android:toXScale="0.82"
        android:fromYScale="1.0"
        android:toYScale="0.82"
        android:pivotX="50%"
        android:pivotY="50%"
        android:duration="120"
        android:interpolator="@android:interpolator/accelerate_quad" />
</set>
""".trimIndent(),
    "anim/morphe_icon_in.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <alpha
        android:fromAlpha="0.0"
        android:toAlpha="1.0"
        android:duration="200"
        android:startOffset="100"
        android:interpolator="@android:interpolator/decelerate_quad" />
    <scale
        android:fromXScale="0.82"
        android:toXScale="1.0"
        android:fromYScale="0.82"
        android:toYScale="1.0"
        android:pivotX="50%"
        android:pivotY="50%"
        android:duration="240"
        android:startOffset="100"
        android:interpolator="@android:interpolator/decelerate_cubic" />
</set>
""".trimIndent(),
    "anim/morphe_heart_out.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <alpha
        android:fromAlpha="1.0"
        android:toAlpha="0.0"
        android:duration="120"
        android:interpolator="@android:interpolator/accelerate_quad" />
    <scale
        android:fromXScale="1.0"
        android:toXScale="0.7"
        android:fromYScale="1.0"
        android:toYScale="0.7"
        android:pivotX="50%"
        android:pivotY="50%"
        android:duration="120"
        android:interpolator="@android:interpolator/accelerate_quad" />
</set>
""".trimIndent(),
    "anim/morphe_heart_in.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <alpha
        android:fromAlpha="0.0"
        android:toAlpha="1.0"
        android:duration="200"
        android:startOffset="90"
        android:interpolator="@android:interpolator/decelerate_quad" />
    <scale
        android:fromXScale="0.5"
        android:toXScale="1.0"
        android:fromYScale="0.5"
        android:toYScale="1.0"
        android:pivotX="50%"
        android:pivotY="50%"
        android:duration="320"
        android:startOffset="90"
        android:interpolator="@android:interpolator/overshoot" />
</set>
""".trimIndent(),
    "anim/morphe_appear_art.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <alpha
        android:fromAlpha="0.0"
        android:toAlpha="1.0"
        android:duration="420"
        android:interpolator="@android:interpolator/decelerate_quad" />
    <scale
        android:fromXScale="0.82"
        android:toXScale="1.0"
        android:fromYScale="0.82"
        android:toYScale="1.0"
        android:pivotX="50%"
        android:pivotY="50%"
        android:duration="480"
        android:interpolator="@android:interpolator/decelerate_cubic" />
</set>
""".trimIndent(),
    "anim/morphe_appear_text.xml" to """<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:shareInterpolator="false">
    <alpha
        android:fromAlpha="0.0"
        android:toAlpha="1.0"
        android:duration="420"
        android:startOffset="180"
        android:interpolator="@android:interpolator/decelerate_quad" />
    <scale
        android:fromXScale="0.96"
        android:toXScale="1.0"
        android:fromYScale="0.96"
        android:toYScale="1.0"
        android:pivotX="0%"
        android:pivotY="50%"
        android:duration="420"
        android:startOffset="180"
        android:interpolator="@android:interpolator/decelerate_cubic" />
</set>
""".trimIndent(),
    "anim/morphe_press_nudge_next.xml" to """<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <objectAnimator
            android:propertyName="translationX"
            android:valueTo="-5dp"
            android:valueType="floatType"
            android:duration="90"
            android:interpolator="@android:interpolator/decelerate_quad" />
    </item>
    <item>
        <objectAnimator
            android:propertyName="translationX"
            android:valueTo="0"
            android:valueType="floatType"
            android:duration="260"
            android:interpolator="@android:interpolator/overshoot" />
    </item>
</selector>
""".trimIndent(),
    "anim/morphe_press_nudge_prev.xml" to """<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <objectAnimator
            android:propertyName="translationX"
            android:valueTo="5dp"
            android:valueType="floatType"
            android:duration="90"
            android:interpolator="@android:interpolator/decelerate_quad" />
    </item>
    <item>
        <objectAnimator
            android:propertyName="translationX"
            android:valueTo="0"
            android:valueType="floatType"
            android:duration="260"
            android:interpolator="@android:interpolator/overshoot" />
    </item>
</selector>
""".trimIndent(),
    "anim/morphe_press_bounce.xml" to """<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <set android:ordering="together">
            <objectAnimator
                android:propertyName="scaleX"
                android:valueTo="1.3"
                android:valueType="floatType"
                android:duration="120"
                android:interpolator="@android:interpolator/decelerate_quad" />
            <objectAnimator
                android:propertyName="scaleY"
                android:valueTo="1.3"
                android:valueType="floatType"
                android:duration="120"
                android:interpolator="@android:interpolator/decelerate_quad" />
        </set>
    </item>
    <item>
        <set android:ordering="together">
            <objectAnimator
                android:propertyName="scaleX"
                android:valueTo="1"
                android:valueType="floatType"
                android:duration="420"
                android:interpolator="@android:interpolator/bounce" />
            <objectAnimator
                android:propertyName="scaleY"
                android:valueTo="1"
                android:valueType="floatType"
                android:duration="420"
                android:interpolator="@android:interpolator/bounce" />
        </set>
    </item>
</selector>
""".trimIndent(),
)

internal val glassPlayerWidgetResourcePatch = resourcePatch {
    dependsOn(originalInput)
    execute {
        val playerLayoutPath = "res/layout/widget_player.xml"
        if (!get(playerLayoutPath).isFile) {
            throw PatchException("SoundCloud $playerLayoutPath not found")
        }
        get(playerLayoutPath, false).writeText(WIDGET_PLAYER_LAYOUT_XML)

        val emptyLayoutPath = "res/layout/widget_empty_player.xml"
        if (get(emptyLayoutPath).isFile) {
            get(emptyLayoutPath, false).writeText(WIDGET_EMPTY_LAYOUT_XML)
        }

        // Qualified variants (layout-v31, layout-land, ...) would otherwise keep the stock look on some devices.
        get("res", false).listFiles()
            ?.filter { it.isDirectory && it.name.startsWith("layout-") }
            ?.forEach { dir ->
                val player = File(dir, "widget_player.xml")
                if (player.isFile) player.writeText(WIDGET_PLAYER_LAYOUT_XML)
                val empty = File(dir, "widget_empty_player.xml")
                if (empty.isFile) empty.writeText(WIDGET_EMPTY_LAYOUT_XML)
            }

        for ((path, xml) in RES_FILES) {
            val out = get("res/$path", false)
            out.parentFile.mkdirs()
            out.writeText(xml)
        }
    }
}

@Suppress("unused")
val glassPlayerWidgetPatch = bytecodePatch(
    name = "Glass player widget",
    description = "Redesigns SoundCloud's home screen player widget with dark glassmorphism, rounded artwork, minimalist controls, and adaptive colors extracted from the current track cover.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(originalInput, glassPlayerWidgetResourcePatch)
    extendWith("extensions/soundcloud.mpe")

    execute {
        val presenterClass = classDefBy(PRESENTER)
        val ctxField = presenterClass.fields.singleOrNull { it.type == "Landroid/content/Context;" }?.name
            ?: throw PatchException("SoundCloud PlayerWidgetPresenter Context field changed")
        val mgrField = presenterClass.fields.singleOrNull { it.type == "Landroid/appwidget/AppWidgetManager;" }?.name
            ?: throw PatchException("SoundCloud PlayerWidgetPresenter AppWidgetManager field changed")
        val itemField = presenterClass.fields.singleOrNull { it.type == WIDGET_ITEM }?.name
            ?: throw PatchException("SoundCloud PlayerWidgetPresenter WidgetItem field changed")
        val builderField = presenterClass.fields.singleOrNull { it.type == BUILDER }?.name
            ?: throw PatchException("SoundCloud PlayerWidgetPresenter RemoteViewsBuilder field changed")

        val builderClass = classDefBy(BUILDER)
        val bitmapField = builderClass.fields.singleOrNull { it.type == "Landroid/graphics/Bitmap;" }?.name
            ?: throw PatchException("SoundCloud PlayerWidgetRemoteViewsBuilder Bitmap field changed")
        val playingField = builderClass.fields.singleOrNull { it.type == "Ljava/lang/Boolean;" }?.name
            ?: throw PatchException("SoundCloud PlayerWidgetRemoteViewsBuilder Boolean field changed")

        val trackClass = classDefBy(WIDGET_TRACK)
        val likedField = trackClass.fields.singleOrNull { it.type == "Z" }?.name
            ?: throw PatchException("SoundCloud WidgetItem.Track liked field changed")

        val getUrnInvoke = if (AccessFlags.INTERFACE.isSet(classDefBy(WIDGET_ITEM).accessFlags)) {
            "invoke-interface"
        } else {
            "invoke-virtual"
        }

        // 1. Decorate every RemoteViews update right before AppWidgetManager.updateAppWidget(...)
        val pushMethod = Fingerprint(
            definingClass = PRESENTER,
            returnType = "V",
            parameters = listOf("Landroid/widget/RemoteViews;"),
        ).uniqueMatch().method
        val regCount = pushMethod.implementation?.registerCount ?: 0
        if (regCount < 5) {
            throw PatchException("SoundCloud PlayerWidgetPresenter push method has too few registers ($regCount)")
        }

        pushMethod.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, $PRESENTER->$builderField:$BUILDER
                if-eqz v0, :morphe_no_builder
                iget-object v1, v0, $BUILDER->$bitmapField:Landroid/graphics/Bitmap;
                iget-object v2, v0, $BUILDER->$playingField:Ljava/lang/Boolean;
                goto :morphe_set_media
                :morphe_no_builder
                const/4 v1, 0x0
                const/4 v2, 0x0
                :morphe_set_media
                invoke-static {v1, v2}, $GLASS_WIDGET->prepareMedia(Landroid/graphics/Bitmap;Ljava/lang/Boolean;)V
                iget-object v0, p0, $PRESENTER->$itemField:$WIDGET_ITEM
                if-eqz v0, :morphe_empty_item
                instance-of v1, v0, $WIDGET_TRACK
                if-eqz v1, :morphe_not_track
                move-object v2, v0
                check-cast v2, $WIDGET_TRACK
                iget-boolean v2, v2, $WIDGET_TRACK->$likedField:Z
                if-eqz v2, :morphe_item_key
                const/4 v1, 0x3
                goto :morphe_item_key
                :morphe_not_track
                const/4 v1, 0x0
                :morphe_item_key
                ${getUrnInvoke} {v0}, ${WIDGET_ITEM}->getUrn()Lcom/soundcloud/android/foundation/domain/Urn;
                move-result-object v0
                if-nez v0, :morphe_urn_present
                const/4 v0, 0x0
                goto :morphe_set_track
                :morphe_urn_present
                invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;
                move-result-object v0
                goto :morphe_set_track
                :morphe_empty_item
                const/4 v0, 0x0
                const/4 v1, 0x4
                :morphe_set_track
                invoke-static {v0, v1}, $GLASS_WIDGET->prepareTrack(Ljava/lang/String;I)V
                iget-object v0, p0, $PRESENTER->$ctxField:Landroid/content/Context;
                iget-object v1, p0, $PRESENTER->$mgrField:Landroid/appwidget/AppWidgetManager;
                invoke-static {v0, v1, p1}, $GLASS_WIDGET->decorate(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;Landroid/widget/RemoteViews;)V
            """.trimIndent(),
        )

        val providerClass = mutableClassDefBy(PROVIDER)

        // 2. Clean up caches and pending transition callbacks when the last widget is removed.
        val existingOnDisabled = providerClass.methods.firstOrNull { method ->
            method.name == "onDisabled" &&
                method.parameterTypes.map { type -> type.toString() } == listOf("Landroid/content/Context;")
        }
        if (existingOnDisabled != null) {
            existingOnDisabled.addInstructions(0, "invoke-static {}, $GLASS_WIDGET->clear()V")
        } else {
            val onDisabledMethod = ImmutableMethod(
                providerClass.type,
                "onDisabled",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", null, null)),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable()
            onDisabledMethod.addInstructions(
                0,
                """
                    invoke-super {p0, p1}, Landroid/appwidget/AppWidgetProvider;->onDisabled(Landroid/content/Context;)V
                    invoke-static {}, $GLASS_WIDGET->clear()V
                    return-void
                """.trimIndent(),
            )
            providerClass.methods.add(onDisabledMethod)
        }

        // 2b. Remember which widget button was pressed (next / previous) so the cover can slide
        // in the matching direction.
        val existingOnReceive = providerClass.methods.firstOrNull { method ->
            method.name == "onReceive" &&
                method.parameterTypes.map { type -> type.toString() } ==
                listOf("Landroid/content/Context;", "Landroid/content/Intent;")
        }
        if (existingOnReceive != null) {
            existingOnReceive.addInstructions(
                0,
                "invoke-static/range {p2 .. p2}, $GLASS_WIDGET->onWidgetIntent(Landroid/content/Intent;)V",
            )
        } else {
            val onReceiveMethod = ImmutableMethod(
                providerClass.type,
                "onReceive",
                listOf(
                    ImmutableMethodParameter("Landroid/content/Context;", null, null),
                    ImmutableMethodParameter("Landroid/content/Intent;", null, null),
                ),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable()
            onReceiveMethod.addInstructions(
                0,
                """
                    invoke-static/range {p2 .. p2}, $GLASS_WIDGET->onWidgetIntent(Landroid/content/Intent;)V
                    invoke-super {p0, p1, p2}, Landroid/appwidget/AppWidgetProvider;->onReceive(Landroid/content/Context;Landroid/content/Intent;)V
                    return-void
                """.trimIndent(),
            )
            providerClass.methods.add(onReceiveMethod)
        }

        // 3. Re-render glass background cleanly when the user resizes the widget on the launcher.
        if (providerClass.methods.none { it.name == "onAppWidgetOptionsChanged" }) {
            val optionsMethod = ImmutableMethod(
                providerClass.type,
                "onAppWidgetOptionsChanged",
                listOf(
                    ImmutableMethodParameter("Landroid/content/Context;", null, null),
                    ImmutableMethodParameter("Landroid/appwidget/AppWidgetManager;", null, null),
                    ImmutableMethodParameter("I", null, null),
                    ImmutableMethodParameter("Landroid/os/Bundle;", null, null),
                ),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(7),
            ).toMutable()
            optionsMethod.addInstructions(
                0,
                """
                    invoke-super {p0, p1, p2, p3, p4}, Landroid/appwidget/AppWidgetProvider;->onAppWidgetOptionsChanged(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;ILandroid/os/Bundle;)V
                    invoke-static {p1, p3, p4}, $GLASS_WIDGET->onOptionsChanged(Landroid/content/Context;ILandroid/os/Bundle;)V
                    const/4 v0, 0x1
                    new-array v0, v0, [I
                    const/4 v1, 0x0
                    aput p3, v0, v1
                    invoke-virtual {p0, p1, p2, v0}, ${PROVIDER}->onUpdate(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;[I)V
                    return-void
                """.trimIndent(),
            )
            providerClass.methods.add(optionsMethod)
        }
    }
}


