import dalvik.system.DexFile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipFile;

/**
 * Local Premium features: runs the real profile getter and profile mapper on Android, without an account or network
 * requests, with free and paid fixtures and absent subscription metadata. The getter is the one the patch
 * recorded; the mapper, which no patch touches, is found by its signature.
 */
public final class PremiumProbe {
    private static final String PROFILE = "com.rumble.network.dto.profile.";

    public static void main(String[] args) {
        ProbeSupport.run("free/paid profile flags and entity mapping; unrelated state preserved", PremiumProbe::run);
    }

    private static void run() throws Exception {
        Class<?> profileClass = Class.forName(PROFILE + "UserProfile");
        Object profile = ProbeSupport.allocate(profileClass);
        ProbeSupport.set(profile, "email", "test@example.invalid");
        ProbeSupport.set(profile, "apiKey", "test-only");

        Object age = ProbeSupport.allocate(Class.forName(PROFILE + "AgeVerification"));
        ProbeSupport.set(age, "required", true);
        ProbeSupport.set(age, "minEligible", 18);
        ProbeSupport.set(profile, "ageVerification", age);
        Object onboarding = ProbeSupport.allocate(Class.forName(PROFILE + "Onboarding"));
        ProbeSupport.set(onboarding, "isPending", true);
        ProbeSupport.set(profile, "onboarding", onboarding);

        // UserProfile is a Gson DTO that keeps its name; is_premium is its one boolean, so its one boolean getter.
        Method premiumGetter = ProbeSupport.bySignature(profileClass, boolean.class);
        if (lurkBuild()) {
            // In a patched APK that getter must be the method Local Premium features matched.
            String recorded = ProbeSupport.locate("rumble.unlock_premium.profile_premium");
            ProbeSupport.check(premiumGetter.equals(ProbeSupport.method("rumble.unlock_premium.profile_premium")),
                    "Local Premium features matched " + recorded + ", which is not UserProfile's boolean getter " + premiumGetter);
        }
        // No patch touches the mapper, so no locator names it: it is found by what it is. So are the two DTOs'
        // boolean getters, one each. The entity has three, which only their fields tell apart: its toString names those.
        Method mapper = profileMapper(profileClass);
        Method ageRequired = ProbeSupport.bySignature(age.getClass(), boolean.class);
        Method onboardingPending = ProbeSupport.bySignature(onboarding.getClass(), boolean.class);
        Method premiumData = ProbeSupport.bySignature(profileClass, Class.forName(PROFILE + "PremiumData"));
        for (boolean serverPremium : new boolean[] {false, true}) {
            ProbeSupport.set(profile, "isPremium", serverPremium);
            ProbeSupport.check(Boolean.TRUE.equals(premiumGetter.invoke(profile)),
                    "Profile must report premium when server is_premium=" + serverPremium);
            Object entity = mapper.invoke(null, profile, "test-user", "test-airship", "test-eid");
            Method entityPremium = getterOf(entity, "isPremium");
            ProbeSupport.check(Boolean.TRUE.equals(entityPremium.invoke(entity)),
                    "Profile mapper must propagate premium to the entity used by the session");
            ProbeSupport.check(premiumData.invoke(profile) == null, "Missing subscription metadata must remain null");
            Method validated = getterOf(entity, "validated");
            ProbeSupport.check(!validated.equals(entityPremium), "One getter for premium and validated: " + validated);
            ProbeSupport.check(Boolean.FALSE.equals(validated.invoke(entity)), "Account validation must not change");
            ProbeSupport.check(Boolean.TRUE.equals(ageRequired.invoke(age)), "Age verification must not change");
            ProbeSupport.check(Boolean.TRUE.equals(onboardingPending.invoke(onboarding)), "Onboarding must not change");
        }

        ProbeSupport.setting("unlock_premium", "false");
        ProbeSupport.set(profile, "isPremium", false);
        ProbeSupport.check(Boolean.FALSE.equals(premiumGetter.invoke(profile)), "off: the server's is_premium=false");
        Object free = mapper.invoke(null, profile, "test-user", "test-airship", "test-eid");
        ProbeSupport.check(Boolean.FALSE.equals(getterOf(free, "isPremium").invoke(free)), "off: a free account's entity isn't premium");
        ProbeSupport.set(profile, "isPremium", true);
        ProbeSupport.check(Boolean.TRUE.equals(premiumGetter.invoke(profile)), "off: the server's is_premium=true");
    }

