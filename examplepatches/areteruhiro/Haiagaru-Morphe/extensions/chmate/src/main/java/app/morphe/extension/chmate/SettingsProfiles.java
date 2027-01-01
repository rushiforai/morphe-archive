package app.morphe.extension.chmate;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/** A settings-only interchange format. Never serializes cookies, tokens, paths or history. */
public final class SettingsProfiles {
    static final int OPEN=0x4849,MAX_BYTES=512*1024;
    static final String MIME_TYPE="application/vnd.haiagaru.settings", FILE_NAME="Haiagaru-settings.haiagaru";
    /** A change marker without creating a settings-link target for external preferences. */
    static final int CHANGE_MARKER_TAG=0x7e0b0022;
    static final int CHANGE_MARKER_KEYS_TAG=0x7e0b00a4;
    private static final ExecutorService IO=Executors.newSingleThreadExecutor();
    private interface Rule{boolean accepts(Object value);}
    private static final Map<String,Rule> RULES=new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String,Object> DEFAULTS=new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String,Object> DECLARED_DEFAULTS=new java.util.concurrent.ConcurrentHashMap<>();
    static void defaultValue(String key,Object value){DECLARED_DEFAULTS.put(key,value);DEFAULTS.put(key,value);}
    static void observedValue(String key,Object value){if(!DECLARED_DEFAULTS.containsKey(key))DEFAULTS.put(key,value);}
    static void booleanKey(String key){RULES.put(key,v->v instanceof Boolean);}
    static void stringKey(String key){RULES.putIfAbsent(key,v->v instanceof String&&((String)v).length()<=MAX_BYTES);}
    static void numberKey(String key,int min,int max){RULES.put(key,v->v instanceof Integer&&(Integer)v>=min&&(Integer)v<=max);}
    static void choiceKey(String key,Set<Integer> choices){RULES.put(key,v->v instanceof Integer&&choices.contains(v));}
    static void catalog(Activity activity){
        // Expert is a projection of these same controls, not a second catalog.
        for(SettingsSections.Category c:SettingsSections.Category.values())if(c!=SettingsSections.Category.EXPERT)Haiagaru.settingsCategory(activity,c.name());
        registerDefaults(activity);
        ensureBaselineSnapshots(activity);
    }
    private static void registerDefaults(Activity activity) {
        if (MaterialYouThemes.available(activity)) for (String key : MaterialYouEditor.keys()) {
            RULES.put(key, value -> MaterialYouEditor.valid(key,value));
            defaultValue(key, MaterialYouEditor.defaultFor(key));
        }
        booleanKey(FastUiAnimations.KEY);defaultValue(FastUiAnimations.KEY,true);
        numberKey("previewFileLimitMb",0,1024);defaultValue("previewFileLimitMb",0);
        numberKey("responseNoteIndicatorSize",50,250);defaultValue("responseNoteIndicatorSize",100);
        numberKey("autoReloadInterval",10,1800);defaultValue("autoReloadInterval",10);
        numberKey(ThreadHeaderSize.KEY,0,36);defaultValue(ThreadHeaderSize.KEY,0);
        numberKey("ngRegistrationLimit",0,100000);defaultValue("ngRegistrationLimit",300);
        numberKey("postedThreadDisplayCount",0,10000);
        try { defaultValue("postedThreadDisplayCount",PostedThreadCountValue.defaultForVersion(
                activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionName)); }
        catch (Exception unavailable) { defaultValue("postedThreadDisplayCount",PostedThreadCountValue.DEFAULT); }
        RULES.put("postEditorCustomTextSizeSp",v->v instanceof Float&&(Float)v>=0f&&(Float)v<=200f);
        defaultValue("postEditorCustomTextSizeSp",0f);
        numberKey("videoThumbnailMaxMb",1,1024);defaultValue("videoThumbnailMaxMb",24);
        numberKey("videoThumbnailTimeoutSeconds",1,600);defaultValue("videoThumbnailTimeoutSeconds",20);
        numberKey("videoPreviewCount",1,64);defaultValue("videoPreviewCount",4);
        numberKey("videoPreviewMinimumSeconds",0,86459);defaultValue("videoPreviewMinimumSeconds",60);
        numberKey("popularReplyThreshold",1,9999);defaultValue("popularReplyThreshold",3);
        numberKey("popularReplyStandardThreshold",1,9999);defaultValue("popularReplyStandardThreshold",3);
        booleanKey(ExpertSettings.KEY);
        booleanKey(ThumbnailAppearance.GRAY);defaultValue(ThumbnailAppearance.GRAY,false);
        booleanKey(ThumbnailAppearance.MOSAIC);defaultValue(ThumbnailAppearance.MOSAIC,false);
        numberKey(ThumbnailAppearance.STRENGTH,1,5);defaultValue(ThumbnailAppearance.STRENGTH,3);
        numberKey(ThumbnailAppearance.SENSITIVITY,0,2);defaultValue(ThumbnailAppearance.SENSITIVITY,1);
        booleanKey(ThumbnailAppearance.ALWAYS_GRAY);defaultValue(ThumbnailAppearance.ALWAYS_GRAY,false);
        booleanKey(ThumbnailAppearance.ALWAYS_STRENGTH);defaultValue(ThumbnailAppearance.ALWAYS_STRENGTH,false);
        booleanKey(DisplayedResponseImages.ENABLED);defaultValue(DisplayedResponseImages.ENABLED,false);
        booleanKey(ImageModeration.ADULT);defaultValue(ImageModeration.ADULT,false);
        booleanKey(ImageModeration.GORE);defaultValue(ImageModeration.GORE,false);
        booleanKey(ImageModeration.LIST);defaultValue(ImageModeration.LIST,false);
        booleanKey(NotificationNg.KEY);defaultValue(NotificationNg.KEY,true);
        booleanKey(NotificationNg.CHAIN_KEY);defaultValue(NotificationNg.CHAIN_KEY,false);
        choiceKey(BoardUrlPicker.STYLE,new HashSet<>(Arrays.asList(0,1)));defaultValue(BoardUrlPicker.STYLE,1);
        RULES.put(BoardUrlPicker.KEY,v->v instanceof String&&BoardUrlPicker.validSaved((String)v));
        for(int slot=0;slot<DirectBoardShortcut.COUNT;slot++) RULES.put(DirectBoardShortcut.key(slot),v->v instanceof String&&DirectBoardShortcut.validSaved((String)v));
        booleanKey(AppTrafficUsage.ENABLED);defaultValue(AppTrafficUsage.ENABLED,false);
        booleanKey(ThreadScopedNg.ENABLED);defaultValue(ThreadScopedNg.ENABLED,true);
        booleanKey(QuickFilterOptions.TRANSPARENT);defaultValue(QuickFilterOptions.TRANSPARENT,false);
        booleanKey(MediaUploadHosts.ASK_DESTINATION);defaultValue(MediaUploadHosts.ASK_DESTINATION,false);
        booleanKey(NativeImageNgList.ENABLE);defaultValue(NativeImageNgList.ENABLE,false);
        numberKey(ThreadListThumbnail.REGISTERED_ACTION,0,3);defaultValue(ThreadListThumbnail.REGISTERED_ACTION,0);
        booleanKey(PostingSettingLinks.KEY);defaultValue(PostingSettingLinks.KEY,false);
        numberKey(PostingIpWarning.KEY,0,3);defaultValue(PostingIpWarning.KEY,0);
        numberKey("browsingHistoryDays",0,36500);defaultValue("browsingHistoryDays",0);
        numberKey("searchHistoryCount",0,10000);defaultValue("searchHistoryCount",50);
        numberKey("recentThreadDisplayCount",0,10000);
        defaultValue("recentThreadDisplayCount",RuntimeVersion.get(activity).contains("242")?50:0);
        booleanKey("unlimitedThreadHistory");defaultValue("unlimitedThreadHistory",false);
        booleanKey("groupBrowsingHistoryByBoard");defaultValue("groupBrowsingHistoryByBoard",true);
        booleanKey("adClassExplicit");defaultValue("adClassExplicit",false);
        for(String key:new String[]{"threadCommandsEnabled","refreshCellularNetwork","bypassPostPreflight","showExternalBoardAuthMenu"}){
            booleanKey(key);defaultValue(key,true);
        }
        for(String key:new String[]{"showClipboardHistoryMenu","showUploadHostMenu"}){
            booleanKey(key);defaultValue(key,false);
        }
        booleanKey(StockChmatePosting.ALWAYS);defaultValue(StockChmatePosting.ALWAYS,false);
        booleanKey(FutabaPostingPopup.DIRECT);defaultValue(FutabaPostingPopup.DIRECT,true);
        booleanKey(FutabaPostingPopup.OFFICIAL);defaultValue(FutabaPostingPopup.OFFICIAL,true);
        for (String key : new String[]{NativeThemeSync.FOLLOW, NativeThemeSync.BLACK}) {
            booleanKey(key);
            defaultValue(key, false);
        }
        for(String key:new String[]{ThreadTitleActions.SHOW_REFRESH,ThreadTitleActions.SHOW_WATCH,ThreadTitleActions.SHOW_AUTH}){booleanKey(key);defaultValue(key,true);}
        booleanKey(StockChmatePosting.LONG_PRESS);defaultValue(StockChmatePosting.LONG_PRESS,false);
        booleanKey(StockChmatePosting.SKIP_CONFIRM);defaultValue(StockChmatePosting.SKIP_CONFIRM,false);
        booleanKey(StockChmatePosting.SHOW_MENU);defaultValue(StockChmatePosting.SHOW_MENU,true);
        numberKey(StockChmatePosting.DISPLAY_MODE,0,1);defaultValue(StockChmatePosting.DISPLAY_MODE,1);
        booleanKey(ThreadPostingNames.ENABLED);defaultValue(ThreadPostingNames.ENABLED,false);
        for(String key:new String[]{"settingsOptionLinksEnabled",ReporterSearchUi.ENABLED}){
            booleanKey(key);defaultValue(key,true);
        }
        booleanKey(ExternalBoardGroups.KEY);defaultValue(ExternalBoardGroups.KEY,false);
        booleanKey(FiveChPostingHelp.ENABLED);defaultValue(FiveChPostingHelp.ENABLED,false);
        booleanKey(BrowserUaTemplates.ENABLED);defaultValue(BrowserUaTemplates.ENABLED,false);
        booleanKey(ResponseMultiSelection.COPY_POPUP);defaultValue(ResponseMultiSelection.COPY_POPUP,false);
        booleanKey(DirectCopyGesture.KEY);defaultValue(DirectCopyGesture.KEY,false);
        booleanKey(ChMateMultiGesture.ENABLE_KEY);defaultValue(ChMateMultiGesture.ENABLE_KEY,false);
        booleanKey(GestureGuide.INPUT_KEY);defaultValue(GestureGuide.INPUT_KEY,false);
        booleanKey(GestureGuide.CANDIDATES_KEY);defaultValue(GestureGuide.CANDIDATES_KEY,false);
        numberKey(GestureGuide.MIN_DIRECTIONS_KEY, 1, GestureGuide.MAX_DIRECTIONS);
        defaultValue(GestureGuide.MIN_DIRECTIONS_KEY, GestureGuide.DEFAULT_MIN_DIRECTIONS);
        numberKey(GestureGuide.INPUT_MIN_DIRECTIONS_KEY, 1, GestureGuide.MAX_DIRECTIONS);
        defaultValue(GestureGuide.INPUT_MIN_DIRECTIONS_KEY, GestureGuide.DEFAULT_INPUT_MIN_DIRECTIONS);
        numberKey(GestureGuide.HOLD_MILLIS_KEY, GestureGuide.MIN_HOLD_MILLIS, GestureGuide.MAX_HOLD_MILLIS);
        defaultValue(GestureGuide.HOLD_MILLIS_KEY, GestureGuide.DEFAULT_HOLD_MILLIS);
        booleanKey(RepeatPostNotice.KEY);defaultValue(RepeatPostNotice.KEY,true);
        booleanKey(WacchoiClipboard.STRIP_PARENTHESES);defaultValue(WacchoiClipboard.STRIP_PARENTHESES,false);
        booleanKey("videoLandscapeImmersive");defaultValue("videoLandscapeImmersive",false);
        booleanKey(BoardCookies.KEY);defaultValue(BoardCookies.KEY,false);
        booleanKey(TemporaryIdNg.SHOW_OPTION);defaultValue(TemporaryIdNg.SHOW_OPTION,TemporaryIdNg.DEFAULT);
        booleanKey(FirstResponseNg.KEY);defaultValue(FirstResponseNg.KEY,FirstResponseNg.DEFAULT);
        booleanKey(MediaViewerBackGesture.DOUBLE_BACK);defaultValue(MediaViewerBackGesture.DOUBLE_BACK,false);
        booleanKey(NativeImagePaging.ENABLED);defaultValue(NativeImagePaging.ENABLED,false);
        numberKey(NativeImagePaging.NEXT,0,4);defaultValue(NativeImagePaging.NEXT,NativeImagePaging.defaultDirection(activity,NativeImagePaging.NEXT));
        numberKey(NativeImagePaging.PREVIOUS,0,4);defaultValue(NativeImagePaging.PREVIOUS,NativeImagePaging.defaultDirection(activity,NativeImagePaging.PREVIOUS));
        for(String key:new String[]{"videoSwipeBrightness","videoSwipeVolume","videoDoubleTapSeek"}){
            booleanKey(key);defaultValue(key,false);
        }
        booleanKey("videoAutoplay");defaultValue("videoAutoplay",VideoViewerSettings.VIDEO_AUTOPLAY_DEFAULT);
        booleanKey(VideoViewerSettings.GIF_AUTOPLAY);defaultValue(VideoViewerSettings.GIF_AUTOPLAY,VideoViewerSettings.GIF_AUTOPLAY_DEFAULT);
        booleanKey("videoYoutubeEnabled");defaultValue("videoYoutubeEnabled",true);
        choiceKey("videoDoubleTapSeconds",new HashSet<>(Arrays.asList(5,10,15,30,60)));defaultValue("videoDoubleTapSeconds",10);
        numberKey(ViewerCornerControls.BACK,0,3);defaultValue(ViewerCornerControls.BACK,1);
        numberKey(ViewerCornerControls.MORE,0,3);defaultValue(ViewerCornerControls.MORE,0);
        numberKey(VideoViewerSettings.INLINE_LIMIT,1,8);defaultValue(VideoViewerSettings.INLINE_LIMIT,2);
        numberKey(VideoViewerSettings.INLINE_MB,1,64);defaultValue(VideoViewerSettings.INLINE_MB,8);
        booleanKey(VideoViewerSettings.X_GIF_AUTOPLAY);defaultValue(VideoViewerSettings.X_GIF_AUTOPLAY,true);
        booleanKey(VideoViewerSettings.INLINE_WIFI);defaultValue(VideoViewerSettings.INLINE_WIFI,false);
        booleanKey(HomeSelectionBar.KEY);defaultValue(HomeSelectionBar.KEY,false);
        booleanKey(VideoViewerSettings.INLINE_GIF);defaultValue(VideoViewerSettings.INLINE_GIF,false);
        booleanKey(ImageViewerRotationButton.HIDE_BOTTOM_ACTIONS);
        booleanKey(ImageViewerRotationButton.MENU_KEY);defaultValue(ImageViewerRotationButton.MENU_KEY,true);
        booleanKey(UpdateConnectionHeaders.KEY);defaultValue(UpdateConnectionHeaders.KEY,true);
        booleanKey(ResponseNoteIndicator.KEY);defaultValue(ResponseNoteIndicator.KEY,true);
        booleanKey("animanchHeart");defaultValue("animanchHeart",true);
        booleanKey(GigaFilePosting.SHOW_BUTTON);defaultValue(GigaFilePosting.SHOW_BUTTON,false);
        numberKey(GigaFilePosting.LINK_MODE,0,2);defaultValue(GigaFilePosting.LINK_MODE,GigaFilePosting.IN_APP);
        booleanKey(ExtraQuickFilters.OPTIMIZATION);defaultValue(ExtraQuickFilters.OPTIMIZATION,false);
        booleanKey(ExpertSettings.MIGRATION_ONCE);defaultValue(ExpertSettings.MIGRATION_ONCE,true);
        booleanKey(ExpertSettings.HISTORY_LIMIT);defaultValue(ExpertSettings.HISTORY_LIMIT,true);
        booleanKey(ExpertSettings.CHAIN_ANCESTORS);defaultValue(ExpertSettings.CHAIN_ANCESTORS,true);
        booleanKey(ExpertSettings.BOARD_DB);defaultValue(ExpertSettings.BOARD_DB,true);
        booleanKey(ExpertSettings.MODEL_ACCESS);defaultValue(ExpertSettings.MODEL_ACCESS,true);
        booleanKey(ExpertSettings.NEW_DAT);defaultValue(ExpertSettings.NEW_DAT,true);
        booleanKey(ExpertSettings.BOARD_COOKIES);defaultValue(ExpertSettings.BOARD_COOKIES,true);
        booleanKey(ExpertSettings.COOKIE_AUTH_UI);defaultValue(ExpertSettings.COOKIE_AUTH_UI,true);
        booleanKey(ExpertSettings.RUNTIME_VERSION);defaultValue(ExpertSettings.RUNTIME_VERSION,true);
        booleanKey(HomeThreadOrder.FOLD_ON_TAP);defaultValue(HomeThreadOrder.FOLD_ON_TAP,true);
        booleanKey(HomeBoardFoldLabels.TITLE_CONTROL);defaultValue(HomeBoardFoldLabels.TITLE_CONTROL,true);
        booleanKey(ExpertSettings.BACKGROUND_POSTING);defaultValue(ExpertSettings.BACKGROUND_POSTING,false);
        booleanKey(ShortThreadFilter.ENABLED);defaultValue(ShortThreadFilter.ENABLED,false);
        numberKey(ShortThreadFilter.LIMIT,1,ShortThreadFilter.MAX);defaultValue(ShortThreadFilter.LIMIT,1);
        booleanKey(FilterPosition.DELAYED_SNAPSHOT);defaultValue(FilterPosition.DELAYED_SNAPSHOT,true);
        booleanKey(Sync2chHistory.KEY);defaultValue(Sync2chHistory.KEY,false);
        booleanKey(ArchiveSearchLayout.ORIGINAL_SITE);defaultValue(ArchiveSearchLayout.ORIGINAL_SITE,false);
        for(String key:new String[]{"fast191UpdateConnect","optimize191UpdateProgress"}){booleanKey(key);defaultValue(key,true);}
        numberKey(CachedSearchOrder.KEY,0,4);defaultValue(CachedSearchOrder.KEY,0);
        numberKey(HistoryPopupOptions.ORDER,12345,54321);defaultValue(HistoryPopupOptions.ORDER,HistoryPopupOptions.DEFAULT_ORDER);
        numberKey(HistoryPopupOptions.HIDDEN,0,HistoryPopupOptions.STOCK_TABS);defaultValue(HistoryPopupOptions.HIDDEN,0);
        for(String k:new String[]{EdgeLevelNg.OBSERVED}){booleanKey(k);defaultValue(k,false);}
        booleanKey("edgeLevelAutoSync");defaultValue("edgeLevelAutoSync",true);
        numberKey("edgeLevelThreshold",0,9999);defaultValue("edgeLevelThreshold",5);
        numberKey("edgeLevelIntervalMinutes",15,1440);defaultValue("edgeLevelIntervalMinutes",30);

        for(String key:new String[]{GlobalSearchHome.BACKGROUND,GlobalSearchHome.HISTORY,GlobalSearchHome.PARTIAL}){booleanKey(key);defaultValue(key,true);}
        booleanKey(GlobalTitleSearch.KEY);defaultValue(GlobalTitleSearch.KEY,false);
        numberKey(GlobalTitleSearch.MODE,0,1);defaultValue(GlobalTitleSearch.MODE,1);
        RULES.put(GlobalTitleSearch.BOARDS,v->v instanceof String&&GlobalTitleSearch.validSelection((String)v));defaultValue(GlobalTitleSearch.BOARDS,"");
        for(String key:new String[]{VideoViewerSettings.GIF_NATIVE,VideoViewerSettings.VIDEO_NATIVE,VideoViewerSettings.THREAD_MEDIA}){
            booleanKey(key);defaultValue(key,false);
        }
        booleanKey(VideoViewerSettings.GIF_DEDICATED);defaultValue(VideoViewerSettings.GIF_DEDICATED,false);
        numberKey(VideoViewerSettings.THREAD_VIDEO_POLICY,0,2);defaultValue(VideoViewerSettings.THREAD_VIDEO_POLICY,0);
        booleanKey(VideoViewerSettings.THREAD_SPLIT_AXES);defaultValue(VideoViewerSettings.THREAD_SPLIT_AXES,false);
        booleanKey("videoViewerEnabled");defaultValue("videoViewerEnabled",true);
        numberKey(VideoPlaybackDestination.MODE,0,4);defaultValue(VideoPlaybackDestination.MODE,VideoPlaybackDestination.STANDARD);
        stringKey(VideoPlaybackDestination.APP);defaultValue(VideoPlaybackDestination.APP,"");
        RULES.put("userAgent",value->value instanceof String&&ViewingUserAgentRules.valid((String)value));
        defaultValue("userAgent",BrowserUaTemplates.DEFAULT);
        numberKey(HaiagaruSettingsGestures.SENSITIVITY,50,200);
        defaultValue(HaiagaruSettingsGestures.SENSITIVITY,100);
        defaultValue(ExpertSettings.KEY,false);
        defaultValue("quickFilterExtras",false);
        for(String key:new String[]{"popularReplyPopup","popularReplyDirect","responseExtraTools"}){
            booleanKey(key);defaultValue(key,false);
        }
        for(String key:EXTRA_BOOLEAN)booleanKey(key);
        for(String key:new String[]{ThreadSearchOptions.MENU_SEARCH,ThreadSearchOptions.MENU_SELECTION}){booleanKey(key);defaultValue(key,true);}
        for(String key:new String[]{ThreadSearchOptions.ID,ThreadSearchOptions.WACCHOI,ThreadSearchOptions.NAME}){booleanKey(key);defaultValue(key,false);}
        for(String key:new String[]{VideoViewerSettings.HOLD_SPEED,VideoViewerSettings.TAP_CONTROLS,VideoViewerSettings.CHMATE_GESTURES,
                VideoViewerSettings.MEDIA_SWIPE,VideoViewerSettings.LETTERBOX_TOUCH}){booleanKey(key);defaultValue(key,true);}
        choiceKey("update191TimeoutSeconds",new HashSet<>(Arrays.asList(0,30,60,120)));defaultValue("update191TimeoutSeconds",60);
        numberKey("checkerHeaderPercent",10,60);
        numberKey("hissiViewerResponseSpacingDp",0,20);
        numberKey(SearchRequestPacing.HISSI_INTERVAL_KEY,1,SearchRequestPacing.MAX_INTERVAL_SECONDS);
        numberKey(SearchRequestPacing.KYODEMO_INTERVAL_KEY,1,SearchRequestPacing.MAX_INTERVAL_SECONDS);
        defaultValue(SearchRequestPacing.HISSI_INTERVAL_KEY,3);
        defaultValue(SearchRequestPacing.KYODEMO_INTERVAL_KEY,10);
        numberKey("hissiViewerToolbarHeightDp",20,80);defaultValue("hissiViewerToolbarHeightDp",32);
        numberKey(CheckerBarOptions.PALETTE,0,3);defaultValue(CheckerBarOptions.PALETTE,0);
        numberKey(CheckerBarOptions.TABS,20,80);
        numberKey(CheckerBarOptions.PROVIDERS,20,80);
        defaultValue(CheckerBarOptions.PROVIDERS,32);
        numberKey(HissiScanTemplate.DAYS,0,36524);
        defaultValue(HissiScanTemplate.DAYS,0);
        booleanKey(HissiScanTemplate.ENABLED);
        defaultValue(HissiScanTemplate.ENABLED,true);
        booleanKey(Haiagaru.HISSI_MENU_ENABLED_KEY);
        defaultValue(Haiagaru.HISSI_MENU_ENABLED_KEY,true);
        numberKey(HissiScanTemplate.PROVIDER,0,3);defaultValue(HissiScanTemplate.PROVIDER,0);
        RULES.put(HissiScanTemplate.BOARDS,v->v instanceof String&&((String)v).length()<=4096
                &&(((String)v).isBlank()||((String)v).matches("[A-Za-z0-9_,\\s-]+")));
        numberKey(HissiScanTemplate.PAGES,1,10000);defaultValue(HissiScanTemplate.PAGES,100);
        numberKey(HissiScanTemplate.REQUESTS,0,Integer.MAX_VALUE);defaultValue(HissiScanTemplate.REQUESTS,0);
        defaultValue(CheckerBarOptions.TABS,40);
        booleanKey(QuickFilterOptions.HANDLE);defaultValue(QuickFilterOptions.HANDLE,true);
        numberKey(QuickFilterOptions.HEIGHT,0,10000);defaultValue(QuickFilterOptions.HEIGHT,0);
        booleanKey(CheckerBarOptions.HANDLES);
        defaultValue(CheckerBarOptions.HANDLES,true);
        numberKey(NativeToolTabs.HEADER_HEIGHT_KEY,48,80);
        numberKey(SiteCards.MAX_PER_RESPONSE_KEY,1,20);
        defaultValue(SiteCards.MAX_PER_RESPONSE_KEY,2);
        numberKey(SiteCards.CACHE_HOURS_KEY,1,168);
        defaultValue(SiteCards.CACHE_HOURS_KEY,24);
        choiceKey("xPostWarningThresholdMode",new HashSet<>(Arrays.asList(0,1)));
        defaultValue("xPostWarningThresholdMode",1);
        RULES.put(SiteCardExclusions.KEY,v->{if(!(v instanceof String))return false;
            try{SiteCardExclusions.parse((String)v);return true;}catch(IllegalArgumentException invalid){return false;}});
        defaultValue(SiteCardExclusions.KEY,SiteCardExclusions.DEFAULT);
        booleanKey(XPostPreviewPosition.ENABLED);
        booleanKey(XPostMetadata.MEDIA_FALLBACK);defaultValue(XPostMetadata.MEDIA_FALLBACK,true);
        defaultValue(XPostPreviewPosition.ENABLED,true);
        booleanKey(ReadingPosition.ENABLED);
        booleanKey(EmojiFontFallback.ENABLED);
        defaultValue(EmojiFontFallback.ENABLED,true);
        booleanKey(ThreadRefreshOptions.KEY);
        defaultValue(ThreadRefreshOptions.KEY,false);
        booleanKey("hissiViewerShowAdjust");
        defaultValue(NativeToolTabs.HEADER_HEIGHT_KEY,48);
        RULES.put(NativeTabGroups.DATA,v->{
            if(!(v instanceof String)||((String)v).length()>1048576)return false;
            try{ThreadTabGroupStore.decode((String)v);return true;}catch(Exception invalid){return false;}
        });
        defaultValue("hissiViewerShowAdjust",true);
        numberKey("hissiViewerTextZoom",100,130);defaultValue("hissiViewerTextZoom",100);
        booleanKey(PopularReplies.CUSTOM_THRESHOLD);defaultValue(PopularReplies.CUSTOM_THRESHOLD,false);
        booleanKey(PostEditorLimits.KEY);defaultValue(PostEditorLimits.KEY,true);
        booleanKey(PostEditorLimits.HIGHLIGHT);defaultValue(PostEditorLimits.HIGHLIGHT,true);
        booleanKey(LegacyAutoReload.KEY);defaultValue(LegacyAutoReload.KEY,true);
        booleanKey(LegacyAutoReload.SOUND);
        RULES.put(LegacyAutoReload.SOUND_URI,v->v instanceof String&&((String)v).length()<=1024
                &&(((String)v).isEmpty()||"content".equals(Uri.parse((String)v).getScheme())));
        defaultValue(LegacyAutoReload.SOUND_URI,"");
        booleanKey(LegacyAutoReload.NO_FOLLOW);
        booleanKey(PostedHistoryDeletion.KEY);defaultValue(PostedHistoryDeletion.KEY,false);
        for (String key : new String[]{"notesShowImages", "notesShowVideos", "notesShowGifs",
                "notesShowLinkCards", "notesOpenLinksInChMate"}) {
            booleanKey(key);
            defaultValue(key,true);
        }
        booleanKey(Haiagaru.HIDE_DEVICE_INFO_ONLY_WARNING);
        defaultValue(Haiagaru.HIDE_DEVICE_INFO_ONLY_WARNING,true);
        booleanKey("hideAd");defaultValue("hideAd",true);
        booleanKey("chtoio");defaultValue("chtoio",true);
        booleanKey(SiteCards.LONG_PRESS);defaultValue(SiteCards.LONG_PRESS,true);
        booleanKey(SiteCards.EXPLICIT_ONLY);defaultValue(SiteCards.EXPLICIT_ONLY,true);
        booleanKey(SiteCards.COMPACT);defaultValue(SiteCards.COMPACT,false);
        booleanKey(SiteCards.RESERVE_SPACE);
        booleanKey(PosterIdChainNg.PERFORMANCE_KEY);defaultValue(PosterIdChainNg.PERFORMANCE_KEY,true);
        for(String key:new String[]{"quickFilterAA","quickFilterMine","quickFilterReplies",HiddenNgUnread.KEY,HiddenNgUnread.NEW_ARRIVAL_KEY})booleanKey(key);
        booleanKey(ThreadTitleActions.SHOW_REPORTER);defaultValue(ThreadTitleActions.SHOW_REPORTER,true);
        booleanKey(EdgeReporterOptions.COPY_SUFFIX);defaultValue(EdgeReporterOptions.COPY_SUFFIX,true);
        booleanKey(SelectionMenuPriority.KEY);defaultValue(SelectionMenuPriority.KEY,false);
        booleanKey(MediaCacheMaintenance.INCLUDE_NATIVE);defaultValue(MediaCacheMaintenance.INCLUDE_NATIVE,true);
        booleanKey(MediaCacheMaintenance.MANUAL_FETCH);defaultValue(MediaCacheMaintenance.MANUAL_FETCH,false);
        choiceKey(MediaCacheMaintenance.LIMIT_MB,new HashSet<>(Arrays.asList(0,128,256,512,1024,2048,4096)));
        defaultValue(MediaCacheMaintenance.LIMIT_MB,0);
        booleanKey(MediaCacheMaintenance.NATIVE_ONLY);defaultValue(MediaCacheMaintenance.NATIVE_ONLY,false);
        choiceKey(MediaCacheMaintenance.DAYS,new HashSet<>(Arrays.asList(0,1,3,7,30)));defaultValue(MediaCacheMaintenance.DAYS,0);
        for(String key:new String[]{MobileMediaPolicy.IMAGE,MobileMediaPolicy.LIST,MobileMediaPolicy.WEB,MobileMediaPolicy.X}){choiceKey(key,new HashSet<>(MobileMediaPolicy.IMAGE.equals(key)?Arrays.asList(0,1,2,3):Arrays.asList(0,1,2)));defaultValue(key,MobileMediaPolicy.IMAGE.equals(key)?3:2);}
        choiceKey("urlVideoFetchMode",new HashSet<>(Arrays.asList(0,1,2,3,4,5)));defaultValue("urlVideoFetchMode",4);
        choiceKey(GifAutoFetchPolicy.KEY,new HashSet<>(Arrays.asList(0,1,2,3,4,5,6)));
        defaultValue(GifAutoFetchPolicy.KEY,6);
        RULES.put("settingsLanguage",v->"ja".equals(v)||"en".equals(v)||"system".equals(v));
        defaultValue("settingsLanguage", "ja");
        RULES.put("imageVpnDomains",v->{if(!(v instanceof String))return false;
            try{ImageVpnRequestPolicy.parseDomains((String)v);return true;}catch(IllegalArgumentException invalid){return false;}});
        defaultValue("imageVpnDomains",ImageVpnRequestPolicy.DEFAULT_DOMAINS);
    }
    // Defaults read while building settings rows, independent of the import/export rules.
    private static final Map<String, Object> ROW_DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, Object> ROW_VALUES = new ConcurrentHashMap<>();
    private static final Map<String, Object> RECOMMENDED_ROW_VALUES = new ConcurrentHashMap<>();
    private static final Map<String, Object> ADS_ONLY_ROW_VALUES = new ConcurrentHashMap<>();

