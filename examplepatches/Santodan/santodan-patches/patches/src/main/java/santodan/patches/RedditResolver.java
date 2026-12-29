package santodan.patches;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.util.*;
import java.util.function.Predicate;

/**
 * Finds the classes and members used by the Reddit filter and home-flair patches by structure.
 * Canonical names are the reviewed 2026.52.0 ones. The evidence is Kotlin toString() labels,
 * unobfuscated com.reddit names, method shapes, data flow, and references from resolved anchors.
 * Every contract must match exactly once; anything else is reported as unsupported, never guessed.
 */
final class RedditResolver {
    static final String LINK_CONSTRUCTOR = "linkConstructor", LISTING_GETTER = "listingGetter",
        SUBREDDIT_CONSTRUCTOR = "subredditConstructor", FLAIR_SOURCE = "flairSource", SUBREDDIT_SOURCE = "subredditSource",
        POST_SOURCE = "postByIdSource", LINK_SOURCE = "linkSource", REPOSITORY = "linkRepository",
        FEED_LINK_MAPPERS = "feedLinkMappers", FEED_ELEMENTS = "feedElements", FEED_SECTIONS = "feedSections",
        HEADER = "subredditHeader", SCREEN = "subredditScreen", FLAIR_ROW = "flairRow", FLAIR_CHIP = "flairChip",
        CHIP_LAMBDA = "chipLambda", POST_CELL = "postCell", HOME_MAPPER = "homeMapper",
        CLASSIC_MAPPER = "classicMapper", CLASSIC_COMPOSABLES = "classicComposables";

    private static final String STRING = "Ljava/lang/String;", OBJECT = "Ljava/lang/Object;", LIST = "Ljava/util/List;",
        ARRAY_LIST = "Ljava/util/ArrayList;", FUNCTION0 = "Lkotlin/jvm/functions/Function0;",
        FUNCTION1 = "Lkotlin/jvm/functions/Function1;", FUNCTION2 = "Lkotlin/jvm/functions/Function2;",
        STATE = "Lkotlin/coroutines/jvm/internal/ContinuationImpl;";
    private static final String HEADER_MODEL =
        "Lcom/reddit/frontpage/presentation/subreddit/header/SubredditHeaderPresentationModel;";
    private static final String FEED_SCREEN = "Lcom/reddit/screens/listing/compose/SubredditFeedScreen;";
    private static final String LINK_STATE = "Lcom/reddit/data/remote/RemoteGqlLinkDataSource$getHomeFeedPostsByIds$1;";
    private static final String HISTORY_STATE = "Lcom/reddit/data/remote/RemoteGqlHistoryDataSourceImpl$getPostsByIds$1;";
    /** List entry standing for "the children of the layout object" in the preview content order. */
    static final String LAYOUT_CHILDREN = "@layout";

    private final RedditDexModel dex;
    private final RedditNames names = new RedditNames();

    private RedditResolver(RedditDexModel dex) { this.dex = dex; }

    /** Contracts of the home-flair patch only. */
    static RedditNames resolveHomeFlairs(Iterable<? extends ClassDef> classes) {
        RedditResolver resolver = new RedditResolver(new RedditDexModel(classes));
        return resolver.guarded(resolver::homeFlairs);
    }

    /** Contracts of the content-filter patch, including those of the home-flair patch it needs. */
    static RedditNames resolveAll(Iterable<? extends ClassDef> classes) {
        RedditResolver resolver = new RedditResolver(new RedditDexModel(classes));
        return resolver.guarded(() -> { resolver.homeFlairs(); resolver.contentFilters(); });
    }

    private RedditNames guarded(Runnable work) {
        try { work.run(); requireDeclared(); }
        catch (UnresolvedException error) { throw error; }
        catch (RuntimeException error) { throw new UnresolvedException("internal contract: " + error); }
        return names;
    }

    /** Names taken from references must also be declared, because the runtime looks them up reflectively. */
    private void requireDeclared() {
        names.types().values().forEach(this::named);
        names.members().forEach((canonical, actual) -> requireMember(named(names.type(canonical.split("->")[0])), actual));
        names.helpers().values().forEach(actual -> requireMember(named(actual.split("->")[0]), actual.split("->")[1]));
    }

    private static void requireMember(ClassDef owner, String name) {
        for (Field field : owner.getFields()) if (field.getName().equals(name)) return;
        for (Method method : owner.getMethods()) if (method.getName().equals(name)) return;
        throw new UnresolvedException(RedditNames.binaryName(owner.getType()) + "." + name);
    }

    static final class UnresolvedException extends IllegalStateException {
        UnresolvedException(String contract) {
            super("Unsupported Reddit bytecode: could not identify " + contract
                + ". Nothing was changed. This Reddit release needs an updated patch.");
        }
    }

    private static void require(boolean condition, String contract) {
        if (!condition) throw new UnresolvedException(contract);
    }

    private static <T> T one(Collection<T> matches, String contract) {
        require(matches.size() == 1, contract + " (" + matches.size() + " matches)");
        return matches.iterator().next();
    }

    private ClassDef named(String type) {
        ClassDef result = dex.get(type);
        require(result != null, RedditNames.binaryName(type));
        return result;
    }

    // ---- Anchors shared by both groups

    /** Resolves a Kotlin data class by its toString() and maps the listed "property=canonicalField" pairs. */
    private ClassDef data(String canonical, String name, String... pairs) {
        String[] properties = new String[pairs.length];
        for (int i = 0; i < pairs.length; i++) properties[i] = pairs[i].split("=")[0];
        ClassDef result = one(dex.labelled(name, properties), name);
        names.type(canonical, result.getType());
        Map<String, String> found = dex.properties(result, name);
        for (String pair : pairs) {
            String[] parts = pair.split("=");
            if (parts.length == 2) names.member(canonical, parts[1], found.get(parts[0]));
        }
        return result;
    }

    private String fieldType(ClassDef owner, String kotlinName, String property) {
        Map<String, String> found = dex.properties(owner, kotlinName);
        require(found != null && found.containsKey(property), kotlinName + "." + property);
        return RedditDexModel.declared(owner, found.get(property)).getType();
    }

    /** A constructor with these parameter types that stores its parameters in these properties, in order. */
    private void constructor(ClassDef owner, String kotlinName, List<String> types, String... properties) {
        Map<String, String> found = dex.properties(owner, kotlinName);
        List<Method> matches = new ArrayList<>();
        for (Method method : owner.getMethods()) {
            if (!method.getName().equals("<init>") || !RedditDexModel.parameters(method).equals(types)) continue;
            List<String> stored = dex.constructorFields(method), expected = new ArrayList<>();
            for (String property : properties) expected.add(found.get(property));
            if (stored.equals(expected)) matches.add(method);
        }
        one(matches, kotlinName + " constructor " + Arrays.asList(properties));
    }

