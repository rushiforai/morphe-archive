package app.morphe.extension.shared.patches.toolkit;

/**
 * Fallback symbol tables for legacy Google Photos builds when dynamic
 * patch-time {@link ToolkitBindings} resolution is absent.
 */
public final class ToolkitMappings {

    public static final String SERVICE_LOCATOR_METHOD = "e";
    public static final String[] SERVICE_LOCATOR_CLASSES = {"cdhf", "cbyf", "bzoq", "bxoe"};
    public static final String[] TASK_RUNNER_CLASSES = {"bcpr", "bsyv", "bztw", "cbsq", "cagl", "cant", "bxue"};
    public static final String[] ADD_MEDIA_TO_ALBUM_BUILDER_CLASSES = {"pdd", "orw", "otz", "orn", "ovo", "mtl", "mqw"};
    public static final String[] ADD_MEDIA_TO_ENVELOPE_BUILDER_CLASSES = {"aphh", "apfz", "apjt", "amwa"};
    public static final String[] PRIVATE_ALBUM_REMOVE_CLASSES = {"pcw", "oqm", "osi", "iyo"};

    public static final String[][] MARS_REMOVE_CONFIGS = {
        {"okp", "bcpt", "mo", "tbw", "s"},
        {"oac", "bbuk", "ms", "ssk", "l"},
        {"odi", "bdft", "ms", "stk", "s"},
        {"oax", "bbzi", "ms", "sgz", "n"},
        {"ofl", "bcdu", "ms", "tfb", "p"},
        {"mbj", "azlk", "mu", "rga", "l"}
    };

    public static final String[] MARS_COLLECTION_CLASSES = {"ammr", "alrk", "alsd", "alqt", "alww", "ajhx"};

    public static final String[][] TRASH_FACTORIES = {
        {"bmqw", "b"},
        {"bliu", "b"},
        {"bnew", "b"},
        {"blvo", "b"},
        {"bmcu", "b"},
        {"bjjo", "b"}
    };
    public static final String[] TRASH_COLLECTION_CLASSES = {"bmrd", "bmqw", "blja", "bliu", "bnew", "blvo", "bmcu", "bjjo", "bjjq"};

    public static final String[][] KEYS_COLLECTION_FACTORIES = {
        {"qhs", "f"},
        {"pti", "f"},
        {"pyk", "f"},
        {"pvv", "f"},
        {"pzv", "f"},
        {"num", "f"}
    };
    public static final String[] KEYS_COLLECTION_BUILDERS = {"qhr", "pth", "pyj", "pvu", "pzu", "nul"};

    public static final String[] CORE_MEDIA_LOADER_CLASSES = {"zgu", "yrq", "yul", "yxq", "zap", "wrl"};

    public static final String[][] FEATURES_REQUEST_PAIRS = {
        {"zev", "zex"},
        {"yqd", "yqf"},
        {"wqa", "wqb"},
        {"yta", "ytc"},
        {"yyq", "yyr"}
    };

    public static final String[] DEDUP_KEY_FEATURE_CLASSES = {"acdt", "acds", "abmv", "zon", "zoi", "zog", "zkr"};
    public static final String[] REMOTE_MEDIA_KEY_FEATURE_CLASSES = {"nrm", "nfl", "bams", "bamo", "bamk", "azxs"};
    public static final String[] ACTION_FLUSHER_CLASSES = {"arfq", "arbz", "aqmp", "aqgz", "aqgr", "aokq", "amwa"};
    public static final String[] ARCHIVE_SERVICE_CLASSES = {"shd", "scm", "rvd", "rsr", "psu"};
    public static final String[] ARCHIVE_BUILDER_CLASSES = {"shh", "rsv", "psy"};
    public static final String[] MOVE_TO_TRASH_ACTION_CLASSES = {"bmpy", "bglr", "bfsn", "bfjt", "bjir"};
    public static final String[][] TRASH_FEATURES_FIELDS = {{"neb", "a"}, {"nad", "a"}, {"mzh", "a"}};
    public static final String[] GLIDE_SINGLETON_CLASSES = {"mpa", "mez", "mdm", "mil", "khc", "mgg", "mkp", "kjo"};

    public static final String[][] REMOTE_MEDIA_MODEL_PAIRS = {
        {"anof", "anog"},
        {"amwm", "amwn"},
        {"amsr", "amss"},
        {"amri", "amrj"},
        {"amxw", "amxx"},
        {"akin", "akio"},
        {"aklr", "akls"}
    };

    private ToolkitMappings() {}
}
