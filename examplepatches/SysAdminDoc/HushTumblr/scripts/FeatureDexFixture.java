import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.immutable.ImmutableField;
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter;
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22b;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22t;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22x;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction23x;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference;
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Small compiled outputs with safe registers but incorrect family installation or mutation contracts. */
public final class FeatureDexFixture {
    private static final String BASE = "Lapp/hushtumblr/extension/tumblr/";
    private static final String STATUS = BASE + "settings/SettingsStatus;";
    private static final String ENTRY = BASE + "settings/SettingsEntry;";
    private static final String UTILS = "Lapp/hushtumblr/extension/shared/Utils;";
    // Tumblr's application inherits onCreate from com.tumblr.CoreApp, and its launcher inherits
    // onNewIntent from an AndroidX activity, so the settings hooks land in a superclass of each.
    // Each ends at the framework class the real one does, since a hook's argument is held to the
    // type it takes, and a stand-in ending at Object would be a Context that isn't one.
    private static final String APP = "Lcom/tumblr/App;";
    private static final String CORE_APP = "Lcom/tumblr/CoreApp;";
    private static final String ACTIVITY = "Lcom/tumblr/ui/activity/JumpoffActivity;";
    private static final String COMPONENT_ACTIVITY = "Lfixture/ComponentActivity;";
    // A blog's posts page is a subclass of the page every blog, likes and search page starts from.
    private static final String TIMELINE_RESPONSE = "Lcom/tumblr/rumblr/response/timeline/TimelineResponse;";
    private static final String POSTS_RESPONSE = "Lcom/tumblr/rumblr/response/timeline/PostsResponse;";
    // The SDK launch providers, held to ContentProvider like the real ones, since each hook takes one.
    private static final String PROVIDER = "Landroid/content/ContentProvider;";
    private static final String AUDIENCE = "Lcom/facebook/ads/internal/dynamicloading/DynamicLoaderFactory;";
    private static final String AUDIENCE_FALLBACK = "Lcom/facebook/ads/internal/dynamicloading/DynamicLoaderFallback;";
    private static final String AUDIENCE_LOADER = "Lcom/facebook/ads/internal/dynamicloading/DynamicLoader;";
    private static final String MOBILE_ADS = "Lcom/google/android/gms/ads/MobileAdsInitProvider;";
    private static final String MOBILE_ADS_START = "Lcom/google/android/gms/ads/MobileAds;";
    private static final String VUNGLE = "Lcom/vungle/ads/VungleProvider;";
    private static final String LIVERAMP = "Lcom/liveramp/ats/LRInitProvider;";
    private static final String NIMBUS = "Lcom/tumblr/startup/NimbusStartupInitializer;";
    private static final String SDK_STARTUP = BASE + "privacy/SdkStartup;";
    private static final String CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;";
    private static final String CRASH_SETUP = "Lfixture/CrashSetup;";
    private static final String APPLICATION = "Landroid/app/Application;";
    private static final String ROW_HOLDER = "Lcom/tumblr/ui/widget/graywater/viewholder/BaseViewHolder;";
    private static final String LIST_HOLDER = "Landroidx/recyclerview/widget/RecyclerView$d0;";
    private static final String PROMOTE_POST = "Lcom/tumblr/rumblr/communities/PostOverflowMenuItem$PromotePost;";
    private static final Map<String, String> SUPERCLASSES = Map.of(APP, CORE_APP, ACTIVITY, COMPONENT_ACTIVITY,
            CORE_APP, "Landroid/app/Application;", COMPONENT_ACTIVITY, "Landroid/app/Activity;", POSTS_RESPONSE, TIMELINE_RESPONSE,
            "Lfixture/PostSpacing;", "Landroidx/recyclerview/widget/RecyclerView$o;", MOBILE_ADS, PROVIDER,
            VUNGLE, PROVIDER, LIVERAMP, PROVIDER, PROMOTE_POST, "Lcom/tumblr/rumblr/communities/PostOverflowMenuItem;");
    private static final String VOID = "V";
    private static final String OBJECT = "Ljava/lang/Object;";
    private static final String LIST = "Ljava/util/List;";
    private static final String CONTEXT = "Landroid/content/Context;";
    private static final String INTENT = "Landroid/content/Intent;";
    private static final String STRING = "Ljava/lang/String;";
    private static final String MANAGER = "Landroid/content/pm/ShortcutManager;";
    private static final String PUBLISHER = "Lfixture/ShortcutPublisher;";
    private static final String INFO = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient$Info;";
    private static final String ADVERTISING = BASE + "privacy/AdvertisingId;";
    private static final String HEADERS = "Lfixture/FirebaseHeaders;";
    private static final String PUSH = BASE + "notifications/PushNotifications;";
    private static final String URL = "Ljava/net/URL;";
    private static final String HTTP = "Ljava/net/HttpURLConnection;";
    private static final String CONNECTION = "Ljava/net/URLConnection;";
    private static final String POST = "Lcom/tumblr/rumblr/model/post/Post;";
    private static final String SHORT_COMMUNITY_INFO = "Lcom/tumblr/rumblr/communities/ShortCommunityInfo;";
    private static final String COMMUNITY_POST = "Lapp/hushtumblr/extension/tumblr/timeline/HushCommunityPost;";
    private static final String POST_STATE = "Lapp/hushtumblr/extension/tumblr/timeline/HushPostState;";
    private static final String HEADER = "Lcom/tumblr/rumblr/model/post/PostHeaderContext;";
    private static final String PAID_POST = BASE + "timeline/HushPaidPost;";
    private static final String TIMELINE_FILTER = BASE + "timeline/TimelineFilter;";
    private static final String TIMELINE_PAGING = BASE + "timeline/TimelinePaging;";
    private static final String TIMELINE_FRAGMENT = "Lcom/tumblr/ui/fragment/TimelineFragment;";
    private static final String PAGINATION_FRAGMENT = "Lcom/tumblr/ui/fragment/PaginationFragment;";
    private static final String PAGE_LINKS = "Lcom/tumblr/timeline/model/link/TimelinePaginationLink;";
    private static final String PAGE_LINK = "Lcom/tumblr/timeline/model/link/Link;";
    private static final String LOAD_TYPE = "Lman;";
    private static final String FEATURE = "Lfixture/Feature;";
    private static final String FEATURE_CHECK = "Lfixture/FeatureCheck;";
    private static final String FEATURE_SWITCHES = BASE + "flags/FeatureSwitches;";
    private static final String REBLOG_TRAIL = "Lcom/tumblr/rumblr/model/post/ReblogTrail;";
    private static final String TEXT_BLOCK = "Lcom/tumblr/rumblr/model/post/blocks/TextBlock;";
    private static final String ACTIVITY_NOTIFICATION = "Lcom/tumblr/rumblr/model/activity/ActivityNotification;";
    private static final String ACTIVITY_TYPE = "Lcom/tumblr/rumblr/model/activity/ActivityNotificationType;";
    private static final String HUSH_ACTIVITY = BASE + "notifications/HushActivityNotification;";
    private static final String ACTIVITY_FILTER = BASE + "notifications/ActivityNotifications;";
    private static final List<String> MUTUAL_ITEMS = List.of("Like", "Reblog", "ReblogNaked", "Reply", "ReplyToComment", "NoteMention", "UserMention",
            "Follower", "Ask", "AskAnswer", "Boop");
    private static final List<String> MUTED_ITEMS = List.of("Like", "Reblog", "ReblogNaked", "Reply", "ReplyToComment", "LikeRollup",
            "ReblogNakedRollup", "CommunityReactionCount");
    private static final String ACTIVITY_RESPONSE = "Lcom/tumblr/rumblr/response/ActivityNotificationsResponse;";
    private static final String PUSH_RESPONSE = "Lcom/tumblr/rumblr/response/NotificationsResponse;";
    private static final String CAROUSEL = "Lcom/tumblr/rumblr/model/carousel/Carousel;";
    private static final String POST_HEADER = "Lcom/tumblr/ui/widget/PostCardHeader;";
    private static final String POST_PARTS = BASE + "ui/PostParts;";
    private static final String REBLOG_HEADER = "Lcom/tumblr/ui/widget/graywater/viewholder/ReblogHeaderViewHolder;";
    private static final String TRAIL_HEADER = "Lfixture/TrailHeader;";
    private static final String FOOTER = BASE + "ui/PostFooter;";
    private static final String COMMUNITY_FOOTER = "Lcom/tumblr/ui/widget/CommunityPostCardFooter;";
    private static final String BAR = "Lfixture/BottomBar;";
    private static final String TIMESTAMPS = BASE + "ui/PostTimestamps;";
    private static final String USER_INFO = "Lcom/tumblr/UserInfo;";
    private static final String IMAGE_BLOCK = "Lcom/tumblr/rumblr/model/post/blocks/ImageBlock;";
    private static final String PHOTO_CONTAINER = "Lcom/tumblr/ui/widget/graywater/viewholder/PhotoContainer;";
    private static final String PHOTO_HOLDER = "Lcom/tumblr/ui/widget/graywater/viewholder/PhotoViewHolder;";
    private static final String PHOTO_ROW_ITEM = "Lcom/tumblr/ui/widget/graywater/viewholder/PhotosetRowItem;";
    private static final String PHOTO_BINDER = "Lg9b$a;";
    private static final String GALLERY_BINDER = "Le1g;";
    private static final String GALLERY_ROW = "Lb1g;";
    private static final String ALT_TEXT = BASE + "ui/AltTextCaptions;";
    private static final String IMAGE_DESCRIPTION = BASE + "ui/HushImageDescription;";
    private static final String IMAGE_CONTAINER = BASE + "ui/HushImageContainer;";
    private static final String IMAGE_ROW = BASE + "ui/HushImageRow;";
    private static final List<String> SHORTCUTS = List.of("pushDynamicShortcut", "addDynamicShortcuts", "setDynamicShortcuts", "updateShortcuts", "removeAllDynamicShortcuts");
    private static final Map<String, String[]> FAMILIES = new LinkedHashMap<>();
    private static final Map<String, Boolean> FLAGS = new LinkedHashMap<>();
    /**
     * No fixture dex carries Explore's header presenter, the reblog trail entry, the Read more
     * binder, the footer's count, the dashboard's tabs, a notes screen's arguments, a post text's
     * gesture listener, the badge helper, Tumblr's event log, the footer's row, a post's layout or the
     * avatar builder, so those capabilities are off.
     */
    private static final Set<String> ABSENT = Set.of("exploreHeaderAd", "longTrailRows", "longPostExpand", "readableCounts",
            "forYouTab", "replyKeyboard", "adSdkStartup", "liveRampStartup", "crashReports", "krakenEvents", "postTextSelection", "nameBadges", "filteredCoverTags", "footerLayout",
            "askPosts", "avatarShapes");
    private static final List<String> SMALL_CASES = new ArrayList<>();
    private static final String WRAPPED_TAGS = "Lcom/tumblr/ui/widget/PostCardWrappedTags;";
    private static final String TAG_CHIP = "Lcom/tumblr/ui/widget/TagChip;";
    private static final String PHOTO_FILE = "Lcom/tumblr/rumblr/model/post/blocks/MediaItem;", BLOCK_POST = "Ljr2;";
    private static final String PHOTO_MENU = "Lphotomenu;", PAGE_PHOTO_MENU = "Lpagephotomenu;";
    private static final String TAG_LISTENER = "Lcom/tumblr/ui/widget/t$b;";
    private static final String TAG_NAVIGATION = "Lcom/tumblr/analytics/NavigationState;";
    private static final String TAG_BLOG = "Lcom/tumblr/bloginfo/BlogInfo;";
    private static final String TAG_SCREEN = "Lcom/tumblr/analytics/ScreenType;";
    private static final String TAG_SEARCH = "Lcom/tumblr/ui/activity/GraywaterBlogSearchActivity;";
    private static final String HUSH_TAG_BLOG = BASE + "ui/HushTagBlog;";
    private static final String BLOG_TAGS = BASE + "ui/BlogTags;";

    private static ImmutableMethodReference ref(String type, String name, String result, String... parameters) {
        return new ImmutableMethodReference(type, name, Arrays.asList(parameters), result);
    }

    private static Instruction invoke(Opcode opcode, ImmutableMethodReference ref, int... registers) {
        int[] words = new int[5];
        System.arraycopy(registers, 0, words, 0, registers.length);
        return new ImmutableInstruction35c(opcode, registers.length, words[0], words[1], words[2], words[3], words[4], ref);
    }

    private static Method method(String owner, String name, String result, boolean isStatic, int registers, List<Instruction> body, String... parameters) {
        List<ImmutableMethodParameter> types = new ArrayList<>();
        for (String parameter : parameters) types.add(new ImmutableMethodParameter(parameter, Set.of(), null));
        return new ImmutableMethod(owner, name, types, result,
                AccessFlags.PUBLIC.getValue() | (isStatic ? AccessFlags.STATIC.getValue() : 0), Set.of(), Set.of(),
                new ImmutableMethodImplementation(registers, body, List.of(), List.of()));
    }

    private static ClassDef type(String owner, List<Method> methods) {
        boolean bridge = owner.startsWith(BASE + "timeline/Hush") || owner.startsWith(BASE + "ui/Hush") || owner.startsWith(BASE + "notifications/Hush")
                || owner.equals(ACTIVITY_NOTIFICATION) || owner.equals(PHOTO_CONTAINER) || owner.equals(GALLERY_ROW);
        List<String> interfaces = new ArrayList<>();
        if (owner.equals(POST) && methods.stream().anyMatch(m -> m.getName().equals("hushFollowed"))) interfaces.add(PAID_POST);
        if (owner.equals(POST) && methods.stream().anyMatch(m -> m.getName().equals("hushCommunity"))) interfaces.add(COMMUNITY_POST);
        if (owner.equals(POST) && methods.stream().anyMatch(m -> m.getName().equals("hushState"))) interfaces.add(POST_STATE);
        if (methods.stream().anyMatch(m -> m.getName().equals("hushContent") || m.getName().equals("hushText")))
            interfaces.add(BASE + "timeline/" + (owner.equals(POST) ? "HushPost;" : owner.endsWith("ReblogTrail;") ? "HushTrail;" : "HushText;"));
        if (owner.equals(ACTIVITY_NOTIFICATION) && methods.stream().anyMatch(m -> m.getName().equals("hushNotificationType"))) interfaces.add(HUSH_ACTIVITY);
        if (!owner.startsWith(BASE) && methods.stream().anyMatch(m -> m.getName().equals("hushFromMutual"))) interfaces.add(BASE + "notifications/HushMutualActivity;");
        if (!owner.startsWith(BASE) && methods.stream().anyMatch(m -> m.getName().equals("hushPostMuted"))) interfaces.add(BASE + "notifications/HushMutedActivity;");
        if (owner.equals(IMAGE_BLOCK) && methods.stream().anyMatch(m -> m.getName().equals("hushAltText"))) interfaces.add(IMAGE_DESCRIPTION);
        if (owner.equals(IMAGE_BLOCK) && methods.stream().anyMatch(m -> m.getName().equals("hushPhotoSizes"))) interfaces.add(BASE + "ui/HushPhotoBlock;");
        if (owner.equals(PHOTO_FILE) && methods.stream().anyMatch(m -> m.getName().equals("hushPhotoUrl"))) interfaces.add(BASE + "ui/HushPhotoFile;");
        if (owner.equals(POST) && methods.stream().anyMatch(m -> m.getName().equals("hushPostId"))) interfaces.add(BASE + "timeline/HushPostIds;");
        if (owner.equals(BLOCK_POST) && methods.stream().anyMatch(m -> m.getName().equals("hushBlockPost"))) interfaces.add(BASE + "ui/HushBlockPost;");
        if (owner.equals(PHOTO_CONTAINER) && methods.stream().anyMatch(m -> m.getName().equals("hushImageFrame"))) interfaces.add(IMAGE_CONTAINER);
        if (owner.equals(GALLERY_ROW) && methods.stream().anyMatch(m -> m.getName().equals("hushImageItems"))) interfaces.add(IMAGE_ROW);
        if (owner.equals(PHOTO_HOLDER) || owner.equals(PHOTO_ROW_ITEM)) interfaces.add(PHOTO_CONTAINER);
        if (owner.equals(TAG_LISTENER)) interfaces.add("Landroid/view/View$OnClickListener;");
        if (owner.equals(TAG_LISTENER) && methods.stream().anyMatch(m -> m.getName().equals("hushTagBlogName"))) interfaces.add(HUSH_TAG_BLOG);
        List<ImmutableField> fields = new ArrayList<>();
        if (owner.equals(TAG_LISTENER)) for (String[] kept : List.of(new String[]{"a", TAG_NAVIGATION}, new String[]{"b", TAG_BLOG}))
            fields.add(new ImmutableField(owner, kept[0], kept[1], AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue(), null, Set.of(), Set.of()));
        if (owner.equals(POST) && methods.stream().anyMatch(m -> m.getName().equals("hushSetJsonPresence")))
            for (String name : List.of("hushRootTrailPresent", "hushPaidContextKnown")) fields.add(new ImmutableField(owner, name, "Z",
                    AccessFlags.PRIVATE.getValue(), null, Set.of(), Set.of()));
        if (owner.equals(LIST_HOLDER)) for (String name : List.of("a", "b")) fields.add(new ImmutableField(owner, name, "Landroid/view/View;",
                name.equals("a") ? AccessFlags.PUBLIC.getValue() | AccessFlags.FINAL.getValue() : 0, null, Set.of(), Set.of()));
        if (owner.equals(PHOTO_BINDER)) for (String name : List.of("c", "d")) fields.add(new ImmutableField(owner, name, IMAGE_BLOCK,
                AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue(), null, Set.of(), Set.of()));
        if (owner.equals(ALT_TEXT) && methods.stream().anyMatch(m -> m.getName().equals("clearGallery")))
            fields.add(new ImmutableField(owner, "CAPTIONS", "Ljava/util/Map;",
                    AccessFlags.PRIVATE.getValue() | AccessFlags.STATIC.getValue() | AccessFlags.FINAL.getValue(), null, Set.of(), Set.of()));
        return new ImmutableClassDef(owner, AccessFlags.PUBLIC.getValue() | (bridge ? AccessFlags.INTERFACE.getValue() | AccessFlags.ABSTRACT.getValue() : 0),
                owner.equals(FEATURE) || owner.equals(ACTIVITY_TYPE) ? "Ljava/lang/Enum;" : owner.equals(TAG_CHIP) ? "Landroidx/appcompat/widget/AppCompatTextView;" : owner.equals(PAGE_PHOTO_MENU) ? PHOTO_MENU : owner.equals(ROW_HOLDER) ? LIST_HOLDER : owner.equals(COMMUNITY_FOOTER)
                        ? "Landroid/view/ViewGroup;" : SUPERCLASSES.getOrDefault(owner, OBJECT), interfaces, null,
                Set.of(), fields, methods);
    }

    private static Method abstractMethod(String owner, String name, String result) {
        return new ImmutableMethod(owner, name, List.of(), result, AccessFlags.PUBLIC.getValue() | AccessFlags.ABSTRACT.getValue(),
                Set.of(), Set.of(), null);
    }

    private static Instruction end() { return new ImmutableInstruction10x(Opcode.RETURN_VOID); }
    private static Instruction literal(String text, int register) {
        return new ImmutableInstruction21c(Opcode.CONST_STRING, register, new ImmutableStringReference(text));
    }

    private static Map<String, List<Method>> hosts(boolean patched) {
        Map<String, List<Method>> classes = new LinkedHashMap<>();
        List<Instruction> app = new ArrayList<>();
        if (patched) {
            app.add(invoke(Opcode.INVOKE_STATIC, ref(UTILS, "setContext", VOID, CONTEXT), 0));
            app.add(invoke(Opcode.INVOKE_STATIC, ref(ENTRY, "onApplicationCreate", VOID)));
        }
        app.add(end());
        classes.put(APP, new ArrayList<>());
        classes.put(CORE_APP, new ArrayList<>(List.of(method(CORE_APP, "onCreate", VOID, false, 1, app))));
        List<Instruction> create = new ArrayList<>();
        if (patched) create.add(invoke(Opcode.INVOKE_STATIC, ref(ENTRY, "onActivityCreate", VOID, "Landroid/app/Activity;"), 0));
        create.add(end());
        List<Instruction> intent = new ArrayList<>();
        if (patched) intent.add(invoke(Opcode.INVOKE_STATIC, ref(ENTRY, "onNewIntent", VOID, "Landroid/app/Activity;", INTENT), 0, 1));
        intent.add(end());
        classes.put(ACTIVITY, new ArrayList<>(List.of(method(ACTIVITY, "onCreate", VOID, false, 2, create, "Landroid/os/Bundle;"))));
        classes.put(COMPONENT_ACTIVITY, new ArrayList<>(List.of(method(COMPONENT_ACTIVITY, "onNewIntent", VOID, false, 2, intent, INTENT))));
        shortcuts(classes, patched, "good");
        return classes;
    }