    /** Bind a control saved outside Haiagaru's main preference file to preset-difference UI. */
    static void markExternalSetting(android.view.View view, String key, Object value, Object initial,
            Object recommended, Object adsOnly) {
        if (view == null || key == null || !isBaselineValue(value) || !value.getClass().isInstance(initial)
                || !initial.getClass().isInstance(recommended) || !initial.getClass().isInstance(adsOnly)) return;
        view.setTag(CHANGE_MARKER_TAG, key);
        ROW_DEFAULTS.putIfAbsent(key, initial);
        ROW_VALUES.put(key, value);
        RECOMMENDED_ROW_VALUES.put(key, recommended);
        ADS_ONLY_ROW_VALUES.put(key, adsOnly);
    }

    static String changedSettingKey(android.view.View view) {
        Object external = view == null ? null : view.getTag(CHANGE_MARKER_TAG);
        if (Boolean.FALSE.equals(external)) return null;
        if (external instanceof String) return (String) external;
        Object linked = view == null ? null : view.getTag(SettingLinkEntry.KEY_TAG);
        return linked instanceof String ? (String) linked : null;
    }

    static boolean hasChangedSetting(android.view.View view, Set<String> customized) {
        String key = changedSettingKey(view);
        if (key != null && customized.contains(key)) return true;
        Object group = view == null ? null : view.getTag(CHANGE_MARKER_KEYS_TAG);
        if (group instanceof String[]) for (String child : (String[]) group)
            if (customized.contains(child)) return true;
        return false;
    }