    private static List<String> strings(int count) { return Collections.nCopies(count, STRING); }

    private Method only(ClassDef owner, String contract, Predicate<Method> filter) {
        List<Method> matches = new ArrayList<>();
        for (Method method : owner.getMethods()) if (method.getImplementation() != null && filter.test(method)) matches.add(method);
        return one(matches, contract);
    }

    private static boolean hasParameters(Method method, String... types) {
        return RedditDexModel.parameters(method).equals(Arrays.asList(types));
    }

    private void hook(String role, Method... methods) {
        List<String> keys = new ArrayList<>();
        for (Method method : methods) keys.add(RedditDexModel.key(method));
        names.hook(role, keys);
    }

    private boolean isInterface(String type) {
        ClassDef owner = dex.get(type);
        return owner != null && AccessFlags.INTERFACE.isSet(owner.getAccessFlags());
    }

    private boolean calls(Method method, MethodReference target) {
        for (Instruction instruction : RedditDexModel.instructions(method)) {
            MethodReference call = RedditDexModel.call(instruction);
            if (call != null && RedditDexModel.key(call).equals(RedditDexModel.key(target))) return true;
        }
        return false;
    }

    private static boolean creates(Method method, String type) {
        for (Instruction instruction : RedditDexModel.instructions(method))
            if (type.equals(RedditDexModel.createdType(instruction))) return true;
        return false;
    }

    /** The class owning a suspend function, taken from the names of its generated state classes. */
    private ClassDef stateOwner(String prefix, String contract) {
        Set<String> owners = new LinkedHashSet<>();
        for (ClassDef type : dex.classes.values()) {
            // "Source$function$1" only: deeper names belong to states of nested lambdas.
            if (!type.getType().startsWith(prefix) || !STATE.equals(type.getSuperclass())
                || !type.getType().substring(prefix.length()).matches("\\w+\\$\\d+;")) continue;
            for (Method method : type.getMethods()) {
                List<String> parameters = RedditDexModel.parameters(method);
                if (method.getName().equals("<init>") && parameters.size() == 2
                    && parameters.get(1).equals(names.type("Lr7d;"))) owners.add(parameters.get(0));
            }
        }
        return named(one(owners, contract));
    }

    // ---- Home flairs and the shared feed runtime

    private void homeFlairs() {
        stableModels();
        dataSources();
        feedModels();
        previewElement();
        feedHooks();
    }

    private void stableModels() {
        // Unobfuscated models: the exact-version patch's own finders already select by name and field.
        ClassDef link = named(RedditContentFilterPatch.LINK);
        hook(LINK_CONSTRUCTOR, only(link, "Link constructor storing isBlankAd", method -> method.getName().equals("<init>")
            && storesField(method, RedditContentFilterPatch.LINK, "isBlankAd")));
        for (String getter : Arrays.asList("getId", "getKindWithId", "getTitle", "getSelftext", "getSubreddit",
                "getLinkFlairText", "getLinkFlairBackgroundColor", "getLinkFlairTextColor", "getBody"))
            only(link, "Link." + getter, method -> method.getName().equals(getter) && method.getParameterTypes().isEmpty());
    }

    private static boolean storesField(Method method, String owner, String name) {
        int writes = 0;
        for (Instruction instruction : RedditDexModel.instructions(method)) {
            FieldReference field = RedditDexModel.field(instruction);
            if (field != null && instruction.getOpcode().name.startsWith("iput") && field.getDefiningClass().equals(owner)
                && field.getName().equals(name)) writes++;
        }
        return writes == 1;
    }

    private void dataSources() {
        // Coroutine state classes keep their names; their constructors give the source and Continuation.
        Method linkState = stateConstructor(LINK_STATE), historyState = stateConstructor(HISTORY_STATE);
        String continuation = RedditDexModel.parameters(linkState).get(1);
        require(continuation.equals(RedditDexModel.parameters(historyState).get(1)), "one coroutine Continuation type");
        ClassDef continuationType = named(continuation);
        require(isInterface(continuation), "the coroutine Continuation interface");
        int shape = 0;
        for (Method method : continuationType.getMethods())
            if (method.getName().equals("getContext") && method.getParameterTypes().isEmpty()
                || method.getName().equals("resumeWith") && hasParameters(method, OBJECT)) shape++;
        require(shape == 2, "Continuation.getContext/resumeWith");
        names.type("Lr7d;", continuation);

        ClassDef linkSource = named(RedditDexModel.parameters(linkState).get(0));
        ClassDef postSource = named(RedditDexModel.parameters(historyState).get(0));
        require(!linkSource.getType().equals(postSource.getType()), "two distinct post data sources");
        names.type(RedditContentFilterPatch.LINK_SOURCE, linkSource.getType());
        names.type(RedditContentFilterPatch.POST_BY_ID_SOURCE, postSource.getType());
        // The runtime calls these by reflection with exactly these arguments.
        names.member(RedditContentFilterPatch.LINK_SOURCE, "b", only(linkSource, "home posts by ID request",
            method -> isFlaggedRequest(method) && creates(method, LINK_STATE)).getName());
        names.member(RedditContentFilterPatch.POST_BY_ID_SOURCE, "d", only(postSource, "posts by ID request",
            method -> hasParameters(method, ARRAY_LIST, STATE) && creates(method, HISTORY_STATE)).getName());
        hook(LINK_SOURCE, primaryConstructor(linkSource, "Link data source constructor"));
        hook(POST_SOURCE, primaryConstructor(postSource, "posts-by-ID source constructor"));

        ClassDef repository = stateOwner("Lcom/reddit/link/impl/data/repository/RedditLinkRepository$", "RedditLinkRepository");
        names.type(RedditContentFilterPatch.LINK_REPOSITORY, repository.getType());
        names.member(RedditContentFilterPatch.LINK_REPOSITORY, "G", only(repository, "Link repository source provider",
            method -> !RedditDexModel.isStatic(method) && method.getParameterTypes().isEmpty()
                && method.getReturnType().equals(linkSource.getType())).getName());
        hook(REPOSITORY, primaryConstructor(repository, "Link repository constructor"));
    }

    /** request(ids, flags..., continuation): the runtime leaves every flag off, however many there are. */
    private static boolean isFlaggedRequest(Method method) {
        List<String> types = RedditDexModel.parameters(method);
        return types.size() > 2 && types.get(0).equals(ARRAY_LIST) && types.get(types.size() - 1).equals(STATE)
            && Collections.frequency(types, "Z") == types.size() - 2;
    }

    private Method stateConstructor(String type) {
        return only(named(type), RedditNames.binaryName(type) + " constructor",
            method -> method.getName().equals("<init>") && method.getParameterTypes().size() == 2);
    }

