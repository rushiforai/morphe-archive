package android.content;

public final class ComponentName {
    private final String pkg;
    private final String cls;

    public ComponentName(Context pkg, Class<?> cls) {
        this.pkg = pkg != null ? pkg.getPackageName() : "";
        this.cls = cls != null ? cls.getName() : "";
    }

    public String getPackageName() { return pkg; }
    public String getClassName() { return cls; }
}