    // Only these feature stores contain preset-managed controls. ChMate preferences,
    // external board registrations and backup configuration remain user data.
    static String toggleMarker(android.view.View view, SharedPreferences store, String key, boolean value) {
        Context context = view.getContext();
        if (store == prefs(context)) return key;
        String scoped = null;
        boolean initial = false;
        if (store == StringReplacement.prefs(context) && "enabled".equals(key)) scoped = "row.replacement.enabled";
        else if (store == RegisteredImageNg.prefs(context) && RegisteredImageNg.ENABLE.equals(key)) scoped = "row.registeredImageNg.enabled";
        else if (store == ImgurWebUpload.prefs(context) && ImgurWebUpload.SHOW_UPLOADS_MENU.equals(key)) {
            scoped = "row.imgur.uploadsMenu"; initial = true;
        }
        else if (store == context.getSharedPreferences(SiteBoardGateway.PREFS,0)
                && bakusaiDefaults().get(key) instanceof Boolean) {
            initial = (Boolean) bakusaiDefaults().get(key);
            scoped = "row.bakusai."+key;
            markExternalSetting(view, scoped, value, initial, initial, false);
            return scoped;
        }
        if (scoped != null) {
            markExternalSetting(view, scoped, value, initial, false, false);
            return scoped;
        }
        view.setTag(CHANGE_MARKER_TAG, Boolean.FALSE);
        return null;
    }