    /** The only constructor that initializes fields itself instead of delegating to another one. */
    private Method primaryConstructor(ClassDef owner, String contract) {
        return only(owner, contract, method -> {
            if (!method.getName().equals("<init>")) return false;
            for (Instruction instruction : RedditDexModel.instructions(method)) {
                MethodReference call = RedditDexModel.call(instruction);
                if (call != null && call.getName().equals("<init>") && call.getDefiningClass().equals(owner.getType())) return false;
            }
            return true;
        });
    }

    private ClassDef feedElement;

    private void feedModels() {
        ClassDef section = data(RedditContentFilterPatch.FEED_POST_SECTION, "FeedPostSection",
            "linkId=a", "sections=b", "uniqueId=c", "identifier=d");
        ClassDef flairs = data("Lh750;", "PostFlairsElement", "linkId", "uniqueId", "promoted", "identifier", "flairs=i");
        ClassDef flairSection = data("Li750;", "PostFlairsSection", "feedElement=a");
        ClassDef badge = data("Lk550;", "PostFlairFeedPresentationModel", "text", "richText", "id", "subredditName",
            "subredditId", "textColor", "backgroundColor", "apiText", "tooltipText");
        ClassDef titleSection = data("Lm3k;", "FeedPostTitleSection", "data=a");
        ClassDef title = data("Lpg60;", "PostTitleElement", "linkId", "title=i");
        ClassDef header = data("Ldxw;", "MetadataHeaderElement", "linkId", "details=m", "subredditId=s", "subredditIdentifier=t");
        ClassDef headerSection = data("Lcom/reddit/feeds/impl/ui/composables/a;", "MetadataHeaderSection", "data=a");
        ClassDef thumbnailTitle = data("Ltg60;", "PostTitleWithThumbnailSection", "linkId", "title=b");
        ClassDef linkedTitle = data("Lbkm0;", "TitleWithLinkedPreviewSection", "linkId", "title=b");
        require(fieldType(headerSection, "MetadataHeaderSection", "data").equals(header.getType())
            && fieldType(titleSection, "FeedPostTitleSection", "data").equals(title.getType())
            && fieldType(flairSection, "PostFlairsSection", "feedElement").equals(flairs.getType()), "feed section models");

        String identifier = fieldType(section, "FeedPostSection", "identifier");
        String list = fieldType(section, "FeedPostSection", "sections");
        require(isInterface(list) && dex.interfaces(list).contains(LIST), "immutable list type");
        require(identifier.equals(fieldType(flairs, "PostFlairsElement", "identifier"))
            && list.equals(fieldType(flairs, "PostFlairsElement", "flairs")), "PostFlairsElement types");
        names.type("Laa50;", identifier);
        names.type("Lwrq;", list);
        constructor(flairs, "PostFlairsElement", Arrays.asList(STRING, STRING, "Z", identifier, list),
            "linkId", "uniqueId", "promoted", "identifier", "flairs");
        constructor(badge, "PostFlairFeedPresentationModel", strings(9), "text", "richText", "id", "subredditName",
            "subredditId", "textColor", "backgroundColor", "apiText", "tooltipText");
        constructor(flairSection, "PostFlairsSection", Collections.singletonList(flairs.getType()), "feedElement");

        // FeedSection is the one interface shared by every section model.
        Set<String> shared = new LinkedHashSet<>(dex.interfaces(section.getType()));
        for (ClassDef type : Arrays.asList(flairSection, titleSection, headerSection, thumbnailTitle, linkedTitle))
            shared.retainAll(dex.interfaces(type.getType()));
        shared.removeIf(type -> dex.get(type) == null);
        names.type(RedditContentFilterPatch.FEED_SECTION, one(shared, "FeedSection interface"));

        // Section types whose text is only recorded for diagnostics.
        for (String[] optional : new String[][] { { "Lknl;", "GallerySection" }, { "Lz2k;", "FeedPostScoreActionBarRedesignSection" },
                { "Lve70;", "PreviewTextSection" }, { "Lboq;", "ImageSection" } }) {
            List<ClassDef> matches = dex.labelled(optional[1], "data");
            if (matches.size() == 1) names.type(optional[0], matches.get(0).getType());
        }

        feedElement = named(flairs.getSuperclass());
        names.type("Lgvj;", feedElement.getType());
        for (ClassDef type : Arrays.asList(title, header))
            require(feedElement.getType().equals(type.getSuperclass()), "FeedElement base class");
        // The base fields are identified by what PostFlairsElement passes to the base constructor.
        List<String> passed = baseFields(flairs, "PostFlairsElement", "linkId", "uniqueId");
        names.member("Lgvj;", "a", passed.get(0));
        names.member("Lgvj;", "b", passed.get(1));
        only(feedElement, "FeedElement.getLinkId", method -> method.getName().equals("getLinkId")
            && method.getParameterTypes().isEmpty() && method.getReturnType().equals(STRING));
    }

    private List<String> baseFields(ClassDef type, String kotlinName, String... properties) {
        Map<String, String> found = dex.properties(type, kotlinName);
        Method constructor = primaryConstructor(type, kotlinName + " constructor");
        List<String> own = dex.constructorFields(constructor), result = new ArrayList<>();
        dex.trace(constructor, new RedditDexModel.Listener() {
            @Override void call(MethodReference method, List<RedditDexModel.Value> arguments, RedditDexModel.Value ignored) {
                if (!method.getName().equals("<init>") || !method.getDefiningClass().equals(type.getSuperclass())) return;
                Method base = dex.find(method);
                if (base == null || !result.isEmpty()) return;
                List<String> stored = dex.constructorFields(base);
                for (String property : properties) for (int i = 1; i < arguments.size(); i++) {
                    RedditDexModel.Value value = arguments.get(i);
                    if (value.kind == RedditDexModel.Kind.PARAMETER && found.get(property).equals(own.get(value.index))
                        && stored.get(i - 1) != null) result.add(stored.get(i - 1));
                }
            }
        });
        require(result.size() == properties.length, kotlinName + " base properties");
        return result;
    }