    private static void extensions(Map<String, List<Method>> classes) {
        List<Method> flags = new ArrayList<>();
        FLAGS.forEach((name, value) -> flags.add(method(STATUS, name, "Z", true, 1,
                List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, value ? 1 : 0), new ImmutableInstruction11x(Opcode.RETURN, 0)))));
        classes.put(STATUS, flags);
        classes.put(UTILS, List.of(method(UTILS, "setContext", VOID, true, 1, List.of(end()), CONTEXT),
                method(UTILS, "settingsReady", "Z", true, 1,
                        List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 1), new ImmutableInstruction11x(Opcode.RETURN, 0)))));
        List<Method> entry = new ArrayList<>(List.of(
                method(ENTRY, "onApplicationCreate", VOID, true, 1, List.of(end())),
                method(ENTRY, "onActivityCreate", VOID, true, 1, List.of(end()), "Landroid/app/Activity;"),
                method(ENTRY, "onNewIntent", VOID, true, 2, List.of(end()), "Landroid/app/Activity;", INTENT)));
        for (Method m : classes.getOrDefault(ENTRY, List.of())) if (SHORTCUTS.contains(m.getName())) entry.add(m);
        classes.put(ENTRY, entry);
    }

    private static Instruction readiness() { return invoke(Opcode.INVOKE_STATIC, ref(UTILS, "settingsReady", "Z")); }

    private static void shortcuts(Map<String, List<Method>> classes, boolean patched, String variant) {
        List<Instruction> publisher = new ArrayList<>();
        List<Method> wrappers = new ArrayList<>();
        for (String name : SHORTCUTS) {
            String[] parameters = name.equals("removeAllDynamicShortcuts") ? new String[]{}
                    : new String[]{name.equals("pushDynamicShortcut") ? "Landroid/content/pm/ShortcutInfo;" : LIST};
            String result = name.equals("pushDynamicShortcut") || parameters.length == 0 ? VOID : "Z";
            int[] hostArgs = parameters.length == 0 ? new int[]{1} : new int[]{1, name.equals("pushDynamicShortcut") ? 2 : 3};
            List<String> wrapperParameters = new ArrayList<>(List.of(MANAGER)); wrapperParameters.addAll(Arrays.asList(parameters));
            publisher.add(invoke(patched ? Opcode.INVOKE_STATIC : Opcode.INVOKE_VIRTUAL,
                    patched ? ref(ENTRY, name, result, wrapperParameters.toArray(String[]::new)) : ref(MANAGER, name, result, parameters), hostArgs));
            if (!result.equals(VOID)) publisher.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0));
            if (!patched) continue;
            List<Instruction> body = new ArrayList<>();
            if (variant.equals(name)) {
                if (result.equals(VOID)) body.add(end());
                else { body.add(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0)); body.add(new ImmutableInstruction11x(Opcode.RETURN, 0)); }
            }
            if (variant.equals("branch-good") && name.equals("pushDynamicShortcut")) {
                body.add(new ImmutableInstruction10t(Opcode.GOTO, 2)); body.add(end());
            }
            body.add(invoke(Opcode.INVOKE_VIRTUAL, ref(MANAGER, name, result, parameters), parameters.length == 0 ? new int[]{1} : new int[]{1, 2}));
            if (!result.equals(VOID)) body.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0));
            body.add(result.equals(VOID) ? end() : new ImmutableInstruction11x(Opcode.RETURN, 0));
            wrappers.add(method(ENTRY, name, result, true, wrapperParameters.size() + 1, body, wrapperParameters.toArray(String[]::new)));
        }
        publisher.add(end());
        classes.put(PUBLISHER, List.of(method(PUBLISHER, "publish", VOID, true, 4, publisher, MANAGER, "Landroid/content/pm/ShortcutInfo;", LIST)));
        if (patched) classes.put(ENTRY, wrappers);
    }

    static void initialize(Path contracts) throws Exception {
        FAMILIES.clear();
        FLAGS.clear();
        for (String line : Files.readAllLines(contracts, StandardCharsets.UTF_8)) if (line.startsWith("family|")) {
            String[] values = line.trim().split("\\|", -1);
            FAMILIES.put(values[1], new String[]{values[2], values[3]});
            FLAGS.put(values[1], false);
            for (String cap : capabilities(values[1])) FLAGS.put(cap, false);
        }
    }

    static Map<String, ClassDef> baseClasses(boolean patched) {
        Map<String, List<Method>> classes = hosts(patched);
        if (patched) extensions(classes);
        Map<String, ClassDef> defs = new LinkedHashMap<>();
        classes.forEach((owner, methods) -> defs.put(owner, type(owner, methods)));
        return defs;
    }

    static void addTimeline(Map<String, ClassDef> defs, boolean patched) {
        Map<String, List<Method>> classes = new LinkedHashMap<>();
        timeline(classes, patched);
        classes.forEach((owner, methods) -> defs.put(owner, type(owner, methods)));
    }

    static List<String> selected(String... families) {
        List<String> names = new ArrayList<>(List.of("HushTumblr settings"));
        for (String family : families) names.add(FAMILIES.get(family)[0]);
        return names;
    }

    static void enable(String name) {
        FLAGS.put(name, true);
        for (String cap : capabilities(name)) FLAGS.put(cap, !ABSENT.contains(cap));
    }

    /** A family's capability flags; none for a manifest-only family, whose contract column is empty. */
    private static List<String> capabilities(String family) {
        String column = FAMILIES.get(family)[1];
        return column.isEmpty() ? List.of() : List.of(column.split(","));
    }

    static void reset() { FLAGS.replaceAll((key, value) -> false); }

    private static void write(File root, String name, Map<String, List<Method>> classes, boolean patched, String... selected) throws Exception {
        if (patched) extensions(classes);
        if (name.equals("feature-no-status")) classes.remove(STATUS);
        if (name.equals("feature-nonboolean-status")) {
            List<Method> status = new ArrayList<>(classes.get(STATUS));
            status.set(0, method(STATUS, status.get(0).getName(), "Z", true, 1,
                    List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 2), new ImmutableInstruction11x(Opcode.RETURN, 0))));
            classes.put(STATUS, status);
        }
        List<ClassDef> defs = new ArrayList<>();
        classes.forEach((owner, methods) -> defs.add(type(owner, methods)));
        DexPool.writeTo(new File(root, name + ".dex").getPath(), new ImmutableDexFile(Opcodes.getDefault(), defs));
        if (patched) {
            Files.write(new File(root, name + ".selected").toPath(), selected(selected), StandardCharsets.UTF_8);
        }
    }

    /**
     * Google's advertising ID getters, with Hide advertising ID's answer hooks unless clean. Each
     * getter is v0 then this, and its hook takes the answer in v0 and hands back the one returned.
     */
    private static void advertisingId(Map<String, List<Method>> classes, String variant) {
        boolean hooked = !variant.equals("clean");
        ImmutableMethodReference idHook = ref(ADVERTISING, "id", STRING, STRING);
        List<Instruction> id = new ArrayList<>(List.of(literal(variant.equals("changed-original") ? "fixture-other-id" : "fixture-ad-id", 0)));
        List<Instruction> limit = new ArrayList<>(List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0)));
        if (hooked && !variant.equals("missing")) {
            for (int n = 0; n < (variant.equals("duplicate") ? 2 : 1); n++) {
                // The wrong register is this: still an object, so only the contract can see it.
                id.add(invoke(Opcode.INVOKE_STATIC, idHook, variant.equals("wrong-register") ? 1 : 0));
                id.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0));
            }
        }
        if (hooked) {
            limit.add(invoke(Opcode.INVOKE_STATIC, ref(ADVERTISING, "limitTracking", "Z", "Z"), 0));
            limit.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0));
        }
        id.add(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0));
        limit.add(new ImmutableInstruction11x(Opcode.RETURN, 0));
        List<Method> info = new ArrayList<>(List.of(method(INFO, "getId", STRING, false, 2, id),
                method(INFO, "isLimitAdTrackingEnabled", "Z", false, 2, limit)));
        if (variant.equals("misrouted")) info.add(method(INFO, "unrelated", VOID, true, 1,
                List.of(literal("fixture-ad-id", 0), invoke(Opcode.INVOKE_STATIC, idHook, 0), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), end())));
        classes.put(INFO, info);
        if (!hooked || variant.equals("missing-callee")) return;
        // Each hook is v0 then its parameter, and answers the parameter once settings are ready.
        List<Instruction> answer = new ArrayList<>();
        if (variant.equals("unreachable-control")) answer.add(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1));
        answer.addAll(List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)));
        List<Instruction> flag = List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 1));
        classes.put(ADVERTISING, List.of(method(ADVERTISING, "id", STRING, true, 2, answer, STRING),
                method(ADVERTISING, "limitTracking", "Z", true, 2, flag, "Z")));
    }

    /**
     * Firebase's request header builder the way Tumblr's build has it: the certificate header's name,
     * a call to the builder's own fingerprint method, that call's answer and the write, with Fix push
     * notifications' hook between the answer and the write unless clean. The builder is v0 the
     * connection, v1 a header name and v2 its value, then this, the URL and the API key.
     */
    private static void firebase(Map<String, List<Method>> classes, String variant) {
        ImmutableMethodReference write = ref(HTTP, "addRequestProperty", VOID, STRING, STRING);
        ImmutableMethodReference hook = ref(PUSH, "certificateHeader", STRING, CONNECTION, STRING);
        boolean hooked = !variant.equals("clean") && !variant.equals("missing");
        List<Instruction> body = new ArrayList<>(List.of(
                invoke(Opcode.INVOKE_VIRTUAL, ref(URL, "openConnection", CONNECTION), 4),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                new ImmutableInstruction21c(Opcode.CHECK_CAST, 0, new ImmutableTypeReference(HTTP)),
                literal("X-Android-Package", 1), literal("com.tumblr", 2), invoke(Opcode.INVOKE_VIRTUAL, write, 0, 1, 2),
                literal("X-Android-Cert", 1)));
        // Early is where the hook went in a build that wrote the fingerprint straight after the name.
        if (hooked && variant.equals("early")) {
            body.add(invoke(Opcode.INVOKE_STATIC, hook, 0, 2));
            body.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2));
        }
        body.add(invoke(Opcode.INVOKE_VIRTUAL, ref(HEADERS, "fingerprint", STRING), 3));
        body.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2));
        if (hooked && !variant.equals("early")) {
            // The wrong value is the header's name: still a String, so only the contract can see it.
            body.add(invoke(Opcode.INVOKE_STATIC, hook, 0, variant.equals("wrong-value") ? 1 : 2));
            body.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2));
        }
        body.add(invoke(Opcode.INVOKE_VIRTUAL, write, 0, 1, 2));
        body.add(literal("x-goog-api-key", 1));
        body.add(invoke(Opcode.INVOKE_VIRTUAL, write, 0, 1, 5));
        body.add(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0));
        classes.put(HEADERS, List.of(
                method(HEADERS, "fingerprint", STRING, false, 2, List.of(literal("Could not get fingerprint hash for package: ", 0),
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))),
                method(HEADERS, "headers", HTTP, false, 6, body, URL, STRING)));
        if (!hooked) return;
        classes.put(PUSH, List.of(method(PUSH, "certificateHeader", STRING, true, 3,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2)),
                CONNECTION, STRING)));
    }

    /** The shared hooks Hide ads needs before its dedicated paid-post bridge can be exercised. */
    private static void timeline(Map<String, List<Method>> classes, boolean hooked) {
        timeline(classes, hooked ? "good" : "clean");
    }

    private static void timeline(Map<String, List<Method>> classes, String variant) {
        boolean hooked = !variant.equals("clean");
        String pagination = "Lcom/tumblr/rumblr/model/PaginationLink;";
        for (String owner : List.of("Lcom/tumblr/rumblr/model/Timeline;", TIMELINE_RESPONSE)) {
            String[] parameters = owner.endsWith("Timeline;") ? new String[]{LIST, pagination} : new String[]{LIST, pagination, "Ljava/util/Map;"};
            List<Instruction> body = new ArrayList<>();
            boolean filter = hooked && !(variant.equals("missing") && owner.endsWith("TimelineResponse;"));
            if (filter && !variant.equals("late")) {
                body.add(invoke(Opcode.INVOKE_STATIC, ref(TIMELINE_FILTER, "filter", LIST, LIST), variant.equals("wrong-list") ? 2 : 1));
                body.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1));
            }
            body.add(invoke(Opcode.INVOKE_DIRECT, ref(OBJECT, "<init>", VOID), 0));
            if (filter && variant.equals("late")) body.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(TIMELINE_FILTER, "filter", LIST, LIST), 1),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)));
            body.add(end());
            classes.put(owner, List.of(method(owner, "<init>", VOID, false, parameters.length + 1, body, parameters)));
        }
        // The subclass keeps its own copy of the items it hands the base constructor, and reads that back.
        List<Instruction> copy = new ArrayList<>();
        if (hooked && !variant.equals("copy-missing")) copy.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(TIMELINE_FILTER, "filterKept", LIST, LIST), 1),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)));
        copy.addAll(List.of(invoke(Opcode.INVOKE_DIRECT, ref(TIMELINE_RESPONSE, "<init>", VOID, LIST, pagination, "Ljava/util/Map;"), 0, 1, 2, 3),
                member(Opcode.IPUT_OBJECT, 1, 0, POSTS_RESPONSE, "f", LIST), end()));
        classes.put(POSTS_RESPONSE, List.of(method(POSTS_RESPONSE, "<init>", VOID, false, 4, copy, LIST, pagination, "Ljava/util/Map;"),
                method(POSTS_RESPONSE, "getTimelineObjects", LIST, false, 2, List.of(member(Opcode.IGET_OBJECT, 0, 1, POSTS_RESPONSE, "f", LIST),
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)))));
        if (hooked) classes.put(TIMELINE_FILTER, List.of(method(TIMELINE_FILTER, "filter", LIST, true, 2,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), LIST),
                method(TIMELINE_FILTER, "filterKept", LIST, true, 2,
                        List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), LIST)));
        directPost(classes, variant);
        // The filter can empty a page, so the fragment's question about an empty page comes with it.
        paging(classes, hooked ? "good" : "clean");
    }

    /** The query that opens one post by itself, telling the extension the id right before it asks. */
    private static void directPost(Map<String, List<Method>> classes, String variant) {
        String service = "Lcom/tumblr/rumblr/TumblrService;";
        String directPosts = BASE + "timeline/DirectPosts;";
        Instruction told = invoke(Opcode.INVOKE_STATIC, ref(directPosts, "opening", VOID, STRING), variant.equals("direct-wrong-id") ? 0 : 1);
        boolean before = !variant.equals("clean") && !variant.equals("direct-missing") && !variant.equals("direct-late");
        List<Instruction> body = new ArrayList<>(List.of(literal("blog", 0), literal("55", 1)));
        if (before) body.add(told);
        body.addAll(List.of(invoke(Opcode.INVOKE_INTERFACE, ref(service, "postPermalink", "Lretrofit2/Call;", STRING, STRING), 2, 0, 1),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)));
        if (variant.equals("direct-late")) body.add(told);
        body.add(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0));
        String query = "Lfixture/PostQuery;";
        classes.put(query, List.of(method(query, "b", "Lretrofit2/Call;", false, 3, body, service)));
        if (!variant.equals("clean")) classes.put(directPosts, List.of(method(directPosts, "opening", VOID, true, 2,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), STRING)));
    }

    private static Instruction member(Opcode opcode, int value, int receiver, String owner, String name, String type) {
        return new ImmutableInstruction22c(opcode, value, receiver, new ImmutableFieldReference(owner, name, type));
    }

    private static Instruction loadType(int register) {
        return new ImmutableInstruction21c(Opcode.SGET_OBJECT, register, new ImmutableFieldReference(LOAD_TYPE, "PAGINATION", LOAD_TYPE));
    }

    /**
     * A timeline fragment as Tumblr's page delivery leaves it: this in v3, the load type in v4, the
     * items in v5, the page links in v6, the extras in v7 and the cache flag in v8. An empty page
     * returns for a next page and shows the empty view for a first one; any other drops the request,
     * settles the load and keeps the links. Unless clean, the paging question sits right after the
     * kept isEmpty() answer.
     */
    static List<Method> pagingMethods(String variant) {
        ImmutableMethodReference load = ref(TIMELINE_FRAGMENT, "y6", VOID, LOAD_TYPE, "Z");
        ImmutableMethodReference emptyView = ref(TIMELINE_FRAGMENT, "N4", VOID), settle = ref(TIMELINE_FRAGMENT, "R5", VOID, LOAD_TYPE);
        List<Instruction> body = new ArrayList<>(List.of(
                invoke(Opcode.INVOKE_INTERFACE, ref(LIST, "isEmpty", "Z"), 5), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 7),
                new ImmutableInstruction11n(Opcode.CONST_4, 1, 1), new ImmutableInstruction21t(Opcode.IF_EQZ, 7, 0),
                loadType(5), new ImmutableInstruction22t(Opcode.IF_NE, 4, 5, 0),
                invoke(Opcode.INVOKE_VIRTUAL, ref(TIMELINE_FRAGMENT, "Q5", VOID), 3), end(),
                member(Opcode.IPUT_BOOLEAN, 1, 3, PAGINATION_FRAGMENT, "l", "Z"), invoke(Opcode.INVOKE_VIRTUAL, emptyView, 3), end(),
                new ImmutableInstruction11n(Opcode.CONST_4, 7, 0), member(Opcode.IPUT_OBJECT, 7, 3, TIMELINE_FRAGMENT, "X", "Lretrofit2/Call;"),
                invoke(Opcode.INVOKE_VIRTUAL, settle, 3, 4),
                member(Opcode.IPUT_OBJECT, 6, 3, PAGINATION_FRAGMENT, "k", "Landroid/os/Parcelable;"),
                member(Opcode.IPUT_BOOLEAN, 7, 3, PAGINATION_FRAGMENT, "l", "Z"),
                invoke(Opcode.INVOKE_VIRTUAL, ref(PAGE_LINKS, "d", PAGE_LINK), 6), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 6), end()));
        captionBranch(body, 3, 11); captionBranch(body, 5, 8);
        if (!variant.equals("clean") && !variant.equals("missing")) {
            int at = variant.equals("late") ? 3 : 2;
            List<Instruction> hook = new ArrayList<>(List.of(
                    new ImmutableInstruction11n(Opcode.CONST_4, 1, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 6, 0),
                    invoke(Opcode.INVOKE_VIRTUAL, ref(PAGE_LINKS, variant.equals("wrong-next") ? "f" : "d", PAGE_LINK), 6),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
                    invoke(Opcode.INVOKE_STATIC, ref(TIMELINE_PAGING, "onPage", "I", OBJECT, OBJECT, OBJECT, "Z"), 3, 4, 1, 7),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT, 1), new ImmutableInstruction21t(Opcode.IF_EQZ, 1, 0),
                    new ImmutableInstruction11n(Opcode.CONST_4, 7, 1), new ImmutableInstruction22t(Opcode.IF_EQ, 1, 7, 0),
                    member(Opcode.IPUT_BOOLEAN, 7, 3, PAGINATION_FRAGMENT, variant.equals("wrong-flag") ? "m" : "l", "Z"),
                    invoke(Opcode.INVOKE_VIRTUAL, emptyView, 3), end(),
                    member(Opcode.IPUT_OBJECT, 6, 3, PAGINATION_FRAGMENT, "k", "Landroid/os/Parcelable;"), loadType(1),
                    new ImmutableInstruction22t(Opcode.IF_EQ, 4, 1, 0), invoke(Opcode.INVOKE_VIRTUAL, settle, 3, 4),
                    invoke(Opcode.INVOKE_VIRTUAL, variant.equals("wrong-load") ? ref(TIMELINE_FRAGMENT, "z6", VOID, LOAD_TYPE, "Z") : load, 3, 1, 7), end()));
            body.addAll(at, hook);
            // Tumblr's own two branches moved with their targets, and the block's four land inside it or right after.
            captionBranch(body, at + 1, at + 4); captionBranch(body, at + 6, at + 18); captionBranch(body, at + 8, at + 12);
            captionBranch(body, at + 14, at + 16); captionBranch(body, 21, 29); captionBranch(body, 23, 26);
        }
        return List.of(method(TIMELINE_FRAGMENT, "n4", VOID, false, 9, body, LOAD_TYPE, LIST, PAGE_LINKS, "Ljava/util/Map;", "Z"),
                method(TIMELINE_FRAGMENT, "y6", VOID, false, 3, List.of(end()), LOAD_TYPE, "Z"),
                // The fragment's own next-page call, made when a scroll nears the end.
                method(TIMELINE_FRAGMENT, "b6", VOID, false, 3,
                        List.of(loadType(0), new ImmutableInstruction11n(Opcode.CONST_4, 1, 1), invoke(Opcode.INVOKE_VIRTUAL, load, 2, 0, 1), end())),
                method(TIMELINE_FRAGMENT, "N4", VOID, false, 1, List.of(end())), method(TIMELINE_FRAGMENT, "Q5", VOID, false, 1, List.of(end())),
                method(TIMELINE_FRAGMENT, "R5", VOID, false, 2, List.of(end()), LOAD_TYPE));
    }

    /** The timeline fragment, with the hook that asks what to do with an emptied page unless clean. */
    private static void paging(Map<String, List<Method>> classes, String variant) {
        List<Method> screen = new ArrayList<>(pagingMethods(variant));
        classes.getOrDefault(TIMELINE_FRAGMENT, List.of()).stream().filter(m -> m.getName().equals("y")).forEach(screen::add);
        classes.put(TIMELINE_FRAGMENT, screen);
        if (variant.equals("clean")) return;
        List<Instruction> answer = new ArrayList<>();
        if (!variant.equals("uncontrolled")) answer.addAll(List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        answer.addAll(List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)));
        classes.put(TIMELINE_PAGING, List.of(method(TIMELINE_PAGING, "onPage", "I", true, 5, answer, OBJECT, OBJECT, OBJECT, "Z")));
    }

    private static void carousel(Map<String, List<Method>> classes, String variant) {
        model(classes, CAROUSEL, new LinkedHashMap<>(Map.of("elements", ref(CAROUSEL, "items", LIST), "other", ref(CAROUSEL, "otherItems", LIST))));
        if (variant.equals("clean")) return;
        List<Method> hooks = new ArrayList<>(classes.getOrDefault(TIMELINE_FILTER, List.of()));
        if (!variant.equals("missing")) hooks.add(method(TIMELINE_FILTER, "carouselItems", LIST, true, 1,
                variant.equals("null") ? List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))
                        : List.of(new ImmutableInstruction21c(Opcode.CHECK_CAST, 0, new ImmutableTypeReference(CAROUSEL)),
                        invoke(Opcode.INVOKE_VIRTUAL, ref(CAROUSEL, variant.equals("wrong-getter") ? "otherItems" : "items", LIST), 0),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), OBJECT));
        classes.put(TIMELINE_FILTER, hooks);
    }

    private static List<Instruction> guard(String owner, String name, boolean yes, String variant) {
        if (variant.equals("clean") || variant.equals("missing")) return new ArrayList<>();
        List<Instruction> body = new ArrayList<>(List.of(invoke(Opcode.INVOKE_STATIC, ref(owner, name, "Z")),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 0, yes ? 4 : 3)));
        if (yes) body.add(new ImmutableInstruction11n(Opcode.CONST_4, 0, variant.equals("wrong-answer") ? 0 : 1));
        body.add(yes ? new ImmutableInstruction11x(Opcode.RETURN, 0) : end());
        return body;
    }

    private static Method booleanHook(String owner, String name) {
        return method(owner, name, "Z", true, 1,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)));
    }

    private static void followButton(Map<String, List<Method>> classes, String variant) {
        List<Method> header = new ArrayList<>(classes.getOrDefault(POST_HEADER, List.of()));
        header.removeIf(m -> m.getName().startsWith("fixtureFollow") || m.getName().startsWith("fixtureJoin"));
        String action = "Lcom/tumblr/rumblr/model/post/PostHeaderAction$ActionType;";
        header.add(method(POST_HEADER, "fixtureFollowTest", "Z", false, 3, List.of(
                new ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, new ImmutableFieldReference(action, "FOLLOW", action)),
                invoke(Opcode.INVOKE_DIRECT, ref(POST_HEADER, "fixtureFollowCheck", "Z", OBJECT, OBJECT), 2, 0, 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0))));
        // The Join action test asks whether the community is joined, then whether a join is pending;
        // unless clean, the joined answer goes through the Join hook first.
        String communities = "Lfixture/JoinedCommunities;", text = "Ljava/lang/String;";
        boolean join = !variant.equals("clean") && !variant.equals("missing") && !variant.equals("join-missing");
        List<Instruction> joins = new ArrayList<>(List.of(
                new ImmutableInstruction21c(Opcode.SGET_OBJECT, 2, new ImmutableFieldReference(action, "JOIN", action)),
                invoke(Opcode.INVOKE_INTERFACE, ref(communities, "h", "Z", text), 1, 3), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        if (join) joins.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(POST_PARTS, "communityJoined", "I", "I"), 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        joins.addAll(List.of(new ImmutableInstruction21t(Opcode.IF_NEZ, 0, 8),
                invoke(Opcode.INVOKE_INTERFACE, ref(communities, "g", "Z", text), 1, 3), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 4), new ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                new ImmutableInstruction11x(Opcode.RETURN, 0), new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                new ImmutableInstruction11x(Opcode.RETURN, 0)));
        header.add(method(POST_HEADER, "fixtureJoinTest", "Z", false, 4, joins, communities, OBJECT, text));
        List<Instruction> body = guard(POST_PARTS, "hideFollowButton", true, variant);
        body.add(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0));
        body.add(new ImmutableInstruction11x(Opcode.RETURN, 0));
        Method check = method(POST_HEADER, "fixtureFollowCheck", "Z", false, 4, body, OBJECT, OBJECT);
        header.add(new ImmutableMethod(POST_HEADER, check.getName(), check.getParameters(), "Z", AccessFlags.PRIVATE.getValue(),
                Set.of(), Set.of(), check.getImplementation()));
        classes.put(POST_HEADER, header);
        // The reblog trail's header keeps its header_cta view, and one method shows it for an entry.
        String button = "Landroid/widget/Button;", view = "Landroid/view/View;", entry = "Lfixture/TrailEntry;";
        Method init = method(REBLOG_HEADER, "<init>", VOID, false, 3, List.of(
                new ImmutableInstruction21c(Opcode.SGET, 0, new ImmutableFieldReference("Lcom/tumblr/R$id;", "header_cta", "I")),
                invoke(Opcode.INVOKE_VIRTUAL, ref(view, "findViewById", view, "I"), 2, 0), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                new ImmutableInstruction21c(Opcode.CHECK_CAST, 0, new ImmutableTypeReference(button)),
                member(Opcode.IPUT_OBJECT, 0, 1, REBLOG_HEADER, "E", button), end()), view);
        classes.put(REBLOG_HEADER, List.of(new ImmutableMethod(REBLOG_HEADER, "<init>", init.getParameters(), VOID,
                        AccessFlags.PUBLIC.getValue() | AccessFlags.CONSTRUCTOR.getValue(), Set.of(), Set.of(), init.getImplementation()),
                method(REBLOG_HEADER, "j1", button, false, 2, List.of(member(Opcode.IGET_OBJECT, 0, 1, REBLOG_HEADER, "E", button),
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)))));
        ImmutableMethodReference visibility = ref(view, "setVisibility", VOID, "I");
        List<Instruction> shows = new ArrayList<>();
        if (!variant.equals("clean") && !variant.equals("missing")) shows.addAll(List.of(
                invoke(Opcode.INVOKE_STATIC, ref(POST_PARTS, "trailFollow", OBJECT, OBJECT), 4), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 4),
                new ImmutableInstruction21c(Opcode.CHECK_CAST, 4, new ImmutableTypeReference(entry))));
        shows.addAll(List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(REBLOG_HEADER, "j1", button), 2), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                new ImmutableInstruction21t(Opcode.IF_EQZ, 4, 7), new ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
                invoke(Opcode.INVOKE_VIRTUAL, visibility, 0, 1), end(), new ImmutableInstruction21s(Opcode.CONST_16, 1, 8),
                invoke(Opcode.INVOKE_VIRTUAL, visibility, 0, 1), end()));
        classes.put(TRAIL_HEADER, List.of(method(TRAIL_HEADER, "u", VOID, true, 5, shows, REBLOG_HEADER, OBJECT, entry)));
        if (!variant.equals("clean")) classes.put(POST_PARTS, List.of(booleanHook(POST_PARTS, "hideFollowButton"),
                method(POST_PARTS, "trailFollow", OBJECT, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), OBJECT),
                method(POST_PARTS, "communityJoined", "I", true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                        new ImmutableInstruction11x(Opcode.RETURN, 1)), "I")));
    }

    /** The tags row building one tag's chip: it writes the tag on it, then goes on with its look. */
    private static void tagPress(Map<String, List<Method>> classes, String variant) {
        String text = "Landroid/widget/TextView;", hooks = BASE + "ui/TagPress;", tag = "Lcom/tumblr/rumblr/model/blog/TagV2;";
        List<Instruction> build = new ArrayList<>(List.of(new ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, new ImmutableTypeReference(TAG_CHIP)),
                literal("cats", 1), new ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                invoke(Opcode.INVOKE_VIRTUAL, ref(TAG_CHIP, "write", VOID, STRING, "I"), 0, 1, 2),
                literal("padding", 1), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
        if (!variant.equals("clean") && !variant.equals("missing")) build.add(variant.equals("early") ? 3 : variant.equals("late") ? 5 : 4,
                invoke(Opcode.INVOKE_STATIC, ref(hooks, "bind", VOID, text, STRING), 0, variant.equals("wrong-tag") ? 3 : 1));
        List<Method> row = new ArrayList<>(classes.getOrDefault(WRAPPED_TAGS, List.of()));
        row.removeIf(m -> m.getName().equals("chip"));
        row.add(method(WRAPPED_TAGS, "chip", TAG_CHIP, false, 5, build, tag));
        classes.put(WRAPPED_TAGS, row);
        classes.put(TAG_CHIP, List.of());
        if (!variant.equals("clean")) classes.put(hooks, List.of(method(hooks, "bind", VOID, true, 3,
                variant.equals("uncontrolled") ? List.of(end()) : List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), text, STRING)));
    }

    /**
     * The post lists' adapter filling a row in its parent class, then reading the row's card and
     * using it. Unless clean, the row and its card go over between the two.
     */
    private static void seenPostRows(Map<String, List<Method>> classes, String variant) {
        String view = "Landroid/view/View;", hooks = BASE + "timeline/SeenPosts;", card = "Ldal;", adapter = "Lfixture/PostAdapter;";
        // v0-v1 locals, this in v2, the holder in v3, the position in v4 and the payloads in v5.
        List<Instruction> fill = new ArrayList<>(List.of(invoke(Opcode.INVOKE_SUPER, ref("Lfixture/ListAdapter;", "J", VOID, LIST_HOLDER, "I", LIST), 2, 3, 4, 5),
                invoke(Opcode.INVOKE_VIRTUAL, ref(adapter, "card", card, "I"), 2, 4), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 5),
                invoke(Opcode.INVOKE_VIRTUAL, ref(card, "z", "Z"), 5), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()));
        if (!variant.equals("clean") && !variant.equals("missing")) fill.addAll(variant.equals("early") ? 1 : variant.equals("late") ? 5 : 3, List.of(
                member(Opcode.IGET_OBJECT, variant.equals("live-register") ? 4 : 0, 3, LIST_HOLDER, variant.equals("wrong-view") ? "b" : "a", view),
                invoke(Opcode.INVOKE_STATIC, ref(hooks, "row", VOID, view, OBJECT), variant.equals("live-register") ? 4 : 0, variant.equals("wrong-card") ? 3 : 5)));
        classes.put(adapter, List.of(method(adapter, "R0", VOID, false, 6, fill, ROW_HOLDER, "I", LIST)));
        classes.put(ROW_HOLDER, List.of());
        classes.put(LIST_HOLDER, List.of());
        if (!variant.equals("clean")) classes.put(hooks, List.of(method(hooks, "row", VOID, true, 3,
                variant.equals("uncontrolled") ? List.of(end()) : List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), view, OBJECT)));
    }

    /**
     * The timeline's photo long press, which opens one of two menus, each menu's list and tapped
     * choice, and the block post with the post it was made from. Unless clean, the press hands the
     * photo and its card's post over first, and both menus go through Download all photos.
     */
    private static void photoMenu(Map<String, List<Method>> classes, String variant) {
        String view = "Landroid/view/View;", bundle = "Landroid/os/Bundle;", strings = "[Ljava/lang/String;", timelineable = "Lcom/tumblr/rumblr/model/Timelineable;";
        String hooks = BASE + "ui/PhotoPress;", card = "Ldal;", array = "Lcom/tumblr/R$array;", resources = "Landroid/content/res/Resources;";
        boolean hooked = !variant.equals("clean");
        ImmutableInstruction11x answer = new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), object = new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0);
        classes.put(card, List.of(method(card, "l", timelineable, false, 2, List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)))));

        // v0-v1 locals, this in v2, the photo in v3 and its card in v4.
        List<Instruction> press = new ArrayList<>(List.of(literal("Timeline: image long clicked", 0),
                new ImmutableInstruction21c(Opcode.NEW_INSTANCE, 1, new ImmutableTypeReference(PAGE_PHOTO_MENU)),
                invoke(Opcode.INVOKE_VIRTUAL, ref(PHOTO_MENU, "onLongClick", "Z", view), 1, 3), answer, new ImmutableInstruction11x(Opcode.RETURN, 0)));
        if (hooked && !variant.equals("missing-press")) press.addAll(variant.equals("late-press") ? 1 : 0, List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(card, "l", timelineable), 4), object,
                invoke(Opcode.INVOKE_STATIC, ref(hooks, "pressed", VOID, view, OBJECT), 3, variant.equals("wrong-post") ? 4 : 0)));
        List<Method> timeline = new ArrayList<>(classes.getOrDefault(TIMELINE_FRAGMENT, List.of()));
        timeline.removeIf(m -> m.getName().equals("y"));
        timeline.add(method(TIMELINE_FRAGMENT, "y", "Z", false, 5, press, view, card));
        classes.put(TIMELINE_FRAGMENT, timeline);

        for (String menu : List.of(PHOTO_MENU, PAGE_PHOTO_MENU)) {
            boolean page = menu.equals(PAGE_PHOTO_MENU);
            // v0 local, this in v1, the screen, the photo and the arguments in v2, v3 and v4.
            List<Instruction> list = new ArrayList<>(List.of(invoke(Opcode.INVOKE_VIRTUAL, ref("Landroid/content/Context;", "getResources", resources), 2), object,
                    new ImmutableInstruction21c(Opcode.SGET, 2, new ImmutableFieldReference(array, page ? "header_dialog_list" : "photo_dialog_list", "I")),
                    invoke(Opcode.INVOKE_VIRTUAL, ref(resources, "getStringArray", strings, "I"), 0, 2), object,
                    new ImmutableInstruction11n(Opcode.CONST_4, 2, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
            if (hooked && !(page && variant.equals("one-menu"))) list.addAll(variant.equals("late-list") ? 6 : 5, List.of(
                    invoke(Opcode.INVOKE_STATIC, ref(hooks, "choices", strings, strings, bundle), 0, variant.equals("wrong-arguments") ? 3 : 4), object));
            List<Instruction> tapped = new ArrayList<>(List.of(literal("image_url", 0),
                    invoke(Opcode.INVOKE_VIRTUAL, ref("Landroid/os/BaseBundle;", "getString", STRING, STRING), 4, 0), end()));
            if (hooked) tapped.addAll(0, List.of(invoke(Opcode.INVOKE_STATIC, ref(hooks, "picked", "Z", "I", bundle), 2, 4), answer,
                    new ImmutableInstruction21t(variant.equals("backwards-choice") ? Opcode.IF_NEZ : Opcode.IF_EQZ, 0, 3), end()));
            classes.put(menu, List.of(method(menu, "c", OBJECT, false, 5, list, "Landroid/app/Activity;", OBJECT, bundle),
                    method(menu, "a", VOID, false, 5, tapped, "I", STRING, bundle)));
        }

        ImmutableMethodReference made = ref(BLOCK_POST, "Z1", POST);
        List<Method> block = new ArrayList<>(List.of(method(BLOCK_POST, "Z1", POST, false, 2,
                List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)))));
        if (!hooked) {
            classes.put(BLOCK_POST, block);
            model(classes, PHOTO_FILE, Map.of("url", ref(PHOTO_FILE, "original_hushPhotoUrl", STRING)));
            return;
        }
        if (!variant.equals("missing-post")) block.add(method(BLOCK_POST, "hushBlockPost", OBJECT, false, 2,
                List.of(invoke(Opcode.INVOKE_VIRTUAL, made, 1), object, new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
        classes.put(BLOCK_POST, block);
        classes.put(BASE + "ui/HushBlockPost;", List.of(abstractMethod(BASE + "ui/HushBlockPost;", "hushBlockPost", OBJECT)));
        handBack(classes, IMAGE_BLOCK, BASE + "ui/HushPhotoBlock;", Map.of("hushPhotoSizes", LIST));
        handBack(classes, PHOTO_FILE, BASE + "ui/HushPhotoFile;", Map.of("hushPhotoUrl", STRING));
        handBack(classes, POST, BASE + "timeline/HushPostIds;", Map.of("hushPostId", STRING, "hushReblogRootId", STRING, "hushReblogParentId", STRING));

        List<Instruction> gate = List.of(readiness(), answer);
        classes.put(hooks, List.of(
                method(hooks, "pressed", VOID, true, 3, variant.equals("uncontrolled") ? List.of(end()) : with(gate, end()), view, OBJECT),
                method(hooks, "choices", strings, true, 3, with(gate, new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), strings, bundle),
                method(hooks, "picked", "Z", true, 3, with(gate, new ImmutableInstruction11x(Opcode.RETURN, 0)), "I", bundle)));
    }

    /** [owner] answers each of [face]'s methods with the getter its fixture gave that method's name. */
    private static void handBack(Map<String, List<Method>> classes, String owner, String face, Map<String, String> answers) {
        List<Method> model = new ArrayList<>(classes.get(owner)), bridge = new ArrayList<>();
        answers.forEach((name, result) -> {
            bridge.add(abstractMethod(face, name, result));
            model.add(method(owner, name, result, false, 2, List.of(invoke(Opcode.INVOKE_VIRTUAL,
                    ref(owner, name.equals("hushReblogParentId") ? "original_hushRebloggedFrom" : "original_" + name, result), 1),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
        });
        classes.put(owner, model);
        classes.put(face, bridge);
    }

    private static List<Instruction> with(List<Instruction> body, Instruction last) {
        List<Instruction> all = new ArrayList<>(body);
        all.add(last);
        return all;
    }

    /**
     * A post's tags and the click listener each tag is built with. The listener asks whether its
     * screen belongs to a blog, then opens that blog's tag search unless its blog is empty. Unless
     * clean, Tags open the blog's tag search answers after the question and the listener hands
     * back its blog's name, null when Tumblr's own emptiness test is true.
     */
    private static void tagBlogLinks(Map<String, List<Method>> classes, String variant) {
        boolean hooked = !variant.equals("clean");
        ImmutableMethodReference empty = ref(TAG_BLOG, "F0", "Z", TAG_BLOG), named = ref(TAG_BLOG, "d0", STRING);
        classes.put(TAG_BLOG, List.of(
                method(TAG_BLOG, "F0", "Z", true, 2, List.of(invoke(Opcode.INVOKE_VIRTUAL, named, 1),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                        invoke(Opcode.INVOKE_STATIC, ref("Landroid/text/TextUtils;", "isEmpty", "Z", "Ljava/lang/CharSequence;"), 0),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)), TAG_BLOG),
                method(TAG_BLOG, "d0", STRING, false, 2, List.of(literal("fixture", 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)))));
        List<Method> row = new ArrayList<>(classes.getOrDefault(WRAPPED_TAGS, List.of()));
        row.removeIf(m -> m.getName().equals("i"));
        row.add(method(WRAPPED_TAGS, "i", VOID, false, 4, List.of(
                new ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, new ImmutableTypeReference(TAG_LISTENER)),
                invoke(Opcode.INVOKE_DIRECT, ref(TAG_LISTENER, "<init>", VOID, TAG_NAVIGATION, TAG_BLOG), 0, 2, 3), end()),
                TAG_NAVIGATION, TAG_BLOG));
        classes.put(WRAPPED_TAGS, row);
        Method made = method(TAG_LISTENER, "<init>", VOID, false, 3, List.of(invoke(Opcode.INVOKE_DIRECT, ref(OBJECT, "<init>", VOID), 0),
                member(Opcode.IPUT_OBJECT, 1, 0, TAG_LISTENER, "a", TAG_NAVIGATION), member(Opcode.IPUT_OBJECT, 2, 0, TAG_LISTENER, "b", TAG_BLOG),
                end()), TAG_NAVIGATION, TAG_BLOG);
        // v0-v3 locals, this in v4, the view in v5. Both branches jump to the last return.
        List<Instruction> click = new ArrayList<>(List.of(
                new ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, new ImmutableFieldReference(TAG_SCREEN, "BLOG", TAG_SCREEN)),
                invoke(Opcode.INVOKE_STATIC, ref("Lq03;", "j", "Z", TAG_SCREEN), 0), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        if (hooked && !variant.equals("missing")) click.addAll(List.of(
                invoke(Opcode.INVOKE_STATIC, ref(BLOG_TAGS, "blogScreen", "Z", "I", OBJECT), variant.equals("wrong-answer") ? 1 : 0, 4),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        click.addAll(List.of(new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 21), member(Opcode.IGET_OBJECT, 0, 4, TAG_LISTENER, "b", TAG_BLOG),
                invoke(Opcode.INVOKE_STATIC, empty, 0), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 1),
                new ImmutableInstruction21t(Opcode.IF_NEZ, 1, 13),
                invoke(Opcode.INVOKE_VIRTUAL, ref("Landroid/view/View;", "getContext", CONTEXT), 5), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
                literal("fixture-tag", 2), new ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
                invoke(Opcode.INVOKE_STATIC, ref(TAG_SEARCH, "o4", VOID, CONTEXT, STRING, TAG_BLOG, "Z"), 1, 2, 0, 3), end(), end()));
        List<Method> listener = new ArrayList<>(List.of(new ImmutableMethod(TAG_LISTENER, "<init>", made.getParameters(), VOID,
                        AccessFlags.PUBLIC.getValue() | AccessFlags.CONSTRUCTOR.getValue(), Set.of(), Set.of(), made.getImplementation()),
                method(TAG_LISTENER, "onClick", VOID, false, 6, click, "Landroid/view/View;")));
        if (hooked && !variant.equals("missing-bridge")) listener.add(method(TAG_LISTENER, "hushTagBlogName", STRING, false, 3, List.of(
                member(Opcode.IGET_OBJECT, 0, 2, TAG_LISTENER, "b", TAG_BLOG), invoke(Opcode.INVOKE_STATIC, empty, 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 1), new ImmutableInstruction21t(Opcode.IF_NEZ, 1, variant.equals("wrong-null-target") ? 8 : 7),
                invoke(Opcode.INVOKE_VIRTUAL, named, 0), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0), new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
        classes.put(TAG_LISTENER, listener);
        if (!hooked) return;
        classes.put(HUSH_TAG_BLOG, List.of(abstractMethod(HUSH_TAG_BLOG, "hushTagBlogName", STRING)));
        classes.put(BLOG_TAGS, List.of(method(BLOG_TAGS, "blogScreen", "Z", true, 3,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)), "I", OBJECT)));
    }

    private static void footerButtons(Map<String, List<Method>> classes, String family, String variant) {
        String[] controls = {"Like", "Reblog", "Comment", "Share", "Save"};
        List<Method> hooks = new ArrayList<>();
        for (String control : controls) {
            String flag = "hide" + control + "Button", name = flag;
            boolean selected = flag.equals(family), hooked = selected && !variant.equals("clean");
            String owner = "Lfixture/" + control + "Engagement;";
            List<Instruction> body = guard(FOOTER, name, false, hooked ? variant : "clean");
            body.add(literal("com.tumblr.ui.widget.splitnotescount.composable." + control + "Engagement (Fixture.kt:1)", 0));
            body.add(end());
            classes.put(owner, List.of(method(owner, "draw", VOID, true, 1, body)));
            if (hooked) hooks.add(booleanHook(FOOTER, name));
        }
        List<Instruction> bind = new ArrayList<>(List.of(literal("footer_", 0), new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                invoke(Opcode.INVOKE_VIRTUAL, ref("Landroid/view/View;", "setTag", VOID, OBJECT), 1, 0)));
        String community = switch (family) {
            case "hideLikeButton" -> "hideCommunityReactions";
            case "hideCommentButton" -> "hideCommunityComments";
            case "hideShareButton" -> "hideCommunityShare";
            default -> null;
        };
        if (community != null && !variant.equals("clean")) {
            if (!variant.equals("missing-community")) bind.add(invoke(Opcode.INVOKE_STATIC, ref(FOOTER, community, VOID, "Landroid/view/ViewGroup;"),
                    variant.equals("wrong-community") ? 0 : 1));
            hooks.add(method(FOOTER, community, VOID, true, 2,
                    List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), "Landroid/view/ViewGroup;"));
        }
        bind.add(end());
        classes.put(COMMUNITY_FOOTER, List.of(method(COMMUNITY_FOOTER, "bind", VOID, false, 2, bind)));
        if (!hooks.isEmpty()) classes.put(FOOTER, hooks);
    }

    private static void unreadDots(Map<String, List<Method>> classes, String variant) {
        String textView = "Landroid/widget/TextView;", animation = "Landroid/view/animation/Animation;", hookOwner = BASE + "ui/BottomBar;";
        List<Instruction> body = new ArrayList<>();
        if (!variant.equals("clean") && !variant.equals("missing")) body.addAll(List.of(
                invoke(Opcode.INVOKE_STATIC, ref(hookOwner, "unreadBadge", textView, textView), variant.equals("wrong-badge") ? 1 : 2),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)));
        body.addAll(List.of(new ImmutableInstruction21t(Opcode.IF_EQZ, 2, 11),
                invoke(Opcode.INVOKE_VIRTUAL, ref(textView, "getVisibility", "I"), 2), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 5), invoke(Opcode.INVOKE_VIRTUAL, ref(textView, "startAnimation", VOID, animation), 2, 3), end()));
        classes.put(BAR, List.of(method(BAR, "badgeId", "I", false, 2, List.of(
                new ImmutableInstruction21c(Opcode.SGET, 0, new ImmutableFieldReference("Lcom/tumblr/R$id;", "dashboard_badge", "I")),
                new ImmutableInstruction11x(Opcode.RETURN, 0))), method(BAR, "pop", VOID, false, 4, body, textView, animation)));
        List<String> rows = List.of("Home", "Communities", "Activity"),
                labels = List.of("Lcom/tumblr/core/ui/R$string;->side_nav_row_home", "Lcom/tumblr/core/ui/R$string;->communities_title", "Lcom/tumblr/R$string;->activity");
        if (!variant.equals("clean")) {
            List<Method> hooks = new ArrayList<>(List.of(method(hookOwner, "unreadBadge", textView, true, 2,
                    List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), textView)));
            for (String row : rows) hooks.add(method(hookOwner, "menu" + row + "Count", "I", true, 2,
                    List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 1)), "I"));
            classes.put(hookOwner, hooks);
        }
        // The side menu: its builder reads each row's place and then its label, and count asks each place's unread count.
        String menu = "Lfixture/SideMenu;", place = "Lfixture/MenuPlace;", counts = "Lfixture/UnreadCounts;";
        List<Instruction> build = new ArrayList<>(), count = new ArrayList<>();
        for (int n = 0; n < rows.size(); n++) {
            String row = rows.get(n), label = labels.get(n);
            ImmutableFieldReference where = new ImmutableFieldReference(place, row, place);
            build.add(new ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, where));
            build.add(new ImmutableInstruction21c(Opcode.SGET, 1, new ImmutableFieldReference(label.substring(0, label.indexOf("->")), label.substring(label.indexOf("->") + 2), "I")));
            boolean hooked = !variant.equals("clean") && !(variant.equals("missing-menu") && n == 1);
            count.add(new ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, where));
            count.add(new ImmutableInstruction22t(Opcode.IF_NE, 3, 0, hooked ? 12 : 8));
            // A number that isn't the count, for "wrong-count" to hand over.
            count.add(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0));
            count.add(invoke(Opcode.INVOKE_INTERFACE, ref(counts, "of" + row, "I"), 2));
            count.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT, 1));
            // "swapped-menu" sends Home's count through the Activity switch and the other way round.
            String hook = variant.equals("swapped-menu") ? rows.get(rows.size() - 1 - n) : row;
            if (hooked) count.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(hookOwner, "menu" + hook + "Count", "I", "I"), variant.equals("wrong-count") ? 0 : 1),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT, 1)));
            count.add(new ImmutableInstruction11x(Opcode.RETURN, 1));
        }
        build.addAll(List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
        count.addAll(List.of(new ImmutableInstruction11n(Opcode.CONST_4, 1, 0), new ImmutableInstruction11x(Opcode.RETURN, 1)));
        classes.put(menu, List.of(method(menu, "rows", "Ljava/util/List;", false, 3, build), method(menu, "count", "I", false, 4, count, place)));
    }

    /**
     * The dashboard's host, Hide the dashboard tab row's dashboardTabRow. Its onViewCreated asks the
     * tab host for the row of tabs, then looks up the edit tabs button and keeps it in a field, and
     * one other method shows that button. Unless clean, the row goes to its hook right where it
     * lands and the button's method asks its question first, returning at once on true. "missing"
     * leaves the row's hook out, "wrong-register" hands it the view instead of the row, and
     * "unguarded" asks the question without acting on the answer.
     */
    private static void dashboardTabRow(Map<String, List<Method>> classes, String variant) {
        String host = "Lcom/tumblr/tabbeddashboard/fragments/TabbedDashboardHostFragment;", tabHost = "Lcom/tumblr/tabbedhost/fragment/TabHostFragment;",
                tabLayout = "Lcom/google/android/material/tabs/TabLayout;", view = "Landroid/view/View;", imageView = "Landroid/widget/ImageView;",
                hookOwner = BASE + "ui/DashboardTabRow;";
        boolean hooked = !variant.equals("clean");
        // onViewCreated(View, Bundle) has v0 to v2, then this in v3, the view in v4 and the bundle in v5.
        List<Instruction> made = new ArrayList<>(List.of(
                invoke(Opcode.INVOKE_VIRTUAL, ref(tabHost, "a5", tabLayout), 3),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 5)));
        if (hooked && !variant.equals("missing"))
            made.add(invoke(Opcode.INVOKE_STATIC, ref(hookOwner, "hideRow", VOID, view), variant.equals("wrong-register") ? 4 : 5));
        made.addAll(List.of(
                new ImmutableInstruction21c(Opcode.SGET, 0, new ImmutableFieldReference("Lcom/tumblr/R$id;", "configure_dashboard_tabs", "I")),
                invoke(Opcode.INVOKE_VIRTUAL, ref(view, "findViewById", view, "I"), 4, 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                new ImmutableInstruction21c(Opcode.CHECK_CAST, 0, new ImmutableTypeReference(imageView)),
                member(Opcode.IPUT_OBJECT, 0, 3, host, "y", imageView),
                end()));
        // The button's method has v0 and v1, then this in v2.
        List<Instruction> shows = new ArrayList<>();
        if (hooked) {
            shows.add(invoke(Opcode.INVOKE_STATIC, ref(hookOwner, "skipEditButton", "Z")));
            shows.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0));
            if (!variant.equals("unguarded")) shows.addAll(List.of(new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 3), end()));
        }
        shows.addAll(List.of(member(Opcode.IGET_OBJECT, 0, 2, host, "y", imageView), new ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
                invoke(Opcode.INVOKE_VIRTUAL, ref(view, "setVisibility", VOID, "I"), 0, 1), end()));
        classes.put(host, List.of(method(host, "onViewCreated", VOID, false, 6, made, view, "Landroid/os/Bundle;"),
                method(host, "q6", VOID, false, 3, shows)));
        if (hooked) classes.put(hookOwner, List.of(
                method(hookOwner, "hideRow", VOID, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), view),
                method(hookOwner, "skipEditButton", "Z", true, 1,
                        List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)))));
    }

    /**
     * The tab host each tabbed screen is built on, Fix hard-to-read text's readableTabs: its one
     * method that takes the row of tabs keeps it in a field. Unless clean, the row goes to its hook
     * first. "missing" leaves the hook out, "late" calls it after the row is kept and "wrong-view"
     * hands over the host. The hook asks for the settings first unless "uncontrolled".
     */
    private static void growingTabs(Map<String, List<Method>> classes, String variant) {
        String host = "Lcom/tumblr/tabbedhost/fragment/TabHostFragment;", tabLayout = "Lcom/google/android/material/tabs/TabLayout;",
                view = "Landroid/view/View;", helper = BASE + "ui/ReadableText;";
        boolean hooked = !variant.equals("clean") && !variant.equals("missing");
        Instruction hook = new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, variant.equals("wrong-view") ? 0 : 1, 1, ref(helper, "tabRow", VOID, view));
        List<Instruction> kept = new ArrayList<>();
        if (hooked && !variant.equals("late")) kept.add(hook);
        kept.add(member(Opcode.IPUT_OBJECT, 1, 0, host, "row", tabLayout));
        if (variant.equals("late")) kept.add(hook);
        kept.add(end());
        // The host's getter for the row stands beside the setter.
        classes.put(host, List.of(method(host, "setRow", VOID, false, 2, kept, tabLayout),
                method(host, "row", tabLayout, false, 2, List.of(member(Opcode.IGET_OBJECT, 0, 1, host, "row", tabLayout),
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)))));
        if (variant.equals("clean")) return;
        List<Method> hooks = new ArrayList<>(classes.getOrDefault(helper, List.of()));
        hooks.add(method(helper, "tabRow", VOID, true, 2, variant.equals("uncontrolled") ? List.of(end())
                : List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), view));
        classes.put(helper, hooks);
    }

    /**
     * What draws a post's text, Plain post text's postTextStyle: the static method that puts a
     * paragraph's formats on its text, with the color failure's text, and the two methods that ask
     * the paragraph's style for its font and make a typeface of it, one to draw and one to measure.
     * Unless clean, the formats go through their hook first and each font through the other, cast
     * back. "missing-formats" and "missing-font" leave a hook out, "late-formats" calls it after the
     * text is loaded, "wrong-style" hands the font over twice, "lost-font" drops the answer into the
     * style's register and "uncast" leaves the cast out.
     */
    private static void postText(Map<String, List<Method>> classes, String variant) {
        String drawer = "Lzim;", style = "Lkzm;", font = "Lcom/tumblr/font/a;", maker = "Lsq9;", face = "Landroid/graphics/Typeface;",
                spannable = "Landroid/text/SpannableStringBuilder;", helper = BASE + "ui/PlainPostText;";
        boolean hooked = !variant.equals("clean");
        // The formatter takes v2 to v5: the drawer's context, the text, the paragraph and its formats.
        List<Instruction> formats = new ArrayList<>();
        List<Instruction> through = List.of(new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 5, 1, ref(helper, "formats", LIST, LIST)),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 5));
        if (hooked && !variant.equals("missing-formats") && !variant.equals("late-formats")) formats.addAll(through);
        formats.add(literal("Failed to parse color from ", 0));
        if (variant.equals("late-formats")) formats.addAll(through);
        formats.addAll(List.of(new ImmutableInstruction35c(Opcode.INVOKE_INTERFACE, 1, 5, 0, 0, 0, 0, ref(LIST, "iterator", "Ljava/util/Iterator;")),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1), end()));
        List<Method> drawing = new ArrayList<>(List.of(method(drawer, "a", VOID, true, 6, formats, CONTEXT, spannable, STRING, LIST)));
        for (String name : List.of("e", "j")) {
            // v0 holds the font, then this in v1, the context in v2 and the style in v3.
            boolean edited = hooked && (name.equals("e") || !variant.equals("missing-font")), odd = name.equals("j");
            List<Instruction> body = new ArrayList<>(List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(style, "font", font), 3),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)));
            if (edited) {
                body.add(invoke(Opcode.INVOKE_STATIC, ref(helper, "font", OBJECT, OBJECT, OBJECT), odd && variant.equals("wrong-style") ? 0 : 3, 0));
                body.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, odd && variant.equals("lost-font") ? 3 : 0));
                if (!odd || !variant.equals("uncast")) body.add(new ImmutableInstruction21c(Opcode.CHECK_CAST, 0, new ImmutableTypeReference(font)));
            }
            body.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(maker, "a", face, CONTEXT, font), 2, 0),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
            drawing.add(method(drawer, name, face, false, 4, body, CONTEXT, style));
        }
        drawing.add(paragraphText(drawer, "clean"));
        classes.put(drawer, drawing);
        if (hooked) classes.put(helper, List.of(
                method(helper, "font", OBJECT, true, 3, variant.equals("uncontrolled") ? List.of(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2))
                        : List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2)), OBJECT, OBJECT),
                method(helper, "formats", LIST, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), LIST)));
    }

    /**
     * The same class's method that makes a paragraph's text, Fill in Y/N's readerNameText: it gets
     * the Spannable factory, reads the block's string and has the factory make the text. Unless
     * clean, the factory and the block go to the hook right after the factory is got, the answer
     * back in the factory's register. "missing" leaves the hook out, "late" calls it after the
     * string is read, "wrong-block" hands the factory over twice and "lost" drops the answer into
     * the block's register.
     */
    private static Method paragraphText(String drawer, String variant) {
        String factory = "Landroid/text/Spannable$Factory;", block = "Lcom/tumblr/rumblr/model/post/blocks/TextBlock;";
        // The factory goes in v0, over this, and the block's string in v1, over the block.
        List<Instruction> hook = List.of(invoke(Opcode.INVOKE_STATIC, ref(BASE + "ui/ReaderName;", "factory", factory, factory, OBJECT),
                0, variant.equals("wrong-block") ? 0 : 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, variant.equals("lost") ? 1 : 0));
        boolean hooked = !variant.equals("clean") && !variant.equals("missing");
        List<Instruction> body = new ArrayList<>(List.of(invoke(Opcode.INVOKE_STATIC, ref(factory, "getInstance", factory)),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)));
        if (hooked && !variant.equals("late")) body.addAll(hook);
        body.addAll(List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(block, "s", STRING), 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)));
        if (variant.equals("late")) body.addAll(hook);
        body.addAll(List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(factory, "newSpannable", "Landroid/text/Spannable;", "Ljava/lang/CharSequence;"), 0, 1),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
        return method(drawer, "m", "Landroid/text/Spannable;", false, 2, body, block);
    }

    /** [postText] clean, its paragraph text made as [paragraphText]'s [variant] says, and the hook asking for the settings unless "uncontrolled". */
    private static void readerText(Map<String, List<Method>> classes, String variant) {
        String drawer = "Lzim;", factory = "Landroid/text/Spannable$Factory;", helper = BASE + "ui/ReaderName;";
        postText(classes, "clean");
        List<Method> drawing = new ArrayList<>(classes.get(drawer));
        drawing.removeIf(m -> m.getName().equals("m"));
        drawing.add(paragraphText(drawer, variant));
        classes.put(drawer, drawing);
        classes.put(helper, List.of(method(helper, "factory", factory, true, 3, variant.equals("uncontrolled")
                ? List.of(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1))
                : List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)),
                factory, OBJECT)));
    }

    /**
     * What sets up Tumblr's tag screen, Quick tags' quickTagRow: the method that takes its views and
     * reads the gap between the suggestions, and its class's method that takes the post. Unless
     * clean, the box, suggestions and tags go to the hook first, and the screen and its post to the
     * post hook. "missing" leaves the first out, "missing-post" the second, "late" calls the first
     * after the box is kept, "wrong-views" starts one view too far and "wrong-post" hands the post
     * alone. The hooks ask for the settings first unless "uncontrolled".
     */
    private static void tagScreen(Map<String, List<Method>> classes, String variant) {
        String screen = "Lk9m;", box = "Landroid/widget/EditText;", group = "Landroid/view/ViewGroup;", helper = BASE + "ui/QuickTags;";
        boolean hooked = !variant.equals("clean") && !variant.equals("missing");
        // One local, then this in v1 and the post in v2.
        List<Instruction> post = new ArrayList<>();
        if (!variant.equals("clean") && !variant.equals("missing-post")) post.add(new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
                variant.equals("wrong-post") ? 0 : 1, 2, ref(helper, "post", VOID, OBJECT, OBJECT)));
        post.add(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0));
        post.add(member(Opcode.IPUT_OBJECT, 0, 1, screen, "g", "Ljava/lang/String;"));
        post.add(end());
        Method posted = method(screen, "c", VOID, false, 3, post, "Lcom/tumblr/model/PostData;");
        Instruction hook = new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, variant.equals("wrong-views") ? 4 : 3, 3,
                ref(helper, "bind", VOID, box, "Landroid/view/View;", group));
        List<Instruction> setup = new ArrayList<>();
        if (hooked && !variant.equals("late")) setup.add(hook);
        setup.add(member(Opcode.IPUT_OBJECT, 3, 2, screen, "l", box));
        if (variant.equals("late")) setup.add(hook);
        setup.add(new ImmutableInstruction21c(Opcode.SGET, 0, new ImmutableFieldReference("Lcom/tumblr/R$dimen;", "advanced_post_options_tag_pill_space", "I")));
        setup.add(end());
        // Two locals, then this in v2 and the views from v3.
        classes.put(screen, List.of(method(screen, "e", VOID, false, 9, setup, box, "Landroidx/recyclerview/widget/RecyclerView;", group,
                "Landroid/widget/TextView;", group, "I"), posted));
        List<Instruction> asks = variant.equals("uncontrolled") ? List.of(end()) : List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end());
        if (!variant.equals("clean")) classes.put(helper, List.of(method(helper, "bind", VOID, true, 4, asks, box, "Landroid/view/View;", group),
                method(helper, "post", VOID, true, 3, asks, OBJECT, OBJECT)));
    }

    /**
     * The four places the Blaze buttons on posts are answered, Hide Blaze prompts' blazeButtons: the
     * show-Blaze getter of the row under your own posts (found through its printout), the can-Blaze
     * getter a post menu asks before it reads the Blaze label, the share sheet's can_blaze test and
     * a community post menu's list of items.
     */
    private static void blazeButtons(Map<String, List<Method>> classes, String variant) {
        String state = "Lfixture/AuthorActionsState;", post = "Lfixture/BlazePost;", menu = "Lfixture/PostMenu;", share = "Lfixture/ShareSheet;",
                community = "Lfixture/CommunityMenu;", builder = "Ljava/lang/StringBuilder;", hookOwner = BASE + "ui/BlazeButtons;",
                info = "Lcom/tumblr/rumblr/communities/CommunityPostInfo;";
        boolean hooked = !variant.equals("clean") && !variant.equals("false-capability");
        ImmutableFieldReference showBlaze = new ImmutableFieldReference(state, "showBlaze", "Z"), canBlaze = new ImmutableFieldReference(post, "canBlaze", "Z");
        classes.put(state, List.of(method(state, "toString", STRING, false, 4, List.of(
                        new ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, new ImmutableTypeReference(builder)), literal("AuthorActionsState(showReport=", 2),
                        invoke(Opcode.INVOKE_DIRECT, ref(builder, "<init>", VOID, STRING), 0, 2),
                        new ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 1, 3, showBlaze), literal(", showBlaze=", 2),
                        invoke(Opcode.INVOKE_VIRTUAL, ref(builder, "append", builder, STRING), 0, 2),
                        invoke(Opcode.INVOKE_VIRTUAL, ref(builder, "append", builder, "Z"), 0, 1),
                        invoke(Opcode.INVOKE_VIRTUAL, ref(builder, "toString", STRING), 0), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))),
                blazeGetter(state, "y", showBlaze, hooked ? ref(hookOwner, "ownPostButton", "Z", "I") : null)));
        classes.put(post, List.of(blazeGetter(post, "J", canBlaze, hooked ? ref(hookOwner, "postMenuItem", "Z", "I") : null)));
        classes.put(menu, List.of(method(menu, "build", VOID, true, 3, List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(post, "J", "Z"), 2),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 4),
                new ImmutableInstruction21c(Opcode.SGET, 1, new ImmutableFieldReference("Lcom/tumblr/core/ui/R$string;", "blaze_post_overflow_menu_action_item", "I")),
                end()), post)));
        List<Instruction> targets = new ArrayList<>(List.of(literal("can_blaze", 0), new ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
                invoke(Opcode.INVOKE_VIRTUAL, ref("Landroid/os/Bundle;", "getBoolean", "Z", STRING, "Z"), 2, 0, 1),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        if (hooked && !variant.equals("missing")) targets.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(hookOwner, "shareTarget", "Z", "I"), 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        targets.addAll(List.of(new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 3), new ImmutableInstruction11n(Opcode.CONST_4, 1, 1), end()));
        classes.put(share, List.of(method(share, "targets", VOID, true, 3, targets, "Landroid/os/Bundle;")));
        List<Instruction> rows = new ArrayList<>(List.of(invoke(Opcode.INVOKE_INTERFACE, ref("Lfixture/CommunityMenuModel;", "a", LIST, info), 2, 3),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)));
        if (hooked) rows.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(hookOwner, "communityMenu", LIST, LIST), variant.equals("wrong-register") ? 3 : 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)));
        rows.addAll(List.of(new ImmutableInstruction11n(Opcode.CONST_4, 1, 0), invoke(Opcode.INVOKE_INTERFACE, ref(LIST, "get", OBJECT, "I"), 0, 1),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
                new ImmutableInstruction21c(Opcode.CHECK_CAST, 1, new ImmutableTypeReference("Lcom/tumblr/rumblr/communities/PostOverflowMenuItem;")), end()));
        classes.put(community, List.of(method(community, "rows", VOID, true, 4, rows, "Lfixture/CommunityMenuModel;", info)));
        classes.put(PROMOTE_POST, List.of());
        if (variant.equals("clean")) return;
        List<Method> hooks = new ArrayList<>();
        for (String name : List.of("ownPostButton", "postMenuItem", "shareTarget")) hooks.add(method(hookOwner, name, "Z", true, 2,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 1)), "I"));
        List<Instruction> list = new ArrayList<>();
        if (!variant.equals("uncontrolled")) list.addAll(List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        list.add(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1));
        hooks.add(method(hookOwner, "communityMenu", LIST, true, 2, list, LIST));
        classes.put(hookOwner, hooks);
    }

    /** `iget-boolean v0, p0, [flag]; return v0`, with [hook] asked in front of the return when there is one. */
    private static Method blazeGetter(String owner, String name, ImmutableFieldReference flag, ImmutableMethodReference hook) {
        List<Instruction> body = new ArrayList<>(List.of(new ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 1, flag)));
        if (hook != null) body.addAll(List.of(invoke(Opcode.INVOKE_STATIC, hook, 0), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        body.add(new ImmutableInstruction11x(Opcode.RETURN, 0));
        return method(owner, name, "Z", false, 2, body);
    }

    private static void timestamps(Map<String, List<Method>> classes, String variant) {
        List<Instruction> body = new ArrayList<>(List.of(literal("pref_is_timestamps", 0), new ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
                invoke(Opcode.INVOKE_STATIC, ref("Lcom/tumblr/Remember;", "c", "Z", STRING, "Z"), 0, 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        if (!variant.equals("clean") && !variant.equals("missing")) body.addAll(List.of(
                invoke(Opcode.INVOKE_STATIC, ref(TIMESTAMPS, "show", "Z", "Z"), variant.equals("wrong-answer") ? 1 : 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        body.add(new ImmutableInstruction11x(Opcode.RETURN, 0));
        List<Instruction> setter = new ArrayList<>();
        if (variant.equals("changed-setter")) setter.add(new ImmutableInstruction11n(Opcode.CONST_4, 0, 1));
        setter.add(end());
        classes.put(USER_INFO, List.of(method(USER_INFO, "L", "Z", true, 2, body), method(USER_INFO, "x0", VOID, true, 1, setter, "Z")));
        classes.put("Lcom/tumblr/Remember;", List.of(method("Lcom/tumblr/Remember;", "c", "Z", true, 2,
                List.of(new ImmutableInstruction11x(Opcode.RETURN, 1)), STRING, "Z")));
        List<Method> header = new ArrayList<>(classes.getOrDefault(POST_HEADER, List.of()));
        header.removeIf(m -> m.getName().equals("D2"));
        header.add(method(POST_HEADER, "D2", "Z", false, 2, List.of(invoke(Opcode.INVOKE_STATIC, ref(USER_INFO, "L", "Z")),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0))));
        classes.put(POST_HEADER, header);
        if (!variant.equals("clean")) classes.put(TIMESTAMPS, List.of(method(TIMESTAMPS, "show", "Z", true, 2,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 1)), "Z")));
    }

    private static int captionAddress(List<Instruction> body, int at) {
        int address = 0;
        for (int k = 0; k < at; k++) address += body.get(k).getCodeUnits();
        return address;
    }

    private static void captionBranch(List<Instruction> body, int at, int target) {
        Instruction old = body.get(at);
        int offset = captionAddress(body, target) - captionAddress(body, at);
        if (old.getOpcode() == Opcode.GOTO) body.set(at, new ImmutableInstruction10t(Opcode.GOTO, offset));
        else if (old instanceof com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction two)
            body.set(at, new ImmutableInstruction22t(old.getOpcode(), two.getRegisterA(), two.getRegisterB(), offset));
        else body.set(at, new ImmutableInstruction21t(old.getOpcode(), ((com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction) old).getRegisterA(), offset));
    }

    private static Method captionMethod(String name, int registers, List<Instruction> body, List<ImmutableTryBlock> tries, String... parameters) {
        Method shape = method(ALT_TEXT, name, VOID, true, registers, body, parameters);
        int flags = AccessFlags.STATIC.getValue() | (name.equals("clearGallery") ? AccessFlags.PUBLIC.getValue()
                : name.equals("<clinit>") ? AccessFlags.CONSTRUCTOR.getValue() : AccessFlags.PRIVATE.getValue());
        return new ImmutableMethod(ALT_TEXT, name, shape.getParameters(), VOID, flags, Set.of(), Set.of(),
                new ImmutableMethodImplementation(registers, body, tries, List.of()));
    }

    private static List<Method> captionCleanup(String variant) {
        String view = "Landroid/view/View;", group = "Landroid/view/ViewGroup;", text = "Landroid/widget/TextView;",
                map = "Ljava/util/Map;", weak = "Ljava/lang/ref/WeakReference;";
        ImmutableFieldReference captions = new ImmutableFieldReference(ALT_TEXT, "CAPTIONS", map);
        // The layouts D8 writes under Morphe plugin 2.2.0 (DexDiff's imageCaptionCleanup pins the same ones).
        List<Instruction> clear = new ArrayList<>(List.of(
                new ImmutableInstruction21t(Opcode.IF_EQZ, 1, 1),
                new ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, captions), new ImmutableInstruction11x(Opcode.MONITOR_ENTER, 0),
                invoke(Opcode.INVOKE_INTERFACE, ref(map, "remove", OBJECT, OBJECT), 0, variant.equals("cleanup-wrong-key") ? 0 : 1),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1), new ImmutableInstruction21c(Opcode.CHECK_CAST, 1, new ImmutableTypeReference(weak)),
                new ImmutableInstruction11x(Opcode.MONITOR_EXIT, 0), new ImmutableInstruction21t(Opcode.IF_NEZ, 1, 1),
                new ImmutableInstruction11n(Opcode.CONST_4, 1, 0), new ImmutableInstruction10t(Opcode.GOTO, 1),
                invoke(Opcode.INVOKE_VIRTUAL, ref("Ljava/lang/ref/Reference;", "get", OBJECT), 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
                new ImmutableInstruction21c(Opcode.CHECK_CAST, 1, new ImmutableTypeReference(text)), new ImmutableInstruction21t(Opcode.IF_EQZ, 1, 1),
                invoke(Opcode.INVOKE_VIRTUAL, ref(view, "getParent", "Landroid/view/ViewParent;"), 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                new ImmutableInstruction22c(Opcode.INSTANCE_OF, 0, 0, new ImmutableTypeReference(group)), new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 1),
                invoke(Opcode.INVOKE_VIRTUAL, ref(view, "getParent", "Landroid/view/ViewParent;"), 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                new ImmutableInstruction21c(Opcode.CHECK_CAST, 0, new ImmutableTypeReference(group)),
                variant.equals("cleanup-removes-all") ? invoke(Opcode.INVOKE_VIRTUAL, ref(group, "removeAllViews", VOID), 0)
                        : invoke(Opcode.INVOKE_VIRTUAL, ref(group, "removeView", VOID, view), 0, 1),
                end(), new ImmutableInstruction11x(Opcode.MONITOR_EXIT, 0), new ImmutableInstruction11x(Opcode.THROW, 1),
                new ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 1), new ImmutableInstruction10t(Opcode.GOTO, 1)));
        captionBranch(clear, 0, 22); captionBranch(clear, 7, 10); captionBranch(clear, 9, 13);
        captionBranch(clear, 13, 22); captionBranch(clear, 17, 22); captionBranch(clear, 26, 23);
        int clearHandler = 25;
        if (variant.equals("cleanup-handler-redirect")) {
            clearHandler = clear.size();
            clear.addAll(List.of(new ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0),
                    new ImmutableInstruction21c(Opcode.CHECK_CAST, 1, new ImmutableTypeReference(view)),
                    invoke(Opcode.INVOKE_VIRTUAL, ref(view, "getParent", "Landroid/view/ViewParent;"), 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                    new ImmutableInstruction21c(Opcode.CHECK_CAST, 0, new ImmutableTypeReference(group)),
                    invoke(Opcode.INVOKE_VIRTUAL, ref(group, "removeView", VOID, view), 0, 1), end()));
        }
        List<Method> methods = new ArrayList<>();
        int clearStart = variant.equals("cleanup-try-range") ? 4 : 3;
        methods.add(captionMethod("clear", 2, clear, List.of(
                new ImmutableTryBlock(captionAddress(clear, clearStart), captionAddress(clear, 7) - captionAddress(clear, clearStart),
                        List.of(new ImmutableExceptionHandler(null, captionAddress(clear, clearHandler)))),
                new ImmutableTryBlock(captionAddress(clear, 23), captionAddress(clear, 24) - captionAddress(clear, 23),
                        List.of(new ImmutableExceptionHandler(null, captionAddress(clear, 25))))), view));
        List<Instruction> gallery = new ArrayList<>(List.of(
                new ImmutableInstruction22c(Opcode.INSTANCE_OF, 0, 4, new ImmutableTypeReference(IMAGE_ROW)), new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 1),
                new ImmutableInstruction21c(Opcode.CHECK_CAST, 4, new ImmutableTypeReference(IMAGE_ROW)),
                invoke(Opcode.INVOKE_INTERFACE, ref(IMAGE_ROW, "hushImageItems", "[" + OBJECT), 4), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 4),
                new ImmutableInstruction21t(Opcode.IF_EQZ, 4, 1), new ImmutableInstruction12x(Opcode.ARRAY_LENGTH, 0, 4),
                new ImmutableInstruction11n(Opcode.CONST_4, 1, 0), new ImmutableInstruction22t(Opcode.IF_GE, 1, 0, 1), new ImmutableInstruction23x(Opcode.AGET_OBJECT, 2, 4, 1),
                new ImmutableInstruction22c(Opcode.INSTANCE_OF, 3, 2, new ImmutableTypeReference(IMAGE_CONTAINER)), new ImmutableInstruction21t(Opcode.IF_EQZ, 3, 1),
                new ImmutableInstruction21c(Opcode.CHECK_CAST, 2, new ImmutableTypeReference(IMAGE_CONTAINER)),
                invoke(Opcode.INVOKE_INTERFACE, ref(IMAGE_CONTAINER, "hushImageFrame", view), 2), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
                invoke(Opcode.INVOKE_STATIC, ref(ALT_TEXT, variant.equals("cleanup-wrong-target") ? "clearUnowned" : "clear", VOID, view), 2),
                new ImmutableInstruction22b(Opcode.ADD_INT_LIT8, 1, 1, 1), new ImmutableInstruction10t(Opcode.GOTO, 1), end(),
                new ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 4), literal("Visible image descriptions", 0), literal("gallery caption cleanup", 1),
                invoke(Opcode.INVOKE_STATIC, ref("Lapp/hushtumblr/extension/shared/diagnostics/HookStatus;", "threw", VOID, STRING, STRING, "Ljava/lang/Throwable;"), 0, 1, 4), end()));
        captionBranch(gallery, 1, 18); captionBranch(gallery, 5, 18); captionBranch(gallery, 8, 18);
        captionBranch(gallery, 11, 16); captionBranch(gallery, 17, 8);
        int shift = 0;
        if (variant.equals("cleanup-gated")) {
            gallery.addAll(0, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 1)));
            captionBranch(gallery, 2, 21); shift = 3;
        }
        List<ImmutableTryBlock> galleryTries = List.of(new ImmutableTryBlock(captionAddress(gallery, shift), captionAddress(gallery, 16 + shift) - captionAddress(gallery, shift),
                List.of(new ImmutableExceptionHandler(variant.equals("cleanup-gallery-handler-type") ? "Ljava/lang/RuntimeException;" : null, captionAddress(gallery, 19 + shift)))));
        if (variant.equals("cleanup-empty")) { gallery = List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()); galleryTries = List.of(); }
        methods.add(captionMethod("clearGallery", 5, gallery, galleryTries, OBJECT));
        String mapType = variant.equals("cleanup-strong-map") ? "Ljava/util/HashMap;" : "Ljava/util/WeakHashMap;";
        methods.add(captionMethod("<clinit>", 1, List.of(new ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, new ImmutableTypeReference(mapType)),
                invoke(Opcode.INVOKE_DIRECT, ref(mapType, "<init>", VOID), 0), new ImmutableInstruction21c(Opcode.SPUT_OBJECT, 0, captions), end()), List.of()));
        List<Instruction> bind = new ArrayList<>(List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 1),
                new ImmutableInstruction21c(Opcode.NEW_INSTANCE, 1, new ImmutableTypeReference(text)), invoke(Opcode.INVOKE_VIRTUAL, ref(view, "getContext", CONTEXT), 4),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), invoke(Opcode.INVOKE_DIRECT, ref(text, "<init>", VOID, CONTEXT), 1, 0),
                new ImmutableInstruction21c(Opcode.SGET_OBJECT, 3, captions), new ImmutableInstruction11x(Opcode.MONITOR_ENTER, 3),
                new ImmutableInstruction21c(Opcode.NEW_INSTANCE, 2, new ImmutableTypeReference(weak)),
                invoke(Opcode.INVOKE_DIRECT, ref(weak, "<init>", VOID, OBJECT), 2, variant.equals("cleanup-unowned-value") ? 4 : 1),
                invoke(Opcode.INVOKE_INTERFACE, ref(map, "put", OBJECT, OBJECT, OBJECT), 3, 4, 2), new ImmutableInstruction11x(Opcode.MONITOR_EXIT, 3), end(),
                new ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0), new ImmutableInstruction11x(Opcode.MONITOR_EXIT, 3), new ImmutableInstruction11x(Opcode.THROW, 0)));
        if (variant.equals("cleanup-map-escape-after-put")) bind.add(13, invoke(Opcode.INVOKE_STATIC, ref(ALT_TEXT, "writeMap", VOID, map), 3));
        if (variant.equals("cleanup-map-alias-escape")) bind.addAll(13, List.of(new ImmutableInstruction12x(Opcode.MOVE_OBJECT, 0, 3),
                new ImmutableInstruction11n(Opcode.CONST_4, 3, 0), invoke(Opcode.INVOKE_STATIC, ref(ALT_TEXT, "writeMap", VOID, map), 0)));
        if (variant.equals("cleanup-map-mutation-after-put")) bind.add(13, invoke(Opcode.INVOKE_INTERFACE, ref(map, "clear", VOID), 3));
        if (variant.equals("cleanup-killed-register")) bind.addAll(13, List.of(new ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
                new ImmutableInstruction22b(Opcode.ADD_INT_LIT8, 3, 3, 1)));
        captionBranch(bind, 2, bind.size() - 4);
        List<ImmutableTryBlock> bindTries = new ArrayList<>(List.of(new ImmutableTryBlock(captionAddress(bind, 9), captionAddress(bind, 13) - captionAddress(bind, 9),
                List.of(new ImmutableExceptionHandler(null, captionAddress(bind, bind.size() - 3))))));
        if (variant.equals("cleanup-bypass-constructor")) {
            int handler = bind.size();
            bind.addAll(List.of(new ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 0), new ImmutableInstruction11n(Opcode.CONST_4, 1, 0), new ImmutableInstruction10t(Opcode.GOTO, 1)));
            captionBranch(bind, handler + 2, 7);
            bindTries.add(0, new ImmutableTryBlock(captionAddress(bind, 0), captionAddress(bind, 2), List.of(new ImmutableExceptionHandler(null, captionAddress(bind, handler)))));
        }
        methods.add(captionMethod("bind", 7, bind, bindTries, OBJECT, OBJECT, "Z"));
        if (variant.equals("cleanup-map-escape-after-put") || variant.equals("cleanup-map-alias-escape"))
            methods.add(captionMethod("writeMap", 1, List.of(invoke(Opcode.INVOKE_INTERFACE, ref(map, "clear", VOID), 0), end()), List.of(), map));
        if (variant.equals("cleanup-wrong-target")) methods.add(captionMethod("clearUnowned", 1, List.of(end()), List.of(), view));
        if (variant.equals("cleanup-map-escape")) methods.add(method(ALT_TEXT, "escape", map, true, 1,
                List.of(new ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, captions), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
        return methods;
    }

    private static void imageDescriptions(Map<String, List<Method>> classes, String variant) {
        boolean hooked = !variant.equals("clean");
        model(classes, IMAGE_BLOCK, new LinkedHashMap<>(Map.of("alt_text", ref(IMAGE_BLOCK, "j", STRING), "other", ref(IMAGE_BLOCK, "otherAlt", STRING),
                "media", ref(IMAGE_BLOCK, "original_hushPhotoSizes", LIST))));
        String frame = "Landroid/widget/FrameLayout;", view = "Landroid/view/View;", images = "[" + PHOTO_ROW_ITEM;
        List<Method> container = new ArrayList<>(List.of(abstractMethod(PHOTO_CONTAINER, "i0", frame)));
        List<Method> row = new ArrayList<>(List.of(abstractMethod(GALLERY_ROW, "Y", images)));
        if (hooked) {
            classes.put(IMAGE_DESCRIPTION, List.of(abstractMethod(IMAGE_DESCRIPTION, "hushAltText", STRING)));
            classes.put(IMAGE_CONTAINER, List.of(abstractMethod(IMAGE_CONTAINER, "hushImageFrame", view)));
            classes.put(IMAGE_ROW, List.of(abstractMethod(IMAGE_ROW, "hushImageItems", "[" + OBJECT)));
            List<Method> image = new ArrayList<>(classes.get(IMAGE_BLOCK));
            if (!variant.equals("missing-alt-bridge")) image.add(method(IMAGE_BLOCK, "hushAltText", STRING, false, 2,
                    List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(IMAGE_BLOCK, variant.equals("wrong-alt-getter") ? "otherAlt" : "j", STRING), 1),
                            new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
            classes.put(IMAGE_BLOCK, image);
            if (!variant.equals("missing-container-bridge")) container.add(method(PHOTO_CONTAINER, "hushImageFrame", view, false, 2,
                    List.of(invoke(variant.equals("wrong-container-invoke") ? Opcode.INVOKE_VIRTUAL : Opcode.INVOKE_INTERFACE,
                                    ref(PHOTO_CONTAINER, "i0", frame), 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                            new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
            if (!variant.equals("missing-row-bridge")) row.add(method(GALLERY_ROW, "hushImageItems", "[" + OBJECT, false, 2,
                    List.of(invoke(Opcode.INVOKE_INTERFACE, ref(GALLERY_ROW, "Y", images), 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                            new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
            List<Method> hooks = captionCleanup(variant);
            for (String name : List.of("photo", "gallery")) hooks.add(method(ALT_TEXT, name, VOID, true, 3,
                    variant.equals("uncontrolled-" + name) ? List.of(end()) : List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, name.equals("gallery") ? 1 : 0),
                            invoke(Opcode.INVOKE_STATIC, ref(ALT_TEXT, "bind", VOID, OBJECT, OBJECT, "Z"), 1, 2, 0), end()), OBJECT, OBJECT));
            classes.put(ALT_TEXT, hooks);
        }
        classes.put(PHOTO_CONTAINER, container); classes.put(GALLERY_ROW, row);
        classes.put(PHOTO_HOLDER, List.of()); classes.put(PHOTO_ROW_ITEM, List.of());
        List<Instruction> photo = new ArrayList<>();
        if (hooked && !variant.equals("missing-photo")) photo.addAll(List.of(new ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 1,
                        new ImmutableFieldReference(PHOTO_BINDER, variant.equals("wrong-photo-field") ? "d" : "c", IMAGE_BLOCK)),
                invoke(Opcode.INVOKE_STATIC, ref(ALT_TEXT, "photo", VOID, OBJECT, OBJECT), variant.equals("wrong-photo-holder") ? 3 : 2, 0)));
        photo.add(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0)); photo.add(end());
        classes.put(PHOTO_BINDER, List.of(method(PHOTO_BINDER, "i", VOID, false, 5, photo, PHOTO_HOLDER, "Ldal;", STRING)));
        List<Instruction> gallery = new ArrayList<>(), full = new ArrayList<>();
        if (hooked && !variant.equals("missing-gallery")) gallery.add(invoke(Opcode.INVOKE_STATIC, ref(ALT_TEXT, "gallery", VOID, OBJECT, OBJECT),
                2, variant.equals("wrong-gallery-image") ? 1 : 3));
        if (hooked && !variant.equals("missing-clear")) full.add(invoke(Opcode.INVOKE_STATIC, ref(ALT_TEXT, "clearGallery", VOID, OBJECT),
                variant.equals("wrong-clear-row") ? 5 : 6));
        gallery.add(end()); full.add(end());
        classes.put(GALLERY_BINDER, List.of(method(GALLERY_BINDER, "r", VOID, false, 4, gallery, CONTEXT, PHOTO_ROW_ITEM, IMAGE_BLOCK),
                method(GALLERY_BINDER, "n", VOID, false, 9, full, CONTEXT, "Lcom/tumblr/analytics/ScreenType;", "Lacp;", "Lke8;", "Lx6f;", GALLERY_ROW, "Ldal;", "Lto2;")));
    }

    private static void smallCase(File root, String name, Map<String, List<Method>> classes, String family, String reason) throws Exception {
        write(root, name, classes, true, family);
        SMALL_CASES.add(name + "|" + reason.isEmpty() + "|" + reason);
    }

    private static void smallSelectors(File root, Map<String, List<Method>> settings, Map<String, List<Method>> sdkClean) throws Exception {
        SMALL_CASES.clear();
        for (String variant : List.of("good", "missing", "copy-missing", "wrong-list", "late", "direct-missing", "direct-wrong-id", "direct-late")) {
            reset(); enable("hideReblogs");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            timeline(classes, variant); postBridge(classes, "good");
            smallCase(root, "feature-small-timeline-" + variant, classes, "hideReblogs", variant.equals("good") ? ""
                    : variant.contains("missing") ? "has 0 calls" : variant.endsWith("late") ? "is not where its rule puts it" : "doesn't take what its rule hands it");
        }
        for (String variant : List.of("good", "missing", "wrong-next", "wrong-flag", "wrong-load", "late", "uncontrolled")) {
            reset(); enable("hideReblogs");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            timeline(classes, "good"); postBridge(classes, "good"); paging(classes, variant);
            smallCase(root, "feature-small-paging-" + variant, classes, "hideReblogs", variant.equals("good") ? ""
                    : variant.equals("missing") ? "has 0 calls" : variant.equals("late") ? "is not where its rule puts it"
                    : variant.equals("uncontrolled") ? "no compiled family control" : "doesn't go on from an emptied page the way its rule says");
        }
        for (String variant : List.of("good", "missing", "wrong-getter", "null")) {
            reset(); enable("hideSuggestedBlogs");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            timeline(classes, true); carousel(classes, variant);
            smallCase(root, "feature-small-carousel-" + variant, classes, "hideSuggestedBlogs", variant.equals("good") ? ""
                    : variant.equals("missing") ? "missing or duplicated compiled method" : "doesn't answer a carousel's items through");
        }
        for (String variant : List.of("good", "missing", "wrong-answer", "join-missing")) {
            reset(); enable("hideFollowButton");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            followButton(classes, variant);
            smallCase(root, "feature-small-follow-" + variant, classes, "hideFollowButton", variant.equals("good") ? ""
                    : variant.equals("missing") ? "has 0 calls" : variant.equals("join-missing") ? "communityJoined(I)I has 0 calls"
                    : "isn't asked first thing");
        }
        for (String variant : List.of("good", "missing", "wrong-answer", "missing-bridge", "wrong-null-target")) {
            reset(); enable("tagBlogSearch");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            tagBlogLinks(classes, variant);
            smallCase(root, "feature-small-tag-blog-" + variant, classes, "tagBlogSearch", variant.equals("good") ? ""
                    : variant.equals("missing") ? "has 0 calls" : variant.equals("wrong-answer") ? "doesn't take what its rule hands it"
                    : "doesn't answer the tag listener's blog name with a null fallback");
        }
        for (String variant : List.of("good", "missing", "early", "late", "wrong-tag", "uncontrolled")) {
            reset(); enable("hidePostsWithWords");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            timeline(classes, "good"); postBridge(classes, "good"); tagPress(classes, variant);
            smallCase(root, "feature-small-tag-press-" + variant, classes, "hidePostsWithWords", variant.equals("good") ? ""
                    : variant.equals("missing") ? "has 0 calls" : variant.equals("wrong-tag") ? "doesn't take what its rule hands it"
                    : variant.equals("uncontrolled") ? "no compiled family control" : "is not where its rule puts it");
        }
        String row = BASE + "timeline/SeenPosts;->row(Landroid/view/View;" + OBJECT + ")V";
        // The good row needs the whole dashboard page and account hooks, so only the real app's patch check has it.
        for (String variant : List.of("missing", "early", "late", "wrong-view", "wrong-card", "live-register", "uncontrolled")) {
            reset(); enable("dimSeenPosts");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            seenPostRows(classes, variant);
            smallCase(root, "feature-small-seen-rows-" + variant, classes, "dimSeenPosts", variant.equals("missing") ? row + " has 0 calls"
                    : variant.equals("uncontrolled") ? "no compiled family control" : variant.equals("early") || variant.equals("late")
                    ? row + " is not where its rule puts it" : "doesn't hand over its own view and card");
        }
        for (String variant : List.of("good", "missing-press", "late-press", "wrong-post", "one-menu", "late-list", "wrong-arguments", "backwards-choice", "missing-post", "uncontrolled")) {
            reset(); enable("saveAllPhotos");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            postBridge(classes, "good"); photoMenu(classes, variant);
            smallCase(root, "feature-small-photo-menu-" + variant, classes, "saveAllPhotos", variant.equals("good") ? ""
                    : variant.equals("missing-press") || variant.equals("one-menu") ? "has 0 calls"
                    : variant.equals("late-press") || variant.equals("wrong-post") ? "doesn't hand over the photo and its card's post first"
                    : variant.equals("late-list") ? "is not where its rule puts it" : variant.equals("wrong-arguments") ? "doesn't take what its rule hands it"
                    : variant.equals("backwards-choice") ? "isn't asked first thing" : variant.equals("missing-post") ? "doesn't hand back" : "no compiled family control");
        }
        for (String family : List.of("hideLikeButton", "hideReblogButton", "hideCommentButton", "hideShareButton", "hideSaveButton")) {
            boolean community = !family.equals("hideReblogButton") && !family.equals("hideSaveButton");
            for (String variant : community ? List.of("good", "missing", "missing-community", "wrong-community") : List.of("good", "missing")) {
                reset(); enable(family);
                Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
                footerButtons(classes, family, variant);
                smallCase(root, "feature-small-footer-" + family + "-" + variant, classes, family, variant.equals("good") ? ""
                        : variant.equals("wrong-community") ? "doesn't take what its rule hands it" : "has 0 calls");
            }
        }
        for (String variant : List.of("good", "missing", "wrong-badge", "missing-menu", "wrong-count", "swapped-menu")) {
            reset(); enable("hideUnreadDots");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            unreadDots(classes, variant);
            smallCase(root, "feature-small-unread-" + variant, classes, "hideUnreadDots", variant.equals("good") ? ""
                    : variant.startsWith("missing") ? "has 0 calls" : variant.equals("swapped-menu") ? "is not where its rule puts it"
                    : "doesn't take what its rule hands it");
        }
        for (String variant : List.of("good", "missing", "wrong-register", "unguarded")) {
            reset(); enable("hideDashboardTabRow");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            dashboardTabRow(classes, variant);
            smallCase(root, "feature-small-tab-row-" + variant, classes, "hideDashboardTabRow", variant.equals("good") ? ""
                    : variant.equals("missing") ? "has 0 calls" : variant.equals("wrong-register") ? "doesn't take what its rule hands it"
                    : "isn't asked first thing");
        }
        // Only the tab row's part of Fix hard-to-read text: the related tags and the search boxes need the real app.
        for (String variant : List.of("missing", "late", "wrong-view", "uncontrolled")) {
            reset(); enable("fixHardToReadText");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            growingTabs(classes, variant);
            String grown = BASE + "ui/ReadableText;->tabRow(Landroid/view/View;)V";
            smallCase(root, "feature-small-growing-tabs-" + variant, classes, "fixHardToReadText", variant.equals("missing") ? grown + " has 0 calls"
                    : variant.equals("late") ? grown + " is not where its rule puts it" : variant.equals("uncontrolled") ? "no compiled family control"
                    : grown + " doesn't take what its rule hands it");
        }
        for (String variant : List.of("good", "missing-formats", "late-formats", "missing-font", "wrong-style", "lost-font", "uncast", "uncontrolled")) {
            reset(); enable("plainPostText");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            postText(classes, variant);
            smallCase(root, "feature-small-post-text-" + variant, classes, "plainPostText", variant.equals("good") ? ""
                    : variant.startsWith("missing") ? "has 0 calls" : variant.equals("late-formats") ? "is not where its rule puts it"
                    : variant.equals("uncast") ? "answer isn't cast back to" : variant.equals("uncontrolled") ? "no compiled family control"
                    : "doesn't take what its rule hands it");
        }
        for (String variant : List.of("good", "missing", "late", "wrong-block", "lost", "uncontrolled")) {
            reset(); enable("fillReaderName");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            readerText(classes, variant);
            smallCase(root, "feature-small-reader-name-" + variant, classes, "fillReaderName", switch (variant) {
                case "good" -> "";
                case "missing" -> "has 0 calls";
                case "late" -> "is not where its rule puts it";
                case "uncontrolled" -> "no compiled family control";
                default -> "doesn't take what its rule hands it";
            });
        }
        for (String variant : List.of("good", "missing", "missing-post", "late", "wrong-views", "wrong-post", "uncontrolled")) {
            reset(); enable("quickTags");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            tagScreen(classes, variant);
            smallCase(root, "feature-small-quick-tags-" + variant, classes, "quickTags", switch (variant) {
                case "good" -> "";
                case "missing", "missing-post" -> "has 0 calls";
                case "late" -> "is not where its rule puts it";
                case "uncontrolled" -> "no compiled family control";
                default -> "doesn't take what its rule hands it";
            });
        }
        // The clean target has all four Blaze answers, so a build that skips them, the capability off, is refused too.
        for (String variant : List.of("good", "missing", "wrong-register", "uncontrolled", "false-capability")) {
            reset(); enable("hideBlazePrompts");
            if (variant.equals("false-capability")) FLAGS.put("blazeButtons", false);
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            featureSwitch(classes, true); blazeButtons(classes, variant);
            smallCase(root, "feature-small-blaze-" + variant, classes, "hideBlazePrompts", switch (variant) {
                case "good" -> "";
                case "missing", "false-capability" -> "has 0 calls";
                case "wrong-register" -> "doesn't take what its rule hands it";
                default -> "no compiled family control";
            });
        }
        if (FAMILIES.containsKey("showPostTimestamps")) for (String variant : List.of("good", "missing", "wrong-answer", "changed-setter")) {
            reset(); enable("showPostTimestamps");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            timestamps(classes, variant);
            smallCase(root, "feature-small-timestamps-" + variant, classes, "showPostTimestamps", variant.equals("good") ? ""
                    : variant.equals("missing") ? "has 0 calls" : variant.equals("changed-setter") ? "native timestamp setter changed" : "doesn't take what its rule hands it");
        }
        if (FAMILIES.containsKey("visibleAltText")) for (String variant : List.of("good", "missing-photo", "wrong-photo-field", "wrong-photo-holder",
                "missing-gallery", "wrong-gallery-image", "missing-clear", "wrong-clear-row", "missing-alt-bridge", "wrong-alt-getter",
                "missing-container-bridge", "wrong-container-invoke", "missing-row-bridge", "cleanup-wrong-key", "cleanup-removes-all",
                "cleanup-wrong-target", "cleanup-gated", "cleanup-empty", "cleanup-strong-map", "cleanup-unowned-value", "cleanup-map-escape",
                "uncontrolled-photo", "uncontrolled-gallery", "cleanup-map-escape-after-put", "cleanup-map-alias-escape", "cleanup-map-mutation-after-put",
                "cleanup-killed-register", "cleanup-bypass-constructor", "cleanup-handler-redirect", "cleanup-try-range", "cleanup-gallery-handler-type")) {
            reset(); enable("visibleAltText");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            imageDescriptions(classes, variant);
            String reason = switch (variant) {
                case "good", "cleanup-killed-register" -> "";
                case "missing-photo", "missing-gallery", "missing-clear" -> "has 0 calls";
                case "wrong-photo-field", "wrong-photo-holder" -> "doesn't take the current image from its native binder field";
                case "wrong-gallery-image", "wrong-clear-row" -> "doesn't take what its rule hands it";
                case "missing-alt-bridge" -> "doesn't implement";
                case "wrong-alt-getter" -> "doesn't hand back";
                case "missing-container-bridge", "missing-row-bridge" -> "doesn't extend its image-description bridge";
                case "cleanup-wrong-key", "cleanup-removes-all", "cleanup-wrong-target", "cleanup-gated", "cleanup-empty", "cleanup-strong-map",
                        "cleanup-unowned-value", "cleanup-map-escape", "cleanup-map-escape-after-put", "cleanup-map-alias-escape", "cleanup-map-mutation-after-put",
                        "cleanup-bypass-constructor", "cleanup-handler-redirect", "cleanup-try-range", "cleanup-gallery-handler-type" -> "gallery caption cleanup ownership changed";
                case "uncontrolled-photo", "uncontrolled-gallery" -> "no compiled family control";
                default -> "doesn't hand back its native image container getter";
            };
            smallCase(root, "feature-small-captions-" + variant, classes, "visibleAltText", reason);
        }
        for (String variant : List.of("good", "wrong-first-mask", "wrong-trail-mask", "swapped-presence-masks", "wrong-paid-bits", "wrong-trail-bit",
                "missing-presence-hook", "missing-error-return", "wrong-known-getter")) {
            reset(); enable("hideAds");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            timeline(classes, true); featureSwitch(classes, true); paidPostBridge(classes, variant);
            smallCase(root, "feature-small-paid-presence-" + variant, classes, "hideAds", variant.equals("good") ? ""
                    : variant.equals("wrong-known-getter") ? "paid-post ownership presence bridge changed" : "Post JSON presence proof changed");
        }
        // Against the SDK launch clean, the only one with Crashlytics in it.
        for (String variant : List.of("crash-good", "crash-missing", "crash-wrong-value")) {
            reset(); enable("disableAnalytics");
            FLAGS.put("liveRampStartup", true);
            FLAGS.put("crashReports", true);
            Map<String, List<Method>> classes = new LinkedHashMap<>(sdkClean);
            classes.putAll(hosts(true));
            featureSwitch(classes, true);
            sdkStartup(classes, variant);
            smallCase(root, "feature-sdk-startup-" + variant, classes, "disableAnalytics", variant.equals("crash-good") ? ""
                    : variant.equals("crash-missing") ? "has 0 calls" : "doesn't take what its rule hands it");
        }
        Files.write(new File(root, "small-selector-cases.txt").toPath(), SMALL_CASES, StandardCharsets.UTF_8);
    }

    private static void featureSwitch(Map<String, List<Method>> classes, boolean hooked) {
        featureSwitch(classes, hooked ? "good" : "clean");
    }

    private static void featureSwitch(Map<String, List<Method>> classes, String variant) {
        boolean hooked = !variant.equals("clean") && !variant.equals("missing");
        classes.put(FEATURE, List.of(method(FEATURE, "<clinit>", VOID, true, 1,
                List.of(literal("Whether or not we should show the Tumblr Blaze landing page banner", 0), end()))));
        List<Instruction> body = new ArrayList<>(List.of(literal("a flag", 0), literal("a bucket", 1),
                new ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                invoke(Opcode.INVOKE_STATIC, ref("Lfixture/FeatureCompare;", "same", "Z", STRING, STRING, "Z"), 0, 1, 2),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        if (hooked) {
            body.add(invoke(Opcode.INVOKE_STATIC, ref(FEATURE_SWITCHES, "isEnabled", "Z", "Ljava/lang/Enum;", "Z"), 4,
                    variant.equals("wrong-value") ? 2 : 0));
            body.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0));
        }
        body.add(new ImmutableInstruction11x(Opcode.RETURN, 0));
        classes.put(FEATURE_CHECK, List.of(method(FEATURE_CHECK, "check", "Z", false, 6, body, FEATURE, STRING),
                method(FEATURE_CHECK, "note", VOID, true, 1,
                        List.of(literal("You're checking for Feature.isEnabled() with a non-boolean bucket!", 0), end()))));
        classes.put("Lfixture/FeatureCompare;", List.of(method("Lfixture/FeatureCompare;", "same", "Z", true, 3,
                List.of(new ImmutableInstruction11x(Opcode.RETURN, 2)), STRING, STRING, "Z")));
        if (hooked) classes.put(FEATURE_SWITCHES, List.of(method(FEATURE_SWITCHES, "isEnabled", "Z", true, 3,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 2)),
                "Ljava/lang/Enum;", "Z")));
    }

    /** A model adapter with two arguments, writing keys before their own zero-argument getters. */
    private static void model(Map<String, List<Method>> classes, String owner, Map<String, ImmutableMethodReference> getters) {
        List<Method> methods = new ArrayList<>();
        List<Instruction> writer = new ArrayList<>();
        getters.forEach((key, getter) -> {
            methods.add(method(owner, getter.getName(), getter.getReturnType(), false, 2,
                    List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                            new ImmutableInstruction11x(getter.getReturnType().equals("Z") ? Opcode.RETURN : Opcode.RETURN_OBJECT, 0))));
            writer.add(literal(key, 0));
            writer.add(invoke(Opcode.INVOKE_VIRTUAL, getter, 3));
            writer.add(new ImmutableInstruction11x(getter.getReturnType().equals("Z") ? Opcode.MOVE_RESULT : Opcode.MOVE_RESULT_OBJECT, 0));
        });
        classes.put(owner, methods);
        writer.add(end());
        String adapter = owner.substring(0, owner.length() - 1) + "JsonAdapter;";
        classes.put(adapter, List.of(method(adapter, "toJson", VOID, false, 4, writer, OBJECT, owner)));
    }

    private static void paidPostBridge(Map<String, List<Method>> classes, String variant) {
        boolean hooked = !variant.equals("clean");
        Map<String, ImmutableMethodReference> getters = new LinkedHashMap<>();
        getters.put("header_context", ref(POST, "header", HEADER));
        getters.put("followed", ref(POST, "followed", "Z"));
        getters.put("can_edit", ref(POST, "editable", "Z"));
        getters.put("other_header", ref(POST, "otherHeader", HEADER));
        getters.put("id", ref(POST, "original_hushPostId", STRING));
        getters.put("reblogged_root_id", ref(POST, "original_hushReblogRootId", STRING));
        for (String name : List.of("hushContent", "hushTrail", "hushTags", "hushSummary", "hushRebloggedFrom", "hushBlogName", "hushState", "hushReplyPreview"))
            getters.put(postKey(name), ref(POST, "original_" + name,
                    name.equals("hushState") || name.equals("hushReplyPreview") ? OBJECT
                            : name.equals("hushSummary") || name.equals("hushRebloggedFrom") || name.equals("hushBlogName") ? STRING : LIST));
        getters.put("community", ref(POST, "original_hushCommunity", SHORT_COMMUNITY_INFO));
        model(classes, POST, getters);
        model(classes, HEADER, Map.of("icon", ref(HEADER, "icon", STRING), "other_icon", ref(HEADER, "otherIcon", STRING)));
        postJsonPresence(classes, hooked, variant);
        if (!hooked) return;
        classes.put(PAID_POST, List.of(abstractMethod(PAID_POST, "hushHeaderIcon", STRING),
                abstractMethod(PAID_POST, "hushFollowed", "Z"), abstractMethod(PAID_POST, "hushCanEdit", "Z"), abstractMethod(PAID_POST, "hushPaidContextKnown", "Z")));
        List<Method> post = new ArrayList<>(classes.get(POST));
        post.add(method(POST, "hushPaidContextKnown", "Z", false, 2, List.of(
                new ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 1, new ImmutableFieldReference(POST,
                        variant.equals("wrong-known-getter") ? "hushRootTrailPresent" : "hushPaidContextKnown", "Z")), new ImmutableInstruction11x(Opcode.RETURN, 0))));
        for (String name : List.of("hushFollowed", "hushCanEdit")) post.add(method(POST, name, "Z", false, 2,
                List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(POST, name.equals("hushFollowed") ? "followed" : "editable", "Z"), 1),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0))));
        if (!variant.equals("missing")) {
            List<Instruction> icon = new ArrayList<>(List.of(
                    invoke(Opcode.INVOKE_VIRTUAL, ref(POST, variant.equals("wrong-header") ? "otherHeader" : "header", HEADER), 1),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                    new ImmutableInstruction21t(Opcode.IF_EQZ, 0, variant.equals("wrong-null-target") ? 8 : 7),
                    invoke(Opcode.INVOKE_VIRTUAL, ref(HEADER, variant.equals("wrong-icon") ? "otherIcon" : "icon", STRING), 0),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                    variant.equals("wrong-null-value") ? literal("absent", 0) : new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                    new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
            post.add(method(POST, "hushHeaderIcon", STRING, false, 2, icon));
        }
        classes.put(POST, post);
    }

    /** Shared with the independent root fixture. Existing model fields, getters and writer stay intact. */
    static void addPostJsonPresence(Map<String, ClassDef> classes, boolean patched, String fault) {
        String adapter = POST.substring(0, POST.length() - 1) + "JsonAdapter;";
        Map<String, List<Method>> methods = new LinkedHashMap<>();
        for (String owner : List.of(POST, adapter)) {
            List<Method> values = new ArrayList<>(); classes.get(owner).getMethods().forEach(values::add); methods.put(owner, values);
        }
        postJsonPresence(methods, patched, fault);
        for (String owner : methods.keySet()) {
            ClassDef original = classes.get(owner); List<Field> fields = new ArrayList<>(); original.getFields().forEach(fields::add);
            if (patched && owner.equals(POST)) for (String name : List.of("hushRootTrailPresent", "hushPaidContextKnown"))
                fields.add(new ImmutableField(owner, name, "Z", AccessFlags.PRIVATE.getValue(), null, Set.of(), Set.of()));
            classes.put(owner, new ImmutableClassDef(owner, original.getAccessFlags(), original.getSuperclass(), original.getInterfaces(),
                    original.getSourceFile(), original.getAnnotations(), fields, methods.get(owner)));
        }
    }

    private static int codeOffset(List<Instruction> body, int from, int to) {
        int result = 0; for (int k = from; k < to; k++) result += body.get(k).getCodeUnits(); return result;
    }

    private static void postJsonPresence(Map<String, List<Method>> classes, boolean patched, String fault) {
        String adapter = POST.substring(0, POST.length() - 1) + "JsonAdapter;";
        String[] parameters = new String[159]; Arrays.fill(parameters, "I"); parameters[158] = "Lhi7;";
        List<Method> model = new ArrayList<>(classes.get(POST));
        model.removeIf(m -> m.getName().equals("<init>") && m.getParameterTypes().size() == 159);
        model.add(new ImmutableMethod(POST, "<init>", Arrays.stream(parameters).map(p -> new ImmutableMethodParameter(p, Set.of(), null)).toList(),
                VOID, AccessFlags.PUBLIC.getValue() | AccessFlags.CONSTRUCTOR.getValue(), Set.of(), Set.of(), new ImmutableMethodImplementation(160,
                List.of(invoke(Opcode.INVOKE_DIRECT, ref(OBJECT, "<init>", VOID), 0), end()), List.of(), List.of())));
        if (patched) {
            List<Instruction> setter = List.of(new ImmutableInstruction31i(Opcode.CONST, 0, fault.equals("wrong-paid-bits") ? 0x80000 : 0x4080000),
                    new ImmutableInstruction12x(Opcode.AND_INT_2ADDR, 2, 0), new ImmutableInstruction21t(Opcode.IF_NEZ, 2, 4),
                    new ImmutableInstruction11n(Opcode.CONST_4, 0, 1), new ImmutableInstruction10t(Opcode.GOTO, 2), new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                    new ImmutableInstruction22c(Opcode.IPUT_BOOLEAN, 0, 1, new ImmutableFieldReference(POST, "hushPaidContextKnown", "Z")),
                    new ImmutableInstruction22b(Opcode.SHR_INT_LIT8, 0, 3, fault.equals("wrong-trail-bit") ? 1 : 2),
                    new ImmutableInstruction22b(Opcode.AND_INT_LIT8, 0, 0, 1),
                    new ImmutableInstruction22b(Opcode.XOR_INT_LIT8, 0, 0, 1),
                    new ImmutableInstruction22c(Opcode.IPUT_BOOLEAN, 0, 1, new ImmutableFieldReference(POST, "hushRootTrailPresent", "Z")), end());
            model.add(new ImmutableMethod(POST, "hushSetJsonPresence", List.of(new ImmutableMethodParameter("I", Set.of(), null), new ImmutableMethodParameter("I", Set.of(), null)),
                    VOID, AccessFlags.PUBLIC.getValue() | AccessFlags.SYNTHETIC.getValue(), Set.of(), Set.of(), new ImmutableMethodImplementation(4, setter, List.of(), List.of())));
        }
        classes.put(POST, model);
        // Tumblr 47.4.1.100's reader: two more Post fields than 47.3 put the pins past the start up to 21 further on, the
        // first and trail masks reach the constructor in v158 and v162, and the missing-fields branch returns v161's null.
        List<Instruction> reader = new ArrayList<>(); for (int k = 0; k < 2223; k++) reader.add(new ImmutableInstruction10x(Opcode.NOP));
        reader.set(0, new ImmutableInstruction11n(Opcode.CONST_4, 0, 0));
        reader.set(10, new ImmutableInstruction11n(Opcode.CONST_4, 10, -1));
        reader.set(66, new ImmutableInstruction12x(Opcode.MOVE, 4, 10));
        for (int k = 67; k <= 69; k++) reader.set(k, new ImmutableInstruction12x(Opcode.MOVE, k - 62, k - 63));
        reader.set(185, new ImmutableInstruction31i(Opcode.CONST, 178, ~0x80000));
        reader.set(175, new ImmutableInstruction31i(Opcode.CONST, 168, ~0x4000000));
        reader.set(229, new ImmutableInstruction12x(Opcode.MOVE, 7, 3));
        reader.set(412, new ImmutableInstruction22b(Opcode.AND_INT_LIT8, 3, 7, -5));
        reader.set(1747, new ImmutableInstruction12x(Opcode.MOVE, 10, 3));
        reader.set(1766, new ImmutableInstruction23x(Opcode.AND_INT, 3, 10, 168));
        reader.set(1899, new ImmutableInstruction23x(Opcode.AND_INT, 3, 10, 178));
        reader.set(2099, new ImmutableInstruction21s(Opcode.CONST_16, 161, 0));
        reader.set(2103, new ImmutableInstruction21t(Opcode.IF_NEZ, 0, 1));
        reader.set(2132, new ImmutableInstruction21c(Opcode.NEW_INSTANCE, 4, new ImmutableTypeReference(POST)));
        reader.set(2133, new ImmutableInstruction22x(Opcode.MOVE_FROM16, 162, 7));
        reader.set(2147, new ImmutableInstruction22x(Opcode.MOVE_FROM16, 158, 10));
        // The range's last register is the constructor's Lhi7; marker, which a null fills here.
        reader.set(2204, new ImmutableInstruction21s(Opcode.CONST_16, 163, 0));
        reader.set(2205, new ImmutableInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, 4, 160, ref(POST, "<init>", VOID, parameters)));
        reader.set(2206, new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 4));
        reader.set(2219, invoke(Opcode.INVOKE_STATIC, ref("Llwb;", "a", VOID, STRING), 0));
        reader.set(2220, new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 161));
        int error = 2207;
        if (patched && !fault.equals("missing-presence-hook")) {
            reader.addAll(2206, List.of(new ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 0, 4),
                    new ImmutableInstruction22x(Opcode.MOVE_FROM16, 1, fault.equals("wrong-first-mask") ? 157 : fault.equals("swapped-presence-masks") ? 162 : 158),
                    new ImmutableInstruction22x(Opcode.MOVE_FROM16, 2, fault.equals("wrong-trail-mask") ? 161 : fault.equals("swapped-presence-masks") ? 158 : 162),
                    invoke(Opcode.INVOKE_VIRTUAL, ref(POST, "hushSetJsonPresence", VOID, "I", "I"), 0, 1, 2)));
            error += 4;
        }
        reader.set(2103, new ImmutableInstruction21t(Opcode.IF_NEZ, 0, codeOffset(reader, 2103, error)));
        if (patched && fault.equals("missing-error-return")) reader.set(error + 13, new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1));
        List<Method> adapterMethods = new ArrayList<>(classes.get(adapter)); adapterMethods.removeIf(m -> m.getName().equals("fromJson"));
        adapterMethods.add(method(adapter, "fromJson", OBJECT, false, 182, reader, "Lkyb;")); classes.put(adapter, adapterMethods);
    }

    private static String postKey(String name) {
        return switch (name) {
            case "hushContent" -> "content";
            case "hushTrail" -> "trail";
            case "hushTags" -> "tags";
            case "hushSummary" -> "summary";
            case "hushRebloggedFrom" -> "reblogged_from_id";
            case "hushBlogName" -> "blog_name";
            case "hushState" -> "state";
            case "hushReplyPreview" -> "reply_preview";
            case "hushText" -> "text";
            default -> throw new IllegalArgumentException(name);
        };
    }

    private static void postBridge(Map<String, List<Method>> classes, String variant) {
        boolean hooked = !variant.equals("clean");
        if (!hooked) {
            model(classes, REBLOG_TRAIL, Map.of("content", ref(REBLOG_TRAIL, "original_hushContent", LIST)));
            model(classes, TEXT_BLOCK, Map.of("text", ref(TEXT_BLOCK, "original_hushText", STRING)));
            return;
        }
        for (String owner : List.of(POST, REBLOG_TRAIL, TEXT_BLOCK)) {
            String face = BASE + "timeline/" + (owner.equals(POST) ? "HushPost;" : owner.equals(REBLOG_TRAIL) ? "HushTrail;" : "HushText;");
            List<String> names = owner.equals(POST) ? List.of("hushContent", "hushTrail", "hushTags", "hushSummary", "hushRebloggedFrom", "hushBlogName")
                    : owner.equals(REBLOG_TRAIL) ? List.of("hushContent") : List.of("hushText");
            List<Method> model = new ArrayList<>(classes.get(owner)), bridge = new ArrayList<>();
            for (String name : names) {
                String result = name.equals("hushSummary") || name.equals("hushRebloggedFrom") || name.equals("hushBlogName") || name.equals("hushText") ? STRING : LIST;
                bridge.add(abstractMethod(face, name, result));
                if (variant.equals("missing") && name.equals("hushTags") || variant.equals("missing-trail") && owner.equals(REBLOG_TRAIL)) continue;
                String target = variant.equals("wrong-getter") && name.equals("hushTags") ? "original_hushTrail" : "original_" + name;
                model.add(method(owner, name, result, false, 2, List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(owner, target, result), 1),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
            }
            classes.put(owner, model);
            classes.put(face, bridge);
        }
        // Keep reblogs in communities and unpublished post state: each bridge hands its model field back as an object.
        List<Method> post = new ArrayList<>(classes.get(POST));
        post.add(method(POST, "hushCommunity", OBJECT, false, 2, List.of(
                invoke(Opcode.INVOKE_VIRTUAL, ref(POST, "original_hushCommunity", SHORT_COMMUNITY_INFO), 1),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
        post.add(method(POST, "hushState", OBJECT, false, 2, List.of(
                invoke(Opcode.INVOKE_VIRTUAL, ref(POST, "original_hushState", OBJECT), 1),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
        post.add(method(POST, "hushReplyPreview", OBJECT, false, 2, List.of(
                invoke(Opcode.INVOKE_VIRTUAL, ref(POST, "original_hushReplyPreview", OBJECT), 1),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
        classes.put(POST, post);
        classes.put(COMMUNITY_POST, List.of(abstractMethod(COMMUNITY_POST, "hushCommunity", OBJECT)));
        classes.put(POST_STATE, List.of(
                abstractMethod(POST_STATE, "hushState", OBJECT),
                abstractMethod(POST_STATE, "hushReplyPreview", OBJECT)));
    }

    private static void reviewPrompt(Map<String, List<Method>> classes, String variant) {
        boolean hooked = !variant.equals("clean") && !variant.equals("missing");
        String owner = "Lfixture/ReviewLauncher;", prompt = "Lcom/tumblr/rating/RatingPromptActivity;";
        List<Instruction> body = new ArrayList<>();
        if (hooked) body.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(BASE + "ui/ReviewPrompts;", "skip", "Z")),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 3), end()));
        body.add(literal("app_review_prompt_rules_last_shown", 0));
        body.add(new ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, new ImmutableTypeReference(prompt)));
        // A clean branch to its own return must never be redirected into the injected return.
        body.add(new ImmutableInstruction10t(Opcode.GOTO, variant.equals("jump-to-injected-return") ? -5 : 1));
        body.add(end());
        classes.put(owner, List.of(method(owner, "launch", VOID, false, 3, body, CONTEXT)));
        if (hooked) classes.put(BASE + "ui/ReviewPrompts;", List.of(method(BASE + "ui/ReviewPrompts;", "skip", "Z", true, 1,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)))));
    }

    /** A provider hook asked with this (v[self]), its answer in v[answer], returned at once when true. */
    private static List<Instruction> answerGuard(String hook, int self, int answer, boolean wrongReturn) {
        List<Instruction> guard = new ArrayList<>(List.of(invoke(Opcode.INVOKE_STATIC, ref(SDK_STARTUP, hook, "Z", PROVIDER), self),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, answer)));
        // The wrong return hands back a constant false, so what the provider returns no longer comes from the hook.
        if (wrongReturn) guard.addAll(List.of(new ImmutableInstruction21t(Opcode.IF_EQZ, answer, 4),
                new ImmutableInstruction11n(Opcode.CONST_4, answer, 0), new ImmutableInstruction11x(Opcode.RETURN, answer)));
        else guard.addAll(List.of(new ImmutableInstruction21t(Opcode.IF_EQZ, answer, 3), new ImmutableInstruction11x(Opcode.RETURN, answer)));
        return guard;
    }

    /** A context hook asked with the context parameter v[context], which takes its answer back. */
    private static List<Instruction> contextGuard(String hook, int context, boolean inverted, Instruction... exit) {
        int skip = 2;
        for (Instruction i : exit) skip += i.getCodeUnits();
        List<Instruction> guard = new ArrayList<>(List.of(invoke(Opcode.INVOKE_STATIC, ref(SDK_STARTUP, hook, CONTEXT, CONTEXT), context),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, context),
                new ImmutableInstruction21t(inverted ? Opcode.IF_EQZ : Opcode.IF_NEZ, context, skip)));
        guard.addAll(Arrays.asList(exit));
        return guard;
    }

    /**
     * The SDK launch entries the way Tumblr's build has them: Audience Network's static
     * DynamicLoaderFactory initialize (v0 and v1 free, the context in v2) and its static code
     * loader doMakeLoader (v0 and v1 free, the context in v2), which hands out the SDK's own
     * fallback loader when guarded (or null in fallback-null), Vungle's and LiveRamp's
     * providers (v0 free), Google Mobile Ads' attachInfo with no local and its static MobileAds
     * initialize (the context in v2), and the Nimbus initializer's bridge create with no local.
     * Unless clean, Hide ads guards the ad SDKs and Disable analytics LiveRamp, each first thing,
     * by the flags set. Tumblr's static Crashlytics launch setup holds the SDK in v1, the value it
     * turns collection on with in v2, a second flag in v3 and the application in v4; Disable
     * analytics hands its hook that value right before the call (the second flag instead in
     * crash-wrong-value, nothing in crash-missing).
     */
    private static void sdkStartup(Map<String, List<Method>> classes, String variant) {
        boolean clean = variant.equals("clean");
        boolean ads = !clean && Boolean.TRUE.equals(FLAGS.get("hideAds"));
        boolean liveRamp = !clean && Boolean.TRUE.equals(FLAGS.get("disableAnalytics"));
        Map<String, String> hooks = Map.of(VUNGLE, "vungle", LIVERAMP, "liveRamp");
        for (String owner : List.of(VUNGLE, LIVERAMP)) {
            boolean guarded = owner.equals(LIVERAMP) ? liveRamp && !variant.equals("liveramp-missing")
                    : ads && !variant.equals("missing");
            List<Instruction> original = List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 1), new ImmutableInstruction11x(Opcode.RETURN, 0));
            List<Instruction> body = new ArrayList<>();
            if (guarded && owner.equals(VUNGLE) && variant.equals("provider-not-first")) {
                // Asked only after the provider has already set its own answer.
                body.add(original.get(0));
                body.addAll(answerGuard(hooks.get(owner), 1, 0, false));
                body.add(original.get(1));
            } else {
                if (guarded) body.addAll(answerGuard(hooks.get(owner), 1, 0, owner.equals(VUNGLE) && variant.equals("wrong-return")));
                body.addAll(original);
            }
            classes.put(owner, List.of(method(owner, "onCreate", "Z", false, 2, body)));
        }
        String bundle = "Lcom/facebook/ads/internal/settings/MultithreadedBundleWrapper;";
        String listener = "Lcom/facebook/ads/AudienceNetworkAds$InitListener;";
        List<Instruction> loader = List.of(literal("fixture-audience", 0),
                invoke(Opcode.INVOKE_STATIC, ref("Lfixture/AudienceLoader;", "start", VOID, CONTEXT, bundle, listener, "Z"), 2, 3, 4, 5), end());
        List<Instruction> initialize = new ArrayList<>();
        if (ads && variant.equals("not-first")) {
            // Asked only after Audience Network has already started on its way.
            initialize.add(loader.get(0));
            initialize.addAll(contextGuard("audienceNetwork", 2, false, end()));
            initialize.addAll(loader.subList(1, loader.size()));
        } else {
            if (ads) initialize.addAll(contextGuard("audienceNetwork", 2, false, end()));
            initialize.addAll(loader);
        }
        List<Instruction> make = new ArrayList<>();
        // wrong-fallback hands out another of the SDK's static loaders with the same type.
        String handedOut = variant.equals("wrong-fallback") ? "makeOtherLoader" : "makeFallbackLoader";
        if (ads) make.addAll(variant.equals("fallback-null")
                ? contextGuard("audienceNetwork", 2, false, new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2))
                : contextGuard("audienceNetwork", 2, false, invoke(Opcode.INVOKE_STATIC, ref(AUDIENCE_FALLBACK, handedOut, AUDIENCE_LOADER)),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2)));
        make.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref("Lfixture/AudienceLoader;", "load", AUDIENCE_LOADER, CONTEXT, "Z"), 2, 3),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
        classes.put(AUDIENCE, List.of(method(AUDIENCE, "initialize", VOID, true, 6, initialize, CONTEXT, bundle, listener, "Z"),
                method(AUDIENCE, "doMakeLoader", AUDIENCE_LOADER, true, 4, make, CONTEXT, "Z")));
        List<Method> loaders = new ArrayList<>();
        for (String name : List.of("makeFallbackLoader", "makeOtherLoader")) loaders.add(method(AUDIENCE_FALLBACK, name, AUDIENCE_LOADER, true, 1,
                List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
        classes.put(AUDIENCE_FALLBACK, loaders);
        String complete = "Lcom/google/android/gms/ads/initialization/OnInitializationCompleteListener;";
        List<Instruction> start = new ArrayList<>();
        // context-register takes the answer into a free register, so Tumblr's code runs on the context it was handed.
        if (ads && variant.equals("context-register")) start.addAll(List.of(
                invoke(Opcode.INVOKE_STATIC, ref(SDK_STARTUP, "mobileAds", CONTEXT, CONTEXT), 2),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction21t(Opcode.IF_NEZ, 0, 3), end()));
        else if (ads) start.addAll(contextGuard("mobileAds", 2, false, end()));
        start.add(invoke(Opcode.INVOKE_STATIC, ref("Lfixture/MobileAdsStart;", "start", VOID, CONTEXT, complete), 2, 3));
        start.add(end());
        classes.put(MOBILE_ADS_START, List.of(method(MOBILE_ADS_START, "initialize", VOID, true, 4, start, CONTEXT, complete)));
        List<Instruction> attach = new ArrayList<>();
        if (ads) attach.addAll(contextGuard("mobileAds", 1, variant.equals("context-inverted"), end()));
        attach.add(invoke(Opcode.INVOKE_STATIC, ref("Lfixture/MobileAdsInit;", "attach", VOID, CONTEXT, "Landroid/content/pm/ProviderInfo;"), 1, 2));
        attach.add(end());
        classes.put(MOBILE_ADS, List.of(method(MOBILE_ADS, "attachInfo", VOID, false, 3, attach, CONTEXT, "Landroid/content/pm/ProviderInfo;")));
        List<Instruction> create = new ArrayList<>();
        if (ads) create.addAll(contextGuard("nimbus", 1, false, new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)));
        create.addAll(List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(NIMBUS, "b", VOID, CONTEXT), 0, 1), literal("fixture-unit", 0),
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
        classes.put(NIMBUS, List.of(method(NIMBUS, "create", OBJECT, false, 2, create, CONTEXT),
                method(NIMBUS, "b", VOID, false, 2, List.of(end()), CONTEXT)));
        List<Instruction> setup = new ArrayList<>(List.of(invoke(Opcode.INVOKE_STATIC, ref(CRASHLYTICS, "getInstance", CRASHLYTICS)),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1), new ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
                new ImmutableInstruction11n(Opcode.CONST_4, 2, 1)));
        if (liveRamp && !variant.equals("crash-missing")) setup.addAll(List.of(
                invoke(Opcode.INVOKE_STATIC, ref(SDK_STARTUP, "crashReports", "Z", CONTEXT, "Z"), 4, variant.equals("crash-wrong-value") ? 3 : 2),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 2)));
        setup.addAll(List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(CRASHLYTICS, "setCrashlyticsCollectionEnabled", VOID, "Z"), 1, 2),
                literal("Device_Year_Class", 0), invoke(Opcode.INVOKE_VIRTUAL, ref(CRASHLYTICS, "setCustomKey", VOID, STRING, "Z"), 1, 0, 3), end()));
        classes.put(CRASH_SETUP, List.of(method(CRASH_SETUP, "e", VOID, true, 5, setup, APPLICATION)));
        classes.put(CRASHLYTICS, List.of(method(CRASHLYTICS, "getInstance", CRASHLYTICS, true, 1,
                        List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))),
                method(CRASHLYTICS, "setCrashlyticsCollectionEnabled", VOID, false, 2, List.of(end()), "Z"),
                method(CRASHLYTICS, "setCustomKey", VOID, false, 3, List.of(end()), STRING, "Z")));
        if (!ads && !liveRamp) return;
        // Each hook is v0 then its parameter, and answers once the settings are ready.
        List<Method> answers = new ArrayList<>();
        for (String name : List.of("vungle", "liveRamp")) answers.add(method(SDK_STARTUP, name, "Z", true, 2,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)), PROVIDER));
        for (String name : List.of("audienceNetwork", "mobileAds", "nimbus")) answers.add(method(SDK_STARTUP, name, CONTEXT, true, 2,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), CONTEXT));
        answers.add(method(SDK_STARTUP, "crashReports", "Z", true, 3,
                List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 2)), CONTEXT, "Z"));
        classes.put(SDK_STARTUP, answers);
    }

    private static void optionalNudges(Map<String, List<Method>> classes, String kind, String variant) {
        String helper = BASE + "ui/OptionalNudges;", owner = "Lfixture/BlogReminder;", popup = "Lfixture/GiftPopup;";
        boolean hooked = !variant.equals("clean") && !variant.equals("missing");
        if (kind.equals("reminder")) {
            List<Instruction> body = new ArrayList<>();
            if (hooked) body.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(helper, "hideBlogNotificationReminder", "Z")),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 4),
                    new ImmutableInstruction11n(Opcode.CONST_4, 0, variant.equals("wrong-return") ? 1 : 0),
                    new ImmutableInstruction11x(Opcode.RETURN, 0)));
            body.addAll(List.of(literal("blog_notify_enabled", 0), new ImmutableInstruction11n(Opcode.CONST_4, 1, 1),
                    invoke(Opcode.INVOKE_STATIC, ref("Lcom/tumblr/Remember;", "c", "Z", STRING, "Z"), 0, 1),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)));
            classes.put(owner, List.of(method(owner, "enabled", "Z", true, 2, body)));
        } else {
            List<Instruction> body = new ArrayList<>();
            if (hooked) body.addAll(List.of(new ImmutableInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, 4, 1,
                            ref(popup, variant.equals("wrong-key") ? "otherKey" : "key", STRING)),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                    invoke(Opcode.INVOKE_STATIC, ref(helper, "hideGiftMessage", "Z", STRING), variant.equals("wrong-argument") ? 1 : 0),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                    new ImmutableInstruction21t(Opcode.IF_EQZ, 0, variant.equals("wrong-branch") ? 2 : 3), end()));
            body.addAll(List.of(new ImmutableInstruction21c(Opcode.SGET, 0,
                            new ImmutableFieldReference("Lcom/tumblr/R$layout;", "popup_gift_message", "I")),
                    new ImmutableInstruction21c(Opcode.SGET, 0,
                            new ImmutableFieldReference("Lcom/tumblr/R$layout;", "popup_gift_message_right", "I")),
                    new ImmutableInstruction21c(Opcode.SGET, 0,
                            new ImmutableFieldReference("Lcom/tumblr/R$id;", "popup_text_message", "I")),
                    literal("textMessage", 0), invoke(Opcode.INVOKE_VIRTUAL, ref(popup, "key", STRING), 4),
                    new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), end()));
            classes.put(popup, List.of(method(popup, "render", VOID, false, 9, body,
                            "Landroid/app/Activity;", "Landroid/view/View;", "F", "Landroid/view/View$OnClickListener;"),
                    method(popup, "keys", STRING, true, 2, List.of(literal("key_has_seen_summon_crabs_popup", 0),
                            literal("key_has_seen_ad_free_browsing_gift_popup", 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), popup),
                    method(popup, "key", STRING, false, 2, List.of(invoke(Opcode.INVOKE_STATIC, ref(popup, "keys", STRING, popup), 1),
                            new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))),
                    method(popup, "otherKey", STRING, false, 2, List.of(literal("other", 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)))));
        }
        if (!variant.equals("clean")) classes.put(helper, List.of(
                method(helper, "hideBlogNotificationReminder", "Z", true, 1, List.of(readiness(),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0))),
                method(helper, "hideGiftMessage", "Z", true, 2, List.of(readiness(),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)), STRING)));
    }

    private static void postLine(Map<String, List<Method>> classes, String variant) {
        String helper = BASE + "ui/PostLines;", owner = "Lfixture/PostSpacing;", canvas = "Landroid/graphics/Canvas;",
                paint = "Landroid/graphics/Paint;", list = "Landroidx/recyclerview/widget/RecyclerView;";
        String view = "Landroid/view/View;", card = "Lfixture/Card;", timelineable = "Lcom/tumblr/rumblr/model/Timelineable;";
        boolean hooked = !variant.equals("clean") && !variant.equals("missing");
        List<Instruction> draw = new ArrayList<>(List.of(invoke(Opcode.INVOKE_DIRECT, ref(owner, "debug", "Z"), 9),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        if (hooked) draw.addAll(List.of(new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, variant.equals("wrong-register") ? 1 : 0, 1,
                        ref(helper, "paintsGaps", "I", "I")),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0)));
        draw.add(new ImmutableInstruction21t(Opcode.IF_EQZ, 0, hooked ? 17 : 14));
        draw.addAll(List.of(new ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                invoke(Opcode.INVOKE_VIRTUAL, ref("Landroid/view/ViewGroup;", "getChildAt", view, "I"), 11, 2),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)));
        if (hooked) draw.add(new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, variant.equals("wrong-drawn-row") ? 2 : 1, 1,
                ref(helper, "drawingRow", VOID, view)));
        draw.addAll(List.of(invoke(Opcode.INVOKE_VIRTUAL, ref(view, "getTop", "I"), 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 4)));
        draw.add(hooked && !variant.equals("wrong-paint")
                ? new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 3, 6, ref(helper, "paintGap", VOID, canvas, "F", "F", "F", "F", paint))
                : new ImmutableInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, 3, 6, ref(canvas, "drawRect", VOID, "F", "F", "F", "F", paint)));
        draw.add(end());
        // getItemOffsets: the item above the row into v8, the row's own into v10, both to the gap size picker.
        ImmutableMethodReference item = ref("Lfixture/Adapter;", "G0", card, "I"), payload = ref(card, "l", timelineable);
        List<Instruction> offsets = new ArrayList<>();
        if (hooked) offsets.add(new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, variant.equals("wrong-measured-row") ? 7 : 8, 1,
                ref(helper, "offsetsOf", VOID, view)));
        offsets.addAll(List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), invoke(Opcode.INVOKE_VIRTUAL, item, 9, 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 8), new ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                invoke(Opcode.INVOKE_VIRTUAL, item, 9, 0), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 10)));
        if (hooked) offsets.addAll(List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 8, 6),
                invoke(Opcode.INVOKE_VIRTUAL, payload, 8), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                new ImmutableInstruction11n(Opcode.CONST_4, 2, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 10, 6),
                invoke(Opcode.INVOKE_VIRTUAL, payload, 10), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
                variant.equals("swapped-neighbors") ? invoke(Opcode.INVOKE_STATIC, ref(helper, "between", VOID, OBJECT, OBJECT), 2, 0)
                        : invoke(Opcode.INVOKE_STATIC, ref(helper, "between", VOID, OBJECT, OBJECT), 0, 2)));
        offsets.addAll(List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                invoke(Opcode.INVOKE_VIRTUAL, ref("Lfixture/Gap;", "b", "I", card, card), 0, 8, 10),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 1), end()));
        classes.put(owner, List.of(
                method(owner, "debug", "Z", false, 2, List.of(literal("debug_timeline_object_spacing", 0), new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                        new ImmutableInstruction11x(Opcode.RETURN, 0))),
                method(owner, "draw", VOID, false, 13, draw, canvas, list, "Landroidx/recyclerview/widget/RecyclerView$a0;"),
                method(owner, "offsets", VOID, false, 11, offsets, "Landroid/graphics/Rect;", view, list,
                        "Landroidx/recyclerview/widget/RecyclerView$a0;")));
        classes.put(card, List.of(method(card, "l", timelineable, false, 2, List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)))));
        if (!variant.equals("clean")) classes.put(helper, List.of(
                method(helper, "paintsGaps", "I", true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                        new ImmutableInstruction11x(Opcode.RETURN, 0)), "I"),
                method(helper, "paintGap", VOID, true, 7, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()),
                        canvas, "F", "F", "F", "F", paint),
                method(helper, "offsetsOf", VOID, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), view),
                method(helper, "between", VOID, true, 3, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), OBJECT, OBJECT),
                method(helper, "drawingRow", VOID, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), view)));
    }

    private static void fontChoice(Map<String, List<Method>> classes, String variant) {
        String helper = BASE + "ui/AppFont;", owner = "Lfixture/FontResources;", callback = "Lfixture/FontResources$Callback;",
                picker = "Lfixture/FontPicker;", face = "Landroid/graphics/Typeface;", context = "Landroid/content/Context;",
                handler = "Landroid/os/Handler;";
        boolean hooked = !variant.equals("clean") && !variant.equals("missing");
        List<Instruction> load = new ArrayList<>();
        if (hooked) load.addAll(List.of(
                variant.equals("wrong-register") ? invoke(Opcode.INVOKE_STATIC, ref(helper, "replacement", face, context, "I"), 9, 12)
                        : invoke(Opcode.INVOKE_STATIC, ref(helper, "replacement", face, context, "I"), 9, 10),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                new ImmutableInstruction21t(Opcode.IF_EQZ, 0, 8),
                new ImmutableInstruction21t(Opcode.IF_EQZ, 13, 5),
                invoke(Opcode.INVOKE_VIRTUAL, ref(callback, "d", VOID, face, handler), 13, 0, 14),
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
        load.addAll(List.of(literal("Font resource ID #0x", 1), new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
        classes.put(owner, List.of(method(owner, "load", face, true, 17, load,
                context, "I", "Landroid/util/TypedValue;", "I", callback, handler, "Z", "Z")));
        Instruction provide = new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 3, 1, ref(helper, "provided", face, face));
        List<Instruction> pick = new ArrayList<>(List.of(new ImmutableInstruction21t(Opcode.IF_EQZ, 4, hooked ? 14 : 10),
                literal("sans-serif-medium", 3), new ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                invoke(Opcode.INVOKE_STATIC, ref(face, "create", face, STRING, "I"), 3, 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3)));
        if (hooked) pick.addAll(List.of(provide, new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, variant.equals("wrong-return") ? 0 : 3)));
        pick.add(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 3));
        pick.add(new ImmutableInstruction21c(Opcode.SGET_OBJECT, 3, new ImmutableFieldReference(face, "SANS_SERIF", face)));
        if (hooked) pick.addAll(List.of(provide, new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3)));
        pick.add(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 3));
        classes.put(picker, List.of(method(picker, "pick", face, true, 5, pick, context, "Lcom/tumblr/font/a;")));
        String provider = "Lfixture/RowProvider;", view = "Landroid/view/View;", group = "Landroid/view/ViewGroup;";
        ImmutableMethodReference child = ref(group, "getChildAt", view, "I");
        List<Instruction> handover = new ArrayList<>(List.of(literal("Returning pre-inflated View for resId: ", 0),
                invoke(Opcode.INVOKE_VIRTUAL, child, 4, 3), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                invoke(Opcode.INVOKE_VIRTUAL, child, 4, 3), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)));
        if (hooked && !variant.equals("missing-row")) handover.add(new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
                variant.equals("wrong-row") ? 1 : 0, 1, ref(helper, "preinflated", VOID, view)));
        handover.add(new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0));
        classes.put(provider, List.of(method(provider, "handOver", view, false, 5, handover, "I", group)));
        if (!variant.equals("clean")) classes.put(helper, List.of(
                method(helper, "replacement", face, true, 3, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                        new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), context, "I"),
                method(helper, "provided", face, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), face),
                method(helper, "preinflated", VOID, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), end()), view)));
    }

    private static void activityNotifications(Map<String, List<Method>> classes, String variant) {
        boolean hooked = !variant.equals("clean");
        String pagination = "Lcom/tumblr/rumblr/model/PaginationLink;";
        for (String owner : List.of(ACTIVITY_RESPONSE, PUSH_RESPONSE)) {
            List<Instruction> body = new ArrayList<>();
            boolean filtered = hooked && owner.equals(ACTIVITY_RESPONSE) && !variant.equals("missing-hook")
                    || hooked && owner.equals(PUSH_RESPONSE) && variant.equals("push-hook");
            if (filtered) body.addAll(List.of(invoke(Opcode.INVOKE_STATIC, ref(ACTIVITY_FILTER, "filter", LIST, LIST),
                    variant.equals("wrong-list") ? 2 : 1), new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)));
            body.add(invoke(Opcode.INVOKE_DIRECT, ref(OBJECT, "<init>", VOID), 0)); body.add(end());
            classes.put(owner, List.of(method(owner, "<init>", VOID, false, 3, body, LIST, pagination)));
        }
        List<Method> notification = new ArrayList<>(List.of(abstractMethod(ACTIVITY_NOTIFICATION, "getType", ACTIVITY_TYPE),
                abstractMethod(ACTIVITY_NOTIFICATION, "otherType", ACTIVITY_TYPE)));
        classes.put(ACTIVITY_TYPE, List.of());
        if (hooked) {
            classes.put(HUSH_ACTIVITY, List.of(abstractMethod(HUSH_ACTIVITY, "hushNotificationType", STRING)));
            if (!variant.equals("missing-bridge")) notification.add(method(ACTIVITY_NOTIFICATION, "hushNotificationType", STRING, false, 2,
                    List.of(invoke(Opcode.INVOKE_INTERFACE, ref(ACTIVITY_NOTIFICATION, variant.equals("wrong-getter") ? "otherType" : "getType", ACTIVITY_TYPE), 1),
                            new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction21t(Opcode.IF_EQZ, 0,
                                    variant.equals("wrong-null-target") ? 8 : 7),
                            invoke(Opcode.INVOKE_VIRTUAL, ref("Ljava/lang/Enum;", "name", STRING), 0),
                            new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                            new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
            classes.put(ACTIVITY_FILTER, List.of(method(ACTIVITY_FILTER, "filter", LIST, true, 2,
                    List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), LIST)));
        }
        classes.put(ACTIVITY_NOTIFICATION, notification);
        mutualActivity(classes, hooked, variant);
    }

    /** The activity items about one blog, the request for the list, its screen's state, and the filter button above it. */
    private static void mutualActivity(Map<String, List<Method>> classes, boolean hooked, String variant) {
        String asks = "Lfixture/ActivityRequest;", button = "Lfixture/ActivityFilterButton;", state = "Lfixture/ActivityState;";
        String service = "Lcom/tumblr/rumblr/TumblrActivityNotificationsService;";
        String map = "Ljava/util/Map;", composer = "Lfixture/Composer;", face = BASE + "notifications/HushMutualActivity;";
        Instruction object = new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0);
        Set<String> kinds = new LinkedHashSet<>(MUTUAL_ITEMS);
        kinds.addAll(MUTED_ITEMS);
        for (String kind : kinds) {
            String item = "Lcom/tumblr/rumblr/model/activity/" + kind + "ActivityNotification;";
            boolean wrong = variant.equals("mutual-wrong-flag") && kind.equals("Reply"), mutes = MUTED_ITEMS.contains(kind);
            Map<String, ImmutableMethodReference> getters = new LinkedHashMap<>();
            getters.put("followed", ref(item, "followed", "Z"));
            getters.put("mutuals", ref(item, "mutual", "Z"));
            if (mutes) {
                getters.put("muted", ref(item, "muted", "Z"));
                getters.put("target_post_id", ref(item, "target", STRING));
                getters.put("target_post_summary", ref(item, "summary", STRING));
            }
            model(classes, item, getters);
            if (!hooked) continue;
            List<Method> methods = new ArrayList<>(classes.get(item));
            if (MUTUAL_ITEMS.contains(kind) && !(variant.equals("mutual-missing-item") && kind.equals("Reply")))
                methods.add(method(item, "hushFromMutual", "Z", false, 2, List.of(invoke(Opcode.INVOKE_VIRTUAL, getters.get(wrong ? "followed" : "mutuals"), 1),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0))));
            if (mutes && !(variant.equals("muted-missing-item") && kind.equals("LikeRollup"))) {
                String flag = variant.equals("muted-wrong-flag") && kind.equals("Reply") ? "followed" : "muted";
                String post = variant.equals("muted-wrong-post") && kind.equals("Reply") ? "target_post_summary" : "target_post_id";
                methods.add(method(item, "hushPostMuted", "Z", false, 2, List.of(invoke(Opcode.INVOKE_VIRTUAL, getters.get(flag), 1),
                        new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), new ImmutableInstruction11x(Opcode.RETURN, 0))));
                methods.add(method(item, "hushTargetPost", STRING, false, 2, List.of(invoke(Opcode.INVOKE_VIRTUAL, getters.get(post), 1),
                        object, new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))));
            }
            classes.put(item, methods);
        }
        List<Instruction> sends = new ArrayList<>(List.of(member(Opcode.IGET_OBJECT, 0, 3, asks, "service", service),
                member(Opcode.IGET_OBJECT, 1, 3, asks, "blog", STRING), member(Opcode.IGET_OBJECT, 2, 3, asks, "options", map),
                invoke(Opcode.INVOKE_INTERFACE, ref(service, "activityNotifications", OBJECT, STRING, map, OBJECT), 0, 1, 2, 3), object,
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)));
        if (hooked && !variant.equals("mutual-missing-request")) sends.addAll(variant.equals("mutual-late-request") ? 5 : 3, List.of(
                invoke(Opcode.INVOKE_STATIC, ref(ACTIVITY_FILTER, "request", map, map), 2),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, variant.equals("mutual-lost-request") ? 1 : 2)));
        // A later page follows the link the server sent, through the same service without any options.
        classes.put(asks, List.of(method(asks, "invokeSuspend", OBJECT, false, 5, sends, OBJECT),
                method(asks, "later", OBJECT, false, 4, List.of(member(Opcode.IGET_OBJECT, 0, 2, asks, "service", service),
                        invoke(Opcode.INVOKE_INTERFACE, ref(service, "activityNotifications", OBJECT, STRING, OBJECT), 0, 3, 2), object,
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), STRING)));
        // The state: v1 is itself, v2 its list, v3 a loading flag, v4 the link to the next page.
        List<Instruction> made = new ArrayList<>(List.of(invoke(Opcode.INVOKE_DIRECT, ref(OBJECT, "<init>", VOID), 1),
                member(Opcode.IPUT_OBJECT, 4, 1, state, "next", STRING), invoke(Opcode.INVOKE_INTERFACE, ref(LIST, "isEmpty", "Z"), 2),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), member(Opcode.IPUT_BOOLEAN, 0, 1, state, "empty", "Z"),
                new ImmutableInstruction21t(Opcode.IF_EQZ, 4, 8), invoke(Opcode.INVOKE_INTERFACE, ref("Ljava/lang/CharSequence;", "length", "I"), 4),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0), member(Opcode.IPUT, 0, 1, state, "more", "I"), end()));
        List<Instruction> link = List.of(invoke(Opcode.INVOKE_STATIC, ref(ACTIVITY_FILTER, "nextPage", STRING, STRING), 4),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 4));
        if (hooked && !variant.equals("paging-missing-link")) made.addAll(variant.equals("paging-late-link") ? 5 : 4, link);
        if (hooked && !variant.equals("paging-missing-empty")) made.addAll(4, List.of(
                invoke(Opcode.INVOKE_STATIC, ref(ACTIVITY_FILTER, "showsEmpty", "Z", "Z", STRING), 0, 4),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT, variant.equals("paging-lost-empty") ? 3 : 0)));
        classes.put(state, List.of(method(state, "<init>", VOID, false, 5, made, LIST, "Z", STRING),
                method(state, "toString", STRING, false, 2, List.of(literal("ActivityNotificationsState(selectedBlog=", 0),
                        new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)))));
        List<Instruction> draws = new ArrayList<>(List.of(
                literal("com.tumblr.activity.view.compose.components.ActivityNotificationFilter (ActivityNotificationFilter.kt:40)", 0),
                invoke(Opcode.INVOKE_STATIC, ref("Lfixture/StringResources;", "text", STRING, "I", composer, "I"), 1, 2, 3), object,
                invoke(Opcode.INVOKE_STATIC, ref("Lfixture/Texts;", "draw", VOID, STRING), 0), end()));
        if (hooked && !variant.equals("mutual-missing-label")) draws.addAll(3, List.of(
                invoke(Opcode.INVOKE_STATIC, ref(ACTIVITY_FILTER, "label", STRING, STRING), 0),
                new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, variant.equals("mutual-lost-label") ? 1 : 0)));
        classes.put(button, List.of(method(button, "c", VOID, true, 4, draws, "I", composer, "I")));
        if (!hooked) return;
        classes.put(face, List.of(abstractMethod(face, "hushFromMutual", "Z")));
        String mutedFace = BASE + "notifications/HushMutedActivity;";
        classes.put(mutedFace, List.of(abstractMethod(mutedFace, "hushPostMuted", "Z"), abstractMethod(mutedFace, "hushTargetPost", STRING)));
        List<Method> filter = new ArrayList<>(classes.get(ACTIVITY_FILTER));
        filter.add(method(ACTIVITY_FILTER, "request", map, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), map));
        filter.add(method(ACTIVITY_FILTER, "showsEmpty", "Z", true, 3, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                new ImmutableInstruction11x(Opcode.RETURN, 1)), "Z", STRING));
        filter.add(method(ACTIVITY_FILTER, "nextPage", STRING, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), STRING));
        filter.add(method(ACTIVITY_FILTER, "label", STRING, true, 2, List.of(readiness(), new ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                new ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1)), STRING));
        classes.put(ACTIVITY_FILTER, filter);
    }

    public static void main(String[] args) throws Exception {
        File root = new File(args[0]);
        Files.createDirectories(root.toPath());
        initialize(new File(args[1]).toPath());
        Map<String, List<Method>> clean = hosts(false);
        advertisingId(clean, "clean");
        firebase(clean, "clean");
        timeline(clean, false);
        featureSwitch(clean, false);
        paidPostBridge(clean, "clean");
        postBridge(clean, "clean");
        reviewPrompt(clean, "clean");
        optionalNudges(clean, "reminder", "clean");
        optionalNudges(clean, "gift", "clean");
        postLine(clean, "clean");
        fontChoice(clean, "clean");
        activityNotifications(clean, "clean");
        carousel(clean, "clean");
        followButton(clean, "clean");
        tagBlogLinks(clean, "clean");
        tagPress(clean, "clean");
        seenPostRows(clean, "clean");
        footerButtons(clean, "", "clean");
        unreadDots(clean, "clean");
        dashboardTabRow(clean, "clean");
        growingTabs(clean, "clean");
        postText(clean, "clean");
        tagScreen(clean, "clean");
        blazeButtons(clean, "clean");
        timestamps(clean, "clean");
        imageDescriptions(clean, "clean");
        photoMenu(clean, "clean");
        write(root, "feature-clean", clean, false);
        reset();
        Map<String, List<Method>> settings = new LinkedHashMap<>(clean); settings.putAll(hosts(true));
        write(root, "feature-unselected", settings, true);
        write(root, "feature-internal-dependencies", new LinkedHashMap<>(settings), true);
        Files.write(new File(root, "feature-internal-dependencies.selected").toPath(),
                List.of("HushTumblr settings", "BytecodePatch", "ResourcePatch"), StandardCharsets.UTF_8);
        write(root, "feature-unknown-public", new LinkedHashMap<>(settings), true);
        Files.write(new File(root, "feature-unknown-public.selected").toPath(),
                List.of("HushTumblr settings", "Hide imaginary posts"), StandardCharsets.UTF_8);
        write(root, "feature-no-status", new LinkedHashMap<>(settings), true);
        write(root, "feature-nonboolean-status", new LinkedHashMap<>(settings), true);
        reset();
        write(root, "feature-status-copy", new LinkedHashMap<>(Map.of(STATUS, settings.get(STATUS))), false);
        for (String family : FAMILIES.keySet()) {
            reset(); enable(family);
            // With no bytecode of its own, a manifest-only family installed and selected is complete,
            // and the same flag installed without the patch selected is the failure to catch.
            boolean manifestOnly = capabilities(family).isEmpty();
            // The case is a capability claimed with its hook missing. A family whose every
            // capability no fixture dex carries (ABSENT) would claim none and be a safe state, so it
            // claims them all here.
            if (!manifestOnly && ABSENT.containsAll(capabilities(family))) {
                for (String cap : capabilities(family)) FLAGS.put(cap, true);
            }
            write(root, (manifestOnly ? "feature-installed-only-" : "feature-installed-missing-") + family,
                    new LinkedHashMap<>(settings), true, family);
            if (manifestOnly) write(root, "feature-installed-unselected-" + family, new LinkedHashMap<>(settings), true);
            reset();
            write(root, "feature-selected-missing-" + family, new LinkedHashMap<>(settings), true, family);
        }
        for (String variant : List.of("good", "missing", "duplicate", "misrouted", "wrong-register", "changed-original",
                "false-capability", "unselected-call", "missing-callee", "unreachable-control")) {
            reset();
            boolean unselected = variant.equals("unselected-call");
            if (!unselected) enable("hideAdvertisingId");
            if (variant.equals("false-capability")) FLAGS.put("advertisingId", false);
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            advertisingId(classes, variant);
            write(root, "feature-answers-" + variant, classes, true, unselected ? new String[]{} : new String[]{"hideAdvertisingId"});
        }
        for (String variant : List.of("good", "missing", "early", "wrong-value", "false-capability")) {
            reset(); enable("fixPushNotifications");
            if (variant.equals("false-capability")) FLAGS.put("firebaseCertificate", false);
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            firebase(classes, variant);
            write(root, "feature-firebase-" + variant, classes, true, "fixPushNotifications");
        }
        for (String variant : SHORTCUTS) {
            reset();
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            shortcuts(classes, true, variant);
            write(root, "feature-shortcuts-unreachable-" + variant, classes, true);
        }
        reset();
        Map<String, List<Method>> branchingShortcut = new LinkedHashMap<>(settings);
        shortcuts(branchingShortcut, true, "branch-good");
        write(root, "feature-shortcuts-branch-good", branchingShortcut, true);
        for (String variant : List.of("good", "missing", "wrong-header", "wrong-icon", "wrong-null-target", "wrong-null-value", "false-capability")) {
            reset(); enable("hideAds");
            if (variant.equals("false-capability")) FLAGS.put("paidPostHeader", false);
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            timeline(classes, true);
            featureSwitch(classes, true);
            // Remove the clean model before writing its patched declarations, never duplicate getters.
            classes.remove(POST);
            paidPostBridge(classes, variant);
            write(root, "feature-paid-post-" + variant, classes, true, "hideAds");
        }
        for (String variant : List.of("good", "missing", "wrong-getter", "missing-trail")) {
            reset(); enable("hideReblogs");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            timeline(classes, true); postBridge(classes, variant);
            write(root, "feature-post-bridge-" + variant, classes, true, "hideReblogs");
        }
        for (String variant : List.of("good", "missing", "wrong-value")) {
            reset(); enable("disableAnalytics");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            featureSwitch(classes, variant);
            write(root, "feature-switch-" + variant, classes, true, "disableAnalytics");
        }
        for (String variant : List.of("good", "missing", "jump-to-injected-return")) {
            reset(); enable("skipReviewPrompts");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            reviewPrompt(classes, variant);
            write(root, "feature-review-" + variant, classes, true, "skipReviewPrompts");
        }
        // The SDK launch entries have a clean APK of their own, so every other Hide ads and Disable
        // analytics fixture stays one whose build has none of those SDKs.
        Map<String, List<Method>> sdkClean = new LinkedHashMap<>(clean);
        sdkStartup(sdkClean, "clean");
        write(root, "sdk-startup-clean", sdkClean, false);
        for (String variant : List.of("good", "ads-only", "missing", "wrong-return", "not-first", "provider-not-first",
                "context-inverted", "context-register", "fallback-null", "wrong-fallback", "false-capability", "liveramp-missing")) {
            reset(); enable("hideAds");
            FLAGS.put("adSdkStartup", !variant.equals("false-capability"));
            boolean analytics = !variant.equals("ads-only");
            if (analytics) {
                enable("disableAnalytics");
                FLAGS.put("liveRampStartup", true);
                FLAGS.put("crashReports", true);
            }
            Map<String, List<Method>> classes = new LinkedHashMap<>(sdkClean);
            classes.putAll(hosts(true));
            timeline(classes, true);
            featureSwitch(classes, true);
            classes.remove(POST);
            paidPostBridge(classes, "good");
            sdkStartup(classes, variant);
            write(root, "feature-sdk-startup-" + variant, classes, true,
                    analytics ? new String[]{"hideAds", "disableAnalytics"} : new String[]{"hideAds"});
        }
        for (String variant : List.of("good", "missing", "wrong-return")) {
            reset(); enable("hideBlogNotificationReminders");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            optionalNudges(classes, "reminder", variant);
            write(root, "feature-blog-reminder-" + variant, classes, true, "hideBlogNotificationReminders");
        }
        for (String variant : List.of("good", "missing", "wrong-key", "wrong-argument", "wrong-branch")) {
            reset(); enable("hideGiftMessagePopups");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            optionalNudges(classes, "gift", variant);
            write(root, "feature-gift-popup-" + variant, classes, true, "hideGiftMessagePopups");
        }
        for (String variant : List.of("good", "missing", "wrong-register", "wrong-paint", "wrong-drawn-row", "wrong-measured-row", "swapped-neighbors")) {
            reset(); enable("lineBetweenPosts");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            postLine(classes, variant);
            write(root, "feature-post-line-" + variant, classes, true, "lineBetweenPosts");
        }
        for (String variant : List.of("good", "missing", "wrong-register", "wrong-return", "missing-row", "wrong-row")) {
            reset(); enable("appFont");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            fontChoice(classes, variant);
            write(root, "feature-font-choice-" + variant, classes, true, "appFont");
        }
        if (FAMILIES.containsKey("filterActivityNotifications")) for (String variant : List.of("good", "missing-hook", "wrong-list", "push-hook",
                "missing-bridge", "wrong-getter", "wrong-null-target", "mutual-missing-item", "mutual-wrong-flag", "mutual-missing-request",
                "mutual-late-request", "mutual-lost-request", "mutual-missing-label", "mutual-lost-label",
                "muted-missing-item", "muted-wrong-flag", "muted-wrong-post",
                "paging-missing-empty", "paging-lost-empty", "paging-missing-link", "paging-late-link")) {
            reset(); enable("filterActivityNotifications");
            Map<String, List<Method>> classes = new LinkedHashMap<>(settings);
            activityNotifications(classes, variant);
            write(root, "feature-activity-" + variant, classes, true, "filterActivityNotifications");
        }
        smallSelectors(root, settings, sdkClean);
    }
}