    static Map<String,Object> bakusaiDefaults() {
        Map<String,Object> values=new LinkedHashMap<>();
        values.put(SiteBoardGateway.BLOCK_BAKUSAI_COOKIES,false);
        values.put(SiteBoardGateway.EXTEND_BAKUSAI_LIST_TIMEOUT,false);
        values.put(SiteBoardGateway.EXTEND_BAKUSAI_THREAD_TIMEOUT,true);
        values.put(SiteBoardGateway.BAKUSAI_PARTIAL_PREVIEW,false);
        values.put(SiteBoardGateway.CACHE_BAKUSAI_THREAD_PAGES,true);
        values.put(SiteBoardGateway.NOTIFY_BAKUSAI_THREAD_FETCH,true);
        values.put(SiteBoardGateway.BACKGROUND_BAKUSAI_THREAD_FETCH,false);
        values.put(SiteBoardGateway.PACE_BAKUSAI_LIST,SiteBoardGateway.BAKUSAI_LIST_PACING_DEFAULT);
        values.put(SiteBoardGateway.BAKUSAI_THREAD_TIMEOUT_SECONDS,SiteBoardGateway.BAKUSAI_READ_TIMEOUT_MS/1000);
        values.put(SiteBoardGateway.BAKUSAI_LIST_INTERVAL,SiteBoardGateway.BAKUSAI_READ_INTERVAL_MS);
        return values;
    }