    private void previewElement() {
        String preview = "PostPreviewFeedElement";
        List<ClassDef> layouts = dex.labelled(preview, "linkId", "identifier", "layout");
        ClassDef element = one(dex.labelled(preview, "linkId", "identifier"), preview);
        boolean nested = layouts.size() == 1;
        Map<String, String> found = dex.properties(element, preview);
        // Exactly one of the two known designs: flairs inside a layout object, or directly in the element.
        require(nested != found.containsKey("postFlairsElement"), preview + " flair layout");
        names.type("Lnv50;", element.getType());
        names.member("Lnv50;", "h", found.get("identifier"));
        require(names.type("Laa50;").equals(fieldType(element, preview, "identifier")), preview + ".identifier");
        String flairType = names.type("Lh750;"), layoutType = null;
        if (nested) {
            names.member("Lnv50;", "l", found.get("layout"));
            layoutType = fieldType(element, preview, "layout");
            String layout = layoutType;
            ClassDef layoutOwner = named(layout);
            require(isInterface(layout), "preview layout interface");
            ClassDef card = one(implementing(dex.labelled("Card", "metadataHeaderElement", "postFlairsElement", "body"), layout),
                "card preview layout");
            ClassDef classic = one(implementing(dex.labelled("Classic", "classicPostElement"), layout), "classic preview layout");
            Map<String, String> cardFields = dex.properties(card, "Card");
            names.type("Lzy50;", card.getType());
            names.member("Lzy50;", "a", cardFields.get("metadataHeaderElement"));
            names.member("Lzy50;", "b", cardFields.get("postFlairsElement"));
            names.member("Lzy50;", "c", cardFields.get("body"));
            names.type("Lut50;", fieldType(card, "Card", "body"));
            constructor(card, "Card", Arrays.asList(names.type("Ldxw;"), flairType, names.type("Lut50;")),
                "metadataHeaderElement", "postFlairsElement", "body");
            names.type("Laz50;", classic.getType());
            names.member("Laz50;", "a", dex.properties(classic, "Classic").get("classicPostElement"));
            classicPost();
            require(fieldType(classic, "Classic", "classicPostElement").equals(names.type(RedditContentFilterPatch.CLASSIC_POST)),
                "classic preview post");
            names.type("Lbz50;", layout);
            List<Method> children = new ArrayList<>();
            for (Method method : layoutOwner.getMethods())
                if (method.getParameterTypes().isEmpty() && method.getReturnType().equals(LIST)) children.add(method);
            String name = one(children, "preview layout children").getName();
            names.member("Lbz50;", "b", name);
        } else {
            require(fieldType(element, preview, "postFlairsElement").equals(flairType), preview + ".postFlairsElement");
            names.member("Lnv50;", "@flairs", found.get("postFlairsElement"));
        }
        previewContent(element, found, layoutType);
        previewReader(element, nested);
    }

    private List<ClassDef> implementing(List<ClassDef> candidates, String type) {
        List<ClassDef> result = new ArrayList<>();
        for (ClassDef candidate : candidates) if (candidate.getInterfaces().contains(type)) result.add(candidate);
        return result;
    }

    /** The content list must be built from element children in a known order, which the runtime repeats. */
    private void previewContent(ClassDef element, Map<String, String> found, String layoutType) {
        Method constructor = primaryConstructor(element, "PostPreviewFeedElement constructor");
        List<String> own = dex.constructorFields(constructor);
        List<String> children = new ArrayList<>(), content = new ArrayList<>();
        MethodReference[] factory = new MethodReference[1];
        RedditDexModel.Value[] built = new RedditDexModel.Value[1];
        dex.trace(constructor, new RedditDexModel.Listener() {
            private void child(RedditDexModel.Value value) {
                if (factory[0] == null) children.add(value.kind == RedditDexModel.Kind.PARAMETER ? own.get(value.index) : null);
            }
            @Override void array(RedditDexModel.Value array, RedditDexModel.Value value) { child(value); }
            @Override void call(MethodReference method, List<RedditDexModel.Value> arguments, RedditDexModel.Value result) {
                if (factory[0] != null) return;
                List<String> types = RedditDexModel.parameters(method);
                if (types.equals(Collections.singletonList("Ljava/lang/Iterable;")) && method.getReturnType().equals(names.type("Lwrq;"))) {
                    factory[0] = method; built[0] = result;
                } else if (types.equals(Collections.singletonList(OBJECT)) && method.getReturnType().equals(LIST)) child(arguments.get(0));
                else if (method.getDefiningClass().equals(layoutType) && method.getReturnType().equals(LIST)
                    && arguments.get(0).kind == RedditDexModel.Kind.PARAMETER
                    && found.get("layout").equals(own.get(arguments.get(0).index))) children.add(LAYOUT_CHILDREN);
            }
            @Override void store(RedditDexModel.Value target, FieldReference field, RedditDexModel.Value value) {
                if (built[0] != null && value == built[0] && target.kind == RedditDexModel.Kind.THIS) content.add(field.getName());
            }
        });
        require(factory[0] != null && content.size() == 1, "PostPreviewFeedElement content list");
        require(!children.contains(null) && new HashSet<>(children).size() == children.size(), "PostPreviewFeedElement children");
        require(children.contains(LAYOUT_CHILDREN) == (layoutType != null), "PostPreviewFeedElement layout children");
        // Everything the element declares between its context and its ad link is rendered content.
        Set<String> expected = new LinkedHashSet<>();
        for (Map.Entry<String, String> property : found.entrySet()) if (property.getKey().endsWith("Element")) expected.add(property.getValue());
        Set<String> actual = new LinkedHashSet<>(children);
        actual.remove(LAYOUT_CHILDREN);
        require(actual.equals(expected), "PostPreviewFeedElement child properties");
        names.member("Lnv50;", "z", content.get(0));
        names.list("previewChildren", children);

        Method compact = dex.find(factory[0]);
        require(compact != null && RedditDexModel.isStatic(compact), "immutable list copy");
        names.helper("Ldxo;", "Y", compact.getDefiningClass(), compact.getName());
        // persistentListOf(vararg) returns the persistent list, a subtype of the immutable one.
        Method listOf = one(dex.methods(method -> RedditDexModel.isStatic(method) && method.getImplementation() != null
            && hasParameters(method, "[Ljava/lang/Object;") && isInterface(method.getReturnType())
            && dex.interfaces(method.getReturnType()).contains(names.type("Lwrq;"))), "persistentListOf");
        names.helper("Ldxo;", "K", listOf.getDefiningClass(), listOf.getName());
        names.type("Ls830;", listOf.getReturnType());
    }

    /** The section mapper must read the flairs from where the runtime puts them. */
    private void previewReader(ClassDef element, boolean nested) {
        String owner = nested ? names.type("Lzy50;") : element.getType();
        String name = nested ? names.member("Lzy50;", "b") : names.member("Lnv50;", "@flairs");
        String section = names.type(RedditContentFilterPatch.FEED_SECTION);
        int readers = 0;
        for (Method method : dex.methods(method -> method.getReturnType().equals(section) && method.getImplementation() != null
                && RedditDexModel.parameters(method).contains(feedElement.getType())))
            for (Instruction instruction : RedditDexModel.instructions(method)) {
                FieldReference field = RedditDexModel.field(instruction);
                if (field != null && instruction.getOpcode() == Opcode.IGET_OBJECT && field.getDefiningClass().equals(owner)
                    && field.getName().equals(name)) { readers++; break; }
            }
        require(readers > 0, "the preview renderer's flair read");
    }