    /**
     * The entity's getter of the boolean that its toString calls {@code label}. The entity is a Kotlin data class: R8
     * renames its fields and getters, but toString still writes "isPremium=" before that field's value. So each boolean
     * is turned over in turn, to see which one changes the text after the label and which getter answers differently.
     */
    private static Method getterOf(Object entity, String label) throws Exception {
        Field labelled = null;
        for (Field field : entity.getClass().getDeclaredFields()) {
            if (field.getType() != boolean.class || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            boolean value = field.getBoolean(entity);
            field.setBoolean(entity, !value);
            boolean named = entity.toString().contains(" " + label + "=" + !value + ",");
            field.setBoolean(entity, value);
            if (!named || !entity.toString().contains(" " + label + "=" + value + ",")) continue;
            ProbeSupport.check(labelled == null, "Two fields change " + label + " in the entity's text");
            labelled = field;
        }
        ProbeSupport.check(labelled != null, "The entity's text has no boolean " + label + "; did it stop being a data class?");
        List<Method> getters = new ArrayList<>();
        boolean value = labelled.getBoolean(entity);
        for (Method method : entity.getClass().getDeclaredMethods()) {
            if (method.getReturnType() != boolean.class || method.getParameterCount() != 0 || Modifier.isStatic(method.getModifiers())) continue;
            method.setAccessible(true);
            Object before = method.invoke(entity);
            labelled.setBoolean(entity, !value);
            Object after = method.invoke(entity);
            labelled.setBoolean(entity, value);
            if (before.equals(value) && after.equals(!value)) getters.add(method);
        }
        ProbeSupport.check(getters.size() == 1, "Expected one getter of the entity's " + label + ", found " + getters);
        return getters.get(0);
    }

    /** Whether the APK is a Lurk build, which records what its patches matched; the stock APK (the negative control) isn't. */
    private static boolean lurkBuild() throws Exception {
        try (ZipFile zip = new ZipFile(ProbeSupport.apk())) {
            return zip.getEntry("assets/lurk/locators.json") != null;
        }
    }

    /**
     * The profile mapper: the app's one static method that takes the profile DTO and three strings (the user name
     * and two IDs) and makes the entity the session keeps. R8 renames it and its class with every version
     * (Be.a.t in 3.22.0, Ve.a.t in 3.24.0), so it is looked for among all of the APK's classes by its parameters.
     */
    private static Method profileMapper(Class<?> profileClass) throws Exception {
        Class<?>[] wanted = {profileClass, String.class, String.class, String.class};
        List<Method> found = new ArrayList<>();
        @SuppressWarnings("deprecation") DexFile dex = new DexFile(ProbeSupport.apk());
        for (Enumeration<String> names = dex.entries(); names.hasMoreElements(); ) {
            Method[] methods;
            try {
                methods = Class.forName(names.nextElement(), false, PremiumProbe.class.getClassLoader()).getDeclaredMethods();
            } catch (Throwable unloadable) {
                // A class that refers to one the APK doesn't have (an optional dependency): not the mapper.
                continue;
            }
            for (Method method : methods) {
                if (Modifier.isStatic(method.getModifiers()) && Arrays.equals(method.getParameterTypes(), wanted)) found.add(method);
            }
        }
        ProbeSupport.check(found.size() == 1, "Expected one static method from (UserProfile, String, String, String), the "
                + "profile mapper, found " + found);
        ProbeSupport.check(!found.get(0).getReturnType().isPrimitive() && found.get(0).getReturnType() != Object.class,
                "The profile mapper returns no entity: " + found.get(0));
        found.get(0).setAccessible(true);
        return found.get(0);
    }
}
