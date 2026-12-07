package app.ayufa.extension.simeji;

import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ChangedPackages;
import android.content.pm.FeatureInfo;
import android.content.pm.InstrumentationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.PermissionGroupInfo;
import android.content.pm.PermissionInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.SharedLibraryInfo;
import android.content.pm.Signature;
import android.content.pm.VersionedPackage;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;

import java.util.List;

/**
 * Wraps the {@link Context} passed to {@code BaiduImeEngineJni.JpImeShellInitialize}
 * so that {@code libbaiduime.so}'s JNI signature check receives Baidu Japan's
 * original release signing certificate instead of the re-signed build's certificate.
 *
 * <p>Verified against Simeji 23.8 {@code libbaiduime.so}: the native library only
 * invokes {@code Context.getPackageManager()}, {@code Context.getPackageName()},
 * {@code PackageManager.getPackageInfo(String, int)}, {@code PackageInfo.signatures},
 * and {@code Signature.toCharsString()}.
 */
public final class ImeSignatureBypass {

    /**
     * DER-encoded X.509 certificate extracted from official Simeji 23.8
     * ({@code META-INF/BNDLTOOL.DSA}, SHA-256:
     * {@code 4e5a78c0450316e38afab3ecb6bac9932c095f2b34360c40129857b78657e24f}).
     */
    private static final String OFFICIAL_CERT_HEX =
            "308202fd308202bb02044915a521300b06072a8648ce38040305003064310b30" +
            "09060355040613026a703111300f060355040813086b616e6167617761311130" +
            "0f06035504071308796f6b6f68616d61310c300a060355040a13036a6167310c" +
            "300a060355040b13036a6167311330110603550403130a6164616d726f636b65" +
            "72301e170d3038313130383134343133375a170d333630333236313434313337" +
            "5a3064310b3009060355040613026a703111300f060355040813086b616e6167" +
            "6177613111300f06035504071308796f6b6f68616d61310c300a060355040a13" +
            "036a6167310c300a060355040b13036a6167311330110603550403130a616461" +
            "6d726f636b6572308201b83082012c06072a8648ce3804013082011f02818100" +
            "fd7f53811d75122952df4a9c2eece4e7f611b7523cef4400c31e3f80b6512669" +
            "455d402251fb593d8d58fabfc5f5ba30f6cb9b556cd7813b801d346ff26660b7" +
            "6b9950a5a49f9fe8047b1022c24fbba9d7feb7c61bf83b57e7c6a8a6150f04fb" +
            "83f6d3c51ec3023554135a169132f675f3ae2b61d72aeff22203199dd14801c7" +
            "0215009760508f15230bccb292b982a2eb840bf0581cf502818100f7e1a085d6" +
            "9b3ddecbbcab5c36b857b97994afbbfa3aea82f9574c0b3d0782675159578eba" +
            "d4594fe67107108180b449167123e84c281613b7cf09328cc8a6e13c167a8b54" +
            "7c8d28e0a3ae1e2bb3a675916ea37f0bfa213562f1fb627a01243bcca4f1bea8" +
            "519089a883dfe15ae59f06928b665e807b552564014c3bfecf492a0381850002" +
            "818100dd2e19ba094bc96d96a580e2ed9fbeea6d6f3023e272218d77842e2e9e" +
            "9907360df49f46830d1fc5f7d0a67f0ad71c30b933099c26c36358f6aa30dc28" +
            "33b32ce0150539936ea9cb0f0cc34b61ed60324623952f4865d649c11760c51c" +
            "c833d5fd127d449c24ec8cd26e7d6714190934fe775fc4c4b29f69c0865a5342" +
            "88b5a8300b06072a8648ce3804030500032f00302c021456c840e70f1262064b" +
            "258bac59fa51c489820ddf02141fee12070dc53c165ba01b3cbb2ac6f8a1c71b" +
            "68";

    private ImeSignatureBypass() {
    }

    /** Returns a Context whose PackageManager reports the official Baidu signature. */
    public static Context wrapContext(Context base) {
        if (base == null) {
            return null;
        }
        return new SpoofedContext(base);
    }

    private static final class SpoofedContext extends ContextWrapper {

        private final PackageManager spoofedPm;

        SpoofedContext(Context base) {
            super(base);
            this.spoofedPm = new SpoofedPackageManager(
                    base.getPackageManager(), base.getPackageName());
        }