    static boolean rowValue(SharedPreferences preferences, String key, boolean initial) {
        ROW_DEFAULTS.putIfAbsent(key, initial);
        boolean value=preferences.getBoolean(key, initial);ROW_VALUES.put(key,value);return value;
    }

    static int rowValue(SharedPreferences preferences, String key, int initial) {
        ROW_DEFAULTS.putIfAbsent(key, initial);
        int value=preferences.getInt(key, initial);ROW_VALUES.put(key,value);return value;
    }

    static void observeRowSetting(String key,Object value,Object initial) {
        if(key==null||value==null)return;
        if(initial!=null)ROW_DEFAULTS.putIfAbsent(key,initial);
        if(isBaselineValue(value))ROW_VALUES.put(key,value);
    }

    static void observeRowValue(String key,Object value) {
        if(key!=null&&isBaselineValue(value))ROW_VALUES.put(key,value);
    }

    static Set<String> customizedKeys(Activity activity) {
        registerDefaults(activity);
        ensureBaselineSnapshots(activity);
        String profile = activeBaselineProfile(activity);
        Map<String,Object> baseline = presetBaseline(profile);
        String saved = baselinePrefs(activity).getString(BASELINE_VALUES, null);
        if (saved != null) try {
            JSONObject values = new JSONObject(saved);
            Map<String,Object> explicit = minimalValuesForProfile(profile);
            for (Iterator<String> keys = values.keys(); keys.hasNext();) {
                String key = keys.next();
                Object expected = values.get(key);
                // Explicit current-version policy wins over a historic inferred default.
                if (!DECLARED_DEFAULTS.containsKey(key) && !explicit.containsKey(key)
                        && !RECOMMENDED_ROW_VALUES.containsKey(key)) baseline.put(key, expected);
            }
        } catch (JSONException ignored) { }
        Set<String> result = new HashSet<>();
        Map<String,Object> currentValues = new HashMap<>(ROW_VALUES);
        currentValues.putAll(prefs(activity).getAll());
        for (Map.Entry<String,?> entry : currentValues.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            Object expected = baseline.get(key);
            Rule rule = RULES.get(key);
            if (expected == null || value == null || (!expected.getClass().isInstance(value)
                    && !(value instanceof Number && expected instanceof Number))
                    || (rule != null && !rule.accepts(value))) continue;
            if (!sameSettingValue(value, expected))
                result.add(key);
        }
        return result;
    }

    private static final String BASELINE_PREFS = "haiagaru_setting_baselines";
    private static final String BASELINE_ACTIVE = "activeProfile";
    private static final String BASELINE_VALUES = "resolvedDefaults";
    private static final String BASELINE_FACTORY = "factory";
    private static final String BASELINE_RECOMMENDED = "recommended";
    private static final String BASELINE_ADS_ONLY = "adsOnly";

