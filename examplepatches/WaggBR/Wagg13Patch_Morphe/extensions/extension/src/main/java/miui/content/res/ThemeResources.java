package miui.content.res;

public class ThemeResources {
    public static final String THEME_MAGIC_PATH = "/data/system/theme_magic/";

    private static final ThemeResourcesSystem SYSTEM = new ThemeResourcesSystem();

    public static ThemeResourcesSystem getSystem() {
        return SYSTEM;
    }
}