        @Override
        public PackageManager getPackageManager() {
            return spoofedPm;
        }
    }

    @SuppressWarnings("deprecation")
    private static final class SpoofedPackageManager extends PackageManager {

        private final PackageManager base;
        private final String selfPackage;

        SpoofedPackageManager(PackageManager base, String selfPackage) {
            this.base = base;
            this.selfPackage = selfPackage;
        }

        @Override
        public PackageInfo getPackageInfo(String packageName, int flags)
                throws NameNotFoundException {
            PackageInfo info = base.getPackageInfo(packageName, flags);
            if (selfPackage != null && selfPackage.equals(packageName) && info != null) {
                info.signatures = new Signature[]{new Signature(OFFICIAL_CERT_HEX)};
            }
            return info;
        }

        @Override
        public PackageInfo getPackageInfo(VersionedPackage versionedPackage, int flags)
                throws NameNotFoundException {
            PackageInfo info = base.getPackageInfo(versionedPackage, flags);
            if (versionedPackage != null
                    && selfPackage != null
                    && selfPackage.equals(versionedPackage.getPackageName())
                    && info != null) {
                info.signatures = new Signature[]{new Signature(OFFICIAL_CERT_HEX)};
            }
            return info;
        }

        @Override public String[] currentToCanonicalPackageNames(String[] names) { return base.currentToCanonicalPackageNames(names); }
        @Override public String[] canonicalToCurrentPackageNames(String[] names) { return base.canonicalToCurrentPackageNames(names); }
        @Override public Intent getLaunchIntentForPackage(String packageName) { return base.getLaunchIntentForPackage(packageName); }
        @Override public Intent getLeanbackLaunchIntentForPackage(String packageName) { return base.getLeanbackLaunchIntentForPackage(packageName); }
        @Override public int[] getPackageGids(String packageName) throws NameNotFoundException { return base.getPackageGids(packageName); }
        @Override public int[] getPackageGids(String packageName, int flags) throws NameNotFoundException { return base.getPackageGids(packageName, flags); }
        @Override public int getPackageUid(String packageName, int flags) throws NameNotFoundException { return base.getPackageUid(packageName, flags); }
        @Override public PermissionInfo getPermissionInfo(String permName, int flags) throws NameNotFoundException { return base.getPermissionInfo(permName, flags); }
        @Override public List<PermissionInfo> queryPermissionsByGroup(String permissionGroup, int flags) throws NameNotFoundException { return base.queryPermissionsByGroup(permissionGroup, flags); }
        @Override public PermissionGroupInfo getPermissionGroupInfo(String groupName, int flags) throws NameNotFoundException { return base.getPermissionGroupInfo(groupName, flags); }
        @Override public List<PermissionGroupInfo> getAllPermissionGroups(int flags) { return base.getAllPermissionGroups(flags); }
        @Override public ApplicationInfo getApplicationInfo(String packageName, int flags) throws NameNotFoundException { return base.getApplicationInfo(packageName, flags); }
        @Override public ActivityInfo getActivityInfo(ComponentName component, int flags) throws NameNotFoundException { return base.getActivityInfo(component, flags); }
        @Override public ActivityInfo getReceiverInfo(ComponentName component, int flags) throws NameNotFoundException { return base.getReceiverInfo(component, flags); }
        @Override public ServiceInfo getServiceInfo(ComponentName component, int flags) throws NameNotFoundException { return base.getServiceInfo(component, flags); }
        @Override public ProviderInfo getProviderInfo(ComponentName component, int flags) throws NameNotFoundException { return base.getProviderInfo(component, flags); }
        @Override public List<PackageInfo> getInstalledPackages(int flags) { return base.getInstalledPackages(flags); }
        @Override public List<PackageInfo> getPackagesHoldingPermissions(String[] permissions, int flags) { return base.getPackagesHoldingPermissions(permissions, flags); }
        @Override public int checkPermission(String permName, String packageName) { return base.checkPermission(permName, packageName); }
        @Override public boolean isPermissionRevokedByPolicy(String permName, String packageName) { return base.isPermissionRevokedByPolicy(permName, packageName); }
        @Override public boolean addPermission(PermissionInfo info) { return base.addPermission(info); }
        @Override public boolean addPermissionAsync(PermissionInfo info) { return base.addPermissionAsync(info); }
        @Override public void removePermission(String permName) { base.removePermission(permName); }
        @Override public int checkSignatures(String packageName1, String packageName2) { return base.checkSignatures(packageName1, packageName2); }
        @Override public int checkSignatures(int uid1, int uid2) { return base.checkSignatures(uid1, uid2); }
        @Override public String[] getPackagesForUid(int uid) { return base.getPackagesForUid(uid); }
        @Override public String getNameForUid(int uid) { return base.getNameForUid(uid); }
        @Override public List<ApplicationInfo> getInstalledApplications(int flags) { return base.getInstalledApplications(flags); }
        @Override public boolean isInstantApp() { return base.isInstantApp(); }
        @Override public boolean isInstantApp(String packageName) { return base.isInstantApp(packageName); }
        @Override public int getInstantAppCookieMaxBytes() { return base.getInstantAppCookieMaxBytes(); }
        @Override public byte[] getInstantAppCookie() { return base.getInstantAppCookie(); }
        @Override public void clearInstantAppCookie() { base.clearInstantAppCookie(); }
        @Override public void updateInstantAppCookie(byte[] cookie) { base.updateInstantAppCookie(cookie); }
        @Override public String[] getSystemSharedLibraryNames() { return base.getSystemSharedLibraryNames(); }
        @Override public List<SharedLibraryInfo> getSharedLibraries(int flags) { return base.getSharedLibraries(flags); }
        @Override public ChangedPackages getChangedPackages(int sequenceNumber) { return base.getChangedPackages(sequenceNumber); }
        @Override public FeatureInfo[] getSystemAvailableFeatures() { return base.getSystemAvailableFeatures(); }
        @Override public boolean hasSystemFeature(String featureName) { return base.hasSystemFeature(featureName); }
        @Override public boolean hasSystemFeature(String featureName, int version) { return base.hasSystemFeature(featureName, version); }
        @Override public ResolveInfo resolveActivity(Intent intent, int flags) { return base.resolveActivity(intent, flags); }
        @Override public List<ResolveInfo> queryIntentActivities(Intent intent, int flags) { return base.queryIntentActivities(intent, flags); }
        @Override public List<ResolveInfo> queryIntentActivityOptions(ComponentName caller, Intent[] specifics, Intent intent, int flags) { return base.queryIntentActivityOptions(caller, specifics, intent, flags); }
        @Override public List<ResolveInfo> queryBroadcastReceivers(Intent intent, int flags) { return base.queryBroadcastReceivers(intent, flags); }
        @Override public ResolveInfo resolveService(Intent intent, int flags) { return base.resolveService(intent, flags); }
        @Override public List<ResolveInfo> queryIntentServices(Intent intent, int flags) { return base.queryIntentServices(intent, flags); }
        @Override public List<ResolveInfo> queryIntentContentProviders(Intent intent, int flags) { return base.queryIntentContentProviders(intent, flags); }
        @Override public ProviderInfo resolveContentProvider(String authority, int flags) { return base.resolveContentProvider(authority, flags); }
        @Override public List<ProviderInfo> queryContentProviders(String processName, int uid, int flags) { return base.queryContentProviders(processName, uid, flags); }
        @Override public InstrumentationInfo getInstrumentationInfo(ComponentName className, int flags) throws NameNotFoundException { return base.getInstrumentationInfo(className, flags); }
        @Override public List<InstrumentationInfo> queryInstrumentation(String targetPackage, int flags) { return base.queryInstrumentation(targetPackage, flags); }
        @Override public Drawable getDrawable(String packageName, int resid, ApplicationInfo appInfo) { return base.getDrawable(packageName, resid, appInfo); }
        @Override public Drawable getActivityIcon(ComponentName activityName) throws NameNotFoundException { return base.getActivityIcon(activityName); }
        @Override public Drawable getActivityIcon(Intent intent) throws NameNotFoundException { return base.getActivityIcon(intent); }
        @Override public Drawable getActivityBanner(ComponentName activityName) throws NameNotFoundException { return base.getActivityBanner(activityName); }
        @Override public Drawable getActivityBanner(Intent intent) throws NameNotFoundException { return base.getActivityBanner(intent); }
        @Override public Drawable getDefaultActivityIcon() { return base.getDefaultActivityIcon(); }
        @Override public Drawable getApplicationIcon(ApplicationInfo info) { return base.getApplicationIcon(info); }
        @Override public Drawable getApplicationIcon(String packageName) throws NameNotFoundException { return base.getApplicationIcon(packageName); }
        @Override public Drawable getApplicationBanner(ApplicationInfo info) { return base.getApplicationBanner(info); }
        @Override public Drawable getApplicationBanner(String packageName) throws NameNotFoundException { return base.getApplicationBanner(packageName); }
        @Override public Drawable getActivityLogo(ComponentName activityName) throws NameNotFoundException { return base.getActivityLogo(activityName); }
        @Override public Drawable getActivityLogo(Intent intent) throws NameNotFoundException { return base.getActivityLogo(intent); }
        @Override public Drawable getApplicationLogo(ApplicationInfo info) { return base.getApplicationLogo(info); }
        @Override public Drawable getApplicationLogo(String packageName) throws NameNotFoundException { return base.getApplicationLogo(packageName); }
        @Override public Drawable getUserBadgedIcon(Drawable drawable, UserHandle user) { return base.getUserBadgedIcon(drawable, user); }
        @Override public Drawable getUserBadgedDrawableForDensity(Drawable drawable, UserHandle user, Rect badgeLocation, int badgeDensity) { return base.getUserBadgedDrawableForDensity(drawable, user, badgeLocation, badgeDensity); }
        @Override public CharSequence getUserBadgedLabel(CharSequence label, UserHandle user) { return base.getUserBadgedLabel(label, user); }
        @Override public CharSequence getText(String packageName, int resid, ApplicationInfo appInfo) { return base.getText(packageName, resid, appInfo); }
        @Override public XmlResourceParser getXml(String packageName, int resid, ApplicationInfo appInfo) { return base.getXml(packageName, resid, appInfo); }
        @Override public CharSequence getApplicationLabel(ApplicationInfo info) { return base.getApplicationLabel(info); }
        @Override public Resources getResourcesForActivity(ComponentName activityName) throws NameNotFoundException { return base.getResourcesForActivity(activityName); }
        @Override public Resources getResourcesForApplication(ApplicationInfo app) throws NameNotFoundException { return base.getResourcesForApplication(app); }
        @Override public Resources getResourcesForApplication(String packageName) throws NameNotFoundException { return base.getResourcesForApplication(packageName); }
        @Override public void verifyPendingInstall(int id, int verificationCode) { base.verifyPendingInstall(id, verificationCode); }
        @Override public void extendVerificationTimeout(int id, int verificationCodeAtTimeout, long millisecondsAfter) { base.extendVerificationTimeout(id, verificationCodeAtTimeout, millisecondsAfter); }
        @Override public void setInstallerPackageName(String targetPackage, String installerPackageName) { base.setInstallerPackageName(targetPackage, installerPackageName); }
        @Override public String getInstallerPackageName(String packageName) { return base.getInstallerPackageName(packageName); }
        @Override public void addPackageToPreferred(String packageName) { base.addPackageToPreferred(packageName); }
        @Override public void removePackageFromPreferred(String packageName) { base.removePackageFromPreferred(packageName); }
        @Override public List<PackageInfo> getPreferredPackages(int flags) { return base.getPreferredPackages(flags); }
        @Override public void addPreferredActivity(IntentFilter filter, int match, ComponentName[] set, ComponentName activity) { base.addPreferredActivity(filter, match, set, activity); }
        @Override public void clearPackagePreferredActivities(String packageName) { base.clearPackagePreferredActivities(packageName); }
        @Override public int getPreferredActivities(List<IntentFilter> outFilters, List<ComponentName> outActivities, String packageName) { return base.getPreferredActivities(outFilters, outActivities, packageName); }
        @Override public void setComponentEnabledSetting(ComponentName componentName, int newState, int flags) { base.setComponentEnabledSetting(componentName, newState, flags); }
        @Override public int getComponentEnabledSetting(ComponentName componentName) { return base.getComponentEnabledSetting(componentName); }
        @Override public void setApplicationEnabledSetting(String packageName, int newState, int flags) { base.setApplicationEnabledSetting(packageName, newState, flags); }
        @Override public int getApplicationEnabledSetting(String packageName) { return base.getApplicationEnabledSetting(packageName); }
        @Override public boolean isSafeMode() { return base.isSafeMode(); }
        @Override public void setApplicationCategoryHint(String packageName, int categoryHint) { base.setApplicationCategoryHint(packageName, categoryHint); }
        @Override public PackageInstaller getPackageInstaller() { return base.getPackageInstaller(); }
        @Override public boolean canRequestPackageInstalls() { return base.canRequestPackageInstalls(); }
    }
}