    private static SharedPreferences baselinePrefs(Context context) {
        return context.getSharedPreferences(BASELINE_PREFS, Context.MODE_PRIVATE);
    }

    private static synchronized void ensureBaselineSnapshots(Context context) {
        SharedPreferences snapshots = baselinePrefs(context);
        if (!snapshots.contains(BASELINE_ACTIVE)) {
            SharedPreferences legacy = prefs(context);
            String migrated = !legacy.contains(MinimalSetup.ACTIVE) ? BASELINE_FACTORY
                    : legacy.getBoolean(MinimalSetup.ACTIVE, false) ? BASELINE_RECOMMENDED : BASELINE_ADS_ONLY;
            snapshots.edit().putString(BASELINE_ACTIVE, migrated).apply();
        }
    }

    // Resolve the selected preset from the same definitions used when applying it.
    // Persisting its historic values caused stars on settings whose preset changed in an update.
    private static Map<String,Object> presetBaseline(String profile) {
        Map<String,Object> values = new LinkedHashMap<>(ROW_DEFAULTS);
        values.putAll(DECLARED_DEFAULTS);
        if (BASELINE_RECOMMENDED.equals(profile)) {
            values.putAll(minimalValues(false));
            values.putAll(RECOMMENDED_ROW_VALUES);
        } else if (BASELINE_ADS_ONLY.equals(profile)) {
            values.putAll(adsOnlyValues());
            values.putAll(ADS_ONLY_ROW_VALUES);
        }
        return values;
    }

    private static Map<String,Object> minimalValuesForProfile(String profile) {
        if (BASELINE_RECOMMENDED.equals(profile)) return minimalValues(false);
        if (BASELINE_ADS_ONLY.equals(profile)) return adsOnlyValues();
        return Collections.emptyMap();
    }

    private static boolean isBaselineValue(Object value) {
        return value instanceof Boolean || value instanceof Integer || value instanceof Long
                || value instanceof Float || value instanceof String;
    }

    private static String activeBaselineProfile(Context context) {
        SharedPreferences snapshots = baselinePrefs(context);
        String profile = snapshots.getString(BASELINE_ACTIVE, BASELINE_FACTORY);
        if (BASELINE_RECOMMENDED.equals(profile) || BASELINE_ADS_ONLY.equals(profile)) return profile;
        return BASELINE_FACTORY;
    }

    static void setBaselineProfile(Context context, String profile) {
        String selected = BASELINE_RECOMMENDED.equals(profile) || BASELINE_ADS_ONLY.equals(profile)
                ? profile : BASELINE_FACTORY;
        ensureBaselineSnapshots(context);
        ROW_VALUES.clear();
        baselinePrefs(context).edit().putString(BASELINE_ACTIVE, selected).remove(BASELINE_VALUES).apply();
    }

    static void finishPreset(Activity activity, String profile) {
        // Re-read the controls after removing overrides so inferred initial values
        // are taken from their actual factory/preset state, not the previous UI.
        ROW_DEFAULTS.clear();
        setBaselineProfile(activity, profile);
        DEFAULTS.clear();
        catalog(activity);
        Map<String,Object> baseline = presetBaseline(profile);
        baselinePrefs(activity).edit().putString(BASELINE_VALUES, new JSONObject(baseline).toString()).apply();
    }

    public static String currentPresetLabel(Context context) {
        String current = currentBaselineProfile(context);
        if (BASELINE_RECOMMENDED.equals(current)) return "おすすめ";
        if (BASELINE_ADS_ONLY.equals(current)) return "広告削除のみ";
        return "初期設定";
    }

    static String currentBaselineProfile(Context context) {
        ensureBaselineSnapshots(context);
        return activeBaselineProfile(context);
    }

    static String currentResolvedDefaults(Context context) {
        return baselinePrefs(context).getString(BASELINE_VALUES, null);
    }

    static void restoreBaseline(Context context,String profile,String values) {
        setBaselineProfile(context,profile);
        if(values!=null)baselinePrefs(context).edit().putString(BASELINE_VALUES,values).apply();
    }

    private static boolean sameSettingValue(Object current, Object baseline) {
        if (current instanceof Number && baseline instanceof Number)
            return Double.compare(((Number) current).doubleValue(), ((Number) baseline).doubleValue()) == 0;
        return Objects.equals(current, baseline);
    }