    private void feedHooks() {
        String feedType = "Lcom/reddit/feeds/data/FeedType;", section = names.type(RedditContentFilterPatch.FEED_SECTION);
        Method elements = one(dex.methods(method -> hasParameters(method, feedType, LIST, LIST)
            && !RedditDexModel.isStatic(method) && method.getImplementation() != null
            && method.getReturnType().equals("Lkotlin/Pair;")), "common feed-element processor");
        names.type(RedditContentFilterPatch.FEED_ELEMENT_PROCESSOR, elements.getDefiningClass());
        hook(FEED_ELEMENTS, elements);

        Method sections = one(dex.methods(method -> method.getReturnType().equals(section) && method.getImplementation() != null
            && creates(method, names.type(RedditContentFilterPatch.FEED_POST_SECTION))), "FeedPostSection mapper");
        List<String> parameters = RedditDexModel.parameters(sections);
        require(!parameters.isEmpty() && parameters.get(parameters.size() - 1).equals(feedElement.getType()), "FeedPostSection mapper source");
        names.type(RedditContentFilterPatch.FEED_SECTION_MAPPER, sections.getDefiningClass());
        hook(FEED_SECTIONS, sections);

        String cardState = "Lcom/reddit/feeds/impl/data/mapper/link/LinkCardPostElementExtKt$getCardPostElement$1;";
        named(cardState);
        Method card = one(dex.methods(method -> RedditDexModel.isStatic(method) && method.getImplementation() != null
            && firstParameter(method, RedditContentFilterPatch.LINK) && creates(method, cardState)), "card Link mapper");
        Method any = one(dex.methods(method -> RedditDexModel.isStatic(method) && method.getImplementation() != null
            && RedditDexModel.parameters(method).size() > 2 && firstParameter(method, RedditContentFilterPatch.LINK)
            && RedditDexModel.parameters(method).get(1).equals("Lcom/reddit/type/FeedLayout;") && calls(method, card)), "Link mapper");
        names.type(RedditContentFilterPatch.FEED_LINK_MAPPER, card.getDefiningClass());
        names.type(RedditContentFilterPatch.FEED_LINK_ALTERNATE_MAPPER, any.getDefiningClass());
        hook(FEED_LINK_MAPPERS, card, any);
    }

    private static boolean firstParameter(Method method, String type) {
        return !method.getParameterTypes().isEmpty() && type.contentEquals(method.getParameterTypes().get(0));
    }

    private boolean classicResolved;

    private void classicPost() {
        if (classicResolved) return;
        classicResolved = true;
        ClassDef classic = data(RedditContentFilterPatch.CLASSIC_POST, "ClassicPostElement",
            "linkId=e", "subredditName=k", "title=q", "flairs=t");
        require(fieldType(classic, "ClassicPostElement", "flairs").equals(names.type("Lh750;")), "ClassicPostElement.flairs");
        require(feedElement.getType().equals(classic.getSuperclass()), "ClassicPostElement base class");
    }

    // ---- Content filters and the subreddit flair row

    private void contentFilters() {
        ClassDef listing = named(RedditContentFilterPatch.LISTING);
        hook(LISTING_GETTER, only(listing, "Listing.getChildren", method -> method.getName().equals("getChildren")
            && method.getParameterTypes().isEmpty() && method.getReturnType().equals(LIST)));
        ClassDef subreddit = named(RedditContentFilterPatch.SUBREDDIT);
        hook(SUBREDDIT_CONSTRUCTOR, only(subreddit, "Subreddit constructor storing flairs", method ->
            method.getName().equals("<init>") && storesField(method, RedditContentFilterPatch.SUBREDDIT, "flairs")));
        for (String getter : Arrays.asList("getDisplayName", "getFlairs"))
            only(subreddit, "Subreddit." + getter, method -> method.getName().equals(getter) && method.getParameterTypes().isEmpty());
        flairRequest();
        subredditScreen();
        channelModels();
        clickableModifiers();
        flairChips();
        postMappers();
        classicPosts();
    }

    private void flairRequest() {
        ClassDef flairSource = stateOwner("Lcom/reddit/flair/impl/data/source/remote/RemoteGqlFlairDataSource$", "RemoteGqlFlairDataSource");
        ClassDef subredditSource = stateOwner("Lcom/reddit/data/remote/RedditRemoteGqlSubredditDataSource$", "RedditRemoteGqlSubredditDataSource");
        names.type(RedditContentFilterPatch.FLAIR_SOURCE, flairSource.getType());
        names.type(RedditContentFilterPatch.SUBREDDIT_SOURCE, subredditSource.getType());

        // GraphQlClient: the flair source's only field type with the generic execute request.
        List<Field> clients = new ArrayList<>();
        for (Field field : flairSource.getFields()) if (isInterface(field.getType()) && request(named(field.getType()), false) != null) clients.add(field);
        Field client = one(clients, "flair source GraphQL client");
        names.type("Lh9p;", client.getType());
        names.member(RedditContentFilterPatch.FLAIR_SOURCE, "c", client.getName());
        Method request = request(named(client.getType()), true);
        names.member("Lh9p;", "e", request.getName());
        names.type("Lmc20;", RedditDexModel.parameters(request).get(1));

        List<Field> subredditClients = new ArrayList<>();
        for (Field field : subredditSource.getFields()) if (!AccessFlags.STATIC.isSet(field.getAccessFlags())
            && (field.getType().equals(client.getType()) || isInterface(field.getType())
                && dex.interfaces(field.getType()).contains(client.getType()))) subredditClients.add(field);
        Field subredditClient = one(subredditClients, "subreddit source GraphQL client");
        names.type("Ljd7;", subredditClient.getType());
        names.member(RedditContentFilterPatch.SUBREDDIT_SOURCE, "j", subredditClient.getName());
        hook(FLAIR_SOURCE, primaryConstructor(flairSource, "flair source constructor"));
        hook(SUBREDDIT_SOURCE, primaryConstructor(subredditSource, "subreddit source constructor"));

        ClassDef query = data("Lxsm;", "GetFlairsQuery", "subredditName");
        constructor(query, "GetFlairsQuery", strings(1), "subredditName");
        require(dex.interfaces(query.getType()).contains(names.type("Lmc20;")), "GetFlairsQuery operation type");

        // The native caller of this query shows how its response is read.
        Set<String> used = new LinkedHashSet<>();
        Set<String> holders = new LinkedHashSet<>();
        List<Method> callers = new ArrayList<>();
        for (Method method : flairSource.getMethods()) if (method.getImplementation() != null && creates(method, query.getType())) callers.add(method);
        require(!callers.isEmpty(), "native GetFlairsQuery request");
        for (Method method : callers) for (Instruction instruction : RedditDexModel.instructions(method)) {
            if (instruction.getOpcode() == Opcode.CHECK_CAST) used.add(((ReferenceInstruction) instruction).getReference().toString());
            FieldReference field = RedditDexModel.field(instruction);
            if (field != null) used.add(field.getDefiningClass());
        }
        String data = response("Ltsm;", used, "Data", "subredditInfoByName=a");
        String info = response("Lwsm;", used, "SubredditInfoByName", "onSubreddit=b");
        String onSubreddit = response("Lusm;", used, "OnSubreddit", "postFlairTemplates=a");
        response("Lvsm;", used, "PostFlairTemplate", "text=c", "textColor=d", "backgroundColor=f");
        require(fieldType(named(data), "Data", "subredditInfoByName").equals(info)
            && fieldType(named(info), "SubredditInfoByName", "onSubreddit").equals(onSubreddit), "GetFlairsQuery response chain");
        for (Method method : callers) {
            FieldReference previous = null;
            for (Instruction instruction : RedditDexModel.instructions(method)) {
                if (previous != null && instruction.getOpcode() == Opcode.CHECK_CAST
                    && ((ReferenceInstruction) instruction).getReference().toString().equals(data))
                    holders.add(previous.getDefiningClass() + "->" + previous.getName());
                FieldReference field = RedditDexModel.field(instruction);
                previous = field != null && instruction.getOpcode() == Opcode.IGET_OBJECT && field.getType().equals(OBJECT) ? field : null;
            }
        }
        String[] holder = one(holders, "GraphQL success value").split("->");
        names.type("Lrbl0;", holder[0]);
        names.member("Lrbl0;", "a", holder[1]);
    }

