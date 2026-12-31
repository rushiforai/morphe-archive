import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22b;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22s;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction23x;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.DexFile;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.MultiDexContainer;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.value.EncodedValue;
import com.android.tools.smali.dexlib2.util.EncodedValueUtils;
import com.reandroid.arsc.chunk.PackageBlock;
import com.reandroid.arsc.chunk.TableBlock;
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock;
import com.reandroid.arsc.container.SpecTypePair;
import com.reandroid.arsc.model.ResourceEntry;
import com.reandroid.arsc.chunk.xml.ResXmlAttribute;
import com.reandroid.arsc.chunk.xml.ResXmlElement;
import com.reandroid.arsc.value.DataType;
import com.reandroid.json.JSONArray;
import com.reandroid.json.JSONObject;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.ZipFile;

/** Compiled evidence for selections whose valid output need not contain runtime hooks. */
public final class SelectionCheck {
    private static final String OWN = "Lapp/hushtelegram/extension/";
    private static final String STATUS = OWN + "telegram/settings/SettingsStatus;";
    static final String BUILD_VARS = "Lorg/telegram/messenger/BuildVars;";
    private static final String API = BUILD_VARS + "-><clinit>()V";
    private static final String CONNECTIONS = "Lorg/telegram/tgnet/ConnectionsManager;";
    private static final String ANDROID = "{http://schemas.android.com/apk/res/android}";
    private static final String ALIAS = "app.hushtelegram.extension.telegram.settings.OpenSettings";
    private static final String PUSH_RECEIVER = "app.hushtelegram.extension.telegram.misc.UnifiedPushReceiver";
    private static final String PUSH_RAISE = "app.hushtelegram.extension.telegram.misc.UnifiedPushRaise";
    private static final String PUSH_SIGN_UP = "Lorg/telegram/messenger/PushListenerController;->sendRegistrationToServer(ILjava/lang/String;)V";
    private static final String ATTACH_NAME = "Lorg/telegram/messenger/FileLoader;->getAttachFileName(Lorg/telegram/tgnet/TLObject;)Ljava/lang/String;";
    private static final String REMOVE_FILTER = "Lorg/telegram/messenger/MessagesController;->removeFilter(Lorg/telegram/messenger/MessagesController$DialogFilter;)V";
    private static final String DELETE_REQUEST = "Lorg/telegram/tgnet/tl/TL_account$deleteAccount;";
    private static final String SEND_REQUEST = CONNECTIONS + "->sendRequest(Lorg/telegram/tgnet/TLObject;Lorg/telegram/tgnet/RequestDelegate;I)I";

    static final class Expected {
        boolean settings, links, api, maps, icon, push;
        int apiId;
        String apiHash, mapsKey;
        Map<String, Boolean> flags;

        /**
         * The desktop CLI's ARSCLib JSONObject has no optBoolean, getJSONObject or keySet since
         * desktop 2.2.0, so the expectation is read with the kotlinx JSON the CLI also carries.
         */
        Expected(File file) throws java.io.IOException {
            this(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        }

        Expected(String json) {
            JsonObject input = JsonElementKt.getJsonObject(Json.Default.parseToJsonElement(json));
            settings = flag(input, "settings");
            links = flag(input, "links");
            api = flag(input, "api");
            maps = flag(input, "maps");
            icon = Boolean.TRUE.equals(optional(input, "icon", JsonElementKt::getBooleanOrNull));
            push = Boolean.TRUE.equals(optional(input, "push", JsonElementKt::getBooleanOrNull));
            Integer id = optional(input, "apiId", JsonElementKt::getIntOrNull);
            apiId = id == null ? 0 : id;
            String hash = optional(input, "apiHash", JsonElementKt::getContentOrNull);
            apiHash = hash == null ? "" : hash;
            String key = optional(input, "mapsKey", JsonElementKt::getContentOrNull);
            mapsKey = key == null ? "" : key;
            flags = new TreeMap<>();
            JsonObject values = JsonElementKt.getJsonObject(require(input.get("flags"), "flags"));
            for (String name : values.keySet()) flags.put(name, flag(values, name));
        }

        private static boolean flag(JsonObject input, String name) {
            return JsonElementKt.getBoolean(JsonElementKt.getJsonPrimitive(require(input.get(name), name)));
        }

        private static <T> T optional(JsonObject input, String name, java.util.function.Function<JsonPrimitive, T> read) {
            JsonElement value = input.get(name);
            return value instanceof JsonPrimitive primitive ? read.apply(primitive) : null;
        }

        private static JsonElement require(JsonElement value, String name) {
            if (value == null) throw new IllegalArgumentException("the expectation has no " + name);
            return value;
        }
    }

    static final class Evidence {
        boolean passed = true;
        int changedMethods, addedMethods, structuralFindings, apiLiteralChanges, nativeVersionChanges, mapsValueChanges;
        boolean settings;
        Map<String, Boolean> flags = new TreeMap<>();

        JSONObject json() {
            return new JSONObject().put("passed", passed).put("settings", settings)
                    .put("changedMethods", changedMethods).put("addedMethods", addedMethods)
                    .put("structuralFindings", structuralFindings).put("apiLiteralChanges", apiLiteralChanges)
                    .put("nativeVersionChanges", nativeVersionChanges)
                    .put("mapsValueChanges", mapsValueChanges).put("flags", new JSONObject(flags));
        }
    }

    private static void require(boolean condition) {
        if (!condition) throw new IllegalStateException("SELECTION_CHECK_FAILED");
    }

    private static String signature(Method method) {
        return method.getDefiningClass() + "->" + method.getName() + "("
                + String.join("", method.getParameterTypes()) + ")" + method.getReturnType();
    }

    /**
     * Telegram 13.2 ships org.telegram.messenger's top-level classes under R8's names (BuildVars is
     * r2 on telegram.org's 13.2.0). The patches translate through one table a build, at
     * patches/src/main/resources/hushtelegram/names/versionCode.txt, and the checker reads the same
     * table off its classpath, so a host member named here in source names is looked for under the
     * build's name. A build without a table keeps the source names.
     */
    static final class Names {
        static final Names SOURCE = new Names();
        private final Map<String, String> classes = new HashMap<>(), supers = new HashMap<>();
        /** `Lsource;->name(sourceDesc)` to `Lbuild;->name(buildDesc)`. */
        private final Map<String, String> methods = new HashMap<>();
        /** `Lsource;->name` to `Lbuild;->name:buildType`. */
        private final Map<String, String> fields = new HashMap<>();

        static Names of(File apk) throws Exception {
            String code = manifest(apk).attributes.get(ANDROID + "versionCode");
            require(code != null && code.matches("INT:\\d+"));
            var stream = SelectionCheck.class.getResourceAsStream("/hushtelegram/names/" + code.substring(4) + ".txt");
            if (stream == null) return SOURCE;
            Names names = new Names();
            try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(stream, StandardCharsets.UTF_8))) {
                for (String line; (line = reader.readLine()) != null; ) {
                    String[] p = line.split(" ");
                    switch (p[0]) {
                        case "c" -> {
                            names.classes.put(p[1], p[2]);
                            names.supers.put(p[1], p[3]);
                        }
                        case "m" -> names.methods.put(p[1] + "->" + p[2] + p[3], p[4] + "->" + p[5] + p[6]);
                        case "f" -> names.fields.put(p[1] + "->" + p[2], p[4] + "->" + p[5] + ":" + p[6]);
                        default -> { }
                    }
                }
            }
            require(!names.classes.isEmpty());
            return names;
        }

        /** The build's name for a source type, arrays included. */
        String type(String type) {
            int dims = 0;
            while (dims < type.length() && type.charAt(dims) == '[') dims++;
            String mapped = classes.get(type.substring(dims));
            return mapped == null ? type : type.substring(0, dims) + mapped;
        }