    private static final String[] EXTRA_BOOLEAN={
        "hideNgWordIdReplies",PosterIdChainNg.PERFORMANCE_KEY,ChainAboneVisibility.KEY,EdgeLevelNg.OBSERVED,
        "urlImageFetchEnabled","videoFrameThumbnailsEnabled","videoSwipeBrightness","videoSwipeVolume","videoDoubleTapSeek","videoYoutubeEnabled","videoAutoplay",
        "siteCardsEnabled","siteCardImages",XPostPreviewPosition.ENABLED,"patrolImagesEnabled","patrolImageFilterEnabled","responseArchiveEnabled","directBodySelection",
        "popularReplyPopup","popularReplyDirect","quickFilterCounts","quickFilterExtras","bottomQuickFilterPanel","persistentBottomQuickFilters",QuickFilterOptions.TRANSPARENT,"compactQuickFilters","wacchoiSearchEnabled","wacchoiBackgroundSearch",
        "wacchoiLongPressSearch","wacchoiLongPressSuffixSearch","wacchoiLongPressPrefixSearch","wacchoiLongPressSuffixNg","wacchoiLongPressPrefixNg","responseExtraTools","wacchoiSearchHistory","showEdgeSearch","showZzzSearch","readThreadsFirstNewOnly","automaticFoldMode",
        "groupBrowsingHistoryByBoard","showRefreshTargetsInHistoryPopup","imageVpnEnabled","hideDroppedHomeThreads","hideDroppedDrafts","hideDroppedSent","nativeToolTabs","nativeToolTabSettings","nativeToolTabEddi",
        "threadTabGroupsEnabled",NativeTabGroups.BUTTON_KEY,"nativeToolTabNotes","nativeToolTabSearch","nativeToolTabChecker","nativeToolTabHissi","nativeToolTabWacchoi",NativeToolTabChMateGestures.KEY,"floatingQuickFilterButton","hissiViewerCompactHeader",
        ThreadRefreshOptions.KEY
    };
    static SharedPreferences prefs(Context c){return c.getSharedPreferences(WacchoiSearchOptions.PREFS,0);}
    static Map<String,Map<String,Object>> factoryChanges(Activity activity) {
        catalog(activity);
        Map<String,Map<String,Object>> groups = new LinkedHashMap<>();
        Map<String,Object> main = new LinkedHashMap<>();
        for(String key:RULES.keySet())if(!NativeTabGroups.DATA.equals(key))main.put(key,JSONObject.NULL);
        main.put(MinimalSetup.ACTIVE,JSONObject.NULL);
        groups.put(WacchoiSearchOptions.PREFS,main);
        resetKeys(groups,"haiagaru_eddi_search","controlTextScale","resultTextScale","resultVerticalPadding","controlLayoutScale","hideSearchForm",ArchiveSearchLayout.HEIGHT,ArchiveSearchLayout.LOCKED);
        for(String store:new String[]{PosterHighlight.PREFS,ProgrammableNgController.PREFS,"haiagaru.hidden-id-ng",StringReplacement.PREFS,RegisteredImageNg.PREFS})
            resetKeys(groups,store,"enabled");
        resetKeys(groups,PosterHighlight.PREFS,"color","autoExpireId","autoExpireSlip");
        resetKeys(groups,ProgrammableNgController.PREFS,NgPlainTextCacheSettings.COUNT,NgPlainTextCacheSettings.CAPACITY);
        resetKeys(groups,RegisteredImageNg.PREFS,RegisteredImageNg.COUNT,RegisteredImageNg.LEVEL);
        resetKeys(groups,StringReplacement.PREFS,"removeEmojiSelectors","hideReplacementCharacter");
        resetKeys(groups,"haiagaru-clipboard","enabled");
        resetKeys(groups,"haiagaru_imgur_web","enabled",ImgurWebUpload.SHOW_UPLOADS_MENU);
        resetKeys(groups,"haiagaru.mega-sync.options","automatic");
        resetKeys(groups,"haiagaru_upload_hosts","imageHost","videoHost");
        resetKeys(groups,"haiagaru_response_actions","wacchoiLongPressSearch","wacchoiLongPressSuffixSearch","wacchoiLongPressPrefixSearch","wacchoiLongPressSuffixNg","wacchoiLongPressPrefixNg",
                "wacchoiLongPressCopyPrefix","wacchoiLongPressCopySuffix",WacchoiClipboard.STRIP_PARENTHESES);
        for(int id:ResponseMenuSettings.IDS)resetKeys(groups,"haiagaru_response_actions","visibility."+id,"responseVisibility."+id);
        resetKeys(groups,"io.github.areteruhiro.chmate.haiagaru.ui-config",AppTrafficUsage.ENABLED,RelatedThreads.KEY);
        resetKeys(groups,SiteBoardGateway.PREFS,bakusaiDefaults().keySet().toArray(new String[0]));
        resetKeys(groups,WacchoiSearchOptions.PREFS,"watchAfterPosting","watchAutoRepliesOnly","watchAutoStopAfterReply");
        resetKeys(groups,ThreadWatch.PREFS+"_options","minutes","durationMinutes");
        resetKeys(groups,ThreadListThumbnailSettings.PREFS,ThreadListThumbnailSettings.ENABLE,ThreadListThumbnailSettings.FAST_DISPLAY,
                ThreadListThumbnailSettings.SIZE,ThreadListThumbnailSettings.COUNT);
        return groups;
    }
    private static void resetKeys(Map<String,Map<String,Object>> groups,String store,String... keys) {
        Map<String,Object> values=groups.computeIfAbsent(store,k->new LinkedHashMap<>());
        for(String key:keys) values.put(key,JSONObject.NULL);
    }
    static boolean applyGroups(Activity activity,Map<String,Map<String,Object>> groups) {
        for(Map.Entry<String,Map<String,Object>> group:groups.entrySet()) {
            SharedPreferences.Editor edit=activity.getSharedPreferences(group.getKey(),0).edit();
            for(Map.Entry<String,Object> entry:group.getValue().entrySet()) LightweightSetup.write(edit,entry.getKey(),entry.getValue());
            if(!edit.commit())return false;
        }
        return true;
    }
    static boolean resetDefaults(Activity activity){
        if(!applyGroups(activity,factoryChanges(activity)))return false;
        finishPreset(activity, BASELINE_FACTORY);
        SiteCards.changed();XPostPreviewPosition.settingsChanged();FoldLayout.settingsChanged();
        return true;
    }
    static void confirmReset(Activity activity){
        new HaiagaruDialog.Builder(activity).setTitle("Haiagaruの設定を初期設定に戻す")
            .setMessage("Haiagaruの表示・動作設定を初期値に戻します。ChMate標準設定、スレ・履歴・登録済みNGルール、ログイン情報、バックアップの保存先は保持します。反映には再起動が必要です。")
            .setNegativeButton("キャンセル",null)
            .setPositiveButton("初期設定に戻す",(dialog,which)->{
                if(resetDefaults(activity))SettingsRestart.confirm(activity);
                else new HaiagaruDialog.Builder(activity).setTitle("初期設定に戻せませんでした").setMessage("一部の設定が変更されている可能性があります。保存状態を確認し、もう一度お試しください。").setPositiveButton("閉じる",null).show();
            }).show();
    }
    static JSONObject exportData(Context c)throws JSONException{
        Map<String,Object> all=new LinkedHashMap<>(DEFAULTS);all.putAll(prefs(c).getAll());
        JSONObject values=new JSONObject();for(Map.Entry<String,?> e:all.entrySet()){
            Rule rule=RULES.get(e.getKey());if(rule!=null&&rule.accepts(e.getValue()))values.put(e.getKey(),e.getValue());
        }
        return new JSONObject().put("format","haiagaru-settings").put("version",1).put("settings",values);
    }
    static Map<String,Object> validate(JSONObject data)throws JSONException{
        if(!"haiagaru-settings".equals(data.optString("format"))||data.optInt("version")!=1)throw new JSONException("対応していない設定ファイルです");
        JSONObject values=data.getJSONObject("settings");if(values.length()>512)throw new JSONException("設定項目が多すぎます");
        Map<String,Object> accepted=new LinkedHashMap<>();Iterator<String> keys=values.keys();
        while(keys.hasNext()){String key=keys.next();Rule rule=RULES.get(key);if(rule==null)continue;
            Object value=values.get(key);if(!rule.accepts(value))throw new JSONException("設定値が不正です: "+key);accepted.put(key,value);
        }
        if(accepted.isEmpty())throw new JSONException("読み込める設定がありません");return accepted;
    }
    static Map<String,Object> presetChanges(boolean adsOnly) {
        Map<String,Object> changes = new LinkedHashMap<>();
        // Remove saved overrides so the owning feature supplies its factory default.
        for (String key : RULES.keySet())
            if (!NativeTabGroups.DATA.equals(key)) changes.put(key, JSONObject.NULL);
        changes.putAll(minimalValues(adsOnly));
        return changes;
    }

    static boolean apply(Context c,Map<String,Object> values){
        if (VideoPlaybackDestination.supported(c) && !values.containsKey(VideoPlaybackDestination.MODE)
                && (values.containsKey("videoViewerEnabled") || values.containsKey(VideoViewerSettings.VIDEO_NATIVE))) {
            Map<String,Object> migrated = new LinkedHashMap<>(values);
            boolean nativeVideo = Boolean.FALSE.equals(values.get("videoViewerEnabled")) || Boolean.TRUE.equals(values.get(VideoViewerSettings.VIDEO_NATIVE));
            migrated.put(VideoPlaybackDestination.MODE,nativeVideo ? VideoPlaybackDestination.STANDARD : VideoPlaybackDestination.DEDICATED);
            values = migrated;
        }
        SharedPreferences.Editor e=prefs(c).edit();for(Map.Entry<String,Object> v:values.entrySet()){
            if(v.getValue()==JSONObject.NULL)e.remove(v.getKey());
            else if(v.getValue() instanceof Boolean)e.putBoolean(v.getKey(),(Boolean)v.getValue());
            else if(v.getValue() instanceof Integer)e.putInt(v.getKey(),(Integer)v.getValue());
            else if(v.getValue() instanceof String)e.putString(v.getKey(),(String)v.getValue());
        }boolean saved=e.commit();
        if(saved&&values.containsKey("imageVpnDomains")){ImageVpnController.reloadDomains();SiteCards.clear(()->{});}
        if(saved&&(values.containsKey(SiteCards.MAX_PER_RESPONSE_KEY)||values.containsKey(SiteCards.CACHE_HOURS_KEY)
                ||values.containsKey("siteCardsEnabled")||values.containsKey("siteCardImages")||values.containsKey(SiteCardExclusions.KEY)))SiteCards.changed();
        if(saved&&values.containsKey(XPostPreviewPosition.ENABLED))XPostPreviewPosition.settingsChanged();
        return saved;
    }
    public static void shareChoices(Activity a) {
        new HaiagaruDialog.Builder(a).setTitle("今のHaiagaru設定を共有")
                .setItems(new String[]{"設定ファイルを保存（.haiagaru）", "設定ファイルを共有（.haiagaru）", "すべての設定を設定リンクとして共有"}, (d, item) -> {
                    if (item == 0) SettingsExportActivity.chooseFile(a);
                    else if (item == 1) share(a);
                    else shareLink(a);
                }).setNegativeButton("キャンセル", null).show();
    }