    /** The request with default arguments, or the interface method behind it. */
    private Method request(ClassDef client, boolean required) {
        List<Method> matches = new ArrayList<>();
        for (Method method : client.getMethods()) {
            List<String> types = RedditDexModel.parameters(method);
            // The runtime passes nulls and a mask for exactly this list of optional arguments.
            if (RedditDexModel.isStatic(method) && types.size() == 12 && types.get(0).equals(client.getType())
                && types.subList(2, 6).equals(Arrays.asList("Ljava/util/Map;", "Lcom/reddit/network/common/RetryAlgo;",
                    "Ljava/util/Set;", "Lcom/reddit/graphql/FetchPolicy;"))
                && types.subList(8, 12).equals(Arrays.asList("Lcom/reddit/network/orchestrator/RequestSchedulerPriority;",
                    "Lcom/reddit/network/orchestrator/DeferPolicy;", names.type("Lr7d;"), "I"))
                && method.getReturnType().equals(OBJECT) && executes(method, client.getType())) matches.add(method);
        }
        if (!required && matches.isEmpty()) return null;
        return one(matches, "GraphQL request method");
    }

    private static boolean executes(Method method, String client) {
        for (Instruction instruction : RedditDexModel.instructions(method)) {
            MethodReference call = RedditDexModel.call(instruction);
            if (call != null && call.getName().equals("execute") && call.getDefiningClass().equals(client)) return true;
        }
        return false;
    }

    private String response(String canonical, Set<String> used, String name, String... pairs) {
        String[] properties = new String[pairs.length];
        for (int i = 0; i < pairs.length; i++) properties[i] = pairs[i].split("=")[0];
        List<ClassDef> matches = new ArrayList<>();
        for (ClassDef type : dex.labelled(name, properties)) if (used.contains(type.getType())) matches.add(type);
        ClassDef result = one(matches, "GetFlairsQuery " + name);
        names.type(canonical, result.getType());
        for (String pair : pairs) names.member(canonical, pair.split("=")[1], dex.properties(result, name).get(pair.split("=")[0]));
        return result.getType();
    }

    private void subredditScreen() {
        ClassDef header = named(RedditContentFilterPatch.SUBREDDIT_HEADER_VIEW);
        hook(HEADER, only(header, "subreddit header update", method -> method.getReturnType().equals("V")
            && !RedditDexModel.isStatic(method) && hasParameters(method, HEADER_MODEL)));
        require(dex.extendsClass(header.getType(), "Landroid/widget/FrameLayout;"), "SubredditHeaderView as FrameLayout");
        data(HEADER_MODEL, "SubredditHeaderPresentationModel", "displayNamePrefixed=b");

        ClassDef screen = named(FEED_SCREEN);
        names.type(FEED_SCREEN, FEED_SCREEN);
        names.member(FEED_SCREEN, "I5", only(screen, "SubredditFeedScreen name", method -> {
            if (!method.getParameterTypes().isEmpty() || !method.getReturnType().equals(STRING) || RedditDexModel.isStatic(method)) return false;
            List<String> read = new ArrayList<>();
            for (Instruction instruction : RedditDexModel.instructions(method))
                if (RedditDexModel.string(instruction) != null) read.add(RedditDexModel.string(instruction));
            return read.equals(Collections.singletonList("subredditName"));
        }).getName());

        List<ClassDef> lambdas = new ArrayList<>();
        for (ClassDef type : dex.classes.values()) {
            List<Field> fields = new ArrayList<>();
            for (Field field : type.getFields()) if (!AccessFlags.STATIC.isSet(field.getAccessFlags())) fields.add(field);
            if (type.getInterfaces().contains(FUNCTION2) && fields.size() == 1 && fields.get(0).getType().equals(FEED_SCREEN)) lambdas.add(type);
        }
        ClassDef lambda = one(lambdas, "subreddit feed composable");
        names.type(RedditContentFilterPatch.SUBREDDIT_FEED_LAMBDA, lambda.getType());
        for (Field field : lambda.getFields()) if (field.getType().equals(FEED_SCREEN))
            names.member(RedditContentFilterPatch.SUBREDDIT_FEED_LAMBDA, "a", field.getName());
        hook(SCREEN, lambdaBody(lambda, "subreddit feed composable body"));
    }

    private Method lambdaBody(ClassDef owner, String contract) {
        return only(owner, contract, method -> method.getName().equals("invoke") && hasParameters(method, OBJECT, OBJECT)
            && method.getReturnType().equals(OBJECT));
    }