        String descriptor(String descriptor) {
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < descriptor.length(); i++) {
                char c = descriptor.charAt(i);
                if (c != 'L') {
                    out.append(c);
                    continue;
                }
                int end = descriptor.indexOf(';', i);
                require(end > i);
                out.append(type(descriptor.substring(i, end + 1)));
                i = end;
            }
            return out.toString();
        }

        /** A method `Lowner;->name(params)return` in source names, as this build names it, inherited ones included. */
        String method(String reference) {
            int arrow = reference.indexOf("->"), paren = reference.indexOf('(');
            require(arrow > 0 && paren > arrow);
            String owner = reference.substring(0, arrow), name = reference.substring(arrow + 2, paren);
            String descriptor = reference.substring(paren);
            String c = owner;
            for (int depth = 0; c != null && depth < 32; depth++, c = supers.get(c)) {
                String found = methods.get(c + "->" + name + descriptor);
                if (found != null) return c.equals(owner) ? found : type(owner) + found.substring(found.indexOf("->"));
            }
            return type(owner) + "->" + name + descriptor(descriptor);
        }

        /** A field `Lowner;->name:Type` in source names, as this build names it. */
        String field(String owner, String name, String fieldType) {
            String found = fields.get(owner + "->" + name);
            return found != null ? found : type(owner) + "->" + name + ":" + type(fieldType);
        }
    }

    /** One APK decoded once: its dex entry names, method prints, classes and the names of its build. */
    static final class Side {
        static int decodes;
        final File apk;
        final TreeSet<String> dexEntries;
        final Map<String, String> bodies;
        final Map<String, ClassDef> classes;
        final Names names;

        Side(File apk) throws Exception {
            this.apk = apk;
            dexEntries = dexEntries(apk);
            names = Names.of(apk);
            var dex = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
            bodies = DexDiff.fingerprintAll(dex);
            classes = classes(dex);
            decodes++;
        }
    }

    static Map<String, ClassDef> classes(MultiDexContainer<? extends DexFile> dex) throws Exception {
        Map<String, ClassDef> result = new HashMap<>();
        for (String entry : dex.getDexEntryNames()) {
            for (ClassDef type : dex.getEntry(entry).getDexFile().getClasses()) {
                require(result.put(type.getType(), type) == null);
            }
        }
        return result;
    }

    /**
     * A field's initial value, with an explicit default (0, false, null) read as none. The DEX
     * writer drops trailing defaults when a patch rewrites the class, and the field starts at its
     * type's default either way.
     */
    static EncodedValue initialValue(Field field) {
        EncodedValue value = field.getInitialValue();
        return value == null || EncodedValueUtils.isDefaultValue(value) ? null : value;
    }

    static void declarations(ClassDef original, ClassDef replacement, boolean allowAddedMethods) {
        require(original.getAccessFlags() == replacement.getAccessFlags()
                && java.util.Objects.equals(original.getSuperclass(), replacement.getSuperclass())
                && original.getInterfaces().equals(replacement.getInterfaces())
                && original.getAnnotations().equals(replacement.getAnnotations()));
        Map<String, Field> fields = new HashMap<>();
        for (Field field : replacement.getFields()) {
            require(fields.put(field.getName() + ":" + field.getType(), field) == null);
        }
        for (Field field : original.getFields()) {
            Field next = fields.remove(field.getName() + ":" + field.getType());
            require(next != null && field.getAccessFlags() == next.getAccessFlags()
                    && java.util.Objects.equals(initialValue(field), initialValue(next))
                    && field.getAnnotations().equals(next.getAnnotations())
                    && field.getHiddenApiRestrictions().equals(next.getHiddenApiRestrictions()));
        }
        require(fields.isEmpty());
        Map<String, Method> methods = new HashMap<>();
        for (Method method : replacement.getMethods()) {
            require(methods.put(signature(method), method) == null);
        }
        for (Method method : original.getMethods()) {
            Method next = methods.remove(signature(method));
            require(next != null && method.getAccessFlags() == next.getAccessFlags()
                    && method.getAnnotations().equals(next.getAnnotations())
                    && method.getHiddenApiRestrictions().equals(next.getHiddenApiRestrictions()));
            for (int i = 0; i < method.getParameters().size(); i++) {
                require(method.getParameters().get(i).getAnnotations().equals(next.getParameters().get(i).getAnnotations()));
            }
        }
        require(allowAddedMethods || methods.isEmpty());
    }

    private static Method method(Map<String, ClassDef> types, String wanted) {
        Method result = null;
        for (var type : types.values()) {
            for (Method candidate : type.getMethods()) {
                if (!signature(candidate).equals(wanted)) continue;
                require(result == null);
                result = candidate;
            }
        }
        require(result != null && result.getImplementation() != null);
        return result;
    }

    private static List<Instruction> instructions(Method method) {
        List<Instruction> result = new ArrayList<>();
        method.getImplementation().getInstructions().forEach(result::add);
        return result;
    }

    private static List<String> tryRanges(MethodImplementation implementation) {
        List<String> ranges = new ArrayList<>();
        for (var block : implementation.getTryBlocks()) {
            List<String> handlers = new ArrayList<>();
            for (var handler : block.getExceptionHandlers()) handlers.add(handler.getExceptionType() + ":" + handler.getHandlerCodeAddress());
            ranges.add(block.getStartCodeAddress() + ":" + block.getCodeUnitCount() + ":" + handlers);
        }
        return ranges;
    }

    private static boolean flag(Method method) {
        require(AccessFlags.PUBLIC.isSet(method.getAccessFlags())
                && AccessFlags.STATIC.isSet(method.getAccessFlags())
                && method.getParameterTypes().isEmpty() && method.getReturnType().equals("Z"));
        List<Instruction> code = instructions(method);
        require(code.size() >= 2 && code.get(0).getOpcode() == Opcode.CONST_4
                && code.get(1).getOpcode() == Opcode.RETURN
                && ((OneRegisterInstruction) code.get(0)).getRegisterA()
                == ((OneRegisterInstruction) code.get(1)).getRegisterA());
        int value = ((NarrowLiteralInstruction) code.get(0)).getNarrowLiteral();
        require(value == 0 || value == 1);
        return value == 1;
    }

    private static void hook(Map<String, Integer> calls, Map<String, Boolean> flags,
                             String status, String owner, String... methods) {
        boolean installed = Boolean.TRUE.equals(flags.get(status));
        for (String method : methods) {
            // "a|b": either hook counts, for a hook whose name depends on the build.
            int count = 0;
            for (String name : method.split("[|]")) count += calls.getOrDefault(OWN + "telegram/" + owner + ";->" + name, 0);
            require(installed ? count > 0 : count == 0);
        }
    }

    private static void compiledHooks(Map<String, ClassDef> types, Map<String, Boolean> flags, Names names) {
        Map<String, Integer> calls = new HashMap<>();
        for (ClassDef type : types.values()) {
            if (type.getType().startsWith(OWN)) continue;
            for (Method method : type.getMethods()) {
                if (method.getImplementation() == null) continue;
                for (Instruction instruction : method.getImplementation().getInstructions()) {
                    if (instruction instanceof ReferenceInstruction reference
                            && reference.getReference() instanceof MethodReference target
                            && target.getDefiningClass().startsWith(OWN)) {
                        calls.merge(target.getDefiningClass() + "->" + target.getName(), 1, Integer::sum);
                    }
                }
            }
        }
        for (String entry : List.of("onApplicationCreate", "onActivityCreate", "onNewIntent")) {
            require(calls.getOrDefault(OWN + "telegram/settings/SettingsEntry;->" + entry, 0) > 0);
        }
        hook(calls, flags, "channelAds", "ads/Ads", "skipSponsoredMessages");
        hook(calls, flags, "videoAds", "ads/Ads", "skipVideoAds");
        hook(calls, flags, "searchAds", "ads/Ads", "skipSearchAds");
        hook(calls, flags, "storyRequests", "misc/Stories", "skipStoryRequests");
        hook(calls, flags, "storyBar", "misc/Stories", "hideStoryBar");
        hook(calls, flags, "storyRowMembers", "misc/Stories", "rowChat");
        hook(calls, flags, "storyCamera", "misc/Stories", "showStoryCamera");
        hook(calls, flags, "storyAvatars", "misc/Stories", "hideAvatarStories");
        hook(calls, flags, "storyTouches", "misc/Stories", "hideAvatarStoryTouches");
        hook(calls, flags, "channelRecommendations", "misc/Recommendations", "skipRecommendations");
        hook(calls, flags, "cachedRecommendations", "misc/Recommendations", "skipCachedRecommendations");
        hook(calls, flags, "keyboardFeatured", "misc/Recommendations", "keyboardFeatured");
        hook(calls, flags, "readMetrics", "misc/Analytics", "skipReadMetrics");
        int promo = calls.getOrDefault(OWN + "telegram/misc/Analytics;->skipPremiumAppLog", 0);
        int promoFlags = 0;
        for (String status : List.of("premiumPromoShow", "premiumPromoTap", "premiumPromoAccept", "premiumPromoFail")) {
            if (Boolean.TRUE.equals(flags.get(status))) promoFlags++;
        }
        require(promo == promoFlags);
        hook(calls, flags, "dualCameraReport", "misc/Analytics", "skipDeviceAppLog");
        hook(calls, flags, "ghostMode", "misc/GhostMode", "drop");
        hook(calls, flags, "receiveOnly", "misc/AccountGuard", "drop");
        hook(calls, flags, "powerOff", "misc/AccountGuard", "drop");
        hook(calls, flags, "instantLock", "misc/InstantLock", "autoLockIn");
        hook(calls, flags, "quietSignUp", "misc/QuietSignUp", "noJoinedNotifications");
        hook(calls, flags, "duressWipe", "misc/DuressWipe", "enter", "afterCheck");
        hook(calls, flags, "sentPhotoDetails", "misc/SentPhotos", "clean");
        hook(calls, flags, "decoyAccounts", "misc/DecoyAccounts", "activated", "listed", "held", "rings");
        hook(calls, flags, "proxyOrder", "misc/ProxyOrder", "sort");
        hook(calls, flags, "proxyCheckAll", "misc/ProxyCheck", "resumed");
        hook(calls, flags, "ipFirst", "misc/IpFirst", "strategy");
        hook(calls, flags, "callDebugUpload", "misc/CallDebug", "skipCallDebugUpload");
        hook(calls, flags, "callLogFileUpload", "misc/CallDebug", "skipCallLogFileUpload");
        hook(calls, flags, "callLogUpload", "misc/CallDebug", "skipCallLogUpload");
        hook(calls, flags, "callRecording", "misc/CallRecorder", "modernRecorded", "modernPlayed", "legacyRecorded", "legacyPlayed");
        hook(calls, flags, "callRecordButton", "misc/CallRecordButton", "attach");
        hook(calls, flags, "chatDraftPreviews", "misc/DraftPreviews", "skipChatPreview");
        hook(calls, flags, "shareDraftPreviews", "misc/DraftPreviews", "skipSharePreview");
        hook(calls, flags, "pollLinkPreviews", "misc/DraftPreviews", "skipPollPreview");
        hook(calls, flags, "storyLinkPreviews", "misc/DraftPreviews", "skipStoryLinkPreview");
        hook(calls, flags, "botSharePreviews", "misc/DraftPreviews", "skipBotSharePreview");
        hook(calls, flags, "localDrafts", "misc/LocalDrafts", "keepOnPhone");
        hook(calls, flags, "localSearch", "misc/LocalSearch", "keep", "sent", "emptyText", "phones");
        hook(calls, flags, "linkPreviewRules", "misc/LinkPreviewRules", "send");
        hook(calls, flags, "advancedSearch", "misc/AdvancedSearch", "takes", "inChat");
        hook(calls, flags, "skipAutologin", "misc/LinkRouting", "addAutologinToken");
        hook(calls, flags, "commerceSettingsRows", "misc/Commerce", "addSettingsRow", "showWalletRow");
        hook(calls, flags, "commerceProfileGifts", "misc/Commerce", "addProfileTab", "showGiftsTab");
        hook(calls, flags, "commerceChannelGift", "misc/Commerce", "showChannelGiftButton");
        hook(calls, flags, "commerceAttachWallet", "misc/Commerce", "showAttachWallet");
        hook(calls, flags, "commerceMenuWallet", "misc/Commerce", "showMenuWallet");
        hook(calls, flags, "commerceProfileSendGram", "misc/Commerce", "showProfileSendGram");
        hook(calls, flags, "commerceProfileGiftMenu", "misc/Commerce", "profileGiftMenuBlocked");
        hook(calls, flags, "commerceAddressSendGram", "misc/Commerce", "showAddressSendGram");
        hook(calls, flags, "commerceTransferSendGram", "misc/Commerce", "showTransferSendGram");
        hook(calls, flags, "commercePremiumEffects", "misc/Commerce", "skipPremiumEffect");
        hook(calls, flags, "commercePremiumEmojiPacks", "misc/Commerce", "dropLockedEmojiPacks");
        hook(calls, flags, "commerceEmojiStatus", "misc/EmojiStatus", "hide");
        // AnimatedEmojiDrawable's play count asks once, right after it reads the cache type.
        require(calls.getOrDefault(OWN + "telegram/misc/EmojiStatus;->statusRepeatType", 0)
                == (Boolean.TRUE.equals(flags.get("commerceMovingEmojiStatus")) ? 1 : 0));
        // Both sticker targets ask premiumStickersBlocked: the two filters and the keyboard pass,
        // and the effect player's tooltip.
        int blocked = (Boolean.TRUE.equals(flags.get("commercePremiumStickers")) ? 3 : 0)
                + (Boolean.TRUE.equals(flags.get("commercePremiumEffects")) ? 1 : 0);
        require(calls.getOrDefault(OWN + "telegram/misc/Commerce;->premiumStickersBlocked", 0) == blocked);
        hook(calls, flags, "promotionalSuggestions", "misc/Suggestions", "filterChatList");
        hook(calls, flags, "birthdayGiftBanner", "misc/Suggestions", "birthdayGiftBannerDismissed");
        hook(calls, flags, "cachedProxyDialog", "ads/ProxyPromotions", "hideCachedProxyDialog");
        hook(calls, flags, "cachedProxyFilters", "ads/ProxyPromotions", "showSelectedDialog");
        hook(calls, flags, "externalBrowserRouting", "misc/LinkRouting", "tryOpenExternal");
        hook(calls, flags, "miniAppLocation", "misc/MiniAppLocation", "refuse", "location", "refusePrompt", "answer");
        hook(calls, flags, "linkConfirmSkip", "misc/LinkConfirm", "ask");
        hook(calls, flags, "instantViewLinks", "misc/InstantViewLinks", "pageLoaded");
        hook(calls, flags, "openedLinkTracking", "misc/LinkRouting", "cleanOpenedUri");
        hook(calls, flags, "sharedLinkTracking", "misc/LinkRouting", "cleanShareIntent");
        hook(calls, flags, "copiedLinkTracking", "misc/LinkRouting", "cleanCopiedLink");
        hook(calls, flags, "pastedLinkTracking", "misc/LinkRouting", "watchPaste");
        hook(calls, flags, "sentLinkTracking", "misc/LinkRouting", "cleanSent");
        hook(calls, flags, "mentionById", "misc/MentionById", "add");
        hook(calls, flags, "textReplacements", "misc/MessageBox", "made");
        hook(calls, flags, "messageUndo", "misc/MessageBox", "made");
        hook(calls, flags, "lengthCounter", "misc/LengthCounter", "shown");
        hook(calls, flags, "firebaseCertificateHeader", "misc/FirebasePush", "certificateHeader");
        hook(calls, flags, "repairFirebasePush", "misc/FirebasePush", "registerDeviceAnswer");
        hook(calls, flags, "keepAliveRunning", "misc/KeepAlive", "start", "started");
        hook(calls, flags, "hidePopularApps", "misc/PopularApps", "skipLoad", "hideSection");
        hook(calls, flags, "myChatsSearch", "misc/MyChatsSearch", "keep", "sent", "phones", "dropPublicTabs", "downloadsAt",
                "keepHashtag", "endPublicPosts", "dropPublicResults");
        hook(calls, flags, "nameFold", "misc/NameFold", "fold");
        hook(calls, flags, "blockNewChats", "misc/NewChatsBlock", "drop", "refuseOpen");
        hook(calls, flags, "disableSecretChats", "misc/SecretChats", "refuse");
        hook(calls, flags, "hideContactsBlock", "misc/ContactsBlock", "rows", "placeholder");
        hook(calls, flags, "hideGreetingStickers", "misc/GreetingStickers", "measure");
        hook(calls, flags, "disableChatSwipe", "misc/ChatSwipe", "keepRowStill");
        hook(calls, flags, "disableChannelPull", "misc/ChannelPull", "stopBottomPull", "keepChannelStill");
        hook(calls, flags, "disableChannelPull", "misc/ForumTopicPull", "stopTopicPull", "keepTopicStill");
        hook(calls, flags, "pinnedReturn", "misc/PinnedReturn", "from", "back");
        hook(calls, flags, "quietContactsNag", "misc/ContactsNag", "skipAsk", "hideBadge");
        hook(calls, flags, "holidayLook", "misc/HolidayLook", "mode");
        hook(calls, flags, "titleEmoji", "misc/TitleEmoji", "decorate");
        hook(calls, flags, "chatListBanner", "misc/ChatListBanner", "draw", "blur", "over");
        hook(calls, flags, "centeredTitles", "misc/CenteredTitle", "layOut");
        hook(calls, flags, "useSystemFont", "misc/SystemFont", "typeface", "built");
        hook(calls, flags, "customFont", "misc/CustomFont", "paint", "view", "regular", "bold");
        hook(calls, flags, "codeFont", "misc/SystemFont", "monospace");
        hook(calls, flags, "systemEmoji", "misc/SystemEmoji", "image");
        hook(calls, flags, "amoledBlack", "misc/BlackTheme", "loaded");
        hook(calls, flags, "listBackground", "misc/ListBackground", "refreshing", "mark", "laidOut");
        hook(calls, flags, "ignoreChatWallpapers", "misc/ChatWallpapers", "person", "group", "saved");
        hook(calls, flags, "plainReplies", "misc/PlainReplies", "plain");
        hook(calls, flags, "dynamicColors", "misc/DynamicColors", "recolor", "color", "wallpaper");
        hook(calls, flags, "hideTranslateBar", "misc/TranslateBar", "hidden");
        hook(calls, flags, "exactNumbers", "misc/ExactNumbers", "format");
        hook(calls, flags, "revealSpoilers", "misc/Spoilers", "mediaCovered");
        hook(calls, flags, "hideKeyboardOnScroll", "misc/ScrollKeyboard", "chatScrolled");
        hook(calls, flags, "keepVideosMuted", "misc/VolumeKeys", "chatTakesKey");
        hook(calls, flags, "videoEitherLandscape", "misc/VideoTurn", "fullScreen");
        hook(calls, flags, "videoOnlyFromButton", "misc/VideoUpright", "listenerOn", "listenerOff", "requested", "restore");
        hook(calls, flags, "videoStartsSilent", "misc/VideoSound", "setMute", "setVolume");
        hook(calls, flags, "videoTracks", "misc/VideoTracks", "menu", "menuChoice", "cues");
        hook(calls, flags, "externalPlayer", "misc/ExternalVideo", "open", "pressed");
        hook(calls, flags, "videoSeek", "misc/VideoSeek", "seekMillis", "seekStep", "seekFloor");
        hook(calls, flags, "videoFiles", "misc/VideoFiles", "plays", "streams", "stored", "storedMessage");
        hook(calls, flags, "stopVideoDownloads", "misc/VideoDownloads", "streamOpened", "downloadAsked", "viewerLeft");
        hook(calls, flags, "swipeBackOnProfiles", "misc/SwipeBack", "touchBlocks");
        hook(calls, flags, "hidePhoneNumber", "misc/HidePhone", "shown");
        hook(calls, flags, "shareNumberUnticked", "misc/ContactShare", "startsTicked");
        // Keep deleted messages marks its label on the same time calls, so either patch puts them in (#49).
        require(calls.getOrDefault(OWN + "telegram/misc/MessageTime;->shown", 0) > 0
                == (Boolean.TRUE.equals(flags.get("messageSeconds")) || Boolean.TRUE.equals(flags.get("keepDeleted"))));
        hook(calls, flags, "allowChatBlur", "misc/ChatBlur", "allowed");
        hook(calls, flags, "slowerPhone", "misc/SlowerPhone", "performanceClass");
        hook(calls, flags, "limit60Hz", "misc/RefreshRate", "rate");
        hook(calls, flags, "voiceOneAtATime", "misc/VoicePlaylist", "queue");
        hook(calls, flags, "lockedVoice", "misc/LockedVoice", "refuse");
        hook(calls, flags, "profileMusic", "misc/ProfileMusic", "keepPlaying");
        hook(calls, flags, "noHaptics", "misc/Haptics", "tap");
        hook(calls, flags, "reactionEffectsOff", "misc/ReactionEffects", "skipped");
        hook(calls, flags, "reactionSelection", "misc/DoubleTapReactions", "selection");
        hook(calls, flags, "reactionChats", "misc/ReactionChats", "about");
        hook(calls, flags, "emojiPackNote", "misc/DoubleTapReactions", "packNote");
        hook(calls, flags, "allowScreenshots", "misc/Screenshots", "protectedContent", "storyAllowed", "secretChat");
        hook(calls, flags, "timedScreenshots", "misc/Screenshots", "timedViewer");
        hook(calls, flags, "viewThread", "misc/ViewThread", "linked");
        hook(calls, flags, "chatButtons", "misc/ChatButtons", "attached");
        hook(calls, flags, "messageMenuGroup", "misc/MessageMenuGroup", "group", "flags", "row");
        hook(calls, flags, "hideFolderCounters", "misc/FolderTabs", "countersHidden");
        hook(calls, flags, "launchFolder", "misc/LaunchFolder", "firstTabs");
        hook(calls, flags, "hideAllChats", "misc/LaunchFolder", "allChatsTab", "tabsAdded", "editing", "skipsDone");
        hook(calls, flags, "hiddenChats", "misc/HiddenChats", "prune");
        hook(calls, flags, "hiddenUnread", "misc/HiddenChats", "uncounted");
        hook(calls, flags, "savedMediaFirst", "misc/SavedMedia", "viewAsChats");
        hook(calls, flags, "forwardHideSender", "misc/ForwardSender", "starts");
        hook(calls, flags, "voiceMusicPlayer", "misc/VoicePlayer", "music");
        hook(calls, flags, "silenceNonContacts", "misc/NonContacts", "silenced");
        hook(calls, flags, "readNotices", "misc/ReadNotices", "updates");
        hook(calls, flags, "readNotices", "misc/ReadNoticesMenu", "headerMenu", "headerClick");
        hook(calls, flags, "disableArchivePull", "misc/ArchivePull", "keepsOut", "leavesOut", "menu");
        hook(calls, flags, "rearCameraFirst", "misc/RearCamera", "front");
        hook(calls, flags, "cameraShutter", "misc/CameraShutter", "takePicture");
        hook(calls, flags, "hideGalleryCameraTile", "misc/GalleryCameraTile", "tile");
        hook(calls, flags, "hideStickerTime", "misc/StickerTime", "hidden");
        hook(calls, flags, "stickerSize", "misc/StickerSize", "size");
        hook(calls, flags, "keepStickerCache", "misc/StickerCache", "kept");
        hook(calls, flags, "stickerPanelSize", "misc/StickerPanel", "column", "cell", "height", "cap");
        hook(calls, flags, "recentStickers", "misc/RecentStickers", "kind", "shown", "kept");
        hook(calls, flags, "cacheSizeLimit", "misc/CacheLimit", "cleanupCode", "cleanupBytes", "sliderLabels", "sliderIndex", "sliderPicked");
        hook(calls, flags, "ignoreMutedMentions", "misc/MutedMentions", "notifyDialog");
        hook(calls, flags, "hideBlockedInGroups", "misc/BlockedSenders", "type", "hideReply", "quotedText");
        hook(calls, flags, "hideBlockedInGroups", "misc/ListedMessages", "blockedListChanged");
        hook(calls, flags, "hiddenReplies", "misc/BlockedSenders", "type", "skipNotification");
        hook(calls, flags, "unblockAll", "misc/UnblockAll", "resumed");
        hook(calls, flags, "hideFeaturesAndInvite", "misc/FeaturesInvite", "addFeaturesRow", "listShown");
        hook(calls, flags, "messageMenuRepeat", "misc/MessageMenu", "fill");
        hook(calls, flags, "keepDeleted", "misc/KeepDeleted", "userUpdate", "channelUpdate", "push|pushIdsLast", "measuring");
        hook(calls, flags, "redDeletedLabel", "misc/KeepDeleted", "painted");
        hook(calls, flags, "fadeKept", "misc/KeptLook", "showing", "faded");
        hook(calls, flags, "editedMark", "misc/KeptLook", "editedMark");
        hook(calls, flags, "editHistoryBar", "misc/EditBar", "offered", "count", "label", "pressed");
        hook(calls, flags, "askBeforeSending", "misc/SendConfirm", "sticker", "gif", "voice", "call");
        hook(calls, flags, "askBeforeText", "misc/SendConfirm", "text|textReordered");
        hook(calls, flags, "askBeforeJoin", "misc/SendConfirm", "join");
        hook(calls, flags, "hideRecordButton", "misc/RecordButton", "hidden");
        hook(calls, flags, "recordVoiceOnly", "misc/RecordButton", "camera");
        hook(calls, flags, "recordRoundOnly", "misc/RecordButton", "voice");
        hook(calls, flags, "sendSilently", "misc/SilentSend", "send", "bell");
        hook(calls, flags, "askBeforeCommand", "misc/SendConfirm", "command", "fieldAfterCommand");
        hook(calls, flags, "outsideTranslate", "misc/OutsideTranslate", "show", "fill", "chosen", "headerMenu", "headerClick");
        hook(calls, flags, "translateTyped", "misc/MessageBox", "made");
        hook(calls, flags, "hideChannelButtons", "misc/ChannelButtons", "set");
        hook(calls, flags, "hideChannelMute", "misc/ChannelMute", "begin", "muteLabelled", "finish", "visibility");
        hook(calls, flags, "hideChannelShare", "misc/ChannelShare", "on", "shown");
        hook(calls, flags, "hideSendAs", "misc/SendAs", "show");
        hook(calls, flags, "messageBarButtons", "misc/MessageBar", "gift", "slash", "bell");
        hook(calls, flags, "aiButtons", "misc/MessageBar", "ai", "aiView");
        hook(calls, flags, "hideContactsTab", "misc/MainTabs", "tabsShown", "swipeTarget", "barPosition");
        hook(calls, flags, "compactTabBar", "misc/MainTabs", "barPadding", "barCorner", "barHeight", "barMinWidth");
        hook(calls, flags, "sideMenu", "misc/SideMenu", "swipeStarts", "back");
        hook(calls, flags, "hideNewMessage", "misc/MainTabs", "newMessageButton");
        hook(calls, flags, "barOutline", "misc/MainTabs", "barGlass", "barOutlineColor", "barOutlineWidth");
        hook(calls, flags, "hideDownloadsButton", "misc/MainTabs", "downloadsButton", "downloadsDrawn");
        hook(calls, flags, "alwaysShowDownloadsButton", "misc/MainTabs", "downloadsWanted", "downloadsKept");
        hook(calls, flags, "keepSearchField", "misc/PinnedSearch", "offset");
        hook(calls, flags, "forwardDates", "misc/ForwardDates", "header", "compact");
        hook(calls, flags, "forwardCounts", "misc/ForwardCounts", "views");
        hook(calls, flags, "mediaSizes", "misc/MediaSizes", "labelAt", "draw", "length", "measured");
        hook(calls, flags, "localNames", "misc/LocalNames", "user", "chat", "updates", "storedUser", "storedChat", "outgoing",
                "mentionName", "phoneBookUser");
        hook(calls, flags, "hiddenPhotos", "misc/HiddenPhotos", "photo", "fullPhoto", "pager", "pagerFull");
        hook(calls, flags, "profileNamePress", "misc/ProfileNames", "bindName");
        hook(calls, flags, "packCreator", "misc/PackCreator", "opened");
        hook(calls, flags, "fasterDownloads", "misc/DownloadSpeed", "fast");
        hook(calls, flags, "dataSaverDownloads", "misc/DataSaverDownloads", "hold", "holdMask");
        hook(calls, flags, "ultraLite", "misc/UltraLite", "skipPicture", "holdDifference", "notices");
        hook(calls, flags, "speedLimit", "misc/SpeedLimit", "pieces");
        hook(calls, flags, "fasterUploads", "misc/UploadSpeed", "requests");
        hook(calls, flags, "saveDownloads", "misc/SaveDownloads", "fileLoaded");
        hook(calls, flags, "storageFolder", "misc/StorageFolder", "telegramFolder", "olderFile");
        hook(calls, flags, "storageKinds", "misc/StorageFolder", "kindFolder");
        hook(calls, flags, "plusStorageRows", "misc/StorageFolder", "plusRowsHidden");
        hook(calls, flags, "knownFiles", "misc/KnownFiles", "knownFile");
        hook(calls, flags, "sameNameFiles", "misc/SameNameFiles", "exists");
        hook(calls, flags, "fileIconsChat", "misc/FileIcons", "bubble");
        hook(calls, flags, "fileIconsShared", "misc/FileIcons", "sharedIcon");
        hook(calls, flags, "fileTypes", "misc/FileTypes", "shown");
        hook(calls, flags, "unifiedPush", "misc/UnifiedPush", "token", "type");
        hook(calls, flags, "reactionAlerts", "misc/ReactionAlerts", "changed");
        hook(calls, flags, "reactionSound", "misc/ReactionAlerts", "quiet");
        hook(calls, flags, "hideByKeyword", "misc/MessageFilters", "type");
        hook(calls, flags, "hideForMe", "misc/HiddenMessages", "type");
        hook(calls, flags, "galleryCameraOnTap", "misc/GalleryCamera", "keepCameraOff", "wakeOnTap", "openWhenReady");
        hook(calls, flags, "disableUpdateChecks", "misc/UpdateChecks", "skipUpdateCheck");
        hook(calls, flags, "testServerSignIn", "misc/TestServers", "shown", "countryState");
        hook(calls, flags, "botTokenSignIn", "misc/BotSignIn", "phoneScreen", "drop");
        hook(calls, flags, "cropGuard", "misc/CropGuard", "begin", "missing", "notMade", "held");
        hook(calls, flags, "captionOrder", "misc/CaptionOrder", "before", "after");
        hook(calls, flags, "proxyMenu", "misc/ProxyMenu", "show");
        hook(calls, flags, "freeProxies", "misc/FreeProxies", "signInButton");
        hook(calls, flags, "myMessages", "misc/MyMessages", "headerMenu", "headerClick");
        hook(calls, flags, "textDirection", "misc/TextDirection", "menu", "chosen");
        hook(calls, flags, "lyrics", "misc/Lyrics", "anchor", "menu");
        hook(calls, flags, "songDates", "misc/SongDates", "saving", "author");
        hook(calls, flags, "sleepTimer", "misc/SleepTimer", "trackEnded");
        hook(calls, flags, "chatPreviewButtons", "misc/ChatPreview", "menu");
        hook(calls, flags, "chatRevealMenu", "misc/ChatReveal", "headerMenu", "headerClick");
        hook(calls, flags, "searchHitQuotes", "misc/ChatReveal", "searchHit");
        hook(calls, flags, "revealTimedMedia", "misc/Spoilers", "blurred", "loadsPhoto");
        hook(calls, flags, "filterZalgo", "misc/StackedMarks", "clean");
        for (String[] bridge : List.of(
                new String[]{"nativeTokenPresence", names.method("Lorg/telegram/messenger/SharedConfig;->hushTelegramTokenPresence()I")},
                new String[]{"nativeAccountCounts", names.method("Lorg/telegram/messenger/UserConfig;->hushTelegramAccountCounts()I")})) {
            Method stub = method(types, OWN + "telegram/misc/FirebasePush;->" + bridge[0] + "()I");
            List<Instruction> code = instructions(stub);
            boolean linked = code.size() == 3 && code.get(0).getOpcode() == Opcode.INVOKE_STATIC
                    && code.get(0) instanceof ReferenceInstruction reference
                    && reference.getReference().toString().equals(bridge[1])
                    && code.get(1).getOpcode() == Opcode.MOVE_RESULT && code.get(2).getOpcode() == Opcode.RETURN;
            require(linked == Boolean.TRUE.equals(flags.get("firebaseLocalStatus")));
            if (linked) method(types, bridge[1]);
        }
        // UnifiedPush hands its address to Telegram's own sign-up through a stub the patch writes.
        String pushSignUp = names.method(PUSH_SIGN_UP);
        List<Instruction> signUp = instructions(method(types, OWN + "telegram/misc/UnifiedPush;->sendToTelegram(ILjava/lang/String;)V"));
        boolean signUpLinked = signUp.size() == 2 && signUp.get(0).getOpcode() == Opcode.INVOKE_STATIC
                && signUp.get(0) instanceof ReferenceInstruction reference
                && reference.getReference().toString().equals(pushSignUp)
                && signUp.get(1).getOpcode() == Opcode.RETURN_VOID;
        require(signUpLinked == Boolean.TRUE.equals(flags.get("unifiedPush")));
        if (signUpLinked) method(types, pushSignUp);
        // Save downloaded files tells a document from its thumbnail by the downloader's own name for it.
        String attachName = names.method(ATTACH_NAME);
        List<Instruction> attach = instructions(method(types, OWN + "telegram/misc/SaveDownloads;->attachName(Ljava/lang/Object;)Ljava/lang/String;"));
        boolean attachLinked = attach.size() == 4 && attach.get(1).getOpcode() == Opcode.INVOKE_STATIC
                && attach.get(1) instanceof ReferenceInstruction call
                && call.getReference().toString().equals(attachName)
                && attach.get(3).getOpcode() == Opcode.RETURN_OBJECT;
        require(attachLinked == Boolean.TRUE.equals(flags.get("saveDownloads")));
        if (attachLinked) method(types, attachName);
        // Folders by chat type has no hook; its stubs are the patch, so the one that takes a folder out of
        // Telegram's list stands for them.
        String removeFilter = names.method(REMOVE_FILTER);
        List<Instruction> delete = instructions(method(types, OWN + "telegram/misc/ChatTypeFolders;->dropFolder(II)V"));
        long removes = delete.stream().filter(instruction -> instruction.getOpcode() == Opcode.INVOKE_VIRTUAL
                && instruction instanceof ReferenceInstruction call
                && call.getReference().toString().equals(removeFilter)).count();
        boolean deleteLinked = removes == 1 && delete.get(delete.size() - 1).getOpcode() == Opcode.RETURN_VOID;
        require(deleteLinked == Boolean.TRUE.equals(flags.get("chatTypeFolders")));
        if (deleteLinked) method(types, removeFilter);
        // Delete account has no hook either: one stub builds account.deleteAccount and another sends it.
        List<Instruction> request = instructions(method(types, OWN + "telegram/misc/DeleteAccount;->request(Ljava/lang/String;)Ljava/lang/Object;"));
        boolean requestLinked = !request.isEmpty() && request.get(0).getOpcode() == Opcode.NEW_INSTANCE
                && request.get(0) instanceof ReferenceInstruction built
                && built.getReference().toString().equals(names.type(DELETE_REQUEST));
        String sendRequest = names.method(SEND_REQUEST);
        long sends = instructions(method(types, OWN + "telegram/misc/DeleteAccount;->sendRequest(ILjava/lang/Object;Ljava/lang/Object;)Z"))
                .stream().filter(instruction -> instruction.getOpcode() == Opcode.INVOKE_VIRTUAL
                        && instruction instanceof ReferenceInstruction call
                        && call.getReference().toString().equals(sendRequest)).count();
        require(requestLinked == (sends == 1));
        require(requestLinked == Boolean.TRUE.equals(flags.get("deleteAccount")));
        if (requestLinked) method(types, sendRequest);
    }

    private static int apiChanges(Map<String, ClassDef> before, Map<String, ClassDef> after, Expected expected, Names names) {
        String api = names.method(API);
        return buildVarsChanges(method(before, api), method(after, api), expected.api, expected.apiId, expected.apiHash, names);
    }

    /** BuildVars' initializer differs only by the API pair written in place. */
    static int buildVarsChanges(Method original, Method patched, boolean api, int apiId, String apiHash, Names names) {
        String idField = names.field(BUILD_VARS, "APP_ID", "I");
        String hashField = names.field(BUILD_VARS, "APP_HASH", "Ljava/lang/String;");
        MethodImplementation reference = original.getImplementation();
        require(original.getAccessFlags() == patched.getAccessFlags()
                && reference.getRegisterCount() == patched.getImplementation().getRegisterCount()
                && tryRanges(reference).equals(tryRanges(patched.getImplementation())));
        List<Instruction> oldCode = new ArrayList<>(), newCode = instructions(patched);
        reference.getInstructions().forEach(oldCode::add);
        require(oldCode.size() == newCode.size());
        int changed = 0, id = 0, hash = 0;
        for (int i = 0; i < oldCode.size(); i++) {
            Instruction old = oldCode.get(i), next = newCode.get(i);
            if (DexDiff.render(old).equals(DexDiff.render(next))) continue;
            require(api && i + 1 < oldCode.size()
                    && old instanceof OneRegisterInstruction && next instanceof OneRegisterInstruction
                    && ((OneRegisterInstruction) old).getRegisterA()
                    == ((OneRegisterInstruction) next).getRegisterA()
                    && DexDiff.render(oldCode.get(i + 1)).equals(DexDiff.render(newCode.get(i + 1))));
            Instruction writer = newCode.get(i + 1);
            require(writer instanceof ReferenceInstruction
                    && ((ReferenceInstruction) writer).getReference() instanceof FieldReference);
            FieldReference field = (FieldReference) ((ReferenceInstruction) writer).getReference();
            String written = field.getDefiningClass() + "->" + field.getName() + ":" + field.getType();
            require(((OneRegisterInstruction) writer).getRegisterA()
                    == ((OneRegisterInstruction) next).getRegisterA());
            if (written.equals(idField)) {
                require(writer.getOpcode() == Opcode.SPUT && next.getOpcode() == Opcode.CONST
                        && next instanceof NarrowLiteralInstruction
                        && ((NarrowLiteralInstruction) next).getNarrowLiteral() == apiId);
                id++;
            } else {
                require(written.equals(hashField)
                        && writer.getOpcode() == Opcode.SPUT_OBJECT
                        && (next.getOpcode() == Opcode.CONST_STRING
                        || next.getOpcode() == Opcode.CONST_STRING_JUMBO)
                        && ((StringReference) ((ReferenceInstruction) next).getReference())
                        .getString().equals(apiHash));
                hash++;
            }
            changed++;
        }
        require(changed == (api ? 2 : 0) && id == (api ? 1 : 0) && hash == (api ? 1 : 0));
        return changed;
    }

    static Method nativeInitializer(ClassDef owner) {
        require(owner != null && owner.getType().equals(CONNECTIONS));
        Method found = null;
        for (Method method : owner.getMethods()) {
            if (method.getImplementation() == null) continue;
            for (Instruction instruction : instructions(method)) {
                if (instruction instanceof ReferenceInstruction reference
                        && reference.getReference() instanceof MethodReference call
                        && call.getDefiningClass().equals(CONNECTIONS) && call.getName().equals("native_init")) {
                    require(found == null && method.getName().equals("init")
                            && instruction.getOpcode() == Opcode.INVOKE_STATIC_RANGE
                            && call.getParameterTypes().size() >= 4
                            && call.getParameterTypes().subList(0, 4).equals(List.of("I", "I", "I", "I")));
                    found = method;
                }
            }
        }
        require(found != null);
        return found;
    }

    /** Rebuild the one permitted insertion, including relocated branches and exception ranges. */
    static int nativeVersionChanges(Method original, Method patched, boolean configured, int apiId) {
        require(signature(original).equals(signature(patched))
                && original.getAccessFlags() == patched.getAccessFlags());
        MutableMethodImplementation expected = new MutableMethodImplementation(original.getImplementation());
        if (configured) {
            List<Instruction> body = instructions(original);
            int at = -1;
            for (int i = 0; i < body.size(); i++) {
                if (body.get(i) instanceof ReferenceInstruction reference
                        && reference.getReference() instanceof MethodReference call
                        && call.getDefiningClass().equals(CONNECTIONS) && call.getName().equals("native_init")) {
                    require(at == -1 && body.get(i) instanceof RegisterRangeInstruction);
                    at = i;
                }
            }
            require(at >= 0 && apiId > 0);
            int version = ((RegisterRangeInstruction) body.get(at)).getStartRegister() + 1;
            int api = version + 2;
            var nativeCall = expected.newLabelForIndex(at);
            expected.addInstruction(at, new BuilderInstruction23x(Opcode.XOR_INT, version, version, api));
            expected.addInstruction(at + 1, new BuilderInstruction21t(Opcode.IF_NEZ, version, nativeCall));
            expected.addInstruction(at + 2, new BuilderInstruction22s(Opcode.XOR_INT_LIT16, version, api, 128));
            expected.addInstruction(at + 3, new BuilderInstruction22b(Opcode.XOR_INT_LIT8, version, version, -1));
        }
        require(expected.getRegisterCount() == patched.getImplementation().getRegisterCount()
                && expected.getInstructions().stream().map(DexDiff::render).toList()
                    .equals(instructions(patched).stream().map(DexDiff::render).toList())
                && tryRanges(expected).equals(tryRanges(patched.getImplementation())));
        return configured ? 1 : 0;
    }

    private static final class Node {
        String name;
        Map<String, String> attributes = new TreeMap<>();
        List<Node> children = new ArrayList<>();
        Node(String name) { this.name = name; }
        Node attribute(String name, String value) { attributes.put(ANDROID + name, value); return this; }
        Node child(Node child) { children.add(child); return this; }
        String canonical() {
            List<String> body = new ArrayList<>();
            for (Node child : children) body.add(child.canonical());
            Collections.sort(body);
            return new JSONArray(List.of(name, new JSONObject(attributes), new JSONArray(body))).toString();
        }
        List<Node> children(String name) { return children.stream().filter(n -> n.name.equals(name)).toList(); }
    }

    private static Node node(ResXmlElement element) {
        Node result = new Node(element.getName());
        var attributes = element.getAttributes();
        while (attributes.hasNext()) {
            ResXmlAttribute attribute = attributes.next();
            // ARSCLib's DataType (desktop 2.2.0 on) names its constants as the old ValueType did.
            DataType dataType = attribute.getDataType();
            String type = dataType == null ? "TYPE_" + (attribute.dataType() & 0xff) : dataType.name();
            String value = switch (type) {
                case "STRING" -> "STRING:" + attribute.getDataAsString();
                case "BOOLEAN" -> "BOOL:" + attribute.getDataAsBoolean();
                case "DEC", "HEX" -> "INT:" + attribute.getData();
                default -> type + ":" + attribute.getData();
            };
            String uri = attribute.getUri();
            require(result.attributes.put("{" + (uri == null ? "" : uri) + "}"
                    + attribute.getName(), value) == null);
        }
        var children = element.getElements();
        while (children.hasNext()) result.children.add(node((ResXmlElement) children.next()));
        return result;
    }

    private static Node manifest(File apk) throws Exception {
        try (ZipFile zip = new ZipFile(apk);
             var input = zip.getInputStream(zip.getEntry("AndroidManifest.xml"))) {
            return node(AndroidManifestBlock.load(input).getManifestElement());
        }
    }

    private static TreeSet<String> dexEntries(File apk) throws Exception {
        TreeSet<String> names = new TreeSet<>();
        try (ZipFile zip = new ZipFile(apk)) {
            zip.stream().filter(entry -> entry.getName().matches("classes\\d*\\.dex"))
                    .forEach(entry -> names.add(entry.getName()));
        }
        require(!names.isEmpty());
        return names;
    }

    private static Node only(List<Node> elements) { require(elements.size() == 1); return elements.get(0); }

    /** The id the patched table gave the icon patch's launcher picture, mipmap/hush_launcher. */
    private static int launcherIcon(File apk) throws Exception {
        TableBlock table;
        try (ZipFile zip = new ZipFile(apk)) {
            var entry = zip.getEntry(TableBlock.FILE_NAME);
            require(entry != null);
            try (var input = new java.io.BufferedInputStream(zip.getInputStream(entry))) { table = TableBlock.load(input, (read, total) -> { }); }
        }
        int found = 0;
        for (PackageBlock block : table) {
            for (SpecTypePair pair : block.listSpecTypePairs()) {
                Iterator<ResourceEntry> resources = pair.getResources();
                while (resources.hasNext()) {
                    ResourceEntry resource = resources.next();
                    if (resource == null || resource.isEmpty() || !"mipmap".equals(resource.getType())
                            || !"hush_launcher".equals(resource.getName())) continue;
                    require(found == 0);
                    found = resource.getResourceId();
                }
            }
        }
        require(found != 0);
        return found;
    }

    static int manifestChanges(File clean, File patched, Expected expected, boolean credentialsOnlyDelta) throws Exception {
        Node before = manifest(clean), after = manifest(patched);
        Node application = only(before.children("application"));
        if (expected.settings && !credentialsOnlyDelta) {
            Node sdk = only(before.children("uses-sdk"));
            String value = sdk.attributes.get(ANDROID + "minSdkVersion");
            require(value != null && value.startsWith("INT:"));
            sdk.attribute("minSdkVersion", "INT:" + Math.max(28, Integer.parseInt(value.substring(4))));
            application.child(new Node("activity-alias")
                    .attribute("name", "STRING:" + ALIAS)
                    .attribute("targetActivity", "STRING:org.telegram.ui.LaunchActivity")
                    .attribute("exported", "BOOL:true")
                    .child(new Node("intent-filter")
                            .child(new Node("action").attribute("name", "STRING:android.intent.action.APPLICATION_PREFERENCES"))
                            .child(new Node("category").attribute("name", "STRING:android.intent.category.DEFAULT"))));
        }
        if (expected.links && !credentialsOnlyDelta) {
            List<Node> queries = before.children("queries");
            require(queries.size() <= 1);
            Node query = queries.isEmpty() ? new Node("queries") : queries.get(0);
            if (queries.isEmpty()) before.child(query);
            for (String scheme : List.of("http", "https")) {
                boolean exists = query.children("intent").stream().anyMatch(intent ->
                        intent.children("action").stream().anyMatch(a -> "STRING:android.intent.action.VIEW".equals(a.attributes.get(ANDROID + "name")))
                        && intent.children("category").stream().anyMatch(c -> "STRING:android.intent.category.BROWSABLE".equals(c.attributes.get(ANDROID + "name")))
                        && intent.children("data").stream().anyMatch(d -> ("STRING:" + scheme).equals(d.attributes.get(ANDROID + "scheme"))
                        && !d.attributes.containsKey(ANDROID + "host")));
                if (!exists) query.child(new Node("intent")
                        .child(new Node("action").attribute("name", "STRING:android.intent.action.VIEW"))
                        .child(new Node("category").attribute("name", "STRING:android.intent.category.BROWSABLE"))
                        .child(new Node("data").attribute("scheme", "STRING:" + scheme)));
            }
        }
        if (expected.push && !credentialsOnlyDelta) {
            // UnifiedPush notifications asks to see the UnifiedPush apps and declares the two
            // components they talk to.
            List<Node> queries = before.children("queries");
            require(queries.size() <= 1);
            Node query = queries.isEmpty() ? new Node("queries") : queries.get(0);
            if (queries.isEmpty()) before.child(query);
            query.child(new Node("intent").child(new Node("action").attribute("name", "STRING:org.unifiedpush.android.distributor.REGISTER")));
            Node actions = new Node("intent-filter");
            for (String action : List.of("NEW_ENDPOINT", "MESSAGE", "UNREGISTERED", "REGISTRATION_FAILED", "TEMP_UNAVAILABLE")) {
                actions.child(new Node("action").attribute("name", "STRING:org.unifiedpush.android.connector." + action));
            }
            application.child(new Node("receiver").attribute("name", "STRING:" + PUSH_RECEIVER)
                    .attribute("exported", "BOOL:true").child(actions));
            application.child(new Node("service").attribute("name", "STRING:" + PUSH_RAISE)
                    .attribute("exported", "BOOL:true")
                    .child(new Node("intent-filter").child(new Node("action")
                            .attribute("name", "STRING:org.unifiedpush.android.connector.RAISE_TO_FOREGROUND"))));
        }
        if (expected.icon && !credentialsOnlyDelta) {
            // HushTelegram icon and name points the application, and Telegram's default launcher
            // entry where it names its own, at the picture it added. No case sets a name.
            String icon = "REFERENCE:" + launcherIcon(patched);
            String original = application.attributes.get(ANDROID + "icon");
            require(original != null && original.startsWith("REFERENCE:") && !original.equals(icon));
            application.attribute("icon", icon).attribute("roundIcon", icon);
            Node launcher = only(application.children("activity-alias").stream().filter(n ->
                    "STRING:org.telegram.messenger.DefaultIcon".equals(n.attributes.get(ANDROID + "name"))).toList());
            for (String name : List.of("icon", "roundIcon")) {
                if (launcher.attributes.containsKey(ANDROID + name)) launcher.attribute(name, icon);
            }
        }
        int changed = 0;
        if (expected.maps) {
            Node entry = only(application.children("meta-data").stream().filter(n ->
                    List.of("STRING:com.google.android.maps.v2.API_KEY", "STRING:com.google.android.geo.API_KEY")
                            .contains(n.attributes.get(ANDROID + "name"))).toList());
            require(entry.attributes.get(ANDROID + "value").startsWith("STRING:")
                    && !entry.attributes.containsKey(ANDROID + "resource")
                    && !entry.attributes.get(ANDROID + "value").equals("STRING:" + expected.mapsKey));
            entry.attribute("value", "STRING:" + expected.mapsKey);
            changed++;
        }
        require(before.canonical().equals(after.canonical()));
        return changed;
    }

    private static Evidence check(Side clean, Side patched, Expected expected, boolean credentialsOnlyDelta) throws Exception {
        Evidence result = new Evidence();
        result.settings = expected.settings;
        require(patched.dexEntries.containsAll(clean.dexEntries));
        Map<String, String> oldBodies = clean.bodies, newBodies = patched.bodies;
        require(newBodies.keySet().containsAll(oldBodies.keySet()));
        TreeSet<String> changed = new TreeSet<>(), added = new TreeSet<>(newBodies.keySet());
        added.removeAll(oldBodies.keySet());
        for (String key : oldBodies.keySet()) if (!oldBodies.get(key).equals(newBodies.get(key))) changed.add(key);
        require(expected.settings && !credentialsOnlyDelta || added.isEmpty());
        Map<String, ClassDef> before = clean.classes, after = patched.classes;
        // A patched build keeps its version code, so the clean side's names name both.
        Names names = clean.names;
        Method originalInit = nativeInitializer(before.get(CONNECTIONS));
        Method patchedInit = nativeInitializer(after.get(CONNECTIONS));
        result.nativeVersionChanges = nativeVersionChanges(originalInit, patchedInit, expected.api, expected.apiId);
        if (!expected.settings || credentialsOnlyDelta) require(changed.equals(expected.api
                ? new TreeSet<>(List.of(names.method(API), signature(originalInit))) : new TreeSet<>()));
        require(after.keySet().containsAll(before.keySet()));
        // Mutable host classes can move into a new main DEX without adding a runtime extension.
        require(expected.settings && !credentialsOnlyDelta || before.keySet().equals(after.keySet()));
        for (String type : before.keySet()) {
            ClassDef original = before.get(type), replacement = after.get(type);
            declarations(original, replacement, expected.settings && !credentialsOnlyDelta);
        }
        require(expected.settings == after.keySet().stream().anyMatch(type -> type.startsWith(OWN)));
        for (ClassDef type : after.values()) {
            for (Method method : type.getMethods()) {
                String key = signature(method);
                if (changed.contains(key) || added.contains(key))
                    result.structuralFindings += DexDiff.structuralFindings(type, method).size();
            }
        }
        require(result.structuralFindings == 0);
        if (expected.settings) {
            ClassDef status = after.get(STATUS);
            require(status != null && expected.flags != null);
            for (Method method : status.getMethods()) {
                if (!method.getReturnType().equals("Z") || !method.getParameterTypes().isEmpty()) continue;
                require(expected.flags.containsKey(method.getName()));
                boolean value = flag(method);
                require(value == expected.flags.get(method.getName()));
                result.flags.put(method.getName(), value);
            }
            require(result.flags.keySet().equals(expected.flags.keySet()));
            compiledHooks(after, result.flags, names);
        }
        result.apiLiteralChanges = apiChanges(before, after, expected, names);
        result.mapsValueChanges = manifestChanges(clean.apk, patched.apk, expected, credentialsOnlyDelta);
        result.changedMethods = changed.size();
        result.addedMethods = added.size();
        return result;
    }

    /** One case: {patched, expectation, evidence} and, for full-configured, the full catalog's build as baseline. */
    private static void answer(Side clean, String[] request) throws Exception {
        require(request.length == 3 || request.length == 4);
        Expected expected = new Expected(new File(request[1]));
        Side patched = new Side(new File(request[0]));
        Evidence evidence = check(clean, patched, expected, false);
        if (request.length == 4) check(new Side(new File(request[3])), patched, expected, true);
        Files.writeString(new File(request[2]).toPath(), evidence.json().toString() + "\n", StandardCharsets.UTF_8);
    }

    private static void reportPrivately(String evidencePath, Exception failure) {
        try (var privateReport = new java.io.PrintWriter(evidencePath + ".failure-private.txt", StandardCharsets.UTF_8)) {
            failure.printStackTrace(privateReport);
        } catch (Exception unavailable) {
            System.err.println("SELECTION_EVIDENCE_WRITE_FAILED");
        }
    }

    /**
     * --serve CLEAN: the matrix keeps one checker for a whole run, so the clean fixture is decoded
     * once, not once a case. Each stdin line is one case, the one-shot arguments after CLEAN joined
     * by tabs, and gets one SELECTION_CHECK_PASSED or SELECTION_CHECK_FAILED line back. At the end of
     * input the decode count goes out, so a run can show it decoded the clean fixture once.
     */
    private static void serve(File clean) throws Exception {
        Side stock = new Side(clean);
        var input = new java.io.BufferedReader(new java.io.InputStreamReader(System.in, StandardCharsets.UTF_8));
        int cases = 0;
        for (String line; (line = input.readLine()) != null; ) {
            if (line.isEmpty()) continue;
            String[] request = line.split("\t", -1);
            cases++;
            try {
                answer(stock, request);
                System.out.println("SELECTION_CHECK_PASSED");
            } catch (Exception failure) {
                if (request.length >= 3) reportPrivately(request[2], failure);
                System.out.println("SELECTION_CHECK_FAILED");
            }
            System.out.flush();
        }
        System.out.println("SELECTION_CHECK_DECODES cases=" + cases + " decodes=" + Side.decodes);
    }

    public static void main(String[] args) {
        if (args.length == 2 && args[0].equals("--serve")) {
            try {
                serve(new File(args[1]));
            } catch (Exception failure) {
                System.err.println("SELECTION_CHECK_FAILED");
                System.exit(1);
            }
            return;
        }
        try {
            require(args.length == 4 || args.length == 5);
            answer(new Side(new File(args[0])), java.util.Arrays.copyOfRange(args, 1, args.length));
            System.out.println("SELECTION_CHECK_PASSED");
        } catch (Exception failure) {
            if (args.length >= 4) reportPrivately(args[3], failure);
            System.err.println("SELECTION_CHECK_FAILED");
            System.exit(1);
        }
    }
}
