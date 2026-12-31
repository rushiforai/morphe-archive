package dev.materialtidal.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_TIDAL = Compatibility(
    name = "TIDAL",
    packageName = "com.aspiro.tidal",
    appIconColor = 0x000000,
    targets = listOf(
        AppTarget(version = "2.222.0"),
        AppTarget(version = "2.220.1"),
    ),
)

internal const val EXTENSION_PATH = "extensions/tidal.mpe"

internal const val MATERIAL_YOU_CONFIG_CLASS = "Ldev/materialtidal/extension/tidal/theme/MaterialYouConfig;"
internal const val LOADING_INDICATOR_CLASS = "Ldev/materialtidal/extension/tidal/theme/ExpressiveLoadingIndicatorDrawable;"
internal const val MATERIAL_YOU_ENGINE_CLASS = "Ldev/materialtidal/extension/tidal/theme/MaterialYouColorEngine;"
internal const val EXPRESSIVE_FONT_ENGINE_CLASS = "Ldev/materialtidal/extension/tidal/theme/ExpressiveFontEngine;"
internal const val EXPRESSIVE_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/navbar/ExpressiveScaffoldBridge;"
internal const val EXPRESSIVE_FACTORY_CLASS = "Ldev/materialtidal/extension/tidal/navbar/ExpressiveViewFactory;"
internal const val COMPACT_DOCK_CONTROLLER_CLASS = "Ldev/materialtidal/extension/tidal/navbar/CompactDockController;"
internal const val EXPRESSIVE_PLAYER_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/player/ExpressivePlayerBridge;"
internal const val SONG_WAVEFORM_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/player/waveform/SongWaveformBridge;"
internal const val EXPRESSIVE_HOME_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/home/ExpressiveHomeBridge;"
internal const val EXPRESSIVE_HOME_TOP_BLUR_DRAW_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/home/ExpressiveHomeTopBlurDrawAdapter;"
internal const val EXPRESSIVE_COMPOSE_COVER_DRAW_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/home/ExpressiveComposeCoverDrawAdapter;"
internal const val EXPRESSIVE_COVER_SHAPE_VIEWS_CLASS = "Ldev/materialtidal/extension/tidal/navbar/ExpressiveCoverShapeViews;"
internal const val EXPRESSIVE_PLAYLIST_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/playlist/ExpressivePlaylistBridge;"
internal const val EXPRESSIVE_MEDIA_PAGES_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/mediapages/ExpressiveMediaPagesBridge;"
internal const val EXPRESSIVE_SHEETS_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/sheets/ExpressiveSheetsBridge;"
internal const val M3_SWITCH_THUMB_CHECK_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/sheets/M3SwitchThumbCheckAdapter;"
internal const val EXPRESSIVE_SEARCH_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/search/ExpressiveSearchBridge;"
internal const val EXPRESSIVE_COLLECTION_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/collection/ExpressiveCollectionBridge;"
internal const val EXPRESSIVE_WIDGET_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/widget/ExpressiveWidgetBridge;"

internal const val LINN_CONFIG_CLASS = "Ldev/materialtidal/extension/tidal/linn/LinnConfig;"
internal const val LINN_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/linn/LinnTidalBridge;"
internal const val LINN_BROADCAST_CONTROLLER_CLASS = "Ldev/materialtidal/extension/tidal/linn/LinnBroadcastController;"
internal const val LINN_FACTORY_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/linn/adapter/LinnBroadcastProviderFactoryAdapter;"
internal const val LINN_PROVIDER_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/linn/adapter/LinnBroadcastProviderAdapter;"
internal const val LINN_ITEM_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/linn/adapter/LinnBroadcastItemAdapter;"
internal const val LINN_BUTTON_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/linn/adapter/LinnBroadcastButtonAdapter;"
internal const val LINN_VOLUME_CONTROL_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/linn/adapter/LinnVolumeControlAdapter;"
internal const val LINN_VOLUME_PROVIDER_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/linn/adapter/LinnVolumeProviderAdapter;"
internal const val LINN_PLAYBACK_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/linn/adapter/LinnPlaybackAdapter;"

internal const val CROSSFADE_CONFIG_CLASS = "Ldev/materialtidal/extension/tidal/crossfade/CrossfadeConfig;"
internal const val CROSSFADE_ENGINE_CLASS = "Ldev/materialtidal/extension/tidal/crossfade/CrossfadeEngine;"
internal const val CROSSFADE_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/crossfade/CrossfadeTidalBridge;"
internal const val CROSSFADE_SETTINGS_ITEM_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/crossfade/CrossfadeSettingsItemAdapter;"
internal const val CROSSFADE_SETTINGS_CLICK_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/crossfade/CrossfadeSettingsClickAdapter;"
internal const val CROSSFADE_CONTEXT_MENU_ITEM_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/crossfade/CrossfadeContextMenuItemAdapter;"

internal const val SMART_DJ_CONFIG_CLASS = "Ldev/materialtidal/extension/tidal/smartdj/SmartDjConfig;"
internal const val SMART_DJ_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/smartdj/SmartDjTidalBridge;"

internal const val PATCH_SETTINGS_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/settings/PatchSettingsBridge;"
internal const val PATCH_SETTINGS_ITEM_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/settings/PatchSettingsItemAdapter;"
internal const val PATCH_SETTINGS_CLICK_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/settings/PatchSettingsClickAdapter;"

internal const val DYNAMIC_CACHE_CONFIG_CLASS = "Ldev/materialtidal/extension/tidal/cache/DynamicCacheConfig;"
internal const val DYNAMIC_CACHE_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/cache/DynamicCacheBridge;"
internal const val TAB_FRAGMENT_CACHE_CONTROLLER_CLASS = "Ldev/materialtidal/extension/tidal/cache/TabFragmentCacheController;"
internal const val RX1_CACHE_CONSUMER_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/cache/Rx1CacheConsumerAdapter;"
internal const val RX2_CACHE_CONSUMER_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/cache/Rx2CacheConsumerAdapter;"

internal const val JAM_CONFIG_CLASS = "Ldev/materialtidal/extension/tidal/jam/JamConfig;"
internal const val JAM_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/jam/JamTidalBridge;"
internal const val JAM_CONTEXT_MENU_ITEM_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/jam/JamContextMenuItemAdapter;"
internal const val JAM_PLAYBACK_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/jam/JamGuestPlaybackAdapter;"
internal const val JAM_PLAY_QUEUE_ADAPTER_CLASS = "Ldev/materialtidal/extension/tidal/jam/JamGuestPlayQueueAdapter;"

internal const val FEATURE_FLAGS_CONFIG_CLASS = "Ldev/materialtidal/extension/tidal/featureflags/FeatureFlagsConfig;"
internal const val FEATURE_FLAGS_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/featureflags/FeatureFlagsBridge;"

internal const val SCROBBLE_CONFIG_CLASS = "Ldev/materialtidal/extension/tidal/scrobble/ScrobbleConfig;"
internal const val SCROBBLE_BRIDGE_CLASS = "Ldev/materialtidal/extension/tidal/scrobble/ScrobbleTidalBridge;"