    private void channelModels() {
        ClassDef channel = data("Lbck0;", "PostChannel", "subredditName=a", "id=b", "label=c",
            "isRestricted", "unreadState", "mentionsCount", "permalink", "richtext");
        String status = fieldType(channel, "PostChannel", "unreadState");
        require(isInterface(status), "channel unread state");
        names.type("Lgao0;", status);
        constructor(channel, "PostChannel", Arrays.asList(STRING, STRING, STRING, "Z", status, "I", STRING, LIST), "subredditName",
            "id", "label", "isRestricted", "unreadState", "mentionsCount", "permalink", "richtext");

        // The state that PostChannel itself resets to is the neutral one.
        String unread = dex.properties(channel, "PostChannel").get("unreadState");
        Set<String> defaults = new LinkedHashSet<>();
        for (Method method : channel.getMethods()) {
            if (method.getName().equals("<init>") || !method.getParameterTypes().isEmpty()) continue;
            FieldReference constant = null;
            for (Instruction instruction : RedditDexModel.instructions(method)) {
                FieldReference field = RedditDexModel.field(instruction);
                if (instruction.getOpcode() == Opcode.SGET_OBJECT) constant = field;
                else if (field != null && instruction.getOpcode() == Opcode.IPUT_OBJECT && field.getName().equals(unread)
                    && field.getDefiningClass().equals(channel.getType()) && constant != null)
                    defaults.add(constant.getDefiningClass() + "->" + constant.getName());
            }
        }
        String[] neutral = one(defaults, "neutral channel state").split("->");
        require(dex.interfaces(neutral[0]).contains(status), "neutral channel state type");
        names.type("Lq4q;", neutral[0]);
        names.member("Lq4q;", "r0", neutral[1]);

        // SubredditChannel: the interface with getId/getLabel shared by PostChannel and Feed.
        Set<String> parents = new LinkedHashSet<>();
        for (String type : dex.interfaces(channel.getType())) {
            ClassDef parent = dex.get(type);
            if (parent == null) continue;
            Set<String> getters = new HashSet<>();
            for (Method method : parent.getMethods()) if (method.getParameterTypes().isEmpty()) getters.add(method.getName());
            if (getters.contains("getId") && getters.contains("getLabel")) parents.add(type);
        }
        List<ClassDef> feeds = new ArrayList<>();
        for (ClassDef type : dex.labelled("Feed", "id", "label")) for (String parent : type.getInterfaces()) if (parents.contains(parent)) {
            feeds.add(type);
            parents.retainAll(Collections.singleton(parent));
        }
        names.type("Ldck0;", one(feeds, "Feed channel").getType());
        names.type("Leck0;", one(parents, "SubredditChannel interface"));
    }

    private Method clickable;

    private void clickableModifiers() {
        // Modifier.clickable(interaction, indication, enabled, label, role, onClick) and combinedClickable.
        List<Method> pairs = new ArrayList<>(), combined = new ArrayList<>();
        for (Method method : dex.methods(method -> RedditDexModel.isStatic(method) && method.getImplementation() != null && isClickable(method))) {
            List<String> types = RedditDexModel.parameters(method);
            String modifier = types.get(0), role = types.get(5);
            for (Method sibling : named(method.getDefiningClass()).getMethods())
                if (RedditDexModel.isStatic(sibling) && sibling.getReturnType().equals(modifier) && hasParameters(sibling, modifier,
                    types.get(1), types.get(2), "Z", STRING, role, STRING, FUNCTION0, FUNCTION0, "I")) { pairs.add(method); combined.add(sibling); }
        }
        clickable = one(pairs, "clickable modifier");
        names.type(RedditContentFilterPatch.CLICKABLE, clickable.getDefiningClass());
        names.type(RedditContentFilterPatch.MODIFIER, clickable.getReturnType());
        names.member(RedditContentFilterPatch.CLICKABLE, "a", clickable.getName());
        names.member(RedditContentFilterPatch.CLICKABLE, "d", combined.get(0).getName());
        // The runtime looks both up by name and parameter count.
        for (Method method : Arrays.asList(clickable, combined.get(0))) only(named(clickable.getDefiningClass()), "distinct clickable overload",
            other -> other.getName().equals(method.getName()) && other.getParameterTypes().size() == method.getParameterTypes().size());

        List<Method> render = new ArrayList<>();
        for (Method method : named(names.type(RedditContentFilterPatch.FEED_SECTION)).getMethods())
            if (method.getReturnType().equals("V") && method.getParameterTypes().size() == 3 && "I".contentEquals(method.getParameterTypes().get(2)))
                render.add(method);
        String composer = RedditDexModel.parameters(one(render, "FeedSection content")).get(1);
        require(isInterface(composer), "Compose Composer");
        names.type(RedditContentFilterPatch.COMPOSER, composer);
    }

    private boolean isClickable(Method method) {
        List<String> types = RedditDexModel.parameters(method);
        if (types.size() != 7 || !types.get(3).equals("Z") || !types.get(4).equals(STRING) || !types.get(6).equals(FUNCTION0)
            || !types.get(0).equals(method.getReturnType()) || !isInterface(types.get(0)) || !isInterface(types.get(1))
            || !isInterface(types.get(2))) return false;
        ClassDef role = dex.get(types.get(5));
        if (role == null) return false;
        Set<String> text = new HashSet<>();
        for (Method candidate : role.getMethods()) if (candidate.getName().equals("toString"))
            for (Instruction instruction : RedditDexModel.instructions(candidate)) text.add(String.valueOf(RedditDexModel.string(instruction)));
        return text.containsAll(Arrays.asList("Button", "Checkbox", "RadioButton", "Tab"));
    }