    private static void shareLink(Activity a) {
        try {
            catalog(a);
            String snapshot = exportData(a).toString();
            IO.execute(() -> {
                try {
                    String url = SettingsProfileLink.encode(snapshot, MAX_BYTES);
                    a.runOnUiThread(() -> {
                        if (a.isFinishing() || a.isDestroyed()) return;
                        Intent share = new Intent(Intent.ACTION_SEND).setType("text/plain")
                                .putExtra(Intent.EXTRA_TEXT, url);
                        a.startActivity(Intent.createChooser(share, "Haiagaru設定リンクを共有"));
                    });
                } catch (IOException failure) {
                    error(a, failure);
                }
            });
        } catch (Exception failure) {
            error(a, failure);
        }
    }

    static byte[] exportBytes(Activity a) throws Exception {
        catalog(a);
        byte[] bytes=exportData(a).toString(2).getBytes("UTF-8");
        if(bytes.length>MAX_BYTES)throw new IOException("設定ファイルは512KiBまでです");
        return bytes;
    }

    public static void share(Activity a){
        try{byte[] bytes=exportBytes(a);
            IO.execute(()->{try{
                File dir=new File(a.getCacheDir(),"haiagaru-shares");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("保存先を作成できません");
                String id=UUID.randomUUID().toString();
                File file=new File(dir,id+".haiagaru");
                try(FileOutputStream out=new FileOutputStream(file)){out.write(bytes);}
                // Some receivers use the URI's last segment instead of OpenableColumns.
                Uri uri=new Uri.Builder().scheme("content").authority(a.getPackageName()+".haiagaru.settings")
                        .appendPath(id).appendPath(FILE_NAME).build();
                a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed())return;
                    Intent send=new Intent(Intent.ACTION_SEND).setType(MIME_TYPE).putExtra(Intent.EXTRA_STREAM,uri).putExtra(Intent.EXTRA_TITLE,FILE_NAME)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    send.setClipData(ClipData.newUri(a.getContentResolver(),"Haiagaru設定",uri));
                    a.startActivity(Intent.createChooser(send,"Haiagaru設定を共有"));
                });
            }catch(Exception e){error(a,e);}});
        }catch(Exception e){error(a,e);}
    }
    public static void open(Activity a){
        a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE),OPEN);
    }
    static void load(Activity a,Uri uri){
        if(uri==null){a.finish();return;}
        catalog(a);
        IO.execute(()->{try{
            String scheme=uri.getScheme();if(!"content".equals(scheme)&&!"file".equals(scheme))throw new IOException("設定ファイルを選択してください");
            JSONObject data;
            try(InputStream in=a.getContentResolver().openInputStream(uri);ByteArrayOutputStream out=new ByteArrayOutputStream()){
                if(in==null)throw new IOException("ファイルを開けません");
                byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>MAX_BYTES)throw new IOException("設定ファイルは512KiBまでです");out.write(b,0,n);}
                data=new JSONObject(out.toString("UTF-8"));
            }
            confirmImport(a, validate(data), false);
        }catch(Exception e){error(a,e);}});
    }

    static void loadLink(Activity a, String url) {
        if (!SettingsProfileLink.hasLinkShape(url)) {
            error(a, new IOException("対応していない設定共有リンクです。"));
            return;
        }
        catalog(a);
        IO.execute(() -> {
            try {
                JSONObject snapshot = new JSONObject(SettingsProfileLink.decode(url, MAX_BYTES));
                confirmImport(a, validate(snapshot), true);
            } catch (Exception failure) {
                error(a, failure);
            }
        });
    }

    private static void confirmImport(Activity a, Map<String, Object> accepted, boolean link) {
        a.runOnUiThread(() -> {
            if (a.isFinishing() || a.isDestroyed()) return;
            new HaiagaruDialog.Builder(a).setTitle(link ? "設定共有リンクを適用" : "Haiagaru設定を読み込む")
                    .setMessage(accepted.size() + "項目の表示・動作設定を上書きします。認証情報・履歴・NG登録・標準ツールバー設定は含みません。\n\n"
                            + android.text.TextUtils.join("、", accepted.keySet()))
                    .setNegativeButton("キャンセル", (d, w) -> a.finish())
                    .setPositiveButton(link ? "適用" : "読み込む", (d, w) -> IO.execute(() -> {
                        boolean saved = apply(a, accepted);
                        a.runOnUiThread(() -> {
                            if (a.isFinishing() || a.isDestroyed()) return;
                            if (!saved) {
                                error(a, new IOException("設定の保存に失敗しました"));
                                return;
                            }
                            Haiagaru.refreshBoardListAfterReadSortChange();
                            SettingsRestart.confirm(a, a::finish);
                        });
                    })).setOnCancelListener(d -> a.finish()).show();
        });
    }

    private static void error(Activity a,Exception e){a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())new HaiagaruDialog.Builder(a)
        .setTitle("設定ファイル").setMessage(e.getMessage()).setPositiveButton("閉じる",(d,w)->{if(a instanceof SettingsImportActivity || a instanceof SettingLinkActivity)a.finish();}).show();});}
    private SettingsProfiles(){}
    /** Existing optional settings only. Native ChMate settings and user data stay outside this map. */
    static Map<String,Object> adsOnlyValues(){
        Map<String,Object> out=new LinkedHashMap<>();
        for(Map.Entry<String,Rule> entry:RULES.entrySet())
            if(entry.getValue().accepts(false) && !FastUiAnimations.KEY.equals(entry.getKey()))out.put(entry.getKey(),false);
        out.put("hideAd",true);
        out.put("chtoio",true);
        out.put(FastUiAnimations.KEY,true);
        out.put(VideoPlaybackDestination.MODE,VideoPlaybackDestination.STANDARD);
        out.put("settingsOptionLinksEnabled",true);
        out.put(Haiagaru.HIDE_DEVICE_INFO_ONLY_WARNING,true);
        out.put("urlVideoFetchMode",3);
        out.put(GifAutoFetchPolicy.KEY,3);
        out.put(MobileMediaPolicy.IMAGE,1);
        out.put(MobileMediaPolicy.LIST,1);
        out.put(MobileMediaPolicy.WEB,1);
        out.put(MobileMediaPolicy.X,1);
        return out;
    }
    static Map<String,Object> minimalValues(){return minimalValues(false);}
    static Map<String,Object> minimalValues(boolean adsOnly){
        if(adsOnly)return adsOnlyValues();
        Map<String,Object> out=new LinkedHashMap<>();
        for (String key : new String[]{"popularReplyPopup","popularReplyDirect","siteCardsEnabled",
                "xPostPreviewEnabled",ThreadScopedNg.ENABLED}) out.put(key,false);
        for(String key:new String[]{"edgeReporterId","edgeReporterBoardList","dedicatedViewerEnabled","kyodemoEnhancedViewer","automaticDat",
                "hideAd","chtoio","videoViewerEnabled","videoYoutubeEnabled","urlImageFetchEnabled","videoFrameThumbnailsEnabled","wacchoiSearchEnabled","showEdgeSearch",
                UpdateConnectionHeaders.KEY,"fast191UpdateConnect","optimize191UpdateProgress",
                "settingsOptionLinksEnabled",ReporterSearchUi.ENABLED,ChMateMultiGesture.ENABLE_KEY,
                Haiagaru.HIDE_DEVICE_INFO_ONLY_WARNING})out.put(key,true);
        ExpertSettings.enableOptimizations(out);
        out.put(FastUiAnimations.KEY,true);
        out.put(PosterIdChainNg.PERFORMANCE_KEY,true);
        out.put(VideoPlaybackDestination.MODE,VideoPlaybackDestination.STANDARD);
        out.put("urlVideoFetchMode",0);
        out.put(GifAutoFetchPolicy.KEY,6);
        out.put(MobileMediaPolicy.IMAGE,3);
        out.put(MobileMediaPolicy.LIST,2);
        out.put(MobileMediaPolicy.WEB,2);
        out.put(MobileMediaPolicy.X,2);
        return out;
    }
}