    private void flairChips() {
        ClassDef custom = one(dex.labelled("LegacyCustom", "color", "onLightBackground"), "LegacyCustom chip palette");
        constructor(custom, "LegacyCustom", Arrays.asList("J", FUNCTION1), "color", "onLightBackground");
        ClassDef palette = named(custom.getSuperclass());
        names.type("Lrkk;", custom.getType());
        names.type(RedditContentFilterPatch.CHIP_PALETTE, palette.getType());
        String composer = names.type(RedditContentFilterPatch.COMPOSER), channel = names.type("Leck0;");
        List<Field> bordered = new ArrayList<>();
        for (ClassDef type : dex.classes.values()) if (palette.getType().equals(type.getSuperclass()) && "Bordered".equals(dex.text(type)))
            for (Field field : type.getFields()) if (field.getType().equals(type.getType())) bordered.add(field);
        Field standard = one(bordered, "Bordered chip palette");
        names.type("Lpkk;", standard.getDefiningClass());
        names.member("Lpkk;", "l", standard.getName());

        Method chip = one(dex.methods(method -> RedditDexModel.isStatic(method) && method.getReturnType().equals("V")
            && method.getImplementation() != null && firstParameter(method, channel)
            && RedditDexModel.parameters(method).contains(composer) && reads(method, standard)), "subreddit flair chip");
        names.type(RedditContentFilterPatch.FLAIR_CHIP, chip.getDefiningClass());
        hook(FLAIR_CHIP, chip);

        // The chip's own click lambda captures the channel.
        Set<String> clicks = new LinkedHashSet<>();
        for (Instruction instruction : RedditDexModel.instructions(chip)) {
            MethodReference call = RedditDexModel.call(instruction);
            if (call == null || !call.getName().equals("<init>") || !RedditDexModel.parameters(call).contains(channel)
                || !dex.interfaces(call.getDefiningClass()).contains(FUNCTION0)) continue;
            Method constructor = dex.find(call);
            require(constructor != null, "flair click constructor");
            String stored = dex.constructorFields(constructor).get(RedditDexModel.parameters(call).indexOf(channel));
            require(stored != null, "flair click channel");
            clicks.add(call.getDefiningClass() + "->" + stored);
        }
        String[] click = one(clicks, "flair click callback").split("->");
        names.type(RedditContentFilterPatch.CHIP_CLICK, click[0]);
        names.member(RedditContentFilterPatch.CHIP_CLICK, "e", click[1]);

        // The filter chip called by it builds the lambda that applies the palette and the click.
        Set<String> bodies = new LinkedHashSet<>();
        for (Instruction instruction : RedditDexModel.instructions(chip)) {
            MethodReference call = RedditDexModel.call(instruction);
            if (call == null || !RedditDexModel.parameters(call).contains(palette.getType())) continue;
            Method filterChip = dex.find(call);
            if (filterChip == null) continue;
            for (Instruction inner : RedditDexModel.instructions(filterChip)) {
                MethodReference created = RedditDexModel.call(inner);
                if (created == null || !created.getName().equals("<init>") || !RedditDexModel.parameters(created).contains(palette.getType())
                    || !dex.interfaces(created.getDefiningClass()).contains(FUNCTION2)) continue;
                int uses = 0;
                for (Instruction body : RedditDexModel.instructions(lambdaBody(named(created.getDefiningClass()), "filter chip lambda body"))) {
                    MethodReference target = RedditDexModel.call(body);
                    if (target != null && RedditDexModel.key(target).equals(RedditDexModel.key(clickable))) uses++;
                }
                if (uses == 1) bodies.add(created.getDefiningClass());
            }
        }
        ClassDef body = named(one(bodies, "filter chip lambda"));
        names.type(RedditContentFilterPatch.FILTER_CHIP_LAMBDA, body.getType());
        Method bodyMethod = lambdaBody(body, "filter chip lambda body");
        hook(CHIP_LAMBDA, bodyMethod);

        // First palette provider: the content color, which the chip lambda reads itself.
        Method paletteConstructor = only(palette, "chip palette constructor", method -> method.getName().equals("<init>"));
        String content = dex.constructorFields(paletteConstructor).isEmpty() ? null : dex.constructorFields(paletteConstructor).get(0);
        String first = null;
        for (Instruction instruction : RedditDexModel.instructions(bodyMethod)) {
            FieldReference field = RedditDexModel.field(instruction);
            if (field != null && field.getDefiningClass().equals(palette.getType())) { first = field.getName(); break; }
        }
        require(content != null && content.equals(first), "chip palette content color");
        names.member(RedditContentFilterPatch.CHIP_PALETTE, "a", content);

        List<ClassDef> rows = new ArrayList<>();
        for (ClassDef type : dex.classes.values()) if (type.getInterfaces().contains(FUNCTION2))
            for (Method method : type.getMethods()) if (method.getName().equals("invoke") && hasParameters(method, OBJECT, OBJECT)) {
                boolean options = false;
                for (Instruction instruction : RedditDexModel.instructions(method)) options |= "feed_options".equals(RedditDexModel.string(instruction));
                if (options && calls(method, chip)) rows.add(type);
            }
        ClassDef row = one(rows, "subreddit flair row");
        names.type(RedditContentFilterPatch.FLAIR_ROW, row.getType());
        hook(FLAIR_ROW, lambdaBody(row, "subreddit flair row body"));
    }

    private static boolean reads(Method method, Field wanted) {
        for (Instruction instruction : RedditDexModel.instructions(method)) {
            FieldReference field = RedditDexModel.field(instruction);
            if (field != null && field.getDefiningClass().equals(wanted.getDefiningClass()) && field.getName().equals(wanted.getName())) return true;
        }
        return false;
    }

    private void postMappers() {
        ClassDef cell = data(RedditContentFilterPatch.FEED_POST_CELL, "PostElement", "linkId", "feedElements", "identifier");
        require(feedElement.getType().equals(cell.getSuperclass()), "PostElement base class");
        hook(POST_CELL, primaryConstructor(cell, "PostElement constructor"));

        String group = one(dex.labelled("OnCellGroupFragment", "groupId", "cellGroupFragment"), "OnCellGroupFragment").getType();
        String recommendation = one(dex.labelled("CellGroupRecommendationContext", "name", "typeIdentifier"),
            "CellGroupRecommendationContext").getType();
        String edge = one(dex.labelled("EdgeFragmentContext", "dataSourceType", "feedType"), "EdgeFragmentContext").getType();
        Method home = outermost(dex.methods(method -> method.getImplementation() != null && !RedditDexModel.isStatic(method)
            && method.getReturnType().equals(feedElement.getType()) && hasParameters(method, group, recommendation, edge)), "home post mapper");
        names.type(RedditContentFilterPatch.HOME_POST_MAPPER, home.getDefiningClass());
        hook(HOME_MAPPER, home);
    }

    /** The one method of a wrapper chain that no other candidate calls. */
    private Method outermost(List<Method> candidates, String contract) {
        return one(entries(candidates), contract);
    }

    private List<Method> entries(List<Method> candidates) {
        List<Method> result = new ArrayList<>(candidates);
        result.removeIf(method -> {
            for (Method other : candidates) if (other != method && calls(other, method)) return true;
            return false;
        });
        return result;
    }

    private void classicPosts() {
        classicPost();
        String classic = names.type(RedditContentFilterPatch.CLASSIC_POST), composer = names.type(RedditContentFilterPatch.COMPOSER);
        String context = one(dex.labelled("GqlContext", "linkId", "cellGroupInfo"), "GqlContext").getType();
        String fragment = one(dex.labelled("ClassicCellFragment", "id", "titleCell", "flairCell"), "ClassicCellFragment").getType();
        Method mapper = one(dex.methods(method -> method.getImplementation() != null && method.getReturnType().equals(classic)
            && hasParameters(method, context, fragment) && creates(method, classic)), "ClassicPostElement mapper");
        names.type(RedditContentFilterPatch.CLASSIC_POST_MAPPER, mapper.getDefiningClass());
        hook(CLASSIC_MAPPER, mapper);

        // Every composable drawing a classic post, except those only nested inside another one.
        List<Method> composables = entries(dex.methods(method -> RedditDexModel.isStatic(method) && method.getReturnType().equals("V")
            && method.getImplementation() != null && firstParameter(method, classic) && RedditDexModel.parameters(method).contains(composer)));
        require(!composables.isEmpty(), "classic post composables");
        Set<String> owners = new LinkedHashSet<>();
        for (Method method : composables) owners.add(method.getDefiningClass());
        names.type(RedditContentFilterPatch.CLASSIC_POST_COMPOSABLE, one(owners, "classic post composable owner"));
        hook(CLASSIC_COMPOSABLES, composables.toArray(new Method[0]));
    }
}
